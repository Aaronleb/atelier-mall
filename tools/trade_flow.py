
import json, urllib.request, urllib.parse

BASE = 'http://127.0.0.1:48080/app-api'
def call(method, path, token=None, body=None, params=None):
    url = BASE + path
    if params:
        url += '?' + urllib.parse.urlencode(params)
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Content-Type', 'application/json')
    req.add_header('tenant-id', '1')
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            return json.loads(r.read().decode())
    except Exception as e:
        return {'error': str(e)}

# 1. 登录
r = call('POST', '/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
print('login:', r.get('code'), r.get('msg'))
token = r['data']['accessToken']

# 2. 加购
r = call('POST', '/trade/cart/add', token, {'skuId': 1, 'count': 1})
print('cart add:', r.get('code'), r.get('msg'), r.get('data'))

# 3. 购物车
r = call('GET', '/trade/cart/list', token)
print('cart list:', r.get('code'), len(r.get('data') or []))

# 4. 结算预览
items = json.dumps([{'skuId': 1, 'count': 1}])
params = {
    'deliveryType': '1',
    'addressId': '1',
    'pointStatus': 'false',
    'items[0].skuId': '1',
    'items[0].count': '1',
}
r = call('GET', '/trade/order/settlement', token, params=params)
print('settlement:', r.get('code'), r.get('msg'))
if r.get('code') == 0:
    d = r['data']
    print('  payPrice:', d.get('price', {}).get('payPrice'), 'deliveryPrice:', d.get('price', {}).get('deliveryPrice'))
else:
    print('  raw:', json.dumps(r)[:300])

# 5. 创建订单
r = call('POST', '/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}],
    'deliveryType': 1,
    'addressId': 1,
    'pointStatus': False,
    'remark': '本地联调测试订单',
})
print('order create:', r.get('code'), r.get('msg'), r.get('data'))
res_data = r.get('data') or {}
order_id = res_data.get('id') if isinstance(res_data, dict) else res_data
pay_id = res_data.get('payOrderId') if isinstance(res_data, dict) else None

if order_id:
    r = call('GET', '/trade/order/get-detail', token, params={'id': order_id})
    print('order detail:', r.get('code'), r.get('msg'))
    if r.get('code') == 0:
        o = r['data']
        print('  status:', o.get('status'), 'payStatus:', o.get('payStatus'), 'payOrderId:', o.get('payOrderId'), 'payPrice:', o.get('payPrice'))
        pay_id = pay_id or o.get('payOrderId')
    else:
        pay_id = None
    if pay_id:
        r = call('POST', '/pay/order/submit', token, {'id': pay_id, 'channelCode': 'mock', 'channelExtras': {}})
        print('pay submit:', r.get('code'), r.get('msg'), json.dumps(r.get('data'))[:200])
        r2 = call('GET', '/trade/order/get-detail', token, params={'id': order_id})
        if r2.get('code') == 0:
            print('  after pay -> status:', r2['data'].get('status'), 'payStatus:', r2['data'].get('payStatus'))