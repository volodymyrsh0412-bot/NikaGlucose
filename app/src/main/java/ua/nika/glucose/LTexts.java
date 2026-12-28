package ua.nika.glucose;

/**
 * Version 5: all the texts of the app in 6 languages. One line per key:
 * key|Українська|English|Русский|Беларуская|Polski|Deutsch
 * {0}, {1} are filled in; \\n is a new line. The texts are split into parts because one string
 * constant in Java can not be bigger than 64 KB.
 */
final class LTexts {
    private LTexts() {}

    private static final String BASE = """
app_name|Ніка Глюкоза|Nika Glucose|Ника Глюкоза|Ніка Глюкоза|Nika Glukoza|Nika Glukose
expanded|розгорнуто|expanded|развёрнуто|разгорнута|rozwinięte|aufgeklappt
collapsed|згорнуто|collapsed|свёрнуто|згорнута|zwinięte|zugeklappt
cancel|Скасувати|Cancel|Отмена|Скасаваць|Anuluj|Abbrechen
ok|Гаразд|OK|ОК|Добра|OK|OK
done|Готово|Done|Готово|Гатова|Gotowe|Fertig
share|Поділитися|Share|Поделиться|Падзяліцца|Udostępnij|Teilen
clear|Очистити|Clear|Очистить|Ачысціць|Wyczyść|Löschen
cleared|Очищено|Cleared|Очищено|Ачышчана|Wyczyszczono|Gelöscht
copied|Скопійовано|Copied|Скопировано|Скапіявана|Skopiowano|Kopiert
error|Помилка|Error|Ошибка|Памылка|Błąd|Fehler
on|увімкнено|on|включено|уключана|włączony|an
off|вимкнено|off|выключено|выключана|wyłączony|aus
pl_min|хвилину,хвилини,хвилин|minute,minutes|минуту,минуты,минут|хвіліну,хвіліны,хвілін|minutę,minuty,minut|Minute,Minuten
pl_hour|годину,години,годин|hour,hours|час,часа,часов|гадзіну,гадзіны,гадзін|godzinę,godziny,godzin|Stunde,Stunden
ago|{0} тому|{0} ago|{0} назад|{0} таму|{0} temu|vor {0}
just_now|щойно|just now|только что|толькі што|przed chwilą|gerade eben
every|раз на {0}|every {0}|раз в {0}|раз на {0}|co {0}|alle {0}
after|через {0}|after {0}|через {0}|праз {0}|po {0}|nach {0}
until_stop|До зупинки|Until stopped|До остановки|Да спынення|Do zatrzymania|Bis zum Stoppen
not_used|Не використовувати|Off|Не использовать|Не выкарыстоўваць|Nie używaj|Aus
normal|звичайна|normal|обычная|звычайная|normalna|normal
searching|Шукаю…|Searching…|Ищу…|Шукаю…|Szukam…|Suche…
sending|Надсилаю…|Sending…|Отправляю…|Адпраўляю…|Wysyłam…|Sende…
sent|Надіслано|Sent|Отправлено|Адпраўлена|Wysłano|Gesendet
not_sent|Не надіслано|Not sent|Не отправлено|Не адпраўлена|Nie wysłano|Nicht gesendet
added|Додано: {0}|Added: {0}|Добавлено: {0}|Дададзена: {0}|Dodano: {0}|Hinzugefügt: {0}
unit_mmol|ммоль/л|mmol/L|ммоль/л|ммоль/л|mmol/l|mmol/l
unit_mg|мг/дл|mg/dL|мг/дл|мг/дл|mg/dl|mg/dl
units|Одиниці|Units|Единицы|Адзінкі|Jednostki|Einheiten
tr_1|швидко падає|falling fast|быстро падает|хутка падае|szybko spada|fällt schnell
tr_2|падає|falling|падает|падае|spada|fällt
tr_3|повільно падає|falling slowly|медленно падает|павольна падае|powoli spada|fällt langsam
tr_4|стабільно|steady|стабильно|стабільна|stabilnie|stabil
tr_5|повільно росте|rising slowly|медленно растёт|павольна расце|powoli rośnie|steigt langsam
tr_6|росте|rising|растёт|расце|rośnie|steigt
tr_7|швидко росте|rising fast|быстро растёт|хутка расце|szybko rośnie|steigt schnell
st_low|низький|low|низкий|нізкі|niski|niedrig
st_high|високий|high|высокий|высокі|wysoki|hoch
st_ok|у нормі|in range|в норме|у норме|w normie|im Zielbereich
glucose|Цукор|Glucose|Сахар|Цукар|Cukier|Zucker
graph_empty|За 3 години ще немає даних|No data in the last 3 hours|За 3 часа ещё нет данных|За 3 гадзіны яшчэ няма даных|Brak danych z ostatnich 3 godzin|Keine Daten in den letzten 3 Stunden
no_data_yet|Даних ще немає|No data yet|Данных ещё нет|Даных яшчэ няма|Brak danych|Noch keine Daten
see_help|Як підключити Juggluco, написано в розділі «Допомога».|How to connect Juggluco: see «Help».|Как подключить Juggluco, написано в разделе «Помощь».|Як падключыць Juggluco, напісана ў раздзеле «Дапамога».|Jak podłączyć Juggluco: zobacz «Pomoc».|Juggluco verbinden: siehe «Hilfe».
waiting|Чекаю на дані від Juggluco|Waiting for data from Juggluco|Жду данные от Juggluco|Чакаю даныя ад Juggluco|Czekam na dane z Juggluco|Warte auf Daten von Juggluco
test|Перевірка|Test|Проверка|Праверка|Test|Test
test_silent|За вашими налаштуваннями зараз я б промовчала|With your settings I would stay silent now|По вашим настройкам сейчас я бы промолчала|Па вашых наладах зараз я б прамаўчала|Przy twoich ustawieniach teraz bym milczała|Mit Ihren Einstellungen würde ich jetzt schweigen
nodata_speech|Немає даних уже {0}|No data for {0}|Нет данных уже {0}|Няма даных ужо {0}|Brak danych od {0}|Seit {0} keine Daten
per5|{0} за 5 хв|{0} per 5 min|{0} за 5 мин|{0} за 5 хв|{0} na 5 min|{0} pro 5 Min.
speak|Сказати цукор|Say glucose|Сказать сахар|Сказаць цукар|Powiedz cukier|Zucker ansagen
speak_short|Сказати|Say|Сказать|Сказаць|Powiedz|Ansagen
ch_value|Значення цукру|Glucose value|Значение сахара|Значэнне цукру|Wartość cukru|Zuckerwert
ch_upd|Оновлення|Updates|Обновления|Абнаўленні|Aktualizacje|Updates
ch_alarm|Тривоги|Alarms|Тревоги|Трывогі|Alarmy|Alarme
upd_title|Є нова версія Ніки Глюкози|New version of Nika Glucose|Есть новая версия Ники Глюкозы|Ёсць новая версія Нікі Глюкозы|Nowa wersja Nika Glukoza|Neue Version von Nika Glukose
upd_text|Версія {0}|Version {0}|Версия {0}|Версія {0}|Wersja {0}|Version {0}
fw_low|Низький цукор|Low glucose|Низкий сахар|Нізкі цукар|Niski cukier|Niedriger Zucker
fw_high|Високий цукор|High glucose|Высокий сахар|Высокі цукар|Wysoki cukier|Hoher Zucker
fw_ok|Цукор повернувся в норму|Glucose is back in range|Сахар вернулся в норму|Цукар вярнуўся ў норму|Cukier wrócił do normy|Zucker wieder im Zielbereich
al_ulow|Дуже низький цукор|Urgent low|Очень низкий сахар|Вельмі нізкі цукар|Bardzo niski cukier|Sehr niedriger Zucker
al_low|Низький цукор|Low glucose|Низкий сахар|Нізкі цукар|Niski cukier|Niedriger Zucker
al_high|Високий цукор|High glucose|Высокий сахар|Высокі цукар|Wysoki cukier|Hoher Zucker
al_fall|Швидко падає|Falling fast|Быстро падает|Хутка падае|Szybko spada|Fällt schnell
al_rise|Швидко росте|Rising fast|Быстро растёт|Хутка расце|Szybko rośnie|Steigt schnell
al_nodata|Немає даних|No data|Нет данных|Няма даных|Brak danych|Keine Daten
turn_off|Вимкнути|Turn off|Выключить|Выключыць|Wyłącz|Ausschalten
seconds|{0} с|{0} s|{0} с|{0} с|{0} s|{0} s
al_ring|Скільки звучить мелодія, якщо її не зупинили|How long the melody sounds if not stopped|Сколько звучит мелодия, если её не остановили|Колькі гучыць мелодыя, калі яе не спынілі|Jak długo gra melodia, jeśli jej nie zatrzymano|Wie lange die Melodie spielt, wenn sie nicht gestoppt wird
al_off_title|Увага|Warning|Внимание|Увага|Uwaga|Achtung
al_off_text|Ви більше не почуєте тривогу «{0}», навіть якщо цукор буде небезпечним. Вимкнути?|You will no longer hear the «{0}» alarm, even if the glucose is dangerous. Turn it off?|Вы больше не услышите тревогу «{0}», даже если сахар будет опасным. Выключить?|Вы больш не пачуеце трывогу «{0}», нават калі цукар будзе небяспечным. Выключыць?|Nie usłyszysz już alarmu «{0}», nawet gdy cukier będzie niebezpieczny. Wyłączyć?|Sie hören den Alarm «{0}» nicht mehr, auch wenn der Zucker gefährlich ist. Ausschalten?
f_low_on|Попереджати рідних про низький цукор|Warn family about low glucose|Предупреждать родных о низком сахаре|Папярэджваць родных пра нізкі цукар|Ostrzegaj bliskich o niskim cukrze|Angehörige bei niedrigem Zucker warnen
f_high_on|Попереджати рідних про високий цукор|Warn family about high glucose|Предупреждать родных о высоком сахаре|Папярэджваць родных пра высокі цукар|Ostrzegaj bliskich o wysokim cukrze|Angehörige bei hohem Zucker warnen
f_off_text|Рідні більше не отримають попередження «{0}» ні в Telegram, ні в SMS. Вимкнути?|Family will no longer get the «{0}» warning in Telegram or SMS. Turn it off?|Родные больше не получат предупреждение «{0}» ни в Telegram, ни в SMS. Выключить?|Родныя больш не атрымаюць папярэджанне «{0}» ні ў Telegram, ні ў SMS. Выключыць?|Bliscy nie dostaną już ostrzeżenia «{0}» ani w Telegramie, ani SMS. Wyłączyć?|Angehörige erhalten die Warnung «{0}» weder per Telegram noch per SMS. Ausschalten?
ov_say|Сказати цукор ще раз|Say the glucose again|Сказать сахар ещё раз|Сказаць цукар яшчэ раз|Powiedz cukier jeszcze raz|Zucker noch einmal ansagen
ov_silent|Мелодія замовкла. Тривога чекає, поки ви натиснете «Зупинити» або «Відкласти».|The melody has stopped. The alarm waits until you press «Stop» or «Snooze».|Мелодия замолчала. Тревога ждёт, пока вы нажмёте «Остановить» или «Отложить».|Мелодыя змоўкла. Трывога чакае, пакуль вы націснеце «Спыніць» або «Адкласці».|Melodia ucichła. Alarm czeka, aż naciśniesz «Zatrzymaj» lub «Odłóż».|Die Melodie ist verstummt. Der Alarm wartet, bis Sie «Stopp» oder «Pausieren» tippen.
ov_allowed|Тривога поверх усіх додатків: дозвіл є.|Alarm over all apps: permission given.|Тревога поверх всех приложений: разрешение есть.|Трывога паверх усіх праграм: дазвол ёсць.|Alarm nad wszystkimi aplikacjami: zgoda jest.|Alarm über allen Apps: Berechtigung erteilt.
ov_not_allowed|Тривога поверх усіх додатків: дозволу ще немає. Без нього на розблокованому телефоні тривога буде лише сповіщенням.|Alarm over all apps: no permission yet. Without it, on an unlocked phone the alarm is only a notification.|Тревога поверх всех приложений: разрешения ещё нет. Без него на разблокированном телефоне тревога будет только уведомлением.|Трывога паверх усіх праграм: дазволу яшчэ няма. Без яго на разблакаваным тэлефоне трывога будзе толькі апавяшчэннем.|Alarm nad wszystkimi aplikacjami: brak zgody. Bez niej na odblokowanym telefonie alarm będzie tylko powiadomieniem.|Alarm über allen Apps: noch keine Berechtigung. Ohne sie ist der Alarm bei entsperrtem Telefon nur eine Benachrichtigung.
ov_permission|Дозволити показ поверх інших додатків|Allow display over other apps|Разрешить показ поверх других приложений|Дазволіць паказ паверх іншых праграм|Zezwól na wyświetlanie nad innymi aplikacjami|Über anderen Apps anzeigen erlauben
ov_extra|Інші дозволи (Xiaomi: спливаючі вікна у фоні)|Other permissions (Xiaomi: pop-up windows in background)|Другие разрешения (Xiaomi: всплывающие окна в фоне)|Іншыя дазволы (Xiaomi: выплыўныя вокны ў фоне)|Inne uprawnienia (Xiaomi: wyskakujące okna w tle)|Weitere Berechtigungen (Xiaomi: Pop-ups im Hintergrund)
ov_wait|Коли мелодія замовкла, вікно тривоги лишається, поки не відповісте|When the melody stops, the alarm window stays until you answer|Когда мелодия замолчала, окно тревоги остаётся, пока не ответите|Калі мелодыя змоўкла, акно трывогі застаецца, пакуль не адкажаце|Gdy melodia ucichnie, okno alarmu zostaje, aż odpowiesz|Wenn die Melodie verstummt, bleibt das Alarmfenster, bis Sie antworten
ov_type|Показувати на весь екран поверх усіх додатків|Show full screen over all apps|Показывать на весь экран поверх всех приложений|Паказваць на ўвесь экран паверх усіх праграм|Pokazuj na cały ekran nad wszystkimi aplikacjami|Vollbild über allen Apps zeigen
al_stop|Зупинити|Stop|Остановить|Спыніць|Zatrzymaj|Stopp
al_snooze|Відкласти на {0}|Snooze for {0}|Отложить на {0}|Адкласці на {0}|Odłóż na {0}|Für {0} pausieren
""";

    private static final String MAIN = """
sec_journal|Останні значення|Recent values|Последние значения|Апошнія значэнні|Ostatnie wartości|Letzte Werte
p_alarms|Тривоги|Alarms|Тревоги|Трывогі|Alarmy|Alarme
p_speech|Мовлення|Speech|Речь|Маўленне|Mowa|Sprachausgabe
p_quiet|Тихі години|Quiet hours|Тихие часы|Ціхія гадзіны|Godziny ciszy|Ruhezeiten
p_notif|Сповіщення і екран блокування|Notification and lock screen|Уведомление и экран блокировки|Апавяшчэнне і экран блакіроўкі|Powiadomienie i ekran blokady|Benachrichtigung und Sperrbildschirm
p_forward|Пересилання рідним|Forwarding to family|Пересылка родным|Перасылка родным|Przesyłanie bliskim|Weiterleitung an Angehörige
p_widgets|Віджети|Widgets|Виджеты|Віджэты|Widżety|Widgets
p_lang|Мова|Language|Язык|Мова|Język|Sprache
p_update|Оновлення|Updates|Обновления|Абнаўленні|Aktualizacje|Updates
p_diag|Діагностика|Diagnostics|Диагностика|Дыягностыка|Diagnostyka|Diagnose
p_help|Допомога|Help|Помощь|Дапамога|Pomoc|Hilfe
j_title|Журнал|Journal|Журнал|Журнал|Dziennik|Protokoll
j_all|Увесь журнал|Full journal|Весь журнал|Увесь журнал|Cały dziennik|Ganzes Protokoll
j_empty|Записів ще немає|No entries yet|Записей ещё нет|Запісаў яшчэ няма|Brak wpisów|Noch keine Einträge
j_shown|Останніх записів: {0}, найновіші зверху|Last entries: {0}, newest first|Последних записей: {0}, новые сверху|Апошніх запісаў: {0}, новыя зверху|Ostatnie wpisy: {0}, najnowsze na górze|Letzte Einträge: {0}, neueste oben
j_share|Поділитися журналом (файл CSV)|Share the journal (CSV file)|Поделиться журналом (файл CSV)|Падзяліцца журналам (файл CSV)|Udostępnij dziennik (plik CSV)|Protokoll teilen (CSV-Datei)
j_clear|Очистити журнал|Clear the journal|Очистить журнал|Ачысціць журнал|Wyczyść dziennik|Protokoll löschen
j_clear_text|Усі збережені значення буде видалено.|All saved values will be deleted.|Все сохранённые значения будут удалены.|Усе захаваныя значэнні будуць выдалены.|Wszystkie zapisane wartości zostaną usunięte.|Alle gespeicherten Werte werden gelöscht.
s_when|Коли говорити|When to speak|Когда говорить|Калі гаварыць|Kiedy mówić|Wann ansagen
s_voice|Голос|Voice|Голос|Голас|Głos|Stimme
s_common|Загальні налаштування|General settings|Общие настройки|Агульныя налады|Ustawienia ogólne|Allgemeine Einstellungen
sp_on|Озвучувати нові значення|Speak new values|Озвучивать новые значения|Агучваць новыя значэнні|Czytaj nowe wartości|Neue Werte ansagen
sp_each|Кожне нове значення|Every new value|Каждое новое значение|Кожнае новае значэнне|Każda nowa wartość|Jeder neue Wert
sp_interval|Як часто говорити|How often to speak|Как часто говорить|Як часта гаварыць|Jak często mówić|Wie oft ansagen
sp_on_trend|Також казати одразу, коли змінився тренд|Also speak at once when the trend changes|Также говорить сразу, когда изменился тренд|Таксама казаць адразу, калі змяніўся трэнд|Mów od razu, gdy zmieni się trend|Sofort ansagen, wenn sich der Trend ändert
sp_step|Також казати одразу, коли значення змінилось на|Also speak at once when the value changes by|Также говорить сразу, когда значение изменилось на|Таксама казаць адразу, калі значэнне змянілася на|Mów od razu, gdy wartość zmieni się o|Sofort ansagen, wenn sich der Wert ändert um
sp_trend|Казати тренд (росте, стабільно, падає)|Say the trend (rising, steady, falling)|Говорить тренд (растёт, стабильно, падает)|Казаць трэнд (расце, стабільна, падае)|Mów trend (rośnie, stabilnie, spada)|Trend ansagen (steigt, stabil, fällt)
sp_age|Казати, скільки хвилин тому, якщо значення старше 3 хвилин|Say how long ago, if the value is older than 3 minutes|Говорить, сколько минут назад, если значение старше 3 минут|Казаць, колькі хвілін таму, калі значэнне старэйшае за 3 хвіліны|Mów, ile minut temu, jeśli wartość ma ponad 3 minuty|Alter ansagen, wenn der Wert älter als 3 Minuten ist
sp_nodata|Попередити, якщо немає даних|Warn when there is no data|Предупредить, если нет данных|Папярэдзіць, калі няма даных|Ostrzegaj, gdy brak danych|Warnen, wenn keine Daten kommen
no_warn|Не попереджати|Don't warn|Не предупреждать|Не папярэджваць|Nie ostrzegaj|Nicht warnen
engine|Синтезатор мовлення|Speech engine|Синтезатор речи|Сінтэзатар маўлення|Syntezator mowy|Sprach-Engine
engine_default|системний за замовчуванням|system default|системный по умолчанию|сістэмны па змаўчанні|domyślny systemowy|Systemstandard
engine_wait|Синтезатор ще запускається, натисніть ще раз за секунду|The engine is starting, tap again in a second|Синтезатор ещё запускается, нажмите ещё раз через секунду|Сінтэзатар яшчэ запускаецца, націсніце яшчэ раз праз секунду|Syntezator się uruchamia, naciśnij ponownie za sekundę|Die Engine startet, bitte gleich noch einmal tippen
rate|Швидкість мовлення|Speech rate|Скорость речи|Хуткасць маўлення|Szybkość mowy|Sprechgeschwindigkeit
stream|Гучність як у|Volume of|Громкость как у|Гучнасць як у|Głośność jak|Lautstärke wie
stream_access|Скрінрідера (спеціальні можливості)|Screen reader (accessibility)|Скринридера (спец. возможности)|Чытача экрана (спецыяльныя магчымасці)|Czytnik ekranu (ułatwienia dostępu)|Screenreader (Bedienungshilfen)
stream_media|Медіа|Media|Медиа|Медыя|Multimedia|Medien
stream_notif|Сповіщень|Notifications|Уведомлений|Апавяшчэнняў|Powiadomienia|Benachrichtigungen
voice_test|Перевірити голос|Test the voice|Проверить голос|Праверыць голас|Sprawdź głos|Stimme testen
voice_test_text|Перевірка. 9,1, повільно росте|Test. 9.1, rising slowly|Проверка. 9,1, медленно растёт|Праверка. 9,1, павольна расце|Test. 9,1, powoli rośnie|Test. 9,1, steigt langsam
speak_icon|Окрема іконка «Сказати цукор» серед додатків|Separate «Say glucose» icon among the apps|Отдельный значок «Сказать сахар» среди приложений|Асобны значок «Сказаць цукар» сярод праграм|Osobna ikona «Powiedz cukier» wśród aplikacji|Eigenes Symbol «Zucker ansagen» bei den Apps
al_intro|Тривога звучить через канал будильника: її чути й на беззвучному, і в режимі «Не турбувати». Кожен вид тривоги налаштовується окремо — розгорніть його. Тривоги Juggluco поки краще лишити ввімкненими як запасні.|Alarms use the alarm channel, so you hear them in silent mode and in Do not disturb. Each kind is set up separately: expand it. Keep the Juggluco alarms on as a backup for now.|Тревога звучит через канал будильника: её слышно и в беззвучном, и в режиме «Не беспокоить». Каждый вид тревоги настраивается отдельно — разверните его. Тревоги Juggluco пока лучше оставить включёнными как запасные.|Трывога гучыць праз канал будзільніка: яе чуваць і ў бязгучным, і ў рэжыме «Не турбаваць». Кожны від трывогі наладжваецца асобна — разгарніце яго. Трывогі Juggluco пакуль лепш пакінуць уключанымі як запасныя.|Alarm używa kanału budzika, więc słychać go w trybie cichym i w trybie Nie przeszkadzać. Każdy rodzaj ustawia się osobno: rozwiń go. Alarmy Juggluco zostaw na razie włączone jako zapasowe.|Alarme nutzen den Wecker-Kanal und sind daher auch lautlos und bei Nicht stören hörbar. Jede Art wird einzeln eingestellt: aufklappen. Lassen Sie die Juggluco-Alarme vorerst als Reserve an.
al_stop_now|Зупинити тривогу, що звучить зараз|Stop the alarm that is sounding|Остановить тревогу, которая звучит сейчас|Спыніць трывогу, якая гучыць зараз|Zatrzymaj alarm, który teraz dzwoni|Laufenden Alarm stoppen
al_quiet_wake|Тривоги звучать і в тихі години|Alarms sound in quiet hours too|Тревоги звучат и в тихие часы|Трывогі гучаць і ў ціхія гадзіны|Alarmy dzwonią też w godzinach ciszy|Alarme auch in Ruhezeiten
al_speak|Перед мелодією казати, що сталося, і значення|Before the melody, say what happened and the value|Перед мелодией говорить, что случилось, и значение|Перад мелодыяй казаць, што здарылася, і значэнне|Przed melodią powiedz, co się stało, i wartość|Vor der Melodie sagen, was los ist, und den Wert
al_snooze_def|Звичайний час для «Відкласти»|Usual time for «Snooze»|Обычное время для «Отложить»|Звычайны час для «Адкласці»|Zwykły czas dla «Odłóż»|Übliche Zeit für «Pausieren»
al_maxvol|Під час тривоги ставити гучність будильника на максимум|Set the alarm volume to maximum during an alarm|Во время тревоги ставить громкость будильника на максимум|Падчас трывогі ставіць гучнасць будзільніка на максімум|Podczas alarmu ustaw głośność budzika na maksimum|Während eines Alarms Weckerlautstärke auf Maximum
al_allow_lock|Дозволити показ тривоги на заблокованому екрані|Allow the alarm on the lock screen|Разрешить показ тревоги на заблокированном экране|Дазволіць паказ трывогі на заблакаваным экране|Zezwól na alarm na ekranie blokady|Alarm auf dem Sperrbildschirm erlauben
al_enable|Увімкнути цю тривогу|Turn on this alarm|Включить эту тревогу|Уключыць гэту трывогу|Włącz ten alarm|Diesen Alarm einschalten
al_below|Нижче ніж ({0})|Below ({0})|Ниже чем ({0})|Ніжэй за ({0})|Poniżej ({0})|Unter ({0})
al_above|Вище ніж ({0})|Above ({0})|Выше чем ({0})|Вышэй за ({0})|Powyżej ({0})|Über ({0})
al_when|Коли|When|Когда|Калі|Kiedy|Wann
al_fast_fall2|Тільки дуже швидко (⇊)|Only very fast (⇊)|Только очень быстро (⇊)|Толькі вельмі хутка (⇊)|Tylko bardzo szybko (⇊)|Nur sehr schnell (⇊)
al_fast_fall1|Швидко і дуже швидко (↓ і ⇊)|Fast and very fast (↓ and ⇊)|Быстро и очень быстро (↓ и ⇊)|Хутка і вельмі хутка (↓ і ⇊)|Szybko i bardzo szybko (↓ i ⇊)|Schnell und sehr schnell (↓ und ⇊)
al_fast_rise2|Тільки дуже швидко (⇈)|Only very fast (⇈)|Только очень быстро (⇈)|Толькі вельмі хутка (⇈)|Tylko bardzo szybko (⇈)|Nur sehr schnell (⇈)
al_fast_rise1|Швидко і дуже швидко (↑ і ⇈)|Fast and very fast (↑ and ⇈)|Быстро и очень быстро (↑ и ⇈)|Хутка і вельмі хутка (↑ і ⇈)|Szybko i bardzo szybko (↑ i ⇈)|Schnell und sehr schnell (↑ und ⇈)
al_nodata_after|Якщо немає даних довше ніж|If there is no data for longer than|Если нет данных дольше чем|Калі няма даных даўжэй за|Jeśli brak danych dłużej niż|Wenn länger keine Daten als
al_vol|Гучність мелодії|Melody volume|Громкость мелодии|Гучнасць мелодыі|Głośność melodii|Lautstärke der Melodie
al_vib|Вібрація|Vibration|Вибрация|Вібрацыя|Wibracje|Vibration
al_repeat|Після «Зупинити» повторити, якщо значення досі таке|After «Stop», repeat if the value is still like this|После «Остановить» повторить, если значение всё ещё такое|Пасля «Спыніць» паўтарыць, калі значэнне ўсё яшчэ такое|Po «Zatrzymaj» powtórz, jeśli wartość nadal taka jest|Nach «Stopp» wiederholen, wenn der Wert noch so ist
al_no_repeat|Не повторювати, поки не повернеться в межі|Don't repeat until back in range|Не повторять, пока не вернётся в пределы|Не паўтараць, пакуль не вернецца ў межы|Nie powtarzaj, dopóki nie wróci do normy|Nicht wiederholen, bis wieder im Bereich
al_test|Перевірити цю тривогу|Test this alarm|Проверить эту тревогу|Праверыць гэту трывогу|Sprawdź ten alarm|Diesen Alarm testen
melody|Мелодія|Melody|Мелодия|Мелодыя|Melodia|Melodie
melody_default|стандартна|default|стандартная|стандартная|domyślna|Standard
mel_file|Вибрати свій файл (MP3 та інші)|Choose your own file (MP3 and others)|Выбрать свой файл (MP3 и другие)|Выбраць свой файл (MP3 і іншыя)|Wybierz własny plik (MP3 i inne)|Eigene Datei wählen (MP3 u. a.)
mel_phone|Вибрати звук телефона|Choose a phone sound|Выбрать звук телефона|Выбраць гук тэлефона|Wybierz dźwięk telefonu|Telefonton wählen
mel_std|Стандартна мелодія|Default melody|Стандартная мелодия|Стандартная мелодыя|Domyślna melodia|Standardmelodie
mel_listen|Прослухати|Listen|Прослушать|Праслухаць|Odsłuchaj|Anhören
mel_stop|Зупинити прослуховування|Stop listening|Остановить прослушивание|Спыніць праслухоўванне|Zatrzymaj odsłuch|Anhören stoppen
mel_fail|Не вдалося відтворити мелодію|Could not play the melody|Не удалось воспроизвести мелодию|Не ўдалося прайграць мелодыю|Nie udało się odtworzyć melodii|Melodie konnte nicht abgespielt werden
mel_file_short|свій файл|own file|свой файл|свой файл|własny plik|eigene Datei
mel_phone_short|звук телефона|phone sound|звук телефона|гук тэлефона|dźwięk telefonu|Telefonton
""";

    private static final String PAGES = """
q_intro|У тихі години нові значення не озвучуються. На запит «Сказати цукор» додаток відповідає завжди. Час пишіть так: 22:00.|In quiet hours new values are not spoken. «Say glucose» always works. Write the time like 22:00.|В тихие часы новые значения не озвучиваются. На запрос «Сказать сахар» приложение отвечает всегда. Время пишите так: 22:00.|У ціхія гадзіны новыя значэнні не агучваюцца. На запыт «Сказаць цукар» праграма адказвае заўсёды. Час пішыце так: 22:00.|W godzinach ciszy nowe wartości nie są czytane. «Powiedz cukier» działa zawsze. Czas wpisz tak: 22:00.|In Ruhezeiten werden neue Werte nicht angesagt. «Zucker ansagen» funktioniert immer. Zeit so eingeben: 22:00.
q_on|Увімкнути тихі години|Turn on quiet hours|Включить тихие часы|Уключыць ціхія гадзіны|Włącz godziny ciszy|Ruhezeiten einschalten
q_from|Тихо з (будні)|Quiet from (weekdays)|Тихо с (будни)|Ціха з (будні)|Cisza od (dni robocze)|Ruhe ab (werktags)
q_to|Тихо до (будні)|Quiet until (weekdays)|Тихо до (будни)|Ціха да (будні)|Cisza do (dni robocze)|Ruhe bis (werktags)
q_weekend|Вихідні|Weekend|Выходные|Выхадныя|Weekend|Wochenende
q_we_intro|Окремий час для ночей, після яких настає субота або неділя.|Separate times for the nights before Saturday and Sunday.|Отдельное время для ночей, после которых наступает суббота или воскресенье.|Асобны час для начэй, пасля якіх настае субота або нядзеля.|Osobny czas dla nocy przed sobotą i niedzielą.|Eigene Zeiten für die Nächte vor Samstag und Sonntag.
q_we_on|Окремий час на вихідні|Separate weekend times|Отдельное время на выходные|Асобны час на выхадныя|Osobny czas na weekend|Eigene Zeiten am Wochenende
q_we_from|Тихо з (вихідні)|Quiet from (weekend)|Тихо с (выходные)|Ціха з (выхадныя)|Cisza od (weekend)|Ruhe ab (Wochenende)
q_we_to|Тихо до (вихідні)|Quiet until (weekend)|Тихо до (выходные)|Ціха да (выхадныя)|Cisza do (weekend)|Ruhe bis (Wochenende)
q_check|Перевірити: зараз тихі години?|Check: is it quiet time now?|Проверить: сейчас тихие часы?|Праверыць: зараз ціхія гадзіны?|Sprawdź: czy teraz jest cisza?|Prüfen: Ist jetzt Ruhezeit?
q_yes|Так, зараз тихі години|Yes, it is quiet time now|Да, сейчас тихие часы|Так, зараз ціхія гадзіны|Tak, teraz jest cisza|Ja, jetzt ist Ruhezeit
q_no|Ні, зараз не тихі години|No, it is not quiet time now|Нет, сейчас не тихие часы|Не, зараз не ціхія гадзіны|Nie, teraz nie ma ciszy|Nein, jetzt ist keine Ruhezeit
nf_intro|Сповіщення з цукром видно у рядку стану, на екрані блокування і на «Завжди на екрані» (AOD), якщо телефон показує там сповіщення. Воно тихе: не дзвонить і не вібрує.|The glucose notification shows in the status bar, on the lock screen and on Always On Display if your phone shows notifications there. It is silent.|Уведомление с сахаром видно в строке состояния, на экране блокировки и на «Всегда на экране» (AOD), если телефон показывает там уведомления. Оно тихое.|Апавяшчэнне з цукрам відаць у радку стану, на экране блакіроўкі і на «Заўсёды на экране» (AOD), калі тэлефон паказвае там апавяшчэнні. Яно ціхае.|Powiadomienie z cukrem widać na pasku stanu, na ekranie blokady i na Always On Display, jeśli telefon pokazuje tam powiadomienia. Jest ciche.|Die Zucker-Benachrichtigung erscheint in der Statusleiste, auf dem Sperrbildschirm und im Always-On-Display, wenn das Telefon dort Benachrichtigungen zeigt. Sie ist lautlos.
nf_number|Число цукру як значок у рядку стану|Glucose number as the status bar icon|Число сахара как значок в строке состояния|Лік цукру як значок у радку стану|Liczba cukru jako ikona na pasku stanu|Zuckerwert als Symbol in der Statusleiste
nf_trend|Показувати тренд словами|Show the trend in words|Показывать тренд словами|Паказваць трэнд словамі|Pokazuj trend słowami|Trend in Worten zeigen
nf_state|Показувати стан (низький, у нормі, високий)|Show the state (low, in range, high)|Показывать состояние (низкий, в норме, высокий)|Паказваць стан (нізкі, у норме, высокі)|Pokazuj stan (niski, w normie, wysoki)|Zustand zeigen (niedrig, im Bereich, hoch)
nf_delta|Показувати зміну за 5 хвилин|Show the change per 5 minutes|Показывать изменение за 5 минут|Паказваць змену за 5 хвілін|Pokazuj zmianę na 5 minut|Änderung pro 5 Minuten zeigen
nf_time|Показувати час і скільки хвилин тому|Show the time and how long ago|Показывать время и сколько минут назад|Паказваць час і колькі хвілін таму|Pokazuj godzinę i ile minut temu|Uhrzeit und Alter zeigen
nf_color|Фарбувати сповіщення за станом (зелений, помаранчевий, червоний)|Color the notification by state (green, orange, red)|Окрашивать уведомление по состоянию (зелёный, оранжевый, красный)|Фарбаваць апавяшчэнне па стане (зялёны, аранжавы, чырвоны)|Koloruj powiadomienie według stanu (zielony, pomarańczowy, czerwony)|Benachrichtigung nach Zustand färben (grün, orange, rot)
nf_settings|Налаштування цього сповіщення в телефоні|Phone settings for this notification|Настройки этого уведомления в телефоне|Налады гэтага апавяшчэння ў тэлефоне|Ustawienia tego powiadomienia w telefonie|Telefoneinstellungen dieser Benachrichtigung
nf_lock|Налаштування екрана блокування|Lock screen settings|Настройки экрана блокировки|Налады экрана блакіроўкі|Ustawienia ekranu blokady|Einstellungen Sperrbildschirm
nf_aod|Якщо на заблокованому екрані цукру не видно: у налаштуваннях телефона дозвольте показ усього вмісту сповіщень на екрані блокування. На Samsung «Завжди на екрані» показує значки сповіщень — увімкніть їх там.|If you can't see the value on the lock screen, allow full notification content on the lock screen in the phone settings. On Samsung, Always On Display shows notification icons: turn them on there.|Если на заблокированном экране сахара не видно: в настройках телефона разрешите показ всего содержимого уведомлений на экране блокировки. На Samsung «Всегда на экране» показывает значки уведомлений — включите их там.|Калі на заблакаваным экране цукру не відаць: у наладах тэлефона дазвольце паказ усяго змесціва апавяшчэнняў на экране блакіроўкі. На Samsung «Заўсёды на экране» паказвае значкі апавяшчэнняў — уключыце іх там.|Jeśli na ekranie blokady nie widać wartości, zezwól w ustawieniach telefonu na pełną treść powiadomień na ekranie blokady. W Samsungu Always On Display pokazuje ikony powiadomień: włącz je tam.|Wenn der Wert auf dem Sperrbildschirm fehlt: in den Telefoneinstellungen den vollen Inhalt von Benachrichtigungen auf dem Sperrbildschirm erlauben. Bei Samsung zeigt Always On Display Benachrichtigungssymbole: dort einschalten.
lang_auto|Як у телефоні|Same as the phone|Как в телефоне|Як у тэлефоне|Jak w telefonie|Wie das Telefon
lang_note|Голос говорить мовою додатка, якщо синтезатор її знає. Щоденник діагностики лишається українською — він для розробника.|The voice speaks the app language if the speech engine has it. The diagnostic diary stays in Ukrainian: it is for the developer.|Голос говорит на языке приложения, если синтезатор его знает. Дневник диагностики остаётся на украинском — он для разработчика.|Голас гаворыць мовай праграмы, калі сінтэзатар яе ведае. Дзённік дыягностыкі застаецца па-ўкраінску — ён для распрацоўшчыка.|Głos mówi w języku aplikacji, jeśli syntezator go zna. Dziennik diagnostyki zostaje po ukraińsku: jest dla programisty.|Die Stimme spricht die App-Sprache, wenn die Engine sie kennt. Das Diagnose-Tagebuch bleibt ukrainisch: es ist für den Entwickler.
f_limits|Межі|Limits|Границы|Межы|Granice|Grenzen
f_limits_intro|Нижче чи вище за ці межі рідним іде попередження.|Below or above these limits the family gets a warning.|Ниже или выше этих границ родным идёт предупреждение.|Ніжэй ці вышэй за гэтыя межы родным ідзе папярэджанне.|Poniżej lub powyżej tych granic bliscy dostają ostrzeżenie.|Unter oder über diesen Grenzen erhalten Angehörige eine Warnung.
f_low|Низький цукор, нижче ніж|Low glucose, below|Низкий сахар, ниже чем|Нізкі цукар, ніжэй за|Niski cukier, poniżej|Niedriger Zucker, unter
f_high|Високий цукор, вище ніж|High glucose, above|Высокий сахар, выше чем|Высокі цукар, вышэй за|Wysoki cukier, powyżej|Hoher Zucker, über
f_back|Повідомити, коли цукор повернувся в норму|Tell when glucose is back in range|Сообщить, когда сахар вернулся в норму|Паведаміць, калі цукар вярнуўся ў норму|Powiadom, gdy cukier wróci do normy|Melden, wenn der Zucker wieder im Bereich ist
f_tg_help|1. У Telegram відкрийте @BotFather, надішліть /newbot і скопіюйте токен.\\n2. Родич відкриває вашого бота і натискає «Почати» (/start).\\n3. Тут натисніть «Знайти chat id» і виберіть родича.\\nКілька chat id пишіть через кому.|1. In Telegram open @BotFather, send /newbot and copy the token.\\n2. Your relative opens your bot and taps Start (/start).\\n3. Here tap «Find chat id» and choose the relative.\\nSeparate several chat ids with commas.|1. В Telegram откройте @BotFather, отправьте /newbot и скопируйте токен.\\n2. Родственник открывает вашего бота и нажимает «Начать» (/start).\\n3. Здесь нажмите «Найти chat id» и выберите родственника.\\nНесколько chat id пишите через запятую.|1. У Telegram адкрыйце @BotFather, дашліце /newbot і скапіюйце токен.\\n2. Сваяк адкрывае вашага бота і націскае «Пачаць» (/start).\\n3. Тут націсніце «Знайсці chat id» і выберыце сваяка.\\nНекалькі chat id пішыце праз коску.|1. W Telegramie otwórz @BotFather, wyślij /newbot i skopiuj token.\\n2. Bliska osoba otwiera twojego bota i naciska Start (/start).\\n3. Tutaj naciśnij «Znajdź chat id» i wybierz osobę.\\nKilka chat id oddziel przecinkami.|1. In Telegram @BotFather öffnen, /newbot senden und den Token kopieren.\\n2. Der Angehörige öffnet Ihren Bot und tippt auf Starten (/start).\\n3. Hier «Chat-ID suchen» tippen und die Person wählen.\\nMehrere Chat-IDs mit Komma trennen.
f_tg_on|Надсилати в Telegram|Send to Telegram|Отправлять в Telegram|Адпраўляць у Telegram|Wysyłaj do Telegrama|An Telegram senden
f_token|Токен бота|Bot token|Токен бота|Токен бота|Token bota|Bot-Token
f_chat|Chat id (через кому)|Chat id (comma separated)|Chat id (через запятую)|Chat id (праз коску)|Chat id (po przecinku)|Chat-ID (mit Komma getrennt)
f_find|Знайти chat id|Find chat id|Найти chat id|Знайсці chat id|Znajdź chat id|Chat-ID suchen
f_alerts|Надсилати попередження (низький, високий)|Send warnings (low, high)|Отправлять предупреждения (низкий, высокий)|Адпраўляць папярэджанні (нізкі, высокі)|Wysyłaj ostrzeżenia (niski, wysoki)|Warnungen senden (niedrig, hoch)
f_repeat|Повторювати попередження, поки цукор поза межами|Repeat the warning while out of range|Повторять предупреждение, пока сахар вне границ|Паўтараць папярэджанне, пакуль цукар за межамі|Powtarzaj ostrzeżenie, dopóki cukier poza normą|Warnung wiederholen, solange außerhalb
f_regular|Також надсилати значення регулярно|Also send the value regularly|Также отправлять значение регулярно|Таксама адпраўляць значэнне рэгулярна|Wysyłaj też wartość regularnie|Wert auch regelmäßig senden
f_only_alerts|Ні, тільки попередження|No, warnings only|Нет, только предупреждения|Не, толькі папярэджанні|Nie, tylko ostrzeżenia|Nein, nur Warnungen
f_tg_test|Надіслати перевірку в Telegram|Send a test to Telegram|Отправить проверку в Telegram|Адправіць праверку ў Telegram|Wyślij test do Telegrama|Test an Telegram senden
f_test_msg|Перевірка Ніки Глюкози|Nika Glucose test|Проверка Ники Глюкозы|Праверка Нікі Глюкозы|Test Nika Glukoza|Test von Nika Glukose
f_sms_intro|SMS надсилаються лише з попередженнями про низький і високий цукор. Може стягуватися плата оператора.|SMS are sent only for low and high warnings. Your carrier may charge for them.|SMS отправляются только с предупреждениями о низком и высоком сахаре. Оператор может брать плату.|SMS адпраўляюцца толькі з папярэджаннямі пра нізкі і высокі цукар. Аператар можа браць плату.|SMS wysyłane są tylko z ostrzeżeniami o niskim i wysokim cukrze. Operator może pobierać opłatę.|SMS werden nur bei Warnungen zu niedrigem und hohem Zucker gesendet. Der Anbieter kann Gebühren verlangen.
f_sms_on|Надсилати SMS|Send SMS|Отправлять SMS|Адпраўляць SMS|Wysyłaj SMS|SMS senden
f_numbers|Номери (через кому)|Numbers (comma separated)|Номера (через запятую)|Нумары (праз коску)|Numery (po przecinku)|Nummern (mit Komma getrennt)
f_sms_repeat|Повторювати SMS, поки цукор поза межами|Repeat SMS while out of range|Повторять SMS, пока сахар вне границ|Паўтараць SMS, пакуль цукар за межамі|Powtarzaj SMS, dopóki cukier poza normą|SMS wiederholen, solange außerhalb
f_sms_test|Надіслати перевірку SMS|Send a test SMS|Отправить проверочное SMS|Адправіць праверачнае SMS|Wyślij testowy SMS|Test-SMS senden
f_nobody|Нікого не знайдено|Nobody found|Никого не найдено|Нікога не знойдзена|Nikogo nie znaleziono|Niemand gefunden
f_nobody_text|Попросіть родича відкрити вашого бота і натиснути «Почати», потім спробуйте ще раз.|Ask your relative to open your bot and tap Start, then try again.|Попросите родственника открыть вашего бота и нажать «Начать», потом попробуйте ещё раз.|Папрасіце сваяка адкрыць вашага бота і націснуць «Пачаць», потым паспрабуйце яшчэ раз.|Poproś bliską osobę, by otworzyła bota i nacisnęła Start, potem spróbuj ponownie.|Bitten Sie den Angehörigen, Ihren Bot zu öffnen und Starten zu tippen, dann erneut versuchen.
f_add_chat|Кого додати|Whom to add|Кого добавить|Каго дадаць|Kogo dodać|Wen hinzufügen
""";

    private static final String SERVICE = """
u_installed|Встановлена версія: {0}|Installed version: {0}|Установленная версия: {0}|Устаноўленая версія: {0}|Zainstalowana wersja: {0}|Installierte Version: {0}
u_auto|Автоматично перевіряти оновлення раз на день|Check for updates automatically once a day|Автоматически проверять обновления раз в день|Аўтаматычна правяраць абнаўленні раз на дзень|Sprawdzaj aktualizacje automatycznie raz dziennie|Einmal täglich automatisch nach Updates suchen
u_check|Перевірити оновлення зараз|Check for updates now|Проверить обновления сейчас|Праверыць абнаўленні зараз|Sprawdź aktualizacje teraz|Jetzt nach Updates suchen
u_last|Остання перевірка: {0}.|Last check: {0}.|Последняя проверка: {0}.|Апошняя праверка: {0}.|Ostatnie sprawdzenie: {0}.|Letzte Prüfung: {0}.
u_checking|Перевіряю…|Checking…|Проверяю…|Правяраю…|Sprawdzam…|Prüfe…
u_again|Перевірити ще раз|Check again|Проверить ещё раз|Праверыць яшчэ раз|Sprawdź ponownie|Erneut prüfen
u_fail|Не вдалося перевірити: {0}|Could not check: {0}|Не удалось проверить: {0}|Не ўдалося праверыць: {0}|Nie udało się sprawdzić: {0}|Prüfung fehlgeschlagen: {0}
u_new|Є нова версія {0}, у вас {1}.|New version {0} is available, you have {1}.|Есть новая версия {0}, у вас {1}.|Ёсць новая версія {0}, у вас {1}.|Dostępna nowa wersja {0}, masz {1}.|Neue Version {0} verfügbar, Sie haben {1}.
u_install|Завантажити та встановити версію {0}|Download and install version {0}|Скачать и установить версию {0}|Спампаваць і ўсталяваць версію {0}|Pobierz i zainstaluj wersję {0}|Version {0} laden und installieren
u_latest|У вас найновіша версія {0} (на GitHub {1}).|You have the latest version {0} (GitHub has {1}).|У вас новейшая версия {0} (на GitHub {1}).|У вас найноўшая версія {0} (на GitHub {1}).|Masz najnowszą wersję {0} (na GitHubie {1}).|Sie haben die neueste Version {0} (auf GitHub {1}).
u_downloading|Завантажую…|Downloading…|Скачиваю…|Спампоўваю…|Pobieram…|Lade herunter…
u_opened|Завантажено. Відкрито встановлення.|Downloaded. The installer is open.|Скачано. Открыта установка.|Спампавана. Адкрыта ўсталёўка.|Pobrano. Otwarto instalator.|Heruntergeladen. Installation geöffnet.
u_allow|Дозвольте встановлення з цього додатка, поверніться і натисніть кнопку ще раз.|Allow installing from this app, come back and tap the button again.|Разрешите установку из этого приложения, вернитесь и нажмите кнопку ещё раз.|Дазвольце ўсталёўку з гэтай праграмы, вярніцеся і націсніце кнопку яшчэ раз.|Zezwól na instalację z tej aplikacji, wróć i naciśnij przycisk ponownie.|Installation aus dieser App erlauben, zurückkehren und erneut tippen.
u_dl_fail|Помилка завантаження: {0}|Download error: {0}|Ошибка загрузки: {0}|Памылка спампоўкі: {0}|Błąd pobierania: {0}|Download-Fehler: {0}
d_intro|Якщо щось не працює, надішліть діагностику розробнику: там видно, що приходило від Juggluco і що додаток вирішив.|If something doesn't work, send the diagnostics to the developer: it shows what came from Juggluco and what the app decided.|Если что-то не работает, отправьте диагностику разработчику: там видно, что приходило от Juggluco и что решило приложение.|Калі нешта не працуе, дашліце дыягностыку распрацоўшчыку: там відаць, што прыходзіла ад Juggluco і што вырашыла праграма.|Jeśli coś nie działa, wyślij diagnostykę programiście: widać tam, co przyszło z Juggluco i co postanowiła aplikacja.|Wenn etwas nicht funktioniert, senden Sie die Diagnose an den Entwickler: sie zeigt, was von Juggluco kam und was die App entschied.
d_share|Поділитися діагностикою (файл)|Share the diagnostics (file)|Поделиться диагностикой (файл)|Падзяліцца дыягностыкай (файл)|Udostępnij diagnostykę (plik)|Diagnose teilen (Datei)
d_copy|Скопіювати діагностику|Copy the diagnostics|Скопировать диагностику|Скапіяваць дыягностыку|Kopiuj diagnostykę|Diagnose kopieren
d_test|Тест: озвучити пробне значення|Test: speak a sample value|Тест: озвучить пробное значение|Тэст: агучыць пробнае значэнне|Test: przeczytaj przykładową wartość|Test: Beispielwert ansagen
d_show|Показати щоденник|Show the diary|Показать дневник|Паказаць дзённік|Pokaż dziennik zdarzeń|Tagebuch anzeigen
d_clear|Очистити щоденник|Clear the diary|Очистить дневник|Ачысціць дзённік|Wyczyść dziennik zdarzeń|Tagebuch löschen
d_verbose|Докладний щоденник|Detailed diary|Подробный дневник|Падрабязны дзённік|Szczegółowy dziennik|Ausführliches Tagebuch
d_bg|Робота у фоні|Background work|Работа в фоне|Праца ў фоне|Praca w tle|Hintergrundbetrieb
d_service|Працювати у фоні (рекомендовано)|Work in the background (recommended)|Работать в фоне (рекомендуется)|Працаваць у фоне (рэкамендуецца)|Pracuj w tle (zalecane)|Im Hintergrund arbeiten (empfohlen)
d_battery|Не обмежувати батарею для цього додатка|Don't restrict the battery for this app|Не ограничивать батарею для этого приложения|Не абмяжоўваць батарэю для гэтай праграмы|Nie ograniczaj baterii dla tej aplikacji|Akku für diese App nicht einschränken
d_notif_perm|Дозволити сповіщення|Allow notifications|Разрешить уведомления|Дазволіць апавяшчэнні|Zezwól na powiadomienia|Benachrichtigungen erlauben
d_fallback|Запасний спосіб: читати сповіщення Juggluco|Backup: read the Juggluco notification|Запасной способ: читать уведомление Juggluco|Запасны спосаб: чытаць апавяшчэнне Juggluco|Zapasowo: czytaj powiadomienie Juggluco|Reserve: Juggluco-Benachrichtigung lesen
d_fallback_text|Потрібен, лише якщо трансляція з Juggluco не доходить. Тоді додаток бере число з його сповіщення.|Only needed if the Juggluco broadcast doesn't arrive. Then the app takes the number from its notification.|Нужен, только если трансляция из Juggluco не доходит. Тогда приложение берёт число из его уведомления.|Патрэбны, толькі калі трансляцыя з Juggluco не даходзіць. Тады праграма бярэ лік з яго апавяшчэння.|Potrzebne tylko, gdy transmisja z Juggluco nie dociera. Wtedy aplikacja bierze liczbę z jego powiadomienia.|Nur nötig, wenn die Juggluco-Übertragung nicht ankommt. Dann liest die App die Zahl aus der Benachrichtigung.
d_fallback_on|Брати значення зі сповіщення Juggluco|Take the value from the Juggluco notification|Брать значение из уведомления Juggluco|Браць значэнне з апавяшчэння Juggluco|Bierz wartość z powiadomienia Juggluco|Wert aus der Juggluco-Benachrichtigung nehmen
d_listener|Дозволити доступ до сповіщень|Allow notification access|Разрешить доступ к уведомлениям|Дазволіць доступ да апавяшчэнняў|Zezwól na dostęp do powiadomień|Benachrichtigungszugriff erlauben
d_report|Звіт|Report|Отчёт|Справаздача|Raport|Bericht
d_refresh|Оновити звіт|Refresh the report|Обновить отчёт|Абнавіць справаздачу|Odśwież raport|Bericht aktualisieren
d_diary|Щоденник|Diary|Дневник|Дзённік|Dziennik zdarzeń|Tagebuch
d_empty|Щоденник порожній|The diary is empty|Дневник пуст|Дзённік пусты|Dziennik jest pusty|Das Tagebuch ist leer
h_jug|Як підключити Juggluco|How to connect Juggluco|Как подключить Juggluco|Як падключыць Juggluco|Jak podłączyć Juggluco|Juggluco verbinden
h_jug_text|У Juggluco відкрийте меню, «Налаштування», «Обмін даними». Увімкніть «xDrip broadcast» або «Glucodata broadcast» і виберіть у списку «Ніка Глюкоза». Після наступного значення (до 5 хвилин) воно з'явиться тут.|In Juggluco open the menu, «Settings», «Exchange data». Turn on «xDrip broadcast» or «Glucodata broadcast» and choose «Nika Glucose» in the list. After the next value (up to 5 minutes) it will appear here.|В Juggluco откройте меню, «Настройки», «Обмен данными». Включите «xDrip broadcast» или «Glucodata broadcast» и выберите в списке «Ника Глюкоза». После следующего значения (до 5 минут) оно появится здесь.|У Juggluco адкрыйце меню, «Налады», «Абмен данымі». Уключыце «xDrip broadcast» або «Glucodata broadcast» і выберыце ў спісе «Ніка Глюкоза». Пасля наступнага значэння (да 5 хвілін) яно з'явіцца тут.|W Juggluco otwórz menu, «Ustawienia», «Wymiana danych». Włącz «xDrip broadcast» lub «Glucodata broadcast» i wybierz z listy «Nika Glukoza». Po następnej wartości (do 5 minut) pojawi się tutaj.|In Juggluco Menü, «Einstellungen», «Datenaustausch» öffnen. «xDrip broadcast» oder «Glucodata broadcast» einschalten und in der Liste «Nika Glukose» wählen. Nach dem nächsten Wert (bis 5 Minuten) erscheint er hier.
h_open_jug|Відкрити Juggluco|Open Juggluco|Открыть Juggluco|Адкрыць Juggluco|Otwórz Juggluco|Juggluco öffnen
h_no_jug|Juggluco не встановлено на цьому телефоні.|Juggluco is not installed on this phone.|Juggluco не установлен на этом телефоне.|Juggluco не ўсталяваны на гэтым тэлефоне.|Juggluco nie jest zainstalowane na tym telefonie.|Juggluco ist auf diesem Telefon nicht installiert.
h_alarms_text|Тривоги працюють, навіть якщо тривоги в Juggluco вимкнені: додаток сам стежить за кожним значенням. Але якщо Juggluco не надсилає даних, спрацює тривога «Немає даних». Поки ви не переконаєтеся, що все надійно, лишіть тривоги Juggluco ввімкненими як запасні.|The alarms work even with Juggluco alarms off: the app checks every value itself. If Juggluco sends no data, the «No data» alarm fires. Until you are sure it is reliable, keep the Juggluco alarms on as a backup.|Тревоги работают, даже если тревоги в Juggluco выключены: приложение само следит за каждым значением. Если Juggluco не присылает данных, сработает тревога «Нет данных». Пока не убедитесь, что всё надёжно, оставьте тревоги Juggluco включёнными как запасные.|Трывогі працуюць, нават калі трывогі ў Juggluco выключаныя: праграма сама сочыць за кожным значэннем. Калі Juggluco не дасылае даных, спрацуе трывога «Няма даных». Пакуль не пераканаецеся, што ўсё надзейна, пакіньце трывогі Juggluco ўключанымі як запасныя.|Alarmy działają nawet przy wyłączonych alarmach Juggluco: aplikacja sama sprawdza każdą wartość. Jeśli Juggluco nie wysyła danych, zadziała alarm «Brak danych». Dopóki nie upewnisz się, że wszystko działa, zostaw alarmy Juggluco jako zapasowe.|Die Alarme funktionieren auch bei ausgeschalteten Juggluco-Alarmen: die App prüft jeden Wert selbst. Sendet Juggluco keine Daten, kommt der Alarm «Keine Daten». Bis Sie sicher sind, lassen Sie die Juggluco-Alarme als Reserve an.
h_say|Як швидко почути цукор|How to hear the glucose quickly|Как быстро услышать сахар|Як хутка пачуць цукар|Jak szybko usłyszeć cukier|Zucker schnell hören
h_say_text|Іконка «Сказати цукор» серед додатків, плитка у швидких налаштуваннях, кнопка в сповіщенні, віджет або велика кнопка на головному екрані додатка.|The «Say glucose» icon among the apps, the quick settings tile, the button in the notification, a widget or the big button on the main screen.|Значок «Сказать сахар» среди приложений, плитка в быстрых настройках, кнопка в уведомлении, виджет или большая кнопка на главном экране приложения.|Значок «Сказаць цукар» сярод праграм, плітка ў хуткіх наладах, кнопка ў апавяшчэнні, віджэт або вялікая кнопка на галоўным экране праграмы.|Ikona «Powiedz cukier» wśród aplikacji, kafelek w szybkich ustawieniach, przycisk w powiadomieniu, widżet lub duży przycisk na ekranie głównym aplikacji.|Das Symbol «Zucker ansagen» bei den Apps, die Schnelleinstellungs-Kachel, die Taste in der Benachrichtigung, ein Widget oder die große Taste im Hauptbildschirm.
w_page|Є три віджети: «Рядок», «Квадрат» і «Великий з графіком». Щоб додати: торкніться й утримуйте порожнє місце на головному екрані, «Віджети», знайдіть «Ніка Глюкоза». Розмір можна змінювати від 2×1 до 4×4 — вміст підлаштовується. Торкання читає все, що на віджеті; подвійне торкання каже цукор або відкриває додаток (як налаштуєте); утримання — меню: перемістити, змінити розмір, видалити, налаштування віджета. На Android 16 деякі телефони дозволяють віджети і на екрані блокування.|There are three widgets: «Row», «Square» and «Big with graph». To add one: touch and hold an empty spot on the home screen, Widgets, find «Nika Glucose». You can resize it from 2×1 to 4×4: the content adapts. Touching reads everything on the widget; double tap says the glucose or opens the app (as you set); hold gives the menu: move, resize, remove, widget settings. On Android 16 some phones allow widgets on the lock screen too.|Есть три виджета: «Строка», «Квадрат» и «Большой с графиком». Чтобы добавить: коснитесь и удерживайте пустое место на главном экране, «Виджеты», найдите «Ника Глюкоза». Размер можно менять от 2×1 до 4×4 — содержимое подстраивается. Касание читает всё, что на виджете; двойное касание говорит сахар или открывает приложение (как настроите); удержание — меню: переместить, изменить размер, удалить, настройки виджета. На Android 16 некоторые телефоны разрешают виджеты и на экране блокировки.|Ёсць тры віджэты: «Радок», «Квадрат» і «Вялікі з графікам». Каб дадаць: дакраніцеся і ўтрымлівайце пустое месца на галоўным экране, «Віджэты», знайдзіце «Ніка Глюкоза». Памер можна мяняць ад 2×1 да 4×4 — змесціва падладжваецца. Дотык чытае ўсё, што на віджэце; падвойны дотык кажа цукар або адкрывае праграму (як наладзіце); утрыманне — меню: перамясціць, змяніць памер, выдаліць, налады віджэта. На Android 16 некаторыя тэлефоны дазваляюць віджэты і на экране блакіроўкі.|Są trzy widżety: «Wiersz», «Kwadrat» i «Duży z wykresem». Aby dodać: przytrzymaj puste miejsce na ekranie głównym, Widżety, znajdź «Nika Glukoza». Rozmiar można zmieniać od 2×1 do 4×4: treść się dopasowuje. Dotknięcie czyta wszystko na widżecie; dwukrotne dotknięcie mówi cukier lub otwiera aplikację (jak ustawisz); przytrzymanie daje menu: przenieś, zmień rozmiar, usuń, ustawienia widżetu. W Androidzie 16 niektóre telefony pozwalają na widżety także na ekranie blokady.|Es gibt drei Widgets: «Zeile», «Quadrat» und «Groß mit Verlauf». Hinzufügen: leere Stelle auf dem Startbildschirm gedrückt halten, Widgets, «Nika Glukose» suchen. Größe von 2×1 bis 4×4 änderbar: der Inhalt passt sich an. Berühren liest alles auf dem Widget; Doppeltippen sagt den Zucker an oder öffnet die App (je nach Einstellung); Halten öffnet das Menü: verschieben, Größe ändern, entfernen, Widget-Einstellungen. Unter Android 16 erlauben manche Telefone Widgets auch auf dem Sperrbildschirm.
w_settings|Налаштування віджета|Widget settings|Настройки виджета|Налады віджэта|Ustawienia widżetu|Widget-Einstellungen
w_style|Вигляд|Look|Вид|Выгляд|Wygląd|Aussehen
w_style_state|Колір за станом цукру|Color by glucose state|Цвет по состоянию сахара|Колер па стане цукру|Kolor według stanu cukru|Farbe nach Zuckerzustand
w_style_light|Світлий|Light|Светлый|Светлы|Jasny|Hell
w_style_dark|Темний|Dark|Тёмный|Цёмны|Ciemny|Dunkel
w_style_clear|Прозорий|Transparent|Прозрачный|Празрысты|Przezroczysty|Transparent
w_trend|Показувати тренд словами|Show the trend in words|Показывать тренд словами|Паказваць трэнд словамі|Pokazuj trend słowami|Trend in Worten zeigen
w_age|Показувати час (скільки хвилин тому)|Show the time (how long ago)|Показывать время (сколько минут назад)|Паказваць час (колькі хвілін таму)|Pokazuj czas (ile minut temu)|Zeit zeigen (wie lange her)
w_graph|Показувати графік на великому віджеті|Show the graph on a big widget|Показывать график на большом виджете|Паказваць графік на вялікім віджэце|Pokazuj wykres na dużym widżecie|Verlauf auf großem Widget zeigen
w_tap|Натискання на віджет|Tapping the widget|Нажатие на виджет|Націсканне на віджэт|Naciśnięcie widżetu|Tippen auf das Widget
w_tap_speak|Сказати цукор|Say glucose|Сказать сахар|Сказаць цукар|Powiedz cukier|Zucker ansagen
w_tap_open|Відкрити додаток|Open the app|Открыть приложение|Адкрыць праграму|Otwórz aplikację|App öffnen
w_help|Змінити ці налаштування можна пізніше: утримуйте віджет і виберіть «Налаштування віджета» (Android 12 і новіші).|You can change these later: hold the widget and choose widget settings (Android 12 and newer).|Изменить эти настройки можно позже: удерживайте виджет и выберите «Настройки виджета» (Android 12 и новее).|Змяніць гэтыя налады можна пазней: утрымлівайце віджэт і выберыце «Налады віджэта» (Android 12 і навейшыя).|Możesz to zmienić później: przytrzymaj widżet i wybierz ustawienia widżetu (Android 12 i nowsze).|Später änderbar: Widget gedrückt halten und Widget-Einstellungen wählen (ab Android 12).
""";

    /** Версія 8: калібрування, тривоги, керування голосом. */
    private static final String V8A = """
pl_gram|грам,грами,грамів|gram,grams|грамм,грамма,граммов|грам,грамы,грамаў|gram,gramy,gramów|Gramm,Gramm
pl_unit|одиниця,одиниці,одиниць|unit,units|единица,единицы,единиц|адзінка,адзінкі,адзінак|jednostka,jednostki,jednostek|Einheit,Einheiten
yes|Так|Yes|Да|Так|Tak|Ja
no|Ні|No|Нет|Не|Nie|Nein
next|Далі|Next|Далее|Далей|Dalej|Weiter
back|Назад|Back|Назад|Назад|Wstecz|Zurück
close|Закрити|Close|Закрыть|Закрыць|Zamknij|Schließen
save|Зберегти|Save|Сохранить|Захаваць|Zapisz|Speichern
saved|Збережено|Saved|Сохранено|Захавана|Zapisano|Gespeichert
delete|Видалити|Delete|Удалить|Выдаліць|Usuń|Löschen
deleted|Видалено|Deleted|Удалено|Выдалена|Usunięto|Gelöscht
hear|Почути|Hear it|Услышать|Пачуць|Posłuchaj|Anhören
listening|Слухаю|Listening|Слушаю|Слухаю|Słucham|Ich höre zu
dictate|Сказати голосом|Say it aloud|Сказать голосом|Сказаць голасам|Powiedz głosem|Per Sprache eingeben
at_once|одразу|at once|сразу|адразу|od razu|sofort
lv_bad|Можна від {0} до {1}. Лишилося попереднє число.|Allowed from {0} to {1}. The previous number is kept.|Можно от {0} до {1}. Осталось прежнее число.|Можна ад {0} да {1}. Застаўся ранейшы лік.|Dozwolone od {0} do {1}. Została poprzednia liczba.|Erlaubt sind {0} bis {1}. Die vorige Zahl bleibt.
not_medical|Програма не є медичним приладом. Якщо самопочуття не збігається з числом, перевірте кров із пальця.|This app is not a medical device. If how you feel does not match the number, check your blood with a finger prick.|Программа не является медицинским прибором. Если самочувствие не совпадает с числом, проверьте кровь из пальца.|Праграма не з'яўляецца медыцынскім прыборам. Калі самаадчуванне не супадае з лікам, праверце кроў з пальца.|Aplikacja nie jest wyrobem medycznym. Jeśli samopoczucie nie zgadza się z liczbą, zbadaj krew z palca.|Die App ist kein Medizinprodukt. Wenn Ihr Befinden nicht zur Zahl passt, messen Sie Blut aus dem Finger.
low_by_sensor|Низький за датчиком: {0}. Виправлене {1}|Low by the sensor: {0}. Corrected {1}|Низкий по датчику: {0}. Исправленное {1}|Нізкі паводле датчыка: {0}. Выпраўленае {1}|Niski według czujnika: {0}. Poprawione {1}|Niedrig laut Sensor: {0}. Korrigiert {1}
ulow_by_sensor|Дуже низький за датчиком: {0}. Виправлене {1}|Urgent low by the sensor: {0}. Corrected {1}|Очень низкий по датчику: {0}. Исправленное {1}|Вельмі нізкі паводле датчыка: {0}. Выпраўленае {1}|Bardzo niski według czujnika: {0}. Poprawione {1}|Sehr niedrig laut Sensor: {0}. Korrigiert {1}
st_low_sensor|низький за датчиком, {0}|low by the sensor, {0}|низкий по датчику, {0}|нізкі паводле датчыка, {0}|niski według czujnika, {0}|niedrig laut Sensor, {0}
p_cal|Калібрування|Calibration|Калибровка|Каліброўка|Kalibracja|Kalibrierung
cal_owner|Де калібрувати|Where to calibrate|Где калибровать|Дзе калібраваць|Gdzie kalibrować|Wo kalibrieren
cal_o_none|Ніде|Nowhere|Нигде|Нідзе|Nigdzie|Nirgends
cal_o_nika|У Ніці|In Nika|В Нике|У Ніцы|W Nice|In Nika
cal_o_jug|У Juggluco|In Juggluco|В Juggluco|У Juggluco|W Juggluco|In Juggluco
cal_off_text|Ніка показує число таким, яким його передала Juggluco. Щоб Ніка виправляла його за глюкометром, виберіть «У Ніці».|Nika shows the number exactly as Juggluco sent it. To let Nika correct it by your meter, choose «In Nika».|Ника показывает число таким, каким его передала Juggluco. Чтобы Ника исправляла его по глюкометру, выберите «В Нике».|Ніка паказвае лік такім, якім яго перадала Juggluco. Каб Ніка выпраўляла яго паводле глюкометра, выберыце «У Ніцы».|Nika pokazuje liczbę taką, jaką przysłało Juggluco. Aby Nika poprawiała ją według glukometru, wybierz «W Nice».|Nika zeigt die Zahl so, wie Juggluco sie sendet. Damit Nika sie nach dem Messgerät korrigiert, wählen Sie «In Nika».
cal_twice|У Juggluco калібрування має бути вимкнене, інакше поправка додасться двічі.|Calibration must be off in Juggluco, otherwise the correction is added twice.|В Juggluco калибровка должна быть выключена, иначе поправка добавится дважды.|У Juggluco каліброўка павінна быць выключана, інакш папраўка дадасца двойчы.|W Juggluco kalibracja musi być wyłączona, inaczej poprawka doda się dwa razy.|In Juggluco muss die Kalibrierung aus sein, sonst wird doppelt korrigiert.
cal_twice_ok|Вимкнено, продовжити|It is off, continue|Выключено, продолжить|Выключана, працягнуць|Wyłączona, dalej|Ist aus, weiter
cal_over|Калібрування більше не діє|The calibration no longer applies|Калибровка больше не действует|Каліброўка больш не дзейнічае|Kalibracja już nie działa|Die Kalibrierung gilt nicht mehr
cal_same_q|Даних довго не було. Це той самий датчик?|There was no data for a long time. Is it the same sensor?|Данных долго не было. Это тот же датчик?|Даных доўга не было. Гэта той самы датчык?|Długo nie było danych. Czy to ten sam czujnik?|Lange kamen keine Daten. Ist es derselbe Sensor?
cal_same_yes|Той самий датчик|The same sensor|Тот же датчик|Той самы датчык|Ten sam czujnik|Derselbe Sensor
cal_new|Новий датчик|New sensor|Новый датчик|Новы датчык|Nowy czujnik|Neuer Sensor
cal_new_seen|Juggluco передає новий датчик|Juggluco reports a new sensor|Juggluco передаёт новый датчик|Juggluco перадае новы датчык|Juggluco przesyła nowy czujnik|Juggluco meldet einen neuen Sensor
cal_new_text|Поправка стане нулем, а початком датчика буде цей час.|The correction becomes zero, and the sensor start is set to now.|Поправка станет нулём, а началом датчика будет это время.|Папраўка стане нулём, а пачаткам датчыка будзе гэты час.|Poprawka będzie równa zero, a początkiem czujnika będzie teraz.|Die Korrektur wird null, der Sensorstart ist jetzt.
cal_now|З датчика {0}, виправлене {1}|Sensor {0}, corrected {1}|С датчика {0}, исправленное {1}|З датчыка {0}, выпраўленае {1}|Z czujnika {0}, poprawione {1}|Sensor {0}, korrigiert {1}
cal_active|Поправка {0}, діє з {1}|Correction {0}, since {1}|Поправка {0}, действует с {1}|Папраўка {0}, дзейнічае з {1}|Poprawka {0}, od {1}|Korrektur {0}, seit {1}
cal_none|Поправки немає|No correction|Поправки нет|Папраўкі няма|Brak poprawki|Keine Korrektur
cal_can|Зараз можна калібрувати|You can calibrate now|Сейчас можно калибровать|Зараз можна калібраваць|Teraz można kalibrować|Jetzt können Sie kalibrieren
cal_no_data|Немає свіжих даних|No fresh data|Нет свежих данных|Няма свежых даных|Brak świeżych danych|Keine frischen Daten
cal_changing|Цукор змінюється, зачекайте|The glucose is changing, please wait|Сахар меняется, подождите|Цукар змяняецца, пачакайце|Cukier się zmienia, poczekaj|Der Zucker ändert sich, bitte warten
cal_new_wait|Датчик новий, зачекайте добу|The sensor is new, wait one day|Датчик новый, подождите сутки|Датчык новы, пачакайце суткі|Czujnik jest nowy, poczekaj dobę|Der Sensor ist neu, warten Sie einen Tag
cal_low|Цукор низький. Спершу підніміть його, калібруйте потім|The glucose is low. Raise it first, calibrate later|Сахар низкий. Сначала поднимите его, калибруйте потом|Цукар нізкі. Спачатку падыміце яго, калібруйце потым|Cukier jest niski. Najpierw go podnieś, kalibruj później|Der Zucker ist niedrig. Erst anheben, später kalibrieren
cal_high|Калібруйте, коли цукор буде ближче до норми|Calibrate when the glucose is closer to normal|Калибруйте, когда сахар будет ближе к норме|Калібруйце, калі цукар будзе бліжэй да нормы|Kalibruj, gdy cukier będzie bliżej normy|Kalibrieren Sie, wenn der Zucker näher am Zielbereich ist
cal_enter|Замір глюкометра, {0}|Meter reading, {0}|Замер глюкометра, {0}|Замер глюкометра, {0}|Pomiar glukometru, {0}|Messgerät, {0}
cal_go|Калібрувати|Calibrate|Калибровать|Калібраваць|Kalibruj|Kalibrieren
cal_bad_number|Перевірте число з глюкометра|Check the number from the meter|Проверьте число с глюкометра|Праверце лік з глюкометра|Sprawdź liczbę z glukometru|Prüfen Sie die Zahl vom Messgerät
cal_small|Різниця звичайна, калібрувати не обов'язково|The difference is usual, no need to calibrate|Разница обычная, калибровать не обязательно|Розніца звычайная, калібраваць не абавязкова|Różnica jest zwykła, kalibracja nie jest konieczna|Der Unterschied ist normal, Kalibrieren ist nicht nötig
cal_anyway|Усе одно|Anyway|Всё равно|Усё адно|Mimo to|Trotzdem
cal_no_need|Не треба|No need|Не надо|Не трэба|Nie trzeba|Nicht nötig
cal_second|Різниця велика. Зробіть другий замір і введіть його.|The difference is large. Take a second reading and enter it.|Разница большая. Сделайте второй замер и введите его.|Розніца вялікая. Зрабіце другі замер і ўвядзіце яго.|Różnica jest duża. Zrób drugi pomiar i wpisz go.|Der Unterschied ist groß. Messen Sie noch einmal und geben Sie den Wert ein.
cal_second_bad|Два заміри надто різні. Почніть спочатку.|The two readings differ too much. Start again.|Два замера слишком разные. Начните сначала.|Два замеры занадта розныя. Пачніце спачатку.|Dwa pomiary za bardzo się różnią. Zacznij od nowa.|Die zwei Messungen sind zu verschieden. Bitte von vorn.
cal_too_big|Різниця завелика. Повторіть замір пізніше. Якщо не зміниться, перевірте або замініть датчик|The difference is too large. Measure again later. If it stays, check or replace the sensor|Разница слишком большая. Повторите замер позже. Если не изменится, проверьте или замените датчик|Розніца занадта вялікая. Паўтарыце замер пазней. Калі не зменіцца, праверце або заменіце датчык|Różnica jest za duża. Zmierz ponownie później. Jeśli się nie zmieni, sprawdź lub wymień czujnik|Der Unterschied ist zu groß. Messen Sie später erneut. Bleibt es so, prüfen oder ersetzen Sie den Sensor
cal_ask|Глюкометр {0}, датчик {1}. Додавати {2}?|Meter {0}, sensor {1}. Add {2}?|Глюкометр {0}, датчик {1}. Прибавлять {2}?|Глюкометр {0}, датчык {1}. Дадаваць {2}?|Glukometr {0}, czujnik {1}. Dodawać {2}?|Messgerät {0}, Sensor {1}. {2} addieren?
cal_ask_minus|Глюкометр {0}, датчик {1}. Віднімати {2}?|Meter {0}, sensor {1}. Subtract {2}?|Глюкометр {0}, датчик {1}. Отнимать {2}?|Глюкометр {0}, датчык {1}. Адымаць {2}?|Glukometr {0}, czujnik {1}. Odejmować {2}?|Messgerät {0}, Sensor {1}. {2} abziehen?
cal_done|Калібрування діє, поправка {0}|Calibration is on, correction {0}|Калибровка действует, поправка {0}|Каліброўка дзейнічае, папраўка {0}|Kalibracja działa, poprawka {0}|Kalibrierung aktiv, Korrektur {0}
cal_cancel|Скасувати калібрування|Cancel the calibration|Отменить калибровку|Скасаваць каліброўку|Anuluj kalibrację|Kalibrierung aufheben
cal_sensor|Датчик|Sensor|Датчик|Датчык|Czujnik|Sensor
cal_start|Початок датчика: {0}|Sensor start: {0}|Начало датчика: {0}|Пачатак датчыка: {0}|Początek czujnika: {0}|Sensorstart: {0}
cal_start_unknown|Коли поставлено датчик, невідомо|The sensor start is unknown|Когда поставлен датчик, неизвестно|Калі пастаўлены датчык, невядома|Nie wiadomo, kiedy założono czujnik|Sensorstart unbekannt
cal_start_edit|Змінити дату початку|Change the start date|Изменить дату начала|Змяніць дату пачатку|Zmień datę początku|Startdatum ändern
cal_list|Список замірів|List of readings|Список замеров|Спіс замераў|Lista pomiarów|Liste der Messungen
cal_row_sensor|датчик {0}|sensor {0}|датчик {0}|датчык {0}|czujnik {0}|Sensor {0}
cal_row_b|поправка {0}|correction {0}|поправка {0}|папраўка {0}|poprawka {0}|Korrektur {0}
cal_memo|Пам'ятка|Reminder|Памятка|Памятка|Przypomnienie|Merkzettel
cal_memo_text|Вимийте й висушіть руки. Беріть кров із пальця. Цукор має бути стабільний. Якщо самопочуття не збігається з числом, вірте глюкометру.|Wash and dry your hands. Take blood from a finger. The glucose should be steady. If how you feel does not match the number, trust the meter.|Вымойте и высушите руки. Берите кровь из пальца. Сахар должен быть стабильным. Если самочувствие не совпадает с числом, верьте глюкометру.|Вымыйце і высушыце рукі. Бярыце кроў з пальца. Цукар павінен быць стабільны. Калі самаадчуванне не супадае з лікам, верце глюкометру.|Umyj i osusz ręce. Pobierz krew z palca. Cukier powinien być stabilny. Jeśli samopoczucie nie zgadza się z liczbą, ufaj glukometrowi.|Hände waschen und trocknen. Blut aus dem Finger nehmen. Der Zucker sollte stabil sein. Passt Ihr Befinden nicht zur Zahl, vertrauen Sie dem Messgerät.
own_title|Хто тривожить|Who sounds the alarms|Кто тревожит|Хто трывожыць|Kto alarmuje|Wer alarmiert
own_both|Ніка і Juggluco|Nika and Juggluco|Ника и Juggluco|Ніка і Juggluco|Nika i Juggluco|Nika und Juggluco
own_nika|Ніка|Nika|Ника|Ніка|Nika|Nika
own_jug|Juggluco|Juggluco|Juggluco|Juggluco|Juggluco|Juggluco
own_line|Тривоги: {0}|Alarms: {0}|Тревоги: {0}|Трывогі: {0}|Alarmy: {0}|Alarme: {0}
own_yes|Вибрати|Choose|Выбрать|Выбраць|Wybierz|Auswählen
own_nika_text|Тривожитиме лише Ніка. Сама вона не може вимкнути тривоги в Juggluco. Спершу перевірте, що тривогу Ніки добре чути, і лише потім вимикайте Juggluco.|Only Nika will sound alarms. Nika cannot turn off the Juggluco alarms by itself. First check that you hear the Nika alarm well, and only then turn off Juggluco.|Тревожить будет только Ника. Сама она не может выключить тревоги в Juggluco. Сначала проверьте, что тревогу Ники хорошо слышно, и только потом выключайте Juggluco.|Трывожыць будзе толькі Ніка. Сама яна не можа выключыць трывогі ў Juggluco. Спачатку праверце, што трывогу Нікі добра чуваць, і толькі потым выключайце Juggluco.|Alarmować będzie tylko Nika. Nie może sama wyłączyć alarmów w Juggluco. Najpierw sprawdź, czy dobrze słychać alarm Niki, a dopiero potem wyłącz Juggluco.|Nur Nika alarmiert. Die Alarme in Juggluco kann sie nicht selbst ausschalten. Prüfen Sie erst, ob Sie den Nika-Alarm gut hören, und schalten Sie danach Juggluco aus.
own_step1|1. Перевірте тривогу Ніки, найкраще із заблокованим телефоном.|1. Test the Nika alarm, best with the phone locked.|1. Проверьте тревогу Ники, лучше с заблокированным телефоном.|1. Праверце трывогу Нікі, найлепш з заблакаваным тэлефонам.|1. Sprawdź alarm Niki, najlepiej przy zablokowanym telefonie.|1. Testen Sie den Nika-Alarm, am besten mit gesperrtem Telefon.
own_test|Перевірити тривогу Ніки|Test the Nika alarm|Проверить тревогу Ники|Праверыць трывогу Нікі|Sprawdź alarm Niki|Nika-Alarm testen
own_step2|2. Якщо тривогу чути, відкрийте Juggluco, її меню, «Налаштування», тривоги. Вимкніть там по черзі низький, високий та інші. 3. Поверніться сюди. Рядок на головному екрані скаже «Тривоги: Ніка».|2. If you heard the alarm, open Juggluco, its menu, «Settings», alarms. Turn off low, high and the others one by one. 3. Come back here. The main screen will say «Alarms: Nika».|2. Если тревогу слышно, откройте Juggluco, её меню, «Настройки», тревоги. Выключите там по очереди низкий, высокий и другие. 3. Вернитесь сюда. Строка на главном экране скажет «Тревоги: Ника».|2. Калі трывогу чуваць, адкрыйце Juggluco, яе меню, «Налады», трывогі. Выключыце там па чарзе нізкі, высокі і іншыя. 3. Вярніцеся сюды. Радок на галоўным экране скажа «Трывогі: Ніка».|2. Jeśli słychać alarm, otwórz Juggluco, jego menu, «Ustawienia», alarmy. Wyłącz tam po kolei niski, wysoki i pozostałe. 3. Wróć tutaj. Ekran główny pokaże «Alarmy: Nika».|2. Wenn Sie den Alarm hören, öffnen Sie Juggluco, das Menü, «Einstellungen», Alarme. Schalten Sie dort niedrig, hoch und die anderen nacheinander aus. 3. Kommen Sie zurück. Der Hauptbildschirm zeigt «Alarme: Nika».
own_jug_text|Перевірте, що тривоги Juggluco справді звучать. Ніка не гратиме мелодій, крім «Немає даних». Значення вона каже й далі, а повідомлення рідним надсилаються як раніше.|Check that the Juggluco alarms really sound. Nika will play no melodies except «No data». It still says the values, and messages to family go on as before.|Проверьте, что тревоги Juggluco действительно звучат. Ника не будет играть мелодий, кроме «Нет данных». Значения она говорит и дальше, а сообщения родным отправляются как раньше.|Праверце, што трывогі Juggluco сапраўды гучаць. Ніка не будзе іграць мелодый, акрамя «Няма даных». Значэнні яна кажа і далей, а паведамленні родным ідуць як раней.|Sprawdź, czy alarmy Juggluco naprawdę dzwonią. Nika nie będzie grać melodii, oprócz «Brak danych». Wartości mówi nadal, a wiadomości do bliskich idą jak dotąd.|Prüfen Sie, dass die Juggluco-Alarme wirklich ertönen. Nika spielt keine Melodien außer «Keine Daten». Die Werte sagt sie weiter an, und Angehörige werden wie bisher benachrichtigt.
own_jug_note|Мелодію Ніка грає лише для «Немає даних»: якщо Juggluco зависне, це помітить тільки Ніка.|Nika plays a melody only for «No data»: if Juggluco freezes, only Nika will notice.|Мелодию Ника играет только для «Нет данных»: если Juggluco зависнет, это заметит только Ника.|Мелодыю Ніка іграе толькі для «Няма даных»: калі Juggluco завісне, гэта заўважыць толькі Ніка.|Nika gra melodię tylko dla «Brak danych»: jeśli Juggluco się zawiesi, zauważy to tylko Nika.|Nika spielt nur bei «Keine Daten» eine Melodie: Hängt Juggluco, merkt das nur Nika.
own_all_off|Тривоги Ніки вимкнено|Nika alarms are off|Тревоги Ники выключены|Трывогі Нікі выключаны|Alarmy Niki są wyłączone|Nika-Alarme sind aus
own_nodata_off|Якщо Juggluco зависне або датчик відпаде, про це ніхто не попередить. Вимкнути?|If Juggluco freezes or the sensor falls off, nobody will warn you. Turn it off?|Если Juggluco зависнет или датчик отпадёт, об этом никто не предупредит. Выключить?|Калі Juggluco завісне або датчык адпадзе, пра гэта ніхто не папярэдзіць. Выключыць?|Jeśli Juggluco się zawiesi lub czujnik odpadnie, nikt cię nie ostrzeże. Wyłączyć?|Wenn Juggluco hängt oder der Sensor abfällt, warnt Sie niemand. Ausschalten?
own_cal_warn|Juggluco не знає про поправку й тривожитиме за старим числом. Краще вибрати тривоги Ніки.|Juggluco does not know about the correction and will alarm by the old number. It is better to choose the Nika alarms.|Juggluco не знает о поправке и будет тревожить по старому числу. Лучше выбрать тревоги Ники.|Juggluco не ведае пра папраўку і будзе трывожыць паводле старога ліку. Лепш выбраць трывогі Нікі.|Juggluco nie zna poprawki i będzie alarmować według starej liczby. Lepiej wybrać alarmy Niki.|Juggluco kennt die Korrektur nicht und alarmiert nach der alten Zahl. Wählen Sie besser die Nika-Alarme.
al_soon|Може стати низьким|May go low|Может стать низким|Можа стаць нізкім|Może być niski|Könnte niedrig werden
al_longhigh|Довго високий|High for long|Долго высокий|Доўга высокі|Długo wysoki|Lange hoch
al_soon_say|Зараз {0}. Через {1} може бути низький|Now {0}. It may be low in {1}|Сейчас {0}. Через {1} может быть низкий|Зараз {0}. Праз {1} можа быць нізкі|Teraz {0}. Za {1} może być niski|Jetzt {0}. In {1} könnte er niedrig sein
soon_text|Це лише підказка: Ніка бачить, що цукор рівно падає. Звичайні тривоги від неї не залежать.|This is only a hint: Nika sees that the glucose keeps falling. The usual alarms do not depend on it.|Это только подсказка: Ника видит, что сахар ровно падает. Обычные тревоги от неё не зависят.|Гэта толькі падказка: Ніка бачыць, што цукар роўна падае. Звычайныя трывогі ад яе не залежаць.|To tylko podpowiedź: Nika widzi, że cukier równo spada. Zwykłe alarmy od niej nie zależą.|Das ist nur ein Hinweis: Nika sieht, dass der Zucker gleichmäßig fällt. Die üblichen Alarme hängen nicht davon ab.
soon_when|На скільки наперед|How far ahead|На сколько вперёд|На колькі наперад|Z jakim wyprzedzeniem|Wie weit voraus
long_when|Високий безперервно довше ніж|High without a break for more than|Высокий непрерывно дольше чем|Высокі бесперапынна даўжэй за|Wysoki bez przerwy dłużej niż|Ohne Pause hoch länger als
high_delay|Тривожити, коли високий тримається|Alarm when high lasts for|Тревожить, когда высокий держится|Трывожыць, калі высокі трымаецца|Alarm, gdy wysoki trwa|Alarm, wenn hoch anhält für
al_other|Інший час|Another time|Другое время|Іншы час|Inny czas|Andere Zeit
ng_title|Межі для ночі|Night limits|Пределы для ночи|Межы для ночы|Granice na noc|Grenzen für die Nacht
ng_text|Уночі діють окремі межі для низького й високого. Дуже низький один на всю добу. Кольори й графік завжди за денними межами.|At night separate limits apply for low and high. Urgent low is the same all day. Colors and the graph always use the day limits.|Ночью действуют отдельные пределы для низкого и высокого. Очень низкий один на все сутки. Цвета и график всегда по дневным пределам.|Уначы дзейнічаюць асобныя межы для нізкага і высокага. Вельмі нізкі адзін на ўсе суткі. Колеры і графік заўсёды паводле дзённых меж.|W nocy działają osobne granice dla niskiego i wysokiego. Bardzo niski jest taki sam całą dobę. Kolory i wykres zawsze według granic dziennych.|Nachts gelten eigene Grenzen für niedrig und hoch. Sehr niedrig gilt rund um die Uhr gleich. Farben und Verlauf folgen immer den Tagesgrenzen.
ng_on|Окремі межі вночі|Separate limits at night|Отдельные пределы ночью|Асобныя межы ўначы|Osobne granice w nocy|Eigene Grenzen nachts
ng_from|Ніч з|Night from|Ночь с|Ноч з|Noc od|Nacht von
ng_to|Ніч до|Night to|Ночь до|Ноч да|Noc do|Nacht bis
ng_low|Низький уночі, нижче ніж ({0})|Low at night, below ({0})|Низкий ночью, ниже чем ({0})|Нізкі ўначы, ніжэй за ({0})|Niski w nocy, poniżej ({0})|Niedrig nachts, unter ({0})
ng_high|Високий уночі, вище ніж ({0})|High at night, above ({0})|Высокий ночью, выше чем ({0})|Высокі ўначы, вышэй за ({0})|Wysoki w nocy, powyżej ({0})|Hoch nachts, über ({0})
ramp|Наростання звуку|Rising sound|Нарастание звука|Нарастанне гуку|Narastanie dźwięku|Ansteigender Ton
ramp_0|одразу гучно|loud at once|сразу громко|адразу гучна|od razu głośno|sofort laut
vib_first|Якщо звук наростає, вібрація одразу (вимкнено: разом із повною гучністю)|If the sound rises, vibrate at once (off: with full volume)|Если звук нарастает, вибрация сразу (выключено: вместе с полной громкостью)|Калі гук нарастае, вібрацыя адразу (выключана: разам з поўнай гучнасцю)|Jeśli dźwięk narasta, wibracja od razu (wyłączone: z pełną głośnością)|Bei ansteigendem Ton sofort vibrieren (aus: erst bei voller Lautstärke)
p_voice|Керування тривогою голосом|Voice control of alarms|Управление тревогой голосом|Кіраванне трывогай голасам|Sterowanie alarmem głosem|Alarm per Stimme steuern
vc_intro|Під час тривоги Ніка робить паузу, питає «Що зробити?», подає сигнал і слухає. Мелодія повертається сама, навіть якщо Ніка нічого не почула. Мікрофон працює лише під час тривоги.|During an alarm Nika pauses, asks «What should I do?», beeps and listens. The melody comes back by itself even if Nika heard nothing. The microphone works only during an alarm.|Во время тревоги Ника делает паузу, спрашивает «Что сделать?», подаёт сигнал и слушает. Мелодия возвращается сама, даже если Ника ничего не услышала. Микрофон работает только во время тревоги.|Падчас трывогі Ніка робіць паўзу, пытае «Што зрабіць?», падае сігнал і слухае. Мелодыя вяртаецца сама, нават калі Ніка нічога не пачула. Мікрафон працуе толькі падчас трывогі.|Podczas alarmu Nika robi przerwę, pyta «Co zrobić?», daje sygnał i słucha. Melodia wraca sama, nawet jeśli Nika nic nie usłyszała. Mikrofon działa tylko podczas alarmu.|Beim Alarm macht Nika eine Pause, fragt «Was soll ich tun?», piept und hört zu. Die Melodie kommt von selbst zurück, auch wenn Nika nichts gehört hat. Das Mikrofon arbeitet nur während des Alarms.
vc_on|Відповідати на тривогу голосом|Answer alarms by voice|Отвечать на тревогу голосом|Адказваць на трывогу голасам|Odpowiadaj na alarm głosem|Alarme per Stimme beantworten
vc_give_mic|Дозволити мікрофон|Allow the microphone|Разрешить микрофон|Дазволіць мікрафон|Zezwól na mikrofon|Mikrofon erlauben
vc_no_mic|Мікрофон не дозволено. Тривога звучить як завжди, відповідати можна кнопками.|The microphone is not allowed. The alarm sounds as usual, and you can answer with the buttons.|Микрофон не разрешён. Тревога звучит как всегда, отвечать можно кнопками.|Мікрафон не дазволены. Трывога гучыць як заўсёды, адказваць можна кнопкамі.|Mikrofon jest niedozwolony. Alarm dzwoni jak zwykle, można odpowiadać przyciskami.|Das Mikrofon ist nicht erlaubt. Der Alarm ertönt wie immer, antworten können Sie mit den Tasten.
vc_no_rec|На цьому телефоні немає розпізнавання мовлення|This phone has no speech recognition|На этом телефоне нет распознавания речи|На гэтым тэлефоне няма распазнавання маўлення|Ten telefon nie ma rozpoznawania mowy|Dieses Telefon hat keine Spracherkennung
vc_press_again|Дозвіл є. Натисніть ще раз|Allowed. Press again|Разрешение есть. Нажмите ещё раз|Дазвол ёсць. Націсніце яшчэ раз|Zgoda jest. Naciśnij jeszcze raz|Erlaubt. Bitte noch einmal tippen
vc_try|Спробувати|Try it|Попробовать|Паспрабаваць|Wypróbuj|Ausprobieren
vc_heard|Почула: {0}.|Heard: {0}.|Услышала: {0}.|Пачула: {0}.|Usłyszałam: {0}.|Gehört: {0}.
vc_understood|Команда: {0}|Command: {0}|Команда: {0}|Каманда: {0}|Polecenie: {0}|Befehl: {0}
vc_none|не зрозуміла|not understood|не поняла|не зразумела|nie rozumiem|nicht verstanden
vc_sec|Скільки слухати|How long to listen|Сколько слушать|Колькі слухаць|Jak długo słuchać|Wie lange zuhören
vc_sec_night|Скільки слухати вночі, {0}–{1}|How long to listen at night, {0}–{1}|Сколько слушать ночью, {0}–{1}|Колькі слухаць уначы, {0}–{1}|Jak długo słuchać w nocy, {0}–{1}|Wie lange nachts zuhören, {0}–{1}
vc_tries|Скільки спроб|How many tries|Сколько попыток|Колькі спроб|Ile prób|Wie viele Versuche
vc_forever|поки не відповідять|until answered|пока не ответят|пакуль не адкажуць|aż do odpowiedzi|bis zur Antwort
vc_gap|Пауза між спробами|Pause between tries|Пауза между попытками|Паўза паміж спробамі|Przerwa między próbami|Pause zwischen Versuchen
vc_types|Для яких тривог|For which alarms|Для каких тревог|Для якіх трывог|Dla których alarmów|Für welche Alarme
vc_mine|Мої слова|My words|Мои слова|Мае словы|Moje słowa|Meine Wörter
vc_mine_stop|Мої слова для «зупинити», через кому|My words for «stop», separated by commas|Мои слова для «остановить», через запятую|Мае словы для «спыніць», праз коску|Moje słowa dla «zatrzymaj», po przecinku|Meine Wörter für «Stopp», mit Komma getrennt
vc_mine_snooze|Мої слова для «відкласти», через кому|My words for «snooze», separated by commas|Мои слова для «отложить», через запятую|Мае словы для «адкласці», праз коску|Moje słowa dla «odłóż», po przecinku|Meine Wörter für «Pausieren», mit Komma getrennt
vc_words|Що можна сказати|What you can say|Что можно сказать|Што можна сказаць|Co można powiedzieć|Was Sie sagen können
vc_words_text|«Зупини», «стоп», «досить». «Відклади», «відклади на 10 хвилин», «на пів години», «десять». «Який цукор». «Мені погано», «допоможи».|«Stop», «enough», «quiet». «Snooze», «snooze for 10 minutes», «for half an hour», «ten». «What is my glucose». «I feel bad», «help».|«Останови», «стоп», «хватит». «Отложи», «отложи на 10 минут», «на полчаса», «десять». «Какой сахар». «Мне плохо», «помоги».|«Спыні», «стоп», «досыць». «Адкладзі», «адкладзі на 10 хвілін», «на паўгадзіны», «дзесяць». «Які цукар». «Мне дрэнна», «дапамажы».|«Zatrzymaj», «stop», «dość». «Odłóż», «odłóż na 10 minut», «na pół godziny», «dziesięć». «Jaki cukier». «Źle mi», «pomocy».|«Stopp», «genug», «Ruhe». «Später», «pausieren für 10 Minuten», «eine halbe Stunde», «zehn». «Wie viel Zucker». «Mir geht es schlecht», «Hilfe».
vc_ask|Що зробити?|What should I do?|Что сделать?|Што зрабіць?|Co zrobić?|Was soll ich tun?
vc_miss|Не розчула|I did not catch that|Не расслышала|Не расчула|Nie dosłyszałam|Nicht verstanden
vc_stopped|Тривогу зупинено|The alarm is stopped|Тревога остановлена|Трывога спынена|Alarm zatrzymany|Der Alarm ist gestoppt
vc_snoozed|Відкладено на {0}|Snoozed for {0}|Отложено на {0}|Адкладзена на {0}|Odłożono na {0}|Für {0} pausiert
vc_cap_ulow|Цукор дуже низький, відкладаю на {0}|The glucose is very low, snoozing for {0}|Сахар очень низкий, откладываю на {0}|Цукар вельмі нізкі, адкладаю на {0}|Cukier jest bardzo niski, odkładam na {0}|Der Zucker ist sehr niedrig, ich pausiere {0}
vc_cap|Довше не можна, відкладаю на {0}|No longer is allowed, snoozing for {0}|Дольше нельзя, откладываю на {0}|Даўжэй нельга, адкладаю на {0}|Dłużej nie można, odkładam na {0}|Länger geht nicht, ich pausiere {0}
sr_button|кнопка|button|кнопка|кнопка|przycisk|Schaltfläche,Taste
""";

    /** Версія 8: рідні, запитання, графік, щоденник. */
    private static final String V8B = """
p_family|Рідні|Family|Родные|Родныя|Bliscy|Angehörige
help_me|Мені погано|I feel unwell|Мне плохо|Мне дрэнна|Źle się czuję|Mir geht es schlecht
fam_intro|Повідомлення йдуть лише туди, куди ви ввімкнули: у Telegram і SMS на вписані адреси.|Messages go only where you turned them on: to the Telegram and SMS addresses you entered.|Сообщения идут только туда, куда вы включили: в Telegram и SMS на вписанные адреса.|Паведамленні ідуць толькі туды, куды вы ўключылі: у Telegram і SMS на ўпісаныя адрасы.|Wiadomości idą tylko tam, gdzie je włączono: na wpisane adresy Telegram i SMS.|Nachrichten gehen nur dorthin, wo Sie es eingeschaltet haben: an die eingetragenen Telegram- und SMS-Adressen.
fam_none|Рідних ще не вписано. Увімкніть Telegram або SMS у розділі «Пересилання рідним».|No family entered yet. Turn on Telegram or SMS in «Forwarding to family».|Родные ещё не вписаны. Включите Telegram или SMS в разделе «Пересылка родным».|Родных яшчэ не ўпісана. Уключыце Telegram або SMS у раздзеле «Перасылка родным».|Nie wpisano jeszcze bliskich. Włącz Telegram lub SMS w «Przesyłanie bliskim».|Noch keine Angehörigen eingetragen. Schalten Sie Telegram oder SMS unter «Weiterleitung an Angehörige» ein.
fam_last|Останнє повідомлення: {0}|Last message: {0}|Последнее сообщение: {0}|Апошняе паведамленне: {0}|Ostatnia wiadomość: {0}|Letzte Nachricht: {0}
fam_esc|Ніхто не відповів на тривогу|Nobody answered the alarm|Никто не ответил на тревогу|Ніхто не адказаў на трывогу|Nikt nie odpowiedział na alarm|Niemand hat auf den Alarm reagiert
fam_esc_text|Якщо тривогу Ніки ніхто не зупинив і не відклав, рідні отримають число, тренд, час і слова «не відповідає на тривогу».|If nobody stopped or snoozed the Nika alarm, the family gets the number, the trend, the time and the words «not answering the alarm».|Если тревогу Ники никто не остановил и не отложил, родные получат число, тренд, время и слова «не отвечает на тревогу».|Калі трывогу Нікі ніхто не спыніў і не адклаў, родныя атрымаюць лік, трэнд, час і словы «не адказвае на трывогу».|Jeśli nikt nie zatrzymał ani nie odłożył alarmu Niki, bliscy dostaną liczbę, trend, godzinę i słowa «nie odpowiada na alarm».|Wenn niemand den Nika-Alarm stoppt oder pausiert, erhalten Angehörige Zahl, Trend, Uhrzeit und die Worte «reagiert nicht auf den Alarm».
fam_esc_jug|Зараз тривожить Juggluco, тому Ніка не знає, чи відповіли на тривогу, і це не працює. Повідомлення про низький і високий надсилаються.|Juggluco sounds the alarms now, so Nika does not know if they were answered, and this does not work. Messages about low and high are still sent.|Сейчас тревожит Juggluco, поэтому Ника не знает, ответили ли на тревогу, и это не работает. Сообщения о низком и высоком отправляются.|Зараз трывожыць Juggluco, таму Ніка не ведае, ці адказалі на трывогу, і гэта не працуе. Паведамленні пра нізкі і высокі ідуць.|Teraz alarmuje Juggluco, więc Nika nie wie, czy odpowiedziano, i to nie działa. Wiadomości o niskim i wysokim są wysyłane.|Zurzeit alarmiert Juggluco, daher weiß Nika nicht, ob reagiert wurde, und dies funktioniert nicht. Nachrichten bei niedrig und hoch werden weiter gesendet.
fam_after|{0}: написати через|{0}: message after|{0}: написать через|{0}: напісаць праз|{0}: napisz po|{0}: Nachricht nach
fam_loc|Додавати моє останнє місце|Add my last place|Добавлять моё последнее место|Дадаваць маё апошняе месца|Dodawaj moje ostatnie miejsce|Meinen letzten Standort hinzufügen
fam_loc_always|Дозволити місце завжди|Allow location all the time|Разрешить место всегда|Дазволіць месца заўсёды|Zezwól na lokalizację zawsze|Standort immer erlauben
fam_loc_text|Щоб місце дійшло і тоді, коли телефон лежить заблокований, виберіть далі «Дозволити завжди». Без цього повідомлення піде без місця.|To send your place also when the phone is locked, choose «Allow all the time» next. Without it the message goes without the place.|Чтобы место дошло и тогда, когда телефон заблокирован, выберите далее «Разрешить всегда». Без этого сообщение уйдёт без места.|Каб месца дайшло і тады, калі тэлефон заблакаваны, выберыце далей «Дазволіць заўсёды». Без гэтага паведамленне пойдзе без месца.|Aby miejsce dotarło także przy zablokowanym telefonie, wybierz dalej «Zezwalaj zawsze». Bez tego wiadomość pójdzie bez miejsca.|Damit der Standort auch bei gesperrtem Telefon ankommt, wählen Sie gleich «Immer zulassen». Sonst geht die Nachricht ohne Standort.
fam_call|Потім подзвонити на один номер|Then call one number|Потом позвонить на один номер|Потым патэлефанаваць на адзін нумар|Potem zadzwoń pod jeden numer|Danach eine Nummer anrufen
fam_call_num|Номер для дзвінка|Number to call|Номер для звонка|Нумар для званка|Numer do połączenia|Nummer für den Anruf
fam_call_perm|Без дозволу на дзвінки Ніка не зможе подзвонити. Повідомлення надсилатимуться.|Without the call permission Nika cannot call. Messages will still be sent.|Без разрешения на звонки Ника не сможет позвонить. Сообщения будут отправляться.|Без дазволу на званкі Ніка не зможа патэлефанаваць. Паведамленні будуць ісці.|Bez zgody na połączenia Nika nie zadzwoni. Wiadomości będą wysyłane.|Ohne Anrufberechtigung kann Nika nicht anrufen. Nachrichten werden weiter gesendet.
fam_no_emergency|Номери екстрених служб для автоматичного дзвінка вписати не можна|Emergency numbers cannot be used for the automatic call|Номера экстренных служб для автоматического звонка вписать нельзя|Нумары экстранных службаў для аўтаматычнага званка ўпісаць нельга|Numerów alarmowych nie można użyć do automatycznego połączenia|Notrufnummern sind für den automatischen Anruf nicht erlaubt
fam_bad_in|Повідомлення рідним через {0}|Message to family in {0}|Сообщение родным через {0}|Паведамленне родным праз {0}|Wiadomość do bliskich za {0}|Nachricht an Angehörige in {0}
fam_call_in|Дзвінок рідним через {0}|Call to family in {0}|Звонок родным через {0}|Званок родным праз {0}|Połączenie z bliskimi za {0}|Anruf bei Angehörigen in {0}
fam_cancelled|Скасовано|Cancelled|Отменено|Скасавана|Anulowano|Abgebrochen
fam_call_fail|Подзвонити не вдалося|Could not call|Позвонить не удалось|Патэлефанаваць не ўдалося|Nie udało się zadzwonić|Anruf nicht möglich
fam_failed|не вдалося надіслати|could not send|не удалось отправить|не ўдалося адправіць|nie udało się wysłać|Senden fehlgeschlagen
fam_unknown|телефон не підтвердив надсилання|the phone did not confirm sending|телефон не подтвердил отправку|тэлефон не пацвердзіў адпраўку|telefon nie potwierdził wysłania|das Telefon hat das Senden nicht bestätigt
fam_msg_no|Не відповідає на тривогу|Not answering the alarm|Не отвечает на тревогу|Не адказвае на трывогу|Nie odpowiada na alarm|Reagiert nicht auf den Alarm
fam_msg_bad|Просить допомоги|Asks for help|Просит помощи|Просіць дапамогі|Prosi o pomoc|Bittet um Hilfe
fam_place|Місце на {0}|Place at {0}|Место на {0}|Месца на {0}|Miejsce z {0}|Standort um {0}
ask|Запитати|Ask|Спросить|Спытаць|Zapytaj|Fragen
ask_again|Запитати ще|Ask again|Спросить ещё|Спытаць яшчэ|Zapytaj ponownie|Noch einmal fragen
ask_examples|Приклади|Examples|Примеры|Прыклады|Przykłady|Beispiele
ask_unknown|Не зрозуміла.|I did not understand.|Не поняла.|Не зразумела.|Nie rozumiem.|Das habe ich nicht verstanden.
ask_help|Скажіть, наприклад: «Який цукор?», «Що було вночі?», «Коли був низький?», «Який середній сьогодні?», «Скільки часу в нормі за тиждень?», «Запиши інсулін 6».|Say for example: «What is my glucose?», «What happened last night?», «When was I low?», «Average today?», «Time in range this week?», «Record insulin 6».|Скажите, например: «Какой сахар?», «Что было ночью?», «Когда был низкий?», «Какой средний сегодня?», «Сколько времени в норме за неделю?», «Запиши инсулин 6».|Скажыце, напрыклад: «Які цукар?», «Што было ўначы?», «Калі быў нізкі?», «Які сярэдні сёння?», «Колькі часу ў норме за тыдзень?», «Запішы інсулін 6».|Powiedz na przykład: «Jaki cukier?», «Co było w nocy?», «Kiedy był niski?», «Jaka średnia dzisiaj?», «Ile czasu w normie w tym tygodniu?», «Zapisz insulina 6».|Sagen Sie zum Beispiel: «Wie viel Zucker?», «Was war in der Nacht?», «Wann war er niedrig?», «Durchschnitt heute?», «Wie lange im Zielbereich diese Woche?», «Notiere Insulin 6».
ask_no_mic|Без дозволу на мікрофон запитати голосом не вийде|Without the microphone permission you cannot ask by voice|Без разрешения на микрофон спросить голосом не получится|Без дазволу на мікрафон спытаць голасам не атрымаецца|Bez zgody na mikrofon nie można zapytać głosem|Ohne Mikrofonberechtigung geht das Fragen per Stimme nicht
ask_today|Сьогодні|Today|Сегодня|Сёння|Dzisiaj|Heute
ask_week|За тиждень|This week|За неделю|За тыдзень|W tym tygodniu|In dieser Woche
ask_at_today|сьогодні о {0}|today at {0}|сегодня в {0}|сёння а {0}|dzisiaj o {0}|heute um {0}
ask_at_yest|вчора о {0}|yesterday at {0}|вчера в {0}|учора а {0}|wczoraj o {0}|gestern um {0}
ask_mean|{0} середній {1}|{0} the average is {1}|{0} средний {1}|{0} сярэдні {1}|{0} średnia {1}|{0} Durchschnitt {1}
ask_range|{0} в межах {2}–{3}: {1}% часу з даними|{0} within {2}–{3}: {1}% of the time with data|{0} в пределах {2}–{3}: {1}% времени с данными|{0} у межах {2}–{3}: {1}% часу з данымі|{0} w zakresie {2}–{3}: {1}% czasu z danymi|{0} im Bereich {2}–{3}: {1}% der Zeit mit Daten
ask_few|Даних замало|Too little data|Данных мало|Даных мала|Za mało danych|Zu wenige Daten
ask_night|Уночі найнижчий {0} о {1}, найвищий {2} о {3}, середній {4}|At night the lowest was {0} at {1}, the highest {2} at {3}, the average {4}|Ночью самый низкий {0} в {1}, самый высокий {2} в {3}, средний {4}|Уначы самы нізкі {0} а {1}, самы высокі {2} а {3}, сярэдні {4}|W nocy najniższy {0} o {1}, najwyższy {2} o {3}, średnia {4}|Nachts war der niedrigste Wert {0} um {1}, der höchste {2} um {3}, der Durchschnitt {4}
ask_night_none|За ніч даних немає|No data for the night|За ночь данных нет|За ноч даных няма|Brak danych z nocy|Keine Daten für die Nacht
ask_low|Останній низький: {0}, {1}|The last low: {0}, {1}|Последний низкий: {0}, {1}|Апошні нізкі: {0}, {1}|Ostatni niski: {0}, {1}|Zuletzt niedrig: {0}, {1}
ask_low_none|За 14 днів низького не було|No lows in 14 days|За 14 дней низкого не было|За 14 дзён нізкага не было|Przez 14 dni nie było niskiego|In 14 Tagen kein niedriger Wert
sp_detail|Скільки казати|How much to say|Сколько говорить|Колькі казаць|Ile mówić|Wie viel ansagen
sp_short|коротко: лише число|short: only the number|коротко: только число|коратка: толькі лік|krótko: tylko liczba|kurz: nur die Zahl
sp_normal|звичайно|normal|обычно|звычайна|zwykle|normal
sp_full|докладно: число, тренд, стан, коли|full: number, trend, state, when|подробно: число, тренд, состояние, когда|падрабязна: лік, трэнд, стан, калі|szczegółowo: liczba, trend, stan, kiedy|ausführlich: Zahl, Trend, Zustand, wann
gr_title|Графік|Graph|График|Графік|Wykres|Verlauf
graph_h|Графік за {0}|Graph for {0}|График за {0}|Графік за {0}|Wykres za {0}|Verlauf über {0}
gr_span|За скільки|Period|За сколько|За колькі|Okres|Zeitraum
gr_empty|За {0} даних немає|No data for {0}|За {0} данных нет|За {0} даных няма|Brak danych za {0}|Keine Daten für {0}
gr_words|За {0} від {1} до {2}. Найвищий о {3}.|Over {0} from {1} to {2}. The highest was at {3}.|За {0} от {1} до {2}. Самый высокий в {3}.|За {0} ад {1} да {2}. Самы высокі а {3}.|Za {0} od {1} do {2}. Najwyższy o {3}.|In {0} von {1} bis {2}. Der höchste Wert war um {3}.
gr_now|Зараз {0}.|Now {0}.|Сейчас {0}.|Зараз {0}.|Teraz {0}.|Jetzt {0}.
gr_play|Зіграти графік звуком|Play the graph as sound|Сыграть график звуком|Сыграць графік гукам|Zagraj wykres dźwiękiem|Verlauf als Ton abspielen
gr_sec|Скільки грати|How long to play|Сколько играть|Колькі іграць|Jak długo grać|Abspieldauer
gr_say|Сказати словами|Say it in words|Сказать словами|Сказаць словамі|Powiedz słowami|In Worten ansagen
gr_finger|Ведіть пальцем по графіку: Ніка каже час і число.|Move a finger over the graph: Nika says the time and the number.|Ведите пальцем по графику: Ника говорит время и число.|Вядзіце пальцам па графіку: Ніка кажа час і лік.|Przesuwaj palcem po wykresie: Nika mówi godzinę i liczbę.|Fahren Sie mit dem Finger über den Verlauf: Nika sagt Uhrzeit und Zahl.
gr_list|Список по годинах|List by hours|Список по часам|Спіс па гадзінах|Lista według godzin|Liste nach Stunden
gr_row|середній {0}, від {1} до {2}|average {0}, from {1} to {2}|средний {0}, от {1} до {2}|сярэдні {0}, ад {1} да {2}|średnia {0}, od {1} do {2}|Durchschnitt {0}, von {1} bis {2}
gr_hole|немає даних|no data|нет данных|няма даных|brak danych|keine Daten
p_vib|Вібрація замість голосу|Vibration instead of voice|Вибрация вместо голоса|Вібрацыя замест голасу|Wibracja zamiast głosu|Vibration statt Stimme
vb_intro|Низький: три довгі. У нормі: одна коротка. Високий: дві довгі. Якщо падає, наприкінці ще один короткий поштовх, якщо росте, два.|Low: three long. In range: one short. High: two long. If falling, one more short pulse at the end, if rising, two.|Низкий: три длинные. В норме: одна короткая. Высокий: две длинные. Если падает, в конце ещё один короткий толчок, если растёт, два.|Нізкі: тры доўгія. У норме: адна кароткая. Высокі: дзве доўгія. Калі падае, у канцы яшчэ адзін кароткі штуршок, калі расце, два.|Niski: trzy długie. W normie: jedna krótka. Wysoki: dwie długie. Gdy spada, na końcu jeszcze jeden krótki impuls, gdy rośnie, dwa.|Niedrig: drei lange. Im Zielbereich: eine kurze. Hoch: zwei lange. Bei fallendem Wert am Ende noch ein kurzer Impuls, bei steigendem zwei.
vb_when|Коли вібрувати замість голосу|When to vibrate instead of speaking|Когда вибрировать вместо голоса|Калі вібраваць замест голасу|Kiedy wibrować zamiast mówić|Wann vibrieren statt sprechen
vb_off|ніколи|never|никогда|ніколі|nigdy|nie
vb_demand|на вимогу|on demand|по запросу|на запыт|na żądanie|auf Anfrage
vb_each|для кожного нового значення|for each new value|для каждого нового значения|для кожнага новага значэння|dla każdej nowej wartości|bei jedem neuen Wert
vb_both|завжди|always|всегда|заўсёды|zawsze|immer
vb_try|Спробувати|Try|Попробовать|Паспрабаваць|Wypróbuj|Ausprobieren
vb_down|у нормі, падає|in range, falling|в норме, падает|у норме, падае|w normie, spada|im Zielbereich, fällt
vb_up|у нормі, росте|in range, rising|в норме, растёт|у норме, расце|w normie, rośnie|im Zielbereich, steigt
p_events|Щоденник подій|Event diary|Дневник событий|Дзённік падзей|Dziennik zdarzeń|Ereignis-Tagebuch
ev_voice|Записати голосом|Record by voice|Записать голосом|Запісаць голасам|Zapisz głosem|Per Sprache eintragen
ev_add|Записати|Record|Записать|Запісаць|Zapisz|Eintragen
ev_short|Короткий інсулін|Short insulin|Короткий инсулин|Кароткі інсулін|Insulina krótka|Kurzwirksames Insulin
ev_long|Довгий інсулін|Long insulin|Длинный инсулин|Доўгі інсулін|Insulina długa|Langwirksames Insulin
ev_carbs|Вуглеводи|Carbs|Углеводы|Вугляводы|Węglowodany|Kohlenhydrate
ev_food|Їжа|Food|Еда|Ежа|Jedzenie|Essen
ev_move|Рух|Movement|Движение|Рух|Ruch|Bewegung
ev_meds|Ліки|Medicine|Лекарства|Лекі|Leki|Medikamente
ev_finger|Замір із пальця|Finger reading|Замер из пальца|Замер з пальца|Pomiar z palca|Messung am Finger
ev_sensor|Датчик|Sensor|Датчик|Датчык|Czujnik|Sensor
ev_note|Нотатка|Note|Заметка|Нататка|Notatka|Notiz
ev_text|Текст|Text|Текст|Тэкст|Tekst|Text
ev_time|Час: {0}|Time: {0}|Время: {0}|Час: {0}|Czas: {0}|Zeit: {0}
ev_save_q|Зберегти?|Save?|Сохранить?|Захаваць?|Zapisać?|Speichern?
ev_saved|Записано: {0}|Recorded: {0}|Записано: {0}|Запісана: {0}|Zapisano: {0}|Eingetragen: {0}
ev_no_number|{0}: перевірте число|{0}: check the number|{0}: проверьте число|{0}: праверце лік|{0}: sprawdź liczbę|{0}: Zahl prüfen
ev_foods|Улюблені страви|Favorite dishes|Любимые блюда|Улюбёныя стравы|Ulubione potrawy|Lieblingsgerichte
ev_foods_edit|Змінити список страв|Edit the list of dishes|Изменить список блюд|Змяніць спіс страў|Zmień listę potraw|Gerichte bearbeiten
ev_foods_text|Назвіть страву так, як скажете голосом, наприклад «Мій сніданок». Сказана голосом, вона записується одразу.|Name the dish the way you will say it, for example «My breakfast». Said aloud, it is recorded at once.|Назовите блюдо так, как скажете голосом, например «Мой завтрак». Сказанное голосом записывается сразу.|Назавіце страву так, як скажаце голасам, напрыклад «Мой сняданак». Сказаная голасам, яна запісваецца адразу.|Nazwij potrawę tak, jak ją wypowiesz, na przykład «Moje śniadanie». Wypowiedziana głosem zapisuje się od razu.|Nennen Sie das Gericht so, wie Sie es sagen, zum Beispiel «Mein Frühstück». Gesprochen wird es sofort eingetragen.
ev_food_name|Назва страви|Name of the dish|Название блюда|Назва стравы|Nazwa potrawy|Name des Gerichts
ev_food_del|Видалити: {0}, {1}|Delete: {0}, {1}|Удалить: {0}, {1}|Выдаліць: {0}, {1}|Usuń: {0}, {1}|Löschen: {0}, {1}
ev_list|Записи|Entries|Записи|Запісы|Wpisy|Einträge
ev_after_up|За 2 години після їжі піднявся на {0}|Rose by {0} within 2 hours after the meal|За 2 часа после еды поднялся на {0}|За 2 гадзіны пасля ежы падняўся на {0}|W 2 godziny po jedzeniu wzrósł o {0}|In 2 Stunden nach dem Essen um {0} gestiegen
ev_after_no|За 2 години після їжі не піднявся|Did not rise within 2 hours after the meal|За 2 часа после еды не поднялся|За 2 гадзіны пасля ежы не падняўся|W 2 godziny po jedzeniu nie wzrósł|In 2 Stunden nach dem Essen nicht gestiegen
ev_no_dose|Програма лише записує. Дозу інсуліну вона не рахує і не радить.|The app only records. It does not calculate or advise insulin doses.|Программа только записывает. Дозу инсулина она не считает и не советует.|Праграма толькі запісвае. Дозу інсуліну яна не лічыць і не раіць.|Aplikacja tylko zapisuje. Nie liczy i nie doradza dawek insuliny.|Die App zeichnet nur auf. Sie berechnet und empfiehlt keine Insulindosis.
""";

    /** Версія 8: нагадування, звіти, вигляд, перше налаштування. */
    private static final String V8C = """
p_remind|Нагадування|Reminders|Напоминания|Напаміны|Przypomnienia|Erinnerungen
rm_title|Нагадування|Reminder|Напоминание|Напамін|Przypomnienie|Erinnerung
rm_add|Додати нагадування|Add a reminder|Добавить напоминание|Дадаць напамін|Dodaj przypomnienie|Erinnerung hinzufügen
rm_meds|Ліки|Medicine|Лекарства|Лекі|Leki|Medikamente
rm_check|Перевірте цукор|Check your glucose|Проверьте сахар|Праверце цукар|Sprawdź cukier|Zucker prüfen
rm_sensor|Замінити датчик|Replace the sensor|Заменить датчик|Замяніць датчык|Wymień czujnik|Sensor wechseln
rm_other|Інше|Other|Другое|Іншае|Inne|Anderes
rm_kind|Про що|About|О чём|Пра што|O czym|Worüber
rm_text|Свій текст, якщо треба|Your own text, if needed|Свой текст, если нужно|Свой тэкст, калі трэба|Własny tekst, jeśli trzeba|Eigener Text, falls nötig
rm_time|Час|Time|Время|Час|Godzina|Uhrzeit
rm_repeat|Повтор|Repeat|Повтор|Паўтор|Powtarzanie|Wiederholung
rm_once|один раз|once|один раз|адзін раз|raz|einmal
rm_daily|щодня|every day|каждый день|штодня|codziennie|täglich
rm_days|вибрані дні|chosen days|выбранные дни|выбраныя дні|wybrane dni|bestimmte Tage
rm_every|раз на {0} днів|every {0} days|раз в {0} дней|раз на {0} дзён|co {0} dni|alle {0} Tage
rm_week|понеділок,вівторок,середа,четвер,п'ятниця,субота,неділя|Monday,Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday|понедельник,вторник,среда,четверг,пятница,суббота,воскресенье|панядзелак,аўторак,серада,чацвер,пятніца,субота,нядзеля|poniedziałek,wtorek,środa,czwartek,piątek,sobota,niedziela|Montag,Dienstag,Mittwoch,Donnerstag,Freitag,Samstag,Sonntag
rm_no_days|Виберіть хоча б один день|Choose at least one day|Выберите хотя бы один день|Выберыце хаця б адзін дзень|Wybierz co najmniej jeden dzień|Wählen Sie mindestens einen Tag
rm_saved|Збережено. Наступне: {0}|Saved. Next: {0}|Сохранено. Следующее: {0}|Захавана. Наступнае: {0}|Zapisano. Następne: {0}|Gespeichert. Nächste: {0}
rm_done|Зроблено|Done|Сделано|Зроблена|Zrobione|Erledigt
rm_later|Через 10 хвилин|In 10 minutes|Через 10 минут|Праз 10 хвілін|Za 10 minut|In 10 Minuten
rm_skip|Пропустити|Skip|Пропустить|Прапусціць|Pomiń|Überspringen
rm_after_low|Після низького цукру нагадати перевірити через 15 хвилин|After a low, remind me to check in 15 minutes|После низкого сахара напомнить проверить через 15 минут|Пасля нізкага цукру нагадаць праверыць праз 15 хвілін|Po niskim cukrze przypomnij o sprawdzeniu za 15 minut|Nach niedrigem Zucker in 15 Minuten ans Prüfen erinnern
rm_exact|Дозволити точний час|Allow exact time|Разрешить точное время|Дазволіць дакладны час|Zezwól na dokładny czas|Genaue Uhrzeit erlauben
rm_exact_text|Без цього дозволу нагадування можуть запізнюватися.|Without this permission reminders may be late.|Без этого разрешения напоминания могут опаздывать.|Без гэтага дазволу напаміны могуць спазняцца.|Bez tej zgody przypomnienia mogą się spóźniać.|Ohne diese Berechtigung können Erinnerungen zu spät kommen.
mr_on|Ранковий підсумок голосом|Morning summary by voice|Утренний итог голосом|Ранішні вынік голасам|Poranne podsumowanie głosem|Morgendliche Zusammenfassung per Stimme
mr_time|Час підсумку|Summary time|Время итога|Час выніку|Godzina podsumowania|Uhrzeit der Zusammenfassung
mr_hear|Почути підсумок зараз|Hear the summary now|Услышать итог сейчас|Пачуць вынік зараз|Posłuchaj podsumowania teraz|Zusammenfassung jetzt anhören
mr_calm|Ніч спокійна, найнижчий {0} о {1}|A calm night, the lowest was {0} at {1}|Ночь спокойная, самый низкий {0} в {1}|Ноч спакойная, самы нізкі {0} а {1}|Spokojna noc, najniższy {0} o {1}|Ruhige Nacht, der niedrigste Wert war {0} um {1}
mr_low|Уночі був низький: {0} о {1}|There was a low at night: {0} at {1}|Ночью был низкий: {0} в {1}|Уначы быў нізкі: {0} а {1}|W nocy był niski: {0} o {1}|Nachts war der Zucker niedrig: {0} um {1}
mr_high|Уночі був високий: {0} о {1}. Найнижчий {2}|There was a high at night: {0} at {1}. The lowest was {2}|Ночью был высокий: {0} в {1}. Самый низкий {2}|Уначы быў высокі: {0} а {1}. Самы нізкі {2}|W nocy był wysoki: {0} o {1}. Najniższy {2}|Nachts war der Zucker hoch: {0} um {1}. Der niedrigste Wert war {2}
mr_gaps|Були пропуски даних|Some data was missing|Были пропуски данных|Былі пропускі даных|Były przerwy w danych|Es fehlten Daten
p_report|Звіти|Reports|Отчёты|Справаздачы|Raporty|Berichte
rp_title|Звіт Ніки Глюкози|Nika Glucose report|Отчёт Ники Глюкозы|Справаздача Нікі Глюкозы|Raport Nika Glukoza|Bericht von Nika Glukose
rp_span|За який час|Period|За какое время|За які час|Okres|Zeitraum
rp_day|доба|one day|сутки|суткі|doba|ein Tag
rp_days|{0} днів|{0} days|{0} дней|{0} дзён|{0} dni|{0} Tage
rp_text|Поділитися текстом|Share as text|Поделиться текстом|Падзяліцца тэкстам|Udostępnij jako tekst|Als Text teilen
rp_pdf|PDF для лікаря|PDF for the doctor|PDF для врача|PDF для ўрача|PDF dla lekarza|PDF für den Arzt
rp_period|Від {0} до {1}|From {0} to {1}|С {0} по {1}|Ад {0} да {1}|Od {0} do {1}|Von {0} bis {1}
rp_mean|Середній: {0}|Average: {0}|Средний: {0}|Сярэдні: {0}|Średnia: {0}|Durchschnitt: {0}
rp_min|Найнижчий: {0}, {1}|Lowest: {0}, {1}|Самый низкий: {0}, {1}|Самы нізкі: {0}, {1}|Najniższy: {0}, {1}|Niedrigster Wert: {0}, {1}
rp_max|Найвищий: {0}, {1}|Highest: {0}, {1}|Самый высокий: {0}, {1}|Самы высокі: {0}, {1}|Najwyższy: {0}, {1}|Höchster Wert: {0}, {1}
rp_share|Частка часу. Межі загальноприйняті міжнародні, а не ваші особисті:|Share of time. The limits are the common international ones, not your personal ones:|Доля времени. Границы общепринятые международные, а не ваши личные:|Доля часу. Межы агульнапрынятыя міжнародныя, а не вашы асабістыя:|Udział czasu. Granice są ogólnie przyjęte międzynarodowe, a nie osobiste:|Zeitanteile. Die Grenzen sind die üblichen internationalen, nicht Ihre persönlichen:
rp_below|нижче {0}|below {0}|ниже {0}|ніжэй за {0}|poniżej {0}|unter {0}
rp_in|{0}–{1}, у межах|{0}–{1}, in range|{0}–{1}, в пределах|{0}–{1}, у межах|{0}–{1}, w zakresie|{0}–{1}, im Bereich
rp_above|вище {0}|above {0}|выше {0}|вышэй за {0}|powyżej {0}|über {0}
rp_lows|Низький, нижче {0}: разів {1}, найдовший {2}|Low, below {0}: times {1}, the longest {2}|Низкий, ниже {0}: раз {1}, самый долгий {2}|Нізкі, ніжэй за {0}: разоў {1}, самы доўгі {2}|Niski, poniżej {0}: razy {1}, najdłuższy {2}|Niedrig, unter {0}: Anzahl {1}, am längsten {2}
rp_no_lows|Низького, нижче {0}, не було|No lows below {0}|Низкого, ниже {0}, не было|Нізкага, ніжэй за {0}, не было|Nie było niskiego, poniżej {0}|Kein niedriger Wert unter {0}
rp_gmi|Орієнтовний HbA1c (GMI): {0}%. Аналіз крові не замінює|Estimated HbA1c (GMI): {0}%. It does not replace a blood test|Ориентировочный HbA1c (GMI): {0}%. Анализ крови не заменяет|Арыенціровачны HbA1c (GMI): {0}%. Аналіз крыві не замяняе|Szacowane HbA1c (GMI): {0}%. Nie zastępuje badania krwi|Geschätzter HbA1c (GMI): {0}%. Ersetzt keinen Bluttest
rp_gmi_no|Орієнтовного HbA1c немає: потрібно 14 днів і щонайменше 70% даних|No estimated HbA1c: it needs 14 days and at least 70% of data|Ориентировочного HbA1c нет: нужно 14 дней и не меньше 70% данных|Арыенціровачнага HbA1c няма: патрэбна 14 дзён і не менш за 70% даных|Brak szacowanego HbA1c: potrzeba 14 dni i co najmniej 70% danych|Kein geschätzter HbA1c: nötig sind 14 Tage und mindestens 70% Daten
rp_cover|Дані були {0}% часу|Data was present {0}% of the time|Данные были {0}% времени|Даныя былі {0}% часу|Dane były przez {0}% czasu|Daten lagen {0}% der Zeit vor
rp_cal|Частину значень виправлено калібруванням за глюкометром|Some values were corrected by calibration with a meter|Часть значений исправлена калибровкой по глюкометру|Частка значэнняў выпраўлена каліброўкай паводле глюкометра|Część wartości poprawiono kalibracją według glukometru|Ein Teil der Werte wurde per Kalibrierung mit dem Messgerät korrigiert
rp_nocal|Значення з датчика, без калібрування в Ніці|Values from the sensor, without calibration in Nika|Значения с датчика, без калибровки в Нике|Значэнні з датчыка, без каліброўкі ў Ніцы|Wartości z czujnika, bez kalibracji w Nice|Werte vom Sensor, ohne Kalibrierung in Nika
m_diary|Щоденник і нагадування|Diary and reminders|Дневник и напоминания|Дзённік і напаміны|Dziennik i przypomnienia|Tagebuch und Erinnerungen
m_notif|Сповіщення і віджети|Notifications and widgets|Уведомления и виджеты|Апавяшчэнні і віджэты|Powiadomienia i widżety|Benachrichtigungen und Widgets
p_look|Вигляд і зір|Look and vision|Вид и зрение|Выгляд і зрок|Wygląd i wzrok|Aussehen und Sehen
lk_sample|Зразок: у нормі, повільно росте|Sample: in range, rising slowly|Образец: в норме, медленно растёт|Узор: у норме, павольна расце|Wzór: w normie, powoli rośnie|Muster: im Zielbereich, steigt langsam
lk_text|Розмір тексту|Text size|Размер текста|Памер тэксту|Rozmiar tekstu|Textgröße
lk_digits|Розмір цифр цукру|Size of the glucose number|Размер цифр сахара|Памер лічбаў цукру|Rozmiar cyfr cukru|Größe der Zuckerzahl
lk_btn|Розмір тексту кнопок|Button text size|Размер текста кнопок|Памер тэксту кнопак|Rozmiar tekstu przycisków|Textgröße der Tasten
lk_icon|Розмір значків|Icon size|Размер значков|Памер значкоў|Rozmiar ikon|Symbolgröße
lk_theme|Тема|Theme|Тема|Тэма|Motyw|Design
lk_t_sys|як у телефоні|as on the phone|как в телефоне|як у тэлефоне|jak w telefonie|wie im Telefon
lk_t_light|світла|light|светлая|светлая|jasny|hell
lk_t_dark|темна|dark|тёмная|цёмная|ciemny|dunkel
lk_t_by|чорна з жовтим|black with yellow|чёрная с жёлтым|чорная з жоўтым|czarny z żółtym|Schwarz mit Gelb
lk_t_bw|чорна з білим|black with white|чёрная с белым|чорная з белым|czarny z białym|Schwarz mit Weiß
lk_bold|Жирний текст|Bold text|Жирный текст|Тлусты тэкст|Pogrubiony tekst|Fetter Text
lk_border|Рамки кнопок|Button borders|Рамки кнопок|Рамкі кнопак|Ramki przycisków|Rahmen um Tasten
lk_cb|Кольори, які легше розрізнити: синій замість зеленого|Colors easier to tell apart: blue instead of green|Цвета, которые легче различить: синий вместо зелёного|Колеры, якія лягчэй адрозніць: сіні замест зялёнага|Kolory łatwiejsze do odróżnienia: niebieski zamiast zielonego|Leichter unterscheidbare Farben: Blau statt Grün
lk_noanim|Вимкнути анімації|Turn off animations|Отключить анимации|Адключыць анімацыі|Wyłącz animacje|Animationen ausschalten
lk_line|Товщина лінії і точок графіка|Thickness of the graph line and points|Толщина линии и точек графика|Таўшчыня лініі і кропак графіка|Grubość linii i punktów wykresu|Dicke von Linie und Punkten im Verlauf
big_title|Великі цифри|Big digits|Большие цифры|Вялікія лічбы|Duże cyfry|Große Ziffern
ui_mode|Скільки налаштувань показувати|How many settings to show|Сколько настроек показывать|Колькі налад паказваць|Ile ustawień pokazywać|Wie viele Einstellungen zeigen
ui_simple|просто: лише головне|simple: only the main ones|просто: только главное|проста: толькі галоўнае|prosto: tylko najważniejsze|einfach: nur das Wichtigste
ui_full|докладно: усі|detailed: all|подробно: все|падрабязна: усе|szczegółowo: wszystkie|ausführlich: alle
ui_more|Показати всі налаштування|Show all settings|Показать все настройки|Паказаць усе налады|Pokaż wszystkie ustawienia|Alle Einstellungen zeigen
sr_title|Пошук налаштувань|Search settings|Поиск настроек|Пошук налад|Szukaj ustawień|Einstellungen suchen
sr_field|Що шукати|What to find|Что искать|Што шукаць|Czego szukać|Wonach suchen
sr_count|Знайдено: {0}|Found: {0}|Найдено: {0}|Знойдзена: {0}|Znaleziono: {0}|Gefunden: {0}
su_title|Перше налаштування|First setup|Первая настройка|Першая наладка|Pierwsza konfiguracja|Ersteinrichtung
su_again|Перше налаштування по кроках|First setup step by step|Первая настройка по шагам|Першая наладка па кроках|Pierwsza konfiguracja krok po kroku|Ersteinrichtung Schritt für Schritt
su_step|Крок {0} з {1}. {2}|Step {0} of {1}. {2}|Шаг {0} из {1}. {2}|Крок {0} з {1}. {2}|Krok {0} z {1}. {2}|Schritt {0} von {1}. {2}
su_skip|Пропустити або далі|Skip or next|Пропустить или далее|Прапусціць або далей|Pomiń lub dalej|Überspringen oder weiter
su_leave|Закінчити налаштування|Finish the setup|Закончить настройку|Скончыць наладку|Zakończ konfigurację|Einrichtung beenden
su_style|Як вам зручніше?|What suits you best?|Как вам удобнее?|Як вам зручней?|Jak ci wygodniej?|Was passt Ihnen am besten?
su_style_text|Це можна змінити пізніше в розділі «Вигляд і зір».|You can change this later in «Look and vision».|Это можно изменить позже в разделе «Вид и зрение».|Гэта можна змяніць пазней у раздзеле «Выгляд і зрок».|Możesz to później zmienić w «Wygląd i wzrok».|Sie können es später unter «Aussehen und Sehen» ändern.
su_hear|Слухати|Listening|Слушать|Слухаць|Słuchać|Hören
su_big|Великий текст|Large text|Крупный текст|Вялікі тэкст|Duży tekst|Großer Text
su_plain|Звичайний вигляд|Usual look|Обычный вид|Звычайны выгляд|Zwykły wygląd|Normales Aussehen
su_jug|У Juggluco відкрийте «Налаштування», «Обмін даними», увімкніть «xDrip broadcast» і виберіть «Ніка Глюкоза». Лишіть це вікно відкритим: воно саме скаже, коли прийде перше значення.|In Juggluco open «Settings», «Exchange data», turn on «xDrip broadcast» and choose «Nika Glucose». Keep this window open: it will tell you when the first value comes.|В Juggluco откройте «Настройки», «Обмен данными», включите «xDrip broadcast» и выберите «Ника Глюкоза». Оставьте это окно открытым: оно само скажет, когда придёт первое значение.|У Juggluco адкрыйце «Налады», «Абмен данымі», уключыце «xDrip broadcast» і выберыце «Ніка Глюкоза». Пакіньце гэта акно адкрытым: яно само скажа, калі прыйдзе першае значэнне.|W Juggluco otwórz «Ustawienia», «Wymiana danych», włącz «xDrip broadcast» i wybierz «Nika Glukoza». Zostaw to okno otwarte: samo powie, gdy przyjdzie pierwsza wartość.|Öffnen Sie in Juggluco «Einstellungen», «Datenaustausch», schalten Sie «xDrip broadcast» ein und wählen Sie «Nika Glukose». Lassen Sie dieses Fenster offen: Es meldet den ersten Wert.
su_jug_ok|Перше значення прийшло: {0}. Можна далі.|The first value has come: {0}. You can go on.|Первое значение пришло: {0}. Можно дальше.|Першае значэнне прыйшло: {0}. Можна далей.|Przyszła pierwsza wartość: {0}. Można dalej.|Der erste Wert ist da: {0}. Es kann weitergehen.
su_cal|Калібрування виправляє число за глюкометром. Якщо не знаєте, що вибрати, лишіть «Ніде».|Calibration corrects the number by your meter. If you are not sure, leave «Nowhere».|Калибровка исправляет число по глюкометру. Если не знаете, что выбрать, оставьте «Нигде».|Каліброўка выпраўляе лік паводле глюкометра. Калі не ведаеце, што выбраць, пакіньце «Нідзе».|Kalibracja poprawia liczbę według glukometru. Jeśli nie wiesz, co wybrać, zostaw «Nigdzie».|Die Kalibrierung korrigiert die Zahl nach dem Messgerät. Wenn Sie unsicher sind, lassen Sie «Nirgends».
su_owner|Поки ви не звикли до Ніки, найнадійніше лишити обидві.|Until you are used to Nika, keeping both is the safest.|Пока вы не привыкли к Нике, надёжнее всего оставить обе.|Пакуль вы не прывыклі да Нікі, найнадзейней пакінуць абедзве.|Zanim przyzwyczaisz się do Niki, najbezpieczniej zostawić obie.|Bis Sie sich an Nika gewöhnt haben, sind beide am sichersten.
su_perms|Дозволи|Permissions|Разрешения|Дазволы|Uprawnienia|Berechtigungen
su_perms_ok|Усі потрібні дозволи є.|All needed permissions are given.|Все нужные разрешения есть.|Усе патрэбныя дазволы ёсць.|Wszystkie potrzebne zgody są.|Alle nötigen Berechtigungen sind erteilt.
su_perms_more|Ще потрібні:|Still needed:|Ещё нужны:|Яшчэ патрэбны:|Potrzebne jeszcze:|Noch nötig:
su_allow|Дозволити|Allow|Разрешить|Дазволіць|Zezwól|Erlauben
pm_notif|Сповіщення: через них видно цукор і приходить тривога.|Notifications: they show the glucose and bring the alarm.|Уведомления: через них виден сахар и приходит тревога.|Апавяшчэнні: праз іх бачны цукар і прыходзіць трывога.|Powiadomienia: pokazują cukier i przynoszą alarm.|Benachrichtigungen: Sie zeigen den Zucker und bringen den Alarm.
pm_overlay|Вікно поверх програм: щоб тривога з'явилася, коли ви користуєтеся телефоном.|Window over other apps: so the alarm appears while you use the phone.|Окно поверх программ: чтобы тревога появилась, когда вы пользуетесь телефоном.|Акно паверх праграм: каб трывога з'явілася, калі вы карыстаецеся тэлефонам.|Okno nad aplikacjami: aby alarm pojawił się, gdy używasz telefonu.|Fenster über anderen Apps: damit der Alarm erscheint, während Sie das Telefon benutzen.
pm_full|На весь екран: щоб тривога з'явилася на заблокованому телефоні.|Full screen: so the alarm appears on the locked phone.|На весь экран: чтобы тревога появилась на заблокированном телефоне.|На ўвесь экран: каб трывога з'явілася на заблакаваным тэлефоне.|Pełny ekran: aby alarm pojawił się na zablokowanym telefonie.|Vollbild: damit der Alarm auf dem gesperrten Telefon erscheint.
pm_battery|Батарея без обмежень: щоб телефон не зупиняв Ніку вночі.|No battery limits: so the phone does not stop Nika at night.|Батарея без ограничений: чтобы телефон не останавливал Нику ночью.|Батарэя без абмежаванняў: каб тэлефон не спыняў Ніку ўначы.|Bateria bez ograniczeń: aby telefon nie zatrzymywał Niki w nocy.|Akku ohne Einschränkung: damit das Telefon Nika nachts nicht stoppt.
pm_mic|Мікрофон: лише для запитань голосом і відповіді на тривогу. Можна пропустити.|Microphone: only for voice questions and answering an alarm. You can skip it.|Микрофон: только для вопросов голосом и ответа на тревогу. Можно пропустить.|Мікрафон: толькі для пытанняў голасам і адказу на трывогу. Можна прапусціць.|Mikrofon: tylko do pytań głosem i odpowiedzi na alarm. Można pominąć.|Mikrofon: nur für gesprochene Fragen und Antworten auf Alarme. Sie können es überspringen.
pm_xiaomi|На Xiaomi увімкніть ще «Показувати на екрані блокування» і «Відкривати вікна у фоновому режимі».|On Xiaomi also turn on «Show on lock screen» and «Open new windows while running in the background».|На Xiaomi включите ещё «Показывать на экране блокировки» и «Открывать окна в фоновом режиме».|На Xiaomi ўключыце яшчэ «Паказваць на экране блакіроўкі» і «Адкрываць вокны ў фонавым рэжыме».|Na Xiaomi włącz też «Pokazuj na ekranie blokady» i «Otwieraj okna w tle».|Schalten Sie bei Xiaomi zusätzlich «Auf Sperrbildschirm anzeigen» und «Fenster im Hintergrund öffnen» ein.
pmn_notif|Сповіщення|Notifications|Уведомления|Апавяшчэнні|Powiadomienia|Benachrichtigungen
pmn_overlay|Вікно поверх програм|Window over other apps|Окно поверх программ|Акно паверх праграм|Okno nad aplikacjami|Fenster über anderen Apps
pmn_full|На весь екран|Full screen|На весь экран|На ўвесь экран|Pełny ekran|Vollbild
pmn_battery|Батарея без обмежень|No battery limits|Батарея без ограничений|Батарэя без абмежаванняў|Bateria bez ograniczeń|Akku ohne Einschränkung
pmn_mic|Мікрофон|Microphone|Микрофон|Мікрафон|Mikrofon|Mikrofon
pmn_xiaomi|Дозволи Xiaomi|Xiaomi permissions|Разрешения Xiaomi|Дазволы Xiaomi|Uprawnienia Xiaomi|Xiaomi-Berechtigungen
su_test|Пробна тривога|Test alarm|Пробная тревога|Пробная трывога|Próbny alarm|Probealarm
su_test_text|Натисніть і заблокуйте телефон. За 15 секунд має зазвучати тривога, а екран засвітитися. Якщо цього не сталося, поверніться до дозволів.|Press it and lock the phone. In 15 seconds the alarm should sound and the screen should light up. If not, go back to the permissions.|Нажмите и заблокируйте телефон. Через 15 секунд должна зазвучать тревога, а экран засветиться. Если этого не произошло, вернитесь к разрешениям.|Націсніце і заблакуйце тэлефон. Праз 15 секунд павінна загучаць трывога, а экран засвяціцца. Калі гэтага не адбылося, вярніцеся да дазволаў.|Naciśnij i zablokuj telefon. Po 15 sekundach powinien zadzwonić alarm, a ekran się zaświecić. Jeśli nie, wróć do uprawnień.|Tippen Sie und sperren Sie das Telefon. Nach 15 Sekunden sollte der Alarm ertönen und der Bildschirm angehen. Wenn nicht, gehen Sie zurück zu den Berechtigungen.
su_test_go|Тривога через 15 секунд|Alarm in 15 seconds|Тревога через 15 секунд|Трывога праз 15 секунд|Alarm za 15 sekund|Alarm in 15 Sekunden
su_test_wait|Заблокуйте телефон і зачекайте|Lock the phone and wait|Заблокируйте телефон и подождите|Заблакуйце тэлефон і пачакайце|Zablokuj telefon i poczekaj|Sperren Sie das Telefon und warten Sie
su_end|Готово|Done|Готово|Гатова|Gotowe|Fertig
su_end_text|Повернутися до цих кроків можна в розділі «Допомога».|You can return to these steps in «Help».|Вернуться к этим шагам можно в разделе «Помощь».|Вярнуцца да гэтых крокаў можна ў раздзеле «Дапамога».|Do tych kroków możesz wrócić w «Pomoc».|Zu diesen Schritten kommen Sie über «Hilfe» zurück.
h_v8|Що нового у версії 9|What is new in version 9|Что нового в версии 9|Што новага ў версіі 9|Co nowego w wersji 9|Neu in Version 9
h_v8_text|Усе нове вимкнене, поки ви самі не ввімкнете. Калібрування за глюкометром. Вибір, хто тривожить. Тривоги «Може стати низьким» і «Довго високий», межі для ночі, наростання звуку, відповідь голосом. «Ніхто не відповів» і «Мені погано» для рідних. Запитання голосом. Графік звуком і під пальцем. Щоденник, нагадування, звіти. Великий текст, теми, пошук налаштувань.|Everything new is off until you turn it on. Calibration by a meter. A choice of who sounds the alarms. The alarms «May go low» and «High for long», night limits, rising sound, answering by voice. «Nobody answered» and «I feel unwell» for the family. Questions by voice. The graph as sound and under your finger. Diary, reminders, reports. Large text, themes, settings search.|Всё новое выключено, пока вы сами не включите. Калибровка по глюкометру. Выбор, кто тревожит. Тревоги «Может стать низким» и «Долго высокий», пределы для ночи, нарастание звука, ответ голосом. «Никто не ответил» и «Мне плохо» для родных. Вопросы голосом. График звуком и под пальцем. Дневник, напоминания, отчёты. Крупный текст, темы, поиск настроек.|Усё новае выключана, пакуль вы самі не ўключыце. Каліброўка паводле глюкометра. Выбар, хто трывожыць. Трывогі «Можа стаць нізкім» і «Доўга высокі», межы для ночы, нарастанне гуку, адказ голасам. «Ніхто не адказаў» і «Мне дрэнна» для родных. Пытанні голасам. Графік гукам і пад пальцам. Дзённік, напаміны, справаздачы. Вялікі тэкст, тэмы, пошук налад.|Wszystko nowe jest wyłączone, dopóki tego nie włączysz. Kalibracja według glukometru. Wybór, kto alarmuje. Alarmy «Może być niski» i «Długo wysoki», granice na noc, narastanie dźwięku, odpowiedź głosem. «Nikt nie odpowiedział» i «Źle się czuję» dla bliskich. Pytania głosem. Wykres dźwiękiem i pod palcem. Dziennik, przypomnienia, raporty. Duży tekst, motywy, wyszukiwanie ustawień.|Alles Neue ist aus, bis Sie es einschalten. Kalibrierung nach Messgerät. Auswahl, wer alarmiert. Die Alarme «Könnte niedrig werden» und «Lange hoch», Nachtgrenzen, ansteigender Ton, Antwort per Stimme. «Niemand hat reagiert» und «Mir geht es schlecht» für Angehörige. Fragen per Stimme. Verlauf als Ton und unter dem Finger. Tagebuch, Erinnerungen, Berichte. Großer Text, Designs, Einstellungssuche.
h_lic|Ліцензії|Licenses|Лицензии|Ліцэнзіі|Licencje|Lizenzen
h_lic_text|Ніка Глюкоза: ліцензія MIT. Значки: Google Material Symbols, ліцензія Apache 2.0.|Nika Glucose: MIT license. Icons: Google Material Symbols, Apache 2.0 license.|Ника Глюкоза: лицензия MIT. Значки: Google Material Symbols, лицензия Apache 2.0.|Ніка Глюкоза: ліцэнзія MIT. Значкі: Google Material Symbols, ліцэнзія Apache 2.0.|Nika Glukoza: licencja MIT. Ikony: Google Material Symbols, licencja Apache 2.0.|Nika Glukose: MIT-Lizenz. Symbole: Google Material Symbols, Apache-2.0-Lizenz.
""";

    static final String ALL = String.join("\n", BASE, MAIN, PAGES, SERVICE, V8A, V8B, V8C);
}
