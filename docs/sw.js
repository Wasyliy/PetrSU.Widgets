const CACHE = 'petrsu-widgets-pwa-v400';
const ASSETS = [
  '/PetrSU.Widgets/app/',
  '/PetrSU.Widgets/app/index.html',
  '/PetrSU.Widgets/manifest.webmanifest',
  '/PetrSU.Widgets/icon.svg',
  '/PetrSU.Widgets/icon-512.png',
  '/PetrSU.Widgets/api/week.json',
  '/PetrSU.Widgets/api/groups.json',
  '/PetrSU.Widgets/api/announcements.json'
];

self.addEventListener('install', (e) => {
  e.waitUntil(caches.open(CACHE).then((c) => c.addAll(ASSETS).catch(() => {})).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (e) => {
  e.waitUntil(
    caches.keys().then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k))))
      .then(() => self.clients.claim())
  );
});

self.addEventListener('fetch', (e) => {
  if (e.request.method !== 'GET') return;
  e.respondWith(
    fetch(e.request)
      .then((res) => {
        if (res.ok && e.request.url.startsWith(self.location.origin)) {
          const copy = res.clone();
          caches.open(CACHE).then((c) => c.put(e.request, copy));
        }
        return res;
      })
      .catch(() => caches.match(e.request))
  );
});
