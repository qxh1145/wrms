# Source digest cho app Flutter — Cán bộ phòng ban (23/11/2026)

Bổ sung cho `.working/source-digest.md` (gọi tắt `sd`), chỉ phần app mobile. Không có đề xuất thiết kế. Chỗ nào nguồn im lặng thì ghi **"nguồn không nêu"**.

Quy ước nguồn (gốc `_bmad-output/planning-artifacts/`), giống `sd`: `prd`, `prd-add`, `epics`, `scp`, `spine` (`architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`), `chot`, `luong`, `research`. Thêm: `exp` = `ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md`; `des` = `.../DESIGN.md`; `memlog` = `.../.memlog.md`; `readme-mobile` = `apps/mobile/README.md` (gốc repo); `gt` = `gioi-thieu-he-thong.md`; `r1s6` = `report1-section6.md`. Số dòng `L…` của `exp`/`des` theo bản 23/11.

Thứ tự ưu tiên khi lệch: như `sd` (scp > epics > spine > prd > chot/luong/research). `epics#UX Design Requirements`: "Dự án chưa có tài liệu UX", chưa có UX-DR nào cho app mobile.

---

## 1. Ai dùng (Who)

- **Tên vai trò (nguyên văn):** "Cán bộ phòng ban (Task Assignee)", enum `TASK_ASSIGNEE` (`prd#4`; `spine#Consistency Conventions, Enum`). Định nghĩa: "Cán bộ (công chức hoặc viên chức) của một Đơn vị xử lý trong phường, nhận nhiệm vụ và xử lý ngoài hiện trường. Dùng app mobile riêng cho cán bộ (ngoài Zalo). Không có tình nguyện viên. Không thu gom, vận chuyển chất thải nguy hại; khi thấy dấu hiệu … thì báo qua app (FR-51) và dừng việc" (`prd#4`). Tên khác ở tài liệu phụ: "unit officers" (`r1s6#6, FE-06`), "Người được giao" (`gt#Bước 5`). PRD bỏ "Phòng ban", dùng "Đơn vị xử lý" (`sd#5.6`).
- **Vai trò con (không phải vai trò hệ thống):** **Người nhận** = người duy nhất thao tác trên Nhiệm vụ; **Nhóm xử lý** ≥ 2 Cán bộ phòng ban cùng Đơn vị, lập riêng cho từng Nhiệm vụ, đúng một **Trưởng nhóm** là Người nhận; thành viên khác chỉ xem + nhận thông báo, trừ nút "Báo chất thải nguy hại" (`prd#4`; FR-24 `[ASSUMPTION: tối thiểu hai người, cùng Đơn vị]`).
- **Thuộc đơn vị nào:** mỗi Cán bộ phòng ban thuộc đúng một Đơn vị xử lý ở chế độ "trong hệ thống" `[ASSUMPTION]` (`prd#4`; FR-3; Story 1.4). Đơn vị "trong hệ thống" mặc định: `KTHTDT` Phòng Kinh tế, Hạ tầng và Đô thị (chủ trì mặc định cả 5 Lĩnh vực); `VHXH` Phòng Văn hóa - Xã hội; `TTCU` Trung tâm Cung ứng dịch vụ sự nghiệp công `[GIẢ ĐỊNH]`; `TYT` Trạm Y tế phường `[GIẢ ĐỊNH]`. `CA` Công an phường là "phối hợp ngoài hệ thống", **không có tài khoản**, không dùng app (`luong#2`; `prd#FR-5, FR-59`; `chot#1 quyết định 13`).
- **Số người trong pilot:** **nguồn không nêu**. Chỉ có: NFR-3 "20 tài khoản cán bộ dùng đồng thời" (mọi vai trò cán bộ gộp) (`prd#NFR-3`); mỗi phòng cấp xã "7 đến 10 người" theo bài báo dẫn Bộ Nội vụ, và chi bộ KTHTDT Hòa Xuân 24 đảng viên, "độ tin cậy thấp" (`research#2.2, #5`). Môi trường `demo` có tài khoản đóng vai Cán bộ phòng ban "của từng Đơn vị xử lý ở chế độ trong hệ thống" (Story 0.17). Câu hỏi CXM-4 ("ai dùng hằng ngày, phòng ban nào, bao nhiêu người") còn mở (`prd#2, #14 câu 4`).
- **Hiện trường hay văn phòng:** hiện trường. "Toàn bộ nhóm nghiệp vụ này giả định cán bộ của các Đơn vị xử lý là người xử lý ngoài hiện trường" (`prd#5.6`); JTBD: "nộp ảnh minh chứng ngay từ điện thoại ở hiện trường" (`prd#3.1`); UJ-3 "làm việc ngoài hiện trường bằng điện thoại".
- **Thiết bị, thói quen công nghệ, tuổi:** **nguồn không nêu**. Android (APK cài tay) là nền tảng duy nhất v1 (`prd#NFR-7`). Câu "Cán bộ xem tin công việc trên điện thoại hay máy tính?" chưa có trả lời (`chot#3 câu 11`). Máy cá nhân hay máy cơ quan: **nguồn không nêu**.
- **Ai thật sự cầm máy ở hiện trường:** chưa rõ. `chot#3 câu 6`: "Người đi hiện trường có phải công chức phòng không, hay là đội vệ sinh hoặc tổ dân phố?"; `chot#3 câu 13` và `research#7 câu 3, 4`: TTCU có cử người không, người đi hiện trường là công chức phòng hay viên chức trung tâm; `prd#14 câu 24`: trong KTHTDT "Trưởng phòng phân hay giao thẳng công chức". UJ-3 ghi anh Tuấn "cho người dọn" (gợi ý Người nhận có thể điều người làm, không tự dọn) (`prd#3.3 UJ-3`).
- **Nhân vật trong PRD (hư cấu, `[ASSUMPTION: UJ-1 đến UJ-10 là hành trình giả định]`):** **anh Tuấn** — "cán bộ một phòng ban của phường, làm việc ngoài hiện trường bằng điện thoại" (UJ-3), Trưởng nhóm của Nhóm xử lý hai người (UJ-2), xuất hiện ở UJ-2, UJ-3, UJ-4, UJ-7, UJ-9 edge 1. **chị Thu** — Cán bộ phòng ban có Nhiệm vụ cống nghẹt quá hạn ở Assigned (UJ-7). PRD **không nêu** Đơn vị của anh Tuấn hay chị Thu; `exp` L1106 (Web UJ-2 #10) đặt Nhóm xử lý của anh Tuấn ở dòng chủ trì Phòng Kinh tế, Hạ tầng và Đô thị (giả định của spine). Không tên: Cán bộ phòng ban mới (UJ-6), cán bộ của hai phòng (UJ-8), "Người nhận chưa mở" (UJ-10).

---

## 2. Việc app Flutter phải làm (Jobs)

Phạm vi: cả FR-1…FR-63 trong MVP, change 22/11 không cắt gì (`prd#10.1`; `scp#2`). Owner theo `prd-add`: Epic 7 và 11 của C, Epic 8 của Leader, Epic 9 của A, Epic 1 và 12 của B; Epic 0 chưa có người (M2). Đợt làm theo `epics#Thứ tự làm`: Story 0.14 đợt 1; 1.6, 1.7 đợt 2; Epic 7, 8, 11, 12.9, 12.10 đợt 5; 9.6, 9.7 đợt 6. Epic 7 là "epic đầu tiên có màn hình nghiệp vụ trên app Flutter" (`epics#Epic 7 Ghi chú`).

**2.1 Tài khoản, phiên**
- FR-2 — đăng nhập tài khoản + mật khẩu, đăng xuất, đổi mật khẩu, sửa hồ sơ; Cán bộ phòng ban chỉ đăng nhập app mobile; sai nền tảng báo nền tảng đúng; quên mật khẩu thì Admin đặt lại (`prd#FR-2`).
- FR-3 — Admin tạo/khóa/đặt lại mật khẩu (trên web); tạo Cán bộ phòng ban bắt buộc chọn Đơn vị "trong hệ thống"; khóa người còn Nhiệm vụ đang mở thì Cán bộ phụ trách được báo (Story 1.4, 1.5, 1.14 — đều là web).
- Story 0.14 — vỏ Flutter: client Dart sinh, `Authorization: Bearer`, `X-Client: mobile`, `X-App-Version`; token trong `flutter_secure_storage`; 426 `APP_VERSION_TOO_OLD` → màn yêu cầu cập nhật, chặn thao tác; enum lạ → `UNKNOWN`; lấy token FCM, bỏ push trùng theo id; hàng đợi gửi lại theo `Idempotency-Key`; `uploadImage` multipart một file/request.
- Story 1.6 — đăng nhập/đăng xuất mobile: lưu token, gửi token FCM tới `POST /assignee/device-token`; cờ phải đổi mật khẩu → chỉ màn đổi mật khẩu tới khi xong; vai trò web đăng nhập app → `WRONG_PLATFORM`, "tài khoản này phải dùng web"; sai mật khẩu / khóa 15 phút / bị Admin khóa → hiện `message` của `ApiError`, ở lại màn đăng nhập; đăng xuất xóa `session` và `device_token`; bị khóa hoặc hết phiên → 401 → về đăng nhập; mở lại app khi phiên còn → vào thẳng màn chính.
- Story 1.7 — hồ sơ: họ tên, tên đăng nhập, vai trò, Đơn vị xử lý (`GET /me`); chỉ sửa họ tên (`PATCH /me`); đổi mật khẩu từ hồ sơ (`POST /me/password`).

**2.2 Nhận nhiệm vụ (xem)**
- FR-42 / Story 7.1 — danh sách Nhiệm vụ mình là Người nhận, mọi trạng thái, `PageResult`; mỗi dòng: Loại phản ánh và Khu vực của Phản ánh đại diện, Mức cuối, Hạn chót, trạng thái, tên Đơn vị; sắp mặc định Hạn chót gần nhất trước; lọc theo trạng thái; lọc "Nhiệm vụ quá hạn"; trạng thái trống, lỗi kèm thử lại, kéo xuống tải lại.
- Story 7.2 — chi tiết: ảnh trước của mọi Phản ánh trong Nhóm (trừ ảnh bị loại; URL `/files/:id` ký, sống ngắn), mô tả và Loại của từng Phản ánh (Phản ánh đại diện đầu), Mức cuối, Hạn chót, trạng thái, Đơn vị mình + vai trò chủ trì/phối hợp, tên các Đơn vị khác đang có Nhiệm vụ đang mở (không nội dung), Xác minh hiện trường (ghi chú, ảnh) nếu có; không có tên/số điện thoại Người gửi; mở được thẳng bằng id. Nhiệm vụ đã đóng (Approved, Cancelled, Declined đã chấp nhận lý do) chỉ còn trạng thái, Hạn chót, Đơn vị, Loại, Khu vực, lý do thu hồi/từ chối; không ảnh, mô tả, tọa độ, địa chỉ; không nút.
- Story 7.3 — bản đồ `google_maps_flutter`, một ghim mỗi Phản ánh, kèm địa chỉ nếu có, giới hạn khung phường; bản đồ lỗi thì tọa độ và địa chỉ hiện dạng chữ; Nhiệm vụ đã đóng không có bản đồ.
- Story 7.4 / FR-62 — mở chi tiết thì app gọi `POST /assignee/tasks/:id/read`, ghi Mốc đã đọc một lần; push tới máy hay đánh dấu đã đọc thông báo **không** tính.
- Story 7.8 / FR-24 — thành viên không phải Trưởng nhóm: thấy Nhiệm vụ trong danh sách và chi tiết như Người nhận, danh sách thành viên có đánh dấu Trưởng nhóm, không nút chấp nhận/từ chối; mở chi tiết không ghi Mốc đã đọc. Cắt theo bước 4 của `prd#10.3` (bỏ cùng Story 6.6).

**2.3 Nhận / từ chối**
- FR-26 / Story 7.5 — Chấp nhận (chỉ ở Assigned): Nhiệm vụ → Accepted; Nhóm Received → In Progress, mọi Người gửi được báo; ghi Mốc đã đọc nếu còn trống; sai trạng thái → 409, app tải lại chi tiết; nút chỉ hiện ở Assigned.
- FR-27 / Story 7.6 — Từ chối kèm lý do bắt buộc (chỉ ở Assigned): → Declined, vẫn là "Nhiệm vụ đang mở" tới khi được xét; nút gửi khóa khi ô lý do trống; Cán bộ phụ trách nhận `TASK_DECLINED`.
- FR-28 / Story 7.7 (thao tác trên web) — kết quả xét tới Người nhận và mọi thành viên (`TASK_DECLINE_REVIEWED`): chấp nhận lý do → Nhiệm vụ đóng, giữ Declined; không chấp nhận → Accepted, cùng Người nhận và Hạn chót.

**2.4 Thực hiện, chụp ảnh, GPS**
- FR-29 / Story 8.1 / A4 — bấm nộp Minh chứng mở **camera trong app, không có lựa chọn thư viện**; mỗi ảnh gắn GPS + thời điểm lúc chụp, nén ≤ 2 MB, tải `POST /uploads` với nguồn `CAMERA`; **máy không cấp quyền vị trí hoặc chưa có GPS thì app không cho chụp và nêu lý do**.

**2.5 Báo cáo hoàn thành (nộp Minh chứng)**
- FR-29 / Story 8.1 — ≥ 1 ảnh, ghi chú tùy chọn, `Idempotency-Key`; Nhiệm vụ → Submitted, Nhóm giữ In Progress, Người gửi không được báo; Cán bộ phụ trách nhận `EVIDENCE_SUBMITTED`; nút nộp khóa khi chưa có ảnh; chỉ hiện ở Accepted/Returned; thành viên không phải Trưởng nhóm gọi → 403.
- NFR-10 / Story 8.2 / A5 — mất mạng: giữ bản nháp trên máy (ảnh, tọa độ, thời điểm từng ảnh, ghi chú, khóa); nhãn **"Minh chứng chờ gửi"** + nút thử lại; thử lại tải ảnh chưa lên trước rồi gửi lệnh cùng khóa; thành công thì xóa nháp; còn sau khi tắt hẳn app; mỗi Nhiệm vụ một nháp độc lập; Nhiệm vụ đã Cancelled → 409, app báo lý do, **giữ nháp, không tự xóa**.

**2.6 Bị trả lại**
- FR-30 / Story 8.5 — Cán bộ phường trả lại kèm lý do bắt buộc → Returned; Người nhận và thành viên nhận `TASK_RETURNED` (lý do đọc lúc hiển thị); chi tiết hiện lý do mọi lần bị trả lại, mới nhất đầu, kèm thời điểm; nút nộp hiện lại; lần nộp mới là dòng `evidence` mới. Mốc đã xử lý trống ("chưa xử lý") tới lần nộp sau. Returned sau Hạn chót thì quá hạn ngay (FR-40).
- Kết quả Kiểm tra hiện trường **không** trả về `/assignee` (Story 8.7 Cần chốt 2).

**2.7 Tạm dừng (chất thải nguy hại)**
- FR-51 nguồn (2) / Story 12.9 — nút **"Báo chất thải nguy hại"** cho Người nhận và mọi thành viên, trên Nhiệm vụ Assigned/Accepted/Returned; ≥ 1 ảnh chụp trong app (nguồn `CAMERA`) + **ghi chú bắt buộc** + `Idempotency-Key`; Cờ → Chờ xác nhận; mọi Nhiệm vụ "trong hệ thống" của Nhóm ở Assigned/Accepted/Submitted/Returned → On Hold, Hạn chót không đổi; mọi Người nhận/thành viên bị tạm dừng nhận `TASK_ON_HOLD` ưu tiên cao; Người gửi không được báo; với thành viên không phải Trưởng nhóm đây là nút thao tác duy nhất; mất mạng thì app báo lỗi và cho gửi lại cùng khóa. Nhiệm vụ ở Submitted/Declined/Approved/Cancelled/On Hold → 409.
- FR-42, FR-53 / Story 12.10 — On Hold: cảnh báo đỏ **"Dừng xử lý, không tiếp xúc chất thải"**; không nút chấp nhận, từ chối, nộp Minh chứng hay "Báo chất thải nguy hại"; bấm thông báo On Hold mở thẳng Nhiệm vụ; bản nháp Minh chứng của Nhiệm vụ đã On Hold/Cancelled gặp 409 → báo lý do, giữ nháp, không tự gửi lại; On Hold không mang nhãn quá hạn.
- Hệ quả từ web (FR-52, FR-43): Cờ được xác nhận → Nhiệm vụ On Hold → Cancelled lý do "Phát hiện chất thải nguy hại", `TASK_CANCELLED` (Story 12.15); gắn Cờ tay → On Hold rồi Cancelled, nhận cả `TASK_ON_HOLD` và `TASK_CANCELLED` (Story 12.16); gỡ Cờ → trở lại trạng thái trước, Hạn chót mới bắt buộc nếu đã qua, `TASK_RESUMED` (Story 12.17); Kết thúc xử lý "còn chất thải thông thường" → có thể nhận Nhiệm vụ mới (Story 12.19; UJ-9 edge 1).

**2.8 Quá hạn, nhắc**
- FR-39 / Story 11.1 — `TASK_DUE_SOON` 24 giờ trước Hạn chót (setting), một lần mỗi Hạn chót, cho Người nhận + thành viên; chỉ Assigned/Accepted/Returned; Hạn chót gần thì nhắc ở lượt quét kế tiếp.
- FR-40 / Story 11.2 — nhãn quá hạn trên danh sách app mobile, suy lúc đọc (Assigned/Accepted/Returned qua Hạn chót); thông báo quá hạn `TASK_OVERDUE` **chỉ tới Cán bộ phụ trách**, không tới Người nhận.
- FR-63 / Story 11.3 — `TASK_UNREAD_REMINDER` chỉ cho Người nhận, một lần, khi Assigned chưa có Mốc đã đọc quá Hạn đọc 4 giờ **theo đồng hồ** (ví dụ giao 17:00 thứ Sáu → nhắc sau 21:00 thứ Sáu).

**2.9 Thông báo**
- FR-33 — sự kiện: Nhiệm vụ mới; kết quả xét lý do từ chối; bị trả lại kèm lý do; sắp quá hạn; Hạn chót đổi; bị thu hồi; nhắc chưa đọc (chỉ Người nhận); On Hold (ưu tiên cao); trở lại sau gỡ Cờ (ưu tiên cao). "Thông báo mở thẳng tới Nhiệm vụ liên quan trong app".
- Danh mục loại cho `/assignee` (Story 9.6, 9.13): `TASK_ASSIGNED`, `TASK_DECLINE_REVIEWED`, `TASK_RETURNED`, `TASK_DEADLINE_CHANGED`, `TASK_CANCELLED`, `TASK_DUE_SOON`, `TASK_ON_HOLD`, `TASK_RESUMED`, `TASK_UNREAD_REMINDER`. Không có loại nào cho Approved hay Nhóm Completed (xem F-4).
- FR-44, NFR-6 / Story 9.6 — danh sách "Thông báo": của cả Nhiệm vụ mình là Người nhận và là thành viên, mới nhất trước; tiêu đề, nội dung (server dựng), thời điểm, dấu đã đọc; số chưa đọc (`GET /assignee/notifications/unread-count`) khi mở app hoặc trở lại tiền cảnh; bấm mục → mở chi tiết Nhiệm vụ + đánh dấu đã đọc; loại lạ hiện câu của server.
- Story 9.7 — push FCM: payload chỉ id thông báo, loại, id Nhiệm vụ, **tiêu đề cố định theo loại**; không mô tả, địa chỉ, lý do, tên người; `TASK_ON_HOLD` ưu tiên cao, tiêu đề "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường"; bấm push lúc app mở / chạy nền / đã tắt → mở chi tiết; chưa có phiên → đăng nhập rồi mở; FCM lỗi → vẫn có trong danh sách; bỏ trùng theo id.
- Story 9.1 — câu chữ dựng lúc đọc; lý do, ghi chú, tên, địa chỉ không nằm trong dòng; PR thêm enum mà app mobile nhận thì tăng phiên bản app tối thiểu.

**2.10 Thao tác của Cán bộ phường mà Cán bộ phòng ban chịu hệ quả** (đều trên web)
- Giao (FR-23, 24; Story 6.1, 6.6 → `TASK_ASSIGNED`); giao lại (FR-25; Story 6.5); thu hồi kèm lý do bắt buộc từ Assigned/Accepted/Returned/On Hold (FR-43; Story 6.3 → `TASK_CANCELLED`); không thu hồi được Submitted ("Phải Nghiệm thu trước"); đổi Hạn chót (FR-22; Story 5.5 → `TASK_DEADLINE_CHANGED`, cắt theo bước 7 của `prd#10.3`); Xác minh hiện trường hiện trong chi tiết (FR-20; Story 5.4, cắt bước 6).

**2.11 Hồ sơ:** FR-2 / Story 1.7 (mục 2.1). Hồ sơ chỉ sửa họ tên `[Cần chốt]`.

**2.12 Khác**
- Không có route lịch sử dưới `/assignee` (Story 9.9). Cán bộ phòng ban không xem mốc của người khác (FR-62; Story 9.10). Không thấy Hàng chờ (`prd#NFR-4` `[ASSUMPTION]`).
- Dữ liệu `demo` và APK trỏ về `demo` từ điện thoại thật (Story 0.16, 0.17).
- Nguồn **không có**: tìm kiếm, sắp xếp khác ngoài Hạn chót, lịch, chỉ đường, chat với Cán bộ phường, gọi điện cho Cán bộ phường/Người gửi, ghi chú tạm trên Nhiệm vụ, xem thống kê cá nhân.

---

## 3. Vòng đời Nhiệm vụ từ phía app

**3.1 Trạng thái** (nguyên văn `prd#4.1`; enum `spine#Conventions`): Assigned `ASSIGNED`, Accepted `ACCEPTED`, Declined `DECLINED`, Submitted `SUBMITTED`, Approved `APPROVED`, Returned `RETURNED`, Cancelled `CANCELLED`, On Hold `ON_HOLD`. Viết "nhiệm vụ ở Submitted" để khỏi lẫn phản ánh. Trạng thái suy ra, không phải enum: **quá hạn** (Assigned/Accepted/Returned qua Hạn chót; Submitted và On Hold không tính) (`prd#4`; Story 7.1, 11.2); **Declined chưa xét** vs **Declined đã đóng** (cùng enum; FR-28; Story 7.7); **"Minh chứng chờ gửi"** (bản nháp chỉ trên máy; Story 8.2). Nhiệm vụ "phối hợp ngoài hệ thống" (FR-59) không có Người nhận, không xuất hiện trên app (Story 12.4: `/assignee` GET theo id trả 404).

**3.2 Chuyển mà người dùng app tự kích hoạt** (`prd#4.1` bảng Nhiệm vụ)

| Từ | Sang | Ai trên app | Đầu vào bắt buộc | Nguồn |
| --- | --- | --- | --- | --- |
| Assigned | Accepted | Người nhận (Trưởng nhóm) | — | FR-26; Story 7.5 |
| Assigned | Declined | Người nhận | Lý do (không rỗng, không chỉ khoảng trắng); độ dài **nguồn không nêu**; không có danh sách lý do mẫu | FR-27; Story 7.6 |
| Accepted hoặc Returned | Submitted | Người nhận | ≥ 1 ảnh `CAMERA` có GPS + thời điểm chụp, nén ≤ 2 MB; ghi chú tùy chọn; `Idempotency-Key`. Số ảnh tối đa **nguồn không nêu** | FR-29; Story 8.1 |
| Assigned, Accepted hoặc Returned (của mình) | On Hold (mọi Nhiệm vụ trong hệ thống của Nhóm ở Assigned/Accepted/Submitted/Returned) | Người nhận hoặc mọi thành viên | ≥ 1 ảnh `CAMERA` + ghi chú bắt buộc; `Idempotency-Key`. GPS: xem F-2 | FR-51; Story 12.9 |
| (không đổi trạng thái) | Mốc đã đọc | Người nhận mở chi tiết | — | FR-62; Story 7.4 |

**3.3 Chuyển do người khác hoặc hệ thống, người dùng app thấy kết quả**

| Từ | Sang | Ai | Thông báo tới app | Nguồn |
| --- | --- | --- | --- | --- |
| – | Assigned | Cán bộ phường giao / giao lại | `TASK_ASSIGNED` | FR-23, 24, 25 |
| Declined (chưa xét) | Accepted (cùng Hạn chót) | Cán bộ phường không chấp nhận lý do | `TASK_DECLINE_REVIEWED` | FR-28 |
| Declined (chưa xét) | Declined đã đóng | Cán bộ phường chấp nhận lý do | `TASK_DECLINE_REVIEWED` | FR-28 |
| Submitted | Approved | Cán bộ phường duyệt | **không có** | FR-30; Story 9.13 |
| Submitted | Returned | Cán bộ phường trả lại kèm lý do | `TASK_RETURNED` | FR-30 |
| Assigned, Accepted, Returned, On Hold | Cancelled | Cán bộ phường thu hồi kèm lý do | `TASK_CANCELLED` | FR-43; Story 6.3, 12.10 |
| Assigned, Accepted, Submitted, Returned | On Hold | Hệ thống, khi Nhóm nhận Cờ Chờ xác nhận từ bất kỳ nguồn nào (AI, người khác, gắn tay, gộp) | `TASK_ON_HOLD` (ưu tiên cao) | FR-51, 53 |
| On Hold | trạng thái trước | Cán bộ phường/Admin gỡ Cờ; Hạn chót mới bắt buộc nếu đã qua | `TASK_RESUMED` | FR-52; Story 12.17 |
| On Hold | Cancelled lý do "Phát hiện chất thải nguy hại" | Xác nhận Cờ | `TASK_CANCELLED` | FR-52, 43; Story 12.15 |
| (giữ nguyên) | Hạn chót đổi | Cán bộ phường | `TASK_DEADLINE_CHANGED` | FR-22 |

Hạn chót: mặc định 10 ngày làm việc, 1 ngày làm việc nếu Mức cuối Cao, Cán bộ phường sửa được (`prd#4 Hạn chót`; FR-23). On Hold: Hạn chót "ngừng tính, không nhắc, không quá hạn" nhưng không tự dời (FR-53; `prd#4.1`). Declined chưa xét không sang On Hold (`prd#4.1`).

**3.4 Nhãn trạng thái Web đã chọn** (`des#Web — Trạng thái` L1137-1170; chữ chốt ở `exp#Voice and Tone, Web` L292-303; cả bảng là `[ASSUMPTION]`, chờ chủ dự án duyệt, Open Questions **W12**)

| Gốc | Nhãn Web | Icon (ví dụ Lucide) | Token màu |
| --- | --- | --- | --- |
| Assigned | "Đã giao" | `send` | `status-submitted` |
| Accepted | "Đã nhận" | `check` | `status-received` |
| Declined | "Người nhận từ chối" | `user-x` | `warning` |
| Submitted | "Chờ nghiệm thu" | `clipboard-check` | `status-in-progress` |
| Approved | "Đã duyệt" | `circle-check` | `status-completed` |
| Returned | "Bị trả lại" | `undo-2` | `warning` |
| Cancelled | "Đã thu hồi" | `ban` | `status-closed` |
| On Hold | "Tạm dừng" | `octagon-pause` | `status-rejected` |

Quy tắc kèm: không hiện enum tiếng Anh; "Đã giao"/"Đã thu hồi" cùng hex, "Người nhận từ chối"/"Bị trả lại" cùng `warning`, phân biệt bằng chữ và icon; Declined không dùng "Bị từ chối" và không dùng `circle-x` (`des` L1162; `exp` L298). Dòng Nhiệm vụ On Hold trên web kèm `web.hazard.onhold`; Story 12.10 ghi lý do web "Tạm dừng do Cờ nguy hại".

---

## 4. Hành trình (User journeys)

PRD không đánh dấu đỉnh (climax) cho hành trình nào; "ĐỈNH" chỉ có trong `exp` cho hành trình Mini App và Web. **Không có hành trình nào trong `exp` dành cho app Flutter** (`exp` L20: "App Flutter của Cán bộ phòng ban chưa thiết kế; hành trình của vai trò này (phía hiện trường của UJ-3, UJ-4) chỉ được nhắc khi nó đổi điều Người dân hay cán bộ trên Web thấy").

**4.1 Hành trình PRD có vai trò này** (`prd#3.3`)
- **UJ-3. Anh Tuấn dọn xong và bị trả lại một lần.** Nhịp: (1) nhận thông báo Nhiệm vụ mới; (2) mở app, xem ảnh và vị trí, Hạn chót, thành viên nhóm; (3) chấp nhận → phản ánh sang In Progress, chị Lan được báo; (4) chiều hôm sau, 24 giờ trước Hạn chót, app nhắc sắp quá hạn; (5) anh cho người dọn, chụp ba ảnh sau xử lý, nộp Minh chứng; (6) anh Minh trả lại vì còn sót nệm cũ ở góc bãi; (7) anh Tuấn nhận thông báo kèm lý do, quay lại dọn nốt, nộp lại; (8) thành viên còn lại chỉ xem và nhận thông báo. Realizes FR-26, 29, 30, 33, 39, 42, 44. Đỉnh: **nguồn không nêu**.
- **UJ-4. Anh Tuấn từ chối một nhiệm vụ không đúng chuyên môn.** (1) được giao thông một đoạn cống tắc; (2) Đơn vị không có xe hút bùn, thiết bị thông cống; (3) từ chối, ghi lý do; (4) anh Minh xét, chấp nhận, giao lại cho cán bộ phòng ban khác; (5) anh Tuấn được báo kết quả xét. Edge: không chấp nhận lý do → Nhiệm vụ về anh Tuấn, phải tiếp tục. Realizes FR-23, 25, 27, 28, 33, 34.
- **UJ-7. Anh Minh xử lý một nhiệm vụ quá hạn** (phía app thụ động): Nhiệm vụ cống nghẹt của chị Thu quá hạn một ngày vẫn ở Assigned (chưa chấp nhận, chưa từ chối); anh Minh gọi không được, thu hồi kèm lý do, giao lại anh Tuấn với Hạn chót mới; chị Thu và anh Tuấn đều nhận thông báo; Người gửi không. Realizes FR-22, 23, 25, 40, 43.
- **UJ-9 edge 1** (AI lỗi): anh Tuấn được giao dọn xà bần, tới nơi thấy túi kim tiêm; bấm "Báo chất thải nguy hại" kèm ảnh; Nhiệm vụ On Hold, Hạn chót ngừng tính, Cảnh báo đỏ bật; anh Minh xác nhận Cờ → Nhiệm vụ tự Cancelled lý do "phát hiện chất thải nguy hại", anh Tuấn được báo rời hiện trường; sau thu gom, anh Minh ghi Kết thúc "còn chất thải thông thường", giao anh Tuấn dọn phần xà bần còn lại. Realizes (phần này) FR-33, 42, 43, 51, 52, 53, 55.
- **UJ-2 (cuối):** anh Minh giao Nhiệm vụ cho Nhóm xử lý hai người, anh Tuấn Trưởng nhóm, Hạn chót sau hai ngày → bàn giao sang app.
- **UJ-5:** bắt đầu bằng Minh chứng anh Tuấn nộp lại (đầu ra của UJ-3) → anh Minh duyệt → Approved, Nhóm Completed; PRD không ghi anh Tuấn được báo.
- **UJ-6:** Admin tạo tài khoản Cán bộ phòng ban mới, gán phòng ban, "giao thông tin đăng nhập ban đầu" (ngoài hệ thống).
- **UJ-8:** hai Nhiệm vụ giao cán bộ hai phòng, Hạn chót mặc định 10 ngày làm việc (không nhịp nào trên app).
- **UJ-10:** Lãnh đạo lọc "chưa đọc": Người nhận chưa mở Nhiệm vụ giao từ chiều thứ Sáu "dù hệ thống đã nhắc" → hành vi đọc của vai trò này là thứ bị theo dõi (FR-62, 63).

**4.2 Hành trình Web bàn giao sang vai trò này** (`exp#Key Flows`)
- Web UJ-2 #10 (L1106): giao 1 Nhiệm vụ cho Nhóm xử lý, anh Tuấn Trưởng nhóm, Hạn chót sửa thành sau hai ngày.
- Web UJ-5 (L1133-1146): khối "Minh chứng chờ nghiệm thu" có dòng của anh Tuấn; Trả lại → anh Tuấn nhận lý do; nếu quá hạn thì Đổi Hạn chót, anh Tuấn được báo.
- Web UJ-7 (L1147-1157): thu hồi chị Thu, giao lại anh Tuấn; nhánh lỗi: chị Thu chấp nhận trên app đúng lúc thu hồi → web gặp 409 (đua giữa hai bề mặt).
- Web UJ-9 nhánh lỗi 1 (L1123-1129): nhận Cờ từ app ("Flutter, chưa thiết kế"), xác nhận → anh Tuấn "nhận thông báo phải rời hiện trường"; Giao lại anh Tuấn sau Kết thúc.
- Nhánh phụ `[ASSUMPTION]`: UJ-4 xét lý do từ chối (L1171-1178); UJ-6 tạo tài khoản, cán bộ phòng ban đăng nhập web gặp `web.err.wrong-platform` (L1180-1186); UJ-8 giao 3 Nhiệm vụ (L1188); Xác minh hiện trường "Cán bộ phòng ban sẽ thấy kết quả này ở chi tiết Nhiệm vụ" (L1209-1213); gỡ Cờ tại hiện trường khi nguồn là Cán bộ phòng ban, Nhiệm vụ của anh Tuấn về Đã nhận với Hạn chót mới (L1215-1222).
- `exp` "Màn đỉnh của Web" (L108) không có màn nào trên app.

---

## 5. Ràng buộc nền tảng, kỹ thuật

**5.1 Nền tảng và stack**
- Flutter 3.50 (Dart 3.14.0), bản Flutter ghim trong repo; `apps/mobile` nằm ngoài workspace pnpm; client Dart sinh từ `contracts/openapi.json` vào `lib/api/generated` (OpenAPI Generator `dart-dio` `[ASSUMPTION]`), không sửa tay; tên file Dart `snake_case` (`spine#Stack, AD-1 quy tắc 4, Conventions`; `readme-mobile`; chốt 13/11, `chot#8 quyết định 25`; `prd#14.1 câu 37`).
- Gói: `firebase_messaging` 17, `flutter_secure_storage` 11, `camera` 0.12, `geolocator` 14, `flutter_image_compress` 2.5, `path_provider` 2.1 (bản nháp), `google_maps_flutter` 2.19, `dio` 5 + `flutter_riverpod` 3 `[ASSUMPTION]` (`spine#Stack`). `google_maps_flutter` 2.19 đòi Flutter ≥ 3.47, `camera` 0.12 đòi ≥ 3.44 (`spine#R2`).
- **UI kit (Material / Cupertino / tự dựng): nguồn không nêu.** `memlog` dòng 12: "(assumption) … Flutter chưa nêu UI kit — chờ xác nhận". Ba client "không dùng chung component giao diện" (`spine#Conventions, Trạng thái phía client`).
- Android trước; iOS chỉ khi còn thời gian (Deferred); code nghiệp vụ không dùng API chỉ có ở Android (`spine#A2, Deferred`; `prd#NFR-7`; `chot#7 quyết định 18`). **Phiên bản Android tối thiểu: nguồn không nêu.** Kích thước màn, máy tính bảng: **nguồn không nêu**.
- Phát hành: APK cài tay, `flutter build apk`, không lên store (`spine#A7`; Story 0.14). `applicationId` chưa chốt, phải trùng app Firebase (Story 0.14 Cần chốt). Khóa Maps của app giới hạn theo tên gói + chữ ký APK (AD-21 quy tắc 2). App dưới phiên bản tối thiểu (setting) nhận 426 trên mọi route trừ `/files`, `/health` (Story 0.9; AD-1 quy tắc 6). Cách người dùng nhận APK mới sau 426: **nguồn không nêu**.

**5.2 Phiên, bảo mật**
- Tài khoản do Admin tạo; không tự đăng ký, không tự khôi phục mật khẩu; token mờ có phiên ở server (không JWT), lưu secure storage; mỗi request nạp phiên, tài khoản bị khóa → 401 ngay; ánh xạ cố định `TASK_ASSIGNEE` ↔ `mobile`, sai → `WRONG_PLATFORM` kèm tên nền tảng đúng (AD-5 quy tắc 1-5; A6).
- **Thời hạn phiên mobile: setting, giá trị mặc định nguồn không nêu** (AD-5 quy tắc 4; Story 1.6 Cần chốt; NFR-5 chỉ nêu phiên web 8 giờ). Khóa đăng nhập 15 phút sau 5 lần sai; mật khẩu băm (NFR-5). Mật khẩu ≥ 8 ký tự `[ASSUMPTION]` (`sd#9.C`).
- Giới hạn tần suất `/auth`, `/uploads`; hạn mức ảnh và dung lượng tải lên mỗi tài khoản mỗi ngày (setting) → 429 (AD-14 quy tắc 3; `spine#Conventions, Lỗi`).
- Ảnh tải xuống chỉ qua `/files/:id` có chữ ký HMAC, hạn ngắn (setting); không URL công khai (AD-14 quy tắc 5-6; NFR-5). Backend mã hóa lại ảnh, bỏ metadata (AD-14 quy tắc 1).
- Phạm vi dữ liệu: Nhiệm vụ mình là Người nhận hoặc thành viên + tên/vai trò Đơn vị khác; nội dung Nhóm chỉ khi Nhiệm vụ còn mở `[ASSUMPTION]` (AD-2 quy tắc 7; NFR-4). Ngoài phạm vi → 404.
- Lỗi: thân `ApiError` (`code`, `message` tiếng Việt do server viết, `fields`); client hiển thị `message`; 400, 401, 403, 404, 409 (`INVALID_STATE`, `IDEMPOTENCY_KEY_REUSED`), 413, 426, 429; thêm `UPLOAD_EXPIRED`, `WRONG_PLATFORM` (`spine#Conventions, Lỗi`; Story 0.10, 1.6, 8.1).

**5.3 Push**
- FCM HTTP v1, backend gửi thẳng tới **token FCM gốc** (`getToken()`); giữ token có chủ ý ở v1, chuyển FID để Deferred (`scp#4 Đề xuất 9`; `chot#11 quyết định 45`; AD-10 quy tắc 6; M15). Token duy nhất, gắn lại khi đăng nhập, xóa khi đăng xuất, khi tài khoản bị khóa, khi FCM báo hết hiệu lực.
- Chỉ đẩy tới Cán bộ phòng ban; dòng DB là nguồn chính, đẩy ít nhất một lần, client bỏ trùng theo id (AD-10 quy tắc 1-5; NFR-6, NFR-8).
- Payload: id thông báo, loại, id đối tượng, tiêu đề cố định theo loại; "Nhiệm vụ chuyển On Hold" có tiêu đề an toàn cố định + ưu tiên cao (AD-10 quy tắc 5). Nội dung (body) của push: **nguồn không nêu** ngoài "tiêu đề cố định".
- Giờ im lặng / không làm phiền: **nguồn không nêu** (nhắc chưa đọc tính theo đồng hồ, có thể rơi vào buổi tối: Story 11.3).

**5.4 Mạng yếu, offline, chạy nền**
- Không làm offline đầy đủ; **chỉ nộp Minh chứng** có hàng đợi gửi lại trên máy (A5; AD-19 quy tắc 6; `chot#6 A5`). Bốn lệnh mang `Idempotency-Key`: gửi phản ánh, nộp Minh chứng, báo chất thải nguy hại, trả lời Yêu cầu bổ sung (AD-19 quy tắc 1). Backend không có khái niệm nháp; gửi lại thì tải ảnh trước rồi gửi lệnh (AD-19 quy tắc 4). Lệnh đã cũ (On Hold, Cancelled) → 409, lỗi không ghi khóa nên gửi lại được (AD-19 quy tắc 5).
- Ảnh chưa gắn bị dọn sau thời hạn setting "không ngắn hơn thời gian client giữ bản nháp" (AD-14 quy tắc 2) — thời gian giữ nháp **nguồn không nêu**.
- Nén ảnh ≤ 2 MB trước khi tải (NFR-10; A4; AD-14 quy tắc 7).
- Tải lên chạy nền, đồng bộ nền: **nguồn không nêu**; Story 8.2 mô tả thử lại do người bấm.
- Chấp nhận, từ chối, báo nguy hại khi mất mạng: không có hàng đợi; chỉ Story 12.9 nêu "báo lỗi và cho gửi lại với cùng khóa" cho báo nguy hại.

**5.5 Camera, GPS, bản đồ**
- Camera trong app, không thư viện ảnh; GPS lúc chụp; nguồn ảnh `CAMERA`; Minh chứng và báo nguy hại từ mobile chỉ nhận `CAMERA` (A4; AD-14 quy tắc 4). Backend luôn ghi thêm thời điểm nhận.
- Không có quyền vị trí / chưa có GPS → không cho chụp Minh chứng (Story 8.1). Cách xin quyền camera, vị trí (lời giải thích trước hộp hỏi quyền): **nguồn không nêu** cho mobile (chỉ có cho Mini App).
- Bản đồ: Google Maps Platform (Maps SDK for Android qua `google_maps_flutter`), giới hạn khung phường; client không gọi geocode; địa chỉ do backend lưu lúc gửi, có thể trống (AD-21). Ranh giới phường từ `/config` (AD-17; Story 0.9). Chỉ đường / mở app bản đồ ngoài: **nguồn không nêu**.

**5.6 NFR khác chạm mobile**
- NFR-7: giao diện tiếng Việt; "app mobile theo cỡ chữ hệ thống của điện thoại". Giờ hiển thị theo giờ Việt Nam, API trả UTC (`spine#Conventions, Thời gian`). Câu lỗi và thông báo do server dựng (`spine#Conventions, Văn bản`).
- Hiệu năng cho app mobile (thời gian mở, tải danh sách, nộp Minh chứng): **nguồn không nêu** (NFR-1 chỉ cho gửi phản ánh). Quy mô: 20 cán bộ đồng thời (NFR-3).
- Chuẩn khả năng truy cập: **nguồn không nêu** (`sd#7`). Hai spine tự đặt WCAG 2.2 AA cho Mini App và Web là quyết định của đội dự án (`exp#Accessibility Floor` L908, L938), chưa áp cho Flutter.
- Dark mode: **nguồn không nêu** cho Flutter; hai spine chỉ light mode (`des` frontmatter `description`; `memlog`).
- Log không chứa dữ liệu cá nhân (AD-22); push không chứa dữ liệu cá nhân (NFR-8, AD-10).
- CI: `flutter analyze`, `flutter test`, client Dart khớp `openapi.json`, `pubspec.lock` commit (Story 0.14; `spine#Conventions, Git và CI`).
- Rủi ro R9: bốn ngôn ngữ cho năm người; app mobile không dùng chung mã với web (`spine#R9`).

---

## 6. Mâu thuẫn, khoảng trống (mới; F-x). Liên quan M-x của `sd` ghi rõ

- **F-1. Mức ưu tiên push khi Nhiệm vụ trở lại sau gỡ Cờ.** `prd#FR-33`: "thông báo ưu tiên cao khi Nhiệm vụ chuyển On Hold … và khi Nhiệm vụ trở lại trạng thái trước sau khi Cờ bị gỡ"; Story 12.17 cũng ghi "thông báo ưu tiên cao rằng Nhiệm vụ đã trở lại". Ngược lại `spine#AD-10 quy tắc 5` chỉ nêu On Hold ưu tiên cao, và Story 9.7: "các loại khác dùng mức ưu tiên thường". `TASK_RESUMED` ưu tiên nào chưa thống nhất.
- **F-2. GPS của ảnh báo chất thải nguy hại.** Story 8.1 (Minh chứng): thiếu tọa độ → 400, app không cho chụp khi chưa có GPS. Story 12.9 (báo nguy hại) chỉ trả 400 khi thiếu ảnh, thiếu ghi chú, hoặc ảnh không phải `CAMERA`; không nêu tọa độ. AD-14 quy tắc 4 nói ảnh "chụp trực tiếp" mang thời điểm, tọa độ, nguồn. FR-51 chỉ nói "ảnh chụp trực tiếp trong app và ghi chú". Không rõ báo nguy hại có bị chặn khi mất GPS không (việc an toàn).
- **F-3. Nhiệm vụ đã đóng còn thấy gì.** AD-2 quy tắc 7 `[ASSUMPTION]`: khi đóng "chỉ còn dòng tóm tắt và **Minh chứng của chính mình**". Story 7.2 liệt kê trường còn lại (trạng thái, Hạn chót, Đơn vị, Loại phản ánh, Khu vực, lý do thu hồi/từ chối), không có Minh chứng. Story 7.2 Cần chốt (1) còn ghi giới hạn này không có trong FR-42/NFR-4.
- **F-4. Không báo cho Người nhận khi được duyệt.** FR-33 và danh mục 9 loại ở Story 9.6, 9.13 không có loại cho Approved hay Nhóm Completed; UJ-3/UJ-5 không cho anh Tuấn biết kết quả. Khoảng trống, không phải mâu thuẫn.
- **F-5. Phạm vi offline của báo nguy hại.** NFR-10 chỉ nêu bản nháp cho gửi phản ánh và nộp Minh chứng; A5/AD-19 quy tắc 6 chỉ cho Minh chứng có hàng đợi. Báo nguy hại có `Idempotency-Key` (AD-19 quy tắc 1) nhưng Story 12.9 chỉ "báo lỗi và cho gửi lại với cùng khóa"; tắt app thì ảnh và ghi chú có còn không: nguồn không nêu. Chấp nhận/từ chối khi mất mạng: nguồn không nêu cách hiện.
- **F-6. Gửi lại tự động hay do người bấm.** AD-19 và Story 0.14 gọi là "hàng đợi gửi lại"; Story 8.2 chỉ mô tả "khi có mạng trở lại và tôi bấm thử lại". Story 12.10 ghi "hàng đợi gửi bản nháp và nhận 409 … không tự gửi lại", ngầm cho thấy hàng đợi có tự gửi. Chưa chốt.
- **F-7. Thời hạn phiên mobile và push mở Nhiệm vụ.** Giá trị mặc định chưa có (Story 1.6 Cần chốt); Story 9.7 có nhánh "chưa có phiên thì đưa tới đăng nhập rồi mở Nhiệm vụ đó". Tần suất người dùng phải đăng nhập lại phụ thuộc giá trị này.
- **F-8. "sắp quá hạn" trên app.** Cán bộ phường có bộ lọc "Nhiệm vụ sắp quá hạn" (FR-22) và chuỗi `web.label.task` có "sắp quá hạn"; FR-42/Story 7.1 cho app chỉ lọc theo trạng thái và "Nhiệm vụ quá hạn". Người nhận nhận push `TASK_DUE_SOON` nhưng danh sách không có nhãn/lọc tương ứng: nguồn không nêu.
- **F-9. Nhãn trạng thái Web viết theo góc nhìn Cán bộ phường.** "Đã giao", "Người nhận từ chối" (`des` L1152-1161) là cách gọi của người giao; app hiển thị cho chính Người nhận. Nguồn không nêu Flutter có dùng lại bảng nhãn Web không; bảng đó cũng còn chờ duyệt (W12). Declined chưa xét và Declined đã đóng dùng chung một nhãn trên Web.
- **F-10. Hai câu On Hold.** Màn chi tiết: "Dừng xử lý, không tiếp xúc chất thải" (FR-42; Story 12.10; `web.hazard.onhold`). Push: "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường" (Story 9.7; FR-33 "nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường"). UJ-9 khi Cancelled: "được báo rời hiện trường". Không mâu thuẫn nghĩa, nhưng hai chuỗi khác nhau cho cùng tình huống.
- **F-11. Ai cầm app.** Định nghĩa PRD (người "xử lý ngoài hiện trường") vs UJ-3 "anh cho người dọn" vs `chot#3 câu 6` (người đi hiện trường có thể là đội vệ sinh, tổ dân phố, không có tài khoản). Ảnh hưởng: người chụp Minh chứng/báo nguy hại có phải người có tài khoản không. Chưa trả lời.
- **F-12. Lý do trả lại/thu hồi tới Người nhận nguyên văn** (`web.err.required-reason`: "Người nhận sẽ đọc nguyên văn"), nhưng không nằm trong push (Story 9.1, 9.7); chỉ đọc được trong app. Không mâu thuẫn; ghi để UX biết lý do chỉ có trong danh sách thông báo và chi tiết.
- **F-13. Mốc đã đọc khi mất mạng.** Mốc ghi bằng `POST /read` lúc mở chi tiết (Story 7.4); mở chi tiết khi không có mạng thì mốc có được ghi lại sau không: nguồn không nêu (chỉ có lưới an toàn: chấp nhận/từ chối/báo nguy hại tự ghi mốc nếu còn trống, AD-20 quy tắc 1).
- **F-14. Đơn vị của anh Tuấn.** PRD không nêu; `exp` L1106 giả định KTHTDT (dòng chủ trì). UJ-4 (Đơn vị không có xe hút bùn, việc thông cống) không đối chiếu với giả định này.
- **F-15. Số ảnh, độ dài chữ.** Số ảnh tối đa của Minh chứng và báo nguy hại, độ dài lý do từ chối và ghi chú: nguồn không nêu (Mini App có tối đa 5 ảnh, cấu hình; FR-6).
- **F-16. Bản nháp kẹt.** Bản nháp của Nhiệm vụ đã Cancelled "giữ nguyên, không tự xóa" (Story 8.2, 12.10); người dùng xóa nháp thế nào: nguồn không nêu.
- **Nối với M-x của `sd`:** **M-2** (quyết định 8 "web responsive cho người xử lý, không app mobile" bị quyết định 16 thay; Cán bộ phường vẫn chụp bằng web `capture` → hai nơi chụp ảnh, hai nguồn `CAMERA` / `WEB_CAPTURE`, mức chống ảnh cũ khác nhau). **M-12** (`epics` ghi nguồn bản 16/11; `scp` 22/11 không đổi story nào của Epic 7, 8, 9.6, 9.7, 12.9, 12.10). `gt` và `r1s6` khớp PRD về app mobile (FE-06, FE-07; Bước 5), không thêm mâu thuẫn.

---

## 7. Mốc nhất quán từ hai spine (Flutter phải dùng lại hoặc quyết định có dùng)

**7.1 Hướng hình ảnh** (`des#Brand & Style` L698-714): hướng **B "Giấy kem"**; chỉ light mode; không logo, nhận diện bằng chữ "WRMS · Phường Hòa Xuân"; tông ấm theo Cổng Dịch vụ công quốc gia; không xanh Zalo, không xanh Cổng Đà Nẵng; ba tiêu chí "chuyên nghiệp, đơn giản, theo Human Interface Guidelines" (nguyên tắc, không hình thức; "không bắt chước giao diện iOS trên Android"). Icon: một bộ nét mảnh MIT/ISC, ví dụ Lucide, nét 1.6px lưới 24, không trộn hai bộ (`des` L966). Web có thêm: dải Cảnh báo đỏ nền đặc `status-rejected` + chữ `on-accent` (6.91:1) là mảng màu đặc duy nhất; `web-hazard-tag` luôn có icon tam giác (`des#Colors, Web`).

**7.2 Token màu** (`des` frontmatter): `accent` #B4481F; `on-accent` #FFFFFF; `surface-base` #FFFCF5; `surface-card` #FFFFFF; `surface-selected` #FBEFE6; `ink` #271C14; `ink-secondary` #6B5C4C; `line` #EBE1CE; `line-strong` #E2D5BC; `border-input` #94836F; `status-submitted` #6B5C4C; `status-received` #256A72; `status-in-progress` #955800; `status-completed` #2A6A38; `status-completed-surface` #E6F1E6; `status-rejected` #A33224; `status-closed` #6B5C4C; `warning` #8A3A1A; `warning-surface` #FFF7EE `[ASSUMPTION]`. Mọi cặp chữ/nền đạt WCAG AA (`des#Colors`).

**7.3 Chữ** (`des` frontmatter; `des#Typography` L813-816): chồng font hệ thống `-apple-system, "SF Pro Text", Roboto, "Segoe UI", sans-serif` (Roboto trên Android; Figma dùng Inter làm đại diện); không web font. Cỡ / đậm / cao dòng: `display` 30/600/1.2; `h1` 26/600/1.25; `h2` 17/600/1.3; `body` 16/400/1.45; `body-strong` 16/600/1.45; `meta` 14/400/1.4; `label` 14/600/1.2; `button` 17/600/1.2; `button-hero` 19/600/1.25; `tab` 13/400/1.2; `web-heading` 20/600/1.3.

**7.4 Hình, khoảng cách:** `rounded` sm 10, md 12, lg 14, full 9999; `spacing` 1-5 = 4/8/12/16/24, `screen-margin` 24, `section-gap` 28, `row-padding-y` 14, `tap-min` 44; `button-primary` cao tối thiểu 52, bo `lg` (`des` frontmatter).

**7.5 Nhãn trạng thái:** bảng Nhiệm vụ ở mục 3.4 (W12 chờ duyệt). Cờ nguy hại nguyên văn PRD "Chờ xác nhận" / "Đã xác nhận" / "Đã gỡ" / "Đã xử lý" (`web.hazard.flag-states`). Mức ưu tiên "Thấp", "Trung bình", "Cao", chữ thường không màu `[ASSUMPTION]` (`des` L1167). Nhãn thời hạn nguyên văn PRD "quá hạn", "quá hạn đọc" (chip `warning`, icon `clock-alert`), "chưa đọc", "chưa xử lý" (chữ `meta`) (`des` L1168).

**7.6 Copy Deck id liên quan Nhiệm vụ** (`exp#Copy Deck, Web` L1433+)
- Nguyên văn PRD: `web.hazard.onhold` "Dừng xử lý, không tiếp xúc chất thải"; `web.hazard.cancel-reason` "Phát hiện chất thải nguy hại"; `web.label.task` "quá hạn" / "quá hạn đọc" / "chưa đọc" / "chưa xử lý" / "sắp quá hạn"; `web.label.milestones` "Mốc đã đọc" / "Mốc đã xử lý" / "Mốc đã trả lời công dân"; `web.ext.label` "phối hợp ngoài hệ thống"; `web.hazard.flag-states`; `web.lock.hazard` (câu khóa FR-53).
- Nguồn story: `web.routing.roles` "chủ trì" / "phối hợp" / "đã giao"; `web.lock.accept-first` "Phải Nghiệm thu trước".
- Diễn đạt lại: `web.err.wrong-platform` "Tài khoản Cán bộ phòng ban dùng app WRMS trên điện thoại, không đăng nhập trên web." (gọi app là "app WRMS").
- Chờ duyệt (phía người giao, nguồn của lý do tới app): `web.modal.cancel`, `web.modal.return`, `web.modal.reassign`, `web.modal.deadline` (thân "Người nhận được báo."), `web.modal.decline`, `web.btn.task-row`, `web.msg.returned`, `web.msg.cancelled`, `web.err.required-reason` ("Người nhận sẽ đọc nguyên văn"), `web.err.invalid-state` (biến thể "Nhiệm vụ vừa được…"), `web.err.login-locked`, `web.err.account-locked`, `web.err.deadline-past`, `web.empty.tasks` "Chưa có Nhiệm vụ nào.".
- Id Mini App Web dùng lại khi câu giống hệt: `btn.retry`, `btn.sending`, `err.list`, `err.detail-photo`, `err.photo-upload`, `err.map`, `notif.empty`, `sr.loading`, `sr.unread`, `sr.before-after`, `hazard.label` (`exp` L1435).
- Chuỗi nguyên văn nguồn chưa có id: nút "Báo chất thải nguy hại" (FR-42, 51); "Minh chứng chờ gửi" (Story 8.2); tiêu đề push On Hold "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường" (Story 9.7).

**7.7 Giọng, thuật ngữ** (`exp#Voice and Tone` L239-328): không xưng hô, không chào tên, không dấu chấm than, không emoji; cán bộ không bao giờ thấy enum hay tên trạng thái tiếng Anh; hiển thị nguyên văn `message` của backend, không hiện mã lỗi; tên người là họ tên Admin nhập, không thêm "anh/chị"; nhãn nút bắt đầu bằng động từ, có "…" khi chỉ mở hộp/màn; thành công là câu quá khứ nêu việc. Thuật ngữ giữ nguyên văn PRD §4: Nhiệm vụ, Người nhận, Nhóm xử lý, Trưởng nhóm, Hạn chót, Minh chứng, Nghiệm thu, Đơn vị xử lý, Đơn vị chủ trì, Đơn vị phối hợp, Mức cuối, Xác minh hiện trường, Cờ nguy hại, Chất thải nguy hại, Mốc đã đọc, Mốc đã xử lý. Tên Đơn vị, Lĩnh vực, Loại phản ánh lấy từ danh mục, không viết cứng.

**7.8 Đã quyết trong `memlog` có chạm Flutter:** thứ tự thiết kế Mini App → Web → Flutter (dòng 13); Update mode thêm Flutter vào hai spine "theo cách đã thêm Web", Coaching path (dòng 127-129); font thật là font hệ thống, Roboto trên Android (dòng 69). Open Questions của spine nhắc phòng ban: W12 (nhãn trạng thái), W6 (Hạn đọc đồng hồ hay giờ làm việc), W10 (mức chống ảnh cũ của web so với app) (`exp#Open Questions, Web` L1684+). Không Open Question nào của spine dành cho Flutter.

---

## 8. Câu hỏi mở chưa giải được từ nguồn

1. Pilot có bao nhiêu Cán bộ phòng ban, ở Đơn vị nào; TTCU, TYT có thật dùng app không (`prd#14 câu 4, 24`; CXM-2, CXM-4).
2. Ai nhận Nhiệm vụ trong KTHTDT (Trưởng phòng phân lại hay công chức nhận thẳng); người cầm app có tự ra hiện trường không, hay điều đội vệ sinh/tổ dân phố (`prd#14 câu 24, 32`; `chot#3 câu 6, 13`; `research#7 câu 3, 4`; F-11).
3. Máy dùng: cá nhân hay cơ quan, đời Android nào, tối thiểu Android bao nhiêu; cán bộ quen điện thoại hay máy tính (`chot#3 câu 11`).
4. Flutter dùng UI kit nào (Material, Cupertino, tự dựng) và có dùng nguyên hướng B "Giấy kem", chỉ light mode, nguyên tắc HIG trên Android như hai spine không (`memlog` dòng 12).
5. App dùng lại bảng nhãn trạng thái Web (góc nhìn người giao, W12 chưa duyệt) hay nhãn riêng cho Người nhận; Declined chưa xét và đã đóng hiện ra sao (F-9).
6. Chuẩn khả năng truy cập cho app (spine đặt WCAG 2.2 AA cho hai bề mặt kia; nguồn không nêu).
7. Thời hạn phiên mobile mặc định (Story 1.6; F-7); `applicationId` (Story 0.14); cách phát APK mới khi gặp 426.
8. Số ảnh tối đa, độ dài ghi chú và lý do; có lý do từ chối mẫu không (F-15).
9. Báo nguy hại có bắt buộc GPS không (F-2); có lưu nháp khi mất mạng hay tắt app không (F-5).
10. Hàng đợi gửi lại tự động hay người bấm (F-6); thời gian giữ nháp trên máy (AD-14 quy tắc 2); cách bỏ nháp kẹt của Nhiệm vụ đã thu hồi (F-16).
11. `TASK_RESUMED` ưu tiên cao hay thường (F-1).
12. Người nhận có được báo khi Nhiệm vụ được duyệt / Nhóm xong không (F-4).
13. Có nhãn hay lọc "sắp quá hạn" trên app không (F-8).
14. Giờ im lặng cho push; Hạn đọc 4 giờ theo đồng hồ hay giờ làm việc (`prd#14 câu 33`; W6).
15. Nhiệm vụ đã đóng có còn hiện Minh chứng của chính mình không; giới hạn "nội dung Nhóm chỉ khi Nhiệm vụ còn mở" có được nhóm xác nhận không (F-3; Story 7.2 Cần chốt).
16. Có cho Người nhận thấy kết quả Kiểm tra hiện trường không (Story 8.7 Cần chốt 2).
17. Mốc đã đọc khi mở chi tiết lúc mất mạng (F-13).
18. Có cần chỉ đường / mở Google Maps ngoài từ chi tiết Nhiệm vụ không (nguồn không nêu).
19. Hồ sơ cán bộ gồm trường nào, có số điện thoại không (Story 1.7 Cần chốt).
20. Cách xin quyền camera và vị trí trên Android (lời giải thích, khi bị từ chối vĩnh viễn) (nguồn không nêu cho mobile).
21. iOS có làm trong v1 không ("nếu còn thời gian"; Deferred).
