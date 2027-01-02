---
name: WRMS Mini App Người dân, Web cán bộ và app Flutter Cán bộ phòng ban
status: final
created: 2026-11-22
updated: 2026-12-29
design: DESIGN.md
sources:
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/addendum.md
  - _bmad-output/planning-artifacts/epics.md
  - _bmad-output/planning-artifacts/sprint-change-proposal-2026-11-22.md
  - _bmad-output/planning-artifacts/sprint-change-proposal-2026-12-24.md
  - _bmad-output/planning-artifacts/sprint-change-proposal-2026-12-29.md
  - _bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md
  - _bmad-output/planning-artifacts/research/domain-phong-ban-ubnd-phuong-hoa-xuan-2026-10-29/research.md
  - _bmad-output/planning-artifacts/chot-2026-10-29.md
  - _bmad-output/planning-artifacts/de-xuat-phan-luong-2026-10-29.md
  - apps/mobile/README.md
  - _bmad-output/planning-artifacts/gioi-thieu-he-thong.md
  - _bmad-output/planning-artifacts/report1-section6.md
---

# WRMS — EXPERIENCE.md (Zalo Mini App cho Người dân, Web cho cán bộ, app Flutter cho Cán bộ phòng ban)

> **Phạm vi.** Spine này phủ ba bề mặt: Zalo Mini App cho Người dân; Web cho Admin, Cán bộ phường (gồm Cán bộ phụ trách) và Lãnh đạo; app Flutter trên Android cho Cán bộ phòng ban. Từ Foundation tới Open Questions, phần Web nằm ở tiểu mục `### Web` (hoặc `### Web — …`) và phần app Flutter ở tiểu mục `### Mobile` (hoặc `### Mobile — …`) cuối mỗi section, phần Mobile đứng sau phần Web; hành trình Web (UJ-2, UJ-5, UJ-7, UJ-9, UJ-10 và các nhánh phụ) và hành trình Mobile (UJ-3, UJ-4, UJ-9 nhánh 1, nhánh của chị Thu và các nhánh phụ) nằm ở § Key Flows.
>
> **Spine thắng hình.** Khi spine mâu thuẫn với Figma, mock hay wireframe, spine thắng.

## Tham chiếu hình

Mọi hình nằm ở bảng này; các mục khác chỉ ghi mã (F01, WF-IA...). Hình component ở `DESIGN.md` § Components.

| Mã | Hình | Link | Dùng ở |
| --- | --- | --- | --- |
| Figma | File "WRMS — Zalo Mini App Người dân" | [file Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC) | — |
| S-Gửi | Section 1 · Gửi phản ánh (13 frame, F01-F13) | [18:214](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) | IA, State Patterns, Key Flows |
| S-Theo dõi | Section 2 · Theo dõi (12 frame, F20-F31) | [21:423](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423) | IA, State Patterns, Key Flows |
| S-320 | Section Kiểm reflow 320 (3 frame) | [23:2](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2) | Responsive & Platform |
| Foundations | Trang biến, kiểu chữ, icon | [2:2](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2) | `DESIGN.md` |
| Components | Trang component | [2:3](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) | `DESIGN.md` § Components |
| F01 | Trang chủ | [18:215](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-215) | IA 1; UJ-1 |
| F02 | Trang chủ — lần đầu | [18:216](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-216) | State Trang chủ rỗng; 1a |
| F03 | Trang chủ — có bản nháp | [18:217](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-217) | State Trang chủ bản nháp; 1b |
| F04 | Đăng ký 1/2 | [18:218](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-218) | IA 2a; 1a |
| F05 | Đăng ký 2/2 | [18:219](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-219) | IA 2b; 1a |
| F06 | B1 Loại | [18:220](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-220) | IA 3; UJ-1 |
| F07 | B2 Ảnh + mô tả | [18:221](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-221) | IA 4; UJ-1 |
| F08 | B2 — ảnh lỗi tải | [18:222](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-222) | State B2 |
| F09 | B3 Vị trí | [18:223](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-223) | IA 5; UJ-1 |
| F10 | B3 — ngoài phường | [18:224](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-224) | State B3 |
| F11 | B4 Xem lại | [18:225](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-225) | IA 6; UJ-1 |
| F12 | B4 — mất mạng | [18:226](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-226) | State B4; 1b |
| F13 | Xác nhận đã nhận | [18:227](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-227) | IA 7; UJ-1 |
| F20 | Thông báo | [21:424](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-424) | IA 8; 1d |
| F21 | Phản ánh của tôi | [21:493](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-493) | IA 9; 1c |
| F22 | Chi tiết — Đã xử lý xong | [21:634](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-634) | IA 10; UJ-1 #10 |
| F23 | Chi tiết — Đã chấm sao | [21:779](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-779) | UJ-1; 1c |
| F24 | Chi tiết — Đang xử lý | [21:873](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-873) | Chi tiết phản ánh theo trạng thái |
| F25 | Chi tiết — Cần bổ sung thông tin | [21:959](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-959) | Chi tiết theo trạng thái; 1d |
| F26 | Trả lời Yêu cầu bổ sung | [22:1125](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1125) | IA 11; Chi tiết theo trạng thái; 1d |
| F27 | Chi tiết — Không được tiếp nhận | [22:1164](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1164) | Chi tiết theo trạng thái; 1d |
| F28 | Chi tiết — Ngoài thẩm quyền | [22:1243](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1243) | Chi tiết theo trạng thái; UJ-8 |
| F29 | Chi tiết — Có chất thải nguy hại | [22:1350](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1350) | Chi tiết theo trạng thái; UJ-9 |
| F30 | Hồ sơ | [22:1465](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1465) | IA 12; 1e |
| F31 | Xem ảnh | [22:1527](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1527) | `image-viewer` |
| F22-320 | Chi tiết — Đã xử lý xong · 320 | [23:3](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-3) | Responsive & Platform |
| F09-320 | B3 Vị trí · 320 | [23:149](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-149) | Responsive & Platform |
| F29-320 | Chi tiết — Có chất thải nguy hại · 320 | [23:222](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-222) | Responsive & Platform |
| WF-IA | Sơ đồ IA, low-fi | [`wireframes/ia-2026-11-22.excalidraw`](wireframes/ia-2026-11-22.excalidraw) | IA |
| WF-Luồng | Wireframe luồng gửi và theo dõi phản ánh, low-fi | [`wireframes/flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw) | State Patterns, Key Flows |
| MA-Trạng thái phụ | Mini App: 27 trạng thái của § State Patterns chưa có frame Figma (S01–S27): đăng nhập ngầm đang chạy và thất bại, Trang chủ lỗi, 2a từ chối chia sẻ số và token hết hạn, 2b nội dung đồng ý vừa đổi, B1 chưa chọn, B2 rỗng, từ chối quyền ảnh, đang tải ảnh, vừa bỏ ảnh, `UPLOAD_EXPIRED`, B3 đang lấy vị trí, chưa có vị trí, có ghim với nút điều khiển ghim, bản đồ lỗi (hai biến thể), B4 còn ảnh đang tải (dòng xem lại có ảnh nhỏ, bản đồ nhỏ) và nội dung đồng ý đổi, Chi tiết một ảnh lỗi, Trả lời rỗng và yêu cầu đã đóng, Thông báo rỗng, tải thêm lỗi, Hồ sơ chưa đăng ký, sửa họ tên lỗi, Cỡ chữ Lớn; khung 375 × 812, HTML thay Figma, dựng 28/11, chưa duyệt | [`mockups/mini-app-trang-thai-phu.html`](mockups/mini-app-trang-thai-phu.html) | State Patterns, Key Flows 1a, 1b, 1d, 1e; Copy Deck (Chuỗi lấy từ mock 28/11, Mini App) |
| Mock | Bốn hướng hình ảnh | [`mockups/directions-mini-app.html`](mockups/directions-mini-app.html) | `DESIGN.md` |
| W-Mật độ | Web: hai mật độ cho Hàng chờ của Admin (1366 × 768) và hai sắc đỏ của dải Cảnh báo đỏ | [`mockups/web-density-options.html`](mockups/web-density-options.html) | Web: Responsive & Platform, Key Flows UJ-2; `DESIGN.md` |
| W-Hàng chờ | Web: Web-4 Hàng chờ của Admin, lúc không có Cờ Chờ xác nhận (A) và lúc có Cờ, dải Cảnh báo đỏ hiện (B); chia ba khu theo trạng thái, có Nhóm ghim và Nhóm đã chuyển (C, thêm 23/12, chưa duyệt); khung 1366, vạch đứt ở 768px | [`mockups/web-hang-cho.html`](mockups/web-hang-cho.html) | Web: Information Architecture, Component Patterns (`web-split-view`, `web-action-panel`, `web-alert-band`), State Patterns, Key Flows UJ-2, UJ-9 |
| W-Chi tiết Nhóm | Web: Web-6 của Cán bộ phụ trách, Nhóm Đang xử lý với Nhiệm vụ Chờ nghiệm thu và Nhiệm vụ quá hạn (A); Nhóm Đã tiếp nhận, bước Phân luồng và giao đang mở (B). Sửa 24/12, chưa duyệt: bỏ Nhóm xử lý; mục Nhiệm vụ có Mốc đã báo Công ty môi trường (A); ô Người nhận (B) | [`mockups/web-chi-tiet-nhom.html`](mockups/web-chi-tiet-nhom.html) | Web: Component Patterns (`web-page-header`, `web-action-panel`, `web-routing-table`), State Patterns (Chi tiết Nhóm theo trạng thái), Key Flows UJ-2 #8–10, UJ-5 #1, UJ-7 |
| W-Nghiệm thu | Web: Web-7 `web-compare` ở lần nộp 2 (A); hộp `web.modal.return` mở trên lần nộp 1 (B). Sửa 24/12, chưa duyệt: đầu màn ghi Người nhận; Các lần nộp trước có dòng Người đi cùng (A) | [`mockups/web-nghiem-thu.html`](mockups/web-nghiem-thu.html) | Web: Component Patterns (`web-compare`, `web-modal`), Interaction Primitives (Nghiệm thu), Key Flows UJ-5, nhánh UJ-3 |
| W-Đăng nhập | Web: Web-1 Đăng nhập lúc thường (A) và lúc sai 5 lần (B); Web-2 Đổi mật khẩu lần đầu, lỗi nhập lại (C); Web-3 Hồ sơ của Cán bộ phường (D) | [`mockups/web-dang-nhap-ho-so.html`](mockups/web-dang-nhap-ho-so.html) | Web: Information Architecture (Web-1, Web-2, Web-3), Component Patterns (`web-login`), Copy Deck |
| W-Tất cả Nhóm | Web: Web-5 của Admin, bảng có dữ liệu (A) và lọc rỗng (B) | [`mockups/web-tat-ca-nhom.html`](mockups/web-tat-ca-nhom.html) | Web: Information Architecture (Web-5), Component Patterns (`web-table`), State Patterns |
| W-Cần xử lý | Web: Web-8 màn đầu của Cán bộ phường, ba khối có dữ liệu và khối mời bật thông báo (A); rỗng (B) | [`mockups/web-can-xu-ly.html`](mockups/web-can-xu-ly.html) | Web: Information Architecture (Web-8), Component Patterns (`web-list-row`, `web-alert-band` khối mời), Key Flows UJ-5 #1, UJ-7 #2 |
| W-Nhóm của tôi | Web: Web-9, bảng các Nhóm mình phụ trách | [`mockups/web-nhom-cua-toi.html`](mockups/web-nhom-cua-toi.html) | Web: Information Architecture (Web-9), Component Patterns (`web-table`) |
| W-Nhiệm vụ | Web: Web-10 của Cán bộ phường, bốn chip lọc (A); của Lãnh đạo, màn đầu, chỉ xem (B). Sửa 24/12, chưa duyệt: cột Đã báo Công ty môi trường; bỏ dòng phụ Trưởng nhóm | [`mockups/web-nhiem-vu.html`](mockups/web-nhiem-vu.html) | Web: Information Architecture (Web-10), Component Patterns (`web-table`, `web-filter-chips`), Key Flows UJ-7, UJ-10 |
| W-Nhóm nguy hại | Web: Web-11 của Admin, dải Cảnh báo đỏ hai Cờ, chip Chờ xác nhận và Đã xác nhận | [`mockups/web-nhom-nguy-hai.html`](mockups/web-nhom-nguy-hai.html) | Web: Information Architecture (Web-11), Component Patterns (`web-alert-band`, `web-filter-chips`, `web-hazard-tag`), Key Flows UJ-9 |
| W-Thông báo | Web: `web-notification-popover` mở trên Cần xử lý (A); Web-12 trang Thông báo (B) | [`mockups/web-thong-bao.html`](mockups/web-thong-bao.html) | Web: Information Architecture (Web-12), Component Patterns (`web-notification-popover`) |
| W-Tổng quan | Web: Web-13 của Lãnh đạo, năm `web-stat-card`, một biểu đồ cột, một biểu đồ ở dạng bảng (A); của Admin, màn đầu sau đăng nhập, có hàng "Việc đang chờ Admin" (B, thêm 24/12, chưa duyệt) | [`mockups/web-tong-quan.html`](mockups/web-tong-quan.html) | Web: Information Architecture (Web-13), Component Patterns (`web-stat-card`, `web-chart`), Key Flows UJ-10 |
| W-Bản đồ | Web: Web-14, bộ lọc, bản đồ giữ chỗ, danh sách điểm bên dưới (A, Cán bộ phường); Phản ánh bị từ chối theo Khu vực (B, Lãnh đạo) | [`mockups/web-ban-do.html`](mockups/web-ban-do.html) | Web: Information Architecture (Web-14), Component Patterns (`web-map`) |
| W-Quản trị | Web: Web-15 → Web-21 của Admin, menu Quản trị mở cấp hai; thêm chi tiết Phản ánh đang ẩn (6b) và sau khi mở lại (6c) | [`mockups/web-quan-tri.html`](mockups/web-quan-tri.html) | Web: Information Architecture (Web-15 → Web-21), Component Patterns (`web-table`), Copy Deck |
| W-Hộp thoại | Web: mười ba khung `web-modal`: Tiếp nhận và chuyển, Từ chối Phản ánh, Đóng Ngoài thẩm quyền, Giao lại, Xét lý do từ chối, Gửi Yêu cầu bổ sung (kèm khung 6b sắp hết phiên khi hộp đang mở), Đăng nhập lại (kèm khung 7b Đăng xuất khi còn chữ chưa gửi), Tạo tài khoản, `message` thành công, Sửa cài đặt (kèm khung 10b nội dung đồng ý), Khóa tài khoản, Đặt lại mật khẩu, Xóa quy tắc phối hợp | [`mockups/web-hop-thoai.html`](mockups/web-hop-thoai.html) | Web: Information Architecture (Hộp và biểu mẫu trong màn), Component Patterns (`web-modal`), Copy Deck |
| W-Hộp thoại bổ sung | Web: hai mươi khung `web-modal` còn lại của IA: Xác nhận Cờ và chuyển (Admin, lỗi chưa chọn người), Gắn Cờ nguy hại (Admin, lỗi lý do trống), Gộp vào Nhóm khác, Tách khỏi Nhóm, Sửa Loại phản ánh, Chuyển lại quyền phụ trách, Xác nhận Cờ (Cán bộ phụ trách), Thu hồi, Đổi Hạn chót (lỗi Hạn chót đã qua), Ghi đã báo, Ghi kết quả (lỗi ghi chú trống), Bỏ ghi chú khi rời `web-compare`, Sửa tài khoản, Thêm Lĩnh vực (lỗi mã trùng), Đổi tên hiển thị, Sửa Đơn vị xử lý (lỗi 409), Ẩn Đơn vị, Thêm quy tắc phối hợp, Đơn vị chủ trì mặc định, Sửa khung giờ đêm (lỗi giờ sai dạng); dựng 28/11, chưa duyệt | [`mockups/web-hop-thoai-bo-sung.html`](mockups/web-hop-thoai-bo-sung.html) | Web: Information Architecture (Hộp và biểu mẫu trong màn), Component Patterns (`web-modal`), Copy Deck (Chuỗi lấy từ mock 28/11) |
| Figma Web (dở dang) | Trang "Mini App — 320 · Web — 1366", Section "Web — 1366": Web-1 A/B, Web-2, Web-3; component Web ở trang Components, "Section — Web" | [file Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC) (node-id của Section Web thêm khi có lượt MCP) | Chưa dùng làm nguồn; mock HTML là hình chuẩn của Web. Lỗi đã biết: chữ Value của `web/input` căn giữa (memlog 27/11) |
| M-Cần xử lý | Mobile: Mobile-4 Cần xử lý lúc có sóng (A) và lúc mất sóng, kênh An toàn tắt (B); khung Android 360 × 800dp | [`mockups/mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) | Mobile: Information Architecture, Component Patterns, State Patterns, Key Flows UJ-3; `DESIGN.md` |
| M-Chi tiết | Mobile: Mobile-6 Đang xử lý, đầu màn (A) và đã cuộn (A'); Tạm dừng (B). Sửa 24/12, chưa duyệt: khối Công ty môi trường (A); bỏ khối Nhóm xử lý (A'); dải đỏ có dòng gọi dừng và nút gọi (B) | [`mockups/mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) | Mobile: Component Patterns, State Patterns, Key Flows UJ-3, UJ-9 nhánh 1; `DESIGN.md` |
| M-Camera | Mobile: Mobile-8 chế độ Minh chứng, đã có vị trí (A) và chưa có vị trí (B) | [`mockups/mobile-camera.html`](mockups/mobile-camera.html) | Mobile: Component Patterns, State Patterns, Key Flows UJ-3; `DESIGN.md` |
| M-Chờ gửi | Mobile: Mobile-9 Nộp Minh chứng (A), Mobile-6 có Minh chứng chờ gửi (B) và đã gửi (C). Sửa 24/12, chưa duyệt: mục Người đi cùng (A); khối Công ty môi trường (B, C) | [`mockups/mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) | Mobile: Component Patterns, State Patterns, Key Flows UJ-3; `DESIGN.md` |
| M-Đăng nhập | Mobile: Mobile-1 thường (A), sai mật khẩu (B), tài khoản bị khóa (B2); Mobile-2 bắt buộc có lỗi theo trường (C), Back hiện `mobile.err.password-required` (D); Mobile-13 có bản nháp (E) và không có (E2) | [`mockups/mobile-dang-nhap.html`](mockups/mobile-dang-nhap.html) | Mobile: Information Architecture, Component Patterns (`mobile-login`), State Patterns, Copy Deck |
| M-Quyền | Mobile: Mobile-3 Bật thông báo lần đầu (A); Mobile-14 lần đầu xin quyền (B), máy ảnh bị từ chối vĩnh viễn (C), vị trí gần đúng (D) | [`mockups/mobile-quyen.html`](mockups/mobile-quyen.html) | Mobile: Component Patterns (`mobile-permission-explainer`), State Patterns, Copy Deck |
| M-Nhiệm vụ | Mobile: Mobile-5 có dữ liệu (A), một chip bật và lọc rỗng (B); Mobile-7 sheet từ chối, ô trống và nút khóa (C), chạm nút khóa (D) | [`mockups/mobile-nhiem-vu.html`](mockups/mobile-nhiem-vu.html) | Mobile: Component Patterns (`mobile-filter-chips`, `mobile-task-row`, `mobile-decline-sheet`), State Patterns, Key Flows UJ-4 |
| M-Báo nguy hại | Mobile: Mobile-10 biểu mẫu (A); Mobile-6 sau khi gửi lúc mất sóng, báo cáo chờ gửi (B) | [`mockups/mobile-bao-nguy-hai.html`](mockups/mobile-bao-nguy-hai.html) | Mobile: Interaction Primitives (Báo chất thải nguy hại), State Patterns, Key Flows UJ-9 nhánh 1 |
| M-Thông báo, Hồ sơ | Mobile: Mobile-11 có dòng chưa đọc (A), rỗng (B); Mobile-12 thường (C), đang sửa họ tên (D) | [`mockups/mobile-thong-bao-ho-so.html`](mockups/mobile-thong-bao-ho-so.html) | Mobile: Information Architecture, State Patterns (Hồ sơ), Copy Deck |

- **WF-IA:** hàng bốn tab (Trang chủ, Phản ánh của tôi, Thông báo, Hồ sơ), khối "Chồng luồng gửi (từ Trang chủ)", khối "Chồng chi tiết (từ Trang chủ, Phản ánh của tôi hoặc Thông báo)", khối "Yếu tố xuyên suốt" (Bản nháp khi mất mạng, Chặn ngoài ranh giới phường, Lỗi tải ảnh từng ảnh).
- **WF-Luồng:**
  - "HÀNG 1 — UJ-1: gửi phản ánh" (UJ-1 #2-#8, 1a, 1b): khung "Trang chủ", "Gửi phản ánh — Loại", "Gửi phản ánh — Ảnh và mô tả", "Gửi phản ánh — Vị trí", "Gửi phản ánh — Xem lại", "Đã nhận phản ánh"; hàng phụ bên dưới: "Đăng ký lần đầu" (1a, vẽ một màn), "Vị trí — ngoài phường" (nhánh lỗi UJ-1), "Gửi — không có mạng" (1b).
  - "HÀNG 2 — theo dõi" (UJ-1 #9-#10, 1c): khung "Thông báo", "Chi tiết phản ánh" (nhãn CLIMAX — UJ-1 #10), "Phản ánh của tôi".
  - "HÀNG 3 — Chi tiết phản ánh ở các trạng thái khác" (1d, UJ-8 anh Khoa, UJ-9): khung Bị từ chối, Ngoài thẩm quyền, Có chất thải nguy hại, Có Yêu cầu bổ sung, Trả lời.
  - Chưa có khung cho: đăng nhập ngầm đang chạy, 2a/2b tách đôi, từ chối quyền ảnh, hàng ảnh lỗi dưới lưới, nút điều khiển ghim, ảnh tải lỗi ở Chi tiết, nhánh 1e. Từ 28/11 các trạng thái này (trừ 2a/2b tách đôi, đã có F04, F05) có hình ở MA-Trạng thái phụ.
- Hai wireframe vẽ trước các quyết định 23/11, chưa kiểm bằng mắt. Câu chữ trong ngoặc vuông ở wireframe là câu chờ duyệt; câu dùng để dựng nằm ở § Copy Deck.
- **Mock:** chỉ hướng B "Giấy kem" (lớp `.dir-b`) được chọn. Hướng bị loại: A Công vụ (dải đỏ đặc, họa tiết bậc thang), C Mù tạt ấm (mảng vàng lớn, bóng, nút viên thuốc, chữ 800), D Phiếu hồ sơ (khung hai nét, chữ hoa, họa tiết thoi).

**Lệch so với hình, spine thắng:**

- Đánh giá sao là một khối trong Chi tiết, không phải màn riêng (WF-IA vẽ riêng).
- Đăng ký lần đầu là hai màn, không có ô họ tên (WF-Luồng vẽ một khung "Đăng ký lần đầu"; quyết định 23/11, khớp `epics.md` Story 1.9).
- Thanh tab ẩn ở Xác nhận đã nhận (WF-Luồng vẽ có; F13 không có tab).
- Nhãn tab thứ hai là "Phản ánh" (WF-IA vẽ "Phản ánh của tôi").
- Chân wizard chỉ có nút Tiếp hoặc Gửi; quay lại bằng nút trên thanh đầu trang (WF-Luồng B2-B4 vẽ thêm nút Quay lại ở chân).
- Nút gọi ghi số kèm chức năng và xếp một cột (WF-Luồng "Gọi 115", "Gọi 114" cạnh nhau).
- Chi tiết Ngoài thẩm quyền dùng câu cố định không xưng hô (WF-Luồng "Bạn có thể liên hệ 1022").
- Nhãn "Bị từ chối", "Lý do từ chối" trong mock và wireframe thay bằng "Không được tiếp nhận", "Lý do".
- Figma dùng Inter làm font đại diện; app thật dùng font hệ thống.

**Web.** Cả 21 màn Web có mock HTML, khung 1366, light mode: ba mock key screen W-Hàng chờ, W-Chi tiết Nhóm, W-Nghiệm thu (duyệt 23/11) và mười một file thêm ngày 27/11 (W-Đăng nhập đến W-Hộp thoại), dựng thay Figma vì tài khoản Figma hết lượt gọi MCP (memlog 27/11). Ảnh và bản đồ là hình giữ chỗ vẽ bằng token; họ tên đầy đủ và địa chỉ là nội dung mẫu, thống nhất giữa các file (Admin Trần Thị Hà, Cán bộ phường Trần Văn Minh, Lãnh đạo Nguyễn Thị Phương). Số đo mock tự chọn ghi `[ASSUMPTION]` trong chú thích đầu `<style>` của từng file, chốt khi dựng Figma. Mọi mock đặt `header` trước `nav` trong DOM theo Accessibility Floor. Mock là hình, không phải mã mẫu: điều khiển vẽ phỏng bằng `span` (radio, checkbox, nút phóng to bản đồ) FE dựng bằng `Radio`, `Checkbox`, `Button` của Ant Design; id trong mock chỉ để nối nhãn trong một khung, FE không chép id cứng. Figma Web mới có Web-1 đến Web-3 và bộ component, chưa dùng làm nguồn. Mọi `web-modal` ở IA (Hộp và biểu mẫu trong màn) đều có hình từ 28/11: mười ba ở W-Hộp thoại, Trả lại ở W-Nghiệm thu, hai mươi ở W-Hộp thoại bổ sung (chưa duyệt; thay quyết định G2 27/11 "chỉ đặc tả ở Copy Deck" cho các hộp Quản trị). Biểu mẫu trong bước của `web-action-panel` không thuộc đợt này. W-Mật độ là hình chọn mật độ, không phải mock màn.

- **W-Mật độ:** khung "A · Gọn" (chữ thân 14px, nút và ô lọc cao 32px, bo 6px, gần mặc định Ant Design) bị loại. Khung "B · Thoáng" (16px, 44px, bo 12px, gần Mini App) được chọn rồi phát triển theo Apple HIG (memlog 23/11). Hai sắc đỏ của dải Cảnh báo đỏ đặt cạnh nút chính: chọn `{colors.status-rejected}`, loại #9F1239.
- **Lệch so với W-Mật độ, spine thắng** (danh sách duy nhất; `DESIGN.md` trỏ về đây; giá trị của spine ghi bằng token, giá trị của mock ghi số):
  - Sider rộng `{components.web-layout.siderWidth}`, thu gọn `{components.web-layout.siderCollapsedWidth}` (mock vẽ 220px). Mục menu cao `{components.web-menu.itemHeight}` (mock 48px).
  - Tiêu đề trang `{typography.h1}` (mock 16px); tiêu đề Nhóm ở khung chi tiết `{typography.web-heading}` (mock 24px). Dòng danh sách cao theo nội dung (mock 88px), có ảnh nhỏ đầu dòng (mock không vẽ).
  - Khung chi tiết của Hàng chờ có `web-action-panel` với các bước theo trạng thái Nhóm, đứng trên phần hiện trường; mock chỉ vẽ Phản ánh đại diện, Mức gợi ý và một hàng nút.
  - Dòng đang chọn vẽ vạch trái bằng `border` (mock dùng `box-shadow: inset`).
  - Nút đóng Nhóm ghi "Đóng Ngoài thẩm quyền…" (mock B ghi "Ngoài thẩm quyền…", mock A ghi "Đóng: Ngoài thẩm quyền…") `[ASSUMPTION]`.
  - Thanh đầu trang ghi họ tên và vai trò của tài khoản, không xưng hô (mock ghi "Chị Hà · Admin").
  - Bộ lọc Hàng chờ đủ bốn tiêu chí của FR-13: Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý (mock vẽ ba ô).

**Mobile.** App Flutter chưa có Figma hay wireframe. Bốn mock HTML (M-Cần xử lý, M-Chi tiết, M-Camera, M-Chờ gửi) vẽ các màn quyết định bố cục, khung Android 360 × 800dp, light mode; chủ dự án duyệt ngày 23/11 (memlog 23/11; Open Questions MB23, đã giải quyết). Ảnh và bản đồ trong mock là hình giữ chỗ vẽ bằng token. Mười màn còn lại (Mobile-1, 2, 3, 5, 7, 10, 11, 12, 13, 14) có mock HTML từ 28/11 (M-Đăng nhập, M-Quyền, M-Nhiệm vụ, M-Báo nguy hại, M-Thông báo, Hồ sơ), dựng theo `.working/prompt-mobile-mocks.md`, chưa duyệt; số đo và chuỗi tự chọn ghi `[ASSUMPTION]` trong chú thích đầu `<style>` của từng file (Sổ giả định A51). Cả 14 màn Mobile đều có hình; hình component ở `DESIGN.md` § Components, tiểu mục Mobile. Ngoài bảng trên, tiểu mục Mobile ghi link mock ngay tại chỗ dùng. Lúc duyệt, mock khớp spine; chi tiết nhỏ mock có vẽ nhưng chưa chốt thì ghi `[ASSUMPTION]` (Sổ giả định A45–A49), chốt khi dựng Figma.

## Tóm tắt nhanh

- **Ba việc của Người dân:** gửi phản ánh qua wizard 4 bước (B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi); theo dõi tới khi xong qua Thông báo, Phản ánh của tôi và Chi tiết; trả lời Yêu cầu bổ sung khi cán bộ hỏi và chấm sao khi phản ánh đã xử lý xong.
- **Màn đỉnh:** Chi tiết phản ánh Đã xử lý xong, ảnh lúc gửi và ảnh sau xử lý đặt cạnh nhau (UJ-1 #10, F22).
- **Ràng buộc lớn nhất:** Mini App chạy trong webview Zalo, mới chạy trên một iPhone, chưa quan sát Android; mọi quyền Zalo phải có lời giải thích trước hộp hỏi quyền, nếu không Zalo từ chối xét duyệt.
- **Web, ba vai trò:** Admin duyệt Hàng chờ (Đề xuất gom, Ảnh bị gắn cờ, Loại phản ánh, Từ chối Phản ánh), Tiếp nhận và chuyển mỗi Nhóm cho một Cán bộ phường, xử lý Cờ nguy hại trên Nhóm ở Submitted và quản trị hệ thống. Cán bộ phụ trách bắt đầu ở "Cần xử lý": đặt Mức cuối, giao Nhiệm vụ qua bảng Gợi ý phân luồng, nghiệm thu, thu hồi và giao lại, xử lý Nhóm nguy hại. Lãnh đạo chỉ xem: Nhiệm vụ toàn phường với ba mốc theo dõi, không có nút nào.
- **Màn đỉnh của Web:** Hàng chờ chia đôi ngay sau Tiếp nhận và chuyển (UJ-2); dải Cảnh báo đỏ tắt khi xác nhận Cờ, rồi Kết thúc xử lý nguy hại ghi trên điện thoại (UJ-9); màn Nghiệm thu `web-compare` khi Duyệt (UJ-5); Nhiệm vụ lọc quá hạn (UJ-7); Nhiệm vụ lọc "chưa đọc" của Lãnh đạo (UJ-10).
- **Ràng buộc lớn nhất của Web:** khung thiết kế 1366px và mọi màn reflow tới 320px, nhưng chỉ màn của Cán bộ phường phải dùng được trên trình duyệt điện thoại, kể cả chụp ảnh hiện trường; dải Cảnh báo đỏ chỉ đến qua truy vấn định kỳ (chu kỳ chưa có giá trị, W2), không có kênh ngoài web.
- **Mobile, một vai trò:** Cán bộ phòng ban dùng app Flutter trên Android ở hai bối cảnh: văn phòng (đọc Chi tiết Nhiệm vụ, Nhận hoặc Từ chối, gọi Công ty môi trường với việc dọn rác) và hiện trường (chụp và nộp Minh chứng, báo chất thải nguy hại). Mở app vào "Cần xử lý"; thông báo đẩy mở thẳng Chi tiết Nhiệm vụ. Người đi cùng không dùng Nhiệm vụ đó trên app; họ chỉ nhận thông báo Tạm dừng.
- **Màn đỉnh của Mobile:** (1) Chi tiết Nhiệm vụ lúc Minh chứng chờ gửi tự gửi xong khi có sóng, chip sang Chờ nghiệm thu (UJ-3 #7); (2) Chi tiết Nhiệm vụ ngay khi bấm gửi báo chất thải nguy hại, kể cả lúc chưa có sóng: dải đỏ "Dừng xử lý, không tiếp xúc chất thải" hiện và mọi nút biến mất (UJ-9 nhánh 1 #4).
- **Ràng buộc lớn nhất của Mobile:** hiện trường sóng yếu, ngoài nắng, một tay; Minh chứng và báo nguy hại giữ nháp trên máy, tự gửi lại còn chờ kiến trúc (MB1, MB2); bản đọc Cần xử lý và Chi tiết lưu trên máy để mở được lúc mất sóng (MB24); thông báo đẩy có thể tắt im lặng nên app tải lại khi về tiền cảnh; máy ảnh trong app, không thư viện ảnh, Minh chứng bắt buộc vị trí lúc chụp; APK cài tay, app cũ gặp 426 thì bị chặn.

## Foundation

- **Bề mặt:** Zalo Mini App, chạy trong webview của Zalo trên điện thoại, chỉ cho Người dân (`RESIDENT`). Không có app riêng, không có web cho Người dân.
- **Thư viện:** zmp-ui 1.11 trên React 18.2, Vite 5.4; zmp-sdk 2.53 cho API của Zalo (`getAccessToken`, `getPhoneNumber`, `getLocation`, `chooseImage`, `nativeStorage`). Mọi lời gọi zmp-sdk nằm trong `apps/mini-app/src/zalo`. Icon từ một bộ mã nguồn mở MIT/ISC (ví dụ Lucide), chỉ nhúng icon dùng tới.
- **Gói app** ≤ 10 MB, mỗi file ≤ 3 MB (CI chặn): không web font, không ảnh minh họa nặng; icon SVG nhỏ; thư viện bản đồ tính vào gói (`ARCHITECTURE-SPINE.md` R2; S6, spike bản đồ trong webview, xem `map-pin`).
- **Nhận diện hình ảnh:** [`DESIGN.md`](DESIGN.md). Spine này chỉ đặc tả phần hành vi lệch khỏi mặc định của zmp-ui; component nào không nêu thì giữ hành vi zmp-ui.
- **Phiên:** vào ngầm bằng tài khoản Zalo (`getAccessToken`, backend gọi Zalo Graph). Không màn đăng nhập, không mật khẩu, không SMS. Mất token hoặc backend trả 401 thì đăng nhập lại ngầm.
- **Phạm vi dữ liệu: Người dân chỉ thấy phản ánh của mình.** Đây là nơi duy nhất ghi quy tắc này; các mục khác trỏ về đây. Không thấy ảnh, mô tả của Người gửi khác cùng Nhóm; không thấy tên cán bộ, Đơn vị xử lý, nội dung Nhiệm vụ (FR-31).
- **Ngôn ngữ:** chỉ tiếng Việt. Giờ hiển thị theo giờ Việt Nam.
- **Thông báo:** không có thông báo đẩy ở v1. Người dân thấy thông báo khi mở Mini App; huy hiệu tab và dòng chưa đọc ở Trang chủ là kênh duy nhất (FR-32).
- **Chế độ màu:** chỉ light mode. Khai báo bảng màu sáng; không theo dark mode của hệ thống hay của Zalo (memlog).
- **Nguồn viết tắt:** FR, NFR và §… thuộc `prd.md`; Story x.y thuộc `epics.md`; AD, S, M, R thuộc `ARCHITECTURE-SPINE.md`.
- **Thuật ngữ của spine.** *Người dân*: người dùng cuối. *Chủ dự án*: người duyệt quyết định và câu chữ. *Đội dự án*: đội phát triển (khác *Nhóm*, thuật ngữ PRD). *Backend*: máy chủ WRMS. *Nhãn đọc*: tên mà trình đọc màn hình (VoiceOver, TalkBack) đọc ra, đặt bằng `aria-label`. *Vùng live*: vùng thông báo động (live region, `role="status"` hoặc `role="alert"`) mà trình đọc màn hình đọc khi nội dung đổi. *Bản nháp*: phản ánh chưa gửi lưu trên máy. *Câu chờ duyệt*: câu chữ chủ dự án chưa duyệt. Mã hình (Fxx, WF-…): § Tham chiếu hình. Id chuỗi (`home.title`…): § Copy Deck.

### Web

- **Bề mặt:** web cho Admin (`ADMIN`), Cán bộ phường (`WARD_OFFICER`; gọi là Cán bộ phụ trách khi nói về Nhóm được chuyển cho mình) và Lãnh đạo (`WARD_LEADER`). Chrome và Edge bản mới, khung thiết kế từ 1366px (NFR-7; Story 0.12). **Nơi duy nhất ghi cam kết điện thoại:** mọi màn của Cán bộ phường phải dùng được trên trình duyệt điện thoại, kể cả chụp ảnh hiện trường, và được kiểm trên máy thật (NFR-7). Màn của cả ba vai trò reflow tới 320 CSS px theo cùng điểm ngắt (Responsive & Platform); màn của Admin và Lãnh đạo không cam kết dùng được trên điện thoại (W3, đã chốt). Các mục khác trỏ về đây.
- **Thư viện:** React 19.3, Vite 8, React Router 8, Ant Design 6, TanStack Query 5 (`ARCHITECTURE-SPINE.md` Stack; Story 0.12). Mọi lời gọi API qua `packages/api-client`. Spine chỉ đặc tả phần lệch khỏi mặc định của Ant Design 6; theme ở `DESIGN.md` § Components, tiểu mục Web. Icon cùng bộ nét mảnh với Mini App; tên icon Lucide trong spine là ví dụ.
- **Phiên:** đăng nhập bằng tên đăng nhập và mật khẩu ở `web-login`; backend đặt cookie `HttpOnly`, `Secure`, `SameSite=Strict`, cùng origin với API (FR-2; NFR-5; AD-5; Story 1.3). Phiên hết sau 8 giờ không có request; web mở hộp đăng nhập lại và giữ trang đang mở (lệch Story 1.3 "web về màn hình đăng nhập"). Báo trước 2 phút và giữ phiên: State Patterns, Mọi màn (WCAG 2.2.1) `[ASSUMPTION]`. Sai mật khẩu 5 lần liên tiếp thì tài khoản bị chặn đăng nhập 15 phút (`LOGIN_LOCKED`). Tài khoản có cờ phải đổi mật khẩu chỉ thấy Web-2 (`PASSWORD_CHANGE_REQUIRED`). Đăng xuất ở menu tài khoản trên `web-header`.
- **Vai trò và phạm vi dữ liệu.** Nguồn duy nhất của quy tắc phạm vi trên Web; các mục khác trỏ về đây (NFR-4; AD-2, AD-3).
  - **Admin:** đọc toàn phường. Thao tác trên Nhóm ở Submitted; sau khi chuyển chỉ còn ba ngoại lệ luôn do Admin: gom, tách, gộp (FR-14); chuyển lại quyền phụ trách (FR-18); quyết định Ảnh bị gắn cờ, kể cả khi Nhóm ở Received hoặc In Progress (FR-15, chốt 22/11). Không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu (PRD §4; Story 4.3). Giả định một Admin (PRD §14 câu 46).
  - **Cán bộ phường:** chỉ thấy và thao tác trên Nhóm mình phụ trách, kể cả bản đồ, dashboard, Nhóm nguy hại; **không thấy Hàng chờ** (FR-18). Nhóm ngoài phạm vi trả 404 và hiện như Nhóm không tồn tại. Không tiếp nhận, không gom, tách, gộp, không quyết định Ảnh bị gắn cờ, không chuyển quyền, không đổi Phản ánh đại diện (`ARCHITECTURE-SPINE.md` M16); Nhóm gom sai thì báo Admin ngoài hệ thống.
  - **Lãnh đạo:** đọc toàn phường, không ghi: mọi route ghi trả 403, trừ đổi mật khẩu và họ tên của chính mình (FR-61; AD-3; Story 1.7). Web **ẩn hẳn** nút thao tác và ô nhập ngoài bộ lọc, không khóa xám; `web-header` ghi "Chỉ xem" cạnh vai trò; không dải, không chuông (Story 9.11, 12.11). Dữ liệu đang ẩn (mô tả, tọa độ, ảnh của Phản ánh bị từ chối) không được trả về (Story 9.11). Không xuất CSV, không mở lại dữ liệu ẩn. Route Lãnh đạo xem Hàng chờ và Nhóm nguy hại là giả định (W8).
  - **Cán bộ phòng ban** đăng nhập web: backend trả `WRONG_PLATFORM`, web nêu app đúng (`web.err.wrong-platform`; FR-2; AD-5 quy tắc 3).
  - Mỗi tài khoản đúng một vai trò; người giữ cả Admin và Cán bộ phường chưa có cách đổi vai trò (W7).
- **Thông báo theo vai trò** (FR-34; AD-10; Story 4.1, 9.8, 12.11, 12.22):

  | Vai trò | Thông báo trong web | Cảnh báo đỏ | Thông báo trình duyệt, âm báo |
  | --- | --- | --- | --- |
  | Admin | Không có danh sách; chỉ huy hiệu số Nhóm ở Submitted ở mục Hàng chờ (quyết định 53) | Mọi Cờ Chờ xác nhận của toàn phường | Có, sau khi bấm bật trong trang |
  | Cán bộ phường | Chuông, `web-notification-popover`, trang Thông báo. Không email, không SMS | Cờ Chờ xác nhận của Nhóm mình phụ trách | Có, sau khi bấm bật trong trang |
  | Lãnh đạo | Không | Không (W14) | Không |

- **Ngôn ngữ và giờ:** chỉ tiếng Việt; giờ Việt Nam (lưu UTC), dạng "14/11/2026 · 16:05" như `timeline`. Câu lỗi và thông báo do backend viết bằng tiếng Việt (NFR-7). Chuỗi mặc định của Ant Design và dayjs theo `locale` tiếng Việt (`DESIGN.md` § Components, Web — Ant Design 6 theme); câu lỗi của `Form` lấy từ Copy Deck; rà chuỗi tiếng Anh còn sót khi dựng.
- **Chế độ màu:** chỉ light mode, như Mini App.
- **Thuật ngữ và quy ước của tiểu mục Web.**
  - *Cán bộ*: người dùng của ba vai trò web. Mã màn Web-1 đến Web-21: bảng màn ở Information Architecture. W1 đến W15: Open Questions. Component `web-*`: hành vi ở Component Patterns, hình ở `DESIGN.md` § Components cùng tên. Id chuỗi `web.*`: Copy Deck.
  - *Tham chiếu*: tên mục không kèm tên tệp (ví dụ "State Patterns, Hàng chờ") trỏ tới tiểu mục Web của mục đó; tham chiếu tới phần Mini App ghi §.
  - *Nguồn quyết định*: quyết định UX không ghi nguồn khác là của chủ dự án ngày 23/11 (`.memlog.md`); `(override)` đánh dấu chỗ lệch tài liệu nguồn.
  - *Đang hiểu*: cách spine diễn giải một Story còn "Cần chốt".
  - *Một chỗ cho một quy tắc*: component ở Component Patterns, trạng thái ở State Patterns, luồng nhiều màn ở Interaction Primitives, tiếp cận chung ở Accessibility Floor, điểm ngắt ở Responsive & Platform, câu chữ ở Copy Deck, số đo và màu ở `DESIGN.md`; chỗ khác trỏ tới.

### Mobile

> **Trạng thái.** Phần Mobile chưa dựng được tới khi các câu chặn build MB1–MB5 và MB24 có câu trả lời. `status: final` ở frontmatter áp cho cả ba bề mặt. Với Mobile, `final` chỉ có nghĩa là spine đủ để dựng Figma (cả 14 màn có mock HTML, § Tham chiếu hình; bốn mock duyệt 23/11, mười mock còn lại vẽ 28/11 chưa duyệt), không có nghĩa mọi câu hỏi đã có câu trả lời.

- **Thuật ngữ và quy ước của tiểu mục Mobile.**
  - Mã màn Mobile-1 đến Mobile-14: bảng màn ở Information Architecture (Mobile-n là màn F-n của `.working/flutter-proposal.md`, khác với mâu thuẫn F-n của source-digest-flutter). MB1 đến MB28: Open Questions. W-n (W6, W12): Open Questions của phần Web. Component `mobile-*`: hành vi ở Component Patterns, hình ở `DESIGN.md` § Components cùng tên. Id chuỗi `mobile.*`: Copy Deck. Sổ giả định A20 đến A49: `DESIGN.md`.
  - *Tham chiếu*: tên mục không kèm tên tệp (ví dụ "State Patterns, Mọi màn") trỏ tới tiểu mục Mobile của mục đó; tham chiếu tới phần Mini App và tới mục chung đầu tệp (§ Tham chiếu hình) ghi §, tới phần Web ghi "phần Web".
  - *C-n*: ràng buộc suy luận đã duyệt (`.working/flutter-proposal.md` §1; bảng Ràng buộc C-1 đến C-13 ở dưới). *Mâu thuẫn F-n của source-digest-flutter*: mâu thuẫn hay khoảng trống F-n ở `.working/source-digest-flutter.md` §6.
  - *Nguồn quyết định*: quyết định UX không ghi nguồn khác là của chủ dự án ngày 23/11 (`.memlog.md`).
  - *Minh chứng chờ gửi*: bản nháp Minh chứng chỉ có trên máy (Story 8.2). *Báo cáo nguy hại chờ gửi*: bản nháp báo chất thải nguy hại chỉ có trên máy (memlog 23/11). *Báo nguy hại*: cách viết gọn của báo chất thải nguy hại. *Mất sóng*, *mất mạng*: cùng nghĩa. *Bản đọc trên máy*: bản sao Cần xử lý và Chi tiết các Nhiệm vụ đang mở, để mở được lúc mất sóng (memlog 23/11; MB24). *Phiên chụp*: ảnh và chữ đang soạn, ghi xuống máy trước khi thành nháp (Interaction Primitives, Hàng đợi Minh chứng chờ gửi). *Màn xếp chồng*, *sheet*: như Mini App.
  - *Một chỗ cho một quy tắc*: như phần Web.
- **Bề mặt:** app Flutter cho Cán bộ phòng ban (`TASK_ASSIGNEE`; request mang `X-Client: mobile`), chỉ điện thoại Android; thiết kế cho chiều dọc, không khóa hướng màn (C-1 đổi 23/11; Responsive & Platform); APK cài tay, không lên store (NFR-7; `ARCHITECTURE-SPINE.md` A2, A7; Story 0.14). Android tối thiểu 7.0 (API 24), vì `firebase_messaging` 17 đòi mức này `[ASSUMPTION]` (Sổ giả định A41; MB20). Khung thiết kế 360dp, kiểm ở 320dp (Responsive & Platform). Tên app trên máy "WRMS" `[ASSUMPTION]` (Sổ giả định A32). iOS ngoài v1 tới khi có câu trả lời (MB22).
- **Hai bối cảnh dùng** (memlog 23/11; C-2). Nơi duy nhất định nghĩa hai bối cảnh; các mục khác trỏ về đây.
  - *Văn phòng*: Wi-Fi ổn, ngồi bàn, đọc kỹ. Việc chính: đọc Chi tiết Nhiệm vụ, Nhận hoặc Từ chối.
  - *Hiện trường*: 4G chập chờn, đứng ngoài nắng, một tay cầm máy. Việc chính: chụp và nộp Minh chứng, báo chất thải nguy hại.
  - PRD §4 coi Cán bộ phòng ban là người "xử lý ngoài hiện trường"; chủ dự án cho biết phần lớn ngồi văn phòng, một số ra hiện trường. Spine thiết kế cho cả hai, không sửa PRD. Người có tài khoản là người tự chụp ở hiện trường (đóng một phần mâu thuẫn F-11 của source-digest-flutter; MB20).
  - Mười ba ràng buộc suy luận C-1 đến C-13 `[ASSUMPTION]` đã được chủ dự án duyệt (`.working/flutter-proposal.md` §1); spine ghi mỗi ràng buộc ở mục dùng nó.
- **Ràng buộc C-1 đến C-13** (bảng tra nhanh; memlog 23/11):

  | Mã | Ràng buộc |
  | --- | --- |
  | C-1 | Android, khung 360dp, kiểm 320dp, thiết kế dọc, không khóa hướng màn (đổi 23/11 theo WCAG 1.3.4) |
  | C-2 | hai bối cảnh văn phòng, hiện trường |
  | C-3 | light mode, thông tin bắt buộc không dùng chữ `{colors.ink-secondary}` |
  | C-4 | nút chính ở thanh cố định đáy, vùng chạm 48dp |
  | C-5 | hàng đợi Minh chứng tự gửi lại khi có mạng và nút Thử lại, báo nguy hại giữ nháp, Nhận và Từ chối không xếp hàng |
  | C-6 | vị trí chỉ bật khi mở máy ảnh |
  | C-7 | xin quyền đúng lúc, có màn giải thích, từ chối vĩnh viễn thì mở Cài đặt |
  | C-8 | hai kênh thông báo Nhiệm vụ và An toàn |
  | C-9 | màn khóa chỉ hiện tiêu đề cố định |
  | C-10 | cỡ chữ 200% |
  | C-11 | phiên 30 ngày |
  | C-12 | màn chặn khi 426 |
  | C-13 | nút Bỏ bản nháp cho nháp kẹt |
- **Thư viện:** Flutter 3.50 (Dart 3.14), **Material 3** với theme đặt màu, chữ, bo góc bằng token của [`DESIGN.md`](DESIGN.md) (hướng B "Giấy kem") để app nhìn giống Mini App; không dựng lại zmp-ui, không dùng Cupertino (memlog 23/11). `ColorScheme`, `TextTheme` và các ghi đè mặc định Material 3 ở `DESIGN.md` § Components, tiểu mục Mobile. Gói theo `ARCHITECTURE-SPINE.md` Stack: `firebase_messaging`, `flutter_secure_storage`, `camera`, `geolocator`, `flutter_image_compress`, `path_provider` (bản nháp), `maplibre_gl`, `dio` và `flutter_riverpod` `[ASSUMPTION]` (Sổ giả định A41). Client Dart sinh từ `contracts/openapi.json`, không sửa tay (`apps/mobile/README.md`; AD-1 quy tắc 4). Icon Lucide như Mini App và Web (giấy phép MIT/ISC); không dùng `Icons` có sẵn của Flutter (Material Icons); gói dựng Lucide do kiến trúc chọn (MB5). Spine chỉ đặc tả phần lệch khỏi mặc định Material 3; widget nào không nêu thì giữ hành vi Material 3.
- **Phiên:** đăng nhập bằng tên đăng nhập và mật khẩu ở `mobile-login` (Mobile-1); token mờ có phiên ở backend, lưu trong `flutter_secure_storage`, gửi bằng `Authorization: Bearer` (FR-2; AD-5; Story 0.14, 1.6).
  - Mở lại app khi phiên còn: vào thẳng Cần xử lý (Story 1.6). Thời hạn phiên mobile 30 ngày, để khi bấm thông báo đẩy, Cán bộ phòng ban không phải đăng nhập lại `[ASSUMPTION]` (Sổ giả định A44; C-11; MB7).
  - Tài khoản có cờ phải đổi mật khẩu chỉ thấy Mobile-2 tới khi đổi xong (Story 1.6); mỗi lần khởi động app đọc cờ từ `GET /me` rồi mới chọn màn, nên tắt app giữa chừng vẫn về Mobile-2. Sai mật khẩu 5 lần liên tiếp thì bị chặn đăng nhập 15 phút (NFR-5).
  - Tài khoản vai trò web đăng nhập app: backend trả `WRONG_PLATFORM`, app hiện `mobile.err.wrong-platform` (AD-5 quy tắc 3).
  - Hết phiên hoặc bị Admin khóa: request nhận 401, app về Mobile-1, bản nháp trên máy giữ nguyên (State Patterns, Mọi màn). Bản nháp, phiên chụp và bản đọc trên máy gắn với id tài khoản: tài khoản khác đăng nhập trên cùng máy không thấy, không gửi chúng.
  - Đăng xuất ở Hồ sơ: app xóa phiên, token thông báo (`device_token`) và bản đọc trên máy, máy không nhận thông báo đẩy nữa (Story 1.6); còn bản nháp thì hỏi trước (`mobile.modal.logout-draft`). Quên mật khẩu: Admin đặt lại trên Web (Story 1.5); app không có tự khôi phục, dòng `mobile.help.admin` ở Mobile-1, Hồ sơ và Mobile-13.
- **Vai trò con và phạm vi dữ liệu.** Nguồn duy nhất của quy tắc phạm vi trên app; các mục khác trỏ về đây (NFR-4; AD-2 quy tắc 7).
  - **Người nhận** là người duy nhất Nhận, Từ chối, Nộp Minh chứng, báo chất thải nguy hại và gọi Công ty môi trường (FR-23, FR-26, FR-27, FR-29, FR-51, FR-64). Mỗi Nhiệm vụ có đúng một Người nhận; không còn Nhóm xử lý (chot quyết định 58, 24/12/2026).
  - **Người đi cùng** là đồng nghiệp cùng Đơn vị mà Người nhận ghi khi nộp Minh chứng (FR-24; Story 8.8). Người đi cùng không thấy Nhiệm vụ đó trong danh sách hay Chi tiết; mở bằng đường khác thì nhận 404. Họ chỉ nhận `TASK_ON_HOLD_COMPANION` khi Nhiệm vụ chuyển Tạm dừng (Story 12.9; Mobile-11).
  - Trên app, Cán bộ phòng ban chỉ thấy Nhiệm vụ mình là Người nhận, cùng tên và vai trò của các Đơn vị khác đang có Nhiệm vụ mở trong Nhóm (không thấy nội dung các Nhiệm vụ đó). Không thấy họ tên hay số điện thoại Người gửi (Story 7.2), không có Hàng chờ, không có lịch sử (Story 9.9), không thấy mốc của người khác (FR-62; Story 9.10). Ngoài phạm vi trả 404, app hiện `mobile.err.not-found`. Nhiệm vụ phối hợp ngoài hệ thống không có trên app (Story 12.4).
  - Nhiệm vụ đã đóng (Đã duyệt, Đã thu hồi, Đã từ chối) chỉ còn trạng thái, Hạn chót, Đơn vị, Loại phản ánh, Khu vực và lý do thu hồi hoặc từ chối; không ảnh, mô tả, tọa độ, địa chỉ, không nút (Story 7.2; AD-2 quy tắc 7 `[ASSUMPTION]` (Sổ giả định A43); MB12).
- **Thông báo:** thông báo đẩy FCM là kênh chính (FR-33; AD-10; Story 9.7); danh sách Thông báo trong app giữ mọi thông báo (FR-44; NFR-6; Story 9.6).
  - Payload chỉ có id thông báo, loại, id Nhiệm vụ và tiêu đề cố định theo loại; không mô tả, địa chỉ, lý do hay tên người. Màn khóa vì vậy không lộ gì, đúng với máy dùng chung (C-9; NFR-8; AD-10 quy tắc 5).
  - Hai kênh thông báo Android (C-8; memlog 23/11), tên ở `mobile.channel.names`: kênh Nhiệm vụ mức thường; kênh An toàn — chất thải nguy hại mức cao, có âm và rung riêng, cho `TASK_ON_HOLD`, `TASK_ON_HOLD_COMPANION` và `TASK_CANCELLED` khi thu hồi vì chất thải nguy hại (memlog 23/11; MB25; Story 12.9). Tắt tiếng kênh Nhiệm vụ không tắt kênh An toàn. Cách tạo kênh và `channel_id` phía backend: MB4; kênh của `TASK_RESUMED`: MB6.
  - Thông báo đẩy có thể tắt im lặng (từ chối quyền, tắt kênh, máy diệt app chạy nền), nên app không chỉ dựa vào nó: tải lại trạng thái mỗi lần về tiền cảnh và trước khi mở máy ảnh, và hiện dải nhắc ở Cần xử lý khi quyền thông báo hoặc kênh An toàn tắt (memlog 23/11; State Patterns, Quy tắc chung).
  - Loại thông báo, người nhận và kênh: Interaction Primitives, Thông báo đẩy. Không có thông báo khi Nhiệm vụ được duyệt (mâu thuẫn F-4 của source-digest-flutter; MB11).
- **Ngôn ngữ và giờ:** chỉ tiếng Việt; giờ Việt Nam (API trả UTC), dạng "25/11/2026 · 17:00" như Web. Câu lỗi và câu thông báo do backend viết; app hiện nguyên văn `message` (NFR-7; `ARCHITECTURE-SPINE.md` Conventions). Chuỗi mặc định của Material (tooltip, nhãn đọc của nút hệ thống) theo `Locale('vi')`; rà chuỗi tiếng Anh còn sót khi dựng.
- **Chế độ màu:** chỉ light mode, như Mini App và Web; không theo dark mode của Android (C-3). Thông tin phải đọc được ngoài nắng (Hạn chót, cảnh báo, lý do) không dùng chữ `{colors.ink-secondary}` (C-3).

## Information Architecture

13 màn, đánh số 1-12 (màn 2 tách thành 2a, 2b). Bốn màn cấp 1 nằm trên thanh tab dưới; chín màn còn lại xếp chồng lên trên và **ẩn thanh tab**. Hình: WF-IA và cột Frame.

| # | Màn | Loại | Tới từ | Nội dung chính | Thanh tab | Hành trình | Frame |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Trang chủ tổng hợp | Cấp 1 | Mở Mini App; tab | Tiêu đề lớn (`home.title`), nút Gửi phản ánh, dòng bản nháp chưa gửi, dòng số thông báo chưa đọc, vài phản ánh gần nhất kèm chip trạng thái (mock vẽ ba) | Hiện | UJ-1 #2, #9; 1a; 1b; 1c | F01 |
| 2a | Đăng ký lần đầu · Số điện thoại | Xếp chồng | Chạm Gửi phản ánh khi chưa đăng ký; nút ở Hồ sơ; đổi số ở Hồ sơ | Vì sao cần số điện thoại; nút Chia sẻ số điện thoại qua Zalo (hoặc ô nhập số khi `SELF_ENTRY`) | Ẩn | 1a; 1e | F04 |
| 2b | Đăng ký lần đầu · Đồng ý | Xếp chồng | 2a sau khi Zalo cho phép; B4 khi nội dung đồng ý đổi phiên bản | Số đã nhận (khi đã có), tóm tắt đồng ý ba dòng, chi tiết gập mở, nút Tôi đồng ý | Ẩn | 1a; UJ-1 #7 | F05 |
| 3 | Gửi — B1 Loại phản ánh | Xếp chồng | Chạm Gửi phản ánh khi đã đăng ký; sau 2b | 5 Lĩnh vực, Loại phản ánh, khối lưu ý an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #3; UJ-8; UJ-9 | F06 |
| 4 | Gửi — B2 Ảnh và mô tả | Xếp chồng | B1 | 1-5 ảnh, mô tả tùy chọn, dòng nhắc an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #4-5 | F07 |
| 5 | Gửi — B3 Vị trí | Xếp chồng | B2 | Bản đồ, ghim, ranh giới phường, nút điều khiển ghim, nguồn vị trí; ô nhập vị trí khi không có GPS và vị trí trong ảnh | Ẩn | UJ-1 #6 + edge | F09 |
| 6 | Gửi — B4 Xem lại và gửi | Xếp chồng | B3; dòng bản nháp ở Trang chủ | Bốn dòng xem lại (Loại phản ánh, Ảnh, Mô tả, Vị trí); nút Gửi | Ẩn | UJ-1 #7; 1b | F11 |
| 7 | Xác nhận đã nhận | Xếp chồng (cuối luồng) | Gửi thành công | Chip Đã gửi, thời điểm gửi, địa chỉ đọc từ tọa độ | Ẩn | UJ-1 #8; 1b | F13 |
| 8 | Thông báo | Cấp 1 | Tab; dòng chưa đọc ở Trang chủ | Danh sách thông báo, mới nhất trước, dấu chưa đọc (FR-32, FR-44) | Hiện | UJ-1 #9; UJ-8; UJ-9; 1d | F20 |
| 9 | Phản ánh của tôi | Cấp 1 | Tab; liên kết Xem tất cả ở Trang chủ | Mọi phản ánh của chính mình, mới nhất trước (FR-31) | Hiện | 1c | F21 |
| 10 | Chi tiết phản ánh | Xếp chồng | Dòng ở Trang chủ, Phản ánh của tôi, Thông báo; nút Xem phản ánh này ở Xác nhận | Chip trạng thái, ảnh, dòng thời gian, cặp ảnh trước/sau, khối chấm sao, lý do, Ngoài thẩm quyền, nguy hại, Yêu cầu bổ sung | Ẩn | UJ-1 #10; 1c; 1d; UJ-8; UJ-9 | F22 |
| 11 | Trả lời Yêu cầu bổ sung | Xếp chồng | Nút Trả lời ở Chi tiết, chỉ khi có yêu cầu đang mở | Nội dung yêu cầu, ô chữ, ảnh (FR-21, thuộc danh sách cắt được khi trễ) | Ẩn | 1d | F26 |
| 12 | Hồ sơ | Cấp 1 | Tab | Họ tên (sửa tại chỗ), số điện thoại, mục Cỡ chữ (khi bật); trạng thái chưa đăng ký | Hiện | 1a; 1e | F30 |

**Đường đi.**

- Mở Mini App → đăng nhập ngầm (Trang chủ hiện ngay, khu phản ánh gần đây chờ) → Trang chủ.
- Trang chủ → Gửi phản ánh → (chưa đăng ký) 2a → 2b → B1 → B2 → B3 → B4 → Gửi → Xác nhận đã nhận → Về Trang chủ, hoặc Xem phản ánh này → Chi tiết.
- Thông báo → chạm một dòng → Chi tiết (thông báo được đánh dấu đã đọc).
- Phản ánh của tôi → chạm một dòng → Chi tiết → Trả lời → Trả lời Yêu cầu bổ sung → Chi tiết.
- Hồ sơ (chưa đăng ký) → nút mở 2a → 2b → Hồ sơ.
- Hồ sơ (đã đăng ký) → Đổi số điện thoại → 2a → Hồ sơ (không qua 2b khi nội dung đồng ý chưa đổi phiên bản) `[ASSUMPTION]`.

**Quy tắc ngăn xếp.** Một ngăn xếp cho luồng gửi, một cho Chi tiết. Không mở màn xếp chồng trên Sheet hay Modal. 2b mở từ B4 (hỏi lại đồng ý) là màn xếp chồng trong luồng gửi; đồng ý xong về B4. Sau Xác nhận đã nhận, luồng gửi bị xóa khỏi ngăn xếp: nút quay lại đưa về Trang chủ, không về B4 `[ASSUMPTION]`.

### Web

21 màn, đánh số Web-1 đến Web-21. Khung chung `web-layout`: dải Cảnh báo đỏ (`web-alert-band`, khi có) trên cùng; bên dưới là Sider trái (`web-menu`, tối đa hai cấp theo HIG) và vùng chính có `web-header`. Màn chi tiết mở trong vùng chính, mục menu cha vẫn được chọn.

**Menu theo vai trò** (nhãn `web.menu.admin`, `web.menu.officer`, `web.menu.leader`). Tổng quan và Bản đồ rời menu nếu FR-37, FR-36 bị cắt (PRD §10.3).

| Vai trò | Màn đầu sau đăng nhập | Mục menu, theo thứ tự | Trên `web-header` |
| --- | --- | --- | --- |
| Admin | Tổng quan (Web-13); khi Tổng quan chưa có (trước Story 10.4) hoặc FR-37 bị cắt thì Hàng chờ (quyết định 54 ngày 23/12/2026) | Hàng chờ (huy hiệu số Nhóm ở Submitted, Story 4.1; quyết định 53) · Tất cả Nhóm · Nhóm nguy hại · Tổng quan · Bản đồ · Quản trị (cấp hai: Tài khoản, Danh mục, Đơn vị xử lý, Quy tắc phân luồng, Cài đặt, Dữ liệu ẩn, Xuất số liệu) | Tiêu đề trang, menu tài khoản |
| Cán bộ phường | Cần xử lý | Cần xử lý · Nhóm của tôi · Nhiệm vụ · Nhóm nguy hại · Tổng quan · Bản đồ | Tiêu đề trang, chuông, menu tài khoản |
| Lãnh đạo (chỉ xem) | Nhiệm vụ | Nhiệm vụ · Tất cả Nhóm · Hàng chờ · Nhóm nguy hại · Tổng quan · Bản đồ | Tiêu đề trang, menu tài khoản |

**Bảng màn.** Cột Hành trình trỏ tới Key Flows ("nhánh" là các nhánh phụ `[ASSUMPTION]` cuối mục đó). Hành vi trong màn ở component được nêu.

| # | Màn | Vai trò | Tới từ | Nội dung chính | Hành trình |
| --- | --- | --- | --- | --- | --- |
| Web-1 | Đăng nhập | Cả ba | Mở web khi chưa có phiên; Đăng xuất | `web-login`: `web.login.title`, ô tên đăng nhập, ô mật khẩu, nút Đăng nhập (Story 1.3) | UJ-2 #1; UJ-10 #1; nhánh UJ-6 |
| Web-2 | Đổi mật khẩu lần đầu | Cả ba | Đăng nhập khi tài khoản có cờ phải đổi mật khẩu | Mật khẩu hiện tại, mật khẩu mới, nhập lại; không có menu (Story 1.3) | Nhánh UJ-6 |
| Web-3 | Hồ sơ | Cả ba | Menu tài khoản | Họ tên (sửa được), tên đăng nhập, vai trò; Đổi mật khẩu (Story 1.7); Admin và Cán bộ phường: bật thông báo trình duyệt và công tắc âm báo riêng (`web.profile.sound`) `[ASSUMPTION]`; Đăng xuất | Nhánh UJ-6 |
| Web-4 | Hàng chờ | Admin; Lãnh đạo chỉ xem (W8) | Menu; màn đầu của Admin khi chưa có Tổng quan | `web-split-view`. Trái: các Nhóm của Hàng chờ (quyết định 51, 53 ngày 23/12/2026). Trên cùng, ngoài mọi khu, là Nhóm có Cờ Chờ xác nhận với `web-hazard-tag`, bất kể sắp và lọc (Story 12.13). Rồi ba khu theo trạng thái, tiêu đề khu có số Nhóm (`web.queue.section`): **Chờ tiếp nhận** (Nhóm ở Submitted, Story 4.1; không thu gọn); **Đã tiếp nhận** và **Đang xử lý** (Nhóm đã chuyển còn việc chỉ Admin làm: Ảnh bị gắn cờ chưa quyết định, Story 4.10; Cán bộ phụ trách bị khóa, Story 4.11; thu gọn được). Trước Story 4.10 danh sách chỉ có Nhóm ở Submitted, chưa chia khu. **Thứ tự trong khu:** theo mức đang hiện ở ô mức, rồi thời điểm gửi cũ nhất; Nhóm không có mức nào xếp như Trung bình (FR-13; M-11). Mỗi dòng có ảnh đầu tiên, Loại phản ánh, địa chỉ, thời điểm gửi của Phản ánh đại diện, số Phản ánh, ô mức, số Ảnh bị gắn cờ, nhãn `web.label.ai`. **Ô mức** (quyết định 52): Nhóm ở Submitted hiện Mức gợi ý (`web.label.suggested-priority`); Nhóm đã chuyển hiện Mức cuối nếu có (`web.label.final-priority`, chỉ xem), không thì Mức gợi ý; không có mức nào thì ô trống. Dòng của Nhóm đã chuyển ghi thêm Cán bộ phụ trách, kèm `web.label.owner-locked` khi cán bộ bị khóa. Lọc theo Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý, áp cho mọi khu. Phải: Chi tiết Nhóm đang chọn (nội dung Web-6) | UJ-2; UJ-9; UJ-8 (anh Khoa); nhánh gộp, tách |
| Web-5 | Tất cả Nhóm | Admin; Lãnh đạo | Menu; `web-stat-card` ở Tổng quan | `web-table` toàn phường: Loại phản ánh, Khu vực, trạng thái, Cán bộ phụ trách, số Phản ánh, Mức, Cờ, thời điểm gửi; lọc theo trạng thái, Cán bộ phụ trách, "có Ảnh bị gắn cờ chờ quyết định" (Story 4.3) | Nhánh gộp, tách; nhánh Dashboard (chị Phương) |
| Web-6 | Chi tiết Nhóm | Cả ba (Cán bộ phường chỉ Nhóm mình) | Dòng ở mọi danh sách; thông báo; dải Cảnh báo đỏ (một Nhóm); điểm trên Bản đồ | `web-page-header`. Cột trái (hiện trường): ảnh, Phản ánh đại diện và các Phản ánh khác, bản đồ nhỏ, lịch sử (`timeline`, có người thao tác và vai trò; FR-35; Story 9.9), điểm đánh giá của Người gửi (FR-45). Cột phải: `web-action-panel` theo vai trò và trạng thái, danh sách Nhiệm vụ kèm ba mốc (State Patterns, Chi tiết Nhóm theo trạng thái) | UJ-2, UJ-5, UJ-7, UJ-9, UJ-10; mọi nhánh |
| Web-7 | Nghiệm thu | Cán bộ phụ trách | Nghiệm thu… trên dòng Nhiệm vụ ở Chờ nghiệm thu; khối Minh chứng chờ nghiệm thu ở Cần xử lý | `web-compare` (FR-30; Story 8.3–8.5, 8.7) | UJ-5; nhánh UJ-3 |
| Web-8 | Cần xử lý | Cán bộ phường | Màn đầu; menu | Ba khối (`web.todo.blocks`): Nhóm mới được chuyển; Minh chứng chờ nghiệm thu; "Chờ xét và quá hạn" gồm đúng ba mục của FR-34 (Nhiệm vụ Người nhận từ chối, chưa xét; Nhiệm vụ quá hạn; Nhiệm vụ phối hợp ngoài hệ thống quá Hạn chót, chưa có kết quả), không tự ẩn, truy vấn theo Cán bộ phụ trách hiện tại (Story 9.8; AD-10 quy tắc 7). Hai khối đầu là phần UX thêm (W1) | UJ-5 #1; UJ-7 #2; nhánh UJ-4 |
| Web-9 | Nhóm của tôi | Cán bộ phường | Menu | `web-table` các Nhóm mình phụ trách (Story 5.1): Loại phản ánh, Khu vực, trạng thái, Mức cuối, số Nhiệm vụ đang mở, Cờ, thời điểm tiếp nhận; lọc theo trạng thái | Nhánh Xác minh hiện trường |
| Web-10 | Nhiệm vụ | Cán bộ phường (Nhiệm vụ của Nhóm mình); Lãnh đạo (toàn phường, màn đầu) | Menu | `web-table`, mỗi dòng một Nhiệm vụ: Nhóm (Loại phản ánh, Khu vực), Đơn vị xử lý, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Mốc đã đọc, Mốc đã xử lý, Đã báo Công ty môi trường (chỉ Nhiệm vụ của Lĩnh vực thí điểm), Hạn chót. `web-filter-chips` theo vai trò. Lọc theo trạng thái, Đơn vị xử lý, Người nhận; không lọc theo mốc đã báo (FR-22, FR-62, FR-64; Story 5.3, 9.10, 9.16) | UJ-7; UJ-10 |
| Web-11 | Nhóm nguy hại | Cả ba (Cán bộ phường trong phạm vi; Lãnh đạo W8) | Menu; dải Cảnh báo đỏ (từ hai Nhóm) | `web-table`: Nhóm có Cờ Chờ xác nhận hoặc Đã xác nhận ở mọi trạng thái; Chờ xác nhận trước, rồi theo thời điểm gắn Cờ cũ nhất; cột nguồn Cờ, trạng thái Cờ, trạng thái Nhóm, Cán bộ phụ trách (FR-13; Story 9.12, 12.13) | UJ-9 |
| Web-12 | Thông báo | Cán bộ phường | "Xem tất cả" ở `web-notification-popover` | Mọi thông báo, mới nhất trước, phân trang; dòng chưa đọc như ở Popover; bấm dòng mở Nhóm hoặc Nhiệm vụ (Story 9.8) | Nhánh Yêu cầu bổ sung |
| Web-13 | Tổng quan | Cả ba (Cán bộ phường trong phạm vi) | Menu; màn đầu của Admin (quyết định 54) | `web-stat-card`, `web-chart` theo FR-37, trong khoảng thời gian chọn được; danh sách chỉ số chưa chốt (W11). Admin: trên cùng thêm hàng "Việc đang chờ Admin" (`web.overview.todo`), ba `web-stat-card` đếm số hiện tại, không theo khoảng thời gian: Nhóm chờ tiếp nhận (bằng huy hiệu Hàng chờ) mở Hàng chờ; Nhóm đã chuyển còn việc của Admin mở Hàng chờ ở khu Đã tiếp nhận, Đang xử lý; Nhóm có Cờ chờ xác nhận mở Nhóm nguy hại `[ASSUMPTION]` (mock W-Tổng quan B, 24/12, chưa duyệt) | Nhánh Dashboard; UJ-2 #1 |
| Web-14 | Bản đồ | Cả ba (Cán bộ phường trong phạm vi) | Menu | `web-map` và danh sách điểm bên dưới; lọc theo Lĩnh vực, Loại phản ánh, trạng thái, khoảng thời gian; Phản ánh bị từ chối đã xóa chi tiết hiện theo Khu vực (FR-36; Story 10.8, 10.9) | Nhánh Dashboard |
| Web-15 | Quản trị · Tài khoản | Admin | Menu Quản trị | `web-table` tài khoản cán bộ; tạo, sửa, khóa, mở khóa, đặt lại mật khẩu; khóa Cán bộ phường còn phụ trách Nhóm thì hiện số Nhóm đang mở (FR-3; Story 1.4, 1.5, 4.11) | Nhánh UJ-6 |
| Web-16 | Quản trị · Danh mục | Admin | Menu Quản trị | Lĩnh vực và Loại phản ánh: thêm, đổi tên hiển thị, ẩn; Lĩnh vực thí điểm không ẩn được (FR-4; Story 1.11) | Nhánh UJ-6 |
| Web-17 | Quản trị · Đơn vị xử lý | Admin | Menu Quản trị | Đơn vị, chế độ "trong hệ thống" hoặc "phối hợp ngoài hệ thống", ẩn (FR-5; Story 1.12) | Nhánh UJ-6 |
| Web-18 | Quản trị · Quy tắc phân luồng | Admin | Menu Quản trị | Ba khối theo thứ tự: (1) Đơn vị chủ trì mặc định, mỗi Lĩnh vực một dòng, đúng một Đơn vị "trong hệ thống", mặc định khi cài là Phòng Kinh tế, Hạ tầng và Đô thị, nút "Sửa…" mở `web.modal.rule-lead`; (2) Khung giờ đêm (setting, mặc định 22:00 đến 06:00), nút "Sửa…" mở `web.modal.night-window`; (3) bảng quy tắc phối hợp: điều kiện (Loại phản ánh, từ khóa, khung giờ gửi, Cờ nguy hại) và Đơn vị phối hợp. Đầu trang ghi phiên bản hiện hành (`web.rule.current`). Khung giờ đêm không hiện ở Web-19 `[ASSUMPTION]` (FR-57, FR-35; Story 12.2) | Nhánh UJ-6 |
| Web-19 | Quản trị · Cài đặt | Admin | Menu Quản trị | Setting của hệ thống, mỗi dòng tên, giá trị, đơn vị và nút "Sửa…" mở `web.modal.setting`; sửa khóa nội dung đồng ý thì phiên bản đồng ý tăng 1; có dòng số điện thoại Công ty môi trường, được để trống (Story 1.13, 9.15; memlog 27/11) | Nhánh UJ-6 |
| Web-20 | Quản trị · Dữ liệu ẩn | Admin | Menu Quản trị | Phản ánh bị từ chối và ảnh bị loại đang ẩn, số ngày còn lại tới khi xóa (90 ngày); ô đầu dòng mở chi tiết Phản ánh đang ẩn (màn con của Web-20, mở trong vùng chính, mục menu Dữ liệu ẩn vẫn chọn; dòng "Ảnh bị loại" mở cùng màn, chỉ ảnh bị loại được mở lại); màn con có nút phụ "Mở lại dữ liệu đang ẩn" kèm `web.hidden.reveal-note` ngay trên nút: chỉ để xem trong lần mở đó, link ảnh sống ngắn, mỗi lần mở ghi một sự kiện lịch sử, tải lại trang thì dữ liệu ẩn lại, lịch xóa không đổi (FR-41; Story 11.8) | Nhánh UJ-6 |
| Web-21 | Quản trị · Xuất số liệu | Admin | Menu Quản trị | Chọn bộ số liệu (SM-1 đến SM-4, lịch sử, SM-R6, SM-R5, SM-C5) và khoảng thời gian; Xuất CSV (FR-38; Story 10.1–10.3) | Nhánh Dashboard (chị Hà) |

**Hàng chờ gồm Nhóm ở Submitted và Nhóm đã chuyển còn việc chỉ Admin làm** (PRD §4, sửa 23/12/2026; quyết định 51). Nhóm đích đã Received hoặc In Progress của một Đề xuất gom không có dòng riêng: Phản ánh có Đề xuất gom vẫn ở nhóm một phần tử ở Submitted, Admin mở Nhóm đích từ dòng đó (Story 4.9). Nhóm đã chuyển rời Hàng chờ khi hết việc chỉ Admin làm. Tất cả Nhóm (Web-5) vẫn là trang riêng để xem mọi Nhóm (quyết định 54).

**Hộp và biểu mẫu trong màn** (không tính là màn; id ở Copy Deck). `web-modal`: Tiếp nhận và chuyển, Xác nhận Cờ của Admin, Gắn Cờ nguy hại, Từ chối Phản ánh, Đóng Ngoài thẩm quyền, Gộp vào Nhóm khác, Tách khỏi Nhóm, Chuyển lại quyền phụ trách, Sửa Loại phản ánh, Gửi Yêu cầu bổ sung, Thu hồi, Giao lại, Đổi Hạn chót, Xét lý do từ chối, Ghi đã báo, Ghi kết quả, Trả lại, tạo và sửa tài khoản, Khóa tài khoản, Đặt lại mật khẩu, Thêm và đổi tên Lĩnh vực hay Loại phản ánh, Thêm và sửa Đơn vị, Ẩn (Lĩnh vực, Loại phản ánh, Đơn vị), Thêm, sửa và xóa quy tắc phối hợp, Sửa cài đặt, đăng nhập lại khi hết phiên. "Mở khóa" và "Hiện lại" chạy ngay, không mở hộp (nhãn không có "…"). Biểu mẫu trong bước của `web-action-panel`: Cờ nguy hại (gồm gỡ Cờ), Đề xuất gom, Ảnh bị gắn cờ, Loại phản ánh, Xác minh hiện trường, Mức cuối, Phân luồng và giao (`web-routing-table`), Kết thúc xử lý nguy hại.

**Đường đi.**

- Mở web → (chưa có phiên) Web-1 → (có cờ phải đổi mật khẩu) Web-2 → màn đầu theo vai trò.
- Admin: Hàng chờ → chọn Nhóm → các bước của `web-action-panel` → Tiếp nhận và chuyển… → Nhóm kế (`web-split-view`). Nhóm đã chuyển còn việc chỉ Admin làm: Hàng chờ (khu Đã tiếp nhận, Đang xử lý) → chọn Nhóm → bước Ảnh bị gắn cờ hoặc Chuyển lại quyền phụ trách…. Nhóm đã chuyển khác: Tất cả Nhóm → Chi tiết Nhóm.
- Cán bộ phường: Cần xử lý → một dòng → Chi tiết Nhóm → Nghiệm thu… → Web-7 → Chi tiết Nhóm. Chuông → Popover → một dòng → Chi tiết Nhóm hoặc Nhiệm vụ; Xem tất cả → Thông báo.
- Lãnh đạo: Nhiệm vụ → một dòng → Chi tiết Nhóm (chỉ xem) → Nhiệm vụ.
- Dải Cảnh báo đỏ, Bản đồ: theo cột Tới từ. Tổng quan → `web-stat-card` → danh sách đã lọc đúng con số (Tất cả Nhóm, Nhóm của tôi hoặc Nhiệm vụ).
- **Trạng thái trong URL** (nơi duy nhất ghi quy tắc này): bộ lọc, chip, trang, cột sắp và dòng hay Nhóm đang chọn nằm trong query của URL `[ASSUMPTION]`. Liên kết quay lại của `web-page-header` và nút quay lại của trình duyệt vì vậy đưa về đúng danh sách trước. Đổi query không di chuyển tiêu điểm (Accessibility Floor, Tiêu điểm khi đổi màn).

**Quy tắc lớp chồng.** Một `web-modal` một lúc, không chồng hai hộp. Hộp đăng nhập lại khi hết phiên là ngoại lệ duy nhất: nằm trên mọi lớp, hộp bên dưới giữ dữ liệu đã nhập `[ASSUMPTION]`. Bước nối tiếp nhau (Xét lý do từ chối rồi Giao lại) đổi nội dung trong cùng một hộp, không mở hộp thứ hai.

**Đóng IA.** Mỗi màn Web-1 đến Web-21 có ít nhất một hành trình (cột Hành trình). Mỗi nhu cầu của ba vai trò web ở `.working/source-digest.md` §2.2–2.5 có chỗ trên Web; bảng đối chiếu ở `.working/ia-closure-web.md`.

### Mobile

14 màn, đánh số Mobile-1 đến Mobile-14. Bốn màn tab nằm trên `mobile-tab-bar`; mọi màn khác xếp chồng lên trên và **ẩn thanh tab**, như Mini App. Khung chung từ trên xuống: `top-bar`, `mobile-hazard-band` (khi có), nội dung cuộn, `mobile-action-bar` cố định ở đáy (khi có); dải đỏ nằm ngoài vùng cuộn. Hình: § Tham chiếu hình; cả 14 màn có mock HTML (bốn mock duyệt 23/11; mười mock còn lại vẽ 28/11, chưa duyệt).

**Thanh tab** (`mobile.tab.labels`): Cần xử lý · Nhiệm vụ · Thông báo · Hồ sơ. Tiêu đề màn của tab thứ hai là "Tất cả Nhiệm vụ" (memlog 23/11; MB10 đã giải quyết). Mở app khi phiên còn thì vào Cần xử lý. Huy hiệu số chỉ ở tab Thông báo (Story 9.6); Cần xử lý không có huy hiệu `[ASSUMPTION]` (Sổ giả định A23).

**Cần xử lý (Mobile-4)** chỉ chứa việc của mình phải làm (memlog 23/11).

- Gồm: Nhiệm vụ mình là Người nhận ở Chờ nhận, Đang xử lý, Bị trả lại, Tạm dừng, và mọi dòng có bản nháp chờ gửi (Minh chứng hoặc báo nguy hại). Nhiệm vụ đã đóng còn nháp kẹt ở lại tới khi nháp được gửi hoặc bỏ `[ASSUMPTION]` (Sổ giả định A42).
- Thứ tự: Tạm dừng và báo cáo nguy hại chờ gửi → quá hạn → còn lại; trong mỗi nhóm, Hạn chót gần nhất trước. API chỉ sắp theo Hạn chót (Story 7.1), nên app tải hết các trang của bốn trạng thái rồi sắp trên máy `[ASSUMPTION]` (Sổ giả định A42).
- Đầu danh sách: dòng `mobile.list.updated` kèm `text-link` `mobile.btn.reload` (làm mới bằng một chạm, ngoài kéo để tải lại); mất mạng thì dòng thành `mobile.offline.stale` và danh sách lấy từ bản đọc trên máy (State Patterns, Quy tắc chung). Quyền thông báo hoặc kênh An toàn tắt: dải nhắc `mobile.notif.off` trên dòng đầu (`mobile-permission-explainer`, biến thể khối). Thứ tự từ trên xuống: dòng cập nhật, dải nhắc, dòng đầu `[ASSUMPTION]` (Sổ giả định A46). Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html), khung A có sóng và khung B mất sóng.
- Không có ở đây: Chờ xét từ chối, Chờ nghiệm thu và Nhiệm vụ đã đóng; chúng chỉ ở Tất cả Nhiệm vụ. Gửi Minh chứng xong thì Nhiệm vụ sang Chờ nghiệm thu và rời tab; từ chối xong cũng rời tab.
- Rỗng: `web.empty.tasks`.

**Tất cả Nhiệm vụ (Mobile-5):** mọi Nhiệm vụ mình là Người nhận, mọi trạng thái, Hạn chót gần nhất trước; lọc bằng `mobile-filter-chips`; kéo để tải lại hoặc chạm `mobile.btn.reload`; tải theo trang (FR-42; Story 7.1).

**Bảng màn.** Cột Nhu cầu nêu việc của Cán bộ phòng ban mà màn đáp ứng, kèm nguồn; cột Hành trình trỏ tới Key Flows ("nhánh" là nhánh phụ `[ASSUMPTION]`, Sổ giả định A33). Hành vi trong từng màn nằm ở component ghi trong cột Nội dung chính.

| # | Màn | Loại | Tới từ | Nội dung chính | Nhu cầu (nguồn) | Hành trình |
| --- | --- | --- | --- | --- | --- | --- |
| Mobile-1 | Đăng nhập | Vào app | Mở app khi chưa có phiên; 401; Đăng xuất | `mobile-login`: `web.login.title`, ô tên đăng nhập, ô mật khẩu, nút `web.btn.login`, dòng `mobile.help.admin` | Vào app; sai nền tảng; bị khóa (FR-2; Story 1.6) | Nhánh Lần đầu đăng nhập; nhánh Đăng nhập nhầm; nhánh Hết phiên |
| Mobile-2 | Đổi mật khẩu | Xếp chồng | Đăng nhập khi có cờ phải đổi mật khẩu; `mobile.btn.password` ở Hồ sơ | Mật khẩu hiện tại, mật khẩu mới, nhập lại; quy tắc mật khẩu dưới ô mới; nút `web.btn.password` | Cờ phải đổi; đổi từ Hồ sơ (FR-2; Story 1.6, 1.7) | Nhánh Lần đầu đăng nhập; nhánh Đổi máy |
| Mobile-3 | Bật thông báo | Xếp chồng | Sau lần đăng nhập đầu, Android 13 trở lên, khi app chưa hỏi quyền thông báo | `mobile-permission-explainer`: `mobile.perm.notif`, nút `btn.continue`, liên kết `mobile.btn.later` | Nhận thông báo đẩy trên Android 13+ (FR-33; C-7) | Nhánh Lần đầu đăng nhập |
| Mobile-4 | Cần xử lý | Tab | Mở app; tab; quay lại từ Mobile-6 | `mobile-task-row` theo thứ tự ở trên | Việc phải làm hôm nay (FR-42; memlog 23/11) | UJ-3 #4; chị Thu #2, #4; nhánh Lần đầu đăng nhập (rỗng) |
| Mobile-5 | Tất cả Nhiệm vụ | Tab | Tab | `mobile-filter-chips`, `mobile-task-row` mọi trạng thái | Mọi trạng thái, lọc, quá hạn (FR-40, FR-42; Story 7.1, 11.2) | UJ-3 #11; UJ-4 #4 |
| Mobile-6 | Chi tiết Nhiệm vụ | Xếp chồng | Dòng ở Mobile-4, Mobile-5, Mobile-11; thông báo đẩy | `mobile-detail-section` (gồm khối Công ty môi trường), `mobile-hazard-band`, `mobile-hazard-button`, `mobile-pending-evidence`, `mobile-action-bar` | Xem Nhiệm vụ; Nhận, Từ chối, Nộp Minh chứng, báo chất thải nguy hại; gọi Công ty môi trường và ghi Mốc đã báo (Story 7.2–7.7, 8.5, 8.8, 9.15, 12.9, 12.10) | Mọi hành trình |
| Mobile-7 | Từ chối | Sheet | "Từ chối…" ở Mobile-6 | `mobile-decline-sheet`: ô Lý do (bắt buộc), nút gửi | Lý do từ chối bắt buộc (FR-27; Story 7.6) | UJ-4 #3 |
| Mobile-8 | Chụp ảnh | Xếp chồng | "Nộp Minh chứng…" hoặc "Báo chất thải nguy hại…" ở Mobile-6 (qua Mobile-14 khi chưa có quyền); "Chụp thêm" ở Mobile-9, Mobile-10 | `mobile-camera`: khung ngắm, dải vị trí, nút chụp, hàng ảnh vừa chụp, "Xong" | Chụp trong app kèm vị trí, thời điểm (FR-29; Story 8.1; `ARCHITECTURE-SPINE.md` A4) | UJ-3 #5, #9; UJ-9 nhánh 1 #3 |
| Mobile-9 | Nộp Minh chứng | Xếp chồng | "Xong" ở Mobile-8 (Minh chứng) | `mobile-evidence-review`: ảnh, ghi chú tùy chọn, `mobile-companion-picker` (không bắt buộc), nút "Nộp Minh chứng" | Nộp Minh chứng; ghi Người đi cùng; hàng đợi khi mất mạng (FR-24, FR-29; NFR-10; Story 8.1, 8.2, 8.8) | UJ-3 #6, #9 |
| Mobile-10 | Báo chất thải nguy hại | Xếp chồng | "Xong" ở Mobile-8 (báo nguy hại) | `mobile-evidence-review` biến thể nguy hại: ảnh, ghi chú (bắt buộc), `mobile.hazard.consequence`, nút gửi | Báo chất thải nguy hại bằng ảnh và ghi chú (FR-51; Story 12.9) | UJ-9 nhánh 1 #2–3 |
| Mobile-11 | Thông báo | Tab | Tab | `list-row` mỗi thông báo, mới nhất trước, dấu chưa đọc; khối mời bật thông báo khi quyền đang tắt | Xem lại thông báo, mở Nhiệm vụ; Người đi cùng đọc thông báo Tạm dừng (FR-24, FR-44; NFR-6; Story 9.6, 12.9) | Nhánh Đọc lại thông báo; UJ-9 nhánh 1 |
| Mobile-12 | Hồ sơ | Tab | Tab | `mobile.profile.fields` (họ tên sửa được), `mobile.btn.password`, `web.btn.logout` | Đổi mật khẩu, sửa họ tên, đăng xuất (FR-2; Story 1.7) | Nhánh Đổi máy |
| Mobile-13 | Cần cập nhật app | Màn chặn | Mọi request nhận 426 | `mobile-update-blocker`: `mobile.update.title`, `message` của backend, `mobile.hazard.safety`, `mobile.update.body`, phiên bản đang cài, nút Thử lại | Chặn app cũ (Story 0.14; AD-1 quy tắc 6; C-12) | Nhánh App cũ |
| Mobile-14 | Máy ảnh và vị trí | Xếp chồng | Bấm "Nộp Minh chứng…" hoặc "Báo chất thải nguy hại…" khi chưa có quyền máy ảnh hoặc vị trí | `mobile-permission-explainer`: `mobile.perm.camera`, nút `btn.continue`; khi bị từ chối vĩnh viễn: `mobile.perm.denied`, `mobile.btn.open-settings` | Xin quyền đúng lúc dùng (C-7) | UJ-3 #5 |

Trạng thái của Mobile-6 (Tạm dừng, đã đóng, Chờ xét từ chối, có Minh chứng chờ gửi, có báo cáo nguy hại chờ gửi, mở từ bản đọc trên máy) không phải màn riêng: State Patterns, Vòng đời Nhiệm vụ trên app.

**Đường đi.**

- Mở app → (chưa có phiên) Mobile-1 → (cờ phải đổi mật khẩu) Mobile-2 → (lần đầu, Android 13+) Mobile-3 → Cần xử lý.
- Cần xử lý hoặc Tất cả Nhiệm vụ → một dòng → Mobile-6.
- Mobile-6 → Nhận Nhiệm vụ (ở lại Mobile-6) · Từ chối… → Mobile-7 → Mobile-6 · Nộp Minh chứng… → (chưa có quyền) Mobile-14 → Mobile-8 → Mobile-9 → Mobile-6 · Báo chất thải nguy hại… → (chưa có quyền) Mobile-14 → Mobile-8 → Mobile-10 → Mobile-6.
- Thông báo đẩy → Mobile-6 chồng lên ngăn xếp đang mở; app vừa mở từ thông báo thì chồng lên Cần xử lý; chưa có phiên thì qua Mobile-1 rồi mở đúng Nhiệm vụ (Story 9.7; Sổ giả định A29).
- Thông báo → một dòng → Mobile-6 (thông báo được đánh dấu đã đọc; Story 9.6).
- Hồ sơ → Đổi mật khẩu… → Mobile-2 → Hồ sơ. Hồ sơ → Đăng xuất → Mobile-1.
- Mọi màn, request nhận 426 → Mobile-13.

**Quy tắc ngăn xếp.** Mỗi tab giữ ngăn xếp của mình `[ASSUMPTION]` (Sổ giả định A42). Mobile-7 là sheet trên Mobile-6; không mở màn xếp chồng trên sheet hay `modal`. Nộp Minh chứng hoặc gửi báo nguy hại xong thì Mobile-8, Mobile-9, Mobile-10 rời ngăn xếp; nút quay lại từ Mobile-6 về danh sách, không về màn chụp `[ASSUMPTION]` (Sổ giả định A42). Nút Back của Android đi cùng đường với nút quay lại của `top-bar` ở mọi màn; ngoại lệ: Mobile-2 khi bắt buộc đổi mật khẩu và Mobile-13 không rời được bằng Back (Back ở Mobile-13 đưa app về nền; Back ở Mobile-2 khi bắt buộc đổi mật khẩu thì hiện `mobile.err.password-required`). Nhiệm vụ đang mở ở Mobile-7 đến Mobile-10 sang Tạm dừng thì lớp đó đóng, app về Mobile-6 (Interaction Primitives, Báo chất thải nguy hại).

**Đóng IA.** Mỗi màn Mobile-1 đến Mobile-14 có ít nhất một hành trình (cột Hành trình), và mỗi hành trình ở Key Flows dừng ở một màn trong bảng. Mỗi việc của Cán bộ phòng ban ở `.working/source-digest-flutter.md` §2 có chỗ ở cột Nhu cầu. Các việc nguồn không nêu (tìm kiếm, sắp theo tiêu chí khác Hạn chót, chỉ đường, gọi điện, nhắn với Cán bộ phường, thống kê cá nhân; `.working/source-digest-flutter.md` §2.12) không có màn (MB18).

## Voice and Tone

Giọng của câu chữ. Giọng thương hiệu ở `DESIGN.md` § Brand & Style; mọi chuỗi cụ thể ở § Copy Deck.

**Không xưng hô.** Không "bạn", "chị", "anh", "quý khách", không chào bằng tên. Câu trung tính, chủ ngữ là phản ánh hoặc phường. Ví dụ: "Phản ánh đã được xử lý xong."

**Thuật ngữ** giữ nguyên văn PRD §4: Phản ánh, Loại phản ánh, Lĩnh vực, Yêu cầu bổ sung, Khu vực, Chất thải nguy hại. Văn bản giao diện viết đủ "Loại phản ánh"; "B1 Loại phản ánh" là tên màn. Tên Lĩnh vực và Loại phản ánh lấy từ danh mục (`GET /resident/categories`), không viết cứng. Danh mục trả tên hiển thị đầy đủ, khác tên ngắn của PRD §4: ví dụ Lĩnh vực "Rác và vệ sinh môi trường" hiển thị "Rác và vệ sinh môi trường" (ánh xạ ở `.working/source-digest.md` §5.2). Không dùng thuật ngữ kỹ thuật với Người dân ("GPS", "ranh giới"); nói "trong phường Hòa Xuân".

**Nhãn trạng thái** (chốt; Người dân không bao giờ thấy enum tiếng Anh). Icon của từng nhãn ở `DESIGN.md` § Components, Chip trạng thái.

| Trạng thái (PRD §4.1) | Enum | Nhãn trong Mini App | Màu |
| --- | --- | --- | --- |
| Submitted | `SUBMITTED` | Đã gửi | `{colors.status-submitted}` |
| Received | `RECEIVED` | Đã tiếp nhận | `{colors.status-received}` |
| In Progress | `IN_PROGRESS` | Đang xử lý | `{colors.status-in-progress}` |
| Completed | `COMPLETED` | Đã xử lý xong | `{colors.status-completed}` |
| Rejected | `REJECTED` | Không được tiếp nhận | `{colors.status-rejected}` |
| Closed | `CLOSED` | Ngoài thẩm quyền | `{colors.status-closed}` |
| Có Yêu cầu bổ sung đang mở | — | Cần bổ sung thông tin | `{colors.warning}` |

"Cần bổ sung thông tin" thay chip của Đã tiếp nhận hoặc Đang xử lý khi phản ánh có Yêu cầu bổ sung đang mở; dòng thời gian vẫn ghi trạng thái thật.

**Thông báo do backend dựng câu** lúc đọc (Story 9.1, 9.3); Mini App chỉ hiển thị tiêu đề và nội dung backend trả. Câu của backend theo cùng quy tắc: không xưng hô, nêu tên Loại phản ánh trong ngoặc kép, dùng đúng nhãn ở bảng Nhãn trạng thái. Ví dụ: `notif.progress`. Không có tên cán bộ, tên Đơn vị xử lý hay nội dung Nhiệm vụ (FR-31).

**Câu lỗi.** Nói việc gì xảy ra, cái gì còn giữ, làm gì tiếp. Khi backend trả `message`, hiển thị nguyên văn `message`. Không hiện mã lỗi, không câu "Đã xảy ra lỗi" trơn, không dấu chấm than.

| Do | Don't |
| --- | --- |
| "Phản ánh đã được xử lý xong." | "Chúc mừng! Phản ánh của bạn đã được xử lý." |
| "Đã nhận phản ánh" | "Gửi thành công" kèm biểu tượng cảm xúc |
| "Ảnh 3 chưa tải lên được." | "Upload failed" hoặc "Lỗi 413" |
| Nhãn "Đang xử lý" | Enum "IN_PROGRESS" hoặc "In Progress" |
| "Vị trí lấy từ: định vị điện thoại" | "Nguồn: GPS" |
| "Gọi 115 · Cấp cứu" | "Gọi 115" trơn, chức năng chỉ ở nhãn đọc |
| Câu ngắn, đủ ý, tiếng Việt có dấu | Xưng hô, chào tên, dấu chấm than, emoji |

### Web

Cùng giọng với Mini App: **không xưng hô**, không chào tên, không dấu chấm than, tiếng Việt có dấu. Câu cho cán bộ ngắn, nghiệp vụ, dùng đúng thuật ngữ PRD §4; các thuật ngữ hiện trên giao diện Web: Nhóm phản ánh, Phản ánh đại diện, Đề xuất gom, Ảnh bị gắn cờ, Mức gợi ý, Mức cuối, Gợi ý phân luồng, Đơn vị chủ trì, Đơn vị phối hợp, Nhiệm vụ, Người nhận, Người đi cùng, Hạn chót, Minh chứng, Nghiệm thu, Kiểm tra hiện trường, Xác minh hiện trường, Yêu cầu bổ sung, Cờ nguy hại, Cảnh báo đỏ, Kết thúc xử lý nguy hại, Mốc đã đọc, Mốc đã xử lý, Mốc đã trả lời công dân, Công ty môi trường, Mốc đã báo Công ty môi trường. Tên người hiện bằng họ tên Admin đã nhập, không thêm "anh", "chị". Tên Đơn vị xử lý, Lĩnh vực, Loại phản ánh lấy từ danh mục.

**Cán bộ không bao giờ thấy enum** (`IN_PROGRESS`, `PENDING`, `HAZARD_LOCKED`…) hay tên trạng thái tiếng Anh. Mọi trạng thái hiện bằng `status-chip` với nhãn ở hai bảng dưới. Trạng thái kỹ thuật `MERGED` không hiện ở danh sách nào (AD-7 quy tắc 7).

**Nhãn trạng thái Nhóm trên Web.** Nơi chốt chữ nhãn; icon và màu ở `DESIGN.md` § Components, Web — Trạng thái, nối bằng cột trạng thái gốc.

| Trạng thái (PRD §4.1) | Nhãn Web | Nhãn Mini App | Loại nguồn |
| --- | --- | --- | --- |
| Submitted | Chờ tiếp nhận | Đã gửi | chờ duyệt `[ASSUMPTION]` (W12) |
| Received | Đã tiếp nhận | Đã tiếp nhận | nhãn Mini App, chờ duyệt cho Web `[ASSUMPTION]` (W12) |
| In Progress | Đang xử lý | Đang xử lý | như trên |
| Completed | Đã xử lý xong | Đã xử lý xong | như trên |
| Rejected (từng Phản ánh) | Đã từ chối | Không được tiếp nhận | chờ duyệt `[ASSUMPTION]` (W12) |
| Closed | Ngoài thẩm quyền | Ngoài thẩm quyền | nguyên văn PRD |

**Nhãn trạng thái Nhiệm vụ** (chờ duyệt `[ASSUMPTION]`, W12; icon và màu ở `DESIGN.md`).

| Trạng thái (PRD §4.1) | Nhãn Web |
| --- | --- |
| Assigned | Đã giao |
| Accepted | Đã nhận |
| Declined | Người nhận từ chối (không dùng "Bị từ chối": gần "Đã từ chối" của Phản ánh và là nhãn Mini App đã bỏ) |
| Submitted | Chờ nghiệm thu |
| Approved | Đã duyệt |
| Returned | Bị trả lại |
| Cancelled | Đã thu hồi |
| On Hold | Tạm dừng |

Nhiệm vụ phối hợp ngoài hệ thống dùng cùng nhãn theo đường rút gọn của nó (Đã giao, Đã nhận khi ghi "đã báo", Đã duyệt khi ghi kết quả, hoặc Đã thu hồi), kèm chữ `web.ext.label` trên dòng.

**Mức ưu tiên** (nguyên văn PRD): Thấp · Trung bình · Cao. Mức của AI luôn kèm chữ "Mức gợi ý:" để không lẫn với Mức cuối (bảng dưới). Trạng thái Cờ: `web.hazard.flag-states`.

**Chuỗi nguyên văn PRD** (Loại nguồn "nguyên văn PRD" ở Copy Deck): không viết hoa lại, không thêm dấu câu vào giữa. Ở đầu chip lọc, chữ cái đầu được viết hoa ("Chưa đọc 2").

**Nút và hộp xác nhận** (HIG).

- Nhãn nút bắt đầu bằng động từ và nêu đúng việc: "Tiếp nhận và chuyển…", "Giao 3 Nhiệm vụ", "Duyệt". Không "OK", không "Có/Không", không "Xác nhận" trơn.
- Nhãn có "…" khi nút chỉ mở `web-modal`, biểu mẫu trong bước hay màn khác mà chưa ghi gì; nút ghi ngay thì không có "…".
- Tiêu đề hộp nêu việc cụ thể, dạng câu hỏi khi cần chọn ("Từ chối Phản ánh này?"), không "Xác nhận" hay "Lỗi". Thân hộp nêu hệ quả trong một, hai câu; có câu "Không hoàn tác được." khi đúng như vậy.
- Thành công: câu quá khứ nêu việc và kết quả, ví dụ `web.msg.completed`. Không "Thành công", không "Thao tác hoàn tất".

**Câu lỗi** theo Mini App (§ Voice and Tone); không hiện mã lỗi (`409`, `INVALID_STATE`). Thêm cho Web: nút bị khóa luôn có dòng lý do ngay cạnh, nguyên văn khi nguồn có câu (FR-53; Story 6.1, 6.3).

| Do | Don't |
| --- | --- |
| "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi." | "Cập nhật thành công!" |
| Nhãn "Chờ nghiệm thu" | "SUBMITTED" hoặc "Submitted" |
| "Mức gợi ý: Cao" | "Cao (AI)" hoặc chỉ "Cao" |
| "Đã tiếp nhận và chuyển cho {họ tên}." | "Anh Minh đã được giao", "Bạn đã chuyển Nhóm" |
| Nút "Từ chối Phản ánh…" mở hộp có ô lý do | Nút "Xóa", hoặc nút đỏ nổi bật làm nút chính |
| "Nhóm vừa được người khác cập nhật. Trang đã tải lại trạng thái mới." | "409 Conflict", "INVALID_STATE" |

### Mobile

Cùng giọng với Mini App và Web: **không xưng hô**, không chào tên, không dấu chấm than, không emoji, tiếng Việt có dấu. Câu cho Cán bộ phòng ban ngắn và đặt việc lên trước, để đọc được khi đứng ngoài nắng: "Chưa có vị trí. …", không "Để nộp được Minh chứng, …". Tên người là họ tên Admin đã nhập, không thêm "anh", "chị".

**Thuật ngữ** nguyên văn PRD §4: Nhiệm vụ, Người nhận, Người đi cùng, Hạn chót, Minh chứng, Nghiệm thu, Đơn vị xử lý, Đơn vị chủ trì, Đơn vị phối hợp, Mức cuối, Xác minh hiện trường, Chất thải nguy hại, Mốc đã đọc, Phản ánh, Loại phản ánh, Khu vực, Công ty môi trường, Mốc đã báo Công ty môi trường. Đối tượng công việc luôn là "Nhiệm vụ", không "khiếu nại" như cách gọi của chủ dự án khi mô tả (memlog 23/11). "Nhận Nhiệm vụ" viết hoa thuật ngữ, dù hành trình ghi "Nhận nhiệm vụ" `[ASSUMPTION]` (Sổ giả định A31). Tên Đơn vị, Loại phản ánh, Khu vực lấy từ dữ liệu backend, không viết cứng.

**Cán bộ phòng ban không bao giờ thấy enum** (`ASSIGNED`, `ON_HOLD`…) hay tên trạng thái tiếng Anh. Trạng thái app chưa biết (enum lạ, đọc thành `UNKNOWN`; Story 0.14) không hiện chip; dòng vẫn mở được Chi tiết `[ASSUMPTION]` (Sổ giả định A42).

**Nhãn trạng thái Nhiệm vụ trên app** (chốt, memlog 23/11; id `mobile.status.task`). Nhãn viết theo góc của Người nhận, khác bảng Web viết theo góc người giao (mâu thuẫn F-9 của source-digest-flutter). Icon và màu giống bảng Web, nối bằng cột trạng thái gốc (`DESIGN.md` § Components, Mobile); Nếu W12 đổi bảng Web thì icon và màu ở đây đổi theo, chữ giữ nguyên.

| Trạng thái (PRD §4.1) | Nhãn app | Nhãn Web (W12) |
| --- | --- | --- |
| Assigned | Chờ nhận | Đã giao |
| Accepted | Đang xử lý | Đã nhận |
| Declined, chưa xét | Chờ xét từ chối | Người nhận từ chối |
| Declined, đã đóng (lý do được chấp nhận) | Đã từ chối | Người nhận từ chối |
| Submitted | Chờ nghiệm thu | Chờ nghiệm thu |
| Approved | Đã duyệt | Đã duyệt |
| Returned | Bị trả lại | Bị trả lại |
| Cancelled | Đã thu hồi | Đã thu hồi |
| On Hold | Tạm dừng | Tạm dừng |

Hai nhãn Declined dùng chung icon và màu, chỉ khác chữ. "Đang xử lý" trùng chữ với nhãn Nhóm In Progress của Mini App và Web, nhưng Cán bộ phòng ban không thấy trạng thái Nhóm, nên không lẫn. "Đã từ chối" (Declined đã đóng, `user-x`) cũng trùng chữ với nhãn Phản ánh Rejected của Mini App và Web (`circle-x`), đây là lý do Web tránh "Bị từ chối". Cán bộ phòng ban không thấy nhãn Phản ánh. Khi trao đổi với Cán bộ phụ trách nên nói "Nhiệm vụ đã từ chối" (W12).

**Nhãn suy ra** (không phải trạng thái; hiện cạnh chip, cách tính ở State Patterns, Nhãn suy ra): "quá hạn", "sắp quá hạn" (chữ nguyên văn PRD, `web.label.task`), "Minh chứng chờ gửi" (nguyên văn Story 8.2, `mobile.label.pending`) và "Báo cáo nguy hại chờ gửi" (`mobile.label.pending-hazard`). "chưa đọc" không có chữ trên màn: chỉ là chấm và nhãn đọc `sr.unread`.

**Hai câu On Hold** (mâu thuẫn F-10 của source-digest-flutter; không đổi nghĩa). Dải đỏ và dòng Nhiệm vụ Tạm dừng dùng câu của FR-42, `web.hazard.onhold`; dải thêm dòng thứ hai `mobile.hazard.onhold-leave` "Rời hiện trường." vì Story 9.7 và FR-33 ghi nội dung On Hold có "rời hiện trường" `[ASSUMPTION]` (Sổ giả định A21; chạm ĐỈNH UJ-9 nhánh 1, chờ chủ dự án duyệt). Thông báo đẩy `TASK_ON_HOLD`, `TASK_CANCELLED` thu hồi vì chất thải nguy hại, và dải đỏ của Nhiệm vụ đã thu hồi vì chất thải nguy hại dùng câu của Story 9.7, `mobile.hazard.leave` `[ASSUMPTION]` (Sổ giả định A21). Với Nhiệm vụ dọn rác (Lĩnh vực thí điểm), dải đỏ khi Tạm dừng và nội dung `TASK_ON_HOLD`, `TASK_ON_HOLD_COMPANION` thêm câu `mobile.hazard.call-stop` "Gọi ngay cho đơn vị đang dọn để dừng lại" (FR-33, FR-42; Story 9.6, 12.10; chot quyết định 60). Không viết hoa toàn câu, không thêm "NGUY HIỂM", không biểu tượng còi.

**Nút.** Nhãn bắt đầu bằng động từ và nêu đúng việc. Có "…" khi nút chỉ mở sheet hay màn khác: "Từ chối…", "Nộp Minh chứng…", "Báo chất thải nguy hại…", "Đổi mật khẩu…". Nút ghi ngay không có "…": "Nhận Nhiệm vụ", "Gửi lý do từ chối", "Nộp Minh chứng", "Báo chất thải nguy hại". Không "OK", "Đồng ý", "Xác nhận" trơn.

**Lý do của Cán bộ phường** (trả lại, thu hồi, kết quả xét lý do từ chối) hiện nguyên văn, đủ chữ, không cắt bớt, kèm loại và thời điểm (`mobile.detail.reason`). Thông báo đẩy không mang lý do; lý do chỉ có trong Chi tiết (mâu thuẫn F-12 của source-digest-flutter).

**Thành công** là câu quá khứ nêu việc: `mobile.msg.accepted`, `mobile.msg.evidence-sent`. **Câu lỗi** theo Mini App (§ Voice and Tone): nói việc gì xảy ra, cái gì còn giữ, làm gì tiếp; có `message` của backend thì hiện nguyên văn; không hiện mã lỗi. Thêm cho app: khi mất mạng luôn nói rõ dữ liệu nằm ở đâu ("đã lưu trên máy", "chữ đã nhập vẫn giữ"), và chỉ nói "đã lưu" sau khi ghi xong. Khi app không cho báo nguy hại (Chờ nghiệm thu, Mobile-13), câu an toàn cố định `mobile.hazard.safety` nói việc phải làm, không nói lý do kỹ thuật (memlog 23/11).

| Do | Don't |
| --- | --- |
| "Đã gửi Minh chứng" | "Upload thành công!" kèm biểu tượng cảm xúc |
| Nhãn "Chờ nhận" | "ASSIGNED", hoặc "Đã giao" (nhãn của người giao) |
| "Chưa có mạng. Minh chứng đã lưu trên máy và sẽ tự gửi khi có mạng." | "Lỗi mạng", "Network error" |
| "Dừng xử lý, không tiếp xúc chất thải" trên dải đỏ đặc | "NGUY HIỂM!" in hoa, biểu tượng còi |
| "Nhận Nhiệm vụ" | "OK", "Đồng ý" |
| Tab "Cần xử lý" | Tab "Khiếu nại cần xử lý" |

## Component Patterns

Hành vi. Hình ở `DESIGN.md` § Components, cùng tên. Bảng nêu quy tắc chính; component có thêm quy tắc thì ghi ở khối **Chi tiết theo component**, luôn theo thứ tự **Hành vi · Trạng thái · Đọc · Ràng buộc**. Câu chữ ghi bằng id của § Copy Deck; nhãn nút ghi bằng tên ngắn.

| Component | Dùng ở | Quy tắc chính |
| --- | --- | --- |
| Nút chính (`button-primary`) | Chân wizard (Tiếp, Gửi), 2a, 2b, Xác nhận (Về Trang chủ), Chi tiết (Trả lời), Trả lời (Gửi trả lời), chấm sao (Gửi đánh giá), `modal` (Ở lại) | Tối đa một nút chính mỗi màn; nút trong `modal` không tính vào màn bên dưới. Nhãn ở 2a, 2b: bảng Phân vai nút. |
| Nút Gửi phản ánh (`button-primary-hero`) | Trang chủ | Luôn chạm được, kể cả khi danh sách lỗi hay mất mạng. Chưa đăng ký → 2a; đã đăng ký → B1. Phụ đề `home.hero-sub`. |
| Nút phụ (`button-secondary`) | Xác nhận (Xem phản ánh này), mất mạng (Về Trang chủ), lỗi (Thử lại), hàng ảnh lỗi (Thử lại, Bỏ ảnh), B3 (Dùng vị trí hiện tại, Đặt ghim ở giữa bản đồ), `modal` (Bỏ, Xóa) | Không bao giờ đứng một mình thay nút chính trong chân wizard. Khi khóa: nền `{colors.line}`, chữ `{colors.ink-secondary}`, cùng quy tắc `aria-disabled` như nút chính. |
| Nút gọi điện (`button-call`) | Chi tiết Ngoài thẩm quyền (1022), khối nguy hại (115, 114) | Nhãn nhìn thấy gồm số và chức năng (`call.*`), nhãn đọc giống hệt. Xếp một cột, rộng hết vùng nội dung, không chia đôi hàng. |
| Liên kết (`text-link`) | Xem tất cả (Trang chủ → Phản ánh của tôi), Mở lại (bản nháp), Xóa bản nháp, Thử lại ở cuối danh sách | Đi tới màn khác hoặc gọi lại việc vừa lỗi; không dùng liên kết cho thao tác ghi dữ liệu không hỏi lại. |
| Thanh đầu trang (`top-bar`) | Mọi màn xếp chồng | Nút quay lại (icon `arrow-left`) về màn trước, giữ dữ liệu đã nhập trong luồng gửi. |
| Thanh tab dưới (`bottom-tab-bar`) | Bốn màn cấp 1 | zmp-ui `BottomNavigation`; nhãn `tab.labels`. Ẩn ở mọi màn xếp chồng, kể cả Xác nhận đã nhận. Chạm tab đang mở thì cuộn lên đầu danh sách. |
| Dòng danh sách (`list-row`) | Trang chủ, Phản ánh của tôi, Thông báo, Hồ sơ; dòng xem lại ở B4 | Chạm cả dòng mở Chi tiết (hoặc màn đích). Không vuốt để xóa hay thao tác ẩn. |
| Chip trạng thái (`status-chip`, `status-chip-header-completed`) | Mọi dòng phản ánh, đầu Chi tiết | Chỉ đọc, không chạm. Chữ lấy từ bảng Nhãn trạng thái. Đầu Chi tiết khi Đã xử lý xong dùng `status-chip-header-completed`. Nhãn nguy hại là biến thể của chip (An toàn chất thải nguy hại). |
| Mục chọn Lĩnh vực/Loại phản ánh (`category-picker`) | B1 | Chỉ mở một Lĩnh vực một lúc; chọn đúng một Loại phản ánh. Loại và Lĩnh vực đang ẩn không có trong danh sách. |
| Thanh tiến độ 4 bước (`wizard-progress`) | B1-B4 | Chỉ hiển thị, không chạm để nhảy bước. Tiêu đề bước `wiz.step`; nhãn đọc `sr.progress`. Sang bước mới thì tiêu điểm tới dòng này. |
| Chân wizard (`wizard-footer`) | B1-B4 | Chứa đúng một nút chính (Tiếp hoặc Gửi) và dòng lý do khi nút khóa. Nội dung cuộn ở vùng phía trên chân, không nằm dưới chân. |
| Ô ảnh (`photo-tile`) | B2, Trả lời Yêu cầu bổ sung | Thêm ảnh gọi `chooseImage` (album hoặc camera) sau lời giải thích quyền. Mỗi ảnh tải lên riêng; lỗi ảnh này không chặn ảnh khác. Thứ tự ảnh là thứ tự thêm. |
| Ô nhập (`text-input`) | B2 (mô tả), B3 (vị trí), 2a (số điện thoại khi `SELF_ENTRY`), Hồ sơ (họ tên), Trả lời Yêu cầu bổ sung | Mô tả là tùy chọn. Chữ gợi ý trong ô không thay nhãn. Lỗi hiện dưới ô khi rời ô hoặc khi chạm nút chính, không hiện khi đang gõ. |
| Bản đồ và ghim (`map-pin`) | B3, bản đồ nhỏ ở dòng xem lại B4 | Đặt, dời ghim và phóng to: Interaction Primitives, Đặt và dời ghim. Bản đồ nhỏ ở B4 chỉ xem, chạm thì về B3. |
| Khối lưu ý an toàn (`safety-note`, `safety-note-hazard`) | B1, B2; dòng danh sách và Chi tiết khi Cờ Đã xác nhận | Cố định, không đóng được, không chạm được (trừ nút gọi trong khối nguy hại). Điều kiện hiện: bảng An toàn chất thải nguy hại. |
| Khối thông báo trong màn (`inline-message`) | Mọi màn có lỗi chặn hoặc thông tin trạng thái; Chi tiết (khối Yêu cầu bổ sung, dòng Đã trả lời) | Đặt sát chỗ liên quan (trên nút chính, dưới bản đồ, dưới lưới ảnh), không dùng hộp thoại. Lỗi tạm thời không chặn dùng `snackbar`. |
| Cặp ảnh trước/sau (`before-after`) | Chi tiết khi Đã xử lý xong | Ảnh trước là ảnh của chính Người gửi (không có ảnh bị loại). Ảnh sau lấy từ Minh chứng đã duyệt của Đơn vị chủ trì, hoặc ảnh Kết thúc xử lý nguy hại (Story 9.4). |
| Xem ảnh toàn màn (`image-viewer`) | Chi tiết (ảnh đã gửi, cặp trước/sau) | zmp-ui `ImageViewer`. Đổi ảnh bằng nút mũi tên, không bắt buộc vuốt; vuốt ngang vẫn dùng được. Nút, bộ đếm: `sr.viewer`. Mỗi ảnh đọc `alt` như ở `before-after`. |
| Dòng thời gian (`timeline`) | Chi tiết | Mốc lấy từ lịch sử của chính Phản ánh, theo thứ tự thời gian, không kèm tên người thao tác (Story 9.2). Chỉ hiện mốc đã xảy ra; không vẽ mốc tương lai. |
| Khối chấm sao (`rating`) | Chi tiết, chỉ khi Đã xử lý xong và chưa đánh giá | Gửi một lần, không sửa (FR-45, thuộc danh sách cắt được khi trễ). Không nhắc, không chặn khi bỏ qua. Ẩn ở mọi trạng thái khác. |
| Đăng ký lần đầu (`consent-block`) | 2a, 2b | Hai màn, mỗi màn một nút chính (bảng Phân vai nút). Đồng ý nằm ở 2b, sau 2a; những lần gửi sau không hỏi lại. |
| Hộp thoại xác nhận (`modal`) | B1 (`modal.discard`), B4 của bản nháp (`modal.delete-draft`) | Chỉ cho việc không hoàn tác được trên máy. Hai nút: Ở lại (nút chính) và hành động (Bỏ, Xóa; nút phụ chữ đỏ). Không chồng hai hộp. |
| Thanh báo ngắn (`snackbar`) | B2 (bỏ ảnh), lỗi tạm thời không chặn ở mọi màn | zmp-ui `Snackbar`, đọc qua `role="status"`, không chặn thao tác. Không dùng cho lỗi chặn. Không che nút chính. |
| Khung chờ (`skeleton`) | Trang chủ (khu phản ánh gần đây, kể cả lúc đăng nhập ngầm), danh sách, B1, Chi tiết, Hồ sơ, 2b (nội dung đồng ý) | Theo bố cục thật của màn, không vòng quay toàn màn. Vùng chờ có `aria-busy="true"` và nhãn đọc `sr.loading`. Thay bằng nội dung khi xong, hoặc bằng `inline-message` khi lỗi. |

**Chi tiết theo component.**

`button-primary`
- Trạng thái: chưa đủ điều kiện thì khóa bằng `aria-disabled="true"`, không dùng thuộc tính `disabled`; nút vẫn nằm trong thứ tự tiêu điểm. Đang gửi: khóa, nhãn `btn.sending`, chặn chạm lần hai.
- Đọc: dòng lý do gắn với nút bằng `aria-describedby`. Chạm khi khóa: đọc lý do qua `role="alert"` và đưa tiêu điểm tới phần còn thiếu (Story 2.2 "chỉ rõ phần còn thiếu").

`button-primary-hero`
- Trạng thái: chạm khi đăng nhập ngầm chưa xong thì phụ đề đổi `home.hero-connecting`, mở màn đích khi xong. Có bản nháp chưa gửi: vẫn mở luồng mới, không ghi đè bản nháp `[ASSUMPTION]`.

`button-call`
- Hành vi: chạm mở trình gọi của điện thoại qua liên kết `tel:1022`, `tel:115`, `tel:114` với số đã điền; không tự quay số. Dưới nhóm nút có dòng số điện thoại dạng chữ chọn được (`call.fallback`), làm phương án khi `tel:` không mở.
- Trạng thái: khi khóa, nền `{colors.line}`, chữ `{colors.ink-secondary}`, như nút phụ.
- Ràng buộc: hành vi `tel:` và API tương ứng của zmp-sdk trong webview Zalo chưa kiểm trên máy thật (Open Questions 13).

`top-bar`
- Hành vi: ở B1, quay lại khi đã chọn Loại phản ánh hoặc có ảnh thì mở `modal.discard`. Nút Back của Android và cử chỉ vuốt quay lại của iOS đi cùng đường với nút quay lại: cùng hộp hỏi ở B1, cùng khóa khi đang gửi `[ASSUMPTION]`. Lý do: chưa quan sát Android.
- Trạng thái: ở B4 đang gửi, nút quay lại khóa.
- Đọc: nhãn đọc `sr.back`.

`bottom-tab-bar`
- Hành vi: huy hiệu Thông báo lấy từ `GET /resident/notifications/unread-count`, gọi khi Mini App mở và khi quay lại màn cấp 1 (Story 9.3).
- Đọc: nhãn đọc tab Thông báo `sr.tab-notif`.

`list-row`
- Hành vi: dòng thông báo chưa đọc có chấm và tên đậm; chạm thì đánh dấu đã đọc một lần rồi mở Chi tiết. Danh sách phân trang: tải thêm khi cuộn tới cuối `[ASSUMPTION]`; hết danh sách thì không thêm dòng nào. Dòng xem lại ở B4: bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí; chạm một dòng về đúng bước đó.
- Trạng thái: tải thêm lỗi thì dòng `err.list-more` + Thử lại ở cuối, dòng đã tải giữ nguyên.
- Đọc: dòng chưa đọc có nhãn đọc `sr.unread`; dòng xem lại ở B4 có nhãn đọc `sr.review-row`.

`category-picker`
- Hành vi: mở Lĩnh vực khác thì đóng cái trước. Chọn Loại thuộc Lĩnh vực thí điểm thì `safety-note` hiện ngay dưới dòng đó (An toàn chất thải nguy hại).
- Đọc: dòng Lĩnh vực là nút có `aria-expanded`. Loại phản ánh của Lĩnh vực đang mở nằm trong `role="radiogroup"` có nhãn là tên Lĩnh vực; mỗi Loại là radio có `aria-checked`. Mở Lĩnh vực khác thì đọc `sr.domain-switch`. Thứ tự đọc ở B1: dòng Loại đang chọn → khối lưu ý an toàn → các dòng còn lại.

`wizard-footer`
- Hành vi: chân cố định ở đáy khi chiều cao chân không quá 25% khung nhìn; vượt quá (cỡ chữ lớn, máy thấp, bàn phím đang mở) thì chân thành tĩnh, nằm cuối nội dung. Vùng cuộn đặt `scroll-padding-bottom` bằng chiều cao chân cộng 16px, đo lại khi cỡ chữ đổi hoặc bàn phím mở; điều khiển nhận tiêu điểm được cuộn vào giữa vùng nhìn (`scrollIntoView` với `block: 'center'`). Khi bàn phím mở (ô mô tả), nút đi tiếp vẫn tới được bằng cuộn (Story 2.2).
- Đọc: dòng lý do đổi thì đọc qua `role="status"`.

`photo-tile`
- Hành vi: mỗi ảnh nén trên máy về tối đa 2 MB rồi mới tải lên; ảnh album có thể là PNG, lớn hơn 7 MB (`ARCHITECTURE-SPINE.md` S1, AD-14). Bỏ ảnh: ảnh rời ngay, `snackbar` `b2.removed`. Đủ số tối đa (mặc định 5, lấy từ `/config`) thì ô Thêm ảnh ẩn. Bộ đếm `b2.counter`.
- Trạng thái: ô đang tải hiện trạng thái đang tải. Ảnh lỗi rời lưới, thành một hàng dưới lưới với câu lỗi (`err.photo-upload`), Thử lại, Bỏ ảnh; Thử lại thành công thì ảnh về lưới đúng thứ tự.
- Đọc: nhãn đọc `sr.photo`.

`text-input`
- Hành vi: ô số điện thoại dùng bàn phím số; lỗi định dạng hiện theo trường từ backend (dạng số hợp lệ: `consent-block`). Mô tả dài tối đa 300 từ (chốt 24/12/2026, quyết định 65); cách đếm từ còn mở (Open Questions 5). Ô vị trí ở B3 nhận tối đa 200 ký tự, đặt trong setting `[ASSUMPTION]` (Story 2.4); cách dùng ở Interaction Primitives, Nhập vị trí.

`map-pin`
- Ràng buộc: B3 phải chạy được với cả MapLibre và Leaflet 1.9.4 + `protomaps-leaflet`, vì S6 (MapLibre trong webview Mini App) **chưa chạy trên điện thoại** (`ARCHITECTURE-SPINE.md` S6; Story 2.3). Spine chỉ đặc tả ghim, ranh giới, nút điều khiển, nguồn vị trí; nền bản đồ do thư viện vẽ. Hai cách đọc cùng một file bản đồ trên máy chủ của dự án. Dòng ghi công OpenStreetMap và Protomaps luôn thấy được, không bị ghim hay nút che.

`safety-note`, `safety-note-hazard` — **An toàn chất thải nguy hại.** Đây là nơi duy nhất ghi quy tắc hiện lưu ý và cảnh báo nguy hại; các mục khác trỏ về đây.

| Chỗ | Điều kiện hiện | Hiện gì |
| --- | --- | --- |
| B1, trước khi chụp | Chọn Loại phản ánh thuộc Lĩnh vực thí điểm (Rác và vệ sinh môi trường). Đổi sang Loại khác thì khối ẩn; không hiện với Lĩnh vực khác | `safety-note` (`b1.safety`) **ngay dưới dòng Loại vừa chọn**, không ở cuối danh sách. Khối được cuộn vào vùng nhìn, đọc một lần qua `role="status"` kèm tiêu đề, và gắn với radio đang chọn bằng `aria-describedby`. Không chặn đi tiếp (FR-6) |
| B2, lúc chụp | Loại phản ánh thuộc Lĩnh vực thí điểm | Dòng nhắc `b2.safety` đứng phía trên ô Thêm ảnh, kèm icon cảnh báo. Không chặn |
| Dòng danh sách và đầu Chi tiết | Cờ nguy hại của Nhóm ở Đã xác nhận | Nhãn nguy hại: icon tam giác cảnh báo và `hazard.label`; trên dòng danh sách là dòng riêng dưới chip |
| Chi tiết, ngay dưới đầu trang | Cờ nguy hại của Nhóm ở Đã xác nhận | `safety-note-hazard`, `role="region"` có nhãn `sr.hazard`: `hazard.label`, `hazard.advice`, hai nút `call.115` và `call.114` xếp một cột, dòng `call.fallback` |

- **Không hiện** khi Cờ Chờ xác nhận, khi Cờ bị gỡ, khi Cờ Đã xử lý (Story 12.21). Gỡ Cờ Đã xác nhận thì có thông báo đính chính (FR-32).
- **Không bao giờ hiện** nhãn AI, độ tin cậy, nguồn của Cờ cho Người dân (Story 12.21).
- Giọng bình tĩnh. Nhãn nguy hại là nguyên văn PRD; lời khuyên an toàn chưa có câu nguyên văn (Open Questions 11). Không chữ in hoa, không biểu tượng còi báo động. Dấu hiệu nhận ra khối là icon và viền bao, không phải màu nền.

`inline-message`
- Hành vi: biến thể yêu cầu là khối `ycbs.title` với nội dung yêu cầu nguyên văn và thời điểm; nút chính Trả lời ngay dưới khối. Trả lời xong: khối yêu cầu thay bằng biến thể thông tin một dòng `ycbs.answered`.
- Đọc: lỗi chặn đọc qua `role="alert"`; thông tin qua `role="status"`. Khi khối thay thân màn (B4 mất mạng), tiêu điểm chuyển vào tiêu đề của khối.

`before-after`
- Hành vi: khung dưới 360px hoặc cỡ chữ từ 125%: xếp một cột, Trước rồi Sau. Chạm ảnh mở `image-viewer`.
- Trạng thái: ảnh tải lỗi thì hiện `err.detail-photo` + chạm để thử lại.
- Đọc: hai ảnh là một nhóm `role="group"` tên `sr.before-after`; mỗi ảnh có `alt` bằng chú thích (`detail.photo-caption`), kèm ngày giờ nếu có; nhãn Trước/Sau in trên ảnh đặt `aria-hidden`.

`rating`
- Hành vi: chạm sao chọn số sao, chạm sao khác để đổi trước khi gửi. Gửi đánh giá khóa tới khi chọn ít nhất 1 sao. Câu: `rating.title`; gửi xong: `rating.done`.
- Trạng thái: đang gửi thì nhãn `btn.sending`. Lỗi hoặc mất mạng: `inline-message` `err.rating` + Thử lại, giữ số sao đã chọn. Backend trả `ALREADY_EXISTS`: hiện số sao đã lưu.
- Đọc: nhãn đọc `sr.star`; sao đã chọn có `aria-pressed`.

`consent-block`
- Hành vi:
  - 2a: chạm nút chính mở hộp hỏi quyền của Zalo; Zalo cho phép thì sang 2b, vì lần chạm đó là hành động đi tiếp. Nguồn số điện thoại theo cấu hình: `ZALO` (mặc định, `demo` dùng) hoặc `SELF_ENTRY` (tự nhập, không xác minh, lưu `phoneVerified=false`). Với `SELF_ENTRY`, 2a là ô nhập số (10 chữ số bắt đầu bằng 0, hoặc +84 kèm 9 chữ số; lỗi theo trường) và nút Tiếp tục (`ARCHITECTURE-SPINE.md` AD-6 quy tắc 4; Story 1.9).
  - 2b: dòng số đã nhận chỉ hiện khi Mini App đã có số (backend đã đổi token, hoặc `SELF_ENTRY`; Open Questions 8). Nội dung đồng ý do backend cấp theo phiên bản (`GET /resident/consent`), Mini App không viết cứng; phạm vi theo FR-8, §8.1 và Story 2.1. Đầu màn là tóm tắt ba dòng `reg.2b.sum`; chi tiết nằm sau dòng gập mở `reg.2b.toggle`, đóng sẵn, mỗi mục một tiêu đề nhỏ và câu ngắn, cuộn trong màn. Nút Tôi đồng ý là hành động rõ ràng, hoàn tất đăng ký; không có ô đánh dấu sẵn.
  - Xong: vào B1 (khi tới từ Gửi phản ánh), về Hồ sơ (khi tới từ Hồ sơ), hoặc về B4 và gửi tiếp (khi hỏi lại vì đổi phiên bản). Quay lại bằng thanh đầu trang: 2b về 2a, 2a về màn đã mở cổng; không gửi gì. Không đồng ý thì không gửi được; quay lại màn trước, giữ nội dung đã nhập (Story 2.1).
  - Hỏi lại khi nội dung đồng ý đổi phiên bản: chạm Gửi ở B4 mở 2b, đồng ý xong về B4 và gửi tiếp `[ASSUMPTION]`. Lý do: chờ xác nhận (Open Questions 7). Backend trả `CONSENT_REQUIRED` lúc gửi cũng mở 2b.
- Trạng thái: token số điện thoại hết hạn (token của `getPhoneNumber` sống 2 phút) thì Mini App giữ việc đã đồng ý trong phiên đăng ký, về 2a với `err.phone-expired`; chia sẻ lại xong thì hoàn tất đăng ký, không bắt đọc và đồng ý lại. Thời điểm backend đổi token chưa chốt (Open Questions 8).
- Đọc: dòng gập mở là nút có `aria-expanded`, không phải nút phụ.
- Ràng buộc: không có mục rút đồng ý hay xóa tài khoản ở v1; quy tắc chưa có (Open Questions 16).

**Phân vai nút ở Đăng ký lần đầu** (`consent-block`):

| Màn | Nút chính | Điều khiển khác |
| --- | --- | --- |
| 2a, nguồn `ZALO` | Chia sẻ số điện thoại qua Zalo | Quay lại (thanh đầu trang) |
| 2a, nguồn `SELF_ENTRY` | Tiếp tục | Ô nhập số điện thoại; Quay lại |
| 2a, sau khi từ chối hoặc lỗi | Thử lại (cùng chỗ nút chính) | `inline-message` lỗi; Quay lại |
| 2a, sau khi token hết hạn | Chia sẻ lại (cùng chỗ nút chính) | `inline-message` lỗi; Quay lại |
| 2b | Tôi đồng ý | Dòng gập mở `reg.2b.toggle`; Quay lại |

`modal`
- Hành vi: nút Back của Android khi hộp đang mở là Ở lại `[ASSUMPTION]`.
- Đọc: tiêu điểm theo quy tắc chung (Accessibility Floor, Tiêu điểm).

`snackbar`
- Trạng thái: hiện ít nhất 5 giây `[ASSUMPTION]`; đếm giờ dừng khi nút Hoàn tác có tiêu điểm. Hoàn tác đưa ảnh về đúng chỗ cũ.

### Web

Component Web dựng trên Ant Design 6; tên dùng chung với `DESIGN.md` § Components (tiểu mục Web), nơi có hình và token. Bảng là mục lục: component có khối **Chi tiết** bên dưới thì mọi quy tắc của nó nằm ở khối đó, theo thứ tự Hành vi · Trạng thái · Đọc · Ràng buộc. Câu chữ ghi bằng id của Copy Deck.

| Component | Dùng ở | Quy tắc chính |
| --- | --- | --- |
| Khung trang (`web-layout`) | Mọi màn sau đăng nhập | Thứ tự từ trên: dải Cảnh báo đỏ, rồi Sider bên trái và vùng chính có thanh đầu trang. Sider thu gọn bằng nút có nhãn đọc `web.sr.menu-collapse`; không ẩn mặc định (HIG); kích thước ở `DESIGN.md`. Sider thu gọn chỉ còn icon; tên mục ở tooltip khi rê chuột hoặc có tiêu điểm, Esc tắt tooltip. Landmark: Accessibility Floor. |
| Dải Cảnh báo đỏ (`web-alert-band`) | Mọi trang của Admin và Cán bộ phường khi có Cờ Chờ xác nhận trong phạm vi | Không tắt được, mất khi Cờ rời Chờ xác nhận; chi tiết bên dưới. |
| Menu dọc (`web-menu`) | Sider | Tối đa hai cấp; chỉ Quản trị có cấp hai, gập mở. Mục cha giữ trạng thái chọn khi mở màn chi tiết thuộc nó. Huy hiệu số chỉ có ở Hàng chờ của Admin (`web.sr.badge`), bằng số Nhóm ở Submitted, không đếm khu Đã tiếp nhận, Đang xử lý (quyết định 53); Nhóm ở Submitted đang ghim vẫn được đếm (quyết định 55 ngày 24/12/2026). Menu là danh sách liên kết thường trong `nav`, mục đang chọn có `aria-current="page"`; mục cha có cấp con (Quản trị) là `button` có `aria-expanded` (gập mở, không điều hướng), mục con là liên kết; không dùng `role="menu"` (vai trò này đòi ↑/↓ bên trong và một lần Tab để rời menu). `Menu` của Ant Design không bỏ được `role="menu"` thì tự dựng bằng liên kết; kiểm bằng NVDA khi dựng. |
| Thanh đầu trang (`web-header`) | Mọi màn | Tiêu đề trang ngắn (`web.page.titles`; HIG dưới 15 ký tự khi được); bậc tiêu đề: Accessibility Floor. Chuông chỉ với Cán bộ phường; menu tài khoản (`web.account`; Lãnh đạo có chữ "Chỉ xem"): nút mở menu là `button` có `aria-haspopup="menu"`, `aria-expanded`, tên đọc gồm họ tên và vai trò; Enter, Space hay bấm chuột mở (Ant Design `Dropdown`, `trigger: click`), Esc đóng và trả tiêu điểm về nút. Không đặt nút thao tác nghiệp vụ trên thanh này. |
| Popover thông báo (`web-notification-popover`) | Chuông của Cán bộ phường | Hộp không chặn với các thông báo gần nhất; chi tiết bên dưới. |
| Chia đôi (`web-split-view`) | Hàng chờ, từ 1200px | Chọn bên trái, làm bên phải; chi tiết bên dưới. |
| Dòng danh sách Web (`web-list-row`) | Hàng chờ, Cần xử lý, Popover, Thông báo, danh sách điểm dưới bản đồ; mọi bảng dưới 768px (trừ bảng Quản trị) | Bấm cả dòng mở đích. Không thao tác ẩn khi rê chuột. Dòng có Cờ Chờ xác nhận mang `web-hazard-tag` ở dòng riêng. Ảnh nhỏ đầu dòng là trang trí: `alt=""`, thông tin đã có ở chữ. |
| Bảng (`web-table`) | Tất cả Nhóm, Nhóm của tôi, Nhiệm vụ, Nhóm nguy hại, Quản trị | Sắp, phân trang, cột cố định; chi tiết bên dưới. |
| Chip lọc nhanh (`web-filter-chips`) | Đầu Nhiệm vụ, Nhóm nguy hại | Chip có số, bật tắt một lần bấm; chi tiết bên dưới. |
| Đầu trang chi tiết (`web-page-header`) | Chi tiết Nhóm, Nghiệm thu | Liên kết quay lại (`web.link.back`) về danh sách trước. Tiêu đề là Loại phản ánh của Phản ánh đại diện: `{typography.h1}` khi là trang, `{typography.web-heading}` khi nằm trong khung phải của Hàng chờ (bậc tiêu đề: Accessibility Floor). Chip trạng thái, `web-hazard-tag` khi có; dòng phụ: Lĩnh vực · Khu vực · số Phản ánh · Cán bộ phụ trách · thời điểm gửi sớm nhất. |
| Khung việc cần làm (`web-action-panel`) | Cột phải Chi tiết Nhóm; khung phải Hàng chờ | Các bước theo trạng thái và vai trò; chi tiết bên dưới. |
| Bảng Gợi ý phân luồng (`web-routing-table`) | Bước Phân luồng và giao | Giao mọi Đơn vị bằng một nút; chi tiết bên dưới. |
| So sánh Nghiệm thu (`web-compare`) | Web-7 | Trước và Sau cạnh nhau, Duyệt ở chân; chi tiết bên dưới. |
| Nhãn Cờ chờ xác nhận (`web-hazard-tag`) | Dòng Hàng chờ, Nhóm nguy hại; `web-page-header` | Icon tam giác và chữ `web.hazard.tag`; chỉ đọc, không bấm được; chỉ khi Cờ Chờ xác nhận (nhãn đỏ FR-13). Cờ ở trạng thái khác hiện bằng chữ trạng thái Cờ ở cột hoặc dòng riêng, không nền đỏ `[ASSUMPTION]`. |
| Hộp thoại Web (`web-modal`) | Mọi hộp xác nhận và biểu mẫu ngắn | Hủy đầu hàng, nút chính cuối hàng; chi tiết bên dưới. |
| Ô số liệu (`web-stat-card`) | Tổng quan | Con số kèm nhãn và khoảng thời gian. Cả ô là một liên kết mở danh sách đã lọc đúng con số đó, nhãn đọc đủ nghĩa (`web.sr.stat`). |
| Biểu đồ (`web-chart`) | Tổng quan | HIG charts: tiêu đề nêu ý chính; nhãn giá trị in trực tiếp; cột có gốc 0; nhiều chuỗi phân biệt bằng nhãn chữ, không chỉ bằng màu; không bắt rê chuột mới thấy số. Nút "Xem dạng bảng" (`web.btn.chart-table`) đổi biểu đồ thành bảng số liệu `web-table` nhìn thấy được, không chỉ dành cho trình đọc màn hình (`web.sr.chart`). Danh sách chỉ số và thư viện chưa chốt (W11). |
| Bản đồ điểm nóng (`web-map`) | Bản đồ; bản đồ nhỏ ở Chi tiết Nhóm và `web-compare` (biến thể nhỏ: một ghim, không bộ lọc) | MapLibre, địa chỉ style lấy từ `/config` (AD-21; Story 10.8); giới hạn trong khung phường; một điểm là một Phản ánh, bấm điểm mở Nhóm. Dưới bản đồ Web-14 luôn có danh sách điểm nhìn thấy được (`web-list-row`, cùng bộ lọc, mỗi dòng là liên kết mở Nhóm), thay bản đồ cho bàn phím và trình đọc màn hình (`web.sr.map`). Bản đồ nhỏ ở `web-compare` có dòng chữ thay thế bên cạnh (`web.compare.distance`); ở Chi tiết Nhóm, địa chỉ và Khu vực đã có ở chữ. Web không gọi geocode. |
| Đăng nhập (`web-login`) | Web-1; hộp đăng nhập lại | Enter gửi. Ô tên đăng nhập `autocomplete="username"`, ô mật khẩu `autocomplete="current-password"` (ô mật khẩu mới ở Web-2: `new-password`); không chặn dán, để trình quản lý mật khẩu điền được (WCAG 3.3.8). Nút hiện mật khẩu là `button` thật, nhãn đọc "Hiện mật khẩu" / "Ẩn mật khẩu". Lỗi: một câu cho cả tên sai và mật khẩu sai (Story 1.3), gắn vào cả hai ô theo Lỗi biểu mẫu (Accessibility Floor); tiêu điểm về ô mật khẩu đã xóa. Quên mật khẩu thì Admin đặt lại (Story 1.5); không có tự khôi phục `[ASSUMPTION]`. |
| Khung điện thoại (`web-mobile-shell`) | Mọi màn dưới 768px | Sider thành Drawer, mọi khung một cột; chi tiết bên dưới. |
| Dùng lại từ Mini App | Web | `status-chip` (nhãn ở Voice and Tone); `photo-tile` (ô ảnh khi chụp trên điện thoại: mỗi ảnh tải riêng, lỗi một ảnh không chặn ảnh khác); `before-after` (nhãn Trước/Sau trong `web-compare`); `inline-message` (mọi lỗi chặn và thông tin trong màn; biến thể thông tin kèm nút cho khối mời `web.band.invite`); `skeleton` (không hiệu ứng); `text-link`; `timeline` (lịch sử Nhóm; trên Web mỗi mốc có người thao tác và vai trò, hoặc "Hệ thống", "AI"; Story 9.9). |
| Thông báo ngắn (`message` của Ant Design) | Sau mỗi lệnh ghi thành công | Hiện ít nhất 5 giây `[ASSUMPTION]`; hành vi ở Interaction Primitives, Phản hồi sau thao tác; hình ở `DESIGN.md`. Không dùng cho lỗi. |

**Chi tiết theo component.**

#### `web-alert-band`

- Hành vi:
  - Web truy vấn `GET /admin/hazard-alerts` (Admin) hoặc `GET /officer/hazard-alerts` (Cán bộ phường) theo chu kỳ lấy từ `/config` (chu kỳ chưa có giá trị, W2), và truy vấn ngay sau mỗi lệnh xác nhận, gỡ hay gắn Cờ `[ASSUMPTION]`. Người đăng nhập sau thời điểm gắn Cờ vẫn thấy dải (Story 12.11).
  - Một Cờ: `web.band.one` (nguồn, Loại phản ánh, địa chỉ, thời gian từ lúc gắn Cờ) và liên kết Xem (`web.link.view`) mở thẳng Chi tiết Nhóm. Từ hai Cờ: `web.band.many`; Xem mở Nhóm nguy hại lọc Chờ xác nhận, nơi mỗi Cờ là một dòng với cùng bốn thông tin `[ASSUMPTION]` (lệch Story 12.11 "mỗi Cờ một mục" trong dải: dải giữ một dòng).
  - Khối mời `web.band.invite` (Admin, Cán bộ phường) đứng trên cùng màn đầu khi trình duyệt chưa hỏi quyền thông báo; web không hỏi quyền lúc mở trang (HIG: không cảnh báo lúc khởi động). Nút Bật thông báo xin quyền, chỉ khi cán bộ bấm (Story 12.22); liên kết Để sau ẩn khối tới phiên sau `[ASSUMPTION]`. Đã cho phép: mỗi Cờ mới trong phiên phát một thông báo trình duyệt (bấm mở Nhóm) và một âm báo dưới 3 giây, không lặp (tắt riêng bằng `web.profile.sound` ở Hồ sơ); Cờ đã báo không phát lại. Bị từ chối: không báo lỗi, dải vẫn hiện, Hồ sơ hiện `web.notify.blocked`.
- Trạng thái: không có Cờ thì không có dải, bố cục không chừa chỗ trống. Có Cờ: dải đứng trên cùng mọi trang, trên Sider và thanh đầu trang, đẩy nội dung xuống, không che. Dưới 768px dải chỉ in phần đầu của câu ("Cảnh báo đỏ · 1 Nhóm có dấu hiệu chất thải nguy hại, chờ xác nhận") và Xem; nguồn, địa chỉ, thời gian ở trang đích `[ASSUMPTION]`. Không nút đóng; mục của một Cờ chỉ mất khi Cờ rời Chờ xác nhận, ở lần truy vấn kế tiếp; không tắt bằng "đã đọc" (FR-51). Truy vấn lỗi: giữ dải của lần truy vấn trước; lỗi ba chu kỳ liền thì thêm dòng `web.band.stale` vào dải; khi chưa có Cờ, dòng đó là `inline-message` đầu vùng chính, không nền đỏ `[ASSUMPTION]`.
- Đọc: dải là `region` có nhãn `web.sr.band`. Cờ chưa thấy trong phiên được đọc một lần qua vùng `role="alert"` gốc (Accessibility Floor, Vùng live). Dải không tự mang `role="alert"`, vì dải gắn lại theo route sẽ bị đọc lại. Liên kết Xem có nhãn đọc nêu đích (`web.sr.band-link`).
- Ràng buộc: tự dựng, không dùng `Alert` của Ant Design vì cần nền đặc; hình ở `DESIGN.md` (`web-alert-band`). Lãnh đạo không có dải, web không gọi hai route trên (Story 12.11; W14). Không kênh SMS, Zalo, email (`ARCHITECTURE-SPINE.md` Deferred; PRD §14 câu 26).

#### `web-split-view`

- Hành vi:
  - Trái là `web-list-row` các Nhóm (thứ tự: Information Architecture, Web-4); phải là Chi tiết Nhóm đang chọn (nội dung Web-6), một cột vì khung hẹp hơn ngưỡng hai cột (`DESIGN.md` § Layout & Spacing, Web). Mở Hàng chờ thì dòng đầu được chọn.
  - Chia khối (từ Story 4.10; quyết định 53 ngày 23/12/2026): khối Nhóm ghim trên cùng, không thu gọn; rồi khu Chờ tiếp nhận, Đã tiếp nhận, Đang xử lý. Tiêu đề khu ghi tên và số Nhóm của khu (`web.queue.section`), số lấy từ backend, không đếm trên phần đã tải. Khu Chờ tiếp nhận không thu gọn; hai khu kia có nút thu gọn, mặc định mở, trạng thái thu gọn không giữ khi tải lại trang; khu Đã tiếp nhận, Đang xử lý rỗng thì ẩn `[ASSUMPTION]`. Nhóm ghim vẫn hiện khi các khu thu gọn.
  - ↑/↓ chỉ di chuyển tiêu điểm giữa các dòng; bấm một dòng, hoặc Enter hay Space trên dòng có tiêu điểm, mới chọn Nhóm và tải khung phải (kích hoạt thủ công). Nhờ vậy lướt bằng phím không tải ảnh gốc, không ngắt trình đọc màn hình và không ghi lượt xem SM-1. Tab đi từ danh sách sang khung phải.
  - Dòng đang chọn giữ dấu chọn (`{colors.surface-selected}` và vạch trái) cả khi tiêu điểm ở khung phải (HIG split view).
  - Thao tác làm Nhóm rời Hàng chờ (Tiếp nhận và chuyển, xác nhận Cờ, Đóng Ngoài thẩm quyền, từ chối Phản ánh cuối cùng của Nhóm, gộp đi; với Nhóm đã chuyển: quyết định Ảnh bị gắn cờ cuối cùng hoặc Chuyển lại quyền phụ trách cho cán bộ không bị khóa, khi Nhóm hết việc chỉ Admin làm) thì dòng rời danh sách và Nhóm ngay dưới được chọn, hết dòng dưới thì lấy dòng trên.
  - Danh sách rộng cố định (Accessibility Floor, Bàn phím đủ). Id Nhóm đang chọn nằm trong URL (Information Architecture, Trạng thái trong URL). Danh sách tải lại khi mở trang, sau mỗi lệnh và khi tab được chọn lại; không tự chèn dòng mới khi đang xem `[ASSUMPTION]`.
- Trạng thái: rỗng và lọc rỗng ở State Patterns, Hàng chờ; khung phải trống khi rỗng. Nhóm đang chọn vừa đổi ở tab khác: `inline-message` `web.err.invalid-state` ở khung phải, danh sách tải lại.
- Đọc: danh sách là `listbox` có nhãn `web.sr.split-list`, mỗi dòng là `option` có `aria-selected`; khi chia khối, mỗi khối là một `listbox` riêng có nhãn theo khối, tiêu đề khu thu gọn được là `button` có `aria-expanded` đặt ngoài `listbox`, ↑/↓ đi trong một khối, Tab sang tiêu đề khu kế `[ASSUMPTION]`; tiêu điểm đi theo dòng (`tabindex` lưu động), dòng đang chọn và dòng có tiêu điểm có thể khác nhau. Khung phải là `region` có nhãn bằng tiêu đề Nhóm. Nhóm rời danh sách thì vùng `role="status"` gốc đọc một câu `web.sr.queue-left` (đã gồm câu thành công của lệnh), tiêu điểm về dòng mới được chọn.
- Ràng buộc: hai khung cố định bằng CSS grid, không dùng `Splitter` của Ant Design. Dưới 1200px (mọi vai trò xem Hàng chờ): không chia đôi; Hàng chờ là danh sách `web-list-row`, bấm dòng mở Chi tiết Nhóm (Web-6) như Cần xử lý → Chi tiết; liên kết quay lại về Hàng chờ và giữ dòng đang chọn. Thao tác làm Nhóm rời Hàng chờ thì web về Hàng chờ, Nhóm kế được chọn `[ASSUMPTION]`.

#### `web-table`

- Hành vi:
  - Bấm dòng mở Chi tiết Nhóm; ô đầu dòng là liên kết thật để mở tab mới và để bàn phím tới được `[ASSUMPTION]`. Bảng Quản trị (Web-15 → Web-19): dòng không bấm được, ô đầu dòng là chữ thường, thao tác ở cột Thao tác; Web-20: ô đầu dòng là liên kết mở chi tiết Phản ánh đang ẩn; nút trong dòng mang tên đọc có tên dòng (`web.sr.row-edit`).
  - Bấm tiêu đề cột (hoặc Enter khi tiêu đề có tiêu điểm) để sắp, bấm lại đảo chiều, không có trạng thái bỏ sắp (`sortDirections: ['ascend', 'descend']`); tiêu đề cột sắp được có vòng tiêu điểm; cột không sắp được không có điều khiển sắp.
  - Độ rộng cột cố định (Accessibility Floor, Bàn phím đủ). Phân trang bằng `page`, `pageSize` (`ARCHITECTURE-SPINE.md` Conventions Route), mặc định 20 dòng `[ASSUMPTION]`; trang, cột sắp và bộ lọc nằm trong URL (Information Architecture, Trạng thái trong URL). Không cuộn vô hạn. Nền dòng xen kẽ, cỡ dòng và nút trong dòng: `DESIGN.md` (`web-table`).
- Trạng thái: đang tải lần đầu thì `skeleton` theo số cột; đổi trang, sắp, lọc thì giữ dòng cũ và đặt `aria-busy` tới khi có dữ liệu mới. Lỗi: `inline-message` `err.list` + Thử lại thay thân bảng, giữ tiêu đề cột. Rỗng, lọc rỗng: State Patterns.
- Đọc: phần tử `table` thật, `th` có `scope="col"`, ô đầu mỗi dòng là `th scope="row"`; bảng có tên bằng tiêu đề trang; tiêu đề cột là danh từ ngắn, không dấu câu cuối (HIG). Cột đang sắp có `aria-sort`; nút sắp có nhãn đọc `web.sr.sort`. Bảng có cột sắp mặc định thì cột đó mang `aria-sort` ngay khi tải. Nhóm nguy hại (Web-11) mặc định theo thứ tự cố định ở Information Architecture (Chờ xác nhận trước, rồi Gắn Cờ cũ nhất): không cột nào mang `aria-sort` tới khi người dùng sắp, câu thứ tự gắn vào bảng qua `aria-describedby` `[ASSUMPTION]`. Hình cột chưa sắp và đang sắp: `DESIGN.md`, `web-table`. Sau khi đổi trang, sắp hay lọc, tiêu điểm ở lại điều khiển vừa dùng và vùng `role="status"` đọc `web.sr.table-result`. Phân trang nằm trong `nav` có nhãn `web.sr.pagination`, trang hiện tại có `aria-current="page"`. Nhãn "quá hạn", "quá hạn đọc" là chữ trong ô.
- Ràng buộc: Ant Design `Table`; dòng xen kẽ làm bằng `rowClassName` vì v6 không có token cho việc này (`.working/antd6-notes.md`). 768–1199px: bảng giữ dạng bảng, ẩn cột phụ `[ASSUMPTION]`. Dưới 768px bảng thành `web-list-row` ở mọi vai trò. Bảng Quản trị luôn giữ dạng bảng; rộng hơn khung thì cuộn ngang bên trong khung bảng (WCAG 1.4.10 cho phép với bảng dữ liệu), trang không cuộn ngang.

#### `web-filter-chips`

- Hành vi: mỗi chip một điều kiện kèm số, ví dụ "Chưa đọc 2". Bấm để bật hoặc tắt; nhiều chip cùng bật là điều kiện "và" `[ASSUMPTION]`. Số trên chip là số dòng khớp chip đó cùng các bộ lọc khác đang chọn `[ASSUMPTION]`. Chip số 0 vẫn bấm được. Trạng thái chip nằm trong URL. Bộ chip: Nhiệm vụ của Lãnh đạo có chưa đọc, chưa xử lý, quá hạn; Nhiệm vụ của Cán bộ phường có thêm sắp quá hạn (FR-22); Nhóm nguy hại có Chờ xác nhận, Đã xác nhận `[ASSUMPTION]`.
- Trạng thái: chip đang bật có dấu tích trước chữ, ngoài nền và viền `{colors.accent}` (WCAG 1.4.1).
- Đọc: chip dựng bằng `Tag.CheckableTag`, tức `role="checkbox"` có `aria-checked`, bật tắt bằng Space (không dùng `Segmented`). Nhãn đọc bắt đầu bằng đúng chữ nhìn thấy, rồi tới phần giải thích (`web.sr.chip`; WCAG 2.5.3).
- Ràng buộc: cao `{spacing.web-control-height-sm}` trên máy tính, hai chip cách nhau ít nhất `{spacing.2}` (WCAG 2.5.8); dưới 768px chip cao `{spacing.web-control-height}` `[ASSUMPTION]`.

#### `web-routing-table`

- Hành vi (giao một lần):
  - Mỗi Đơn vị của Gợi ý phân luồng hiện hành là một dòng, chọn sẵn. Cột theo thứ tự (cùng `DESIGN.md`): ô chọn dòng, radio chủ trì (dòng không chọn radio là phối hợp), tên Đơn vị và vai trò, lý do gợi ý (`web.routing.reason`), ô Người nhận, ô Hạn chót (FR-58; Story 12.6).
  - Đúng một Đơn vị chủ trì: đổi chủ trì bằng radio ở dòng khác. Dòng phối hợp ngoài hệ thống không có radio chủ trì (chữ `web.ext.label` ở chỗ đó) và không có ô người; "đã báo" ghi sau khi giao (FR-59; Story 12.4).
  - Mỗi Đơn vị tối đa một Nhiệm vụ đang mở trong Nhóm: Đơn vị đã có thì dòng ghi "đã giao" (`web.routing.roles`) và không chọn được (FR-23; Story 6.1, 12.6).
  - Ô Người nhận: Cán bộ phòng ban không bị khóa của Đơn vị, mỗi người kèm số Nhiệm vụ đang mở trên toàn phường (Story 6.2); không chọn sẵn ai `[ASSUMPTION]`. Mỗi Nhiệm vụ đúng một Người nhận; không có Nhóm xử lý (FR-23; chot quyết định 58, 24/12/2026).
  - Ô Hạn chót điền sẵn 10 ngày làm việc kể từ lúc giao, hoặc 1 ngày làm việc khi Mức cuối là Cao, lấy từ `assignment-options` (setting; Story 6.2); sửa được sang thời điểm khác ở tương lai. Từ 768px là `DatePicker` có giờ, gõ được theo mẫu nhìn thấy "DD/MM/YYYY HH:mm"; dưới 768px là `<input type="datetime-local">` gốc (bộ chọn của hệ điều hành, không tràn khung 320px).
  - Thêm Đơn vị… mở danh sách Đơn vị không bị ẩn, chưa có trong bảng. Bỏ một dòng bằng ô chọn dòng; dòng bỏ chọn vẫn ở bảng, chọn lại được. Mọi thay đổi chỉ nằm trên màn, không sửa Gợi ý (Story 12.6).
  - Nút chính "Giao N Nhiệm vụ" (`web.btn.assign-n`), N là số dòng đang chọn và chưa "đã giao". Web gọi một lệnh giao cho mỗi dòng (Story 12.6); không hộp xác nhận (Interaction Primitives, Phản hồi sau thao tác) `[ASSUMPTION]`.
- Trạng thái:
  - Nút khóa kèm dòng lý do, theo thứ tự ưu tiên: chưa có Mức cuối thì `web.lock.final-priority`; Nhóm nguy hại thì `web.lock.hazard` trên mọi dòng trong hệ thống, còn dòng phối hợp ngoài hệ thống vẫn giao được (FR-53 "không giao Nhiệm vụ nội bộ"; Story 12.14 "Cần chốt" 1; W15); không dòng nào được chọn thì `web.lock.no-unit`.
  - Bấm giao khi có dòng đang chọn thiếu thông tin: web không gọi lệnh nào, kể cả cho dòng đủ thông tin; lỗi theo Lỗi biểu mẫu (Accessibility Floor): thiếu Người nhận `web.err.need-assignee`, thiếu Hạn chót `web.err.need-deadline`, Hạn chót đã qua `web.err.deadline-past`; `inline-message` `web.err.form-summary` ngay trên nút đếm số ô cần sửa.
  - Đang giao: nút `btn.sending`, bảng khóa. Giao hết: `message` `web.msg.assigned`; các dòng thành "đã giao"; Nhiệm vụ mới hiện ở danh sách Nhiệm vụ. Lỗi một phần: dòng đã giao thành "đã giao", dòng lỗi giữ dữ liệu và hiện `message` của backend tại dòng, `inline-message` `web.err.partial-assign` trên nút; bấm lại chỉ giao các dòng lỗi.
  - Gợi ý được tính lại (ví dụ Admin gộp thêm Phản ánh): lần mở sau hiện Gợi ý mới, Nhiệm vụ đã giao giữ nguyên (Story 12.6).
  - Lãnh đạo: thấy Đơn vị, vai trò, lý do; không ô chọn, không nút (Story 12.6).
- Đọc: bảng có tiêu đề cột; mỗi ô điều khiển có tên đọc ghép tên Đơn vị và cột (`web.sr.routing-cell`). Radio chủ trì là `input type="radio"` gốc, mọi dòng cùng một `name` (↑/↓ gốc); không đặt `radiogroup`, vì phải bọc các `td` và phá ngữ nghĩa bảng. Dòng "đã giao" đọc "đã giao, không chọn được". Kết quả giao đọc qua `role="status"`.
- Ràng buộc: Ant Design `Table` với `Checkbox`, `Radio`, `Select`, `DatePicker`. Dưới 768px mỗi Đơn vị là một khối xếp dọc (ô chọn, tên và vai trò, radio chủ trì, lý do, Người nhận, Hạn chót), nút giao rộng hết khung ở cuối. Dạng xếp khối theo bề rộng của khung chứa, không theo khung nhìn: trong `web-action-panel` của Chi tiết Nhóm (khung hẹp, khoảng 400px) bảng luôn ở dạng xếp khối. Ở dạng này radio có nhãn hiện "Chủ trì", ô người có nhãn hiện "Người nhận", ô Hạn chót có nhãn hiện "Hạn chót"; tên đọc vẫn theo `web.sr.routing-cell` (chủ dự án chốt 23/11; hình W-Chi tiết Nhóm, khung B). Lệch Story 12.6 ("web mở bước giao Nhiệm vụ lần lượt cho từng đơn vị"): spine gom mọi bước vào một bảng, một nút.

#### `web-compare`

- Hành vi:
  - Route riêng, toàn màn; lối vào ở Information Architecture, Web-7 `[ASSUMPTION]`. Nút quay lại của trình duyệt về Chi tiết Nhóm.
  - Đầu màn: `web-page-header` với Loại phản ánh, Đơn vị, vai trò, Người nhận, Hạn chót, lần nộp thứ mấy.
  - Hai cột bằng nhau. Trước: ảnh của mọi Phản ánh đang thuộc Nhóm (trừ ảnh bị loại), cùng ảnh Kết thúc xử lý nguy hại khi có (Story 12.19). Sau: ảnh của lần nộp Minh chứng gần nhất, kèm thời điểm chụp và vị trí chụp trên bản đồ nhỏ (FR-30; Story 8.3); cạnh bản đồ có dòng chữ `web.compare.distance` (tính ở client từ hai tọa độ đã có). Cũng cạnh bản đồ nhỏ, trong cột Sau: Người nhận đã nộp, thời điểm nộp và ghi chú của Người nhận (Story 8.3; chủ dự án chốt 23/11; hình W-Nghiệm thu); dưới ghi chú là dòng `mobile.label.companions` "Người đi cùng" với họ tên các Người đi cùng của lần nộp này, không có ai thì không có dòng (FR-24; Story 8.8). Mỗi cột một ảnh lớn vừa khung, nút ảnh trước và ảnh tiếp theo, bộ đếm "1/3" ở dải dưới ảnh; hai cột lật độc lập.
  - Dưới hai cột: "Các lần nộp trước (N)" gập mở, mỗi lần có ảnh, Người đi cùng khi có, quyết định và lý do trả lại (Story 8.3, 8.8); ô Kiểm tra hiện trường tùy chọn: ghi chú và ảnh, chụp được trên điện thoại (Story 8.7).
  - Chân màn cố định: Trả lại… (nút phụ, mở `web-modal` `web.modal.return`) và Duyệt (nút chính, cuối hàng). Không có Enter cấp màn: Duyệt chỉ chạy khi chính nút Duyệt được bấm, hoặc nhận Enter hay Space lúc có tiêu điểm (WCAG 3.3.4). Khi Nhiệm vụ này là Nhiệm vụ đang mở cuối cùng của Nhóm, dòng hệ quả `web.compare.consequence` đứng ngay trên Duyệt (không hộp xác nhận: Interaction Primitives, Phản hồi sau thao tác). Kiểm tra hiện trường đã nhập đi cùng quyết định (Story 8.7).
  - Duyệt xong: về Chi tiết Nhóm; Nhóm sang Đã xử lý xong thì `web.msg.completed`, chưa thì `web.msg.approved`. Trả lại xong: về Chi tiết Nhóm, `message` `web.msg.returned`.
- Trạng thái: Nhiệm vụ đã rời Chờ nghiệm thu (đã được quyết định ở tab khác, hoặc sang Tạm dừng vì Cờ): `inline-message` `web.err.invalid-state` trên chân màn, màn tải lại, ô Kiểm tra hiện trường giữ chữ đã gõ (Story 8.7). Tạm dừng: chân màn không có nút, thay bằng `web.hazard.onhold`. Ảnh tải lỗi: ô ảnh `err.detail-photo` + Thử lại.
- Đọc: mỗi cột là `region` có nhãn "Trước xử lý" hoặc "Sau xử lý"; ảnh có `alt` theo `web.sr.compare`; ←/→ đổi ảnh của cột đang có tiêu điểm; nhãn Trước/Sau in trên ảnh đặt `aria-hidden` như `before-after`. Dòng hệ quả gắn với Duyệt bằng `aria-describedby`.
- Ràng buộc: dưới 768px Trước nằm trên Sau, mỗi cột rộng hết khung; chân màn hai nút rộng hết khung xếp dọc, Duyệt ở dưới cùng; không cuộn ngang (Story 8.3, 8.7). Khung nhìn thấp dưới 500px thì chân màn thôi dính, nằm cuối nội dung `[ASSUMPTION]`. Esc về Chi tiết Nhóm; còn chữ chưa lưu ở Kiểm tra hiện trường thì hỏi bằng `web.modal.discard` `[ASSUMPTION]`.

#### `web-modal`

- Hành vi:
  - Mở từ nút có "…" (trừ `web.modal.session`, mở khi request nhận 401). Một hàng nút ở chân, tối đa ba nút: Hủy (`web.btn.cancel`) đầu hàng, nút chính cuối hàng (HIG). Một hộp một lúc (Information Architecture, Quy tắc lớp chồng).
  - Hai ngoại lệ của quy tắc Hủy đầu hàng. (1) Hộp đăng nhập lại khi hết phiên (`web.modal.session`) không có Hủy, nút đóng hay Esc, vì đóng hộp thì trang bên dưới cũng không dùng được; đầu hàng là liên kết Đăng xuất (`web.btn.logout`), cuối hàng là nút chính "Đăng nhập" (memlog 27/11). Ô tên đăng nhập điền sẵn và chỉ đọc; muốn dùng tài khoản khác thì Đăng xuất. Đăng xuất khi còn chữ chưa gửi: hộp hỏi một lần tại chỗ (`web.session.logout-draft`), thân và hàng nút đổi thành câu hỏi kèm "Ở lại" (đầu hàng, quay về hộp đăng nhập, tiêu điểm về liên kết Đăng xuất) và "Đăng xuất" (phá hủy); không còn chữ chưa gửi thì đăng xuất ngay. Đăng xuất xong: xóa nháp của tài khoản, về Web-1, tiêu điểm vào `h1` (memlog 27/11). (2) Hộp rời `web-compare` (`web.modal.discard`): "Ở lại" là nhãn riêng của `web.btn.cancel` trong hộp này (đầu hàng, Esc tương đương), không thêm nút Hủy thứ hai.
  - Hộp là một `<form>` giữ hành vi Enter gốc: gửi từ ô nhập một dòng hoặc nút chính, xuống dòng trong ô nhiều dòng; Enter trên nút khác chỉ kích hoạt nút đó.
  - Tách khỏi Nhóm và Ẩn không là việc phá hủy (làm lại được): nút cuối hàng là nút chính (memlog 28/11).
  - Việc phá hủy (Từ chối Phản ánh, Đóng Ngoài thẩm quyền, Thu hồi) `[ASSUMPTION]`: nút hành động cuối hàng là nút phụ chữ `{colors.status-rejected}`, **không** là nút chính hay nút gửi mặc định của `<form>`, nên Enter trong ô không gửi; Hủy cũng không là nút mặc định (HIG).
  - Esc và nút đóng ở góc tương đương Hủy (trừ `web.modal.session`: không Esc, không nút đóng). Bấm lớp phủ không đóng hộp có ô nhập `[ASSUMPTION]`.
  - Hộp chọn Cán bộ phường (Tiếp nhận và chuyển…, Xác nhận Cờ… của Admin, Chuyển lại quyền phụ trách…): mọi Cán bộ phường không bị khóa, mỗi người kèm số Nhóm đang mở (Received, In Progress) mình phụ trách; không chọn sẵn, không gợi ý người (FR-16; Story 4.3; tiêu chí chọn: W4). Gợi ý phân luồng của Nhóm hiện bên dưới để tham khảo (FR-18; Story 12.3). Nút chính luôn bấm được; bấm khi chưa chọn ai thì không gọi lệnh, hiện `web.err.need-officer` dưới danh sách và đưa tiêu điểm vào danh sách.
- Trạng thái: đang gửi thì nút chính `btn.sending`, mọi nút khóa, Esc không đóng. Lỗi theo trường: Lỗi biểu mẫu (Accessibility Floor); lỗi khác là `inline-message` trong hộp, hộp không đóng, dữ liệu giữ nguyên. 409: `web.err.invalid-state` trong hộp, nút chính đổi thành Đóng, trang bên dưới tải lại `[ASSUMPTION]`. Chữ đang gõ: Interaction Primitives, Nháp.
- Sắp hết phiên khi hộp đang mở: `web.session.warn` kèm `web.btn.session-continue` hiện ở đầu thân hộp (State Patterns, Mọi màn), vì tiêu điểm không ra được trang bên dưới (WCAG 2.2.1).
- Đọc: `role="dialog"`, `aria-modal="true"`, tên là tiêu đề hộp; hộp có câu thân (như `web.modal.session`) gắn câu đó bằng `aria-describedby`, vùng `alert` của trang không đọc lại câu này. `web.modal.session` mở thì tiêu điểm vào ô mật khẩu (ô tên đăng nhập chỉ đọc). Khi hộp mở, các phần tử anh em của lớp hộp (dải, `header`, `nav`, `main`) đặt `inert`; không dùng riêng `aria-hidden`. Mở thì tiêu điểm vào ô nhập đầu tiên, không có ô thì vào tiêu đề; tiêu điểm không ra khỏi hộp. Đóng thì tiêu điểm về nút đã mở hộp; nút đó không còn (Nhóm vừa rời Hàng chờ) thì về dòng đang chọn `[ASSUMPTION]`.
- Ràng buộc: Ant Design `Modal`; hình ở `DESIGN.md`, lớp phủ như `modal` của Mini App. Dưới 768px hộp rộng hết khung trừ lề, hàng nút xếp dọc rộng hết hộp, nút chính dưới cùng `[ASSUMPTION]`.

#### `web-notification-popover`

- Hành vi: bấm chuông mở Popover với khoảng 10 thông báo gần nhất, mới nhất trước; dòng chưa đọc có chấm và chữ đậm. Bấm một dòng: web đánh dấu đã đọc rồi mở Nhóm hoặc Nhiệm vụ liên quan (Story 9.8). "Xem tất cả" (`web.notif.see-all`) mở Web-12. Huy hiệu trên chuông lấy từ số chưa đọc, làm mới khi mở trang và theo chu kỳ (mặc định 60 giây, setting; Story 9.8). Thông báo cũ của Nhóm đã chuyển cho người khác chỉ có câu chung (Story 9.8), không mở được `[ASSUMPTION]`.
- Trạng thái: đang tải thì `skeleton` ba dòng; rỗng thì `notif.empty`; lỗi thì `err.list` + Thử lại trong Popover.
- Đọc:
  - Chuông là nút có `aria-expanded`, nhãn đọc gồm số chưa đọc (`web.sr.bell`).
  - Popover dựng thành `role="dialog"` không chặn (không có `aria-modal`), không dùng `role="tooltip"` mặc định của `Popover`; tiêu điểm tự quản lý `(override)`.
  - Mở thì tiêu điểm vào dòng đầu; ↑/↓ đi giữa các dòng; Enter mở dòng có tiêu điểm; Tab từ dòng cuối tới "Xem tất cả"; Esc đóng và trả tiêu điểm về chuông; bấm ra ngoài thì đóng, tiêu điểm không bị kéo về.
- Ràng buộc: chỉ Cán bộ phường; Admin và Lãnh đạo không có chuông (Story 9.8). Dưới 768px bấm chuông mở thẳng trang Thông báo `[ASSUMPTION]`.

#### `web-action-panel`

- Hành vi:
  - Cột phải "Việc cần làm" của Chi tiết Nhóm. Trên cùng là các bước đánh số theo trạng thái Nhóm và vai trò (State Patterns, Chi tiết Nhóm theo trạng thái); bước không áp dụng thì không hiện. Mỗi bước có số, tên (`web.panel.steps`), trạng thái (xong, đang làm, khóa kèm lý do) và nội dung.
  - Bước xong thu thành một dòng kết quả, ví dụ "Mức cuối: Cao · 08:40". Bước đang làm mở sẵn. Cả khung chỉ có một nút chính, là việc kế tiếp của bước đang làm `[ASSUMPTION]`.
  - Biểu mẫu có chụp ảnh (Xác minh hiện trường, gỡ Cờ, Kết thúc xử lý nguy hại) nằm ngay trong bước, không mở hộp, để dùng được trên điện thoại `[ASSUMPTION]`. Chữ và ảnh đã tải của các bước: Interaction Primitives, Nháp.
  - Bước Kết thúc xử lý nguy hại không chọn sẵn kết luận; nhãn nút ghi mang kết luận đang chọn (`web.btn.hazard-close`), dòng hệ quả `web.hazard.consequence` ngay trên nút đổi theo kết luận; không hộp xác nhận (Interaction Primitives, Phản hồi sau thao tác) `[ASSUMPTION]`.
  - Dưới các bước là danh sách Nhiệm vụ: mỗi Nhiệm vụ một dòng với Đơn vị, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Hạn chót, Mốc đã đọc và Mốc đã xử lý kèm thời điểm; Nhiệm vụ ngoài hệ thống hiện thời điểm "đã báo" và "đã ghi kết quả" ở cùng chỗ (`web.ext.notified`) (FR-22, FR-62; Story 12.4). Nhiệm vụ thuộc Lĩnh vực thí điểm có thêm mục `web.label.env-notice` ngay sau Mốc đã xử lý (FR-64; Story 9.16). Nhiệm vụ đã có Minh chứng có thêm dòng `mobile.label.companions` với tên Người đi cùng của lần nộp gần nhất; không có ai thì không có dòng (FR-24; Story 8.8). Nút trên từng dòng: State Patterns, Nút trên dòng Nhiệm vụ. Cuối khung: Mốc đã trả lời công dân của Nhóm.
- Trạng thái: nút khóa luôn có dòng lý do ngay dưới, nguyên văn khi nguồn có câu: `web.lock.hazard` (FR-53), `web.lock.final-priority` (Story 6.1), `web.lock.accept-first` (Story 6.3), `web.lock.merge-pending` (Story 12.15, 12.17), `web.lock.hazard-pending` (Story 12.14), `web.lock.open-tasks` (Story 12.8), `web.lock.locating` (đang chờ vị trí của ảnh). Nút khóa theo Accessibility Floor; bấm khi khóa thì không gọi lệnh, đọc lý do qua `role="alert"` và đưa tiêu điểm tới phần còn thiếu khi có. Lệnh thành công thì khung tải lại và bước kế mở. 409: `inline-message` `web.err.invalid-state` ở đầu khung; khung và cột hiện trường tải lại.
- Đọc: khung là `region` có nhãn `web.sr.action-panel`; mỗi bước là một nhóm có tiêu đề ("Bước 2. Mức cuối"). Sau lệnh, vùng `role="status"` đọc câu thành công và tiêu điểm tới tiêu đề bước kế `[ASSUMPTION]`.
- Ràng buộc: hình ở `DESIGN.md` (`web-action-panel`). Bố cục theo bề rộng khung chứa, không theo khung nhìn: khung chứa từ `{components.web-action-panel.twoColumnMinContainer}` thì hai cột, khung bên phải và dính khi cuộn; hẹp hơn (khung phải của Hàng chờ, 768–1199px, dưới 768px) thì một cột, khung đứng trên cột hiện trường, rộng hết khung, không dính `[ASSUMPTION]`. Lãnh đạo: khung tên "Theo dõi", chỉ có danh sách Nhiệm vụ, các mốc (kể cả mốc đã báo Công ty môi trường), Mốc đã trả lời công dân và Gợi ý phân luồng dạng đọc; không bước, không nút.

#### `web-mobile-shell`

- Hành vi: dưới 768px, ở mọi màn của mọi vai trò, Sider thành `Drawer` trượt từ trái, mở bằng nút menu đầu thanh đầu trang (`web.sr.menu-open`); chọn một mục thì Drawer đóng. Thanh đầu trang còn nút menu, tiêu đề và chuông (Cán bộ phường). Mọi khung về một cột (bố cục hẹp của từng component ở Ràng buộc của nó); bảng thành `web-list-row`: dòng chính là Loại phản ánh hoặc Đơn vị, dòng phụ là các cột quan trọng nhất, chip trạng thái `[ASSUMPTION]`. Dải Cảnh báo đỏ vẫn trên cùng và xuống dòng được.
- Trạng thái: Drawer mở thì có lớp phủ; Esc hoặc bấm lớp phủ đóng Drawer.
- Đọc: Drawer là `dialog` có `aria-modal="true"`; mở thì tiêu điểm vào mục đang chọn, đóng thì về nút menu.
- Ràng buộc: áp cho mọi vai trò để mọi màn reflow tới 320 CSS px, trang không cuộn ngang; cam kết điện thoại: Foundation, Bề mặt (W3, đã chốt). Mọi điều khiển cao `{spacing.web-control-height}`, không nhỏ hơn `{spacing.tap-min}`. Chụp ảnh: Interaction Primitives, Chụp ảnh trên điện thoại.

### Mobile

Component Mobile dựng trên Material 3 với theme ở `DESIGN.md` § Components, tiểu mục Mobile, cùng tên, nơi có hình và số đo. Bảng là mục lục: component có khối **Chi tiết** bên dưới thì mọi quy tắc của nó nằm ở khối đó, theo thứ tự Hành vi · Trạng thái · Đọc · Ràng buộc. Component ghi "giống `<tên Mini App>`" thì giữ hành vi của component đó và chỉ nêu phần khác. Câu chữ ghi bằng id của Copy Deck. Vùng chạm mọi điều khiển: `{spacing.mobile-tap-min}`, thay cho `{spacing.tap-min}` của Mini App (Accessibility Floor).

| Component | Dùng ở | Quy tắc chính |
| --- | --- | --- |
| Thanh tab (`mobile-tab-bar`), giống `bottom-tab-bar` | Bốn màn tab | Bốn mục, icon Lucide; chi tiết bên dưới. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html). |
| Dòng Nhiệm vụ (`mobile-task-row`), giống `list-row` không icon | Cần xử lý, Tất cả Nhiệm vụ | Bốn dòng chữ, chạm cả dòng mở Chi tiết; chi tiết bên dưới. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html). |
| Chip lọc (`mobile-filter-chips`), giống `web-filter-chips` | Đầu Tất cả Nhiệm vụ | Lọc theo trạng thái và "Quá hạn"; chi tiết bên dưới. |
| Thân Chi tiết Nhiệm vụ (`mobile-detail-section`) | Mobile-6 | Thứ tự khối cố định; chi tiết bên dưới. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html); đầu màn lúc mất sóng ở [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html). |
| Thanh thao tác đáy (`mobile-action-bar`), giống `wizard-footer` | Mobile-6, Mobile-9, Mobile-10 | Nút theo trạng thái và vai trò; chi tiết bên dưới. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) (một nút), [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung A (Mobile-9). |
| Nút báo nguy hại (`mobile-hazard-button`), giống `button-secondary` | Mobile-6 | Luôn hiện khi trạng thái cho phép, tách khỏi thanh đáy; chi tiết bên dưới. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) khung A; dòng thay nút ở Chờ nghiệm thu: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung C. |
| Dải đỏ (`mobile-hazard-band`), giống `web-alert-band` | Mobile-6 | Dải nền đặc dưới `top-bar`, ngoài vùng cuộn, khi Tạm dừng, khi có báo cáo nguy hại chờ gửi và khi đã thu hồi vì nguy hại; chi tiết bên dưới. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) khung B. |
| Máy ảnh (`mobile-camera`), giống `image-viewer` (nền tối) | Mobile-8 | Chụp trong app, không thư viện ảnh; chi tiết bên dưới. Hình: [`mobile-camera.html`](mockups/mobile-camera.html). |
| Xem lại ảnh và ghi chú (`mobile-evidence-review`), giống B2 Ảnh và mô tả | Mobile-9, Mobile-10 | Lưới `photo-tile`, ô ghi chú, nút gửi; chi tiết bên dưới. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung A. |
| Chọn Người đi cùng (`mobile-companion-picker`), giống `text-input` mở danh sách | Mobile-9 | Tùy chọn, chọn nhiều, chỉ người cùng Đơn vị; chi tiết bên dưới. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung A. |
| Khối Minh chứng chờ gửi (`mobile-pending-evidence`), giống `inline-message` thông tin | Mobile-6, khi Nhiệm vụ có nháp | Thay thanh đáy, tự gửi khi có mạng; biến thể Báo cáo nguy hại chờ gửi; chi tiết bên dưới. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung B. |
| Sheet từ chối (`mobile-decline-sheet`), giống `modal` | Mobile-7 | Lý do bắt buộc; chi tiết bên dưới. |
| Sheet ghi đã báo (`mobile-notice-sheet`), giống `mobile-decline-sheet` | Mobile-6, khối Công ty môi trường | Chọn kênh, ghi chú tùy chọn; chi tiết bên dưới. |
| Màn giải thích quyền (`mobile-permission-explainer`), giống `consent-block` | Mobile-3, Mobile-14; biến thể khối ở Cần xử lý, Thông báo | Lời giải thích trước hộp hỏi quyền của Android; chi tiết bên dưới. Hình biến thể khối: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) khung B. |
| Màn chặn cập nhật (`mobile-update-blocker`), giống `consent-block` | Mobile-13 | Một trạng thái, nút Thử lại; chi tiết bên dưới. |
| Đăng nhập (`mobile-login`), giống `web-login` | Mobile-1, Mobile-2 | Không khung thẻ; chi tiết bên dưới. |

**Dùng lại từ Mini App** (cả app), giữ hành vi của component cùng tên:

- `button-primary`, `button-secondary` (nút khóa: Accessibility Floor, Nút khóa)
- `text-link`
- `top-bar` (tiêu đề `mobile.page.titles` căn giữa, tối đa hai dòng, không cắt; nút quay lại nhãn đọc `sr.back`, Back của Android đi cùng đường)
- `status-chip` (nhãn ở Voice and Tone)
- `inline-message`
- `text-input`
- `photo-tile` (mỗi ảnh tải riêng, lỗi một ảnh không chặn ảnh khác; nhãn đọc `mobile.sr.photo`)
- `image-viewer` (ảnh ở Chi tiết Nhiệm vụ)
- `map-pin` (chỉ xem, không có Dịch ghim; nút điều khiển 48dp)
- `modal` (`mobile.modal.*`, nút Ở lại của `btn.modal`)
- `snackbar` (thời gian hiện và hàng đợi: Accessibility Floor, Thông báo động; Sổ giả định A30)
- `skeleton`
- `list-row` (dòng Thông báo ở Mobile-11, dòng Hồ sơ, tên ở khối Người đi cùng)

Không dùng `timeline`: `/assignee` không có lịch sử (Story 9.9).

**Chi tiết theo component.**

#### `mobile-tab-bar`

- Hành vi: `NavigationBar` bốn mục `mobile.tab.labels`, icon Lucide. Chạm tab đang mở thì cuộn lên đầu danh sách. Ẩn ở mọi màn xếp chồng.
- Trạng thái: huy hiệu số chỉ ở Thông báo, lấy từ `GET /assignee/notifications/unread-count` khi mở app và khi app trở lại tiền cảnh (Story 9.6). Huy hiệu không kẹp cỡ chữ, tối đa "99+".
- Đọc: nhãn đọc `sr.tab-notif`; huy hiệu bằng 0 thì nhãn đọc chỉ là "Thông báo". Mỗi mục đọc là tab, có trạng thái chọn.
- Ràng buộc: nhãn một dòng, cỡ chữ của nhãn dừng ở 130% (Accessibility Floor, ngoại lệ duy nhất); tooltip của nhãn hiện 5 giây.

#### `mobile-task-row`

- Hành vi: chạm cả dòng mở Mobile-6; không vuốt, không nhấn giữ. Bốn dòng `[ASSUMPTION]` (Sổ giả định A24): (1) Loại phản ánh của Phản ánh đại diện; (2) Khu vực · tên Đơn vị xử lý; (3) `mobile.row.meta`, Hạn chót bằng chữ `{colors.ink}` (C-3); (4) `status-chip` và nhãn suy ra. Không có icon Lĩnh vực, vì Story 7.1 không trả Lĩnh vực.
- Trạng thái:
  - Chưa đọc: Chờ nhận chưa có Mốc đã đọc; chấm `{colors.accent}` bên trái dòng 1, không thêm chữ trên màn.
  - Tạm dừng: dòng 4 có thêm `web.hazard.onhold` kèm icon, không nhãn quá hạn hay sắp quá hạn (FR-53). Có báo cáo nguy hại chờ gửi: như Tạm dừng, thêm nhãn `mobile.label.pending-hazard`.
  - Có Minh chứng chờ gửi: nhãn `mobile.label.pending` ở dòng 4; Hạn chót dưới 24 giờ hoặc đã qua thì nhãn thời hạn vẫn đứng cạnh; nháp kẹt thì nhãn đi cùng chip Tạm dừng hoặc Đã thu hồi.
  - Đã đóng: chỉ chip, không nhãn suy ra.
- Đọc: cả dòng là một nút gộp nghĩa, nhãn đọc `mobile.sr.task-row` theo thứ tự nhìn và chứa mọi nhãn đang hiện (Đơn vị, Mức cuối, nhãn thời hạn, nhãn chờ gửi, câu Tạm dừng). Nhãn đọc và bốn dòng chữ dựng từ cùng một dữ liệu; widget test: nhãn đọc của dòng chứa mọi chữ đang hiện. Chấm và icon ẩn với TalkBack; "chưa đọc" nằm trong nhãn đọc (`sr.unread`); ngày giờ đọc theo dạng nói (Accessibility Floor, Ngày giờ).
- Ràng buộc: cao theo nội dung; ở cỡ chữ 200% mỗi dòng xuống hàng, Hạn chót không bị cắt (C-10).

#### `mobile-filter-chips`

- Hành vi: một chip cho mỗi nhãn trạng thái app và một chip "Quá hạn" (bộ lọc "Nhiệm vụ quá hạn" của Story 7.1). Nhiều chip trạng thái cùng bật là "hoặc"; chip "Quá hạn" kết hợp "và" với chúng `[ASSUMPTION]` (Sổ giả định A25). Không chip "sắp quá hạn": nhãn này chỉ để nhìn (memlog 23/11; mâu thuẫn F-8 của source-digest-flutter). Chip không mang số, vì API không trả số theo trạng thái `[ASSUMPTION]` (Sổ giả định A42). Chip đang chọn giữ khi quay lại từ Mobile-6 và khi đổi tab, mất khi app khởi động lại `[ASSUMPTION]` (Sổ giả định A42).
- Trạng thái: chọn có dấu tích trước chữ, ngoài nền và viền (WCAG 1.4.1); lọc rỗng ở State Patterns, Tất cả Nhiệm vụ. Hai nhãn Declined cùng một trạng thái gốc: nếu API chỉ lọc theo trạng thái gốc, hai chip này lọc thêm trên máy theo việc đã xét hay chưa `[ASSUMPTION]` (Sổ giả định A42).
- Đọc: `FilterChip` đọc là nút bật tắt có trạng thái chọn; nhãn đọc bắt đầu bằng chữ nhìn thấy.
- Ràng buộc: các chip xếp trong `Wrap`, xuống hàng, không cuộn ngang; vùng chạm `{spacing.mobile-tap-min}`. Chiều cao của mười chip ở 320dp và cỡ chữ 200%: đo khi dựng Figma, vì Tất cả Nhiệm vụ không có mock (MB23).

#### `mobile-detail-section`

- Hành vi:
  - `mobile-hazard-band` (khi có) nằm ngay dưới `top-bar`, ngoài vùng cuộn. Thứ tự khối trong vùng cuộn `[ASSUMPTION]` (Sổ giả định A20, A52): đầu màn (Loại phản ánh của Phản ánh đại diện `{typography.h1}`, `status-chip` và nhãn suy ra, Hạn chót và Mức cuối theo `mobile.row.meta`; dòng `mobile.offline.stale` khi dữ liệu lấy từ bản đọc trên máy) → `mobile-hazard-button` (ở Chờ nghiệm thu là dòng tĩnh `mobile.hazard.safety`) → `mobile-pending-evidence` (khi có; biến thể nguy hại đứng trước) → khối lý do → Công ty môi trường (khi có) → Hiện trường → Phản ánh → Vị trí → Đơn vị xử lý → Người đi cùng (khi có) → Xác minh hiện trường. Tên khối: `mobile.detail.sections`.
  - Khối lý do: mỗi lần bị trả lại một mục `mobile.detail.reason`, mới nhất đầu (Story 8.5); Nhiệm vụ đã thu hồi hoặc đã từ chối có lý do thu hồi, từ chối; kết quả xét không chấp nhận lý do từ chối có `mobile.detail.decline-kept` (MB16). Khối viền `{colors.warning}`, không đóng được.
  - Nội dung bảy khối:
    - Công ty môi trường: chỉ có với Nhiệm vụ thuộc Lĩnh vực thí điểm (dọn rác), khi Nhiệm vụ ở Đang xử lý hay Bị trả lại, hoặc ở trạng thái mở khác mà đã có lần ghi (FR-64; Story 9.15; chot quyết định 59). Dòng `web.label.env-notice` ghi lần gần nhất; chưa có lần nào thì "—". Ở Đang xử lý và Bị trả lại có thêm nút phụ `mobile.btn.call-env` và `text-link` `mobile.btn.record-notice`. Nút gọi ẩn khi cấu hình chưa có số hoặc máy không mở được màn quay số; liên kết ghi vẫn hiện (Story 9.15). Cách gọi và ghi: bên dưới.
    - Hiện trường: ảnh trước của mọi Phản ánh trong Nhóm, trừ ảnh bị loại (Story 7.2); chạm ảnh mở `image-viewer`.
    - Phản ánh: mô tả và Loại phản ánh của từng Phản ánh, Phản ánh đại diện đầu.
    - Vị trí: `map-pin` chỉ xem, một ghim mỗi Phản ánh, giới hạn khung phường (Story 7.3; AD-21); dưới bản đồ luôn ghi vị trí từng Phản ánh bằng chữ (địa chỉ, không có thì tọa độ); nút phóng to, thu nhỏ và "Xem cả khu" là nút điều khiển của `map-pin`, vùng chạm 48dp, không phải chụm hai ngón.
    - Đơn vị xử lý: Đơn vị mình và vai trò chủ trì hoặc phối hợp; tên các Đơn vị khác đang có Nhiệm vụ mở, không nội dung (Story 7.2).
    - Người đi cùng: tên các Người đi cùng của lần nộp Minh chứng gần nhất, mỗi người một `list-row` không icon; không có ai thì không có khối (FR-24; Story 8.8).
    - Xác minh hiện trường: ghi chú và ảnh của Cán bộ phường, khi có (FR-20; Story 5.4).
  - Gọi và ghi Mốc đã báo Công ty môi trường (FR-64; Story 9.15) `[ASSUMPTION]` (Sổ giả định A52):
    - Nhãn nút giữ nguyên văn Story 9.15, không kèm số; số hiện ở dòng chữ ngay dưới nút, như dòng số dưới `button-call`; nhãn đọc của nút là chữ nút kèm số `[ASSUMPTION]` (Sổ giả định A52).
    - Chạm `mobile.btn.call-env`: app mở màn quay số của điện thoại với số trong cấu hình (`tel:`). App không xin quyền gọi, không gọi backend.
    - App về tiền cảnh sau đó thì hỏi bằng `modal` `mobile.modal.env-notified`. "Đã báo" mở `mobile-notice-sheet` với kênh Gọi điện chọn sẵn. "Chưa" đóng hộp, không ghi gì.
    - Chạm `mobile.btn.record-notice`: mở `mobile-notice-sheet`, chưa chọn kênh. Dùng khi báo trực tiếp, bằng văn bản, hoặc gọi bằng máy khác.
    - Ghi được nhiều lần; khối hiện lần gần nhất; không sửa, không xóa. Mốc chỉ để theo dõi: không nhắc, không chặn Nộp Minh chứng khi chưa ghi (chot quyết định 59).
  - Mở Mobile-6 thì app gọi `POST /assignee/tasks/:id/read` một lần để ghi Mốc đã đọc (FR-62; Story 7.4). Mở lúc mất mạng: bản đọc trên máy (State Patterns, Quy tắc chung); Mốc đã đọc: MB14.
  - Không có: lịch sử (Story 9.9), kết quả Kiểm tra hiện trường của Cán bộ phường (Story 8.7; MB17), chỉ đường hay nút mở Google Maps (MB18), tên và số điện thoại Người gửi.
- Trạng thái: đang tải lần đầu là `skeleton` theo bố cục; tải lỗi là `inline-message` `mobile.err.detail` + Thử lại, hoặc bản đọc trên máy kèm `mobile.offline.stale` khi có. Một ảnh lỗi: ô đó `err.detail-photo`, chạm để thử lại; thử lại xin URL ảnh mới, vì URL `/files/:id` ký có hạn ngắn (AD-14 quy tắc 5) `[ASSUMPTION]` (Sổ giả định A43). Ảnh không nằm trong bản đọc trên máy: lúc mất mạng ô ảnh hiện `err.detail-photo`. Bản đồ lỗi: `err.map` thay bản đồ, tọa độ và địa chỉ hiện bằng chữ (Story 7.3). Nhiệm vụ đã đóng: thân rút gọn, đầu màn, khối lý do, Đơn vị xử lý, Người đi cùng (khi có; Story 8.8) và câu `mobile.detail.closed` (Story 7.2). Từng trạng thái Nhiệm vụ: State Patterns, Vòng đời Nhiệm vụ trên app.
- Đọc: tên mỗi khối là tiêu đề cho TalkBack (`Semantics(header: true)`), đi bằng cử chỉ tiêu đề được. Thứ tự đọc theo thứ tự nhìn. Ảnh có nhãn đọc `mobile.sr.photo`, kèm thời điểm chụp nếu có. Khung bản đồ ẩn với TalkBack, thay bằng nhãn đọc `mobile.sr.map`; vị trí bằng chữ ở dưới là nguồn chính.
- Ràng buộc: bản đồ bằng `maplibre_gl`, địa chỉ style lấy từ `/config` (AD-21 quy tắc 3); bản đồ không cuộn theo cử chỉ một ngón trong thân cuộn, để vuốt màn không kéo bản đồ `[ASSUMPTION]` (Sổ giả định A43).

#### `mobile-action-bar`

- Hành vi: thanh cố định ở đáy Mobile-6 (cộng vùng an toàn), chỉ cho Người nhận. Nút theo trạng thái:

  | Trạng thái | Nút | Nguồn |
  | --- | --- | --- |
  | Chờ nhận | "Từ chối…" (`mobile.btn.decline`, nút phụ, trái) và "Nhận Nhiệm vụ" (`mobile.btn.accept`, nút chính, phải) `[ASSUMPTION]` (Sổ giả định A22) | FR-26, FR-27; Story 7.5, 7.6 |
  | Đang xử lý, Bị trả lại | "Nộp Minh chứng…" (`mobile.btn.evidence`, nút chính) | FR-29; Story 8.1, 8.5 |
  | Có bản nháp chờ gửi (Minh chứng hoặc báo nguy hại) | Không thanh; `mobile-pending-evidence` mang nút Thử lại | Story 8.2; memlog 23/11 |
  | Chờ xét từ chối, Chờ nghiệm thu, Tạm dừng, Nhiệm vụ đã đóng | Không thanh | Story 7.2, 12.10 |

  Nhận Nhiệm vụ: một chạm, không hỏi lại `[ASSUMPTION]` (Sổ giả định A22); dòng hệ quả `mobile.accept.consequence` ngay trên thanh, gắn vào nút "Nhận Nhiệm vụ" làm phần mô tả (`Semantics(hint)`). Backend trả xong thì Mobile-6 tải lại, chip lấy từ server, thanh đổi sang "Nộp Minh chứng…", `snackbar` `mobile.msg.accepted`, tiêu điểm vào chip. Nhận cũng ghi Mốc đã đọc nếu còn trống (AD-20 quy tắc 1). Ở Mobile-9 và Mobile-10 thanh chứa nút gửi của `mobile-evidence-review` (`mobile.btn.evidence-submit`, `mobile.btn.hazard-submit`), là `button-primary`.
- Trạng thái: đang gửi thì nút vừa chạm `btn.sending`, nút còn lại khóa, nút quay lại khóa; quá thời hạn chờ phản hồi (Sổ giả định A37) thì coi như mất mạng. Không cập nhật trước: chip và nút đổi theo trạng thái server tải lại sau khi lệnh thành công `[ASSUMPTION]` (Sổ giả định A43). Mất mạng khi Nhận: `inline-message` `mobile.err.offline-action` ngay trên thanh; lỗi cũ xóa khi lệnh bắt đầu, nên bấm lại mà vẫn lỗi thì câu được đọc lại; không xếp hàng (C-5). 409: `mobile.err.invalid-state`, Mobile-6 tải lại trạng thái mới (Story 7.5); tải lại ra Tạm dừng thì hiện dải đỏ thay câu 409.
- Đọc: kết quả lệnh: tiêu điểm vào chip trạng thái, `snackbar` đọc câu thành công (Accessibility Floor, Thông báo động); nút khóa theo Accessibility Floor, Nút khóa.
- Ràng buộc: hai nút trong `OverflowBar`: đủ chỗ thì một hàng, không đủ (khung hẹp, chữ lớn) thì xếp dọc, nút chính dưới cùng `[ASSUMPTION]` (Sổ giả định A22). Thanh cao hơn `{components.wizard-footer.maxHeightRatio}` chiều cao khung nhìn (cỡ chữ lớn, bàn phím mở) thì thôi dính, nằm cuối nội dung, như `wizard-footer`; vùng cuộn chừa chỗ bằng chiều cao thanh để nội dung cuối không bị che.

#### `mobile-hazard-button`

- Hành vi: nút `mobile.btn.hazard` trên Mobile-6, ngay dưới đầu màn, trước khối lý do, để thấy được không cần cuộn ở 320dp và cỡ chữ 200%; **tách khỏi thanh đáy** (memlog 23/11), để không bấm nhầm khi định Nộp Minh chứng `[ASSUMPTION]` (Sổ giả định A20). Chạm → app tải lại trạng thái nếu có mạng → (chưa có quyền máy ảnh) Mobile-14 → Mobile-8 chế độ báo nguy hại → Mobile-10. Luồng: Interaction Primitives, Báo chất thải nguy hại.
- Trạng thái: hiện ở Chờ nhận, Đang xử lý, Bị trả lại, chỉ cho Người nhận (FR-51; Story 12.9). **Ẩn**, không khóa xám, ở Chờ xét từ chối, Chờ nghiệm thu, Tạm dừng, Nhiệm vụ đã đóng (Story 12.9, 12.10) và khi Nhiệm vụ có báo cáo nguy hại chờ gửi (không báo trùng; memlog 23/11). Ở Chờ nghiệm thu, chỗ của nút là dòng tĩnh `mobile.hazard.safety` (memlog 23/11; MB26). Mở từ bản đọc trên máy: theo trạng thái trong bản đọc.
- Đọc: nhãn đọc giống chữ nhìn thấy; icon `triangle-alert` trang trí.
- Ràng buộc: nút phụ rộng hết vùng nội dung, viền, chữ và icon `{colors.status-rejected}` `[ASSUMPTION]` (Sổ giả định A20); không bao giờ là nút chính, không bao giờ nằm trong `mobile-action-bar`. Quy tắc này chỉ áp cho `mobile-hazard-button` ở Mobile-6; nút gửi ở Mobile-10 (`mobile.btn.hazard-submit`) là `button-primary` trong `mobile-action-bar`.

#### `mobile-hazard-band`

- Hành vi: dải đỏ nền đặc ngay dưới `top-bar` của Mobile-6, **ngoài vùng cuộn** (khung màn: `top-bar`, dải, rồi vùng cuộn), nên luôn thấy `[ASSUMPTION]` (Sổ giả định A21); không nút đóng, không tắt bằng "đã đọc", không tự ẩn. Dải theo trạng thái server sau khi tải lại, hoặc theo báo cáo nguy hại chờ gửi trên máy; không theo loại thông báo đẩy (Interaction Primitives, Thông báo đẩy; Sổ giả định A44).
- Trạng thái:
  - Báo cáo nguy hại chờ gửi (vừa bấm gửi ở Mobile-10, chưa tới backend, có sóng hay không): dải hiện ngay trên máy với dòng 1 `web.hazard.onhold`, dòng 2 `mobile.hazard.onhold-leave`, dòng gọi dừng (khi có, như Tạm dừng), rồi dòng cuối `mobile.label.pending-hazard`; mọi nút thao tác biến mất như Tạm dừng (memlog 23/11; Sổ giả định A35). Báo cáo tới backend thì dòng cuối mất.
  - Tạm dừng: dòng 1 `web.hazard.onhold` (FR-42; Story 12.10), dòng 2 `mobile.hazard.onhold-leave` `[ASSUMPTION]` (Sổ giả định A21). Mọi nút thao tác biến mất, kể cả `mobile-hazard-button`; Hạn chót vẫn hiện nhưng không có nhãn quá hạn hay sắp quá hạn (FR-53).
  - Dòng gọi dừng, khi Nhiệm vụ thuộc Lĩnh vực thí điểm và đang Tạm dừng hoặc có báo cáo nguy hại chờ gửi: dòng 3 `mobile.hazard.call-stop` (FR-42, FR-64; Story 12.10; chot quyết định 60). Cấu hình có số thì dưới dòng có nút `mobile.btn.call-env` và dòng số, như ở khối Công ty môi trường. Đây là ngoại lệ duy nhất của "mọi nút thao tác biến mất", vì nút gọi không đổi Nhiệm vụ. Gọi từ dải thì app không hỏi `mobile.modal.env-notified` và không ghi mốc (Story 12.10). Số lấy từ cấu hình app đã tải gần nhất, nên mất sóng dữ liệu vẫn gọi được `[ASSUMPTION]` (Sổ giả định A52).
  - Đã thu hồi với lý do `web.hazard.cancel-reason` (Cờ được xác nhận): dải giữ, chữ đổi thành `mobile.hazard.leave` `[ASSUMPTION]` (Sổ giả định A21; Story 12.15). Tới khi backend trả mã nguyên nhân thu hồi (MB25), app nhận ra lý do này bằng cách so chuỗi lý do.
  - Trở lại sau khi Cờ bị gỡ (`TASK_RESUMED`): dải mất, nút về theo trạng thái trước, Hạn chót mới nếu Hạn chót cũ đã qua (FR-52; Story 12.17).
- Đọc: dải là `Semantics(container: true, header: true, liveRegion: true)` có nhãn vùng `sr.hazard`; nội dung đọc bằng câu nhìn thấy: `mobile.sr.onhold` khi Tạm dừng hoặc có báo cáo chờ gửi, `mobile.sr.cancelled-hazard` khi đã thu hồi vì nguy hại. Gửi báo nguy hại xong thì tiêu điểm TalkBack vào dải; `liveRegion` chỉ là dự phòng. Dải chỉ được đọc khi Nhiệm vụ vừa chuyển sang Tạm dừng hoặc Đã thu hồi vì nguy hại (app nhớ id Nhiệm vụ trong phiên); tải lại không đọc lại (Accessibility Floor, Thông báo động). Mở Mobile-6 đã Tạm dừng thì dải là khối đọc đầu tiên sau `top-bar`. Nút gọi trên dải là nút riêng, đọc sau câu của dải.
- Ràng buộc: không nhấp nháy, không chuyển động; chữ xuống dòng ở cỡ chữ 200%, dải cao lên theo chữ; hình ở `DESIGN.md` (`mobile-hazard-band`).

#### `mobile-camera`

- Hành vi:
  - Máy ảnh trong app (`camera`), không có lựa chọn thư viện ảnh (FR-29; Story 8.1; `ARCHITECTURE-SPINE.md` A4). Vị trí bằng `geolocator` chỉ bật khi màn mở và tắt khi rời màn; không định vị nền (C-6).
  - Trước khi mở, app tải lại trạng thái Nhiệm vụ nếu có mạng; Nhiệm vụ đã sang Tạm dừng thì không mở, Mobile-6 hiện dải đỏ (memlog 23/11). Dung lượng trống dưới ngưỡng thì báo `mobile.err.storage` trước khi mở `[ASSUMPTION]` (Sổ giả định A38).
  - Bố cục từ trên xuống (hình và token ở `DESIGN.md`): dải vị trí đặc; khung ngắm; dải đáy đặc chứa hàng ảnh vừa chụp kèm `mobile.counter`, dòng lý do khi nút chụp khóa, rồi hàng nút: quay lại (trái), nút chụp (giữa), "Xong" `mobile.btn.done` (phải). Lỗi máy ảnh và câu định vị tắt hiện ở chỗ khung ngắm. Không in chữ đè lên khung ngắm hay lên ảnh.
  - Dải vị trí: `b3.locating` rồi `mobile.gps.ok`. Chế độ báo nguy hại thêm dòng `mobile.hazard.distance`. Minh chứng chưa có vị trí: dải giữ `b3.locating` trong lúc app còn lấy, câu `mobile.gps.none-evidence` nằm ở dòng lý do trên nút chụp `[ASSUMPTION]` (Sổ giả định A47).
  - Vị trí: chỉ nhận vị trí lấy sau khi màn mở, sai số dưới ngưỡng đặt trong setting, lấy cho từng ảnh `[ASSUMPTION]` (Sổ giả định A39); vị trí biết lần cuối hay sai số lớn coi như chưa có. Chú thích ảnh ghi sai số.
  - Nút chụp lớn ở giữa dải đáy `[ASSUMPTION]` (Sổ giả định A26), là nút thật (`IconButton` hoặc `InkWell` có vai trò nút). Mỗi lần chụp: máy rung nhẹ; ảnh gắn tọa độ và thời điểm lúc chụp, nén trên máy về tối đa 2 MB (NFR-10; AD-14 quy tắc 7), ghi ngay xuống thư mục app thành phiên chụp (Interaction Primitives, Hàng đợi Minh chứng chờ gửi), vào hàng ảnh nhỏ, `mobile.counter` đổi. Bộ đếm hiện từ lúc mở màn, cả khi chưa chụp ("0 ảnh") `[ASSUMPTION]` (Sổ giả định A47). "Xong" sang Mobile-9 (Minh chứng) hoặc Mobile-10 (báo nguy hại), mang theo mọi ảnh vừa chụp.
  - Thu phóng: chụm hai ngón, và nút 1×/2× (`mobile.sr.zoom`) cho người không chụm được, để chụp chất thải từ xa `[ASSUMPTION]` (Sổ giả định A26). Nút ghi mức đang dùng; chạm thì đổi giữa 1× và 2× `[ASSUMPTION]` (Sổ giả định A47).
  - Quay lại khi chưa chụp ảnh nào: về màn trước, không hỏi. Quay lại khi đã có ảnh: hỏi bằng `mobile.modal.discard-draft` `[ASSUMPTION]` (Sổ giả định A43).
- Trạng thái:
  - Minh chứng, chưa có vị trí: nút chụp khóa (vòng rỗng), dòng `mobile.gps.none-evidence` ngay trên nút chụp, nhãn đọc `mobile.sr.shutter` biến thể khóa (Story 8.1). Sau khoảng 15 giây chưa có vị trí `[ASSUMPTION]` (Sổ giả định A43), dòng vẫn ở đó và app tiếp tục lấy vị trí; có vị trí thì nút mở, dải đổi `mobile.gps.ok`.
  - Báo nguy hại, chưa có vị trí: vẫn chụp được; ảnh ghi `mobile.hazard.no-location`; dòng `mobile.gps.none-hazard` (memlog 23/11; MB3).
  - Vị trí gần đúng (Android 12 trở lên cho chọn): `mobile.gps.approximate` + `mobile.btn.open-settings`; Minh chứng coi như chưa có vị trí, báo nguy hại ghi `mobile.hazard.no-location` (Sổ giả định A39).
  - Định vị của điện thoại đang tắt: `mobile.err.location-off` + `mobile.btn.open-settings` (mở cài đặt vị trí). Quyền máy ảnh hay vị trí bị từ chối: Mobile-14.
  - Máy ảnh không mở được: `mobile.err.camera` + Thử lại.
  - Nhiệm vụ sang Tạm dừng khi màn đang mở: Interaction Primitives, Báo chất thải nguy hại.
- Đọc: nút chụp có nhãn đọc `mobile.sr.shutter`; dải vị trí là vùng live, đọc khi đổi (đang lấy, đã có, chưa có, gần đúng); mỗi lần chụp đọc dạng đọc của `mobile.counter`; chạm nút chụp khi khóa thì tiêu điểm tới dòng lý do; nút quay lại `sr.back`.
- Ràng buộc: khung ngắm theo hướng máy; xoay ngang thì hàng nút nằm ở cạnh ngắn (Responsive & Platform); nền `{colors.ink}`; không nút đèn flash `[ASSUMPTION]` (Sổ giả định A43). Số ảnh tối đa chưa có (MB13); tới khi có, app không chặn số ảnh.

#### `mobile-evidence-review`

- Hành vi:
  - Mobile-9 (Minh chứng): lưới `photo-tile` các ảnh vừa chụp, ô cuối `mobile.btn.capture-more` mở lại Mobile-8; mỗi ảnh có chú thích giờ chụp, vị trí và sai số (dạng ở `DESIGN.md`, `mobile-evidence-review` `[ASSUMPTION]` (Sổ giả định A49)); ô Ghi chú tùy chọn; mục Người đi cùng (`mobile-companion-picker`, tùy chọn; FR-24; Story 8.8); nút chính `mobile.btn.evidence-submit` ở `mobile-action-bar` (FR-29; Story 8.1).
  - Mobile-10 (báo nguy hại): cùng lưới, ảnh thiếu vị trí ghi `mobile.hazard.no-location`; ô Ghi chú (bắt buộc); dòng hệ quả `mobile.hazard.consequence` ngay trên nút chính `mobile.btn.hazard-submit` ở `mobile-action-bar` (FR-51; Story 12.9). Không hộp xác nhận: dòng hệ quả và nhãn nút thay cho hộp, như Kết thúc xử lý nguy hại ở phần Web `[ASSUMPTION]` (Sổ giả định A43).
  - Mỗi ảnh tải lên riêng ngay khi có mạng (`POST /uploads`, nguồn `CAMERA`, một file mỗi request; Story 0.14, 8.1); lỗi một ảnh không chặn ảnh khác. Bỏ ảnh như `photo-tile` của Mini App: ảnh rời ngay, `snackbar` `b2.removed` có Hoàn tác.
  - Gửi một chạm. `Idempotency-Key` tạo ở lần gửi đầu và dùng lại cho mọi lần gửi lại của cùng Minh chứng hoặc cùng báo cáo (AD-19 quy tắc 1; Story 8.1, 12.9). Sau lần gửi đầu, ảnh, ghi chú và Người đi cùng không sửa được nữa, để cùng `Idempotency-Key` luôn đi với cùng nội dung; muốn đổi thì bỏ nháp rồi làm lại (Sổ giả định A37). Ngoại lệ duy nhất: 400 vì Người đi cùng (`mobile-companion-picker`). Ảnh chưa tải lên thì app tải trước rồi gửi lệnh (AD-19 quy tắc 4).
  - Gửi Minh chứng xong: về Mobile-6; Mobile-6 và danh sách tải lại, chip lấy từ server (thường là Chờ nghiệm thu; Tạm dừng hay Bị trả lại thì hiện đúng trạng thái đó), thanh đáy ẩn, `snackbar` `mobile.msg.evidence-sent` hiện sau khung hình đầu của Mobile-6, tiêu điểm vào chip; Nhiệm vụ rời Cần xử lý.
  - Bấm gửi báo nguy hại: Interaction Primitives, Báo chất thải nguy hại.
  - Quay lại khi đã có ảnh hoặc ghi chú: hỏi bằng `mobile.modal.discard-draft` `[ASSUMPTION]` (Sổ giả định A43).
- Trạng thái:
  - Chưa có ảnh: nút gửi khóa, lý do `web.err.need-photo`.
  - Mobile-10 thiếu ghi chú: bấm gửi thì không gọi lệnh, ô hiện `mobile.err.required-note`, tiêu điểm về ô (Accessibility Floor, Lỗi biểu mẫu).
  - Một ảnh tải lỗi: như `photo-tile` (`err.photo-upload`, Thử lại, Bỏ ảnh).
  - Đang gửi Minh chứng: nút gửi ghi `mobile.sending.progress`, đọc mỗi khi xong một ảnh. Back và nút quay lại vẫn dùng được: rời màn thì lệnh thành bản nháp chờ gửi. Quá thời hạn chờ phản hồi phía app thì coi như mất mạng (Sổ giả định A37).
  - Mất mạng hoặc không nhận được phản hồi: Minh chứng thành bản nháp chờ gửi, về Mobile-6 với `mobile-pending-evidence` (C-5; Story 8.2); `snackbar` `mobile.msg.queued` chỉ hiện sau khi ghi tệp xong. Ghi tệp lỗi vì bộ nhớ đầy: lỗi chặn `mobile.err.storage`, ở lại màn, ảnh giữ. Báo nguy hại: giữ nháp trên máy và tự gửi khi có mạng, `mobile.msg.queued` biến thể nguy hại `[ASSUMPTION]` (C-5; MB2; Sổ giả định A35).
  - 409 (Nhiệm vụ vừa đổi): tải lại; ra Tạm dừng thì hiện dải đỏ thay `mobile.err.invalid-state`; trạng thái khác thì `mobile.err.invalid-state`. Ảnh và ghi chú giữ thành nháp kẹt (Story 8.2, 12.10). Báo nguy hại gặp 409 vì Nhiệm vụ đã Tạm dừng: khối nháp ghi `mobile.pending.stuck` biến thể nguy hại (MB28); vì đã Chờ nghiệm thu: Mobile-6 hiện `mobile.hazard.safety` (MB26). 400, 413, 429: theo bảng kết quả gửi (Interaction Primitives, Hàng đợi Minh chứng chờ gửi); ảnh giữ. 400 chỉ vì Người đi cùng: theo `mobile-companion-picker`.
- Đọc: nhãn ô bắt buộc có chữ "(bắt buộc)"; dòng hệ quả gắn với nút gửi làm phần mô tả (`Semantics(hint)`); ô ảnh, nút bỏ ảnh và ô cuối có nhãn đọc `mobile.sr.photo`.
- Ràng buộc: bàn phím mở thì nút gửi vẫn tới được bằng cuộn, như `wizard-footer`. Độ dài tối đa của ghi chú chưa có (MB13).

#### `mobile-companion-picker`

- Hành vi: mục `mobile.label.companions` ở Mobile-9, dưới ô Ghi chú, tùy chọn (FR-24; Story 8.8). Chạm mục mở danh sách toàn màn: Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, không bị khóa, trừ chính mình; sắp theo tên; mỗi dòng một ô đánh dấu; chọn được nhiều người. Nút `mobile.btn.done` hay Back đóng danh sách và giữ lựa chọn. Người đã chọn hiện thành chip dưới mục, mỗi chip có nút bỏ. Mục luôn trống khi mở Mobile-9, kể cả lần nộp lại sau Bị trả lại, vì mỗi lần ra hiện trường có thể khác người `[ASSUMPTION]` (Sổ giả định A52).
- Trạng thái:
  - Mục luôn ghi `mobile.companion.hint`, kể cả khi đã chọn; người đã chọn là chip dưới mục. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung A.
  - Danh sách tải khi mở Mobile-9 (route chưa có: Open Questions MB29) và lưu cùng bản đọc trên máy, nên mất sóng vẫn chọn được `[ASSUMPTION]` (Sổ giả định A52). Không tải được và không có bản trên máy: mục ghi `mobile.companion.load-error`; vẫn nộp được, không có Người đi cùng.
  - Đơn vị không còn ai khác: mục ghi `mobile.companion.empty`, không mở được.
  - Người đi cùng là một phần của bản nháp chờ gửi (Interaction Primitives, Hàng đợi Minh chứng chờ gửi).
  - 400 chỉ vì Người đi cùng (người đó vừa bị khóa hay chuyển Đơn vị; Story 8.8): ở Mobile-9 thì chip người đó viền lỗi, mục hiện `mobile.err.companion`; với nháp chờ gửi thì khối chờ gửi hiện `mobile.pending.companion`. Bỏ người đó rồi gửi lại với cùng `Idempotency-Key`, vì lần gửi lỗi không giữ khóa (AD-19 quy tắc 2) `[ASSUMPTION]` (Sổ giả định A52).
- Đọc: mục là nút; nhãn đọc gồm tên người đã chọn. Mỗi dòng của danh sách đọc là ô đánh dấu có trạng thái chọn. Nút bỏ trên chip có nhãn đọc `mobile.sr.companion-remove`.
- Ràng buộc: không tìm kiếm trong danh sách (Interaction Primitives, Khác). Ở cỡ chữ 200%, tên xuống dòng, không cắt.

#### `mobile-pending-evidence`

- Hành vi: khối "chờ gửi" trên Mobile-6, ngay dưới `mobile-hazard-button` (hoặc dưới đầu màn khi nút ẩn), khi Nhiệm vụ có nháp; khi khối hiện thì `mobile-action-bar` ẩn. Hai biến thể, cùng hình:
  - Minh chứng: tiêu đề `mobile.label.pending`.
  - Báo nguy hại: tiêu đề `mobile.label.pending-hazard`, thân `mobile.hazard.queued`; đứng trên khối Minh chứng khi có cả hai (memlog 23/11).

  Thân theo kết quả gửi gần nhất (Interaction Primitives, Hàng đợi Minh chứng chờ gửi, bảng Kết quả gửi): `mobile.pending.body`, `mobile.pending.login`, `mobile.pending.update`, `mobile.pending.quota`, `mobile.pending.companion`, `mobile.pending.stuck`, `mobile.pending.resumed`. Minh chứng còn chờ mà Hạn chót dưới 24 giờ hoặc đã qua: thêm dòng `mobile.pending.deadline` chữ `{colors.ink}`. Liên kết Thử lại (`btn.retry`) gửi ngay. Quy tắc hàng đợi: Interaction Primitives, Hàng đợi Minh chứng chờ gửi.
- Trạng thái:
  - Chờ mạng: như trên. Đang gửi: Thử lại thành `btn.sending`.
  - Xong: khối mất, Mobile-6 tải lại, chip lấy từ server; Minh chứng thì `snackbar` `mobile.msg.evidence-sent`. Khối đang có tiêu điểm thì tiêu điểm về chip.
  - Kẹt (lớp Vĩnh viễn, ví dụ 409 vì Nhiệm vụ đã Tạm dừng hoặc đã thu hồi; C-13; Story 8.2, 12.10): viền `{colors.status-rejected}`, thân `mobile.pending.stuck`; không tự gửi lại, Thử lại ẩn; nút `mobile.btn.discard-draft` mở `modal` `mobile.modal.discard-draft`.
  - Nhiệm vụ Tạm dừng trở lại sau khi Cờ bị gỡ: thân `mobile.pending.resumed`, Thử lại và `mobile.btn.discard-draft`; app không tự gửi, để Người nhận xem lại ảnh chụp trước khi Tạm dừng `[ASSUMPTION]` (Sổ giả định A43).
- Đọc: khối là vùng live; TalkBack chỉ đọc trạng thái cuối (xong, kẹt), không đọc mỗi lần khối đổi qua lại khi sóng chập chờn.
- Ràng buộc: hình ở `DESIGN.md` (`mobile-pending-evidence`).

#### `mobile-decline-sheet`

- Hành vi: Mobile-7, sheet từ đáy (`showModalBottomSheet`, cuộn được, trong vùng an toàn). Đầu sheet: tiêu đề theo `mobile.page.titles` và nút đóng `x` vùng chạm 48dp, nhãn đọc `mobile.sr.close`. Ô Lý do nhiều dòng (bắt buộc), Cán bộ phụ trách đọc nguyên văn; nút chính `mobile.btn.decline-submit`. Không có danh sách lý do mẫu (`.working/source-digest-flutter.md` 3.2). Gửi xong: sheet đóng, Mobile-6 tải lại, chip Chờ xét từ chối, thanh đáy ẩn, `snackbar` `mobile.msg.declined`, tiêu điểm vào chip; Nhiệm vụ rời Cần xử lý (FR-27; Story 7.6).
- Trạng thái:
  - Ô trống hoặc chỉ có khoảng trắng: nút gửi khóa, dòng lý do `web.err.required-reason` (Cán bộ phụ trách là người đọc lý do; Story 7.6).
  - Đóng sheet: mọi đường (nút đóng, kéo xuống, chạm lớp phủ, Back) đều đóng sheet và giữ chữ cho lần mở lại trong phiên `[ASSUMPTION]` (Sổ giả định A27).
  - Mất mạng: `mobile.err.offline-action` trong sheet; sheet không đóng, chữ giữ; không xếp hàng (C-5).
  - 409 (Nhiệm vụ vừa bị thu hồi hay đổi trạng thái): sheet đóng, Mobile-6 tải lại, `mobile.err.invalid-state` ở đầu thân `[ASSUMPTION]` (Sổ giả định A43); ra Tạm dừng thì dải đỏ thay câu này.
  - Nhiệm vụ sang Tạm dừng khi sheet đang mở: sheet đóng, chữ giữ, Mobile-6 hiện dải đỏ (Interaction Primitives, Báo chất thải nguy hại).
- Đọc: sheet là một lớp chặn; tiêu đề sheet có `Semantics(namesRoute: true, header: true)` và nhận tiêu điểm khi mở. Đóng không gửi thì tiêu điểm về nút "Từ chối…"; gửi xong thì về chip trạng thái.
- Ràng buộc: bàn phím mở thì sheet nâng lên trên bàn phím, nút gửi luôn thấy. Độ dài tối đa của lý do chưa có (MB13).

#### `mobile-notice-sheet`

Giống `mobile-decline-sheet`; dưới đây chỉ ghi phần khác `[ASSUMPTION]` (Sổ giả định A52).

- Hành vi: tiêu đề theo `mobile.page.titles`. Nhóm nút chọn một kênh `web.ext.channels` (bắt buộc; cùng ba kênh với FR-59); mở từ hộp `mobile.modal.env-notified` thì Gọi điện chọn sẵn. Ô Ghi chú tùy chọn. Nút chính `mobile.btn.record-notice-submit` gửi `POST /assignee/tasks/:id/env-company-notices`; giờ ghi là giờ server lúc lệnh tới (Story 9.15). Xong: sheet đóng, Mobile-6 tải lại, dòng `web.label.env-notice` đổi, `snackbar` `mobile.msg.notice-saved`, tiêu điểm vào dòng đó.
- Trạng thái: chưa chọn kênh thì nút gửi khóa, dòng lý do `mobile.err.need-channel`. Mất mạng: `mobile.err.offline-action` trong sheet; không xếp hàng (C-5). 409 (Nhiệm vụ vừa đổi trạng thái): sheet đóng, Mobile-6 tải lại, `mobile.err.invalid-state`; ra Tạm dừng thì dải đỏ thay câu. 400: lỗi dưới ô theo `fields`.
- Đọc: nhóm kênh là nhóm nút chọn có nhãn nhóm; mỗi nút đọc trạng thái chọn. Đóng không gửi thì tiêu điểm về `mobile.btn.record-notice`.

#### `mobile-permission-explainer`

- Hành vi: màn giải thích luôn đứng trước hộp hỏi quyền của Android; app chỉ mở hộp đó khi người dùng chạm `btn.continue` (C-7). Không xin quyền lúc vừa mở app.
  - Mobile-3 (thông báo): sau lần đăng nhập đầu (sau Mobile-2 nếu có), chỉ trên Android 13 trở lên và khi app chưa hỏi quyền này. Thân `mobile.perm.notif`; liên kết `mobile.btn.later` vào Cần xử lý `[ASSUMPTION]` (Sổ giả định A28). Dưới Android 13 không có màn này.
  - Mobile-14 (máy ảnh và vị trí): khi bấm "Nộp Minh chứng…" hay "Báo chất thải nguy hại…" mà chưa có quyền máy ảnh hoặc vị trí; hiện lần đầu và sau mỗi lần bị từ chối `[ASSUMPTION]` (Sổ giả định A28). Thân `mobile.perm.camera`. Chạm Tiếp tục mở hộp hỏi máy ảnh rồi vị trí chính xác; đủ quyền thì sang Mobile-8.
  - **Biến thể khối** (dải nhắc ở đầu Cần xử lý, khối mời ở đầu Mobile-11): `inline-message` cảnh báo đứng trên dòng đầu của danh sách, không nút đóng, không chặn thao tác; kiểm lại mỗi lần app về tiền cảnh, hiện tới khi quyền thông báo và kênh An toàn đều bật `[ASSUMPTION]` (Sổ giả định A40). Ở Cần xử lý: thân `mobile.notif.off`. Ở Mobile-11: thân `mobile.perm.notif`. Chưa từng hỏi quyền thì kèm `text-link` `btn.continue` (mở hộp hỏi); bị từ chối vĩnh viễn, kênh An toàn tắt hay bị hạ mức thì kèm `text-link` `mobile.btn.open-settings` (trang thông báo của app).
- Trạng thái:
  - Bị từ chối một lần: ở lại màn, `inline-message` lỗi `mobile.perm.denied-once` (đọc ngay), Tiếp tục hỏi lại.
  - Bị từ chối vĩnh viễn (Android không hiện hộp nữa): `mobile.perm.denied` với tên quyền, nút `mobile.btn.open-settings` mở trang cài đặt của app. App trở lại tiền cảnh thì kiểm lại quyền; đủ thì đi tiếp `[ASSUMPTION]` (Sổ giả định A44).
  - Báo nguy hại thiếu quyền vị trí: vẫn sang Mobile-8, ảnh ghi `mobile.hazard.no-location` (memlog 23/11). Thiếu quyền máy ảnh thì không báo được, vì báo nguy hại cần ảnh chụp trực tiếp (Story 12.9).
  - Chỉ cho vị trí gần đúng: `mobile.gps.approximate` + `mobile.btn.open-settings`; Minh chứng coi như chưa có vị trí `[ASSUMPTION]` (Sổ giả định A39).
  - Quyền thông báo bị từ chối: app vẫn dùng được; Cần xử lý có dải nhắc và Mobile-11 có khối mời (biến thể khối ở trên).
- Đọc: tiêu đề màn là tiêu đề cho TalkBack và nhận tiêu điểm khi màn mở. Biến thể khối đọc theo thứ tự nhìn, không phải vùng live.
- Ràng buộc: không xin vị trí nền; không xin quyền ảnh của thư viện.

#### `mobile-update-blocker`

- Hành vi: Mobile-13. Khi một request bất kỳ nhận 426 `APP_VERSION_TOO_OLD` (mọi route trừ `/files`, `/health`), app hiện màn chặn này, phủ toàn app, không thanh tab (Story 0.9, 0.14; C-12). Màn vẫn chặn cả báo chất thải nguy hại (memlog 23/11; miễn 426 cho route báo nguy hại: MB27). Nội dung: `mobile.update.title`, `message` của backend, câu an toàn `mobile.hazard.safety`, `mobile.update.body`, `mobile.update.drafts` khi còn nháp, dòng phiên bản đang cài, `mobile.help.admin`. Nút Thử lại (`btn.retry`) gửi lại request để kiểm phiên bản sau khi cài. Không có nút tải APK (MB8); không có Đăng xuất, vì lệnh đăng xuất cũng nhận 426. Back đưa app về nền (`SystemNavigator.pop()`), không rời màn.
- Trạng thái: một trạng thái; Thử lại khi đang gửi thành `btn.sending`. Bản nháp và phiên chụp trên máy giữ nguyên, hàng đợi dừng tới khi app được cập nhật `[ASSUMPTION]` (Sổ giả định A27).
- Đọc: tiêu đề nhận tiêu điểm khi màn hiện.

#### `mobile-login`

- Hành vi:
  - Mobile-1: không khung thẻ `[ASSUMPTION]` (Sổ giả định A27); `web.login.title`, ô tên đăng nhập, ô mật khẩu, nút `web.btn.login`, dòng `mobile.help.admin` cuối màn. Nút hiện mật khẩu là nút thật, nhãn đọc `mobile.sr.password-toggle`. Hai ô khai báo gợi ý tự điền tên đăng nhập và mật khẩu; không chặn dán, để trình quản lý mật khẩu điền được. Phím "Xong" của bàn phím ở ô mật khẩu gửi.
  - Đăng nhập xong: lưu token, gửi token FCM (`POST /assignee/device-token`; Story 1.6); cờ phải đổi mật khẩu → Mobile-2; lần đầu trên Android 13+ → Mobile-3; rồi Cần xử lý, hoặc Nhiệm vụ đang chờ mở từ thông báo, hoặc màn đang dở trước 401 của cùng tài khoản.
  - Mobile-2: ô mật khẩu hiện tại, mật khẩu mới, nhập lại trong một `AutofillGroup` (gợi ý tự điền mật khẩu và mật khẩu mới), không chặn dán, mỗi ô có nút hiện mật khẩu; quy tắc mật khẩu hiện sẵn dưới ô mới; nút chính `web.btn.password`. Xong: tới từ đăng nhập thì `snackbar` `mobile.msg.password` và đi tiếp như trên; tới từ Hồ sơ thì về Hồ sơ, Hồ sơ hiện `inline-message` thông tin cùng câu (thay đổi nhìn thấy).
- Trạng thái:
  - Sai tên đăng nhập hoặc mật khẩu: `web.err.login`, một câu cho cả hai trường hợp; giữ tên đăng nhập, xóa ô mật khẩu.
  - Sai 5 lần: `web.err.login-locked`. Bị Admin khóa: `web.err.account-locked`. Tài khoản vai trò web: `mobile.err.wrong-platform`. Mất mạng: `mobile.err.offline-action`. Đang gửi: `btn.sending`.
  - Mobile-2: mật khẩu hiện tại sai là `message` của backend; ngay sau một lần đổi không nhận được phản hồi thì thêm `mobile.err.password-retry`. Mật khẩu mới chưa đạt `web.err.password-rule`; nhập lại không khớp `web.err.password-mismatch`.
  - Bàn phím mở: nội dung cuộn, nút gửi tới được.
- Đọc: lỗi hiện dưới ô (chữ lỗi của ô nhập) và được TalkBack đọc; tiêu điểm về ô mật khẩu đã xóa, hoặc ô lỗi đầu tiên ở Mobile-2, kể cả khi có hai lỗi cùng lúc.
- Ràng buộc: Mobile-2 bắt buộc (cờ phải đổi mật khẩu) không có nút quay lại; Back không rời màn mà hiện `inline-message` `mobile.err.password-required` kèm `text-link` `web.btn.logout` (Story 1.6).

## State Patterns

Hình: frame ghi ở cột Trạng thái; khung wireframe và các trạng thái chưa có hình ở § Tham chiếu hình (WF-Luồng).

**Quy tắc chung cho danh sách** (khu phản ánh gần đây ở Trang chủ, Thông báo, Phản ánh của tôi, danh mục B1) **và Chi tiết.** Đang tải: `skeleton` theo bố cục thật (Trang chủ ba dòng, B1 năm dòng, Hồ sơ hai dòng, Chi tiết theo bố cục). Lỗi tải hoặc mất mạng: `inline-message` + Thử lại (`err.list`); nội dung đã tải trước đó vẫn hiện. Tải thêm lỗi: dòng `err.list-more` ở cuối (`list-row`). Rỗng: Trang chủ `home.empty`; Phản ánh của tôi `home.empty` + nút Gửi phản ánh (Story 9.2); Thông báo `notif.empty`. Chi tiết không tồn tại hoặc của người khác (404): `err.not-found`. Gửi đánh giá đang chạy hoặc lỗi: `rating`. Bảng trạng thái theo màn chỉ ghi trạng thái riêng của từng màn.

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Mở Mini App, đăng nhập ngầm đang chạy | Trang chủ hiện ngay: tiêu đề, nút Gửi phản ánh, dòng bản nháp (đọc từ `nativeStorage`); khu phản ánh gần đây là `skeleton`. Chạm Gửi phản ánh lúc này: `button-primary-hero` nhận chạm, chờ đăng nhập xong rồi mở luồng gửi (memlog 28/11). Quá 10 giây chưa xong `[ASSUMPTION]` thì chuyển sang trạng thái Đăng nhập ngầm thất bại. |
| Mọi màn | Đăng nhập ngầm thất bại | Màn chặn với `err.zalo` và Thử lại. |
| Trang chủ | Rỗng (gồm lần đầu dùng) · F02 | Nút Gửi phản ánh; khu phản ánh gần đây thay bằng `home.empty`. Không hình minh họa. |
| Trang chủ | Lỗi / mất mạng | `inline-message` ở khu phản ánh gần đây. Nút Gửi và dòng bản nháp vẫn dùng được. |
| Trang chủ | Bản nháp · F03 | Dòng `home.draft`, đứng trên dòng thông báo chưa đọc. |
| Trang chủ | Có thông báo chưa đọc | Dòng `home.unread` mở tab Thông báo; huy hiệu số trên tab. |
| 2a | Bình thường | `reg.2a.title`, `reg.2a.body`, nút chính Chia sẻ số điện thoại qua Zalo. |
| 2a | Từ chối chia sẻ số / Zalo lỗi / mất mạng | `inline-message` lỗi (`err.phone-denied`, `err.zalo`) và lời giải thích; nút chính Thử lại; ở lại 2a. |
| 2a | Token số điện thoại hết hạn (trở về từ 2b) | `inline-message` `err.phone-expired`; nút chính Chia sẻ lại. Việc đã đồng ý ở 2b được giữ: chia sẻ lại xong thì hoàn tất đăng ký luôn, không mở lại 2b. |
| 2a | `SELF_ENTRY` | Ô nhập số + Tiếp tục; lỗi định dạng theo trường dưới ô. |
| 2b | Đang tải nội dung đồng ý | `skeleton` ở tóm tắt; Tôi đồng ý khóa. |
| 2b | Bình thường | Số đã nhận (khi đã có), tóm tắt ba dòng, dòng gập mở (đóng sẵn), Tôi đồng ý. |
| 2b | Nội dung đồng ý vừa đổi (`CONSENT_VERSION_OUTDATED`) | Tải lại nội dung, giữ số, `inline-message` thông tin `reg.2b.consent-changed` `[ASSUMPTION]`. |
| 2b | Mất mạng khi chạm Tôi đồng ý | `inline-message`, nút chính Thử lại; giữ số đã nhận. |
| B1 Loại phản ánh | Lỗi / mất mạng | Theo quy tắc chung (`err.list`). Không có trạng thái rỗng: Lĩnh vực thí điểm không ẩn được (FR-4). |
| B1 Loại phản ánh | Chưa chọn | Tiếp khóa, dòng lý do `err.no-category`. |
| B1 Loại phản ánh | Chọn Loại thuộc Lĩnh vực thí điểm | `safety-note` theo bảng An toàn chất thải nguy hại. Tiếp mở. |
| B2 Ảnh và mô tả | Rỗng | Dòng giải thích quyền ảnh (`perm.photo`), chỉ ô Thêm ảnh; Tiếp khóa, dòng lý do `err.photo-none`. Lĩnh vực thí điểm: thêm `b2.safety` phía trên ô Thêm ảnh. |
| B2 Ảnh và mô tả | Từ chối quyền ảnh | `inline-message` lỗi `err.photo-perm` dưới lưới + Thử lại; Tiếp khóa. |
| B2 Ảnh và mô tả | Đang tải ảnh | Từng ô có vòng quay riêng. Tiếp mở khi có ít nhất 1 ảnh tải xong (Story 2.2); ảnh còn lại tiếp tục tải. |
| B2 Ảnh và mô tả | Lỗi một ảnh / mất mạng · F08 | Ảnh đó rời lưới, thành hàng lỗi dưới lưới với Thử lại, Bỏ ảnh; ảnh khác và mô tả không mất. |
| B2 Ảnh và mô tả | Vừa bỏ ảnh | `snackbar` `b2.removed`. |
| B3 Vị trí | Đang lấy vị trí | Bản đồ hiện, dòng `b3.locating` (đọc qua `role="status"`); chưa có ghim. |
| B3 Vị trí | Không có GPS và vị trí trong ảnh | `b3.empty`, nút Đặt ghim ở giữa bản đồ và ô nhập vị trí `b3.text-label`. Không có vị trí mặc định (Story 2.3). Tiếp khóa tới khi có ghim hoặc có chữ trong ô. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |
| B3 Vị trí | Đã nhập vị trí, chưa có ghim | Dòng `b3.source` ghi vị trí đã nhập, và `b3.text-note`. Không kiểm ranh giới trên máy; Tiếp mở (Story 2.3). |
| B3 Vị trí | Có ghim trong phường | Dòng `b3.source`, nhóm Dịch ghim, nút Dùng vị trí hiện tại; Tiếp mở. Vị trí từ GPS hoặc EXIF thì ô nhập khóa (Story 2.3). |
| B3 Vị trí | Backend từ chối vị trí đã nhập (`LOCATION_UNRESOLVED`, `OUT_OF_BOUNDARY`) | Từ B4 về B3. `message` của backend hiện ngay dưới ô nhập, đọc qua `role="alert"`; tiêu điểm vào ô; chữ đã nhập còn nguyên để sửa. Thả ghim thay cho nhập cũng được. Ảnh và mô tả không mất (Story 2.4). |
| B3 Vị trí | Bản đồ lỗi hoặc mất mạng, chưa có tọa độ | `err.map` + Thử lại, và ô nhập vị trí; Tiếp mở khi ô có chữ, chưa có chữ thì khóa (Story 2.3). |
| B3 Vị trí | Bản đồ lỗi hoặc mất mạng, đã có GPS hoặc EXIF trong phường | `inline-message` thông tin `err.map-has-loc`; Tiếp mở (Story 2.7, còn mở: Open Questions 1). |
| B3 Vị trí | Ngoài phường · F10 | `inline-message` lỗi `err.out-of-ward` ngay dưới bản đồ khi đặt ghim, đọc qua `role="alert"`; Tiếp khóa; chạm bản đồ hoặc Dịch ghim vào trong phường thì mở. Áp cho mọi nguồn GPS, EXIF, ghim. |
| B4 Xem lại | Bình thường | Bốn dòng xem lại (`list-row`): Loại phản ánh, Ảnh (tối đa ba ảnh nhỏ 40px), Mô tả, Vị trí (bản đồ nhỏ 72 × 56 và dòng nguồn; memlog 28/11; vị trí nhập tay thì hiện chữ đã nhập và dòng nguồn, không có bản đồ nhỏ); chạm một dòng về bước đó. Không hiện địa chỉ: địa chỉ chỉ có sau khi gửi (Open Questions 2). |
| B4 Xem lại | Bản đồ nhỏ không tải được | Dòng Vị trí chỉ còn chữ `b3.source`; không báo lỗi; Gửi vẫn mở. |
| B4 Xem lại | Còn ảnh đang tải | Gửi khóa, dòng lý do `b4.uploading`; mở khi mọi ảnh xong hoặc bị bỏ `[ASSUMPTION]`. |
| B4 Xem lại | Nội dung đồng ý đổi phiên bản | `inline-message` thông tin `b4.consent-changed` trên chân wizard. Chạm Gửi mở 2b; đồng ý xong về B4 và gửi tiếp với cùng `Idempotency-Key` `[ASSUMPTION]`. |
| B4 Xem lại | Đang gửi | Gửi khóa (`btn.sending`); nút quay lại và Back của Android khóa. |
| B4 Xem lại | Mất mạng / không phản hồi · F12 | Thân màn thay bằng `inline-message` `err.offline-send` và danh sách phần đã giữ; tiêu điểm vào tiêu đề khối; Gửi lại (nút chính), Về Trang chủ (nút phụ). Bản nháp: Interaction Primitives, Luồng gửi khi mất mạng. |
| B4 Xem lại | Backend từ chối (ngoài phường, Loại phản ánh đã ẩn, mô tả quá dài) | Giữ bản nháp; hiện `message` của backend cạnh dòng liên quan; chạm dòng để sửa; không tự gửi lại. Riêng vị trí nhập tay bị từ chối thì về thẳng B3 (State B3). |
| B4 Xem lại | `CONSENT_REQUIRED` / `NOT_REGISTERED` | Mở 2b hoặc 2a; xong thì gửi lại với cùng `Idempotency-Key` (Story 2.4). |
| B4 Xem lại | `UPLOAD_EXPIRED` | Về B2, `err.upload-expired` đọc qua `role="alert"`; ảnh hết hạn hiện thành hàng lỗi. Trong cùng phiên, Thử lại tải lại ảnh còn trên máy bằng một chạm; sau khi Mini App khởi động lại phải chọn lại `[ASSUMPTION]`. Giữ Loại phản ánh, mô tả, vị trí `[ASSUMPTION]`. |
| Xác nhận đã nhận | Thành công | Tiêu điểm vào tiêu đề. `confirm.title`, `confirm.body`, chip Đã gửi, thời điểm gửi, địa chỉ. Về Trang chủ (nút chính), Xem phản ánh này (nút phụ). |
| Xác nhận đã nhận | Không có địa chỉ (VietMap lỗi) | Ẩn dòng địa chỉ; không báo lỗi (Story 2.6). |
| Thông báo | Trỏ tới phản ánh đã ẩn | Hiện câu chung backend dựng; mở Chi tiết hiện phần còn lại (Story 9.1). |
| Chi tiết | Một ảnh không tải được | Ô ảnh đó hiện `err.detail-photo` + chạm để thử lại; phần còn lại vẫn hiện. |
| Trả lời Yêu cầu bổ sung | Rỗng | Gửi trả lời khóa tới khi có chữ hoặc ảnh (Story 5.7). |
| Trả lời Yêu cầu bổ sung | Ảnh lỗi / mất mạng | Ảnh lỗi: hàng lỗi, Thử lại từng ảnh. Mất mạng: giữ chữ trên màn, Thử lại với cùng `Idempotency-Key`. Không lưu qua lần khởi động lại. |
| Trả lời Yêu cầu bổ sung | Yêu cầu đã đóng | `err.ycbs-closed`; về Chi tiết. |
| Hồ sơ | Chưa đăng ký | `profile.unregistered` + nút mở 2a (Story 1.10). |
| Hồ sơ | Đã đăng ký | Họ tên (hoặc `profile.no-name`) và số điện thoại; mục Cỡ chữ nếu được bật. Sửa họ tên tại chỗ; đổi số đi qua 2a. Không mục mật khẩu. |
| Hồ sơ | Đổi Cỡ chữ | Áp ngay cho cả Mini App, lưu `nativeStorage`, giữ qua lần mở sau; đọc `sr.textsize` qua `role="status"`. |
| Hồ sơ | Lỗi lưu / mất mạng | Lỗi theo trường dưới ô; giữ chữ đã gõ; Thử lại. |

**Chi tiết phản ánh theo trạng thái.** Phần chung: chip trạng thái, tên Loại phản ánh (`{typography.h1}`), tên Lĩnh vực, địa chỉ hoặc Khu vực, ảnh đã gửi, mô tả, dòng thời gian. Frame: Tham chiếu hình (F22-F29).

| Trạng thái của phản ánh | Chip | Phần thêm | Hành động |
| --- | --- | --- | --- |
| `SUBMITTED` | Đã gửi | — | — |
| `RECEIVED` | Đã tiếp nhận | Mốc thêm vào dòng thời gian | — |
| `IN_PROGRESS` | Đang xử lý | Mốc thêm | — |
| Có Yêu cầu bổ sung đang mở | Cần bổ sung thông tin | `inline-message` biến thể yêu cầu `ycbs.title`: nội dung yêu cầu nguyên văn, thời điểm | Trả lời (nút chính) |
| Yêu cầu bổ sung đã trả lời | Trạng thái thật | `inline-message` thông tin một dòng `ycbs.answered` | — |
| `COMPLETED` | Đã xử lý xong (`status-chip-header-completed`) | Cặp ảnh trước/sau đứng ngay dưới đầu trang; khối chấm sao hoặc `rating.done` | Gửi đánh giá |
| `COMPLETED`, không có ảnh sau | Đã xử lý xong | Ảnh trước một mình, dòng `detail.no-after` `[ASSUMPTION]` | Gửi đánh giá |
| `REJECTED` | Không được tiếp nhận | "Lý do" nguyên văn, thời điểm, Loại phản ánh, Khu vực. Không ảnh, mô tả, tọa độ, địa chỉ: dữ liệu này bị ẩn ngay (FR-41; Story 9.4). Sau 90 ngày vẫn hiện lý do. | Không nút sửa, rút, mở lại |
| `CLOSED` | Ngoài thẩm quyền | `closed.fixed`, `closed.prd` (ghi chú cán bộ nếu có), `detail.closed-final` | Nút `call.1022` |
| Cờ nguy hại (mọi trạng thái Cờ) | Trạng thái thật, kèm nhãn nguy hại khi Đã xác nhận | Theo bảng An toàn chất thải nguy hại | Nút `call.115`, `call.114` khi Đã xác nhận |
| Có ảnh bị Admin loại | — | Ảnh đó không hiện | — |
| Phản ánh đã gộp vào Nhóm | Trạng thái của Nhóm | Chỉ dữ liệu của chính mình (Foundation, Phạm vi dữ liệu) | — |

### Web

**Quy tắc chung cho mọi màn Web** (nơi duy nhất ghi rỗng, lọc rỗng, lỗi tải). Đang tải: `skeleton` theo bố cục thật, không hiệu ứng (bảng giữ tiêu đề cột; Chi tiết Nhóm hai cột). Lỗi tải hoặc mất mạng: `inline-message` + Thử lại (`err.list`) đúng chỗ bị lỗi; phần đã tải vẫn hiện. **Lỗi không bao giờ tự biến mất** (HIG): không dùng `message` của Ant Design cho lỗi; khối lỗi chỉ mất khi thử lại thành công hoặc khi rời màn. Lọc rỗng ở mọi danh sách: `web.empty.filter` + Bỏ lọc. Thành công: Interaction Primitives, Phản hồi sau thao tác. Phạm vi dữ liệu theo vai trò: Foundation. Bảng dưới chỉ ghi trạng thái riêng.

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Sắp hết phiên (còn 2 phút) | `inline-message` thông tin `web.session.warn` đầu vùng chính, đọc qua `role="status"`; nút `web.btn.session-continue` gửi một request để giữ phiên rồi khối mất (WCAG 2.2.1) `[ASSUMPTION]`. Đang mở một `web-modal`: khối hiện ở đầu thân hộp đó (trên ô đầu tiên), không ở trang bên dưới; tiêu điểm giữ nguyên chỗ đang gõ, Tab tới được nút trong hộp; bấm xong khối mất, tiêu điểm về chỗ cũ; chữ đang gõ giữ nguyên (memlog 27/11). Không gửi request giữ phiên ngầm khi gõ |
| Mọi màn | Hết phiên (401 sau 8 giờ không hoạt động) | `web-modal` `web.modal.session` trên trang đang mở, không đổi tiêu đề tab; tiêu điểm vào ô mật khẩu. Đăng xuất từ hộp: còn chữ chưa gửi thì hỏi `web.session.logout-draft`, rồi xóa nháp và về Web-1 (tiêu điểm vào `h1`). Đăng nhập xong: hộp đóng, dữ liệu tải lại, bộ lọc và chữ đang gõ còn, tiêu điểm về phần tử có tiêu điểm trước đó (kể cả trong `web-modal` đang mở); lệnh ghi vừa nhận 401 không tự gửi lại, cán bộ bấm lại `[ASSUMPTION]`. Chữ đang gõ còn sau khi tab tải lại: Interaction Primitives, Nháp `[ASSUMPTION]` |
| Mọi màn | Phải đổi mật khẩu (`PASSWORD_CHANGE_REQUIRED`) | Chỉ hiện Web-2, không menu (Story 1.3) |
| Mọi màn | 403: vai trò không có quyền (ví dụ Lãnh đạo mở đường dẫn của một lệnh ghi) | Trang `web.err.forbidden` + liên kết về màn đầu |
| Mọi màn | 404: không tồn tại hoặc ngoài phạm vi (ví dụ Nhóm vừa được chuyển lại cho Cán bộ phường khác) | Trang `web.err.not-found` + liên kết về danh sách trước; câu không cho biết mục có tồn tại hay không |
| Mọi màn | 409 `INVALID_STATE`: người khác vừa đổi Nhóm hoặc Nhiệm vụ | `inline-message` `web.err.invalid-state` ở chỗ vừa bấm; màn tải lại trạng thái mới; biểu mẫu giữ chữ đã gõ |
| Mọi màn | Có Cờ Chờ xác nhận trong phạm vi (Admin, Cán bộ phường) | `web-alert-band`; khối mời `web.band.invite` ở màn đầu khi chưa bật thông báo trình duyệt |
| Mọi màn | Lãnh đạo | Foundation, Lãnh đạo; ngoại lệ duy nhất có ô nhập là Web-3 (sửa họ tên, đổi mật khẩu của chính mình) |
| Đăng nhập | Sai tên đăng nhập hoặc mật khẩu | `web.err.login` dưới hai ô, một câu cho cả hai trường hợp (Story 1.3); giữ tên đăng nhập, xóa ô mật khẩu `[ASSUMPTION]`; cách gắn câu và tiêu điểm ở `web-login` |
| Đăng nhập | Sai 5 lần liên tiếp (`LOGIN_LOCKED`) | `web.err.login-locked`; nút Đăng nhập vẫn bấm được; backend trả giờ mở lại thì câu nêu giờ đó |
| Đăng nhập | Tài khoản bị khóa (`ACCOUNT_LOCKED`) | `web.err.account-locked` |
| Đăng nhập | Tài khoản Cán bộ phòng ban (`WRONG_PLATFORM`) | `web.err.wrong-platform` |
| Đăng nhập | Đang gửi | Nút `btn.sending`, khóa |
| Đổi mật khẩu lần đầu | Sai mật khẩu hiện tại hoặc mật khẩu mới chưa đạt | Lỗi theo trường dưới ô (Story 1.3): mật khẩu hiện tại sai là câu của backend; mật khẩu mới chưa đạt `web.err.password-rule`; nhập lại không khớp `web.err.password-mismatch`. Quy tắc hiện sẵn dưới ô mật khẩu mới, chữ `{colors.ink-secondary}`, gắn `aria-describedby`: tối thiểu 8 ký tự, khác mật khẩu hiện tại (Story 1.3 đang hiểu) |
| Hồ sơ | Lưu họ tên lỗi | Lỗi theo trường dưới ô (câu của backend) hoặc `inline-message` + Thử lại; ô giữ chữ đã gõ |
| Hồ sơ | Trình duyệt đã chặn thông báo của WRMS | `inline-message` thông tin `web.notify.blocked` thay nút Bật thông báo; công tắc âm báo vẫn dùng được |
| Hàng chờ | Rỗng | `web.empty.queue`; khung phải trống |
| Hàng chờ | Nhóm có Cờ Chờ xác nhận | Đứng đầu danh sách bất kể sắp và lọc, với `web-hazard-tag` (FR-13); khi đã chia khu thì đứng trên mọi khu, không thuộc khu nào (quyết định 53) |
| Hàng chờ | AI chưa xong hoặc lỗi | Nhãn "đang phân tích" hoặc "chưa phân tích" (`web.label.ai`); Mức gợi ý trống, ô mức để trống, Nhóm xếp như Trung bình (FR-13; quyết định 52); mọi thao tác vẫn làm được (FR-12) |
| Hàng chờ | Có Đề xuất gom chờ duyệt | Nhãn "đề xuất gom"; Tiếp nhận và chuyển… khóa tới khi Admin xác nhận hoặc bác, lý do `web.lock.merge-pending-receive` (Story 4.9 đang hiểu; W9) |
| Hàng chờ | Có Ảnh bị gắn cờ | Dòng ghi `web.label.flagged`. Mọi ảnh của Nhóm bị loại: Tiếp nhận và chuyển… khóa, lý do `web.lock.all-photos-removed` (FR-15) |
| Hàng chờ | Nhóm đã chuyển còn Ảnh bị gắn cờ chưa quyết định | Dòng ở khu Đã tiếp nhận hoặc Đang xử lý, ghi `web.label.flagged`, Cán bộ phụ trách và ô mức theo Web-4; quyết định xong ảnh cuối cùng thì dòng rời Hàng chờ (Story 4.10; quyết định 51) |
| Hàng chờ | Nhóm đã chuyển có Cán bộ phụ trách bị khóa | Dòng ở khu theo trạng thái, ghi `web.label.owner-locked`; chuyển cho cán bộ không bị khóa thì dòng rời Hàng chờ (Story 4.11; quyết định 51) |
| Hàng chờ | Khu Đã tiếp nhận hoặc Đang xử lý đang thu gọn | Chỉ còn tiêu đề khu và số Nhóm; Nhóm ghim vẫn hiện (quyết định 53) |
| Tất cả Nhóm, Nhóm của tôi, Nhóm nguy hại | Rỗng | `web.empty.groups`, `web.empty.hazard` |
| Chi tiết Nhóm | Một ảnh không tải được | Ô ảnh đó `err.detail-photo` + Thử lại; Thử lại xin URL ảnh mới, vì URL ký có hạn ngắn (NFR-5; AD-14) `[ASSUMPTION]` |
| Chi tiết Nhóm | Nhóm đã bị gộp đi (`GROUP_MERGED`) | `inline-message` `web.err.merged` + liên kết tới Nhóm đích `[ASSUMPTION]` |
| Chi tiết Nhóm | Chưa có Mức gợi ý ("chưa phân tích") | Ô Mức cuối không điền sẵn; chữ "chưa phân tích" ở chỗ Mức gợi ý |
| Chi tiết Nhóm | Yêu cầu bổ sung đang mở, hoặc đã có trả lời | Dưới Phản ánh liên quan: `web.ycbs.open` kèm nội dung đã hỏi. Có trả lời: chữ, ảnh và thời điểm Người gửi trả lời thay dòng đó (FR-21, FR-34) |
| Chi tiết Nhóm | Lãnh đạo xem Phản ánh bị từ chối | Loại phản ánh, Khu vực, lý do, thời điểm; không mô tả, ảnh, tọa độ (Story 9.11) |
| Chi tiết Nhóm | Theo trạng thái Nhóm và Cờ | Các bảng Chi tiết Nhóm theo trạng thái bên dưới |
| Nghiệm thu | Nhiệm vụ đã rời Chờ nghiệm thu; Tạm dừng | Theo `web-compare`, Trạng thái |
| Cần xử lý | Một khối rỗng | Khối thu thành một dòng `web.empty.block` `[ASSUMPTION]`; cả ba khối rỗng: `web.empty.todo` |
| Cần xử lý | Mục đã đánh dấu đọc (kể cả của khối "Chờ xét và quá hạn") | Vẫn ở khối tới khi việc được làm: lý do được xét, Nhiệm vụ hết quá hạn (Hạn chót mới, Minh chứng nộp, thu hồi, Tạm dừng) hoặc có kết quả ngoài hệ thống; không tự ẩn (FR-34; Story 9.8) |
| Cần xử lý | Nhóm vừa được chuyển lại cho người khác | Mọi mục của Nhóm đó rời trang của người cũ, sang trang của người mới (AD-10 quy tắc 7) |
| Nhiệm vụ | Quá hạn, quá hạn đọc, sắp quá hạn | Chữ "quá hạn" cạnh Hạn chót, "quá hạn đọc" cạnh Mốc đã đọc, kèm icon. Chờ nghiệm thu và Tạm dừng không tính quá hạn (PRD §4; FR-40). "quá hạn đọc" theo Hạn đọc 4 giờ (W6) |
| Nhiệm vụ | Nhiệm vụ ngoài hệ thống | Ô Mốc đã đọc và Mốc đã xử lý hiện `web.ext.notified`; không bao giờ hiện "chưa đọc" (FR-62; Story 9.10) |
| Nhiệm vụ | Lĩnh vực thí điểm, chưa báo Công ty môi trường | Ô `web.label.env-notice` hiện "—", chữ thường; không chip, không bộ lọc, không màu cảnh báo, không nút sửa (FR-64; Story 9.16; chot quyết định 59) |
| Nhiệm vụ | Lĩnh vực khác; Nhiệm vụ ngoài hệ thống | Ô `web.label.env-notice` để trống, không ghi "—"; Chi tiết Nhóm không có mục này (Story 9.16) |
| Nhiệm vụ | Rỗng | `web.empty.tasks` |
| Thông báo | Rỗng | `notif.empty` |
| Tổng quan | Không có số liệu trong khoảng đã chọn | `web-stat-card` hiện 0; `web-chart` thay bằng `web.empty.chart` `[ASSUMPTION]` |
| Bản đồ | Bản đồ không tải được | `err.map` + Thử lại; danh sách điểm dưới bản đồ và các màn khác vẫn dùng được (Story 10.8) |
| Bản đồ | Bật trạng thái Đã từ chối (Admin, Lãnh đạo) | Phản ánh bị từ chối, đang ẩn hay đã xóa chi tiết, không có tọa độ: không có điểm. Mỗi Khu vực có Phản ánh bị từ chối vẽ ranh giới nét đứt (file ranh giới) và nhãn `web.map.rejected-area` ở giữa, không tô màu theo số; danh sách dưới bản đồ thêm khối `web.map.rejected-title`, mỗi Khu vực một dòng `web.map.rejected-row`, không phải liên kết (memlog 27/11; Story 10.9). Cán bộ phường không có chip Đã từ chối |
| Bản đồ | Không có điểm nào trong khoảng thời gian và bộ lọc đã chọn | Bản đồ vẫn hiện khung phường; dòng `web.empty.map` thay danh sách điểm, kèm Bỏ lọc |
| Quản trị · Tài khoản | Khóa Cán bộ phường còn phụ trách Nhóm | `web.modal.account-lock` nêu số Nhóm đang mở và liên kết tới Tất cả Nhóm lọc theo người đó (Story 4.11); trước khi có Story 4.11 hộp không có dòng này, khóa vẫn chạy |
| Quản trị · Tài khoản | Khóa Cán bộ phòng ban còn Nhiệm vụ đang mở | `web.modal.account-lock` nêu số Nhiệm vụ đang mở (Assigned, Accepted, Submitted, Returned, On Hold, Declined chưa xét); khóa xong Cán bộ phụ trách các Nhóm đó nhận thông báo để thu hồi và giao lại (Story 1.14) |
| Quản trị · Tài khoản | Đặt lại mật khẩu | `web.modal.password-reset`: Admin nhập mật khẩu mới; lưu xong mọi phiên của người đó bị đăng xuất, cờ phải đổi mật khẩu bật, bộ đếm sai và khóa 15 phút được xóa (Story 1.5). Mật khẩu không hiện lại sau khi đóng hộp; WRMS không gửi mật khẩu cho ai |
| Quản trị · Tài khoản | Tên đăng nhập đã có | Lỗi dưới ô tên đăng nhập `web.err.username-taken` (hoặc câu của backend); hộp giữ dữ liệu |
| Quản trị · Tài khoản | Dòng của chính tài khoản đang đăng nhập | Nút Khóa khóa kèm `web.lock.self` (Story 1.5 đang hiểu) |
| Quản trị · Danh mục | Lĩnh vực thí điểm | Nút Ẩn khóa kèm `web.lock.pilot-domain`; chỉ đổi được tên hiển thị (FR-4) |
| Quản trị · Đơn vị xử lý | Ẩn một Đơn vị còn Nhiệm vụ đang mở | Không chặn: Đơn vị rời Gợi ý phân luồng và danh sách giao mới, Nhiệm vụ cũ giữ tên Đơn vị (FR-5); hộp `web.modal.hide` nêu số Nhiệm vụ đang mở `[ASSUMPTION]` |
| Quản trị · Đơn vị xử lý | Đơn vị "trong hệ thống" chưa có Cán bộ phòng ban | Dòng mang nhãn `web.label.unit-no-officer` (FR-5) |
| Quản trị · Quy tắc phân luồng | Sửa khung giờ đêm | `web.modal.night-window` ghi hai mốc giờ vào setting, không tạo phiên bản bộ quy tắc; giờ sai dạng: lỗi dưới ô. Khung mới áp cho mọi lần tính Gợi ý từ lúc lưu, kể cả lần tính lại của Nhóm đã tiếp nhận `[ASSUMPTION]` (Story 12.2, Cần chốt còn mở) |
| Quản trị · Quy tắc phân luồng | Đổi Đơn vị chủ trì mặc định | `web.modal.rule-lead` chỉ liệt kê Đơn vị "trong hệ thống" không ẩn; lưu tạo phiên bản mới như hộp quy tắc (Story 12.2: Đơn vị ngoài hệ thống làm chủ trì bị trả 400) |
| Quản trị · Quy tắc phân luồng | Lưu trong hộp quy tắc | Mỗi lần lưu ở `web.modal.rule`, `web.modal.rule-delete` hay `web.modal.rule-lead` tạo ngay một phiên bản mới (memlog 27/11); trang tải lại bảng và số phiên bản; `web.msg.rule-saved`. Gợi ý phân luồng đã tạo không đổi (Story 12.2) |
| Quản trị · Đơn vị xử lý | Đổi chế độ sang "phối hợp ngoài hệ thống" khi còn Cán bộ phòng ban, hoặc khi Đơn vị đang chủ trì mặc định | 409 (`UNIT_HAS_ASSIGNEES` hoặc lỗi của Story 12.2): lỗi dưới ô Chế độ của `web.modal.unit`, hộp giữ dữ liệu |
| Quản trị · Quy tắc phân luồng, Cài đặt | Giá trị không hợp lệ khi lưu | Lỗi theo trường (câu của backend; Cài đặt: `web.err.setting-range` dưới ô của `web.modal.setting`) theo Lỗi biểu mẫu; giá trị cũ còn hiệu lực tới khi lưu được |
| Quản trị · Dữ liệu ẩn | Rỗng | `web.empty.hidden` |
| Quản trị · Dữ liệu ẩn | Đang mở lại | Nút `btn.sending`, khóa tới khi có response |
| Quản trị · Dữ liệu ẩn | Đã mở lại | Khung nét đứt được thay bằng khối `web.hidden.revealed-title` (`h2`): ảnh (`photo-tile`, nhãn đọc theo `web.sr.photo`), mô tả, địa chỉ và tọa độ, bản đồ nhỏ; dòng `web.hidden.revealed-note` dưới tiêu đề; nút mở lại biến mất. `web.msg.revealed` đọc qua `role="status"`; tiêu điểm tới `h2` vừa hiện. Không lưu trạng thái "đã mở": rời trang hay tải lại thì về khung nét đứt (Story 11.8) |
| Quản trị · Dữ liệu ẩn | Liên kết ảnh hết hạn | Ảnh thành ô giữ chỗ `web.hidden.photo-expired` kèm nút phụ "Mở lại dữ liệu đang ẩn"; mô tả và vị trí giữ tới khi rời trang `[ASSUMPTION]`. Mở lại lần nữa ghi thêm một sự kiện |
| Quản trị · Dữ liệu ẩn | Mở lại lỗi | 409 `INVALID_STATE` (dữ liệu đã xóa hoặc không còn gì ẩn): `inline-message` `web.err.reveal-gone` thay khung nét đứt, không có nút; lỗi khác: `inline-message` kèm Thử lại, khung nét đứt giữ nguyên |
| Quản trị · Dữ liệu ẩn | Mục sắp tới hạn xóa 90 ngày | Bảng sắp theo số ngày còn lại tăng dần; số ngày là chữ trong ô, không tô màu `[ASSUMPTION]` |
| Quản trị · Xuất số liệu | Đang tạo; lỗi | Nút `btn.sending`; lỗi là `inline-message` + Thử lại |
| Ảnh chụp trên điện thoại | Từ chối vị trí của trình duyệt | `inline-message` `web.err.geo-denied`; nút ghi khóa ở bước bắt buộc ảnh có vị trí (gỡ Cờ, Kết thúc xử lý nguy hại; Story 12.17, 12.19). W10: có cho gửi khi từ chối vị trí không? |
| Ảnh chụp trên điện thoại | Đang lấy vị trí; vị trí hết giờ (`TIMEOUT`, `POSITION_UNAVAILABLE`) | Đang lấy: nút ghi khóa kèm `web.lock.locating`. Sau khoảng 15 giây không có: `inline-message` `web.err.geo-timeout` + `web.btn.geo-retry` (gọi lại Geolocation) `[ASSUMPTION]` |
| Ảnh chụp trên điện thoại | Trình duyệt chặn máy ảnh, hoặc cán bộ hủy máy ảnh | Chặn: `inline-message` `web.err.camera-blocked` (kèm đường đi cài đặt), ngay trên nút Chụp ảnh. Hủy: không báo lỗi, bước giữ nguyên. W10: có cho chọn ảnh từ thư viện khi máy ảnh bị chặn không (hai bước đòi ảnh chụp trực tiếp)? |
| Ảnh chụp trên điện thoại | Một ảnh tải lỗi | Như `photo-tile` của Mini App: hàng lỗi với `err.photo-upload`, Thử lại, Bỏ ảnh |
| Ảnh chụp trên điện thoại | Mất mạng hoặc lỗi khi gửi Kết thúc xử lý nguy hại, gỡ Cờ, Xác minh hiện trường | `inline-message` lỗi + Thử lại ngay trên nút ghi; ảnh đã tải, kết luận và ghi chú giữ nguyên; tab bị tải lại: Interaction Primitives, Nháp `[ASSUMPTION]` |

**Chi tiết Nhóm theo trạng thái.** Phần chung: Information Architecture, Web-6. Ba bảng dưới ghi `web-action-panel` hiện gì cho từng vai trò; bước không áp dụng thì ẩn. Ai gỡ được Cờ nào, ảnh nào cần cho việc gỡ, Hạn chót mới và hệ quả của từng kết luận: Interaction Primitives, Chất thải nguy hại.

*Admin*

| Trạng thái Nhóm | Bước trong khung | Nút ngoài các bước | Khóa |
| --- | --- | --- | --- |
| Chờ tiếp nhận (Submitted) | 1. Cờ nguy hại (khi có). 2. Đề xuất gom: Xác nhận gom, Bác đề xuất. 3. Ảnh bị gắn cờ: mỗi ảnh một lý do, Giữ ảnh, Loại ảnh. 4. Loại phản ánh: gợi ý theo Nhãn ảnh (FR-60; W13), Sửa Loại phản ánh…, Đặt làm Phản ánh đại diện. 5. Tiếp nhận và chuyển… (nút chính), kèm Gợi ý phân luồng để tham khảo | Từ chối Phản ánh… và Tách khỏi Nhóm… trên từng Phản ánh; Gộp vào Nhóm khác…, Gắn Cờ nguy hại…, Đóng Ngoài thẩm quyền… ở cuối khung (Story 4.4–4.10, 12.8, 12.16) | Hàng chờ ở bảng trên |
| Đã tiếp nhận (Received), Đang xử lý (In Progress) | Ảnh bị gắn cờ: Giữ ảnh, Loại ảnh | Tách khỏi Nhóm…, Gộp vào Nhóm khác…, Chuyển lại quyền phụ trách…. Không Mức cuối, không giao, không Nghiệm thu (Story 4.3) | — |
| Đã xử lý xong (Completed) | Không thao tác `[ASSUMPTION]` | — | — |
| Ngoài thẩm quyền (Closed) | Không thao tác; lý do, ghi chú, người đóng, thời điểm | — | — |
| Nhóm nguy hại, Cờ Chờ xác nhận | Nhóm ở Submitted: bước 1 Cờ nguy hại có ảnh mang nhãn "nguy hại", "y tế" và độ tin cậy; Xác nhận Cờ… (nút chính, hộp chọn Cán bộ phụ trách), Gỡ Cờ… (lý do, ít nhất một ảnh có sẵn; Story 12.17). Nhóm đã chuyển: không nút Cờ, dòng `web.hazard.owner-acts` | — | Từ chối Phản ánh…, Loại ảnh mang nhãn "nguy hại" hoặc "y tế", Đóng Ngoài thẩm quyền… khóa với `web.lock.hazard-pending` (Story 12.14) |
| Nhóm nguy hại, Cờ Đã xác nhận | Không thao tác Cờ; route gỡ của Admin trả 403 (Story 12.18) | — | — |

*Cán bộ phụ trách*

| Trạng thái Nhóm | Bước trong khung | Nút ngoài các bước | Khóa |
| --- | --- | --- | --- |
| Chờ tiếp nhận | Không thấy: Nhóm chưa có Cán bộ phụ trách (404) | — | — |
| Đã tiếp nhận | 1. Xác minh hiện trường (tùy chọn; ghi chú, ảnh chụp). 2. Mức cuối: Thấp, Trung bình, Cao; Mức gợi ý và loại rác AI phát hiện đứng cạnh ô chọn (FR-19). 3. Phân luồng và giao (`web-routing-table`) | Gửi Yêu cầu bổ sung… trên từng Phản ánh; Sửa Loại phản ánh… (Story 12.7); Gắn Cờ nguy hại…; Đóng Ngoài thẩm quyền…. Đóng Nhóm không cần xử lý: chưa có nút (W5) | Phân luồng và giao khóa tới khi có Mức cuối; Đóng Ngoài thẩm quyền… chỉ khi không có Nhiệm vụ đang mở |
| Đang xử lý | Phân luồng và giao còn để thêm Đơn vị chưa giao; danh sách Nhiệm vụ với nút theo bảng Nút trên dòng Nhiệm vụ | Gửi Yêu cầu bổ sung…, Sửa Loại phản ánh…, Gắn Cờ nguy hại…, Đóng Ngoài thẩm quyền… | Đóng Ngoài thẩm quyền… khóa khi còn Nhiệm vụ đang mở (`web.lock.open-tasks`) |
| Đã xử lý xong | Không bước; Nhiệm vụ, Mốc đã trả lời công dân, điểm đánh giá của Người gửi khi có (FR-45) | — | — |
| Ngoài thẩm quyền | Không thao tác; lý do, ghi chú, người đóng, thời điểm | — | — |
| Nhóm nguy hại, Cờ Chờ xác nhận | Bước 1 Cờ nguy hại: Xác nhận Cờ… (nút chính), Gỡ Cờ… (Story 12.17) | — | Phân luồng và giao khóa với `web.lock.hazard`; Nhiệm vụ đang mở ở Tạm dừng. Hai nút Cờ khóa khi còn Đề xuất gom chờ duyệt (`web.lock.merge-pending`) |
| Nhóm nguy hại, Cờ Đã xác nhận | Bước 1 Kết thúc xử lý nguy hại: ảnh chụp trực tiếp có thời điểm và vị trí, kết luận (không chọn sẵn), ghi chú tùy chọn, nút ghi mang kết luận và dòng hệ quả (Story 12.19) | Gỡ Cờ… (lý do, ảnh mới; Story 12.18); Người gửi nhận thông báo đính chính (§ Key Flows, UJ-9) | Giao cho Đơn vị trong hệ thống và Đóng Ngoài thẩm quyền… khóa với `web.lock.hazard`; ở Xét lý do từ chối, Không chấp nhận lý do khóa (Story 12.14) |

*Lãnh đạo* (không bước, không nút)

| Trạng thái Nhóm | Thấy |
| --- | --- |
| Chờ tiếp nhận | Chỉ xem (W8): Phản ánh, Mức gợi ý, nhãn phân tích |
| Đã tiếp nhận | Gợi ý phân luồng, Cán bộ phụ trách, Nhiệm vụ (chưa có) |
| Đang xử lý | Nhiệm vụ với ba mốc |
| Đã xử lý xong | Như Cán bộ phụ trách; Mốc đã trả lời công dân có thời điểm (edge của UJ-10) |
| Ngoài thẩm quyền | Lý do, ghi chú, người đóng, thời điểm |
| Nhóm nguy hại (Cờ Chờ xác nhận hoặc Đã xác nhận) | Cờ, nguồn Cờ, ảnh có nhãn |

**Nút trên dòng Nhiệm vụ** (Cán bộ phụ trách; nhãn `web.btn.task-row`).

| Trạng thái Nhiệm vụ | Nút | Nguồn |
| --- | --- | --- |
| Đã giao, Đã nhận, Bị trả lại | Đổi Hạn chót…, Thu hồi… | FR-22, FR-43; Story 5.5, 6.3 |
| Người nhận từ chối, chưa xét | Xét lý do từ chối… (mục cũng ở Cần xử lý) | FR-28; Story 7.7 |
| Người nhận từ chối, đã chấp nhận lý do; Đã thu hồi | Giao lại… (Nhóm nguy hại: khóa, `web.lock.hazard`) | FR-25; Story 6.5, 12.14 |
| Chờ nghiệm thu | Nghiệm thu… (nút chính của dòng); Thu hồi… khóa, `web.lock.accept-first` | FR-30; Story 6.3, 8.3 |
| Tạm dừng | Không nút; dòng `web.hazard.onhold` | Story 12.10 |
| Đã duyệt | Không nút | — |
| Ngoài hệ thống, Đã giao | Ghi đã báo…, Đổi Hạn chót…, Thu hồi… | FR-59; Story 12.4 |
| Ngoài hệ thống, Đã nhận | Ghi kết quả…, Đổi Hạn chót…, Thu hồi… | FR-59; Story 12.4 |

### Mobile

**Quy tắc chung cho mọi màn Mobile** (nơi duy nhất ghi rỗng, lỗi tải, mất mạng, tải lại).

- **Đang tải** lần đầu: `skeleton` theo bố cục thật, không hiệu ứng (danh sách ba dòng `mobile-task-row`, Chi tiết theo khối), vùng chờ đọc `sr.loading`. Đã có dữ liệu thì tải lại không hiện `skeleton`, giữ nguyên các khối đang hiện, nên TalkBack không đọc lại dải đỏ hay khối chờ gửi.
- **Lỗi tải hoặc mất mạng**: `inline-message` + Thử lại (`err.list` ở danh sách, `mobile.err.detail` ở Mobile-6) đúng chỗ lỗi; phần đã tải trong phiên vẫn hiện. Tải thêm trang lỗi: dòng `err.list-more` + Thử lại ở cuối. Lỗi không tự biến mất: không dùng `snackbar` cho lỗi chặn.
- **Tải lại.** Kéo xuống, hoặc chạm `mobile.btn.reload` ở dòng `mobile.list.updated` đầu Cần xử lý, Tất cả Nhiệm vụ, Thông báo; tải xong đọc `mobile.sr.list-result`. Danh sách tải lại khi quay về màn. **Mỗi lần app về tiền cảnh**, app tải lại danh sách và Mobile-6 đang mở, rồi kiểm quyền thông báo và kênh An toàn; **trước khi mở Mobile-8**, app tải lại trạng thái Nhiệm vụ nếu có mạng (memlog 23/11, bù cho thông báo đẩy bị tắt). Không tải lại được thì đầu màn có dòng `mobile.offline.stale` chữ `{colors.ink}`.
- **Sau mọi lệnh thành công**, kể cả kết quả gửi lại của hàng đợi: Mobile-6 và danh sách tải lại, chip lấy từ server, không tự đặt. Thành công có `snackbar` và luôn kèm thay đổi nhìn thấy trong màn (chip đổi, dòng rời danh sách, khối mất).
- **Bản đọc trên máy** (memlog 23/11; vượt `ARCHITECTURE-SPINE.md` A5 "không offline đầy đủ", nên chờ MB24). App lưu Cần xử lý và Chi tiết các Nhiệm vụ đang mở: mọi trường chữ, trạng thái, vai trò, Hạn chót, lý do, tọa độ, địa chỉ; không lưu ảnh gốc `[ASSUMPTION]` (Sổ giả định A34). App cũng lưu danh sách đồng nghiệp cho `mobile-companion-picker` và cấu hình app đã tải, gồm số Công ty môi trường `[ASSUMPTION]` (Sổ giả định A52). Bản đọc gắn id tài khoản. Mất sóng, kể cả khi mở app lúc không có sóng: Cần xử lý và Mobile-6 hiện bản đọc kèm `mobile.offline.stale`; Mobile-6 vẫn có `mobile-hazard-button` và "Nộp Minh chứng…" theo trạng thái trong bản đọc, lệnh đi vào hàng đợi; Nhận và Từ chối báo `mobile.err.offline-action`. Bản đọc ghi Tạm dừng thì vẫn hiện dải đỏ. Xóa khi đăng xuất, khi tài khoản khác đăng nhập trên máy, và khi server báo Nhiệm vụ đã đóng hoặc ngoài phạm vi.
- Phạm vi dữ liệu: Foundation. Bảng dưới chỉ ghi trạng thái riêng.

**Vòng đời Nhiệm vụ trên app.** Nơi duy nhất ghi Mobile-6 hiện gì theo trạng thái. Cột Thanh đáy và nút nguy hại theo `mobile-action-bar`, `mobile-hazard-button`. Chỉ Người nhận mở được Mobile-6 (Foundation); khối Công ty môi trường chỉ có ở Lĩnh vực thí điểm (`mobile-detail-section`).

| Trạng thái (nhãn app) | Ở tab | Thanh đáy (Người nhận) | Nút báo nguy hại | Mobile-6 hiện thêm | Thông báo tới app | Nguồn |
| --- | --- | --- | --- | --- | --- | --- |
| Chờ nhận (Assigned) | Cần xử lý | Từ chối… · Nhận Nhiệm vụ | Hiện | Chấm chưa đọc trên dòng tới khi Người nhận mở Chi tiết; dòng `mobile.accept.consequence` trên thanh | `TASK_ASSIGNED`; `TASK_UNREAD_REMINDER` sau Hạn đọc 4 giờ, chỉ Người nhận | FR-26, FR-27, FR-63; Story 7.4–7.6, 11.3 |
| Đang xử lý (Accepted) | Cần xử lý | Nộp Minh chứng… | Hiện | Lĩnh vực thí điểm: khối Công ty môi trường có `mobile.btn.call-env` và `mobile.btn.record-notice` (Story 9.15). Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) khung A, A' | `TASK_DUE_SOON` 24 giờ trước Hạn chót | FR-29, FR-39; Story 8.1, 11.1 |
| Chờ xét từ chối (Declined, chưa xét) | Tất cả Nhiệm vụ | Không | Ẩn | — | `TASK_DECLINE_REVIEWED` khi được xét | FR-27, FR-28; Story 7.6, 7.7 |
| Đã từ chối (Declined, đã đóng) | Tất cả Nhiệm vụ | Không | Ẩn | Thân rút gọn, lý do từ chối | — | FR-28; Story 7.2, 7.7 |
| Chờ nghiệm thu (Submitted) | Tất cả Nhiệm vụ | Không | Ẩn; chỗ của nút là dòng tĩnh `mobile.hazard.safety` | Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung C | Không (Cán bộ phụ trách nhận `EVIDENCE_SUBMITTED`) | FR-29; Story 8.1; memlog 23/11; MB26 |
| Bị trả lại (Returned) | Cần xử lý | Nộp Minh chứng… | Hiện | Khối lý do, mới nhất đầu; Hạn chót đã qua thì quá hạn ngay; Lĩnh vực thí điểm: khối Công ty môi trường như Đang xử lý | `TASK_RETURNED` | FR-30, FR-40; Story 8.5 |
| Đã duyệt (Approved) | Tất cả Nhiệm vụ | Không | Ẩn | Thân rút gọn | Không có (mâu thuẫn F-4 của source-digest-flutter; MB11) | FR-30 |
| Đã thu hồi (Cancelled) | Tất cả Nhiệm vụ; Cần xử lý khi còn nháp kẹt | Không | Ẩn | Thân rút gọn, lý do thu hồi; thu hồi vì chất thải nguy hại thì `mobile-hazard-band` `mobile.hazard.leave` | `TASK_CANCELLED`: kênh Nhiệm vụ; thu hồi vì chất thải nguy hại thì kênh An toàn (MB25) | FR-43; Story 6.3, 12.15; memlog 23/11 |
| Tạm dừng (On Hold) | Cần xử lý, đứng đầu | Không | Ẩn | `mobile-hazard-band` `web.hazard.onhold` và `mobile.hazard.onhold-leave`; Lĩnh vực thí điểm thì thêm `mobile.hazard.call-stop` và nút gọi khi cấu hình có số; không nhãn quá hạn, sắp quá hạn. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html) khung B | `TASK_ON_HOLD`, kênh An toàn; Người đi cùng nhận `TASK_ON_HOLD_COMPANION` | FR-24, FR-51, FR-53, FR-64; Story 12.9, 12.10 |
| Báo cáo nguy hại chờ gửi (trên máy; server chưa đổi trạng thái) | Cần xử lý, đứng đầu cùng nhóm Tạm dừng | Không | Ẩn | `mobile-hazard-band` hiện ngay, thêm dòng `mobile.label.pending-hazard`; Lĩnh vực thí điểm thì có dòng gọi dừng như Tạm dừng; khối chờ gửi biến thể nguy hại; "Nộp Minh chứng…" ẩn | — | memlog 23/11; MB2 |
| Trở lại sau khi Cờ bị gỡ | Như trạng thái trước | Như trạng thái trước | Như trạng thái trước | Dải mất; Hạn chót mới khi Hạn chót cũ đã qua | `TASK_RESUMED` (kênh: MB6) | FR-52; Story 12.17 |
| Hạn chót đổi (trạng thái giữ nguyên) | Như cũ | Như cũ | Như cũ | Hạn chót mới; thôi quá hạn khi Hạn chót mới ở tương lai | `TASK_DEADLINE_CHANGED` | FR-22; Story 5.5 |

**Nhãn suy ra** (chữ ở Voice and Tone, Mobile).

- **quá hạn**: Chờ nhận, Đang xử lý, Bị trả lại đã qua Hạn chót; backend suy lúc đọc (FR-40; Story 7.1, 11.2). Chờ nghiệm thu và Tạm dừng không tính. Thông báo quá hạn chỉ tới Cán bộ phụ trách; Người nhận chỉ thấy nhãn (Story 11.2).
- **sắp quá hạn**: Chờ nhận, Đang xử lý, Bị trả lại còn dưới 24 giờ tới Hạn chót; app tính từ Hạn chót, chỉ để nhìn, không có chip lọc (memlog 23/11).
- **chưa đọc**: Chờ nhận chưa có Mốc đã đọc; chỉ trên dòng của Người nhận (`mobile-task-row`).
- **Minh chứng chờ gửi**: Nhiệm vụ có bản nháp Minh chứng trên máy (Story 8.2). Nhãn thời hạn vẫn hiện cạnh nhãn này.
- **Báo cáo nguy hại chờ gửi**: Nhiệm vụ có bản nháp báo nguy hại trên máy (memlog 23/11).

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Hết phiên hoặc tài khoản bị khóa (401) | Về Mobile-1 với `mobile.err.session`; bản nháp, phiên chụp và hàng đợi giữ trên máy, gắn với tài khoản. Đăng nhập lại đúng tài khoản thì mở lại đúng màn đang dở (Nhiệm vụ đang xem, phiên chụp, chữ đang gõ) `[ASSUMPTION]` (Sổ giả định A38); tài khoản khác thì không thấy, không gửi nháp của tài khoản trước. Lệnh vừa nhận 401 không tự gửi lại, trừ hàng đợi (Story 1.6) |
| Mọi màn | App cũ (426 `APP_VERSION_TOO_OLD`) | Mobile-13 (`mobile-update-blocker`); phiên chụp đang dở giữ trên máy |
| Mọi màn | Mất mạng khi thao tác | Nhận, Từ chối, ghi đã báo Công ty môi trường, đổi mật khẩu, lưu họ tên, đăng xuất: `mobile.err.offline-action` ngay chỗ vừa bấm, chữ đã gõ giữ, không xếp hàng (C-5). Nộp Minh chứng: hàng đợi (Interaction Primitives, Hàng đợi Minh chứng chờ gửi). Báo nguy hại: dải đỏ hiện ngay, giữ nháp (MB2; Interaction Primitives, Báo chất thải nguy hại) |
| Mọi màn | Mở app lúc không có sóng | Bản đọc trên máy (Quy tắc chung) |
| Mọi màn | 409 `INVALID_STATE`: Cán bộ phường hay hệ thống vừa đổi Nhiệm vụ | `mobile.err.invalid-state` ở chỗ vừa bấm; Mobile-6 tải lại trạng thái mới; chữ và ảnh đã có giữ (Story 7.5, 8.1, 12.9). Tải lại ra Tạm dừng thì hiện dải đỏ thay câu này |
| Mọi màn | Nhiệm vụ của màn đang mở (Mobile-7 đến Mobile-10) sang Tạm dừng | Interaction Primitives, Báo chất thải nguy hại |
| Mọi màn | 404: Nhiệm vụ ngoài phạm vi (giao lại cho người khác, phối hợp ngoài hệ thống) | `mobile.err.not-found` thay thân màn, nút quay lại về danh sách; câu không cho biết Nhiệm vụ có tồn tại hay không |
| Mọi màn | 413, 429 (ảnh quá lớn, vượt hạn mức ảnh hoặc tần suất; AD-14 quy tắc 3) | Lệnh qua hàng đợi: bảng Kết quả gửi (Interaction Primitives, Hàng đợi Minh chứng chờ gửi). Lệnh khác: `message` của backend ngay chỗ vừa bấm; ảnh giữ |
| Mọi màn | Bộ nhớ máy đầy khi chụp hay lưu nháp | Lỗi chặn `mobile.err.storage`, ở lại màn, ảnh đã có giữ; `mobile.msg.queued` chỉ hiện sau khi ghi tệp xong |
| Mobile-1 | Sai mật khẩu, bị khóa, sai nền tảng, đang gửi | Theo `mobile-login` |
| Mobile-2 | Bắt buộc (cờ phải đổi mật khẩu) | Không có nút quay lại, không thanh tab; Back không rời màn, hiện `mobile.err.password-required` (Story 1.6) |
| Mobile-2 | App tắt giữa chừng khi bắt buộc đổi | Mở lại thì đọc cờ từ `GET /me`, về Mobile-2 |
| Mobile-2 | Lỗi theo trường; xong | Theo `mobile-login` |
| Mobile-3 | Android dưới 13; quyền đã có | Không hiện; đi thẳng Cần xử lý |
| Mobile-3 | Cho phép; từ chối; Để sau | Vào Cần xử lý; từ chối hoặc Để sau thì Cần xử lý có dải nhắc `mobile.notif.off` và Thông báo có khối mời |
| Cần xử lý | Rỗng (gồm lần đầu dùng) | `web.empty.tasks`; không hình minh họa |
| Cần xử lý | Có Nhiệm vụ Tạm dừng hoặc báo cáo nguy hại chờ gửi | Dòng đứng đầu, có `web.hazard.onhold`. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) khung A |
| Cần xử lý | Có nháp kẹt | Dòng ở lại, nhãn `mobile.label.pending` cùng chip Đã thu hồi hoặc Tạm dừng, tới khi nháp được bỏ |
| Cần xử lý | Quyền thông báo hoặc kênh An toàn tắt, bị hạ mức | Dải nhắc `mobile.notif.off` trên dòng đầu (`mobile-permission-explainer`, biến thể khối); không chặn thao tác. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) khung B |
| Cần xử lý | Mất sóng | Bản đọc trên máy, dòng `mobile.offline.stale` thay `mobile.list.updated`. Hình: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html) khung B |
| Cần xử lý | Vừa gửi Minh chứng, vừa từ chối | Dòng rời tab ở lần tải kế tiếp (khi quay về từ Mobile-6) |
| Tất cả Nhiệm vụ | Rỗng | `web.empty.tasks` |
| Tất cả Nhiệm vụ | Lọc rỗng | `mobile.empty.filter`; chip vẫn bấm được để tắt |
| Chi tiết Nhiệm vụ | Theo trạng thái Nhiệm vụ | Bảng Vòng đời Nhiệm vụ trên app |
| Chi tiết Nhiệm vụ | Lĩnh vực thí điểm: gọi Công ty môi trường, hỏi "Đã báo được chưa?", ghi đã báo | Theo `mobile-detail-section` và `mobile-notice-sheet` |
| Chi tiết Nhiệm vụ | Không chấp nhận lý do từ chối | Đang xử lý, cùng Hạn chót; `mobile.detail.decline-kept` ở khối lý do `[ASSUMPTION]` (Sổ giả định A33; MB16) |
| Chi tiết Nhiệm vụ | Một ảnh lỗi; bản đồ lỗi | Theo `mobile-detail-section` |
| Chi tiết Nhiệm vụ | Mở khi mất mạng | Bản đọc trên máy kèm `mobile.offline.stale`; không có bản đọc thì `mobile.err.detail` + Thử lại; Mốc đã đọc có được ghi bù khi có mạng hay không: MB14. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung B |
| Chi tiết Nhiệm vụ | Có bản nháp chờ gửi (Minh chứng, báo nguy hại); kẹt | `mobile-pending-evidence`. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung B |
| Từ chối | Trống, có chữ, mất mạng, 409 | Theo `mobile-decline-sheet` |
| Chụp ảnh | Đang lấy vị trí, đã có, chưa có, gần đúng, định vị tắt, máy ảnh lỗi | Theo `mobile-camera`. Hình: [`mobile-camera.html`](mockups/mobile-camera.html) |
| Nộp Minh chứng | Chưa có ảnh, ảnh lỗi, đang gửi, mất mạng, 409 | Theo `mobile-evidence-review`. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html) khung A |
| Nộp Minh chứng | Người đi cùng: chưa chọn, danh sách lỗi, Đơn vị không còn ai, 400 vì Người đi cùng | Theo `mobile-companion-picker` |
| Báo chất thải nguy hại | Thiếu ghi chú, không có vị trí, mất mạng, 409 | Theo `mobile-evidence-review`. Nhiệm vụ đã ở Chờ nghiệm thu, Tạm dừng hay đã đóng thì backend trả 409 (Story 12.9): Chờ nghiệm thu thì `mobile.hazard.safety` (MB26), Tạm dừng thì dải đỏ và nháp kẹt (MB28) |
| Thông báo | Rỗng | `notif.empty` |
| Thông báo | Quyền thông báo đang tắt | Khối mời đầu danh sách (`mobile-permission-explainer`, biến thể khối): chưa từng hỏi thì `mobile.perm.notif` + `btn.continue`; bị từ chối vĩnh viễn thì `mobile.perm.denied` + `mobile.btn.open-settings` `[ASSUMPTION]` (Sổ giả định A40) |
| Thông báo | Loại app chưa biết | Hiện tiêu đề và nội dung backend dựng; chạm mở Nhiệm vụ liên quan (Story 9.6) |
| Thông báo | Thông báo của Nhiệm vụ đã ngoài phạm vi | Chạm mở Mobile-6 với `mobile.err.not-found` |
| Thông báo | `TASK_ON_HOLD_COMPANION` (mình là Người đi cùng) | Chạm dòng mở sheet nội dung, không mở Mobile-6 (Interaction Primitives, Thông báo đẩy; Story 12.9) |
| Hồ sơ | Bình thường | `mobile.profile.fields`, các trường chỉ đọc trừ họ tên (Story 1.7; số điện thoại: MB19); dòng `mobile.help.admin` cuối màn |
| Hồ sơ | Sửa họ tên (`PATCH /me`) | Chạm dòng Họ tên: dòng thành `text-input` (gợi ý tự điền họ tên) kèm nút chính `mobile.btn.save-name` và nút phụ `web.btn.cancel` ngay dưới; tiêu điểm vào ô. Lưu xong: dòng về chữ thường với tên mới (thay đổi nhìn thấy, không `snackbar`). Hủy hay Back: bỏ chữ vừa gõ |
| Hồ sơ | Lưu họ tên lỗi | Lỗi theo trường dưới ô (câu của backend) hoặc `inline-message` + Thử lại; ô giữ chữ |
| Hồ sơ | Vừa đổi mật khẩu | `inline-message` thông tin `mobile.msg.password` ở đầu màn |
| Hồ sơ | Đăng xuất khi còn bản nháp (Minh chứng, báo nguy hại) hoặc phiên chụp | `modal` `mobile.modal.logout-draft`, đếm nháp theo loại; Ở lại là nút chính `[ASSUMPTION]` (Sổ giả định A29) |
| Hồ sơ | Đăng xuất khi mất mạng | `mobile.err.offline-action`, ở lại; vì backend phải xóa token thông báo thì máy cũ mới thôi nhận thông báo đẩy `[ASSUMPTION]` (Sổ giả định A44) |
| Cần cập nhật app | Một trạng thái | Theo `mobile-update-blocker` |
| Máy ảnh và vị trí | Lần đầu, bị từ chối một lần, bị từ chối vĩnh viễn, vị trí gần đúng | Theo `mobile-permission-explainer` |

## Interaction Primitives

**Wizard gửi 4 bước: B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi.**

- Mỗi bước một màn, thanh tiến độ ở đầu, nút Tiếp trong `wizard-footer`. Thứ tự Loại phản ánh trước ảnh để lưu ý an toàn hiện trước khi chụp.
- Tiếp chỉ mở khi bước hợp lệ: B1 có Loại phản ánh; B2 có ít nhất 1 ảnh tải xong; B3 có ghim trong phường (hoặc tọa độ GPS, EXIF khi bản đồ lỗi), hoặc có chữ trong ô nhập vị trí. Chạm Tiếp khi khóa thì Người dân nghe lý do và tiêu điểm chuyển tới phần còn thiếu. Không tự sang bước khi chọn xong.
- Quay lại bằng nút trên thanh đầu trang, nút Back của Android hoặc vuốt quay lại; dữ liệu các bước giữ nguyên.
- B4: chạm một dòng xem lại về đúng bước đó; đi tiếp lại qua các bước sau, dữ liệu không mất.
- Gửi: một chạm. `Idempotency-Key` tạo cho lần gửi đó và dùng lại cho mọi lần gửi lại của cùng phản ánh (Story 2.5, 2.8). Màn xác nhận hiện trong 5 giây ở 95% lần gửi, không chờ AI (NFR-1).
- Thoát luồng giữa chừng (chưa chạm Gửi) thì hỏi xác nhận bỏ nội dung bằng `modal`.

**Luồng gửi khi mất mạng (bản nháp).**

- **Chỉ luồng gửi có bản nháp.** Các màn khác cần mạng; mất mạng thì hiện trạng thái lỗi kèm Thử lại (NFR-10; AD-19).
- **Khi nào tạo:** lệnh gửi thất bại vì mất mạng hoặc không nhận được phản hồi (Story 2.8), hoặc Người dân không đồng ý xử lý dữ liệu ở bước gửi (quyết định 65; Story 2.1). Không tạo, không tự lưu bản nháp khi Người dân thoát luồng giữa chừng `[ASSUMPTION]` (Open Questions 12).
- **Giữ gì:** Loại phản ánh, mô tả, vị trí và nguồn, `uploadId` của ảnh đã tải lên, `Idempotency-Key`; lưu trong `nativeStorage`. Ảnh chưa tải lên phải chọn lại: đây là phương án dự phòng của S8 (spike bản nháp sống qua khởi động lại), vì S8 **chưa chạy trên điện thoại** (`ARCHITECTURE-SPINE.md` S8).
- **Thời hạn bản nháp:** tối đa 24 giờ (chốt 24/12/2026, quyết định 65). Quá hạn thì bản nháp bị xóa khỏi máy khi mở Mini App (Story 2.8). Có báo cho Người dân biết nháp đã hết hạn không: chưa chốt (Open Questions 12).
- **Thời hạn ảnh đã tải:** ảnh chưa gắn bị dọn sau một thời hạn trong setting, không ngắn hơn thời gian client giữ bản nháp; dùng `uploadId` đã bị dọn trả `UPLOAD_EXPIRED` (AD-14 quy tắc 2; cách hiện ở State Patterns, B4). Mini App chưa biết thời hạn này nên chưa hiện "Ảnh còn giữ đến HH:mm" (Open Questions 12).
- **Vào lại:** dòng bản nháp ở Trang chủ → B4 với dữ liệu nháp; thiếu ảnh thì về B2.
- **Gửi lại:** chỉ khi Người dân chạm; không tự gửi nền. Tải ảnh còn thiếu trước, rồi gửi lệnh với cùng `Idempotency-Key`. Thành công thì xóa bản nháp và mở Xác nhận đã nhận.
- **Xóa bản nháp:** trên B4 của bản nháp có liên kết Xóa bản nháp, hỏi xác nhận bằng `modal.delete-draft`; xóa khỏi máy (Story 2.8).
- **Số bản nháp:** một `[ASSUMPTION]` (wireframe chỉ vẽ một).
- **Trả lời Yêu cầu bổ sung** không dùng hàng đợi bản nháp: mất mạng thì giữ chữ trên màn và Thử lại với cùng khóa; đóng Mini App là mất (Story 5.7).

**Đặt và dời ghim (B3).**

- Thứ tự nguồn: GPS (`getLocation`) → EXIF của ảnh đầu tiên có tọa độ (chỉ ảnh chọn từ album) → ghim tay hoặc nhập vị trí (FR-7; S10, spike EXIF). EXIF chỉ có với ảnh chọn từ album có vị trí; ảnh chụp ngay và PNG không có, nên nhánh EXIF hiếm khi có dữ liệu với ảnh chụp tại chỗ; GPS và ghim là đường chính (`ARCHITECTURE-SPINE.md` S10). Nhãn nguồn cho Người dân: `b3.source`.
- Ghim luôn hiện khi đã có vị trí. Bốn cách đặt hoặc dời ghim: chạm một điểm trên bản đồ; nút Đặt ghim ở giữa bản đồ (khi chưa có ghim); nhóm Dịch ghim lên, xuống, trái, phải, mỗi lần 10 m `[ASSUMPTION]`; kéo ghim (không bắt buộc). Không cách nào bắt buộc cử chỉ kéo hay chụm. Dời ghim thì nguồn thành chấm trên bản đồ (`PIN`). Nhãn đọc nhóm Dịch ghim: `sr.pin-nudge`.
- Nút + và − đổi mức phóng (nhãn đọc `sr.zoom`); chụm hai ngón vẫn dùng được. Bản đồ đi theo ghim khi Dịch ghim tới mép.
- Bản đồ giới hạn trong khung phường; ranh giới phường (hợp ba Khu vực Hòa Xuân, Hòa Châu, Hòa Phước) vẽ trên bản đồ. Kiểm trên máy khi đặt hoặc dời ghim và khi chạm Tiếp; backend phán quyết cuối.
- Sau mỗi lần đặt hoặc dời ghim, vùng live đọc `b3.pin-result` kèm dòng nguồn; sai số chỉ đọc khi nguồn có trả.
- Không hiện địa chỉ ở bước này; Mini App không gọi API đổi tọa độ ra địa chỉ, cũng không đổi chữ đã nhập ra tọa độ (Story 2.3).
- Vùng chạm của ghim từ 44px. Nút Dùng vị trí hiện tại lấy lại GPS sau khi đã dời ghim `[ASSUMPTION]`.

**Nhập vị trí (B3).** Chốt 24/12/2026 (quyết định 64; Story 2.3, 2.4).

- Ô `b3.text-label` nằm dưới các nút điều khiển ghim. Ô mở khi không có GPS và không ảnh nào có tọa độ; đã có GPS hoặc EXIF thì ô khóa (`aria-disabled`), Người dân chỉ dời ghim.
- Chữ đã nhập gửi cùng lệnh gửi, nguồn `TEXT`. Backend đổi ra tọa độ và kiểm ranh giới khi nhận lệnh, nên kết quả chỉ biết sau khi chạm Gửi.
- Đặt ghim sau khi đã nhập chữ thì ghim được dùng, nguồn `PIN`, chữ không gửi `[ASSUMPTION]`.
- Đây cũng là đường không cần bản đồ cho người dùng trình đọc màn hình hoặc run tay (Open Questions 9).
- Hình B3 trên Figma (F09, F09-320) chưa có ô này.

**Xin quyền Zalo.** Zalo "sẽ từ chối xét duyệt cho những Mini App có luồng xin cấp quyền chưa rõ ràng" (`addendum.md`; `chot-2026-10-29.md` mục 2.2). Vì vậy mỗi lần gọi quyền của Zalo, màn phải hiện lời giải thích **trước** khi hộp hỏi quyền của Zalo mở, và chỉ mở hộp đó khi Người dân chạm nút. Quyền `getPhoneNumber`, `getLocation` cho Người dân thật **chờ Zalo xét duyệt** (`ARCHITECTURE-SPINE.md` M14); token số điện thoại hết hạn sau 2 phút (`.working/source-digest.md` 6.1).

| Quyền | Hiện ở | Lời giải thích | Nếu từ chối |
| --- | --- | --- | --- |
| Số điện thoại (`getPhoneNumber`) | 2a; Hồ sơ khi đổi số | `reg.2a.title`, `reg.2a.body`; nút Chia sẻ số điện thoại qua Zalo. Mục đích theo FR-1 và FR-8. | Ở lại 2a với `err.phone-denied`, nút chính đổi Thử lại. Không gửi được phản ánh. |
| Ảnh và máy ảnh (`chooseImage`) | B2, dòng ngay trên lưới ảnh | `perm.photo`. Ô Thêm ảnh là nút mở hộp hỏi quyền. | `inline-message` lỗi `err.photo-perm` dưới lưới, nút Thử lại gọi lại `chooseImage`; Tiếp khóa. Cách mở lại quyền đã từ chối trong Zalo chưa kiểm (Open Questions 13). |
| Vị trí (`getLocation`) | B3 Vị trí | Dòng trên bản đồ `perm.location`; nút Dùng vị trí hiện tại. Lần đầu chỉ gọi `getLocation` khi chạm nút; khi quyền đã được cho, tự lấy lúc mở bước. Lệch Story 2.7 (gọi khi mở bước) `[ASSUMPTION]` (Open Questions 17). | Không báo lỗi. Dùng vị trí trong ảnh nếu có; không thì `b3.empty` kèm nút Đặt ghim ở giữa bản đồ, nhóm Dịch ghim và ô nhập vị trí. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |

**Khác.**

- Chạm để làm. Không nhấn giữ, không vuốt để thao tác; chỗ nào có vuốt (xem ảnh) thì có nút thay thế.
- Danh sách tải lại khi mở màn và khi quay lại màn. Kéo xuống để tải lại ở Trang chủ, Phản ánh của tôi, Thông báo `[ASSUMPTION]`.
- Hộp thoại xác nhận (`modal`) chỉ dùng để bỏ phản ánh đang soạn và xóa bản nháp. Bỏ một ảnh không hỏi, có Hoàn tác qua `snackbar`.
- Không làm: thông báo đẩy, băng chuyền ảnh ở Trang chủ, tự chuyển bước, chồng hai hộp thoại, chuyển động trang trí.

### Web

Mục này giữ luồng qua nhiều màn và hệ quả của thao tác (trạng thái mới, ai được báo).

**Duyệt Hàng chờ (Admin, `web-split-view`).** Thứ tự dòng: Information Architecture, Web-4; chọn dòng và bàn phím: `web-split-view`. Khung phải mở sẵn Phản ánh đại diện, các Phản ánh khác gập lại; mở một Phản ánh thì backend ghi lượt xem để đo SM-1 (FR-38; Story 4.2). Làm các bước của `web-action-panel` từ trên xuống; Nhóm rời Hàng chờ thì Nhóm kế được chọn ngay, không rời trang.

**Tiếp nhận và chuyển (Admin, một thao tác; FR-16, FR-18; Story 4.3).** Nút chính Tiếp nhận và chuyển… ở bước cuối mở `web.modal.receive` (hộp chọn Cán bộ phường: `web-modal`). Xong: Nhóm sang Đã tiếp nhận và rời Hàng chờ; huy hiệu Hàng chờ giảm một; `message` `web.msg.received`, đọc chung một câu với `web.sr.queue-left`. Người được chọn có thông báo "có Nhóm mới"; mỗi Người gửi nhận một thông báo Đã tiếp nhận. Khóa khi còn Đề xuất gom chờ duyệt hoặc khi mọi ảnh của Nhóm bị loại (State Patterns, Hàng chờ; Story 4.9; W9; FR-15).

**Giao Nhiệm vụ một lần (Cán bộ phụ trách, `web-routing-table`; FR-19, FR-23, FR-24, FR-58, FR-59).** Thứ tự trong khung: Xác minh hiện trường (tùy chọn) → Mức cuối (bắt buộc trước khi giao) → Phân luồng và giao; quy tắc của bảng và Hạn chót mặc định ở `web-routing-table` (Story 6.2). Một nút "Giao N Nhiệm vụ" tạo mọi Nhiệm vụ. Nhóm giữ trạng thái và Người gửi không được báo (Story 6.1); mỗi Người nhận có thông báo "có Nhiệm vụ mới".

**Nghiệm thu (`web-compare`; FR-30; Story 8.3–8.5, 8.7).** Lối vào, lật ảnh, Kiểm tra hiện trường, Duyệt và dòng hệ quả: `web-compare`. Trả lại… mở hộp có ô lý do bắt buộc; lý do tới Người nhận. Nhóm sang Đã xử lý xong khi đủ điều kiện (Story 8.6); hệ thống gửi thông báo kết quả cho mọi Người gửi, `web.msg.completed` nêu số Người gửi đã được báo.

**Thao tác trên dòng Nhiệm vụ** (nút theo trạng thái: State Patterns, Nút trên dòng Nhiệm vụ).

| Thao tác | Hộp | Nội dung hộp | Kết quả | Ai được báo | Nguồn |
| --- | --- | --- | --- | --- | --- |
| Thu hồi… (Đã giao, Đã nhận, Bị trả lại) | `web.modal.cancel` | Lý do bắt buộc; nút hành động là nút phá hủy | Dòng sang Đã thu hồi; nút Giao lại… hiện trên dòng và nhận tiêu điểm `[ASSUMPTION]` | Người nhận cũ, kèm lý do. Người gửi không, vì trạng thái Nhóm không đổi (UJ-7) | FR-22, FR-25, FR-43; Story 5.5, 6.3, 6.5 |
| Giao lại… | `web.modal.reassign` | Cùng Đơn vị; Người nhận (kèm số Nhiệm vụ đang mở); Hạn chót điền sẵn như khi giao | Nhiệm vụ mới; Nhiệm vụ cũ giữ Đã thu hồi cùng lịch sử của nó | — | như trên |
| Đổi Hạn chót… | `web.modal.deadline` | Hạn chót mới ở tương lai | Nhiệm vụ thôi quá hạn | Người nhận | như trên |
| Xét lý do từ chối… (từ Cần xử lý hoặc dòng Nhiệm vụ) | `web.modal.decline` | Đơn vị, Người nhận, Hạn chót, lý do và thời điểm từ chối | Chấp nhận lý do (nút chính `[ASSUMPTION]`): Nhiệm vụ đóng ở trạng thái Người nhận từ chối; hộp đổi sang bước Giao lại với Đơn vị đó, không mở hộp thứ hai. Không chấp nhận lý do: Nhiệm vụ về Đã nhận, Người nhận làm tiếp; Nhóm nguy hại thì nút này khóa (Story 12.14). Xét xong thì mục rời khối "Chờ xét và quá hạn" | Người nhận, kết quả xét | FR-28; Story 7.7 |
| Ghi đã báo… (sau khi gọi điện, gặp trực tiếp hoặc gửi văn bản) | `web.modal.ext-notified` | Thời điểm báo (điền sẵn thời điểm mở hộp `[ASSUMPTION]`, không ở tương lai), kênh, ghi chú | Nhiệm vụ sang Đã nhận; Nhóm ở Đã tiếp nhận thì sang Đang xử lý | — | FR-59; Story 12.4 |
| Ghi kết quả… (Đơn vị báo lại) | `web.modal.ext-result` | Ghi chú bắt buộc, ảnh tùy chọn | Nhiệm vụ sang Đã duyệt | — | FR-59; Story 12.4 |

Phối hợp ngoài hệ thống: dòng Công an phường (mặc định ở chế độ phối hợp ngoài hệ thống) trong `web-routing-table` không có Người nhận, không làm chủ trì, có Hạn chót. Quá Hạn chót mà chưa ghi kết quả thì mục vào khối "Chờ xét và quá hạn" của Cần xử lý (Story 12.5).

**Chất thải nguy hại** (nơi duy nhất ghi luồng này; FR-51 đến FR-53, FR-55; Story 12.11–12.19).

- Cờ Chờ xác nhận: dải Cảnh báo đỏ bật cho Admin và Cán bộ phụ trách; Nhóm ở Submitted đứng đầu Hàng chờ; giao việc trong hệ thống khóa; Nhiệm vụ đang mở sang Tạm dừng.
- Xác nhận. Admin (Nhóm ở Submitted) chọn Cán bộ phụ trách ngay trong hộp `web.modal.confirm-hazard-admin`; Nhóm được tiếp nhận rồi sang Đang xử lý trong một thao tác. Cán bộ phụ trách (Nhóm đã chuyển) xác nhận trong hộp ngắn `web.modal.confirm-hazard`. Nhiệm vụ Tạm dừng sang Đã thu hồi với lý do "Phát hiện chất thải nguy hại"; Người gửi nhận lời khuyên an toàn. Dải tắt ngay, vì web truy vấn lại ngay sau lệnh.
- Gỡ. Ai gỡ được theo PRD §4.1: Cờ Chờ xác nhận do Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách; Cờ Đã xác nhận chỉ do Cán bộ phụ trách. Gỡ Cờ… mở biểu mẫu trong bước Cờ nguy hại: lý do bắt buộc; ảnh có sẵn của Phản ánh (gỡ tại bàn, khi mọi nguồn là AI Module hoặc gộp nhóm) hoặc ảnh mới chụp tại hiện trường (khi có nguồn khác, và luôn với Cờ Đã xác nhận); Hạn chót mới cho Nhiệm vụ Tạm dừng đã qua Hạn chót (Story 12.17, 12.18).
- Phường phối hợp thu gom ngoài hệ thống; WRMS không có bước nào cho việc này (UJ-9).
- Kết thúc xử lý nguy hại (Cán bộ phụ trách, thường trên điện thoại): bước đầu của khung khi Cờ Đã xác nhận. Chụp ít nhất một ảnh, chọn kết luận (không chọn sẵn), ghi chú nếu cần; nút ghi đổi nhãn theo kết luận ("Ghi Kết thúc: hiện trường sạch", `web.btn.hazard-close`), dòng hệ quả `web.hazard.consequence` ngay trên nút. Thiếu ảnh, ảnh chưa có vị trí, chưa chọn kết luận: `web.err.need-photo`, `web.err.photo-no-location`, `web.err.need-conclusion` theo Lỗi biểu mẫu. "hiện trường sạch": Nhóm sang Đã xử lý xong khi không còn Nhiệm vụ đang mở. "còn chất thải thông thường": Cờ sang Đã xử lý, giao việc mở lại, Nhóm vẫn Đang xử lý.
- Gắn Cờ nguy hại… mở hộp `web.modal.raise-hazard` có ô lý do; Admin trên Nhóm ở Submitted chọn thêm Cán bộ phụ trách. Nút chỉ hiện khi Nhóm chưa là Nhóm nguy hại (Story 12.16).

**Cảnh báo đỏ và thông báo:** `web-alert-band` (truy vấn định kỳ, không kênh đẩy; W2) và `web-notification-popover`. Bấm một thông báo thì nó được đánh dấu đã đọc, nhưng mục tương ứng vẫn ở Cần xử lý tới khi việc được làm (State Patterns, Cần xử lý).

**Bàn phím** (HIG; cùng hành vi ở mọi màn Web).

| Phím | Việc |
| --- | --- |
| Tab / Shift+Tab | Theo thứ tự DOM: dải Cảnh báo đỏ → liên kết bỏ qua → thanh đầu trang → Sider → nội dung → `web-action-panel`; không dùng `tabindex` dương (memlog 27/11, thứ tự landmark header → nav → main) |
| Enter | Kích hoạt nút hay liên kết đang có tiêu điểm; mở dòng đang có tiêu điểm; gửi `web-modal` theo quy tắc `<form>` ở `web-modal`. Không có Enter cấp màn ở đâu, kể cả `web-compare` |
| Esc | Đóng `web-modal` (trừ `web.modal.session`), Popover, Drawer, xem ảnh toàn màn; ở `web-compare` về Chi tiết Nhóm |
| ↑ / ↓ | Di chuyển tiêu điểm giữa các dòng ở `web-split-view` và Popover (không tự chọn); đổi Đơn vị chủ trì giữa các radio gốc cùng `name` |
| ← / → | Lật ảnh ở `web-compare` |
| Space | Bật, tắt chip lọc và ô chọn dòng; chọn Nhóm ở `web-split-view` (như Enter) |

Không đè phím tắt của trình duyệt và hệ điều hành; không có phím tắt một chữ cái ở v1 `[ASSUMPTION]`.

**Phản hồi sau thao tác** (nơi duy nhất ghi quy tắc này).

- Lệnh ghi thành công: `message` ngay dưới dải và thanh đầu trang, hiện ít nhất 5 giây `[ASSUMPTION]` (Ant Design mặc định 3 giây), dừng đếm khi rê chuột hoặc có tiêu điểm; câu được đọc một lần qua vùng `role="status"` gốc; **luôn kèm thay đổi nhìn thấy trong trang** (chip đổi, dòng rời danh sách, bước thu thành dòng kết quả), để không ai phải kịp đọc thông báo ngắn. Câu mang số liệu chỉ có ở đó (`web.msg.completed`, `web.msg.approved`, `web.msg.hazard-closed`) cũng in thành `inline-message` thông tin ngay dưới `web-page-header`, mất khi rời màn.
- Mỗi thao tác đọc đúng một câu: lệnh làm Nhóm rời Hàng chờ đọc `web.sr.queue-left` (đã gồm câu thành công), không đọc riêng `message`. Lệnh dẫn sang màn khác (Duyệt, Trả lại) thì câu được đọc sau khi tiêu điểm tới `h1` của màn mới, trễ khoảng 500 ms `[ASSUMPTION]`.
- Lỗi: State Patterns, Quy tắc chung.
- Lệnh đổi trạng thái không cập nhật trước: giao diện đổi khi backend trả thành công `[ASSUMPTION]`.
- Hỏi lại bằng `web-modal` khi việc không hoàn tác được (Từ chối Phản ánh, Đóng Ngoài thẩm quyền) hoặc cần nhập thêm (lý do, người, Hạn chót). Giao Nhiệm vụ, Duyệt, lưu Mức cuối không hỏi lại `[ASSUMPTION]` (HIG); giao sai sửa được bằng thu hồi. Ngoại lệ: Duyệt làm Nhóm xong và Kết thúc xử lý nguy hại không hoàn tác được nhưng không mở hộp; dòng hệ quả ngay trên nút (`web.compare.consequence`, `web.hazard.consequence`) và nhãn nút nêu đúng việc thay cho hộp (WCAG 3.3.4) `[ASSUMPTION]`.

**Nháp** (nơi duy nhất ghi quy tắc này). Chữ đang gõ trong `web-modal` và trong các bước của `web-action-panel` (kết luận, ghi chú, `uploadId` đã tải) lưu vào `sessionStorage` theo Nhóm; bước có chụp ảnh lưu trước khi mở máy ảnh, vì trình duyệt điện thoại có thể đóng tab nền để lấy bộ nhớ khi mở máy ảnh. Tab bị tải lại thì khôi phục khi `uploadId` còn hạn, hết hạn thì báo chụp lại ảnh đó; lệnh thành công thì xóa `[ASSUMPTION]`.

**Chụp ảnh trên điện thoại** (Cán bộ phường; NFR-7; Story 5.4, 8.7, 12.17–12.19).

- Nút Chụp ảnh (`web.btn.capture`) là `<input type="file" accept="image/*" capture>` gắn với một `label` hay `button` thật nhận được bàn phím; ô `input` chỉ ẩn khỏi mắt (lớp `visually-hidden`), không `display: none`. Trình duyệt điện thoại mở máy ảnh; web gửi nguồn ảnh `WEB_CAPTURE` (Story 0.12). Vị trí lấy từ Geolocation của trình duyệt; thời điểm là lúc tải lên (`.working/source-digest.md` 6.3; W10).
- Dòng giải thích `web.perm.capture` đứng ngay trên nút; trình duyệt tự hỏi quyền máy ảnh và vị trí ở lần đầu.
- Mỗi ảnh nén về tối đa 2 MB rồi tải lên riêng, như `photo-tile` (AD-14); lỗi một ảnh không chặn ảnh khác. Máy ảnh bị chặn, vị trí hết giờ, mất mạng khi gửi: State Patterns, Ảnh chụp trên điện thoại.
- Gỡ Cờ (khi bắt buộc ảnh mới) và Kết thúc xử lý nguy hại cần ảnh có vị trí; Kiểm tra hiện trường lưu vị trí khi trình duyệt cho và không chặn khi thiếu (Story 8.7).
- Trên máy tính, `capture` bị bỏ qua và trình duyệt mở hộp chọn file. Chưa chốt (W10): web gắn nguồn nào cho ảnh đó, và hai bước đòi ảnh chụp trực tiếp có nhận ảnh đó không. Mức chống ảnh cũ của web thấp hơn app mobile (NFR-7; `.working/source-digest.md` M-10).

### Mobile

Mục này giữ luồng qua nhiều màn của app và hệ quả của thao tác (trạng thái mới, ai được báo).

**Thông báo đẩy** (FR-33; AD-10; Story 9.6, 9.7; nơi duy nhất ghi quy tắc này).

| Loại | Khi nào | Tới | Kênh Android |
| --- | --- | --- | --- |
| `TASK_ASSIGNED` | Được giao hoặc giao lại | Người nhận | Nhiệm vụ |
| `TASK_UNREAD_REMINDER` | Chờ nhận, chưa có Mốc đã đọc quá Hạn đọc 4 giờ theo đồng hồ (W6) | Người nhận, một lần | Nhiệm vụ |
| `TASK_DUE_SOON` | 24 giờ trước Hạn chót (setting), ở Chờ nhận, Đang xử lý, Bị trả lại | Người nhận, một lần mỗi Hạn chót | Nhiệm vụ |
| `TASK_DECLINE_REVIEWED` | Lý do từ chối được xét | Người nhận | Nhiệm vụ |
| `TASK_RETURNED` | Minh chứng bị trả lại | Người nhận | Nhiệm vụ |
| `TASK_DEADLINE_CHANGED` | Hạn chót đổi | Người nhận | Nhiệm vụ |
| `TASK_CANCELLED` | Thu hồi vì lý do ngoài chất thải nguy hại | Người nhận | Nhiệm vụ |
| `TASK_CANCELLED` | Thu hồi vì chất thải nguy hại (Cờ được xác nhận) | Người nhận | An toàn — chất thải nguy hại (mức cao); backend phân kênh theo lý do (memlog 23/11; MB25) |
| `TASK_ON_HOLD` | Nhóm có Cờ nguy hại Chờ xác nhận | Người nhận của mọi Nhiệm vụ bị tạm dừng, kể cả người vừa báo | An toàn — chất thải nguy hại (mức cao) |
| `TASK_ON_HOLD_COMPANION` | Như `TASK_ON_HOLD` | Mỗi Người đi cùng của lần nộp Minh chứng gần nhất của Nhiệm vụ bị tạm dừng (FR-24; Story 8.8, 12.9) | An toàn — chất thải nguy hại (mức cao) |
| `TASK_RESUMED` | Cờ bị gỡ, Nhiệm vụ trở lại | Người nhận | MB6 |

- Tiêu đề cố định theo loại do backend đặt; tiêu đề của `TASK_ON_HOLD` và `TASK_ON_HOLD_COMPANION` là `mobile.hazard.leave` (Story 9.7, 12.9), tiêu đề của `TASK_CANCELLED` vì chất thải nguy hại có "rời hiện trường" (memlog 23/11; MB25). Nhiệm vụ thuộc Lĩnh vực thí điểm và cấu hình có số: nội dung `TASK_ON_HOLD` có câu `mobile.hazard.call-stop` kèm số Công ty môi trường (Story 9.15). Hai kênh: Foundation, Thông báo.
- Bấm thông báo khi app đã tắt, đang chạy nền hay đang mở: app mở Mobile-6 của Nhiệm vụ đó, chồng lên ngăn xếp đang mở; app vừa mở từ thông báo thì chồng lên Cần xử lý; quay lại về màn bên dưới `[ASSUMPTION]` (Sổ giả định A29). Chưa có phiên: Mobile-1, đăng nhập xong mở đúng Nhiệm vụ (Story 9.7). Thông báo đó được đánh dấu đã đọc `[ASSUMPTION]` (Sổ giả định A44); Mốc đã đọc chỉ được ghi khi Mobile-6 mở, không phải khi thông báo tới máy (Story 7.4).
  - `TASK_ON_HOLD_COMPANION` không mở Mobile-6, vì Người đi cùng nhận 404 với Nhiệm vụ đó (Story 8.8, 12.9). App mở Mobile-11 rồi mở sheet nội dung của thông báo: sheet từ đáy chỉ đọc, có tiêu đề, nội dung backend dựng (câu an toàn, tên Người nhận, số Công ty môi trường khi có; AD-10 quy tắc 7) và nút đóng `mobile.sr.close`. Chạm dòng thông báo này ở Mobile-11 cũng mở sheet đó `[ASSUMPTION]` (Sổ giả định A52).
- App đang mở khi thông báo tới: FCM không tự hiện, app tự hiện thông báo hệ thống trên đúng kênh (MB4), cập nhật huy hiệu và tải lại trạng thái. Dải đỏ theo trạng thái server sau khi tải lại, không theo loại thông báo, vì FCM không bảo đảm thứ tự (`TASK_RESUMED` có thể tới trước `TASK_ON_HOLD`) `[ASSUMPTION]` (Sổ giả định A44).
  - Mobile-6 của đúng Nhiệm vụ đang mở và dải đỏ đã hiện (ví dụ người vừa báo nhận chính `TASK_ON_HOLD` của mình): không hiện thông báo hệ thống; thông báo chỉ vào danh sách Thông báo `[ASSUMPTION]` (Sổ giả định A40).
  - Mobile-7 đến Mobile-10 của đúng Nhiệm vụ đang mở: Báo chất thải nguy hại, bên dưới.
  - Nhiệm vụ khác sang Tạm dừng: thông báo hệ thống kênh An toàn, và `snackbar` `mobile.msg.onhold-other` có nút `web.link.view` mở Mobile-6 của Nhiệm vụ đó.
  - `TASK_ON_HOLD_COMPANION`: chỉ thông báo hệ thống kênh An toàn; không `snackbar`, vì không có Mobile-6 để mở.
- Mỗi Nhiệm vụ một thông báo trên khay, gắn id Nhiệm vụ, thông báo mới thay cũ, để "Nhiệm vụ sắp quá hạn" không còn nằm trên khay sau khi Tạm dừng. Kênh An toàn rung theo mẫu riêng ngoài âm, cho người nghe kém hay đứng ở bãi ồn; tên và mô tả kênh bằng tiếng Việt `[ASSUMPTION]` (Sổ giả định A40; MB4).
- Bỏ trùng theo id thông báo (AD-10 quy tắc 4; Story 9.7). FCM lỗi thì thông báo vẫn có trong danh sách Thông báo.
- Giờ im lặng: không có ở v1; nhắc chưa đọc có thể tới buổi tối (Story 11.3; MB21).

**Nhận và từ chối** (FR-26–FR-28; Story 7.5–7.7). Chỉ ở Chờ nhận, chỉ Người nhận.

- Nhận Nhiệm vụ: một chạm ở `mobile-action-bar`, dòng hệ quả `mobile.accept.consequence` ngay trên thanh. Nhiệm vụ sang Đang xử lý; Nhóm sang In Progress và mọi Người gửi được báo phản ánh đang được xử lý (Story 7.5); từ đây không từ chối được nữa (FR-27). Phần Web thấy chip Đã nhận.
- Từ chối…: Mobile-7 (`mobile-decline-sheet`). Nhiệm vụ sang Declined, vẫn là Nhiệm vụ đang mở tới khi được xét; Cán bộ phụ trách nhận `TASK_DECLINED` và xét ở phần Web, nhánh UJ-4 (Story 7.6, 7.7).
- Kết quả xét (`TASK_DECLINE_REVIEWED`): chấp nhận lý do → Đã từ chối, Nhiệm vụ đóng; không chấp nhận → Đang xử lý, cùng Người nhận và Hạn chót, khối lý do có `mobile.detail.decline-kept` `[ASSUMPTION]` (Sổ giả định A33; MB16).
- Không có hàng đợi cho hai lệnh này: mất mạng thì báo lỗi, giữ chữ, Người nhận bấm lại (C-5). Nhận đúng lúc Cán bộ phụ trách thu hồi: 409 (nhánh của chị Thu ở Key Flows).

**Chụp và nộp Minh chứng** (FR-29; NFR-10; Story 8.1, 8.2; `ARCHITECTURE-SPINE.md` A4).

- Mobile-6 "Nộp Minh chứng…" (Đang xử lý, Bị trả lại) → app tải lại trạng thái nếu có mạng → Mobile-14 khi thiếu quyền → Mobile-8 → "Xong" → Mobile-9 → "Nộp Minh chứng".
- Ảnh chỉ chụp trong app; mỗi ảnh mang tọa độ và thời điểm lúc chụp; chưa có vị trí thì không chụp được (Story 8.1); vị trí cũ, sai số lớn hay gần đúng coi như chưa có (Sổ giả định A39). Ít nhất một ảnh; ghi chú tùy chọn.
- Gửi: Nhiệm vụ sang Chờ nghiệm thu; Nhóm giữ In Progress; Người gửi không được báo; Cán bộ phụ trách nhận `EVIDENCE_SUBMITTED` và nghiệm thu ở phần Web, UJ-5. Bị trả lại thì lần nộp sau là một Minh chứng mới (Story 8.5).

**Hàng đợi Minh chứng chờ gửi** (áp cho cả báo cáo nguy hại chờ gửi; nơi duy nhất ghi quy tắc này; NFR-10; Story 8.2, 12.10; AD-19; C-5, C-13).

- **Phiên chụp:** ảnh vừa chụp ở Mobile-8 và chữ đang soạn (ghi chú, lý do từ chối) ghi ngay xuống thư mục app, theo Nhiệm vụ và tài khoản `[ASSUMPTION]` (Sổ giả định A38). App chết, máy diệt app, 401 hay 426 giữa chừng: khi người dùng mở lại Nhiệm vụ (Mobile-6), đăng nhập lại đúng tài khoản hay cập nhật xong, app mở lại đúng màn với ảnh và chữ cũ. Chỉ bỏ bằng `mobile.modal.discard-draft`. Phiên chụp bắt buộc với báo nguy hại và cũng áp cho Minh chứng.
- **Khi nào tạo nháp:** lệnh nộp Minh chứng thất bại vì mất mạng, vì không nhận được phản hồi trong thời hạn phía app, hoặc vì người dùng rời màn khi đang gửi `[ASSUMPTION]` (Sổ giả định A37). Báo nguy hại thì nháp tạo ngay khi bấm gửi, trước lệnh gửi, để dải đỏ hiện trên máy (memlog 23/11). Thoát Mobile-8 hay Mobile-9 giữa chừng không tạo nháp; app hỏi bỏ ảnh (`mobile-evidence-review`) `[ASSUMPTION]` (Sổ giả định A43). App chỉ báo "đã lưu trên máy" sau khi ghi tệp xong; bộ nhớ đầy thì `mobile.err.storage`.
- **Giữ gì:** ảnh (tệp trong thư mục của app), tọa độ, sai số và thời điểm từng ảnh, ghi chú, Người đi cùng (Minh chứng), `uploadId` của ảnh đã tải, `Idempotency-Key`. Mỗi Nhiệm vụ tối đa một nháp Minh chứng và một nháp báo nguy hại; nháp gắn id tài khoản và còn sau khi tắt hẳn app (Story 8.2; C-13).
- **Thứ tự gửi:** nháp báo nguy hại luôn gửi trước nháp Minh chứng của cùng Nhiệm vụ; còn nháp báo nguy hại thì nháp Minh chứng không tự gửi. Báo nguy hại tới backend thì Nhiệm vụ sang Tạm dừng, nên nháp Minh chứng chuyển thẳng sang kẹt, không gửi (memlog 23/11).
- **Tự gửi:** khi máy có mạng trở lại, lúc app đang mở hoặc đang chạy nền, app tự gửi; app đã bị tắt hẳn thì gửi ở lần mở kế tiếp `[ASSUMPTION]` (Sổ giả định A43; C-5; MB1). Cơ chế chạy nền do kiến trúc chọn (MB1). Hàng đợi chỉ gửi bằng phiên của đúng tài khoản tạo nháp. Nhận `TASK_DUE_SOON` cho Nhiệm vụ còn nháp thì thử gửi ngay. Không đồng bộ nền việc nào khác (C-6).
- **Thử lại:** Thử lại ở `mobile-pending-evidence` gửi ngay, không chờ. Gửi lại thì tải ảnh chưa lên trước, rồi gửi lệnh với cùng `Idempotency-Key` và cùng nội dung (AD-19 quy tắc 4).
- **Kết quả gửi** (mỗi lớp một chữ riêng ở khối chờ gửi; áp chung cho nháp Minh chứng và nháp báo nguy hại) `[ASSUMPTION]` (Sổ giả định A37):

  | Kết quả | Lớp | Thân khối chờ gửi | Tự gửi lại |
  | --- | --- | --- | --- |
  | Mất mạng, quá thời hạn chờ phản hồi, 5xx, 429 vượt tần suất | Tạm thời | `mobile.pending.body` | Có, khi có mạng |
  | 401 | Phiên | `mobile.pending.login` | Sau khi đăng nhập lại đúng tài khoản |
  | 426 | App cũ | `mobile.pending.update` | Sau khi cập nhật |
  | 429 vượt hạn mức ảnh trong ngày | Hạn mức | `mobile.pending.quota` | Sau giờ ghi trong khối |
  | `IDEMPOTENCY_KEY_REUSED` | Đã gửi trước đó | — (Mobile-6 tải lại; lệnh đã có trên server thì coi như xong, xóa nháp) | — |
  | 400 chỉ vì Người đi cùng (`fields` chỉ nêu Người đi cùng; Story 8.8) | Sửa được | `mobile.pending.companion` | Không; nút `mobile.btn.drop-companion` bỏ người bị nêu rồi gửi ngay với cùng `Idempotency-Key` (AD-19 quy tắc 2) `[ASSUMPTION]` (Sổ giả định A52) |
  | 400 khác, 403, 404, 409, 413 | Vĩnh viễn (kẹt) | `mobile.pending.stuck` | Không; Bỏ bản nháp |
  | Nhiệm vụ trở lại sau khi Cờ bị gỡ | Chờ xem lại | `mobile.pending.resumed` | Không; Thử lại hoặc Bỏ bản nháp |

- **Xong:** xóa nháp; Mobile-6 và danh sách tải lại, chip lấy từ server. App đang ở tiền cảnh thì `snackbar` `mobile.msg.evidence-sent`; không ở tiền cảnh thì đăng thông báo hệ thống kênh Nhiệm vụ cùng câu (MB4) và `snackbar` ở lần app về tiền cảnh kế tiếp `[ASSUMPTION]` (Sổ giả định A43).
- **Kẹt:** lớp Vĩnh viễn ở bảng trên, ví dụ Nhiệm vụ đã Tạm dừng hay đã thu hồi (409): app không tự gửi lại, báo lý do, giữ nháp, không tự xóa (Story 8.2, 12.10; AD-19 quy tắc 5). Người nhận bỏ nháp bằng `mobile.btn.discard-draft` và `mobile.modal.discard-draft` (C-13).
- **`UPLOAD_EXPIRED`:** ảnh đã tải bị backend dọn sau thời hạn setting; app tải lại ảnh từ tệp trên máy rồi gửi tiếp, không bắt chụp lại `[ASSUMPTION]` (Sổ giả định A43). Thời hạn giữ nháp so với thời hạn ảnh chưa gắn: MB15.
- **Đăng xuất khi còn nháp hay phiên chụp:** hỏi bằng `mobile.modal.logout-draft` (đếm nháp theo loại; Ở lại là nút chính); đăng xuất thì nháp, phiên chụp và bản đọc trên máy bị xóa `[ASSUMPTION]` (Sổ giả định A29).
- Nhận, Từ chối, ghi đã báo Công ty môi trường, đổi mật khẩu, lưu họ tên không dùng hàng đợi.

**Báo chất thải nguy hại** (nơi duy nhất ghi luồng này trên app; FR-51, FR-53; Story 12.9, 12.10).

- Ai: Người nhận, trên Nhiệm vụ ở Chờ nhận, Đang xử lý, Bị trả lại (Story 12.9). Người đi cùng không báo được, vì không mở được Nhiệm vụ. Ở Chờ nghiệm thu không báo được (FR-42; Story 12.9): Mobile-6 hiện câu an toàn `mobile.hazard.safety` (memlog 23/11; mở nút ở trạng thái này: MB26).
- Mobile-6 "Báo chất thải nguy hại…" → app tải lại trạng thái nếu có mạng → Mobile-14 khi thiếu quyền máy ảnh → Mobile-8 (chế độ báo nguy hại: dòng `mobile.hazard.distance`; chưa có vị trí vẫn chụp, ảnh ghi `mobile.hazard.no-location`) → "Xong" → Mobile-10 → ghi chú (bắt buộc) → `mobile.btn.hazard-submit`. Ít nhất một ảnh nguồn `CAMERA` (Story 12.9). Ảnh thiếu tọa độ có được backend nhận hay không: MB3.
- Hệ quả (dòng `mobile.hazard.consequence` trên nút): Nhóm có Cờ nguy hại Chờ xác nhận; mọi Nhiệm vụ trong hệ thống của Nhóm ở Chờ nhận, Đang xử lý, Chờ nghiệm thu, Bị trả lại sang Tạm dừng, Hạn chót ngừng tính (không nhắc, không quá hạn); Người nhận của mọi Nhiệm vụ bị tạm dừng nhận `TASK_ON_HOLD`, Người đi cùng của lần nộp gần nhất nhận `TASK_ON_HOLD_COMPANION`; Người gửi không được báo; Cán bộ phụ trách thấy dải Cảnh báo đỏ ở phần Web ở lần truy vấn kế tiếp (Story 12.9, 12.11).
- **Bấm gửi** (có sóng hay không): app tạo nháp báo nguy hại trên máy, về Mobile-6. Dải đỏ hiện ngay với dòng `mobile.label.pending-hazard`, mọi nút biến mất, kể cả "Nộp Minh chứng…" và nút báo nguy hại; chỉ còn nút gọi Công ty môi trường trên dải ở Lĩnh vực thí điểm (`mobile-hazard-band`); tiêu điểm TalkBack vào dải (memlog 23/11; ĐỈNH của UJ-9 nhánh 1). Dòng ở Cần xử lý đứng đầu cùng nhóm Tạm dừng. Mất sóng thì `snackbar` `mobile.msg.queued` biến thể nguy hại. Báo cáo tới backend thì dòng chờ gửi mất; trạng thái server là Tạm dừng.
- Sau đó, trên Web: Cờ được xác nhận → Đã thu hồi với lý do `web.hazard.cancel-reason`, `TASK_CANCELLED` trên kênh An toàn (MB25), dải đổi sang `mobile.hazard.leave` (Story 12.15). Cờ bị gỡ → trở lại trạng thái trước, `TASK_RESUMED` (Story 12.17). Sau Kết thúc xử lý "còn chất thải thông thường", Cán bộ phụ trách có thể giao Nhiệm vụ mới (Story 12.19).
- Mất mạng khi gửi: giữ ảnh, ghi chú và `Idempotency-Key` trên máy, tự gửi khi có mạng như Minh chứng `[ASSUMPTION]` (Sổ giả định A35; C-5; MB2, vì A5 và AD-19 quy tắc 6 chỉ cho Minh chứng có hàng đợi). Nếu kiến trúc không nhận cách này (MB2), app về hành vi của Story 12.9: báo lỗi, giữ ảnh và ghi chú trong phiên, Người nhận bấm gửi lại với cùng `Idempotency-Key`; nhánh dự phòng này vẫn hiện dải đỏ và `mobile.label.pending-hazard` trên máy tới khi gửi được.
- **Nhiệm vụ sang Tạm dừng khi đang ở Mobile-7 đến Mobile-10 của chính nó** (Người nhận của Nhiệm vụ khác cùng Nhóm vừa báo, hoặc Cờ tới từ nguồn khác của FR-51; app biết qua thông báo tới, tải lại khi về tiền cảnh hay trước khi gửi): lớp đang mở đóng, ảnh và chữ giữ thành nháp kẹt (`mobile.pending.stuck`), app về Mobile-6 với dải đỏ, tiêu điểm vào dải. Lệnh gửi gặp 409 mà tải lại ra Tạm dừng: như trên, không hiện `mobile.err.invalid-state`.
- Nháp báo nguy hại tới backend khi Nhiệm vụ đã Tạm dừng vì nguồn khác: Story 12.9 trả 409, FR-51 lại ghi nguồn mới vào Cờ (MB28). Trên app tới khi có câu trả lời: nháp thành kẹt, khối chờ gửi ghi `mobile.pending.stuck` biến thể nguy hại, có Bỏ bản nháp.

**Xin quyền Android** (C-7; nơi duy nhất ghi thời điểm xin quyền).

| Quyền | Hỏi khi | Lời giải thích | Nếu từ chối | Từ chối vĩnh viễn |
| --- | --- | --- | --- | --- |
| Thông báo (`POST_NOTIFICATIONS`, Android 13+) | Sau lần đăng nhập đầu, ở Mobile-3 | `mobile.perm.notif` | App dùng được; không có thông báo đẩy; Cần xử lý có dải nhắc `mobile.notif.off`, Thông báo có khối mời | `mobile.perm.denied` + `mobile.btn.open-settings` ở khối mời |
| Máy ảnh | Bấm "Nộp Minh chứng…" hoặc "Báo chất thải nguy hại…", ở Mobile-14 | `mobile.perm.camera` | Ở lại Mobile-14 với `mobile.perm.denied-once`; không chụp được | `mobile.perm.denied` + `mobile.btn.open-settings` |
| Vị trí chính xác, chỉ khi dùng app | Cùng lúc với máy ảnh, ở Mobile-14 | `mobile.perm.camera` | Minh chứng: không chụp được (Story 8.1). Báo nguy hại: vẫn chụp, ảnh ghi `mobile.hazard.no-location`. Chỉ cho vị trí gần đúng: `mobile.gps.approximate` | Như trên |

Không xin quyền lúc mở app, không xin vị trí nền, không xin quyền thư viện ảnh.

**Khác.**

- Chạm để làm. Không nhấn giữ, không vuốt để thao tác; xem ảnh có nút mũi tên như `image-viewer`; thu phóng máy ảnh và bản đồ có nút, không chỉ bằng hai ngón.
- Nút Back của Android là nút quay lại (Information Architecture, Quy tắc ngăn xếp); không có nút quay lại thứ hai ở chân màn.
- Hộp `modal` chỉ dùng cho việc mất dữ liệu trên máy (bỏ ảnh đang chụp, bỏ nháp kẹt, đăng xuất khi còn nháp) và cho câu hỏi `mobile.modal.env-notified` sau cuộc gọi Công ty môi trường (Story 9.15). Nhận Nhiệm vụ, gửi lý do từ chối, nộp Minh chứng và báo nguy hại không hỏi lại `[ASSUMPTION]` (Sổ giả định A43); Nhận và báo nguy hại có dòng hệ quả trên nút.
- Không có ở v1: tìm kiếm, sắp theo tiêu chí khác Hạn chót, chỉ đường hay mở Google Maps (MB18), gọi điện (trừ gọi Công ty môi trường; FR-64), nhắn với Cán bộ phường, ghi chú tạm, đồng bộ nền ngoài hàng đợi, định vị nền, chuyển động trang trí.

## Accessibility Floor

Hành vi. Tương phản màu ở `DESIGN.md` § Colors. Hành vi đọc của từng component ở § Component Patterns; nhãn đọc ở § Copy Deck.

**Mức chuẩn.** Nguồn không nêu chuẩn WCAG hay độ tương phản nào (NFR-7 chỉ nêu cỡ chữ hệ thống; Story 2.2 nêu cỡ chữ lớn không che nút đi tiếp). Đội dự án tự đặt **WCAG 2.2 AA** làm sàn cho Mini App (memlog: mọi cặp chữ/nền đã kiểm AA). Đây là quyết định của đội dự án, không phải yêu cầu của nguồn.

- **Cỡ chữ hệ thống.** Chữ tính bằng `rem`, gốc 16px (`DESIGN.md` § Typography), co theo cỡ chữ của điện thoại (NFR-7). Ở cỡ lớn nhất: chữ xuống dòng, không cắt; dòng danh sách và chip cao lên theo chữ; nhãn tab xuống hai dòng; không khung nào có chiều cao cố định chứa chữ. Nếu kiểm máy thật thấy webview Zalo không theo cỡ chữ hệ thống, bật mục Cỡ chữ ở Hồ sơ (Chuẩn ×1.0, Lớn ×1.25, Rất lớn ×1.5 nhân vào gốc, lưu `nativeStorage`).
- **Reflow.** Chiều rộng tối thiểu 320px, không cuộn ngang. Khung dưới 360px hoặc cỡ chữ từ 125%: cặp ảnh trước/sau xếp một cột, lưới ảnh hai cột. Nút gọi luôn một cột.
- **Nút đi tiếp và tiêu điểm không bị che:** theo `wizard-footer`.
- **Vùng chạm** từ `{spacing.tap-min}` (44 × 44px) cho mọi điều khiển, gồm nút quay lại, nút bỏ ảnh, sao, ghim, nút điều khiển bản đồ.
- **Nút khóa** dùng `aria-disabled` (`button-primary`).
- **Nhãn cho icon và ảnh.** Mọi nút chỉ có icon đều có nhãn đọc (bảng Nhãn đọc ở § Copy Deck). Ảnh hiện trường có `alt` bằng chú thích hiển thị. Icon trang trí (icon Lĩnh vực trong dòng có tên, mũi tên phải, nhãn Trước/Sau in trên ảnh) ẩn với trình đọc màn hình.
- **Không chỉ bằng màu.** Mỗi trạng thái có chữ và icon có hình dạng riêng; lỗi có chữ và icon; Loại đang chọn có radio đầy và chữ đậm; tab đang chọn có chữ đậm; dòng chưa đọc có chấm và chữ đậm, có nhãn đọc `sr.unread`; khối nguy hại có icon và viền bao.
- **Thứ tự đọc** theo thứ tự nhìn: thanh đầu trang → thanh tiến độ → nội dung → chân. Ở Chi tiết: chip trạng thái → tên Loại phản ánh → khối nguy hại (nếu có) → ảnh trước/sau → dòng thời gian → chấm sao. Ở B1: `category-picker`.
- **Tiêu điểm.** Sang bước mới thì tiêu điểm tới tiêu đề bước. Chạm nút chính khi khóa hoặc có lỗi thì tiêu điểm tới phần thiếu hoặc lỗi đầu tiên. `inline-message` thay thân màn thì tiêu điểm vào tiêu đề của nó. Mở `modal` thì tiêu điểm vào tiêu đề hộp; đóng hộp hay `image-viewer` thì tiêu điểm về điều khiển đã mở nó.
- **Mức đọc theo sự kiện** (vùng live):

  | Sự kiện | Mức |
  | --- | --- |
  | Chạm nút chính khi khóa; ngoài phường; mất mạng khi gửi; gửi thất bại; `UPLOAD_EXPIRED`; token số điện thoại hết hạn; từ chối quyền | `role="alert"` |
  | Khối lưu ý an toàn hiện ở B1 (đọc tiêu đề và ba dòng của `b1.safety`, một lần) | `role="status"` |
  | Bộ đếm ảnh đổi (`b2.counter`), một ảnh tải xong, một ảnh tải lỗi, ảnh được bỏ hoặc hoàn tác | `role="status"` |
  | Dòng lý do trên nút chính đổi | `role="status"` |
  | `b3.locating`, ghim được đặt hoặc dời, `err.map`, `err.map-has-loc` | `role="status"` (ngoài phường là `alert`) |
  | Mở Lĩnh vực khác (`sr.domain-switch`) | `role="status"` |
  | `btn.sending`, `home.hero-connecting`, đã giữ bản nháp, `snackbar`, đổi Cỡ chữ (`sr.textsize`) | `role="status"` |

  Vai trò thật của `Snackbar` và các component zmp-ui khác phải kiểm bằng TalkBack và VoiceOver (Open Questions 14).
- **Chuyển động.** Chỉ chuyển trang mặc định của zmp-ui; tôn trọng thiết lập giảm chuyển động của hệ thống. `skeleton` không có hiệu ứng.
- **Ngôn ngữ trang** khai báo `vi`.
- Chưa kiểm VoiceOver, TalkBack và cỡ chữ hệ thống trong webview Zalo (Open Questions 14).

### Web

**Mức chuẩn.** Như Mini App, nguồn không nêu chuẩn; đội dự án đặt **WCAG 2.2 AA** làm sàn cho Web. Không có ngoại lệ theo vai trò (reflow: Foundation, Bề mặt; W3, đã chốt 23/11). Mục này giữ quy tắc áp cho mọi màn; quy tắc đọc riêng của một component ở mục Đọc của component đó.

- **Bàn phím đủ.** Mọi việc làm được bằng bàn phím (bảng Bàn phím ở Interaction Primitives): sắp cột, chọn Đơn vị chủ trì, lật ảnh, chọn Nhóm ở Hàng chờ. Web không có thao tác kéo: bỏ kéo vạch chia `web-split-view` và đổi độ rộng cột `(override)` (WCAG 2.1.1, 2.5.7). Không có thông tin hay thao tác chỉ có khi rê chuột.
- **Landmark và liên kết bỏ qua.** Dải Cảnh báo đỏ (`region`), rồi `header` (banner, thanh đầu trang), `nav` (`web.sr.nav`), `main`; Sider là chính `nav` hoặc một `div` bọc nó, không dùng `aside` (thêm landmark `complementary` không tên). Liên kết bỏ qua (`web.sr.skip`) tới `main` (có `id`), là mục Tab đầu tiên sau dải, ẩn tới khi nhận tiêu điểm và hiện khi có tiêu điểm (WCAG 2.4.1, 2.4.7; hình ở `DESIGN.md`, Web — Khung trang).
- **Bậc tiêu đề.** Mỗi trang đúng một `h1`: tiêu đề `web-page-header` khi trang có (Chi tiết Nhóm, Nghiệm thu), nếu không thì tiêu đề `web-header`. Mục trong trang là `h2`, bước của `web-action-panel` là `h3`. Khung phải Hàng chờ: tiêu đề Nhóm `h2`, "Việc cần làm" `h2`, các bước `h3`. Số liệu `web-stat-card` không phải tiêu đề (`DESIGN.md` § Typography, Web).
- **Vòng tiêu điểm** như Mini App: màu `{colors.accent}`, hiện khi tiêu điểm đến từ bàn phím (`:focus-visible`); ô nhập, ô chọn, ô ngày đổi viền dày hơn cùng màu; trong dải đỏ, vòng màu `{colors.on-accent}` `[ASSUMPTION]`; vẽ được ở chế độ tương phản cao (`forced-colors`). Số đo, token và CSS ở `DESIGN.md` § Components, Web — Ant Design 6 theme.
- **Tiêu điểm không bị che** (WCAG 2.4.11). Các phần dính (dải, thanh đầu trang, chân `web-compare`, `web-action-panel`) không được che điều khiển đang có tiêu điểm: `scroll-padding-top` bằng chiều cao thật của dải cộng thanh đầu trang (đo bằng `ResizeObserver`), `scroll-padding-bottom` bằng chân dính. Khung nhìn cao dưới 500px thì chỉ dải còn dính `[ASSUMPTION]`.
- **Vùng bấm** ít nhất 24 × 24px ở mọi chỗ (WCAG 2.5.8); nút sắp ở tiêu đề cột phủ cả chiều cao ô tiêu đề; điều khiển chuẩn cao `{spacing.web-control-height}`; trên điện thoại mọi điều khiển từ `{spacing.tap-min}`, kể cả ô chọn dòng và radio của `web-routing-table`.
- **Nút khóa** dùng `aria-disabled="true"` như Mini App, không dùng `disabled` gốc, để nút vẫn ở thứ tự Tab và lý do được đọc; lý do khóa đứng ngay dưới, gắn `aria-describedby` (`web-action-panel`).
- **Lỗi biểu mẫu** (WCAG 3.3.1–3.3.3). Nhãn ô bắt buộc có chữ "(bắt buộc)" ngay trong nhãn. Bấm gửi khi có lỗi: không gọi lệnh; trường lỗi có `aria-invalid` và câu lỗi của Copy Deck ngay dưới ô, gắn `aria-describedby`; tiêu điểm tới trường lỗi đầu tiên (cuộn tới, trừ chiều cao dải và thanh đầu trang); từ hai lỗi thì thêm `web.err.form-summary` ở đầu biểu mẫu hoặc ngay trên nút gửi. Không dùng câu lỗi mặc định của Ant Design `Form`.
- **Bảng, ảnh, biểu đồ, bản đồ:** quy tắc đọc ở `web-table`, `web-list-row`, `web-compare`, `web-chart`, `web-map`; ảnh ở khung chi tiết và Chi tiết Nhóm có `alt` theo `web.sr.photo`.
- **Vùng live.** Một vùng `role="status"` và một vùng `role="alert"` gắn sẵn ở gốc ứng dụng, ngoài router; mọi câu đi qua hai vùng này, mỗi thao tác một câu (Interaction Primitives, Phản hồi sau thao tác).

  | Sự kiện | Mức |
  | --- | --- |
  | Cờ mới xuất hiện trong phiên (một lần mỗi Cờ, nhớ theo id Cờ trong `sessionStorage`, nên chuyển trang, tải lại hay truy vấn lặp lại không đọc lại) | `role="alert"` |
  | Bấm nút khi có lỗi chặn hoặc khi nút khóa; 409; hết phiên | `role="alert"` |
  | Câu thành công của lệnh; Nhóm rời Hàng chờ (`web.sr.queue-left`); kết quả lọc, sắp, đổi trang (`web.sr.table-result`); kết quả giao Nhiệm vụ; sắp hết phiên (`web.session.warn`) | `role="status"` |
  | Một ảnh tải xong, tải lỗi; đang lấy vị trí | `role="status"` |

  Số chưa đọc trên chuông và huy hiệu Hàng chờ đổi theo chu kỳ, không được đọc tự động.
- **Zoom 200%, reflow và giãn chữ.** Chữ theo `rem`; zoom của trình duyệt là cách phóng to. Khung 1366px ở zoom 200% còn 683 CSS px, nên mọi vai trò chuyển sang bố cục một cột rồi `web-mobile-shell`, không cuộn ngang trang tới 320 CSS px (WCAG 1.4.10); chỉ bảng dữ liệu Quản trị, bản đồ và biểu đồ được cuộn trong khung của chúng. Chữ xuống dòng ở nút, thanh đầu trang, mục menu, nhãn (WCAG 1.4.12). Tiêu chí xong của mỗi màn: kiểm ở 320 CSS px với bookmarklet giãn chữ (dòng 1.5, chữ 0.12em, từ 0.16em) không mất chữ, không chồng chữ.
- **Không chỉ bằng màu.** Trạng thái có chữ và icon; `web-hazard-tag` có icon tam giác và chữ; dải đỏ có icon và chữ "Cảnh báo đỏ"; "quá hạn", "quá hạn đọc" là chữ; dòng đang chọn có vạch trái ngoài nền; chip lọc đang bật có dấu tích; mục menu đang chọn có vạch và chữ đậm; dòng thông báo chưa đọc có chấm và chữ đậm, nhãn đọc `sr.unread`. Liên kết nằm trong đoạn chữ luôn gạch chân; mọi liên kết gạch chân khi có tiêu điểm (WCAG 1.4.1).
- **Tiêu điểm khi đổi màn** (WCAG 2.4.3, 3.2.1). Chỉ khi **đường dẫn** của URL đổi (sang màn khác) tiêu điểm mới tới `h1` của trang. Đổi **query** (bộ lọc, chip, trang, cột sắp, Nhóm đang chọn ở Hàng chờ) thì tiêu điểm đứng yên ở điều khiển vừa dùng; kết quả đọc qua `web.sr.table-result`. Hộp thoại: `web-modal`. Tiêu đề tab trình duyệt đổi theo trang (`web.page.titles`).
- **Chuyển động.** Tôn trọng thiết lập giảm chuyển động của hệ thống: tắt chuyển động của Ant Design (`motion`) khi được yêu cầu; `skeleton` không hiệu ứng; dải đỏ không nhấp nháy. Âm báo dưới 3 giây, không lặp, tắt được ở Hồ sơ.
- **Ngôn ngữ trang** khai báo `vi`; chuỗi mặc định của Ant Design và dayjs theo `locale` tiếng Việt (Foundation).
- Chưa kiểm Web bằng trình đọc màn hình trên máy tính (NVDA, VoiceOver) và trên trình duyệt điện thoại (TalkBack, VoiceOver); vai trò thật của `Menu`, `message`, `Table`, `Tag.CheckableTag`, nút hiện mật khẩu của Ant Design và độ rộng bảng chọn `DatePicker` có giờ phải kiểm trong lượt đó.

### Mobile

**Mức chuẩn.** Như Mini App và Web, nguồn không nêu chuẩn; đội dự án đặt **WCAG 2.2 AA** làm sàn cho app, cộng bốn điều cho Android: TalkBack đọc được mọi nút, vùng chạm 48dp, cỡ chữ hệ thống tới 200%, không truyền tin chỉ bằng màu (memlog 23/11). Mục này giữ quy tắc áp cho mọi màn; quy tắc đọc riêng của một component ở mục Đọc của component đó. Hành vi mặc định của Flutter và Material 3 mà mục này dựa vào được nêu theo hiểu biết lúc viết; kiểm lại trên Flutter 3.50 khi dựng.

- **Ngoại lệ duy nhất: nhãn `mobile-tab-bar`.** `NavigationBar` của Material 3 kẹp cỡ chữ của nhãn ở 130%; spine giữ giới hạn này `(override)` (memlog 23/11; MB9 đã giải quyết). Bù lại: icon vẫn rõ, TalkBack đọc đủ tên mục, nhấn giữ hiện tooltip chữ lớn trong 5 giây. Mọi chữ khác co giãn tới 200%, kể cả số trên huy hiệu. Đây là chỗ lệch WCAG 1.4.4 có chủ đích, chỉ ở nhãn tab.
- **Cỡ chữ hệ thống** (NFR-7; C-10). Chữ theo `MediaQuery.textScalerOf`; không khung nào có chiều cao cố định chứa chữ. Ở 200%: dòng `mobile-task-row`, chip, nút, huy hiệu và dải đỏ cao lên theo chữ; Hạn chót và lý do không bị cắt; tiêu đề `top-bar` tối đa hai dòng; `mobile-action-bar` xếp dọc khi không đủ chỗ. Kiểm ở 360dp và 320dp, ở hai hướng màn.
- **Hướng màn** (WCAG 1.3.4; C-1 đổi 23/11). App không khóa hướng màn; xoay ngang dùng cùng bố cục một cột (Responsive & Platform).
- **Vùng chạm** từ `{spacing.mobile-tap-min}` cho mọi điều khiển, gồm nút quay lại, nút đóng sheet, nút hiện mật khẩu, nút bỏ ảnh, chip lọc, ghim và nút điều khiển bản đồ, nút thu phóng, liên kết; giữ `materialTapTargetSize: padded` (C-4). Điều khiển tự dựng bằng `InkWell` (nút bỏ ảnh, ghim) tự đặt kích thước 48dp, vì `materialTapTargetSize` không nới chúng. Nút chụp lớn hơn (`mobile-camera`).
- **Nhãn đọc.** Mọi nút chỉ có icon có nhãn đọc (Copy Deck, Nhãn đọc). Dòng Nhiệm vụ là một nút gộp nghĩa (`mobile.sr.task-row`). Ảnh hiện trường có nhãn đọc `mobile.sr.photo`, kèm thời điểm chụp. Icon trang trí (icon trong nút có chữ, chấm chưa đọc, mũi tên) ẩn với TalkBack.
- **Ngày giờ.** Một hàm định dạng trả cặp chữ nhìn ("25/11/2026 · 17:00") và chữ đọc ("25 tháng 11 năm 2026, 17 giờ"), gắn bằng `Semantics(label:)` ở mọi chỗ có ngày giờ (`mobile.row.meta`, `mobile.detail.reason`, `mobile.pending.body`, `mobile.offline.stale`), để TalkBack không đọc "25 trên 11".
- **Nút khóa.** Như `aria-disabled` của Mini App: nút giữ `onPressed` và được bọc `Semantics(enabled: false, hint: <dòng lý do>)`, nên TalkBack đọc "đã tắt" kèm lý do (TalkBack thường không gửi lệnh chạm tới nút đã tắt, nên lý do phải nằm trong `hint`). Chạm khi khóa thì không gọi lệnh, tiêu điểm tới phần còn thiếu khi có (ví dụ dòng lý do của nút chụp khi chưa có vị trí). Dòng lý do đứng ngay trên nút, như `wizard-footer`. Widget test: `hint` bằng chuỗi đang hiện.
- **Không chỉ bằng màu.** Trạng thái có chữ và icon riêng; "quá hạn", "sắp quá hạn" là chữ kèm icon; dòng Nhiệm vụ chưa đọc có chấm và nhãn đọc `sr.unread`, dòng thông báo chưa đọc có thêm chữ đậm; dải đỏ có icon và chữ; nút báo nguy hại có icon tam giác và chữ; nút chụp khóa là vòng rỗng kèm dòng lý do; chip lọc đang chọn có dấu tích; tab đang chọn có chữ đậm ngoài màu, như Mini App.
- **Vòng tiêu điểm bàn phím** (bàn phím Bluetooth, Switch Access): bảng theo widget và trạng thái ở `DESIGN.md` § Components, Mobile — Material 3 theme, vì lớp phủ tiêu điểm mặc định của M3 gần như không thấy.
- **Thứ tự đọc** theo thứ tự nhìn: `top-bar` → `mobile-hazard-band` → nội dung → `mobile-action-bar` → `mobile-tab-bar`. Ở Mobile-6: dải đỏ (khi có, ngoài vùng cuộn), rồi theo thứ tự khối ở `mobile-detail-section`.
- **Tiêu điểm.** Mở màn mới thì TalkBack đọc tiêu đề màn (`top-bar`). Mở sheet thì tiêu điểm vào tiêu đề sheet (`Semantics(namesRoute: true, header: true)`); đóng sheet hay `modal` mà không gửi thì về điều khiển đã mở nó. Lệnh đổi trạng thái thành công (Nhận, gửi lý do từ chối, nộp Minh chứng) thì tiêu điểm vào chip trạng thái ở đầu Mobile-6, vì nút vừa chạm đã ẩn; gửi báo nguy hại thì vào dải đỏ. Khối chờ gửi biến mất khi đang có tiêu điểm thì tiêu điểm về chip. Gửi biểu mẫu có lỗi thì tiêu điểm tới ô lỗi đầu tiên, kể cả khi có hai lỗi cùng lúc.
- **Lỗi biểu mẫu.** Nhãn ô bắt buộc có chữ "(bắt buộc)". Bấm gửi khi có lỗi: không gọi lệnh; câu lỗi của Copy Deck hiện ngay dưới ô (chữ lỗi của ô nhập Material) và được đọc; không dùng câu lỗi mặc định tiếng Anh.
- **Thông báo động.** `Semantics(liveRegion: true)` chỉ là dự phòng: TalkBack đọc nó ở mức lịch sự và có thể bỏ khi đổi màn. Không dùng `SemanticsService.announce` (đã ngừng hỗ trợ, Android bỏ sự kiện announcement; `.working/flutter-m3-notes.md`). Mỗi thao tác đọc một câu. Bảng dưới là nơi duy nhất ghi cơ chế; kiểm bằng widget test và TalkBack trên máy thật.

  | Sự kiện | Cơ chế | Đọc lại khi |
  | --- | --- | --- |
  | Gửi báo nguy hại; `TASK_ON_HOLD` tới khi Mobile-6 đang mở | Tiêu điểm vào dải đỏ (`mobile.sr.onhold`); `liveRegion` dự phòng | Chỉ khi Nhiệm vụ vừa chuyển sang Tạm dừng hoặc Đã thu hồi vì nguy hại (`mobile.sr.cancelled-hazard`); nhớ id Nhiệm vụ trong phiên, tải lại không đọc lại |
  | Lệnh đổi trạng thái thành công (Nhận, gửi lý do từ chối, nộp Minh chứng) | Tiêu điểm vào chip trạng thái; `snackbar` hiện sau khung hình đầu của màn đích | Mỗi lệnh một lần |
  | Lỗi chặn của lệnh (mất mạng, 409) | Lỗi cũ xóa khi lệnh bắt đầu; lỗi mới là node mới có `liveRegion` | Mỗi lần bấm, kể cả khi câu giống lần trước |
  | Chạm nút khóa | Tiêu điểm tới phần còn thiếu hoặc dòng lý do | Mỗi lần chạm |
  | Dải vị trí ở Mobile-8 đổi | `liveRegion` trên dải | Khi đổi giữa đang lấy, đã có, chưa có, gần đúng |
  | Khối chờ gửi đổi | `liveRegion` | Chỉ trạng thái cuối (xong, kẹt) |
  | Chụp một ảnh; một ảnh tải xong, tải lỗi; gửi xong một ảnh | `liveRegion` của `mobile.counter`, ô ảnh, `mobile.sending.progress` | Mỗi lần |
  | Tải lại danh sách bằng một chạm | `mobile.sr.list-result` | Mỗi lần |

  `snackbar`: `clearSnackBars()` khi đổi màn và trước `snackbar` mới, để câu Hoàn tác của màn đã đóng không chặn câu sau; thời gian hiện là giá trị lớn hơn giữa 5 giây và thời gian Android đề xuất theo thiết lập "Thời gian thực hiện hành động"; khi TalkBack bật, `snackbar` có Hoàn tác giữ tới khi bấm hoặc đổi màn; khi TalkBack tắt, giữ 10 giây `[ASSUMPTION]` (Sổ giả định A30). Huy hiệu số trên tab Thông báo đổi theo lần tải, không được đọc tự động.
- **Chuyển động.** Khi "Xóa hiệu ứng động" của Android bật (`MediaQuery.disableAnimationsOf`), app tự tắt vì Flutter không tự tắt: không chuyển trang, không hiệu ứng gợn, sheet và hộp thoại hiện ngay, chạm tab cuộn lên bằng nhảy thẳng, bản đồ đổi khung không bay; giữ `ProgressIndicator`. `skeleton` không hiệu ứng; dải đỏ không nhấp nháy.
- **Ngôn ngữ** `Locale('vi')` cho app và chuỗi mặc định của Material, để TalkBack đọc tiếng Việt; kiểm cả máy đặt ngôn ngữ hệ thống tiếng Anh.
- **Kiểm.** Widget test dùng `meetsGuideline` (vùng chạm Android, nhãn cho vùng chạm, tương phản chữ) cho mọi màn; golden test 320dp × 200% cho `top-bar`, `mobile-action-bar`, `mobile-hazard-band`, `mobile-task-row`; TalkBack và cỡ chữ 200% trên máy Android thật; khung 320dp; hai hướng màn ở 100% và 200%; bàn phím Bluetooth và Switch Access đi hết UJ-3 và UJ-9 nhánh 1; `mobile-hazard-button` thấy được không cần cuộn ở 320dp × 200%. Chưa kiểm: chưa có code, chưa chốt máy thử (MB20).

## Key Flows

Nhân vật và hành trình lấy nguyên từ `prd.md` §3.3; PRD ghi chúng là giả định, nhân vật hư cấu. Nhánh 1a-1d là `[ASSUMPTION]` đã được chủ dự án duyệt ngày 22/11; nhánh 1a sửa theo quyết định 23/11 (hai màn, không họ tên). Nhánh 1e là `[ASSUMPTION]` chưa duyệt (thêm 23/11). Hình của từng hành trình: dòng Frame và WF-Luồng (§ Tham chiếu hình). Nhánh lỗi chỉ kể phần riêng của hành trình; cách hiển thị ở § State Patterns.

### UJ-1. Chị Lan báo một đống xà bần đổ trộm và biết nó đã được dọn

Frame: F01, F06, F07, F09, F11, F13, F22, F23.

Chị Lan bán hàng ở chợ, đã có tài khoản Người dân.

1. Chị đi ngang bãi đất trống gần nhà, thấy xà bần lẫn nệm cũ mới đổ trộm.
2. Chị mở Mini App trong Zalo. Không có màn đăng nhập; Trang chủ (`home.title`) hiện ngay.
3. Chị chạm Gửi phản ánh. B1: mở Lĩnh vực "Rác và vệ sinh môi trường", chọn "Đổ rác, xà bần trái phép". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn. Chạm Tiếp.
4. B2: dòng nhắc `b2.safety` ở trên ô Thêm ảnh. Chị chụp hai ảnh. Mỗi ảnh nén và tải lên riêng; bộ đếm `b2.counter` báo hai trên năm ảnh.
5. B2: chị gõ một dòng mô tả. Chạm Tiếp.
6. B3: dòng giải thích `perm.location` hiện, chị chạm Dùng vị trí hiện tại, Zalo hỏi quyền vị trí. Ghim hiện ở tọa độ GPS, dòng nguồn `b3.source` ghi định vị điện thoại. Chị xác nhận vị trí, chạm Tiếp.
7. B4: chị xem lại bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí; đọc dòng `b4.final`; chạm Gửi. Bước đồng ý của PRD đã chuyển vào Đăng ký lần đầu (nhánh 1a); B4 chỉ hỏi lại khi nội dung đồng ý đổi phiên bản.
8. Xác nhận đã nhận hiện ngay, không chờ AI: `confirm.title`, chip Đã gửi, thời điểm gửi, địa chỉ đọc từ tọa độ.
9. Hai ngày sau chị mở Mini App. Trang chủ có dòng `home.unread` với một thông báo chưa đọc; tab Thông báo có `notif.progress`.
10. **ĐỈNH.** Một thông báo mới: phản ánh Đã xử lý xong. Chị mở Chi tiết: chip Đã xử lý xong trên nền xanh nhạt, ảnh chị chụp và ảnh hiện trường sau khi dọn đặt cạnh nhau (máy hẹp hoặc chữ lớn thì xếp trên dưới), dòng thời gian đủ bốn mốc. Chị biết đống xà bần đã được dọn mà không phải hỏi ai.

**Nhánh lỗi (edge của UJ-1).** Chị gửi ảnh chụp từ hôm qua khi GPS tắt. B3 không có GPS → Mini App lấy tọa độ EXIF của ảnh đầu tiên có tọa độ (chỉ có với ảnh chọn từ album), hiện thành ghim, nguồn là vị trí trong ảnh → không có EXIF thì `b3.empty` (chạm bản đồ, hoặc Đặt ghim ở giữa bản đồ rồi Dịch ghim, hoặc nhập vị trí vào ô; vị trí nhập do backend kiểm khi gửi) → ghim ngoài phường Hòa Xuân thì Tiếp khóa và có câu giải thích; chạm bản đồ trong phường hoặc Dịch ghim vào trong thì đi tiếp. Từng trạng thái: State Patterns, B3.

### 1a. Lần đầu dùng (chị Lan, chưa có tài khoản)

Frame: F02, F04, F05.

1. Trang chủ trống: `home.empty`.
2. Chị chạm Gửi phản ánh. Mini App mở 2a, không vào B1.
3. 2a: `reg.2a.title` và câu giải thích. Chị chạm Chia sẻ số điện thoại qua Zalo; Zalo hỏi quyền `getPhoneNumber`; chị cho phép. Mini App sang 2b.
4. 2b: dòng số đã nhận (khi đã có), ba dòng tóm tắt nội dung đồng ý. Chị mở dòng gập mở, đọc lướt, thu gọn.
5. **ĐỈNH.** Chị chạm Tôi đồng ý và vào thẳng B1. Không có ô họ tên ở cổng; họ tên sửa ở Hồ sơ (1e). Những lần sau chạm Gửi phản ánh không gặp lại hai màn này.

Nhánh lỗi: chị từ chối chia sẻ số; chị đọc lâu ở 2b nên token số điện thoại hết hạn, và khi chị chạm Tôi đồng ý Mini App về 2a, chia sẻ lại thì đăng ký hoàn tất ngay; chị chạm quay lại khi chưa đồng ý; môi trường bật `SELF_ENTRY`. Cách hiển thị: State Patterns, 2a và 2b; đường quay lại: `consent-block`.

### 1b. Mất mạng lúc gửi (chị Lan, sóng yếu ở bãi đất trống)

Frame: F12, F03.

1. Ở B4 chị chạm Gửi; mạng mất.
2. B4 đổi thành `err.offline-send`, kèm danh sách đã giữ: Loại phản ánh, mô tả, vị trí, ảnh đã tải lên; ảnh chưa tải lên phải chọn lại.
3. Chị chạm Về Trang chủ rồi đóng Mini App.
4. Về nhà, chị mở Mini App. Trang chủ có dòng `home.draft`.
5. Chị chạm Mở lại → B4 với dữ liệu nháp. Nếu thiếu ảnh, Mini App đưa về B2 để chọn lại.
6. **ĐỈNH.** Chị chạm Gửi lại → Xác nhận đã nhận. Chỉ có một phản ánh, dù lần gửi đầu có thể đã tới backend (cùng `Idempotency-Key`).

Nhánh lỗi: backend từ chối vì nghiệp vụ (ngoài phường, Loại phản ánh đã ẩn) thì chị sửa rồi gửi lại; `UPLOAD_EXPIRED` thì về B2 chọn lại ảnh; `CONSENT_REQUIRED` thì qua 2b rồi gửi lại cùng khóa. Cách hiển thị: State Patterns, B4.

### 1c. Sau đỉnh (chị Lan, vừa thấy ảnh sau khi dọn)

Frame: F23, F21.

1. Trên Chi tiết Đã xử lý xong, chị chạm sao thứ tư.
2. Chị chạm Gửi đánh giá.
3. **ĐỈNH.** Khối chấm sao đổi thành `rating.done`; không còn nút.
4. Chị chạm tab Phản ánh: mọi phản ánh của chị, mới nhất trước, mỗi dòng có chip trạng thái.
5. Chị chạm một phản ánh cũ → Chi tiết của phản ánh đó.

Nhánh lỗi: chị không chấm → không bị nhắc. Mất mạng khi gửi đánh giá, hoặc backend trả `ALREADY_EXISTS`: `rating`.

### 1d. Phản ánh khác cần bổ sung, và một phản ánh không được tiếp nhận (chị Lan)

Frame: F20, F25, F26, F27.

1. Thông báo: `notif.ycbs`.
2. Chi tiết: chip Cần bổ sung thông tin, khối `ycbs.title` với nội dung yêu cầu nguyên văn, nút Trả lời.
3. Trả lời Yêu cầu bổ sung: chị gõ hai dòng, thêm một ảnh, chạm Gửi trả lời.
4. **ĐỈNH.** Về Chi tiết: dòng `ycbs.answered` thay khối yêu cầu, chip trở về Đang xử lý. Không có nút bổ sung nào khác.
5. Một phản ánh "Rác tồn đọng" khác có thông báo Không được tiếp nhận. Chi tiết: chip Không được tiếp nhận, Lý do nguyên văn của cán bộ, `detail.closed-final`. Không có nút sửa, rút hay mở lại.

Nhánh lỗi: ảnh tải lỗi trong lúc trả lời, hoặc yêu cầu đã đóng: State Patterns, Trả lời Yêu cầu bổ sung. Chị mở lại phản ánh Không được tiếp nhận sau 90 ngày → vẫn thấy Lý do, Loại phản ánh, Khu vực; không có ảnh, mô tả, vị trí (FR-41).

### 1e. Hồ sơ (chị Lan, đã đăng ký) `[ASSUMPTION]`

Frame: F30.

1. Chị chạm tab Hồ sơ: dòng `profile.no-name` và số điện thoại đã chia sẻ.
2. Chị chạm dòng họ tên, gõ họ tên, lưu. Dòng hiện họ tên mới.
3. Chữ trong Mini App nhỏ với chị. Chị mở mục Cỡ chữ, chọn Lớn (mục này chỉ có khi webview Zalo không theo cỡ chữ hệ thống).
4. **ĐỈNH.** Mọi màn đổi cỡ chữ ngay; lần sau mở Mini App vẫn giữ cỡ đó.

Nhánh lỗi: lưu họ tên khi mất mạng: State Patterns, Hồ sơ. Chị chạm Đổi số điện thoại → 2a; từ chối chia sẻ thì giữ số cũ, về Hồ sơ.

### UJ-8. Chị Mai báo tiếng karaoke lúc nửa đêm, và anh Khoa báo cá chết hàng loạt trên sông

Frame: F28 (anh Khoa).

**Chị Mai:**

1. 23 giờ 20 chị gửi Loại phản ánh "Karaoke, loa kéo", mô tả "hát to quá nửa đêm". Ảnh vẫn bắt buộc với Tiếng ồn.
2. Thông báo Đã tiếp nhận, rồi Đang xử lý. Chị không thấy tên Đơn vị xử lý hay Nhiệm vụ nào (Foundation, Phạm vi dữ liệu).
3. **ĐỈNH.** Khi các Nhiệm vụ được nghiệm thu, thông báo Đã xử lý xong; Chi tiết có cặp ảnh trước/sau và khối chấm sao.

Nhánh lỗi: Đơn vị chủ trì không có Minh chứng đã duyệt → Chi tiết Đã xử lý xong không có ảnh sau, dòng `detail.no-after` `[ASSUMPTION]` (Open Questions 3).

**Anh Khoa** (edge của UJ-8):

1. Anh thấy cá chết nổi dọc một đoạn sông dài. Mở Mini App, chạm Gửi phản ánh.
2. B1: Lĩnh vực "Ô nhiễm nguồn nước", Loại phản ánh "Nước sông, hồ đổi màu, cá chết". Không có khối lưu ý an toàn (không phải Lĩnh vực thí điểm).
3. B2 đến B4, Gửi → Xác nhận đã nhận.
4. Ở phường, Admin đóng Nhóm với lý do "Ngoài thẩm quyền", ghi chú "đã báo tổng đài 1022 của thành phố".
5. Thông báo của anh: phản ánh ngoài thẩm quyền của phường, kèm ghi chú đó.
6. **ĐỈNH.** Chi tiết: chip Ngoài thẩm quyền, câu `closed.fixed`, `closed.prd` với ghi chú "đã báo tổng đài 1022 của thành phố", nút `call.1022`, `detail.closed-final`. Anh biết vì sao phường không xử lý và biết gọi ai.

### UJ-9. Cô Hoa báo bãi rác có kim tiêm và can hóa chất, và không cán bộ nào phải tự dọn

Frame: F29.

1. Cô Hoa dạy mầm non. Cạnh trường có đống rác mới đổ, lẫn bơm kim tiêm và hai can dán nhãn hóa chất.
2. B1: "Rác và vệ sinh môi trường" → "Rác tồn đọng". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn và được đọc lên: không chạm, chụp từ xa, không tự thu dọn.
3. B2: dòng nhắc an toàn ở trên ô Thêm ảnh; cô đứng xa và chụp theo lưu ý. B3, B4, Gửi → Xác nhận đã nhận.
4. AI gắn Cờ nguy hại Chờ xác nhận. Mini App của cô không hiện gì về việc này.
5. Admin xác nhận Cờ. Cô nhận thông báo `hazard.label`, kèm lời khuyên không tự tiếp xúc hay thu dọn.
6. Chi tiết: chip Đang xử lý, nhãn nguy hại, khối nguy hại ngay dưới đầu trang với nút `call.115` và `call.114` xếp một cột.
7. **ĐỈNH.** Cán bộ ghi Kết thúc xử lý nguy hại "hiện trường sạch". Cô nhận thông báo Đã xử lý xong kèm ảnh sau xử lý. Chi tiết: cặp ảnh trước/sau; nhãn nguy hại và khối nguy hại không còn.

Nhánh lỗi: AI nhận nhầm, Cán bộ phụ trách gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính; nhãn và khối biến mất. Kết luận "còn chất thải thông thường" → nhãn nguy hại biến mất, phản ánh vẫn Đang xử lý theo luồng thường.

### Web — Quy ước

Nhân vật và hành trình lấy nguyên từ `prd.md` §3.3 (hư cấu, giả định). Đỉnh của năm hành trình chính đã được chủ dự án duyệt ngày 23/11; các nhánh ở Nhánh phụ là `[ASSUMPTION]` chờ duyệt. Nhánh phụ cố ý không có ĐỈNH đã duyệt; nơi một nhánh có khoảnh khắc cần làm tốt thì ghi **ĐỈNH đề xuất** `[ASSUMPTION]` (UJ-4, UJ-8). Mỗi bước ghi màn (Web-n, bảng màn ở Information Architecture) và component; quy tắc của component không nhắc lại trong bước. Cách hiển thị lỗi và trạng thái: State Patterns.

### Web — UJ-2. Chị Hà duyệt Hàng chờ buổi sáng và chuyển việc cho anh Minh

Hình: W-Mật độ, khung B.

Chị Hà là cán bộ UBND phường làm đầu mối tiếp nhận, giữ tài khoản Admin.

1. Đầu giờ sáng chị mở WRMS trên máy tính, đăng nhập ở Web-1 (`web-login`). Màn đầu là Tổng quan (Web-13; trước Story 10.4 là Hàng chờ). Chị bấm mục Hàng chờ ở `web-menu`, mục có huy hiệu 6; Hàng chờ mở (Web-4, `web-split-view`).
2. Danh sách sắp theo Mức gợi ý. Dòng đầu được chọn sẵn: "Đổ rác, xà bần trái phép", 3 Phản ánh, trong đó có Phản ánh của chị Lan. Khung phải mở sẵn Phản ánh đại diện, dòng `web.label.suggested-priority` "Mức gợi ý: Cao · phát hiện rác xây dựng, rác cồng kềnh". Chị lướt hai Phản ánh còn lại; mỗi lần mở, backend ghi lượt xem (SM-1).
3. Chị bấm ↓ tới một Nhóm mang nhãn "đề xuất gom" rồi bấm Enter để chọn: AI đề xuất gom hai Phản ánh cống nghẹt cách nhau hai con hẻm. Bước Đề xuất gom của `web-action-panel` đặt hai Phản ánh cạnh nhau, có bản đồ nhỏ; chị bấm Bác đề xuất. Nhãn "đề xuất gom" mất.
4. Ở một Nhóm "Rác tồn đọng" có ảnh chụp miệng cống ngập nước, bước Loại phản ánh hiện gợi ý theo Nhãn ảnh: đổi sang "Cống, mương tắc". Chị bấm Đổi Loại; Gợi ý phân luồng của Nhóm được tính lại.
5. Một Phản ánh có ảnh bị gắn cờ vì là ảnh chụp màn hình (bước Ảnh bị gắn cờ, lý do "không phải cảnh thật"). Chị bấm Từ chối Phản ánh… trên Phản ánh đó; `web-modal` `web.modal.reject` có ô lý do bắt buộc; chị gõ lý do rồi bấm Từ chối Phản ánh. Phản ánh rời Nhóm; Nhóm còn Phản ánh khác nên vẫn ở Hàng chờ `[ASSUMPTION]`.
6. Chị chọn lại Nhóm xà bần. Bước cuối của khung là Tiếp nhận và chuyển… (nút chính). `web.modal.receive` liệt kê các Cán bộ phường, không ai được chọn sẵn, Gợi ý phân luồng bên dưới để tham khảo.
7. **ĐỈNH.** Chị chọn anh Minh, cán bộ phường theo dõi mảng vệ sinh môi trường, rồi bấm Tiếp nhận và chuyển. Hộp đóng; dòng xà bần rời danh sách, Hàng chờ còn 5 Nhóm (huy hiệu 6 → 5), Nhóm kế được chọn ngay ở khung phải; `message` `web.msg.received`. Cùng lúc chuông của anh Minh có thêm thông báo "có Nhóm mới". Chị làm tiếp Nhóm sau mà không rời trang.

**Sau đỉnh (anh Minh, cùng buổi sáng).**

8. Anh Minh bấm chuông, chọn thông báo "có Nhóm mới" trong `web-notification-popover`; Chi tiết Nhóm (Web-6) mở.
9. Bước Mức cuối: "Mức gợi ý: Cao" và loại rác AI phát hiện đứng cạnh ô chọn. Anh giữ Cao, bấm Lưu Mức cuối.
10. Bước Phân luồng và giao (`web-routing-table`): theo quy tắc của Lĩnh vực Rác, bảng có sẵn Phòng Kinh tế, Hạ tầng và Đô thị chủ trì, Trung tâm Cung ứng dịch vụ sự nghiệp công phối hợp, và Công an phường phối hợp ngoài hệ thống khi mô tả có từ khóa như "đổ trộm" (`.working/source-digest.md` 3.6). Ở dòng chủ trì, anh chọn anh Tuấn ở ô Người nhận, cán bộ phòng ban phụ trách cố định địa bàn đó. Hạn chót điền sẵn 1 ngày làm việc (Mức cuối Cao); anh sửa thành sau hai ngày. Công ty môi trường dọn, anh Tuấn chỉ cần báo họ rồi chụp Minh chứng, nên anh bỏ chọn các dòng phối hợp `[ASSUMPTION]`; nút thành Giao 1 Nhiệm vụ. Anh bấm Giao 1 Nhiệm vụ.

**Nhánh lỗi (edge của UJ-2).** AI Module lỗi lúc đêm: các Nhóm mới mang nhãn "chưa phân tích", không có Mức gợi ý, xếp như Trung bình (Web-4). Chị Hà vẫn mở Nhóm, xem ảnh, Tiếp nhận và chuyển như thường. Ở Chi tiết Nhóm của anh Minh, ô Mức cuối không điền sẵn và chữ "chưa phân tích" đứng ở chỗ Mức gợi ý; anh tự đặt Mức cuối.

### Web — UJ-9. Cô Hoa báo bãi rác có kim tiêm và can hóa chất, và không cán bộ nào phải tự dọn

Phía Mini App của cô Hoa: § Key Flows, UJ-9.

1. Vài phút sau khi cô Hoa gửi, AI Module nhận diện chất thải y tế và chất thải nguy hại trong ảnh; hệ thống gắn Cờ nguy hại Chờ xác nhận. Ở lần truy vấn kế tiếp, `web-alert-band` hiện trên mọi trang web của chị Hà với `web.band.one`; trình duyệt phát thông báo và âm báo vì chị đã bật ở khối mời. Trình đọc màn hình đọc câu của dải một lần.
2. Chị bấm Xem: Chi tiết Nhóm "Rác tồn đọng" (Web-6) mở thẳng. Ở Hàng chờ, Nhóm này đứng đầu với `web-hazard-tag`.
3. Bước 1 của `web-action-panel` là Cờ nguy hại: các ảnh mang nhãn "nguy hại", "y tế" kèm độ tin cậy. Từ chối Phản ánh… và Đóng Ngoài thẩm quyền… bị khóa với `web.lock.hazard-pending`. Chị xem ảnh: bơm kim tiêm và hai can dán nhãn hóa chất.
4. **ĐỈNH 1.** Chị bấm Xác nhận Cờ…; `web-modal` `web.modal.confirm-hazard-admin` liệt kê Cán bộ phường kèm số Nhóm đang mở, như khi tiếp nhận. Chị chọn anh Minh, bấm Xác nhận Cờ và chuyển. Nhóm được tiếp nhận rồi sang Đang xử lý trong một thao tác; dải Cảnh báo đỏ tắt, vì web hỏi lại ngay sau lệnh; `message` `web.msg.hazard-confirmed`. Cô Hoa nhận thông báo `hazard.label` kèm lời khuyên không tự tiếp xúc hay thu dọn.
5. Anh Minh thấy Nhóm ở Nhóm nguy hại (Web-11) và trong chuông. Ở Chi tiết Nhóm, bước Phân luồng và giao khóa với câu `web.lock.hazard` cho mọi Đơn vị trong hệ thống; dòng phối hợp ngoài hệ thống vẫn giao được (W15). Bước 1 là Kết thúc xử lý nguy hại. Anh phối hợp với Công an phường, tổ dân phố và đơn vị thu gom theo quy trình của phường, ngoài hệ thống.
6. Khi đơn vị thu gom xong, anh ra hiện trường và mở WRMS trên trình duyệt điện thoại (`web-mobile-shell`): nút menu → Nhóm nguy hại → Nhóm "Rác tồn đọng". Chi tiết Nhóm một cột, khung việc đứng trên.
7. Ở bước Kết thúc xử lý nguy hại, anh bấm Chụp ảnh: trình duyệt mở máy ảnh (`capture`) và lấy vị trí; ảnh tải lên như `photo-tile`. Anh chọn kết luận "hiện trường sạch"; nút đổi thành "Ghi Kết thúc: hiện trường sạch", dòng ngay trên nút báo Nhóm sẽ sang Đã xử lý xong và 1 Người gửi được báo (`web.hazard.consequence`).
8. **ĐỈNH 2.** Anh bấm Ghi Kết thúc: hiện trường sạch. Cờ sang Đã xử lý; Nhóm không còn Nhiệm vụ đang mở nên sang Đã xử lý xong; `message` `web.msg.completed` báo đã gửi kết quả cho 1 Người gửi; chip đầu trang đổi thành Đã xử lý xong. Cô Hoa nhận ảnh sau xử lý. Không cán bộ nào phải tự dọn.

**Nhánh lỗi 1 (edge 1: AI đang lỗi, anh Tuấn báo từ hiện trường).**

1. Anh Tuấn được giao một đống xà bần. Anh ra xem hiện trường trước khi gọi Công ty môi trường và thấy một túi kim tiêm. Anh bấm "Báo chất thải nguy hại" kèm ảnh trong app mobile (phía app: Key Flows, Mobile — UJ-9 nhánh 1). Nhiệm vụ sang Tạm dừng, Hạn chót ngừng tính.
2. Trên web của anh Minh, `web-alert-band` bật. Chi tiết Nhóm: dòng Nhiệm vụ của anh Tuấn mang chip Tạm dừng và câu `web.hazard.onhold`; bước 1 Cờ nguy hại có Xác nhận Cờ… và Gỡ Cờ… (gỡ phải có ảnh mới chụp, vì nguồn là Cán bộ phòng ban).
3. Anh Minh xác nhận Cờ trong `web.modal.confirm-hazard`. Nhiệm vụ của anh Tuấn sang Đã thu hồi với lý do "Phát hiện chất thải nguy hại"; anh Tuấn nhận thông báo trên kênh An toàn của app, tiêu đề có "rời hiện trường" (Mobile — UJ-9 nhánh 1 #5; MB25).
4. Sau khi phần nguy hại được thu gom, anh Minh ghi Kết thúc xử lý nguy hại với kết luận "còn chất thải thông thường". Cờ sang Đã xử lý; bước Phân luồng và giao mở lại; Nhóm vẫn Đang xử lý; `message` `web.msg.hazard-closed`.
5. Trên dòng Nhiệm vụ Đã thu hồi, anh bấm Giao lại… (`web.modal.reassign`), chọn anh Tuấn, giữ Hạn chót điền sẵn, bấm Giao lại. Anh Tuấn báo Công ty môi trường đến dọn phần xà bần còn lại, theo luồng thường.

**Nhánh lỗi 2 (edge 2: AI nhận nhầm).** AI nhận nhầm chai nước rỗng là can hóa chất. Chị Hà xem lại ảnh ở bước Cờ nguy hại, bấm Gỡ Cờ…, gõ lý do, chọn một ảnh có sẵn của Phản ánh làm bằng chứng, bấm Gỡ Cờ. Dải tắt, Nhóm thôi đứng đầu Hàng chờ, các khóa mở; `message` `web.msg.hazard-removed`. Người gửi không nhận thông báo vì Cờ chưa từng được xác nhận. Nhóm quay về luồng thường của UJ-2.

### Web — UJ-5. Anh Minh nghiệm thu và cả ba người gửi đều được báo

1. Anh Minh nhận thông báo có Minh chứng nộp lại cho Nhóm xà bần (chuông, `web-notification-popover`). Ở Cần xử lý (Web-8), khối Minh chứng chờ nghiệm thu có dòng Nhiệm vụ của anh Tuấn.
2. Anh bấm dòng; Nghiệm thu (Web-7, `web-compare`) mở toàn màn. Cột Trước: ảnh của ba Phản ánh trong Nhóm. Cột Sau: ảnh của lần nộp gần nhất, kèm thời điểm và vị trí chụp; lần này anh Tuấn đi một mình nên không có dòng Người đi cùng. "Các lần nộp trước (1)" ghi lần bị trả lại vì còn sót nệm cũ, có Người đi cùng là anh Nam (nhánh UJ-3 bên dưới).
3. Anh lật từng ảnh bằng ←/→, so góc bãi trước và sau. Anh đã ghé hiện trường trên đường đi làm; ô Kiểm tra hiện trường (tùy chọn) cho anh ghi chú và thêm ảnh.
4. **ĐỈNH.** Đây là Nhiệm vụ đang mở cuối cùng, nên ngay trên Duyệt có dòng `web.compare.consequence`: "Duyệt xong, Nhóm sang Đã xử lý xong và 3 Người gửi được báo." Anh bấm Duyệt. Nhiệm vụ sang Đã duyệt; Nhóm đủ điều kiện nên sang Đã xử lý xong. Web về Chi tiết Nhóm: chip Đã xử lý xong, Mốc đã trả lời công dân có thời điểm, và `web.msg.completed`: "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi.", vừa là `message` vừa là dòng thông tin dưới đầu trang, ở lại tới khi anh rời màn. Chị Lan và hai người gửi khác nhận thông báo kèm ảnh sau xử lý.

**Nhánh UJ-3 (lần nộp đầu bị trả lại).**

1. Ở lần nộp đầu, anh Minh thấy trên `web-compare` còn sót nệm cũ ở góc bãi.
2. Anh bấm Trả lại…; `web.modal.return` có ô Lý do (bắt buộc); anh gõ "còn sót nệm cũ ở góc bãi", bấm Trả lại. Bấm khi ô trống thì hộp không gửi, hiện `web.err.required-reason` dưới ô.
3. Nhiệm vụ sang Bị trả lại; anh Tuấn nhận thông báo kèm lý do; dòng rời khối Minh chứng chờ nghiệm thu; `message` `web.msg.returned`.
4. Nếu Hạn chót đã qua, Nhiệm vụ quá hạn ngay khi bị trả lại (FR-40); anh bấm Đổi Hạn chót… trên dòng Nhiệm vụ (`web.modal.deadline`), đặt Hạn chót mới ở tương lai, bấm Đổi Hạn chót; anh Tuấn được báo.

### Web — UJ-7. Anh Minh xử lý một nhiệm vụ quá hạn

1. Anh Minh mở Nhiệm vụ (Web-10, `web-table`) và bấm chip "Quá hạn 1" (`web-filter-chips`).
2. Còn một dòng: Nhiệm vụ cống nghẹt giao cho chị Thu, chip Đã giao, chữ "quá hạn" cạnh Hạn chót đã qua một ngày. Chị Thu chưa chấp nhận cũng chưa từ chối. Mục này cũng nằm trong khối "Chờ xét và quá hạn" của Cần xử lý (Web-8).
3. Anh gọi chị Thu không được. Anh bấm dòng; Chi tiết Nhóm (Web-6) mở, dòng Nhiệm vụ của chị Thu được làm nổi `[ASSUMPTION]`.
4. Anh bấm Thu hồi… trên dòng đó; `web.modal.cancel` có ô lý do bắt buộc; anh gõ lý do, bấm Thu hồi. Dòng sang Đã thu hồi; nút Giao lại… hiện trên dòng và nhận tiêu điểm; `message` `web.msg.cancelled`.
5. Anh bấm Giao lại…; `web.modal.reassign` mở sẵn Đơn vị của Nhiệm vụ vừa thu hồi; anh chọn anh Tuấn (kèm số Nhiệm vụ anh Tuấn đang mở), đặt Hạn chót mới, bấm Giao lại.
6. **ĐỈNH.** Anh bấm liên kết quay lại; Nhiệm vụ mở lại với chip "Quá hạn" còn bật. Dòng của chị Thu không còn; chip thành "Quá hạn 0", bảng hiện `web.empty.filter`. Mục quá hạn ở Cần xử lý cũng rời đi. Chị Thu và anh Tuấn nhận thông báo; Người gửi không nhận gì vì trạng thái Nhóm không đổi.

**Nhánh lỗi (edge của UJ-7).** Đúng lúc anh bấm Thu hồi, chị Thu chấp nhận Nhiệm vụ trên app. Lệnh gặp 409: hộp hiện `web.err.invalid-state`, nút chính đổi thành Đóng, chữ lý do anh đã gõ vẫn giữ, trang bên dưới tải lại. Dòng giờ ở Đã nhận, vẫn quá hạn; anh gọi lại chị Thu, hoặc mở lại Thu hồi… với lý do đã giữ.

### Web — UJ-10. Chị Phương xem việc chậm trước buổi giao ban

1. Sáng thứ Hai, trước buổi giao ban, chị Phương (Phó Chủ tịch UBND phường) đăng nhập Web-1 bằng tài khoản Lãnh đạo. Màn đầu là Nhiệm vụ toàn phường (Web-10). Không có dải Cảnh báo đỏ, không có chuông.
2. Mỗi dòng của `web-table`: Nhóm (Loại phản ánh, Khu vực), Đơn vị xử lý, Người nhận, trạng thái, Mốc đã đọc (thời điểm hoặc "chưa đọc"), Mốc đã xử lý (thời điểm hoặc "chưa xử lý"), Đã báo Công ty môi trường (chỉ dòng dọn rác: thời điểm và kênh, hoặc "—"), Hạn chót. Đầu bảng có ba chip kèm số: Chưa đọc, Chưa xử lý, Quá hạn.
3. **ĐỈNH.** Chị bấm chip "Chưa đọc". Trong các dòng còn lại có Nhiệm vụ cống tắc giao từ chiều thứ Sáu, Người nhận chưa mở dù hệ thống đã nhắc (chữ "quá hạn đọc", FR-63). Chị bấm dòng; Chi tiết Nhóm (Web-6) mở chỉ để xem: ảnh hiện trường, lịch sử (`timeline`) với mốc giao chiều thứ Sáu, danh sách Nhiệm vụ với các mốc. Không có nút nào: không tiếp nhận, không giao, không nghiệm thu; `web-action-panel` chỉ có thông tin, không có nút xám.
4. Chị ghi lại Đơn vị và Người nhận, bấm quay lại; bảng vẫn giữ chip "Chưa đọc". Chị tắt chip. Một Nhiệm vụ dọn rác đã ở Đã nhận từ thứ Sáu, nhưng ô Đã báo Công ty môi trường vẫn là "—" (hình: [`web-nhiem-vu.html`](mockups/web-nhiem-vu.html), khung B). Mốc này không bắt buộc và không có chip lọc, nên chị chỉ ghi lại để hỏi (FR-64; Story 9.16). Trong buổi giao ban chị nhắc Trưởng phòng.

**Nhánh lỗi (edge của UJ-10).** Chị mở một Nhóm Đã xử lý xong: `web-action-panel` có dòng Mốc đã trả lời công dân với thời điểm hệ thống báo kết quả cho Người gửi; dòng Nhiệm vụ của Đơn vị chủ trì cũng có mốc này (FR-62).

### Web — Nhánh phụ `[ASSUMPTION]`

Các nhánh dưới phủ những màn và hộp chưa có trong năm hành trình chính `(assumption)`; chờ chủ dự án duyệt. Ba màn quản trị không có hành trình trong PRD (Đơn vị xử lý, Cài đặt, Dữ liệu ẩn) được gắn vào nhánh UJ-6 `[ASSUMPTION]`.

**UJ-4. Anh Minh xét lý do từ chối từ "Cần xử lý".**

1. Anh Tuấn từ chối Nhiệm vụ thông một đoạn cống tắc, vì Đơn vị của anh không có xe hút bùn và thiết bị thông cống. Anh Minh nhận thông báo; ở Cần xử lý (Web-8), khối "Chờ xét và quá hạn" có dòng Người nhận từ chối, chưa xét.
2. Anh bấm Xét lý do từ chối…; `web.modal.decline` hiện Đơn vị, Người nhận, Hạn chót, lý do và thời điểm từ chối.
3. **ĐỈNH đề xuất** `[ASSUMPTION]`. Anh bấm Chấp nhận lý do. Nhiệm vụ đóng, giữ Người nhận từ chối; hộp đổi sang bước Giao lại, mở sẵn Đơn vị đó (Story 7.7). Anh chọn một cán bộ phòng ban khác, bấm Giao lại. Nếu cần Đơn vị khác, anh đóng hộp và thêm Đơn vị ở bước Phân luồng và giao.
4. Dòng rời khối "Chờ xét và quá hạn"; anh Tuấn được báo kết quả xét.

Nhánh lỗi: anh Minh không chấp nhận lý do → Nhiệm vụ về Đã nhận, anh Tuấn phải tiếp tục và được báo kết quả.

**UJ-6. Chị Hà thêm tài khoản cho cán bộ mới; Cán bộ phường mới đổi mật khẩu lần đầu.**

1. Ở Quản trị · Tài khoản (Web-15), chị bấm Tạo tài khoản…; `web.modal.account`: họ tên, tên đăng nhập, vai trò Cán bộ phòng ban, Đơn vị xử lý, mật khẩu ban đầu. Nếu Đơn vị chưa có trong danh mục, chị thêm trước ở Đơn vị xử lý (Web-17).
2. Chị giao thông tin đăng nhập ban đầu cho cán bộ đó ngoài hệ thống. Cán bộ phòng ban dùng app mobile; đăng nhập web sẽ gặp `web.err.wrong-platform`.
3. Cùng buổi, theo đề nghị của anh Minh, chị mở Danh mục (Web-16) và thêm một Loại phản ánh dưới Lĩnh vực Tiếng ồn. Chị mở Quy tắc phân luồng (Web-18): Loại mới chỉ đi Phòng Kinh tế, Hạ tầng và Đô thị khi chưa có quy tắc riêng; chị thêm Đơn vị phối hợp nếu cần.
4. Nếu tài khoản mới là của một Cán bộ phường, lần đầu đăng nhập Web-1 cán bộ chỉ thấy Đổi mật khẩu lần đầu (Web-2), không có menu. Đổi xong thì vào Cần xử lý. Về sau cán bộ tự đổi mật khẩu và sửa họ tên ở Hồ sơ (Web-3); ở đó cũng bật được thông báo trình duyệt.
5. Màn quản trị còn lại: chị mở Cài đặt (Web-19) để xem và sửa setting, ví dụ số ngày làm việc của Hạn chót mặc định; chị mở Dữ liệu ẩn (Web-20) khi cần xem lại một Phản ánh bị từ chối trong 90 ngày, ví dụ khi Người gửi khiếu nại (căn cứ mốc 90 ngày: PRD §14 câu 22), rồi bấm "Mở lại dữ liệu đang ẩn" ở chi tiết Phản ánh (Story 11.8).

**UJ-8. Anh Minh giao ba Nhiệm vụ, có Công an phối hợp ngoài hệ thống; chị Hà đóng Nhóm cá chết của anh Khoa.**

1. Sáng hôm sau, chị Hà tiếp nhận Nhóm "Karaoke, loa kéo" của chị Mai và chuyển cho anh Minh, như UJ-2.
2. Anh Minh mở Chi tiết Nhóm, đặt Mức cuối. Bước Phân luồng và giao có ba dòng chọn sẵn: Phòng Kinh tế, Hạ tầng và Đô thị chủ trì; Phòng Văn hóa - Xã hội phối hợp, lý do loại "Karaoke, loa kéo"; Công an phường phối hợp, mang chữ `web.ext.label`, lý do "gửi lúc 23:20".
3. **ĐỈNH đề xuất** `[ASSUMPTION]`. Anh giữ nguyên gợi ý, chọn Người nhận cho hai dòng của hai phòng; mỗi dòng có Hạn chót điền sẵn 10 ngày làm việc. Dòng Công an không có ô người. Anh bấm Giao 3 Nhiệm vụ; `message` `web.msg.assigned`. Nếu anh quên chọn Người nhận ở dòng Phòng Văn hóa - Xã hội, web không giao dòng nào: ô đó hiện `web.err.need-assignee`, trên nút là `web.err.form-summary`, tiêu điểm về ô thiếu.
4. Anh gọi trực ban Công an phường, rồi bấm Ghi đã báo… trên dòng Công an; trong `web.modal.ext-notified` anh chọn thời điểm 8:10, kênh "gọi điện", ghi chú "đã báo công an lúc 8:10". Nhiệm vụ sang Đã nhận; ô mốc của dòng hiện `web.ext.notified`.
5. Ba ngày sau công an báo đã nhắc chủ quán. Anh bấm Ghi kết quả… (`web.modal.ext-result`), gõ ghi chú; Nhiệm vụ của Công an sang Đã duyệt. Khi hai Nhiệm vụ còn lại được nghiệm thu (như UJ-5), Nhóm sang Đã xử lý xong và chị Mai được báo.
6. **Anh Khoa (edge).** Ở Hàng chờ, chị Hà mở Nhóm "Nước sông, hồ đổi màu, cá chết" và thấy việc vượt thẩm quyền của phường. Chị bấm Đóng Ngoài thẩm quyền…; `web.modal.close` có lý do cố định "Ngoài thẩm quyền" và ô ghi chú tùy chọn; chị gõ "đã báo tổng đài 1022 của thành phố", bấm Đóng Nhóm. Nhóm rời Hàng chờ, sang Ngoài thẩm quyền; anh Khoa nhận thông báo kèm ghi chú (§ Key Flows, UJ-8).

**Gộp và tách Nhóm (nhánh UJ-2; FR-14).**

1. Ở Hàng chờ, chị Hà thấy một Nhóm "Đổ rác, xà bần trái phép" mới, một Phản ánh, cùng bãi đất với Nhóm xà bần đã chuyển cho anh Minh. Khung phải có danh sách Nhóm đang mở trong bán kính 100 m (FR-13; bán kính là `[ASSUMPTION]`).
2. Chị bấm Gộp vào Nhóm khác…; `web.modal.merge` liệt kê các Nhóm đang mở lân cận, kể cả Nhóm ở Received, In Progress. Chị chọn Nhóm của anh Minh, bấm Gộp. Nhóm nguồn rời Hàng chờ và không hiện ở đâu nữa; Phản ánh nhận trạng thái của Nhóm đích; Gợi ý phân luồng của Nhóm đích được tính lại.
3. Ở Tất cả Nhóm (Web-5), chị mở một Nhóm đã chuyển và thấy một Phản ánh bị gom nhầm. Chị bấm Tách khỏi Nhóm… trên Phản ánh đó (`web.modal.split`): Phản ánh thành Nhóm mới ở Chờ tiếp nhận và về Hàng chờ. Người gửi của Phản ánh đó chưa có loại thông báo cho việc này (Open Questions 4).

**Yêu cầu bổ sung (phía web của nhánh 1d).**

1. Ở Chi tiết Nhóm "Nước thải xả ra kênh, mương" (Đang xử lý), anh Minh thấy ảnh chưa rõ chỗ xả. Trên Phản ánh đó anh bấm Gửi Yêu cầu bổ sung…; `web.modal.ycbs` có ô nội dung cần hỏi; anh gõ câu hỏi, bấm Gửi yêu cầu.
2. Dưới Phản ánh hiện `web.ycbs.open`. Người gửi thấy `notif.ycbs` trong Mini App (§ Key Flows, 1d).
3. Người gửi trả lời bằng chữ và ảnh; anh Minh nhận thông báo (FR-34). Hôm đó nhiều thông báo, nên anh bấm "Xem tất cả" ở Popover, tìm dòng trên Thông báo (Web-12) và bấm mở Nhóm. Dưới Phản ánh: câu trả lời, ảnh và thời điểm thay cho dòng đang chờ.

**Xác minh hiện trường trước khi giao.**

1. Một Nhóm "Cống, mương tắc" vừa được chuyển cho anh Minh (Đã tiếp nhận). Trước khi giao, anh ghé hiện trường, mở Nhóm của tôi (Web-9) trên trình duyệt điện thoại và chọn Nhóm.
2. Bước 1 Xác minh hiện trường (tùy chọn): anh gõ ghi chú, bấm Chụp ảnh hai lần (`capture`), bấm Lưu xác minh.
3. Bước thu thành một dòng kết quả; Cán bộ phòng ban sẽ thấy kết quả này ở chi tiết Nhiệm vụ (Story 7.2). Anh đặt Mức cuối và giao ngay trên điện thoại, hoặc về văn phòng làm tiếp.

**Anh Minh gỡ Cờ tại hiện trường trên điện thoại (Story 12.17, 12.18).**

1. Anh Tuấn báo chất thải nguy hại từ app mobile vì thấy hai can lạ ở bãi xà bần; Nhiệm vụ của anh sang Tạm dừng, dải Cảnh báo đỏ bật trên web của anh Minh. Nguồn Cờ là Cán bộ phòng ban, nên gỡ Cờ phải có ảnh mới chụp tại hiện trường.
2. Anh Minh ra hiện trường, mở WRMS trên trình duyệt điện thoại (`web-mobile-shell`), mở Nhóm từ dải. Hai can là can dầu ăn rỗng.
3. Ở bước Cờ nguy hại, anh bấm Gỡ Cờ…; biểu mẫu mở ngay trong bước. Anh gõ lý do, bấm Chụp ảnh (`capture`); trình duyệt lấy vị trí, nút ghi khóa với `web.lock.locating` tới khi có vị trí. Hạn chót của Nhiệm vụ Tạm dừng đã qua, nên biểu mẫu đòi Hạn chót mới; anh đặt sau hai ngày.
4. Anh bấm Gỡ Cờ. Cờ sang Đã gỡ, dải tắt; Nhiệm vụ của anh Tuấn về Đã nhận với Hạn chót mới; `message` `web.msg.hazard-removed`. Người gửi không được báo vì Cờ chưa từng được xác nhận. Cờ ở Đã xác nhận thì gỡ giống vậy, chỉ Cán bộ phụ trách gỡ được (PRD §4.1), và Người gửi nhận thông báo đính chính (§ Key Flows, UJ-9).

Nhánh lỗi: trình duyệt chặn máy ảnh → `web.err.camera-blocked` kèm đường đi cài đặt; sóng yếu lúc gửi → `inline-message` + Thử lại, ảnh và lý do giữ nguyên, tải lại trang vẫn khôi phục từ nháp (State Patterns, Ảnh chụp trên điện thoại; Interaction Primitives, Nháp).

**Chị Hà quyết định Ảnh bị gắn cờ ở Nhóm đã chuyển (FR-15; chốt 22/11).**

1. Ở Tất cả Nhóm (Web-5), chị bật lọc "có Ảnh bị gắn cờ chờ quyết định". Còn một dòng: Nhóm "Đổ rác, xà bần trái phép" ở Đang xử lý, do anh Minh phụ trách; một Phản ánh mới gộp vào có ảnh bị gắn cờ "lặp lại".
2. Chị mở Chi tiết Nhóm. Khung của Admin chỉ có bước Ảnh bị gắn cờ (cùng Tách, Gộp, Chuyển lại quyền phụ trách); không có Mức cuối, không giao.
3. Chị xem ảnh cạnh ảnh gốc, bấm Loại ảnh. Ảnh rời Nhóm, không còn ở cột Trước của `web-compare`; dòng rời bộ lọc; `message` `web.msg.saved`.

Các việc còn lại chưa có nhánh riêng (chuyển lại quyền phụ trách, gắn Cờ nguy hại tay, Cán bộ phụ trách Đóng Ngoài thẩm quyền, Sửa Loại phản ánh, Đổi Hạn chót) đi theo các bảng Chi tiết Nhóm theo trạng thái (State Patterns) và các hộp ở Copy Deck.

**Dashboard và Bản đồ** (danh sách chỉ số chưa chốt: W11).

- **Chị Phương, trước giao ban tháng (nhánh UJ-10).** Chị mở Tổng quan (Web-13): `web-stat-card` số Nhóm theo trạng thái trong tháng; `web-chart` "Tỷ lệ đúng hạn theo Đơn vị xử lý", giá trị phần trăm in trên từng cột. Chị bấm một `web-stat-card` để mở Tất cả Nhóm đã lọc. Rồi chị mở Bản đồ (Web-14), chọn khoảng thời gian tháng trước, xem các điểm theo Khu vực Hòa Xuân, Hòa Châu, Hòa Phước. Không có nút ghi nào.
- **Chị Hà, số liệu đo (FR-38).** Chị xem Tổng quan toàn phường, rồi mở Quản trị · Xuất số liệu (Web-21), chọn bộ số liệu SM-1 và khoảng thời gian, bấm Xuất CSV; trình duyệt tải file về.
- **Anh Minh, sắp tuyến đi kiểm tra.** Anh mở Bản đồ (Web-14): chỉ có điểm của các Nhóm mình phụ trách. Anh lọc trạng thái Đang xử lý, nhìn các điểm gần nhau để sắp tuyến đi kiểm tra hiện trường; bấm một điểm mở Chi tiết Nhóm. Ở Tổng quan anh xem số liệu của các Nhóm mình.

### Mobile — Quy ước

- *Nhân vật*: lấy nguyên từ `prd.md` §3.3 (hư cấu, giả định): anh Tuấn, chị Thu (Cán bộ phòng ban), anh Minh (Cán bộ phụ trách), chị Lan (Người gửi).
- *Trạng thái duyệt*: Đỉnh của UJ-3 và UJ-9 nhánh 1 đã được chủ dự án duyệt ngày 23/11 (`.working/journeys-flutter.md`). UJ-4 đã được duyệt; nhánh không chấp nhận lý do là Edge case nguyên văn PRD, chỉ phần chi tiết là `[ASSUMPTION]` (Sổ giả định A33). Danh sách nhánh của chị Thu và bảy nhánh phụ đã được chủ dự án duyệt (memlog 23/11); chi tiết từng bước vẫn là `[ASSUMPTION]` (Sổ giả định A33); nơi chúng có khoảnh khắc cần làm tốt thì ghi **ĐỈNH đề xuất** `[ASSUMPTION]` (Sổ giả định A33), như phần Web.
- *Cách đọc bước*: mỗi bước ghi màn (Mobile-n) và component; bước của anh Minh nằm trên Web (phần Web của Key Flows). Bối cảnh (Foundation, Hai bối cảnh dùng) ghi ở đầu mỗi hành trình. Tiêu đề thông báo trong ngoặc kép là ví dụ, do backend đặt (Story 9.7). Cách hiển thị lỗi và trạng thái: State Patterns.

### Mobile — UJ-3. Anh Tuấn báo Công ty môi trường dọn, chụp minh chứng và bị trả lại một lần

Văn phòng rồi hiện trường. Phía Web: phần Web của Key Flows, UJ-2 #10 (anh Minh giao) và UJ-5 (anh Minh nghiệm thu, nhánh UJ-3).

1. 8:10 sáng, anh Tuấn ngồi ở văn phòng Đơn vị của mình. Anh phụ trách cố định một địa bàn. Điện thoại báo "Nhiệm vụ mới" trên kênh Nhiệm vụ; màn khóa chỉ có tiêu đề.
2. Anh bấm thông báo; app mở thẳng Mobile-6 chồng lên Cần xử lý, Mốc đã đọc được ghi (hình Mobile-6: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html)). `mobile-detail-section`: ảnh trước của chị Lan, ghim trên bản đồ, Hạn chót sau hai ngày.
3. Anh bấm "Nhận Nhiệm vụ" ở `mobile-action-bar`. Chip sang Đang xử lý, `snackbar` `mobile.msg.accepted`, thanh đổi sang "Nộp Minh chứng…". Chị Lan được báo phản ánh đang được xử lý. Khối Công ty môi trường hiện dòng `web.label.env-notice` "—", nút "Gọi Công ty môi trường" và liên kết "Ghi đã báo…".
4. Anh bấm "Gọi Công ty môi trường"; màn quay số của điện thoại mở sẵn số. Anh báo họ đến dọn bãi xà bần. Quay lại app, hộp `mobile.modal.env-notified` hỏi "Đã báo được chưa?"; anh chọn "Đã báo". `mobile-notice-sheet` mở với kênh "gọi điện" chọn sẵn; anh bấm "Ghi đã báo". Dòng đổi thành "08:20 · gọi điện", theo giờ server (FR-64; Story 9.15).
5. Chiều hôm sau, 24 giờ trước Hạn chót, có thông báo "Nhiệm vụ sắp quá hạn" (`TASK_DUE_SOON`). Ở Cần xử lý (Mobile-4), dòng của Nhiệm vụ đứng đầu với nhãn "sắp quá hạn". Hình Cần xử lý: [`mobile-can-xu-ly.html`](mockups/mobile-can-xu-ly.html).
6. Công ty môi trường dọn xong. Anh Tuấn cùng anh Nam, một đồng nghiệp cùng phòng, ra hiện trường. Anh bấm "Nộp Minh chứng…". Lần đầu, Mobile-14 giải thích vì sao cần máy ảnh và vị trí (`mobile.perm.camera`); anh bấm Tiếp tục và cho phép. Mobile-8 (`mobile-camera`) hiện `mobile.gps.ok`; anh chụp ba ảnh rồi bấm Xong. Hình: [`mobile-camera.html`](mockups/mobile-camera.html).
7. Mobile-9 (`mobile-evidence-review`): anh ghi chú ngắn. Ở mục Người đi cùng (`mobile-companion-picker`), anh chọn anh Nam. Anh bấm "Nộp Minh chứng". Sóng yếu, lệnh không tới: `snackbar` `mobile.msg.queued`; Mobile-6 hiện khối `mobile-pending-evidence` "Minh chứng chờ gửi", dòng ở Cần xử lý có cùng nhãn. Anh cất máy. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung A và B.
8. **ĐỈNH.** Mười lăm phút sau, lên xe có sóng, app tự gửi Minh chứng đang chờ (MB1). Khi anh mở máy, Mobile-6 báo `mobile.msg.evidence-sent`, khối chờ gửi không còn, chip đổi sang Chờ nghiệm thu. Anh biết Minh chứng đã tới mà không phải nộp lại hay gọi ai. Hình: [`mobile-minh-chung-cho-gui.html`](mockups/mobile-minh-chung-cho-gui.html), khung C.
   - Nếu MB1 trả lời "chỉ gửi khi app ở tiền cảnh": ĐỈNH xảy ra lúc anh mở app trên xe; khối chờ gửi sang đang gửi rồi biến mất, `mobile.msg.evidence-sent`, chip đổi.
   - Nếu MB1 trả lời "chỉ gửi khi bấm": ĐỈNH là anh bấm Thử lại ở `mobile-pending-evidence` trên xe và thấy cùng kết quả.
9. Hôm sau có thông báo "Nhiệm vụ bị trả lại" (`TASK_RETURNED`). Anh mở Mobile-6: khối lý do đứng đầu với `mobile.detail.reason`, lý do nguyên văn của anh Minh là còn sót nệm cũ ở góc bãi. Chip Bị trả lại; nút "Nộp Minh chứng…" hiện lại; khối Công ty môi trường có lại nút gọi.
10. Anh gọi lại Công ty môi trường từ khối đó, chọn "Đã báo" và ghi thêm một lần; dòng hiện lần mới nhất. Khi họ dọn nốt, anh ra chụp ở Mobile-8, nộp ở Mobile-9 (lần này có sóng, gửi ngay). Anh đi một mình nên mục Người đi cùng để trống. Chip sang Chờ nghiệm thu, Nhiệm vụ rời Cần xử lý.
11. Anh Nam không thấy Nhiệm vụ trên app của mình và không nhận thông báo nào, vì Nhiệm vụ không chuyển sang Tạm dừng (Story 8.8, 12.9).
12. Sau khi anh Minh duyệt trên Web (UJ-5), Nhiệm vụ hiện Đã duyệt ở Tất cả Nhiệm vụ (Mobile-5). Không có thông báo cho bước này (mâu thuẫn F-4 của source-digest-flutter; MB11).

**Nhánh lỗi (edge của UJ-3).**

- Sóng mất tới cuối ngày và anh tắt hẳn app: nháp còn trên máy (Story 8.2); sáng hôm sau mở app, app tự gửi, hoặc anh bấm Thử lại ở `mobile-pending-evidence`.
- Ở bãi, định vị của điện thoại tắt: Mobile-8 khóa nút chụp với `mobile.err.location-off` và `mobile.gps.none-evidence`; anh bật định vị ở cài đặt rồi chụp.
- Nháp đang chờ mà Nhiệm vụ sang Tạm dừng vì Cờ nguy hại từ nguồn khác: lệnh gửi gặp 409, khối thành kẹt (`mobile.pending.stuck`), app không tự gửi lại (nhánh Nháp kẹt).
- App đã bị tắt; tới bãi không có sóng, anh mở app: Cần xử lý và Mobile-6 hiện bản đọc trên máy với `mobile.offline.stale`; anh vẫn chụp và nộp, Minh chứng vào hàng đợi (State Patterns, Quy tắc chung; MB24).
- Cấu hình chưa có số của Công ty môi trường: khối không có nút gọi. Anh gọi bằng danh bạ trong máy, rồi bấm "Ghi đã báo…" và chọn kênh "gọi điện" (Edge case của PRD UJ-3).
- Anh Nam vừa bị khóa tài khoản khi Minh chứng còn chờ gửi: lệnh nhận 400 vì Người đi cùng; khối chờ gửi hiện `mobile.pending.companion`. Anh bấm `mobile.btn.drop-companion`; Minh chứng đi ngay, không phải chụp lại (`mobile-companion-picker`) `[ASSUMPTION]` (Sổ giả định A52).

### Mobile — UJ-4. Anh Tuấn từ chối một nhiệm vụ không đúng chuyên môn

Văn phòng. Phía Web: phần Web của Key Flows, nhánh UJ-4.

1. Ở văn phòng, anh Tuấn nhận "Nhiệm vụ mới": thông một đoạn cống tắc.
2. Anh đọc Mobile-6: Đơn vị của anh không có xe hút bùn hay thiết bị thông cống.
3. Anh bấm "Từ chối…"; Mobile-7 (`mobile-decline-sheet`) mở, nút "Gửi lý do từ chối" khóa với `web.err.required-reason` khi ô trống. Anh gõ lý do, bấm gửi. Sheet đóng, chip sang Chờ xét từ chối, `snackbar` `mobile.msg.declined`; Nhiệm vụ rời Cần xử lý.
4. **ĐỈNH đề xuất** `[ASSUMPTION]` (Sổ giả định A33). Anh Minh xét trên Web và chấp nhận lý do. Anh Tuấn nhận thông báo kết quả xét (`TASK_DECLINE_REVIEWED`); ở Tất cả Nhiệm vụ (Mobile-5), Nhiệm vụ hiện Đã từ chối, Mobile-6 rút gọn còn lý do. Anh không phải nhận việc ngoài chuyên môn.
5. Nhánh không chấp nhận lý do (Edge case của PRD): anh Minh không chấp nhận. Nhiệm vụ về Đang xử lý và trở lại Cần xử lý. Chi tiết `[ASSUMPTION]` (Sổ giả định A33): cùng Hạn chót, khối lý do ở Mobile-6 có `mobile.detail.decline-kept` (MB16). Anh làm tiếp như UJ-3 từ bước Nộp Minh chứng (#6); cống tắc không thuộc Lĩnh vực thí điểm nên không có khối Công ty môi trường.

Nhánh lỗi: mất mạng lúc gửi lý do → `mobile.err.offline-action` trong sheet, chữ giữ, anh gửi lại khi có sóng. Anh Minh thu hồi đúng lúc anh Tuấn gửi → 409, Mobile-6 tải lại với `mobile.err.invalid-state`.

### Mobile — UJ-9 nhánh 1. Anh Tuấn gặp kim tiêm ở bãi xà bần

Hiện trường. Phía Web: phần Web của Key Flows, UJ-9, nhánh lỗi 1.

1. Anh Tuấn được giao một đống xà bần. Anh ra xem hiện trường trước khi gọi Công ty môi trường, và thấy một túi kim tiêm lẫn trong đống.
2. Trên Mobile-6, anh bấm "Báo chất thải nguy hại…" (`mobile-hazard-button`), nút đứng ngay dưới đầu màn, trước khối lý do, tách khỏi thanh đáy (hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html), khung A).
3. Mobile-8 mở ở chế độ báo nguy hại, dải trên cùng nhắc `mobile.hazard.distance`; anh đứng xa, bấm 2× và chụp một ảnh. Máy chưa có vị trí nhưng vẫn chụp được, ảnh ghi `mobile.hazard.no-location` (MB3). Ở Mobile-10, anh gõ ghi chú (bắt buộc), đọc dòng `mobile.hazard.consequence`, bấm "Báo chất thải nguy hại" (`mobile.btn.hazard-submit`).
4. **ĐỈNH.** Ngay khi anh bấm gửi, kể cả lúc chưa có sóng, Mobile-6 hiện dải đỏ `mobile-hazard-band` "Dừng xử lý, không tiếp xúc chất thải" ngay dưới thanh đầu trang, dòng sau "Rời hiện trường."; mọi nút thao tác biến mất, kể cả nút báo nguy hại và "Nộp Minh chứng…" (memlog 23/11). Tiêu điểm TalkBack vào dải, đọc `mobile.sr.onhold`. Anh biết phải dừng mà không cần đọc thêm. Nhiệm vụ dọn rác nên dải có thêm dòng `mobile.hazard.call-stop` và nút gọi; anh chưa gọi Công ty môi trường nên bỏ qua. Hình: [`mobile-chi-tiet.html`](mockups/mobile-chi-tiet.html), khung B. Bãi mất sóng thì dải có thêm dòng `mobile.label.pending-hazard` và khối chờ gửi ghi `mobile.hazard.queued`; app tự gửi khi có mạng, báo nguy hại đi trước Minh chứng nếu có (MB2). Báo cáo tới backend thì Hạn chót ngừng tính.
5. Anh Minh xác nhận Cờ trên Web. Nhiệm vụ sang Đã thu hồi với lý do `web.hazard.cancel-reason`; điện thoại của anh Tuấn kêu trên kênh An toàn — chất thải nguy hại (`TASK_CANCELLED`, tiêu đề có "rời hiện trường"; memlog 23/11; MB25). Dải giữ, chữ đổi thành `mobile.hazard.leave`; TalkBack đọc `mobile.sr.cancelled-hazard`.
6. Sau khi phần nguy hại được thu gom, anh Minh ghi Kết thúc "còn chất thải thông thường" và giao lại. Anh Tuấn nhận "Nhiệm vụ mới" cho phần xà bần còn lại và làm theo UJ-3: báo Công ty môi trường đến dọn.

**Nhánh lỗi (edge của UJ-9 nhánh 1).**

- Người nhận của Nhiệm vụ khác cùng Nhóm (Đơn vị phối hợp) thấy kim tiêm trước và báo từ Mobile-6 của mình: Nhiệm vụ của anh Tuấn cũng sang Tạm dừng và anh nhận `TASK_ON_HOLD`.
- Anh Minh ra hiện trường, thấy không phải chất thải nguy hại và gỡ Cờ (phần Web, nhánh "Anh Minh gỡ Cờ tại hiện trường"): anh Tuấn nhận `TASK_RESUMED`; dải mất; Nhiệm vụ về Đang xử lý với Hạn chót mới.
- Anh đang chụp Minh chứng ở Mobile-8 thì Người nhận của Nhiệm vụ khác cùng Nhóm báo kim tiêm: Mobile-8 đóng, ảnh giữ thành nháp kẹt, app về Mobile-6 với dải đỏ (Interaction Primitives, Báo chất thải nguy hại).
- App bị tắt, mở lại ở bãi không có sóng: Mobile-6 mở từ bản đọc trên máy, nút báo nguy hại vẫn có; bấm gửi thì dải đỏ hiện ngay (MB24).
- Minh chứng đã nộp, Nhiệm vụ ở Chờ nghiệm thu; anh Tuấn quay lại bãi và thấy kim tiêm: không có nút báo, Mobile-6 hiện `mobile.hazard.safety` (MB26).
- Edge case 3 của PRD UJ-9: anh Tuấn đã báo Công ty môi trường đến dọn một bãi rác và đang ở trụ sở phường. Chị Hà gộp vào Nhóm một Phản ánh mới có ảnh can hóa chất và đang có Cờ nguy hại Chờ xác nhận. Nhiệm vụ của anh sang Tạm dừng; điện thoại kêu trên kênh An toàn với tiêu đề an toàn cố định `mobile.hazard.leave`; dòng thông báo trong app có câu `mobile.hazard.call-stop` kèm số (Story 9.15; AD-10 quy tắc 5). Anh bấm thông báo; Mobile-6 mở với dải đỏ, dòng `mobile.hazard.call-stop` và nút `mobile.btn.call-env`. Anh bấm nút gọi trên dải và báo họ dừng. App không hỏi `mobile.modal.env-notified`, không ghi mốc (FR-64; Story 12.10).

### Mobile — Nhánh văn phòng (phía app của UJ-7). Chị Thu bỏ lỡ một Nhiệm vụ `[ASSUMPTION]`

Văn phòng. Phía Web: phần Web của Key Flows, UJ-7.

1. Chiều thứ Sáu, chị Thu đang họp ở văn phòng. Điện thoại báo "Nhiệm vụ mới": cống nghẹt. Chị chưa mở.
2. Ở Cần xử lý, dòng của Nhiệm vụ có chấm chưa đọc và chip Chờ nhận.
3. Bốn giờ sau, có nhắc "Nhiệm vụ chưa đọc" (`TASK_UNREAD_REMINDER`; FR-63). Chị vẫn chưa mở.
4. Quá Hạn chót: dòng có nhãn "quá hạn" và đứng đầu Cần xử lý (sau Nhiệm vụ Tạm dừng nếu có).
5. **ĐỈNH đề xuất** `[ASSUMPTION]` (Sổ giả định A33). Anh Minh thu hồi trên Web. Chị Thu nhận "Nhiệm vụ bị thu hồi" (`TASK_CANCELLED`, kênh Nhiệm vụ); Mobile-6 rút gọn, khối lý do `mobile.detail.reason` ghi "Đã thu hồi" và lý do của anh Minh, câu `mobile.detail.closed`. Nhiệm vụ rời Cần xử lý. Chị biết việc đã chuyển cho người khác và vì sao.

Nhánh lỗi: chị bấm "Nhận Nhiệm vụ" đúng lúc anh Minh thu hồi. Lệnh gặp 409; app hiện `mobile.err.invalid-state` (hoặc `message` của backend) và tải lại Mobile-6 ở Đã thu hồi.

### Mobile — Nhánh phụ `[ASSUMPTION]`

Các nhánh dưới phủ các màn chưa có trong bốn hành trình trên. Danh sách nhánh đã được chủ dự án duyệt (memlog 23/11); chi tiết bước là giả định (Sổ giả định A33).

**Lần đầu đăng nhập (UJ-6 phía app).** Cán bộ phòng ban mới, ở văn phòng.

1. Đăng nhập ở Mobile-1 bằng thông tin Admin giao ngoài hệ thống.
2. Tài khoản có cờ phải đổi mật khẩu: Mobile-2 không có nút quay lại; đổi xong, `mobile.msg.password`.
3. Mobile-3 (`mobile.perm.notif`): bấm Tiếp tục, Android hỏi quyền thông báo, cho phép.
4. Cần xử lý trống: `web.empty.tasks`.

**Đăng nhập nhầm.** Một cán bộ có tài khoản web đăng nhập app.

1. Mobile-1, bấm Đăng nhập.
2. Backend trả `WRONG_PLATFORM`; app hiện `message` của backend, hoặc `mobile.err.wrong-platform`; ở lại Mobile-1.

**App cũ.**

1. Đội dự án nâng phiên bản app tối thiểu (ví dụ khi thêm một loại thông báo; Story 9.1).
2. Anh Tuấn mở app; request đầu tiên nhận 426; Mobile-13 chặn mọi thao tác, kể cả báo chất thải nguy hại, với `mobile.update.title`, `message` của backend, câu an toàn `mobile.hazard.safety`, `mobile.update.body` và `mobile.update.drafts`. Nháp của anh vẫn trên máy.
3. Anh liên hệ Admin của phường để nhận APK mới (MB8), cài đè (không gỡ app), bấm Thử lại; hàng đợi gửi tiếp.

**Nháp kẹt.**

1. Anh Tuấn có Minh chứng chờ gửi; trong lúc đó anh Minh thu hồi Nhiệm vụ.
2. Khi có mạng, lệnh gửi gặp 409. `mobile-pending-evidence` thành kẹt: `mobile.pending.stuck`, không tự gửi lại; dòng ở Cần xử lý giữ nhãn `mobile.label.pending` với chip Đã thu hồi.
3. Anh bấm `mobile.btn.discard-draft`; `modal` `mobile.modal.discard-draft`; anh bấm Bỏ. Nháp bị xóa, dòng rời Cần xử lý (C-13).

**Hết phiên hoặc bị khóa.**

1. Phiên của chị Thu đã hết; điện thoại báo "Nhiệm vụ mới".
2. Chị bấm thông báo; app mở Mobile-1 với `mobile.err.session`.
3. Đăng nhập xong, app mở thẳng Mobile-6 của Nhiệm vụ đó (Story 9.7). Tài khoản bị Admin khóa thì Mobile-1 hiện `web.err.account-locked`.

**Đọc lại thông báo.** Anh Tuấn về văn phòng.

1. Tab Thông báo có huy hiệu 3 (`sr.tab-notif`).
2. Mobile-11: "Nhiệm vụ bị trả lại" và hai thông báo chưa đọc khác, mỗi dòng có chấm và chữ đậm.
3. Anh bấm một dòng; thông báo được đánh dấu đã đọc, Mobile-6 mở. Lý do trả lại chỉ có ở Mobile-6, không có trong thông báo (mâu thuẫn F-12 của source-digest-flutter).

**Đổi máy.** Chị Thu sắp đổi điện thoại.

1. Hồ sơ (Mobile-12) → "Đổi mật khẩu…" → Mobile-2: mật khẩu cũ, mật khẩu mới, nhập lại → `mobile.msg.password`, về Hồ sơ.
2. Chị bấm Đăng xuất. Không còn nháp nên không có hỏi lại; app xóa phiên, token thông báo và bản đọc trên máy, về Mobile-1. Máy cũ không nhận thông báo nữa.
3. Trên máy mới chị cài APK, đăng nhập ở Mobile-1, qua Mobile-3, vào Cần xử lý.

## Inspiration & Anti-patterns

- **Cổng Dịch vụ công quốc gia** (https://vpcp.dichvucong.gov.vn/p/home/dvc-trang-chu.html). **Lấy:** tông ấm (đỏ gạch, nâu cam, nền kem); cách chia danh mục có icon nét mảnh, áp cho chọn Lĩnh vực/Loại phản ánh. **Không lấy:** Quốc huy, logo, hoa văn nguyên bản; dải đỏ phủ mảng đầu trang (hướng A, không chọn).
- **Apple Human Interface Guidelines.** **Lấy:** nguyên tắc rõ ràng, tiết chế, phân cấp, khoảng trắng, vùng chạm từ 44pt. **Không lấy:** hình thức iOS trên Android.
- **Zalo** và **Cổng thông tin Đà Nẵng** (https://danang.gov.vn/vi/trang-chu). **Không lấy:** màu xanh Zalo và giao diện trò chuyện; xanh dương chủ đạo, logo, biểu trưng của Cổng Đà Nẵng. Mini App phải có cá tính riêng của chính quyền phường.
- **Bị loại** (ngoài bảng Do/Don't): thông báo đẩy (không có ở v1); hiển thị phản ánh của người khác (FR-31); sửa hay rút phản ánh sau khi gửi (ngoài MVP); xin quyền không giải thích.

### Web

- **Apple Human Interface Guidelines cho máy tính** (`.working/hig-web-notes.md`). **Lấy:** sidebar tối đa hai cấp, thu gọn được, không ẩn mặc định; split view có dòng đang chọn sáng liên tục; bảng bấm tiêu đề để sắp, nền dòng xen kẽ cho bảng nhiều cột; nút chính cuối hàng nhận Enter, Hủy đầu hàng, nút phá hủy không bao giờ là nút chính, "…" khi nút mở hộp hay màn khác; hộp cảnh báo dùng tiết kiệm, không cảnh báo lúc mở web, Esc đóng hộp; tiêu đề trang ngắn; biểu đồ có ý chính ở tiêu đề, cột gốc 0, nhãn đọc nêu giá trị; tránh thành phần tự biến mất. **Không lấy:** cỡ chữ 13pt và điều khiển 28pt của macOS (Web dùng phương án B của W-Mật độ); hình thức cửa sổ macOS; kéo vạch chia và kéo mép cột (Ant Design không có bàn phím cho hai việc này; Accessibility Floor, Bàn phím đủ).
- **Ant Design 6** (`.working/antd6-notes.md`). **Giữ mặc định:** hành vi và bàn phím của `Modal`, `Drawer`, `Select`, `Form` (trừ câu lỗi, lấy từ Copy Deck). **Bổ sung cho mặc định:** `Popover` thông báo, `Table`, `Menu`, `Button` bị khóa, `DatePicker` (cách làm ở Ràng buộc và Đọc của từng component). **Không dùng:** `Splitter`, `Segmented`. **Ghi đè qua theme:** `DESIGN.md` § Components, tiểu mục Web. **Tự dựng:** `web-alert-band` (`Alert` không có nền đặc), `web-page-header`, `web-action-panel`, nền dòng xen kẽ của bảng (`rowClassName`).
- **Cổng Dịch vụ công quốc gia** (đã lấy cho Mini App): Web giữ cùng tông ấm và giọng hành chính, không thêm họa tiết.
- **Bị loại:**
  - Xanh dương mặc định của Ant Design (`#1677ff`) và bóng đổ mặc định của nút, thẻ, hộp.
  - Hộp thoại hay hộp hỏi quyền thông báo ngay khi mở web (HIG); thay bằng khối mời trong trang.
  - Enum và nhãn tiếng Anh (`IN_PROGRESS`, "Submitted", "On Hold") trên giao diện cán bộ.
  - Nút khóa xám kèm chú thích "Không có quyền" cho Lãnh đạo; nút ẩn hẳn.
  - Dải Cảnh báo đỏ có nút đóng, nút "đã đọc" hay tự ẩn (FR-51).
  - Phương án mật độ A "Gọn" của W-Mật độ, và sắc đỏ #9F1239 (Tham chiếu hình).
  - Mảng màu lớn ngoài dải Cảnh báo đỏ; dải là ngoại lệ có chủ đích.
  - Cuộn vô hạn ở bảng; Web phân trang bằng `page`, `pageSize`.
  - Kéo vạch chia, kéo mép cột `(override)`; phím Enter cấp màn cho lệnh không hoàn tác được.
  - Chọn sẵn hay gợi ý Cán bộ phường khi tiếp nhận (FR-16).

### Mobile

- **Material 3 trên Android** (`.working/flutter-m3-notes.md`). **Lấy:** `NavigationBar`, `FilterChip` trong `Wrap`, sheet từ đáy, `SnackBar` nổi, nút Back của hệ thống, `Semantics` cho TalkBack, vùng chạm 48dp (`MaterialTapTargetSize.padded`). **Không lấy** (ghi đè ở `DESIGN.md` § Components, Mobile): nút viên thuốc, bo 28 của sheet và hộp, bóng của `Card`, viên chỉ báo của tab, huy hiệu đỏ, bảng màu sinh từ `fromSeed`, Material Icons.
- **Mini App của chính dự án** (memlog 23/11: app đồng bộ với Mini App, không theo Web). **Lấy:** hướng B "Giấy kem", thanh tab bốn mục, `photo-tile`, `inline-message`, `snackbar`, `modal` chỉ cho việc mất dữ liệu, nút khóa luôn có dòng lý do, lời giải thích trước hộp hỏi quyền.
- **Web của chính dự án.** **Lấy:** icon và màu trạng thái Nhiệm vụ (chữ nhãn viết lại theo góc Người nhận), dải đỏ nền đặc là mảng màu đặc duy nhất, câu nguyên văn của Tạm dừng, dòng hệ quả trên nút thay cho hộp xác nhận.
- **Hướng dẫn thông báo của Android** (developer.android.com, mục quyền thông báo và kênh thông báo; `.working/flutter-m3-notes.md`). **Lấy:** hỏi quyền thông báo theo ngữ cảnh, sau lời giải thích; tách kênh theo mức quan trọng để người dùng tắt tiếng một loại mà không mất cảnh báo an toàn.
- **Bị loại:**
  - Cupertino và hình thức iOS trên Android; dựng lại zmp-ui trên Flutter.
  - Dark mode; chữ `{colors.ink-secondary}` cho Hạn chót hay cảnh báo (C-3).
  - Chọn ảnh từ thư viện (A4); chữ đè lên khung ngắm hay lên ảnh.
  - Định vị nền; đồng bộ nền ngoài hàng đợi Minh chứng (C-6).
  - Xin quyền ngay khi mở app; xin quyền không giải thích (C-7).
  - Mô tả, địa chỉ, lý do hay tên người trong thông báo đẩy (Story 9.7; C-9).
  - `mobile-hazard-button` nằm trong thanh đáy cạnh nút Nộp Minh chứng.
  - Khóa hướng màn (WCAG 1.3.4; C-1 đổi 23/11).
  - Chỉ dựa vào thông báo đẩy để báo phải dừng xử lý; tín hiệu dừng chỉ hiện sau khi backend trả thành công.
  - Tự xóa nháp kẹt (Story 8.2); tự gửi lại nháp đã gặp 409.
  - Huy hiệu số ở Cần xử lý; cuộn ngang chip lọc.
  - Gọi đối tượng công việc là "khiếu nại".

## Responsive & Platform

Một bề mặt: điện thoại, chiều dọc, webview Zalo. Bố cục một cột, co giãn theo chiều rộng. Khung thiết kế trên Figma 375 × 812. Thêm ba bản 320px để kiểm reflow: Chi tiết Đã xử lý xong (F22-320), B3 Vị trí (F09-320), và Chi tiết Có chất thải nguy hại (F29-320; nút `call.114` xuống hai dòng, xem Open Questions của `DESIGN.md`). Chữ tính bằng `rem`, gốc 16px. Không có bố cục máy tính bảng.

| Ràng buộc | Ảnh hưởng UX | Nguồn |
| --- | --- | --- |
| Mini App bản Development đã chạy trên iPhone 13 (iOS 18.7) ngày 22/11. **Chưa quan sát Android.** | Mọi quyết định về cỡ chữ, bàn phím, vùng an toàn, nút Back phải kiểm lại trên Android | `ARCHITECTURE-SPINE.md` Rủi ro |
| Chiều rộng 320-359px, hoặc cỡ chữ từ 125% | Cặp ảnh trước/sau một cột; lưới ảnh hai cột; `wizard-footer` có thể thành tĩnh | Quyết định 23/11; `review-accessibility.md` |
| Cỡ chữ trong webview chưa rõ có theo hệ thống | Chữ bằng `rem`; mục Cỡ chữ ở Hồ sơ chỉ bật nếu kiểm máy thật thấy không theo | NFR-7; memlog 23/11 |
| Không có LocalStorage, SessionStorage, Cookie; lưu bằng `nativeStorage` | Token phiên, bản nháp, mức Cỡ chữ nằm trong `nativeStorage`. Trình giả lập `zmp start` không hỗ trợ `nativeStorage`, nên bản nháp chỉ kiểm được trên máy thật | `chot-2026-10-29.md` mục 4; `ARCHITECTURE-SPINE.md` S8 |
| Vùng an toàn đáy (thanh home của iPhone, thanh cử chỉ của Android) | Thanh tab và chân wizard cộng thêm vùng an toàn | — |

Ràng buộc kiến trúc nằm ở mục dùng: gói app (Foundation), S6 bản đồ (`map-pin`), S8 bản nháp (Interaction Primitives, Luồng gửi khi mất mạng), S10 EXIF (Interaction Primitives, Đặt và dời ghim), M14 xét duyệt quyền (Interaction Primitives, Xin quyền Zalo), nguồn số điện thoại (`consent-block`), ảnh PNG (`photo-tile`), không thông báo đẩy và chỉ light mode (Foundation).

### Web

Khung thiết kế 1366 × 768 (W-Mật độ). Ant Design 6 bật CSS variables nên chỉ chạy trên trình duyệt hiện đại (`.working/antd6-notes.md`). Phóng to bằng zoom của trình duyệt (Accessibility Floor, Zoom 200%). Mục này định nghĩa điểm ngắt và bố cục trang; bố cục hẹp của từng component ở Ràng buộc của nó.

| Chiều rộng vùng nhìn | Bố cục | Áp cho |
| --- | --- | --- |
| Từ 1200px | Bố cục máy tính: Sider mở (thu gọn được dưới 1366px); `web-split-view`; Chi tiết Nhóm hai cột khi khung chứa đủ rộng, `web-action-panel` bên phải; bảng đủ cột. Số đo ở `DESIGN.md` § Layout & Spacing, Web | Mọi màn, mọi vai trò |
| 768–1199px | Một cột giữa vùng chính (bề rộng tối đa ở `DESIGN.md`); Sider thu gọn; `web-action-panel` đứng trên cột hiện trường; Hàng chờ là danh sách mở Chi tiết Nhóm; bảng giữ dạng bảng, ẩn cột phụ `[ASSUMPTION]` | Mọi màn, mọi vai trò `(override)` |
| Dưới 768px | `web-mobile-shell`: Sider thành Drawer; mọi khung một cột; dải Cảnh báo đỏ rút gọn | Mọi màn, mọi vai trò; cam kết điện thoại: Foundation, Bề mặt |

| Ràng buộc | Ảnh hưởng UX | Nguồn |
| --- | --- | --- |
| Web thiết kế từ 1366px, nhưng màn chụp ảnh của Cán bộ phường phải dùng được trên trình duyệt điện thoại; WCAG 1.4.10 đòi reflow tới 320 CSS px | Mọi màn của mọi vai trò có bố cục một cột và một cột hẹp, trang không cuộn ngang; chỉ màn của Cán bộ phường được kiểm như trải nghiệm điện thoại (W3, đã chốt) | NFR-7; `(override)`; `.working/source-digest.md` M-10 |
| Ảnh trên web là `WEB_CAPTURE` (qua `capture`) hoặc `LIBRARY`; thời điểm là lúc tải lên, vị trí từ Geolocation của trình duyệt | Gỡ Cờ và Kết thúc xử lý nguy hại đòi ảnh chụp có vị trí; mức chống ảnh cũ thấp hơn app mobile; từ chối vị trí chưa có quy tắc | Story 0.12, 12.17–12.19; NFR-7; W10 |
| Cảnh báo đỏ chỉ đến qua truy vấn định kỳ; không SSE hay WebSocket; không SMS, Zalo, email | Dải có thể trễ một chu kỳ; người không mở web không thấy | AD-10 quy tắc 8; `ARCHITECTURE-SPINE.md` Deferred; PRD §14 câu 26; W2 |
| Thông báo trình duyệt cần quyền của trình duyệt và một tab WRMS đang mở | Chỉ là kênh phụ; dải mới là nguồn chính | Story 12.22 |
| Ảnh tải qua URL ký có hạn ngắn; không có ảnh thu nhỏ ở v1 | Trang mở lâu có thể có ảnh hết hạn: Thử lại ở ô ảnh xin URL mới `[ASSUMPTION]`; Hàng chờ tải ảnh gốc của ảnh đầu tiên mỗi dòng (Story 4.1) | NFR-5; AD-14; `.working/source-digest.md` 6.5 |

### Mobile

Một bề mặt: điện thoại Android. Thiết kế cho chiều dọc, không khóa hướng màn (memlog 23/11 `(override)`: C-1 đổi theo WCAG 1.3.4). Xoay ngang dùng cùng bố cục một cột có cuộn, rộng tối đa 600dp, căn giữa; khung nhìn thấp dưới 480dp thì chỉ `top-bar` và `mobile-hazard-band` cố định, `mobile-action-bar` về cuối nội dung; máy ảnh giữ khung ngắm theo hướng máy, hàng nút ở cạnh ngắn `[ASSUMPTION]` (Sổ giả định A36). Kiểm hướng ngang khi dựng. Khung thiết kế 360dp; kiểm reflow ở 320dp; không bố cục máy tính bảng (C-1). Chữ co theo cỡ chữ hệ thống (Accessibility Floor). Các mock Mobile chỉ vẽ khung dọc 360dp (§ Tham chiếu hình); kiểm 320dp, cỡ chữ 200% và màn ngang khi dựng Figma (MB23).

| Ràng buộc | Ảnh hưởng UX | Nguồn |
| --- | --- | --- |
| Chỉ Android, tối thiểu 7.0 (API 24) `[ASSUMPTION]` (Sổ giả định A41); APK cài tay, không qua store; iOS ngoài v1 | Không có cập nhật tự động: app cũ gặp 426 và bị chặn ở Mobile-13; cách nhận APK mới chưa có | NFR-7; `ARCHITECTURE-SPINE.md` A2, A7; Story 0.14; MB8, MB20, MB22 |
| Hiện trường sóng yếu | Minh chứng và báo nguy hại có hàng đợi trên máy; bản đọc Cần xử lý và Chi tiết để mở lúc mất sóng; Nhận, Từ chối không xếp hàng | `ARCHITECTURE-SPINE.md` A5; AD-19 quy tắc 6; C-5; memlog 23/11; MB1, MB2, MB24 |
| Thông báo đẩy có thể tắt im lặng (từ chối quyền, tắt kênh, máy diệt app chạy nền, nhất là APK cài tay trên máy có tối ưu pin mạnh) | Tải lại khi về tiền cảnh và trước khi mở máy ảnh; dải nhắc ở Cần xử lý | memlog 23/11; MB4 |
| Ngoài nắng | Chỉ light mode; Hạn chót, cảnh báo, lý do không dùng chữ `{colors.ink-secondary}` | C-3 |
| Một tay cầm máy | Nút chính ở `mobile-action-bar` cố định đáy; nút báo nguy hại trong thân, tách khỏi thanh; không thao tác chính ở góc trên | C-4 |
| Pin | Vị trí chỉ bật khi Mobile-8 mở; không định vị nền | C-6 |
| Quyền thông báo từ Android 13 | Mobile-3 sau lần đăng nhập đầu; không hỏi lúc mở app | C-7 |
| Máy có thể dùng chung, màn khóa | Thông báo đẩy chỉ có tiêu đề cố định | Story 9.7; NFR-8; C-9 |
| Máy cũ, bộ nhớ ít | Ảnh nén tối đa 2 MB trên máy; nháp trong thư mục app; có "Bỏ bản nháp"; bộ nhớ đầy thì `mobile.err.storage`, không báo "đã lưu" | NFR-10; AD-14 quy tắc 7; C-13 |
| Thông báo khi app đang mở không tự hiện (FCM) | App tự hiện thông báo trên đúng kênh | `.working/flutter-m3-notes.md`; MB4 |
| Vùng an toàn, thanh cử chỉ của Android | `mobile-action-bar`, `mobile-tab-bar`, `mobile-camera`, sheet cộng thêm vùng an toàn | — |
| Thêm loại enum mà app nhận thì phiên bản app tối thiểu tăng | 426 xảy ra ở mỗi lần phát hành có enum mới và chặn cả báo nguy hại (MB27); nháp phải sống qua lần cài đè, nên cài đè, không gỡ app (`mobile.update.body`) | Story 9.1, 0.9 |

Ràng buộc kiến trúc khác nằm ở mục dùng: phiên mobile (Foundation, Phiên), máy ảnh và vị trí (`mobile-camera`), hàng đợi (Interaction Primitives, Hàng đợi Minh chứng chờ gửi), hai kênh thông báo (Foundation, Thông báo).

## Copy Deck

Nguồn duy nhất của chuỗi giao diện. Mục khác chỉ ghi id (`home.title`) hoặc tên ngắn.

`[ASSUMPTION]` **Câu chờ duyệt.** Mọi chuỗi có Loại nguồn "chờ duyệt", lời giải thích xin quyền, tóm tắt đồng ý ba dòng và các nhãn wireframe tự thêm ("Đã tiếp nhận", "Cần bổ sung thông tin", "Đã nhận phản ánh của bạn" đổi thành "Đã nhận phản ánh", "Không có kết nối mạng") chờ chủ dự án duyệt sau thử với Người dân (memlog `(assumption)`; Open Questions 10).

**Loại nguồn.** *nguyên văn PRD*: chép đúng chữ, không sửa. *diễn đạt lại*: viết lại từ ý của nguồn ở cột Nguồn (FR-6 là mô tả, không phải chuỗi giao diện). *chốt*: chủ dự án đã duyệt. *chờ duyệt* `[ASSUMPTION]`: câu spine viết, chờ duyệt. *spine*: nhãn nút, nhãn đọc và câu trạng thái ngắn do spine đặt; bản trước không gắn `[ASSUMPTION]`, giữ nguyên trạng thái đó. *backend*: câu backend dựng; Mini App hiển thị nguyên văn.

**Chuỗi màn và trạng thái.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `home.title` | Trang chủ, tiêu đề lớn | "WRMS · Phường Hòa Xuân" | chốt | memlog 23/11 |
| `home.hero-sub` | Trang chủ, phụ đề nút Gửi phản ánh | "Rác, nước, mùi hôi, tiếng ồn" | chờ duyệt `[ASSUMPTION]` | memlog (tự quyết khi dựng Figma) |
| `home.hero-connecting` | Trang chủ, phụ đề nút Gửi phản ánh khi đăng nhập ngầm chưa xong | "Đang kết nối với Zalo..." | chờ duyệt `[ASSUMPTION]` | — |
| `home.unread` | Trang chủ, dòng thông báo | Dạng "N thông báo chưa đọc": "2 thông báo chưa đọc", "1 thông báo chưa đọc" (thay câu trong wireframe "Bạn có 2 thông báo chưa đọc") | chờ duyệt `[ASSUMPTION]` | — |
| `home.draft` | Trang chủ, dòng bản nháp | "1 bản nháp chưa gửi" + liên kết "Mở lại" | chờ duyệt `[ASSUMPTION]` | — |
| `home.empty` | Trang chủ và Phản ánh của tôi, rỗng | "Chưa có phản ánh nào." | chờ duyệt `[ASSUMPTION]` | Story 9.2 (trạng thái) |
| `notif.empty` | Thông báo, rỗng | "Chưa có thông báo." | chờ duyệt `[ASSUMPTION]` | — |
| `tab.labels` | Thanh tab dưới, bốn nhãn | "Trang chủ" / "Phản ánh" / "Thông báo" / "Hồ sơ"; tiêu đề màn thứ hai vẫn "Phản ánh của tôi" | chốt | memlog 23/11 |
| `profile.textsize` | Hồ sơ, mục Cỡ chữ | Tiêu đề "Cỡ chữ"; ba lựa chọn "Chuẩn", "Lớn", "Rất lớn" | chốt | memlog 23/11 |
| `profile.unregistered` | Hồ sơ, chưa đăng ký | "Chưa đăng ký" | spine | Story 1.10 (trạng thái) |
| `profile.no-name` | Hồ sơ, chưa có họ tên | "Chưa có họ tên" | spine | — |
| `wiz.step` | Thanh tiến độ | "Bước 1/4 · Chọn loại phản ánh" / "Bước 2/4 · Ảnh và mô tả" / "Bước 3/4 · Vị trí" / "Bước 4/4 · Xem lại và gửi" | chờ duyệt `[ASSUMPTION]` | — |
| `reg.2a.title` | 2a, tiêu đề | "Vì sao cần số điện thoại" | chờ duyệt `[ASSUMPTION]` | Mục đích: FR-1, FR-8 |
| `reg.2a.body` | 2a, thân | "Cán bộ phường dùng số này để liên hệ khi cần làm rõ phản ánh. Số không dùng cho việc khác và không gửi ra ngoài UBND phường." | chờ duyệt `[ASSUMPTION]` | Mục đích: FR-1, FR-8 |
| `reg.2b.title` | 2b, tiêu đề | "Đồng ý xử lý dữ liệu" | chờ duyệt `[ASSUMPTION]` | — |
| `reg.2b.sum` | 2b, tóm tắt ba dòng, không xưng hô; phải duyệt lại mỗi khi nội dung đồng ý đổi phiên bản | 1. "Ảnh, mô tả, vị trí và số điện thoại được dùng để xử lý phản ánh." 2. "Cán bộ UBND phường xem để xử lý; khi cần chuyển lên cấp trên, có thể gửi kèm ảnh, mô tả và vị trí." 3. "Họ tên và số điện thoại không gửi ra ngoài UBND phường." | diễn đạt lại, chờ duyệt `[ASSUMPTION]` | `prd.md` §8.1 |
| `reg.2b.toggle` | 2b, dòng gập mở | "Xem đầy đủ nội dung" / khi mở: "Thu gọn" | chờ duyệt `[ASSUMPTION]` | — |
| `reg.2b.consent-changed` | 2b, nội dung đồng ý vừa đổi | "Nội dung đồng ý vừa được cập nhật." | chờ duyệt `[ASSUMPTION]` | — |
| `b1.safety` | B1, khối lưu ý an toàn (Lĩnh vực thí điểm) | Tiêu đề "Lưu ý an toàn"; ba dòng: "Thấy kim tiêm, hóa chất, pin, ắc quy thì không chạm vào." / "Chụp từ xa." / "Không tự thu dọn." | diễn đạt lại | FR-6 |
| `b2.safety` | B2, dòng nhắc trên ô Thêm ảnh (Lĩnh vực thí điểm) | "Không chạm, chụp từ xa, không tự thu dọn." | diễn đạt lại | FR-6 |
| `b2.counter` | B2, bộ đếm ảnh | Dạng "N/5 ảnh": "2/5 ảnh", "3/5 ảnh" | spine | — |
| `b2.removed` | B2, sau khi bỏ ảnh (`snackbar`) | "Đã bỏ ảnh 2." + nút "Hoàn tác" | chờ duyệt `[ASSUMPTION]` | — |
| `b3.source` | B3, nguồn vị trí | "Vị trí lấy từ: định vị điện thoại" / "Vị trí lấy từ: vị trí trong ảnh" / "Vị trí lấy từ: chấm trên bản đồ" / "Vị trí lấy từ: vị trí đã nhập"; thêm ", sai số khoảng N m" khi nguồn có trả sai số. Tên nguồn ngắn: "định vị điện thoại", "vị trí trong ảnh", "chấm trên bản đồ", "vị trí đã nhập" | chờ duyệt `[ASSUMPTION]` | — |
| `b3.pin-result` | B3, sau khi đặt hoặc dời ghim (đọc qua vùng live) | "Ghim ở trong phường Hòa Xuân." hoặc "Ghim nằm ngoài phường Hòa Xuân.", kèm dòng nguồn | chờ duyệt `[ASSUMPTION]` | — |
| `b3.empty` | B3, chưa có vị trí | "Chạm bản đồ để ghim vị trí, hoặc nhập vị trí vào ô bên dưới." | chờ duyệt `[ASSUMPTION]` | — |
| `b3.text-label` | B3, nhãn ô nhập vị trí | "Nhập vị trí"; dòng hướng dẫn dưới ô: "Ghi số nhà, tên đường. Ví dụ: 12 đường A, phường Hòa Xuân." | chờ duyệt `[ASSUMPTION]` | — |
| `b3.text-note` | B3, đã nhập vị trí | "Vị trí này được kiểm khi gửi. Không tìm thấy thì cần nhập lại hoặc ghim trên bản đồ." | chờ duyệt `[ASSUMPTION]` | — |
| `b3.locating` | B3, đang lấy vị trí | "Đang lấy vị trí..." | spine | — |
| `b4.final` | B4, trên nút Gửi | "Sau khi gửi không sửa hay rút lại được." | chờ duyệt `[ASSUMPTION]` | — |
| `b4.consent-changed` | B4, nội dung đồng ý đổi phiên bản | "Nội dung đồng ý vừa được cập nhật. Chạm Gửi để xem và đồng ý trước khi gửi." | chờ duyệt `[ASSUMPTION]` | — |
| `b4.uploading` | B4, dòng lý do khi còn ảnh đang tải | "Đang tải ảnh lên..." | spine | — |
| `btn.sending` | Nút chính khi đang gửi | "Đang gửi..." | spine | — |
| `confirm.title` | Xác nhận đã nhận, tiêu đề | "Đã nhận phản ánh" (thay câu trong wireframe "Đã nhận phản ánh của bạn") | chờ duyệt `[ASSUMPTION]` | — |
| `confirm.body` | Xác nhận đã nhận, thân | "Phường đã ghi nhận phản ánh. Không cần chờ phân loại." và "Theo dõi tiến độ ở tab Phản ánh và Thông báo." | chờ duyệt `[ASSUMPTION]` | — |
| `rating.title` | Chi tiết, chấm sao | Tiêu đề "Đánh giá kết quả xử lý"; dòng phụ "Chỉ đánh giá một lần, không bắt buộc." (thay "Bạn thấy kết quả xử lý thế nào?") | chờ duyệt `[ASSUMPTION]` | — |
| `rating.done` | Chi tiết, đã chấm | Dạng "Đã đánh giá N/5 sao": "Đã đánh giá 4/5 sao" | chờ duyệt `[ASSUMPTION]` | — |
| `detail.photo-caption` | Chi tiết, chú thích ảnh (cũng là `alt`) | "Ảnh lúc gửi" / "Ảnh sau xử lý" (thay "Ảnh chị Lan chụp") | chờ duyệt `[ASSUMPTION]` | — |
| `detail.no-after` | Chi tiết Đã xử lý xong, không có ảnh sau | "Chưa có ảnh sau xử lý." | chờ duyệt `[ASSUMPTION]` | Open Questions 3 |
| `closed.prd` | Chi tiết Ngoài thẩm quyền | "Ngoài thẩm quyền của phường", ghi chú của cán bộ nếu có, và tổng đài 1022 của thành phố | nguyên văn PRD | FR-31 |
| `closed.fixed` | Chi tiết Ngoài thẩm quyền, câu cố định đứng trước ghi chú cán bộ | "Việc này không thuộc thẩm quyền của phường. Gọi 1022, tổng đài của thành phố, để được hướng dẫn." | chờ duyệt `[ASSUMPTION]` | memlog |
| `detail.closed-final` | Chi tiết Ngoài thẩm quyền và Không được tiếp nhận | "Phản ánh đã đóng, không mở lại." | chờ duyệt `[ASSUMPTION]` | — |
| `ycbs.title` | Chi tiết, Yêu cầu bổ sung | Tiêu đề "Cán bộ cần thêm thông tin"; nội dung yêu cầu nguyên văn | chờ duyệt `[ASSUMPTION]` | — |
| `ycbs.answered` | Chi tiết, đã trả lời Yêu cầu bổ sung | Dạng "Đã trả lời · thời điểm": "Đã trả lời · 14/11/2026 · 16:05" | chờ duyệt `[ASSUMPTION]` | — |
| `hazard.label` | Chi tiết, danh sách và thông báo, Cờ nguy hại Đã xác nhận | "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" | nguyên văn PRD | FR-31; Story 12.21 |
| `hazard.advice` | Khối nguy hại, lời khuyên an toàn | Ý "không tự tiếp xúc, không tự thu dọn", kèm số 115 (cấp cứu) và 114 (cứu nạn, cứu hộ); câu nguyên văn chưa có | diễn đạt lại | FR-31; Story 12.21; Open Questions 11 |
| `call.115` | Nút gọi (nhãn nhìn thấy, cũng là nhãn đọc) | "Gọi 115 · Cấp cứu" | chốt | memlog 23/11 |
| `call.114` | Nút gọi (nhãn nhìn thấy, cũng là nhãn đọc) | "Gọi 114 · Cứu nạn, cứu hộ" | chốt | memlog 23/11 |
| `call.1022` | Nút gọi (nhãn nhìn thấy, cũng là nhãn đọc) | "Gọi 1022 · Tổng đài thành phố" | chốt | memlog 23/11 |
| `call.fallback` | Dưới nhóm nút gọi | "Không mở được trình gọi thì bấm số trên điện thoại: 115, 114." (hoặc "1022") | chờ duyệt `[ASSUMPTION]` | — |
| `modal.discard` | B1, hộp thoại | "Bỏ phản ánh đang soạn?" | spine | — |
| `modal.delete-draft` | B4 của bản nháp, hộp thoại | "Xóa bản nháp?" | spine | — |
| `perm.photo` | B2, lời giải thích quyền ảnh | "Ảnh giúp cán bộ thấy đúng hiện trường. Có thể chụp mới hoặc chọn từ thư viện." | chờ duyệt `[ASSUMPTION]` | — |
| `perm.location` | B3, lời giải thích quyền vị trí (dòng trên bản đồ) | "Vị trí giúp phường tìm đúng chỗ cần xử lý. Có thể bỏ qua, rồi ghim trên bản đồ hoặc nhập vị trí." | chờ duyệt `[ASSUMPTION]` | — |
| `notif.progress` | Thông báo, ví dụ câu backend dựng | `Phản ánh "Đổ rác, xà bần trái phép" đã chuyển sang Đang xử lý.` | backend | Story 9.1, 9.3 |
| `notif.ycbs` | Thông báo, ví dụ câu backend dựng | `Phản ánh "Nước thải xả ra kênh, mương" cần bổ sung thông tin.` | backend | Story 9.1, 9.3 |

**Câu lỗi** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Tình huống | Câu | Hành động | Loại nguồn |
| --- | --- | --- | --- | --- |
| `err.offline-send` | Mất mạng khi gửi | "Không có kết nối mạng. Phản ánh đã được giữ làm bản nháp trên máy." Kèm danh sách phần đã giữ và "Ảnh chưa tải lên phải chọn lại." | Gửi lại; Về Trang chủ | chờ duyệt `[ASSUMPTION]` |
| `err.photo-upload` | Một ảnh tải lỗi | "Ảnh 3 chưa tải lên được." (kèm `message` của backend nếu có, Story 2.2) | Thử lại; Bỏ ảnh | chờ duyệt `[ASSUMPTION]` |
| `err.photo-max` | Đủ số ảnh tối đa | "Đã đủ 5 ảnh, mức tối đa cho một phản ánh." | — | chờ duyệt `[ASSUMPTION]` |
| `err.photo-none` | Chưa có ảnh | "Cần ít nhất 1 ảnh, kể cả với tiếng ồn và mùi hôi." | — | chờ duyệt `[ASSUMPTION]` |
| `err.photo-perm` | Từ chối quyền ảnh (`chooseImage`) | "Chưa có quyền dùng máy ảnh và thư viện ảnh. Cần ít nhất 1 ảnh để gửi phản ánh." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `err.upload-expired` | Ảnh hết hạn giữ (`UPLOAD_EXPIRED`) | "Ảnh tải lên đã quá thời hạn giữ. Cần chọn lại ảnh; Loại phản ánh, mô tả và vị trí vẫn được giữ." | Tải lại ảnh còn trên máy; Chọn lại | chờ duyệt `[ASSUMPTION]` |
| `err.no-category` | Chưa chọn Loại phản ánh | "Cần chọn Loại phản ánh." | — | chờ duyệt `[ASSUMPTION]` |
| `err.out-of-ward` | Vị trí ngoài phường (kiểm trên máy) | "Vị trí này nằm ngoài phường Hòa Xuân. Phản ánh chưa gửi được từ đây. Chạm vào bản đồ trong phường Hòa Xuân để chuyển ghim." Khi backend trả `OUT_OF_BOUNDARY`, hiện `message` của backend. | Chạm bản đồ; Dịch ghim | chờ duyệt `[ASSUMPTION]` |
| `err.map` | Bản đồ không tải được | "Bản đồ chưa tải được." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `err.map-has-loc` | Bản đồ lỗi, đã có GPS hoặc EXIF | "Bản đồ không hiển thị được. Vị trí lấy từ định vị điện thoại." (hoặc "từ vị trí trong ảnh") | Tiếp | chờ duyệt `[ASSUMPTION]` |
| `err.zalo` | Đăng nhập Zalo lỗi (`ZALO_UNAVAILABLE`) | "Chưa kết nối được với Zalo." | Thử lại (Story 1.8) | chờ duyệt `[ASSUMPTION]` |
| `err.phone-denied` | Từ chối chia sẻ số điện thoại | "Cần số điện thoại để gửi phản ánh." + câu giải thích mục đích bên dưới | Thử lại | diễn đạt lại (Story 1.9) |
| `err.phone-expired` | Token số điện thoại hết hạn | "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục." | Chia sẻ lại | chờ duyệt `[ASSUMPTION]` |
| `err.rating` | Gửi đánh giá lỗi | "Chưa gửi được đánh giá." / mất mạng: "Không có kết nối mạng." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `err.detail-photo` | Ảnh ở Chi tiết không tải được | "Ảnh chưa tải được." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `err.ycbs-closed` | Yêu cầu bổ sung đã đóng (`INVALID_STATE`) | "Yêu cầu bổ sung này đã đóng." | Về Chi tiết | chờ duyệt `[ASSUMPTION]` |
| `err.not-found` | Phản ánh không tồn tại hoặc của người khác (404) | "Không tìm thấy phản ánh này." | Về màn trước | chờ duyệt `[ASSUMPTION]` |
| `err.list` | Danh sách không tải được | "Chưa tải được danh sách." / mất mạng: "Không có kết nối mạng." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `err.list-more` | Tải thêm danh sách lỗi | "Chưa tải thêm được." | Thử lại | chờ duyệt `[ASSUMPTION]` |

**Nhãn nút và liên kết** (Loại nguồn: spine, trừ khi ghi khác).

| id | Nhãn | Dùng ở | Loại nguồn |
| --- | --- | --- | --- |
| `btn.send-report` | "Gửi phản ánh" | Trang chủ (`button-primary-hero`); Phản ánh của tôi rỗng | spine |
| `btn.next` | "Tiếp" | Chân wizard B1-B3 | spine |
| `btn.send` | "Gửi" / khi gửi lại: "Gửi lại" | Chân wizard B4; B4 mất mạng | spine |
| `btn.share-phone` | "Chia sẻ số điện thoại qua Zalo" | 2a, nguồn `ZALO` | spine |
| `btn.continue` | "Tiếp tục" | 2a, nguồn `SELF_ENTRY` | spine |
| `btn.reshare` | "Chia sẻ lại" | 2a, token hết hạn | spine |
| `btn.agree` | "Tôi đồng ý" | 2b | chốt (memlog) |
| `btn.retry` | "Thử lại" | Mọi lỗi có thử lại | spine |
| `btn.home` | "Về Trang chủ" | Xác nhận đã nhận; B4 mất mạng | spine |
| `btn.view-report` | "Xem phản ánh này" | Xác nhận đã nhận | spine |
| `btn.reply` | "Trả lời" / "Gửi trả lời" | Chi tiết; Trả lời Yêu cầu bổ sung | spine |
| `btn.rate` | "Gửi đánh giá" | Chi tiết | spine |
| `btn.use-location` | "Dùng vị trí hiện tại" | B3 | spine |
| `btn.pin-center` | "Đặt ghim ở giữa bản đồ" | B3 | spine |
| `btn.nudge` | "Dịch ghim" (nhóm lên, xuống, trái, phải) | B3 | spine |
| `btn.zoom` | "+" / "−" | B3 | spine |
| `btn.add-photo` | "Thêm ảnh" | B2; Trả lời Yêu cầu bổ sung | spine |
| `btn.remove-photo` | "Bỏ ảnh" | Hàng ảnh lỗi | spine |
| `btn.undo` | "Hoàn tác" | `snackbar` | spine |
| `btn.modal` | "Ở lại" / hành động "Bỏ", "Xóa" | `modal` | spine |
| `btn.change-phone` | "Đổi số điện thoại" | Hồ sơ | spine |
| `link.see-all` | "Xem tất cả" | Trang chủ → Phản ánh của tôi | spine |
| `link.reopen` | "Mở lại" | Dòng bản nháp ở Trang chủ | spine |
| `link.delete-draft` | "Xóa bản nháp" | B4 của bản nháp | spine |

**Nhãn đọc** (Loại nguồn: spine, trừ khi ghi khác). Nút gọi có nhãn đọc giống nhãn nhìn thấy (`call.*`).

| id | Điều khiển hoặc vùng | Nhãn đọc | Loại nguồn |
| --- | --- | --- | --- |
| `sr.back` | Nút quay lại | "Quay lại" | spine |
| `sr.tab-notif` | Tab Thông báo | "Thông báo, 2 chưa đọc" | spine |
| `sr.unread` | Dòng thông báo chưa đọc | "chưa đọc" | spine |
| `sr.review-row` | Dòng xem lại ở B4 | Ví dụ "Sửa Loại phản ánh, đang chọn Đổ rác, xà bần trái phép" | spine |
| `sr.domain-switch` | Mở Lĩnh vực khác ở B1 | Dạng "Đã đóng X, mở Y": "Đã đóng Rác và vệ sinh môi trường, mở Ô nhiễm nguồn nước" | spine |
| `sr.progress` | Thanh tiến độ | Ví dụ "Bước 2 trên 4, Ảnh và mô tả" | spine |
| `sr.photo` | Ô ảnh, nút bỏ ảnh, ô cuối | Ô "Ảnh 2 trên 5", nút bỏ "Bỏ ảnh 2", ô cuối "Thêm ảnh" | spine |
| `sr.pin-nudge` | Nhóm Dịch ghim | "Dịch ghim lên", "Dịch ghim xuống", "Dịch ghim sang trái", "Dịch ghim sang phải" | spine |
| `sr.zoom` | Nút + và − | "Phóng to", "Thu nhỏ" | spine |
| `sr.star` | Sao ở `rating` | "1 sao" đến "5 sao" | spine |
| `sr.before-after` | Nhóm cặp ảnh trước/sau (`role="group"`) | "Hiện trường trước và sau xử lý" | spine |
| `sr.viewer` | `image-viewer` | Nút mũi tên "Ảnh trước đó", "Ảnh tiếp theo"; nút "Đóng"; bộ đếm hiển thị "1/2" | spine |
| `sr.hazard` | Khối nguy hại (`role="region"`) | "Cảnh báo chất thải nguy hại" | chờ duyệt `[ASSUMPTION]` |
| `sr.loading` | Vùng `skeleton` | "Đang tải" | spine |
| `sr.textsize` | Đổi Cỡ chữ (`role="status"`) | Ví dụ "Đã đổi cỡ chữ sang Lớn" | spine |

**Chuỗi lấy từ mock 28/11, Mini App** (Loại nguồn: chờ duyệt `[ASSUMPTION]`; hình ở MA-Trạng thái phụ).

| id | Chỗ | Chuỗi | Loại nguồn |
| --- | --- | --- | --- |
| `err.zalo.hint` | Màn chặn Đăng nhập ngầm thất bại, dưới `err.zalo` | "Kiểm tra mạng rồi thử lại." | chờ duyệt `[ASSUMPTION]` |
| `err.no-pin` | B3, dòng lý do khi Tiếp khóa (chưa có ghim) | "Cần ghim vị trí trên bản đồ." | chờ duyệt `[ASSUMPTION]` |
| `reply.field` | Trả lời Yêu cầu bổ sung, ô chữ | Nhãn "Trả lời"; chữ mờ "Gõ câu trả lời" | chờ duyệt `[ASSUMPTION]` |
| `err.reply-empty` | Trả lời Yêu cầu bổ sung, dòng lý do khi Gửi trả lời khóa | "Cần gõ câu trả lời hoặc thêm ảnh." | chờ duyệt `[ASSUMPTION]` |
| `btn.back-detail` | Trả lời Yêu cầu bổ sung, sau `err.ycbs-closed` | "Về Chi tiết" | chờ duyệt `[ASSUMPTION]` |
| `profile.register` | Hồ sơ chưa đăng ký, dưới `profile.unregistered` | Câu "Đăng ký bằng số điện thoại Zalo để gửi phản ánh."; nút "Đăng ký" (mở 2a) | chờ duyệt `[ASSUMPTION]` |
| `profile.name-edit` | Hồ sơ, sửa họ tên tại chỗ | Nút "Lưu" (nút chính) và "Hủy"; lỗi mất mạng "Không có kết nối mạng. Chưa lưu được họ tên." dưới ô | chờ duyệt `[ASSUMPTION]` |
| `b2.labels` | B2, tiêu đề khối và ô mô tả | "Ảnh hiện trường"; nhãn "Mô tả (tùy chọn)"; chữ mờ "Ví dụ: đống xà bần cạnh kênh, đổ từ đêm qua" | chờ duyệt `[ASSUMPTION]` (theo frame F07) |

### Web

Cùng quy ước Loại nguồn với phần Mini App. Id Web có tiền tố `web.`; nhãn đọc `web.sr.*`. Web dùng lại nguyên id Mini App khi câu giống hệt: `btn.retry`, `btn.sending`, `err.list`, `err.detail-photo`, `err.photo-upload`, `err.map`, `notif.empty`, `notif.ycbs`, `hazard.label`, `sr.loading`, `sr.unread`, `sr.before-after`.

`[ASSUMPTION]` **Câu chờ duyệt.** Mọi chuỗi Web có Loại nguồn "chờ duyệt", và hai bảng nhãn trạng thái Web (W12), chờ chủ dự án duyệt. `{họ tên}` là họ tên tài khoản do Admin nhập.

**Menu, tiêu đề và tên khối.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `web.menu.admin` | `web-menu`, Admin | "Hàng chờ" / "Tất cả Nhóm" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" / "Quản trị"; cấp hai của Quản trị: "Tài khoản", "Danh mục", "Đơn vị xử lý", "Quy tắc phân luồng", "Cài đặt", "Dữ liệu ẩn", "Xuất số liệu" | chốt | memlog 23/11 |
| `web.menu.officer` | `web-menu`, Cán bộ phường | "Cần xử lý" / "Nhóm của tôi" / "Nhiệm vụ" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" | chốt | memlog 23/11 |
| `web.menu.leader` | `web-menu`, Lãnh đạo | "Nhiệm vụ" / "Tất cả Nhóm" / "Hàng chờ" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" | chốt | memlog 23/11 |
| `web.page.titles` | `web-header`, tiêu đề trang; tiêu đề tab trình duyệt | Như nhãn menu; thêm "Thông báo", "Nghiệm thu", "Hồ sơ", "Đăng nhập", "Đổi mật khẩu". Chi tiết Nhóm và Nghiệm thu: `web-header` ghi tên mục menu cha (`h1` ở `web-page-header`). Tiêu đề tab: dạng "{tiêu đề trang} · WRMS"; Chi tiết Nhóm "{Loại phản ánh} · {Khu vực} · WRMS" | "Cần xử lý" chốt (W1); còn lại chờ duyệt `[ASSUMPTION]` | memlog 23/11; HIG (tiêu đề dưới 15 ký tự) |
| `web.login.title` | `web-login`, tiêu đề | "WRMS · Phường Hòa Xuân" | chờ duyệt `[ASSUMPTION]` | memlog 23/11; như `home.title` |
| `web.account` | Menu tài khoản trên `web-header` | Họ tên · vai trò ("Admin", "Cán bộ phường", "Lãnh đạo"); Lãnh đạo thêm "Chỉ xem" sau vai trò; mục "Hồ sơ", "Đăng xuất" | spine | Tên vai trò nguyên văn PRD §4 |
| `web.todo.blocks` | Cần xử lý, tên khối | "Nhóm mới được chuyển" / "Minh chứng chờ nghiệm thu" / "Chờ xét và quá hạn"; ba mục của khối thứ ba: "Người nhận từ chối, chưa xét", "Nhiệm vụ quá hạn", "Ngoài hệ thống quá hạn, chưa có kết quả" | chờ duyệt `[ASSUMPTION]` (W1) | memlog 23/11; FR-34; Story 9.8 |
| `web.panel.steps` | `web-action-panel`, tiêu đề khung và tên bước | Khung "Việc cần làm" (Lãnh đạo: "Theo dõi"); bước "Cờ nguy hại", "Đề xuất gom", "Ảnh bị gắn cờ", "Loại phản ánh", "Tiếp nhận và chuyển", "Xác minh hiện trường", "Mức cuối", "Phân luồng và giao", "Kết thúc xử lý nguy hại" | chờ duyệt `[ASSUMPTION]` | Thuật ngữ PRD §4; memlog 23/11 |
| `web.status.group`, `web.status.task` | `status-chip` trên Web | Hai bảng nhãn ở Voice and Tone | chờ duyệt `[ASSUMPTION]` (W12); "Ngoài thẩm quyền" nguyên văn PRD | memlog 23/11 `(assumption)` |

**Dải Cảnh báo đỏ, nhãn và câu trạng thái.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `web.band.one` | `web-alert-band`, một Cờ | "Cảnh báo đỏ · 1 Nhóm có dấu hiệu chất thải nguy hại, chờ xác nhận", tiếp theo là nguồn ("AI Module", "Cán bộ phòng ban báo", "gắn tay", "gộp nhóm") · Loại phản ánh · địa chỉ · thời gian từ lúc gắn Cờ ("12 phút trước"); liên kết `web.link.view` | chờ duyệt `[ASSUMPTION]` | W-Mật độ; Story 12.11 |
| `web.band.many` | `web-alert-band`, từ hai Cờ | Dạng "Cảnh báo đỏ · N Nhóm có dấu hiệu chất thải nguy hại, chờ xác nhận": "Cảnh báo đỏ · 3 Nhóm…"; liên kết `web.link.view` | chờ duyệt `[ASSUMPTION]` | W-Mật độ |
| `web.band.stale` | `web-alert-band` (hoặc `inline-message` khi chưa có Cờ), hỏi lỗi ba chu kỳ liền | "Chưa cập nhật được Cảnh báo đỏ từ 08:12." | chờ duyệt `[ASSUMPTION]` | — |
| `web.band.invite` | Khối mời ở màn đầu (Admin, Cán bộ phường) | "Bật thông báo trình duyệt và âm báo để biết ngay khi có Cảnh báo đỏ, kể cả khi đang mở tab khác." + `web.btn.notify-on` | chờ duyệt `[ASSUMPTION]` | Story 12.22; memlog 23/11 |
| `web.hazard.tag` | `web-hazard-tag` | "Cờ nguy hại chờ xác nhận" | chờ duyệt `[ASSUMPTION]` | FR-13 (nhãn đỏ); memlog 23/11 |
| `web.hazard.flag-states` | Trạng thái Cờ ở Nhóm nguy hại, bước Cờ nguy hại | "Chờ xác nhận" / "Đã xác nhận" / "Đã gỡ" / "Đã xử lý" | nguyên văn PRD | PRD §4.1 |
| `web.hazard.onhold` | Dòng Nhiệm vụ Tạm dừng; chân `web-compare` | "Dừng xử lý, không tiếp xúc chất thải" | nguyên văn PRD | FR-42 |
| `web.hazard.conclusion` | Bước Kết thúc xử lý nguy hại, hai lựa chọn | "hiện trường sạch" / "còn chất thải thông thường" | nguyên văn PRD | FR-55 |
| `web.hazard.cancel-reason` | Lý do thu hồi do hệ thống ghi | "Phát hiện chất thải nguy hại" | nguyên văn PRD | FR-43 |
| `web.hazard.owner-acts` | Khung của Admin, Nhóm đã chuyển có Cờ Chờ xác nhận | "Cán bộ phụ trách {họ tên} xác nhận hoặc gỡ Cờ của Nhóm này." | chờ duyệt `[ASSUMPTION]` | Story 12.15 |
| `web.label.ai` | Dòng Hàng chờ, Chi tiết Nhóm | "đang phân tích" / "chưa phân tích" / "đề xuất gom" | nguyên văn PRD | FR-13 |
| `web.label.flagged` | Dòng Hàng chờ | Dạng "N ảnh bị gắn cờ": "1 ảnh bị gắn cờ" | chờ duyệt `[ASSUMPTION]` | W-Mật độ; FR-13 |
| `web.label.flag-reasons` | Bước Ảnh bị gắn cờ, một lý do mỗi ảnh | "không phải cảnh thật" / "không đọc được" / "lặp lại" | diễn đạt lại | FR-9; Story 4.10 |
| `web.label.final-priority` | Dòng Hàng chờ của Nhóm đã chuyển (Admin chỉ xem) | Dạng "Mức cuối: {mức}": "Mức cuối: Cao" | tên mức nguyên văn PRD; câu chờ duyệt `[ASSUMPTION]` | FR-13, FR-19; quyết định 52 |
| `web.label.owner-locked` | Dòng Hàng chờ, Nhóm có Cán bộ phụ trách bị khóa | Dạng "Cán bộ phụ trách bị khóa: {họ tên}" | chờ duyệt `[ASSUMPTION]` | FR-18; Story 4.11 |
| `web.queue.section` | Tiêu đề khối ở Hàng chờ | Dạng "{tên khu} ({N})": "Chờ tiếp nhận (6)" / "Đã tiếp nhận (2)" / "Đang xử lý (1)"; khối ghim: "Cờ chờ xác nhận ({N})" | tên khu theo nhãn trạng thái Web; câu chờ duyệt `[ASSUMPTION]` | quyết định 53 |
| `web.label.suggested-priority` | Dòng Hàng chờ; bước Mức cuối | Dạng "Mức gợi ý: {mức}", kèm loại rác AI phát hiện: "Mức gợi ý: Cao · phát hiện rác xây dựng, rác cồng kềnh" | tên mức nguyên văn PRD; câu chờ duyệt `[ASSUMPTION]` | FR-19; UJ-2 |
| `web.label.task` | Ô của `web-table` Nhiệm vụ; chip lọc | "quá hạn" / "quá hạn đọc" / "chưa đọc" / "chưa xử lý" / "sắp quá hạn" | nguyên văn PRD | FR-22, FR-40, FR-62, FR-63 |
| `web.label.milestones` | Tiêu đề cột; dòng Nhiệm vụ; Chi tiết Nhóm | "Mốc đã đọc" / "Mốc đã xử lý" / "Mốc đã trả lời công dân" | nguyên văn PRD | PRD §4; FR-62 |
| `web.label.env-notice` | Cột ở Web-10; mục cạnh Mốc đã xử lý ở Chi tiết Nhóm; dòng ở khối Công ty môi trường (Mobile-6) | Tiêu đề "Đã báo Công ty môi trường"; giá trị dạng "{ngày} · {giờ} · {kênh}", bỏ `{ngày}` khi là hôm nay, ví dụ "08:10 · gọi điện"; ghi chú khi có ở dòng dưới; chưa có lần nào: "—" | tiêu đề nguyên văn Story 9.16; dạng giá trị chờ duyệt `[ASSUMPTION]` | FR-64; Story 9.15, 9.16 |
| `web.ext.label` | `web-routing-table`; dòng Nhiệm vụ | "phối hợp ngoài hệ thống" | nguyên văn PRD | FR-59 |
| `web.ext.channels` | `web.modal.ext-notified`, ô kênh | "gọi điện" / "trực tiếp" / "văn bản" | nguyên văn PRD | FR-59 |
| `web.ext.notified` | Ô mốc của Nhiệm vụ ngoài hệ thống | Dạng "Đã báo · {ngày} · {giờ} · {kênh}" / "Đã ghi kết quả · {ngày} · {giờ}"; bỏ `{ngày}` khi là hôm nay, ví dụ "Đã báo · 08:10 · gọi điện", "Đã ghi kết quả · 14/11/2026 · 09:30" | chờ duyệt `[ASSUMPTION]` | FR-62 |
| `web.routing.roles` | `web-routing-table`, cột vai trò | "chủ trì" / "phối hợp"; Đơn vị đã có Nhiệm vụ đang mở: "đã giao" | "đã giao" nguyên văn Story 12.6; còn lại chờ duyệt `[ASSUMPTION]` | Story 12.6; PRD §4 |
| `web.routing.reason` | `web-routing-table`, cột lý do | Câu backend dựng từ bảng quy tắc, ví dụ "từ khóa: karaoke", "gửi lúc 23:20", "loại: Karaoke, loa kéo" | backend | `de-xuat-phan-luong-2026-10-29.md` §1; FR-58 |
| `web.closed.reason` | `web.modal.close`; Chi tiết Nhóm Ngoài thẩm quyền | Lý do "Ngoài thẩm quyền" và ghi chú tùy chọn, ví dụ "đã báo tổng đài 1022 của thành phố" | nguyên văn PRD | FR-56; UJ-8 |
| `web.ycbs.open` | Dưới Phản ánh có Yêu cầu bổ sung đang mở | Dạng "Đang chờ Người gửi bổ sung · gửi {thời điểm}": "…· gửi 14/11/2026 · 16:05", kèm nội dung đã hỏi | chờ duyệt `[ASSUMPTION]` | FR-21 |
| `web.perm.capture` | Ngay trên nút Chụp ảnh | "Ảnh chụp tại hiện trường, kèm thời điểm và vị trí. Trình duyệt sẽ hỏi quyền dùng máy ảnh và vị trí." | chờ duyệt `[ASSUMPTION]` | NFR-7 |
| `web.hazard.consequence` | Ngay trên nút ghi Kết thúc xử lý nguy hại, đổi theo kết luận đang chọn | "hiện trường sạch", không còn Nhiệm vụ đang mở: dạng "Ghi xong, Nhóm sang Đã xử lý xong và {N} Người gửi được báo." / "hiện trường sạch", còn Nhiệm vụ đang mở: "Ghi xong, Cờ sang Đã xử lý; Nhóm còn {N} Nhiệm vụ đang mở." / "còn chất thải thông thường": "Ghi xong, Cờ sang Đã xử lý; Nhóm vẫn Đang xử lý và giao việc mở lại." Chưa chọn kết luận: không có dòng | chờ duyệt `[ASSUMPTION]` | FR-55; `review-web-accessibility.md` C1 |
| `web.compare.consequence` | Chân `web-compare`, ngay trên Duyệt, khi Nhiệm vụ là Nhiệm vụ đang mở cuối cùng của Nhóm | Dạng "Duyệt xong, Nhóm sang Đã xử lý xong và {N} Người gửi được báo.": "…và 3 Người gửi được báo." | chờ duyệt `[ASSUMPTION]` | FR-30; `review-web-accessibility.md` C1 |
| `web.compare.distance` | Cạnh bản đồ nhỏ của cột Sau ở `web-compare` | Dạng "Vị trí chụp cách điểm phản ánh khoảng {N} m · chụp {thời điểm}": "…khoảng 35 m · chụp 14/11/2026 · 16:05" | chờ duyệt `[ASSUMPTION]` | FR-30; `review-web-accessibility.md` M8 |
| `web.label.unit-no-officer` | Dòng Đơn vị "trong hệ thống" ở Web-17 khi chưa có Cán bộ phòng ban | "Chưa có Cán bộ phòng ban" | diễn đạt lại | FR-5 |
| `web.session.warn` | Đầu vùng chính, hoặc đầu thân `web-modal` đang mở; còn 2 phút trước khi hết phiên | Dạng "Phiên làm việc sẽ hết lúc {giờ} nếu không có thao tác.": "…hết lúc 16:05…" + `web.btn.session-continue` | chờ duyệt `[ASSUMPTION]` | NFR-5; WCAG 2.2.1 |
| `web.notify.blocked` | Hồ sơ (Web-3), khi trình duyệt chặn thông báo | "Trình duyệt đang chặn thông báo của WRMS. Cho phép trong cài đặt trang của trình duyệt để nhận Cảnh báo đỏ khi đang mở tab khác." | chờ duyệt `[ASSUMPTION]` | Story 12.22 |
| `web.profile.sound` | Hồ sơ (Web-3), công tắc | "Âm báo khi có Cảnh báo đỏ" | chờ duyệt `[ASSUMPTION]` | `review-web-accessibility.md` L9 |

**Hộp thoại (`web-modal`).** Mọi hộp có Hủy (`web.btn.cancel`) đầu hàng, trừ `web.modal.session` (không Hủy) và `web.modal.discard` (Hủy mang nhãn "Ở lại"). "(phá hủy)": nút hành động kiểu phá hủy của `web-modal`. Ô ghi "(bắt buộc)" thì chữ nhãn trên màn có đúng chữ đó, ví dụ "Lý do (bắt buộc)"; ô trống khi gửi hiện câu lỗi ở bảng Câu lỗi.

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `web.modal.receive` | Tiếp nhận và chuyển… | Tiêu đề "Tiếp nhận và chuyển Nhóm"; thân "Chọn Cán bộ phường phụ trách Nhóm này tới khi xong."; mỗi dòng: họ tên · "N Nhóm đang mở"; khối "Gợi ý phân luồng (tham khảo)"; nút "Tiếp nhận và chuyển" | chờ duyệt `[ASSUMPTION]` | FR-16, FR-18; Story 4.3 |
| `web.modal.confirm-hazard-admin` | Xác nhận Cờ…, Admin, Nhóm ở Submitted | Tiêu đề "Xác nhận Cờ nguy hại và chuyển Nhóm"; thân "Nhóm được tiếp nhận và chuyển cho Cán bộ phường được chọn. Người gửi nhận lời khuyên an toàn."; danh sách như `web.modal.receive`; nút "Xác nhận Cờ và chuyển" | chờ duyệt `[ASSUMPTION]` | FR-52; Story 12.15 |
| `web.modal.confirm-hazard` | Xác nhận Cờ…, Cán bộ phụ trách | Tiêu đề "Xác nhận Cờ nguy hại?"; thân "Nhiệm vụ đang tạm dừng sẽ bị thu hồi với lý do Phát hiện chất thải nguy hại. Người gửi nhận lời khuyên an toàn."; nút "Xác nhận Cờ" | chờ duyệt `[ASSUMPTION]` | FR-52; Story 12.15 |
| `web.modal.raise-hazard` | Gắn Cờ nguy hại… | Tiêu đề "Gắn Cờ nguy hại"; ô "Lý do" (bắt buộc); Admin có thêm danh sách chọn Cán bộ phụ trách; nút "Gắn Cờ" | chờ duyệt `[ASSUMPTION]` | Story 12.16 |
| `web.modal.reject` | Từ chối Phản ánh… | Tiêu đề "Từ chối Phản ánh này?"; ô "Lý do" (bắt buộc; Người gửi thấy nguyên văn); thân "Ảnh, mô tả và vị trí bị ẩn ngay, xóa sau 90 ngày. Không hoàn tác được."; nút "Từ chối Phản ánh" (phá hủy) | chờ duyệt `[ASSUMPTION]` | FR-17, FR-41; Story 4.6 |
| `web.modal.close` | Đóng Ngoài thẩm quyền… | Tiêu đề "Đóng Nhóm vì Ngoài thẩm quyền?"; lý do cố định `web.closed.reason`; ô "Ghi chú" (tùy chọn; Người gửi thấy); thân "Mọi Người gửi được báo. Nhóm đã đóng không mở lại."; nút "Đóng Nhóm" (phá hủy) | chờ duyệt `[ASSUMPTION]` | FR-56; Story 12.8 |
| `web.modal.merge` | Gộp vào Nhóm khác… | Tiêu đề "Gộp vào Nhóm khác"; danh sách Nhóm đang mở trong bán kính (Loại phản ánh, khoảng cách, trạng thái); nút "Gộp" | chờ duyệt `[ASSUMPTION]` | FR-14; Story 4.4 |
| `web.modal.split` | Tách khỏi Nhóm… | Tiêu đề "Tách Phản ánh khỏi Nhóm?"; thân "Phản ánh thành Nhóm mới ở Chờ tiếp nhận và về Hàng chờ."; nút "Tách" | chờ duyệt `[ASSUMPTION]` | FR-14; Story 4.5 |
| `web.modal.transfer` | Chuyển lại quyền phụ trách… | Tiêu đề "Chuyển lại quyền phụ trách"; danh sách như `web.modal.receive`, trừ người đang phụ trách; nút "Chuyển" | chờ duyệt `[ASSUMPTION]` | FR-18; Story 4.11 |
| `web.modal.category` | Sửa Loại phản ánh… | Tiêu đề "Sửa Loại phản ánh"; danh sách Lĩnh vực và Loại phản ánh; nút "Lưu Loại phản ánh" | chờ duyệt `[ASSUMPTION]` | FR-13; Story 4.7, 12.7 |
| `web.modal.ycbs` | Gửi Yêu cầu bổ sung… | Tiêu đề "Gửi Yêu cầu bổ sung"; ô "Nội dung cần hỏi" (Người gửi thấy nguyên văn); nút "Gửi yêu cầu" | chờ duyệt `[ASSUMPTION]` | FR-21; Story 5.6 |
| `web.modal.cancel` | Thu hồi… | Tiêu đề "Thu hồi Nhiệm vụ này?"; ô "Lý do" (bắt buộc; Người nhận thấy); nút "Thu hồi" (phá hủy) | chờ duyệt `[ASSUMPTION]` | FR-43; Story 6.3 |
| `web.modal.reassign` | Giao lại… | Tiêu đề "Giao lại Nhiệm vụ"; Đơn vị (cố định), ô Người nhận (mỗi người kèm "N Nhiệm vụ đang mở"), ô Hạn chót (điền sẵn); nút "Giao lại" | chờ duyệt `[ASSUMPTION]`; "Giao lại" nguyên văn Story 6.5 | FR-25; Story 6.5 |
| `web.modal.deadline` | Đổi Hạn chót… | Tiêu đề "Đổi Hạn chót"; ô Hạn chót mới; thân "Người nhận được báo."; nút "Đổi Hạn chót" | chờ duyệt `[ASSUMPTION]` | FR-22; Story 5.5 |
| `web.modal.decline` | Xét lý do từ chối… | Tiêu đề "Xét lý do từ chối"; Đơn vị, Người nhận, Hạn chót, lý do, thời điểm từ chối; nút "Không chấp nhận lý do", "Chấp nhận lý do" | chờ duyệt `[ASSUMPTION]` | FR-28; Story 7.7 |
| `web.modal.ext-notified` | Ghi đã báo… | Tiêu đề "Ghi đã báo"; ô thời điểm báo, ô kênh (`web.ext.channels`), ô "Ghi chú"; nút "Ghi đã báo" | chờ duyệt `[ASSUMPTION]` | FR-59; Story 12.4 |
| `web.modal.ext-result` | Ghi kết quả… | Tiêu đề "Ghi kết quả"; ô "Ghi chú" (bắt buộc), ảnh (tùy chọn); nút "Ghi kết quả" | chờ duyệt `[ASSUMPTION]` | FR-59; Story 12.4 |
| `web.modal.return` | Trả lại… ở `web-compare` | Tiêu đề "Trả lại Nhiệm vụ"; ô "Lý do" (bắt buộc; Người nhận thấy); nút "Trả lại" | chờ duyệt `[ASSUMPTION]` | FR-30; Story 8.5 |
| `web.modal.account` | Tạo tài khoản…, Sửa… ở Web-15 | Tiêu đề "Tạo tài khoản cán bộ" / "Sửa tài khoản"; ô họ tên, tên đăng nhập, vai trò, Đơn vị xử lý (với Cán bộ phòng ban), mật khẩu ban đầu; nút "Tạo tài khoản" / "Lưu" | chờ duyệt `[ASSUMPTION]` | FR-3; Story 1.4 |
| `web.modal.account-lock` | Khóa… ở Web-15 | Tiêu đề "Khóa tài khoản {họ tên}?"; thân "Người này không đăng nhập được nữa; mọi phiên đang mở bị đăng xuất. Mở khóa được bất cứ lúc nào."; Cán bộ phường còn phụ trách: "{họ tên} đang phụ trách {N} Nhóm đang mở. Chuyển lại quyền phụ trách các Nhóm này." kèm liên kết "Xem {N} Nhóm"; Cán bộ phòng ban còn việc: "{họ tên} đang nhận {N} Nhiệm vụ đang mở. Cán bộ phụ trách các Nhóm đó được báo để thu hồi và giao lại."; nút "Khóa tài khoản" (phá hủy) | chờ duyệt `[ASSUMPTION]` | FR-3, FR-43; Story 1.5, 1.14, 4.11 |
| `web.modal.password-reset` | Đặt lại mật khẩu… ở Web-15 | Tiêu đề "Đặt lại mật khẩu cho {họ tên}"; ô "Mật khẩu mới" có nút hiện, ẩn (`web.sr.password-toggle`); dòng quy tắc như `web.err.password-rule`; dòng hệ quả ngay trên nút "Lưu xong, mọi phiên của người này bị đăng xuất và lần đăng nhập tới phải đổi mật khẩu. Báo mật khẩu mới cho người này trực tiếp; WRMS không gửi."; nút "Đặt lại mật khẩu" | chờ duyệt `[ASSUMPTION]` | FR-3; Story 1.5 |
| `web.modal.catalog` | Thêm Lĩnh vực…, Thêm Loại phản ánh…, Đổi tên hiển thị… ở Web-16 | Tiêu đề "Thêm Lĩnh vực" / "Thêm Loại phản ánh" / "Đổi tên hiển thị"; Lĩnh vực: ô "Mã" (chỉ khi thêm, dòng "Mã không đổi được sau khi tạo.") và "Tên hiển thị"; Loại phản ánh: ô "Lĩnh vực" (chỉ khi thêm) và "Tên"; đổi tên: mã và Lĩnh vực chỉ đọc; mã trùng: lỗi dưới ô Mã; nút "Thêm" / "Lưu" | chờ duyệt `[ASSUMPTION]` | FR-4; Story 1.11 |
| `web.modal.unit` | Thêm Đơn vị…, Sửa… ở Web-17 | Tiêu đề "Thêm Đơn vị xử lý" / "Sửa Đơn vị xử lý"; ô "Mã" (chỉ khi thêm), "Tên", "Loại" (phòng chuyên môn / đơn vị sự nghiệp / ngoài UBND), "Chế độ" ("trong hệ thống" / `web.ext.label`); dòng "Chỉ thêm đơn vị đặt tại phường, không thêm cơ quan cấp thành phố."; lỗi 409 dưới ô Chế độ; nút "Thêm Đơn vị" / "Lưu" | chờ duyệt `[ASSUMPTION]` (dòng lưu ý theo Story 1.12) | FR-5; Story 1.12, 12.2 |
| `web.modal.hide` | Ẩn… ở Web-16, Web-17 | Tiêu đề "Ẩn {tên}?"; thân theo dòng: Loại phản ánh "Người dân không chọn được Loại này khi gửi phản ánh mới; phản ánh cũ vẫn hiện đúng tên."; Lĩnh vực "Người dân không chọn được Lĩnh vực này và mọi Loại của nó khi gửi phản ánh mới."; Đơn vị "Đơn vị rời Gợi ý phân luồng, danh sách giao và danh sách chọn khi tạo tài khoản; Nhiệm vụ cũ giữ tên Đơn vị." kèm, khi có, "Đơn vị đang có {N} Nhiệm vụ đang mở; các Nhiệm vụ này không đổi."; dòng "Hiện lại được bất cứ lúc nào."; nút "Ẩn" | chờ duyệt `[ASSUMPTION]` | FR-4, FR-5; Story 1.11, 1.12 |
| `web.modal.rule` | Thêm quy tắc…, Sửa… ở Web-18 | Tiêu đề "Thêm quy tắc phối hợp" / "Sửa quy tắc phối hợp"; ô "Lĩnh vực"; nhóm "Điều kiện (ghép bằng 'và')": Loại phản ánh (chọn nhiều, trong Lĩnh vực), Từ khóa (dòng "So không dấu, không phân biệt hoa thường."), "Gửi trong khung giờ đêm ({giờ bắt đầu} đến {giờ kết thúc})", "Có Cờ nguy hại"; không chọn điều kiện nào: dòng "Không có điều kiện: quy tắc áp cho mọi Phản ánh của Lĩnh vực này."; ô "Đơn vị phối hợp" (không có Đơn vị đang ẩn); `web.rule.version` ngay trên nút; nút "Lưu quy tắc" | chờ duyệt `[ASSUMPTION]` | FR-57; Story 12.2; memlog 27/11 |
| `web.modal.rule-delete` | Xóa quy tắc… ở Web-18 | Tiêu đề "Xóa quy tắc phối hợp?"; thân tóm tắt quy tắc "{điều kiện} → {Đơn vị phối hợp}"; `web.rule.version` ngay trên nút; nút "Xóa quy tắc" (phá hủy) | chờ duyệt `[ASSUMPTION]` | FR-57; Story 12.2; memlog 27/11 |
| `web.rule.version` | Dòng hệ quả trong `web.modal.rule`, `web.modal.rule-delete` | "Lưu xong tạo phiên bản {n} của bộ quy tắc. Chỉ áp cho Nhóm tiếp nhận sau lúc lưu; Gợi ý phân luồng đã tạo không đổi." | chờ duyệt `[ASSUMPTION]` | FR-57; Story 12.2 |
| `web.rule.current` | Đầu trang Web-18 | "Phiên bản {n} · lưu {thời điểm} · {họ tên}" | chờ duyệt `[ASSUMPTION]` | Story 12.2 |
| `web.modal.rule-lead` | Sửa… ở khối Đơn vị chủ trì mặc định, Web-18 | Tiêu đề "Đơn vị chủ trì mặc định: {Lĩnh vực}"; ô "Đơn vị chủ trì" (chỉ Đơn vị trong hệ thống, không ẩn); `web.rule.version` ngay trên nút; nút "Lưu" | chờ duyệt `[ASSUMPTION]` | FR-57; Story 12.2; AD-18 |
| `web.modal.night-window` | Sửa… ở khối Khung giờ đêm, Web-18 | Tiêu đề "Sửa khung giờ đêm"; hai ô giờ "Bắt đầu", "Kết thúc" (dạng HH:mm, qua nửa đêm được); dòng hệ quả "Khung giờ đêm là cài đặt chung, không theo phiên bản bộ quy tắc. Lưu xong, mọi lần tính Gợi ý phân luồng dùng khung mới."; giờ sai dạng: "Nhập giờ dạng HH:mm, ví dụ 22:00." dưới ô; nút "Lưu khung giờ" | chờ duyệt `[ASSUMPTION]` | FR-35; Story 12.2 |
| `web.modal.discard` | Rời `web-compare` khi còn chữ chưa lưu | Tiêu đề "Bỏ ghi chú Kiểm tra hiện trường?"; nút "Ở lại" (đầu hàng), "Bỏ" (phá hủy) | chờ duyệt `[ASSUMPTION]` | — |
| `web.modal.session` | Hết phiên | Tiêu đề "Đăng nhập lại"; thân `web.err.session` (gắn `aria-describedby`); ô tên đăng nhập (điền sẵn, chỉ đọc), ô mật khẩu (nhận tiêu điểm khi mở); liên kết `web.btn.logout` đầu hàng, nút "Đăng nhập" cuối hàng; không Hủy | nút và liên kết chốt (memlog 27/11); câu chờ duyệt `[ASSUMPTION]` | NFR-5; memlog 23/11, 27/11 |
| `web.session.logout-draft` | Đăng xuất trong `web.modal.session` khi còn chữ chưa gửi | Thân "Chữ đang gõ chưa gửi sẽ mất."; nút "Ở lại" (đầu hàng), "Đăng xuất" (phá hủy) | chờ duyệt `[ASSUMPTION]`; hành vi chốt (memlog 27/11) | memlog 27/11 |
| `web.modal.setting` | Sửa… ở Web-19 | Tiêu đề "Sửa cài đặt: {tên}" (tên hộp nêu tên dòng); tên cài đặt chỉ đọc (dạng `dt`/`dd`, không là nhãn ô); ô "Giá trị ({đơn vị})" (khóa nội dung đồng ý: ô "Nội dung" nhiều dòng, cao tối thiểu 10 dòng, không có dòng Khoảng cho phép); dòng "Khoảng cho phép: {min} đến {max} {đơn vị}."; dòng "Sửa gần nhất {thời điểm} · {họ tên}"; khóa nội dung đồng ý có `web.setting.consent-version` ngay trên nút, gắn vào nút Lưu bằng `aria-describedby`; lỗi `web.err.setting-range` ngay dưới ô, ô gắn `aria-describedby` theo thứ tự lỗi rồi dòng Khoảng cho phép; khóa số điện thoại Công ty môi trường: ô `type="tel"`, được để trống, không có dòng Khoảng cho phép, lỗi định dạng là `message` của backend dưới ô (Story 9.15); nút "Lưu cài đặt" | chờ duyệt `[ASSUMPTION]` | Story 1.13; memlog 27/11 |

**Thành công (`message`) và câu rỗng** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Chỗ | Chuỗi | Loại nguồn |
| --- | --- | --- | --- |
| `web.msg.received` | Sau Tiếp nhận và chuyển | "Đã tiếp nhận và chuyển cho {họ tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.hazard-confirmed` | Sau xác nhận Cờ | Admin: "Đã xác nhận Cờ nguy hại và chuyển cho {họ tên}." / Cán bộ phụ trách: "Đã xác nhận Cờ nguy hại. 1 Nhiệm vụ đã thu hồi." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.hazard-removed` | Sau gỡ Cờ | "Đã gỡ Cờ nguy hại. Nhóm quay về luồng thường." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.hazard-closed` | Kết thúc xử lý nguy hại, kết luận "còn chất thải thông thường" | "Đã ghi Kết thúc xử lý nguy hại. Có thể giao Nhiệm vụ dọn phần còn lại." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.assigned` | Sau giao | Dạng "Đã giao N Nhiệm vụ.": "Đã giao 3 Nhiệm vụ." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.approved` | Duyệt, Nhóm chưa xong | Dạng "Đã duyệt Nhiệm vụ. Nhóm còn N Nhiệm vụ đang mở." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.completed` | Duyệt hoặc Kết thúc xử lý nguy hại làm Nhóm sang Đã xử lý xong | Dạng "Nhóm đã xử lý xong, đã báo kết quả cho N Người gửi.": "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi." | chốt (memlog 23/11 (đỉnh UJ-5)) |
| `web.msg.returned` | Sau Trả lại | "Đã trả lại Nhiệm vụ cho {họ tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.cancelled` | Sau Thu hồi | "Đã thu hồi Nhiệm vụ của {họ tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.saved` | Lưu Mức cuối, xác minh, Loại phản ánh, cài đặt, tài khoản, Đơn vị, danh mục | Dạng "Đã lưu {việc}.": "Đã lưu Mức cuối." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.locked` | Sau Khóa tài khoản | "Đã khóa tài khoản {họ tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.password-reset` | Sau Đặt lại mật khẩu | "Đã đặt lại mật khẩu cho {họ tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.hidden` | Sau Ẩn | "Đã ẩn {tên}." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.revealed` | Sau Mở lại dữ liệu đang ẩn (`role="status"`) | "Đã mở lại dữ liệu đang ẩn. Lần mở đã ghi vào lịch sử." | chờ duyệt `[ASSUMPTION]` |
| `web.msg.rule-saved` | Sau lưu hay xóa quy tắc phối hợp | "Đã lưu bộ quy tắc phiên bản {n}." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.queue` | Hàng chờ rỗng | "Hàng chờ trống." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.todo` | Cần xử lý, cả ba khối rỗng | "Không còn việc cần xử lý." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.block` | Một khối của Cần xử lý rỗng | Dạng "Không có {tên khối}.": "Không có Minh chứng chờ nghiệm thu." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.groups` | Tất cả Nhóm, Nhóm của tôi | "Chưa có Nhóm nào." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.tasks` | Nhiệm vụ | "Chưa có Nhiệm vụ nào." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.hazard` | Nhóm nguy hại | "Không có Nhóm nguy hại." | chờ duyệt `[ASSUMPTION]` |
| `web.empty.filter` | Mọi danh sách khi lọc rỗng | "Không có kết quả khớp bộ lọc." + `web.btn.clear-filter` | chờ duyệt `[ASSUMPTION]` |
| `web.empty.chart` | Tổng quan, không có số liệu | "Chưa có số liệu trong khoảng thời gian này." | chờ duyệt `[ASSUMPTION]` |
| `web.map.rejected-area` | Nhãn ở giữa Khu vực trên `web-map` | "{Khu vực} · {N} bị từ chối" | chờ duyệt `[ASSUMPTION]` |
| `web.map.rejected-title` | Tiêu đề khối dưới bản đồ khi bật Đã từ chối | "Phản ánh bị từ chối theo Khu vực ({số Khu vực})" | chờ duyệt `[ASSUMPTION]` |
| `web.map.rejected-row` | Dòng của khối trên | Dòng chính "{Khu vực} · {N} Phản ánh bị từ chối"; dòng phụ "Không có vị trí chính xác; đếm theo Khu vực của Phản ánh" | chờ duyệt `[ASSUMPTION]` |
| `web.empty.map` | Bản đồ, không có điểm khớp | "Không có điểm nào khớp khoảng thời gian và bộ lọc." + `web.btn.clear-filter` | chờ duyệt `[ASSUMPTION]` |
| `web.empty.hidden` | Dữ liệu ẩn (Web-20) rỗng | "Không có dữ liệu đang ẩn." | chờ duyệt `[ASSUMPTION]` |

**Câu lỗi và lý do khóa** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Tình huống | Câu | Hành động | Loại nguồn |
| --- | --- | --- | --- | --- |
| `web.err.login` | Sai tên đăng nhập hoặc mật khẩu (401) | `message` của backend, một câu cho cả hai trường hợp | Nhập lại | backend (Story 1.3) |
| `web.err.login-locked` | Sai 5 lần liên tiếp (`LOGIN_LOCKED`) | `message` của backend; khi không có: "Đăng nhập sai 5 lần liên tiếp. Thử lại sau 15 phút."; backend trả giờ mở lại thì dạng "Thử lại sau {giờ}." | Chờ 15 phút | chờ duyệt `[ASSUMPTION]` |
| `web.err.account-locked` | Tài khoản bị Admin khóa (`ACCOUNT_LOCKED`) | "Tài khoản đang bị khóa. Liên hệ Admin của phường." | — | chờ duyệt `[ASSUMPTION]` |
| `web.err.wrong-platform` | Tài khoản Cán bộ phòng ban đăng nhập web (`WRONG_PLATFORM`) | "Tài khoản Cán bộ phòng ban dùng app WRMS trên điện thoại, không đăng nhập trên web." | — | diễn đạt lại (FR-2; Story 1.3) |
| `web.err.session` | Hết phiên sau 8 giờ không hoạt động | "Phiên làm việc đã hết sau 8 giờ không hoạt động. Đăng nhập lại để tiếp tục; trang đang mở được giữ. Muốn dùng tài khoản khác, hãy đăng xuất." | Đăng nhập | chờ duyệt `[ASSUMPTION]` |
| `web.err.forbidden` | 403 | "Tài khoản không có quyền mở trang này." | Về màn đầu | chờ duyệt `[ASSUMPTION]` |
| `web.err.not-found` | 404, gồm ngoài phạm vi | "Không tìm thấy mục này, hoặc mục không thuộc phạm vi của tài khoản." | Quay lại | chờ duyệt `[ASSUMPTION]` |
| `web.err.invalid-state` | 409 `INVALID_STATE` | "Nhóm vừa được người khác cập nhật. Trang đã tải lại trạng thái mới." (với Nhiệm vụ: "Nhiệm vụ vừa được…") | Xem lại rồi làm tiếp | chờ duyệt `[ASSUMPTION]` |
| `web.err.reveal-gone` | Mở lại khi dữ liệu đã xóa hoặc không còn gì ẩn (409 `INVALID_STATE`) | "Dữ liệu của Phản ánh này đã bị xóa hoặc không còn ẩn." | — | chờ duyệt `[ASSUMPTION]` (Story 11.8) |
| `web.err.merged` | `GROUP_MERGED` | "Nhóm này đã được gộp vào Nhóm khác." + liên kết tới Nhóm đích | Mở Nhóm đích | chờ duyệt `[ASSUMPTION]` |
| `web.err.partial-assign` | Giao lỗi một phần | Dạng "Đã giao N/M Nhiệm vụ. Dòng lỗi ghi lý do bên cạnh.": "Đã giao 2/3 Nhiệm vụ…" | Giao lại các dòng lỗi | chờ duyệt `[ASSUMPTION]` |
| `web.err.geo-denied` | Trình duyệt bị từ chối quyền vị trí | "Chưa lấy được vị trí. Ảnh hiện trường cần có vị trí. Chrome: bấm biểu tượng bên trái địa chỉ trang → Quyền → Vị trí. Safari: bấm aA → Cài đặt trang web → Vị trí. Cho phép rồi chụp lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10; đường đi cài đặt kiểm trên máy thật) |
| `web.err.geo-timeout` | Không lấy được vị trí sau khoảng 15 giây (`TIMEOUT`, `POSITION_UNAVAILABLE`) | "Chưa lấy được vị trí. Ra chỗ thoáng hơn rồi lấy lại." | `web.btn.geo-retry` | chờ duyệt `[ASSUMPTION]` |
| `web.err.camera-blocked` | Trình duyệt chặn máy ảnh | "Trình duyệt đang chặn máy ảnh của WRMS. Chrome: bấm biểu tượng bên trái địa chỉ trang → Quyền → Máy ảnh. Safari: bấm aA → Cài đặt trang web → Máy ảnh. Cho phép rồi bấm Chụp ảnh lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10; đường đi cài đặt kiểm trên máy thật) |
| `web.err.need-photo` | Bước bắt buộc ảnh mới mà chưa có ảnh (Kết thúc xử lý nguy hại; gỡ Cờ khi cần ảnh mới) | "Chụp ít nhất một ảnh tại hiện trường." | Chụp ảnh | chờ duyệt `[ASSUMPTION]` |
| `web.err.photo-no-location` | Ảnh chưa có vị trí ở bước bắt buộc vị trí | "Ảnh chưa có vị trí. Cho phép vị trí rồi chụp lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10) |
| `web.err.need-conclusion` | Bấm ghi Kết thúc xử lý nguy hại khi chưa chọn kết luận | "Chọn kết luận: hiện trường sạch hoặc còn chất thải thông thường." | Chọn kết luận | chờ duyệt `[ASSUMPTION]`; hai kết luận nguyên văn PRD (FR-55) |
| `web.err.need-assignee` | Bấm giao khi dòng đang chọn chưa có Người nhận | Dạng "Chọn Người nhận cho {Đơn vị}.": "Chọn Người nhận cho Phòng Văn hóa - Xã hội." | Chọn người | chờ duyệt `[ASSUMPTION]` |
| `web.err.need-deadline` | Bấm giao khi dòng đang chọn chưa có Hạn chót | Dạng "Chọn Hạn chót cho {Đơn vị}." | Chọn Hạn chót | chờ duyệt `[ASSUMPTION]` |
| `web.err.deadline-past` | Hạn chót không ở tương lai (giao, Giao lại, Đổi Hạn chót, gỡ Cờ) | "Hạn chót phải sau thời điểm hiện tại." | Sửa Hạn chót | chờ duyệt `[ASSUMPTION]` |
| `web.err.form-summary` | Bấm gửi khi có từ hai chỗ lỗi (biểu mẫu, `web-routing-table`) | Dạng "Còn N chỗ cần sửa trước khi {việc}.": "Còn 2 chỗ cần sửa trước khi giao." | Tiêu điểm tới chỗ đầu tiên | chờ duyệt `[ASSUMPTION]` |
| `web.err.need-officer` | Bấm nút ghi ở hộp chọn Cán bộ phường khi chưa chọn ai | "Chọn một Cán bộ phường." | Chọn người | chờ duyệt `[ASSUMPTION]` |
| `web.err.required-reason` | Ô Lý do trống (Từ chối Phản ánh, Thu hồi, Trả lại, Gắn Cờ, Gỡ Cờ) | Dạng "Nhập lý do. {Người đọc} sẽ đọc nguyên văn.": "Nhập lý do. Người gửi sẽ đọc nguyên văn." (Thu hồi, Trả lại: "Người nhận"; Gắn Cờ, Gỡ Cờ: câu "Nhập lý do.") | Nhập lý do | chờ duyệt `[ASSUMPTION]` |
| `web.err.required-note` | Ô Ghi chú bắt buộc trống (`web.modal.ext-result`) | "Nhập ghi chú kết quả của Đơn vị." | Nhập ghi chú | chờ duyệt `[ASSUMPTION]` |
| `web.err.password-rule` | Mật khẩu mới chưa đạt quy tắc | "Mật khẩu mới cần ít nhất 8 ký tự và khác mật khẩu hiện tại." | Nhập lại | chờ duyệt `[ASSUMPTION]` (Story 1.3 đang hiểu) |
| `web.err.password-mismatch` | Ô nhập lại không khớp mật khẩu mới | "Hai lần nhập mật khẩu mới chưa khớp." | Nhập lại | chờ duyệt `[ASSUMPTION]` |
| `web.err.setting-range` | Giá trị setting sai kiểu hoặc ngoài khoảng (400) | `message` của backend dưới ô; khi không có: dạng "Giá trị phải từ {min} đến {max}." | Sửa giá trị | chờ duyệt `[ASSUMPTION]` (Story 1.13) |
| `web.err.username-taken` | Tạo tài khoản trùng tên đăng nhập | `message` của backend; khi không có: "Tên đăng nhập này đã có. Chọn tên khác." | Đổi tên | chờ duyệt `[ASSUMPTION]` |
| `web.lock.hazard` | Giao, Giao lại cho Đơn vị trong hệ thống; Đóng Ngoài thẩm quyền khi Cờ Đã xác nhận | "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" | — | nguyên văn PRD (FR-53) |
| `web.lock.final-priority` | Giao khi chưa có Mức cuối | "Nhóm chưa có Mức cuối" | Đặt Mức cuối | nguyên văn Story 6.1 |
| `web.lock.accept-first` | Thu hồi khi Nhiệm vụ Chờ nghiệm thu | "Phải Nghiệm thu trước" | Nghiệm thu… | nguyên văn Story 6.3 |
| `web.lock.merge-pending` | Xác nhận hoặc gỡ Cờ khi còn Đề xuất gom chờ duyệt | "Còn Đề xuất gom chờ duyệt. Admin xác nhận hoặc bác đề xuất trước." | — | diễn đạt lại (Story 12.15, 12.17) |
| `web.lock.merge-pending-receive` | Tiếp nhận và chuyển khi còn Đề xuất gom chờ duyệt | "Còn Đề xuất gom chờ duyệt. Xác nhận hoặc bác đề xuất trước khi tiếp nhận." | Bước Đề xuất gom | chờ duyệt `[ASSUMPTION]` (Story 4.9; W9) |
| `web.lock.all-photos-removed` | Tiếp nhận khi mọi ảnh của Nhóm bị loại | "Mọi ảnh của Nhóm đã bị loại; Nhóm chưa tiếp nhận được." | Từ chối Phản ánh… | chờ duyệt `[ASSUMPTION]` (FR-15) |
| `web.lock.hazard-pending` | Từ chối Phản ánh, Loại ảnh mang nhãn nguy hại hoặc y tế, Đóng Ngoài thẩm quyền khi Cờ Chờ xác nhận | "Nhóm có Cờ nguy hại chờ xác nhận. Xác nhận hoặc gỡ Cờ trước." | Bước Cờ nguy hại | diễn đạt lại (Story 12.14) |
| `web.lock.open-tasks` | Đóng Ngoài thẩm quyền khi còn Nhiệm vụ đang mở | "Còn Nhiệm vụ đang mở. Thu hồi Nhiệm vụ hoặc xét xong lý do từ chối trước." | — | diễn đạt lại (Story 12.8) |
| `web.lock.no-unit` | Giao khi không dòng nào được chọn | "Chọn ít nhất một Đơn vị để giao." | — | chờ duyệt `[ASSUMPTION]` |
| `web.lock.locating` | Nút ghi khi đang chờ vị trí của ảnh | "Đang lấy vị trí của ảnh." | Chờ | chờ duyệt `[ASSUMPTION]` |
| `web.lock.self` | Nút Khóa ở dòng của chính tài khoản đang đăng nhập (Web-15) | "Không khóa được tài khoản đang đăng nhập." | — | chờ duyệt `[ASSUMPTION]` (Story 1.5 đang hiểu) |
| `web.lock.pilot-domain` | Nút Ẩn của Lĩnh vực thí điểm (Web-16) | "Lĩnh vực thí điểm không ẩn được; chỉ đổi được tên hiển thị." | — | diễn đạt lại (FR-4) |

**Nhãn nút và liên kết Web** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Nhãn | Dùng ở | Loại nguồn |
| --- | --- | --- | --- |
| `web.btn.login` | "Đăng nhập" | Web-1; `web.modal.session` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.logout` | "Đăng xuất" | Menu tài khoản; Web-3; `web.modal.session` (liên kết đầu hàng) | chờ duyệt `[ASSUMPTION]` |
| `web.btn.password` | "Đổi mật khẩu" | Web-2; Web-3 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.receive` | "Tiếp nhận và chuyển…" | Bước Tiếp nhận và chuyển (Admin) | chờ duyệt `[ASSUMPTION]`; tên thao tác theo memlog 23/11, W-Mật độ |
| `web.btn.merge-decide` | "Xác nhận gom" / "Bác đề xuất" | Bước Đề xuất gom | chờ duyệt `[ASSUMPTION]` |
| `web.btn.flag-decide` | "Giữ ảnh" / "Loại ảnh" | Bước Ảnh bị gắn cờ | chờ duyệt `[ASSUMPTION]` |
| `web.btn.category` | "Sửa Loại phản ánh…"; với gợi ý theo Nhãn ảnh: "Đổi Loại" | Bước Loại phản ánh; Phản ánh trong Nhóm | chờ duyệt `[ASSUMPTION]` |
| `web.btn.representative` | "Đặt làm Phản ánh đại diện" | Phản ánh trong Nhóm (Admin) | chờ duyệt `[ASSUMPTION]` |
| `web.btn.reject` | "Từ chối Phản ánh…" | Phản ánh trong Nhóm (Admin) | chờ duyệt `[ASSUMPTION]`; W-Mật độ |
| `web.btn.close` | "Đóng Ngoài thẩm quyền…" | Cuối `web-action-panel` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.merge-split` | "Gộp vào Nhóm khác…" / "Tách khỏi Nhóm…" | Khung của Admin; Phản ánh trong Nhóm | chờ duyệt `[ASSUMPTION]` |
| `web.btn.transfer` | "Chuyển lại quyền phụ trách…" | Khung của Admin, Nhóm đã chuyển | chờ duyệt `[ASSUMPTION]` |
| `web.btn.hazard` | "Xác nhận Cờ…" / "Gỡ Cờ…" / "Gắn Cờ nguy hại…"; trong biểu mẫu gỡ: "Gỡ Cờ" | Bước Cờ nguy hại; cuối khung | chờ duyệt `[ASSUMPTION]`; "Gắn Cờ nguy hại" theo Story 12.16 |
| `web.btn.final-priority` | "Lưu Mức cuối" | Bước Mức cuối | chờ duyệt `[ASSUMPTION]` |
| `web.btn.field-check` | "Lưu xác minh" | Bước Xác minh hiện trường | chờ duyệt `[ASSUMPTION]` |
| `web.btn.capture` | "Chụp ảnh" | Mọi bước có chụp ảnh; Kiểm tra hiện trường | chờ duyệt `[ASSUMPTION]` |
| `web.btn.add-unit` | "Thêm Đơn vị…" | `web-routing-table` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.assign-n` | Dạng "Giao N Nhiệm vụ": "Giao 3 Nhiệm vụ" | `web-routing-table` | chốt (memlog 23/11) |
| `web.btn.task-row` | "Nghiệm thu…" / "Thu hồi…" / "Giao lại…" / "Đổi Hạn chót…" / "Xét lý do từ chối…" / "Ghi đã báo…" / "Ghi kết quả…" | Dòng Nhiệm vụ | chờ duyệt `[ASSUMPTION]`; "Giao lại" nguyên văn Story 6.5 |
| `web.btn.ycbs` | "Gửi Yêu cầu bổ sung…" | Phản ánh trong Nhóm (Cán bộ phụ trách) | chờ duyệt `[ASSUMPTION]` |
| `web.btn.compare` | "Trả lại…" / "Duyệt" | Chân `web-compare` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.hazard-close` | Chưa chọn kết luận: "Ghi Kết thúc xử lý nguy hại"; đã chọn: "Ghi Kết thúc: hiện trường sạch" / "Ghi Kết thúc: còn chất thải thông thường" | Bước Kết thúc xử lý nguy hại | chờ duyệt `[ASSUMPTION]`; kết luận nguyên văn PRD (FR-55) |
| `web.btn.geo-retry` | "Lấy lại vị trí" | Bước có chụp ảnh, khi vị trí hết giờ | chờ duyệt `[ASSUMPTION]` |
| `web.btn.session-continue` | "Tiếp tục làm việc" | `web.session.warn` (trên trang hoặc trong `web-modal` đang mở) | chờ duyệt `[ASSUMPTION]` |
| `web.btn.chart-table` | "Xem dạng bảng" / "Xem dạng biểu đồ" | `web-chart` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.reveal` | "Mở lại dữ liệu đang ẩn" | Chi tiết Phản ánh (Admin) | nguyên văn Story 11.8 |
| `web.btn.export` | "Xuất CSV" | Web-21 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.account-create` | "Tạo tài khoản…" | Web-15 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.notify-on` | "Bật thông báo" / liên kết "Để sau" | `web.band.invite`; Web-3 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.cancel` | "Hủy" | Mọi `web-modal`, trừ `web.modal.session`; trong `web.modal.discard` mang nhãn "Ở lại" | spine |
| `web.btn.clear-filter` | "Bỏ lọc" | Lọc rỗng | chờ duyệt `[ASSUMPTION]` |
| `web.link.view` | "Xem" | `web-alert-band` | chờ duyệt `[ASSUMPTION]`; W-Mật độ |
| `web.notif.see-all` | "Xem tất cả" | `web-notification-popover` | chốt (memlog 23/11) |
| `web.link.back` | Dạng "Quay lại {tên danh sách}": "Quay lại Nhiệm vụ" | `web-page-header` | chờ duyệt `[ASSUMPTION]` |

**Nhãn đọc Web** (Loại nguồn: spine).

| id | Điều khiển hoặc vùng | Nhãn đọc |
| --- | --- | --- |
| `web.sr.band` | `web-alert-band` (`region`) | "Cảnh báo đỏ" |
| `web.sr.band-link` | Liên kết Xem của dải | "Xem Nhóm Rác tồn đọng" / "Xem 3 Nhóm nguy hại chờ xác nhận" |
| `web.sr.skip` | Liên kết bỏ qua | "Tới nội dung chính" |
| `web.sr.nav` | Sider (`nav`) | "Menu chính" |
| `web.sr.menu-collapse` | Nút thu gọn Sider | "Thu gọn menu" / "Mở rộng menu" |
| `web.sr.menu-open` | Nút menu dưới 768px | "Mở menu" |
| `web.sr.badge` | Huy hiệu Hàng chờ | "Hàng chờ, 6 Nhóm chờ tiếp nhận" |
| `web.sr.bell` | Chuông | "Thông báo, 3 chưa đọc" |
| `web.sr.split-list` | Danh sách Hàng chờ (`listbox`) | "Nhóm trong Hàng chờ, 6 Nhóm"; khi chia khối, theo khối: "Chờ tiếp nhận, 6 Nhóm", "Cờ chờ xác nhận, 1 Nhóm" |
| `web.sr.queue-left` | Sau khi một Nhóm rời Hàng chờ (`role="status"`), một câu duy nhất | Dạng "{câu thành công của lệnh} Còn N Nhóm. Đang chọn: {Loại phản ánh}.": "Đã tiếp nhận và chuyển cho {họ tên}. Còn 5 Nhóm. Đang chọn: Cống, mương tắc." |
| `web.sr.sort` | Nút sắp ở tiêu đề cột | "Sắp theo Hạn chót"; chiều sắp đọc qua `aria-sort` |
| `web.sr.table-result` | Sau lọc, sắp, đổi trang (`role="status"`) | "12 Nhiệm vụ, trang 1 trên 1" |
| `web.sr.pagination` | `nav` của phân trang | "Phân trang" |
| `web.sr.page-prev` / `web.sr.page-next` | Nút trang trước, trang sau của `Pagination` | "Trang trước" / "Trang sau" (chờ duyệt `[ASSUMPTION]`; lấy theo locale `vi_VN` của Ant Design khi khớp) |
| `web.sr.password-toggle` | Nút hiện, ẩn mật khẩu ở Web-1, Web-2, Web-3, `web.modal.session` | "Hiện mật khẩu" / "Ẩn mật khẩu" (chờ duyệt `[ASSUMPTION]`) |
| `web.sr.minimap` | Bản đồ nhỏ ở Hàng chờ, Chi tiết Nhóm | "Bản đồ nhỏ, 1 ghim; địa chỉ ghi bên dưới" (chờ duyệt `[ASSUMPTION]`) |
| `web.sr.officer-group` | Nhóm radio chọn Cán bộ phường trong hộp Tiếp nhận và chuyển… | "Cán bộ phường phụ trách" (chờ duyệt `[ASSUMPTION]`) |
| `web.sr.row-edit` | Nút trong dòng bảng Quản trị ("Sửa…", "Khóa…", "Ẩn…") | Dạng "{nhãn nút} {tên dòng}", ví dụ "Sửa… Hạn chót mặc định khi giao" (chờ duyệt `[ASSUMPTION]`) |
| `web.sr.chip` | Chip lọc (`checkbox`) | Bắt đầu bằng chữ nhìn thấy: "Chưa đọc 2, lọc Nhiệm vụ" |
| `web.sr.routing-cell` | Ô trong dòng `web-routing-table` | "Chọn Phòng Văn hóa - Xã hội để giao" / "Chủ trì: Phòng Văn hóa - Xã hội" / "Người nhận cho Phòng Văn hóa - Xã hội" / "Hạn chót cho Phòng Văn hóa - Xã hội" |
| `web.sr.action-panel` | `web-action-panel` (`region`) | "Việc cần làm"; Lãnh đạo: "Theo dõi" |
| `web.sr.photo` | Ảnh ở khung chi tiết Hàng chờ và Chi tiết Nhóm; ảnh vừa mở lại ở Web-20 | "Ảnh 1 trên 3 của Phản ánh đại diện, 14/11/2026 · 06:40"; Web-20: "Ảnh 1 trên 2 của Phản ánh bị từ chối, 05/09/2026 · 08:40" |
| `web.sr.stat` | `web-stat-card` (liên kết) | "12 Nhóm Đang xử lý, tháng 11. Mở danh sách" |
| `web.sr.compare` | Ảnh và nút ở `web-compare` | Ảnh: "Trước xử lý, ảnh 1 trên 3, 14/11/2026 · 06:40"; nút "Ảnh trước đó", "Ảnh tiếp theo" |
| `web.sr.chart` | Bảng số liệu thay thế của `web-chart` | Ví dụ "Tỷ lệ đúng hạn theo Đơn vị xử lý: Phòng Kinh tế, Hạ tầng và Đô thị 82%; Phòng Văn hóa - Xã hội 90%" |
| `web.sr.map` | `web-map` | "Bản đồ điểm nóng, 24 điểm. Danh sách điểm ở dưới bản đồ."; khi bật Đã từ chối: "Bản đồ điểm nóng, {N} điểm và {M} Khu vực có Phản ánh bị từ chối. Danh sách ở dưới bản đồ." |

**Chuỗi lấy từ mock 27/11** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác; hình ở W-Đăng nhập, W-Thông báo, W-Nhóm nguy hại, W-Tổng quan, W-Quản trị, W-Hộp thoại).

| id | Chỗ | Chuỗi | Loại nguồn |
| --- | --- | --- | --- |
| `web.login.fields` | Web-1; `web.modal.session` | Nhãn ô "Tên đăng nhập" / "Mật khẩu" | chờ duyệt `[ASSUMPTION]` |
| `web.password.fields` | Web-2; đổi mật khẩu từ Web-3 | "Mật khẩu hiện tại" / "Mật khẩu mới" / "Nhập lại mật khẩu mới" | chờ duyệt `[ASSUMPTION]` |
| `web.password.hint` | Dưới ô Mật khẩu mới | "Tối thiểu 8 ký tự, khác mật khẩu hiện tại." | chờ duyệt `[ASSUMPTION]` (quy tắc như `web.err.password-rule`) |
| `web.password.why` | Web-2, dưới tiêu đề | "Tài khoản cần đổi mật khẩu trước khi dùng WRMS." | chờ duyệt `[ASSUMPTION]` |
| `web.profile.sections` | Web-3, tên khối và nút | "Ảnh đại diện" / "Thông tin tài khoản" / "Đổi mật khẩu"; hồ sơ có họ tên, năm sinh, số điện thoại, email, tên đăng nhập, vai trò, đơn vị xử lý và chức vụ chỉ đọc; nút "Lưu hồ sơ" | chờ duyệt `[ASSUMPTION]` |
| `web.notif.titles` | `web-notification-popover`, Web-12, dòng chính | Dạng "{loại sự kiện}: {Loại phản ánh}": "Nhóm mới được chuyển", "Nhóm nguy hại được chuyển", "Minh chứng chờ nghiệm thu", "Người nhận từ chối", "Nhiệm vụ quá hạn", "Ngoài hệ thống quá hạn, chưa có kết quả", "Người gửi đã trả lời Yêu cầu bổ sung"; dòng phụ: người liên quan khi có · Khu vực · thời điểm; thông báo Nhóm nguy hại thêm "Cờ Đã xác nhận" khi Cờ đã xác nhận | backend dựng (Story 9.8); mẫu chờ duyệt `[ASSUMPTION]` |
| `web.notif.moved` | Thông báo cũ của Nhóm đã chuyển cho người khác | "Nhóm đã chuyển cho Cán bộ phường khác." | chờ duyệt `[ASSUMPTION]` (Story 9.8 "câu chung") |
| `web.hazard.columns` | Web-11, tiêu đề cột | "Nhóm" / "Nguồn Cờ" / "Trạng thái Cờ" / "Trạng thái Nhóm" / "Cán bộ phụ trách" / "Gắn Cờ lúc"; giá trị nguồn Cờ dùng lại `web.band.one` ("AI Module", "Cán bộ phòng ban báo", "gắn tay", "gộp nhóm") | chờ duyệt `[ASSUMPTION]` |
| `web.chart.titles` | Web-13, tiêu đề `web-chart` | "Tỷ lệ đúng hạn theo Đơn vị xử lý" / "Số Nhóm theo Khu vực và trạng thái"; chú thích dưới biểu đồ "Nhiệm vụ được duyệt trong {khoảng}, tính theo Hạn chót." | chờ duyệt `[ASSUMPTION]`; tiêu đề nêu ý chính theo HIG còn chờ W11 |
| `web.admin.account` | Web-15 | Nút "Tạo tài khoản…" (`web.btn.account-create`), "Sửa…", "Đặt lại mật khẩu…", "Khóa…", "Mở khóa"; trạng thái "Đang hoạt động" / "Đã khóa"; cột "Họ tên", "Tên đăng nhập", "Vai trò", "Đơn vị xử lý", "Nhóm đang mở", "Trạng thái", "Thao tác" | chờ duyệt `[ASSUMPTION]` |
| `web.admin.category` | Web-16 | Cột "Tên hiển thị", "Cấp", "Trạng thái", "Thao tác"; nút "Thêm Lĩnh vực…", "Thêm Loại phản ánh…", "Đổi tên hiển thị…", "Ẩn…", "Hiện lại"; trạng thái "Đang hiện" / "Đang ẩn"; nhãn "thí điểm" cạnh Lĩnh vực thí điểm | chờ duyệt `[ASSUMPTION]` |
| `web.admin.unit` | Web-17 | Nút "Thêm Đơn vị…", "Sửa…", "Ẩn…"; cột "Đơn vị", "Chế độ", "Cán bộ phòng ban", "Nhiệm vụ đang mở", "Thao tác"; chế độ dùng lại "trong hệ thống" / `web.ext.label` | chờ duyệt `[ASSUMPTION]` |
| `web.admin.rules` | Web-18 | Tiêu đề khối "Đơn vị chủ trì mặc định" (cột "Lĩnh vực", "Đơn vị chủ trì", "Thao tác"), "Khung giờ đêm" (dòng "{giờ bắt đầu} đến {giờ kết thúc} · dùng cho điều kiện Khung giờ gửi"), "Quy tắc phối hợp" (dòng "Thêm Đơn vị phối hợp khi Phản ánh khớp điều kiện."); nút "Thêm quy tắc…", "Sửa…", "Xóa quy tắc…"; cột "Điều kiện", "Giá trị", "Đơn vị phối hợp", "Thao tác"; điều kiện "Loại phản ánh" / "Từ khóa" / "Khung giờ gửi" / "Cờ nguy hại" | chờ duyệt `[ASSUMPTION]`; chủ trì mặc định theo FR-57 |
| `web.setting.names` | Web-19, cột Tên | Tên tiếng Việt của từng khóa `core/settings`, ví dụ "Hạn chót mặc định khi giao", "Hạn chót khi Mức cuối là Cao", "Hạn đọc Nhiệm vụ", "Nhắc trước Hạn chót", "Chu kỳ làm mới chuông thông báo", "Chu kỳ truy vấn Cảnh báo đỏ", "Hết phiên khi không hoạt động", "Giữ dữ liệu ẩn trước khi xóa", "Số lần đăng nhập sai trước khi khóa", "Thời gian khóa đăng nhập", "Nội dung đồng ý khi gửi phản ánh" (dòng này cột Giá trị ghi "Phiên bản {n} · sửa {thời điểm}", cột Đơn vị trống; văn bản dài chỉ hiện trong hộp sửa), "Số điện thoại Công ty môi trường" (cột Đơn vị trống; xóa trắng thì app ẩn nút gọi; Story 9.15); cột "Tên", "Giá trị", "Đơn vị", "Thao tác"; cài đặt chưa có giá trị ghi "chưa có giá trị" | chờ duyệt `[ASSUMPTION]`; danh sách khóa theo kiến trúc |
| `web.setting.consent-version` | `web.modal.setting`, khóa nội dung đồng ý, ngay trên nút | "Lưu xong, phiên bản nội dung đồng ý tăng thêm 1; Người dân đồng ý lại ở lần gửi kế tiếp." | chờ duyệt `[ASSUMPTION]` (Story 1.13, 2.1) |
| `web.hidden.columns` | Web-20, tiêu đề cột | "Mục" / "Loại phản ánh" / "Khu vực" / "Lý do" / "Ẩn lúc" / "Xóa vào" / "Còn lại" | chờ duyệt `[ASSUMPTION]` |
| `web.hazard.chips` | Web-11, chip lọc nhanh | "Chờ xác nhận {N}" / "Đã xác nhận {N}" | chờ duyệt `[ASSUMPTION]` |
| `web.export.label` | Web-21, nhãn nhóm radio | "Bộ số liệu" | chờ duyệt `[ASSUMPTION]` |
| `web.hidden.note` | Chi tiết Phản ánh ở Web-20 | "Ảnh, mô tả và vị trí của Phản ánh này đang ẩn." | chờ duyệt `[ASSUMPTION]` |
| `web.hidden.reveal-note` | Ngay trên nút `web.btn.reveal` | "Chỉ để xem trong lần mở này. Mỗi lần mở được ghi vào lịch sử; tải lại trang thì dữ liệu ẩn lại. Lịch xóa không đổi." | chờ duyệt `[ASSUMPTION]` (Story 11.8) |
| `web.hidden.revealed-title` | Tiêu đề khối dữ liệu vừa mở lại | "Dữ liệu đã mở lại" | chờ duyệt `[ASSUMPTION]` |
| `web.hidden.revealed-note` | Dưới `web.hidden.revealed-title` | "Đang xem dữ liệu ẩn. Tải lại trang hoặc rời trang thì dữ liệu ẩn lại." | chờ duyệt `[ASSUMPTION]` |
| `web.hidden.photo-expired` | Ô ảnh khi liên kết mở lại đã hết hạn | "Liên kết ảnh đã hết hạn. Mở lại lần nữa để xem; lần mở mới cũng được ghi vào lịch sử." | chờ duyệt `[ASSUMPTION]` |
| `web.export.sets` | Web-21, mô tả từng bộ số liệu | SM-1 "Thời gian Admin xem Phản ánh trước khi tiếp nhận hoặc từ chối"; SM-2 "Đề xuất gom của AI và Nhóm cuối cùng sau quyết định của Admin"; SM-3 "Thời điểm Minh chứng được duyệt so với Hạn chót"; SM-4 "Lần đầu Người gửi mở phản ánh sau khi xong hoặc đóng"; Lịch sử "Lịch sử thao tác trên Nhóm và Nhiệm vụ"; SM-R6 "Gợi ý phân luồng và danh sách Đơn vị đã giao"; SM-R5 "Nhãn nguy hại, y tế của AI đối chiếu kết quả thí điểm"; SM-C5 "Nhãn nguy hại, y tế của AI và quyết định xác nhận hoặc gỡ Cờ" | chờ duyệt `[ASSUMPTION]`; định nghĩa chỉ số theo PRD |
| `web.overview.todo` | Web-13, Admin, hàng trên cùng (mock 24/12) | Tiêu đề "Việc đang chờ Admin"; câu phụ "Số hiện tại, không theo khoảng thời gian."; nhãn ô "Nhóm chờ tiếp nhận" / "Nhóm đã chuyển còn việc của Admin" / "Nhóm có Cờ chờ xác nhận"; nhãn đọc dạng "{N} Nhóm chờ tiếp nhận. Mở Hàng chờ" | chờ duyệt `[ASSUMPTION]` |

**Chuỗi lấy từ mock 28/11** (Loại nguồn: chờ duyệt `[ASSUMPTION]`; hình ở W-Hộp thoại bổ sung).

| id | Chỗ | Chuỗi | Loại nguồn |
| --- | --- | --- | --- |
| `web.err.code-taken` | Dưới ô Mã của `web.modal.catalog`, `web.modal.unit` (409 `ALREADY_EXISTS`) | `message` của backend; khi không có: "Mã này đã có. Nhập mã khác." | chờ duyệt `[ASSUMPTION]` |
| `web.err.unit-has-assignees` | Dưới ô Chế độ của `web.modal.unit` (409 `UNIT_HAS_ASSIGNEES`, Story 1.12) | Dạng "Đơn vị còn {N} tài khoản Cán bộ phòng ban đang hoạt động. Khóa tài khoản đó trước khi chuyển sang phối hợp ngoài hệ thống." | chờ duyệt `[ASSUMPTION]` |
| `web.modal.raise-hazard.consequence` | `web.modal.raise-hazard` của Admin, ngay trên nút | "Gắn xong, Nhóm được tiếp nhận, chuyển cho người được chọn và Cờ sang Đã xác nhận ngay. Người gửi nhận lời khuyên an toàn." | chờ duyệt `[ASSUMPTION]` (Story 12.16) |
| `web.modal.merge.body` | `web.modal.merge`, thân và hệ quả | Thân "Chọn Nhóm đích. Mọi Phản ánh của Nhóm này chuyển sang Nhóm đó."; liên kết "Tìm trong mọi Nhóm đang mở"; mỗi dòng "{Loại phản ánh} · {N} Phản ánh" và "{địa chỉ} · {khoảng cách} · {trạng thái}"; đích đang mở: "Nhóm đích đang xử lý: Phản ánh được gộp nhận trạng thái {trạng thái}; Người gửi của chúng được báo. Cán bộ phụ trách, Mức cuối và Nhiệm vụ của Nhóm đích giữ nguyên." | câu chờ duyệt `[ASSUMPTION]`; có liên kết tìm toàn phường chốt (memlog 28/11; Story 4.4) |
| `web.modal.category.current` | `web.modal.category`, dưới danh sách | "Đang là: {Loại phản ánh} ({Lĩnh vực})" | chờ duyệt `[ASSUMPTION]` |
| `web.modal.transfer.body` | `web.modal.transfer` | Đầu thân "Đang phụ trách: {họ tên}"; ngay trên nút "Trạng thái, Mức cuối và Nhiệm vụ của Nhóm giữ nguyên. Cả hai Cán bộ phường được báo." | chờ duyệt `[ASSUMPTION]` (Story 4.11) |
| `web.modal.task-fields` | Đầu thân `web.modal.cancel`, `web.modal.deadline`, `web.modal.confirm-hazard`, `web.modal.ext-notified`, `web.modal.ext-result` | Nhãn `dt` "Đơn vị" / "Người nhận" / "Hạn chót" / "Nhiệm vụ" / "Hạn chót hiện tại" / "Báo bởi" / "Đã báo"; ô "Hạn chót mới", "Thời điểm báo" (điền sẵn lúc mở, chốt memlog 28/11), "Kênh", "Ảnh (tùy chọn)" với nút "Thêm ảnh…" | chờ duyệt `[ASSUMPTION]` |
| `web.modal.reason-visible` | Dưới ô Lý do của `web.modal.cancel` | "Người nhận thấy nguyên văn." | chờ duyệt `[ASSUMPTION]` |
| `web.modal.discard.body` | `web.modal.discard`, thân | "Chữ đang gõ chưa lưu sẽ mất." | chờ duyệt `[ASSUMPTION]` |
| `web.modal.account.username-ro` | `web.modal.account` biến thể Sửa, dưới ô tên đăng nhập chỉ đọc | "Tên đăng nhập không đổi được."; biến thể Sửa không có ô mật khẩu (đổi qua Đặt lại mật khẩu…) | câu chờ duyệt `[ASSUMPTION]`; tên đăng nhập chỉ đọc, không ô mật khẩu chốt (memlog 28/11) |
| `web.modal.rule-lead.help` | Dưới ô Đơn vị chủ trì | "Chỉ có Đơn vị trong hệ thống, đang hiện." | chờ duyệt `[ASSUMPTION]` |

### Mobile

Cùng quy ước Loại nguồn với phần Mini App. Id Mobile có tiền tố `mobile.`; nhãn đọc `mobile.sr.*`. Quy tắc chung: không xưng hô, không "!", không emoji; nút bắt đầu bằng động từ, có "…" khi chỉ mở sheet hay màn; có `message` của backend thì hiện nguyên văn. `{họ tên}` là họ tên tài khoản do Admin nhập. Mỗi nút một id (lượt áp review 23/11 tách các id cũ dùng cho nhiều nút). Ngày giờ trong chuỗi có thêm dạng đọc (Accessibility Floor, Ngày giờ).

App dùng lại nguyên id của Mini App và Web khi câu giống hệt: `web.login.title`, `web.btn.login`, `web.btn.logout`, `web.btn.password`, `web.btn.cancel`, `web.link.view`, `web.err.login`, `web.err.login-locked`, `web.err.account-locked`, `web.err.password-rule`, `web.err.password-mismatch`, `web.err.need-photo`, `web.err.required-reason` (người đọc là "Cán bộ phụ trách"), `web.hazard.onhold`, `web.hazard.cancel-reason`, `web.label.task`, `web.empty.tasks`, `btn.retry`, `btn.sending`, `btn.continue`, `btn.modal`, `notif.empty`, `err.list`, `err.list-more`, `err.detail-photo`, `err.map`, `err.photo-upload`, `b2.removed`, `b3.locating`, `sr.back`, `sr.loading`, `sr.unread`, `sr.tab-notif`, `sr.hazard`.

`[ASSUMPTION]` **Câu chờ duyệt.** Mọi chuỗi Mobile có Loại nguồn "chờ duyệt" chờ chủ dự án duyệt (Sổ giả định A31). Tiêu đề thông báo đẩy của các loại ngoài `TASK_ON_HOLD` và `TASK_ON_HOLD_COMPANION` do backend đặt (Story 9.7), không nằm ở đây.

**Tab, tiêu đề, nhãn.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `mobile.tab.labels` | `mobile-tab-bar`, bốn nhãn | "Cần xử lý" / "Nhiệm vụ" / "Thông báo" / "Hồ sơ"; tiêu đề màn của tab thứ hai "Tất cả Nhiệm vụ" | chốt | memlog 23/11 |
| `mobile.page.titles` | `top-bar`, tiêu đề màn xếp chồng và sheet | Mobile-6 "Chi tiết Nhiệm vụ"; Mobile-7 "Từ chối Nhiệm vụ"; Mobile-8 "Chụp ảnh"; Mobile-9 "Nộp Minh chứng"; Mobile-10 "Báo chất thải nguy hại"; Mobile-2 "Đổi mật khẩu"; Mobile-3 "Bật thông báo"; Mobile-14 "Máy ảnh và vị trí"; `mobile-notice-sheet` "Ghi đã báo Công ty môi trường"; danh sách của `mobile-companion-picker` "Chọn Người đi cùng"; sheet nội dung thông báo: tiêu đề của thông báo. Bốn màn tab: như `mobile.tab.labels` | chờ duyệt `[ASSUMPTION]` | — |
| `mobile.status.task` | `status-chip` trên app | Bảng nhãn ở Voice and Tone, Mobile | chốt | memlog 23/11 |
| `mobile.label.pending` | Dòng Nhiệm vụ; tiêu đề `mobile-pending-evidence` | "Minh chứng chờ gửi" | nguyên văn Story 8.2 | Story 8.2 |
| `mobile.label.pending-hazard` | Dòng Nhiệm vụ; dòng cuối của `mobile-hazard-band`; tiêu đề `mobile-pending-evidence` biến thể nguy hại | "Báo cáo nguy hại chờ gửi" | chốt | memlog 23/11 |
| `mobile.label.companions` | Mục ở Mobile-9 (`mobile-companion-picker`); khối ở Mobile-6; dòng ở `web-compare` và Chi tiết Nhóm trên Web | Nhãn "Người đi cùng"; dòng trên Web dạng "Người đi cùng: {họ tên}, {họ tên}" | nhãn nguyên văn PRD; dạng dòng chờ duyệt `[ASSUMPTION]` | FR-24; Story 8.8 |
| `mobile.row.meta` | Dòng 3 của `mobile-task-row` | Dạng "Hạn chót {ngày} · {giờ} · Mức cuối: {mức}": "Hạn chót 25/11/2026 · 17:00 · Mức cuối: Cao" | chờ duyệt `[ASSUMPTION]`; tên mức nguyên văn PRD | Story 7.1 |
| `mobile.list.updated` | Đầu Cần xử lý, Tất cả Nhiệm vụ, Thông báo, kèm `mobile.btn.reload` | Dạng "Cập nhật lúc {giờ}": "Cập nhật lúc 10:42" | chờ duyệt `[ASSUMPTION]` | — |
| `mobile.detail.sections` | Tên khối của `mobile-detail-section` | "Công ty môi trường" / "Hiện trường" / "Phản ánh" / "Vị trí" / "Đơn vị xử lý" / "Người đi cùng" / "Xác minh hiện trường" | chờ duyệt `[ASSUMPTION]`; "Công ty môi trường", "Người đi cùng", "Xác minh hiện trường" nguyên văn PRD | Story 7.2, 8.8, 9.15 |
| `mobile.profile.fields` | Hồ sơ | "Họ tên" / "Tên đăng nhập" / "Vai trò" / "Đơn vị xử lý" | spine | Story 1.7 |
| `mobile.channel.names` | Tên kênh thông báo trong cài đặt Android | "Nhiệm vụ" / "An toàn — chất thải nguy hại" | chốt | C-8 |
| `mobile.update.title` | Mobile-13, tiêu đề | "Cần cập nhật app" | chốt | C-12 |
| `mobile.counter` | Bộ đếm ảnh ở `mobile-camera` và `mobile-evidence-review` | Hiện "{N} ảnh": "2 ảnh"; dạng đọc khi chụp "Đã chụp {N} ảnh". Không có số tối đa tới khi MB13 trả lời | spine | MB13 |

**Dải đỏ, khối và câu trạng thái.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `mobile.hazard.leave` | Tiêu đề thông báo đẩy `TASK_ON_HOLD` và `TASK_ON_HOLD_COMPANION`; `mobile-hazard-band` khi Nhiệm vụ đã thu hồi vì chất thải nguy hại | "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường" | nguyên văn Story 9.7 | Story 9.7, 12.9; FR-33 |
| `mobile.hazard.call-stop` | Dòng 3 của `mobile-hazard-band`, Nhiệm vụ thuộc Lĩnh vực thí điểm; nội dung thông báo `TASK_ON_HOLD` do backend dựng, kèm số | "Gọi ngay cho đơn vị đang dọn để dừng lại" | nguyên văn Story 12.10 | FR-42, FR-64; Story 9.15, 12.10; chot quyết định 60 |
| `mobile.hazard.onhold-leave` | Dòng 2 của `mobile-hazard-band` khi Tạm dừng hoặc có báo cáo nguy hại chờ gửi | "Rời hiện trường." | chờ duyệt `[ASSUMPTION]` (chạm ĐỈNH UJ-9 nhánh 1) | Story 9.7, 12.9; FR-33 |
| `mobile.hazard.queued` | Thân `mobile-pending-evidence` biến thể nguy hại | "Báo cáo chưa tới Cán bộ phụ trách; app tự gửi khi có mạng. Báo trực tiếp Cán bộ phụ trách nếu có thể." | chờ duyệt `[ASSUMPTION]` | memlog 23/11 |
| `mobile.hazard.safety` | Mobile-6 ở Chờ nghiệm thu (chỗ của nút báo nguy hại); Mobile-13 | "Thấy dấu hiệu chất thải nguy hại: dừng xử lý, rời hiện trường, báo trực tiếp Cán bộ phụ trách." | chờ duyệt `[ASSUMPTION]` | memlog 23/11 |
| `mobile.hazard.distance` | Dải vị trí của `mobile-camera`, chế độ báo nguy hại | "Chụp từ xa, không chạm vào chất thải." | chờ duyệt `[ASSUMPTION]` | — |
| `mobile.hazard.no-location` | Chú thích ảnh báo nguy hại chụp khi chưa có vị trí | "chưa có vị trí" | chốt | memlog 23/11 |
| `mobile.hazard.consequence` | Mobile-10, dòng hệ quả trên nút gửi | "Sau khi gửi, mọi Nhiệm vụ của Phản ánh này tạm dừng và Cán bộ phụ trách thấy cảnh báo trên web." | chờ duyệt `[ASSUMPTION]` | FR-51; Story 12.9, 12.11 |
| `mobile.accept.consequence` | Trên `mobile-action-bar` ở Chờ nhận; mô tả của nút "Nhận Nhiệm vụ" | "Nhận xong thì không từ chối được nữa; Người gửi được báo đang xử lý." | chờ duyệt `[ASSUMPTION]` | FR-27; Story 7.5 |
| `mobile.offline.stale` | Đầu danh sách, dưới đầu Mobile-6, khi dữ liệu lấy từ bản đọc trên máy hoặc chưa tải lại được | Dạng "Dữ liệu lúc {giờ}, chưa có mạng.": "Dữ liệu lúc 10:42, chưa có mạng." | chốt | memlog 23/11 |
| `mobile.notif.off` | Dải nhắc đầu Cần xử lý (`mobile-permission-explainer`, biến thể khối) | "Thông báo An toàn đang tắt. App không báo được khi phải dừng xử lý." | chờ duyệt `[ASSUMPTION]` | memlog 23/11 |
| `mobile.gps.ok` | Dải vị trí của `mobile-camera` | "Đã có vị trí" | chốt | C-6 |
| `mobile.gps.none-evidence` | `mobile-camera`, Minh chứng, chưa có vị trí | "Chưa có vị trí. Minh chứng cần vị trí lúc chụp; bật định vị hoặc ra chỗ thoáng." | chờ duyệt `[ASSUMPTION]` | Story 8.1 |
| `mobile.gps.none-hazard` | `mobile-camera`, báo nguy hại, chưa có vị trí | "Chưa có vị trí. Vẫn chụp được; ảnh ghi chưa có vị trí." | chờ duyệt `[ASSUMPTION]` | memlog 23/11; MB3 |
| `mobile.gps.approximate` | `mobile-camera`, Mobile-14, khi chỉ có vị trí gần đúng | "Vị trí đang ở chế độ gần đúng. Minh chứng cần vị trí chính xác." | chờ duyệt `[ASSUMPTION]` | Story 8.1 |
| `mobile.pending.body` | Thân `mobile-pending-evidence`, lớp Tạm thời | Dạng "Sẽ tự gửi khi có mạng. {N} ảnh · lưu lúc {giờ}.": "Sẽ tự gửi khi có mạng. 3 ảnh · lưu lúc 10:42." | chờ duyệt `[ASSUMPTION]` | Story 8.2; C-5 |
| `mobile.pending.login` | Thân `mobile-pending-evidence`, lớp Phiên (401) | "Đăng nhập lại để gửi." | chờ duyệt `[ASSUMPTION]` | Story 1.6 |
| `mobile.pending.update` | Thân `mobile-pending-evidence`, lớp App cũ (426) | "Cập nhật app để gửi." | chờ duyệt `[ASSUMPTION]` | Story 0.14 |
| `mobile.pending.quota` | Thân `mobile-pending-evidence`, lớp Hạn mức (429 trong ngày) | Dạng "Gửi lại được sau {giờ}.": "Gửi lại được sau 00:00." | chờ duyệt `[ASSUMPTION]` | AD-14 quy tắc 3 |
| `mobile.pending.companion` | Thân `mobile-pending-evidence`, 400 chỉ vì Người đi cùng | Dạng "Không ghi được {họ tên} là Người đi cùng. Bỏ người này để gửi Minh chứng." | chờ duyệt `[ASSUMPTION]` | Story 8.8; AD-19 quy tắc 2 |
| `mobile.companion.hint` | Mục Người đi cùng ở Mobile-9, chưa chọn ai | "Đồng nghiệp cùng Đơn vị đã ra hiện trường. Không bắt buộc." | chờ duyệt `[ASSUMPTION]` | FR-24; Story 8.8 |
| `mobile.companion.empty` | Mục Người đi cùng, Đơn vị không còn ai khác | "Đơn vị không còn Cán bộ phòng ban nào khác." | chờ duyệt `[ASSUMPTION]` | Story 8.8 |
| `mobile.companion.load-error` | Mục Người đi cùng, không tải được danh sách và không có bản trên máy | "Chưa tải được danh sách đồng nghiệp. Vẫn nộp được, không ghi Người đi cùng." | chờ duyệt `[ASSUMPTION]` | Story 8.8 |
| `mobile.pending.stuck` | `mobile-pending-evidence`, lớp Vĩnh viễn | `message` của backend, rồi "Minh chứng chưa gửi được và vẫn giữ trên máy."; biến thể nguy hại: "Ảnh và ghi chú này chưa gửi, vẫn giữ trên máy." | chờ duyệt `[ASSUMPTION]` | Story 8.2, 12.9, 12.10 |
| `mobile.pending.resumed` | `mobile-pending-evidence`, Nhiệm vụ trở lại sau khi Cờ bị gỡ | "Nhiệm vụ đã tiếp tục. Xem lại ảnh rồi bấm Thử lại." | chờ duyệt `[ASSUMPTION]` | Story 12.17 |
| `mobile.pending.deadline` | `mobile-pending-evidence`, Minh chứng còn chờ khi Hạn chót dưới 24 giờ hoặc đã qua | Dạng "Minh chứng chưa tới Cán bộ phụ trách. Hạn chót {ngày} · {giờ}." | chờ duyệt `[ASSUMPTION]` | FR-39, FR-40 |
| `mobile.sending.progress` | Nút gửi ở Mobile-9, Mobile-10 khi đang gửi | Dạng "Đang gửi ảnh {i}/{N}": "Đang gửi ảnh 2/3" | chờ duyệt `[ASSUMPTION]` | — |
| `mobile.detail.reason` | Mỗi mục của khối lý do ở Mobile-6 | Dạng "{loại} · {ngày} · {giờ}": "Bị trả lại · 24/11/2026 · 09:30" (hoặc "Đã thu hồi · …", "Đã từ chối · …"), rồi lý do nguyên văn ở dòng dưới | chờ duyệt `[ASSUMPTION]` | Story 7.2, 8.5 |
| `mobile.detail.decline-kept` | Khối lý do, khi lý do từ chối không được chấp nhận | "Lý do từ chối không được chấp nhận. Nhiệm vụ tiếp tục với Hạn chót cũ." | chờ duyệt `[ASSUMPTION]` | FR-28; Story 7.7 |
| `mobile.detail.closed` | Mobile-6 rút gọn của Nhiệm vụ đã đóng | "Nhiệm vụ đã đóng; ảnh, mô tả và vị trí không còn hiển thị." | chờ duyệt `[ASSUMPTION]` | Story 7.2 |
| `mobile.perm.notif` | Mobile-3; khối mời ở Thông báo | Tiêu đề "Bật thông báo Nhiệm vụ"; thân "Điện thoại báo khi có Nhiệm vụ mới, bị trả lại, sắp quá hạn, và khi phải dừng xử lý vì chất thải nguy hại. Màn khóa chỉ hiện tiêu đề." | chờ duyệt `[ASSUMPTION]` | FR-33; C-7, C-9 |
| `mobile.perm.camera` | Mobile-14 | "Minh chứng và báo chất thải nguy hại cần ảnh chụp tại chỗ, kèm vị trí và thời điểm. App chỉ lấy vị trí khi máy ảnh đang mở." | chờ duyệt `[ASSUMPTION]` | FR-29; Story 8.1; C-6, C-7 |
| `mobile.perm.denied-once` | Mobile-14, Mobile-3 sau một lần bị từ chối | Dạng "Chưa cho phép {tên quyền}. Bấm Tiếp tục để cho phép." | chờ duyệt `[ASSUMPTION]` | C-7 |
| `mobile.perm.denied` | Mobile-14; khối mời ở Thông báo; quyền bị từ chối vĩnh viễn | Dạng "Quyền {tên quyền} đang tắt. Mở Cài đặt của điện thoại để bật.", tên quyền là "máy ảnh", "vị trí" hoặc "thông báo" | chờ duyệt `[ASSUMPTION]` | C-7 |
| `mobile.update.body` | Mobile-13, thân | "Liên hệ Admin của phường để nhận bản cài đặt mới. Cài đè bản mới, không gỡ app, để bản nháp trên máy được giữ." | chờ duyệt `[ASSUMPTION]` | Story 0.14; C-12; MB8 |
| `mobile.update.drafts` | Mobile-13, khi còn nháp | Dạng "Trên máy còn {N} bản nháp chưa gửi; app gửi sau khi cập nhật." | chờ duyệt `[ASSUMPTION]` | memlog 23/11 |
| `mobile.help.admin` | Cuối Mobile-1, Hồ sơ, Mobile-13 | "Quên mật khẩu hoặc bị khóa: liên hệ Admin của phường." | chờ duyệt `[ASSUMPTION]` | Story 1.5 |
| `mobile.empty.filter` | Tất cả Nhiệm vụ, lọc rỗng | "Không có Nhiệm vụ nào khớp bộ lọc." | chờ duyệt `[ASSUMPTION]` | Story 7.1 |

**Thành công (`snackbar`).**

| id | Khi | Chuỗi | Loại nguồn |
| --- | --- | --- | --- |
| `mobile.msg.accepted` | Nhận Nhiệm vụ xong | "Đã nhận Nhiệm vụ." | chờ duyệt `[ASSUMPTION]` |
| `mobile.msg.declined` | Gửi lý do từ chối xong | "Đã gửi lý do từ chối. Chờ Cán bộ phụ trách xét." | chờ duyệt `[ASSUMPTION]` |
| `mobile.msg.evidence-sent` | Minh chứng tới backend, kể cả khi hàng đợi tự gửi; khi app không ở tiền cảnh cũng là câu của thông báo hệ thống | "Đã gửi Minh chứng" | chốt (memlog 23/11, đỉnh UJ-3) |
| `mobile.msg.queued` | Mất mạng khi nộp Minh chứng hoặc báo nguy hại; chỉ sau khi ghi tệp xong | "Chưa có mạng. Minh chứng đã lưu trên máy và sẽ tự gửi khi có mạng."; báo nguy hại: "Dừng xử lý, không tiếp xúc chất thải. Chưa có mạng; báo cáo đã lưu trên máy và sẽ tự gửi khi có mạng." | chờ duyệt `[ASSUMPTION]` |
| `mobile.msg.onhold-other` | Một Nhiệm vụ khác sang Tạm dừng khi app đang mở; nút `web.link.view` | "Một Nhiệm vụ khác vừa tạm dừng vì chất thải nguy hại." | chờ duyệt `[ASSUMPTION]` |
| `mobile.msg.password` | Đổi mật khẩu xong (`snackbar` khi tới từ đăng nhập; `inline-message` ở Hồ sơ) | "Đã đổi mật khẩu." | chờ duyệt `[ASSUMPTION]` |
| `mobile.msg.notice-saved` | Ghi đã báo Công ty môi trường xong | "Đã ghi lần báo Công ty môi trường." | chờ duyệt `[ASSUMPTION]` |

**Câu lỗi** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Tình huống | Câu | Hành động | Loại nguồn |
| --- | --- | --- | --- | --- |
| `mobile.err.wrong-platform` | Tài khoản vai trò web đăng nhập app (`WRONG_PLATFORM`) | `message` của backend; khi không có: "Tài khoản này dùng WRMS trên web, không đăng nhập trên app." | — | diễn đạt lại (Story 1.6) |
| `mobile.err.invalid-state` | 409 `INVALID_STATE` (tải lại ra Tạm dừng thì hiện dải đỏ thay câu này) | `message` của backend; khi không có: "Nhiệm vụ vừa được cập nhật." | Xem lại Mobile-6 | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.offline-action` | Mất mạng khi Nhận, Từ chối, ghi đã báo Công ty môi trường, đăng nhập, đổi mật khẩu, lưu họ tên, đăng xuất | "Không có kết nối mạng. Chưa gửi được; chữ đã nhập vẫn giữ." | Bấm lại khi có mạng | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.detail` | Mobile-6 tải lỗi, không có bản đọc trên máy | "Chưa tải được Nhiệm vụ." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.storage` | Bộ nhớ máy đầy khi chụp, lưu nháp hay trước khi mở máy ảnh | "Bộ nhớ máy đầy; chưa lưu được. Giữ màn này mở và thử gửi lại." | Giải phóng bộ nhớ, thử lại | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.required-note` | Mobile-10, ô Ghi chú trống | "Nhập ghi chú về chất thải nguy hại đã thấy." | Nhập ghi chú | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.camera` | Máy ảnh không mở được | "Chưa mở được máy ảnh." | Thử lại | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.location-off` | Định vị của điện thoại đang tắt | "Định vị của điện thoại đang tắt." | Mở Cài đặt | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.not-found` | 404: Nhiệm vụ ngoài phạm vi hoặc không tồn tại | "Nhiệm vụ này không còn trong danh sách của tài khoản." | Quay lại | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.session` | 401: hết phiên hoặc bị khóa | `message` của backend; khi không có: "Cần đăng nhập lại." | Đăng nhập | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.password-required` | Back ở Mobile-2 bắt buộc | "Đổi mật khẩu để tiếp tục." kèm `text-link` `web.btn.logout` | Đổi mật khẩu hoặc đăng xuất | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.companion` | Mobile-9: 400 chỉ vì Người đi cùng (người đó vừa bị khóa hay chuyển Đơn vị) | `message` của backend; khi không có: dạng "Không ghi được {họ tên} là Người đi cùng." | Bỏ người đó rồi gửi lại | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.need-channel` | `mobile-notice-sheet`, chưa chọn kênh (dòng lý do của nút khóa) | "Chọn kênh đã báo." | Chọn kênh | chờ duyệt `[ASSUMPTION]` |
| `mobile.err.password-retry` | Mobile-2: mật khẩu hiện tại sai ngay sau một lần đổi không nhận được phản hồi | "Lần đổi trước có thể đã thành công. Thử nhập mật khẩu mới vào ô mật khẩu hiện tại." | Thử lại | chờ duyệt `[ASSUMPTION]` |

**Nhãn nút và liên kết** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Nhãn | Dùng ở | Loại nguồn |
| --- | --- | --- | --- |
| `mobile.btn.accept` | "Nhận Nhiệm vụ" | `mobile-action-bar`, Chờ nhận | chờ duyệt `[ASSUMPTION]` (hành trình ghi "Nhận nhiệm vụ"; viết hoa thuật ngữ) |
| `mobile.btn.decline` | "Từ chối…" | `mobile-action-bar`, Chờ nhận (mở Mobile-7) | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.decline-submit` | "Gửi lý do từ chối" | `mobile-decline-sheet`, nút chính | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.evidence` | "Nộp Minh chứng…" | `mobile-action-bar` ở Mobile-6 (mở máy ảnh) | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.evidence-submit` | "Nộp Minh chứng" | Mobile-9, nút chính ở `mobile-action-bar` | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.capture-more` | "Chụp thêm" | Ô cuối lưới ảnh ở Mobile-9, Mobile-10 | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.done` | "Xong" | `mobile-camera`, cả hai chế độ; danh sách của `mobile-companion-picker` | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.call-env` | "Gọi Công ty môi trường" | Khối Công ty môi trường ở Mobile-6; `mobile-hazard-band` ở Lĩnh vực thí điểm | nguyên văn Story 9.15, 12.10 |
| `mobile.btn.record-notice` | "Ghi đã báo…" | `text-link` ở khối Công ty môi trường (mở `mobile-notice-sheet`) | "Ghi đã báo" nguyên văn Story 9.15; "…" theo quy tắc nút |
| `mobile.btn.record-notice-submit` | "Ghi đã báo" | `mobile-notice-sheet`, nút chính | nguyên văn Story 9.15 |
| `mobile.btn.drop-companion` | "Bỏ người này và gửi lại" | `mobile-pending-evidence`, 400 chỉ vì Người đi cùng | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.hazard` | "Báo chất thải nguy hại…" | `mobile-hazard-button` ở Mobile-6 | nguyên văn FR-51 |
| `mobile.btn.hazard-submit` | "Báo chất thải nguy hại" | Mobile-10, `button-primary` ở `mobile-action-bar` | nguyên văn FR-51 |
| `mobile.btn.discard-draft` | "Bỏ bản nháp" | `mobile-pending-evidence`, kẹt hoặc sau gỡ Cờ | chốt (C-13) |
| `mobile.btn.open-settings` | "Mở Cài đặt" | `mobile-permission-explainer` và biến thể khối; `mobile-camera` (định vị tắt, vị trí gần đúng) | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.later` | "Để sau" | Mobile-3 | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.password` | "Đổi mật khẩu…" | Hồ sơ | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.reload` | "Tải lại" | `text-link` cạnh `mobile.list.updated` | chờ duyệt `[ASSUMPTION]` |
| `mobile.btn.save-name` | "Lưu" | Hồ sơ, khi sửa họ tên | chờ duyệt `[ASSUMPTION]` |

**Hộp thoại (`modal`).** Hai nút: Ở lại (nút chính) và hành động (nút phụ chữ đỏ), theo `btn.modal`; riêng `mobile.modal.env-notified` không mất dữ liệu nên không có chữ đỏ.

| id | Mở từ | Tiêu đề và thân | Nút hành động | Loại nguồn |
| --- | --- | --- | --- | --- |
| `mobile.modal.discard-draft` | "Bỏ bản nháp" của nháp kẹt; quay lại từ Mobile-8, Mobile-9, Mobile-10 khi đã có ảnh hoặc ghi chú | Tiêu đề "Bỏ bản nháp Minh chứng?"; thân "Ảnh và ghi chú trên máy sẽ bị xóa. Không hoàn tác được." Ở Mobile-10 và nháp báo nguy hại: tiêu đề "Bỏ báo cáo chất thải nguy hại?" | "Bỏ" | chờ duyệt `[ASSUMPTION]` |
| `mobile.modal.env-notified` | App về tiền cảnh sau khi bấm `mobile.btn.call-env` ở khối Công ty môi trường (không hỏi khi gọi từ `mobile-hazard-band`) | Tiêu đề "Đã báo được chưa?"; không thân | "Đã báo" (nút chính, mở `mobile-notice-sheet` với kênh gọi điện) và "Chưa" (nút phụ, đóng hộp, không ghi gì) | nguyên văn Story 9.15 |
| `mobile.modal.logout-draft` | Đăng xuất khi còn bản nháp hoặc phiên chụp | Tiêu đề "Đăng xuất khi còn bản nháp chưa gửi?"; thân dạng "{N} Minh chứng và {M} báo cáo chất thải nguy hại chưa gửi sẽ bị xóa khỏi máy." (bỏ phần bằng 0); còn báo cáo nguy hại thì thêm "Báo cáo chất thải nguy hại chưa tới Cán bộ phụ trách." | "Đăng xuất" | chờ duyệt `[ASSUMPTION]` |

**Nhãn đọc Mobile** (Loại nguồn: spine).

| id | Điều khiển hoặc vùng | Nhãn đọc |
| --- | --- | --- |
| `mobile.sr.task-row` | `mobile-task-row` (một nút gộp) | Theo thứ tự nhìn, dạng "{Loại phản ánh}, {Khu vực}, {Đơn vị}, Hạn chót {ngày giờ đọc}, Mức cuối {mức}, {trạng thái}[, quá hạn \| sắp quá hạn][, Minh chứng chờ gửi \| Báo cáo nguy hại chờ gửi][, Dừng xử lý, không tiếp xúc chất thải][, chưa đọc]": "Đổ rác, xà bần trái phép, Hòa Xuân, Phòng Kinh tế, Hạ tầng và Đô thị, Hạn chót 25 tháng 11, 17 giờ, Mức cuối Cao, Chờ nhận, sắp quá hạn, chưa đọc" |
| `mobile.sr.shutter` | Nút chụp của `mobile-camera` | "Chụp ảnh"; khi khóa: "Chụp ảnh, chưa dùng được vì chưa có vị trí" |
| `mobile.sr.zoom` | Nút thu phóng của `mobile-camera` | "Phóng to 2 lần" / "Về cỡ thường" |
| `mobile.sr.photo` | Ô ảnh, nút bỏ ảnh, ô cuối ở `mobile-evidence-review`; ảnh ở Mobile-6 | Ô "Ảnh 2 trên {N}" ({N} là số ảnh đang có, không phải số tối đa), nút bỏ "Bỏ ảnh 2", ô cuối "Chụp thêm" (khớp chữ nhìn thấy) |
| `mobile.sr.map` | Khung bản đồ ở Mobile-6 (ẩn chi tiết bản đồ với TalkBack) | Dạng "Bản đồ vị trí, {N} ghim; vị trí ghi bên dưới" |
| `mobile.sr.close` | Nút đóng `x` của `mobile-decline-sheet`, `mobile-notice-sheet`, sheet nội dung thông báo | "Đóng" |
| `mobile.sr.companion-remove` | Nút bỏ trên chip ở `mobile-companion-picker` | Dạng "Bỏ {họ tên}" |
| `mobile.sr.list-result` | Sau khi tải lại danh sách bằng một chạm | Dạng "Đã tải lại, {N} Nhiệm vụ" |
| `mobile.sr.password-toggle` | Nút hiện mật khẩu | "Hiện mật khẩu" / "Ẩn mật khẩu" |
| `mobile.sr.onhold` | `mobile-hazard-band`, Tạm dừng hoặc báo cáo nguy hại chờ gửi | "Nhiệm vụ đã tạm dừng. Dừng xử lý, không tiếp xúc chất thải. Rời hiện trường."; Lĩnh vực thí điểm thêm "Gọi ngay cho đơn vị đang dọn để dừng lại."; khi chờ gửi thêm "Báo cáo nguy hại chờ gửi." |
| `mobile.sr.cancelled-hazard` | `mobile-hazard-band`, Nhiệm vụ đã thu hồi vì chất thải nguy hại | "Nhiệm vụ đã thu hồi. Dừng xử lý, không tiếp xúc chất thải, rời hiện trường." |

## Open Questions

Không câu nào chặn việc dựng Figma (memlog 23/11). Cột # giữ số cũ để mọi tham chiếu "Open Questions N" vẫn đúng; câu gộp ghi đủ số cũ. Cột "Chặn mục nào": phần spine sẽ đổi khi có câu trả lời. Nguồn: danh sách **Nguồn** cuối mục.

| # | Câu hỏi | Chủ | Chặn mục nào |
| --- | --- | --- | --- |
| 1-3 | Ba điểm "Cần chốt" của epics; spine đang theo cách hiểu của story. (1) Spine cho gửi và ghi rõ bản đồ không hiện (Story 2.7): bản đồ lỗi khi đã có GPS hoặc EXIF thì cho gửi hay chặn? (2) Spine không hiện địa chỉ ở B3 và B4: địa chỉ chỉ hiện sau khi gửi, đúng không? (3) Story đang hiểu là không hiện ảnh, spine thêm dòng `detail.no-after` `[ASSUMPTION]`: phản ánh Đã xử lý xong (`COMPLETED`) mà Đơn vị chủ trì không có Minh chứng đã duyệt thì hiện gì ở chỗ ảnh sau? | PRD/epics | State B3, B4; Chi tiết phản ánh theo trạng thái |
| 4 | Chưa có loại thông báo khi tách Phản ánh khỏi Nhóm đã ở Đã tiếp nhận (`RECEIVED`) hoặc Đang xử lý (`IN_PROGRESS`) về Đã gửi (`SUBMITTED`); chip của Người gửi sẽ lùi về "Đã gửi" mà không có giải thích. Có thêm loại thông báo cho việc này không? | PRD/epics | Copy Deck (thông báo); Chi tiết phản ánh theo trạng thái |
| 5 | Độ dài tối đa của mô tả: **đã chốt 24/12/2026** là 300 từ (quyết định 65). Còn mở: đếm từ thế nào, và B2 có hiện bộ đếm không? | PRD | `text-input`; State B4 (backend từ chối) |
| 6, 16 | Hai việc chưa có quy tắc. (6) Mini App chưa phát hành, phường chưa có Zalo OA, nguồn không nêu kênh nào: Người dân tìm thấy Mini App bằng cách nào (mã QR, đường dẫn, Zalo OA)? (16) Hồ sơ không có mục này ở v1: quy tắc rút đồng ý, xóa tài khoản và thời hạn lưu phản ánh (đang tạm 24 tháng) là gì? | 6: PRD/đội dự án (triển khai); 16: PRD | 6: ngoài Mini App; 16: `consent-block`, Hồ sơ |
| 7 | Memlog ghi `(assumption)` "hiện lại lúc vào màn gửi kế tiếp", rồi `(override)` chuyển sang B4; wireframe ghi "chờ xác nhận". Hỏi lại đồng ý khi nội dung đổi phiên bản đặt ở B4 (chạm Gửi mở 2b), đúng không? | PRD (FR-8) | `consent-block`; State B4 |
| 8 | Token `getPhoneNumber` sống 2 phút. Nếu backend chỉ đổi token khi Người dân chạm Tôi đồng ý ở 2b, người đọc chậm sẽ gặp token hết hạn (spine đã có `err.phone-expired` và giữ việc đã đồng ý). Đổi ngay ở 2a tránh lỗi, nhưng số điện thoại tới backend trước bước đồng ý; đây đúng là điều Story 2.1 đã nêu ở mục "Cần chốt", điểm 5. Backend có đổi token `getPhoneNumber` ngay khi Zalo trả về không? | Kiến trúc (AD-6), cùng PRD (FR-8) | `consent-block` (dòng số đã nhận); State 2a |
| 9 | Người không dùng được bản đồ (trình đọc màn hình, run tay) đặt ghim không chính xác dù có Dịch ghim. Đề xuất: khi quyền vị trí bị từ chối và không có vị trí trong ảnh, cho chọn Khu vực (Hòa Xuân, Hòa Châu, Hòa Phước) làm vị trí thô. Đây là đổi nghiệp vụ của FR-7 (hiện bắt buộc tọa độ); spine chưa áp. Từ 24/12/2026 B3 có ô nhập vị trí (quyết định 64), nên đã có một đường không cần bản đồ. Có còn cần cho chọn Khu vực thô khi không có GPS ở B3 không? | PRD (FR-7) | State B3; Xin quyền Zalo (vị trí) |
| 10 | Các câu chờ duyệt (đầu § Copy Deck) có được chủ dự án duyệt sau thử với Người dân không? | Chủ dự án, sau thử với Người dân | Copy Deck |
| 11 | Nguồn chỉ có ý "không tự tiếp xúc, không tự thu dọn", chưa có câu nguyên văn. Câu của thông báo đính chính khi gỡ Cờ Đã xác nhận và câu lời khuyên an toàn đầy đủ ở khối nguy hại là gì? | PRD | Copy Deck (`hazard.advice`); An toàn chất thải nguy hại |
| 12 | NFR-10 chỉ nói gửi thất bại. Thoát luồng gửi giữa chừng có giữ bản nháp không? Số bản nháp tối đa là bao nhiêu? Thời hạn giữ bản nháp **đã chốt 24/12/2026** là 24 giờ, ngắn hơn thời hạn giữ ảnh chưa gắn đang đặt (72 giờ). Nháp hết hạn thì có báo Người dân không? Mini App có nhận được thời hạn của `uploadId` để hiện "Ảnh còn giữ đến HH:mm" không? | PRD (NFR-10), kiến trúc (AD-14) | Interaction Primitives, Luồng gửi khi mất mạng |
| 13, 14 | Hành vi webview Zalo chưa kiểm trên máy thật; chưa quan sát Android. (13) `tel:` và API tương ứng của zmp-sdk trên iOS và Android, cách mở lại quyền ảnh và vị trí đã từ chối, nút Back của Android, `getLocation` có trả sai số không? (14) VoiceOver, TalkBack và cỡ chữ hệ thống chạy thế nào trong webview Zalo (vai trò của `Snackbar`, `Sheet`, `Modal`, `BottomNavigation`; tiêu điểm khi đổi màn; giảm chuyển động), và kết quả có buộc bật mục Cỡ chữ không? | Đội dự án (dev), kiểm trên máy thật | `button-call`; `top-bar`; Xin quyền Zalo; Accessibility Floor; Hồ sơ (Cỡ chữ) |
| 17 | Spine chỉ gọi `getLocation` khi chạm Dùng vị trí hiện tại ở lần đầu, để lời giải thích hiện trước hộp hỏi quyền; Story 2.7 gọi ngay khi mở bước. Thời điểm gọi `getLocation` theo spine hay theo Story 2.7? | Epics (Story 2.7) | Xin quyền Zalo (vị trí); State B3 |

**Nguồn.**

- 1: Story 2.3, 2.7 "Cần chốt"; `.working/source-digest.md` 9.C. 2: Story 2.3, 2.6 "Cần chốt". 3: Story 9.4 "Cần chốt".
- 4: Story 9.1 "Cần chốt"; `.working/source-digest.md` M-9.
- 5: FR-6; Story 2.2, 2.4 "Cần chốt".
- 6: `chot-2026-10-29.md` quyết định 9, 11; `ARCHITECTURE-SPINE.md` Deferred. 16: `prd.md` §8.1, §14 câu 10, 11.
- 7: memlog; FR-8.
- 8: `review-accessibility.md`; `.working/source-digest.md` 6.1; Story 1.9, 2.1; `ARCHITECTURE-SPINE.md` AD-6.
- 9: `review-accessibility.md`; FR-7; Story 2.3.
- 10: memlog `(assumption)`.
- 11: FR-32; Story 9.3, 12.21.
- 12: NFR-10; Story 2.8 "Cần chốt"; `ARCHITECTURE-SPINE.md` AD-14.
- 13: không có trong tài liệu gốc; phát sinh từ `review-accessibility.md`. 14: NFR-7; `ARCHITECTURE-SPINE.md` Rủi ro.
- 17: Story 2.7; `addendum.md` (xét duyệt quyền).

### Web

Câu hỏi của phần Web, dùng chung số W với `DESIGN.md` (memlog 23/11). Cột "Chặn mục nào": tiểu mục Web sẽ đổi khi có câu trả lời. Nguồn: danh sách **Nguồn** cuối mục.

| # | Câu hỏi | Chủ | Chặn mục nào |
| --- | --- | --- | --- |
| W1 | Trang "Cần xử lý" rộng hơn nghĩa FR-34 / Story 9.8 (thêm Nhóm mới, Chờ nghiệm thu). Story 9.8 có đổi theo, hay khối FR-34 cần tên riêng? | Epics (9.8) | Information Architecture (Web-8); State Patterns (Cần xử lý); Copy Deck (`web.todo.blocks`) |
| W2 | Web truy vấn danh sách Cờ Chờ xác nhận cho dải Cảnh báo đỏ theo chu kỳ nào (setting chưa có giá trị)? | Epics 12.11 | Component Patterns (`web-alert-band`); Interaction Primitives (Cảnh báo đỏ); Responsive & Platform |
| W3 | **Đã chốt 23/11:** reflow cho mọi vai trò theo cùng điểm ngắt; không cam kết trải nghiệm điện thoại cho Admin và Lãnh đạo (Responsive & Platform; Foundation, Bề mặt). Giữ số để tham chiếu cũ còn đúng | Đội dự án (đã trả lời) | Không còn chặn. Đã áp: Accessibility Floor (mức chuẩn, reflow); Responsive & Platform; `web-split-view`; `web-table`; `web-mobile-shell` |
| W4 | Tiêu chí chọn Cán bộ phường khi tiếp nhận là gì (PRD §14 câu 47)? Hiện chỉ hiện số Nhóm đang mở | PRD | `web-modal` (hộp chọn Cán bộ phường); Interaction Primitives (Tiếp nhận và chuyển); Key Flows UJ-2 |
| W5 | Đóng Nhóm ở Received mà không cần xử lý bằng cách nào (PRD §14 câu 16)? Hiện chưa có nút | PRD | State Patterns (Chi tiết Nhóm theo trạng thái, Đã tiếp nhận) |
| W6 | Hạn đọc 4 giờ tính theo đồng hồ hay giờ làm việc (PRD §14 câu 33)? Ảnh hưởng nhãn "quá hạn đọc" | PRD | State Patterns (Nhiệm vụ); Voice and Tone (chuỗi nguyên văn); Key Flows UJ-10 |
| W7 | Người giữ cả Admin và Cán bộ phường đổi vai trò thế nào (PRD §14 câu 46)? Chưa thiết kế | PRD | Foundation (vai trò); Information Architecture (menu theo vai trò) |
| W8 | Lãnh đạo có được xem Hàng chờ và Nhóm nguy hại không? Spine giả định có (`chot-2026-10-29.md` quyết định 35) | Kiến trúc | Foundation (Lãnh đạo); Information Architecture (Web-4, Web-11) |
| W9 | Có chặn tiếp nhận khi còn Đề xuất gom chờ duyệt không (Story 4.9 đang hiểu, "Cần chốt")? | Epics | State Patterns (Hàng chờ); Interaction Primitives (Tiếp nhận và chuyển); Copy Deck (`web.lock.merge-pending-receive`) |
| W10 | Ảnh `capture` trên web: thời điểm là lúc tải lên, vị trí từ Geolocation trình duyệt; từ chối Geolocation thì cho gửi không? Khi trình duyệt chặn máy ảnh, có cho chọn ảnh từ thư viện ở hai bước đòi ảnh chụp trực tiếp (gỡ Cờ, Kết thúc xử lý nguy hại) không? Spine chưa cho (chạm nghiệp vụ) | PRD (NFR-7), kiến trúc | Interaction Primitives (Chụp ảnh trên điện thoại); State Patterns (ảnh chụp trên điện thoại); Responsive & Platform |
| W11 | Dashboard có những chỉ số nào, dùng thư viện biểu đồ nào (Story 10.8 "Cần chốt")? | Epics, đội dự án | Information Architecture (Web-13); Component Patterns (`web-chart`); Key Flows (Dashboard và Bản đồ) |
| W12 | Chủ dự án có duyệt nhãn trạng thái Web (Voice and Tone) không? Declined đề xuất đổi thành "Người nhận từ chối" để không lẫn "Đã từ chối" | Chủ dự án | Voice and Tone (hai bảng nhãn); Copy Deck |
| W13 | Gợi ý sửa Loại theo Nhãn ảnh có phải ẩn nếu sai nhiều không (PRD §14 câu 30)? | PRD | State Patterns (Chi tiết Nhóm, bước Loại phản ánh); Key Flows UJ-2 #4 |
| W14 | Lãnh đạo có thấy dải Cảnh báo đỏ và nhận thông báo không? Spine giả định không (FR-61; PRD §14 câu 33) | PRD | Foundation (thông báo theo vai trò); Component Patterns (`web-alert-band`) |
| W15 | Nhóm nguy hại: spine cho giao dòng phối hợp ngoài hệ thống trong `web-routing-table` (đọc FR-53 "không giao Nhiệm vụ nội bộ"), chỉ khóa Đơn vị trong hệ thống. Story 12.14 "Cần chốt" 1 chưa chốt điểm này. Giữ cách này, hay khóa cả dòng ngoài hệ thống? | Epics (12.14), PRD (FR-53) | Component Patterns (`web-routing-table`, Trạng thái); Key Flows UJ-9 #5 |
| W16 | **Đã chốt 24/12:** có đếm (quyết định 55); số trên tiêu đề khu Chờ tiếp nhận chỉ đếm dòng trong khu. Câu cũ: Nhóm ở Submitted đang ghim (Cờ Chờ xác nhận) có tính vào huy hiệu Hàng chờ không? Quyết định 53 ghi huy hiệu "chỉ đếm khu Chờ tiếp nhận" và Nhóm ghim "ngoài mọi khu", còn FR-34 ghi "số Nhóm ở Submitted". Spine giả định có đếm | Chủ dự án; Epics (4.10, 12.13) | Information Architecture (Web-4); Component Patterns (`web-menu`, `web-split-view`) |
| W17 | **Đã vẽ 24/12:** khung B của `mockups/web-tong-quan.html`, chưa duyệt. Câu cũ: Màn Tổng quan bản Admin chưa có mock; `mockups/web-tong-quan.html` chỉ vẽ cho Lãnh đạo (quyết định 54) | Chủ dự án | Information Architecture (Web-13) |

**Nguồn.**

- W1: memlog 23/11 `(override)` trang "Cần xử lý"; FR-34; Story 9.8.
- W2: Story 12.11 "Cần chốt"; AD-10 quy tắc 8; `.working/source-digest.md` 6.3.
- W3: memlog 23/11 `(override)` reflow cho mọi vai trò; `review-web-accessibility.md` H2; NFR-7; WCAG 2.2 tiêu chí 1.4.10.
- W4: PRD §14 câu 47; Story 4.3.
- W5: PRD §14 câu 16; `.working/source-digest.md` 9.B.
- W6: FR-63; PRD §14 câu 33.
- W7: PRD §14 câu 46; `.working/source-digest.md` 1.
- W8: `chot-2026-10-29.md` quyết định 35; Story 9.11 "Cần chốt".
- W9: Story 4.9 "Cần chốt"; `.working/source-digest.md` 4.3.
- W10: NFR-7; `.working/source-digest.md` 6.3, M-10; Story 12.17, 12.19; `review-web-accessibility.md` M7.
- W11: `.working/source-digest.md` 4.10 (Story 10.8 "Cần chốt"); `.working/hig-web-notes.md` (biểu đồ).
- W12: memlog 23/11 `(assumption)` nhãn trạng thái Web; `review-web-rubric.md` §7.
- W13: PRD §14 câu 30; FR-60.
- W14: FR-61; PRD §14 câu 33; Story 12.11, 12.22.
- W15: FR-53; Story 12.14 "Cần chốt" 1; `review-web-rubric.md` §7.
- W16: `chot-2026-10-29.md` quyết định 53, 55; FR-34; Story 4.1, 4.10, 12.13.
- W17: `chot-2026-10-29.md` quyết định 54; Story 10.4.

### Mobile

Câu hỏi của phần app Flutter, dùng chung số MB với `DESIGN.md` (memlog 23/11). Cột "Chặn build?" theo hợp đồng chung `.working/mobile-contract.md` §9; cột "Chặn mục nào" ghi các tiểu mục Mobile sẽ đổi khi có câu trả lời. Ngoài **Có** và Không, ba giá trị còn lại của cột "Chặn build?" không chặn dựng app, chỉ chặn đúng một phần: "Gán kênh" (kênh thông báo của loại đó), "Setting" (giá trị đặt trong setting), `mobile.update.body` (câu đó ở Copy Deck). Nguồn: danh sách **Nguồn** cuối mục. Đã giải quyết trước khi viết spine: UI kit, nhãn trạng thái, mức sàn truy cập, nhãn "sắp quá hạn", cách xin quyền, nháp kẹt (memlog 23/11). MB23 đến MB28 thêm ở lượt áp review 23/11 (`reconcile-mobile-reviews.md`). MB29 thêm ngày 24/12 khi áp `sprint-change-proposal-2026-12-24.md`.

| # | Câu hỏi | Chủ | Chặn build? | Chặn mục nào |
| --- | --- | --- | --- | --- |
| MB1 | Hàng đợi Minh chứng tự gửi khi có mạng (kể cả lúc app chạy nền), hay chờ Người nhận bấm Thử lại (mâu thuẫn F-6 của source-digest-flutter)? Đỉnh UJ-3 cần tự gửi | Kiến trúc (AD-19) | **Có** | Interaction Primitives (Hàng đợi Minh chứng chờ gửi); `mobile-pending-evidence`; Key Flows UJ-3 #7 |
| MB2 | Báo chất thải nguy hại có giữ nháp và gửi lại sau khi tắt app không (mâu thuẫn F-5; vượt `ARCHITECTURE-SPINE.md` A5 và AD-19 quy tắc 6)? | Kiến trúc | **Có** | Interaction Primitives (Báo chất thải nguy hại); `mobile-evidence-review`; Copy Deck (`mobile.msg.queued`) |
| MB3 | Backend có nhận ảnh `CAMERA` thiếu tọa độ khi báo chất thải nguy hại không (mâu thuẫn F-2)? Trả lời "có" thì ảnh báo nguy hại trên Web thêm chú thích `mobile.hazard.no-location`. Trả lời "không" thì báo cáo thiếu vị trí gặp 400, thành nháp kẹt; dải đỏ trên máy vẫn giữ, khối chờ gửi ghi `mobile.hazard.queued` để báo trực tiếp Cán bộ phụ trách, và app chỉ gửi lại khi chụp lại có vị trí | Kiến trúc, Epics (Story 12.9) | **Có** | `mobile-camera`; `mobile-permission-explainer`; Copy Deck (`mobile.gps.none-hazard`); Key Flows UJ-9 nhánh 1 #3 |
| MB4 | Hai kênh thông báo (C-8, chủ dự án giữ hai kênh) và thông báo khi app đang mở: thêm `flutter_local_notifications` (chưa có trong `ARCHITECTURE-SPINE.md` Stack) hay viết bằng Kotlin? Backend có gắn `channel_id` không, để `TASK_ON_HOLD` tới lúc app đã tắt vẫn vào đúng kênh An toàn? Có dùng `VISIBILITY_PRIVATE` kèm bản công khai chỉ có tiêu đề cố định cho màn khóa không? | Kiến trúc (AD-10) | **Có** | Foundation (Thông báo); Interaction Primitives (Thông báo đẩy); Responsive & Platform |
| MB5 | Dựng icon Lucide trên Flutter bằng gói nào (chủ dự án chọn Lucide, không dùng Material Icons; là phụ thuộc mới)? | Kiến trúc | **Có** | Foundation (Thư viện) |
| MB6 | `TASK_RESUMED` ưu tiên cao hay thường (mâu thuẫn F-1)? | PRD (FR-33), kiến trúc (AD-10) | Gán kênh | Interaction Primitives (Thông báo đẩy); State Patterns (Vòng đời Nhiệm vụ trên app) |
| MB7 | Phiên mobile có là 30 ngày không (C-11; mâu thuẫn F-7)? | Kiến trúc (AD-5) | Setting | Foundation (Phiên) |
| MB8 | Sau 426, Cán bộ phòng ban lấy APK mới ở đâu? `applicationId` là gì? | Đội dự án | `mobile.update.body` | `mobile-update-blocker`; Key Flows (nhánh App cũ) |
| MB9 | **Đã giải quyết 23/11:** nhãn `NavigationBar` bị kẹp cỡ chữ 130%; chấp nhận giới hạn này chỉ ở nhãn tab, ghi ngoại lệ ở Accessibility Floor. Giữ số để tham chiếu cũ còn đúng | Chủ dự án (đã trả lời) | Không | Không còn chặn. Đã áp: Accessibility Floor; `mobile-tab-bar` |
| MB10 | **Đã giải quyết 23/11:** nhãn tab "Tất cả Nhiệm vụ" quá rộng; nhãn tab là "Nhiệm vụ", tiêu đề màn là "Tất cả Nhiệm vụ". Giữ số để tham chiếu cũ còn đúng | Chủ dự án (đã trả lời) | Không | Không còn chặn. Đã áp: Information Architecture; Copy Deck (`mobile.tab.labels`) |
| MB11 | Người nhận có được báo khi Nhiệm vụ được duyệt không (mâu thuẫn F-4)? | PRD | Không | Interaction Primitives (Thông báo đẩy); Key Flows UJ-3 #11 |
| MB12 | Nhiệm vụ đã đóng có còn hiện Minh chứng của chính mình không (mâu thuẫn F-3)? | Kiến trúc (AD-2) | Không | Foundation (phạm vi dữ liệu); `mobile-detail-section` |
| MB13 | Số ảnh tối đa của Minh chứng và báo nguy hại, độ dài tối đa của ghi chú và lý do (mâu thuẫn F-15)? | PRD | Không | `mobile-camera`; `mobile-evidence-review`; `mobile-decline-sheet` |
| MB14 | Mở Chi tiết lúc mất mạng thì Mốc đã đọc có được ghi bù không (mâu thuẫn F-13)? | Kiến trúc (AD-20) | Không | `mobile-detail-section`; State Patterns (Chi tiết Nhiệm vụ) |
| MB15 | App giữ nháp bao lâu, so với thời hạn dọn ảnh chưa gắn (AD-14 quy tắc 2)? | Kiến trúc | Không | Interaction Primitives (Hàng đợi Minh chứng chờ gửi) |
| MB16 | Khi không chấp nhận lý do từ chối, Cán bộ phụ trách có ghi lý do không (Story 7.7)? | Epics | Không | State Patterns (Chi tiết Nhiệm vụ); Copy Deck (`mobile.detail.decline-kept`); Key Flows UJ-4 #5 |
| MB17 | Người nhận có thấy kết quả Kiểm tra hiện trường không (Story 8.7)? | Epics | Không | `mobile-detail-section` |
| MB18 | Có cần chỉ đường, mở Google Maps ngoài app từ Chi tiết không? | PRD | Không | `mobile-detail-section`; Interaction Primitives (Khác) |
| MB19 | Hồ sơ có số điện thoại không (Story 1.7)? | Epics | Không | State Patterns (Hồ sơ); Copy Deck (`mobile.profile.fields`) |
| MB20 | Pilot có bao nhiêu Cán bộ phòng ban, ở Đơn vị nào, ai thật sự ra hiện trường (mâu thuẫn F-11); dùng máy nào; có máy nào dưới Android 7.0 (API 24) không? **Đã trả lời một phần 24/12:** với việc dọn rác, Công ty môi trường dọn và không có tài khoản; Cán bộ phòng ban ra hiện trường sau khi dọn để chụp Minh chứng (`chot-2026-10-29.md` quyết định 56). Vẫn hỏi phường | PRD, đội dự án | Không | Foundation (Bề mặt, Hai bối cảnh dùng); Accessibility Floor (Kiểm); Responsive & Platform |
| MB21 | Có giờ im lặng cho thông báo đẩy không? Hạn đọc 4 giờ tính theo đồng hồ hay giờ làm việc (W6)? | PRD | Không | Interaction Primitives (Thông báo đẩy) |
| MB22 | iOS có trong v1 không? | Đội dự án | Không | Foundation (Bề mặt); Responsive & Platform |
| MB23 | **Đã giải quyết 23/11:** key screen Mobile. Chủ dự án duyệt bốn mock HTML 360dp: Cần xử lý, Chi tiết Nhiệm vụ (thường và Tạm dừng), Máy ảnh khi nộp Minh chứng, Minh chứng chờ gửi (§ Tham chiếu hình, M-Cần xử lý, M-Chi tiết, M-Camera, M-Chờ gửi). Mười màn còn lại dựng từ bảng màn, không thêm hình, theo lựa chọn của chủ dự án. Giữ số để tham chiếu cũ còn đúng | Chủ dự án (đã trả lời) | Không | Không còn chặn. Còn làm khi dựng Figma: kiểm 320dp và cỡ chữ 200%, chiều cao chip lọc ở Tất cả Nhiệm vụ, chi tiết nhỏ ở Sổ giả định A45–A49 |
| MB24 | App lưu bản đọc Cần xử lý và Chi tiết các Nhiệm vụ đang mở (không ảnh gốc) và phiên chụp trên máy, gắn tài khoản, xóa khi đăng xuất, để mở và báo nguy hại được khi khởi động lúc mất sóng. Điều này vượt `ARCHITECTURE-SPINE.md` A5 (không offline đầy đủ); kiến trúc có nhận không, lưu bằng gì, mã hóa ra sao? | Kiến trúc (A5, AD-2, AD-19) | **Có** | State Patterns (Quy tắc chung, Bản đọc trên máy); Interaction Primitives (Hàng đợi, Phiên chụp); Copy Deck (`mobile.offline.stale`) |
| MB25 | Backend phân kênh `TASK_CANCELLED` theo lý do: thu hồi vì chất thải nguy hại đi kênh An toàn với tiêu đề có "rời hiện trường", lý do khác đi kênh Nhiệm vụ. Payload không mang lý do (AD-10 quy tắc 5), nên cần loại hoặc cờ riêng; DTO `/assignee` có trả mã nguyên nhân thu hồi (hoặc trạng thái Cờ) để dải đỏ không dựa vào chuỗi lý do không? | Kiến trúc (AD-10), Epics (Story 9.7, 12.10, 12.15) | Gán kênh | Interaction Primitives (Thông báo đẩy); `mobile-hazard-band`; Key Flows UJ-9 nhánh 1 #5; phần Web, UJ-9 nhánh lỗi 1 #3 |
| MB26 | Cho báo chất thải nguy hại từ Chờ nghiệm thu (Submitted) không? FR-42 và Story 12.9 chỉ cho ở Chờ nhận, Đang xử lý, Bị trả lại, dù backend đã chuyển Submitted sang On Hold khi nguồn khác báo. Cùng câu: Cán bộ phòng ban thấy dấu hiệu nguy hại trong ảnh của Người gửi khi không ở hiện trường thì báo bằng đường nào? | PRD (FR-42, FR-51), Epics (Story 12.9) | Không | `mobile-hazard-button`; State Patterns (Vòng đời, Chờ nghiệm thu); Copy Deck (`mobile.hazard.safety`) |
| MB27 | Miễn 426 cho route báo chất thải nguy hại (và đọc Chi tiết), hay chỉ tăng phiên bản tối thiểu khi phá vỡ tương thích? Chủ dự án giữ màn 426 chặn mọi thao tác tới khi có câu trả lời | Kiến trúc (AD-1 quy tắc 6) | Không | `mobile-update-blocker`; Responsive & Platform |
| MB28 | Báo chất thải nguy hại thứ hai khi Nhiệm vụ đã Tạm dừng: Story 12.9 trả 409, còn FR-51 ghi nguồn mới vào Cờ đang Chờ xác nhận hay Đã xác nhận. Theo bên nào? | Epics (Story 12.9), PRD (FR-51), kiến trúc | Không | Interaction Primitives (Báo chất thải nguy hại); `mobile-evidence-review`; Copy Deck (`mobile.pending.stuck`) |
| MB29 | Story 8.8 chưa nêu route trả danh sách Cán bộ phòng ban cùng Đơn vị cho `mobile-companion-picker`, cũng chưa nêu DTO (họ tên; có chức danh không). Route nào, thuộc module nào, và danh sách này có nằm trong phạm vi của assignee (AD-2 quy tắc 7) không? | Epics (Story 8.8), kiến trúc | Không | `mobile-companion-picker`; State Patterns (Bản đọc trên máy) |

**Nguồn.**

- MB1: `.working/source-digest-flutter.md` F-6; Story 0.14, 8.2, 12.10; AD-19; C-5; memlog 23/11 (đỉnh UJ-3).
- MB2: `.working/source-digest-flutter.md` F-5; NFR-10; Story 12.9; `ARCHITECTURE-SPINE.md` A5; AD-19 quy tắc 1, 6; C-5.
- MB3: `.working/source-digest-flutter.md` F-2; FR-51; Story 8.1, 12.9; AD-14 quy tắc 4; memlog 23/11.
- MB4: C-8; AD-10; `.working/flutter-m3-notes.md` (FCM khi app đang mở, kênh Android); memlog 23/11.
- MB5: `.working/flutter-m3-notes.md` (giấy phép Material Icons); memlog 23/11.
- MB6: `.working/source-digest-flutter.md` F-1; FR-33; Story 9.7, 12.17; AD-10 quy tắc 5.
- MB7: `.working/source-digest-flutter.md` F-7; Story 1.6 "Cần chốt"; AD-5 quy tắc 4; C-11.
- MB8: Story 0.14 "Cần chốt"; AD-1 quy tắc 6; C-12.
- MB9, MB10: `.working/flutter-m3-notes.md` (nhãn tab kẹp 1.3); memlog 23/11 `(override)`.
- MB11: `.working/source-digest-flutter.md` F-4; FR-33; Story 9.6, 9.13.
- MB12: `.working/source-digest-flutter.md` F-3; AD-2 quy tắc 7; Story 7.2 "Cần chốt".
- MB13: `.working/source-digest-flutter.md` F-15; FR-27, FR-29, FR-51.
- MB14: `.working/source-digest-flutter.md` F-13; Story 7.4; AD-20 quy tắc 1.
- MB15: AD-14 quy tắc 2; Story 8.2.
- MB16: Story 7.7; FR-28.
- MB17: Story 8.7 "Cần chốt" 2.
- MB18: `.working/source-digest-flutter.md` §2.12, §5.5.
- MB19: Story 1.7 "Cần chốt".
- MB20: `.working/source-digest-flutter.md` F-11, §8 câu 1–3; PRD §14 câu 4, 24; `chot-2026-10-29.md` mục 3 câu 6, 11, 13, quyết định 56; `.working/flutter-m3-notes.md` (minSdk 24).
- MB21: Story 11.3; PRD §14 câu 33; W6.
- MB22: NFR-7; `ARCHITECTURE-SPINE.md` A2, Deferred.
- MB23: `review-mobile-rubric.md` (Visual reference coverage); memlog 23/11 (dựng mock HTML 360dp; duyệt bốn mock; mười màn chỉ dựng từ spine).
- MB24: `review-mobile-safety.md` C2 (MB-a), M1, M3; memlog 23/11 (sửa C2); `ARCHITECTURE-SPINE.md` A5.
- MB25: `review-mobile-safety.md` H5 (MB-d), M8 (MB-f); memlog 23/11 (thông báo thu hồi vì nguy hại); FR-33; AD-10 quy tắc 5.
- MB26: `review-mobile-safety.md` H6 (MB-b), L6; memlog 23/11 (câu an toàn ở Chờ nghiệm thu); FR-42; Story 12.9.
- MB27: `review-mobile-safety.md` H8 (MB-e); memlog 23/11 (giữ màn 426); AD-1 quy tắc 6; Story 9.1.
- MB28: `review-mobile-safety.md` M12 (MB-c); FR-51; Story 12.9.
- MB29: Story 8.8; `sprint-change-proposal-2026-12-24.md` nhóm 7; `ARCHITECTURE-SPINE.md` AD-2 quy tắc 7.
