# Pirate Cinema Android 0.6.3-rc.4

## Русский
Предварительный выпуск. Стабильная версия 0.6.2 остаётся без изменений.

### Исправления
- Импорт magnet и .torrent теперь начинается на паузе: загрузка данных выбранного файла запускается при воспроизведении, а не для всей коллекции при добавлении.
- Исправлена передача бинарного .torrent через Capacitor: раньше импорт мог возвращать HTTP 400.
- Исправлена гонка кнопки Back: первый Back выходит из fullscreen, следующий возвращает к выбору серии. Событие проходит capture-фазу обработчика плеера до обработчика страницы.
- Выход кнопкой Back с главной завершает сервис, останавливает движок и очищает кеш потока. Сворачивание через HOME не считается выходом. После принудительной остановки кеш очищается при следующем запуске. Метаданные и история сохраняются.
- Добавлены проверки реального UI-импорта, выхода/очистки, восстановления сохранённой раздачи и устойчивого возврата из fullscreen. Длительный тест сохраняет ограниченные диагностические записи.

### Подтверждённые проверки
- Финальный подписанный rc.4 на Tanix W2, Android 11 ARMv7: 3/3 теста, 39.588 с — UI-импорт .torrent на паузе, остановка/очистка при выходе, реальный Sintel со встроенным ArtPlayer и проверкой двух последовательных Back.
- На подписанном rc.3, до этих исправлений: непрерывный 20-минутный ArtPlayer-прогон завершился успешно (1227.348 с вместе с подготовкой, 40 диагностических отсчётов). Отдельно проверен повтор у конца ролика (34.047 с). Это не новый 20-минутный прогон финального rc.4.
- На текущей серии сборок rc.4: Wi-Fi отключён примерно на 11 секунд и восстановлен; PID приложения не изменился, затем подтверждены новые данные от пиров и перемотка. Это один короткий обрыв, не проверка смены Wi-Fi/мобильной сети.
- TypeScript, 53 Node-теста, 3 Rust locked/offline теста, сборка трёх native ABI, release lint, подпись, ARMv7+ARM64 и выравнивание ZIP/ELF 16 КиБ. Rust-тест дополнительно проверяет восстановление определения раздачи после очистки кеша.
- Визуальная проверка через scrcpy: главная и поиск отображаются, переход работает; D-pad переводит фокус в поле без самопроизвольного открытия клавиатуры.
- На приставке оставлен только com.piratecinema.app; временный пакет тестов удалён.

### Ограничения
Ранее длительные прогоны завершались паузой на 893.89 с и null JS-сэмплом на 470.214 с; в новом успешном прогоне они не повторились, исходная причина не доказана. Гонка Back отдельно воспроизведена трассировкой и исправлена. Физический телефон, реальное заполнение диска, смена Wi-Fi/мобильной сети и распознавание произнесённой фразы не подтверждены. Поэтому выпуск остаётся prerelease. Пользовательские большие раздачи с малым количеством пиров могут буферизоваться; доступность пиров не гарантируется. Предыдущий собственный 533 МиБ торрент и LRU около 384 МиБ проверены в rc.3, повтор такого объёма на финальном rc.4 не выполнялся.

## English
Testing prerelease; stable 0.6.2 remains unchanged.

### Fixes
- Import magnets and torrent files paused; start the selected payload when playback is requested instead of downloading an entire collection during import.
- Send torrent files as binary Files through Capacitor, fixing HTTP 400 import failures.
- Fix Back event ordering: leave fullscreen first, then return to episode selection. Player capture handlers run before the page bubble handler.
- Root Back finishes the activity and stops the torrent service/engine, clearing stream payload cache. HOME preserves background operation; force-stop cleanup occurs on next launch. Metadata and history remain local.
- Add actual UI upload, exit/cache, saved-torrent restoration and durable fullscreen Back regressions, with bounded persistent soak diagnostics.

### Verified
- Final signed rc.4 on Tanix W2 Android 11 ARMv7: 3/3 tests in 39.588 s — paused binary UI import, exit cleanup, public Sintel ArtPlayer playback and two successive Back actions.
- Signed rc.3 completed a continuous 20-minute ArtPlayer soak (1227.348 s including setup, 40 samples); separate end-wrap probe passed in 34.047 s. This is not a repeated 20-minute test of the final rc.4 binary.
- An rc.4 build survived one approximately 11-second Wi-Fi outage without a process restart; subsequent peer data and seeking were observed. This does not cover Wi-Fi/mobile handoff.
- TypeScript, 53 Node tests, 3 locked/offline Rust tests, three native ABI builds, release lint, signing, ARMv7+ARM64 and 16 KiB ZIP/ELF checks. Rust restoration regression preserves the saved torrent after payload cleanup.
- scrcpy visual smoke: Home/Search navigation, visible D-pad input focus without automatic keyboard activation. Only the main app remains installed; temporary instrumentation removed.

### Limitations
Earlier long runs paused at 893.89 s or returned a null JS sample at 470.214 s. Neither recurred in the new successful soak; their original cause is unproven. The separate Back race was traced and fixed. Physical phone, actual disk-full, Wi-Fi/mobile handoff and spoken-phrase recognition remain unverified. Sparse peers may cause buffering. The previous owned 533 MiB/LRU recovery check belongs to rc.3 and was not repeated at that size on final rc.4. This release is not a stable certification.

## Artifact / APK
VersionCode 69. Same permanent signing identity.
SHA-256: `6015263fb2d517bfcc9762ccf73f8940f77b25b066bd25fc2872046556f44400`.
