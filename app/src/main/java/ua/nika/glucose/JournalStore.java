package ua.nika.glucose;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeMap;

/**
 * Версія 8: журнал значень, один файл на місяць (journal-2026-12.csv), остання доба тримається в пам'яті.
 * Рядок: час;ммоль;тренд;джерело;raw. У старих рядках raw немає: він дорівнює ммоль.
 * Без Android, щоб перенесення можна було перевірити тестами.
 */
final class JournalStore {
    static final long KEEP_MS = 130L * 86_400_000L, DAY = 86_400_000L, CACHE = 26 * 3600_000L;
    private static final TimeZone UTC = TimeZone.getTimeZone("UTC");

    private final File dir;
    private final List<Reading> day = new ArrayList<>();
    private boolean loaded;
    /** Що сталося під час перенесення, для щоденника. */
    String note = "";

    JournalStore(File dir) {
        this.dir = dir;
    }

    static String line(Reading r) {
        return r.time + ";" + num(r.mmol) + ";" + r.trend + ";" + r.source + ";" + num(r.raw) + "\n";
    }

    private static String num(double v) {
        return String.format(Locale.US, "%.2f", v);
    }

    /** null, якщо рядок не розібрати. */
    static Reading parse(String s) {
        String[] p = s.trim().split(";", -1);
        if (p.length < 4) return null;
        try {
            double m = Double.parseDouble(p[1]);
            double raw = p.length > 4 && !p[4].isEmpty() ? Double.parseDouble(p[4]) : m;
            return new Reading(m, Integer.parseInt(p[2]), Long.parseLong(p[0]), p[3], raw);
        } catch (Exception e) {
            return null;
        }
    }

    static String month(long t) {
        Calendar c = Calendar.getInstance(UTC, Locale.US);
        c.setTimeInMillis(t);
        return String.format(Locale.US, "%04d-%02d", c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1);
    }

    private File file(String month) {
        return new File(dir, "journal-" + month + ".csv");
    }

    /** Файли за місяцями, від старіших до новіших. */
    private List<File> files() {
        File[] f = dir.listFiles((d, n) -> n.matches("journal-\\d{4}-\\d{2}\\.csv"));
        List<File> l = new ArrayList<>(f == null ? Collections.emptyList() : Arrays.asList(f));
        Collections.sort(l);
        return l;
    }

    private File old() {
        return new File(dir, "journal.csv");
    }

    /** Готує журнал: переносить старий файл і читає останню добу. */
    synchronized void open(long now) {
        if (loaded) return;
        try {
            if (old().exists()) migrate();
        } catch (Exception e) {
            note = "Журнал: перенесення не вдалося, старий файл лишається на місці: " + e;
        }
        day.clear();
        day.addAll(read(now - CACHE, Long.MAX_VALUE));
        loaded = true;
    }

    /** Старий journal.csv: спершу нові файли, потім перевірка кількості рядків, і лише тоді старий стає journal-v7.csv. */
    private void migrate() throws IOException {
        File src = old();
        Map<String, List<String>> by = new TreeMap<>();
        int good = 0, bad = 0;
        try (BufferedReader in = Files.newBufferedReader(src.toPath(), StandardCharsets.UTF_8)) {
            for (String s; (s = in.readLine()) != null; ) {
                if (s.trim().isEmpty()) continue;
                int i = s.indexOf(';');
                if (parse(s) == null) {
                    bad++;
                    continue;
                }
                by.computeIfAbsent(month(Long.parseLong(s.substring(0, i).trim())), k -> new ArrayList<>()).add(s.trim());
                good++;
            }
        }
        // Якщо місячний файл уже є (перенесення перервалося), дописуємо лише те, чого в ньому немає.
        int inNew = 0;
        List<File[]> move = new ArrayList<>();
        for (Map.Entry<String, List<String>> m : by.entrySet()) {
            File to = file(m.getKey()), tmp = new File(dir, to.getName() + ".tmp");
            List<String> lines = new ArrayList<>(m.getValue());
            if (to.exists()) {
                Set<String> have = new HashSet<>(lines);
                for (String s : Files.readAllLines(to.toPath(), StandardCharsets.UTF_8)) if (!s.trim().isEmpty() && have.add(s.trim())) lines.add(s.trim());
                lines.sort((a, b) -> Long.compare(Long.parseLong(a.substring(0, a.indexOf(';'))), Long.parseLong(b.substring(0, b.indexOf(';')))));
            }
            FileOutputStream fo = new FileOutputStream(tmp);
            try (BufferedWriter o = new BufferedWriter(new OutputStreamWriter(fo, StandardCharsets.UTF_8))) {
                for (String s : lines) {
                    o.write(s);
                    o.write('\n');
                }
                o.flush();
                fo.getFD().sync();
            }
            int n = 0;
            try (BufferedReader in = Files.newBufferedReader(tmp.toPath(), StandardCharsets.UTF_8)) {
                for (String s; (s = in.readLine()) != null; ) if (parse(s) != null) n++;
            }
            if (n != lines.size()) throw new IOException("у новому файлі " + n + " рядків замість " + lines.size());
            inNew += m.getValue().size();
            move.add(new File[]{tmp, to});
        }
        if (inNew != good) throw new IOException("перенесено " + inNew + " рядків замість " + good);
        for (File[] f : move) Files.move(f[0].toPath(), f[1].toPath(), StandardCopyOption.REPLACE_EXISTING);
        File keep = new File(dir, "journal-v7.csv");
        if (keep.exists()) keep = new File(dir, "journal-v7-" + src.lastModified() + ".csv");
        Files.move(src.toPath(), keep.toPath());
        note = "Журнал: перенесено рядків " + good + (bad > 0 ? ", не розібрано " + bad : "") + ", файлів " + by.size() + ", старий файл збережено як " + keep.getName();
    }

    synchronized void add(Reading r, long now) throws IOException {
        open(now);
        day.add(r);
        int i = day.size() - 1;
        while (i > 0 && day.get(i - 1).time > r.time) Collections.swap(day, i, --i);
        while (!day.isEmpty() && day.get(0).time < now - CACHE) day.remove(0);
        File f = file(month(r.time));
        boolean first = !f.exists();
        try (FileOutputStream o = new FileOutputStream(f, true)) {
            o.write(line(r).getBytes(StandardCharsets.UTF_8));
        }
        if (first) prune(now);
    }

    /** Видаляє місяці, які закінчилися понад 130 днів тому. */
    private void prune(long now) {
        for (File f : files()) {
            Calendar c = Calendar.getInstance(UTC, Locale.US);
            c.clear();
            c.set(Integer.parseInt(f.getName().substring(8, 12)), Integer.parseInt(f.getName().substring(13, 15)), 1);
            // c — перший день наступного місяця (місяці в Calendar від нуля).
            if (c.getTimeInMillis() < now - KEEP_MS) //noinspection ResultOfMethodCallIgnored
                f.delete();
        }
    }

    /** Значення від from до to, від старіших до новіших. Остання доба береться з пам'яті. */
    synchronized List<Reading> range(long from, long to, long now) {
        open(now);
        if (from < now - CACHE + 3600_000L) return read(from, to);
        List<Reading> out = new ArrayList<>();
        for (Reading r : day) if (r.time >= from && r.time <= to) out.add(r);
        return out;
    }

    private List<Reading> read(long from, long to) {
        List<Reading> out = new ArrayList<>();
        String a = month(Math.max(0, from)), b = to > 4e12 ? "9999-99" : month(to);
        List<File> l = files();
        // Якщо перенесення не вдалося, старі рядки все одно видно.
        if (old().exists()) l.add(0, old());
        boolean sorted = true;
        for (File f : l) {
            if (f.getName().length() > 15) {
                String m = f.getName().substring(8, 15);
                if (m.compareTo(a) < 0 || m.compareTo(b) > 0) continue;
            }
            try (BufferedReader in = Files.newBufferedReader(f.toPath(), StandardCharsets.UTF_8)) {
                for (String s; (s = in.readLine()) != null; ) {
                    int i = s.indexOf(';');
                    if (i <= 0) continue;
                    try {
                        long t = Long.parseLong(s.substring(0, i));
                        if (t < from || t > to) continue;
                    } catch (Exception e) {
                        continue;
                    }
                    Reading r = parse(s);
                    if (r == null) continue;
                    if (!out.isEmpty() && out.get(out.size() - 1).time > r.time) sorted = false;
                    out.add(r);
                }
            } catch (Exception e) {
                note = "Журнал: помилка читання " + f.getName() + ": " + e;
            }
        }
        if (!sorted) out.sort((x, y) -> Long.compare(x.time, y.time));
        return out;
    }

    /** Останні n записів, найновіші першими. */
    synchronized List<Reading> last(int n, long now) {
        open(now);
        List<Reading> out = new ArrayList<>();
        if (n <= day.size()) {
            for (int i = day.size() - 1; i >= 0 && out.size() < n; i--) out.add(day.get(i));
            return out;
        }
        long from = now;
        List<Reading> all = Collections.emptyList();
        // Читаємо глибше, доки не набереться або файли не закінчаться.
        for (long back = 10 * DAY; ; back *= 3) {
            all = read(from - back, Long.MAX_VALUE);
            if (all.size() >= n || back > 400 * DAY) break;
        }
        for (int i = all.size() - 1; i >= 0 && out.size() < n; i--) out.add(all.get(i));
        return out;
    }

    synchronized int size() {
        return read(0, Long.MAX_VALUE).size();
    }

    synchronized void clear() {
        File[] f = dir.listFiles((d, n) -> n.startsWith("journal") && n.endsWith(".csv"));
        if (f != null) for (File x : f) //noinspection ResultOfMethodCallIgnored
            x.delete();
        day.clear();
    }
}
