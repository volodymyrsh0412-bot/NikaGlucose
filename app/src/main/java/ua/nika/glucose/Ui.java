package ua.nika.glucose;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.TypedArray;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;

/**
 * Simple accessible elements: heading, text, button with an icon, switch, field, choice from a list and,
 * since version 5, sections that open and close (the screen reader says «expanded» or «collapsed»).
 */
final class Ui {
    final Activity a;
    final ScrollView root;
    final LinearLayout box;
    private LinearLayout cur;

    Ui(Activity a) {
        this.a = a;
        root = new ScrollView(a);
        box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        box.setPadding(p, p, p, p);
        root.addView(box);
        cur = box;
    }

    int dp(int v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams full() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    int textColor() {
        TypedArray ta = a.obtainStyledAttributes(new int[]{android.R.attr.textColorPrimary});
        int col = ta.getColor(0, 0xFF202020);
        ta.recycle();
        return col;
    }

    Drawable icon(int res) {
        Drawable d = a.getDrawable(res);
        if (d != null) {
            d = d.mutate();
            d.setTint(textColor());
        }
        return d;
    }

    void add(View v) {
        cur.addView(v, full());
    }

    TextView header(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(22);
        t.setPadding(0, dp(14), 0, dp(6));
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        cur.addView(t);
        return t;
    }

    TextView text(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(17);
        t.setPadding(0, dp(4), 0, dp(4));
        cur.addView(t, full());
        return t;
    }

    Button button(String s, Runnable r) {
        return button(s, 0, r);
    }

    Button button(String s, int iconRes, Runnable r) {
        Button b = new Button(a);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        if (iconRes != 0) {
            b.setCompoundDrawablesRelativeWithIntrinsicBounds(icon(iconRes), null, null, null);
            b.setCompoundDrawablePadding(dp(14));
        }
        b.setOnClickListener(v -> {
            if (r != null) r.run();
        });
        cur.addView(b, full());
        return b;
    }

    /**
     * A section that opens and closes: a heading row with an icon and an arrow. Its state is kept.
     * The elements added after it go inside until end().
     */
    LinearLayout section(String key, String title, int iconRes, boolean defOpen) {
        end();
        final LinearLayout body = new LinearLayout(a);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(8), 0, 0, dp(6));
        final LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(14), dp(4), dp(14));
        row.setFocusable(true);
        row.setClickable(true);
        TypedValue tv = new TypedValue();
        a.getTheme().resolveAttribute(android.R.attr.selectableItemBackground, tv, true);
        row.setBackgroundResource(tv.resourceId);
        if (iconRes != 0) {
            ImageView ic = new ImageView(a);
            ic.setImageDrawable(icon(iconRes));
            ic.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            row.addView(ic, new LinearLayout.LayoutParams(dp(28), dp(28)));
        }
        TextView t = new TextView(a);
        t.setText(title);
        t.setTextSize(20);
        t.setPadding(dp(14), 0, dp(8), 0);
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final ImageView arrow = new ImageView(a);
        arrow.setImageDrawable(icon(R.drawable.ic_chevron));
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(arrow, new LinearLayout.LayoutParams(dp(24), dp(24)));
        if (Build.VERSION.SDK_INT >= 28) row.setAccessibilityHeading(true);

        final String pref = "sec_" + key;
        final Runnable show = () -> {
            boolean open = Prefs.b(a, pref, defOpen);
            body.setVisibility(open ? View.VISIBLE : View.GONE);
            arrow.setRotation(open ? 180f : 0f);
            String state = L.t(a, open ? "expanded" : "collapsed");
            if (Build.VERSION.SDK_INT >= 30) {
                row.setContentDescription(title);
                row.setStateDescription(state);
            } else {
                row.setContentDescription(title + ", " + state);
            }
        };
        show.run();
        row.setOnClickListener(v -> {
            Prefs.put(a, pref, !Prefs.b(a, pref, defOpen));
            show.run();
            if (Build.VERSION.SDK_INT < 30) row.announceForAccessibility(L.t(a, Prefs.b(a, pref, defOpen) ? "expanded" : "collapsed"));
        });
        box.addView(row, full());
        box.addView(body, full());
        View line = new View(a);
        line.setBackgroundColor(0x22808080);
        box.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
        cur = body;
        return body;
    }

    /** Back to the top level after a section. */
    void end() {
        cur = box;
    }

    Switch sw(String key, String label, boolean def, Runnable after) {
        Switch s = new Switch(a);
        s.setText(label);
        s.setTextSize(17);
        s.setChecked(Prefs.b(a, key, def));
        s.setPadding(0, dp(10), 0, dp(10));
        s.setOnCheckedChangeListener((v, checked) -> {
            Prefs.put(a, key, checked);
            Diary.v(a, "Налаштування " + key + " = " + checked);
            if (after != null) after.run();
        });
        cur.addView(s, full());
        return s;
    }

    /** Version 6: a switch that warns and asks before it is turned off. */
    Switch swWarn(String key, String label, boolean def, String warnTitle, String warnText, Runnable after) {
        Switch s = new Switch(a);
        s.setText(label);
        s.setTextSize(17);
        s.setChecked(Prefs.b(a, key, def));
        s.setPadding(0, dp(10), 0, dp(10));
        final boolean[] quiet = {false};
        s.setOnCheckedChangeListener((v, checked) -> {
            if (quiet[0]) return;
            if (checked) {
                Prefs.put(a, key, true);
                Diary.log(a, "Налаштування " + key + " = true");
                if (after != null) after.run();
                return;
            }
            new android.app.AlertDialog.Builder(a).setTitle(warnTitle).setMessage(warnText)
                    .setPositiveButton(L.t(a, "turn_off"), (d, w) -> {
                        Prefs.put(a, key, false);
                        Diary.log(a, "Налаштування " + key + " = false (після попередження)");
                        if (after != null) after.run();
                    })
                    .setNegativeButton(L.t(a, "cancel"), null)
                    .setOnDismissListener(d -> {
                        if (Prefs.b(a, key, def) != s.isChecked()) {
                            quiet[0] = true;
                            s.setChecked(Prefs.b(a, key, def));
                            quiet[0] = false;
                        }
                    })
                    .show();
        });
        cur.addView(s, full());
        return s;
    }

    EditText field(String key, String label, String def, int inputType, String hint) {
        TextView l = new TextView(a);
        l.setText(label);
        l.setTextSize(17);
        l.setPadding(0, dp(10), 0, 0);
        cur.addView(l, full());
        EditText e = new EditText(a);
        e.setId(View.generateViewId());
        l.setLabelFor(e.getId());
        e.setInputType(inputType);
        e.setText(Prefs.s(a, key, def));
        if (hint != null) e.setHint(hint);
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) { Prefs.put(a, key, s.toString()); }
        });
        cur.addView(e, full());
        return e;
    }

    Button choice(String key, String label, String[] names, String[] values, String def, Runnable after) {
        Button b = new Button(a);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        Runnable upd = () -> {
            String c = Prefs.s(a, key, def);
            String nm = c;
            for (int i = 0; i < values.length; i++) if (values[i].equals(c)) nm = names[i];
            b.setText(label + ": " + nm);
        };
        upd.run();
        b.setOnClickListener(v -> {
            String c = Prefs.s(a, key, def);
            int sel = -1;
            for (int i = 0; i < values.length; i++) if (values[i].equals(c)) sel = i;
            new AlertDialog.Builder(a)
                    .setTitle(label)
                    .setSingleChoiceItems(names, sel, (d, w) -> {
                        Prefs.put(a, key, values[w]);
                        Diary.v(a, "Налаштування " + key + " = " + values[w]);
                        upd.run();
                        d.dismiss();
                        if (after != null) after.run();
                    })
                    .setNegativeButton(L.t(a, "cancel"), null)
                    .show();
        });
        cur.addView(b, full());
        return b;
    }

    /** Minutes as choice names: «5 хвилин», «1 годину»… */
    String[] minuteNames(String[] values, String zeroName) {
        String[] out = new String[values.length];
        for (int i = 0; i < values.length; i++) {
            int m = Integer.parseInt(values[i]);
            if (m == 0) out[i] = zeroName;
            else if (m % 60 == 0) out[i] = L.hours(a, m / 60);
            else out[i] = L.minutes(a, m);
        }
        return out;
    }

    void toast(String s) {
        Toast.makeText(a, s, Toast.LENGTH_LONG).show();
    }

    void alert(String title, String msg) {
        new AlertDialog.Builder(a).setTitle(title).setMessage(msg).setPositiveButton(L.t(a, "ok"), null).show();
    }

    static GradientDrawable rounded(int color, float radiusPx) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(radiusPx);
        return g;
    }

    static void share(Activity a, File f, String mime) {
        Uri u = FileProvider.getUriForFile(a, a.getPackageName() + ".files", f);
        Intent i = new Intent(Intent.ACTION_SEND)
                .setType(mime)
                .putExtra(Intent.EXTRA_STREAM, u)
                .putExtra(Intent.EXTRA_SUBJECT, f.getName())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivity(Intent.createChooser(i, L.t(a, "share")));
    }
}
