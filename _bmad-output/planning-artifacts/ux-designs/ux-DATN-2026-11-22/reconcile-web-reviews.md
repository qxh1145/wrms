# Đối chiếu review Web → spine (23/11/2026)

Nguồn: `review-web-rubric.md` (R1–R35 đánh số theo thứ tự xuất hiện, RM1–RM4 là "Mechanical notes"), `review-web-accessibility.md` (C1, H1–H8, M1–M12, L1–L11), năm mục cuối của `.memlog.md` (reflow mọi vai trò; bỏ kéo vạch chia và đổi độ rộng cột, Popover thành hộp không chặn; quyền gỡ Cờ theo PRD §4.1).

**Tổng (71 finding):** 58 áp · 6 áp một phần · 1 chuyển Open Question (W15) · 6 bỏ qua. Hai phần "chạm nghiệp vụ" (chọn ảnh từ thư viện khi máy ảnh bị chặn; đổi thời điểm ghi lượt xem SM-1) không áp: phần đầu gộp vào W10, phần sau không cần vì kích hoạt thủ công giữ nguyên định nghĩa SM-1.

Viết tắt: D = `DESIGN.md`, E = `EXPERIENCE.md`, OQ = Open Questions, CP = Component Patterns, SP = State Patterns, IP = Interaction Primitives, AF = Accessibility Floor, KF = Key Flows, CD = Copy Deck. Mọi chỗ sửa nằm trong tiểu mục Web, trừ một dòng nhánh lỗi UJ-9 của Mini App (E § Key Flows, UJ-9).

## Rubric

| ID | Mức | Quyết định | Nơi sửa | Lý do |
| --- | --- | --- | --- | --- |
| R1 | medium | áp | E KF Web — Quy ước; UJ-3 thành bước đánh số; **ĐỈNH đề xuất** `[ASSUMPTION]` ở UJ-4 #3, UJ-8 #3 | Nhánh phụ cố ý không có đỉnh đã duyệt; ghi rõ thay vì tự đặt đỉnh |
| R2 | medium | áp một phần | E KF Nhánh phụ: thêm "anh Minh gỡ Cờ tại hiện trường trên điện thoại", "chị Hà quyết định Ảnh bị gắn cờ ở Nhóm đã chuyển"; một dòng trỏ các việc còn lại về bảng SP | Hai nhánh ưu tiên theo review; các việc khác đã có ở bảng Chi tiết Nhóm theo trạng thái |
| R3 | low | áp | E KF UJ-2 #10 | Bảng có sẵn dòng chủ trì và dòng phối hợp theo quy tắc Rác; anh Minh bỏ chọn dòng phối hợp `[ASSUMPTION]` |
| R4 | low | áp | E KF UJ-7, thêm nhánh lỗi 409 | Có tình huống thật (chị Thu chấp nhận đúng lúc thu hồi) |
| R5 | high | áp | D bảng theme (`colorTextTertiary`, `colorTextDescription`, `colorTextPlaceholder`, `colorIcon`, `colorIconHover`, `colorTextDisabled`, `colorBgContainerDisabled`); D § Colors Web (đoạn chữ phụ, bảng tương phản) | Chữ mờ 1.70:1 và chữ mô tả 2.82:1 trượt AA; nút khóa khớp lại 4.97:1 |
| R6 | low | áp | D bảng theme: `lineHeight`, `lineHeightHeading1…4` (†) | Nhịp dòng khớp token |
| R7 | low | áp | D frontmatter: `designFrameWidth`/`Height`; `note:` ở `web-routing-table`, `web-compare`, `web-chart`, `web-modal` | Bỏ giá trị văn xuôi khỏi key token |
| R8 | low | áp | D bảng tương phản Web (3.08:1) | Cặp vòng tiêu điểm trên nền ảnh `ink` chưa nêu |
| R9 | high | áp | D frontmatter (`rowSelectHitArea`, bỏ `removeButtonSize`) và Chi tiết Nhóm (cột ô chọn dòng); E CP `web-routing-table` (cùng thứ tự cột) | Một cấu tạo: ô chọn dòng, khớp cách đếm N và chọn lại được |
| R10 | high | áp | D frontmatter `web-action-panel` (`twoColumnMinContainer` 904px, `sceneColumnMin`); D § Layout Web, Split view; E CP `web-split-view`, `web-action-panel` | Quyết theo bề rộng khung chứa: khung phải Hàng chờ luôn một cột, panel trên hiện trường, không dính `[ASSUMPTION]` |
| R11 | medium | áp | D theme (mục `message` như `snackbar`, đặt dưới dải và thanh đầu trang); D § Elevation Web | Hộp trắng trên nền kem 1.02:1 và đè dải |
| R12 | medium | áp | D frontmatter `web-list-row.thumbSize`/`thumbRadius`; D Dòng danh sách Web; E CP (`alt=""`) | Giữ ảnh (Story 4.1), thêm hình |
| R13 | medium | áp | D Nút trên Web; E CP `web-action-panel`; E AF | Web dùng `aria-disabled` như Mini App |
| R14 | low | áp | D chip lọc; E CP `web-filter-chips`, Inspiration | `Segmented` chỉ chọn một |
| R15 | low | áp | D Chi tiết Nhóm ("`web-map` biến thể nhỏ"); E CP `web-map` | Một tên |
| R16 | low | áp | D Web — Danh sách và bảng ("Khối trong trang"); E CP Dùng lại | Khối mời là `inline-message` thông tin kèm nút; khối Cần xử lý dùng `h2` + `web-list-row` |
| R17 | medium | áp | E SP Web: 9 dòng Quản trị; CD (`web.err.username-taken`, `web.lock.self`, `web.lock.pilot-domain`, `web.label.unit-no-officer`, `web.empty.hidden`) | Theo FR-4, FR-5, Story 1.5 đang hiểu; ẩn Đơn vị không chặn (FR-5) |
| R18 | medium | áp một phần | E SP (máy ảnh bị chặn, vị trí hết giờ, mất mạng khi gửi); E IP Chụp ảnh; CD | Chọn ảnh từ thư viện khi máy ảnh bị chặn chạm nghiệp vụ, gộp vào W10 |
| R19 | low | áp | E SP (Hồ sơ hai dòng, Bản đồ rỗng, ngoại lệ Hồ sơ của Lãnh đạo); CD `web.notify.blocked`, `web.empty.map` | Lấp trạng thái và gỡ mâu thuẫn |
| R20 | low | áp | E Tham chiếu hình (danh sách lệch duy nhất); D Tham chiếu hình trỏ về | Một danh sách |
| R21 | low | áp | E CD (bốn nguồn), E OQ Web đầu mục; `.working/web-contract.md` thêm dòng "đã được spine thay thế" | Hợp đồng cũ |
| R22 | medium | áp một phần | E CP bảng (`web-layout`), `web-alert-band`, `web-table`, `web-action-panel`; E Responsive Web | Số đo thay bằng token hoặc trỏ `DESIGN.md` ở chỗ đang sửa; phần còn lại dời polish |
| R23 | medium | bỏ qua | — | Gộp quy tắc lặp là tái cấu trúc; dời lượt polish theo yêu cầu |
| R24 | medium | áp một phần | E Voice and Tone Web (bỏ cột màu, icon); D Web — Trạng thái (ghi D là nơi duy nhất của icon, màu) | D giữ cột nhãn để dò; chữ nhãn chốt ở E |
| R25 | low | bỏ qua | — | Dời bảng "Đóng IA" là tái cấu trúc; dời polish |
| R26 | low | bỏ qua | — | Tách bảng con là tái cấu trúc; dời polish |
| R27 | high | áp | E KF UJ-9 Mini App (một dòng); E SP Chi tiết Nhóm (Cờ Đã xác nhận); E IP Gỡ | Quyết định chủ dự án 3; PRD §4.1 |
| R28 | medium | áp | D, E bảng nhãn Nhiệm vụ; E bảng nút dòng Nhiệm vụ, Web-8, IP, UJ-4, CD `web.todo.blocks`; W12 | Declined thành "Người nhận từ chối", icon `user-x` (vẫn chờ W12) |
| R29 | medium | áp | D frontmatter `web-header.titleOnDetail`; D Typography, Thanh đầu trang; E CP `web-header`, CD `web.page.titles` | `web-header` ghi mục menu cha; `h1` duy nhất ở `web-page-header` |
| R30 | medium | chuyển Open Question | E OQ W15; E CP `web-routing-table`, KF UJ-9 #5 sửa cho khớp | Story 12.14 "Cần chốt" 1 chưa chốt |
| R31 | low | áp | D Mức ưu tiên | Một dạng "Mức gợi ý: Cao" |
| R32 | low | áp | D Chi tiết Nhóm (Lãnh đạo) | Theo E |
| R33 | low | áp | D § Elevation Web, Màn Nghiệm thu; E CP `web-compare` | Route riêng `[ASSUMPTION]` |
| R34 | medium | áp | D OQ: A11–A17 sang "Sổ giả định Web" dưới `### Web`; thêm A18, A19 | Sổ giả định Mini App về đúng bản HEAD |
| R35 | low | bỏ qua | — | Đổi dòng tên component thành heading phải sửa cả phần Mini App; dời polish |
| RM1 | mech | áp | E OQ W12 | Bỏ "(§5)" treo |
| RM2 | mech | áp | D frontmatter `web-split-view.filterColumns`, `filterLabel`; D Split view | Bốn ô lọc xếp lưới hai cột có nhãn `[ASSUMPTION]` |
| RM3 | mech | bỏ qua | — | Ghi `(override)` nhãn tiếng Việt là việc của memlog, ngoài hai spine |
| RM4 | mech | bỏ qua | — | `sources:` của DESIGN là phần Mini App, có từ trước |

## Accessibility

| ID | Mức | Quyết định | Nơi sửa | Lý do |
| --- | --- | --- | --- | --- |
| C1 | critical | áp | E CP `web-compare`, `web-modal` (Enter theo `<form>` gốc), `web-action-panel`; E IP (Nghiệm thu, Kết thúc, Phản hồi, bảng phím); KF UJ-5, UJ-9; CD `web.compare.consequence`, `web.hazard.consequence`, `web.btn.hazard-close`; D chân `web-compare` | Bỏ Enter cấp màn; dòng hệ quả và nhãn nút mang kết luận. Không thêm hộp xác nhận cho "hiện trường sạch" `[ASSUMPTION]` |
| H1 | high | áp | E AF (Tiêu điểm khi đổi màn); CP `web-split-view` (kích hoạt thủ công), `web-table`; IP Duyệt Hàng chờ, bảng phím; KF UJ-2 #3 | Tiêu điểm tới `h1` chỉ khi path đổi; SM-1 không đổi |
| H2 | high | áp | D frontmatter description, Brand, Typography, Layout Web, `web-mobile-shell`, W3, A16; E Foundation, Tóm tắt, CP, AF, Responsive, OQ W3 | Quyết định chủ dự án 1 |
| H3 | high | áp | D bảng theme; chip lọc bỏ `Segmented`, có dấu tích | Như R5, R14 |
| H4 | high | áp | D bảng theme (`colorPrimaryBorder`, `lineWidthFocus`, `controlOutline`, `controlOutlineWidth`), Ghi đè thêm (`:focus-visible`, vòng trắng trong dải, `outline` trong suốt, vạch chọn bằng `border`); E AF | Tên token chưa có trong `antd6-notes.md` đánh dấu † "kiểm tên token khi dựng" |
| H5 | high | áp | D Split view, bảng; E CP `web-split-view`, `web-notification-popover`, `web-table`; E Inspiration (giữ, bổ sung, không dùng); CD bỏ `web.sr.splitter` | Quyết định chủ dự án 2; `sortDirections` không bỏ sắp |
| H6 | high | áp | D bảng theme `fontSizeHeading1…5` 26/20/17/16/16; D Typography Web; E AF Bậc tiêu đề; CP `web-header`, `web-page-header`, `web-action-panel` | Một `h1` mỗi trang; số liệu không phải tiêu đề |
| H7 | high | áp | E CP `web-routing-table`; CD `web.sr.routing-cell`, `web.err.need-assignee`, `web.err.need-deadline`, `web.err.deadline-past`, `web.err.form-summary`; D bảng phân luồng (ô lỗi) | Radio gốc cùng `name`; `datetime-local` dưới 768px |
| H8 | high | áp | D Typography Web, Ghi đè thêm (chiều cao, xuống dòng), Nút, Thanh đầu trang, Menu, `web-hazard-tag`, `web-modal`; E CP `web-modal`; E AF (kiểm giãn chữ ở 320px) | Nút hộp xếp dọc dưới 768px |
| M1 | medium | áp | E AF Vùng live (hai vùng gốc); IP Phản hồi; CP `web-alert-band` (`sessionStorage`); CD `web.sr.queue-left` | Một câu mỗi thao tác |
| M2 | medium | áp | E CP bảng (`message`), IP Phản hồi, `web-compare`, KF UJ-5 | Câu có số liệu in thêm `inline-message` |
| M3 | medium | áp | E CP `web-action-panel`, `web-modal` (`web.err.need-officer`), IP Tiếp nhận; D Nút | Như R13 |
| M4 | medium | áp | E AF Lỗi biểu mẫu; CD "(bắt buộc)" và 8 câu lỗi mới; SP Đổi mật khẩu; KF UJ-3, UJ-8 | Không dùng câu lỗi mặc định của `Form` |
| M5 | medium | áp một phần | E CP `web-login`; SP Đăng nhập; CD `web.err.login-locked` | Giờ mở lại chỉ nêu khi backend trả; không tự tính |
| M6 | medium | áp | E Foundation Phiên; SP (Sắp hết phiên, Hết phiên); CD `web.session.warn`, `web.btn.session-continue` | Cảnh báo trước 2 phút, nháp `sessionStorage` `[ASSUMPTION]` |
| M7 | medium | áp một phần | E IP Chụp ảnh; SP ảnh chụp; CD `web.err.camera-blocked`, `web.err.geo-timeout`, `web.btn.geo-retry`, `web.lock.locating`; OQ W10 | Chọn ảnh thư viện khi máy ảnh bị chặn là chạm nghiệp vụ, thêm vào W10 |
| M8 | medium | áp | E CP `web-map`, `web-compare`; IA Web-14; AF; SP Bản đồ; CD `web.compare.distance`; D bản đồ | Danh sách điểm thành bắt buộc theo sàn AA |
| M9 | medium | áp | D frontmatter `web-compare.flipBarBackground`; D Màn Nghiệm thu | Nút lật và bộ đếm ở dải nền `ink` đặc |
| M10 | medium | áp | E CP `web-layout`, `web-menu`; AF Landmark; CD `web.sr.nav`; D Khung trang (tooltip khi có tiêu điểm) | Menu là liên kết trong `nav`, `aria-current` |
| M11 | medium | áp | D theme (`locale`, dayjs); E Foundation Ngôn ngữ, AF | Hết chuỗi tiếng Anh mặc định |
| M12 | medium | áp | E AF Tiêu điểm không bị che; CP `web-alert-band`, `web-compare`; D § Elevation Web | `scroll-padding`; khung nhìn dưới 500px chỉ dải dính `[ASSUMPTION]` |
| L1 | low | áp | D Ghi đè thêm (liên kết); E AF | Liên kết trong đoạn luôn gạch chân |
| L2 | low | áp | E CP `web-filter-chips`; CD `web.sr.chip` | Nhận `checkbox` của `CheckableTag`; chốt dấu tích |
| L3 | low | áp | E Foundation, CP; CD `web.panel.steps`, `web.account`, `web.sr.action-panel`; D | Lãnh đạo: khung "Theo dõi", chữ "Chỉ xem" |
| L4 | low | áp | D § Elevation Web, A15 | Lớp phủ che cả dải (mặc định Ant Design) |
| L5 | low | áp | CD `web.page.titles`; E AF | Chốt dạng tiêu đề tab |
| L6 | low | áp | E CP `web-list-row`, `web-split-view`; AF Ảnh; CD `web.sr.photo` | Ảnh nhỏ `alt=""` |
| L7 | low | áp | E CP `web-stat-card`, `web-chart`; D (liên kết, khe 2px, "Xem dạng bảng"); CD `web.btn.chart-table`, `web.sr.stat` | Bảng số liệu nhìn thấy được |
| L8 | low | áp | E CP `web-table`; CD `web.sr.pagination` | Phân trang trong `nav` |
| L9 | low | áp | E CP `web-alert-band`, IA Web-3, AF; CD `web.profile.sound` | Âm báo dưới 3 giây, tắt riêng |
| L10 | low | áp | D § Colors Web, `web-hazard-tag` | Giữ hex, phân biệt bằng hình |
| L11 | low | áp | D Typography Web; A19 | `-apple-system-body` cho màn Cán bộ phường dưới 768px `[ASSUMPTION]` |

## Open Questions mới

| # | Câu hỏi | Chủ |
| --- | --- | --- |
| W15 | Nhóm nguy hại: giữ cho giao dòng phối hợp ngoài hệ thống (đọc FR-53 "không giao Nhiệm vụ nội bộ"), hay khóa cả dòng đó? Story 12.14 "Cần chốt" 1 | Epics (12.14), PRD (FR-53) |

W3 đổi thành "đã chốt" (giữ số). W10 thêm câu về chọn ảnh từ thư viện khi máy ảnh bị chặn. W12 ghi đề xuất đổi nhãn Declined. Không có câu nào chạm tới hình nên DESIGN không thêm số W mới.

## Kiểm sau khi sửa

Script tạm ở scratchpad (`verify.py`):

- YAML frontmatter của hai file đọc được.
- Token: D 1000 tham chiếu `{…}`, E 33 tham chiếu, không cái nào hỏng.
- Copy Deck Web: 175 id `web.*` định nghĩa; mọi id dùng trong hai file đều có định nghĩa. Bỏ `web.sr.splitter` (hết dùng).
- Link tương đối: không hỏng.
- Mini App: frontmatter (trừ `name`, `description`, `updated` và token `web-*`) giống bản trước khi sửa và giống `HEAD`. Ngoài tiểu mục `### Web`, E chỉ đổi dòng nhánh lỗi UJ-9 của Mini App cùng các dòng có nhãn Web ở Tham chiếu hình và Tóm tắt nhanh. D chỉ đổi dòng **Web** ở Tham chiếu hình, và Sổ giả định Mini App trở lại đúng bản `HEAD` (A1–A10).
