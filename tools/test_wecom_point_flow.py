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

def sql(query):
    return subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-N', '-e', query],
                          capture_output=True, text=True).stdout.strip()

ok = True
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + ((' | ' + str(extra)) if extra != '' else ''))

r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin = (r.get('data') or {}).get('accessToken')
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
user_id = 1

# ===== C 企微联动 =====
r = call('GET', '/admin-api/member/wecom/config/get', admin)
check('企微配置可读取', r.get('code') == 0, r.get('data'))
r = call('PUT', '/admin-api/member/wecom/config/save', admin, {
    'enabled': True, 'corpid': 'ww_test_corp', 'agentId': '1000002',
    'secret': 'test-secret', 'syncTags': True,
})
check('保存企微配置', r.get('code') == 0, r.get('msg'))
r = call('GET', '/admin-api/member/wecom/config/get', admin)
cfg = r.get('data') or {}
check('配置已加密标识', cfg.get('enabled') is True and cfg.get('secretConfigured') is True, cfg)

r = call('POST', '/admin-api/member/wecom/contact/bind', admin, {
    'userId': user_id, 'externalUserid': 'wmAbCdEf123456', 'followUserId': 'zhangsan', 'remark': '品鉴会加好友',
})
check('绑定企微联系人', r.get('code') == 0, r.get('msg'))
r = call('GET', '/admin-api/member/wecom/contact/page', admin, params={'pageNo': 1, 'pageSize': 10})
contacts = (r.get('data') or {}).get('list') or []
check('联系人列表', len(contacts) == 1 and contacts[0]['status'] == 2, contacts)

r = call('POST', '/admin-api/member/wecom/sync-tag', admin, {'userId': user_id, 'tagIds': [1, 2]})
check('标签同步成功（已配置）', r.get('code') == 0 and '模拟同步' in (r.get('data') or ''), r.get('data'))

# 关闭配置后同步失败可查
call('PUT', '/admin-api/member/wecom/config/save', admin, {'enabled': False, 'corpid': '', 'agentId': '', 'syncTags': True})
r = call('POST', '/admin-api/member/wecom/sync-tag', admin, {'userId': user_id, 'tagIds': [1]})
check('未配置时记录失败', r.get('code') == 0 and '未配置' in (r.get('data') or ''), r.get('data'))
r = call('GET', '/admin-api/member/wecom/log/page', admin, params={'pageNo': 1, 'pageSize': 20})
logs = (r.get('data') or {}).get('list') or []
check('同步日志（成功+失败可查）', len(logs) >= 3 and any(l['status'] == 1 for l in logs), len(logs))

# 此时为同步失败状态：App 可见未关联 + 外部ID脱敏
r = call('GET', '/app-api/member/wecom/status', token)
status = r.get('data') or {}
check('App 查询企微状态（失败态）', status.get('linked') is False and '****' in (status.get('externalUserid') or ''), status)

# 恢复配置并重试同步（验证失败后可重试恢复）
call('PUT', '/admin-api/member/wecom/config/save', admin, {'enabled': True, 'corpid': 'ww_test_corp', 'agentId': '1000002', 'secret': '', 'syncTags': True})
r = call('POST', '/admin-api/member/wecom/sync-tag', admin, {'userId': user_id, 'tagIds': [1]})
check('失败后可重试恢复', r.get('code') == 0 and '模拟同步' in (r.get('data') or ''), r.get('data'))
r = call('GET', '/app-api/member/wecom/status', token)
status2 = r.get('data') or {}
check('App 查询企微状态（恢复后已关联）', status2.get('linked') is True, status2)

# ===== E 积分兑券 =====
# 重置兑换记录，保证用例可重复执行
sql('DELETE FROM promotion_point_exchange_record WHERE user_id=%d; DELETE FROM promotion_coupon WHERE user_id=%d AND template_id=3;' % (user_id, user_id))
point_before = int(sql('SELECT point FROM member_user WHERE id=%d;' % user_id) or 0)
r = call('GET', '/app-api/promotion/point-exchange/list', token)
rules = r.get('data') or []
check('积分兑券规则列表', len(rules) >= 1, rules)
rule = rules[0]
r = call('POST', '/app-api/promotion/point-exchange/exchange', token, params={'ruleId': rule['id']})
check('积分兑换优惠券', r.get('code') == 0 and r.get('data'), r.get('msg'))
coupon_id = r.get('data')
point_after = int(sql('SELECT point FROM member_user WHERE id=%d;' % user_id) or 0)
check('积分扣减正确', point_before - point_after == rule['pointCost'], '%s -> %s' % (point_before, point_after))
r = call('POST', '/app-api/promotion/point-exchange/exchange', token, params={'ruleId': rule['id']})
check('超限兑换被拦截', r.get('code') != 0, r.get('msg'))
r = call('GET', '/admin-api/promotion/point-exchange/record/page', admin, params={'pageNo': 1, 'pageSize': 10})
records = (r.get('data') or {}).get('list') or []
check('兑换记录可查', len(records) >= 1 and records[0].get('couponId') == coupon_id, records[0] if records else None)

# ===== F 客户看板 =====
r = call('GET', '/admin-api/member/archive/statistics', admin)
stats = r.get('data') or {}
check('客户看板统计', r.get('code') == 0 and stats.get('memberCount', 0) >= 1, stats)
check('看板含来源分布', len(stats.get('bySource') or []) >= 6, len(stats.get('bySource') or []))
check('看板含画像/企微指标', stats.get('profileAnsweredMembers', 0) >= 1 and stats.get('wecomLinkedMembers', 0) >= 1, stats)

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')