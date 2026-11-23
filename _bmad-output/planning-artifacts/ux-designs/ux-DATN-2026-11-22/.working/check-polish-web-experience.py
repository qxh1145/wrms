"""Self-check cho lượt polish phần Web của EXPERIENCE.md.

So EXPERIENCE.md với .working/EXPERIENCE.before-polish-web.md. Chạy:
    uv run --with pyyaml python .working/check-polish-web-experience.py <thư mục spine>
"""
import os
import re
import sys
from collections import Counter

import yaml

W = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(W, ".working"))
import webblocks as wb  # noqa: E402

OLD = open(os.path.join(W, ".working/EXPERIENCE.before-polish-web.md"), encoding="utf-8").read()
NEW = open(os.path.join(W, "EXPERIENCE.md"), encoding="utf-8").read()
DESIGN = open(os.path.join(W, "DESIGN.md"), encoding="utf-8").read()
OLD_W, NEW_W = wb.web_text(OLD), wb.web_text(NEW)
ok_all = True


def report(n, ok, msg, details=()):
    global ok_all
    ok_all &= ok
    print(f"[{n}] {'ĐẠT' if ok else 'CHƯA ĐẠT'}: {msg}")
    for d in details:
        print("    ", d)


# 1. Mini App giữ nguyên byte (gồm frontmatter); tiêu đề khối Web giữ nguyên
mo, mn = wb.mini_text(OLD), wb.mini_text(NEW)
diff = []
if mo != mn:
    a, b = mo.splitlines(), mn.splitlines()
    diff = [f"dòng {i + 1}: {x[:70]!r} -> {y[:70]!r}" for i, (x, y) in enumerate(zip(a, b)) if x != y][:5]
    if len(a) != len(b):
        diff.append(f"số dòng {len(a)} -> {len(b)}")
lab = lambda t: [l for k, l, _ in wb.split(t) if k == "web"]  # noqa: E731
report(1, mo == mn and lab(OLD) == lab(NEW),
       f"Mini App giống byte ({len(mo)} ký tự); {len(lab(NEW))} khối Web cùng nhãn, cùng thứ tự", diff)


# 2. Chuỗi trong ngoặc kép của bản cũ còn ở bản mới (cả file)
def quoted(t):
    t = re.sub(r"`[^`\n]*`", "", t)  # bỏ code span (aria-*="…" không phải chuỗi giao diện)
    return re.findall(r'"([^"\n]+)"', t) + re.findall(r"“([^”\n]+)”", t)


old_q, new_q = sorted(set(quoted(OLD))), set(quoted(NEW))
miss_q = [s for s in old_q if s not in new_q]
report(2, not miss_q, f"{len(old_q)} chuỗi trong ngoặc ở bản cũ; mất {len(miss_q)}", miss_q)


# 3. Id web.*: mọi id định nghĩa ở Copy Deck cũ vẫn được định nghĩa; id dùng ở bản mới đều có định nghĩa
def deck_ids(t):
    deck = t.split("## Copy Deck", 1)[1].split("\n## ", 1)[0]
    out = set()
    for line in deck.splitlines():
        if line.startswith("| `"):
            out |= set(re.findall(r"`([a-z0-9]+(?:\.[a-z0-9-]+)+)`", line.split("|")[1]))
    return out


d_old, d_new = deck_ids(OLD), deck_ids(NEW)
used = {u for u in re.findall(r"`((?:web|sr|btn|err|notif|hazard)\.[a-z0-9.-]+)`", NEW) if not u.endswith((".md", ".py"))}
undef = sorted(u for u in used if u not in d_new and not u.endswith(".*"))
lost_def = sorted(i for i in d_old if i.startswith("web.") and i not in d_new)
ref_old = Counter(re.findall(r"`(web\.[a-z0-9.-]+)`", OLD_W))
ref_new = Counter(re.findall(r"`(web\.[a-z0-9.-]+)`", NEW_W))
only_def = sorted(i for i in d_new if i.startswith("web.") and ref_new[i] <= 1 and ref_old[i] > 1)
report(3, not lost_def and not undef,
       f"{len([i for i in d_old if i.startswith('web.')])} id web.* định nghĩa ở bản cũ; mất định nghĩa {len(lost_def)}; "
       f"id dùng mà chưa định nghĩa {len(undef)}", lost_def + undef)
print(f"     id chỉ còn ở chỗ định nghĩa sau polish (trước có tham chiếu ngoài): {only_def}")


# 4. Link
def links(t):
    return set(re.findall(r"\]\(([^)\s]+)\)", t)) | set(re.findall(r"https?://[^\s)>\]`|]+", t))


lost_l = sorted(links(OLD) - links(NEW))
rel = [l for l in links(NEW) if not re.match(r"https?://|#|mailto:", l)]
broken = [l for l in rel if not os.path.exists(os.path.join(W, l))]
report(4, not lost_l and not broken, f"{len(links(OLD))} link cũ, mất {len(lost_l)}; {len(rel)} link tương đối, hỏng {len(broken)}",
       lost_l + broken)

# 5. Token {…}: token cũ còn đủ; mọi token resolve theo frontmatter DESIGN.md
TOK = r"\{([a-zA-Z][\w-]*(?:\.[\w-]+)+)\}"
fm = yaml.safe_load(DESIGN.split("\n---\n", 1)[0].lstrip("-\n"))


def resolve(path):
    node = fm
    for p in path.split("."):
        if not isinstance(node, dict) or p not in node:
            return False
        node = node[p]
    return True


t_old, t_new = set(re.findall(TOK, OLD)), set(re.findall(TOK, NEW))
lost_t, bad_t = sorted(t_old - t_new), sorted(t for t in t_new if not resolve(t))
report(5, not lost_t and not bad_t, f"{len(t_old)} token cũ, mất {len(lost_t)}; {len(t_new)} token mới, không resolve {len(bad_t)}",
       [f"mất {t}" for t in lost_t] + [f"không resolve {t}" for t in bad_t])

# 6. [ASSUMPTION] theo tiểu mục Web: chỉ được dời, không được mất
ca = lambda t: {l: x.count("[ASSUMPTION]") for k, l, x in wb.split(t) if k == "web"}  # noqa: E731
ao, an = ca(OLD), ca(NEW)
moves = [f"{l}: {ao[l]} -> {an.get(l, 0)}" for l in ao if ao[l] != an.get(l, 0)]
REMOVED_DELIBERATELY = []  # ghi nhãn tiểu mục + lý do nếu cố ý bỏ một giả định
report(6, sum(an.values()) >= sum(ao.values()) - len(REMOVED_DELIBERATELY),
       f"[ASSUMPTION] phần Web: cũ {sum(ao.values())}, mới {sum(an.values())}; tiểu mục đổi số (dời): {len(moves)}; "
       f"cố ý bỏ: {REMOVED_DELIBERATELY or 'không'}", moves)


# 7. Trích dẫn FR-, NFR-, Story, AD- (cả file)
def cites(t):
    out = set(re.findall(r"\bN?FR-\d+\b", t)) | set(re.findall(r"\bAD-\d+\b", t))
    for grp in re.findall(r"Story ((?:\d+\.\d+(?:[–-]\d+(?:\.\d+)?)?)(?:, \d+\.\d+(?:[–-]\d+(?:\.\d+)?)?)*)", t):
        out |= {"Story " + s for s in grp.split(", ")}
    return out


lost_c = sorted(cites(OLD) - cites(NEW))
lost_cw = sorted(cites(OLD_W) - cites(NEW_W))
report(7, not lost_c and not lost_cw, f"{len(cites(OLD))} trích dẫn ở bản cũ; mất ở cả file {len(lost_c)}, mất ở phần Web {len(lost_cw)}",
       lost_c + [f"(Web) {c}" for c in lost_cw])

# 8. Số W
wo, wn = set(re.findall(r"\bW\d{1,2}\b", OLD_W)), set(re.findall(r"\bW\d{1,2}\b", NEW_W))
oq = NEW.split("## Open Questions", 1)[1].split("### Web", 1)[1]
rows = set(re.findall(r"^\| (W\d+) \|", oq, re.M))
report(8, wo <= wn and rows == {f"W{i}" for i in range(1, 16)},
       f"số W ở phần Web cũ {len(wo)}, mới {len(wn)}, mất {sorted(wo - wn)}; dòng W ở Open Questions: {len(rows)}/15")

# 9. Key Flows: dòng ĐỈNH giữ nguyên, số bước đánh số mỗi hành trình không đổi, nhân vật còn
kf = lambda t: {l: x for k, l, x in wb.split(t) if k == "web" and l.startswith("Key Flows")}  # noqa: E731
ko, kn = kf(OLD), kf(NEW)
peak_old = [ln for x in ko.values() for ln in x.splitlines() if "**ĐỈNH" in ln and re.match(r"^\d+\. ", ln)]
peak_new = {ln for x in kn.values() for ln in x.splitlines()}
peak_miss = [p[:80] for p in peak_old if p not in peak_new]
steps = [f"{l[:40]}: {len(re.findall(r'^\d+\. ', ko[l], re.M))} -> {len(re.findall(r'^\d+\. ', kn.get(l, ''), re.M))}"
         for l in ko if len(re.findall(r"^\d+\. ", ko[l], re.M)) != len(re.findall(r"^\d+\. ", kn.get(l, ""), re.M))]
people = ["chị Hà", "anh Minh", "cô Hoa", "chị Phương", "anh Tuấn", "chị Thu", "chị Mai", "anh Khoa", "chị Lan"]
lost_p = [p for p in people if p in "".join(ko.values()).lower() and p not in "".join(kn.values()).lower()]
report(9, not peak_miss and not steps and not lost_p,
       f"{len(peak_old)} dòng ĐỈNH, đổi {len(peak_miss)}; hành trình đổi số bước {len(steps)}; nhân vật mất {lost_p}",
       peak_miss + steps)

# 10. Component web-*: tên trong frontmatter DESIGN đều còn ở phần Web; không có tên lạ
comps = {c for c in fm.get("components", {}) if c.startswith("web-")}
named = set(re.findall(r"`(web-[a-z-]+)`", NEW_W)) - {"web-heading"}
report(10, comps <= named and named <= comps | {"web-heading"},
       f"DESIGN có {len(comps)} component web-*; phần Web nêu {len(named & comps)}; thiếu {sorted(comps - named)}; lạ {sorted(named - comps)}")

# 11. Giọng: không dấu chấm than, không xưng hô ngoài chuỗi ví dụ "Don't"; không còn "Web — <mục>" kiểu cũ
strip_q = lambda s: re.sub(r'"[^"\n]*"', "", s)  # noqa: E731
bang = [ln[:70] for ln in NEW_W.splitlines() if "!" in strip_q(ln)]
xh = [ln[:70] for ln in NEW_W.splitlines() if re.search(r"\b[Bb]ạn\b", strip_q(ln))]
oldref = re.findall(r"Web — (?:Foundation|Information|Voice|Component|State|Interaction|Accessibility|Responsive|Copy|Open)", NEW_W)
report(11, not bang and not xh, f"chấm than ngoài ngoặc {len(bang)}; 'bạn' ngoài ngoặc {len(xh)}; "
       f"tham chiếu kiểu 'Web — <mục>' còn {len(oldref)}", bang + xh)

wo_, wn_ = wb.words(OLD_W), wb.words(NEW_W)
print(f"Từ phần Web: trước {wo_}, sau {wn_} ({(wo_ - wn_) / wo_:.1%} bớt); cả file: trước {wb.words(OLD)}, sau {wb.words(NEW)}")
print("TỔNG:", "ĐẠT" if ok_all else "CHƯA ĐẠT")
sys.exit(0 if ok_all else 1)
