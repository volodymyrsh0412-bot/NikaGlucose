package ua.nika.glucose;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Версія 8: «Великі цифри». Число на весь екран; екран не гасне. */
public class BigActivity extends BaseActivity {
    private final Handler h = new Handler(Looper.getMainLooper());
    private LinearLayout box;
    private TextView value, info;
    private final Runnable tick = new Runnable() {
        @Override public void run() {
            refresh();
            h.postDelayed(this, 5000);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(L.t(this, "big_title"));
        if (getActionBar() != null) getActionBar().hide();
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setBackgroundColor(0xFF000000);
        box.setFocusable(true);
        value = text();
        info = text();
        value.setAutoSizeTextTypeUniformWithConfiguration(40, 600, 4, android.util.TypedValue.COMPLEX_UNIT_SP);
        info.setAutoSizeTextTypeUniformWithConfiguration(20, 120, 2, android.util.TypedValue.COMPLEX_UNIT_SP);
        box.addView(value, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 4f));
        box.addView(info, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 2f));
        box.setOnClickListener(v -> Core.speakNow(this, null));
        box.setAccessibilityDelegate(new Hear(L.t(this, "hear")));
        setContentView(box);
    }

    private TextView text() {
        TextView t = new TextView(this);
        t.setGravity(Gravity.CENTER);
        t.setMaxLines(2);
        t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        t.setTextColor(Style.black(this) ? Style.fg(this) : 0xFFFFFFFF);
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return t;
    }

    private void refresh() {
        Reading r = Core.last(this);
        String a, b, d;
        if (r == null) {
            a = "--";
            b = d = L.t(this, "no_data_yet");
        } else {
            long age = (System.currentTimeMillis() - r.time) / 60000;
            a = Fmt.value(this, r.mmol) + Trend.arrow(r.trend);
            b = Look.stateWord(this, r) + ", " + Fmt.time(r.time) + (age >= 3 ? ", " + L.ago(this, age) : "");
            d = Fmt.value(this, r.mmol) + ", " + Trend.words(this, r.trend) + ", " + b;
        }
        if (!a.contentEquals(value.getText())) value.setText(a);
        if (!b.contentEquals(info.getText())) info.setText(b);
        if (!d.contentEquals(box.getContentDescription() == null ? "" : box.getContentDescription())) box.setContentDescription(d);
    }

    @Override
    protected void onResume() {
        super.onResume();
        h.removeCallbacks(tick);
        tick.run();
    }

    @Override
    protected void onPause() {
        h.removeCallbacks(tick);
        super.onPause();
    }
}

/** Назва дії для скрінрідера: він сам вирішує, чи казати підказку і якими словами. */
final class Hear extends View.AccessibilityDelegate {
    private final String name;

    Hear(String name) {
        this.name = name;
    }

    @Override
    public void onInitializeAccessibilityNodeInfo(View v, android.view.accessibility.AccessibilityNodeInfo i) {
        super.onInitializeAccessibilityNodeInfo(v, i);
        i.addAction(new android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction(
                android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK.getId(), name));
    }
}
