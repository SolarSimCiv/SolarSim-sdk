/**
 * Checks every published release again and compares the site's details with the archive. Changes nothing.
 *   node src/recheck.mjs [data folder]
 */
import crypto from "node:crypto";
import fs from "node:fs";
import path from "node:path";
import { DatabaseSync } from "node:sqlite";
import { fileURLToPath } from "node:url";
import { createModChecker } from "./mod-check.mjs";
import { compareGameVersions, newestGameVersion } from "./game-versions.js";

const root = path.join(path.dirname(fileURLToPath(import.meta.url)), "..");

export async function recheck({ dbFile, artifactsDir, check }) {
  const db = new DatabaseSync(dbFile, { readOnly: true });
  let rows;
  try {
    rows = db.prepare("SELECT v.*, m.slug FROM mod_versions v JOIN mods m ON m.id = v.mod_id ORDER BY m.slug, v.created_at").all();
  } finally { db.close(); }
  const results = [];
  for (const v of rows) {
    const problems = [], notes = [], file = path.join(artifactsDir, v.r2_key);
    if (!fs.existsSync(file)) problems.push("the file is missing");
    else {
      const bytes = fs.readFileSync(file);
      if (crypto.createHash("sha256").update(bytes).digest("hex") !== v.sha256) problems.push("the file isn't the one that was uploaded");
      const r = await check(bytes), m = r.manifest;
      if (!r.passed) problems.push(...r.reasons);
      if (m) {
        const same = (a, b) => JSON.stringify([...a].sort()) === JSON.stringify([...b].sort());
        if (m.id !== v.slug) problems.push(`the archive is ${m.id}`);
        if (m.version !== v.version) problems.push(`the archive is version ${m.version}`);
        if (m.apiVersion !== v.api_version) notes.push(`API version is listed as ${v.api_version}, the archive says ${m.apiVersion}`);
        if (!same(m.platforms, JSON.parse(v.platforms_json))) notes.push(`the archive runs on ${m.platforms.join(", ")}`);
        if (Boolean(v.signed) !== Boolean(r.signed)) notes.push(r.signed ? "it is signed, but not listed so" : "it is listed as signed, but isn't");
        if (!(compareGameVersions(newestGameVersion(JSON.parse(v.game_versions_json)), m.minGameVersion) >= 0)) notes.push(`the archive needs game ${m.minGameVersion}`);
      }
    }
    results.push({ release: `${v.slug} ${v.version}`, passed: problems.length === 0, problems, notes });
  }
  return results;
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  const data = process.argv[2] || process.env.DATA_DIR || "/mnt/plex/solarsim-mods";
  const results = await recheck({
    dbFile: process.env.DB_FILE || path.join(data, "mods.db"),
    artifactsDir: process.env.ARTIFACTS_DIR || path.join(data, "artifacts"),
    check: createModChecker({ jar: path.join(root, "checker", "mod-check.jar") }),
  });
  for (const r of results) {
    console.log(`${r.passed ? "passed" : "FAILED"}  ${r.release}`);
    for (const p of [...r.problems, ...r.notes]) console.log("        " + p);
  }
  if (results.some((r) => !r.passed)) process.exitCode = 1;
}
