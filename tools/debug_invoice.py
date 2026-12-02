import json, urllib.request, urllib.parse, time
BASE='http://127.0.0.1:48080'
def call(method, path, token=None, body=None, params=None):
    url=BASE+path
    if params:
        url += '?' + urllib.parse.urlencode(params)
    data=json.dumps(body).encode() if body is not None else None
    req=urllib.request.Request(url, data=data, method=method)
    req.add_header('Content-Type','application/json'); req.add_header('tenant-id','1')
    if token: req.add_header('Authorization','Bearer '+token)
    try:
        with urllib.request.urlopen(req, timeout=20) as r: return json.loads(r.read().decode())
    except urllib.error.HTTPError as e: return json.loads(e.read().decode())
r=call('POST','/app-api/member/auth/login',body={'mobile':'13800138000','password':'123456'})
t=r['data']['accessToken']
r=call('POST','/app-api/trade/order/create',t,{'items':[{'skuId':1,'count':1}],'deliveryType':1,'addressId':1,'pointStatus':False,'adultConfirmed':True})
o=r.get('data') or {}
print('order:', r.get('code'), o.get('id'))
call('POST','/app-api/pay/order/submit',t,{'id':o.get('payOrderId'),'channelCode':'mock','channelExtras':{}})
time.sleep(1)
d=call('GET','/app-api/trade/order/get-detail',t,params={'id':o.get('id')})
print('detail status:', (d.get('data') or {}).get('status'))
r=call('POST','/app-api/trade/invoice/create',t,{'orderId':o.get('id'),'type':2,'title':'测试企业','taxNo':'91310000MA1K35Q123','content':'商品明细','email':'a@b.com','mobile':'13800138000'})
print('create type2:', json.dumps(r, ensure_ascii=False)[:500])