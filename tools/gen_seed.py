
import json

BASE = 'http://127.0.0.1:3000'
OUT = '/Users/aaron/Documents/project/mall/sql/seed-demo.sql'

def esc(s):
    return str(s).replace('\\', '\\\\').replace("'", "''")

def j(o):
    return esc(json.dumps(o, ensure_ascii=False))

tabbar = {
    "mode": 1,
    "theme": "brand",
    "items": [
        {"text": "首页", "url": "/pages/index/index", "iconUrl": BASE + "/static/demo/tab-home.png",
         "activeIconUrl": BASE + "/static/demo/tab-home-active.png", "dot": False, "badge": ""},
        {"text": "分类", "url": "/pages/index/category", "iconUrl": BASE + "/static/demo/tab-grid.png",
         "activeIconUrl": BASE + "/static/demo/tab-grid-active.png", "dot": False, "badge": ""},
        {"text": "购物车", "url": "/pages/index/cart", "iconUrl": BASE + "/static/demo/tab-cart.png",
         "activeIconUrl": BASE + "/static/demo/tab-cart-active.png", "dot": False, "badge": ""},
        {"text": "我的", "url": "/pages/index/user", "iconUrl": BASE + "/static/demo/tab-user.png",
         "activeIconUrl": BASE + "/static/demo/tab-user-active.png", "dot": False, "badge": ""},
    ],
    "style": {"bgType": "color", "bgColor": "#FFFFFF", "color": "#8C8478", "activeColor": "#16312B"},
    "badgeStyle": {"backgroundColor": "#C9A227"},
}

def menu_item(title, icon, url):
    return {"title": title, "subtitle": "", "iconUrl": BASE + "/static/demo/" + icon,
            "url": url, "titleColor": "#16312B", "subtitleColor": "#A8A094",
            "badge": {"show": False, "text": "", "bgColor": "#C9A227", "textColor": "#FFFFFF"}}

def banner(i):
    return {"type": "img", "imgUrl": BASE + "/static/demo/banner%d.png" % i}

home = {
    "page": {"backgroundColor": "#F7F4EE"},
    "navigationBar": {"styleType": "inner", "showType": "always", "color": "#F7F4EE",
                      "otherCells": [], "mpCells": []},
    "components": [
        {"id": "BrandHeader", "property": {"placeholder": "搜索品牌好物", "style": {"paddingTop": 8}}},
        {"id": "Carousel", "property": {
            "type": "default", "height": 150, "indicator": "dot", "autoplay": True, "interval": 4,
            "items": [banner(1), banner(2), banner(3)],
            "style": {"marginTop": 4, "borderTopLeftRadius": 16, "borderTopRightRadius": 16,
                      "borderBottomLeftRadius": 16, "borderBottomRightRadius": 16,
                      "marginLeft": 32, "marginRight": 32}}},
        {"id": "MenuGrid", "property": {
            "column": 4, "border": False, "space": 4,
            "list": [
                menu_item("新品首发", "cat1.png", "/pages/index/search?keyword=新品"),
                menu_item("礼赠臻选", "cat2.png", "/pages/gift/index"),
                menu_item("会员中心", "cat3.png", "/pages/index/user"),
                menu_item("全部分类", "cat4.png", "/pages/index/category"),
            ],
            "style": {"marginTop": 16, "marginBottom": 8, "paddingTop": 16, "paddingBottom": 16}}},
        {"id": "MemberCard", "property": {
            "stats": [{"value": "1,280", "label": "积分"}, {"value": "3", "label": "优惠券"},
                      {"value": "2", "label": "礼赠卡"}],
            "style": {"marginTop": 8}}},
        {"id": "CouponStrip", "property": {
            "list": [
                {"amount": 50, "condition": "满 300 可用", "name": "新人礼"},
                {"amount": 20, "condition": "满 100 可用", "name": "会员券"},
                {"amount": 10, "condition": "无门槛", "name": "回购券"},
            ],
            "style": {"marginTop": 20, "marginBottom": 4}}},
        {"id": "SectionTitle", "property": {
            "title": "甄选好物", "subtitle": "BRAND SELECT", "more": "全部",
            "url": "/pages/index/category"}},
        {"id": "ProductCard", "property": {
            "spuIds": [1, 2, 3, 4], "layoutType": "twoCol", "space": 10,
            "fields": {
                "name": {"show": True, "color": "#16312B"},
                "introduction": {"show": True, "color": "#A8A094"},
                "price": {"show": True, "color": "#16312B"}, "marketPrice": {"show": True, "color": "#B9B0A0"},
                "stock": {"show": False}, "salesCount": {"show": True}},
            "badge": {"show": False}, "borderRadiusTop": 12, "borderRadiusBottom": 12,
            "btnBuy": {"type": "text", "text": "购买", "bgBeginColor": "#16312B", "bgEndColor": "#2C554A"},
            "style": {"paddingLeft": 32, "paddingRight": 32, "marginTop": 4}}},
        {"id": "SectionTitle", "property": {
            "title": "礼赠 · 心意之选", "subtitle": "GIFTING", "more": "去看看",
            "url": "/pages/gift/index"}},
        {"id": "ProductCard", "property": {
            "spuIds": [5, 6], "layoutType": "oneColBigImg", "space": 10,
            "fields": {
                "name": {"show": True, "color": "#16312B"},
                "introduction": {"show": True, "color": "#A8A094"},
                "price": {"show": True}, "marketPrice": {"show": True},
                "stock": {"show": False}, "salesCount": {"show": True}},
            "badge": {"show": False}, "borderRadiusTop": 12, "borderRadiusBottom": 12,
            "btnBuy": {"type": "text", "text": "购买", "bgBeginColor": "#16312B", "bgEndColor": "#2C554A"},
            "style": {"paddingLeft": 32, "paddingRight": 32, "marginTop": 4, "marginBottom": 24}}},
    ],
}

user = {
    "page": {"backgroundColor": "#F7F4EE"},
    "navigationBar": {"styleType": "inner", "showType": "always", "color": "#F7F4EE",
                      "otherCells": [], "mpCells": []},
    "components": [
        {"id": "UserCard", "property": {"style": {"paddingLeft": 24, "paddingRight": 24, "paddingTop": 12}}},
    ],
}

sql = []
sql.append("SET NAMES utf8mb4;")
sql.append("DELETE FROM promotion_diy_template WHERE id = 1;")
sql.append("DELETE FROM promotion_diy_page WHERE id IN (1,2);")
sql.append("INSERT INTO promotion_diy_template (id, name, used, used_time, remark, preview_pic_urls, property, creator, create_time, updater, update_time, deleted, tenant_id) VALUES "
           "(1, '品牌商城模板', 1, NOW(), '默认模板', NULL, '%s', 'system', NOW(), 'system', NOW(), 0, 1);" % j({"tabBar": tabbar}))
sql.append("INSERT INTO promotion_diy_page (id, template_id, name, remark, preview_pic_urls, property, creator, create_time, updater, update_time, deleted, tenant_id) VALUES "
           "(1, 1, '首页', '首页', NULL, '%s', 'system', NOW(), 'system', NOW(), 0, 1)," % j(home))
sql.append("(2, 1, '我的', '我的', NULL, '%s', 'system', NOW(), 'system', NOW(), 0, 1);" % j(user))

cats = [(1, '数码'), (2, '美妆'), (3, '食品'), (4, '家居')]
sql.append("DELETE FROM product_category WHERE id BETWEEN 1 AND 4;")
for cid, name in cats:
    sql.append("INSERT INTO product_category (id, parent_id, name, pic_url, sort, status, creator, create_time, updater, update_time, deleted, tenant_id) VALUES "
               "(%d, 0, '%s', '%s', %d, 0, 'system', NOW(), 'system', NOW(), 0, 1);" % (cid, name, BASE + '/static/demo/cat%d.png' % cid, cid))

products = [
    (1, '无线降噪耳机', '主动降噪 · 40h 续航 · Hi-Res 音质', 1, 39900, 49900, 120),
    (2, '轻透保湿精华水', '敏感肌适用 · 补水保湿 · 150ml', 2, 12900, 16900, 300),
    (3, '手冲咖啡礼盒', '云南日晒豆 · 6 种风味 · 挂耳装', 3, 9900, 13900, 500),
    (4, '香薰加湿器', '静音雾化 · 暖光氛围灯 · 300ml', 4, 15900, 19900, 200),
    (5, '头层牛皮通勤包', '大容量 · 可放 14 寸笔记本', 4, 45900, 59900, 60),
    (6, '每日坚果礼盒', '30 包装 · 6 种坚果 · 独立小袋', 3, 8900, 11900, 800),
]
sql.append("DELETE FROM product_spu WHERE id BETWEEN 1 AND 6;")
sql.append("DELETE FROM product_sku WHERE id BETWEEN 1 AND 6;")
for pid, name, intro, cat, price, market, stock in products:
    slider = json.dumps([BASE + '/static/demo/p%d.png' % pid], ensure_ascii=False)
    sql.append(
        "INSERT INTO product_spu (id, name, keyword, introduction, description, category_id, brand_id, pic_url, slider_pic_urls, sort, status, spec_type, price, market_price, cost_price, stock, delivery_types, delivery_template_id, give_integral, sub_commission_type, sales_count, virtual_sales_count, browse_count, creator, create_time, updater, update_time, deleted, tenant_id) VALUES "
        "(%d, '%s', '%s', '%s', '<p>%s</p>', %d, 0, '%s', '%s', %d, 1, 0, %d, %d, 0, %d, '1', 0, 0, 0, %d, 0, 0, 'system', NOW(), 'system', NOW(), 0, 1);" % (
            pid, esc(name), esc(name), esc(intro), esc(intro), cat,
            BASE + '/static/demo/p%d.png' % pid, esc(slider), pid, price, market, stock, stock // 2))
    sql.append(
        "INSERT INTO product_sku (id, spu_id, properties, price, market_price, cost_price, bar_code, pic_url, stock, weight, volume, first_brokerage_price, second_brokerage_price, sales_count, property_id, property_name, value_id, value_name, creator, create_time, updater, update_time, deleted, tenant_id) VALUES "
        "(%d, %d, '[]', %d, %d, 0, '', '%s', %d, 0, 0, 0, 0, 0, 0, '默认', 0, '默认', 'system', NOW(), 'system', NOW(), 0, 1);" % (
            pid, pid, price, market, BASE + '/static/demo/p%d.png' % pid, stock))

open(OUT, 'w', encoding='utf-8').write('\n'.join(sql) + '\n')
print('wrote', OUT)