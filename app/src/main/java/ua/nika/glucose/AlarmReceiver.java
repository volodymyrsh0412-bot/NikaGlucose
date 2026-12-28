package ua.nika.glucose;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Кнопки сповіщень тривоги й нагадувань, таймери, результат SMS. */
public class AlarmReceiver extends BroadcastReceiver {
    static final String STOP = "ua.nika.glucose.ALARM_STOP";
    static final String SNOOZE = "ua.nika.glucose.ALARM_SNOOZE";

    @Override
    public void onReceive(Context c, Intent i) {
        String a = i.getAction();
        if (a == null) return;
        if (STOP.equals(a)) Alarms.stop(c);
        else if (SNOOZE.equals(a)) Alarms.snooze(c, i.getIntExtra("min", 15));
        else if (Sms.SENT.equals(a)) Sms.result(i.getIntExtra("id", 0), getResultCode());
        else if (Family.CHECK.equals(a)) Family.check(c.getApplicationContext());
        else if (Family.CANCEL.equals(a)) Family.cancel(c.getApplicationContext());
        else if (a.startsWith("ua.nika.glucose.REMIND")) {
            // Голосу потрібно кілька секунд: не даємо телефону заснути.
            final PendingResult pr = goAsync();
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> { try { pr.finish(); } catch (Exception ignored) { } }, 8000);
            Remind.onAction(c.getApplicationContext(), i);
        }
    }
}
