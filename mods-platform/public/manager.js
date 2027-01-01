import { wireImages } from "./carousel.js?v=1";
const $=id=>document.getElementById(id);
const esc=v=>String(v??"").replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]));
const platforms={android:"Android",desktop:"Desktop",server:"Dedicated server",ios:"iOS / iPadOS",tvos:"Apple TV",xbox:"Xbox",vita:"PS Vita",wii:"Nintendo Wii"};
const sections=[["general","General"],["disclosures","Disclosures"],["tags","Tags"],["description","Description"],["versions","Versions"],["license","License"],["gallery","Gallery"],["links","Links"],["analytics","Analytics"]];
const categoryOptions=["gameplay","technology","economy","world generation","interface","visuals","utilities","server administration"];
const disclosureKeys={aiGenerated:"AI-generated content",telemetry:"Telemetry or data collection",advertising:"Advertisements",paidFeatures:"Paid features"};
const linkKeys={documentation:"Documentation",issues:"Issue tracker",discord:"Discord",donations:"Donations"};
let root, cards, nav, opts, serial=0;
const managerRoute=()=>location.hash.match(/^#manager(?:\/([^/]+))?(?:\/([^/]+))?$/);
const modPath=slug=>"/v1/mods/"+encodeURIComponent(slug);
const managerLink=(slug,section="general")=>"#manager/"+encodeURIComponent(slug)+"/"+section;
const btn=(text,attrs="")=>'<button type="submit" class="u-btn nav-action-btn" '+attrs+'>'+esc(text)+'</button>';
const back=(href,label)=>'<a class="catalog-back manager-back" href="'+esc(href)+'">'+esc(label)+'</a>';
const image=m=>m.iconUrl&&/^\/v1\/mods\/[a-z0-9_.-]+\/icon(?:\?v=\d+)?$/.test(m.iconUrl)?'<img class="project-icon project-icon-image" src="'+esc(m.iconUrl)+'" alt="">':'<span class="project-icon">'+esc((m.name||"M").slice(0,2).toUpperCase())+'</span>';
const field=(label,name,value,type="text",max=240)=>'<label><span>'+esc(label)+'</span><input name="'+esc(name)+'" type="'+type+'" value="'+esc(value||"")+'" maxlength="'+max+'"></label>';
const textarea=(label,name,value,max=16000)=>'<label><span>'+esc(label)+'</span><textarea name="'+esc(name)+'" rows="8" maxlength="'+max+'">'+esc(value||"")+'</textarea></label>';
const form=(fields,action="Save changes")=>'<form id="manager-edit" class="manager-form">'+fields+btn(action)+'</form>';
let chosen=null;
async function api(path,{method="GET",body,headers={}}={}){
 const res=await fetch(path,{method,body,headers,credentials:"same-origin",cache:"no-store"});
 const data=await res.json().catch(()=>({}));if(!res.ok){const err=Error(data.error||"Request failed ("+res.status+")");err.status=res.status;throw err}return data;
}
const patch=(slug,data)=>api(modPath(slug),{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify(data)});
function error(e){opts.notify(e.message||String(e),"err")}
function saved(msg="Changes saved."){opts.notify(msg,"ok")}
export function openManager(){location.hash="manager"}
export function initManager(options){
 opts=options;root=$("creator-panel"); cards=[...root.querySelectorAll(".panel-card")];
 const heading=root.querySelector(".panel-header");heading.innerHTML='<div><h2>Project Manager</h2></div><a href="#catalog" class="catalog-back manager-back">← Browse mods</a>';
 nav=document.createElement("nav");nav.className="manager-main-nav";nav.setAttribute("aria-label","Project Manager");
 nav.innerHTML='<a href="#manager">My projects</a><a href="#manager/create">Create project</a><a href="#manager/tokens">API tokens</a>';
 heading.after(nav);
 cards[0].querySelector("h3").textContent="Create project";
 cards[0].querySelector("form").insertAdjacentHTML("beforebegin",'<p class="muted">New projects are currently published immediately. Upload a release when ready.</p>');
 cards[1].querySelector("h3").remove();
 window.addEventListener("hashchange",refreshManager);refreshManager();
}
export async function refreshManager(){
 if(!root)return;const match=managerRoute(), id=++serial;root.hidden=!match;if(!match)return;
 let key="";try{key=match[1]?decodeURIComponent(match[1]):""}catch{location.hash="manager";return}const section=match[2]||"general", special=!match[2];
 nav.querySelectorAll("a").forEach(a=>a.setAttribute("aria-current",a.getAttribute("href")===(special&&key==="create"?"#manager/create":special&&key==="tokens"?"#manager/tokens":"#manager")?"page":"false"));
 cards.forEach((c,i)=>c.hidden=i!==1);
 const list=$("my-mods-list");
 list.innerHTML='<p role="status">Loading projects…</p>';
 try{
  const data=await api("/v1/my/mods");if(id!==serial)return;const mods=data.mods||[];
  if(special&&key==="create"){cards[1].hidden=true;cards[0].hidden=false;return}
  if(special&&key==="tokens"){cards[1].hidden=true;cards[2].hidden=false;await opts.loadTokens();return}
  if(!key){chosen=null;list.innerHTML='<div class="manager-list-head"><h3>Your projects ('+mods.length+')</h3><a class="u-btn u-btn-gold" href="#manager/create">Create project</a></div>'+(mods.length?mods.map(m=>'<article class="manager-project-row">'+image(m)+'<div><h3><a href="'+managerLink(m.slug)+'">'+esc(m.name)+'</a></h3><p>'+esc(m.summary||"No summary")+'</p><small>'+esc(m.downloads||0)+' downloads · '+(m.versions||[]).length+' releases</small></div><a class="u-btn u-btn-secondary nav-action-btn" href="'+managerLink(m.slug)+'">Manage</a></article>').join(""):'<div class="catalog-empty"><h3>No projects yet</h3><p>Create a project to get started.</p></div>');return}
  const m=mods.find(x=>x.slug===key);if(!m){list.innerHTML='<p>Project not found or not owned by your account.</p>'+back("#manager","← My projects");return}
  chosen=m;renderProject(m,sections.some(x=>x[0]===section)?section:"general");
 }catch(e){if(id!==serial)return;list.innerHTML=e.status===401?'<h3>Sign in to manage projects</h3><p>Use your Not a Glitch account to access your projects.</p><a class="u-btn u-btn-gold" href="/auth/nag/start?return_to=%2F%23manager">Sign in</a>':'<p role="alert">'+esc(e.message)+'</p><button id="manager-retry" type="button" class="u-btn">Retry</button>';if($("manager-retry"))$("manager-retry").onclick=refreshManager}
}
function renderProject(m,section){
 const list=$("my-mods-list");const meta=m.projectMeta||{};
 list.innerHTML=back("#manager","← My projects")+'<header class="manager-project-head">'+image(m)+'<div><h3>'+esc(m.name)+'</h3><p>'+esc(m.slug)+'</p></div><a href="/mod/'+encodeURIComponent(m.slug)+'" class="u-btn u-btn-secondary nav-action-btn">View project</a></header><div class="manager-layout"><nav class="manager-sidebar" aria-label="Project settings">'+sections.map(([id,label])=>'<a href="'+managerLink(m.slug,id)+'" aria-current="'+(section===id?"page":"false")+'">'+esc(label)+'</a>').join("")+'</nav><section id="manager-content" class="manager-content"></section></div>';
 const area=$("manager-content");let content="";
 if(section==="general"){
  content='<h2>General</h2>'+form(field("Project name","name",m.name,"text",80)+field("Summary","summary",m.summary,"text",240)+'<label><span>Project URL slug</span><input value="'+esc(m.slug)+'" readonly></label><p class="muted">Project URLs are fixed after creation.</p>')+'<div class="manager-separator"><h3>Project icon</h3><form id="manager-icon" class="manager-form"><label>Square PNG, 32–512px<input name="icon" type="file" accept="image/png" required></label>'+btn("Upload icon")+'</form></div><div class="manager-separator"><h3>Environment and platforms</h3><p>'+esc(m.side)+'</p><div class="catalog-tags">'+(m.platforms||[]).map(p=>'<span class="tag">'+esc(platforms[p]||p)+'</span>').join("")+'</div></div><div class="manager-separator"><h3>Delete project</h3><p>Remove this project and all uploaded versions.</p><button id="manager-delete" type="button" class="btn-danger-sm">Delete project</button></div>';
 }else if(section==="description"){
  content='<h2>Description</h2>'+form('<div class="manager-editor-toolbar"><button type="button" data-insert="heading">Heading</button><button type="button" data-insert="list">List</button><button type="button" id="manager-preview-toggle" aria-pressed="false">Preview</button></div>'+textarea("Markdown description","description",m.description)+'<div id="manager-preview" class="manager-preview" hidden></div>');
 }else if(section==="tags"){
  const categories=[...new Set([...categoryOptions,...(m.categories||[])])];
  content='<h2>Tags</h2>'+form('<fieldset><legend>Categories (up to 6)</legend><div class="manager-checks">'+categories.map(c=>'<label><input type="checkbox" name="category" value="'+esc(c)+'" '+((m.categories||[]).includes(c)?"checked":"")+'>'+esc(c)+'</label>').join("")+'</div></fieldset>'+field("Featured tags (up to 3, comma separated)","featuredTags",(meta.featuredTags||[]).join(", "),"text",180));
 }else if(section==="license"){
  content='<h2>License</h2>'+form(field("SPDX identifier or custom license","license",m.license,"text",40)+'<p class="muted">Examples: MIT, Apache-2.0, GPL-3.0-only, All Rights Reserved.</p>');
 }else if(section==="links"){
  content='<h2>Links</h2>'+form(field("Source code","sourceUrl",m.sourceUrl,"url",300)+Object.entries(linkKeys).map(([k,label])=>field(label,k,meta.links?.[k],"url",300)).join(""));
 }else if(section==="disclosures"){
  content='<h2>Disclosures</h2>'+form('<fieldset><legend>Content and monetization disclosures</legend><div class="manager-checks">'+Object.entries(disclosureKeys).map(([k,label])=>'<label><input type="checkbox" name="'+k+'" '+(meta.disclosures?.[k]?"checked":"")+'>'+esc(label)+'</label>').join("")+'</div></fieldset>'+textarea("Additional information","disclosureNotes",meta.disclosureNotes,1000));
 }else if(section==="versions"){
  content='<h2>Versions</h2><form id="manager-upload" class="manager-form">'+'<label><span>Mod archive</span><input name="file" type="file" accept=".ssmod,.jar" required></label><p class="muted">The version, game version and platforms come from the mod file. Each file is checked with the game\'s sandbox before it is published.</p>'+textarea("Changelog","changelog","",1000)+btn("Upload release")+'</form><div class="manager-separator"><h3>Published releases</h3>'+((m.versions||[]).map(v=>'<article class="manager-release"><div class="manager-release-head"><div><strong>v'+esc(v.version)+'</strong><p>'+esc(v.fileName)+' · '+esc(v.downloads||0)+' downloads</p></div><button type="button" class="btn-danger-sm" data-delete-version="'+esc(v.id)+'">Delete</button></div><form class="manager-form" data-edit-version="'+esc(v.id)+'">'+textarea("Release notes","changelog",v.changelog,1000)+btn("Save release notes")+'</form><form class="manager-form" data-source-version="'+esc(v.id)+'"><label><span>Source code (optional)</span><input name="source" type="file" accept=".zip" required></label><p class="muted">'+(v.sourceCode?esc(v.sourceCode.name)+' · '+Math.max(1,Math.round(v.sourceCode.size/1024))+' KB. A new file replaces it.':'A ZIP of at most 32 MB, shown on the mod\'s page. Games never download it.')+'</p>'+btn("Upload source code")+(v.sourceCode?'<button type="button" class="btn-danger-sm" data-source-remove>Remove source code</button>':'')+'</form></article>').join("")||'<p>No releases yet.</p>')+'</div>';
 }else if(section==="gallery"){
  content='<h2>Gallery</h2><form id="manager-gallery-upload" class="manager-form"><label>Screenshot<input type="file" name="image" accept="image/png,image/jpeg,image/webp" required></label>'+field("Caption","caption","","text",300)+'<p class="muted">Up to 15 screenshots, 8 MB each. PNG, JPEG and WebP accepted; images are converted to PNG and resized if necessary.</p>'+btn("Upload screenshot")+'</form><div class="manager-separator"><h3>Published screenshots</h3><p class="muted">Tick up to 3 to show at the top of your mod\'s Overview page. With none ticked, the newest 3 are shown.</p><div id="manager-gallery-list" role="status">Loading screenshots...</div></div>';
 }else if(section==="analytics"){
  const versions=m.versions||[];content='<h2>Analytics</h2><div class="manager-metrics"><div><span>Total downloads</span><strong>'+esc(m.downloads||0)+'</strong></div><div><span>Published versions</span><strong>'+versions.length+'</strong></div></div><h3>Downloads by release</h3><table class="manager-table"><thead><tr><th>Version</th><th>Downloads</th></tr></thead><tbody>'+versions.map(v=>'<tr><td>'+esc(v.version)+'</td><td>'+esc(v.downloads||0)+'</td></tr>').join("")+'</tbody></table><button id="manager-csv" type="button" class="u-btn u-btn-secondary">Export CSV</button>';
 }
 area.innerHTML=content;wire(m,section,area);
}
async function screenshotPng(file){
 if(!file||!["image/png","image/jpeg","image/webp"].includes(file.type)||file.size>24*1024*1024)throw Error("Choose a PNG, JPEG or WebP image smaller than 24 MB.");
 const bitmap=await createImageBitmap(file);
 try{
  const ratio=Math.min(1,4096/Math.max(bitmap.width,bitmap.height));
  const canvas=document.createElement("canvas");canvas.width=Math.max(1,Math.round(bitmap.width*ratio));canvas.height=Math.max(1,Math.round(bitmap.height*ratio));
  for(let pass=0;pass<5;pass++){
   canvas.getContext("2d").drawImage(bitmap,0,0,canvas.width,canvas.height);
   const blob=await new Promise(resolve=>canvas.toBlob(resolve,"image/png"));
   if(blob&&blob.size<=8388608)return blob;
   canvas.width=Math.max(1,Math.round(canvas.width*.75));canvas.height=Math.max(1,Math.round(canvas.height*.75));
  }
  throw Error("Image could not be reduced to 8 MB.");
 }finally{bitmap.close()}
}
async function managerGallery(m,area){
 const list=area.querySelector("#manager-gallery-list"),upload=area.querySelector("#manager-gallery-upload"),path=modPath(m.slug)+"/gallery";
 async function render(){
  const data=await api(path);if(!list.isConnected)return;
  list.innerHTML=(data.images||[]).map(i=>'<article class="gallery-manager-card"><button type="button" class="image-open" data-image="'+esc(i.id)+'" aria-label="View image: '+esc(i.caption||"Project screenshot")+'"><img src="'+esc(i.url)+'" alt="'+esc(i.caption||"Project screenshot")+'" loading="lazy"></button><form class="manager-form" data-gallery-id="'+esc(i.id)+'"><div class="manager-checks"><label><input type="checkbox" name="featured" '+(i.featured?"checked":(data.images.filter(x=>x.featured).length>=3?"disabled":""))+'>Show on the Overview page</label></div>'+field("Caption","caption",i.caption,"text",300)+btn("Save caption")+'<button type="button" class="btn-danger-sm" data-gallery-remove>Delete screenshot</button></form></article>').join("")||'<p>No screenshots yet.</p>';
  wireImages(list,data.images||[]);
  list.querySelectorAll("[data-gallery-id]").forEach(f=>{
   const endpoint=path+"/"+encodeURIComponent(f.dataset.galleryId);
   f.onsubmit=async e=>{e.preventDefault();try{await api(endpoint,{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify({caption:f.elements.caption.value})});saved("Caption updated.");await render()}catch(e){error(e)}};
   f.elements.featured.onchange=async e=>{const box=e.target;box.disabled=true;try{await api(endpoint,{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify({featured:box.checked})});saved("Overview images updated.");await render()}catch(e){error(e);box.checked=!box.checked;box.disabled=false}};
   f.querySelector("[data-gallery-remove]").onclick=async()=>{if(!confirm("Delete this screenshot?"))return;try{await api(endpoint,{method:"DELETE"});saved("Screenshot deleted.");await render()}catch(e){error(e)}};
  });
 }
 upload.onsubmit=async e=>{e.preventDefault();const submit=upload.querySelector("button[type=submit]");submit.disabled=true;try{const blob=await screenshotPng(upload.elements.image.files[0]);await api(path,{method:"POST",headers:{"Content-Type":"image/png","X-SolarSim-Caption":encodeURIComponent(upload.elements.caption.value)},body:blob});upload.reset();saved("Screenshot uploaded.");await render()}catch(e){error(e)}finally{submit.disabled=false}};
 try{await render()}catch(e){if(list.isConnected)list.textContent=e.message}
}
function wire(m,section,area){
 if(section==="gallery")managerGallery(m,area);
 const edit=$("manager-edit");
 if(edit)edit.onsubmit=async e=>{e.preventDefault();const d=Object.fromEntries(new FormData(edit));let payload=d;
  if(section==="tags"){const categories=[...edit.querySelectorAll('[name="category"]:checked')].map(el=>el.value),featuredTags=d.featuredTags.split(",").map(x=>x.trim()).filter(Boolean);if(categories.length>6||featuredTags.length>3){opts.notify("Select up to six categories and three featured tags.","warn");return}payload={categories,projectMeta:{featuredTags}}}
  if(section==="links"){payload={sourceUrl:d.sourceUrl,projectMeta:{links:Object.fromEntries(Object.keys(linkKeys).map(k=>[k,d[k]||""]))}}}
  if(section==="disclosures"){payload={projectMeta:{disclosures:Object.fromEntries(Object.keys(disclosureKeys).map(k=>[k,edit.elements[k].checked])),disclosureNotes:d.disclosureNotes}}}
  try{await patch(m.slug,payload);saved();await opts.loadCatalog();await refreshManager()}catch(e){error(e)}
 };
 if($("manager-icon"))$("manager-icon").onsubmit=async e=>{e.preventDefault();try{await api(modPath(m.slug)+"/icon",{method:"POST",headers:{"Content-Type":"image/png"},body:e.target.elements.icon.files[0]});saved("Icon updated.");await opts.loadCatalog();await refreshManager()}catch(e){error(e)}};
 if($("manager-delete"))$("manager-delete").onclick=async()=>{if(!confirm("Delete "+m.name+" and all its releases?"))return;try{await api(modPath(m.slug),{method:"DELETE"});saved("Project deleted.");location.hash="manager";await opts.loadCatalog()}catch(e){error(e)}};
 if(section==="description"){
  const t=edit.elements.description;
  area.querySelectorAll("[data-insert]").forEach(b=>b.onclick=()=>{const prefix=b.dataset.insert==="heading"?"## ":"- ";const start=t.selectionStart;t.setRangeText(prefix,start,start,"end");t.focus()});
  $("manager-preview-toggle").onclick=()=>{const p=$("manager-preview");p.hidden=!p.hidden;p.innerHTML=t.value.split(/\r?\n/).map(l=>{const h=l.match(/^#{1,4}\s+(.+)/);return h?'<h3>'+esc(h[1])+'</h3>':l?'<p>'+esc(l)+'</p>':''}).join("");$("manager-preview-toggle").setAttribute("aria-pressed",String(!p.hidden))};
 }
 if($("manager-upload"))$("manager-upload").onsubmit=async e=>{e.preventDefault();const f=e.target, file=f.elements.file.files[0],submit=f.querySelector("button[type=submit]"),notes=encodeURIComponent(f.elements.changelog.value);
  if(!file||notes.length>4000){opts.notify("Choose a file and keep the release notes shorter.","warn");return}
  submit.disabled=true;
  try{await api(modPath(m.slug)+"/versions",{method:"POST",headers:{"X-SolarSim-Filename":file.name,"X-SolarSim-Changelog":notes},body:file});saved("Release checked and published.");await opts.loadCatalog();await refreshManager()}catch(e){error(e)}finally{submit.disabled=false}
 };
 area.querySelectorAll("[data-edit-version]").forEach(f=>f.onsubmit=async e=>{e.preventDefault();try{await api(modPath(m.slug)+"/versions/"+encodeURIComponent(f.dataset.editVersion),{method:"PATCH",headers:{"Content-Type":"application/json"},body:JSON.stringify({changelog:f.elements.changelog.value})});saved("Release notes updated.");await refreshManager()}catch(e){error(e)}});
 area.querySelectorAll("[data-source-version]").forEach(f=>{
  const path=modPath(m.slug)+"/versions/"+encodeURIComponent(f.dataset.sourceVersion)+"/source", submit=f.querySelector("button[type=submit]"), remove=f.querySelector("[data-source-remove]");
  f.onsubmit=async e=>{e.preventDefault();submit.disabled=true;try{await api(path,{method:"POST",headers:{"Content-Type":"application/zip"},body:f.elements.source.files[0]});saved("Source code uploaded.");await refreshManager()}catch(e){error(e)}finally{submit.disabled=false}};
  if(remove)remove.onclick=async()=>{if(!confirm("Remove this release's source code?"))return;try{await api(path,{method:"DELETE"});saved("Source code removed.");await refreshManager()}catch(e){error(e)}};
 });
 area.querySelectorAll("[data-delete-version]").forEach(b=>b.onclick=async()=>{if(!confirm("Delete this release?"))return;try{await api(modPath(m.slug)+"/versions/"+encodeURIComponent(b.dataset.deleteVersion),{method:"DELETE"});saved("Release deleted.");await opts.loadCatalog();await refreshManager()}catch(e){error(e)}});
 if($("manager-csv"))$("manager-csv").onclick=()=>{const quote=x=>'"'+String(x).replace(/"/g,'""').replace(/^[=+\-@]/,"'$&")+'"';const csv=["version,downloads",...(m.versions||[]).map(v=>quote(v.version)+","+Number(v.downloads||0))].join("\r\n");const u=URL.createObjectURL(new Blob([csv],{type:"text/csv"}));const a=document.createElement("a");a.href=u;a.download=m.slug+"-downloads.csv";a.click();URL.revokeObjectURL(u)};
}
