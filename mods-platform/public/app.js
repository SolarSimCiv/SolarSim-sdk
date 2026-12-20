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
document.getElementById("creator-close").addEventListener("click", () => (creatorPanel.hidden = true));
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

function toggleCreatorPanel(forceOpen) {
  const shouldOpen = typeof forceOpen === "boolean" ? forceOpen : creatorPanel.hidden;
  creatorPanel.hidden = !shouldOpen;
  if (shouldOpen) {
    loadMyMods();
    loadTokens();
    creatorPanel.scrollIntoView({ behavior: "smooth", block: "start" });
  }
}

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
    btn.textContent = "Creator Dashboard";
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
  };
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

async function loadMyMods() {
  const res = await fetch("/v1/my/mods", { credentials: "same-origin" });
  if (!res.ok) {
    myModsList.innerHTML = `<p class="muted">Sign in to manage your mods.</p>`;
    return;
  }
  const data = await res.json();
  const mods = data.mods || [];
  if (!mods.length) {
    myModsList.innerHTML = `<p class="muted">You haven't created any mods yet.</p>`;
    return;
  }
  myModsList.innerHTML = mods.map((m) => {
    const plats = (m.platforms || ["android", "desktop", "server"]);
    const platTags = plats.map((p) => `<span class="tag">${escapeHtml(p)}</span>`).join("");
    const verRows = (m.versions || []).map((v) => `
      <li>
        <span><strong>v${escapeHtml(v.version)}</strong> · <code>${escapeHtml(v.fileName)}</code> · <code>${v.sha256.slice(0, 12)}…</code> · ${Math.max(1, Math.round(v.fileSize / 1024))} KB · ${v.downloads} dl</span>
        <button type="button" class="btn-danger-sm" data-del-ver="${escapeHtml(v.id)}" data-mod-slug="${escapeHtml(m.slug)}">Delete</button>
      </li>`).join("") || `<li><span class="muted">No releases uploaded yet.</span></li>`;
    return `
      <div class="my-mod-card">
        <div class="my-mod-head">
          <div>
            <strong>${escapeHtml(m.name)}</strong> <code>${escapeHtml(m.slug)}</code>
            <span class="tag">${escapeHtml(m.side)}</span> ${platTags}
          </div>
          <button type="button" class="btn-danger-sm" data-del-mod="${escapeHtml(m.slug)}">Delete Project</button>
        </div>
        <form class="upload-row" data-upload-slug="${escapeHtml(m.slug)}">
          <input type="text" name="version" required placeholder="Version (1.0.0)">
          <input type="text" name="gameVersion" value="0.8.8c8.6" placeholder="Min game">
          <input type="file" name="file" accept=".ssmod,.jar" required>
          <span class="checkbox-row">
            ${ALL_PLATFORMS.map((p) => `<label class="check" title="${p.title}"><input type="checkbox" name="plat" value="${p.id}" ${plats.includes(p.id) ? "checked" : ""}>${p.short}</label>`).join("")}
          </span>
          <button type="submit" class="u-btn nav-action-btn">Upload</button>
        </form>
        <ul class="ver-list">${verRows}</ul>
      </div>`;
  }).join("");

  myModsList.querySelectorAll("form[data-upload-slug]").forEach((form) => {
    form.addEventListener("submit", async (e) => {
      e.preventDefault();
      const slug = form.dataset.uploadSlug;
      const version = form.version.value.trim();
      const gameVersion = form.gameVersion.value.trim() || "0.8.8c8.6";
      const file = form.file.files?.[0];
      if (!file) return;
      const plats = [...form.querySelectorAll('input[name="plat"]:checked')].map((el) => el.value);
      if (!plats.length) {
        showBanner(creatorMsg, "Select at least one platform for this release.", "warn");
        return;
      }
      const bytes = await file.arrayBuffer();
      const res = await fetch(`/v1/mods/${encodeURIComponent(slug)}/versions`, {
        method: "POST",
        credentials: "same-origin",
        headers: {
          "X-SolarSim-Version": version,
          "X-SolarSim-Game-Version": gameVersion,
          "X-SolarSim-Platforms": plats.join(","),
          "X-SolarSim-Filename": file.name,
        },
        body: bytes,
      });
      const out = await res.json().catch(() => ({}));
      if (!res.ok) {
        showBanner(creatorMsg, out.error || `Upload failed (${res.status})`, "err");
        return;
      }
      showBanner(creatorMsg, `Uploaded ${out.fileName} (SHA-256: ${out.sha256.slice(0, 16)}…)`, "ok");
      await Promise.all([loadMyMods(), load()]);
    });
  });

  myModsList.querySelectorAll("button[data-del-ver]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      if (!confirm("Delete this release?")) return;
      const res = await fetch(`/v1/mods/${encodeURIComponent(btn.dataset.modSlug)}/versions/${encodeURIComponent(btn.dataset.delVer)}`, {
        method: "DELETE",
        credentials: "same-origin",
      });
      if (res.ok) {
        showBanner(creatorMsg, "Release deleted.", "ok");
        await Promise.all([loadMyMods(), load()]);
      }
    });
  });

  myModsList.querySelectorAll("button[data-del-mod]").forEach((btn) => {
    btn.addEventListener("click", async () => {
      const slug = btn.dataset.delMod;
      if (!confirm(`Delete "${slug}" and all its uploaded releases?`)) return;
      const res = await fetch(`/v1/mods/${encodeURIComponent(slug)}`, {
        method: "DELETE",
        credentials: "same-origin",
      });
      if (res.ok) {
        showBanner(creatorMsg, `Deleted project "${slug}".`, "ok");
        await Promise.all([loadMyMods(), load()]);
      }
    });
  });
}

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

async function load() {
  const p = new URLSearchParams();
  if (qEl.value.trim()) p.set("q", qEl.value.trim());
  if (sideEl.value) p.set("side", sideEl.value);
  if (platformEl && platformEl.value) p.set("platform", platformEl.value);
  p.set("sort", sortEl.value);
  const res = await fetch(`/v1/search?${p}`);
  const data = await res.json();
  grid.innerHTML = "";
  if (!data.hits || !data.hits.length) {
    grid.innerHTML = `<p style="color:var(--muted)">No mods match your search yet.</p>`;
    return;
  }
  for (const m of data.hits) {
    const card = document.createElement("article");
    card.className = "mod-card";
    const ver = m.latestVersion ? `v${m.latestVersion.version}` : "no release";
    const sig = m.latestVersion?.signed ? `<span class="tag signed">Signed</span>` : "";
    const platTags = (m.platforms || []).map((plat) => `<span class="tag">${escapeHtml(plat)}</span>`).join("");
    card.innerHTML = `
      <h3>${escapeHtml(m.name)}</h3>
      <p class="mod-summary">${escapeHtml(m.summary || "")}</p>
      <div class="meta">
        <span class="tag">${escapeHtml(m.side)}</span>
        ${platTags}
        ${sig}
        <span>${ver}</span>
        <span>${m.downloads} downloads</span>
      </div>`;
    card.onclick = () => openDetail(m.slug);
    grid.appendChild(card);
  }
}

async function openDetail(slug) {
  const [mRes, vRes] = await Promise.all([fetch(`/v1/mods/${slug}`), fetch(`/v1/mods/${slug}/versions`)]);
  const m = await mRes.json();
  const vData = await vRes.json();
  const latest = vData.versions?.[0];
  const platLabel = (m.platforms || ["android", "desktop", "server"]).join(", ");
  modalBody.innerHTML = `
    <h2>${escapeHtml(m.name)}</h2>
    <p style="color:var(--muted)">${escapeHtml(m.summary)} · by <strong>${escapeHtml(m.author)}</strong> · <code>${escapeHtml(m.side)}</code> · Platforms: <code>${escapeHtml(platLabel)}</code> · Min game: <code>0.8.8c8.6+</code></p>
    ${latest ? `<a class="u-btn u-btn-gold" href="${latest.downloadUrl}">Download ${escapeHtml(latest.fileName)}</a>` : ""}
    <h3>Server Panel / AMP Console Command</h3>
    <pre><code>mods install ${escapeHtml(m.slug)}</code></pre>
    <h3>Versions</h3>
    <ul>${(vData.versions || []).map((v) => `<li><strong>v${escapeHtml(v.version)}</strong> — <code>${v.sha256.slice(0, 16)}…</code> (${Math.max(1, Math.round(v.fileSize / 1024))} KB) · <a href="${v.downloadUrl}">Download</a></li>`).join("")}</ul>
  `;
  modal.hidden = false;
}

function escapeHtml(s) {
  return String(s).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

handleSigninQuery();
enhanceAccountDrawer();
loadAuth();
load();
