const IMAGE_CACHE = 'ventas-product-images-v1';
const MAX_CACHED_IMAGES = 250;

self.addEventListener('install', event => {
  event.waitUntil(self.skipWaiting());
});

self.addEventListener('activate', event => {
  event.waitUntil((async () => {
    const cacheNames = await caches.keys();
    await Promise.all(cacheNames
      .filter(name => name.startsWith('ventas-product-images-') && name !== IMAGE_CACHE)
      .map(name => caches.delete(name)));
    await self.clients.claim();
  })());
});

async function guardarImagen(cache, request, response) {
  const esImagen = response.ok && (response.headers.get('content-type') || '').toLowerCase().startsWith('image/');
  if (!esImagen && response.type !== 'opaque') return;

  try {
    await cache.put(request, response.clone());
    const keys = await cache.keys();
    const sobrantes = keys.length - MAX_CACHED_IMAGES;
    if (sobrantes > 0) await Promise.all(keys.slice(0, sobrantes).map(key => cache.delete(key)));
  } catch {
    // Si el navegador no permite guardar una imagen externa o se queda sin cuota,
    // la imagen de red se sigue entregando normalmente.
  }
}

self.addEventListener('fetch', event => {
  const request = event.request;
  if (request.method !== 'GET' || request.destination !== 'image') return;

  const url = new URL(request.url);
  if (!['http:', 'https:'].includes(url.protocol)) return;

  event.respondWith((async () => {
    const cache = await caches.open(IMAGE_CACHE);
    const almacenada = await cache.match(request);
    if (almacenada) {
      const actualizar = fetch(request).then(response => guardarImagen(cache, request, response));
      event.waitUntil(actualizar.catch(() => {}));
      return almacenada;
    }

    try {
      const response = await fetch(request);
      await guardarImagen(cache, request, response);
      return response;
    } catch {
      return new Response('', { status: 503, statusText: 'Imagen no disponible sin conexión' });
    }
  })());
});
