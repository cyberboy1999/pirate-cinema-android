import EngineStorage from "./EngineStorage";
import styles from "./settings.module.css";

type SettingsProps = {
  className?: string;
  language: "ru" | "en";
  tvMode: boolean;
  autoNext: boolean;
  metadataAllowed: boolean;
  busy: boolean;
  online: boolean;
  serverVersion: string;
  serverUrl: string;
  checks: { torrserver: boolean; mpv: boolean; network: boolean; cinemeta: boolean } | null;
  updateUrl: string;
  version: string;
  onLanguage: (language: "ru" | "en") => void;
  onTvMode: (enabled: boolean) => void;
  onAutoNext: (enabled: boolean) => void;
  onMetadataAllowed: (enabled: boolean) => void;
  onConnect: () => void;
  onSaveServer: () => void;
  onRestartEngine: () => void;
  onCheckSystem: () => void;
  onCheckUpdates: () => void;
  onDownloadUpdate: () => void;
  onExportBackup: () => void;
  onImportBackup: () => void;
  onUndoRestore: () => void;
  onClearHistory: () => void;
};

export default function SettingsPanel(props: SettingsProps) {
  const { language, tvMode, autoNext, metadataAllowed, busy } = props;
  const tr = (ru: string, en: string) => language === "en" ? en : ru;
  return <section className={`${props.className || ""} ${styles.panel} ${tvMode ? styles.tv : ""}`} aria-labelledby="settings-title">
    <h2 id="settings-title">{tr("Настройки", "Settings")}</h2>

    <section className={styles.group} aria-labelledby="settings-playback">
      <h3 id="settings-playback">{tr("Воспроизведение", "Playback")}</h3>
      <button className={styles.toggleRow} role="switch" aria-checked={autoNext} onClick={() => props.onAutoNext(!autoNext)}>
        <span><strong>{tr("Следующая серия", "Next episode")}</strong><small>{tr("Продолжать автоматически", "Continue automatically")}</small></span>
        <span className={styles.switch} aria-hidden="true"><i /></span>
      </button>
      <p className={styles.note}>{tr("Дорожки, субтитры и изображение — в настройках плеера.", "Tracks, subtitles and picture options are in the player settings.")}</p>
    </section>

    <section className={styles.group} aria-labelledby="settings-interface">
      <h3 id="settings-interface">{tr("Интерфейс", "Interface")}</h3>
      <div className={styles.row}><strong>{tr("Язык", "Language")}</strong><div className={styles.segment} role="group" aria-label={tr("Язык приложения", "App language")}>
        <button aria-pressed={language === "ru"} onClick={() => props.onLanguage("ru")}>Русский</button>
        <button aria-pressed={language === "en"} onClick={() => props.onLanguage("en")}>English</button>
      </div></div>
      <div className={styles.row}><strong>{tr("Управление", "Controls")}</strong><div className={styles.segment} role="group" aria-label={tr("Режим экрана", "Screen mode")}>
        <button aria-pressed={!tvMode} onClick={() => props.onTvMode(false)}>{tr("Телефон", "Phone")}</button>
        <button aria-pressed={tvMode} onClick={() => props.onTvMode(true)}>Android TV</button>
      </div></div>
    </section>

    <section className={styles.group} aria-labelledby="settings-metadata">
      <h3 id="settings-metadata">{tr("Каталог и описания", "Catalog and metadata")}</h3>
      <button className={styles.toggleRow} role="switch" aria-checked={metadataAllowed} onClick={() => props.onMetadataAllowed(!metadataAllowed)}>
        <span><strong>Cinemeta</strong><small>{tr("Постеры и описания", "Posters and descriptions")}</small></span>
        <span className={styles.switch} aria-hidden="true"><i /></span>
      </button>
      <p className={styles.note}>{tr("Для описаний отправляется название фильма. История остаётся на устройстве.", "Movie titles are sent for metadata. Viewing history stays on this device.")}</p>
    </section>

    <details className={styles.disclosure}>
      <summary tabIndex={0}>{tr("Хранилище и резервные копии", "Storage and backups")}</summary>
      <div className={styles.detailsBody}>
        <EngineStorage english={language === "en"} />
        <div className={styles.actions}>
          <button onClick={props.onExportBackup}>{tr("Создать копию", "Create backup")}</button>
          <button onClick={props.onImportBackup}>{tr("Восстановить из файла", "Restore from file")}</button>
          <button onClick={props.onUndoRestore}>{tr("Отменить последнее восстановление", "Undo last restore")}</button>
        </div>
        <p className={styles.note}>{tr("В копии: история, подборки, настройки, описания и RuTube.", "Backups contain history, collections, settings, metadata and RuTube.")}</p>
      </div>
    </details>

    <details className={styles.disclosure}>
      <summary tabIndex={0}>{tr("Движок и диагностика", "Engine and diagnostics")}<span className={props.online ? styles.ready : styles.unavailable}>{props.online ? tr("Готов", "Ready") : tr("Не подключён", "Offline")}</span></summary>
      <div className={styles.detailsBody}>
        <p className={styles.note}>librqbit {props.serverVersion}</p>
        <p className={styles.address}>{props.serverUrl}</p>
        <div className={styles.actions}>
          <button disabled={busy} onClick={props.onConnect}>{tr("Проверить подключение", "Check connection")}</button>
          <button disabled={busy} onClick={props.onSaveServer}>{tr("Восстановить локальный адрес", "Restore local address")}</button>
          <button disabled={busy} onClick={props.onRestartEngine}>{tr("Перезапустить движок", "Restart engine")}</button>
          <button disabled={busy} onClick={props.onCheckSystem}>{tr("Проверить систему", "Check system")}</button>
        </div>
        {props.checks && <ul className={styles.checks} aria-label={tr("Результаты диагностики", "Diagnostic results")}>
          {[["librqbit", props.checks.torrserver], [tr("Сеть", "Network"), props.checks.network], ["Cinemeta", props.checks.cinemeta]].map(([label, ok]) => <li key={String(label)}><span>{String(label)}</span><strong className={ok ? styles.ready : styles.unavailable}>{ok ? tr("Доступен", "Available") : tr("Недоступен", "Unavailable")}</strong></li>)}
          <li><span>mpv-android <small>{tr("необязательно", "optional")}</small></span><strong>{props.checks.mpv ? tr("Установлен", "Installed") : tr("Не установлен", "Not installed")}</strong></li>
        </ul>}
      </div>
    </details>

    <section className={styles.group} aria-labelledby="settings-about">
      <h3 id="settings-about">Pirate Cinema <span className={styles.version}>{props.version}</span></h3>
      <div className={styles.actions}><button disabled={busy} onClick={props.onCheckUpdates}>{tr("Проверить обновления", "Check for updates")}</button>{props.updateUrl && <button className={styles.download} onClick={props.onDownloadUpdate}>{tr("Скачать новый APK", "Download new APK")}</button>}</div>
    </section>

    <div className={styles.clear}><button onClick={props.onClearHistory}>{tr("Очистить историю и описания", "Clear history and metadata")}</button><p className={styles.note}>{tr("Сохранённые раздачи останутся в медиатеке.", "Saved torrents remain in the library.")}</p></div>
  </section>;
}
