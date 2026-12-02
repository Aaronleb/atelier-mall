p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| A12 任务奖励 |'):
        lines[i]='| A12 任务奖励 | 新人券、资料完善任务、首单后复购券、权重档位、领取防重 | ✅ | **已完成**：任务配置（类型/条件值/权重/启停）+ 前台任务中心（未完成/可领取/已领取）+ 领取发券发积分 + 唯一键防重复；后台任务管理与领取记录 | 领取记录、优惠券与积分发放接口实测 11/11 PASS |'
s=chr(10).join(lines)
s=s.replace('| A 基础商城 | A01–A21 | **约 60–65%** |','| A 基础商城 | A01–A21 | **约 75–80%** |')
s += chr(10) + '| 2026-12-02 | A12 任务奖励 | 任务配置（新人/资料完善/首单/复购）+ 条件计算 + 任务中心页 + 领取发券发积分 + 后台任务管理/领取记录 | tools/test_task_flow.py 11/11 全 PASS |' + chr(10)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')