/**
 * Cloudflare Worker for mods.solarsim.fun — SolarSim Mods Platform (D1 + R2 + Static Assets).
 *
 * Exposes:
 *   - Native SolarSim REST API (/v1/*)
 *   - Modrinth v2-compatible API (/v2/*) for launchers & CubeCoders AMP Store (Beta)
 *   - CubeCoders AMP Store (Beta) manifest (/amp/store.json)
 *   - Not a Glitch OAuth (/auth/nag/*) & scoped Bearer API tokens (/v1/tokens)
 */
import { cleanGameVersion, compareGameVersions, newestGameVersion, parseGameVersion, runsOn } from "./game-versions.js";
import { zipProblem } from "./zip-check.js";

const MAX_UPLOAD_BYTES = 64 * 1024 * 1024; // 64 MB max .ssmod / .jar
const MAX_SOURCE_BYTES = 32 * 1024 * 1024; // the optional source code of a release
const SLUG_RE = /^[a-z][a-z0-9_.-]{1,47}$/;
const VALID_SIDES = new Set(["universal", "server", "client"]);
const VALID_PLATFORMS = new Set(["android", "desktop", "server", "ios", "tvos", "xbox", "vita", "wii"]);
const DEFAULT_GAME_VERSION = "0.8.8c8.6";
const SESSION_COOKIE = "ss_mods_session";
const FLOW_COOKIE = "ss_mods_nag_flow";
const FLOW_TTL_MS = 10 * 60 * 1000;

function bytesToBase64Url(bytes) {
  let bin = "";
  for (let i = 0; i < bytes.length; i++) bin += String.fromCharCode(bytes[i]);
  return btoa(bin).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function randomBase64Url(len) {
  const bytes = new Uint8Array(len);
  crypto.getRandomValues(bytes);
  return bytesToBase64Url(bytes);
}

async function sha256Base64Url(text) {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return bytesToBase64Url(new Uint8Array(digest));
}

function parseCookies(request) {
  const map = new Map();
  const header = request.headers.get("Cookie") || "";
  for (const part of header.split(";")) {
    const eq = part.indexOf("=");
    if (eq <= 0) continue;
    const k = part.slice(0, eq).trim();
    const v = part.slice(eq + 1).trim();
    try {
      map.set(k, decodeURIComponent(v));
    } catch {
      map.set(k, v);
    }
  }
  return map;
}

function buildCookie(name, value, { maxAge, secure }) {
  const parts = [`${name}=${encodeURIComponent(value)}`, "HttpOnly", "SameSite=Lax", "Path=/", `Max-Age=${Math.max(0, Math.floor(maxAge))}`];
  if (secure) parts.push("Secure");
  return parts.join("; ");
}

function safeReturnTo(raw) {
  if (typeof raw === "string" && raw.startsWith("/") && !raw.startsWith("//") && !raw.includes("\\") && raw.length < 1024) {
    return raw;
  }
  return "/";
}

function nagUrls(env, baseUrl) {
  const accountsUrl = String(env?.ACCOUNTS_URL || "https://accounts.notaglitch.net").replace(/\/+$/, "");
  const accountsInternalUrl = String(env?.ACCOUNTS_INTERNAL_URL || accountsUrl).replace(/\/+$/, "");
  const clientId = String(env?.NAG_CLIENT_ID || "solarsim-mods");
  const clientSecret = String(env?.NAG_CLIENT_SECRET || "");
  const isSecure = String(baseUrl).startsWith("https://");
  return { accountsUrl, accountsInternalUrl, clientId, clientSecret, isSecure, callback: `${baseUrl}/auth/nag/callback` };
}

async function nagTokenCall(env, baseUrl, params, endpoint = "token") {
  const { accountsInternalUrl, clientId, clientSecret } = nagUrls(env, baseUrl);
  const basic = "Basic " + btoa(`${encodeURIComponent(clientId)}:${encodeURIComponent(clientSecret)}`);
  const r = await fetch(`${accountsInternalUrl}/oauth/${endpoint}`, {
    method: "POST",
    headers: {
      Authorization: basic,
      "Content-Type": "application/x-www-form-urlencoded",
      Accept: "application/json",
    },
    body: new URLSearchParams(params).toString(),
    signal: AbortSignal.timeout(8000),
  });
  const body = await r.json().catch(() => ({}));
  return { ok: r.ok, status: r.status, body };
}

function redirect(location, cookies = []) {
  const headers = new Headers({ Location: location, "Cache-Control": "no-store", ...BASE_HEADERS });
  for (const c of cookies) headers.append("Set-Cookie", c);
  return new Response(null, { status: 302, headers });
}

const BASE_HEADERS = {
  "X-Content-Type-Options": "nosniff",
  "Referrer-Policy": "strict-origin-when-cross-origin",
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET,POST,PATCH,DELETE,OPTIONS",
  "Access-Control-Allow-Headers": "Authorization,Content-Type,X-SolarSim-Version,X-SolarSim-Api-Version,X-SolarSim-Game-Version,X-SolarSim-Platforms,X-SolarSim-Filename,X-SolarSim-Signed,X-SolarSim-Signer-Fingerprint,X-SolarSim-Signer-Label,X-SolarSim-Changelog,X-SolarSim-Caption",
};

function defaultPlatformsForSide(side) {
  if (side === "server") return ["server"];
  if (side === "client") return ["android", "desktop"];
  return ["android", "desktop", "server"];
}

function normalizePlatforms(input, side = "universal") {
  let raw = input;
  if (typeof raw === "string") {
    raw = raw.split(",").map((s) => s.trim()).filter(Boolean);
  }
  if (!Array.isArray(raw) || raw.length === 0) {
    return defaultPlatformsForSide(side);
  }
  const seen = new Set();
  for (const item of raw) {
    const p = String(item || "").trim().toLowerCase();
    if (!VALID_PLATFORMS.has(p)) return null;
    seen.add(p);
  }
  return [...seen];
}

function json(data, status = 200, extraHeaders = {}) {
  return new Response(JSON.stringify(data), {
    status,
    headers: { "Content-Type": "application/json", "Vary": "X-SolarSim-Game-Version", ...BASE_HEADERS, ...extraHeaders },
  });
}

function err(message, status = 400) {
  return json({ error: message }, status);
}

async function shaHex(algorithm, bytes) {
  const digest = await crypto.subtle.digest(algorithm, bytes);
  return [...new Uint8Array(digest)].map((b) => b.toString(16).padStart(2, "0")).join("");
}

function timingSafeEqualHex(a, b) {
  if (typeof a !== "string" || typeof b !== "string" || a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  return diff === 0;
}

function parseJsonSafe(raw, fallback) {
  try {
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function sidesToModrinth(side) {
  if (side === "server") return { client_side: "unsupported", server_side: "required" };
  if (side === "client") return { client_side: "required", server_side: "unsupported" };
  return { client_side: "required", server_side: "required" };
}

function formatModV1(row, latestVersion = null) {
  return {
    id: row.id,
    slug: row.slug,
    name: row.name,
    summary: row.summary,
    description: row.description_md,
    side: row.side,
    platforms: parseJsonSafe(row.platforms_json, defaultPlatformsForSide(row.side)),
    categories: parseJsonSafe(row.categories_json, []),
    projectMeta: parseJsonSafe(row.project_meta_json, {}),
    iconUrl: row.icon_key ? `/v1/mods/${encodeURIComponent(row.slug)}/icon?v=${row.updated_at}` : null,
    authorId: row.author_id,
    author: row.author_name,
    license: row.license,
    sourceUrl: row.source_url,
    downloads: Number(row.downloads || 0),
    featured: Boolean(row.featured),
    official: Number(row.official) === 1,
    createdAt: row.created_at,
    updatedAt: row.updated_at,
    latestVersion: latestVersion ? formatVersionV1(latestVersion, row.slug) : null,
  };
}

function formatVersionV1(v, slug) {
  return {
    id: v.id,
    modId: v.mod_id,
    slug,
    version: v.version,
    apiVersion: v.api_version,
    gameVersions: parseJsonSafe(v.game_versions_json, [DEFAULT_GAME_VERSION]),
    platforms: parseJsonSafe(v.platforms_json, ["android", "desktop", "server"]),
    changelog: v.changelog_md,
    fileName: v.file_name,
    fileSize: Number(v.file_size || 0),
    sha256: v.sha256,
    sha512: v.sha512 || "",
    signed: Boolean(v.signed),
    signerFingerprint: v.signer_fingerprint || null,
    signerLabel: v.signer_label || null,
    sandboxVerified: Boolean(v.sandbox_verified),
    dependencies: parseJsonSafe(v.dependencies_json, []),
    downloads: Number(v.downloads || 0),
    downloadUrl: `/v1/versions/${v.id}/download`,
    createdAt: v.created_at,
  };
}

/**
 * The same, with the release's optional source code under a key of its own. Only for the lists people look at: the
 * answers games install from (search and a mod's latestVersion) leave it out.
 */
async function formatReleases(env, versions, slug) {
  const out = [];
  for (const v of versions) out.push({ ...formatVersionV1(v, slug), sourceCode: formatSource(await sourceOf(env, v.id)) });
  return out;
}

const sourceOf = (env, versionId) =>
  env.DB.prepare("SELECT * FROM mod_version_files WHERE version_id = ? AND kind = 'source'").bind(versionId).first();

function formatSource(f) {
  return f ? { name: f.name, size: Number(f.file_size), sha256: f.sha256, url: `/v1/versions/${f.version_id}/source` } : null;
}

async function deleteExtraFiles(env, versionId) {
  const files = await env.DB.prepare("SELECT r2_key FROM mod_version_files WHERE version_id = ?").bind(versionId).all();
  for (const f of files.results || []) await env.MODS_BUCKET.delete(f.r2_key);
  await env.DB.prepare("DELETE FROM mod_version_files WHERE version_id = ?").bind(versionId).run();
}

/** Tags are shown beside the "Official add-on" badge, so they can't say the same. */
const claimsOfficial = (tags) => Array.isArray(tags) && tags.some((t) => /\bofficial\b/i.test(String(t)));
const OFFICIAL_TAG = "Tags can't say a mod is official. Only the site's staff can mark official add-ons.";

/** The game version players get by default. The pluto server reads it from the CDN. */
function currentGameVersion(env) {
  const v = cleanGameVersion(env.CURRENT_GAME_VERSION);
  return parseGameVersion(v) ? v : DEFAULT_GAME_VERSION;
}

/**
 * The game version a request is for, from ?gameVersion= or the X-SolarSim-Game-Version header.
 * Games up to 0.8.8c8.7-snapshot2 send neither, so they are treated as the current release: a mod made for
 * something newer must not reach them. "any" turns the check off.
 */
function requestedGameVersion(request, url, env) {
  const raw = cleanGameVersion(url.searchParams.get("gameVersion") || request.headers.get("X-SolarSim-Game-Version"));
  if (/^(any|all)$/i.test(raw)) return { version: null, explicit: false };
  return raw ? { version: raw, explicit: true } : { version: currentGameVersion(env), explicit: false };
}

/** Newest first, only the releases that run on `game` (null = every release). */
async function listVersions(env, modId, game = null) {
  const rows = await env.DB.prepare("SELECT * FROM mod_versions WHERE mod_id = ? ORDER BY created_at DESC").bind(modId).all();
  const all = rows.results || [];
  return game ? all.filter((v) => runsOn(parseJsonSafe(v.game_versions_json, [DEFAULT_GAME_VERSION]), game)) : all;
}

/**
 * The release to offer for `game`: of those that run on it, the one made for the newest game version, then the
 * newest upload. So a late fix for an old game version doesn't replace the newer release on newer games.
 */
async function latestFor(env, modId, game = null) {
  const list = await listVersions(env, modId, game);
  if (!game) return list[0] || null;
  const madeFor = (v) => newestGameVersion(parseJsonSafe(v.game_versions_json, [DEFAULT_GAME_VERSION]));
  return list.reduce((best, v) => (best && !(compareGameVersions(madeFor(v), madeFor(best)) > 0) ? best : v), null);
}

function formatModV2(row, versions = [], baseUrl = "https://mods.solarsim.fun", latest = versions[0] || null) {
  const { client_side, server_side } = sidesToModrinth(row.side);
  const categories = parseJsonSafe(row.categories_json, []);
  return {
    id: row.id,
    project_id: row.id,
    slug: row.slug,
    project_type: "mod",
    title: row.name,
    description: row.summary,
    body: row.description_md,
    author: row.author_name,
    categories,
    display_categories: categories,
    loaders: ["solarsim"],
    platforms: parseJsonSafe(row.platforms_json, defaultPlatformsForSide(row.side)),
    versions: versions.map((v) => v.id),
    game_versions: latest ? parseJsonSafe(latest.game_versions_json, [DEFAULT_GAME_VERSION]) : [DEFAULT_GAME_VERSION],
    downloads: Number(row.downloads || 0),
    followers: 0,
    status: row.status || "approved",
    client_side,
    server_side,
    icon_url: row.icon_key ? `${baseUrl}/v1/mods/${encodeURIComponent(row.slug)}/icon?v=${row.updated_at}` : null,
    source_url: row.source_url || null,
    license: { id: row.license || "MIT", name: row.license || "MIT", url: null },
    published: new Date(row.created_at).toISOString(),
    updated: new Date(row.updated_at).toISOString(),
    date_created: new Date(row.created_at).toISOString(),
    date_modified: new Date(row.updated_at).toISOString(),
    latest_version: latest ? latest.id : null,
    download_url: latest ? `${baseUrl}/v1/versions/${latest.id}/download` : null,
  };
}

function formatVersionV2(v, baseUrl = "https://mods.solarsim.fun") {
  return {
    id: v.id,
    project_id: v.mod_id,
    name: `${v.version}`,
    version_number: v.version,
    changelog: v.changelog_md || "",
    dependencies: parseJsonSafe(v.dependencies_json, []),
    game_versions: parseJsonSafe(v.game_versions_json, [DEFAULT_GAME_VERSION]),
    platforms: parseJsonSafe(v.platforms_json, ["android", "desktop", "server"]),
    version_type: "release",
    loaders: ["solarsim"],
    featured: false,
    status: "listed",
    date_published: new Date(v.created_at).toISOString(),
    downloads: Number(v.downloads || 0),
    files: [
      {
        hashes: {
          sha256: v.sha256,
          sha512: v.sha512 || "",
        },
        url: `${baseUrl}/v1/versions/${v.id}/download`,
        filename: v.file_name,
        primary: true,
        size: Number(v.file_size || 0),
        file_type: null,
      },
    ],
  };
}

function normalizeNagProfile(u, fallback = {}) {
  const id = String(u?.id || u?.sub || fallback.id || fallback.userId || "");
  const username = String(u?.username || u?.displayName || u?.name || fallback.username || id).slice(0, 80);
  const rawAvatar = u?.avatarUrl ?? u?.avatar ?? fallback.avatarUrl ?? fallback.avatar_url ?? null;
  const avatarUrl = rawAvatar ? String(rawAvatar).slice(0, 400) : null;
  const isStaff = Boolean(u?.isStaff ?? fallback.isStaff ?? false);
  const isOwner = Boolean(u?.isOwner ?? fallback.isOwner ?? false);
  const staffTitle = (u?.staffTitle ?? fallback.staffTitle ?? null) || null;
  const staffColor = (u?.staffColor ?? fallback.staffColor ?? null) || null;
  return { id, sub: id, username, avatarUrl, isStaff, isOwner, staffTitle, staffColor };
}

async function authenticate(request, env, baseUrl = "https://mods.solarsim.fun", { allowBearer = true, reportExpired = false, fresh = false } = {}) {
  if (allowBearer) {
    const auth = request.headers.get("Authorization") || "";
    if (auth.startsWith("Bearer ")) {
      const raw = auth.slice(7).trim();
      if (!raw) return null;
      const tokenHash = await shaHex("SHA-256", new TextEncoder().encode(raw));
      const row = await env.DB.prepare(
        `SELECT t.id, t.user_id, t.token_hash, t.scopes_json, u.username, u.avatar_url
         FROM api_tokens t JOIN users u ON u.id = t.user_id
         WHERE t.token_hash = ? AND t.revoked_at IS NULL`
      )
        .bind(tokenHash)
        .first();
      if (!row || !timingSafeEqualHex(row.token_hash, tokenHash)) return null;
      return {
        userId: row.user_id,
        username: row.username,
        avatarUrl: row.avatar_url,
        tokenId: row.id,
        scopes: parseJsonSafe(row.scopes_json, []),
        authMethod: "token",
      };
    }
  }

  const cookies = parseCookies(request);
  const rawSession = cookies.get(SESSION_COOKIE);
  if (!rawSession) return null;
  const sessionHash = await shaHex("SHA-256", new TextEncoder().encode(rawSession));
  const now = Date.now();
  const s = await env.DB.prepare(
    `SELECT s.token_hash, s.user_id, s.profile_json, s.access_token, s.refresh_token, s.access_expires, s.refreshed_at, s.expires_at,
            u.username, u.avatar_url
     FROM sessions s JOIN users u ON u.id = s.user_id
     WHERE s.token_hash = ?`
  )
    .bind(sessionHash)
    .first();
  if (!s) return null;
  if (Number(s.expires_at) <= now) {
    await env.DB.prepare("DELETE FROM sessions WHERE token_hash = ?").bind(sessionHash).run();
    return reportExpired ? { expired: true } : null;
  }

  const fallbackProfile = normalizeNagProfile(
    parseJsonSafe(s.profile_json, null),
    { id: s.user_id, username: s.username, avatarUrl: s.avatar_url || null }
  );

  const refreshAfter = fresh ? 0 : Number(env?.NAG_REFRESH_MS ?? 2 * 60 * 1000);
  const { accountsInternalUrl, clientSecret } = nagUrls(env, baseUrl);
  if (clientSecret && (!s.profile_json || now - Number(s.refreshed_at) >= refreshAfter)) {
    try {
      let access = s.access_token;
      let refreshToken = s.refresh_token;
      let expiresIn = Math.max(0, (Number(s.access_expires) - now) / 1000);
      let info = null;
      if (Number(s.access_expires) - now > 15000 && access) {
        const r = await fetch(`${accountsInternalUrl}/oauth/userinfo`, {
          headers: { Authorization: `Bearer ${access}` },
          signal: AbortSignal.timeout(8000),
        });
        if (r.ok) info = await r.json();
        else if (r.status !== 401) throw new Error(`userinfo ${r.status}`);
      }
      if (!info && refreshToken) {
        const t = await nagTokenCall(env, baseUrl, { grant_type: "refresh_token", refresh_token: refreshToken });
        if (!t.ok) {
          if (t.status === 400 || t.status === 401) {
            await env.DB.prepare("DELETE FROM sessions WHERE token_hash = ?").bind(sessionHash).run();
            return reportExpired ? { expired: true } : null;
          }
          throw new Error(`refresh ${t.status}`);
        }
        access = t.body.access_token;
        refreshToken = t.body.refresh_token || refreshToken;
        expiresIn = Number(t.body.expires_in) || 900;
        info = t.body.user || null;
      }
      if (info) {
        const nextProfile = normalizeNagProfile(info, fallbackProfile);
        await env.DB.prepare("UPDATE users SET username = ?, avatar_url = ? WHERE id = ?")
          .bind(nextProfile.username, nextProfile.avatarUrl || "", s.user_id)
          .run();
        await env.DB.prepare(
          "UPDATE sessions SET profile_json = ?, access_token = ?, refresh_token = ?, access_expires = ?, refreshed_at = ? WHERE token_hash = ?"
        )
          .bind(JSON.stringify(nextProfile), access, refreshToken || null, now + expiresIn * 1000, now, sessionHash)
          .run();
        return {
          userId: s.user_id,
          username: nextProfile.username,
          avatarUrl: nextProfile.avatarUrl || "",
          profile: nextProfile,
          scopes: ["publish", "delete"],
          authMethod: "session",
          fresh: true, // Accounts just confirmed this profile
        };
      }
    } catch {
      // Accounts unreachable: keep showing cached signed-in profile until next retry.
    }
  }

  return {
    userId: s.user_id,
    username: fallbackProfile.username,
    avatarUrl: fallbackProfile.avatarUrl || "",
    profile: fallbackProfile,
    scopes: ["publish", "delete"],
    authMethod: "session",
  };
}

/** `gameVersion` picks each mod's release; with `onlyCompatible`, mods that have none for it are left out. */
async function searchMods(env, { q, side, platform, category, gameVersion = null, onlyCompatible = false, official = null, sort, limit, offset }) {
  const conditions = ["m.status = 'published'"];
  const params = [];
  if (q) {
    conditions.push("(LOWER(m.name) LIKE ? OR LOWER(m.summary) LIKE ? OR LOWER(m.slug) LIKE ?)");
    const like = `%${q.toLowerCase()}%`;
    params.push(like, like, like);
  }
  if (side && VALID_SIDES.has(side)) {
    conditions.push("m.side = ?");
    params.push(side);
  }
  if (platform && VALID_PLATFORMS.has(platform)) {
    conditions.push("LOWER(m.platforms_json) LIKE ?");
    params.push(`%"${platform}"%`);
  }
  if (category) {
    conditions.push("LOWER(m.categories_json) LIKE ?");
    params.push(`%"${category.toLowerCase()}"%`);
  }
  if (official !== null) conditions.push(`m.official = ${official ? 1 : 0}`);
  const order =
    sort === "updated" ? "m.updated_at DESC"
    : sort === "newest" ? "m.created_at DESC"
    : sort === "name" ? "m.name ASC"
    : "m.downloads DESC, m.updated_at DESC";

  const where = conditions.join(" AND ");
  if (onlyCompatible) {
    // Version order can't be expressed in SQL, so these are matched here and then paged.
    const rows = await env.DB.prepare(`SELECT m.* FROM mods m WHERE ${where} ORDER BY ${order}`).bind(...params).all();
    const latestMap = new Map(), matching = [];
    for (const m of rows.results || []) {
      const v = await latestFor(env, m.id, gameVersion);
      if (v) { latestMap.set(m.id, v); matching.push(m); }
    }
    return { total: matching.length, items: matching.slice(offset, offset + limit), latestMap };
  }
  const countRow = await env.DB.prepare(`SELECT COUNT(*) AS n FROM mods m WHERE ${where}`).bind(...params).first();
  const rows = await env.DB.prepare(
    `SELECT m.* FROM mods m WHERE ${where} ORDER BY ${order} LIMIT ? OFFSET ?`
  )
    .bind(...params, limit, offset)
    .all();

  const items = rows.results || [];
  const latestMap = new Map();
  for (const m of items) {
    const v = await latestFor(env, m.id, gameVersion);
    if (v) latestMap.set(m.id, v);
  }
  return { total: Number(countRow?.n || 0), items, latestMap };
}

const escHtml = (s) => String(s ?? "").replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
/** index.html for one mod, with its own title and link preview. Only the server can do this: nobody fetching a preview runs scripts. */
function previewPage(html, { title, description, url, image, card }) {
  const og = { type: "website", site_name: "SolarSim Civ", title, description, url, image: image.url, "image:type": "image/png", "image:width": image.width, "image:height": image.height, "image:alt": image.alt, locale: "en_US" };
  const twitter = { card, site: "@JustNotaGlitch", title, description, image: image.url, "image:alt": image.alt };
  const tags = [
    ...Object.entries(og).filter(([, v]) => v).map(([k, v]) => `<meta property="og:${k}" content="${escHtml(v)}">`),
    ...Object.entries(twitter).filter(([, v]) => v).map(([k, v]) => `<meta name="twitter:${k}" content="${escHtml(v)}">`),
  ].join("\n  ");
  return html
    .replace(/<title>[^<]*/, () => `<title>${escHtml(title)} | SolarSim Civ`)
    .replace(/(<meta name="description" content=")[^"]*/, (_, a) => a + escHtml(description))
    .replace(/(<link rel="canonical" href=")[^"]*/, (_, a) => a + escHtml(url))
    .replace(/<!-- link preview -->[\s\S]*?<!-- \/link preview -->/, () => tags);
}
const PREVIEW_IMAGE = { url: "https://solarsim.fun/images/og-solarsim-civ.png?v=2", width: 1200, height: 630, alt: "SolarSim Civ — real orbits, living worlds, rival peoples." };

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    const path = url.pathname;
    const baseUrl = env?.PUBLIC_BASE_URL || `${url.protocol}//${url.host}`;

    if (request.method === "OPTIONS") {
      return new Response(null, { status: 204, headers: BASE_HEADERS });
    }

    try {
      // --- Health ---
      if (path === "/v1/health" && request.method === "GET") {
        return json({ ok: true, service: "mods.solarsim.fun", apis: ["v1", "v2-modrinth", "amp-store"], nagAuth: Boolean(env?.NAG_CLIENT_SECRET) });
      }

      // --- Not a Glitch OAuth 2 (accounts.notaglitch.net) ---
      if (path === "/auth/nag/start" && request.method === "GET") {
        const { accountsUrl, clientId, clientSecret, isSecure, callback } = nagUrls(env, baseUrl);
        if (!clientSecret) return redirect("/?signin=unavailable");
        const returnTo = safeReturnTo(url.searchParams.get("return_to"));
        const state = randomBase64Url(24);
        const verifier = randomBase64Url(32);
        const now = Date.now();
        await env.DB.prepare("DELETE FROM oauth_flows WHERE expires_at <= ?").bind(now).run();
        await env.DB.prepare("INSERT INTO oauth_flows (state, verifier, return_to, expires_at) VALUES (?, ?, ?, ?)")
          .bind(state, verifier, returnTo, now + FLOW_TTL_MS)
          .run();
        const challenge = await sha256Base64Url(verifier);
        const q = new URLSearchParams({
          response_type: "code",
          client_id: clientId,
          redirect_uri: callback,
          state,
          code_challenge: challenge,
          code_challenge_method: "S256",
        });
        return redirect(`${accountsUrl}/oauth/authorize?${q}`, [
          buildCookie(FLOW_COOKIE, state, { maxAge: FLOW_TTL_MS / 1000, secure: isSecure }),
        ]);
      }

      if (path === "/auth/nag/callback" && request.method === "GET") {
        const { isSecure, callback } = nagUrls(env, baseUrl);
        const clearFlow = buildCookie(FLOW_COOKIE, "", { maxAge: 0, secure: isSecure });
        const state = String(url.searchParams.get("state") || "");
        const bound = parseCookies(request).get(FLOW_COOKIE) || "";
        const flow = state
          ? await env.DB.prepare("SELECT state, verifier, return_to, expires_at FROM oauth_flows WHERE state = ?").bind(state).first()
          : null;
        if (state) {
          await env.DB.prepare("DELETE FROM oauth_flows WHERE state = ?").bind(state).run();
        }
        const now = Date.now();
        if (!flow || Number(flow.expires_at) <= now || !bound || bound !== state) {
          return redirect("/?signin=expired", [clearFlow]);
        }
        const returnTo = safeReturnTo(flow.return_to);
        const code = url.searchParams.get("code");
        if (url.searchParams.get("error") || !code) {
          return redirect(returnTo, [clearFlow]);
        }
        try {
          const t = await nagTokenCall(env, baseUrl, {
            grant_type: "authorization_code",
            code,
            redirect_uri: callback,
            code_verifier: flow.verifier,
          });
          if (!t.ok || !t.body.access_token || !t.body.user) {
            throw new Error(`token exchange failed (${t.status} ${t.body.error || ""})`);
          }
          const u = t.body.user;
          const profile = normalizeNagProfile(u);
          const userId = profile.id;
          const username = profile.username;
          const avatarUrl = profile.avatarUrl || "";
          await env.DB.prepare(
            `INSERT INTO users (id, username, avatar_url, created_at)
             VALUES (?, ?, ?, ?)
             ON CONFLICT(id) DO UPDATE SET username = excluded.username, avatar_url = excluded.avatar_url`
          )
            .bind(userId, username, avatarUrl, now)
            .run();
          const rawSession = randomBase64Url(32);
          const sessionHash = await shaHex("SHA-256", new TextEncoder().encode(rawSession));
          const sessionDays = Math.max(1, Number(env?.SESSION_DAYS || 30));
          const sessionMs = sessionDays * 86400 * 1000;
          const expiresIn = Number(t.body.expires_in) || 900;
          await env.DB.prepare(
            `INSERT INTO sessions (token_hash, user_id, profile_json, access_token, refresh_token, access_expires, refreshed_at, expires_at, created_at)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`
          )
            .bind(sessionHash, userId, JSON.stringify(profile), t.body.access_token, t.body.refresh_token || null, now + expiresIn * 1000, now, now + sessionMs, now)
            .run();
          return redirect(returnTo, [
            clearFlow,
            buildCookie(SESSION_COOKIE, rawSession, { maxAge: sessionMs / 1000, secure: isSecure }),
          ]);
        } catch {
          return redirect("/?signin=failed", [clearFlow]);
        }
      }

      if ((path === "/auth/logout" || path === "/api/logout") && request.method === "POST") {
        const { accountsUrl, clientSecret, isSecure } = nagUrls(env, baseUrl);
        const rawSession = parseCookies(request).get(SESSION_COOKIE);
        if (rawSession) {
          const sessionHash = await shaHex("SHA-256", new TextEncoder().encode(rawSession));
          const s = await env.DB.prepare("SELECT refresh_token FROM sessions WHERE token_hash = ?").bind(sessionHash).first();
          await env.DB.prepare("DELETE FROM sessions WHERE token_hash = ?").bind(sessionHash).run();
          if (s?.refresh_token && clientSecret) {
            const revoke = nagTokenCall(env, baseUrl, { token: s.refresh_token }, "revoke").catch(() => {});
            if (ctx && typeof ctx.waitUntil === "function") ctx.waitUntil(revoke);
          }
        }
        return json(
          { ok: true, redirect: `${accountsUrl}/logout?return_to=${encodeURIComponent(baseUrl + "/")}` },
          200,
          { "Cache-Control": "no-store", "Set-Cookie": buildCookie(SESSION_COOKIE, "", { maxAge: 0, secure: isSecure }) }
        );
      }

      if (path === "/api/me" && request.method === "GET") {
        const { isSecure } = nagUrls(env, baseUrl);
        const rawAuth = await authenticate(request, env, baseUrl, { allowBearer: false, reportExpired: true });
        const headers = { "Cache-Control": "no-store" };
        if (rawAuth?.expired) {
          headers["Set-Cookie"] = buildCookie(SESSION_COOKIE, "", { maxAge: 0, secure: isSecure });
        }
        const profile = rawAuth && !rawAuth.expired ? rawAuth.profile : null;
        return json({ user: profile }, 200, headers);
      }

      if (path === "/v1/auth/status" && request.method === "GET") {
        const rawUser = await authenticate(request, env, baseUrl);
        const user = rawUser && !rawUser.expired ? rawUser : null;
        return json(
          {
            user: user ? { userId: user.userId, username: user.username, avatarUrl: user.avatarUrl } : null,
            nagEnabled: Boolean(env?.NAG_CLIENT_SECRET),
          },
          200,
          { "Cache-Control": "no-store" }
        );
      }

      if (path === "/v1/my/mods" && request.method === "GET") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const rows = await env.DB.prepare("SELECT * FROM mods WHERE author_id = ? ORDER BY updated_at DESC")
          .bind(user.userId)
          .all();
        const mods = [];
        for (const m of rows.results || []) {
          const vers = await env.DB.prepare("SELECT * FROM mod_versions WHERE mod_id = ? ORDER BY created_at DESC")
            .bind(m.id)
            .all();
          const vList = vers.results || [];
          mods.push({
            ...formatModV1(m, vList[0] || null),
            versions: await formatReleases(env, vList, m.slug),
          });
        }
        return json({ mods }, 200, { "Cache-Control": "no-store" });
      }

      // --- Native SolarSim v1 Search ---
      if (path === "/v1/search" && request.method === "GET") {
        const q = (url.searchParams.get("q") || "").trim();
        const side = (url.searchParams.get("side") || "").trim().toLowerCase();
        const platform = (url.searchParams.get("platform") || "").trim().toLowerCase();
        const category = (url.searchParams.get("category") || "").trim();
        const sort = (url.searchParams.get("sort") || "downloads").trim().toLowerCase();
        const limit = Math.max(1, Math.min(50, Number(url.searchParams.get("limit") || 20)));
        const offset = Math.max(0, Number(url.searchParams.get("offset") || 0));
        const official = { 1: true, true: true, 0: false, false: false }[url.searchParams.get("official")] ?? null;
        const game = requestedGameVersion(request, url, env);
        const { total, items, latestMap } = await searchMods(env, { q, side, platform, category, gameVersion: game.version, onlyCompatible: game.explicit, official, sort, limit, offset });
        return json({
          hits: items.map((m) => formatModV1(m, latestMap.get(m.id) || null)),
          total,
          limit,
          offset,
          gameVersion: game.version,
        });
      }

      // --- Game versions the catalog can be filtered by ---
      if (path === "/v1/game-versions" && request.method === "GET") {
        const rows = await env.DB.prepare("SELECT DISTINCT v.game_versions_json FROM mod_versions v JOIN mods m ON m.id = v.mod_id WHERE m.status = 'published'").all();
        const current = currentGameVersion(env);
        const known = new Set([current]);
        for (const r of rows.results || []) for (const v of parseJsonSafe(r.game_versions_json, [])) if (parseGameVersion(v)) known.add(cleanGameVersion(v));
        return json({ current, versions: [...known].sort((a, b) => compareGameVersions(b, a)) });
      }

      // --- Modrinth v2-Compatible Search (used by AMP Store Beta & launchers) ---
      if (path === "/v2/search" && request.method === "GET") {
        const q = (url.searchParams.get("query") || url.searchParams.get("q") || "").trim();
        const idx = (url.searchParams.get("index") || "downloads").trim().toLowerCase();
        const limit = Math.max(1, Math.min(50, Number(url.searchParams.get("limit") || 20)));
        const offset = Math.max(0, Number(url.searchParams.get("offset") || 0));
        const sort = idx === "newest" ? "newest" : idx === "updated" ? "updated" : "downloads";
        const { total, items, latestMap } = await searchMods(env, { q, side: "", category: "", gameVersion: requestedGameVersion(request, url, env).version, sort, limit, offset });
        return json({
          hits: items.map((m) => {
            const lv = latestMap.get(m.id);
            return formatModV2(m, lv ? [lv] : [], baseUrl);
          }),
          offset,
          limit,
          total_hits: total,
        });
      }

      // --- CubeCoders AMP Store (Beta) Catalog Manifest ---
      if (path === "/amp/store.json" && request.method === "GET") {
        const { items, latestMap } = await searchMods(env, { q: "", side: "", category: "", gameVersion: requestedGameVersion(request, url, env).version, sort: "downloads", limit: 100, offset: 0 });
        const packages = [];
        for (const m of items) {
          const lv = latestMap.get(m.id);
          if (!lv) continue;
          packages.push({
            id: m.slug,
            name: m.name,
            summary: m.summary,
            author: m.author_name,
            side: m.side,
            platforms: parseJsonSafe(m.platforms_json, defaultPlatformsForSide(m.side)),
            gameVersions: parseJsonSafe(lv.game_versions_json, [DEFAULT_GAME_VERSION]),
            version: lv.version,
            apiVersion: lv.api_version,
            fileName: lv.file_name,
            installPath: "solarsim-server-data/mods/",
            downloadUrl: `${baseUrl}/v1/versions/${lv.id}/download`,
            sha256: lv.sha256,
            size: Number(lv.file_size || 0),
            signed: Boolean(lv.signed),
            signerFingerprint: lv.signer_fingerprint || null,
            sandboxVerified: Boolean(lv.sandbox_verified),
            downloads: Number(m.downloads || 0),
          });
        }
        return json({
          schemaVersion: 1,
          storeName: "SolarSim Civ Mods",
          modrinthApiBase: `${baseUrl}/v2`,
          installDirectory: "solarsim-server-data/mods/",
          packages,
        });
      }

      // --- Modrinth v2 Project & Versions ---
      const v2ProjectMatch = path.match(/^\/v2\/project\/([^/]+)$/);
      if (v2ProjectMatch && request.method === "GET") {
        const key = decodeURIComponent(v2ProjectMatch[1]);
        const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!row) return err("Project not found", 404);
        const latest = await latestFor(env, row.id, requestedGameVersion(request, url, env).version);
        return json(formatModV2(row, await listVersions(env, row.id), baseUrl, latest));
      }

      const v2ProjVersMatch = path.match(/^\/v2\/project\/([^/]+)\/version$/);
      if (v2ProjVersMatch && request.method === "GET") {
        const key = decodeURIComponent(v2ProjVersMatch[1]);
        const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!row) return err("Project not found", 404);
        const wanted = parseJsonSafe(url.searchParams.get("game_versions"), []); // Modrinth's filter: a JSON list
        const vers = (await listVersions(env, row.id)).filter((v) => !Array.isArray(wanted) || !wanted.length
          || wanted.some((g) => runsOn(parseJsonSafe(v.game_versions_json, [DEFAULT_GAME_VERSION]), g)));
        return json(vers.map((v) => formatVersionV2(v, baseUrl)));
      }

      const v2VerMatch = path.match(/^\/v2\/version\/([^/]+)$/);
      if (v2VerMatch && request.method === "GET") {
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ?").bind(decodeURIComponent(v2VerMatch[1])).first();
        if (!v) return err("Version not found", 404);
        return json(formatVersionV2(v, baseUrl));
      }

      const v2HashMatch = path.match(/^\/v2\/version_file\/([a-fA-F0-9]{64,128})$/);
      if (v2HashMatch && request.method === "GET") {
        const h = v2HashMatch[1].toLowerCase();
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE sha256 = ? OR sha512 = ?").bind(h, h).first();
        if (!v) return err("Version file hash not found", 404);
        return json(formatVersionV2(v, baseUrl));
      }

      // Project icon: only the owner can upload, and only bounded PNG images are accepted.
      const iconMatch = path.match(/^\/v1\/mods\/([^/]+)\/icon$/);
      if (iconMatch && ["GET", "POST"].includes(request.method)) {
        const key = decodeURIComponent(iconMatch[1]);
        const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!row || row.status !== "published") return err("Mod not found", 404);
        if (request.method === "GET") {
          if (!row.icon_key) return err("No project icon", 404);
          const image = await env.MODS_BUCKET.get(row.icon_key);
          if (!image) return err("Icon missing", 404);
          return new Response(image.body, {headers: {...BASE_HEADERS, "Content-Type":"image/png","Cache-Control":"no-cache","Content-Security-Policy":"default-src 'none'"}});
        }
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        if (row.author_id !== user.userId) return err("Forbidden", 403);
        if (Number(request.headers.get("Content-Length") || 0) > 1048576) return err("Icon exceeds 1 MB", 413);
        const bytes = new Uint8Array(await request.arrayBuffer());
        if (bytes.length > 1048576 || bytes.length < 33 || ![137,80,78,71,13,10,26,10,0,0,0,13,73,72,68,82].every((b,i)=>bytes[i]===b)) return err("Upload a PNG icon under 1 MB", 400);
        const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
        const w = view.getUint32(16), h = view.getUint32(20);
        if (w !== h || w < 32 || w > 512) return err("Icon must be square, 32 to 512 pixels", 400);
        const imageKey = "mod-icons/" + row.id + ".png";
        await env.MODS_BUCKET.put(imageKey, bytes, {httpMetadata:{contentType:"image/png"}});
        await env.DB.prepare("UPDATE mods SET icon_key = ?, updated_at = ? WHERE id = ?").bind(imageKey, Date.now(), row.id).run();
        return json({iconUrl:"/v1/mods/"+encodeURIComponent(row.slug)+"/icon"});
      }
      // Screenshot gallery: owner writes, public CDN image URLs, bounded PNG payloads.
      const galleryImage = path.match(/^\/cdn\/gallery\/([a-z][a-z0-9_.-]{1,47})\/([a-f0-9-]{36})\.png$/);
      if (galleryImage && ["GET","HEAD"].includes(request.method)) {
        const mod = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(galleryImage[1],galleryImage[1]).first();
        if (!mod || mod.status !== "published") return err("Mod not found",404);
        const img = await env.DB.prepare("SELECT * FROM mod_gallery WHERE id = ? AND mod_id = ?").bind(galleryImage[2],mod.id).first();
        if (!img) return err("Screenshot not found",404);
        const object = await env.MODS_BUCKET.get(img.r2_key);
        if (!object) return err("Screenshot missing",404);
        return new Response(request.method==="HEAD"?null:object.body,{headers:{...BASE_HEADERS,"Content-Type":"image/png","Cache-Control":"public, max-age=300, s-maxage=300","Content-Security-Policy":"default-src 'none'"}});
      }
      const gallery = path.match(/^\/v1\/mods\/([^/]+)\/gallery(?:\/([a-f0-9-]{36}))?$/);
      if (gallery) {
        const key=decodeURIComponent(gallery[1]), imageId=gallery[2];
        const mod=await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key,key).first();
        if (!mod || mod.status !== "published") return err("Mod not found",404);
        const format=i=>({id:i.id,caption:i.caption,width:i.width,height:i.height,featured:Number(i.featured)===1,createdAt:i.created_at,url:"/cdn/gallery/"+encodeURIComponent(mod.slug)+"/"+i.id+".png"});
        if (request.method==="GET" && !imageId) {
          const rows=await env.DB.prepare("SELECT * FROM mod_gallery WHERE mod_id = ? ORDER BY created_at, id").bind(mod.id).all();
          return json({images:(rows.results||[]).map(format)},200,{"Cache-Control":"no-store"});
        }
        const user=await authenticate(request,env,baseUrl);
        if(!user)return err("Authentication required",401);
        if(mod.author_id!==user.userId)return err("Forbidden",403);
        if(request.method==="POST" && !imageId){
          if(Number(request.headers.get("Content-Length")||0)>8388608)return err("Screenshot exceeds 8 MB",413);
          const bytes=new Uint8Array(await request.arrayBuffer());
          if(bytes.length>8388608)return err("Screenshot exceeds 8 MB",413);
          if(bytes.length<33||![137,80,78,71,13,10,26,10,0,0,0,13,73,72,68,82].every((b,i)=>bytes[i]===b))return err("PNG screenshot required",400);
          const view=new DataView(bytes.buffer,bytes.byteOffset,bytes.byteLength),width=view.getUint32(16),height=view.getUint32(20);
          if(width<1||height<1||width>4096||height>4096)return err("Screenshot dimensions must be at most 4096 x 4096",400);
          let caption;try{caption=decodeURIComponent(request.headers.get("X-SolarSim-Caption")||"").trim()}catch{return err("Invalid caption",400)}
          if(caption.length>300)return err("Caption must be 300 characters or fewer",400);
          const id=crypto.randomUUID(),r2_key="mod-gallery/"+mod.id+"/"+id+".png",created_at=Date.now();
          await env.MODS_BUCKET.put(r2_key,bytes,{httpMetadata:{contentType:"image/png"}});
          try {
            const result=await env.DB.prepare("INSERT INTO mod_gallery (id,mod_id,r2_key,caption,width,height,created_at) SELECT ?,?,?,?,?,?,? WHERE EXISTS (SELECT 1 FROM mods WHERE id = ?) AND (SELECT COUNT(*) FROM mod_gallery WHERE mod_id = ?) < 15").bind(id,mod.id,r2_key,caption,width,height,created_at,mod.id,mod.id).run();
            if(!result.meta?.changes){await env.MODS_BUCKET.delete(r2_key);return err("Gallery limit is 15 screenshots",409)}
          }catch(e){await env.MODS_BUCKET.delete(r2_key);throw e}
          return json(format({id,caption,width,height,created_at}),201);
        }
        if(imageId && ["PATCH","DELETE"].includes(request.method)){
          const img=await env.DB.prepare("SELECT * FROM mod_gallery WHERE id = ? AND mod_id = ?").bind(imageId,mod.id).first();
          if(!img)return err("Screenshot not found",404);
          if(request.method==="PATCH"){
            const body=await request.json().catch(()=>null);
            const caption=body?.caption===undefined?img.caption:body.caption, featured=body?.featured===undefined?Number(img.featured)===1:body.featured;
            if(!body||(body.caption===undefined&&body.featured===undefined)||typeof caption!=="string"||caption.length>300)return err("Invalid caption",400);
            if(typeof featured!=="boolean")return err("featured must be true or false",400);
            // the limit is checked in the same statement, so two requests at once can't pass it
            const result=await env.DB.prepare("UPDATE mod_gallery SET caption = ?, featured = ? WHERE id = ? AND mod_id = ? AND (? = 0 OR (SELECT COUNT(*) FROM mod_gallery WHERE mod_id = ? AND featured = 1 AND id <> ?) < 3)").bind(caption.trim(),featured?1:0,imageId,mod.id,featured?1:0,mod.id,imageId).run();
            if(!result.meta?.changes)return err("Only 3 images can be on the Overview page",409);
            return json(format({...img,caption:caption.trim(),featured:featured?1:0}));
          }
          await env.DB.prepare("DELETE FROM mod_gallery WHERE id = ? AND mod_id = ?").bind(imageId,mod.id).run();
          await env.MODS_BUCKET.delete(img.r2_key);
          return json({ok:true});
        }
        return err("Method not allowed",405);
      }
      // --- "Official add-on" label: only staff, signed in on the site. API tokens don't count, not even a staff member's. ---
      const officialMatch = path.match(/^\/v1\/mods\/([^/]+)\/official$/);
      if (officialMatch && request.method === "PATCH") {
        const user = await authenticate(request, env, baseUrl, { allowBearer: false, fresh: true });
        if (!user) return err("Sign in on the site to change this", 401);
        if (!user.fresh) return err("Your staff role couldn't be confirmed right now. Try again later.", 503);
        if (user.profile.isStaff !== true) return err("Forbidden: only staff can change the official label", 403);
        const body = await request.json().catch(() => null);
        if (typeof body?.official !== "boolean") return err("official must be true or false");
        const key = decodeURIComponent(officialMatch[1]);
        const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!row) return err("Mod not found", 404);
        await env.DB.prepare("UPDATE mods SET official = ? WHERE id = ?").bind(body.official ? 1 : 0, row.id).run();
        console.log(`[official] ${row.slug} set to ${body.official} by user ${user.userId}`);
        return json({ slug: row.slug, official: body.official }, 200, { "Cache-Control": "no-store" });
      }

      // --- Native v1 Project Detail / Delete ---
      const modMatch = path.match(/^\/v1\/mods\/([^/]+)$/);
      if (modMatch) {
        const key = decodeURIComponent(modMatch[1]);
        if (request.method === "GET") {
          const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
          if (!row) return err("Mod not found", 404);
          const game = requestedGameVersion(request, url, env).version;
          const latest = await latestFor(env, row.id, game);
          return json({ ...formatModV1(row, latest), gameVersion: game });
        }
        if (request.method === "PATCH") {
          const user = await authenticate(request, env, baseUrl);
          if (!user) return err("Authentication required", 401);
          const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
          if (!row) return err("Mod not found", 404);
          if (row.author_id !== user.userId) return err("Forbidden: only the mod author can edit this project", 403);
          const body = await request.json().catch(() => null);
          if (!body || typeof body !== "object" || Array.isArray(body)) return err("Invalid JSON body");
          if (claimsOfficial(body.categories) || claimsOfficial(body.projectMeta?.featuredTags)) return err(OFFICIAL_TAG);
          const name = String(body.name ?? row.name).trim();
          if (!name || name.length > 80) return err("Mod name must be 1-80 characters");
          const summary = String(body.summary ?? row.summary ?? "").slice(0, 240);
          const description = String(body.description ?? row.description_md ?? "").slice(0, 16000);
          const license = String(body.license ?? row.license ?? "").slice(0, 40);
          const sourceUrl = body.sourceUrl === undefined ? row.source_url : (body.sourceUrl ? String(body.sourceUrl).slice(0, 300) : null);
          const categories = Array.isArray(body.categories) ? JSON.stringify(body.categories.map(c => String(c).slice(0, 60)).slice(0, 6)) : row.categories_json;
          if (body.projectMeta !== undefined) {
            const incoming = body.projectMeta;
            if (!incoming || typeof incoming !== "object" || Array.isArray(incoming)) return err("Invalid project metadata");
            const meta = parseJsonSafe(row.project_meta_json, {});
            if (Array.isArray(incoming.featuredTags)) meta.featuredTags = [...new Set(incoming.featuredTags.map(v=>String(v).trim().slice(0,60)).filter(Boolean))].slice(0,3);
            if (incoming.disclosures && typeof incoming.disclosures === "object") {
              meta.disclosures = Object.fromEntries(["aiGenerated","telemetry","advertising","paidFeatures"].map(key=>[key,incoming.disclosures[key]===true]));
            }
            if (typeof incoming.disclosureNotes === "string") meta.disclosureNotes = incoming.disclosureNotes.slice(0,1000);
            if (incoming.links && typeof incoming.links === "object") {
              const links = {};
              for (const k of ["documentation","issues","discord","donations"]) {
                const raw = String(incoming.links[k]||"").trim().slice(0,300);
                if (!raw) continue;
                try { const u = new URL(raw); if(!["http:","https:"].includes(u.protocol)) return err("Links must use HTTP or HTTPS");links[k]=u.href; } catch { return err("Invalid project link"); }
              }
              meta.links=links;
            }
            await env.DB.prepare("UPDATE mods SET project_meta_json = ?, updated_at = ? WHERE id = ?").bind(JSON.stringify(meta), Date.now(), row.id).run();
          }
          await env.DB.prepare("UPDATE mods SET name = ?, summary = ?, description_md = ?, license = ?, source_url = ?, categories_json = ?, updated_at = ? WHERE id = ?").bind(name, summary, description, license, sourceUrl, categories, Date.now(), row.id).run();
          const saved = await env.DB.prepare("SELECT * FROM mods WHERE id = ?").bind(row.id).first();
          return json(formatModV1(saved, null));
        }
        if (request.method === "DELETE") {
          const user = await authenticate(request, env, baseUrl);
          if (!user) return err("Authentication required", 401);
          const row = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
          if (!row) return err("Mod not found", 404);
          if (row.author_id !== user.userId) return err("Forbidden: only the mod author can delete this project", 403);
          if (row.icon_key) await env.MODS_BUCKET.delete(row.icon_key);
          const galleryRows=await env.DB.prepare("SELECT r2_key FROM mod_gallery WHERE mod_id = ?").bind(row.id).all();
          for(const img of galleryRows.results||[])await env.MODS_BUCKET.delete(img.r2_key);
          await env.DB.prepare("DELETE FROM mod_gallery WHERE mod_id = ?").bind(row.id).run();
          const vers = await env.DB.prepare("SELECT id, r2_key FROM mod_versions WHERE mod_id = ?").bind(row.id).all();
          for (const v of vers.results || []) {
            await deleteExtraFiles(env, v.id);
            await env.MODS_BUCKET.delete(v.r2_key);
          }
          await env.DB.prepare("DELETE FROM mod_versions WHERE mod_id = ?").bind(row.id).run();
          await env.DB.prepare("DELETE FROM mods WHERE id = ?").bind(row.id).run();
          return json({ ok: true, deleted: row.slug });
        }
      }

      // --- Create Mod Project ---
      if (path === "/v1/mods" && request.method === "POST") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const body = await request.json().catch(() => null);
        if (!body || typeof body !== "object") return err("Invalid JSON body");
        const slug = String(body.slug || "").trim().toLowerCase();
        const name = String(body.name || "").trim();
        const side = String(body.side || "universal").trim().toLowerCase();
        if (!SLUG_RE.test(slug)) return err("Invalid slug (use 2-48 lowercase chars: a-z, 0-9, _, ., -)");
        if (!name || name.length > 80) return err("Mod name must be 1-80 characters");
        if (!VALID_SIDES.has(side)) return err("side must be universal, server, or client");
        const platforms = normalizePlatforms(body.platforms, side);
        if (!platforms) return err("platforms entries must be android, desktop, or server");
        const existing = await env.DB.prepare("SELECT id FROM mods WHERE slug = ?").bind(slug).first();
        if (existing) return err("A mod with that slug already exists", 409);
        if (claimsOfficial(body.categories)) return err(OFFICIAL_TAG);
        const now = Date.now();
        const id = crypto.randomUUID();
        const categories = Array.isArray(body.categories) ? body.categories.map(String).slice(0, 6) : [];
        await env.DB.prepare(
          `INSERT INTO mods (id, slug, name, summary, description_md, side, platforms_json, categories_json, author_id, author_name, license, source_url, downloads, featured, status, created_at, updated_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0, 0, 'published', ?, ?)`
        )
          .bind(
            id, slug, name,
            String(body.summary || "").slice(0, 240),
            String(body.description || "").slice(0, 16000),
            side, JSON.stringify(platforms), JSON.stringify(categories),
            user.userId, user.username,
            String(body.license || "MIT").slice(0, 40),
            body.sourceUrl ? String(body.sourceUrl).slice(0, 300) : null,
            now, now
          )
          .run();
        const created = await env.DB.prepare("SELECT * FROM mods WHERE id = ?").bind(id).first();
        return json(formatModV1(created, null), 201);
      }

      // --- List / Upload Mod Versions ---
      const versionsMatch = path.match(/^\/v1\/mods\/([^/]+)\/versions$/);
      if (versionsMatch) {
        const key = decodeURIComponent(versionsMatch[1]);
        const mod = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!mod) return err("Mod not found", 404);
        if (request.method === "GET") {
          const game = requestedGameVersion(request, url, env); // every release, unless a game version is named
          const vers = await listVersions(env, mod.id, game.explicit ? game.version : null);
          return json({ versions: await formatReleases(env, vers, mod.slug) });
        }
        if (request.method === "POST") {
          const user = await authenticate(request, env, baseUrl);
          if (!user) return err("Authentication required", 401);
          if (mod.author_id !== user.userId) return err("Forbidden: only the mod author can upload versions", 403);
          const contentLen = Number(request.headers.get("Content-Length") || 0);
          if (contentLen > MAX_UPLOAD_BYTES) return err("Archive exceeds 64 MB limit", 413);
          if (typeof env.CHECK_MOD !== "function") return err("Uploads are closed: this server can't check mods", 503);
          const saidVersion = (request.headers.get("X-SolarSim-Version") || url.searchParams.get("version") || "").trim();
          const saidGame = cleanGameVersion(request.headers.get("X-SolarSim-Game-Version") || "");
          if (saidGame && !parseGameVersion(saidGame)) return err("Game version must look like 0.8.8c8.6 or 0.8.8c8.7-snapshot2");
          let changelog = "";
          try { changelog = decodeURIComponent(request.headers.get("X-SolarSim-Changelog") || "").slice(0, 1000); } catch { return err("Invalid changelog encoding"); }
          const rawFile = (request.headers.get("X-SolarSim-Filename") || `${mod.slug}.ssmod`).replace(/[^a-zA-Z0-9_.-]/g, "_");
          if (!rawFile.endsWith(".ssmod") && !rawFile.endsWith(".jar")) return err("Filename must end in .ssmod or .jar");

          const bytes = new Uint8Array(await request.arrayBuffer());
          if (bytes.byteLength < 4 || bytes.byteLength > MAX_UPLOAD_BYTES) return err("Invalid archive size", 400);
          if (bytes[0] !== 0x50 || bytes[1] !== 0x4b) return err("Archive must be a valid ZIP (.ssmod/.jar)", 400);

          const sha256 = await shaHex("SHA-256", bytes);
          const sha512 = await shaHex("SHA-512", bytes);
          let checked;
          try { checked = await env.CHECK_MOD(bytes); } catch (e) {
            console.error("[mod check]", e?.message || e);
            return err("The mod couldn't be checked right now. Nothing was published, so try again later.", 503);
          }
          if (!checked.passed) {
            const reasons = (checked.reasons || []).map(String);
            const more = reasons.length > 3 ? `, and ${reasons.length - 3} more` : "";
            return json({ error: "The mod didn't pass the sandbox check. " + reasons.slice(0, 3).join("; ") + more, reasons }, 422);
          }
          // Everything listed about a release comes from the archive that was checked, not from what the uploader says.
          const made = checked.manifest;
          if (checked.sha256 !== sha256 || !made) return err("The mod couldn't be checked right now. Nothing was published, so try again later.", 503);
          if (made.id !== mod.slug) return err(`This archive is the mod "${made.id}", not "${mod.slug}"`, 422);
          const version = made.version;
          if (!/^[0-9A-Za-z][0-9A-Za-z.+_-]{0,39}$/.test(version)) return err("The version in mod.json must be 1-40 letters, digits, dots, dashes or plus signs", 422);
          if (saidVersion && saidVersion !== version) return err(`The archive is version ${version}, not ${saidVersion}`, 422);
          const minGame = cleanGameVersion(made.minGameVersion);
          if (!parseGameVersion(minGame)) return err("minGameVersion in mod.json must look like 0.8.8c8.6 or 0.8.8c8.7-snapshot2", 422);
          if (saidGame && compareGameVersions(saidGame, minGame) < 0) return err(`The archive needs game ${minGame}, which is newer than ${saidGame}`, 422);
          const verPlatforms = normalizePlatforms(made.platforms, made.side);
          if (!verPlatforms) return err("The archive lists a platform this site doesn't know", 422);
          const same = await env.DB.prepare("SELECT id FROM mod_versions WHERE mod_id = ? AND version = ?").bind(mod.id, version).first();
          if (same) return err(`Version ${version} is already published. Raise the version, or delete that release first.`, 409);

          const verId = crypto.randomUUID();
          const r2Key = `mods/${mod.slug}/${version}/${rawFile}`;
          await env.MODS_BUCKET.put(r2Key, bytes, {
            httpMetadata: { contentType: "application/zip" },
            customMetadata: { modId: mod.id, version, sha256 },
          });
          const now = Date.now();
          try {
            await env.DB.prepare(
              `INSERT INTO mod_versions (id, mod_id, version, api_version, game_versions_json, platforms_json, changelog_md, file_name, r2_key, file_size, sha256, sha512, signed, signer_fingerprint, signer_label, sandbox_verified, dependencies_json, downloads, created_at)
               VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1, ?, 0, ?)`
            )
              .bind(
                verId, mod.id, version, made.apiVersion,
                JSON.stringify([saidGame || minGame]),
                JSON.stringify(verPlatforms), changelog,
                rawFile, r2Key, bytes.byteLength,
                sha256, sha512, checked.signed ? 1 : 0,
                checked.signerFingerprint || null,
                checked.signerLabel || null,
                JSON.stringify(made.dependencies || []),
                now
              )
              .run();
          } catch (e) {
            await env.MODS_BUCKET.delete(r2Key);
            throw e;
          }
          await env.DB.prepare("UPDATE mods SET updated_at = ? WHERE id = ?").bind(now, mod.id).run();
          const saved = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ?").bind(verId).first();
          return json(formatVersionV1(saved, mod.slug), 201);
        }
      }

      // --- Source code of a release: optional, for people to read. The mod's author adds, replaces or removes it. ---
      const sourceMatch = path.match(/^\/v1\/mods\/([^/]+)\/versions\/([^/]+)\/source$/);
      if (sourceMatch && ["POST", "DELETE"].includes(request.method)) {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const key = decodeURIComponent(sourceMatch[1]);
        const mod = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!mod) return err("Mod not found", 404);
        if (mod.author_id !== user.userId) return err("Forbidden: only the mod author can change the source code", 403);
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ? AND mod_id = ?").bind(decodeURIComponent(sourceMatch[2]), mod.id).first();
        if (!v) return err("Version not found", 404);
        if (request.method === "DELETE") {
          await deleteExtraFiles(env, v.id);
          return json({ ok: true });
        }
        const tooBig = `Source code exceeds ${MAX_SOURCE_BYTES / 1048576} MB`;
        if (Number(request.headers.get("Content-Length") || 0) > MAX_SOURCE_BYTES) return err(tooBig, 413);
        const bytes = new Uint8Array(await request.arrayBuffer());
        if (bytes.byteLength > MAX_SOURCE_BYTES) return err(tooBig, 413);
        const problem = zipProblem(bytes);
        if (problem) return err("The source code must be a normal ZIP file: " + problem, 422);
        const old = await sourceOf(env, v.id);
        const id = crypto.randomUUID(), r2Key = `mod-sources/${mod.id}/${id}.zip`;
        await env.MODS_BUCKET.put(r2Key, bytes, { httpMetadata: { contentType: "application/zip" } });
        try {
          await env.DB.prepare(
            `INSERT INTO mod_version_files (id, version_id, kind, name, r2_key, file_size, sha256, created_at) VALUES (?, ?, 'source', ?, ?, ?, ?, ?)
             ON CONFLICT(version_id, kind) DO UPDATE SET id = excluded.id, name = excluded.name, r2_key = excluded.r2_key, file_size = excluded.file_size, sha256 = excluded.sha256, created_at = excluded.created_at`
          ).bind(id, v.id, `${mod.slug}-${v.version}-source.zip`, r2Key, bytes.byteLength, await shaHex("SHA-256", bytes), Date.now()).run();
        } catch (e) {
          await env.MODS_BUCKET.delete(r2Key);
          throw e;
        }
        if (old) await env.MODS_BUCKET.delete(old.r2_key);
        return json({ versionId: v.id, sourceCode: formatSource(await sourceOf(env, v.id)) }, 201);
      }

      // Not counted as a mod download.
      const sourceGet = path.match(/^\/v1\/versions\/([^/]+)\/source$/);
      if (sourceGet && request.method === "GET") {
        const f = await sourceOf(env, decodeURIComponent(sourceGet[1]));
        const obj = f && await env.MODS_BUCKET.get(f.r2_key);
        if (!obj) return err("This release has no source code file", 404);
        return new Response(obj.body, {
          headers: {
            ...BASE_HEADERS,
            "Content-Type": "application/zip",
            "Content-Disposition": `attachment; filename="${f.name}"`,
            "Content-Length": String(f.file_size),
            "Cache-Control": "no-cache",
          },
        });
      }

      // --- Delete single version ---
      const delVerMatch = path.match(/^\/v1\/mods\/([^/]+)\/versions\/([^/]+)$/);
      if (delVerMatch && ["DELETE","PATCH"].includes(request.method)) {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const key = decodeURIComponent(delVerMatch[1]);
        const verId = decodeURIComponent(delVerMatch[2]);
        const mod = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!mod) return err("Mod not found", 404);
        if (mod.author_id !== user.userId) return err("Forbidden", 403);
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ? AND mod_id = ?").bind(verId, mod.id).first();
        if (!v) return err("Version not found", 404);
        if (request.method === "PATCH") {
          const body = await request.json().catch(()=>null);
          if (!body || typeof body.changelog !== "string" || body.changelog.length > 1000) return err("Changelog must be text of at most 1000 characters");
          await env.DB.prepare("UPDATE mod_versions SET changelog_md = ? WHERE id = ?").bind(body.changelog,v.id).run();
          await env.DB.prepare("UPDATE mods SET updated_at = ? WHERE id = ?").bind(Date.now(),mod.id).run();
          const saved = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ?").bind(v.id).first();
          return json(formatVersionV1(saved,mod.slug));
        }
        await deleteExtraFiles(env, v.id);
        await env.MODS_BUCKET.delete(v.r2_key);
        await env.DB.prepare("DELETE FROM mod_versions WHERE id = ?").bind(v.id).run();
        return json({ ok: true, deletedVersionId: v.id });
      }

      // --- Version metadata & Streaming R2 Download ---
      const verInfoMatch = path.match(/^\/v1\/versions\/([^/]+)$/);
      if (verInfoMatch && request.method === "GET") {
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ?").bind(decodeURIComponent(verInfoMatch[1])).first();
        if (!v) return err("Version not found", 404);
        const m = await env.DB.prepare("SELECT slug FROM mods WHERE id = ?").bind(v.mod_id).first();
        return json(formatVersionV1(v, m?.slug || ""));
      }

      const dlMatch = path.match(/^\/v1\/versions\/([^/]+)\/download$/);
      if (dlMatch && request.method === "GET") {
        const v = await env.DB.prepare("SELECT * FROM mod_versions WHERE id = ?").bind(decodeURIComponent(dlMatch[1])).first();
        if (!v) return err("Version not found", 404);
        const obj = await env.MODS_BUCKET.get(v.r2_key);
        if (!obj) return err("Artifact missing in storage", 404);
        const incPromise = (async () => {
          await env.DB.prepare("UPDATE mod_versions SET downloads = downloads + 1 WHERE id = ?").bind(v.id).run();
          await env.DB.prepare("UPDATE mods SET downloads = downloads + 1 WHERE id = ?").bind(v.mod_id).run();
        })();
        if (ctx && typeof ctx.waitUntil === "function") ctx.waitUntil(incPromise);
        else await incPromise;
        return new Response(obj.body, {
          status: 200,
          headers: {
            ...BASE_HEADERS,
            "Content-Type": "application/zip",
            "Content-Disposition": `attachment; filename="${v.file_name}"`,
            "Content-Length": String(v.file_size),
            "X-SolarSim-SHA256": v.sha256,
            "ETag": `"${v.sha256}"`,
            "Cache-Control": "public, max-age=3600",
          },
        });
      }

      // --- API Tokens ---
      if (path === "/v1/tokens" && request.method === "GET") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const rows = await env.DB.prepare(
          "SELECT id, name, scopes_json, created_at, last_used_at, revoked_at FROM api_tokens WHERE user_id = ? ORDER BY created_at DESC"
        )
          .bind(user.userId)
          .all();
        return json({ tokens: rows.results || [] });
      }
      if (path === "/v1/tokens" && request.method === "POST") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        const body = await request.json().catch(() => ({}));
        const rawBytes = new Uint8Array(24);
        crypto.getRandomValues(rawBytes);
        const rawToken = "ssmod_" + [...rawBytes].map((b) => b.toString(16).padStart(2, "0")).join("");
        const hash = await shaHex("SHA-256", new TextEncoder().encode(rawToken));
        const id = crypto.randomUUID();
        const now = Date.now();
        await env.DB.prepare(
          "INSERT INTO api_tokens (id, user_id, name, token_hash, scopes_json, created_at) VALUES (?, ?, ?, ?, ?, ?)"
        )
          .bind(id, user.userId, String(body.name || "CLI / AMP Token").slice(0, 64), hash, JSON.stringify(["publish", "delete"]), now)
          .run();
        return json({ id, token: rawToken, name: String(body.name || "CLI / AMP Token") }, 201);
      }
      const delTokMatch = path.match(/^\/v1\/tokens\/([^/]+)$/);
      if (delTokMatch && request.method === "DELETE") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Authentication required", 401);
        await env.DB.prepare("UPDATE api_tokens SET revoked_at = ? WHERE id = ? AND user_id = ?")
          .bind(Date.now(), decodeURIComponent(delTokMatch[1]), user.userId)
          .run();
        return json({ ok: true });
      }

      if (path === "/v1/me" && request.method === "GET") {
        const user = await authenticate(request, env, baseUrl);
        if (!user) return err("Not signed in", 401);
        return json({ userId: user.userId, username: user.username, avatarUrl: user.avatarUrl });
      }

      // A mod's own page: the same page as the catalog, which opens the mod by itself.
      const modPage = path.match(/^\/mod\/([^/]+)\/?$/);
      if (modPage && env?.ASSETS && ["GET", "HEAD"].includes(request.method)) {
        const index = await env.ASSETS.fetch(new Request(new URL("/", request.url)));
        const html = await index.text(), headers = { "Content-Type": "text/html; charset=utf-8", "Cache-Control": "no-cache" };
        let key = ""; try { key = decodeURIComponent(modPage[1]); } catch { /* not a mod */ }
        const mod = await env.DB.prepare("SELECT * FROM mods WHERE slug = ? OR id = ?").bind(key, key).first();
        if (!mod || mod.status !== "published") return new Response(html, { status: 404, headers });
        const shots = (await env.DB.prepare("SELECT * FROM mod_gallery WHERE mod_id = ? ORDER BY created_at, id").bind(mod.id).all()).results || [];
        const shot = shots.find((i) => Number(i.featured) === 1) || shots[0]; // what the creator put on top, else the first screenshot, else the icon
        const image = shot ? { url: `${baseUrl}/cdn/gallery/${encodeURIComponent(mod.slug)}/${shot.id}.png`, width: shot.width, height: shot.height, alt: shot.caption || `${mod.name} screenshot` }
          : mod.icon_key ? { url: `${baseUrl}/v1/mods/${encodeURIComponent(mod.slug)}/icon`, alt: `${mod.name} icon` } : PREVIEW_IMAGE;
        return new Response(previewPage(html, {
          title: `${mod.name} - SolarSim Civ mod`, description: mod.summary || `A SolarSim Civ mod by ${mod.author_name}.`,
          url: `${baseUrl}/mod/${encodeURIComponent(mod.slug)}`, image, card: shot || !mod.icon_key ? "summary_large_image" : "summary",
        }).replace(/(<title>.*) \| SolarSim Civ/, "$1"), { headers });
      }

      // --- Static Assets Fallback ---
      if (env && env.ASSETS) {
        return await env.ASSETS.fetch(request);
      }
      return err("Not found", 404);
    } catch (e) {
      return err("Internal error: " + (e?.message || "unknown"), 500);
    }
  },
};
