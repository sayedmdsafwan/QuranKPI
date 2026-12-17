/**
 * Quran KPI — PWA Service Worker
 *
 * Caching strategy:
 * - Pre-caches the single-file SPA shell and icons on `install`, activating immediately.
 * - Navigation requests: Network-First with offline fallback to cached `./index.html`.
 * - Static assets: Cache-First with background cache fill on cache miss.
 *
 * Maintenance invariant:
 * Always bump `CACHE_NAME` whenever any file in `docs/` changes so returning PWA
 * users automatically pick up the latest build.
 */
const CACHE_NAME = 'qurankpi-pwa-v1.0.5';
const ASSETS = [
  './',
  './index.html',
  './manifest.webmanifest',
  './icons/icon-192.png',
  './icons/icon-512.png',
  './icons/apple-touch-icon.png'
];

self.addEventListener('install', (event) => {
  event.waitUntil(
    caches.open(CACHE_NAME).then((cache) => cache.addAll(ASSETS)).then(() => self.skipWaiting())
  );
});

self.addEventListener('activate', (event) => {
  event.waitUntil(
    caches.keys().then((keys) =>
      Promise.all(keys.filter((k) => k !== CACHE_NAME).map((k) => caches.delete(k)))
    ).then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (event) => {
  if (event.request.method !== 'GET') return;
  const url = new URL(event.request.url);
  if (url.origin !== self.location.origin) return;
  if (event.request.mode === 'navigate') {
    event.respondWith(
      fetch(event.request).then((resp) => {
        if (resp && resp.status === 200 && resp.type === 'basic') {
          const copy1 = resp.clone();
          const copy2 = resp.clone();
          event.waitUntil(
            caches.open(CACHE_NAME).then((cache) =>
              Promise.all([cache.put('./', copy1), cache.put('./index.html', copy2)])
            )
          );
        }
        return resp;
      }).catch(() => caches.match('./index.html'))
    );
    return;
  }
  event.respondWith(
    caches.match(event.request).then((cached) => {
      if (cached) return cached;
      return fetch(event.request).then((resp) => {
        if (resp && resp.status === 200 && resp.type === 'basic') {
          const copy = resp.clone();
          event.waitUntil(
            caches.open(CACHE_NAME).then((cache) => cache.put(event.request, copy))
          );
        }
        return resp;
      }).catch(() => Response.error());
    })
  );
});
