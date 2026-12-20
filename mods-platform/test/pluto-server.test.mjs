import test from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import fs from "node:fs";
import http from "node:http";
import os from "node:os";
import path from "node:path";
import { createModsPlutoApp } from "../src/server-pluto.mjs";

test("pluto Node 22+ sqlite + disk adapter serves full /v1, /v2, and /amp/store.json flow", async () => {
  const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-mods-pluto-"));
  const { server, sqlite } = createModsPlutoApp({ dataDir: tmpDir, publicBaseUrl: "http://127.0.0.1" });
  try {
    await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
    const port = server.address().port;
    const base = `http://127.0.0.1:${port}`;

    // Seed user & token directly into real SQLite database
    const rawToken = "ssmod_pluto_test_token";
    const hash = crypto.createHash("sha256").update(rawToken).digest("hex");
    sqlite.prepare("INSERT INTO users (id, username, avatar_url, created_at) VALUES (?, ?, '', ?)").run("u1", "PlutoAdmin", Date.now());
    sqlite.prepare("INSERT INTO api_tokens (id, user_id, name, token_hash, scopes_json, created_at) VALUES (?, ?, 'ci', ?, '[\"publish\",\"delete\"]', ?)").run("t1", "u1", hash, Date.now());

    const auth = { Authorization: `Bearer ${rawToken}` };
    const mkRes = await fetch(`${base}/v1/mods`, {
      method: "POST",
      headers: { ...auth, "Content-Type": "application/json" },
      body: JSON.stringify({ slug: "pluto_mod", name: "Pluto Mod", summary: "SQLite test", side: "universal" }),
    });
    assert.equal(mkRes.status, 201);

    const fakeZip = Buffer.from([0x50, 0x4b, 0x03, 0x04, 9, 8, 7, 6]);
    const expectedSha = crypto.createHash("sha256").update(fakeZip).digest("hex");
    const upRes = await fetch(`${base}/v1/mods/pluto_mod/versions`, {
      method: "POST",
      headers: { ...auth, "X-SolarSim-Version": "0.1.0", "X-SolarSim-Filename": "pluto_mod-0.1.0.ssmod", "X-SolarSim-Changelog": encodeURIComponent("Release notes: α") },
      body: fakeZip,
    });
    assert.equal(upRes.status, 201);
    const ver = await upRes.json();
    assert.equal(ver.sha256, expectedSha);
    assert.equal(ver.changelog, "Release notes: α");
    assert.equal((await (await fetch(`${base}/v1/search?gameVersion=0.8.8c8.6`)).json()).total, 1);
    assert.equal((await (await fetch(`${base}/v1/search?gameVersion=0.9.0`)).json()).total, 0);
    const edit = await fetch(`${base}/v1/mods/pluto_mod`, {method:"PATCH", headers:{...auth,"Content-Type":"application/json"}, body:JSON.stringify({description:"Updated via SQLite",categories:["gameplay"]})});
    assert.equal(edit.status,200);
    assert.equal((await edit.json()).description,"Updated via SQLite");
    assert.equal((await (await fetch(`${base}/v1/search?category=gameplay`)).json()).total,1);
    assert.deepEqual(ver.gameVersions, ["0.8.8c8.6"]);
    assert.deepEqual(ver.platforms, ["android", "desktop", "server"]);

    // Desktop-only mod filtered cleanly in real SQLite
    const deskRes = await fetch(`${base}/v1/mods`, {
      method: "POST",
      headers: { ...auth, "Content-Type": "application/json" },
      body: JSON.stringify({ slug: "win_only", name: "Win Only", summary: "Desktop only", side: "client", platforms: ["desktop"] }),
    });
    assert.equal(deskRes.status, 201);
    const deskHits = await (await fetch(`${base}/v1/search?platform=desktop`)).json();
    assert.equal(deskHits.hits.length, 2);
    const srvHits = await (await fetch(`${base}/v1/search?platform=server`)).json();
    assert.equal(srvHits.hits.length, 1);
    assert.equal(srvHits.hits[0].slug, "pluto_mod");

    const ampRes = await (await fetch(`${base}/amp/store.json`)).json();
    assert.equal(ampRes.packages.length, 1);
    assert.equal(ampRes.packages[0].id, "pluto_mod");

    const dlRes = await fetch(`${base}/v1/versions/${ver.id}/download`);
    assert.equal(dlRes.status, 200);
    assert.deepEqual(Buffer.from(await dlRes.arrayBuffer()), fakeZip);

    // Confirm real SQLite persisted the download counter increment
    const modAfter = await (await fetch(`${base}/v1/mods/pluto_mod`)).json();
    assert.equal(modAfter.downloads, 1);
  } finally {
    server.close();
    sqlite.close();
    fs.rmSync(tmpDir, { recursive: true, force: true });
  }
});

test("Not a Glitch OAuth 2 PKCE flow, CSRF protection, cookie creator API, custom dbFile/artifactsDir, and logout", async () => {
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
        access_token: "nag_acc_1",
        refresh_token: "nag_ref_1",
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

  const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-plex-sim-"));
  const dbFile = path.join(tmpDir, "nested", "mods.db");
  const artifactsDir = path.join(tmpDir, "nested", "artifacts");

  await new Promise((resolve) => mockNag.listen(0, "127.0.0.1", resolve));
  const nagBase = `http://127.0.0.1:${mockNag.address().port}`;
  const { server, sqlite } = createModsPlutoApp({
    dbFile,
    artifactsDir,
    publicBaseUrl: "http://127.0.0.1",
    accountsUrl: nagBase,
    accountsInternalUrl: nagBase,
    nagClientId: "solarsim-mods",
    nagClientSecret: "test-secret",
  });

  try {
    await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
    const base = `http://127.0.0.1:${server.address().port}`;
    assert.ok(fs.existsSync(dbFile), "Custom dbFile should be created");
    assert.ok(fs.existsSync(artifactsDir), "Custom artifactsDir should be created");

    // 1. Signed-out /api/me & start OAuth flow
    const meOut = await (await fetch(`${base}/api/me`)).json();
    assert.deepEqual(meOut, { user: null });

    const startRes = await fetch(`${base}/auth/nag/start?return_to=/`, { redirect: "manual" });
    assert.equal(startRes.status, 302);
    const loc = new URL(startRes.headers.get("location"));
    assert.equal(loc.pathname, "/oauth/authorize");
    assert.equal(loc.searchParams.get("client_id"), "solarsim-mods");
    assert.equal(loc.searchParams.get("code_challenge_method"), "S256");
    const state = loc.searchParams.get("state");
    capturedChallenge = loc.searchParams.get("code_challenge");
    const flowCookie = (startRes.headers.getSetCookie?.() || [startRes.headers.get("set-cookie")])[0].split(";")[0];

    // 2. Callback without matching browser cookie must be rejected (CSRF protection)
    const csrfRes = await fetch(`${base}/auth/nag/callback?state=${encodeURIComponent(state)}&code=bad`, { redirect: "manual" });
    assert.equal(csrfRes.status, 302);
    assert.equal(csrfRes.headers.get("location"), "/?signin=expired");

    // 3. Restart flow & complete valid callback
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
    const setCookies = cbRes.headers.getSetCookie?.() || [];
    const sessCookie = setCookies.find((c) => c.startsWith("ss_mods_session=")).split(";")[0];
    assert.ok(sessCookie);
    assert.ok(flowCookie);

    // 4. Auth status & /api/me reflect signed-in NAG user with staff/owner fields
    const st = await (await fetch(`${base}/v1/auth/status`, { headers: { Cookie: sessCookie } })).json();
    assert.equal(st.nagEnabled, true);
    assert.equal(st.user.username, "Andromeda");

    const meRes = await fetch(`${base}/api/me`, { headers: { Cookie: sessCookie } });
    assert.equal(meRes.status, 200);
    assert.equal(meRes.headers.get("cache-control"), "no-store");
    const meIn = await meRes.json();
    assert.deepEqual(meIn, {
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

    // 5. Cookie-authenticated Creator Dashboard operations (create mod, upload, list mine, mint token)
    const mkMod = await fetch(`${base}/v1/mods`, {
      method: "POST",
      headers: { Cookie: sessCookie, "Content-Type": "application/json" },
      body: JSON.stringify({ slug: "dash_mod", name: "Dash Mod", summary: "Uploaded via UI", side: "client", platforms: ["android", "desktop"] }),
    });
    assert.equal(mkMod.status, 201);

    const fakeZip = Buffer.from([0x50, 0x4b, 0x03, 0x04, 1, 3, 5, 7]);
    const up = await fetch(`${base}/v1/mods/dash_mod/versions`, {
      method: "POST",
      headers: {
        Cookie: sessCookie,
        "X-SolarSim-Version": "1.2.3",
        "X-SolarSim-Game-Version": "0.8.8c8.6",
        "X-SolarSim-Platforms": "android,desktop",
        "X-SolarSim-Filename": "dash_mod-1.2.3.ssmod",
      },
      body: fakeZip,
    });
    assert.equal(up.status, 201);

    const mine = await (await fetch(`${base}/v1/my/mods`, { headers: { Cookie: sessCookie } })).json();
    assert.equal(mine.mods.length, 1);
    assert.equal(mine.mods[0].versions.length, 1);
    assert.deepEqual(mine.mods[0].platforms, ["android", "desktop"]);

    const tokRes = await fetch(`${base}/v1/tokens`, {
      method: "POST",
      headers: { Cookie: sessCookie, "Content-Type": "application/json" },
      body: JSON.stringify({ name: "CI" }),
    });
    assert.equal(tokRes.status, 201);
    const tokData = await tokRes.json();
    assert.ok(tokData.token.startsWith("ssmod_"));

    // 6. /api/logout revokes refresh token, clears cookie & invalidates session
    const lo = await fetch(`${base}/api/logout`, { method: "POST", headers: { Cookie: sessCookie } });
    assert.equal(lo.status, 200);
    assert.equal(lo.headers.get("cache-control"), "no-store");
    const loJson = await lo.json();
    assert.equal(loJson.ok, true);
    assert.ok(typeof loJson.redirect === "string" && loJson.redirect.includes("/logout?return_to="));
    const clearCookies = lo.headers.getSetCookie?.() || [lo.headers.get("set-cookie")];
    assert.ok(clearCookies.some((c) => c.startsWith("ss_mods_session=") && c.includes("Max-Age=0")));
    assert.equal(revokedToken, "nag_ref_1");

    const meAfterLo = await (await fetch(`${base}/api/me`, { headers: { Cookie: sessCookie } })).json();
    assert.deepEqual(meAfterLo, { user: null });

    const afterLo = await fetch(`${base}/v1/my/mods`, { headers: { Cookie: sessCookie } });
    assert.equal(afterLo.status, 401);
  } finally {
    server.close();
    mockNag.close();
    sqlite.close();
    fs.rmSync(tmpDir, { recursive: true, force: true });
  }
});
