p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| A16 订单履约 |'):
        lines[i]='| A16 订单履约 | 筛选/详情/导出/备注/发货/物流/改地址/异常 | ✅ | 列表/详情/导出/备注/发货+物流单号/取消；**未发货改地址已实现**（订单详情入口 + 地址列表选择回填，已支付待发货才允许） | 异常单处理为运营流程，无强制系统流程 |'
    if l.startswith('| A18 会员 |'):
        lines[i]='| A18 会员 | 查找、订单券查询、禁购、手机号冲突处理 | ✅ | 会员查找/订单券查询；**禁购/解禁已实现**（后台会员管理 → 禁用，登录即拦截，解禁恢复）；手机号变更已有唯一性校验 | - |'
    if l.startswith('| A20 店铺配置 |'):
        lines[i]='| A20 店铺配置 | 闪屏/故事/Banner/分类/推荐/海报/热词/客服码/规则 | ✅ | **店铺配置模块已完成**：闪屏（每日首次展示/可跳过）、品牌故事、搜索热词、客服二维码/企微号均可后台配置即时生效；Banner/分类/推荐由 DIY 装修配置 | 海报底板为设计资源，代码已支持导出 |'
s=chr(10).join(lines)
s=s.replace('| A 基础商城 | A01–A21 | **约 75–80%** |','| A 基础商城 | A01–A21 | **约 85–90%** |')
s += chr(10) + '| 2026-12-02 | A16 / A18 / A20 | 未发货改地址（前后端联动）、会员禁购/解禁（后台操作+登录拦截）、店铺配置（闪屏/品牌故事/热词/客服码，前后台+即时生效） | tools/test_member_shopconfig.py 12/12 全 PASS |' + chr(10)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')