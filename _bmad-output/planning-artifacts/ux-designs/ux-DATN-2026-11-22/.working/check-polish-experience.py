"""Self-check for EXPERIENCE.md polish. Usage: python3 check_polish.py W"""
import os
import re
import sys

W = sys.argv[1]
OLD = open(os.path.join(W, ".working/EXPERIENCE.before-polish.md"), encoding="utf-8").read()
NEW = open(os.path.join(W, "EXPERIENCE.md"), encoding="utf-8").read()
DESIGN = open(os.path.join(W, "DESIGN.md"), encoding="utf-8").read()
ok_all = True


def report(n, ok, msg):
    global ok_all
    ok_all &= ok
    print(f"[{n}] {'ĐẠT' if ok else 'CHƯA ĐẠT'}: {msg}")


def body(t):  # drop frontmatter
    return t.split("\n---\n", 1)[1] if t.startswith("---") else t


# 1. quoted strings
def quoted(t):
    out = []
    for line in t.splitlines():
        out += re.findall(r'"([^"\n]+)"', line) + re.findall(r"“([^”\n]+)”", line)
    return out


old_q = sorted(set(quoted(body(OLD))))
new_q = quoted(body(NEW))
exact = [s for s in old_q if f'"{s}"' in NEW or f"“{s}”" in NEW]
# đoạn rút gọn ở bản cũ ("...", bỏ dấu chấm, mảnh câu): đạt nếu phần chữ nằm trong một chuỗi ngoặc đầy đủ ở bản mới
frag = {}
for s in old_q:
    if s in exact:
        continue
    core = re.sub(r"\s*(\.\.\.|…)\s*$", "", s).rstrip(".: ")
    hit = next((q for q in new_q if core and core in q), None)
    if hit:
        frag[s] = hit
missing = [s for s in old_q if s not in exact and s not in frag]
report(1, not missing, f"{len(old_q)} chuỗi trong ngoặc ở bản cũ; còn nguyên ngoặc {len(exact)}; "
       f"đoạn rút gọn còn trong chuỗi đầy đủ {len(frag)}; mất {len(missing)}")
for s, q in frag.items():
    print(f"    rút gọn: {s!r} -> trong {q[:60]!r}")
for s in missing:
    print("    mất:", s)

# 2. links
def links(t):
    md = re.findall(r"\]\(([^)\s]+)\)", t)
    bare = re.findall(r"https?://[^\s)>\]`|]+", t)
    return set(md) | set(bare)


old_l, new_l = links(OLD), links(NEW)
lost = sorted(old_l - new_l)
rel = [l for l in new_l if not re.match(r"https?://|#|mailto:", l)]
broken = [l for l in rel if not os.path.exists(os.path.join(W, l))]
report(2, not lost and not broken,
       f"{len(old_l)} link cũ, mất {len(lost)}; {len(rel)} link tương đối mới, hỏng {len(broken)}")
for l in lost + broken:
    print("    ", l)

# 3. tokens
fm = DESIGN.split("\n---\n", 1)[0]
tree, path = {}, []
for line in fm.splitlines():
    if not line.strip() or line.strip().startswith("#") or line.startswith("---"):
        continue
    m = re.match(r"^( *)([^:#]+?):", line)
    if not m:
        continue
    depth = len(m.group(1)) // 2
    key = m.group(2).strip().strip("'\"")
    path = path[:depth] + [key]
    tree[".".join(path)] = True
toks = sorted(set(re.findall(r"\{([a-z]+(?:\.[a-z0-9-]+)+)\}", body(NEW))))
bad = [t for t in toks if t not in tree]
report(3, not bad, f"{len(toks)} token {{…}} trong bản mới, không resolve {len(bad)}")
for t in bad:
    print("    ", t)

# 4. components
comps = sorted(k.split(".")[1] for k in tree if k.count(".") == 1 and k.startswith("components."))
ticks = set(re.findall(r"`([a-z][a-z0-9]*(?:-[a-z0-9]+)*)`", NEW))
NON_COMP = {"arrow-left", "scroll-padding-bottom"}  # icon, thuộc tính CSS
comp_like = {t for t in ticks if "-" in t and not t.startswith("aria-") and t not in NON_COMP} | (ticks & set(comps))
print("    token kebab không phải component (bỏ qua):", sorted(t for t in ticks if "-" in t and (t.startswith("aria-") or t in NON_COMP)))
not_in_design = sorted(comp_like - set(comps))
not_in_exp = sorted(set(comps) - ticks)
sec = NEW.split("## Component Patterns", 1)[1].split("\n## ", 1)[0]
table_comps = set()
for line in sec.splitlines():
    if line.startswith("| ") and "`" in line.split("|")[1] and not line.startswith("| ---"):
        table_comps |= set(re.findall(r"`([a-z-]+)`", line.split("|")[1])) & set(comps) | \
            (set(re.findall(r"\(`([a-z-]+)`", line.split("|")[1])))
report(4, not not_in_design and not not_in_exp and table_comps == set(comps),
       f"DESIGN có {len(comps)} component; EXPERIENCE nêu {len(comp_like & set(comps))}; "
       f"thiếu ở EXPERIENCE {not_in_exp}; lạ so với DESIGN {not_in_design}; "
       f"bảng Component Patterns {len(table_comps)}/{len(comps)}")
long_cells = []
for line in sec.splitlines():
    if line.startswith("| ") and not line.startswith("| ---"):
        for c in line.strip("|").split("|"):
            if len(c.split()) > 40:
                long_cells.append((len(c.split()), c.strip()[:60]))
print(f"    ô bảng Component > 40 từ: {len(long_cells)}", long_cells)

# 5. assumptions
oc, nc = OLD.count("[ASSUMPTION"), NEW.count("[ASSUMPTION")
odd = re.findall(r"\[ASSUMPTION:[^\]]*\]", NEW)
print(f"[5] [ASSUMPTION] bản cũ {oc} lần (gồm dạng có lý do), bản mới {nc} lần; dạng lạ ở bản mới: {odd}")
# distinct old assumptions: each anchor must sit on a line with [ASSUMPTION] in NEW
ANCHORS = open(os.path.join(os.path.dirname(__file__), "assumption_anchors.txt"), encoding="utf-8").read().split("\n")
ANCHORS = [a for a in ANCHORS if a.strip() and not a.startswith("#")]
lines = NEW.splitlines()
miss_a = [a for a in ANCHORS if not any(a in l and "[ASSUMPTION]" in l for l in lines)]
report(5, nc >= len(ANCHORS) and not miss_a and not odd,
       f"{len(ANCHORS)} giả định thật ở bản cũ sau gộp trùng; bản mới {nc} nhãn; giả định không còn nhãn: {miss_a}")

# 6. open questions
oq = NEW.split("## Open Questions", 1)[1]
nums, qbad = set(), []
for line in oq.splitlines():
    if re.match(r"^\| [0-9]", line):
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        for a, b in re.findall(r"(\d+)(?:-(\d+))?", cells[0]):
            nums |= set(range(int(a), int(b or a) + 1))
        if not cells[1].endswith("?"):
            qbad.append(cells[0])
missing_q = sorted(set(range(1, 18)) - nums)
report(6, not missing_q and not qbad,
       f"số cũ có mặt trong cột #: {sorted(nums)}; thiếu {missing_q}; câu không kết thúc '?': {qbad}")

# extra: section order, copy ids, prose terms
order = ["Foundation", "Information Architecture", "Voice and Tone", "Component Patterns", "State Patterns",
         "Interaction Primitives", "Accessibility Floor", "Key Flows", "Inspiration & Anti-patterns",
         "Responsive & Platform", "Copy Deck", "Open Questions"]
h2 = [h for h in re.findall(r"^## (.+)$", NEW, re.M) if h in order]
print("[+] thứ tự mục bắt buộc:", "ĐẠT" if h2 == order else f"SAI {h2}")
deck = NEW.split("## Copy Deck", 1)[1].split("\n## ", 1)[0]
defined = set(re.findall(r"^\| `([a-z0-9]+(?:\.[a-z0-9-]+)+)`", deck, re.M))
used = set(re.findall(r"`([a-z0-9]+(?:\.[a-z0-9-]+)+)`", NEW))
used = {u for u in used if not re.search(r"\.(md|html|excalidraw|json)$", u) and "/" not in u}
wild = {u for u in used if u.endswith(".*")}
undef = sorted(u for u in used - defined if not any(d.startswith(u[:-1]) for d in defined) or u not in wild)
undef = [u for u in undef if not (u.endswith("*") and any(d.startswith(u[:-1]) for d in defined))]
print(f"[+] id chuỗi: định nghĩa {len(defined)}, dùng {len(used)}, dùng mà chưa định nghĩa: {undef}")
outside = NEW.replace(deck, "")
for term, pat in [("bấm (ngoài ngoặc)", r"bấm"), ("server", r"\bserver\b"), ("người dùng", r"[Nn]gười dùng"),
                  ("hàng dưới/bảng trên/bảng dưới", r"hàng dưới|bảng trên|bảng dưới"), ("Nhóm tự", r"Nhóm tự"),
                  ("nhóm dev/triển khai", r"nhóm (dev|triển khai)")]:
    hits = [l for l in NEW.splitlines() if re.search(pat, re.sub(r'"[^"]*"', "", l))]
    print(f"[+] {term}: {len(hits)}", [h[:70] for h in hits][:5])
print("Từ: trước", len(OLD.split()), "sau", len(NEW.split()))
print("TỔNG:", "ĐẠT" if ok_all else "CHƯA ĐẠT")
