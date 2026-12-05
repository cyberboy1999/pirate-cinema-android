# Pirate Cinema Android 0.6.3-rc.3

## Русский
Предварительный выпуск для Android и Android TV. Стабильная версия0.6.2 остаётся без замены.

### Изменения
- Исправлены ссылки на вложенные HLS-плейлисты за HTTP-прокси Capacitor: качество, аудиодорожки и субтитры загружаются с адреса потока.
- Каталог: ограниченное ожидание, один повтор временного сбоя, отмена при уходе с экрана.
- Известные отключённые пиры повторно подключаются по запросу потока; устаревшие таймеры не перезаписывают новые попытки.
- Голосовой ввод встроен через Android SpeechRecognizer без окна выбора приложения. Разрешение микрофона запрашивается при использовании; служба распознавания определяется системой и может работать через интернет. Есть отмена и тайм-аут.
- Пульт остаётся в окне выбора серии. Android TV получает список с галочкой выбранного файла и контрастной подсветкой фокуса; телефон сохраняет системный список.
- Кэш торрент-данных очищается после остановки движка и перед новым запуском после аварийного завершения. Медиатека, история и метаданные сохраняются.
- Системные значки остаются светлыми на тёмном фоне при светлой теме Android.

### Проверки
TypeScript,53 Node tests,3 Rust locked/offline tests, debug/release lint и сборка; существующий сертификат подписи, ARMv7+ARM64 и16KiB ZIP/ELF alignment.
На Tanix W2 Android11 ARMv7 ранее прошли: реальный Sintel/перемотка/fullscreen; собственный HLS с двумя качествами, двумя аудиодорожками и субтитрами; реальные карточки каталога; голосовой старт/отмена; выбор файла пультом и подсветка. На собственном торренте533МиБ прочитано450МиБ, вытеснённый фрагмент после отключения/возврата сида совпал с исходником (16.66с всего, кэш около384МиБ). Это локальный тест потери пира, не смены сети.
Эмулятор Android Studio API37/16KiB: нативный плеер6/6 и исправленная навигация/контраст1/1.

### Известные ограничения
Длительные ArtPlayer-прогоны НЕ прошли: один завершился Unexpected pause через893.89с, другой — null вместо JS-сэмпла через470.214с. Причина не установлена. Короткий тест повторного воспроизведения у конца ролика прошёл и не объясняет длительный сбой. Поэтому выпуск не помечен stable.
Физический телефон, Wi-Fi/mobile handoff, реальное заполнение диска и распознавание произнесённой фразы ещё не подтверждены на текущем кандидате. Доступны Media3 и внешний плеер. Root не требуется; HDMI/scrcpy-настройки тестового устройства в APK не входят.

## English
Testing prerelease for Android and Android TV. Stable0.6.2 remains unchanged.

### Changes
- Correct upstream base URLs for nested HLS playlists behind Capacitor's HTTP proxy; quality, audio and subtitle requests resolve against the stream host.
- Bounded catalog deadlines, one transient retry and screen cancellation.
- Demand-driven retries of dead known peers with stale reconnect timer protection.
- In-app Android SpeechRecognizer input with runtime microphone permission, cancel and timeout. Uses the system-configured service, which may process speech online.
- Episode modal traps D-pad focus. TV listbox shows a selected checkmark and contrasting focused row; phones keep native selection.
- Stream payload cache is cleared after engine shutdown and before a new engine session following abrupt termination. Library, history and metadata are retained.
- Readable system-bar icons when Android uses a light theme.

### Verification
TypeScript,53 Node tests,3 locked/offline Rust tests, builds/lint, existing signing identity, ARMv7+ARM64 and16KiB ZIP/ELF checks.
Physical Tanix W2 Android11 ARMv7 checks across runs: public Sintel decode/seek/fullscreen; owned multi-quality/audio/subtitle HLS; actual catalog cards; in-app voice start/cancel; episode selection/focus. An owned533MiB torrent streamed450MiB; an uncached range resumed with exact original bytes after seed restoration (16.66s total, approximately384MiB cache). This does not prove network handoff.
Android Studio API37/16KiB emulator: native player6/6 and corrected navigation/system-icon contrast1/1.

### Known limitations
Long ArtPlayer runs FAILED: Unexpected pause at893.89s, and null instead of a JavaScript sample at470.214s. Root cause remains unresolved. A short end-of-media loop test passed but does not explain the long-run failure. This is not a stable certification.
Physical-phone, Wi-Fi/mobile handoff, real disk-full and actual spoken-phrase recognition remain unverified on this candidate. Native Media3 and external-player fallback remain available. No root required. Test-device HDMI/scrcpy changes are not part of the APK.

## Final candidate checks / Итоговая проверка кандидата
- Tanix W2:14/14 PASS in136.63s — navigation/history quota/episode highlight, direct voice start/cancel, cache confinement, native playback/tracks/subtitles/lifecycle/fallback, stale preparation cancellation and search-index safety. This batch does not include a successful20-minute ArtPlayer soak.
- Tanix W2:14/14 пройдены за136.63с. Успешный20-минутный ArtPlayer-прогон в эту проверку не входит.
- APK SHA-256: `780e3e7a68e03d68d0a88d4074c732ae68478d349f5a36a00d77bfb916b3ad7c`.
