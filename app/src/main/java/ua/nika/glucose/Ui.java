package ua.nika.glucose;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import java.io.File;

/** Прості доступні елементи: заголовок, текст, кнопка, перемикач, поле, вибір зі списку. */
final class Ui {
    final Activity a;
    final ScrollView root;
    final LinearLayout box;

    Ui(Activity a) {
        this.a = a;
        root = new ScrollView(a);
        box = new LinearLayout(a);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(16);
        box.setPadding(p, p, p, p);
        root.addView(box);
    }

    int dp(int v) {
        return Math.round(v * a.getResources().getDisplayMetrics().density);
    }

    private LinearLayout.LayoutParams full() {
        return new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    TextView header(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(22);
        t.setPadding(0, dp(14), 0, dp(6));
        if (Build.VERSION.SDK_INT >= 28) t.setAccessibilityHeading(true);
        box.addView(t);
        return t;
    }

    TextView text(String s) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(17);
        t.setPadding(0, dp(4), 0, dp(4));
        box.addView(t, full());
        return t;
    }

    Button button(String s, Runnable r) {
        Button b = new Button(a);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(v -> {
            if (r != null) r.run();
        });
        box.addView(b, full());
        return b;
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
        box.addView(s, full());
        return s;
    }

    EditText field(String key, String label, String def, int inputType, String hint) {
        TextView l = new TextView(a);
        l.setText(label);
        l.setTextSize(17);
        l.setPadding(0, dp(10), 0, 0);
        box.addView(l, full());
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
        box.addView(e, full());
        return e;
    }

    Button choice(String key, String label, String[] names, String[] values, String def, Runnable after) {
        Button b = new Button(a);
        b.setAllCaps(false);
        Runnable upd = () -> {
            String cur = Prefs.s(a, key, def);
            String nm = cur;
            for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) nm = names[i];
            b.setText(label + ": " + nm);
        };
        upd.run();
        b.setOnClickListener(v -> {
            String cur = Prefs.s(a, key, def);
            int sel = -1;
            for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
            new AlertDialog.Builder(a)
                    .setTitle(label)
                    .setSingleChoiceItems(names, sel, (d, w) -> {
                        Prefs.put(a, key, values[w]);
                        Diary.v(a, "Налаштування " + key + " = " + values[w]);
                        upd.run();
                        d.dismiss();
                        if (after != null) after.run();
                    })
                    .setNegativeButton("Скасувати", null)
                    .show();
        });
        box.addView(b, full());
        return b;
    }

    void toast(String s) {
        Toast.makeText(a, s, Toast.LENGTH_LONG).show();
    }

    void alert(String title, String msg) {
        new AlertDialog.Builder(a).setTitle(title).setMessage(msg).setPositiveButton("Добре", null).show();
    }

    static void share(Activity a, File f, String mime) {
        Uri u = FileProvider.getUriForFile(a, a.getPackageName() + ".files", f);
        Intent i = new Intent(Intent.ACTION_SEND)
                .setType(mime)
                .putExtra(Intent.EXTRA_STREAM, u)
                .putExtra(Intent.EXTRA_SUBJECT, f.getName())
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        a.startActivity(Intent.createChooser(i, "Поділитися"));
    }
}
