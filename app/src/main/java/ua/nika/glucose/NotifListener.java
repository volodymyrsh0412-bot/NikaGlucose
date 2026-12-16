package ua.nika.glucose;

import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;

/** Запасний спосіб: читає текст сповіщення Juggluco, якщо трансляція не працює. */
public class NotifListener extends NotificationListenerService {
    static final String JUGGLUCO = "tk.glucodata";

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            if (sbn == null || !JUGGLUCO.equals(sbn.getPackageName())) return;
            if (!Prefs.b(this, "notif_fallback", false)) return;
            Notification n = sbn.getNotification();
            Bundle e = n.extras;
            StringBuilder sb = new StringBuilder();
            if (e != null) {
                for (String k : new String[]{Notification.EXTRA_TITLE, Notification.EXTRA_TEXT,
                        Notification.EXTRA_BIG_TEXT, Notification.EXTRA_SUB_TEXT}) {
                    CharSequence cs = e.getCharSequence(k);
                    if (cs != null) sb.append(cs).append(' ');
                }
            }
            if (n.tickerText != null) sb.append(n.tickerText);
            String s = sb.toString().trim();
            Diary.v(this, "Сповіщення Juggluco: «" + s + "»");
            Reading r = Parse.fromText(s, "сповіщення");
            if (r == null) {
                Diary.v(this, "У сповіщенні Juggluco не знайшла число");
                return;
            }
            Core.onReading(this, r, null);
        } catch (Exception ex) {
            Diary.log(this, "Читання сповіщення: помилка " + ex);
        }
    }
}
