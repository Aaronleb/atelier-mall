-- 会员原始资料初始题目（V2 FR-030）：均非必填，会员可跳过
SET NAMES utf8mb4;

INSERT INTO member_profile_question
  (title, type, stage, sort, status, tenant_id, purpose, collect_entry, required,
   allow_third_party_sync, third_party_field_key, field_version)
SELECT '性别', 1, 1, 10, 0, 1,
       '用于提供更合适的商品与礼遇建议，可跳过', 'PROFILE_PAGE', b'0', b'1', 'gender', 1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM member_profile_question WHERE title = '性别' AND deleted = 0
);

INSERT INTO member_profile_question
  (title, type, stage, sort, status, tenant_id, purpose, collect_entry, required,
   allow_third_party_sync, third_party_field_key, field_version)
SELECT '口味偏好', 2, 1, 20, 0, 1,
       '用于推荐更符合您口味的酒款，可多选，可跳过', 'PROFILE_PAGE', b'0', b'1', 'taste_preference', 1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM member_profile_question WHERE title = '口味偏好' AND deleted = 0
);

INSERT INTO member_profile_question
  (title, type, stage, sort, status, tenant_id, purpose, collect_entry, required,
   allow_third_party_sync, third_party_field_key, field_version)
SELECT '饮酒频次', 1, 1, 30, 0, 1,
       '用于控制推荐节奏与活动频次，可跳过', 'PROFILE_PAGE', b'0', b'1', 'drinking_frequency', 1
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM member_profile_question WHERE title = '饮酒频次' AND deleted = 0
);

-- 选项：按题目标题写入，幂等
SET @q_gender = (SELECT id FROM member_profile_question WHERE title = '性别' AND deleted = 0 LIMIT 1);
SET @q_taste = (SELECT id FROM member_profile_question WHERE title = '口味偏好' AND deleted = 0 LIMIT 1);
SET @q_freq = (SELECT id FROM member_profile_question WHERE title = '饮酒频次' AND deleted = 0 LIMIT 1);

INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_gender, '男', 1, 0, 1 FROM DUAL
WHERE @q_gender IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_gender AND label = '男' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_gender, '女', 2, 0, 1 FROM DUAL
WHERE @q_gender IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_gender AND label = '女' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_gender, '不愿透露', 3, 0, 1 FROM DUAL
WHERE @q_gender IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_gender AND label = '不愿透露' AND deleted = 0
);

INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_taste, '干型', 1, 0, 1 FROM DUAL
WHERE @q_taste IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_taste AND label = '干型' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_taste, '半干型', 2, 0, 1 FROM DUAL
WHERE @q_taste IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_taste AND label = '半干型' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_taste, '甜型', 3, 0, 1 FROM DUAL
WHERE @q_taste IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_taste AND label = '甜型' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_taste, '果香型', 4, 0, 1 FROM DUAL
WHERE @q_taste IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_taste AND label = '果香型' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_taste, '醇厚型', 5, 0, 1 FROM DUAL
WHERE @q_taste IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_taste AND label = '醇厚型' AND deleted = 0
);

INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_freq, '每周多次', 1, 0, 1 FROM DUAL
WHERE @q_freq IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_freq AND label = '每周多次' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_freq, '每周一次', 2, 0, 1 FROM DUAL
WHERE @q_freq IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_freq AND label = '每周一次' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_freq, '每月几次', 3, 0, 1 FROM DUAL
WHERE @q_freq IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_freq AND label = '每月几次' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_freq, '偶尔', 4, 0, 1 FROM DUAL
WHERE @q_freq IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_freq AND label = '偶尔' AND deleted = 0
);
INSERT INTO member_profile_option (question_id, label, sort, status, tenant_id)
SELECT @q_freq, '几乎不饮酒', 5, 0, 1 FROM DUAL
WHERE @q_freq IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM member_profile_option WHERE question_id = @q_freq AND label = '几乎不饮酒' AND deleted = 0
);
