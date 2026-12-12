# Physical phone validation — 2026-12-12 / Проверка реального телефона

## Русский
Устройство: Infinix X6853, Android16/API36. Чистая установка подписанного публичного rc.8, versionCode73: PASS. Прочитанный с устройства SHA256 совпадает с опубликованным APK: d436c183268cf4926dbeeccba8ba5770ead277a4231600802817ce68a6c71ff8. Первое открытие проверено через Computer Use/scrcpy на правом мониторе; русский язык выбран по умолчанию. Пользовательские библиотеки не переносились наружу.

- Финальный полный прогон подписанного APK:13/13 PASS206.542с.
- Отдельный предварительный прогон плеера:3/3 PASS125.002с — HLS10смен качества, выбор HLS-дорожки/субтитров, фон/возврат, сон/пробуждение экрана, landscape/portrait/Back, Retry/watchdog; реальный Sintel с паузой и перемотками; native decoder release/resume.
- Production Capacitor bridge после пересоздания native Activity вернул точный nextEpisodeId42: PASS5.993с. Общий финальный прогон дополнительно проверяет fallback с сохранением15000мс и completed=false.
- Отдельная повторная буферизация без сохранённого буфера:1/1 PASS6.207с; реальные HTTP503 при запросах фрагментов после очистки SourceBuffer, затем восстановление воспроизведения и продвижения шкалы времени. Это управляемый HTTP-сбой, а не физический Wi-Fi/mobile handoff.

Две прежние попытки полного прогона были остановлены: ActivityScenario.launchActivityForResult зависал в служебной EmptyActivity при ожидании результата. Это не засчитано как успешный полный прогон. Возврат серии и fallback теперь проверяются через настоящий Capacitor-мост приложения, а сохранение подгонки картинки после recreate проверяется отдельно. Утверждения о правильном ID, позиции и completed сохранены. Публичный APK/исходники runtime не изменены.

Сон/пробуждение проверяются только при незащищённом keyguard; пробуждение помещено в finally. PIN/пароли/защита экрана не менялись. Телефон подключён через беспроводной ADB; Wi-Fi на нём не отключался. Реальный Wi-Fi/mobile handoff требует независимого USB-соединения и остаётся непроверенным. Настоящий ENOSPC и голосовая команда не подтверждены.

## English
Clean install of the published signed rc.8 on Infinix X6853 Android16/API36 passed; device APK hash matches the release. Russian first-run UI was inspected through Computer Use/scrcpy on the right monitor. Runtime code/APK is unchanged: follow-up changes are instrumentation only.

Earlier full-run attempts were interrupted because ActivityScenario's result trampoline remained on EmptyActivity. Result assertions now exercise the production Capacitor bridge; aspect recreation is checked independently. The final counts and additional unbuffered HTTP503 probe are recorded above. Screen sleep/wake only dismisses a nonsecure keyguard and restores wake state in finally. Physical Wi-Fi/mobile handoff, actual disk-full and spoken voice are not certified.

Дополнительно: magnet Sintel разрешился в11файлов после удаления только принадлежащей QA записи; storage/no-peers/cache-cleanup/exit5/5 PASS4.957с; метаданные восстановились после нового запуска движка. Доступные новые crash/ANR-записи приложения не найдены; журналы ограничены размером. Временный instrumentation-пакет и два принадлежащих QA файла убраны после проверки.
