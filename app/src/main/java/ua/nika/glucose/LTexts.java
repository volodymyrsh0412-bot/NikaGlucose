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
graph_title|Графік за 3 години|Graph of the last 3 hours|График за 3 часа|Графік за 3 гадзіны|Wykres z 3 godzin|Verlauf der letzten 3 Stunden
graph_empty|За 3 години ще немає даних|No data in the last 3 hours|За 3 часа ещё нет данных|За 3 гадзіны яшчэ няма даных|Brak danych z ostatnich 3 godzin|Keine Daten in den letzten 3 Stunden
graph_desc|найнижче {0}, найвище {1}|lowest {0}, highest {1}|минимум {0}, максимум {1}|найніжэй {0}, найвышэй {1}|najniżej {0}, najwyżej {1}|niedrigster Wert {0}, höchster {1}
no_data_yet|Даних ще немає|No data yet|Данных ещё нет|Даных яшчэ няма|Brak danych|Noch keine Daten
see_help|Як підключити Juggluco — у розділі «Сервіс», пункт «Довідка».|How to connect Juggluco: see Service, Help.|Как подключить Juggluco — в разделе «Сервис», пункт «Справка».|Як падключыць Juggluco — у раздзеле «Сэрвіс», пункт «Даведка».|Jak podłączyć Juggluco: Serwis, Pomoc.|Juggluco verbinden: siehe Service, Hilfe.
waiting|Чекаю на дані від Juggluco|Waiting for data from Juggluco|Жду данные от Juggluco|Чакаю даныя ад Juggluco|Czekam na dane z Juggluco|Warte auf Daten von Juggluco
test|Перевірка|Test|Проверка|Праверка|Test|Test
test_silent|За вашими налаштуваннями зараз я б промовчала|With your settings I would stay silent now|По вашим настройкам сейчас я бы промолчала|Па вашых наладах зараз я б прамаўчала|Przy twoich ustawieniach teraz bym milczała|Mit Ihren Einstellungen würde ich jetzt schweigen
nodata_speech|Немає даних уже {0}|No data for {0}|Нет данных уже {0}|Няма даных ужо {0}|Brak danych od {0}|Seit {0} keine Daten
per5|{0} за 5 хв|{0} per 5 min|{0} за 5 мин|{0} за 5 хв|{0} na 5 min|{0} pro 5 Min.
speak|Сказати цукор|Say glucose|Сказать сахар|Сказаць цукар|Powiedz cukier|Zucker ansagen
speak_short|Сказати|Say|Сказать|Сказаць|Powiedz|Ansagen
card_hint|Двічі торкніться, щоб почути|Double tap to hear it|Дважды коснитесь, чтобы услышать|Двойчы дакраніцеся, каб пачуць|Dotknij dwukrotnie, aby usłyszeć|Doppeltippen zum Anhören
ch_value|Значення цукру|Glucose value|Значение сахара|Значэнне цукру|Wartość cukru|Zuckerwert
ch_upd|Оновлення|Updates|Обновления|Абнаўленні|Aktualizacje|Updates
ch_alarm|Тривоги|Alarms|Тревоги|Трывогі|Alarmy|Alarme
upd_title|Є нова версія Ніки Глюкози|New version of Nika Glucose|Есть новая версия Ники Глюкозы|Ёсць новая версія Нікі Глюкозы|Nowa wersja Nika Glukoza|Neue Version von Nika Glukose
upd_text|Версія {0}. Торкніться, щоб оновити|Version {0}. Tap to update|Версия {0}. Коснитесь, чтобы обновить|Версія {0}. Дакраніцеся, каб абнавіць|Wersja {0}. Dotknij, aby zaktualizować|Version {0}. Zum Aktualisieren tippen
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
ov_wait|Коли мелодія замовкла, вікно тривоги лишається, поки не натиснете кнопку|When the melody stops, the alarm window stays until you press a button|Когда мелодия замолчала, окно тревоги остаётся, пока не нажмёте кнопку|Калі мелодыя змоўкла, акно трывогі застаецца, пакуль не націснеце кнопку|Gdy melodia ucichnie, okno alarmu zostaje, aż naciśniesz przycisk|Wenn die Melodie verstummt, bleibt das Alarmfenster, bis Sie eine Taste tippen
ov_type|Показувати на весь екран поверх усіх додатків|Show full screen over all apps|Показывать на весь экран поверх всех приложений|Паказваць на ўвесь экран паверх усіх праграм|Pokazuj na cały ekran nad wszystkimi aplikacjami|Vollbild über allen Apps zeigen
al_stop|Зупинити|Stop|Остановить|Спыніць|Zatrzymaj|Stopp
al_snooze|Відкласти на {0}|Snooze for {0}|Отложить на {0}|Адкласці на {0}|Odłóż na {0}|Für {0} pausieren
""";

    private static final String MAIN = """
sec_settings|Налаштування|Settings|Настройки|Налады|Ustawienia|Einstellungen
sec_journal|Останні значення|Recent values|Последние значения|Апошнія значэнні|Ostatnie wartości|Letzte Werte
sec_service|Сервіс|Service|Сервис|Сэрвіс|Serwis|Service
p_alarms|Тривоги|Alarms|Тревоги|Трывогі|Alarmy|Alarme
p_speech|Озвучення|Speech|Озвучивание|Агучванне|Mowa|Sprachausgabe
p_quiet|Тихі години|Quiet hours|Тихие часы|Ціхія гадзіны|Godziny ciszy|Ruhezeiten
p_notif|Сповіщення і екран блокування|Notification and lock screen|Уведомление и экран блокировки|Апавяшчэнне і экран блакіроўкі|Powiadomienie i ekran blokady|Benachrichtigung und Sperrbildschirm
p_forward|Пересилання рідним|Forwarding to family|Пересылка родным|Перасылка родным|Przesyłanie bliskim|Weiterleitung an Angehörige
p_widgets|Віджети|Widgets|Виджеты|Віджэты|Widżety|Widgets
p_lang|Мова|Language|Язык|Мова|Język|Sprache
p_update|Оновлення|Updates|Обновления|Абнаўленні|Aktualizacje|Updates
p_diag|Діагностика|Diagnostics|Диагностика|Дыягностыка|Diagnostyka|Diagnose
p_help|Довідка|Help|Справка|Даведка|Pomoc|Hilfe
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
al_maxring|Скільки звучить тривога, якщо її не зупинили|How long the alarm sounds if not stopped|Сколько звучит тревога, если её не остановили|Колькі гучыць трывога, калі яе не спынілі|Jak długo dzwoni alarm, jeśli go nie zatrzymano|Wie lange der Alarm ertönt, wenn er nicht gestoppt wird
al_snooze_def|Кнопка «Відкласти» у сповіщенні відкладає на|The «Snooze» button in the notification snoozes for|Кнопка «Отложить» в уведомлении откладывает на|Кнопка «Адкласці» ў апавяшчэнні адкладае на|Przycisk «Odłóż» w powiadomieniu odkłada na|Die Taste «Pausieren» in der Benachrichtigung pausiert für
al_maxvol|Під час тривоги ставити гучність будильника на максимум|Set the alarm volume to maximum during an alarm|Во время тревоги ставить громкость будильника на максимум|Падчас трывогі ставіць гучнасць будзільніка на максімум|Podczas alarmu ustaw głośność budzika na maksimum|Während eines Alarms Weckerlautstärke auf Maximum
al_allow_lock|Дозволити показ тривоги на заблокованому екрані|Allow the alarm on the lock screen|Разрешить показ тревоги на заблокированном экране|Дазволіць паказ трывогі на заблакаваным экране|Zezwól na alarm na ekranie blokady|Alarm auf dem Sperrbildschirm erlauben
al_enable|Увімкнути цю тривогу|Turn on this alarm|Включить эту тревогу|Уключыць гэту трывогу|Włącz ten alarm|Diesen Alarm einschalten
al_below|Нижче ніж (ммоль/л)|Below (mmol/L)|Ниже чем (ммоль/л)|Ніжэй за (ммоль/л)|Poniżej (mmol/l)|Unter (mmol/l)
al_above|Вище ніж (ммоль/л)|Above (mmol/L)|Выше чем (ммоль/л)|Вышэй за (ммоль/л)|Powyżej (mmol/l)|Über (mmol/l)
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
f_limits_intro|Межі в ммоль/л. Нижче чи вище за них рідним іде попередження. Ці ж межі фарбують картку, графік і віджети.|Limits in mmol/L. Below or above them, family gets a warning. They also color the card, graph and widgets.|Границы в ммоль/л. Ниже или выше них родным идёт предупреждение. Эти же границы окрашивают карточку, график и виджеты.|Межы ў ммоль/л. Ніжэй ці вышэй за іх родным ідзе папярэджанне. Гэтыя ж межы фарбуюць картку, графік і віджэты.|Granice w mmol/l. Poniżej lub powyżej nich bliscy dostają ostrzeżenie. Te granice kolorują też kartę, wykres i widżety.|Grenzen in mmol/l. Darunter oder darüber erhalten Angehörige eine Warnung. Sie färben auch Karte, Verlauf und Widgets.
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
h_jug_text|У Juggluco відкрийте меню, «Налаштування», «Трансляція» (Broadcast). Увімкніть «xDrip broadcast» або «Glucodata broadcast» і виберіть у списку «Ніка Глюкоза». Після наступного значення (до 5 хвилин) воно з'явиться тут.|In Juggluco open the menu, Settings, Broadcast. Turn on «xDrip broadcast» or «Glucodata broadcast» and choose «Nika Glucose» in the list. After the next value (up to 5 minutes) it will appear here.|В Juggluco откройте меню, «Настройки», «Трансляция» (Broadcast). Включите «xDrip broadcast» или «Glucodata broadcast» и выберите в списке «Ника Глюкоза». После следующего значения (до 5 минут) оно появится здесь.|У Juggluco адкрыйце меню, «Налады», «Трансляцыя» (Broadcast). Уключыце «xDrip broadcast» або «Glucodata broadcast» і выберыце ў спісе «Ніка Глюкоза». Пасля наступнага значэння (да 5 хвілін) яно з'явіцца тут.|W Juggluco otwórz menu, Ustawienia, Broadcast. Włącz «xDrip broadcast» lub «Glucodata broadcast» i wybierz z listy «Nika Glukoza». Po następnej wartości (do 5 minut) pojawi się tutaj.|In Juggluco Menü, Einstellungen, Broadcast öffnen. «xDrip broadcast» oder «Glucodata broadcast» einschalten und in der Liste «Nika Glukose» wählen. Nach dem nächsten Wert (bis 5 Minuten) erscheint er hier.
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
w_tap|Подвійне торкання віджета|Double tap on the widget|Двойное касание виджета|Падвойны дотык віджэта|Dwukrotne dotknięcie widżetu|Doppeltippen auf das Widget
w_tap_speak|Сказати цукор|Say glucose|Сказать сахар|Сказаць цукар|Powiedz cukier|Zucker ansagen
w_tap_open|Відкрити додаток|Open the app|Открыть приложение|Адкрыць праграму|Otwórz aplikację|App öffnen
w_tap_speak_hint|Двічі торкніться, щоб почути|Double tap to hear it|Дважды коснитесь, чтобы услышать|Двойчы дакраніцеся, каб пачуць|Dotknij dwukrotnie, aby usłyszeć|Doppeltippen zum Anhören
w_tap_open_hint|Двічі торкніться, щоб відкрити|Double tap to open|Дважды коснитесь, чтобы открыть|Двойчы дакраніцеся, каб адкрыць|Dotknij dwukrotnie, aby otworzyć|Doppeltippen zum Öffnen
w_help|Змінити ці налаштування можна пізніше: утримуйте віджет і виберіть «Налаштування віджета» (Android 12 і новіші).|You can change these later: hold the widget and choose widget settings (Android 12 and newer).|Изменить эти настройки можно позже: удерживайте виджет и выберите «Настройки виджета» (Android 12 и новее).|Змяніць гэтыя налады можна пазней: утрымлівайце віджэт і выберыце «Налады віджэта» (Android 12 і навейшыя).|Możesz to zmienić później: przytrzymaj widżet i wybierz ustawienia widżetu (Android 12 i nowsze).|Später änderbar: Widget gedrückt halten und Widget-Einstellungen wählen (ab Android 12).
""";

    static final String ALL = String.join("\n", BASE, MAIN, PAGES, SERVICE);
}
