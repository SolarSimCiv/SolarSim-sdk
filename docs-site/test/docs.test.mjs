import test from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import fs from "node:fs";
import http from "node:http";
import os from "node:os";
import path from "node:path";
import worker from "../src/worker.js";
import { DOC_SECTIONS } from "../public/docs-data.js";
import { createDocsPlutoApp } from "../src/server-pluto.mjs";

test("docs worker serves health, search index, and security headers", async () => {
  const health = await worker.fetch(new Request("https://docs.solarsim.fun/api/health"), {});
  assert.equal(health.status, 200);
  assert.equal(health.headers.get("X-Content-Type-Options"), "nosniff");
  assert.equal(health.headers.get("X-Frame-Options"), "DENY");
  const csp = health.headers.get("Content-Security-Policy") || "";
  assert.match(csp, /script-src[^;]*https:\/\/accounts\.notaglitch\.net/);
  assert.match(csp, /style-src[^;]*https:\/\/accounts\.notaglitch\.net/);
  assert.match(csp, /connect-src[^;]*https:\/\/accounts\.notaglitch\.net/);
  const hJson = await health.json();
  assert.equal(hJson.ok, true);

  const idx = await worker.fetch(new Request("https://docs.solarsim.fun/api/search-index.json"), {});
  assert.equal(idx.status, 200);
  const body = await idx.json();
  assert.deepEqual(body.sections.map(s => s.id), DOC_SECTIONS.map(s => s.id));
  assert.equal(new Set(body.sections.map(s => s.id)).size, body.sections.length);
  assert.ok(body.sections.some((s) => s.id === "events"));
  assert.ok(body.sections.some((s) => s.id === "client-ui-audio"));
  assert.ok(body.sections.some((s) => s.id === "registry-resources"));
  assert.ok(body.sections.some((s) => s.id === "sandbox"));
  assert.ok(body.sections.some((s) => s.id === "mods-api"));
  assert.ok(body.sections.some((s) => s.id === "people"));
  assert.ok(body.sections.some((s) => s.id === "cities-and-family"));
  assert.ok(body.sections.some((s) => s.id === "server-amp"));

  const post = await worker.fetch(new Request("https://docs.solarsim.fun/api/health", { method: "POST" }), {});
  assert.equal(post.status, 405);
});

test("docs pluto server handles Not a Glitch OAuth 2 PKCE, /api/me, CSRF, and /api/logout", async () => {
  let capturedChallenge = null;
  let lastBasicAuth = null;
  let revokedToken = null;
  const mockNag = http.createServer(async (req, res) => {
    const chunks = [];
    for await (const c of req) chunks.push(c);
    const body = new URLSearchParams(Buffer.concat(chunks).toString("utf8"));
    if (req.url === "/oauth/token" && req.method === "POST") {
      lastBasicAuth = req.headers.authorization;
      const verifier = body.get("code_verifier");
      const actualChallenge = crypto.createHash("sha256").update(verifier).digest("base64url");
      if (actualChallenge !== capturedChallenge) {
        res.writeHead(400, { "Content-Type": "application/json" });
        return res.end(JSON.stringify({ error: "invalid_grant" }));
      }
      res.writeHead(200, { "Content-Type": "application/json" });
      return res.end(JSON.stringify({
        access_token: "nag_docs_acc_1",
        refresh_token: "nag_docs_ref_1",
        expires_in: 900,
        user: {
          id: "nag_u42",
          username: "Andromeda",
          avatarUrl: "https://cdn.example/a.png",
          isStaff: true,
          isOwner: true,
          staffTitle: "Owner",
          staffColor: "#6b1994",
        },
      }));
    }
    if (req.url === "/oauth/revoke" && req.method === "POST") {
      revokedToken = body.get("token");
      res.writeHead(200, { "Content-Type": "application/json" });
      return res.end("{}");
    }
    res.writeHead(404);
    res.end();
  });

  const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-docs-oauth-"));
  await new Promise((resolve) => mockNag.listen(0, "127.0.0.1", resolve));
  const nagBase = `http://127.0.0.1:${mockNag.address().port}`;
  const { server, sqlite } = createDocsPlutoApp({
    dataDir: tmpDir,
    publicBaseUrl: "http://127.0.0.1",
    accountsUrl: nagBase,
    accountsInternalUrl: nagBase,
    nagClientId: "solarsim-docs",
    nagClientSecret: "test-docs-secret",
  });

  try {
    await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
    const base = `http://127.0.0.1:${server.address().port}`;

    // 1. Signed-out /api/me
    const meOut = await (await fetch(`${base}/api/me`)).json();
    assert.deepEqual(meOut, { user: null });

    // 2. Start OAuth flow
    const startRes = await fetch(`${base}/auth/nag/start?return_to=/`, { redirect: "manual" });
    assert.equal(startRes.status, 302);
    const loc = new URL(startRes.headers.get("location"));
    assert.equal(loc.pathname, "/oauth/authorize");
    assert.equal(loc.searchParams.get("client_id"), "solarsim-docs");
    assert.equal(loc.searchParams.get("code_challenge_method"), "S256");
    const state = loc.searchParams.get("state");
    capturedChallenge = loc.searchParams.get("code_challenge");
    const flowCookie = (startRes.headers.getSetCookie?.() || [startRes.headers.get("set-cookie")])[0].split(";")[0];

    // 3. CSRF rejection without flow cookie
    const csrfRes = await fetch(`${base}/auth/nag/callback?state=${encodeURIComponent(state)}&code=bad`, { redirect: "manual" });
    assert.equal(csrfRes.status, 302);
    assert.equal(csrfRes.headers.get("location"), "/?signin=expired");

    // 4. Valid flow & callback
    const start2 = await fetch(`${base}/auth/nag/start?return_to=/`, { redirect: "manual" });
    const loc2 = new URL(start2.headers.get("location"));
    const state2 = loc2.searchParams.get("state");
    capturedChallenge = loc2.searchParams.get("code_challenge");
    const flowCookie2 = (start2.headers.getSetCookie?.() || [start2.headers.get("set-cookie")])[0].split(";")[0];

    const cbRes = await fetch(`${base}/auth/nag/callback?state=${encodeURIComponent(state2)}&code=good_code`, {
      redirect: "manual",
      headers: { Cookie: flowCookie2 },
    });
    assert.equal(cbRes.status, 302);
    assert.equal(cbRes.headers.get("location"), "/");
    assert.ok(lastBasicAuth && lastBasicAuth.startsWith("Basic "));
    assert.ok(flowCookie);
    const setCookies = cbRes.headers.getSetCookie?.() || [];
    const sessCookie = setCookies.find((c) => c.startsWith("ss_docs_session=")).split(";")[0];
    assert.ok(sessCookie);

    // 5. /api/me returns normalized NAG profile with staff/owner fields
    const meRes = await fetch(`${base}/api/me`, { headers: { Cookie: sessCookie } });
    assert.equal(meRes.status, 200);
    assert.equal(meRes.headers.get("cache-control"), "no-store");
    assert.deepEqual(await meRes.json(), {
      user: {
        id: "nag_u42",
        sub: "nag_u42",
        username: "Andromeda",
        avatarUrl: "https://cdn.example/a.png",
        isStaff: true,
        isOwner: true,
        staffTitle: "Owner",
        staffColor: "#6b1994",
      },
    });

    // 6. /api/logout revokes token, clears cookie, ends session
    const lo = await fetch(`${base}/api/logout`, { method: "POST", headers: { Cookie: sessCookie } });
    assert.equal(lo.status, 200);
    assert.equal(lo.headers.get("cache-control"), "no-store");
    const loJson = await lo.json();
    assert.equal(loJson.ok, true);
    assert.ok(typeof loJson.redirect === "string" && loJson.redirect.includes("/logout?return_to="));
    const clearCookies = lo.headers.getSetCookie?.() || [lo.headers.get("set-cookie")];
    assert.ok(clearCookies.some((c) => c.startsWith("ss_docs_session=") && c.includes("Max-Age=0")));
    assert.equal(revokedToken, "nag_docs_ref_1");

    const meAfterLo = await (await fetch(`${base}/api/me`, { headers: { Cookie: sessCookie } })).json();
    assert.deepEqual(meAfterLo, { user: null });
  } finally {
    server.close();
    mockNag.close();
    sqlite.close();
    fs.rmSync(tmpDir, { recursive: true, force: true });
  }
});
