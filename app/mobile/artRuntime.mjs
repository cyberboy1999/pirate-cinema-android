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
