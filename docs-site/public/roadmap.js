import { updated, target, milestones, measured, percentage } from "./roadmap-data.js";

const all = milestones.flatMap(m => m.tasks);
const total = percentage(all);
const labels = { released: "Released", verified: "Locally verified", partial: "In progress", planned: "Planned" };
function element(tag, cls, text) {
  const el = document.createElement(tag);
  if (cls) el.className = cls;
  if (text !== undefined) el.textContent = text;
  return el;
}
function bar(tasks, name) {
  const p = element("progress", "roadmap-meter");
  p.max = tasks.length; p.value = measured(tasks);
  p.setAttribute("aria-label", name + ": " + percentage(tasks) + "% (" + p.value + " of " + p.max + " checks)");
  p.title = name + ": " + percentage(tasks) + "%";
  return p;
}
function mountNav() {
  const nav = document.querySelector(".custom-navbar");
  if (!nav || nav.querySelector(".roadmap-nav")) return;
  const widget = element("a", "roadmap-nav");
  widget.href = "/roadmap.html";
  widget.setAttribute("aria-label", target + " roadmap: " + total + "% of acceptance checks verified. View milestone details.");
  widget.title = milestones.map(m => m.title + ": " + percentage(m.tasks) + "%").join("\n");
  const top = element("span", "roadmap-nav-label");
  top.append(element("span", "", "SDK v0.2.0"), element("strong", "", total + "%"));
  const segments = element("span", "roadmap-nav-segments");
  for (const m of milestones) segments.append(bar(m.tasks, m.title));
  widget.append(top, segments);
  nav.querySelector(".nav-brand").after(widget);
  nav.classList.add("has-roadmap");
  if (document.body.dataset.page === "sdk-roadmap") widget.setAttribute("aria-current", "page");
}
function mountRoadmap() {
  const root = document.querySelector("#roadmap-milestones");
  if (!root) return;
  const overview = document.querySelector("#roadmap-overview");
  const heading = element("div", "roadmap-summary-top");
  const value = element("div", "");
  value.append(element("span", "roadmap-eyebrow", "Acceptance checks verified"), element("strong", "roadmap-percent", total + "%"));
  const note = element("p", "", measured(all) + " of " + all.length + " checks verified across " + milestones.length + " milestones. Includes " + all.filter(t => t[0] === "verified").length + " locally verified checks not yet released.");
  heading.append(value, note); overview.append(heading, bar(all, "Overall roadmap"));
  overview.append(element("p", "roadmap-method", "Updated " + updated + ". Each defined check carries equal weight. This is a checklist measure, not an estimate of development time. Existing APIs that are not fully connected or tested are marked in progress."));
  for (const m of milestones) {
    const card = element("section", "roadmap-card");
    card.id = m.id;
    const top = element("div", "roadmap-card-top");
    top.append(element("h2", "", m.title), element("strong", "roadmap-card-percent", percentage(m.tasks) + "%"));
    card.append(top, bar(m.tasks, m.title), element("p", "roadmap-count", measured(m.tasks) + " / " + m.tasks.length + " checks verified"));
    const list = element("ul", "roadmap-task-list");
    for (const [status, description] of m.tasks) {
      const row = element("li", "roadmap-task");
      row.append(element("span", "roadmap-status " + status, labels[status]), element("span", "", description));
      list.append(row);
    }
    card.append(list); root.append(card);
  }
}
mountNav();
mountRoadmap();

