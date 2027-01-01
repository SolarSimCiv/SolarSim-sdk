import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import { milestones, measured, percentage, snapshot } from "../public/roadmap-data.js";

test("roadmap uses unique milestone IDs and defined acceptance statuses", () => {
  assert.ok(milestones.length > 0);
  assert.equal(new Set(milestones.map(m => m.id)).size, milestones.length);
  const allowed = new Set(["released", "snapshot", "verified", "mostly", "partial", "planned"]);
  for (const m of milestones) {
    assert.ok(m.title && m.tasks.length);
    for (const [status, description] of m.tasks) {
      assert.ok(allowed.has(status));
      assert.ok(description.length > 0);
    }
    assert.ok(percentage(m.tasks) >= 0 && percentage(m.tasks) <= 100);
  }
  assert.equal(measured([["released"], ["verified"], ["partial"], ["planned"]]), 2);
  assert.equal(percentage([["released"], ["verified"], ["partial"], ["planned"]]), 50);
  assert.equal(measured([["snapshot"], ["mostly"]]), 2);
  assert.equal(percentage([]), 0);
  assert.ok(snapshot.game && snapshot.game.startsWith(snapshot.sdk.slice(snapshot.sdk.indexOf("-") + 1))) // a fix release such as 0.9.0c1 keeps the SDK of 0.9.0;
});

test("all docs pages load the shared roadmap widget exactly once", () => {
  for (const name of ["index.html", "downloads.html", "roadmap.html", "extension-contracts.html"]) {
    const html = fs.readFileSync(new URL("../public/" + name, import.meta.url), "utf8");
    assert.equal((html.match(/src="\/roadmap\.js\?v=\d+"/g) || []).length, 1, name);
    assert.match(html, /href="\/roadmap\.css\?v=\d+"/);
  }
});
