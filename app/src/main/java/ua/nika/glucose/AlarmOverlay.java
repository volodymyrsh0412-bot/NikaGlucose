package ua.nika.glucose;

import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Version 7: the alarm over all apps. A window on the whole screen that stays on top of every app until
 * «Зупинити» or «Відкласти» is pressed. «Назад» does not close it. It needs the permission
 * «Показ поверх інших додатків». On the locked screen the alarm screen (AlarmActivity) is shown as before.
 */
final class AlarmOverlay {
    private static View view;
    private static TextView status;

    private AlarmOverlay() {}

    static boolean allowed(Context c) {
        return Settings.canDrawOverlays(c);
    }

    static boolean enabled(Context c, String t) {
        return Prefs.b(c, "al_" + t + "_overlay", true);
    }

    static boolean shown() {
        return view != null;
    }

    /** Opens the settings page where the permission is given. */
    static void askPermission(Context c) {
        try {
            c.startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:" + c.getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            c.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + c.getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }

    /** Xiaomi and some others have one more permission: «pop-up windows while running in the background». */
    static void askExtra(Context c) {
        try {
            c.startActivity(new Intent("miui.intent.action.APP_PERM_EDITOR")
                    .setClassName("com.miui.securitycenter", "com.miui.permcenter.permissions.PermissionsEditorActivity")
                    .putExtra("extra_pkgname", c.getPackageName())
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (Exception e) {
            c.startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + c.getPackageName()))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
    }

    static void show(Context c0, String t, String what) {
        final Context c = c0.getApplicationContext();
        Alarms.H.post(() -> {
            try {
                if (!enabled(c, t)) return;
                if (!allowed(c)) {
                    Diary.log(c, "Тривога поверх додатків: немає дозволу «Показ поверх інших додатків»");
                    return;
                }
                hideNow(c);
                if (Alarms.sounding == null) return;
                view = build(new android.view.ContextThemeWrapper(c, R.style.AppTheme), t, what);
                int type = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
                WindowManager.LayoutParams lp = new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN
                                | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                | WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED,
                        PixelFormat.OPAQUE);
                lp.gravity = Gravity.CENTER;
                lp.setTitle(Alarms.title(c, t));
                c.getSystemService(WindowManager.class).addView(view, lp);
                view.requestFocus();
                final View v = view;
                v.postDelayed(() -> {
                    if (view == v) v.announceForAccessibility(Alarms.title(c, t) + ". " + what);
                }, 400);
                Diary.log(c, "Тривога поверх додатків показана");
            } catch (Exception e) {
                view = null;
                Diary.log(c, "Тривога поверх додатків: помилка " + e);
            }
        });
    }

    static void hide(Context c0) {
        final Context c = c0.getApplicationContext();
        Alarms.H.post(() -> hideNow(c));
    }

    private static void hideNow(Context c) {
        if (view == null) return;
        try {
            c.getSystemService(WindowManager.class).removeView(view);
        } catch (Exception ignored) {
        }
        view = null;
        status = null;
    }

    /** The melody has ended by time, but the window waits for an answer. */
    static void silent(Context c) {
        Alarms.H.post(() -> {
            if (status != null) {
                status.setText(L.t(c, "ov_silent"));
                status.setVisibility(View.VISIBLE);
                status.announceForAccessibility(L.t(c, "ov_silent"));
            }
        });
    }

    private static View build(Context c, String t, String what) {
        float d = c.getResources().getDisplayMetrics().density;
        boolean dark = Style.black(c);
        int bg = dark ? 0xFF000000 : Look.fill(c, t.equals("high") || t.equals("longhigh") || t.equals("rise") || t.equals("soon") ? 1 : t.equals("nodata") ? 2 : -1);
        int fg = dark ? Style.fg(c) : 0xFFFFFFFF;

        LinearLayout box = new Box(c);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setBackgroundColor(bg);
        int p = (int) (20 * d);
        box.setPadding(p, (int) (40 * d), p, p);
        box.setFocusable(true);
        box.setFocusableInTouchMode(true);
        if (Build.VERSION.SDK_INT >= 28) box.setAccessibilityPaneTitle(Alarms.title(c, t));

        TextView head = new TextView(c);
        head.setText(Alarms.title(c, t));
        Style.text(head, 32);
        head.setTextColor(fg);
        head.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        if (Build.VERSION.SDK_INT >= 28) head.setAccessibilityHeading(true);

        TextView text = new TextView(c);
        text.setText(what);
        Style.text(text, 24);
        text.setTextColor(fg);
        text.setPadding(0, (int) (12 * d), 0, (int) (8 * d));

        status = new TextView(c);
        Style.text(status, 18);
        status.setTextColor(fg);
        status.setVisibility(View.GONE);

        LinearLayout buttons = new LinearLayout(c);
        buttons.setOrientation(LinearLayout.VERTICAL);
        // Увесь вміст прокручується разом: великий текст нічого не обрізає.
        buttons.addView(head);
        buttons.addView(text);
        buttons.addView(status);
        buttons.addView(button(c, L.t(c, "al_stop"), 26, () -> Alarms.stop(c)));
        int[] all = AlarmLogic.snooze(t), few = AlarmLogic.quick(t, Alarms.defaultSnooze(c, t));
        for (int m : few) buttons.addView(button(c, L.t(c, "al_snooze", AlarmVoice.span(c, m)), 20, () -> Alarms.snooze(c, m)));
        if (few.length < all.length) {
            final java.util.List<View> more = new java.util.ArrayList<>();
            final Button[] o = new Button[1];
            o[0] = button(c, L.t(c, "al_other"), 20, () -> {
                for (View v : more) v.setVisibility(View.VISIBLE);
                o[0].setVisibility(View.GONE);
                Ui.focus(more.get(0));
            });
            buttons.addView(o[0]);
            for (int m : all) {
                boolean have = false;
                for (int x : few) have |= x == m;
                if (have) continue;
                Button b = button(c, L.t(c, "al_snooze", AlarmVoice.span(c, m)), 20, () -> Alarms.snooze(c, m));
                b.setVisibility(View.GONE);
                more.add(b);
                buttons.addView(b);
            }
        }
        buttons.addView(button(c, L.t(c, "ov_say"), 20, () -> Core.speakNow(c, null)));
        ScrollView sv = new ScrollView(c);
        sv.addView(buttons);
        box.addView(sv, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        return box;
    }

    private static Button button(Context c, String s, int size, Runnable r) {
        Button b = new Button(c);
        b.setAllCaps(false);
        b.setText(s);
        Style.button(b, size);
        if (!Style.black(c)) {
            b.setTextColor(0xFF000000);
            b.setBackground(Ui.rounded(0xFFFFFFFF, 18 * c.getResources().getDisplayMetrics().density));
        }
        float d = c.getResources().getDisplayMetrics().density;
        b.setMinHeight((int) (64 * d));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = (int) (12 * d);
        b.setLayoutParams(lp);
        b.setOnClickListener(v -> r.run());
        return b;
    }

    /** The window: «Назад» does not close the alarm, only the buttons do. */
    static final class Box extends LinearLayout {
        Box(Context c) {
            super(c);
        }

        @Override
        public boolean dispatchKeyEvent(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.KEYCODE_BACK) return true;
            return super.dispatchKeyEvent(e);
        }
    }
}
