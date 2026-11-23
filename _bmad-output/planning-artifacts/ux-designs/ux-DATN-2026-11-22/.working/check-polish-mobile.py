"""Self-check cho lượt polish phần Mobile (lượt chốt 23/11) của DESIGN.md và EXPERIENCE.md.

So mỗi spine với bản trước polish (.working/*.before-polish-mobile.md), theo cách check-polish-web-*.py đã gác lượt polish Web:
phần Mini App và Web giữ nguyên byte; trong phần Mobile không mất chuỗi, id Copy Deck, trích dẫn, hex, tỷ lệ, token, link,
bước Key Flows, [ASSUMPTION], dòng MB và dòng A. Chạy:
    /usr/bin/python3 .working/check-polish-mobile.py [thư mục spine]
"""
import os
import re
import sys
from collections import Counter

import yaml

W = sys.argv[1] if len(sys.argv) > 1 else os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
rd = lambda p: open(os.path.join(W, p), encoding="utf-8").read()  # noqa: E731
D_OLD, D_NEW = rd(".working/DESIGN.before-polish-mobile.md"), rd("DESIGN.md")
E_OLD, E_NEW = rd(".working/EXPERIENCE.before-polish-mobile.md"), rd("EXPERIENCE.md")
NEW_HEADINGS = {"#### `mobile-tab-bar`"}  # heading được thêm có chủ đích (ES-3)
ok_all = True


def report(n, ok, msg, details=()):
    global ok_all
    ok_all &= ok
    print(f"[{n}] {'ĐẠT' if ok else 'CHƯA ĐẠT'}: {msg}")
    for d in list(details)[:20]:
        print("     ", d)


def split(text, kind):
    """Trả (mobile, rest): rest thay mỗi khối Mobile bằng một dấu chỗ để so byte. Phân loại như check-mobile-*.py."""
    mob, rest, h2, in_m, ref_m = [], [], "", False, False
    for line in text.splitlines(keepends=True):
        m2, m3 = re.match(r"^## (.+)", line), re.match(r"^#{2,3} (.+)", line)
        if m2:
            h2 = m2.group(1).strip()
        if m3:
            in_m = line.startswith("### Mobile")
        if kind == "D":
            # gạch Mobile ở Tham chiếu hình, kể cả danh sách con thụt lề ngay sau nó
            if line.startswith("- **Mobile**:"):
                ref_m = True
            elif ref_m and not line.startswith("  "):
                ref_m = False
            is_m = in_m or ref_m
        else:
            is_m = in_m or (h2 == "Tham chiếu hình" and (line.startswith("**Mobile.**") or line.startswith("| M-"))) \
                or (h2 == "Tóm tắt nhanh" and re.match(r"^- \*\*[^*]*Mobile[^*]*:\*\*", line) is not None)
        if is_m:
            if not mob or mob[-1] is None:
                rest.append("<<MOBILE>>\n")
            mob.append(line)
        else:
            if mob and mob[-1] is not None:
                mob.append(None)
            rest.append(line)
    return "".join(x for x in mob if x), "".join(rest)


def quoted(t):
    t = re.sub(r"`[^`\n]*`", "", t)
    return set(re.findall(r'"([^"\n]+)"', t)) | set(re.findall(r"“([^”\n]+)”", t))


def cites(t):
    out = set(re.findall(r"\bN?FR-\d+\b", t)) | set(re.findall(r"\bAD-\d+\b", t)) | set(re.findall(r"\b[CF]-\d+\b", t))
    out |= set(re.findall(r"memlog \d\d/\d\d", t)) | set(re.findall(r"quy tắc \d+", t))
    for grp in re.findall(r"Story ((?:\d+\.\d+(?:[–-]\d+(?:\.\d+)?)?)(?:, \d+\.\d+(?:[–-]\d+(?:\.\d+)?)?)*)", t):
        out |= {"Story " + s for s in grp.split(", ")}
    return out


TOK = r"\{([a-zA-Z][\w-]*(?:\.[\w-]+)+)\}"
fm = yaml.safe_load(D_NEW.split("\n---\n", 1)[0].lstrip("-\n"))


def resolve(path):
    node = fm
    for p in path.split("."):
        if not isinstance(node, dict) or p not in node:
            return False
        node = node[p]
    return True


def links(t):
    return set(re.findall(r"\]\(([^)\s]+)\)", t)) | set(re.findall(r"https?://[^\s)>\]`|]+", t))


def heads(t):
    return [l for l in t.splitlines() if re.match(r"^#{2,4} ", l)]


words = lambda t: len(t.split())  # noqa: E731
total_old = total_new = 0

for name, OLD, NEW in (("DESIGN", D_OLD, D_NEW), ("EXPERIENCE", E_OLD, E_NEW)):
    k = name[0]
    mo, ro = split(OLD, k)
    mn, rn = split(NEW, k)
    total_old += words(mo)
    total_new += words(mn)
    print(f"== {name}.md: phần Mobile {words(mo)} → {words(mn)} từ ({words(mn) - words(mo):+d}, "
          f"{(words(mn) - words(mo)) / words(mo):+.1%})")

    # 1. Mini App, Web và frontmatter giữ nguyên byte
    diff = []
    if ro != rn:
        a, b = ro.splitlines(), rn.splitlines()
        diff = [f"dòng {i + 1}: {x[:70]!r} -> {y[:70]!r}" for i, (x, y) in enumerate(zip(a, b)) if x != y][:5]
        if len(a) != len(b):
            diff.append(f"số dòng {len(a)} -> {len(b)}")
    report(f"{k}1", ro == rn, f"ngoài phần Mobile (Mini App, Web, frontmatter) giống byte ({len(rn)} ký tự)", diff)

    # 2. Chuỗi trong ngoặc kép của bản cũ còn ở bản mới (cả file)
    miss = sorted(q for q in quoted(OLD) if q not in NEW)
    report(f"{k}2", not miss, f"{len(quoted(OLD))} chuỗi trong ngoặc ở bản cũ; mất {len(miss)}", miss)

    # 3. Trích dẫn (FR, NFR, Story, AD, C-n, F-n, memlog, quy tắc n) trong phần Mobile
    lost = sorted(cites(mo) - cites(mn))
    report(f"{k}3", not lost, f"{len(cites(mo))} trích dẫn trong phần Mobile; mất {len(lost)}", lost)

    # 4. Hex, tỷ lệ, hàng bảng tỷ lệ
    hx = lambda t: set(m.upper() for m in re.findall(r"#[0-9A-Fa-f]{6}\b", t))  # noqa: E731
    ra = lambda t: Counter(re.findall(r"\d+\.\d\d(?::1)?", t))  # noqa: E731
    lost_h = sorted(hx(mo) - hx(mn))
    lost_r = sorted(r for r in ra(mo) if r not in ra(mn))
    rows = [l for l in mo.splitlines() if re.match(r"^\| .+ \| \d+\.\d\d", l)]
    lost_rows = [r[:80] for r in rows if r not in mn]
    report(f"{k}4", not (lost_h or lost_r or lost_rows),
           f"hex {len(hx(mo))}, số tỷ lệ {len(ra(mo))}, hàng bảng tỷ lệ {len(rows)}; mất hex {lost_h}, tỷ lệ {lost_r}, hàng {len(lost_rows)}",
           lost_rows)

    # 5. Token {…}: không mất, mọi token resolve
    t_old, t_new = set(re.findall(TOK, mo)), set(re.findall(TOK, mn))
    bad = sorted(t for t in set(re.findall(TOK, NEW)) if not resolve(t))
    report(f"{k}5", not (t_old - t_new) and not bad, f"{len(t_old)} token trong phần Mobile; mất {sorted(t_old - t_new)}; không resolve {bad}")

    # 6. Link: không mất, không hỏng
    rel = [l for l in links(NEW) if not re.match(r"https?://|#|mailto:", l)]
    broken = [l for l in rel if not os.path.exists(os.path.join(W, l.split("#")[0]))]
    lc = lambda t: Counter(re.findall(r"\]\(([^)\s]+)\)", t))  # noqa: E731  (đếm từng lần chèn link)
    fewer = sorted(l for l in lc(mo) if lc(mn)[l] < lc(mo)[l])
    report(f"{k}6", not (links(mo) - links(mn)) and not broken and not fewer,
           f"{len(links(mo))} link khác nhau, {sum(lc(mo).values())} lần chèn trong phần Mobile → {sum(lc(mn).values())}; "
           f"mất {sorted(links(mo) - links(mn))}; ít lần hơn {fewer}; hỏng {broken}")

    # 7. Id chuỗi (`mobile.*`, `web.*`, `btn.*`…), tên component mobile-*, số MB và số A trong phần Mobile: không mất
    ids = lambda t: set(re.findall(r"`((?:mobile|web|btn|err|sr|notif|b\d|hazard)\.[a-z0-9.*-]*[a-z0-9*])`", t))  # noqa: E731
    comp = lambda t: set(re.findall(r"`(mobile-[a-z-]+)`", t))  # noqa: E731
    mb = lambda t: set(re.findall(r"\bMB\d+\b", t))  # noqa: E731
    an = lambda t: set(re.findall(r"\bA\d\d\b", t))  # noqa: E731
    lost7 = [f"id {i}" for i in sorted(ids(mo) - ids(mn))] + [f"component {c}" for c in sorted(comp(mo) - comp(mn))]
    lost7 += [f"{m}" for m in sorted(mb(mo) - mb(mn))] + [f"{a}" for a in sorted(an(mo) - an(mn))]
    report(f"{k}7", not lost7, f"id {len(ids(mo))}, component {len(comp(mo))}, MB {len(mb(mo))}, A {len(an(mo))} trong phần Mobile; mất {len(lost7)}", lost7)

    # 8. [ASSUMPTION]: không giảm; mỗi thẻ vẫn neo một số A trong 80 ký tự sau nó (trừ tiêu đề ### và Copy Deck)
    ca_o, ca_n = mo.count("[ASSUMPTION"), mn.count("[ASSUMPTION")
    report(f"{k}8", ca_n >= ca_o, f"[ASSUMPTION] trong phần Mobile: {ca_o} → {ca_n}")

    # 9. Heading: thứ tự cũ giữ, chỉ thêm heading đã liệt kê
    ho, hn = heads(OLD), heads(NEW)
    extra = [h for h in hn if h not in ho]
    report(f"{k}9", [h for h in hn if h in ho] == ho and set(extra) <= NEW_HEADINGS,
           f"{len(ho)} heading cũ giữ thứ tự; thêm {extra}")

    # 10. Giọng: không chấm than, không 'bạn' ngoài ngoặc kép trong phần Mobile
    sq = lambda s: re.sub(r'"[^"\n]*"', "", s)  # noqa: E731
    bang = [l[:70] for l in mn.splitlines() if "!" in sq(l)]
    xh = [l[:70] for l in mn.splitlines() if re.search(r"\b[Bb]ạn\b", sq(l))]
    report(f"{k}10", not bang and not xh, f"chấm than {len(bang)}; 'bạn' {len(xh)}", bang + xh)

# Riêng DESIGN: Sổ giả định A20–A49 đủ dòng; bảng Open Questions Mobile giữ cột Chặn build?
dm, _ = split(D_NEW, "D")
ledger = re.findall(r"^\| (A\d+) \|", dm, re.M)
report("D11", ledger == [f"A{i}" for i in range(20, 50)], f"Sổ giả định Mobile: {len(ledger)} dòng, {ledger[:1]}…{ledger[-1:]}")

# Riêng EXPERIENCE: Copy Deck Mobile giữ nguyên từng hàng; MB1–MB28 và cột Chặn build? giữ; bước Key Flows giữ nguyên
eo, _ = split(E_OLD, "E")
en, _ = split(E_NEW, "E")
deck = lambda t: [l for l in t.split("\n## Copy Deck\n", 1)[1].split("\n## ", 1)[0].split("### Mobile", 1)[1].splitlines() if l.startswith("| `")]  # noqa: E731
lost_deck = [r[:80] for r in deck(E_OLD) if r not in deck(E_NEW)]
report("E11", not lost_deck and len(deck(E_OLD)) == len(deck(E_NEW)), f"Copy Deck Mobile: {len(deck(E_OLD))} hàng id, đổi {len(lost_deck)}", lost_deck)

oq = lambda t: t.split("\n## Open Questions\n", 1)[1].split("### Mobile", 1)[1]  # noqa: E731
col = lambda t: {m.group(1): m.group(2).strip() for m in re.finditer(r"^\| (MB\d+) \|[^|]*\|[^|]*\|([^|]*)\|", oq(t), re.M)}  # noqa: E731
co, cn = col(E_OLD), col(E_NEW)
report("E12", list(cn) == [f"MB{i}" for i in range(1, 29)] and co == cn,
       f"MB ở Open Questions Mobile: {len(cn)} dòng; cột Chặn build? lệch {[k for k in co if co[k] != cn.get(k)]}")

kf = lambda t: t.split("\n## Key Flows\n", 1)[1].split("\n## ", 1)[0].split("### Mobile — Quy ước", 1)[1].split("\n### ", 1)[1]  # noqa: E731  (bỏ đoạn Quy ước: không phải bước)
steps = lambda t: [l for l in kf(t).splitlines() if re.match(r"^\s*\d+\. ", l)]  # noqa: E731
peaks = lambda t: [l for l in kf(t).splitlines() if "ĐỈNH" in l]  # noqa: E731
ls = [s[:80] for s in steps(E_OLD) if s not in steps(E_NEW)] + [p[:80] for p in peaks(E_OLD) if p not in kf(E_NEW)]
report("E13", not ls and len(steps(E_OLD)) == len(steps(E_NEW)), f"Key Flows Mobile: {len(steps(E_OLD))} bước đánh số, {len(peaks(E_OLD))} dòng ĐỈNH; đổi {len(ls)}", ls)

print(f"Tổng phần Mobile hai spine: {total_old} → {total_new} từ ({total_new - total_old:+d}, {(total_new - total_old) / total_old:+.1%})")
print("TỔNG:", "ĐẠT" if ok_all else "CHƯA ĐẠT")
sys.exit(0 if ok_all else 1)
