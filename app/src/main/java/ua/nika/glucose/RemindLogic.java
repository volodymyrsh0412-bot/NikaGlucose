package ua.nika.glucose;

import java.util.Calendar;

/** Коли наступного разу нагадати. days: біт 0 — понеділок … біт 6 — неділя; every — раз на стільки днів. */
final class RemindLogic {
    static final String ONCE = "once", DAYS = "days", EVERY = "every";

    private RemindLogic() {}

    /** Наступний час після after; 0 — більше не нагадувати. start — від якого дня рахувати «раз на N днів». */
    static long next(String mode, int hour, int min, int days, int every, long start, long after) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(after);
        c.set(Calendar.HOUR_OF_DAY, hour);
        c.set(Calendar.MINUTE, min);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        if (ONCE.equals(mode)) {
            if (c.getTimeInMillis() <= after) c.add(Calendar.DAY_OF_YEAR, 1);
            return c.getTimeInMillis();
        }
        if (EVERY.equals(mode)) {
            Calendar s = Calendar.getInstance();
            s.setTimeInMillis(start);
            s.set(Calendar.HOUR_OF_DAY, hour);
            s.set(Calendar.MINUTE, min);
            s.set(Calendar.SECOND, 0);
            s.set(Calendar.MILLISECOND, 0);
            do s.add(Calendar.DAY_OF_YEAR, Math.max(1, every)); while (s.getTimeInMillis() <= after);
            return s.getTimeInMillis();
        }
        if ((days & 127) == 0) return 0;
        for (int i = 0; i < 9; i++) {
            int d = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
            if ((days >> d & 1) == 1 && c.getTimeInMillis() > after) return c.getTimeInMillis();
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        return 0;
    }
}
