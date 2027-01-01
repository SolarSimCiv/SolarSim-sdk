/**
 * Cloudflare Worker for docs.solarsim.fun — SolarSim Modding SDK Documentation.
 * Serves Workers Static Assets with security headers, a live JSON search index,
 * and Not a Glitch OAuth 2 session endpoints (/auth/nag/*, /api/me, /api/logout).
 */
import { DOC_SECTIONS } from "../public/docs-data.js";

const SESSION_COOKIE = "ss_docs_session";
const FLOW_COOKIE = "ss_docs_nag_flow";
const FLOW_TTL_MS = 10 * 60 * 1000;

const SECURITY_HEADERS = {
  "X-Content-Type-Options": "nosniff",
  "X-Frame-Options": "DENY",
  "Referrer-Policy": "strict-origin-when-cross-origin",
  "Content-Security-Policy":
    "default-src 'self'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com https://accounts.notaglitch.net; font-src 'self' https://fonts.gstatic.com; script-src 'self' https://accounts.notaglitch.net; img-src 'self' data: https:; connect-src 'self' https://mods.solarsim.fun https://accounts.notaglitch.net;",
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

async function sha256Hex(text) {
  const digest = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(text));
  return [...new Uint8Array(digest)].map((b) => b.toString(16).padStart(2, "0")).join("");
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
  const parts = [
    `${name}=${encodeURIComponent(value)}`,
    "HttpOnly",
    "SameSite=Lax",
    "Path=/",
    `Max-Age=${Math.max(0, Math.floor(maxAge))}`,
  ];
  if (secure) parts.push("Secure");
  return parts.join("; ");
}

function safeReturnTo(raw) {
  if (typeof raw === "string" && raw.startsWith("/") && !raw.startsWith("//") && !raw.includes("\\") && raw.length < 1024) {
    return raw;
  }
  return "/";
}

function parseJsonSafe(raw, fallback) {
  try {
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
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

function nagUrls(env, baseUrl) {
  const accountsUrl = String(env?.ACCOUNTS_URL || "https://accounts.notaglitch.net").replace(/\/+$/, "");
  const accountsInternalUrl = String(env?.ACCOUNTS_INTERNAL_URL || accountsUrl).replace(/\/+$/, "");
  const clientId = String(env?.NAG_CLIENT_ID || "solarsim-docs");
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
  const headers = new Headers({ Location: location, "Cache-Control": "no-store" });
  for (const c of cookies) headers.append("Set-Cookie", c);
  return withSecurityHeaders(new Response(null, { status: 302, headers }));
}

function json(data, status = 200, extraHeaders = {}) {
  return withSecurityHeaders(
    new Response(JSON.stringify(data), {
      status,
      headers: { "Content-Type": "application/json", ...extraHeaders },
    })
  );
}

async function getCurrentSessionUser(request, env, baseUrl) {
  if (!env?.DB) return { user: null, expired: false };
  const rawSession = parseCookies(request).get(SESSION_COOKIE);
  if (!rawSession) return { user: null, expired: false };
  const sessionHash = await sha256Hex(rawSession);
  const now = Date.now();
  const s = await env.DB.prepare(
    `SELECT token_hash, user_id, profile_json, access_token, refresh_token, access_expires, refreshed_at, expires_at
     FROM sessions WHERE token_hash = ?`
  )
    .bind(sessionHash)
    .first();
  if (!s) return { user: null, expired: false };
  if (Number(s.expires_at) <= now) {
    await env.DB.prepare("DELETE FROM sessions WHERE token_hash = ?").bind(sessionHash).run();
    return { user: null, expired: true };
  }

  const fallbackProfile = normalizeNagProfile(parseJsonSafe(s.profile_json, null), { id: s.user_id });
  const refreshAfter = Number(env?.NAG_REFRESH_MS ?? 2 * 60 * 1000);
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
            return { user: null, expired: true };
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
        await env.DB.prepare(
          "UPDATE sessions SET profile_json = ?, access_token = ?, refresh_token = ?, access_expires = ?, refreshed_at = ? WHERE token_hash = ?"
        )
          .bind(JSON.stringify(nextProfile), access, refreshToken || null, now + expiresIn * 1000, now, sessionHash)
          .run();
        return { user: nextProfile, expired: false };
      }
    } catch {
      // Accounts unreachable: keep showing cached signed-in profile until next retry.
    }
  }
  return { user: fallbackProfile, expired: false };
}

const escHtml = (s) => String(s ?? "").replace(/[&<>"]/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;" }[c]));
/** index.html for one chapter, with its own title and link preview. Only the server can do this: nobody fetching a preview runs scripts. */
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
    const baseUrl = String(env?.PUBLIC_BASE_URL || `${url.protocol}//${url.host}`).replace(/\/+$/, "");

    if (path === "/api/logout" && request.method === "POST") {
      const { accountsUrl, clientSecret, isSecure } = nagUrls(env, baseUrl);
      const rawSession = parseCookies(request).get(SESSION_COOKIE);
      if (rawSession && env?.DB) {
        const sessionHash = await sha256Hex(rawSession);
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

    if (request.method !== "GET" && request.method !== "HEAD") {
      return json({ error: "Method not allowed" }, 405);
    }

    if (path === "/auth/nag/start") {
      const { accountsUrl, clientId, clientSecret, isSecure, callback } = nagUrls(env, baseUrl);
      if (!clientSecret || !env?.DB) return redirect("/?signin=unavailable");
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

    if (path === "/auth/nag/callback") {
      const { isSecure, callback } = nagUrls(env, baseUrl);
      const clearFlow = buildCookie(FLOW_COOKIE, "", { maxAge: 0, secure: isSecure });
      if (!env?.DB) return redirect("/?signin=unavailable", [clearFlow]);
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
        const profile = normalizeNagProfile(t.body.user);
        const rawSession = randomBase64Url(32);
        const sessionHash = await sha256Hex(rawSession);
        const sessionDays = Math.max(1, Number(env?.SESSION_DAYS || 30));
        const sessionMs = sessionDays * 86400 * 1000;
        const expiresIn = Number(t.body.expires_in) || 900;
        await env.DB.prepare(
          `INSERT INTO sessions (token_hash, user_id, profile_json, access_token, refresh_token, access_expires, refreshed_at, expires_at, created_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)`
        )
          .bind(
            sessionHash,
            profile.id,
            JSON.stringify(profile),
            t.body.access_token,
            t.body.refresh_token || null,
            now + expiresIn * 1000,
            now,
            now + sessionMs,
            now
          )
          .run();
        return redirect(returnTo, [
          clearFlow,
          buildCookie(SESSION_COOKIE, rawSession, { maxAge: sessionMs / 1000, secure: isSecure }),
        ]);
      } catch {
        return redirect("/?signin=failed", [clearFlow]);
      }
    }

    if (path === "/api/me") {
      const { isSecure } = nagUrls(env, baseUrl);
      const { user, expired } = await getCurrentSessionUser(request, env, baseUrl);
      const headers = { "Cache-Control": "no-store" };
      if (expired) headers["Set-Cookie"] = buildCookie(SESSION_COOKIE, "", { maxAge: 0, secure: isSecure });
      return json({ user }, 200, headers);
    }

    if (path === "/api/health") {
      return json({ ok: true, service: "docs.solarsim.fun", nagAuth: Boolean(env?.NAG_CLIENT_SECRET) });
    }

    if (path === "/api/search-index.json") {
      const index = DOC_SECTIONS.map((s) => ({
        id: s.id,
        group: s.group,
        title: s.title,
        summary: s.summary,
        snippet: s.body.replace(/<[^>]+>/g, " ").replace(/\s+/g, " ").trim().slice(0, 320),
      }));
      return json({ sections: index }, 200, { "Cache-Control": "public, max-age=300" });
    }

    // A chapter's own page: the same page as the front page, which opens the chapter by itself.
    const chapter = url.pathname.match(/^\/chapter\/([a-z0-9-]+)\/?$/);
    if (chapter && env?.ASSETS) {
      const html = await (await env.ASSETS.fetch(new Request(new URL("/", request.url)))).text();
      const section = DOC_SECTIONS.find((s) => s.id === chapter[1]), headers = { "Content-Type": "text/html; charset=utf-8", "Cache-Control": "no-cache" };
      return withSecurityHeaders(section
        ? new Response(previewPage(html, { title: section.title, description: section.summary, url: `https://docs.solarsim.fun/chapter/${section.id}`, image: PREVIEW_IMAGE, card: "summary_large_image" }).replace(/(<title>.*) \| SolarSim Civ/, "$1 | SolarSim Modding Docs"), { headers })
        : new Response(html, { status: 404, headers }));
    }

    if (env && env.ASSETS) {
      const assetRes = await env.ASSETS.fetch(request);
      return withSecurityHeaders(assetRes);
    }

    return json({ error: "Static assets binding unavailable" }, 500);
  },
};
