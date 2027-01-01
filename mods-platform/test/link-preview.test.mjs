import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { createModsPlutoApp } from "../src/server-pluto.mjs";

test("every mod has a page with its own title and link preview", async () => {
  const dir = fs.mkdtempSync(path.join(os.tmpdir(), "solarsim-mods-preview-"));
  const { server, sqlite } = createModsPlutoApp({ dataDir: dir, publicBaseUrl: "https://mods.solarsim.fun" });
  try {
    await new Promise((r) => server.listen(0, "127.0.0.1", r));
    const get = async (p) => { const r = await fetch(`http://127.0.0.1:${server.address().port}${p}`); return { status: r.status, html: await r.text() }; };
    const tag = (html, name) => { const all = [...html.matchAll(new RegExp(`<meta (?:property|name)="${name}" content="([^"]*)"`, "g"))]; assert.ok(all.length < 2, `${name} once`); return all[0]?.[1]; };
    sqlite.prepare("INSERT INTO users VALUES ('u','Maker','',1)").run();
    const add = sqlite.prepare("INSERT INTO mods (id,slug,name,summary,author_id,author_name,icon_key,status,created_at,updated_at) VALUES (?,?,?,?,'u','Maker',?,?,1,1)");
    add.run("1", "shots", 'Big "Ships" <b> $& more', "Ships & stations", null, "published"); add.run("2", "icon_only", "Icon", "", "k", "published"); add.run("3", "plain", "Plain", "Just text", null, "published"); add.run("4", "gone", "Secret", "Hidden", null, "draft");
    const shot = sqlite.prepare("INSERT INTO mod_gallery (id,mod_id,r2_key,caption,width,height,created_at,featured) VALUES (?,'1',?,?,1280,720,?,?)");
    shot.run("a", "ka", "First", 1, 0); shot.run("b", "kb", "On top", 2, 1);

    let { status, html } = await get("/mod/shots");
    assert.equal(status, 200);
    assert.equal(tag(html, "og:title"), "Big &quot;Ships&quot; &lt;b&gt; $&amp; more - SolarSim Civ mod");
    assert.equal(tag(html, "og:description"), "Ships &amp; stations"); assert.equal(tag(html, "description"), "Ships &amp; stations");
    assert.equal(tag(html, "og:image"), "https://mods.solarsim.fun/cdn/gallery/shots/b.png"); assert.equal(tag(html, "og:image:width"), "1280");
    assert.equal(tag(html, "og:url"), "https://mods.solarsim.fun/mod/shots"); assert.match(html, /rel="canonical" href="https:\/\/mods\.solarsim\.fun\/mod\/shots"/);
    assert.match(html, /<title>Big &quot;Ships/); assert.ok(!html.includes("<b>")); assert.match(html, /\/app\.js/);
    ({ html } = await get("/mod/icon_only"));
    assert.equal(tag(html, "og:image"), "https://mods.solarsim.fun/v1/mods/icon_only/icon"); assert.equal(tag(html, "twitter:card"), "summary"); assert.equal(tag(html, "og:description"), "A SolarSim Civ mod by Maker.");
    ({ html } = await get("/mod/plain"));
    assert.match(tag(html, "og:image"), /og-solarsim-civ/);
    for (const p of ["/mod/gone", "/mod/nothing", "/mod/%E0%A4%A"]) { ({ status, html } = await get(p)); assert.equal(status, 404, p); assert.equal(tag(html, "og:title"), "SolarSim Civ Mods"); assert.ok(!html.includes("Secret")); }
    ({ html } = await get("/")); assert.equal(tag(html, "og:title"), "SolarSim Civ Mods");
  } finally { server.close(); sqlite.close(); }
});
