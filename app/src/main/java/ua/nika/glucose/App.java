package ua.nika.glucose;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

public class App extends Application {
    static volatile android.content.Context ctx;

    @Override
    public void onCreate() {
        super.onCreate();
        ctx = getApplicationContext();
        firstRun();
        NotificationManager nm = getSystemService(NotificationManager.class);
        // Version 5: the value is shown on the locked screen and Always On Display: a channel of normal
        // importance, but without sound and vibration. The old quiet channel is removed.
        try { nm.deleteNotificationChannel("svc"); } catch (Exception ignored) { }
        NotificationChannel val = new NotificationChannel("value", L.t(this, "ch_value"), NotificationManager.IMPORTANCE_DEFAULT);
        val.setSound(null, null);
        val.enableVibration(false);
        val.setShowBadge(false);
        val.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(val);
        nm.createNotificationChannel(new NotificationChannel("upd", L.t(this, "ch_upd"), NotificationManager.IMPORTANCE_DEFAULT));
        // Version 4: the alarms. The sound is played by the app itself, so the channel is silent.
        NotificationChannel al = new NotificationChannel("alarm", L.t(this, "ch_alarm"), NotificationManager.IMPORTANCE_HIGH);
        al.setSound(null, null);
        al.enableVibration(false);
        al.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(al);

        // Версія 8: калібрування (тихо) і нагадування (зі звуком телефона).
        nm.createNotificationChannel(new NotificationChannel("info", L.t(this, "p_cal"), NotificationManager.IMPORTANCE_DEFAULT));
        NotificationChannel rem = new NotificationChannel("remind", L.t(this, "rm_title"), NotificationManager.IMPORTANCE_HIGH);
        rem.setLockscreenVisibility(android.app.Notification.VISIBILITY_PUBLIC);
        nm.createNotificationChannel(rem);

        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            Diary.log(this, "ЗБІЙ у потоці " + t.getName() + ":\n" + Log.getStackTraceString(e));
            if (prev != null) prev.uncaughtException(t, e);
        });

        Diary.log(this, "Запуск: версія " + BuildConfig.VERSION_NAME + " (код " + BuildConfig.VERSION_CODE + "), Android "
                + Build.VERSION.RELEASE + ", " + Build.MANUFACTURER + " " + Build.MODEL);
        // Старий журнал переноситься у фоні, щоб перший екран не чекав.
        new Thread(() -> {
            try {
                Journal.warm(this);
            } catch (Throwable e) {
                Diary.log(this, "Журнал: " + e);
            }
        }).start();
        Remind.restore(this);
        Ears.learn(this);
    }

    /** Хто оновився з версії 7, бачить усе, як раніше, і без першого налаштування. */
    private void firstRun() {
        android.content.SharedPreferences p = Prefs.p(this);
        if (p.contains("ui_mode")) return;
        boolean old = !p.getAll().isEmpty();
        try {
            android.content.pm.PackageInfo i = getPackageManager().getPackageInfo(getPackageName(), 0);
            old |= i.lastUpdateTime > i.firstInstallTime + 1000;
        } catch (Exception ignored) {
        }
        p.edit().putString("ui_mode", old ? "full" : "simple").putBoolean("setup_done", old).commit();
    }
}
