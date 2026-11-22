# Báo cáo kiểm tra Architecture Spine WRMS

- **Ngày kiểm:** 22/11/2026
- **Đối tượng:** `ARCHITECTURE-SPINE.md` (`status: final`, sửa lần cuối 16/11/2026, 27 AD, 778 dòng)
- **Kiểu kiểm:** Validate. Spine không bị sửa trong lượt này; chỉ có năm file mới trong `reviews/`.

## Kết luận

Phần lõi backend đứng vững, nhưng spine chưa nên giữ `status: final`. Hai lô sửa phân quyền ngày 13/11 và 16/11 đặt `ownerOfficer` và vai trò duyệt của Admin lên các quy tắc viết khi mọi Cán bộ phường còn thấy mọi Nhóm, và để lại lỗ ở chỗ nối. Kết quả spike ngày 22/11 chưa được đưa vào. Vài dòng Stack đã trôi sau 9 đến 11 ngày.

- Không có phát hiện mức nghiêm trọng. Có 9 phát hiện mức cao sau khi gộp và xét lại (10 trước khi xét).
- Năm phát hiện mức cao nằm ở backend và đều thuộc phần phân quyền (mục 1 đến 5 bên dưới). Nên sửa trước khi viết các epic dùng `ownerOfficer`.
- Ba điểm spike chưa chạy (S6, S7, S8) chỉ chạm Mini App. Chúng không chặn việc dựng khung `apps/api`.

## Cách kiểm

| Bước | Kết quả |
| --- | --- |
| `lint_spine.py` | 0 phát hiện |
| Rubric (checklist spine tốt) | 0 nghiêm trọng, 2 cao, 13 trung bình, 8 thấp |
| Phản biện (hai đơn vị cùng tuân AD mà vẫn lệch) | 0 nghiêm trọng, 3 cao, 7 trung bình, 2 thấp |
| Đối chiếu spike, file chốt mục 8 và 9, và các FR được bind | 0 nghiêm trọng, 4 cao, 10 trung bình, 11 thấp |
| Kiểm phiên bản và hành vi trên web | 0 nghiêm trọng, 1 cao, 4 trung bình, 6 thấp |

Tổng thô là 71 phát hiện; nhiều phát hiện trùng nhau giữa các lens. Số trung bình và thấp chưa được gộp trùng.

Bốn reviewer chạy độc lập, mỗi reviewer một ngữ cảnh riêng. Lượt chạy bị ngắt giữa chừng vì hết hạn mức sử dụng, rồi được chạy tiếp; cả bốn đã hoàn tất.

**Phần đã được đối chiếu lại bằng tay** (đọc đúng dòng trong spine, PRD và `KET-QUA.md`): chín phát hiện mức cao từ rubric, phản biện và đối chiếu spike, cùng phát hiện về xuất CSV.

**Phần chưa được đối chiếu lại:** các nguồn web của reviewer kiểm phiên bản (FCM, Spring Boot 4.2, springdoc 3.2.1, PostgreSQL 18.7), và toàn bộ phát hiện mức trung bình và thấp. Không reviewer nào chạy code; mọi kết luận "chạy được với nhau" là suy từ tài liệu và mã nguồn.

## Phát hiện mức cao

### 1. Cán bộ phường bị chặn khỏi danh sách Nhóm nguy hại

- **Ở đâu:** AD-2 quy tắc 8, dòng 97.
- **Spine viết:** "Guard toàn cục chỉ cho `WARD_LEADER` gọi hai route này; `WARD_OFFICER` nhận 403."
- **PRD viết (FR-13, `prd.md` dòng 501):** "Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách."
- **Hệ quả:** không route nào mang danh sách Nhóm nguy hại cho Cán bộ phường. Cảnh báo đỏ (AD-10 quy tắc 8) chỉ gồm Cờ `PENDING`, không gồm Cờ `CONFIRMED`.
- **Sửa:** cho `WARD_OFFICER` gọi `GET /officer/hazard-groups` với phạm vi `ownerOfficer`; giữ 403 cho `GET /officer/queue`.
- **Trạng thái:** đã xác nhận. Ba lens cùng tìm ra.
- **Xử lý đề xuất:** sửa ngay.

### 2. Thiếu bảng "vai trò nào gọi lệnh nào, khi Nhóm ở trạng thái nào"

- **Ở đâu:** AD-4 quy tắc 2 và 3, dòng 116 và 117.
- **Spine viết:** danh sách lệnh Admin gọi được, và danh sách cấm của `WARD_OFFICER`: "gom, tách, gộp, tiếp nhận, từ chối, chuyển quyền phụ trách, mở lại dữ liệu ẩn".
- **Lỗ:** danh sách cấm không có `decideFlaggedImage`, `setRepresentative`, `changeCategory`. FR-15 (`prd.md` dòng 518) chỉ cho Admin giữ hoặc loại Ảnh bị gắn cờ. Hai lệnh này không phải chuyển trạng thái, nên cột "Ai" ở PRD §4.1 không che được.
- **Hệ quả:** người viết lệnh theo đúng chữ của AD-4 có thể cho Cán bộ phường loại ảnh trên Nhóm mình phụ trách.
- **Sửa:** thay hai danh sách bằng một bảng lệnh × vai trò × trạng thái Nhóm × tiền tố route × module. Bảng này cũng đóng phát hiện 5 của lens phản biện.
- **Trạng thái:** đã xác nhận phần danh sách thiếu. Quyền của Cán bộ phường với `changeCategory` sau khi tiếp nhận cần đối chiếu PRD khi lập bảng.
- **Xử lý đề xuất:** sửa ngay; một ô cần nhóm quyết.

### 3. Lệnh chỉ ghi bảng của module không rõ có kiểm chủ Nhóm không

- **Ở đâu:** AD-25 quy tắc 3 (dòng 364), AD-4 quy tắc 3 (dòng 117), AD-7 quy tắc 3 (dòng 149).
- **Spine viết:** use case ghi Xác minh hiện trường, Yêu cầu bổ sung và đánh giá "gọi `assertGroupState` của lifecycle trước".
- **Lỗ:** tên hàm và AD-25 chỉ nói về trạng thái. Người viết `assertGroupState` có thể chỉ nhận id Nhóm và các trạng thái cho phép; người viết `modules/casework` tin rằng lifecycle đã kiểm `ownerOfficer`. Phạm vi dòng của AD-2 quy tắc 5 chỉ áp cho truy vấn đọc.
- **Hệ quả:** Cán bộ phường B ghi Xác minh hiện trường hoặc gửi Yêu cầu bổ sung trên Nhóm của Cán bộ phường A. Chủ cũ sau `transferOwner` vẫn ghi được.
- **Sửa:** ghi rõ `assertGroupState` có dạng `(actor, id, các trạng thái cho phép)` và kiểm người thao tác sau khi khóa: `WARD_OFFICER` phải là `ownerOfficer`, `RESIDENT` phải là Người gửi, `TASK_ASSIGNEE` phải là Người nhận hoặc thành viên. Mỗi use case có một test từ chối.
- **Trạng thái:** có cơ sở. Có một cách đọc đóng được lỗ này (`assertGroupState` nằm trong bảng lệnh, và AD-4 quy tắc 3 nói về mọi "lệnh"), nhưng spine không viết ra.
- **Xử lý đề xuất:** sửa ngay, một câu.

### 4. "Tiếp nhận trước trong cùng lệnh" không có bước dùng chung

- **Ở đâu:** AD-4 quy tắc 2 (dòng 116), AD-7 quy tắc 4 (dòng 150), AD-18 quy tắc 4 (dòng 291), Structural Seed (dòng 632).
- **Spine viết:** `confirmHazard` và `raiseHazard` trên Nhóm `SUBMITTED` "tiếp nhận Nhóm trước trong cùng lệnh (cùng tác dụng với `receiveGroup`)". Chủ từng epic tự viết lệnh của mình.
- **Lỗ:** bước dùng chung duy nhất có tên là `settleGroup`. Epic 12 có hai cách đều hợp chữ: tự chép phần tiếp nhận, hoặc gọi thẳng `receiveGroup`.
- **Hệ quả:** tự chép thì dễ thiếu phiên bản bộ quy tắc, sự kiện tiếp nhận và thông báo "Nhóm mới". Gọi thẳng thì `lockGroups` và `settleGroup` chạy hai lần, và Người gửi nhận hai dòng thông báo cho một lệnh, trái AD-10 quy tắc 1.
- **Sửa:** thêm vào AD-7: lệnh lifecycle không gọi lệnh lifecycle khác; phần tiếp nhận là một bước nội bộ có tên, do người sở hữu `core/lifecycle` viết, cả ba lệnh cùng gọi. Từ chối `ownerOfficer` trong đầu vào khi Nhóm không ở `SUBMITTED`.
- **Trạng thái:** đã xác nhận. Việc người sở hữu `core/lifecycle` duyệt pull request giảm rủi ro, nhưng không thay cho quy tắc.
- **Xử lý đề xuất:** sửa ngay.

### 5. Thông báo gắn theo người nhận, còn phạm vi đọc đổi theo `transferOwner`

- **Ở đâu:** AD-10 quy tắc 2, 3 và 7 (dòng 184, 185, 189); AD-2 quy tắc 5 và 8 (dòng 94, 97).
- **Lỗ:** AD-10 được viết khi phạm vi của `/officer` cố định. Từ 13/11, phạm vi đổi khi Admin chuyển quyền phụ trách. Spine không nói danh sách thông báo có ghép phạm vi không, và `transferOwner` có chèn thông báo cho chủ mới không.
- **Hệ quả:** nếu ghép phạm vi, thông báo "cần xử lý" của chủ cũ biến mất và chủ mới không có dòng nào, nên không ai thấy. Nếu không ghép, chủ cũ tiếp tục đọc nội dung và URL ảnh của Nhóm đã ngoài phạm vi.
- **Sửa (đề xuất của reviewer):** thông báo "cần xử lý" là truy vấn suy ra theo `ownerOfficer` hiện tại, giống Cảnh báo đỏ. Dòng trỏ tới đối tượng ngoài phạm vi chỉ hiện tiêu đề cố định. `transferOwner` chèn một dòng cho chủ cũ và một dòng cho chủ mới (FR-18).
- **Trạng thái:** đã xác nhận phần hai cách dựng lệch nhau. Mức rò dữ liệu ở cách dựng thứ hai có độ tin cậy trung bình.
- **Xử lý đề xuất:** cần nhóm quyết giữa hai hướng.

### 6. `status: final` không còn đúng; mục Rủi ro còn ghi "spike chưa làm"

- **Ở đâu:** frontmatter dòng 8; dòng 27, 29, 31; dòng 749; AD-6 quy tắc 5 (dòng 140).
- **Spine viết:** "Spike Zalo một ngày ở chot mục 4 chưa làm." Ba lô sửa 13/11 và 16/11 tự ghi "chưa qua vòng kiểm lại độc lập".
- **Thực tế:** `KET-QUA.md` có S0, S1, S2 (tài khoản Developer), S3, S4, S5, S10 đạt ngày 22/11/2026.
- **Sửa:** viết lại mục "Rủi ro và điểm cần kiểm" theo bảng S0 đến S10 bên dưới; gỡ AD-6 quy tắc 5; gỡ thẻ `[ASSUMPTION]` ở AD-22 quy tắc 2 và sửa thẻ ở AD-14 quy tắc 9; thêm chot mục 8, 9 vào `binds`; đổi `status` cho tới khi các mục cao được xử lý.
- **Trạng thái:** đã xác nhận.
- **Xử lý đề xuất:** sửa ngay.

### 7. Đường số điện thoại và vị trí cho Người dân thật chưa kiểm được

- **Ở đâu:** AD-6 quy tắc 4 (dòng 139); dòng S2 (dòng 755); dòng `pilot` (dòng 537).
- **Thực tế:** S2 chỉ đạt với tài khoản Developer. Zalo chỉ xét quyền `getPhoneNumber` và `getLocation` cùng một phiên bản gửi xét duyệt, và Mini App đang "Chưa được xác thực" chủ sở hữu nên chưa gửi được (`KET-QUA.md` dòng 67).
- **Lỗ trong spine:** AD-6 quy tắc 4 nói số tự nhập được lưu với `phoneVerified = false`, nhưng không nói `POST /resident/phone` nhận số tự nhập khi nào. Nếu luôn nhận, client nào cũng đăng ký được bằng một số bất kỳ.
- **Sửa:** tách dòng S2 thành "chạy thử" và "xét duyệt"; ghi rõ đường số tự nhập do một giá trị cấu hình triển khai bật, mặc định tắt; thêm điều kiện xét duyệt quyền vào dòng Deferred về `pilot`.
- **Trạng thái:** đã xác nhận. Không chặn môi trường `demo`.
- **Xử lý đề xuất:** cần nhóm quyết, vì chạm FR-1 của PRD.

### 8. S6, S7, S8 chưa chạy trên điện thoại

- **Ở đâu:** AD-21 quy tắc 1 và 2, AD-1 quy tắc 4, AD-19, AD-5 quy tắc 5, AD-24; dòng pnpm trong Stack (dòng 469).
- **Thực tế:** cả ba ghi "Chưa chạy" (`KET-QUA.md` dòng 100 đến 102). Spike S7 chạy pnpm 10.32.1, còn Stack ghim pnpm 12. Chưa thử Mini App phụ thuộc một gói `workspace:*`, tức điều AD-1 quy tắc 4 thật sự cần.
- **Hệ quả:** phần vỏ Mini App chưa đủ đầu vào. Backend không bị chặn.
- **Sửa:** không phải sửa spine mà là chạy nốt spike; mở rộng tiêu chí S7 thêm gói `workspace:*` và pnpm 12. Giữ ba dòng ở trạng thái mở, ghi ngày.
- **Trạng thái:** đã xác nhận. Mức cao với Mini App, mức thấp với backend.
- **Xử lý đề xuất:** việc ngoài spine.

### 9. AD-10 chốt cơ chế token FCM đã bị đánh dấu lỗi thời

- **Ở đâu:** AD-10 quy tắc 6 (dòng 188), A3 (dòng 402), Stack dòng 462 và 485.
- **Reviewer báo:** `Message.Builder.setToken` mang `@Deprecated` từ firebase-admin 9.10.0; `getToken()` của `firebase_messaging` mang `@Deprecated` từ 17.0.0; Firebase chuyển sang Firebase Installation ID (FID). Hai kiểu đang chạy song song, chưa có ngày gỡ.
- **Hệ quả:** code theo spine vẫn chạy hôm nay, nhưng bảng `device_token`, code gửi và phần vỏ mobile dựng trên API lỗi thời từ đầu.
- **Sửa:** chốt một trong hai và ghi vào AD-10: dùng FID, hoặc giữ token có chủ ý và đưa việc chuyển sang FID vào Deferred.
- **Trạng thái:** theo nguồn reviewer trích (tài liệu REST v1 của FCM, tài liệu Admin SDK, mã nguồn hai thư viện). Chưa được tra lại độc lập.
- **Xử lý đề xuất:** cần nhóm quyết trước khi viết phần thông báo đẩy.

## Hạ mức sau khi xét lại

**AD-6 không có quy tắc về `appsecret_proof`** (reviewer xếp cao; hạ xuống trung bình). Sự kiện đúng: AD-6 không nhắc `appsecret_proof`, và S4 cho thấy Graph nhận cả ba biến thể. Lý do hạ: chỉ một nơi gọi Zalo Graph (`integrations/zalo`), nên không có hai đơn vị để lệch nhau; sửa là thêm một câu vào AD-6 quy tắc 1 ("luôn gửi proof, không dựa vào việc Graph đang bỏ qua"). Công thức proof chưa được Graph kiểm lần nào; nên chạy lại S4 với biến thể `bad-proof`.

## Phát hiện mức trung bình chạm tới backend

Chưa được đối chiếu lại; chi tiết, trích dẫn và cách sửa nằm trong file của từng lens.

| Phát hiện | Ở đâu | File |
| --- | --- | --- |
| Xuất CSV: AD-3 quy tắc 3 đọc theo chữ là "mọi vai trò trừ Lãnh đạo"; FR-38 ghi "Chỉ Admin xuất được" (đã xác nhận) | AD-3, AD-4 | rubric F3, đối chiếu F-09 |
| `ownerOfficer` không có bất biến (ví dụ tài khoản bị khóa, không phải `WARD_OFFICER`) | AD-4, AD-8 | phản biện 6 |
| Mã lỗi khi sai người thao tác chưa chốt (403 hay 404) | AD-7, Conventions | rubric F6 |
| Phạm vi dòng chỉ được test theo id; danh sách, số liệu, bản đồ chưa có gì kiểm | AD-2 quy tắc 5 | rubric F4 |
| AD-11 quy tắc 7 còn ghi `/officer` sau lô phân quyền; giá trị suy ra lúc đọc không có nơi định nghĩa duy nhất | AD-11 | rubric F5, phản biện 8 |
| Geocode: ai gọi, lúc nào, trong hay ngoài giao dịch, có thử lại không | AD-21, AD-25 | rubric F13, phản biện 7 |
| Đầu vào phân luồng được dựng ở sáu lệnh; Nhóm có hai Lĩnh vực | AD-18 | phản biện 10 |
| Tài khoản đóng vai của `demo` không có gì chặn khỏi `pilot` | AD-16, AD-26 | rubric F10, phản biện 9 |
| Phiên bản OpenAPI của hợp đồng chưa chốt (springdoc mặc định 3.1); `enumUnknownDefaultCase` của `dart-dio` mặc định `false`, trái AD-1 quy tắc 6 | AD-1 | web F5 |
| Spring Boot 4.2.0 đã phát hành và là mặc định của Initializr, kèm Gradle; R1 còn ghi "đang ở bản RC" | Stack, R1 | web F2 |
| springdoc 3.2.1 chạy Jackson 3, gỡ điểm đầu của R1; chưa ai chạy thử trên Boot 4.1 | Stack, R1 | web F3 |
| PostgreSQL 18.7 là bản vá bảo mật; spine ghi 18.6 | Stack | web F4 |
| CORS: origin thật là `https://h5.zdn.vn` (chỉ quan sát trên iOS); preflight phải cho `Authorization`; spine chưa có danh sách header | AD-22 | đối chiếu F-06 |
| Đổi token qua `/v2.0/me/info` cần access token và `code`; token dùng một lần | AD-6 quy tắc 3 | đối chiếu F-14 |
| Ảnh album có thể là PNG và vượt 2 MB | AD-14 | đối chiếu F-07 |
| Quy ước "một nhánh chính" không khớp mô hình `main` và `develop` trong README; nền tảng CI chưa có tên | Conventions | rubric F9 |
| Khóa ký APK và file cấu hình Firebase không có trong danh sách secret | AD-26 | rubric F11 |
| AI Module lấy trọng số ở đâu, có được ra Internet không | AD-11, AD-22 | rubric F12 |
| Phát hành và quay lui chưa được chốt, hoãn hay hỏi | AD-26 | rubric F14 |

## Spike S0 đến S10

| Điểm | Trạng thái ngày 22/11 | Việc với spine |
| --- | --- | --- |
| S0 đăng nhập Zalo | Đạt (một máy iPhone 13) | Gỡ AD-6 quy tắc 5; thêm điều kiện "Zalo App đã kích hoạt" |
| S1 tải ảnh bằng `fetch` | Đạt | AD-14 quy tắc 1 được xác nhận; `/uploads` không cần vé tải lên |
| S2 số điện thoại, vị trí | Đạt với tài khoản Developer; xét duyệt quyền chưa chạy | Xem phát hiện 7 |
| S3 gọi backend trên máy dev | Đạt qua ngrok; IP LAN chưa thử | Sửa dòng `local` |
| S4 `appsecret_proof` | Graph không bắt buộc; công thức chưa kiểm được | Thêm quy tắc vào AD-6 |
| S5 origin của webview | `https://h5.zdn.vn`, chỉ iOS | Gỡ thẻ `[ASSUMPTION]` ở AD-22 quy tắc 2 |
| S6 bản đồ trong webview | Chưa chạy | AD-21 phần Mini App còn là giả định |
| S7 workspace pnpm | Chưa chạy trên điện thoại; pnpm 10, chưa thử `workspace:*` | AD-1 quy tắc 4 phần Mini App còn là giả định |
| S8 bản nháp | Chưa chạy | AD-19, AD-5 quy tắc 5 còn là giả định |
| S9 `id` Zalo có đổi không | Không kiểm được bằng spike | Khớp spine |
| S10 EXIF | Đạt với ảnh album có vị trí; ảnh chụp trong `chooseImage` không có GPS | Sửa thẻ `[ASSUMPTION]` ở AD-14 quy tắc 9 |

Mọi điểm "đạt" đến từ một máy iPhone; chưa có quan sát trên Android.

## Stack

Reviewer kiểm 45 mục trên nguồn gốc: 27 xác nhận, 14 có bản mới hơn hoặc lỗi thời, 1 sai, 3 không kiểm được.

- **Sai:** dòng 455 ghi Flyway bản cộng đồng với PostgreSQL 18 là "tương thích, kiểm thử hạn chế"; ma trận của Redgate đặt PostgreSQL 12 đến 18 ở mức được hỗ trợ.
- **Không kiểm được:** Firebase Admin SDK trên Java 25; giấy phép trọng số CLIP; Thumbnailator có bỏ metadata ngoài EXIF không.
- **Đã xác nhận theo mã nguồn:** giao dịch chỉ-đọc thành `BEGIN READ ONLY`; `PESSIMISTIC_WRITE` phát `FOR NO KEY UPDATE`; `MANDATORY` báo lỗi khi không có giao dịch. Ba điều này dựa vào cấu hình mặc định, nên AD-27 nên ghi "không đổi".
- **Không được kiểm trong lượt này:** Caddy, Docker Compose, Zalo Graph, Geocoding, Python.

## Điều đứng vững

Lens phản biện không phá được các điểm sau:

- Khóa và deadlock: `lockGroups` theo id tăng dần, bản ghi idempotency chèn trước khi khóa, tác vụ nền đi qua cùng lệnh.
- Lãnh đạo chỉ đọc: guard chỉ cho GET và HEAD, GET chạy trong giao dịch chỉ-đọc.
- Kết quả AI về muộn không đè Mức cuối và quyết định gom (AD-12 quy tắc 5).
- Phản ánh bị từ chối: ẩn theo trường và `revealHidden` khớp FR-17, FR-41.
- Phạm vi AI theo Lĩnh vực chỉ có một nơi giữ.

Rubric: 58 FR và 11 NFR đều có dòng trong bảng Capability; các AD mạnh nhất là AD-7, AD-8, AD-9, AD-12, AD-13, AD-19, AD-25, AD-27.

## Chấm theo checklist

| # | Mục | Kết quả |
| --- | --- | --- |
| 1 | Chốt đủ điểm lệch thật cho tầng epic và story | Đạt một phần |
| 2 | Rule của từng AD kiểm được và chặn đúng điều ghi ở Prevents | Đạt một phần |
| 3 | Không mục Deferred nào để hai đơn vị lệch nhau | Đạt một phần |
| 4 | Công nghệ nêu tên có bằng chứng kiểm và ngày kiểm | Đạt |
| 5 | Xác nhận codebase đang có, không nói ngược | Đạt một phần |
| 6 | Phủ hết năng lực của spec | Đạt |
| 7 | Mỗi chiều thuộc tầng này đã chốt, hoãn, hoặc thành câu hỏi mở | Đạt một phần |
| Thêm | Kích cỡ đúng với việc của nó (778 dòng, 161 quy tắc) | Đạt một phần |
| Thêm | Mâu thuẫn nội bộ và câu đã cũ | Không đạt (5 chỗ) |

## Việc nên làm, theo thứ tự

1. Chạy một lượt Update trên spine cho các chỗ sửa đã rõ: phát hiện 1, 2, 3, 4, 6 và phần `appsecret_proof`.
2. Nhóm quyết ba điểm: thông báo khi chuyển quyền phụ trách (5), đường số điện thoại tự nhập (7), FID hay token FCM (9).
3. Chạy nốt S6, S7, S8 trên điện thoại; thêm một gói `workspace:*` và pnpm 12 vào tiêu chí S7.
4. Khi dựng khung `apps/api`: chọn tường minh Spring Boot 4.1.x, Maven, Java 25 (mặc định của Initializr nay là Boot 4.2 và Gradle); PostgreSQL từ 18.7; chốt phiên bản OpenAPI của hợp đồng; thử springdoc 3.2.1.
5. Đổi `status` của spine cho tới khi bước 1 và 2 xong.

## File

- `review-2026-11-22-rubric.md`
- `review-2026-11-22-adversarial.md`
- `review-2026-11-22-reconcile-spike-and-decisions.md`
- `review-2026-11-22-web-verification.md`
- `validation-report-2026-11-22.md` và `validation-report-2026-11-22.html` (báo cáo này)
