const $ = id => document.getElementById(id);
const esc = value => String(value ?? "").replace(/[&<>"']/g, c => ({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
export const gameLabel = value => String(value ?? "").replace(/^(?:Alpha\s+|a)?(0\.\d[^\s]*)$/i, "Alpha $1");
const labels = {android:"Android",desktop:"Desktop",server:"Dedicated server",ios:"iOS / iPadOS",tvos:"Apple TV",xbox:"Xbox",vita:"PS Vita",wii:"Nintendo Wii",universal:"Client + server",client:"Client only"};
const platform = x => labels[x] || x;
const tags = (items, format = x => x) => (items || []).map(x => '<span class="tag">'+esc(format(x))+'</span>').join("");
const date = x => x && Number.isFinite(new Date(x).getTime()) ? new Date(x).toLocaleDateString() : "—";
const count = x => Number(x || 0).toLocaleString();
const size = x => Number(x) >= 1048576 ? (Number(x)/1048576).toFixed(1)+" MB" : Math.max(1,Math.round(Number(x)/1024))+" KB";
const urlSafe = x => {try {if(!x)return "";const u = new URL(x,location.origin);return ["https:","http:"].includes(u.protocol) ? esc(u.href) : ""}catch{return ""}};
const download = v => v && /^\/v1\/versions\/[a-zA-Z0-9_-]+\/download$/.test(v.downloadUrl) ? '<a class="u-btn u-btn-gold catalog-download" href="'+esc(v.downloadUrl)+'">Download</a>' : "";
const icon = m => '<span class="project-icon" aria-hidden="true">'+esc((m.name||m.slug||"M").slice(0,2).toUpperCase())+'</span>';
const md = source => String(source || "").split(/\r?\n/).map(line => {
  const h=line.match(/^(#{1,4})\s+(.+)$/); if(h) return '<h'+Math.min(5,h[1].length+1)+'>'+esc(h[2])+'</h'+Math.min(5,h[1].length+1)+'>';
  if(/^[-*] /.test(line)) return '<div class="md-bullet">• '+esc(line.slice(2))+'</div>';
  return line ? '<p>'+esc(line)+'</p>' : '';
}).join("");
let page=0, serial=0, projectSerial=0, initialized=false;
const limit=20;
async function json(path) {const res=await fetch(path,{cache:"no-store"});if(!res.ok) throw Error("Request failed ("+res.status+")");return res.json()}
export function initCatalog(){
  if(initialized)return;initialized=true;
  const controls=$("q").closest(".controls"), grid=$("grid");
  const layout=document.createElement("section");layout.id="catalog-layout";layout.className="catalog-layout";
  controls.before(layout);
  layout.innerHTML='<aside class="catalog-filters"><div class="filter-heading"><h2>Filters</h2><button id="filter-reset" type="button" class="catalog-link">Reset</button></div><div id="filter-fields"></div><label>Category<select id="category"><option value="">All categories</option>'+["Gameplay","Technology","Economy","World generation","Interface","Visuals","Utilities","Server administration"].map(x=>'<option value="'+x.toLowerCase()+'">'+x+'</option>').join("")+'</select></label><label>Game version<select id="gameVersion"><option value="">All game versions</option><option value="0.8.8c8.6">Alpha 0.8.8c8.6</option></select></label><div class="catalog-help"><h3>Build something new</h3><p>Use the SolarSim SDK to create your own mod.</p><a href="https://docs.solarsim.fun">SDK documentation →</a></div></aside><div class="catalog-main"><div class="catalog-head"><h2>Explore mods</h2><label class="catalog-sort">Sort by <span id="sort-slot"></span></label></div><div id="search-slot" class="catalog-search"></div><div class="catalog-results"><span id="result-count" role="status"></span><div class="view-select"><button type="button" id="view-list" aria-pressed="true">List</button><button type="button" id="view-grid" aria-pressed="false">Grid</button></div></div><div id="grid-slot"></div><nav id="catalog-pages" aria-label="Result pages"></nav></div>';
  [["side","Environment"],["platform","Platform"]].forEach(([id,label])=>{const l=document.createElement("label");l.textContent=label;l.append($(id));$("filter-fields").append(l)});
  $("sort-slot").append($("sort"));$("search-slot").append($("q"),$("go"));$("q").setAttribute("aria-label","Search mods");$("grid-slot").append(grid);controls.remove();
  grid.className="catalog-list";
  const project=document.createElement("section");project.id="project-page";project.hidden=true;layout.after(project);
  $("filter-reset").onclick=()=>{["q","side","platform","category","gameVersion"].forEach(id=>$(id).value="");$("sort").value="downloads";loadCatalog()};
  $("category").onchange=()=>loadCatalog();$("gameVersion").onchange=()=>loadCatalog();
  for(const mode of ["list","grid"]){$("view-"+mode).onclick=()=>{grid.className="catalog-"+mode;for(const other of ["list","grid"])$("view-"+other).setAttribute("aria-pressed",String(other===mode))}}
  // Keep existing creator operations, but organize sections into a dashboard.
  const creator=$("creator-panel"), cards=[...creator.querySelectorAll(".panel-card")];
  const nav=document.createElement("nav");nav.className="creator-tabs";nav.setAttribute("aria-label","Creator sections");
  const names=["Create project","My projects","API tokens"];
  function select(i){cards.forEach((card,j)=>card.hidden=i!==j);[...nav.children].forEach((b,j)=>b.setAttribute("aria-pressed",String(i===j)))}
  names.forEach((name,i)=>{const b=document.createElement("button");b.type="button";b.textContent=name;b.onclick=()=>select(i);nav.append(b)});
  if(cards.length===3){cards[0].before(nav);select(1);window.addEventListener("catalog-created",()=>select(1))}
  window.addEventListener("hashchange",route);
  route();
}
export async function loadCatalog(keepPage=false){
  if(!initialized)initCatalog();
  if(keepPage!==true)page=0;
  const id=++serial, p=new URLSearchParams({sort:$("sort").value,limit,offset:page*limit});
  for(const key of ["q","side","platform","category","gameVersion"])if($(key).value.trim())p.set(key,$(key).value.trim());
  $("result-count").textContent="Loading projects…";$("catalog-pages").replaceChildren();
  try{
    const data=await json("/v1/search?"+p);if(id!==serial)return;
    const hits=data.hits||[], total=Number(data.total||0);
    $("result-count").textContent=count(total)+" "+(total===1?"project":"projects");
    $("grid").innerHTML=hits.length?hits.map(m=>'<article class="catalog-card">'+icon(m)+'<div class="catalog-card-copy"><h3><a href="#mod/'+encodeURIComponent(m.slug)+'">'+esc(m.name)+'</a></h3><div class="catalog-byline">by '+esc(m.author||"Unknown creator")+'</div><p>'+esc(m.summary||"No summary provided.")+'</p><div class="catalog-tags">'+tags([m.side],platform)+tags(m.categories)+tags(m.latestVersion?.gameVersions,gameLabel)+'</div></div><div class="catalog-card-stats"><strong>'+count(m.downloads)+'</strong><span>downloads</span><small>Updated '+date(m.updatedAt)+'</small></div></article>').join(""):'<div class="catalog-empty"><span class="empty-symbol" aria-hidden="true">✧</span><h3>'+(p.has("q")||p.has("category")||p.has("side")||p.has("platform")||p.has("gameVersion")?"No matching mods":"No mods published yet")+'</h3><p>'+(p.has("q")||p.has("category")||p.has("side")||p.has("platform")||p.has("gameVersion")?"Try a different search or reset your filters.":"Projects will appear here when creators publish them.")+'</p></div>';
    if(total>limit){const pages=$("catalog-pages");for(const [label,delta,disabled] of [["Previous",-1,page===0],["Next",1,(page+1)*limit>=total]]){const b=document.createElement("button");b.type="button";b.textContent=label;b.disabled=disabled;b.onclick=()=>{page+=delta;loadCatalog(true)};pages.append(b)}const span=document.createElement("span");span.textContent="Page "+(page+1)+" of "+Math.ceil(total/limit);pages.insertBefore(span,pages.lastChild)}
  }catch(e){if(id===serial){$("result-count").textContent="Could not load projects";$("grid").innerHTML='<div class="catalog-empty"><h3>Catalog unavailable</h3><p>'+esc(e.message)+'</p><button type="button" id="catalog-retry">Retry</button></div>';$("catalog-retry").onclick=()=>loadCatalog(true)}}
}
function route(){
  const match=location.hash.match(/^#mod\/([^/]+)$/);
  if(!match){projectSerial++;$("project-page").hidden=true;$("catalog-layout").hidden=false;return}
  $("catalog-layout").hidden=true;$("project-page").hidden=false;
  let slug;try{slug=decodeURIComponent(match[1])}catch{slug=""}
  showProject(slug);
}
function versionCard(v){
  const deps=(v.dependencies||[]).map(d=>'<li>'+esc(typeof d==="string"?d:[d.slug||d.modId||d.project_id||d.id,d.version,d.type||d.dependency_type].filter(Boolean).join(" · ")||"Dependency")+'</li>').join("");
  return '<article class="version-card"><div class="version-top"><div><h3>'+esc(v.version)+'</h3><div class="catalog-tags">'+tags(v.gameVersions,gameLabel)+tags(v.platforms,platform)+'</div></div>'+download(v)+'</div><p class="muted">'+esc(v.fileName)+' · '+size(v.fileSize)+' · '+count(v.downloads)+' downloads · '+date(v.createdAt)+'</p><details><summary>Release details & checksums</summary><div class="release-detail"><h4>Changelog</h4>'+(md(v.changelog)||'<p>No changelog provided.</p>')+'<h4>Dependencies</h4>'+(deps?'<ul>'+deps+'</ul>':'<p>No dependencies listed.</p>')+'<h4>SHA-256</h4><code class="hash-value">'+esc(v.sha256||"Unavailable")+'</code>'+(v.sha512?'<h4>SHA-512</h4><code class="hash-value">'+esc(v.sha512)+'</code>':'')+'<h4>Signature</h4><p>'+ (v.signed?'Marked signed':'No signature reported')+'</p></div></details></article>';
}
async function showProject(slug){
  const id=++projectSerial, root=$("project-page"), back='<a class="catalog-back" href="#catalog">← Browse mods</a>';
  root.innerHTML=back+'<p role="status">Loading project…</p>';
  try{
    const [m,data]=await Promise.all([json("/v1/mods/"+encodeURIComponent(slug)),json("/v1/mods/"+encodeURIComponent(slug)+"/versions")]);if(id!==projectSerial)return;
    const versions=data.versions||[], latest=versions[0], games=[...new Set(versions.flatMap(v=>v.gameVersions||[]))], source=urlSafe(m.sourceUrl);
    root.innerHTML=back+'<header class="project-heading">'+icon(m)+'<div><h1>'+esc(m.name)+'</h1><p>'+esc(m.summary||"")+'</p><span class="muted">by '+esc(m.author||"Unknown creator")+'</span></div>'+download(latest)+'</header><div class="project-layout"><div><nav class="project-tabs" aria-label="Project sections"><button type="button" data-section="overview">Overview</button><button type="button" data-section="versions">Versions ('+versions.length+')</button><button type="button" data-section="changelog">Changelog</button></nav><section id="project-content" class="project-content"></section></div><aside class="project-aside"><section><h3>Compatibility</h3><h4>Game versions</h4><div class="catalog-tags">'+(tags(games,gameLabel)||"No releases yet")+'</div><h4>Environment</h4><p>'+esc(platform(m.side))+'</p><h4>Platforms</h4><div class="catalog-tags">'+tags(m.platforms,platform)+'</div></section><section><h3>Project information</h3><dl><dt>Downloads</dt><dd>'+count(m.downloads)+'</dd><dt>License</dt><dd>'+esc(m.license||"Not specified")+'</dd><dt>Published</dt><dd>'+date(m.createdAt)+'</dd><dt>Updated</dt><dd>'+date(m.updatedAt)+'</dd></dl>'+(source?'<a href="'+source+'">Source code →</a>':'')+'</section><section><h3>Creator</h3><p>'+esc(m.author||"Unknown creator")+'</p></section></aside></div>';
    function tab(name){root.querySelectorAll("[data-section]").forEach(b=>b.setAttribute("aria-pressed",String(b.dataset.section===name)));const content=$("project-content");
      if(name==="overview"){content.innerHTML='<h2>About this mod</h2><div class="project-description">'+(md(m.description)||'<p>No description provided.</p>')+'</div><h3>Install with the server console</h3><pre><code>mods install '+esc(m.slug)+'</code></pre>'+(latest?'<h3>Latest release</h3>'+versionCard(latest):'');return}
      if(name==="changelog"){content.innerHTML='<h2>Changelog</h2>'+(versions.length?versions.map(v=>'<article class="version-card"><h3>'+esc(v.version)+'</h3><p class="muted">'+date(v.createdAt)+'</p>'+(md(v.changelog)||'<p>No changelog provided.</p>')+'</article>').join(""):'<p>No releases yet.</p>');return}
      content.innerHTML='<div class="version-filter"><h2>Versions</h2><label>Game version <select id="version-game"><option value="">All versions</option>'+games.map(g=>'<option value="'+esc(g)+'">'+esc(gameLabel(g))+'</option>').join("")+'</select></label></div><div id="version-list"></div>';
      const render=()=>{$("version-list").innerHTML=versions.filter(v=>!$("version-game").value||(v.gameVersions||[]).includes($("version-game").value)).map(versionCard).join("")||'<p>No matching releases.</p>'};$("version-game").onchange=render;render();
    }root.querySelectorAll("[data-section]").forEach(b=>b.onclick=()=>tab(b.dataset.section));tab("overview");
  }catch(e){if(id===projectSerial)root.innerHTML=back+'<div class="catalog-empty"><h2>Project unavailable</h2><p>'+esc(e.message)+'</p></div>'}
}
