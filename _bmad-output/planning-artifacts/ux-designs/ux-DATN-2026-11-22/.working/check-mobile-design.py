"""Kiểm phần Mobile của DESIGN.md sau lượt áp review Mobile: so với .working/DESIGN.before-mobile-reviews.md,
mobile-contract.md (§3, §9, §11) và chéo với EXPERIENCE.md. Chạy: /usr/bin/python3 .working/check-mobile-design.py"""
import difflib, os, re, sys, yaml

W = '/Users/quan/HocTap/FPT/DATN/_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/'
rd = lambda p: open(W + p, encoding='utf-8').read()
old, new, con, exp = rd('.working/DESIGN.before-mobile-reviews.md'), rd('DESIGN.md'), rd('.working/mobile-contract.md'), rd('EXPERIENCE.md')
# Lượt chốt 23/11: tên tệp mock mockups/mobile-*.html không phải tên component; bỏ khi đếm mobile-*
MOCK = re.compile(r'mobile-[a-z0-9-]+\.html')
LEDGER_END = 49  # A45–A49: chi tiết nhỏ của bốn mock, thêm ở lượt chốt 23/11

def split(t):
    m = re.match(r'^---\n(.*?)\n---\n(.*)$', t, re.S)
    return m.group(1), m.group(2)

ofm, obody = split(old); nfm, nbody = split(new)
o, n = yaml.safe_load(ofm), yaml.safe_load(nfm)
res = {}

def mobile_lines(body, keep):
    """keep=False: bỏ khối ### Mobile… (tới heading ## hoặc ### kế tiếp) và gạch '- **Mobile**:'; keep=True: chỉ giữ chúng."""
    out, inside = [], False
    for l in body.split('\n'):
        if re.match(r'^#{2,3} ', l):
            inside = l.startswith('### Mobile')
        mob = inside or l.startswith('- **Mobile**:')
        if mob == keep:
            out.append(l)
    return out

mob = '\n'.join(mobile_lines(nbody, True))

# 1. YAML parse + mọi {path} resolve
def resolve(path):
    cur = n
    for k in path.split('.'):
        if not (isinstance(cur, dict) and k in cur):
            return False
        cur = cur[k]
    return True
refs = set(re.findall(r'\{([a-z][a-z0-9-]*(?:\.[A-Za-z0-9-]+)+)\}', new))
unres = sorted(r for r in refs if not resolve(r))
res['1 YAML + token ref'] = (not unres, f'YAML parse được; {len(refs)} tham chiếu, không resolve: {unres}')

# 2a. Frontmatter: chỉ đổi trong components mobile-* (lượt áp review); mọi khóa khác giữ nguyên
bad = [k for k in set(o) | set(n) if k != 'components' and o.get(k) != n.get(k)]
bad += [c for c in set(o['components']) | set(n['components']) if not c.startswith('mobile-') and o['components'].get(c) != n['components'].get(c)]
if n['spacing'].get('mobile-tap-min') != '48px' or n['status'] != 'final':
    bad.append('giá trị token/status')
res['2a frontmatter'] = (not bad, f'khóa ngoài mobile-* bị đổi: {bad}')

# 2b. Thân ngoài Mobile: chỉ đổi H1 và Phạm vi (hợp đồng §1)
ob, nb = mobile_lines(obody, False), mobile_lines(nbody, False)
allowed = lambda l: False  # lượt áp review: không sửa gì ngoài khối Mobile
other = []
for t, i1, i2, j1, j2 in difflib.SequenceMatcher(None, ob, nb, autojunk=False).get_opcodes():
    if t == 'equal':
        continue
    for l in ob[i1:i2]:
        if not allowed(l): other.append('- ' + l[:100])
    for l in nb[j1:j2]:
        if not allowed(l): other.append('+ ' + l[:100])
for l in other: print('  DÒNG KHÁC:', l)
res['2b thân ngoài Mobile'] = (not other, f'{len(other)} dòng đổi ngoài khối Mobile/gạch Mobile ở Tham chiếu hình')

# 3. Tên mobile-* và số MB
cnames = set(re.findall(r'^\| `(mobile-[a-z-]+)`', con, re.M))
used = set(re.findall(r'(?<![\w-])(mobile-[a-z0-9-]+)', MOCK.sub('', new))) - {'mobile-tap-min'}
fmc = {k for k in n['components'] if k.startswith('mobile-')}
cmb = set(re.findall(r'^\| (MB\d+) ', con, re.M))
umb = set(re.findall(r'\bMB\d+\b', new))
ok3 = used == cnames and fmc == cnames and len(cnames) == 14 and umb <= cmb and {f'MB{i}' for i in range(1, 29)} <= cmb
res['3 mobile-* / MB'] = (ok3, f'hợp đồng {len(cnames)} tên; file dùng {len(used)}; ngoài hợp đồng {sorted(used - cnames)}; '
                          f'frontmatter thiếu {sorted(cnames - fmc)}; MB dùng {sorted(umb, key=lambda x: int(x[2:]))}, ngoài hợp đồng {sorted(umb - cmb)}')

# 3b. Sổ giả định A20–A44; mọi [ASSUMPTION] trong khối Mobile trỏ về một dòng A
ledger = re.findall(r'^\| (A\d+) \|', mob, re.M)
stray = [a for a in re.findall(r'(?<!#)\bA(\d+)\b', mob) if int(a) > LEDGER_END]
unanch = [mob[max(0, m.start() - 50):m.end()].replace('\n', ' ') for m in re.finditer(r'\[ASSUMPTION[^\]]*\]', mob)
          if not re.search(r'A\d\d', mob[m.end():m.end() + 80])]
for u in unanch: print('  CHƯA NEO:', u)
ok3b = ledger == [f'A{i}' for i in range(20, LEDGER_END + 1)] and not stray and not unanch
res['3b sổ giả định'] = (ok3b, f'sổ Mobile {ledger[0]}–{ledger[-1]} ({len(ledger)} dòng); [ASSUMPTION] trong khối Mobile: {mob.count("[ASSUMPTION")}, chưa neo {len(unanch)}; số A lạ {stray}')

# 4. Link tương đối
links = set(re.findall(r'\]\(([^)\s]+)\)', new))
broken = [l for l in links if not re.match(r'https?://', l) and not os.path.exists(os.path.join(W, l.split('#')[0]))]
res['4 link'] = (not broken, f'{len(links)} link; hỏng {broken}')

# 5. Tương phản WCAG
def lum(h):
    c = [int(h[i:i + 2], 16) / 255 for i in (1, 3, 5)]
    c = [v / 12.92 if v <= 0.04045 else ((v + 0.055) / 1.055) ** 2.4 for v in c]
    return 0.2126 * c[0] + 0.7152 * c[1] + 0.0722 * c[2]
def cr(a, b):
    hi, lo = sorted((lum(a), lum(b)), reverse=True)
    return round((hi + 0.05) / (lo + 0.05), 2)
def mix(fg, bg, a):
    return '#' + ''.join('%02X' % round(a * int(fg[i:i + 2], 16) + (1 - a) * int(bg[i:i + 2], 16)) for i in (1, 3, 5))
C = {k: v.upper() for k, v in n['colors'].items()}
hx = lambda x: x if x.startswith('#') else C[x]
claims = [  # (chữ/viền, nền, tỷ lệ ghi trong file)
    ('on-accent', 'status-rejected', 6.91), ('status-rejected', 'surface-card', 6.91), ('status-rejected', 'surface-base', 6.74),
    ('status-rejected', 'surface-selected', 6.12),
    ('status-rejected', 'warning-surface', 6.51), ('accent', 'surface-selected', 4.78), ('accent', 'surface-base', 5.27),
    ('on-accent', 'accent', 5.40), ('surface-base', 'ink', 16.23), ('warning', 'surface-selected', 6.88),
    ('status-in-progress', 'surface-base', 5.58), ('status-in-progress', 'surface-selected', 5.06),
    ('border-input', 'surface-base', 3.57), ('ink-secondary', 'line', 4.97), ('#9D968F', '#E5E1DA', 2.24),
    ('#ADA7A0', 'surface-base', 2.33), ('line', 'surface-base', 1.27), ('accent', '#E9E6DE', 4.33), ('on-accent', '#BC5A35', 4.51),
]
wrong = [(f, b, s, cr(hx(f), hx(b))) for f, b, s in claims if cr(hx(f), hx(b)) != s]
mixes = {'#E5E1DA': mix(C['ink'], C['surface-base'], .12), '#9D968F': mix(C['ink'], '#E5E1DA', .38),
         '#ADA7A0': mix(C['ink'], C['surface-base'], .38), '#E9E6DE': mix(C['ink'], C['surface-base'], .10),
         '#BC5A35': mix(C['on-accent'], C['accent'], .10)}
badmix = {k: v for k, v in mixes.items() if k != v}
stated = {s for *_, s in claims}
# mọi tỷ lệ xuất hiện trong khối Mobile phải là một claim đã kiểm
seen = {float(x) for x in re.findall(r'(\d+\.\d\d):1', mob)}
for row in re.findall(r'^\| `[^\n]*\| ([\d./ ]+) \|', mob, re.M):
    seen |= {float(x) for x in re.findall(r'\d+\.\d\d', row)}
uncovered = sorted(seen - stated)
# bảng ColorScheme: hex cột 2 khớp token cột 3, tỷ lệ trong ngoặc khớp cặp hex
cs_bad = []
for l in mob.split('\n'):
    cells = [c.strip() for c in l.strip('|').split('|')]
    if len(cells) == 3 and re.search(r'#[0-9A-F]{6}', cells[1]) and '{colors.' in cells[2]:
        hexes = re.findall(r'#[0-9A-F]{6}', cells[1])
        toks = [C[t] for t in re.findall(r'\{colors\.([a-z-]+)\}', cells[2])]
        if hexes != toks: cs_bad.append(cells[0])
        r = re.search(r'\((\d+\.\d\d):1\)', cells[2])
        if r and cr(hexes[0], hexes[1]) != float(r.group(1)): cs_bad.append(cells[0] + ' tỷ lệ')
res['5 tương phản'] = (not wrong and not badmix and not uncovered and not cs_bad,
                      f'{len(claims)} cặp kiểm lại; sai {wrong}; màu trộn sai {badmix}; tỷ lệ chưa có cặp kiểm {uncovered}; bảng ColorScheme lệch {cs_bad}')

# 6. Chéo với EXPERIENCE.md: tên mobile-*, số MB và cột Chặn build?, id mobile.* có định nghĩa
emob = exp.split('\n## Copy Deck\n', 1)[1].split('\n## ', 1)[0]
emob = emob[emob.index('### Mobile'):]
edef = {m for m in re.findall(r'^\| `(mobile\.[a-z0-9.-]+)`', emob, re.M)}
dids = set(re.findall(r'`(mobile\.[a-z0-9.-]*[a-z0-9])`', new))
eused = set(re.findall(r'(?<![\w-])(mobile-[a-z0-9-]+)', MOCK.sub('', exp))) - {'mobile-tap-min', 'mobile-contract'}
eoq = exp.split('\n## Open Questions\n', 1)[1]; eoq = eoq[eoq.index('### Mobile'):]
erow = {m.group(1): m.group(2).strip() for m in re.finditer(r'^\| (MB\d+) \|[^|]*\|[^|]*\|([^|]*)\|', eoq, re.M)}
doq = mob[mob.index('| # | Câu hỏi | Chủ | Chặn build? | Chặn gì |'):]
drow = {m.group(1): m.group(2).strip() for m in re.finditer(r'^\| (MB\d+) \|[^|]*\|[^|]*\|([^|]*)\|', doq, re.M)}
norm = lambda s: re.sub(r'\s*\(.*', '', s).strip()
blk = {k: (norm(v), norm(erow.get(k, ''))) for k, v in drow.items() if norm(v) != norm(erow.get(k, ''))}
ok6 = used == eused and umb <= set(erow) and not (dids - edef) and not blk
res['6 chéo EXPERIENCE'] = (ok6, f'mobile-* DESIGN {len(used)} / EXPERIENCE {len(eused)}, lệch {sorted(used ^ eused)}; MB DESIGN dùng {len(umb)}, '
                          f'không có ở EXPERIENCE {sorted(umb - set(erow))}; id mobile.* dùng ở DESIGN {len(dids)}, chưa định nghĩa {sorted(dids - edef)}; '
                          f'Chặn build? lệch {blk}')

wc = lambda t: len(t.split())
print(f'Số từ: cả file {wc(old)} → {wc(new)} (+{wc(new) - wc(old)}); phần Mobile thân {wc(mob)}; frontmatter +{wc(nfm) - wc(ofm)}')
for k, (ok, msg) in res.items():
    print(('ĐẠT ' if ok else 'LỖI ') + k + ': ' + msg)
sys.exit(0 if all(v[0] for v in res.values()) else 1)
