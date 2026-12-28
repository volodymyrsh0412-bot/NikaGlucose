package ua.nika.glucose;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;

import java.lang.ref.WeakReference;

/** Версія 8: «Мені погано» і відлік перед дзвінком. Ярлик і кнопка відкривають його, і відлік починається. */
public class HelpActivity extends BaseActivity {
    private static WeakReference<HelpActivity> open = new WeakReference<>(null);
    private TextView text;
    private Button cancel, close;

    static void update() {
        HelpActivity a = open.get();
        if (a != null && !a.isFinishing()) a.refresh();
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
        if (!getIntent().getBooleanExtra("show", false) && b == null) {
            if (!Family.ready(this)) {
                Speaker.get(this).speak(L.t(this, "fam_none"), null);
                startActivity(new Intent(this, PageActivity.class).putExtra("page", "forward"));
                finish();
                return;
            }
            // Вікно вже є: Family не відкриватиме друге.
            open = new WeakReference<>(this);
            Family.bad(this);
        }
        open = new WeakReference<>(this);
        setTitle(L.t(this, "help_me"));
        Ui ui = new Ui(this);
        ui.header(L.t(this, "p_family"));
        text = ui.text("");
        Style.text(text, 24);
        cancel = ui.button(L.t(this, "cancel"), () -> Family.cancel(this));
        Style.button(cancel, 30);
        cancel.setMinHeight(ui.dp(140));
        close = ui.button(L.t(this, "close"), this::finish);
        setContentView(ui.root);
        refresh();
        Ui.focus(cancel);
    }

    static boolean shown() {
        HelpActivity a = open.get();
        return a != null && !a.isFinishing();
    }

    private void refresh() {
        if (text == null) return;
        if (!Family.status.contentEquals(text.getText())) text.setText(Family.status);
        boolean run = Family.counting != Family.NONE;
        cancel.setVisibility(run ? android.view.View.VISIBLE : android.view.View.GONE);
        close.setVisibility(run ? android.view.View.GONE : android.view.View.VISIBLE);
    }

    @Override
    protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        refresh();
    }

    @Override
    protected void onDestroy() {
        if (open.get() == this) open = new WeakReference<>(null);
        super.onDestroy();
    }
}
