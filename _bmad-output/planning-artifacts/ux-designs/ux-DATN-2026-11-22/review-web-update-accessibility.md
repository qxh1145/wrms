# Accessibility Review — WRMS Web, Update 27/11

**Lens 3 (Accessibility), chỉ đọc.** Ngày: 2026-11-27.

**Phạm vi.** 14 mock `mockups/web-*.html` (trừ `web-density-options.html`), 39 khung; các phần spine đổi ngày 27/11 (10 dòng cuối `.memlog.md`): `EXPERIENCE.md` § Accessibility Floor ### Web, `web-modal` (ngoại lệ `web.modal.session`), IA Web-19/Web-20, Copy Deck Web (`web.sr.*`, `web.modal.session`, `web.modal.setting`, `web.err.setting-range`, bảng "Chuỗi lấy từ mock 27/11"); `DESIGN.md` frontmatter `colors`, `web-list-row.titleColor`, `web-modal`. Bản trước update: `.working/before-update-2026-11-27/`.

**Bỏ qua.** Các finding đã có trong `review-web-accessibility.md` (C1, H1–H8, M1–M12, L1–L11) không nhắc lại. Không có chỗ nào update 27/11 làm chúng nặng hơn. Ngược lại, update đã sửa hai điểm: hộp hết phiên giờ có lối ra (Đăng xuất), và tên dòng `web-list-row` màu `ink` nâng tương phản từ 5.27 lên 16.23 trên `surface-base`.

**Chuẩn.** WCAG 2.2 AA: 1.3.1, 1.4.1, 1.4.3, 1.4.11, 2.1.1, 2.2.1, 2.4.1, 2.4.3, 2.4.6, 2.5.3, 2.5.8, 3.3.1, 3.3.2, 4.1.2, 4.1.3. Sàn của spine: `EXPERIENCE.md` § Accessibility Floor ### Web.

**Cách làm.**
- **Kiểm DOM.** Python Playwright chạy Chrome, viewport 1420×900. Mỗi khung là phần tử ngay sau `p.cap`. Script đọc: thứ tự landmark, liên kết bỏ qua, `nav aria-label`, `aria-current`, `th scope`, `aria-sort`, `nav` phân trang, `role="checkbox"`/`aria-checked`, `role="dialog"`/`aria-modal`/tên hộp, `aria-invalid` và id mà `aria-describedby` trỏ tới, id trùng, vùng bấm (`getBoundingClientRect`, phép thử vòng tròn 24px của 2.5.8).
- **Tương phản.** Tính theo công thức WCAG 2.x, từ hex token và từ màu đã render: mọi nút chữ so với nền thật của nó, viền điều khiển so với nền bao.
- **Hành vi động** (tiêu điểm, vùng live) chỉ xét theo câu chữ của spine.
- Script và ảnh chụp nằm ở scratchpad, không nằm trong WS.

## Verdict

Mock Web 27/11 đạt phần lớn sàn tĩnh, nhưng còn **một lỗi high và năm lỗi medium**:

- **Đã đạt:**
  - Thứ tự landmark dải → `header` → `nav` → `main` đúng ở cả 39 khung.
  - `nav aria-label="Menu chính"` và `aria-current="page"` đúng.
  - Bảng có `th scope` đủ. Phân trang nằm trong `nav "Phân trang"`, trang hiện tại có `aria-current`.
  - Chip là `checkbox`, nhãn đọc khớp `web.sr.chip`.
  - 9/9 hộp có `role="dialog"`, `aria-modal="true"`, tên lấy từ tiêu đề.
  - 3/3 ô lỗi có `aria-invalid` và `aria-describedby` trỏ tới id có thật.
  - Không có nút chữ nào dưới ngưỡng tương phản.
- **Lỗi high (H1):** nút mở menu tài khoản là `div`/`span` ở 13/14 mock. Lối duy nhất tới Hồ sơ và Đăng xuất vì thế không dùng được bằng bàn phím nếu FE dựng theo mock.
- **Năm lỗi medium:**
  - Hộp hết phiên: liên kết Đăng xuất cao 23px, và `DESIGN.md` chưa ghi ngoại lệ.
  - Hộp hết phiên: hành vi của Đăng xuất và tiêu điểm chưa chốt.
  - Trạng thái sắp cột chỉ phân biệt bằng màu.
  - Ba mock cũ được sửa landmark nhưng vẫn chưa có liên kết bỏ qua.
  - Web-20 chưa có quy tắc tiêu điểm và câu đọc sau khi "Mở lại dữ liệu đang ẩn".

## Kết quả theo kiểm tra

### Ma trận theo mock

✓ đạt · ✗ trượt · ~ đạt một phần, xem finding · — không áp dụng

| Mock (số khung) | Landmark (dải→header→nav→main) | Liên kết bỏ qua | `nav` "Menu chính" + `aria-current` | Bảng: `scope` / `aria-sort` / phân trang | Chip `checkbox` | Hộp thoại | `aria-invalid` + `describedby` | Tương phản | Vùng bấm |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| web-ban-do (1) | ✓ | ✓ | ✓ | — | ✓ (4, có dấu tích) | — | — | ✓ | ~ (L4: nút phóng to bản đồ là `span`) |
| web-can-xu-ly (2) | ✓ | ✓ | ✓ | — | — | — | — | ✓ | ✓ |
| web-chi-tiet-nhom (2) | ✓ (đã sửa 27/11) | ✗ M4 | ✓ | — | — | — | — | ✓ | ~ (L4) |
| web-dang-nhap-ho-so (4) | ✓ (Web-1/2 chỉ có `main`) | ✓ Web-3; Web-1/2 không cần | ✓ (Hồ sơ không có trong menu) | — | — | — | ✓ Web-2 (`in10e`) | ✓ | ✓ |
| web-hang-cho (2) | ✓ (đã sửa 27/11; khung B có dải) | ✗ M4 | ✓ | — | — | — | — | ✓ | ✓ |
| web-hop-thoai (10) | ✓ | ✓ (khung 7 trùng id, L6) | ✓ | — | — | ✓ 9/9 hộp; ~ M1, M2, L7 | ✓ 3/3 (`in17e`, `in35e`, `in40h in40e`) | ✓ | ~ (M1 Đăng xuất 23px; L4 radio) |
| web-nghiem-thu (2) | ✓ (đã sửa 27/11) | ✗ M4 | ✓ | — | — | ✓ (B) | — | ✓ | ✓ |
| web-nhiem-vu (2) | ✓ | ✓ | ✓ | ✓ / ✓ / ✓; ~ M3 | ✓ (4 + 3) | — | — | ✓ | ~ (L3) |
| web-nhom-cua-toi (1) | ✓ | ✓ | ✓ | ✓ / ✓ / ✓; ✗ M3 | — | — | — | ✓ | ~ (L3) |
| web-nhom-nguy-hai (1) | ✓ (có dải) | ✓ (sau dải) | ✓ | ✓ / ✗ M3 (không cột nào sắp) / ✓ | ✓ (2) | — | — | ✓ | ~ (L3) |
| web-quan-tri (8) | ✓ | ✓ | ✓ (~ L10 mục cha) | ✓ / ✓ / ✓ (Tài khoản, Dữ liệu ẩn) | — | — | — | ✓ | ~ (L3; L4 radio Web-21) |
| web-tat-ca-nhom (2) | ✓ | ✓ | ✓ | ✓ / ✓ / ✓; ✗ M3 | ✓ (ô "Có Ảnh bị gắn cờ") | — | — | ✓ | ~ (L3) |
| web-thong-bao (2) | ✓ | ✓ | ✓ (Web-12 không có trong menu) | — / — / ✓ | — | — | — | ✓ | ✓ |
| web-tong-quan (1) | ✓ | ✓ | ✓ | ✓ bảng số liệu / — / — | — | — | — | ✓ | ✓ |

Ở cả 14 mock: `lang="vi"`; khung có dải đỏ thì dải là `region` "Cảnh báo đỏ" và liên kết Xem có nhãn theo `web.sr.band-link`. `aside.sider` bọc `nav` ở 13/14 mock (L5). Nút menu tài khoản không bấm được ở 13/14 mock (H1).

### Nhãn đọc so với Copy Deck

Khớp `web.sr.*`:

- Từ Accessibility Floor và Component Patterns: `web.sr.skip`, `web.sr.nav`, `web.sr.band`, `web.sr.band-link`, `web.sr.badge`, `web.sr.bell`, `web.sr.split-list`, `web.sr.action-panel`, `web.sr.photo`, `web.sr.sort`, `web.sr.pagination`.
- Theo màn: `web.sr.chip` (Nhiệm vụ, Nhóm nguy hại, Bản đồ), `web.sr.map`, `web.sr.stat`, `web.sr.chart`, `web.sr.compare`, `web.sr.routing-cell`, `web.sr.menu-collapse` (chỉ Nghiệm thu vẽ nút này).

Nhãn chữ bắt đầu bằng chữ nhìn thấy (2.5.3) ở chip, ô số liệu, liên kết Xem của dải. Nhãn có trong mock nhưng chưa có id: xem L8.

### Tương phản (tính lại từ hex token)

| Cặp | Tỷ lệ | Kết quả |
| --- | --- | --- |
| `ink-secondary` (meta) / `surface-base` | 6.29 | Đạt |
| `ink-secondary` / `surface-card` | 6.44 | Đạt |
| `ink-secondary` / `surface-selected` | 5.70 | Đạt |
| `ink-secondary` / `warning-surface` | 6.07 | Đạt |
| `ink-secondary` / `status-completed-surface` | 5.55 | Đạt |
| `ink` (tên dòng `web-list-row`, quyết định 27/11) / `surface-base`; / `surface-selected` | 16.23; 14.73 | Đạt (trước là `accent` 5.27; 4.78) |
| `accent` / `surface-selected` (menu, chip đang chọn) | 4.78 | Đạt |
| `status-in-progress` / `surface-selected` | 5.06 | Đạt |
| `border-input` / `surface-selected`; / `surface-card`; / `surface-base` | 3.24; 3.66; 3.57 | Đạt 1.4.11 |
| **`accent` / `ink-secondary`** (mũi tên sắp: cột đang sắp so với cột không sắp) | **1.19** | **Trượt 1.4.1** nếu màu là dấu hiệu duy nhất (M3) |

**Quét màu đã render** (mọi nút chữ trong 39 khung, với nền thật của nó): **0** cặp dưới 4.5:1 (3:1 với chữ lớn). Quét viền điều khiển (ô nhập, ô chọn, radio, chip): mọi viền từ 3:1 trở lên.

### Vùng bấm (đo bằng render)

- **Đạt 2.5.8:**
  - Nút, ô nhập, mục menu: 44px.
  - Chip lọc, "Sửa…", ô chọn của bảng phân luồng: 36px, cách nhau ≥ 8px.
  - Nút "Hiện mật khẩu": 44×42.
- **Dưới 24px nhưng qua phép thử khoảng cách** (đạt 2.5.8, nhưng trái câu "ít nhất 24 × 24px ở mọi chỗ" của spine):
  - Nút sắp trong `th`: cao 17px.
  - Liên kết tên trong dòng: 21–23px, nhưng cả dòng ≥ 56px bấm được.
  - **Đăng xuất** trong `web.modal.session`: 72×23 (M1).
- **Trượt phép thử khoảng cách:** radio `span` 20×20 của hộp Tiếp nhận và chuyển (L4). Khi dựng bằng `Radio` của Ant Design trong nhãn cả dòng thì hết lỗi.

## Findings

### High

- **[high] H1. Nút mở menu tài khoản không phải điều khiển, ở 13/14 mock.**
  - *WCAG:* 2.1.1 Keyboard, 4.1.2 Name, Role, Value.
  - *Vị trí:*
    - Mock: `<div class="acct">` ở 12 mock (`web-ban-do`, `web-can-xu-ly`, `web-dang-nhap-ho-so` khung D, `web-hang-cho`, `web-hop-thoai` cả 10 khung, `web-nhiem-vu`, `web-nhom-cua-toi`, `web-nhom-nguy-hai`, `web-quan-tri` cả 8 khung, `web-tat-ca-nhom`, `web-thong-bao`, `web-tong-quan`); `<span class="acct">` ở `web-chi-tiet-nhom`. Chỉ `web-nghiem-thu` dùng `<button class="acct">`.
    - Spine: `EXPERIENCE.md` § Component Patterns Web, dòng `web-header` ("menu tài khoản (`web.account`)"), chưa nêu vai trò.
  - *Hỏng:*
    - Menu tài khoản là lối duy nhất tới Hồ sơ (Web-3: đổi mật khẩu, âm báo) và Đăng xuất (`web.account`).
    - Trong mock, nút mở menu là `div`/`span` có mũi tên xuống, không có `tabindex`, `role`, `aria-haspopup` hay `aria-expanded`.
    - Memlog 27/11 nói mock HTML là để "FE dựng được ngay". Dựng y theo mock thì người dùng bàn phím và trình đọc màn hình không mở được menu, nên không đăng xuất được trên máy dùng chung ở phường.
  - *Fix:*
    - Spine: thêm vào dòng `web-header` câu "Menu tài khoản mở bằng `button` có `aria-haspopup="menu"` và `aria-expanded`; tên đọc gồm họ tên và vai trò; các mục Hồ sơ, Đăng xuất là liên kết hoặc nút trong danh sách, Esc đóng và trả tiêu điểm về nút" (Ant Design `Dropdown` với `trigger={['click']}`).
    - Mock: đổi 13 chỗ thành `<button type="button" class="acct" aria-haspopup="menu" aria-expanded="false">`.

### Medium

- **[medium] M1. Đăng xuất của `web.modal.session` là liên kết chữ cao 23px; `DESIGN.md` chưa ghi ngoại lệ.**
  - *WCAG:* 2.5.8 (đạt nhờ khoảng cách ở 1366px); sàn spine "trên điện thoại mọi điều khiển từ `{spacing.tap-min}`"; 2.5.5 (AAA, tham khảo).
  - *Vị trí:*
    - Mock: `web-hop-thoai.html` khung 7, `<a class="lnk" href="#">Đăng xuất</a>`, đo được 72×23.
    - Spine: `DESIGN.md` frontmatter `web-modal.note` ("Hủy đầu hàng, nút chính cuối hàng; dưới 768px xếp dọc…") và § Components Web "Hộp thoại"; `EXPERIENCE.md` `web-modal` (ngoại lệ 27/11).
  - *Hỏng:*
    - Đăng xuất là **lối ra duy nhất** của hộp không có Hủy, Esc hay nút đóng, nhưng lại là điều khiển nhỏ nhất trong hộp.
    - `DESIGN.md` vẫn chỉ tả hàng nút có Hủy và chưa nói liên kết đầu hàng cao bao nhiêu, có xếp dọc dưới 768px không, có gạch chân không.
    - Liên kết `accent` không gạch chân nằm trong hàng nút (L1 của review cũ áp ở đây).
    - FE sẽ dựng theo mock: liên kết 23px, trên điện thoại vẫn đứng ngang.
  - *Fix:* thêm vào `DESIGN.md` `web-modal` một dòng ngoại lệ: "`web.modal.session`: đầu hàng là Đăng xuất kiểu nút chữ (`Button type="link"`), cao `{spacing.web-control-height}`, gạch chân; dưới 768px xếp dọc như mọi nút, Đăng nhập dưới cùng". Sửa mock khung 7 cho khớp.

- **[medium] M2. Hộp hết phiên: Đăng xuất bỏ nháp không hỏi; đích tiêu điểm của spine và mock lệch nhau; thân hộp không gắn với hộp.**
  - *WCAG:* 2.4.3 Focus Order; 1.3.1; 3.3.4 (tham khảo: tránh mất dữ liệu); 4.1.3.
  - *Vị trí:*
    - Spine: `EXPERIENCE.md` `web-modal` (Ngoại lệ duy nhất; Đọc: "tiêu điểm vào ô nhập đầu tiên"); State Patterns Web, dòng "Hết phiên"; Interaction Primitives, Nháp; Accessibility Floor, Vùng live ("hết phiên → `role="alert"`"); Copy Deck `web.modal.session`, `web.err.session`.
    - Mock: `web-hop-thoai.html` khung 7 (chú thích và DOM).
  - *Hỏng:*
    - (a) Thân hộp `web.err.session` hứa "trang đang mở được giữ". Bấm Đăng xuất thì nháp trong `sessionStorage` (Nháp) và chữ đang gõ của hộp bên dưới (khung 7 có sẵn đoạn Yêu cầu bổ sung) mất mà không hỏi. Mobile thì có `mobile.modal.logout-draft`, Web không có câu nào. Spine cũng chưa nói Đăng xuất đưa về đâu (Web-1?) và tiêu điểm tới đâu.
    - (b) Spine nói tiêu điểm vào "ô nhập đầu tiên", tức ô tên đăng nhập đã điền sẵn. Chú thích mock nói "tiêu điểm vào ô mật khẩu". FE không biết theo bên nào.
    - (c) Hộp chỉ có `aria-labelledby` ("Đăng nhập lại"). Câu giải thích lý do không gắn `aria-describedby`; nó chỉ được đọc nếu vùng `role="alert"` gốc cũng đọc `web.err.session`. Nếu làm cả hai thì câu bị đọc hai lần. Spine chưa chọn một cách.
    - (d) Chú thích khung 7 vẫn ghi "Copy Deck chỉ ghi nút 'Đăng nhập': không vẽ Hủy và nút đóng (xem báo cáo)", đã cũ so với quyết định 27/11.
  - *Fix:*
    - Spine `web-modal`, Ngoại lệ: "Mở thì tiêu điểm vào ô mật khẩu (ô tên đăng nhập đã điền sẵn); thân hộp gắn `aria-describedby`; vùng `alert` gốc không đọc thêm `web.err.session`. Đăng xuất: còn nháp thì hỏi bằng một câu trong chính hộp (không mở hộp thứ ba), không còn nháp thì về Web-1, tiêu điểm tới `h1`."
    - Sửa chú thích mock khung 7.

- **[medium] M3. Cột đang sắp chỉ phân biệt bằng màu mũi tên; Nhóm nguy hại không có cột nào đang sắp.**
  - *WCAG:* 1.4.1 Use of Color, 1.3.1.
  - *Vị trí:*
    - Mock: `web-nhom-cua-toi.html` (cột Thời điểm tiếp nhận, `aria-sort="descending"`), `web-tat-ca-nhom.html` khung A và B (Thời điểm gửi, `descending`). CSS `.t .sortb svg{color:var(--ink2)}` / `.t th[aria-sort] .sortb svg{color:var(--accent)}`. Cột không sắp và cột sắp giảm dần dùng cùng icon `#i-down`.
    - Mock: `web-nhom-nguy-hai.html` có 5 nút sắp nhưng không `th` nào mang `aria-sort`.
    - Spine: `DESIGN.md` § Components Web ("icon nội bộ … mũi tên sắp cột giữ hình mặc định `[ASSUMPTION]`, màu theo `colorIcon`"); `EXPERIENCE.md` `web-table`.
  - *Hỏng:*
    - `accent` so với `ink-secondary` chỉ 1.19:1. Người nhìn kém màu không thấy bảng đang sắp theo cột nào, mà đây chính là các bảng chị Hà và anh Minh dùng hằng ngày.
    - Mũi tên xuống trên mọi cột chưa sắp lại trông như "đang giảm dần". Với cột sắp tăng dần (`#i-up`) thì hình còn khác.
    - Mũi tên mặc định của Ant Design (hai tam giác, cái đang bật tô màu) cũng chỉ khác nhau bằng màu.
    - Nhóm nguy hại không cho FE biết thứ tự mặc định của bảng.
  - *Fix:*
    - `DESIGN.md` `web-table`: "Cột chưa sắp không có icon hoặc có icon hai chiều trung tính; cột đang sắp có icon một chiều (lên/xuống) **và** tiêu đề cột đậm `ink`."
    - Mock: thêm cách phân biệt không dựa vào màu.
    - Nhóm nguy hại: chốt cột sắp mặc định (ví dụ Gắn Cờ lúc, giảm dần) và đặt `aria-sort` cho cột đó.

- **[medium] M4. Ba mock cũ được sửa thứ tự landmark ngày 27/11 nhưng vẫn không có liên kết bỏ qua và đích `main`.**
  - *WCAG:* 2.4.1 Bypass Blocks.
  - *Vị trí:* `web-hang-cho.html` (khung A, B), `web-chi-tiet-nhom.html` (A, B), `web-nghiem-thu.html` (A, B). Spine: Accessibility Floor ### Web, Landmark và liên kết bỏ qua (`web.sr.skip`).
  - *Hỏng:*
    - 11 mock mới có `<a class="sr" href="#mainN">Tới nội dung chính</a>`. Ba mock cũ (Hàng chờ ở đỉnh UJ-2, Chi tiết Nhóm, Nghiệm thu ở đỉnh UJ-5) không có liên kết này, và `main` không có `id`.
    - Patch 27/11 đã dời `header` lên trước `nav` nhưng không thêm liên kết bỏ qua. Vì vậy ba màn hay dùng nhất là chỗ duy nhất FE không có mẫu để chép.
  - *Fix:* thêm `<a class="sr" href="#mainX">Tới nội dung chính</a>` ngay sau dải (khung có dải) hoặc đầu khung, và `id` cho `main` ở 6 khung. Thêm `:focus-visible` cho phần tử tự dựng như 11 mock mới (ba mock này chưa có quy tắc nào).

- **[medium] M5. Web-20 "Mở lại dữ liệu đang ẩn": chưa có quy tắc tiêu điểm, câu đọc và dòng báo "chỉ để xem".**
  - *WCAG:* 2.4.3 Focus Order, 4.1.3 Status Messages, 3.3.2 (tham khảo: báo trước hệ quả).
  - *Vị trí:* `EXPERIENCE.md` IA Web, dòng Web-20 (quyết định 27/11); Copy Deck `web.btn.reveal`, `web.hidden.note`; mock `web-quan-tri.html` khung 6b.
  - *Hỏng:*
    - Bấm nút thì khung nét đứt (gồm cả nút) được thay bằng ảnh, mô tả và vị trí. Spine không nói tiêu điểm đi đâu khi nút biến mất (rơi về `body`), cũng không nói có câu `role="status"` nào.
    - Ảnh hiện ra chưa có quy tắc `alt` (`web.sr.photo` chỉ nói khung chi tiết Hàng chờ và Chi tiết Nhóm).
    - Ba điều Admin cần biết **trước** khi bấm chưa có chữ nào trên màn hay trong Copy Deck: mỗi lần mở được ghi lịch sử, tải lại trang thì ẩn lại, lịch xóa 90 ngày không đổi. `web.hidden.note` chỉ nói "đang ẩn".
  - *Fix:*
    - Spine: "Sau khi mở, tiêu điểm tới tiêu đề `h2` của phần vừa hiện; vùng `status` đọc câu `web.msg.revealed` (ví dụ 'Đã mở dữ liệu ẩn để xem. Tải lại trang thì dữ liệu ẩn lại.'); ảnh có `alt` theo `web.sr.photo`."
    - Thêm vào `web.hidden.note` một câu về ghi lịch sử và lịch xóa không đổi.

### Low

- **[low] L1. `web.modal.setting`: câu lỗi không đứng ngay dưới ô; thứ tự `describedby`; dòng hệ quả không gắn với nút.**
  - *WCAG:* 3.3.1, 1.3.1.
  - *Vị trí:* `web-hop-thoai.html` khung 10; `EXPERIENCE.md` Accessibility Floor (Lỗi biểu mẫu: "câu lỗi … ngay dưới ô"); Copy Deck `web.modal.setting`, `web.setting.consent-version`.
  - *Hỏng:*
    - Dòng "Khoảng cho phép" (`in40h`) đứng giữa ô và câu lỗi (`in40e`). `aria-describedby="in40h in40e"` đọc khoảng cho phép trước lỗi.
    - "Tên" là `<label>` không gắn với điều khiển nào.
    - Khóa nội dung đồng ý: dòng `web.setting.consent-version` "ngay trên nút" nhưng chưa nói phải gắn `aria-describedby` với "Lưu setting", trong khi `web-compare` có gắn dòng hệ quả của nó.
  - *Fix:* câu lỗi ngay dưới ô, `aria-describedby="in40e in40h"`. "Tên" dùng `dt`/`dd` hoặc chữ thường. Ghi vào Copy Deck: `web.setting.consent-version` gắn `aria-describedby` với nút Lưu setting.

- **[low] L2. Mọi nút "Sửa…" ở Web-19 (và Web-15) cùng một tên đọc.**
  - *WCAG:* 2.4.6 Headings and Labels; 2.5.3 khi thêm nhãn.
  - *Vị trí:* `web-quan-tri.html` khung 5 (Cài đặt, nhiều nút `btn sm` "Sửa…") và khung 1; Copy Deck chưa có `web.sr.*` cho nút này.
  - *Hỏng:* đi bằng Tab hoặc xem danh sách nút của trình đọc màn hình thì chỉ nghe "Sửa…" lặp lại. Ngữ cảnh chỉ có khi duyệt theo ô bảng.
  - *Fix:* thêm `web.sr.row-edit` dạng "Sửa… {tên setting}" (bắt đầu bằng chữ nhìn thấy). Đặt tên hộp thành "Sửa setting: {tên}", hoặc gắn tên setting bằng `aria-describedby`.

- **[low] L3. Nút sắp trong tiêu đề cột cao 17px.**
  - *WCAG:* 2.5.8 đạt nhờ khoảng cách; trái câu "ít nhất 24 × 24px ở mọi chỗ" của sàn spine.
  - *Vị trí:* `.sortb` ở `web-nhiem-vu`, `web-nhom-cua-toi`, `web-nhom-nguy-hai`, `web-tat-ca-nhom`, `web-quan-tri` (Tài khoản, Đơn vị, Dữ liệu ẩn); đo 17px, tiêu đề hai dòng 34px.
  - *Fix:* nút sắp phủ cả chiều cao ô `th` (ít nhất 36px), hoặc đổi câu sàn thành "24 × 24px, hoặc đạt ngoại lệ khoảng cách của 2.5.8".

- **[low] L4. Điều khiển ARIA tự dựng trong mock không nhận tiêu điểm hoặc không có tên.**
  - *WCAG:* 4.1.2, 2.1.1.
  - *Vị trí:*
    - Radio `span role="radio"` 20×20 không tên, không `tabindex`, đặt trong `<label>` (nhãn không đặt tên được cho phần tử không phải điều khiển gốc): hộp Tiếp nhận và chuyển (`web-hop-thoai` khung 1), Xuất số liệu (`web-quan-tri` khung 7).
    - `span role="button"` không `tabindex`: Phóng to/Thu nhỏ ở `web-ban-do`, `web-chi-tiet-nhom`; chuông ở `web-chi-tiet-nhom`.
    - `span role="checkbox"` không `tabindex`: ô chọn Đơn vị ở `web-chi-tiet-nhom` B.
  - *Fix:* mock dùng `input type="radio"`, `input type="checkbox"`, `button` gốc như `web-routing-table` Đọc đã yêu cầu. Ghi vào chú thích style của mock: FE dùng `Radio`/`Checkbox` của Ant Design, không chép `span`.

- **[low] L5. `aside.sider` thêm một landmark `complementary` không tên quanh `nav`.**
  - *WCAG:* 1.3.1.
  - *Vị trí:* 13/14 mock (mọi mock trừ `web-nghiem-thu`); spine Accessibility Floor chỉ liệt kê `region`, `header`, `nav`, `main`.
  - *Fix:* Sider là `div` (hoặc chính là `nav`). Không dùng `aside` ở cấp trên cùng.

- **[low] L6. Id trùng trong một file mock.**
  - *WCAG:* 1.3.1, 4.1.2 (tham chiếu ARIA trỏ sai phần tử).
  - *Vị trí:* `web-hop-thoai.html` khung 7 dùng lại `main30`, `mt29`, `in28l` của khung 6, nên liên kết bỏ qua của khung 7 nhảy về khung 6 và tên hộp bên dưới lấy từ khung 6. `web-dang-nhap-ho-so.html` có `id="lgt"` ở khung A và B.
  - *Fix:* đổi id ở khung 7 và khung B. FE không được chép id cứng.

- **[low] L7. Trang dưới hộp thoại không đặt `inert` nhất quán.**
  - *WCAG:* 2.4.3, 1.3.1.
  - *Vị trí:*
    - `web-hop-thoai.html` khung 1–7, 10: `header`, `nav`, `main` dưới hộp vẫn tương tác được. Khung 7 chỉ đặt `inert` cho hộp Yêu cầu bổ sung.
    - `web-nghiem-thu.html` B: `main` và chân đặt `aria-hidden="true"`.
    - Spine `web-modal` Đọc chỉ nói `aria-modal` và "tiêu điểm không ra khỏi hộp".
  - *Fix:* thêm vào spine: "Khi hộp mở, phần tử anh em của lớp hộp đặt `inert` (dải đỏ vẫn đọc được qua vùng `alert` gốc)". Hai mock theo một cách.

- **[low] L8. Nhãn đọc trong mock chưa có id trong Copy Deck.**
  - *WCAG:* 4.1.2 (đúng nhãn khi dựng).
  - *Vị trí:*
    - "Trang trước"/"Trang sau" (6 mock có phân trang).
    - "Hiện mật khẩu" trên Web (chỉ có `mobile.sr.password-toggle`).
    - "Bản đồ nhỏ, 1 ghim; địa chỉ ghi bên dưới" (`web-hang-cho`, `web-chi-tiet-nhom`).
    - Tên nhóm radio "Cán bộ phường phụ trách" (`web-hop-thoai` khung 1).
  - *Fix:* thêm vào bảng "Chuỗi lấy từ mock 27/11": `web.sr.page-prev`/`web.sr.page-next` (hoặc ghi rõ là lấy theo `locale` vi của Ant Design), `web.sr.password-toggle`, `web.sr.minimap`, `web.sr.officer-group`.

- **[low] L9. Không bấm được "Tiếp tục làm việc" khi đang mở một `web-modal`.**
  - *WCAG:* 2.2.1 Timing Adjustable.
  - Không do update 27/11 gây ra, và chưa có trong review cũ.
  - *Vị trí:* `EXPERIENCE.md` State Patterns Web, "Sắp hết phiên" (`inline-message` `web.session.warn` đầu vùng chính).
  - *Hỏng:* khi người dùng đang gõ trong hộp (`aria-modal`, tiêu điểm khóa trong hộp), khối báo và nút `web.btn.session-continue` nằm ở trang bên dưới nên không với tới được. Vùng `status` vẫn đọc câu báo, nhưng không có thao tác đơn giản nào để gia hạn.
  - *Fix:* khi đang mở hộp thì gõ phím hoặc nhập trong hộp tính là hoạt động và tự gia hạn; hoặc hiện `web.session.warn` kèm nút ngay trong hộp đang mở.

- **[low] L10. Mục cha "Quản trị" là liên kết `href="#"` mang `aria-expanded`.**
  - *WCAG:* 4.1.2.
  - *Vị trí:* `web-quan-tri.html` (8 khung), `web-hop-thoai.html` khung 8, 10; `EXPERIENCE.md` `web-menu` ("chỉ Quản trị có cấp hai, gập mở").
  - *Hỏng:* liên kết vừa dẫn trang vừa báo trạng thái gập mở. Trình đọc màn hình đọc "liên kết, đang mở", nhưng Enter đi theo `href`, không gập menu.
  - *Fix:* mục cha là `button aria-expanded`, các mục con là liên kết. Ghi vào `web-menu`.

## Số lượng

| Mức | Số |
| --- | --- |
| critical | 0 |
| high | 1 (H1) |
| medium | 5 (M1–M5) |
| low | 10 (L1–L10) |
| **Tổng** | **16** |

So với review cũ: không có finding cũ nào nặng hơn sau update 27/11. Hộp hết phiên trước update không có lối ra nào ngoài đăng nhập; nay đã có Đăng xuất. Tên dòng `web-list-row` màu `ink` tăng tương phản.

## Ghi chú phương pháp

- **Không kiểm được trên mock tĩnh:** hành vi tiêu điểm thật, vùng live, `forced-colors`, zoom 200% và reflow 320px, giãn chữ 1.4.12, trình đọc màn hình thật. Các mục này đã có trong "Cần kiểm khi dựng" của review cũ.
- **Script** (Playwright, Chrome 1420×900): `audit.js`/`audit.py` (DOM, ARIA, vùng bấm), `contrast.py` (token và màu render), `nontext.py` (viền điều khiển), `rowtitle.py` (màu tên dòng, ảnh chụp). Tất cả ở thư mục scratchpad `lens3`, ngoài WS.
