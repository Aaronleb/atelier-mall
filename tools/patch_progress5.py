p='/Users/aaron/Documents/project/mall/docs/PRD_V1.2_进度评估.md'
s=open(p,encoding='utf-8').read()
lines=s.split(chr(10))
for i,l in enumerate(lines):
    if l.startswith('| B01 来源管理 |'):
        lines[i]='| B01 来源管理 | 渠道/项目维护、专属码与分享入口、自动/自报来源、首次来源不覆盖 | ✅ | **已完成**：来源表（6 类来源+启停+时间窗+排序）、后台 CRUD 与专属入口复制、App 落地页记录来源、登录后自动补录、首次来源不覆盖；小程序码需 appid 后可接入 | 专属码唯一、停用拦截、分页接口实测 9/9 PASS |'
s=chr(10).join(lines)
s=s.replace('| **B 客户运营** | B01–B06 | **约 10–15%** |','| **B 客户运营** | B01–B06 | **约 30%** |')
s += chr(10) + '| 2026-12-02 | B01 来源管理 | 来源表/后台 CRUD/专属入口/App 落地页/登录补录/首次来源不覆盖 | tools/test_source_flow.py 9/9 全 PASS |' + chr(10)
open(p,'w',encoding='utf-8').write(s)
print('doc updated')