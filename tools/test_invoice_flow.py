import json, time, urllib.request, urllib.parse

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

r = call(APP, 'POST', '/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']

# 新建并支付一笔普通订单
r = call(APP, 'POST', '/trade/order/create', token, {
    'items': [{'skuId': 1, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
    'pointStatus': False, 'adultConfirmed': True,
})
order = r.get('data') or {}
order_id, pay_id = order.get('id'), order.get('payOrderId')
check('创建订单', r.get('code') == 0 and bool(order_id), 'orderId=%s' % order_id)
call(APP, 'POST', '/pay/order/submit', token, {'id': pay_id, 'channelCode': 'mock', 'channelExtras': {}})
time.sleep(1.5)

# 申请发票
r = call(APP, 'POST', '/trade/invoice/create', token, {
    'orderId': order_id, 'type': 2, 'title': '上海某某贸易有限公司',
    'taxNo': '91310000MA1K35Q123', 'content': '商品明细', 'email': 'invoice@example.com', 'mobile': '13800138000',
})
invoice_id = r.get('data')
check('申请企业发票', r.get('code') == 0 and bool(invoice_id), 'code=%s msg=%s invoiceId=%s' % (r.get('code'), r.get('msg'), invoice_id))

# 重复申请
r = call(APP, 'POST', '/trade/invoice/create', token, {'orderId': order_id, 'type': 1, 'title': '张三'})
check('重复申请被拦截', r.get('code') != 0, r.get('msg'))

# 企业发票缺税号
r = call(APP, 'POST', '/trade/invoice/create', token, {'orderId': 1, 'type': 2, 'title': '缺税号公司'})
check('企业发票缺税号被拦截', r.get('code') != 0, r.get('msg'))

# 我的发票列表
r = call(APP, 'GET', '/trade/invoice/list', token)
lst = r.get('data') or []
check('我的发票列表', r.get('code') == 0 and len(lst) > 0, 'count=%s status=%s' % (len(lst), lst[0].get('status') if lst else None))

# 管理后台分页 + 开票
r = call(ADMIN, 'POST', '/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')
check('管理员登录', bool(admin_token))
r = call(ADMIN, 'GET', '/trade/invoice/page', admin_token, params={'pageNo': 1, 'pageSize': 10})
check('后台发票分页', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) >= 1, 'total=%s' % (r.get('data') or {}).get('total'))
r = call(ADMIN, 'PUT', '/trade/invoice/issue', admin_token, {'id': invoice_id, 'fileUrl': 'http://example.com/invoice.pdf', 'remark': '已开票'})
check('后台开票', r.get('code') == 0, r.get('msg'))

r = call(APP, 'GET', '/trade/invoice/get', token, params={'id': invoice_id})
d = r.get('data') or {}
check('发票状态已开票', d.get('status') == 1 and d.get('fileUrl'), 'status=%s' % d.get('status'))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')