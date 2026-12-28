package ua.nika.glucose;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/** The alarm screen: shown also on the locked screen; «Зупинити» and «Відкласти на …». */
public class AlarmActivity extends BaseActivity {
    private static WeakReference<AlarmActivity> open = new WeakReference<>(null);
    private boolean resumed;
    private String shown = "";

    static void closeIfOpen() {
        Alarms.H.post(() -> {
            AlarmActivity a = open.get();
            // Поки повідомлення чекало в черзі, могла початися вже інша тривога.
            if (a == null || a.isFinishing()) return;
            if (Alarms.sounding == null) a.finish();
            else if (!a.shown.equals(Alarms.sounding + Alarms.text)) a.build();
        });
    }

    /** Вікно, яке зараз на екрані: лише з нього Android дозволяє мікрофон. */
    static AlarmActivity front() {
        AlarmActivity a = open.get();
        return a != null && a.resumed && !a.isFinishing() ? a : null;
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
        if (Alarms.sounding == null) {
            finish();
            return;
        }
        open = new WeakReference<>(this);
        build();
    }

    private void build() {
        String t = Alarms.sounding;
        shown = t + Alarms.text;
        setTitle(Alarms.title(this, t));
        Ui ui = new Ui(this);
        Style.text(ui.header(Alarms.title(this, t)), 28);
        Style.text(ui.text(Alarms.text), 22);
        Style.button(ui.button(L.t(this, "al_stop"), () -> {
            Alarms.stop(this);
            finish();
        }), 24);
        int[] all = AlarmLogic.snooze(t), few = AlarmLogic.quick(t, Alarms.defaultSnooze(this, t));
        List<View> more = new ArrayList<>();
        for (int m : few) snooze(ui, m);
        if (few.length < all.length) {
            Button[] o = new Button[1];
            o[0] = ui.button(L.t(this, "al_other"), () -> {
                for (View v : more) v.setVisibility(View.VISIBLE);
                o[0].setVisibility(View.GONE);
                Ui.focus(more.get(0));
            });
            for (int m : all) {
                boolean have = false;
                for (int x : few) have |= x == m;
                if (have) continue;
                Button b = snooze(ui, m);
                b.setVisibility(View.GONE);
                more.add(b);
            }
        }
        ui.button(L.t(this, "ov_say"), () -> Core.speakNow(this, null));
        setContentView(ui.root);
    }

    private Button snooze(Ui ui, int m) {
        return ui.button(L.t(this, "al_snooze", AlarmVoice.span(this, m)), () -> {
            Alarms.snooze(this, m);
            finish();
        });
    }

    @Override
    protected void onNewIntent(android.content.Intent i) {
        super.onNewIntent(i);
        if (Alarms.sounding != null && !shown.equals(Alarms.sounding + Alarms.text)) build();
    }

    @Override
    protected void onResume() {
        super.onResume();
        resumed = true;
        if (Alarms.sounding == null) finish();
        else if (!shown.equals(Alarms.sounding + Alarms.text)) build();
    }

    @Override
    protected void onPause() {
        resumed = false;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (open.get() == this) open = new WeakReference<>(null);
        super.onDestroy();
    }
}
