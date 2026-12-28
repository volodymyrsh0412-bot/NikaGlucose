package ua.nika.glucose;

import android.Manifest;
import android.app.AlarmManager;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.drawable.Icon;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.PowerManager;
import android.telecom.TelecomManager;
import android.telephony.SmsManager;
import android.telephony.TelephonyManager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/** Надсилання SMS зі справжнім результатом від телефона. */
final class Sms {
    static final String SENT = "ua.nika.glucose.SMS_SENT";
    private static final Map<Integer, Object[]> WAIT = new ConcurrentHashMap<>();
    private static final AtomicInteger ID = new AtomicInteger((int) (System.currentTimeMillis() % 100_000) * 100);

    private Sms() {}

    /** 1 — надіслано, 0 — не вдалося, -1 — за waitSec секунд телефон не відповів. Не з головного потоку. */
    @SuppressWarnings("deprecation")
    static int send(Context c, String num, String text, int waitSec) {
        int id = ID.incrementAndGet();
        try {
            SmsManager sm = Build.VERSION.SDK_INT >= 31 ? c.getSystemService(SmsManager.class) : SmsManager.getDefault();
            ArrayList<String> parts = sm.divideMessage(text);
            CountDownLatch latch = new CountDownLatch(parts.size());
            boolean[] bad = {false};
            WAIT.put(id, new Object[]{latch, bad});
            ArrayList<PendingIntent> sent = new ArrayList<>();
            for (int i = 0; i < parts.size(); i++) {
                sent.add(PendingIntent.getBroadcast(c, id * 10 + i, new Intent(c, AlarmReceiver.class).setAction(SENT).putExtra("id", id),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_ONE_SHOT));
            }
            sm.sendMultipartTextMessage(num, null, parts, sent, null);
            boolean all = latch.await(waitSec, TimeUnit.SECONDS);
            return bad[0] ? 0 : all ? 1 : -1;
        } catch (Exception e) {
            Diary.log(c, "SMS: " + e.getClass().getSimpleName());
            return 0;
        } finally {
            WAIT.remove(id);
        }
    }

    static void result(int id, int code) {
        Object[] w = WAIT.get(id);
        if (w == null) return;
        if (code != android.app.Activity.RESULT_OK) ((boolean[]) w[1])[0] = true;
        ((CountDownLatch) w[0]).countDown();
    }
}

/** Версія 8: «Ніхто не відповів» і «Мені погано». */
final class Family {
    static final String CHECK = "ua.nika.glucose.FAMILY_CHECK", CANCEL = "ua.nika.glucose.FAMILY_CANCEL";
    static final int NONE = 0, BAD = 1, CALL = 2;
    private static final Set<String> EMERGENCY = new HashSet<>(Arrays.asList("101", "102", "103", "104", "112", "911", "999", "998", "997", "110", "000", "111", "116117", "01", "02", "03", "04"));

    /** Відлік, який іде зараз. */
    static volatile int counting = NONE;
    static volatile int left;
    /** Що показати у вікні. */
    static volatile String status = "";
    private static final Runnable TICK = Family::tick;

    private Family() {}

    static boolean tgReady(Context c) {
        return Prefs.b(c, "tg_on", false) && !Prefs.s(c, "tg_token", "").trim().isEmpty() && !Prefs.s(c, "tg_chat", "").trim().isEmpty();
    }

    static boolean smsReady(Context c) {
        return Prefs.b(c, "sms_on", false) && !Prefs.s(c, "sms_numbers", "").trim().isEmpty();
    }

    static boolean ready(Context c) {
        return tgReady(c) || smsReady(c);
    }

    // ---------- Ніхто не відповів ----------

    private static boolean on(Context c, String t) {
        return Prefs.b(c, "esc_" + t + "_on", false);
    }

    static void fired(Context c, String t) {
        if (!t.equals("ulow") && !t.equals("low") || !on(c, t)) return;
        if (Prefs.l(c, "st_esc_" + t, 0) > 0) return;
        long now = System.currentTimeMillis();
        Prefs.put(c, "st_esc_" + t, now);
        long at = now + minutes(c, t) * 60_000L;
        try {
            AlarmManager am = c.getSystemService(AlarmManager.class);
            PendingIntent pi = PendingIntent.getBroadcast(c, t.equals("ulow") ? 40 : 41, new Intent(c, AlarmReceiver.class).setAction(CHECK),
                    PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at + 1000, pi);
            else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at + 1000, pi);
        } catch (Exception e) {
            Diary.log(c, "Ніхто не відповів: таймер " + e);
        }
    }

    private static int minutes(Context c, String t) {
        return Math.max(5, Prefs.num(c, "esc_" + t + "_min", 10));
    }

    static void check(Context c) {
        for (String t : new String[]{"ulow", "low"}) {
            long s = Prefs.l(c, "st_esc_" + t, 0);
            if (s <= 0 || !on(c, t) || System.currentTimeMillis() - s < minutes(c, t) * 60_000L || Prefs.b(c, "st_esc_" + t + "_sent", false)) continue;
            Prefs.put(c, "st_esc_" + t + "_sent", true);
            Diary.log(c, "На тривогу «" + Alarms.title(t) + "» ніхто не відповів " + minutes(c, t) + " хв: пишу рідним");
            send(c, false);
            if (Prefs.b(c, "esc_call", false)) count(c, CALL, 15);
        }
    }

    /** Людина відповіла на тривогу. */
    static void answered(Context c) {
        over(c);
        if (counting == CALL) cancel(c);
    }

    /** Цукор більше не низький. */
    static void over(Context c) {
        if (Prefs.l(c, "st_esc_ulow", 0) == 0 && Prefs.l(c, "st_esc_low", 0) == 0) return;
        Prefs.p(c).edit().remove("st_esc_ulow").remove("st_esc_low").remove("st_esc_ulow_sent").remove("st_esc_low_sent").apply();
    }

    // ---------- Мені погано ----------

    static void bad(Context c0) {
        Context c = c0.getApplicationContext();
        if (!ready(c)) {
            Speaker.get(c).speakAlarm(L.t(c, "fam_none"), null);
            return;
        }
        if (counting != NONE) return;
        Diary.log(c, "«Мені погано»: відлік 5 секунд");
        count(c, BAD, 5);
    }

    private static void count(Context c, int what, int sec) {
        counting = what;
        left = sec;
        awake(c);
        status = L.t(c, what == BAD ? "fam_bad_in" : "fam_call_in", sec);
        if (what == CALL) AlarmPlayer.pause();
        Speaker.get(c).speakAlarm(status, null);
        window(c);
        Alarms.H.removeCallbacks(TICK);
        Alarms.H.postDelayed(TICK, 1000);
    }

    private static void tick() {
        Context c = App.ctx;
        if (c == null || counting == NONE) return;
        left--;
        status = L.t(c, counting == BAD ? "fam_bad_in" : "fam_call_in", left);
        HelpActivity.update();
        if (left > 0) {
            // Числа вголос: кожна секунда наприкінці, раніше раз на п'ять.
            if (left <= 3 || left % 5 == 0) Speaker.get(c).speakAlarm(String.valueOf(left), null);
            Alarms.H.postDelayed(TICK, 1000);
            return;
        }
        int what = counting;
        counting = NONE;
        hide(c);
        if (what == BAD) send(c, true);
        else {
            call(c);
            AlarmPlayer.resume(c);
        }
    }

    static void cancel(Context c) {
        if (counting == NONE) return;
        boolean call = counting == CALL;
        counting = NONE;
        Alarms.H.removeCallbacks(TICK);
        Diary.log(c, call ? "Дзвінок скасовано" : "«Мені погано» скасовано");
        status = L.t(c, "fam_cancelled");
        Speaker.get(c).speakAlarm(status, null);
        hide(c);
        HelpActivity.update();
        AlarmPlayer.resume(c);
    }

    private static void window(Context c) {
        Intent i = new Intent(c, HelpActivity.class).putExtra("show", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            PendingIntent full = PendingIntent.getActivity(c, 42, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            PendingIntent no = PendingIntent.getBroadcast(c, 43, new Intent(c, AlarmReceiver.class).setAction(CANCEL), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            c.getSystemService(NotificationManager.class).notify(4, new Notification.Builder(c, "alarm")
                    .setSmallIcon(R.drawable.ic_stat).setContentTitle(L.t(c, "p_family")).setContentText(status)
                    .setCategory(Notification.CATEGORY_ALARM).setOngoing(true).setContentIntent(full).setFullScreenIntent(full, true)
                    .addAction(new Notification.Action.Builder(Icon.createWithResource(c, R.drawable.ic_stat), L.t(c, "cancel"), no).build()).build());
        } catch (Exception e) {
            Diary.log(c, "Рідні: сповіщення " + e);
        }
        if (!HelpActivity.shown()) try { c.startActivity(i); } catch (Exception ignored) { }
        // Вікно тривоги поверх програм закрило б кнопку «Скасувати».
        AlarmOverlay.hide(c);
    }

    private static void hide(Context c) {
        try { c.getSystemService(NotificationManager.class).cancel(4); } catch (Exception ignored) { }
    }

    private static void awake(Context c) {
        try {
            c.getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nika:family").acquire(180_000L);
        } catch (Exception ignored) {
        }
    }

    // ---------- Повідомлення ----------

    static String message(Context c, boolean bad) {
        Reading r = Core.last(c);
        String v = r == null ? L.t(c, "no_data_yet")
                : L.t(c, "glucose") + ": " + Forwarder.numbers(c, r) + (r.trend == Trend.NONE ? "" : ", " + Trend.words(c, r.trend)) + ", " + Fmt.time(r.time);
        String s = L.t(c, bad ? "fam_msg_bad" : "fam_msg_no") + ". " + v;
        if (Prefs.b(c, "esc_loc", false)) {
            String p = place(c);
            if (p != null) s += ". " + p;
        }
        return s;
    }

    /** Останнє відоме місце з часом; null, якщо його немає. Нічого не чекає. */
    static String place(Context c) {
        if (c.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) return null;
        Location best = null;
        try {
            LocationManager lm = c.getSystemService(LocationManager.class);
            for (String p : lm.getProviders(true)) {
                try {
                    @SuppressWarnings("MissingPermission") Location l = lm.getLastKnownLocation(p);
                    if (l != null && (best == null || l.getTime() > best.getTime())) best = l;
                } catch (Exception ignored) {
                }
            }
        } catch (Exception e) {
            Diary.log(c, "Місце: " + e.getClass().getSimpleName());
        }
        if (best == null) return null;
        return L.t(c, "fam_place", Fmt.dateTime(best.getTime())) + ": https://maps.google.com/?q="
                + String.format(java.util.Locale.US, "%.5f,%.5f", best.getLatitude(), best.getLongitude());
    }

    /** Telegram і SMS водночас, з повторами. Каже лише справжній результат. */
    static void send(Context c0, boolean bad) {
        final Context c = c0.getApplicationContext();
        awake(c);
        status = L.t(c, "sending");
        HelpActivity.update();
        new Thread(() -> {
            String text;
            try {
                text = message(c, bad);
            } catch (Exception e) {
                text = L.t(c, bad ? "fam_msg_bad" : "fam_msg_no");
            }
            final String msg = text;
            final int[] res = {-9, -9};
            Thread tg = new Thread(() -> {
                try {
                    for (int i = 0; i < 3 && res[0] != 1; i++) {
                        if (i > 0) Thread.sleep(10_000);
                        res[0] = Forwarder.tg(c, "🆘 " + msg) ? 1 : -1;
                    }
                } catch (Exception e) {
                    if (res[0] == -9) res[0] = -1;
                }
            });
            Thread sms = new Thread(() -> {
                try {
                    res[1] = Forwarder.smsResult(c, msg);
                } catch (Exception e) {
                    res[1] = -1;
                }
            });
            if (tgReady(c)) tg.start();
            if (smsReady(c)) sms.start();
            try {
                tg.join(130_000);
                sms.join(130_000);
            } catch (InterruptedException ignored) {
            }
            StringBuilder s = new StringBuilder();
            if (tgReady(c)) s.append("Telegram: ").append(L.t(c, res[0] == 1 ? "sent" : "fam_failed")).append(". ");
            if (smsReady(c)) s.append("SMS: ").append(L.t(c, res[1] == 1 ? "sent" : res[1] == 0 ? "fam_unknown" : "fam_failed")).append(". ");
            if (s.length() == 0) s.append(L.t(c, "fam_none"));
            status = s.toString().trim();
            Prefs.put(c, "st_fam_last", status + " (" + Fmt.dateTime(System.currentTimeMillis()) + ")");
            Diary.log(c, "Рідним (" + (bad ? "мені погано" : "не відповідає") + "): " + status);
            Speaker.get(c).speakAlarm(status, null);
            Alarms.H.post(HelpActivity::update);
        }).start();
    }

    // ---------- Дзвінок ----------

    static boolean emergency(Context c, String num) {
        String d = num.replaceAll("[^0-9]", "");
        if (d.length() < 5 || EMERGENCY.contains(d)) return true;
        if (Build.VERSION.SDK_INT >= 29) try {
            return c.getSystemService(TelephonyManager.class).isEmergencyNumber(num);
        } catch (Exception ignored) {
        }
        return false;
    }

    private static void call(Context c) {
        String num = Prefs.s(c, "esc_call_num", "").trim();
        if (num.isEmpty() || emergency(c, num) || c.checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            Diary.log(c, "Дзвінок: немає номера, дозволу або номер не дозволено");
            status = L.t(c, "fam_call_fail");
            Speaker.get(c).speakAlarm(status, null);
            HelpActivity.update();
            return;
        }
        Uri u = Uri.fromParts("tel", num, null);
        try {
            c.startActivity(new Intent(Intent.ACTION_CALL, u).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            Diary.log(c, "Дзвінок рідним: набираю");
        } catch (Exception e) {
            try {
                c.getSystemService(TelecomManager.class).placeCall(u, new android.os.Bundle());
                Diary.log(c, "Дзвінок рідним: набираю через службу дзвінків");
            } catch (Exception e2) {
                Diary.log(c, "Дзвінок: " + e2.getClass().getSimpleName());
                status = L.t(c, "fam_call_fail");
                Speaker.get(c).speakAlarm(status, null);
            }
        }
        HelpActivity.update();
    }

    static String report(Context c) {
        return "Ніхто не відповів: дуже низький " + Core.yes(on(c, "ulow")) + ", низький " + Core.yes(on(c, "low")) + ", дзвінок " + Core.yes(Prefs.b(c, "esc_call", false))
                + ", останнє повідомлення: " + Prefs.s(c, "st_fam_last", "не було") + "\n";
    }
}
