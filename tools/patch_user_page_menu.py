import json, subprocess

# 1) pages.json 增加任务中心
p = '/Users/aaron/Documents/project/mall/yudao-mall-uniapp/pages.json'
d = json.load(open(p, encoding='utf-8'))
for s in d.get('subPackages', []):
    if s['root'] == 'pages/user':
        if not any(x['path'] == 'task/index' for x in s['pages']):
            s['pages'].append({'path': 'task/index', 'style': {'navigationBarTitleText': '任务中心'}})
json.dump(d, open(p, 'w', encoding='utf-8'), ensure_ascii=False, indent='\t')

# 2) 我的页面增加 menu-list（任务中心等入口）
raw = subprocess.run(['mysql', '-uyudao', '-pyudao123', 'ruoyi-vue-pro', '-N', '--raw', '-e',
    'SELECT property FROM promotion_diy_page WHERE id=2'], capture_output=True, text=True).stdout.strip()
prop = json.loads(raw)
comps = prop.setdefault('components', [])
if not any(c.get('id') == 'MenuList' for c in comps):
    comps.append({
        'id': 'MenuList',
        'property': {
            'style': {},
            'list': [
                {'title': '我的订单', 'url': '/pages/order/list', 'iconUrl': ''},
                {'title': '任务中心', 'url': '/pages/user/task/index', 'iconUrl': ''},
                {'title': '优惠券', 'url': '/pages/coupon/list', 'iconUrl': ''},
                {'title': '我的发票', 'url': '/pages/user/invoice/list', 'iconUrl': ''},
                {'title': '收货地址', 'url': '/pages/user/address/list', 'iconUrl': ''},
                {'title': '分销中心', 'url': '/pages/commission/index', 'iconUrl': ''}
            ]
        }
    })
sql = "UPDATE promotion_diy_page SET property = '%s' WHERE id = 2;" % json.dumps(prop, ensure_ascii=False).replace("'", "''")
open('/tmp/upd_user_page.sql', 'w', encoding='utf-8').write(sql)
print('sql written, components:', [c.get('id') for c in comps])
