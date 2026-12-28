package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.provider.Settings;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.LongConsumer;

/** Версія 8: нові сторінки налаштувань. */
final class Pages {
    private final PageActivity a;
    private final Ui ui;

    Pages(PageActivity a, Ui ui) {
        this.a = a;
        this.ui = ui;
    }

    private String t(String k, Object... x) {
        return L.t(a, k, x);
    }

    private void open(String page) {
        a.startActivity(new Intent(a, PageActivity.class).putExtra("page", page));
    }

    private String[] minutes(String[] v, String zero) {
        return ui.minuteNames(v, zero);
    }

    private void say(String s) {
        ui.toast(s);
        Speaker.get(a).speak(s, null);
    }

    static void openJuggluco(Activity a, Ui ui) {
        Intent i = a.getPackageManager().getLaunchIntentForPackage("tk.glucodata");
        if (i != null) a.startActivity(i);
        else ui.alert("Juggluco", L.t(a, "h_no_jug"));
    }

    // ---------- Калібрування ----------

    void cal() {
        ownerChoice(a, ui, () -> Ui.restart(a, "cal_owner"));
        ui.button(t("h_open_jug"), () -> openJuggluco(a, ui));
        if (!Cal.nika(a)) {
            ui.text(t("cal_off_text"));
            if (ui.rec == null) return;
        }
        Reading r = Core.last(a);
        String note = Prefs.s(a, "st_cal_note", "");
        if (!note.isEmpty()) ui.text(note);
        if (Cal.hold(a)) {
            ui.button(t("cal_same_yes"), () -> { Cal.same(a, true); Ui.restart(a, "cal_enter"); });
            ui.button(t("cal_new"), () -> { Cal.same(a, false); Ui.restart(a, "cal_enter"); });
        } else if (!note.isEmpty()) ui.button(t("ok"), () -> { Cal.clearNote(a); Ui.restart(a, null); });

        TextView big = ui.text(r == null ? t("no_data_yet") : t("cal_now", Fmt.value(a, r.raw), Fmt.value(a, CalLogic.apply(r.raw, Cal.offset(a, System.currentTimeMillis())))));
        Style.text(big, 26);
        long ct = Prefs.l(a, "st_cal_time", 0);
        ui.text(Cal.has(a) ? t("cal_active", Fmt.signed(a, Prefs.f(a, "st_cal_b", 0f)), Fmt.dateTime(ct)) : t("cal_none"));
        ui.text(Cal.why(a, Cal.check(a)));

        final EditText e = ui.number(t("cal_enter", Fmt.unitL(a)), "");
        e.setTag("cal_enter");
        ui.button(t("dictate"), R.drawable.ic_mic, () -> dictate(s -> {
            double v = Cmd.number(L.code(a), s);
            if (Double.isNaN(v)) say(t("vc_miss"));
            else e.setText(Events.num(a, v));
        }));
        ui.button(t("cal_go"), R.drawable.ic_drop, () -> enter(Fmt.input(a, e.getText().toString()), Double.NaN));
        if (Cal.has(a)) ui.button(t("cal_cancel"), () -> Ui.show(new AlertDialog.Builder(a).setTitle(t("cal_cancel") + "?")
                .setPositiveButton(t("yes"), (d, w) -> { Cal.cancel(a); Ui.restart(a, "cal_enter"); }).setNegativeButton(t("no"), null), null));

        ui.section("c_sensor", t("cal_sensor"), R.drawable.ic_drop, false);
        long st = Cal.sensorStart(a);
        ui.text(st == 0 ? t("cal_start_unknown") : t("cal_start", Fmt.dateTime(st)));
        ui.button(t("cal_new"), () -> Ui.show(new AlertDialog.Builder(a).setTitle(t("cal_new")).setMessage(t("cal_new_text"))
                .setPositiveButton(t("yes"), (d, w) -> { Cal.sensorNew(a, System.currentTimeMillis()); Ui.restart(a, "cal_enter"); }).setNegativeButton(t("no"), null), null));
        ui.button(t("cal_start_edit"), () -> pickTime(st == 0 ? System.currentTimeMillis() : st, x -> {
            Prefs.put(a, "st_cal_start", Math.min(x, System.currentTimeMillis()));
            Ui.restart(a, t("cal_start_edit"));
        }));

        ui.section("c_list", t("cal_list"), R.drawable.ic_book, false);
        List<Event> l = Events.all(a);
        int n = 0;
        for (int i = l.size() - 1; i >= 0 && n < 50; i--) if (l.get(i).kind.equals(Event.FINGER)) {
            ui.text(Fmt.dateTime(l.get(i).time) + ", " + Events.words(a, l.get(i)));
            n++;
        }
        if (n == 0) ui.text(t("j_empty"));
        ui.section("c_help", t("cal_memo"), R.drawable.ic_help, false);
        ui.text(t("cal_memo_text"));
    }

    /** Вибір, хто калібрує; «Ніка» — лише після підтвердження про Juggluco. */
    static void ownerChoice(Activity a, Ui ui, Runnable after) {
        String[] v = {"none", "nika", "jug"}, n = {L.t(a, "cal_o_none"), L.t(a, "cal_o_nika"), L.t(a, "cal_o_jug")};
        final String was = Prefs.s(a, "cal_owner", "none");
        final Button[] b = new Button[1];
        b[0] = ui.choice("cal_owner", L.t(a, "cal_owner"), n, v, "none", () -> {
            String now = Prefs.s(a, "cal_owner", "none");
            if (!now.equals("nika") || was.equals("nika")) {
                Cal.refreshLast(a);
                after.run();
                return;
            }
            // Поки людина не підтвердила, діє старий вибір.
            Prefs.put(a, "cal_owner", was);
            Speaker.get(a).speak(L.t(a, "cal_twice"), null);
            AlertDialog d = new AlertDialog.Builder(a).setTitle(L.t(a, "cal_o_nika")).setMessage(L.t(a, "cal_twice"))
                    .setPositiveButton(L.t(a, "cal_twice_ok"), (x, w) -> {
                        Prefs.put(a, "cal_owner", "nika");
                        Diary.log(a, "Калібрує Ніка: людина підтвердила, що в Juggluco вимкнено");
                        String al = Alarms.owner(a);
                        if (!al.equals("nika")) new AlertDialog.Builder(a).setTitle(L.t(a, "al_off_title")).setMessage(L.t(a, "own_cal_warn"))
                                .setPositiveButton(L.t(a, "ok"), null).setOnDismissListener(y -> after.run()).show();
                        else after.run();
                    })
                    .setNegativeButton(L.t(a, "cancel"), null)
                    .setNeutralButton(L.t(a, "h_open_jug"), (x, w) -> openJuggluco(a, ui)).create();
            d.setOnDismissListener(x -> { if (!Cal.nika(a)) after.run(); });
            d.show();
        });
    }

    /** first — перший замір, якщо вже попросили другий. */
    private void enter(double meter, double first) {
        if (Double.isNaN(meter) || meter < 0.5 || meter > 40) {
            say(t("cal_bad_number"));
            return;
        }
        int m = CalLogic.meter(meter);
        if (m != CalLogic.METER_OK) {
            say(t(m == CalLogic.METER_LOW ? "cal_low" : "cal_high"));
            return;
        }
        int can = Cal.check(a);
        if (can != CalLogic.OK) {
            say(Cal.why(a, can));
            return;
        }
        if (!Double.isNaN(first)) {
            if (!CalLogic.agree(first, meter)) {
                say(t("cal_second_bad"));
                return;
            }
            meter = (first + meter) / 2;
        }
        final double g = meter, s = CalLogic.median(Cal.points(a), System.currentTimeMillis());
        int j = CalLogic.judge(g, s);
        if (j == CalLogic.TOO_BIG) {
            Cal.note(a, g, s, Double.NaN);
            Diary.log(a, "Калібрування: різниця завелика, відмова");
            Speaker.get(a).speak(t("cal_too_big"), null);
            ui.alert(t("p_cal"), t("cal_too_big"));
            return;
        }
        if (j == CalLogic.SMALL) {
            ask(t("cal_small"), t("cal_anyway"), t("cal_no_need"), () -> confirm(g, s), () -> Cal.note(a, g, s, Double.NaN));
            return;
        }
        if (Double.isNaN(first)) {
            Speaker.get(a).speak(t("cal_second"), null);
            final EditText e = new EditText(a);
            e.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
            e.setHint(t("cal_enter", Fmt.unitL(a)));
            new AlertDialog.Builder(a).setTitle(t("p_cal")).setMessage(t("cal_second")).setView(e)
                    .setPositiveButton(t("next"), (d, w) -> enter(Fmt.input(a, e.getText().toString()), g)).setNegativeButton(t("cancel"), null).show();
            return;
        }
        confirm(g, s);
    }

    private void confirm(double g, double s) {
        double b = g - s;
        ask(t(b < 0 ? "cal_ask_minus" : "cal_ask", Fmt.value(a, g), Fmt.value(a, s), Fmt.value(a, Math.abs(b))), t("yes"), t("no"), () -> {
            Cal.set(a, g, s);
            say(t("cal_done", Fmt.signed(a, b)));
            Ui.restart(a, "cal_enter");
        }, null);
    }

    private void ask(String q, String yes, String no, Runnable y, Runnable n) {
        Speaker.get(a).speak(q, null);
        new AlertDialog.Builder(a).setTitle(t("p_cal")).setMessage(q).setPositiveButton(yes, (d, w) -> y.run())
                .setNegativeButton(no, (d, w) -> { if (n != null) n.run(); }).show();
    }

    private void pickTime(long at, LongConsumer cb) {
        Calendar k = Calendar.getInstance();
        k.setTimeInMillis(at);
        new DatePickerDialog(a, (v, y, m, d) -> {
            k.set(y, m, d);
            new TimePickerDialog(a, (v2, h, mi) -> {
                k.set(Calendar.HOUR_OF_DAY, h);
                k.set(Calendar.MINUTE, mi);
                k.set(Calendar.SECOND, 0);
                cb.accept(k.getTimeInMillis());
            }, k.get(Calendar.HOUR_OF_DAY), k.get(Calendar.MINUTE), true).show();
        }, k.get(Calendar.YEAR), k.get(Calendar.MONTH), k.get(Calendar.DAY_OF_MONTH)).show();
    }

    // ---------- Мікрофон ----------

    private void dictate(Consumer<String> cb) {
        dictate(a, 8, l -> {
            if (l.isEmpty()) say(t("vc_miss"));
            else cb.accept(l.get(0));
        });
    }

    static void dictate(Activity a, int sec, Consumer<List<String>> cb) {
        if (!AlarmVoice.mic(a)) {
            a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
            return;
        }
        if (!Ears.available(a)) {
            Speaker.get(a).speak(L.t(a, "vc_no_rec"), null);
            return;
        }
        Ears.once(a, sec, cb);
    }

    // ---------- Керування тривогою голосом ----------

    void voice() {
        ui.text(t("vc_intro"));
        ui.sw("al_voice", t("vc_on"), false, () -> {
            if (Prefs.b(a, "al_voice", false) && !AlarmVoice.mic(a)) a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 8);
            if (Prefs.b(a, "al_voice", false) && !Ears.available(a)) ui.alert(t("p_voice"), t("vc_no_rec"));
            Ears.learn(a);
        });
        if (Prefs.b(a, "al_voice", false) && !AlarmVoice.mic(a)) ui.button(t("vc_give_mic"), R.drawable.ic_mic, () -> a.requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 8));
        TextView res = ui.text("");
        ui.button(t("vc_try"), R.drawable.ic_mic, () -> {
            res.setText(t("listening"));
            dictate(a, Prefs.num(a, "al_voice_sec", 10), l -> {
                String s = l.isEmpty() ? t("vc_miss") : t("vc_heard", l.get(0)) + " " + t("vc_understood", AlarmVoice.explain(a, AlarmVoice.parse(a, null, l)));
                res.setText(s);
                Speaker.get(a).speak(s, null);
            });
        });
        String[] sec = {"3", "5", "10", "15", "20", "30"}, sn = new String[6];
        for (int i = 0; i < 6; i++) sn[i] = t("seconds", sec[i]);
        ui.choice("al_voice_sec", t("vc_sec"), sn, sec, "10", null);
        if (ui.all()) {
            ui.choice("al_voice_sec_night", t("vc_sec_night", Prefs.s(a, "al_night_from", "23:00"), Prefs.s(a, "al_night_to", "07:00")), sn, sec, "15", null);
            ui.choice("al_voice_tries", t("vc_tries"), new String[]{"1", "3", "5", t("vc_forever")}, new String[]{"1", "3", "5", "0"}, "3", null);
            ui.choice("al_voice_gap", t("vc_gap"), new String[]{sn[2], sn[4], sn[5]}, new String[]{"10", "20", "30"}, "20", null);
            ui.section("v_types", t("vc_types"), R.drawable.ic_bell, false);
            for (String y : Alarms.TYPES) ui.sw("al_" + y + "_voice", Alarms.title(a, y), true, null);
            ui.section("v_mine", t("vc_mine"), R.drawable.ic_mic, false);
            ui.field("al_voice_stop", t("vc_mine_stop"), "", InputType.TYPE_CLASS_TEXT, null);
            ui.field("al_voice_snooze", t("vc_mine_snooze"), "", InputType.TYPE_CLASS_TEXT, null);
        }
        ui.section("v_words", t("vc_words"), R.drawable.ic_help, false);
        ui.text(t("vc_words_text"));
        ui.end();
    }

    // ---------- Вібрація ----------

    void vib() {
        ui.text(t("vb_intro"));
        ui.choice("vib_value", t("vb_when"), new String[]{t("vb_off"), t("vb_demand"), t("vb_each"), t("vb_both")}, new String[]{"off", "demand", "each", "both"}, "off", null);
        ui.header(t("vb_try"));
        ui.button(t("st_low"), R.drawable.ic_vib, () -> Buzz.play(a, Buzz.pattern(-1, 0)));
        ui.button(t("st_ok"), R.drawable.ic_vib, () -> Buzz.play(a, Buzz.pattern(0, 0)));
        ui.button(t("st_high"), R.drawable.ic_vib, () -> Buzz.play(a, Buzz.pattern(1, 0)));
        ui.button(t("vb_down"), R.drawable.ic_vib, () -> Buzz.play(a, Buzz.pattern(0, -1)));
        ui.button(t("vb_up"), R.drawable.ic_vib, () -> Buzz.play(a, Buzz.pattern(0, 1)));
    }

    // ---------- Щоденник подій ----------

    /** Повторити сказане і зберегти після «Зберегти»; улюблена страва записується одразу. */
    static void saveSpoken(Activity a, String text, Consumer<String> say) {
        Event e = Cmd.event(L.code(a), text, Events.foods(a));
        if (e == null) {
            say.accept(L.t(a, "vc_miss"));
            return;
        }
        if (e.kind.equals(Event.FINGER) && Fmt.mg(a)) e.num /= Parse.MG;
        e.time = System.currentTimeMillis();
        if (!e.sane()) {
            say.accept(L.t(a, "ev_no_number", L.t(a, "ev_" + e.kind)));
            return;
        }
        if (e.favorite) {
            say.accept(Events.add(a, e) ? L.t(a, "ev_saved", Events.words(a, e)) : L.t(a, "error"));
            return;
        }
        confirmEvent(a, e, null, say, null);
    }

    static void confirmEvent(Activity a, Event e, String old, Consumer<String> say, Runnable after) {
        String q = Events.words(a, e) + ". " + L.t(a, "ev_save_q");
        Speaker.get(a).speak(q, null);
        new AlertDialog.Builder(a).setTitle(L.t(a, "p_events")).setMessage(q)
                .setPositiveButton(L.t(a, "save"), (d, w) -> {
                    boolean ok;
                    try {
                        ok = old == null ? Events.add(a, e) : Events.store(a).replace(old, e);
                    } catch (Exception x) {
                        ok = false;
                    }
                    say.accept(ok ? L.t(a, "ev_saved", Events.words(a, e)) : L.t(a, "error"));
                    if (after != null) after.run();
                })
                .setNegativeButton(L.t(a, "cancel"), null).show();
    }

    void events() {
        ui.button(t("ev_voice"), R.drawable.ic_mic, () -> dictate(s -> saveSpoken(a, s, x -> { say(x); Ui.restart(a, t("ev_voice")); })));
        ui.section("e_add", t("ev_add"), R.drawable.ic_book, true);
        for (String k : Event.KINDS) ui.button(t("ev_" + k), () -> a.startActivity(new Intent(a, PageActivity.class).putExtra("page", "event").putExtra("kind", k)));
        Map<String, Double> foods = Events.foods(a);
        ui.section("e_foods", t("ev_foods"), R.drawable.ic_book, false);
        for (Map.Entry<String, Double> f : foods.entrySet()) ui.button(f.getKey() + ", " + Events.num(a, f.getValue()) + " " + L.form(a, f.getValue(), "pl_gram"), () -> {
            Event e = new Event(System.currentTimeMillis(), Event.CARBS, f.getValue(), f.getKey());
            say(Events.add(a, e) ? t("ev_saved", Events.words(a, e)) : t("error"));
            Ui.restart(a, null);
        });
        ui.button(t("ev_foods_edit"), () -> open("foods"));
        ui.section("e_list", t("ev_list"), R.drawable.ic_book, true);
        List<Event> l = Events.all(a);
        Collections.reverse(l);
        int n = 0;
        for (Event e : l) {
            if (n++ >= 60) break;
            String after = n <= 20 ? Events.after(a, e) : null;
            ui.button(Fmt.dateTime(e.time) + ", " + Events.words(a, e) + (after == null ? "" : ". " + after),
                    () -> a.startActivity(new Intent(a, PageActivity.class).putExtra("page", "event").putExtra("line", e.line())));
        }
        if (l.isEmpty()) ui.text(t("j_empty"));
        ui.end();
        ui.text(t("ev_no_dose"));
    }

    void event() {
        String line = a.getIntent().getStringExtra("line");
        final Event old = line == null ? null : Event.parse(line);
        final String kind = old != null ? old.kind : a.getIntent().getStringExtra("kind") == null ? Event.NOTE : a.getIntent().getStringExtra("kind");
        ui.header(t("ev_" + kind));
        final long[] at = {old == null ? System.currentTimeMillis() : old.time};
        final boolean cal = old != null && old.text.startsWith("cal:");
        boolean num = Event.needsNumber(kind) || kind.equals(Event.MOVE);
        String lab = kind.equals(Event.FINGER) ? Fmt.unitL(a) : L.form(a, 5, kind.equals(Event.CARBS) ? "pl_gram" : kind.equals(Event.MOVE) ? "pl_min" : "pl_unit");
        final EditText n = num ? ui.number(lab, old == null || Double.isNaN(old.num) ? "" : kind.equals(Event.FINGER) ? Fmt.value(a, old.num) : Events.num(a, old.num)) : null;
        final EditText x = cal ? null : ui.input(t("ev_text"), old == null ? "" : old.text, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        final Button[] w = new Button[1];
        w[0] = ui.button(t("ev_time", Fmt.dateTime(at[0])), () -> pickTime(at[0], v -> {
            at[0] = Math.min(v, System.currentTimeMillis());
            w[0].setText(t("ev_time", Fmt.dateTime(at[0])));
            Ui.focus(w[0]);
        }));
        ui.button(t("save"), () -> {
            double v = Double.NaN;
            if (n != null && !n.getText().toString().trim().isEmpty()) {
                try { v = Double.parseDouble(n.getText().toString().trim().replace(',', '.')); } catch (Exception ignored) { }
                if (kind.equals(Event.FINGER) && Fmt.mg(a)) v /= Parse.MG;
            }
            Event e = new Event(at[0], kind, v, cal ? old.text : x.getText().toString().trim());
            if (!e.sane()) {
                say(t("ev_no_number", t("ev_" + kind)));
                return;
            }
            confirmEvent(a, e, old == null ? null : line, this::say, a::finish);
        });
        if (old != null) ui.button(t("delete"), () -> Ui.show(new AlertDialog.Builder(a).setTitle(t("delete") + "?").setMessage(Events.words(a, old))
                .setPositiveButton(t("delete"), (d, q) -> {
                    try {
                        Events.store(a).replace(line, null);
                        say(t("deleted"));
                    } catch (Exception e) {
                        say(t("error"));
                    }
                    a.finish();
                }).setNegativeButton(t("cancel"), null), null));
    }

    void foods() {
        ui.text(t("ev_foods_text"));
        final EditText n = ui.input(t("ev_food_name"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        final EditText g = ui.number(t("ev_carbs") + ", " + L.form(a, 5, "pl_gram"), "");
        ui.button(t("save"), () -> {
            double v = Double.NaN;
            try { v = Double.parseDouble(g.getText().toString().trim().replace(',', '.')); } catch (Exception ignored) { }
            String s = n.getText().toString().trim();
            if (s.isEmpty() || !(v > 0) || v > 1000) {
                say(t("ev_no_number", t("ev_carbs")));
                return;
            }
            Map<String, Double> m = Events.foods(a);
            m.put(s, v);
            Events.saveFoods(a, m);
            say(t("added", s));
            Ui.restart(a, null);
        });
        ui.header(t("ev_foods"));
        Map<String, Double> m = Events.foods(a);
        if (m.isEmpty()) ui.text(t("j_empty"));
        for (Map.Entry<String, Double> f : m.entrySet()) ui.button(t("ev_food_del", f.getKey(), Events.num(a, f.getValue())), () -> {
            Map<String, Double> x = new LinkedHashMap<>(Events.foods(a));
            x.remove(f.getKey());
            Events.saveFoods(a, x);
            say(t("deleted"));
            Ui.restart(a, null);
        });
    }

    // ---------- Нагадування ----------

    void remind() {
        if (Build.VERSION.SDK_INT >= 31 && !a.getSystemService(android.app.AlarmManager.class).canScheduleExactAlarms()) {
            ui.text(t("rm_exact_text"));
            ui.button(t("rm_exact"), () -> {
                try {
                    a.startActivity(new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, android.net.Uri.parse("package:" + a.getPackageName())));
                } catch (Exception e) {
                    a.startActivity(new Intent(Settings.ACTION_SETTINGS));
                }
            });
        }
        ui.button(t("rm_add"), R.drawable.ic_alarm, () -> open("reminder"));
        for (Remind.Item m : Remind.all(a)) ui.button(String.format(java.util.Locale.US, "%02d:%02d", m.hour, m.min) + ", " + m.name(a) + ", " + when(m) + (m.on ? "" : ", " + t("off")),
                () -> a.startActivity(new Intent(a, PageActivity.class).putExtra("page", "reminder").putExtra("id", m.id)));
        ui.sw("rm_after_low", t("rm_after_low"), false, null);
        ui.sw("morning_on", t("mr_on"), false, () -> Remind.morning(a));
        EditText e = ui.field("morning_time", t("mr_time"), "08:00", InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME, "08:00");
        e.setOnFocusChangeListener((v, has) -> { if (!has) Remind.morning(a); });
        ui.button(t("mr_hear"), R.drawable.ic_volume, () -> say(Ask.morning(a)));
    }

    private String when(Remind.Item m) {
        if (m.mode.equals(RemindLogic.ONCE)) return t("rm_once");
        if (m.mode.equals(RemindLogic.EVERY)) return t("rm_every", m.every);
        if ((m.days & 127) == 127) return t("rm_daily");
        StringBuilder b = new StringBuilder();
        String[] d = t("rm_week").split(",");
        for (int i = 0; i < 7; i++) if ((m.days >> i & 1) == 1) b.append(b.length() > 0 ? ", " : "").append(d[i]);
        return b.toString();
    }

    void reminder() {
        int id = a.getIntent().getIntExtra("id", 0);
        Remind.Item f = new Remind.Item();
        f.hour = 8;
        for (Remind.Item x : Remind.all(a)) if (x.id == id) f = x;
        final Remind.Item m = f;
        final Button[] b = new Button[4];
        String[] kn = new String[4];
        for (int i = 0; i < 4; i++) kn[i] = t("rm_" + Remind.KINDS[i]);
        b[0] = ui.button("", () -> Ui.show(new AlertDialog.Builder(a).setTitle(t("rm_kind")).setItems(kn, (d, w) -> {
            m.kind = Remind.KINDS[w];
            if (m.kind.equals("sensor") && m.id == 0) m.mode = RemindLogic.EVERY;
            fill(b, m);
        }), b[0]));
        final EditText text = ui.input(t("rm_text"), m.text, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        b[1] = ui.button("", () -> {
            TimePickerDialog d = new TimePickerDialog(a, (v, h, mi) -> {
                m.hour = h;
                m.min = mi;
                fill(b, m);
            }, m.hour, m.min, true);
            d.setOnDismissListener(x -> Ui.focus(b[1]));
            d.show();
        });
        b[2] = ui.button("", () -> {
            String[] n = {t("rm_once"), t("rm_daily"), t("rm_days"), t("rm_every", 7), t("rm_every", 10), t("rm_every", 14), t("rm_every", 15)};
            int[] ev = {0, 0, 0, 7, 10, 14, 15};
            Ui.show(new AlertDialog.Builder(a).setTitle(t("rm_repeat")).setItems(n, (d, w) -> {
                m.mode = w == 0 ? RemindLogic.ONCE : w < 3 ? RemindLogic.DAYS : RemindLogic.EVERY;
                if (w == 1) m.days = 127;
                if (w >= 3) m.every = ev[w];
                if (w == 2) days(m, () -> fill(b, m));
                fill(b, m);
            }), b[2]);
        });
        fill(b, m);
        ui.button(t("save"), () -> {
            m.text = text.getText().toString().trim();
            m.on = true;
            m.start = 0;
            if (m.mode.equals(RemindLogic.DAYS) && (m.days & 127) == 0) {
                say(t("rm_no_days"));
                return;
            }
            Remind.put(a, m);
            say(t("rm_saved", Fmt.dateTime(m.due)));
            a.finish();
        });
        if (m.id != 0) {
            if (m.on) ui.button(t("turn_off"), () -> { m.on = false; Remind.put(a, m); a.finish(); });
            ui.button(t("delete"), () -> { Remind.delete(a, m.id); say(t("deleted")); a.finish(); });
        }
    }

    private void fill(Button[] b, Remind.Item m) {
        b[0].setText(t("rm_kind") + ": " + t("rm_" + m.kind));
        b[1].setText(t("rm_time") + ": " + String.format(java.util.Locale.US, "%02d:%02d", m.hour, m.min));
        b[2].setText(t("rm_repeat") + ": " + when(m));
    }

    private void days(Remind.Item m, Runnable done) {
        String[] d = t("rm_week").split(",");
        boolean[] c = new boolean[7];
        for (int i = 0; i < 7; i++) c[i] = (m.days >> i & 1) == 1;
        new AlertDialog.Builder(a).setTitle(t("rm_days")).setMultiChoiceItems(d, c, (x, w, on) -> m.days = on ? m.days | 1 << w : m.days & ~(1 << w))
                .setPositiveButton(t("ok"), null).setOnDismissListener(x -> done.run()).show();
    }

    // ---------- Звіти ----------

    void report() {
        String[] v = {"1", "7", "14", "30", "90"}, n = new String[5];
        for (int i = 0; i < 5; i++) n[i] = Reports.period(a, Integer.parseInt(v[i]));
        ui.choice("rp_period", t("rp_span"), n, v, "7", () -> Ui.restart(a, "rp_period"));
        final int d = Prefs.num(a, "rp_period", 7);
        ui.button(t("rp_text"), R.drawable.ic_send, () -> {
            try {
                Ui.share(a, Reports.txt(a, d), "text/plain");
            } catch (Exception e) {
                ui.alert(t("error"), e.toString());
            }
        });
        ui.button(t("rp_pdf"), R.drawable.ic_send, () -> {
            try {
                Ui.share(a, Reports.pdf(a, d), "application/pdf");
            } catch (Exception e) {
                ui.alert(t("error"), e.toString());
            }
        });
        if (ui.rec != null) return;
        final TextView w = ui.text(t("searching"));
        // 90 днів — це багато рядків: рахуємо у фоні.
        new Thread(() -> {
            final List<String> l;
            try {
                l = Reports.lines(a, d);
            } catch (Exception e) {
                Diary.log(a, "Звіт: " + e);
                a.runOnUiThread(() -> w.setText(t("error")));
                return;
            }
            a.runOnUiThread(() -> {
                w.setVisibility(android.view.View.GONE);
                for (String s : l) ui.text(s);
            });
        }).start();
    }

    // ---------- Рідні ----------

    void family() {
        ui.text(t("fam_intro"));
        ui.button(t("p_forward"), R.drawable.ic_send, () -> open("forward"));
        if (!Family.ready(a)) ui.text(t("fam_none"));
        ui.button(t("help_me"), R.drawable.ic_sos, () -> a.startActivity(new Intent(a, HelpActivity.class)));
        String last = Prefs.s(a, "st_fam_last", "");
        if (!last.isEmpty()) ui.text(t("fam_last", last));
        ui.section("f_esc", t("fam_esc"), R.drawable.ic_people, true);
        ui.text(t("fam_esc_text"));
        if (Alarms.owner(a).equals("jug")) ui.text(t("fam_esc_jug"));
        String[] m = {"5", "10", "15"};
        for (String y : new String[]{"ulow", "low"}) {
            ui.sw("esc_" + y + "_on", Alarms.title(a, y), false, () -> { if (!Family.ready(a)) ui.alert(t("p_family"), t("fam_none")); });
            ui.choice("esc_" + y + "_min", t("fam_after", Alarms.title(a, y)), minutes(m, ""), m, "10", null);
        }
        ui.sw("esc_loc", t("fam_loc"), false, () -> {
            if (!Prefs.b(a, "esc_loc", false)) return;
            if (a.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
                a.requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 9);
            else backLocation();
        });
        if (Build.VERSION.SDK_INT >= 29 && Prefs.b(a, "esc_loc", false) && a.checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED)
            ui.button(t("fam_loc_always"), this::backLocation);
        ui.sw("esc_call", t("fam_call"), false, () -> {
            if (Prefs.b(a, "esc_call", false) && a.checkSelfPermission(Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED)
                a.requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, 10);
        });
        final EditText num = ui.input(t("fam_call_num"), Prefs.s(a, "esc_call_num", ""), InputType.TYPE_CLASS_PHONE);
        ui.button(t("save"), () -> {
            String s = num.getText().toString().trim();
            if (!s.isEmpty() && Family.emergency(a, s)) {
                say(t("fam_no_emergency"));
                return;
            }
            Prefs.put(a, "esc_call_num", s);
            say(t("saved"));
        });
        ui.end();
    }

    void backLocation() {
        if (Build.VERSION.SDK_INT < 29 || a.checkSelfPermission(Manifest.permission.ACCESS_BACKGROUND_LOCATION) == PackageManager.PERMISSION_GRANTED) return;
        new AlertDialog.Builder(a).setTitle(t("fam_loc")).setMessage(t("fam_loc_text"))
                .setPositiveButton(t("next"), (d, w) -> a.requestPermissions(new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION}, 11))
                .setNegativeButton(t("cancel"), null).show();
    }

    // ---------- Вигляд і зір ----------

    void look() {
        // Зразок: будується заново після кожної зміни.
        LinearLayout s = new LinearLayout(a);
        s.setOrientation(LinearLayout.VERTICAL);
        int p = ui.dp(14);
        s.setPadding(p, p, p, p);
        MainActivity.paint(a, s, 0);
        TextView n = new TextView(a), w = new TextView(a);
        n.setText(Fmt.value(a, 6.8) + " " + Trend.arrow(Trend.UP45));
        Style.digits(n, 56);
        n.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        w.setText(t("lk_sample"));
        Style.text(w, 19);
        int c = Style.black(a) ? Style.fg(a) : 0xFFFFFFFF;
        n.setTextColor(c);
        w.setTextColor(c);
        FlowRow fr = new FlowRow(a);
        fr.addView(n);
        s.addView(fr);
        s.addView(w);
        ui.add(s);
        String[] v = {"100", "125", "150", "200"}, vn = {"100%", "125%", "150%", "200%"};
        choice("lk_text", v, vn, "100");
        choice("lk_digits", v, vn, "100");
        choice("lk_btn", v, vn, "100");
        choice("lk_icon", v, vn, "100");
        choice("lk_theme", new String[]{"sys", "light", "dark", "by", "bw"}, new String[]{t("lk_t_sys"), t("lk_t_light"), t("lk_t_dark"), t("lk_t_by"), t("lk_t_bw")}, "sys");
        for (String k : new String[]{"lk_bold", "lk_border", "lk_cb", "lk_noanim"}) ui.sw(k, t(k), false, () -> redraw(k));
        choice("lk_line", new String[]{"100", "150", "200"}, new String[]{"100%", "150%", "200%"}, "100");
        ui.button(t("big_title"), R.drawable.ic_full, () -> a.startActivity(new Intent(a, BigActivity.class)));
        ui.choice("ui_mode", t("ui_mode"), new String[]{t("ui_simple"), t("ui_full")}, new String[]{"simple", "full"}, "full", () -> redraw("ui_mode"));
    }

    private void choice(String k, String[] v, String[] n, String def) {
        ui.choice(k, t(k), n, v, def, () -> redraw(k));
    }

    private void redraw(String k) {
        GlucoseWidget.updateAll(a);
        Ui.restart(a, k);
    }

    // ---------- Пошук ----------

    static final String[] ALL = {"cal", "alarms", "quiet", "voice", "speech", "vib", "events", "remind", "report", "family", "forward", "notif", "widgets", "look", "lang", "update", "diag", "help"};

    void search() {
        final EditText e = ui.input(t("sr_field"), "", InputType.TYPE_CLASS_TEXT);
        final TextView count = ui.text("");
        final LinearLayout out = new LinearLayout(a);
        out.setOrientation(LinearLayout.VERTICAL);
        ui.add(out);
        final List<Ui.Hit> all = new ArrayList<>();
        ui.root.post(() -> {
            for (String p : ALL) {
                try {
                    Ui x = new Ui(a);
                    x.rec = all;
                    x.page = p;
                    a.fill(p, x);
                } catch (Exception ex) {
                    Diary.log(a, "Пошук: " + p + " " + ex);
                }
            }
            find(e.getText().toString(), all, out, count);
        });
        e.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(android.text.Editable s) { find(s.toString(), all, out, count); }
        });
    }

    private void find(String q, List<Ui.Hit> all, LinearLayout out, TextView count) {
        out.removeAllViews();
        String[] w = Cmd.norm(q).split(" ");
        if (Cmd.norm(q).length() < 2) {
            count.setText("");
            return;
        }
        int n = 0;
        for (Ui.Hit h : all) {
            String s = Cmd.norm(h.label + " " + h.part + " " + PageActivity.name(a, h.page));
            boolean ok = true;
            for (String x : w) ok &= s.contains(x);
            if (!ok || ++n > 40) continue;
            Button b = new Button(a);
            Style.button(b, 17);
            b.setGravity(android.view.Gravity.START | android.view.Gravity.CENTER_VERTICAL);
            b.setText(h.label + " (" + (h.part.isEmpty() ? "" : h.part.replaceAll(": [^:]*$", "") + ", ") + PageActivity.name(a, h.page) + ")");
            b.setOnClickListener(v -> {
                if (!h.section.isEmpty()) Prefs.put(a, h.section, true);
                a.startActivity(new Intent(a, PageActivity.class).putExtra("page", h.page).putExtra("focus", h.key).putExtra("all", true));
            });
            out.addView(b);
        }
        count.setText(t("sr_count", n));
    }
}
