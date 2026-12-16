package ua.nika.glucose;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.os.VibrationEffect;
import android.os.Vibrator;

/**
 * Version 4: alarms. Very low, low, high, fast fall, fast rise and no data, each with its own level,
 * melody (a file of the person or a sound of the phone), volume, vibration and repeat. The alarm sounds
 * through the alarm channel, so it is heard in silent and Do not disturb mode too. It is stopped or
 * snoozed from the alarm screen (also on the locked screen) or the notification.
 */
final class Alarms {
    static final String[] TYPES = {"ulow", "low", "high", "fall", "rise", "nodata"};
    static final int NOTIF_ID = 3;
    static final Handler H = new Handler(Looper.getMainLooper());

    static volatile String sounding = null;
    static volatile boolean testing = false;
    static volatile String text = "";

    private Alarms() {}

    static String title(String t) {
        switch (t) {
            case "ulow": return "Дуже низький цукор";
            case "low": return "Низький цукор";
            case "high": return "Високий цукор";
            case "fall": return "Цукор швидко падає";
            case "rise": return "Цукор швидко росте";
            default: return "Немає даних";
        }
    }

    /** Version 5: the title in the language of the app (the diary keeps title(t) in Ukrainian). */
    static String title(Context c, String t) {
        return L.t(c, "al_" + t);
    }

    static boolean defOn(String t) {
        return !t.equals("fall") && !t.equals("rise");
    }

    static String defLevel(String t) {
        switch (t) {
            case "ulow": return "3.1";
            case "low": return "3.9";
            case "high": return "10.0";
            case "nodata": return "20";
            default: return "2";
        }
    }

    static String defRepeat(String t) {
        return t.equals("ulow") ? "10" : "30";
    }

    static int[] snoozeChoices(String t) {
        return t.equals("ulow") ? new int[]{5, 10, 15} : new int[]{5, 10, 15, 30, 60, 120};
    }

    static boolean on(Context c, String t) {
        return Prefs.b(c, "al_" + t + "_on", defOn(t));
    }

    static double level(Context c, String t) {
        return Prefs.dbl(c, "al_" + t + "_level", Double.parseDouble(defLevel(t)));
    }

    private static boolean fast(Context c, String t, Reading r) {
        boolean onlyFastest = "2".equals(Prefs.s(c, "al_" + t + "_level", "2"));
        if (t.equals("fall")) return r.trend == Trend.DOWN2 || (!onlyFastest && r.trend == Trend.DOWN);
        return r.trend == Trend.UP2 || (!onlyFastest && r.trend == Trend.UP);
    }

    /** The alarm that this value calls for, the most urgent first; null when none. */
    static String condition(Context c, Reading r) {
        if (on(c, "ulow") && r.mmol < level(c, "ulow")) return "ulow";
        if (on(c, "low") && r.mmol < level(c, "low")) return "low";
        if (on(c, "high") && r.mmol > level(c, "high")) return "high";
        if (on(c, "fall") && fast(c, "fall", r)) return "fall";
        if (on(c, "rise") && fast(c, "rise", r)) return "rise";
        return null;
    }

    static String phrase(Context c, String t, Reading r) {
        String s = title(c, t) + ": " + Fmt.value(c, r.mmol);
        if (r.trend != Trend.NONE) s += ", " + Trend.words(c, r.trend);
        return s;
    }

    private static void clear(Context c, String t) {
        Prefs.p(c).edit().remove("st_al_" + t + "_snooze").remove("st_al_" + t + "_next").apply();
    }

    /** A new value: stops an alarm that is over, starts the one that is needed. */
    static void onReading(Context c0, Reading r) {
        Context c = c0.getApplicationContext();
        try {
            String cond = condition(c, r);
            for (String t : TYPES) {
                if (t.equals("nodata")) continue;
                if (!t.equals(cond)) clear(c, t);
            }
            clear(c, "nodata");
            String s = sounding;
            if (s != null && !testing && !s.equals(cond)) {
                Diary.log(c, "Тривога «" + title(s) + "» зупинена: " + (cond == null ? "значення повернулось у межі" : "тепер " + title(cond)));
                stopSound(c);
            }
            if (cond != null) maybeFire(c, cond, phrase(c, cond, r));
        } catch (Exception e) {
            Diary.log(c, "Тривоги: помилка " + e);
        }
    }

    private static void maybeFire(Context c, String t, String what) {
        long now = System.currentTimeMillis();
        if (t.equals(sounding)) return;
        if (now < Prefs.l(c, "st_al_" + t + "_snooze", 0)) return;
        if (now < Prefs.l(c, "st_al_" + t + "_next", 0)) return;
        if (Quiet.now(c) && !Prefs.b(c, "al_quiet_wake", true)) {
            Diary.v(c, "Тривога «" + title(t) + "» не звучить: тихі години");
            return;
        }
        fire(c, t, what, false);
    }

    /** Every minute from the service: no data, and a snooze that has ended while the value is still out. */
    static void tick(Context c0) {
        Context c = c0.getApplicationContext();
        try {
            long now = System.currentTimeMillis();
            Reading r = Core.last(c);
            if (r != null && now - r.time < 10 * 60_000L) {
                String cond = condition(c, r);
                if (cond != null) maybeFire(c, cond, phrase(c, cond, r));
            }
            if (on(c, "nodata") && r != null) {
                long min = Math.max(5, (long) level(c, "nodata"));
                long age = (now - r.time) / 60000;
                if (age >= min) maybeFire(c, "nodata", L.t(c, "nodata_speech", L.minutes(c, age)));
            }
        } catch (Exception e) {
            Diary.log(c, "Тривоги: помилка " + e);
        }
    }

    private static final Runnable AUTO_STOP = () -> {
        Context c = App.ctx;
        if (c != null && sounding != null) {
            if (AlarmOverlay.shown() && Prefs.b(c, "al_window_wait", true)) {
                // Version 7: the melody stops, but the window over the apps waits for an answer.
                Diary.log(c, "Тривога звучала дозволений час: мелодія замовкла, вікно чекає на відповідь");
                AlarmPlayer.stop(c);
                AlarmOverlay.silent(c);
            } else {
                Diary.log(c, "Тривога звучала найдовше дозволений час, зупиняю");
                stop(c);
            }
        }
    };

    static void fire(Context c0, String t, String what, boolean test) {
        Context c = c0.getApplicationContext();
        if (sounding != null) stopSound(c);
        sounding = t;
        testing = test;
        text = what;
        Prefs.put(c, "st_al_last", title(t) + " о " + Fmt.time(System.currentTimeMillis()) + (test ? " (перевірка)" : ""));
        Diary.log(c, "ТРИВОГА: " + what + (test ? " (перевірка)" : ""));
        showNotification(c, t, what);
        AlarmOverlay.show(c, t, what);
        AlarmPlayer.start(c, t, Prefs.b(c, "al_speak", true) ? what : null);
        // Version 6: each alarm has its own ring time, from 10 seconds to 10 minutes. It is counted from the
        // start of the melody (armAutoStop); this is a fallback in case the melody does not start.
        int sec = ringSeconds(c, t);
        H.removeCallbacks(AUTO_STOP);
        if (sec > 0) H.postDelayed(AUTO_STOP, sec * 1000L + (Prefs.b(c, "al_speak", true) ? 10_000L : 0));
    }

    /** Version 6: how long this alarm sounds, in seconds; 0 = until stopped. */
    static int ringSeconds(Context c, String t) {
        String v = Prefs.s(c, "al_" + t + "_ring", "");
        if (v.isEmpty()) {
            int old = Prefs.num(c, "al_maxring", 10);   // the common setting of version 4 and 5
            return old * 60;
        }
        try {
            return Integer.parseInt(v);
        } catch (Exception e) {
            return 600;
        }
    }

    /** Version 6: the melody has started: it sounds the chosen time from now. */
    static void armAutoStop(Context c, String t) {
        int sec = ringSeconds(c, t);
        H.removeCallbacks(AUTO_STOP);
        if (sec > 0) H.postDelayed(AUTO_STOP, sec * 1000L);
    }

    /** Stops the sound only (the state of the alarm is kept). */
    static void stopSound(Context c) {
        sounding = null;
        H.removeCallbacks(AUTO_STOP);
        AlarmPlayer.stop(c);
        try {
            c.getSystemService(NotificationManager.class).cancel(NOTIF_ID);
        } catch (Exception ignored) {
        }
        AlarmActivity.closeIfOpen();
        AlarmOverlay.hide(c);
    }

    /** «Зупинити»: the alarm comes again after the repeat time if the value is still out. */
    static void stop(Context c0) {
        Context c = c0.getApplicationContext();
        String t = sounding;
        boolean test = testing;
        stopSound(c);
        if (t == null) return;
        if (!test) {
            int rep = Prefs.num(c, "al_" + t + "_repeat", Integer.parseInt(defRepeat(t)));
            long next = rep <= 0 ? Long.MAX_VALUE : System.currentTimeMillis() + rep * 60_000L;
            Prefs.put(c, "st_al_" + t + "_next", next);
            Diary.log(c, "Тривогу «" + title(t) + "» зупинено" + (rep <= 0 ? ", до повернення в межі" : ", повтор через " + Fmt.minutes(rep)));
        } else {
            Diary.log(c, "Перевірку тривоги зупинено");
        }
    }

    /** «Відкласти»: silent for [minutes], then again if the value is still out. */
    static void snooze(Context c0, int minutes) {
        Context c = c0.getApplicationContext();
        String t = sounding;
        boolean test = testing;
        stopSound(c);
        if (t == null || test) return;
        Prefs.put(c, "st_al_" + t + "_snooze", System.currentTimeMillis() + minutes * 60_000L);
        Prefs.put(c, "st_al_" + t + "_next", 0L);
        Diary.log(c, "Тривогу «" + title(t) + "» відкладено на " + Fmt.minutes(minutes));
    }

    static int defaultSnooze(Context c, String t) {
        int want = Prefs.num(c, "al_snooze_def", 15);
        int[] ch = snoozeChoices(t);
        int best = ch[0];
        for (int m : ch) if (m <= want) best = m;
        return best;
    }

    private static void showNotification(Context c, String t, String what) {
        try {
            Intent open = new Intent(c, AlarmActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_NO_USER_ACTION);
            PendingIntent full = PendingIntent.getActivity(c, 10, open, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent stop = PendingIntent.getBroadcast(c, 11,
                    new Intent(c, AlarmReceiver.class).setAction(AlarmReceiver.STOP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            int m = defaultSnooze(c, t);
            PendingIntent sn = PendingIntent.getBroadcast(c, 12,
                    new Intent(c, AlarmReceiver.class).setAction(AlarmReceiver.SNOOZE).putExtra("min", m),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            Icon icon = Icon.createWithResource(c, R.drawable.ic_stat);
            Notification n = new Notification.Builder(c, "alarm")
                    .setSmallIcon(R.drawable.ic_stat)
                    .setContentTitle(title(c, t))
                    .setContentText(what)
                    .setCategory(Notification.CATEGORY_ALARM)
                    .setOngoing(true)
                    .setContentIntent(full)
                    .setFullScreenIntent(full, true)
                    .addAction(new Notification.Action.Builder(icon, L.t(c, "al_stop"), stop).build())
                    .addAction(new Notification.Action.Builder(icon, L.t(c, "al_snooze", L.minutes(c, m)), sn).build())
                    .build();
            c.getSystemService(NotificationManager.class).notify(NOTIF_ID, n);
        } catch (Exception e) {
            Diary.log(c, "Тривога: не вдалося показати сповіщення " + e);
        }
        // The alarm screen at once when the phone allows it (the full screen notification may be off).
        try {
            c.startActivity(new Intent(c, AlarmActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception ignored) {
        }
    }

    static boolean fullScreenAllowed(Context c) {
        if (Build.VERSION.SDK_INT < 34) return true;
        try {
            return c.getSystemService(NotificationManager.class).canUseFullScreenIntent();
        } catch (Exception e) {
            return true;
        }
    }

    static String report(Context c) {
        StringBuilder s = new StringBuilder();
        for (String t : TYPES) {
            s.append(title(t)).append(": ").append(on(c, t) ? "увімкнено" : "вимкнено");
            long sn = Prefs.l(c, "st_al_" + t + "_snooze", 0), nx = Prefs.l(c, "st_al_" + t + "_next", 0);
            long now = System.currentTimeMillis();
            if (sn > now) s.append(", відкладено до ").append(Fmt.time(sn));
            if (nx == Long.MAX_VALUE) s.append(", зупинено до повернення в межі");
            else if (nx > now) s.append(", повтор не раніше ").append(Fmt.time(nx));
            String name = Prefs.s(c, "al_" + t + "_sound_name", "");
            s.append(", мелодія ").append(name.isEmpty() ? "стандартний будильник" : name).append('\n');
        }
        s.append("Звучить зараз: ").append(sounding == null ? "ні" : title(sounding)).append('\n');
        s.append("Остання тривога: ").append(Prefs.s(c, "st_al_last", "ще не було")).append('\n');
        s.append("Тривога на заблокованому екрані дозволена: ").append(Core.yes(fullScreenAllowed(c))).append('\n');
        s.append("Показ поверх інших додатків дозволено: ").append(Core.yes(AlarmOverlay.allowed(c)))
                .append(", вікно зараз: ").append(Core.yes(AlarmOverlay.shown())).append('\n');
        return s.toString();
    }
}

/** Plays the melody of an alarm through the alarm channel, with vibration. */
final class AlarmPlayer {
    private static MediaPlayer mp;
    private static MediaPlayer preview;
    private static Vibrator vib;
    private static int savedVolume = -1;

    private AlarmPlayer() {}

    static Uri uri(Context c, String t) {
        String s = Prefs.s(c, "al_" + t + "_sound", "");
        if (!s.isEmpty()) return Uri.parse(s);
        Uri d = RingtoneManager.getActualDefaultRingtoneUri(c, RingtoneManager.TYPE_ALARM);
        if (d == null) d = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM);
        if (d == null) d = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE);
        return d;
    }

    private static MediaPlayer make(Context c, Uri u, float volume, boolean loop) throws Exception {
        MediaPlayer p = new MediaPlayer();
        p.setAudioAttributes(new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build());
        p.setDataSource(c, u);
        p.setLooping(loop);
        p.setVolume(volume, volume);
        p.setWakeMode(c, PowerManager.PARTIAL_WAKE_LOCK);
        p.prepare();
        p.start();
        return p;
    }

    static synchronized void start(Context c0, String t, String speakFirst) {
        Context c = c0.getApplicationContext();
        stop(c);
        if (Prefs.b(c, "al_maxvol", false)) {
            try {
                AudioManager am = c.getSystemService(AudioManager.class);
                savedVolume = am.getStreamVolume(AudioManager.STREAM_ALARM);
                am.setStreamVolume(AudioManager.STREAM_ALARM, am.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0);
            } catch (Exception e) {
                savedVolume = -1;
            }
        }
        if (Prefs.b(c, "al_" + t + "_vib", true)) {
            try {
                vib = c.getSystemService(Vibrator.class);
                if (vib != null) vib.vibrate(VibrationEffect.createWaveform(new long[]{0, 800, 600}, 0),
                        new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
            } catch (Exception ignored) {
            }
        }
        Runnable play = () -> {
            synchronized (AlarmPlayer.class) {
                if (!t.equals(Alarms.sounding) || mp != null) return;
                float v = Prefs.num(c, "al_" + t + "_vol", 100) / 100f;
                try {
                    mp = make(c, uri(c, t), v, true);
                    Alarms.armAutoStop(c, t);
                } catch (Exception e) {
                    Diary.log(c, "Тривога: мелодію не вдалося відтворити (" + e + "), граю стандартну");
                    try {
                        mp = make(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), v, true);
                        Alarms.armAutoStop(c, t);
                    } catch (Exception e2) {
                        Diary.log(c, "Тривога: і стандартна не грає: " + e2);
                    }
                }
            }
        };
        if (speakFirst != null) {
            Speaker.get(c).speakAlarm(speakFirst, play);
            Alarms.H.postDelayed(play, 8000);
        } else {
            play.run();
        }
    }

    static synchronized void stop(Context c) {
        if (mp != null) {
            try { mp.stop(); } catch (Exception ignored) { }
            try { mp.release(); } catch (Exception ignored) { }
            mp = null;
        }
        if (vib != null) {
            try { vib.cancel(); } catch (Exception ignored) { }
            vib = null;
        }
        if (savedVolume >= 0) {
            try {
                c.getSystemService(AudioManager.class).setStreamVolume(AudioManager.STREAM_ALARM, savedVolume, 0);
            } catch (Exception ignored) {
            }
            savedVolume = -1;
        }
    }

    /** Listening in the settings: up to 15 seconds or until stopped. */
    static synchronized boolean preview(Context c, String t) {
        stopPreview();
        try {
            preview = make(c.getApplicationContext(), uri(c, t), Prefs.num(c, "al_" + t + "_vol", 100) / 100f, true);
            Alarms.H.postDelayed(AlarmPlayer::stopPreview, 15000);
            return true;
        } catch (Exception e) {
            Diary.log(c, "Прослуховування мелодії: " + e);
            return false;
        }
    }

    static synchronized void stopPreview() {
        if (preview != null) {
            try { preview.stop(); } catch (Exception ignored) { }
            try { preview.release(); } catch (Exception ignored) { }
            preview = null;
        }
    }
}
