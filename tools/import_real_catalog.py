#!/usr/bin/env python3
"""下载真实酒款图片、生成幂等 SQL，并可通过管理接口导入商品。

默认只生成本地资产与 SQL：
    python tools/import_real_catalog.py

同时导入本地后端（账号密码可用环境变量覆盖）：
    python tools/import_real_catalog.py --import-api

导入商品并更新首页商品区与真实轮播：
    python tools/import_real_catalog.py --import-api --feature-home

仅校验后端与本地文件：
    python tools/import_real_catalog.py --verify-only
"""
from __future__ import annotations

import argparse
import copy
import hashlib
import html
import io
import json
import os
from pathlib import Path
from typing import Any

import requests
from PIL import Image, ImageDraw, ImageFont, ImageOps

ROOT = Path(__file__).resolve().parents[1]
DATA_PATH = ROOT / "tools" / "data" / "real-catalog.json"
IMAGE_DIR = ROOT / "app" / "static" / "catalog"
SQL_PATH = ROOT / "sql" / "seed-real-catalog.sql"
MANIFEST_PATH = IMAGE_DIR / "manifest.json"
MAX_IMAGE_BYTES = 20 * 1024 * 1024
IMAGE_SIZE = 900
BACKGROUND = (248, 245, 241)
FOREST = (38, 59, 50)
BRASS = (176, 141, 87)
BANNER_SIZE = (1500, 840)
USER_AGENT = "Mozilla/5.0 (compatible; AtelierCatalogSeed/1.0; local catalog import)"


def load_catalog() -> dict[str, Any]:
    with DATA_PATH.open(encoding="utf-8") as file:
        data = json.load(file)
    products = data["products"]
    slugs = [product["slug"] for product in products]
    seed_ids = [product["seedId"] for product in products]
    if len(slugs) != len(set(slugs)) or len(seed_ids) != len(set(seed_ids)):
        raise ValueError("商品 slug 与 seedId 必须唯一")
    brand_keys = {brand["key"] for brand in data["brands"]}
    for product in products:
        if product["brandKey"] not in brand_keys:
            raise ValueError(f"{product['slug']} 引用了不存在的品牌")
        for field in ("name", "introduction", "sourceUrl", "sourceImage", "categoryId"):
            if not product.get(field):
                raise ValueError(f"{product['slug']} 缺少字段 {field}")
    product_slugs = set(slugs)
    banner_slugs = [banner["slug"] for banner in data.get("banners", [])]
    if len(banner_slugs) != len(set(banner_slugs)):
        raise ValueError("轮播商品 slug 必须唯一")
    for banner in data.get("banners", []):
        if banner["slug"] not in product_slugs:
            raise ValueError(f"轮播引用了不存在的商品：{banner['slug']}")
        for field in ("title", "subtitle", "theme"):
            if not banner.get(field):
                raise ValueError(f"轮播 {banner['slug']} 缺少字段 {field}")
    return data


def local_image_path(product: dict[str, Any]) -> str:
    return f"/static/catalog/{product['slug']}.jpg"


def local_banner_path(slug: str) -> str:
    return f"/static/catalog/banner-{slug}.jpg"


def download_image(url: str) -> bytes:
    response = requests.get(
        url,
        headers={"User-Agent": USER_AGENT, "Accept": "image/avif,image/webp,image/png,image/jpeg,*/*"},
        timeout=45,
        stream=True,
    )
    response.raise_for_status()
    content_type = response.headers.get("Content-Type", "").lower()
    if content_type and not content_type.startswith("image/"):
        raise ValueError(f"图片地址返回了非图片内容：{content_type} {url}")
    content = bytearray()
    for chunk in response.iter_content(64 * 1024):
        content.extend(chunk)
        if len(content) > MAX_IMAGE_BYTES:
            raise ValueError(f"图片超过 20MB，已停止下载：{url}")
    if not content:
        raise ValueError(f"图片内容为空：{url}")
    return bytes(content)


def normalize_image(content: bytes, destination: Path) -> None:
    with Image.open(io.BytesIO(content)) as opened:
        source = ImageOps.exif_transpose(opened)
        if source.width < 100 or source.height < 100:
            raise ValueError(f"商品图尺寸过小：{source.size}")
        if source.mode not in ("RGB", "RGBA"):
            source = source.convert("RGBA")
        source.thumbnail((760, 760), Image.Resampling.LANCZOS)
        if source.mode == "RGBA":
            layer = Image.new("RGBA", source.size, (*BACKGROUND, 255))
            layer.alpha_composite(source)
            source = layer.convert("RGB")
        else:
            source = source.convert("RGB")
        canvas = Image.new("RGB", (IMAGE_SIZE, IMAGE_SIZE), BACKGROUND)
        canvas.paste(source, ((IMAGE_SIZE - source.width) // 2, (IMAGE_SIZE - source.height) // 2))
        destination.parent.mkdir(parents=True, exist_ok=True)
        canvas.save(destination, "JPEG", quality=90, optimize=True, progressive=True)


def prepare_images(data: dict[str, Any], skip_download: bool = False) -> list[dict[str, Any]]:
    IMAGE_DIR.mkdir(parents=True, exist_ok=True)
    manifest = []
    for product in data["products"]:
        destination = IMAGE_DIR / f"{product['slug']}.jpg"
        if not skip_download:
            print(f"[图片] {product['name']}")
            normalize_image(download_image(product["sourceImage"]), destination)
        if not destination.is_file():
            raise FileNotFoundError(f"缺少本地商品图：{destination}")
        with Image.open(destination) as image:
            if image.size != (IMAGE_SIZE, IMAGE_SIZE) or image.format != "JPEG":
                raise ValueError(f"商品图格式或尺寸不正确：{destination}")
        content = destination.read_bytes()
        manifest.append(
            {
                "product": product["name"],
                "localPath": local_image_path(product),
                "sourcePage": product["sourceUrl"],
                "sourceImage": product["sourceImage"],
                "collectedAt": data["collectedAt"],
                "bytes": len(content),
                "sha256": hashlib.sha256(content).hexdigest(),
            }
        )
        print(f"  -> {destination.relative_to(ROOT)} ({len(content) // 1024} KB)")
    MANIFEST_PATH.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    return manifest


def banner_font(size: int, display: bool = False) -> ImageFont.FreeTypeFont:
    candidates = (
        ["/System/Library/Fonts/Supplemental/Songti.ttc"] if display else []
    ) + [
        "/System/Library/Fonts/PingFang.ttc",
        "/System/Library/Fonts/Hiragino Sans GB.ttc",
        "/System/Library/Fonts/Supplemental/Arial.ttf",
    ]
    for candidate in candidates:
        if Path(candidate).is_file():
            return ImageFont.truetype(candidate, size)
    raise RuntimeError("未找到可用于生成中文轮播的系统字体")


def prepare_banners(data: dict[str, Any], manifest: list[dict[str, Any]]) -> None:
    product_by_slug = {product["slug"]: product for product in data["products"]}
    manifest_by_slug = {item["sourcePage"]: item for item in manifest}
    for banner in data.get("banners", []):
        slug = banner["slug"]
        product = product_by_slug[slug]
        dark = banner["theme"] == "dark"
        canvas = Image.new("RGB", BANNER_SIZE, FOREST if dark else BACKGROUND)
        draw = ImageDraw.Draw(canvas)
        primary = (247, 243, 236) if dark else (46, 42, 39)
        secondary = (200, 206, 197) if dark else (96, 90, 84)

        with Image.open(IMAGE_DIR / f"{slug}.jpg") as opened:
            product_image = opened.convert("RGB").resize((640, 640), Image.Resampling.LANCZOS)
        mask = Image.new("L", product_image.size, 0)
        ImageDraw.Draw(mask).rounded_rectangle((0, 0, 639, 639), radius=28, fill=255)
        canvas.paste(product_image, (800, 100), mask)

        draw.text((90, 88), product["brandKey"].replace("-", " ").upper(), font=banner_font(26), fill=BRASS)
        draw.multiline_text(
            (90, 176),
            banner["title"],
            font=banner_font(68, display=True),
            fill=primary,
            spacing=18,
        )
        draw.rectangle((90, 402, 166, 406), fill=BRASS)
        draw.text((90, 452), banner["subtitle"], font=banner_font(31), fill=secondary)
        button_fill = (247, 243, 236) if dark else FOREST
        button_text = FOREST if dark else (247, 243, 236)
        draw.rounded_rectangle((90, 566, 340, 654), radius=14, fill=button_fill)
        draw.text((142, 590), "查看酒款", font=banner_font(29), fill=button_text)
        draw.text(
            (90, 738),
            "品牌官方资料 · 图片与信息来源见商品详情",
            font=banner_font(23),
            fill=secondary,
        )

        destination = IMAGE_DIR / f"banner-{slug}.jpg"
        canvas.save(destination, "JPEG", quality=92, optimize=True, progressive=True)
        manifest_by_slug[product["sourceUrl"]]["bannerPath"] = local_banner_path(slug)
        print(f"[轮播] {destination.relative_to(ROOT)}")
    MANIFEST_PATH.write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


def build_description(product: dict[str, Any], collected_at: str) -> str:
    fields = [
        ("年份", product["vintage"]),
        ("产区", product["region"]),
        ("葡萄品种", product["variety"]),
        ("类型", product["style"]),
        ("酒精度", product["alcohol"]),
        ("规格", product["specification"]),
        ("侍酒建议", product["serving"]),
    ]
    items = "".join(f"<li>{html.escape(key)}：{html.escape(value)}</li>" for key, value in fields)
    source_url = html.escape(product["sourceUrl"], quote=True)
    source_name = html.escape(product["sourceName"])
    return (
        f"<p><strong>风味</strong>　{html.escape(product['tasting'])}</p>"
        f"<p><strong>配餐</strong>　{html.escape(product['pairing'])}</p>"
        f"<p><strong>酒款信息</strong></p><ul>{items}</ul>"
        f"<p><strong>资料说明</strong>　资料整理自<a href=\"{source_url}\">{source_name}</a>"
        f"（采集日期：{collected_at}），中文文案为整理改写；售价与库存仅用于本地演示，"
        "不代表品牌方实时报价，年份、酒精度及包装以实际交付酒标为准。</p>"
        "<p>理性饮酒，未成年人禁止购买。</p>"
    )


def sql_string(value: Any) -> str:
    if value is None:
        return "NULL"
    if isinstance(value, bool):
        return "1" if value else "0"
    if isinstance(value, (int, float)):
        return str(value)
    text = str(value).replace("\\", "\\\\").replace("'", "''")
    return f"'{text}'"


def upsert(table: str, columns: list[str], values: dict[str, Any], updates: list[str]) -> str:
    assignments = ", ".join(f"{column}=VALUES({column})" for column in updates)
    return (
        f"INSERT INTO {table} ({', '.join(columns)}) VALUES "
        f"({', '.join(sql_string(values[column]) for column in columns)}) "
        f"ON DUPLICATE KEY UPDATE {assignments};"
    )


def generate_sql(data: dict[str, Any]) -> None:
    brand_by_key = {brand["key"]: brand for brand in data["brands"]}
    product_by_slug = {product["slug"]: product for product in data["products"]}
    statements = [
        "-- 真实酒款目录：资料来源见 tools/data/real-catalog.json 与 app/static/catalog/manifest.json",
        "-- 依赖 seed-demo.sql 与 seed-demo2-catalog.sql 中的分类 9/10/12/13/14/15。",
        "-- 仅使用 1001+ 专用种子 ID，不删除旧数据；重复执行不会重置库存或销量。",
        "SET NAMES utf8mb4;",
        "",
        "-- 品牌",
    ]
    brand_columns = ["id", "name", "pic_url", "sort", "description", "status", "creator", "create_time", "updater", "update_time", "deleted", "tenant_id"]
    for brand in data["brands"]:
        values = {
            "id": brand["seedId"],
            "name": brand["name"],
            "pic_url": local_image_path(product_by_slug[brand["picProductSlug"]]),
            "sort": brand["seedId"] - 1000,
            "description": brand["description"],
            "status": 0,
            "creator": "catalog-seed",
            "create_time": "NOW()",
            "updater": "catalog-seed",
            "update_time": "NOW()",
            "deleted": 0,
            "tenant_id": 1,
        }
        # NOW() 是 SQL 表达式，不作为字符串转义。
        rendered = []
        for column in brand_columns:
            rendered.append("NOW()" if column in ("create_time", "update_time") else sql_string(values[column]))
        updates = ["name", "pic_url", "sort", "description", "status", "updater", "update_time", "deleted"]
        assignments = ", ".join(
            f"{column}={'NOW()' if column == 'update_time' else f'VALUES({column})'}" for column in updates
        )
        statements.append(
            f"INSERT INTO product_brand ({', '.join(brand_columns)}) VALUES ({', '.join(rendered)}) "
            f"ON DUPLICATE KEY UPDATE {assignments};"
        )

    spu_columns = [
        "id", "name", "keyword", "introduction", "description", "category_id", "brand_id", "pic_url",
        "slider_pic_urls", "sort", "status", "spec_type", "price", "market_price", "cost_price", "stock",
        "delivery_types", "delivery_template_id", "give_integral", "sub_commission_type", "sales_count",
        "virtual_sales_count", "browse_count", "creator", "create_time", "updater", "update_time", "deleted", "tenant_id",
    ]
    sku_columns = [
        "id", "spu_id", "properties", "price", "market_price", "cost_price", "bar_code", "pic_url", "stock",
        "weight", "volume", "first_brokerage_price", "second_brokerage_price", "sales_count", "property_id",
        "property_name", "value_id", "value_name", "creator", "create_time", "updater", "update_time", "deleted", "tenant_id",
    ]
    statements.extend(["", "-- 商品 SPU"])
    sku_statements = []
    for product in data["products"]:
        image_path = local_image_path(product)
        spu_values = {
            "id": product["seedId"],
            "name": product["name"],
            "keyword": product["keyword"],
            "introduction": product["introduction"],
            "description": build_description(product, data["collectedAt"]),
            "category_id": product["categoryId"],
            "brand_id": brand_by_key[product["brandKey"]]["seedId"],
            "pic_url": image_path,
            "slider_pic_urls": json.dumps([image_path], ensure_ascii=False),
            "sort": product["seedId"],
            "status": 1,
            "spec_type": 0,
            "price": product["price"],
            "market_price": product["marketPrice"],
            "cost_price": 0,
            "stock": product["stock"],
            "delivery_types": "1",
            "delivery_template_id": 0,
            "give_integral": 0,
            "sub_commission_type": 0,
            "sales_count": 0,
            "virtual_sales_count": 0,
            "browse_count": 0,
            "creator": "catalog-seed",
            "updater": "catalog-seed",
            "deleted": 0,
            "tenant_id": 1,
        }
        values_sql = []
        for column in spu_columns:
            if column in ("create_time", "update_time"):
                values_sql.append("NOW()")
            else:
                values_sql.append(sql_string(spu_values[column]))
        spu_updates = [
            "name", "keyword", "introduction", "description", "category_id", "brand_id", "pic_url",
            "slider_pic_urls", "sort", "status", "price", "market_price", "updater", "update_time", "deleted",
        ]
        assignments = ", ".join(
            f"{column}={'NOW()' if column == 'update_time' else f'VALUES({column})'}" for column in spu_updates
        )
        statements.append(
            f"INSERT INTO product_spu ({', '.join(spu_columns)}) VALUES ({', '.join(values_sql)}) "
            f"ON DUPLICATE KEY UPDATE {assignments};"
        )

        sku_values = {
            "id": product["seedId"],
            "spu_id": product["seedId"],
            "properties": "[]",
            "price": product["price"],
            "market_price": product["marketPrice"],
            "cost_price": 0,
            "bar_code": "",
            "pic_url": image_path,
            "stock": product["stock"],
            "weight": 1.2,
            "volume": 0,
            "first_brokerage_price": 0,
            "second_brokerage_price": 0,
            "sales_count": 0,
            "property_id": 0,
            "property_name": "默认",
            "value_id": 0,
            "value_name": "默认",
            "creator": "catalog-seed",
            "updater": "catalog-seed",
            "deleted": 0,
            "tenant_id": 1,
        }
        sku_values_sql = []
        for column in sku_columns:
            if column in ("create_time", "update_time"):
                sku_values_sql.append("NOW()")
            else:
                sku_values_sql.append(sql_string(sku_values[column]))
        sku_updates = [
            "spu_id", "properties", "price", "market_price", "pic_url", "weight", "volume",
            "updater", "update_time", "deleted",
        ]
        sku_assignments = ", ".join(
            f"{column}={'NOW()' if column == 'update_time' else f'VALUES({column})'}" for column in sku_updates
        )
        sku_statements.append(
            f"INSERT INTO product_sku ({', '.join(sku_columns)}) VALUES ({', '.join(sku_values_sql)}) "
            f"ON DUPLICATE KEY UPDATE {sku_assignments};"
        )
    statements.extend(["", "-- 商品 SKU（重复执行不重置库存与销量）", *sku_statements])
    home_ids = ",".join(str(product["seedId"]) for product in data["products"])
    replacements = [
        ('"spuIds":[1,2,3,4]', '"spuIds":[1001,1002,1003,1004]'),
        ('"spuIds":[7,8,10,11]', '"spuIds":[1005,1006,1007,1008]'),
        ('"spuIds":[5,6]', '"spuIds":[1004,1005]'),
    ]
    for index, banner in enumerate(data.get("banners", []), start=1):
        slug = banner["slug"]
        product = product_by_slug[slug]
        old_item = f'{{"type":"img","imgUrl":"/static/demo/banner{index}.png"}}'
        new_item = (
            f'{{"type":"img","imgUrl":"{local_banner_path(slug)}",'
            f'"url":"/pages/goods/index?id={product["seedId"]}"}}'
        )
        replacements.append((old_item, new_item))
    statements.extend(["", "-- 首页三个商品区与轮播：仅替换演示内容，其他装修保持不变"])
    for old, new in replacements:
        statements.extend(
            [
                "UPDATE promotion_diy_page",
                f"SET property = REPLACE(property, {sql_string(old)}, {sql_string(new)}),",
                f"    draft_property = REPLACE(draft_property, {sql_string(old)}, {sql_string(new)})",
                "WHERE id = 1 AND tenant_id = 1;",
            ]
        )
    statements.extend([f"-- 当前商品顺序：{home_ids}", ""])
    SQL_PATH.write_text("\n".join(statements), encoding="utf-8")
    print(f"[SQL] {SQL_PATH.relative_to(ROOT)}")


class AdminImporter:
    def __init__(self, base_url: str, tenant_id: str):
        self.base_url = base_url.rstrip("/")
        self.tenant_id = tenant_id
        self.session = requests.Session()
        self.session.headers.update({"User-Agent": USER_AGENT, "tenant-id": tenant_id})
        self.token = None

    def call(self, method: str, path: str, **kwargs) -> Any:
        headers = kwargs.pop("headers", {})
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        response = self.session.request(method, self.base_url + path, headers=headers, timeout=30, **kwargs)
        response.raise_for_status()
        payload = response.json()
        if payload.get("code") != 0:
            raise RuntimeError(f"{method} {path} 失败：{payload}")
        return payload.get("data")

    def login(self) -> None:
        data = self.call(
            "POST",
            "/admin-api/system/auth/login",
            json={
                "username": os.environ.get("MALL_ADMIN_USERNAME", "admin"),
                "password": os.environ.get("MALL_ADMIN_PASSWORD", "admin123"),
            },
        )
        self.token = data["accessToken"]

    def import_catalog(self, data: dict[str, Any]) -> dict[str, int]:
        product_by_slug = {product["slug"]: product for product in data["products"]}
        brands = self.call("GET", "/admin-api/product/brand/list-all-simple")
        brand_ids = {}
        for brand in data["brands"]:
            payload = {
                "name": brand["name"],
                "picUrl": local_image_path(product_by_slug[brand["picProductSlug"]]),
                "sort": brand["seedId"] - 1000,
                "description": brand["description"],
                "status": 0,
            }
            existing = next((item for item in brands if item.get("name") == brand["name"]), None)
            if existing:
                brand_id = existing["id"]
                self.call("PUT", "/admin-api/product/brand/update", json={**payload, "id": brand_id})
            else:
                brand_id = self.call("POST", "/admin-api/product/brand/create", json=payload)
            brand_ids[brand["key"]] = brand_id
            print(f"[品牌] {brand['name']} -> {brand_id}")

        product_ids = {}
        for product in data["products"]:
            page = self.call(
                "GET",
                "/admin-api/product/spu/page",
                params={"pageNo": 1, "pageSize": 20, "name": product["name"]},
            )
            existing = next((item for item in page["list"] if item.get("name") == product["name"]), None)
            stock = product["stock"]
            sales_count = 0
            virtual_sales_count = 0
            browse_count = 0
            if existing:
                detail = self.call("GET", "/admin-api/product/spu/get-detail", params={"id": existing["id"]})
                sales_count = detail.get("salesCount") or 0
                virtual_sales_count = detail.get("virtualSalesCount") or 0
                browse_count = detail.get("browseCount") or 0
                if detail.get("skus"):
                    stock = detail["skus"][0].get("stock")
                    if stock is None:
                        stock = product["stock"]
            image_path = local_image_path(product)
            sku = {
                "name": "默认",
                "price": product["price"],
                "marketPrice": product["marketPrice"],
                "costPrice": 0,
                "barCode": "",
                "picUrl": image_path,
                "stock": stock,
                "weight": 1.2,
                "volume": 0,
                "firstBrokeragePrice": 0,
                "secondBrokeragePrice": 0,
                "properties": [],
            }
            payload = {
                "name": product["name"],
                "keyword": product["keyword"],
                "introduction": product["introduction"],
                "description": build_description(product, data["collectedAt"]),
                "categoryId": product["categoryId"],
                "brandId": brand_ids[product["brandKey"]],
                "picUrl": image_path,
                "sliderPicUrls": [image_path],
                "sort": product["seedId"],
                "specType": False,
                "deliveryTypes": [1],
                "deliveryTemplateId": 0,
                "giveIntegral": 0,
                "subCommissionType": False,
                "salesCount": sales_count,
                "virtualSalesCount": virtual_sales_count,
                "browseCount": browse_count,
                "skus": [sku],
            }
            if existing:
                product_id = existing["id"]
                self.call("PUT", "/admin-api/product/spu/update", json={**payload, "id": product_id})
            else:
                product_id = self.call("POST", "/admin-api/product/spu/create", json=payload)
            product_ids[product["slug"]] = product_id
            print(f"[商品] {product['name']} -> {product_id}，库存 {stock}")
        return product_ids

    def feature_home(self, data: dict[str, Any], product_ids: dict[str, int]) -> None:
        page_meta = self.call("GET", "/admin-api/promotion/diy-page/get", params={"id": 1})
        if page_meta.get("hasUnpublishedDraft"):
            raise RuntimeError("首页存在未发布草稿，为避免覆盖其他编辑内容，本次未修改首页")
        page = self.call("GET", "/admin-api/promotion/diy-page/get-property", params={"id": 1})

        def parse_property(raw: Any) -> dict[str, Any]:
            if isinstance(raw, str):
                return json.loads(raw)
            return raw or {}

        original = parse_property(page.get("property"))
        home = copy.deepcopy(original)
        components = home.get("components") or []
        products = data["products"]
        section_slugs = {
            "甄选好物": [product["slug"] for product in products[:4]],
            "风土之选": [product["slug"] for product in products[4:]],
            "礼赠 · 心意之选": ["mouton-cadet-rose-mathilde", "moet-imperial-brut"],
        }
        expected_sections = {}
        for index, component in enumerate(components[:-1]):
            if component.get("id") != "SectionTitle":
                continue
            title = (component.get("property") or {}).get("title")
            if title not in section_slugs:
                continue
            candidate = components[index + 1]
            if candidate.get("id") != "ProductCard":
                raise RuntimeError(f"首页「{title}」后未找到商品卡片，未修改首页")
            expected_ids = [product_ids[slug] for slug in section_slugs[title]]
            candidate.setdefault("property", {})["spuIds"] = expected_ids
            expected_sections[title] = expected_ids
        if set(expected_sections) != set(section_slugs):
            raise RuntimeError("首页三个商品区未完整匹配，未修改其他装修内容")

        carousel = next((component for component in components if component.get("id") == "Carousel"), None)
        if carousel is None:
            raise RuntimeError("首页未找到轮播组件")
        carousel_items = carousel.setdefault("property", {}).setdefault("items", [])
        if len(carousel_items) < len(data.get("banners", [])):
            raise RuntimeError("首页轮播数量不足，未修改首页")
        expected_banners = []
        for index, banner in enumerate(data.get("banners", [])):
            slug = banner["slug"]
            item = carousel_items[index]
            item["type"] = "img"
            item["imgUrl"] = local_banner_path(slug)
            item["url"] = f"/pages/goods/index?id={product_ids[slug]}"
            expected_banners.append({"imgUrl": item["imgUrl"], "url": item["url"]})

        property_text = json.dumps(home, ensure_ascii=False, separators=(",", ":"))
        if len(property_text) > 4096:
            raise RuntimeError(f"首页配置长度为 {len(property_text)}，超过当前 property 字段的 4096 字符上限")
        backup = ROOT / ".tmp" / "home-before-real-catalog.json"
        backup.parent.mkdir(parents=True, exist_ok=True)
        backup.write_text(json.dumps(original, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

        self.call(
            "PUT",
            "/admin-api/promotion/diy-page/update-property",
            json={"id": 1, "property": property_text},
        )
        published = self.call(
            "POST",
            "/admin-api/promotion/diy-page/publish",
            json={"id": 1, "remark": "首页商品区与轮播替换为真实酒款"},
        )
        response = requests.get(
            self.base_url + "/app-api/promotion/diy-template/used",
            headers={"tenant-id": self.tenant_id},
            timeout=30,
        )
        response.raise_for_status()
        payload = response.json()
        if payload.get("code") != 0:
            raise RuntimeError(f"读取已发布首页失败：{payload}")
        actual_components = (payload.get("data") or {})["home"].get("components") or []
        for index, component in enumerate(actual_components[:-1]):
            title = (component.get("property") or {}).get("title")
            if title in expected_sections:
                actual_ids = (actual_components[index + 1].get("property") or {}).get("spuIds")
                if actual_ids != expected_sections[title]:
                    raise RuntimeError(f"首页「{title}」发布校验失败：{actual_ids}")
        actual_carousel = next(
            (component for component in actual_components if component.get("id") == "Carousel"), {}
        )
        actual_items = (actual_carousel.get("property") or {}).get("items") or []
        actual_banners = [
            {"imgUrl": item.get("imgUrl"), "url": item.get("url")}
            for item in actual_items[: len(expected_banners)]
        ]
        if actual_banners != expected_banners:
            raise RuntimeError(f"首页轮播发布校验失败：{actual_banners}")
        print(f"[首页] 三个商品区与 {len(expected_banners)} 张真实轮播已发布，发布结果 {published}")


def verify(data: dict[str, Any], base_url: str, tenant_id: str) -> None:
    for product in data["products"]:
        image_file = IMAGE_DIR / f"{product['slug']}.jpg"
        if not image_file.is_file() or image_file.stat().st_size == 0:
            raise RuntimeError(f"本地图片缺失：{image_file}")
    for banner in data.get("banners", []):
        banner_file = IMAGE_DIR / f"banner-{banner['slug']}.jpg"
        if not banner_file.is_file() or banner_file.stat().st_size == 0:
            raise RuntimeError(f"本地轮播缺失：{banner_file}")
    response = requests.get(
        base_url.rstrip("/") + "/app-api/product/spu/page",
        params={"pageNo": 1, "pageSize": 100},
        headers={"tenant-id": tenant_id},
        timeout=30,
    )
    response.raise_for_status()
    payload = response.json()
    if payload.get("code") != 0:
        raise RuntimeError(f"商品分页校验失败：{payload}")
    products = payload["data"]["list"]
    real_product_ids = set()
    for expected in data["products"]:
        actual = next((item for item in products if item.get("name") == expected["name"]), None)
        if not actual:
            raise RuntimeError(f"前台未找到商品：{expected['name']}")
        if actual.get("picUrl") != local_image_path(expected):
            raise RuntimeError(f"商品图片路径不正确：{expected['name']} -> {actual.get('picUrl')}")
        real_product_ids.add(actual["id"])
        detail_response = requests.get(
            base_url.rstrip("/") + "/app-api/product/spu/get-detail",
            params={"id": actual["id"]},
            headers={"tenant-id": tenant_id},
            timeout=30,
        )
        detail_response.raise_for_status()
        detail_payload = detail_response.json()
        detail = detail_payload.get("data") or {}
        if detail_payload.get("code") != 0 or expected["sourceUrl"] not in (detail.get("description") or ""):
            raise RuntimeError(f"商品详情或来源链接校验失败：{expected['name']}")
        print(f"[校验通过] {actual['id']} {expected['name']}")

    diy_response = requests.get(
        base_url.rstrip("/") + "/app-api/promotion/diy-template/used",
        headers={"tenant-id": tenant_id},
        timeout=30,
    )
    diy_response.raise_for_status()
    diy_payload = diy_response.json()
    home_components = ((diy_payload.get("data") or {}).get("home") or {}).get("components") or []
    for index, component in enumerate(home_components[:-1]):
        if component.get("id") != "SectionTitle":
            continue
        candidate = home_components[index + 1]
        if candidate.get("id") != "ProductCard":
            continue
        title = (component.get("property") or {}).get("title") or "未命名商品区"
        ids = (candidate.get("property") or {}).get("spuIds") or []
        if not ids or not set(ids).issubset(real_product_ids):
            raise RuntimeError(f"首页「{title}」仍引用旧演示商品：{ids}")
    carousel = next((component for component in home_components if component.get("id") == "Carousel"), None)
    carousel_items = (carousel or {}).get("property", {}).get("items") or []
    expected_banner_count = len(data.get("banners", []))
    if len(carousel_items) < expected_banner_count:
        raise RuntimeError("首页轮播数量不足")
    for item in carousel_items[:expected_banner_count]:
        if not (item.get("imgUrl") or "").startswith("/static/catalog/banner-") or not item.get("url"):
            raise RuntimeError(f"首页仍引用旧轮播或缺少商品链接：{item}")
    print(f"共校验 {len(data['products'])} 款真实商品；前台分页当前共 {payload['data']['total']} 款，首页商品区与轮播均为真实内容。")


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--import-api", action="store_true", help="通过管理接口导入，而不只是生成 SQL")
    parser.add_argument("--feature-home", action="store_true", help="导入后更新首页「风土之选」")
    parser.add_argument("--verify-only", action="store_true", help="只校验本地文件和前台 API，不修改数据")
    parser.add_argument("--skip-download", action="store_true", help="复用已下载并优化的图片")
    parser.add_argument("--base-url", default=os.environ.get("MALL_BASE_URL", "http://127.0.0.1:48080"))
    parser.add_argument("--tenant-id", default=os.environ.get("MALL_TENANT_ID", "1"))
    args = parser.parse_args()
    if args.feature_home and not args.import_api:
        parser.error("--feature-home 必须与 --import-api 同用")

    data = load_catalog()
    if args.verify_only:
        verify(data, args.base_url, args.tenant_id)
        return
    manifest = prepare_images(data, skip_download=args.skip_download)
    prepare_banners(data, manifest)
    generate_sql(data)
    if args.import_api:
        importer = AdminImporter(args.base_url, args.tenant_id)
        importer.login()
        product_ids = importer.import_catalog(data)
        if args.feature_home:
            importer.feature_home(data, product_ids)
        verify(data, args.base_url, args.tenant_id)


if __name__ == "__main__":
    main()
