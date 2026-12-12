// Pinned desktop player assets are bundled locally; no CDN or telemetry.
const scripts=new Map();
function script(path){
  if(!scripts.has(path))scripts.set(path,new Promise((resolve,reject)=>{
    const node=document.createElement('script');node.src=path;
    node.onload=resolve;node.onerror=()=>{scripts.delete(path);node.remove();reject(new Error('Не удалось загрузить плеер'));};
    document.head.append(node);
  }));
  return scripts.get(path);
}
export async function loadArtPlayer(){
  await Promise.all([script('/vendor/artplayer.js'),script('/vendor/hls.min.js')]);
  return {Artplayer:window.Artplayer,Hls:window.Hls};
}
export function trackLabel(track,index){return track.name||track.label||track.lang||track.language||`Track ${index+1}`;}
// Text is escaped because ArtPlayer's settings API consumes HTML.
export function settingText(value){return String(value??'').replace(/[&<>"']/g,char=>({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[char]));}
export function nativeRequired(title){return /\.(mkv|avi|ts|m2ts|wmv)(?:$|[?#])/i.test(title);}

// Capacitor's GET proxy becomes XHR.responseURL. HLS must resolve relative
// playlists/segments against the upstream URL, not the WebView asset origin.
export function hlsResponseUrl(responseUrl,requestUrl){
  try{
    const parsed=new URL(responseUrl);
    if(parsed.hostname==='localhost'&&parsed.pathname==='/_capacitor_http_interceptor_'){
      const upstream=parsed.searchParams.get('u');
      if(upstream&&/^https?:$/.test(new URL(upstream).protocol))return upstream;
      return requestUrl;
    }
  }catch{}
  return responseUrl||requestUrl;
}
export function hlsLoader(Hls){
  return class extends Hls.DefaultConfig.loader {
    load(context,config,callbacks){
      super.load(context,config,{...callbacks,onSuccess:(response,stats,loadedContext,details)=>{
        response.url=hlsResponseUrl(response.url,loadedContext.url);
        callbacks.onSuccess(response,stats,loadedContext,details);
      }});
    }
  };
}

// User-facing playback errors never expose raw native/HTTP exception payloads.
export function playbackError(reason,english=false){
  const message=String(reason?.message??reason??'');
  const tr=(ru,en)=>english?en:ru;
  if(/cancelled|canceled|отменен|отменён/i.test(message))return tr('Подготовка потока отменена. Повторите попытку.','Stream preparation was cancelled. Try again.');
  if(/HTTP (?:401|403|404|410)\b/i.test(message))return tr('Видео недоступно или требует авторизации. Выберите другой ролик.','Video is unavailable or requires sign-in. Choose another video.');
  if(/HTTP 429\b/i.test(message))return tr('Сервис временно ограничил запросы. Повторите попытку позже.','The service has limited requests. Try again later.');
  if(/network|timeout|timed out|resolve host|connection|сеть|подключени|тайм.?аут/i.test(message))return tr('Не удалось загрузить поток. Проверьте подключение и повторите попытку.','Could not load the stream. Check your connection and try again.');
  if(/нет подходящего видеоплеера/i.test(message))return tr('На устройстве нет подходящего видеоплеера. Установите плеер или выберите ArtPlayer.','No compatible player is installed. Install a player or choose ArtPlayer.');
  return tr('Не удалось подготовить воспроизведение. Повторите попытку или выберите другой плеер.','Could not prepare playback. Try again or choose another player.');
}

// Sample every five seconds; tiny HLS nudges are not sustained playback progress.
export function playbackHealth(previous,sample,now){
  const position=Number.isFinite(sample.time)?sample.time:0;
  const active=sample.ready&&!sample.paused&&!sample.ended&&!sample.hidden;
  const threshold=Math.max(.2,Number.isFinite(sample.rate)&&sample.rate>0?sample.rate:1);
  const advanced=previous&&(position<previous.position-1||position-previous.position>threshold);
  const waitingSince=active&&!advanced?(previous?.waitingSince??now):null;
  return {position,waitingSince,stalled:waitingSince!==null&&now-waitingSince>=30000};
}
