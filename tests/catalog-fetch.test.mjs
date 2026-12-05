import test from 'node:test';
import assert from 'node:assert/strict';
import {fetchCatalogJson} from '../app/mobile/catalogFetch.mjs';
test('catalog recovers a transient body failure with one bounded retry',async()=>{
  let calls=0;
  const result=await fetchCatalogJson('https://example.test',{delay:async()=>{},fetcher:async()=>({ok:true,json:async()=>{if(++calls===1)throw new TypeError('network read');return {metas:[]};}})});
  assert.deepEqual(result,{metas:[]});assert.equal(calls,2);
});
test('catalog does not retry bad JSON or client errors and caps server retries',async()=>{
  for(const kind of ['json','client','server']){let calls=0;await assert.rejects(fetchCatalogJson('https://example.test',{delay:async()=>{},fetcher:async()=>{calls++;return {ok:kind==='json',status:kind==='client'?403:503,json:async()=>{throw new SyntaxError('invalid JSON');}};}}));assert.equal(calls,kind==='server'?2:1);}
});

for(const phase of ['fetch','body'])test(`catalog deadline bounds an ignored signal during ${phase}`,async()=>{
  let calls=0;const signals=[];
  await assert.rejects(fetchCatalogJson('https://example.test',{timeoutMs:10,delay:async()=>{},fetcher:async(url,{signal})=>{
    calls++;signals.push(signal);if(phase==='fetch')return new Promise(()=>{});
    return {ok:true,json:()=>new Promise(()=>{})};
  }}),error=>error.name==='TimeoutError');
  assert.equal(calls,2);assert.ok(signals.every(signal=>signal.aborted));
});
test('caller cancellation aborts pending transport and never retries',async()=>{
  const controller=new AbortController();let calls=0,inner;
  const work=fetchCatalogJson('https://example.test',{signal:controller.signal,fetcher:async(url,{signal})=>{calls++;inner=signal;return new Promise(()=>{});}});
  controller.abort();await assert.rejects(work,error=>error.name==='AbortError');assert.equal(calls,1);assert.equal(inner.aborted,true);
});
test('pre-cancelled screen never fetches and cancellation during retry delay stops the retry',async()=>{
  const controller=new AbortController();controller.abort();let calls=0;
  await assert.rejects(fetchCatalogJson('https://example.test',{signal:controller.signal,fetcher:async()=>{calls++;}}),error=>error.name==='AbortError');assert.equal(calls,0);
  const active=new AbortController();
  await assert.rejects(fetchCatalogJson('https://example.test',{signal:active.signal,delay:async()=>active.abort(),fetcher:async()=>{calls++;throw new TypeError('network');}}),error=>error.name==='AbortError');assert.equal(calls,1);
});

test('deadline failure clears shared pending state so a later catalog load can succeed',async()=>{
  const {createCatalogClient}=await import('../app/mobile/catalog.mjs');let healthy=false,calls=0;
  const client=createCatalogClient({fetchJson:url=>fetchCatalogJson(url,{timeoutMs:5,delay:async()=>{},fetcher:async()=>{
    calls++;if(!healthy)return new Promise(()=>{});return {ok:true,json:async()=>({metas:[{id:'tt0133093',name:'The Matrix'}]})};
  }})});
  await assert.rejects(client.load(),error=>error.name==='TimeoutError');healthy=true;
  assert.equal((await client.load()).items[0].title,'The Matrix');assert.equal(calls,3);
});
