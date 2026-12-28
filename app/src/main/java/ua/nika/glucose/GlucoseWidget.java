package ua.nika.glucose;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.RemoteViews;

/**
 * Version 5: widgets for the home screen. Three kinds in the list of widgets (a row, a square and a big
 * one with the graph); each can be resized, and the content follows the size. A touch with the screen
 * reader reads all that is on the widget; a double tap says the value or opens the app (a setting of the
 * widget); a double tap and hold gives the launcher's menu: move, resize, remove, widget settings.
 */
public class GlucoseWidget extends AppWidgetProvider {
    static final Class<?>[] KINDS = {WidgetRow.class, WidgetSquare.class, WidgetBig.class};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        update(c, m, id);
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        android.content.SharedPreferences.Editor e = Prefs.p(c).edit();
        for (int id : ids) for (String k : new String[]{"style", "trend", "age", "graph", "tap"}) e.remove("w" + id + "_" + k);
        e.apply();
    }

    static void updateAll(Context c0) {
        Context c = c0.getApplicationContext();
        try {
            AppWidgetManager m = AppWidgetManager.getInstance(c);
            for (Class<?> k : KINDS) for (int id : m.getAppWidgetIds(new ComponentName(c, k))) update(c, m, id);
        } catch (Exception e) {
            Diary.log(c, "Віджети: помилка " + e);
        }
    }

    static String style(Context c, int id) {
        return Prefs.s(c, "w" + id + "_style", "state");
    }

    static void update(Context c, AppWidgetManager m, int id) {
        try {
            Bundle o = m.getAppWidgetOptions(id);
            int w = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 250);
            int h = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 110);
            boolean big = w >= 240 && h >= 100;
            int layout = h < 100 ? R.layout.widget_row : big ? R.layout.widget_big : R.layout.widget_mid;
            RemoteViews v = new RemoteViews(c.getPackageName(), layout);

            Reading r = Core.last(c);
            long now = System.currentTimeMillis();
            String st = style(c, id);
            int bg;
            switch (st) {
                case "light": bg = R.drawable.wbg_light; break;
                case "dark": bg = R.drawable.wbg_dark; break;
                case "clear": bg = R.drawable.wbg_clear; break;
                default:
                    int s = Look.shown(c, r);
                    boolean cb = Prefs.b(c, "lk_cb", false);
                    bg = s == 2 ? R.drawable.wbg_grey : s < 0 ? (cb ? R.drawable.wbg_darkred : R.drawable.wbg_red)
                            : s > 0 ? R.drawable.wbg_orange : cb ? R.drawable.wbg_blue : R.drawable.wbg_green;
            }
            int fg = st.equals("light") ? 0xFF202124 : 0xFFFFFFFF;
            v.setInt(R.id.root, "setBackgroundResource", bg);
            v.setTextColor(R.id.value, fg);
            v.setTextColor(R.id.arrow, fg);
            v.setTextColor(R.id.info, fg);

            String desc;
            if (r == null) {
                v.setTextViewText(R.id.value, "--");
                v.setTextViewText(R.id.arrow, "");
                v.setTextViewText(R.id.info, L.t(c, "waiting"));
                desc = L.t(c, "glucose") + ". " + L.t(c, "waiting");
            } else {
                long age = (now - r.time) / 60000;
                v.setTextViewText(R.id.value, Fmt.value(c, r.mmol));
                v.setTextViewText(R.id.arrow, Trend.arrow(r.trend));
                StringBuilder info = new StringBuilder();
                if (Prefs.b(c, "w" + id + "_trend", true) && r.trend != Trend.NONE) info.append(Trend.words(c, r.trend));
                if (Prefs.b(c, "w" + id + "_age", true)) {
                    if (info.length() > 0) info.append('\n');
                    info.append(age >= 1 ? L.ago(c, age) : Fmt.time(r.time));
                }
                v.setTextViewText(R.id.info, info.toString());
                desc = L.t(c, "glucose") + " " + (Look.hiddenLow(c, r) ? L.t(c, "low_by_sensor", Fmt.value(c, r.raw), Fmt.value(c, r.mmol)) : Fmt.value(c, r.mmol))
                        + (r.trend == Trend.NONE ? "" : ", " + Trend.words(c, r.trend))
                        + ", " + (age >= 1 ? L.ago(c, age) : L.t(c, "just_now"));
            }
            boolean speak = !"open".equals(Prefs.s(c, "w" + id + "_tap", "speak"));
            v.setContentDescription(R.id.root, desc);

            PendingIntent tap = speak
                    ? PendingIntent.getBroadcast(c, 1000 + id,
                        new Intent(c, GlucoseReceiver.class).setAction(GlucoseReceiver.SPEAK).putExtra("from", "віджет"),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT)
                    : PendingIntent.getActivity(c, 2000 + id, new Intent(c, MainActivity.class),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            v.setOnClickPendingIntent(R.id.root, tap);

            if (layout == R.layout.widget_big) {
                PendingIntent say = PendingIntent.getBroadcast(c, 3000 + id,
                        new Intent(c, GlucoseReceiver.class).setAction(GlucoseReceiver.SPEAK).putExtra("from", "віджет"),
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
                v.setOnClickPendingIntent(R.id.speak, say);
                v.setContentDescription(R.id.speak, L.t(c, "speak"));
                if (Prefs.b(c, "w" + id + "_graph", true)) {
                    float dens = c.getResources().getDisplayMetrics().density;
                    int gw = Math.min(900, Math.max(200, (int) (w * dens)));
                    int gh = Math.min(400, Math.max(80, (int) ((h - 70) * dens)));
                    v.setImageViewBitmap(R.id.graph, Look.graphBitmap(c, gw, gh, fg));
                    v.setContentDescription(R.id.graph, L.t(c, "graph_h", L.hours(c, 3)) + ". " + Graphs.words(c, Look.recent(c, 3), 3));
                    v.setViewVisibility(R.id.graph, android.view.View.VISIBLE);
                } else {
                    v.setViewVisibility(R.id.graph, android.view.View.GONE);
                }
            }
            m.updateAppWidget(id, v);
        } catch (Exception e) {
            Diary.log(c, "Віджет " + id + ": помилка " + e);
        }
    }
}
