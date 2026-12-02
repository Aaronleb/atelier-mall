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

r = call('POST', '/app-api/member/auth/login', body={'mobile': '13800138000', 'password': '123456'})
token = r['data']['accessToken']

# 重置该用户的画像数据，保证用例可重复执行
sql("DELETE FROM member_profile_answer WHERE user_id=1; DELETE FROM member_user_tag WHERE user_id=1; UPDATE member_user SET tag_ids='' WHERE id=1;")

# 1. 问卷
r = call('GET', '/app-api/member/profile/questionnaire', token)
d = r.get('data') or {}
questions = d.get('questions') or []
check('问卷返回 10 题', r.get('code') == 0 and len(questions) == 10, 'count=%s' % len(questions))
check('每题都有选项', all(len(q.get('options') or []) >= 2 for q in questions))
q1 = questions[0]
q2 = questions[1]
check('题目含核心/更多阶段', any(q['stage'] == 1 for q in questions) and any(q['stage'] == 2 for q in questions))

# 2. 提交答案
ans = [
    {'questionId': q1['id'], 'optionIds': [q1['options'][0]['id'], q1['options'][1]['id']]},
    {'questionId': q2['id'], 'optionIds': [q2['options'][0]['id']]},
]
r = call('POST', '/app-api/member/profile/submit', token, {'answers': ans})
check('提交画像答案', r.get('code') == 0, r.get('msg'))

# 3. 答案保存
r = call('GET', '/app-api/member/profile/questionnaire', token)
d2 = r.get('data') or {}
check('已回答题数=2', d2.get('answeredCount') == 2, d2.get('answeredCount'))

# 4. 标签已写入（member_user_tag + member_user.tag_ids）
user_id = 1
tag_count = int(sql('SELECT COUNT(*) FROM member_user_tag WHERE user_id=%d AND source_type=1 AND deleted=0;' % user_id) or 0)
check('画像标签已写入', tag_count >= 3, 'tagCount=%s' % tag_count)
tag_ids = sql('SELECT tag_ids FROM member_user WHERE id=%d;' % user_id)
check('会员标签聚合已同步', tag_ids not in ('', 'NULL') and len(tag_ids.split(',')) >= 3, tag_ids)

# 5. 修改答案：取消一个选项，旧标签应撤销
ans2 = [{'questionId': q1['id'], 'optionIds': [q1['options'][0]['id']]}]
r = call('POST', '/app-api/member/profile/submit', token, {'answers': ans2})
check('修改画像答案', r.get('code') == 0, r.get('msg'))
tag_count2 = int(sql('SELECT COUNT(*) FROM member_user_tag WHERE user_id=%d AND source_type=1 AND deleted=0;' % user_id) or 0)
check('取消选项后标签被撤销', tag_count2 == tag_count - 1, '%s -> %s' % (tag_count, tag_count2))

# 6. 单选提交多个应失败（找到真正的单选题）
single_q = next(q for q in questions if q['type'] == 1)
r = call('POST', '/app-api/member/profile/submit', token, {
    'answers': [{'questionId': single_q['id'], 'optionIds': [single_q['options'][0]['id'], single_q['options'][1]['id']]}]
})
check('单选题多选被拦截', r.get('code') != 0, r.get('msg'))

# 7. 管理后台：题目列表 + 新建题目
r = call('POST', '/admin-api/system/auth/login', body={'username': 'admin', 'password': 'admin123'})
admin_token = (r.get('data') or {}).get('accessToken')
r = call('GET', '/admin-api/member/profile/question/list', admin_token)
check('后台题目列表', r.get('code') == 0 and len(r.get('data') or []) == 10, len(r.get('data') or []))
r = call('POST', '/admin-api/member/profile/question/create', admin_token, {
    'title': '测试新增题目', 'type': 1, 'stage': 2, 'sort': 999, 'status': 0,
    'options': [{'label': '选项A'}, {'label': '选项B'}],
})
new_qid = r.get('data')
check('后台新增题目', r.get('code') == 0 and bool(new_qid), r.get('msg'))
r = call('GET', '/app-api/member/profile/questionnaire', token)
check('新增题目无需发版即时生效', any(q['title'] == '测试新增题目' for q in (r.get('data') or {}).get('questions', [])))
r = call('DELETE', '/admin-api/member/profile/question/delete', admin_token, params={'id': new_qid})
check('后台删除题目', r.get('code') == 0, r.get('msg'))

print('RESULT:', 'ALL PASS' if ok else 'HAS FAILURES')