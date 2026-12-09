export function normalizeSearchQuery(value){
  return String(value??"").normalize("NFKC").replace(/\s+/gu," ").trim().toLowerCase();
}

// Small, memory-only cache; obsolete native completions never update a newer screen.
export function createSearchRequests(fetchResults,{now=Date.now,ttlMs=60000,maxEntries=12,normalize=normalizeSearchQuery}={}){
  let generation=0;
  const cache=new Map(),pending=new Map();
  return {
    cancel(){generation++;},
    async run(value){
      const key=normalize(value),request=++generation;
      if([...key].length<2)throw new Error("Введите минимум 2 символа");
      const saved=cache.get(key);
      if(saved&&now()-saved.time<ttlMs){cache.delete(key);cache.set(key,saved);return {current:true,data:saved.data};}
      let work=pending.get(key);
      if(!work){
        work=Promise.resolve().then(()=>fetchResults(key));pending.set(key,work);
        void work.finally(()=>{if(pending.get(key)===work)pending.delete(key);}).catch(()=>{});
      }
      try{
        const data=await work;
        if(request!==generation)return {current:false};
        cache.delete(key);cache.set(key,{data,time:now()});
        while(cache.size>maxEntries)cache.delete(cache.keys().next().value);
        return {current:true,data};
      }catch(error){if(request!==generation)return {current:false};throw error;}
    }
  };
}
