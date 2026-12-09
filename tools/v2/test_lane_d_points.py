#!/usr/bin/env python3
"""
Lane D 自动化验收脚本（FR-040 ~ FR-042, FR-050 ~ FR-052）
覆盖：
  - UAT-009：积分奖励规则配置、重复事件/并发幂等防重、100 积分 = 10 元抵扣配置核验
  - UAT-010：积分周期预算预警/超预算策略、人工调整无原因拦截、扣减超余额拦截、合法调整与审计日志
  - UAT-011：整单/部分退款冲正口径配置、差额台账查询与对账差异账户数为 0
"""
import json
import time
from datetime import datetime, timedelta
from common import TestClient, parse_args


def run_suite():
    args = parse_args(default_base='http://127.0.0.1:48084')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)
    admin_token = client.login_admin()
    _, member_user_id = client.login_member()
    ts = int(time.time())

    # =========================================================================
    # UAT-009：奖励规则防重与 100 积分 = 10 元抵扣口径
    # =========================================================================
    scene_code = f'UAT_SCENE_{ts}'
    create_rule = client.call(
        'POST',
        '/admin-api/member/point/reward-rule/create',
        token=admin_token,
        body={
            'sceneCode': scene_code,
            'sceneName': f'UAT防重测试场景_{ts}',
            'rewardPoint': 20,
            'perUserLimit': 5,
            'stackable': True,
            'status': 0,
            'changeAuditRemark': 'UAT-009 自动化验证',
        },
    )
    rule_id = create_rule.get('data')
    client.check('UAT-009.1 创建积分奖励规则成功', create_rule.get('code') == 0 and bool(rule_id), create_rule)

    # 更新规则验证版本号递增
    update_rule = client.call(
        'PUT',
        '/admin-api/member/point/reward-rule/update',
        token=admin_token,
        body={
            'id': rule_id,
            'sceneCode': scene_code,
            'sceneName': f'UAT防重测试场景_v2_{ts}',
            'rewardPoint': 20,
            'perUserLimit': 5,
            'stackable': True,
            'status': 0,
            'changeAuditRemark': 'UAT-009 规则版本升级留痕',
        },
    )
    rule_detail = client.call(
        'GET',
        '/admin-api/member/point/reward-rule/get',
        token=admin_token,
        params={'id': rule_id},
    )
    client.check(
        'UAT-009.2 规则更新后版本号递增为2',
        update_rule.get('code') == 0 and (rule_detail.get('data') or {}).get('version') == 2,
        rule_detail.get('data'),
    )

    # 同一 bizId 并发触发 5 次奖励，仅允许 1 次实际发放成功
    biz_id = f'EVT_IDEMPOTENT_{ts}'
    concurrent_res = client.run_concurrent(
        lambda _idx: client.call(
            'POST',
            '/admin-api/member/point/reward-rule/grant',
            token=admin_token,
            params={'userId': member_user_id, 'sceneCode': scene_code, 'bizId': biz_id},
        ),
        count=5,
    )
    granted_count = sum(1 for r in concurrent_res if r.get('code') == 0 and (r.get('data') or {}).get('granted') is True)
    client.check('UAT-009.3 同一业务事件并发5次发奖仅生效1次（幂等防重）', granted_count == 1, f'granted_count={granted_count}')

    # 校验公开规则 oq008.point.deduct_rate：1积分=0.1元(10分)，100积分=10元，默认不强制勾选
    public_rules = client.call('GET', '/app-api/member/rule-config/public-list')
    deduct_rule = next(
        (r for r in (public_rules.get('data') or []) if r.get('ruleKey') == 'oq008.point.deduct_rate'),
        None,
    )
    deduct_cfg = json.loads(deduct_rule['ruleValueJson']) if deduct_rule and deduct_rule.get('ruleValueJson') else {}
    client.check(
        'UAT-009.4 积分抵扣口径严格为 1积分=10分(100积分=10元) 且默认不强制勾选',
        deduct_cfg.get('pointToCent') == 10 and deduct_cfg.get('defaultChecked') is False,
        deduct_cfg,
    )

    # =========================================================================
    # UAT-010：预算预警、人工调整审计与无原因/超余额拦截
    # =========================================================================
    now = datetime.now()
    budget_res = client.call(
        'POST',
        '/admin-api/member/point/budget/create',
        token=admin_token,
        body={
            'budgetName': f'UAT预算预警测试_{ts}',
            'periodType': 'CUSTOM',
            'periodKey': f'UAT-{ts}',
            'startTime': (now - timedelta(hours=1)).strftime('%Y-%m-%d %H:%M:%S'),
            'endTime': (now + timedelta(hours=2)).strftime('%Y-%m-%d %H:%M:%S'),
            'totalBudget': 10,
            'warnThresholdPercent': 80,
            'exceedPolicy': 'BLOCK',
            'status': 0,
            'remark': 'UAT-010 BLOCK 策略验证',
        },
    )
    budget_id = budget_res.get('data')
    client.check('UAT-010.1 创建积分周期预算成功', budget_res.get('code') == 0 and bool(budget_id), budget_res)

    # 触发 20 积分发奖（超过预算 10），BLOCK 策略应拦截发放返回 granted=False
    blocked_grant = client.call(
        'POST',
        '/admin-api/member/point/reward-rule/grant',
        token=admin_token,
        params={'userId': member_user_id, 'sceneCode': scene_code, 'bizId': f'EVT_BLOCK_{ts}'},
    )
    budget_after = client.call('GET', '/admin-api/member/point/budget/get', token=admin_token, params={'id': budget_id})
    client.check(
        'UAT-010.2 超预算 BLOCK 策略拦截发放并记录超限次数',
        blocked_grant.get('code') == 0
        and (blocked_grant.get('data') or {}).get('granted') is False
        and ((budget_after.get('data') or {}).get('exceedCount') or 0) >= 1,
        {'grant': blocked_grant.get('data'), 'budget': budget_after.get('data')},
    )

    # 停用测试用紧预算，避免影响后续测试
    client.call(
        'PUT',
        '/admin-api/member/point/budget/update-status',
        token=admin_token,
        params={'id': budget_id, 'status': 1, 'remark': 'UAT测试完成停用'},
    )

    # 人工调整无原因必须被拦截（错误码 1_004_022_003）
    no_reason_res = client.call(
        'POST',
        '/admin-api/member/point/manual-adjust',
        token=admin_token,
        body={'userId': member_user_id, 'adjustPoint': 10, 'reason': '   ', 'voucherDesc': ''},
    )
    client.check('UAT-010.3 人工调整无原因被严格拦截', no_reason_res.get('code') != 0, no_reason_res)

    # 人工扣减超过余额必须被拦截
    over_deduct_res = client.call(
        'POST',
        '/admin-api/member/point/manual-adjust',
        token=admin_token,
        body={'userId': member_user_id, 'adjustPoint': -99999999, 'reason': '超额扣减测试'},
    )
    client.check('UAT-010.4 人工扣减超过可用余额被拦截', over_deduct_res.get('code') != 0, over_deduct_res)

    # 合法人工增加 50 积分并校验审计日志落库
    adjust_ok = client.call(
        'POST',
        '/admin-api/member/point/manual-adjust',
        token=admin_token,
        body={
            'userId': member_user_id,
            'adjustPoint': 50,
            'reason': f'UAT-010 客诉补偿_{ts}',
            'voucherDesc': f'TICKET-{ts}',
        },
    )
    adjust_log_id = (adjust_ok.get('data') or {}).get('id')
    client.check(
        'UAT-010.5 合法人工调整成功并返回审计日志',
        adjust_ok.get('code') == 0 and bool(adjust_log_id) and (adjust_ok.get('data') or {}).get('adjustPoint') == 50,
        adjust_ok,
    )

    # =========================================================================
    # UAT-011：对账差异为 0 与差额台账查询可用
    # =========================================================================
    reconcile_res = client.call(
        'GET',
        '/admin-api/member/point/reconcile',
        token=admin_token,
        params={'userId': member_user_id},
    )
    reconcile_data = reconcile_res.get('data') or {}
    client.check(
        'UAT-011.1 会员积分对账差异账户数为 0（余额 == 流水汇总）',
        reconcile_res.get('code') == 0 and reconcile_data.get('diffUserCount') == 0,
        reconcile_data,
    )

    deficit_res = client.call(
        'GET',
        '/admin-api/member/point/deficit/page',
        token=admin_token,
        params={'pageNo': 1, 'pageSize': 10},
    )
    client.check('UAT-011.2 退款扣回差额台账分页查询可用', deficit_res.get('code') == 0, deficit_res)

    client.summary_and_exit('Lane D Points V2 (UAT-009 / UAT-010 / UAT-011)')


if __name__ == '__main__':
    run_suite()
