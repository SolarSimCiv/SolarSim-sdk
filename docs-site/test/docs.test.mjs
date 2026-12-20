import test from "node:test";
import assert from "node:assert/strict";
import worker from "../src/worker.js";

test("docs worker serves health, search index, and security headers", async () => {
  const health = await worker.fetch(new Request("https://docs.solarsim.fun/api/health"), {});
  assert.equal(health.status, 200);
  assert.equal(health.headers.get("X-Content-Type-Options"), "nosniff");
  assert.equal(health.headers.get("X-Frame-Options"), "DENY");
  const hJson = await health.json();
  assert.equal(hJson.ok, true);

  const idx = await worker.fetch(new Request("https://docs.solarsim.fun/api/search-index.json"), {});
  assert.equal(idx.status, 200);
  const body = await idx.json();
  assert.ok(body.sections.length >= 7);
  assert.ok(body.sections.some((s) => s.id === "sandbox"));
  assert.ok(body.sections.some((s) => s.id === "mods-api"));
  assert.ok(body.sections.some((s) => s.id === "server-amp"));

  const post = await worker.fetch(new Request("https://docs.solarsim.fun/api/health", { method: "POST" }), {});
  assert.equal(post.status, 405);
});
