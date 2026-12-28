package ua.nika.glucose;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

import java.util.List;

/** Версія 8: графік словами, звуком і списком. */
final class Graphs {
    private static AudioTrack track;

    private Graphs() {}

    /** «За 3 години від 4,8 до 9,1. Найвищий о 14:10. Зараз повільно падає». */
    static String words(Context c, List<Reading> l, int hours) {
        String span = L.hours(c, hours);
        if (l.isEmpty()) return L.t(c, "gr_empty", span);
        Reading min = l.get(0), max = min;
        for (Reading r : l) {
            if (r.mmol < min.mmol) min = r;
            if (r.mmol > max.mmol) max = r;
        }
        String s = L.t(c, "gr_words", span, Fmt.value(c, min.mmol), Fmt.value(c, max.mmol), Fmt.time(max.time));
        Reading last = l.get(l.size() - 1);
        if (last.trend != Trend.NONE && System.currentTimeMillis() - last.time < 15 * 60_000L) s += " " + L.t(c, "gr_now", Trend.words(c, last.trend));
        return s;
    }

    /** Зіграти графік. false — даних немає або звучить тривога. */
    static synchronized boolean play(Context c, int hours, int seconds) {
        silence();
        if (Alarms.sounding != null) return false;
        long now = System.currentTimeMillis(), from = now - hours * 3600_000L;
        List<Reading> l = Look.recent(c, hours);
        if (l.size() < 2) return false;
        short[] pcm = GraphTone.pcm(l, from, now, seconds, Look.low(c), Look.high(c));
        try {
            track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    .setAudioFormat(new AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_16BIT).setSampleRate(GraphTone.RATE).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
                    .setTransferMode(AudioTrack.MODE_STATIC).setBufferSizeInBytes(pcm.length * 2).build();
            track.write(pcm, 0, pcm.length);
            track.play();
            final AudioTrack t = track;
            Alarms.H.postDelayed(() -> { synchronized (Graphs.class) { if (track == t) silence(); } }, seconds * 1000L + 500);
            return true;
        } catch (Exception e) {
            Diary.log(c, "Графік звуком: " + e);
            silence();
            return false;
        }
    }

    static synchronized void silence() {
        AudioTrack t = track;
        track = null;
        if (t == null) return;
        try { t.stop(); } catch (Exception ignored) { }
        try { t.release(); } catch (Exception ignored) { }
    }
}
