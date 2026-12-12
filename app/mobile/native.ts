import {Capacitor,registerPlugin} from "@capacitor/core";

export const Librqbit=registerPlugin<{
  initialize():Promise<{url:string;version:string}>;
  shutdown():Promise<void>;
  storage(options:{quotaGiB?:number}):Promise<{quotaGiB:number;usedBytes:number;availableBytes:number;warning:string}>;
}>("Librqbit");

export const ExternalPlayer=registerPlugin<{
  recoveredProgress():Promise<{url?:string;title?:string;positionMs?:number;durationMs?:number;completed?:boolean;updatedAt?:number}>;
  clearProgress():Promise<void>;
  cancelPrepare():Promise<void>;
  prepare(options:{url:string}):Promise<{ok:boolean;url?:string;cancelled?:boolean}>;
  open(options:{url:string;title:string;preferred:"system"|"internal";positionMs:number;language?:string;episodes?:{id:number;name:string}[];episodeId?:number}):Promise<{ok:boolean;positionMs?:number;durationMs?:number;completed?:boolean;requestExternal?:boolean;nextEpisodeId?:number}>;
}>("ExternalPlayer");

export const PlatformTools = registerPlugin<{
 hideKeyboard():Promise<void>;
    launchMagnet(): Promise<{
        magnet?: string;
    }>;
    addListener(event: string, callback: (value: {
        magnet: string;
    }) => void): Promise<{
        remove(): Promise<void>;
    }>;
    share(options: {
        url: string;
        title: string;
    }): Promise<void>;
    openUrl(options: {
        url: string;
    }): Promise<void>;
    device(): Promise<{
        network: boolean;
        mpv: boolean;
        tv: boolean;
        subnet?: string;
    }>;
}>("PlatformTools");
export function dismissKeyboard(){
 const active=document.activeElement;
 if(active instanceof HTMLElement&&active.matches('input,textarea,[contenteditable="true"]'))active.blur();
 if(Capacitor.isNativePlatform())void PlatformTools.hideKeyboard().catch(()=>{});
}
