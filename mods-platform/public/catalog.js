import { wireImages } from "./carousel.js?v=1";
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
const icon = m => m.iconUrl && /^\/v1\/mods\/[a-z0-9_.-]+\/icon(?:\?v=\d+)?$/.test(m.iconUrl) ? '<img class="project-icon project-icon-image" src="'+esc(m.iconUrl)+'" alt="" loading="lazy">' : '<span class="project-icon" aria-hidden="true">'+esc((m.name||m.slug||"M").slice(0,2).toUpperCase())+'</span>';
const badge = m => m.official===true ? ' <span class="official-badge">Official add-on</span>' : "";
const card = m => '<article class="catalog-card">'+icon(m)+'<div class="catalog-card-copy"><h3><a href="/mod/'+encodeURIComponent(m.slug)+'">'+esc(m.name)+'</a>'+badge(m)+'</h3><div class="catalog-byline">by '+esc(m.author||"Unknown creator")+'</div><p>'+esc(m.summary||"No summary provided.")+'</p><div class="catalog-tags">'+tags([m.side],platform)+tags(m.categories)+tags(m.projectMeta?.featuredTags)+tags(m.latestVersion?.gameVersions,gameLabel)+'</div></div><div class="catalog-card-stats"><strong>'+count(m.downloads)+'</strong><span>downloads</span><small>Updated '+date(m.updatedAt)+'</small></div></article>';
const sourceCode = v => {const s=v.sourceCode;return s && /^\/v1\/versions\/[a-zA-Z0-9_-]+\/source$/.test(s.url) ? '<h4>Source code (optional)</h4><p><a href="'+esc(s.url)+'">'+esc(s.name)+'</a> · '+size(s.size)+'</p><p class="muted">For reading and building the mod yourself. You don\'t need it to play.</p><code class="hash-value">SHA-256 '+esc(s.sha256)+'</code>' : ""};
const imageButton = i => '<button type="button" class="image-open" data-image="'+esc(i.id)+'" aria-label="View image: '+esc(i.caption||"Project screenshot")+'"><img src="'+esc(i.url)+'" alt="'+esc(i.caption||"Project screenshot")+'" loading="lazy" width="'+Number(i.width)+'" height="'+Number(i.height)+'"></button>';
const md = source => {
  const out=[]; let paragraph=[], list=[];
  const flushParagraph=()=>{if(paragraph.length){out.push('<p>'+esc(paragraph.join(" "))+'</p>');paragraph=[]}};
  const flushList=()=>{if(list.length){out.push('<ul>'+list.map(item=>'<li>'+esc(item)+'</li>').join("")+'</ul>');list=[]}};
  for(const line of String(source||"").split(/\r?\n/)){
    const h=line.match(/^(#{1,4})\s+(.+)$/), li=line.match(/^\s*[-*]\s+(.+)$/);
    if(h){flushParagraph();flushList();const level=Math.min(5,h[1].length+1);out.push('<h'+level+'>'+esc(h[2])+'</h'+level+'>')}
    else if(li){flushParagraph();list.push(li[1])}
    else if(!line.trim()){flushParagraph();flushList()}
    else{flushList();paragraph.push(line.trim())}
  }
  flushParagraph();flushList();return out.join("");
};
// The game version chosen anywhere on the site. "any", the default, = no check. The server decides what runs on it.
let game="any", games={current:"",versions:[]};
const chosenGame=()=>game;
const gameOptions=()=>'<option value="any">Any game version</option>'+games.versions.map(v=>'<option value="'+esc(v)+'">'+esc(gameLabel(v))+(v===games.current?" (current release)":"")+'</option>').join("");
const gamesReady=()=>gamesReady.p||(gamesReady.p=json("/v1/game-versions").then(d=>{games=d}).catch(()=>{gamesReady.p=null}));
let page=0, serial=0, projectSerial=0, initialized=false, shownGame="";
const limit=20;
async function json(path) {const res=await fetch(path,{cache:"no-store"});if(!res.ok) throw Error("Request failed ("+res.status+")");return res.json()}
export function initCatalog(){
  if(initialized)return;initialized=true;
  const controls=$("q").closest(".controls"), grid=$("grid");
  const layout=document.createElement("section");layout.id="catalog-layout";layout.className="catalog-layout";
  controls.before(layout);
  layout.innerHTML='<aside class="catalog-filters"><div class="filter-heading"><h2>Filters</h2><button id="filter-reset" type="button" class="catalog-link">Reset</button></div><div id="filter-fields"></div><label>Category<select id="category"><option value="">All categories</option>'+["Gameplay","Technology","Economy","World generation","Interface","Visuals","Utilities","Server administration"].map(x=>'<option value="'+x.toLowerCase()+'">'+x+'</option>').join("")+'</select></label><label class="official-filter"><input type="checkbox" id="official"> Official add-ons only</label><label>Game version<select id="gameVersion"></select></label><div class="catalog-help"><h3>Build something new</h3><p>Use the SolarSim SDK to create your own mod.</p><a href="https://docs.solarsim.fun">SDK documentation →</a></div></aside><div class="catalog-main"><div class="catalog-head"><h2>Explore mods</h2><label class="catalog-sort">Sort by <span id="sort-slot"></span></label></div><div id="search-slot" class="catalog-search"></div><div class="catalog-results"><span id="result-count" role="status"></span><div class="view-select"><button type="button" id="view-list" aria-pressed="true">List</button><button type="button" id="view-grid" aria-pressed="false">Grid</button></div></div><div id="grid-slot"></div><nav id="catalog-pages" aria-label="Result pages"></nav></div>';
  [["side","Environment"],["platform","Platform"]].forEach(([id,label])=>{const l=document.createElement("label");l.textContent=label;l.append($(id));$("filter-fields").append(l)});
  $("sort-slot").append($("sort"));$("search-slot").append($("q"),$("go"));$("q").setAttribute("aria-label","Search mods");$("grid-slot").append(grid);controls.remove();
  grid.className="catalog-list";
  const project=document.createElement("section");project.id="project-page";project.hidden=true;layout.after(project);
  $("filter-reset").onclick=()=>{["q","side","platform","category"].forEach(id=>$(id).value="");$("official").checked=false;game=$("gameVersion").value="any";$("sort").value="downloads";loadCatalog()};
  $("category").onchange=$("official").onchange=()=>loadCatalog();$("gameVersion").onchange=()=>{game=$("gameVersion").value;loadCatalog()};
  for(const mode of ["list","grid"]){$("view-"+mode).onclick=()=>{grid.className="catalog-"+mode;for(const other of ["list","grid"])$("view-"+other).setAttribute("aria-pressed",String(other===mode))}}
  window.addEventListener("hashchange",route);window.addEventListener("popstate",route);
  document.addEventListener("click",e=>{ // opens a mod without loading the page again, which keeps the chosen game version
    const a=e.target.closest?.('a[href^="/mod/"]');if(!a||e.defaultPrevented||e.button||e.ctrlKey||e.metaKey||e.shiftKey||e.altKey)return;
    e.preventDefault();history.pushState(null,"",a.getAttribute("href"));route();window.dispatchEvent(new HashChangeEvent("hashchange"));
  });
  route();
}
export async function loadCatalog(keepPage=false){
  if(!initialized)initCatalog();
  if(keepPage!==true)page=0;
  const id=++serial;
  $("result-count").textContent="Loading projects…";
  await gamesReady();if(id!==serial)return;
  $("gameVersion").innerHTML=gameOptions();$("gameVersion").value=chosenGame()||"any";
  const p=new URLSearchParams({sort:$("sort").value,limit,offset:page*limit});
  if(chosenGame())p.set("gameVersion",chosenGame());
  for(const key of ["q","side","platform","category"])if($(key).value.trim())p.set(key,$(key).value.trim());
  $("result-count").textContent="Loading projects…";$("catalog-pages").replaceChildren();
  try{
    const only=$("official").checked, officials=new URLSearchParams(p), others=new URLSearchParams(p);
    if(!only){officials.set("limit",50);officials.set("offset",0)}officials.set("official","1");others.set("official","0");
    const [official,data]=await Promise.all([json("/v1/search?"+officials),only?{hits:[],total:0}:json("/v1/search?"+others)]);if(id!==serial)return;shownGame=chosenGame();
    const hits=data.hits||[], first=only||page===0?official.hits||[]:[], paged=Number((only?official:data).total||0), total=Number(official.total||0)+Number(data.total||0);
    $("result-count").textContent=count(total)+" "+(total===1?"project":"projects");
    $("grid").innerHTML=hits.length||first.length?(first.length?'<h3 class="catalog-section">Official add-ons</h3>'+first.map(card).join("")+(hits.length?'<h3 class="catalog-section">Community mods</h3>':""):"")+hits.map(card).join(""):'<div class="catalog-empty"><span class="empty-symbol" aria-hidden="true">✧</span><h3>'+(p.has("q")||p.has("category")||p.has("side")||p.has("platform")||only?"No matching mods":chosenGame()&&chosenGame()!=="any"?"No mods for "+esc(gameLabel(chosenGame())):"No mods published yet")+'</h3><p>'+(p.has("q")||p.has("category")||p.has("side")||p.has("platform")||only||(chosenGame()&&chosenGame()!=="any")?"Try a different search or game version, or reset your filters.":"Projects will appear here when creators publish them.")+'</p></div>';
    if(paged>limit){const pages=$("catalog-pages");for(const [label,delta,disabled] of [["Previous",-1,page===0],["Next",1,(page+1)*limit>=paged]]){const b=document.createElement("button");b.type="button";b.textContent=label;b.disabled=disabled;b.onclick=()=>{page+=delta;loadCatalog(true)};pages.append(b)}const span=document.createElement("span");span.textContent="Page "+(page+1)+" of "+Math.ceil(paged/limit);pages.insertBefore(span,pages.lastChild)}
  }catch(e){if(id===serial){$("result-count").textContent="Could not load projects";$("grid").innerHTML='<div class="catalog-empty"><h3>Catalog unavailable</h3><p>'+esc(e.message)+'</p><button type="button" id="catalog-retry">Retry</button></div>';$("catalog-retry").onclick=()=>loadCatalog(true)}}
}
let routed="";
const baseTitle="Mods | SolarSim Civ";
/** A mod is at /mod/<slug>, so that it has its own link preview. Older #mod/<slug> links are moved there. */
function route(){
  const old=location.hash.match(/^#mod\/([^/]+)$/);
  if(old)history.replaceState(null,"","/mod/"+old[1]);
  else if(location.hash&&location.pathname.startsWith("/mod/"))history.replaceState(null,"","/"+location.hash);
  if(routed===location.href)return;routed=location.href;
  const match=location.pathname.match(/^\/mod\/([^/]+)\/?$/);
  if(!match)document.title=baseTitle;
  const hero=document.querySelector(".mods-hero");
  const manager=/^#manager(?:\/|$)/.test(location.hash);
  if(hero)hero.hidden=Boolean(match)||manager;
  document.body.classList.toggle("viewing-project",Boolean(match));
  document.body.classList.toggle("viewing-manager",manager);
  if(manager){projectSerial++;$("project-page").hidden=true;$("catalog-layout").hidden=true;return}
  if(!match){projectSerial++;$("project-page").hidden=true;$("catalog-layout").hidden=false;if(shownGame!==chosenGame())loadCatalog();return}
  $("catalog-layout").hidden=true;$("project-page").hidden=false;window.scrollTo(0,0);
  let slug;try{slug=decodeURIComponent(match[1])}catch{slug=""}
  showProject(slug);
}
function versionCard(v){
  const deps=(v.dependencies||[]).map(d=>'<li>'+esc(typeof d==="string"?d:[d.slug||d.modId||d.project_id||d.id,d.version,d.type||d.dependency_type].filter(Boolean).join(" · ")||"Dependency")+'</li>').join("");
  return '<article class="version-card"><div class="version-top"><div><h3>'+esc(v.version)+'</h3><div class="catalog-tags">'+tags(v.gameVersions,gameLabel)+tags(v.platforms,platform)+'</div></div>'+download(v)+'</div><p class="muted">'+esc(v.fileName)+' · '+size(v.fileSize)+' · '+count(v.downloads)+' downloads · '+date(v.createdAt)+'</p><details><summary>Release details & checksums</summary><div class="release-detail"><h4>Changelog</h4>'+(md(v.changelog)||'<p>No changelog provided.</p>')+'<h4>Dependencies</h4>'+(deps?'<ul>'+deps+'</ul>':'<p>No dependencies listed.</p>')+'<h4>SHA-256</h4><code class="hash-value">'+esc(v.sha256||"Unavailable")+'</code>'+(v.sha512?'<h4>SHA-512</h4><code class="hash-value">'+esc(v.sha512)+'</code>':'')+sourceCode(v)+'<h4>Signature</h4><p>'+ (v.signed?'Signed and checked'+(v.signerFingerprint?' · '+esc(v.signerFingerprint):''):'Not signed')+'</p></div></details></article>';
}
/** The official label, for staff. The server checks the role again when it is used. */
async function staffTools(m,done,current){
  const {user}=await json("/api/me").catch(()=>({}));if(!user?.isStaff||!current())return;
  const box=$("staff-tools");box.hidden=false;
  box.innerHTML='<h3>Staff</h3><button type="button" class="u-btn u-btn-secondary nav-action-btn">'+(m.official?"Remove the official label":"Mark as official add-on")+'</button><p role="alert"></p>';
  const button=box.querySelector("button");
  button.onclick=async()=>{button.disabled=true;try{
    const res=await fetch("/v1/mods/"+encodeURIComponent(m.slug)+"/official",{method:"PATCH",credentials:"same-origin",headers:{"Content-Type":"application/json"},body:JSON.stringify({official:!m.official})});
    if(!res.ok)throw Error((await res.json().catch(()=>({}))).error||"Request failed ("+res.status+")");
    shownGame=null;done();
  }catch(e){box.querySelector("p").textContent=e.message;button.disabled=false}};
}
/** The images the creator picked for the top of the Overview, or else the newest three. */
async function overviewImages(slug,content,current){
  const data=await json("/v1/mods/"+encodeURIComponent(slug)+"/gallery").catch(()=>({}));if(!current())return;
  const images=data.images||[], picked=images.filter(i=>i.featured), shown=picked.length?picked.slice(0,3):images.slice(-3).reverse();if(!shown.length)return;
  const box=content.querySelector(".project-highlights");box.innerHTML=shown.map(imageButton).join("");box.hidden=false;
  wireImages(box,[...shown,...images.filter(i=>!shown.includes(i))]);
}
async function showProject(slug,section="overview"){
  const id=++projectSerial, root=$("project-page"), back='<a class="catalog-back" href="#catalog">← Browse mods</a>';
  root.innerHTML=back+'<p role="status">Loading project…</p>';
  try{
    await gamesReady();if(id!==projectSerial)return;
    const want=chosenGame(), pick=want?"?gameVersion="+encodeURIComponent(want):"", base="/v1/mods/"+encodeURIComponent(slug);
    const [m,data,fits]=await Promise.all([json(base+pick),json(base+"/versions"),json(base+"/versions"+pick)]);if(id!==projectSerial)return;
    document.title=m.name+" - SolarSim Civ mod";const versions=data.versions||[], matching=fits.versions||[], latest=m.latestVersion, madeFor=[...new Set(versions.flatMap(v=>v.gameVersions||[]))], source=urlSafe(m.sourceUrl);
    const meta=m.projectMeta||{}, disclosures=Object.entries({aiGenerated:"AI-generated content",telemetry:"Telemetry or data collection",advertising:"Advertisements",paidFeatures:"Paid features"}).filter(([key])=>meta.disclosures?.[key]).map(([,label])=>label);
    const projectMetaBlock=(disclosures.length||meta.disclosureNotes?'<section><h3>Disclosures</h3><div class="catalog-tags">'+tags(disclosures)+'</div>'+(meta.disclosureNotes?'<p>'+esc(meta.disclosureNotes)+'</p>':'')+'</section>':'')+(Object.keys(meta.links||{}).length?'<section><h3>Project links</h3><div class="project-external-links">'+Object.entries({documentation:"Documentation",issues:"Issue tracker",discord:"Discord",donations:"Donations"}).filter(([k])=>urlSafe(meta.links[k])).map(([k,label])=>'<a href="'+urlSafe(meta.links[k])+'">'+label+' →</a>').join("")+'</div></section>':'');
    root.innerHTML=back+'<header class="project-heading">'+icon(m)+'<div><h1>'+esc(m.name)+badge(m)+'</h1><p>'+esc(m.summary||"")+'</p><span class="muted">by '+esc(m.author||"Unknown creator")+'</span></div><div class="project-get"><label>Game version <select id="project-game">'+gameOptions()+'</select></label>'+(latest?download(latest)+'<small>Version '+esc(latest.version)+' for '+esc((latest.gameVersions||[]).map(gameLabel).join(", "))+'</small>':'<small role="status">'+(versions.length?'No release for this game version':'No releases yet')+'</small>')+'</div></header><nav class="project-tabs" aria-label="Project sections"><button type="button" data-section="overview">Overview</button><button type="button" data-section="versions">Versions ('+versions.length+')</button><button type="button" data-section="changelog">Changelog</button><button type="button" data-section="gallery">Gallery</button></nav><div class="project-layout"><div><section id="project-content" class="project-content"></section></div><aside class="project-aside"><section><h3>Compatibility</h3><h4>Game versions</h4><div class="catalog-tags">'+(tags(madeFor,gameLabel)||"No releases yet")+'</div><h4>Environment</h4><p>'+esc(platform(m.side))+'</p><h4>Platforms</h4><div class="catalog-tags">'+tags(m.platforms,platform)+'</div></section><section><h3>Project information</h3><dl><dt>Downloads</dt><dd>'+count(m.downloads)+'</dd><dt>License</dt><dd>'+esc(m.license||"Not specified")+'</dd><dt>Published</dt><dd>'+date(m.createdAt)+'</dd><dt>Updated</dt><dd>'+date(m.updatedAt)+'</dd></dl>'+(source?'<a href="'+source+'">Source code →</a>':'')+'</section>'+(latest&&sourceCode(versions.find(v=>v.id===latest.id)||{})?'<section class="project-source">'+sourceCode(versions.find(v=>v.id===latest.id))+'</section>':'')+'<section id="staff-tools" hidden></section><section><h3>Creator</h3><p>'+esc(m.author||"Unknown creator")+'</p></section>'+projectMetaBlock+'</aside></div>';
    function tab(name){root.querySelectorAll("[data-section]").forEach(b=>b.setAttribute("aria-pressed",String(b.dataset.section===name)));const content=$("project-content");
      if(name==="overview"){content.innerHTML='<div class="project-highlights" hidden></div><h2>About this mod</h2><div class="project-description">'+(md(m.description)||'<p>No description provided.</p>')+'</div><div class="project-install"><h3>Install with the server console</h3><pre><code>mods install '+esc(m.slug)+(latest&&want!=="any"&&want!==games.current?' '+esc(latest.id):'')+'</code></pre></div>';overviewImages(slug,content,()=>id===projectSerial&&root.querySelector('[data-section="overview"]').getAttribute("aria-pressed")==="true");return}
      if(name==="gallery"){
        content.innerHTML='<h2>Gallery</h2><p role="status">Loading screenshots...</p>';
        json("/v1/mods/"+encodeURIComponent(slug)+"/gallery").then(data=>{
          if(id!==projectSerial||root.querySelector('[data-section="gallery"]').getAttribute("aria-pressed")!=="true")return;
          const images=data.images||[];content.innerHTML='<h2>Gallery</h2><div class="project-gallery">'+(images.map(i=>'<figure>'+imageButton(i)+(i.caption?'<figcaption>'+esc(i.caption)+'</figcaption>':'')+'</figure>').join("")||'<p>No screenshots have been uploaded yet.</p>')+'</div>';wireImages(content,images);
        }).catch(e=>{if(id===projectSerial&&root.querySelector('[data-section="gallery"]').getAttribute("aria-pressed")==="true")content.innerHTML='<h2>Gallery</h2><p>'+esc(e.message)+'</p>'});return
      }
      if(name==="changelog"){content.innerHTML='<h2>Changelog</h2>'+(versions.length?versions.map(v=>'<article class="changelog-entry"><h3>'+esc(v.version)+'</h3><p class="muted">'+date(v.createdAt)+'</p>'+(md(v.changelog)||'<p>No changelog provided.</p>')+'</article>').join(""):'<p>No releases yet.</p>');return}
      content.innerHTML='<div class="version-filter"><h2>Versions</h2><label>Show <select id="version-game">'+(want&&want!=="any"?'<option value="fits">Releases for '+esc(gameLabel(want))+'</option>':'')+'<option value="">All releases</option></select></label></div><div id="version-list"></div>';
      const render=()=>{$("version-list").innerHTML=($("version-game").value==="fits"?matching:versions).map(versionCard).join("")||'<p>No matching releases.</p>'};$("version-game").onchange=render;render();
    }root.querySelectorAll("[data-section]").forEach(b=>b.onclick=()=>tab(b.dataset.section));$("project-game").value=want||"any";$("project-game").onchange=()=>{game=$("project-game").value;showProject(slug,root.querySelector('[data-section][aria-pressed="true"]')?.dataset.section)};tab(section);
    staffTools(m,()=>{if(id===projectSerial)showProject(slug,root.querySelector('[data-section][aria-pressed="true"]')?.dataset.section)},()=>id===projectSerial);
  }catch(e){if(id===projectSerial)root.innerHTML=back+'<div class="catalog-empty"><h2>Project unavailable</h2><p>'+esc(e.message)+'</p></div>'}
}
