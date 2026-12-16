package ua.nika.glucose;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.TextView;

import java.util.List;

/** The journal of values, newest first. Version 5: colors and languages. */
public class JournalActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(L.t(this, "j_title"));
        Ui ui = new Ui(this);
        ui.header(L.t(this, "j_title"));
        List<Reading> list = Journal.last(this, 300);
        ui.button(L.t(this, "j_share"), R.drawable.ic_send, () -> {
            try {
                Ui.share(this, Journal.exportCsv(this), "text/csv");
            } catch (Exception e) {
                ui.alert(L.t(this, "error"), e.toString());
            }
        });
        ui.button(L.t(this, "j_clear"), () -> new AlertDialog.Builder(this).setTitle(L.t(this, "j_clear") + "?")
                .setMessage(L.t(this, "j_clear_text"))
                .setPositiveButton(L.t(this, "clear"), (d, w) -> {
                    Journal.clear(this);
                    Diary.log(this, "Журнал очищено");
                    recreate();
                })
                .setNegativeButton(L.t(this, "cancel"), null).show());
        ui.text(list.isEmpty() ? L.t(this, "j_empty") : L.t(this, "j_shown", list.size()));
        String day = "";
        for (Reading r : list) {
            String d = Fmt.dateTime(r.time).substring(0, 5);
            if (!d.equals(day)) {
                day = d;
                ui.header(d);
            }
            TextView t = ui.text(Fmt.time(r.time) + "  —  " + Fmt.value(this, r.mmol) + " " + Trend.arrow(r.trend)
                    + (r.trend == Trend.NONE ? "" : "  " + Trend.words(this, r.trend)));
            int s = Look.state(this, r.mmol);
            if (s != 0) {
                t.setTextColor(s < 0 ? Look.RED : Look.ORANGE);
                t.setContentDescription(t.getText() + ", " + Look.stateWord(this, r.mmol));
            }
        }
        setContentView(ui.root);
    }
}
