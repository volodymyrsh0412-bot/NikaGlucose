package ua.nika.glucose;

import android.app.Activity;
import android.os.Bundle;

/** Невидиме вікно: каже цукор і закривається (іконка і ярлик «Сказати цукор»). */
public class SpeakNowActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        Core.speakNow(getApplicationContext(), null);
        finish();
    }
}
