#!/usr/bin/env python3
"""
Lane E 社交送礼 V2 自动化验收脚本（FR-060 ~ FR-063）
覆盖：
  - UAT-012：未支付不可分享/领取、支付后分享、隐私隔离（showPriceToReceiver=false）、
             收礼人领取、第三人越权拦截（GIFT_NO_VIEW_PERMISSION）、送礼人/收礼人双方视角差异
  - UAT-013：领取与超时并发竞争终态唯一（绝不既发货又全额退款）、后台双维度查询、
             OQ-011 未冻结时 point_grant_status=PENDING_CONFIRM 不擅发积分、
             OQ-011 冻结后按 pointOwner 幂等发分与退款冲正扣回一次
"""
import sys
import os

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import TestClient, parse_args  # noqa: E402

# Lane E 错误码段（dev-contracts.md 冻结）
ERR_GIFT_ORDER_NOT_PAID = 1011024001
ERR_GIFT_ALREADY_CLAIMED = 1011024002
ERR_GIFT_EXPIRED_OR_CANCELED = 1011024003
ERR_GIFT_NO_VIEW_PERMISSION = 1011024004
ERR_GIFT_CONCURRENT_CONFLICT = 1011024005


def create_gift_order(client, member_token, sku_id, adult_confirmed=True, gift_message='杯间酒里，赠予知己'):
    """创建一笔礼赠订单，返回 (order_id, pay_order_id)"""
    body = {
        'items': [{'skuId': sku_id, 'count': 1}],
        'deliveryType': 1,
        'pointStatus': False,
        'adultConfirmed': adult_confirmed,
        'giftFlag': True,
        'giftMessage': gift_message,
    }
    res = client.call('POST', '/app-api/trade/order/create', token=member_token, body=body)
    data = res.get('data') or {}
    return res, data.get('id'), data.get('payOrderId')


def pay_order_mock(client, member_token, pay_order_id, order_id=None):
    """通过 mock 支付渠道完成支付，并触发交易订单支付通知"""
    res = client.call('POST', '/app-api/pay/order/submit', token=member_token, body={
        'id': pay_order_id,
        'channelCode': 'mock',
        'channelExtras': {},
    })
    if res.get('code') == 0 and order_id is not None:
        client.call('POST', '/app-api/trade/order/update-paid', body={
            'merchantOrderId': str(order_id),
            'payOrderId': pay_order_id,
        })
    return res


def pick_sku_id(client, admin_token):
    """动态获取一个可用 SKU ID"""
    res = client.call('GET', '/admin-api/product/spu/page', token=admin_token,
                      params={'pageNo': 1, 'pageSize': 5, 'tabType': 0})
    spus = (res.get('data') or {}).get('list') or []
    for spu in spus:
        detail = client.call('GET', '/admin-api/product/spu/get-detail', token=admin_token,
                             params={'id': spu['id']})
        skus = (detail.get('data') or {}).get('skus') or []
        for sku in skus:
            if (sku.get('stock') or 0) > 5:
                return sku['id']
    return None


def main():
    args = parse_args(default_base='http://127.0.0.1:48085')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)

    admin_token = client.login_admin()
    payer_token, payer_id = client.login_member('13800138000', '123456')
    receiver_token, receiver_id = client.login_member('13800138001', '123456')
    outsider_token, outsider_id = client.login_member('13800138002', '123456')

    sku_id = pick_sku_id(client, admin_token)
    if not client.check('环境准备：找到可用商品 SKU', sku_id is not None, f'sku_id={sku_id}'):
        client.summary_and_exit('Lane E Social Gift V2')

    # =========================================================================
    # UAT-012：未支付不可分享/领取 + 支付后分享 + 隐私隔离 + 第三人越权拦截 + 双方视图
    # =========================================================================
    create_res, order_id_1, pay_order_id_1 = create_gift_order(client, payer_token, sku_id)
    client.check('UAT-012.1 创建礼赠订单（未支付）', create_res.get('code') == 0 and order_id_1,
                 f'order_id={order_id_1}, resp={create_res}')

    share_unpaid = client.call('GET', '/app-api/trade/gift/share', token=payer_token,
                               params={'orderId': order_id_1})
    share_unpaid_data = share_unpaid.get('data') or {}
    client.check('UAT-012.2 未支付订单不可分享（shareable=false 且不泄露 token）',
                 share_unpaid.get('code') == 0 and share_unpaid_data.get('shareable') is False
                 and not share_unpaid_data.get('token'),
                 f'data={share_unpaid_data}')

    # 支付该礼赠订单
    pay_res = pay_order_mock(client, payer_token, pay_order_id_1, order_id_1)
    client.check('UAT-012.3 完成礼赠订单支付', pay_res.get('code') == 0, f'pay_res={pay_res}')

    share_paid = client.call('GET', '/app-api/trade/gift/share', token=payer_token,
                             params={'orderId': order_id_1})
    share_paid_data = share_paid.get('data') or {}
    gift_token_1 = share_paid_data.get('token')
    client.check('UAT-012.4 支付后可获取单笔唯一分享令牌',
                 share_paid.get('code') == 0 and share_paid_data.get('shareable') is True and bool(gift_token_1),
                 f'token={gift_token_1}, status={share_paid_data.get("giftStatus")}')

    # 收礼人免登录查看礼物页：校验隐私隔离（不展示价格，无送礼人其他订单/积分）
    gift_info = client.call('GET', '/app-api/trade/gift/get', params={'token': gift_token_1})
    gift_info_data = gift_info.get('data') or {}
    client.check('UAT-012.5 收礼页隐私隔离（默认不展示价格且有成年提示）',
                 gift_info.get('code') == 0 and gift_info_data.get('showPrice') is False
                 and gift_info_data.get('payPrice') is None
                 and gift_info_data.get('requireAdultTip') is True
                 and gift_info_data.get('claimable') is True,
                 f'data={gift_info_data}')

    # 收礼人登录领取
    claim_body = {
        'token': gift_token_1,
        'receiverName': '收礼好友张三',
        'receiverMobile': '13800138001',
        'receiverAreaId': 110101,
        'receiverDetailAddress': '北京市东城区杯间酒里测试路88号',
    }
    claim_res = client.call('POST', '/app-api/trade/gift/claim', token=receiver_token, body=claim_body)
    client.check('UAT-012.6 收礼人成功领取礼赠', claim_res.get('code') == 0, f'resp={claim_res}')

    # 重复领取拦截
    dup_claim = client.call('POST', '/app-api/trade/gift/claim', token=receiver_token, body=claim_body)
    client.check('UAT-012.7 重复领取返回 GIFT_ALREADY_CLAIMED',
                 dup_claim.get('code') == ERR_GIFT_ALREADY_CLAIMED, f'resp={dup_claim}')

    # 第三人越权拦截
    outsider_view = client.call('GET', '/app-api/trade/gift/detail-by-role', token=outsider_token,
                                params={'orderId': order_id_1})
    client.check('UAT-012.8 无关第三人访问 detail-by-role 被拦截（GIFT_NO_VIEW_PERMISSION）',
                 outsider_view.get('code') == ERR_GIFT_NO_VIEW_PERMISSION, f'resp={outsider_view}')

    # 送礼人视角 vs 收礼人视角隔离验证
    payer_view = client.call('GET', '/app-api/trade/gift/detail-by-role', token=payer_token,
                             params={'orderId': order_id_1})
    payer_data = payer_view.get('data') or {}
    client.check('UAT-012.9 送礼人视角（PAYER）脱敏收礼人手机号与详细地址',
                 payer_view.get('code') == 0 and payer_data.get('viewRole') == 'PAYER'
                 and '****' in str(payer_data.get('receiverMobile') or '')
                 and '****' in str(payer_data.get('receiverDetailAddress') or ''),
                 f'mobile={payer_data.get("receiverMobile")}, addr={payer_data.get("receiverDetailAddress")}')

    receiver_view = client.call('GET', '/app-api/trade/gift/detail-by-role', token=receiver_token,
                                params={'token': gift_token_1})
    receiver_data = receiver_view.get('data') or {}
    client.check('UAT-012.10 收礼人视角（RECEIVER）可见本人完整地址且隔离价格与送礼人隐私',
                 receiver_view.get('code') == 0 and receiver_data.get('viewRole') == 'RECEIVER'
                 and receiver_data.get('receiverMobile') == '13800138001'
                 and receiver_data.get('payPrice') is None,
                 f'viewRole={receiver_data.get("viewRole")}, payPrice={receiver_data.get("payPrice")}')

    # 后台双维度查询验证（按送礼人 / 收礼人）
    admin_by_payer = client.call('GET', '/admin-api/trade/gift/page', token=admin_token,
                                 params={'pageNo': 1, 'pageSize': 10, 'payerUserId': payer_id, 'orderId': order_id_1})
    admin_by_receiver = client.call('GET', '/admin-api/trade/gift/page', token=admin_token,
                                    params={'pageNo': 1, 'pageSize': 10, 'receiverUserId': receiver_id, 'orderId': order_id_1})
    payer_rows = (admin_by_payer.get('data') or {}).get('list') or []
    receiver_rows = (admin_by_receiver.get('data') or {}).get('list') or []
    client.check('UAT-012.11 后台支持按送礼人与收礼人双维度查到同一礼赠订单',
                 len(payer_rows) == 1 and len(receiver_rows) == 1
                 and payer_rows[0].get('payerUserId') == payer_id
                 and receiver_rows[0].get('receiverUserId') == receiver_id,
                 f'payer_hits={len(payer_rows)}, receiver_hits={len(receiver_rows)}')

    # =========================================================================
    # UAT-013：规则未冻结不擅发积分 + 领取与超时并发竞争终态唯一 + 冻结后发/退冲正
    # =========================================================================
    # 1. 检查 OQ-011 未冻结时，上面那笔订单的 point_grant_status 应为 PENDING_CONFIRM
    client.check('UAT-013.1 OQ-011 未冻结时礼赠积分标记为 PENDING_CONFIRM（不擅自发放）',
                 payer_rows and payer_rows[0].get('pointGrantStatus') == 'PENDING_CONFIRM',
                 f'pointGrantStatus={payer_rows[0].get("pointGrantStatus") if payer_rows else None}')

    # 2. 创建第二笔已支付礼赠订单，进行「收礼领取 vs 手工超时」并发竞争压测
    _, order_id_2, pay_order_id_2 = create_gift_order(client, payer_token, sku_id, gift_message='并发终态唯一测试')
    pay_order_mock(client, payer_token, pay_order_id_2, order_id_2)
    share_2 = client.call('GET', '/app-api/trade/gift/share', token=payer_token, params={'orderId': order_id_2})
    token_2 = (share_2.get('data') or {}).get('token')

    def race_worker(idx):
        if idx % 2 == 0:
            return ('CLAIM', client.call('POST', '/app-api/trade/gift/claim', token=receiver_token, body={
                'token': token_2,
                'receiverName': '并发测试收礼人',
                'receiverMobile': '13800138001',
                'receiverAreaId': 110101,
                'receiverDetailAddress': '北京市朝阳区并发测试路1号',
            }))
        return ('TIMEOUT', client.call('POST', '/admin-api/trade/gift/manual-timeout', token=admin_token, body={
            'orderId': order_id_2,
            'reason': 'UAT-013 并发竞争测试超时处理',
        }))

    race_results = client.run_concurrent(race_worker, count=6)
    claim_wins = sum(1 for kind, r in race_results if kind == 'CLAIM' and r.get('code') == 0)
    timeout_wins = sum(1 for kind, r in race_results if kind == 'TIMEOUT' and r.get('code') == 0 and r.get('data') is True)

    # 查最终状态，必须严格只有一个胜出者（claim_wins + timeout_wins == 1）
    final_page = client.call('GET', '/admin-api/trade/gift/page', token=admin_token,
                             params={'pageNo': 1, 'pageSize': 10, 'orderId': order_id_2})
    final_rows = (final_page.get('data') or {}).get('list') or []
    final_status = final_rows[0].get('giftStatus') if final_rows else None
    client.check('UAT-013.2 领取与超时并发竞争严格互斥（仅有一个终态胜出）',
                 (claim_wins + timeout_wins) == 1 and final_status in ('CLAIMED', 'EXPIRED', 'REFUNDED'),
                 f'claim_wins={claim_wins}, timeout_wins={timeout_wins}, final_status={final_status}')

    # 3. 冻结 OQ-011 规则（pointOwner=PAYER, rewardPoint=20）后验证发分与取消/退款冲正扣回一次
    orig_rule = (client.call('GET', '/admin-api/member/rule-config/get', token=admin_token,
                             params={'ruleKey': 'oq011.gift.policy'}).get('data') or {})
    try:
        client.call('POST', '/admin-api/member/rule-config/save', token=admin_token, body={
            'ruleKey': 'oq011.gift.policy',
            'oqCode': 'OQ-011',
            'moduleName': 'gift',
            'ruleName': '社交送礼有效期、价格展示与积分归属',
            'ruleValueJson': '{"expireHours":72,"autoRefundOnExpire":true,"showPriceToReceiver":false,"pointOwner":"PAYER","rewardPoint":20,"requireAdultTip":true}',
            'frozen': True,
            'publicVisible': True,
            'remark': 'UAT-013 临时冻结验证发分与冲正',
        })
        _, order_id_3, pay_order_id_3 = create_gift_order(client, payer_token, sku_id, gift_message='冻结发分与退款冲正测试')
        pay_order_mock(client, payer_token, pay_order_id_3, order_id_3)

        granted_page = client.call('GET', '/admin-api/trade/gift/page', token=admin_token,
                                   params={'pageNo': 1, 'pageSize': 10, 'orderId': order_id_3})
        granted_rows = (granted_page.get('data') or {}).get('list') or []
        client.check('UAT-013.3 规则冻结且 pointOwner=PAYER 后自动幂等发放礼赠积分',
                     granted_rows and granted_rows[0].get('pointGrantStatus') == 'GRANTED'
                     and (granted_rows[0].get('pointPayerGranted') or 0) == 20,
                     f'row={granted_rows[0] if granted_rows else None}')

        # 触发手工超时退款，验证积分被幂等扣回（REVERSED）
        cancel_res = client.call('POST', '/admin-api/trade/gift/manual-timeout', token=admin_token, body={
            'orderId': order_id_3,
            'reason': 'UAT-013 验证礼赠超时退款扣回已发积分',
        })
        reversed_page = client.call('GET', '/admin-api/trade/gift/page', token=admin_token,
                                    params={'pageNo': 1, 'pageSize': 10, 'orderId': order_id_3})
        reversed_rows = (reversed_page.get('data') or {}).get('list') or []
        client.check('UAT-013.4 礼赠超时/退款后已发积分自动扣回（REVERSED）',
                     cancel_res.get('code') == 0 and reversed_rows
                     and reversed_rows[0].get('pointGrantStatus') == 'REVERSED',
                     f'pointGrantStatus={reversed_rows[0].get("pointGrantStatus") if reversed_rows else None}')
    finally:
        # 恢复 OQ-011 默认未冻结安全态
        if orig_rule.get('ruleKey'):
            client.call('POST', '/admin-api/member/rule-config/save', token=admin_token, body={
                'ruleKey': 'oq011.gift.policy',
                'oqCode': orig_rule.get('oqCode', 'OQ-011'),
                'moduleName': orig_rule.get('moduleName', 'gift'),
                'ruleName': orig_rule.get('ruleName', '社交送礼有效期、价格展示与积分归属'),
                'ruleValueJson': orig_rule.get('ruleValueJson', '{"expireHours":72,"autoRefundOnExpire":true,"showPriceToReceiver":false,"pointOwner":"PENDING_CONFIRM","requireAdultTip":true}'),
                'frozen': bool(orig_rule.get('frozen', False)),
                'publicVisible': bool(orig_rule.get('publicVisible', True)),
                'remark': 'UAT-013 验收完成恢复默认态',
            })

    client.summary_and_exit('Lane E Social Gift V2 (UAT-012 & UAT-013)')


if __name__ == '__main__':
    main()
