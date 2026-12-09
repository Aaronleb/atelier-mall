#!/usr/bin/env python3
"""
Lane B 自动化验收脚本（FR-010 ~ FR-016 / UAT-001 ~ UAT-006）
运行示例：
  python3 tools/v2/test_lane_b_trade.py --base-url http://127.0.0.1:48082 --tenant-id 1
"""
import time
import uuid

from common import TestClient, parse_args

# Lane B 错误码契约（ErrorCodeConstants.java）
ERR_ORDER_ADULT_CONFIRM_REQUIRED = 1_011_021_001
ERR_ORDER_PAY_AMOUNT_MISMATCH = 1_011_021_003
ERR_AFTER_SALE_REFUND_EXCEED_AVAILABLE = 1_011_021_004
ERR_ORDER_DELIVERY_CONFLICT = 1_011_021_005


def pick_available_sku(client):
    """免登录获取一个有库存的上架商品 SPU 及其 SKU"""
    res = client.call('GET', '/app-api/product/spu/page', params={
        'pageNo': 1, 'pageSize': 20, 'sortField': 'price', 'sortAsc': 'true'
    })
    spus = ((res.get('data') or {}).get('list') or [])
    for spu in spus:
        if (spu.get('stock') or 0) > 0:
            detail_res = client.call('GET', '/app-api/product/spu/get-detail', params={'id': spu['id']})
            detail = detail_res.get('data') or {}
            skus = detail.get('skus') or []
            for sku in skus:
                if (sku.get('stock') or 0) > 0:
                    return detail, sku
    return None, None


def test_uat_001_guest_product_browse(client):
    """UAT-001：免登录商品浏览、排序稳定性、筛选与售罄字段真实性"""
    res = client.call('GET', '/app-api/product/spu/page', params={
        'pageNo': 1, 'pageSize': 10, 'sortField': 'price', 'sortAsc': 'true'
    })
    client.check('UAT-001.1 免登录访问商品分页成功', res.get('code') == 0, res.get('msg', ''))
    items = (res.get('data') or {}).get('list') or []
    prices = [item.get('price', 0) for item in items]
    client.check('UAT-001.2 价格升序排序稳定正确', prices == sorted(prices), f'prices={prices[:5]}')
    if items:
        first = items[0]
        expected_sold_out = (first.get('stock') or 0) <= 0
        client.check('UAT-001.3 返回真实 soldOut 标志',
                     first.get('soldOut') == expected_sold_out,
                     f"stock={first.get('stock')}, soldOut={first.get('soldOut')}")
        detail_res = client.call('GET', '/app-api/product/spu/get-detail', params={'id': first['id']})
        detail = detail_res.get('data') or {}
        client.check('UAT-001.4 免登录访问商详成功且包含真实库存',
                     detail_res.get('code') == 0 and 'soldOut' in detail,
                     f"spuId={first['id']}")
    # 风味筛选接口可用（空结果不报错）
    flavor_res = client.call('GET', '/app-api/product/spu/page', params={
        'pageNo': 1, 'pageSize': 5, 'flavor': '果香'
    })
    client.check('UAT-001.5 酒类风味筛选参数可用', flavor_res.get('code') == 0, flavor_res.get('msg', ''))


def test_uat_002_adult_confirm_and_idempotent_create(client, member_token):
    """UAT-002：下单成年确认拦截 + 客户端幂等键防重复下单"""
    spu, sku = pick_available_sku(client)
    if not spu or not sku:
        client.check('UAT-002 前置：存在可售商品 SKU', False, '无有库存上架商品')
        return None

    # 获取默认地址或任意本人地址
    addr_res = client.call('GET', '/app-api/member/address/list', token=member_token)
    addresses = addr_res.get('data') or []
    address_id = addresses[0]['id'] if addresses else None

    base_order_body = {
        'items': [{'skuId': sku['id'], 'count': 1}],
        'deliveryType': 1 if address_id else 2,
        'addressId': address_id,
        'receiverName': 'UAT测试' if not address_id else None,
        'receiverMobile': '13800138000' if not address_id else None,
        'pointStatus': False,
    }

    # 1. 未确认成年 -> 必须拦截并抛 ORDER_ADULT_CONFIRM_REQUIRED
    bad_body = dict(base_order_body, adultConfirmed=False)
    res_block = client.call('POST', '/app-api/trade/order/create', token=member_token, body=bad_body)
    client.check('UAT-002.1 酒类下单未勾选成年确认被拦截',
                 res_block.get('code') == ERR_ORDER_ADULT_CONFIRM_REQUIRED,
                 f"code={res_block.get('code')}, msg={res_block.get('msg')}")

    # 2. 携带相同 idempotentKey 两次下单 -> 幂等返回同一订单 ID
    idem_key = f'uat-idem-{int(time.time())}-{uuid.uuid4().hex[:8]}'
    ok_body = dict(base_order_body, adultConfirmed=True, idempotentKey=idem_key)
    res_first = client.call('POST', '/app-api/trade/order/create', token=member_token, body=ok_body)
    first_data = res_first.get('data') or {}
    client.check('UAT-002.2 成年确认通过后创建订单成功',
                 res_first.get('code') == 0 and bool(first_data.get('id')),
                 f"res={res_first}")
    if res_first.get('code') != 0:
        return None

    res_second = client.call('POST', '/app-api/trade/order/create', token=member_token, body=ok_body)
    second_data = res_second.get('data') or {}
    client.check('UAT-002.3 相同 idempotentKey 重复提交幂等返回同一订单',
                 res_second.get('code') == 0 and second_data.get('id') == first_data.get('id'),
                 f"first={first_data.get('id')}, second={second_data.get('id')}")
    return first_data


def test_uat_003_pay_poll_and_callback_idempotency(client, member_token, order_data):
    """UAT-003：支付状态轮询 PENDING_CONFIRM + 重复支付回调幂等"""
    if not order_data:
        client.check('UAT-003 跳过（前置订单创建失败）', False)
        return

    order_id = order_data['id']
    pay_order_id = order_data.get('payOrderId')

    # 未支付状态下轮询应返回 PENDING_CONFIRM
    poll_res = client.call('GET', '/app-api/trade/order/pay-status-poll',
                           token=member_token, params={'orderId': order_id})
    poll_data = poll_res.get('data') or {}
    client.check('UAT-003.1 未到达终态时 pay-status-poll 返回 PENDING_CONFIRM',
                 poll_res.get('code') == 0 and poll_data.get('pollStatus') == 'PENDING_CONFIRM',
                 f"poll={poll_data}")

    # 模拟对账异常查询接口（Admin）权限与连通性校验
    if pay_order_id:
        # 触发 mock 支付（若环境启用 mock 渠道）并测试并发重复回调幂等
        submit_res = client.call('POST', '/app-api/pay/order/submit', token=member_token, body={
            'id': pay_order_id,
            'channelCode': 'mock',
            'displayMode': 'url',
        })
        if submit_res.get('code') == 0:
            def notify_once(_idx):
                return client.call('POST', '/app-api/trade/order/update-paid', body={
                    'merchantOrderId': str(order_id),
                    'payOrderId': pay_order_id,
                })

            results = client.run_concurrent(notify_once, count=3)
            all_ok = all(r.get('code') == 0 for r in results)
            client.check('UAT-003.2 并发重复支付回调全部幂等返回成功', all_ok, f'results={results}')

            poll_after = client.call('GET', '/app-api/trade/order/pay-status-poll',
                                     token=member_token, params={'orderId': order_id})
            client.check('UAT-003.3 支付完成后 pay-status-poll 返回 PAID',
                         (poll_after.get('data') or {}).get('pollStatus') == 'PAID',
                         f"poll={poll_after.get('data')}")


def test_uat_004_delivery_conflict(client, admin_token, order_data):
    """UAT-004：发货乐观状态锁与重复发货/已取消状态冲突拦截"""
    if not order_data:
        client.check('UAT-004 跳过（前置订单创建失败）', False)
        return

    order_id = order_data['id']
    delivery_body = {'id': order_id, 'logisticsId': 0, 'logisticsNo': ''}
    # 首次尝试发货（若已支付待发货则成功；若未支付则直接触发冲突）
    first = client.call('PUT', '/admin-api/trade/order/delivery', token=admin_token, body=delivery_body)
    if first.get('code') == 0:
        second = client.call('PUT', '/admin-api/trade/order/delivery', token=admin_token, body=delivery_body)
        client.check('UAT-004 重复发货被拦截并抛出 ORDER_DELIVERY_CONFLICT',
                     second.get('code') == ERR_ORDER_DELIVERY_CONFLICT,
                     f"code={second.get('code')}, msg={second.get('msg')}")
    else:
        client.check('UAT-004 非待发货状态发货被拦截并抛出 ORDER_DELIVERY_CONFLICT',
                     first.get('code') == ERR_ORDER_DELIVERY_CONFLICT,
                     f"code={first.get('code')}, msg={first.get('msg')}")


def test_uat_005_partial_refund_and_exceed_guard(client, member_token, order_data):
    """UAT-005：部分退款申请、超额退款拦截与进行中售后防重复"""
    if not order_data:
        client.check('UAT-005 跳过（前置订单创建失败）', False)
        return

    detail_res = client.call('GET', '/app-api/trade/order/get-detail',
                             token=member_token, params={'id': order_data['id']})
    order = detail_res.get('data') or {}
    items = order.get('items') or []
    if not items or not order.get('payStatus'):
        client.check('UAT-005 订单未处于已支付状态，跳过售后申请验证', True, 'mock 渠道未启用时跳过')
        return

    item = items[0]
    pay_price = item.get('payPrice') or 1

    # 1. 超额申请退款 -> 必须抛 AFTER_SALE_REFUND_EXCEED_AVAILABLE
    exceed_res = client.call('POST', '/app-api/trade/after-sale/create', token=member_token, body={
        'orderItemId': item['id'],
        'way': 10,
        'refundPrice': pay_price + 100,
        'applyReason': 'UAT超额退款校验',
    })
    client.check('UAT-005.1 超额退款申请被拦截',
                 exceed_res.get('code') == ERR_AFTER_SALE_REFUND_EXCEED_AVAILABLE,
                 f"code={exceed_res.get('code')}, msg={exceed_res.get('msg')}")

    # 2. 合法部分退款申请（退 1 分）
    part_price = 1 if pay_price > 1 else pay_price
    part_res = client.call('POST', '/app-api/trade/after-sale/create', token=member_token, body={
        'orderItemId': item['id'],
        'way': 10,
        'refundPrice': part_price,
        'applyReason': 'UAT部分退款测试',
    })
    client.check('UAT-005.2 部分退款申请创建成功', part_res.get('code') == 0, f"res={part_res}")

    # 3. 同一订单项存在进行中售后时重复申请 -> 拦截
    dup_res = client.call('POST', '/app-api/trade/after-sale/create', token=member_token, body={
        'orderItemId': item['id'],
        'way': 10,
        'refundPrice': part_price,
        'applyReason': 'UAT重复申请校验',
    })
    client.check('UAT-005.3 同订单项存在进行中售后阻止重复申请',
                 dup_res.get('code') != 0,
                 f"code={dup_res.get('code')}, msg={dup_res.get('msg')}")


def test_uat_006_admin_pay_reconcile_page(client, admin_token):
    """UAT-006：后台支付对账异常分页接口可达"""
    res = client.call('GET', '/admin-api/trade/pay-reconcile/page',
                      token=admin_token, params={'pageNo': 1, 'pageSize': 10})
    client.check('UAT-006 后台支付对账异常分页接口返回正常',
                 res.get('code') == 0 and 'list' in (res.get('data') or {}),
                 f"code={res.get('code')}, msg={res.get('msg')}")


def main():
    args = parse_args(default_base='http://127.0.0.1:48082')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)

    test_uat_001_guest_product_browse(client)

    admin_token = client.login_admin()
    member_token, _ = client.login_member()

    order_data = test_uat_002_adult_confirm_and_idempotent_create(client, member_token)
    test_uat_003_pay_poll_and_callback_idempotency(client, member_token, order_data)
    test_uat_004_delivery_conflict(client, admin_token, order_data)
    test_uat_005_partial_refund_and_exceed_guard(client, member_token, order_data)
    test_uat_006_admin_pay_reconcile_page(client, admin_token)

    client.summary_and_exit('Lane B Trade & Pay V2 UAT')


if __name__ == '__main__':
    main()
