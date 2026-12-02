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
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + ((' | ' + str(extra)) if extra != '' else ''))

r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin = (r.get('data') or {}).get('accessToken')

# ===== B03 标签组 + 人工打标 =====
r = call('GET', '/admin-api/member/tag-group/list', admin)
groups = r.get('data') or []
check('标签组列表 4 组', r.get('code') == 0 and len(groups) == 4, len(groups))
manual_group = next((g for g in groups if g['name'] == '人工标签'), None)
check('存在人工标签组', manual_group is not None)

r = call('POST', '/admin-api/member/tag/create', admin, {
    'name': '高净值客户' + str(int(time.time())), 'groupId': manual_group['id'], 'sourceType': 2, 'status': 0, 'sort': 1,
})
new_tag_id = r.get('data')
check('创建人工标签', r.get('code') == 0 and bool(new_tag_id), r.get('msg'))

r = call('PUT', '/admin-api/member/archive/tag/assign', admin, body=[new_tag_id], params={'userId': 1})
check('人工打标', r.get('code') == 0, r.get('msg'))
r = call('GET', '/admin-api/member/archive/tag/list', admin, params={'userId': 1})
tags = r.get('data') or []
check('标签列表中包含人工标签', any(t['id'] == new_tag_id and t['sourceType'] == 2 for t in tags),
      [(t['name'], t['sourceType']) for t in tags])

# ===== B04 会员档案 + 跟进记录 =====
r = call('POST', '/admin-api/member/archive/follow/create', admin, {'userId': 1, 'content': '电话沟通：偏好干红，12 月有送礼需求'})
check('新增跟进记录', r.get('code') == 0, r.get('msg'))
r = call('GET', '/admin-api/member/archive/get', admin, params={'userId': 1})
archive = r.get('data') or {}
check('会员档案可查询', r.get('code') == 0 and archive.get('id') == 1)
check('档案含来源', bool(archive.get('sourceName')), archive.get('sourceName'))
check('档案含画像答案', len(archive.get('answers') or []) >= 1, len(archive.get('answers') or []))
check('档案含标签', len(archive.get('tags') or []) >= 1, len(archive.get('tags') or []))
check('档案含跟进记录', len(archive.get('followList') or []) >= 1, len(archive.get('followList') or []))

# ===== B05 筛选 + 导出 =====
# 任一标签（自饮，tag 1）
r = call('POST', '/admin-api/member/archive/filter-page', admin, {
    'pageNo': 1, 'pageSize': 10, 'tagIds': [1], 'tagMatchType': 1,
})
page_any = r.get('data') or {}
check('任一标签筛选', r.get('code') == 0 and page_any.get('total', 0) >= 1, page_any.get('total'))

# 全部标签（自饮 + 画像里的第二个标签）
user_tag_ids = [t['id'] for t in archive.get('tags') or []]
r = call('POST', '/admin-api/member/archive/filter-page', admin, {
    'pageNo': 1, 'pageSize': 10, 'tagIds': user_tag_ids[:2], 'tagMatchType': 2,
})
check('全部标签筛选（跨组且）', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) >= 1,
      (r.get('data') or {}).get('total'))

# 排除标签
r = call('POST', '/admin-api/member/archive/filter-page', admin, {
    'pageNo': 1, 'pageSize': 10, 'tagIds': user_tag_ids[:1], 'excludeTagIds': [new_tag_id],
})
check('排除标签筛选', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) == 0,
      (r.get('data') or {}).get('total'))

# 按来源筛选
r = call('POST', '/admin-api/member/archive/filter-page', admin, {
    'pageNo': 1, 'pageSize': 10, 'sourceId': 1,
})
check('按来源筛选', r.get('code') == 0 and (r.get('data') or {}).get('total', 0) >= 1,
      (r.get('data') or {}).get('total'))

# 导出 Excel
req = urllib.request.Request(BASE + '/admin-api/member/archive/export?' + urllib.parse.urlencode({'tagIds': '1'}),
                             method='GET')
req.add_header('tenant-id', '1'); req.add_header('Authorization', 'Bearer ' + admin)
with urllib.request.urlopen(req, timeout=20) as resp:
    content_type = resp.headers.get('Content-Type', '')
    body = resp.read(200)
check('导出 Excel 文件', 'spreadsheet' in content_type or body[:2] == b'PK', content_type)

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')