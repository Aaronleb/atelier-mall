import json, time, urllib.request, urllib.parse

BASE = 'http://127.0.0.1:48080'

def call(method, path, token=None, body=None, params=None):
    url = BASE + path
    if params: url += '?' + urllib.parse.urlencode(params)
    data = json.dumps(body).encode() if body is not None else None
    req = urllib.request.Request(url, data=data, method=method)
    req.add_header('Content-Type', 'application/json'); req.add_header('tenant-id', '1')
    if token: req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=20) as r:
            return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        return json.loads(e.read().decode())
    except Exception as e:
        return {'error': str(e)}

ok = True
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + ((' | ' + str(extra)) if extra != '' else ''))

# ===== 登录 =====
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')

# ===== A16 未发货改地址 =====
r = call('POST', '/app-api/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
    'pointStatus': False, 'adultConfirmed': True,
})
order = r.get('data') or {}
order_id, pay_id = order.get('id'), order.get('payOrderId')
call('POST', '/app-api/pay/order/submit', token, {'id': pay_id, 'channelCode': 'mock', 'channelExtras': {}})
time.sleep(1.5)
d = call('GET', '/app-api/trade/order/get-detail', token, params={'id': order_id}).get('data') or {}
check('订单已支付待发货', d.get('status') == 10, d.get('status'))

# 新建地址
r = call('POST', '/app-api/member/address/create', token, {
    'name': '王五', 'mobile': '13800138009', 'areaId': 110101,
    'detailAddress': '北京市东城区新地址 66 号', 'defaultStatus': False,
})
new_address_id = r.get('data')
check('新建收货地址', r.get('code') == 0 and bool(new_address_id), r.get('msg'))

# 改地址
r = call('PUT', '/app-api/trade/order/update-address', token, {'orderId': order_id, 'addressId': new_address_id})
check('修改订单收货地址', r.get('code') == 0, r.get('msg'))
d2 = call('GET', '/app-api/trade/order/get-detail', token, params={'id': order_id}).get('data') or {}
check('订单收货人已更新', d2.get('receiverName') == '王五' and d2.get('receiverMobile') == '13800138009',
      '%s / %s' % (d2.get('receiverName'), d2.get('receiverMobile')))

# 已取消订单不可改地址
r = call('PUT', '/app-api/trade/order/update-address', token, {'orderId': 10, 'addressId': new_address_id})
check('非待发货订单禁止改地址', r.get('code') != 0, r.get('msg'))

# ===== A18 会员禁购/解禁 =====
r = call('PUT', '/admin-api/member/user/update-status', admin_token, params={'id': 1, 'status': 1})
check('后台禁用会员', r.get('code') == 0, r.get('msg'))
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
check('禁用后登录被拦截', r.get('code') != 0, r.get('msg'))
r = call('PUT', '/admin-api/member/user/update-status', admin_token, params={'id': 1, 'status': 0})
check('后台解除禁用', r.get('code') == 0, r.get('msg'))
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
check('解禁后可正常登录', r.get('code') == 0, r.get('msg'))
token = (r.get('data') or {}).get('accessToken')

# ===== A20 店铺配置 =====
r = call('GET', '/app-api/trade/shop-config/get')
cfg = r.get('data') or {}
check('App 获取店铺配置(免登录)', r.get('code') == 0 and bool(cfg.get('searchHotWords')), cfg.get('searchHotWords'))
r = call('PUT', '/admin-api/trade/shop-config/save', admin_token, {
    'splashEnabled': True,
    'splashImage': '/static/demo/banner1.png',
    'splashStory': 'ATELIER 2026 秋冬系列',
    'brandStory': '品牌始于 2016 年，坚持小批次甄选。',
    'searchHotWords': '威士忌,干红,礼盒,新年礼遇',
    'kefuQrcode': '/static/demo/banner3.png',
    'kefuWecom': 'ATELIER-SERVICE',
})
check('后台保存店铺配置', r.get('code') == 0, r.get('msg'))
cfg2 = call('GET', '/app-api/trade/shop-config/get').get('data') or {}
check('配置即时生效', cfg2.get('splashEnabled') is True and '新年礼遇' in (cfg2.get('searchHotWords') or ''),
      'splash=%s hot=%s' % (cfg2.get('splashEnabled'), cfg2.get('searchHotWords')))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')
