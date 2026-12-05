// Retry transient failures once. Caller cancellation never retries.
/** @param {string} url
 * @param {{fetcher?:typeof fetch,delay?:()=>Promise<void>,timeoutMs?:number,signal?:AbortSignal}} options */
export async function fetchCatalogJson(url,{fetcher=globalThis.fetch,delay=()=>new Promise(resolve=>setTimeout(resolve,250)),timeoutMs=12000,signal}={}){
  const cancelled=()=>new DOMException('Catalog request cancelled','AbortError');
  for(let attempt=0;attempt<2;attempt++){
    if(signal?.aborted)throw cancelled();
    const controller=new AbortController();let timer,onCancel;
    const deadline=new Promise((_,reject)=>{
      timer=setTimeout(()=>{reject(new DOMException('Catalog request timed out','TimeoutError'));controller.abort();},timeoutMs);
      onCancel=()=>{reject(cancelled());controller.abort();};
      signal?.addEventListener('abort',onCancel,{once:true});
    });
    try{
      return await Promise.race([deadline,(async()=>{
        const response=await fetcher(url,{signal:controller.signal,credentials:'omit',referrerPolicy:'no-referrer'});
        if(!response.ok){const error=new Error(`Catalog HTTP ${response.status}`);error.name=response.status>=500?'ServerError':'HttpError';throw error;}
        return await response.json();
      })()]);
    }catch(error){
      if(signal?.aborted)throw cancelled();
      if(attempt!==0||!(error instanceof TypeError||['AbortError','TimeoutError','ServerError'].includes(error?.name)))throw error;
    }finally{
      clearTimeout(timer);signal?.removeEventListener('abort',onCancel);controller.abort();
    }
    // Also bound the retry delay when leaving the screen.
    if(signal?.aborted)throw cancelled();
    await delay();
    if(signal?.aborted)throw cancelled();
  }
}
