package ua.nika.glucose;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.speech.tts.TextToSpeech;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

/** Сторінки налаштувань, діагностики і довідки. */
public class PageActivity extends Activity {
    private Ui ui;
    private TextView report;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        ui = new Ui(this);
        String p = getIntent().getStringExtra("page");
        if (p == null) p = "speech";
        switch (p) {
            case "quiet": quiet(); break;
            case "forward": forward(); break;
            case "update": update(); break;
            case "diag": diag(); break;
            case "diary": diary(); break;
            case "help": help(); break;
            default: speech(); break;
        }
        setContentView(ui.root);
    }

    // ---------- Озвучення ----------

    private void speech() {
        setTitle("Озвучення");
        ui.header("Озвучення");
        ui.sw("speak_enabled", "Озвучувати нові значення", true, null);
        ui.choice("speak_interval", "Як часто говорити",
                new String[]{"Кожне нове значення", "Раз на 2 хвилини", "Раз на 3 хвилини", "Раз на 5 хвилин", "Раз на 10 хвилин",
                        "Раз на 15 хвилин", "Раз на 20 хвилин", "Раз на 30 хвилин", "Раз на 45 хвилин", "Раз на годину"},
                new String[]{"0", "2", "3", "5", "10", "15", "20", "30", "45", "60"}, "0", null);
        ui.sw("speak_on_trend", "Також казати одразу, коли змінився тренд", true, null);
        ui.choice("speak_step", "Також казати одразу, коли значення змінилось на",
                new String[]{"Не використовувати", "0,5", "1", "1,5", "2"},
                new String[]{"0", "0.5", "1", "1.5", "2"}, "0", null);
        ui.sw("speak_trend", "Казати тренд (росте, стабільно, падає)", true, null);
        ui.sw("speak_age", "Казати, скільки хвилин тому, якщо значення старше 3 хвилин", true, null);
        ui.choice("units", "Одиниці", new String[]{"ммоль/л", "мг/дл"}, new String[]{"mmol", "mg"}, "mmol", null);
        ui.choice("nodata_min", "Попередити, якщо немає даних",
                new String[]{"Не попереджати", "Через 10 хвилин", "Через 15 хвилин", "Через 20 хвилин", "Через 30 хвилин", "Через годину"},
                new String[]{"0", "10", "15", "20", "30", "60"}, "15", null);

        ui.header("Голос");
        final Button[] eng = new Button[1];
        eng[0] = ui.button(engineLabel(), () -> pickEngine(eng[0]));
        ui.choice("tts_rate", "Швидкість мовлення",
                new String[]{"0,7", "0,85", "1 (звичайна)", "1,2", "1,4", "1,7", "2"},
                new String[]{"0.7", "0.85", "1.0", "1.2", "1.4", "1.7", "2.0"}, "1.0", null);
        ui.choice("tts_stream", "Гучність як у",
                new String[]{"Скрінрідера (спеціальні можливості)", "Медіа", "Сповіщень"},
                new String[]{"access", "media", "notif"}, "access", null);
        ui.button("Перевірити голос", () -> Speaker.get(this).speak("Перевірка. 9,1, повільно росте", null));
        ui.sw("speak_icon", "Окрема іконка «Сказати цукор» серед додатків", true, () -> {
            boolean on = Prefs.b(this, "speak_icon", true);
            getPackageManager().setComponentEnabledSetting(
                    new ComponentName(getPackageName(), "ua.nika.glucose.SpeakLauncher"),
                    on ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                    PackageManager.DONT_KILL_APP);
        });
        Speaker.get(this).warm();
    }

    private String engineLabel() {
        String cur = Prefs.s(this, "tts_engine", "");
        String name = cur.isEmpty() ? "системний за замовчуванням" : cur;
        for (TextToSpeech.EngineInfo e : Speaker.get(this).engines()) if (e.name.equals(cur)) name = e.label;
        return "Синтезатор мовлення: " + name;
    }

    private void pickEngine(Button b) {
        List<TextToSpeech.EngineInfo> list = Speaker.get(this).engines();
        if (list.isEmpty()) {
            Speaker.get(this).warm();
            ui.toast("Синтезатор ще запускається, натисніть ще раз за секунду");
            return;
        }
        String[] names = new String[list.size() + 1], values = new String[list.size() + 1];
        names[0] = "Системний за замовчуванням";
        values[0] = "";
        for (int i = 0; i < list.size(); i++) {
            names[i + 1] = list.get(i).label;
            values[i + 1] = list.get(i).name;
        }
        String cur = Prefs.s(this, "tts_engine", "");
        int sel = 0;
        for (int i = 0; i < values.length; i++) if (values[i].equals(cur)) sel = i;
        new AlertDialog.Builder(this).setTitle("Синтезатор мовлення")
                .setSingleChoiceItems(names, sel, (d, w) -> {
                    Prefs.put(this, "tts_engine", values[w]);
                    Diary.log(this, "Вибрано синтезатор: " + (values[w].isEmpty() ? "системний" : values[w]));
                    b.setText("Синтезатор мовлення: " + names[w]);
                    d.dismiss();
                    Speaker.get(this).warm();
                })
                .setNegativeButton("Скасувати", null).show();
    }

    // ---------- Тихі години ----------

    private void quiet() {
        setTitle("Тихі години");
        ui.header("Тихі години");
        ui.text("У тихі години нові значення не озвучуються. На запит «Сказати цукор» додаток відповідає завжди. Час пишіть так: 22:00.");
        int timeType = InputType.TYPE_CLASS_DATETIME | InputType.TYPE_DATETIME_VARIATION_TIME;
        ui.sw("quiet_on", "Увімкнути тихі години", false, null);
        ui.field("quiet_from", "Тихо з (будні)", "22:00", timeType, "22:00");
        ui.field("quiet_to", "Тихо до (будні)", "07:00", timeType, "07:00");
        ui.header("Вихідні");
        ui.text("Окремий час для ночей, після яких настає субота або неділя.");
        ui.sw("quiet_we_on", "Окремий час на вихідні", false, null);
        ui.field("quiet_we_from", "Тихо з (вихідні)", "23:00", timeType, "23:00");
        ui.field("quiet_we_to", "Тихо до (вихідні)", "09:00", timeType, "09:00");
        ui.button("Перевірити: зараз тихі години?", () -> ui.toast(Quiet.now(this) ? "Так, зараз тихі години" : "Ні, зараз не тихі години"));
    }

    // ---------- Пересилання ----------

    private void forward() {
        setTitle("Пересилання");
        int dec = InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL;
        ui.header("Межі");
        ui.text("Межі в ммоль/л. Нижче чи вище за них родичам іде попередження.");
        ui.field("low", "Низький цукор, нижче ніж", "3.9", dec, "3.9");
        ui.field("high", "Високий цукор, вище ніж", "10.0", dec, "10.0");
        ui.sw("back_normal", "Повідомити, коли цукор повернувся в норму", true, null);

        ui.header("Telegram");
        ui.text("1. У Telegram відкрийте @BotFather, надішліть /newbot і скопіюйте токен.\n"
                + "2. Родич відкриває вашого бота і натискає «Почати» (/start).\n"
                + "3. Тут натисніть «Знайти chat id» і виберіть родича.\n"
                + "Кілька chat id пишіть через кому.");
        ui.sw("tg_on", "Надсилати в Telegram", false, null);
        ui.field("tg_token", "Токен бота", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, "123456:ABC...");
        EditText chat = ui.field("tg_chat", "Chat id (через кому)", "", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS, null);
        ui.button("Знайти chat id", () -> {
            ui.toast("Шукаю…");
            Core.NET.execute(() -> {
                try {
                    List<String[]> l = Forwarder.findChats(this);
                    runOnUiThread(() -> showChats(l, chat));
                } catch (Exception e) {
                    runOnUiThread(() -> ui.alert("Помилка", e.getMessage()));
                }
            });
        });
        ui.sw("tg_alerts", "Попередження про низький і високий цукор", true, null);
        ui.choice("tg_repeat", "Повторювати попередження не частіше ніж",
                new String[]{"Раз на 15 хвилин", "Раз на 30 хвилин", "Раз на годину", "Раз на 2 години"},
                new String[]{"15", "30", "60", "120"}, "30", null);
        ui.choice("tg_interval", "Регулярно надсилати значення",
                new String[]{"Ні, тільки попередження", "Кожні 15 хвилин", "Кожні 30 хвилин", "Щогодини", "Кожні 2 години", "Кожні 3 години", "Кожні 6 годин"},
                new String[]{"0", "15", "30", "60", "120", "180", "360"}, "0", null);
        ui.button("Надіслати перевірку в Telegram", () -> {
            ui.toast("Надсилаю…");
            Core.NET.execute(() -> {
                boolean ok = Forwarder.tg(this, "✅ Перевірка з Ніки Глюкози");
                runOnUiThread(() -> ui.alert("Telegram", ok ? "Надіслано." : "Не вдалося: " + Prefs.s(this, "st_tg_result", "")));
            });
        });

        ui.header("SMS");
        ui.text("SMS надходять тільки при низькому чи високому цукрі та при поверненні в норму. Кожне SMS оплачується за вашим тарифом.");
        ui.sw("sms_on", "Надсилати SMS", false, () -> {
            if (Prefs.b(this, "sms_on", false) && checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED)
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 2);
        });
        ui.field("sms_numbers", "Номери телефонів (через кому)", "", InputType.TYPE_CLASS_PHONE, "+380...");
        ui.choice("sms_repeat", "Повторювати SMS не частіше ніж",
                new String[]{"Раз на 30 хвилин", "Раз на годину", "Раз на 2 години", "Раз на 4 години"},
                new String[]{"30", "60", "120", "240"}, "30", null);
        ui.button("Надіслати перевірочне SMS", () -> {
            if (checkSelfPermission(Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.SEND_SMS}, 2);
                return;
            }
            boolean ok = Forwarder.sms(this, "Перевірка з Ніки Глюкози");
            ui.alert("SMS", ok ? "Надіслано." : "Не вдалося: " + Prefs.s(this, "st_sms_result", ""));
        });
    }

    private void showChats(List<String[]> l, EditText field) {
        if (l.isEmpty()) {
            ui.alert("Нікого не знайдено", "Хай родич відкриє бота і натисне «Почати». Потім натисніть «Знайти chat id» ще раз.");
            return;
        }
        String[] items = new String[l.size()];
        for (int i = 0; i < l.size(); i++) items[i] = l.get(i)[1] + " (" + l.get(i)[0] + ")";
        new AlertDialog.Builder(this).setTitle("Додати chat id")
                .setItems(items, (d, w) -> {
                    String id = l.get(w)[0];
                    String cur = field.getText().toString().trim();
                    if (!(", " + cur.replace(" ", "") + ",").contains("," + id + ",")) {
                        field.setText(cur.isEmpty() ? id : cur + ", " + id);
                    }
                    ui.toast("Додано " + l.get(w)[1]);
                })
                .setNegativeButton("Скасувати", null).show();
    }

    // ---------- Оновлення ----------

    private void update() {
        setTitle("Оновлення");
        ui.header("Оновлення");
        ui.text("Встановлена версія: " + BuildConfig.VERSION_CODE);
        ui.sw("upd_auto", "Перевіряти оновлення автоматично (раз на 6 годин)", true, null);
        ui.button("Перевірити оновлення зараз", () -> startActivity(new Intent(this, UpdateActivity.class)));
        long uc = Prefs.l(this, "st_upd_check", 0);
        ui.text("Остання перевірка: " + (uc == 0 ? "ще не було" : Fmt.dateTime(uc)) + ". " + Prefs.s(this, "st_upd_result", ""));
    }

    // ---------- Діагностика ----------

    private void diag() {
        setTitle("Діагностика");
        ui.header("Діагностика");
        ui.button("Поділитися діагностикою (файл)", this::shareDiag);
        ui.button("Скопіювати діагностику", () -> {
            ClipboardManager cm = getSystemService(ClipboardManager.class);
            cm.setPrimaryClip(ClipData.newPlainText("Ніка Глюкоза", fullDiag()));
            ui.toast("Скопійовано");
        });
        ui.button("Тест: імітувати значення 7,2, росте", () -> Core.simulate(this));
        ui.button("Показати щоденник", () -> startActivity(new Intent(this, PageActivity.class).putExtra("page", "diary")));
        ui.button("Очистити щоденник", () -> new AlertDialog.Builder(this).setTitle("Очистити щоденник?")
                .setPositiveButton("Очистити", (d, w) -> { Diary.clear(this); Diary.log(this, "Щоденник очищено"); ui.toast("Очищено"); })
                .setNegativeButton("Скасувати", null).show());
        ui.sw("diary_verbose", "Детальний щоденник (усі отримані дані)", true, null);

        ui.header("Робота у фоні");
        ui.sw("service_on", "Працювати у фоні (постійне тихе сповіщення)", true, () -> {
            if (Prefs.b(this, "service_on", true)) GlucoseService.start(this, "увімкнено в налаштуваннях");
            else GlucoseService.stop(this);
        });
        ui.button("Зняти обмеження батареї для додатка", () -> {
            try {
                startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName())));
            } catch (Exception e) {
                startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
            }
        });
        if (Build.VERSION.SDK_INT >= 33) {
            ui.button("Дозволити сповіщення", () -> requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1));
        }

        ui.header("Запасний спосіб");
        ui.text("Якщо трансляція з Juggluco не доходить, додаток може читати текст сповіщення Juggluco. Для цього потрібен доступ до сповіщень.");
        ui.sw("notif_fallback", "Читати сповіщення Juggluco", false, null);
        ui.button("Відкрити доступ до сповіщень", () -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));

        ui.header("Звіт");
        ui.button("Оновити звіт", () -> report.setText(Core.report(this)));
        report = ui.text(Core.report(this));
        report.setTextIsSelectable(true);
    }

    private String fullDiag() {
        return Core.report(this) + "\n===== Щоденник =====\n" + Diary.read(this);
    }

    private void shareDiag() {
        try {
            File dir = new File(getCacheDir(), "share");
            //noinspection ResultOfMethodCallIgnored
            dir.mkdirs();
            File out = new File(dir, "nika-glucose-diag.txt");
            Files.write(out.toPath(), fullDiag().getBytes(StandardCharsets.UTF_8));
            Ui.share(this, out, "text/plain");
        } catch (Exception e) {
            ui.alert("Помилка", e.toString());
        }
    }

    private void diary() {
        setTitle("Щоденник");
        ui.header("Щоденник (останні записи зверху)");
        String all = Diary.read(this);
        String[] lines = all.split("\n");
        StringBuilder sb = new StringBuilder();
        for (int i = lines.length - 1, n = 0; i >= 0 && n < 300; i--, n++) sb.append(lines[i]).append('\n');
        TextView t = ui.text(sb.length() == 0 ? "Щоденник порожній" : sb.toString());
        t.setTextIsSelectable(true);
    }

    // ---------- Довідка ----------

    private void help() {
        setTitle("Довідка");
        ui.header("Як налаштувати Juggluco");
        ui.text("1. Відкрийте Juggluco, меню, Налаштування (Settings).\n"
                + "2. Знайдіть розділ обміну даними з іншими додатками (Exchange data або Broadcast).\n"
                + "3. Поставте галочку «xDrip broadcast».\n"
                + "4. У списку додатків, що відкриється, виберіть «Ніка Глюкоза» і збережіть.\n"
                + "5. За бажанням так само увімкніть «Glucodata broadcast».\n"
                + "6. Зачекайте хвилину. У Діагностиці, у рядку «Отримано», має збільшитися число.");
        ui.button("Відкрити Juggluco", () -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("tk.glucodata");
            if (i != null) startActivity(i);
            else ui.alert("Juggluco", "Juggluco не знайдено на телефоні.");
        });

        ui.header("Сказати цукор на вимогу");
        ui.text("• Кнопка «Сказати цукор зараз» на головному екрані додатка.\n"
                + "• Окрема іконка «Сказати цукор» серед додатків (її можна відкривати жестом у Ніці).\n"
                + "• Плитка «Сказати цукор» у швидких налаштуваннях.\n"
                + "• Кнопка «Сказати» в постійному сповіщенні.\n"
                + "• Будь-який додаток, наприклад Ніка, може надіслати трансляцію ua.nika.glucose.SPEAK_NOW у пакет ua.nika.glucose.");
    }
}
