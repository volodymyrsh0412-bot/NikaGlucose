package ua.nika.glucose;

import java.io.File;
import java.nio.file.Files;
import java.util.*;

/** Перевірки з розділу 11 завдання і навколо них. Запуск: java -cp … ua.nika.glucose.LogicTest */
public class LogicTest {
    static int n, bad;
    static final long M = 60_000L, T0 = 1_798_000_000_000L;

    static void ok(boolean b, String s) {
        n++;
        if (!b) { bad++; System.out.println("ПОМИЛКА: " + s); }
    }
    static void eq(Object a, Object b, String s) { ok(Objects.equals(a, b), s + ": " + a + ", а має бути " + b); }
    static void near(double a, double b, String s) { ok(Math.abs(a - b) < 0.0501, s + ": " + a + ", а має бути " + b); }
    static Reading r(double v, long t) { return new Reading(v, Trend.FLAT, t, "т"); }
    static List<Reading> every(int min, double... v) {
        List<Reading> l = new ArrayList<>();
        for (int i = 0; i < v.length; i++) l.add(r(v[i], T0 - (long) (v.length - 1 - i) * min * M));
        return l;
    }
    static AlarmLogic.Cfg cfg() {
        AlarmLogic.Cfg c = new AlarmLogic.Cfg();
        c.ulowOn = c.lowOn = c.highOn = true;
        return c;
    }
    static String first(AlarmLogic.Cfg c, Reading r, List<Reading> l) {
        List<String> a = AlarmLogic.candidates(c, r, l);
        return a.isEmpty() ? null : a.get(0);
    }

    public static void main(String[] a) throws Exception {
        calibration();
        alarms();
        commands();
        voice();
        stats();
        journal();
        reminders();
        System.out.println("Перевірок " + n + ", помилок " + bad);
        if (bad > 0) System.exit(1);
    }

    static void calibration() {
        List<Reading> p = every(5, 5.9, 5.9, 5.9, 5.9);
        eq(CalLogic.check(p, T0, 0), CalLogic.OK, "стабільний цукор");
        double med = CalLogic.median(p, T0);
        eq(CalLogic.judge(6.8, med), CalLogic.SMALL, "5,9 і 6,8: різниця звичайна");
        double b = 6.8 - med;
        near(b, 0.9, "поправка");
        near(CalLogic.apply(6.0, b), 6.9, "6,0 дає 6,9");
        Reading low = new Reading(CalLogic.apply(3.7, 0.9), Trend.FLAT, T0, "т", 3.7);
        near(low.mmol, 4.6, "виправлене 4,6");
        eq(first(cfg(), low, List.of(low)), "low", "+0,9, датчик 3,7: тривога низький");
        Reading neg = new Reading(CalLogic.apply(4.5, -1.0), Trend.FLAT, T0, "т", 4.5);
        eq(first(cfg(), neg, List.of(neg)), "low", "-1,0, датчик 4,5: виправлене 3,5, тривога");
        eq(CalLogic.check(every(5, 5.0, 5.4, 5.8, 6.2), T0, 0), CalLogic.CHANGING, "зміна на 1,2 за 15 хвилин");
        List<Reading> up = every(5, 5.9, 5.9, 5.9);
        up.get(2).trend = Trend.UP45;
        eq(CalLogic.check(up, T0, 0), CalLogic.CHANGING, "тренд не стабільний");
        eq(CalLogic.check(every(5, 5.9, 5.9), T0, 0), CalLogic.CHANGING, "лише два значення");
        eq(CalLogic.judge(10.5, 6.0), CalLogic.TOO_BIG, "6,0 і 10,5: завелика");
        eq(CalLogic.judge(8.0, 6.0), CalLogic.MIDDLE, "6,0 і 8,0: другий замір");
        eq(CalLogic.judge(5.0, 7.5), CalLogic.TOO_BIG, "2,5 це 50 % від 5,0");
        ok(CalLogic.agree(8.0, 8.8) && !CalLogic.agree(8.0, 8.9), "два заміри до 0,8");
        eq(CalLogic.meter(3.9), CalLogic.METER_LOW, "3,9 низький");
        eq(CalLogic.meter(4.0), CalLogic.METER_OK, "4,0 можна");
        eq(CalLogic.meter(12.1), CalLogic.METER_HIGH, "12,1 високий");
        eq(CalLogic.check(p, T0 + 7 * M, 0), CalLogic.NO_DATA, "дані старші за 6 хвилин");
        eq(CalLogic.check(new ArrayList<>(), T0, 0), CalLogic.NO_DATA, "даних немає");
        eq(CalLogic.check(p, T0, T0 - 23 * 60 * M), CalLogic.NEW_SENSOR, "датчику 23 години");
        eq(CalLogic.check(p, T0, T0 - 25 * 60 * M), CalLogic.OK, "датчику 25 годин");
        ok(CalLogic.apply(33, 3) == 33.3 && CalLogic.apply(2, -3) == 1.1 && CalLogic.apply(0.9, 0) == 0.9, "межі виправленого");
        ok(CalLogic.gap(T0 - 46 * M, T0) && !CalLogic.gap(T0 - 45 * M, T0) && !CalLogic.gap(0, T0), "перерва 45 хвилин");
        ok(CalLogic.expired(T0 - 15 * 86_400_000L, T0) && !CalLogic.expired(T0 - 13 * 86_400_000L, T0), "14 днів");
    }

    static void alarms() {
        AlarmLogic.Cfg c = cfg();
        c.soonOn = true;
        List<Reading> f = every(5, 5.8, 5.6, 5.4, 5.2, 5.0);
        Reading last = f.get(4);
        near(AlarmLogic.forecast(f, last, 20, 0), 4.2, "прогноз на 20 хвилин");
        near(AlarmLogic.forecast(f, last, 30, 0), 3.8, "прогноз на 30 хвилин");
        eq(first(c, last, f), null, "на 20 хвилин тривоги немає");
        c.soonMin = 30;
        eq(first(c, last, f), "soon", "на 30 хвилин тривога є");
        near(AlarmLogic.forecast(f, last, 20, 1.0), 4.2, "прогноз бере менше з двох");
        near(AlarmLogic.forecast(f, last, 20, -1.0), 3.2, "прогноз з відʼємною поправкою");
        List<Reading> hole = new ArrayList<>();
        for (int i = 0; i < 9; i++) hole.add(r(6 - i * 0.2, T0 - (i < 5 ? 20 - i : 8 - i) * M));
        hole.get(0).time = T0 - 20 * M;
        ok(hole.get(5).time - hole.get(4).time >= 12 * M, "у перевірці є пропуск 12 хвилин");
        ok(Double.isNaN(AlarmLogic.forecast(hole, hole.get(8), 20, 0)), "пропуск: прогнозу немає");
        ok(Double.isNaN(AlarmLogic.forecast(every(5, 5.0, 5.2, 5.4, 5.6), r(5.6, T0), 20, 0)), "росте: прогнозу немає");
        ok(Double.isNaN(AlarmLogic.forecast(every(3, 5.6, 5.4, 5.2), r(5.2, T0), 20, 0)), "три точки: прогнозу немає");

        // Високий відкладено на 3 години, далі 9,9 і 10,2.
        Map<String, Long> sn = new HashMap<>(), nx = new HashMap<>();
        sn.put("high", T0 + 180 * M);
        long since = 0, prev = T0;
        for (double v : new double[]{9.9, 10.2, 9.9, 9.8, 10.1}) {
            long t = prev + 5 * M;
            since = AlarmLogic.calmSince(since, v > 10.0, t, prev);
            if (AlarmLogic.calm(since, t)) sn.remove("high");
            prev = t;
            eq(AlarmLogic.pick(AlarmLogic.candidates(cfg(), r(v, t), List.of()), sn, nx, t, null), null, "відкладений високий мовчить на " + v);
        }
        eq(AlarmLogic.pick(AlarmLogic.candidates(cfg(), r(3.0, prev), List.of()), sn, nx, prev, null), "ulow", "3,0 звучить, хоч високий відкладено");
        ok(sn.containsKey("high"), "відкладання ще діє");
        since = 0;
        for (int i = 0; i <= 3; i++) { long t = prev + 5 * M; since = AlarmLogic.calmSince(since, false, t, prev); prev = t; }
        ok(AlarmLogic.calm(since, prev), "15 хвилин у нормі знімають відкладання");
        ok(!AlarmLogic.calm(AlarmLogic.calmSince(T0, false, T0 + 40 * M, T0), T0 + 40 * M), "перерва в даних не рахується нормою");

        c = cfg();
        c.highDelay = 20;
        List<Reading> h = every(5, 9.0, 11, 11, 11, 11);
        eq(first(c, h.get(4), h), null, "затримка 20, високий 15 хвилин");
        h = every(5, 9.0, 11, 11, 11, 11, 11);
        eq(first(c, h.get(5), h), "high", "затримка 20, високий 20 хвилин");
        c.highOn = false;
        c.longOn = true;
        c.longHours = 1;
        double[] v = new double[14];
        Arrays.fill(v, 12);
        v[0] = 8;
        h = every(5, v);
        eq(first(c, h.get(13), h), "longhigh", "довго високий за годину");
        eq(first(c, h.get(12), h.subList(0, 13)), null, "55 хвилин ще не довго");
        c.highOn = true;
        c.highDelay = 0;
        List<String> both = AlarmLogic.candidates(c, h.get(13), h);
        eq(both, List.of("high", "longhigh"), "порядок");
        eq(AlarmLogic.pick(both, Map.of(), Map.of("high", T0 + M), T0, null), "longhigh", "високий зупинено: спрацює «довго високий»");
        eq(AlarmLogic.pick(both, Map.of("high", T0 + M), Map.of(), T0, null), null, "високий відкладено: «довго високий» теж мовчить");
        eq(AlarmLogic.pick(both, Map.of(), Map.of(), T0, "longhigh"), null, "поки звучить «довго високий», високий не перебиває");

        ok(!AlarmLogic.sounds("jug", "ulow") && AlarmLogic.sounds("jug", "nodata"), "тривожить Juggluco: лише немає даних");
        ok(AlarmLogic.sounds("nika", "ulow") && AlarmLogic.sounds("both", "low"), "Ніка звучить");
        ok(!AlarmLogic.night(22 * 60 + 59, 1380, 420) && AlarmLogic.night(1380, 1380, 420) && AlarmLogic.night(419, 1380, 420) && !AlarmLogic.night(420, 1380, 420), "нічні межі 23:00-07:00");
        ok(AlarmLogic.night(60, 0, 120) && !AlarmLogic.night(120, 0, 120) && !AlarmLogic.night(5, 60, 60), "ніч без півночі");
        ok(AlarmLogic.ramp(1f, 0, 30000) == 0.1f && AlarmLogic.ramp(1f, 30000, 30000) == 1f && AlarmLogic.ramp(1f, 0, 0) == 1f, "наростання");
        near(AlarmLogic.ramp(0.8f, 15000, 30000), 0.45, "половина наростання");
        for (String t : AlarmLogic.TYPES) for (int d : AlarmLogic.snooze(t)) {
            int[] q = AlarmLogic.quick(t, d);
            boolean in = false;
            for (int m : q) { in |= m == d; ok(m <= AlarmLogic.maxSnooze(t), "кнопка у межах"); }
            ok(in && q.length <= 4, "кнопки " + t + " " + d);
        }
    }

    static String cmd(String lang, String s) {
        Cmd.Res r = Cmd.alarm(lang, s, new String[]{"Що зробити?", "Високий цукор"}, new String[]{"годі вже"}, new String[]{"дай поспати"});
        return "-SZVH".charAt(r.what) + (r.what == Cmd.SNOOZE ? "" + r.minutes : "");
    }

    static void commands() {
        String[][] t = {
            {"uk", "стоп", "S"}, {"uk", "Зупини!", "S"}, {"uk", "вимкни тривогу", "S"}, {"uk", "не зупиняй", "-"}, {"uk", "не треба зупиняти", "-"},
            {"uk", "відклади", "Z-1"}, {"uk", "відклади на 10 хвилин", "Z10"}, {"uk", "відклади на пів години", "Z30"}, {"uk", "відклади на півгодини", "Z30"},
            {"uk", "відклади на дві години", "Z120"}, {"uk", "відклади на годину", "Z60"}, {"uk", "десять", "Z10"}, {"uk", "15", "Z15"}, {"uk", "на двадцять п'ять хвилин", "Z25"},
            {"uk", "зупини і відклади на 5 хвилин", "Z5"}, {"uk", "відклади на півтори години", "Z90"}, {"uk", "на дві з половиною години", "Z150"}, {"uk", "чверть години", "Z15"},
            {"uk", "який цукор", "V"}, {"uk", "скільки", "V"}, {"uk", "мені погано", "H"}, {"uk", "допоможи", "H"}, {"uk", "поклич маму", "H"}, {"uk", "мені не погано", "-"},
            {"uk", "що зробити", "-"}, {"uk", "високий цукор", "-"}, {"uk", "високий цукор стоп", "S"}, {"uk", "годі вже", "S"}, {"uk", "дай поспати", "Z-1"}, {"uk", "5,2", "-"}, {"uk", "", "-"}, {"uk", "добрий вечір", "-"}, {"uk", "не відкладай", "-"},
            {"ru", "останови", "S"}, {"ru", "отложи на полчаса", "Z30"}, {"ru", "отложи на два часа", "Z120"}, {"ru", "не останавливай", "-"}, {"ru", "мне плохо", "H"}, {"ru", "какой сахар", "V"}, {"ru", "тридцать", "Z30"},
            {"be", "спыні", "S"}, {"be", "адкладзі на паўгадзіны", "Z30"}, {"be", "адкладзі на дзве гадзіны", "Z120"}, {"be", "не спыняй", "-"}, {"be", "мне дрэнна", "H"}, {"be", "які цукар", "V"},
            {"pl", "zatrzymaj", "S"}, {"pl", "odłóż na pół godziny", "Z30"}, {"pl", "odłóż na dwie godziny", "Z120"}, {"pl", "nie zatrzymuj", "-"}, {"pl", "źle mi", "H"}, {"pl", "jaki cukier", "V"}, {"pl", "dziesięć minut", "Z10"},
            {"en", "stop", "S"}, {"en", "snooze for half an hour", "Z30"}, {"en", "snooze for an hour and a half", "Z90"}, {"en", "snooze two hours", "Z120"}, {"en", "don't stop", "-"}, {"en", "do not stop", "-"}, {"en", "I feel bad", "H"}, {"en", "help me", "H"}, {"en", "what's my glucose", "V"}, {"en", "twenty five", "Z25"},
            {"de", "stopp", "S"}, {"de", "nicht stoppen", "-"}, {"de", "stopp nicht", "-"}, {"de", "später", "Z-1"}, {"de", "pausieren für eine halbe stunde", "Z30"}, {"de", "pausieren für zwei stunden", "Z120"}, {"de", "fünfundzwanzig minuten", "Z25"}, {"de", "mir geht es schlecht", "H"}, {"de", "wie viel zucker", "V"},
        };
        for (String[] x : t) eq(cmd(x[0], x[1]), x[2], x[0] + " «" + x[1] + "»");
        Object[][] q = {{"uk", "Який цукор?", 1}, {"uk", "Що було вночі?", 2}, {"uk", "Коли був низький?", 3}, {"uk", "Який середній сьогодні?", 4}, {"uk", "Який середній за тиждень?", 5}, {"uk", "Скільки часу в нормі?", 6}, {"uk", "Скільки часу в нормі за тиждень", 7}, {"uk", "Запиши інсулін 6", 8}, {"uk", "Добрий день", 0},
            {"ru", "что было ночью", 2}, {"ru", "когда был низкий", 3}, {"ru", "средний за неделю", 5}, {"ru", "сколько времени в норме", 6}, {"be", "што было ўначы", 2}, {"be", "сярэдні за тыдзень", 5}, {"be", "калі быў нізкі", 3},
            {"pl", "co było w nocy", 2}, {"pl", "średnia za tydzień", 5}, {"pl", "kiedy był niski", 3}, {"pl", "ile czasu w normie", 6}, {"en", "what happened last night", 2}, {"en", "average this week", 5}, {"en", "when was I low", 3}, {"en", "time in range", 6},
            {"de", "was war in der nacht", 2}, {"de", "durchschnitt der woche", 5}, {"de", "wann war er niedrig", 3}, {"de", "wie lange im zielbereich", 6}};
        for (Object[] x : q) eq(Cmd.question((String) x[0], (String) x[1]), x[2], x[0] + " «" + x[1] + "»");
        Map<String, Double> foods = new LinkedHashMap<>();
        foods.put("Мій сніданок", 45.0);
        Object[][] e = {{"uk", "інсулін 6", "short", 6.0, ""}, {"uk", "запиши інсулін шість", "short", 6.0, ""}, {"uk", "довгий інсулін 14", "long", 14.0, ""}, {"uk", "інсулін 6,5", "short", 6.5, ""}, {"uk", "інсулін шість з половиною", "short", 6.5, ""},
            {"uk", "з'їла 40 грамів вуглеводів", "carbs", 40.0, ""}, {"uk", "з’їв 40 грам вуглеводів", "carbs", 40.0, ""}, {"uk", "гуляла 30 хвилин", "move", 30.0, "гуляла 30 хвилин"}, {"uk", "гуляв пів години", "move", 30.0, "гуляв пів години"}, {"uk", "ліки випила", "meds", Double.NaN, "ліки випила"}, {"uk", "ліки випив", "meds", Double.NaN, "ліки випив"},
            {"uk", "з'їла гречку", "food", Double.NaN, "гречку"}, {"uk", "мій сніданок", "carbs", 45.0, "Мій сніданок"}, {"uk", "глюкометр 6,8", "finger", 6.8, ""}, {"uk", "новий датчик", "sensor", Double.NaN, "новий датчик"}, {"uk", "запиши болить голова", "note", Double.NaN, "болить голова"},
            {"ru", "инсулин 6", "short", 6.0, ""}, {"ru", "съел 40 грамм углеводов", "carbs", 40.0, ""}, {"ru", "гулял полчаса", "move", 30.0, "гулял полчаса"}, {"be", "інсулін 6", "short", 6.0, ""}, {"be", "гуляла 30 хвілін", "move", 30.0, "гуляла 30 хвілін"}, {"pl", "insulina 6", "short", 6.0, ""}, {"pl", "zjadłam 40 gramów węglowodanów", "carbs", 40.0, ""},
            {"en", "long insulin 14", "long", 14.0, ""}, {"en", "ate 40 grams of carbs", "carbs", 40.0, ""}, {"en", "walked 30 minutes", "move", 30.0, "walked 30 minutes"}, {"de", "insulin 6", "short", 6.0, ""}, {"de", "40 gramm kohlenhydrate", "carbs", 40.0, ""}, {"de", "30 minuten spaziert", "move", 30.0, "30 minuten spaziert"}};
        for (Object[] x : e) {
            Event v = Cmd.event((String) x[0], (String) x[1], foods);
            ok(v != null && v.kind.equals(x[2]) && Double.compare(v.num, (Double) x[3]) == 0 && v.text.equals(x[4]), x[1] + " -> " + (v == null ? null : v.kind + " " + v.num + " «" + v.text + "»"));
        }
        eq(Cmd.langs().size(), 6, "мов");
    }

    /** Годинник, який рухає перевірка. */
    static final class Clock {
        long now;
        final List<Object[]> q = new ArrayList<>();
        void post(Runnable r, long ms) { q.add(new Object[]{now + ms, q.size(), r}); }
        void run(long until) {
            while (true) {
                Object[] best = null;
                for (Object[] o : q) if ((Long) o[0] <= until && (best == null || (Long) o[0] < (Long) best[0])) best = o;
                if (best == null) break;
                q.remove(best);
                now = Math.max(now, (Long) best[0]);
                ((Runnable) best[2]).run();
            }
            now = until;
        }
    }

    static class Env implements VoiceFlow.Env {
        final Clock c = new Clock();
        boolean ready = true, paused, sayWorks = true, crash;
        long pausedAt = -1, resumedAt = -1, listenAt = -1;
        int pauses, listens;
        VoiceFlow.Ear ear;
        String did = "";
        public void post(Runnable r, long ms) { c.post(r, ms); }
        public boolean ready() { return ready; }
        public void openWindow() { did += "W"; }
        public void pause() { paused = true; pauses++; pausedAt = c.now; }
        public void resume() { paused = false; resumedAt = c.now; }
        public void say(String k, Runnable d) { did += "[" + k + "]"; if (sayWorks) c.post(d, 1200); }
        public void beep() { did += "b"; }
        public void listen(VoiceFlow.Ear e) { if (crash) throw new IllegalStateException("x"); ear = e; listens++; if (listenAt < 0) listenAt = c.now; }
        public void stopListening() { }
        public boolean run(Cmd.Res r) { did += "!" + r.what + ":" + r.minutes; paused = false; return true; }
        public Cmd.Res parse(List<String> v) { for (String s : v) { Cmd.Res r = Cmd.alarm("uk", s, null, null, null); if (r.what != 0) return r; } return new Cmd.Res(0); }
        public void value(Runnable d) { did += "v"; c.post(d, 1500); }
        public void log(String s) { }
    }

    static void voice() {
        // Розпізнавання зависло: жодної відповіді.
        for (int sec : new int[]{3, 10, 30}) for (boolean say : new boolean[]{true, false}) {
            Env e = new Env();
            e.sayWorks = say;
            new VoiceFlow(e, sec, 1, 20).begin();
            e.c.run(5000);
            ok(e.paused && e.pausedAt == 5000, "пауза через 5 секунд");
            e.c.run(5000 + sec * 1000L + 7000);
            ok(!e.paused, "зависло: мелодія повернулася, слухали " + sec + " с, озвучення " + say);
        }
        // Людина говорить без кінця: теж не довше запобіжника.
        Env e = new Env();
        VoiceFlow f = new VoiceFlow(e, 10, 3, 20);
        f.begin();
        e.c.run(7000);
        e.ear.speaking(true);
        e.c.run(5000 + 17000);
        ok(!e.paused, "запобіжник під час довгої мови");
        ok(e.listenAt >= 6200 && e.did.startsWith("[vc_ask]b"), "спершу фраза і сигнал, потім слухає");
        e.c.run(48000);
        ok(e.pauses >= 2, "нова спроба після паузи");
        e.ear.text(List.of("відклади на десять хвилин"));
        ok(e.did.endsWith("!2:10") && !f.active(), "команду виконано: " + e.did);
        int p = e.pauses;
        e.c.run(300000);
        eq(e.pauses, p, "після відповіді більше не слухає");
        // Помилка виклику, немає дозволу, закрите вікно.
        e = new Env();
        e.crash = true;
        new VoiceFlow(e, 10, 1, 20).begin();
        e.c.run(30000);
        ok(!e.paused, "виняток розпізнавання");
        e = new Env();
        f = new VoiceFlow(e, 10, 3, 20);
        f.begin();
        e.c.run(7000);
        e.ear.end(true);
        ok(!e.paused && !f.active(), "немає дозволу: мелодія одразу, лишаються кнопки");
        e = new Env();
        e.ready = false;
        new VoiceFlow(e, 10, 3, 20).begin();
        e.c.run(200000);
        ok(e.pauses == 0, "без вікна мелодія не зупиняється");
        // Телефон сам зупиняє слухання: запускаємо знову.
        e = new Env();
        new VoiceFlow(e, 10, 1, 20).begin();
        e.c.run(7000);
        for (int i = 0; i < 3; i++) { e.ear.end(false); e.c.run(e.c.now + 1000); }
        eq(e.listens, 4, "слухає знову до кінця часу");
        // Не команда, потім спроби закінчуються.
        e.c.run(200000);
        ok(!e.paused && e.did.contains("vc_miss"), "не розчула");
        eq(e.pauses, 1, "одна спроба");
        // Тривогу зупинено кнопкою: більше нічого.
        e = new Env();
        f = new VoiceFlow(e, 10, 3, 20);
        f.begin();
        e.c.run(7000);
        f.cancel();
        long at = e.resumedAt;
        e.c.run(100000);
        ok(e.resumedAt == at && e.pauses == 1, "після зупинки мелодію не повертає");
        // Спитали цукор: каже й слухає далі.
        e = new Env();
        f = new VoiceFlow(e, 10, 1, 20);
        f.begin();
        e.c.run(7000);
        e.ear.text(List.of("який цукор"));
        e.c.run(e.c.now + 4000);
        ok(e.did.contains("v") && e.listens == 2, "цукор і знову слухає");
        e.c.run(e.c.now + 17000);
        ok(!e.paused, "після цукру мелодія повертається");
    }

    static void stats() {
        near(Stats.gmi(154), 7.0, "GMI");
        List<Reading> p = every(5, 8, 8, 8, 8);
        Stats s = Stats.of(p, T0 - 30 * M, T0, 3.9);
        near(s.mean, 8, "середній");
        near(s.coverage(), 50, "покриття 15 з 30 хвилин");
        // За часом, а не за кількістю: 10 щохвилинних 4,0 і дві пʼятихвилинні 10,0.
        p = new ArrayList<>();
        for (int i = 0; i <= 10; i++) p.add(r(4, T0 + i * M));
        for (int i = 1; i <= 6; i++) p.add(r(10, T0 + (10 + i * 5) * M));
        s = Stats.of(p, T0, T0 + 40 * M, 3.9);
        near(s.mean, (4 * 10 + 7 * 5 + 10 * 25) / 40.0, "середній за часом");
        eq(Arrays.stream(s.percents()).sum(), 100, "відсотки");
        ok(Stats.band(2.99) == 0 && Stats.band(3.0) == 1 && Stats.band(3.9) == 2 && Stats.band(10.0) == 2 && Stats.band(10.1) == 3 && Stats.band(13.9) == 3 && Stats.band(14) == 4, "межі");
        p = every(5, 5, 3.5, 3.4, 3.6, 5, 3.8, 5, 5, 5, 5, 5, 3.0, 5, 5, 5, 5);
        s = Stats.of(p, 0, T0, 3.9);
        eq(s.lows, 2, "низьких двічі");
        ok(s.longestLow >= 20 * M && s.longestLow <= 30 * M, "найдовший " + s.longestLow / M);
        near(s.lastLowValue, 3.0, "останній низький");
        p = new ArrayList<>();
        for (int i = 0; i < 14 * 288; i++) p.add(r(8.55, T0 - i * 5 * M));
        Collections.reverse(p);
        s = Stats.of(p, T0 - 14 * Stats.DAY, T0, 3.9);
        ok(s.gmiAllowed(T0 - 14 * Stats.DAY), "GMI дозволено на 14 днях");
        s = Stats.of(p, T0 - 30 * Stats.DAY, T0, 3.9);
        ok(!s.gmiAllowed(T0 - 30 * Stats.DAY), "GMI немає, коли даних менше половини");
        ok(!Stats.of(p, T0 - 7 * Stats.DAY, T0, 3.9).gmiAllowed(T0 - 7 * Stats.DAY), "GMI немає за 7 днів");
        List<Reading> m = new ArrayList<>();
        for (int i = -10; i <= 130; i += 5) m.add(r(i <= 0 ? 6 : i == 60 ? 8.5 : 7, T0 + i * M));
        near(Stats.rise(m, T0), 2.5, "після їжі");
        m.removeIf(x -> x.time > T0 + 20 * M && x.time < T0 + 55 * M);
        ok(Double.isNaN(Stats.rise(m, T0)), "після їжі з пропуском");
        eq(Stats.of(new ArrayList<>(), 0, T0, 3.9).count, 0, "порожньо");
        short[] pcm = GraphTone.pcm(every(5, 5, 6, 12, 4), T0 - 15 * M, T0, 5, 3.9, 10);
        eq(pcm.length, 5 * GraphTone.RATE, "звук графіка");
        ok(GraphTone.hz(10) > GraphTone.hz(5), "вище число, вищий тон");
        int[] z = new int[1];
        pcm = GraphTone.pcm(List.of(r(5, T0 - 60 * M), r(5, T0 - 55 * M), r(5, T0 - 5 * M), r(5, T0)), T0 - 60 * M, T0, 6, 3.9, 10);
        for (int i = pcm.length / 3; i < pcm.length * 2 / 3; i++) z[0] = Math.max(z[0], Math.abs(pcm[i]));
        ok(z[0] < 50, "пропуск даних — тиша: " + z[0]);
    }

    static void journal() throws Exception {
        File d = Files.createTempDirectory("ng").toFile();
        StringBuilder b = new StringBuilder();
        long now = T0;
        int rows = 60000;
        for (int i = 0; i < rows; i++) b.append(now - (rows - i) * M).append(";").append(String.format(Locale.US, "%.2f", 5 + i % 50 / 10.0)).append(";4;xDrip\n");
        byte[] src = b.toString().getBytes("UTF-8");
        Files.write(new File(d, "journal.csv").toPath(), src);
        long t = System.nanoTime();
        JournalStore s = new JournalStore(d);
        List<Reading> l = s.last(12, now);
        System.out.println("60 000 рядків: перенесення і перший екран " + (System.nanoTime() - t) / 1_000_000 + " мс; " + s.note);
        eq(l.size(), 12, "останні");
        eq(l.get(0).time, now - M, "найновіше");
        ok(l.get(0).raw == l.get(0).mmol, "старі рядки: raw = mmol");
        eq(s.size(), rows, "усі рядки на місці");
        ok(Arrays.equals(Files.readAllBytes(new File(d, "journal-v7.csv").toPath()), src), "старий файл збережено");
        t = System.nanoTime();
        s = new JournalStore(d);
        s.last(12, now);
        s.range(now - 3 * 60 * M, now, now);
        long ms = (System.nanoTime() - t) / 1_000_000;
        ok(ms < 1000, "відкриття " + ms + " мс");
        Reading x = new Reading(6.9, Trend.UP45, now, "xDrip", 6.0);
        s.add(x, now);
        s = new JournalStore(d);
        Reading y = s.last(1, now).get(0);
        ok(y.mmol == 6.9 && y.raw == 6.0 && y.trend == Trend.UP45, "raw у пʼятій колонці");
        eq(s.last(300, now).size(), 300, "300 останніх");
        eq(s.range(now - 30L * 86_400_000L, now, now).size(), 30 * 1440 + 1, "30 днів");
        // Перенесення перервалося: старий файл ще є, частина нових уже теж.
        File d2 = Files.createTempDirectory("ng").toFile();
        Files.write(new File(d2, "journal.csv").toPath(), src);
        Files.copy(new File(d, "journal-" + JournalStore.month(now - 20 * 86_400_000L) + ".csv").toPath(), new File(d2, "journal-" + JournalStore.month(now - 20 * 86_400_000L) + ".csv").toPath());
        Files.write(new File(d2, "journal-2026-01.csv.tmp").toPath(), "сміття".getBytes("UTF-8"));
        JournalStore s2 = new JournalStore(d2);
        s2.open(now);
        eq(s2.size(), rows + (JournalStore.month(now - 20 * 86_400_000L).equals(JournalStore.month(now)) ? 1 : 0), "після перерваного перенесення");
        // 120 днів лишаються.
        File d3 = Files.createTempDirectory("ng").toFile();
        JournalStore s3 = new JournalStore(d3);
        for (int i = 200; i >= 0; i--) s3.add(r(5, now - i * 86_400_000L), now - i * 86_400_000L);
        ok(s3.range(now - 120L * 86_400_000L, now, now).size() == 121, "120 днів збережено");
        ok(s3.size() < 180, "старше видаляється: " + s3.size());
        s3.clear();
        eq(s3.size(), 0, "очищено");
        // Події.
        EventStore es = new EventStore(d);
        Event e1 = new Event(now, Event.SHORT, 6, ""), e2 = new Event(now - 5, Event.NOTE, Double.NaN, "а;б\\с\nд");
        es.add(e1);
        es.add(e2);
        eq(es.all().get(0).text, "а;б\\с\nд", "текст із крапкою з комою");
        ok(es.replace(e1.line(), new Event(now, Event.SHORT, 7, "")) && es.all().get(1).num == 7, "зміна");
        ok(es.replace(e2.line(), null) && es.all().size() == 1 && !es.replace(e2.line(), null), "видалення");
    }

    static void reminders() {
        TimeZone z = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("Europe/Kiev"));
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(2026, Calendar.DECEMBER, 28, 12, 0); // понеділок
        long now = c.getTimeInMillis();
        eq(RemindLogic.next("once", 13, 0, 0, 0, 0, now), now + 60 * M, "сьогодні о 13");
        eq(RemindLogic.next("once", 12, 0, 0, 0, 0, now), now + 1440 * M, "завтра");
        eq(RemindLogic.next("days", 11, 0, 1, 0, 0, now), now + (7 * 24 - 1) * 60 * M, "наступний понеділок");
        eq(RemindLogic.next("days", 13, 0, 127, 0, 0, now), now + 60 * M, "щодня");
        eq(RemindLogic.next("days", 13, 0, 0, 0, 0, now), 0L, "жодного дня");
        eq(RemindLogic.next("every", 12, 0, 0, 14, now, now), now + 14 * 1440 * M, "раз на 14 днів");
        c.set(2027, Calendar.MARCH, 27, 12, 0);
        long d = RemindLogic.next("days", 12, 0, 127, 0, 0, c.getTimeInMillis());
        eq(d - c.getTimeInMillis(), 23 * 60 * M, "перехід на літній час");
        TimeZone.setDefault(z);
    }
}
