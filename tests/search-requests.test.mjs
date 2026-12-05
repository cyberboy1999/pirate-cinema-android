import test from 'node:test';
import assert from 'node:assert/strict';
import {createSearchRequests,normalizeSearchQuery} from '../app/mobile/searchRequests.mjs';
const deferred=()=>{let resolve,reject;const promise=new Promise((yes,no)=>{resolve=yes;reject=no;});return {promise,resolve,reject};};
test('search normalizes Unicode, mixed case and repeated whitespace without losing Cyrillic',()=>{
 assert.equal(normalizeSearchQuery('  МАТРИЦА\n  The Matrix 1999 '),'матрица the matrix 1999');
 assert.equal(normalizeSearchQuery('ＭＡＴＲＩＸ'),'matrix');
});
test('late success and late errors cannot overwrite a newer query',async()=>{
 const first=deferred(),second=deferred();const controller=createSearchRequests(key=>key==='first'?first.promise:second.promise);
 const old=controller.run('first'),latest=controller.run('second');second.resolve({results:[2]});
 assert.deepEqual(await latest,{current:true,data:{results:[2]}});first.resolve({results:[1]});assert.deepEqual(await old,{current:false});
 const staleError=deferred(),other=createSearchRequests(()=>staleError.promise);const request=other.run('query');other.cancel();staleError.reject(new Error('old network failure'));assert.deepEqual(await request,{current:false});
});
test('equivalent concurrent queries share work and cached results are reused',async()=>{
 const waiting=deferred();let calls=0;const controller=createSearchRequests(()=>{calls++;return waiting.promise;});
 const one=controller.run(' Матрица '),two=controller.run('МАТРИЦА');waiting.resolve({results:[1]});
 assert.deepEqual(await one,{current:false});assert.equal((await two).current,true);assert.equal(calls,1);
 assert.equal((await controller.run('матрица')).current,true);assert.equal(calls,1);
});
test('cache expires, is bounded and does not cache failed requests',async()=>{
 let clock=0,calls=0;const controller=createSearchRequests(async key=>{calls++;if(key==='fail')throw new Error('offline');return {results:[key]};},{now:()=>clock,ttlMs:100,maxEntries:2});
 await controller.run('one');await controller.run('two');await controller.run('three');await controller.run('one');assert.equal(calls,4);
 clock=101;await controller.run('one');assert.equal(calls,5);
 await assert.rejects(controller.run('fail'),/offline/);await assert.rejects(controller.run('fail'),/offline/);assert.equal(calls,7);
 await assert.rejects(controller.run(' '),/минимум/);
});
