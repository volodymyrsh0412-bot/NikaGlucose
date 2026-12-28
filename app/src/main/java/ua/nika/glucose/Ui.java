package ua.nika.glucose;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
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
import android.view.ViewGroup;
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
import java.util.List;

/** Версія 8: розміри, теми й кольори в одному місці. */
final class Style {
    private Style() {}

    static float scale(Context c, String key) {
        return Math.max(100, Math.min(200, Prefs.num(c, key, 100))) / 100f;
    }

    static String theme(Context c) {
        return Prefs.s(c, "lk_theme", "sys");
    }

    static boolean black(Context c) {
        String t = theme(c);
        return t.equals("by") || t.equals("bw");
    }

    /** Колір тексту в чорних темах. */
    static int fg(Context c) {
        return theme(c).equals("by") ? 0xFFFFEB3B : 0xFFFFFFFF;
    }

    static void text(TextView t, float sp) {
        size(t, sp, "lk_text");
    }

    static void digits(TextView t, float sp) {
        size(t, sp, "lk_digits");
    }

    private static void size(TextView t, float sp, String key) {
        Context c = t.getContext();
        t.setTextSize(sp * scale(c, key));
        if (Prefs.b(c, "lk_bold", false)) t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        if (black(c)) {
            t.setTextColor(fg(c));
            t.setHintTextColor((fg(c) & 0x00FFFFFF) | 0xCC000000);
        }
    }

    static int icon(Context c, int dp) {
        return Math.round(dp * scale(c, "lk_icon") * c.getResources().getDisplayMetrics().density);
    }

    static void button(Button b, float sp) {
        Context c = b.getContext();
        float d = c.getResources().getDisplayMetrics().density;
        b.setAllCaps(false);
        size(b, sp, "lk_btn");
        b.setMinHeight(Math.round(48 * d));
        if (black(c) || Prefs.b(c, "lk_border", false)) {
            int line = black(c) ? fg(c) : isNight(c) ? 0xFFE0E0E0 : 0xFF303030;
            android.graphics.drawable.StateListDrawable s = new android.graphics.drawable.StateListDrawable();
            s.addState(new int[]{android.R.attr.state_pressed}, frame(line, d, 5, black(c)));
            s.addState(new int[]{android.R.attr.state_focused}, frame(line, d, 5, black(c)));
            s.addState(new int[]{}, frame(line, d, 2, black(c)));
            b.setBackground(s);
            int p = Math.round(12 * d);
            b.setPadding(p, p, p, p);
        }
    }

    private static GradientDrawable frame(int color, float d, int width, boolean black) {
        GradientDrawable g = Ui.rounded(black ? 0xFF000000 : 0x00000000, 10 * d);
        g.setStroke(Math.round(width * d), color);
        return g;
    }

    /** Чи темне тло у вікні. */
    static boolean isNight(Context c) {
        String t = theme(c);
        if (t.equals("light")) return false;
        if (!t.equals("sys")) return true;
        return Build.VERSION.SDK_INT >= 29
                && (c.getResources().getConfiguration().uiMode & android.content.res.Configuration.UI_MODE_NIGHT_MASK) == android.content.res.Configuration.UI_MODE_NIGHT_YES;
    }

    static int themeRes(Context c) {
        switch (theme(c)) {
            case "light": return R.style.AppThemeLight;
            case "dark": return R.style.AppThemeDark;
            case "by":
            case "bw": return R.style.AppThemeBlack;
            default: return R.style.AppTheme;
        }
    }

    /** Відбиток вигляду: змінився — вікно треба перебудувати. */
    static String stamp(Context c) {
        StringBuilder b = new StringBuilder(L.code(c)).append(Fmt.mg(c)).append(Prefs.s(c, "ui_mode", "full"));
        for (String k : new String[]{"lk_text", "lk_digits", "lk_btn", "lk_icon", "lk_theme", "lk_line"}) b.append(';').append(Prefs.s(c, k, ""));
        for (String k : new String[]{"lk_bold", "lk_border", "lk_cb", "lk_noanim"}) b.append(Prefs.b(c, k, false) ? 1 : 0);
        return b.toString();
    }
}

/** Версія 8: спільне для всіх вікон — тема, анімації, перебудова після зміни вигляду. */
abstract class BaseActivity extends Activity {
    private String stamp;

    @Override
    protected void onCreate(android.os.Bundle b) {
        setTheme(Style.themeRes(this));
        super.onCreate(b);
        stamp = Style.stamp(this);
        if (Prefs.b(this, "lk_noanim", false)) {
            getWindow().setWindowAnimations(0);
            overridePendingTransition(0, 0);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!Style.stamp(this).equals(stamp)) Ui.restart(this, null);
    }

    @Override
    public void finish() {
        super.finish();
        if (Prefs.b(this, "lk_noanim", false)) overridePendingTransition(0, 0);
    }
}

/** Рядок, який переноситься, коли не вміщається; завелике слово зменшується, а не обрізається. */
final class FlowRow extends ViewGroup {
    FlowRow(Context c) {
        super(c);
    }

    @Override
    protected void onMeasure(int ws, int hs) {
        int w = MeasureSpec.getSize(ws);
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (v instanceof TextView) {
                TextView t = (TextView) v;
                float need = t.getPaint().measureText(t.getText().toString()) + t.getPaddingLeft() + t.getPaddingRight() + 2;
                if (need > w && w > 0) t.setTextSize(TypedValue.COMPLEX_UNIT_PX, Math.max(12, t.getTextSize() * (w - t.getPaddingLeft() - t.getPaddingRight() - 2) / need));
            }
            v.measure(MeasureSpec.makeMeasureSpec(w, MeasureSpec.AT_MOST), MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED));
        }
        setMeasuredDimension(w, place(w, false));
    }

    private int place(int w, boolean set) {
        int x = 0, y = 0, row = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View v = getChildAt(i);
            if (x > 0 && x + v.getMeasuredWidth() > w) {
                x = 0;
                y += row;
                row = 0;
            }
            if (set) v.layout(x, y, x + v.getMeasuredWidth(), y + v.getMeasuredHeight());
            x += v.getMeasuredWidth();
            row = Math.max(row, v.getMeasuredHeight());
        }
        return y + row;
    }

    @Override
    protected void onLayout(boolean ch, int l, int t, int r, int b) {
        place(r - l, true);
    }
}

/**
 * Simple accessible elements: heading, text, button with an icon, switch, field, choice from a list and,
 * since version 5, sections that open and close (the screen reader says «expanded» or «collapsed»).
 */
final class Ui {
    /** Версія 8: де знайдено рядок налаштувань (для пошуку). */
    static final class Hit {
        String page, section, part, label, key;
    }

    final Activity a;
    final ScrollView root;
    final LinearLayout box;
    private LinearLayout cur;
    /** Не null — сторінка будується лише для пошуку. */
    List<Hit> rec;
    String page = "", section = "", part = "";

    Ui(Activity a) {
        this.a = a;
        root = new ScrollView(a);
        // Сталий номер: Android сам відновлює, де була прокрутка.
        root.setId(R.id.page_root);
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

    /** «Докладно»: показувати все; «Просто»: лише головне. */
    boolean all() {
        return rec != null || Prefs.s(a, "ui_mode", "full").equals("full") || a.getIntent() != null && a.getIntent().getBooleanExtra("all", false);
    }

    private void mark(View v, String key, String label) {
        v.setTag(key);
        if (rec == null || label == null || label.isEmpty()) return;
        Hit h = new Hit();
        h.page = page;
        h.section = section;
        h.part = part;
        h.label = label;
        h.key = key;
        rec.add(h);
    }

    // ---------- Фокус скрінрідера ----------

    private static String wanted;

    /** Перебудувати вікно і повернути фокус на той самий пункт. key == null — на той, що у фокусі зараз. */
    static void restart(Activity a, String key) {
        if (key == null) {
            View f = focused(a.getWindow().getDecorView());
            if (f != null && f.getTag() instanceof String) key = (String) f.getTag();
        }
        wanted = key;
        a.recreate();
    }

    static void want(String key) {
        wanted = key;
    }

    private static View focused(View v) {
        if (v == null) return null;
        if (v.isAccessibilityFocused()) return v;
        if (v instanceof ViewGroup) for (int i = 0; i < ((ViewGroup) v).getChildCount(); i++) {
            View x = focused(((ViewGroup) v).getChildAt(i));
            if (x != null) return x;
        }
        return null;
    }

    /** Після setContentView: стати на пункт, який чекали. */
    void restore() {
        final String key = wanted;
        wanted = null;
        if (key == null) return;
        final View v = find(box, key);
        if (v != null) root.postDelayed(() -> {
            v.requestRectangleOnScreen(new android.graphics.Rect(0, 0, v.getWidth(), v.getHeight()), true);
            focus(v);
        }, 300);
    }

    private static View find(ViewGroup g, String key) {
        for (int i = 0; i < g.getChildCount(); i++) {
            View v = g.getChildAt(i);
            if (key.equals(v.getTag())) return v;
            if (v instanceof ViewGroup) {
                View x = find((ViewGroup) v, key);
                if (x != null) return x;
            }
        }
        return null;
    }

    /** Повернути фокус скрінрідера на елемент (після діалогу). */
    static void focus(View v) {
        if (v == null) return;
        v.postDelayed(() -> v.performAccessibilityAction(android.view.accessibility.AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS, null), 250);
    }

    /** Показати діалог і після закриття повернути фокус на from. */
    static AlertDialog show(AlertDialog.Builder b, View from) {
        AlertDialog d = b.create();
        d.setOnDismissListener(x -> focus(from));
        d.show();
        return d;
    }

    TextView header(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        Style.text(t, 22);
        t.setPadding(0, dp(14), 0, dp(6));
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        cur.addView(t);
        return t;
    }

    TextView text(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        Style.text(t, 17);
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
        Style.button(b, 17);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        if (iconRes != 0) {
            b.setCompoundDrawablesRelative(sized(iconRes), null, null, null);
            b.setCompoundDrawablePadding(dp(14));
        }
        mark(b, s, s);
        b.setOnClickListener(v -> {
            if (r != null) r.run();
        });
        cur.addView(b, full());
        return b;
    }

    private Drawable sized(int res) {
        Drawable d = icon(res);
        int s = Style.icon(a, 24);
        if (d != null) d.setBounds(0, 0, s, s);
        return d;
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
            row.addView(ic, new LinearLayout.LayoutParams(Style.icon(a, 28), Style.icon(a, 28)));
        }
        TextView t = new TextView(a);
        t.setText(title);
        Style.text(t, 20);
        t.setPadding(dp(14), 0, dp(8), 0);
        t.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(t, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        final ImageView arrow = new ImageView(a);
        arrow.setImageDrawable(icon(R.drawable.ic_chevron));
        arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        row.addView(arrow, new LinearLayout.LayoutParams(Style.icon(a, 24), Style.icon(a, 24)));
        if (Build.VERSION.SDK_INT >= 28) row.setAccessibilityHeading(true);

        final String pref = "sec_" + key;
        section = pref;
        part = "";
        mark(row, pref, title);
        // У пошуку видно, до якого розділу належить рядок: «Вібрація» є в кожної тривоги.
        part = title;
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
        line.setBackgroundColor(Style.black(a) ? Style.fg(a) : 0x22808080);
        box.addView(line, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 1));
        cur = body;
        return body;
    }

    /** Back to the top level after a section. */
    void end() {
        cur = box;
        section = "";
        part = "";
    }

    Switch sw(String key, String label, boolean def, Runnable after) {
        Switch s = new Switch(a);
        s.setText(label);
        Style.text(s, 17);
        s.setMinHeight(dp(48));
        mark(s, key, label);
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
        Style.text(s, 17);
        s.setMinHeight(dp(48));
        mark(s, key, label);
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
                        focus(s);
                    })
                    .show();
        });
        cur.addView(s, full());
        return s;
    }

    EditText field(String key, String label, String def, int inputType, String hint) {
        TextView l = new TextView(a);
        l.setText(label);
        Style.text(l, 17);
        l.setPadding(0, dp(10), 0, 0);
        cur.addView(l, full());
        EditText e = new EditText(a);
        e.setId(View.generateViewId());
        l.setLabelFor(e.getId());
        e.setInputType(inputType);
        Style.text(e, 17);
        e.setMinHeight(dp(48));
        mark(e, key, label);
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
        Style.button(b, 17);
        b.setGravity(Gravity.CENTER_VERTICAL | Gravity.START);
        mark(b, key, label);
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
            show(new AlertDialog.Builder(a)
                    .setTitle(label)
                    .setSingleChoiceItems(names, sel, (d, w) -> {
                        Prefs.put(a, key, values[w]);
                        Diary.v(a, "Налаштування " + key + " = " + values[w]);
                        upd.run();
                        d.dismiss();
                        if (after != null) after.run();
                    })
                    .setNegativeButton(L.t(a, "cancel"), null), b);
        });
        cur.addView(b, full());
        return b;
    }

    /** Поле, яке нічого не зберігає саме. */
    EditText input(String label, String value, int inputType) {
        TextView l = new TextView(a);
        l.setText(label);
        Style.text(l, 17);
        l.setPadding(0, dp(10), 0, 0);
        cur.addView(l, full());
        EditText e = new EditText(a);
        e.setId(View.generateViewId());
        l.setLabelFor(e.getId());
        e.setInputType(inputType);
        Style.text(e, 17);
        e.setMinHeight(dp(48));
        e.setText(value);
        mark(e, label, null);
        cur.addView(e, full());
        return e;
    }

    /** Поле для числа з комою або крапкою. */
    EditText number(String label, String value) {
        EditText e = input(label, value, android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        return e;
    }

    /** Версія 8: межа цукру. На екрані в одиницях людини, у налаштуваннях завжди ммоль/л. Неможливе число не зберігається. */
    EditText level(String key, String label, String def, double min, double max) {
        TextView l = new TextView(a);
        l.setText(label);
        Style.text(l, 17);
        l.setPadding(0, dp(10), 0, 0);
        cur.addView(l, full());
        EditText e = new EditText(a);
        e.setId(View.generateViewId());
        l.setLabelFor(e.getId());
        e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        e.setKeyListener(android.text.method.DigitsKeyListener.getInstance("0123456789.,"));
        Style.text(e, 17);
        e.setMinHeight(dp(48));
        mark(e, key, label);
        final Runnable fill = () -> e.setText(Fmt.value(a, Prefs.dbl(a, key, Double.parseDouble(def))));
        fill.run();
        e.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                double v = Fmt.input(a, s.toString());
                if (Double.isNaN(v) || v < min - 0.03 || v > max + 0.03) return;
                // Те саме число після округлення на екрані не переписуємо.
                if (s.toString().equals(Fmt.value(a, Prefs.dbl(a, key, Double.parseDouble(def))))) return;
                Prefs.put(a, key, String.format(java.util.Locale.US, Fmt.mg(a) ? "%.3f" : "%.2f", v).replaceAll("0+$", "").replaceAll("\\.$", ".0"));
            }
        });
        e.setOnFocusChangeListener((v, has) -> {
            if (has) return;
            double x = Fmt.input(a, e.getText().toString());
            if (Double.isNaN(x) || x < min - 0.03 || x > max + 0.03) {
                fill.run();
                toast(L.t(a, "lv_bad", Fmt.value(a, min), Fmt.value(a, max)));
            }
        });
        cur.addView(e, full());
        return e;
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
