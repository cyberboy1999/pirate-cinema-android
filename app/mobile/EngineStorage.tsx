import {Capacitor} from "@capacitor/core";
import {useEffect,useState} from "react";
import {Librqbit} from "./native";
export default function EngineStorage({english=false}:{english?:boolean}){
  const [status,setStatus]=useState<{quotaGiB:number;usedBytes:number;availableBytes:number;warning:string}|null>(null),[error,setError]=useState("");
  useEffect(()=>{if(!Capacitor.isNativePlatform())return;let active=true;async function update(){try{const next=await Librqbit.storage({});if(active)setStatus(next)}catch(reason){if(active)setError(String(reason))}}void update();const timer=setInterval(update,5000);return()=>{active=false;clearInterval(timer)}},[]);
  if(!Capacitor.isNativePlatform())return null;
  const tr=(ru:string,en:string)=>english?en:ru;
  return <section aria-label={tr("Хранилище торрентов","Torrent storage")}><h3>{tr("Торрент-кеш","Torrent cache")}</h3>{status&&<><p>{tr("Занято","Used")} {(status.usedBytes/1024**3).toFixed(2)} {tr("ГБ","GiB")} · {tr("свободно","free")} {(status.availableBytes/1024**3).toFixed(2)} {tr("ГБ","GiB")}</p><p>{tr("Потоковый LRU-кеш: 384 МиБ.","Streaming LRU cache: 384 MiB.")}</p><label>{tr("Защитный лимит данных","Data safety limit")}<select value={status.quotaGiB} onChange={event=>{void Librqbit.storage({quotaGiB:Number(event.target.value)}).then(next=>{setStatus(next);setError("")}).catch(reason=>setError(String(reason)))}}>{[1,2,4,8,16,32,64,128].map(value=><option key={value} value={value}>{value} {tr("ГБ","GiB")}</option>)}</select></label>{status.warning&&<p role="alert">{status.warning}</p>}</>}{error&&<p role="alert">{error}</p>}</section>;
}
