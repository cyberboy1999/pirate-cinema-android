## Latest authorized work — 2026-12-05
- [x] Desktop ArtPlayer/hls.js assets and native fallback; actual torrent decode/seek/fullscreen regression.
- [x] Native audio/subtitle/episode/aspect gear; real MKV and recreation regression.
- [x] Cinemeta movies/series catalog replaces popular requests; TTL/LRU/offline cache, metadata consent.
- [x] Compact phone/TV settings, tab navigation, D-pad disclosures and storage-full history regression.
- [x] scrcpy sharp1280x720 via verified official3.3.4; one visible QA window.
- [x] Host browser-origin rejection regression (200 before fix,403 after); build Android libraries in progress.
- [ ] ArtPlayer20-minute final assertion (running until device13:27:54).
- [ ] Install latest origin/RU-label build and run physical regressions.
- [ ] Set HDMI2560x1440@60Hz authorized by user after soak, verify actual output/layout.
- [ ] Complete remaining network/large-payload/phone/low-space lifecycle scenarios; no public readiness claim.
- [ ] Signed local artifact and current report; no push/publication.

# Android — актуальные задачи

## Production readiness — active queue, 2026-12-04
| Priority | Task | Status | Components / verification |
| --- | --- | --- | --- |
| P0 | Baseline build/test | DONE | build-debug.ps1, 34 tests, all Android ABIs |
| P0 | Error dialog vs released player | DONE | Failing baseline reproduced; emulator regression + native playback/recreation 3/3 PASS |
| P0 | Cancel obsolete torrent preparation | IN_PROGRESS | ExternalPlayerPlugin/SystemPlayer; asynchronous cancellation tests |
| P0 | Search state/retry/index safety | TODO | page.tsx, TorrentSearchPlugin, Rust index; unit + integration |
| P0 | Range, LRU and JNI audit | TODO | android/rust, vendor engine; existing/new Rust tests |
| P1 | Native player parity | TODO | tracks/quality/aspect/episodes/title/gestures; emulator instrumentation |
| P1 | Navigation, history and cold restore | TODO | React/native bridge; browser + emulator |
| P1 | Library parity and metadata | TODO | favorites/watch-later/home/covers/backup; local tests |
| P1 | Phone/tablet/TV layout | TODO | tokens/insets/focus; actual screenshots |
| P1 | Security/dependencies/foreground lifecycle | TODO | manifests, WebView, plugins, lint/audit |
| P1 | Long playback/network/performance | TODO | emulator actual playback/metrics; no physical claims |
| P1 | Physical TV verification | TESTING | User authorized 2026-12-05; serial 192.168.3.142:5555, preserve original data |
| P1 | Final APK/report | TODO | signed local build if key available; no publishing/push |

The historical checks below describe the previous candidate only. Current evidence: ANDROID_QA.md; resume state: ANDROID_PROGRESS.md; parity: DESKTOP_PARITY.md.

## Выполнено и проверено на Tanix
- [x] Обновление WebView и устранение чёрного запуска.
- [x] D-pad, единый контур фокуса, ввод по OK, вставка Android Clipboard.
- [x] Native Media3: локальный MP4, пауза, seek, немедленное освобождение.
- [x] TextureView: реальное изображение и rendered frames.
- [x] Реальный медленный torrent -> HTTP Range -> Media3 до полной загрузки.
- [x] MKV с двумя AAC-дорожками: обнаружение и выбор второй дорожки.
- [x] Встроенные SRT в MKV: обнаружение, декодирование текста, включение и отключение (Tanix, 13.202 с).
- [x] Пересоздание Activity: позиция 15с, пауза и освобождение старой поверхности (Tanix, 4.973 с).
- [x] TypeScript и 34 Node tests; debug и instrumentation сборки.
- [x] Публичная раздача Sintel: видео, пауза, seek в обе стороны, release (12.108 с); main engine + debug player instrumentation.

## Реализовано; требуется сквозная проверка
- [x] Холодный импорт контролируемого native torrent checkpoint в UI-историю: Tanix, совместный прогон 4/4 (22.241с).
- [ ] Native checkpoint каждые 5с и импорт в историю: запись на диске после force-stop проверена; полный UI-импорт после process death ещё не проверен.
- [ ] Android Back, возврат к карточке, auto-next и сохранение истории.
- [ ] Debounce 400 мс, защита от устаревших ответов поиска.
- [ ] Foreground-service остановка при конфликте порта.
- [ ] Fullscreen и возврат ориентации.

## Осталось
- [ ] Внешние субтитры, качество, aspect ratio, touch-жесты, PiP и блокировка касаний.
- [ ] Durable progress и восстановление после process death.
- [ ] Сеть: потеря, восстановление, медленные источники, отмена подготовки.
- [ ] Повторные открытия, 20-minute soak, CPU/RAM и очистка ресурсов.
- [ ] Полный поиск -> карточка -> источник -> файл -> плеер -> возврат.
- [ ] Мобильные размеры, insets, увеличенный шрифт и клавиатура.
- [x] Лицензии Media3, актуализация README/архитектуры.
- [x] Подписанный кандидат 0.6.3-rc.1: lint, сертификат, ARM32/64, 16KiB; установлен на Tanix.
- [x] GitHub-публикация 0.6.3-rc.1 с RU/EN описанием, APK, SHA256SUMS и лицензиями; удалённый SHA256 APK совпал с локальным.

Подробные доказательства: ANDROID_AUDIT_2026-12-03.md.
