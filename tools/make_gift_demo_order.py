import json, urllib.request, urllib.parse, time

BASE = 'http://127.0.0.1:48080/app-api'
def call(method, path, token=None, body=None, params=None):
    url = BASE + path
    if params: url += '?' + urllib.parse.urlencode(params)
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Content-Type', 'application/json'); req.add_header('tenant-id', '1')
    if token: req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        return json.loads(e.read().decode())
    except Exception as e:
        return {'error': str(e)}

r = call('POST', '/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
r = call('POST', '/trade/order/create', token, {
    'items': [{'skuId': 2, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
    'pointStatus': False, 'adultConfirmed': True,
    'giftFlag': True, 'giftMessage': '愿你被这个世界温柔以待', 'giftRecipientMobile': '13800138003',
})
order = r.get('data') or {}
print('order', r.get('code'), order.get('id'), order.get('payOrderId'))
call('POST', '/pay/order/submit', token, {'id': order.get('payOrderId'), 'channelCode': 'mock', 'channelExtras': {}})
time.sleep(1)
d = call('GET', '/trade/order/get-detail', token, params={'id': order.get('id')}).get('data') or {}
print('TOKEN=' + str(d.get('giftClaimToken')))
