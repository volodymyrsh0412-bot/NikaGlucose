package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.provider.Settings;
import android.telephony.SmsManager;

import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/** Головна логіка: що робити з новим значенням. */
final class Core {
    static final ExecutorService NET = Executors.newSingleThreadExecutor();

    private Core() {}

    static void run(Runnable r) {
        if (r != null) r.run();
    }

    static Reading last(Context c) {
        long t = Prefs.l(c, "st_last_time", 0);
        if (t == 0) return null;
        return new Reading(Prefs.f(c, "st_last_val", 0f), Prefs.in(c, "st_last_trend", 0), t, Prefs.s(c, "st_last_src", ""));
    }

    static void onReading(Context c0, Reading r, Runnable done) {
        Context c = c0.getApplicationContext();
        Prefs.inc(c, "st_cnt_" + r.source);
        long lastTime = Prefs.l(c, "st_last_time", 0);
        float lastVal = Prefs.f(c, "st_last_val", 0f);

        if (lastTime > 0 && Math.abs(r.time - lastTime) < 30_000 && Math.abs(r.mmol - lastVal) < 0.06) {
            Diary.v(c, "Те саме значення ще раз (" + r.source + "), пропускаю");
            run(done);
            return;
        }
        if (lastTime > 0 && r.time < lastTime - 60_000) {
            Diary.log(c, "Прийшло старіше значення (" + Fmt.time(r.time) + "), не озвучую");
            run(done);
            return;
        }
        if (r.trend == Trend.NONE && lastTime > 0) {
            double mins = (r.time - lastTime) / 60000.0;
            if (mins >= 0.5 && mins <= 15) {
                r.trend = Trend.fromRateMg((r.mmol - lastVal) * Parse.MG / mins);
                Diary.v(c, "Тренд пораховано за попереднім значенням: " + Trend.words(r.trend));
            }
        }

        Diary.log(c, "Значення " + Fmt.value(c, r.mmol) + " " + Trend.arrow(r.trend) + " " + Trend.words(r.trend)
                + " о " + Fmt.time(r.time) + " (" + r.source + ")");

        Prefs.p(c).edit()
                .putFloat("st_last_val", (float) r.mmol)
                .putInt("st_last_trend", r.trend)
                .putLong("st_last_time", r.time)
                .putString("st_last_src", r.source)
                .putBoolean("st_nodata_warned", false)
                .apply();

        Journal.add(c, r);
        GlucoseService.refresh(c);
        GlucoseWidget.updateAll(c);
        Alarms.onReading(c, r);
        Forwarder.process(c, r);

        String why = whyNot(c, r);
        if (why == null) {
            Prefs.p(c).edit()
                    .putLong("st_spoken_time", System.currentTimeMillis())
                    .putFloat("st_spoken_val", (float) r.mmol)
                    .putInt("st_spoken_trend", r.trend)
                    .apply();
            Speaker.get(c).speak(phrase(c, r, false), done);
        } else {
            Prefs.put(c, "st_skip_reason", why + " (" + Fmt.time(System.currentTimeMillis()) + ")");
            Diary.v(c, "Не кажу: " + why);
            run(done);
        }
    }

    /** null — треба сказати; інакше причина, чому мовчимо. */
    static String whyNot(Context c, Reading r) {
        if (!Prefs.b(c, "speak_enabled", true)) return "озвучення вимкнене";
        if (Quiet.now(c)) return "тихі години";
        long now = System.currentTimeMillis();
        if (now - r.time > 10 * 60_000L) return "значення старше 10 хвилин";
        int interval = Prefs.num(c, "speak_interval", 0);
        if (interval <= 0) return null;
        long lastSp = Prefs.l(c, "st_spoken_time", 0);
        if (now - lastSp >= interval * 60_000L - 20_000) return null;
        if (Prefs.b(c, "speak_on_trend", true) && r.trend != Trend.NONE
                && r.trend != Prefs.in(c, "st_spoken_trend", Trend.NONE)) return null;
        double step = Prefs.dbl(c, "speak_step", 0);
        if (step > 0 && Math.abs(r.mmol - Prefs.f(c, "st_spoken_val", 0f)) >= step - 0.001) return null;
        return "ще не минуло " + Fmt.minutes(interval);
    }

    static String phrase(Context c, Reading r, boolean onDemand) {
        StringBuilder s = new StringBuilder(Fmt.value(c, r.mmol));
        if (Prefs.b(c, "speak_trend", true) && r.trend != Trend.NONE) s.append(", ").append(Trend.words(c, r.trend));
        long age = (System.currentTimeMillis() - r.time) / 60000;
        if (age >= 3 && (onDemand || Prefs.b(c, "speak_age", true))) s.append(", ").append(L.ago(c, age));
        return s.toString();
    }

    static void speakNow(Context c0, Runnable done) {
        Context c = c0.getApplicationContext();
        Reading r = last(c);
        Diary.log(c, "Сказати цукор на запит");
        Speaker.get(c).speak(r == null ? L.t(c, "no_data_yet") : phrase(c, r, true), done);
    }

    /** Тест з діагностики: нічого не зберігає і нікому не пересилає. */
    static void simulate(Context c) {
        Reading r = new Reading(7.2, Trend.UP, System.currentTimeMillis(), "тест");
        String why = whyNot(c, r);
        Diary.log(c, "Тест: правила кажуть — " + (why == null ? "сказати" : "мовчати, бо " + why));
        Speaker.get(c).speak(L.t(c, "test") + ". " + phrase(c, r, false) + (why == null ? "" : ". " + L.t(c, "test_silent")), null);
    }

    static void noDataCheck(Context c) {
        int n = Prefs.num(c, "nodata_min", 15);
        if (n <= 0) return;
        long t = Prefs.l(c, "st_last_time", 0);
        if (t == 0) return;
        long age = (System.currentTimeMillis() - t) / 60000;
        if (age < n) return;
        if (Prefs.b(c, "st_nodata_warned", false)) return;
        if (!Prefs.b(c, "speak_enabled", true) || Quiet.now(c)) return;
        Prefs.put(c, "st_nodata_warned", true);
        Diary.log(c, "Немає даних уже " + age + " хв");
        Speaker.get(c).speak(L.t(c, "nodata_speech", L.minutes(c, age)), null);
    }

    static String yes(boolean b) {
        return b ? "так" : "ні";
    }

    static String report(Context c) {
        long now = System.currentTimeMillis();
        StringBuilder s = new StringBuilder();
        s.append("Ніка Глюкоза ").append(BuildConfig.VERSION_NAME).append(" (код ").append(BuildConfig.VERSION_CODE).append(")\n");
        s.append("Репозиторій: ").append(BuildConfig.GH_REPO.isEmpty() ? "(не задано)" : BuildConfig.GH_REPO).append('\n');
        s.append("Телефон: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                .append(", Android ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        s.append("Час звіту: ").append(Fmt.dateTime(now)).append("\n\n");

        boolean jug;
        try { c.getPackageManager().getPackageInfo("tk.glucodata", 0); jug = true; } catch (Exception e) { jug = false; }
        s.append("Juggluco (tk.glucodata) знайдено: ").append(yes(jug)).append('\n');

        Reading r = last(c);
        if (r == null) s.append("Останнє значення: даних ще не було\n");
        else s.append("Останнє значення: ").append(Fmt.value(c, r.mmol)).append(' ').append(Fmt.unit(c)).append(", ")
                .append(Trend.words(r.trend)).append(", о ").append(Fmt.dateTime(r.time))
                .append(" (").append(Fmt.ago((now - r.time) / 60000)).append("), джерело ").append(r.source).append('\n');
        s.append("Отримано: xDrip ").append(Prefs.l(c, "st_cnt_xDrip", 0))
                .append(", Glucodata ").append(Prefs.l(c, "st_cnt_Glucodata", 0))
                .append(", LibreLink ").append(Prefs.l(c, "st_cnt_LibreLink", 0))
                .append(", сповіщення ").append(Prefs.l(c, "st_cnt_сповіщення", 0)).append('\n');

        long sp = Prefs.l(c, "st_spoken_time", 0);
        s.append("Останній раз сказала: ").append(sp == 0 ? "ще ні разу" : Fmt.dateTime(sp)).append('\n');
        s.append("Останній пропуск: ").append(Prefs.s(c, "st_skip_reason", "немає")).append('\n');
        s.append("Озвучення увімкнене: ").append(yes(Prefs.b(c, "speak_enabled", true)))
                .append(", як часто: ").append(Prefs.num(c, "speak_interval", 0) == 0 ? "кожне значення" : "раз на " + Fmt.minutes(Prefs.num(c, "speak_interval", 0)))
                .append('\n');
        s.append("Тихі години увімкнені: ").append(yes(Prefs.b(c, "quiet_on", false)))
                .append(", зараз тихо: ").append(yes(Quiet.now(c))).append('\n');
        s.append("Синтезатор: ").append(Speaker.get(c).statusText()).append("\n\n");
        s.append(Alarms.report(c)).append('\n');

        s.append("Служба у фоні: увімкнена в налаштуваннях ").append(yes(Prefs.b(c, "service_on", true)))
                .append(", працює зараз ").append(yes(GlucoseService.running != null)).append('\n');
        s.append("Сповіщення дозволені: ").append(yes(NotificationManagerCompat.from(c).areNotificationsEnabled())).append('\n');
        PowerManager pm = (PowerManager) c.getSystemService(Context.POWER_SERVICE);
        s.append("Без обмежень батареї: ").append(yes(pm != null && pm.isIgnoringBatteryOptimizations(c.getPackageName()))).append('\n');
        s.append("Запасний спосіб (читати сповіщення): увімкнено ").append(yes(Prefs.b(c, "notif_fallback", false)))
                .append(", доступ надано ").append(yes(NotificationManagerCompat.getEnabledListenerPackages(c).contains(c.getPackageName()))).append("\n\n");

        s.append("Telegram: увімкнено ").append(yes(Prefs.b(c, "tg_on", false)))
                .append(", токен ").append(Prefs.s(c, "tg_token", "").trim().isEmpty() ? "немає" : "є")
                .append(", останній результат: ").append(Prefs.s(c, "st_tg_result", "ще не надсилав")).append('\n');
        s.append("SMS: увімкнено ").append(yes(Prefs.b(c, "sms_on", false)))
                .append(", дозвіл ").append(yes(c.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED))
                .append(", останній результат: ").append(Prefs.s(c, "st_sms_result", "ще не надсилав")).append('\n');
        s.append("Межі: низький ").append(Prefs.s(c, "low", "3.9")).append(", високий ").append(Prefs.s(c, "high", "10.0"))
                .append(", стан зараз ").append(Prefs.s(c, "st_alert_state", "ok")).append("\n\n");

        long uc = Prefs.l(c, "st_upd_check", 0);
        s.append("Оновлення: автоматично ").append(yes(Prefs.b(c, "upd_auto", true)))
                .append(", остання перевірка ").append(uc == 0 ? "ще не було" : Fmt.dateTime(uc))
                .append(", результат: ").append(Prefs.s(c, "st_upd_result", "немає")).append('\n');
        s.append("Можна встановлювати оновлення: ").append(yes(c.getPackageManager().canRequestPackageInstalls())).append('\n');
        return s.toString();
    }
}

/** Пересилання родичам: Telegram і SMS. */
final class Forwarder {
    private Forwarder() {}

    static String state(Context c, Reading r) {
        double low = Prefs.dbl(c, "low", 3.9), high = Prefs.dbl(c, "high", 10.0);
        return r.mmol < low ? "low" : r.mmol > high ? "high" : "ok";
    }

    static String line(Context c, Reading r) {
        return Fmt.value(c, r.mmol) + " " + Fmt.unitL(c) + " " + Trend.arrow(r.trend) + " " + Trend.words(c, r.trend) + " (" + Fmt.time(r.time) + ")";
    }

    static void process(Context c, Reading r) {
        if (!Prefs.b(c, "tg_on", false) && !Prefs.b(c, "sms_on", false)) {
            Prefs.put(c, "st_alert_state", state(c, r));
            return;
        }
        Core.NET.execute(() -> {
            try {
                runFor(c, r);
            } catch (Exception e) {
                Diary.log(c, "Пересилання: помилка " + e);
            }
        });
    }

    private static void runFor(Context c, Reading r) {
        String st = state(c, r);
        // Version 6: warnings about low or high can be turned off; then that state counts as «ok».
        if (st.equals("low") && !Prefs.b(c, "fw_low_on", true)) st = "ok";
        if (st.equals("high") && !Prefs.b(c, "fw_high_on", true)) st = "ok";
        String prev = Prefs.s(c, "st_alert_state", "ok");
        long now = System.currentTimeMillis();
        boolean tgOn = Prefs.b(c, "tg_on", false), smsOn = Prefs.b(c, "sms_on", false);
        boolean tgAlerts = Prefs.b(c, "tg_alerts", true);
        String line = line(c, r);
        boolean alertSent = false;

        if (!st.equals("ok")) {
            String word = L.t(c, st.equals("low") ? "fw_low" : "fw_high") + ": ";
            if (tgOn && tgAlerts) {
                long rep = Prefs.num(c, "tg_repeat", 30) * 60_000L;
                if (!st.equals(prev) || now - Prefs.l(c, "st_tg_alert", 0) >= rep) {
                    if (tg(c, "⚠️ " + word + line)) Prefs.put(c, "st_tg_alert", now);
                    alertSent = true;
                }
            }
            if (smsOn) {
                long rep = Prefs.num(c, "sms_repeat", 30) * 60_000L;
                if (!st.equals(prev) || now - Prefs.l(c, "st_sms_alert", 0) >= rep) {
                    if (sms(c, word + plain(c, r))) Prefs.put(c, "st_sms_alert", now);
                }
            }
        } else if (!prev.equals("ok") && Prefs.b(c, "back_normal", true)) {
            if (tgOn && tgAlerts) {
                tg(c, "✅ " + L.t(c, "fw_ok") + ": " + line);
                alertSent = true;
            }
            if (smsOn) sms(c, L.t(c, "fw_ok") + ": " + plain(c, r));
        }
        Prefs.put(c, "st_alert_state", st);

        if (tgOn && !alertSent) {
            int iv = Prefs.num(c, "tg_interval", 0);
            if (iv > 0 && now - Prefs.l(c, "st_tg_reg", 0) >= iv * 60_000L - 20_000) {
                if (tg(c, "🩸 " + line)) Prefs.put(c, "st_tg_reg", now);
            }
        }
    }

    private static String plain(Context c, Reading r) {
        return Fmt.value(c, r.mmol) + " " + Fmt.unitL(c) + ", " + Trend.words(c, r.trend) + ", " + Fmt.time(r.time);
    }

    static boolean tg(Context c, String text) {
        String token = Prefs.s(c, "tg_token", "").trim();
        String chats = Prefs.s(c, "tg_chat", "").trim();
        if (token.isEmpty() || chats.isEmpty()) {
            Prefs.put(c, "st_tg_result", "не заповнено токен або chat id");
            Diary.log(c, "Telegram: не заповнено токен або chat id");
            return false;
        }
        boolean ok = false;
        for (String chat : chats.split("[,; ]+")) {
            if (chat.isEmpty()) continue;
            try {
                Http.Resp r = Http.request("https://api.telegram.org/bot" + token + "/sendMessage",
                        "chat_id=" + Http.enc(chat) + "&text=" + Http.enc(text));
                String res = r.code == 200 ? "OK" : "помилка " + r.code + " " + Http.shortText(r.body);
                Diary.log(c, "Telegram → " + chat + ": " + res);
                Prefs.put(c, "st_tg_result", res + " (" + Fmt.dateTime(System.currentTimeMillis()) + ")");
                if (r.code == 200) ok = true;
            } catch (Exception e) {
                Diary.log(c, "Telegram → " + chat + ": " + e);
                Prefs.put(c, "st_tg_result", e + " (" + Fmt.dateTime(System.currentTimeMillis()) + ")");
            }
        }
        return ok;
    }

    @SuppressWarnings("deprecation")
    static boolean sms(Context c, String text) {
        String nums = Prefs.s(c, "sms_numbers", "").trim();
        if (nums.isEmpty()) {
            Prefs.put(c, "st_sms_result", "не вписано номер");
            Diary.log(c, "SMS: не вписано номер");
            return false;
        }
        if (c.checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
            Prefs.put(c, "st_sms_result", "немає дозволу на SMS");
            Diary.log(c, "SMS: немає дозволу");
            return false;
        }
        SmsManager sm = Build.VERSION.SDK_INT >= 31 ? c.getSystemService(SmsManager.class) : SmsManager.getDefault();
        boolean ok = false;
        for (String n : nums.split("[,;]+")) {
            n = n.trim();
            if (n.isEmpty()) continue;
            String masked = n.length() > 4 ? "…" + n.substring(n.length() - 4) : n;
            try {
                ArrayList<String> parts = sm.divideMessage(text);
                sm.sendMultipartTextMessage(n, null, parts, null, null);
                ok = true;
                Diary.log(c, "SMS → " + masked + ": надіслано");
            } catch (Exception e) {
                Diary.log(c, "SMS → " + masked + ": " + e);
            }
        }
        Prefs.put(c, "st_sms_result", (ok ? "надіслано" : "помилка") + " (" + Fmt.dateTime(System.currentTimeMillis()) + ")");
        return ok;
    }

    /** Чати, які писали боту: [id, ім'я]. */
    static List<String[]> findChats(Context c) throws Exception {
        String token = Prefs.s(c, "tg_token", "").trim();
        if (token.isEmpty()) throw new Exception("Спершу впишіть токен бота");
        Http.Resp r = Http.request("https://api.telegram.org/bot" + token + "/getUpdates", null);
        if (r.code != 200) throw new Exception("Telegram відповів " + r.code + ": " + Http.shortText(r.body));
        JSONArray arr = new JSONObject(r.body).optJSONArray("result");
        Map<String, String> m = new LinkedHashMap<>();
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject u = arr.getJSONObject(i);
                JSONObject msg = u.optJSONObject("message");
                if (msg == null) msg = u.optJSONObject("channel_post");
                if (msg == null) continue;
                JSONObject chat = msg.optJSONObject("chat");
                if (chat == null) continue;
                String id = String.valueOf(chat.optLong("id"));
                String name = chat.optString("title", "");
                if (name.isEmpty()) name = (chat.optString("first_name", "") + " " + chat.optString("last_name", "")).trim();
                m.put(id, name);
            }
        }
        List<String[]> out = new ArrayList<>();
        for (Map.Entry<String, String> e : m.entrySet()) out.add(new String[]{e.getKey(), e.getValue()});
        Diary.log(c, "Telegram: знайдено чатів " + out.size());
        return out;
    }
}

/** Автооновлення з релізів GitHub. */
final class Updater {
    static final class Info {
        int code;
        String tag = "", apk = "", notes = "";
    }

    private Updater() {}

    static Info check(Context c) throws Exception {
        String repo = BuildConfig.GH_REPO;
        if (repo.isEmpty()) throw new Exception("у цій збірці не вказано репозиторій");
        Http.Resp r = Http.request("https://api.github.com/repos/" + repo + "/releases/latest", null);
        if (r.code != 200) throw new Exception("GitHub відповів " + r.code);
        JSONObject o = new JSONObject(r.body);
        Info i = new Info();
        i.tag = o.optString("tag_name", "");
        try { i.code = Integer.parseInt(i.tag.replaceAll("[^0-9]", "")); } catch (Exception e) { i.code = 0; }
        i.notes = o.optString("body", "");
        JSONArray a = o.optJSONArray("assets");
        if (a != null) {
            for (int k = 0; k < a.length(); k++) {
                JSONObject as = a.getJSONObject(k);
                if (as.optString("name", "").endsWith(".apk")) {
                    i.apk = as.optString("browser_download_url", "");
                    break;
                }
            }
        }
        String res = "на GitHub v" + i.code + ", тут v" + BuildConfig.VERSION_CODE;
        Prefs.put(c, "st_upd_result", res);
        Prefs.put(c, "st_upd_check", System.currentTimeMillis());
        Diary.log(c, "Оновлення: " + res);
        return i;
    }

    static void auto(Context c0, boolean force) {
        Context c = c0.getApplicationContext();
        if (!force && !Prefs.b(c, "upd_auto", true)) return;
        long last = Prefs.l(c, "st_upd_check", 0);
        if (!force && System.currentTimeMillis() - last < 6 * 3600_000L) return;
        Prefs.put(c, "st_upd_check", System.currentTimeMillis());
        Core.NET.execute(() -> {
            try {
                Info i = check(c);
                if (i.code > BuildConfig.VERSION_CODE && !i.apk.isEmpty()) notifyUpdate(c, i);
            } catch (Exception e) {
                Diary.log(c, "Оновлення: " + e.getMessage());
                Prefs.put(c, "st_upd_result", "помилка: " + e.getMessage());
            }
        });
    }

    static void notifyUpdate(Context c, Info i) {
        PendingIntent pi = PendingIntent.getActivity(c, 2, new Intent(c, UpdateActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification n = new Notification.Builder(c, "upd")
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(L.t(c, "upd_title"))
                .setContentText(L.t(c, "upd_text", i.code))
                .setContentIntent(pi)
                .setAutoCancel(true)
                .build();
        try {
            c.getSystemService(NotificationManager.class).notify(2, n);
            Diary.log(c, "Оновлення: показав сповіщення про версію " + i.code);
        } catch (Exception e) {
            Diary.log(c, "Оновлення: не вдалося показати сповіщення " + e);
        }
    }

    static File download(Context c, String url, Consumer<String> prog) throws Exception {
        File dir = new File(c.getCacheDir(), "update");
        //noinspection ResultOfMethodCallIgnored
        dir.mkdirs();
        File f = new File(dir, "NikaGlucose.apk");
        //noinspection ResultOfMethodCallIgnored
        f.delete();
        Diary.log(c, "Оновлення: завантажую " + url);
        HttpURLConnection h = (HttpURLConnection) new URL(url).openConnection();
        h.setInstanceFollowRedirects(true);
        h.setConnectTimeout(20000);
        h.setReadTimeout(60000);
        h.setRequestProperty("User-Agent", "NikaGlucose/" + BuildConfig.VERSION_CODE);
        int code = h.getResponseCode();
        if (code != 200) throw new Exception("сервер відповів " + code);
        long total = h.getContentLengthLong(), done = 0;
        int lastStep = -1;
        try (InputStream in = h.getInputStream(); FileOutputStream o = new FileOutputStream(f)) {
            byte[] buf = new byte[65536];
            int n;
            while ((n = in.read(buf)) > 0) {
                o.write(buf, 0, n);
                done += n;
                if (total > 0) {
                    int pct = (int) (done * 100 / total);
                    if (pct / 10 != lastStep) {
                        lastStep = pct / 10;
                        prog.accept("Завантажено " + pct + "%");
                    }
                }
            }
        }
        h.disconnect();
        Diary.log(c, "Оновлення: завантажено " + done + " байт");
        if (done < 100_000) throw new Exception("файл замалий (" + done + " байт)");
        return f;
    }

    static boolean install(Activity a, File f) {
        if (!a.getPackageManager().canRequestPackageInstalls()) {
            Diary.log(a, "Оновлення: немає дозволу встановлювати, відкриваю налаштування");
            a.startActivity(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + a.getPackageName())));
            return false;
        }
        Uri u = FileProvider.getUriForFile(a, a.getPackageName() + ".files", f);
        Intent i = new Intent(Intent.ACTION_VIEW)
                .setDataAndType(u, "application/vnd.android.package-archive")
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        Diary.log(a, "Оновлення: відкриваю системне встановлення");
        a.startActivity(i);
        return true;
    }
}
