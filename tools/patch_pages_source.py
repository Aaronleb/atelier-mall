import json
p='/Users/aaron/Documents/project/mall/yudao-mall-uniapp/pages.json'
d=json.load(open(p,encoding='utf-8'))
for s in d.get('subPackages',[]):
    if s['root']=='pages/public':
        if not any(x['path']=='source' for x in s['pages']):
            s['pages'].append({'path':'source','style':{'navigationBarTitleText':'来源记录'}})
json.dump(d,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent='\t')
print('pages.json updated')
