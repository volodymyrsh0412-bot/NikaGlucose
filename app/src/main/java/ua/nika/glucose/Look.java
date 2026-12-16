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
    static final int GREEN = 0xFF2E7D32, ORANGE = 0xFFEF6C00, RED = 0xFFC62828, GREY = 0xFF546E7A;

    private Look() {}

    static double low(Context c) {
        return Alarms.level(c, "low");
    }

    static double high(Context c) {
        return Alarms.level(c, "high");
    }

    /** -1 low, 0 in range, 1 high. */
    static int state(Context c, double mmol) {
        if (mmol < low(c)) return -1;
        if (mmol > high(c)) return 1;
        return 0;
    }

    static int color(Context c, Reading r) {
        if (r == null) return GREY;
        if (System.currentTimeMillis() - r.time > 15 * 60_000L) return GREY;
        int s = state(c, r.mmol);
        return s < 0 ? RED : s > 0 ? ORANGE : GREEN;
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
                double diff = (r.mmol - o.mmol) * 5 * 60_000.0 / d;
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
        long from = System.currentTimeMillis() - hours * 3600_000L;
        List<Reading> all = Journal.last(c, hours * 70);
        List<Reading> out = new ArrayList<>();
        for (int i = all.size() - 1; i >= 0; i--) if (all.get(i).time >= from) out.add(all.get(i));
        return out;
    }

    /** What the screen reader says for the graph. */
    static String graphText(Context c, List<Reading> list) {
        if (list.isEmpty()) return L.t(c, "graph_empty");
        double min = 99, max = 0;
        for (Reading r : list) {
            min = Math.min(min, r.mmol);
            max = Math.max(max, r.mmol);
        }
        return L.t(c, "graph_desc", Fmt.value(c, min), Fmt.value(c, max));
    }

    /** Draws the graph: the band of the range, the line and the points in the colors of the state. */
    static void drawGraph(Context c, Canvas cv, int w, int h, List<Reading> list, int textColor) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        long now = System.currentTimeMillis();
        long from = now - 3 * 3600_000L;
        double top = 14, bottom = 2;
        for (Reading r : list) {
            top = Math.max(top, r.mmol + 1);
            bottom = Math.min(bottom, r.mmol - 1);
        }
        final double t = top, b = bottom;
        float pad = h * 0.06f;
        java.util.function.DoubleUnaryOperator y = v -> (float) (pad + (t - v) / (t - b) * (h - 2 * pad));
        // range band
        p.setColor(0x332E7D32);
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
        for (Reading r : list) {
            float x = (float) ((r.time - from) * (double) w / (now - from));
            float yy = (float) y.applyAsDouble(r.mmol);
            if (first) path.moveTo(x, yy);
            else path.lineTo(x, yy);
            first = false;
        }
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(Math.max(2, h / 60f));
        p.setColor((textColor & 0x00FFFFFF) | 0xAA000000);
        cv.drawPath(path, p);
        p.setStyle(Paint.Style.FILL);
        float rad = Math.max(2, h / 45f);
        for (Reading r : list) {
            float x = (float) ((r.time - from) * (double) w / (now - from));
            int s = state(c, r.mmol);
            p.setColor(s < 0 ? RED : s > 0 ? ORANGE : GREEN);
            cv.drawCircle(x, (float) y.applyAsDouble(r.mmol), rad, p);
        }
    }

    static Bitmap graphBitmap(Context c, int w, int h, int textColor) {
        Bitmap bm = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        drawGraph(c, new Canvas(bm), w, h, recent(c, 3), textColor);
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

    /** The graph on the main screen. */
    static final class GraphView extends View {
        private final int textColor;

        GraphView(Context c, int textColor) {
            super(c);
            this.textColor = textColor;
            setFocusable(true);
            refresh();
        }

        void refresh() {
            setContentDescription(L.t(getContext(), "graph_title") + ". " + graphText(getContext(), recent(getContext(), 3)));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            drawGraph(getContext(), canvas, getWidth(), getHeight(), recent(getContext(), 3), textColor);
        }
    }
}
