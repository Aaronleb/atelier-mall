import json, subprocess
p='/Users/aaron/Documents/project/mall/yudao-mall-uniapp/pages.json'
d=json.load(open(p,encoding='utf-8'))
for s in d.get('subPackages',[]):
    if s['root']=='pages/user':
        if not any(x['path']=='profile/index' for x in s['pages']):
            s['pages'].append({'path':'profile/index','style':{'navigationBarTitleText':'完善资料'}})
json.dump(d,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent='\t')

raw = subprocess.run(['mysql','-uyudao','-pyudao123','ruoyi-vue-pro','-N','--raw','-e',
    'SELECT property FROM promotion_diy_page WHERE id=2'], capture_output=True, text=True).stdout.strip()
prop = json.loads(raw)
for c in prop.get('components', []):
    if c.get('id') == 'MenuList':
        items = c['property'].setdefault('list', [])
        if not any(i.get('url') == '/pages/user/profile/index' for i in items):
            items.insert(1, {'title': '完善资料', 'url': '/pages/user/profile/index', 'iconUrl': ''})
sql = "UPDATE promotion_diy_page SET property = '%s' WHERE id = 2;" % json.dumps(prop, ensure_ascii=False).replace("'", "''")
open('/tmp/upd_user_page2.sql','w',encoding='utf-8').write(sql)
print('pages + menu patched')
