"""Áp quyết định Update 27/11 vào mock Web (chạy một lần, có kiểm).

1. Landmark header → nav → main ở 3 mock cũ (dời <header> lên trước <aside>, lưới hai hàng).
2. Tên dòng web-list-row màu ink.
3. web.modal.session: nút Đăng nhập + liên kết Đăng xuất, không Hủy.
4. Thêm khung 10 "Sửa setting" (web.modal.setting) vào web-hop-thoai.html.
"""
import re
import sys
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8")
M = Path(__file__).resolve().parent.parent / "mockups"


def rd(n):
    return (M / n).read_text(encoding="utf-8")


def wr(n, s):
    (M / n).write_text(s, encoding="utf-8")


def add_css(s, css):
    i = s.index("</style>")
    return s[:i] + css + "\n" + s[i:]


# 1. landmark order
GRID = ("/* Update 27/11: DOM header → nav → main (Accessibility Floor); lưới hai hàng giữ nguyên hình */\n"
        ".shell{display:grid!important;grid-template-columns:240px minmax(0,1fr);grid-template-rows:auto 1fr;align-items:stretch}"
        ".shell>header{grid-column:2;grid-row:1}.shell>.sider{grid-column:1;grid-row:1/3;width:auto}.shell>.main{grid-column:2;grid-row:2}")
pat = re.compile(r'(<aside class="sider">.*?</aside>)(\s*<div class="main">)(\s*<header class="[a-z]+">.*?</header>)', re.S)
done1 = []
for n in ["web-hang-cho.html", "web-chi-tiet-nhom.html"]:
    s = rd(n)
    if "Update 27/11: DOM header" in s:
        print(n, "đã dời trước đó"); continue
    s, k = pat.subn(lambda m: m.group(3).strip() + m.group(1) + m.group(2), s)
    assert k > 0, (n, "không tìm thấy aside/main/header")
    assert 'class="shell"' in s, (n, "không có .shell")
    s = add_css(s, GRID)
    wr(n, s)
    print(n, "dời header:", k)

# Nghiệm thu: khung .vp > nav.sider + div.main > header.hdr; tên Cán bộ phường thống nhất "Trần Văn Minh"
n = "web-nghiem-thu.html"
s = rd(n)
if "Update 27/11: DOM header" not in s:
    pat2 = re.compile(r'(<nav class="sider".*?</nav>)(\s*<div class="main">)(\s*<header class="hdr">.*?</header>)', re.S)
    s, k = pat2.subn(lambda m: m.group(3).strip() + m.group(1) + m.group(2), s)
    assert k > 0, (n, "không tìm thấy nav/main/header")
    s = add_css(s, "/* Update 27/11: DOM header → nav → main (Accessibility Floor); lưới hai hàng giữ nguyên hình */\n"
                   ".vp{grid-template-rows:auto 1fr}.vp>header{grid-column:2;grid-row:1}.vp>.sider{grid-column:1;grid-row:1/3}.vp>.main{grid-column:2;grid-row:2}")
    s = s.replace("Phan Văn Minh", "Trần Văn Minh")
    wr(n, s)
    print(n, "dời header:", k)

# 2. row title ink
INK = "/* Update 27/11: tên dòng web-list-row màu ink (memlog) */\n.lr .tx b .lnk{color:var(--ink)}"
for n in ["web-can-xu-ly.html", "web-thong-bao.html", "web-ban-do.html", "web-hop-thoai.html"]:
    s = rd(n)
    if ".lr .tx b .lnk{color:var(--ink)}" not in s:
        s = add_css(s, INK)
        wr(n, s)
    print(n, "tên dòng ink")

# 3 + 4. hộp thoại
n = "web-hop-thoai.html"
s = rd(n)
old_acts = '<div class="acts"><button type="submit" class="btn pri">Đăng nhập</button></div>'
assert s.count(old_acts) == 1, "acts của hộp Đăng nhập lại"
s = s.replace(old_acts, '<div class="acts" style="justify-content:space-between;align-items:center">'
              '<a class="lnk" href="#">Đăng xuất</a><button type="submit" class="btn pri">Đăng nhập</button></div>')
s = s.replace('Không vẽ Hủy và nút đóng, vì Copy Deck chỉ ghi nút "Đăng nhập" (lệch quy tắc chung "mọi hộp có Hủy").',
              'Không Hủy, không nút đóng; liên kết "Đăng xuất" đầu hàng (quyết định 27/11, ngoại lệ duy nhất của quy tắc "mọi hộp có Hủy").')

i8 = s.index('<p class="cap">8')
i9 = s.index('<p class="cap">9')
f8 = s[i8:i9]
f10 = f8
f10 = re.sub(r'<p class="cap">8 · .*?</p>',
             '<p class="cap">10 · Sửa setting (web.modal.setting; Web-19), lỗi web.err.setting-range'
             '<span>Mở từ "Sửa…" trên dòng setting. Tên setting chỉ đọc; ô giá trị kèm đơn vị và khoảng cho phép; giá trị ngoài khoảng: lỗi 400 của backend dưới ô, hộp giữ dữ liệu. '
             'Với khóa nội dung đồng ý, ô là TextArea và có dòng hệ quả web.setting.consent-version ngay trên nút. Nút chính "Lưu setting".</span></p>', f10, count=1, flags=re.S)
f10 = f10.replace("<h1>Tài khoản</h1>", "<h1>Cài đặt</h1>")
f10 = f10.replace('<a class="mi sub on" href="#" aria-current="page"><span class="t">Tài khoản</span></a>',
                  '<a class="mi sub" href="#"><span class="t">Tài khoản</span></a>')
f10 = f10.replace('<a class="mi sub" href="#"><span class="t">Cài đặt</span></a>',
                  '<a class="mi sub on" href="#" aria-current="page"><span class="t">Cài đặt</span></a>')
f10 = f10.replace("main38", "main40")
m = re.search(r'<form class="modal".*?</form>', f10, re.S)
assert m, "form khung 8"
x = re.search(r'<button type="button" class="x".*?</button>', m.group(0), re.S).group(0)
form = ('<form class="modal" style="top:96px" role="dialog" aria-modal="true" aria-labelledby="mt40">'
        '<div class="mh"><h2 id="mt40">Sửa setting</h2>' + x + '</div>'
        '<div class="field"><label>Tên</label><p>Hạn chót khi Mức cuối là Cao</p></div>'
        '<div class="field"><label id="in40l">Giá trị (ngày làm việc)</label>'
        '<div class="inp focus err" role="textbox" aria-labelledby="in40l" aria-invalid="true" aria-describedby="in40h in40e"><span>0<span class="caret"></span></span></div>'
        '<p class="meta" id="in40h">Khoảng cho phép: 1 đến 10 ngày làm việc.</p>'
        '<p class="ferr" id="in40e"><span>Giá trị phải từ 1 đến 10.</span></p></div>'
        '<p class="meta">Sửa gần nhất 12/11/2026 · 09:20 · Trần Thị Hà</p>'
        '<div class="acts"><button type="button" class="btn">Hủy</button><button type="submit" class="btn pri">Lưu setting</button></div></form>')
f10 = f10[:m.start()] + form + f10[m.end():]
f10 = re.sub(r'id="(mt|in)3\d', lambda mm: mm.group(0), f10)
# chèn khung 10 sau khung 9: trước thẻ đóng .page
end = s.rindex("</body>")
close = s.rindex("</div>", 0, end)
s = s[:close] + f10 + s[close:]
s = s.replace('.lr .tx b .lnk{color:var(--ink)}', '.lr .tx b .lnk{color:var(--ink)}')
wr(n, s)
print(n, "hộp hết phiên + khung 10; số .frame:", s.count('class="frame'))
