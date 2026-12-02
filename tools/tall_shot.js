
const { spawn } = require('child_process');
const fs = require('fs');
const SHELL = process.env.SHELL_BIN;
const PORT = 9420;
const URL0 = process.argv[2];
const OUT = process.argv[3];
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function waitPort(){for(let i=0;i<80;i++){try{const r=await fetch('http://127.0.0.1:'+PORT+'/json/version');if(r.ok)return;}catch(e){}await sleep(300);}throw new Error('no port');}
async function main(){
  const proc = spawn(SHELL, ['--headless','--no-sandbox','--disable-gpu','--disable-dev-shm-usage','--remote-debugging-port='+PORT,'--user-data-dir=/tmp/tall-shot-'+PORT,'--window-size=1440,2200','about:blank'],{stdio:'ignore'});
  await waitPort();
  const list = await (await fetch('http://127.0.0.1:'+PORT+'/json/list')).json();
  const page = list.find(t=>t.type==='page');
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((res,rej)=>{ws.onopen=res;ws.onerror=rej;});
  let id=0; const pending=new Map();
  ws.onmessage=(e)=>{const m=JSON.parse(e.data); if(m.id&&pending.has(m.id)){const p=pending.get(m.id);pending.delete(m.id);m.error?p.reject(new Error(JSON.stringify(m.error))):p.resolve(m.result);}};
  const send=(method,params={})=>new Promise((resolve,reject)=>{const mid=++id;pending.set(mid,{resolve,reject});ws.send(JSON.stringify({id:mid,method,params}));});
  const ev=async(expr)=>{const r=await send('Runtime.evaluate',{expression:expr,awaitPromise:true,returnByValue:true});return r.result?r.result.value:undefined;};
  await send('Page.enable'); await send('Runtime.enable');
  await send('Page.navigate',{url: URL0 + '/index'});
  for (let i=0;i<30;i++){ await sleep(1000); const n = await ev("document.querySelectorAll('button').length"); if (n && n>2) break; }
  await sleep(1500);
  await ev("(function(){var set=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;function put(el,v){set.call(el,v);el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}var ins=[].slice.call(document.querySelectorAll('input')).filter(i=>!i.readOnly);var pwd=ins.filter(i=>i.type==='password');var txt=ins.filter(i=>i.type!=='password'&&i.type!=='checkbox'&&i.type!=='radio');if(txt.length)put(txt[txt.length-1],'admin');if(pwd.length)put(pwd[0],'admin123');return 'ok'})()");
  await sleep(600);
  await ev("(function(){var bs=[].slice.call(document.querySelectorAll('button'));var b=bs.find(x=>x.innerText.trim()==='登录');if(b)b.click();return 'clicked'})()");
  await sleep(8000);
  await send('Page.navigate',{url: URL0 + process.env.GOTO});
  await sleep(8000);
  const r = await send('Page.captureScreenshot',{format:'png', captureBeyondViewport:true});
  fs.writeFileSync('/Users/aaron/Documents/project/mall/.tmp/' + OUT, Buffer.from(r.data,'base64'));
  console.log('shot', OUT);
  ws.close(); proc.kill();
}
main().catch(e=>{console.error('ERR',e);process.exit(1);});
