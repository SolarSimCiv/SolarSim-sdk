/**
 * Pluto self-hosted Node 22+ HTTP server for mods.solarsim.fun.
 * Uses built-in node:sqlite (DatabaseSync) as a drop-in D1 shim and disk storage as a drop-in R2 shim,
 * delegating 100% of API logic directly to src/worker.js (zero duplicated code!).
 */
import http from "node:http";
import fs from "node:fs";
import path from "node:path";
import { DatabaseSync } from "node:sqlite";
import { fileURLToPath } from "node:url";
import worker from "./worker.js";
import { createModChecker } from "./mod-check.mjs";

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const ROOT_DIR = path.join(__dirname, "..");
const PUBLIC_DIR = path.join(ROOT_DIR, "public");
const SCHEMA_FILE = path.join(ROOT_DIR, "migrations", "0001_initial.sql");

function loadEnvFile(filePath) {
  if (!fs.existsSync(filePath)) return;
  for (const rawLine of fs.readFileSync(filePath, "utf8").split(/\r?\n/)) {
    const line = rawLine.trim();
    if (!line || line.startsWith("#")) continue;
    const eq = line.indexOf("=");
    if (eq <= 0) continue;
    const key = line.slice(0, eq).trim();
    let val = line.slice(eq + 1).trim();
    if ((val.startsWith('"') && val.endsWith('"')) || (val.startsWith("'") && val.endsWith("'"))) {
      val = val.slice(1, -1);
    }
    if (!(key in process.env)) process.env[key] = val;
  }
}

loadEnvFile(path.join(ROOT_DIR, ".env"));

/** The release players get by default: the CDN's "latest" link points at releases/<version>. Read at most once a minute. */
function currentReleaseReader(link) {
  let value = "", readAt = 0;
  return () => {
    if (Date.now() - readAt > 60_000) {
      readAt = Date.now();
      try { value = path.basename(fs.readlinkSync(link)); } catch { /* no CDN here: keep the last one, else the built-in default */ }
    }
    return value;
  };
}

const MIME = {
  ".html": "text/html; charset=utf-8",
  ".css": "text/css; charset=utf-8",
  ".js": "application/javascript; charset=utf-8",
  ".json": "application/json; charset=utf-8",
  ".svg": "image/svg+xml",
  ".png": "image/png",
  ".webp": "image/webp",
  ".ico": "image/x-icon",
  ".ttf": "font/ttf",
  ".woff2": "font/woff2",
};

function createD1Shim(sqlite) {
  return {
    prepare(sql) {
      let params = [];
      return {
        bind(...args) { params = args; return this; },
        async first() { return sqlite.prepare(sql).get(...params) ?? null; },
        async all() { return { results: sqlite.prepare(sql).all(...params) }; },
        async run() {
          const info = sqlite.prepare(sql).run(...params);
          return { success: true, meta: { changes: info.changes } };
        },
      };
    },
  };
}

function createR2DiskShim(artifactsDir) {
  fs.mkdirSync(artifactsDir, { recursive: true });
  const resolveSafe = (key) => {
    const clean = String(key).replace(/\\/g, "/");
    if (clean.includes("..") || clean.startsWith("/")) throw new Error("Invalid storage key");
    const full = path.resolve(artifactsDir, clean);
    if (!full.startsWith(path.resolve(artifactsDir))) throw new Error("Path escape blocked");
    return full;
  };
  return {
    async put(key, bytes) {
      const full = resolveSafe(key);
      fs.mkdirSync(path.dirname(full), { recursive: true });
      fs.writeFileSync(full, Buffer.from(bytes));
    },
    async get(key) {
      const full = resolveSafe(key);
      if (!fs.existsSync(full)) return null;
      return { body: fs.readFileSync(full) };
    },
    async delete(key) {
      const full = resolveSafe(key);
      if (fs.existsSync(full)) fs.unlinkSync(full);
    },
  };
}

export function createModsPlutoApp({
  dataDir = process.env.DATA_DIR || (process.env.NODE_ENV === "production" ? "/mnt/plex/solarsim-mods" : path.join(ROOT_DIR, "data")),
  dbFile = process.env.DB_FILE || null,
  artifactsDir = process.env.ARTIFACTS_DIR || null,
  publicBaseUrl = process.env.PUBLIC_BASE_URL || "https://mods.solarsim.fun",
  accountsUrl = process.env.ACCOUNTS_URL || "https://accounts.notaglitch.net",
  accountsInternalUrl = process.env.ACCOUNTS_INTERNAL_URL || null,
  currentGameVersion = process.env.CURRENT_GAME_VERSION || "",
  cdnLatestLink = process.env.CDN_LATEST_LINK || "/srv/solarsim-cdn/latest",
  nagClientId = process.env.NAG_CLIENT_ID || "solarsim-mods",
  nagClientSecret = process.env.NAG_CLIENT_SECRET || "",
  sessionDays = Number(process.env.SESSION_DAYS || 30),
  checkMod = createModChecker({ jar: process.env.MOD_CHECK_JAR || path.join(ROOT_DIR, "checker", "mod-check.jar"), java: process.env.JAVA_BIN || "java" }),
  nagRefreshMs = process.env.NAG_REFRESH_MS ? Number(process.env.NAG_REFRESH_MS) : undefined,
} = {}) {
  const resolvedDbFile = dbFile || path.join(dataDir, "mods.db");
  const resolvedArtifactsDir = artifactsDir || path.join(dataDir, "artifacts");
  fs.mkdirSync(path.dirname(resolvedDbFile), { recursive: true });
  fs.mkdirSync(resolvedArtifactsDir, { recursive: true });
  const sqlite = new DatabaseSync(resolvedDbFile);
  sqlite.exec("PRAGMA journal_mode = WAL; PRAGMA foreign_keys = ON;");
  sqlite.exec(fs.readFileSync(SCHEMA_FILE, "utf8"));
  // Safe migration for pre-v2 SQLite files lacking platforms_json
  for (const tbl of ["mods", "mod_versions"]) {
    const cols = sqlite.prepare(`PRAGMA table_info(${tbl})`).all();
    if (!cols.some((c) => c.name === "platforms_json")) {
      sqlite.exec(`ALTER TABLE ${tbl} ADD COLUMN platforms_json TEXT NOT NULL DEFAULT '["android","desktop","server"]'`);
    }
  }
  const modCols = sqlite.prepare("PRAGMA table_info(mods)").all();
  if (!modCols.some(c => c.name === "project_meta_json")) {
    sqlite.exec("ALTER TABLE mods ADD COLUMN project_meta_json TEXT NOT NULL DEFAULT '{}'");
  }
  const sessionCols = sqlite.prepare("PRAGMA table_info(sessions)").all();
  if (!sessionCols.some((c) => c.name === "profile_json")) {
    sqlite.exec("ALTER TABLE sessions ADD COLUMN profile_json TEXT");
  }

  sqlite.exec(fs.readFileSync(path.join(ROOT_DIR, "migrations", "0005_mod_gallery.sql"), "utf8"));
  if (!modCols.some((c) => c.name === "official")) {
    sqlite.exec("BEGIN;" + fs.readFileSync(path.join(ROOT_DIR, "migrations", "0006_official_and_sources.sql"), "utf8") + "COMMIT;");
  }
  if (!sqlite.prepare("PRAGMA table_info(mod_gallery)").all().some((c) => c.name === "featured")) {
    sqlite.exec(fs.readFileSync(path.join(ROOT_DIR, "migrations", "0007_gallery_featured.sql"), "utf8"));
  }
  const readCurrentRelease = currentReleaseReader(cdnLatestLink);
  const env = {
    get CURRENT_GAME_VERSION() { return currentGameVersion || readCurrentRelease(); },
    DB: createD1Shim(sqlite),
    MODS_BUCKET: createR2DiskShim(resolvedArtifactsDir),
    CHECK_MOD: checkMod,
    PUBLIC_BASE_URL: publicBaseUrl.replace(/\/+$/, ""),
    ACCOUNTS_URL: accountsUrl.replace(/\/+$/, ""),
    ACCOUNTS_INTERNAL_URL: (accountsInternalUrl || accountsUrl).replace(/\/+$/, ""),
    NAG_CLIENT_ID: nagClientId,
    NAG_CLIENT_SECRET: nagClientSecret,
    SESSION_DAYS: sessionDays,
    ...(nagRefreshMs !== undefined ? { NAG_REFRESH_MS: nagRefreshMs } : {}),
    ASSETS: {
      async fetch(req) {
        const u = new URL(req.url);
        let rel = decodeURIComponent(u.pathname);
        if (rel === "/") rel = "/index.html";
        const filePath = path.resolve(PUBLIC_DIR, "." + rel);
        if (!filePath.startsWith(PUBLIC_DIR) || !fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
          const index = path.join(PUBLIC_DIR, "index.html");
          return new Response(fs.readFileSync(index), {
            headers: { "Content-Type": "text/html; charset=utf-8", "Cache-Control": "no-cache" },
          });
        }
        const ext = path.extname(filePath).toLowerCase();
        const cacheControl = (ext === ".html" || ext === ".css" || ext === ".js") ? "no-cache" : "public, max-age=86400";
        return new Response(fs.readFileSync(filePath), {
          headers: { "Content-Type": MIME[ext] || "application/octet-stream", "Cache-Control": cacheControl },
        });
      },
    },
  };

  const server = http.createServer(async (req, res) => {
    try {
      const proto = req.headers["x-forwarded-proto"] || "http";
      const host = req.headers.host || "127.0.0.1";
      const fullUrl = `${proto}://${host}${req.url}`;
      const hasBody = req.method !== "GET" && req.method !== "HEAD" && req.method !== "OPTIONS";
      const chunks = [];
      if (hasBody) {
        let length=0;
        const galleryUpload=req.method==="POST" && /^\/v1\/mods\/[^/]+\/gallery(?:\?|$)/.test(req.url);
        const sourceUpload=req.method==="POST" && /^\/v1\/mods\/[^/]+\/versions\/[^/]+\/source(?:\?|$)/.test(req.url);
        for await (const chunk of req) {
          length+=chunk.length;
          if(galleryUpload && length>8388608){res.writeHead(413,{"Content-Type":"application/json"});res.end(JSON.stringify({error:"Screenshot exceeds 8 MB"}));return}
          if(sourceUpload && length>33554432){res.writeHead(413,{"Content-Type":"application/json"});res.end(JSON.stringify({error:"Source code exceeds 32 MB"}));return}
          chunks.push(chunk);
        }
      }
      const webReq = new Request(fullUrl, {
        method: req.method,
        headers: req.headers,
        body: hasBody ? Buffer.concat(chunks) : undefined,
      });
      const pending = [];
      const ctx = { waitUntil: (p) => pending.push(p) };
      const webRes = await worker.fetch(webReq, env, ctx);
      if (pending.length) await Promise.allSettled(pending);
      const outHeaders = {};
      for (const [k, v] of webRes.headers.entries()) {
        if (k.toLowerCase() === "set-cookie") continue;
        outHeaders[k] = v;
      }
      const setCookies = typeof webRes.headers.getSetCookie === "function"
        ? webRes.headers.getSetCookie()
        : (webRes.headers.get("set-cookie") ? [webRes.headers.get("set-cookie")] : []);
      if (setCookies.length) outHeaders["set-cookie"] = setCookies;
      res.writeHead(webRes.status, outHeaders);
      if (req.method === "HEAD") return res.end();
      res.end(Buffer.from(await webRes.arrayBuffer()));
    } catch (e) {
      res.writeHead(500, { "Content-Type": "application/json" });
      res.end(JSON.stringify({ error: e?.message || "Internal error" }));
    }
  });

  return { server, sqlite, env };
}

const __selfPath = fileURLToPath(import.meta.url);
const __isMain = process.argv[1] === __selfPath
  || (process.env.pm_exec_path && path.resolve(process.env.pm_exec_path) === __selfPath);
if (__isMain) {
  const port = Number(process.env.PORT || 3011);
  const { server } = createModsPlutoApp();
  server.listen(port, "127.0.0.1", () => console.log(`[solarsim-mods] listening on http://127.0.0.1:${port}`));
}
