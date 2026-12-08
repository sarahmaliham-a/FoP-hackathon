
/* ===== GAME DATA (storyline) ===== */
const LOCS=["Computer Lab","Faculty Corridor","Lift Lobby","Outside FSKTM"];
const C=[
{l:0,loc:"Computer Lab",t:"Electrical short circuit",f:.4,s:.15,
sc:"You are in a computer lab at FSKTM when a power outlet short-circuits and sparks a small fire. You hold a water tumbler and see a fire extinguisher (APAR) on the wall. What do you do?",
o:[["🥤","Water tumbler","Water conducts electricity. Never pour it on an electrical fire."],["🧯","Extinguisher (APAR)","Mounted on the lab wall. Use it only on a small fire, with your exit behind you clear."]],
a:["Pour water from your tumbler onto the electrical fire.","Alert nearby students, make sure your exit path behind you is clear, and grab the fire extinguisher on the wall.","Take a video with your phone to tell other people there is a fire.","Pack your bag and laptop first before taking any action."],c:1,
w:"Water conducts electricity and can shock you. Filming or packing wastes time. Warn others and keep your exit clear."},
{l:0,loc:"Computer Lab",t:"Extinguisher and retreat",f:.7,s:.55,
sc:"You try the PASS technique (Pull, Aim, Squeeze, Sweep), but the spray weakens and runs out. The fire spreads, thick smoke rises and the alarm sounds. How do you respond?",
o:[["🧯","Extinguisher","The gauge is nearly empty. Small extinguishers run out fast."],["💨","Smoke","Smoke rises to the ceiling. Stay low and clear of it."]],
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

/* ===== BACKEND HOOKS (Person 3: replace bodies with fetch() calls) ===== */
const AI=[[/water/,"No. Water can conduct electricity and create a serious risk of electric shock. Keep away, raise the alarm and evacuate."],
[/extinguisher|spread|pass/,"No. Stop attempting to fight a spreading fire and evacuate immediately using a safe route."],[/lift|elevator/,"Lifts may become unsafe during a fire emergency. Follow the designated emergency staircase or evacuation route."],
[/missing|friend/,"Do not re-enter the building. Inform emergency personnel at the assembly point."],[/detector|sprinkler/,"A smoke detector only raises the alarm. It does not spray water."],
[/hint|help|stuck|why/,"Pick the action that protects people first and keeps you moving towards a safe exit."]];
const API={
 async register(name){return{playerId:Date.now()}},              // TODO: POST /register {name}
 async logAnswer(r){},                                           // TODO: POST /answer {challenge,choice,correct,tries}
 async askHelper(q,ctx){const m=AI.find(a=>a[0].test(q.toLowerCase()));  // TODO: POST /helper {question,context}
  return m?m[1]:"I can help with fire safety. Try asking about extinguishers, lifts, smoke or assembly points."},
 async saveCompletion(rec){const t=["FSKTM: THE LAST EXIT - COMPLETION RECORD","Player: "+rec.name,"Result: SURVIVED","Time: "+rec.time,"Wrong answers: "+rec.wrong,
  ...rec.log.map((r,k)=>"Decision "+(k+1)+" ("+r.t+"): "+r.tries+" tries")].join("\n");
  const a=document.createElement("a");a.href=URL.createObjectURL(new Blob([t],{type:"text/plain"}));a.download="fsktm-"+rec.name.replace(/\W+/g,"_")+".txt";a.click()} // TODO: also POST to server
};
const safe=async(f,...a)=>{try{return await f(...a)}catch(e){console.warn(e)}};

/* ===== GAMEPLAY STATE ===== */
const $=i=>document.getElementById(i);let S;
const fresh=()=>({name:S?S.name:"",id:null,i:0,tries:0,log:[],t0:0,loc:-1});
S=fresh();
const show=id=>{document.querySelectorAll(".screen").forEach(s=>s.classList.toggle("on",s.id===id));scrollTo(0,0)};
function route(l){$("route").innerHTML=LOCS.map((n,k)=>"<li class='"+(k<l?"done":k==l?"on":"")+"'>"+n+"</li>").join("")}
function load(){const c=C[S.i];S.tries=0;
 const enter=()=>{$("chn").textContent="Decision "+(S.i+1)+" of 5";$("loc").textContent=c.loc;route(c.l);
  $("scene").style.setProperty("--f",c.f);$("scene").style.setProperty("--s",c.s);$("ttl").textContent=c.t;$("sc").textContent=c.sc;
  $("inspect").textContent="";$("fb").textContent="";$("fb").className="note";$("next").hidden=true;
  $("objs").innerHTML="";c.o.forEach(o=>{const b=document.createElement("button");b.className="obj";b.innerHTML=o[0]+"<small>"+o[1]+"</small>";b.onclick=()=>{b.classList.add("seen");$("inspect").textContent=o[1]+": "+o[2]};$("objs").append(b)});
  $("opts").innerHTML="";c.a.forEach((t,k)=>{const b=document.createElement("button");b.className="opt";b.textContent="ABCD"[k]+". "+t;b.onclick=()=>pick(k,b);$("opts").append(b)})};
 if(c.l!==S.loc&&S.loc>=0){$("walk").textContent="Heading to "+c.loc+"…";$("walk").classList.add("on");
  setTimeout(()=>{$("walk").classList.remove("on");enter();$("scene").classList.remove("move");void $("scene").offsetWidth;$("scene").classList.add("move")},1000)}else enter();
 S.loc=c.l}
function pick(k,b){const c=C[S.i];S.tries++;const ok=k===c.c;safe(API.logAnswer,{challenge:S.i+1,choice:k,correct:ok,tries:S.tries});
 if(ok){b.classList.add("right");$("opts").querySelectorAll("button").forEach(x=>x.disabled=true);
  S.log.push({t:c.t,tries:S.tries});$("fb").className="note good";$("fb").textContent="Safe choice. "+c.w;$("next").hidden=false;$("next").textContent=S.i<4?"Continue":"Reach the assembly point";return}
 b.classList.add("bad");b.disabled=true;$("fb").className="note";$("fb").textContent="That is unsafe. "+c.w+" Try again.";
 const h=document.createElement("button");h.className="btn alt";h.style.cssText="display:block;margin-top:.6rem";h.textContent="Ask the Helper";h.onclick=()=>{$("chat").classList.add("on");ask("Why is that unsafe? ("+c.t+")")};$("fb").append(h)}
$("next").onclick=()=>{if(++S.i<5)load();else finish()};
function finish(){const m=Math.round((Date.now()-S.t0)/1000),time=Math.floor(m/60)+"m "+m%60+"s",wrong=S.log.reduce((s,r)=>s+r.tries-1,0);
 S.rec={name:S.name,time,wrong,log:S.log};$("who").textContent=S.name+" · "+time+" · "+wrong+" wrong "+(wrong==1?"answer":"answers");
 $("msg").textContent="Your decisions show you understand basic fire emergency preparedness. Staying calm, identifying hazards and following evacuation procedures are essential.";
 $("rows").innerHTML=S.log.map((r,k)=>"<tr><td>"+(k+1)+". "+r.t+"</td><td>"+r.tries+"</td></tr>").join("");show("end");safe(API.saveCompletion,S.rec)}
$("go").onclick=async()=>{const n=$("nm").value.trim();if(!n){$("nm").focus();$("nm").placeholder="Please enter your name";return}S=fresh();S.name=n;const r=await safe(API.register,n);S.id=r&&r.playerId;show("intro")};
$("nm").onkeydown=e=>{if(e.key==="Enter")$("go").click()};
$("begin").onclick=()=>{S.i=0;S.log=[];S.loc=-1;S.t0=Date.now();load();show("play")};
$("save").onclick=()=>safe(API.saveCompletion,S.rec);
$("again").onclick=()=>{$("exit").disabled=false;show("start")};$("exit").onclick=()=>{$("msg").textContent="Thanks for playing, "+S.name+". Stay safe.";$("exit").disabled=true};
$("aib").onclick=()=>{const o=$("chat").classList.toggle("on");$("aib").setAttribute("aria-expanded",o)};
async function ask(q){const L=$("log");L.insertAdjacentHTML("beforeend","<p class='me'></p>");L.lastChild.textContent=q;L.insertAdjacentHTML("beforeend","<p></p>");
 L.lastChild.textContent=await safe(API.askHelper,q,S.i<5?C[S.i].t:"")||"Helper unavailable. Follow the safe-exit rule: protect people, then leave.";L.scrollTop=L.scrollHeight}
$("cf").onsubmit=e=>{e.preventDefault();const q=$("ci").value.trim();if(q){$("ci").value="";ask(q)}};
