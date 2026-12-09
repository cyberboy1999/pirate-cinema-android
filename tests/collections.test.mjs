import test from 'node:test';
import assert from 'node:assert/strict';
import {safeMobileCollections,toggleCollection,createMobileBackup,parseMobileBackup,writeStorageTransaction,COLLECTIONS_STORAGE} from '../app/mobile/torrserver.mjs';
const hash='a'.repeat(40),other='b'.repeat(40);
test('collections toggle independently and survive serialization without duplicate hashes',()=>{
 let state=toggleCollection({},'favorites',hash.toUpperCase());state=toggleCollection(state,'watchLater',hash);
 assert.deepEqual(safeMobileCollections(JSON.parse(JSON.stringify(state))),{favorites:[hash],watchLater:[hash]});
 state=toggleCollection(state,'favorites',hash);assert.deepEqual(state,{favorites:[],watchLater:[hash]});
 assert.throws(()=>toggleCollection(state,'__proto__',hash));assert.throws(()=>toggleCollection(state,'favorites','invalid'));
 assert.deepEqual(safeMobileCollections({favorites:[hash,hash.toUpperCase(),null,'bad'],watchLater:'bad'}),{favorites:[hash],watchLater:[]});
});
test('schema3 backup carries both lists and rejects corrupt collection data',()=>{
 const content=createMobileBackup({serverUrl:'http://127.0.0.1:3030',player:'system',history:{},metadata:{},collections:{favorites:[hash],watchLater:[other]}});
 const restored=parseMobileBackup(content);assert.equal(restored.schema,3);assert.deepEqual(restored.collections,{favorites:[hash],watchLater:[other]});
 const damaged=JSON.parse(content);damaged.collections.favorites=['not-a-hash'];assert.throws(()=>parseMobileBackup(JSON.stringify(damaged)),/подборки/);
 delete damaged.collections;assert.throws(()=>parseMobileBackup(JSON.stringify(damaged)),/подборки/);
});
test('legacy schema1 and schema2 remain readable without inventing list membership',()=>{
 for(const schema of [1,2]){const data=parseMobileBackup(JSON.stringify({schema,serverUrl:'http://127.0.0.1:3030',player:'system',history:{},metadata:{}}));assert.equal(data.schema,schema);assert.deepEqual(data.collections,{favorites:[],watchLater:[]});}
});
test('quota failure preserves the previous collection value',()=>{
 const previous=JSON.stringify({favorites:[hash],watchLater:[]}),values=new Map([[COLLECTIONS_STORAGE,previous]]);
 const storage={getItem:key=>values.get(key)??null,removeItem:key=>values.delete(key),setItem(key,value){if(value.length>previous.length)throw new Error('QuotaExceeded');values.set(key,value)}};
 assert.throws(()=>writeStorageTransaction(storage,{[COLLECTIONS_STORAGE]:JSON.stringify({favorites:[hash,other],watchLater:[]})}),/QuotaExceeded/);
 assert.equal(values.get(COLLECTIONS_STORAGE),previous);
});
