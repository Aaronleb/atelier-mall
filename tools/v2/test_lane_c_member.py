#!/usr/bin/env python3
"""
Lane C (wt-member-crm) V2 自动化验收脚本
覆盖：
  - FR-020: 协议版本号与同意时间留痕
  - UAT-007 (FR-021 ~ FR-022): 首次来源不覆盖、最近来源更新、未知来源原因标注、注册前访客上下文补关联、后台来源筛选
  - UAT-008 (FR-030 ~ FR-032): 字段历史兼容保护（已有答案禁止删除/改题型）、自愿资料跳过与保存、第三方同步失败留痕与重试（绝不伪造成功）
  - UAT-018 (FR-091 ~ FR-092): 商品专属入口直达、停用提示、目标商品变更保留历史 SPU 事实、入口效果统计与口径说明
"""
import time
from common import TestClient, parse_args


def main():
    args = parse_args(default_base='http://127.0.0.1:48083')
    c = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)
    ts = str(int(time.time()))

    admin_token = c.login_admin()
    member_token, member_id = c.login_member()

    # =========================================================================
    # 1. FR-020: 协议版本号与同意时间留痕
    # =========================================================================
    res_consent = c.call('POST', '/app-api/member/auth/consent', token=member_token, body={
        'agreementVersion': 'V2.0',
        'privacyVersion': 'V2.0',
        'adultConfirmed': True,
        'consentScene': 'LOGIN',
    })
    c.check('FR-020 记录协议版本号与成年确认成功',
            res_consent.get('code') == 0 and (res_consent.get('data') or {}).get('agreementVersion') == 'V2.0',
            res_consent)

    res_latest = c.call('GET', '/app-api/member/auth/consent/latest', token=member_token)
    c.check('FR-020 查询最新协议同意留痕包含时间与版本',
            res_latest.get('code') == 0 and (res_latest.get('data') or {}).get('consentTime') is not None,
            res_latest)

    # =========================================================================
    # 2. UAT-007 (FR-021 ~ FR-022): 首次不覆盖 / 最近更新 / 未知来源 / 后台查询
    # =========================================================================
    src_a_code = f'uat-src-a-{ts}'
    src_b_code = f'uat-src-b-{ts}'
    res_src_a = c.call('POST', '/admin-api/member/source/create', token=admin_token, body={
        'name': f'UAT渠道A-{ts}', 'code': src_a_code, 'type': 2, 'status': 0, 'sort': 1,
    })
    res_src_b = c.call('POST', '/admin-api/member/source/create', token=admin_token, body={
        'name': f'UAT渠道B-{ts}', 'code': src_b_code, 'type': 3, 'status': 0, 'sort': 2,
    })
    c.check('UAT-007 创建测试来源A与B',
            res_src_a.get('code') == 0 and res_src_b.get('code') == 0,
            (res_src_a, res_src_b))

    # 匿名访客未携带来源 -> UNKNOWN_MISSING（不伪造自然流量）
    visitor_missing = f'v-missing-{ts}'
    res_v_missing = c.call('POST', '/app-api/member/source/visit', body={
        'visitorId': visitor_missing, 'sourceCode': '', 'entryType': 'HOME',
    })
    c.check('UAT-007 无来源访问标记 UNKNOWN_MISSING 且不伪造自然流量',
            res_v_missing.get('code') == 0
            and (res_v_missing.get('data') or {}).get('recognizeStatus') == 'UNKNOWN_MISSING'
            and (res_v_missing.get('data') or {}).get('sourceId') is None,
            res_v_missing)

    # 匿名访客携带无效来源 -> UNKNOWN_INVALID
    res_v_invalid = c.call('POST', '/app-api/member/source/visit', body={
        'visitorId': f'v-invalid-{ts}', 'sourceCode': f'non-exist-{ts}', 'entryType': 'QRCODE',
    })
    c.check('UAT-007 无效来源编码标记 UNKNOWN_INVALID',
            res_v_invalid.get('code') == 0
            and (res_v_invalid.get('data') or {}).get('recognizeStatus') == 'UNKNOWN_INVALID',
            res_v_invalid)

    # 会员从来源A访问，再从来源B访问 -> 首次来源不覆盖，最近来源更新为B
    res_m_a = c.call('POST', '/app-api/member/source/visit', token=member_token, body={
        'visitorId': f'v-m-{ts}', 'sourceCode': src_a_code, 'entryType': 'QRCODE',
    })
    first_code_after_a = (res_m_a.get('data') or {}).get('firstSourceCode')
    res_m_b = c.call('POST', '/app-api/member/source/visit', token=member_token, body={
        'visitorId': f'v-m-{ts}', 'sourceCode': src_b_code, 'entryType': 'SHARE',
    })
    d_b = res_m_b.get('data') or {}
    c.check('UAT-007 首次来源永不覆盖，最近来源更新为最新有效来源B',
            res_m_b.get('code') == 0
            and d_b.get('recognizeStatus') == 'RECOGNIZED'
            and d_b.get('firstSourceCode') == first_code_after_a
            and d_b.get('lastSourceCode') == src_b_code,
            d_b)

    # 后台按最近来源筛选会员
    res_user_page = c.call('GET', '/admin-api/member/user/page', token=admin_token, params={
        'pageNo': 1, 'pageSize': 10, 'lastSourceCode': src_b_code,
    })
    users = ((res_user_page.get('data') or {}).get('list') or [])
    c.check('UAT-007 后台支持按最近来源筛选会员',
            res_user_page.get('code') == 0 and any(u.get('id') == member_id for u in users),
            f'count={len(users)}')

    # =========================================================================
    # 3. UAT-008 (FR-030 ~ FR-032): 字段保护 / 自愿资料 / 第三方同步队列与重试
    # =========================================================================
    res_q = c.call('POST', '/admin-api/member/profile/question/create', token=admin_token, body={
        'title': f'UAT口味偏好-{ts}',
        'type': 1,
        'stage': 1,
        'purpose': '用于了解您的口味偏好，推荐更贴合的酒款',
        'collectEntry': 'PROFILE_PAGE',
        'required': False,
        'allowThirdPartySync': True,
        'thirdPartyFieldKey': f'uat_taste_{ts}',
        'sort': 99,
        'status': 0,
        'options': [
            {'label': '果香清爽', 'sort': 1, 'status': 0},
            {'label': '醇厚陈香', 'sort': 2, 'status': 0},
        ],
    })
    q_id = res_q.get('data')
    c.check('UAT-008 创建带用途说明与第三方同步开关的资料字段',
            res_q.get('code') == 0 and q_id is not None, res_q)

    # 前台获取问卷并提交答案
    res_q_list = c.call('GET', '/app-api/member/profile/questionnaire', token=member_token)
    target_q = next((q for q in ((res_q_list.get('data') or {}).get('questions') or []) if q.get('id') == q_id), None)
    c.check('UAT-008 前台展示用途说明与必填性标识',
            target_q is not None and bool(target_q.get('purpose')) and target_q.get('required') is False,
            target_q)

    opt_id = (target_q.get('options') or [{}])[0].get('id') if target_q else None
    res_submit = c.call('POST', '/app-api/member/profile/submit', token=member_token, body={
        'answers': [{'questionId': q_id, 'optionIds': [opt_id]}]
    })
    c.check('UAT-008 会员保存自愿资料成功（第三方未配置也不阻断保存）',
            res_submit.get('code') == 0, res_submit)

    # 尝试物理删除已有答案的字段 -> 必须被历史兼容保护拦截（1004021001）
    res_del_used = c.call('DELETE', '/admin-api/member/profile/question/delete',
                          token=admin_token, params={'id': q_id})
    c.check('UAT-008 已有会员答案字段禁止物理删除（返回 PROFILE_FIELD_IN_USE_CANNOT_DELETE）',
            res_del_used.get('code') == 1004021001, res_del_used)

    # 尝试更改已有答案字段的题型 -> 同样拦截
    res_bad_update = c.call('PUT', '/admin-api/member/profile/question/update', token=admin_token, body={
        'id': q_id, 'title': f'UAT口味偏好-{ts}', 'type': 2, 'status': 0,
    })
    c.check('UAT-008 已有会员答案字段禁止修改题型破坏历史含义',
            res_bad_update.get('code') == 1004021001, res_bad_update)

    # 安全变更：停用该字段（允许）
    res_disable_q = c.call('PUT', '/admin-api/member/profile/question/update', token=admin_token, body={
        'id': q_id, 'title': f'UAT口味偏好-{ts}', 'type': 1, 'status': 1,
    })
    c.check('UAT-008 允许通过停用方式进行安全变更', res_disable_q.get('code') == 0, res_disable_q)

    # 检查第三方同步日志：默认环境明确标记 EXTERNAL_NOT_CONFIGURED，绝不伪造成功，且支持手工重试
    res_sync_page = c.call('GET', '/admin-api/member/third-party-sync/page', token=admin_token, params={
        'pageNo': 1, 'pageSize': 10, 'userId': member_id,
    })
    sync_list = ((res_sync_page.get('data') or {}).get('list') or [])
    c.check('UAT-008 第三方同步日志如实记录且包含脱敏标识（未伪造成功）',
            res_sync_page.get('code') == 0 and len(sync_list) > 0
            and sync_list[0].get('syncStatus') in ('EXTERNAL_NOT_CONFIGURED', 'RETRYABLE_FAILED', 'SUCCESS')
            and bool(sync_list[0].get('maskedUserKey')),
            sync_list[0] if sync_list else res_sync_page)

    if sync_list and sync_list[0].get('retryable'):
        sync_id = sync_list[0].get('id')
        res_retry = c.call('POST', '/admin-api/member/third-party-sync/retry',
                           token=admin_token, params={'id': sync_id})
        c.check('UAT-008 可重试同步日志支持手工重试并递增重试次数',
                res_retry.get('code') == 0 and (res_retry.get('data') or {}).get('retryCount', 0) >= 1,
                res_retry)

    # =========================================================================
    # 4. UAT-018 (FR-091 ~ FR-092): 商品专属入口直达 / 停用提示 / 目标变更历史 / 统计
    # =========================================================================
    # 查找一个在架 SPU（如无则使用 633 作为占位验证）
    spu_a = 633
    spu_b = 634
    res_spus = c.call('GET', '/app-api/product/spu/page', params={'pageNo': 1, 'pageSize': 5})
    spu_list = ((res_spus.get('data') or {}).get('list') or [])
    if len(spu_list) >= 1:
        spu_a = spu_list[0].get('id', spu_a)
    if len(spu_list) >= 2:
        spu_b = spu_list[1].get('id', spu_b)

    entry_code = f'pe-uat-{ts}'
    res_pe_create = c.call('POST', '/admin-api/member/product-entry/create', token=admin_token, body={
        'name': f'UAT专属商品入口-{ts}',
        'channelCode': entry_code,
        'spuId': spu_a,
        'status': 0,
        'remark': 'UAT-018 初始指向商品A',
    })
    entry_id = res_pe_create.get('data')
    c.check('UAT-018 创建商品专属入口成功',
            res_pe_create.get('code') == 0 and entry_id is not None, res_pe_create)

    # 有效入口解析直达商品 A
    res_resolve_a = c.call('GET', '/app-api/member/product-entry/resolve', params={
        'code': entry_code, 'visitorId': f'pe-v1-{ts}',
    })
    d_ra = res_resolve_a.get('data') or {}
    c.check('UAT-018 有效入口解析直达目标商品 A',
            res_resolve_a.get('code') == 0 and d_ra.get('valid') is True and d_ra.get('spuId') == spu_a,
            d_ra)

    # 目标变更：从商品 A 改为商品 B
    res_pe_update = c.call('PUT', '/admin-api/member/product-entry/update', token=admin_token, body={
        'id': entry_id,
        'name': f'UAT专属商品入口-{ts}',
        'channelCode': entry_code,
        'spuId': spu_b,
        'status': 0,
        'remark': 'UAT-018 目标切换至商品B',
    })
    c.check('UAT-018 修改目标商品为 B 成功', res_pe_update.get('code') == 0, res_pe_update)

    res_resolve_b = c.call('GET', '/app-api/member/product-entry/resolve', params={
        'code': entry_code, 'visitorId': f'pe-v2-{ts}',
    })
    d_rb = res_resolve_b.get('data') or {}
    c.check('UAT-018 新访问直达新目标商品 B',
            res_resolve_b.get('code') == 0 and d_rb.get('spuId') == spu_b, d_rb)

    # 停用入口 -> 再次解析返回明确失效状态 DISABLED
    res_pe_disable = c.call('PUT', '/admin-api/member/product-entry/update-status',
                            token=admin_token, params={'id': entry_id, 'status': 1})
    res_resolve_dis = c.call('GET', '/app-api/member/product-entry/resolve', params={
        'code': entry_code, 'visitorId': f'pe-v3-{ts}',
    })
    d_rdis = res_resolve_dis.get('data') or {}
    c.check('UAT-018 停用入口返回明确失效原因 DISABLED',
            res_pe_disable.get('code') == 0
            and res_resolve_dis.get('code') == 0
            and d_rdis.get('valid') is False
            and d_rdis.get('reasonCode') == 'DISABLED',
            d_rdis)

    # 效果统计：包含口径说明、最近更新时间，且 spuBreakdown 保留了商品 A 的历史事实
    res_stats = c.call('GET', '/admin-api/member/product-entry/stats',
                       token=admin_token, params={'entryId': entry_id})
    d_st = res_stats.get('data') or {}
    breakdowns = d_st.get('spuBreakdown') or []
    has_spu_a_fact = any(b.get('spuId') == spu_a and b.get('visitCount', 0) >= 1 for b in breakdowns)
    c.check('UAT-018 入口效果统计返回口径与更新时间并保留原商品 A 历史事实',
            res_stats.get('code') == 0
            and bool(d_st.get('metricDefinition'))
            and d_st.get('lastUpdatedTime') is not None
            and has_spu_a_fact,
            {'summary': d_st.get('list'), 'breakdown': breakdowns})

    c.summary_and_exit('Lane C (Member / Source / CRM Sync / Product Entry) UAT')


if __name__ == '__main__':
    main()
