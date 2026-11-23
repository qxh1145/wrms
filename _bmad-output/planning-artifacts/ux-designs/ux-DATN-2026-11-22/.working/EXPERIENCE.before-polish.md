---
name: WRMS Mini App Người dân
status: draft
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
>
> **Tham chiếu hình.**
> - **Figma** ([file Figma](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC)): ba section [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) (13 frame), [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423) (12 frame), [Kiểm reflow 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2) (3 frame); hai trang [Foundations](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-2) (biến, kiểu chữ, icon) và [Components](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=2-3) (component).
> - **`wireframes/`**: [`ia-2026-11-22.excalidraw`](wireframes/ia-2026-11-22.excalidraw) minh họa sơ đồ IA (bốn tab, hai ngăn xếp, yếu tố xuyên suốt); [`flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw) minh họa wireframe luồng gửi và theo dõi phản ánh. Cả hai là low-fi, vẽ trước các quyết định 23/11, chưa kiểm bằng mắt.
> - **`mockups/`**: [`directions-mini-app.html`](mockups/directions-mini-app.html), chỉ hướng B "Giấy kem" (lớp `.dir-b`) được chọn; hướng A, C, D là phương án bị loại.
> - Figma dùng Inter làm font đại diện; app thật dùng font hệ thống.
>
> Link frame đặt tại mục dùng nó (§ Information Architecture, § State Patterns, § Key Flows, § Responsive & Platform); hình component ở `DESIGN.md` § Components. Câu chữ trong ngoặc vuông ở wireframe là nháp, câu chữ chốt ở § Voice and Tone.

## Foundation

- **Bề mặt:** Zalo Mini App, chạy trong webview của Zalo trên điện thoại, chỉ cho Người dân (`RESIDENT`). Không có app riêng, không có web cho Người dân.
- **Thư viện:** zmp-ui 1.11 trên React 18.2, Vite 5.4; zmp-sdk 2.53 cho API của Zalo (`getAccessToken`, `getPhoneNumber`, `getLocation`, `chooseImage`, `nativeStorage`). Mọi lời gọi zmp-sdk nằm trong `apps/mini-app/src/zalo`. Icon từ một bộ mã nguồn mở MIT/ISC (ví dụ Lucide), chỉ nhúng icon dùng tới.
- **Nhận diện hình ảnh:** [`DESIGN.md`](DESIGN.md). Spine này chỉ đặc tả phần hành vi lệch khỏi mặc định của zmp-ui; component nào không nêu thì giữ hành vi zmp-ui.
- **Phiên:** vào ngầm bằng tài khoản Zalo (`getAccessToken`, backend gọi Zalo Graph). Không màn đăng nhập, không mật khẩu, không SMS. Mất token hoặc backend trả 401 thì đăng nhập lại ngầm.
- **Ngôn ngữ:** chỉ tiếng Việt. Giờ hiển thị theo giờ Việt Nam.
- **Thông báo:** không có thông báo đẩy ở v1. Người dân thấy thông báo khi mở Mini App.
- **Chế độ màu:** chỉ light mode.

## Information Architecture

> **Hình:** [`wireframes/ia-2026-11-22.excalidraw`](wireframes/ia-2026-11-22.excalidraw) — hàng bốn tab (Trang chủ, Phản ánh của tôi, Thông báo, Hồ sơ; nhãn tab thứ hai đã chốt là "Phản ánh"), khối "Chồng luồng gửi (từ Trang chủ)", khối "Chồng chi tiết (từ Trang chủ, Phản ánh của tôi hoặc Thông báo)", khối "Yếu tố xuyên suốt" (Bản nháp khi mất mạng, Chặn ngoài ranh giới phường, Lỗi tải ảnh từng ảnh). Sơ đồ vẽ trước các quyết định ngày 23/11; chỗ lệch ghi ở cuối mục.

Mười ba màn (cột Figma: frame tương ứng trong [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) và [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423)). Nhãn tab thứ hai là "Phản ánh", tiêu đề màn 9 vẫn là "Phản ánh của tôi". Bốn màn cấp 1 nằm trên thanh tab dưới; chín màn còn lại xếp chồng lên trên và **ẩn thanh tab**. Đăng ký lần đầu gồm hai màn 2a và 2b.

| # | Màn | Loại | Tới từ | Nội dung chính | Thanh tab | Hành trình | Figma |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Trang chủ tổng hợp | Cấp 1 | Mở Mini App; tab | Tiêu đề lớn "WRMS · Phường Hòa Xuân", nút Gửi phản ánh, dòng bản nháp chưa gửi, dòng số thông báo chưa đọc, vài phản ánh gần nhất kèm chip trạng thái (mock vẽ ba) | Hiện | UJ-1 #2, #9; 1a; 1b; 1c | [01](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-215) |
| 2a | Đăng ký lần đầu · Số điện thoại | Xếp chồng | Chạm Gửi phản ánh khi chưa đăng ký; nút ở Hồ sơ; đổi số ở Hồ sơ | Vì sao cần số điện thoại; nút Chia sẻ số điện thoại qua Zalo (hoặc ô nhập số khi `SELF_ENTRY`) | Ẩn | 1a; 1e | [04](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-218) |
| 2b | Đăng ký lần đầu · Đồng ý | Xếp chồng | 2a sau khi Zalo cho phép; B4 khi nội dung đồng ý đổi phiên bản | Số đã nhận (khi đã có), tóm tắt đồng ý ba dòng, chi tiết gập mở, nút Tôi đồng ý | Ẩn | 1a; UJ-1 #7 | [05](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-219) |
| 3 | Gửi — B1 Loại phản ánh | Xếp chồng | Chạm Gửi phản ánh khi đã đăng ký; sau 2b | 5 Lĩnh vực, Loại phản ánh, khối lưu ý an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #3; UJ-8; UJ-9 | [06](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-220) |
| 4 | Gửi — B2 Ảnh và mô tả | Xếp chồng | B1 | 1-5 ảnh, mô tả tùy chọn, dòng nhắc an toàn (Lĩnh vực thí điểm) | Ẩn | UJ-1 #4-5 | [07](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-221) |
| 5 | Gửi — B3 Vị trí | Xếp chồng | B2 | Bản đồ, ghim, ranh giới phường, nút điều khiển ghim, nguồn vị trí | Ẩn | UJ-1 #6 + edge | [09](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-223) |
| 6 | Gửi — B4 Xem lại và gửi | Xếp chồng | B3; dòng bản nháp ở Trang chủ | Bốn dòng xem lại (Loại phản ánh, Ảnh, Mô tả, Vị trí); nút Gửi | Ẩn | UJ-1 #7; 1b | [11](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-225) |
| 7 | Xác nhận đã nhận | Xếp chồng (cuối luồng) | Gửi thành công | Chip Đã gửi, thời điểm gửi, địa chỉ đọc từ tọa độ | Ẩn | UJ-1 #8; 1b | [13](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-227) |
| 8 | Thông báo | Cấp 1 | Tab; dòng chưa đọc ở Trang chủ | Danh sách thông báo, mới nhất trước, dấu chưa đọc (FR-32, FR-44) | Hiện | UJ-1 #9; UJ-8; UJ-9; 1d | [20](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-424) |
| 9 | Phản ánh của tôi | Cấp 1 | Tab; "Xem tất cả" ở Trang chủ | Mọi phản ánh của chính mình, mới nhất trước (FR-31) | Hiện | 1c | [21](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-493) |
| 10 | Chi tiết phản ánh | Xếp chồng | Dòng ở Trang chủ, Phản ánh của tôi, Thông báo; "Xem phản ánh này" ở Xác nhận | Chip trạng thái, ảnh, dòng thời gian, cặp ảnh trước/sau, khối chấm sao, lý do, Ngoài thẩm quyền, nguy hại, Yêu cầu bổ sung | Ẩn | UJ-1 #10; 1c; 1d; UJ-8; UJ-9 | [22](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-634) |
| 11 | Trả lời Yêu cầu bổ sung | Xếp chồng | Nút "Trả lời" ở Chi tiết, chỉ khi có yêu cầu đang mở | Nội dung yêu cầu, ô chữ, ảnh (FR-21, thuộc danh sách cắt được khi trễ) | Ẩn | 1d | [26](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1125) |
| 12 | Hồ sơ | Cấp 1 | Tab | Họ tên (sửa tại chỗ), số điện thoại, mục Cỡ chữ (khi bật); trạng thái chưa đăng ký | Hiện | 1a; 1e | [30](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1465) |

**Đường đi.**

- Mở Mini App → đăng nhập ngầm (Trang chủ hiện ngay, khu phản ánh gần đây chờ) → Trang chủ.
- Trang chủ → Gửi phản ánh → (chưa đăng ký) 2a → 2b → B1 → B2 → B3 → B4 → Gửi → Xác nhận đã nhận → Về Trang chủ, hoặc Xem phản ánh này → Chi tiết.
- Thông báo → chạm một dòng → Chi tiết (thông báo được đánh dấu đã đọc).
- Phản ánh của tôi → chạm một dòng → Chi tiết → Trả lời → Trả lời Yêu cầu bổ sung → Chi tiết.
- Hồ sơ (chưa đăng ký) → nút mở 2a → 2b → Hồ sơ.
- Hồ sơ (đã đăng ký) → Đổi số điện thoại → 2a → Hồ sơ (không qua 2b khi nội dung đồng ý chưa đổi phiên bản) `[ASSUMPTION]`.

**Quy tắc ngăn xếp.** Một ngăn xếp cho luồng gửi, một cho Chi tiết. Không mở màn xếp chồng trên Sheet hay Modal. 2b mở từ B4 (hỏi lại đồng ý) là màn xếp chồng trong luồng gửi; đồng ý xong về B4. Sau Xác nhận đã nhận, luồng gửi bị xóa khỏi ngăn xếp: nút quay lại đưa về Trang chủ, không về B4 `[ASSUMPTION]`.

**Lệch so với hình, spine thắng:**

- Đánh giá sao là một khối trong Chi tiết, không phải màn riêng (sơ đồ IA vẽ riêng).
- Đăng ký lần đầu là hai màn, không có ô họ tên (wireframe vẽ một khung "Đăng ký lần đầu"; quyết định 23/11, khớp `epics.md` Story 1.9).
- Thanh tab ẩn ở Xác nhận đã nhận (wireframe vẽ có; frame Figma 13 không có tab).
- Nhãn tab thứ hai là "Phản ánh" (sơ đồ vẽ "Phản ánh của tôi").
- Chân wizard chỉ có nút Tiếp hoặc Gửi; quay lại bằng nút trên thanh đầu trang (wireframe B2-B4 vẽ thêm nút Quay lại ở chân).
- Nút gọi ghi số kèm chức năng và xếp một cột (wireframe "Gọi 115", "Gọi 114" cạnh nhau).
- Chi tiết Ngoài thẩm quyền dùng câu cố định không xưng hô (wireframe "Bạn có thể liên hệ 1022").
- Nhãn "Bị từ chối", "Lý do từ chối" trong wireframe thay bằng "Không được tiếp nhận", "Lý do".

## Voice and Tone

Câu chữ. Giọng thương hiệu nằm ở `DESIGN.md` § Brand & Style.

**Không xưng hô.** Không "bạn", "chị", "anh", "quý khách", không chào bằng tên. Câu trung tính, chủ ngữ là phản ánh hoặc phường. Ví dụ: "Phản ánh đã được xử lý xong."

**Thuật ngữ** giữ nguyên văn PRD §4: Phản ánh, Loại phản ánh, Lĩnh vực, Yêu cầu bổ sung, Khu vực, Chất thải nguy hại. Văn bản giao diện viết đủ "Loại phản ánh"; "B1 Loại phản ánh" là tên màn. Tên Lĩnh vực và Loại phản ánh lấy từ danh mục (`GET /resident/categories`), không viết cứng. Danh mục trả tên hiển thị đầy đủ, khác tên ngắn của PRD §4: ví dụ Lĩnh vực "Rác và vệ sinh môi trường" hiển thị "Rác thải và vệ sinh môi trường" (ánh xạ ở `.working/source-digest.md` §5.2).

**Tiêu đề và câu chốt** (quyết định của người dùng ngày 23/11):

| Chỗ | Câu |
| --- | --- |
| Trang chủ, tiêu đề lớn | "WRMS · Phường Hòa Xuân" |
| Trang chủ, phụ đề nút Gửi phản ánh | "Rác, nước, mùi hôi, tiếng ồn" `[ASSUMPTION]` |
| Thanh tab dưới, bốn nhãn | "Trang chủ" / "Phản ánh" / "Thông báo" / "Hồ sơ"; tiêu đề màn thứ hai vẫn "Phản ánh của tôi" |
| Nút gọi (nhãn nhìn thấy, cũng là nhãn đọc màn hình) | "Gọi 115 · Cấp cứu" / "Gọi 114 · Cứu nạn, cứu hộ" / "Gọi 1022 · Tổng đài thành phố" |
| Hồ sơ, mục Cỡ chữ | Tiêu đề "Cỡ chữ"; ba lựa chọn "Chuẩn", "Lớn", "Rất lớn" |

**Nhãn trạng thái** (chốt; Người dân không bao giờ thấy enum tiếng Anh). Icon của từng nhãn ở `DESIGN.md` § Components, Chip trạng thái.

| Trạng thái (PRD §4.1) | Enum | Nhãn trong Mini App | Màu |
| --- | --- | --- | --- |
| Submitted | `SUBMITTED` | Đã gửi | `{colors.status-submitted}` |
| Received | `RECEIVED` | Đã tiếp nhận | `{colors.status-received}` |
| In Progress ([Figma 24](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-873)) | `IN_PROGRESS` | Đang xử lý | `{colors.status-in-progress}` |
| Completed ([Figma 22](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-634), đã chấm sao [23](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-779)) | `COMPLETED` | Đã xử lý xong | `{colors.status-completed}` |
| Rejected ([Figma 27](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1164)) | `REJECTED` | Không được tiếp nhận | `{colors.status-rejected}` |
| Closed ([Figma 28](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1243)) | `CLOSED` | Ngoài thẩm quyền | `{colors.status-closed}` |
| Có Yêu cầu bổ sung đang mở ([Figma 25](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-959)) | — | Cần bổ sung thông tin | `{colors.warning}` |

"Cần bổ sung thông tin" thay chip của Received hoặc In Progress khi phản ánh có Yêu cầu bổ sung đang mở; dòng thời gian vẫn ghi trạng thái thật. Nhãn nháp "Bị từ chối" trong mock và wireframe bị thay bằng "Không được tiếp nhận".

**Chuỗi nguyên văn từ PRD** (không sửa chữ):

| Chỗ | Chuỗi | Nguồn |
| --- | --- | --- |
| Chi tiết, Closed | "Ngoài thẩm quyền của phường", ghi chú của cán bộ nếu có, và tổng đài 1022 của thành phố | `prd.md` FR-31 |
| Chi tiết và danh sách, Cờ nguy hại Đã xác nhận | "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng", lời khuyên an toàn (không tự tiếp xúc, không tự thu dọn), số 115 (cấp cứu) và 114 (cứu nạn, cứu hộ) | `prd.md` FR-31; `epics.md` Story 12.21 |

**Diễn đạt lại từ PRD** (FR-6 là mô tả, không phải chuỗi giao diện):

| Chỗ | Câu | Nguồn ý |
| --- | --- | --- |
| B1, khối lưu ý an toàn (Lĩnh vực thí điểm) | Tiêu đề "Lưu ý an toàn"; ba dòng: "Thấy kim tiêm, hóa chất, pin, ắc quy thì không chạm vào." / "Chụp từ xa." / "Không tự thu dọn." | `prd.md` FR-6 |
| B2, dòng nhắc trên ô Thêm ảnh (Lĩnh vực thí điểm) | "Không chạm, chụp từ xa, không tự thu dọn." | `prd.md` FR-6 |

**Câu chữ màn và trạng thái** (`[ASSUMPTION]`, chờ duyệt):

| Chỗ | Câu |
| --- | --- |
| Thanh tiến độ | "Bước 1/4 · Chọn loại phản ánh" / "Bước 2/4 · Ảnh và mô tả" / "Bước 3/4 · Vị trí" / "Bước 4/4 · Xem lại và gửi" |
| 2a, tiêu đề và thân | "Vì sao cần số điện thoại" / "Cán bộ phường dùng số này để liên hệ khi cần làm rõ phản ánh. Số không dùng cho việc khác và không gửi ra ngoài UBND phường." |
| 2b, tiêu đề | "Đồng ý xử lý dữ liệu" |
| 2b, tóm tắt ba dòng | Xem § Quyền riêng tư và đồng ý |
| 2b, dòng gập mở | "Xem đầy đủ nội dung" / khi mở: "Thu gọn" |
| B3, nguồn vị trí | "Vị trí lấy từ: định vị điện thoại" / "Vị trí lấy từ: vị trí trong ảnh" / "Vị trí lấy từ: chấm trên bản đồ"; thêm ", sai số khoảng N m" khi nguồn có trả sai số |
| B3, sau khi đặt hoặc dời ghim (đọc qua vùng live) | "Ghim ở trong phường Hòa Xuân." hoặc "Ghim nằm ngoài phường Hòa Xuân.", kèm dòng nguồn |
| B3, chưa có vị trí | "Chạm bản đồ để ghim vị trí." |
| Xác nhận đã nhận, tiêu đề | "Đã nhận phản ánh" (thay nháp "Đã nhận phản ánh của bạn") |
| Xác nhận đã nhận, thân | "Phường đã ghi nhận phản ánh. Không cần chờ phân loại." và "Theo dõi tiến độ ở tab Phản ánh và Thông báo." |
| B4, trên nút Gửi | "Sau khi gửi không sửa hay rút lại được." |
| B4, nội dung đồng ý đổi phiên bản | "Nội dung đồng ý vừa được cập nhật. Chạm Gửi để xem và đồng ý trước khi gửi." |
| Trang chủ, nút Gửi khi đăng nhập ngầm chưa xong | Phụ đề đổi "Đang kết nối với Zalo..." |
| Trang chủ, thông báo | "2 thông báo chưa đọc" (thay nháp "Bạn có 2 thông báo chưa đọc") |
| Trang chủ, bản nháp | "1 bản nháp chưa gửi" + liên kết "Mở lại" |
| Trang chủ, rỗng | "Chưa có phản ánh nào." |
| Thông báo, rỗng | "Chưa có thông báo." |
| B2, sau khi bỏ ảnh | `snackbar` "Đã bỏ ảnh 2." + nút "Hoàn tác" |
| Chi tiết, chấm sao | Tiêu đề "Đánh giá kết quả xử lý"; dòng phụ "Chỉ đánh giá một lần, không bắt buộc." (thay "Bạn thấy kết quả xử lý thế nào?") |
| Chi tiết, đã chấm | "Đã đánh giá 4/5 sao" |
| Chi tiết, chú thích ảnh | "Ảnh lúc gửi" / "Ảnh sau xử lý" (thay "Ảnh chị Lan chụp") |
| Chi tiết, Closed | "Việc này không thuộc thẩm quyền của phường. Gọi 1022, tổng đài của thành phố, để được hướng dẫn." (câu cố định, đứng trước ghi chú cán bộ) |
| Chi tiết, Closed và Rejected | "Phản ánh đã đóng, không mở lại." |
| Chi tiết, Yêu cầu bổ sung | Tiêu đề "Cán bộ cần thêm thông tin"; nội dung yêu cầu nguyên văn |
| Chi tiết, đã trả lời Yêu cầu bổ sung | "Đã trả lời · 14/11/2026 · 16:05" |
| Chi tiết, khối nguy hại (nhãn đọc màn hình của vùng) | "Cảnh báo chất thải nguy hại" |
| Dưới nhóm nút gọi | "Không mở được trình gọi thì bấm số trên điện thoại: 115, 114." (hoặc "1022") |

**Thông báo** do server dựng câu lúc đọc (`epics.md` Story 9.1, 9.3); Mini App chỉ hiển thị tiêu đề và nội dung server trả. Câu của server theo cùng quy tắc: không xưng hô, nêu tên Loại phản ánh trong ngoặc kép, dùng đúng nhãn trạng thái ở bảng trên. Ví dụ: `Phản ánh "Đổ rác, xà bần trái phép" đã chuyển sang Đang xử lý.` Không có tên cán bộ, tên Đơn vị xử lý hay nội dung Nhiệm vụ (`prd.md` FR-31).

**Câu lỗi.** Nói việc gì xảy ra, cái gì còn giữ, làm gì tiếp. Khi server trả `message`, hiển thị nguyên văn `message`. Không hiện mã lỗi, không câu "Đã xảy ra lỗi" trơn, không dấu chấm than. Không dùng từ "ranh giới" trong câu cho Người dân; nói "trong phường Hòa Xuân".

| Tình huống | Câu (`[ASSUMPTION]` trừ khi ghi nguồn) | Hành động |
| --- | --- | --- |
| Mất mạng khi gửi | "Không có kết nối mạng. Phản ánh đã được giữ làm bản nháp trên máy." Kèm danh sách phần đã giữ và "Ảnh chưa tải lên phải chọn lại." | Gửi lại; Về Trang chủ |
| Một ảnh tải lỗi | "Ảnh 3 chưa tải lên được." (kèm `message` server nếu có, `epics.md` Story 2.2) | Thử lại; Bỏ ảnh |
| Đủ số ảnh tối đa | "Đã đủ 5 ảnh, mức tối đa cho một phản ánh." | — |
| Chưa có ảnh | "Cần ít nhất 1 ảnh, kể cả với tiếng ồn và mùi hôi." | — |
| Từ chối quyền ảnh (`chooseImage`) | "Chưa có quyền dùng máy ảnh và thư viện ảnh. Cần ít nhất 1 ảnh để gửi phản ánh." | Thử lại |
| Ảnh hết hạn giữ (`UPLOAD_EXPIRED`) | "Ảnh tải lên đã quá thời hạn giữ. Cần chọn lại ảnh; Loại phản ánh, mô tả và vị trí vẫn được giữ." | Tải lại ảnh còn trên máy; Chọn lại |
| Chưa chọn Loại phản ánh | "Cần chọn Loại phản ánh." | — |
| Vị trí ngoài phường (kiểm trên máy) | "Vị trí này nằm ngoài phường Hòa Xuân. Phản ánh chưa gửi được từ đây. Chạm vào bản đồ trong phường Hòa Xuân để chuyển ghim." Khi server trả `OUT_OF_BOUNDARY`, hiện `message` của server. | Chạm bản đồ; Dịch ghim |
| Bản đồ không tải được | "Bản đồ chưa tải được." | Thử lại |
| Bản đồ lỗi, đã có GPS hoặc EXIF | "Bản đồ không hiển thị được. Vị trí lấy từ định vị điện thoại." (hoặc "từ vị trí trong ảnh") | Tiếp |
| Đăng nhập Zalo lỗi (`ZALO_UNAVAILABLE`) | "Chưa kết nối được với Zalo." | Thử lại (`epics.md` Story 1.8) |
| Từ chối chia sẻ số điện thoại | "Cần số điện thoại để gửi phản ánh." (`epics.md` Story 1.9) + câu giải thích mục đích bên dưới | Thử lại |
| Token số điện thoại hết hạn | "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục." | Chia sẻ lại |
| Gửi đánh giá lỗi | "Chưa gửi được đánh giá." / mất mạng: "Không có kết nối mạng." | Thử lại |
| Ảnh ở Chi tiết không tải được | "Ảnh chưa tải được." | Thử lại |
| Yêu cầu bổ sung đã đóng (`INVALID_STATE`) | "Yêu cầu bổ sung này đã đóng." | Về Chi tiết |
| Phản ánh không tồn tại hoặc của người khác (404) | "Không tìm thấy phản ánh này." | Về màn trước |
| Danh sách không tải được | "Chưa tải được danh sách." / mất mạng: "Không có kết nối mạng." | Thử lại |
| Tải thêm danh sách lỗi | "Chưa tải thêm được." | Thử lại |

**Giải thích xin quyền.** Zalo "sẽ từ chối xét duyệt cho những Mini App có luồng xin cấp quyền chưa rõ ràng" (`addendum.md`; `chot-2026-10-29.md` mục 2.2). Vì vậy mỗi lần gọi quyền của Zalo, màn phải hiện lời giải thích **trước** khi hộp hỏi quyền của Zalo mở, và chỉ mở hộp đó khi người dùng chạm nút.

| Quyền | Hiện ở | Lời giải thích (`[ASSUMPTION]` chờ duyệt) | Nếu từ chối |
| --- | --- | --- | --- |
| Số điện thoại (`getPhoneNumber`) | 2a; Hồ sơ khi đổi số | Tiêu đề và thân 2a ở bảng câu chữ. Nút "Chia sẻ số điện thoại qua Zalo". Mục đích theo `prd.md` FR-1 và FR-8. | Ở lại 2a, câu lỗi ở bảng trên, nút chính đổi "Thử lại". Không gửi được phản ánh. |
| Ảnh và máy ảnh (`chooseImage`) | B2, dòng ngay trên lưới ảnh | "Ảnh giúp cán bộ thấy đúng hiện trường. Có thể chụp mới hoặc chọn từ thư viện." Ô "Thêm ảnh" là nút mở hộp hỏi quyền. | `inline-message` lỗi dưới lưới, câu ở bảng trên, nút Thử lại gọi lại `chooseImage`; Tiếp khóa. Cách mở lại quyền đã từ chối trong Zalo chưa kiểm (Open Questions 13). |
| Vị trí (`getLocation`) | B3 Vị trí | Dòng trên bản đồ: "Vị trí giúp phường tìm đúng chỗ cần xử lý. Có thể bỏ qua và ghim trên bản đồ." Nút "Dùng vị trí hiện tại". Lần đầu chỉ gọi `getLocation` khi chạm nút; khi quyền đã được cho, tự lấy lúc mở bước. Lệch Story 2.7 (gọi khi mở bước) `[ASSUMPTION]`. | Không báo lỗi. Dùng vị trí trong ảnh nếu có; không thì "Chạm bản đồ để ghim vị trí." kèm nút "Đặt ghim ở giữa bản đồ" và nhóm Dịch ghim. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |

| Do | Don't |
| --- | --- |
| "Phản ánh đã được xử lý xong." | "Chúc mừng! Phản ánh của bạn đã được xử lý." |
| "Đã nhận phản ánh" | "Gửi thành công" kèm biểu tượng cảm xúc |
| "Ảnh 3 chưa tải lên được." | "Upload failed" hoặc "Lỗi 413" |
| Nhãn "Đang xử lý" | Enum "IN_PROGRESS" hoặc "In Progress" |
| "Vị trí lấy từ: định vị điện thoại" | "Nguồn: GPS" |
| "Gọi 115 · Cấp cứu" | "Gọi 115" trơn, chức năng chỉ ở nhãn đọc màn hình |
| Câu ngắn, đủ ý, tiếng Việt có dấu | Xưng hô, chào tên, dấu chấm than, emoji |

## Component Patterns

Hành vi. Hình ở `DESIGN.md` § Components, cùng tên.

| Component | Dùng ở | Quy tắc hành vi |
| --- | --- | --- |
| Nút chính (`button-primary`) | Chân wizard (Tiếp, Gửi), 2a (Chia sẻ số điện thoại qua Zalo; Tiếp tục khi `SELF_ENTRY`), 2b (Tôi đồng ý), Xác nhận (Về Trang chủ), Chi tiết (Trả lời), Trả lời (Gửi trả lời), chấm sao (Gửi đánh giá), hộp thoại (Ở lại) | Tối đa một nút chính mỗi màn; nút trong `modal` không tính vào màn bên dưới. Khi chưa đủ điều kiện: khóa bằng `aria-disabled="true"`, không dùng thuộc tính `disabled`, nút vẫn nằm trong thứ tự tiêu điểm; dòng lý do gắn với nút bằng `aria-describedby`. Chạm khi khóa: đọc lý do qua `role="alert"` và đưa tiêu điểm tới phần còn thiếu (`epics.md` Story 2.2 "chỉ rõ phần còn thiếu"). Khi đang gửi: khóa, nhãn đổi "Đang gửi...", chặn chạm lần hai. |
| Nút Gửi phản ánh (`button-primary-hero`) | Trang chủ | Luôn bấm được, kể cả khi danh sách lỗi hay mất mạng. Chưa đăng ký → 2a; đã đăng ký → B1. Chạm khi đăng nhập ngầm chưa xong: phụ đề đổi "Đang kết nối với Zalo...", mở màn đích khi xong. Có bản nháp chưa gửi: vẫn mở luồng mới, không ghi đè bản nháp `[ASSUMPTION]`. Phụ đề: "Rác, nước, mùi hôi, tiếng ồn" `[ASSUMPTION]`. |
| Nút phụ (`button-secondary`) | Xác nhận (Xem phản ánh này), mất mạng (Về Trang chủ), lỗi (Thử lại), hàng ảnh lỗi (Thử lại, Bỏ ảnh), B3 (Dùng vị trí hiện tại, Đặt ghim ở giữa bản đồ), hộp thoại (Bỏ, Xóa) | Không bao giờ đứng một mình thay nút chính trong chân wizard. Khi khóa: nền `line`, chữ `ink-secondary`, cùng quy tắc `aria-disabled` như nút chính. |
| Nút gọi điện (`button-call`) | Chi tiết Closed (1022), khối nguy hại (115, 114) | Nhãn nhìn thấy gồm số và chức năng (§ Voice and Tone), nhãn đọc màn hình giống hệt. Xếp một cột, rộng hết vùng nội dung, không chia đôi hàng. Chạm mở trình gọi của điện thoại qua `tel:` với số đã điền; không tự quay số. Dưới nhóm nút có dòng số điện thoại dạng chữ chọn được, làm phương án khi `tel:` không mở. Khi khóa: nền `line`, chữ `ink-secondary`, như nút phụ. |
| Liên kết (`text-link`) | "Xem tất cả" (Trang chủ → Phản ánh của tôi), "Mở lại" (bản nháp), "Xóa bản nháp", "Thử lại" ở cuối danh sách | Đi tới màn khác hoặc gọi lại việc vừa lỗi; không dùng liên kết cho thao tác ghi dữ liệu không hỏi lại. |
| Thanh đầu trang (`top-bar`) | Mọi màn xếp chồng | Nút quay lại (icon `arrow-left`) về màn trước, giữ dữ liệu đã nhập trong luồng gửi. Ở B1, quay lại khi đã chọn Loại phản ánh hoặc có ảnh: mở `modal` "Bỏ phản ánh đang soạn?". Ở B4 đang gửi: nút quay lại khóa. Nút Back của Android và cử chỉ vuốt quay lại của iOS đi cùng đường với nút quay lại: cùng hộp hỏi ở B1, cùng khóa khi đang gửi `[ASSUMPTION: chưa quan sát Android]`. |
| Thanh tab dưới (`bottom-tab-bar`) | Bốn màn cấp 1 | zmp-ui `BottomNavigation`. Chạm tab đang mở thì cuộn lên đầu danh sách. Huy hiệu Thông báo lấy từ `GET /resident/notifications/unread-count`, gọi khi Mini App mở và khi quay lại màn cấp 1 (`epics.md` Story 9.3). Ẩn ở mọi màn xếp chồng. Nhãn đọc tab Thông báo: "Thông báo, 2 chưa đọc". Bốn nhãn: Trang chủ, Phản ánh, Thông báo, Hồ sơ (tiêu đề màn thứ hai vẫn "Phản ánh của tôi"). Không có ở Xác nhận đã nhận (§ Information Architecture). |
| Dòng danh sách (`list-row`) | Trang chủ, Phản ánh của tôi, Thông báo, Hồ sơ; dòng xem lại ở B4 | Chạm cả dòng mở Chi tiết (hoặc màn đích). Dòng thông báo chưa đọc có chấm và tên đậm, nhãn đọc "chưa đọc"; chạm thì đánh dấu đã đọc một lần rồi mở Chi tiết. Danh sách phân trang: tải thêm khi cuộn tới cuối `[ASSUMPTION]`; tải thêm lỗi thì dòng "Chưa tải thêm được." + Thử lại ở cuối, dòng đã tải giữ nguyên; hết danh sách thì không thêm dòng nào. Dòng xem lại ở B4: bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí; chạm một dòng về đúng bước đó; nhãn đọc "Sửa Loại phản ánh, đang chọn Đổ rác, xà bần trái phép". Không vuốt để xóa hay thao tác ẩn. |
| Chip trạng thái (`status-chip`) | Mọi dòng phản ánh, đầu Chi tiết | Chỉ đọc, không bấm. Chữ lấy từ bảng nhãn ở § Voice and Tone. Đầu Chi tiết khi Đã xử lý xong dùng `status-chip-header-completed`. Nhãn nguy hại ở dòng danh sách và đầu Chi tiết là biến thể của chip; khi nào hiện: § An toàn chất thải nguy hại. |
| Mục chọn Lĩnh vực/Loại phản ánh (`category-picker`) | B1 | Dòng Lĩnh vực là nút có `aria-expanded`. Loại phản ánh của Lĩnh vực đang mở nằm trong `role="radiogroup"` có nhãn là tên Lĩnh vực; mỗi Loại là radio có `aria-checked`. Chỉ mở một Lĩnh vực một lúc; mở Lĩnh vực khác thì đóng cái trước và đọc "Đã đóng Rác thải và vệ sinh môi trường, mở Ô nhiễm nguồn nước". Chọn đúng một Loại phản ánh. Chọn Loại thuộc Lĩnh vực thí điểm thì `safety-note` hiện ngay dưới dòng đó (§ An toàn chất thải nguy hại). Loại và Lĩnh vực đang ẩn không có trong danh sách. |
| Thanh tiến độ 4 bước (`wizard-progress`) | B1-B4 | Chỉ hiển thị, không bấm để nhảy bước. Tiêu đề bước ở § Voice and Tone. Nhãn đọc: "Bước 2 trên 4, Ảnh và mô tả". Sang bước mới thì tiêu điểm tới dòng này. |
| Chân wizard (`wizard-footer`) | B1-B4 | Chứa đúng một nút chính (Tiếp hoặc Gửi) và dòng lý do khi nút khóa; dòng lý do đổi thì đọc qua `role="status"`. Nội dung cuộn ở vùng phía trên chân, không nằm dưới chân. Chân cố định ở đáy khi chiều cao chân không quá 25% khung nhìn; vượt quá (cỡ chữ lớn, máy thấp, bàn phím đang mở) thì chân thành tĩnh, nằm cuối nội dung. Vùng cuộn đặt `scroll-padding-bottom` bằng chiều cao chân cộng 16px, đo lại khi cỡ chữ đổi hoặc bàn phím mở; điều khiển nhận tiêu điểm được cuộn vào giữa vùng nhìn (`scrollIntoView` với `block: 'center'`). |
| Ô ảnh (`photo-tile`) | B2, Trả lời Yêu cầu bổ sung | "Thêm ảnh" gọi `chooseImage` (album hoặc camera) sau lời giải thích quyền. Mỗi ảnh nén về tối đa 2 MB rồi tải lên riêng; lỗi ảnh này không chặn ảnh khác. Ảnh lỗi rời lưới, thành một hàng dưới lưới với câu lỗi, Thử lại, Bỏ ảnh; Thử lại thành công thì ảnh về lưới đúng thứ tự. Bỏ ảnh: ảnh rời ngay, `snackbar` "Đã bỏ ảnh 2." kèm Hoàn tác. Đủ số tối đa (mặc định 5, lấy từ `/config`) thì ô Thêm ảnh ẩn. Thứ tự ảnh là thứ tự thêm. Nhãn đọc: ô "Ảnh 2 trên 5", nút bỏ "Bỏ ảnh 2", ô cuối "Thêm ảnh". |
| Ô nhập (`text-input`) | B2 (mô tả), 2a (số điện thoại khi `SELF_ENTRY`), Hồ sơ (họ tên), Trả lời Yêu cầu bổ sung | Mô tả là tùy chọn. Ô số điện thoại dùng bàn phím số; lỗi định dạng hiện theo trường từ server. Chữ gợi ý trong ô không thay nhãn. Lỗi hiện dưới ô khi rời ô hoặc khi bấm nút chính, không hiện khi đang gõ. Độ dài tối đa mô tả chưa chốt (Open Questions 5). |
| Bản đồ và ghim (`map-pin`) | B3, bản đồ nhỏ ở dòng xem lại B4 | Đặt hoặc dời ghim bằng một trong bốn cách: chạm một điểm trên bản đồ; nút "Đặt ghim ở giữa bản đồ" (khi chưa có ghim); nhóm "Dịch ghim" lên, xuống, trái, phải, mỗi lần 10 m `[ASSUMPTION]`; kéo ghim (tùy chọn, không bắt buộc). Nút "+" "−" phóng to, thu nhỏ; chụm hai ngón vẫn dùng được. Sau mỗi lần đặt hay dời, đọc qua vùng live trong hay ngoài phường Hòa Xuân và dòng nguồn. Bản đồ nhỏ ở B4 chỉ xem, chạm thì về B3. Chi tiết ở § Interaction Primitives. |
| Khối lưu ý an toàn (`safety-note`, `safety-note-hazard`) | B1, B2; Chi tiết khi Cờ Đã xác nhận | Cố định, không đóng được, không bấm được (trừ nút gọi trong khối nguy hại). Vị trí, cách báo cho trình đọc màn hình và điều kiện hiện: § An toàn chất thải nguy hại. |
| Khối thông báo trong màn (`inline-message`) | Mọi màn có lỗi chặn hoặc thông tin trạng thái; Chi tiết (khối "Cán bộ cần thêm thông tin", dòng "Đã trả lời") | Đặt sát chỗ liên quan (trên nút chính, dưới bản đồ, dưới lưới ảnh), không dùng hộp thoại. Lỗi chặn đọc qua `role="alert"`; thông tin qua `role="status"`. Khi khối thay thân màn (B4 mất mạng), tiêu điểm chuyển vào tiêu đề của khối. Biến thể yêu cầu: khối "Cán bộ cần thêm thông tin" với nội dung yêu cầu nguyên văn và thời điểm; nút chính "Trả lời" ngay dưới khối. Trả lời xong: khối yêu cầu thay bằng biến thể thông tin một dòng "Đã trả lời · thời điểm". Lỗi tạm thời không chặn dùng `snackbar`. |
| Cặp ảnh trước/sau (`before-after`) | Chi tiết khi Đã xử lý xong | Ảnh trước là ảnh của chính Người gửi (không có ảnh bị loại). Ảnh sau lấy từ Minh chứng đã duyệt của Đơn vị chủ trì, hoặc ảnh Kết thúc xử lý nguy hại (`epics.md` Story 9.4). Hai ảnh là một nhóm `role="group"` tên "Hiện trường trước và sau xử lý"; mỗi ảnh có `alt` bằng chú thích ("Ảnh lúc gửi", "Ảnh sau xử lý"), kèm ngày giờ nếu có; nhãn Trước/Sau in trên ảnh đặt `aria-hidden`. Khung dưới 360px hoặc cỡ chữ từ 125%: xếp một cột, Trước rồi Sau. Chạm ảnh mở `image-viewer`. Ảnh tải lỗi: "Ảnh chưa tải được." + chạm để thử lại. |
| Xem ảnh toàn màn (`image-viewer`) | Chi tiết (ảnh đã gửi, cặp trước/sau) | zmp-ui `ImageViewer`. Đổi ảnh bằng nút mũi tên (nhãn đọc "Ảnh trước đó", "Ảnh tiếp theo"), không bắt buộc vuốt; vuốt ngang vẫn dùng được. Bộ đếm "1/2". Nút Đóng; đóng thì tiêu điểm về ảnh đã mở. Mỗi ảnh đọc `alt` như ở `before-after`. |
| Dòng thời gian (`timeline`) | Chi tiết | Mốc lấy từ lịch sử của chính Phản ánh, theo thứ tự thời gian, không kèm tên người thao tác (`epics.md` Story 9.2). Chỉ hiện mốc đã xảy ra; không vẽ mốc tương lai. |
| Khối chấm sao (`rating`) | Chi tiết, chỉ khi Đã xử lý xong và chưa đánh giá | Chạm sao chọn số sao, chạm lại sao khác để đổi trước khi gửi; nhãn đọc "1 sao" đến "5 sao", sao đã chọn có `aria-pressed`. "Gửi đánh giá" khóa tới khi chọn ít nhất 1 sao. Đang gửi: "Đang gửi...". Lỗi hoặc mất mạng: `inline-message` "Chưa gửi được đánh giá." + Thử lại, giữ số sao đã chọn. Gửi một lần, không sửa (`prd.md` FR-45, thuộc danh sách cắt được khi trễ). Không nhắc, không chặn khi bỏ qua. Ẩn ở mọi trạng thái khác. |
| Đăng ký lần đầu (`consent-block`) | 2a, 2b | Hai màn, mỗi màn một nút chính (bảng phân vai dưới). 2a: chạm nút chính mở hộp hỏi quyền của Zalo; Zalo cho phép thì sang 2b, vì lần chạm đó là hành động đi tiếp. 2b: dòng số đã nhận chỉ hiện khi Mini App đã có số (backend đã đổi token, hoặc `SELF_ENTRY`; Open Questions 8); dòng gập mở "Xem đầy đủ nội dung" là nút có `aria-expanded`, không phải nút phụ; "Tôi đồng ý" hoàn tất đăng ký. Xong: vào B1 (khi tới từ Gửi phản ánh), về Hồ sơ (khi tới từ Hồ sơ), hoặc về B4 và gửi tiếp (khi hỏi lại vì đổi phiên bản). Quay lại bằng thanh đầu trang: 2b về 2a, 2a về màn đã mở cổng; không gửi gì. Token hết hạn và nội dung đồng ý: § Quyền riêng tư và đồng ý. |
| Hộp thoại xác nhận (`modal`) | B1 ("Bỏ phản ánh đang soạn?"), B4 của bản nháp ("Xóa bản nháp?") | Chỉ cho việc không hoàn tác được trên máy. Hai nút: "Ở lại" (nút chính) và hành động ("Bỏ", "Xóa", nút phụ chữ đỏ). Mở thì tiêu điểm vào tiêu đề hộp; đóng thì tiêu điểm về nút đã mở nó. Nút Back của Android khi hộp đang mở là "Ở lại" `[ASSUMPTION]`. Không chồng hai hộp. |
| Thanh báo ngắn (`snackbar`) | B2 (bỏ ảnh), lỗi tạm thời không chặn ở mọi màn | zmp-ui `Snackbar`, đọc qua `role="status"`, không chặn thao tác. Hiện ít nhất 5 giây `[ASSUMPTION]`; đếm giờ dừng khi nút "Hoàn tác" có tiêu điểm. "Hoàn tác" đưa ảnh về đúng chỗ cũ. Không dùng cho lỗi chặn. Không che nút chính. |
| Khung chờ (`skeleton`) | Trang chủ (khu phản ánh gần đây, kể cả lúc đăng nhập ngầm), danh sách, B1, Chi tiết, Hồ sơ, 2b (nội dung đồng ý) | Theo bố cục thật của màn, không vòng quay toàn màn. Vùng chờ có `aria-busy="true"` và nhãn đọc "Đang tải". Thay bằng nội dung khi xong, hoặc bằng `inline-message` khi lỗi. |

**Phân vai nút ở Đăng ký lần đầu** (`consent-block`):

| Màn | Nút chính | Điều khiển khác |
| --- | --- | --- |
| 2a, nguồn `ZALO` | "Chia sẻ số điện thoại qua Zalo" | Quay lại (thanh đầu trang) |
| 2a, nguồn `SELF_ENTRY` | "Tiếp tục" | Ô nhập số điện thoại; Quay lại |
| 2a, sau khi từ chối hoặc lỗi | "Thử lại" (cùng chỗ nút chính) | `inline-message` lỗi; Quay lại |
| 2a, sau khi token hết hạn | "Chia sẻ lại" (cùng chỗ nút chính) | `inline-message` lỗi; Quay lại |
| 2b | "Tôi đồng ý" | Dòng gập mở "Xem đầy đủ nội dung"; Quay lại |

## State Patterns

> **Hình:** Figma [1 · Gửi phản ánh](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-214) và [2 · Theo dõi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-423); wireframe [`wireframes/flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw)
> - "HÀNG 1 — UJ-1: gửi phản ánh": khung "Trang chủ", "Gửi phản ánh — Loại", "Gửi phản ánh — Ảnh và mô tả", "Gửi phản ánh — Vị trí", "Gửi phản ánh — Xem lại", "Đã nhận phản ánh"; hàng phụ bên dưới: "Đăng ký lần đầu", "Vị trí — ngoài phường", "Gửi — không có mạng".
> - "HÀNG 2 — theo dõi": khung "Thông báo", "Chi tiết phản ánh" (nhãn CLIMAX — UJ-1 #10), "Phản ánh của tôi".
> - "HÀNG 3 — Chi tiết phản ánh ở các trạng thái khác": khung Bị từ chối, Ngoài thẩm quyền, Có chất thải nguy hại, Có Yêu cầu bổ sung, Trả lời.
> - Chưa có khung cho: đăng nhập ngầm đang chạy, 2a/2b tách đôi, từ chối quyền ảnh, hàng ảnh lỗi dưới lưới, nút điều khiển ghim, ảnh tải lỗi ở Chi tiết.

Mỗi màn có các trạng thái dưới đây. Khung chờ dùng `skeleton`. Lỗi tải và mất mạng của mọi danh sách dùng `inline-message` kèm nút Thử lại; nội dung đã tải trước đó vẫn hiện.

| Màn | Trạng thái | Cách hiển thị |
| --- | --- | --- |
| Mọi màn | Mở Mini App, đăng nhập ngầm đang chạy | Trang chủ hiện ngay: tiêu đề, nút Gửi phản ánh, dòng bản nháp (đọc từ `nativeStorage`); khu phản ánh gần đây là `skeleton`. Chạm Gửi phản ánh lúc này: phụ đề nút "Đang kết nối với Zalo...", mở màn đích khi xong. Quá 10 giây chưa xong `[ASSUMPTION]` thì chuyển sang hàng dưới. |
| Mọi màn | Đăng nhập ngầm thất bại | Màn chặn với "Chưa kết nối được với Zalo." và Thử lại. |
| Trang chủ | Rỗng (gồm lần đầu dùng) · [Figma 02](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-216) | Nút Gửi phản ánh; khu phản ánh gần đây thay bằng "Chưa có phản ánh nào." Không hình minh họa. |
| Trang chủ | Đang tải | Ba dòng `skeleton` ở khu phản ánh gần đây. Nút Gửi phản ánh bấm được ngay. |
| Trang chủ | Lỗi / mất mạng | `inline-message` ở khu phản ánh gần đây. Nút Gửi và dòng bản nháp vẫn dùng được. |
| Trang chủ | Bản nháp · [Figma 03](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-217) | Dòng "1 bản nháp chưa gửi" + "Mở lại", đứng trên dòng thông báo chưa đọc. |
| Trang chủ | Có thông báo chưa đọc | Dòng "N thông báo chưa đọc" mở tab Thông báo; huy hiệu số trên tab. |
| 2a | Bình thường | Tiêu đề, đoạn giải thích, nút chính "Chia sẻ số điện thoại qua Zalo". |
| 2a | Từ chối chia sẻ số / Zalo lỗi / mất mạng | `inline-message` lỗi (câu ở § Voice and Tone) và lời giải thích; nút chính "Thử lại"; ở lại 2a. |
| 2a | Token số điện thoại hết hạn (trở về từ 2b) | `inline-message` "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục."; nút chính "Chia sẻ lại". Tình trạng đã đồng ý ở 2b được giữ: chia sẻ lại xong thì hoàn tất đăng ký luôn, không mở lại 2b. |
| 2a | `SELF_ENTRY` | Ô nhập số + "Tiếp tục"; lỗi định dạng theo trường dưới ô. |
| 2b | Đang tải nội dung đồng ý | `skeleton` ở tóm tắt; "Tôi đồng ý" khóa. |
| 2b | Bình thường | Số đã nhận (khi đã có), tóm tắt ba dòng, dòng gập mở (đóng sẵn), "Tôi đồng ý". |
| 2b | Nội dung đồng ý vừa đổi (`CONSENT_VERSION_OUTDATED`) | Tải lại nội dung, giữ số, `inline-message` thông tin "Nội dung đồng ý vừa được cập nhật." `[ASSUMPTION]` |
| 2b | Mất mạng khi chạm Tôi đồng ý | `inline-message`, nút chính "Thử lại"; giữ số đã nhận. |
| B1 Loại phản ánh | Đang tải danh mục | Năm dòng `skeleton`. |
| B1 Loại phản ánh | Lỗi / mất mạng | "Chưa tải được danh sách." + Thử lại. Không có trạng thái rỗng: Lĩnh vực thí điểm không ẩn được (`prd.md` FR-4). |
| B1 Loại phản ánh | Chưa chọn | Tiếp khóa, dòng lý do "Cần chọn Loại phản ánh." |
| B1 Loại phản ánh | Chọn Loại thuộc Lĩnh vực thí điểm | `safety-note` ngay dưới dòng vừa chọn, cuộn vào vùng nhìn, đọc lên (§ An toàn chất thải nguy hại). Tiếp mở. |
| B2 Ảnh và mô tả | Rỗng | Dòng giải thích quyền ảnh, chỉ ô Thêm ảnh; Tiếp khóa, dòng lý do "Cần ít nhất 1 ảnh...". Lĩnh vực thí điểm: thêm dòng nhắc an toàn phía trên ô Thêm ảnh. |
| B2 Ảnh và mô tả | Từ chối quyền ảnh | `inline-message` lỗi dưới lưới + Thử lại; Tiếp khóa. |
| B2 Ảnh và mô tả | Đang tải ảnh | Từng ô có vòng quay riêng. Tiếp mở khi có ít nhất 1 ảnh tải xong (`epics.md` Story 2.2); ảnh còn lại tiếp tục tải. |
| B2 Ảnh và mô tả | Lỗi một ảnh / mất mạng · [Figma 08](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-222) | Ảnh đó rời lưới, thành hàng lỗi dưới lưới với Thử lại, Bỏ ảnh; ảnh khác và mô tả không mất. |
| B2 Ảnh và mô tả | Vừa bỏ ảnh | `snackbar` "Đã bỏ ảnh 2." + Hoàn tác. |
| B3 Vị trí | Đang lấy vị trí | Bản đồ hiện, dòng "Đang lấy vị trí..." (đọc qua `role="status"`); chưa có ghim. |
| B3 Vị trí | Không có GPS và vị trí trong ảnh | "Chạm bản đồ để ghim vị trí." và nút "Đặt ghim ở giữa bản đồ". Không có vị trí mặc định (`epics.md` Story 2.3). Tiếp khóa tới khi có ghim. Chọn Khu vực thay cho ghim: chưa chốt (Open Questions 9). |
| B3 Vị trí | Có ghim trong phường | Dòng "Vị trí lấy từ: ...", nhóm Dịch ghim, nút "Dùng vị trí hiện tại"; Tiếp mở. |
| B3 Vị trí | Bản đồ lỗi, chưa có tọa độ | "Bản đồ chưa tải được." + Thử lại; Tiếp khóa. |
| B3 Vị trí | Bản đồ lỗi, đã có GPS hoặc EXIF trong phường | `inline-message` thông tin "Bản đồ không hiển thị được. Vị trí lấy từ định vị điện thoại."; Tiếp mở (`epics.md` Story 2.7, còn mở). |
| B3 Vị trí | Ngoài phường · [Figma 10](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-224) | `inline-message` lỗi ngay dưới bản đồ khi đặt ghim, đọc qua `role="alert"`; Tiếp khóa; chạm bản đồ hoặc Dịch ghim vào trong phường thì mở. Áp cho mọi nguồn GPS, EXIF, ghim. |
| B3 Vị trí | Mất mạng | Như bản đồ lỗi. |
| B4 Xem lại | Bình thường | Bốn dòng xem lại (`list-row`): Loại phản ánh, Ảnh, Mô tả, Vị trí (bản đồ nhỏ và dòng nguồn); chạm một dòng về bước đó. Không hiện địa chỉ (địa chỉ chỉ có sau khi gửi). |
| B4 Xem lại | Bản đồ nhỏ không tải được | Dòng Vị trí chỉ còn chữ "Vị trí lấy từ: ..."; không báo lỗi; Gửi vẫn mở. |
| B4 Xem lại | Còn ảnh đang tải | Gửi khóa, dòng lý do "Đang tải ảnh lên..."; mở khi mọi ảnh xong hoặc bị bỏ `[ASSUMPTION]`. |
| B4 Xem lại | Nội dung đồng ý đổi phiên bản | `inline-message` thông tin trên chân wizard: "Nội dung đồng ý vừa được cập nhật. Chạm Gửi để xem và đồng ý trước khi gửi." Chạm Gửi mở 2b; đồng ý xong về B4 và gửi tiếp với cùng `Idempotency-Key` `[ASSUMPTION]`. |
| B4 Xem lại | Đang gửi | Gửi khóa "Đang gửi..."; nút quay lại và Back của Android khóa. |
| B4 Xem lại | Mất mạng / không phản hồi · [Figma 12](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-226) | Thân màn thay bằng `inline-message` "Không có kết nối mạng...", danh sách phần đã giữ; tiêu điểm vào tiêu đề khối; Gửi lại (nút chính), Về Trang chủ (nút phụ). Xem § Offline và bản nháp. |
| B4 Xem lại | Server từ chối (ngoài phường, Loại phản ánh đã ẩn, mô tả quá dài) | Hiện `message` server cạnh dòng liên quan; chạm dòng để sửa; không tự gửi lại. |
| B4 Xem lại | `CONSENT_REQUIRED` / `NOT_REGISTERED` | Mở 2b hoặc 2a; xong thì gửi lại với cùng `Idempotency-Key` (`epics.md` Story 2.4). |
| B4 Xem lại | `UPLOAD_EXPIRED` | Về B2, câu lỗi đọc qua `role="alert"`. Ảnh hết hạn hiện thành hàng lỗi; trong cùng phiên, Thử lại tải lại ảnh còn trên máy bằng một chạm; sau khi Mini App khởi động lại phải chọn lại. Giữ Loại phản ánh, mô tả, vị trí `[ASSUMPTION]`. |
| Xác nhận đã nhận | Thành công | Tiêu điểm vào tiêu đề. Tiêu đề, chip Đã gửi, thời điểm gửi, địa chỉ. Về Trang chủ (nút chính), Xem phản ánh này (nút phụ). |
| Xác nhận đã nhận | Không có địa chỉ (Geocoding lỗi) | Ẩn dòng địa chỉ; không báo lỗi (`epics.md` Story 2.6). |
| Thông báo | Rỗng | "Chưa có thông báo." |
| Thông báo | Đang tải / lỗi / mất mạng / tải thêm lỗi | `skeleton` / `inline-message` + Thử lại / dòng "Chưa tải thêm được." ở cuối. |
| Thông báo | Trỏ tới phản ánh đã ẩn | Hiện câu chung server dựng; mở Chi tiết hiện phần còn lại (`epics.md` Story 9.1). |
| Phản ánh của tôi | Rỗng | "Chưa có phản ánh nào." + nút Gửi phản ánh (`epics.md` Story 9.2). |
| Phản ánh của tôi | Đang tải / lỗi / mất mạng / tải thêm lỗi | `skeleton` / `inline-message` + Thử lại / dòng "Chưa tải thêm được." ở cuối. |
| Chi tiết | Đang tải / lỗi / mất mạng | `skeleton` theo bố cục; `inline-message` + Thử lại. 404: "Không tìm thấy phản ánh này." |
| Chi tiết | Một ảnh không tải được | Ô ảnh đó hiện "Ảnh chưa tải được." + chạm để thử lại; phần còn lại vẫn hiện. |
| Chi tiết | Gửi đánh giá đang chạy / lỗi | Xem `rating` ở § Component Patterns. |
| Trả lời Yêu cầu bổ sung | Rỗng | Gửi trả lời khóa tới khi có chữ hoặc ảnh (`epics.md` Story 5.7). |
| Trả lời Yêu cầu bổ sung | Ảnh lỗi / mất mạng | Ảnh lỗi: hàng lỗi, Thử lại từng ảnh. Mất mạng: giữ chữ trên màn, Thử lại với cùng `Idempotency-Key`. Không lưu qua lần khởi động lại. |
| Trả lời Yêu cầu bổ sung | Yêu cầu đã đóng | "Yêu cầu bổ sung này đã đóng."; về Chi tiết. |
| Hồ sơ | Đang tải | Hai dòng `skeleton`. |
| Hồ sơ | Chưa đăng ký | "Chưa đăng ký" + nút mở 2a (`epics.md` Story 1.10). |
| Hồ sơ | Đã đăng ký | Họ tên (hoặc "Chưa có họ tên") và số điện thoại; mục Cỡ chữ nếu được bật. Sửa họ tên tại chỗ; đổi số đi qua 2a. Không mục mật khẩu. |
| Hồ sơ | Đổi Cỡ chữ | Áp ngay cho cả Mini App, lưu `nativeStorage`, giữ qua lần mở sau; đọc "Đã đổi cỡ chữ sang Lớn" qua `role="status"`. |
| Hồ sơ | Lỗi lưu / mất mạng | Lỗi theo trường dưới ô; giữ chữ đã gõ. |

**Chi tiết phản ánh theo trạng thái.** Phần chung: chip trạng thái, tên Loại phản ánh (`{typography.h1}`), tên Lĩnh vực, địa chỉ hoặc Khu vực, ảnh đã gửi, mô tả, dòng thời gian.

| Trạng thái của phản ánh | Chip | Phần thêm | Hành động |
| --- | --- | --- | --- |
| Submitted | Đã gửi | — | — |
| Received | Đã tiếp nhận | Mốc thêm vào dòng thời gian | — |
| In Progress | Đang xử lý | Mốc thêm | — |
| Có Yêu cầu bổ sung đang mở | Cần bổ sung thông tin | `inline-message` biến thể yêu cầu "Cán bộ cần thêm thông tin": nội dung yêu cầu nguyên văn, thời điểm | Trả lời (nút chính) |
| Yêu cầu bổ sung đã trả lời ([Figma 26 · màn Trả lời](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1125)) | Trạng thái thật | `inline-message` thông tin một dòng "Đã trả lời · thời điểm" | — |
| Completed | Đã xử lý xong (`status-chip-header-completed`) | Cặp ảnh trước/sau đứng ngay dưới đầu trang; khối chấm sao hoặc "Đã đánh giá N/5 sao" | Gửi đánh giá |
| Completed, không có ảnh sau | Đã xử lý xong | Ảnh trước một mình, dòng "Chưa có ảnh sau xử lý." `[ASSUMPTION]` | Gửi đánh giá |
| Rejected | Không được tiếp nhận | "Lý do" nguyên văn, thời điểm, Loại phản ánh, Khu vực. Không ảnh, mô tả, tọa độ, địa chỉ: dữ liệu này bị ẩn ngay (`prd.md` FR-41; `epics.md` Story 9.4). Sau 90 ngày vẫn hiện lý do. | Không nút sửa, rút, mở lại |
| Closed | Ngoài thẩm quyền | Câu cố định (§ Voice and Tone), "Ngoài thẩm quyền của phường", ghi chú cán bộ nếu có, "Phản ánh đã đóng, không mở lại." | "Gọi 1022 · Tổng đài thành phố" |
| Cờ nguy hại (mọi trạng thái Cờ) ([Figma 29](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1350)) | Trạng thái thật, kèm nhãn nguy hại khi Đã xác nhận | Theo § An toàn chất thải nguy hại | "Gọi 115 · Cấp cứu", "Gọi 114 · Cứu nạn, cứu hộ" khi Đã xác nhận |
| Có ảnh bị Admin loại | — | Ảnh đó không hiện | — |
| Phản ánh đã gộp vào Nhóm | Trạng thái của Nhóm | Chỉ dữ liệu của chính mình (§ Quyền riêng tư và đồng ý) | — |

## Interaction Primitives

**Wizard gửi 4 bước: B1 Loại phản ánh → B2 Ảnh và mô tả → B3 Vị trí → B4 Xem lại và gửi.**

- Mỗi bước một màn, thanh tiến độ ở đầu, nút Tiếp trong `wizard-footer`. Thứ tự Loại phản ánh trước ảnh để lưu ý an toàn hiện trước khi chụp.
- Tiếp chỉ mở khi bước hợp lệ: B1 có Loại phản ánh; B2 có ít nhất 1 ảnh tải xong; B3 có ghim trong phường (hoặc tọa độ GPS, EXIF khi bản đồ lỗi). Chạm Tiếp khi khóa thì nghe lý do và tiêu điểm tới phần thiếu. Không tự sang bước khi chọn xong.
- Quay lại bằng nút trên thanh đầu trang, nút Back của Android hoặc vuốt quay lại; dữ liệu các bước giữ nguyên.
- B4: chạm một dòng xem lại về đúng bước đó; đi tiếp lại qua các bước sau, dữ liệu không mất.
- Gửi: một chạm. `Idempotency-Key` tạo cho lần gửi đó và dùng lại cho mọi lần gửi lại của cùng phản ánh (`epics.md` Story 2.5, 2.8). Màn xác nhận hiện trong 5 giây ở 95% lần gửi, không chờ AI (`prd.md` NFR-1).
- Thoát luồng giữa chừng (chưa bấm Gửi) hỏi xác nhận bỏ nội dung bằng `modal`; không tự lưu bản nháp `[ASSUMPTION]`, xem Open Questions 12.

**Đặt và dời ghim (B3).**

- Thứ tự nguồn: GPS (`getLocation`) → EXIF của ảnh đầu tiên có tọa độ (chỉ ảnh chọn từ album) → ghim tay (`prd.md` FR-7; `ARCHITECTURE-SPINE.md` S10). Nhãn cho Người dân: "định vị điện thoại", "vị trí trong ảnh", "chấm trên bản đồ".
- Ghim luôn hiện khi đã có vị trí. Bốn cách đặt hoặc dời ghim: chạm bản đồ; "Đặt ghim ở giữa bản đồ"; nhóm "Dịch ghim" (nhãn đọc "Dịch ghim lên", "Dịch ghim xuống", "Dịch ghim sang trái", "Dịch ghim sang phải"); kéo ghim. Không cách nào bắt buộc cử chỉ kéo hay chụm. Dời ghim thì nguồn thành "chấm trên bản đồ" (`PIN`).
- Nút "+" "−" (nhãn đọc "Phóng to", "Thu nhỏ") đổi mức phóng; bản đồ đi theo ghim khi Dịch ghim tới mép.
- Bản đồ giới hạn trong khung phường; ranh giới phường (hợp ba Khu vực Hòa Xuân, Hòa Châu, Hòa Phước) vẽ trên bản đồ. Kiểm trên máy khi đặt hoặc dời ghim và khi bấm Tiếp; backend phán quyết cuối.
- Sau mỗi lần đặt hoặc dời ghim, vùng live đọc "Ghim ở trong phường Hòa Xuân." (hoặc "nằm ngoài") kèm dòng nguồn; sai số chỉ đọc khi nguồn có trả.
- Không hiện địa chỉ ở bước này; Mini App không gọi API đổi tọa độ ra địa chỉ (`epics.md` Story 2.3).
- Vùng chạm của ghim từ 44px. Nút "Dùng vị trí hiện tại" lấy lại GPS sau khi đã dời ghim `[ASSUMPTION]`.

**Nút gọi `tel:`.** Nút gọi mở trình gọi của điện thoại qua liên kết `tel:1022`, `tel:115`, `tel:114`. Không tự quay số. Dòng số điện thoại dạng chữ dưới nhóm nút là phương án khi `tel:` không mở. Hành vi `tel:` và API tương ứng của zmp-sdk trong webview Zalo chưa kiểm trên máy thật (Open Questions 13).

**Khác.**

- Chạm để làm. Không nhấn giữ, không vuốt để thao tác; chỗ nào có vuốt (xem ảnh) thì có nút thay thế.
- Danh sách tải lại khi mở màn và khi quay lại màn. Kéo xuống để tải lại ở Trang chủ, Phản ánh của tôi, Thông báo `[ASSUMPTION]`.
- Hộp thoại xác nhận (`modal`) chỉ cho việc không hoàn tác được trên máy: bỏ phản ánh đang soạn, xóa bản nháp. Bỏ một ảnh không hỏi, có Hoàn tác qua `snackbar`.
- Không làm: thông báo đẩy, băng chuyền ảnh ở Trang chủ, tự chuyển bước, chồng hai hộp thoại, chuyển động trang trí.

## Accessibility Floor

Hành vi. Tương phản màu ở `DESIGN.md` § Colors.

**Mức chuẩn.** Nguồn không nêu chuẩn WCAG hay độ tương phản nào (`prd.md` NFR-7 chỉ nêu cỡ chữ hệ thống; `epics.md` Story 2.2 nêu cỡ chữ lớn không che nút đi tiếp). Nhóm tự đặt **WCAG 2.2 AA** làm sàn cho Mini App (memlog: mọi cặp chữ/nền đã kiểm AA). Đây là quyết định của nhóm, không phải yêu cầu của nguồn.

- **Cỡ chữ hệ thống.** Chữ tính bằng `rem`, gốc 16px (`DESIGN.md` § Typography), co theo cỡ chữ của điện thoại (NFR-7). Ở cỡ lớn nhất: chữ xuống dòng, không cắt; dòng danh sách và chip cao lên theo chữ; nhãn tab xuống hai dòng; không khung nào có chiều cao cố định chứa chữ. Nếu kiểm máy thật thấy webview Zalo không theo cỡ chữ hệ thống, bật mục "Cỡ chữ" ở Hồ sơ (Chuẩn ×1.0, Lớn ×1.25, Rất lớn ×1.5 nhân vào gốc, lưu `nativeStorage`).
- **Reflow.** Chiều rộng tối thiểu 320px, không cuộn ngang. Khung dưới 360px hoặc cỡ chữ từ 125%: cặp ảnh trước/sau xếp một cột, lưới ảnh hai cột. Nút gọi luôn một cột.
- **Nút đi tiếp và tiêu điểm không bị che.** Theo mô hình `wizard-footer`: nội dung không nằm dưới chân; chân quá 25% khung nhìn thì thành tĩnh; `scroll-padding-bottom` và cuộn điều khiển nhận tiêu điểm vào giữa. Khi bàn phím mở (ô mô tả), nút đi tiếp vẫn tới được bằng cuộn (`epics.md` Story 2.2).
- **Vùng chạm** từ `{spacing.tap-min}` (44 × 44px) cho mọi điều khiển, gồm nút quay lại, nút bỏ ảnh, sao, ghim, nút điều khiển bản đồ.
- **Nút khóa** dùng `aria-disabled`, vẫn nhận tiêu điểm, có lý do gắn bằng `aria-describedby` (§ Component Patterns, Nút chính).
- **Nhãn cho icon và ảnh.** Mọi nút chỉ có icon có nhãn đọc: "Quay lại", "Thông báo, 2 chưa đọc", "Bỏ ảnh 2", "1 sao" đến "5 sao", "Thêm ảnh", "Phóng to", "Thu nhỏ", "Dịch ghim lên", "Ảnh tiếp theo", "Đóng". Ô ảnh đọc "Ảnh 2 trên 5". Ảnh hiện trường có `alt` bằng chú thích hiển thị. Icon trang trí (icon Lĩnh vực trong dòng có tên, mũi tên phải, nhãn Trước/Sau in trên ảnh) ẩn với trình đọc màn hình.
- **Ngữ nghĩa.** Lĩnh vực là nút `aria-expanded`, Loại phản ánh là radio trong `radiogroup` có nhãn; dòng gập mở ở 2b là nút `aria-expanded`; khối nguy hại là `role="region"` có nhãn "Cảnh báo chất thải nguy hại"; cặp ảnh là `role="group"`; vùng đang tải có `aria-busy`.
- **Không chỉ bằng màu.** Trạng thái có chữ và icon riêng hình; lỗi có chữ và icon; Loại đang chọn có radio đầy và chữ đậm; tab đang chọn có chữ đậm; dòng chưa đọc có chấm và chữ đậm, nhãn đọc "chưa đọc"; khối nguy hại có icon và viền bao.
- **Thứ tự đọc** theo thứ tự nhìn: thanh đầu trang → thanh tiến độ → nội dung → chân. Ở B1: dòng Loại đang chọn → khối lưu ý an toàn → các dòng còn lại. Ở Chi tiết: chip trạng thái → tên Loại phản ánh → khối nguy hại (nếu có) → ảnh trước/sau → dòng thời gian → chấm sao.
- **Tiêu điểm.** Sang bước mới thì tiêu điểm tới tiêu đề bước. Bấm nút chính khi khóa hoặc có lỗi thì tiêu điểm tới phần thiếu hoặc lỗi đầu tiên. `inline-message` thay thân màn thì tiêu điểm vào tiêu đề của nó. Mở `modal` thì tiêu điểm vào tiêu đề hộp; đóng hộp hay `image-viewer` thì tiêu điểm về điều khiển đã mở nó.
- **Thông báo động.** Mức đọc theo sự kiện:

  | Sự kiện | Mức |
  | --- | --- |
  | Chạm nút chính khi khóa; ngoài phường; mất mạng khi gửi; gửi thất bại; `UPLOAD_EXPIRED`; token số điện thoại hết hạn; từ chối quyền | `role="alert"` |
  | Khối lưu ý an toàn hiện ở B1 (đọc tiêu đề "Lưu ý an toàn" và ba dòng, một lần) | `role="status"` |
  | Bộ đếm ảnh đổi ("3/5 ảnh"), một ảnh tải xong, một ảnh tải lỗi, ảnh được bỏ hoặc hoàn tác | `role="status"` |
  | Dòng lý do trên nút chính đổi | `role="status"` |
  | "Đang lấy vị trí...", ghim được đặt hoặc dời, "Bản đồ chưa tải được", "Bản đồ không hiển thị được..." | `role="status"` (ngoài phường là `alert`) |
  | Mở Lĩnh vực khác ("Đã đóng X, mở Y") | `role="status"` |
  | "Đang gửi...", "Đang kết nối với Zalo...", đã giữ bản nháp, `snackbar`, đổi Cỡ chữ | `role="status"` |

  Vai trò thật của `Snackbar` và các component zmp-ui khác phải kiểm bằng TalkBack và VoiceOver (Open Questions 14).
- **Chuyển động.** Chỉ chuyển trang mặc định của zmp-ui; tôn trọng thiết lập giảm chuyển động của hệ thống. `skeleton` không có hiệu ứng.
- **Ngôn ngữ trang** khai báo `vi`.
- Chưa kiểm VoiceOver, TalkBack và cỡ chữ hệ thống trong webview Zalo (Open Questions 14).

## Key Flows

Nhân vật và hành trình lấy nguyên từ `prd.md` §3.3; PRD ghi chúng là giả định, nhân vật hư cấu. Nhánh 1a-1d là `[ASSUMPTION]`, người dùng duyệt ngày 22/11; nhánh 1a sửa theo quyết định 23/11 (hai màn, không họ tên). Nhánh 1e là `[ASSUMPTION]`, thêm ngày 23/11, chưa duyệt.

> **Hình:** [`wireframes/flow-gui-phan-anh-2026-11-22.excalidraw`](wireframes/flow-gui-phan-anh-2026-11-22.excalidraw) — UJ-1 #2-#8 và 1b ở "HÀNG 1 — UJ-1: gửi phản ánh" (khung "Gửi — không có mạng" cho 1b, "Vị trí — ngoài phường" cho nhánh lỗi, "Đăng ký lần đầu" cho 1a, vẽ một màn); UJ-1 #9-#10 và 1c ở "HÀNG 2 — theo dõi" (khung "Chi tiết phản ánh" mang nhãn CLIMAX — UJ-1 #10); 1d, UJ-8 (anh Khoa), UJ-9 ở "HÀNG 3 — Chi tiết phản ánh ở các trạng thái khác". Chưa có khung cho 1e.

### UJ-1. Chị Lan báo một đống xà bần đổ trộm và biết nó đã được dọn

Figma, theo nhịp: [01 Trang chủ](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-215), [06 B1](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-220), [07 B2](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-221), [09 B3](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-223), [11 B4](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-225), [13 Xác nhận](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-227), [22 Chi tiết Đã xử lý xong](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-634), [23 Đã chấm sao](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-779).

Chị Lan bán hàng ở chợ, đã có tài khoản Người dân.

1. Chị đi ngang bãi đất trống gần nhà, thấy xà bần lẫn nệm cũ mới đổ trộm.
2. Chị mở Mini App trong Zalo. Không có màn đăng nhập; Trang chủ "WRMS · Phường Hòa Xuân" hiện ngay.
3. Chị chạm "Gửi phản ánh". B1: mở Lĩnh vực "Rác thải và vệ sinh môi trường", chọn "Đổ rác, xà bần trái phép". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn. Chạm Tiếp.
4. B2: dòng nhắc "Không chạm, chụp từ xa, không tự thu dọn." ở trên ô Thêm ảnh. Chị chụp hai ảnh. Mỗi ảnh nén và tải lên riêng; bộ đếm "2/5 ảnh".
5. B2: chị gõ một dòng mô tả. Chạm Tiếp.
6. B3: dòng giải thích hiện, chị chạm "Dùng vị trí hiện tại", Zalo hỏi quyền vị trí. Ghim hiện tại tọa độ GPS, dòng "Vị trí lấy từ: định vị điện thoại". Chị xác nhận vị trí, chạm Tiếp.
7. B4: chị xem lại bốn dòng Loại phản ánh, Ảnh, Mô tả, Vị trí; đọc dòng "Sau khi gửi không sửa hay rút lại được."; chạm Gửi. Bước đồng ý của PRD đã chuyển vào Đăng ký lần đầu (nhánh 1a); B4 chỉ hỏi lại khi nội dung đồng ý đổi phiên bản.
8. Xác nhận đã nhận hiện ngay, không chờ AI: "Đã nhận phản ánh", chip Đã gửi, thời điểm gửi, địa chỉ đọc từ tọa độ.
9. Hai ngày sau chị mở Mini App. Trang chủ có dòng "1 thông báo chưa đọc"; tab Thông báo có `Phản ánh "Đổ rác, xà bần trái phép" đã chuyển sang Đang xử lý.`
10. **ĐỈNH.** Một thông báo mới: phản ánh Đã xử lý xong. Chị mở Chi tiết: chip Đã xử lý xong trên nền xanh nhạt, ảnh chị chụp và ảnh hiện trường sau khi dọn đặt cạnh nhau (máy hẹp hoặc chữ lớn thì xếp trên dưới), dòng thời gian đủ bốn mốc. Chị biết đống xà bần đã được dọn mà không phải hỏi ai.

**Nhánh lỗi (edge của UJ-1).** Chị gửi ảnh chụp từ hôm qua khi GPS tắt. B3 không có GPS → Mini App lấy tọa độ EXIF của ảnh đầu tiên có tọa độ (chỉ có với ảnh chọn từ album), hiện thành ghim, "Vị trí lấy từ: vị trí trong ảnh" → không có EXIF thì "Chạm bản đồ để ghim vị trí." (hoặc "Đặt ghim ở giữa bản đồ" rồi Dịch ghim) → ghim ngoài phường Hòa Xuân thì Tiếp khóa và có câu giải thích; chạm bản đồ trong phường hoặc Dịch ghim vào trong thì đi tiếp.

### 1a. Lần đầu dùng (chị Lan, chưa có tài khoản)

Figma: [02 Trang chủ lần đầu](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-216), [04 Đăng ký 1/2](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-218), [05 Đăng ký 2/2](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-219).

1. Trang chủ trống: "Chưa có phản ánh nào."
2. Chị chạm "Gửi phản ánh". Mini App mở 2a, không vào B1.
3. 2a: "Vì sao cần số điện thoại" và câu giải thích. Chị chạm "Chia sẻ số điện thoại qua Zalo"; Zalo hỏi quyền `getPhoneNumber`; chị cho phép. Mini App sang 2b.
4. 2b: dòng số đã nhận (khi đã có), ba dòng tóm tắt nội dung đồng ý. Chị mở "Xem đầy đủ nội dung", đọc lướt, thu gọn.
5. **ĐỈNH.** Chị chạm "Tôi đồng ý" và vào thẳng B1. Không có ô họ tên ở cổng; họ tên sửa ở Hồ sơ (1e). Những lần sau chạm Gửi phản ánh không gặp lại hai màn này.

Nhánh lỗi: chị từ chối chia sẻ số → ở lại 2a, "Cần số điện thoại để gửi phản ánh." kèm lời giải thích, nút "Thử lại"; không vào được B1. Chị đọc lâu ở 2b, token số điện thoại hết hạn khi chạm "Tôi đồng ý" → về 2a với "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục."; chị chạm "Chia sẻ lại", đăng ký hoàn tất ngay, không phải đọc và đồng ý lại. Chị chạm quay lại khi chưa đồng ý → về 2a, rồi về Trang chủ; không gửi gì. Môi trường bật `SELF_ENTRY`: 2a là ô nhập số điện thoại và nút "Tiếp tục", không xác minh.

### 1b. Mất mạng lúc gửi (chị Lan, sóng yếu ở bãi đất trống)

Figma: [12 B4 mất mạng](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-226), [03 Trang chủ có bản nháp](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=18-217).

1. Ở B4 chị chạm Gửi; mạng mất.
2. B4 đổi thành "Không có kết nối mạng. Phản ánh đã được giữ làm bản nháp trên máy." Danh sách đã giữ: Loại phản ánh, mô tả, vị trí, ảnh đã tải lên; "Ảnh chưa tải lên phải chọn lại."
3. Chị chạm "Về Trang chủ" rồi đóng Mini App.
4. Về nhà, chị mở Mini App. Trang chủ có dòng "1 bản nháp chưa gửi" + "Mở lại".
5. Chị chạm "Mở lại" → B4 với dữ liệu nháp. Nếu thiếu ảnh, Mini App đưa về B2 để chọn lại.
6. **ĐỈNH.** Chị chạm Gửi lại → Xác nhận đã nhận. Chỉ có một phản ánh, dù lần gửi đầu có thể đã tới server (cùng `Idempotency-Key`).

Nhánh lỗi: server từ chối vì nghiệp vụ (ngoài phường, Loại phản ánh đã ẩn) → giữ bản nháp, hiện `message`, chị sửa rồi gửi lại. `UPLOAD_EXPIRED` → về B2, chọn lại ảnh. `CONSENT_REQUIRED` → 2b, rồi gửi lại cùng khóa.

### 1c. Sau đỉnh (chị Lan, vừa thấy ảnh sau khi dọn)

Figma: [23 Đã chấm sao](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-779), [21 Phản ánh của tôi](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-493).

1. Trên Chi tiết Đã xử lý xong, chị chạm sao thứ tư.
2. Chị chạm "Gửi đánh giá".
3. **ĐỈNH.** Khối chấm sao đổi thành "Đã đánh giá 4/5 sao"; không còn nút.
4. Chị chạm tab "Phản ánh": mọi phản ánh của chị, mới nhất trước, mỗi dòng có chip trạng thái.
5. Chị chạm một phản ánh cũ → Chi tiết của phản ánh đó.

Nhánh lỗi: chị không chấm → không bị nhắc. Mất mạng khi gửi đánh giá → "Chưa gửi được đánh giá." hoặc "Không có kết nối mạng.", Thử lại, số sao đã chọn còn giữ. Server trả `ALREADY_EXISTS` → hiện số sao đã lưu.

### 1d. Phản ánh khác cần bổ sung, và một phản ánh không được tiếp nhận (chị Lan)

Figma: [20 Thông báo](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-424), [25 Cần bổ sung thông tin](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=21-959), [26 Trả lời](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1125), [27 Không được tiếp nhận](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1164).

1. Thông báo: `Phản ánh "Nước thải xả ra kênh, mương" cần bổ sung thông tin.`
2. Chi tiết: chip "Cần bổ sung thông tin", khối "Cán bộ cần thêm thông tin" với nội dung yêu cầu nguyên văn, nút "Trả lời".
3. Trả lời Yêu cầu bổ sung: chị gõ hai dòng, thêm một ảnh, chạm "Gửi trả lời".
4. **ĐỈNH.** Về Chi tiết: dòng "Đã trả lời · thời điểm" thay khối yêu cầu, chip trở về Đang xử lý. Không có nút bổ sung nào khác.
5. Một phản ánh "Rác tồn đọng" khác có thông báo Không được tiếp nhận. Chi tiết: chip "Không được tiếp nhận", "Lý do" nguyên văn của cán bộ, "Phản ánh đã đóng, không mở lại." Không có nút sửa, rút hay mở lại.

Nhánh lỗi: ảnh tải lỗi trong lúc trả lời → hàng lỗi, Thử lại từng ảnh. Yêu cầu đã đóng → "Yêu cầu bổ sung này đã đóng." Chị mở lại phản ánh Không được tiếp nhận sau 90 ngày → vẫn thấy Lý do, Loại phản ánh, Khu vực; không có ảnh, mô tả, vị trí (`prd.md` FR-41).

### 1e. Hồ sơ (chị Lan, đã đăng ký) `[ASSUMPTION]`

1. Chị chạm tab "Hồ sơ": dòng "Chưa có họ tên" và số điện thoại đã chia sẻ.
2. Chị chạm dòng họ tên, gõ họ tên, lưu. Dòng hiện họ tên mới.
3. Chữ trong Mini App nhỏ với chị. Chị mở mục "Cỡ chữ", chọn "Lớn" (mục này chỉ có khi webview Zalo không theo cỡ chữ hệ thống).
4. **ĐỈNH.** Mọi màn đổi cỡ chữ ngay; lần sau mở Mini App vẫn giữ cỡ đó.

Nhánh lỗi: lưu họ tên khi mất mạng → lỗi dưới ô, chữ đã gõ còn giữ, Thử lại. Chị chạm "Đổi số điện thoại" → 2a; từ chối chia sẻ thì giữ số cũ, về Hồ sơ.

### UJ-8. Chị Mai báo tiếng karaoke lúc nửa đêm, và anh Khoa báo cá chết hàng loạt trên sông

Figma: [28 Chi tiết Ngoài thẩm quyền](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1243) (anh Khoa).

**Chị Mai:**

1. 23 giờ 20 chị gửi Loại phản ánh "Karaoke, loa kéo", mô tả "hát to quá nửa đêm". Ảnh vẫn bắt buộc với Tiếng ồn.
2. Thông báo Đã tiếp nhận, rồi Đang xử lý. Chị không thấy tên Đơn vị xử lý hay Nhiệm vụ nào (`prd.md` FR-31).
3. **ĐỈNH.** Khi các Nhiệm vụ được nghiệm thu, thông báo Đã xử lý xong; Chi tiết có cặp ảnh trước/sau và khối chấm sao.

Nhánh lỗi: Đơn vị chủ trì không có Minh chứng đã duyệt → Chi tiết Đã xử lý xong không có ảnh sau, dòng "Chưa có ảnh sau xử lý." `[ASSUMPTION]` (Open Questions 3).

**Anh Khoa** (edge của UJ-8):

1. Anh thấy cá chết nổi dọc một đoạn sông dài. Mở Mini App, chạm Gửi phản ánh.
2. B1: Lĩnh vực "Ô nhiễm nguồn nước", Loại phản ánh "Nước sông, hồ đổi màu, cá chết". Không có khối lưu ý an toàn (không phải Lĩnh vực thí điểm).
3. B2 đến B4, Gửi → Xác nhận đã nhận.
4. Ở phường, Admin đóng Nhóm với lý do "Ngoài thẩm quyền", ghi chú "đã báo tổng đài 1022 của thành phố".
5. Thông báo của anh: phản ánh ngoài thẩm quyền của phường, kèm ghi chú đó.
6. **ĐỈNH.** Chi tiết: chip "Ngoài thẩm quyền", câu "Việc này không thuộc thẩm quyền của phường. Gọi 1022, tổng đài của thành phố, để được hướng dẫn.", "Ngoài thẩm quyền của phường", ghi chú "đã báo tổng đài 1022 của thành phố", nút "Gọi 1022 · Tổng đài thành phố", "Phản ánh đã đóng, không mở lại." Anh biết vì sao phường không xử lý và biết gọi ai.

### UJ-9. Cô Hoa báo bãi rác có kim tiêm và can hóa chất, và không cán bộ nào phải tự dọn

Figma: [29 Chi tiết Có chất thải nguy hại](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=22-1350).

1. Cô Hoa dạy mầm non. Cạnh trường có đống rác mới đổ, lẫn bơm kim tiêm và hai can dán nhãn hóa chất.
2. B1: "Rác thải và vệ sinh môi trường" → "Rác tồn đọng". Khối lưu ý an toàn hiện ngay dưới dòng vừa chọn và được đọc lên: không chạm, chụp từ xa, không tự thu dọn.
3. B2: dòng nhắc an toàn ở trên ô Thêm ảnh; cô đứng xa và chụp theo lưu ý. B3, B4, Gửi → Xác nhận đã nhận.
4. AI gắn Cờ nguy hại Chờ xác nhận. Mini App của cô không hiện gì về việc này.
5. Admin xác nhận Cờ. Cô nhận thông báo: "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng", kèm lời khuyên không tự tiếp xúc hay thu dọn.
6. Chi tiết: chip Đang xử lý, nhãn nguy hại, khối nguy hại ngay dưới đầu trang với "Gọi 115 · Cấp cứu" và "Gọi 114 · Cứu nạn, cứu hộ" xếp một cột.
7. **ĐỈNH.** Cán bộ ghi Kết thúc xử lý nguy hại "hiện trường sạch". Cô nhận thông báo Đã xử lý xong kèm ảnh sau xử lý. Chi tiết: cặp ảnh trước/sau; nhãn nguy hại và khối nguy hại không còn.

Nhánh lỗi: AI nhận nhầm, Admin gỡ Cờ Đã xác nhận → cô nhận thông báo đính chính; nhãn và khối biến mất. Kết luận "còn chất thải thông thường" → nhãn nguy hại biến mất, phản ánh vẫn Đang xử lý theo luồng thường.

## Inspiration & Anti-patterns

- **Cổng Dịch vụ công quốc gia** (https://vpcp.dichvucong.gov.vn/p/home/dvc-trang-chu.html). **Lấy:** tông ấm (đỏ gạch, nâu cam, nền kem); cách chia danh mục có icon nét mảnh, áp cho chọn Lĩnh vực/Loại phản ánh. **Không lấy:** Quốc huy, logo, hoa văn nguyên bản; dải đỏ phủ mảng đầu trang (hướng A, không chọn).
- **Cổng thông tin Đà Nẵng** (https://danang.gov.vn/vi/trang-chu). Người dùng chọn là tham khảo làm tốt. **Không lấy:** xanh dương chủ đạo, logo, biểu trưng. **Lấy:** memlog không ghi điểm cụ thể; không có quyết định thiết kế nào dựa vào nguồn này.
- **Apple Human Interface Guidelines.** **Lấy:** nguyên tắc rõ ràng, tiết chế, phân cấp, khoảng trắng, vùng chạm từ 44pt. **Không lấy:** hình thức iOS trên Android.
- **Zalo.** **Không lấy:** màu xanh Zalo và giao diện trò chuyện. Mini App phải có cá tính riêng của chính quyền phường.
- **Hướng hình ảnh không chọn:** A Công vụ (dải đỏ đặc, họa tiết bậc thang), C Mù tạt ấm (mảng vàng lớn, bóng, nút viên thuốc, chữ 800), D Phiếu hồ sơ (khung hai nét, chữ hoa, họa tiết thoi).
- **Bị loại:** xưng hô và chào tên; enum tiếng Anh; thuật ngữ kỹ thuật cho Người dân ("GPS", "ranh giới"); thông báo đẩy (không có ở v1); hiển thị phản ánh của người khác (`prd.md` FR-31); sửa hay rút phản ánh sau khi gửi (ngoài MVP); xin quyền không giải thích.

## Responsive & Platform

Một bề mặt: điện thoại, chiều dọc, webview Zalo. Bố cục một cột, co giãn theo chiều rộng. Khung thiết kế trên Figma 375 × 812; thêm bản 320px cho Chi tiết Đã xử lý xong và B3 Vị trí để kiểm reflow, và bản 320 cho Chi tiết Có chất thải nguy hại vì nút "Gọi 114 · Cứu nạn, cứu hộ" xuống hai dòng (Open Questions của DESIGN.md). Figma: section [Kiểm reflow 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-2) gồm [Chi tiết Đã xử lý xong · 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-3), [B3 Vị trí · 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-149), [Chi tiết Có chất thải nguy hại · 320](https://www.figma.com/design/f7jpZyWzYK4uQsQOl19yYC?node-id=23-222). Chiều rộng tối thiểu hỗ trợ 320px. Chữ tính bằng `rem`, gốc 16px. Không có bố cục máy tính bảng.

| Ràng buộc | Ảnh hưởng UX | Nguồn |
| --- | --- | --- |
| Đã chạy trên iPhone 13 (iOS 18.7), bản Development, ngày 22/11. **Chưa quan sát Android.** | Mọi quyết định về cỡ chữ, bàn phím, vùng an toàn, nút Back phải kiểm lại trên Android | `ARCHITECTURE-SPINE.md` Rủi ro |
| Chiều rộng 320-359px, hoặc cỡ chữ từ 125% | Cặp ảnh trước/sau một cột; lưới ảnh hai cột; `wizard-footer` có thể thành tĩnh | Quyết định 23/11; `review-accessibility.md` |
| Cỡ chữ trong webview chưa rõ có theo hệ thống | Chữ bằng `rem`; mục "Cỡ chữ" ở Hồ sơ chỉ bật nếu kiểm máy thật thấy không theo | `prd.md` NFR-7; memlog 23/11 |
| Không có LocalStorage, SessionStorage, Cookie; lưu bằng `nativeStorage` | Token phiên, bản nháp, mức Cỡ chữ nằm trong `nativeStorage`. Trình giả lập `zmp start` không hỗ trợ `nativeStorage`, nên bản nháp chỉ kiểm được trên máy thật | `chot-2026-10-29.md` mục 4; `ARCHITECTURE-SPINE.md` S8 |
| Gói app ≤ 10 MB, mỗi file ≤ 3 MB (CI chặn) | Không web font, không ảnh minh họa nặng; icon SVG nhỏ, chỉ nhúng icon dùng tới; thư viện bản đồ tính vào gói | `ARCHITECTURE-SPINE.md` R2, S6 |
| S6: Google Maps JS trong webview Mini App **chưa chạy trên điện thoại** | B3 phải chạy được với cả Google Maps và Leaflet 1.9.4 + tile raster. Spine chỉ đặc tả ghim, ranh giới, nút điều khiển, nguồn vị trí; nền bản đồ do thư viện vẽ. Nguồn tile cho Leaflet chưa có | `ARCHITECTURE-SPINE.md` S6; `epics.md` Story 2.3 |
| S8: bản nháp sống qua khởi động lại **chưa chạy trên điện thoại** | Thiết kế theo phương án dự phòng: nháp giữ chữ, vị trí, `uploadId`; ảnh chưa tải phải chọn lại | `ARCHITECTURE-SPINE.md` S8 |
| S10: EXIF chỉ có với ảnh chọn từ album có vị trí; ảnh chụp ngay và PNG không có | Nhánh EXIF ở B3 hiếm khi có dữ liệu với ảnh chụp tại chỗ; GPS và ghim là đường chính | `ARCHITECTURE-SPINE.md` S10 |
| Quyền `getPhoneNumber`, `getLocation` cho Người dân thật **chờ Zalo xét duyệt**; token số điện thoại hết hạn sau 2 phút | Lời giải thích xin quyền là bắt buộc (§ Voice and Tone); có câu riêng cho token hết hạn | `ARCHITECTURE-SPINE.md` M14; `chot-2026-10-29.md` mục 2.2; `.working/source-digest.md` 6.1 |
| Cấu hình nguồn số điện thoại: `ZALO` (mặc định, `demo` dùng) hoặc `SELF_ENTRY` (tự nhập, không xác minh, lưu `phoneVerified=false`) | 2a có hai biến thể: nút chia sẻ qua Zalo, hoặc ô nhập số (10 chữ số bắt đầu bằng 0, hoặc +84 kèm 9 chữ số; lỗi theo trường) | `ARCHITECTURE-SPINE.md` AD-6 quy tắc 4; `epics.md` Story 1.9 |
| Ảnh album có thể là PNG, lớn hơn 7 MB | Nén trên máy về ≤ 2 MB trước khi tải; ô ảnh hiện trạng thái đang tải | `ARCHITECTURE-SPINE.md` S1, AD-14 |
| Không thông báo đẩy cho Người dân ở v1 | Huy hiệu và dòng chưa đọc ở Trang chủ là kênh duy nhất | `prd.md` FR-32 |
| Chỉ light mode | Khai báo bảng màu sáng; không theo dark mode của hệ thống hay của Zalo | memlog |
| Vùng an toàn đáy (thanh home của iPhone, thanh cử chỉ của Android) | Thanh tab và chân wizard cộng thêm vùng an toàn | — |

## Quyền riêng tư và đồng ý (FR-8)

- **Chỗ hiện.** Đồng ý nằm ở màn 2b của Đăng ký lần đầu, sau 2a (số điện thoại). Những lần gửi sau không hỏi lại. Khi nội dung đồng ý đổi phiên bản: chạm Gửi ở B4 mở 2b, đồng ý xong về B4 và gửi tiếp `[ASSUMPTION: chờ xác nhận]`. Server trả `CONSENT_REQUIRED` lúc gửi cũng mở 2b.
- **Nội dung** do server cấp theo phiên bản (`GET /resident/consent`), Mini App không viết cứng. Phạm vi nội dung theo `prd.md` FR-8, §8.1 và `epics.md` Story 2.1.
- **Tóm tắt ba dòng** ở đầu 2b, câu không xưng hô, diễn đạt lại từ `prd.md` §8.1 `[ASSUMPTION]`; phải duyệt lại mỗi khi nội dung đồng ý đổi phiên bản:
  1. "Ảnh, mô tả, vị trí và số điện thoại được dùng để xử lý phản ánh."
  2. "Cán bộ UBND phường xem để xử lý; khi cần chuyển lên cấp trên, có thể gửi kèm ảnh, mô tả và vị trí."
  3. "Họ tên và số điện thoại không gửi ra ngoài UBND phường."
- **Chi tiết** nằm sau dòng gập mở "Xem đầy đủ nội dung", đóng sẵn: mỗi mục một tiêu đề nhỏ và câu ngắn, cuộn trong màn.
- Nút "Tôi đồng ý" là hành động rõ ràng; không có ô đánh dấu sẵn.
- **Không đồng ý** → không gửi được; quay lại màn trước, giữ nội dung đã nhập (`epics.md` Story 2.1).
- **Token số điện thoại hết hạn** (token của `getPhoneNumber` sống 2 phút): Mini App giữ tình trạng đã đồng ý trong phiên đăng ký, về 2a với câu lỗi riêng; chia sẻ lại xong thì hoàn tất đăng ký, không bắt đọc và đồng ý lại. Thời điểm backend đổi token chưa chốt (Open Questions 8).
- **Người dân chỉ thấy phản ánh của mình.** Đây là nơi duy nhất ghi quy tắc này; các mục khác trỏ về đây. Không thấy ảnh, mô tả của Người gửi khác cùng Nhóm; không thấy tên cán bộ, Đơn vị xử lý, nội dung Nhiệm vụ (`prd.md` FR-31).
- **Không có** mục rút đồng ý hay xóa tài khoản ở v1; quy tắc chưa có (Open Questions 16).

## An toàn chất thải nguy hại

Đây là nơi duy nhất ghi quy tắc hiện lưu ý và cảnh báo nguy hại; các mục khác trỏ về đây. Câu chữ ở § Voice and Tone.

- **Trước khi chụp (B1).** Chọn Loại phản ánh thuộc Lĩnh vực thí điểm (Rác thải và vệ sinh môi trường) thì `safety-note` hiện **ngay dưới dòng Loại vừa chọn**, không ở cuối danh sách. Khối được cuộn vào vùng nhìn, đọc một lần qua `role="status"` kèm tiêu đề "Lưu ý an toàn", và gắn với radio đang chọn bằng `aria-describedby`. Đổi sang Loại khác thì khối ẩn. Không hiện với Lĩnh vực khác. Không chặn đi tiếp (`prd.md` FR-6).
- **Lúc chụp (B2).** Khi Loại phản ánh thuộc Lĩnh vực thí điểm, một dòng nhắc "Không chạm, chụp từ xa, không tự thu dọn." đứng phía trên ô Thêm ảnh, kèm icon cảnh báo. Không chặn.
- **Sau khi gửi (Chi tiết và danh sách).** Chỉ khi Cờ nguy hại của Nhóm ở Đã xác nhận:
  - Nhãn nguy hại (icon tam giác cảnh báo và câu "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng") trên dòng danh sách, ở dòng riêng dưới chip, và ở đầu Chi tiết.
  - `safety-note-hazard` ngay dưới đầu Chi tiết, `role="region"` có nhãn "Cảnh báo chất thải nguy hại": nhãn nguyên văn, lời khuyên an toàn, hai nút "Gọi 115 · Cấp cứu" và "Gọi 114 · Cứu nạn, cứu hộ" xếp một cột, dòng số điện thoại dạng chữ.
- **Không hiện** khi Cờ Chờ xác nhận, khi Cờ bị gỡ, khi Cờ Đã xử lý (`epics.md` Story 12.21). Gỡ Cờ Đã xác nhận thì có thông báo đính chính (`prd.md` FR-32).
- **Không bao giờ hiện** nhãn AI, độ tin cậy, nguồn của Cờ cho Người dân (`epics.md` Story 12.21).
- Câu chữ bình tĩnh, nguyên văn PRD; không chữ in hoa, không biểu tượng còi báo động. Dấu hiệu nhận ra khối là icon và viền bao, không phải màu nền.

## Offline và bản nháp

- **Chỉ luồng gửi có bản nháp.** Các màn khác cần mạng; mất mạng thì hiện trạng thái lỗi kèm Thử lại (`prd.md` NFR-10; `ARCHITECTURE-SPINE.md` AD-19).
- **Khi nào tạo:** lệnh gửi thất bại vì mất mạng hoặc không nhận được phản hồi (`epics.md` Story 2.8). Không tạo khi người dùng thoát luồng giữa chừng `[ASSUMPTION]`.
- **Giữ gì:** Loại phản ánh, mô tả, vị trí và nguồn, `uploadId` của ảnh đã tải lên, `Idempotency-Key`. Ảnh chưa tải lên phải chọn lại (phương án S8). Lưu trong `nativeStorage`.
- **Thời hạn ảnh đã tải:** ảnh chưa gắn bị dọn sau một thời hạn trong setting, không ngắn hơn thời gian client giữ bản nháp; dùng `uploadId` đã bị dọn trả `UPLOAD_EXPIRED` (`ARCHITECTURE-SPINE.md` AD-14 quy tắc 2). Mini App chưa biết thời hạn này nên chưa hiện "Ảnh còn giữ đến HH:mm" (Open Questions 12).
- **Khi ảnh hết hạn:** về B2, câu lỗi qua `role="alert"`; Loại phản ánh, mô tả, vị trí không mất. Trong cùng phiên, ảnh còn trên máy tải lại bằng một chạm Thử lại; sau khi khởi động lại phải chọn lại `[ASSUMPTION]`.
- **Vào lại:** dòng bản nháp ở Trang chủ → B4 với dữ liệu nháp; thiếu ảnh thì về B2.
- **Gửi lại:** chỉ khi người dùng chạm; không tự gửi nền. Tải ảnh còn thiếu trước, rồi gửi lệnh với cùng `Idempotency-Key`. Thành công thì xóa bản nháp và mở Xác nhận đã nhận.
- **Xóa bản nháp:** trên B4 của bản nháp có liên kết "Xóa bản nháp", hỏi xác nhận bằng `modal`; xóa khỏi máy (`epics.md` Story 2.8).
- **Số bản nháp:** một `[ASSUMPTION]` (wireframe chỉ vẽ một).
- **Trả lời Yêu cầu bổ sung** không dùng hàng đợi bản nháp: mất mạng thì giữ chữ trên màn và Thử lại với cùng khóa; đóng Mini App là mất (`epics.md` Story 5.7).

## Open Questions

Không câu nào chặn việc dựng Figma (memlog 23/11). Mỗi câu ghi chủ trả lời.

1. **Bản đồ lỗi khi đã có GPS hoặc EXIF: cho gửi hay chặn.** Spine theo cách hiểu của Story 2.7 (cho gửi, ghi rõ bản đồ không hiện). Chủ: PRD/epics. Nguồn: `epics.md` Story 2.3, 2.7 "Cần chốt"; `.working/source-digest.md` 9.C.
2. **Địa chỉ chỉ hiện sau khi gửi**, không hiện ở B3 và B4. Spine theo cách hiểu này. Chủ: PRD/epics. Nguồn: `epics.md` Story 2.3, 2.6 "Cần chốt".
3. **Ảnh sau khi Completed mà Đơn vị chủ trì không có Minh chứng đã duyệt.** Story đang hiểu: không hiện ảnh; spine thêm dòng "Chưa có ảnh sau xử lý." `[ASSUMPTION]`. Chủ: PRD/epics. Nguồn: `epics.md` Story 9.4 "Cần chốt".
4. **Thông báo khi tách Phản ánh khỏi Nhóm đã Received hoặc In Progress về Submitted.** Chưa có loại thông báo; chip của Người gửi sẽ lùi về "Đã gửi" mà không có giải thích. Chủ: PRD/epics. Nguồn: `epics.md` Story 9.1 "Cần chốt"; `.working/source-digest.md` M-9.
5. **Độ dài tối đa của mô tả** chưa chốt (đặt trong setting). Chủ: PRD. Nguồn: `prd.md` FR-6; `epics.md` Story 2.2, 2.4 "Cần chốt".
6. **Người dân tìm thấy Mini App bằng cách nào** (mã QR, đường dẫn, Zalo OA). Mini App chưa phát hành, phường chưa có Zalo OA; nguồn không nêu kênh nào. Chủ: PRD/nhóm triển khai. Nguồn: `chot-2026-10-29.md` quyết định 9, 11; `ARCHITECTURE-SPINE.md` Deferred.
7. **Hỏi lại đồng ý khi đổi phiên bản đặt ở B4** (chạm Gửi mở 2b). Memlog ghi `(assumption)` "hiện lại lúc vào màn gửi kế tiếp", rồi `(override)` chuyển sang B4; wireframe ghi "chờ xác nhận". Chủ: PRD (FR-8). Nguồn: memlog; `prd.md` FR-8.
8. **Backend đổi token `getPhoneNumber` ngay khi Zalo trả về.** Token sống 2 phút; nếu backend chỉ đổi khi người dùng chạm "Tôi đồng ý" ở 2b, người đọc chậm sẽ gặp token hết hạn (spine đã có câu lỗi và giữ tình trạng đồng ý). Đổi ngay ở 2a tránh lỗi, nhưng số điện thoại tới backend trước bước đồng ý, đúng câu Story 2.1 "Cần chốt" (5). Chủ: kiến trúc (AD-6), cùng PRD (FR-8). Nguồn: `review-accessibility.md`; `.working/source-digest.md` 6.1; `epics.md` Story 1.9, 2.1; `ARCHITECTURE-SPINE.md` AD-6.
9. **Chọn Khu vực thô khi không có GPS ở B3.** Người không dùng được bản đồ (trình đọc màn hình, run tay) đặt ghim không chính xác dù có Dịch ghim. Đề xuất: khi quyền vị trí bị từ chối và không có vị trí trong ảnh, cho chọn Khu vực (Hòa Xuân, Hòa Châu, Hòa Phước) làm vị trí thô. Đây là đổi nghiệp vụ của FR-7 (hiện bắt buộc tọa độ); spine chưa áp. Chủ: PRD (FR-7). Nguồn: `review-accessibility.md`; `prd.md` FR-7; `epics.md` Story 2.3.
10. **Câu chữ nháp chờ duyệt:** các câu `[ASSUMPTION]` ở § Voice and Tone, lời giải thích xin quyền, tóm tắt đồng ý ba dòng, nhãn wireframe tự thêm ("Đã tiếp nhận", "Cần bổ sung thông tin", "Đã nhận phản ánh của bạn" đổi thành "Đã nhận phản ánh", "Không có kết nối mạng"). Chủ: người dùng, sau thử với người dân. Nguồn: memlog `(assumption)`.
11. **Thông báo đính chính khi gỡ Cờ Đã xác nhận** và **lời khuyên an toàn đầy đủ** ở khối nguy hại: nguồn chỉ có ý "không tự tiếp xúc, không tự thu dọn", chưa có câu nguyên văn. Chủ: PRD. Nguồn: `prd.md` FR-32; `epics.md` Story 9.3, 12.21.
12. **Bản nháp và thời hạn ảnh.** Thoát luồng gửi giữa chừng có giữ bản nháp không (NFR-10 chỉ nói gửi thất bại); số bản nháp tối đa; thời hạn giữ nháp so với thời hạn giữ ảnh chưa gắn; Mini App có nhận được thời hạn của `uploadId` để hiện "Ảnh còn giữ đến HH:mm" không. Chủ: PRD (NFR-10), kiến trúc (AD-14). Nguồn: `prd.md` NFR-10; `epics.md` Story 2.8 "Cần chốt"; `ARCHITECTURE-SPINE.md` AD-14.
13. **Hành vi webview Zalo chưa kiểm:** `tel:` và API tương ứng của zmp-sdk trên iOS và Android; cách mở lại quyền ảnh, vị trí đã từ chối; nút Back của Android; `getLocation` có trả sai số không. Chủ: nhóm dev, kiểm trên máy thật. Nguồn: không có trong nguồn; `review-accessibility.md`.
14. **VoiceOver, TalkBack, cỡ chữ hệ thống trong webview Zalo** chưa kiểm (vai trò của `Snackbar`, `Sheet`, `Modal`, `BottomNavigation`; tiêu điểm khi đổi màn; giảm chuyển động); kết quả quyết định có bật mục Cỡ chữ. Chưa quan sát Android. Chủ: nhóm dev, kiểm trên máy thật. Nguồn: `prd.md` NFR-7; `ARCHITECTURE-SPINE.md` Rủi ro.
15. **Nguồn tile cho Leaflet** nếu S6 không đạt. Chủ: kiến trúc. Nguồn: `ARCHITECTURE-SPINE.md` S6.
16. **Rút đồng ý, xóa tài khoản, thời hạn lưu phản ánh** (đang tạm 24 tháng) chưa có quy tắc; Hồ sơ không có mục này ở v1. Chủ: PRD. Nguồn: `prd.md` §8.1, §14 câu 10, 11.
17. **Thời điểm gọi `getLocation`.** Spine chỉ gọi khi chạm "Dùng vị trí hiện tại" ở lần đầu, để lời giải thích hiện trước hộp hỏi quyền; Story 2.7 gọi ngay khi mở bước. Chủ: epics (Story 2.7). Nguồn: `epics.md` Story 2.7; `addendum.md` (xét duyệt quyền).
