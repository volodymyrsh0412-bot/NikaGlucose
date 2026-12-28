package ua.nika.glucose;

import android.content.Context;

import java.util.Calendar;
import java.util.List;

/** Версія 8: відповіді на запитання, рахуються в телефоні за правилами. */
final class Ask {
    private Ask() {}

    static String answer(Context c, int q) {
        long now = System.currentTimeMillis();
        switch (q) {
            case Cmd.Q_NOW: {
                Reading r = Core.last(c);
                return r == null ? L.t(c, "no_data_yet") : Core.phrase(c, r, true);
            }
            case Cmd.Q_NIGHT: {
                long[] n = night(c, now);
                Stats s = Stats.of(Journal.range(c, n[0], n[1]), n[0], n[1], Look.low(c));
                if (s.count == 0) return L.t(c, "ask_night_none");
                return L.t(c, "ask_night", Fmt.value(c, s.min), Fmt.time(s.minTime), Fmt.value(c, s.max), Fmt.time(s.maxTime), Fmt.value(c, s.mean));
            }
            case Cmd.Q_LOW: {
                Stats s = Stats.of(Journal.since(c, now - 14 * Stats.DAY), now - 14 * Stats.DAY, now, Look.low(c));
                if (s.count == 0) return L.t(c, "no_data_yet");
                return s.lows == 0 ? L.t(c, "ask_low_none") : L.t(c, "ask_low", when(c, s.lastLow), Fmt.value(c, s.lastLowValue));
            }
            case Cmd.Q_MEAN_DAY:
            case Cmd.Q_MEAN_WEEK:
            case Cmd.Q_RANGE_DAY:
            case Cmd.Q_RANGE_WEEK: {
                boolean week = q == Cmd.Q_MEAN_WEEK || q == Cmd.Q_RANGE_WEEK, mean = q == Cmd.Q_MEAN_DAY || q == Cmd.Q_MEAN_WEEK;
                long from = week ? now - 7 * Stats.DAY : midnight(now);
                Stats s = Stats.of(Journal.since(c, from), from, now, 3.9);
                if (s.count == 0) return L.t(c, "no_data_yet");
                String span = L.t(c, week ? "ask_week" : "ask_today");
                if (mean) return L.t(c, "ask_mean", span, Fmt.value(c, s.mean));
                if (s.covered == 0) return L.t(c, "ask_few");
                return L.t(c, "ask_range", span, s.percents()[2], Fmt.value(c, 3.9), Fmt.value(c, 10.0));
            }
            default: return L.t(c, "ask_help");
        }
    }

    static long midnight(long t) {
        Calendar k = Calendar.getInstance();
        k.setTimeInMillis(t);
        k.set(Calendar.HOUR_OF_DAY, 0);
        k.set(Calendar.MINUTE, 0);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        return k.getTimeInMillis();
    }

    /** Остання ніч (або та, що триває): [початок, кінець]. */
    static long[] night(Context c, long now) {
        int from = Quiet.parse(Prefs.s(c, "al_night_from", "23:00")), to = Quiet.parse(Prefs.s(c, "al_night_to", "07:00"));
        if (from < 0 || to < 0 || from == to) {
            from = 1380;
            to = 420;
        }
        Calendar k = Calendar.getInstance();
        k.setTimeInMillis(now);
        k.set(Calendar.HOUR_OF_DAY, from / 60);
        k.set(Calendar.MINUTE, from % 60);
        k.set(Calendar.SECOND, 0);
        k.set(Calendar.MILLISECOND, 0);
        if (k.getTimeInMillis() > now) k.add(Calendar.DAY_OF_YEAR, -1);
        long a = k.getTimeInMillis(), b = a + ((to - from + 1440) % 1440) * 60_000L;
        return new long[]{a, Math.min(b, now)};
    }

    static String when(Context c, long t) {
        long d = midnight(System.currentTimeMillis());
        return t >= d ? L.t(c, "ask_at_today", Fmt.time(t)) : t >= d - 20 * 3600_000L ? L.t(c, "ask_at_yest", Fmt.time(t)) : Fmt.dateTime(t);
    }

    /** Ранковий підсумок. Низьке шукаємо за меншим із двох чисел. */
    static String morning(Context c) {
        long[] n = night(c, System.currentTimeMillis());
        List<Reading> l = Journal.range(c, n[0], n[1]);
        if (l.isEmpty()) return L.t(c, "ask_night_none");
        Reading min = l.get(0), max = min;
        for (Reading r : l) {
            if (AlarmLogic.lowest(r) < AlarmLogic.lowest(min)) min = r;
            if (r.mmol > max.mmol) max = r;
        }
        String lo = Fmt.value(c, AlarmLogic.lowest(min)), lt = Fmt.time(min.time);
        String s;
        if (AlarmLogic.lowest(min) < Look.low(c)) s = L.t(c, "mr_low", lo, lt);
        else if (max.mmol > Look.high(c)) s = L.t(c, "mr_high", Fmt.value(c, max.mmol), Fmt.time(max.time), lo);
        else s = L.t(c, "mr_calm", lo, lt);
        Stats st = Stats.of(l, n[0], n[1], 3.9);
        if (st.coverage() < 80) s += ". " + L.t(c, "mr_gaps");
        return s;
    }
}
