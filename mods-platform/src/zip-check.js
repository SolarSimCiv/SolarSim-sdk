/**
 * Checks that an uploaded source file is a plain ZIP, by reading its table of contents. Nothing is unpacked or run.
 * Returns what is wrong with it, or null.
 */
const MAX_FILES = 5000;
const MAX_UNPACKED = 256 * 1024 * 1024;

export function zipProblem(bytes) {
  const view = new DataView(bytes.buffer, bytes.byteOffset, bytes.byteLength);
  const u16 = (at) => view.getUint16(at, true), u32 = (at) => view.getUint32(at, true);
  if (bytes.length < 22 || u32(0) !== 0x04034b50) return "it isn't a ZIP file with something in it";

  let end = -1;
  for (let at = bytes.length - 22; at >= Math.max(0, bytes.length - 22 - 0xffff); at--) {
    if (u32(at) === 0x06054b50 && at + 22 + u16(at + 20) === bytes.length) { end = at; break; }
  }
  if (end < 0) return "it is cut off or has something added after it";
  const count = u16(end + 10), start = u32(end + 16);
  if (u16(end + 4) || u16(end + 6) || u16(end + 8) !== count) return "it is split into parts";
  if (count === 0xffff || count > MAX_FILES) return `it has more than ${MAX_FILES} files`;
  if (!count || start + u32(end + 12) !== end) return "its table of contents is damaged";

  const names = new Set(), utf8 = new TextDecoder("utf-8", { fatal: true });
  let at = start, unpacked = 0;
  for (let i = 0; i < count; i++) {
    if (at + 46 > end || u32(at) !== 0x02014b50) return "its table of contents is damaged";
    const flags = u16(at + 8), method = u16(at + 10), packed = u32(at + 20), size = u32(at + 24), nameLength = u16(at + 28), local = u32(at + 42);
    const next = at + 46 + nameLength + u16(at + 30) + u16(at + 32);
    if (next > end) return "its table of contents is damaged";
    let name;
    try { name = utf8.decode(bytes.subarray(at + 46, at + 46 + nameLength)); } catch { return "a file name isn't UTF-8"; }
    if (flags & 0x2041) return "it is encrypted";
    if (method !== 0 && method !== 8) return "it uses an unusual kind of compression";
    if (!name || /[\\:\x00-\x1f]/.test(name) || name.startsWith("/") || name.replace(/\/$/, "").split("/").some((p) => !p || p === "." || p === "..")) return "it has an unsafe file name";
    if (names.has(name.toLowerCase())) return "it has the same file name twice";
    names.add(name.toLowerCase());
    if (((u32(at + 38) >>> 16) & 0xf000) === 0xa000) return "it has a symbolic link";
    unpacked += size;
    if (unpacked > MAX_UNPACKED) return `it unpacks to more than ${MAX_UNPACKED / 1048576} MB`;
    if (local + 30 > start || u32(local) !== 0x04034b50 || u16(local + 26) !== nameLength
      || local + 30 + nameLength + u16(local + 28) + packed > start
      || !bytes.subarray(local + 30, local + 30 + nameLength).every((b, k) => b === bytes[at + 46 + k])) return "its contents don't match its table of contents";
    at = next;
  }
  return at === end ? null : "its table of contents is damaged";
}
