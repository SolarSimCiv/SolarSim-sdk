/**
 * Cloudflare Worker for docs.solarsim.fun — SolarSim Modding SDK Documentation.
 * Serves Workers Static Assets with security headers and a live JSON search index.
 */
import { DOC_SECTIONS } from "../public/docs-data.js";

const SECURITY_HEADERS = {
  "X-Content-Type-Options": "nosniff",
  "X-Frame-Options": "DENY",
  "Referrer-Policy": "strict-origin-when-cross-origin",
  "Content-Security-Policy":
    "default-src 'self'; style-src 'self' 'unsafe-inline'; script-src 'self'; img-src 'self' data: https:; connect-src 'self' https://mods.solarsim.fun;",
};

function withSecurityHeaders(response) {
  const headers = new Headers(response.headers);
  for (const [k, v] of Object.entries(SECURITY_HEADERS)) {
    if (!headers.has(k)) headers.set(k, v);
  }
  return new Response(response.body, {
    status: response.status,
    statusText: response.statusText,
    headers,
  });
}

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    if (request.method !== "GET" && request.method !== "HEAD") {
      return withSecurityHeaders(
        new Response(JSON.stringify({ error: "Method not allowed" }), {
          status: 405,
          headers: { "Content-Type": "application/json" },
        })
      );
    }

    if (url.pathname === "/api/health") {
      return withSecurityHeaders(
        new Response(JSON.stringify({ ok: true, service: "docs.solarsim.fun" }), {
          headers: { "Content-Type": "application/json" },
        })
      );
    }

    if (url.pathname === "/api/search-index.json") {
      const index = DOC_SECTIONS.map((s) => ({
        id: s.id,
        group: s.group,
        title: s.title,
        summary: s.summary,
        snippet: s.body.replace(/<[^>]+>/g, " ").replace(/\s+/g, " ").trim().slice(0, 320),
      }));
      return withSecurityHeaders(
        new Response(JSON.stringify({ sections: index }), {
          headers: {
            "Content-Type": "application/json",
            "Cache-Control": "public, max-age=300",
          },
        })
      );
    }

    if (env && env.ASSETS) {
      const assetRes = await env.ASSETS.fetch(request);
      return withSecurityHeaders(assetRes);
    }

    return withSecurityHeaders(
      new Response(JSON.stringify({ error: "Static assets binding unavailable" }), {
        status: 500,
        headers: { "Content-Type": "application/json" },
      })
    );
  },
};
