package ua.nika.glucose;

import android.content.Context;
import android.media.AudioAttributes;
import android.os.VibrationEffect;
import android.os.Vibrator;

/** Версія 8: вібрація замість голосу. */
final class Buzz {
    private Buzz() {}

    /** vib_value: off, demand (на вимогу), each (кожне нове), both. */
    static boolean instead(Context c, boolean demand) {
        String m = Prefs.s(c, "vib_value", "off");
        return m.equals("both") || m.equals(demand ? "demand" : "each");
    }

    /** state: -1 низький, 0 норма, 1 високий; dir: -1 падає, 1 росте. */
    static long[] pattern(int state, int dir) {
        int n = state < 0 ? 3 : state > 0 ? 2 : 1, len = state == 0 ? 150 : 700, more = dir < 0 ? 1 : dir > 0 ? 2 : 0;
        long[] p = new long[(n + more) * 2];
        for (int i = 0; i < n + more; i++) {
            p[i * 2] = i == 0 ? 0 : i == n ? 600 : 250;
            p[i * 2 + 1] = i < n ? len : 80;
        }
        return p;
    }

    static void value(Context c, Reading r) {
        int d = r.trend == Trend.NONE || r.trend == Trend.FLAT ? 0 : r.trend < Trend.FLAT ? -1 : 1;
        play(c, pattern(Look.state(c, r), d));
    }

    static void play(Context c, long[] p) {
        try {
            Vibrator v = c.getSystemService(Vibrator.class);
            if (v != null && Alarms.sounding == null) v.vibrate(VibrationEffect.createWaveform(p, -1),
                    new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY).build());
        } catch (Exception e) {
            Diary.log(c, "Вібрація: " + e);
        }
    }
}
