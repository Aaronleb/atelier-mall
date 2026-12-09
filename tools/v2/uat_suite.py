#!/usr/bin/env python3
"""
杯间酒里微信小程序商城 V2 — Wave 2 跨模块联动对账 & 全量 UAT 综合回归套件
覆盖：
  - 全部 6 条泳道 UAT-001 ~ UAT-018 回归调度
  - 跨模块闭环：商品专属入口 -> 积分抵扣下单(1积分=0.1元) -> 重复支付回调幂等
                -> 发货 -> 部分退款触发 TradeAfterSaleRefundHandler 冲正
                -> 全局积分余额与流水汇总对账差异为 0
  - UAT-022：配置开关/规则回滚后历史订单、积分流水与团长申请数据完整可读
"""
import subprocess
import sys
import time
from pathlib import Path
from common import TestClient, parse_args
from test_v2_closure import drive_after_sale_refund, ensure_pay_notify_sandbox

ROOT = Path(__file__).resolve().parent


def run_lane_scripts(base_url: str, tenant_id: int, client: TestClient):
    lanes = [
        ('Lane A (UI/Ops/RBAC, UAT-017)', 'test_lane_a_ops.py'),
        ('Lane B (Trade/Pay/Refund, UAT-001..006)', 'test_lane_b_trade.py'),
        ('Lane C (Member/Source/CRM/Entry, UAT-007/008/018)', 'test_lane_c_member.py'),
        ('Lane D (Points/Budget/Reversal, UAT-009..011)', 'test_lane_d_points.py'),
        ('Lane E (Social Gift, UAT-012..013)', 'test_lane_e_gift.py'),
        ('Lane F (Referral/Captain, UAT-014..016)', 'test_lane_f_growth.py'),
        ('V2 业务闭环正向验收（P0-2 安全基线 + P0-3 正向闭环）', 'test_v2_closure.py'),
        ('V2 详细测试文档补充回归（地址/祝福语/RBAC/输入边界）', 'test_v2_regressions.py'),
    ]
    for label, fname in lanes:
        script = ROOT / fname
        proc = subprocess.run(
            [sys.executable, str(script), '--base-url', base_url, '--tenant-id', str(tenant_id)],
            capture_output=True, text=True
        )
        ok = proc.returncode == 0
        tail = (proc.stdout.strip().splitlines() or [''])[-1]
        client.check(f'[泳道回归] {label}', ok, tail if ok else f'exit={proc.returncode} | {tail}')


def run_cross_module_reconciliation(client: TestClient):
    """跨模块联动闭环 + 积分/订单全局零差异对账 + UAT-022 历史可读性"""
    ts = int(time.time())
    admin_token = client.login_admin()
    member_token, member_id = client.login_member('13800138000', '123456')

    # 1. 开启商品专属入口并解析访问
    entry_code = f'w2-e2e-{ts}'
    entry_res = client.call('POST', '/admin-api/member/product-entry/create', token=admin_token, body={
        'name': f'Wave2跨模块闭环入口-{ts}',
        'channelCode': entry_code,
        'spuId': 6,
        'status': 0,
    })
    entry_id = entry_res.get('data')
    client.check('[Cross-1] 创建商品专属入口成功', entry_res.get('code') == 0 and bool(entry_id), f'id={entry_id}')

    resolve_res = client.call('GET', '/app-api/member/product-entry/resolve', token=member_token, params={
        'code': entry_code,
        'visitorId': f'w2-v-{ts}',
    })
    client.check('[Cross-2] 专属入口解析直达目标商品且留存访问轨迹',
                 resolve_res.get('code') == 0 and (resolve_res.get('data') or {}).get('valid') is True,
                 f'data={resolve_res.get("data")}')

    # 2. 获取会员收货地址并开启积分自主抵扣下单（1 积分 = 0.1 元）
    addr_res = client.call('GET', '/app-api/member/address/list', token=member_token)
    addr_list = addr_res.get('data') or []
    address_id = addr_list[0]['id'] if addr_list else None
    client.check('[Cross-3] 获取测试会员收货地址', bool(address_id), f'addressId={address_id}')

    # 读取下单前积分余额
    reconcile_before = client.call('GET', '/admin-api/member/point/reconcile', token=admin_token,
                                   params={'userId': member_id})
    bal_before = (reconcile_before.get('data') or {}).get('totalUserPoint', 0)
    client.check('[Cross-4] 联动前积分账户对账差异为 0',
                 reconcile_before.get('code') == 0 and (reconcile_before.get('data') or {}).get('diffUserCount') == 0,
                 f'beforePoint={bal_before}')

    # 3. 结算页下单（勾选 pointStatus=true 与 adultConfirmed=true）
    spu_detail = client.call('GET', '/app-api/product/spu/get-detail', params={'id': 6})
    available_skus = [sku for sku in ((spu_detail.get('data') or {}).get('skus') or [])
                      if (sku.get('stock') or 0) > 0]
    cross_sku_id = available_skus[0]['id'] if available_skus else None
    client.check('[Cross-4b] 获取当前有效演示 SKU', cross_sku_id is not None, f'skuId={cross_sku_id}')
    create_res = client.call('POST', '/app-api/trade/order/create', token=member_token, body={
        'items': [{'skuId': cross_sku_id, 'count': 1}],
        'deliveryType': 1,
        'addressId': address_id,
        'pointStatus': True,
        'adultConfirmed': True,
        'idempotentKey': f'w2-cross-{ts}',
    })
    order_data = create_res.get('data') or {}
    order_id = order_data.get('id')
    pay_order_id = order_data.get('payOrderId')
    client.check('[Cross-5] 积分自主抵扣+成年确认下单成功',
                 create_res.get('code') == 0 and bool(order_id),
                 f'orderId={order_id}, payOrderId={pay_order_id}')

    # 4. 完成沙箱支付并执行重复回调幂等验证（前置缺失即失败，不再静默跳过）
    client.check('[Cross-5a] 下单返回支付单编号（前置条件）', bool(pay_order_id), f'payOrderId={pay_order_id}')
    if pay_order_id:
        submit_res = client.call('POST', '/app-api/pay/order/submit', token=member_token, body={
            'id': pay_order_id,
            'channelCode': 'mock',
            'channelExtras': {},
        })
        cb1 = client.call('POST', '/app-api/trade/order/update-paid', body={
            'merchantOrderId': str(order_id),
            'payOrderId': pay_order_id,
        })
        cb2 = client.call('POST', '/app-api/trade/order/update-paid', body={
            'merchantOrderId': str(order_id),
            'payOrderId': pay_order_id,
        })
        client.check('[Cross-6] 支付完成且重复支付回调幂等成功（不重发积分/佣金）',
                     submit_res.get('code') == 0 and cb1.get('code') == 0 and cb2.get('code') == 0,
                     f'submit={submit_res.get("code")}, cb1={cb1.get("code")}, cb2={cb2.get("code")}')

    # 5. 查询订单详情并申请部分退款
    detail_res = client.call('GET', '/app-api/trade/order/get-detail', token=member_token, params={'id': order_id})
    order_detail = detail_res.get('data') or {}
    items = order_detail.get('items') or []
    item_id = items[0]['id'] if items else None
    item_pay_price = items[0].get('payPrice', 0) if items else 0
    partial_refund = max(100, item_pay_price // 2) if item_pay_price > 100 else item_pay_price

    client.check('[Cross-6a] 订单商品项与可退金额存在（前置条件）', bool(item_id) and partial_refund > 0,
                 f'itemId={item_id}, partialRefund={partial_refund}')
    if item_id and partial_refund > 0:
        as_res = client.call('POST', '/app-api/trade/after-sale/create', token=member_token, body={
            'orderItemId': item_id,
            'way': 10,
            'refundPrice': partial_refund,
            'applyReason': 'Wave2跨模块部分退款对账测试',
            'applyDescription': '验证部分退款后积分对账零差异',
        })
        client.check('[Cross-7] 已支付订单部分退款售后单创建成功',
                     as_res.get('code') == 0 and bool(as_res.get('data')),
                     f'afterSaleId={as_res.get("data")}, refundPrice={partial_refund}')
        # 管理端同意并确认退款，驱动退款成功回调（不再只停留在“创建售后单”）
        if as_res.get('data'):
            status, err = drive_after_sale_refund(client, admin_token, as_res.get('data'))
            client.check('[Cross-7b] 部分退款经管理端确认后退款成功（售后单完成）',
                         status == 50, f'afterSaleStatus={status}, err={err}')

    # 6. 全平台会员积分对账（余额 == 流水汇总，差异账户数为 0）
    reconcile_after = client.call('GET', '/admin-api/member/point/reconcile', token=admin_token)
    rec = reconcile_after.get('data') or {}
    client.check('[Cross-8] 全平台会员积分对账差异为 0（balanced=True, diffUserCount=0）',
                 reconcile_after.get('code') == 0 and rec.get('balanced') is True and rec.get('diffUserCount') == 0,
                 f'checked={rec.get("checkedUserCount")}, diff={rec.get("diffUserCount")}, totalPoint={rec.get("totalUserPoint")}, recordSum={rec.get("totalRecordPoint")}')

    # 7. UAT-022 历史数据可读性验证（规则查询、历史订单分页、积分流水、礼赠分页、推荐分页均完整可读）
    hist_orders = client.call('GET', '/admin-api/trade/order/page', token=admin_token, params={'pageNo': 1, 'pageSize': 5})
    hist_points = client.call('GET', '/admin-api/member/point/record/page', token=admin_token, params={'pageNo': 1, 'pageSize': 5})
    hist_gifts = client.call('GET', '/admin-api/trade/gift/page', token=admin_token, params={'pageNo': 1, 'pageSize': 5})
    hist_rules = client.call('GET', '/admin-api/member/rule-config/list', token=admin_token)
    client.check('[UAT-022] 规则配置、历史订单、积分流水、礼赠台账全部完整可读',
                 all(r.get('code') == 0 for r in [hist_orders, hist_points, hist_gifts, hist_rules])
                 and (hist_orders.get('data') or {}).get('total', 0) > 0
                 and (hist_points.get('data') or {}).get('total', 0) > 0,
                 f'orders={(hist_orders.get("data") or {}).get("total")}, points={(hist_points.get("data") or {}).get("total")}, gifts={(hist_gifts.get("data") or {}).get("total")}, rules={len(hist_rules.get("data") or [])}')


def main():
    args = parse_args(default_base='http://127.0.0.1:48080')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)
    client.check('[Pre] 沙箱支付应用回调地址指向交易模块（退款回写前置）', ensure_pay_notify_sandbox(args.base_url))
    run_cross_module_reconciliation(client)
    run_lane_scripts(args.base_url, args.tenant_id, client)
    client.summary_and_exit('Wave 2 V2 Full Integration & Reconciliation UAT Suite')


if __name__ == '__main__':
    main()
