package ua.nika.glucose;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** The buttons of the alarm notification. */
public class AlarmReceiver extends BroadcastReceiver {
    static final String STOP = "ua.nika.glucose.ALARM_STOP";
    static final String SNOOZE = "ua.nika.glucose.ALARM_SNOOZE";

    @Override
    public void onReceive(Context c, Intent i) {
        if (STOP.equals(i.getAction())) Alarms.stop(c);
        else if (SNOOZE.equals(i.getAction())) Alarms.snooze(c, i.getIntExtra("min", 15));
    }
}
