package ua.nika.glucose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Версія 8. Уся арифметика калібрування і тривог без Android, щоб її можна було перевірити тестами.
 * Усі числа тут у ммоль/л, час у мілісекундах.
 */
final class CalRules {
    private CalRules() {}

    // Ці числа інженерні, а не медичні: вони лише відсікають випадки, коли замір і датчик не можна порівнювати.
    /** Останнє значення датчика має бути не старше (хвилин). */
    static final int FRESH_MIN = 6;
    /** За скільки хвилин дивимось, чи цукор стабільний, скільки потрібно значень і яка найбільша різниця між ними. */
    static final int STEADY_MIN = 15, STEADY_POINTS = 3;
    static final double STEADY_SPREAD = 0.8;
    /** За скільки хвилин береться медіана датчика. */
    static final int MEDIAN_MIN = 10;
    /** Межі глюкометра, в яких калібрування має сенс. */
    static final double METER_MIN = 4.0, METER_MAX = 12.0;
    /** Перша доба датчика неточна. */
    static final int SENSOR_HOURS = 24;
    /** Звичайна різниця: до 1,1 ммоль/л або до 20 % (що більше). */
    static final double SMALL_ABS = 1.1, SMALL_PART = 0.20;
    /** Найбільша різниця, яку ще можна виправляти: до 3,0 ммоль/л і до 40 %. */
    static final double BIG_ABS = 3.0, BIG_PART = 0.40;
    /** Наскільки можуть різнитися два заміри глюкометра. */
    static final double SECOND_DIFF = 0.8;
    /** Після такої перерви в даних питаємо, чи це той самий датчик (хвилин). */
    static final int GAP_MIN = 45;
    /** Скільки днів діє калібрування. */
    static final int LIFE_DAYS = 14;
    /** Межі виправленого числа. */
    static final double OUT_MIN = 1.1, OUT_MAX = 33.3;
    static final double EPS = 1e-6;
}

final class CalLogic {
    static final int OK = 0, NO_DATA = 1, CHANGING = 2, NEW_SENSOR = 3;
    static final int METER_OK = 0, METER_LOW = 1, METER_HIGH = 2;
    static final int SMALL = 0, MIDDLE = 1, TOO_BIG = 2;

    private CalLogic() {}

    /** Чи можна зараз калібрувати. pts від старіших до новіших; sensorStart 0, якщо час невідомий. */
    static int check(List<Reading> pts, long now, long sensorStart) {
        if (pts.isEmpty()) return NO_DATA;
        Reading last = pts.get(pts.size() - 1);
        if (now - last.time > CalRules.FRESH_MIN * 60_000L) return NO_DATA;
        double min = 99, max = 0;
        int n = 0;
        for (Reading r : pts) {
            if (now - r.time > CalRules.STEADY_MIN * 60_000L || r.time > now + 60_000L) continue;
            n++;
            min = Math.min(min, r.raw);
            max = Math.max(max, r.raw);
        }
        if (n < CalRules.STEADY_POINTS || max - min > CalRules.STEADY_SPREAD + CalRules.EPS || last.trend != Trend.FLAT) return CHANGING;
        if (sensorStart > 0 && now - sensorStart < CalRules.SENSOR_HOURS * 3600_000L) return NEW_SENSOR;
        return OK;
    }

    static int meter(double m) {
        if (m < CalRules.METER_MIN - CalRules.EPS) return METER_LOW;
        if (m > CalRules.METER_MAX + CalRules.EPS) return METER_HIGH;
        return METER_OK;
    }

    /** Медіана датчика за останні 10 хвилин; NaN, якщо значень немає. */
    static double median(List<Reading> pts, long now) {
        List<Double> v = new ArrayList<>();
        for (Reading r : pts) if (now - r.time <= CalRules.MEDIAN_MIN * 60_000L && r.time <= now + 60_000L) v.add(r.raw);
        if (v.isEmpty()) return Double.NaN;
        double[] a = new double[v.size()];
        for (int i = 0; i < a.length; i++) a[i] = v.get(i);
        Arrays.sort(a);
        int m = a.length / 2;
        return a.length % 2 == 1 ? a[m] : (a[m - 1] + a[m]) / 2;
    }

    /** Наскільки велика різниця між глюкометром і датчиком. */
    static int judge(double meter, double sensor) {
        double d = Math.abs(meter - sensor);
        if (d <= Math.max(CalRules.SMALL_ABS, meter * CalRules.SMALL_PART) + CalRules.EPS) return SMALL;
        if (d <= CalRules.BIG_ABS + CalRules.EPS && d <= meter * CalRules.BIG_PART + CalRules.EPS) return MIDDLE;
        return TOO_BIG;
    }

    static boolean agree(double m1, double m2) {
        return Math.abs(m1 - m2) <= CalRules.SECOND_DIFF + CalRules.EPS;
    }

    static double apply(double raw, double b) {
        if (b == 0) return raw;
        return Math.max(CalRules.OUT_MIN, Math.min(CalRules.OUT_MAX, raw + b));
    }

    static boolean expired(long calTime, long now) {
        return now - calTime > CalRules.LIFE_DAYS * 86_400_000L;
    }

    static boolean gap(long lastTime, long now) {
        return lastTime > 0 && now - lastTime > CalRules.GAP_MIN * 60_000L;
    }
}

/** Умови тривог, прогноз, нічні межі, відкладання. */
final class AlarmLogic {
    static final String[] TYPES = {"ulow", "low", "soon", "high", "longhigh", "fall", "rise", "nodata"};
    /** Довша перерва в даних означає, що «безперервно» вже не можна стверджувати. */
    static final long HOLE = 15 * 60_000L;

    private AlarmLogic() {}

    static final class Cfg {
        boolean ulowOn, lowOn, soonOn, highOn, longOn, fallOn, riseOn, fallAll, riseAll;
        double ulow = 3.1, low = 3.9, high = 10.0, longHours = 2, offset;
        int soonMin = 20, highDelay;
    }

    /** Для низького завжди береться менше з двох чисел: датчика і виправленого. */
    static double lowest(Reading r) {
        return Math.min(r.raw, r.mmol);
    }

    /** Усі тривоги, яких вимагає значення, від найважливішої. recent від старіших до новіших. */
    static List<String> candidates(Cfg c, Reading r, List<Reading> recent) {
        List<String> out = new ArrayList<>();
        double lo = lowest(r);
        if (c.ulowOn && lo < c.ulow) out.add("ulow");
        if (c.lowOn && lo < c.low) out.add("low");
        if (c.soonOn && lo >= c.low && lo >= c.ulow) {
            double f = forecast(recent, r, c.soonMin, c.offset);
            if (!Double.isNaN(f) && f < c.low) out.add("soon");
        }
        if (r.mmol > c.high) {
            long held = r.time - aboveSince(recent, r, c.high);
            if (c.highOn && held >= c.highDelay * 60_000L) out.add("high");
            if (c.longOn && held >= Math.round(c.longHours * 3600_000L)) out.add("longhigh");
        }
        if (c.fallOn && (r.trend == Trend.DOWN2 || c.fallAll && r.trend == Trend.DOWN)) out.add("fall");
        if (c.riseOn && (r.trend == Trend.UP2 || c.riseAll && r.trend == Trend.UP)) out.add("rise");
        return out;
    }

    /** Відколи значення безперервно вище за межу. */
    static long aboveSince(List<Reading> recent, Reading r, double limit) {
        long since = r.time;
        for (int i = recent.size() - 1; i >= 0; i--) {
            Reading x = recent.get(i);
            if (x.time >= r.time) continue;
            if (x.mmol <= limit || since - x.time > HOLE) break;
            since = x.time;
        }
        return since;
    }

    /**
     * Прогноз на minutes уперед: пряма лінія за останні 20 хвилин. NaN, якщо даних мало, є пропуск або лінія не падає.
     * Повертає менше з двох: за датчиком і з поправкою.
     */
    static double forecast(List<Reading> recent, Reading last, int minutes, double offset) {
        List<Reading> p = new ArrayList<>();
        for (Reading r : recent) if (r.time <= last.time && last.time - r.time <= 20 * 60_000L + 30_000L) p.add(r);
        if (p.isEmpty() || p.get(p.size() - 1).time != last.time) p.add(last);
        if (p.size() < 4 || last.time - p.get(0).time < 10 * 60_000L - 30_000L) return Double.NaN;
        double sx = 0, sy = 0, sxx = 0, sxy = 0;
        int n = p.size();
        for (int i = 0; i < n; i++) {
            if (i > 0 && p.get(i).time - p.get(i - 1).time > 6 * 60_000L + 30_000L) return Double.NaN;
            double x = (p.get(i).time - last.time) / 60_000.0, y = p.get(i).raw;
            sx += x;
            sy += y;
            sxx += x * x;
            sxy += x * y;
        }
        double d = n * sxx - sx * sx;
        if (d <= 0) return Double.NaN;
        double k = (n * sxy - sx * sy) / d, b = (sy - k * sx) / n;
        if (k >= 0) return Double.NaN;
        double f = b + k * minutes;
        return Math.min(f, f + offset);
    }

    /** Чи хвилина доби m потрапляє в ніч from..to (кінець не входить). */
    static boolean night(int m, int from, int to) {
        if (from < 0 || to < 0 || from == to) return false;
        return from < to ? m >= from && m < to : m >= from || m < to;
    }

    static int[] snooze(String t) {
        switch (t) {
            case "ulow": return new int[]{5, 10, 15};
            case "low":
            case "soon": return new int[]{5, 10, 15, 20, 30};
            case "high":
            case "longhigh": return new int[]{5, 10, 15, 30, 60, 120, 180, 300};
            default: return new int[]{5, 10, 15, 30, 60, 120};
        }
    }

    static int maxSnooze(String t) {
        int[] a = snooze(t);
        return a[a.length - 1];
    }

    /** До чотирьох кнопок у вікні; решта за «Інший час». */
    static int[] quick(String t, int def) {
        int[] q;
        switch (t) {
            case "ulow": q = new int[]{5, 10, 15}; break;
            case "low":
            case "soon": q = new int[]{5, 10, 15, 30}; break;
            case "high":
            case "longhigh": q = new int[]{15, 30, 60, 180}; break;
            default: q = new int[]{5, 15, 30, 60};
        }
        for (int m : q) if (m == def) return q;
        q[0] = def;
        Arrays.sort(q);
        return q;
    }

    /**
     * Стан «високий уже в нормі»: повертає, відколи поспіль у нормі (0, якщо зараз високий).
     * Перерва в даних починає рахунок заново.
     */
    static long calmSince(long since, boolean high, long t, long prevT) {
        if (high) return 0;
        if (since <= 0 || since > t || t - prevT > HOLE) return t;
        return since;
    }

    static boolean calm(long since, long t) {
        return since > 0 && t - since >= 15 * 60_000L;
    }

    /** Яку тривогу запускати. until(t) — найпізніший час з «відкладено» і «повтор не раніше». */
    static String pick(List<String> cand, Map<String, Long> snoozed, Map<String, Long> next, long now, String sounding) {
        if (cand.isEmpty()) return null;
        String c = cand.get(0);
        if (c.equals("high") && cand.contains("longhigh")) {
            if ("longhigh".equals(sounding)) return null;
            if (!wait(snoozed, c, now) && wait(next, c, now) && !wait(snoozed, "longhigh", now) && !wait(next, "longhigh", now)) return "longhigh";
        }
        if (c.equals(sounding) || wait(snoozed, c, now) || wait(next, c, now)) return null;
        return c;
    }

    private static boolean wait(Map<String, Long> m, String t, long now) {
        Long v = m.get(t);
        return v != null && now < v;
    }

    /** Наростаючий звук: частка від вибраної гучності vol після elapsed мс. */
    static float ramp(float vol, long elapsed, long rampMs) {
        if (rampMs <= 0 || elapsed >= rampMs) return vol;
        float from = Math.min(0.1f, vol);
        return from + (vol - from) * Math.max(0, elapsed) / rampMs;
    }

    /** Ніка грає мелодію цієї тривоги? */
    static boolean sounds(String owner, String type) {
        return !"jug".equals(owner) || type.equals("nodata");
    }
}

/** Голосова відповідь на тривогу: черга дій без Android. */
final class VoiceFlow {
    /** Запобіжник: мелодія повертається через час слухання плюс стільки. */
    static final long GUARD = 7000, FIRST = 5000, MORE = 5000;

    interface Ear {
        void speaking(boolean on);
        void text(List<String> variants);
        void end(boolean fatal);
    }

    interface Env {
        void post(Runnable r, long ms);
        boolean ready();
        void openWindow();
        void pause();
        void resume();
        void say(String key, Runnable done);
        void beep();
        void listen(Ear e);
        void stopListening();
        /** true — команду виконано, і розмову закінчено. */
        boolean run(Cmd.Res r);
        Cmd.Res parse(List<String> variants);
        /** Сказати цукор. */
        void value(Runnable done);
        void log(String s);
    }

    private final Env e;
    private final long listenMs, gapMs;
    private final int tries;
    private int attempt, gen, values;
    private int session;
    private boolean active, paused, speaking, late, listening;

    VoiceFlow(Env e, int listenSec, int tries, int gapSec) {
        this.e = e;
        this.listenMs = listenSec * 1000L;
        this.tries = tries;
        this.gapMs = gapSec * 1000L;
    }

    void begin() {
        active = true;
        at(++gen, this::ask, FIRST);
    }

    boolean active() {
        return active;
    }

    /** Тривогу вже зупинено: мелодію не повертаємо. */
    void cancel() {
        active = false;
        gen++;
        paused = false;
        stopEar();
    }

    private void at(int g, Runnable r, long ms) {
        e.post(() -> { if (active && g == gen) r.run(); }, ms);
    }

    private void ask() {
        attempt++;
        int g = ++gen;
        if (e.ready()) {
            listen();
            return;
        }
        e.openWindow();
        waitWindow(g, 6);
    }

    private void waitWindow(int g, int left) {
        at(g, () -> {
            if (e.ready()) listen();
            else if (left > 0) waitWindow(g, left - 1);
            else {
                e.log("Голос: вікно тривоги не відкрилося, лишаються кнопки");
                again();
            }
        }, 500);
    }

    private void listen() {
        final int g = ++gen;
        final int s = ++session;
        paused = true;
        listening = true;
        speaking = false;
        late = false;
        try { e.pause(); } catch (RuntimeException x) { e.log("Голос: пауза " + x); }
        // Запобіжник ставиться першим і не залежить від розпізнавання.
        e.post(() -> {
            if (s != session || !paused) return;
            e.log("Голос: запобіжник, мелодія повертається");
            back();
            if (listening) {
                listening = false;
                gen++;
                stopEar();
                again();
            }
        }, listenMs + GUARD);
        final boolean[] started = {false};
        Runnable go = () -> {
            if (started[0] || !active || g != gen) return;
            started[0] = true;
            safe(e::beep);
            at(g, () -> {
                at(g, () -> timeUp(g), listenMs);
                hear(g);
            }, 300);
        };
        try { e.say("vc_ask", go); } catch (RuntimeException x) { go.run(); }
        at(g, go, 3000);
    }

    private void hear(int g) {
        try {
            e.listen(new Ear() {
                @Override public void speaking(boolean on) {
                    if (g != gen) return;
                    speaking = on;
                }
                @Override public void text(List<String> v) {
                    if (g != gen) return;
                    speaking = false;
                    got(g, v);
                }
                @Override public void end(boolean fatal) {
                    if (g != gen) return;
                    speaking = false;
                    if (fatal) {
                        e.log("Голос: розпізнавання недоступне, лишаються кнопки");
                        gen++;
                        listening = false;
                        back();
                        active = false;
                    } else if (late) miss(g);
                    else at(g, () -> hear(g), 300);
                }
            });
        } catch (RuntimeException x) {
            e.log("Голос: " + x);
            miss(g);
        }
    }

    private void timeUp(int g) {
        late = true;
        if (speaking) at(g, () -> miss(g), MORE);
        else miss(g);
    }

    private void got(int g, List<String> v) {
        Cmd.Res r = e.parse(v);
        if (r == null || r.what == Cmd.NONE) {
            if (late) miss(g);
            else at(g, () -> hear(g), 200);
            return;
        }
        final int g2 = ++gen;
        listening = false;
        stopEar();
        if (r.what == Cmd.VALUE) {
            if (++values > 3) {
                back();
                again();
                return;
            }
            final boolean[] once = {false};
            Runnable next = () -> {
                if (once[0] || !active || g2 != gen) return;
                once[0] = true;
                listen();
            };
            at(g2, next, 8000);
            try { e.value(next); } catch (RuntimeException x) { next.run(); }
            return;
        }
        boolean done = false;
        try { done = e.run(r); } catch (RuntimeException x) { e.log("Голос: команда " + x); }
        if (done) {
            active = false;
            paused = false;
        } else if (active) {
            back();
            again();
        }
    }

    private void miss(int g) {
        if (g != gen) return;
        final int g2 = ++gen;
        listening = false;
        stopEar();
        // Мелодія повертається, навіть якщо фразу «Не розчула» не вдалося сказати.
        at(g2, this::back, 2500);
        try { e.say("vc_miss", () -> { if (active && g2 == gen) back(); }); } catch (RuntimeException x) { back(); }
        again();
    }

    private void again() {
        if (!active) return;
        if (tries > 0 && attempt >= tries) {
            e.log("Голос: спроби закінчилися, лишаються кнопки");
            final int g = gen;
            at(g, () -> { back(); active = false; }, 2600);
            return;
        }
        at(gen, this::ask, gapMs + 2500);
    }

    private void back() {
        if (!paused) return;
        paused = false;
        safe(e::resume);
    }

    private void stopEar() {
        safe(e::stopListening);
    }

    private void safe(Runnable r) {
        try { r.run(); } catch (RuntimeException x) { e.log("Голос: " + x); }
    }
}
