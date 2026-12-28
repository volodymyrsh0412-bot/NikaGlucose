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
import android.os.SystemClock;
import android.os.Vibrator;

import java.util.ArrayList;
import java.util.List;

/**
 * Version 4: alarms. Very low, low, high, fast fall, fast rise and no data, each with its own level,
 * melody (a file of the person or a sound of the phone), volume, vibration and repeat. The alarm sounds
 * through the alarm channel, so it is heard in silent and Do not disturb mode too. It is stopped or
 * snoozed from the alarm screen (also on the locked screen) or the notification.
 */
final class Alarms {
    static final String[] TYPES = AlarmLogic.TYPES;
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
            case "soon": return "Може стати низьким";
            case "longhigh": return "Довго високий";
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
        return t.equals("ulow") || t.equals("low") || t.equals("high") || t.equals("nodata");
    }

    static String defLevel(String t) {
        switch (t) {
            case "ulow": return "3.1";
            case "low": return "3.9";
            case "high": return "10.0";
            case "nodata":
            case "soon": return "20";
            default: return "2";
        }
    }

    static String defRepeat(String t) {
        return t.equals("ulow") ? "10" : "30";
    }

    static int[] snoozeChoices(String t) {
        return AlarmLogic.snooze(t);
    }

    static boolean on(Context c, String t) {
        return Prefs.b(c, "al_" + t + "_on", defOn(t));
    }

    static double level(Context c, String t) {
        return Prefs.dbl(c, "al_" + t + "_level", Double.parseDouble(defLevel(t)));
    }

    /** Версія 8: хто тривожить: both, nika або jug. */
    static String owner(Context c) {
        return Prefs.s(c, "al_owner", "both");
    }

    static boolean nightNow(Context c, long t) {
        java.util.Calendar k = java.util.Calendar.getInstance();
        k.setTimeInMillis(t);
        return AlarmLogic.night(k.get(java.util.Calendar.HOUR_OF_DAY) * 60 + k.get(java.util.Calendar.MINUTE),
                Quiet.parse(Prefs.s(c, "al_night_from", "23:00")), Quiet.parse(Prefs.s(c, "al_night_to", "07:00")));
    }

    /** Межа тривоги зараз: удень або вночі. Кольори й графік завжди за денною (Look.low, Look.high). */
    static double limit(Context c, String t, long now) {
        if ((t.equals("low") || t.equals("high")) && Prefs.b(c, "al_night_on", false) && nightNow(c, now))
            return Prefs.dbl(c, "al_" + t + "_level_night", level(c, t));
        return level(c, t);
    }

    private static AlarmLogic.Cfg cfg(Context c, long now) {
        AlarmLogic.Cfg g = new AlarmLogic.Cfg();
        g.ulowOn = on(c, "ulow");
        g.lowOn = on(c, "low");
        g.soonOn = on(c, "soon");
        g.highOn = on(c, "high");
        g.longOn = on(c, "longhigh");
        g.fallOn = on(c, "fall");
        g.riseOn = on(c, "rise");
        g.fallAll = !"2".equals(Prefs.s(c, "al_fall_level", "2"));
        g.riseAll = !"2".equals(Prefs.s(c, "al_rise_level", "2"));
        g.ulow = level(c, "ulow");
        g.low = limit(c, "low", now);
        g.high = limit(c, "high", now);
        g.soonMin = (int) level(c, "soon");
        g.longHours = Math.max(1, level(c, "longhigh"));
        g.highDelay = Prefs.num(c, "al_high_delay", 0);
        g.offset = Cal.offset(c, now);
        return g;
    }

    /** Усі тривоги, яких вимагає значення, від найважливішої. */
    static List<String> candidates(Context c, Reading r) {
        AlarmLogic.Cfg g = cfg(c, System.currentTimeMillis());
        List<Reading> recent = new ArrayList<>();
        // Журнал потрібен лише для прогнозу і довгого високого: без нього низький однаково спрацює.
        if (g.soonOn || g.longOn || g.highDelay > 0) {
            try {
                recent = Journal.since(c, r.time - 7 * 3600_000L);
            } catch (Exception e) {
                Diary.log(c, "Тривоги: журнал недоступний " + e);
            }
        }
        return AlarmLogic.candidates(g, r, recent);
    }

    static String phrase(Context c, String t, Reading r) {
        String v;
        if (t.equals("soon")) return L.t(c, "al_soon_say", Fmt.value(c, r.mmol), L.minutes(c, (int) level(c, "soon")));
        if ((t.equals("ulow") || t.equals("low")) && r.raw < r.mmol && r.mmol >= limit(c, t, System.currentTimeMillis()))
            return L.t(c, t.equals("ulow") ? "ulow_by_sensor" : "low_by_sensor", Fmt.value(c, r.raw), Fmt.value(c, r.mmol))
                    + (r.trend == Trend.NONE ? "" : ", " + Trend.words(c, r.trend));
        if (t.equals("ulow") || t.equals("low")) v = Fmt.value(c, AlarmLogic.lowest(r));
        else v = Fmt.value(c, r.mmol);
        String s = title(c, t) + ": " + v;
        if (r.trend != Trend.NONE) s += ", " + Trend.words(c, r.trend);
        return s;
    }

    private static void clear(Context c, String t) {
        Prefs.p(c).edit().remove("st_al_" + t + "_snooze").remove("st_al_" + t + "_next").apply();
    }

    /** A new value: stops an alarm that is over, starts the one that is needed. */
    static void onReading(Context c0, Reading r, long prevTime) {
        Context c = c0.getApplicationContext();
        try {
            List<String> cand = candidates(c, r);
            String cond = cand.isEmpty() ? null : cand.get(0);
            for (String t : TYPES) {
                // Версія 8: відкладений високий не стирається від одного значення в межах.
                if (t.equals("nodata") || t.equals("high") || t.equals("longhigh")) continue;
                // Прогноз може зникати й повертатися з кожним значенням: відповідь на нього діє весь вибраний час.
                if (t.equals("soon") && Prefs.l(c, "st_al_soon_next", 0) != Long.MAX_VALUE) continue;
                if (!t.equals(cond)) clear(c, t);
            }
            clear(c, "nodata");
            long calm = AlarmLogic.calmSince(Prefs.l(c, "st_al_calm", 0), r.mmol > limit(c, "high", System.currentTimeMillis()), r.time, prevTime);
            Prefs.put(c, "st_al_calm", calm);
            if (AlarmLogic.calm(calm, r.time)) {
                clear(c, "high");
                clear(c, "longhigh");
            }
            String s = sounding;
            boolean same = s != null && (s.equals(cond) || s.equals("longhigh") && cand.contains(s) && "high".equals(cond));
            if (s != null && !testing && !same) {
                Diary.log(c, "Тривога «" + title(s) + "» зупинена: " + (cond == null ? "значення повернулось у межі" : "тепер " + title(cond)));
                stopSound(c);
            }
            if (!"ulow".equals(cond) && !"low".equals(cond)) Family.over(c);
            else Remind.afterLow(c);
            start(c, cand, r);
            Family.check(c);
        } catch (Exception e) {
            Diary.log(c, "Тривоги: помилка " + e);
        }
    }

    private static void start(Context c, List<String> cand, Reading r) {
        java.util.Map<String, Long> sn = new java.util.HashMap<>(), nx = new java.util.HashMap<>();
        for (String t : TYPES) {
            sn.put(t, Prefs.l(c, "st_al_" + t + "_snooze", 0));
            nx.put(t, Prefs.l(c, "st_al_" + t + "_next", 0));
        }
        String t = AlarmLogic.pick(cand, sn, nx, System.currentTimeMillis(), testing ? null : sounding);
        if (t != null) maybeFire(c, t, phrase(c, t, r));
    }

    private static void maybeFire(Context c, String t, String what) {
        long now = System.currentTimeMillis();
        if (t.equals(sounding) && !testing) return;
        if (!AlarmLogic.sounds(owner(c), t)) {
            Diary.v(c, "Тривога «" + title(t) + "»: тривожить Juggluco, мелодію не граю");
            return;
        }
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
                start(c, candidates(c, r), r);
            }
            if (on(c, "nodata") && r != null) {
                long min = Math.max(5, (long) level(c, "nodata"));
                long age = (now - r.time) / 60000;
                if (age >= min) maybeFire(c, "nodata", L.t(c, "nodata_speech", L.minutes(c, age)));
            }
            Family.check(c);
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
                AlarmVoice.cancel();
                AlarmPlayer.stop(c);
                AlarmOverlay.silent(c);
            } else {
                Diary.log(c, "Тривога звучала найдовше дозволений час, зупиняю");
                halt(c);
            }
        }
    };
    /** Коли мелодія має замовкнути сама (elapsedRealtime), 0 — ніколи. */
    private static long autoAt, autoLeft;

    private static void autoStopIn(long ms) {
        H.removeCallbacks(AUTO_STOP);
        autoAt = android.os.SystemClock.elapsedRealtime() + ms;
        H.postDelayed(AUTO_STOP, ms);
    }

    /** Поки слухає мікрофон, час мелодії не йде. */
    static void holdAutoStop() {
        if (autoAt == 0) return;
        autoLeft = Math.max(1000, autoAt - android.os.SystemClock.elapsedRealtime());
        H.removeCallbacks(AUTO_STOP);
    }

    static void releaseAutoStop() {
        if (autoAt != 0 && autoLeft > 0 && sounding != null) autoStopIn(autoLeft);
        autoLeft = 0;
    }

    static void fire(Context c0, String t, String what, boolean test) {
        Context c = c0.getApplicationContext();
        if (sounding != null) stopSound(c);
        Graphs.silence();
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
        autoAt = autoLeft = 0;
        if (sec > 0) autoStopIn(sec * 1000L + (Prefs.b(c, "al_speak", true) ? 10_000L : 0));
        if (!test) Family.fired(c, t);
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
        autoAt = autoLeft = 0;
        if (sec > 0) autoStopIn(sec * 1000L);
        AlarmVoice.begin(c, t);
    }

    /** Stops the sound only (the state of the alarm is kept). */
    static void stopSound(Context c) {
        sounding = null;
        H.removeCallbacks(AUTO_STOP);
        autoAt = autoLeft = 0;
        AlarmVoice.cancel();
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
        if (sounding != null && !testing) Family.answered(c0.getApplicationContext());
        halt(c0);
    }

    /** Те саме без відповіді людини: мелодія звучала дозволений час. */
    private static void halt(Context c0) {
        Context c = c0.getApplicationContext();
        String t = sounding;
        boolean test = testing;
        stopSound(c);
        if (t == null) return;
        if (!test) {
            int rep = Prefs.num(c, "al_" + t + "_repeat", Integer.parseInt(defRepeat(t)));
            long next = rep <= 0 ? Long.MAX_VALUE : System.currentTimeMillis() + rep * 60_000L;
            Prefs.put(c, "st_al_" + t + "_next", next);
            // «Довго високий» і «високий» — про те саме: другий не має закричати одразу після відповіді.
            if (t.equals("longhigh")) Prefs.put(c, "st_al_high_next", Math.max(next, Prefs.l(c, "st_al_high_next", 0)));
            Diary.log(c, "Тривогу «" + title(t) + "» зупинено" + (rep <= 0 ? ", до повернення в межі" : ", повтор через " + Fmt.minutes(rep)));
        } else {
            Diary.log(c, "Перевірку тривоги зупинено");
        }
    }

    /** «Відкласти»: silent for [minutes], then again if the value is still out. */
    static void snooze(Context c0, int want) {
        Context c = c0.getApplicationContext();
        String t = sounding;
        boolean test = testing;
        int minutes = t == null ? want : Math.max(1, Math.min(want, AlarmLogic.maxSnooze(t)));
        if (t != null && !test) Family.answered(c);
        stopSound(c);
        if (t == null || test) return;
        Prefs.put(c, "st_al_" + t + "_snooze", System.currentTimeMillis() + minutes * 60_000L);
        Prefs.put(c, "st_al_" + t + "_next", 0L);
        if (t.equals("longhigh")) Prefs.put(c, "st_al_high_snooze", Math.max(System.currentTimeMillis() + minutes * 60_000L, Prefs.l(c, "st_al_high_snooze", 0)));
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
        StringBuilder s = new StringBuilder("Хто тривожить: " + owner(c) + ", керування голосом: " + Core.yes(Prefs.b(c, "al_voice", false)) + "\n");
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
    // Версія 8: наростання звуку і пауза на мікрофон.
    private static float vol = 1f;
    private static long rampMs, played, since;
    private static boolean paused, vibLater;
    private static String type = "";
    private static final Runnable RAMP = AlarmPlayer::ramp;

    private AlarmPlayer() {}

    private static synchronized void ramp() {
        if (mp == null || paused) return;
        long el = played + SystemClock.elapsedRealtime() - since;
        float v = AlarmLogic.ramp(vol, el, rampMs);
        try { mp.setVolume(v, v); } catch (Exception ignored) { }
        if (el < rampMs) Alarms.H.postDelayed(RAMP, 500);
        else if (vibLater) {
            vibLater = false;
            vibrate(App.ctx);
        }
    }

    private static void vibrate(Context c) {
        try {
            vib = c.getSystemService(Vibrator.class);
            if (vib != null) vib.vibrate(VibrationEffect.createWaveform(new long[]{0, 800, 600}, 0),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ALARM).build());
        } catch (Exception ignored) {
        }
    }

    /** Пауза на мікрофон. Вібрація дуже низького не зупиняється. */
    static synchronized void pause() {
        if (paused) return;
        paused = true;
        Alarms.H.removeCallbacks(RAMP);
        if (mp != null) {
            played += SystemClock.elapsedRealtime() - since;
            try { mp.pause(); } catch (Exception ignored) { }
        }
        if (vib != null && !type.equals("ulow")) try { vib.cancel(); } catch (Exception ignored) { }
    }

    /** Мелодія далі, з тієї ж гучності. */
    static synchronized void resume(Context c) {
        if (!paused) return;
        paused = false;
        if (Alarms.sounding == null) return;
        if (mp != null) {
            since = SystemClock.elapsedRealtime();
            try {
                mp.start();
            } catch (Exception e) {
                Diary.log(c, "Тривога: мелодія не продовжилась (" + e + "), запускаю знову");
                try { mp.release(); } catch (Exception ignored) { }
                try {
                    mp = make(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), vol, true);
                } catch (Exception e2) {
                    mp = null;
                    Diary.log(c, "Тривога: стандартна не грає: " + e2);
                }
            }
            ramp();
        }
        if (vib != null && !type.equals("ulow")) vibrate(c);
    }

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
        type = t;
        paused = false;
        played = 0;
        rampMs = Math.max(0, Prefs.num(c, "al_" + t + "_ramp", 0)) * 1000L;
        if (t.equals("ulow")) rampMs = Math.min(rampMs, 30_000L);
        vibLater = false;
        if (Prefs.b(c, "al_" + t + "_vib", true)) {
            if (rampMs == 0 || Prefs.b(c, "al_" + t + "_vib_first", true)) vibrate(c);
            else vibLater = true;
        }
        Runnable play = () -> {
            synchronized (AlarmPlayer.class) {
                if (!t.equals(Alarms.sounding) || mp != null) return;
                float v = Prefs.num(c, "al_" + t + "_vol", 100) / 100f;
                try {
                    mp = make(c, uri(c, t), AlarmLogic.ramp(v, 0, rampMs), true);
                    begun(c, t, v);
                } catch (Exception e) {
                    Diary.log(c, "Тривога: мелодію не вдалося відтворити (" + e + "), граю стандартну");
                    try {
                        mp = make(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), AlarmLogic.ramp(v, 0, rampMs), true);
                        begun(c, t, v);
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

    private static void begun(Context c, String t, float v) {
        vol = v;
        since = SystemClock.elapsedRealtime();
        if (rampMs > 0) Alarms.H.postDelayed(RAMP, 500);
        else if (vibLater) ramp();
        Alarms.armAutoStop(c, t);
    }

    static synchronized void stop(Context c) {
        Alarms.H.removeCallbacks(RAMP);
        paused = false;
        vibLater = false;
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
