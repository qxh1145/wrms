---
name: WRMS Mini App Người dân và Web cán bộ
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

# WRMS — EXPERIENCE.md (Zalo Mini App cho Người dân, Web cho cán bộ)

> **Phạm vi.** Spine này phủ hai bề mặt: Zalo Mini App cho Người dân, và Web cho Admin, Cán bộ phường (gồm Cán bộ phụ trách) và Lãnh đạo. App Flutter của Cán bộ phòng ban chưa thiết kế; hành trình của vai trò này (phía hiện trường của UJ-3, UJ-4) chỉ được nhắc khi nó đổi điều Người dân hay cán bộ trên Web thấy. Từ Foundation tới Open Questions, phần Web nằm ở tiểu mục `### Web` (hoặc `### Web — …`) cuối mỗi section; hành trình Web (UJ-2, UJ-5, UJ-7, UJ-9, UJ-10 và các nhánh phụ) nằm ở § Key Flows.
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
| W-Mật độ | Web: hai mật độ cho Hàng chờ của Admin (1366 × 768) và hai sắc đỏ của dải Cảnh báo đỏ | [`mockups/web-density-options.html`](mockups/web-density-options.html) | Web: Responsive & Platform, Key Flows UJ-2; `DESIGN.md` |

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

**Web.** Web chưa có Figma, wireframe hay mock màn; W-Mật độ là hình duy nhất, và chỉ vẽ Hàng chờ của Admin.

- **W-Mật độ:** khung "A · Gọn" (chữ thân 14px, nút và ô lọc cao 32px, bo 6px, gần mặc định Ant Design) bị loại. Khung "B · Thoáng" (16px, 44px, bo 12px, gần Mini App) được chọn rồi phát triển theo Apple HIG (memlog 23/11). Hai sắc đỏ của dải Cảnh báo đỏ đặt cạnh nút chính: chọn #A33224 (`{colors.status-rejected}`), loại #9F1239.
- **Lệch so với W-Mật độ, spine thắng** (danh sách duy nhất; `DESIGN.md` trỏ về đây):
  - Sider rộng 240px, thu gọn 72px (mock vẽ 220px). Mục menu cao 44px (mock 48px).
  - Tiêu đề trang 26px (mock 16px); tiêu đề Nhóm ở khung chi tiết 20px (mock 24px). Dòng danh sách cao theo nội dung (mock 88px), có ảnh nhỏ đầu dòng (mock không vẽ).
  - Khung chi tiết của Hàng chờ có `web-action-panel` với các bước theo trạng thái Nhóm, đứng trên phần hiện trường; mock chỉ vẽ Phản ánh đại diện, Mức gợi ý và một hàng nút.
  - Dòng đang chọn vẽ vạch trái bằng `border` (mock dùng `box-shadow: inset`).
  - Nút đóng Nhóm ghi "Đóng Ngoài thẩm quyền…" (mock B ghi "Ngoài thẩm quyền…", mock A ghi "Đóng: Ngoài thẩm quyền…") `[ASSUMPTION]`.
  - Thanh đầu trang ghi họ tên và vai trò của tài khoản, không xưng hô (mock ghi "Chị Hà · Admin").
  - Bộ lọc Hàng chờ đủ bốn tiêu chí của FR-13: Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý (mock vẽ ba ô).

## Tóm tắt nhanh

- **Ba việc của Người dân:** gửi phản ánh qua wizard 4 bước (B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi); theo dõi tới khi xong qua Thông báo, Phản ánh của tôi và Chi tiết; trả lời Yêu cầu bổ sung khi cán bộ hỏi và chấm sao khi phản ánh đã xử lý xong.
- **Màn đỉnh:** Chi tiết phản ánh Đã xử lý xong, ảnh lúc gửi và ảnh sau xử lý đặt cạnh nhau (UJ-1 #10, F22).
- **Ràng buộc lớn nhất:** Mini App chạy trong webview Zalo, mới chạy trên một iPhone, chưa quan sát Android; mọi quyền Zalo phải có lời giải thích trước hộp hỏi quyền, nếu không Zalo từ chối xét duyệt.
- **Web, ba vai trò:** Admin duyệt Hàng chờ (Đề xuất gom, Ảnh bị gắn cờ, Loại phản ánh, Từ chối Phản ánh), Tiếp nhận và chuyển mỗi Nhóm cho một Cán bộ phường, xử lý Cờ nguy hại trên Nhóm ở Submitted và quản trị hệ thống. Cán bộ phụ trách bắt đầu ở "Cần xử lý": đặt Mức cuối, giao Nhiệm vụ qua bảng Gợi ý phân luồng, nghiệm thu, thu hồi và giao lại, xử lý Nhóm nguy hại. Lãnh đạo chỉ xem: Nhiệm vụ toàn phường với ba mốc theo dõi, không có nút nào.
- **Màn đỉnh của Web:** Hàng chờ chia đôi ngay sau Tiếp nhận và chuyển (UJ-2); dải Cảnh báo đỏ tắt khi xác nhận Cờ, rồi Kết thúc xử lý nguy hại ghi trên điện thoại (UJ-9); màn Nghiệm thu `web-compare` khi Duyệt (UJ-5); Nhiệm vụ lọc quá hạn (UJ-7); Nhiệm vụ lọc "chưa đọc" của Lãnh đạo (UJ-10).
- **Ràng buộc lớn nhất của Web:** khung thiết kế 1366px và mọi màn reflow tới 320px, nhưng chỉ màn của Cán bộ phường phải dùng được trên trình duyệt điện thoại, kể cả chụp ảnh hiện trường; dải Cảnh báo đỏ chỉ đến qua hỏi định kỳ (chu kỳ chưa có giá trị, W2), không có kênh ngoài web.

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

- **Bề mặt:** web cho Admin (`ADMIN`), Cán bộ phường (`WARD_OFFICER`; gọi là Cán bộ phụ trách khi nói về Nhóm được chuyển cho mình) và Lãnh đạo (`WARD_LEADER`). Chrome và Edge bản mới, khung thiết kế từ 1366px (NFR-7; Story 0.12). Mọi màn của Cán bộ phường còn phải dùng được trên trình duyệt điện thoại, kể cả chụp ảnh hiện trường (memlog 23/11; NFR-7). Màn của cả ba vai trò reflow tới 320 CSS px theo cùng điểm ngắt (Web — Responsive & Platform); Admin và Lãnh đạo không được cam kết trải nghiệm trên điện thoại (W3, đã chốt).
- **Thư viện:** React 19.3, Vite 8, React Router 8, Ant Design 6, TanStack Query 5 (`ARCHITECTURE-SPINE.md` Stack; Story 0.12). Mọi lời gọi API qua `packages/api-client`. Spine chỉ đặc tả phần lệch khỏi mặc định của Ant Design 6; theme (token, ánh xạ màu) ở `DESIGN.md` § Components, tiểu mục Web. Icon cùng bộ nét mảnh với Mini App; tên icon Lucide trong spine là ví dụ.
- **Phiên:** đăng nhập bằng tên đăng nhập và mật khẩu ở `web-login`; backend đặt cookie `HttpOnly`, `Secure`, `SameSite=Strict`, cùng origin với API (FR-2; NFR-5; AD-5; Story 1.3). Phiên hết sau 8 giờ không có request; khi đó web mở hộp đăng nhập lại và giữ trang đang mở (memlog 23/11; lệch Story 1.3 "web về màn hình đăng nhập"). Hai phút trước khi hết, web báo trước bằng `web.session.warn` kèm nút gửi một request để giữ phiên (WCAG 2.2.1) `[ASSUMPTION]`. Sai mật khẩu 5 lần liên tiếp thì tài khoản bị chặn đăng nhập 15 phút (`LOGIN_LOCKED`). Tài khoản có cờ phải đổi mật khẩu chỉ thấy màn Đổi mật khẩu lần đầu (`PASSWORD_CHANGE_REQUIRED`). Đăng xuất ở menu tài khoản trên `web-header`.
- **Vai trò và phạm vi dữ liệu.** Đây là nơi duy nhất ghi quy tắc phạm vi của Web; các tiểu mục Web khác trỏ về đây (NFR-4; AD-2, AD-3).
  - **Admin:** đọc toàn phường. Thao tác trên Nhóm ở Submitted; sau khi chuyển chỉ còn ba ngoại lệ luôn do Admin: gom, tách, gộp (FR-14); chuyển lại quyền phụ trách (FR-18); quyết định Ảnh bị gắn cờ, kể cả khi Nhóm đã Received hoặc In Progress (FR-15, chốt 22/11). Không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu (PRD §4; Story 4.3). Giả định một Admin (PRD §14 câu 46).
  - **Cán bộ phường:** chỉ thấy và thao tác trên Nhóm mình phụ trách, kể cả bản đồ, dashboard, Nhóm nguy hại; **không thấy Hàng chờ** (FR-18). Nhóm ngoài phạm vi trả 404 và hiện như Nhóm không tồn tại. Không tiếp nhận, không gom, tách, gộp, không quyết định Ảnh bị gắn cờ, không chuyển quyền, không đổi Phản ánh đại diện (`ARCHITECTURE-SPINE.md` M16); Nhóm gom sai thì báo Admin ngoài hệ thống.
  - **Lãnh đạo:** đọc toàn phường, không ghi: mọi route ghi trả 403, trừ đổi mật khẩu và họ tên của chính mình (FR-61; AD-3; Story 1.7). Web **ẩn hẳn** nút thao tác, không khóa xám (memlog 23/11); `web-header` ghi "Chỉ xem" cạnh vai trò. Dữ liệu đang ẩn (mô tả, tọa độ, ảnh của Phản ánh bị từ chối) không được trả về (Story 9.11). Không xuất CSV, không mở lại dữ liệu ẩn. Route Lãnh đạo xem Hàng chờ và Nhóm nguy hại là giả định (W8).
  - **Cán bộ phòng ban** đăng nhập web: backend trả `WRONG_PLATFORM`, web nêu app đúng (`web.err.wrong-platform`; FR-2; AD-5 quy tắc 3).
  - Mỗi tài khoản đúng một vai trò; người giữ cả Admin và Cán bộ phường chưa có cách đổi vai trò (W7).
- **Thông báo theo vai trò** (FR-34; AD-10; Story 4.1, 9.8, 12.11, 12.22):

  | Vai trò | Thông báo trong web | Cảnh báo đỏ | Thông báo trình duyệt, âm báo |
  | --- | --- | --- | --- |
  | Admin | Không có danh sách; chỉ huy hiệu số Nhóm ở mục Hàng chờ | Mọi Cờ Chờ xác nhận của toàn phường | Có, sau khi bấm bật trong trang |
  | Cán bộ phường | Chuông, `web-notification-popover`, trang Thông báo; số chưa đọc làm mới khi mở trang và theo chu kỳ (mặc định 60 giây, setting). Không email, không SMS | Cờ Chờ xác nhận của Nhóm mình phụ trách | Có, sau khi bấm bật trong trang |
  | Lãnh đạo | Không | Không (W14) | Không |

- **Ngôn ngữ và giờ:** chỉ tiếng Việt; giờ Việt Nam (lưu UTC), dạng "14/11/2026 · 16:05" như `timeline`. Câu lỗi và thông báo do backend viết bằng tiếng Việt (NFR-7). Chuỗi mặc định của Ant Design và dayjs theo `locale` tiếng Việt (`DESIGN.md` § Components, Web — Ant Design 6 theme); câu lỗi của `Form` lấy từ Web — Copy Deck, không dùng câu mặc định; rà chuỗi tiếng Anh còn sót khi dựng.
- **Chế độ màu:** chỉ light mode, như Mini App.
- **Thuật ngữ của tiểu mục Web.** *Cán bộ*: người dùng của ba vai trò web. Mã màn Web-1 đến Web-21: bảng màn ở Information Architecture, tiểu mục Web. W1 đến W15: Open Questions, tiểu mục Web. Component `web-*`: hành vi ở Component Patterns, tiểu mục Web; hình ở `DESIGN.md` § Components cùng tên. Id chuỗi `web.*`: Copy Deck, tiểu mục Web.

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

### Web

21 màn, đánh số Web-1 đến Web-21. Khung chung `web-layout`: dải Cảnh báo đỏ (`web-alert-band`, khi có) trên cùng; bên dưới là Sider trái (`web-menu`, tối đa hai cấp theo HIG) và vùng chính có `web-header`. Màn chi tiết mở trong vùng chính, mục menu cha vẫn được chọn. Hình: chưa có, trừ Hàng chờ (W-Mật độ).

**Menu theo vai trò** (memlog 23/11; nhãn `web.menu.admin`, `web.menu.officer`, `web.menu.leader`). Tổng quan và Bản đồ rời menu nếu FR-37, FR-36 bị cắt (PRD §10.3).

| Vai trò | Màn đầu sau đăng nhập | Mục menu, theo thứ tự | Trên `web-header` |
| --- | --- | --- | --- |
| Admin | Hàng chờ `[ASSUMPTION]` (memlog: chưa hỏi riêng) | Hàng chờ (huy hiệu số Nhóm, Story 4.1) · Tất cả Nhóm · Nhóm nguy hại · Tổng quan · Bản đồ · Quản trị (cấp hai: Tài khoản, Danh mục, Đơn vị xử lý, Quy tắc phân luồng, Cài đặt, Dữ liệu ẩn, Xuất số liệu) | Tiêu đề trang, menu tài khoản |
| Cán bộ phường | Cần xử lý | Cần xử lý · Nhóm của tôi · Nhiệm vụ · Nhóm nguy hại · Tổng quan · Bản đồ | Tiêu đề trang, chuông, menu tài khoản |
| Lãnh đạo (chỉ xem) | Nhiệm vụ | Nhiệm vụ · Tất cả Nhóm · Hàng chờ · Nhóm nguy hại · Tổng quan · Bản đồ | Tiêu đề trang, menu tài khoản |

**Bảng màn.** Cột Hành trình trỏ tới Key Flows, tiểu mục Web ("nhánh" là các nhánh phụ `[ASSUMPTION]` cuối mục đó).

| # | Màn | Vai trò | Tới từ | Nội dung chính | Hành trình |
| --- | --- | --- | --- | --- | --- |
| Web-1 | Đăng nhập | Cả ba | Mở web khi chưa có phiên; Đăng xuất | `web-login`: tiêu đề `web.login.title`, ô tên đăng nhập, ô mật khẩu, nút Đăng nhập; lỗi đăng nhập (Story 1.3) | UJ-2 #1; UJ-10 #1; nhánh UJ-6 |
| Web-2 | Đổi mật khẩu lần đầu | Cả ba | Đăng nhập khi tài khoản có cờ phải đổi mật khẩu | Mật khẩu hiện tại, mật khẩu mới, nhập lại; không có menu (Story 1.3) | Nhánh UJ-6 |
| Web-3 | Hồ sơ | Cả ba | Menu tài khoản | Họ tên (sửa được), tên đăng nhập, vai trò; Đổi mật khẩu (Story 1.7); Admin và Cán bộ phường: bật thông báo trình duyệt và công tắc âm báo riêng (`web.profile.sound`) `[ASSUMPTION]`; Đăng xuất | Nhánh UJ-6 |
| Web-4 | Hàng chờ | Admin; Lãnh đạo chỉ xem (W8) | Màn đầu của Admin; menu | `web-split-view`. Trái: Nhóm ở Submitted (Story 4.1), Nhóm có Cờ Chờ xác nhận luôn đứng đầu với `web-hazard-tag`, rồi theo Mức gợi ý và thời điểm gửi cũ nhất (FR-13; M-11); mỗi dòng có ảnh đầu tiên, Loại phản ánh, địa chỉ, thời điểm gửi của Phản ánh đại diện, số Phản ánh, Mức gợi ý, số Ảnh bị gắn cờ, nhãn `web.label.ai`; lọc theo Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý. Phải: Chi tiết Nhóm đang chọn (nội dung của Web-6) | UJ-2; UJ-9; UJ-8 (anh Khoa); nhánh gộp, tách |
| Web-5 | Tất cả Nhóm | Admin; Lãnh đạo | Menu; `web-stat-card` ở Tổng quan | `web-table` toàn phường: Loại phản ánh, Khu vực, trạng thái, Cán bộ phụ trách, số Phản ánh, Mức, Cờ, thời điểm gửi; lọc theo trạng thái, Cán bộ phụ trách, "có Ảnh bị gắn cờ chờ quyết định" (memlog 23/11; Story 4.3) | Nhánh gộp, tách; nhánh Dashboard (chị Phương) |
| Web-6 | Chi tiết Nhóm | Cả ba (Cán bộ phường chỉ Nhóm mình) | Dòng ở mọi danh sách; thông báo; dải Cảnh báo đỏ (một Nhóm); điểm trên Bản đồ | `web-page-header`. Cột trái (hiện trường): ảnh, Phản ánh đại diện và các Phản ánh khác, bản đồ nhỏ, lịch sử (`timeline`, có người thao tác và vai trò; FR-35; Story 9.9), điểm đánh giá của Người gửi (FR-45). Cột phải: `web-action-panel` theo vai trò và trạng thái, danh sách Nhiệm vụ kèm ba mốc (Web — State Patterns, Chi tiết Nhóm theo trạng thái) | UJ-2, UJ-5, UJ-7, UJ-9, UJ-10; mọi nhánh |
| Web-7 | Nghiệm thu | Cán bộ phụ trách | Nghiệm thu… trên dòng Nhiệm vụ ở Chờ nghiệm thu; khối Minh chứng chờ nghiệm thu ở Cần xử lý | `web-compare`: Trước, Sau, các lần nộp trước kèm lý do trả lại, Kiểm tra hiện trường, Trả lại…, Duyệt (FR-30; Story 8.3–8.5, 8.7) | UJ-5; nhánh UJ-3 |
| Web-8 | Cần xử lý | Cán bộ phường | Màn đầu; menu | Ba khối (`web.todo.blocks`): Nhóm mới được chuyển; Minh chứng chờ nghiệm thu; "Chờ xét và quá hạn" gồm đúng ba mục của FR-34 (Nhiệm vụ Người nhận từ chối, chưa xét, Nhiệm vụ quá hạn, Nhiệm vụ phối hợp ngoài hệ thống quá Hạn chót chưa có kết quả), không tự ẩn, truy vấn theo Cán bộ phụ trách hiện tại (Story 9.8; AD-10 quy tắc 7). Hai khối đầu là phần UX thêm (W1) | UJ-5 #1; UJ-7 #2; nhánh UJ-4 |
| Web-9 | Nhóm của tôi | Cán bộ phường | Menu | `web-table` các Nhóm mình phụ trách (Story 5.1): Loại phản ánh, Khu vực, trạng thái, Mức cuối, số Nhiệm vụ đang mở, Cờ, thời điểm tiếp nhận; lọc theo trạng thái | Nhánh Xác minh hiện trường |
| Web-10 | Nhiệm vụ | Cán bộ phường (Nhiệm vụ của Nhóm mình); Lãnh đạo (toàn phường, màn đầu) | Menu | `web-table`, mỗi dòng một Nhiệm vụ: Nhóm (Loại phản ánh, Khu vực), Đơn vị xử lý, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Mốc đã đọc, Mốc đã xử lý, Hạn chót. `web-filter-chips`: Cán bộ phường có quá hạn, sắp quá hạn, chưa đọc, chưa xử lý; Lãnh đạo có chưa đọc, chưa xử lý, quá hạn. Lọc theo trạng thái, Đơn vị xử lý, Người nhận (FR-22, FR-62; Story 5.3, 9.10) | UJ-7; UJ-10 |
| Web-11 | Nhóm nguy hại | Cả ba (Cán bộ phường trong phạm vi; Lãnh đạo W8) | Menu; dải Cảnh báo đỏ (từ hai Nhóm) | `web-table`: Nhóm có Cờ Chờ xác nhận hoặc Đã xác nhận ở mọi trạng thái; Chờ xác nhận trước, rồi theo thời điểm gắn Cờ cũ nhất; cột nguồn Cờ, trạng thái Cờ, trạng thái Nhóm, Cán bộ phụ trách (FR-13; Story 9.12, 12.13) | UJ-9 |
| Web-12 | Thông báo | Cán bộ phường | "Xem tất cả" ở `web-notification-popover` | Mọi thông báo, mới nhất trước, phân trang; dòng chưa đọc có chấm và chữ đậm; bấm dòng mở Nhóm hoặc Nhiệm vụ (Story 9.8) | Nhánh Yêu cầu bổ sung |
| Web-13 | Tổng quan | Cả ba (Cán bộ phường trong phạm vi) | Menu | `web-stat-card`, `web-chart` theo FR-37, trong khoảng thời gian chọn được; danh sách chỉ số chưa chốt (W11) | Nhánh Dashboard |
| Web-14 | Bản đồ | Cả ba (Cán bộ phường trong phạm vi) | Menu | `web-map`: một điểm là một Phản ánh, bấm mở Nhóm; dưới bản đồ là danh sách điểm nhìn thấy được, cùng bộ lọc; lọc theo Lĩnh vực, Loại phản ánh, trạng thái, khoảng thời gian; Phản ánh bị từ chối đã xóa chi tiết hiện theo Khu vực (FR-36; Story 10.8, 10.9) | Nhánh Dashboard |
| Web-15 | Quản trị · Tài khoản | Admin | Menu Quản trị | `web-table` tài khoản cán bộ; tạo, sửa, khóa, mở khóa, đặt lại mật khẩu; khóa Cán bộ phường còn phụ trách Nhóm thì hiện số Nhóm đang mở (FR-3; Story 1.4, 1.5, 4.11) | Nhánh UJ-6 |
| Web-16 | Quản trị · Danh mục | Admin | Menu Quản trị | Lĩnh vực và Loại phản ánh: thêm, đổi tên hiển thị, ẩn; Lĩnh vực thí điểm không ẩn được (FR-4; Story 1.11) | Nhánh UJ-6 |
| Web-17 | Quản trị · Đơn vị xử lý | Admin | Menu Quản trị | Đơn vị, chế độ "trong hệ thống" hoặc "phối hợp ngoài hệ thống", ẩn (FR-5; Story 1.12) | Nhánh UJ-6 |
| Web-18 | Quản trị · Quy tắc phân luồng | Admin | Menu Quản trị | Bảng quy tắc: điều kiện (Loại phản ánh, từ khóa, khung giờ gửi, Cờ nguy hại) và Đơn vị phối hợp; chủ trì mặc định Phòng Kinh tế, Hạ tầng và Đô thị (FR-57; Story 12.2) | Nhánh UJ-6 |
| Web-19 | Quản trị · Cài đặt | Admin | Menu Quản trị | Setting của hệ thống, mỗi dòng tên, giá trị, đơn vị (Story 1.13) | Nhánh UJ-6 |
| Web-20 | Quản trị · Dữ liệu ẩn | Admin | Menu Quản trị | Phản ánh bị từ chối và ảnh bị loại đang ẩn, số ngày còn lại tới khi xóa (90 ngày); mở chi tiết Phản ánh có nút "Mở lại dữ liệu đang ẩn" (FR-41; Story 11.8) | Nhánh UJ-6 |
| Web-21 | Quản trị · Xuất số liệu | Admin | Menu Quản trị | Chọn bộ số liệu (SM-1 đến SM-4, lịch sử, SM-R6, SM-R5, SM-C5) và khoảng thời gian; Xuất CSV (FR-38; Story 10.1–10.3) | Nhánh Dashboard (chị Hà) |

**Hàng chờ chỉ gồm Nhóm ở Submitted** (memlog 23/11; Story 4.1). Vế "hoặc có Đề xuất gom chờ duyệt" trong định nghĩa Hàng chờ ở PRD §4 còn nằm ở "Cần chốt" của Story 4.1; spine hiện Đề xuất gom ở Nhóm đang Submitted của đề xuất `[ASSUMPTION]`.

**Hộp và biểu mẫu trong màn** (không tính là màn). `web-modal`: Tiếp nhận và chuyển, Xác nhận Cờ của Admin, Gắn Cờ nguy hại, Từ chối Phản ánh, Đóng Ngoài thẩm quyền, Gộp vào Nhóm khác, Tách khỏi Nhóm, Chuyển lại quyền phụ trách, Sửa Loại phản ánh, Gửi Yêu cầu bổ sung, Thu hồi, Giao lại, Đổi Hạn chót, Xét lý do từ chối, Ghi đã báo, Ghi kết quả, Trả lại, tạo và sửa tài khoản, đăng nhập lại khi hết phiên (id ở Web — Copy Deck). Biểu mẫu nằm trong bước của `web-action-panel`: Cờ nguy hại (gồm gỡ Cờ), Đề xuất gom, Ảnh bị gắn cờ, Loại phản ánh, Xác minh hiện trường, Mức cuối, Phân luồng và giao (`web-routing-table`), Kết thúc xử lý nguy hại.

**Đường đi.**

- Mở web → (chưa có phiên) Web-1 → (có cờ phải đổi mật khẩu) Web-2 → màn đầu theo vai trò.
- Admin: Hàng chờ → chọn Nhóm (khung phải) → các bước của `web-action-panel` → Tiếp nhận và chuyển… → Nhóm rời danh sách, khung phải chuyển sang Nhóm kế. Dưới 1200px: Hàng chờ (danh sách) → một dòng → Chi tiết Nhóm → liên kết quay lại về Hàng chờ, giữ dòng đang chọn. Nhóm đã chuyển: Tất cả Nhóm → Chi tiết Nhóm.
- Cán bộ phường: Cần xử lý → một dòng → Chi tiết Nhóm → Nghiệm thu… → Web-7 → về Chi tiết Nhóm. Chuông → Popover → một dòng → Chi tiết Nhóm hoặc Nhiệm vụ; Xem tất cả → Thông báo.
- Lãnh đạo: Nhiệm vụ → một dòng → Chi tiết Nhóm (chỉ xem) → quay lại Nhiệm vụ, giữ bộ lọc.
- Dải Cảnh báo đỏ → Xem → Chi tiết Nhóm (một Nhóm) hoặc Nhóm nguy hại lọc Chờ xác nhận (từ hai Nhóm).
- Bản đồ → bấm điểm → Chi tiết Nhóm. Tổng quan → bấm `web-stat-card` → danh sách đã lọc đúng con số (Tất cả Nhóm, Nhóm của tôi hoặc Nhiệm vụ).
- Quay lại: liên kết quay lại của `web-page-header` và nút quay lại của trình duyệt đưa về danh sách trước với đúng bộ lọc, trang và dòng đang chọn, vì các giá trị này nằm trong URL `[ASSUMPTION]`.

**Quy tắc lớp chồng.** Một `web-modal` một lúc, không chồng hai hộp. Hộp đăng nhập lại khi hết phiên là ngoại lệ duy nhất: nằm trên mọi lớp, hộp bên dưới giữ dữ liệu đã nhập `[ASSUMPTION]`. Bước nối tiếp nhau (Xét lý do từ chối rồi Giao lại) đổi nội dung trong cùng một hộp, không mở hộp thứ hai.

**Đóng IA.** Mỗi màn Web-1 đến Web-21 có ít nhất một hành trình (cột Hành trình). Mỗi nhu cầu của ba vai trò web trong `.working/source-digest.md` §2.2–2.5 có chỗ trên Web:

| Nhu cầu (`.working/source-digest.md`) | Chỗ trên Web |
| --- | --- |
| §2.2 Hàng chờ, nhãn phân tích, lọc, Cờ đứng đầu | Web-4 |
| §2.2 Xem Nhóm và từng Phản ánh, ghi lượt xem (SM-1) | Khung phải Web-4; Web-6 |
| §2.2 Đề xuất gom, tách, gộp | Bước Đề xuất gom; Tách khỏi Nhóm…, Gộp vào Nhóm khác… |
| §2.2 Ảnh bị gắn cờ, cả khi Received hoặc In Progress | Bước Ảnh bị gắn cờ ở Web-6; bộ lọc ở Web-5 |
| §2.2 Sửa Loại phản ánh theo Nhãn ảnh, đổi Phản ánh đại diện | Bước Loại phản ánh; Đặt làm Phản ánh đại diện |
| §2.2 Từ chối Phản ánh; Tiếp nhận và chuyển; chuyển lại quyền | Từ chối Phản ánh…; Tiếp nhận và chuyển…; Chuyển lại quyền phụ trách…, Web-15 khi khóa tài khoản |
| §2.2 Cờ trên Nhóm Submitted (xác nhận kèm chọn Cán bộ phụ trách, gỡ, gắn tay); Ngoài thẩm quyền | Bước Cờ nguy hại; Gắn Cờ nguy hại…; Đóng Ngoài thẩm quyền… |
| §2.2 Quản trị (tài khoản, danh mục, Đơn vị, quy tắc, setting, dữ liệu ẩn, CSV) | Web-15 đến Web-21 |
| §2.2, §2.3, §2.5 Bản đồ, dashboard | Web-14, Web-13 |
| §2.2, §2.3 Cảnh báo đỏ; Admin không có danh sách thông báo | `web-alert-band`; huy hiệu Hàng chờ |
| §2.3 Danh sách và chi tiết Nhóm mình phụ trách | Web-9, Web-6 |
| §2.3 Mức cuối; Xác minh hiện trường; Yêu cầu bổ sung | Bước Mức cuối; bước Xác minh hiện trường; Gửi Yêu cầu bổ sung… trên từng Phản ánh |
| §2.3 Theo dõi Nhiệm vụ, bảy bộ lọc, đổi Hạn chót | Web-10; Đổi Hạn chót… |
| §2.3 Gợi ý phân luồng, giao (Cán bộ phòng ban, Nhóm xử lý), chủ trì, giao lại, thu hồi | `web-routing-table`; Giao lại…; Thu hồi… |
| §2.3 Ngoài hệ thống: "đã báo", kết quả | Ghi đã báo…; Ghi kết quả… |
| §2.3 Xét lý do từ chối; Nghiệm thu | Xét lý do từ chối…; Web-7 |
| §2.3 Cờ trên Nhóm mình; Kết thúc xử lý nguy hại; Nhóm nguy hại | Bước Cờ nguy hại; bước Kết thúc xử lý nguy hại; Web-11 |
| §2.3 Ngoài thẩm quyền; sửa Loại phản ánh (Received, In Progress) | Đóng Ngoài thẩm quyền…; Sửa Loại phản ánh… |
| §2.3 Thông báo kèm số chưa đọc; "Cần xử lý" | Chuông, Web-12; Web-8 |
| §2.3 Lịch sử, điểm đánh giá | Cột trái Web-6 |
| §2.5 Lãnh đạo: Nhóm, Nhiệm vụ, lịch sử, ba mốc, Hàng chờ, Nhóm nguy hại (chỉ xem) | Web-10, Web-5, Web-6, Web-4, Web-11 |
| §2.5 Đổi mật khẩu, hồ sơ (mọi cán bộ web) | Web-2, Web-3 |
| §2.4 Cán bộ phòng ban | Không có trên Web (`WRONG_PLATFORM`); app Flutter chưa thiết kế |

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

### Web

Cùng giọng với Mini App: **không xưng hô**, không chào tên, không dấu chấm than, tiếng Việt có dấu. Câu cho cán bộ ngắn, nghiệp vụ, dùng đúng thuật ngữ PRD §4: Nhóm phản ánh, Phản ánh đại diện, Đề xuất gom, Ảnh bị gắn cờ, Mức gợi ý, Mức cuối, Gợi ý phân luồng, Đơn vị chủ trì, Đơn vị phối hợp, Nhiệm vụ, Người nhận, Nhóm xử lý, Trưởng nhóm, Hạn chót, Minh chứng, Nghiệm thu, Kiểm tra hiện trường, Xác minh hiện trường, Yêu cầu bổ sung, Cờ nguy hại, Cảnh báo đỏ, Kết thúc xử lý nguy hại, Mốc đã đọc, Mốc đã xử lý, Mốc đã trả lời công dân. Tên người hiện bằng họ tên Admin đã nhập, không thêm "anh", "chị". Tên Đơn vị xử lý, Lĩnh vực, Loại phản ánh lấy từ danh mục.

**Cán bộ không bao giờ thấy enum** (`IN_PROGRESS`, `PENDING`, `HAZARD_LOCKED`…) hay tên trạng thái tiếng Anh (memlog 23/11). Mọi trạng thái hiện bằng `status-chip` với nhãn ở hai bảng dưới. Trạng thái kỹ thuật `MERGED` không hiện ở danh sách nào (AD-7 quy tắc 7).

**Nhãn trạng thái Nhóm trên Web.** Đây là nơi chốt chữ nhãn; icon và màu chỉ ghi ở `DESIGN.md` § Components, Web — Trạng thái, nối bằng cột trạng thái gốc.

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
| Declined | Người nhận từ chối (không dùng "Bị từ chối": chỉ khác "Đã từ chối" của Phản ánh một chữ, và là nhãn Mini App đã bỏ) |
| Submitted | Chờ nghiệm thu |
| Approved | Đã duyệt |
| Returned | Bị trả lại |
| Cancelled | Đã thu hồi |
| On Hold | Tạm dừng |

Nhiệm vụ phối hợp ngoài hệ thống dùng cùng nhãn theo đường rút gọn của nó (Đã giao, Đã nhận khi ghi "đã báo", Đã duyệt khi ghi kết quả, hoặc Đã thu hồi), kèm chữ `web.ext.label` trên dòng.

**Cờ nguy hại và mức ưu tiên** (nguyên văn PRD). Trạng thái Cờ: Chờ xác nhận · Đã xác nhận · Đã gỡ · Đã xử lý. Mức ưu tiên: Thấp · Trung bình · Cao. Mức của AI luôn viết "Mức gợi ý: Cao", không bao giờ chỉ "Cao", để không lẫn với Mức cuối.

**Chuỗi nguyên văn PRD phải giữ** (id ở Web — Copy Deck). "đang phân tích", "chưa phân tích", "đề xuất gom" (FR-13); "quá hạn", "quá hạn đọc", "chưa đọc", "chưa xử lý" (FR-40, FR-62, FR-63); "Dừng xử lý, không tiếp xúc chất thải" (FR-42, trên Nhiệm vụ Tạm dừng); "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" (FR-53, lý do nút giao bị khóa); "hiện trường sạch" / "còn chất thải thông thường" (FR-55); "Phát hiện chất thải nguy hại" (FR-43, lý do thu hồi của hệ thống); kênh "gọi điện" / "trực tiếp" / "văn bản" (FR-59); "phối hợp ngoài hệ thống"; lý do đóng "Ngoài thẩm quyền" (FR-56). Không viết hoa lại, không thêm dấu câu vào giữa. Ở đầu chip lọc, chữ cái đầu được viết hoa ("Chưa đọc 2").

**Nút và hộp xác nhận** (HIG; memlog 23/11).

- Nhãn nút bắt đầu bằng động từ và nêu đúng việc: "Tiếp nhận và chuyển…", "Giao 3 Nhiệm vụ", "Duyệt". Không "OK", không "Có/Không", không "Xác nhận" trơn.
- Dấu ba chấm "…" khi bấm chưa ghi gì mà mở `web-modal`, biểu mẫu trong bước hay màn khác; nút ghi thật không có "…".
- Tiêu đề hộp nêu việc cụ thể, dạng câu hỏi khi cần chọn ("Từ chối Phản ánh này?"), không "Xác nhận" hay "Lỗi". Thân hộp nêu hệ quả trong một hai câu; có câu "Không hoàn tác được." khi đúng như vậy.
- Thành công: câu quá khứ nêu việc và kết quả, ví dụ `web.msg.completed`. Không "Thành công", không "Thao tác hoàn tất".

**Câu lỗi.** Như Mini App: nói việc gì xảy ra, cái gì còn giữ, làm gì tiếp; backend trả `message` thì hiện nguyên văn; không hiện mã lỗi (`409`, `INVALID_STATE`), không câu "Đã xảy ra lỗi" trơn. Nút bị khóa luôn có dòng lý do ngay cạnh, nguyên văn khi nguồn có câu (FR-53; Story 6.1, 6.3).

| Do | Don't |
| --- | --- |
| "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi." | "Cập nhật thành công!" |
| Nhãn "Chờ nghiệm thu" | "SUBMITTED" hoặc "Submitted" |
| "Mức gợi ý: Cao" | "Cao (AI)" hoặc chỉ "Cao" |
| "Đã tiếp nhận và chuyển cho {họ tên}." | "Anh Minh đã được giao", "Bạn đã chuyển Nhóm" |
| Nút "Từ chối Phản ánh…" mở hộp có ô lý do | Nút "Xóa", hoặc nút đỏ nổi bật làm nút chính |
| "Nhóm vừa được người khác cập nhật. Trang đã tải lại trạng thái mới." | "409 Conflict", "INVALID_STATE" |
| Lãnh đạo không thấy nút | Nút xám kèm chú thích "Không có quyền" |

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

### Web

Component Web dựng trên Ant Design 6; tên dùng chung với `DESIGN.md` § Components (tiểu mục Web), nơi có hình và token. Bảng nêu quy tắc chính; component có thêm quy tắc ở khối **Chi tiết theo component** bên dưới, cùng thứ tự Hành vi · Trạng thái · Đọc · Ràng buộc. Câu chữ ghi bằng id của Web — Copy Deck.

| Component | Dùng ở | Quy tắc chính |
| --- | --- | --- |
| Khung trang (`web-layout`) | Mọi màn sau đăng nhập | Thứ tự từ trên: dải Cảnh báo đỏ, rồi Sider bên trái và vùng chính có thanh đầu trang. Sider thu gọn bằng nút có nhãn đọc `web.sr.menu-collapse`; không ẩn mặc định (HIG); kích thước ở `DESIGN.md`. Sider thu gọn chỉ còn icon: tên mục hiện bằng tooltip cả khi rê chuột lẫn khi có tiêu điểm, Esc tắt tooltip. Landmark: dải là `region` đứng trước `header` (banner, thanh đầu trang); Sider là `nav` có nhãn `web.sr.nav`; vùng chính là `main`, đích của liên kết bỏ qua (`web.sr.skip`), mục Tab đầu tiên sau dải. |
| Dải Cảnh báo đỏ (`web-alert-band`) | Mọi trang của Admin và Cán bộ phường khi có Cờ Chờ xác nhận trong phạm vi | Không nút đóng, không "đã đọc"; mất khi Cờ rời Chờ xác nhận. Một Nhóm: Xem mở Chi tiết Nhóm; từ hai Nhóm: Xem mở Nhóm nguy hại lọc Chờ xác nhận. Lãnh đạo không có. |
| Menu dọc (`web-menu`) | Sider | Tối đa hai cấp; chỉ Quản trị có cấp hai, gập mở. Mục cha giữ trạng thái chọn khi mở màn chi tiết thuộc nó. Huy hiệu số chỉ có ở Hàng chờ của Admin (`web.sr.badge`). Menu là danh sách liên kết thường trong `nav`, mục đang chọn có `aria-current="page"`; không dùng `role="menu"` (Tab phải rời menu sau một lần). `Menu` của Ant Design không bỏ được `role="menu"` thì tự dựng bằng liên kết; kiểm bằng NVDA khi dựng. |
| Thanh đầu trang (`web-header`) | Mọi màn | Tiêu đề trang ngắn (`web.page.titles`; HIG dưới 15 ký tự khi được); chuông chỉ với Cán bộ phường; menu tài khoản (`web.account`; Lãnh đạo có chữ "Chỉ xem"). Trang không có `web-page-header`: tiêu đề là `h1` của trang. Trang có `web-page-header` (Chi tiết Nhóm, Nghiệm thu): tiêu đề là tên mục menu cha, không phải thẻ tiêu đề; `h1` duy nhất là tiêu đề của `web-page-header`. Không đặt nút thao tác nghiệp vụ trên thanh này. |
| Popover thông báo (`web-notification-popover`) | Chuông của Cán bộ phường | Khoảng 10 thông báo gần nhất; bấm dòng đánh dấu đã đọc rồi mở đích; "Xem tất cả" mở Web-12. Hộp không chặn, quản lý tiêu điểm tự dựng (chi tiết bên dưới). |
| Chia đôi (`web-split-view`) | Hàng chờ, từ 1200px | Chọn bên trái, xem và làm bên phải; làm xong Nhóm này thì Nhóm kế được chọn, không rời trang. Danh sách rộng cố định, không kéo vạch chia (memlog 23/11 `(override)`). Dưới 1200px Hàng chờ là danh sách mở Chi tiết Nhóm. |
| Dòng danh sách Web (`web-list-row`) | Hàng chờ, Cần xử lý, Popover, Thông báo, danh sách điểm dưới bản đồ; mọi bảng dưới 768px (trừ bảng Quản trị) | Bấm cả dòng mở đích. Không thao tác ẩn khi rê chuột. Dòng có Cờ Chờ xác nhận mang `web-hazard-tag` ở dòng riêng. Ảnh nhỏ đầu dòng Hàng chờ là trang trí: `alt=""`, thông tin đã có ở chữ. |
| Bảng (`web-table`) | Tất cả Nhóm, Nhóm của tôi, Nhiệm vụ, Nhóm nguy hại, Quản trị | Sắp bằng tiêu đề cột, phân trang; độ rộng cột cố định, không kéo mép cột (memlog 23/11 `(override)`); nền dòng xen kẽ; bấm dòng mở Chi tiết. |
| Chip lọc nhanh (`web-filter-chips`) | Đầu Nhiệm vụ, Nhóm nguy hại | Chip có số; bật tắt bằng một lần bấm; trạng thái nằm trong URL. |
| Đầu trang chi tiết (`web-page-header`) | Chi tiết Nhóm, Nghiệm thu | Liên kết quay lại (`web.link.back`) về danh sách trước, giữ bộ lọc. Tiêu đề là Loại phản ánh của Phản ánh đại diện: `{typography.h1}`, thẻ `h1`, khi là trang; `{typography.web-heading}`, thẻ `h2`, khi nằm trong khung phải của Hàng chờ. Chip trạng thái, `web-hazard-tag` khi có; dòng phụ: Lĩnh vực · Khu vực · số Phản ánh · Cán bộ phụ trách · thời điểm gửi sớm nhất. |
| Khung việc cần làm (`web-action-panel`) | Cột phải Chi tiết Nhóm; khung phải Hàng chờ | Bước đánh số theo trạng thái Nhóm và vai trò; nút khóa luôn kèm lý do; Lãnh đạo không có bước, không có nút, khung tên "Theo dõi". Bố cục theo bề rộng khung chứa (chi tiết bên dưới). |
| Bảng Gợi ý phân luồng (`web-routing-table`) | Bước Phân luồng và giao | Mỗi dòng một Đơn vị, có ô chọn dòng; đúng một chủ trì; một nút "Giao N Nhiệm vụ" tạo mọi dòng đang chọn. |
| So sánh Nghiệm thu (`web-compare`) | Web-7 | Trước và Sau cạnh nhau; Trả lại… và Duyệt ở chân màn; Duyệt chỉ chạy khi chính nút Duyệt được kích hoạt. |
| Nhãn Cờ chờ xác nhận (`web-hazard-tag`) | Dòng Hàng chờ, Nhóm nguy hại; `web-page-header` | Icon tam giác và chữ `web.hazard.tag`; chỉ đọc, không bấm được; chỉ khi Cờ Chờ xác nhận (nhãn đỏ FR-13). Cờ ở trạng thái khác hiện bằng chữ trạng thái Cờ ở cột hoặc dòng riêng, không nền đỏ `[ASSUMPTION]`. |
| Hộp thoại Web (`web-modal`) | Mọi hộp xác nhận và biểu mẫu ngắn | Hủy đầu hàng, nút chính cuối hàng; nút phá hủy không bao giờ là nút chính; một hộp một lúc. |
| Ô số liệu (`web-stat-card`) | Tổng quan | Con số kèm nhãn và khoảng thời gian. Cả ô là một liên kết mở danh sách đã lọc đúng con số đó, nhãn đọc đủ nghĩa (`web.sr.stat`). |
| Biểu đồ (`web-chart`) | Tổng quan | Tiêu đề nêu ý chính; nhãn giá trị in trực tiếp; cột có gốc 0; nút "Xem dạng bảng" (`web.btn.chart-table`) đổi biểu đồ thành bảng số liệu `web-table` nhìn thấy được, không chỉ dành cho trình đọc màn hình (`web.sr.chart`); không bắt rê chuột mới thấy số (HIG). Danh sách chỉ số và thư viện chưa chốt (W11). |
| Bản đồ điểm nóng (`web-map`) | Bản đồ; bản đồ nhỏ ở Chi tiết Nhóm và `web-compare` (biến thể nhỏ: một ghim, không bộ lọc) | Maps JavaScript API, khóa riêng của web lấy từ `/config` (AD-21; Story 10.8); giới hạn trong khung phường; bấm điểm mở Nhóm. Dưới bản đồ Web-14 luôn có danh sách điểm nhìn thấy được (`web-list-row`, cùng bộ lọc, mỗi dòng là liên kết mở Nhóm), để bàn phím và trình đọc màn hình làm được mọi việc của bản đồ (`web.sr.map`; sàn AA). Bản đồ nhỏ ở `web-compare` có dòng chữ thay thế bên cạnh (`web.compare.distance`); ở Chi tiết Nhóm, địa chỉ và Khu vực đã có ở chữ. Web không gọi geocode. |
| Đăng nhập (`web-login`) | Web-1; hộp đăng nhập lại | Enter gửi. Ô tên đăng nhập `autocomplete="username"`, ô mật khẩu `autocomplete="current-password"` (ô mật khẩu mới ở Web-2: `new-password`); không chặn dán, để trình quản lý mật khẩu điền được (WCAG 3.3.8). Nút hiện mật khẩu là `button` thật, nhãn đọc "Hiện mật khẩu" / "Ẩn mật khẩu". Lỗi hiện dưới hai ô, một câu cho cả tên sai và mật khẩu sai (Story 1.3); câu gắn `aria-describedby` vào cả hai ô, hai ô có `aria-invalid`, tiêu điểm về ô mật khẩu đã xóa. Quên mật khẩu thì Admin đặt lại (Story 1.5); không có tự khôi phục `[ASSUMPTION]`. |
| Khung điện thoại (`web-mobile-shell`) | Mọi màn dưới 768px; chỉ màn của Cán bộ phường được cam kết dùng trên điện thoại | Sider thành Drawer, mọi khung một cột, `web-action-panel` đứng trước. |
| Dùng lại từ Mini App | Web | `status-chip` (nhãn ở Web — Voice and Tone); `photo-tile` (ô ảnh khi chụp trên điện thoại: mỗi ảnh tải riêng, lỗi một ảnh không chặn ảnh khác); `before-after` (nhãn Trước/Sau trong `web-compare`); `inline-message` (mọi lỗi chặn và thông tin trong màn; biến thể thông tin kèm nút cho khối mời `web.band.invite`); `skeleton` (không hiệu ứng); `text-link`; `timeline` (lịch sử Nhóm; trên Web mỗi mốc có người thao tác và vai trò, hoặc "Hệ thống", "AI"; Story 9.9). |
| Thông báo ngắn (`message` của Ant Design) | Sau mỗi lệnh ghi thành công | Hiện ít nhất 5 giây `[ASSUMPTION]`, dừng đếm khi rê chuột hoặc có tiêu điểm; luôn kèm thay đổi nhìn thấy trong trang. Không tự đọc: câu được đọc qua vùng `role="status"` gốc (Web — Accessibility Floor, Vùng live). Câu mang số liệu chỉ có ở đó (`web.msg.completed`, `web.msg.approved`, `web.msg.hazard-closed`) cũng in thành `inline-message` thông tin ngay dưới `web-page-header`, mất khi rời màn. Hình ở `DESIGN.md`. Không dùng cho lỗi. |

**Chi tiết theo component.**

`web-alert-band`
- Hành vi:
  - Web hỏi `GET /admin/hazard-alerts` (Admin) hoặc `GET /officer/hazard-alerts` (Cán bộ phường) theo chu kỳ lấy từ `/config` (chu kỳ chưa có giá trị, W2), và hỏi ngay sau mỗi lệnh xác nhận, gỡ hay gắn Cờ `[ASSUMPTION]`. Người đăng nhập sau thời điểm gắn Cờ vẫn thấy dải (Story 12.11).
  - Một Cờ: `web.band.one` (nguồn, Loại phản ánh, địa chỉ, thời gian từ lúc gắn Cờ) và liên kết Xem (`web.link.view`) mở thẳng Chi tiết Nhóm. Từ hai Cờ: `web.band.many`; Xem mở Nhóm nguy hại lọc Chờ xác nhận, nơi mỗi Cờ là một dòng với cùng bốn thông tin `[ASSUMPTION]` (Story 12.11 ghi "mỗi Cờ một mục" ngay trong dải; spine gom lại cho dải giữ một dòng).
  - Khối mời `web.band.invite` (Admin, Cán bộ phường) đứng đầu màn đầu khi trình duyệt chưa được hỏi quyền thông báo. Bật thông báo xin quyền của trình duyệt, chỉ khi người dùng bấm (Story 12.22); Để sau ẩn khối tới phiên sau `[ASSUMPTION]`. Đã cho phép: mỗi Cờ mới trong phiên phát một thông báo trình duyệt và một âm báo (dưới 3 giây, không lặp; tắt riêng được bằng công tắc `web.profile.sound` ở Hồ sơ); bấm thông báo mở Nhóm; Cờ đã báo không phát lại. Quyền bị từ chối: không báo lỗi, dải vẫn hiện; Hồ sơ hiện `web.notify.blocked`.
- Trạng thái: không có Cờ thì không có dải, bố cục không chừa chỗ trống. Có Cờ: dải đứng trên cùng mọi trang, trên Sider và thanh đầu trang, đẩy nội dung xuống, không che (hình ở `DESIGN.md`). Dưới 768px dải chỉ in phần đầu của câu ("Cảnh báo đỏ · 1 Nhóm có dấu hiệu chất thải nguy hại, chờ xác nhận") và Xem; nguồn, địa chỉ, thời gian ở trang đích `[ASSUMPTION]`. Mục của một Cờ chỉ mất khi Cờ rời Chờ xác nhận, ở lần hỏi kế tiếp; không tắt bằng "đã đọc" (FR-51). Hỏi lỗi: giữ dải của lần hỏi trước; lỗi ba chu kỳ liền thì thêm dòng `web.band.stale` vào dải; khi chưa có Cờ, dòng đó là `inline-message` đầu vùng chính, không dùng nền đỏ `[ASSUMPTION]`.
- Đọc: dải là `region` có nhãn `web.sr.band`. Chỉ khi xuất hiện một Cờ chưa thấy trong phiên, câu của Cờ đó được đọc một lần qua vùng `role="alert"` gốc (gắn sẵn ngoài router, Web — Accessibility Floor); tập id Cờ đã đọc lưu trong `sessionStorage`, nên chuyển trang, tải lại trang hay lần hỏi lặp lại không đọc lại. Dải không tự mang `role="alert"`, vì dải gắn lại theo route sẽ bị đọc lại. Liên kết Xem có nhãn đọc nêu đích (`web.sr.band-link`).
- Ràng buộc: tự dựng, không dùng `Alert` của Ant Design vì cần nền đặc; màu và cỡ ở `DESIGN.md` (`web-alert-band`). Đây là mảng màu đặc duy nhất của Web (memlog 23/11). Lãnh đạo không có dải, web không gọi hai route trên (Story 12.11; W14). Không kênh SMS, Zalo, email (`ARCHITECTURE-SPINE.md` Deferred; PRD §14 câu 26).

`web-split-view`
- Hành vi: trái là `web-list-row` các Nhóm; phải là Chi tiết Nhóm đang chọn, cùng nội dung Web-6, ở bố cục một cột vì khung phải hẹp hơn ngưỡng hai cột (`web-action-panel` trên, hiện trường dưới; `DESIGN.md` § Layout & Spacing, Web). Mở Hàng chờ thì dòng đầu được chọn. ↑/↓ chỉ di chuyển tiêu điểm giữa các dòng; bấm một dòng, hoặc Enter hay Space trên dòng có tiêu điểm, mới chọn Nhóm và tải khung phải (kích hoạt thủ công). Vì vậy lướt bằng phím không tải ảnh gốc, không ngắt trình đọc màn hình, và lượt xem SM-1 vẫn chỉ ghi khi một Phản ánh thật sự được mở (Web — Interaction Primitives; định nghĩa SM-1 không đổi). Tab đi từ danh sách sang khung phải. Dòng đang chọn giữ nền `{colors.surface-selected}` và vạch trái cả khi tiêu điểm ở khung phải (HIG split view). Thao tác làm Nhóm rời Hàng chờ (Tiếp nhận và chuyển, xác nhận Cờ, Đóng Ngoài thẩm quyền, từ chối Phản ánh cuối cùng của Nhóm, gộp đi) thì dòng rời danh sách và Nhóm ngay dưới được chọn, hết dòng dưới thì lấy dòng trên (memlog 23/11). Danh sách rộng cố định, không kéo vạch chia (memlog 23/11 `(override)`). Id Nhóm đang chọn nằm trong query của URL; đổi Nhóm không đưa tiêu điểm lên `h1`. Danh sách tải lại khi mở trang, sau mỗi lệnh và khi tab được chọn lại; không tự chèn dòng mới khi đang xem `[ASSUMPTION]`.
- Trạng thái: rỗng thì `web.empty.queue`, khung phải trống. Nhóm đang chọn vừa bị Admin khác xử lý: `inline-message` `web.err.invalid-state` ở khung phải, danh sách tải lại. Lọc không có kết quả: `web.empty.filter` + Bỏ lọc; Nhóm có Cờ Chờ xác nhận vẫn đứng đầu bất kể bộ lọc (FR-13).
- Đọc: danh sách là `listbox` có nhãn `web.sr.split-list`, mỗi dòng là `option` có `aria-selected`; tiêu điểm đi theo dòng (`tabindex` lưu động), dòng đang chọn và dòng có tiêu điểm có thể khác nhau. Khung phải là `region` có nhãn bằng tiêu đề Nhóm; tiêu đề Nhóm là `h2`. Ảnh nhỏ trong dòng `alt=""`. Nhóm rời danh sách thì vùng `role="status"` gốc đọc một câu `web.sr.queue-left` (đã gồm câu thành công của lệnh), tiêu điểm về dòng mới được chọn.
- Ràng buộc: hai khung cố định bằng CSS grid, không dùng `Splitter` của Ant Design. Dưới 1200px (mọi vai trò xem Hàng chờ): không chia đôi; Hàng chờ là danh sách `web-list-row`, bấm dòng mở Chi tiết Nhóm (Web-6) như Cần xử lý → Chi tiết; liên kết quay lại về Hàng chờ và giữ dòng đang chọn (id trong URL). Thao tác làm Nhóm rời Hàng chờ thì web về Hàng chờ, Nhóm kế được chọn `[ASSUMPTION]`.

`web-table`
- Hành vi: bấm dòng mở Chi tiết Nhóm; ô đầu dòng là liên kết thật để mở tab mới và để bàn phím tới được `[ASSUMPTION]`. Bấm tiêu đề cột (hoặc Enter khi tiêu đề có tiêu điểm) để sắp, bấm lại đảo chiều, không có trạng thái bỏ sắp (`sortDirections: ['ascend', 'descend']`); cột không sắp được không có điều khiển sắp. Độ rộng cột cố định, không kéo mép (memlog 23/11 `(override)`). Phân trang bằng `page`, `pageSize` (`ARCHITECTURE-SPINE.md` Conventions Route), mặc định 20 dòng `[ASSUMPTION]`; trang, cột sắp và bộ lọc nằm trong query của URL, đổi chúng không đưa tiêu điểm lên `h1`. Không cuộn vô hạn. Nền dòng xen kẽ, cỡ dòng và nút trong dòng: `DESIGN.md` (`web-table`).
- Trạng thái: đang tải lần đầu thì `skeleton` theo số cột; đổi trang, sắp, lọc thì giữ dòng cũ và đặt `aria-busy` tới khi có dữ liệu mới. Rỗng: câu rỗng của màn; lọc rỗng: `web.empty.filter` + Bỏ lọc. Lỗi: `inline-message` `err.list` + Thử lại thay thân bảng, giữ tiêu đề cột.
- Đọc: phần tử `table` thật, `th` có `scope="col"`, ô đầu mỗi dòng là `th scope="row"`; bảng có tên bằng tiêu đề trang. Cột đang sắp có `aria-sort`; nút sắp có nhãn đọc `web.sr.sort`. Sau khi đổi trang, sắp hay lọc, tiêu điểm ở lại điều khiển vừa dùng và vùng `role="status"` đọc `web.sr.table-result`. Phân trang nằm trong `nav` có nhãn `web.sr.pagination`, trang hiện tại có `aria-current="page"`. Nhãn "quá hạn", "quá hạn đọc" là chữ trong ô.
- Ràng buộc: Ant Design `Table`; dòng xen kẽ làm bằng `rowClassName` vì v6 không có token cho việc này (`.working/antd6-notes.md`). 768–1199px: bảng giữ dạng bảng, ẩn cột phụ `[ASSUMPTION]`. Dưới 768px bảng thành `web-list-row` ở mọi vai trò (Web — Responsive & Platform). Bảng Quản trị luôn giữ dạng bảng; rộng hơn khung thì cuộn ngang bên trong khung bảng (WCAG 1.4.10 cho phép với bảng dữ liệu), trang không cuộn ngang.

`web-filter-chips`
- Hành vi: mỗi chip một điều kiện kèm số, ví dụ "Chưa đọc 2". Bấm để bật hoặc tắt; nhiều chip cùng bật là điều kiện "và" `[ASSUMPTION]`. Số trên chip là số dòng khớp chip đó cùng các bộ lọc khác đang chọn `[ASSUMPTION]`. Chip số 0 vẫn bấm được. Bộ chip: Nhiệm vụ của Lãnh đạo có chưa đọc, chưa xử lý, quá hạn (memlog 23/11); Nhiệm vụ của Cán bộ phường có thêm sắp quá hạn (FR-22); Nhóm nguy hại có Chờ xác nhận, Đã xác nhận `[ASSUMPTION]`.
- Trạng thái: chip đang bật có dấu tích đứng trước chữ, ngoài nền và viền `{colors.accent}`, để trạng thái bật không chỉ dựa vào màu.
- Đọc: chip dựng bằng `Tag.CheckableTag`, tức `role="checkbox"` có `aria-checked`, bật tắt bằng Space (không dùng `Segmented`). Nhãn đọc bắt đầu bằng đúng chữ nhìn thấy, rồi mới tới phần giải thích (`web.sr.chip`), để điều khiển bằng giọng nói gọi được bằng chữ trên chip.
- Ràng buộc: cao `{spacing.web-control-height-sm}` trên máy tính, hai chip cách nhau ít nhất `{spacing.2}` (WCAG 2.5.8); dưới 768px chip cao `{spacing.web-control-height}` `[ASSUMPTION]`.

`web-routing-table`
- Hành vi (giao một lần; memlog 23/11):
  - Mỗi Đơn vị của Gợi ý phân luồng hiện hành là một dòng, chọn sẵn. Cột theo thứ tự (cùng `DESIGN.md`): ô chọn dòng, radio chủ trì (dòng không chọn radio là phối hợp), tên Đơn vị và vai trò, lý do gợi ý (`web.routing.reason`), ô Người nhận hoặc Nhóm xử lý, ô Hạn chót (FR-58; Story 12.6).
  - Đúng một Đơn vị chủ trì: đổi chủ trì bằng radio ở dòng khác. Dòng phối hợp ngoài hệ thống không có radio chủ trì (chữ `web.ext.label` ở chỗ đó) và không có ô người; "đã báo" ghi sau khi giao (FR-59; Story 12.4).
  - Mỗi Đơn vị tối đa một Nhiệm vụ đang mở trong Nhóm: Đơn vị đã có thì dòng ghi "đã giao" (`web.routing.roles`) và không chọn được (FR-23; Story 6.1, 12.6).
  - Ô Người nhận: Cán bộ phòng ban không bị khóa của Đơn vị, mỗi người kèm số Nhiệm vụ đang mở trên toàn phường (Story 6.2); không chọn sẵn ai `[ASSUMPTION]`. Đổi sang Nhóm xử lý: chọn từ hai người cùng Đơn vị và đúng một Trưởng nhóm, là Người nhận (FR-24, thuộc danh sách cắt được).
  - Ô Hạn chót điền sẵn 10 ngày làm việc kể từ lúc giao, hoặc 1 ngày làm việc khi Mức cuối là Cao, lấy từ `assignment-options` (setting; Story 6.2); sửa được sang thời điểm khác ở tương lai. Từ 768px là `DatePicker` có giờ, gõ được theo mẫu nhìn thấy "DD/MM/YYYY HH:mm"; dưới 768px là `<input type="datetime-local">` gốc (bộ chọn của hệ điều hành, không tràn khung 320px).
  - Thêm Đơn vị… mở danh sách Đơn vị không bị ẩn, chưa có trong bảng. Bỏ một dòng bằng ô chọn dòng; dòng bỏ chọn vẫn ở bảng, chọn lại được. Mọi thay đổi chỉ nằm trên màn, không sửa Gợi ý (Story 12.6).
  - Nút chính "Giao N Nhiệm vụ" (`web.btn.assign-n`), N là số dòng đang chọn và chưa "đã giao". Bấm thì web gọi một lệnh giao cho mỗi dòng (Story 12.6); không hỏi lại, vì giao sai sửa được bằng thu hồi `[ASSUMPTION]`.
- Trạng thái:
  - Nút khóa (`aria-disabled`) kèm dòng lý do, theo thứ tự ưu tiên: chưa có Mức cuối thì `web.lock.final-priority`; Nhóm nguy hại thì `web.lock.hazard` trên mọi dòng trong hệ thống, còn dòng phối hợp ngoài hệ thống vẫn giao được (FR-53 "không giao Nhiệm vụ nội bộ"; Story 12.14 "Cần chốt" 1; W15); không dòng nào được chọn thì `web.lock.no-unit`.
  - Bấm giao khi có dòng đang chọn thiếu thông tin: web không gọi lệnh nào, kể cả cho dòng đủ thông tin. Ô lỗi có `aria-invalid` và câu lỗi ngay dưới ô, gắn `aria-describedby`: thiếu Người nhận `web.err.need-assignee`, thiếu Hạn chót `web.err.need-deadline`, Hạn chót đã qua `web.err.deadline-past`. `inline-message` `web.err.form-summary` ngay trên nút đếm số ô cần sửa. Tiêu điểm tới ô lỗi đầu tiên.
  - Đang giao: nút `btn.sending`, bảng khóa. Giao hết: `message` `web.msg.assigned`; các dòng thành "đã giao"; Nhiệm vụ mới hiện ở danh sách Nhiệm vụ. Lỗi một phần: dòng đã giao thành "đã giao", dòng lỗi giữ dữ liệu và hiện `message` của backend tại dòng, `inline-message` `web.err.partial-assign` trên nút; bấm lại chỉ giao các dòng lỗi.
  - Gợi ý được tính lại (ví dụ Admin gộp thêm Phản ánh): lần mở sau hiện Gợi ý mới; Nhiệm vụ đã giao không tự đổi (Story 12.6).
  - Lãnh đạo: thấy Đơn vị, vai trò, lý do; không ô chọn, không nút (Story 12.6).
- Đọc: bảng có tiêu đề cột; mỗi ô điều khiển có tên đọc ghép tên Đơn vị và cột (`web.sr.routing-cell`), để Tab qua ba dòng không nghe ba lần cùng một câu. Radio chủ trì là `input type="radio"` gốc, mọi dòng cùng một `name`, nên trình duyệt tự cho ↑/↓ giữa chúng; không đặt `radiogroup` (không bọc được các `td` mà không phá ngữ nghĩa bảng). Dòng "đã giao" đọc "đã giao, không chọn được". Kết quả giao đọc qua `role="status"`.
- Ràng buộc: Ant Design `Table` với `Checkbox`, `Radio`, `Select`, `DatePicker`. Dưới 768px mỗi Đơn vị là một khối xếp dọc (ô chọn, tên và vai trò, radio chủ trì, lý do, Người nhận, Hạn chót), ô chọn và radio có vùng bấm `{spacing.tap-min}`, nút giao rộng hết khung ở cuối. Lệch Story 12.6 ("web mở bước giao Nhiệm vụ lần lượt cho từng đơn vị"): spine gom mọi bước vào một bảng, một nút (memlog 23/11).

`web-compare`
- Hành vi:
  - Route riêng, toàn màn, mở từ Nghiệm thu… trên dòng Nhiệm vụ Chờ nghiệm thu hoặc từ khối Minh chứng chờ nghiệm thu ở Cần xử lý `[ASSUMPTION]`. Quay lại trình duyệt về Chi tiết Nhóm.
  - Đầu màn: `web-page-header` với Loại phản ánh, Đơn vị, vai trò, Người nhận, Hạn chót, lần nộp thứ mấy.
  - Hai cột bằng nhau. Trước: ảnh của mọi Phản ánh đang thuộc Nhóm, trừ ảnh bị loại, và ảnh Kết thúc xử lý nguy hại khi có (Story 12.19). Sau: ảnh của lần nộp Minh chứng gần nhất, kèm thời điểm chụp và vị trí chụp trên bản đồ nhỏ (FR-30; Story 8.3); cạnh bản đồ có dòng chữ `web.compare.distance` (khoảng cách tính ở client từ hai tọa độ đã có), để người không xem được bản đồ vẫn kiểm được chỗ chụp. Mỗi cột một ảnh lớn vừa khung, nút ảnh trước và ảnh tiếp theo, bộ đếm "1/3" ở dải dưới ảnh (hình ở `DESIGN.md`); hai cột lật độc lập.
  - Dưới hai cột: "Các lần nộp trước (N)" gập mở, mỗi lần có ảnh, quyết định và lý do trả lại (Story 8.3); ô Kiểm tra hiện trường tùy chọn: ghi chú và ảnh, chụp được trên điện thoại (Story 8.7).
  - Chân màn cố định: Trả lại… (nút phụ, mở `web-modal` `web.modal.return`) và Duyệt (nút chính, cuối hàng). Không có phím Enter cấp màn: Duyệt chỉ chạy khi chính nút Duyệt được bấm hoặc kích hoạt bằng Enter, Space lúc nút có tiêu điểm; Enter trên "Ảnh tiếp theo", "Các lần nộp trước (N)" hay "Trả lại…" chỉ làm việc của nút đó (WCAG 3.3.4). Khi Nhiệm vụ này là Nhiệm vụ đang mở cuối cùng của Nhóm, dòng hệ quả `web.compare.consequence` đứng ngay trên Duyệt, để màn so sánh là bước xem lại trước một lệnh không hoàn tác được. Kiểm tra hiện trường đã nhập đi cùng quyết định (Story 8.7).
  - Duyệt xong: về Chi tiết Nhóm; Nhóm sang Đã xử lý xong thì `web.msg.completed`, chưa thì `web.msg.approved`, mỗi câu vừa là `message` vừa là `inline-message` dưới `web-page-header` (Phản hồi sau thao tác). Trả lại xong: về Chi tiết Nhóm, `message` `web.msg.returned`.
- Trạng thái: Nhiệm vụ đã rời Chờ nghiệm thu (đã được quyết định ở tab khác, hoặc sang Tạm dừng vì Cờ): `inline-message` `web.err.invalid-state` trên chân màn, màn tải lại, ô Kiểm tra hiện trường giữ chữ đã gõ (Story 8.7). Tạm dừng: chân màn không có nút, thay bằng `web.hazard.onhold`. Ảnh tải lỗi: ô ảnh `err.detail-photo` + Thử lại.
- Đọc: mỗi cột là `region` có nhãn "Trước xử lý" hoặc "Sau xử lý"; ảnh có `alt` theo `web.sr.compare`; ←/→ đổi ảnh của cột đang có tiêu điểm; nhãn Trước/Sau in trên ảnh đặt `aria-hidden` như `before-after`. Dòng hệ quả gắn với Duyệt bằng `aria-describedby`.
- Ràng buộc: dưới 768px Trước nằm trên Sau, mỗi cột rộng hết khung; chân màn hai nút rộng hết khung xếp dọc, Duyệt ở dưới cùng; không cuộn ngang (Story 8.3, 8.7). Khung nhìn thấp dưới 500px thì chân màn thôi dính, nằm cuối nội dung `[ASSUMPTION]`. Esc về Chi tiết Nhóm; còn chữ chưa lưu ở Kiểm tra hiện trường thì hỏi bằng `web.modal.discard` `[ASSUMPTION]`.

`web-modal`
- Hành vi: mở từ nút có "…". Một hàng nút ở chân, tối đa ba nút: Hủy (`web.btn.cancel`) đầu hàng, nút chính cuối hàng (HIG). Hộp là một `<form>`: Enter gửi hộp chỉ khi tiêu điểm ở ô nhập một dòng hoặc ở chính nút chính (hành vi gốc của `<form>`); Enter khi tiêu điểm ở nút khác chỉ kích hoạt nút đó, Enter trong ô nhiều dòng xuống dòng. Với việc phá hủy (Từ chối Phản ánh, Đóng Ngoài thẩm quyền, Thu hồi) `[ASSUMPTION]`, nút hành động cuối hàng là nút phụ chữ `{colors.status-rejected}`, **không** là nút chính, không phải nút gửi mặc định của `<form>`, nên Enter trong ô không gửi; Hủy cũng không là nút mặc định (memlog 23/11; HIG). Esc và nút đóng ở góc tương đương Hủy. Bấm lớp phủ không đóng hộp có ô nhập `[ASSUMPTION]`.
  - Hộp chọn Cán bộ phường (Tiếp nhận và chuyển…, Xác nhận Cờ… của Admin, Chuyển lại quyền phụ trách…): mọi Cán bộ phường không bị khóa, mỗi người kèm số Nhóm đang mở (Received, In Progress) mình phụ trách; không chọn sẵn, không gợi ý người (FR-16; Story 4.3; tiêu chí chọn: W4). Gợi ý phân luồng của Nhóm hiện bên dưới để tham khảo (FR-18; Story 12.3). Nút chính luôn bấm được; bấm khi chưa chọn ai thì không gọi lệnh, hiện `web.err.need-officer` dưới danh sách và đưa tiêu điểm vào danh sách.
- Trạng thái: đang gửi thì nút chính `btn.sending`, mọi nút khóa, Esc không đóng. Lỗi theo trường hiện dưới ô theo quy tắc Lỗi biểu mẫu (Web — Accessibility Floor); lỗi khác là `inline-message` trong hộp, hộp không đóng, dữ liệu giữ nguyên. 409: `web.err.invalid-state` trong hộp, nút chính đổi thành Đóng, trang bên dưới tải lại `[ASSUMPTION]`.
- Đọc: `role="dialog"`, `aria-modal="true"`, tên là tiêu đề hộp. Mở thì tiêu điểm vào ô nhập đầu tiên, không có ô thì vào tiêu đề; tiêu điểm không ra khỏi hộp. Đóng thì tiêu điểm về nút đã mở hộp; nút đó không còn (Nhóm vừa rời Hàng chờ) thì về dòng đang chọn `[ASSUMPTION]`.
- Ràng buộc: Ant Design `Modal`, không bóng, lớp phủ như `modal` của Mini App. Dưới 768px hộp rộng hết khung trừ lề, hàng nút xếp dọc rộng hết hộp, nút chính dưới cùng `[ASSUMPTION]`.

`web-notification-popover`
- Hành vi: bấm chuông mở Popover với khoảng 10 thông báo gần nhất, mới nhất trước; dòng chưa đọc có chấm `{colors.accent}` và chữ đậm (memlog 23/11). Bấm một dòng: web đánh dấu đã đọc rồi mở Nhóm hoặc Nhiệm vụ liên quan (Story 9.8). "Xem tất cả" (`web.notif.see-all`) mở Web-12. Huy hiệu trên chuông lấy từ số chưa đọc, làm mới khi mở trang và theo chu kỳ (mặc định 60 giây, setting; Story 9.8). Thông báo cũ của Nhóm đã chuyển cho người khác chỉ có câu chung (Story 9.8) và không mở được `[ASSUMPTION]`.
- Trạng thái: đang tải thì `skeleton` ba dòng; rỗng thì `notif.empty`; lỗi thì `err.list` + Thử lại trong Popover.
- Đọc: chuông là nút có `aria-expanded`, nhãn đọc gồm số chưa đọc (`web.sr.bell`). Popover dựng thành `role="dialog"` không chặn (không có `aria-modal`), không dùng `role="tooltip"` mặc định của `Popover`; tiêu điểm tự quản lý (memlog 23/11 `(override)`): mở thì tiêu điểm vào dòng đầu; ↑/↓ đi giữa các dòng; Enter mở dòng có tiêu điểm; Tab từ dòng cuối tới "Xem tất cả"; Esc đóng và trả tiêu điểm về chuông; bấm ra ngoài thì đóng, tiêu điểm không bị kéo về. Số chưa đọc đổi theo chu kỳ không được đọc tự động.
- Ràng buộc: chỉ Cán bộ phường; Admin và Lãnh đạo không có chuông (Story 9.8). Dưới 768px bấm chuông mở thẳng trang Thông báo `[ASSUMPTION]`.

`web-action-panel`
- Hành vi:
  - Cột phải "Việc cần làm" của Chi tiết Nhóm (với Lãnh đạo tên "Theo dõi"), dính khi cuộn ở bố cục hai cột. Trên cùng là các bước đánh số theo trạng thái Nhóm và vai trò (Web — State Patterns, Chi tiết Nhóm theo trạng thái); bước không áp dụng thì không hiện. Mỗi bước có số, tên (`web.panel.steps`), trạng thái (xong, đang làm, khóa kèm lý do) và nội dung.
  - Bước xong thu thành một dòng kết quả, ví dụ "Mức cuối: Cao · 08:40". Bước đang làm mở sẵn. Cả khung chỉ có một nút chính, là việc kế tiếp của bước đang làm `[ASSUMPTION]`.
  - Biểu mẫu có chụp ảnh (Xác minh hiện trường, gỡ Cờ, Kết thúc xử lý nguy hại) nằm ngay trong bước, không mở hộp, để dùng được trên điện thoại `[ASSUMPTION]`. Kết luận, ghi chú và ảnh đã tải của các bước này lưu nháp theo Nhóm (Web — Interaction Primitives, Chụp ảnh trên điện thoại).
  - Bước Kết thúc xử lý nguy hại không chọn sẵn kết luận. Nhãn nút ghi mang kết luận đang chọn (`web.btn.hazard-close`), dòng hệ quả `web.hazard.consequence` đứng ngay trên nút và đổi theo kết luận; đây là bước xem lại của một lệnh không hoàn tác được, không thêm hộp xác nhận `[ASSUMPTION]`.
  - Dưới các bước là danh sách Nhiệm vụ: mỗi Nhiệm vụ một dòng với Đơn vị, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Hạn chót, Mốc đã đọc và Mốc đã xử lý kèm thời điểm; Nhiệm vụ ngoài hệ thống hiện thời điểm "đã báo" và "đã ghi kết quả" ở cùng chỗ (`web.ext.notified`) (FR-22, FR-62; Story 12.4). Nút trên từng dòng theo bảng bên dưới. Cuối khung: Mốc đã trả lời công dân của Nhóm.
- Trạng thái: nút khóa luôn có dòng lý do ngay dưới, nguyên văn khi nguồn có câu: `web.lock.hazard` (FR-53), `web.lock.final-priority` (Story 6.1), `web.lock.accept-first` (Story 6.3), `web.lock.merge-pending` (Story 12.15, 12.17), `web.lock.hazard-pending` (Story 12.14), `web.lock.open-tasks` (Story 12.8), `web.lock.locating` (đang chờ vị trí của ảnh). Nút khóa dùng `aria-disabled="true"`, không dùng `disabled` gốc: nút vẫn ở thứ tự Tab, lý do được đọc; bấm khi khóa thì không gọi lệnh, đọc lý do qua `role="alert"` và đưa tiêu điểm tới phần còn thiếu khi có. Lệnh thành công thì khung tải lại và bước kế mở. 409: `inline-message` `web.err.invalid-state` ở đầu khung; khung và cột hiện trường tải lại.
- Đọc: khung là `region` có nhãn `web.sr.action-panel`; tiêu đề khung là `h2`; mỗi bước là một nhóm có tiêu đề `h3` ("Bước 2. Mức cuối"); lý do khóa gắn với nút bằng `aria-describedby`. Sau lệnh, vùng `role="status"` đọc câu thành công và tiêu điểm tới tiêu đề bước kế `[ASSUMPTION]`.
- Ràng buộc: hình ở `DESIGN.md` (`web-action-panel`). Bố cục theo bề rộng khung chứa, không theo khung nhìn: khung chứa từ `{components.web-action-panel.twoColumnMinContainer}` thì hai cột, khung bên phải và dính khi cuộn; hẹp hơn (khung phải của Hàng chờ, 768–1199px, dưới 768px) thì một cột, khung đứng trên cột hiện trường, rộng hết khung, không dính `[ASSUMPTION]`. Lãnh đạo: khung tên "Theo dõi", chỉ có danh sách Nhiệm vụ, ba mốc, Mốc đã trả lời công dân và Gợi ý phân luồng dạng đọc; không bước, không nút (memlog 23/11).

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

`web-mobile-shell`
- Hành vi: dưới 768px, ở mọi màn của mọi vai trò, Sider thành `Drawer` trượt từ trái, mở bằng nút menu đầu thanh đầu trang (`web.sr.menu-open`); chọn một mục thì Drawer đóng. Thanh đầu trang còn nút menu, tiêu đề và chuông (Cán bộ phường). Hàng chờ là danh sách mở Chi tiết Nhóm (`web-split-view`, Ràng buộc). Mọi khung về một cột: Chi tiết Nhóm có `web-action-panel` trước, hiện trường sau; bảng thành `web-list-row` (dòng chính là Loại phản ánh hoặc Đơn vị, dòng phụ là các cột quan trọng nhất, chip trạng thái) `[ASSUMPTION]`, trừ bảng Quản trị (giữ bảng, cuộn ngang trong khung); `web-routing-table` xếp từng Đơn vị; `web-compare` có Trước trên Sau. Dải Cảnh báo đỏ vẫn trên cùng và xuống dòng được.
- Trạng thái: Drawer mở thì có lớp phủ; Esc hoặc bấm lớp phủ đóng Drawer.
- Đọc: Drawer là `dialog` có `aria-modal="true"`; mở thì tiêu điểm vào mục đang chọn, đóng thì về nút menu.
- Ràng buộc: bố cục áp cho mọi vai trò để mọi màn reflow tới 320 CSS px, trang không cuộn ngang (W3, đã chốt); chỉ màn của Cán bộ phường được cam kết dùng trên điện thoại (kiểm trên máy thật, có chụp ảnh), màn của Admin và Lãnh đạo không. Mọi điều khiển cao `{spacing.web-control-height}`, không nhỏ hơn `{spacing.tap-min}`. Chụp ảnh: Web — Interaction Primitives, Chụp ảnh trên điện thoại.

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

### Web

**Quy tắc chung cho mọi màn Web.** Đang tải: `skeleton` theo bố cục thật, không hiệu ứng (bảng giữ tiêu đề cột; Chi tiết Nhóm hai cột). Lỗi tải hoặc mất mạng: `inline-message` + Thử lại (`err.list`) đúng chỗ bị lỗi; phần đã tải vẫn hiện. **Lỗi không bao giờ tự biến mất:** không dùng `message` của Ant Design cho lỗi; khối lỗi chỉ mất khi thử lại thành công hoặc khi rời màn (HIG). Thành công: Web — Interaction Primitives, Phản hồi sau thao tác. Phạm vi dữ liệu theo vai trò: Foundation, tiểu mục Web. Bảng dưới chỉ ghi trạng thái riêng.

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Sắp hết phiên (còn 2 phút) | `inline-message` thông tin `web.session.warn` đầu vùng chính, đọc qua `role="status"`; nút `web.btn.session-continue` gửi một request để giữ phiên rồi khối mất `[ASSUMPTION]` |
| Mọi màn | Hết phiên (401 sau 8 giờ không hoạt động) | `web-modal` `web.modal.session` trên trang đang mở. Đăng nhập xong thì hộp đóng, dữ liệu của trang tải lại, bộ lọc và chữ đang gõ được giữ; tiêu điểm trả về đúng phần tử có tiêu điểm trước khi hết phiên (kể cả khi phần tử đó nằm trong một `web-modal` đang mở); lệnh ghi vừa nhận 401 không tự gửi lại, cán bộ bấm lại `[ASSUMPTION]` (memlog 23/11). Chữ đang gõ trong `web-modal` và trong các bước của `web-action-panel` lưu nháp vào `sessionStorage` theo Nhóm, xóa khi lệnh thành công, nên tab bị tải lại vẫn giữ được `[ASSUMPTION]`. Hộp đăng nhập lại không đổi tiêu đề tab |
| Mọi màn | Phải đổi mật khẩu (`PASSWORD_CHANGE_REQUIRED`) | Chỉ hiện Web-2, không menu (Story 1.3) |
| Mọi màn | 403: vai trò không có quyền (ví dụ Lãnh đạo mở đường dẫn của một lệnh ghi) | Trang `web.err.forbidden` + liên kết về màn đầu |
| Mọi màn | 404: không tồn tại hoặc ngoài phạm vi (ví dụ Nhóm vừa được chuyển lại cho Cán bộ phường khác) | Trang `web.err.not-found` + liên kết về danh sách trước; câu không cho biết mục có tồn tại hay không |
| Mọi màn | 409 `INVALID_STATE`: người khác vừa đổi Nhóm hoặc Nhiệm vụ | `inline-message` `web.err.invalid-state` ở chỗ vừa bấm; màn tải lại trạng thái mới; biểu mẫu giữ chữ đã gõ |
| Mọi màn | Có Cờ Chờ xác nhận trong phạm vi (Admin, Cán bộ phường) | `web-alert-band` trên cùng; chưa bật thông báo trình duyệt thì có khối mời `web.band.invite` ở màn đầu |
| Mọi màn | Lãnh đạo | Không nút thao tác, không ô nhập ngoài bộ lọc; ngoại lệ là Hồ sơ (Web-3: sửa họ tên, đổi mật khẩu của chính mình). Không dải, không chuông (Story 9.11, 12.11) |
| Đăng nhập | Sai tên đăng nhập hoặc mật khẩu | `web.err.login` dưới hai ô, một câu cho cả hai trường hợp (Story 1.3); giữ tên đăng nhập, xóa ô mật khẩu `[ASSUMPTION]`; cách gắn câu và tiêu điểm ở `web-login` |
| Đăng nhập | Sai 5 lần liên tiếp (`LOGIN_LOCKED`) | `web.err.login-locked`; nút Đăng nhập vẫn bấm được; backend trả giờ mở lại thì câu nêu giờ đó |
| Đăng nhập | Tài khoản bị khóa (`ACCOUNT_LOCKED`) | `web.err.account-locked` |
| Đăng nhập | Tài khoản Cán bộ phòng ban (`WRONG_PLATFORM`) | `web.err.wrong-platform` |
| Đăng nhập | Đang gửi | Nút `btn.sending`, khóa |
| Đổi mật khẩu lần đầu | Sai mật khẩu hiện tại hoặc mật khẩu mới chưa đạt | Lỗi theo trường dưới ô (Story 1.3): mật khẩu hiện tại sai là câu của backend; mật khẩu mới chưa đạt `web.err.password-rule`; nhập lại không khớp `web.err.password-mismatch`. Quy tắc hiện sẵn dưới ô mật khẩu mới, chữ `{colors.ink-secondary}`, gắn `aria-describedby`: tối thiểu 8 ký tự, khác mật khẩu hiện tại (Story 1.3 đang hiểu, "Cần chốt") |
| Hồ sơ | Lưu họ tên lỗi | Lỗi theo trường dưới ô (câu của backend) hoặc `inline-message` + Thử lại; ô giữ chữ đã gõ |
| Hồ sơ | Trình duyệt đã chặn thông báo của WRMS | `inline-message` thông tin `web.notify.blocked` thay nút Bật thông báo; công tắc âm báo vẫn dùng được |
| Hàng chờ | Rỗng | `web.empty.queue`; khung phải trống |
| Hàng chờ | Nhóm có Cờ Chờ xác nhận | Đứng đầu danh sách bất kể sắp và lọc, với `web-hazard-tag` (FR-13) |
| Hàng chờ | AI chưa xong hoặc lỗi | Nhãn "đang phân tích" hoặc "chưa phân tích" (`web.label.ai`); Mức gợi ý trống, Nhóm xếp như Trung bình (FR-13); mọi thao tác vẫn làm được (FR-12) |
| Hàng chờ | Có Đề xuất gom chờ duyệt | Nhãn "đề xuất gom"; Tiếp nhận và chuyển… khóa tới khi Admin xác nhận hoặc bác, lý do `web.lock.merge-pending-receive` (Story 4.9 đang hiểu; W9) |
| Hàng chờ | Có Ảnh bị gắn cờ | Dòng ghi `web.label.flagged`. Mọi ảnh của Nhóm bị loại: Tiếp nhận và chuyển… khóa, lý do `web.lock.all-photos-removed` (FR-15) |
| Tất cả Nhóm, Nhóm của tôi, Nhóm nguy hại | Rỗng; lọc rỗng | `web.empty.groups`, `web.empty.hazard`; lọc rỗng `web.empty.filter` + Bỏ lọc |
| Chi tiết Nhóm | Một ảnh không tải được | Ô ảnh đó `err.detail-photo` + Thử lại; Thử lại xin URL ảnh mới, vì URL ký có hạn ngắn (NFR-5; AD-14) `[ASSUMPTION]` |
| Chi tiết Nhóm | Nhóm đã bị gộp đi (`GROUP_MERGED`) | `inline-message` `web.err.merged` + liên kết tới Nhóm đích `[ASSUMPTION]` |
| Chi tiết Nhóm | Chưa có Mức gợi ý ("chưa phân tích") | Ô Mức cuối không điền sẵn; chữ "chưa phân tích" ở chỗ Mức gợi ý |
| Chi tiết Nhóm | Yêu cầu bổ sung đang mở, hoặc đã có trả lời | Dưới Phản ánh liên quan: `web.ycbs.open` kèm nội dung đã hỏi. Có trả lời: chữ, ảnh và thời điểm Người gửi trả lời thay dòng đó (FR-21, FR-34) |
| Chi tiết Nhóm | Lãnh đạo xem Phản ánh bị từ chối | Loại phản ánh, Khu vực, lý do, thời điểm; không mô tả, ảnh, tọa độ (Story 9.11) |
| Chi tiết Nhóm | Mọi Cờ: trạng thái, nguồn, ảnh có nhãn | Bảng Chi tiết Nhóm theo trạng thái bên dưới |
| Nghiệm thu | Nhiệm vụ đã rời Chờ nghiệm thu; Tạm dừng | Theo `web-compare`, Trạng thái |
| Cần xử lý | Một khối rỗng | Khối thu thành một dòng `web.empty.block` `[ASSUMPTION]`; cả ba khối rỗng: `web.empty.todo` |
| Cần xử lý | Mục của khối "Chờ xét và quá hạn" đã đánh dấu đọc | Vẫn ở khối tới khi lý do được xét, Nhiệm vụ hết quá hạn (Hạn chót mới, Minh chứng nộp, thu hồi, Tạm dừng) hoặc có kết quả ngoài hệ thống; không tự ẩn (FR-34; Story 9.8) |
| Cần xử lý | Nhóm vừa được chuyển lại cho người khác | Mọi mục của Nhóm đó rời trang của người cũ, sang trang của người mới (AD-10 quy tắc 7) |
| Nhiệm vụ | Quá hạn, quá hạn đọc, sắp quá hạn | Chữ "quá hạn" cạnh Hạn chót, "quá hạn đọc" cạnh Mốc đã đọc, kèm icon. Chờ nghiệm thu và Tạm dừng không tính quá hạn (PRD §4; FR-40). "quá hạn đọc" theo Hạn đọc 4 giờ (W6) |
| Nhiệm vụ | Nhiệm vụ ngoài hệ thống | Ô Mốc đã đọc và Mốc đã xử lý hiện `web.ext.notified`; không bao giờ hiện "chưa đọc" (FR-62; Story 9.10) |
| Nhiệm vụ | Rỗng; lọc rỗng | `web.empty.tasks`; `web.empty.filter` + Bỏ lọc |
| Thông báo | Rỗng | `notif.empty` |
| Tổng quan | Không có số liệu trong khoảng đã chọn | `web-stat-card` hiện 0; `web-chart` thay bằng `web.empty.chart` `[ASSUMPTION]` |
| Bản đồ | Bản đồ không tải được | `err.map` + Thử lại; danh sách điểm dưới bản đồ vẫn dùng được; màn khác vẫn dùng được (Story 10.8) |
| Bản đồ | Không có điểm nào trong khoảng thời gian và bộ lọc đã chọn | Bản đồ vẫn hiện khung phường; dòng `web.empty.map` thay danh sách điểm, kèm Bỏ lọc |
| Quản trị · Tài khoản | Khóa Cán bộ phường còn phụ trách Nhóm | Hộp xác nhận khóa nêu số Nhóm đang mở và liên kết tới Tất cả Nhóm lọc theo người đó (Story 4.11) |
| Quản trị · Tài khoản | Tên đăng nhập đã có | Lỗi dưới ô tên đăng nhập `web.err.username-taken` (hoặc câu của backend); hộp giữ dữ liệu |
| Quản trị · Tài khoản | Dòng của chính tài khoản đang đăng nhập | Nút Khóa khóa (`aria-disabled`) kèm `web.lock.self` (Story 1.5 đang hiểu, "Cần chốt") |
| Quản trị · Danh mục | Lĩnh vực thí điểm | Nút Ẩn khóa kèm `web.lock.pilot-domain`; chỉ đổi được tên hiển thị (FR-4) |
| Quản trị · Đơn vị xử lý | Ẩn một Đơn vị còn Nhiệm vụ đang mở | Không chặn: Đơn vị rời Gợi ý phân luồng và danh sách giao mới, Nhiệm vụ cũ giữ đúng tên Đơn vị (FR-5); hộp xác nhận nêu số Nhiệm vụ đang mở của Đơn vị `[ASSUMPTION]` |
| Quản trị · Đơn vị xử lý | Đơn vị "trong hệ thống" chưa có Cán bộ phòng ban | Dòng mang nhãn `web.label.unit-no-officer` (FR-5) |
| Quản trị · Quy tắc phân luồng, Cài đặt | Giá trị không hợp lệ khi lưu | Lỗi theo trường (câu của backend) theo quy tắc Lỗi biểu mẫu; giá trị cũ còn hiệu lực tới khi lưu được |
| Quản trị · Dữ liệu ẩn | Rỗng | `web.empty.hidden` |
| Quản trị · Dữ liệu ẩn | Mục sắp tới hạn xóa 90 ngày | Bảng sắp theo số ngày còn lại tăng dần; số ngày là chữ trong ô, không tô màu `[ASSUMPTION]` |
| Quản trị · Xuất số liệu | Đang tạo; lỗi | Nút `btn.sending`; lỗi là `inline-message` + Thử lại |
| Ảnh chụp trên điện thoại | Từ chối vị trí của trình duyệt | `inline-message` `web.err.geo-denied`; nút ghi khóa ở bước bắt buộc ảnh có vị trí (gỡ Cờ, Kết thúc xử lý nguy hại; Story 12.17, 12.19). Có cho gửi khi từ chối vị trí không: W10 |
| Ảnh chụp trên điện thoại | Đang lấy vị trí; vị trí hết giờ (`TIMEOUT`, `POSITION_UNAVAILABLE`) | Đang lấy: nút ghi khóa kèm `web.lock.locating`. Sau khoảng 15 giây không có: `inline-message` `web.err.geo-timeout` + `web.btn.geo-retry` (gọi lại Geolocation) `[ASSUMPTION]` |
| Ảnh chụp trên điện thoại | Trình duyệt chặn máy ảnh, hoặc người dùng hủy máy ảnh | Chặn: `inline-message` `web.err.camera-blocked` (kèm đường đi cài đặt), ở ngay trên nút Chụp ảnh. Hủy: không báo lỗi, bước giữ nguyên. Có cho chọn ảnh từ thư viện khi máy ảnh bị chặn không: W10 (hai bước đòi ảnh chụp trực tiếp) |
| Ảnh chụp trên điện thoại | Một ảnh tải lỗi | Như `photo-tile` của Mini App: hàng lỗi với `err.photo-upload`, Thử lại, Bỏ ảnh |
| Ảnh chụp trên điện thoại | Mất mạng hoặc lỗi khi gửi Kết thúc xử lý nguy hại, gỡ Cờ, Xác minh hiện trường | `inline-message` lỗi + Thử lại ngay trên nút ghi; ảnh đã tải, kết luận và ghi chú giữ nguyên. Nháp của bước (kết luận, ghi chú, `uploadId` đã tải) lưu vào `sessionStorage` trước khi mở máy ảnh; tab bị tải lại thì khôi phục khi `uploadId` còn hạn, hết hạn thì báo chụp lại ảnh đó `[ASSUMPTION]` |

**Chi tiết Nhóm theo trạng thái** (Web). Phần chung: `web-page-header`; cột hiện trường (ảnh, Phản ánh đại diện và các Phản ánh khác, bản đồ nhỏ, `timeline`); danh sách Nhiệm vụ với ba mốc. Bảng ghi `web-action-panel` hiện gì cho từng vai trò; bước không áp dụng thì ẩn.

| Trạng thái Nhóm | Admin | Cán bộ phụ trách | Lãnh đạo |
| --- | --- | --- | --- |
| Chờ tiếp nhận (Submitted) | Các bước theo thứ tự: 1. Cờ nguy hại (khi có). 2. Đề xuất gom: Xác nhận gom, Bác đề xuất. 3. Ảnh bị gắn cờ: mỗi ảnh một lý do, Giữ ảnh, Loại ảnh. 4. Loại phản ánh: gợi ý theo Nhãn ảnh (FR-60; W13), Sửa Loại phản ánh…, Đặt làm Phản ánh đại diện. 5. Tiếp nhận và chuyển… (nút chính), kèm Gợi ý phân luồng để tham khảo. Ngoài các bước: Từ chối Phản ánh… và Tách khỏi Nhóm… trên từng Phản ánh; Gộp vào Nhóm khác…, Gắn Cờ nguy hại…, Đóng Ngoài thẩm quyền… ở cuối khung (Story 4.4–4.10, 12.8, 12.16) | Không thấy: Nhóm chưa có Cán bộ phụ trách (404) | Chỉ xem (W8): Phản ánh, Mức gợi ý, nhãn phân tích; không bước |
| Đã tiếp nhận (Received) | Ảnh bị gắn cờ: Giữ ảnh, Loại ảnh; Tách khỏi Nhóm…, Gộp vào Nhóm khác…, Chuyển lại quyền phụ trách…. Không Mức cuối, không giao, không Nghiệm thu (Story 4.3) | 1. Xác minh hiện trường (tùy chọn; ghi chú, ảnh chụp). 2. Mức cuối: Thấp, Trung bình, Cao; Mức gợi ý và loại rác AI phát hiện đứng cạnh ô chọn (FR-19). 3. Phân luồng và giao (`web-routing-table`, khóa tới khi có Mức cuối). Ngoài các bước: Gửi Yêu cầu bổ sung… trên từng Phản ánh; Sửa Loại phản ánh… (Story 12.7); Gắn Cờ nguy hại…; Đóng Ngoài thẩm quyền… (khi không có Nhiệm vụ đang mở). Đóng Nhóm không cần xử lý: chưa có nút (W5) | Gợi ý phân luồng, Cán bộ phụ trách, Nhiệm vụ (chưa có); không nút |
| Đang xử lý (In Progress) | Như Đã tiếp nhận | Danh sách Nhiệm vụ với nút theo bảng Nút trên dòng Nhiệm vụ (Web — Component Patterns); bước Phân luồng và giao còn để thêm Đơn vị chưa giao; Gửi Yêu cầu bổ sung…, Sửa Loại phản ánh…, Gắn Cờ nguy hại…; Đóng Ngoài thẩm quyền… khóa khi còn Nhiệm vụ đang mở (`web.lock.open-tasks`) | Nhiệm vụ với ba mốc; không nút |
| Đã xử lý xong (Completed) | Không thao tác `[ASSUMPTION]` | Không bước; Nhiệm vụ, Mốc đã trả lời công dân, điểm đánh giá của Người gửi khi có (FR-45) | Như Cán bộ phụ trách; Mốc đã trả lời công dân có thời điểm (edge của UJ-10) |
| Ngoài thẩm quyền (Closed) | Không thao tác; lý do, ghi chú, người đóng, thời điểm | Như Admin | Như Admin |
| Nhóm nguy hại, Cờ Chờ xác nhận | Nhóm ở Submitted: bước 1 Cờ nguy hại có ảnh mang nhãn "nguy hại", "y tế" và độ tin cậy; Xác nhận Cờ… (nút chính, hộp chọn Cán bộ phụ trách), Gỡ Cờ… (lý do, chọn ít nhất một ảnh có sẵn; Story 12.17). Từ chối Phản ánh…, Loại ảnh mang nhãn "nguy hại" hoặc "y tế", Đóng Ngoài thẩm quyền… khóa với `web.lock.hazard-pending` (Story 12.14). Nhóm đã chuyển: không nút Cờ, dòng `web.hazard.owner-acts` | Bước 1 Cờ nguy hại: Xác nhận Cờ… (nút chính), Gỡ Cờ…. Cờ có nguồn Cán bộ phòng ban hoặc gắn tay thì gỡ phải có ảnh mới chụp tại hiện trường; Nhiệm vụ Tạm dừng đã qua Hạn chót thì gỡ phải kèm Hạn chót mới (Story 12.17). Phân luồng và giao khóa với `web.lock.hazard`; Nhiệm vụ đang mở ở Tạm dừng. Hai nút Cờ khóa khi còn Đề xuất gom chờ duyệt (`web.lock.merge-pending`) | Cờ, nguồn Cờ, ảnh có nhãn; không nút |
| Nhóm nguy hại, Cờ Đã xác nhận | Không thao tác Cờ: chỉ Cán bộ phụ trách gỡ Cờ Đã xác nhận (PRD §4.1); Admin chỉ gỡ Cờ Chờ xác nhận trên Nhóm ở Submitted. Route gỡ của Admin trả 403 với Cờ Đã xác nhận (Story 12.18) | Bước 1 Kết thúc xử lý nguy hại: ảnh chụp trực tiếp có thời điểm và vị trí, kết luận "hiện trường sạch" hoặc "còn chất thải thông thường" (không chọn sẵn), ghi chú tùy chọn, nút ghi mang kết luận và dòng hệ quả (Story 12.19). Gỡ Cờ… (lý do, ảnh mới; Story 12.18); Người gửi nhận thông báo đính chính (§ Key Flows, UJ-9). Giao cho Đơn vị trong hệ thống khóa với `web.lock.hazard`; ở Xét lý do từ chối, Không chấp nhận lý do khóa; Đóng Ngoài thẩm quyền… khóa với `web.lock.hazard` (Story 12.14) | Như trên |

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

### Web

**Duyệt Hàng chờ (Admin, `web-split-view`).**

- Mở Hàng chờ thì dòng đầu được chọn: Nhóm có Cờ Chờ xác nhận nếu có, rồi theo Mức gợi ý, rồi thời điểm gửi cũ nhất (FR-13; M-11). Khung phải mở sẵn Phản ánh đại diện, các Phản ánh khác gập lại; mở một Phản ánh thì backend ghi lượt xem để đo SM-1 (FR-38; Story 4.2).
- Làm các bước của `web-action-panel` từ trên xuống. Thao tác làm Nhóm rời Hàng chờ thì Nhóm kế được chọn ngay, không rời trang (memlog 23/11).
- ↑/↓ di chuyển tiêu điểm trong danh sách; Enter hoặc Space mới chọn Nhóm (kích hoạt thủ công, `web-split-view`), nên lượt xem chỉ ghi cho Nhóm được chọn và mở thật.

**Tiếp nhận và chuyển (Admin, một thao tác; FR-16, FR-18; Story 4.3).**

- Nút chính Tiếp nhận và chuyển… ở bước cuối của khung mở `web-modal` `web.modal.receive`: danh sách Cán bộ phường, mỗi người kèm số Nhóm đang mở; không ai được chọn sẵn; Gợi ý phân luồng bên dưới để tham khảo. Nút ghi trong hộp luôn bấm được; bấm khi chưa chọn ai thì hiện `web.err.need-officer` (`web-modal`).
- Bấm Tiếp nhận và chuyển: Nhóm sang Đã tiếp nhận và rời Hàng chờ; huy hiệu Hàng chờ giảm một; `message` `web.msg.received`, đọc chung một câu với `web.sr.queue-left`. Người được chọn có thông báo "có Nhóm mới"; mỗi Người gửi nhận một thông báo Đã tiếp nhận.
- Khóa khi còn Đề xuất gom chờ duyệt (Story 4.9; W9) hoặc khi mọi ảnh của Nhóm bị loại (FR-15).

**Giao Nhiệm vụ một lần (Cán bộ phụ trách, `web-routing-table`; FR-19, FR-23, FR-24, FR-58, FR-59).**

- Thứ tự trong khung: Xác minh hiện trường (tùy chọn) → Mức cuối → Phân luồng và giao. Mức cuối bắt buộc trước khi giao.
- Quy tắc của bảng: mỗi Đơn vị tối đa một Nhiệm vụ đang mở trong Nhóm; đúng một Đơn vị chủ trì; Đơn vị phối hợp ngoài hệ thống không làm chủ trì và không có Người nhận; Hạn chót điền sẵn 10 ngày làm việc, hoặc 1 ngày làm việc khi Mức cuối là Cao (setting; Story 6.2), sửa được. Chi tiết: `web-routing-table`.
- Một nút "Giao N Nhiệm vụ" tạo mọi Nhiệm vụ. Nhóm giữ trạng thái và Người gửi không được báo (Story 6.1); mỗi Người nhận có thông báo "có Nhiệm vụ mới".

**Nghiệm thu (`web-compare`; FR-30; Story 8.3–8.5, 8.7).**

- Mở từ Nghiệm thu… trên dòng Nhiệm vụ Chờ nghiệm thu, hoặc từ khối Minh chứng chờ nghiệm thu ở Cần xử lý.
- So từng cặp: ←/→ hoặc nút lật ảnh của từng cột; hai cột lật độc lập.
- Kiểm tra hiện trường là tùy chọn, ghi cùng quyết định. Duyệt là nút chính, chỉ chạy khi chính nút được kích hoạt (không Enter cấp màn); Nhiệm vụ mở cuối cùng thì có dòng hệ quả `web.compare.consequence` trên nút. Trả lại… mở hộp có ô lý do bắt buộc; lý do tới Người nhận.
- Nhóm sang Đã xử lý xong khi đủ điều kiện (Story 8.6). Hệ thống gửi thông báo kết quả cho mọi Người gửi; `message` nêu số Người gửi đã được báo (`web.msg.completed`).

**Thu hồi, giao lại, đổi Hạn chót (FR-22, FR-25, FR-43; Story 5.5, 6.3, 6.5).**

- Thu hồi… trên dòng Nhiệm vụ Đã giao, Đã nhận hoặc Bị trả lại mở `web.modal.cancel`, ô lý do bắt buộc, nút hành động là nút phá hủy. Xong: dòng sang Đã thu hồi, nút Giao lại… hiện trên dòng và nhận tiêu điểm `[ASSUMPTION]`; Người nhận cũ nhận thông báo kèm lý do; Người gửi không được báo vì trạng thái Nhóm không đổi (UJ-7).
- Giao lại… mở `web.modal.reassign`: cùng Đơn vị, chọn Người nhận (kèm số Nhiệm vụ đang mở), Hạn chót điền sẵn như khi giao. Nhiệm vụ cũ giữ Đã thu hồi cùng lịch sử của nó.
- Đổi Hạn chót… mở `web.modal.deadline`: Hạn chót mới ở tương lai; Người nhận được báo. Nhiệm vụ quá hạn hết quá hạn khi Hạn chót mới ở tương lai.

**Xét lý do từ chối (FR-28; Story 7.7).**

- Xét lý do từ chối… (từ Cần xử lý hoặc từ dòng Nhiệm vụ) mở `web.modal.decline`: Đơn vị, Người nhận, Hạn chót, lý do và thời điểm từ chối.
- Chấp nhận lý do (nút chính `[ASSUMPTION]`): Nhiệm vụ đóng, giữ Người nhận từ chối; hộp đổi nội dung sang bước Giao lại với Đơn vị đó (Story 7.7), không mở hộp thứ hai. Không chấp nhận lý do: Nhiệm vụ về Đã nhận, Người nhận phải làm tiếp. Nhóm nguy hại: Không chấp nhận lý do khóa (Story 12.14).
- Xét xong thì mục rời khối "Chờ xét và quá hạn" của Cần xử lý; Người nhận được báo kết quả.

**Chất thải nguy hại (FR-51 đến FR-53, FR-55; Story 12.11–12.19).**

- Cờ Chờ xác nhận: dải Cảnh báo đỏ bật cho Admin và Cán bộ phụ trách; Nhóm ở Submitted đứng đầu Hàng chờ; giao việc trong hệ thống khóa; Nhiệm vụ đang mở sang Tạm dừng.
- Xác nhận. Admin (Nhóm ở Submitted) chọn Cán bộ phụ trách ngay trong hộp `web.modal.confirm-hazard-admin`; Nhóm được tiếp nhận rồi sang Đang xử lý trong một thao tác. Cán bộ phụ trách (Nhóm đã chuyển) xác nhận trong hộp ngắn `web.modal.confirm-hazard`. Nhiệm vụ Tạm dừng sang Đã thu hồi với lý do "Phát hiện chất thải nguy hại"; Người gửi nhận lời khuyên an toàn. Dải tắt ở lần hỏi kế tiếp, mà web hỏi ngay sau lệnh.
- Gỡ. Ai gỡ được theo PRD §4.1: Cờ Chờ xác nhận do Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách; Cờ Đã xác nhận chỉ do Cán bộ phụ trách. Gỡ Cờ… mở biểu mẫu trong bước Cờ nguy hại: lý do bắt buộc; ảnh có sẵn của Phản ánh (gỡ tại bàn, khi mọi nguồn là AI Module hoặc gộp nhóm) hoặc ảnh mới chụp tại hiện trường (khi có nguồn khác, và luôn với Cờ Đã xác nhận); Hạn chót mới cho Nhiệm vụ Tạm dừng đã qua Hạn chót (Story 12.17, 12.18).
- Phường phối hợp thu gom ngoài hệ thống; WRMS không có bước nào cho việc này (UJ-9).
- Kết thúc xử lý nguy hại (Cán bộ phụ trách, thường trên điện thoại): bước đầu của khung khi Cờ Đã xác nhận. Chụp ít nhất một ảnh, chọn kết luận (không chọn sẵn), ghi chú nếu cần; nút ghi đổi nhãn theo kết luận ("Ghi Kết thúc: hiện trường sạch", `web.btn.hazard-close`), dòng hệ quả `web.hazard.consequence` ngay trên nút. Thiếu ảnh, ảnh chưa có vị trí, chưa chọn kết luận: `web.err.need-photo`, `web.err.photo-no-location`, `web.err.need-conclusion` theo quy tắc Lỗi biểu mẫu. "hiện trường sạch": Nhóm sang Đã xử lý xong khi không còn Nhiệm vụ đang mở. "còn chất thải thông thường": Cờ sang Đã xử lý, giao việc mở lại, Nhóm vẫn Đang xử lý.
- Gắn Cờ nguy hại… mở hộp `web.modal.raise-hazard` có ô lý do; Admin trên Nhóm ở Submitted chọn thêm Cán bộ phụ trách. Nút chỉ hiện khi Nhóm chưa là Nhóm nguy hại (Story 12.16).

**Phối hợp ngoài hệ thống (FR-59; Story 12.4, 12.5).**

- Dòng Công an phường (mặc định ở chế độ phối hợp ngoài hệ thống) trong `web-routing-table`: không Người nhận, không chủ trì, có Hạn chót.
- Sau khi gọi điện, gặp trực tiếp hoặc gửi văn bản: Ghi đã báo… mở `web.modal.ext-notified` với thời điểm báo (điền sẵn thời điểm mở hộp `[ASSUMPTION]`, không ở tương lai), kênh và ghi chú. Nhiệm vụ sang Đã nhận; Nhóm đang Đã tiếp nhận thì sang Đang xử lý.
- Đơn vị báo lại: Ghi kết quả… mở `web.modal.ext-result`, ghi chú bắt buộc, ảnh tùy chọn. Nhiệm vụ sang Đã duyệt.
- Quá Hạn chót mà chưa ghi kết quả: mục vào khối "Chờ xét và quá hạn" của Cần xử lý (Story 12.5).

**Cảnh báo đỏ và thông báo.**

- Dải đến qua hỏi định kỳ (chu kỳ: W2), không có kênh đẩy. Hành vi: `web-alert-band`.
- Thông báo trình duyệt và âm báo chỉ có sau khi người dùng bấm Bật thông báo trong khối mời; web không hỏi quyền lúc mở trang (memlog 23/11; HIG: không cảnh báo lúc khởi động).
- Cán bộ phường: chuông và `web-notification-popover`. Bấm một thông báo thì nó được đánh dấu đã đọc, nhưng mục tương ứng vẫn ở "Cần xử lý" tới khi việc được làm.

**Bàn phím** (HIG; cùng hành vi ở mọi màn Web).

| Phím | Việc |
| --- | --- |
| Tab / Shift+Tab | Theo thứ tự nhìn: dải Cảnh báo đỏ → liên kết bỏ qua → Sider → thanh đầu trang → nội dung → `web-action-panel` |
| Enter | Kích hoạt nút hay liên kết đang có tiêu điểm; mở dòng đang có tiêu điểm; gửi `web-modal` chỉ khi tiêu điểm ở ô nhập một dòng hoặc ở nút chính (`<form>` gốc; không với nút phá hủy, không trong ô nhiều dòng). Không có Enter cấp màn ở đâu, kể cả `web-compare` |
| Esc | Đóng `web-modal`, Popover, Drawer, xem ảnh toàn màn; ở `web-compare` về Chi tiết Nhóm |
| ↑ / ↓ | Di chuyển tiêu điểm giữa các dòng ở `web-split-view` và Popover (không tự chọn); đổi Đơn vị chủ trì giữa các radio gốc cùng `name` |
| ← / → | Lật ảnh ở `web-compare` |
| Space | Bật, tắt chip lọc và ô chọn dòng; chọn Nhóm ở `web-split-view` (như Enter) |

Không đè phím tắt của trình duyệt và hệ điều hành; không có phím tắt một chữ cái ở v1 `[ASSUMPTION]`.

**Phản hồi sau thao tác.**

- Lệnh ghi thành công: `message` của Ant Design ngay dưới dải và thanh đầu trang, hiện ít nhất 5 giây `[ASSUMPTION]` (mặc định của Ant Design là 3 giây), dừng đếm khi rê chuột hoặc có tiêu điểm; câu được đọc một lần qua vùng `role="status"` gốc; **luôn kèm thay đổi nhìn thấy trong trang** (chip đổi, dòng rời danh sách, bước thu thành dòng kết quả), để không ai phải kịp đọc thông báo ngắn. Câu mang số liệu chỉ có ở đó (`web.msg.completed`, `web.msg.approved`, `web.msg.hazard-closed`) cũng in thành `inline-message` thông tin ngay dưới `web-page-header`, mất khi rời màn.
- Mỗi thao tác đọc đúng một câu: lệnh làm Nhóm rời Hàng chờ đọc `web.sr.queue-left` (đã gồm câu thành công), không đọc riêng `message`. Lệnh dẫn sang màn khác (Duyệt, Trả lại) thì câu được đọc sau khi tiêu điểm tới `h1` của màn mới, trễ khoảng 500 ms `[ASSUMPTION]`.
- Lỗi không bao giờ tự biến mất (HIG: tránh thành phần tự biến mất): `inline-message` ở chỗ liên quan, chỉ mất khi thử lại thành công.
- Lệnh đổi trạng thái không cập nhật trước: giao diện đổi khi backend trả thành công `[ASSUMPTION]`.
- Chỉ hỏi lại bằng `web-modal` khi việc không hoàn tác được (Từ chối Phản ánh, Đóng Ngoài thẩm quyền) hoặc khi cần nhập thêm (lý do, người, Hạn chót). Giao Nhiệm vụ, Duyệt, lưu Mức cuối không hỏi lại `[ASSUMPTION]` (HIG: không hỏi lại thao tác thường gặp). Duyệt làm Nhóm xong và Kết thúc xử lý nguy hại cũng không hoàn tác được: thay hộp hỏi lại bằng dòng hệ quả ngay trên nút (`web.compare.consequence`, `web.hazard.consequence`) và nhãn nút nêu đúng việc, để màn là bước xem lại (WCAG 3.3.4) `[ASSUMPTION]`.

**Chụp ảnh trên điện thoại** (Cán bộ phường; NFR-7; Story 5.4, 8.7, 12.17–12.19).

- Nút Chụp ảnh (`web.btn.capture`) là `<input type="file" accept="image/*" capture>` gắn với một `label` hay `button` thật nhận được bàn phím; ô `input` ẩn bằng kỹ thuật ẩn nhìn, không `display: none`. Trình duyệt điện thoại mở camera; web gửi nguồn ảnh `WEB_CAPTURE` (Story 0.12). Vị trí lấy từ Geolocation của trình duyệt; thời điểm là lúc tải lên (`.working/source-digest.md` 6.3; W10).
- Dòng giải thích `web.perm.capture` đứng ngay trên nút; trình duyệt tự hỏi quyền camera và vị trí ở lần đầu.
- Mỗi ảnh nén về tối đa 2 MB rồi tải lên riêng, như `photo-tile` (AD-14); lỗi một ảnh không chặn ảnh khác.
- Trước khi mở camera, kết luận, ghi chú và `uploadId` đã tải của bước lưu vào `sessionStorage` theo Nhóm, vì trình duyệt điện thoại có thể dỡ tab nền khi camera mở; tải lại trang thì khôi phục, lệnh thành công thì xóa `[ASSUMPTION]`. Máy ảnh bị chặn, vị trí hết giờ, mất mạng khi gửi: Web — State Patterns, Ảnh chụp trên điện thoại.
- Gỡ Cờ (khi bắt buộc ảnh mới) và Kết thúc xử lý nguy hại cần ảnh có vị trí; Kiểm tra hiện trường lưu vị trí khi trình duyệt cho và không chặn khi thiếu (Story 8.7).
- Trên máy tính, `capture` bị bỏ qua và trình duyệt mở hộp chọn file. Web gắn nguồn nào cho ảnh đó, và hai bước đòi ảnh chụp trực tiếp có nhận ảnh đó không, chưa chốt; mức chống ảnh cũ của web thấp hơn app mobile (NFR-7; `.working/source-digest.md` M-10; W10).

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

**Mức chuẩn.** Như Mini App, nguồn không nêu chuẩn; đội dự án đặt **WCAG 2.2 AA** làm sàn cho Web. Không có ngoại lệ theo vai trò: mọi màn của ba vai trò reflow tới 320 CSS px (W3, đã chốt 23/11).

- **Bàn phím đủ.** Mọi việc làm được bằng bàn phím (bảng Bàn phím ở Web — Interaction Primitives): sắp cột, chọn Đơn vị chủ trì, lật ảnh, chọn Nhóm ở Hàng chờ. Web không có thao tác kéo: bỏ kéo vạch chia `web-split-view` và đổi độ rộng cột (memlog 23/11 `(override)`; WCAG 2.1.1, 2.5.7). Không có thông tin hay thao tác chỉ có khi rê chuột.
- **Landmark và liên kết bỏ qua.** Dải Cảnh báo đỏ (`region`), rồi `header` (banner), `nav` (`web.sr.nav`), `main`. Liên kết bỏ qua (`web.sr.skip`) tới `main`, là mục Tab đầu tiên sau dải (WCAG 2.4.1).
- **Bậc tiêu đề.** Mỗi trang đúng một `h1`: tiêu đề `web-page-header` khi trang có (Chi tiết Nhóm, Nghiệm thu), nếu không thì tiêu đề `web-header`. Mục trong trang là `h2`, bước của `web-action-panel` là `h3`. Khung phải Hàng chờ: tiêu đề Nhóm `h2`, "Việc cần làm" `h2`, các bước `h3`. Số liệu `web-stat-card` không phải tiêu đề (`DESIGN.md` § Typography, Web).
- **Vòng tiêu điểm** như Mini App: 2px `{colors.accent}`, cách mép 2px, hiện khi tiêu điểm đến từ bàn phím (`:focus-visible`); ô nhập, ô chọn, ô ngày đổi viền thành 3px `{colors.accent}`; trong dải đỏ, vòng màu `{colors.on-accent}` `[ASSUMPTION]`; vẽ được ở chế độ tương phản cao (`forced-colors`). Token và CSS ở `DESIGN.md` § Components, Web — Ant Design 6 theme.
- **Tiêu điểm không bị che** (WCAG 2.4.11). Dải, thanh đầu trang, chân `web-compare` và `web-action-panel` dính không được che điều khiển đang có tiêu điểm: `scroll-padding-top` bằng chiều cao thật của dải cộng thanh đầu trang (đo bằng `ResizeObserver`), `scroll-padding-bottom` bằng chân dính. Khung nhìn cao dưới 500px thì chỉ dải còn dính `[ASSUMPTION]`.
- **Vùng bấm** ít nhất 24 × 24px ở mọi chỗ (WCAG 2.5.8); điều khiển chuẩn cao `{spacing.web-control-height}`; trên điện thoại mọi điều khiển từ `{spacing.tap-min}`, kể cả ô chọn dòng và radio của `web-routing-table`.
- **Nút khóa** dùng `aria-disabled="true"` như Mini App, không dùng `disabled` gốc; lý do khóa đứng ngay dưới, gắn `aria-describedby` (`web-action-panel`).
- **Lỗi biểu mẫu** (WCAG 3.3.1–3.3.3). Nhãn ô bắt buộc có chữ "(bắt buộc)" ngay trong nhãn. Bấm gửi khi có lỗi: không gọi lệnh; trường lỗi có `aria-invalid` và câu lỗi của Web — Copy Deck ngay dưới ô, gắn `aria-describedby`; tiêu điểm tới trường lỗi đầu tiên (cuộn có tính dải và thanh đầu trang); từ hai lỗi thì thêm `web.err.form-summary` ở đầu biểu mẫu hoặc ngay trên nút gửi. Không dùng câu lỗi mặc định của Ant Design `Form`.
- **Bảng** là `table` thật, `th` có `scope`, cột đang sắp có `aria-sort`, bảng có tên; tiêu đề cột là danh từ ngắn, không dấu câu cuối (HIG). Phân trang trong `nav` có nhãn `web.sr.pagination`.
- **Vùng live.** Một vùng `role="status"` và một vùng `role="alert"` gắn sẵn ở gốc ứng dụng, ngoài router; mọi câu đi qua hai vùng này, mỗi thao tác một câu (Web — Interaction Primitives, Phản hồi sau thao tác).

  | Sự kiện | Mức |
  | --- | --- |
  | Cờ mới xuất hiện trong phiên (một lần mỗi Cờ, nhớ theo id Cờ trong `sessionStorage`) | `role="alert"` |
  | Bấm nút khi có lỗi chặn hoặc khi nút khóa; 409; hết phiên | `role="alert"` |
  | Câu thành công của lệnh; Nhóm rời Hàng chờ (`web.sr.queue-left`); kết quả lọc, sắp, đổi trang (`web.sr.table-result`); kết quả giao Nhiệm vụ; sắp hết phiên (`web.session.warn`) | `role="status"` |
  | Một ảnh tải xong, tải lỗi; đang lấy vị trí | `role="status"` |

  Số chưa đọc trên chuông và huy hiệu Hàng chờ đổi theo chu kỳ, không được đọc tự động.
- **Zoom 200%, reflow và giãn chữ.** Chữ theo `rem`; zoom của trình duyệt là cách phóng to. Khung 1366px ở zoom 200% còn 683 CSS px, nên mọi vai trò chuyển sang bố cục một cột rồi `web-mobile-shell`, không cuộn ngang trang tới 320 CSS px (WCAG 1.4.10); chỉ bảng dữ liệu Quản trị, bản đồ và biểu đồ được cuộn trong khung của chúng. Chữ xuống dòng ở nút, thanh đầu trang, mục menu, nhãn (WCAG 1.4.12). Tiêu chí xong của mỗi màn: kiểm ở 320 CSS px với bookmarklet giãn chữ (dòng 1.5, chữ 0.12em, từ 0.16em) không mất chữ, không chồng chữ.
- **Không chỉ bằng màu.** Trạng thái có chữ và icon; `web-hazard-tag` có icon tam giác và chữ; dải đỏ có icon và chữ "Cảnh báo đỏ"; "quá hạn", "quá hạn đọc" là chữ; dòng đang chọn có vạch trái ngoài nền; chip lọc đang bật có dấu tích; mục menu đang chọn có vạch và chữ đậm; dòng thông báo chưa đọc có chấm và chữ đậm, nhãn đọc `sr.unread`. Liên kết nằm trong đoạn chữ luôn gạch chân; mọi liên kết gạch chân khi có tiêu điểm (WCAG 1.4.1).
- **Ảnh.** Ảnh nhỏ trong dòng danh sách `alt=""` (thông tin đã có ở chữ); ảnh ở khung chi tiết và Chi tiết Nhóm có `alt` theo `web.sr.photo`; ảnh ở `web-compare` theo `web.sr.compare`.
- **Biểu đồ và bản đồ** (HIG charts). Ý chính ở tiêu đề biểu đồ; nhãn giá trị in trực tiếp; mỗi biểu đồ có nút "Xem dạng bảng" mở bảng số liệu nhìn thấy được (`web.btn.chart-table`, `web.sr.chart`); nhiều chuỗi phân biệt bằng nhãn chữ, không chỉ bằng màu; không bắt rê chuột mới thấy số. Bản đồ luôn có danh sách điểm nhìn thấy được bên dưới (`web.sr.map`); bản đồ nhỏ có dòng chữ thay thế (`web.compare.distance`).
- **Tiêu điểm khi đổi màn** (WCAG 2.4.3, 3.2.1). Chỉ khi **đường dẫn** của URL đổi (sang màn khác) tiêu điểm mới tới `h1` của trang. Đổi **query** (bộ lọc, chip, trang, cột sắp, Nhóm đang chọn ở Hàng chờ) thì tiêu điểm đứng yên ở điều khiển vừa dùng; kết quả đọc qua `web.sr.table-result`. Hộp thoại: `web-modal`. Tiêu đề tab trình duyệt đổi theo trang (`web.page.titles`).
- **Chuyển động.** Tôn trọng thiết lập giảm chuyển động của hệ thống: tắt chuyển động của Ant Design (`motion`) khi được yêu cầu; `skeleton` không hiệu ứng; dải đỏ không nhấp nháy. Âm báo dưới 3 giây, không lặp, tắt được ở Hồ sơ.
- **Ngôn ngữ trang** khai báo `vi`; chuỗi mặc định của Ant Design và dayjs theo `locale` tiếng Việt (Foundation, Web).
- Chưa kiểm Web bằng trình đọc màn hình trên máy tính (NVDA, VoiceOver) và trên trình duyệt điện thoại (TalkBack, VoiceOver); vai trò thật của `Menu`, `message`, `Table`, `Tag.CheckableTag`, nút hiện mật khẩu của Ant Design và độ rộng bảng chọn `DatePicker` có giờ phải kiểm cùng lúc đó.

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

Nhánh lỗi: AI nhận nhầm, Cán bộ phụ trách gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính; nhãn và khối biến mất. Kết luận "còn chất thải thông thường" → nhãn nguy hại biến mất, phản ánh vẫn Đang xử lý theo luồng thường.

### Web — Quy ước

Nhân vật và hành trình lấy nguyên từ `prd.md` §3.3 (hư cấu, giả định). Đỉnh của năm hành trình chính đã được chủ dự án duyệt ngày 23/11 (memlog); các nhánh ở Web — Nhánh phụ là `[ASSUMPTION]` chờ duyệt. Nhánh phụ cố ý không có ĐỈNH đã duyệt; nơi một nhánh có khoảnh khắc cần làm tốt thì ghi **ĐỈNH đề xuất** `[ASSUMPTION]` (UJ-4, UJ-8). Mỗi bước ghi màn (Web-n, bảng màn ở Information Architecture, tiểu mục Web) và component. Hình: chưa có, trừ Hàng chờ (W-Mật độ). Cách hiển thị lỗi và trạng thái: State Patterns, tiểu mục Web.

### Web — UJ-2. Chị Hà duyệt Hàng chờ buổi sáng và chuyển việc cho anh Minh

Hình: W-Mật độ, khung B.

Chị Hà là cán bộ UBND phường làm đầu mối tiếp nhận, giữ tài khoản Admin.

1. Đầu giờ sáng chị mở WRMS trên máy tính, đăng nhập ở Web-1 (`web-login`). Màn đầu là Hàng chờ (Web-4, `web-split-view`); mục Hàng chờ ở `web-menu` có huy hiệu 6.
2. Danh sách sắp theo Mức gợi ý. Dòng đầu được chọn sẵn: "Đổ rác, xà bần trái phép", 3 Phản ánh, trong đó có phản ánh của chị Lan. Khung phải: Phản ánh đại diện mở sẵn, dòng `web.label.suggested-priority` "Mức gợi ý: Cao · phát hiện rác xây dựng, rác cồng kềnh". Chị lướt hai Phản ánh còn lại; mỗi lần mở, backend ghi lượt xem (SM-1).
3. Chị bấm ↓ tới một Nhóm mang nhãn "đề xuất gom" rồi bấm Enter để chọn: AI đề xuất gom hai phản ánh cống nghẹt cách nhau hai con hẻm. Bước Đề xuất gom của `web-action-panel` đặt hai Phản ánh cạnh nhau, có bản đồ nhỏ; chị bấm Bác đề xuất. Nhãn "đề xuất gom" mất.
4. Ở một Nhóm "Rác tồn đọng" có ảnh chụp miệng cống ngập nước, bước Loại phản ánh hiện gợi ý theo Nhãn ảnh: đổi sang "Cống, mương tắc". Chị bấm Đổi Loại; Gợi ý phân luồng của Nhóm được tính lại.
5. Một Phản ánh có ảnh bị gắn cờ vì là ảnh chụp màn hình (bước Ảnh bị gắn cờ, lý do "không phải cảnh thật"). Chị bấm Từ chối Phản ánh… trên Phản ánh đó; `web-modal` `web.modal.reject` có ô lý do bắt buộc; chị gõ lý do rồi bấm Từ chối Phản ánh, là nút phá hủy chứ không phải nút chính. Phản ánh rời Nhóm; Nhóm còn Phản ánh khác nên vẫn ở Hàng chờ `[ASSUMPTION]`.
6. Chị chọn lại Nhóm xà bần. Bước cuối của khung là Tiếp nhận và chuyển… (nút chính). `web-modal` `web.modal.receive` liệt kê các Cán bộ phường, mỗi người kèm số Nhóm đang mở; không ai được chọn sẵn; Gợi ý phân luồng của Nhóm hiện bên dưới để tham khảo.
7. **ĐỈNH.** Chị chọn anh Minh, cán bộ phường theo dõi mảng vệ sinh môi trường, rồi bấm Tiếp nhận và chuyển. Hộp đóng; dòng xà bần rời danh sách, Hàng chờ còn 5 Nhóm (huy hiệu 6 → 5), Nhóm kế được chọn ngay ở khung phải; `message` `web.msg.received`. Cùng lúc chuông của anh Minh có thêm thông báo "có Nhóm mới". Chị làm tiếp Nhóm sau mà không rời trang.

**Sau đỉnh (anh Minh, cùng buổi sáng).**

8. Anh Minh bấm chuông, chọn thông báo "có Nhóm mới" trong `web-notification-popover`; Chi tiết Nhóm (Web-6) mở.
9. Bước Mức cuối: "Mức gợi ý: Cao" và loại rác AI phát hiện đứng cạnh ô chọn. Anh giữ Cao, bấm Lưu Mức cuối.
10. Bước Phân luồng và giao (`web-routing-table`): theo quy tắc của Lĩnh vực Rác, bảng có sẵn Phòng Kinh tế, Hạ tầng và Đô thị chủ trì, Trung tâm Cung ứng dịch vụ sự nghiệp công phối hợp, và Công an phường phối hợp ngoài hệ thống khi mô tả có từ khóa như "đổ trộm" (`.working/source-digest.md` 3.6). Ở dòng chủ trì, ô Người nhận chuyển sang Nhóm xử lý: hai người, anh Tuấn là Trưởng nhóm. Hạn chót điền sẵn 1 ngày làm việc (Mức cuối Cao); anh sửa thành sau hai ngày. Đội của anh Tuấn dọn được một mình, nên anh bỏ chọn các dòng phối hợp `[ASSUMPTION]`; nút thành Giao 1 Nhiệm vụ. Anh bấm Giao 1 Nhiệm vụ.

**Nhánh lỗi (edge của UJ-2).** AI Module lỗi lúc đêm: các Nhóm mới mang nhãn "chưa phân tích", không có Mức gợi ý, xếp như Trung bình (Web-4). Chị Hà vẫn mở Nhóm, xem ảnh, Tiếp nhận và chuyển như thường. Ở Chi tiết Nhóm của anh Minh, ô Mức cuối không điền sẵn và chữ "chưa phân tích" đứng ở chỗ Mức gợi ý; anh tự đặt mức ưu tiên.

### Web — UJ-9. Cô Hoa báo bãi rác có kim tiêm và can hóa chất, và không cán bộ nào phải tự dọn

Hình: chưa có. Phía Mini App của cô Hoa: § Key Flows, UJ-9.

1. Vài phút sau khi cô Hoa gửi, AI Module nhận diện chất thải y tế và chất thải nguy hại trong ảnh; hệ thống gắn Cờ nguy hại Chờ xác nhận. Ở lần hỏi kế tiếp, `web-alert-band` hiện trên mọi trang web của chị Hà với `web.band.one`; trình duyệt phát thông báo và âm báo vì chị đã bật ở khối mời. Trình đọc màn hình đọc câu của dải một lần.
2. Chị bấm Xem: Chi tiết Nhóm "Rác tồn đọng" (Web-6) mở thẳng. Ở Hàng chờ, Nhóm này được ghim đầu với `web-hazard-tag`.
3. Bước 1 của `web-action-panel` là Cờ nguy hại: các ảnh mang nhãn "nguy hại", "y tế" kèm độ tin cậy. Từ chối Phản ánh… và Đóng Ngoài thẩm quyền… bị khóa với `web.lock.hazard-pending`. Chị xem ảnh: bơm kim tiêm và hai can dán nhãn hóa chất.
4. **ĐỈNH 1.** Chị bấm Xác nhận Cờ…; `web-modal` `web.modal.confirm-hazard-admin` liệt kê Cán bộ phường kèm số Nhóm đang mở, như khi tiếp nhận. Chị chọn anh Minh, bấm Xác nhận Cờ và chuyển. Nhóm được tiếp nhận rồi sang Đang xử lý trong một thao tác; dải Cảnh báo đỏ tắt, vì web hỏi lại ngay sau lệnh; `message` `web.msg.hazard-confirmed`. Cô Hoa nhận thông báo `hazard.label` kèm lời khuyên không tự tiếp xúc hay thu dọn.
5. Anh Minh thấy Nhóm ở Nhóm nguy hại (Web-11) và trong chuông. Ở Chi tiết Nhóm, bước Phân luồng và giao khóa với câu `web.lock.hazard` cho mọi Đơn vị trong hệ thống; dòng phối hợp ngoài hệ thống vẫn giao được (W15). Bước 1 là Kết thúc xử lý nguy hại. Anh phối hợp với công an phường, tổ dân phố và đơn vị thu gom theo quy trình của phường, ngoài hệ thống.
6. Khi đơn vị thu gom xong, anh ra hiện trường và mở WRMS trên trình duyệt điện thoại (`web-mobile-shell`): nút menu → Nhóm nguy hại → Nhóm "Rác tồn đọng". Chi tiết Nhóm một cột, khung việc đứng trên.
7. Ở bước Kết thúc xử lý nguy hại, anh bấm Chụp ảnh: trình duyệt mở camera (`capture`) và lấy vị trí; ảnh tải lên như `photo-tile`. Anh chọn kết luận "hiện trường sạch"; nút đổi thành "Ghi Kết thúc: hiện trường sạch", dòng ngay trên nút báo Nhóm sẽ sang Đã xử lý xong và 1 Người gửi được báo (`web.hazard.consequence`).
8. **ĐỈNH 2.** Anh bấm Ghi Kết thúc: hiện trường sạch. Cờ sang Đã xử lý; Nhóm không còn Nhiệm vụ đang mở nên sang Đã xử lý xong; `message` `web.msg.completed` báo đã gửi kết quả cho 1 Người gửi; chip đầu trang đổi thành Đã xử lý xong. Cô Hoa nhận ảnh sau xử lý. Không cán bộ nào phải tự dọn.

**Nhánh lỗi 1 (edge 1: AI đang lỗi, anh Tuấn báo từ hiện trường).**

1. Anh Tuấn được giao dọn một đống xà bần, tới nơi thấy một túi kim tiêm. Anh bấm "Báo chất thải nguy hại" kèm ảnh trong app mobile (Flutter, chưa thiết kế). Nhiệm vụ sang Tạm dừng, Hạn chót ngừng tính.
2. Trên web của anh Minh, `web-alert-band` bật. Chi tiết Nhóm: dòng Nhiệm vụ của anh Tuấn mang chip Tạm dừng và câu `web.hazard.onhold`; bước 1 Cờ nguy hại có Xác nhận Cờ… và Gỡ Cờ… (gỡ phải có ảnh mới chụp, vì nguồn là Cán bộ phòng ban).
3. Anh Minh xác nhận Cờ trong `web.modal.confirm-hazard`. Nhiệm vụ của anh Tuấn sang Đã thu hồi với lý do "Phát hiện chất thải nguy hại"; anh Tuấn được báo rời hiện trường.
4. Sau khi phần nguy hại được thu gom, anh Minh ghi Kết thúc xử lý nguy hại với kết luận "còn chất thải thông thường". Cờ sang Đã xử lý; bước Phân luồng và giao mở lại; Nhóm vẫn Đang xử lý; `message` `web.msg.hazard-closed`.
5. Trên dòng Nhiệm vụ Đã thu hồi, anh bấm Giao lại… (`web.modal.reassign`), chọn anh Tuấn, giữ Hạn chót điền sẵn, bấm Giao lại. Anh Tuấn dọn phần xà bần còn lại theo luồng thường.

**Nhánh lỗi 2 (edge 2: AI nhận nhầm).** AI nhận nhầm chai nước rỗng là can hóa chất. Chị Hà xem lại ảnh ở bước Cờ nguy hại, bấm Gỡ Cờ…, gõ lý do, chọn một ảnh có sẵn của Phản ánh làm bằng chứng, bấm Gỡ Cờ. Dải tắt, Nhóm hết ghim đầu Hàng chờ, các khóa mở; `message` `web.msg.hazard-removed`. Người gửi không nhận thông báo vì Cờ chưa từng được xác nhận. Nhóm quay về luồng thường của UJ-2.

### Web — UJ-5. Anh Minh nghiệm thu và cả ba người gửi đều được báo

Hình: chưa có.

1. Anh Minh nhận thông báo có Minh chứng nộp lại cho Nhóm xà bần (chuông, `web-notification-popover`). Ở Cần xử lý (Web-8), khối Minh chứng chờ nghiệm thu có dòng Nhiệm vụ của nhóm anh Tuấn.
2. Anh bấm dòng; Nghiệm thu (Web-7, `web-compare`) mở toàn màn. Cột Trước: ảnh của ba Phản ánh trong Nhóm. Cột Sau: ảnh của lần nộp gần nhất, kèm thời điểm và vị trí chụp. "Các lần nộp trước (1)" ghi lần bị trả lại vì còn sót nệm cũ (nhánh UJ-3 bên dưới).
3. Anh lật từng ảnh bằng ←/→, so góc bãi trước và sau. Anh đã ghé hiện trường trên đường đi làm; ô Kiểm tra hiện trường (tùy chọn) cho anh ghi lại ghi chú và ảnh.
4. **ĐỈNH.** Đây là Nhiệm vụ đang mở cuối cùng, nên ngay trên Duyệt có dòng `web.compare.consequence`: "Duyệt xong, Nhóm sang Đã xử lý xong và 3 Người gửi được báo." Anh bấm Duyệt. Nhiệm vụ sang Đã duyệt; Nhóm đủ điều kiện nên sang Đã xử lý xong. Web về Chi tiết Nhóm: chip Đã xử lý xong, Mốc đã trả lời công dân có thời điểm, và `web.msg.completed`: "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi.", vừa là `message` vừa là dòng thông tin dưới đầu trang, ở lại tới khi anh rời màn. Chị Lan và hai người gửi khác nhận thông báo kèm ảnh sau xử lý.

**Nhánh UJ-3 (lần nộp đầu bị trả lại).**

1. Ở lần nộp đầu, anh Minh thấy trên `web-compare` còn sót nệm cũ ở góc bãi.
2. Anh bấm Trả lại…; `web.modal.return` có ô Lý do (bắt buộc); anh gõ "còn sót nệm cũ ở góc bãi", bấm Trả lại. Bấm khi ô trống thì hộp không gửi, hiện `web.err.required-reason` dưới ô.
3. Nhiệm vụ sang Bị trả lại; anh Tuấn nhận thông báo kèm lý do; dòng rời khối Minh chứng chờ nghiệm thu; `message` `web.msg.returned`.
4. Nếu Hạn chót đã qua, Nhiệm vụ quá hạn ngay khi bị trả lại (FR-40); anh bấm Đổi Hạn chót… trên dòng Nhiệm vụ (`web.modal.deadline`), đặt Hạn chót mới ở tương lai, bấm Đổi Hạn chót; anh Tuấn được báo.

### Web — UJ-7. Anh Minh xử lý một nhiệm vụ quá hạn

Hình: chưa có.

1. Anh Minh mở Nhiệm vụ (Web-10, `web-table`) và bấm chip "Quá hạn 1" (`web-filter-chips`).
2. Còn một dòng: Nhiệm vụ cống nghẹt giao cho chị Thu, chip Đã giao, chữ "quá hạn" cạnh Hạn chót đã qua một ngày. Chị Thu chưa chấp nhận cũng chưa từ chối. Mục này cũng nằm trong khối "Chờ xét và quá hạn" của Cần xử lý (Web-8).
3. Anh gọi chị Thu không được. Anh bấm dòng; Chi tiết Nhóm (Web-6) mở, dòng Nhiệm vụ của chị Thu được làm nổi `[ASSUMPTION]`.
4. Anh bấm Thu hồi… trên dòng đó; `web.modal.cancel` có ô lý do bắt buộc; anh gõ lý do, bấm Thu hồi (nút phá hủy). Dòng sang Đã thu hồi; nút Giao lại… hiện trên dòng và nhận tiêu điểm; `message` `web.msg.cancelled`.
5. Anh bấm Giao lại…; `web.modal.reassign` mở sẵn Đơn vị của Nhiệm vụ vừa thu hồi; anh chọn anh Tuấn (kèm số Nhiệm vụ anh Tuấn đang mở), đặt Hạn chót mới, bấm Giao lại.
6. **ĐỈNH.** Anh bấm liên kết quay lại; Nhiệm vụ mở lại với chip "Quá hạn" còn bật. Dòng của chị Thu không còn; chip thành "Quá hạn 0", bảng hiện `web.empty.filter`. Mục quá hạn ở Cần xử lý cũng rời đi. Chị Thu và anh Tuấn nhận thông báo; Người gửi không nhận gì vì trạng thái Nhóm không đổi.

**Nhánh lỗi (edge của UJ-7).** Đúng lúc anh bấm Thu hồi, chị Thu chấp nhận Nhiệm vụ trên app. Lệnh gặp 409: hộp hiện `web.err.invalid-state`, nút chính đổi thành Đóng, chữ lý do anh đã gõ vẫn giữ, trang bên dưới tải lại. Dòng giờ ở Đã nhận, vẫn quá hạn; anh gọi lại chị Thu, hoặc mở lại Thu hồi… với lý do đã giữ.

### Web — UJ-10. Chị Phương xem việc chậm trước buổi giao ban

Hình: chưa có.

1. Sáng thứ Hai, trước buổi giao ban, chị Phương (Phó Chủ tịch UBND phường) đăng nhập Web-1 bằng tài khoản Lãnh đạo. Màn đầu là Nhiệm vụ toàn phường (Web-10). Không có dải Cảnh báo đỏ, không có chuông.
2. Mỗi dòng của `web-table`: Nhóm (Loại phản ánh, Khu vực), Đơn vị xử lý, Người nhận, trạng thái, Mốc đã đọc (thời điểm hoặc "chưa đọc"), Mốc đã xử lý (thời điểm hoặc "chưa xử lý"), Hạn chót. Đầu bảng có ba chip kèm số: Chưa đọc, Chưa xử lý, Quá hạn.
3. **ĐỈNH.** Chị bấm chip "Chưa đọc". Trong các dòng còn lại có Nhiệm vụ cống tắc giao từ chiều thứ Sáu, Người nhận chưa mở dù hệ thống đã nhắc (chữ "quá hạn đọc", FR-63). Chị bấm dòng; Chi tiết Nhóm (Web-6) mở chỉ để xem: ảnh hiện trường, lịch sử (`timeline`) với mốc giao chiều thứ Sáu, danh sách Nhiệm vụ với ba mốc. Không có nút nào: không tiếp nhận, không giao, không nghiệm thu; `web-action-panel` chỉ có thông tin, không có nút xám.
4. Chị ghi lại Đơn vị và Người nhận, bấm quay lại; bảng vẫn giữ chip "Chưa đọc". Trong buổi giao ban chị nhắc Trưởng phòng.

**Nhánh lỗi (edge của UJ-10).** Chị mở một Nhóm Đã xử lý xong: `web-action-panel` có dòng Mốc đã trả lời công dân với thời điểm hệ thống báo kết quả cho Người gửi; dòng Nhiệm vụ của Đơn vị chủ trì cũng có mốc này (FR-62).

### Web — Nhánh phụ `[ASSUMPTION]`

Các nhánh dưới phủ những màn và hộp chưa có trong năm hành trình chính (memlog 23/11 `(assumption)`); chờ chủ dự án duyệt. Ba màn quản trị không có hành trình trong PRD (Đơn vị xử lý, Cài đặt, Dữ liệu ẩn) được gắn vào nhánh UJ-6 `[ASSUMPTION]`.

**UJ-4. Anh Minh xét lý do từ chối từ "Cần xử lý".**

1. Anh Tuấn từ chối Nhiệm vụ thông một đoạn cống tắc, vì Đơn vị của anh không có xe hút bùn và thiết bị thông cống. Anh Minh nhận thông báo; ở Cần xử lý (Web-8), khối "Chờ xét và quá hạn" có dòng Người nhận từ chối, chưa xét.
2. Anh bấm Xét lý do từ chối…; `web.modal.decline` hiện Đơn vị, Người nhận, Hạn chót, lý do và thời điểm từ chối.
3. **ĐỈNH đề xuất** `[ASSUMPTION]`. Anh bấm Chấp nhận lý do. Nhiệm vụ đóng, giữ Người nhận từ chối; hộp đổi sang bước Giao lại, mở sẵn Đơn vị đó (Story 7.7). Anh chọn một cán bộ phòng ban khác, bấm Giao lại. Nếu cần Đơn vị khác, anh đóng hộp và thêm Đơn vị ở bước Phân luồng và giao.
4. Dòng rời khối "Chờ xét và quá hạn"; anh Tuấn được báo kết quả xét.

Nhánh lỗi: anh Minh không chấp nhận lý do → Nhiệm vụ về Đã nhận, anh Tuấn phải tiếp tục và được báo kết quả.

**UJ-6. Chị Hà thêm tài khoản cho cán bộ mới; cán bộ phường mới đổi mật khẩu lần đầu.**

1. Ở Quản trị · Tài khoản (Web-15), chị bấm Tạo tài khoản…; `web.modal.account`: họ tên, tên đăng nhập, vai trò Cán bộ phòng ban, Đơn vị xử lý, mật khẩu ban đầu. Nếu Đơn vị chưa có trong danh mục, chị thêm trước ở Đơn vị xử lý (Web-17).
2. Chị giao thông tin đăng nhập ban đầu cho cán bộ đó ngoài hệ thống. Cán bộ phòng ban dùng app mobile; đăng nhập web sẽ gặp `web.err.wrong-platform`.
3. Cùng buổi, theo đề nghị của anh Minh, chị mở Danh mục (Web-16) và thêm một Loại phản ánh dưới Lĩnh vực Tiếng ồn. Chị mở Quy tắc phân luồng (Web-18): Loại mới chỉ đi Phòng Kinh tế, Hạ tầng và Đô thị khi chưa có quy tắc riêng; chị thêm Đơn vị phối hợp nếu cần.
4. Nếu tài khoản mới là của một Cán bộ phường, lần đầu đăng nhập Web-1 cán bộ chỉ thấy Đổi mật khẩu lần đầu (Web-2), không có menu. Đổi xong thì vào Cần xử lý. Về sau cán bộ tự đổi mật khẩu và sửa họ tên ở Hồ sơ (Web-3); ở đó cũng bật được thông báo trình duyệt.
5. Màn quản trị còn lại: chị mở Cài đặt (Web-19) để xem và sửa setting, ví dụ số ngày làm việc của Hạn chót mặc định; chị mở Dữ liệu ẩn (Web-20) khi cần xem lại một Phản ánh bị từ chối trong 90 ngày, ví dụ khi Người gửi khiếu nại (căn cứ mốc 90 ngày: PRD §14 câu 22), rồi bấm "Mở lại dữ liệu đang ẩn" ở chi tiết Phản ánh (Story 11.8).

**UJ-8. Anh Minh giao ba Nhiệm vụ, có Công an phối hợp ngoài hệ thống; chị Hà đóng Nhóm cá chết của anh Khoa.**

1. Sáng hôm sau, chị Hà tiếp nhận Nhóm "Karaoke, loa kéo" của chị Mai và chuyển cho anh Minh, như UJ-2.
2. Anh Minh mở Chi tiết Nhóm, đặt Mức cuối. Bước Phân luồng và giao có ba dòng chọn sẵn: Phòng Kinh tế, Hạ tầng và Đô thị chủ trì; Phòng Văn hóa - Xã hội phối hợp, lý do loại "Karaoke, loa kéo"; Công an phường phối hợp, mang chữ `web.ext.label`, lý do "gửi lúc 23:20".
3. **ĐỈNH đề xuất** `[ASSUMPTION]`. Anh giữ nguyên gợi ý, chọn Người nhận cho hai dòng của hai phòng; mỗi dòng có Hạn chót điền sẵn 10 ngày làm việc. Dòng Công an không có ô người. Anh bấm Giao 3 Nhiệm vụ; `message` `web.msg.assigned`. Nếu anh quên chọn Người nhận ở dòng Phòng Văn hóa - Xã hội, web không giao dòng nào: ô đó hiện `web.err.need-assignee`, trên nút là `web.err.form-summary`, tiêu điểm về ô thiếu.
4. Anh gọi trực ban công an phường, rồi bấm Ghi đã báo… trên dòng Công an; trong `web.modal.ext-notified` anh chọn thời điểm 8:10, kênh "gọi điện", ghi chú "đã báo công an lúc 8:10". Nhiệm vụ sang Đã nhận; ô mốc của dòng hiện `web.ext.notified`.
5. Ba ngày sau công an báo đã nhắc chủ quán. Anh bấm Ghi kết quả… (`web.modal.ext-result`), gõ ghi chú; Nhiệm vụ của Công an sang Đã duyệt. Khi hai Nhiệm vụ còn lại được nghiệm thu (như UJ-5), Nhóm sang Đã xử lý xong và chị Mai được báo.
6. **Anh Khoa (edge).** Ở Hàng chờ, chị Hà mở Nhóm "Nước sông, hồ đổi màu, cá chết" và thấy việc vượt thẩm quyền của phường. Chị bấm Đóng Ngoài thẩm quyền…; `web.modal.close` có lý do cố định "Ngoài thẩm quyền" và ô ghi chú tùy chọn; chị gõ "đã báo tổng đài 1022 của thành phố", bấm Đóng Nhóm (nút phá hủy). Nhóm rời Hàng chờ, sang Ngoài thẩm quyền; anh Khoa nhận thông báo kèm ghi chú (§ Key Flows, UJ-8).

**Gộp và tách Nhóm (nhánh UJ-2; FR-14).**

1. Ở Hàng chờ, chị Hà thấy một Nhóm "Đổ rác, xà bần trái phép" mới, một Phản ánh, cùng bãi đất với Nhóm xà bần đã chuyển cho anh Minh. Khung phải có danh sách Nhóm đang mở trong bán kính 100 m (FR-13 `[ASSUMPTION]` bán kính).
2. Chị bấm Gộp vào Nhóm khác…; `web.modal.merge` liệt kê các Nhóm đang mở lân cận, kể cả Nhóm đã Received, In Progress. Chị chọn Nhóm của anh Minh, bấm Gộp. Nhóm nguồn rời Hàng chờ và không hiện ở đâu nữa; Phản ánh nhận trạng thái của Nhóm đích; Gợi ý phân luồng của Nhóm đích được tính lại.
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
4. Anh bấm Gỡ Cờ. Cờ sang Đã gỡ, dải tắt; Nhiệm vụ của anh Tuấn về Đã nhận với Hạn chót mới; `message` `web.msg.hazard-removed`. Người gửi không được báo vì Cờ chưa từng được xác nhận. Cờ đã Đã xác nhận thì cách gỡ giống vậy, chỉ Cán bộ phụ trách gỡ được (PRD §4.1), và Người gửi nhận thông báo đính chính (§ Key Flows, UJ-9).

Nhánh lỗi: trình duyệt chặn máy ảnh → `web.err.camera-blocked` kèm đường đi cài đặt; sóng yếu lúc gửi → `inline-message` + Thử lại, ảnh và lý do giữ nguyên, tải lại trang vẫn khôi phục từ nháp (Web — State Patterns, Ảnh chụp trên điện thoại).

**Chị Hà quyết định Ảnh bị gắn cờ ở Nhóm đã chuyển (FR-15; chốt 22/11).**

1. Ở Tất cả Nhóm (Web-5), chị bật lọc "có Ảnh bị gắn cờ chờ quyết định". Còn một dòng: Nhóm "Đổ rác, xà bần trái phép" đang Đang xử lý, do anh Minh phụ trách; một Phản ánh mới gộp vào có ảnh bị gắn cờ "lặp lại".
2. Chị mở Chi tiết Nhóm. Khung của Admin chỉ có bước Ảnh bị gắn cờ (cùng Tách, Gộp, Chuyển lại quyền phụ trách); không có Mức cuối, không giao.
3. Chị xem ảnh cạnh ảnh gốc, bấm Loại ảnh. Ảnh rời Nhóm, không còn ở cột Trước của `web-compare`; dòng rời bộ lọc; `message` `web.msg.saved`.

Các việc còn lại chưa có nhánh riêng (chuyển lại quyền phụ trách, gắn Cờ nguy hại tay, Cán bộ phụ trách Đóng Ngoài thẩm quyền, Sửa Loại phản ánh, Đổi Hạn chót) đi theo bảng Chi tiết Nhóm theo trạng thái (Web — State Patterns) và các hộp ở Web — Copy Deck.

**Dashboard và Bản đồ** (danh sách chỉ số chưa chốt: W11).

- **Chị Phương, trước giao ban tháng (nhánh UJ-10).** Chị mở Tổng quan (Web-13): `web-stat-card` số Nhóm theo trạng thái trong tháng; `web-chart` "Tỷ lệ đúng hạn theo Đơn vị xử lý", giá trị phần trăm in trên từng cột. Chị bấm một `web-stat-card` để mở Tất cả Nhóm đã lọc. Rồi chị mở Bản đồ (Web-14), chọn khoảng thời gian tháng trước, xem các điểm theo Khu vực Hòa Xuân, Hòa Châu, Hòa Phước. Không có nút ghi nào.
- **Chị Hà, số liệu đo (FR-38).** Chị xem Tổng quan toàn phường, rồi mở Quản trị · Xuất số liệu (Web-21), chọn bộ số liệu SM-1 và khoảng thời gian, bấm Xuất CSV; trình duyệt tải file về.
- **Anh Minh, sắp tuyến đi kiểm tra.** Anh mở Bản đồ (Web-14): chỉ có điểm của các Nhóm mình phụ trách. Anh lọc trạng thái Đang xử lý, nhìn các điểm gần nhau để sắp tuyến đi kiểm tra hiện trường; bấm một điểm mở Chi tiết Nhóm. Ở Tổng quan anh xem số liệu của các Nhóm mình.

## Inspiration & Anti-patterns

- **Cổng Dịch vụ công quốc gia** (https://vpcp.dichvucong.gov.vn/p/home/dvc-trang-chu.html). **Lấy:** tông ấm (đỏ gạch, nâu cam, nền kem); cách chia danh mục có icon nét mảnh, áp cho chọn Lĩnh vực/Loại phản ánh. **Không lấy:** Quốc huy, logo, hoa văn nguyên bản; dải đỏ phủ mảng đầu trang (hướng A, không chọn).
- **Apple Human Interface Guidelines.** **Lấy:** nguyên tắc rõ ràng, tiết chế, phân cấp, khoảng trắng, vùng chạm từ 44pt. **Không lấy:** hình thức iOS trên Android.
- **Zalo** và **Cổng thông tin Đà Nẵng** (https://danang.gov.vn/vi/trang-chu). **Không lấy:** màu xanh Zalo và giao diện trò chuyện; xanh dương chủ đạo, logo, biểu trưng của Cổng Đà Nẵng. Mini App phải có cá tính riêng của chính quyền phường.
- **Bị loại** (ngoài bảng Do/Don't): thông báo đẩy (không có ở v1); hiển thị phản ánh của người khác (FR-31); sửa hay rút phản ánh sau khi gửi (ngoài MVP); xin quyền không giải thích.

### Web

- **Apple Human Interface Guidelines cho máy tính** (`.working/hig-web-notes.md`). **Lấy:** sidebar tối đa hai cấp, thu gọn được, không ẩn mặc định; split view có dòng đang chọn sáng liên tục; bảng bấm tiêu đề để sắp, nền dòng xen kẽ cho bảng nhiều cột; nút chính cuối hàng nhận Enter, Hủy đầu hàng, nút phá hủy không bao giờ là nút chính, "…" khi nút mở hộp hay màn khác; hộp cảnh báo dùng tiết kiệm, không cảnh báo lúc mở web, Esc đóng hộp; tiêu đề trang ngắn; biểu đồ có ý chính ở tiêu đề, cột gốc 0, nhãn đọc nêu giá trị; tránh thành phần tự biến mất. **Không lấy:** cỡ chữ 13pt và điều khiển 28pt của macOS (Web dùng phương án B: chữ 16px, điều khiển 44px); hình thức cửa sổ macOS; kéo vạch chia split view và kéo mép cột để đổi độ rộng (Ant Design không có bàn phím cho hai việc này; memlog 23/11 `(override)`).
- **Ant Design 6** (`.working/antd6-notes.md`). **Giữ mặc định:** hành vi và bàn phím của `Modal`, `Drawer`, `Select`, `Form` (trừ câu lỗi, lấy từ Copy Deck). **Bổ sung cho mặc định:** `Popover` thông báo (dựng thành hộp không chặn, tự quản lý tiêu điểm, không `role="tooltip"`); `Table` (`sortDirections` không có bỏ sắp; tiêu đề cột sắp được có vòng tiêu điểm); `Menu` (danh sách liên kết trong `nav`, `aria-current`; kiểm `role="menu"` khi dựng); `Button` bị khóa (`aria-disabled` thay `disabled`); `DatePicker` (dưới 768px thay bằng `datetime-local` gốc). **Không dùng:** `Splitter`, `Segmented`. **Ghi đè qua theme** (`DESIGN.md` § Components, tiểu mục Web): màu nhấn cam đất thay xanh mặc định, chữ thân 16px, điều khiển cao 44px, bo 12px, mọi bóng về `none`, nền kem; `message` hiện ít nhất 5 giây thay 3 giây. **Tự dựng:** `web-alert-band` (`Alert` không có nền đặc), `web-page-header`, `web-action-panel`, nền dòng xen kẽ của bảng (`rowClassName`).
- **Cổng Dịch vụ công quốc gia** (đã lấy cho Mini App): Web giữ cùng tông ấm và giọng hành chính, không thêm họa tiết.
- **Bị loại:**
  - Xanh dương mặc định của Ant Design (`#1677ff`) và bóng đổ mặc định của nút, thẻ, hộp.
  - Hộp thoại hay hộp hỏi quyền thông báo ngay khi mở web (HIG); thay bằng khối mời trong trang.
  - Enum và nhãn tiếng Anh (`IN_PROGRESS`, "Submitted", "On Hold") trên giao diện cán bộ.
  - Nút khóa xám cho Lãnh đạo; nút ẩn hẳn.
  - Dải Cảnh báo đỏ có nút đóng, nút "đã đọc" hay tự ẩn (FR-51).
  - Phương án mật độ A "Gọn" (14px, 32px, bo 6px) của W-Mật độ, và sắc đỏ #9F1239.
  - Mảng màu lớn ngoài dải Cảnh báo đỏ; dải là ngoại lệ có chủ đích (memlog 23/11).
  - Cuộn vô hạn ở bảng; Web phân trang bằng `page`, `pageSize`.
  - Kéo vạch chia, kéo mép cột; phím Enter cấp màn cho lệnh không hoàn tác được.
  - Chọn sẵn hay gợi ý Cán bộ phường khi tiếp nhận (FR-16).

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

Khung thiết kế 1366 × 768 (W-Mật độ). Chrome và Edge bản mới; Ant Design 6 bật CSS variables nên chỉ chạy trên trình duyệt hiện đại (`.working/antd6-notes.md`). Chữ theo `rem`, gốc 16px; phóng to bằng zoom của trình duyệt.

| Chiều rộng vùng nhìn | Bố cục | Áp cho |
| --- | --- | --- |
| Từ 1200px | Bố cục máy tính: Sider mở (thu gọn được dưới 1366px); `web-split-view`; Chi tiết Nhóm hai cột khi khung chứa đủ rộng, `web-action-panel` bên phải; bảng đủ cột. Số đo ở `DESIGN.md` § Layout & Spacing, Web | Mọi màn, mọi vai trò |
| 768–1199px | Một cột, rộng tối đa 720px, giữa vùng chính; Sider thu gọn; `web-action-panel` đứng trên cột hiện trường; Hàng chờ là danh sách mở Chi tiết Nhóm (liên kết quay lại giữ dòng đang chọn); bảng giữ dạng bảng, ẩn cột phụ `[ASSUMPTION]`; bảng Quản trị cuộn ngang trong khung bảng | Mọi màn, mọi vai trò (memlog 23/11 `(override)`) |
| Dưới 768px | `web-mobile-shell`: Sider thành Drawer; mọi khung một cột, `web-action-panel` trước; bảng thành `web-list-row` (trừ bảng Quản trị: cuộn ngang trong khung); `web-routing-table` xếp từng Đơn vị; `web-compare` có Trước trên Sau, chân hai nút xếp dọc; `web-modal` rộng hết khung, nút xếp dọc; dải Cảnh báo đỏ rút gọn | Mọi màn, mọi vai trò. Chỉ màn của Cán bộ phường được cam kết dùng trên điện thoại (memlog 23/11) |

| Ràng buộc | Ảnh hưởng UX | Nguồn |
| --- | --- | --- |
| Web thiết kế từ 1366px, nhưng màn chụp ảnh của Cán bộ phường phải dùng được trên trình duyệt điện thoại; WCAG 1.4.10 đòi reflow tới 320 CSS px | Mọi màn của mọi vai trò có bố cục một cột và một cột hẹp, trang không cuộn ngang; chỉ màn của Cán bộ phường được cam kết và kiểm như trải nghiệm điện thoại (W3, đã chốt) | NFR-7; memlog 23/11 `(override)`; `.working/source-digest.md` M-10 |
| Ảnh trên web là `WEB_CAPTURE` (qua `capture`) hoặc `LIBRARY`; thời điểm là lúc tải lên, vị trí từ Geolocation của trình duyệt | Gỡ Cờ và Kết thúc xử lý nguy hại đòi ảnh chụp có vị trí; mức chống ảnh cũ thấp hơn app mobile; từ chối vị trí chưa có quy tắc | Story 0.12, 12.17–12.19; NFR-7; W10 |
| Cảnh báo đỏ chỉ đến qua hỏi định kỳ; không SSE hay WebSocket; không SMS, Zalo, email | Dải có thể trễ một chu kỳ; người không mở web không thấy | AD-10 quy tắc 8; `ARCHITECTURE-SPINE.md` Deferred; PRD §14 câu 26; W2 |
| Thông báo trình duyệt cần quyền của trình duyệt và một tab WRMS đang mở | Chỉ là kênh phụ; dải mới là nguồn chính | Story 12.22 |
| Phiên cookie `HttpOnly` cùng origin, hết sau 8 giờ không hoạt động | Hộp đăng nhập lại, giữ trang đang mở | NFR-5; AD-5 |
| Ảnh tải qua URL ký có hạn ngắn; không có ảnh thu nhỏ ở v1 | Trang mở lâu có thể có ảnh hết hạn: Thử lại ở ô ảnh xin URL mới `[ASSUMPTION]`; Hàng chờ tải ảnh gốc của ảnh đầu tiên mỗi dòng (Story 4.1) | NFR-5; AD-14; `.working/source-digest.md` 6.5 |
| Bản đồ là Maps JavaScript API, khóa riêng của web từ `/config`; web không gọi geocode | Bản đồ lỗi không chặn màn khác | AD-21; Story 10.8 |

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

### Web

Cùng quy ước Loại nguồn với phần Mini App. Id Web có tiền tố `web.`; nhãn đọc `web.sr.*`. Web dùng lại nguyên id Mini App khi câu giống hệt: `btn.retry`, `btn.sending`, `err.list`, `err.detail-photo`, `err.photo-upload`, `err.map`, `notif.empty`, `notif.ycbs`, `hazard.label`, `sr.loading`, `sr.unread`, `sr.before-after`.

`[ASSUMPTION]` **Câu chờ duyệt.** Mọi chuỗi Web có Loại nguồn "chờ duyệt", và hai bảng nhãn trạng thái Web (W12), chờ chủ dự án duyệt. `{họ tên}` là họ tên tài khoản do Admin nhập.

**Menu, tiêu đề và tên khối.**

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `web.menu.admin` | `web-menu`, Admin | "Hàng chờ" / "Tất cả Nhóm" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" / "Quản trị"; cấp hai của Quản trị: "Tài khoản", "Danh mục", "Đơn vị xử lý", "Quy tắc phân luồng", "Cài đặt", "Dữ liệu ẩn", "Xuất số liệu" | chốt | memlog 23/11 |
| `web.menu.officer` | `web-menu`, Cán bộ phường | "Cần xử lý" / "Nhóm của tôi" / "Nhiệm vụ" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" | chốt | memlog 23/11 |
| `web.menu.leader` | `web-menu`, Lãnh đạo | "Nhiệm vụ" / "Tất cả Nhóm" / "Hàng chờ" / "Nhóm nguy hại" / "Tổng quan" / "Bản đồ" | chốt | memlog 23/11 |
| `web.page.titles` | `web-header`, tiêu đề trang; tiêu đề tab trình duyệt | Như nhãn menu; thêm "Thông báo", "Nghiệm thu", "Hồ sơ", "Đăng nhập", "Đổi mật khẩu". Chi tiết Nhóm và Nghiệm thu: `web-header` ghi tên mục menu cha; `h1` của trang là tên Loại phản ánh của Phản ánh đại diện, ở `web-page-header`. Tiêu đề tab: dạng "{tiêu đề trang} · WRMS"; Chi tiết Nhóm "{Loại phản ánh} · {Khu vực} · WRMS" | "Cần xử lý" chốt (W1); còn lại chờ duyệt `[ASSUMPTION]` | memlog 23/11; HIG (tiêu đề dưới 15 ký tự) |
| `web.login.title` | `web-login`, tiêu đề | "WRMS · Phường Hòa Xuân" | chờ duyệt `[ASSUMPTION]` | memlog 23/11; như `home.title` |
| `web.account` | Menu tài khoản trên `web-header` | Họ tên · vai trò ("Admin", "Cán bộ phường", "Lãnh đạo"); Lãnh đạo thêm "Chỉ xem" sau vai trò; mục "Hồ sơ", "Đăng xuất" | spine | Tên vai trò nguyên văn PRD §4 |
| `web.todo.blocks` | Cần xử lý, tên khối | "Nhóm mới được chuyển" / "Minh chứng chờ nghiệm thu" / "Chờ xét và quá hạn"; ba mục của khối thứ ba: "Người nhận từ chối, chưa xét", "Nhiệm vụ quá hạn", "Ngoài hệ thống quá hạn, chưa có kết quả" | chờ duyệt `[ASSUMPTION]` (W1) | memlog 23/11; FR-34; Story 9.8 |
| `web.panel.steps` | `web-action-panel`, tiêu đề khung và tên bước | Khung "Việc cần làm" (Lãnh đạo: "Theo dõi"); bước "Cờ nguy hại", "Đề xuất gom", "Ảnh bị gắn cờ", "Loại phản ánh", "Tiếp nhận và chuyển", "Xác minh hiện trường", "Mức cuối", "Phân luồng và giao", "Kết thúc xử lý nguy hại" | chờ duyệt `[ASSUMPTION]` | Thuật ngữ PRD §4; memlog 23/11 |
| `web.status.group`, `web.status.task` | `status-chip` trên Web | Hai bảng nhãn ở Voice and Tone, tiểu mục Web | chờ duyệt `[ASSUMPTION]` (W12); "Ngoài thẩm quyền" nguyên văn PRD | memlog 23/11 `(assumption)` |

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
| `web.label.suggested-priority` | Dòng Hàng chờ; bước Mức cuối | Dạng "Mức gợi ý: {mức}", kèm loại rác AI phát hiện: "Mức gợi ý: Cao · phát hiện rác xây dựng, rác cồng kềnh" | tên mức nguyên văn PRD; câu chờ duyệt `[ASSUMPTION]` | FR-19; UJ-2 |
| `web.label.task` | Ô của `web-table` Nhiệm vụ; chip lọc | "quá hạn" / "quá hạn đọc" / "chưa đọc" / "chưa xử lý" / "sắp quá hạn" | nguyên văn PRD | FR-22, FR-40, FR-62, FR-63 |
| `web.label.milestones` | Tiêu đề cột; dòng Nhiệm vụ; Chi tiết Nhóm | "Mốc đã đọc" / "Mốc đã xử lý" / "Mốc đã trả lời công dân" | nguyên văn PRD | PRD §4; FR-62 |
| `web.ext.label` | `web-routing-table`; dòng Nhiệm vụ | "phối hợp ngoài hệ thống" | nguyên văn PRD | FR-59 |
| `web.ext.channels` | `web.modal.ext-notified`, ô kênh | "gọi điện" / "trực tiếp" / "văn bản" | nguyên văn PRD | FR-59 |
| `web.ext.notified` | Ô mốc của Nhiệm vụ ngoài hệ thống | "Đã báo · 08:10 · gọi điện" / "Đã ghi kết quả · 14/11/2026 · 09:30" | chờ duyệt `[ASSUMPTION]` | FR-62 |
| `web.routing.roles` | `web-routing-table`, cột vai trò | "chủ trì" / "phối hợp"; Đơn vị đã có Nhiệm vụ đang mở: "đã giao" | "đã giao" nguyên văn Story 12.6; còn lại chờ duyệt `[ASSUMPTION]` | Story 12.6; PRD §4 |
| `web.routing.reason` | `web-routing-table`, cột lý do | Câu backend dựng từ bảng quy tắc, ví dụ "từ khóa: karaoke", "gửi lúc 23:20", "loại: Karaoke, loa kéo" | backend | `de-xuat-phan-luong-2026-10-29.md` §1; FR-58 |
| `web.closed.reason` | `web.modal.close`; Chi tiết Nhóm Ngoài thẩm quyền | Lý do "Ngoài thẩm quyền" và ghi chú tùy chọn, ví dụ "đã báo tổng đài 1022 của thành phố" | nguyên văn PRD | FR-56; UJ-8 |
| `web.ycbs.open` | Dưới Phản ánh có Yêu cầu bổ sung đang mở | Dạng "Đang chờ Người gửi bổ sung · gửi {thời điểm}": "…· gửi 14/11/2026 · 16:05", kèm nội dung đã hỏi | chờ duyệt `[ASSUMPTION]` | FR-21 |
| `web.perm.capture` | Ngay trên nút Chụp ảnh | "Ảnh chụp tại hiện trường, kèm thời điểm và vị trí. Trình duyệt sẽ hỏi quyền dùng máy ảnh và vị trí." | chờ duyệt `[ASSUMPTION]` | NFR-7 |
| `web.hazard.consequence` | Ngay trên nút ghi Kết thúc xử lý nguy hại, đổi theo kết luận đang chọn | "hiện trường sạch", không còn Nhiệm vụ đang mở: dạng "Ghi xong, Nhóm sang Đã xử lý xong và {N} Người gửi được báo." / "hiện trường sạch", còn Nhiệm vụ đang mở: "Ghi xong, Cờ sang Đã xử lý; Nhóm còn {N} Nhiệm vụ đang mở." / "còn chất thải thông thường": "Ghi xong, Cờ sang Đã xử lý; Nhóm vẫn Đang xử lý và giao việc mở lại." Chưa chọn kết luận: không có dòng | chờ duyệt `[ASSUMPTION]` | FR-55; `review-web-accessibility.md` C1 |
| `web.compare.consequence` | Chân `web-compare`, ngay trên Duyệt, khi Nhiệm vụ là Nhiệm vụ đang mở cuối cùng của Nhóm | Dạng "Duyệt xong, Nhóm sang Đã xử lý xong và {N} Người gửi được báo.": "…và 3 Người gửi được báo." | chờ duyệt `[ASSUMPTION]` | FR-30; `review-web-accessibility.md` C1 |
| `web.compare.distance` | Cạnh bản đồ nhỏ của cột Sau ở `web-compare` | Dạng "Vị trí chụp cách điểm phản ánh khoảng {N} m · chụp {thời điểm}": "…khoảng 35 m · chụp 14/11/2026 · 16:05" | chờ duyệt `[ASSUMPTION]` | FR-30; `review-web-accessibility.md` M8 |
| `web.label.unit-no-officer` | Dòng Đơn vị "trong hệ thống" ở Web-17 khi chưa có Cán bộ phòng ban | "Chưa có Cán bộ phòng ban" | diễn đạt lại | FR-5 |
| `web.session.warn` | Đầu vùng chính, còn 2 phút trước khi hết phiên | Dạng "Phiên làm việc sẽ hết lúc {giờ} nếu không có thao tác.": "…hết lúc 16:05…" + `web.btn.session-continue` | chờ duyệt `[ASSUMPTION]` | NFR-5; WCAG 2.2.1 |
| `web.notify.blocked` | Hồ sơ (Web-3), khi trình duyệt chặn thông báo | "Trình duyệt đang chặn thông báo của WRMS. Cho phép trong cài đặt trang của trình duyệt để nhận Cảnh báo đỏ khi đang mở tab khác." | chờ duyệt `[ASSUMPTION]` | Story 12.22 |
| `web.profile.sound` | Hồ sơ (Web-3), công tắc | "Âm báo khi có Cảnh báo đỏ" | chờ duyệt `[ASSUMPTION]` | `review-web-accessibility.md` L9 |

**Hộp thoại (`web-modal`).** Mọi hộp có Hủy (`web.btn.cancel`) đầu hàng. "(phá hủy)": nút cuối hàng là nút phụ chữ đỏ, không là nút chính. Ô ghi "(bắt buộc)" thì chữ nhãn trên màn có đúng chữ đó, ví dụ "Lý do (bắt buộc)"; ô trống khi gửi hiện câu lỗi ở bảng Câu lỗi.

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
| `web.modal.discard` | Rời `web-compare` khi còn chữ chưa lưu | Tiêu đề "Bỏ ghi chú Kiểm tra hiện trường?"; nút "Ở lại" (đầu hàng), "Bỏ" (phá hủy) | chờ duyệt `[ASSUMPTION]` | — |
| `web.modal.session` | Hết phiên | Tiêu đề "Đăng nhập lại"; thân `web.err.session`; ô tên đăng nhập (điền sẵn), ô mật khẩu; nút "Đăng nhập" | chờ duyệt `[ASSUMPTION]` | NFR-5; memlog 23/11 |

**Thành công (`message`) và câu rỗng** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Chỗ | Chuỗi | Loại nguồn | Nguồn |
| --- | --- | --- | --- | --- |
| `web.msg.received` | Sau Tiếp nhận và chuyển | "Đã tiếp nhận và chuyển cho {họ tên}." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.hazard-confirmed` | Sau xác nhận Cờ | Admin: "Đã xác nhận Cờ nguy hại và chuyển cho {họ tên}." / Cán bộ phụ trách: "Đã xác nhận Cờ nguy hại. 1 Nhiệm vụ đã thu hồi." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.hazard-removed` | Sau gỡ Cờ | "Đã gỡ Cờ nguy hại. Nhóm quay về luồng thường." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.hazard-closed` | Kết thúc xử lý nguy hại, kết luận "còn chất thải thông thường" | "Đã ghi Kết thúc xử lý nguy hại. Có thể giao Nhiệm vụ dọn phần còn lại." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.assigned` | Sau giao | Dạng "Đã giao N Nhiệm vụ.": "Đã giao 3 Nhiệm vụ." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.approved` | Duyệt, Nhóm chưa xong | Dạng "Đã duyệt Nhiệm vụ. Nhóm còn N Nhiệm vụ đang mở." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.completed` | Duyệt hoặc Kết thúc xử lý nguy hại làm Nhóm sang Đã xử lý xong | Dạng "Nhóm đã xử lý xong, đã báo kết quả cho N Người gửi.": "Nhóm đã xử lý xong, đã báo kết quả cho 3 Người gửi." | chốt | memlog 23/11 (đỉnh UJ-5) |
| `web.msg.returned` | Sau Trả lại | "Đã trả lại Nhiệm vụ cho {họ tên}." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.cancelled` | Sau Thu hồi | "Đã thu hồi Nhiệm vụ của {họ tên}." | chờ duyệt `[ASSUMPTION]` | — |
| `web.msg.saved` | Lưu Mức cuối, xác minh, Loại phản ánh, setting, tài khoản | Dạng "Đã lưu {việc}.": "Đã lưu Mức cuối." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.queue` | Hàng chờ rỗng | "Hàng chờ trống." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.todo` | Cần xử lý, cả ba khối rỗng | "Không còn việc cần xử lý." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.block` | Một khối của Cần xử lý rỗng | Dạng "Không có {tên khối}.": "Không có Minh chứng chờ nghiệm thu." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.groups` | Tất cả Nhóm, Nhóm của tôi | "Chưa có Nhóm nào." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.tasks` | Nhiệm vụ | "Chưa có Nhiệm vụ nào." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.hazard` | Nhóm nguy hại | "Không có Nhóm nguy hại." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.filter` | Mọi danh sách khi lọc rỗng | "Không có kết quả khớp bộ lọc." + `web.btn.clear-filter` | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.chart` | Tổng quan, không có số liệu | "Chưa có số liệu trong khoảng thời gian này." | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.map` | Bản đồ, không có điểm khớp | "Không có điểm nào khớp khoảng thời gian và bộ lọc." + `web.btn.clear-filter` | chờ duyệt `[ASSUMPTION]` | — |
| `web.empty.hidden` | Dữ liệu ẩn (Web-20) rỗng | "Không có dữ liệu đang ẩn." | chờ duyệt `[ASSUMPTION]` | — |

**Câu lỗi và lý do khóa** (Loại nguồn: chờ duyệt `[ASSUMPTION]`, trừ khi ghi khác).

| id | Tình huống | Câu | Hành động | Loại nguồn |
| --- | --- | --- | --- | --- |
| `web.err.login` | Sai tên đăng nhập hoặc mật khẩu (401) | `message` của backend, một câu cho cả hai trường hợp | Nhập lại | backend (Story 1.3) |
| `web.err.login-locked` | Sai 5 lần liên tiếp (`LOGIN_LOCKED`) | `message` của backend; khi không có: "Đăng nhập sai 5 lần liên tiếp. Thử lại sau 15 phút."; backend trả giờ mở lại thì dạng "Thử lại sau {giờ}." | Chờ 15 phút | chờ duyệt `[ASSUMPTION]` |
| `web.err.account-locked` | Tài khoản bị Admin khóa (`ACCOUNT_LOCKED`) | "Tài khoản đang bị khóa. Liên hệ Admin của phường." | — | chờ duyệt `[ASSUMPTION]` |
| `web.err.wrong-platform` | Tài khoản Cán bộ phòng ban đăng nhập web (`WRONG_PLATFORM`) | "Tài khoản Cán bộ phòng ban dùng app WRMS trên điện thoại, không đăng nhập trên web." | — | diễn đạt lại (FR-2; Story 1.3) |
| `web.err.session` | Hết phiên sau 8 giờ không hoạt động | "Phiên làm việc đã hết sau 8 giờ không hoạt động. Đăng nhập lại để tiếp tục; trang đang mở được giữ." | Đăng nhập | chờ duyệt `[ASSUMPTION]` |
| `web.err.forbidden` | 403 | "Tài khoản không có quyền mở trang này." | Về màn đầu | chờ duyệt `[ASSUMPTION]` |
| `web.err.not-found` | 404, gồm ngoài phạm vi | "Không tìm thấy mục này, hoặc mục không thuộc phạm vi của tài khoản." | Quay lại | chờ duyệt `[ASSUMPTION]` |
| `web.err.invalid-state` | 409 `INVALID_STATE` | "Nhóm vừa được người khác cập nhật. Trang đã tải lại trạng thái mới." (với Nhiệm vụ: "Nhiệm vụ vừa được…") | Xem lại rồi làm tiếp | chờ duyệt `[ASSUMPTION]` |
| `web.err.merged` | `GROUP_MERGED` | "Nhóm này đã được gộp vào Nhóm khác." + liên kết tới Nhóm đích | Mở Nhóm đích | chờ duyệt `[ASSUMPTION]` |
| `web.err.partial-assign` | Giao lỗi một phần | Dạng "Đã giao N/M Nhiệm vụ. Dòng lỗi ghi lý do bên cạnh.": "Đã giao 2/3 Nhiệm vụ…" | Giao lại các dòng lỗi | chờ duyệt `[ASSUMPTION]` |
| `web.err.geo-denied` | Trình duyệt bị từ chối quyền vị trí | "Chưa lấy được vị trí. Ảnh hiện trường cần có vị trí. Chrome: bấm biểu tượng bên trái địa chỉ trang → Quyền → Vị trí. Safari: bấm aA → Cài đặt trang web → Vị trí. Cho phép rồi chụp lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10; đường đi cài đặt kiểm trên máy thật) |
| `web.err.geo-timeout` | Không lấy được vị trí sau khoảng 15 giây (`TIMEOUT`, `POSITION_UNAVAILABLE`) | "Chưa lấy được vị trí. Ra chỗ thoáng hơn rồi lấy lại." | `web.btn.geo-retry` | chờ duyệt `[ASSUMPTION]` |
| `web.err.camera-blocked` | Trình duyệt chặn máy ảnh | "Trình duyệt đang chặn máy ảnh của WRMS. Chrome: bấm biểu tượng bên trái địa chỉ trang → Quyền → Máy ảnh. Safari: bấm aA → Cài đặt trang web → Máy ảnh. Cho phép rồi bấm Chụp ảnh lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10; đường đi cài đặt kiểm trên máy thật) |
| `web.err.need-photo` | Bước bắt buộc ảnh mới mà chưa có ảnh (Kết thúc xử lý nguy hại; gỡ Cờ khi cần ảnh mới) | "Chụp ít nhất một ảnh tại hiện trường." | Chụp ảnh | chờ duyệt `[ASSUMPTION]` |
| `web.err.photo-no-location` | Ảnh chưa có vị trí ở bước bắt buộc vị trí | "Ảnh chưa có vị trí. Cho phép vị trí rồi chụp lại." | Chụp lại | chờ duyệt `[ASSUMPTION]` (W10) |
| `web.err.need-conclusion` | Bấm ghi Kết thúc xử lý nguy hại khi chưa chọn kết luận | "Chọn kết luận: hiện trường sạch hoặc còn chất thải thông thường." | Chọn kết luận | chờ duyệt `[ASSUMPTION]`; hai kết luận nguyên văn PRD (FR-55) |
| `web.err.need-assignee` | Bấm giao khi dòng đang chọn chưa có Người nhận hoặc Nhóm xử lý | Dạng "Chọn Người nhận cho {Đơn vị}.": "Chọn Người nhận cho Phòng Văn hóa - Xã hội." | Chọn người | chờ duyệt `[ASSUMPTION]` |
| `web.err.need-deadline` | Bấm giao khi dòng đang chọn chưa có Hạn chót | Dạng "Chọn Hạn chót cho {Đơn vị}." | Chọn Hạn chót | chờ duyệt `[ASSUMPTION]` |
| `web.err.deadline-past` | Hạn chót không ở tương lai (giao, Giao lại, Đổi Hạn chót, gỡ Cờ) | "Hạn chót phải sau thời điểm hiện tại." | Sửa Hạn chót | chờ duyệt `[ASSUMPTION]` |
| `web.err.form-summary` | Bấm gửi khi có từ hai chỗ lỗi (biểu mẫu, `web-routing-table`) | Dạng "Còn N chỗ cần sửa trước khi {việc}.": "Còn 2 chỗ cần sửa trước khi giao." | Tiêu điểm tới chỗ đầu tiên | chờ duyệt `[ASSUMPTION]` |
| `web.err.need-officer` | Bấm nút ghi ở hộp chọn Cán bộ phường khi chưa chọn ai | "Chọn một Cán bộ phường." | Chọn người | chờ duyệt `[ASSUMPTION]` |
| `web.err.required-reason` | Ô Lý do trống (Từ chối Phản ánh, Thu hồi, Trả lại, Gắn Cờ, Gỡ Cờ) | Dạng "Nhập lý do. {Người đọc} sẽ đọc nguyên văn.": "Nhập lý do. Người gửi sẽ đọc nguyên văn." (Thu hồi, Trả lại: "Người nhận"; Gắn Cờ, Gỡ Cờ: câu "Nhập lý do.") | Nhập lý do | chờ duyệt `[ASSUMPTION]` |
| `web.err.required-note` | Ô Ghi chú bắt buộc trống (`web.modal.ext-result`) | "Nhập ghi chú kết quả của Đơn vị." | Nhập ghi chú | chờ duyệt `[ASSUMPTION]` |
| `web.err.password-rule` | Mật khẩu mới chưa đạt quy tắc | "Mật khẩu mới cần ít nhất 8 ký tự và khác mật khẩu hiện tại." | Nhập lại | chờ duyệt `[ASSUMPTION]` (Story 1.3 đang hiểu) |
| `web.err.password-mismatch` | Ô nhập lại không khớp mật khẩu mới | "Hai lần nhập mật khẩu mới chưa khớp." | Nhập lại | chờ duyệt `[ASSUMPTION]` |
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
| `web.btn.logout` | "Đăng xuất" | Menu tài khoản; Web-3 | chờ duyệt `[ASSUMPTION]` |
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
| `web.btn.session-continue` | "Tiếp tục làm việc" | `web.session.warn` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.chart-table` | "Xem dạng bảng" / "Xem dạng biểu đồ" | `web-chart` | chờ duyệt `[ASSUMPTION]` |
| `web.btn.reveal` | "Mở lại dữ liệu đang ẩn" | Chi tiết Phản ánh (Admin) | nguyên văn Story 11.8 |
| `web.btn.export` | "Xuất CSV" | Web-21 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.account-create` | "Tạo tài khoản…" | Web-15 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.notify-on` | "Bật thông báo" / liên kết "Để sau" | `web.band.invite`; Web-3 | chờ duyệt `[ASSUMPTION]` |
| `web.btn.cancel` | "Hủy" | Mọi `web-modal` | spine |
| `web.btn.clear-filter` | "Bỏ lọc" | Lọc rỗng | chờ duyệt `[ASSUMPTION]` |
| `web.link.view` | "Xem" | `web-alert-band` | chờ duyệt `[ASSUMPTION]`; W-Mật độ |
| `web.notif.see-all` | "Xem tất cả" | `web-notification-popover` | chốt (memlog 23/11) |
| `web.link.back` | Dạng "Quay lại {tên danh sách}": "Quay lại Nhiệm vụ" | `web-page-header` | chờ duyệt `[ASSUMPTION]` |

**Nhãn đọc Web** (Loại nguồn: spine, trừ khi ghi khác).

| id | Điều khiển hoặc vùng | Nhãn đọc | Loại nguồn |
| --- | --- | --- | --- |
| `web.sr.band` | `web-alert-band` (`region`) | "Cảnh báo đỏ" | spine |
| `web.sr.band-link` | Liên kết Xem của dải | "Xem Nhóm Rác tồn đọng" / "Xem 3 Nhóm nguy hại chờ xác nhận" | spine |
| `web.sr.skip` | Liên kết bỏ qua | "Tới nội dung chính" | spine |
| `web.sr.nav` | Sider (`nav`) | "Menu chính" | spine |
| `web.sr.menu-collapse` | Nút thu gọn Sider | "Thu gọn menu" / "Mở rộng menu" | spine |
| `web.sr.menu-open` | Nút menu dưới 768px | "Mở menu" | spine |
| `web.sr.badge` | Huy hiệu Hàng chờ | "Hàng chờ, 6 Nhóm" | spine |
| `web.sr.bell` | Chuông | "Thông báo, 3 chưa đọc" | spine |
| `web.sr.split-list` | Danh sách Hàng chờ (`listbox`) | "Nhóm trong Hàng chờ, 6 Nhóm" | spine |
| `web.sr.queue-left` | Sau khi một Nhóm rời Hàng chờ (`role="status"`), một câu duy nhất | Dạng "{câu thành công của lệnh} Còn N Nhóm. Đang chọn: {Loại phản ánh}.": "Đã tiếp nhận và chuyển cho {họ tên}. Còn 5 Nhóm. Đang chọn: Cống, mương tắc." | spine |
| `web.sr.sort` | Nút sắp ở tiêu đề cột | "Sắp theo Hạn chót"; chiều sắp đọc qua `aria-sort` | spine |
| `web.sr.table-result` | Sau lọc, sắp, đổi trang (`role="status"`) | "12 Nhiệm vụ, trang 1 trên 1" | spine |
| `web.sr.pagination` | `nav` của phân trang | "Phân trang" | spine |
| `web.sr.chip` | Chip lọc (`checkbox`) | Bắt đầu bằng chữ nhìn thấy: "Chưa đọc 2, lọc Nhiệm vụ" | spine |
| `web.sr.routing-cell` | Ô trong dòng `web-routing-table` | "Chọn Phòng Văn hóa - Xã hội để giao" / "Chủ trì: Phòng Văn hóa - Xã hội" / "Người nhận cho Phòng Văn hóa - Xã hội" / "Hạn chót cho Phòng Văn hóa - Xã hội" | spine |
| `web.sr.action-panel` | `web-action-panel` (`region`) | "Việc cần làm"; Lãnh đạo: "Theo dõi" | spine |
| `web.sr.photo` | Ảnh ở khung chi tiết Hàng chờ và Chi tiết Nhóm | "Ảnh 1 trên 3 của Phản ánh đại diện, 14/11/2026 · 06:40" | spine |
| `web.sr.stat` | `web-stat-card` (liên kết) | "12 Nhóm Đang xử lý, tháng 11. Mở danh sách" | spine |
| `web.sr.compare` | Ảnh và nút ở `web-compare` | Ảnh: "Trước xử lý, ảnh 1 trên 3, 14/11/2026 · 06:40"; nút "Ảnh trước đó", "Ảnh tiếp theo" | spine |
| `web.sr.chart` | Bảng số liệu thay thế của `web-chart` | Ví dụ "Tỷ lệ đúng hạn theo Đơn vị xử lý: Phòng Kinh tế, Hạ tầng và Đô thị 82%; Phòng Văn hóa - Xã hội 90%" | spine |
| `web.sr.map` | `web-map` | "Bản đồ điểm nóng, 24 điểm. Danh sách điểm ở dưới bản đồ." | spine |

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

### Web

Câu hỏi của phần Web, dùng chung số W với `DESIGN.md` (memlog 23/11). Cột "Chặn mục nào": tiểu mục Web sẽ đổi khi có câu trả lời. Nguồn: danh sách **Nguồn** cuối mục.

| # | Câu hỏi | Chủ | Chặn mục nào |
| --- | --- | --- | --- |
| W1 | Trang "Cần xử lý" rộng hơn nghĩa FR-34 / Story 9.8 (thêm Nhóm mới, Chờ nghiệm thu). Story 9.8 có đổi theo, hay khối FR-34 cần tên riêng? | Epics (9.8) | Web: Information Architecture (Web-8); State Patterns (Cần xử lý); Copy Deck (`web.todo.blocks`) |
| W2 | Chu kỳ hỏi danh sách Cờ `PENDING` cho dải Cảnh báo đỏ (setting chưa có giá trị) | Epics 12.11 | Web: Component Patterns (`web-alert-band`); Interaction Primitives (Cảnh báo đỏ); Responsive & Platform |
| W3 | **Đã chốt 23/11:** làm reflow cho mọi vai trò theo cùng điểm ngắt (từ 1200px máy tính, 768–1199px một cột, dưới 768px một cột hẹp); Hàng chờ dưới 1200px thành danh sách mở Chi tiết Nhóm; bảng Quản trị cuộn ngang trong khung bảng, trang không cuộn ngang. Không cam kết trải nghiệm điện thoại cho Admin và Lãnh đạo. Giữ số để tham chiếu cũ còn đúng | Đội dự án (đã trả lời) | Không còn chặn. Đã áp: Accessibility Floor (mức chuẩn, reflow); Responsive & Platform; `web-split-view`; `web-table`; `web-mobile-shell` |
| W4 | Tiêu chí chọn Cán bộ phường khi tiếp nhận (PRD §14 câu 47); hiện chỉ hiện số Nhóm đang mở | PRD | Web: `web-modal` (hộp chọn Cán bộ phường); Interaction Primitives (Tiếp nhận và chuyển); Key Flows UJ-2 |
| W5 | Đóng Nhóm đã Received mà không cần xử lý (PRD §14 câu 16): chưa có nút | PRD | Web: State Patterns (Chi tiết Nhóm theo trạng thái, Đã tiếp nhận) |
| W6 | Hạn đọc 4 giờ theo đồng hồ hay giờ làm việc (câu 33), ảnh hưởng nhãn "quá hạn đọc" | PRD | Web: State Patterns (Nhiệm vụ); Voice and Tone (chuỗi nguyên văn); Key Flows UJ-10 |
| W7 | Một người giữ cả Admin và Cán bộ phường (câu 46): chưa thiết kế đổi vai trò | PRD | Web: Foundation (vai trò); Information Architecture (menu theo vai trò) |
| W8 | Route Lãnh đạo xem Hàng chờ và Nhóm nguy hại là giả định (chot quyết định 35) | Kiến trúc | Web: Foundation (Lãnh đạo); Information Architecture (Web-4, Web-11) |
| W9 | Chặn tiếp nhận khi còn Đề xuất gom chờ duyệt (epics 4.x hiểu) | Epics | Web: State Patterns (Hàng chờ); Interaction Primitives (Tiếp nhận và chuyển); Copy Deck (`web.lock.merge-pending-receive`) |
| W10 | Ảnh `capture` trên web: thời điểm là lúc tải lên, vị trí từ Geolocation trình duyệt; từ chối Geolocation thì cho gửi không? Khi trình duyệt chặn máy ảnh, có cho chọn ảnh từ thư viện ở hai bước đòi ảnh chụp trực tiếp (gỡ Cờ, Kết thúc xử lý nguy hại) không? Spine chưa cho (chạm nghiệp vụ) | PRD (NFR-7), kiến trúc | Web: Interaction Primitives (Chụp ảnh trên điện thoại); State Patterns (ảnh chụp trên điện thoại); Responsive & Platform |
| W11 | Danh sách chỉ số dashboard và thư viện biểu đồ (epics 10.8 Cần chốt) | Epics, đội dự án | Web: Information Architecture (Web-13); Component Patterns (`web-chart`); Key Flows (Dashboard và Bản đồ) |
| W12 | Nhãn trạng thái Web (Voice and Tone, tiểu mục Web) chờ chủ dự án duyệt; Declined đề xuất đổi thành "Người nhận từ chối" để không lẫn "Đã từ chối" | Chủ dự án | Web: Voice and Tone (hai bảng nhãn); Copy Deck |
| W13 | Gợi ý sửa Loại theo Nhãn ảnh có thể phải ẩn nếu sai nhiều (câu 30) | PRD | Web: State Patterns (Chi tiết Nhóm, bước Loại phản ánh); Key Flows UJ-2 #4 |
| W14 | Lãnh đạo không thấy dải Cảnh báo đỏ và không có thông báo (FR-61 giả định, câu 33) | PRD | Web: Foundation (thông báo theo vai trò); Component Patterns (`web-alert-band`) |
| W15 | Nhóm nguy hại: spine cho giao dòng phối hợp ngoài hệ thống trong `web-routing-table` (đọc FR-53 "không giao Nhiệm vụ nội bộ"), chỉ khóa Đơn vị trong hệ thống. Story 12.14 "Cần chốt" 1 chưa chốt điểm này. Giữ cách này, hay khóa cả dòng ngoài hệ thống? | Epics (12.14), PRD (FR-53) | Web: Component Patterns (`web-routing-table`, Trạng thái); Key Flows UJ-9 #5 |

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
