p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| A09 社交礼赠 |'):
        lines[i]='| A09 社交礼赠 | 送礼下单→祝福→独立收礼 H5→填地址→超时退款 | ✅ | **已完成**：送礼下单/赠言/领取令牌/免登录收礼 H5/防重复领取/超时未领取自动退款（Job+后台手动触发，接口实测 3 单自动取消并生成退款单） | 收礼人自助查物流为可选增强 |'
    if l.startswith('| A17 售后发票 |'):
        lines[i]='| A17 售后发票 | 售后审核/寄回/实收/退款 + 开票申请/票面上传 | ✅ | 售后全链路可用；**发票模块已完成**：前台申请（个人/企业/税号校验/防重复）、我的发票、后台分页/开票/驳回/文件回填，接口 9 项实测全 PASS | - |'
s=chr(10).join(lines)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')