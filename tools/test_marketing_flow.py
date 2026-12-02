import json, subprocess, urllib.request, urllib.parse, uuid
from openpyxl import Workbook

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
  "DELETE FROM trade_marketing_plan WHERE name IN ('圣诞礼赠季','年终收藏专场') AND plan_date IN ('2026-12-20','2026-12-25');"], capture_output=True)
def check(name, cond, extra=''):
    global ok
    ok = ok and cond
    print(('PASS ' if cond else 'FAIL ') + name + ((' | ' + str(extra)) if extra != '' else ''))

# 1. 生成 Excel 模板（2 条合法 + 1 条非法日期）
wb = Workbook(); ws = wb.active
ws.append(['日期', '主题', '目标标签', '商品', '权益', '负责人', '触达方式'])
ws.append(['2026-12-20', '圣诞礼赠季', '送礼,收藏', '每日坚果礼盒', '满 299 减 50', '运营小 B', '企微群发'])
ws.append(['2026/12/25', '年终收藏专场', '收藏', '手冲咖啡礼盒', '9 折', '运营小 C', '一对一'])
ws.append(['2026-13-45', '非法日期计划', '送礼', 'x', 'x', 'x', 'x'])
path = '/tmp/marketing_import.xlsx'
wb.save(path)

# 2. 上传导入
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin = (r.get('data') or {}).get('accessToken')

boundary = '----WebKitFormBoundary' + uuid.uuid4().hex
with open(path, 'rb') as f:
    file_content = f.read()
body = b''
body += ('--' + boundary + '\r\n').encode()
body += b'Content-Disposition: form-data; name="file"; filename="marketing_import.xlsx"\r\n'
body += b'Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\r\n\r\n'
body += file_content
body += ('\r\n--' + boundary + '--\r\n').encode()
req = urllib.request.Request(BASE + '/admin-api/member/marketing/plan/import', data=body, method='POST')
req.add_header('Content-Type', 'multipart/form-data; boundary=' + boundary)
req.add_header('tenant-id', '1'); req.add_header('Authorization', 'Bearer ' + admin)
with urllib.request.urlopen(req, timeout=30) as resp:
    imported = json.loads(resp.read().decode())
data = imported.get('data') or {}
check('Excel 导入成功 2 条', imported.get('code') == 0 and data.get('successCount') == 2, data)
check('错误行提示', any('日期格式不正确' in e for e in (data.get('errors') or [])), data.get('errors'))

# 3. 重复导入去重
req = urllib.request.Request(BASE + '/admin-api/member/marketing/plan/import', data=body, method='POST')
req.add_header('Content-Type', 'multipart/form-data; boundary=' + boundary)
req.add_header('tenant-id', '1'); req.add_header('Authorization', 'Bearer ' + admin)
with urllib.request.urlopen(req, timeout=30) as resp:
    imported2 = json.loads(resp.read().decode())
check('重复导入去重', imported2.get('code') == 0 and (imported2.get('data') or {}).get('successCount') == 0,
      (imported2.get('data') or {}).get('errors'))

# 4. 预览人群
r = call('POST', '/admin-api/member/marketing/plan/preview', admin, {'targetTagIds': [1], 'matchType': 1})
check('预览人群数量', r.get('code') == 0 and r.get('data') >= 1, r.get('data'))

# 5. 执行计划
r = call('GET', '/admin-api/member/marketing/plan/page', admin, params={'pageNo': 1, 'pageSize': 10})
plans = (r.get('data') or {}).get('list') or []
check('计划分页', r.get('code') == 0 and len(plans) >= 3, len(plans))
target_plan = next((p for p in plans if p['name'] == '12.12 商务礼赠推广'), plans[0])
r = call('POST', '/admin-api/member/marketing/plan/execute', admin, params={'planId': target_plan['id']})
record_id = r.get('data')
check('执行计划生成记录', r.get('code') == 0 and bool(record_id), r.get('msg'))

# 6. 回填执行结果
r = call('PUT', '/admin-api/member/marketing/record/update', admin, {
    'id': record_id, 'sentCount': 1, 'feedbackCount': 1, 'couponTakeCount': 1, 'orderCount': 0, 'remark': '已群发',
})
check('回填执行结果', r.get('code') == 0, r.get('msg'))
r = call('GET', '/admin-api/member/marketing/record/page', admin, params={'pageNo': 1, 'pageSize': 10})
records = (r.get('data') or {}).get('list') or []
check('执行记录列表', len(records) >= 1 and records[0].get('sentCount') == 1, records[0] if records else None)

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')