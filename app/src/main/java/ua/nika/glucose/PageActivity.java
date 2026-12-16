package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** The pages of the settings, the diagnostics and the help. Version 5: languages and sections. */
public class PageActivity extends Activity {
    private Ui ui;
    private TextView report;
    private final Button[] melodyButtons = new Button[Alarms.TYPES.length];

    private String t(String key, Object... args) {
        return L.t(this, key, args);
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        String p = getIntent().getStringExtra("page");
        if (p == null) p = "speech";
        switch (p) {
            case "quiet": quiet(); break;
            case "alarms": alarms(); break;
            case "forward": forward(); break;
            case "notif": notif(); break;
            case "widgets": widgets(); break;
            case "lang": lang(); break;
            case "update": update(); break;
            case "diag": diag(); break;
            case "diary": diary(); break;
            case "help": help(); break;
            default: speech(); break;
        }
        ui.end();
        setContentView(ui.root);
    }

    private void title(String key) {
        setTitle(t(key));
        ui.header(t(key));
    }

    // ---------- Speech ----------

    private void speech() {
        title("p_speech");
        ui.section("s_when", t("s_when"), R.drawable.ic_volume, true);
        ui.sw("speak_enabled", t("sp_on"), true, null);
        String[] iv = {"0", "2", "3", "5", "10", "15", "20", "30", "45", "60"};
        String[] ivn = new String[iv.length];
        ivn[0] = t("sp_each");
        for (int i = 1; i < iv.length; i++) ivn[i] = t("every", iv[i].equals("60") ? L.hours(this, 1) : L.minutes(this, Integer.parseInt(iv[i])));
        ui.choice("speak_interval", t("sp_interval"), ivn, iv, "0", null);
        ui.sw("speak_on_trend", t("sp_on_trend"), true, null);
        ui.choice("speak_step", t("sp_step"), new String[]{t("not_used"), "0,5", "1", "1,5", "2"},
                new String[]{"0", "0.5", "1", "1.5", "2"}, "0", null);
        ui.sw("speak_trend", t("sp_trend"), true, null);
        ui.sw("speak_age", t("sp_age"), true, null);
        ui.choice("units", t("units"), new String[]{t("unit_mmol"), t("unit_mg")}, new String[]{"mmol", "mg"}, "mmol", null);
        String[] nd = {"0", "10", "15", "20", "30", "60"};
        ui.choice("nodata_min", t("sp_nodata"), ui.minuteNames(nd, t("no_warn")), nd, "15", null);

        ui.section("s_voice", t("s_voice"), R.drawable.ic_volume, false);
        final Button[] eng = new Button[1];
        eng[0] = ui.button(engineLabel(), () -> pickEngine(eng[0]));
        ui.choice("tts_rate", t("rate"),
                new String[]{"0,7", "0,85", "1 (" + t("normal") + ")", "1,2", "1,4", "1,7", "2"},
                new String[]{"0.7", "0.85", "1.0", "1.2", "1.4", "1.7", "2.0"}, "1.0", null);
        ui.choice("tts_stream", t("stream"),
                new String[]{t("stream_access"), t("stream_media"), t("stream_notif")},
                new String[]{"access", "media", "notif"}, "access", null);
        ui.button(t("voice_test"), () -> Speaker.get(this).speak(t("voice_test_text"), null));
        ui.sw("speak_icon", t("speak_icon"), true, () -> {
            boolean on = Prefs.b(this, "speak_icon", true);
            getPackageManager().setComponentEnabledSetting(
                    new ComponentName(getPackageName(), "ua.nika.glucose.SpeakLauncher"),
                    on ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);
        });
        Speaker.get(this).warm();
    }

    private String engineLabel() {
        String cur = Prefs.s(this, "tts_engine", "");
        String name = cur.isEmpty() ? t("engine_default") : cur;
        for (TextToSpeech.EngineInfo e : Speaker.get(this).engines()) if (e.name.equals(cur)) name = e.label;
        return t("engine") + ": " + name;
    }

    private void pickEngine(Button b) {
        List<TextToSpeech.EngineInfo> list = Speaker.get(this).engines();
        if (list.isEmpty()) {
            Speaker.get(this).warm();
            ui.toast(t("engine_wait"));
            return;
        }
        String[] names = new String[list.size() + 1], values = new String[list.size() + 1];
        names[0] = t("engine_default");
        values[0] = "";
        for (int i = 0; i < list.size(); i++) {
            names[i + 1] = list.get(i).label;
            values[i + 1] = list.get(i).name;
        }
        String cur = Prefs.s(this, "tts_engine", "");
        int sel = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
        new AlertDialog.Builder(this).setTitle(t("engine"))
                .setSingleChoiceItems(names, sel, (d, w) -> {
                    Prefs.put(this, "tts_engine", values[w]);
                    Diary.log(this, "Вибрано синтезатор: " + (values[w].isEmpty() ? "системний" : values[w]));
                    b.setText(t("engine") + ": " + names[w]);
                    d.dismiss();
                    Speaker.get(this).warm();
                })
                .setNegativeButton(t("cancel"), null).show();
    }

    // ---------- Alarms ----------

    private void alarms() {
        title("p_alarms");
        int dec = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
        ui.text(t("al_intro"));
        if (Alarms.sounding != null) ui.button(t("al_stop_now"), () -> { Alarms.stop(this); recreate(); });

        ui.text(AlarmOverlay.allowed(this) ? t("ov_allowed") : t("ov_not_allowed"));
        if (!AlarmOverlay.allowed(this)) ui.button(t("ov_permission"), () -> AlarmOverlay.askPermission(this));

        ui.section("a_common", t("s_common"), R.drawable.ic_gear, false);
        ui.sw("al_quiet_wake", t("al_quiet_wake"), true, null);
        ui.sw("al_speak", t("al_speak"), true, null);
        String[] sd = {"5", "10", "15", "30", "60"};
        ui.choice("al_snooze_def", t("al_snooze_def"), ui.minuteNames(sd, ""), sd, "15", null);
        ui.sw("al_maxvol", t("al_maxvol"), false, null);
        // Version 7: the alarm over all apps.
        ui.button(t("ov_extra"), () -> AlarmOverlay.askExtra(this));
        ui.sw("al_window_wait", t("ov_wait"), true, null);
        if (Build.VERSION.SDK_INT >= 34 && !Alarms.fullScreenAllowed(this)) {
            ui.button(t("al_allow_lock"), () -> {
                try {
                    startActivity(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, Uri.parse("package:" + getPackageName())));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
                }
            });
        }

        for (int i = 0; i < Alarms.TYPES.length; i++) {
            final String ty = Alarms.TYPES[i];
            final int idx = i;
            String sum = Alarms.title(this, ty) + ": " + t(Alarms.on(this, ty) ? "on" : "off");
            ui.section("a_" + ty, sum, R.drawable.ic_bell, false);
            if (ty.equals("ulow") || ty.equals("low") || ty.equals("high")) {
                ui.swWarn("al_" + ty + "_on", t("al_enable"), Alarms.defOn(ty), t("al_off_title"),
                        t("al_off_text", Alarms.title(this, ty)), null);
            } else {
                ui.sw("al_" + ty + "_on", t("al_enable"), Alarms.defOn(ty), null);
            }
            switch (ty) {
                case "ulow":
                case "low":
                    ui.field("al_" + ty + "_level", t("al_below"), Alarms.defLevel(ty), dec, Alarms.defLevel(ty));
                    break;
                case "high":
                    ui.field("al_" + ty + "_level", t("al_above"), Alarms.defLevel(ty), dec, Alarms.defLevel(ty));
                    break;
                case "fall":
                case "rise":
                    ui.choice("al_" + ty + "_level", t("al_when"),
                            new String[]{t(ty.equals("fall") ? "al_fast_fall2" : "al_fast_rise2"), t(ty.equals("fall") ? "al_fast_fall1" : "al_fast_rise1")},
                            new String[]{"2", "1"}, "2", null);
                    break;
                default:
                    String[] nd = {"10", "15", "20", "30", "45", "60"};
                    ui.choice("al_" + ty + "_level", t("al_nodata_after"), ui.minuteNames(nd, ""), nd, Alarms.defLevel(ty), null);
                    break;
            }
            melodyButtons[idx] = ui.button(melodyLabel(ty), () -> pickMelody(ty, idx));
            ui.choice("al_" + ty + "_vol", t("al_vol"), new String[]{"20%", "40%", "60%", "80%", "100%"},
                    new String[]{"20", "40", "60", "80", "100"}, "100", null);
            ui.sw("al_" + ty + "_overlay", t("ov_type"), true, null);
            ui.choice("al_" + ty + "_ring", t("al_ring"), ringNames(), RING, String.valueOf(Alarms.ringSeconds(this, ty)), null);
            ui.sw("al_" + ty + "_vib", t("al_vib"), true, null);
            String[] rep = ty.equals("ulow") ? new String[]{"5", "10", "15", "30"} : new String[]{"15", "30", "60", "120", "0"};
            String[] repn = ui.minuteNames(rep, t("al_no_repeat"));
            for (int k = 0; k < rep.length; k++) if (!rep[k].equals("0")) repn[k] = t("after", repn[k]);
            ui.choice("al_" + ty + "_repeat", t("al_repeat"), repn, rep, Alarms.defRepeat(ty), null);
            ui.button(t("al_test"), () -> {
                AlarmPlayer.stopPreview();
                Alarms.fire(this, ty, t("test") + ". " + Alarms.title(this, ty), true);
            });
        }
    }

    /** Version 6: how long the melody sounds, in seconds. */
    private static final String[] RING = {"10", "20", "30", "60", "120", "180", "300", "600", "0"};

    private String[] ringNames() {
        String[] n = new String[RING.length];
        for (int i = 0; i < RING.length; i++) {
            int s = Integer.parseInt(RING[i]);
            n[i] = s == 0 ? t("until_stop") : s < 60 ? t("seconds", s) : L.minutes(this, s / 60);
        }
        return n;
    }

    private String melodyLabel(String ty) {
        String n = Prefs.s(this, "al_" + ty + "_sound_name", "");
        return t("melody") + ": " + (n.isEmpty() ? t("melody_default") : n);
    }

    private void pickMelody(String ty, int idx) {
        String[] items = {t("mel_file"), t("mel_phone"), t("mel_std"), t("mel_listen"), t("mel_stop")};
        new AlertDialog.Builder(this).setTitle(t("melody") + ": " + Alarms.title(this, ty))
                .setItems(items, (d, w) -> {
                    if (w == 0) {
                        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("audio/*");
                        startActivityForResult(i, 100 + idx);
                    } else if (w == 1) {
                        Intent i = new Intent(android.media.RingtoneManager.ACTION_RINGTONE_PICKER)
                                .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TYPE, android.media.RingtoneManager.TYPE_ALL)
                                .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, false)
                                .putExtra(android.media.RingtoneManager.EXTRA_RINGTONE_TITLE, t("melody") + ": " + Alarms.title(this, ty));
                        startActivityForResult(i, 200 + idx);
                    } else if (w == 2) {
                        setMelody(idx, "", "");
                    } else if (w == 3) {
                        if (!AlarmPlayer.preview(this, ty)) ui.toast(t("mel_fail"));
                    } else {
                        AlarmPlayer.stopPreview();
                    }
                })
                .setNegativeButton(t("cancel"), null).show();
    }

    private void setMelody(int idx, String uri, String name) {
        String ty = Alarms.TYPES[idx];
        Prefs.put(this, "al_" + ty + "_sound", uri);
        Prefs.put(this, "al_" + ty + "_sound_name", name);
        Diary.log(this, "Мелодія тривоги «" + Alarms.title(ty) + "»: " + (name.isEmpty() ? "стандартна" : name));
        if (melodyButtons[idx] != null) melodyButtons[idx].setText(melodyLabel(ty));
        ui.toast(melodyLabel(ty));
    }

    @Override
    protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (res != RESULT_OK || data == null) return;
        int idx = req % 100;
        if (idx < 0 || idx >= Alarms.TYPES.length) return;
        try {
            if (req >= 100 && req < 200) {
                Uri u = data.getData();
                if (u == null) return;
                try {
                    getContentResolver().takePersistableUriPermission(u, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (Exception ignored) {
                }
                String name = u.getLastPathSegment();
                try (android.database.Cursor cur = getContentResolver().query(u, new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null)) {
                    if (cur != null && cur.moveToFirst()) name = cur.getString(0);
                } catch (Exception ignored) {
                }
                setMelody(idx, u.toString(), name == null ? t("mel_file_short") : name);
            } else if (req >= 200 && req < 300) {
                Uri u = data.getParcelableExtra(android.media.RingtoneManager.EXTRA_RINGTONE_PICKED_URI);
                if (u == null) return;
                String name = t("mel_phone_short");
                try {
                    name = android.media.RingtoneManager.getRingtone(this, u).getTitle(this);
                } catch (Exception ignored) {
                }
                setMelody(idx, u.toString(), name);
            }
        } catch (Exception e) {
            Diary.log(this, "Вибір мелодії: " + e);
            ui.toast(t("mel_fail"));
        }
    }

    private boolean overlayWas;

    @Override
    protected void onResume() {
        super.onResume();
        String p = getIntent().getStringExtra("page");
        boolean now = AlarmOverlay.allowed(this);
        if ("alarms".equals(p) && overlayChecked && now != overlayWas) recreate();
        overlayWas = now;
        overlayChecked = true;
    }

    private boolean overlayChecked;

    @Override
    protected void onPause() {
        AlarmPlayer.stopPreview();
        super.onPause();
    }

    // ---------- Quiet hours ----------

    private void quiet() {
        title("p_quiet");
        ui.text(t("q_intro"));
        int timeType = InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME;
        ui.sw("quiet_on", t("q_on"), false, null);
        ui.field("quiet_from", t("q_from"), "22:00", timeType, "22:00");
        ui.field("quiet_to", t("q_to"), "07:00", timeType, "07:00");
        ui.section("q_we", t("q_weekend"), R.drawable.ic_moon, false);
        ui.text(t("q_we_intro"));
        ui.sw("quiet_we_on", t("q_we_on"), false, null);
        ui.field("quiet_we_from", t("q_we_from"), "23:00", timeType, "23:00");
        ui.field("quiet_we_to", t("q_we_to"), "09:00", timeType, "09:00");
        ui.end();
        ui.button(t("q_check"), () -> ui.toast(t(Quiet.now(this) ? "q_yes" : "q_no")));
    }

    // ---------- Notification (version 5) ----------

    private void notif() {
        title("p_notif");
        ui.text(t("nf_intro"));
        Runnable upd = () -> GlucoseService.refresh(this);
        ui.sw("nf_number", t("nf_number"), true, upd);
        ui.sw("nf_trend", t("nf_trend"), true, upd);
        ui.sw("nf_state", t("nf_state"), true, upd);
        ui.sw("nf_delta", t("nf_delta"), true, upd);
        ui.sw("nf_time", t("nf_time"), true, upd);
        ui.sw("nf_color", t("nf_color"), true, upd);
        ui.button(t("nf_settings"), () -> {
            try {
                startActivity(new Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())
                        .putExtra(Settings.EXTRA_CHANNEL_ID, "value"));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
            }
        });
        ui.button(t("nf_lock"), () -> {
            try {
                startActivity(new Intent("android.settings.LOCK_SCREEN_SETTINGS"));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_SETTINGS));
            }
        });
        ui.text(t("nf_aod"));
    }

    // ---------- Widgets (version 5) ----------

    private void widgets() {
        title("p_widgets");
        ui.text(t("w_page"));
    }

    // ---------- Language (version 5) ----------

    private void lang() {
        title("p_lang");
        String[] names = new String[L.NAMES.length + 1], values = new String[L.NAMES.length + 1];
        names[0] = t("lang_auto");
        values[0] = "auto";
        for (int i = 0; i < L.NAMES.length; i++) {
            names[i + 1] = L.NAMES[i];
            values[i + 1] = L.CODES[i];
        }
        ui.choice("lang", t("p_lang"), names, values, "auto", () -> {
            Diary.log(this, "Мова: " + Prefs.s(this, "lang", "auto"));
            GlucoseService.refresh(this);
            GlucoseWidget.updateAll(this);
            startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK));
        });
        ui.text(t("lang_note"));
    }

    // ---------- Forwarding ----------

    private void forward() {
        title("p_forward");
        int dec = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
        ui.section("f_limits", t("f_limits"), R.drawable.ic_gear, false);
        ui.text(t("f_limits_intro"));
        ui.field("low", t("f_low"), "3.9", dec, "3.9");
        ui.field("high", t("f_high"), "10.0", dec, "10.0");
        ui.swWarn("fw_low_on", t("f_low_on"), true, t("al_off_title"), t("f_off_text", t("fw_low")), null);
        ui.swWarn("fw_high_on", t("f_high_on"), true, t("al_off_title"), t("f_off_text", t("fw_high")), null);
        ui.sw("back_normal", t("f_back"), true, null);

        ui.section("f_tg", "Telegram", R.drawable.ic_send, true);
        ui.text(t("f_tg_help"));
        ui.sw("tg_on", t("f_tg_on"), false, null);
        ui.field("tg_token", t("f_token"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "123456:ABC...");
        EditText chat = ui.field("tg_chat", t("f_chat"), "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        ui.button(t("f_find"), () -> {
            ui.toast(t("searching"));
            Core.NET.execute(() -> {
                try {
                    List<String[]> l = Forwarder.findChats(this);
                    runOnUiThread(() -> showChats(l, chat));
                } catch (Exception e) {
                    runOnUiThread(() -> ui.alert(t("error"), e.getMessage()));
                }
            });
        });
        ui.sw("tg_alerts", t("f_alerts"), true, null);
        String[] tr = {"15", "30", "60", "120"};
        String[] trn = ui.minuteNames(tr, "");
        for (int k = 0; k < tr.length; k++) trn[k] = t("every", trn[k]);
        ui.choice("tg_repeat", t("f_repeat"), trn, tr, "30", null);
        String[] ti = {"0", "15", "30", "60", "120", "180", "360"};
        String[] tin = ui.minuteNames(ti, t("f_only_alerts"));
        for (int k = 1; k < ti.length; k++) tin[k] = t("every", tin[k]);
        ui.choice("tg_interval", t("f_regular"), tin, ti, "0", null);
        ui.button(t("f_tg_test"), () -> {
            ui.toast(t("sending"));
            Core.NET.execute(() -> {
                boolean ok = Forwarder.tg(this, "✅ " + t("f_test_msg"));
                runOnUiThread(() -> ui.alert("Telegram", ok ? t("sent") : t("not_sent") + ": " + Prefs.s(this, "st_tg_result", "")));
            });
        });

        ui.section("f_sms", "SMS", R.drawable.ic_send, false);
        ui.text(t("f_sms_intro"));
        ui.sw("sms_on", t("f_sms_on"), false, () -> {
            if (Prefs.b(this, "sms_on", false) && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 2);
        });
        ui.field("sms_numbers", t("f_numbers"), "", InputType.TYPE_CLASS_PHONE, "+380...");
        String[] sr = {"30", "60", "120", "240"};
        String[] srn = ui.minuteNames(sr, "");
        for (int k = 0; k < sr.length; k++) srn[k] = t("every", srn[k]);
        ui.choice("sms_repeat", t("f_sms_repeat"), srn, sr, "30", null);
        ui.button(t("f_sms_test"), () -> {
            if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 2);
                return;
            }
            boolean ok = Forwarder.sms(this, t("f_test_msg"));
            ui.alert("SMS", ok ? t("sent") : t("not_sent") + ": " + Prefs.s(this, "st_sms_result", ""));
        });
    }

    private void showChats(List<String[]> l, EditText field) {
        if (l.isEmpty()) {
            ui.alert(t("f_nobody"), t("f_nobody_text"));
            return;
        }
        String[] items = new String[l.size()];
        for (int i = 0; i < l.size(); i++) items[i] = l.get(i)[1] + " (" + l.get(i)[0] + ")";
        new AlertDialog.Builder(this).setTitle(t("f_add_chat"))
                .setItems(items, (d, w) -> {
                    String id = l.get(w)[0];
                    String cur = field.getText().toString().trim();
                    if (!(", " + cur.replace(" ", "") + ",").contains("," + id + ",")) {
                        field.setText(cur.isEmpty() ? id : cur + ", " + id);
                    }
                    ui.toast(t("added", l.get(w)[1]));
                })
                .setNegativeButton(t("cancel"), null).show();
    }

    // ---------- Updates ----------

    private void update() {
        title("p_update");
        ui.text(t("u_installed", BuildConfig.VERSION_CODE));
        ui.sw("upd_auto", t("u_auto"), true, null);
        ui.button(t("u_check"), R.drawable.ic_refresh, () -> startActivity(new Intent(this, UpdateActivity.class)));
        long uc = Prefs.l(this, "st_upd_check", 0);
        ui.text(t("u_last", uc == 0 ? "—" : Fmt.dateTime(uc)) + " " + Prefs.s(this, "st_upd_result", ""));
    }

    // ---------- Diagnostics ----------

    private void diag() {
        title("p_diag");
        ui.text(t("d_intro"));
        ui.button(t("d_share"), this::shareDiag);
        ui.button(t("d_copy"), () -> {
            ClipboardManager cm = getSystemService(ClipboardManager.class);
            cm.setPrimaryClip(ClipData.newPlainText(t("app_name"), fullDiag()));
            ui.toast(t("copied"));
        });
        ui.button(t("d_test"), () -> Core.simulate(this));
        ui.button(t("d_show"), () -> startActivity(new Intent(this, PageActivity.class).putExtra("page", "diary")));
        ui.button(t("d_clear"), () -> new AlertDialog.Builder(this).setTitle(t("d_clear") + "?")
                .setPositiveButton(t("clear"), (d, w) -> { Diary.clear(this); Diary.log(this, "Щоденник очищено"); ui.toast(t("cleared")); })
                .setNegativeButton(t("cancel"), null).show());
        ui.sw("diary_verbose", t("d_verbose"), true, null);

        ui.section("d_bg", t("d_bg"), R.drawable.ic_gear, false);
        ui.sw("service_on", t("d_service"), true, () -> {
            if (Prefs.b(this, "service_on", true)) GlucoseService.start(this, "увімкнено в налаштуваннях");
            else GlucoseService.stop(this);
        });
        ui.button(t("d_battery"), () -> {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            }
        });
        if (Build.VERSION.SDK_INT >= 33) {
            ui.button(t("d_notif_perm"), () -> requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1));
        }

        ui.section("d_fb", t("d_fallback"), R.drawable.ic_notif, false);
        ui.text(t("d_fallback_text"));
        ui.sw("notif_fallback", t("d_fallback_on"), false, null);
        ui.button(t("d_listener"), () -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        ui.section("d_rep", t("d_report"), R.drawable.ic_wrench, false);
        ui.button(t("d_refresh"), () -> report.setText(Core.report(this)));
        report = ui.text(Core.report(this));
        report.setTextIsSelectable(true);
    }

    private String fullDiag() {
        return Core.report(this) + "\n===== Щоденник =====\n" + Diary.read(this);
    }

    private void shareDiag() {
        try {
            File dir = new File(getCacheDir(), "share");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File out = new File(dir, "nika-glucose-diag.txt");
            Files.write(out.toPath(), fullDiag().getBytes(StandardCharsets.UTF_8));
            Ui.share(this, out, "text/plain");
        } catch (Exception e) {
            ui.alert(t("error"), e.toString());
        }
    }

    private void diary() {
        title("d_diary");
        String all = Diary.read(this);
        String[] lines = all.split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = lines.length - 1, n = 0; i >= 0 && n < 300; i--, n++) sb.append(lines[i]).append('\n');
        TextView tv = ui.text(sb.length() == 0 ? t("d_empty") : sb.toString());
        tv.setTextIsSelectable(true);
    }

    // ---------- Help ----------

    private void help() {
        title("p_help");
        ui.section("h_jug", t("h_jug"), R.drawable.ic_help, true);
        ui.text(t("h_jug_text"));
        ui.button(t("h_open_jug"), () -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("tk.glucodata");
            if (i != null) startActivity(i);
            else ui.alert("Juggluco", t("h_no_jug"));
        });
        ui.section("h_al", t("p_alarms"), R.drawable.ic_bell, false);
        ui.text(t("h_alarms_text"));
        ui.section("h_say", t("h_say"), R.drawable.ic_volume, false);
        ui.text(t("h_say_text"));
        ui.section("h_w", t("p_widgets"), R.drawable.ic_widgets, false);
        ui.text(t("w_page"));
    }
}
