import {useEffect,useMemo,useRef,useState} from "react";
import {FilmStrip} from "@phosphor-icons/react";
import {CATALOG_GENRES,catalogSearchQuery,createCatalogClient} from "./catalog.mjs";
import styles from "./Catalog.module.css";
import {fetchCatalogJson} from "./catalogFetch.mjs";

type CatalogItem={id:string;title:string;year:number|null;poster:string;rating:number|null};
type Props={english?:boolean;onSelect:(query:string,item:CatalogItem)=>void};
export default function Catalog({english=false,onSelect}:Props){
  const t=(ru:string,en:string)=>english?en:ru;
  const [type,setType]=useState("movie"),[order,setOrder]=useState("top"),[genre,setGenre]=useState("");
  const [items,setItems]=useState<CatalogItem[]>([]),[loading,setLoading]=useState(true),[error,setError]=useState(false),[offline,setOffline]=useState(false),[limit,setLimit]=useState(20),[retry,setRetry]=useState(0);
  const lifetime=useRef<AbortController|null>(null);
  const client=useMemo(()=>createCatalogClient({storage:{getItem:(key:string)=>localStorage.getItem(key),setItem:(key:string,value:string)=>localStorage.setItem(key,value)},fetchJson:(url:string)=>fetchCatalogJson(url,{signal:lifetime.current?.signal})}),[]);
  useEffect(()=>{
    const controller=new AbortController();lifetime.current=controller;
    return()=>{controller.abort();};
  },[]);
  useEffect(()=>{
    let active=true;setLoading(true);setError(false);setItems([]);setLimit(20);
    void client.load({type,order,genre}).then(result=>{if(active){setItems(result.items);setOffline(result.offline);}}).catch(reason=>{console.warn("Public catalog request failed:",reason instanceof Error?reason.message:String(reason));if(active)setError(true);}).finally(()=>{if(active)setLoading(false);});
    return()=>{active=false;};
  },[client,type,order,genre,retry]);
  return <section className={styles.catalog} aria-label={t("Каталог фильмов и сериалов","Movie and series catalog")}>
    <div className={styles.heading}><h2>{t("Каталог","Discover")}</h2><small>Cinemeta</small></div>
    <div className={styles.controls}>
      <div className={styles.types} aria-label={t("Тип контента","Content type")}><button disabled={loading} aria-pressed={type==="movie"} onClick={()=>setType("movie")}>{t("Фильмы","Movies")}</button><button disabled={loading} aria-pressed={type==="series"} onClick={()=>setType("series")}>{t("Сериалы","Series")}</button></div>
      <label>{t("Подборка","Collection")}<select disabled={loading} value={order} onChange={event=>setOrder(event.target.value)}><option value="top">{t("Популярное","Popular")}</option><option value="imdbRating">{t("Высокий рейтинг","Top rated")}</option></select></label>
      <label>{t("Жанр","Genre")}<select disabled={loading} value={genre} onChange={event=>setGenre(event.target.value)}><option value="">{t("Все жанры","All genres")}</option>{CATALOG_GENRES.map(([id,ru])=><option key={id} value={id}>{english?id:ru}</option>)}</select></label>
    </div>
    {loading&&<p className={styles.status} role="status">{t("Загружаем каталог…","Loading catalog…")}</p>}
    {error&&<div className={styles.status} role="alert">{t("Каталог недоступен. Проверьте подключение к интернету. Поиск раздач и медиатека работают отдельно.","Catalog unavailable. Check your internet connection. Torrent search and your library are independent.")}<button onClick={()=>setRetry(value=>value+1)}>{t("Повторить","Retry")}</button></div>}
    {!loading&&!error&&offline&&<p className={styles.status} role="status">{t("Нет связи с каталогом. Показана сохранённая подборка.","Catalog is offline. Showing the saved collection.")}<button onClick={()=>setRetry(value=>value+1)}>{t("Обновить","Refresh")}</button></p>}
    {!loading&&!error&&!items.length&&<p className={styles.status}>{t("В этой подборке пока нет фильмов. Выберите другой жанр.","No titles in this collection. Try another genre.")}</p>}
    <div className={styles.grid}>{items.slice(0,limit).map(item=><button className={styles.card} key={item.id} onClick={()=>onSelect(catalogSearchQuery(item),item)} aria-label={`${t("Найти раздачи","Find torrents")}: ${catalogSearchQuery(item)}`}><span className={styles.poster}><FilmStrip size={32}/>{item.poster&&<img src={item.poster} width="240" height="360" loading="lazy" decoding="async" referrerPolicy="no-referrer" alt="" onError={event=>{event.currentTarget.style.display="none";}}/>}</span><strong>{item.title}</strong><small>{[item.year,item.rating?`IMDb ${item.rating.toFixed(1)}`:""].filter(Boolean).join(" · ")}</small></button>)}</div>
    {items.length>limit&&<button className={styles.more} onClick={()=>setLimit(value=>value+20)}>{t("Показать ещё","Show more")} · {Math.min(limit,items.length)}/{items.length}</button>}
  </section>;
}
