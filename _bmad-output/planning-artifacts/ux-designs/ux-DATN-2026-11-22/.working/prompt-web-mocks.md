# Prompt: dựng mock HTML cho các màn Web còn thiếu của WRMS

> Copy toàn bộ phần dưới đường kẻ cho agent mới. Agent đó không cần biết gì trước.

---

## Nhiệm vụ

Dựng **mock HTML tĩnh** cho mọi màn Web của WRMS chưa có hình, để đội FE dựng giao diện theo. Mock phải bám đúng đặc tả UX đã duyệt (hai file "spine"), cùng phong cách với 3 mock HTML đã có. Không dùng Figma.

WRMS là hệ thống tiếp nhận phản ánh môi trường của phường Hòa Xuân. Bề mặt Web dành cho 3 vai trò: **Admin**, **Cán bộ phường** (gồm Cán bộ phụ trách) và **Lãnh đạo** (chỉ xem). Dựng trên Ant Design 6, theme theo token riêng, mật độ "B · Thoáng" (chữ 16px, nút và ô cao 44px, bo 12px).

## Thư mục làm việc

`D:\02_Study\FPT_University\DATN\_bmad-output\planning-artifacts\ux-designs\ux-DATN-2026-11-22\` (gọi tắt là `WS/`)

| File | Vai trò | Đọc thế nào |
| --- | --- | --- |
| `WS/EXPERIENCE.md` | Spine hành vi: màn, nội dung, trạng thái, câu chữ. **Thắng mọi hình.** | Chỉ đọc các tiểu mục `### Web` (xem bảng bên dưới) |
| `WS/DESIGN.md` | Spine hình: token màu, chữ, khoảng cách, component `web-*` | Frontmatter YAML (dòng 1–~560, khóa `web-*`) và § Components, các tiểu mục `### Web — …` |
| `WS/mockups/web-hang-cho.html` | Mock mẫu Web-4. **Đọc trước tiên, làm khuôn** cho CSS, icon SVG, khung 1366, cách chú thích | Đọc hết |
| `WS/mockups/web-chi-tiet-nhom.html`, `web-nghiem-thu.html` | Mock Web-6, Web-7 | Tham khảo khi cần |

Các mục cần đọc trong `EXPERIENCE.md` (tìm theo heading, số dòng có thể lệch):

- § Information Architecture → `### Web`: menu theo vai trò, **bảng màn Web-1…Web-21** (nội dung từng màn), "Hộp và biểu mẫu trong màn", đường đi.
- § Voice and Tone → `### Web`: giọng văn, **nhãn trạng thái Nhóm và Nhiệm vụ**, quy tắc nhãn nút.
- § Component Patterns → `### Web`: `web-table`, `web-filter-chips`, `web-notification-popover`, `web-modal`, `web-alert-band`, `web-chart`, `web-map`.
- § State Patterns → `### Web`: rỗng, lọc rỗng, lỗi, đang tải của từng danh sách.
- § Copy Deck → `### Web`: **mọi chuỗi** (id `web.*`). Chuỗi trên mock lấy nguyên văn từ đây.
- § Key Flows → các mục `Web — UJ-…`: tình huống và dữ liệu mẫu.

## Màn cần dựng

Đã có mock, **không làm lại**: Web-4 Hàng chờ, Web-6 Chi tiết Nhóm, Web-7 Nghiệm thu.

Cần dựng (mỗi dòng một file trong `WS/mockups/`; một file có thể chứa vài khung A, B, C cho các trạng thái):

| File | Màn | Khung tối thiểu |
| --- | --- | --- |
| `web-dang-nhap-ho-so.html` | Web-1 Đăng nhập, Web-2 Đổi mật khẩu lần đầu, Web-3 Hồ sơ | Web-1 thường; Web-1 lỗi `web.err.login-locked`; Web-2 có lỗi `web.err.password-mismatch`; Web-3 của Cán bộ phường |
| `web-tat-ca-nhom.html` | Web-5 Tất cả Nhóm (Admin) | Bảng có dữ liệu; lọc rỗng `web.empty.filter` |
| `web-can-xu-ly.html` | Web-8 Cần xử lý (Cán bộ phường, màn đầu) | Ba khối `web.todo.blocks` có dữ liệu, có khối mời `web.band.invite`; rỗng `web.empty.todo` |
| `web-nhom-cua-toi.html` | Web-9 Nhóm của tôi | Bảng có dữ liệu |
| `web-nhiem-vu.html` | Web-10 Nhiệm vụ | A: Cán bộ phường (chip lọc có "sắp quá hạn"); B: Lãnh đạo, màn đầu, chỉ xem |
| `web-nhom-nguy-hai.html` | Web-11 Nhóm nguy hại | Admin, có dải Cảnh báo đỏ `web.band.many`, chip Chờ xác nhận / Đã xác nhận |
| `web-thong-bao.html` | Web-12 Thông báo + `web-notification-popover` | A: popover mở trên Cần xử lý; B: trang Thông báo |
| `web-tong-quan.html` | Web-13 Tổng quan | `web-stat-card` + 2 `web-chart` (một chart ở dạng bảng "Xem dạng bảng") |
| `web-ban-do.html` | Web-14 Bản đồ | Bộ lọc, bản đồ giữ chỗ, danh sách điểm `web-list-row` bên dưới |
| `web-quan-tri.html` | Web-15 → Web-21 (Admin, menu Quản trị mở cấp hai) | 7 khung: Tài khoản, Danh mục (nút Ẩn của Lĩnh vực thí điểm khóa + `web.lock.pilot-domain`), Đơn vị xử lý (có `web.label.unit-no-officer`), Quy tắc phân luồng, Cài đặt, Dữ liệu ẩn, Xuất số liệu |
| `web-hop-thoai.html` | Các `web-modal` chính | Tiếp nhận và chuyển, Từ chối Phản ánh (nút phá hủy), Đóng Ngoài thẩm quyền, Giao lại, Xét lý do từ chối, Gửi Yêu cầu bổ sung, Đăng nhập lại khi hết phiên, Tạo tài khoản; cộng một `message` thành công |

## Quy tắc dựng (bắt buộc)

1. **Khuôn:** chép cấu trúc của `web-hang-cho.html`: `<!doctype html>`, `lang="vi"`, một khối `<style>` có **chú thích đầu file** liệt kê mục spine đã dùng và mọi số đo tự chọn ghi `[ASSUMPTION]`, `:root` biến màu, khối `<svg><defs>` icon Lucide nét 1.6, trang bọc `.page` có `h1` + đoạn mô tả tình huống, mỗi khung có `.cap` (tên khung + một câu giải thích) rồi `.frame` 1366px, vạch đứt `768px`.
2. **Chỉ dùng token của `DESIGN.md`.** Không hex ngoài token. Chữ: font hệ thống `-apple-system,"SF Pro Text",Roboto,"Segoe UI",sans-serif`; cỡ theo token (h1 26, web-heading 20, h2 17, body 16, meta 14, label 14/600, display 30).
3. **Khung chung:** dải Cảnh báo đỏ (nếu có) trên cùng → Sider 240px (`web-menu` đúng thứ tự theo vai trò, mục đang mở có nền `surface-selected`, chữ `accent` 600, vạch phải 3px) → vùng chính có `web-header` 64px (tiêu đề h1; chuông + huy hiệu **chỉ Cán bộ phường**; họ tên · vai trò, Lãnh đạo thêm "Chỉ xem").
4. **Câu chữ:** lấy nguyên văn Copy Deck. Không xưng hô, không chào, không dấu chấm than, không enum tiếng Anh. Nhãn nút bắt đầu bằng động từ, có "…" khi chỉ mở hộp. Trong mỗi khung chỉ một nút chính (nền `accent`), nút chính đứng cuối hàng. Nút phá hủy là nút phụ chữ `status-rejected`. Nút khóa có dòng lý do `meta` ngay dưới.
5. **Trạng thái:** dùng đúng nhãn và icon của bảng trạng thái Web trong `DESIGN.md` § Components, `### Web — Trạng thái` (ví dụ "Chờ tiếp nhận", "Đang xử lý", "Người nhận từ chối", "Tạm dừng"). Mức ưu tiên là chữ trơn; Mức của AI luôn ghi "Mức gợi ý: …".
6. **Bảng (`web-table`):** `table` thật, `th scope="col"`, ô đầu dòng là liên kết; nền dòng xen kẽ `surface-card` / `surface-base`; dòng cao tối thiểu 56; có phân trang trong `nav`; cột đang sắp có `aria-sort`.
7. **Trợ năng tối thiểu:** landmark `region` (dải đỏ) → `header` → `nav aria-label="Menu chính"` → `main`; `aria-current="page"` ở mục menu đang mở; ảnh trang trí `alt=""`; nhãn đọc lấy từ id `web.sr.*`.
8. **Ảnh và bản đồ** là hình giữ chỗ vẽ bằng SVG màu token (chép các `<g id="sc-…">`, `mapbg` từ `web-hang-cho.html`). Không tải tài nguyên mạng, không JavaScript.
9. **Dữ liệu mẫu thống nhất:** Admin "Trần Thị Hà"; Cán bộ phường "Trần Văn Minh" (thêm người khác nếu cần); Lãnh đạo "Nguyễn Thị Phương"; Cán bộ phòng ban "Nguyễn Văn Tuấn", "Phạm Thị Thu", "Lê Văn Hùng". Đơn vị: Phòng Kinh tế, Hạ tầng và Đô thị; Phòng Văn hóa - Xã hội; Trung tâm Cung ứng dịch vụ sự nghiệp công; Công an phường (phối hợp ngoài hệ thống). Khu vực: Hòa Xuân, Hòa Phước, Hòa Châu. Ngày giờ dạng `24/11/2026 · 06:40`. Mọi giá trị phải khớp trạng thái (ví dụ Nhiệm vụ quá hạn thì Hạn chót đã qua).
10. Chỗ spine chưa chốt: dựng theo spine kèm `[ASSUMPTION]` trong chú thích CSS. **Không tự bịa hành vi mới.** Mâu thuẫn giữa mock cũ và spine thì theo spine.

## Không làm

- Không sửa `EXPERIENCE.md`, `DESIGN.md`, `.memlog.md` hay 3 mock đã có.
- Không commit, không đổi nhánh git.
- Không dùng Figma MCP (tài khoản đã hết lượt gọi).

## Kiểm tra trước khi báo xong

1. Mở từng file bằng trình duyệt (in-app browser hoặc `file:///…`), chụp màn hình từng khung, sửa chữ bị cắt, chồng lấn, tràn ngang.
2. Rà bằng `grep`: không có hex ngoài danh sách token; không có "OK", "Xác nhận" trơn, "!" , enum tiếng Anh; mỗi khung chỉ một `.btn.pri`.
3. Đối chiếu từng màn với dòng tương ứng trong bảng màn Web-1…Web-21: đủ mọi trường ở cột "Nội dung chính".

## Báo cáo khi xong

- Danh sách file đã tạo, mỗi file gồm những khung nào.
- Các `[ASSUMPTION]` mới tự đặt (số đo, dữ liệu, bố cục) để chủ dự án duyệt.
- Chỗ spine thiếu hoặc mâu thuẫn mà mock phải đoán.
- Đề xuất (không tự làm): thêm các dòng `W-…` vào bảng § Tham chiếu hình của `EXPERIENCE.md` qua skill `bmad-ux` ở chế độ Update.
