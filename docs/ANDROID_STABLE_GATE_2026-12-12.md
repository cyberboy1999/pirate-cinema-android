# Stable release gate — 2026-12-12 / Проверки перед стабильным выпуском

## Русский
Проверяется опубликованный APK 0.6.3-rc.8, versionCode 73, SHA256 d436c183268cf4926dbeeccba8ba5770ead277a4231600802817ce68a6c71ff8. Изменения этого цикла затрагивают только instrumentation-тесты и документацию, не публичный APK.

| Проверка | Результат |
|---|---|
| Подписанный APK, Tanix W2, полный короткий прогон | 12/12, 200.498 с (предыдущий финальный прогон) |
| Финальный APK: 20 минут реального Sintel, перемотка в обе стороны, выход из fullscreen | PASS, 1219.049 с с подготовкой; 40 отсчётов, 1171.958 с продвижения, 1 цикл, 0 плохих отсчётов |
| Телефонный эмулятор API35, исходный полный прогон | 9/9, 240.855 с |
| Декодер освобождается в фоне; пауза и позиция сохраняются | PASS; отдельный тест плюс HLS lifecycle |
| 10 смен качества, HLS-дорожки/субтитры, Retry/watchdog | 2/2, 104.685 с вместе с native background |
| Повтор 10 смен качества + фон/возврат + landscape/portrait/Back + Retry/watchdog | 1/1, 94.636 с |
| Реальный торрент на эмуляторе, отключение Wi-Fi и data, возврат сети и продвижение видео | 1/1, 60.624 с |
| Нет пиров, sparse-кэш/резерв, очистка с защитой от symlink, выход/остановка движка | 5/5, 6.787 с |
| cargo fmt + cargo test --locked --offline | PASS, 3/3 |
| RustSec аудит актуального lock | 0 уязвимостей, chrono unmaintained остаётся |
| Node / TypeScript / npm audit | 61/61, PASS / 0 известных уязвимостей |

Неудачные попытки сохранены: ошибка кодировки при редактировании теста (исправлен только тест); startActivitySync при возврате существующей Activity ожидал новый запуск (заменён на startActivity с проверкой реальной видимости); отключение только Wi-Fi не разорвало сеть из-за виртуальной мобильной сети (теперь отключаются оба канала, исходное состояние data восстанавливается). Продуктовые проверки не ослаблялись.

Ограничения: эмулятор не заменяет физический телефон. Кэш мог скрыть повторную буферизацию при потере сети. Проверка storage guard не является реальным заполнением диска до ENOSPC. Не подтверждены реальный Wi-Fi/mobile handoff, блокировка физического телефона и произнесённая голосовая команда. Ранее известный uTP timeout при 20% потерь остаётся. Нельзя считать отсутствие утечек доказанным только одним 20-минутным прогоном.

## English
Published rc.8 APK is unchanged; this follow-up adds instrumentation and documentation only. The table above identifies exact test counts and timings. Phone coverage uses API35 emulator debug builds from the same runtime source, not a physical phone. Network loss/recovery actually disables both emulator channels and checks loss of the default network, but cached media can mask rebuffering. Physical phone/lock/mobile handoff, real disk-full and spoken voice are not certified. Chrono maintenance warning and severe-loss uTP limitation remain.

Final decision: retain prerelease until physical-phone lifecycle/lock/network checks are available. Stable 0.6.2 remains available; rc.8 is a prerelease.

Resource observations: 14 samples of main-process PSS, 215272–220933 KiB (about 210–216 MiB); first220933, last215872 KiB. No monotonic growth in these samples. WebView renderer is separate: this range is not total device/player memory. CPU snapshots were roughly77–97% of one core for the main process plus47–54% for WebView. No new entries in the available crash buffer or matching ANR events during this interval; bounded log buffers do not prove all-time absence of crashes/leaks.

TV quality-cycle repeat: PASS2/2,93.054с: 10смен качества через меню с продолжающимся видео, Retry/watchdog и native background/release.

## Physical-phone follow-up (supersedes physical/lifecycle and unbuffered HTTP limitations above)
Infinix X6853 Android16/API36, exact published signed APK: clean install +13/13 PASS206.542s; actual sleep/wake, native/HLS lifecycle, rotation,10quality switches, production Capacitor results after recreation and real torrent. Unbuffered HLS HTTP503/recovery1/1 PASS6.207s; storage/nopeer/cleanup/exit5/5 PASS4.957s. Magnet metadata11files; restoration after engine restart verified. Details: ANDROID_PHYSICAL_PHONE_QA_2026-12-12.md. Physical Wi-Fi/mobile handoff remains unverified because ADB uses Wi-Fi; actual disk-full and spoken voice remain unverified. Runtime APK unchanged; prerelease retained.
