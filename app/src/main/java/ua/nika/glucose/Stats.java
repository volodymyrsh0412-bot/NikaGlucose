package ua.nika.glucose;

import java.util.List;

/** Версія 8. Підрахунки для звітів: за часом, а не за кількістю значень. Проміжок понад 15 хвилин — пропуск. */
final class Stats {
    static final long HOLE = 15 * 60_000L, DAY = 86_400_000L;
    /** Загальноприйняті міжнародні межі, не особисті межі людини. */
    static final double[] EDGES = {3.0, 3.9, 10.0, 13.9};

    int count;
    double mean = Double.NaN, min = Double.NaN, max = Double.NaN;
    long minTime, maxTime, covered, period;
    /** Частки часу: до 3,0; 3,0–3,9; 3,9–10,0; 10,0–13,9; вище 13,9. */
    final double[] part = new double[5];
    int lows;
    long longestLow, longestLowStart, lastLow;
    double lastLowValue = Double.NaN;
    long first;

    private Stats() {}

    static int band(double v) {
        if (v < EDGES[0]) return 0;
        if (v < EDGES[1]) return 1;
        if (v <= EDGES[2]) return 2;
        if (v <= EDGES[3]) return 3;
        return 4;
    }

    /** pts від старіших до новіших. low — межа для підрахунку низьких. */
    static Stats of(List<Reading> pts, long from, long to, double low) {
        Stats s = new Stats();
        s.period = Math.max(1, to - from);
        double area = 0;
        long[] time = new long[5];
        Reading prev = null;
        long lowStart = 0, lowEnd = 0, okFrom = 0;
        double lowMin = 99;
        for (Reading r : pts) {
            if (r.time < from || r.time > to) continue;
            if (s.count++ == 0) s.first = r.time;
            if (!(r.mmol >= s.min)) { s.min = r.mmol; s.minTime = r.time; }
            if (!(r.mmol <= s.max)) { s.max = r.mmol; s.maxTime = r.time; }
            boolean joined = prev != null && r.time - prev.time <= HOLE;
            if (joined) {
                long d = r.time - prev.time;
                area += d * (prev.mmol + r.mmol) / 2;
                time[band(prev.mmol)] += d - d / 2;
                time[band(r.mmol)] += d / 2;
                s.covered += d;
            }
            // Низький закінчився, коли 15 хвилин поспіль не низько або даних не було.
            if (lowStart > 0 && (!joined || okFrom > 0 && r.time - okFrom >= HOLE)) {
                s.closeLow(lowStart, lowEnd);
                lowStart = 0;
            }
            if (r.mmol < low) {
                if (lowStart == 0) {
                    lowStart = r.time;
                    s.lows++;
                    lowMin = 99;
                }
                lowEnd = r.time;
                okFrom = 0;
                lowMin = Math.min(lowMin, r.mmol);
                s.lastLow = r.time;
                s.lastLowValue = lowMin;
            } else if (lowStart > 0) {
                if (okFrom == 0) {
                    okFrom = r.time;
                    lowEnd = r.time;
                }
            }
            prev = r;
        }
        if (lowStart > 0) s.closeLow(lowStart, lowEnd);
        if (s.covered > 0) {
            s.mean = area / s.covered;
            for (int i = 0; i < 5; i++) s.part[i] = 100.0 * time[i] / s.covered;
        } else if (s.count > 0) {
            double sum = 0;
            for (Reading r : pts) if (r.time >= from && r.time <= to) sum += r.mmol;
            s.mean = sum / s.count;
        }
        return s;
    }

    private void closeLow(long a, long b) {
        if (longestLowStart == 0 || b - a > longestLow) {
            longestLow = b - a;
            longestLowStart = a;
        }
    }

    /** Скільки відсотків часу були дані. */
    double coverage() {
        return Math.min(100, 100.0 * covered / period);
    }

    static double gmi(double meanMg) {
        return 3.31 + 0.02392 * meanMg;
    }

    /** Чи досить даних для GMI: період від 14 днів і щонайменше 70 % часу з даними. */
    boolean gmiAllowed(long from) {
        return count > 0 && period >= 14 * DAY - 60_000L && first - from < DAY && coverage() >= 70;
    }

    /** Відсотки цілими числами, які разом дають 100. */
    int[] percents() {
        int[] p = new int[5];
        if (covered <= 0) return p;
        int sum = 0;
        for (int i = 0; i < 5; i++) sum += p[i] = (int) Math.floor(part[i]);
        while (sum < 100) {
            int best = 0;
            for (int i = 1; i < 5; i++) if (part[i] - p[i] > part[best] - p[best]) best = i;
            if (part[best] - p[best] <= 0) break;
            p[best]++;
            sum++;
        }
        return p;
    }

    /** Наскільки піднявся цукор за 2 години після їжі; NaN, якщо даних мало або є пропуск понад 30 хвилин. */
    static double rise(List<Reading> pts, long meal) {
        long end = meal + 2 * 3600_000L, prev = 0;
        double base = Double.NaN, top = -1;
        for (Reading r : pts) {
            if (r.time < meal - 30 * 60_000L || r.time > end) continue;
            if (prev > 0 && r.time - prev > 30 * 60_000L) return Double.NaN;
            prev = r.time;
            if (r.time <= meal) base = r.mmol;
            else {
                if (Double.isNaN(base)) {
                    if (r.time - meal > 15 * 60_000L) return Double.NaN;
                    base = r.mmol;
                }
                top = Math.max(top, r.mmol);
            }
        }
        if (prev < end - 30 * 60_000L || top < 0) return Double.NaN;
        return top - base;
    }
}
