
from PIL import Image, ImageDraw, ImageFont
import math, os

OUT = '/Users/aaron/Documents/project/mall/yudao-mall-uniapp/static/demo'
os.makedirs(OUT, exist_ok=True)
HEI = '/System/Library/Fonts/STHeiti Medium.ttc'
SONG = '/System/Library/Fonts/Supplemental/Songti.ttc'
GREEN = (22, 49, 43)
CREAM = (247, 244, 238)
GOLD = (201, 162, 39)
LINE = (22, 49, 43)

def font(size, serif=False):
    return ImageFont.truetype(SONG if serif else HEI, size)

def banner(name, title, sub, tag):
    img = Image.new('RGB', (750, 320), GREEN)
    d = ImageDraw.Draw(img)
    d.ellipse([520, -140, 900, 240], fill=(30, 62, 54))
    d.ellipse([600, 120, 980, 500], fill=(26, 56, 48))
    d.text((48, 88), tag, font=font(22), fill=GOLD)
    d.text((48, 126), title, font=font(50, True), fill=CREAM)
    d.text((48, 202), sub, font=font(24), fill=(214, 208, 196))
    d.line([(48, 250), (128, 250)], fill=GOLD, width=3)
    img.save(os.path.join(OUT, name))

banner('banner1.png', '2026 秋冬系列', '质朴触感 · 匠心之作', 'ATELIER SELECT')
banner('banner2.png', '会员日 满 300 减 50', '积分翻倍 · 专属礼遇', 'MEMBERS ONLY')
banner('banner3.png', '礼赠臻选', '为重要的人 · 挑选一份心意', 'GIFTING')

# ========== 分类图标：几何线性图标 ==========
def cat_icon(name, kind):
    S = 120
    img = Image.new('RGB', (S, S), CREAM)
    d = ImageDraw.Draw(img)
    d.ellipse([8, 8, S - 8, S - 8], fill=(240, 233, 220))
    c = LINE
    if kind == 'sparkle':
        cx, cy, r = 60, 60, 26
        pts = []
        for i in range(8):
            ang = math.pi / 4 * i - math.pi / 2
            rr = r if i % 2 == 0 else r * 0.42
            pts.append((cx + rr * math.cos(ang), cy + rr * math.sin(ang)))
        d.polygon(pts, fill=c)
    elif kind == 'gift':
        d.rectangle([34, 50, 86, 88], outline=c, width=3)
        d.rectangle([30, 40, 90, 54], outline=c, width=3)
        d.line([(60, 40), (60, 88)], fill=c, width=3)
        d.arc([44, 24, 60, 42], start=200, end=340, fill=c, width=3)
        d.arc([60, 24, 76, 42], start=200, end=340, fill=c, width=3)
    elif kind == 'diamond':
        d.polygon([(60, 30), (88, 52), (60, 92), (32, 52)], outline=c)
        d.line([(32, 52), (88, 52)], fill=c, width=3)
        d.line([(60, 30), (48, 52)], fill=c, width=2)
        d.line([(60, 30), (72, 52)], fill=c, width=2)
    elif kind == 'grid':
        for x in (36, 62):
            for y in (36, 62):
                d.rounded_rectangle([x, y, x + 22, y + 22], radius=5, outline=c, width=3)
    img.save(os.path.join(OUT, name))

for name, kind in [('cat1.png', 'sparkle'), ('cat2.png', 'gift'), ('cat3.png', 'diamond'), ('cat4.png', 'grid')]:
    cat_icon(name, kind)

# ========== 商品图：居中排版，裁剪也不丢字 ==========
products = [
    ('p1.png', '无线降噪耳机', '40h 续航 / Hi-Res', (176, 168, 152)),
    ('p2.png', '轻透精华水', '补水保湿 / 敏感肌', (206, 186, 176)),
    ('p3.png', '手冲咖啡礼盒', '云南日晒 / 6 风味', (150, 128, 108)),
    ('p4.png', '香薰加湿器', '静音雾化 / 暖光', (168, 176, 170)),
    ('p5.png', '头层牛皮通勤包', '大容量 / 14 寸', (120, 112, 100)),
    ('p6.png', '每日坚果礼盒', '30 包装 / 六种坚果', (186, 164, 124)),
]
for name, title, sub, tint in products:
    img = Image.new('RGB', (600, 600), CREAM)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([70, 110, 530, 470], radius=24, fill=tint)
    d.rounded_rectangle([96, 136, 504, 444], radius=18, fill=tuple(min(255, c + 16) for c in tint))
    w = d.textlength(title, font=font(36, True))
    d.text(((600 - w) / 2, 240), title, font=font(36, True), fill=CREAM)
    w2 = d.textlength(sub, font=font(22))
    d.text(((600 - w2) / 2, 296), sub, font=font(22), fill=CREAM)
    d.rectangle([280, 350, 320, 352], fill=GOLD)
    img.save(os.path.join(OUT, name))

# ========== tab 图标 ==========
def tab_icon(name, kind, color):
    img = Image.new('RGBA', (64, 64), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    c = color
    if kind == 'home':
        d.polygon([(32, 10), (56, 32), (8, 32)], fill=c)
        d.rectangle([16, 32, 48, 54], fill=c)
    elif kind == 'grid':
        for x in (12, 34):
            for y in (12, 34):
                d.rounded_rectangle([x, y, x + 18, y + 18], radius=4, fill=c)
    elif kind == 'cart':
        d.rounded_rectangle([12, 22, 52, 46], radius=6, fill=c)
        d.ellipse([18, 46, 26, 54], fill=c)
        d.ellipse([38, 46, 46, 54], fill=c)
        d.line([(32, 12), (32, 22)], fill=c, width=4)
    elif kind == 'user':
        d.ellipse([24, 10, 40, 26], fill=c)
        d.pieslice([14, 30, 50, 62], start=180, end=360, fill=c)
    img.save(os.path.join(OUT, name))

for kind in ['home', 'grid', 'cart', 'user']:
    tab_icon('tab-%s.png' % kind, kind, (150, 146, 138))
    tab_icon('tab-%s-active.png' % kind, kind, GREEN)

print('done')
