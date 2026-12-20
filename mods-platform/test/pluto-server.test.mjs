import test from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import fs from "node:fs";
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
      headers: { ...auth, "X-SolarSim-Version": "0.1.0", "X-SolarSim-Filename": "pluto_mod-0.1.0.ssmod" },
      body: fakeZip,
    });
    assert.equal(upRes.status, 201);
    const ver = await upRes.json();
    assert.equal(ver.sha256, expectedSha);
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
