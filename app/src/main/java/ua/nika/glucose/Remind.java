package ua.nika.glucose;

import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** Версія 8: нагадування і ранковий підсумок. Час кожного зберігається, тож переживає перезавантаження й оновлення. */
final class Remind {
    static final String FIRE = "ua.nika.glucose.REMIND", DONE = "ua.nika.glucose.REMIND_DONE", LATER = "ua.nika.glucose.REMIND_LATER", SKIP = "ua.nika.glucose.REMIND_SKIP";
    static final String[] KINDS = {"meds", "check", "sensor", "other"};
    static final int MORNING = 1, LOW = 2;

    static final class Item {
        int id, hour, min, days = 127, every = 14;
        String kind = "meds", text = "", mode = RemindLogic.DAYS;
        boolean on = true;
        long start, due;

        String name(Context c) {
            return text.isEmpty() ? L.t(c, "rm_" + kind) : text;
        }
    }

    private Remind() {}

    static synchronized List<Item> all(Context c) {
        List<Item> l = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(Prefs.s(c, "reminders", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.getJSONObject(i);
                Item m = new Item();
                m.id = o.optInt("id");
                m.hour = o.optInt("h");
                m.min = o.optInt("m");
                m.days = o.optInt("days", 127);
                m.every = o.optInt("every", 14);
                m.kind = o.optString("kind", "other");
                m.text = o.optString("text", "");
                m.mode = o.optString("mode", RemindLogic.DAYS);
                m.on = o.optBoolean("on", true);
                m.start = o.optLong("start", 0);
                m.due = o.optLong("due", 0);
                l.add(m);
            }
        } catch (Exception e) {
            Diary.log(c, "Нагадування: " + e);
        }
        return l;
    }

    private static synchronized void save(Context c, List<Item> l) {
        JSONArray a = new JSONArray();
        try {
            for (Item m : l) a.put(new JSONObject().put("id", m.id).put("h", m.hour).put("m", m.min).put("days", m.days).put("every", m.every)
                    .put("kind", m.kind).put("text", m.text).put("mode", m.mode).put("on", m.on).put("start", m.start).put("due", m.due));
            Prefs.put(c, "reminders", a.toString());
        } catch (Exception e) {
            Diary.log(c, "Нагадування: " + e);
        }
    }

    static void put(Context c, Item m) {
        List<Item> l = all(c);
        long now = System.currentTimeMillis();
        if (m.id == 0) {
            m.id = 10;
            for (Item x : l) m.id = Math.max(m.id, x.id + 1);
        }
        if (m.start == 0) m.start = now;
        m.due = m.on ? RemindLogic.next(m.mode, m.hour, m.min, m.days, m.every, m.start, now) : 0;
        l.removeIf(x -> x.id == m.id);
        l.add(m);
        l.sort((a, b) -> a.hour * 60 + a.min - b.hour * 60 - b.min);
        save(c, l);
        arm(c, m.id, m.due);
    }

    static void delete(Context c, int id) {
        List<Item> l = all(c);
        l.removeIf(x -> x.id == id);
        save(c, l);
        arm(c, id, 0);
    }

    private static PendingIntent fire(Context c, int id) {
        return PendingIntent.getBroadcast(c, 5000 + id, new Intent(c, AlarmReceiver.class).setAction(FIRE).putExtra("id", id),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    /** at == 0 — зняти. */
    private static void arm(Context c, int id, long at) {
        try {
            AlarmManager am = c.getSystemService(AlarmManager.class);
            PendingIntent pi = fire(c, id);
            am.cancel(pi);
            if (at <= 0) return;
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
                PendingIntent show = PendingIntent.getActivity(c, 44, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                am.setAlarmClock(new AlarmManager.AlarmClockInfo(at, show), pi);
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                Diary.log(c, "Нагадування: немає дозволу на точний час, може запізнитися");
            }
        } catch (Exception e) {
            Diary.log(c, "Нагадування: таймер " + e);
        }
    }

    /** Після запуску, перезавантаження, оновлення, зміни часу. Пропущене за останні 12 годин показується одразу. */
    static void restore(Context c) {
        try {
            long now = System.currentTimeMillis();
            List<Item> l = all(c);
            boolean ch = false;
            for (Item m : l) {
                if (!m.on) continue;
                if (m.due > 0 && m.due <= now) {
                    if (now - m.due < 12 * 3600_000L) {
                        Diary.log(c, "Нагадування пропущене, показую зараз");
                        show(c, m.id, m.name(c));
                    }
                    after(m, now);
                    ch = true;
                } else if (m.due > 0 && !m.mode.equals(RemindLogic.ONCE)) {
                    long d = RemindLogic.next(m.mode, m.hour, m.min, m.days, m.every, m.start, now);
                    if (d != m.due) {
                        m.due = d;
                        ch = true;
                    }
                }
                arm(c, m.id, m.due);
            }
            if (ch) save(c, l);
            morning(c);
            long low = Prefs.l(c, "st_low_check", 0);
            if (low > now) arm(c, LOW, low);
        } catch (Exception e) {
            Diary.log(c, "Нагадування: " + e);
        }
    }

    private static void after(Item m, long now) {
        if (m.mode.equals(RemindLogic.ONCE)) {
            m.on = false;
            m.due = 0;
        } else m.due = RemindLogic.next(m.mode, m.hour, m.min, m.days, m.every, m.start, now);
    }

    static void morning(Context c) {
        int t = Quiet.parse(Prefs.s(c, "morning_time", "08:00"));
        long at = 0;
        if (Prefs.b(c, "morning_on", false) && t >= 0) at = RemindLogic.next(RemindLogic.DAYS, t / 60, t % 60, 127, 0, 0, System.currentTimeMillis());
        arm(c, MORNING, at);
    }

    /** Почався низький: за бажанням через 15 хвилин нагадати перевірити. Один раз на епізод. */
    static void afterLow(Context c) {
        long now = System.currentTimeMillis();
        boolean episode = now - Prefs.l(c, "st_low_seen", 0) > 30 * 60_000L;
        Prefs.put(c, "st_low_seen", now);
        if (!episode || !Prefs.b(c, "rm_after_low", false)) return;
        Prefs.put(c, "st_low_check", now + 15 * 60_000L);
        arm(c, LOW, now + 15 * 60_000L);
    }

    static void onAction(Context c, Intent i) {
        int id = i.getIntExtra("id", 0);
        String a = i.getAction();
        if (FIRE.equals(a)) {
            if (id == MORNING) {
                morning(c);
                Speaker.get(c).speak(Ask.morning(c), null);
                return;
            }
            if (id == LOW) {
                Prefs.put(c, "st_low_check", 0L);
                show(c, LOW, L.t(c, "rm_check"));
                return;
            }
            List<Item> l = all(c);
            for (Item m : l) if (m.id == id && m.on) {
                show(c, id, m.name(c));
                after(m, System.currentTimeMillis());
                save(c, l);
                arm(c, id, m.due);
                return;
            }
            // «Через 10 хвилин» для разового нагадування.
            String t = i.getStringExtra("text");
            if (t != null) show(c, id, t);
            return;
        }
        try { c.getSystemService(NotificationManager.class).cancel(6000 + id); } catch (Exception ignored) { }
        String text = i.getStringExtra("text");
        if (LATER.equals(a)) {
            try {
                AlarmManager am = c.getSystemService(AlarmManager.class);
                PendingIntent pi = PendingIntent.getBroadcast(c, 7000 + id, new Intent(c, AlarmReceiver.class).setAction(FIRE).putExtra("id", 100000 + id).putExtra("text", text == null ? "" : text),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                long at = System.currentTimeMillis() + 10 * 60_000L;
                if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
                else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi);
            } catch (Exception e) {
                Diary.log(c, "Нагадування: " + e);
            }
        }
        Diary.log(c, "Нагадування: " + (DONE.equals(a) ? "зроблено" : LATER.equals(a) ? "через 10 хвилин" : "пропущено"));
    }

    private static void show(Context c, int id, String text) {
        try {
            int nid = id >= 100000 ? id - 100000 : id;
            Icon ic = Icon.createWithResource(c, R.drawable.ic_stat);
            Notification.Builder b = new Notification.Builder(c, "remind").setSmallIcon(R.drawable.ic_stat).setContentTitle(L.t(c, "rm_title")).setContentText(text)
                    .setCategory(Notification.CATEGORY_REMINDER).setVisibility(Notification.VISIBILITY_PUBLIC)
                    .setContentIntent(PendingIntent.getActivity(c, 44, new Intent(c, MainActivity.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            String[] act = {DONE, LATER, SKIP}, name = {"rm_done", "rm_later", "rm_skip"};
            for (int k = 0; k < 3; k++) b.addAction(new Notification.Action.Builder(ic, L.t(c, name[k]), PendingIntent.getBroadcast(c, 8000 + nid * 3 + k,
                    new Intent(c, AlarmReceiver.class).setAction(act[k]).putExtra("id", nid).putExtra("text", text), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)).build());
            c.getSystemService(NotificationManager.class).notify(6000 + nid, b.build());
        } catch (Exception e) {
            Diary.log(c, "Нагадування: сповіщення " + e);
        }
        Diary.log(c, "Нагадування показано");
        if (Alarms.sounding == null) Speaker.get(c).speak(L.t(c, "rm_title") + ": " + text, null);
    }

    static String report(Context c) {
        return "Нагадувань: " + all(c).size() + ", ранковий підсумок " + Core.yes(Prefs.b(c, "morning_on", false)) + "\n";
    }
}
