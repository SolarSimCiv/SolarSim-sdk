/** Builds small real mod archives for the tests. */
import crypto from "node:crypto";
import { crc32 } from "node:zlib";

/** A ZIP of [name, contents] pairs, stored without compression. */
export function zip(entries) {
  const files = [], index = [];
  let at = 0;
  for (const [name, contents] of entries) {
    const n = Buffer.from(name), data = Buffer.from(contents), crc = crc32(data);
    const local = Buffer.alloc(30);
    local.writeUInt32LE(0x04034b50, 0); local.writeUInt16LE(20, 4);
    local.writeUInt32LE(crc, 14); local.writeUInt32LE(data.length, 18); local.writeUInt32LE(data.length, 22);
    local.writeUInt16LE(n.length, 26);
    const central = Buffer.alloc(46);
    central.writeUInt32LE(0x02014b50, 0); central.writeUInt16LE(20, 4); central.writeUInt16LE(20, 6);
    central.writeUInt32LE(crc, 16); central.writeUInt32LE(data.length, 20); central.writeUInt32LE(data.length, 24);
    central.writeUInt16LE(n.length, 28); central.writeUInt32LE(at, 42);
    files.push(local, n, data); index.push(central, n);
    at += 30 + n.length + data.length;
  }
  const dir = Buffer.concat(index), end = Buffer.alloc(22);
  end.writeUInt32LE(0x06054b50, 0); end.writeUInt16LE(entries.length, 8); end.writeUInt16LE(entries.length, 10);
  end.writeUInt32LE(dir.length, 12); end.writeUInt32LE(at, 16);
  return Buffer.concat([...files, dir, end]);
}

export const modJson = (id, version, more = {}) => JSON.stringify({ id, name: id, version, ...more });
export const mod = (id, version, more = {}, files = []) => zip([["mod.json", modJson(id, version, more)], ...files]);

/** The same, signed by a new key. `change` can alter the files after they were signed. */
export function signedMod(id, version, change = (files) => files) {
  const files = [["mod.json", modJson(id, version)], ["data/note.json", "{}"]];
  const list = "SOLARSIM-MANIFEST-V1\n" + [...files].sort().map(([n, d]) => crypto.createHash("sha256").update(d).digest("hex") + "  " + n + "\n").join("");
  const { publicKey, privateKey } = crypto.generateKeyPairSync("ed25519");
  const signature = {
    algorithm: "Ed25519", signerLabel: "Test key",
    publicKey: publicKey.export({ type: "spki", format: "der" }).subarray(-32).toString("base64"),
    signature: crypto.sign(null, Buffer.from(list), privateKey).toString("base64"),
  };
  return zip([...change(files), ["META-INF/SOLARSIM.MF", list], ["META-INF/SOLARSIM.SIG", JSON.stringify(signature)]]);
}
