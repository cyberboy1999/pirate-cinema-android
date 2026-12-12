param([string]$OutputDirectory=(Join-Path $PSScriptRoot '../release-local/generated-hls/hls-fixture'))
$ErrorActionPreference='Stop'
$fixturePath=[IO.Path]::GetFullPath($OutputDirectory)
if((Test-Path -LiteralPath $fixturePath) -and @(Get-ChildItem -LiteralPath $fixturePath -Force).Count){throw 'Use a new empty directory; existing fixture data will not be overwritten.'}
[IO.Directory]::CreateDirectory($fixturePath) | Out-Null
$ffmpegPath=(Get-Command ffmpeg -ErrorAction Stop).Source
foreach($rendition in @(@{Name='low';Size='426x240';Rate='400k'},@{Name='high';Size='854x480';Rate='1200k'})){
    & $ffmpegPath -hide_banner -loglevel error -n -f lavfi -i "testsrc2=size=$($rendition.Size):rate=24" -t 24 -an -c:v libx264 -preset veryfast -profile:v baseline -pix_fmt yuv420p -g 48 -keyint_min 48 -sc_threshold 0 -b:v $rendition.Rate -f hls -hls_time 2 -hls_list_size 0 -hls_segment_filename (Join-Path $fixturePath "$($rendition.Name)-%03d.ts") (Join-Path $fixturePath "$($rendition.Name).m3u8")
    if($LASTEXITCODE){throw 'Video fixture encoding failed'}
}
foreach($frequency in @(400,800)){
    & $ffmpegPath -hide_banner -loglevel error -n -f lavfi -i "sine=frequency=${frequency}:sample_rate=48000" -t 24 -vn -c:a aac -b:a 96k -f hls -hls_time 2 -hls_list_size 0 -hls_segment_filename (Join-Path $fixturePath "audio-$frequency-%03d.ts") (Join-Path $fixturePath "audio-$frequency.m3u8")
    if($LASTEXITCODE){throw 'Audio fixture encoding failed'}
}
$utf8=[Text.UTF8Encoding]::new($false)
$nl=[Environment]::NewLine
$master=@(
'#EXTM3U',
'#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="audio",NAME="English owned",LANGUAGE="en",DEFAULT=YES,AUTOSELECT=YES,URI="audio-400.m3u8"',
'#EXT-X-MEDIA:TYPE=AUDIO,GROUP-ID="audio",NAME="Russian owned",LANGUAGE="ru",DEFAULT=NO,AUTOSELECT=YES,URI="audio-800.m3u8"',
'#EXT-X-MEDIA:TYPE=SUBTITLES,GROUP-ID="subs",NAME="English captions",LANGUAGE="en",DEFAULT=NO,AUTOSELECT=YES,URI="subs.m3u8"',
'#EXT-X-STREAM-INF:BANDWIDTH=400000,RESOLUTION=426x240,AUDIO="audio",SUBTITLES="subs"','low.m3u8',
'#EXT-X-STREAM-INF:BANDWIDTH=1200000,RESOLUTION=854x480,AUDIO="audio",SUBTITLES="subs"','high.m3u8') -join $nl
[IO.File]::WriteAllText((Join-Path $fixturePath 'master.m3u8'),$master+$nl,$utf8)
[IO.File]::WriteAllText((Join-Path $fixturePath 'subs.m3u8'),(@('#EXTM3U','#EXT-X-VERSION:3','#EXT-X-TARGETDURATION:24','#EXT-X-MEDIA-SEQUENCE:0','#EXTINF:24,','captions.vtt','#EXT-X-ENDLIST','') -join $nl),$utf8)
[IO.File]::WriteAllText((Join-Path $fixturePath 'captions.vtt'),(@('WEBVTT','X-TIMESTAMP-MAP=LOCAL:00:00:00.000,MPEGTS:126000','','00:00:00.000 --> 00:00:24.000','Owned QA captions','') -join $nl),$utf8)
Write-Output "Owned synthetic HLS fixture: $fixturePath"
