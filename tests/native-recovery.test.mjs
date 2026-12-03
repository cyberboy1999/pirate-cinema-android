import test from 'node:test';
import assert from 'node:assert/strict';
import {recoveredHistory} from '../app/mobile/recovery.mjs';
const hash='a'.repeat(40),key=`${hash}:0`;
const entry={url:`http://127.0.0.1:3030/torrents/${hash}/stream/0/episode.mkv`,positionMs:15000,durationMs:60000,updatedAt:1700000000000};
test('native recovery restores progress and preserves newer history',()=>{
 const cleared={};assert.equal(recoveredHistory(cleared,entry,entry.updatedAt),cleared);
 assert.equal(recoveredHistory(cleared,entry,entry.updatedAt+1),cleared);
 assert.equal(recoveredHistory(cleared,entry,entry.updatedAt-1)[key].positionMs,15000);
 const next=recoveredHistory({},entry);assert.equal(next[key].positionMs,15000);
 assert.equal(recoveredHistory(next,{...entry,positionMs:1000}),next);
 assert.equal(recoveredHistory(next,{...entry,updatedAt:entry.updatedAt+1,completed:true})[key].positionMs,0);
});
test('native recovery rejects untrusted or corrupt checkpoints',()=>{
 const history={};for(const changes of [{url:'https://example.com'},{positionMs:NaN},{positionMs:-1},{durationMs:0},{updatedAt:1e30},{url:entry.url.replace('/0/','/0evil/')}])assert.equal(recoveredHistory(history,{...entry,...changes}),history);
});
