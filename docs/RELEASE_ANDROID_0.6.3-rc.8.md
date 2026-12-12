# Pirate Cinema Android 0.6.3-rc.8

## Русский
Предварительный выпуск: восстановление воспроизведения и закрытие клавиатуры.

- «Повторить» заново получает источник и подготавливает поток, сохраняет позицию, освобождает старые ArtPlayer/HLS. Сбой до метаданных не сбрасывает сохранённую позицию на ноль.
- Сетевые ошибки больше не называются неподдерживаемым форматом; сообщения на русском и английском не показывают сырые системные исключения.
- При длительном отсутствии продвижения появляется действие восстановления. Пауза, сворачивание, конец ролика и перемотка учитываются. Это контроль продвижения, не определение причины зависания.
- Качество HLS переключается на следующем фрагменте без сброса всего буфера. Обычные повторные запросы hls.js сохранены; отложенные перезапуски URL самим ArtPlayer отключены.
- Явная отправка поиска и форм RuTube закрывает IME через Android; автоматический поиск при наборе не вызывает этот метод.
- Синтетический HLS-образец генерируется scripts/new-hls-fixture.ps1 и включается только в instrumentation-APK, не в публичную сборку.

Проверки: TypeScript,61 Node-тест, release lint, постоянная подпись, ARM32/ARM64 и ZIP/ELF16КиБ. Финальный подписанный APK: приставка Tanix W2 — 12/12, 200.498 с (включая реальный торрент); телефонный эмулятор API35 на debug-сборке из тех же исходников — 9/9, 240.855 с. Повторный аудит npm: известных уязвимостей нет.

20-минутный прогон прошёл на предыдущей сборке этого кандидата cd8260a5…:12/12 тестов за1443.721с вместе с подготовкой. Затем добавлено нативное закрытие IME; этот длительный результат не является новым20-минутным прогоном финального APK.

Ограничения: причина двух ранних непостоянных остановок после смены качества не доказана. Новое восстановление проверяется управляемыми ошибками и остановленной шкалой времени; это не подтверждение Wi-Fi/мобильного handoff. Физический телефон, реальное заполнение диска и произнесённая голосовая команда не подтверждены. Предупреждение chrono и ранее воспроизведённый тайм-аут uTP при20% потерь остаются. Стабильная версия0.6.2 не меняется.

## English
Prerelease with playback recovery and native keyboard dismissal.

Retry refreshes source/preparation and retains position, including failure before metadata; old player/HLS instances are released. Network failures are no longer reported as unsupported codecs. Localized messages avoid raw native exception payloads. A monotonic progress watchdog offers recovery after persistent lack of progress while respecting pause/background/end/seek. HLS quality changes at the next fragment; hls.js retries remain enabled. Explicit Search/RuTube submit hides Android IME; debounce does not call dismissal.

Synthetic HLS media is reproducibly generated and packaged only in instrumentation APK assets. TypeScript,61 Node tests, release lint, signing and ARM/16KiB checks passed. Final signed APK on Tanix W2: 12/12 tests, 200.498 s, including actual torrent playback. API35 phone emulator with debug build from the same source: 9/9, 240.855 s. Fresh npm audit: no known vulnerabilities. A20-minute run passed on earlier candidate cd8260a5… (12/12,1443.721s including setup); the final APK adds native IME dismissal, so that is not a repeated20-minute test of the final binary.

Limitations: earlier intermittent quality-switch stall cause remains unproven. Controlled fault/stall injection does not establish real Wi-Fi/mobile handoff. Physical phone, actual disk-full and spoken voice are unverified. Chrono maintenance warning and upstream20-percent-loss uTP timeout remain. Stable0.6.2 is unchanged.

## APK
VersionCode73, ARMv7+ARM64 (also includes x86_64). SHA256: d436c183268cf4926dbeeccba8ba5770ead277a4231600802817ce68a6c71ff8.

## Дополнительная проверка / Follow-up validation — 2026-12-12
Тот же опубликованный APK прошёл новый20-минутный прогон реального торрента на Tanix: PASS1219.049с вместе с подготовкой,40отсчётов,1171.958с продвижения,1цикл,0плохих отсчётов. На API35 дополнительно проверены10смен качества, фон/возврат, landscape/portrait/Back, реальный обрыв обоих сетевых каналов и восстановление, отсутствие пиров, очистка и выход. Подробный отчёт и ограничения: [проверки стабильности](https://github.com/cyberboy1999/pirate-cinema-android/blob/codex/android-production-readiness/docs/ANDROID_STABLE_GATE_2026-12-12.md).

The exact published APK now also passed a fresh20-minute real-torrent run on Tanix (1219.049s including setup;40samples,1171.958s timeline progress,one wrap,no bad samples). Added emulator checks cover quality cycling, lifecycle/orientation, real loss/recovery of both network channels, no peers and cleanup. Physical-phone and uncached network rebuffering remain unverified; this remains a prerelease. See the linked gate report.

## Реальный телефон / Physical phone — 2026-12-12
Infinix X6853 Android16: чистая установка того же APK;13/13 PASS206.542с, включая экранную клавиатуру, native/HLS,10смен качества, сон/пробуждение и поворот; повторная буферизация HTTP503 без буфера1/1 PASS6.207с; хранение/выход5/5 PASS4.957с; magnet и восстановление метаданных. [Отчёт / Report](https://github.com/cyberboy1999/pirate-cinema-android/blob/codex/android-production-readiness/docs/ANDROID_PHYSICAL_PHONE_QA_2026-12-12.md).

Exact published signed APK passed13/13 on physical Infinix Android16, plus unbuffered HLS HTTP503 recovery and storage/exit checks. Physical Wi-Fi/mobile handoff, actual disk-full and spoken voice remain unverified. Runtime APK unchanged; prerelease retained.
