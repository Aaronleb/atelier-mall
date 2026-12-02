
const { spawn } = require('child_process');
const fs = require('fs');
const SHELL = process.env.SHELL_BIN;
const PORT = 9375;
const URL0 = process.argv[2];
const sleep = (ms) => new Promise((r) => setTimeout(r, ms));
async function waitPort(){for(let i=0;i<80;i++){try{const r=await fetch('http://127.0.0.1:'+PORT+'/json/version');if(r.ok)return;}catch(e){}await sleep(300);}throw new Error('no port');}
async function main(){
  const proc = spawn(SHELL, ['--headless','--no-sandbox','--disable-gpu','--disable-dev-shm-usage','--remote-debugging-port='+PORT,'--user-data-dir=/tmp/dbg-profile','--window-size=1440,900','about:blank'],{stdio:'ignore'});
  await waitPort();
  const list = await (await fetch('http://127.0.0.1:'+PORT+'/json/list')).json();
  const page = list.find(t=>t.type==='page');
  const ws = new WebSocket(page.webSocketDebuggerUrl);
  await new Promise((res,rej)=>{ws.onopen=res;ws.onerror=rej;});
  let id=0; const pending=new Map();
  ws.onmessage=(ev)=>{const m=JSON.parse(ev.data); if(m.id&&pending.has(m.id)){const p=pending.get(m.id);pending.delete(m.id);m.error?p.reject(new Error(JSON.stringify(m.error))):p.resolve(m.result);}};
  const send=(method,params={})=>new Promise((resolve,reject)=>{const mid=++id;pending.set(mid,{resolve,reject});ws.send(JSON.stringify({id:mid,method,params}));});
  const ev=async(expr)=>{const r=await send('Runtime.evaluate',{expression:expr,awaitPromise:true,returnByValue:true});return r.result?r.result.value:undefined;};
  await send('Page.enable'); await send('Runtime.enable');
  await send('Page.navigate',{url:URL0}); await sleep(7000);
  console.log('before:', await ev("JSON.stringify({url:location.href, inputs:[].slice.call(document.querySelectorAll('input')).map(i=>({t:i.type,v:i.value,ph:i.placeholder}))})"));
  await ev("(function(){var set=Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype,'value').set;function put(el,v){set.call(el,v);el.dispatchEvent(new Event('input',{bubbles:true}));el.dispatchEvent(new Event('change',{bubbles:true}));}var ins=[].slice.call(document.querySelectorAll('input'));var pwd=ins.filter(i=>i.type==='password');var txt=ins.filter(i=>i.type!=='password'&&i.type!=='checkbox');if(txt.length)put(txt[txt.length-1],'admin');if(pwd.length)put(pwd[0],'admin123');return 'filled'})()");
  await sleep(800);
  console.log('click:', await ev("(function(){var bs=[].slice.call(document.querySelectorAll('button')).filter(b=>/登录/.test(b.innerText)); if(!bs.length) return 'no-btn'; bs[0].click(); return bs.map(b=>b.innerText.trim()).join('|')})()"));
  await sleep(6000);
  console.log('after:', await ev("JSON.stringify({url:location.href, body:document.body.innerText.slice(0,600), msgs:[].slice.call(document.querySelectorAll('.el-message, .ant-message, .el-form-item__error')).map(e=>e.innerText).join('|')})"));
  console.log('api:', await ev("JSON.stringify(performance.getEntriesByType('resource').filter(r=>r.name.includes('/admin-api/')).slice(-5).map(r=>({n:r.name.split('/admin-api/')[1], s:r.responseStatus})))"));
  ws.close(); proc.kill();
}
main().catch(e=>{console.error('ERR',e);process.exit(1);});
