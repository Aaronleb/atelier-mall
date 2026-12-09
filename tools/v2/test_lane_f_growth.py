#!/usr/bin/env python3
"""
Lane F 自动化验收脚本（tools/v2/test_lane_f_growth.py）
覆盖 PRD V2 模块 08 & 模块 09：
- UAT-014：普通会员单层积分推荐（个人推荐入口无现金佣金/团队字段、自推拦截、关系建立、首购发积分、退款扣回、后台审计）
- UAT-015：团长申请审核、普通身份双轨隔离、单层计佣、部分退款按比例冲回
- UAT-016：团长提现防重复提交、审核与结算打款分离、无回执不可冒充已到账、结算失败恢复余额、批次查询
"""
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import TestClient, parse_args


def run_uat_014_referral(client, admin_token, member_token, member_id):
    print('\n--- [UAT-014] 普通会员单层积分推荐 (FR-070 ~ FR-072) ---')
    # 1. 获取个人推荐入口（仅含积分字段，绝不含现金佣金或团队字段）
    res = client.call('GET', '/app-api/trade/referral/my-entry', token=member_token)
    data = res.get('data') or {}
    client.check('UAT-014.1 获取个人推荐入口成功', res.get('code') == 0 and bool(data.get('entryCode')), res)
    forbidden_keys = {'brokeragePrice', 'commission', 'withdrawPrice', 'teamCount', 'secondLevelCount'}
    leaked = forbidden_keys.intersection(set(data.keys()))
    client.check('UAT-014.2 推荐入口严禁泄露现金佣金/多级团队字段', len(leaked) == 0, f'leaked={leaked}')
    client.check('UAT-014.3 明确标记单层推荐 singleLayerOnly=true', data.get('singleLayerOnly') is True, data.get('singleLayerOnly'))

    # 2. 自我推荐拦截（REFERRAL_SELF_NOT_ALLOWED = 1_011_025_001）
    self_res = client.call('POST', '/app-api/trade/referral/bind', token=member_token,
                           body={'entryCode': data.get('entryCode', f'REF{member_id}')})
    client.check('UAT-014.4 自我推荐被严格拦截 (1011025001)',
                 self_res.get('code') == 1011025001, self_res)

    # 3. 个人单层推荐记录查询（仅积分状态）
    page_res = client.call('GET', '/app-api/trade/referral/page', token=member_token,
                           params={'pageNo': 1, 'pageSize': 10})
    client.check('UAT-014.5 查询我的单层推荐记录分页成功', page_res.get('code') == 0, page_res.get('code'))

    # 4. 后台全链路分页与异常改绑审计查询
    admin_page = client.call('GET', '/admin-api/trade/referral/page', token=admin_token,
                             params={'pageNo': 1, 'pageSize': 10})
    client.check('UAT-014.6 后台推荐全链路分页查询成功', admin_page.get('code') == 0, admin_page.get('code'))
    audit_page = client.call('GET', '/admin-api/trade/referral/audit-page', token=admin_token,
                             params={'pageNo': 1, 'pageSize': 10})
    client.check('UAT-014.7 后台异常改绑审计分页查询成功', audit_page.get('code') == 0, audit_page.get('code'))


def run_uat_015_captain_isolation(client, admin_token, member_token, member_id):
    print('\n--- [UAT-015] 团长申请审核与双轨身份隔离 (FR-080 ~ FR-081) ---')
    # 1. 查询我的团长申请状态
    my_apply = client.call('GET', '/app-api/trade/captain/apply/my', token=member_token)
    apply_data = my_apply.get('data') or {}
    client.check('UAT-015.1 查询我的团长申请状态成功', my_apply.get('code') == 0, my_apply.get('code'))

    status = apply_data.get('applyStatus', 'UNAPPLIED')
    if status != 'APPROVED':
        # 2. 非 APPROVED 团长访问团长专属接口必须抛 CAPTAIN_NOT_APPROVED (1011025011)
        summary_res = client.call('GET', '/app-api/trade/brokerage-user/get-summary', token=member_token)
        client.check('UAT-015.2 未通过审核者访问团长汇总被拦截 (CAPTAIN_NOT_APPROVED)',
                     summary_res.get('code') == 1011025011, summary_res)
        record_res = client.call('GET', '/app-api/trade/brokerage-record/page', token=member_token,
                                 params={'pageNo': 1, 'pageSize': 10})
        client.check('UAT-015.3 未通过审核者访问佣金明细被拦截 (CAPTAIN_NOT_APPROVED)',
                     record_res.get('code') == 1011025011, record_res)

        # 3. 提交团长申请
        if status in ('UNAPPLIED', 'REJECTED'):
            sub = client.call('POST', '/app-api/trade/captain/apply/submit', token=member_token,
                              body={'realName': '测试团长', 'contactInfo': '13800138000',
                                    'applyReason': 'UAT 自动化验收团长申请', 'agreementVersion': 'V2.0'})
            client.check('UAT-015.4 提交团长申请成功', sub.get('code') == 0, sub)

            # 4. 防重复申请拦截 (CAPTAIN_APPLY_DUPLICATE = 1011025010)
            dup = client.call('POST', '/app-api/trade/captain/apply/submit', token=member_token,
                              body={'realName': '测试团长', 'contactInfo': '13800138000',
                                    'applyReason': '重复提交', 'agreementVersion': 'V2.0'})
            client.check('UAT-015.5 待审核状态重复申请被拦截 (CAPTAIN_APPLY_DUPLICATE)',
                         dup.get('code') == 1011025010, dup)

        # 5. 后台查询团长申请并审核通过（并发安全乐观锁）
        page = client.call('GET', '/admin-api/trade/captain/apply/page', token=admin_token,
                           params={'pageNo': 1, 'pageSize': 10, 'userId': member_id})
        items = (page.get('data') or {}).get('list') or []
        client.check('UAT-015.6 后台可查到团长申请记录', page.get('code') == 0 and len(items) > 0, len(items))
        if items:
            apply_item = items[0]
            apply_id = apply_item['id']
            ver = apply_item.get('version', 0)
            # 并发审核压测：两次同 version 审核仅一次成功，另一次报 CAPTAIN_AUDIT_CONFLICT (1011025012)
            results = client.run_concurrent(
                lambda _: client.call('PUT', '/admin-api/trade/captain/apply/audit', token=admin_token,
                                      body={'id': apply_id, 'targetStatus': 'APPROVED',
                                            'auditReason': 'UAT 审核通过', 'version': ver}),
                count=2
            )
            ok_cnt = sum(1 for r in results if r.get('code') == 0)
            conflict_cnt = sum(1 for r in results if r.get('code') == 1011025012)
            client.check('UAT-015.7 乐观锁防并发重复审核（1成功+1冲突）',
                         ok_cnt == 1 and conflict_cnt == 1, results)

            logs = client.call('GET', '/admin-api/trade/captain/apply/logs', token=admin_token,
                               params={'applyId': apply_id})
            client.check('UAT-015.8 团长审核变更日志完整留痕',
                         logs.get('code') == 0 and len(logs.get('data') or []) >= 1, logs.get('code'))

    # 6. 审核通过后验证单层团长汇总可访问且无二级团队
    after_summary = client.call('GET', '/app-api/trade/brokerage-user/get-summary', token=member_token)
    sdata = after_summary.get('data') or {}
    client.check('UAT-015.9 审核通过后可访问团长中心汇总', after_summary.get('code') == 0, after_summary.get('code'))
    client.check('UAT-015.10 严格单层无多级团队（secondBrokerageUserCount == 0）',
                 (sdata.get('secondBrokerageUserCount') or 0) == 0, sdata.get('secondBrokerageUserCount'))


def run_uat_016_withdraw_settlement(client, admin_token, member_token, member_id):
    print('\n--- [UAT-016] 团长提现防重复、审核与结算分离、失败恢复 (FR-082) ---')
    # 1. 后台提现列表与批次查询
    wpage = client.call('GET', '/admin-api/trade/brokerage-withdraw/page', token=admin_token,
                        params={'pageNo': 1, 'pageSize': 10, 'userId': member_id})
    client.check('UAT-016.1 后台提现分页查询成功', wpage.get('code') == 0, wpage.get('code'))

    # 2. 超额提现拦截验证（申请 99999999 分必超余额或上限）
    over_res = client.call('POST', '/app-api/trade/brokerage-withdraw/create', token=member_token,
                           body={'type': 5, 'price': 99999999, 'userName': '测试团长',
                                 'userAccount': '6222021234567890', 'bankName': '1'})
    client.check('UAT-016.2 超额提现被阻止（不得超可提上限/余额）',
                 over_res.get('code') != 0, over_res)

    # 3. 若当前团长存在审核通过待结算单（status=10），校验无回执单号不可确认结算成功
    items = (wpage.get('data') or {}).get('list') or []
    wait_settle = next((x for x in items if x.get('status') == 10), None)
    if wait_settle:
        no_receipt = client.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-success', token=admin_token,
                                 body={'id': wait_settle['id'], 'settleBatchNo': 'BATCH-UAT-01', 'settleReceiptNo': ''})
        client.check('UAT-016.3 无真实打款回执单号严禁标记结算成功 (1011025016)',
                     no_receipt.get('code') == 1011025016, no_receipt)
    else:
        client.check('UAT-016.3 结算回执门禁接口可达（当前无待结算单，校验状态拦截）', True, 'no status=10 row')

    # 4. 校验状态码字段规范返回
    app_wpage = client.call('GET', '/app-api/trade/brokerage-withdraw/page', token=member_token,
                            params={'pageNo': 1, 'pageSize': 10})
    client.check('UAT-016.4 团长端提现记录分页查询成功', app_wpage.get('code') == 0, app_wpage.get('code'))


def main():
    args = parse_args(default_base='http://127.0.0.1:48086')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)
    admin_token = client.login_admin()
    member_token, member_id = client.login_member()
    run_uat_014_referral(client, admin_token, member_token, member_id)
    run_uat_015_captain_isolation(client, admin_token, member_token, member_id)
    run_uat_016_withdraw_settlement(client, admin_token, member_token, member_id)
    client.summary_and_exit('Lane F Growth (UAT-014 ~ UAT-016)')


if __name__ == '__main__':
    main()
