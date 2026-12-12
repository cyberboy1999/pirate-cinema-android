# Android 0.6.3

## Русский

Обновление для телефонов и Android TV. Сохранены встроенный librqbit, локальная история, Cinemeta/RuTube, дисковый sparse-LRU 384 МиБ и выбор ArtPlayer/hls.js, Media3 или внешнего плеера.

Исправлены полноэкранные кнопки, выходившие за видимую область Android. Плеер учитывает фактические системные отступы; стили, фокус и D-pad продолжают работать при переносе ArtPlayer в body. Проверяются настоящее касание/нажатие выхода, восстановление ориентации и размеров обычного окна.

Ручная смена качества пересоздаёт HLS/video и восстанавливает позицию, паузу, дорожки, субтитры, скорость, подгонку картинки и громкость. Старые экземпляры освобождаются. Сетевые ошибки локализованы, действие «Повторить» обновляет источник, контроль остановившегося воспроизведения предлагает восстановление. Отправка поиска закрывает Android-клавиатуру. Устранены известные RustSec-уязвимости без подавления предупреждений.

### Проверки подписанного APK versionCode 82

- Infinix X6853, Android 16/API 36: **14/14 PASS, 258,730 с**. Полноэкранные границы/D-pad, вкладки/IME, импорт .torrent, нативный плеер, восстановление Activity, HLS с 10 сменами качества и сохранением дорожек, сон/пробуждение, поворот, реальная раздача, USB-проверка Wi-Fi/LTE/полного обрыва/восстановления.
- Отдельное полноэкранное воспроизведение на телефоне: **5 минут, 1/1 PASS, 334,009 с** с подготовкой и перемотками. 10 выборок, 270,506 с продвижения между первой и последней, 6497 декодированных кадров, ошибочных выборок 0.
- Остановка, очистка кеша, отсутствие пиров и доступ к медиа на телефоне: **5/5 PASS, 4,930 с**.
- Tanix W2, Android 11/API 30, ARMv7, русский интерфейс: **15/15 PASS, 1382,824 с**, включая **20 минут полноэкранного воспроизведения реальной раздачи**. 40 выборок, 1171,836 с продвижения между первой и последней, один повтор ролика, ошибочных выборок 0. PSS основного процесса: 230183–240541 КиБ в host-замерах, максимум проверки 277676 КиБ; максимальный кеш 129335296 байт. В live CPU-замере общая загрузка четырёхъядерного устройства около 52%. В текущем прогоне не обнаружены FATAL/ANR/WebView crash..
- TypeScript, **61/61 JS-тест**, release lint, постоянная RSA-4096 подпись, ZIP/ELF 16 КиБ, Rust fmt и **3/3 Rust-теста**: PASS. Повторные Rust/npm-аудиты: известных уязвимостей **0**; остаётся upstream-предупреждение о сопровождении chrono.
- SHA-256 APK, извлечённого с телефона и приставки, совпадает с опубликованным артефактом. В APK нет тестовых роликов, instrumentation assets и ключей подписи.

### Дополнительные проверки и границы результата

Чистая установка подписанного rc.8 и русский первый запуск ранее проверены на настоящем телефоне; кандидат 82 проверен как обновление. Физическая смена сети требует реального активного CELLULAR, системного VALIDATED и HTTPS 200 с привязкой к сотовой сети. Часть видео могла оставаться в буфере: это не доказывает перенос BitTorrent-байтов через любого оператора. Отдельно проверено восстановление HLS после реальных HTTP 503 с принудительно пустым SourceBuffer.

Реальная нехватка свободного места, автоматическая пауза ниже 128 МиБ, kernel ENOSPC и восстановление проверены в изолированном debug QA-эмуляторе: **1/1 PASS, 13,057 с**. Физический телефон не заполнялся. Нативные Rust-библиотеки кандидата побайтово совпадают с проверенным rc.8.

Ранние неудачные попытки не засчитаны как PASS: кандидат 79 зависал при смене качества на TV; первые прогоны 82 выявили отсутствующие тестовые файлы и гонки теста со старым HLS/неготовым меню. Файлы восстановлены, тест теперь ждёт новый экземпляр, видимый пункт, продвижение и сохранение дорожек. Полный повтор выполнен после исправлений. AndroidX result trampoline заменён проверкой настоящего Capacitor-моста. После системного VALIDATED повторяются только временные UnknownHostException, с ограничением числа попыток; ошибки HTTP/TLS не скрываются.

Ограничения: скорость и доступность зависят от пиров/оператора. Произнесённая голосовая команда, физическое заполнение телефона и все комбинации устройств/кодеков не проверены. Известен upstream uTP-тайм-аут при 20% потерь. DRM не поддерживается. Один длительный прогон не доказывает отсутствие всех утечек/ANR на всех устройствах. На приставке отдельно установлен пользовательский TorrServer; APK его не содержит, текущий поток обслуживается встроенным librqbit (3030), в замере соединений приложения обращений к локальному 8090 нет.

## English

Phone and Android TV update retaining embedded librqbit, local history, Cinemeta/RuTube, the bounded 384 MiB disk sparse-LRU, ArtPlayer/hls.js, native Media3 and external-player selection.

Fullscreen controls respect measured Android visible-window insets. Styling, accessibility and D-pad focus follow the ArtPlayer root when it moves into body. Regression checks use actual exit input and verify restored orientation and normal player dimensions. Manual quality changes recreate HLS/video while preserving position, paused state, tracks, captions and playback preferences. Old instances are released. Localized errors, source-refresh retry, stalled-playback detection and Android IME dismissal are included.

The final signed versionCode 82 passed the physical-phone **14/14** suite, a separate **5-minute fullscreen** real-torrent run and **5/5** storage/cleanup/no-peer checks. The Tanix W2 ARMv7 **15/15** suite passed in **1382.824 s**, including **20 minutes of fullscreen real-torrent playback**: 40 samples, 1171.836 seconds of timeline progression, one loop and zero bad samples. Main-process test peak PSS was 277676 KiB; payload cache peaked at 129335296 bytes.. TypeScript, **61/61 JS tests**, release lint, permanent RSA-4096 signing, 16 KiB alignment and **3/3 Rust tests** passed. Rust/npm audits found **0 known vulnerabilities**; chrono maintenance warning remains.

Clean installation was verified on the signed rc.8 predecessor; candidate 82 was tested as an update. Physical Wi-Fi/LTE/outage recovery requires actual cellular connectivity and bound HTTPS 200, but media may be buffered. Unbuffered HTTP 503 HLS recovery was tested separately. Actual low-space pause/kernel ENOSPC/recovery passed on an isolated debug emulator; the physical phone was not filled. Earlier failures and harness corrections are retained above. Spoken voice, all codecs/devices and physical-phone disk exhaustion remain unverified. Severe-loss upstream uTP timeout remains. No DRM playback; soak results are not a guarantee of leak-free operation everywhere. A separate user-installed TorrServer exists on the TV box; it is not packaged with this app.

## APK

Android 7.0+ (minSdk 24), version **0.6.3**, versionCode **82**. Includes **ARMv7, ARM64 and x86_64** despite the historical arm32-arm64 filename.

SHA-256:
`09f0575657a312b99a67867223d42d481da92b007f41acf68fbb7d2e34af4eb1`
