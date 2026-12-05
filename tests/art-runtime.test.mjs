import test from 'node:test';
import assert from 'node:assert/strict';
import {nativeRequired,settingText,trackLabel,hlsResponseUrl,hlsLoader} from '../app/mobile/artRuntime.mjs';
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
