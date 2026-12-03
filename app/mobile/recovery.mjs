export function recoveredHistory(history,entry,clearedAt=0){
  if(entry?.updatedAt<=clearedAt)return history;
  if(!entry||typeof entry.url!=="string")return history;
  let url;try{url=new URL(entry.url)}catch{return history}
  if(url.origin!=="http://127.0.0.1:3030")return history;
  const match=url.pathname.match(/^\/torrents\/([a-f\d]{40})\/stream\/(\d+)(?:\/|$)/i);
  if(!match||![entry.positionMs,entry.durationMs,entry.updatedAt].every(Number.isFinite)||entry.positionMs<0||entry.durationMs<=0||entry.updatedAt<=0||entry.updatedAt>8640000000000000)return history;
  const fileId=Number(match[2]);if(!Number.isSafeInteger(fileId))return history;
  const hash=match[1].toLowerCase(),key=`${hash}:${fileId}`,previous=history[key];
  if(previous&&Date.parse(previous.lastPlayedAt)>=entry.updatedAt)return history;
  return {...history,[key]:{hash,fileId,fileName:previous?.fileName??entry.title??"Видео",title:previous?.title??entry.title??"Видео",positionMs:entry.completed?0:Math.min(entry.positionMs,entry.durationMs),durationMs:entry.durationMs,completed:entry.completed===true,lastPlayedAt:new Date(entry.updatedAt).toISOString()}};
}
