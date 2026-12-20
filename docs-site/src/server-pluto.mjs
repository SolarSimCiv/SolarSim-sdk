/**
 * Pluto self-hosted Node 22+ HTTP server for docs.solarsim.fun.
 * Serves public/ static assets and delegates /api/* directly to src/worker.js.
 */
import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";
import worker from "./worker.js";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const PUBLIC_DIR = path.join(__dirname, "..", "public");
const PORT = Number(process.env.PORT || 3008);

const MIME = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".png": "image/png",
  ".ico": "image/x-icon",
};

const env = {
  ASSETS: {
    async fetch(req) {
      const u = new URL(req.url);
      let rel = decodeURIComponent(u.pathname);
      if (rel === "/") rel = "/index.html";
      const filePath = path.resolve(PUBLIC_DIR, "." + rel);
      if (!filePath.startsWith(PUBLIC_DIR) || !fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
        const index = path.join(PUBLIC_DIR, "index.html");
        return new Response(fs.readFileSync(index), { headers: { "Content-Type": "text/html; charset=utf-8" } });
      }
      const ext = path.extname(filePath).toLowerCase();
      return new Response(fs.readFileSync(filePath), {
        headers: { "Content-Type": MIME[ext] || "application/octet-stream" },
      });
    },
  },
};

export function createDocsServer() {
  return http.createServer(async (req, res) => {
    try {
      const proto = req.headers["x-forwarded-proto"] || "http";
      const host = req.headers.host || `127.0.0.1:${PORT}`;
      const webReq = new Request(`${proto}://${host}${req.url}`, { method: req.method, headers: req.headers });
      const webRes = await worker.fetch(webReq, env);
      res.writeHead(webRes.status, Object.fromEntries(webRes.headers.entries()));
      if (req.method === "HEAD") return res.end();
      const buf = Buffer.from(await webRes.arrayBuffer());
      res.end(buf);
    } catch (e) {
      res.writeHead(500, { "Content-Type": "application/json" });
      res.end(JSON.stringify({ error: e?.message || "Internal error" }));
    }
  });
}

if (process.argv[1] === fileURLToPath(import.meta.url)) {
  const srv = createDocsServer();
  srv.listen(PORT, "127.0.0.1", () => console.log(`[solarsim-docs] listening on http://127.0.0.1:${PORT}`));
}
