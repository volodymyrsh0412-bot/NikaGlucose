package ua.nika.glucose;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/** The alarm screen: shown also on the locked screen; «Зупинити» and «Відкласти на …». */
public class AlarmActivity extends Activity {
    private static WeakReference<AlarmActivity> open = new WeakReference<>(null);

    static void closeIfOpen() {
        Alarms.H.post(() -> {
            AlarmActivity a = open.get();
            if (a != null && !a.isFinishing()) a.finish();
        });
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 27) {
            setShowWhenLocked(true);
            setTurnScreenOn(true);
        } else {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        }
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        String t = Alarms.sounding;
        if (t == null) {
            finish();
            return;
        }
        open = new WeakReference<>(this);
        setTitle(Alarms.title(this, t));
        Ui ui = new Ui(this);
        TextView head = ui.header(Alarms.title(this, t));
        head.setTextSize(28);
        TextView what = ui.text(Alarms.text);
        what.setTextSize(22);
        ui.button(L.t(this, "al_stop"), () -> {
            Alarms.stop(this);
            finish();
        });
        for (int m : Alarms.snoozeChoices(t)) {
            ui.button(L.t(this, "al_snooze", L.minutes(this, m)), () -> {
                Alarms.snooze(this, m);
                finish();
            });
        }
        setContentView(ui.root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Alarms.sounding == null) finish();
    }

    @Override
    protected void onDestroy() {
        if (open.get() == this) open = new WeakReference<>(null);
        super.onDestroy();
    }
}
