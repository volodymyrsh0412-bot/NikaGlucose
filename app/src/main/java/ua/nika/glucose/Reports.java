package ua.nika.glucose;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.pdf.PdfDocument;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/** Версія 8: звіт за кілька днів словами, текстом і PDF. */
final class Reports {
    private Reports() {}

    static String period(Context c, int days) {
        return days == 1 ? L.t(c, "rp_day") : L.t(c, "rp_days", days);
    }

    static List<String> lines(Context c, int days) {
        long now = System.currentTimeMillis(), from = now - days * Stats.DAY;
        List<Reading> l = Journal.since(c, from);
        Stats s = Stats.of(l, from, now, 3.9);
        List<String> o = new ArrayList<>();
        String u = " " + Fmt.unitL(c);
        o.add(L.t(c, "rp_period", Fmt.dateTime(from), Fmt.dateTime(now)));
        if (s.count == 0) {
            o.add(L.t(c, "no_data_yet"));
            return o;
        }
        o.add(L.t(c, "rp_mean", Fmt.value(c, s.mean) + u));
        o.add(L.t(c, "rp_min", Fmt.value(c, s.min) + u, Fmt.dateTime(s.minTime)));
        o.add(L.t(c, "rp_max", Fmt.value(c, s.max) + u, Fmt.dateTime(s.maxTime)));
        if (s.covered > 0) {
            int[] p = s.percents();
            String a = Fmt.value(c, 3.0), b = Fmt.value(c, 3.9), h = Fmt.value(c, 10.0), v = Fmt.value(c, 13.9);
            o.add(L.t(c, "rp_share"));
            o.add(L.t(c, "rp_below", a) + ": " + p[0] + "%");
            o.add(a + "–" + b + ": " + p[1] + "%");
            o.add(L.t(c, "rp_in", b, h) + ": " + p[2] + "%");
            o.add(h + "–" + v + ": " + p[3] + "%");
            o.add(L.t(c, "rp_above", v) + ": " + p[4] + "%");
        }
        o.add(s.lows == 0 ? L.t(c, "rp_no_lows", Fmt.value(c, 3.9)) : L.t(c, "rp_lows", Fmt.value(c, 3.9), s.lows, L.minutes(c, Math.max(1, Math.round(s.longestLow / 60000.0)))));
        if (s.gmiAllowed(from)) {
            String g = String.format(java.util.Locale.US, "%.1f", Stats.gmi(s.mean * Parse.MG));
            o.add(L.t(c, "rp_gmi", "en".equals(L.code(c)) ? g : g.replace('.', ',')));
        } else if (days >= 14) o.add(L.t(c, "rp_gmi_no"));
        o.add(L.t(c, "rp_cover", Math.round(s.coverage())));
        boolean cal = false;
        for (Reading r : l) cal |= Math.abs(r.raw - r.mmol) > 0.005;
        o.add(L.t(c, cal ? "rp_cal" : "rp_nocal"));
        o.add(L.t(c, "not_medical"));
        return o;
    }

    static String text(Context c, int days) {
        return L.t(c, "rp_title") + ". " + period(c, days) + "\n\n" + String.join("\n", lines(c, days)) + "\n";
    }

    static File txt(Context c, int days) throws Exception {
        File f = new File(Journal.shareDir(c), "nika-glucose-" + days + ".txt");
        Files.write(f.toPath(), text(c, days).getBytes(StandardCharsets.UTF_8));
        return f;
    }

    /** A4, чорним по білому, шрифт 13; довгі рядки переносяться по словах, рядок ніколи не ріжеться між сторінками. */
    static File pdf(Context c, int days) throws Exception {
        PdfDocument d = new PdfDocument();
        try {
            final int W = 595, H = 842, M = 48;
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(0xFF000000);
            PdfDocument.Page page = null;
            Canvas cv = null;
            float y = 0;
            int n = 0;
            List<String> all = new ArrayList<>();
            all.add(L.t(c, "rp_title") + ". " + period(c, days));
            all.addAll(lines(c, days));
            for (int i = 0; i < all.size(); i++) {
                p.setTextSize(i == 0 ? 20 : 13);
                p.setFakeBoldText(i == 0);
                float step = i == 0 ? 28 : 19;
                for (String s : wrap(p, all.get(i), W - 2 * M)) {
                    if (page == null || y + step > H - M) {
                        if (page != null) d.finishPage(page);
                        page = d.startPage(new PdfDocument.PageInfo.Builder(W, H, ++n).create());
                        cv = page.getCanvas();
                        cv.drawColor(0xFFFFFFFF);
                        y = M;
                    }
                    y += step;
                    cv.drawText(s, M, y, p);
                }
                y += i == 0 ? 10 : 5;
            }
            if (page != null) d.finishPage(page);
            File f = new File(Journal.shareDir(c), "nika-glucose-" + days + ".pdf");
            try (FileOutputStream o = new FileOutputStream(f)) {
                d.writeTo(o);
            }
            return f;
        } finally {
            d.close();
        }
    }

    static List<String> wrap(Paint p, String s, float w) {
        List<String> o = new ArrayList<>();
        StringBuilder b = new StringBuilder();
        for (String x : s.split(" ")) {
            String t = b.length() == 0 ? x : b + " " + x;
            if (b.length() > 0 && p.measureText(t) > w) {
                o.add(b.toString());
                b.setLength(0);
                b.append(x);
            } else {
                b.setLength(0);
                b.append(t);
            }
        }
        o.add(b.toString());
        return o;
    }
}
