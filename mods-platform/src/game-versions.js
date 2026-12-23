/**
 * Which mod releases run on which game version.
 *
 * A release lists the game versions it was made for. It runs on those and on anything newer than the oldest
 * of them, the same meaning as minGameVersion in mod.json. Snapshots come before the release they lead to:
 *   0.8.8c8.6 < 0.8.8c8.6-1 < 0.8.8c8.7-snapshot1 < 0.8.8c8.7-snapshot2 < 0.8.8c8.7
 */
const GAME_VERSION_RE = /^(\d+)\.(\d+)\.(\d+)(?:c(\d+)(?:\.(\d+))?(?:-(\d+))?)?(?:-snapshot(\d+))?$/;

/** Drops the "Alpha " or "a" people put in front of a version. */
export function cleanGameVersion(text) {
  return String(text ?? "").trim().replace(/^(?:alpha\s+|a(?=\d))/i, "").slice(0, 80);
}

/** Numbers in order of importance, or null if this isn't a game version. */
export function parseGameVersion(text) {
  const m = GAME_VERSION_RE.exec(cleanGameVersion(text));
  if (!m) return null;
  const parts = m.slice(1, 7).map((n) => Number(n || 0));
  parts.push(m[7] === undefined ? Infinity : Number(m[7]));
  return parts;
}

/** Negative, zero or positive; NaN when either side isn't a game version. */
export function compareGameVersions(a, b) {
  const x = parseGameVersion(a), y = parseGameVersion(b);
  if (!x || !y) return NaN;
  for (let i = 0; i < x.length; i++) if (x[i] !== y[i]) return x[i] < y[i] ? -1 : 1;
  return 0;
}

/** The newest game version in a list, or null. */
export function newestGameVersion(listed) {
  return (Array.isArray(listed) ? listed : []).filter(parseGameVersion).sort((a, b) => compareGameVersions(b, a))[0] || null;
}

/** True if a release made for `listed` versions runs on `game`. */
export function runsOn(listed, game) {
  const want = cleanGameVersion(game);
  return (Array.isArray(listed) ? listed : []).some((v) => cleanGameVersion(v) === want || compareGameVersions(v, want) <= 0);
}
