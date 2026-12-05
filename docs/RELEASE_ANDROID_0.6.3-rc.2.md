# Pirate Cinema Android 0.6.3-rc.2 — prerelease / предварительный выпуск

## Русский
Это кандидат для тестирования, не подтверждённый стабильный выпуск для всех устройств. Стабильная0.6.2 остаётся без замены.

- Встроенный ArtPlayer/hls.js перенесён из десктопа для совместимых потоков. Media3 и внешний плеер сохранены для остальных контейнеров/кодеков.
- В меню плеера: серия/файл, доступные дорожки/субтитры, качество HLS и подгонка картинки. Media3 сохраняет выбор при пересоздании экрана.
- Каталог Cinemeta: фильмы/сериалы, жанры, рейтинг, ограниченный кеш24часа и оффлайн-подборки. Отключение Cinemeta учитывается с первого рендера.
- Компактные настройки для телефона/TV, десктопная палитра, D-pad и защита истории при заполненном хранилище.
- Исправлены отмена подготовки потока, сохранение рабочего поискового индекса, lifecycle диалогов и проверка Origin локального API. Удалён неиспользуемый несовместимый ARMv7 FFmpeg-мост.

Проверки: TypeScript,45 Node tests,3 Rust offline tests, debug/release lint и сборка; реальная Tanix W2 Android11 ARMv7. Нативное видео выдержало20минут. ArtPlayer выдержал20минут воспроизведения, но прежний общий сценарий завершился ошибкой возврата из fullscreen; исправление отдельно проверяется коротким сценарием. Это не полный успешный20-минутный прогон нового кандидата.

Ограничения перед stable: восстановление сети и Wi-Fi/mobile handoff, большой payload с вытеснением384МиБLRU, реальная нехватка диска, HLS multi-variant/track switching и физический телефон ещё не полностью проверены на текущем кандидате. Возможности декодирования зависят от WebView/прошивки; используйте Media3/внешний плеер при несовместимости. APK ARMv7+ARM64, постоянная подпись сохранена. Root не требуется. Изменения HDMI/scrcpy тестовой приставки в APK не входят.

## English
This is a testing prerelease, not a fully certified stable release for every device. Stable0.6.2 remains unchanged.

Desktop ArtPlayer/hls.js returns for browser-compatible streams, with native Media3 and the system chooser retained for other containers/codecs. Playback settings expose episode/file selection, supported audio/subtitles, HLS quality and picture options. The update adds a bounded cached Cinemeta movie/series catalog, compact phone/TV settings, desktop colors, D-pad improvements, quota-safe history, cancellation and lifecycle fixes, last-good search-index protection and local-API Origin rejection. An unused ARMv7-incompatible FFmpeg bridge was removed.

Validated: TypeScript,45 Node tests,3 locked/offline Rust tests, builds/lint and physical Tanix W2 Android11 ARMv7 checks. Native playback passed20minutes. ArtPlayer playback itself lasted20minutes, but the earlier combined scenario failed its final fullscreen Back assertion; the subsequent fix is checked separately. Do not interpret that as a fully passed20-minute run of this candidate.

Still pending before stable: complete network recovery/handoff, payloads exceeding the384MiB LRU, real disk exhaustion, multi-variant HLS/track switching and physical-phone coverage. Codec support depends on firmware/WebView; native/external fallback remains available. ARMv7+ARM64 APK, existing signing identity. No root required. Test-device HDMI/scrcpy configuration is not part of the application.

## Final release gate / Итог
- Physical batch13/14 initially; the only failure was the cancellation fixture binding an occupied3030 port. After fixture isolation, final rc.2 ArtPlayer and cancellation run passed2/2 (35.182s). The earlier13 checks cover native video/lifecycle/audio/subtitles/episode/aspect, settings/history quota, D-pad/cold recovery and search-index safety. This is coverage across runs, not a single14/14 result.
- Physical local API: https://localhost200, foreignOrigin403. Production pnpm audit:0reported advisories.
- Signed APK must match the existing release certificate and pass16KiB ZIP/ELF alignment checks. Remaining stable blockers above remain open; this release is explicitly prerelease.

## Signed APK smoke check / Проверка подписанного APK
Installed with existing signature and existing data, versionCode67/versionName0.6.3-rc.2. Main UI renders and embedded engine returns200. On this TV the Cinemeta catalog showed an unavailable state while the host endpoint returned200; the device-specific cause is unresolved. Каталог на этой приставке пока показывает ошибку; это дополнительный незакрытый фактор перед stable. No claim that catalog network access passed on this device.

## Additional confirmed test finding / Дополнительная проверка
On the controlled533MiB test torrent, reading450MiB and immediately restoring the firstRange passed with cache bounded near384MiB. A later backwardRange after idle timed out with the seed peer disconnected. Stream recovery is under investigation; the in-progress retry fix is NOT included in rc.2. На большом тестовом файле воспроизведён таймаут возврата к вытеснённому участку после простоя/отключения пира. Это подтверждённый блокер перед stable, а не только непроверенный сценарий.
