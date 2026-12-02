import subprocess
import json, subprocess, time, urllib.request, urllib.parse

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
subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-e',
  'DELETE FROM trade_task_record WHERE user_id=1; DELETE FROM promotion_coupon WHERE user_id=1 AND template_id IN (1,2);'], capture_output=True)
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + ((' | ' + str(extra)) if extra != '' else ''))

# 登录
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
user_before = call('GET', '/app-api/member/user/get', token).get('data') or {}
point_before = user_before.get('point') or 0

# 1. 任务列表
r = call('GET', '/app-api/trade/task/list', token)
tasks = r.get('data') or []
check('任务列表返回 4 个任务', r.get('code') == 0 and len(tasks) >= 4, 'count=%s' % len(tasks))
names = {t['name']: t for t in tasks}
check('新人任务可领取', names.get('新人注册礼', {}).get('status') == 2, names.get('新人注册礼', {}).get('status'))
check('首单任务可领取', names.get('首单礼', {}).get('status') == 2, names.get('首单礼', {}).get('status'))

# 2. 领取新人礼
new_task = names.get('新人注册礼') or {}
r = call('POST', '/app-api/trade/task/claim', token, params={'taskId': new_task.get('id')})
check('领取新人注册礼', r.get('code') == 0, r.get('msg'))

# 3. 重复领取拦截
r = call('POST', '/app-api/trade/task/claim', token, params={'taskId': new_task.get('id')})
check('重复领取被拦截', r.get('code') != 0, r.get('msg'))

# 4. 积分增加
user_after = call('GET', '/app-api/member/user/get', token).get('data') or {}
point_after = user_after.get('point') or 0
check('积分已发放', point_after >= point_before + 100, '%s -> %s' % (point_before, point_after))

# 5. 优惠券已发放
r = call('GET', '/app-api/promotion/coupon/page', token, params={'pageNo': 1, 'pageSize': 20})
coupons = (r.get('data') or {}).get('list') or []
check('新人券已发放', any(c.get('templateId') == 1 or '新人' in str(c.get('name', '')) for c in coupons), 'couponCount=%s' % len(coupons))

# 6. 领取首单礼（用户已有已支付订单）
first_task = names.get('首单礼') or {}
r = call('POST', '/app-api/trade/task/claim', token, params={'taskId': first_task.get('id')})
check('领取首单礼', r.get('code') == 0, r.get('msg'))

# 7. 列表状态更新
tasks2 = call('GET', '/app-api/trade/task/list', token).get('data') or []
status_map = {t['name']: t['status'] for t in tasks2}
check('已领取任务状态为 3', status_map.get('新人注册礼') == 3 and status_map.get('首单礼') == 3, status_map)

# 8. 管理后台能看到配置与领取记录
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')
r = call('GET', '/admin-api/trade/task/page', admin_token, params={'pageNo': 1, 'pageSize': 10})
check('后台任务配置分页', r.get('code') == 0 and (r.get('data') or {}).get('total') >= 4, (r.get('data') or {}).get('total'))
r = call('GET', '/admin-api/trade/task/record/page', admin_token, params={'pageNo': 1, 'pageSize': 10})
check('后台领取记录', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) >= 2, (r.get('data') or {}).get('total'))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')