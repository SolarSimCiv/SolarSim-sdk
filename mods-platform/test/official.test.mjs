// Official add-ons and source code files.
import test from "node:test";
import assert from "node:assert/strict";
import crypto from "node:crypto";
import fs from "node:fs";
import http from "node:http";
import os from "node:os";
import path from "node:path";
import { DatabaseSync } from "node:sqlite";
import { createModsPlutoApp } from "../src/server-pluto.mjs";
import { zipProblem } from "../src/zip-check.js";
import { mod, zip } from "./archive.mjs";

const sha = (bytes) => crypto.createHash("sha256").update(bytes).digest("hex");
const temp = () => fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-mods-official-"));

/** A site with a stand-in for Not a Glitch Accounts. `roles` says who is staff right now. */
async function site(run) {
  const dataDir = temp(), roles = { staff: true, author: false }, state = { roles, accountsUp: true };
  const accounts = http.createServer((req, res) => {
    const who = (req.headers.authorization || "").replace("Bearer access-", "");
    res.writeHead(state.accountsUp ? 200 : 500, { "Content-Type": "application/json" });
    res.end(JSON.stringify({ id: who, username: who, isStaff: roles[who], isOwner: false }));
  });
  await new Promise((resolve) => accounts.listen(0, "127.0.0.1", resolve));
  const accountsUrl = `http://127.0.0.1:${accounts.address().port}`;
  const checkMod = async (bytes) => {
    const text = Buffer.from(bytes).toString("latin1"), m = JSON.parse(text.slice(text.indexOf("{"), text.indexOf("}") + 1));
    return { passed: true, reasons: [], sha256: sha(bytes), signed: false, manifest: { apiVersion: "0.1.0", minGameVersion: "0.8.8c8.6", side: "universal", platforms: ["android", "desktop", "server"], dependencies: [], ...m } };
  };
  const { server, sqlite } = createModsPlutoApp({ dataDir, publicBaseUrl: "http://127.0.0.1", currentGameVersion: "0.8.8c8.6", accountsUrl, accountsInternalUrl: accountsUrl, nagClientSecret: "test", checkMod });
  try {
    await new Promise((resolve) => server.listen(0, "127.0.0.1", resolve));
    const base = `http://127.0.0.1:${server.address().port}`, now = Date.now();
    for (const who of ["author", "staff", "other"]) {
      sqlite.prepare("INSERT INTO users (id, username, avatar_url, created_at) VALUES (?, ?, '', 1)").run(who, who);
      sqlite.prepare("INSERT INTO api_tokens (id, user_id, name, token_hash, created_at) VALUES (?, ?, 'ci', ?, 1)").run(who, who, sha("token-" + who));
      sqlite.prepare("INSERT INTO sessions (token_hash, user_id, profile_json, access_token, access_expires, refreshed_at, expires_at, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, 1)")
        .run(sha("session-" + who), who, JSON.stringify({ id: who, username: who, isStaff: who === "staff" }), "access-" + who, now + 1e7, now, now + 1e7);
    }
    const token = (who) => ({ Authorization: "Bearer token-" + who }), cookie = (who) => ({ Cookie: "ss_mods_session=session-" + who });
    const call = async (method, p, body, headers = {}) => {
      const raw = Buffer.isBuffer(body);
      const res = await fetch(base + p, { method, headers: { ...(raw ? {} : { "Content-Type": "application/json" }), ...headers }, body: body === undefined ? undefined : raw ? body : JSON.stringify(body) });
      return { status: res.status, headers: res.headers, bytes: Buffer.from(await res.arrayBuffer()), get text() { return this.bytes.toString(); }, get json() { return JSON.parse(this.text); } };
    };
    const files = () => fs.readdirSync(path.join(dataDir, "artifacts"), { recursive: true, withFileTypes: true }).filter((f) => f.isFile()).length;
    await run({ call, token, cookie, sqlite, files, state });
  } finally {
    await new Promise((resolve) => server.close(resolve));
    await new Promise((resolve) => accounts.close(resolve));
    sqlite.close();
    fs.rmSync(dataDir, { recursive: true, force: true });
  }
}

test("nothing an author or uploader sends can claim the official label", () => site(async ({ call, token, cookie }) => {
  const claims = { official: true, featured: true, is_official: 1, projectMeta: { official: true } };
  const made = await call("POST", "/v1/mods", { slug: "fake_mod", name: "Fake", ...claims }, token("author"));
  assert.equal(made.status, 201);
  assert.equal(made.json.official, false);

  const up = await call("POST", "/v1/mods/fake_mod/versions?official=1", mod("fake_mod", "1.0.0", { official: true }), { ...token("author"), "X-SolarSim-Official": "true" });
  assert.equal(up.status, 201, up.text);
  assert.equal((await call("PATCH", "/v1/mods/fake_mod", { summary: "Edited", ...claims }, token("author"))).status, 200);
  assert.equal((await call("PATCH", `/v1/mods/fake_mod/versions/${up.json.id}`, { changelog: "x", ...claims }, token("author"))).status, 200);
  for (const tag of ["Official", "official add-on", "SolarSim (OFFICIAL)"]) {
    assert.equal((await call("PATCH", "/v1/mods/fake_mod", { categories: [tag] }, token("author"))).status, 400);
    assert.equal((await call("PATCH", "/v1/mods/fake_mod", { projectMeta: { featuredTags: [tag] } }, token("author"))).status, 400);
    assert.equal((await call("POST", "/v1/mods", { slug: "tagged", name: "T", categories: [tag] }, token("author"))).status, 400);
  }
  assert.equal((await call("PATCH", "/v1/mods/fake_mod", { categories: ["unofficial"] }, token("author"))).status, 200);
  // the label's own address: not signed in, tokens (a staff member's too), and the author's session
  for (const [headers, status] of [[{}, 401], [token("author"), 401], [token("staff"), 401], [cookie("author"), 403], [cookie("other"), 403]]) {
    assert.equal((await call("PATCH", "/v1/mods/fake_mod/official", { official: true }, headers)).status, status);
  }
  assert.equal((await call("GET", "/v1/mods/fake_mod")).json.official, false);
  assert.equal((await call("GET", "/v1/search?official=1")).json.total, 0);
}));

test("staff can set and remove the label, and only while they are staff", () => site(async ({ call, token, cookie, sqlite, state }) => {
  for (const slug of ["add_on", "community"]) await call("POST", "/v1/mods", { slug, name: slug }, token("author"));
  const set = (official) => call("PATCH", "/v1/mods/add_on/official", { official }, cookie("staff"));
  const label = async () => (await call("GET", "/v1/mods/add_on")).json.official;
  assert.equal((await set("yes")).status, 400);
  const updated = sqlite.prepare("SELECT updated_at AS t FROM mods WHERE slug = 'add_on'").get().t;
  assert.deepEqual((await set(true)).json, { slug: "add_on", official: true });
  assert.equal(await label(), true);
  assert.equal(sqlite.prepare("SELECT updated_at AS t FROM mods WHERE slug = 'add_on'").get().t, updated);

  const found = async (q) => { const d = (await call("GET", "/v1/search?sort=name" + q)).json; return [d.total, ...d.hits.map((m) => m.slug + ":" + m.official)]; };
  assert.deepEqual(await found(""), [2, "add_on:true", "community:false"]);
  assert.deepEqual(await found("&official=1"), [1, "add_on:true"]);
  assert.deepEqual(await found("&official=0"), [1, "community:false"]);

  // an edit by the author, who isn't staff, neither removes nor changes it
  assert.equal((await call("PATCH", "/v1/mods/add_on", { name: "New name", official: false }, token("author"))).json.official, true);
  assert.equal((await call("PATCH", "/v1/mods/add_on/official", { official: false }, cookie("author"))).status, 403);
  assert.equal(await label(), true);

  // the saved profile still says staff, but Accounts is asked each time
  state.accountsUp = false;
  assert.equal((await set(false)).status, 503);
  state.accountsUp = true;
  state.roles.staff = false;
  assert.equal((await set(false)).status, 403);
  assert.equal(await label(), true);
  state.roles.staff = true;
  assert.equal((await set(false)).status, 200);
  assert.equal(await label(), false);
}));

test("source code is offered to people and never where a game looks for a download", () => site(async ({ call, token, sqlite, files }) => {
  await call("POST", "/v1/mods", { slug: "open_mod", name: "Open" }, token("author"));
  const archive = mod("open_mod", "1.0.0"), v = (await call("POST", "/v1/mods/open_mod/versions", archive, token("author"))).json;
  const source = zip([["README.md", "# Open mod"], ["src/Main.java", "class Main {}"]]), at = `/v1/mods/open_mod/versions/${v.id}/source`;

  // every address that current and older games, server consoles, AMP and Modrinth launchers read
  const addresses = ["/v1/search?limit=25", "/v1/search?limit=25&platform=desktop", "/v1/search?platform=android&limit=20&gameVersion=0.8.8c8.6", "/v1/mods/open_mod", "/v1/mods/open_mod?gameVersion=0.8.8c8.6",
    "/v1/versions/" + v.id, "/v2/search", "/v2/project/open_mod", "/v2/project/open_mod/version", "/v2/version/" + v.id, "/v2/version_file/" + sha(archive), "/amp/store.json"];
  const read = async () => { const out = {}; for (const a of addresses) { const r = await call("GET", a); assert.equal(r.status, 200, a); out[a] = r.json; } return out; };
  const before = await read();
  assert.equal((await call("GET", `/v1/versions/${v.id}/source`)).status, 404);

  assert.equal((await call("POST", at, source)).status, 401);
  assert.equal((await call("POST", at, source, token("other"))).status, 403);
  const added = await call("POST", at, source, token("author"));
  assert.equal(added.status, 201, added.text);
  const listed = { name: "open_mod-1.0.0-source.zip", size: source.length, sha256: sha(source), url: `/v1/versions/${v.id}/source` };
  assert.deepEqual(added.json.sourceCode, listed);
  assert.deepEqual(await read(), before);

  const [release] = (await call("GET", "/v1/mods/open_mod/versions")).json.versions;
  assert.deepEqual(release.sourceCode, listed);
  assert.deepEqual([release.fileName, release.sha256, release.downloadUrl], [v.fileName, sha(archive), v.downloadUrl]);
  assert.equal((await call("GET", "/v2/version_file/" + sha(source))).status, 404);

  const got = await call("GET", listed.url);
  assert.deepEqual(got.bytes, source);
  assert.equal(got.headers.get("content-type"), "application/zip");
  assert.match(got.headers.get("content-disposition"), /attachment; filename="open_mod-1\.0\.0-source\.zip"/);
  assert.equal(sqlite.prepare("SELECT m.downloads + v.downloads AS n FROM mods m JOIN mod_versions v ON v.mod_id = m.id").get().n, 0);
  assert.deepEqual((await call("GET", v.downloadUrl)).bytes, archive);

  // a new file replaces the old one, and files go with their release
  const newer = zip([["README.md", "# Newer"]]);
  assert.equal((await call("POST", at, newer, token("author"))).json.sourceCode.sha256, sha(newer));
  assert.equal(files(), 2);
  assert.equal((await call("DELETE", at, undefined, token("other"))).status, 403);
  assert.equal((await call("DELETE", at, undefined, token("author"))).status, 200);
  assert.equal(files(), 1);
  await call("POST", at, source, token("author"));
  assert.equal((await call("DELETE", `/v1/mods/open_mod/versions/${v.id}`, undefined, token("author"))).status, 200);
  assert.equal(files(), 0);
  const v2 = (await call("POST", "/v1/mods/open_mod/versions", archive, token("author"))).json;
  assert.equal((await call("POST", `/v1/mods/open_mod/versions/${v2.id}/source`, source, token("author"))).status, 201);
  assert.equal((await call("DELETE", "/v1/mods/open_mod", undefined, token("author"))).status, 200);
  assert.equal(files(), 0);
  assert.equal(sqlite.prepare("SELECT COUNT(*) AS n FROM mod_version_files").get().n, 0);
}));

test("only a normal ZIP within the limit is kept as source code", () => site(async ({ call, token, files }) => {
  await call("POST", "/v1/mods", { slug: "open_mod", name: "Open" }, token("author"));
  const v = (await call("POST", "/v1/mods/open_mod/versions", mod("open_mod", "1.0.0"), token("author"))).json;
  const send = (body) => call("POST", `/v1/mods/open_mod/versions/${v.id}/source`, body, token("author"));
  for (const bad of [Buffer.from("not a zip"), Buffer.from("MZ" + "x".repeat(100)), zip([["../evil", "x"]])]) assert.equal((await send(bad)).status, 422);
  assert.equal((await send(Buffer.alloc(32 * 1024 * 1024 + 1))).status, 413);
  assert.equal(files(), 1);
}));

test("zip check", () => {
  const good = zip([["a.txt", "hello"], ["dir/b.txt", ""]]), at = good.indexOf(Buffer.from([0x50, 0x4b, 1, 2]));
  const change = (fn) => { const b = Buffer.from(good); fn(b); return zipProblem(b); };
  assert.equal(zipProblem(good), null);
  for (const name of ["/a", "C:/a", "a\\b", "a//b", "./a", "a/../b", "a\0b", ""]) assert.match(zipProblem(zip([[name, "x"]])), /unsafe/, name);
  assert.match(zipProblem(zip([["A.txt", "x"], ["a.txt", "y"]])), /twice/);
  assert.match(zipProblem(zip([])), /isn't a ZIP/);
  assert.match(zipProblem(Buffer.concat([good, Buffer.from("x")])), /added after/);
  assert.match(zipProblem(good.subarray(0, good.length - 5)), /cut off/);
  assert.match(change((b) => b.writeUInt16LE(1, at + 8)), /encrypted/);
  assert.match(change((b) => b.writeUInt16LE(99, at + 10)), /compression/);
  assert.match(change((b) => b.writeUInt32LE(0xa1ff0000, at + 38)), /symbolic/);
  assert.match(change((b) => b.writeUInt32LE(0xfffffff0, at + 24)), /unpacks/);
  assert.match(change((b) => b.write("z", 30)), /don't match/);
  assert.match(change((b) => b.writeUInt32LE(5, at + 42)), /don't match/);
  assert.match(zipProblem(zip(Array.from({ length: 5001 }, (_, i) => ["f" + i, ""]))), /more than 5000/);
});

test("a database from before the update keeps its mods, and gets the label once", () => {
  const dataDir = temp(), dbFile = path.join(dataDir, "mods.db");
  try {
    const old = new DatabaseSync(dbFile);
    old.exec(fs.readFileSync(path.join(import.meta.dirname, "..", "migrations", "0001_initial.sql"), "utf8"));
    old.exec("INSERT INTO users VALUES ('u', 'U', '', 1); INSERT INTO mods (id, slug, name, author_id, author_name, created_at, updated_at) VALUES ('m', 'old_mod', 'Old', 'u', 'U', 1, 1)");
    old.close();
    for (let start = 0; start < 2; start++) {
      const { sqlite } = createModsPlutoApp({ dataDir });
      assert.equal(sqlite.prepare("SELECT official FROM mods WHERE slug = 'old_mod'").get().official, start);
      assert.equal(sqlite.prepare("SELECT COUNT(*) AS n FROM mod_version_files").get().n, 0);
      sqlite.exec("UPDATE mods SET official = 1"); // must survive the next start
      sqlite.close();
    }
  } finally { fs.rmSync(dataDir, { recursive: true, force: true }); }
});
