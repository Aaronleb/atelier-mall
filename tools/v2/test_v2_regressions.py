#!/usr/bin/env python3
"""
V2 详细测试文档补充回归（tools/v2/test_v2_regressions.py）

覆盖主泳道之外、但测试文档明确要求的边界与安全用例：
- TC-CHK-003/009：结算使用不存在或他人地址必须明确拦截，不得 500
- TC-GFT-006：祝福语长度边界必须在服务端校验，不得抛 SQL 异常 500
- TC-ADM-001/002/005/TC-MBA-002/003/TC-LNS-004/005：V2 岗位角色菜单/接口最小权限矩阵
- TC-SEC-001：跨会员读取订单/售后不返回数据
- TC-PDT-006/TC-CART-004：超库存直购与加购被拦截
- TC-PAY-002/003：未支付支付单不得推进订单
- TC-REF-004：同一订单项重复售后被拦截
- TC-MBR-005：禁用会员不能登录
"""
import json
import os
import subprocess
import sys
import urllib.error
import urllib.request
import uuid

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from common import TestClient, parse_args

BASE = None
TENANT = '1'


def raw_get(path, token):
    """探测导出等二进制接口：返回 (http_status, content_type, body_prefix)。"""
    req = urllib.request.Request(BASE + path, method='GET')
    req.add_header('tenant-id', TENANT)
    if token:
        req.add_header('Authorization', 'Bearer ' + token)
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return resp.status, resp.headers.get('Content-Type', ''), resp.read(12)
    except urllib.error.HTTPError as e:
        return e.code, e.headers.get('Content-Type', ''), e.read(120)


def first_sku(c):
    spu = c.call('GET', '/app-api/product/spu/get-detail', params={'id': 6})
    skus = [s for s in ((spu.get('data') or {}).get('skus') or []) if (s.get('stock') or 0) > 0]
    return skus[0]['id'] if skus else None


def main():
    global BASE, TENANT
    args = parse_args(default_base='http://127.0.0.1:48080')
    BASE, TENANT = args.base_url, str(args.tenant_id)
    c = TestClient(base_url=BASE, tenant_id=TENANT)
    admin = c.login_admin()
    t1, uid1 = c.login_member('13800138000', '123456')
    t2, uid2 = c.login_member('13800138001', '123456')
    sku = first_sku(c)
    c.check('R0 环境准备：存在可售 SKU', sku is not None, f'sku={sku}')

    # ============ 结算地址越权 / 不存在地址 ============
    addr2 = c.call('POST', '/app-api/member/address/create', token=t2, body={
        'name': '收礼会员', 'mobile': '13800138001', 'areaId': 110101,
        'detailAddress': '北京市东城区回归测试地址 2 号', 'defaultStatus': True,
    })
    foreign_id = addr2.get('data')
    c.check('R1a 为另一会员创建独立收货地址', addr2.get('code') == 0 and bool(foreign_id), addr2)
    foreign = c.call('GET', '/app-api/trade/order/settlement', token=t1, params={
        'items[0].skuId': sku, 'items[0].count': 1, 'pointStatus': 'false',
        'deliveryType': 1, 'addressId': foreign_id,
    })
    c.check('R1 结算使用他人收货地址返回明确 400，而非 500',
            foreign.get('code') == 400 and '地址' in str(foreign.get('msg')), foreign)
    missing = c.call('GET', '/app-api/trade/order/settlement', token=t1, params={
        'items[0].skuId': sku, 'items[0].count': 1, 'pointStatus': 'false',
        'deliveryType': 1, 'addressId': 99999999,
    })
    c.check('R2 结算使用不存在地址返回明确 400，而非 500',
            missing.get('code') == 400 and '地址' in str(missing.get('msg')), missing)
    own = c.call('GET', '/app-api/trade/order/settlement', token=t1, params={
        'items[0].skuId': sku, 'items[0].count': 1, 'pointStatus': 'false',
        'deliveryType': 1, 'addressId': 1,
    })
    c.check('R3 结算使用本人有效地址成功', own.get('code') == 0, own.get('msg'))

    # ============ 祝福语长度边界 ============
    ok200 = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'pointStatus': False,
        'adultConfirmed': True, 'giftFlag': True, 'giftMessage': '祝' * 200,
        'idempotentKey': 'reg-gift-200-' + uuid.uuid4().hex[:8],
    })
    c.check('R4 祝福语 200 字符可正常创建礼赠订单',
            ok200.get('code') == 0 and bool((ok200.get('data') or {}).get('id')), ok200)
    over = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'pointStatus': False,
        'adultConfirmed': True, 'giftFlag': True, 'giftMessage': '祝' * 201,
        'idempotentKey': 'reg-gift-201-' + uuid.uuid4().hex[:8],
    })
    c.check('R5 祝福语 201 字符返回 400 校验提示，而非 500 SQL 异常',
            over.get('code') == 400 and '祝福语' in str(over.get('msg')), over)
    long_mobile = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'pointStatus': False,
        'adultConfirmed': True, 'giftFlag': True, 'giftMessage': '祝福',
        'giftRecipientMobile': '1' * 30,
        'idempotentKey': 'reg-gift-mobile-' + uuid.uuid4().hex[:8],
    })
    c.check('R5b 收礼人手机号超长返回 400，而非 500 SQL 异常',
            long_mobile.get('code') == 400 and '手机号' in str(long_mobile.get('msg')), long_mobile)
    bad_mobile = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'pointStatus': False,
        'adultConfirmed': True, 'giftFlag': True, 'giftMessage': '祝福',
        'giftRecipientMobile': 'abc',
        'idempotentKey': 'reg-gift-mobile2-' + uuid.uuid4().hex[:8],
    })
    c.check('R5c 收礼人手机号格式非法返回 400 校验提示',
            bad_mobile.get('code') == 400 and '手机号' in str(bad_mobile.get('msg')), bad_mobile)

    # ============ 超库存 / 跨会员订单 ============
    oversell = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 99999}], 'deliveryType': 1, 'addressId': 1,
        'pointStatus': False, 'adultConfirmed': True, 'idempotentKey': 'reg-oversell-' + uuid.uuid4().hex[:8],
    })
    c.check('R6 超库存直购被拦截', oversell.get('code') != 0, oversell)
    cart_over = c.call('POST', '/app-api/trade/cart/add', token=t1,
                       body={'skuId': sku, 'count': 99999})
    c.check('R7 超库存加购被拦截', cart_over.get('code') != 0, cart_over)

    run_tag = uuid.uuid4().hex[:8]
    order = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
        'pointStatus': False, 'adultConfirmed': True, 'idempotentKey': 'reg-auth-' + run_tag,
    })
    order_id = (order.get('data') or {}).get('id')
    pay_order_id = (order.get('data') or {}).get('payOrderId')
    c.check('R8 创建本人待支付订单', bool(order_id), order)
    other_detail = c.call('GET', '/app-api/trade/order/get-detail', token=t2,
                          params={'id': order_id})
    c.check('R9 跨会员读取订单详情不返回订单数据',
            other_detail.get('code') == 0 and not (other_detail.get('data') or {}).get('id'),
            other_detail)
    other_cancel = c.call('DELETE', '/app-api/trade/order/cancel', token=t2, params={'id': order_id})
    c.check('R10 跨会员取消订单被拦截', other_cancel.get('code') != 0, other_cancel)
    unpaid_cb = c.call('POST', '/app-api/trade/order/update-paid', body={
        'merchantOrderId': str(order_id), 'payOrderId': pay_order_id,
    })
    c.check('R11 未支付支付单不得推进订单为已支付', unpaid_cb.get('code') == 1011000015, unpaid_cb)

    # 支付该订单后，重复售后申请必须被拦截
    c.call('POST', '/app-api/pay/order/submit', token=t1, body={
        'id': pay_order_id, 'channelCode': 'mock', 'channelExtras': {},
    })
    c.call('POST', '/app-api/trade/order/update-paid', body={
        'merchantOrderId': str(order_id), 'payOrderId': pay_order_id,
    })
    detail = c.call('GET', '/app-api/trade/order/get-detail', token=t1, params={'id': order_id})
    item_id = ((detail.get('data') or {}).get('items') or [{}])[0].get('id')
    as1 = c.call('POST', '/app-api/trade/after-sale/create', token=t1, body={
        'orderItemId': item_id, 'way': 10, 'refundPrice': 100,
        'applyReason': 'R12 重复售后回归',
    })
    as2 = c.call('POST', '/app-api/trade/after-sale/create', token=t1, body={
        'orderItemId': item_id, 'way': 10, 'refundPrice': 100,
        'applyReason': 'R12 重复售后回归-第二次',
    })
    c.check('R12 同一订单项重复售后被拦截', as1.get('code') == 0 and as2.get('code') == 1011000105,
            f'first={as1.get("code")}, second={as2.get("code")}')

    # 超长业务输入：必须 400 校验提示，不得 500（TC-SEC-011）
    long_order = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
        'pointStatus': False, 'adultConfirmed': True,
        'idempotentKey': 'reg-long-input-' + uuid.uuid4().hex[:8],
    })
    long_oid = (long_order.get('data') or {}).get('id')
    long_pid = (long_order.get('data') or {}).get('payOrderId')
    if long_oid:
        c.call('POST', '/app-api/pay/order/submit', token=t1, body={
            'id': long_pid, 'channelCode': 'mock', 'channelExtras': {},
        })
        c.call('POST', '/app-api/trade/order/update-paid', body={
            'merchantOrderId': str(long_oid), 'payOrderId': long_pid,
        })
        long_detail = c.call('GET', '/app-api/trade/order/get-detail', token=t1,
                             params={'id': long_oid})
        long_item = ((long_detail.get('data') or {}).get('items') or [{}])[0].get('id')
        long_reason = c.call('POST', '/app-api/trade/after-sale/create', token=t1, body={
            'orderItemId': long_item, 'way': 10, 'refundPrice': 100,
            'applyReason': 'R' * 500, 'applyDescription': 'D' * 5000,
        })
        c.check('R12a 售后原因/描述超长返回 400，而非 500 SQL 异常',
                long_reason.get('code') == 400 and '长度' in str(long_reason.get('msg')), long_reason)

    # 支付金额不一致：不得推进订单，必须落对账异常（TC-PAY-006）
    mismatch_order = c.call('POST', '/app-api/trade/order/create', token=t1, body={
        'items': [{'skuId': sku, 'count': 1}], 'deliveryType': 1, 'addressId': 1,
        'pointStatus': False, 'adultConfirmed': True,
        'idempotentKey': 'reg-amount-' + uuid.uuid4().hex[:8],
    })
    m_oid = (mismatch_order.get('data') or {}).get('id')
    m_pid = (mismatch_order.get('data') or {}).get('payOrderId')
    if m_oid:
        env = dict(os.environ, MYSQL_PWD=os.environ.get('MALL_DB_PASSWORD', 'yudao123'))
        db = os.environ.get('MALL_DB_NAME', 'ruoyi-vue-pro')
        # 直接将支付单置为“已支付 + 金额被篡改”，避免 Mock 支付异步通知干扰断言
        subprocess.run(['mysql', '-u', os.environ.get('MALL_DB_USER', 'yudao'), db, '-e',
                        f'UPDATE pay_order SET status = 10, price = price + 1 WHERE id = {m_pid}'],
                       env=env, capture_output=True, text=True)
        try:
            mismatch_cb = c.call('POST', '/app-api/trade/order/update-paid', body={
                'merchantOrderId': str(m_oid), 'payOrderId': m_pid,
            })
            detail_after = c.call('GET', '/app-api/trade/order/get-detail', token=t1,
                                  params={'id': m_oid})
            still_unpaid = not bool((detail_after.get('data') or {}).get('payStatus'))
            reconcile = c.call('GET', '/admin-api/trade/pay-reconcile/page', token=admin,
                               params={'pageNo': 1, 'pageSize': 5, 'orderId': m_oid})
            rec_items = (reconcile.get('data') or {}).get('list') or []
            c.check('R12b 支付金额不一致被拒绝且订单不履约，并落对账异常',
                    mismatch_cb.get('code') == 1011021003 and still_unpaid
                    and any(x.get('exceptionType') == 'AMOUNT_MISMATCH' for x in rec_items),
                    f'code={mismatch_cb.get("code")}, unpaid={still_unpaid}, rec={rec_items}')
        finally:
            subprocess.run(['mysql', '-u', os.environ.get('MALL_DB_USER', 'yudao'), db, '-e',
                            f'UPDATE pay_order SET status = 0, price = price - 1 WHERE id = {m_pid}'],
                           env=env, capture_output=True, text=True)
            c.call('DELETE', '/app-api/trade/order/cancel', token=t1, params={'id': m_oid})
            c.call('DELETE', '/app-api/trade/order/delete', token=t1, params={'id': m_oid})

    # ============ V2 岗位 RBAC 矩阵 ============
    member_mgr = c.login_admin('v2membermgr', 'admin123')
    status, ctype, body = raw_get('/admin-api/member/user/export-excel', member_mgr)
    c.check('R13 会员管理角色具备会员导出权限（导出返回文件，不是 403）',
            status == 200 and (b'PK' in body or 'spreadsheet' in ctype.lower() or 'octet' in ctype.lower()),
            f'status={status}, type={ctype}, body={body[:20]}')
    adjust = c.call('POST', '/admin-api/member/point/manual-adjust', token=member_mgr,
                    body={'userId': uid1, 'adjustPoint': 1, 'reason': 'R14 RBAC 人工调整回归'})
    revert = c.call('POST', '/admin-api/member/point/manual-adjust', token=member_mgr,
                    body={'userId': uid1, 'adjustPoint': -1, 'reason': 'R14 RBAC 人工调整回归-冲销'})
    c.check('R14 会员管理角色可通过带原因的人工调整入口调整积分',
            adjust.get('code') == 0 and revert.get('code') == 0, (adjust, revert))
    long_source = c.call('POST', '/admin-api/member/source/create', token=member_mgr, body={
        'name': 'S' * 500, 'code': 'C' * 500, 'type': 2, 'status': 0, 'sort': 1,
    })
    c.check('R14a 来源名称/专属码超长返回 400，而非 500 SQL 异常',
            long_source.get('code') == 400 and '长度' in str(long_source.get('msg')), long_source)
    long_withdraw = c.call('POST', '/app-api/trade/brokerage-withdraw/create', token=t1, body={
        'type': 2, 'price': 100, 'userName': 'N' * 500, 'userAccount': 'A' * 500,
        'bankName': 'B' * 500,
    })
    c.check('R14b 提现收款信息超长返回 400，而非 500 SQL 异常',
            long_withdraw.get('code') == 400 and '长度' in str(long_withdraw.get('msg')), long_withdraw)
    legacy_point = c.call('PUT', '/admin-api/member/user/update-point', token=member_mgr,
                          body={'id': uid1, 'point': 1})
    c.check('R15 会员管理角色不得走无原因旧积分修改接口（403）',
            legacy_point.get('code') == 403 or legacy_point.get('_http_status') == 403, legacy_point)

    mall_ops = c.login_admin('v2mallops', 'admin123')
    entry_page = c.call('GET', '/admin-api/member/product-entry/page', token=mall_ops,
                        params={'pageNo': 1, 'pageSize': 10})
    c.check('R16 商城运营角色可访问商品专属入口管理', entry_page.get('code') == 0, entry_page)
    long_entry = c.call('POST', '/admin-api/member/product-entry/create', token=mall_ops, body={
        'name': 'E' * 500, 'channelCode': 'K' * 500, 'spuId': 6, 'status': 0,
    })
    c.check('R16a 商品入口名称/渠道码超长返回 400，而非 500 SQL 异常',
            long_entry.get('code') == 400 and '长度' in str(long_entry.get('msg')), long_entry)
    status, ctype, body = raw_get('/admin-api/member/product-entry/export', mall_ops)
    c.check('R17 商城运营角色具备入口效果导出权限（不是 403）',
            status == 200, f'status={status}, type={ctype}')

    aftersale = c.login_admin('v2orderaftersale', 'admin123')
    gift_page = c.call('GET', '/admin-api/trade/gift/page', token=aftersale,
                       params={'pageNo': 1, 'pageSize': 5})
    c.check('R18 订单售后角色可查询礼赠台账', gift_page.get('code') == 0, gift_page)

    finance = c.login_admin('v2finance', 'admin123')
    budget = c.call('GET', '/admin-api/member/point/budget/page', token=finance,
                    params={'pageNo': 1, 'pageSize': 5})
    reconcile = c.call('GET', '/admin-api/member/point/reconcile', token=finance)
    c.check('R19 财务审核角色可查看积分预算与对账',
            budget.get('code') == 0 and reconcile.get('code') == 0, (budget, reconcile))
    audit_approve = c.call('PUT', '/admin-api/trade/brokerage-withdraw/approve', token=finance,
                           params={'id': 99999999})
    c.check('R20 财务审核角色保留提现审核权限（非 403）',
            audit_approve.get('code') != 403, audit_approve)
    audit_settle = c.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-success', token=finance,
                          body={'id': 99999999, 'settleBatchNo': 'RBAC', 'settleReceiptNo': 'RBAC'})
    c.check('R21 财务审核角色不得越权执行结算打款（403）',
            audit_settle.get('code') == 403 or audit_settle.get('_http_status') == 403, audit_settle)

    settle = c.login_admin('v2financesettle', 'admin123')
    settle_page = c.call('GET', '/admin-api/trade/brokerage-withdraw/page', token=settle,
                         params={'pageNo': 1, 'pageSize': 5})
    c.check('R22 财务结算角色可查询提现单', settle_page.get('code') == 0, settle_page)
    settle_approve = c.call('PUT', '/admin-api/trade/brokerage-withdraw/approve', token=settle,
                            params={'id': 99999999})
    c.check('R23 财务结算角色不得越权审核提现（403）',
            settle_approve.get('code') == 403 or settle_approve.get('_http_status') == 403,
            settle_approve)
    settle_exec = c.call('PUT', '/admin-api/trade/brokerage-withdraw/settle-success', token=settle,
                         body={'id': 99999999, 'settleBatchNo': 'RBAC', 'settleReceiptNo': 'RBAC'})
    c.check('R24 财务结算角色具备结算权限（非 403，按业务状态返回）',
            settle_exec.get('code') != 403 and settle_exec.get('_http_status') != 403, settle_exec)

    sys_admin = c.login_admin('v2sysadmin', 'admin123')
    audit_log = c.call('GET', '/admin-api/system/v2-audit-log/page', token=sys_admin,
                       params={'pageNo': 1, 'pageSize': 5})
    c.check('R25 系统管理角色可查看 V2 越权审计日志', audit_log.get('code') == 0, audit_log)

    # ============ 会员禁用 ============
    disable = c.call('PUT', '/admin-api/member/user/update-status', token=admin,
                     params={'id': uid2, 'status': 1})
    disabled_login = c.call('POST', '/app-api/member/auth/login',
                            body={'mobile': '13800138001', 'password': '123456'})
    restore = c.call('PUT', '/admin-api/member/user/update-status', token=admin,
                     params={'id': uid2, 'status': 0})
    c.check('R26 禁用会员无法登录，恢复后可登录',
            disable.get('code') == 0 and disabled_login.get('code') == 1004003001
            and restore.get('code') == 0
            and c.call('POST', '/app-api/member/auth/login',
                       body={'mobile': '13800138001', 'password': '123456'}).get('code') == 0,
            f'disable={disable.get("code")}, login={disabled_login.get("code")}')

    c.summary_and_exit('V2 Detailed Test Document Regression (address/gift/RBAC/security)')


if __name__ == '__main__':
    main()
