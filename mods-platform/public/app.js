const grid = document.getElementById("grid");
const qEl = document.getElementById("q");
const sideEl = document.getElementById("side");
const platformEl = document.getElementById("platform");
const sortEl = document.getElementById("sort");
const modal = document.getElementById("modal");
const modalBody = document.getElementById("modal-body");

document.getElementById("go").addEventListener("click", load);
document.getElementById("modal-close").addEventListener("click", () => (modal.hidden = true));
qEl.addEventListener("keydown", (e) => { if (e.key === "Enter") load(); });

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
    card.className = "card";
    const ver = m.latestVersion ? `v${m.latestVersion.version}` : "no release";
    const sig = m.latestVersion?.signed ? `<span class="tag signed">Signed</span>` : "";
    const platTags = (m.platforms || []).map((p) => `<span class="tag">${escapeHtml(p)}</span>`).join("");
    card.innerHTML = `
      <h3>${escapeHtml(m.name)}</h3>
      <p style="color:var(--muted);margin:6px 0">${escapeHtml(m.summary || "")}</p>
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
    ${latest ? `<a href="${latest.downloadUrl}"><button>Download ${escapeHtml(latest.fileName)}</button></a>` : ""}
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

load();
