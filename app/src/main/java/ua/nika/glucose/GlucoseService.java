package ua.nika.glucose;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

/** Тримає додаток живим, показує останнє значення, перевіряє «немає даних» і оновлення. */
public class GlucoseService extends Service {
    static volatile GlucoseService running;

    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            try {
                Core.noDataCheck(GlucoseService.this);
                Alarms.tick(GlucoseService.this);
                refresh(GlucoseService.this);
                GlucoseWidget.updateAll(GlucoseService.this);
                Updater.auto(GlucoseService.this, false);
            } catch (Exception e) {
                Diary.log(GlucoseService.this, "Служба: " + e);
            }
            h.postDelayed(this, 60_000);
        }
    };

    static void start(Context c, String why) {
        if (!Prefs.b(c, "service_on", true)) return;
        try {
            c.startForegroundService(new Intent(c, GlucoseService.class));
        } catch (Exception e) {
            Diary.log(c, "Служба: не вдалося запустити (" + why + "): " + e);
        }
    }

    static void stop(Context c) {
        c.stopService(new Intent(c, GlucoseService.class));
    }

    static void refresh(Context c) {
        GlucoseService s = running;
        if (s == null) return;
        s.h.post(() -> {
            try {
                s.getSystemService(NotificationManager.class).notify(1, s.build());
            } catch (Exception ignored) {
            }
        });
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            if (Build.VERSION.SDK_INT >= 34) startForeground(1, build(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
            else startForeground(1, build());
        } catch (Exception e) {
            Diary.log(this, "Служба: startForeground помилка " + e);
            stopSelf();
            return;
        }
        running = this;
        Diary.log(this, "Служба запущена");
        Speaker.get(this).warm();
        h.postDelayed(tick, 5000);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        running = null;
        h.removeCallbacks(tick);
        Diary.log(this, "Служба зупинена");
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    /** Version 5: the notification with the value, also for the locked screen and Always On Display. */
    Notification build() {
        Reading r = Core.last(this);
        long now = System.currentTimeMillis();
        String title, text;
        if (r == null) {
            title = L.t(this, "app_name");
            text = L.t(this, "waiting");
        } else {
            title = Fmt.value(this, r.mmol) + " " + Trend.arrow(r.trend);
            if (Prefs.b(this, "nf_trend", true) && r.trend != Trend.NONE) title += " " + Trend.words(this, r.trend);
            java.util.List<String> parts = new java.util.ArrayList<>();
            if (Prefs.b(this, "nf_state", true)) parts.add(Look.stateWord(this, r.mmol));
            if (Prefs.b(this, "nf_delta", true)) {
                String d = Look.delta(this, r);
                if (d != null) parts.add(L.t(this, "per5", d));
            }
            if (Prefs.b(this, "nf_time", true)) {
                long age = (now - r.time) / 60000;
                parts.add(Fmt.time(r.time) + (age >= 1 ? " · " + L.ago(this, age) : ""));
            }
            text = String.join(" · ", parts);
        }
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent say = PendingIntent.getBroadcast(this, 1,
                new Intent(this, GlucoseReceiver.class).setAction(GlucoseReceiver.SPEAK).putExtra("from", "сповіщення"),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Notification.Builder b = new Notification.Builder(this, "value")
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setVisibility(Notification.VISIBILITY_PUBLIC)
                .setCategory(Notification.CATEGORY_STATUS)
                .setContentIntent(open)
                .addAction(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_stat), L.t(this, "speak_short"), say).build());
        if (r != null && Prefs.b(this, "nf_number", true)) {
            b.setSmallIcon(Icon.createWithBitmap(Look.numberIcon(Fmt.value(this, r.mmol).replace(',', '.'))));
        } else {
            b.setSmallIcon(R.drawable.ic_stat);
        }
        b.setColor(Look.color(this, r));
        if (Prefs.b(this, "nf_color", true)) b.setColorized(true);
        return b.build();
    }
}
