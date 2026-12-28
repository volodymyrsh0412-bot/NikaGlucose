package ua.nika.glucose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Версія 8. Розбір сказаного: команди тривоги, запитання, події щоденника. Без Android і без інтернету. */
final class Cmd {
    static final int NONE = 0, STOP = 1, SNOOZE = 2, VALUE = 3, HELP = 4;
    static final int Q_NONE = 0, Q_NOW = 1, Q_NIGHT = 2, Q_LOW = 3, Q_MEAN_DAY = 4, Q_MEAN_WEEK = 5, Q_RANGE_DAY = 6, Q_RANGE_WEEK = 7, Q_EVENT = 8;

    static final class Res {
        int what;
        /** Для «відкласти»: хвилини, або -1, якщо час не названо. */
        int minutes = -1;
        Res(int w) { what = w; }
    }

    /** Слова однієї мови. Зірочка в кінці означає початок слова. */
    private static final class W {
        String[] not, stop, snooze, value, helpOne, helpTwo, helpMe, min, hour, half, halfHour, oneHalf, quarter, andHalf, fill;
        String[] record, night, low, mean, week, range;
        String[] insulin, lng, carbs, grams, ate, meal, move, meds, finger, sensor, units;
        final Map<String, Integer> num = new HashMap<>();
    }

    private static final Map<String, W> ALL = new HashMap<>();

    private Cmd() {}

    private static String[] a(String s) {
        String[] r = s.trim().split("\\s+");
        for (int i = 0; i < r.length; i++) r[i] = norm(r[i].replace("*", "")) + (r[i].endsWith("*") ? "*" : "");
        return s.trim().isEmpty() ? new String[0] : r;
    }

    private static void nums(W w, String s) {
        for (String x : s.trim().split("\\s+")) {
            String[] p = x.split("=");
            for (String f : p[1].split(",")) w.num.put(norm(f), Integer.parseInt(p[0]));
        }
    }

    static {
        W w = new W();
        w.not = a("не ні без");
        w.stop = a("стоп зупин* спини спинись спинити досить тихо вимкн* вимик* припин* замовк* годі");
        w.snooze = a("відклад* відклас* пізніше перенес* потім");
        w.value = a("цукор цукру цукром скільки значення глюкоз*");
        w.helpOne = a("допомож* допомог* поклич* рятуй* рятуйте");
        w.helpTwo = a("погано зле");
        w.helpMe = a("мені почуваю* стало дуже");
        w.min = a("хв хвилин* хвил*");
        w.hour = a("годин* год");
        w.half = a("пів половин*");
        w.halfHour = a("півгодини півгодинки півгодину");
        w.oneHalf = a("півтори півтора");
        w.quarter = a("чверть");
        w.andHalf = a("половиною половиной");
        w.fill = a("на ще через і та з будь ласка ніка давай");
        w.record = a("запиш* запис* занотуй* додай");
        w.night = a("ніч ночі вночі уночі ночі ніччю");
        w.low = a("низьк* гіпо*");
        w.mean = a("середн*");
        w.week = a("тижд* тижн*");
        w.range = a("норм* межах діапазон*");
        w.insulin = a("інсулін* вколо* вкол* укол*");
        w.lng = a("довг* базальн* тривал* фонов*");
        w.carbs = a("вуглевод*");
        w.grams = a("грам* г");
        w.ate = a("з'їла з'їв з'їли їла їв поїла поїв випила випив");
        w.meal = a("снідан* снідал* снідав обід* вечер* перекус* їжа їжу");
        w.move = a("гулял* гуляв* прогулян* ходи* бігал* бігав* біг тренув* вправ* спорт* рух* їзди* плава*");
        w.meds = a("лік* таблетк* пігулк*");
        w.finger = a("глюкометр* замір* пальц* палець");
        w.sensor = a("датчик* сенсор*");
        w.units = a("одиниц* од");
        nums(w, "0=нуль 1=один,одна,одну,одне,одного 2=два,дві,двох,двоє 3=три,трьох 4=чотири,чотирьох 5=п'ять,п'яти 6=шість,шести 7=сім,семи 8=вісім,восьми 9=дев'ять,дев'яти 10=десять,десяти 11=одинадцять 12=дванадцять 13=тринадцять 14=чотирнадцять 15=п'ятнадцять,п'ятнадцяти 16=шістнадцять 17=сімнадцять 18=вісімнадцять 19=дев'ятнадцять 20=двадцять,двадцяти 30=тридцять,тридцяти 40=сорок 50=п'ятдесят 60=шістдесят 70=сімдесят 80=вісімдесят 90=дев'яносто 100=сто 200=двісті 300=триста");
        ALL.put("uk", w);

        w = new W();
        w.not = a("не нет без");
        w.stop = a("стоп останов* хватит довольно тихо выключ* отключ* прекрат* замолч*");
        w.snooze = a("отлож* отклад* позже потом перенес*");
        w.value = a("сахар сахара сколько значение глюкоз*");
        w.helpOne = a("помог* помощ* позов* спаси* спасите");
        w.helpTwo = a("плохо худо");
        w.helpMe = a("мне чувствую* стало очень");
        w.min = a("мин минут*");
        w.hour = a("час часа часов часик");
        w.half = a("пол половин*");
        w.halfHour = a("полчаса получаса полчасика");
        w.oneHalf = a("полтора полторы");
        w.quarter = a("четверть");
        w.andHalf = a("половиной");
        w.fill = a("на еще через и с пожалуйста ника давай");
        w.record = a("запиш* запис* отметь добавь");
        w.night = a("ночь ночи ночью");
        w.low = a("низк* гипо*");
        w.mean = a("средн*");
        w.week = a("недел*");
        w.range = a("норм* пределах диапазон*");
        w.insulin = a("инсулин* вколол* укол*");
        w.lng = a("длинн* базальн* продлен* фонов*");
        w.carbs = a("углевод*");
        w.grams = a("грам* г");
        w.ate = a("съела съел съели ела ел поела поел выпила выпил");
        w.meal = a("завтрак* обед* ужин* перекус* еда еду");
        w.move = a("гулял* прогулк* ходил* бегал* бег трениров* упражн* спорт* движен* ездил* плава*");
        w.meds = a("лекарств* таблетк*");
        w.finger = a("глюкометр* замер* пальц* палец");
        w.sensor = a("датчик* сенсор*");
        w.units = a("единиц* ед");
        nums(w, "0=ноль 1=один,одна,одну,одно,одного 2=два,две,двух 3=три,трех 4=четыре,четырех 5=пять,пяти 6=шесть,шести 7=семь,семи 8=восемь,восьми 9=девять,девяти 10=десять,десяти 11=одиннадцать 12=двенадцать 13=тринадцать 14=четырнадцать 15=пятнадцать,пятнадцати 16=шестнадцать 17=семнадцать 18=восемнадцать 19=девятнадцать 20=двадцать,двадцати 30=тридцать,тридцати 40=сорок 50=пятьдесят 60=шестьдесят 70=семьдесят 80=восемьдесят 90=девяносто 100=сто 200=двести 300=триста");
        ALL.put("ru", w);

        w = new W();
        w.not = a("не ня без");
        w.stop = a("стоп спын* досыць ціха выключ* адключ* хопіць змоўкн*");
        w.snooze = a("адклад* адклас* пазней потым перанес*");
        w.value = a("цукар цукру колькі значэнне глюкоз*");
        w.helpOne = a("дапамаж* дапамог* паклич* пакліч* ратуй*");
        w.helpTwo = a("дрэнна кепска блага");
        w.helpMe = a("мне адчуваю* стала вельмі");
        w.min = a("хв хвілін*");
        w.hour = a("гадзін* гадз");
        w.half = a("паў палов*");
        w.halfHour = a("паўгадзіны паўгадзінкі паўгадзіну");
        w.oneHalf = a("паўтары паўтара");
        w.quarter = a("чвэрць");
        w.andHalf = a("паловай");
        w.fill = a("на яшчэ праз і з калі ласка ніка давай");
        w.record = a("запіш* запіс* адзнач* дадай");
        w.night = a("ноч ночы ноччу уначы ўначы");
        w.low = a("нізк* гіпа*");
        w.mean = a("сярэдн*");
        w.week = a("тыдз* тыдн*");
        w.range = a("норм* межах дыяпазон*");
        w.insulin = a("інсулін* укалол* укалоў укол*");
        w.lng = a("доўг* базальн* працягл* фонав*");
        w.carbs = a("вуглявод*");
        w.grams = a("грам* г");
        w.ate = a("з'ела з'еў з'елі ела еў паела паеў выпіла выпіў");
        w.meal = a("снядан* снедал* абед* вячэр* перакус* ежа ежу");
        w.move = a("гулял* гуляў* прагулк* шпацыр* хадзі* бегал* бегаў* бег трэніроў* практыкав* спорт* рух* ездзі* плава*");
        w.meds = a("лек* таблетк*");
        w.finger = a("глюкометр* замер* пальц* палец");
        w.sensor = a("датчык* сэнсар*");
        w.units = a("адзін* адз");
        nums(w, "0=нуль 1=адзін,адна,адну,адно 2=два,дзве,двух 3=тры,трох 4=чатыры,чатырох 5=пяць,пяці 6=шэсць,шасці 7=сем,сямі 8=восем,васьмі 9=дзевяць,дзевяці 10=дзесяць,дзесяці 11=адзінаццаць 12=дванаццаць 13=трынаццаць 14=чатырнаццаць 15=пятнаццаць 16=шаснаццаць 17=семнаццаць 18=васемнаццаць 19=дзевятнаццаць 20=дваццаць 30=трыццаць 40=сорак 50=пяцьдзясят 60=шэсцьдзясят 70=семдзесят 80=восемдзесят 90=дзевяноста 100=сто 200=дзвесце 300=трыста");
        ALL.put("be", w);

        w = new W();
        w.not = a("nie bez");
        w.stop = a("stop zatrzym* przestań dość wystarczy cicho wyłącz* cisza");
        w.snooze = a("odłóż odłoż* odkładaj później drzemk* przełóż potem");
        w.value = a("cukier cukru ile wartość glukoz*");
        w.helpOne = a("pomóż* pomoc* pomocy zawołaj* ratuj* ratunku");
        w.helpTwo = a("źle słabo niedobrze");
        w.helpMe = a("mi czuję* zrobiło bardzo jest");
        w.min = a("min minut*");
        w.hour = a("godzin* godz");
        w.half = a("pół");
        w.halfHour = a("półgodziny");
        w.oneHalf = a("półtorej półtora");
        w.quarter = a("kwadrans*");
        w.andHalf = a("pół");
        w.fill = a("na jeszcze za i z proszę nika o");
        w.record = a("zapisz* zapisa* zanotuj* dodaj");
        w.night = a("noc nocy nocą");
        w.low = a("nisk* hipo*");
        w.mean = a("średni*");
        w.week = a("tydzień tygodni*");
        w.range = a("norm* zakres*");
        w.insulin = a("insulin* zastrzyk*");
        w.lng = a("dług* bazaln* bazow*");
        w.carbs = a("węglowodan*");
        w.grams = a("gram* g");
        w.ate = a("zjadł* jadł* wypił*");
        w.meal = a("śniadan* obiad* kolacj* przekąsk* jedzenie");
        w.move = a("spacer* chodził* biegał* bieg trening* ćwicz* sport* ruch* jeździł* pływał*");
        w.meds = a("lek leki leków tabletk*");
        w.finger = a("glukometr* pomiar* palc* palec");
        w.sensor = a("czujnik* sensor*");
        w.units = a("jednost* jedn");
        nums(w, "0=zero 1=jeden,jedna,jedną,jedno 2=dwa,dwie,dwóch 3=trzy,trzech 4=cztery,czterech 5=pięć,pięciu 6=sześć,sześciu 7=siedem,siedmiu 8=osiem,ośmiu 9=dziewięć,dziewięciu 10=dziesięć,dziesięciu 11=jedenaście 12=dwanaście 13=trzynaście 14=czternaście 15=piętnaście,piętnastu 16=szesnaście 17=siedemnaście 18=osiemnaście 19=dziewiętnaście 20=dwadzieścia,dwudziestu 30=trzydzieści,trzydziestu 40=czterdzieści 50=pięćdziesiąt 60=sześćdziesiąt 70=siedemdziesiąt 80=osiemdziesiąt 90=dziewięćdziesiąt 100=sto 200=dwieście 300=trzysta");
        ALL.put("pl", w);

        w = new W();
        w.not = a("not dont don't never without");
        w.stop = a("stop enough quiet silence silent off shut");
        w.snooze = a("snooze* later postpone* delay*");
        w.value = a("glucose sugar value much number");
        w.helpOne = a("help");
        w.helpTwo = a("bad unwell ill sick");
        w.helpMe = a("feel feeling i im i'm very");
        w.min = a("min mins minute minutes");
        w.hour = a("hour hours");
        w.half = a("half");
        w.halfHour = new String[0];
        w.oneHalf = new String[0];
        w.quarter = a("quarter");
        w.andHalf = a("half");
        w.fill = a("for in another more a an and of please nika the");
        w.record = a("record write note log add save");
        w.night = a("night overnight");
        w.low = a("low lows hypo*");
        w.mean = a("average mean");
        w.week = a("week weekly");
        w.range = a("range target");
        w.insulin = a("insulin injected bolus");
        w.lng = a("long basal");
        w.carbs = a("carb* carbohydrate*");
        w.grams = a("gram* g");
        w.ate = a("ate eaten had drank");
        w.meal = a("breakfast lunch dinner supper snack meal food");
        w.move = a("walk* ran running run train* exercis* workout sport* cycl* swam swimming");
        w.meds = a("medicine* medication* pill* tablet*");
        w.finger = a("meter fingerstick finger");
        w.sensor = a("sensor*");
        w.units = a("unit*");
        nums(w, "0=zero 1=one 2=two 3=three 4=four 5=five 6=six 7=seven 8=eight 9=nine 10=ten 11=eleven 12=twelve 13=thirteen 14=fourteen 15=fifteen 16=sixteen 17=seventeen 18=eighteen 19=nineteen 20=twenty 30=thirty 40=forty 50=fifty 60=sixty 70=seventy 80=eighty 90=ninety 100=hundred");
        ALL.put("en", w);

        w = new W();
        w.not = a("nicht kein* nie ohne");
        w.stop = a("stop stopp stoppen anhalten aufhören aus ausschalten ruhe still leise genug beenden");
        w.snooze = a("später pausier* pause schlummer* verschieb* schlummern");
        w.value = a("zucker zuckerwert wert wieviel viel glukose");
        w.helpOne = a("hilfe hilf helfen");
        w.helpTwo = a("schlecht unwohl übel");
        w.helpMe = a("mir fühle geht sehr ist");
        w.min = a("min minute minuten");
        w.hour = a("stunde stunden std");
        w.half = a("halbe halben halb");
        w.halfHour = new String[0];
        w.oneHalf = a("anderthalb eineinhalb");
        w.quarter = a("viertelstunde viertel");
        w.andHalf = a("halb");
        w.fill = a("für in um noch und bitte nika eine auf");
        w.record = a("notier* schreib* trag* eintrag* speicher*");
        w.night = a("nacht nachts");
        w.low = a("niedrig* unterzucker* hypo*");
        w.mean = a("durchschnitt* mittel*");
        w.week = a("woche*");
        w.range = a("zielbereich* bereich* norm*");
        w.insulin = a("insulin* gespritzt");
        w.lng = a("lang* basal*");
        w.carbs = a("kohlenhydrat* kh");
        w.grams = a("gramm g");
        w.ate = a("gegessen aß getrunken");
        w.meal = a("frühstück* mittagessen abendessen snack* essen");
        w.move = a("spazier* gelaufen laufen gejoggt training trainiert sport* bewegung* geschwommen gegangen");
        w.meds = a("medikament* tablette* medizin");
        w.finger = a("messgerät* blutzuckermess* finger*");
        w.sensor = a("sensor*");
        w.units = a("einheit*");
        nums(w, "0=null 1=ein,eins,eine,einen,einer 2=zwei 3=drei 4=vier 5=fünf 6=sechs 7=sieben 8=acht 9=neun 10=zehn 11=elf 12=zwölf 13=dreizehn 14=vierzehn 15=fünfzehn 16=sechzehn 17=siebzehn 18=achtzehn 19=neunzehn 20=zwanzig 30=dreißig,dreissig 40=vierzig 50=fünfzig 60=sechzig 70=siebzig 80=achtzig 90=neunzig 100=hundert,einhundert");
        String[] one = {"", "ein", "zwei", "drei", "vier", "fünf", "sechs", "sieben", "acht", "neun"}, ten = {"", "", "zwanzig", "dreißig", "vierzig", "fünfzig", "sechzig", "siebzig", "achtzig", "neunzig"};
        for (int t = 2; t < 10; t++) for (int o = 1; o < 10; o++) w.num.put(norm(one[o] + "und" + ten[t]), t * 10 + o);
        ALL.put("de", w);
    }

    private static W w(String lang) {
        W w = ALL.get(lang);
        return w == null ? ALL.get("en") : w;
    }

    /** Малі літери, без розділових знаків; дробові числа зберігаються як 6.5. */
    static String norm(String s) {
        if (s == null) return "";
        s = s.toLowerCase(Locale.ROOT).replace('ё', 'е').replaceAll("['’ʼ`´]", "");
        s = s.replaceAll("(\\d)\\s*[.,]\\s*(\\d)", "$1\u0001$2");
        s = s.replaceAll("[^\\p{L}\\p{N}\u0001]+", " ").replace('\u0001', '.');
        s = s.replaceAll("(\\d)(\\p{L})", "$1 $2").replaceAll("(\\p{L})(\\d)", "$1 $2");
        return s.trim().replaceAll("\\s+", " ");
    }

    private static boolean is(String[] list, String t) {
        for (String x : list) if (x.endsWith("*") ? t.startsWith(x.substring(0, x.length() - 1)) : x.equals(t)) return true;
        return false;
    }

    private static boolean any(String[] list, List<String> t) {
        for (String x : t) if (is(list, x)) return true;
        return false;
    }

    /** Чи є слово зі списку, перед яким (у німецькій і після) немає заперечення. */
    private static boolean said(W w, String[] list, List<String> t, boolean de) {
        for (int i = 0; i < t.size(); i++) {
            if (!is(list, t.get(i))) continue;
            boolean no = false;
            for (int k = Math.max(0, i - 2); k < i; k++) no |= is(w.not, t.get(k));
            if (de) for (int k = i + 1; k <= Math.min(t.size() - 1, i + 2); k++) no |= is(w.not, t.get(k));
            if (!no) return true;
        }
        return false;
    }

    private static boolean has(String text, String phrase) {
        String p = norm(phrase);
        return !p.isEmpty() && (" " + text + " ").contains(" " + p + " ");
    }

    /** Прибрати фрази, які каже сама Ніка або скрінрідер, читаючи вікно. */
    static String without(String text, String[] own) {
        String s = " " + norm(text) + " ";
        if (own != null) for (String o : own) {
            String p = norm(o);
            if (!p.isEmpty()) while (s.contains(" " + p + " ")) s = s.replace(" " + p + " ", " ");
        }
        return s.trim();
    }

    /** Команда під час тривоги. own — власні фрази Ніки; myStop і mySnooze — «Мої слова». */
    static Res alarm(String lang, String text, String[] own, String[] myStop, String[] mySnooze) {
        W w = w(lang);
        String s = without(text, own);
        if (s.isEmpty()) return new Res(NONE);
        List<String> t = Arrays.asList(s.split(" "));
        boolean de = lang.equals("de");
        if (said(w, w.helpOne, t, de) || said(w, w.helpTwo, t, de) && any(w.helpMe, t)) return new Res(HELP);
        boolean later = said(w, w.snooze, t, de), stop = said(w, w.stop, t, de);
        if (mySnooze != null) for (String p : mySnooze) later |= has(s, p);
        if (myStop != null) for (String p : myStop) stop |= has(s, p);
        if (later) {
            Res r = new Res(SNOOZE);
            r.minutes = minutes(w, t);
            return r;
        }
        if (stop) return new Res(STOP);
        // Лише число (з одиницею або без): відкласти на стільки.
        int m = minutes(w, t);
        if (m > 0 && onlyTime(w, t)) {
            Res r = new Res(SNOOZE);
            r.minutes = m;
            return r;
        }
        if (said(w, w.value, t, de)) return new Res(VALUE);
        return new Res(NONE);
    }

    private static boolean onlyTime(W w, List<String> t) {
        for (String x : t) {
            if (x.matches("\\d+")) continue;
            if (w.num.containsKey(x) || is(w.min, x) || is(w.hour, x) || is(w.half, x) || is(w.halfHour, x) || is(w.oneHalf, x)
                    || is(w.quarter, x) || is(w.andHalf, x) || is(w.fill, x)) continue;
            return false;
        }
        return true;
    }

    /** Число з місця i: [значення, скільки слів], або null. */
    private static double[] number(W w, List<String> t, int i) {
        String x = t.get(i);
        if (x.matches("\\d+(\\.\\d+)?")) return new double[]{Double.parseDouble(x), 1};
        int sum = 0, n = 0, prev = 1000;
        while (i + n < t.size()) {
            Integer v = w.num.get(t.get(i + n));
            if (v == null) break;
            int size = v >= 100 ? 100 : v >= 20 ? 10 : 1;
            if (n > 0 && v == 100 && sum < 10 && sum > 0) sum *= 100;
            else {
                if (n > 0 && (size >= prev || prev == 1)) break;
                sum += v;
            }
            prev = size;
            n++;
        }
        return n == 0 ? null : new double[]{sum, n};
    }

    /** Тривалість у хвилинах, або -1. Число без одиниці — хвилини. */
    private static int minutes(W w, List<String> t) {
        double total = 0, bare = -1;
        boolean unit = false;
        for (int i = 0; i < t.size(); i++) {
            String x = t.get(i);
            if (is(w.halfHour, x)) {
                total += 30;
                unit = true;
                continue;
            }
            if (is(w.oneHalf, x) && i + 1 < t.size() && is(w.hour, t.get(i + 1))) {
                total += 90;
                unit = true;
                i++;
                continue;
            }
            if (is(w.quarter, x)) {
                total += 15;
                unit = true;
                while (i + 1 < t.size() && (is(w.hour, t.get(i + 1)) || is(w.fill, t.get(i + 1)))) i++;
                continue;
            }
            if (is(w.half, x)) {
                int k = i + 1;
                while (k < t.size() && is(w.fill, t.get(k))) k++;
                if (k < t.size() && is(w.hour, t.get(k))) {
                    total += 30;
                    unit = true;
                    i = k;
                } else if (unit && is(w.andHalf, x)) {
                    total += 30;
                }
                continue;
            }
            // Німецьке «eine» перед «halbe» чи «Stunde»: слово-число, яке є і артиклем.
            double[] n = number(w, t, i);
            if (n != null) {
                int k = i + (int) n[1];
                if (k < t.size() && is(w.half, t.get(k)) && k + 1 < t.size() && is(w.hour, t.get(k + 1))) {
                    total += 30;
                    unit = true;
                    i = k + 1;
                } else if (k < t.size() && is(w.hour, t.get(k))) {
                    total += n[0] * 60;
                    unit = true;
                    i = k;
                } else if (k < t.size() && is(w.min, t.get(k))) {
                    total += n[0];
                    unit = true;
                    i = k;
                } else {
                    // «дві з половиною години»
                    int q = k;
                    while (q < t.size() && is(w.fill, t.get(q))) q++;
                    if (q < t.size() && is(w.andHalf, t.get(q)) && q + 1 < t.size() && is(w.hour, t.get(q + 1))) {
                        total += n[0] * 60 + 30;
                        unit = true;
                        i = q + 1;
                    } else {
                        if (n[0] == Math.rint(n[0])) bare = n[0];
                        i = k - 1;
                    }
                }
                continue;
            }
            if (is(w.hour, x)) {
                total += 60;
                unit = true;
            } else if (is(w.min, x)) {
                unit = unit || false;
            }
        }
        double r = unit ? total : bare;
        return r > 0 && r < 100000 ? (int) Math.round(r) : -1;
    }

    static int minutes(String lang, String text) {
        String s = norm(text);
        return s.isEmpty() ? -1 : minutes(w(lang), Arrays.asList(s.split(" ")));
    }

    /** Перше число у фразі («шість і вісім» не розбираємо), або NaN. */
    static double number(String lang, String text) {
        String s = norm(text);
        if (s.isEmpty()) return Double.NaN;
        W w = w(lang);
        List<String> t = Arrays.asList(s.split(" "));
        for (int i = 0; i < t.size(); i++) {
            double[] n = number(w, t, i);
            if (n == null) continue;
            int q = i + (int) n[1];
            // «шість кома вісім», «six point eight»
            if (q + 1 < t.size() && t.get(q).matches("кома|запятая|коска|przecinek|point|komma|і|и|i")) {
                double[] f = number(w, t, q + 1);
                if (f != null && f[0] < 10 && n[0] == Math.rint(n[0])) return n[0] + f[0] / 10;
            }
            while (q < t.size() && is(w.fill, t.get(q))) q++;
            if (q < t.size() && is(w.andHalf, t.get(q))) return n[0] + 0.5;
            return n[0];
        }
        return Double.NaN;
    }

    static int question(String lang, String text) {
        W w = w(lang);
        String s = norm(text);
        if (s.isEmpty()) return Q_NONE;
        List<String> t = Arrays.asList(s.split(" "));
        if (is(w.record, t.get(0)) || t.size() > 1 && is(w.record, t.get(1)) && is(w.fill, t.get(0))) return Q_EVENT;
        boolean week = any(w.week, t);
        if (any(w.night, t)) return Q_NIGHT;
        if (any(w.mean, t)) return week ? Q_MEAN_WEEK : Q_MEAN_DAY;
        if (any(w.range, t)) return week ? Q_RANGE_WEEK : Q_RANGE_DAY;
        if (any(w.low, t)) return Q_LOW;
        if (any(w.value, t)) return Q_NOW;
        return Q_NONE;
    }

    /** Подія щоденника зі сказаного; foods — «назва» → грами. Повертає null, якщо сказано порожнє. */
    static Event event(String lang, String text, Map<String, Double> foods) {
        W w = w(lang);
        String s = norm(text);
        if (s.isEmpty()) return null;
        List<String> t = new ArrayList<>(Arrays.asList(s.split(" ")));
        String shown = text.trim();
        if (is(w.record, t.get(0))) {
            t.remove(0);
            int sp = shown.indexOf(' ');
            shown = sp < 0 ? "" : shown.substring(sp + 1).trim();
        }
        if (t.isEmpty()) return null;
        String rest = String.join(" ", t);
        if (foods != null) for (Map.Entry<String, Double> f : foods.entrySet()) if (has(rest, f.getKey())) {
            Event e = new Event(0, Event.CARBS, f.getValue(), f.getKey());
            e.favorite = true;
            return e;
        }
        double n = number(lang, rest);
        if (any(w.insulin, t) || any(w.units, t) && !Double.isNaN(n)) return new Event(0, any(w.lng, t) ? Event.LONG : Event.SHORT, n, "");
        boolean ate = any(w.ate, t) || any(w.meal, t);
        if (any(w.carbs, t) || ate && any(w.grams, t) && !Double.isNaN(n)) return new Event(0, Event.CARBS, n, any(w.carbs, t) ? "" : words(w, t));
        if (any(w.meds, t)) return new Event(0, Event.MEDS, Double.NaN, shown);
        if (any(w.move, t)) return new Event(0, Event.MOVE, orNaN(minutes(w, t)), shown);
        if (any(w.sensor, t)) return new Event(0, Event.SENSOR, Double.NaN, shown);
        if (any(w.finger, t) && !Double.isNaN(n)) return new Event(0, Event.FINGER, n, "");
        if (ate) return new Event(0, Event.FOOD, Double.NaN, words(w, t).isEmpty() ? shown : words(w, t));
        return new Event(0, Event.NOTE, Double.NaN, shown);
    }

    private static double orNaN(int m) {
        return m < 0 ? Double.NaN : m;
    }

    /** Назва страви: без дієслова, чисел і «грамів». */
    private static String words(W w, List<String> t) {
        StringBuilder b = new StringBuilder();
        for (String x : t) {
            if (is(w.ate, x) || is(w.grams, x) || x.matches("\\d+(\\.\\d+)?") || w.num.containsKey(x)) continue;
            if (b.length() == 0 && is(w.fill, x)) continue;
            b.append(b.length() > 0 ? " " : "").append(x);
        }
        return b.toString();
    }

    static Set<String> langs() {
        return new HashSet<>(ALL.keySet());
    }
}
