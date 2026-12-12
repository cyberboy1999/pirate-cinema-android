import test from 'node:test';
import assert from 'node:assert/strict';
import {nativeRequired,settingText,trackLabel,hlsResponseUrl,hlsLoader,playbackError,playbackHealth} from '../app/mobile/artRuntime.mjs';
test('unsupported WebView containers retain native playback',()=>{
  for(const name of ['Movie.MKV','Episode.avi','stream.ts?token=1'])assert.equal(nativeRequired(name),true);
  for(const name of ['Movie.mp4','Sintel.webm','https://host/master.m3u8'])assert.equal(nativeRequired(name),false);
});
test('untrusted episode and track names cannot inject settings HTML',()=>{
  assert.equal(settingText('<img src=x onerror="x"> &\'test\''),'&lt;img src=x onerror=&quot;x&quot;&gt; &amp;&#39;test&#39;');
  assert.equal(trackLabel({lang:'ru'},0),'ru');assert.equal(trackLabel({},1),'Track 2');
});

test('Capacitor HLS proxy preserves upstream playlist base and redirects',()=>{
  const upstream='http://127.0.0.1:19090/path/master.m3u8?token=1';
  const proxy='https://localhost/_capacitor_http_interceptor_?u='+encodeURIComponent(upstream);
  assert.equal(hlsResponseUrl(proxy,upstream),upstream);
  assert.equal(new URL('low.m3u8',hlsResponseUrl(proxy,upstream)).href,'http://127.0.0.1:19090/path/low.m3u8');
  assert.equal(hlsResponseUrl('https://cdn.example/redirect/master.m3u8',upstream),'https://cdn.example/redirect/master.m3u8');
  assert.equal(hlsResponseUrl('',upstream),upstream);
  let captured;
  class Loader {load(context,config,callbacks){callbacks.onSuccess({url:proxy,data:'manifest'},{loaded:8},context,{status:200});}}
  const Wrapped=hlsLoader({DefaultConfig:{loader:Loader}});
  new Wrapped().load({url:upstream},{},{onSuccess:(...args)=>captured=args});
  assert.equal(captured[0].url,upstream);assert.equal(captured[0].data,'manifest');assert.equal(captured[3].status,200);
});

test('playback failures are actionable and localized without leaking native payloads',()=>{
  const secret='https://cdn.example/video?token=private';
  for(const reason of [new Error('Unable to resolve host '+secret),{message:'Connection timed out '+secret},'networkError']){
    assert.match(playbackError(reason),/Проверьте подключение/);
    assert.match(playbackError(reason,true),/Check your connection/);
    assert.ok(!playbackError(reason).includes(secret));
  }
  assert.match(playbackError('RuTube HTTP 403'),/авторизации/);
  assert.match(playbackError('RuTube HTTP 429'),/ограничил/);
  assert.match(playbackError('Playback preparation cancelled'),/отменена/);
  for(const reason of [null,undefined,{message:'unknown '+secret}]){
    assert.match(playbackError(reason),/Повторите попытку/);
    assert.ok(!playbackError(reason).includes(secret));
  }
});

test('playback watchdog detects persistent stalls but respects pause, visibility, seeking and looping',()=>{
  const playing={time:4,ready:true,paused:false,ended:false,hidden:false,rate:1};
  let state=playbackHealth(undefined,playing,0);
  for(let now=5000;now<=30000;now+=5000)state=playbackHealth(state,{...playing,time:4+now/5000*.1},now);
  assert.equal(state.stalled,true); // small recovery nudges must not hide a frozen stream
  state=playbackHealth(state,{...playing,time:10},35000);assert.equal(state.stalled,false);
  state=playbackHealth(state,{...playing,time:1},40000);assert.equal(state.waitingSince,null); // loop/back seek
  for(const inactive of [{paused:true},{hidden:true},{ended:true},{ready:false}]){
    const result=playbackHealth({position:4,waitingSince:0},{...playing,...inactive},60000);
    assert.equal(result.stalled,false);assert.equal(result.waitingSince,null);
  }
  state=playbackHealth({position:4,waitingSince:0},{...playing,time:600},60000);
  assert.equal(state.stalled,false); // an intentional forward seek restarts the observation window
  state=playbackHealth({position:4,waitingSince:0},{...playing,time:6.5,rate:.5},60000);
  assert.equal(state.stalled,false); // legitimate slow playback still progresses
});
