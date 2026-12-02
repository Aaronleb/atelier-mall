import json, subprocess, urllib.request, urllib.parse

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

# 1. 准备分享专用券模板（用户可领）
subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-e',
  "INSERT INTO promotion_coupon_template (name, description, status, total_count, take_limit_count, take_type, use_price, product_scope, validity_type, fixed_start_term, fixed_end_term, discount_type, discount_price, discount_limit_price, take_count, use_count, creator, create_time, updater, update_time, deleted, tenant_id) "
  "SELECT '分享领 20 元券', '分享领取专用（满 199 减 20）', 0, 1000, 1, 1, 19900, 1, 2, 30, 30, 1, 2000, 0, 0, 0, '1', NOW(), '1', NOW(), b'0', 1 "
  "FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM promotion_coupon_template WHERE name = '分享领 20 元券' AND deleted = 0);"], capture_output=True)
tid = subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-N', '-e',
  "SELECT id FROM promotion_coupon_template WHERE name='分享领 20 元券' AND deleted=0 LIMIT 1"], capture_output=True, text=True).stdout.strip()

# 重置分享与领取记录，保证用例可重复执行
subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-e',
  "DELETE cs FROM promotion_coupon_share cs WHERE cs.template_id = (SELECT id FROM promotion_coupon_template WHERE name='分享领 20 元券' AND deleted=0 LIMIT 1); DELETE c FROM promotion_coupon c WHERE c.user_id=1 AND c.template_id = (SELECT id FROM promotion_coupon_template WHERE name='分享领 20 元券' AND deleted=0 LIMIT 1);"], capture_output=True)

r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']

# 2. 创建分享
r = call('POST', '/app-api/promotion/coupon/share/create', token, params={'templateId': tid})
check('创建优惠券分享', r.get('code') == 0 and (r.get('data') or {}).get('token'), r.get('msg'))
share = r.get('data') or {}
share_token = share.get('token')

# 3. 免登录查看分享详情
r = call('GET', '/app-api/promotion/coupon/share/get', None, params={'token': share_token})
d = r.get('data') or {}
check('分享详情免登录可见', r.get('code') == 0 and d.get('name') == '分享领 20 元券' and d.get('remainCount') == 100, d)

# 4. 领取分享券
r = call('POST', '/app-api/promotion/coupon/share/receive', token, params={'token': share_token})
check('领取分享券', r.get('code') == 0, r.get('msg'))
r = call('GET', '/app-api/promotion/coupon/share/get', None, params={'token': share_token})
check('领取后剩余数递减', (r.get('data') or {}).get('takenCount') == 1, (r.get('data') or {}).get('takenCount'))

# 5. 重复领取被拦截（模板每人限领 1 张）
r = call('POST', '/app-api/promotion/coupon/share/receive', token, params={'token': share_token})
check('重复领取被拦截', r.get('code') != 0, r.get('msg'))

# 6. 无效 token
r = call('GET', '/app-api/promotion/coupon/share/get', None, params={'token': 'not-exists'})
check('无效分享链接被拦截', r.get('code') != 0, r.get('msg'))

# 7. 工作台待办
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin = (r.get('data') or {}).get('accessToken')
r = call('GET', '/admin-api/trade/workbench/todo', admin)
todo = r.get('data') or {}
check('工作台待办接口', r.get('code') == 0 and all(k in todo for k in ['waitDelivery', 'waitGiftAddress', 'waitInvoice', 'waitAfterSale']), todo)
check('待办数量为数字', all(isinstance(v, int) for v in todo.values()), todo)

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')