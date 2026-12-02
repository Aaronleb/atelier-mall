p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| D 营销日历 |'):
        lines[i]='| D 营销日历 | Excel 导入、目标人群、物料、执行结果 | ✅ | **已完成**：营销计划 CRUD、**Excel 导入（校验/错误行提示/重复去重）**、目标标签人群预览、执行保存人群快照、执行记录与结果回填（触达/反馈/领券/成交） | tools/test_marketing_flow.py 8/8 PASS |'
s=chr(10).join(lines)
s=s.replace('| C 企微 / D 营销日历 / E 积分缺口 / F 看板 | 未开始（下一步） |','')
s += chr(10) + '| 2026-12-02 | D 营销日历 | 计划表/导入(含校验去重)/人群预览/执行快照/执行记录回填 + 后台营销日历页 | tools/test_marketing_flow.py 8/8 全 PASS |' + chr(10)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')