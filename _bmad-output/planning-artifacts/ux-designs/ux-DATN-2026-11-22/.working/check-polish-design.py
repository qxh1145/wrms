import re, sys, os, yaml
W = '/Users/quan/HocTap/FPT/DATN/_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/'
old = open(W + '.working/DESIGN.before-polish.md', encoding='utf-8').read()
new = open(W + 'DESIGN.md', encoding='utf-8').read()

def split(t):
    m = re.match(r'^---\n(.*?)\n---\n(.*)$', t, re.S)
    return m.group(1), m.group(2)

ofm, obody = split(old); nfm, nbody = split(new)
res = {}

# 1. YAML parses, identical apart from `updated`
o = yaml.safe_load(ofm); n = yaml.safe_load(nfm)
o.pop('updated', None); n.pop('updated', None)
res['1 YAML'] = (o == n, 'dict giống hệt' if o == n else 'KHÁC')

# 2. hex, ratios, quoted strings
def toks(t):
    hexes = set(m.upper() for m in re.findall(r'#[0-9A-Fa-f]{6}\b', t))
    ratios = set(re.findall(r'\d+\.\d\d:1', t))
    quotes = set(re.findall(r'"([^"\n]+)"', t))
    return hexes, ratios, quotes
oh, orr, oq = toks(old); nh, nr, nq = toks(new)
miss = {'hex': sorted(oh - nh), 'ratio': sorted(orr - nr), 'quote': sorted(q for q in oq - nq if q not in new)}
ok2 = not any(miss.values())
res['2 hex/tỷ lệ/chuỗi'] = (ok2, f'hex {len(oh)}, tỷ lệ {len(orr)}, chuỗi {len(oq)}; thiếu: {miss}')

# 3. links
link = r'\]\(([^)\s]+)\)'
ol = set(re.findall(link, old)); nl = set(re.findall(link, new))
lost = sorted(ol - nl)
bad = [l for l in nl if not re.match(r'https?://', l) and not os.path.exists(os.path.join(W, l.split('#')[0]))]
res['3 link'] = (not lost and not bad, f'{len(ol)} link cũ, {len(nl)} link mới; mất {lost}; tương đối hỏng {bad}')

# 4. token refs resolve
def resolve(path, d):
    cur = d
    for k in path.split('.'):
        if isinstance(cur, dict) and k in cur: cur = cur[k]
        elif isinstance(cur, dict) and k.isdigit() and int(k) in cur: cur = cur[int(k)]
        else: return False
    return True
nd = yaml.safe_load(nfm)
refs = set(re.findall(r'\{([a-z][a-z0-9-]*(?:\.[A-Za-z0-9-]+)+)\}', new))
unres = sorted(r for r in refs if not resolve(r, nd))
res['4 token ref'] = (not unres, f'{len(refs)} ref; không resolve: {unres}')

# 5. section order
want = ['Brand & Style', 'Colors', 'Typography', 'Layout & Spacing', 'Elevation & Depth', 'Shapes', 'Components', "Do's and Don'ts", 'Open Questions']
got = re.findall(r'^## (.+)$', nbody, re.M)
res['5 thứ tự section'] = (got == want, ' > '.join(got))

# 6. old Open Questions content still present
oqs = obody.split('## Open Questions', 1)[1]
nqs = nbody.split('## Open Questions', 1)[1]
items = re.findall(r'^\d+\. (.+)$', oqs, re.M)
lostq = []
for it in items:
    title = re.match(r'\*\*(.+?)\*\*', it).group(1).rstrip('.')
    keys = [title] + re.findall(r'`[^`]+`', it) + re.findall(r'"[^"]+"', it)
    # sentences other than the title, minus link markup, must have their key phrases present
    for k in keys:
        if k == '"Key screen cần dựng trên Figma"':
            continue  # bảng đã bỏ theo yêu cầu; chuỗi giữ ở Sổ giả định A1
        if k not in nqs: lostq.append((title[:30], k))
facts = ['Không chặn', 'Nhóm UX', 'nhóm dev', 'kiểm trên máy thật', 'Google Maps lẫn Leaflet', 'ngoài nắng gắt',
         'S6', 'tỉ lệ 4:3', 'Trước/Sau', '§ State Patterns', 'frame B4 trên Figma chưa vẽ', 'cao hơn hai nút còn lại',
         '§ Voice and Tone', 'NFR-7', 'chưa quan sát Android', 'review-accessibility.md', 'khung 375 × 812 và bản 320',
         'Figma section 1', 'Figma section 2', 'Figma Kiểm reflow 320', 'rút gọn nhãn', 'cỡ chữ lớn nhất']
lostf = [f for f in facts if f.lower() not in nqs.lower()]
qrows = re.findall(r'^\| (\d) \| (.+?) \| (.+?) \| (.+?) \|$', nqs, re.M)
noq = [r[0] for r in qrows if not r[1].rstrip().endswith('?')]
res['6 Open Questions'] = (len(items) == len(qrows) and not lostq and not lostf and not noq,
                           f'{len(items)} câu cũ, {len(qrows)} câu mới; thiếu khóa {lostq}; thiếu ý {lostf}; câu không kết thúc "?": {noq}')

# extras
cnt = lambda t, s: t.count(s)
print('ASSUMPTION cũ/mới:', cnt(old, '[ASSUMPTION'), cnt(new, '[ASSUMPTION'))
wc = lambda t: len(t.split())
print('Số từ cũ/mới (cả file):', wc(old), wc(new), '| body:', wc(obody), wc(nbody))
for k, (ok, msg) in res.items():
    print(('ĐẠT ' if ok else 'LỖI ') + k + ': ' + msg)
sys.exit(0 if all(v[0] for v in res.values()) else 1)
