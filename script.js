
/* ===== GAME DATA (storyline) ===== */
const LOCS=["Computer Lab","Faculty Corridor","Lift Lobby","Outside FSKTM"];
const C=[
{l:0,loc:"Computer Lab",t:"Electrical short circuit",f:.4,s:.15,
sc:"You are in a computer lab at FSKTM when a power outlet short-circuits and sparks a small fire. You hold a water tumbler and see a fire extinguisher on the wall. What do you do?",
o:[["🥤","Water tumbler","Water conducts electricity. Never pour it on an electrical fire."],["🧯","Fire extinguisher","Mounted on the lab wall. Use it only on a small fire, with your exit behind you clear."]],
a:["Pour water from your tumbler onto the electrical fire.","Alert nearby students, make sure your exit path behind you is clear, and grab the fire extinguisher on the wall.","Take a video with your phone to tell other people there is a fire.","Pack your bag and laptop first before taking any action."],c:1,
w:"Water conducts electricity and can shock you. Filming or packing wastes time. Warn others and keep your exit clear."},
{l:0,loc:"Computer Lab",t:"Extinguisher and retreat",f:0,s:0,
sc:"You try the PASS technique (Pull, Aim, Squeeze, Sweep), but the spray weakens and runs out. The fire spreads, thick smoke rises and the alarm sounds. How do you respond?",
o:[],
a:["Stay in front of the fire, shaking the nearly empty extinguisher.","Stop trying to extinguish the fire, leave your belongings and exit the lab, staying low and clear of the smoke.","Fan the flames or cover them with loose paper and notebooks.","Stand upright beneath the rising smoke to watch where it spreads."],c:1,
w:"When the extinguisher is empty and the fire spreads, retreat. Paper feeds the fire and smoke is toxic. Belongings can be replaced."},
{l:1,loc:"Faculty Corridor",t:"Panic crowd",f:.2,s:.4,
sc:"You step out and the alarm blares. The corridor is full of panicking students, some shouting, pushing and stopping in the middle of the walkway. How do you handle the crowd?",
o:[["👥","Crowd","People are bunching up and pushing towards the exit."],["🟩","Exit sign","Follow the green signs along the evacuation route."]],
a:["Shout in panic and push people ahead so you can get through faster.","Give brief, calm, clear directions, encourage steady movement towards the exit and keep your balance without pushing.","Stop completely in the middle of the moving crowd and look back.","Run backwards against the crowd because the path ahead looks too crowded."],c:1,
w:"Pushing, stopping or going against the flow causes falls and crushes. Calm voices and steady movement keep everyone safer."},
{l:2,loc:"Lift Lobby",t:"Route, lift and smoke detector",f:.25,s:.6,
sc:"Movement picks up and you reach the area near the lift lobby. Thin smoke drifts along the ceiling. What is your choice?",
o:[["🛗","Lift","Lifts can stall or open onto smoke during a fire."],["🪜","Stairs","The stairs and exit route lead outside."]],
a:["Take the lift to get downstairs faster.","Sit and wait because the smoke detector will spray water and put out the fire.","Ignore the lift, take the stairs or exit route in an orderly way and stay low if passing through smoke.","Step into a nearby empty room and lock the door from the inside."],c:2,
w:"Lifts are unsafe in a fire. A smoke detector only sounds the alarm, it does not spray water. Hiding in a room delays your escape."},
{l:3,loc:"Outside FSKTM",t:"Assembly point",f:.1,s:.2,
sc:"You exit into open air. People gather right at the doors, emergency vehicle lanes are nearby and the official Assembly Point is farther away in an open area. What do you do?",
o:[["🗺️","Map","The Assembly Point is in an open area, away from the building."],["🚒","Access lane","Keep this lane clear for fire engines."]],
a:["Stand in a group outside the exit doors to catch your breath and check your phone.","Run back inside to grab your laptop and bag from the lab.","Walk straight across the access lane used by emergency vehicles.","Keep walking clear of the building all the way to the official Assembly Point and keep emergency lanes open."],c:3,
w:"Crowds at the doors block people still exiting, and the lanes must stay open for responders. Never re-enter. Go to the Assembly Point."}];

/* ===== BACKEND CONNECTION (Java HTTP server on port 8000) ===== */
// Bisa dioverride: ?api=https://xxx.ngrok-free.app di URL, atau localStorage.setItem("apiUrl",...)
const API_URL=(new URLSearchParams(location.search).get("api")||localStorage.getItem("apiUrl")||"http://localhost:8000").replace(/\/$/,"");
const getDeviceId=()=>{let d=localStorage.getItem("deviceId");
 if(!d){d=(crypto.randomUUID?crypto.randomUUID():"dev-"+Date.now()+"-"+Math.random().toString(36).slice(2));
  localStorage.setItem("deviceId",d)}return d};
const post=async(path,body)=>{const r=await fetch(API_URL+path,{method:"POST",headers:{"Content-Type":"application/json"},body:JSON.stringify(body)});
 if(!r.ok)throw new Error("HTTP "+r.status);return r.json()};
const API={
 async register(name){return post("/register",{deviceId:getDeviceId(),name:name})},
 async logAnswer(choice){return post("/answer",{deviceId:getDeviceId(),name:S.name,choice:choice})},
 async askHelper(q){const r=await post("/helper",{question:q,context:""});return r.reply},
 async saveCompletion(rec){const r=await post("/save",{deviceId:getDeviceId(),name:rec.name,time:rec.time});return r}
};
const safe=async(f,...a)=>{try{return await f(...a)}catch(e){console.warn(e)}};

/* ===== FADE-TO-DARK TRANSITION ===== */
const fadeTo=(text,then)=>{const F=$("fade");
 F.innerHTML="<div class='fade-text'>"+text+"</div>";F.classList.add("on");
 setTimeout(()=>F.querySelector(".fade-text").classList.add("on"),700);
 setTimeout(()=>F.querySelector(".fade-text").classList.remove("on"),4400); // hold longer so text is readable
 setTimeout(()=>{then();F.classList.remove("on")},5200)};

/* ===== GAMEPLAY STATE ===== */
const $=i=>document.getElementById(i);let S;
const fresh=()=>({name:S?S.name:"",id:null,i:0,tries:0,log:[],t0:0,loc:-1});
S=fresh();
const show=id=>{document.querySelectorAll(".screen").forEach(s=>s.classList.toggle("on",s.id===id));
 const hideHelper=id==="intro";
 $("helper").style.display=hideHelper?"none":""; // no helper on "Before you begin"
 if(id!=="play")$("chat").classList.remove("on");scrollTo(0,0)};
/* ===== ROOM SCENE (Decision 1 & 4) ===== */
let roomTimers=[];
const ROOM_BG={0:"assets/decision1.jpg",3:"assets/decision4.jpg",4:"assets/decision5.jpg"};
function setupRoom(c){
 roomTimers.forEach(clearTimeout);roomTimers=[];
 const R=$("room");
 if(!ROOM_BG.hasOwnProperty(S.i)){R.hidden=true;$("vignette").classList.remove("on");$("fire").hidden=true;$("subtitle").hidden=true;
  $("scene").hidden=true;$("inspect").hidden=true;return}
 R.hidden=false;$("scene").hidden=false;$("inspect").hidden=false;
 $("roomBg").src=ROOM_BG[S.i];
 document.querySelectorAll(".hotspot").forEach(h=>h.hidden=h.dataset.d!==String(S.i));
 // items stay interactive via .hotspot handlers below
}
function startFireSequence(){
 const V=$("vignette"),F=$("fire"),SUB=$("subtitle");
 roomTimers.push(setTimeout(()=>{V.classList.add("on");F.hidden=false},2000));
 roomTimers.push(setTimeout(()=>{SUB.textContent="A short circuit sparks a fire! What should I do?";SUB.hidden=false},3000));
 roomTimers.push(setTimeout(()=>{SUB.hidden=true;V.classList.remove("on")},7500));
}
// hotspot inspection
document.querySelectorAll(".hotspot").forEach(h=>{
 h.addEventListener("click",()=>{h.classList.add("seen");
  $("inspect").textContent=h.dataset.label+": "+h.dataset.info})});
function route(l){$("route").innerHTML=LOCS.map((n,k)=>"<li class='"+(k<l?"done":k==l?"on":"")+"'>"+n+"</li>").join("")}
function load(){const c=C[S.i];S.tries=0;
 const enter=()=>{$("chn").textContent="Decision "+(S.i+1)+" of 5";$("loc").textContent=c.loc;route(c.l);
  setupRoom(c);
  $("scene").style.setProperty("--f",c.f);$("scene").style.setProperty("--s",c.s);$("ttl").textContent=c.t;$("sc").textContent=c.sc;
  $("inspect").textContent="";$("fb").textContent="";$("fb").className="note";$("next").hidden=true;
  $("objs").innerHTML="";c.o.forEach(o=>{const b=document.createElement("button");b.className="obj";b.innerHTML=o[0]+"<small>"+o[1]+"</small>";b.onclick=()=>{b.classList.add("seen");$("inspect").textContent=o[1]+": "+o[2]};$("objs").append(b)});
  $("opts").innerHTML="";c.a.forEach((t,k)=>{const b=document.createElement("button");b.className="opt";b.textContent="ABCD"[k]+". "+t;b.onclick=()=>pick(k,b);$("opts").append(b)});
  // room berada di atas kartu pertanyaan — gulirkan ke atas agar ilustrasinya terlihat dulu
  if(S.i===0||S.i===3||S.i===4)$("play").scrollIntoView({behavior:"smooth",block:"start"})};
 if(S.i===0){$("scene").hidden=false;$("inspect").hidden=false;startFireSequence()}
 if(c.l!==S.loc&&S.loc>=0){$("walk").textContent="Heading to "+c.loc+"…";$("walk").classList.add("on");
  setTimeout(()=>{$("walk").classList.remove("on");enter();$("scene").classList.remove("move");void $("scene").offsetWidth;$("scene").classList.add("move")},1000)}else enter();
 S.loc=c.l}
function pick(k,b){const c=C[S.i];S.tries++;safe(API.logAnswer,k).then(r=>{
  // Backend down? Fall back to the locally known correct answer so the game stays playable.
  if(!r){r={correct:k===c.c,feedback:c.w,ok:false};$("fb").className="note";$("fb").textContent="(Offline mode — progress won't be saved online.)"}
  const ok=r.correct,fb=r.ok?r.feedback:c.w;
  if(ok){b.classList.add("right");$("opts").querySelectorAll("button").forEach(x=>x.disabled=true);
   S.log.push({t:c.t,tries:S.tries});$("fb").className="note good";$("fb").textContent="Safe choice. "+c.w;$("next").hidden=false;$("next").textContent=S.i<4?"Continue":"Reach the assembly point";
   if(S.i===0)$("next").onclick=()=>{$("next").onclick=loadNext;openAparTutorial()};return}
  b.classList.add("bad");b.disabled=true;$("fb").className="note";$("fb").textContent="That is unsafe. "+fb+" Try again.";
  const h=document.createElement("button");h.className="btn alt";h.style.cssText="display:block;margin-top:.6rem";h.textContent="Ask the Helper";h.onclick=()=>{$("chat").classList.add("on");ask("Why is that unsafe? ("+c.t+")")};$("fb").append(h)})}
$("next").onclick=loadNext;
function loadNext(){if(++S.i<5)load();else finish()}

/* ===== APAR PASS TUTORIAL (setelah Decision 1 benar) ===== */
// posisi/ukuran area klik tiap bagian tabung, persen dari gambar apar.png
const APAR_PARTS={
 pin:    {left:"63%", top:"9%",  width:"14%", height:"8%"},
 nozzle: {left:"31%", top:"55%", width:"12%", height:"8%"},
 handle: {left:"55%", top:"6%",  width:"22%", height:"10%"},
 hose:   {left:"30%", top:"18%", width:"14%", height:"34%"}};
const APAR_HINT={pin:"Click the pin at the top (the yellow safety pin)",nozzle:"Click the black nozzle at the end of the hose",handle:"Click the silver handle on top",hose:"Click the black hose on the side"};
let aparStep=0;
function openAparTutorial(){aparStep=0;$("aparHint").textContent="";const T=$("aparTut");T.hidden=false;renderAparStep()}
function renderAparStep(){
 for(let i=0;i<4;i++){const el=$("aparStep"+i);el.classList.toggle("active",i===aparStep);el.classList.toggle("done",i<aparStep)}
 $("aparDone").hidden=true;
 if(aparStep<4){const key=["pin","nozzle","handle","hose"][aparStep],B=$("aparPart"),p=APAR_PARTS[key];
  B.hidden=false;B.style.cssText="left:"+p.left+";top:"+p.top+";width:"+p.width+";height:"+p.height;
  $("aparHint").textContent=APAR_HINT[key];
 }else{$("aparPart").hidden=true;$("aparDone").hidden=false;$("aparHint").textContent="";
  $("aparStep3").classList.remove("active");$("aparStep3").classList.add("done")}
}
$("aparPart").onclick=()=>{ // bagian yang kedip diklik -> langsung lanjut step berikutnya
 $("aparPart").hidden=true;aparStep++;renderAparStep()};
$("aparDone").onclick=()=>{$("aparTut").hidden=true};
async function finish(){const m=Math.round((Date.now()-S.t0)/1000),time=Math.floor(m/60)+"m "+m%60+"s",wrong=S.log.reduce((s,r)=>s+r.tries-1,0);
 S.rec={name:S.name,time,wrong,log:S.log};$("who").textContent=S.name+" · "+time+" · "+wrong+" wrong "+(wrong==1?"answer":"answers");
 $("msg").textContent="Your decisions show you understand basic fire emergency preparedness. Staying calm, identifying hazards and following evacuation procedures are essential.";
 $("rows").innerHTML=S.log.map((r,k)=>"<tr><td>"+(k+1)+". "+r.t+"</td><td>"+r.tries+"</td></tr>").join("");
 show("end");
 const r=await safe(API.saveCompletion,S.rec);
 if(r&&r.ok)$("msg").textContent+=" Your record has been saved online.";
 else $("msg").textContent+=" (Online save failed.)"}
$("go").onclick=async()=>{const n=$("nm").value.trim();if(!n){$("nm").focus();$("nm").placeholder="Please enter your name";return}S=fresh();S.name=n;
 const r=await safe(API.register,n);
 if(r&&!r.ok){$("nm").value="";$("nm").focus();$("nm").placeholder=r.error||"Invalid name";return}
 // backend menyimpan posisi terakhir: kalau ada run belum selesai, lanjut dari situ
 S.resume=r&&r.ok?r.currentIndex:0;
 // log jawaban benar sebelumnya ikut diambil biar report akhir lengkap sebelum+sesudah resume
 S.pastLog=(r&&r.ok&&r.log||[]).filter(e=>C[e.id-1]);
 if(S.resume>0&&S.resume<5){$("begin").click();return} // ada run lama: langsung lanjut, skip "Before you begin"
 fadeTo("Before you begin… listen carefully, "+n+".",()=>show("intro"))};
$("nm").onkeydown=e=>{if(e.key==="Enter")$("go").click()};
$("begin").onclick=()=>{S.loc=-1;S.t0=Date.now();
 S.i=S.resume>0&&S.resume<5?S.resume:0;S.resume=0;
 // report harus memuat decision sebelum resume juga: id 1..S.i diambil dari pastLog, sisanya dikosongkan lalu diisi saat dimainkan
 S.log=S.i>0?C.slice(0,S.i).map((c,k)=>({t:c.t,tries:(S.pastLog&&S.pastLog[k])?S.pastLog[k].tries+1:1})):[];
 fadeTo(S.i>0?"Resuming from Decision "+(S.i+1)+"…":"Entering the lab…",()=>{load();show("play")})};
$("again").onclick=()=>{show("start")};
async function ask(q){const L=$("log");L.insertAdjacentHTML("beforeend","<p class='me'></p>");L.lastChild.textContent=q;L.insertAdjacentHTML("beforeend","<p></p>");
 L.lastChild.textContent=await safe(API.askHelper,q)||"Helper unavailable right now. Golden rule: stay calm, never pour water on an electrical fire, take the stairs, never re-enter, and gather at the Assembly Point.";L.scrollTop=L.scrollHeight}
$("cf").onsubmit=e=>{e.preventDefault();const q=$("ci").value.trim();if(q){$("ci").value="";ask(q)}};

/* ===== ROBOT HELPER INTERACTION (bound after DOM ids exist) ===== */
const HELPER_LINES=["Hi! I am your emergency helper 🤖"];
const robotGreet=(line)=>{const B=$("bubble");
 B.textContent=line||HELPER_LINES[0];
 B.classList.add("on");clearTimeout(robotGreet.t);
 robotGreet.t=setTimeout(()=>B.classList.remove("on"),2600)};
$("helper").addEventListener("mouseenter",()=>robotGreet());
$("helper").addEventListener("click",()=>{
 robotGreet();
 // chat panel only opens once the game has started
 if(S&&S.t0>0){$("chat").classList.toggle("on");
  $("aib").setAttribute("aria-expanded",$("chat").classList.contains("on"))}});

// bot ngomong sendiri tiap beberapa saat selama game berjalan (idle tips)
const IDLE_TIPS=[
 "Do you need help? Click me anytime! 🤖",
 "Fire can become uncontrollable in just 30 seconds! 🔥",
 "Smoke inhalation is more deadly than the flames themselves!",
 "A fire extinguisher lasts only ~10–15 seconds of spraying 🧯",
 "Most fatal fires start while people are asleep — that's why alarms matter!",
 "Replace the batteries in smoke alarms once a year 🔋",
 "Feel a door before opening it — if it's hot, don't open it!"];
let idleIdx=0;
setInterval(()=>{
 if($("play").hidden||!S||!S.t0)return;
 const tip=IDLE_TIPS[idleIdx++%IDLE_TIPS.length];
 robotGreet(tip)},25000);
