import test from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import worker from "../src/worker.js";
import { compareGameVersions, runsOn } from "../src/game-versions.js";

function createMockEnv() {
  const tables = { users: [], mods: [], mod_versions: [], api_tokens: [] };
  const r2 = new Map();

  const DB = {
    prepare(sql) {
      let args = [];
      return {
        bind(...a) { args = a; return this; },
        async first() {
          const all = await this.all();
          return all.results[0] || null;
        },
        async all() {
          if (sql.includes("FROM api_tokens t JOIN users u")) {
            const tok = tables.api_tokens.find((t) => t.token_hash === args[0] && !t.revoked_at);
            if (!tok) return { results: [] };
            const u = tables.users.find((x) => x.id === tok.user_id);
            return { results: [{ id: tok.id, user_id: tok.user_id, token_hash: tok.token_hash, scopes_json: tok.scopes_json, username: u.username, avatar_url: u.avatar_url }] };
          }
          if (sql.startsWith("SELECT COUNT(*) AS n FROM mods")) {
            let list = [...tables.mods];
            for (const a of args) {
              if (typeof a === "string" && a.startsWith('%"') && a.endsWith('"%')) {
                const needle = a.slice(1, -1).toLowerCase();
                list = list.filter((m) => (m.platforms_json || "").toLowerCase().includes(needle) || (m.categories_json || "").toLowerCase().includes(needle));
              } else if (typeof a === "string" && a.startsWith("%") && a.endsWith("%")) {
                const needle = a.slice(1, -1);
                list = list.filter((m) => m.name.toLowerCase().includes(needle) || m.slug.toLowerCase().includes(needle) || m.summary.toLowerCase().includes(needle));
              }
            }
            return { results: [{ n: list.length }] };
          }
          if (sql.includes("FROM mods m WHERE")) {
            let list = [...tables.mods];
            for (const a of args) {
              if (typeof a === "string" && a.startsWith('%"') && a.endsWith('"%')) {
                const needle = a.slice(1, -1).toLowerCase();
                list = list.filter((m) => (m.platforms_json || "").toLowerCase().includes(needle) || (m.categories_json || "").toLowerCase().includes(needle));
              } else if (typeof a === "string" && a.startsWith("%") && a.endsWith("%")) {
                const needle = a.slice(1, -1);
                list = list.filter((m) => m.name.toLowerCase().includes(needle) || m.slug.toLowerCase().includes(needle) || m.summary.toLowerCase().includes(needle));
              }
            }
            return { results: list };
          }
          if (sql.includes("SELECT * FROM mods WHERE slug = ? OR id = ?")) {
            return { results: tables.mods.filter((m) => m.slug === args[0] || m.id === args[1]) };
          }
          if (sql.includes("SELECT id FROM mods WHERE slug = ?")) {
            return { results: tables.mods.filter((m) => m.slug === args[0]) };
          }
          if (sql.includes("SELECT * FROM mods WHERE id = ?")) {
            return { results: tables.mods.filter((m) => m.id === args[0]) };
          }
          if (sql.includes("SELECT slug FROM mods WHERE id = ?")) {
            return { results: tables.mods.filter((m) => m.id === args[0]) };
          }
          if (sql.includes("SELECT * FROM mod_versions WHERE mod_id = ?")) {
            return { results: tables.mod_versions.filter((v) => v.mod_id === args[0]).sort((a, b) => b.created_at - a.created_at) };
          }
          if (sql.includes("SELECT * FROM mod_versions WHERE id = ? AND mod_id = ?")) {
            return { results: tables.mod_versions.filter((v) => v.id === args[0] && v.mod_id === args[1]) };
          }
          if (sql.includes("SELECT * FROM mod_versions WHERE id = ?")) {
            return { results: tables.mod_versions.filter((v) => v.id === args[0]) };
          }
          if (sql.includes("SELECT * FROM mod_versions WHERE sha256 = ? OR sha512 = ?")) {
            return { results: tables.mod_versions.filter((v) => v.sha256 === args[0] || v.sha512 === args[1]) };
          }
          if (sql.includes("SELECT id, r2_key FROM mod_versions WHERE mod_id = ?")) {
            return { results: tables.mod_versions.filter((v) => v.mod_id === args[0]) };
          }
          return { results: [] };
        },
        async run() {
          if (sql.startsWith("INSERT INTO mods")) {
            tables.mods.push({
              id: args[0], slug: args[1], name: args[2], summary: args[3], description_md: args[4],
              side: args[5], platforms_json: args[6], categories_json: args[7], author_id: args[8], author_name: args[9],
              license: args[10], source_url: args[11], downloads: 0, featured: 0, status: "published",
              created_at: args[12], updated_at: args[13],
            });
          } else if (sql.startsWith("INSERT INTO mod_versions")) {
            tables.mod_versions.push({
              id: args[0], mod_id: args[1], version: args[2], api_version: args[3], game_versions_json: args[4],
              platforms_json: args[5], changelog_md: args[6], file_name: args[7], r2_key: args[8], file_size: args[9],
              sha256: args[10], sha512: args[11], signed: args[12], signer_fingerprint: args[13], signer_label: args[14],
              sandbox_verified: 1, dependencies_json: args[15], downloads: 0, created_at: args[16],
            });
          } else if (sql.startsWith("UPDATE mods SET name = ?")) {
            const m = tables.mods.find(x => x.id === args[7]); if(m) Object.assign(m,{name:args[0],summary:args[1],description_md:args[2],license:args[3],source_url:args[4],categories_json:args[5],updated_at:args[6]});
          } else if (sql.startsWith("UPDATE mod_versions SET downloads = downloads + 1")) {
            const v = tables.mod_versions.find((x) => x.id === args[0]);
            if (v) v.downloads++;
          } else if (sql.startsWith("UPDATE mods SET downloads = downloads + 1")) {
            const m = tables.mods.find((x) => x.id === args[0]);
            if (m) m.downloads++;
          } else if (sql.startsWith("DELETE FROM mod_versions WHERE id = ?")) {
            tables.mod_versions = tables.mod_versions.filter((v) => v.id !== args[0]);
          } else if (sql.startsWith("DELETE FROM mods WHERE id = ?")) {
            tables.mods = tables.mods.filter((m) => m.id !== args[0]);
          }
          return { success: true };
        },
      };
    },
  };

  const MODS_BUCKET = {
    async put(key, bytes) { r2.set(key, new Uint8Array(bytes)); },
    async get(key) {
      const b = r2.get(key);
      return b ? { body: b } : null;
    },
    async delete(key) { r2.delete(key); },
  };

  const rawToken = "ssmod_test_token_123";
  const hash = crypto.createHash("sha256").update(rawToken).digest("hex");
  tables.users.push({ id: "u1", username: "Andromeda", avatar_url: "" });
  tables.api_tokens.push({ id: "t1", user_id: "u1", token_hash: hash, scopes_json: '["publish","delete"]', revoked_at: null });

  // The real check is tested in upload-check.test.mjs.
  const CHECK_MOD = async (bytes) => ({
    passed: true, reasons: [], sha256: crypto.createHash("sha256").update(bytes).digest("hex"),
    signed: true, signerFingerprint: "AB12-CD34", signerLabel: null,
    manifest: { id: "antimatter", version: "1.0.0", apiVersion: "0.1.0", minGameVersion: "0.8.8c8.6", side: "universal", platforms: ["android", "desktop", "server"], dependencies: [] },
  });
  return { env: { DB, MODS_BUCKET, CHECK_MOD, PUBLIC_BASE_URL: "https://mods.solarsim.fun" }, rawToken, r2, tables };
}

test("full lifecycle: auth guard, publish, upload, v1/v2/AMP search, hash lookup, stream download, delete", async () => {
  const { env, rawToken, r2 } = createMockEnv();
  const authHeaders = { Authorization: `Bearer ${rawToken}` };

  // Unauthenticated create rejected
  const unauth = await worker.fetch(new Request("https://mods.solarsim.fun/v1/mods", { method: "POST", body: "{}" }), env);
  assert.equal(unauth.status, 401);

  // Create project
  const createRes = await worker.fetch(
    new Request("https://mods.solarsim.fun/v1/mods", {
      method: "POST",
      headers: { ...authHeaders, "Content-Type": "application/json" },
      body: JSON.stringify({ slug: "antimatter", name: "Antimatter Frontier", summary: "Adds antimatter!", side: "universal", categories: ["content"] }),
    }),
    env
  );
  assert.equal(createRes.status, 201);

  // Upload minimal ZIP archive
  const fakeZip = new Uint8Array([0x50, 0x4b, 0x03, 0x04, 1, 2, 3, 4]);
  const expectedSha256 = crypto.createHash("sha256").update(fakeZip).digest("hex");
  const upRes = await worker.fetch(
    new Request("https://mods.solarsim.fun/v1/mods/antimatter/versions", {
      method: "POST",
      headers: { ...authHeaders, "X-SolarSim-Version": "1.0.0", "X-SolarSim-Filename": "antimatter-1.0.0.ssmod", "X-SolarSim-Signed": "true", "X-SolarSim-Signer-Fingerprint": "AB12-CD34", "X-SolarSim-Changelog": encodeURIComponent("New feature ✨") },
      body: fakeZip,
    }),
    env
  );
  assert.equal(upRes.status, 201);
  const ver = await upRes.json();
  assert.equal(ver.sha256, expectedSha256);
  assert.equal(ver.changelog, "New feature ✨");
  const match = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?gameVersion=0.8.8c8.6"), env)).json(); assert.equal(match.total, 1);
  const missing = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?gameVersion=0.8.8c8.5"), env)).json(); assert.equal(missing.total, 0);
  const editUrl = "https://mods.solarsim.fun/v1/mods/antimatter";
  assert.equal((await worker.fetch(new Request(editUrl,{method:"PATCH",body:"{}"}),env)).status,401);
  const editRes = await worker.fetch(new Request(editUrl,{method:"PATCH",headers:{...authHeaders,"Content-Type":"application/json"},body:JSON.stringify({description:"Updated overview"})}),env); assert.equal(editRes.status,200); assert.equal((await editRes.json()).description,"Updated overview");

  // Native v1 search & platform filter
  const s1 = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?q=antimatter"), env)).json();
  assert.equal(s1.hits.length, 1);
  assert.equal(s1.hits[0].slug, "antimatter");
  assert.deepEqual(s1.hits[0].platforms, ["android", "desktop", "server"]);
  assert.deepEqual(ver.gameVersions, ["0.8.8c8.6"]);

  // Create desktop-only mod & verify platform filtering
  const deskRes = await worker.fetch(
    new Request("https://mods.solarsim.fun/v1/mods", {
      method: "POST",
      headers: { ...authHeaders, "Content-Type": "application/json" },
      body: JSON.stringify({ slug: "desk_hud", name: "Desktop HUD", summary: "Desktop only", side: "client", platforms: ["desktop"] }),
    }),
    env
  );
  assert.equal(deskRes.status, 201);
  const sDesk = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?platform=desktop"), env)).json();
  assert.equal(sDesk.hits.length, 2);
  const sAnd = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?platform=android"), env)).json();
  assert.equal(sAnd.hits.length, 1);
  assert.equal(sAnd.hits[0].slug, "antimatter");

  // Create console & Apple declarative mod & verify granular platform filtering
  const wiiRes = await worker.fetch(
    new Request("https://mods.solarsim.fun/v1/mods", {
      method: "POST",
      headers: { ...authHeaders, "Content-Type": "application/json" },
      body: JSON.stringify({
        slug: "console_pack",
        name: "Console Data Pack",
        summary: "Declarative data + rules for consoles & iDevices",
        side: "universal",
        platforms: ["ios", "tvos", "xbox", "vita", "wii"],
      }),
    }),
    env
  );
  assert.equal(wiiRes.status, 201);
  const sWii = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?platform=wii"), env)).json();
  assert.equal(sWii.hits.length, 1);
  assert.equal(sWii.hits[0].slug, "console_pack");
  const sIos = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/search?platform=ios"), env)).json();
  assert.equal(sIos.hits.length, 1);
  assert.equal(sIos.hits[0].slug, "console_pack");

  // Modrinth v2 search & hash lookup (for AMP Store Beta)
  const s2 = await (await worker.fetch(new Request("https://mods.solarsim.fun/v2/search?query=antimatter"), env)).json();
  assert.equal(s2.total_hits, 1);
  assert.equal(s2.hits[0].loaders[0], "solarsim");
  assert.equal(s2.hits[0].client_side, "required");
  assert.equal(s2.hits[0].server_side, "required");

  const byHash = await (await worker.fetch(new Request(`https://mods.solarsim.fun/v2/version_file/${expectedSha256}`), env)).json();
  assert.equal(byHash.id, ver.id);
  assert.equal(byHash.files[0].hashes.sha256, expectedSha256);

  // AMP Store (Beta) catalog
  const amp = await (await worker.fetch(new Request("https://mods.solarsim.fun/amp/store.json"), env)).json();
  assert.equal(amp.packages.length, 1);
  assert.equal(amp.packages[0].installPath, "solarsim-server-data/mods/");
  assert.equal(amp.packages[0].sha256, expectedSha256);

  // Stream download & increment counters
  const dl = await worker.fetch(new Request(`https://mods.solarsim.fun/v1/versions/${ver.id}/download`), env);
  assert.equal(dl.status, 200);
  assert.equal(dl.headers.get("X-SolarSim-SHA256"), expectedSha256);
  const dlBytes = new Uint8Array(await dl.arrayBuffer());
  assert.deepEqual(dlBytes, fakeZip);

  const afterDl = await (await worker.fetch(new Request("https://mods.solarsim.fun/v1/mods/antimatter"), env)).json();
  assert.equal(afterDl.downloads, 1);

  // Author delete removes R2 artifact & D1 rows
  const delRes = await worker.fetch(new Request("https://mods.solarsim.fun/v1/mods/antimatter", { method: "DELETE", headers: authHeaders }), env);
  assert.equal(delRes.status, 200);
  assert.equal(r2.size, 0);
});

test("game versions are ordered with hotfixes after and snapshots before their release", () => {
  const order = ["0.8.8", "0.8.8c8", "0.8.8c8.6", "0.8.8c8.6-1", "0.8.8c8.7-snapshot1", "0.8.8c8.7-snapshot2", "0.8.8c8.7-snapshot10", "0.8.8c8.7", "0.8.8c8.10", "0.9.0"];
  for (let i = 1; i < order.length; i++) assert.ok(compareGameVersions(order[i - 1], order[i]) < 0, order[i - 1] + " < " + order[i]);
  assert.ok(runsOn(["0.8.8c8.6"], "Alpha 0.8.8c8.7-snapshot2"));
  assert.ok(!runsOn(["0.8.8c8.7-snapshot2"], "0.8.8c8.7-snapshot1"));
  assert.ok(runsOn(["custom"], "custom") && !runsOn(["custom"], "0.8.8c8.6") && !runsOn(["0.8.8c8.6"], "custom") && !runsOn(null, "0.8.8c8.6"));
});
