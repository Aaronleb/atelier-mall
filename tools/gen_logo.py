
from PIL import Image, ImageDraw, ImageFont
import os
OUT = '/Users/aaron/Documents/project/mall/.tmp/brand'
os.makedirs(OUT, exist_ok=True)
GREEN = (22, 49, 43)
GOLD = (201, 162, 39)
CREAM = (247, 244, 238)
FONT = '/System/Library/Fonts/Supplemental/Songti.ttc'

S = 512
img = Image.new('RGBA', (S, S), (0, 0, 0, 0))
d = ImageDraw.Draw(img)
d.rounded_rectangle([0, 0, S - 1, S - 1], radius=96, fill=GREEN)
d.rounded_rectangle([28, 28, S - 29, S - 29], radius=72, outline=GOLD, width=4)
f = ImageFont.truetype(FONT, 300)
w = d.textlength('A', font=f)
d.text(((S - w) / 2, 88), 'A', font=f, fill=CREAM)
f2 = ImageFont.truetype('/System/Library/Fonts/STHeiti Medium.ttc', 44)
w2 = d.textlength('ATELIER', font=f2)
d.text(((S - w2) / 2, 396), 'ATELIER', font=f2, fill=GOLD)
img.save(os.path.join(OUT, 'logo.png'))

# favicon 32
for sz in [32, 64]:
    ico = img.resize((sz, sz), Image.LANCZOS)
    ico.save(os.path.join(OUT, 'favicon-%d.png' % sz))
ico = img.resize((64, 64), Image.LANCZOS)
ico.save(os.path.join(OUT, 'favicon.ico'), sizes=[(16, 16), (32, 32), (48, 48), (64, 64)])
print('logo generated')
