package ua.nika.glucose;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.util.Log;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel svc = new NotificationChannel("svc", "Поточне значення", NotificationManager.IMPORTANCE_LOW);
        svc.setShowBadge(false);
        nm.createNotificationChannel(svc);
        nm.createNotificationChannel(new NotificationChannel("upd", "Оновлення", NotificationManager.IMPORTANCE_DEFAULT));

        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            Diary.log(this, "ЗБІЙ у потоці " + t.getName() + ":\n" + Log.getStackTraceString(e));
            if (prev != null) prev.uncaughtException(t, e);
        });

        Diary.log(this, "Запуск: версія " + BuildConfig.VERSION_NAME + " (код " + BuildConfig.VERSION_CODE + "), Android "
                + Build.VERSION.RELEASE + ", " + Build.MANUFACTURER + " " + Build.MODEL);
    }
}
