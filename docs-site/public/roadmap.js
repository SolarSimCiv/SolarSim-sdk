import { updated, target, snapshot, next, milestones, measured, percentage } from "./roadmap-data.js?v=16";

const all = milestones.flatMap(m => m.tasks);
const total = percentage(all);
const labels = { released: "Released", snapshot: "In snapshot", verified: "Tested locally", mostly: "Partially", partial: "In progress", planned: "Planned" };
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
function summarize() {
  const count = status => all.filter(t => t[0] === status).length;
  const parts = [count("released") + " released", count("snapshot") + " in the latest snapshot"];
  if (count("verified")) parts.push(count("verified") + " tested locally but not released");
  if (count("mostly")) parts.push(count("mostly") + " confirmed on the main platforms only");
  return parts.join(", ");
}
function mountSnapshot() {
  const root = document.querySelector("#roadmap-snapshot");
  if (!root) return;
  root.append(element("p", "roadmap-eyebrow", "Latest snapshot"), element("h2", "", "SolarSim Civ " + snapshot.game));
  root.append(element("p", "", "Published " + snapshot.published + ". Protocol " + snapshot.protocol + ", paired with SDK " + snapshot.sdk + ". This is a testing build; the default download is still " + snapshot.stable + "."));
  const columns = element("div", "roadmap-snapshot-columns");
  for (const [title, items] of [["What works now", snapshot.highlights], ["Known limits", snapshot.limits]]) {
    const column = element("div", "");
    const list = element("ul", "");
    for (const item of items) list.append(element("li", "", item));
    column.append(element("h3", "", title), list); columns.append(column);
  }
  const links = element("p", "roadmap-snapshot-links");
  for (const [label, href] of [["Read the snapshot guide", snapshot.docs], ["Read the patch notes", snapshot.release]]) {
    const link = element("a", "", label); link.href = href; links.append(link);
  }
  root.append(columns, links);
  if (!next || !next.highlights.length) return;
  const coming = element("div", "roadmap-next"), list = element("ul", "");
  for (const item of next.highlights) list.append(element("li", "", item));
  const guide = element("a", "", "Read what's coming"); guide.href = next.docs;
  const line = element("p", "roadmap-snapshot-links"); line.append(guide);
  coming.append(element("p", "roadmap-eyebrow", "Tested locally, not released"), element("h3", "", "Coming in " + next.game), list, line);
  root.append(coming);
}
function mountRoadmap() {
  const root = document.querySelector("#roadmap-milestones");
  if (!root) return;
  const overview = document.querySelector("#roadmap-overview");
  const heading = element("div", "roadmap-summary-top");
  const value = element("div", "");
  value.append(element("span", "roadmap-eyebrow", "Acceptance checks verified"), element("strong", "roadmap-percent", total + "%"));
  const note = element("p", "", measured(all) + " of " + all.length + " checks verified across " + milestones.length + " milestones: " + summarize() + ".");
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
mountSnapshot();
mountRoadmap();

