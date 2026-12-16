package ua.nika.glucose;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import java.io.File;

/** Перевірка, завантаження і встановлення нової версії з GitHub. */
public class UpdateActivity extends Activity {
    private TextView st;
    private Button act;
    private Updater.Info info;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui ui = new Ui(this);
        ui.header("Оновлення");
        st = ui.text("Перевіряю…");
        act = ui.button("Перевірити ще раз", this::onAct);
        setContentView(ui.root);
        check();
    }

    private void check() {
        info = null;
        st.setText("Перевіряю…");
        new Thread(() -> {
            try {
                Updater.Info i = Updater.check(this);
                runOnUiThread(() -> show(i));
            } catch (Exception e) {
                Diary.log(this, "Оновлення: " + e.getMessage());
                Prefs.put(this, "st_upd_result", "помилка: " + e.getMessage());
                runOnUiThread(() -> {
                    st.setText("Не вдалося перевірити: " + e.getMessage());
                    act.setText("Перевірити ще раз");
                });
            }
        }).start();
    }

    private void show(Updater.Info i) {
        if (i.code > BuildConfig.VERSION_CODE && !i.apk.isEmpty()) {
            info = i;
            st.setText("Є нова версія " + i.code + ", у вас " + BuildConfig.VERSION_CODE + "."
                    + (i.notes.isEmpty() ? "" : "\nЩо нового: " + i.notes));
            act.setText("Завантажити та встановити версію " + i.code);
        } else {
            info = null;
            st.setText("У вас найновіша версія " + BuildConfig.VERSION_CODE + " (на GitHub " + i.code + ").");
            act.setText("Перевірити ще раз");
        }
    }

    private void onAct() {
        if (info == null) {
            check();
            return;
        }
        final String url = info.apk;
        act.setEnabled(false);
        st.setText("Завантажую…");
        new Thread(() -> {
            try {
                File f = Updater.download(this, url, p -> runOnUiThread(() -> st.setText(p)));
                runOnUiThread(() -> {
                    act.setEnabled(true);
                    if (Updater.install(this, f)) st.setText("Завантажено. Відкрито встановлення.");
                    else st.setText("Дозвольте встановлення з цього додатка, поверніться і натисніть кнопку ще раз.");
                });
            } catch (Exception e) {
                Diary.log(this, "Оновлення: помилка завантаження " + e);
                runOnUiThread(() -> {
                    act.setEnabled(true);
                    st.setText("Помилка завантаження: " + e.getMessage());
                });
            }
        }).start();
    }
}
