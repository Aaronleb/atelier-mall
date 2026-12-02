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

# 1. 来源列表（免登录）
r = call('GET', '/app-api/member/source/list')
sources = r.get('data') or []
check('来源列表(免登录)', r.get('code') == 0 and len(sources) >= 6, 'count=%s' % len(sources))

# 2. 管理后台新建来源
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')
r = call('POST', '/admin-api/member/source/create', admin_token, {
    'name': '测试渠道', 'code': 'test-src-' + str(int(time.time())), 'type': 5, 'description': 'B01 自动化测试',
    'sort': 99, 'status': 0,
})
new_source_id = r.get('data')
check('后台创建来源', r.get('code') == 0 and bool(new_source_id), r.get('msg'))

# 3. 会员登录并上报来源
r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']
r = call('GET', '/app-api/member/source/report', token, params={'code': 'wx-share'})
check('上报首次来源', r.get('code') == 0, r.get('msg'))
first_name = (r.get('data') or {}).get('name')

# 4. 再次上报不同来源：不覆盖
r = call('GET', '/app-api/member/source/report', token, params={'code': 'tasting-1212'})
second_name = (r.get('data') or {}).get('name')
check('首次来源不被覆盖', second_name == first_name, '%s -> %s' % (first_name, second_name))

# 5. 我绑定的来源
r = call('GET', '/app-api/member/source/get', token)
check('查询已绑定来源', (r.get('data') or {}).get('code') == 'wx-share', (r.get('data') or {}).get('code'))

# 6. 停用来源后上报应失败
r = call('PUT', '/admin-api/member/source/update', admin_token, {
    'id': new_source_id, 'name': '测试渠道', 'code': 'test-src-' + str(int(time.time())), 'type': 5, 'sort': 99, 'status': 1,
})
check('停用测试来源', r.get('code') == 0, r.get('msg'))
r = call('GET', '/app-api/member/source/report', token, params={'code': 'test-src-1'})
check('停用来源上报被拦截', r.get('code') != 0, r.get('msg'))

# 7. 后台分页
r = call('GET', '/admin-api/member/source/page', admin_token, params={'pageNo': 1, 'pageSize': 20})
check('后台来源分页', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) >= 7, (r.get('data') or {}).get('total'))

# 8. 专属码重复校验
r = call('POST', '/admin-api/member/source/create', admin_token, {'name': '重复码', 'code': 'wx-share', 'type': 1})
check('专属码重复被拦截', r.get('code') != 0, r.get('msg'))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')