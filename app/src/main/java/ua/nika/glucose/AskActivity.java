package ua.nika.glucose;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.TextView;

import java.util.List;

/** Версія 8: «Запитати». Мікрофон вмикається лише після натискання (кнопка, ярлик або «Запитати ще»). */
public class AskActivity extends BaseActivity {
    private TextView heard, answer;
    private Runnable stop;
    private Ui ui;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(L.t(this, "ask"));
        ui = new Ui(this);
        ui.header(L.t(this, "ask"));
        ui.button(L.t(this, "ask_again"), R.drawable.ic_mic, this::listen);
        heard = ui.text("");
        answer = ui.text("");
        Style.text(answer, 22);
        ui.section("ask_ex", L.t(this, "ask_examples"), R.drawable.ic_help, false);
        ui.text(L.t(this, "ask_help"));
        ui.end();
        setContentView(ui.root);
        if (b == null) ui.root.postDelayed(this::listen, 1200);
    }

    private void listen() {
        if (stop != null) stop.run();
        if (!AlarmVoice.mic(this)) {
            requestPermissions(new String[]{Manifest.permission.RECORD_AUDIO}, 7);
            return;
        }
        if (!Ears.available(this)) {
            answer.setText(L.t(this, "vc_no_rec"));
            Speaker.get(this).speak(L.t(this, "vc_no_rec"), null);
            return;
        }
        heard.setText(L.t(this, "listening"));
        stop = Ears.once(this, 8, this::got);
    }

    @Override
    public void onRequestPermissionsResult(int code, String[] p, int[] r) {
        super.onRequestPermissionsResult(code, p, r);
        if (r.length > 0 && r[0] == PackageManager.PERMISSION_GRANTED) listen();
        else answer.setText(L.t(this, "ask_no_mic"));
    }

    private void got(List<String> v) {
        stop = null;
        if (v.isEmpty()) {
            say(L.t(this, "vc_miss"));
            return;
        }
        String s = v.get(0);
        int q = Cmd.Q_NONE;
        for (String x : v) if ((q = Cmd.question(L.code(this), x)) != Cmd.Q_NONE) {
            s = x;
            break;
        }
        heard.setText(L.t(this, "vc_heard", s));
        if (q == Cmd.Q_EVENT) {
            answer.setText("");
            Pages.saveSpoken(this, s, x -> say(x));
            return;
        }
        say(q == Cmd.Q_NONE ? L.t(this, "ask_unknown") + " " + L.t(this, "ask_help") : Ask.answer(this, q));
    }

    private void say(String s) {
        answer.setText(s);
        Speaker.get(this).speak(s, null);
    }

    @Override
    protected void onPause() {
        if (stop != null) stop.run();
        stop = null;
        super.onPause();
    }
}
