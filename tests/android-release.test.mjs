import test from 'node:test';
import assert from 'node:assert/strict';
import {androidRelease} from '../app/mobile/torrserver.mjs';

test('standalone Android updates accept universal signed artifact names and reject foreign hosts',()=>{
  const release={tag_name:'v0.6.3',assets:[{name:'Pirate-Cinema-Android-0.6.3-arm32-arm64.apk',browser_download_url:'https://github.com/cyberboy1999/pirate-cinema-android/releases/download/v0.6.3/Pirate-Cinema-Android-0.6.3-arm32-arm64.apk'}]};
  assert.equal(androidRelease([release],'0.6.2')?.release.tag_name,'v0.6.3');
  assert.equal(androidRelease([release],'0.6.3'),null);
  assert.equal(androidRelease([{...release,assets:[{...release.assets[0],browser_download_url:'https://github.com.attacker.invalid/cyberboy1999/pirate-cinema-android/releases/download/fake.apk'}]}],'0.6.2'),null);
});
