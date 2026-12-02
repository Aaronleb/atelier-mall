import docx
from docx.table import Table
from docx.text.paragraph import Paragraph

p = 'docs/品牌小程序商城_PRD_V1.2_供应商询价版(1)(1).docx'
d = docx.Document(p)
body = d.element.body
out = []
for child in body.iterchildren():
    tag = child.tag.split('}')[-1]
    if tag == 'p':
        par = Paragraph(child, d)
        t = par.text.strip()
        if t:
            st = ''
            try:
                st = par.style.name
            except Exception:
                pass
            prefix = '#' * (1 if 'Heading 1' in st else 2 if 'Heading 2' in st else 3 if 'Heading 3' in st else 0)
            out.append((prefix + ' ' + t) if prefix else t)
    elif tag == 'tbl':
        tbl = Table(child, d)
        out.append('[TABLE]')
        for row in tbl.rows:
            cells = []
            for c in row.cells:
                cells.append(c.text.strip().replace(chr(10), ' / '))
            # 去掉连续重复单元格（合并单元格）
            dedup = []
            for c in cells:
                if not dedup or dedup[-1] != c:
                    dedup.append(c)
            out.append(' | '.join(dedup))
        out.append('[/TABLE]')
text = chr(10).join(out)
open('.tmp/prd_full.txt', 'w', encoding='utf-8').write(text)
print('chars:', len(text))
print(text[:3000])
