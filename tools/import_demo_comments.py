#!/usr/bin/env python3
"""为真实酒款生成并导入演示评价；使用后台自评接口，不创建或修改订单。

生成 SQL：
    python tools/import_demo_comments.py

导入本地后端并校验：
    python tools/import_demo_comments.py --import-api

只校验：
    python tools/import_demo_comments.py --verify-only
"""
from __future__ import annotations

import argparse
import json
import os
from collections import Counter
from typing import Any

import requests

from import_real_catalog import AdminImporter, ROOT, sql_string

DATA_PATH = ROOT / "tools" / "data" / "demo-comments.json"
SQL_PATH = ROOT / "sql" / "seed-demo-comments.sql"
AVATAR_PATH = "/static/img/shop/default_avatar.png"


def load_comments() -> list[dict[str, Any]]:
    comments = json.loads(DATA_PATH.read_text(encoding="utf-8"))
    if len(comments) != 24:
        raise ValueError(f"演示评价应为 24 条，当前为 {len(comments)} 条")
    contents = [item["content"] for item in comments]
    if len(contents) != len(set(contents)):
        raise ValueError("评价内容必须唯一，以便幂等导入")
    counts = Counter(item["productName"] for item in comments)
    if len(counts) != 8 or set(counts.values()) != {3}:
        raise ValueError(f"每款商品应恰好有 3 条评价：{dict(counts)}")
    for item in comments:
        if not item["productName"] or not item["nickname"] or not item["content"]:
            raise ValueError("商品名、昵称和评价内容不能为空")
        if len(item["content"]) > 1024:
            raise ValueError(f"评价内容超过 1024 字符：{item['content']}")
        for field in ("descriptionScores", "benefitScores"):
            if item[field] not in range(1, 6):
                raise ValueError(f"评分必须为 1–5：{item['content']}")
        if item.get("replyContent") and len(item["replyContent"]) > 1024:
            raise ValueError(f"商家回复超过 1024 字符：{item['content']}")
    reply_count = sum(bool(item.get("replyContent")) for item in comments)
    if reply_count != 8:
        raise ValueError(f"商家回复应为 8 条，当前为 {reply_count} 条")
    return comments


def generate_sql(comments: list[dict[str, Any]]) -> None:
    statements = [
        "-- 真实酒款演示评价：使用虚拟评价 user_id=0，不关联订单。",
        "-- 按商品名关联实际 SPU/SKU；相同商品与内容已存在时跳过，可重复执行。",
        "-- 商家回复仅在尚未回复时补齐，不覆盖人工已修改的回复。",
        "SET NAMES utf8mb4;",
        "",
    ]
    columns = [
        "user_id", "user_nickname", "user_avatar", "anonymous", "order_id", "order_item_id",
        "spu_id", "spu_name", "sku_id", "sku_pic_url", "sku_properties", "visible", "scores",
        "description_scores", "benefit_scores", "content", "pic_urls", "reply_status",
        "reply_user_id", "reply_content", "reply_time",
        "creator", "create_time", "updater", "update_time", "deleted", "tenant_id",
    ]
    for item in comments:
        scores = (item["descriptionScores"] + item["benefitScores"]) // 2
        pic_urls = "JSON_ARRAY(sku.pic_url)" if item["includeProductImage"] else "'[]'"
        has_reply = bool(item.get("replyContent"))
        values = [
            "0", sql_string(item["nickname"]), sql_string(AVATAR_PATH), "0", "NULL", "NULL",
            "spu.id", "spu.name", "sku.id", "sku.pic_url", "sku.properties", "1", str(scores),
            str(item["descriptionScores"]), str(item["benefitScores"]), sql_string(item["content"]),
            pic_urls, "1" if has_reply else "0", "1" if has_reply else "NULL",
            sql_string(item["replyContent"]) if has_reply else "NULL", "NOW()" if has_reply else "NULL",
            "'demo-comment-seed'", "NOW()", "'demo-comment-seed'", "NOW()", "0", "1",
        ]
        statements.extend(
            [
                f"INSERT INTO product_comment ({', '.join(columns)})",
                f"SELECT {', '.join(values)}",
                "FROM product_spu spu",
                "JOIN product_sku sku ON sku.spu_id = spu.id AND sku.deleted = 0 AND sku.tenant_id = 1",
                f"WHERE spu.name = {sql_string(item['productName'])} AND spu.deleted = 0 AND spu.tenant_id = 1",
                "  AND NOT EXISTS (",
                "    SELECT 1 FROM product_comment existing",
                f"    WHERE existing.spu_id = spu.id AND existing.content = {sql_string(item['content'])}",
                "      AND existing.tenant_id = 1",
                "  );",
                "",
            ]
        )
        if has_reply:
            statements.extend(
                [
                    "UPDATE product_comment c",
                    "JOIN product_spu spu ON spu.id = c.spu_id AND spu.deleted = 0 AND spu.tenant_id = 1",
                    "SET c.reply_status = 1, c.reply_user_id = 1,",
                    f"    c.reply_content = {sql_string(item['replyContent'])}, c.reply_time = NOW(),",
                    "    c.updater = 'demo-comment-seed', c.update_time = NOW()",
                    f"WHERE spu.name = {sql_string(item['productName'])}",
                    f"  AND c.content = {sql_string(item['content'])}",
                    "  AND c.user_id = 0 AND c.deleted = 0 AND c.tenant_id = 1",
                    "  AND COALESCE(c.reply_status, 0) = 0;",
                    "",
                ]
            )
    SQL_PATH.write_text("\n".join(statements), encoding="utf-8")
    print(f"[SQL] {SQL_PATH.relative_to(ROOT)}，共 {len(comments)} 条幂等评价")


def find_product(products: list[dict[str, Any]], name: str) -> dict[str, Any]:
    product = next((item for item in products if item.get("name") == name), None)
    if not product:
        raise RuntimeError(f"未找到商品：{name}")
    return product


def public_products(base_url: str, tenant_id: str) -> list[dict[str, Any]]:
    response = requests.get(
        base_url.rstrip("/") + "/app-api/product/spu/page",
        params={"pageNo": 1, "pageSize": 100},
        headers={"tenant-id": tenant_id},
        timeout=30,
    )
    response.raise_for_status()
    payload = response.json()
    if payload.get("code") != 0:
        raise RuntimeError(f"读取商品失败：{payload}")
    return payload["data"]["list"]


def verify(comments: list[dict[str, Any]], base_url: str, tenant_id: str) -> None:
    products = public_products(base_url, tenant_id)
    by_product: dict[str, list[dict[str, Any]]] = {}
    for item in comments:
        by_product.setdefault(item["productName"], []).append(item)
    for name, expected_comments in by_product.items():
        product = find_product(products, name)
        response = requests.get(
            base_url.rstrip("/") + "/app-api/product/comment/page",
            params={"spuId": product["id"], "pageNo": 1, "pageSize": 100, "type": 0},
            headers={"tenant-id": tenant_id},
            timeout=30,
        )
        response.raise_for_status()
        payload = response.json()
        if payload.get("code") != 0:
            raise RuntimeError(f"读取评价失败：{name} -> {payload}")
        actual = payload["data"]["list"]
        actual_by_content = {item.get("content"): item for item in actual}
        missing = [item["content"] for item in expected_comments if item["content"] not in actual_by_content]
        if missing:
            raise RuntimeError(f"{name} 缺少评价：{missing}")
        for expected in expected_comments:
            if not expected.get("replyContent"):
                continue
            actual_comment = actual_by_content[expected["content"]]
            if actual_comment.get("replyContent") != expected["replyContent"] or not actual_comment.get("replyTime"):
                raise RuntimeError(f"{name} 的商家回复校验失败：{expected['content']}")
        print(f"[校验通过] 商品 {product['id']}，评价总数 {payload['data']['total']}：{name}")
    reply_count = sum(bool(item.get("replyContent")) for item in comments)
    print(f"共校验 {len(comments)} 条演示评价、{reply_count} 条商家回复，覆盖 {len(by_product)} 款商品。")


def ensure_reply(importer: AdminImporter, item: dict[str, Any], comment: dict[str, Any]) -> bool:
    expected = item.get("replyContent")
    if not expected or comment.get("replyStatus") or comment.get("replyContent"):
        return False
    if comment.get("id") is None:
        raise RuntimeError(f"评价缺少 ID，无法回复：{item['content']}")
    importer.call(
        "PUT", "/admin-api/product/comment/reply",
        json={"id": comment["id"], "replyContent": expected},
    )
    comment["replyContent"] = expected
    return True


def import_api(comments: list[dict[str, Any]], base_url: str, tenant_id: str) -> None:
    importer = AdminImporter(base_url, tenant_id)
    importer.login()
    products = public_products(base_url, tenant_id)
    product_cache: dict[str, dict[str, Any]] = {}
    created = 0
    skipped = 0
    replied = 0
    for item in comments:
        name = item["productName"]
        if name not in product_cache:
            product = find_product(products, name)
            detail = importer.call("GET", "/admin-api/product/spu/get-detail", params={"id": product["id"]})
            if not detail.get("skus"):
                raise RuntimeError(f"商品没有 SKU：{name}")
            existing_page = importer.call(
                "GET", "/admin-api/product/comment/page",
                params={"pageNo": 1, "pageSize": 100, "spuId": product["id"]},
            )
            product_cache[name] = {
                "product": product,
                "detail": detail,
                "comments": {comment.get("content"): comment for comment in existing_page.get("list") or []},
            }
        cached = product_cache[name]
        existing = cached["comments"].get(item["content"])
        if existing:
            skipped += 1
            if ensure_reply(importer, item, existing):
                replied += 1
                print(f"[已回复] {cached['product']['id']} {name}：{item['nickname']}")
            else:
                print(f"[已存在] {name}：{item['content']}")
            continue
        sku = cached["detail"]["skus"][0]
        payload = {
            "userNickname": item["nickname"],
            "userAvatar": AVATAR_PATH,
            "skuId": sku["id"],
            "descriptionScores": item["descriptionScores"],
            "benefitScores": item["benefitScores"],
            "content": item["content"],
            "picUrls": [cached["detail"]["picUrl"]] if item["includeProductImage"] else [],
        }
        importer.call("POST", "/admin-api/product/comment/create", json=payload)
        created += 1
        print(f"[已导入] {cached['product']['id']} {name}：{item['nickname']}")
        created_page = importer.call(
            "GET", "/admin-api/product/comment/page",
            params={"pageNo": 1, "pageSize": 100, "spuId": cached["product"]["id"]},
        )
        created_comment = next(
            comment for comment in created_page.get("list") or [] if comment.get("content") == item["content"]
        )
        cached["comments"][item["content"]] = created_comment
        if ensure_reply(importer, item, created_comment):
            replied += 1
            print(f"[已回复] {cached['product']['id']} {name}：{item['nickname']}")
    print(f"[完成] 新增评价 {created} 条，跳过已有 {skipped} 条，补充商家回复 {replied} 条；未创建或修改订单。")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--import-api", action="store_true", help="通过管理接口导入演示评价")
    parser.add_argument("--verify-only", action="store_true", help="只校验前台评价，不修改数据")
    parser.add_argument("--base-url", default=os.environ.get("MALL_BASE_URL", "http://127.0.0.1:48080"))
    parser.add_argument("--tenant-id", default=os.environ.get("MALL_TENANT_ID", "1"))
    args = parser.parse_args()
    comments = load_comments()
    if args.verify_only:
        verify(comments, args.base_url, args.tenant_id)
        return
    generate_sql(comments)
    if args.import_api:
        import_api(comments, args.base_url, args.tenant_id)
        verify(comments, args.base_url, args.tenant_id)


if __name__ == "__main__":
    main()
