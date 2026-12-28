package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognitionSupport;
import android.speech.RecognitionSupportCallback;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;

/** Версія 8: відповідь на тривогу голосом. Черга дій і запобіжник — у VoiceFlow, слова — у Cmd. */
final class AlarmVoice {
    private static VoiceFlow flow;
    private static Ears ears;

    private AlarmVoice() {}

    static boolean mic(Context c) {
        return c.checkSelfPermission(Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean on(Context c, String t) {
        return Prefs.b(c, "al_voice", false) && Prefs.b(c, "al_" + t + "_voice", true) && mic(c) && Ears.available(c);
    }

    static void begin(Context c, String t) {
        cancel();
        if (!on(c, t)) return;
        int sec = Prefs.num(c, Alarms.nightNow(c, System.currentTimeMillis()) ? "al_voice_sec_night" : "al_voice_sec",
                Alarms.nightNow(c, System.currentTimeMillis()) ? 15 : 10);
        flow = new VoiceFlow(new Env(c, t), Math.max(3, Math.min(30, sec)), Prefs.num(c, "al_voice_tries", 3), Math.max(10, Prefs.num(c, "al_voice_gap", 20)));
        flow.begin();
    }

    static void cancel() {
        VoiceFlow f = flow;
        flow = null;
        if (f != null) f.cancel();
        if (ears != null) {
            ears.stop();
            ears = null;
        }
    }

    /** Фрази, які каже сама Ніка або які скрінрідер читає у вікні тривоги: це не відповідь людини. */
    static String[] own(Context c, String t) {
        List<String> l = new ArrayList<>();
        l.add(L.t(c, "vc_ask"));
        l.add(L.t(c, "vc_miss"));
        if (t != null) {
            l.add(Alarms.title(c, t));
            // Напис і слово «кнопка», як його додає скрінрідер.
            for (String b : L.t(c, "sr_button").split(",")) {
                l.add(L.t(c, "al_stop") + " " + b);
                for (int m : AlarmLogic.snooze(t)) l.add(L.t(c, "al_snooze", L.minutes(c, m)) + " " + b);
                for (int m : AlarmLogic.snooze(t)) l.add(L.t(c, "al_snooze", span(c, m)) + " " + b);
                l.add(L.t(c, "ov_say") + " " + b);
                l.add(L.t(c, "al_other") + " " + b);
            }
        }
        return l.toArray(new String[0]);
    }

    static String span(Context c, int m) {
        return m >= 60 && m % 60 == 0 ? L.hours(c, m / 60) : L.minutes(c, m);
    }

    static String[] mine(Context c, String key) {
        String s = Prefs.s(c, key, "").trim();
        return s.isEmpty() ? new String[0] : s.split("\\s*[,;\\n]\\s*");
    }

    static Cmd.Res parse(Context c, String t, List<String> variants) {
        Cmd.Res none = new Cmd.Res(Cmd.NONE);
        for (String v : variants) {
            Cmd.Res r = Cmd.alarm(L.code(c), v, own(c, t), mine(c, "al_voice_stop"), mine(c, "al_voice_snooze"));
            if (r.what != Cmd.NONE) return r;
        }
        return none;
    }

    /** Що зрозуміла: для «Спробувати» і для щоденника. */
    static String explain(Context c, Cmd.Res r) {
        switch (r.what) {
            case Cmd.STOP: return L.t(c, "al_stop");
            case Cmd.SNOOZE: return L.t(c, "al_snooze", span(c, r.minutes > 0 ? r.minutes : Prefs.num(c, "al_snooze_def", 15)));
            case Cmd.VALUE: return L.t(c, "speak");
            case Cmd.HELP: return L.t(c, "help_me");
            default: return L.t(c, "vc_none");
        }
    }

    static void beep(int stream) {
        try {
            final ToneGenerator g = new ToneGenerator(stream, 80);
            g.startTone(ToneGenerator.TONE_PROP_BEEP, 180);
            Alarms.H.postDelayed(g::release, 500);
        } catch (Exception ignored) {
        }
    }

    private static final class Env implements VoiceFlow.Env {
        private final Context c;
        private final String t;

        Env(Context c, String t) {
            this.c = c.getApplicationContext();
            this.t = t;
        }

        @Override public void post(Runnable r, long ms) { Alarms.H.postDelayed(r, ms); }
        @Override public boolean ready() { return AlarmActivity.front() != null; }
        @Override public void openWindow() {
            try {
                c.startActivity(new Intent(c, AlarmActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            } catch (Exception e) {
                log("Голос: вікно " + e);
            }
        }
        @Override public void pause() {
            Alarms.holdAutoStop();
            AlarmPlayer.pause();
        }
        @Override public void resume() {
            AlarmPlayer.resume(c);
            Alarms.releaseAutoStop();
        }
        @Override public void say(String key, Runnable done) { Speaker.get(c).speakAlarm(L.t(c, key), done); }
        @Override public void beep() { AlarmVoice.beep(AudioManager.STREAM_ALARM); }
        @Override public void listen(VoiceFlow.Ear e) {
            Activity a = AlarmActivity.front();
            if (a == null) {
                e.end(false);
                return;
            }
            if (ears == null) ears = new Ears(c);
            ears.start(e);
        }
        @Override public void stopListening() { if (ears != null) ears.stop(); }
        @Override public Cmd.Res parse(List<String> v) {
            Cmd.Res r = AlarmVoice.parse(c, t, v);
            log("Голос: почула " + v + ", команда: " + r.what + (r.minutes > 0 ? " на " + r.minutes : ""));
            return r;
        }
        @Override public void value(Runnable done) {
            Reading r = Core.last(c);
            Speaker.get(c).speakAlarm(r == null ? L.t(c, "no_data_yet") : Core.phrase(c, r, true), done);
        }
        @Override public void log(String s) { Diary.log(c, s); }

        @Override
        public boolean run(Cmd.Res r) {
            if (r.what == Cmd.STOP) {
                Alarms.stop(c);
                Speaker.get(c).speakAlarm(L.t(c, "vc_stopped"), null);
                return true;
            }
            if (r.what == Cmd.SNOOZE) {
                int want = r.minutes > 0 ? r.minutes : Alarms.defaultSnooze(c, t), max = AlarmLogic.maxSnooze(t), m = Math.min(want, max);
                Alarms.snooze(c, m);
                String s = want > max ? L.t(c, t.equals("ulow") ? "vc_cap_ulow" : "vc_cap", span(c, m)) : L.t(c, "vc_snoozed", span(c, m));
                Speaker.get(c).speakAlarm(s, null);
                return true;
            }
            if (r.what == Cmd.HELP) {
                if (!Family.ready(c)) {
                    Speaker.get(c).speakAlarm(L.t(c, "fam_none"), null);
                    return false;
                }
                Alarms.stop(c);
                Family.bad(c);
                return true;
            }
            return false;
        }
    }
}

/** Обгортка розпізнавання мовлення. Лише з головного потоку. */
final class Ears {
    private final Context c;
    private SpeechRecognizer sr;
    private boolean onDevice;
    private int gen;

    Ears(Context c) {
        this.c = c.getApplicationContext();
    }

    static boolean available(Context c) {
        try {
            return SpeechRecognizer.isRecognitionAvailable(c) || Build.VERSION.SDK_INT >= 31 && SpeechRecognizer.isOnDeviceRecognitionAvailable(c);
        } catch (Exception e) {
            return false;
        }
    }

    static Intent intent(Context c) {
        return new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                .putExtra(RecognizerIntent.EXTRA_LANGUAGE, L.locale(c).toLanguageTag())
                .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, c.getPackageName())
                .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                .putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5);
    }

    private static String key(Context c) {
        return "st_ears_" + L.code(c);
    }

    /** Чи знає розпізнавання в самому телефоні мову програми; відповідь запам'ятовується заздалегідь. */
    static void learn(Context c0) {
        final Context c = c0.getApplicationContext();
        if (Build.VERSION.SDK_INT < 33 || !AlarmVoice.mic(c)) return;
        try {
            if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(c)) return;
            final SpeechRecognizer s = SpeechRecognizer.createOnDeviceSpeechRecognizer(c);
            s.checkRecognitionSupport(intent(c), c.getMainExecutor(), new RecognitionSupportCallback() {
                @Override public void onSupportResult(RecognitionSupport r) {
                    boolean ok = false;
                    for (String l : r.getInstalledOnDeviceLanguages()) ok |= l.toLowerCase(java.util.Locale.ROOT).startsWith(L.code(c));
                    Prefs.put(c, key(c), ok ? "yes" : "no");
                    Diary.v(c, "Розпізнавання в телефоні знає мову: " + Core.yes(ok));
                    s.destroy();
                }
                @Override public void onError(int e) { s.destroy(); }
            });
        } catch (Exception e) {
            Diary.v(c, "Розпізнавання в телефоні: " + e);
        }
    }

    private boolean wantDevice() {
        if (Build.VERSION.SDK_INT < 31 || !SpeechRecognizer.isOnDeviceRecognitionAvailable(c)) return false;
        if (!SpeechRecognizer.isRecognitionAvailable(c)) return true;
        String k = Prefs.s(c, key(c), "");
        // На Android 12 перевірити мову наперед не можна: пробуємо, а після відмови більше не пробуємо.
        return k.equals("yes") || k.isEmpty() && Build.VERSION.SDK_INT < 33;
    }

    void start(VoiceFlow.Ear e) {
        final int g = ++gen;
        try {
            if (sr == null) {
                onDevice = wantDevice();
                sr = onDevice && Build.VERSION.SDK_INT >= 31 ? SpeechRecognizer.createOnDeviceSpeechRecognizer(c) : SpeechRecognizer.createSpeechRecognizer(c);
            } else sr.cancel();
            sr.setRecognitionListener(new RecognitionListener() {
                private boolean over;
                @Override public void onReadyForSpeech(Bundle b) { }
                @Override public void onBeginningOfSpeech() { if (g == gen && !over) e.speaking(true); }
                @Override public void onRmsChanged(float v) { }
                @Override public void onBufferReceived(byte[] b) { }
                @Override public void onEndOfSpeech() { }
                @Override public void onPartialResults(Bundle b) {
                    List<String> l = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (g == gen && !over && l != null && !l.isEmpty() && !l.get(0).isEmpty()) e.speaking(true);
                }
                @Override public void onEvent(int t, Bundle b) { }
                @Override public void onResults(Bundle b) {
                    if (g != gen || over) return;
                    over = true;
                    List<String> l = b == null ? null : b.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                    if (l == null || l.isEmpty()) e.end(false);
                    else e.text(l);
                }
                @Override public void onError(int code) {
                    if (g != gen || over) return;
                    over = true;
                    if (code != SpeechRecognizer.ERROR_NO_MATCH && code != SpeechRecognizer.ERROR_SPEECH_TIMEOUT) {
                        Diary.log(c, "Розпізнавання: помилка " + code + (onDevice ? " (у телефоні)" : ""));
                        destroy();
                    }
                    if (code == SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS) {
                        e.end(true);
                        return;
                    }
                    if (code == 12 || code == 13) { // мови немає
                        if (onDevice && SpeechRecognizer.isRecognitionAvailable(c)) Prefs.put(c, key(c), "no");
                        else {
                            e.end(true);
                            return;
                        }
                    }
                    e.end(false);
                }
            });
            sr.startListening(intent(c));
        } catch (Exception x) {
            Diary.log(c, "Розпізнавання: " + x);
            destroy();
            e.end(x instanceof SecurityException);
        }
    }

    void stop() {
        gen++;
        destroy();
    }

    private void destroy() {
        SpeechRecognizer s = sr;
        sr = null;
        if (s == null) return;
        try { s.cancel(); } catch (Exception ignored) { }
        try { s.destroy(); } catch (Exception ignored) { }
    }

    /** Один раз почути фразу після натискання. cb отримує варіанти або порожній список. Повертає дію «перестати слухати». */
    static Runnable once(Activity a, int sec, Consumer<List<String>> cb) {
        final Ears e = new Ears(a);
        final boolean[] done = {false}, talk = {false};
        final Runnable[] stop = new Runnable[1];
        final Consumer<List<String>> finish = l -> {
            if (done[0]) return;
            done[0] = true;
            e.stop();
            cb.accept(l);
        };
        stop[0] = () -> {
            done[0] = true;
            e.stop();
        };
        final Runnable[] hear = new Runnable[1];
        hear[0] = () -> {
            if (done[0]) return;
            e.start(new VoiceFlow.Ear() {
                @Override public void speaking(boolean on) { talk[0] = on; }
                @Override public void text(List<String> v) { finish.accept(v); }
                @Override public void end(boolean fatal) {
                    talk[0] = false;
                    if (fatal) finish.accept(Collections.emptyList());
                    else if (!done[0]) Alarms.H.postDelayed(hear[0], 300);
                }
            });
        };
        AlarmVoice.beep(AudioManager.STREAM_MUSIC);
        Alarms.H.postDelayed(hear[0], 350);
        Alarms.H.postDelayed(() -> {
            if (talk[0]) Alarms.H.postDelayed(() -> finish.accept(Collections.emptyList()), 6000);
            else finish.accept(Collections.emptyList());
        }, sec * 1000L + 350);
        return stop[0];
    }
}
