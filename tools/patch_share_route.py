import json
p='/Users/aaron/Documents/project/mall/yudao-mall-uniapp/pages.json'
d=json.load(open(p,encoding='utf-8'))
for s in d.get('subPackages',[]):
    if s['root']=='pages/coupon':
        if not any(x['path']=='share' for x in s['pages']):
            s['pages'].append({'path':'share','style':{'navigationBarTitleText':'好友赠券'}})
json.dump(d,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent='\t')
print('share route patched')
