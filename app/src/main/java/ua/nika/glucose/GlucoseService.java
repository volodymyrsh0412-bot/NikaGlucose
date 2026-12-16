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

    Notification build() {
        Reading r = Core.last(this);
        String title, text;
        if (r == null) {
            title = getString(R.string.app_name);
            text = "Чекаю дані від Juggluco";
        } else {
            title = Fmt.value(this, r.mmol) + " " + Trend.arrow(r.trend) + " " + Trend.words(r.trend);
            text = "о " + Fmt.time(r.time) + " · " + r.source;
        }
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        PendingIntent say = PendingIntent.getBroadcast(this, 1,
                new Intent(this, GlucoseReceiver.class).setAction(GlucoseReceiver.SPEAK).putExtra("from", "сповіщення"),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        return new Notification.Builder(this, "svc")
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(text)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .setContentIntent(open)
                .addAction(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.ic_stat), "Сказати", say).build())
                .build();
    }
}
