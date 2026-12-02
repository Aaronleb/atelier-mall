import json, urllib.request, urllib.parse, time, subprocess

APP = 'http://127.0.0.1:48080/app-api'
ADMIN = 'http://127.0.0.1:48080/admin-api'

def call(base, method, path, token=None, body=None, params=None):
    url = base + path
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

# 1. 会员登录 + 创建并支付礼赠订单
r = call(APP, 'POST', '/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
r = call(APP, 'POST', '/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
    'pointStatus': False, 'adultConfirmed': True, 'giftFlag': True,
    'giftMessage': '超时退款测试礼物', 'giftRecipientMobile': '13800138004',
})
order = r.get('data') or {}
order_id, pay_id = order.get('id'), order.get('payOrderId')
check('创建礼赠订单', r.get('code') == 0 and bool(order_id), 'orderId=%s' % order_id)
call(APP, 'POST', '/pay/order/submit', token, {'id': pay_id, 'channelCode': 'mock', 'channelExtras': {}})
time.sleep(1)
d = call(APP, 'GET', '/trade/order/get-detail', token, params={'id': order_id}).get('data') or {}
check('礼赠订单已支付', d.get('payStatus') is True, 'status=%s' % d.get('status'))

# 2. 把支付时间改到 10 天前，模拟超时
sql = "UPDATE trade_order SET pay_time = DATE_SUB(NOW(), INTERVAL 10 DAY) WHERE id = %d;" % order_id
subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-e', sql], capture_output=True)

# 3. 管理员登录并手动触发超时处理
r = call(ADMIN, 'POST', '/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')
check('管理员登录', bool(admin_token), r.get('msg'))
r = call(ADMIN, 'POST', '/trade/gift/timeout', admin_token)
check('触发礼赠超时处理', r.get('code') == 0, '%s 单' % r.get('data'))

time.sleep(2)
# 4. 校验订单已取消 + 退款单已创建
d = call(APP, 'GET', '/trade/order/get-detail', token, params={'id': order_id}).get('data') or {}
check('超时未领取订单已取消', d.get('status') == 40, 'status=%s cancelType=%s' % (d.get('status'), d.get('cancelType')))
check('领取状态标记超时', d.get('giftClaimStatus') == 3, d.get('giftClaimStatus'))

r = call(ADMIN, 'GET', '/pay/refund/page', admin_token, params={'pageNo': 1, 'pageSize': 5})
refunds = (r.get('data') or {}).get('list') or []
match = [x for x in refunds if str(x.get('merchantRefundId')) == ('order-%s' % order_id)]
check('已生成退款单', len(match) > 0, 'refundId=%s price=%s' % (match[0].get('id'), match[0].get('price')) if match else 'none')

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')