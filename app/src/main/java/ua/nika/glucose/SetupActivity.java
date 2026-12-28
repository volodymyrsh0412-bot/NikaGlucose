package ua.nika.glucose;

import android.Manifest;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.PowerManager;
import android.provider.Settings;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/** Версія 8: перше налаштування по кроках. Кожен крок можна пропустити або повернутися назад. */
public class SetupActivity extends BaseActivity {
    private int step;
    private Ui ui;
    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable watch;
    private boolean paused;

    private String t(String k, Object... x) {
        return L.t(this, k, x);
    }

    /** Дозволи по одному: [ключ пояснення, чи є вже]. */
    private List<String> perms() {
        List<String> p = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) p.add("notif");
        if (!AlarmOverlay.allowed(this)) p.add("overlay");
        if (Build.VERSION.SDK_INT >= 34 && !getSystemService(NotificationManager.class).canUseFullScreenIntent()) p.add("full");
        if (!getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName())) p.add("battery");
        if (!AlarmVoice.mic(this)) p.add("mic");
        if (Build.MANUFACTURER.toLowerCase(java.util.Locale.ROOT).matches("xiaomi|redmi|poco")) p.add("xiaomi");
        return p;
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        step = b == null ? 0 : b.getInt("step", 0);
        build();
    }

    @Override
    protected void onSaveInstanceState(Bundle b) {
        super.onSaveInstanceState(b);
        b.putInt("step", step);
    }

    private void go(int s) {
        step = Math.max(0, Math.min(7, s));
        build();
        ui.root.postDelayed(() -> Ui.focus(ui.box.getChildAt(0)), 200);
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())));
        }
    }

    private void build() {
        if (watch != null) h.removeCallbacks(watch);
        watch = null;
        setTitle(t("su_title"));
        ui = new Ui(this);
        String[] names = {"p_lang", "su_style", "h_jug", "cal_owner", "own_title", "su_perms", "su_test", "su_end"};
        ui.header(t("su_step", step + 1, 8, t(names[step])));
        switch (step) {
            case 0: {
                String[] n = new String[L.NAMES.length + 1], v = new String[n.length];
                n[0] = t("lang_auto");
                v[0] = "auto";
                System.arraycopy(L.NAMES, 0, n, 1, L.NAMES.length);
                System.arraycopy(L.CODES, 0, v, 1, L.CODES.length);
                ui.choice("lang", t("p_lang"), n, v, "auto", () -> Ui.restart(this, "lang"));
                break;
            }
            case 1:
                ui.text(t("su_style_text"));
                ui.button(t("su_hear"), () -> {
                    Prefs.put(this, "ui_mode", "simple");
                    Prefs.put(this, "speak_enabled", true);
                    go(2);
                });
                ui.button(t("su_big"), () -> {
                    for (String k : new String[]{"lk_text", "lk_btn", "lk_digits", "lk_icon"}) Prefs.put(this, k, "150");
                    Prefs.put(this, "lk_bold", true);
                    Prefs.put(this, "lk_border", true);
                    step = 2;
                    recreate();
                });
                ui.button(t("su_plain"), () -> go(2));
                break;
            case 2: {
                ui.text(t("su_jug"));
                ui.button(t("h_open_jug"), () -> Pages.openJuggluco(this, ui));
                final TextView s = ui.text("");
                final long[] seen = {0};
                watch = new Runnable() {
                    @Override public void run() {
                        Reading r = Core.last(SetupActivity.this);
                        if (r != null && System.currentTimeMillis() - r.time < 10 * 60_000L) {
                            if (seen[0] == 0) {
                                String x = t("su_jug_ok", Fmt.value(SetupActivity.this, r.mmol));
                                s.setText(x);
                                Speaker.get(SetupActivity.this).speak(x, null);
                            }
                            seen[0] = r.time;
                        } else if (seen[0] == 0 && s.getText().length() == 0) s.setText(t("waiting"));
                        h.postDelayed(this, 2000);
                    }
                };
                watch.run();
                break;
            }
            case 3:
                ui.text(t("su_cal"));
                Pages.ownerChoice(this, ui, () -> go(3));
                break;
            case 4:
                ui.text(t("su_owner"));
                PageActivity.owner(this, ui, () -> go(4));
                break;
            case 5: {
                List<String> p = perms();
                if (p.isEmpty()) ui.text(t("su_perms_ok"));
                else {
                    String k = p.get(0);
                    ui.text(t("pm_" + k));
                    ui.button(t("su_allow"), () -> ask(k));
                    if (p.size() > 1) {
                        ui.text(t("su_perms_more"));
                        for (String x : p.subList(1, p.size())) ui.button(t("pmn_" + x), () -> ask(x));
                    }
                }
                break;
            }
            case 6:
                ui.text(t("su_test_text"));
                ui.button(t("su_test_go"), R.drawable.ic_bell, () -> {
                    ui.toast(t("su_test_wait"));
                    Speaker.get(this).speak(t("su_test_wait"), null);
                    final android.content.Context c = getApplicationContext();
                    // Службовий замок процесора, щоб відлік не заснув разом з екраном.
                    try { c.getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nika:test").acquire(30_000L); } catch (Exception ignored) { }
                    Alarms.H.postDelayed(() -> { if (Alarms.sounding == null) Alarms.fire(c, "low", L.t(c, "test") + ". " + Alarms.title(c, "low"), true); }, 15_000);
                });
                break;
            default:
                ui.text(t("su_end_text"));
                ui.text(t("not_medical"));
                ui.button(t("done"), this::end);
        }
        ui.end();
        if (step < 7) ui.button(t(step == 0 || step == 2 ? "next" : "su_skip"), () -> go(step + 1));
        if (step > 0) ui.button(t("back"), () -> go(step - 1));
        if (step < 7) ui.button(t("su_leave"), this::end);
        setContentView(ui.root);
        ui.restore();
    }

    private void ask(String k) {
        Uri me = Uri.parse("package:" + getPackageName());
        switch (k) {
            case "notif": if (Build.VERSION.SDK_INT >= 33) requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1); break;
            case "overlay": AlarmOverlay.askPermission(this); break;
            case "full": if (Build.VERSION.SDK_INT >= 34) open(new Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT, me)); break;
            case "battery": open(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, me)); break;
            case "mic": requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7); break;
            default: AlarmOverlay.askExtra(this);
        }
    }

    private void end() {
        Prefs.put(this, "setup_done", true);
        Prefs.put(this, "st_notif_asked", true);
        finish();
    }

    @Override
    public void onBackPressed() {
        if (step > 0) go(step - 1);
        else end();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Повернулися з налаштувань телефона: показати наступний дозвіл.
        if (paused && step == 5) go(5);
        paused = false;
    }

    @Override
    protected void onPause() {
        paused = true;
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (watch != null) h.removeCallbacks(watch);
        super.onDestroy();
    }
}
