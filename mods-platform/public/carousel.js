// The popup that shows a mod's images: arrows, arrow keys, swipes, Escape, or a click beside the image.
let box, items=[], at=0, startX=null;
const part=name=>box.querySelector("."+name);
function show(i){
  at=(i+items.length)%items.length;
  const item=items[at], img=part("carousel-image");
  img.src=item.url;img.alt=item.caption||"Project screenshot";
  part("carousel-caption").textContent=item.caption||"";
  part("carousel-count").textContent=(at+1)+" / "+items.length;
  for(const n of [at+1,at-1])new Image().src=items[(n+items.length)%items.length].url;
}
function build(){
  box=document.createElement("dialog");box.className="carousel";box.setAttribute("aria-label","Image viewer");
  box.innerHTML='<button type="button" class="carousel-close" aria-label="Close">×</button><button type="button" class="carousel-nav carousel-prev" aria-label="Previous image">‹</button><figure><img class="carousel-image" alt=""><figcaption><span class="carousel-caption"></span><span class="carousel-count" aria-live="polite"></span></figcaption></figure><button type="button" class="carousel-nav carousel-next" aria-label="Next image">›</button>';
  document.body.append(box);
  part("carousel-close").onclick=()=>box.close();
  part("carousel-prev").onclick=()=>show(at-1);
  part("carousel-next").onclick=()=>show(at+1);
  box.addEventListener("click",e=>{if(e.target===box||e.target.tagName==="FIGURE")box.close()});
  box.addEventListener("keydown",e=>{const step={ArrowLeft:-1,ArrowRight:1}[e.key];if(step&&items.length>1){e.preventDefault();show(at+step)}});
  box.addEventListener("touchstart",e=>{startX=e.touches.length===1?e.touches[0].clientX:null},{passive:true});
  box.addEventListener("touchend",e=>{if(startX===null)return;const moved=e.changedTouches[0].clientX-startX;startX=null;if(Math.abs(moved)>50&&items.length>1)show(at+(moved<0?1:-1))},{passive:true});
  window.addEventListener("hashchange",()=>{if(box.open)box.close()});
}
export function openCarousel(images,id){
  if(!images.length)return;if(!box)build();
  items=images;for(const name of ["carousel-prev","carousel-next"])part(name).hidden=items.length<2;
  show(Math.max(0,items.findIndex(i=>i.id===id)));
  if(!box.open)box.showModal();
}
/** Makes every [data-image] button in an element open the popup on its image. */
export const wireImages=(root,images)=>root.querySelectorAll("[data-image]").forEach(b=>{b.onclick=()=>openCarousel(images,b.dataset.image)});
