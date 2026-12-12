import {useEffect,useRef,useState} from 'react';
import {Capacitor,CapacitorHttp} from '@capacitor/core';
import {ExternalPlayer} from './native';
import DesktopPlayer from './DesktopPlayer';
import {nativeRequired,playbackError} from './artRuntime.mjs';

type Episode={id:number;name:string};
type Props={url:string;title:string;position?:number;rutubeId?:string;episodes?:Episode[];episodeId?:number;autoNext?:boolean;onEpisode?:(id:number)=>void;onAutoNext?:(enabled:boolean)=>void;onProgress?:(position:number,duration:number,completed:boolean)=>void};
export default function SystemPlayer(props:Props){
  const {url,title,position=0,rutubeId,episodes,episodeId}=props;
  const callbacks=useRef(props);callbacks.current=props;
  const currentPosition=useRef(position),generation=useRef(0);
  const [attempt,setAttempt]=useState(0);
  const [error,setError]=useState(''),[source,setSource]=useState(''),[mode,setMode]=useState<'web'|'native'>('web');
  const english=localStorage.getItem('pirate-cinema-mobile-language')==='en';
  const tr=(ru:string,en:string)=>english?en:ru;
  const report=(time:number,duration:number,completed:boolean)=>{currentPosition.current=time;callbacks.current.onProgress?.(time,duration,completed);};
  async function resolveSource(){
    if(!rutubeId)return url;
    if(!/^[a-f\d]{32}$/.test(rutubeId))throw new Error('Некорректная ссылка RuTube');
    const response=await CapacitorHttp.get({url:`https://rutube.ru/api/play/options/${rutubeId}/?format=json`,responseType:'json',connectTimeout:10000,readTimeout:15000});
    if(response.status!==200)throw new Error(`RuTube HTTP ${response.status}`);
    const data=typeof response.data==='string'?JSON.parse(response.data):response.data;
    const stream=data?.video_balancer?.m3u8;
    if(typeof stream!=='string'||new URL(stream).protocol!=='https:')throw new Error('RuTube не предоставил поток');
    return stream;
  }
  async function open(preferred:'internal'|'system'='internal',resolved?:string){
    const request=++generation.current;setError('');setMode('native');
    try{
      const target=resolved||source||await resolveSource();if(request!==generation.current)return;
      const result=await ExternalPlayer.open({url:target,title,preferred,positionMs:currentPosition.current*1000,episodes,episodeId,language:english?'en':'ru'});
      if(request!==generation.current)return;
      if(result.completed||result.positionMs!==undefined||result.durationMs!==undefined)report((result.positionMs??currentPosition.current*1000)/1000,(result.durationMs??0)/1000,Boolean(result.completed));
      if(result.requestExternal)void open('system',target);
      else if(result.nextEpisodeId!==undefined)callbacks.current.onEpisode?.(result.nextEpisodeId);
    }catch(reason){if(request===generation.current)setError(playbackError(reason,english));}
  }
  async function web(){
    const request=++generation.current;setError('');setSource('');setMode('web');
    try{
      const target=await resolveSource();if(request!==generation.current)return;
      if(Capacitor.isNativePlatform()){
        const prepared=await ExternalPlayer.prepare({url:target});
        if(request!==generation.current)return;
        if(!prepared.ok)throw new Error(prepared.cancelled?'Playback preparation cancelled':'Stream preparation failed');
      }
      if(request===generation.current){setSource(target);setAttempt(value=>value+1);}
    }catch(reason){if(request===generation.current)setError(playbackError(reason,english));}
  }
  useEffect(()=>{
    currentPosition.current=position;
    // WebView does not reliably decode these containers; preserve native decoding.
    const timer=window.setTimeout(()=>void (nativeRequired(title)?open():web()),0);
    return()=>{window.clearTimeout(timer);generation.current++;void ExternalPlayer.cancelPrepare().catch(()=>{});};
  },[url,rutubeId]); // Source changes own the player lifecycle, progress updates do not.
  return <section className="system-player" aria-label={tr('Плеер','Player')}>
    {mode==='web'&&source&&<DesktopPlayer key={attempt} url={source} position={currentPosition.current} episodes={episodes} episodeId={episodeId} onEpisode={props.onEpisode} onProgress={report} onRetry={()=>void web()} onNative={()=>void open()} onExternal={()=>void open('system')}/>}
    {mode==='web'&&!source&&!error&&<p role="status">{tr('Подготовка потока…','Preparing stream…')}</p>}
    {mode==='native'&&<p>{tr('Воспроизведение в Android-плеере.','Playback in Android player.')}</p>}
    {(mode==='native'||Boolean(error))&&<div className="player-choices"><button onClick={()=>void web()}>{mode==='web'&&error?tr('Повторить','Retry'):'ArtPlayer'}</button><button onClick={()=>void open()}>{tr('Android-плеер','Android player')}</button><button onClick={()=>void open('system')}>{tr('Внешний плеер','External player')}</button></div>}
    {error&&<p role="alert">{error}</p>}
  </section>;
}
