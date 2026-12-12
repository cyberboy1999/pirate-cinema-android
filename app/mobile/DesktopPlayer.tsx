import {useEffect,useRef,useState} from 'react';
import {registerPlugin} from '@capacitor/core';
import {loadArtPlayer,settingText,trackLabel,hlsLoader,playbackError,playbackHealth} from './artRuntime.mjs';
import './desktop-player.css';

const PlayerScreen=registerPlugin<{landscape():Promise<void>;restore():Promise<void>}>('PlayerScreen');
type Props={url:string;position:number;episodes?:{id:number;name:string}[];episodeId?:number;onEpisode?:(id:number)=>void;onProgress?:(position:number,duration:number,completed:boolean)=>void;onRetry:()=>void;onNative:()=>void;onExternal:()=>void};
export default function DesktopPlayer(props:Props){
  const container=useRef<HTMLDivElement>(null),callbacks=useRef(props);callbacks.current=props;
  const [error,setError]=useState('');
  const positionReady=useRef(false);
  const english=localStorage.getItem('pirate-cinema-mobile-language')==='en';
  useEffect(()=>{
    positionReady.current=false;
    // The pinned UMD libraries have no bundled TypeScript declarations.
    let observer:MutationObserver|undefined;let art:any,stream:any,disposed=false,lastFullscreenExit=0,lastSaved=0,ended=false,timeout:number|undefined,stallTimer:number|undefined;let health:any,stallNotified=false;
    const english=localStorage.getItem('pirate-cinema-mobile-language')==='en';
    const tr=(ru:string,en:string)=>english?en:ru;
    const progress=(completed=ended)=>{if(art&&positionReady.current&&Number.isFinite(art.duration)&&art.duration>0)callbacks.current.onProgress?.(art.currentTime,art.duration,completed);};
    const visibility=()=>{health=undefined;if(document.hidden&&art){art.pause();progress();}};
    const back=(event:Event)=>{if(art&&(art.fullscreenWeb||art.fullscreen||Date.now()-lastFullscreenExit<500)){event.preventDefault();event.stopImmediatePropagation();if(art.fullscreenWeb)art.fullscreenWeb=false;if(art.fullscreen)art.fullscreen=false;lastFullscreenExit=0;}};
    const fail=(message:string)=>{if(disposed)return;if(art?.fullscreenWeb)art.fullscreenWeb=false;setError(message);};
    setError('');
    void loadArtPlayer().then(({Artplayer,Hls})=>{
      if(disposed||!container.current)return;
      // Explicit retry owns source refresh and teardown; avoid delayed URL resets on old instances.
      Artplayer.RECONNECT_TIME_MAX=0;
      art=new Artplayer({container:container.current,url:props.url,type:/\.m3u8(?:$|[?#])/i.test(props.url)?'m3u8':'',
        lang:english?'en':'ru',i18n:{ru:{'Play':'Воспроизвести','Pause':'Пауза','Show Setting':'Настройки','Hide Setting':'Скрыть настройки','Web Fullscreen':'На весь экран','Exit Web Fullscreen':'Выйти из полного экрана','Play Speed':'Скорость','Aspect Ratio':'Подгонка картинки','Default':'По размеру экрана','Normal':'Обычная','Volume':'Громкость','Video Load Failed':'Не удалось загрузить видео'}},theme:'#f5c451',autoplay:true,playsInline:true,setting:true,playbackRate:true,aspectRatio:true,
        fullscreenWeb:true,fullscreen:false,pip:false,hotkey:false,autoSize:false,mutex:true,
        settings:[
          {name:'episodes',html:tr('Серия / файл','Episode / file'),selector:(props.episodes?.length?props.episodes:[{id:-1,name:tr('Один ролик','Single video')}]).map(value=>({html:settingText(value.name),value:value.id,default:value.id===props.episodeId})),onSelect:(item:any)=>{if(item.value>=0&&item.value!==props.episodeId){art.pause();progress();callbacks.current.onEpisode?.(item.value);}return item.html;}},
          {name:'audio',html:tr('Звуковая дорожка','Audio track'),selector:[{html:tr('Выбрать в Android-плеере','Select in Android player'),value:0}],onSelect:()=>{art.pause();progress();callbacks.current.onNative();}},
          {name:'subtitles',html:tr('Субтитры','Subtitles'),selector:[{html:tr('Выключены','Off'),value:-1},{html:tr('Встроенные — Android-плеер','Embedded — Android player'),value:-2}],onSelect:(item:any)=>{if(item.value===-2){art.pause();progress();callbacks.current.onNative();}return item.html;}},
          {name:'quality',html:tr('Качество','Quality'),selector:[{html:tr('Исходное','Original'),value:-1}],onSelect:(item:any)=>item.html},
          {name:'native',html:tr('Android-плеер','Android player'),onClick:()=>{art.pause();progress();callbacks.current.onNative();}},
          {name:'external',html:tr('Внешний плеер','External player'),onClick:()=>{art.pause();progress();callbacks.current.onExternal();}},
        ],
        customType:{m3u8(video:HTMLVideoElement,url:string,player:any){
          if(!Hls.isSupported()){video.src=url;return;}
          stream=new Hls({loader:hlsLoader(Hls),maxBufferLength:20,maxMaxBufferLength:40,maxBufferSize:32*1024*1024,backBufferLength:10});
          stream.loadSource(url);stream.attachMedia(video);
          stream.on(Hls.Events.MANIFEST_PARSED,()=>{
            player.setting.update({name:'quality',html:tr('Качество','Quality'),selector:[{html:tr('Авто','Auto'),value:-1},...stream.levels.map((level:any,index:number)=>({html:`${level.height||'?'}p`,value:index}))],onSelect:(item:any)=>{stream.nextLevel=item.value;return item.html;}});
          });
          const audio=()=>{if(stream.audioTracks.length)player.setting.update({name:'audio',html:tr('Звуковая дорожка','Audio track'),selector:stream.audioTracks.map((track:any,index:number)=>({html:settingText(trackLabel(track,index)),value:index,default:index===stream.audioTrack})),onSelect:(item:any)=>{stream.audioTrack=item.value;return item.html;}});};
          const subtitles=()=>{player.setting.update({name:'subtitles',html:tr('Субтитры','Subtitles'),selector:[{html:tr('Выключены','Off'),value:-1},...stream.subtitleTracks.map((track:any,index:number)=>({html:settingText(trackLabel(track,index)),value:index}))],onSelect:(item:any)=>{stream.subtitleTrack=item.value;stream.subtitleDisplay=item.value>=0;return item.html;}});};
          stream.on(Hls.Events.AUDIO_TRACKS_UPDATED,audio);stream.on(Hls.Events.SUBTITLE_TRACKS_UPDATED,subtitles);
          stream.on(Hls.Events.ERROR,(_event:any,data:any)=>{if(data.fatal)fail(data.type===Hls.ErrorTypes.NETWORK_ERROR?playbackError('network',english):tr('Поток не поддерживается. Откройте Android-плеер.','Stream unavailable. Open Android player.'));});
        }},
      });
      // D-pad stays in the player: centre toggles play, arrows seek/adjust volume.
      container.current.tabIndex=0;container.current.focus({preventScroll:true});
      art.on('ready',()=>{if(props.position>0)art.seek=props.position;else positionReady.current=true;});
      art.on('video:seeked',()=>{if(art.isReady)positionReady.current=true;});
      art.on('video:playing',()=>{health=undefined;stallNotified=false;if(art.isReady&&!art.video.seeking&&(props.position<=0||art.currentTime>0))positionReady.current=true;window.clearTimeout(timeout);setError('');});
      art.on('video:timeupdate',()=>{if(Date.now()-lastSaved>5000){lastSaved=Date.now();progress();}});
      art.on('video:pause',()=>{health=undefined;progress();});
      const replay=()=>{if(ended&&art.currentTime<art.duration-.5)ended=false;};
      art.on('video:play',replay);art.on('video:seeked',replay);
      art.on('video:ended',()=>{ended=true;progress(true);});
      art.on('video:error',()=>fail(art.video.error?.code===2?playbackError('network',english):tr('Формат не поддерживается WebView. Откройте Android-плеер.','WebView cannot decode this format. Open Android player.')));
      art.on('fullscreenWeb',(enabled:boolean)=>{if(!enabled)lastFullscreenExit=Date.now();void (enabled?PlayerScreen.landscape():PlayerScreen.restore()).catch(()=>{});});
      timeout=window.setTimeout(()=>{if(!disposed&&art.video.readyState<2)fail(tr('Видео ещё не готово. Можно открыть Android-плеер.','Video is not ready. You can open Android player.'));},30000);
      stallTimer=window.setInterval(()=>{
        if(disposed||!art)return;
        const video=art.video;
        health=playbackHealth(health,{time:art.currentTime,ready:art.isReady,paused:video.paused,ended:video.ended,hidden:document.hidden,rate:video.playbackRate},performance.now());
        if(health.stalled&&!stallNotified){stallNotified=true;fail(tr('Воспроизведение остановилось. Проверьте подключение и повторите попытку.','Playback stalled. Check your connection and try again.'));}
        else if(!health.stalled&&health.waitingSince===null&&stallNotified){stallNotified=false;setError('');}
      },5000);
      document.addEventListener('visibilitychange',visibility);window.addEventListener('pirateCinemaBack',back,true);
      const accessible=()=>container.current?.querySelectorAll<HTMLElement>('.art-setting-item,.art-control').forEach(element=>{element.tabIndex=0;element.setAttribute('role','button');});
      observer=new MutationObserver(accessible);observer.observe(container.current,{childList:true,subtree:true});accessible();
      (container.current as any).__art=art;
    }).catch(reason=>{fail(playbackError(reason,english));});
    return()=>{disposed=true;window.clearTimeout(timeout);window.clearInterval(stallTimer);document.removeEventListener('visibilitychange',visibility);window.removeEventListener('pirateCinemaBack',back,true);observer?.disconnect();if(!ended)progress();stream?.destroy();art?.destroy(false);if(container.current&&(container.current as any).__art===art)delete (container.current as any).__art;void PlayerScreen.restore().catch(()=>{});};
  },[props.url]);
  return <section className="desktop-player" aria-label="ArtPlayer"><div ref={container} className="desktop-player-surface" onKeyDown={event=>{
    if(event.target!==event.currentTarget){if(event.key==='Enter'&&(event.target as HTMLElement).matches('.art-setting-item,.art-control')){event.preventDefault();event.stopPropagation();(event.target as HTMLElement).click();}return;}
    const art=(event.currentTarget as any).__art;if(!art)return;
    if(event.key==='Enter'||event.key===' '){event.preventDefault();event.stopPropagation();art.toggle();}
    else if(event.key==='ArrowLeft'||event.key==='ArrowRight'){event.preventDefault();event.stopPropagation();art.seek=Math.max(0,Math.min(art.duration||Infinity,art.currentTime+(event.key==='ArrowLeft'?-10:10)));}
    else if(event.key==='ArrowDown'){event.preventDefault();event.stopPropagation();art.setting.show=true;event.currentTarget.querySelector<HTMLElement>('.art-setting-item')?.focus();}
  }}/>{error&&<p role="alert">{error}<button onClick={()=>{const art=(container.current as any)?.__art;if(art&&positionReady.current&&Number.isFinite(art.duration)&&art.duration>0)callbacks.current.onProgress?.(art.currentTime,art.duration,false);props.onRetry();}}>{english?'Retry':'Повторить'}</button><button onClick={props.onNative}>{english?'Android player':'Android-плеер'}</button></p>}</section>;
}
