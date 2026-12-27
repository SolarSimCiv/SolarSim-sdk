import { initManager, refreshManager, openManager } from "./manager.js?v=20261226official";
import { initCatalog, loadCatalog } from "./catalog.js?v=20261226official";
const grid = document.getElementById("grid");
const qEl = document.getElementById("q");
const sideEl = document.getElementById("side");
const platformEl = document.getElementById("platform");
const sortEl = document.getElementById("sort");
const modal = document.getElementById("modal");
const modalBody = document.getElementById("modal-body");
const heroCreatorBtn = document.getElementById("hero-creator-btn");
const signinBanner = document.getElementById("signin-banner");
const creatorPanel = document.getElementById("creator-panel");
const creatorMsg = document.getElementById("creator-msg");
const myModsList = document.getElementById("my-mods-list");
const tokensList = document.getElementById("tokens-list");
const newTokenBox = document.getElementById("new-token-box");
const cmSide = document.getElementById("cm-side");

let currentUser = null;

document.getElementById("go").addEventListener("click", load);
document.getElementById("modal-close").addEventListener("click", () => (modal.hidden = true));
document.getElementById("creator-close").addEventListener("click", () => {location.hash="catalog"});
qEl.addEventListener("keydown", (e) => { if (e.key === "Enter") load(); });
sideEl.addEventListener("change", load);
if (platformEl) platformEl.addEventListener("change", load);
sortEl.addEventListener("change", load);

cmSide.addEventListener("change", () => {
  const s = cmSide.value;
  document.getElementById("cm-plat-android").checked = s !== "server";
  document.getElementById("cm-plat-desktop").checked = s !== "server";
  document.getElementById("cm-plat-server").checked = s !== "client";
});

function showBanner(el, text, kind = "") {
  if (!text) {
    el.hidden = true;
    return;
  }
  el.textContent = text;
  el.className = `banner ${kind}`.trim();
  el.hidden = false;
}

function handleSigninQuery() {
  const params = new URLSearchParams(window.location.search);
  const status = params.get("signin");
  if (!status) return;
  const messages = {
    unavailable: ["Not a Glitch sign-in is not configured yet on this server.", "warn"],
    expired: ["Sign-in session expired or did not match this browser. Please try again.", "warn"],
    failed: ["Could not complete Not a Glitch sign-in. Please try again.", "err"],
  };
  const [msg, kind] = messages[status] || [];
  if (msg) showBanner(signinBanner, msg, kind);
  params.delete("signin");
  const next = params.toString() ? `${window.location.pathname}?${params}` : window.location.pathname;
  window.history.replaceState({}, "", next);
}

function toggleCreatorPanel() { openManager(); }

if (heroCreatorBtn) {
  heroCreatorBtn.addEventListener("click", () => toggleCreatorPanel());
}

function enhanceAccountDrawer() {
  const nav = document.querySelector(".custom-navbar");
  if (!nav) return;
  const inject = () => {
    const drawer = nav.querySelector(".nag-profile-drawer");
    if (!drawer || drawer.querySelector(".nag-creator-link")) return;
    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "nag-creator-link";
    btn.textContent = "Project Manager";
    btn.addEventListener("click", () => {
      const wrap = drawer.closest(".nag-profile-wrap");
      const trigger = wrap && wrap.querySelector("a.nag-account");
      drawer.hidden = true;
      if (wrap) wrap.classList.remove("open");
      if (trigger) trigger.setAttribute("aria-expanded", "false");
      toggleCreatorPanel(true);
    });
    const firstLink = drawer.querySelector("a");
    if (firstLink) firstLink.insertAdjacentElement("afterend", btn);
    else drawer.insertBefore(btn, drawer.firstChild);
  };
  inject();
  const observer = new MutationObserver(inject);
  observer.observe(nav, { childList: true, subtree: true });
}

async function loadAuth() {
  try {
    const res = await fetch("/api/me", { credentials: "same-origin", cache: "no-store" });
    const data = await res.json();
    currentUser = data.user || null;
    if (heroCreatorBtn) heroCreatorBtn.hidden = !currentUser;
  } catch {
    currentUser = null;
    if (heroCreatorBtn) heroCreatorBtn.hidden = true;
  }
}

const ALL_PLATFORMS = [
  { id: "android", short: "A", title: "Android" },
  { id: "desktop", short: "D", title: "Desktop" },
  { id: "server", short: "S", title: "Dedicated Server" },
  { id: "ios", short: "iOS", title: "iOS / iPadOS" },
  { id: "tvos", short: "tvOS", title: "Apple TV (tvOS)" },
  { id: "xbox", short: "Xbox", title: "Xbox (UWP)" },
  { id: "vita", short: "Vita", title: "PS Vita" },
  { id: "wii", short: "Wii", title: "Nintendo Wii" },
];

document.getElementById("create-mod-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const platforms = [];
  for (const p of ALL_PLATFORMS) {
    const el = document.getElementById(`cm-plat-${p.id}`);
    if (el && el.checked) platforms.push(p.id);
  }
  if (!platforms.length) {
    showBanner(creatorMsg, "Select at least one compatible platform.", "warn");
    return;
  }
  const payload = {
    slug: document.getElementById("cm-slug").value.trim().toLowerCase(),
    name: document.getElementById("cm-name").value.trim(),
    side: cmSide.value,
    platforms,
    license: document.getElementById("cm-license").value.trim() || "MIT",
    summary: document.getElementById("cm-summary").value.trim(),
    sourceUrl: document.getElementById("cm-source").value.trim() || null,
    description: document.getElementById("cm-desc").value.trim(),
    categories: [...document.querySelectorAll("#cm-categories input:checked")].map(el => el.value),
  };
  if (payload.categories.length > 6) { showBanner(creatorMsg, "Choose up to 6 categories.", "warn"); return; }
  const res = await fetch("/v1/mods", {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    showBanner(creatorMsg, data.error || `Failed (${res.status})`, "err");
    return;
  }
  showBanner(creatorMsg, `Created project "${data.name}" (${data.slug}). Upload a .ssmod or .jar release below.`, "ok");
  location.hash = "manager/"+encodeURIComponent(data.slug)+"/general";
  e.target.reset();
  document.getElementById("cm-license").value = "MIT";
  document.getElementById("cm-plat-android").checked = true;
  document.getElementById("cm-plat-desktop").checked = true;
  document.getElementById("cm-plat-server").checked = true;
  for (const pid of ["ios", "tvos", "xbox", "vita", "wii"]) {
    const el = document.getElementById(`cm-plat-${pid}`);
    if (el) el.checked = false;
  }
  await Promise.all([loadMyMods(), load()]);
});

async function loadMyMods() { return refreshManager(); }

document.getElementById("create-token-form").addEventListener("submit", async (e) => {
  e.preventDefault();
  const name = document.getElementById("tok-name").value.trim() || "CLI / CI Token";
  const res = await fetch("/v1/tokens", {
    method: "POST",
    credentials: "same-origin",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ name }),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    showBanner(creatorMsg, data.error || `Could not create token (${res.status})`, "err");
    return;
  }
  e.target.reset();
  newTokenBox.hidden = false;
  newTokenBox.innerHTML = `
    <span>Copy now (shown once):</span>
    <code>${escapeHtml(data.token)}</code>
    <button type="button" id="copy-new-tok" class="u-btn u-btn-secondary nav-action-btn">Copy</button>`;
  document.getElementById("copy-new-tok").addEventListener("click", () => {
    navigator.clipboard?.writeText(data.token);
    showBanner(creatorMsg, "Token copied to clipboard.", "ok");
  });
  await loadTokens();
});

async function loadTokens() {
  const res = await fetch("/v1/tokens", { credentials: "same-origin" });
  if (!res.ok) return;
  const data = await res.json();
  const active = (data.tokens || []).filter((t) => !t.revoked_at);
  if (!active.length) {
    tokensList.innerHTML = `<p class="muted">No active API tokens.</p>`;
    return;
  }
  tokensList.innerHTML = active.map((t) => `
    <div class="token-row">
      <span><strong>${escapeHtml(t.name)}</strong> · created ${new Date(t.created_at).toLocaleDateString()}</span>
      <button type="button" class="btn-danger-sm" data-revoke-tok="${escapeHtml(t.id)}">Revoke</button>
    </div>`).join("");
  tokensList.querySelectorAll("button[data-revoke-tok]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      await fetch(`/v1/tokens/${encodeURIComponent(btn.dataset.revokeTok)}`, {
        method: "DELETE",
        credentials: "same-origin",
      });
      await loadTokens();
    });
  });
}

async function load() { return loadCatalog(); }

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

handleSigninQuery();
enhanceAccountDrawer();
loadAuth();
initCatalog();
initManager({loadCatalog:load,loadTokens,notify:(message,kind)=>showBanner(creatorMsg,message,kind)});
load();
