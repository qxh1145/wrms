import re, sys, os, yaml
W = '/Users/quan/HocTap/FPT/DATN/_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/'
old = open(W + '.working/DESIGN.before-polish-web.md', encoding='utf-8').read()
new = open(W + 'DESIGN.md', encoding='utf-8').read()
exp = open(W + 'EXPERIENCE.md', encoding='utf-8').read()

def split(t):
    m = re.match(r'^---\n(.*?)\n---\n(.*)$', t, re.S)
    return m.group(1), m.group(2)

ofm, obody = split(old); nfm, nbody = split(new)
res = {}

# 1. YAML: values identical; only comments may differ
o = yaml.safe_load(ofm); n = yaml.safe_load(nfm)
ol, nl_ = ofm.split('\n'), nfm.split('\n')
strip = lambda l: re.sub(r'\s+#.*$', '', l) if not l.lstrip().startswith('#') else '#'
badl = [] if len(ol) == len(nl_) else ['số dòng khác']
badl += [i + 1 for i, (a, b) in enumerate(zip(ol, nl_)) if a != b and strip(a) != strip(b)]
ncmt = sum(a != b for a, b in zip(ol, nl_))
res['1 YAML'] = (o == n and not badl, f'dict {"giống hệt" if o == n else "KHÁC"}; {ncmt} dòng comment đổi; dòng giá trị đổi: {badl}')

# 2. Mini App blocks byte-identical
def mini_blocks(body):
    head, rest = body.split('\n## Brand & Style', 1)
    head = '\n'.join(l for l in head.split('\n') if not l.startswith('- **Web**:'))
    blocks = {'header': head}
    for sec in re.split(r'\n(?=## )', '## Brand & Style' + rest):
        name = sec.split('\n', 1)[0]
        blocks[name] = re.split(r'\n### Web', sec, maxsplit=1)[0]
    return blocks
ob, nb = mini_blocks(obody), mini_blocks(nbody)
diff = [k for k in ob if ob[k] != nb.get(k)]
res['2 Mini App byte-identical'] = (not diff and ob.keys() == nb.keys(), f'{len(ob)} khối; khác: {diff}')

# 3. hex, ratios, quoted strings, W/A numbers
def toks(t):
    return {
        'hex': set(m.upper() for m in re.findall(r'#[0-9A-Fa-f]{6}\b', t)),
        'ratio': set(re.findall(r'\d+\.\d\d:1', t)),
        'quote': set(re.findall(r'"([^"\n]+)"', t)),
        'W/A': set(re.findall(r'\b[WA]\d+\b', t)),
    }
ot, nt = toks(old), toks(new)
miss = {k: sorted(x for x in ot[k] - nt[k] if not (k == 'quote' and x in new)) for k in ot}
# ratio table rows: every row of old ratio tables still present
rows = lambda t: [l for l in t.split('\n') if re.match(r'^\| .+ \| \d+\.\d\d', l)]
lostrows = [r for r in rows(old) if r not in new]
res['3 hex/tỷ lệ/chuỗi/W-A'] = (not any(miss.values()) and not lostrows,
    ', '.join(f'{k} {len(ot[k])}' for k in ot) + f'; hàng tỷ lệ {len(rows(old))}; thiếu: {miss}; hàng tỷ lệ mất: {lostrows}')

# 4. links
link = r'\]\(([^)\s]+)\)'
olk = set(re.findall(link, old)); nlk = set(re.findall(link, new))
bad = [l for l in nlk if not re.match(r'https?://', l) and not os.path.exists(os.path.join(W, l.split('#')[0]))]
res['4 link'] = (not (olk - nlk) and not bad, f'{len(olk)} cũ, {len(nlk)} mới; mất {sorted(olk - nlk)}; hỏng {bad}')

# 5. token refs: none lost, all resolve
def resolve(path, d):
    cur = d
    for k in path.split('.'):
        if isinstance(cur, dict) and k in cur: cur = cur[k]
        else: return False
    return True
ref = r'\{([a-z][a-z0-9-]*(?:\.[A-Za-z0-9-]+)+)\}'
orf, nrf = set(re.findall(ref, old)), set(re.findall(ref, new))
unres = sorted(r for r in nrf if not resolve(r, n))
res['5 token ref'] = (not (orf - nrf) and not unres, f'{len(orf)} cũ, {len(nrf)} mới; mất {sorted(orf - nrf)}; không resolve {unres}')

# 6. § pointers resolve (EXPERIENCE.md § X -> ## X in EXPERIENCE; § X -> ## X in DESIGN)
dh = re.findall(r'^#{2,3} (.+)$', nbody, re.M)
eh = re.findall(r'^#{2,3} (.+)$', exp, re.M) + re.findall(r'\*\*([^*\n]+?)\.?\*\*', exp)
badp = []
for m in re.finditer(r'(EXPERIENCE\.md`?\s*)?§ ([^,.;)\n]+)', nbody):
    heads = eh if m.group(1) else dh
    if not any(m.group(2).startswith(h) for h in heads): badp.append(m.group(0)[:60])
# `EXPERIENCE.md`, `web-x` pointers -> component named in EXPERIENCE
comp = re.findall(r'`EXPERIENCE\.md`, `([a-z-]+)`', nbody)
badc = sorted(c for c in set(comp) if f'`{c}`' not in exp)
res['6 con trỏ §/component'] = (not badp and not badc, f'§ hỏng {badp}; component hỏng {badc}; {len(comp)} con trỏ component')

# 7. section order (## and ###)
hd = lambda t: re.findall(r'^#{2,3} (.+)$', t, re.M)
res['7 thứ tự section'] = (hd(obody) == hd(nbody), f'{len(hd(nbody))} heading ## và ###')

ca = lambda t: t.count('[ASSUMPTION')
web = lambda body: ' '.join(s for s in re.split(r'\n(?=#{2,3} )', body) if s.startswith('### Web')) + \
    ' '.join(l for l in body.split('\n') if l.startswith('- **Web**:'))
wc = lambda t: len(t.split())
print('ASSUMPTION cũ/mới:', ca(old), ca(new))
print('Số từ cũ/mới: cả file', wc(old), wc(new), '| phần Web', wc(web(obody)), wc(web(nbody)))
for k, (ok, msg) in res.items():
    print(('ĐẠT ' if ok else 'LỖI ') + k + ': ' + msg)
sys.exit(0 if all(v[0] for v in res.values()) else 1)
