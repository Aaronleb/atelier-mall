import json
p='pages.json'
d=json.load(open(p,encoding='utf-8'))
for s in d.get('subPackages',[]):
    if s['root']=='pages/user':
        for path,title in [('invoice/apply','申请开票'),('invoice/list','我的发票')]:
            if not any(x['path']==path for x in s['pages']):
                s['pages'].append({'path':path,'style':{'navigationBarTitleText':title}})
json.dump(d,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent='\t')
print('pages.json updated')
