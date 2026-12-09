#!/usr/bin/env python3
"""从 MyBatis-Plus 实体类生成 MySQL DDL（用于本地/交付环境建表）。"""
import re, os, glob, sys

REPO_ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ROOT = os.path.join(REPO_ROOT, 'server')
OUT_FILE = os.path.join(REPO_ROOT, 'sql', 'mall-ddl.sql')
MODULES = ['member', 'pay', 'mall']
BT = chr(96)

def snake(name):
    return re.sub(r'([a-z0-9])([A-Z])', r'\1_\2', name).lower()

COMMON_COLS = {
    'creator': "varchar(64) DEFAULT '' COMMENT '创建者'",
    'create_time': "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'",
    'updater': "varchar(64) DEFAULT '' COMMENT '更新者'",
    'update_time': "datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'",
    'deleted': "bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除'",
    'tenant_id': "bigint NOT NULL DEFAULT 0 COMMENT '租户编号'",
}

def col_type(ftype, ann, fname):
    t = ftype.strip()
    if 'JacksonTypeHandler' in ann:
        return 'json'
    if 'List' in t or 'Set' in t or 'Map' in t:
        return 'varchar(1024)'
    base = re.sub(r'<.*>', '', t).strip()
    if base in ('Long', 'long'): return 'bigint'
    if base in ('Integer', 'int', 'Short', 'short'): return 'int'
    if base in ('Boolean', 'boolean'): return 'bit(1)'
    if base == 'BigDecimal': return 'decimal(12,2)'
    if base == 'LocalDateTime': return 'datetime'
    if base == 'LocalDate': return 'date'
    if base == 'LocalTime': return 'time'
    if base == 'Double': return 'double'
    if base == 'Float': return 'float'
    if base == 'byte[]': return 'blob'
    if re.search(r'(description|content|property|detail|config|remark|text|json)', fname, re.I):
        return 'varchar(4096)'
    if re.search(r'(pic|image|url|icon|ids)', fname, re.I):
        return 'varchar(1024)'
    return 'varchar(255)'

def parse_do(path):
    src = open(path, encoding='utf-8').read()
    m = re.search(r'@TableName\((?:value\s*=\s*)?"([^"]+)"', src)
    if not m:
        return None
    table = m.group(1)
    ext = re.search(r'class\s+\w+\s+extends\s+(\w+)', src)
    parent = ext.group(1) if ext else ''
    fields, pending = [], []
    for line in src.splitlines():
        s = line.strip()
        if s.startswith('@'):
            pending.append(s); continue
        fm = re.match(r'private\s+([\w.<>\[\],\s]+?)\s+(\w+)\s*;', s)
        if fm:
            fields.append((fm.group(1).strip(), fm.group(2), ' '.join(pending)))
            pending = []
            continue
        if s and not s.startswith('*') and not s.startswith('//') and not s.startswith('/*'):
            pending = []
    return table, parent, fields

def gen(table, parent, fields, path):
    cols, pk = [], None
    for ftype, fname, ann in fields:
        if 'exist = false' in ann or 'exist=false' in ann:
            continue
        col = snake(fname)
        tf = re.search(r'@TableField\(\s*(?:value\s*=\s*)?"([^"]+)"', ann)
        if tf:
            col = tf.group(1)
        ctype = col_type(ftype, ann, fname)
        extra = ''
        if '@TableId' in ann:
            pk = col; ctype = 'bigint'; extra = ' NOT NULL AUTO_INCREMENT'
        cols.append(f"  {BT}{col}{BT} {ctype}{extra} COMMENT '{fname}'")
    seen = set()
    for c in cols:
        seen.add(c.split(BT)[1])
    for c, ddl in COMMON_COLS.items():
        if c in seen:
            continue
        cols.append(f"  {BT}{c}{BT} {ddl}")
    if pk is None:
        if 'id' in seen:
            pk = 'id'
            cols = [c.replace(f"  {BT}id{BT} bigint", f"  {BT}id{BT} bigint NOT NULL AUTO_INCREMENT") if c.startswith(f"  {BT}id{BT} ") else c for c in cols]
        else:
            cols.insert(0, f"  {BT}id{BT} bigint NOT NULL AUTO_INCREMENT COMMENT 'id'")
            pk = 'id'
    cols.append(f"  PRIMARY KEY ({BT}{pk}{BT})")
    return (f"DROP TABLE IF EXISTS {BT}{table}{BT};\n"
            f"CREATE TABLE {BT}{table}{BT} (\n" + ",\n".join(cols) +
            f"\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='auto-generated';\n")

out = ["SET NAMES utf8mb4;", "SET FOREIGN_KEY_CHECKS = 0;", ""]
tables = {}
for mod in MODULES:
    for path in sorted(glob.glob(os.path.join(ROOT, 'yudao-module-' + mod, '**', 'dal', 'dataobject', '**', '*DO.java'), recursive=True)):
        parsed = parse_do(path)
        if not parsed:
            continue
        table, parent, fields = parsed
        if table in tables:
            print('DUP', table, file=sys.stderr); continue
        tables[table] = parent
        out.append(gen(table, parent, fields, path))
out.insert(0, "-- generated %d tables\n" % len(tables))
os.makedirs(os.path.dirname(OUT_FILE), exist_ok=True)
open(OUT_FILE, 'w', encoding='utf-8').write('\n'.join(out))
print('tables:', len(tables))