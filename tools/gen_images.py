# -*- coding: utf-8 -*-
"""
杯间酒里（ATELIER）演示素材生成器 · V2.1 Typography-first

设计原则：
  - 商品图只保留「瓶身 + 柔和光晕」，不在图片里烧标题/副标题（排版交给前端组件）；
  - Banner 作为品牌海报，文字使用真实排版参数（字号阶梯 / 字距 / 行高）；
  - 图标统一为 1.5~2px 线性描边，圆角端点，替代原先的「汉字圆片」与实心黑图形；
  - 所有栅格图先 4x 超采样再缩小，保证小程序与 H5 高分屏清晰。

运行：python3 tools/gen_images.py
"""
from pathlib import Path

from PIL import Image, ImageChops, ImageDraw, ImageFilter, ImageFont

OUT = Path(__file__).resolve().parents[1] / 'app' / 'static' / 'demo'
OUT.mkdir(parents=True, exist_ok=True)
ICONS = Path(__file__).resolve().parents[1] / 'app' / 'static' / 'icons'
ICONS.mkdir(parents=True, exist_ok=True)

# ---------------------------------------------------------------------------
# 品牌色板（与 app/sheep/scss/theme/_v2-tokens.scss 保持一致）
# ---------------------------------------------------------------------------
PAPER = (248, 245, 241)
CARD = (255, 253, 250)
OLIVE = (111, 118, 105)
OLIVE_DARK = (78, 85, 73)
OLIVE_LIGHT = (141, 148, 135)
SAND = (216, 205, 189)
BROWN = (46, 42, 39)
BODY = (70, 65, 61)
MUTED = (120, 111, 102)
WINE = (140, 83, 75)

HEI = '/System/Library/Fonts/STHeiti Medium.ttc'
HEI_LIGHT = '/System/Library/Fonts/STHeiti Light.ttc'
SONG = '/System/Library/Fonts/Supplemental/Songti.ttc'

SS = 4  # 图标超采样倍数


def font(size, serif=False, light=False):
    if serif:
        return ImageFont.truetype(SONG, size)
    return ImageFont.truetype(HEI_LIGHT if light else HEI, size)


def text_width(draw, text, f, spacing=0.0):
    box = draw.textbbox((0, 0), text, font=f)
    return box[2] - box[0] + spacing * max(0, len(text) - 1)


def draw_tracked(draw, xy, text, f, fill, spacing=0.0, anchor_center_x=None):
    """逐字绘制，支持字距；返回结束 x。"""
    x, y = xy
    if anchor_center_x is not None:
        x = anchor_center_x - text_width(draw, text, f, spacing) / 2
    for ch in text:
        box = draw.textbbox((0, 0), ch, font=f)
        draw.text((x, y), ch, font=f, fill=fill)
        x += box[2] - box[0] + spacing
    return x


def vgradient(size, top, bottom):
    """竖向渐变背景。"""
    w, h = size
    img = Image.new('RGB', size, top)
    px = img.load()
    for y in range(h):
        t = y / max(1, h - 1)
        r = round(top[0] + (bottom[0] - top[0]) * t)
        g = round(top[1] + (bottom[1] - top[1]) * t)
        b = round(top[2] + (bottom[2] - top[2]) * t)
        for x in range(w):
            px[x, y] = (r, g, b)
    return img


def soft_ellipse(base, box, color, alpha):
    layer = Image.new('RGBA', base.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.ellipse(box, fill=(*color, alpha))
    layer = layer.filter(ImageFilter.GaussianBlur(max(2, base.size[0] // 120)))
    base.alpha_composite(layer)


# ---------------------------------------------------------------------------
# 瓶身插画
# ---------------------------------------------------------------------------
def bottle(base, cx, top, scale=1.0, color=(139, 151, 111), accent=WINE, text=True, shape='bordeaux'):
    """在 RGBA 画布上绘制一只编辑感酒瓶（无描边、带高光与阴影）。

    shape: bordeaux 直肩波尔多瓶 / burgundy 溜肩勃艮第瓶 / champagne 起泡瓶 / flute 细长雷司令瓶
    """
    # 不同瓶型的宽度、颈长、肩部落差（更接近真实货架上的瓶型差异）
    variants = {
        'bordeaux': dict(w=128, neck_w=42, neck_h=96, shoulder=84, radius=34, cap=OLIVE_DARK),
        'burgundy': dict(w=134, neck_w=36, neck_h=92, shoulder=116, radius=46, cap=OLIVE_DARK),
        'champagne': dict(w=142, neck_w=44, neck_h=116, shoulder=96, radius=40, cap=(170, 142, 84)),
        'flute': dict(w=104, neck_w=30, neck_h=126, shoulder=78, radius=28, cap=OLIVE_DARK),
    }
    v = variants.get(shape, variants['bordeaux'])
    w = v['w'] * scale
    h = 352 * scale
    neck_w = v['neck_w'] * scale
    neck_h = v['neck_h'] * scale
    body_top = top + neck_h - 10 * scale
    body_bottom = top + h
    size = base.size

    # 地面阴影
    soft_ellipse(
        base,
        (cx - w * 0.78, body_bottom - 4 * scale, cx + w * 0.78, body_bottom + 30 * scale),
        (46, 42, 39),
        42,
    )

    # 用蒙版一次性填充瓶身轮廓，避免多边形与矩形拼接处的接缝
    mask = Image.new('L', size, 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle(
        (cx - neck_w / 2, top, cx + neck_w / 2, top + neck_h + 8 * scale),
        radius=int(6 * scale),
        fill=255,
    )
    md.polygon(
        [
            (cx - neck_w / 2, top + neck_h - 12 * scale),
            (cx + neck_w / 2, top + neck_h - 12 * scale),
            (cx + w / 2, body_top + v['shoulder'] * scale),
            (cx - w / 2, body_top + v['shoulder'] * scale),
        ],
        fill=255,
    )
    md.rounded_rectangle(
        (cx - w / 2, body_top + 42 * scale, cx + w / 2, body_bottom),
        radius=int(v['radius'] * scale),
        fill=255,
    )

    body_layer = Image.new('RGBA', size, (*color, 255))
    body_layer.putalpha(mask)
    base.alpha_composite(body_layer)

    # 左高光（裁进瓶身内）
    shape = Image.new('L', size, 0)
    ImageDraw.Draw(shape).rounded_rectangle(
        (cx - w * 0.34, body_top + 18 * scale, cx - w * 0.17, body_bottom - 24 * scale),
        radius=int(14 * scale),
        fill=70,
    )
    hl = Image.new('RGBA', size, (255, 255, 255, 255))
    hl.putalpha(ImageChops.multiply(mask, shape).filter(ImageFilter.GaussianBlur(max(1, 3 * scale))))
    base.alpha_composite(hl)

    d = ImageDraw.Draw(base)

    # 瓶帽
    d.rounded_rectangle(
        (cx - neck_w / 2 - 4 * scale, top - 12 * scale, cx + neck_w / 2 + 4 * scale, top + 24 * scale),
        radius=int(5 * scale),
        fill=(*v['cap'], 255),
    )
    if shape == 'champagne':
        # 起泡酒的金箔包颈
        d.rounded_rectangle(
            (cx - neck_w / 2 - 5 * scale, top - 14 * scale, cx + neck_w / 2 + 5 * scale, top + 46 * scale),
            radius=int(4 * scale),
            fill=(178, 150, 92, 255),
        )
        d.rectangle(
            (cx - neck_w / 2 - 5 * scale, top + 40 * scale, cx + neck_w / 2 + 5 * scale, top + 46 * scale),
            fill=(255, 255, 255, 26),
        )
    d.rectangle(
        (cx - neck_w / 2 - 4 * scale, top + 18 * scale, cx + neck_w / 2 + 4 * scale, top + 24 * scale),
        fill=(255, 255, 255, 16),
    )

    if not text:
        return

    # 酒标：只保留品牌名与一条酒红细线，克制留白
    label_w = w * 0.7
    label_top = body_top + 96 * scale
    label_h = 92 * scale
    d.rounded_rectangle(
        (cx - label_w / 2, label_top, cx + label_w / 2, label_top + label_h),
        radius=int(3 * scale),
        fill=(*CARD, 255),
    )
    f_label = font(max(9, int(13 * scale)), serif=True)
    draw_tracked(
        d,
        (0, label_top + 22 * scale),
        'ATELIER',
        f_label,
        BROWN,
        spacing=max(0.8, 1.9 * scale),
        anchor_center_x=cx,
    )
    d.line(
        [(cx - label_w * 0.26, label_top + 56 * scale), (cx + label_w * 0.26, label_top + 56 * scale)],
        fill=accent,
        width=max(1, int(2 * scale)),
    )


# ---------------------------------------------------------------------------
# 商品图：只画瓶中景 + 柔光，不烧文字
# ---------------------------------------------------------------------------
def product(name, color, accent, count=1, shape='bordeaux', accent2=None):
    # 透明底：让商品图能适配任意卡片底色（米白 / 柔沙 / 纯白）
    img = Image.new('RGBA', (600, 720), (0, 0, 0, 0))
    soft_ellipse(img, (44, 40, 556, 552), accent, 34)
    soft_ellipse(img, (118, 114, 482, 478), (255, 255, 255), 150)
    accent2 = accent2 or accent

    if count >= 3:
        bottle(img, 196, 170, 0.7, color, accent, shape=shape)
        bottle(img, 300, 148, 0.76, color, accent2, shape=shape)
        bottle(img, 404, 166, 0.7, color, accent, shape=shape)
    elif count == 2:
        bottle(img, 244, 152, 0.8, tuple(max(0, c - 12) for c in color), accent, shape=shape)
        bottle(img, 358, 132, 0.88, color, accent2, shape=shape)
    else:
        bottle(img, 300, 96, 1.12, color, accent, shape=shape)

    img.save(OUT / name, optimize=True)


products = [
    # 原有 6 款
    ('p1.png', (139, 151, 111), (178, 181, 134), 1, 'bordeaux'),
    ('p2.png', (177, 119, 105), (191, 139, 128), 1, 'bordeaux'),
    ('p3.png', (92, 63, 61), (133, 96, 100), 1, 'bordeaux'),
    ('p4.png', (115, 145, 148), (82, 142, 167), 1, 'champagne'),
    ('p5.png', (106, 119, 91), (171, 150, 111), 2, 'bordeaux'),
    ('p6.png', (126, 143, 101), (158, 173, 116), 1, 'bordeaux'),
    # V3 新增：真实风土结构（产区 / 品种 / 瓶型）
    ('p7.png', (176, 188, 148), (150, 168, 110), 1, 'bordeaux'),   # 马尔堡长相思
    ('p8.png', (196, 178, 120), (186, 150, 82), 1, 'burgundy'),    # 勃艮第霞多丽
    ('p9.png', (186, 190, 146), (168, 172, 104), 1, 'flute'),      # 摩泽尔雷司令
    ('p10.png', (216, 168, 158), (196, 132, 124), 1, 'burgundy'),  # 普罗旺斯桃红
    ('p11.png', (206, 190, 146), (184, 156, 96), 1, 'champagne'),  # 香槟
    ('p12.png', (74, 48, 58), (118, 70, 84), 1, 'bordeaux'),       # 巴罗萨西拉
    ('p13.png', (110, 58, 58), (146, 92, 80), 1, 'bordeaux'),      # 里奥哈丹魄
    ('p14.png', (72, 40, 46), (150, 96, 96), 1, 'bordeaux'),        # 玛歌
    ('p15.png', (140, 72, 74), (178, 112, 106), 1, 'burgundy'),    # 夜丘黑皮诺
    ('p16.png', (86, 46, 50), (128, 72, 70), 1, 'bordeaux'),        # 宁夏赤霞珠
    ('p17.png', (168, 176, 136), (190, 150, 90), 2, 'bordeaux', (96, 52, 56)),  # 白中白双支
    ('p18.png', (78, 44, 50), (150, 104, 96), 3, 'bordeaux', (110, 58, 58)),    # 波尔多整箱
]
for args in products:
    product(*args)


def placeholder(name):
    img = vgradient((600, 720), (248, 245, 241), (240, 235, 228)).convert('RGBA')
    d = ImageDraw.Draw(img)
    bottle(img, 300, 150, 0.95, OLIVE_LIGHT, SAND, text=False)
    draw_tracked(
        d, (0, 556), '杯间酒里', font(30, serif=True), BROWN, spacing=3, anchor_center_x=300
    )
    draw_tracked(d, (0, 610), '图片暂未加载', font(20), MUTED, spacing=1.4, anchor_center_x=300)
    img.convert('RGB').save(OUT / name, optimize=True)


placeholder('wine-placeholder.png')


# ---------------------------------------------------------------------------
# 品牌 Banner：真实排版参数（眉题 / 主标题 / 副标题 / 细线 / CTA）
# ---------------------------------------------------------------------------
def banner(name, headline, subline, eyebrow, dark=False, accent=OLIVE):
    if dark:
        img = vgradient((750, 420), (86, 94, 82), (66, 73, 62)).convert('RGBA')
        text_main = (250, 247, 242)
        text_sub = (226, 221, 212)
    else:
        img = vgradient((750, 420), (242, 236, 226), (232, 224, 212)).convert('RGBA')
        text_main = BROWN
        text_sub = BODY

    # 背景构成：右侧大圆 + 酒红弧形点缀
    soft_ellipse(img, (430, -150, 900, 310), accent if dark else OLIVE, 90 if dark else 42)
    soft_ellipse(img, (520, 150, 940, 560), (255, 255, 255) if dark else SAND, 26)
    d = ImageDraw.Draw(img)

    bottle(img, 596, 62, 0.84, (125, 137, 103) if not dark else (118, 130, 100), accent)

    # 眉题
    draw_tracked(
        d, (48, 46), eyebrow, font(15), (SAND if dark else OLIVE_DARK), spacing=3.4
    )
    # 主标题（衬线）
    draw_tracked(d, (46, 86), headline, font(41, serif=True), text_main, spacing=2.2)
    # 副标题
    draw_tracked(d, (48, 158), subline, font(20), text_sub, spacing=1.6)
    # 细分隔线
    d.line([(48, 206), (118, 206)], fill=(SAND if dark else WINE), width=2)
    # CTA 胶囊
    cta_box = (46, 236, 194, 292)
    d.rounded_rectangle(cta_box, radius=28, outline=(SAND if dark else OLIVE_DARK), width=1)
    draw_tracked(d, (0, 254), '即刻探索', font(19), text_main, spacing=2, anchor_center_x=120)

    img.convert('RGB').save(OUT / name, optimize=True)


banner(
    'banner1.png',
    '把日常，倒成一杯松弛',
    '低度微醺 · 品牌直营佳酿',
    'ATELIER · WINE COLLECTION',
)
banner(
    'banner2.png',
    '杯间礼赠，心意有礼',
    '为重要的人，挑选刚刚好的风味',
    'GIFTING · SELECTION',
    dark=True,
    accent=WINE,
)
banner(
    'banner3.png',
    '干净风味，简单选择',
    '从清爽干白到细腻气泡',
    'DISCOVER · YOUR TASTE',
    accent=(90, 108, 125),
)


# ---------------------------------------------------------------------------
# 线性图标工具（4x 超采样）
# ---------------------------------------------------------------------------
def round_polyline(d, points, fill, width):
    for a, b in zip(points, points[1:]):
        d.line([a, b], fill=fill, width=width)
    r = width / 2
    for p in points:
        d.ellipse((p[0] - r, p[1] - r, p[0] + r, p[1] + r), fill=fill)


def icon_canvas(size):
    return Image.new('RGBA', (size * SS, size * SS), (0, 0, 0, 0))


def down(img, size):
    return img.resize((size, size), Image.LANCZOS)


# ---------------------------------------------------------------------------
# 宫格分类图标：线性图形 + 浅染圆底（替代汉字圆片）
# ---------------------------------------------------------------------------
def category_icon(name, kind, tint):
    size = 144
    img = icon_canvas(size)
    d = ImageDraw.Draw(img)
    s = SS
    d.ellipse((2 * s, 2 * s, 142 * s, 142 * s), fill=(*tint, 255))

    stroke = 3 * s
    col = (*OLIVE_DARK, 255)
    # 图标安全区 40..104
    if kind == 'bottle':
        # 完整瓶身闭合轮廓：瓶口—瓶颈—肩—瓶身—瓶底
        round_polyline(
            d,
            [
                (67 * s, 40 * s), (77 * s, 40 * s), (77 * s, 62 * s),
                (86 * s, 78 * s), (86 * s, 104 * s), (58 * s, 104 * s),
                (58 * s, 78 * s), (67 * s, 62 * s), (67 * s, 40 * s),
            ],
            col,
            stroke,
        )
        d.line([(63 * s, 86 * s), (81 * s, 86 * s)], fill=col, width=stroke)
    elif kind == 'gift':
        # 盒身 + 盒盖 + 缎带 + 双环蝴蝶结
        d.rounded_rectangle((50 * s, 70 * s, 94 * s, 106 * s), radius=3 * s, outline=col, width=stroke)
        d.rounded_rectangle((46 * s, 56 * s, 98 * s, 70 * s), radius=3 * s, outline=col, width=stroke)
        d.line([(72 * s, 56 * s), (72 * s, 106 * s)], fill=col, width=stroke)
        d.arc((56 * s, 36 * s, 71 * s, 56 * s), 0, 360, fill=col, width=stroke)
        d.arc((73 * s, 36 * s, 88 * s, 56 * s), 0, 360, fill=col, width=stroke)
    elif kind == 'member':
        d.rounded_rectangle((42 * s, 56 * s, 102 * s, 94 * s), radius=6 * s, outline=col, width=stroke)
        d.line([(42 * s, 70 * s), (102 * s, 70 * s)], fill=col, width=stroke)
        d.rounded_rectangle((50 * s, 78 * s, 66 * s, 87 * s), radius=2 * s, outline=col, width=stroke)
        d.line([(74 * s, 82 * s), (94 * s, 82 * s)], fill=col, width=stroke)
    elif kind == 'grid':
        for x, y in [(46, 46), (78, 46), (46, 78), (78, 78)]:
            d.rounded_rectangle(
                ((x - 12) * s, (y - 12) * s, (x + 6) * s, (y + 6) * s),
                radius=5 * s,
                outline=col,
                width=stroke,
            )

    down(img, size).save(OUT / name, optimize=True)


for name, kind, tint in [
    ('cat1.png', 'bottle', (240, 242, 237)),
    ('cat2.png', 'gift', (243, 236, 232)),
    ('cat3.png', 'member', (240, 237, 228)),
    ('cat4.png', 'grid', (235, 238, 233)),
]:
    category_icon(name, kind, tint)


# ---------------------------------------------------------------------------
# 底部 Tab 图标：线性描边（未选中 / 选中）
# ---------------------------------------------------------------------------
def tab_icon(name, kind, color):
    size = 96
    img = icon_canvas(size)
    d = ImageDraw.Draw(img)
    s = SS
    stroke = 4 * s
    col = (*color, 255)

    if kind == 'home':
        round_polyline(
            d,
            [(20 * s, 46 * s), (48 * s, 22 * s), (76 * s, 46 * s), (76 * s, 78 * s), (20 * s, 78 * s), (20 * s, 46 * s)],
            col,
            stroke,
        )
        round_polyline(
            d, [(42 * s, 78 * s), (42 * s, 60 * s), (54 * s, 60 * s), (54 * s, 78 * s)], col, stroke
        )
    elif kind == 'grid':
        for x, y in [(24, 24), (54, 24), (24, 54), (54, 54)]:
            d.rounded_rectangle(
                (x * s, y * s, (x + 18) * s, (y + 18) * s),
                radius=5 * s,
                outline=col,
                width=stroke,
            )
    elif kind == 'cart':
        round_polyline(
            d,
            [(20 * s, 34 * s), (76 * s, 34 * s), (68 * s, 64 * s), (28 * s, 64 * s), (20 * s, 34 * s)],
            col,
            stroke,
        )
        d.arc((34 * s, 16 * s, 62 * s, 46 * s), 180, 360, fill=col, width=stroke)
        for cx in (38, 60):
            d.ellipse(
                ((cx - 4) * s, 74 * s, (cx + 4) * s, 82 * s),
                outline=col,
                width=stroke,
            )
    elif kind == 'user':
        d.ellipse((34 * s, 20 * s, 62 * s, 48 * s), outline=col, width=stroke)
        d.arc((24 * s, 54 * s, 72 * s, 104 * s), 180, 360, fill=col, width=stroke)

    down(img, size).save(OUT / name, optimize=True)


for kind in ['home', 'grid', 'cart', 'user']:
    tab_icon(f'tab-{kind}.png', kind, (138, 129, 119))
    tab_icon(f'tab-{kind}-active.png', kind, OLIVE_DARK)

print('generated assets ->', OUT)


# ---------------------------------------------------------------------------
# UI 线性图标（头部搜索 / 会员 / 箭头等），透明底、圆角端点
# ---------------------------------------------------------------------------
def ui_icon(name, kind, color=OLIVE_DARK, size=72, stroke=5):
    img = icon_canvas(size)
    d = ImageDraw.Draw(img)
    s = SS
    col = (*color, 255)
    w = stroke * s

    if kind == 'search':
        d.ellipse((12 * s, 12 * s, 46 * s, 46 * s), outline=col, width=w)
        round_polyline(d, [(43 * s, 43 * s), (58 * s, 58 * s)], col, w)
    elif kind == 'user':
        d.ellipse((26 * s, 14 * s, 46 * s, 34 * s), outline=col, width=w)
        d.arc((18 * s, 40 * s, 54 * s, 76 * s), 180, 360, fill=col, width=w)
    elif kind == 'arrow':
        round_polyline(d, [(20 * s, 36 * s), (52 * s, 36 * s)], col, w)
        round_polyline(d, [(40 * s, 24 * s), (52 * s, 36 * s), (40 * s, 48 * s)], col, w)
    elif kind == 'bag':
        round_polyline(
            d,
            [(22 * s, 28 * s), (50 * s, 28 * s), (46 * s, 60 * s), (26 * s, 60 * s), (22 * s, 28 * s)],
            col,
            w,
        )
        d.arc((28 * s, 14 * s, 44 * s, 36 * s), 180, 360, fill=col, width=w)

    down(img, size).save(ICONS / f'{name}.png', optimize=True)


for kind in ['search', 'user', 'arrow', 'bag']:
    ui_icon(kind, kind)
print('ui icons generated')


# ---------------------------------------------------------------------------
# 默认头像：品牌字母标（避免空白头像）
# ---------------------------------------------------------------------------
def default_avatar():
    size = 240
    img = Image.new('RGBA', (size * 2, size * 2), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    s = 2
    d.ellipse((2 * s, 2 * s, 238 * s, 238 * s), fill=(*SAND, 180))
    f = font(96 * s, serif=True)
    draw_tracked(d, (0, 62 * s), 'A', f, OLIVE_DARK, spacing=0, anchor_center_x=120 * s)
    d.line([(96 * s, 176 * s), (144 * s, 176 * s)], fill=WINE, width=3 * s)
    out = Path(__file__).resolve().parents[1] / 'app' / 'static' / 'img' / 'shop'
    out.mkdir(parents=True, exist_ok=True)
    img.resize((size, size), Image.LANCZOS).save(out / 'default_avatar.png', optimize=True)


default_avatar()
print('default avatar generated')


# ---------------------------------------------------------------------------
# 二级分类图标：不同酒型/包装的线性图标（杯型 + 酒液颜色区分）
# ---------------------------------------------------------------------------
def wine_icon(name, fill, tint=(239, 241, 232), kind='glass', bubbles=False):
    size = 144
    img = icon_canvas(size)
    d = ImageDraw.Draw(img)
    s = SS
    d.ellipse((2 * s, 2 * s, 142 * s, 142 * s), fill=(*tint, 255))
    stroke = 3 * s
    col = (*OLIVE_DARK, 255)
    wine = (*fill, 255)

    if kind == 'glass':
        # 杯腹
        d.rounded_rectangle((50 * s, 36 * s, 94 * s, 94 * s), radius=21 * s, outline=col, width=stroke)
        # 酒液（裁进杯腹内）
        mask = Image.new('L', img.size, 0)
        ImageDraw.Draw(mask).rounded_rectangle(
            (54 * s, 54 * s, 90 * s, 90 * s), radius=17 * s, fill=255
        )
        layer = Image.new('RGBA', img.size, wine)
        layer.putalpha(mask)
        img.alpha_composite(layer)
        d = ImageDraw.Draw(img)
        # 杯柄与杯座
        d.line([(72 * s, 94 * s), (72 * s, 112 * s)], fill=col, width=stroke)
        d.line([(56 * s, 114 * s), (88 * s, 114 * s)], fill=col, width=stroke)
    elif kind == 'flute':
        d.rounded_rectangle((60 * s, 30 * s, 84 * s, 100 * s), radius=11 * s, outline=col, width=stroke)
        mask = Image.new('L', img.size, 0)
        ImageDraw.Draw(mask).rounded_rectangle(
            (63 * s, 50 * s, 81 * s, 97 * s), radius=8 * s, fill=255
        )
        layer = Image.new('RGBA', img.size, wine)
        layer.putalpha(mask)
        img.alpha_composite(layer)
        d = ImageDraw.Draw(img)
        d.line([(72 * s, 100 * s), (72 * s, 114 * s)], fill=col, width=stroke)
        d.line([(60 * s, 116 * s), (84 * s, 116 * s)], fill=col, width=stroke)
        if bubbles:
            for cx, cy, r in [(68, 62, 2.2), (76, 74, 1.8), (70, 86, 1.6)]:
                d.ellipse(
                    ((cx - r) * s, (cy - r) * s, (cx + r) * s, (cy + r) * s),
                    fill=(255, 255, 255, 210),
                )
    elif kind == 'case':
        # 整箱：纸箱 + 三个瓶口
        d.rounded_rectangle((40 * s, 62 * s, 104 * s, 108 * s), radius=4 * s, outline=col, width=stroke)
        d.line([(40 * s, 78 * s), (104 * s, 78 * s)], fill=col, width=stroke)
        for cx in (56, 72, 88):
            d.rounded_rectangle(
                ((cx - 5) * s, 44 * s, (cx + 5) * s, 62 * s), radius=2 * s, outline=col, width=stroke
            )
        d.line([(72 * s, 78 * s), (72 * s, 108 * s)], fill=col, width=stroke)

    down(img, size).save(OUT / name, optimize=True)


for name, fill, tint, kind, bub in [
    ('wine-white.png', (232, 226, 196), (239, 241, 232), 'glass', False),
    ('wine-green.png', (214, 222, 180), (238, 242, 231), 'glass', False),
    ('wine-gold.png', (219, 196, 132), (241, 238, 228), 'glass', False),
    ('wine-riesling.png', (226, 208, 148), (241, 239, 229), 'glass', False),
    ('wine-sparkling.png', (220, 202, 146), (240, 238, 228), 'flute', True),
    ('wine-rose.png', (227, 179, 172), (243, 234, 230), 'glass', False),
    ('wine-red.png', (150, 86, 78), (240, 231, 228), 'glass', False),
    ('wine-red-light.png', (176, 112, 104), (241, 233, 230), 'glass', False),
    ('wine-case.png', (198, 190, 172), (238, 240, 234), 'case', False),
]:
    wine_icon(name, fill, tint, kind, bub)
print('wine icons generated')
