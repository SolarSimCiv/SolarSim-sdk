import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import worker from "../src/worker.js";
import { DOC_SECTIONS } from "../public/docs-data.js";

const env = { ASSETS: { fetch: async () => new Response(fs.readFileSync(new URL("../public/index.html", import.meta.url)), { headers: { "Content-Type": "text/html" } }) } };
const get = (p) => worker.fetch(new Request("https://docs.solarsim.fun" + p), env);
const tag = (html, name) => { const all = [...html.matchAll(new RegExp(`<meta (?:property|name)="${name}" content="([^"]*)"`, "g"))]; assert.equal(all.length, 1, name); return all[0][1]; };

test("every chapter has a page with its own title and link preview", async () => {
  const seen = new Set();
  for (const s of DOC_SECTIONS) {
    const res = await get(`/chapter/${s.id}`), html = await res.text();
    assert.equal(res.status, 200); assert.equal(res.headers.get("X-Frame-Options"), "DENY");
    assert.equal(tag(html, "og:url"), `https://docs.solarsim.fun/chapter/${s.id}`); assert.ok(tag(html, "og:description")); assert.ok(tag(html, "og:image"));
    seen.add(tag(html, "og:title"));
  }
  assert.equal(seen.size, DOC_SECTIONS.length);
  assert.equal((await get("/chapter/nothing")).status, 404);
});

test("the other pages have a link preview too", () => {
  for (const f of ["index", "downloads", "roadmap", "extension-contracts"]) {
    const html = fs.readFileSync(new URL(`../public/${f}.html`, import.meta.url), "utf8");
    for (const t of ["description", "og:title", "og:description", "og:image", "og:url", "twitter:card", "twitter:site"]) assert.ok(tag(html, t), `${f} ${t}`);
  }
});
