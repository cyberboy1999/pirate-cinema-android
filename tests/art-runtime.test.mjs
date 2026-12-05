import test from 'node:test';
import assert from 'node:assert/strict';
import {nativeRequired,settingText,trackLabel} from '../app/mobile/artRuntime.mjs';
test('unsupported WebView containers retain native playback',()=>{
  for(const name of ['Movie.MKV','Episode.avi','stream.ts?token=1'])assert.equal(nativeRequired(name),true);
  for(const name of ['Movie.mp4','Sintel.webm','https://host/master.m3u8'])assert.equal(nativeRequired(name),false);
});
test('untrusted episode and track names cannot inject settings HTML',()=>{
  assert.equal(settingText('<img src=x onerror="x"> &\'test\''),'&lt;img src=x onerror=&quot;x&quot;&gt; &amp;&#39;test&#39;');
  assert.equal(trackLabel({lang:'ru'},0),'ru');assert.equal(trackLabel({},1),'Track 2');
});
