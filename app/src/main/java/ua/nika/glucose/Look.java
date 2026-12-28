package ua.nika.glucose;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Version 5: colors of the state, the graph of the last hours and the number for the status bar. */
final class Look {
    static final int GREEN = 0xFF2E7D32, ORANGE = 0xFFB84C00, RED = 0xFFC62828, GREY = 0xFF546E7A;

    private Look() {}

    static double low(Context c) {
        return Alarms.level(c, "low");
    }

    static double high(Context c) {
        return Alarms.level(c, "high");
    }

    /** Версія 8: датчик показує низьке, а виправлене число в нормі або вище. */
    static boolean hiddenLow(Context c, Reading r) {
        return r.raw < low(c) && r.mmol >= low(c);
    }

    /** Стан для картки: низький за датчиком теж низький. */
    static int state(Context c, Reading r) {
        return hiddenLow(c, r) ? -1 : state(c, r.mmol);
    }

    static String stateWord(Context c, Reading r) {
        return hiddenLow(c, r) ? L.t(c, "st_low_sensor", Fmt.value(c, r.raw)) : stateWord(c, r.mmol);
    }

    /** Колір стану на заливці з білим текстом: -1 низький, 0 норма, 1 високий, 2 немає свіжих даних. */
    static int fill(Context c, int s) {
        boolean cb = Prefs.b(c, "lk_cb", false);
        return s == 2 ? GREY : s < 0 ? (cb ? 0xFF8B0000 : RED) : s > 0 ? ORANGE : cb ? 0xFF1565C0 : GREEN;
    }

    /** Колір стану для тексту і точок на тлі вікна (на темному — світліший). */
    static int ink(Context c, int s) {
        if (!Style.isNight(c)) return fill(c, s);
        return s == 2 ? 0xFFB0BEC5 : s < 0 ? 0xFFFF8A80 : s > 0 ? 0xFFFFB74D : Prefs.b(c, "lk_cb", false) ? 0xFF90CAF9 : 0xFF81C784;
    }

    static int shown(Context c, Reading r) {
        if (r == null || System.currentTimeMillis() - r.time > 15 * 60_000L) return 2;
        return state(c, r);
    }

    /** -1 low, 0 in range, 1 high. */
    static int state(Context c, double mmol) {
        if (mmol < low(c)) return -1;
        if (mmol > high(c)) return 1;
        return 0;
    }

    static int color(Context c, Reading r) {
        return fill(c, shown(c, r));
    }

    static String stateWord(Context c, double mmol) {
        int s = state(c, mmol);
        return L.t(c, s < 0 ? "st_low" : s > 0 ? "st_high" : "st_ok");
    }

    /** Change during about the last 5 minutes, e.g. «+0,3», or null. */
    static String delta(Context c, Reading r) {
        if (r == null) return null;
        for (Reading o : Journal.last(c, 20)) {
            long d = r.time - o.time;
            if (d >= 4 * 60_000L && d <= 15 * 60_000L) {
                double diff = (r.raw - o.raw) * 5 * 60_000.0 / d;
                if (Fmt.mg(c)) {
                    long v = Math.round(diff * Parse.MG);
                    return (v > 0 ? "+" : "") + v;
                }
                String s = String.format(java.util.Locale.US, "%.1f", diff).replace('.', ',');
                if (s.equals("-0,0")) s = "0,0";
                return (diff > 0.049 ? "+" : "") + s;
            }
        }
        return null;
    }

    /** The readings of the last [hours], oldest first. */
    static List<Reading> recent(Context c, int hours) {
        if (!Journal.ready) return new ArrayList<>();
        return Journal.since(c, System.currentTimeMillis() - hours * 3600_000L);
    }

    /** Draws the graph: the band of the range, the line and the points in the colors of the state. */
    static void drawGraph(Context c, Canvas cv, int w, int h, List<Reading> list, int textColor, int hours, boolean ink) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        long now = System.currentTimeMillis();
        long from = now - hours * 3600_000L;
        float thick = Style.scale(c, "lk_line");
        double top = 14, bottom = 2;
        for (Reading r : list) {
            top = Math.max(top, r.mmol + 1);
            bottom = Math.min(bottom, r.mmol - 1);
        }
        final double t = top, b = bottom;
        float pad = h * 0.06f;
        java.util.function.DoubleUnaryOperator y = v -> (float) (pad + (t - v) / (t - b) * (h - 2 * pad));
        // range band
        p.setColor((fill(c, 0) & 0x00FFFFFF) | (Style.isNight(c) ? 0x66000000 : 0x33000000));
        cv.drawRect(0, (float) y.applyAsDouble(high(c)), w, (float) y.applyAsDouble(low(c)), p);
        // grid lines and the hours
        p.setColor((textColor & 0x00FFFFFF) | 0x33000000);
        p.setStrokeWidth(Math.max(1, h / 150f));
        for (int k = 1; k <= 2; k++) {
            float x = w * k / 3f;
            cv.drawLine(x, 0, x, h, p);
        }
        if (list.isEmpty()) {
            p.setColor((textColor & 0x00FFFFFF) | 0x99000000);
            p.setTextSize(h / 8f);
            p.setTextAlign(Paint.Align.CENTER);
            cv.drawText(L.t(c, "graph_empty"), w / 2f, h / 2f, p);
            return;
        }
        Path path = new Path();
        boolean first = true;
        long prev = 0;
        for (Reading r : list) {
            float x = (float) ((r.time - from) * (double) w / (now - from));
            float yy = (float) y.applyAsDouble(r.mmol);
            // Пропуск даних — розрив лінії.
            if (first || r.time - prev > Stats.HOLE) path.moveTo(x, yy);
            else path.lineTo(x, yy);
            first = false;
            prev = r.time;
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2, h / 60f) * thick);
        p.setColor((textColor & 0x00FFFFFF) | 0xAA000000);
        cv.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
        float rad = Math.max(2, h / 45f) * thick * (hours > 3 ? 0.6f : 1f);
        for (Reading r : list) {
            float x = (float) ((r.time - from) * (double) w / (now - from));
            int s = state(c, r.mmol);
            p.setColor(ink ? ink(c, s) : fill(c, s));
            cv.drawCircle(x, (float) y.applyAsDouble(r.mmol), rad, p);
        }
    }

    static Bitmap graphBitmap(Context c, int w, int h, int textColor) {
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawGraph(c, new Canvas(bm), w, h, recent(c, 3), textColor, 3, false);
        return bm;
    }

    /** The number for the status bar: white on transparent, as Android wants for small icons. */
    static Bitmap numberIcon(String text) {
        int size = 96;
        Bitmap bm = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas cv = new Canvas(bm);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        p.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(size);
        float w = p.measureText(text);
        if (w > size) p.setTextSize(size * size / w);
        Paint.FontMetrics fm = p.getFontMetrics();
        cv.drawText(text, size / 2f, size / 2f - (fm.ascent + fm.descent) / 2f, p);
        return bm;
    }

    /** Графік на екрані. Версія 8: будь-який проміжок; пальцем можна почути час і число. */
    static final class GraphView extends View {
        private final int textColor;
        int hours = 3;
        /** Чи каже число під пальцем (на екрані «Графік»). */
        boolean touch;
        private List<Reading> list = new ArrayList<>();
        private long said;

        GraphView(Context c, int textColor) {
            super(c);
            this.textColor = textColor;
            setFocusable(true);
            refresh();
        }

        void refresh() {
            list = recent(getContext(), hours);
            String d = L.t(getContext(), "graph_h", L.hours(getContext(), hours)) + ". " + Graphs.words(getContext(), list, hours);
            if (!d.contentEquals(getContentDescription() == null ? "" : getContentDescription())) setContentDescription(d);
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            drawGraph(getContext(), canvas, getWidth(), getHeight(), list, textColor, hours, true);
        }

        private void at(float x) {
            if (!touch || list.isEmpty() || getWidth() <= 0) return;
            long now = System.currentTimeMillis(), span = hours * 3600_000L;
            long t = now - span + (long) (span * Math.max(0, Math.min(1, x / getWidth())));
            Reading best = null;
            for (Reading r : list) if (best == null || Math.abs(r.time - t) < Math.abs(best.time - t)) best = r;
            if (best == null || best.time == said) return;
            boolean hole = Math.abs(best.time - t) > Stats.HOLE;
            if (hole) {
                if (said == -1) return;
                said = -1;
                Speaker.get(getContext()).now(L.t(getContext(), "gr_hole"));
                return;
            }
            said = best.time;
            Speaker.get(getContext()).now(Fmt.time(best.time) + ", " + Fmt.value(getContext(), best.mmol));
        }

        @Override
        public boolean onHoverEvent(android.view.MotionEvent e) {
            if (!touch) return super.onHoverEvent(e);
            if (e.getActionMasked() == android.view.MotionEvent.ACTION_HOVER_EXIT) said = 0;
            else at(e.getX());
            super.onHoverEvent(e);
            return true;
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) {
            if (!touch) return super.onTouchEvent(e);
            int a = e.getActionMasked();
            if (a == android.view.MotionEvent.ACTION_DOWN && getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            if (a == android.view.MotionEvent.ACTION_DOWN || a == android.view.MotionEvent.ACTION_MOVE) at(e.getX());
            else said = 0;
            return true;
        }
    }
}
