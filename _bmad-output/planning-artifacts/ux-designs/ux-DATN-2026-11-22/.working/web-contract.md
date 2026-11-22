# Hợp đồng chung cho phần Web (Update 23/11/2026)

> **Đã được spine thay thế (23/11).** Hợp đồng này là bản trước bước chưng cất; sau review Web, `DESIGN.md` và `EXPERIENCE.md` thắng mọi chỗ khác nhau (reflow mọi vai trò, bỏ `Splitter`, nhãn Declined, W15…). Chỉ giữ để tra tên token, component, số W.


Hai spine dùng chung tên token, tên component, nhãn và số Open Question ở đây. Quyết định gốc: `.memlog.md` mục 74 trở đi (từ "Mở Update mode"). Căn cứ: `.working/hig-web-notes.md` (Apple HIG), `.working/antd6-notes.md` (Ant Design 6), `.working/source-digest.md` 2.2–2.5, 3, 4.3–4.11, 6.3–6.9, 9. Mock mật độ: `.working/web-density-options.html` (phương án B được chọn, phát triển theo HIG).

## 1. Cách chèn vào spine

- **Không sửa nội dung Mini App** (đã final). Chỉ sửa: frontmatter `name`/`description`, khối "Phạm vi" đầu file, Tóm tắt nhanh, Tham chiếu hình (thêm dòng), và thêm phần Web.
- Thứ tự section chuẩn giữ nguyên. Mỗi section chuẩn thêm một tiểu mục **`### Web`** ở cuối section (sau nội dung Mini App, trước section kế). Nếu section Mini App đã dùng `###`, tiểu mục Web dùng `### Web — <chủ đề>` để không lẫn.
- Gọi tên bề mặt: "Mini App" và "Web". Tên vai trò nguyên văn PRD: Admin, Cán bộ phường, Cán bộ phụ trách, Lãnh đạo, Cán bộ phòng ban, Người gửi.
- `[ASSUMPTION]` cho mọi điều chưa có trong memlog. Không bịa quyết định.
- Câu chữ: không xưng hô, không dấu chấm than, tiếng Việt có dấu, thuật ngữ nguyên văn PRD §4 (Nhóm phản ánh, Phản ánh đại diện, Đề xuất gom, Ảnh bị gắn cờ, Mức gợi ý, Mức cuối, Gợi ý phân luồng, Đơn vị chủ trì, Đơn vị phối hợp, Nhiệm vụ, Người nhận, Nhóm xử lý, Trưởng nhóm, Hạn chót, Minh chứng, Nghiệm thu, Kiểm tra hiện trường, Xác minh hiện trường, Yêu cầu bổ sung, Cờ nguy hại, Cảnh báo đỏ, Kết thúc xử lý nguy hại, Mốc đã đọc, Mốc đã xử lý, Mốc đã trả lời công dân, "phối hợp ngoài hệ thống").
- Id chuỗi Web trong Copy Deck có tiền tố `web.` (ví dụ `web.queue.title`); nhãn đọc `web.sr.*`. Open Questions Web đánh số `W1`, `W2`…
- Giữ định dạng hiện có của từng spine (bảng, khối "Chi tiết theo component" theo thứ tự Hành vi · Trạng thái · Đọc · Ràng buộc).

## 2. Token mới trong `DESIGN.md` (frontmatter)

Không thêm màu mới. Dải Cảnh báo đỏ dùng `{colors.status-rejected}` (#A33224) với chữ `{colors.on-accent}` (#FFFFFF), 6.91:1 (memlog). Bảng xen kẽ dùng `surface-card` / `surface-base`.

```yaml
typography:
  web-heading:            # tiêu đề Nhóm ở khung chi tiết, tiêu đề khối lớn
    fontFamily: <giống các token khác>
    fontSize: 1.25rem # 20px
    fontWeight: '600'
    lineHeight: '1.3'
spacing:
  web-page-margin: 24px
  web-control-height: 44px      # nút, ô nhập, ô chọn, mục menu (phương án B)
  web-control-height-sm: 36px   # chip lọc nhanh, nút trong dòng bảng
  web-row-min: 56px             # dòng bảng tối thiểu
```

Thang chữ Web dùng lại token sẵn có: trang `{typography.h1}` (26), khung chi tiết `{typography.web-heading}` (20), mục `{typography.h2}` (17), thân `{typography.body}` (16), phụ `{typography.meta}` (14), nhãn/tiêu đề cột `{typography.label}` (14/600), số liệu dashboard `{typography.display}` (30). Nút Web dùng `{typography.body-strong}` (16/600), không dùng `{typography.button}` 17 của Mini App. Bo góc: điều khiển `{rounded.md}` (12, phương án B), khung/thẻ/hộp thoại/ảnh `{rounded.lg}` (14), chip/huy hiệu `{rounded.full}`.

## 3. Component Web (tên dùng chung hai spine)

| Tên | Là gì | Ant Design 6 |
| --- | --- | --- |
| `web-layout` | Khung trang: Sider trái 240px (thu gọn 72px), thanh đầu trang 64px, nền `surface-base` | `Layout`, `Layout.Sider`, `Layout.Header` |
| `web-alert-band` | Dải Cảnh báo đỏ trên cùng, trên cả Sider và thanh đầu trang; cao tối thiểu 48px; nền `status-rejected`, chữ trắng, icon tam giác, liên kết "Xem" | tự dựng (không dùng `Alert` vì cần nền đặc) |
| `web-menu` | Menu dọc tối đa 2 cấp; mục đang chọn nền `surface-selected`, chữ `accent` đậm 600, vạch 3px `accent`; số đếm là huy hiệu `accent` | `Menu` mode inline, `items` |
| `web-header` | Tiêu đề trang ngắn (HIG < 15 ký tự khi được), chuông (chỉ Cán bộ phường), tên + vai trò tài khoản | `Layout.Header`, `Badge`, `Dropdown` |
| `web-notification-popover` | Popover dưới chuông, ~10 thông báo gần nhất, dòng chưa đọc có chấm `accent` và chữ đậm, liên kết "Xem tất cả" | `Popover` |
| `web-split-view` | Hàng chờ: danh sách trái 400px (360–520, kéo vạch chia), chi tiết phải; dòng đang chọn nền `surface-selected` + vạch trái 3px `accent` | `Splitter` |
| `web-list-row` | Dòng danh sách hẹp (Hàng chờ, Cần xử lý, thông báo): biến thể Web của `list-row`, dòng kẻ mảnh, không nền | `List` hoặc tự dựng |
| `web-table` | Bảng nhiều cột: nền dòng xen kẽ `surface-card`/`surface-base`, đường kẻ `line`, tiêu đề cột `label` `ink-secondary`, sắp bằng bấm tiêu đề, đổi độ rộng cột, dòng ≥ `web-row-min` | `Table` + `rowClassName` (v6 không có token xen kẽ) |
| `web-filter-chips` | Chip lọc nhanh có số ("Chưa đọc 2"): cao `web-control-height-sm`, viền `border-input`, đang chọn nền `surface-selected` viền và chữ `accent` | `Tag.CheckableTag` hoặc `Segmented` |
| `web-page-header` | Đầu trang chi tiết: liên kết quay lại, tiêu đề, chip trạng thái, dòng phụ | tự dựng |
| `web-action-panel` | Cột phải "Việc cần làm" ở Chi tiết Nhóm: rộng 400px, dính khi cuộn, nền `surface-card`, viền `line`, bo `lg`; các bước đánh số theo trạng thái Nhóm | `Card` không bóng |
| `web-routing-table` | Bảng Gợi ý phân luồng: mỗi dòng một Đơn vị (radio chủ trì, lý do gợi ý, ô chọn Người nhận/Nhóm xử lý, ô Hạn chót); nút "Giao N Nhiệm vụ" | `Table` + `Radio`, `Select`, `DatePicker` |
| `web-compare` | Màn Nghiệm thu toàn màn: hai cột Trước/Sau, vùng ảnh nền `ink` ảnh vừa khung, lật ảnh, ô Kiểm tra hiện trường, chân có Trả lại… và Duyệt | `Modal` toàn màn hoặc route riêng |
| `web-hazard-tag` | Nhãn "Cờ nguy hại chờ xác nhận" trong danh sách: viên nền `status-rejected` chữ trắng, icon tam giác (nhãn đỏ FR-13) | `Tag` `variant="solid"` |
| `web-modal` | Hộp thoại xác nhận và biểu mẫu ngắn (Tiếp nhận và chuyển…, Từ chối Phản ánh…, Trả lại…): nút trên một hàng, Hủy đầu hàng, nút chính cuối hàng; không bóng, lớp phủ như `modal` | `Modal` |
| `web-stat-card` | Ô số liệu dashboard: nền `surface-card`, viền `line`, bo `lg`, số `display`, nhãn `meta`, bấm mở danh sách đã lọc | `Card` |
| `web-chart` | Biểu đồ dashboard: một chuỗi một màu `ink-secondary`, nhãn giá trị trực tiếp, gốc 0, lưới nhạt `line`; nhiều trạng thái thì dùng màu trạng thái kèm nhãn chữ `[ASSUMPTION]` | thư viện biểu đồ chưa chọn |
| `web-map` | Bản đồ điểm nóng: điểm `accent` (nhóm "Chỉ báo cần chú ý"), ranh giới phường như `map-pin`, bộ lọc trên bản đồ, bấm điểm mở Nhóm | Google Maps JS API (AD-21) |
| `web-login` | Đăng nhập: khung 400px giữa màn, tiêu đề "WRMS · Phường Hòa Xuân", hai ô nhập, nút chính rộng hết khung | `Form` |
| `web-mobile-shell` | Bố cục điện thoại cho màn của Cán bộ phường (< 768px): Sider thành Drawer mở từ nút menu, mọi khung thành một cột | `Drawer`, `Grid` |

Dùng lại từ Mini App (cùng tên): `status-chip` (icon + chữ, không nền), `photo-tile` (ô ảnh khi chụp trên điện thoại), `before-after` nhãn Trước/Sau, `inline-message`, `skeleton` (không hiệu ứng), `text-link`, `timeline` (lịch sử Nhóm).

Màu nhấn trên Web không thêm nhóm: mục menu và chip lọc đang chọn thuộc "Điều khiển đang chọn"; huy hiệu số, điểm bản đồ, chấm chưa đọc thuộc "Chỉ báo cần chú ý"; nút chính, liên kết thuộc "Hành động".

## 4. Ánh xạ theme Ant Design 6 (bảng trong `DESIGN.md` § Components, tiểu mục Web)

`colorPrimary` / `colorLink` = accent `#B4481F`; `colorTextBase`/`colorText` = ink `#271C14`; `colorTextSecondary` = ink-secondary `#6B5C4C`; `colorBgLayout` = surface-base `#FFFCF5`; `colorBgContainer` / `colorBgElevated` = surface-card `#FFFFFF`; `colorBorder` = border-input `#94836F`; `colorBorderSecondary` = line `#EBE1CE`; `colorSuccess` = status-completed `#2A6A38`; `colorWarning` = warning `#8A3A1A`; `colorError` = status-rejected `#A33224`; `colorInfo` = status-received `#256A72`; `controlItemBgActive` / `controlItemBgHover` = surface-selected `#FBEFE6`; `fontFamily` = chồng font hệ thống của spine; `fontSize` 16; `fontSizeSM` 14; `fontSizeHeading1..5` 30/26/20/17/16; `controlHeight` 44; `controlHeightSM` 36; `controlHeightLG` 52; `borderRadius` 12; `borderRadiusLG` 14; `borderRadiusSM` 10; `boxShadow`, `boxShadowSecondary`, Button `primaryShadow`/`defaultShadow`/`dangerShadow` = `none`; `wireframe` false; `motion` theo giảm chuyển động. Component: Layout `siderBg`/`headerBg`/`bodyBg` = surface-base, `headerHeight` 64; Menu `itemHeight` 44, `itemSelectedBg` surface-selected, `itemSelectedColor` accent; Table `headerBg` surface-base, `headerColor` ink-secondary, `rowHoverBg`/`rowSelectedBg` surface-selected, `borderColor` line, `cellPaddingBlock` 14, `cellPaddingInline` 16; Modal `contentBg` surface-card. Tên token đã kiểm với tài liệu v6 ngày 23/11 (`.working/antd6-notes.md`).

## 5. Nhãn trạng thái Web (tiếng Việt hoàn toàn — memlog; nhãn cụ thể `[ASSUMPTION]` chờ duyệt trừ chỗ ghi nguyên văn)

Nhóm (cán bộ): Submitted "Chờ tiếp nhận" · Received "Đã tiếp nhận" · In Progress "Đang xử lý" · Completed "Đã xử lý xong" · Rejected (từng Phản ánh) "Đã từ chối" · Closed "Ngoài thẩm quyền". Màu và icon như bảng Chip trạng thái của Mini App; "Chờ tiếp nhận" dùng token và icon của "Đã gửi".

Nhiệm vụ: Assigned "Đã giao" (`status-submitted`, icon `send`) · Accepted "Đã nhận" (`status-received`, `check`) · Declined "Bị từ chối" (`warning`, `circle-x`) · Submitted "Chờ nghiệm thu" (`status-in-progress`, `clipboard-check`) · Approved "Đã duyệt" (`status-completed`, `circle-check`) · Returned "Bị trả lại" (`warning`, `undo-2`) · Cancelled "Đã thu hồi" (`status-closed`, `ban`) · On Hold "Tạm dừng" (`status-rejected`, `octagon-pause`). Tên icon Lucide là ví dụ.

Cờ nguy hại (nguyên văn PRD): Chờ xác nhận · Đã xác nhận · Đã gỡ · Đã xử lý. Mức ưu tiên (nguyên văn): Thấp · Trung bình · Cao; "Mức gợi ý" ghi rõ là gợi ý.

Nhãn nguyên văn PRD phải giữ: "đang phân tích", "chưa phân tích", "đề xuất gom", "quá hạn", "quá hạn đọc", "chưa đọc", "chưa xử lý", "Dừng xử lý, không tiếp xúc chất thải", "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" (nút giao bị khóa, FR-53), "hiện trường sạch" / "còn chất thải thông thường", "Phát hiện chất thải nguy hại", kênh "gọi điện" / "trực tiếp" / "văn bản", "Ngoài thẩm quyền".

## 6. IA Web đã chốt (memlog)

- Menu theo vai trò (tối đa 2 cấp). Admin: Hàng chờ · Tất cả Nhóm · Nhóm nguy hại · Tổng quan · Bản đồ · Quản trị (Tài khoản, Danh mục, Đơn vị xử lý, Quy tắc phân luồng, Cài đặt, Dữ liệu ẩn, Xuất số liệu). Cán bộ phường: Cần xử lý · Nhóm của tôi · Nhiệm vụ · Nhóm nguy hại · Tổng quan · Bản đồ (+ trang Thông báo qua chuông). Lãnh đạo (chỉ xem): Nhiệm vụ · Tất cả Nhóm · Hàng chờ · Nhóm nguy hại · Tổng quan · Bản đồ.
- Màn đầu: Admin Hàng chờ `[ASSUMPTION]`; Cán bộ phường "Cần xử lý" (khối Nhóm mới được chuyển, Minh chứng chờ nghiệm thu, ba mục FR-34 giữ đúng truy vấn và "không tự ẩn"); Lãnh đạo Nhiệm vụ toàn phường (lọc nhanh chưa đọc, chưa xử lý, quá hạn).
- Hàng chờ: chia đôi, chỉ Nhóm Submitted; Nhóm có Cờ Chờ xác nhận luôn đứng đầu với `web-hazard-tag`; sắp theo Mức gợi ý (M-11) rồi thời gian gửi cũ nhất.
- Tất cả Nhóm (Admin, Lãnh đạo): bảng toàn phường, lọc trạng thái, Cán bộ phụ trách, "có Ảnh bị gắn cờ chờ quyết định"; Admin quyết định Ảnh bị gắn cờ cả khi Received/In Progress, tách/gộp, chuyển lại quyền.
- Chi tiết Nhóm: hai cột (trái hiện trường: ảnh, Phản ánh, bản đồ nhỏ, lịch sử; phải `web-action-panel` + Nhiệm vụ). Cùng trang cho ba vai trò, nút theo quyền; Lãnh đạo ẩn hẳn nút, cột phải hiện Nhiệm vụ và ba mốc theo dõi.
- Giao Nhiệm vụ: `web-routing-table`, giao một lần; Đơn vị ngoài hệ thống không chọn người, ghi "đã báo" sau.
- Nghiệm thu: `web-compare` toàn màn, mở từ Nhiệm vụ ở Submitted.
- Tiếp nhận và chuyển: `web-modal` chọn Cán bộ phường kèm số Nhóm đang mở, không tự gợi ý; Gợi ý phân luồng hiện để tham khảo.
- Dải Cảnh báo đỏ: Admin và Cán bộ phụ trách (Nhóm của mình); không tắt bằng "đã đọc"; bấm: 1 Nhóm mở thẳng, nhiều Nhóm mở Nhóm nguy hại lọc Chờ xác nhận; thông báo trình duyệt + âm báo qua khối mời bật trong trang; Lãnh đạo không thấy dải (FR-61 `[ASSUMPTION]` của PRD).
- Thông báo: chỉ Cán bộ phường có chuông + Popover + trang Thông báo; Admin chỉ thấy số Hàng chờ (huy hiệu menu) và dải đỏ.
- Điện thoại: mọi màn của Cán bộ phường co về một cột (< 768px), kể cả chụp ảnh `capture` cho Kết thúc xử lý nguy hại, Kiểm tra hiện trường, Xác minh hiện trường, gỡ Cờ; Admin và Lãnh đạo chỉ cam kết từ 1366px.
- Nút (HIG): nút chính cuối hàng (phải), Enter; nút phá hủy không bao giờ là nút chính; "…" khi mở hộp thoại/màn khác. Phiên 8 giờ hết: hộp đăng nhập lại, giữ trang.

## 7. Key Flows Web (nhân vật nguyên văn PRD §3.3; đỉnh đã duyệt)

UJ-2 chị Hà (đỉnh: Tiếp nhận và chuyển → Nhóm xà bần rời Hàng chờ 6→5, anh Minh nhận thông báo; edge: AI lỗi, nhãn "chưa phân tích"). UJ-9 chị Hà + anh Minh (đỉnh 1: xác nhận Cờ, chọn anh Minh → dải đỏ tắt; đỉnh 2 trên điện thoại: Kết thúc xử lý nguy hại "hiện trường sạch" → Nhóm đã xử lý xong; edge 1 anh Tuấn báo từ hiện trường → On Hold → xác nhận → "còn chất thải thông thường" → giao lại; edge 2 chị Hà gỡ Cờ). UJ-5 anh Minh (đỉnh: Duyệt ở `web-compare` → "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi"; nhánh UJ-3 trả lại vì còn sót nệm). UJ-7 anh Minh (đỉnh: thu hồi Nhiệm vụ của chị Thu kèm lý do, giao anh Tuấn hạn mới → dòng rời mục quá hạn). UJ-10 chị Phương (đỉnh: lọc "chưa đọc" → Nhiệm vụ cống tắc giao từ chiều thứ Sáu chưa mở; mở Nhóm xem ảnh, lịch sử; không nút nào; edge: Nhóm Completed hiện Mốc đã trả lời công dân).

Nhánh phụ `[ASSUMPTION]`: UJ-4 anh Minh xét lý do từ chối từ "Cần xử lý"; UJ-6 chị Hà tạo tài khoản + thêm Loại phản ánh, cán bộ mới đổi mật khẩu lần đầu; UJ-8 anh Minh giao 3 Nhiệm vụ gồm Công an phối hợp ngoài hệ thống, ghi "đã báo công an lúc 8:10" rồi kết quả; chị Hà đóng Nhóm cá chết của anh Khoa "Ngoài thẩm quyền"; chị Hà gộp/tách Nhóm (nhánh UJ-2); anh Minh gửi Yêu cầu bổ sung (phía web của nhánh 1d); anh Minh ghi Xác minh hiện trường trước khi giao; Dashboard/Bản đồ: chị Phương giao ban tháng, chị Hà xuất CSV (FR-38), anh Minh bản đồ trong phạm vi mình để sắp tuyến đi kiểm tra.

## 8. Open Questions Web (dùng đúng số này ở cả hai spine)

| # | Câu hỏi | Chủ |
| --- | --- | --- |
| W1 | Trang "Cần xử lý" rộng hơn nghĩa FR-34 / Story 9.8 (thêm Nhóm mới, Chờ nghiệm thu). Story 9.8 có đổi theo, hay khối FR-34 cần tên riêng? | Epics (9.8) |
| W2 | Chu kỳ hỏi danh sách Cờ `PENDING` cho dải Cảnh báo đỏ (setting chưa có giá trị) | Epics 12.11 |
| W3 | Màn Admin và Lãnh đạo không reflow dưới 1366px, nên chưa đạt WCAG 1.4.10 ở zoom 200%. Chấp nhận ngoại lệ hay làm reflow? | Đội dự án |
| W4 | Tiêu chí chọn Cán bộ phường khi tiếp nhận (PRD §14 câu 47); hiện chỉ hiện số Nhóm đang mở | PRD |
| W5 | Đóng Nhóm đã Received mà không cần xử lý (PRD §14 câu 16): chưa có nút | PRD |
| W6 | Hạn đọc 4 giờ theo đồng hồ hay giờ làm việc (câu 33), ảnh hưởng nhãn "quá hạn đọc" | PRD |
| W7 | Một người giữ cả Admin và Cán bộ phường (câu 46): chưa thiết kế đổi vai trò | PRD |
| W8 | Route Lãnh đạo xem Hàng chờ và Nhóm nguy hại là giả định (chot quyết định 35) | Kiến trúc |
| W9 | Chặn tiếp nhận khi còn Đề xuất gom chờ duyệt (epics 4.x hiểu) | Epics |
| W10 | Ảnh `capture` trên web: thời điểm là lúc tải lên, vị trí từ Geolocation trình duyệt; từ chối Geolocation thì cho gửi không? | PRD (NFR-7), kiến trúc |
| W11 | Danh sách chỉ số dashboard và thư viện biểu đồ (epics 10.8 Cần chốt) | Epics, đội dự án |
| W12 | Nhãn trạng thái Web (§5) chờ chủ dự án duyệt | Chủ dự án |
| W13 | Gợi ý sửa Loại theo Nhãn ảnh có thể phải ẩn nếu sai nhiều (câu 30) | PRD |
| W14 | Lãnh đạo không thấy dải Cảnh báo đỏ và không có thông báo (FR-61 giả định, câu 33) | PRD |
