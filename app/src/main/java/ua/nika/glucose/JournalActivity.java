package ua.nika.glucose;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;

import java.util.List;

/** Журнал значень, найновіші зверху. */
public class JournalActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui ui = new Ui(this);
        ui.header("Журнал");
        List<Reading> list = Journal.last(this, 300);
        ui.button("Поділитися всім журналом (файл CSV)", () -> {
            try {
                Ui.share(this, Journal.exportCsv(this), "text/csv");
            } catch (Exception e) {
                ui.alert("Помилка", e.toString());
            }
        });
        ui.button("Очистити журнал", () -> new AlertDialog.Builder(this).setTitle("Очистити журнал?")
                .setMessage("Усі збережені значення буде видалено.")
                .setPositiveButton("Очистити", (d, w) -> {
                    Journal.clear(this);
                    Diary.log(this, "Журнал очищено");
                    recreate();
                })
                .setNegativeButton("Скасувати", null).show());
        ui.text(list.isEmpty() ? "Записів ще немає." : "Показано останні " + list.size() + " записів, найновіші зверху.");
        String day = "";
        for (Reading r : list) {
            String d = Fmt.dateTime(r.time).substring(0, 5);
            if (!d.equals(day)) {
                day = d;
                ui.header(d);
            }
            ui.text(Fmt.time(r.time) + " — " + Fmt.value(this, r.mmol)
                    + (r.trend == Trend.NONE ? "" : ", " + Trend.words(r.trend)));
        }
        setContentView(ui.root);
    }
}
