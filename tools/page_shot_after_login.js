const { spawn } = require('child_process');
const fs = require('fs');
const SHELL = process.env.SHELL_BIN;
const PORT = Number(process.env.CDP_PORT || 9400);
const BASE = process.argv[2];
const GOTO = process.argv[3];
const OUT = process.argv[4] || 'page.png';
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function waitPort(){for(let i=0;i<80;i++){try{const r=await fetch('http://127.0.0.1:'+PORT+'/json/version');if(r.ok)return;}catch(e){}await sleep(300);}throw new Error('no port');}
async function main(){
  const proc = spawn(SHELL, ['--headless','--no-sandbox','--disable-gpu','--disable-dev-shm-usage','--remote-debugging-port='+PORT,'--user-data-dir=/tmp/page-shot-'+PORT,'--window-size=1440,900','about:blank'],{stdio:'ignore'});
  await waitPort();
  const list = await (await fetch('http://127.0.0.1:'+PORT+'/json/list')).json();
  const page = list.find(t=>t.type==='page');
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((res,rej)=>{ws.onopen=res;ws.onerror=rej;});
  let id=0; const pending=new Map();
  ws.onmessage=(e)=>{const m=JSON.parse(e.data); if(m.id&&pending.has(m.id)){const p=pending.get(m.id);pending.delete(m.id);m.error?p.reject(new Error(JSON.stringify(m.error))):p.resolve(m.result);}};
  const send=(method,params={})=>new Promise((resolve,reject)=>{const mid=++id;pending.set(mid,{resolve,reject});ws.send(JSON.stringify({id:mid,method,params}));});
  const ev=async(expr)=>{const r=await send('Runtime.evaluate',{expression:expr,awaitPromise:true,returnByValue:true});return r.result?r.result.value:undefined;};
  const shot=async()=>{const r=await send('Page.captureScreenshot',{format:'png'});fs.writeFileSync('/Users/aaron/Documents/project/mall/.tmp/'+OUT, Buffer.from(r.data,'base64'));console.log('shot',OUT);};
  await send('Page.enable'); await send('Runtime.enable');
  await send('Page.navigate',{url:BASE});
  for (let i=0;i<30;i++){ await sleep(1000); const n = await ev("document.querySelectorAll('button').length"); if (n && n>2) break; }
  await sleep(1500);
  const filled = await ev("(function(){var set=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;function put(el,v){set.call(el,v);el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}var ins=[].slice.call(document.querySelectorAll('input')).filter(i=>!i.readOnly);var pwd=ins.filter(i=>i.type==='password');var txt=ins.filter(i=>i.type!=='password'&&i.type!=='checkbox'&&i.type!=='radio');if(txt.length)put(txt[txt.length-1],'admin');if(pwd.length)put(pwd[0],'admin123');return 'ok'})()");
  await sleep(600);
  await ev("(function(){var bs=[].slice.call(document.querySelectorAll('button'));var b=bs.find(x=>x.innerText.trim()==='登录');if(b)b.click();return 'clicked'})()");
  await sleep(8000);
  console.log('after login:', await ev("location.href"));
  await send('Page.navigate',{url: BASE.replace(/\/$/, '') + GOTO});
  await sleep(7000);
  if (process.env.SCROLL) {
    await ev('window.scrollTo(0, ' + Number(process.env.SCROLL) + ')');
    await sleep(1200);
  }
  console.log('page:', await ev("JSON.stringify({url:location.href, text:document.body.innerText.slice(0,300)})"));
  await shot();
  ws.close(); proc.kill();
}
main().catch(e=>{console.error('ERR',e);process.exit(1);});