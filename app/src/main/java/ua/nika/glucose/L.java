package ua.nika.glucose;

import android.content.Context;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Version 5: the languages of the app. Ukrainian, English, Russian, Belarusian, Polish and German.
 * The language follows the phone, or the one chosen in the settings. Texts are in LTexts, one line per
 * key: key|uk|en|ru|be|pl|de. Placeholders {0}, {1} are filled by t(c, key, args).
 * The diary and the diagnostics report stay in Ukrainian: they are for the developer.
 */
final class L {
    static final String[] CODES = {"uk", "en", "ru", "be", "pl", "de"};
    static final String[] NAMES = {"Українська", "English", "Русский", "Беларуская", "Polski", "Deutsch"};
    private static Map<String, String[]> table;

    private L() {}

    private static synchronized Map<String, String[]> table() {
        if (table == null) {
            table = new HashMap<>();
            for (String line : LTexts.ALL.split("\n")) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split("\\|", -1);
                if (p.length < 7) continue;
                String[] v = new String[6];
                System.arraycopy(p, 1, v, 0, 6);
                table.put(p[0].trim(), v);
            }
        }
        return table;
    }

    /** 0 uk, 1 en, 2 ru, 3 be, 4 pl, 5 de. */
    static int index(Context c) {
        String want = Prefs.s(c, "lang", "auto");
        if (want.equals("auto")) want = Locale.getDefault().getLanguage();
        for (int i = 0; i < CODES.length; i++) if (CODES[i].equals(want)) return i;
        return 1;
    }

    static String code(Context c) {
        return CODES[index(c)];
    }

    static Locale locale(Context c) {
        String code = code(c);
        switch (code) {
            case "uk": return new Locale("uk", "UA");
            case "ru": return new Locale("ru", "RU");
            case "be": return new Locale("be", "BY");
            case "pl": return new Locale("pl", "PL");
            case "de": return Locale.GERMANY;
            default: return Locale.US;
        }
    }

    static String t(Context c, String key, Object... args) {
        String[] v = table().get(key);
        String s;
        if (v == null) s = key;
        else {
            s = v[index(c)];
            if (s == null || s.isEmpty()) s = v[1].isEmpty() ? v[0] : v[1];
        }
        for (int i = 0; i < args.length; i++) s = s.replace("{" + i + "}", String.valueOf(args[i]));
        return s.replace("\\n", "\n");
    }

    /** «5 хвилин», «1 minute» … with the right plural form. */
    static String minutes(Context c, long n) {
        String[] f = t(c, "pl_min").split(",");
        return n + " " + plural(c, n, f);
    }

    static String hours(Context c, long n) {
        String[] f = t(c, "pl_hour").split(",");
        return n + " " + plural(c, n, f);
    }

    /** Лише слово у правильній формі: «одиниць», «грами»; для дробового числа — «одиниці». */
    static String form(Context c, double n, String key) {
        String[] f = t(c, key).split(",");
        if (n != Math.rint(n)) return f.length < 3 ? f[f.length - 1] : f[1];
        return plural(c, (long) n, f);
    }

    /** Forms: one,few,many for the Slavic languages; one,other for English and German. */
    private static String plural(Context c, long n, String[] f) {
        String code = code(c);
        long a = Math.abs(n) % 100, b = a % 10;
        if (code.equals("en") || code.equals("de")) return (n == 1 || f.length < 2) ? f[0] : f[1];
        if (f.length < 3) return f[0];
        if (code.equals("pl")) {
            if (n == 1) return f[0];
            if (b >= 2 && b <= 4 && !(a >= 12 && a <= 14)) return f[1];
            return f[2];
        }
        if (a >= 11 && a <= 14) return f[2];
        if (b == 1) return f[0];
        if (b >= 2 && b <= 4) return f[1];
        return f[2];
    }

    static String ago(Context c, long n) {
        return t(c, "ago", minutes(c, n));
    }
}
