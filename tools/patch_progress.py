p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
s=s.replace('| 独立收礼 H5 | 🔴 | 未开发（PRD A09 要求独立 H5 免登录收礼） |','| 独立收礼 H5 | 🟡 | 已实现收礼领取页 pages/gift/claim（免登录填地址），分享页 pages/gift/share |')
s=s.replace('3. **礼赠完整链路**：送礼订单类型、祝福语、收礼人免登录 H5（填地址/看物流）、超时未填地址自动退款。','3. **礼赠完整链路**：礼物下单/赠言/免登录收礼 H5 已完成；剩超时未填地址自动退款。')
s=s.replace('| A 基础商城 | A01–A21 | **约 55–60%** |','| A 基础商城 | A01–A21 | **约 60–65%** |')
open(p,'w',encoding='utf-8').write(s)
print('ok')