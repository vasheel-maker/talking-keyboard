// v3: try the network for up to 3 s (so updates arrive), otherwise use the saved copy.
const C='talk-v3',F=['./','./index.html','./manifest.json','./icon-192.png','./icon-512.png','./icon-maskable-512.png','./icon-180.png'];
self.addEventListener('install',e=>{e.waitUntil(caches.open(C).then(c=>c.addAll(F)));self.skipWaiting()});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==C).map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
const fromCache=req=>caches.match(req,{ignoreSearch:true}).then(r=>r||caches.match('./index.html'));
self.addEventListener('fetch',e=>{
  if(e.request.method!=='GET')return;
  e.respondWith(new Promise(resolve=>{
    let done=false;
    const fallback=()=>{if(done)return;fromCache(e.request).then(r=>{if(r&&!done){done=true;resolve(r)}})};
    const t=setTimeout(fallback,3000);
    fetch(e.request).then(r=>{
      clearTimeout(t);
      if(r&&r.ok){const c=r.clone();caches.open(C).then(x=>x.put(e.request,c))}
      if(!done){done=true;resolve(r)}
    }).catch(()=>{clearTimeout(t);fromCache(e.request).then(r=>{if(!done){done=true;resolve(r||Response.error())}})});
  }));
});
