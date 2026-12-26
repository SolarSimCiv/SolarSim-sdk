// Uploads go through the real checker: build it first with ./gradlew :solarsim-sandbox:checkerJar
import test, { before, after } from "node:test";
import assert from "node:assert/strict";
import { execFileSync } from "node:child_process";
import crypto from "node:crypto";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { createModsPlutoApp } from "../src/server-pluto.mjs";
import { createModChecker } from "../src/mod-check.mjs";
import { recheck } from "../src/recheck.mjs";
import { mod, modJson, signedMod, zip } from "./archive.mjs";

const jar = path.join(import.meta.dirname, "..", "checker", "mod-check.jar");
let tmp;
before(() => {
  assert.ok(fs.existsSync(jar), "Build the checker first: ./gradlew :solarsim-sandbox:checkerJar");
  tmp = fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-mods-check-"));
});
after(() => fs.rmSync(tmp, { recursive: true, force: true }));

async function site(name, options, run) {
  const dataDir = path.join(tmp, name);
  const app = createModsPlutoApp({ dataDir, publicBaseUrl: "http://127.0.0.1", currentGameVersion: "0.8.8c8.6", ...options });
  try {
    await new Promise((resolve) => app.server.listen(0, "127.0.0.1", resolve));
    const base = `http://127.0.0.1:${app.server.address().port}`;
    app.sqlite.prepare("INSERT INTO users (id, username, avatar_url, created_at) VALUES ('u1', 'Dev', '', 1)").run();
    app.sqlite.prepare("INSERT INTO api_tokens (id, user_id, name, token_hash, scopes_json, created_at) VALUES ('t1', 'u1', 'ci', ?, '[\"publish\"]', 1)").run(crypto.createHash("sha256").update("tok").digest("hex"));
    const auth = { Authorization: "Bearer tok" };
    await fetch(`${base}/v1/mods`, { method: "POST", headers: { ...auth, "Content-Type": "application/json" }, body: JSON.stringify({ slug: "good_mod", name: "Good" }) });
    const upload = async (body, headers = {}) => {
      const res = await fetch(`${base}/v1/mods/good_mod/versions`, { method: "POST", headers: { ...auth, ...headers }, body });
      return { status: res.status, ...(await res.json()) };
    };
    const stored = () => fs.readdirSync(path.join(dataDir, "artifacts"), { recursive: true, withFileTypes: true }).filter((f) => f.isFile()).length;
    const listed = () => app.sqlite.prepare("SELECT COUNT(*) AS n FROM mod_versions").get().n;
    await run({ upload, stored, listed, dataDir, sqlite: app.sqlite });
  } finally {
    await new Promise((resolve) => app.server.close(resolve));
    app.sqlite.close();
  }
}

function compiled(name, body) {
  const dir = fs.mkdtempSync(path.join(tmp, "java-"));
  fs.writeFileSync(path.join(dir, name + ".java"), `package com.example.good; public class ${name} { ${body} }`);
  execFileSync("javac", ["--release", "17", "-d", dir, path.join(dir, name + ".java")], { stdio: "pipe" });
  return [`com/example/good/${name}.class`, fs.readFileSync(path.join(dir, "com", "example", "good", name + ".class"))];
}

test("a safe mod is published with the details of its own archive", () => site("good", {}, async ({ upload, stored, listed, dataDir }) => {
  const more = { apiVersion: "0.1.2", minGameVersion: "0.8.8c8.7-snapshot3", platforms: ["desktop", "wii"], packages: ["com.example.good"], dependencies: [{ id: "library_mod", version: ">=1.2.0" }] };
  const ok = await upload(mod("good_mod", "1.0.0", more, [compiled("Fine", "public int add(int a, int b) { return Math.max(a, b); }")]), {
    "X-SolarSim-Platforms": "android", "X-SolarSim-Api-Version": "9.9.9", "X-SolarSim-Signed": "true", "X-SolarSim-Signer-Fingerprint": "FAKE",
  });
  assert.equal(ok.status, 201, ok.error);
  assert.equal(ok.version, "1.0.0");
  assert.equal(ok.apiVersion, "0.1.2");
  assert.deepEqual(ok.gameVersions, ["0.8.8c8.7-snapshot3"]);
  assert.deepEqual(ok.platforms, ["desktop", "wii"]);
  assert.deepEqual(ok.dependencies, [{ id: "library_mod", version: ">=1.2.0", optional: false }]);
  assert.equal(ok.signed, false); // whatever the uploader claims
  assert.equal(ok.signerFingerprint, null);
  assert.equal(ok.sandboxVerified, true);

  const signed = await upload(signedMod("good_mod", "1.1.0"));
  assert.equal(signed.status, 201, signed.error);
  assert.equal(signed.signed, true);
  assert.equal(signed.signerLabel, "Test key");
  assert.match(signed.signerFingerprint, /^[0-9A-F]{4}(-[0-9A-F]{4}){3}$/);

  const again = await upload(mod("good_mod", "1.0.0"));
  assert.equal(again.status, 409);
  assert.deepEqual([stored(), listed()], [2, 2]);

  // the published files can be checked again later
  const look = () => recheck({ dbFile: path.join(dataDir, "mods.db"), artifactsDir: path.join(dataDir, "artifacts"), check: createModChecker({ jar }) });
  assert.deepEqual((await look()).map((r) => [r.release, r.passed, r.notes]), [["good_mod 1.0.0", true, []], ["good_mod 1.1.0", true, []]]);
  fs.writeFileSync(path.join(dataDir, "artifacts", "mods", "good_mod", "1.0.0", "good_mod.ssmod"), mod("good_mod", "1.0.0"));
  assert.deepEqual((await look()).map((r) => r.passed), [false, true]);
}));

test("unsafe, changed and mislabelled archives are refused and leave nothing behind", () => site("bad", {}, async ({ upload, stored, listed }) => {
  const refused = async (status, why, body, headers) => {
    const r = await upload(body, headers);
    assert.equal(r.status, status, r.error);
    assert.match(r.error, why);
  };
  const pkg = { packages: ["com.example.good"] };
  await refused(422, /sandbox check.*Runtime/s, mod("good_mod", "1.0.0", pkg, [compiled("Bad", 'public void run() throws Exception { Runtime.getRuntime().exec("calc"); }')]));
  await refused(422, /sandbox check/, mod("good_mod", "1.0.0", pkg, [["classes.dex", "not code at all"]]));
  await refused(422, /can't have this package/, mod("good_mod", "1.0.0", { packages: ["java.lang"] }));
  await refused(422, /tampered/, signedMod("good_mod", "1.0.0", ([m, n]) => [m, [n[0], '{"changed":true}']]));
  await refused(422, /Zip-slip/, zip([["mod.json", modJson("good_mod", "1.0.0")], ["../../evil.txt", "x"]]));
  await refused(422, /mod\.json/, zip([["readme.txt", "hello"]]));
  await refused(422, /sandbox check/, Buffer.from([0x50, 0x4b, 3, 4, 1, 2, 3, 4]));
  await refused(422, /is the mod "other_mod"/, mod("other_mod", "1.0.0"));
  await refused(422, /is version 1\.0\.0, not 2\.0\.0/, mod("good_mod", "1.0.0"), { "X-SolarSim-Version": "2.0.0" });
  await refused(422, /version in mod\.json/, mod("good_mod", "../1"));
  await refused(422, /needs game 0\.8\.8c8\.7-snapshot3/, mod("good_mod", "1.0.0", { minGameVersion: "0.8.8c8.7-snapshot3" }), { "X-SolarSim-Game-Version": "0.8.8c8.6" });
  await refused(400, /valid ZIP/, Buffer.from("hello there"));
  assert.deepEqual([stored(), listed()], [0, 0]);
}));

test("nothing is published when the check can't run", async () => {
  await site("nojar", { checkMod: createModChecker({ jar: path.join(tmp, "missing.jar") }) }, async ({ upload, stored, listed }) => {
    assert.equal((await upload(mod("good_mod", "1.0.0"))).status, 503);
    assert.deepEqual([stored(), listed()], [0, 0]);
  });
  await site("nojava", { checkMod: createModChecker({ jar, java: "no-such-java" }) }, async ({ upload, stored }) => {
    assert.equal((await upload(mod("good_mod", "1.0.0"))).status, 503);
    assert.equal(stored(), 0);
  });
  await site("off", { checkMod: undefined, }, async ({ upload }) => assert.equal((await upload(mod("good_mod", "1.0.0"))).status, 201)); // the default is the real checker
  await site("slow", { checkMod: createModChecker({ jar, timeoutMs: 1 }) }, async ({ upload, stored }) => {
    const r = await upload(mod("good_mod", "1.0.0"));
    assert.deepEqual([r.status, stored()], [422, 0]);
    assert.match(r.error, /too long/);
  });
});

test("a release that can't be listed takes its file with it", () => site("dbfail", {}, async ({ upload, stored, sqlite }) => {
  sqlite.exec("CREATE TRIGGER no_more BEFORE INSERT ON mod_versions BEGIN SELECT RAISE(ABORT, 'full'); END");
  assert.equal((await upload(mod("good_mod", "1.0.0"))).status, 500);
  assert.equal(stored(), 0);
}));

test("checks wait for each other, and too many are turned away", async () => {
  const check = createModChecker({ jar, maxWaiting: 2 });
  const outcomes = await Promise.allSettled([1, 2, 3].map((n) => check(mod("good_mod", "1.0." + n))));
  assert.deepEqual(outcomes.map((o) => o.status), ["fulfilled", "fulfilled", "rejected"]);
  assert.equal((await check(mod("good_mod", "1.0.4"))).manifest.version, "1.0.4");
});
