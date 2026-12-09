#!/usr/bin/env python3
"""
Lane A（wt-ui-ops）自动化验收脚本：FR-001~FR-004 & FR-090
验证项：
1. 公开规则接口免登录可访问（FR-002 访客浏览 + OQ 规则公开说明）；
2. DIY 草稿编辑与发布权限分离（v2_ops_editor 可保存草稿但禁止发布，v2_mall_ops/admin 可发布）；
3. 发布前目标校验失败与模拟发布失败保护线上已发布快照不被覆盖；
4. 角色越权访问拦截（403）并自动落库到 mall_v2_audit_log，可由系统管理/超管分页查询。
"""
import json
import time
from common import TestClient, parse_args


def main():
    args = parse_args(default_base='http://127.0.0.1:48081')
    client = TestClient(base_url=args.base_url, tenant_id=args.tenant_id)

    # 1. 公开规则接口免登录可访问
    pub_res = client.call('GET', '/app-api/member/rule-config/public-list')
    pub_data = pub_res.get('data') or []
    rule_keys = [item.get('ruleKey') for item in pub_data if isinstance(item, dict)]
    client.check(
        '公开规则接口免登录返回成功',
        pub_res.get('code') == 0 and len(pub_data) > 0,
        f'code={pub_res.get("code")}, count={len(pub_data)}'
    )
    client.check(
        '公开规则包含品牌合规与积分说明配置',
        'oq001.compliance.policy' in rule_keys and 'oq008.point.deduct_rate' in rule_keys,
        f'rule_keys={rule_keys}'
    )

    # 2. 登录超管与各岗位演示账号
    admin_token = client.login_admin('admin', 'admin123')
    editor_token = client.login_admin('v2opseditor', 'admin123')
    order_token = client.login_admin('v2orderaftersale', 'admin123')
    ops_token = client.login_admin('v2mallops', 'admin123')

    # 3. 创建测试用 DIY 装修页面
    page_name = f'V2验收首页_{int(time.time())}'
    create_res = client.call(
        'POST',
        '/admin-api/promotion/diy-page/create',
        token=admin_token,
        body={'name': page_name, 'remark': 'Lane A 自动化验收'}
    )
    page_id = create_res.get('data')
    client.check('创建测试装修页面成功', create_res.get('code') == 0 and bool(page_id), f'page_id={page_id}')

    # 4. 编辑员保存有效草稿（允许） -> C端线上仍为旧快照（草稿/发布隔离）
    valid_v1_prop = json.dumps({
        'page': {'backgroundColor': '#f9f7f5'},
        'components': [
            {'id': 'BrandHeader', 'property': {'title': '杯间酒里 V1 有效快照', 'url': '/pages/index/category'}}
        ]
    }, ensure_ascii=False)
    save_v1 = client.call(
        'PUT',
        '/admin-api/promotion/diy-page/update-property',
        token=editor_token,
        body={'id': page_id, 'property': valid_v1_prop}
    )
    client.check('装修编辑员保存草稿成功', save_v1.get('code') == 0, f'res={save_v1}')

    app_before = client.call('GET', '/app-api/promotion/diy-page/get', params={'id': page_id})
    online_before = (app_before.get('data') or {}).get('property')
    client.check(
        '未发布草稿不覆盖线上已发布快照',
        online_before != valid_v1_prop,
        f'online_before={online_before}'
    )

    # 5. 编辑员尝试发布 -> 必须返回 403 越权拦截（编辑与发布权限分离）
    editor_pub = client.call(
        'POST',
        '/admin-api/promotion/diy-page/publish',
        token=editor_token,
        body={'id': page_id, 'remark': '越权发布测试'}
    )
    client.check(
        '仅编辑权限账号发布被 403 拦截',
        editor_pub.get('code') == 403 or editor_pub.get('_http_status') == 403,
        f'res={editor_pub}'
    )

    # 6. 商城运营发布有效草稿 -> 成功生效到线上
    ops_pub = client.call(
        'POST',
        '/admin-api/promotion/diy-page/publish',
        token=ops_token,
        body={'id': page_id, 'remark': 'V1 正式发布'}
    )
    client.check(
        '具备发布权限账号发布有效草稿成功',
        ops_pub.get('code') == 0 and (ops_pub.get('data') or {}).get('publishedVersion') == 1,
        f'res={ops_pub}'
    )
    app_after_v1 = client.call('GET', '/app-api/promotion/diy-page/get', params={'id': page_id})
    v1_expected = json.loads(valid_v1_prop)
    v1_actual = (app_after_v1.get('data') or {}).get('property')
    if isinstance(v1_actual, str):
        v1_actual = json.loads(v1_actual)
    client.check(
        '发布成功后前台获取到最新有效快照',
        v1_actual == v1_expected,
        'matched=True' if v1_actual == v1_expected else f'got={app_after_v1}'
    )

    # 7. 保存含无效商品 ID 与非法路径的草稿 -> 发布校验失败（DIY_PUBLISH_TARGET_INVALID）且不覆盖线上
    invalid_v2_prop = json.dumps({
        'page': {'backgroundColor': '#f9f7f5'},
        'components': [
            {'id': 'ProductCard', 'property': {'spuIds': [999999999], 'url': '/pages/goods/invalid-page'}}
        ]
    }, ensure_ascii=False)
    save_v2 = client.call(
        'PUT',
        '/admin-api/promotion/diy-page/update-property',
        token=editor_token,
        body={'id': page_id, 'property': invalid_v2_prop}
    )
    client.check('保存含无效目标的 V2 草稿成功', save_v2.get('code') == 0, f'res={save_v2}')

    invalid_pub = client.call(
        'POST',
        '/admin-api/promotion/diy-page/publish',
        token=ops_token,
        body={'id': page_id, 'remark': '非法目标发布测试'}
    )
    client.check(
        '目标无效时发布被拦截返回 DIY_PUBLISH_TARGET_INVALID (1013018002)',
        invalid_pub.get('code') == 1013018002,
        f'res={invalid_pub}'
    )

    app_after_invalid = client.call('GET', '/app-api/promotion/diy-page/get', params={'id': page_id})
    after_invalid_actual = (app_after_invalid.get('data') or {}).get('property')
    if isinstance(after_invalid_actual, str):
        after_invalid_actual = json.loads(after_invalid_actual)
    client.check(
        '发布校验失败后线上快照保持 V1 不被覆盖',
        after_invalid_actual == v1_expected,
        'preserved=True'
    )

    # 8. 校验发布审计日志记录了草稿保存、发布成功与发布失败
    pub_log_res = client.call(
        'GET',
        '/admin-api/promotion/diy-page/publish-log/page',
        token=admin_token,
        params={'pageId': page_id, 'pageNo': 1, 'pageSize': 20}
    )
    pub_logs = (pub_log_res.get('data') or {}).get('list') or []
    has_draft_log = any(x.get('actionType') == 'DRAFT_SAVE' for x in pub_logs)
    has_pub_ok = any(x.get('actionType') == 'PUBLISH' and x.get('publishStatus') == 'SUCCESS' for x in pub_logs)
    has_pub_fail = any(x.get('actionType') == 'PUBLISH' and x.get('publishStatus') == 'FAILED' for x in pub_logs)
    client.check(
        '发布审计日志完整记录草稿/成功/失败三类事件',
        pub_log_res.get('code') == 0 and has_draft_log and has_pub_ok and has_pub_fail,
        f'total={len(pub_logs)}, draft={has_draft_log}, ok={has_pub_ok}, fail={has_pub_fail}'
    )

    # 9. 订单售后角色越权访问审计日志与发布接口 -> 403 拦截并写入 mall_v2_audit_log
    order_deny_pub = client.call(
        'POST',
        '/admin-api/promotion/diy-page/publish',
        token=order_token,
        body={'id': page_id}
    )
    client.check(
        '订单售后角色越权调用页面发布被 403 拦截',
        order_deny_pub.get('code') == 403 or order_deny_pub.get('_http_status') == 403,
        f'res={order_deny_pub}'
    )

    order_deny_audit = client.call(
        'GET',
        '/admin-api/system/v2-audit-log/page',
        token=order_token,
        params={'pageNo': 1, 'pageSize': 10}
    )
    client.check(
        '订单售后角色无权查看 V2 审计日志（403）',
        order_deny_audit.get('code') == 403 or order_deny_audit.get('_http_status') == 403,
        f'res={order_deny_audit}'
    )

    # 10. 系统管理员查询 V2 审计日志，验证越权拦截已留痕
    audit_res = client.call(
        'GET',
        '/admin-api/system/v2-audit-log/page',
        token=admin_token,
        params={'eventType': 'ACCESS_DENIED', 'pageNo': 1, 'pageSize': 20}
    )
    audit_list = (audit_res.get('data') or {}).get('list') or []
    matched_order_deny = any(
        item.get('username') == 'v2orderaftersale'
        and '/promotion/diy-page/publish' in (item.get('requestUrl') or '')
        and item.get('resultStatus') == 'DENIED'
        for item in audit_list
    )
    client.check(
        'V2 审计日志成功记录订单售后角色越权拦截事件',
        audit_res.get('code') == 0 and matched_order_deny,
        f'audit_count={len(audit_list)}, matched={matched_order_deny}'
    )

    # 清理本次创建的临时测试装修页面
    client.call('DELETE', '/admin-api/promotion/diy-page/delete', token=admin_token, params={'id': page_id})

    client.summary_and_exit('Lane A UI/Ops/RBAC Acceptance Suite')


if __name__ == '__main__':
    main()
