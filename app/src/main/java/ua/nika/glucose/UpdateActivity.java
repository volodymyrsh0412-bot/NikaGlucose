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
        setTitle(L.t(this, "p_update"));
        ui.header(L.t(this, "p_update"));
        st = ui.text(L.t(this, "u_checking"));
        act = ui.button(L.t(this, "u_again"), this::onAct);
        setContentView(ui.root);
        check();
    }

    private void check() {
        info = null;
        st.setText(L.t(this, "u_checking"));
        new Thread(() -> {
            try {
                Updater.Info i = Updater.check(this);
                runOnUiThread(() -> show(i));
            } catch (Exception e) {
                Diary.log(this, "Оновлення: " + e.getMessage());
                Prefs.put(this, "st_upd_result", "помилка: " + e.getMessage());
                runOnUiThread(() -> {
                    st.setText(L.t(this, "u_fail", e.getMessage()));
                    act.setText(L.t(this, "u_again"));
                });
            }
        }).start();
    }

    private void show(Updater.Info i) {
        if (i.code > BuildConfig.VERSION_CODE && !i.apk.isEmpty()) {
            info = i;
            st.setText(L.t(this, "u_new", i.code, BuildConfig.VERSION_CODE)
                    + (i.notes.isEmpty() ? "" : "\n" + i.notes));
            act.setText(L.t(this, "u_install", i.code));
        } else {
            info = null;
            st.setText(L.t(this, "u_latest", BuildConfig.VERSION_CODE, i.code));
            act.setText(L.t(this, "u_again"));
        }
    }

    private void onAct() {
        if (info == null) {
            check();
            return;
        }
        final String url = info.apk;
        act.setEnabled(false);
        st.setText(L.t(this, "u_downloading"));
        new Thread(() -> {
            try {
                File f = Updater.download(this, url, p -> runOnUiThread(() -> st.setText(p)));
                runOnUiThread(() -> {
                    act.setEnabled(true);
                    if (Updater.install(this, f)) st.setText(L.t(this, "u_opened"));
                    else st.setText(L.t(this, "u_allow"));
                });
            } catch (Exception e) {
                Diary.log(this, "Оновлення: помилка завантаження " + e);
                runOnUiThread(() -> {
                    act.setEnabled(true);
                    st.setText(L.t(this, "u_dl_fail", e.getMessage()));
                });
            }
        }).start();
    }
}
