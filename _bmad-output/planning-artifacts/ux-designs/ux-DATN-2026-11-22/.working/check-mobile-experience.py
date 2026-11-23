"""Self-check cho bước chưng cất phần Mobile (app Flutter) vào EXPERIENCE.md.

Lượt áp review Mobile: so EXPERIENCE.md với .working/EXPERIENCE.before-mobile-reviews.md và .working/mobile-contract.md
(§8, §9, §11), chéo với DESIGN.md. Chạy:
    /usr/bin/python3 .working/check-mobile-experience.py [thư mục spine]
"""
import difflib
import os
import re
import sys

import yaml

W = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ROOT = os.path.abspath(os.path.join(W, *[".."] * 4))  # gốc repo
rd = lambda p: open(os.path.join(W, p), encoding="utf-8").read()  # noqa: E731
OLD, NEW, DESIGN, CONTRACT = rd(".working/EXPERIENCE.before-mobile-reviews.md"), rd("EXPERIENCE.md"), rd("DESIGN.md"), rd(".working/mobile-contract.md")
ALLOWED_NEW_TOKENS = {"spacing.mobile-tap-min"}  # bước DESIGN chạy song song có thể chưa thêm
ok_all = True


def report(n, ok, msg, details=()):
    global ok_all
    ok_all &= ok
    print(f"[{n}] {'ĐẠT' if ok else 'CHƯA ĐẠT'}: {msg}")
    for d in list(details)[:25]:
        print("     ", d)


def fm(text):
    head, body = text.split("\n---\n", 1)
    return yaml.safe_load(head.lstrip("-\n")), body


def split(text):
    """(kind, label, text): kind 'mobile' cho ### Mobile…, **Mobile.** ở Tham chiếu hình, gạch Mobile ở Tóm tắt nhanh."""
    out, h2, in_m, lab = [], "", False, ""
    for line in text.splitlines(keepends=True):
        m2, m3 = re.match(r"^## (.+)", line), re.match(r"^### (.+)", line)
        if m2:
            h2, in_m = m2.group(1).strip(), False
        elif m3:
            in_m, lab = m3.group(1).startswith("Mobile"), f"{h2} / {m3.group(1).strip()}"
        if in_m:
            kind, label = "mobile", lab
        elif h2 == "Tham chiếu hình" and (line.startswith("**Mobile.**") or line.startswith("| M-")):  # hàng mock Mobile, lượt chốt 23/11
            kind, label = "mobile", "Tham chiếu hình / Mobile"
        elif h2 == "Tóm tắt nhanh" and re.match(r"^- \*\*[^*]*Mobile[^*]*:\*\*", line):
            kind, label = "mobile", "Tóm tắt nhanh / Mobile"
        else:
            kind, label = "rest", h2
        if out and out[-1][0] == kind and out[-1][1] == label:
            out[-1][2].append(line)
        else:
            out.append([kind, label, [line]])
    return [(k, l, "".join(t)) for k, l, t in out]


MOCK = re.compile(r"mobile-[a-z0-9-]+\.html")  # tên tệp mock (lượt chốt 23/11), không phải component
BLOCKS = split(NEW)
MOB = "".join(t for k, _, t in BLOCKS if k == "mobile")
sec = lambda text, h2: text.split(f"\n## {h2}\n", 1)[1].split("\n## ", 1)[0]  # noqa: E731
mob_sec = lambda h2: "".join(t for k, l, t in BLOCKS if k == "mobile" and l.startswith(h2 + " /"))  # noqa: E731

# 1. Frontmatter
f_new, body_new = fm(NEW)
f_old, body_old = fm(OLD)
need_src = ["apps/mobile/README.md", "_bmad-output/planning-artifacts/gioi-thieu-he-thong.md",
            "_bmad-output/planning-artifacts/report1-section6.md"]
src_missing = [s for s in f_new.get("sources", []) if not os.path.exists(os.path.join(ROOT, s))]
d1 = [f"thiếu source {s}" for s in need_src if s not in f_new["sources"]] + [f"source không tồn tại {s}" for s in src_missing]
d1 += [f"{k}: {f_new.get(k)!r}" for k in ("status", "updated") if str(f_new.get(k)) != {"status": "final", "updated": "2026-11-23"}[k]]
d1 += ["name chưa nhắc Flutter"] * ("Flutter" not in f_new["name"])
d1 += [f"mất source cũ {s}" for s in f_old["sources"] if s not in f_new["sources"]]
report(1, not d1, f"YAML parse; name={f_new['name']!r}; {len(f_new['sources'])} sources, đều tồn tại", d1)

# 2. Token {…} resolve theo frontmatter DESIGN.md
dfm, _ = fm(DESIGN)


def resolve(path):
    node = dfm
    for p in path.split("."):
        if not isinstance(node, dict) or p not in node:
            return False
        node = node[p]
    return True


toks = set(re.findall(r"\{([a-zA-Z][\w-]*(?:\.[\w-]+)+)\}", NEW))
bad = sorted(t for t in toks if not resolve(t) and t not in ALLOWED_NEW_TOKENS)
pending = sorted(t for t in toks if not resolve(t) and t in ALLOWED_NEW_TOKENS)
report(2, not bad, f"{len(toks)} token trong file, không resolve {len(bad)}; chờ DESIGN thêm: {pending or 'không'}", bad)

# 3. Ngoài khối Mobile, frontmatter và chỗ sửa §1 của hợp đồng: không đổi
rest = "".join(t for k, _, t in BLOCKS if k == "rest").split("\n---\n", 1)[1]
# Sửa chéo bề mặt được phép (reconcile-mobile-reviews.md): phần Web, UJ-9 nhánh lỗi 1 bước 3 (kênh thông báo khi thu hồi vì nguy hại)
ALLOWED = [r"anh Tuấn nhận thông báo phải rời hiện trường\.$", r"anh Tuấn nhận thông báo trên kênh An toàn của app"]
rest_old = "".join(t for k, _, t in split(OLD) if k == "rest").split("\n---\n", 1)[1]
a, b = rest_old.splitlines(), rest.splitlines()
other = []
for op, i1, i2, j1, j2 in difflib.SequenceMatcher(None, a, b, autojunk=False).get_opcodes():
    if op == "equal":
        continue
    for ln in a[i1:i2] + b[j1:j2]:
        if ln.strip() and not any(re.search(p, ln) for p in ALLOWED):
            other.append(f"{op}: {ln[:110]!r}")
blank_only = [f"{op}" for op, i1, i2, j1, j2 in difflib.SequenceMatcher(None, a, b, autojunk=False).get_opcodes()
              if op != "equal" and not any(x.strip() for x in a[i1:i2] + b[j1:j2])]
ch = [ln[:90] for ln in difflib.unified_diff(a, b, lineterm="", n=0) if ln[:1] in "+-" and ln[:3] not in ("+++", "---") and ln[1:].strip()]
report(3, not other, f"ngoài Mobile: {len(ch)} dòng đổi, đều là sửa chéo bề mặt đã liệt kê (Web UJ-9 nhánh lỗi 1 #3); dòng trống đổi {len(blank_only)}", other)
for c in ch:
    print("      ·", c)

# 4. Id mobile.*: định nghĩa ở Copy Deck Mobile == hợp đồng §8; dùng ngoài Copy Deck đều có định nghĩa
deck_m = mob_sec("Copy Deck")
defined = {re.match(r"\| `(mobile\.[a-z0-9.-]+)`", l).group(1) for l in deck_m.splitlines() if re.match(r"\| `mobile\.", l)}
contract_ids = set(re.findall(r"^\| `(mobile\.[a-z0-9.-]+)` \|", CONTRACT.split("## 8.", 1)[1].split("## 9.", 1)[0] + CONTRACT.split("## 11.", 1)[1], re.M))
outside = NEW.replace(deck_m, "")
used = set(re.findall(r"`(mobile\.[a-z0-9.-]*[a-z0-9])`", outside))
d4 = [f"chỉ ở hợp đồng {i}" for i in sorted(contract_ids - defined)] + [f"không có ở hợp đồng {i}" for i in sorted(defined - contract_ids)]
d4 += [f"dùng mà chưa định nghĩa {i}" for i in sorted(used - defined)]
d4 += [f"định nghĩa mà không dùng ngoài Copy Deck {i}" for i in sorted(defined - used)]
report(4, not d4, f"{len(defined)} id mobile.* định nghĩa / {len(contract_ids)} ở hợp đồng; {len(used)} id dùng ngoài Copy Deck", d4)

# 4b. Id dùng lại (web.*, btn.*, err.*, sr.*, notif.*, b2.*, b3.*) trong khối Mobile đều có định nghĩa ở Copy Deck
deck_all = sec(NEW, "Copy Deck")
deck_ids = {i for l in deck_all.splitlines() if l.startswith("| `") for i in re.findall(r"`([a-z0-9]+(?:\.[a-z0-9-]+)+)`", l.split("|")[1])}
reused = set(re.findall(r"`((?:web|btn|err|sr|notif|b2|b3|hazard)\.[a-z0-9.-]*[a-z0-9])`", MOB))
undef = sorted(i for i in reused if i not in deck_ids)
report("4b", not undef, f"{len(reused)} id Mini App/Web dùng lại trong khối Mobile, chưa định nghĩa {len(undef)}", undef)

# 5. Component mobile-*: đúng 14 tên của hợp đồng; mỗi tên có dòng ở bảng Component Patterns Mobile
c_contract = set(re.findall(r"^\| `(mobile-[a-z-]+)` ·", CONTRACT, re.M))
c_used = set(re.findall(r"`(mobile-[a-z-]+)`", MOCK.sub("", NEW)))
cp = mob_sec("Component Patterns")
c_row = {c for c in c_contract if re.search(rf"^\| [^|]*`{c}`", cp, re.M)}
d5 = [f"lạ {c}" for c in sorted(c_used - c_contract)] + [f"chưa dùng {c}" for c in sorted(c_contract - c_used)]
d5 += [f"thiếu dòng bảng {c}" for c in sorted(c_contract - c_row)]
report(5, not d5, f"hợp đồng {len(c_contract)} component; spine dùng {len(c_used & c_contract)}; có dòng bảng {len(c_row)}", d5)

# 6. Số MB: dòng ở Open Questions Mobile == hợp đồng §9 == MB1..MB22; mọi tham chiếu MB nằm trong tập đó
oq = mob_sec("Open Questions")
mb_rows = re.findall(r"^\| (MB\d+) \|", oq, re.M)
mb_contract = re.findall(r"^\| (MB\d+) \|", CONTRACT, re.M)
mb_refs = set(re.findall(r"\bMB\d+\b", NEW))
d6 = [] if mb_rows == mb_contract == [f"MB{i}" for i in range(1, 29)] else [f"dòng spine {mb_rows}", f"hợp đồng {mb_contract}"]
d6 += [f"tham chiếu lạ {m}" for m in sorted(mb_refs - set(mb_contract))]
report(6, not d6, f"{len(mb_rows)} dòng MB ở spine, {len(mb_contract)} ở hợp đồng; {len(mb_refs)} số MB được nhắc", d6)

# 7. Màn ↔ hành trình
ia, kf = mob_sec("Information Architecture"), mob_sec("Key Flows")
rows = {m.group(1): m.group(2) for m in re.finditer(r"^\| (Mobile-\d+) \|(?:[^|]*\|){5}([^|]*)\|$", ia, re.M)}
heads = re.findall(r"^### Mobile — (.+)$", kf, re.M)
branches = re.findall(r"^\*\*([^*]+?)\.?\*\*", kf.split("### Mobile — Nhánh phụ", 1)[1], re.M)


def journey_ok(part):
    part = part.strip()
    if part == "Mọi hành trình":
        return True
    m = re.match(r"(UJ-\d+(?: nhánh 1)?|chị Thu)((?: #\d+(?:–\d+)?,?)*)$", part)
    if m:
        h = next((x for x in heads if (x.startswith(m.group(1)) if m.group(1) != "chị Thu" else "Chị Thu" in x)), None)
        if not h:
            return False
        body = kf.split(f"### Mobile — {h}", 1)[1].split("\n### ", 1)[0]
        nums = [int(n) for n in re.findall(r"\d+", m.group(2))]
        return all(re.search(rf"^{n}\. ", body, re.M) for n in nums)
    m = re.match(r"[Nn]hánh (.+?)(?: \(.+\))?$", part)
    return bool(m) and any(b.startswith(m.group(1)) for b in branches)


d7 = [f"thiếu dòng Mobile-{i}" for i in range(1, 15) if f"Mobile-{i}" not in rows]
d7 += [f"{s}: '{p.strip()}' không khớp hành trình" for s, cell in rows.items() for p in cell.split(";") if not journey_ok(p)]
# mỗi hành trình (tiêu đề và nhánh phụ) dừng ở ít nhất một màn
units = {h: kf.split(f"### Mobile — {h}", 1)[1].split("\n### ", 1)[0] for h in heads if h not in ("Quy ước", "Nhánh phụ `[ASSUMPTION]`")}
nb = kf.split("### Mobile — Nhánh phụ", 1)[1]
for i, b in enumerate(branches):
    units[f"nhánh {b}"] = nb.split(f"**{b}", 1)[1].split("\n**", 1)[0]
d7 += [f"hành trình không có màn: {u}" for u, txt in units.items() if not re.search(r"Mobile-\d+|Cần xử lý|Tất cả Nhiệm vụ|Hồ sơ", txt)]
people = ["anh Tuấn", "chị Thu", "anh Minh", "chị Lan"]
d7 += [f"thiếu nhân vật {p}" for p in people if p not in kf]
peaks = [h for h, t in units.items() if "**ĐỈNH" in t]
report(7, not d7, f"{len(rows)} màn có hành trình; {len(units)} hành trình, mỗi cái dừng ở một màn; có ĐỈNH: {len(peaks)} ({', '.join(p[:18] for p in peaks)})", d7)

# 8. Link tương đối
links = set(re.findall(r"\]\(([^)\s]+)\)", NEW))
rel = [l for l in links if not re.match(r"https?://|#|mailto:", l)]
broken = [l for l in rel if not os.path.exists(os.path.join(W, l.split("#")[0]))]
report(8, not broken, f"{len(links)} link, {len(rel)} tương đối, hỏng {len(broken)}", broken)

# 9. Giọng: không chấm than, không 'bạn' ngoài ngoặc kép trong khối Mobile; mỗi section mặc định có ### Mobile
strip_q = lambda s: re.sub(r'"[^"\n]*"', "", s)  # noqa: E731
bang = [l[:70] for l in MOB.splitlines() if "!" in strip_q(l)]
xh = [l[:70] for l in MOB.splitlines() if re.search(r"\b[Bb]ạn\b", strip_q(l))]
need = ["Foundation", "Information Architecture", "Voice and Tone", "Component Patterns", "State Patterns", "Interaction Primitives",
        "Accessibility Floor", "Key Flows", "Inspiration & Anti-patterns", "Responsive & Platform", "Copy Deck", "Open Questions"]
miss = [s for s in need if not mob_sec(s)]
report(9, not bang and not xh and not miss, f"chấm than {len(bang)}; 'bạn' {len(xh)}; section thiếu ### Mobile: {miss or 'không'}", bang + xh)

# 10. Mọi [ASSUMPTION] trong khối Mobile (ngoài Copy Deck, đã gom ở A31; ngoài tiêu đề ###) trỏ về một dòng Sổ giả định
cd_m = mob_sec("Copy Deck")
body_m = MOB.replace(cd_m, "")
un = []
for m in re.finditer(r"\[ASSUMPTION[^\]]*\]", body_m):
    line_start = body_m.rfind("\n", 0, m.start()) + 1
    if body_m[line_start:].startswith("### ") or "C-13 `[ASSUMPTION]` đã được chủ dự án duyệt" in body_m[m.start() - 30:m.end() + 30]:
        continue
    if not re.search(r"A\d\d", body_m[m.end():m.end() + 80]):
        un.append(body_m[max(0, m.start() - 60):m.end()].replace("\n", " "))
n_as = body_m.count("[ASSUMPTION")
report(10, not un, f"[ASSUMPTION] trong khối Mobile ngoài Copy Deck: {n_as}, chưa neo {len(un)}", un)

# 11. Số A được nhắc trong khối Mobile đều có dòng ở Sổ giả định của DESIGN.md (A20–A44)
d_ledger = set(re.findall(r"^\| (A\d+) \|", DESIGN, re.M))
a_refs = set(re.findall(r"Sổ giả định (A\d+)", MOB)) | set(re.findall(r"\b(A(?:2\d|3\d|4\d))\b", MOB))
miss = sorted(a for a in a_refs if a not in d_ledger)
report(11, not miss and {f"A{i}" for i in range(20, 45)} <= d_ledger, f"{len(a_refs)} số A nhắc trong khối Mobile; thiếu ở sổ DESIGN: {miss or 'không'}", miss)

# 12. Chéo DESIGN.md: 14 tên mobile-* trùng nhau; số MB dùng ở DESIGN có dòng ở đây; id mobile.* trong DESIGN có định nghĩa
d_comp = set(re.findall(r"(?<![\w-])(mobile-[a-z0-9-]+)", MOCK.sub("", DESIGN))) - {"mobile-tap-min"}
e_comp = set(re.findall(r"(?<![\w-])(mobile-[a-z0-9-]+)", MOCK.sub("", NEW))) - {"mobile-contract", "mobile-tap-min"}
d_mb = set(re.findall(r"\bMB\d+\b", DESIGN))
d_ids = set(re.findall(r"`(mobile\.[a-z0-9.-]*[a-z0-9])`", DESIGN))
d12 = [f"tên lệch {sorted(d_comp ^ e_comp)}"] * bool(d_comp ^ e_comp) + [f"MB ở DESIGN không có dòng {sorted(d_mb - set(mb_rows))}"] * bool(d_mb - set(mb_rows))
d12 += [f"id ở DESIGN chưa định nghĩa {sorted(d_ids - defined)}"] * bool(d_ids - defined)
report(12, not d12 and len(d_comp) == 14, f"mobile-* DESIGN {len(d_comp)} = EXPERIENCE {len(e_comp)}; MB ở DESIGN {len(d_mb)}; id mobile.* ở DESIGN {len(d_ids)}", d12)

wo, wn = len(OLD.split()), len(NEW.split())
print(f"Từ: trước {wo}, sau {wn} (+{wn - wo}); khối Mobile {len(MOB.split())}; [ASSUMPTION] trong khối Mobile {MOB.count('[ASSUMPTION]')}")
print("TỔNG:", "ĐẠT" if ok_all else "CHƯA ĐẠT")
sys.exit(0 if ok_all else 1)
