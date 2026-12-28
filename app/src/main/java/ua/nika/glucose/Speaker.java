package ua.nika.glucose;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFocusRequest;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Озвучення через синтезатор мовлення телефона. */
final class Speaker {
    private static final int PENDING = -99;
    private static Speaker inst;

    private final Context ctx;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final AudioManager am;
    private final List<Object[]> pending = new ArrayList<>();
    private final Map<String, Runnable> waiting = new HashMap<>();

    private TextToSpeech tts;
    private String engine;
    private int status = PENDING;
    private int langResult = 0;
    private String langApplied = "";
    private AudioFocusRequest focus;

    static synchronized Speaker get(Context c) {
        if (inst == null) inst = new Speaker(c.getApplicationContext());
        return inst;
    }

    private Speaker(Context c) {
        ctx = c;
        am = (AudioManager) c.getSystemService(Context.AUDIO_SERVICE);
    }

    void warm() {
        h.post(this::ensure);
    }

    private void ensure() {
        String want = Prefs.s(ctx, "tts_engine", "");
        if (tts != null && want.equals(engine) && status != TextToSpeech.ERROR) return;
        if (tts != null) {
            try { tts.shutdown(); } catch (Exception ignored) { }
        }
        engine = want;
        status = PENDING;
        Diary.log(ctx, "Синтезатор: запуск " + (want.isEmpty() ? "(системний за замовчуванням)" : want));
        final TextToSpeech[] holder = new TextToSpeech[1];
        TextToSpeech.OnInitListener l = st -> h.post(() -> onInitFor(holder[0], st));
        holder[0] = want.isEmpty() ? new TextToSpeech(ctx, l) : new TextToSpeech(ctx, l, want);
        tts = holder[0];
    }

    private void onInitFor(TextToSpeech t, int st) {
        if (t == null || t != tts) return;
        status = st;
        if (st == TextToSpeech.SUCCESS) {
            applyLanguage(t);
            t.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                @Override public void onStart(String id) { }
                @Override public void onDone(String id) { finish(id); }
                @Override @SuppressWarnings("deprecation") public void onError(String id) { finish(id); }
                @Override public void onError(String id, int code) {
                    Diary.log(ctx, "Синтезатор: помилка мовлення " + code);
                    finish(id);
                }
            });
            Diary.log(ctx, "Синтезатор готовий, мова " + langApplied + ": " + langText(langResult));
        } else {
            Diary.log(ctx, "Синтезатор не запустився (код " + st + ")");
        }
        List<Object[]> copy = new ArrayList<>(pending);
        pending.clear();
        for (Object[] p : copy) doSpeak((String) p[0], (Runnable) p[1], (Integer) p[2]);
    }

    /** Version 5: the voice for the language of the app. */
    private void applyLanguage(TextToSpeech t) {
        langApplied = L.code(ctx);
        try { langResult = t.setLanguage(L.locale(ctx)); } catch (Exception e) { langResult = -3; }
    }

    private static String langText(int r) {
        if (r == TextToSpeech.LANG_MISSING_DATA) return "немає голосових даних";
        if (r == TextToSpeech.LANG_NOT_SUPPORTED) return "не підтримується";
        if (r < 0) return "помилка " + r;
        return "є";
    }

    void speak(String text, Runnable onDone) {
        speak(text, onDone, -1);
    }

    /** Version 4: the alarm speaks through the alarm sound, heard also in silent and Do not disturb. */
    void speakAlarm(String text, Runnable onDone) {
        speak(text, onDone, AudioAttributes.USAGE_ALARM);
    }

    /** Версія 8: сказати одразу, перервавши попередню фразу (палець веде по графіку). */
    void now(String text) {
        h.post(() -> {
            ensure();
            if (status != TextToSpeech.SUCCESS || tts == null) return;
            try {
                if (!L.code(ctx).equals(langApplied)) applyLanguage(tts);
                tts.setAudioAttributes(new AudioAttributes.Builder().setUsage(usage()).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build());
                tts.speak(text, TextToSpeech.QUEUE_FLUSH, new Bundle(), "n" + System.nanoTime());
                // Фрази, які перервано, мають свої подальші дії: виконати їх.
                for (String id : new ArrayList<>(waiting.keySet())) finish(id);
            } catch (Exception e) {
                Diary.log(ctx, "Синтезатор: помилка " + e);
            }
        });
    }

    private void speak(String text, Runnable onDone, int usage) {
        h.post(() -> {
            ensure();
            if (status == PENDING) {
                pending.add(new Object[]{text, onDone, usage});
                return;
            }
            doSpeak(text, onDone, usage);
        });
    }

    private int usage() {
        switch (Prefs.s(ctx, "tts_stream", "access")) {
            case "media": return AudioAttributes.USAGE_MEDIA;
            case "notif": return AudioAttributes.USAGE_NOTIFICATION;
            default: return AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY;
        }
    }

    private void doSpeak(String text, Runnable onDone, int usageOverride) {
        if (status != TextToSpeech.SUCCESS || tts == null) {
            Diary.log(ctx, "Синтезатор не готовий, не сказала: " + text);
            Core.run(onDone);
            return;
        }
        try {
            if (!L.code(ctx).equals(langApplied)) applyLanguage(tts);
            tts.setSpeechRate((float) Prefs.dbl(ctx, "tts_rate", 1.0));
            AudioAttributes aa = new AudioAttributes.Builder()
                    .setUsage(usageOverride >= 0 ? usageOverride : usage())
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            tts.setAudioAttributes(aa);
            requestFocus(aa);
            String id = "u" + System.nanoTime();
            if (onDone != null) waiting.put(id, onDone);
            int r = tts.speak(text, TextToSpeech.QUEUE_ADD, new Bundle(), id);
            Diary.log(ctx, "Кажу: «" + text + "»" + (r == TextToSpeech.SUCCESS ? "" : " (помилка " + r + ")"));
            if (r != TextToSpeech.SUCCESS) finish(id);
            else h.postDelayed(() -> finish(id), 20000);
        } catch (Exception e) {
            Diary.log(ctx, "Синтезатор: помилка " + e);
            Core.run(onDone);
        }
    }

    private void requestFocus(AudioAttributes aa) {
        try {
            if (focus == null) {
                focus = new AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
                        .setAudioAttributes(aa)
                        .build();
                am.requestAudioFocus(focus);
            }
        } catch (Exception ignored) {
        }
    }

    private void finish(String id) {
        h.post(() -> {
            Runnable r = waiting.remove(id);
            if (r != null) {
                try { r.run(); } catch (Exception ignored) { }
            }
            if (waiting.isEmpty() && (tts == null || !tts.isSpeaking())) abandon();
        });
    }

    private void abandon() {
        try {
            if (focus != null) am.abandonAudioFocusRequest(focus);
        } catch (Exception ignored) {
        }
        focus = null;
    }

    List<TextToSpeech.EngineInfo> engines() {
        if (tts == null || status != TextToSpeech.SUCCESS) return Collections.emptyList();
        try { return tts.getEngines(); } catch (Exception e) { return Collections.emptyList(); }
    }

    String statusText() {
        String st = status == PENDING ? "запускається" : status == TextToSpeech.SUCCESS ? "готовий" : "помилка " + status;
        String name = engine == null ? "ще не запускався" : engine.isEmpty() ? "системний" : engine;
        if (tts != null && status == TextToSpeech.SUCCESS && (engine == null || engine.isEmpty())) {
            try { name = "системний (" + tts.getDefaultEngine() + ")"; } catch (Exception ignored) { }
        }
        return name + ", " + st + (status == TextToSpeech.SUCCESS ? ", мова " + langApplied + ": " + langText(langResult) : "");
    }
}
