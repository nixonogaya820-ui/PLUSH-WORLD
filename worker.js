export default {
  async fetch(request, env) {
    const url = new URL(request.url);

    if (url.pathname === "/health") {
      return Response.json({
        ok: true,
        app: "PLUSH WORLD",
        version: "github-cloudflare-auto",
        source: "GitHub main branch"
      }, {
        headers: { "cache-control": "no-store" }
      });
    }

    if (url.pathname === "/manifest.webmanifest") {
      const manifest = {
        name: "PLUSH WORLD",
        short_name: "PLUSH",
        description: "Fluffy themes, apps, keyboard and emoji library.",
        start_url: "/",
        scope: "/",
        display: "standalone",
        background_color: "#f8d2e6",
        theme_color: "#f6c4df",
        icons: [{ src: "/icon.svg", sizes: "any", type: "image/svg+xml" }]
      };
      return new Response(JSON.stringify(manifest), {
        headers: {
          "content-type": "application/manifest+json",
          "cache-control": "no-cache"
        }
      });
    }

    if (url.pathname === "/icon.svg") {
      const icon = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 512 512"><rect width="512" height="512" rx="120" fill="#f5a9d0"/><g fill="#fff8fc"><ellipse cx="165" cy="145" rx="48" ry="85"/><ellipse cx="347" cy="145" rx="48" ry="85"/><circle cx="256" cy="275" r="145"/></g><circle cx="210" cy="255" r="15" fill="#493b4b"/><circle cx="302" cy="255" r="15" fill="#493b4b"/></svg>`;
      return new Response(icon, {
        headers: { "content-type": "image/svg+xml", "cache-control": "public, max-age=86400" }
      });
    }

    if (url.pathname === "/sw.js") {
      const sw = `const CACHE = "plush-world-github-cloud-v1";
self.addEventListener("install", event => event.waitUntil(caches.open(CACHE).then(cache => cache.addAll(["/", "/manifest.webmanifest", "/icon.svg"]))));
self.addEventListener("activate", event => event.waitUntil((async () => { for (const key of await caches.keys()) if (key !== CACHE) await caches.delete(key); await self.clients.claim(); })()));
self.addEventListener("fetch", event => { if (event.request.method !== "GET") return; event.respondWith(caches.match(event.request).then(cached => cached || fetch(event.request).then(response => { const copy = response.clone(); caches.open(CACHE).then(cache => cache.put(event.request, copy)); return response; }).catch(() => caches.match("/")))); });`;
      return new Response(sw, {
        headers: {
          "content-type": "application/javascript; charset=utf-8",
          "cache-control": "no-cache",
          "service-worker-allowed": "/"
        }
      });
    }

    return env.ASSETS.fetch(request);
  }
};
