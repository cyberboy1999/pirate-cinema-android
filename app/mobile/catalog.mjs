import {normalizeCinemeta} from "./torrserver.mjs";

export const CATALOG_CACHE="pirate-cinema-mobile-catalog-v1";
export const CATALOG_TTL=24*60*60*1000;
export const CATALOG_GENRES=[
  ["Action","Боевик"],["Adventure","Приключения"],["Animation","Анимация"],
  ["Biography","Биография"],["Comedy","Комедия"],["Crime","Криминал"],
  ["Documentary","Документальный"],["Drama","Драма"],["Family","Семейный"],
  ["Fantasy","Фэнтези"],["History","Исторический"],["Horror","Ужасы"],
  ["Mystery","Детектив"],["Romance","Мелодрама"],["Sci-Fi","Фантастика"],
  ["Sport","Спорт"],["Thriller","Триллер"],["War","Военный"],["Western","Вестерн"]
];
const MAX_ENTRIES=6,MAX_ITEMS=100;
function parameters(options={}){
  const {type="movie",order="top",genre=""}=options;
  if(!["movie","series"].includes(type)||!["top","imdbRating"].includes(order)||genre&&!CATALOG_GENRES.some(([id])=>id===genre))throw new Error("Invalid catalog filter");
  return {type,order,genre};
}
export function catalogUrl(options){
  const {type,order,genre}=parameters(options);
  return `https://v3-cinemeta.strem.io/catalog/${type}/${order}${genre?`/genre=${encodeURIComponent(genre)}`:""}.json`;
}
function entries(raw){
  if(!Array.isArray(raw))return [];
  const seen=new Set();
  return raw.slice(0,MAX_ITEMS).map(raw=>normalizeCinemeta({...raw,imdbRating:raw?.imdbRating??raw?.rating})).filter(item=>{
    if(!/^tt\d{5,12}$/.test(item.id)||!item.title||seen.has(item.id))return false;
    seen.add(item.id);return true;
  }).map(item=>({...item,title:item.title.slice(0,240),description:item.description.slice(0,1500),
    poster:/^https:\/\//.test(item.poster)?item.poster.slice(0,2048):"",backdrop:"",
    genres:item.genres.filter(value=>typeof value==="string").slice(0,8).map(value=>value.slice(0,80)),
    rating:item.rating>0&&item.rating<=10?item.rating:null}));
}
export function catalogSearchQuery(item){return [String(item?.title??"").trim(),item?.year].filter(Boolean).join(" ");}

// One public metadata cache, independent of the private library/history.
/** @param {{storage?: {getItem:(key:string)=>string|null,setItem:(key:string,value:string)=>unknown},fetchJson?:(url:string)=>any,now?:()=>number}} options */
export function createCatalogClient({storage,fetchJson=()=>{throw new Error("Catalog fetch is not configured");},now=Date.now}={}){
  const cache=new Map(),pending=new Map();
  try{
    const saved=JSON.parse(storage?.getItem(CATALOG_CACHE)||"null");
    if(saved?.version===1&&Array.isArray(saved.entries))for(const record of saved.entries.slice(-MAX_ENTRIES)){
      const url=catalogUrl(record.options),items=entries(record.items);
      if(items.length&&Number.isFinite(record.time)&&record.time<=now())cache.set(url,{...record,items});
    }
  }catch{/* Corrupt or unavailable public cache must not break the local library. */}
  function save(url,record){
    cache.delete(url);cache.set(url,record);
    while(cache.size>MAX_ENTRIES)cache.delete(cache.keys().next().value);
    try{storage?.setItem(CATALOG_CACHE,JSON.stringify({version:1,entries:[...cache.values()]}));}catch{/* Full storage: keep this session's bounded memory cache. */}
  }
  return {
    async load(options={}){
      const normalized=parameters(options),url=catalogUrl(normalized),saved=cache.get(url);
      if(saved&&now()-saved.time<CATALOG_TTL){cache.delete(url);cache.set(url,saved);return {items:saved.items,offline:false};}
      if(pending.has(url))return pending.get(url);
      const work=(async()=>{
        try{
          const data=await Promise.resolve().then(()=>fetchJson(url)),items=entries(data?.metas);
          if(!Array.isArray(data?.metas))throw new Error("Invalid catalog response");
          save(url,{options:normalized,time:now(),items});return {items,offline:false};
        }catch(error){if(saved?.items.length)return {items:saved.items,offline:true};throw error;}
        finally{pending.delete(url);}
      })();
      pending.set(url,work);return work;
    }
  };
}
