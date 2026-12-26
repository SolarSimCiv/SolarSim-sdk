/**
 * Runs the game's own archive check (checker/mod-check.jar, built by `./gradlew :solarsim-sandbox:checkerJar`)
 * on an uploaded mod. The archive is only read, never run. The check gets its own process with little memory, a
 * time limit, none of the site's settings, and no root rights.
 */
import { spawn } from "node:child_process";
import fs from "node:fs";

const NOBODY = 65534;
const MAX_OUTPUT = 1024 * 1024;

/** The check couldn't run, which says nothing about the mod. Uploads must be refused, not let through. */
export class CheckUnavailable extends Error {}

function runCheck(bytes, { jar, java, timeoutMs }) {
  return new Promise((resolve, reject) => {
    if (!fs.existsSync(jar)) return reject(new CheckUnavailable("The mod checker isn't installed"));
    const root = process.getuid?.() === 0;
    const child = spawn(java, ["-Xmx384m", "-XX:+UseSerialGC", "-XX:TieredStopAtLevel=1", "-XX:-UsePerfData", "-jar", jar], {
      stdio: ["pipe", "pipe", "ignore"],
      env: { PATH: process.env.PATH ?? "", ...(process.env.SystemRoot ? { SystemRoot: process.env.SystemRoot } : {}) },
      ...(root ? { uid: NOBODY, gid: NOBODY } : {}),
      windowsHide: true,
    });
    const out = [];
    let size = 0, timedOut = false;
    const timer = setTimeout(() => { timedOut = true; child.kill("SIGKILL"); }, timeoutMs);
    child.stdout.on("data", (chunk) => {
      size += chunk.length;
      if (size > MAX_OUTPUT) child.kill("SIGKILL"); else out.push(chunk);
    });
    child.stdin.on("error", () => { /* it stopped early; "close" says how */ });
    child.on("error", (e) => { clearTimeout(timer); reject(new CheckUnavailable("The mod checker couldn't start: " + e.message)); });
    child.on("close", (code) => {
      clearTimeout(timer);
      if (timedOut) return resolve({ passed: false, reasons: ["The archive took too long to check"] });
      try {
        if (code !== 0) throw new Error("exit code " + code);
        const result = JSON.parse(Buffer.concat(out).toString("utf8"));
        if (typeof result?.passed !== "boolean") throw new Error("no outcome");
        resolve(result);
      } catch (e) {
        reject(new CheckUnavailable("The mod checker stopped: " + e.message));
      }
    });
    child.stdin.end(bytes);
  });
}

/** One check at a time, so uploads can't fill the server's memory; a few may wait. */
export function createModChecker({ jar, java = "java", timeoutMs = 30_000, maxWaiting = 4 }) {
  let last = Promise.resolve(), waiting = 0;
  return (bytes) => {
    if (waiting >= maxWaiting) return Promise.reject(new CheckUnavailable("Too many uploads are being checked"));
    waiting++;
    const mine = last.then(() => runCheck(bytes, { jar, java, timeoutMs }));
    last = mine.then(() => { waiting--; }, () => { waiting--; });
    return mine;
  };
}
