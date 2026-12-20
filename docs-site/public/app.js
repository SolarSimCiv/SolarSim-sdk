import { DOC_SECTIONS } from "./docs-data.js";

const sidebar = document.getElementById("sidebar");
const content = document.getElementById("content");
const search = document.getElementById("search");

let activeId = location.hash.slice(1) || DOC_SECTIONS[0].id;

function renderSidebar(filter = "") {
  const q = filter.trim().toLowerCase();
  const matched = q
    ? DOC_SECTIONS.filter(
        (s) =>
          s.title.toLowerCase().includes(q) ||
          s.summary.toLowerCase().includes(q) ||
          s.body.toLowerCase().includes(q)
      )
    : DOC_SECTIONS;

  const groups = new Map();
  for (const s of matched) {
    if (!groups.has(s.group)) groups.set(s.group, []);
    groups.get(s.group).push(s);
  }

  sidebar.innerHTML = "";
  for (const [group, items] of groups.entries()) {
    const label = document.createElement("div");
    label.className = "nav-group";
    label.textContent = group;
    sidebar.appendChild(label);
    for (const s of items) {
      const btn = document.createElement("button");
      btn.className = "nav-item" + (s.id === activeId ? " active" : "");
      btn.textContent = s.title;
      btn.onclick = () => {
        activeId = s.id;
        location.hash = s.id;
        renderContent();
        renderSidebar(search.value);
      };
      sidebar.appendChild(btn);
    }
  }
}

function renderContent() {
  const section = DOC_SECTIONS.find((s) => s.id === activeId) || DOC_SECTIONS[0];
  content.innerHTML = `
    <p class="nav-group" style="margin:0 0 6px">${section.group}</p>
    <h1>${section.title}</h1>
    <p class="summary">${section.summary}</p>
    <div>${section.body}</div>
  `;
}

search.addEventListener("input", () => renderSidebar(search.value));
window.addEventListener("hashchange", () => {
  activeId = location.hash.slice(1) || DOC_SECTIONS[0].id;
  renderContent();
  renderSidebar(search.value);
});

renderSidebar();
renderContent();
