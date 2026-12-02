import json
p='pages.json'
d=json.load(open(p,encoding='utf-8'))
for s in d.get('subPackages',[]):
    if s['root']=='pages/public':
        if not any(x['path']=='agreement' for x in s['pages']):
            s['pages'].append({'path':'agreement','style':{'navigationBarTitleText':'协议与隐私'}})
    if s['root']=='pages/gift':
        for path,title in [('claim','领取礼物'),('share','送给好友')]:
            if not any(x['path']==path for x in s['pages']):
                s['pages'].append({'path':path,'style':{'navigationBarTitleText':title}})
json.dump(d,open(p,'w',encoding='utf-8'),ensure_ascii=False,indent='\t')
print('pages.json updated')
