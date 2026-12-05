import {useEffect,useRef,useState} from 'react';
import {Capacitor,registerPlugin} from '@capacitor/core';
import {Microphone} from '@phosphor-icons/react';
const VoiceInput=registerPlugin<{cancel():Promise<void>;recognize(options:{language:string}):Promise<{text?:string;cancelled?:boolean}>}>('VoiceInput');
export default function VoiceSearch({english,onText,onError}:{english:boolean;onText:(text:string)=>void;onError:(message:string)=>void}){
  const [listening,setListening]=useState(false);
  const active=useRef(true);useEffect(()=>{active.current=true;return()=>{active.current=false;void VoiceInput.cancel().catch(()=>{});};},[]);
  if(!Capacitor.isNativePlatform())return null;
  async function recognize(){
    if(listening){await VoiceInput.cancel();return;}setListening(true);
    try{const result=await VoiceInput.recognize({language:english?'en':'ru'});if(active.current&&result.text)onText(result.text);}
    catch(reason){if(active.current)onError(reason instanceof Error?reason.message:String(reason));}
    finally{if(active.current)setListening(false);}
  }
  return <><button type="button" style={{position:"relative"}} aria-pressed={listening} onClick={()=>void recognize()} aria-label={listening?(english?'Cancel voice input':'Отменить голосовой ввод'):(english?'Voice search':'Голосовой поиск')} title={english?'Uses Android speech recognition; the provider may process audio online':'Системное распознавание Android; служба может обрабатывать голос в интернете'}><Microphone size={20}/>{listening&&<span role="status" style={{position:"absolute",top:"100%",right:0,background:"#15171c",padding:8,zIndex:5,whiteSpace:"nowrap"}}>{english?"Listening… Press to cancel":"Говорите… Нажмите для отмены"}</span>}</button></>;
}
