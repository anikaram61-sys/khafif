// Saved copy first (instant on a weak connection), refreshed in the background
const CACHE="khafif-v3";
const FILES=["./","https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js","https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js","manifest.webmanifest","icon-192.png","icon-512.png",
"https://cdnjs.cloudflare.com/ajax/libs/pdf-lib/1.17.1/pdf-lib.min.js",
"https://cdnjs.cloudflare.com/ajax/libs/qrcode-generator/1.4.4/qrcode.min.js",
"https://cdn.jsdelivr.net/npm/mediabunny@1.46.0/+esm",
"https://cdn.jsdelivr.net/npm/node-unrar-js@2.0.2/esm/index.esm.js/+esm",
"https://cdn.jsdelivr.net/npm/node-unrar-js@2.0.2/esm/js/unrar.wasm"];
// Each file is saved on its own, so one failure does not lose the others
const fill=()=>caches.open(CACHE).then(c=>Promise.all(FILES.map(async u=>(await c.match(u))||c.add(u).catch(()=>{}))));
self.addEventListener("install",e=>{self.skipWaiting();e.waitUntil(fill())});
self.addEventListener("activate",e=>e.waitUntil(caches.keys()
  .then(keys=>Promise.all(keys.filter(k=>k!==CACHE).map(k=>caches.delete(k))))
  .then(()=>self.clients.claim())));
// The page asks for the save to be completed and whether everything is there
self.addEventListener("message",e=>e.waitUntil(fill().then(async()=>{
  const c=await caches.open(CACHE),have=await Promise.all(FILES.map(u=>c.match(u)));
  e.source.postMessage({ready:have.every(Boolean)});
})));
self.addEventListener("fetch",e=>{
  if(e.request.method!=="GET"||!e.request.url.startsWith("http")||e.request.url.includes("abacus.")) return;
  const fresh=fetch(e.request).then(async r=>{
    if(r.ok) await (await caches.open(CACHE)).put(e.request,r.clone());
    return r;
  });
  e.waitUntil(fresh.catch(()=>{}));
  e.respondWith(caches.match(e.request,{ignoreSearch:true}).then(hit=>hit||fresh));
});
