package ua.nika.glucose;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import java.util.List;

/**
 * Версія 8: калібрування за глюкометром. Поправка додається в одному місці — на початку Core.onReading.
 * Правила і числа — у CalRules і CalLogic.
 */
final class Cal {
    private Cal() {}

    static boolean nika(Context c) {
        return "nika".equals(Prefs.s(c, "cal_owner", "none"));
    }

    /** Чи є збережене калібрування (воно може чекати на відповідь «той самий датчик?»). */
    static boolean has(Context c) {
        return nika(c) && Prefs.l(c, "st_cal_time", 0) > 0;
    }

    static boolean hold(Context c) {
        return has(c) && Prefs.b(c, "st_cal_hold", false);
    }

    /** Поправка, яка діє зараз. */
    static double offset(Context c, long now) {
        if (!has(c) || hold(c) || CalLogic.expired(Prefs.l(c, "st_cal_time", 0), now)) return 0;
        return Prefs.f(c, "st_cal_b", 0f);
    }

    static long sensorStart(Context c) {
        return Prefs.l(c, "st_cal_start", 0);
    }

    /** Нове число з датчика: чи той самий датчик, чи діє поправка; ставить r.mmol. */
    static void apply(Context c, Reading r, long lastTime) {
        try {
            watchSensor(c, r);
            if (has(c)) {
                long now = System.currentTimeMillis();
                if (CalLogic.expired(Prefs.l(c, "st_cal_time", 0), now)) drop(c, "минуло " + CalRules.LIFE_DAYS + " днів", "cal_over", null);
                else if (!hold(c) && CalLogic.gap(lastTime, r.time)) {
                    Prefs.put(c, "st_cal_hold", true);
                    Diary.log(c, "Калібрування призупинено: даних не було понад " + CalRules.GAP_MIN + " хвилин");
                    tell(c, L.t(c, "cal_over") + ". " + L.t(c, "cal_same_q"));
                }
            }
            r.mmol = CalLogic.apply(r.raw, offset(c, System.currentTimeMillis()));
        } catch (Exception e) {
            // Без поправки, але значення не губиться.
            r.mmol = r.raw;
            Diary.log(c, "Калібрування: помилка " + e);
        }
    }

    private static void watchSensor(Context c, Reading r) {
        boolean fresh = false;
        if (!r.sensor.isEmpty()) {
            String was = Prefs.s(c, "st_sensor_id", "");
            if (!was.isEmpty() && !was.equals(r.sensor)) fresh = true;
            if (!was.equals(r.sensor)) Prefs.put(c, "st_sensor_id", r.sensor);
        }
        if (r.sensorStart > 0) {
            long was = Prefs.l(c, "st_sensor_start", 0);
            if (was > 0 && Math.abs(was - r.sensorStart) > 3600_000L) fresh = true;
            if (was != r.sensorStart) Prefs.put(c, "st_sensor_start", r.sensorStart);
        }
        if (fresh) {
            Diary.log(c, "Juggluco передає інший датчик");
            drop(c, "інший датчик", "cal_over", L.t(c, "cal_new_seen"));
            Prefs.put(c, "st_cal_start", r.sensorStart > 0 ? r.sensorStart : r.time);
        } else if (r.sensorStart > 0 && Prefs.l(c, "st_cal_start", 0) == 0) {
            Prefs.put(c, "st_cal_start", r.sensorStart);
        }
    }

    /** Поправка перестає діяти: сказати й показати. */
    private static void drop(Context c, String why, String key, String more) {
        boolean had = has(c);
        Prefs.p(c).edit().remove("st_cal_b").remove("st_cal_time").remove("st_cal_hold").apply();
        if (!had) return;
        Diary.log(c, "Калібрування більше не діє: " + why);
        tell(c, L.t(c, key) + (more == null ? "" : ". " + more));
    }

    private static void tell(Context c, String text) {
        Prefs.put(c, "st_cal_note", text);
        PendingIntent pi = PendingIntent.getActivity(c, 30, new Intent(c, PageActivity.class).putExtra("page", "cal").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        try {
            c.getSystemService(NotificationManager.class).notify(5, new Notification.Builder(c, "info")
                    .setSmallIcon(R.drawable.ic_stat).setContentTitle(L.t(c, "p_cal")).setContentText(text)
                    .setStyle(new Notification.BigTextStyle().bigText(text)).setContentIntent(pi).setAutoCancel(true).build());
        } catch (Exception e) {
            Diary.log(c, "Калібрування: сповіщення " + e);
        }
        if (!Quiet.now(c)) Speaker.get(c).speak(text, null);
    }

    static void clearNote(Context c) {
        Prefs.put(c, "st_cal_note", "");
        try { c.getSystemService(NotificationManager.class).cancel(5); } catch (Exception ignored) { }
    }

    /** Відповідь на «Це той самий датчик?». */
    static void same(Context c, boolean yes) {
        clearNote(c);
        if (yes) {
            Prefs.put(c, "st_cal_hold", false);
            Diary.log(c, "Той самий датчик: калібрування діє далі");
            refreshLast(c);
        } else sensorNew(c, System.currentTimeMillis());
    }

    static void sensorNew(Context c, long start) {
        Prefs.p(c).edit().remove("st_cal_b").remove("st_cal_time").remove("st_cal_hold").putLong("st_cal_start", start).apply();
        clearNote(c);
        Diary.log(c, "Новий датчик, початок " + Fmt.dateTime(start) + ", поправка 0");
        Events.add(c, new Event(System.currentTimeMillis(), Event.SENSOR, Double.NaN, L.t(c, "cal_new")));
        refreshLast(c);
    }

    static List<Reading> points(Context c) {
        return Journal.since(c, System.currentTimeMillis() - 20 * 60_000L);
    }

    static int check(Context c) {
        return CalLogic.check(points(c), System.currentTimeMillis(), sensorStart(c));
    }

    static String why(Context c, int code) {
        switch (code) {
            case CalLogic.NO_DATA: return L.t(c, "cal_no_data");
            case CalLogic.CHANGING: return L.t(c, "cal_changing");
            case CalLogic.NEW_SENSOR: return L.t(c, "cal_new_wait");
            default: return L.t(c, "cal_can");
        }
    }

    static void set(Context c, double meter, double sensor) {
        double b = meter - sensor;
        Prefs.p(c).edit().putFloat("st_cal_b", (float) b).putLong("st_cal_time", System.currentTimeMillis()).remove("st_cal_hold").apply();
        clearNote(c);
        Diary.log(c, "Калібрування: глюкометр " + Fmt.value(c, meter) + ", датчик " + Fmt.value(c, sensor) + ", поправка " + Fmt.signed(c, b));
        note(c, meter, sensor, b);
        refreshLast(c);
    }

    /** Замір іде в щоденник подій, навіть якщо поправки не додали (b = NaN). */
    static void note(Context c, double meter, double sensor, double b) {
        Events.add(c, new Event(System.currentTimeMillis(), Event.FINGER, meter,
                String.format(java.util.Locale.US, "cal:%.2f:%s", sensor, Double.isNaN(b) ? "" : String.format(java.util.Locale.US, "%.2f", b))));
    }

    static void cancel(Context c) {
        Prefs.p(c).edit().remove("st_cal_b").remove("st_cal_time").remove("st_cal_hold").apply();
        clearNote(c);
        Diary.log(c, "Калібрування скасовано");
        refreshLast(c);
    }

    /** Показати поточне число вже з новою поправкою. Записи журналу не змінюються. */
    static void refreshLast(Context c) {
        Reading r = Core.last(c);
        if (r != null) Prefs.put(c, "st_last_val", (float) CalLogic.apply(r.raw, offset(c, System.currentTimeMillis())));
        GlucoseService.refresh(c);
        GlucoseWidget.updateAll(c);
    }

    static String report(Context c) {
        long t = Prefs.l(c, "st_cal_time", 0), s = sensorStart(c);
        return "Калібрує: " + Prefs.s(c, "cal_owner", "none") + (has(c) ? ", поправка " + Prefs.f(c, "st_cal_b", 0f) + " від " + Fmt.dateTime(t) + (hold(c) ? ", чекає відповіді про датчик" : "") : ", поправки немає")
                + ", початок датчика " + (s == 0 ? "невідомий" : Fmt.dateTime(s)) + "\n";
    }
}

/** Щоденник подій: доступ з Android. */
final class Events {
    private static EventStore store;

    private Events() {}

    static synchronized EventStore store(Context c) {
        if (store == null) store = new EventStore(c.getApplicationContext().getFilesDir());
        return store;
    }

    static boolean add(Context c, Event e) {
        try {
            store(c).add(e);
            Diary.log(c, "Щоденник подій: записано " + e.kind);
            return true;
        } catch (Exception x) {
            Diary.log(c, "Щоденник подій: помилка запису " + x);
            return false;
        }
    }

    static List<Event> all(Context c) {
        try {
            return store(c).all();
        } catch (Exception x) {
            Diary.log(c, "Щоденник подій: помилка читання " + x);
            return new java.util.ArrayList<>();
        }
    }

    static String num(Context c, double v) {
        String s = v == Math.rint(v) ? String.valueOf((long) v) : String.format(java.util.Locale.US, "%.1f", v);
        return "en".equals(L.code(c)) ? s : s.replace('.', ',');
    }

    /** «Короткий інсулін, 6 одиниць». */
    static String words(Context c, Event e) {
        StringBuilder s = new StringBuilder(L.t(c, "ev_" + e.kind));
        if (e.kind.equals(Event.FINGER)) {
            s.append(", ").append(Fmt.value(c, e.num)).append(' ').append(Fmt.unitL(c));
            if (e.text.startsWith("cal:")) {
                String[] p = e.text.split(":", -1);
                try {
                    s.append(", ").append(L.t(c, "cal_row_sensor", Fmt.value(c, Double.parseDouble(p[1]))));
                    if (!p[2].isEmpty()) s.append(", ").append(L.t(c, "cal_row_b", Fmt.signed(c, Double.parseDouble(p[2]))));
                } catch (Exception ignored) {
                }
                return s.toString();
            }
        } else if (!Double.isNaN(e.num)) {
            String f = e.kind.equals(Event.CARBS) ? "pl_gram" : e.kind.equals(Event.MOVE) ? "pl_min" : e.kind.equals(Event.SHORT) || e.kind.equals(Event.LONG) ? "pl_unit" : "";
            s.append(", ").append(num(c, e.num)).append(f.isEmpty() ? "" : " " + L.form(c, e.num, f));
        }
        if (!e.text.isEmpty()) s.append(", ").append(e.text);
        return s.toString();
    }

    /** Улюблені страви: назва → грами вуглеводів. */
    static java.util.Map<String, Double> foods(Context c) {
        java.util.Map<String, Double> m = new java.util.LinkedHashMap<>();
        for (String s : Prefs.s(c, "ev_foods", "").split("\n")) {
            int i = s.lastIndexOf('\t');
            if (i <= 0) continue;
            try { m.put(s.substring(0, i), Double.parseDouble(s.substring(i + 1))); } catch (Exception ignored) { }
        }
        return m;
    }

    static void saveFoods(Context c, java.util.Map<String, Double> m) {
        StringBuilder b = new StringBuilder();
        for (java.util.Map.Entry<String, Double> e : m.entrySet()) b.append(e.getKey().replace('\t', ' ').replace('\n', ' ')).append('\t').append(e.getValue()).append('\n');
        Prefs.put(c, "ev_foods", b.toString());
    }

    /** «Після гречки піднявся на 2,5», або null. */
    static String after(Context c, Event e) {
        if (!e.kind.equals(Event.CARBS) && !e.kind.equals(Event.FOOD)) return null;
        long end = e.time + 2 * 3600_000L;
        if (System.currentTimeMillis() < end) return null;
        double d = Stats.rise(Journal.range(c, e.time - 30 * 60_000L, end), e.time);
        if (Double.isNaN(d)) return null;
        return d >= 0.1 ? L.t(c, "ev_after_up", Fmt.value(c, d)) : L.t(c, "ev_after_no");
    }
}
