---
name: WRMS Mini App Người dân
status: final
created: 2026-11-22
updated: 2026-11-23
design: DESIGN.md
sources:
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/addendum.md
  - _bmad-output/planning-artifacts/epics.md
  - _bmad-output/planning-artifacts/sprint-change-proposal-2026-11-22.md
  - _bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md
  - _bmad-output/planning-artifacts/research/domain-phong-ban-ubnd-phuong-hoa-xuan-2026-10-29/research.md
  - _bmad-output/planning-artifacts/chot-2026-10-29.md
  - _bmad-output/planning-artifacts/de-xuat-phan-luong-2026-10-29.md
---

# WRMS — EXPERIENCE.md (Zalo Mini App cho Người dân)

> **Phạm vi.** Spine này chỉ phủ Zalo Mini App cho Người dân. Web (Admin, Cán bộ phường, Lãnh đạo) và app Flutter (Cán bộ phòng ban) chưa thiết kế; sẽ thêm qua Update mode. Hành trình của các vai trò đó (UJ-2 đến UJ-7, UJ-10) chỉ được nhắc khi chúng đổi điều Người dân thấy.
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
| Mock | Bốn hướng hình ảnh | [`mockups/directions-mini-app.html`](mockups/directions-mini-app.html) | `DESIGN.md` |

- **WF-IA:** hàng bốn tab (Trang chủ, Phản ánh của tôi, Thông báo, Hồ sơ), khối "Chồng luồng gửi (từ Trang chủ)", khối "Chồng chi tiết (từ Trang chủ, Phản ánh của tôi hoặc Thông báo)", khối "Yếu tố xuyên suốt" (Bản nháp khi mất mạng, Chặn ngoài ranh giới phường, Lỗi tải ảnh từng ảnh).
- **WF-Luồng:**
  - "HÀNG 1 — UJ-1: gửi phản ánh" (UJ-1 #2-#8, 1a, 1b): khung "Trang chủ", "Gửi phản ánh — Loại", "Gửi phản ánh — Ảnh và mô tả", "Gửi phản ánh — Vị trí", "Gửi phản ánh — Xem lại", "Đã nhận phản ánh"; hàng phụ bên dưới: "Đăng ký lần đầu" (1a, vẽ một màn), "Vị trí — ngoài phường" (nhánh lỗi UJ-1), "Gửi — không có mạng" (1b).
  - "HÀNG 2 — theo dõi" (UJ-1 #9-#10, 1c): khung "Thông báo", "Chi tiết phản ánh" (nhãn CLIMAX — UJ-1 #10), "Phản ánh của tôi".
  - "HÀNG 3 — Chi tiết phản ánh ở các trạng thái khác" (1d, UJ-8 anh Khoa, UJ-9): khung Bị từ chối, Ngoài thẩm quyền, Có chất thải nguy hại, Có Yêu cầu bổ sung, Trả lời.
  - Chưa có khung cho: đăng nhập ngầm đang chạy, 2a/2b tách đôi, từ chối quyền ảnh, hàng ảnh lỗi dưới lưới, nút điều khiển ghim, ảnh tải lỗi ở Chi tiết, nhánh 1e.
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

## Tóm tắt nhanh

- **Ba việc của Người dân:** gửi phản ánh qua wizard 4 bước (B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi); theo dõi tới khi xong qua Thông báo, Phản ánh của tôi và Chi tiết; trả lời Yêu cầu bổ sung khi cán bộ hỏi và chấm sao khi phản ánh đã xử lý xong.
- **Màn đỉnh:** Chi tiết phản ánh Đã xử lý xong, ảnh lúc gửi và ảnh sau xử lý đặt cạnh nhau (UJ-1 #10, F22).
- **Ràng buộc lớn nhất:** Mini App chạy trong webview Zalo, mới chạy trên một iPhone, chưa quan sát Android; mọi quyền Zalo phải có lời giải thích trước hộp hỏi quyền, nếu không Zalo từ chối xét duyệt.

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

## Information Architecture

13 màn, đánh số 1-12 (màn 2 tách thành 2a, 2b). Bốn màn cấp 1 nằm trên thanh tab dưới; chín màn còn lại xếp chồng lên trên và **ẩn thanh tab**. Hình: WF-IA và cột Frame.

| # | Màn | Loại | Tới từ | Nội dung chính | Thanh tab | Hành trình | Frame |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Trang chủ tổng hợp | Cấp 1 | Mở Mini App; tab | Tiêu đề lớn (`home.title`), nút Gửi phản ánh, dòng bản nháp chưa gửi, dòng số thông báo chưa đọc, vài phản ánh gần nhất kèm chip trạng thái (mock vẽ ba) | Hiện | UJ-1 #2, #9; 1a; 1b; 1c | F01 |
| 2a | Đăng ký lần đầu · Số điện thoại | Xếp chồng | Chạm Gửi phản ánh khi chưa đăng ký; nút ở Hồ sơ; đổi số ở Hồ sơ | Vì sao cần số điện thoại; nút Chia sẻ số điện thoại qua Zalo (hoặc ô nhập số khi `SELF_ENTRY`) | Ẩn | 1a; 1e | F04 |
| 2b | Đăng ký lần đầu · Đồng ý | Xếp chồng | 2a sau khi Zalo cho phép; B4 khi nội dung đồng ý đổi phiên bản | Số đã nhận (khi đã có), tóm tắt đồng ý ba dòng, chi tiết gập mở, nút Tôi đồng ý | Ẩn | 1a; UJ-1 #7 | F05 |
| 3 | Gửi — B1 Loại phản ánh | Xếp chồng | Chạm Gửi phản ánh khi đã đăng ký; sau 2b | 5 Lĩnh vực, Loại phản ánh, khối lưu ý an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #3; UJ-8; UJ-9 | F06 |
| 4 | Gửi — B2 Ảnh và mô tả | Xếp chồng | B1 | 1-5 ảnh, mô tả tùy chọn, dòng nhắc an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #4-5 | F07 |
| 5 | Gửi — B3 Vị trí | Xếp chồng | B2 | Bản đồ, ghim, ranh giới phường, nút điều khiển ghim, nguồn vị trí | Ẩn | UJ-1 #6 + edge | F09 |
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

## Voice and Tone

Giọng của câu chữ. Giọng thương hiệu ở `DESIGN.md` § Brand & Style; mọi chuỗi cụ thể ở § Copy Deck.

**Không xưng hô.** Không "bạn", "chị", "anh", "quý khách", không chào bằng tên. Câu trung tính, chủ ngữ là phản ánh hoặc phường. Ví dụ: "Phản ánh đã được xử lý xong."

**Thuật ngữ** giữ nguyên văn PRD §4: Phản ánh, Loại phản ánh, Lĩnh vực, Yêu cầu bổ sung, Khu vực, Chất thải nguy hại. Văn bản giao diện viết đủ "Loại phản ánh"; "B1 Loại phản ánh" là tên màn. Tên Lĩnh vực và Loại phản ánh lấy từ danh mục (`GET /resident/categories`), không viết cứng. Danh mục trả tên hiển thị đầy đủ, khác tên ngắn của PRD §4: ví dụ Lĩnh vực "Rác và vệ sinh môi trường" hiển thị "Rác thải và vệ sinh môi trường" (ánh xạ ở `.working/source-digest.md` §5.2). Không dùng thuật ngữ kỹ thuật với Người dân ("GPS", "ranh giới"); nói "trong phường Hòa Xuân".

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
| Ô nhập (`text-input`) | B2 (mô tả), 2a (số điện thoại khi `SELF_ENTRY`), Hồ sơ (họ tên), Trả lời Yêu cầu bổ sung | Mô tả là tùy chọn. Chữ gợi ý trong ô không thay nhãn. Lỗi hiện dưới ô khi rời ô hoặc khi chạm nút chính, không hiện khi đang gõ. |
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
- Hành vi: ô số điện thoại dùng bàn phím số; lỗi định dạng hiện theo trường từ backend (dạng số hợp lệ: `consent-block`). Độ dài tối đa mô tả chưa chốt (Open Questions 5).

`map-pin`
- Ràng buộc: B3 phải chạy được với cả Google Maps và Leaflet 1.9.4 + tile raster, vì S6 (spike Google Maps JS trong webview Mini App) **chưa chạy trên điện thoại** (`ARCHITECTURE-SPINE.md` S6; Story 2.3). Spine chỉ đặc tả ghim, ranh giới, nút điều khiển, nguồn vị trí; nền bản đồ do thư viện vẽ. Nguồn tile cho Leaflet chưa có (Open Questions 15).

`safety-note`, `safety-note-hazard` — **An toàn chất thải nguy hại.** Đây là nơi duy nhất ghi quy tắc hiện lưu ý và cảnh báo nguy hại; các mục khác trỏ về đây.

| Chỗ | Điều kiện hiện | Hiện gì |
| --- | --- | --- |
| B1, trước khi chụp | Chọn Loại phản ánh thuộc Lĩnh vực thí điểm (Rác thải và vệ sinh môi trường). Đổi sang Loại khác thì khối ẩn; không hiện với Lĩnh vực khác | `safety-note` (`b1.safety`) **ngay dưới dòng Loại vừa chọn**, không ở cuối danh sách. Khối được cuộn vào vùng nhìn, đọc một lần qua `role="status"` kèm tiêu đề, và gắn với radio đang chọn bằng `aria-describedby`. Không chặn đi tiếp (FR-6) |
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

## State Patterns

Hình: frame ghi ở cột Trạng thái; khung wireframe và các trạng thái chưa có hình ở § Tham chiếu hình (WF-Luồng).

**Quy tắc chung cho danh sách** (khu phản ánh gần đây ở Trang chủ, Thông báo, Phản ánh của tôi, danh mục B1) **và Chi tiết.** Đang tải: `skeleton` theo bố cục thật (Trang chủ ba dòng, B1 năm dòng, Hồ sơ hai dòng, Chi tiết theo bố cục). Lỗi tải hoặc mất mạng: `inline-message` + Thử lại (`err.list`); nội dung đã tải trước đó vẫn hiện. Tải thêm lỗi: dòng `err.list-more` ở cuối (`list-row`). Rỗng: Trang chủ `home.empty`; Phản ánh của tôi `home.empty` + nút Gửi phản ánh (Story 9.2); Thông báo `notif.empty`. Chi tiết không tồn tại hoặc của người khác (404): `err.not-found`. Gửi đánh giá đang chạy hoặc lỗi: `rating`. Bảng trạng thái theo màn chỉ ghi trạng thái riêng của từng màn.

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Mở Mini App, đăng nhập ngầm đang chạy | Trang chủ hiện ngay: tiêu đề, nút Gửi phản ánh, dòng bản nháp (đọc từ `nativeStorage`); khu phản ánh gần đây là `skeleton`. Chạm Gửi phản ánh lúc này: `button-primary-hero`. Quá 10 giây chưa xong `[ASSUMPTION]` thì chuyển sang trạng thái Đăng nhập ngầm thất bại. |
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
| B3 Vị trí | Không có GPS và vị trí trong ảnh | `b3.empty` và nút Đặt ghim ở giữa bản đồ. Không có vị trí mặc định (Story 2.3). Tiếp khóa tới khi có ghim. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |
| B3 Vị trí | Có ghim trong phường | Dòng `b3.source`, nhóm Dịch ghim, nút Dùng vị trí hiện tại; Tiếp mở. |
| B3 Vị trí | Bản đồ lỗi hoặc mất mạng, chưa có tọa độ | `err.map` + Thử lại; Tiếp khóa. |
| B3 Vị trí | Bản đồ lỗi hoặc mất mạng, đã có GPS hoặc EXIF trong phường | `inline-message` thông tin `err.map-has-loc`; Tiếp mở (Story 2.7, còn mở: Open Questions 1). |
| B3 Vị trí | Ngoài phường · F10 | `inline-message` lỗi `err.out-of-ward` ngay dưới bản đồ khi đặt ghim, đọc qua `role="alert"`; Tiếp khóa; chạm bản đồ hoặc Dịch ghim vào trong phường thì mở. Áp cho mọi nguồn GPS, EXIF, ghim. |
| B4 Xem lại | Bình thường | Bốn dòng xem lại (`list-row`): Loại phản ánh, Ảnh, Mô tả, Vị trí (bản đồ nhỏ và dòng nguồn); chạm một dòng về bước đó. Không hiện địa chỉ: địa chỉ chỉ có sau khi gửi (Open Questions 2). |
| B4 Xem lại | Bản đồ nhỏ không tải được | Dòng Vị trí chỉ còn chữ `b3.source`; không báo lỗi; Gửi vẫn mở. |
| B4 Xem lại | Còn ảnh đang tải | Gửi khóa, dòng lý do `b4.uploading`; mở khi mọi ảnh xong hoặc bị bỏ `[ASSUMPTION]`. |
| B4 Xem lại | Nội dung đồng ý đổi phiên bản | `inline-message` thông tin `b4.consent-changed` trên chân wizard. Chạm Gửi mở 2b; đồng ý xong về B4 và gửi tiếp với cùng `Idempotency-Key` `[ASSUMPTION]`. |
| B4 Xem lại | Đang gửi | Gửi khóa (`btn.sending`); nút quay lại và Back của Android khóa. |
| B4 Xem lại | Mất mạng / không phản hồi · F12 | Thân màn thay bằng `inline-message` `err.offline-send` và danh sách phần đã giữ; tiêu điểm vào tiêu đề khối; Gửi lại (nút chính), Về Trang chủ (nút phụ). Bản nháp: Interaction Primitives, Luồng gửi khi mất mạng. |
| B4 Xem lại | Backend từ chối (ngoài phường, Loại phản ánh đã ẩn, mô tả quá dài) | Giữ bản nháp; hiện `message` của backend cạnh dòng liên quan; chạm dòng để sửa; không tự gửi lại. |
| B4 Xem lại | `CONSENT_REQUIRED` / `NOT_REGISTERED` | Mở 2b hoặc 2a; xong thì gửi lại với cùng `Idempotency-Key` (Story 2.4). |
| B4 Xem lại | `UPLOAD_EXPIRED` | Về B2, `err.upload-expired` đọc qua `role="alert"`; ảnh hết hạn hiện thành hàng lỗi. Trong cùng phiên, Thử lại tải lại ảnh còn trên máy bằng một chạm; sau khi Mini App khởi động lại phải chọn lại `[ASSUMPTION]`. Giữ Loại phản ánh, mô tả, vị trí `[ASSUMPTION]`. |
| Xác nhận đã nhận | Thành công | Tiêu điểm vào tiêu đề. `confirm.title`, `confirm.body`, chip Đã gửi, thời điểm gửi, địa chỉ. Về Trang chủ (nút chính), Xem phản ánh này (nút phụ). |
| Xác nhận đã nhận | Không có địa chỉ (Geocoding lỗi) | Ẩn dòng địa chỉ; không báo lỗi (Story 2.6). |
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

## Interaction Primitives

**Wizard gửi 4 bước: B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi.**

- Mỗi bước một màn, thanh tiến độ ở đầu, nút Tiếp trong `wizard-footer`. Thứ tự Loại phản ánh trước ảnh để lưu ý an toàn hiện trước khi chụp.
- Tiếp chỉ mở khi bước hợp lệ: B1 có Loại phản ánh; B2 có ít nhất 1 ảnh tải xong; B3 có ghim trong phường (hoặc tọa độ GPS, EXIF khi bản đồ lỗi). Chạm Tiếp khi khóa thì Người dân nghe lý do và tiêu điểm chuyển tới phần còn thiếu. Không tự sang bước khi chọn xong.
- Quay lại bằng nút trên thanh đầu trang, nút Back của Android hoặc vuốt quay lại; dữ liệu các bước giữ nguyên.
- B4: chạm một dòng xem lại về đúng bước đó; đi tiếp lại qua các bước sau, dữ liệu không mất.
- Gửi: một chạm. `Idempotency-Key` tạo cho lần gửi đó và dùng lại cho mọi lần gửi lại của cùng phản ánh (Story 2.5, 2.8). Màn xác nhận hiện trong 5 giây ở 95% lần gửi, không chờ AI (NFR-1).
- Thoát luồng giữa chừng (chưa chạm Gửi) thì hỏi xác nhận bỏ nội dung bằng `modal`.

**Luồng gửi khi mất mạng (bản nháp).**

- **Chỉ luồng gửi có bản nháp.** Các màn khác cần mạng; mất mạng thì hiện trạng thái lỗi kèm Thử lại (NFR-10; AD-19).
- **Khi nào tạo:** lệnh gửi thất bại vì mất mạng hoặc không nhận được phản hồi (Story 2.8). Không tạo, không tự lưu bản nháp khi Người dân thoát luồng giữa chừng `[ASSUMPTION]` (Open Questions 12).
- **Giữ gì:** Loại phản ánh, mô tả, vị trí và nguồn, `uploadId` của ảnh đã tải lên, `Idempotency-Key`; lưu trong `nativeStorage`. Ảnh chưa tải lên phải chọn lại: đây là phương án dự phòng của S8 (spike bản nháp sống qua khởi động lại), vì S8 **chưa chạy trên điện thoại** (`ARCHITECTURE-SPINE.md` S8).
- **Thời hạn ảnh đã tải:** ảnh chưa gắn bị dọn sau một thời hạn trong setting, không ngắn hơn thời gian client giữ bản nháp; dùng `uploadId` đã bị dọn trả `UPLOAD_EXPIRED` (AD-14 quy tắc 2; cách hiện ở State Patterns, B4). Mini App chưa biết thời hạn này nên chưa hiện "Ảnh còn giữ đến HH:mm" (Open Questions 12).
- **Vào lại:** dòng bản nháp ở Trang chủ → B4 với dữ liệu nháp; thiếu ảnh thì về B2.
- **Gửi lại:** chỉ khi Người dân chạm; không tự gửi nền. Tải ảnh còn thiếu trước, rồi gửi lệnh với cùng `Idempotency-Key`. Thành công thì xóa bản nháp và mở Xác nhận đã nhận.
- **Xóa bản nháp:** trên B4 của bản nháp có liên kết Xóa bản nháp, hỏi xác nhận bằng `modal.delete-draft`; xóa khỏi máy (Story 2.8).
- **Số bản nháp:** một `[ASSUMPTION]` (wireframe chỉ vẽ một).
- **Trả lời Yêu cầu bổ sung** không dùng hàng đợi bản nháp: mất mạng thì giữ chữ trên màn và Thử lại với cùng khóa; đóng Mini App là mất (Story 5.7).

**Đặt và dời ghim (B3).**

- Thứ tự nguồn: GPS (`getLocation`) → EXIF của ảnh đầu tiên có tọa độ (chỉ ảnh chọn từ album) → ghim tay (FR-7; S10, spike EXIF). EXIF chỉ có với ảnh chọn từ album có vị trí; ảnh chụp ngay và PNG không có, nên nhánh EXIF hiếm khi có dữ liệu với ảnh chụp tại chỗ; GPS và ghim là đường chính (`ARCHITECTURE-SPINE.md` S10). Nhãn nguồn cho Người dân: `b3.source`.
- Ghim luôn hiện khi đã có vị trí. Bốn cách đặt hoặc dời ghim: chạm một điểm trên bản đồ; nút Đặt ghim ở giữa bản đồ (khi chưa có ghim); nhóm Dịch ghim lên, xuống, trái, phải, mỗi lần 10 m `[ASSUMPTION]`; kéo ghim (không bắt buộc). Không cách nào bắt buộc cử chỉ kéo hay chụm. Dời ghim thì nguồn thành chấm trên bản đồ (`PIN`). Nhãn đọc nhóm Dịch ghim: `sr.pin-nudge`.
- Nút + và − đổi mức phóng (nhãn đọc `sr.zoom`); chụm hai ngón vẫn dùng được. Bản đồ đi theo ghim khi Dịch ghim tới mép.
- Bản đồ giới hạn trong khung phường; ranh giới phường (hợp ba Khu vực Hòa Xuân, Hòa Châu, Hòa Phước) vẽ trên bản đồ. Kiểm trên máy khi đặt hoặc dời ghim và khi chạm Tiếp; backend phán quyết cuối.
- Sau mỗi lần đặt hoặc dời ghim, vùng live đọc `b3.pin-result` kèm dòng nguồn; sai số chỉ đọc khi nguồn có trả.
- Không hiện địa chỉ ở bước này; Mini App không gọi API đổi tọa độ ra địa chỉ (Story 2.3).
- Vùng chạm của ghim từ 44px. Nút Dùng vị trí hiện tại lấy lại GPS sau khi đã dời ghim `[ASSUMPTION]`.

**Xin quyền Zalo.** Zalo "sẽ từ chối xét duyệt cho những Mini App có luồng xin cấp quyền chưa rõ ràng" (`addendum.md`; `chot-2026-10-29.md` mục 2.2). Vì vậy mỗi lần gọi quyền của Zalo, màn phải hiện lời giải thích **trước** khi hộp hỏi quyền của Zalo mở, và chỉ mở hộp đó khi Người dân chạm nút. Quyền `getPhoneNumber`, `getLocation` cho Người dân thật **chờ Zalo xét duyệt** (`ARCHITECTURE-SPINE.md` M14); token số điện thoại hết hạn sau 2 phút (`.working/source-digest.md` 6.1).

| Quyền | Hiện ở | Lời giải thích | Nếu từ chối |
| --- | --- | --- | --- |
| Số điện thoại (`getPhoneNumber`) | 2a; Hồ sơ khi đổi số | `reg.2a.title`, `reg.2a.body`; nút Chia sẻ số điện thoại qua Zalo. Mục đích theo FR-1 và FR-8. | Ở lại 2a với `err.phone-denied`, nút chính đổi Thử lại. Không gửi được phản ánh. |
| Ảnh và máy ảnh (`chooseImage`) | B2, dòng ngay trên lưới ảnh | `perm.photo`. Ô Thêm ảnh là nút mở hộp hỏi quyền. | `inline-message` lỗi `err.photo-perm` dưới lưới, nút Thử lại gọi lại `chooseImage`; Tiếp khóa. Cách mở lại quyền đã từ chối trong Zalo chưa kiểm (Open Questions 13). |
| Vị trí (`getLocation`) | B3 Vị trí | Dòng trên bản đồ `perm.location`; nút Dùng vị trí hiện tại. Lần đầu chỉ gọi `getLocation` khi chạm nút; khi quyền đã được cho, tự lấy lúc mở bước. Lệch Story 2.7 (gọi khi mở bước) `[ASSUMPTION]` (Open Questions 17). | Không báo lỗi. Dùng vị trí trong ảnh nếu có; không thì `b3.empty` kèm nút Đặt ghim ở giữa bản đồ và nhóm Dịch ghim. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |

**Khác.**

- Chạm để làm. Không nhấn giữ, không vuốt để thao tác; chỗ nào có vuốt (xem ảnh) thì có nút thay thế.
- Danh sách tải lại khi mở màn và khi quay lại màn. Kéo xuống để tải lại ở Trang chủ, Phản ánh của tôi, Thông báo `[ASSUMPTION]`.
- Hộp thoại xác nhận (`modal`) chỉ dùng để bỏ phản ánh đang soạn và xóa bản nháp. Bỏ một ảnh không hỏi, có Hoàn tác qua `snackbar`.
- Không làm: thông báo đẩy, băng chuyền ảnh ở Trang chủ, tự chuyển bước, chồng hai hộp thoại, chuyển động trang trí.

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

## Key Flows

Nhân vật và hành trình lấy nguyên từ `prd.md` §3.3; PRD ghi chúng là giả định, nhân vật hư cấu. Nhánh 1a-1d là `[ASSUMPTION]` đã được chủ dự án duyệt ngày 22/11; nhánh 1a sửa theo quyết định 23/11 (hai màn, không họ tên). Nhánh 1e là `[ASSUMPTION]` chưa duyệt (thêm 23/11). Hình của từng hành trình: dòng Frame và WF-Luồng (§ Tham chiếu hình). Nhánh lỗi chỉ kể phần riêng của hành trình; cách hiển thị ở § State Patterns.

### UJ-1. Chị Lan báo một đống xà bần đổ trộm và biết nó đã được dọn

Frame: F01, F06, F07, F09, F11, F13, F22, F23.

Chị Lan bán hàng ở chợ, đã có tài khoản Người dân.

1. Chị đi ngang bãi đất trống gần nhà, thấy xà bần lẫn nệm cũ mới đổ trộm.
2. Chị mở Mini App trong Zalo. Không có màn đăng nhập; Trang chủ (`home.title`) hiện ngay.
3. Chị chạm Gửi phản ánh. B1: mở Lĩnh vực "Rác thải và vệ sinh môi trường", chọn "Đổ rác, xà bần trái phép". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn. Chạm Tiếp.
4. B2: dòng nhắc `b2.safety` ở trên ô Thêm ảnh. Chị chụp hai ảnh. Mỗi ảnh nén và tải lên riêng; bộ đếm `b2.counter` báo hai trên năm ảnh.
5. B2: chị gõ một dòng mô tả. Chạm Tiếp.
6. B3: dòng giải thích `perm.location` hiện, chị chạm Dùng vị trí hiện tại, Zalo hỏi quyền vị trí. Ghim hiện ở tọa độ GPS, dòng nguồn `b3.source` ghi định vị điện thoại. Chị xác nhận vị trí, chạm Tiếp.
7. B4: chị xem lại bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí; đọc dòng `b4.final`; chạm Gửi. Bước đồng ý của PRD đã chuyển vào Đăng ký lần đầu (nhánh 1a); B4 chỉ hỏi lại khi nội dung đồng ý đổi phiên bản.
8. Xác nhận đã nhận hiện ngay, không chờ AI: `confirm.title`, chip Đã gửi, thời điểm gửi, địa chỉ đọc từ tọa độ.
9. Hai ngày sau chị mở Mini App. Trang chủ có dòng `home.unread` với một thông báo chưa đọc; tab Thông báo có `notif.progress`.
10. **ĐỈNH.** Một thông báo mới: phản ánh Đã xử lý xong. Chị mở Chi tiết: chip Đã xử lý xong trên nền xanh nhạt, ảnh chị chụp và ảnh hiện trường sau khi dọn đặt cạnh nhau (máy hẹp hoặc chữ lớn thì xếp trên dưới), dòng thời gian đủ bốn mốc. Chị biết đống xà bần đã được dọn mà không phải hỏi ai.

**Nhánh lỗi (edge của UJ-1).** Chị gửi ảnh chụp từ hôm qua khi GPS tắt. B3 không có GPS → Mini App lấy tọa độ EXIF của ảnh đầu tiên có tọa độ (chỉ có với ảnh chọn từ album), hiện thành ghim, nguồn là vị trí trong ảnh → không có EXIF thì `b3.empty` (hoặc Đặt ghim ở giữa bản đồ rồi Dịch ghim) → ghim ngoài phường Hòa Xuân thì Tiếp khóa và có câu giải thích; chạm bản đồ trong phường hoặc Dịch ghim vào trong thì đi tiếp. Từng trạng thái: State Patterns, B3.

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
2. B1: "Rác thải và vệ sinh môi trường" → "Rác tồn đọng". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn và được đọc lên: không chạm, chụp từ xa, không tự thu dọn.
3. B2: dòng nhắc an toàn ở trên ô Thêm ảnh; cô đứng xa và chụp theo lưu ý. B3, B4, Gửi → Xác nhận đã nhận.
4. AI gắn Cờ nguy hại Chờ xác nhận. Mini App của cô không hiện gì về việc này.
5. Admin xác nhận Cờ. Cô nhận thông báo `hazard.label`, kèm lời khuyên không tự tiếp xúc hay thu dọn.
6. Chi tiết: chip Đang xử lý, nhãn nguy hại, khối nguy hại ngay dưới đầu trang với nút `call.115` và `call.114` xếp một cột.
7. **ĐỈNH.** Cán bộ ghi Kết thúc xử lý nguy hại "hiện trường sạch". Cô nhận thông báo Đã xử lý xong kèm ảnh sau xử lý. Chi tiết: cặp ảnh trước/sau; nhãn nguy hại và khối nguy hại không còn.

Nhánh lỗi: AI nhận nhầm, Admin gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính; nhãn và khối biến mất. Kết luận "còn chất thải thông thường" → nhãn nguy hại biến mất, phản ánh vẫn Đang xử lý theo luồng thường.

## Inspiration & Anti-patterns

- **Cổng Dịch vụ công quốc gia** (https://vpcp.dichvucong.gov.vn/p/home/dvc-trang-chu.html). **Lấy:** tông ấm (đỏ gạch, nâu cam, nền kem); cách chia danh mục có icon nét mảnh, áp cho chọn Lĩnh vực/Loại phản ánh. **Không lấy:** Quốc huy, logo, hoa văn nguyên bản; dải đỏ phủ mảng đầu trang (hướng A, không chọn).
- **Apple Human Interface Guidelines.** **Lấy:** nguyên tắc rõ ràng, tiết chế, phân cấp, khoảng trắng, vùng chạm từ 44pt. **Không lấy:** hình thức iOS trên Android.
- **Zalo** và **Cổng thông tin Đà Nẵng** (https://danang.gov.vn/vi/trang-chu). **Không lấy:** màu xanh Zalo và giao diện trò chuyện; xanh dương chủ đạo, logo, biểu trưng của Cổng Đà Nẵng. Mini App phải có cá tính riêng của chính quyền phường.
- **Bị loại** (ngoài bảng Do/Don't): thông báo đẩy (không có ở v1); hiển thị phản ánh của người khác (FR-31); sửa hay rút phản ánh sau khi gửi (ngoài MVP); xin quyền không giải thích.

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
| `b3.source` | B3, nguồn vị trí | "Vị trí lấy từ: định vị điện thoại" / "Vị trí lấy từ: vị trí trong ảnh" / "Vị trí lấy từ: chấm trên bản đồ"; thêm ", sai số khoảng N m" khi nguồn có trả sai số. Tên nguồn ngắn: "định vị điện thoại", "vị trí trong ảnh", "chấm trên bản đồ" | chờ duyệt `[ASSUMPTION]` | — |
| `b3.pin-result` | B3, sau khi đặt hoặc dời ghim (đọc qua vùng live) | "Ghim ở trong phường Hòa Xuân." hoặc "Ghim nằm ngoài phường Hòa Xuân.", kèm dòng nguồn | chờ duyệt `[ASSUMPTION]` | — |
| `b3.empty` | B3, chưa có vị trí | "Chạm bản đồ để ghim vị trí." | chờ duyệt `[ASSUMPTION]` | — |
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
| `perm.location` | B3, lời giải thích quyền vị trí (dòng trên bản đồ) | "Vị trí giúp phường tìm đúng chỗ cần xử lý. Có thể bỏ qua và ghim trên bản đồ." | chờ duyệt `[ASSUMPTION]` | — |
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
| `sr.domain-switch` | Mở Lĩnh vực khác ở B1 | Dạng "Đã đóng X, mở Y": "Đã đóng Rác thải và vệ sinh môi trường, mở Ô nhiễm nguồn nước" | spine |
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

## Open Questions

Không câu nào chặn việc dựng Figma (memlog 23/11). Cột # giữ số cũ để mọi tham chiếu "Open Questions N" vẫn đúng; câu gộp ghi đủ số cũ. Cột "Chặn mục nào": phần spine sẽ đổi khi có câu trả lời. Nguồn: danh sách **Nguồn** cuối mục.

| # | Câu hỏi | Chủ | Chặn mục nào |
| --- | --- | --- | --- |
| 1-3 | Ba điểm "Cần chốt" của epics; spine đang theo cách hiểu của story. (1) Spine cho gửi và ghi rõ bản đồ không hiện (Story 2.7): bản đồ lỗi khi đã có GPS hoặc EXIF thì cho gửi hay chặn? (2) Spine không hiện địa chỉ ở B3 và B4: địa chỉ chỉ hiện sau khi gửi, đúng không? (3) Story đang hiểu là không hiện ảnh, spine thêm dòng `detail.no-after` `[ASSUMPTION]`: phản ánh Đã xử lý xong (`COMPLETED`) mà Đơn vị chủ trì không có Minh chứng đã duyệt thì hiện gì ở chỗ ảnh sau? | PRD/epics | State B3, B4; Chi tiết phản ánh theo trạng thái |
| 4 | Chưa có loại thông báo khi tách Phản ánh khỏi Nhóm đã ở Đã tiếp nhận (`RECEIVED`) hoặc Đang xử lý (`IN_PROGRESS`) về Đã gửi (`SUBMITTED`); chip của Người gửi sẽ lùi về "Đã gửi" mà không có giải thích. Có thêm loại thông báo cho việc này không? | PRD/epics | Copy Deck (thông báo); Chi tiết phản ánh theo trạng thái |
| 5 | Độ dài tối đa của mô tả (đặt trong setting) là bao nhiêu? | PRD | `text-input`; State B4 (backend từ chối) |
| 6, 16 | Hai việc chưa có quy tắc. (6) Mini App chưa phát hành, phường chưa có Zalo OA, nguồn không nêu kênh nào: Người dân tìm thấy Mini App bằng cách nào (mã QR, đường dẫn, Zalo OA)? (16) Hồ sơ không có mục này ở v1: quy tắc rút đồng ý, xóa tài khoản và thời hạn lưu phản ánh (đang tạm 24 tháng) là gì? | 6: PRD/đội dự án (triển khai); 16: PRD | 6: ngoài Mini App; 16: `consent-block`, Hồ sơ |
| 7 | Memlog ghi `(assumption)` "hiện lại lúc vào màn gửi kế tiếp", rồi `(override)` chuyển sang B4; wireframe ghi "chờ xác nhận". Hỏi lại đồng ý khi nội dung đổi phiên bản đặt ở B4 (chạm Gửi mở 2b), đúng không? | PRD (FR-8) | `consent-block`; State B4 |
| 8 | Token `getPhoneNumber` sống 2 phút. Nếu backend chỉ đổi token khi Người dân chạm Tôi đồng ý ở 2b, người đọc chậm sẽ gặp token hết hạn (spine đã có `err.phone-expired` và giữ việc đã đồng ý). Đổi ngay ở 2a tránh lỗi, nhưng số điện thoại tới backend trước bước đồng ý; đây đúng là điều Story 2.1 đã nêu ở mục "Cần chốt", điểm 5. Backend có đổi token `getPhoneNumber` ngay khi Zalo trả về không? | Kiến trúc (AD-6), cùng PRD (FR-8) | `consent-block` (dòng số đã nhận); State 2a |
| 9 | Người không dùng được bản đồ (trình đọc màn hình, run tay) đặt ghim không chính xác dù có Dịch ghim. Đề xuất: khi quyền vị trí bị từ chối và không có vị trí trong ảnh, cho chọn Khu vực (Hòa Xuân, Hòa Châu, Hòa Phước) làm vị trí thô. Đây là đổi nghiệp vụ của FR-7 (hiện bắt buộc tọa độ); spine chưa áp. Có cho chọn Khu vực thô khi không có GPS ở B3 không? | PRD (FR-7) | State B3; Xin quyền Zalo (vị trí) |
| 10 | Các câu chờ duyệt (đầu § Copy Deck) có được chủ dự án duyệt sau thử với Người dân không? | Chủ dự án, sau thử với Người dân | Copy Deck |
| 11 | Nguồn chỉ có ý "không tự tiếp xúc, không tự thu dọn", chưa có câu nguyên văn. Câu của thông báo đính chính khi gỡ Cờ Đã xác nhận và câu lời khuyên an toàn đầy đủ ở khối nguy hại là gì? | PRD | Copy Deck (`hazard.advice`); An toàn chất thải nguy hại |
| 12 | NFR-10 chỉ nói gửi thất bại. Thoát luồng gửi giữa chừng có giữ bản nháp không? Số bản nháp tối đa là bao nhiêu? Thời hạn giữ bản nháp so với thời hạn giữ ảnh chưa gắn thế nào? Mini App có nhận được thời hạn của `uploadId` để hiện "Ảnh còn giữ đến HH:mm" không? | PRD (NFR-10), kiến trúc (AD-14) | Interaction Primitives, Luồng gửi khi mất mạng |
| 13, 14 | Hành vi webview Zalo chưa kiểm trên máy thật; chưa quan sát Android. (13) `tel:` và API tương ứng của zmp-sdk trên iOS và Android, cách mở lại quyền ảnh và vị trí đã từ chối, nút Back của Android, `getLocation` có trả sai số không? (14) VoiceOver, TalkBack và cỡ chữ hệ thống chạy thế nào trong webview Zalo (vai trò của `Snackbar`, `Sheet`, `Modal`, `BottomNavigation`; tiêu điểm khi đổi màn; giảm chuyển động), và kết quả có buộc bật mục Cỡ chữ không? | Đội dự án (dev), kiểm trên máy thật | `button-call`; `top-bar`; Xin quyền Zalo; Accessibility Floor; Hồ sơ (Cỡ chữ) |
| 15 | Nếu S6 (spike Google Maps JS trong webview) không đạt, nguồn tile cho Leaflet là gì? | Kiến trúc | `map-pin` |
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
- 15: `ARCHITECTURE-SPINE.md` S6.
- 17: Story 2.7; `addendum.md` (xét duyệt quyền).
