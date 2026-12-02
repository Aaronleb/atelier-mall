# 生成画像题目种子 SQL
questions = [
    ('消费用途', 2, 1, '自饮,送礼,宴请,收藏,企业采购'),
    ('酒类偏好', 2, 1, '威士忌,干红,白葡萄酒,精酿啤酒,香槟起泡,白酒'),
    ('单瓶预算', 1, 1, '300 元以下,300-500 元,500-1000 元,1000 元以上'),
    ('口味偏好', 2, 2, '果香,花香,泥煤,橡木,清爽'),
    ('购买频率', 1, 2, '每月多次,每月一次,每季度一次,节日才买'),
    ('年龄段', 1, 2, '18-25 岁,26-35 岁,36-45 岁,46 岁以上'),
    ('性别', 1, 2, '男,女,暂不透露'),
    ('所在城市', 1, 2, '一线城市,新一线城市,二线城市,其他地区'),
    ('内容兴趣', 2, 2, '品鉴知识,餐酒搭配,送礼指南,收藏投资'),
    ('企业采购/合作意向', 1, 2, '有,暂无'),
]
lines = ['SET NAMES utf8mb4;']
existing_tags = set()
for idx, (title, qtype, stage, options) in enumerate(questions, start=1):
    lines.append("INSERT INTO member_profile_question (title,type,stage,sort,status,creator,create_time,updater,update_time,deleted,tenant_id) VALUES ('%s',%d,%d,%d,0,'1',NOW(),'1',NOW(),b'0',1);" % (title, qtype, stage, idx * 10))
    lines.append('SET @q = LAST_INSERT_ID();')
    for oi, label in enumerate(options.split(','), start=1):
        lines.append("SET @t = (SELECT id FROM member_tag WHERE name = '%s' AND deleted = 0 LIMIT 1);" % label)
        if label not in existing_tags:
            lines.append("INSERT INTO member_tag (name, group_id, source_type, status, sort, creator, create_time, updater, update_time, deleted, tenant_id) SELECT '%s', id, 1, 0, %d, '1', NOW(), '1', NOW(), b'0', 1 FROM member_tag_group WHERE name='画像标签' AND deleted=0;" % (label, idx * 10 + oi))
            lines.append("SET @t = LAST_INSERT_ID();")
            existing_tags.add(label)
        lines.append("INSERT INTO member_profile_option (question_id,label,value,tag_id,sort,status,creator,create_time,updater,update_time,deleted,tenant_id) VALUES (@q,'%s','%s',@t,%d,0,'1',NOW(),'1',NOW(),b'0',1);" % (label, label, oi))
open('/tmp/seed_profile.sql','w',encoding='utf-8').write(chr(10).join(lines))
print('sql lines:', len(lines))
