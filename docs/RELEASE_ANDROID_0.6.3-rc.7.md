# Pirate Cinema Android 0.6.3-rc.7

## Русский
Предварительный выпуск. Стабильная версия остаётся 0.6.2.

### Изменения
- Исправлены семь RustSec уязвимостей в ringbuf, TLS-сертификатах, serde_json и URL. Обновлены rustix и отозванные версии serde/pin-project-lite. Аудит приложения: 0 известных уязвимостей; исключения не добавлялись.
- uTP 0.7 использует исправленный ringbuf 0.5.3. Сохранены исходники, лицензия и происхождение изменений; удалён неиспользуемый устаревший lock-файл библиотеки. Приложение сохраняет единственный действующий Cargo.lock.
- Независимые поиск и фильтр медиатеки; результаты сохраняются при переходах по вкладкам. Явная отправка поиска закрывает клавиатуру.
- Тёмные системные поля Android 15, корректное сообщение об отсутствии более нового APK, русские ошибки RuTube и компактные действия на его странице.
- Локальные «Избранное» и «Смотреть позже», резервная копия схемы 3 с поддержкой старых схем и отменой удаления.

### Проверено на текущем APK
- Tanix W2, Android 11 ARMv7, русский интерфейс: **11/11 тестов**, 167.288 с. Реальный Sintel: декодирование, пауза, перемотка в обе стороны, настройки и fullscreen/Back; также бинарный .torrent, коллекции, остановка/очистка, нативные дорожки/субтитры и lifecycle.
- Отдельный **20-минутный ArtPlayer-прогон успешно завершён** на том же APK: 40 отсчётов, 1172.068 с наблюдаемого продвижения, один повтор, 28275 декодированных кадров в последнем отсчёте, 0 ошибочных/остановленных/скрытых отсчётов. Видео было без звука и с повтором; это не 20 минут непрерывного скачивания от пиров.
- В доступных буферах нет соответствующих аварий/ANR приложения. Выборочные замеры PSS основного процесса около 224–233 МиБ в поздней части прогона; одна Activity и один WebView. Это не сумма памяти всех кодеков/renderer и не доказательство отсутствия любых утечек.
- API 35 x86_64, телефонный эмулятор: **8/8 тестов**, 187.703 с. Живой RuTube Sintel: поиск, нормальное изображение, горизонтальный fullscreen, возврат в portrait и сохранение после перезапуска проверены через scrcpy/ADB. Проверялся debug APK с теми же исходниками, а не ARM release APK.
- TypeScript, 59 Node-тестов, 3 Rust locked/offline теста, 76 стандартных uTP-тестов, сборка трёх native ABI, release lint, постоянная подпись и ZIP/ELF 16 КиБ. Свежие Rust/npm аудиты: 0 известных уязвимостей.
- Первоначальный общий прогон дал 10/11: тест RuTube ошибочно считал запрос подготовки плеера запросом поиска. Причина подтверждена адресами запросов; исправлен только выбор запроса в тесте. Повтор всего набора дал 11/11 без изменения APK. Ранее прерванные прогоны не засчитаны успешными.

### Ограничения
Осталось предупреждение о неподдерживаемом chrono в librqbit-dht. Отдельно включённый uTP-тест при 5% потерь проходит, при 20% завершается тайм-аутом как на исходной, так и на исправленной версии. Физический телефон, Wi-Fi/мобильный handoff, реальное заполнение диска и распознавание произнесённой фразы не подтверждены. API 37 эмулятор показывал цветовые полосы на RuTube; причина не доказана. Скорость больших раздач зависит от сети и пиров. Кеш — дисковый sparse LRU 384 МиБ, не хранение всего торрента в RAM. Выпуск остаётся prerelease.

## English
Security and navigation prerelease; stable remains 0.6.2.

### Changes
Fix seven RustSec vulnerabilities across ringbuf, TLS certificates, serde_json and URL; update rustix and yanked serde/pin-project-lite releases. Application Rust/npm audits report zero known vulnerabilities with no advisory suppression. Vendored uTP 0.7 uses ringbuf 0.5.3 with license/provenance retained. Removed an unused stale library lockfile; the application lockfile remains authoritative.

Independent Search/Library filters preserve results across tabs. Explicit submit dismisses IME. Fix dark Android 15 insets, update messages and localized RuTube errors; simplify irrelevant actions. Includes local Favorites/Watch later, schema 3 backup with older-schema support and undo.

### Verified
- Final signed APK, Tanix W2 Android 11 ARMv7, Russian UI: **11/11 tests in 167.288 s**, covering actual Sintel playback, pause/seeking/settings/fullscreen Back, binary torrent import, collections, exit cleanup and native tracks/subtitles/lifecycle.
- Same APK completed a **20-minute ArtPlayer soak**: 40 samples, 1172.068 s observed timeline progress, one wrap, 28275 last decoded frames, no paused/error/hidden samples. Muted loop playback; not 20 minutes of continuous peer downloading.
- No matching app crash/ANR in available buffers. Late main-process PSS samples approximately 224–233 MiB, one Activity/WebView; not aggregate codec/renderer memory or proof of zero leaks.
- API 35 x86_64 phone emulator: **8/8 tests in 187.703 s** on debug APK built from the same source. Live RuTube search, clean picture, landscape fullscreen, portrait restoration and saved state after restart verified through scrcpy/ADB.
- TypeScript, 59 Node tests, 3 locked/offline Rust tests, 76 standard uTP tests, three native ABI builds, release lint, permanent signing identity and 16 KiB ZIP/ELF checks.
- Initial combined run was 10/11 because the RuTube test counted a player-options request as a search. URL diagnostics confirmed the cause; only test request selection changed. Whole-suite rerun passed 11/11 without changing the app APK. Interrupted runs are not counted as passes.

### Limitations
Chrono maintenance warning remains. Explicit uTP loss simulation passes at 5%, times out at 20% in both original and patched versions. Physical phone, Wi-Fi/mobile handoff, actual disk-full and spoken-phrase recognition are unverified. API 37 emulator RuTube stripes remain unexplained. Sparse peers/slow connections can buffer. Payload cache is a disk-backed 384 MiB sparse LRU, not a RAM-only torrent store. This is not a stable certification.

## APK
VersionCode: 72. ARMv7 + ARM64.

SHA-256: `ae009829c4e7a37ac5f1c1c7a03cb67afd1fefe63c0d3dc07d5cd98a615e57d3`

Signing certificate SHA-256: `32016ceab8dc23c62cd7736d09834fe8ce8c8ff2e1ff0ea7365ec8b1f782fc76`
