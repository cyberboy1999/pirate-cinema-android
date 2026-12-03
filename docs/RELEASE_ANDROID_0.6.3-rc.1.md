# Pirate Cinema Android 0.6.3-rc.1

## Русский

Предварительная версия для тестирования нового встроенного Android-плеера Media3.
Системный выбор внешнего плеера сохранён.

- Прямое воспроизведение и HLS, пауза, перемотка ±10 секунд, выбор аудиодорожек и встроенных субтитров.
- TextureView устраняет чёрное изображение захвата на проверенном Tanix W2.
- Исправлены TV-фокус, вставка Android Clipboard, наложения и возврат назад.
- Добавлены checkpoint просмотра и импорт позиции при запуске.
- Очистка истории удаляет native checkpoint и блокирует восстановление старых записей.
- Исправлен источник обновлений, добавлены debounce и защита поиска от устаревших ответов.

Проверено на Tanix W2 / Android 11: собственный торрент до полной загрузки,
MP4, MKV с двумя AAC-дорожками и SRT, пауза, перемотка, пересоздание экрана,
освобождение плеера, вставка и холодный импорт позиции. Node: 34 теста.
Публичная раздача Sintel: отрисовка видео, пауза, перемотка в обе стороны и освобождение плеера прошли за 12,1 секунды. Проверка использовала движок основного приложения и тестовый плеер отдельной debug-сборки; это не полный UI-прогон подписанного APK.
Подробности: [отчёт аудита](https://github.com/cyberboy1999/pirate-cinema-android/blob/v0.6.3-rc.1/docs/ANDROID_AUDIT_2026-12-03.md).

Ограничения: полный мобильный QA, сетевое восстановление, длительный soak,
PiP, touch-жесты и внешние субтитры не завершены. Это не стабильный релиз.
Поддержка кодеков зависит от аппаратных декодеров устройства.

## English

Prerelease for testing the new built-in Android Media3 player.
The external system-player chooser remains available.

- Direct playback and HLS, pause, 10-second seeking, audio tracks and embedded subtitles.
- TextureView resolves black video capture on the tested Tanix W2.
- Fixed TV focus, Android clipboard paste, overlapping controls and Back navigation.
- Added playback checkpoints and startup progress recovery.
- Clearing history removes the native checkpoint and prevents old entries from being recovered.
- Fixed update repository; added search debounce and stale-response protection.

Tested on Tanix W2 / Android 11: owned torrent playback before full download,
MP4, MKV with two AAC tracks and SRT, pause, seeking, Activity recreation,
player release, clipboard paste and cold checkpoint import. Node: 34 tests.
Public Sintel swarm: rendered video, pause, seeking in both directions and player release passed in 12.1 seconds. This used the main application's engine and a separate debug player test, rather than a full signed-APK UI acceptance run.
See the [audit report](https://github.com/cyberboy1999/pirate-cinema-android/blob/v0.6.3-rc.1/docs/ANDROID_AUDIT_2026-12-03.md) for detailed evidence.

Limitations: full mobile QA, network recovery, long soak, PiP, touch gestures
and external subtitles are incomplete. This is not a stable release.
Codec support depends on the device's hardware decoders.
