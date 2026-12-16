package ua.nika.glucose;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.os.Bundle;

/** Version 5: the settings of one widget, when it is placed and later from «Widget settings». */
public class WidgetConfigActivity extends Activity {
    private int id = AppWidgetManager.INVALID_APPWIDGET_ID;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setResult(RESULT_CANCELED);
        Bundle ex = getIntent().getExtras();
        if (ex != null) id = ex.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID);
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID) {
            finish();
            return;
        }
        setTitle(L.t(this, "w_settings"));
        Ui ui = new Ui(this);
        ui.header(L.t(this, "w_settings"));
        ui.choice("w" + id + "_style", L.t(this, "w_style"),
                new String[]{L.t(this, "w_style_state"), L.t(this, "w_style_light"), L.t(this, "w_style_dark"), L.t(this, "w_style_clear")},
                new String[]{"state", "light", "dark", "clear"}, "state", null);
        ui.sw("w" + id + "_trend", L.t(this, "w_trend"), true, null);
        ui.sw("w" + id + "_age", L.t(this, "w_age"), true, null);
        ui.sw("w" + id + "_graph", L.t(this, "w_graph"), true, null);
        ui.choice("w" + id + "_tap", L.t(this, "w_tap"),
                new String[]{L.t(this, "w_tap_speak"), L.t(this, "w_tap_open")},
                new String[]{"speak", "open"}, "speak", null);
        ui.text(L.t(this, "w_help"));
        ui.button(L.t(this, "done"), () -> {
            GlucoseWidget.update(this, AppWidgetManager.getInstance(this), id);
            setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
            finish();
        });
        setContentView(ui.root);
    }
}
