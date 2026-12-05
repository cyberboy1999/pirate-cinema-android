import test from "node:test";
import assert from "node:assert/strict";
import {CATALOG_CACHE,CATALOG_TTL,catalogUrl,catalogSearchQuery,createCatalogClient} from "../app/mobile/catalog.mjs";
const movie={id:"tt0133093",name:"The Matrix",releaseInfo:"1999",poster:"https://images.metahub.space/poster/small/tt0133093/img",imdbRating:"8.7",genres:["Action","Sci-Fi"]};
function memory(){const values=new Map();return {getItem:key=>values.get(key)??null,setItem:(key,value)=>values.set(key,value),values};}
test("catalog uses one official provider and validates filters before any request",()=>{
  assert.equal(catalogUrl({type:"series",order:"imdbRating",genre:"Sci-Fi"}),"https://v3-cinemeta.strem.io/catalog/series/imdbRating/genre=Sci-Fi.json");
  assert.throws(()=>catalogUrl({type:"../../secrets"}));assert.throws(()=>catalogUrl({genre:"private library name"}));assert.throws(()=>catalogUrl({order:"search"}));
  assert.equal(catalogSearchQuery({title:"The Matrix",year:1999}),"The Matrix 1999");
});
test("catalog coalesces requests, normalizes public metadata and persists ratings",async()=>{
  let requests=0,resolve;const storage=memory(),client=createCatalogClient({storage,fetchJson:()=>{requests++;return new Promise(done=>{resolve=done;});}});
  const first=client.load(),second=client.load();await Promise.resolve();assert.equal(requests,1);
  resolve({metas:[movie,movie,{id:"invalid",name:"Bad"}]});
  const result=await first;assert.deepEqual(await second,result);assert.equal(result.items.length,1);assert.equal(result.items[0].rating,8.7);assert.equal(result.items[0].year,1999);
  const restored=createCatalogClient({storage,fetchJson:()=>{throw new Error("must not fetch");}});
  assert.equal((await restored.load()).items[0].rating,8.7);assert.equal(requests,1);
});
test("catalog TTL, bounded cache, offline fallback and full storage preserve usability",async()=>{
  const storage=memory();let time=1000000,requests=0,fail=false;
  const client=createCatalogClient({storage,now:()=>time,fetchJson:async()=>{requests++;if(fail)throw new Error("offline");return {metas:[movie]};}});
  await client.load();time+=CATALOG_TTL-1;await client.load();assert.equal(requests,1);
  time+=2;fail=true;const offline=await client.load();assert.equal(offline.offline,true);assert.equal(offline.items[0].title,"The Matrix");
  fail=false;for(const genre of ["Action","Comedy","Drama","Family","Fantasy","Horror","Sci-Fi"])await client.load({genre});
  assert.equal(JSON.parse(storage.values.get(CATALOG_CACHE)).entries.length,6);
  const full=createCatalogClient({storage:{getItem:()=>null,setItem(){throw new Error("QuotaExceeded");}},fetchJson:async()=>({metas:[movie]})});
  assert.equal((await full.load()).items.length,1);assert.equal((await full.load()).items.length,1);
});
test("catalog rejects malformed responses and a failed request can be retried",async()=>{
  let attempts=0;const client=createCatalogClient({fetchJson:()=>{attempts++;if(attempts===1)throw new Error("temporary");if(attempts===2)return {};return {metas:[{...movie,poster:"javascript:bad"}]};}});
  await assert.rejects(client.load(),/temporary/);await assert.rejects(client.load(),/Invalid catalog/);
  assert.equal((await client.load()).items[0].poster,"");assert.equal(attempts,3);
});

test("corrupt cache cannot break catalog and private library keys are never read",async()=>{
  const reads=[],writes=[];const client=createCatalogClient({storage:{getItem:key=>{reads.push(key);return "{broken";},setItem:(key,value)=>writes.push(key)},fetchJson:async url=>{assert.equal(url,"https://v3-cinemeta.strem.io/catalog/movie/top.json");return {metas:[movie]};}});
  assert.equal((await client.load()).items.length,1);assert.deepEqual(reads,[CATALOG_CACHE]);assert.deepEqual(writes,[CATALOG_CACHE]);
});
