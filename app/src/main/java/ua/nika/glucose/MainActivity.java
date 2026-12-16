package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Version 5: the value card, the graph, the big «Say» button and sections that open and close. */
public class MainActivity extends Activity {
    private TextView value, arrow, line1, line2;
    private LinearLayout card;
    private Look.GraphView graph;
    private LinearLayout journalBox;
    private Ui ui;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            refresh();
            h.postDelayed(this, 30_000);
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(L.t(this, "app_name"));
        ui = new Ui(this);

        // The value card: one element for the screen reader.
        card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(ui.dp(18), ui.dp(14), ui.dp(18), ui.dp(16));
        card.setFocusable(true);
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        value = new TextView(this);
        value.setTextSize(56);
        value.setTextColor(0xFFFFFFFF);
        value.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        arrow = new TextView(this);
        arrow.setTextSize(44);
        arrow.setTextColor(0xFFFFFFFF);
        arrow.setPadding(ui.dp(12), 0, 0, 0);
        top.addView(value);
        top.addView(arrow);
        line1 = new TextView(this);
        line1.setTextSize(19);
        line1.setTextColor(0xFFFFFFFF);
        line2 = new TextView(this);
        line2.setTextSize(15);
        line2.setTextColor(0xEEFFFFFF);
        card.addView(top);
        card.addView(line1);
        card.addView(line2);
        for (View v : new View[]{top, value, arrow, line1, line2}) v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.setOnClickListener(v -> Core.speakNow(this, null));
        ui.add(card);

        graph = new Look.GraphView(this, ui.textColor());
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(150));
        gp.topMargin = ui.dp(10);
        ui.box.addView(graph, gp);

        ui.button(L.t(this, "speak"), R.drawable.ic_volume, () -> Core.speakNow(this, null)).setTextSize(20);

        ui.section("m_settings", L.t(this, "sec_settings"), R.drawable.ic_gear, true);
        ui.button(L.t(this, "p_alarms"), R.drawable.ic_bell, () -> page("alarms"));
        ui.button(L.t(this, "p_speech"), R.drawable.ic_volume, () -> page("speech"));
        ui.button(L.t(this, "p_quiet"), R.drawable.ic_moon, () -> page("quiet"));
        ui.button(L.t(this, "p_notif"), R.drawable.ic_notif, () -> page("notif"));
        ui.button(L.t(this, "p_forward"), R.drawable.ic_send, () -> page("forward"));
        ui.button(L.t(this, "p_widgets"), R.drawable.ic_widgets, () -> page("widgets"));
        ui.button(L.t(this, "p_lang"), R.drawable.ic_globe, () -> page("lang"));

        journalBox = ui.section("m_journal", L.t(this, "sec_journal"), R.drawable.ic_book, false);
        ui.end();

        ui.section("m_service", L.t(this, "sec_service"), R.drawable.ic_wrench, false);
        ui.button(L.t(this, "p_update"), R.drawable.ic_refresh, () -> page("update"));
        ui.button(L.t(this, "p_diag"), R.drawable.ic_wrench, () -> page("diag"));
        ui.button(L.t(this, "p_help"), R.drawable.ic_help, () -> page("help"));
        ui.end();
        setContentView(ui.root);

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && !Prefs.b(this, "st_notif_asked", false)) {
            Prefs.put(this, "st_notif_asked", true);
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }
        Speaker.get(this).warm();
        Updater.auto(this, false);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
        h.removeCallbacks(tick);
        h.postDelayed(tick, 30_000);
        if (Prefs.b(this, "service_on", true)) GlucoseService.start(this, "відкрито додаток");
    }

    @Override
    protected void onPause() {
        h.removeCallbacks(tick);
        super.onPause();
    }

    private void refresh() {
        Reading r = Core.last(this);
        card.setBackground(Ui.rounded(Look.color(this, r), ui.dp(22)));
        String desc;
        if (r == null) {
            value.setText("--");
            arrow.setText("");
            line1.setText(L.t(this, "no_data_yet"));
            line2.setText(L.t(this, "see_help"));
            desc = L.t(this, "no_data_yet") + ". " + L.t(this, "see_help");
        } else {
            long age = (System.currentTimeMillis() - r.time) / 60000;
            value.setText(Fmt.value(this, r.mmol));
            arrow.setText(Trend.arrow(r.trend));
            String trend = r.trend == Trend.NONE ? "" : Trend.words(this, r.trend);
            String state = Look.stateWord(this, r.mmol);
            line1.setText(trend.isEmpty() ? state : trend + " · " + state);
            String d = Look.delta(this, r);
            line2.setText(Fmt.time(r.time) + " · " + (age >= 1 ? L.ago(this, age) : L.t(this, "just_now"))
                    + (d == null ? "" : " · " + L.t(this, "per5", d)) + " · " + Fmt.unitL(this));
            desc = Fmt.value(this, r.mmol) + " " + Fmt.unitL(this) + (trend.isEmpty() ? "" : ", " + trend) + ", " + state
                    + ", " + (age >= 1 ? L.ago(this, age) : L.t(this, "just_now")) + ". " + L.t(this, "card_hint");
        }
        card.setContentDescription(desc);
        graph.refresh();

        journalBox.removeAllViews();
        List<Reading> list = Journal.last(this, 12);
        for (Reading x : list) {
            TextView t = new TextView(this);
            t.setTextSize(17);
            t.setPadding(ui.dp(4), ui.dp(4), 0, ui.dp(4));
            t.setText(Fmt.time(x.time) + "  —  " + Fmt.value(this, x.mmol) + " " + Trend.arrow(x.trend)
                    + (x.trend == Trend.NONE ? "" : "  " + Trend.words(this, x.trend)));
            int s = Look.state(this, x.mmol);
            if (s != 0) t.setTextColor(s < 0 ? Look.RED : Look.ORANGE);
            journalBox.addView(t);
        }
        if (list.isEmpty()) {
            TextView t = new TextView(this);
            t.setText(L.t(this, "j_empty"));
            t.setTextSize(17);
            journalBox.addView(t);
        }
        android.widget.Button all = new android.widget.Button(this);
        all.setAllCaps(false);
        all.setText(L.t(this, "j_all"));
        all.setOnClickListener(v -> startActivity(new Intent(this, JournalActivity.class)));
        journalBox.addView(all);
    }

    private void page(String p) {
        startActivity(new Intent(this, PageActivity.class).putExtra("page", p));
    }
}
