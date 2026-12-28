package ua.nika.glucose;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.List;

/** Version 5: the value card, the graph, the big «Say» button and sections that open and close. */
public class MainActivity extends BaseActivity {
    private TextView value, arrow, line1, line2;
    private LinearLayout card;
    private Look.GraphView graph;
    private LinearLayout journalBox;
    private TextView owner, allOff, calNote;
    private android.widget.Button same, fresh;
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
        final int on = Style.black(this) ? Style.fg(this) : 0xFFFFFFFF;
        FlowRow top = new FlowRow(this);
        value = new TextView(this);
        Style.digits(value, 56);
        value.setTextColor(on);
        value.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        arrow = new TextView(this);
        Style.digits(arrow, 44);
        arrow.setTextColor(on);
        arrow.setPadding(ui.dp(12), 0, 0, 0);
        top.addView(value);
        top.addView(arrow);
        line1 = new TextView(this);
        Style.text(line1, 19);
        line1.setTextColor(on);
        line2 = new TextView(this);
        Style.text(line2, 15);
        line2.setTextColor(on);
        card.addView(top);
        card.addView(line1);
        card.addView(line2);
        for (View v : new View[]{top, value, arrow, line1, line2}) v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        card.setOnClickListener(v -> Core.speakNow(this, null));
        card.setAccessibilityDelegate(new Hear(L.t(this, "hear")));
        ui.add(card);

        // Попередження, які не можна сховати.
        allOff = ui.text(L.t(this, "own_all_off"));
        allOff.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        if (!Style.black(this)) allOff.setTextColor(Look.ink(this, -1));
        calNote = ui.text("");
        same = ui.button(L.t(this, "cal_same_yes"), () -> { Cal.same(this, true); refresh(); });
        fresh = ui.button(L.t(this, "cal_new"), () -> { Cal.same(this, false); refresh(); });
        owner = ui.text("");

        graph = new Look.GraphView(this, Style.black(this) ? Style.fg(this) : ui.textColor());
        graph.setClickable(true);
        graph.setOnClickListener(v -> startActivity(new Intent(this, GraphActivity.class)));
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(150));
        gp.topMargin = ui.dp(10);
        ui.box.addView(graph, gp);

        Style.button(ui.button(L.t(this, "speak"), R.drawable.ic_volume, () -> Core.speakNow(this, null)), 20);
        ui.button(L.t(this, "ask"), R.drawable.ic_mic, () -> startActivity(new Intent(this, AskActivity.class)));
        ui.button(L.t(this, "help_me"), R.drawable.ic_sos, () -> startActivity(new Intent(this, HelpActivity.class)));
        ui.button(L.t(this, "sr_title"), R.drawable.ic_search, () -> page("search"));

        boolean all = ui.all();
        part("cal", R.drawable.ic_drop, "cal");
        part("alarms", R.drawable.ic_bell, "alarms", "quiet");
        part("voice", R.drawable.ic_mic, "voice");
        if (all) part("speech", R.drawable.ic_volume, "speech", "vib");
        else part("speech", R.drawable.ic_volume, "speech");
        ui.section("m8_diary", L.t(this, "m_diary"), R.drawable.ic_book, false);
        ui.button(L.t(this, "p_events"), () -> page("events"));
        ui.button(L.t(this, "p_remind"), () -> page("remind"));
        ui.header(L.t(this, "sec_journal"));
        journalBox = new LinearLayout(this);
        journalBox.setOrientation(LinearLayout.VERTICAL);
        ui.add(journalBox);
        ui.button(L.t(this, "j_all"), () -> startActivity(new Intent(this, JournalActivity.class)));
        ui.section("m8_report", L.t(this, "p_report"), R.drawable.ic_chart, false);
        ui.button(L.t(this, "p_report"), () -> page("report"));
        ui.button(L.t(this, "gr_title"), () -> startActivity(new Intent(this, GraphActivity.class)));
        part("family", R.drawable.ic_people, "family", "forward");
        ui.section("m8_notif", L.t(this, "m_notif"), R.drawable.ic_notif, false);
        ui.button(L.t(this, "p_notif"), () -> page("notif"));
        ui.button(L.t(this, "p_widgets"), () -> page("widgets"));
        ui.section("m8_look", L.t(this, "p_look"), R.drawable.ic_eye, false);
        ui.button(L.t(this, "p_look"), () -> page("look"));
        ui.button(L.t(this, "big_title"), () -> startActivity(new Intent(this, BigActivity.class)));
        part("lang", R.drawable.ic_globe, "lang");
        part("update", R.drawable.ic_refresh, "update");
        part("diag", R.drawable.ic_wrench, "diag");
        part("help", R.drawable.ic_help, "help");
        ui.end();
        setContentView(ui.root);
        ui.restore();
        if (!Prefs.b(this, "setup_done", true) && b == null) startActivity(new Intent(this, SetupActivity.class));

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                && !Prefs.b(this, "st_notif_asked", false) && Prefs.b(this, "setup_done", true)) {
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

    /** Розділ з однією чи кількома сторінками. */
    private void part(String key, int icon, String... pages) {
        ui.section("m8_" + key, L.t(this, "p_" + key), icon, false);
        for (String p : pages) ui.button(PageActivity.name(this, p), () -> page(p));
    }

    /** Заливка картки: у чорних темах — чорна з кольоровою рамкою. */
    static void paint(Context c, View v, int state) {
        float d = c.getResources().getDisplayMetrics().density;
        android.graphics.drawable.GradientDrawable g = Ui.rounded(Style.black(c) ? 0xFF000000 : Look.fill(c, state), 22 * d);
        if (Style.black(c)) g.setStroke(Math.round(4 * d), Look.ink(c, state));
        v.setBackground(g);
    }

    /** Текст змінюється лише тоді, коли він справді інший: скрінрідер не перебивається. */
    private static void put(TextView t, String s) {
        if (!s.contentEquals(t.getText())) t.setText(s);
    }

    private static void show(View v, boolean on) {
        int x = on ? View.VISIBLE : View.GONE;
        if (v.getVisibility() != x) v.setVisibility(x);
    }

    private void refresh() {
        Reading r = Core.last(this);
        paint(this, card, Look.shown(this, r));
        String desc;
        if (r == null) {
            put(value, "--");
            put(arrow, "");
            put(line1, L.t(this, "no_data_yet"));
            put(line2, L.t(this, "see_help"));
            desc = L.t(this, "no_data_yet") + ". " + L.t(this, "see_help");
        } else {
            long age = (System.currentTimeMillis() - r.time) / 60000;
            put(value, Fmt.value(this, r.mmol));
            put(arrow, Trend.arrow(r.trend));
            String trend = r.trend == Trend.NONE ? "" : Trend.words(this, r.trend);
            String state = Look.stateWord(this, r);
            put(line1, trend.isEmpty() ? state : trend + " · " + state);
            String d = Look.delta(this, r);
            put(line2, Fmt.time(r.time) + " · " + (age >= 1 ? L.ago(this, age) : L.t(this, "just_now"))
                    + (d == null ? "" : " · " + L.t(this, "per5", d)) + " · " + Fmt.unitL(this));
            desc = Fmt.value(this, r.mmol) + " " + Fmt.unitL(this) + (trend.isEmpty() ? "" : ", " + trend) + ", " + state
                    + ", " + (age >= 1 ? L.ago(this, age) : L.t(this, "just_now"));
        }
        if (!desc.contentEquals(card.getContentDescription() == null ? "" : card.getContentDescription())) card.setContentDescription(desc);

        String o = Alarms.owner(this);
        put(owner, L.t(this, "own_line", L.t(this, "own_" + o)));
        show(allOff, o.equals("jug") && !Alarms.on(this, "nodata"));
        boolean hold = Cal.hold(this);
        String note = Prefs.s(this, "st_cal_note", "");
        put(calNote, hold && note.isEmpty() ? L.t(this, "cal_over") + ". " + L.t(this, "cal_same_q") : note);
        show(calNote, hold || !note.isEmpty());
        show(same, hold);
        show(fresh, hold);

        if (!Journal.ready) {
            // Старий журнал ще переноситься: число вже видно, графік з'явиться за мить.
            h.postDelayed(this::refresh, 400);
            return;
        }
        graph.refresh();
        List<Reading> list = Journal.last(this, 12);
        int n = Math.max(1, list.size());
        // Рядки лишаються ті самі, змінюється лише текст: фокус не губиться.
        while (journalBox.getChildCount() < n) {
            TextView t = new TextView(this);
            Style.text(t, 17);
            t.setPadding(ui.dp(4), ui.dp(4), 0, ui.dp(4));
            journalBox.addView(t);
        }
        while (journalBox.getChildCount() > n) journalBox.removeViewAt(journalBox.getChildCount() - 1);
        if (list.isEmpty()) put((TextView) journalBox.getChildAt(0), L.t(this, "j_empty"));
        for (int i = 0; i < list.size(); i++) {
            Reading x = list.get(i);
            TextView t = (TextView) journalBox.getChildAt(i);
            int s = Look.state(this, x);
            put(t, Fmt.time(x.time) + "  —  " + Fmt.value(this, x.mmol) + " " + Trend.arrow(x.trend)
                    + (x.trend == Trend.NONE ? "" : "  " + Trend.words(this, x.trend)) + (s == 0 ? "" : ", " + Look.stateWord(this, x)));
            if (!Style.black(this)) t.setTextColor(s == 0 ? ui.textColor() : Look.ink(this, s));
        }
    }

    private void page(String p) {
        startActivity(new Intent(this, PageActivity.class).putExtra("page", p));
    }
}
