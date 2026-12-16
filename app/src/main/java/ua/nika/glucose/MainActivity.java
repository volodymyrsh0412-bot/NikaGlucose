package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Ui ui = new Ui(this);
        ui.header(getString(R.string.app_name));
        status = ui.text("");
        ui.button("Сказати цукор зараз", () -> Core.speakNow(this, null));
        ui.header("Налаштування");
        ui.button("Озвучення", () -> page("speech"));
        ui.button("Тривоги", () -> page("alarms"));
        ui.button("Тихі години", () -> page("quiet"));
        ui.button("Пересилання родичам (Telegram, SMS)", () -> page("forward"));
        ui.button("Журнал значень", () -> startActivity(new Intent(this, JournalActivity.class)));
        ui.button("Оновлення", () -> page("update"));
        ui.button("Діагностика", () -> page("diag"));
        ui.button("Як налаштувати Juggluco і Ніку", () -> page("help"));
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
        if (Prefs.b(this, "service_on", true)) GlucoseService.start(this, "відкрито додаток");
    }

    private void refresh() {
        Reading r = Core.last(this);
        if (r == null) {
            status.setText("Ще немає даних від Juggluco. Відкрийте «Як налаштувати Juggluco і Ніку».");
        } else {
            long age = (System.currentTimeMillis() - r.time) / 60000;
            status.setText("Останнє: " + Fmt.value(this, r.mmol) + " " + Fmt.unit(this)
                    + (r.trend == Trend.NONE ? "" : ", " + Trend.words(r.trend))
                    + ", о " + Fmt.time(r.time) + (age >= 1 ? " (" + Fmt.ago(age) + ")" : "")
                    + ". Джерело: " + r.source + ".");
        }
    }

    private void page(String p) {
        startActivity(new Intent(this, PageActivity.class).putExtra("page", p));
    }
}
