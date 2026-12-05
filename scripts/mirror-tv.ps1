param(
    [string]$Serial='192.168.3.142:5555',
    [string]$ScrcpyDirectory=(Join-Path $PSScriptRoot '../local-builds/scrcpy-amlogic/scrcpy-win64-v3.3.4')
)
$ErrorActionPreference='Stop'
$scrcpyExe=Join-Path $ScrcpyDirectory 'scrcpy.exe'
if(!(Test-Path -LiteralPath $scrcpyExe)){throw 'Install the official portable scrcpy 3.3.4 into local-builds/scrcpy-amlogic first (see docs/ANDROID_PLAYER_CATALOG_QA_2026-12-05.md).'}
$owned=@(Get-CimInstance Win32_Process -Filter "name='scrcpy.exe'" | Where-Object {$_.CommandLine -like '*--window-title=Pirate-Cinema-QA*'})
if($owned.Count -gt 1){throw 'Multiple QA mirrors found; refusing to start another.'}
if($owned.Count -eq 1){Write-Output 'QA mirror is already running.';return}
$env:ADB='C:\adb_run\scrcpy\adb.exe'
# Interactive SDL window, with no extra console and no automatic clipboard transfer.
Start-Process -FilePath $scrcpyExe -ArgumentList @('-s',$Serial,'--no-audio','--video-codec=h264','--video-encoder=c2.android.avc.encoder','--video-bit-rate=8M','--max-size=1280','--max-fps=10','--no-downsize-on-error','--no-clipboard-autosync','--window-title=Pirate-Cinema-QA','--window-width=1600','--window-height=900') -NoNewWindow
