p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| B02 动态画像 |'):
        lines[i]='| B02 动态画像 | 通用问卷页、后台增删题目/选项/标签映射、分阶段填写、修改撤销 | ✅ | **已完成**：10 道初始题（核心 3 + 更多 7，41 个选项自动生成画像标签）、后台题目/选项配置不发版生效、App 问卷页（进度/单选多选/可修改）、提交即同步标签、修改答案撤销旧标签、单选多选校验 | tools/test_profile_flow.py 14/14 PASS |'
    if l.startswith('| B03 标签库 |'):
        lines[i]='| B03 标签库 | 标签组、来源区分（自报/人工/订单/获客）、启停、人工打标 | 🟡 | 已完成标签组表（4 组）、member_tag 扩展（组/来源/启停/排序）、member_user_tag 关联表、画像标签自动写入与撤销；**人工打标与标签管理后台待补** | - |'
s=chr(10).join(lines)
s=s.replace('| **B 客户运营** | B01–B06 | **约 30%** |','| **B 客户运营** | B01–B06 | **约 55%** |')
s += chr(10) + '| 2026-12-02 | B02 动态画像 | 10 道初始画像题/41 个选项与标签、后台配置、App 问卷页、答案保存与标签同步/撤销 | tools/test_profile_flow.py 14/14 全 PASS |' + chr(10)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')