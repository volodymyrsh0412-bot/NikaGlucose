package ua.nika.glucose;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Приймає значення від Juggluco (xDrip broadcast, Glucodata broadcast, LibreLink broadcast)
 * і запит «сказати цукор» від Ніки або інших додатків: ua.nika.glucose.SPEAK_NOW.
 */
public class GlucoseReceiver extends BroadcastReceiver {
    public static final String SPEAK = "ua.nika.glucose.SPEAK_NOW";

    @Override
    public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (a == null) return;
        Context ac = c.getApplicationContext();

        if (Intent.ACTION_BOOT_COMPLETED.equals(a) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(a)) {
            Diary.log(ac, Intent.ACTION_BOOT_COMPLETED.equals(a) ? "Телефон увімкнено" : "Додаток оновлено");
            GlucoseService.start(ac, a);
            Remind.restore(ac);
            return;
        }
        if (Intent.ACTION_TIME_CHANGED.equals(a) || Intent.ACTION_TIMEZONE_CHANGED.equals(a)) {
            Remind.restore(ac);
            return;
        }

        final PendingResult pr = goAsync();
        final AtomicBoolean fin = new AtomicBoolean(false);
        final Runnable done = () -> {
            if (fin.compareAndSet(false, true)) {
                try { pr.finish(); } catch (Exception ignored) { }
            }
        };
        new Handler(Looper.getMainLooper()).postDelayed(done, 9000);

        try {
            if (SPEAK.equals(a)) {
                String from = i.getStringExtra("from");
                Diary.log(ac, "Запит «сказати цукор»" + (from == null ? "" : " від " + from));
                Core.speakNow(ac, done);
                return;
            }
            Diary.v(ac, "Отримано " + a + ": " + Parse.dump(i.getExtras()));
            Reading r = Parse.fromIntent(i);
            if (r == null) {
                Diary.log(ac, "Не зміг розібрати дані з " + a);
                done.run();
                return;
            }
            if (GlucoseService.running == null) GlucoseService.start(ac, "прийшли дані");
            Core.onReading(ac, r, done);
        } catch (Exception e) {
            Diary.log(ac, "Приймач: помилка " + Log.getStackTraceString(e));
            done.run();
        }
    }
}
