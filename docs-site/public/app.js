import { DOC_SECTIONS } from "./docs-data.js?v=41";

const sidebar = document.getElementById("sidebar");
const content = document.getElementById("content");
const search = document.getElementById("search");

/** Chapters are at /chapter/<id>, so that each has its own link preview. Older #<id> links, and those in the texts, are moved there. */
function chapterFromAddress() {
  const id = location.hash.slice(1);
  if (DOC_SECTIONS.some((s) => s.id === id)) history.replaceState(null, "", `/chapter/${id}`);
  return location.pathname.match(/^\/chapter\/([^/]+)/)?.[1] || DOC_SECTIONS[0].id;
}
const siteTitle = "Modding SDK Docs | SolarSim Civ";

let activeId = chapterFromAddress();

function navigateTo(id) {
  activeId = id;
  if (location.pathname !== `/chapter/${id}`) history.pushState(null, "", `/chapter/${id}`);
  renderContent();
  renderSidebar(search.value);
  content.scrollIntoView({ behavior: "smooth", block: "start" });
}

function renderSidebar(filter = "") {
  const q = filter.trim().toLowerCase();
  const matched = q
    ? DOC_SECTIONS.filter(
        (s) =>
          s.title.toLowerCase().includes(q) ||
          s.summary.toLowerCase().includes(q) ||
          s.group.toLowerCase().includes(q) ||
          s.body.toLowerCase().includes(q)
      )
    : DOC_SECTIONS;

  const groups = new Map();
  for (const s of matched) {
    if (!groups.has(s.group)) groups.set(s.group, []);
    groups.get(s.group).push(s);
  }

  sidebar.innerHTML = "";
  if (q) {
    const count = document.createElement("div");
    count.className = "search-count";
    count.textContent = `${matched.length} of ${DOC_SECTIONS.length} chapter${matched.length === 1 ? "" : "s"} match`;
    sidebar.appendChild(count);
  }
  if (!matched.length) {
    const empty = document.createElement("div");
    empty.className = "search-count";
    empty.textContent = "No matching sections found.";
    sidebar.appendChild(empty);
    return;
  }

  for (const [group, items] of groups.entries()) {
    const label = document.createElement("div");
    label.className = "nav-group";
    label.textContent = group;
    sidebar.appendChild(label);
    for (const s of items) {
      const btn = document.createElement("button");
      btn.type = "button";
      btn.className = "nav-item" + (s.id === activeId ? " active" : "");
      btn.textContent = s.title;
      btn.onclick = () => navigateTo(s.id);
      sidebar.appendChild(btn);
    }
  }
}

function attachCopyButtons() {
  content.querySelectorAll("pre").forEach((pre) => {
    if (pre.parentElement?.classList.contains("code-wrap")) return;
    const wrap = document.createElement("div");
    wrap.className = "code-wrap";
    pre.parentNode.insertBefore(wrap, pre);
    wrap.appendChild(pre);

    const btn = document.createElement("button");
    btn.type = "button";
    btn.className = "copy-btn";
    btn.textContent = "Copy";
    btn.onclick = async () => {
      const code = pre.querySelector("code");
      const text = code ? code.textContent : pre.textContent;
      try {
        await navigator.clipboard.writeText(text);
        btn.textContent = "Copied!";
        setTimeout(() => { btn.textContent = "Copy"; }, 1400);
      } catch {
        btn.textContent = "Failed";
        setTimeout(() => { btn.textContent = "Copy"; }, 1400);
      }
    };
    wrap.appendChild(btn);
  });
}

/** Lets long names and addresses in tables wrap, so that narrow screens show every column. Not in the text itself: search reads that. */
function wrapLongNames() {
  content.querySelectorAll("td code").forEach((code) => {
    const parts = code.textContent.split(/(?<=[\w.]\/)(?=[\w:])|(?<=[a-z])(?=[A-Z])/);
    if (code.children.length || code.textContent.length < 18 || parts.length < 2) return;
    code.replaceChildren(...parts.flatMap((part, i) => (i ? [document.createElement("wbr"), part] : [part])));
  });
}

/** A table that is still too wide scrolls sideways instead of being cut off. */
function scrollWideTables() {
  content.querySelectorAll("table").forEach((table) => {
    const box = document.createElement("div");
    box.style.overflowX = "auto";
    table.replaceWith(box);
    box.appendChild(table);
  });
}

function renderContent() {
  const idx = Math.max(0, DOC_SECTIONS.findIndex((s) => s.id === activeId));
  const section = DOC_SECTIONS[idx];
  document.title = location.pathname === "/" ? siteTitle : `${section.title} | SolarSim Modding Docs`;
  const prev = idx > 0 ? DOC_SECTIONS[idx - 1] : null;
  const next = idx < DOC_SECTIONS.length - 1 ? DOC_SECTIONS[idx + 1] : null;

  const navHtml = `
    <div class="chapter-nav">
      ${prev ? `<button type="button" class="chapter-btn" data-go="${prev.id}"><span>&larr; Previous</span><strong>${prev.title}</strong></button>` : `<span></span>`}
      ${next ? `<button type="button" class="chapter-btn next" data-go="${next.id}"><span>Next &rarr;</span><strong>${next.title}</strong></button>` : `<span></span>`}
    </div>`;

  content.innerHTML = `
    <p class="nav-group" style="margin:0 0 6px">${section.group} &middot; Chapter ${idx + 1} of ${DOC_SECTIONS.length}</p>
    <h1>${section.title}</h1>
    <p class="summary">${section.summary}</p>
    <div>${section.body}</div>
    ${navHtml}
  `;

  content.querySelectorAll(".chapter-btn[data-go]").forEach((btn) => {
    btn.onclick = () => navigateTo(btn.dataset.go);
  });
  content.querySelectorAll("table").forEach((table) => {
    const wrap = document.createElement("div");
    wrap.className = "sdk-table-scroll";
    wrap.tabIndex = 0;
    wrap.setAttribute("role", "region");
    wrap.setAttribute("aria-label", "Scrollable reference table");
    table.before(wrap);
    wrap.appendChild(table);
  });
  attachCopyButtons();
  wrapLongNames();
  scrollWideTables();
}

search.addEventListener("input", () => renderSidebar(search.value));
window.addEventListener("popstate", () => { // back, forward and the #<id> links in the texts
  activeId = chapterFromAddress();
  renderContent();
  renderSidebar(search.value);
});

renderSidebar();
renderContent();
