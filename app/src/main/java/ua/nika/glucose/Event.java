package ua.nika.glucose;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Подія щоденника: інсулін, вуглеводи, їжа, рух, ліки, замір, датчик, нотатка. */
final class Event {
    static final String SHORT = "short", LONG = "long", CARBS = "carbs", FOOD = "food", MOVE = "move", MEDS = "meds", FINGER = "finger", SENSOR = "sensor", NOTE = "note";
    static final String[] KINDS = {SHORT, LONG, CARBS, FOOD, MOVE, MEDS, FINGER, SENSOR, NOTE};

    long time;
    String kind;
    double num;
    String text;
    /** Улюблена страва, сказана голосом: записується одразу. */
    boolean favorite;

    Event(long time, String kind, double num, String text) {
        this.time = time;
        this.kind = kind;
        this.num = num;
        this.text = text == null ? "" : text;
    }

    /** Чи потрібне цьому виду число. */
    static boolean needsNumber(String kind) {
        return kind.equals(SHORT) || kind.equals(LONG) || kind.equals(CARBS) || kind.equals(FINGER);
    }

    /** Чи має число сенс (лише проти помилок уведення; це не порада). */
    boolean sane() {
        if (Double.isNaN(num)) return !needsNumber(kind);
        switch (kind) {
            case SHORT:
            case LONG: return num > 0 && num <= 200;
            case CARBS: return num > 0 && num <= 1000;
            case FINGER: return num >= 0.5 && num <= 40;
            case MOVE: return num > 0 && num <= 1440;
            default: return true;
        }
    }

    String line() {
        return time + ";" + kind + ";" + (Double.isNaN(num) ? "" : String.format(Locale.US, "%.2f", num)) + ";"
                + text.replace("\\", "\\\\").replace(";", "\\s").replace("\r", "").replace("\n", "\\n");
    }

    static Event parse(String s) {
        String[] p = s.split(";", 4);
        if (p.length < 4) return null;
        try {
            StringBuilder b = new StringBuilder();
            for (int i = 0; i < p[3].length(); i++) {
                char c = p[3].charAt(i);
                if (c == '\\' && i + 1 < p[3].length()) {
                    char n = p[3].charAt(++i);
                    b.append(n == 's' ? ';' : n == 'n' ? '\n' : n);
                } else b.append(c);
            }
            return new Event(Long.parseLong(p[0]), p[1], p[2].isEmpty() ? Double.NaN : Double.parseDouble(p[2]), b.toString());
        } catch (Exception e) {
            return null;
        }
    }
}

/** Файл events.csv: час;вид;число;текст. Кожна зміна пишеться спершу в тимчасовий файл. */
final class EventStore {
    private final File file;

    EventStore(File dir) {
        file = new File(dir, "events.csv");
    }

    /** Від старіших до новіших. */
    synchronized List<Event> all() throws IOException {
        List<Event> out = new ArrayList<>();
        if (!file.exists()) return out;
        for (String s : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
            Event e = Event.parse(s);
            if (e != null) out.add(e);
        }
        out.sort((a, b) -> Long.compare(a.time, b.time));
        return out;
    }

    private void save(List<Event> l) throws IOException {
        l.sort((a, b) -> Long.compare(a.time, b.time));
        File tmp = new File(file.getPath() + ".tmp");
        FileOutputStream fo = new FileOutputStream(tmp);
        try (BufferedWriter o = new BufferedWriter(new OutputStreamWriter(fo, StandardCharsets.UTF_8))) {
            for (Event e : l) o.write(e.line() + "\n");
            o.flush();
            fo.getFD().sync();
        }
        Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
    }

    synchronized void add(Event e) throws IOException {
        List<Event> l = all();
        l.add(e);
        save(l);
    }

    /** Замінити подію (порівнюється весь рядок); by == null — видалити. */
    synchronized boolean replace(String line, Event by) throws IOException {
        List<Event> l = all();
        for (int i = 0; i < l.size(); i++) if (l.get(i).line().equals(line)) {
            if (by == null) l.remove(i);
            else l.set(i, by);
            save(l);
            return true;
        }
        return false;
    }
}
