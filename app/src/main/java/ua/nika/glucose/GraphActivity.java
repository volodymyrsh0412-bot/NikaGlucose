package ua.nika.glucose;

import android.os.Bundle;
import android.widget.LinearLayout;

import java.util.List;

/** Версія 8: графік звуком, пальцем, словами і списком. */
public class GraphActivity extends BaseActivity {
    private Ui ui;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(L.t(this, "gr_title"));
        ui = new Ui(this);
        ui.header(L.t(this, "gr_title"));
        final int hours = Math.max(3, Prefs.num(this, "gr_hours", 3));
        String[] hv = {"3", "6", "12", "24"}, hn = new String[4], sv = {"5", "8", "12"}, sn = new String[3];
        for (int i = 0; i < 4; i++) hn[i] = L.hours(this, Integer.parseInt(hv[i]));
        for (int i = 0; i < 3; i++) sn[i] = L.t(this, "seconds", sv[i]);
        ui.choice("gr_hours", L.t(this, "gr_span"), hn, hv, "3", () -> Ui.restart(this, "gr_hours"));

        List<Reading> l = Look.recent(this, hours);
        ui.text(Graphs.words(this, l, hours));
        ui.button(L.t(this, "gr_play"), R.drawable.ic_sound, () -> {
            if (!Graphs.play(this, hours, Prefs.num(this, "gr_sec", 8))) ui.toast(L.t(this, "gr_empty", L.hours(this, hours)));
        });
        ui.choice("gr_sec", L.t(this, "gr_sec"), sn, sv, "8", null);
        ui.button(L.t(this, "gr_say"), R.drawable.ic_volume, () -> Speaker.get(this).speak(Graphs.words(this, Look.recent(this, hours), hours), null));

        ui.text(L.t(this, "gr_finger"));
        Look.GraphView g = new Look.GraphView(this, Style.black(this) ? Style.fg(this) : ui.textColor());
        g.hours = hours;
        g.touch = true;
        g.refresh();
        ui.box.addView(g, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, ui.dp(260)));

        ui.section("g_list", L.t(this, "gr_list"), R.drawable.ic_book, false);
        long now = System.currentTimeMillis();
        for (int i = 0; i < hours; i++) {
            long to = now - i * 3600_000L, from = to - 3600_000L;
            double sum = 0, min = 99, max = 0;
            int n = 0;
            for (Reading r : l) if (r.time > from && r.time <= to) {
                sum += r.mmol;
                min = Math.min(min, r.mmol);
                max = Math.max(max, r.mmol);
                n++;
            }
            String s = Fmt.time(from) + "–" + Fmt.time(to) + ": ";
            ui.text(s + (n == 0 ? L.t(this, "gr_hole") : L.t(this, "gr_row", Fmt.value(this, sum / n), Fmt.value(this, min), Fmt.value(this, max))));
        }
        ui.end();
        setContentView(ui.root);
        ui.restore();
    }

    @Override
    protected void onPause() {
        Graphs.silence();
        super.onPause();
    }
}
