package ua.nika.glucose;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Налаштування. Значення з полів зберігаються як рядки, службові (st_...) — як числа. */
final class Prefs {
    private Prefs() {}

    static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences("main", Context.MODE_PRIVATE);
    }

    static boolean b(Context c, String k, boolean d) {
        try { return p(c).getBoolean(k, d); } catch (Exception e) { return d; }
    }

    static String s(Context c, String k, String d) {
        try { String v = p(c).getString(k, d); return v == null ? d : v; } catch (Exception e) { return d; }
    }

    static long l(Context c, String k, long d) {
        try { return p(c).getLong(k, d); } catch (Exception e) { return d; }
    }

    static int in(Context c, String k, int d) {
        try { return p(c).getInt(k, d); } catch (Exception e) { return d; }
    }

    static float f(Context c, String k, float d) {
        try { return p(c).getFloat(k, d); } catch (Exception e) { return d; }
    }

    /** Ціле число з текстового налаштування. */
    static int num(Context c, String k, int d) {
        try { return (int) Math.round(Double.parseDouble(s(c, k, String.valueOf(d)).trim().replace(',', '.'))); }
        catch (Exception e) { return d; }
    }

    /** Дробове число з текстового налаштування (кома або крапка). */
    static double dbl(Context c, String k, double d) {
        try { return Double.parseDouble(s(c, k, String.valueOf(d)).trim().replace(',', '.')); }
        catch (Exception e) { return d; }
    }

    static void put(Context c, String k, Object v) {
        SharedPreferences.Editor e = p(c).edit();
        if (v instanceof Boolean) e.putBoolean(k, (Boolean) v);
        else if (v instanceof Integer) e.putInt(k, (Integer) v);
        else if (v instanceof Long) e.putLong(k, (Long) v);
        else if (v instanceof Float) e.putFloat(k, (Float) v);
        else if (v instanceof Double) e.putFloat(k, ((Double) v).floatValue());
        else e.putString(k, v == null ? null : String.valueOf(v));
        e.apply();
    }

    static void inc(Context c, String k) {
        put(c, k, l(c, k, 0) + 1);
    }
}

/** Щоденник діагностики: файл diary.txt у пам'яті додатка. */
final class Diary {
    private static final Object LOCK = new Object();

    private Diary() {}

    static File file(Context c) {
        return new File(c.getApplicationContext().getFilesDir(), "diary.txt");
    }

    static void log(Context c, String msg) {
        Log.i("NikaGlucose", msg);
        String line = new SimpleDateFormat("dd.MM HH:mm:ss", Locale.US).format(new Date()) + " " + msg + "\n";
        synchronized (LOCK) {
            try {
                File f = file(c);
                if (f.length() > 800_000) trim(f);
                try (FileOutputStream o = new FileOutputStream(f, true)) {
                    o.write(line.getBytes(StandardCharsets.UTF_8));
                }
            } catch (Exception ignored) {
            }
        }
    }

    /** Детальний запис — тільки коли увімкнено «Детальний щоденник». */
    static void v(Context c, String msg) {
        if (Prefs.b(c, "diary_verbose", true)) log(c, msg);
    }

    private static void trim(File f) throws IOException {
        byte[] all = Files.readAllBytes(f.toPath());
        int start = all.length / 2;
        while (start < all.length && all[start] != '\n') start++;
        start = Math.min(all.length, start + 1);
        try (FileOutputStream o = new FileOutputStream(f, false)) {
            o.write(all, start, all.length - start);
        }
    }

    static String read(Context c) {
        synchronized (LOCK) {
            try {
                File f = file(c);
                if (!f.exists()) return "";
                return new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8);
            } catch (Exception e) {
                return "(не вдалося прочитати щоденник: " + e + ")";
            }
        }
    }

    static void clear(Context c) {
        synchronized (LOCK) {
            //noinspection ResultOfMethodCallIgnored
            file(c).delete();
        }
    }
}

/** Форматування чисел, часу і слів. */
final class Fmt {
    private Fmt() {}

    static boolean mg(Context c) {
        return "mg".equals(Prefs.s(c, "units", "mmol"));
    }

    static String value(Context c, double mmol) {
        if (mg(c)) return String.valueOf(Math.round(mmol * Parse.MG));
        String v = String.format(Locale.US, "%.1f", mmol);
        return "en".equals(L.code(c)) ? v : v.replace('.', ',');
    }

    /** Число, яке ввела людина у своїх одиницях, у ммоль/л; NaN, якщо це не число. Кома і крапка однакові. */
    static double input(Context c, String s) {
        try {
            double v = Double.parseDouble(s.trim().replace(',', '.'));
            return mg(c) ? v / Parse.MG : v;
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    /** Різниця зі знаком: «+0,9». */
    static String signed(Context c, double d) {
        String v = value(c, Math.abs(d));
        return v.matches("[0.,]+") ? v : (d < 0 ? "−" : "+") + v;
    }

    static String unit(Context c) {
        return mg(c) ? "мг/дл" : "ммоль/л";
    }

    /** Version 5: the unit in the language of the app. */
    static String unitL(Context c) {
        return L.t(c, mg(c) ? "unit_mg" : "unit_mmol");
    }

    static String minutes(long n) {
        long a = Math.abs(n) % 100, b = a % 10;
        String w;
        if (a >= 11 && a <= 14) w = "хвилин";
        else if (b == 1) w = "хвилину";
        else if (b >= 2 && b <= 4) w = "хвилини";
        else w = "хвилин";
        return n + " " + w;
    }

    static String ago(long n) {
        return minutes(n) + " тому";
    }

    static String time(long ms) {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(ms));
    }

    static String dateTime(long ms) {
        return new SimpleDateFormat("dd.MM HH:mm", Locale.US).format(new Date(ms));
    }
}

/** Тренд (стрілка Juggluco) і як його сказати словами. */
final class Trend {
    static final int NONE = 0, DOWN2 = 1, DOWN = 2, DOWN45 = 3, FLAT = 4, UP45 = 5, UP = 6, UP2 = 7;

    private Trend() {}

    static int fromName(String n) {
        if (n == null) return NONE;
        switch (n.replace(" ", "").replace("_", "").toLowerCase(Locale.ROOT)) {
            case "doubleup": return UP2;
            case "singleup": return UP;
            case "fortyfiveup": return UP45;
            case "flat": return FLAT;
            case "fortyfivedown": return DOWN45;
            case "singledown": return DOWN;
            case "doubledown": return DOWN2;
            default: return NONE;
        }
    }

    static int fromArrow(String s) {
        if (s == null) return NONE;
        if (s.contains("⇈")) return UP2;
        if (s.contains("⇊")) return DOWN2;
        if (s.contains("↗")) return UP45;
        if (s.contains("↘")) return DOWN45;
        if (s.contains("↑")) return UP;
        if (s.contains("↓")) return DOWN;
        if (s.contains("→")) return FLAT;
        return NONE;
    }

    /** Швидкість у мг/дл за хвилину → тренд (ті самі межі, що в Libre/Dexcom). */
    static int fromRateMg(double r) {
        if (Double.isNaN(r)) return NONE;
        if (r >= 3) return UP2;
        if (r >= 2) return UP;
        if (r >= 1) return UP45;
        if (r > -1) return FLAT;
        if (r > -2) return DOWN45;
        if (r > -3) return DOWN;
        return DOWN2;
    }

    static String words(int t) {
        switch (t) {
            case UP2: return "швидко росте";
            case UP: return "росте";
            case UP45: return "повільно росте";
            case FLAT: return "стабільно";
            case DOWN45: return "повільно падає";
            case DOWN: return "падає";
            case DOWN2: return "швидко падає";
            default: return "";
        }
    }

    /** Version 5: the trend in the language of the app. */
    static String words(Context c, int t) {
        return t == NONE ? "" : L.t(c, "tr_" + t);
    }

    static String arrow(int t) {
        switch (t) {
            case UP2: return "⇈";
            case UP: return "↑";
            case UP45: return "↗";
            case FLAT: return "→";
            case DOWN45: return "↘";
            case DOWN: return "↓";
            case DOWN2: return "⇊";
            default: return "";
        }
    }
}

/** Одне значення глюкози. */
final class Reading {
    /** Виправлене число. Без калібрування дорівнює raw. */
    double mmol;
    /** Версія 8: число з датчика. */
    double raw;
    int trend;
    long time;
    String source;
    /** Номер датчика і час його початку, якщо їх передала Juggluco; інакше "" і 0. */
    String sensor = "";
    long sensorStart;

    Reading(double mmol, int trend, long time, String source) {
        this(mmol, trend, time, source, mmol);
    }

    Reading(double mmol, int trend, long time, String source, double raw) {
        this.mmol = mmol;
        this.trend = trend;
        this.time = time;
        this.source = source;
        this.raw = raw;
    }
}

/** Розбір даних, які надсилає Juggluco. */
final class Parse {
    static final String XDRIP = "com.eveningoutpost.dexdrip.BgEstimate";
    static final String GLUCODATA = "glucodata.Minute";
    static final String LIBRE = "com.librelink.app.ThirdPartyIntegration.GLUCOSE_READING";
    static final double MG = 18.0182;

    private Parse() {}

    static double num(Bundle b, String k) {
        if (b == null) return Double.NaN;
        Object o = b.get(k);
        if (o instanceof Number) return ((Number) o).doubleValue();
        if (o instanceof String) {
            try { return Double.parseDouble(((String) o).trim().replace(',', '.')); } catch (Exception ignored) { }
        }
        return Double.NaN;
    }

    static long time(Bundle b, String k) {
        double t = num(b, k);
        long now = System.currentTimeMillis();
        if (Double.isNaN(t) || t <= 0) return now;
        long ms = (long) t;
        if (ms < 10_000_000_000L) ms *= 1000; // секунди → мілісекунди
        if (ms > now + 120_000) ms = now;
        return ms;
    }

    static String dump(Bundle b) {
        if (b == null) return "(без даних)";
        StringBuilder sb = new StringBuilder();
        for (String k : b.keySet()) {
            Object o = b.get(k);
            sb.append(k.replace("com.eveningoutpost.dexdrip.Extras.", "x.").replace("glucodata.Minute.", "g."))
                    .append('=')
                    .append(o instanceof Bundle ? "{" + dump((Bundle) o) + "}" : String.valueOf(o))
                    .append("; ");
        }
        return sb.toString();
    }

    static Reading fromIntent(Intent i) {
        String a = i.getAction();
        Bundle b = i.getExtras();
        if (b == null) return null;
        if (XDRIP.equals(a)) {
            double mg = num(b, "com.eveningoutpost.dexdrip.Extras.BgEstimate");
            if (!(mg > 0)) return null;
            Object sn = b.get("com.eveningoutpost.dexdrip.Extras.BgSlopeName");
            int t = Trend.fromName(sn == null ? null : String.valueOf(sn));
            Reading r = new Reading(mg / MG, t, time(b, "com.eveningoutpost.dexdrip.Extras.Time"), "xDrip");
            double st = num(b, "com.eveningoutpost.dexdrip.Extras.SensorStartedAt");
            if (st > 1.4e12 && st <= r.time) r.sensorStart = (long) st;
            return r;
        }
        if (GLUCODATA.equals(a)) {
            double mg = num(b, "glucodata.Minute.mgdl");
            double mmol;
            if (mg > 0) mmol = mg / MG;
            else {
                double g = num(b, "glucodata.Minute.glucose");
                if (!(g > 0)) return null;
                mmol = g < 35 ? g : g / MG;
            }
            int t = Trend.fromRateMg(num(b, "glucodata.Minute.Rate"));
            Reading r = new Reading(mmol, t, time(b, "glucodata.Minute.Time"), "Glucodata");
            Object sn = b.get("glucodata.Minute.SerialNumber");
            if (sn != null) r.sensor = String.valueOf(sn).trim();
            return r;
        }
        if (LIBRE.equals(a)) {
            double mg = num(b, "glucose");
            if (!(mg > 0)) return null;
            return new Reading(mg / MG, Trend.NONE, time(b, "timestamp"), "LibreLink");
        }
        return null;
    }

    /** Запасний спосіб: текст сповіщення Juggluco, наприклад «↗ 9.1 mmol/L». */
    static Reading fromText(String s, String src) {
        if (s == null) return null;
        double mmol;
        Matcher m = Pattern.compile("(\\d{1,2}[.,]\\d)").matcher(s);
        if (m.find()) {
            mmol = Double.parseDouble(m.group(1).replace(',', '.'));
        } else if (s.toLowerCase(Locale.ROOT).contains("mg")) {
            Matcher m2 = Pattern.compile("\\b(\\d{2,3})\\b").matcher(s);
            if (!m2.find()) return null;
            mmol = Integer.parseInt(m2.group(1)) / MG;
        } else {
            return null;
        }
        if (mmol < 1 || mmol > 35) return null;
        return new Reading(mmol, Trend.fromArrow(s), System.currentTimeMillis(), src);
    }
}

/** Тихі години. Вихідні — ночі, після яких настає субота або неділя. */
final class Quiet {
    private Quiet() {}

    static int parse(String s) {
        try {
            s = s.trim().replace('.', ':').replace('-', ':');
            String[] p = s.split(":");
            int h = Integer.parseInt(p[0].trim());
            int m = p.length > 1 ? Integer.parseInt(p[1].trim()) : 0;
            if (h < 0 || h > 24 || m < 0 || m > 59) return -1;
            return (h % 24) * 60 + m;
        } catch (Exception e) {
            return -1;
        }
    }

    static boolean now(Context c) {
        if (!Prefs.b(c, "quiet_on", false)) return false;
        Calendar n = Calendar.getInstance();
        boolean we = Prefs.b(c, "quiet_we_on", false);
        for (int off = 0; off >= -1; off--) {
            if (window(c, n, off, false, we)) return true;
            if (we && window(c, n, off, true, true)) return true;
        }
        return false;
    }

    private static boolean window(Context c, Calendar now, int dayOff, boolean weekendType, boolean weekendOn) {
        int from = parse(Prefs.s(c, weekendType ? "quiet_we_from" : "quiet_from", weekendType ? "23:00" : "22:00"));
        int to = parse(Prefs.s(c, weekendType ? "quiet_we_to" : "quiet_to", weekendType ? "09:00" : "07:00"));
        if (from < 0 || to < 0 || from == to) return false;
        Calendar start = (Calendar) now.clone();
        start.add(Calendar.DAY_OF_YEAR, dayOff);
        start.set(Calendar.HOUR_OF_DAY, from / 60);
        start.set(Calendar.MINUTE, from % 60);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        Calendar end = (Calendar) start.clone();
        end.add(Calendar.MINUTE, to > from ? to - from : 1440 - from + to);
        if (weekendOn) {
            int dow = end.get(Calendar.DAY_OF_WEEK);
            boolean endsOnWeekend = dow == Calendar.SATURDAY || dow == Calendar.SUNDAY;
            if (weekendType != endsOnWeekend) return false;
        }
        return !now.before(start) && now.before(end);
    }
}

/** Журнал значень. Версія 8: файли за місяцями, робота в JournalStore. */
final class Journal {
    private static JournalStore store;
    static volatile boolean ready;

    private Journal() {}

    private static synchronized JournalStore store(Context c) {
        if (store == null) store = new JournalStore(c.getApplicationContext().getFilesDir());
        return store;
    }

    /** Перенести старий журнал і прочитати останню добу; кличеться у фоні під час запуску. */
    static void warm(Context c) {
        JournalStore s = store(c);
        long t0 = System.currentTimeMillis();
        s.open(t0);
        ready = true;
        if (!s.note.isEmpty()) {
            Diary.log(c, s.note + " (" + (System.currentTimeMillis() - t0) + " мс)");
            s.note = "";
        }
    }

    static void add(Context c, Reading r) {
        try {
            store(c).add(r, System.currentTimeMillis());
            ready = true;
        } catch (Exception e) {
            Diary.log(c, "Журнал: помилка запису " + e);
        }
    }

    /** Останні n записів, найновіші першими. */
    static List<Reading> last(Context c, int n) {
        return store(c).last(n, System.currentTimeMillis());
    }

    /** Від from до зараз, від старіших до новіших. */
    static List<Reading> since(Context c, long from) {
        return range(c, from, Long.MAX_VALUE);
    }

    static List<Reading> range(Context c, long from, long to) {
        return store(c).range(from, to, System.currentTimeMillis());
    }

    static void clear(Context c) {
        store(c).clear();
    }

    static File exportCsv(Context c) throws IOException {
        File out = new File(shareDir(c), "nika-glucose-journal.csv");
        StringBuilder sb = new StringBuilder("\uFEFFДата;Час;Значення;Одиниці;Тренд;Джерело;З датчика\n");
        SimpleDateFormat df = new SimpleDateFormat("dd.MM.yyyy;HH:mm", Locale.US);
        for (Reading r : range(c, 0, Long.MAX_VALUE)) {
            sb.append(df.format(new Date(r.time))).append(';')
                    .append(Fmt.value(c, r.mmol)).append(';')
                    .append(Fmt.unit(c)).append(';')
                    .append(Trend.words(r.trend)).append(';')
                    .append(r.source).append(';')
                    .append(Fmt.value(c, r.raw)).append('\n');
        }
        Files.write(out.toPath(), sb.toString().getBytes(StandardCharsets.UTF_8));
        return out;
    }

    static File shareDir(Context c) {
        File dir = new File(c.getCacheDir(), "share");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        return dir;
    }
}

/** Прості HTTP-запити без бібліотек. */
final class Http {
    static final class Resp {
        int code;
        String body = "";
    }

    private Http() {}

    static Resp request(String url, String form) throws IOException {
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setConnectTimeout(15000);
        h.setReadTimeout(20000);
        h.setInstanceFollowRedirects(true);
        h.setRequestProperty("User-Agent", "NikaGlucose/" + BuildConfig.VERSION_CODE);
        h.setRequestProperty("Accept", "application/json, */*");
        if (form != null) {
            h.setRequestMethod("POST");
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=utf-8");
            try (OutputStream o = h.getOutputStream()) {
                o.write(form.getBytes(StandardCharsets.UTF_8));
            }
        }
        Resp r = new Resp();
        r.code = h.getResponseCode();
        InputStream in = r.code >= 400 ? h.getErrorStream() : h.getInputStream();
        r.body = in == null ? "" : readAll(in);
        h.disconnect();
        return r;
    }

    static String readAll(InputStream in) throws IOException {
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) > 0) b.write(buf, 0, n);
        in.close();
        return b.toString("UTF-8");
    }

    static String enc(String s) {
        try { return URLEncoder.encode(s, "UTF-8"); } catch (Exception e) { return s; }
    }

    static String shortText(String s) {
        if (s == null) return "";
        s = s.replace('\n', ' ');
        return s.length() > 200 ? s.substring(0, 200) + "…" : s;
    }
}
