"""Sinh validation-report-mobile.html và .md từ ba review Mobile (đã gộp trùng).

Chạy: python3 .working/gen-validation-report-mobile.py  (từ thư mục workspace)
"""
import html, os, re, sys

HERE = os.path.dirname(os.path.abspath(__file__))
W = os.path.dirname(HERE)
sys.path.insert(0, HERE)
from vr_mobile_data_a import CATS, RUBRIC
from vr_mobile_data_b import A11Y_PRE, A11Y
from vr_mobile_data_c import SAFE_PRE, SAFE

TEMPLATE = os.path.join(W, '../../../../.claude/skills/bmad-ux/assets/validation-report-template.html')
REL = '_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22'
TS = '2026-11-23'
SEVS = ['critical', 'high', 'medium', 'low']
A11Y_LBL, SAFE_LBL = 'Accessibility', 'An toàn'


def norm(row):
    title, sev, loc, note, fix = row[:5]
    src = row[5] if len(row) > 5 else None
    merged = row[6] if len(row) > 6 else None
    return dict(title=title, sev=sev, loc=loc, note=note, fix=fix, src=src, merged=merged)


items = []  # (section_label, finding)
for r in RUBRIC:
    sec, sev, title, loc, note, *rest = r
    fix = rest[0] if rest else None
    items.append((sec, norm((title, sev, loc, note, fix) + tuple(rest[1:]))))
items += [(A11Y_LBL, norm(r)) for r in A11Y]
items += [(SAFE_LBL, norm(r)) for r in SAFE]

primary = [(s, f) for s, f in items if not f['merged']]
merged = [(s, f) for s, f in items if f['merged']]
count = {s: sum(1 for _, f in primary if f['sev'] == s) for s in SEVS}

# Self-check: số gốc, số gộp, số sau gộp.
assert len(RUBRIC) == 32 and len(A11Y) == 27 and len(SAFE) == 30, (len(RUBRIC), len(A11Y), len(SAFE))
assert len(merged) == 12 and len(primary) == 77, (len(merged), len(primary))
assert count == {'critical': 2, 'high': 13, 'medium': 35, 'low': 27}, count
assert all(f['fix'] for _, f in primary), 'primary thiếu fix'


def inline(t):
    t = html.escape(t, quote=False)
    t = re.sub(r'`([^`]+)`', r'<code>\1</code>', t)
    return re.sub(r'\*\*(.+?)\*\*', r'<strong>\1</strong>', t)


SYNTH = [
 '''Về cơ học, phần Mobile sạch: mọi tham chiếu token resolve, 53/53 id `mobile.*` có định nghĩa, 14 component `mobile-*` có ở cả hai spine, số MB và Sổ giả định khớp nhau. Phần này phủ đủ UJ-3, UJ-4, phía app của UJ-7, UJ-9 nhánh 1 và bảy nhánh phụ, nên dùng được làm hợp đồng cho phần lớn story phía app. Rủi ro dồn vào luồng chất thải nguy hại: khi Cờ được xác nhận, Key Flows và bảng thông báo đẩy ghi kênh và tiêu đề khác nhau; báo nguy hại bị xếp hàng thì Chi tiết Nhiệm vụ không có trạng thái; nhãn đọc của dải đỏ sai ở Nhiệm vụ đã thu hồi. Thêm nữa, chưa màn nào có hình (Visual reference coverage là mục duy nhất ở mức thin), và năm câu chặn build còn mở trong khi frontmatter ghi `final`.''',
 '''Hai lens thêm làm đổi bức tranh. Lens An toàn và mất mạng kết luận **chưa đủ an toàn để dựng phần hiện trường**, với 2 critical có chung một gốc: mọi tín hiệu dừng trên app chỉ hiện sau khi backend trả thành công. Báo nguy hại lúc mất sóng không có trạng thái dừng tại chỗ và có thể mất im lặng khi Minh chứng xếp hàng gửi trước (C1, gộp finding high của rubric); khởi động lạnh lúc không có sóng thì không tới được nút báo nguy hại (C2). Tám high của lens này đều nằm trên đường dừng: On Hold không ngắt màn chụp đang mở, Chi tiết không tự tải lại, push tắt im lặng được, dải Tạm dừng thiếu "rời hiện trường", UJ-9 #5 tả thông báo không có trong bảng, ngõ cụt ở Chờ nghiệm thu, hàng đợi không phân loại lỗi, màn 426 chặn cả báo nguy hại. Lens Accessibility không có critical và đánh giá phần nhìn là chắc nhất trong ba bề mặt, nhưng **chưa đủ để dựng và viết test phần TalkBack và xoay màn**: tên đọc gộp của dòng Nhiệm vụ đánh rơi thông tin, `liveRegion` thiếu cơ chế nên câu ở ĐỈNH UJ-9 nhánh 1 không chắc được đọc, dải đỏ có thứ tự đọc mâu thuẫn, khóa xoay ngang trượt 1.3.4.''',
 f'''Nên xử lý nhóm critical và high trước khi dựng key screen (MB23 đề xuất) và trước khi giữ `status: final` cho phần Mobile. Nhiều fix cần quyết định ngoài UX: lens An toàn đề xuất bảy câu hỏi mở mới cho PRD và kiến trúc (MB-a…MB-f, bổ sung MB3). Sau gộp trùng: {len(primary)} finding ({count['critical']} critical, {count['high']} high, {count['medium']} medium, {count['low']} low) từ 89 finding gốc.''',
]

DEDUP = [
 '''89 finding gốc (rubric 32, Accessibility 27, An toàn 30) → 77 sau gộp. Mỗi finding gộp giữ mức cao nhất và ghi đủ nguồn ở finding chính; bản gộp vẫn hiện trong section gốc với chỉ dẫn "Gộp vào".''',
 '''Rubric → An toàn: Flow coverage (kênh push khi xác nhận Cờ, high) → H5; State coverage (báo nguy hại xếp hàng, high) → C1; (mở app lúc mất mạng, medium) → C2; (máy dùng chung, medium) → M3; (thành viên trong Cần xử lý, medium) → M10; (hết bộ nhớ, low) → M13.''',
 '''Rubric → Accessibility: State coverage (`mobile.sr.task-row`, medium) → H1; (nhãn đọc dải đỏ khi thu hồi, medium) → H3.''',
 '''Giữa hai lens: An toàn M14 (gửi treo, Back khóa) → Accessibility M12; An toàn M4 (Nhận một chạm) → Accessibility M13; Accessibility L10 (401 làm mất chữ đang gõ) → An toàn M1. Ngược chiều: An toàn L1 (nút nguy hại sau gỡ Cờ, low) → State coverage (medium), vì rubric chấm cao hơn.''',
 '''Liên quan nhưng giữ riêng vì nói về hai mặt khác nhau: Accessibility H3 (thứ tự và nhãn đọc của dải, Nhiệm vụ đã thu hồi) và An toàn H4 (chữ nhìn thấy của dải Tạm dừng thiếu "rời hiện trường"); gạch thứ ba của Accessibility H3 và An toàn H1 (On Hold khi đang ở màn chụp, H1 là chỗ chính); Component coverage `mobile-camera` (bố cục) với Accessibility M10 và An toàn M6; State coverage `mobile-update-blocker` (Thử lại, Đăng xuất) với An toàn H8 và Accessibility L9; Accessibility M11 (vị trí gần đúng) và An toàn M11 (vị trí cũ); Bloat (phép tính 158dp) và Accessibility L1; Component coverage `sr.photo` và Accessibility L4; Accessibility M4(b) và An toàn L5.''',
]

MECH = [
 '''Token: không tham chiếu `{…}` nào hỏng; frontmatter có 14 `mobile-*`, mỗi cái có văn xuôi ở DESIGN và hành vi ở EXPERIENCE. Copy Deck: 53 id `mobile.*` có định nghĩa; 33 id dùng lại đều có định nghĩa; `web.err.wrong-platform` chỉ nhắc ở A32 để so sánh, đúng. MB1–MB22 cùng số ở hai spine; DESIGN nêu 8 câu chạm tới hình; dấu chặn build khớp ở MB3 và MB5. A20–A33 nối tiếp A19, không trùng số. Phần Mobile không có sơ đồ Mermaid.''',
 '''Hợp đồng lệch spine (spine thắng; ghi để không ai lấy số từ hợp đồng): `.working/mobile-contract.md` §4 ghi lớp phủ nhấn `FilledButton` 4.52:1, DESIGN 4.51:1; hợp đồng và memlog dòng 151 ghi lớp phủ nhấn mặc định 4.32:1, DESIGN 4.33:1; danh sách id dùng lại của hợp đồng thiếu `web.btn.password` và `b2.removed`.''',
 '''Accessibility, cần kiểm trên Flutter 3.50 trước khi sửa spine theo review: nhãn `NavigationBar` kẹp 1.3 còn `Badge` không, `Badge.largeSize` cố định; `Tooltip` tắt sau khoảng 1.5 giây; tiêu đề `AppBar` một dòng, `toolbarHeight` cố định, `AppBar` đặt `namesRoute` còn sheet thì không; tiêu điểm nút M3 là lớp phủ 10%, `InkWell.focusColor` đen 12%; `liveRegion` đọc ở mức lịch sự và có thể bị bỏ; lớp phủ modal có tên đọc và đóng được bằng TalkBack; TalkBack không gửi lệnh chạm tới node tắt; `ScaffoldMessenger` hiện từng snackbar một, snackbar có nút thì giữ; `dio` không đặt thời hạn mặc định.''',
 '''Accessibility, bổ sung mục Kiểm của Accessibility Floor: cỡ chữ mọi bậc 85–200% trên Android 13 (tuyến tính) và 14+ (phi tuyến); "Kích thước hiển thị" lớn nhất (khung có thể dưới 320dp, MB20); xoay ngang 14 màn ở 100% và 200%; TalkBack trên máy đặt ngôn ngữ hệ thống tiếng Anh (gắn `LocaleStringAttribute('vi')` nếu cần); Switch Access và bàn phím Bluetooth đi hết UJ-3 và UJ-9 nhánh 1; Voice Access gọi dòng Nhiệm vụ bằng chữ nhìn thấy; golden test 320dp × 200% cho `top-bar`, `mobile-action-bar`, `mobile-hazard-band`, `mobile-task-row`; `FilterChip` đang chọn khi nhấn nếu dùng lớp phủ M3 10% thì chữ `accent` chỉ còn 4.17.''',
 '''Accessibility, đã kiểm và đạt: 16 cặp màu spine tự nêu khớp; các cặp chưa ghi (chip trạng thái trên nền và khi nhấn, nút nguy hại khi nhấn, trạng thái lỗi) ≥ 4.78; ghi đè nút khóa (2.24 → 4.97), viền chip (1.27 → 3.57), lớp phủ nhấn (4.33 → 4.78), huy hiệu đỏ → `accent` đúng và cần; không chỉ bằng màu; vùng chạm 48dp, nút chụp 72dp; tách nút báo nguy hại khỏi thanh đáy; `modal` chỉ khi mất dữ liệu; dòng hệ quả ở Mobile-10; đăng nhập đạt 3.3.8; phiên 30 ngày; quyền giải thích trước hộp hỏi; tên kênh tiếng Việt; `Locale('vi')`; dải đỏ không nhấp nháy.''',
 '''An toàn, đã kiểm không thấy vấn đề: `WRONG_PLATFORM` ở lại Mobile-1; thu hồi đúng lúc Nhận hay gửi lý do từ chối (409, tải lại, sheet đóng); đổi Hạn chót khi Mobile-6 đang mở; push của Nhiệm vụ ngoài phạm vi (`mobile.err.not-found`, không lộ tồn tại); push trùng bỏ theo id; khởi động lại máy như tắt hẳn app (nháp còn, Story 8.2); Bỏ nháp kẹt có hộp xác nhận; bỏ ảnh có Hoàn tác; `UPLOAD_EXPIRED` tải lại từ tệp trên máy; Nhận và Từ chối không xếp hàng; Declined chưa xét không sang On Hold, trong Nhóm nguy hại Cán bộ phường chỉ chấp nhận được lý do (PRD §4.1, FR-53).''',
]

FILES = ['review-mobile-rubric.md', 'review-mobile-accessibility.md', 'review-mobile-safety.md']


# ---------- HTML ----------
def h_article(f):
    out = ['<article class="finding"><header>',
           f'<span class="badge badge-sev-{f["sev"]}">{f["sev"]}</span>',
           f'<h3 class="finding-title">{inline(f["title"])}</h3>',
           f'<span class="finding-location">{inline(f["loc"])}</span></header>']
    note = inline(f['note'])
    if f['merged']:
        note += f' <em>(Gộp vào {inline(f["merged"])})</em>'
    out.append(f'<div class="finding-note">{note}</div>')
    if f['src']:
        out.append(f'<div class="finding-note"><em>Nguồn: {inline(f["src"])}</em></div>')
    if f['fix'] and not f['merged']:
        out.append(f'<div class="finding-fix"><strong>Fix:</strong> {inline(f["fix"])}</div>')
    out.append('</article>')
    return ''.join(out)


tpl = open(TEMPLATE, encoding='utf-8').read()
style = tpl[tpl.index('<style>'):tpl.index('</style>')]
style += '''  .triage-note { background: var(--surface); border: 1px solid var(--border); border-left: 3px solid var(--sev-medium); border-radius: 8px; padding: 14px 20px; margin-bottom: 16px; font-size: 14px; }
  .triage-note p { margin: 0 0 8px; }
  .triage-note p:last-child { margin-bottom: 0; }
  code { font-family: ui-monospace, "SF Mono", Menlo, monospace; font-size: 0.9em; }
</style>'''

H = ['<!DOCTYPE html>\n<html lang="vi">\n<head>\n<meta charset="utf-8">\n<meta name="viewport" content="width=device-width, initial-scale=1">\n<title>UX Design Validation: WRMS Mobile</title>\n', style,
     '\n</head>\n<body>\n<div class="container">\n',
     '<header class="report-header"><div class="title"><h1>WRMS Mobile (app Flutter cho Cán bộ phòng ban) — UX Design Validation Report</h1>'
     f'<div class="subtitle">{REL}/ · tiểu mục Mobile của DESIGN.md và EXPERIENCE.md</div></div></header>\n',
     '<div class="triage-note"><p><strong>Ghi chú triage.</strong> Báo cáo ghi nguyên kết quả ba reviewer (rubric, Accessibility, An toàn và mất mạng), đã gộp trùng; chưa triage. Không có điểm tổng: verdict từng mục và số finding theo mức đã nói đủ.</p></div>\n',
     '<div class="synthesis">' + ''.join(f'<p>{inline(p)}</p>' for p in SYNTH) + '</div>\n',
     '<div class="dimension-summary">\n']
for name, verdict, _ in CATS:
    H.append(f'<div class="dim-card"><div class="dim-name">{html.escape(name)}</div><div class="dim-verdict" style="color: var(--verdict-{verdict})">{verdict}</div></div>\n')
H.append('</div>\n')

for name, verdict, judg in CATS:
    opn = ' open' if verdict in ('thin', 'broken') else ''
    arts = ''.join(h_article(f) for s, f in items if s == name)
    H.append(f'<section class="dimension"><details{opn}><summary><h2>{html.escape(name)}</h2><span class="verdict-pill verdict-{verdict}">{verdict}</span></summary>'
             f'<div class="dim-body"><div class="dim-judgment"><p>{inline(judg)}</p></div></div><div class="findings-list">{arts}</div></details></section>\n')

for label, title, pre, src in [(A11Y_LBL, 'Accessibility review', A11Y_PRE, FILES[1]),
                               (SAFE_LBL, 'An toàn và mất mạng (Safety review)', SAFE_PRE, FILES[2])]:
    arts = ''.join(h_article(f) for s, f in items if s == label)
    H.append(f'<section class="reviewer-section"><details><summary><h2>{title}</h2><span class="reviewer-source">{src}</span></summary>'
             '<div class="dim-body"><div class="dim-judgment">' + ''.join(f'<p>{inline(p)}</p>' for p in pre) +
             f'</div></div><div class="findings-list">{arts}</div></details></section>\n')

H.append('<div class="mechanical"><h3>Gộp trùng</h3><ul>' + ''.join(f'<li>{inline(x)}</li>' for x in DEDUP) + '</ul></div>\n')
H.append('<div class="mechanical"><h3>Mechanical notes</h3><ul>' + ''.join(f'<li>{inline(x)}</li>' for x in MECH) + '</ul></div>\n')
H.append('<footer class="report-footer"><div class="meta">' + ''.join(f'<span>{lbl}: {REL}/{fn}</span>' for lbl, fn in zip(['Rubric', 'Accessibility', 'An toàn'], FILES)) +
         f'<span>Generated: {TS}</span></div></footer>\n</div>\n</body>\n</html>\n')
open(os.path.join(W, 'validation-report-mobile.html'), 'w', encoding='utf-8').write(''.join(H))

# ---------- Markdown ----------
M = ['# Validation Report — WRMS Mobile (app Flutter cho Cán bộ phòng ban)\n',
     f'- **DESIGN.md:** `{REL}/DESIGN.md` (tiểu mục Mobile)',
     f'- **EXPERIENCE.md:** `{REL}/EXPERIENCE.md` (tiểu mục Mobile)',
     f'- **Run at:** {TS}\n',
     '> **Ghi chú triage.** Báo cáo ghi nguyên kết quả ba reviewer, đã gộp trùng; chưa triage. Không có điểm tổng.\n',
     '## Overall verdict']
M += [p + '\n' for p in SYNTH]
M.append('## Category verdicts')
M += [f'- {n} — {v}' for n, v, _ in CATS]
M.append('- Accessibility (lens thêm) — gốc 0 critical, 4 high, 13 medium, 10 low')
M.append('- An toàn và mất mạng (lens thêm) — gốc 2 critical, 8 high, 14 medium, 6 low\n')
M.append('## Findings by severity\n')
order = [c[0] for c in CATS] + [A11Y_LBL, SAFE_LBL]
for sev in SEVS:
    M.append(f'### {sev.capitalize()} ({count[sev]})')
    for sec in order:
        for s, f in primary:
            if s == sec and f['sev'] == sev:
                M.append(f'**[{s}]** — {f["title"]} (§ {f["loc"]})')
                M.append(f['note'])
                if f['src']:
                    M.append(f'Nguồn: {f["src"]}')
                M.append(f'Fix: {f["fix"]}\n')
    M.append('')
M.append('## Ghi chú gộp trùng')
M += [x for x in DEDUP]
M.append('')
M.append('## Lời dẫn của reviewer\n')
M.append('### Accessibility')
M += [p + '\n' for p in A11Y_PRE]
M.append('### An toàn và mất mạng')
M += [p + '\n' for p in SAFE_PRE]
M.append('## Mechanical notes')
M += [f'- {x}' for x in MECH]
M.append('\n## Reviewer files')
M += [f'- `{fn}`' for fn in FILES]
open(os.path.join(W, 'validation-report-mobile.md'), 'w', encoding='utf-8').write('\n'.join(M) + '\n')
print('ok', len(primary), count)
