import json, urllib.request, urllib.parse, time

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
    except urllib.error.HTTPError as e:
        return json.loads(e.read().decode())
    except Exception as e:
        return {'error': str(e)}

ok = True
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + (' | ' + str(extra) if extra else ''))

# 登录
r = call('POST', '/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
check('登录', r.get('code') == 0, r.get('msg'))
token = r['data']['accessToken']

# 1. 未勾选成年确认 -> 必须拒绝
r = call('POST', '/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}],
    'deliveryType': 1, 'addressId': 1, 'pointStatus': False,
})
check('未成年确认被拦截', r.get('code') != 0, r.get('msg'))

# 2. 礼赠下单
r = call('POST', '/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}],
    'deliveryType': 1, 'addressId': 1, 'pointStatus': False,
    'adultConfirmed': True,
    'giftFlag': True,
    'giftMessage': '祝你生日快乐，愿你事事顺心',
    'giftRecipientMobile': '13800138002',
    'remark': '礼赠流程测试订单',
})
check('礼赠下单', r.get('code') == 0, r.get('msg'))
order = r.get('data') or {}
order_id = order.get('id')
pay_id = order.get('payOrderId')
check('礼赠订单生成', bool(order_id), 'orderId=%s payOrderId=%s' % (order_id, pay_id))

# 3. 支付
if pay_id:
    r = call('POST', '/pay/order/submit', token, {'id': pay_id, 'channelCode': 'mock', 'channelExtras': {}})
    check('模拟支付', r.get('code') == 0, r.get('msg'))

time.sleep(1)
r = call('GET', '/trade/order/get-detail', token, params={'id': order_id})
detail = r.get('data') or {}
gift_token = detail.get('giftClaimToken')
check('订单已支付', detail.get('payStatus') is True, 'status=%s' % detail.get('status'))
check('订单带赠言', detail.get('giftMessage') == '祝你生日快乐，愿你事事顺心', detail.get('giftMessage'))
check('生成领取令牌', bool(gift_token), gift_token)

# 4. 收礼人免登录查看
r = call('GET', '/trade/gift/get', params={'token': gift_token})
info = r.get('data') or {}
check('收礼人查看礼物(免登录)', r.get('code') == 0, r.get('msg'))
check('礼物信息正确', info.get('spuName') and info.get('giftMessage'), '%s / %s' % (info.get('spuName'), info.get('giftMessage')))

# 5. 领取并填地址
r = call('POST', '/trade/gift/claim', body={
    'token': gift_token,
    'receiverName': '李四',
    'receiverMobile': '13800138002',
    'receiverAreaId': 110101,
    'receiverDetailAddress': '北京市东城区测试路 88 号',
})
check('收礼人领取礼物', r.get('code') == 0, r.get('msg'))

# 6. 重复领取应失败
r = call('POST', '/trade/gift/claim', body={
    'token': gift_token, 'receiverName': '李四', 'receiverMobile': '13800138002',
    'receiverAreaId': 110101, 'receiverDetailAddress': '重复领取',
})
check('重复领取被拦截', r.get('code') != 0, r.get('msg'))

# 7. 订单收货人已更新
r = call('GET', '/trade/order/get-detail', token, params={'id': order_id})
d2 = r.get('data') or {}
check('订单收货人更新为收礼人', d2.get('receiverName') == '李四', d2.get('receiverName'))
check('领取状态=已填地址', d2.get('giftClaimStatus') == 1, d2.get('giftClaimStatus'))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')
