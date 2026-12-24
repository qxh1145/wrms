# Source digest cho thiết kế UX — WRMS (22/11/2026)

Quy ước nguồn (đường dẫn gốc `_bmad-output/planning-artifacts/`):
- `scp` = `sprint-change-proposal-2026-11-22.md`
- `epics` = `epics.md`
- `spine` = `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`
- `prd` = `prds/prd-DATN-2026-10-23/prd.md`; `prd-add` = `.../addendum.md`
- `brief` = `briefs/brief-DATN-2026-10-23/brief.md`; `brief-add` = `.../addendum.md`
- `chot` = `chot-2026-10-29.md`; `luong` = `de-xuat-phan-luong-2026-10-29.md`
- `research` = `research/domain-phong-ban-ubnd-phuong-hoa-xuan-2026-10-29/research.md`

Thứ tự ưu tiên khi mâu thuẫn: scp > epics > spine > prd/prd-add > brief > chot/luong/research. Lưu ý: `brief` và `brief-add` là bản 23/10, đã lỗi thời ở nhiều điểm (xem mục 9, M-1). `epics` ghi rõ "Dự án chưa có tài liệu UX" (`epics#UX Design Requirements`); `scp#2 Tài liệu khác` ghi "UX: Không có tài liệu UX".

---

## 1. Vai trò (actor)

Tên nguyên văn theo `prd#4 Thuật ngữ`; mã enum theo `spine#Consistency Conventions (Enum)`.

| Vai trò (nguyên văn) | Mã | Bề mặt | Thiết bị / bối cảnh | Số lượng ước tính |
| --- | --- | --- | --- | --- |
| **Người dân (Resident)** | `RESIDENT` | **Zalo Mini App** (không có app riêng, không có web) | Điện thoại cá nhân; gửi ngoài hiện trường (chụp ảnh rác, cống...), theo dõi sau. Phiên tự động, không mật khẩu | Dân số phường 85.580 (`research#5`); lượng phản ánh thiết kế ~100/tháng, đỉnh 50/ngày (`prd#7 NFR-3`). Không nêu số người dân dùng |
| **Cán bộ phường (Ward Officer)** | `WARD_OFFICER` | **Web** (Chrome, Edge bản mới, màn hình từ 1366 px). Riêng các màn chụp ảnh hiện trường dùng được trên **trình duyệt điện thoại** qua `<input type="file" accept="image/*" capture>`; không đăng nhập app mobile | Văn phòng (xử lý trên Nhóm mình phụ trách) và hiện trường (chụp ảnh xác minh, kiểm tra, gỡ Cờ, kết thúc nguy hại) (`prd#7 NFR-7`; `chot#7 quyết định 19`) | "một hoặc vài" (`prd#2 CXM-4`); 20 tài khoản cán bộ đồng thời (`prd#7 NFR-3`) |
| **Cán bộ phụ trách** | (không phải vai trò riêng) | Web | Là Cán bộ phường mà Admin chuyển một Nhóm tới (`prd#4`) | — |
| **Cán bộ phòng ban (Task Assignee)** | `TASK_ASSIGNEE` | **App mobile riêng Flutter, Android trước** (APK cài tay, không lên store; iOS chỉ nếu còn thời gian) | Điện thoại ngoài hiện trường: xem việc, chụp Minh chứng, báo chất thải nguy hại, nhận push (`prd#7 NFR-7`; `spine#A1-A7`; `chot#6, quyết định 16, 18`) | Không nêu; Phòng Kinh tế, Hạ tầng và Đô thị có thể 7-10 người/phòng, độ tin cậy thấp (`research#2.2`, `#5`) |
| **Trưởng nhóm** | (không phải vai trò riêng) | App mobile | Thành viên Nhóm xử lý là Người nhận; thành viên khác chỉ xem, trừ nút "Báo chất thải nguy hại" (`prd#4`, `prd#FR-24`, `FR-42`) | — |
| **Lãnh đạo (Ward Leader)** | `WARD_LEADER` | **Web**, chỉ xem | Chủ tịch, Phó Chủ tịch UBND phường; xem trước giao ban (`prd#3.3 UJ-10`) | 1 Chủ tịch + 2 Phó Chủ tịch (`research#5`) |
| **Admin** | `ADMIN` | **Web** | Cán bộ UBND phường làm đầu mối tiếp nhận, kiêm quản trị hệ thống (`prd#4`). Chuẩn bị cho phiên làm việc ở văn phòng | Giả định 1 người (`prd#2 CXM-4`); chưa chốt (`prd#14 câu 46`) |
| AI Module | actor phụ | Server | Không có giao diện; ảnh hưởng UI qua nhãn (mục 6) | — |
| Notification Service, Map Service, System Timer | actor phụ | Bên ngoài / server | Notification Service chỉ đẩy tới Cán bộ phòng ban (`prd#4`) | — |

Không phải người dùng v1: tình nguyện viên, Công an phường (chỉ là Đơn vị xử lý ở chế độ "phối hợp ngoài hệ thống", không có tài khoản), cơ quan cấp thành phố, cán bộ của Góp ý Đà Nẵng/1022/Zalo, Người dân xem phản ánh của người khác (`prd#3.2`; `chot#1 quyết định 13`).

Quy tắc: mỗi tài khoản đúng một vai trò, mỗi Cán bộ phòng ban thuộc đúng một Đơn vị xử lý `[ASSUMPTION]` (`prd#4 Tài khoản`, `Đơn vị xử lý`). Ánh xạ vai trò-bề mặt cố định, đăng nhập sai nền tảng báo lỗi `WRONG_PLATFORM` kèm tên nền tảng đúng (`prd#FR-2`; `spine#AD-5 quy tắc 3`).

Hành trình mẫu (nhân vật hư cấu, `[ASSUMPTION]`): chị Lan, chị Mai, anh Khoa, cô Hoa (Người dân); chị Hà (Admin); anh Minh (Cán bộ phụ trách); anh Tuấn, chị Thu (Cán bộ phòng ban); chị Phương (Phó Chủ tịch) (`prd#3.3 UJ-1 đến UJ-10`).

---

## 2. Nhu cầu / chức năng theo vai trò

Phạm vi: toàn bộ FR-1 đến FR-63 (trừ FR-46 đến FR-49, FR-54 đã bỏ 29/10) nằm trong MVP (01/01/2027 đến 30/04/2027), pilot cho Hòa Xuân (`prd#10.1`). `scp#3`: change 22/11 là **Minor**, "không thêm, bớt hay đổi thứ tự epic và story", "MVP không đổi" (`scp#4 PRD`). **Không có gì bị cắt theo change 22/11.** Chỉ có thứ hoãn (xem cuối mục). Thứ tự cắt giảm khi trễ tiến độ ở `prd#10.3` (cắt trước: bản đồ điểm nóng FR-36, AI Sàng lọc FR-9, dashboard FR-37, Nhóm xử lý FR-24, đánh giá sao FR-45, Xác minh hiện trường FR-20 + chuyển quyền FR-18, Yêu cầu bổ sung FR-21 + đổi Hạn chót, thông báo trình duyệt + Nhãn ảnh FR-60 một phần).

### 2.1 Người dân (Mini App)
Đánh dấu `[cắt được]` = nằm trong danh sách cắt giảm khi trễ (`prd#10.3`).
- Đăng ký qua tài khoản Zalo, xin số điện thoại, bắt buộc để gửi được: FR-1 (Story 1.8, 1.9) (`prd#FR-1`). Hồ sơ: họ tên tùy chọn + số điện thoại (Story 1.10; `epics#1.10 Cần chốt`).
- Đồng ý xử lý dữ liệu cá nhân khi gửi, đồng ý lại khi đổi phiên bản: FR-8 (Story 2.1).
- Gửi phản ánh: Loại phản ánh, mô tả (tùy chọn), 1-5 ảnh (bắt buộc, kể cả Tiếng ồn/Không khí), vị trí (bắt buộc): FR-6 (Story 2.2, 2.4). Lưu ý an toàn cố định khi chọn Loại thuộc Lĩnh vực thí điểm Rác (không chạm kim tiêm, hóa chất, pin, ắc quy; chụp từ xa) (`prd#FR-6`).
- Xác định vị trí: GPS, EXIF ảnh nếu có, hoặc ghim bản đồ; kéo ghim được; chặn ngoài ranh giới phường: FR-7 (Story 2.3, 2.7).
- Màn xác nhận đã nhận kèm địa chỉ đọc từ tọa độ (Story 2.6).
- Bản nháp khi mất mạng, gửi lại không trùng: NFR-10 (Story 2.5, 2.8).
- Tra cứu tiến độ: danh sách phản ánh của mình, trạng thái, mốc thời gian, lý do từ chối, ảnh sau xử lý khi Completed: FR-31 (Story 9.2, 9.4). Phản ánh Closed hiện "Ngoài thẩm quyền của phường" + ghi chú + tổng đài 1022. Nhóm có Cờ Đã xác nhận hiện nhãn "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" + lời khuyên an toàn + số 115, 114 (`prd#FR-31`; Story 12.21).
- Danh sách thông báo trong Mini App (không có push): FR-32, FR-44 (Story 9.3).
- Trả lời Yêu cầu bổ sung bằng chữ và ảnh, chỉ khi có yêu cầu đang mở, không có nút bổ sung tự do: FR-21 `[cắt được]` (Story 5.7).
- Đánh giá 1-5 sao khi Completed, một lần, không mở lại phản ánh: FR-45 `[cắt được]` (Story 9.14).
- Người dân không thấy phản ánh/ảnh của Người gửi khác trong cùng Nhóm; không thấy tên cán bộ, Đơn vị, nội dung Nhiệm vụ `[ASSUMPTION]` (`prd#FR-31`).
- **Ngoài MVP:** sửa/rút lại phản ánh đã gửi; phản hồi khi Completed mà hiện trường chưa sạch (không mở lại phản ánh); hiển thị công khai; làm mờ mặt/biển số (`prd#9`, `#10.2`).

### 2.2 Admin (web)
- Hàng chờ theo Nhóm phản ánh: Phản ánh đại diện, số Phản ánh, Mức cuối/Mức gợi ý, số Ảnh bị gắn cờ, nhãn "đang phân tích", "chưa phân tích", "đề xuất gom"; sắp theo Mức, lọc theo Lĩnh vực/Loại/Mức/Đơn vị chủ trì gợi ý; Nhóm có Cờ Chờ xác nhận luôn đứng đầu nhãn đỏ; danh sách Nhóm nguy hại toàn phường: FR-13 (Story 4.1, 4.8, 12.13).
- Xem chi tiết Nhóm và từng Phản ánh; ghi lượt xem mở/đóng để đo SM-1: FR-38 (Story 4.2).
- Xác nhận/bác Đề xuất gom (Story 4.9); tách (4.5); gộp (4.4): FR-14. Chỉ Admin, kể cả Nhóm đã chuyển.
- Quyết định Ảnh bị gắn cờ (giữ/loại): FR-15 (Story 4.10) `[cắt được cùng AI Sàng lọc]`. **Theo scp 22/11: Admin quyết định cả khi Nhóm đã Received/In Progress; Cán bộ phụ trách không quyết định** (`scp#4 Đề xuất 6`; `prd#FR-15`).
- Sửa Loại phản ánh (theo gợi ý Nhãn ảnh) khi Nhóm ở Submitted, đổi Phản ánh đại diện: FR-13, FR-58 (Story 4.7, 12.23).
- Từ chối Phản ánh kèm lý do: FR-17 (Story 4.6).
- **Tiếp nhận và chuyển một thao tác**: bắt buộc chọn Cán bộ phường (danh sách hiện số Nhóm đang mở của mỗi người, không tự gợi ý người), thấy Gợi ý phân luồng để tham khảo: FR-16, FR-18 (Story 4.3).
- Chuyển lại quyền phụ trách: FR-18 `[cắt được]` (Story 4.11); xem số Nhóm khi khóa Cán bộ phường.
- Trên Nhóm ở Submitted: xác nhận/gỡ/gắn tay Cờ nguy hại (xác nhận thì bắt buộc chọn Cán bộ phụ trách), đóng "Ngoài thẩm quyền": FR-51, FR-52, FR-56 (Story 12.8, 12.15-12.17).
- Không làm: đặt Mức cuối, giao Nhiệm vụ, Nghiệm thu (`prd#4 Admin`).
- Quản trị: tài khoản cán bộ (FR-3), danh mục Lĩnh vực/Loại (FR-4), Đơn vị xử lý + chế độ (FR-5), bảng quy tắc phân luồng (FR-57; Story 12.2), setting (Story 1.13), mở lại dữ liệu ẩn 90 ngày (FR-41; Story 11.8), xuất CSV số liệu đo (FR-38; Story 10.1-10.3).
- Xem toàn phường: bản đồ điểm nóng FR-36, dashboard/thống kê FR-37 (Story 10.4-10.9) `[cắt được]`.
- **Cảnh báo đỏ**: dải cố định trên mọi trang web (Admin và Cán bộ phụ trách), + thông báo trình duyệt và âm báo (FR-51; Story 12.11, 12.22 `[cắt được]`). Admin **không có** danh sách thông báo; chỉ thấy số Nhóm Hàng chờ và Cảnh báo đỏ (FR-34; `chot#10 quyết định 38`).

### 2.3 Cán bộ phường / Cán bộ phụ trách (web)
Chỉ thấy và thao tác trên Nhóm mình phụ trách (kể cả bản đồ, dashboard, thống kê); **không thấy Hàng chờ** (FR-18; `chot#9 quyết định 32`).
- Danh sách/chi tiết Nhóm mình phụ trách (Story 5.1).
- Đặt Mức cuối trước khi giao (Mức gợi ý + loại rác hiện cạnh ô chọn): FR-19 (Story 5.2).
- Ghi Xác minh hiện trường (ghi chú, ảnh): FR-20 `[cắt được]` (Story 5.4).
- Gửi Yêu cầu bổ sung cho Người gửi: FR-21 `[cắt được]` (Story 5.6).
- Theo dõi Nhiệm vụ: lọc theo trạng thái, Đơn vị, Người nhận, quá hạn, sắp quá hạn, chưa đọc, chưa xử lý; đổi Hạn chót (đổi Hạn chót `[cắt được]`): FR-22, FR-62 (Story 5.3, 5.5, 9.10).
- Xác nhận/sửa Gợi ý phân luồng rồi giao Nhiệm vụ từng Đơn vị: FR-58 (Story 12.6); giao cho một Cán bộ phòng ban (FR-23; Story 6.1, 6.2) hoặc Nhóm xử lý (FR-24 `[cắt được]`; Story 6.6); chọn/đổi Đơn vị chủ trì (Story 6.4); giao lại (FR-25; Story 6.5); thu hồi kèm lý do (FR-43; Story 6.3).
- Nhiệm vụ phối hợp ngoài hệ thống (mặc định Công an phường): tự ghi "đã báo" (thời điểm, kênh gọi điện/trực tiếp/văn bản, ghi chú) và kết quả: FR-59 (Story 12.4, 12.5).
- Xét lý do từ chối: FR-28 (Story 7.7).
- Nghiệm thu: xem ảnh trước/sau cạnh nhau, ghi Kiểm tra hiện trường, duyệt hoặc trả lại kèm lý do: FR-30 (Story 8.3, 8.4, 8.5, 8.7).
- Chất thải nguy hại trên Nhóm mình phụ trách: xác nhận/gỡ/gắn tay Cờ, Kết thúc xử lý nguy hại (ảnh chụp trực tiếp + kết luận "hiện trường sạch" hoặc "còn chất thải thông thường"): FR-51, FR-52, FR-55 (Story 12.15-12.19).
- Đóng Nhóm "Ngoài thẩm quyền": FR-56 (Story 12.8). Sửa Loại phản ánh (Nhóm Received/In Progress; route `/officer`): Story 12.7 (`scp#4 Đề xuất 3`).
- Thông báo trên web kèm số chưa đọc; phần **"Cần xử lý"** (Declined chưa xét, quá hạn, ngoài hệ thống quá hạn chưa có kết quả) là truy vấn theo Cán bộ phụ trách hiện tại: FR-34 (Story 9.8; **chốt 22/11**: `scp#4 Đề xuất 7`; `spine#AD-10 quy tắc 7`).
- Lịch sử Nhóm (FR-35; Story 9.9); điểm đánh giá xem ở chi tiết Nhóm (FR-45); bản đồ điểm nóng + dashboard trong phạm vi mình (FR-36, FR-37).
- Danh sách Nhóm nguy hại trong phạm vi mình (`GET /officer/hazard-groups`).
- Cảnh báo đỏ cho Cán bộ phụ trách của Nhóm đó.
- Không làm: tiếp nhận, gom/tách/gộp, quyết định Ảnh bị gắn cờ, chuyển quyền (báo Admin nếu Nhóm gom sai) (`prd#FR-14`).

### 2.4 Cán bộ phòng ban (app mobile)
- Danh sách Nhiệm vụ của mình, lọc theo trạng thái, quá hạn: FR-42 (Story 7.1).
- Chi tiết Nhiệm vụ: ảnh trước (trừ ảnh bị loại), vị trí trên bản đồ, mô tả, Loại phản ánh, Mức cuối, Hạn chót, vai trò chủ trì/phối hợp, các Đơn vị khác cùng Nhóm (chỉ tên/vai trò), kết quả Xác minh hiện trường, lý do các lần trả lại, thành viên Nhóm xử lý (Story 7.2, 7.3). Lần đầu mở ghi Mốc đã đọc (Story 7.4).
- Chấp nhận / từ chối kèm lý do bắt buộc (chỉ ở Assigned): FR-26, FR-27 (Story 7.5, 7.6).
- Nộp Minh chứng: bắt buộc ≥ 1 ảnh chụp trực tiếp trong app, có GPS và thời điểm; bản nháp khi mất mạng: FR-29, NFR-10 (Story 8.1, 8.2).
- Nút **"Báo chất thải nguy hại"** kèm ≥ 1 ảnh chụp trực tiếp + ghi chú, trên Nhiệm vụ Assigned/Accepted/Returned (mọi thành viên Nhóm xử lý): FR-51 (Story 12.9).
- Nhiệm vụ On Hold: cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải"; không còn nút chấp nhận/từ chối/nộp (Story 12.10).
- Thành viên không phải Trưởng nhóm: chế độ chỉ xem (Story 7.8).
- Danh sách thông báo + push (FR-33, FR-44; Story 9.6, 9.7). Đăng nhập/xuất, đổi mật khẩu (Story 1.6, 1.7).
- Thông báo cho Người nhận: Nhiệm vụ mới, kết quả xét lý do từ chối, bị trả lại kèm lý do, sắp quá hạn, đổi Hạn chót, thu hồi, nhắc chưa đọc, On Hold, trở lại sau gỡ Cờ (`prd#FR-33`).

### 2.5 Lãnh đạo (web, chỉ xem)
- Xem mọi Nhóm ở mọi trạng thái, mọi Nhiệm vụ toàn phường, lịch sử, ba mốc theo dõi Người nhận, bản đồ, dashboard, thống kê, Hàng chờ (đọc), danh sách Nhóm nguy hại: FR-61, FR-62 (Story 9.11, 9.12, 9.10).
- Không có thao tác đổi dữ liệu; chỉ đổi mật khẩu/hồ sơ của mình; server từ chối ghi (`prd#FR-61`; `spine#AD-3`).
- **Không** nhận thông báo, **không** thấy dải Cảnh báo đỏ trong v1 `[ASSUMPTION]`; không mở lại dữ liệu ẩn, không xuất CSV.
- Không chia theo mảng Phó Chủ tịch phụ trách `[ASSUMPTION]`.

### 2.6 Hoãn / chưa làm (theo change 22/11 và spine)
- **Cắt: không có** (`scp#3`).
- Hoãn (Deferred): đổi đích gửi FCM từ token sang Firebase Installation ID (`scp#4 Đề xuất 9`; `spine#Deferred`).
- Ngoài phạm vi bản scp: S6, S7, S8 chưa chạy trên điện thoại; xin Zalo duyệt quyền `getPhoneNumber`, `getLocation`; các phát hiện trung bình/thấp còn lại của lượt kiểm 22/11 (`scp#5`).
- Hoãn dài hạn: push tới Người dân qua Zalo OA/ZNS, môi trường `pilot`, phát hành Mini App, iOS, kênh Cảnh báo đỏ ngoài web (SMS/Zalo/email), làm mờ mặt/biển số, SSE/WebSocket (`spine#Deferred`; `prd#14 câu 26`).

---

## 3. Vòng đời phản ánh

### 3.1 Trạng thái Nhóm/Phản ánh (nguyên văn)
`Submitted`, `Received`, `In Progress`, `Completed`, `Rejected`, `Closed` (`prd#4.1`). Closed = "Đóng, ngoài thẩm quyền phường", thay Transferred từ 29/10. `Rejected` áp dụng cho từng Phản ánh, còn lại cho Nhóm. Trạng thái kỹ thuật `MERGED` (Nhóm rỗng sau gộp), không có Phản ánh nào mang nó, không hiện trong danh sách (`spine#AD-7 quy tắc 7`). Phản ánh không có cột trạng thái riêng (`spine#AD-7 quy tắc 6`).

| Từ | Sang | Ai | FR |
| --- | --- | --- | --- |
| – | Submitted | Người dân gửi | FR-6 |
| Submitted | Received | Admin tiếp nhận + chuyển cho Cán bộ phường (một thao tác); xác nhận Cờ nguy hại trên Nhóm Submitted cũng tiếp nhận trước | FR-16, FR-18, FR-52 |
| Submitted | Received/In Progress | Phản ánh gộp vào Nhóm đang ở trạng thái đó (Admin) | FR-14 |
| Submitted | Rejected | Admin từ chối một Phản ánh kèm lý do; kết thúc | FR-17 |
| Received | In Progress | Nhiệm vụ bất kỳ sang Accepted (Người nhận chấp nhận; Cán bộ phường không chấp nhận lý do từ chối; Cán bộ phường ghi "đã báo" cho Nhiệm vụ ngoài hệ thống); hoặc Cán bộ phụ trách xác nhận Cờ nguy hại | FR-26, FR-28, FR-59, FR-52 |
| In Progress | Completed | Mọi Nhiệm vụ Approved hoặc đóng, có ≥ 1 Approved, Nhóm không nguy hại (Cán bộ phường nghiệm thu); hoặc Nhóm nguy hại: ghi Kết thúc xử lý nguy hại "hiện trường sạch" và không còn Nhiệm vụ đang mở | FR-30, FR-59, FR-55 |
| Submitted/Received/In Progress | Closed | Admin (Nhóm Submitted) hoặc Cán bộ phụ trách (Received/In Progress), lý do "Ngoài thẩm quyền" + ghi chú tùy chọn; không có Nhiệm vụ đang mở, không là Nhóm nguy hại; kết thúc, không mở lại | FR-56 |

(Nguồn: `prd#4.1`.) Quy tắc người thao tác: Admin thao tác Nhóm Submitted; sau chuyển, Cán bộ phụ trách thao tác. **Ba ngoại lệ luôn do Admin**: gom/tách/gộp (FR-14), chuyển lại quyền (FR-18), quyết định Ảnh bị gắn cờ (FR-15, **chốt 22/11**) (`prd#4.1`; `scp#4`).

### 3.2 Trạng thái Nhiệm vụ (nguyên văn)
`Assigned`, `Accepted`, `Declined`, `Submitted`, `Approved`, `Returned`, `Cancelled`, `On Hold` (`prd#4.1`). Để tránh nhầm với phản ánh, viết "phản ánh ở Submitted" / "nhiệm vụ ở Submitted".
- Assigned: Cán bộ phường giao (FR-23/24/25/58). → Accepted (Người nhận, FR-26) | Declined (Người nhận kèm lý do, FR-27).
- Declined → Accepted (Cán bộ phường không chấp nhận lý do) | đóng giữ Declined (chấp nhận lý do, rồi giao lại FR-25) (FR-28).
- Accepted/Returned → Submitted (nộp Minh chứng, FR-29). Submitted → Approved | Returned (Cán bộ phường, FR-30).
- Assigned/Accepted/Returned → Cancelled (thu hồi kèm lý do, FR-43).
- Assigned/Accepted/Submitted/Returned → On Hold (hệ thống, khi Nhóm nhận Cờ Chờ xác nhận); On Hold → trạng thái trước (gỡ Cờ; nếu Hạn chót đã qua phải đặt Hạn chót mới) | Cancelled (xác nhận Cờ: lý do "Phát hiện chất thải nguy hại", hoặc tự thu hồi) (FR-51, 52, 53).
- Nhiệm vụ ngoài hệ thống (FR-59): đường rút gọn Assigned → Accepted ("đã báo") → Approved ("đã ghi kết quả") hoặc Cancelled; không Minh chứng, không Nghiệm thu, không On Hold; Cán bộ phường thao tác thay.
- "Nhiệm vụ đang mở": Assigned, Accepted, Submitted, Returned, On Hold, và Declined chưa xét. "Nhiệm vụ quá hạn": Assigned/Accepted/Returned qua Hạn chót; Submitted (chờ nghiệm thu) và On Hold không tính quá hạn (`prd#4`).

### 3.3 Trạng thái Cờ nguy hại
Nguyên văn tiếng Việt: `Chờ xác nhận`, `Đã xác nhận`, `Đã gỡ`, `Đã xử lý` (enum `PENDING`, `CONFIRMED`, `REMOVED`, `RESOLVED`). Tối đa một Cờ/Nhóm. Bốn nguồn: AI Module, Cán bộ phòng ban báo từ hiện trường, Admin/Cán bộ phụ trách gắn tay (xác nhận ngay), gộp Nhóm có Cờ (`prd#4.1`, `FR-51`). Cảnh báo đỏ hiện theo trạng thái Cờ, không tắt bằng "đã đọc" (`prd#4`, `FR-51`).

### 3.4 SLA / hạn
- **Hạn chót** (đặt khi giao): mặc định **10 ngày làm việc**, **1 ngày làm việc nếu Mức cuối là Cao**, theo QĐ 132/2026/QĐ-CTUBND Đà Nẵng; cấu hình được; Cán bộ phường sửa khi giao (`prd#4 Hạn chót`, `FR-23`; `chot#1 quyết định 15`). Không có bảng SLA (`prd#9`).
- **Nhắc sắp quá hạn**: 24 giờ trước Hạn chót, một lần, cho Người nhận + thành viên Nhóm xử lý: FR-39. Hạn chót gần (< 24 giờ) thì nhắc ngay.
- **Báo quá hạn** cho Cán bộ phụ trách, một lần/Hạn chót; nhãn quá hạn trong danh sách: FR-40.
- **Hạn đọc** 4 giờ theo đồng hồ (cấu hình): chưa có Mốc đã đọc thì nhắc Người nhận một lần, rồi nhãn "quá hạn đọc" trên danh sách của Cán bộ phường và Lãnh đạo: FR-63 `[ASSUMPTION; chờ phường §14 câu 33]`.
- **Ẩn/xóa**: Phản ánh Rejected và ảnh bị loại ẩn ngay, xóa sau **90 ngày**, giữ Loại, lý do, thời điểm, Khu vực (FR-41).
- Thời gian xử lý = Received đến Completed `[ASSUMPTION]` (`prd#FR-37`).
- Hiệu năng liên quan SLA: xác nhận gửi ≤ 5 giây ở 95% lần; AI ≤ 2 phút ở 95%, quá 10 phút gắn "chưa phân tích" (`prd#NFR-1, NFR-2`).

### 3.5 Ba mốc theo dõi Người nhận
`Mốc đã đọc` (lần đầu Người nhận mở chi tiết Nhiệm vụ trong app mobile; push tới máy hoặc đánh dấu đã đọc ở danh sách thông báo không tính), `Mốc đã xử lý` (nộp Minh chứng gần nhất, chỉ hiện khi Nhiệm vụ Submitted hoặc Approved), `Mốc đã trả lời công dân` (hệ thống gửi thông báo kết quả khi Nhóm Completed hoặc Closed; ghi trên Nhóm) (`prd#4`, `FR-62`).

### 3.6 Phân luồng / phân công
- Bảng quy tắc (không dùng model học máy; Admin sửa qua cấu hình): đơn vị chủ trì mặc định `KTHTDT` cho cả 5 Lĩnh vực; thêm phối hợp theo điều kiện Loại phản ánh, từ khóa (so không dấu, viết thường), khung giờ gửi (đêm 22:00-06:00), Cờ nguy hại (`luong#3`; `prd#FR-57`).
  - Rác: luôn thêm `TTCU` `[GIẢ ĐỊNH]`; Cờ nguy hại hoặc từ khóa kim tiêm/bông băng/thuốc/y tế thêm `TYT`; từ khóa xe tải đổ/đổ trộm/ban đêm/biển số thêm `CA`.
  - Nước: Loại "Nước sinh hoạt..." hoặc từ khóa giếng/nước máy/tiêu chảy/đau bụng thêm `TYT`, `VHXH`.
  - Không khí: Loại "Đốt rác..." thêm `CA`; từ khóa khó thở/ho/ngất thêm `TYT`.
  - Tiếng ồn: gửi khung giờ đêm thêm `CA`; Loại "Karaoke, loa kéo" thêm `VHXH`.
  - Thoát nước: luôn thêm `TTCU` `[GIẢ ĐỊNH]`; ngập kèm từ khóa muỗi/sốt xuất huyết thêm `TYT`.
  - Không khớp quy tắc nào chỉ đi `KTHTDT`.
- Gợi ý hiển thị kèm lý do đọc được (ví dụ "từ khóa: karaoke", "gửi lúc 23:10"). Cán bộ phụ trách xác nhận/sửa trước khi giao; **AI chỉ gợi ý** (`luong#1`; `prd#FR-58`).
- Nhãn ảnh AI **không** vào bảng quy tắc, chỉ gợi ý sửa Loại phản ánh rồi bảng chạy lại (`luong#3`; `prd#FR-60`).
- Một Nhóm có nhiều Nhiệm vụ song song, mỗi Đơn vị tối đa một Nhiệm vụ đang mở/Nhóm; đúng một Đơn vị chủ trì (nhiệm vụ đầu tiên mặc định chủ trì); Đơn vị ngoài hệ thống không chủ trì được (`prd#4`, `FR-23`, `FR-59`).
- Nhiệm vụ giao cho một Cán bộ phòng ban hoặc Nhóm xử lý (≥ 2 người cùng Đơn vị, đúng một Trưởng nhóm là Người nhận duy nhất) (`prd#FR-24`).
- Admin chọn tay Cán bộ phường (tiêu chí chọn chưa chốt, `prd#14 câu 47`).
- Danh mục Đơn vị xử lý mặc định (mã, tên, chế độ): `KTHTDT` Phòng Kinh tế, Hạ tầng và Đô thị (trong hệ thống); `VHXH` Phòng Văn hóa - Xã hội (trong hệ thống); `TTCU` Trung tâm Cung ứng dịch vụ sự nghiệp công (trong hệ thống `[GIẢ ĐỊNH]`); `TYT` Trạm Y tế phường (trong hệ thống `[GIẢ ĐỊNH]`); `CA` Công an phường (**phối hợp ngoài hệ thống**, không tài khoản) (`luong#2`; `prd#FR-5`).

### 3.7 Quy tắc khu vực / bản đồ
- Khu vực = ba địa bàn cũ **Hòa Xuân, Hòa Châu, Hòa Phước** (mã `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`); ranh giới phường là hợp của ba, một file `config/boundary.geojson` nhóm tự dựng từ dữ liệu mở (`prd#4 Khu vực`, `FR-7`; `spine#AD-17`; `chot#7 quyết định 20`).
- Vị trí ngoài ranh giới: **không gửi được**, kèm thông báo giải thích (`prd#FR-7`). Backend phán quyết cuối; client dùng cùng file qua `/config` để kiểm trước và để vẽ (`spine#AD-17`).
- Thứ tự vị trí: GPS (`getLocation`), nếu từ chối/không có thì EXIF của ảnh đầu tiên có tọa độ, nếu không thì ghim bản đồ; người dân luôn thấy ghim và kéo được; lưu nguồn `GPS`/`EXIF`/`PIN` (`prd#FR-7`; `spine#AD-14 quy tắc 9`).
- Gom nhóm gợi ý: bán kính hiển thị các Nhóm đang mở lân cận mặc định 100 m `[ASSUMPTION]` (`prd#FR-13`).
- Phản ánh Rejected đã xóa chi tiết hiển thị theo Khu vực, không theo tọa độ (`prd#FR-36`).
- 16 Loại phản ánh thuộc 5 Lĩnh vực: xem mục 5.

---

## 4. Luồng nghiệp vụ chính (từng bước theo tài liệu)

### 4.1 Gửi phản ánh (UJ-1; FR-1, 6, 7, 8; Story 1.8-1.10, 2.1-2.8)
1. Người dân mở Mini App, vào ngầm bằng tài khoản Zalo, không màn hình đăng nhập (`prd#FR-1`).
2. Chưa đăng ký: vào màn gửi thì mở bước đăng ký (xác nhận dùng tài khoản Zalo + cung cấp số điện thoại qua `getPhoneNumber`, kèm lời giải thích mục đích). Từ chối thì không gửi được. Epics hiểu "lúc vào màn hình gửi", không phải lúc bấm gửi cuối (`epics#2.2 Cần chốt`).
3. Đồng ý xử lý dữ liệu (nêu mục đích, ai được xem, hạn ẩn/xóa 90 ngày, thời hạn lưu; tọa độ đi tới Google Maps; không gửi ảnh/mô tả/liên hệ ra ngoài UBND) (`prd#FR-8`).
4. Chọn Lĩnh vực/Loại phản ánh (danh sách theo Lĩnh vực; Loại ẩn không hiện) (`epics#2.2`).
5. Chụp hoặc chọn ảnh (1-5, nén ≤ 2 MB, tải từng ảnh, bỏ từng ảnh được; lỗi từng ảnh có thử lại); viết mô tả tùy chọn.
6. Vị trí: GPS, EXIF, hoặc ghim bản đồ giới hạn trong khung phường; kéo ghim; ngoài ranh giới thì chặn.
7. Gửi: app xác nhận đã nhận ≤ 5 giây, không chờ AI; phản ánh ở Submitted; địa chỉ đọc từ tọa độ hiện ở màn xác nhận sau khi gửi (`epics#2.3, 2.6`). Mất mạng: giữ bản nháp trên máy, gửi lại idempotent (`prd#FR-6`, `NFR-10`).

### 4.2 Phân loại AI (UJ-2, FR-9 đến FR-12, 50, 60; Epic 3)
Chạy ngoài request sau khi gửi (`spine#AD-12`). Sàng lọc từng ảnh (3 lý do: không phải cảnh thật, không đọc được, lặp lại), Gom nhóm (vị trí + Loại + ảnh, tạo Đề xuất gom chờ Admin duyệt), Nhãn ảnh "rác"/"thoát nước" (gợi ý sửa Loại), Mức gợi ý + nhãn "nguy hại"/"y tế" (chỉ Rác). Trên UI Hàng chờ Phản ánh có nhãn "đang phân tích" rồi "chưa phân tích" nếu AI lỗi/quá 10 phút; mọi thao tác vẫn làm được (`prd#FR-12`). AI không tự từ chối, không tự xác nhận Cờ, không tự đổi Loại.

### 4.3 Duyệt Hàng chờ và tiếp nhận (UJ-2; FR-13 đến FR-18)
Admin mở Hàng chờ (sắp Mức cuối > Mức gợi ý > thời gian gửi cũ nhất; Nhóm chưa có mức xếp như Trung bình; Cờ Chờ xác nhận luôn đầu), mở Nhóm xem Phản ánh đại diện + lướt các Phản ánh khác, xử lý Đề xuất gom/Ảnh bị gắn cờ/sai Loại/từ chối, rồi tiếp nhận và chọn Cán bộ phụ trách một thao tác. Chặn tiếp nhận khi còn Đề xuất gom chờ duyệt (epics hiểu; `epics#4.x Cần chốt` ở dòng 3210) và khi mọi ảnh của Nhóm bị loại (`prd#FR-15`).

### 4.4 Phân công (UJ-2, UJ-4, UJ-7, UJ-8; FR-19 đến FR-25, 43, 57 đến 59)
Cán bộ phụ trách nhận thông báo có Nhóm mới → mở Nhóm → (tùy chọn Xác minh hiện trường FR-20) → đặt Mức cuối (bắt buộc trước khi giao) → xem Gợi ý phân luồng, xác nhận/sửa Đơn vị chủ trì và phối hợp → giao từng Nhiệm vụ (chọn Người nhận hoặc Nhóm xử lý, Hạn chót điền sẵn). Với Đơn vị ngoài hệ thống ghi "đã báo" + kết quả. Nút giao bị khóa kèm lý do khi Nhóm nguy hại (`prd#FR-53`).

### 4.5 Nhận/từ chối và xử lý tại hiện trường (UJ-3, UJ-4; FR-26 đến FR-29, 39, 42)
Cán bộ phòng ban nhận push (nội dung cố định theo loại, không dữ liệu cá nhân) → mở chi tiết (ghi Mốc đã đọc) → Chấp nhận (Nhóm Received → In Progress, báo Người gửi) hoặc Từ chối kèm lý do (Declined, Cán bộ phụ trách xét) → xử lý ngoài hiện trường → chụp ảnh Minh chứng trực tiếp trong app (GPS + thời điểm), nộp → Nhiệm vụ Submitted. Thấy chất thải nguy hại: bấm "Báo chất thải nguy hại" (ảnh chụp trực tiếp + ghi chú) → Nhiệm vụ On Hold.

### 4.6 Nghiệm thu (UJ-5; FR-30)
Cán bộ phụ trách nhận thông báo có Minh chứng → so ảnh trước (từ các Phản ánh) và ảnh sau (từ Minh chứng) cạnh nhau, tùy chọn ghi Kiểm tra hiện trường (ghi chú, ảnh) → Duyệt (Approved; Nhóm Completed nếu đủ điều kiện) hoặc Trả lại kèm lý do (Returned; Người nhận làm lại, nộp lại).

### 4.7 Phản hồi người dân (FR-31, 32, 44, 45)
Mỗi Người gửi nhận đúng một thông báo cho mỗi lần đổi trạng thái của Nhóm: Received, In Progress, Completed (kèm ảnh sau xử lý), Rejected (kèm lý do), Closed (kèm ghi chú + 1022), Yêu cầu bổ sung, Cờ Đã xác nhận (kèm lời khuyên an toàn), đính chính khi Cờ bị gỡ. Nhiều Nhiệm vụ song song không sinh nhiều thông báo. Không push; Người gửi thấy khi mở Mini App. Sau Completed người dân chấm 1-5 sao một lần.

### 4.8 Chất thải nguy hại (UJ-9; FR-50 đến FR-55)
Cờ Chờ xác nhận bật Cảnh báo đỏ (Admin + Cán bộ phụ trách), khóa giao việc, Nhiệm vụ đang mở sang On Hold → Admin (Nhóm Submitted, kèm chọn Cán bộ phụ trách) hoặc Cán bộ phụ trách xác nhận (Nhiệm vụ On Hold thành Cancelled, Nhóm Received sang In Progress, Người gửi nhận lời khuyên an toàn) hoặc gỡ (lý do; có Cán bộ phòng ban trong nguồn thì bắt buộc ảnh mới chụp tại hiện trường) → phường phối hợp thu gom ngoài hệ thống → Cán bộ phụ trách ghi Kết thúc xử lý nguy hại (ảnh + kết luận) → Cờ Đã xử lý; "hiện trường sạch" thì Completed; "còn chất thải thông thường" thì giao dọn phần còn lại theo luồng thường.

### 4.9 Ngoài thẩm quyền (UJ-8; FR-56)
Admin (Nhóm Submitted) hoặc Cán bộ phụ trách đóng Nhóm lý do "Ngoài thẩm quyền" + ghi chú tự do (ví dụ "đã báo tổng đài 1022 của thành phố"); mọi Người gửi nhận thông báo; phường tự chuyển lên cấp trên ngoài hệ thống; không có danh bạ, số văn bản, theo dõi kết quả.

### 4.10 Báo cáo / giám sát lãnh đạo và dashboard (UJ-10; FR-36, 37, 61, 62)
Lãnh đạo đăng nhập web, mở danh sách Nhiệm vụ toàn phường (mỗi dòng: Đơn vị xử lý, Người nhận, đã đọc lúc nào, đã xử lý chưa, Hạn chót), lọc "chưa đọc"/"chưa xử lý", mở Nhóm xem ảnh + lịch sử; nhắc trong giao ban; không thao tác. Dashboard: số liệu theo Loại, trạng thái, Mức ưu tiên, Khu vực, thời gian xử lý, quá hạn, từ chối, Closed, điểm đánh giá trung bình, tỷ lệ đúng hạn theo Đơn vị, trung vị đến Mốc đã đọc/xử lý, Cờ nguy hại theo nguồn; bản đồ mật độ (một điểm = một Phản ánh, bấm mở Nhóm) (`prd#FR-36-38`; `epics#10.8 Cần chốt`). Admin xuất CSV.

### 4.11 Quản trị (UJ-6)
Admin tạo tài khoản cán bộ (giao thông tin đăng nhập ban đầu; mật khẩu Admin đặt phải đổi lần đầu), gán Đơn vị cho Cán bộ phòng ban, thêm Loại phản ánh, quản lý Đơn vị xử lý + bảng quy tắc, khóa/mở khóa (khóa có hiệu lực ngay, báo Cán bộ phụ trách nếu còn Nhiệm vụ mở), đặt lại mật khẩu (`prd#FR-2, FR-3`; `spine#AD-5, AD-4 quy tắc 4`).

---

## 5. Thuật ngữ giữ nguyên văn

### 5.1 Tên vai trò: xem mục 1.
### 5.2 Lĩnh vực (5, tên ngắn dùng trong PRD) và tên đầy đủ (tên hiển thị mặc định, chốt 13/11)
1. Rác và vệ sinh môi trường / **Rác thải và vệ sinh môi trường** (Lĩnh vực thí điểm; có AI ảnh)
2. Ô nhiễm nguồn nước / **Ô nhiễm nguồn nước**
3. Không khí và mùi hôi / **Ô nhiễm không khí, khói bụi, mùi hôi**
4. Tiếng ồn / **Ô nhiễm tiếng ồn**
5. Thoát nước và vệ sinh khu dân cư / **Thoát nước, tắc cống và vệ sinh khu dân cư** (có AI ảnh)
(Nguồn: `prd#4 Lĩnh vực`; `chot#9 quyết định 34`.) Lĩnh vực thí điểm: không ẩn được, chỉ đổi tên hiển thị (`prd#FR-4`).

### 5.3 Loại phản ánh (16 mặc định, theo `luong#3`)
- Rác: Rác tồn đọng; Đổ rác, xà bần trái phép; Điểm tập kết rác quá tải; Xác động vật.
- Nước: Nước thải xả ra kênh, mương; Nước sông, hồ đổi màu, cá chết; Nước sinh hoạt có mùi, màu lạ.
- Không khí: Đốt rác, đốt rơm; Khói, bụi từ cơ sở sản xuất; Mùi hôi từ chăn nuôi, bãi rác.
- Tiếng ồn: Karaoke, loa kéo; Công trình xây dựng; Cơ sở sản xuất, kinh doanh.
- Thoát nước: Cống, mương tắc; Ngập đọng sau mưa; Nắp cống hỏng, mất.
(`luong#3` ghi "đề xuất", nhóm duyệt, sửa qua cấu hình; `prd#FR-4`, `chot#1 quyết định 14`.) Ví dụ trong PRD dùng cả tên khác nhẹ: "Cống, mương tắc", "Rác tồn đọng", "Karaoke, loa kéo" (`prd#3.3`). Ngoài phạm vi: trật tự đô thị (vỉa hè), đường giao thông, chiếu sáng công cộng (`chot#9 quyết định 34`).

### 5.4 Tên phòng ban / Đơn vị
Phòng Kinh tế, Hạ tầng và Đô thị (`KTHTDT`); Phòng Văn hóa - Xã hội (`VHXH`); Trung tâm Cung ứng dịch vụ sự nghiệp công (`TTCU`); Trạm Y tế phường (`TYT`); Công an phường (`CA`) (`luong#2`). Văn phòng HĐND và UBND không nhận phản ánh môi trường. Hòa Xuân còn có Trung tâm Phục vụ hành chính công, không xử lý phản ánh hiện trường, không có trong danh mục WRMS (`research#3`).

### 5.5 Trạng thái, mốc, cờ: xem mục 3. Giữ nguyên tiếng Anh cho trạng thái phản ánh/Nhiệm vụ (Submitted... On Hold) và tiếng Việt cho 4 trạng thái Cờ (Chờ xác nhận, Đã xác nhận, Đã gỡ, Đã xử lý).
### 5.6 Thuật ngữ nghiệp vụ bắt buộc (`prd#4`)
Nhóm phản ánh, Nhóm phản ánh đang mở, Phản ánh, Người gửi, Phản ánh đại diện, Đề xuất gom, Hàng chờ, Sàng lọc, Ảnh bị gắn cờ, Gom nhóm, Nhãn ảnh, Mức ưu tiên (Thấp, Trung bình, Cao), Mức gợi ý, Mức cuối, Yêu cầu bổ sung, Xác minh hiện trường, Kiểm tra hiện trường, Nhiệm vụ, Nhiệm vụ đang mở, Nhiệm vụ quá hạn, Người nhận, Nhóm xử lý, Trưởng nhóm, Hạn chót, Hạn đọc, Minh chứng, Nghiệm thu, Mốc đã đọc, Mốc đã xử lý, Mốc đã trả lời công dân, Gợi ý phân luồng, Đơn vị xử lý, Đơn vị chủ trì, Đơn vị phối hợp, "phối hợp ngoài hệ thống", "trong hệ thống", Khu vực, Lý do đóng "Ngoài thẩm quyền", Chất thải nguy hại, Cờ nguy hại, Nhóm nguy hại, **Cảnh báo đỏ**, Kết thúc xử lý nguy hại, Đơn vị có chức năng, Cán bộ phụ trách. Thuật ngữ bị bỏ/đổi: "Phòng ban" (cũ, nay "Đơn vị xử lý"), "Phần việc" (trong `luong`; nay "Nhiệm vụ"), "Transferred" (nay Closed), "Vệ sinh môi trường" (nay "Rác và vệ sinh môi trường").
### 5.7 Nhãn/chuỗi UI nêu nguyên văn
- Nhãn Hàng chờ: "đang phân tích", "chưa phân tích", "đề xuất gom" (`prd#FR-13`).
- Nhãn "quá hạn", "quá hạn đọc", "chưa đọc", "chưa xử lý" (`prd#FR-40, FR-62, FR-63`).
- Nút "Báo chất thải nguy hại" (`prd#FR-42, FR-51`).
- On Hold: "Dừng xử lý, không tiếp xúc chất thải" (`prd#FR-42`).
- Nút giao bị khóa: "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn" (`prd#FR-53`).
- Người dân thấy: "Ngoài thẩm quyền của phường" + 1022; "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" + 115, 114 (`prd#FR-31`).
- Kết luận Kết thúc xử lý nguy hại: "hiện trường sạch" | "còn chất thải thông thường" (`prd#FR-55`).
- Lý do thu hồi hệ thống: "Phát hiện chất thải nguy hại" (`prd#FR-43`).
- Kênh ghi "đã báo": gọi điện, trực tiếp, văn bản (`prd#FR-59`).
- Tên thương hiệu sản phẩm: **WRMS** (Hệ thống tiếp nhận, phân công và xử lý phản ánh hiện trường về môi trường sống tại phường Hòa Xuân).

---

## 6. Ràng buộc nền tảng ảnh hưởng UX

### 6.1 Zalo Mini App (Người dân)
- Chỉ Người dân dùng; gọi API về backend nhóm (`chot#1 quyết định 8`; `prd#NFR-7`). Bản Development/Testing, chưa phát hành; tài khoản demo phải là Developer/Admin của Mini App; phường chưa có Zalo OA, chưa go-live (`chot#1 quyết định 9, 11`).
- Đăng nhập Zalo: `getAccessToken` rồi backend gọi Zalo Graph `/v2.0/me` lấy `id`; không mật khẩu, không SMS; không màn hình đăng nhập, khi mất token thì đăng nhập lại ngầm (`spine#AD-6`; `epics#0.13`). Zalo App phải được kích hoạt (`spine#AD-6 quy tắc 5`). Đã chạy được trên iPhone 13 (iOS 18.7) bản Development 22/11; **chưa quan sát Android** (`spine#Rủi ro`).
- Số điện thoại: `getPhoneNumber` (token hết hạn 2 phút, backend đổi). Cấu hình triển khai chọn `ZALO` (mặc định, `demo` dùng) hoặc `SELF_ENTRY` (tự nhập, không xác minh, lưu `phoneVerified=false`); đạt với tài khoản Developer, **xét duyệt quyền cho Người dân thật chưa chạy** (`scp#4 Đề xuất 8`; `spine#AD-6 quy tắc 4`, `S2`). Zalo "từ chối xét duyệt Mini App có luồng xin quyền chưa rõ ràng" (`chot#2.2`) nên lời giải thích mục đích là bắt buộc.
- Vị trí: `getLocation` (token, backend đổi); fallback ghim bản đồ (`spine#S2`). EXIF: chỉ có với ảnh chọn từ album có vị trí; ảnh chụp ngay trong `chooseImage` và PNG không có EXIF (`spine#S10`).
- Ảnh: `chooseImage` (album hoặc camera), tải bằng `fetch` + `FormData` lên `/uploads` (S1 đạt); ảnh album có thể là PNG, > 7 MB; client nén ≤ 2 MB (`spine#S1, AD-14`).
- Thư viện UI: **zmp-ui 1.11** trên React 18.2, Vite 5.4; zmp-sdk 2.53; zmp-cli 4 (`spine#Stack`; `epics#0.13`). Không có chữ nào nêu "ZaUI" ngoài tên gói zmp-ui.
- Giới hạn: không LocalStorage/SessionStorage/Cookie (lưu bằng `nativeStorage`); CORS origin `https://h5.zdn.vn`; gói app ≤ 10 MB, mỗi file ≤ 3 MB (CI chặn); quota deploy 300 lần/tháng (Development), 60 lần/tháng (Testing) (`chot#4`; `spine#R2`, `AD-22`). Trình giả lập của `zmp start` không hỗ trợ `nativeStorage`, nên bản nháp (S8) chỉ kiểm được trên máy thật.
- Bản nháp phản ánh: chỉ giữ chữ, vị trí, `uploadId`; ảnh chưa tải lên thì chọn lại (phương án nếu S8 hỏng) (`spine#S8`).
- Bản đồ trong Mini App: Google Maps JS API qua `@googlemaps/js-api-loader`; **S6 chưa chạy trên điện thoại**; nếu không đạt thì dùng Leaflet 1.9.4 + tile raster (nguồn tile chưa có), là ngoại lệ lệch đơn đăng ký (`spine#S6`; `epics#2.3`).
- Một số API hạn chế: một Mini App có thể chung origin với Mini App khác nên quyền chỉ dựa Bearer (`spine#AD-22`).

### 6.2 App mobile Flutter (Cán bộ phòng ban)
- Flutter 3.50 (Dart 3.14), **Android trước**, cài APK tay, không lên Google Play/App Store; iOS sau nếu còn thời gian; code nghiệp vụ không dùng API chỉ Android (`spine#A1-A7, Stack`; `chot#7 quyết định 18`).
- Chụp ảnh bằng camera trong app, **không chọn từ thư viện**; lấy GPS lúc chụp; nén ≤ 2 MB; nguồn ảnh `CAMERA` (Minh chứng và báo nguy hại từ mobile chỉ nhận `CAMERA`) (`spine#A4, AD-14 quy tắc 4`).
- Mất mạng: hàng đợi gửi lại trên máy **chỉ cho nộp Minh chứng** (A5); bản nháp Minh chứng của Nhiệm vụ đã sang On Hold/Cancelled không gửi được, app báo lý do và giữ bản nháp (`prd#FR-42`).
- Push: FCM HTTP v1, token FCM gốc ở v1; payload chỉ gồm id thông báo, loại, id đối tượng, tiêu đề cố định theo loại; On Hold dùng tiêu đề an toàn cố định + mức ưu tiên cao (`spine#AD-10`). Thông báo trong app là nguồn chính khi push lỗi (NFR-6). Mở thẳng tới Nhiệm vụ liên quan.
- Phiên: token lưu `flutter_secure_storage`; app cũ hơn bản tối thiểu nhận 426 `APP_VERSION_TOO_OLD` và hiện màn hình yêu cầu cập nhật; enum lạ coi `UNKNOWN` (`epics#0.14`).
- Bản đồ: `google_maps_flutter` (Maps SDK for Android). Thư viện: `camera`, `geolocator`, `flutter_image_compress`, `firebase_messaging`, `dio`, `flutter_riverpod` `[ASSUMPTION]` (`spine#Stack`).

### 6.3 Web (Cán bộ phường, Lãnh đạo, Admin)
- React 19.3 + Vite 8 + React Router 8 + **Ant Design 6** + TanStack Query 5 (`spine#Stack`; `epics#0.12`).
- Chrome và Edge bản mới, màn hình rộng từ **1366 px**; bố cục chung có menu, vùng thông báo, vùng dải Cảnh báo đỏ (`epics#0.12`). Giao diện tiếng Việt.
- Cookie `HttpOnly`, cùng origin với API; phiên hết sau 8 giờ không hoạt động (`prd#NFR-5`; `spine#AD-5`).
- Màn chụp ảnh hiện trường của Cán bộ phường dùng được trên trình duyệt điện thoại (`capture`); "chụp trực tiếp" trên web = ảnh qua `capture`, thời điểm là lúc tải lên, vị trí từ Geolocation của trình duyệt, mức chống ảnh cũ thấp hơn app mobile `[ASSUMPTION]` (`prd#NFR-7`). Nguồn ảnh `WEB_CAPTURE` hoặc `LIBRARY` (`epics#0.12`). Xem M-10.
- Cảnh báo đỏ: dải đỏ cố định trên mọi trang; web hỏi định kỳ danh sách Cờ `PENDING` (chu kỳ là setting, chưa có giá trị); thông báo trình duyệt + âm báo nếu được cho phép (`spine#AD-10 quy tắc 8`; `epics#12.11 Cần chốt`).
- Thông báo web: danh sách + số chưa đọc; **Lãnh đạo không có dải Cảnh báo đỏ và danh sách thông báo; Admin không có danh sách thông báo** (`spine#AD-3, AD-10 quy tắc 7`).

### 6.4 Bản đồ
- **Google Maps Platform** cho cả ba client (chốt 13/11 theo đơn đăng ký): Maps JavaScript API cho web và Mini App; Maps SDK for Android cho mobile; bản đồ bị giới hạn trong khung phường; chuyển tọa độ thành địa chỉ chỉ do backend gọi Geocoding API, lưu vào Phản ánh khi gửi; lỗi thì địa chỉ để trống và vẫn gửi được; client không gọi geocode (`spine#AD-21`; `chot#8 quyết định 26`).
- Còn mở: tài khoản thanh toán đứng tên ai; điều khoản Google có cho lưu địa chỉ đổi từ tọa độ không (M4) (`prd#14 câu 35`).
- "Workspace bản đồ" (cụm từ trong yêu cầu): trong tài liệu chỉ có **workspace pnpm** (`spine#S7`) và Story 0.3 "Kiểm chứng bản đồ, workspace và bản nháp trong Mini App" (`epics#0.3`). Không có thuật ngữ "workspace bản đồ" riêng.
- Bản đồ điểm nóng: mật độ phản ánh, lọc theo Lĩnh vực, Loại, trạng thái, khoảng thời gian; Admin/Lãnh đạo toàn phường, Cán bộ phường trong phạm vi (FR-36).

### 6.5 Ảnh/video
- Ảnh: tối đa 5 ảnh/phản ánh (cấu hình), nén ≤ 2 MB phía client, backend mã hóa lại, giữ chiều ảnh, **bỏ metadata**, lưu kho riêng; tải xuống chỉ qua URL ký có hạn ngắn; không có URL công khai (`prd#FR-6, NFR-5, NFR-10`; `spine#AD-14`). Không có ảnh thu nhỏ ở v1 (Deferred, xét khi Hàng chờ tải chậm).
- **Video: không nêu** ở bất kỳ tài liệu nào (chỉ ảnh).
- Không làm mờ mặt người/biển số trong v1 (`prd#8.1`); dựa vào nội dung đồng ý và giới hạn người xem.
- Ảnh trước (từ Phản ánh) và ảnh sau (từ Minh chứng) phải xem cạnh nhau (FR-30). Ảnh bị loại không hiển thị cho Cán bộ phòng ban, không dùng làm ảnh trước.

### 6.6 GPS / vị trí
Xem 3.7 và 6.1. Minh chứng, báo nguy hại, gỡ Cờ, Kết thúc xử lý nguy hại: ảnh chụp trực tiếp có thời điểm + vị trí (`prd#FR-29, 51, 52, 55`).

### 6.7 Offline
- Không làm offline đầy đủ; chỉ bản nháp gửi phản ánh (Người dân, trên máy) và hàng đợi nộp Minh chứng (mobile) (`chot#6 A5`; `spine#AD-19`; `prd#NFR-10`).
- Lệnh gửi lại mang `Idempotency-Key` để không tạo trùng.

### 6.8 Thông báo
- **Người dân: không có push ở v1**, chỉ danh sách thông báo trong Mini App (`chot#10 quyết định 37`; `prd#FR-32`). Chat OA và ZNS là hướng mở rộng, cần OA đã xác thực + gói trả phí (`chot#2.2`).
- Cán bộ phòng ban: push FCM + danh sách trong app. Cán bộ phường: thông báo trong web (không email/SMS). Admin: không thông báo theo sự kiện, chỉ số Hàng chờ + Cảnh báo đỏ. Lãnh đạo: không.
- Thông báo là dòng DB (loại enum + id + tham số), câu chữ dựng lúc đọc, không chứa tên/địa chỉ/khóa file (`spine#AD-10`). Epics: Epic 9 sở hữu danh mục loại thông báo + câu chữ (Story 9.1, 9.13).
- Mỗi Người gửi một thông báo cho mỗi lần đổi trạng thái; không báo khi Cờ Chờ xác nhận hoặc khi gỡ Cờ Chờ xác nhận (`prd#FR-32`).

### 6.9 AI Module làm gì với UI
Gợi ý, không quyết định: nhãn trạng thái phân tích ở Hàng chờ; Đề xuất gom (Admin xác nhận/bác); Ảnh bị gắn cờ + lý do (Admin giữ/loại); Mức gợi ý + danh sách loại rác phát hiện cạnh ô chọn Mức cuối (Rác); gợi ý sửa Loại phản ánh theo Nhãn ảnh (khi độ tin cậy vượt ngưỡng); nhãn "nguy hại"/"y tế" kèm ảnh có nhãn + độ tin cậy hiển thị trong Cảnh báo đỏ; Cờ Chờ xác nhận tự khóa giao việc (ngoại lệ có chủ đích: AI không quyết định thay người). Model CLIP `openai/clip-vit-base-patch32` + YOLOv8n; chạy trên server dự án, không AI API ngoài (`prd#5.3, 8.2`; `spine#AD-23`). AI chỉ gợi ý nhãn ảnh cho "rác"/"thoát nước"; không giao UI để bật/tắt AI (`prd#FR-4`).

---

## 7. NFR chạm UX

- **Hiệu năng**: xác nhận gửi ≤ 5 giây ở 95% (không chờ AI); AI ≤ 2 phút ở 95%, 10 phút thì "chưa phân tích"; quy mô 100 phản ánh/tháng, đỉnh 50/ngày, 20 cán bộ đồng thời; nén ảnh ≤ 2 MB (`prd#NFR-1, 2, 3, 10`). Danh sách phân trang `page`, `pageSize` (`spine#Conventions Route`). Chu kỳ hỏi Cảnh báo đỏ của web chưa có giá trị.
- **Khả năng truy cập**: **không nêu** chuẩn (WCAG, độ tương phản...) ở bất kỳ tài liệu nào. Chỉ có: Mini App và app mobile **theo cỡ chữ hệ thống** của điện thoại; Story 2.2 yêu cầu cỡ chữ lớn không che nút đi tiếp (`prd#NFR-7`; `epics#2.2`).
- **Ngôn ngữ**: giao diện **tiếng Việt**; câu chữ lỗi và thông báo do server viết bằng tiếng Việt, dùng đúng thuật ngữ PRD §4 (`prd#NFR-7`; `spine#Conventions Văn bản, Lỗi`). Hiển thị giờ Việt Nam (lưu UTC). Có bản dịch tiếng Anh của epics (`scp#2`) nhưng không có yêu cầu giao diện tiếng Anh.
- **Bảo mật/quyền hiển thị**: mỗi API kiểm vai trò; phạm vi dòng (không thuộc phạm vi thì 404); Người dân chỉ thấy phản ánh của mình; Cán bộ phòng ban chỉ thấy Nhiệm vụ mình + tên/vai trò Đơn vị khác, không thấy nội dung Nhiệm vụ của đơn vị khác, và nội dung Nhóm chỉ khi Nhiệm vụ còn mở; Cán bộ phường chỉ Nhóm mình phụ trách; Lãnh đạo đọc không ghi; Admin đọc toàn phường (`prd#NFR-4`; `spine#AD-2`). HTTPS; mật khẩu băm; phiên web 8 giờ; khóa 15 phút sau 5 lần sai; ảnh qua URL ký ngắn hạn; log không chứa mô tả, số điện thoại, tọa độ (`prd#NFR-5`; `spine#AD-22`). Lỗi HTTP: 400, 401, 403, 404, 409 `INVALID_STATE`, 413, 426, 429 (`spine#Conventions Lỗi`).
- **Dữ liệu cá nhân**: Luật 91/2025/QH15 + NĐ 356/2025/NĐ-CP; đồng ý khi gửi (FR-8); ẩn 90 ngày rồi xóa; Admin đọc dữ liệu toàn phường nên tài khoản Admin thật phải do cán bộ UBND giữ, nhóm sinh viên không giữ (`prd#8.1`; `spine#AD-26`).
- **Độ tuổi/khả năng công nghệ**: **không nêu** (không có dữ liệu về tuổi người dân hay trình độ cán bộ). Chỉ có gợi ý gián tiếp: người dân đã quen Zalo; "báo trong vài phút" bằng ảnh + vị trí (`prd#3.1`); Cán bộ phường có thể ít mở web nên Cảnh báo đỏ có thể trễ cả buổi (`prd#FR-51 NOTE FOR PM`); Hạn xử lý theo quy định phường đã quen 10 ngày/1 ngày (`research#5`).
- **Sao lưu**: hằng ngày, giữ 14 ngày (`prd#NFR-11`) (không chạm UX trực tiếp).

---

## 8. Ưu tiên hình ảnh / thương hiệu

**Không có.** Không tài liệu nào nêu màu, logo UBND, phong cách, hay design system. Cụ thể:
- `epics#UX Design Requirements`: "Dự án chưa có tài liệu UX (`bmad-ux` chưa chạy)... mục này chưa có yêu cầu nào"; sẽ thêm UX-DR khi có DESIGN.md và EXPERIENCE.md.
- `scp#2`: "UX: Không có tài liệu UX / Không áp dụng".
- Chỉ có ràng buộc gián tiếp về thư viện: **Ant Design 6** (web), **zmp-ui 1.11** (Mini App), Flutter (mobile) — ba client **không dùng chung component giao diện** (`spine#Conventions Trạng thái phía client`). Ant Design chỉ được nêu như thư viện, không nêu theme.
- Màu "đỏ" chỉ xuất hiện như ngữ nghĩa: Cảnh báo đỏ (dải đỏ cố định), "nhãn đỏ" cho Nhóm có Cờ Chờ xác nhận ở Hàng chờ (`prd#FR-13, FR-51`). Không nêu mã màu.
- Tên sản phẩm "WRMS" xuất hiện trên đơn đăng ký; không nêu logo.

---

## 9. Câu hỏi mở và giả định chưa chốt liên quan UX

### 9.A Mâu thuẫn giữa các tài liệu (theo thứ tự ưu tiên; bản bên trái thắng)
- **M-1.** `brief`/`brief-add` (23/10) lỗi thời so với PRD/chot sau đó: (a) brief ghi người dân dùng "app mobile", nay là **Zalo Mini App**; (b) brief ghi Admin là "người làm IT, chỉ quản trị, không xem dashboard", nay Admin **duyệt Hàng chờ, tiếp nhận, xem toàn phường** (`chot#9 quyết định 31`; `prd#4`); (c) brief ghi Cán bộ phường "điều phối toàn bộ", nay chỉ Nhóm mình phụ trách; (d) brief nêu 4 trạng thái nhiệm vụ + phản ánh không có Closed, và **không có vai trò Lãnh đạo**; (e) brief ghi 5 lĩnh vực cũ gồm **vỉa hè, đường, đèn**, nay thu hẹp về 5 Lĩnh vực **môi trường sống**; (f) brief ghi "không có đơn vị phối hợp ngoài phường", nay có phân luồng nhiều Đơn vị song song; (g) `brief-add` ghi hạn chót do Cán bộ phường tự đặt, nay mặc định 10/1 ngày làm việc. → Dùng PRD.
- **M-2.** `chot#1 quyết định 8` (29/10: cán bộ dùng web responsive, chụp ảnh qua `<input capture>`, "không làm app mobile riêng") bị **quyết định 16** (02/11: Cán bộ phòng ban dùng app mobile riêng; Cán bộ phường vẫn web) thay. Vẫn còn nguyên đoạn "Cán bộ phường chụp ảnh bằng web trên điện thoại" (quyết định 19, `prd#NFR-7`) → hai nơi chụp ảnh khác nhau (mobile `CAMERA`, web `capture`).
- **M-3.** EXIF: `chot#2.2 và #5` (29/10) bỏ lấy vị trí từ EXIF; **quyết định 28 (13/11)** thêm lại. Dùng bản 13/11. Spine S10: chỉ có với ảnh album.
- **M-4.** So ảnh khi Gom nhóm: `chot#1 quyết định 4` và quyết định 22 giới hạn hai Lĩnh vực; **quyết định 30 (13/11)** mở cho cả 5.
- **M-5.** Thuật ngữ: `luong` dùng "Phần việc" và "Đơn vị chủ trì + phối hợp" trong khi PRD dùng "Nhiệm vụ"; `luong#1.5` ghi "Cán bộ phường chỉ đóng phản ánh Ngoài thẩm quyền", nay **Admin (Submitted) hoặc Cán bộ phụ trách** (`prd#FR-56`). Dùng PRD.
- **M-6.** Ai xử lý Cờ nguy hại/đóng Ngoài thẩm quyền: `chot#9 quyết định 31 và PRD tự suy ra 2` (Admin khi Submitted, Cán bộ phụ trách sau chuyển) — khớp PRD FR-51/52/56 và Story 12.8, 12.15-12.17; riêng PRD §4.1 bảng Cờ ghi "Chờ xác nhận → Đã xác nhận: Admin hoặc Cán bộ phụ trách" nhưng bảng phản ánh dòng Received → In Progress chỉ ghi "Cán bộ phường xác nhận Cờ", trong khi Admin xác nhận trên Submitted đi Submitted → Received → In Progress trong một thao tác (`epics#12.15 Cần chốt`).
- **M-7.** Thông báo cho Người gửi khi Admin xác nhận Cờ trên Nhóm Submitted: FR-52 có thể hiểu **ba** thông báo, epics/spine hiểu **hai** (`epics#9.13`, `#12.15 Cần chốt`).
- **M-8.** Điều kiện Completed viết khác nhau ở bốn chỗ PRD (dòng 218, 255, 643, 70x) (`epics#8.6 Cần chốt`).
- **M-9.** FR-14 cho tách Phản ánh khỏi Nhóm đã Received/In Progress về Submitted, nhưng bảng trạng thái §4.1 không có chuyển này và FR-32 không nêu báo gì Người gửi (`epics#4.5 và 9.1 Cần chốt`).
- **M-10.** NFR-7 yêu cầu web "dùng được từ 1366 px" cho Cán bộ phường nhưng cũng yêu cầu màn hình chụp ảnh của họ dùng được trên trình duyệt điện thoại; không có yêu cầu responsive nào khác cho web (`prd#NFR-7`; `chot#1 quyết định 8` đã bị thay).
- **M-11.** FR-13 viết Hàng chờ sắp theo Mức cuối nhưng Mức cuối chỉ đặt được sau khi Nhóm đã Received (FR-19), nên Hàng chờ thực tế sắp theo Mức gợi ý (`epics#4.1 Cần chốt`). Đã chốt 23/12/2026 (`chot-2026-10-29.md` quyết định 51, 52): Nhóm ở Submitted không có Mức cuối; Mức cuối chỉ hiện ở dòng của Nhóm đã chuyển còn việc chỉ Admin làm.
- **M-12.** `epics` ghi nguồn là PRD/kiến trúc "bản 16/11/2026" ở phần Overview; spine và PRD đã cập nhật tới 22/11. `scp` (22/11) đã áp dụng các sửa; những chỗ trước đó epics tự lệch nhau (409 vs 403, Story 4.10) đã được sửa (`scp#1`). Không còn mâu thuẫn kiểu đó sau áp dụng.
- **M-13.** Sprint change nói Stack còn "trôi" (Spring Boot 4.2, springdoc 3.2.1, PostgreSQL 18.7) (`scp#5`); không ảnh hưởng UX.
- **M-14.** Danh mục Đơn vị không có Trung tâm Phục vụ hành chính công dù Hòa Xuân có đơn vị này; lý do: không xử lý phản ánh hiện trường (`research#3`) — không phải mâu thuẫn, ghi để UX không thêm.

### 9.B Câu hỏi mở của PRD liên quan UX (từ `prd#14`, trạng thái "còn mở")
- Câu 4, 46, 47: ai dùng WRMS hằng ngày (số người, phòng ban); một người giữ hai vai trò Admin và Cán bộ phường không; Admin chọn Cán bộ phường theo tiêu chí nào (có cần gợi ý không) → ảnh hưởng màn hình chọn Cán bộ phụ trách và mô hình một-vai-trò-một-tài khoản.
- Câu 16: cách đóng Nhóm đã Received mà không cần xử lý (hiện phải giao Nhiệm vụ hình thức) → thiếu nút/hành động trên màn Cán bộ phụ trách.
- Câu 24: Trung tâm Cung ứng có ra hiện trường không; Trạm Y tế và Công an có dùng hệ thống không; khung giờ đêm; trong Phòng Kinh tế, Hạ tầng và Đô thị ai nhận việc (Trưởng phòng phân hay giao thẳng công chức) → ảnh hưởng danh sách chọn Người nhận và các dòng "luôn luôn" trong bảng quy tắc.
- Câu 26: Cảnh báo đỏ có cần kênh ngoài web (SMS, Zalo, email) không (hiện chỉ web; có thể trễ cả buổi nếu không ai mở web).
- Câu 29, 33: Hạn chót mặc định có khớp không; Hạn đọc 4 giờ "theo đồng hồ" hay "giờ làm việc"; hạn trả lời công dân; Lãnh đạo có cần xem theo mảng, có cần thông báo/Cảnh báo đỏ không.
- Câu 32: "Người phụ trách" của phường là ai (Trưởng phòng, Phó, công chức); ai soạn câu trả lời cho công dân; có cần nội dung chữ riêng ngoài thông báo trạng thái không (hiện **không có**).
- Câu 36: ảnh chọn trong Mini App có EXIF không (đã có kết quả S10, chỉ ảnh album).
- Câu 30: dữ liệu/thước đo cho Nhãn ảnh "thoát nước"; tỷ lệ gợi ý sửa Loại sai chấp nhận được → có thể phải ẩn gợi ý.
- Câu 10, 11: thời hạn lưu phản ánh; rút đồng ý, xóa tài khoản; ảnh có dùng huấn luyện không → ảnh hưởng nội dung màn đồng ý (FR-8 đang dùng 24 tháng tạm).
- Câu 22: căn cứ mốc 90 ngày (Luật Khiếu nại 2011).
- Câu 25: ai phối hợp thu gom chất thải nguy hại; ai khoanh vùng hiện trường.
- Câu 23: danh sách tuyến cống/mương do phường quản lý (để cán bộ biết khi nào đóng "Ngoài thẩm quyền").
- Câu 35: tài khoản Google Maps Platform đứng tên ai, điều khoản lưu địa chỉ.
- Câu 14, 15, 17, 18, 20, 9, 12, 19, 27, 34: không chạm UX trực tiếp (GVHD/nghiên cứu/vận hành), một số ảnh hưởng thứ tự cắt giảm (câu 18).
- `chot#3` câu 11: "Cán bộ xem tin công việc trên điện thoại hay máy tính?" — chưa có trả lời trong tài liệu; hiện PRD chốt Cán bộ phường web, Cán bộ phòng ban mobile (giả định `chot#7 quyết định 19`).
- Chốt 13/11, còn chờ GVHD: đơn đăng ký chưa nêu Lãnh đạo và Closed; cách hiểu "đăng ký" của Người dân (`chot#8 quyết định 29`).

### 9.C Giả định chưa chốt chạm UX (thẻ `[ASSUMPTION]`)
- Hành trình UJ-1 đến UJ-10 là giả định, chưa có cán bộ thật kể lại (`prd#3.3`).
- Mô tả tùy chọn và độ dài tối đa chưa chốt; tối đa 5 ảnh; số điện thoại bắt buộc (`prd#FR-1, FR-6`; `epics#2.2`).
- Bước đăng ký mở khi vào màn gửi (hiểu của epics) (`epics#2.2 Cần chốt`).
- Địa chỉ đọc từ tọa độ chỉ hiện **sau khi gửi** (màn xác nhận), không hiện trong bước ghim (`epics#2.3, 2.6 Cần chốt`).
- Khi bản đồ không tải được và chưa có tọa độ: không gửi được (`epics#2.3`); khi đã có GPS/EXIF mà bản đồ lỗi: chưa chốt cho gửi hay chặn (`epics#2.7 Cần chốt`).
- Cán bộ phường chỉ nhận thông báo trong web; mục "Cần xử lý" "không tự ẩn" chừng nào Nhiệm vụ còn Declined chưa xét hoặc còn quá hạn (`prd#FR-34`; `epics#9.8`).
- Lãnh đạo không nhận thông báo, không thấy dải Cảnh báo đỏ (`prd#FR-61`).
- Hạn đọc 4 giờ; nhắc 24 giờ; bán kính 100 m; thứ tự sắp Hàng chờ; quy tắc chọn Phản ánh đại diện (`prd#FR-13, 39, 63`).
- Admin có chặn tiếp nhận khi còn Đề xuất gom chờ duyệt; Cán bộ phường không đổi Phản ánh đại diện (M16) (`epics#4 Cần chốt`; `spine#M16`).
- Mức mật khẩu ≥ 8 ký tự; Admin không tự khóa được mình; hồ sơ cán bộ chỉ sửa họ tên (`epics#1.3, 1.5, 1.7 Cần chốt`).
- Nhiệm vụ Approved/đóng không còn trả ảnh/mô tả/vị trí cho Cán bộ phòng ban (`spine#AD-2 quy tắc 7`; `epics#7.3 Cần chốt`).
- Thông báo Người dân khi tách Phản ánh khỏi Nhóm đã Received: chưa có loại thông báo (`epics#9.1 Cần chốt`).
- Thông báo của Nhóm Completed không có Minh chứng của Đơn vị chủ trì: ảnh nào hiển thị chưa chốt (`epics#9.4 Cần chốt`).
- Chu kỳ hỏi Cảnh báo đỏ của web chưa có giá trị (`epics#12.11 Cần chốt`).
- Ba giả định M16 (route lệnh dùng chung; Cán bộ phường không đổi Phản ánh đại diện; `settleGroup` chèn thông báo đổi trạng thái) chờ nhóm xác nhận (`scp#4`; `spine#M16`). Năm quyết định 41 đến 45 do một thành viên chốt, chưa qua cả nhóm/GVHD; quyết định 42 và 44 cần chủ PRD xác nhận (`chot#11`; `scp#5`).
- Hai route `GET /officer/queue` và `GET /officer/hazard-groups` cho Lãnh đạo là giả định chờ nhóm (`chot#10 quyết định 35`).
- Điểm kiểm chưa chạy: S6 (Google Maps trong webview Mini App), S7 (workspace), S8 (bản nháp qua khởi động lại) chưa chạy trên điện thoại; chưa có quan sát Android (`spine#Rủi ro`). Mỗi điểm quyết định bố cục Mini App (bản đồ Leaflet hay Google; nháp có ảnh hay không) → UX Mini App phải chừa phương án.
- Quyền `getPhoneNumber`/`getLocation` cho Người dân thật chờ Zalo xét duyệt (xin xét duyệt cần Mini App xác thực chủ sở hữu, chưa làm được).
- Chưa xác định ai dùng WRMS sau 04/2027 (server, chi phí) (`prd#14 câu 12`).

### 9.D Số lượng
- Mâu thuẫn ghi ở 9.A: 14 mục (M-1 đến M-14; M-14 chỉ để lưu ý, không phải mâu thuẫn thật; M-12, M-13 đã được scp giải quyết hoặc không chạm UX).
- Câu hỏi mở của PRD §14 liên quan UX: 12 nhóm câu ở 9.B (kể cả `chot#3` câu 11 và chờ GVHD).
- Giả định chưa chốt: 20 nhóm ở 9.C.
