#!/usr/bin/env python3
"""
V2 业务闭环正向验收（tools/v2/test_v2_closure.py）— 评估 P0-2 / P0-3

目的：把“只验证接口可达/拦截分支”的回归，升级为“真实资金/积分链路正向闭环”，并验证 P0-2 的规则安全基线：

阶段 0 · 未冻结安全态（oq008 / oq012 / oq015 frozen=0）
  - 推荐首购达标后，不发放推荐积分，关系保持 BOUND_WAIT_FIRST_ORDER（待确认）
  - 积分抵扣不生效（pointPrice=0，应付金额不变）
  - 团长佣金不计提（团长佣金余额不变）

阶段 1 · 沙箱确认冻结（PUT /admin-api/member/rule-config/freeze，留痕 remark，仅测试环境）
  - 推荐：下一笔达标首购 -> 发放 50 积分，重复支付回调不重复发放；整单退款 -> 扣回 50 积分
  - 积分抵扣：pointPrice>0 且 payPrice = totalPrice - pointPrice
  - 团长：单层计佣（10%）；整单退款冲正；提现 approve -> 结算成功（回执）；结算失败回滚余额
  - 全平台积分对账差异为 0

注意：
  - 新客会员通过本地库复制种子会员行生成（注册需要短信验证码，本地沙箱不走短信）；需要 mysql 客户端。
  - 本脚本会把 oq008/oq012/oq015 的冻结状态留在“已冻结（沙箱）”，生产环境禁止运行。
"""
import os
import subprocess
import sys
import time
import uuid

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import TestClient, parse_args

DB_USER = os.environ.get('MALL_DB_USER', 'yudao')
DB_PASSWORD = os.environ.get('MALL_DB_PASSWORD', 'yudao123')
DB_NAME = os.environ.get('MALL_DB_NAME', 'ruoyi-vue-pro')

RULE_REFERRAL = 'oq012.referral.policy'
RULE_CAPTAIN = 'oq015.captain.commission_policy'
RULE_POINT_DEDUCT = 'oq008.point.deduct_rate'
SANDBOX_RULES = [RULE_POINT_DEDUCT, RULE_REFERRAL, RULE_CAPTAIN]
SANDBOX_REMARK = 'UAT 沙箱确认冻结（仅测试环境留痕，非甲方正式签署）'

SKU_ID = 6
ADDRESS_AREA_ID = 110101
REFERRAL_REWARD_POINT = 50  # oq012 rewardPoint
CAPTAIN_RATE_PERCENT = 10   # oq015 commissionRatePercent
OWNER_MOBILE = '13800138000'  # 种子会员 1：已通过审核的团长，兼作推荐人


def db_query(sql):
    env = dict(os.environ, MYSQL_PWD=DB_PASSWORD)
    proc = subprocess.run(['mysql', '-u', DB_USER, '-N', '-B', '-e', sql, DB_NAME],
                          capture_output=True, text=True, env=env)
    if proc.returncode != 0:
        raise RuntimeError(f'mysql failed: {proc.stderr.strip()}')
    return proc.stdout.strip()


def create_fixture_member(tag):
    """复制种子会员 id=2 的行（密码哈希与 123456 一致）生成全新会员，满足“新客”定义。"""
    suffix = f'{int(time.time() * 1000) % 100000000:08d}'
    mobile = '139' + suffix
    db_query(
        "INSERT INTO member_user (mobile, password, nickname, status, point, tenant_id, deleted, creator, updater) "
        f"SELECT '{mobile}', password, 'UAT闭环{tag}', 0, 0, 1, b'0', '1', '1' FROM member_user WHERE id = 2"
    )
    uid = db_query(f"SELECT id FROM member_user WHERE mobile = '{mobile}' AND deleted = b'0' LIMIT 1")
    return int(uid), mobile


def set_frozen(client, admin_token, rule_key, frozen):
    res = client.call('PUT', '/admin-api/member/rule-config/freeze', token=admin_token, params={
        'ruleKey': rule_key,
        'frozen': 'true' if frozen else 'false',
        'remark': SANDBOX_REMARK if frozen else 'UAT 恢复未冻结安全态',
    })
    return res.get('code') == 0


def get_rule_frozen(client, admin_token, rule_key):
    res = client.call('GET', '/admin-api/member/rule-config/get', token=admin_token, params={'ruleKey': rule_key})
    return bool((res.get('data') or {}).get('frozen'))


def create_address(client, token, name):
    res = client.call('POST', '/app-api/member/address/create', token=token, body={
        'name': name, 'mobile': '13800000000', 'areaId': ADDRESS_AREA_ID,
        'detailAddress': 'UAT 闭环测试地址 1 号', 'defaultStatus': True,
    })
    return res.get('data')


def member_point(client, admin_token, uid):
    res = client.call('GET', '/admin-api/member/user/get', token=admin_token, params={'id': uid})
    return int((res.get('data') or {}).get('point') or 0)


def brokerage_price(client, token):
    res = client.call('GET', '/app-api/trade/brokerage-user/get-summary', token=token)
    return int((res.get('data') or {}).get('brokeragePrice') or 0)


def referral_status(client, admin_token, invitee_uid):
    res = client.call('GET', '/admin-api/trade/referral/page', token=admin_token,
                      params={'pageNo': 1, 'pageSize': 10, 'inviteeUserId': invitee_uid})
    items = (res.get('data') or {}).get('list') or []
    return items[0].get('status') if items else None


def create_order(client, token, address_id, point_status, tag):
    res = client.call('POST', '/app-api/trade/order/create', token=token, body={
        'items': [{'skuId': SKU_ID, 'count': 1}],
        'deliveryType': 1,
        'addressId': address_id,
        'pointStatus': point_status,
        'adultConfirmed': True,
        'idempotentKey': f'closure-{tag}-{uuid.uuid4().hex[:12]}',
    })
    data = res.get('data') or {}
    return res, data.get('id'), data.get('payOrderId')


def pay_order(client, token, order_id, pay_order_id):
    submit = client.call('POST', '/app-api/pay/order/submit', token=token, body={
        'id': pay_order_id, 'channelCode': 'mock', 'channelExtras': {},
    })
    cb = client.call('POST', '/app-api/trade/order/update-paid', body={
        'merchantOrderId': str(order_id), 'payOrderId': pay_order_id,
    })
    return submit.get('code') == 0 and cb.get('code') == 0, submit, cb


def get_order_detail(client, token, order_id):
    res = client.call('GET', '/app-api/trade/order/get-detail', token=token, params={'id': order_id})
    return res.get('data') or {}


def trigger_pay_job(client, admin_token, handler_name):
    """手动触发支付模块定时任务（本地 cron 默认停止）：退款同步 / 通知回调，避免依赖分钟级轮询。"""
    page = client.call('GET', '/admin-api/infra/job/page', token=admin_token, params={'pageNo': 1, 'pageSize': 100})
    jobs = (page.get('data') or {}).get('list') or []
    job = next((j for j in jobs if j.get('handlerName') == handler_name), None)
    if not job:
        return False
    return client.call('PUT', '/admin-api/infra/job/trigger', token=admin_token, params={'id': job['id']}).get('code') == 0


def drive_after_sale_refund(client, admin_token, after_sale_id):
    """管理端同意 -> 确认退款 -> 驱动 mock 退款同步与通知回调，返回售后单最终状态（50=完成）。"""
    agree = client.call('PUT', '/admin-api/trade/after-sale/agree', token=admin_token, params={'id': after_sale_id})
    refund = client.call('PUT', '/admin-api/trade/after-sale/refund', token=admin_token, params={'id': after_sale_id})
    if agree.get('code') != 0 or refund.get('code') != 0:
        return None, {'agree': agree, 'refund': refund}
    status = None
    for _ in range(3):  # mock 退款：先同步退款单（payRefundSyncJob），再投递退款通知（payNotifyJob）回交易模块
        trigger_pay_job(client, admin_token, 'payRefundSyncJob')
        trigger_pay_job(client, admin_token, 'payNotifyJob')
        got = client.call('GET', '/admin-api/trade/after-sale/get-detail', token=admin_token, params={'id': after_sale_id})
        status = (got.get('data') or {}).get('status')
        if status == 50:  # AfterSaleStatusEnum.COMPLETE
            break
        time.sleep(2)
    return status, None


def full_refund(client, member_token, admin_token, order_id, tag):
    """整单（唯一商品项）全额仅退款。返回售后单 id 与最终状态。"""
    detail = get_order_detail(client, member_token, order_id)
    item = (detail.get('items') or [{}])[0]
    as_res = client.call('POST', '/app-api/trade/after-sale/create', token=member_token, body={
        'orderItemId': item.get('id'), 'way': 10, 'refundPrice': item.get('payPrice'),
        'applyReason': f'UAT 闭环全额退款 {tag}', 'applyDescription': '验证退款扣回/冲正',
    })
    after_sale_id = as_res.get('data')
    if as_res.get('code') != 0 or not after_sale_id:
        return None, as_res
    status, err = drive_after_sale_refund(client, admin_token, after_sale_id)
    return after_sale_id, (err if err else status)


def ensure_pay_notify_sandbox(base_url):
    """沙箱：pay_app 的订单/退款通知地址必须指向交易模块回调（本地种子默认指向支付模块自身，会导致退款回调失败）。"""
    host = base_url.rstrip('/')
    db_query(
        "UPDATE pay_app SET order_notify_url = '%s/app-api/trade/order/update-paid', "
        "refund_notify_url = '%s/admin-api/trade/after-sale/update-refunded' WHERE app_key = 'mall'" % (host, host)
    )
    row = db_query("SELECT refund_notify_url FROM pay_app WHERE app_key = 'mall' LIMIT 1")
    return row.endswith('/admin-api/trade/after-sale/update-refunded')


def ensure_brokerage_sandbox(client, admin_token):
    """沙箱：开启分销/团长绑定能力（本地默认 brokerageEnabled=false），佣金不冻结（frozenDays=0），允许银行卡提现。"""
    cfg = client.call('GET', '/admin-api/trade/config/get', token=admin_token).get('data') or {}
    cfg['brokerageEnabled'] = True
    cfg['brokerageFrozenDays'] = 0
    cfg['brokerageEnabledCondition'] = 2  # 指定分销：新客不自动获得分销资格，团长隔离
    types = sorted(set((cfg.get('brokerageWithdrawTypes') or []) + [2]))
    cfg['brokerageWithdrawTypes'] = types
    res = client.call('PUT', '/admin-api/trade/config/save', token=admin_token, body=cfg)
    return res.get('code') == 0


def first_address_id(client, token):
    res = client.call('GET', '/app-api/member/address/list', token=token)
    items = res.get('data') or []
    return items[0]['id'] if items else None


def run_closure(client, admin_token):
    ts = int(time.time())
    client.check('CL-0.000 沙箱：支付应用通知地址指向交易模块回调（退款成功可回写售后）',
                 ensure_pay_notify_sandbox(client.base_url))
    owner_token, owner_uid = client.login_member(OWNER_MOBILE, '123456')
    owner_addr = first_address_id(client, owner_token)

    # ---------- 阶段 0：未冻结安全态 ----------
    print('\n--- [阶段 0] 未冻结安全态：推荐 / 抵扣 / 团长佣金 均不得擅自生效 (P0-2) ---')
    client.check('CL-0.00 沙箱：分销/团长绑定能力已开启（brokerageEnabled=true, frozenDays=0）',
                 ensure_brokerage_sandbox(client, admin_token))
    for key in SANDBOX_RULES:
        set_frozen(client, admin_token, key, False)
    client.check('CL-0.0 三条发放类规则已恢复为未冻结安全态',
                 all(not get_rule_frozen(client, admin_token, k) for k in SANDBOX_RULES),
                 [get_rule_frozen(client, admin_token, k) for k in SANDBOX_RULES])

    referrer_entry = client.call('GET', '/app-api/trade/referral/my-entry', token=owner_token)
    entry_code = (referrer_entry.get('data') or {}).get('entryCode')
    client.check('CL-0.1 推荐人获取推荐入口', bool(entry_code), referrer_entry.get('code'))

    invitee_uid, invitee_mobile = create_fixture_member(f'推荐{ts}')
    invitee_token, _ = client.login_member(invitee_mobile, '123456')
    invitee_addr = create_address(client, invitee_token, 'UAT被推荐人')

    bind = client.call('POST', '/app-api/trade/referral/bind', token=invitee_token, body={'entryCode': entry_code})
    client.check('CL-0.2 新客绑定单层推荐关系成功', bind.get('code') == 0, bind)

    owner_points_0 = member_point(client, admin_token, owner_uid)
    res1, order1_id, pay1_id = create_order(client, invitee_token, invitee_addr, False, 'inv-first-pending')
    ok1, _, _ = pay_order(client, invitee_token, order1_id, pay1_id) if order1_id else (False, None, None)
    client.check('CL-0.3 被推荐人首笔有效订单支付成功（未冻结阶段）', bool(order1_id) and ok1,
                 f'orderId={order1_id}')
    client.check('CL-0.4 未冻结：推荐积分不发放（推荐人积分不变）',
                 member_point(client, admin_token, owner_uid) == owner_points_0,
                 f'before={owner_points_0}')
    client.check('CL-0.5 未冻结：推荐关系保持待首购状态（待确认，不伪造已发奖）',
                 referral_status(client, admin_token, invitee_uid) == 'BOUND_WAIT_FIRST_ORDER',
                 referral_status(client, admin_token, invitee_uid))

    res_ded, ded_order_id, _ = create_order(client, owner_token, owner_addr, True, 'owner-deduct-pending')
    ded_detail = get_order_detail(client, owner_token, ded_order_id) if ded_order_id else {}
    client.check('CL-0.6 未冻结：积分抵扣不生效（pointPrice=0）',
                 res_ded.get('code') == 0 and (ded_detail.get('pointPrice') or 0) == 0,
                 f'pointPrice={ded_detail.get("pointPrice")}')

    # 团长佣金：绑定团长后支付，未冻结时不计佣
    bindee_uid, bindee_mobile = create_fixture_member(f'团客{ts}')
    bindee_token, _ = client.login_member(bindee_mobile, '123456')
    bindee_addr = create_address(client, bindee_token, 'UAT团客')
    cap_bind = client.call('PUT', '/app-api/trade/brokerage-user/bind', token=bindee_token,
                           body={'bindUserId': owner_uid})
    client.check('CL-0.7 新客绑定团长成功', cap_bind.get('code') == 0 and cap_bind.get('data') is True, cap_bind)
    commission_0 = brokerage_price(client, owner_token)
    res_b, b_order_id, b_pay_id = create_order(client, bindee_token, bindee_addr, False, 'captain-pending')
    ok_b, _, _ = pay_order(client, bindee_token, b_order_id, b_pay_id) if b_order_id else (False, None, None)
    client.check('CL-0.8 未冻结：团客订单支付成功', bool(b_order_id) and ok_b, f'orderId={b_order_id}')
    client.check('CL-0.9 未冻结：团长佣金不计提（佣金余额不变）',
                 brokerage_price(client, owner_token) == commission_0,
                 f'before={commission_0}')

    # ---------- 阶段 1：沙箱确认冻结后正向闭环 ----------
    print('\n--- [阶段 1] 沙箱确认冻结后：推荐发放/退款扣回、抵扣生效、团长佣金/冲正/提现/结算 ---')
    for key in SANDBOX_RULES:
        client.check(f'CL-1.0 沙箱冻结 {key}', set_frozen(client, admin_token, key, True))

    # 推荐：下一笔达标首购触发发奖（未冻结期间的首笔保持待确认）
    owner_points_1 = member_point(client, admin_token, owner_uid)
    res2, order2_id, pay2_id = create_order(client, invitee_token, invitee_addr, False, 'inv-reward')
    ok2, _, _ = pay_order(client, invitee_token, order2_id, pay2_id) if order2_id else (False, None, None)
    client.check('CL-1.1 冻结后被推荐人达标订单支付成功', bool(order2_id) and ok2, f'orderId={order2_id}')
    client.check('CL-1.2 冻结后推荐人获得单次推荐积分',
                 member_point(client, admin_token, owner_uid) == owner_points_1 + REFERRAL_REWARD_POINT,
                 f'before={owner_points_1}, after={member_point(client, admin_token, owner_uid)}')
    client.check('CL-1.3 推荐关系状态流转为已发奖', referral_status(client, admin_token, invitee_uid) == 'REWARDED',
                 referral_status(client, admin_token, invitee_uid))
    pay_order(client, invitee_token, order2_id, pay2_id)  # 重复支付回调（幂等）
    client.check('CL-1.4 重复支付回调不重复发放推荐积分',
                 member_point(client, admin_token, owner_uid) == owner_points_1 + REFERRAL_REWARD_POINT,
                 member_point(client, admin_token, owner_uid))

    # 积分抵扣：冻结后生效
    res_ded2, ded2_order_id, _ = create_order(client, owner_token, owner_addr, True, 'owner-deduct-live')
    ded2_detail = get_order_detail(client, owner_token, ded2_order_id) if ded2_order_id else {}
    point_price = ded2_detail.get('pointPrice') or 0
    client.check('CL-1.5 冻结后积分抵扣生效（pointPrice>0 且 payPrice=总价-抵扣）',
                 res_ded2.get('code') == 0 and point_price > 0
                 and ded2_detail.get('payPrice') == ded2_detail.get('totalPrice') - point_price,
                 f'totalPrice={ded2_detail.get("totalPrice")}, pointPrice={point_price}, payPrice={ded2_detail.get("payPrice")}')

    # 抵扣探测单取消，释放已占用积分（余额恢复），保证后续推荐扣回的余额口径可验证
    points_before_probe = member_point(client, admin_token, owner_uid)
    cancel_probe = client.call('DELETE', '/app-api/trade/order/cancel', token=owner_token, params={'id': ded2_order_id})
    client.check('CL-1.5b 取消抵扣探测单成功，已占用积分释放（余额回升）',
                 cancel_probe.get('code') == 0 and member_point(client, admin_token, owner_uid) >= points_before_probe + point_price // 10,
                 f'cancel={cancel_probe.get("code")}, before={points_before_probe}, after={member_point(client, admin_token, owner_uid)}')

    # 团长：两笔单层计佣，其中一笔整单退款冲正，余下佣金用于提现
    commission_1 = brokerage_price(client, owner_token)
    pays = []
    for idx in range(2):
        r, oid, pid = create_order(client, bindee_token, bindee_addr, False, f'captain-live-{idx}')
        ok, _, _ = pay_order(client, bindee_token, oid, pid) if oid else (False, None, None)
        pays.append((oid, ok, get_order_detail(client, bindee_token, oid) if oid else {}))
    client.check('CL-1.6 冻结后团客两笔订单支付成功', all(ok for _, ok, _ in pays), [oid for oid, _, _ in pays])
    expected_commission = sum((d.get('payPrice') or 0) * CAPTAIN_RATE_PERCENT // 100 for _, _, d in pays)
    commission_2 = brokerage_price(client, owner_token)
    client.check('CL-1.7 冻结后团长单层计佣 10%（两笔合计，允许分级取整误差 ±2 分）',
                 abs((commission_2 - commission_1) - expected_commission) <= 2,
                 f'delta={commission_2 - commission_1}, expected={expected_commission}')

    refund_order_id = pays[1][0]
    as_id, status = full_refund(client, bindee_token, admin_token, refund_order_id, 'captain')
    client.check('CL-1.8 团客整单退款售后完成（退款回调到达）', status == 50, f'afterSaleId={as_id}, status={status}')
    commission_3 = brokerage_price(client, owner_token)
    refunded_commission = (pays[1][2].get('payPrice') or 0) * CAPTAIN_RATE_PERCENT // 100
    client.check('CL-1.9 整单退款后团长佣金冲正（余额回退该笔佣金）',
                 commission_3 == commission_2 - refunded_commission or abs((commission_2 - commission_3) - refunded_commission) <= 2,
                 f'before={commission_2}, after={commission_3}, reversed={refunded_commission}')

    # 推荐扣回：被推荐人的达标订单整单退款，推荐积分扣回 50
    owner_points_2 = member_point(client, admin_token, owner_uid)
    as_id2, status2 = full_refund(client, invitee_token, admin_token, order2_id, 'referral')
    client.check('CL-1.10 被推荐人达标订单整单退款完成', status2 == 50, f'afterSaleId={as_id2}, status={status2}')
    client.check('CL-1.11 推荐积分随整单退款扣回 50 分',
                 member_point(client, admin_token, owner_uid) == owner_points_2 - REFERRAL_REWARD_POINT,
                 f'before={owner_points_2}, after={member_point(client, admin_token, owner_uid)}')

    # 提现：审核通过 -> 结算成功（需回执）；结算失败回滚余额
    before_withdraw = brokerage_price(client, owner_token)
    w_create = client.call('POST', '/app-api/trade/brokerage-withdraw/create', token=owner_token, body={
        'type': 2, 'price': 100, 'userName': 'UAT团长', 'userAccount': '6222021234567890', 'bankName': '1',
    })
    client.check('CL-1.12 团长提现申请成功（扣减可提余额）', w_create.get('code') == 0, w_create)
    withdraw_id = w_create.get('data')
    approve = client.call('PUT', '/admin-api/trade/brokerage-withdraw/approve', token=admin_token,
                          params={'id': withdraw_id})
    client.check('CL-1.13 提现审核通过', approve.get('code') == 0, approve)
    no_receipt = client.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-success', token=admin_token,
                             body={'id': withdraw_id, 'settleBatchNo': f'BATCH-UAT-{ts}', 'settleReceiptNo': ''})
    client.check('CL-1.14 无回执严禁标记结算成功 (1011025016)', no_receipt.get('code') == 1011025016, no_receipt)
    settled = client.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-success', token=admin_token,
                          body={'id': withdraw_id, 'settleBatchNo': f'BATCH-UAT-{ts}',
                                'settleReceiptNo': f'RCPT-UAT-{ts}'})
    got = client.call('GET', '/admin-api/trade/brokerage-withdraw/get', token=admin_token, params={'id': withdraw_id})
    client.check('CL-1.15 有回执结算成功，提现单状态=提现成功(11)',
                 settled.get('code') == 0 and (got.get('data') or {}).get('status') == 11,
                 (got.get('data') or {}).get('status'))

    # 结算失败回滚
    before_fail = brokerage_price(client, owner_token)
    w2 = client.call('POST', '/app-api/trade/brokerage-withdraw/create', token=owner_token, body={
        'type': 2, 'price': 100, 'userName': 'UAT团长', 'userAccount': '6222021234567890', 'bankName': '1',
    })
    w2_id = w2.get('data')
    client.call('PUT', '/admin-api/trade/brokerage-withdraw/approve', token=admin_token, params={'id': w2_id})
    failed = client.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-fail', token=admin_token, body={
        'id': w2_id, 'settleBatchNo': f'BATCH-UAT-F-{ts}', 'failReason': 'UAT 模拟银行退票', 'restoreBalance': True,
    })
    after_fail = brokerage_price(client, owner_token)
    client.check('CL-1.16 结算失败并回滚余额，可提余额恢复到申请前（before_fail 为申请前余额）',
                 failed.get('code') == 0 and after_fail == before_fail,
                 f'beforeApply={before_fail}, afterFail={after_fail}, withdrawFirstSettled={before_withdraw}')

    # 全平台积分对账零差异
    rec = client.call('GET', '/admin-api/member/point/reconcile', token=admin_token)
    rd = rec.get('data') or {}
    client.check('CL-1.17 全平台积分对账零差异（balanced=True, diffUserCount=0）',
                 rec.get('code') == 0 and rd.get('balanced') is True and rd.get('diffUserCount') == 0,
                 f'checked={rd.get("checkedUserCount")}, diff={rd.get("diffUserCount")}')


def main():
    args = parse_args(default_base='http://127.0.0.1:48080')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)
    admin_token = client.login_admin()
    spu_detail = client.call('GET', '/app-api/product/spu/get-detail', params={'id': 6})
    available_skus = [sku for sku in ((spu_detail.get('data') or {}).get('skus') or [])
                      if (sku.get('stock') or 0) > 0]
    if not available_skus:
        raise RuntimeError('V2 closure UAT requires an in-stock SKU for demo SPU 6')
    globals()['SKU_ID'] = available_skus[0]['id']
    run_closure(client, admin_token)
    client.summary_and_exit('V2 Business Closure (P0-2 safe baseline + P0-3 positive closure)')


if __name__ == '__main__':
    main()
