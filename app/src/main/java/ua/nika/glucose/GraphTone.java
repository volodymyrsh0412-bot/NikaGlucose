package ua.nika.glucose;

import java.util.List;

/** Графік звуком: вищий цукор — вищий тон, межі — клацання, пропуск даних — тиша. */
final class GraphTone {
    static final int RATE = 22050;

    private GraphTone() {}

    /** 2 ммоль/л — 220 Гц, 22 ммоль/л — 1100 Гц, рівно за слухом (логарифм). */
    static double hz(double mmol) {
        double k = (Math.max(2, Math.min(22, mmol)) - 2) / 20;
        return 220 * Math.pow(5, k);
    }

    static short[] pcm(List<Reading> pts, long from, long to, int seconds, double low, double high) {
        int n = seconds * RATE;
        short[] out = new short[n];
        double phase = 0, amp = 0;
        int j = 0, click = 0, zone = 9;
        for (int i = 0; i < n; i++) {
            long t = from + (long) ((to - from) * (double) i / n);
            while (j < pts.size() && pts.get(j).time <= t) j++;
            // Між сусідніми значеннями висота змінюється плавно.
            double v = Double.NaN;
            if (j > 0 && j < pts.size()) {
                Reading a = pts.get(j - 1), b = pts.get(j);
                if (b.time - a.time <= Stats.HOLE) v = a.mmol + (b.mmol - a.mmol) * (t - a.time) / Math.max(1, b.time - a.time);
            }
            double want = Double.isNaN(v) ? 0 : 0.5;
            amp += (want - amp) * 0.005;
            if (!Double.isNaN(v)) {
                phase += 2 * Math.PI * hz(v) / RATE;
                int z = v < low ? -1 : v > high ? 1 : 0;
                if (zone != 9 && z != zone) click = RATE / 100;
                zone = z;
            } else zone = 9;
            double s = Math.sin(phase) * amp;
            if (click > 0) {
                s = (click-- / 12 % 2 == 0 ? 0.9 : -0.9);
            }
            out[i] = (short) (s * 30000);
        }
        return out;
    }
}
