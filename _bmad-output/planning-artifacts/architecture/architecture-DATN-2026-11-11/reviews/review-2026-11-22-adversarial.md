# Review phản biện: ARCHITECTURE-SPINE (WRMS), bản cập nhật 16/11/2026

- **Ngày:** 22/11/2026
- **Người review:** reviewer độc lập, chỉ đọc; không sửa file nào ngoài file này.
- **Đối tượng:** `../ARCHITECTURE-SPINE.md` (778 dòng, đọc hết). Số dòng trong ngoặc là số dòng của file đó. `prd.md:N` là dòng của `prds/prd-DATN-2026-10-23/prd.md`.
- **Lăng kính:** dựng hai đơn vị ở tầng dưới, mỗi đơn vị tuân đúng từng chữ của mọi AD, mà vẫn không ghép được với nhau: lệch hình dạng dữ liệu dùng chung, hai chủ của một thực thể, hai đường đổi trạng thái.
- **Trọng tâm:** ba đợt sửa chưa được kiểm lại độc lập: 13/11 (sáu điểm theo đơn), 13/11 (phân quyền), 16/11 (khớp PRD).
- **Đã đối chiếu:** PRD §4, §4.1, FR-1 đến FR-22, FR-29 đến FR-45, FR-50 đến FR-63; `.memlog.md` dòng 83 đến 85; tiêu đề phát hiện của các review 11/11 trong thư mục này, để không báo lại lỗ đã đóng.
- **Chưa đối chiếu:** `chot-2026-10-29.md` mục 9, 10 (chỉ đọc tiêu đề); `de-xuat-phan-luong`; addendum. Chưa có code nên mọi kịch bản dưới đây là suy từ chữ của tài liệu.

## Kết luận

Phần lõi được review ngày 11/11 (khóa Nhóm, `settleGroup`, outbox, idempotency, GET chỉ-đọc) vẫn đứng vững. Lỗ nằm ở chỗ ba đợt sửa đặt khái niệm `ownerOfficer` và vai trò duyệt của Admin lên các quy tắc viết khi mọi Cán bộ phường còn thấy mọi Nhóm: quyền ghi theo chủ Nhóm chỉ phủ lệnh đổi trạng thái, "tiếp nhận" có hai đường cài, và thông báo gắn theo người nhận trong khi phạm vi đọc nay đổi theo `transferOwner`. Không lỗ nào chặn việc dựng khung, nhưng ba lỗ mức cao cần đóng trước khi epic 4, 5, 9, 12 viết lệnh.

**Số lượng:** 0 nghiêm trọng, 3 cao, 7 trung bình, 2 thấp (12 lỗ).

| # | Lỗ | Mức | Tin cậy | Đợt sửa | AD |
| --- | --- | --- | --- | --- | --- |
| 1 | Ghi bảng của module không ai kiểm chủ Nhóm: `assertGroupState` chỉ nói về trạng thái | Cao | Cao | 13/11 phân quyền | AD-25.3, AD-4.3, AD-7.3, AD-2.5 |
| 2 | "Tiếp nhận trước trong cùng lệnh" không có bước dùng chung, nên có hai đường tiếp nhận | Cao | Cao | 16/11 | AD-4.2, AD-7.3, AD-7.4, AD-18.4, AD-10.1 |
| 3 | Thông báo gắn theo người nhận, phạm vi đọc đổi theo `transferOwner` | Cao | Cao | 13/11 phân quyền, 16/11 | AD-10.2, AD-10.3, AD-10.7, AD-2.5, AD-2.8, AD-13.4 |
| 4 | `GET /officer/hazard-groups` trả 403 cho Cán bộ phường, trái FR-13; Lãnh đạo không có route chi tiết của Hàng chờ | Trung bình | Cao | 16/11 | AD-2.3, AD-2.8, AD-10.8 |
| 5 | Lệnh dùng chung giữa Admin và Cán bộ phường: thiếu ma trận lệnh, vai trò, trạng thái, tiền tố, module | Trung bình | Trung bình | 13/11 phân quyền, 16/11 | AD-4.1, AD-4.2, AD-4.3, Conventions "Route", AD-15.3 |
| 6 | `ownerOfficer` không có bất biến nào: tách khỏi Nhóm đã chuyển, chuyển quyền trên Nhóm `SUBMITTED`, đổi vai trò | Trung bình | Trung bình | 13/11 phân quyền, 16/11 | AD-15.2, AD-2.8, AD-4.2, AD-4.4, AD-8.1, sơ đồ thực thể |
| 7 | Geocode: không rõ ai gọi, gọi lúc nào, trong hay ngoài giao dịch; FR-7 cần địa chỉ trước khi gửi | Trung bình | Trung bình | 13/11 sáu điểm | AD-21.3, AD-21.4, AD-25.4, AD-24.2, AD-14.9 |
| 8 | AD-11.7 còn ghi gợi ý sửa Loại phản ánh do schema `/officer` suy ra, trong khi người dùng chính nay là Admin | Trung bình | Cao | 13/11 phân quyền | AD-11.7, AD-4.2 |
| 9 | Tài khoản đóng vai của `demo` đóng gói cùng backend, không có công tắc môi trường | Trung bình | Trung bình | 13/11 phân quyền | AD-16.4, AD-16.6, AD-26.2 |
| 10 | Đầu vào phân luồng được dựng ở sáu lệnh của bốn chủ epic; Nhóm có hai Lĩnh vực | Trung bình | Trung bình | Chữ cũ, nặng thêm sau 13/11 | AD-18.1, AD-18.3, AD-7.4 |
| 11 | Danh sách "ẩn" hẹp hơn danh sách "xóa" | Thấp | Trung bình | Chữ cũ | AD-15.1, AD-15.2, AD-15.5 |
| 12 | Client Dart: cách xử lý enum lạ chưa chốt | Thấp | Trung bình | 13/11 sáu điểm | AD-1.4, AD-1.6 |

---

## Mức cao

### 1. Ghi bảng của module không ai kiểm chủ Nhóm

- **Mức:** cao. **Tin cậy:** cao.
- **Hai đơn vị:** `modules/casework` của epic 5 (ghi `field_check`, `supplement_request`) và người viết `assertGroupState` trong `core/lifecycle`.
- **Chữ mỗi bên tuân theo:**
  - AD-25.3 (364): "Use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhóm (ghi Xác minh hiện trường, gửi và trả lời Yêu cầu bổ sung, đánh giá) gọi `assertGroupState` của lifecycle trước."
  - AD-4.3 (117): "`WARD_OFFICER` chỉ gọi được lệnh trên Nhóm mà mình là `ownerOfficer` ... Lifecycle kiểm cả hai điều này sau khi khóa Nhóm".
  - AD-7.3 (149): lệnh "kiểm người thao tác theo cột "Ai" ở §4.1 ... Guard theo tiền tố chỉ kiểm vai trò."
  - AD-2.5 (94): phạm vi dòng chỉ áp cho "Truy vấn đọc".
- **Mỗi bên dựng gì:**
  - Casework viết `POST /officer/groups/:id/field-checks`: gọi `assertGroupState`, rồi chèn dòng. Họ tin AD-4.3: lifecycle đã kiểm chủ Nhóm.
  - Người viết lifecycle cài `assertGroupState(groupId, các trạng thái cho phép)`. Tên hàm và AD-25.3 chỉ nói trạng thái. Bảng §4.1 không có dòng nào cho xác minh hiện trường, yêu cầu bổ sung hay đánh giá, vì đó không phải chuyển trạng thái, nên cột "Ai" không có gì để kiểm.
- **Kết quả lúc chạy:** Cán bộ phường B ghi Xác minh hiện trường, hoặc gửi Yêu cầu bổ sung tới Người gửi, trên Nhóm của Cán bộ phường A. Guard cho qua vì đúng vai trò; phạm vi không áp cho lệnh ghi; lifecycle chỉ kiểm trạng thái. Không cần đoán UUID: sau `transferOwner`, chủ cũ vẫn giữ id Nhóm và tiếp tục ghi được. Trước 13/11 chỗ này không là lỗ, vì mọi Cán bộ phường đều được thao tác trên mọi Nhóm. Phía Người dân cũng vậy: "trả lời Yêu cầu bổ sung" và "đánh giá" cần kiểm "Phản ánh này của tôi", và AD không nói `assertGroupState` hay module làm việc đó.
- **Cách đóng (siết AD-25.3 và AD-7.3):**
  - `assertGroupState` có dạng `(actor, groupId hoặc reportId, các trạng thái cho phép)`, là một lệnh theo đúng AD-7.3.
  - Sau khi khóa, nó kiểm: `WARD_OFFICER` phải là `ownerOfficer`; `RESIDENT` phải là Người gửi của `reportId`; `TASK_ASSIGNEE` phải là Người nhận hoặc thành viên của Nhiệm vụ.
  - Mỗi use case dùng nó có một test từ chối với người không phải chủ.
  - Chốt mã lỗi cho "không phải chủ" ở lệnh ghi: 404, cùng mã với đường đọc ngoài phạm vi, để không lộ việc Nhóm có tồn tại.

### 2. "Tiếp nhận trước trong cùng lệnh" có hai đường cài

- **Mức:** cao. **Tin cậy:** cao.
- **Hai đơn vị:** người viết `receiveGroup` (epic 4) và người viết `confirmHazard`, `raiseHazard` (epic 12); người chịu hậu quả là `modules/insights` (epic 10).
- **Chữ mỗi bên tuân theo:**
  - AD-4.2 (116): "lệnh tiếp nhận Nhóm trước trong cùng lệnh (cùng tác dụng với `receiveGroup`) rồi mới xác nhận Cờ (FR-52)".
  - Structural Seed (632): "Chủ từng epic viết lệnh của epic mình trong `core/lifecycle`".
  - AD-7.3 (149): lệnh kiểm "các điều kiện tiên quyết ghi ở phần Consequences của những FR nó hiện thực".
  - AD-7.4 (150): bước dùng chung duy nhất được đặt tên là `settleGroup`.
  - AD-18.4 (291): "Nhóm ghi lại phiên bản bộ quy tắc tại lúc tiếp nhận. Mọi lần tính lại sau đó dùng phiên bản ấy".
- **Mỗi bên dựng gì:**
  - Epic 4 viết `receiveGroup` đủ theo FR-16: kiểm Cán bộ phường không bị khóa (`prd.md:531`), chặn khi mọi ảnh bị loại (`prd.md:524`), ghi `ownerOfficer`, ghi phiên bản bộ quy tắc, ghi sự kiện tiếp nhận, báo "Nhóm mới" cho Cán bộ phụ trách (`prd.md:533`).
  - Epic 12 chỉ đọc FR-51 đến FR-53. Với "cùng tác dụng", họ có hai cách hợp lệ:
    - (a) Tự chép: đặt `RECEIVED` và `ownerOfficer`, rồi xác nhận Cờ.
    - (b) Gọi thẳng `receiveGroup` từ trong `confirmHazard`.
- **Kết quả lúc chạy:**
  - Với (a): Nhóm vào `IN_PROGRESS` mà không có phiên bản bộ quy tắc. Chính lệnh này làm "đổi trạng thái Cờ", nên theo AD-18.3 (290) phân luồng được tính lại ngay với phiên bản rỗng. Không có sự kiện tiếp nhận, nên số "thời gian xử lý tính từ lúc Nhóm sang Received" (`prd.md:829`; AD-9.6 dòng 176 buộc tính từ lịch sử) bỏ sót mọi Nhóm nguy hại. Cán bộ phụ trách không nhận thông báo "Nhóm mới". Điều kiện chặn của FR-15 bị vượt.
  - Với (b): `lockGroups` và `settleGroup` chạy hai lần. AD-10.1 (183) khử trùng theo "mỗi lần chạy lệnh", nên Người gửi nhận hai dòng "trạng thái phản ánh đổi" (`RECEIVED` rồi `IN_PROGRESS`), ngược với chính câu sau của quy tắc đó.
  - Ngoài ra, AD-4.2 không nói `ownerOfficer` phải vắng khi Nhóm không còn ở `SUBMITTED`. Nếu route của `/officer` dùng chung DTO, Cán bộ phụ trách gửi kèm `ownerOfficer` của người khác và hành vi không xác định, trong khi FR-18 ghi "Cán bộ phường không tự chuyển" (`prd.md:554`).
- **Cách đóng (thêm một quy tắc vào AD-7, sửa AD-4.2):**
  - Lệnh lifecycle không gọi lệnh lifecycle khác.
  - Phần dùng chung là bước nội bộ có tên, do người sở hữu `core/lifecycle` viết, liệt kê cạnh `lockGroups` và `settleGroup` trong bảng lệnh.
  - Thêm bước `receiveStep(group, ownerOfficer, actor)`: kiểm Cán bộ phường còn hoạt động, các điều kiện của FR-15 và FR-16, đặt `RECEIVED` và `ownerOfficer`, ghi phiên bản bộ quy tắc, ghi sự kiện tiếp nhận, chèn thông báo cho Cán bộ phụ trách. `receiveGroup`, `confirmHazard` và `raiseHazard` đều gọi bước này.
  - `ownerOfficer` trong đầu vào bị từ chối khi Nhóm không ở `SUBMITTED`.

### 3. Thông báo gắn theo người nhận, phạm vi đọc đổi theo `transferOwner`

- **Mức:** cao. **Tin cậy:** cao về việc hai bên lệch nhau; trung bình về mức rò dữ liệu.
- **Hai đơn vị:** danh sách thông báo của `/officer` (`modules/tracking`, epic 9) và lệnh `transferOwner` (epic 4) cùng tác vụ báo quá hạn (epic 11).
- **Chữ mỗi bên tuân theo:**
  - AD-10.2 (184): "Câu chữ và URL ảnh được dựng lúc đọc, bởi endpoint của từng tiền tố."
  - AD-10.3 (185): "Danh sách thông báo và số chưa đọc ở cả ba client đọc bảng này."
  - AD-10.7 (189): thông báo "cần xử lý" "hiển thị theo trạng thái của đối tượng, không theo cờ đã đọc".
  - AD-2.5 (94): "không có hàm đọc nào chạy không phạm vi."
  - AD-2.8 (97): "`WARD_OFFICER` chỉ thấy Nhóm mà mình là Cán bộ phụ trách".
  - AD-13.4 (224): báo quá hạn "một lần cho mỗi Hạn chót".
- **Kịch bản:** Nhiệm vụ T bị từ chối, một dòng thông báo được chèn cho Cán bộ phường A. Admin gọi `transferOwner` chuyển Nhóm sang B.
  - Cách dựng 1, theo đúng AD-2.5: danh sách ghép phạm vi `/officer`. Dòng của A biến mất, nhưng số chưa đọc đếm thẳng trên bảng vẫn là 1. B không có dòng nào, vì dòng được tạo cho người nhận lúc sự kiện xảy ra. Dấu "đã báo quá hạn" đã đặt, nên tác vụ không báo lại. Thông báo "cần xử lý" của FR-34 (`prd.md:755`, "hiển thị cho đến khi được xử lý") không còn ai thấy.
  - Cách dựng 2, theo AD-10.2 và AD-10.3: danh sách lọc theo người nhận, không ghép phạm vi. A tiếp tục thấy câu chữ và URL ảnh dựng mới mỗi lần đọc của một Nhóm đã ngoài phạm vi. Nhãn "cần xử lý" treo mãi, vì A không còn quyền xử lý.
  - FR-18 (`prd.md:554`) đòi "Cán bộ phụ trách cũ và mới nhận thông báo" khi chuyển. Thông báo của người cũ luôn trỏ tới một Nhóm ngoài phạm vi, nên với cách dựng 1 nó không bao giờ hiện được.
- **Vì sao là lỗ mới:** AD-10 viết khi phạm vi `/officer` là cố định. AD-2.8 (13/11) làm phạm vi đổi theo thời gian; AD-10.7 (16/11) thêm thông báo web cho Cán bộ phường mà không nói gì về việc chuyển quyền.
- **Cách đóng (siết AD-10):**
  - Thông báo "cần xử lý" của Cán bộ phường không là dòng trong `notification`. Nó là truy vấn suy ra theo `ownerOfficer` hiện tại, giống Cảnh báo đỏ ở AD-10.8, nên tự theo Nhóm khi chuyển quyền.
  - Danh sách thông báo lọc theo người nhận. Khi đối tượng đã ngoài phạm vi hiện tại của người đọc, dòng chỉ hiện tiêu đề cố định theo loại, không có nội dung, URL ảnh hay liên kết.
  - Số chưa đọc dùng đúng truy vấn của danh sách.
  - `transferOwner` chèn một dòng cho chủ cũ và một dòng cho chủ mới.

---

## Mức trung bình

### 4. `GET /officer/hazard-groups` trả 403 cho Cán bộ phường; Lãnh đạo thiếu route chi tiết

- **Mức:** trung bình. **Tin cậy:** cao.
- **Hai đơn vị:** `modules/intake` (dựng hai route theo AD-2.8) và phần web cùng `modules/hazard` của epic 12 (cần danh sách Nhóm nguy hại và Cảnh báo đỏ cho Cán bộ phường).
- **Chữ:**
  - AD-2.8 (97): "Guard toàn cục chỉ cho `WARD_LEADER` gọi hai route này; `WARD_OFFICER` nhận 403."
  - PRD FR-13 (`prd.md:501`): "Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách."
  - AD-2.3 (92): "Một guard toàn cục ánh xạ tiền tố sang vai trò".
  - AD-10.8 (190): Cán bộ phường hỏi định kỳ danh sách Cờ `PENDING`, nhưng không nêu route và không nêu module.
- **Không ghép được ở đâu:**
  - Intake dựng `/officer/hazard-groups` chỉ cho Lãnh đạo. Web của Cán bộ phường gọi route đó và nhận 403. Epic 12 buộc phải dựng route thứ hai ở module khác, với DTO và thứ tự sắp riêng, cho cùng một màn hình. Hai module không được import nhau (69), nên quy tắc "Cờ Chờ xác nhận đứng trước" bị cài hai lần.
  - Câu đầu của chính AD-2.8 đã cho `/officer` phạm vi theo vai trò, nên một route là đủ; 403 ở đây là thừa.
  - Guard không còn là ánh xạ tiền tố sang vai trò như AD-2.3 mô tả: nay có ngoại lệ theo từng route, mà không nói bảng ngoại lệ nằm ở đâu và ai được thêm.
  - FR-61 (`prd.md:790`) ghi Lãnh đạo "thấy cùng nội dung như Admin" ở Hàng chờ và ở chi tiết Nhóm và Phản ánh. AD-2.8 chỉ thêm hai route danh sách. Chi tiết của một Nhóm `SUBMITTED` (Đề xuất gom, Ảnh bị gắn cờ, các Nhóm lân cận) chỉ có trong DTO `/admin` của intake. `/officer/groups/:id` của casework dựng cho Nhóm đã chuyển, nên Lãnh đạo bấm vào một dòng Hàng chờ sẽ thiếu các phần đó.
- **Cách đóng (sửa AD-2.8, AD-2.3, AD-10.8):**
  - `/officer/hazard-groups` mở cho cả hai vai trò; phạm vi tự lọc. Chỉ `/officer/queue` và `/officer/queue/:groupId` là riêng cho Lãnh đạo.
  - Nêu đúng một module phục vụ danh sách Nhóm nguy hại và danh sách Cờ `PENDING` cho cả `/admin` lẫn `/officer`.
  - Guard có một bảng ngoại lệ theo route, đặt trong một file, và test liệt kê route kiểm bảng đó.

### 5. Lệnh dùng chung giữa Admin và Cán bộ phường thiếu ma trận

- **Mức:** trung bình. **Tin cậy:** trung bình.
- **Hai đơn vị:** `modules/intake` (epic 4) và `modules/hazard` (epic 12); với `changeCategory` là intake và `modules/casework` (epic 5).
- **Chữ:**
  - Conventions "Route" (417): "một route cho một lệnh lifecycle".
  - AD-4.1 (115): "Vai trò `ADMIN` chỉ dùng `/admin`, `/auth`, `/me`, `/config`"; `/admin` có nhóm route "duyệt (Hàng chờ và các lệnh ở quy tắc 2)".
  - AD-4.2 (116): cụm "khi Nhóm ở `SUBMITTED`" chỉ đứng sau bốn lệnh `raiseHazard`, `confirmHazard`, `removeHazard`, `closeOutOfJurisdiction`.
  - AD-4.3 (117): danh sách cấm của Cán bộ phường là "gom, tách, gộp, tiếp nhận, từ chối, chuyển quyền phụ trách, mở lại dữ liệu ẩn".
  - Bảng năng lực: dòng 675 (epic 4 ở `modules/intake`) và dòng 683 (epic 12 ở `modules/hazard`) cùng chịu AD-4. Dòng 682 (FR-41) chỉ có `jobs` và `core/lifecycle`.
- **Không ghép được ở đâu:**
  - Bốn lệnh trên được gọi từ `/admin` và từ `/officer`; `raiseHazard` còn được gọi từ `/assignee`. Mỗi lệnh cần hai hoặc ba route, trái chữ của dòng 417. Không AD nào nói module nào dựng bản `/admin`. Epic 12 đọc FR-52 và dựng cả hai bản trong `modules/hazard`; epic 4 đọc AD-4.1 và dựng bản `/admin` trong `IntakeAdminController` (tên ví dụ ở dòng 412). Kết quả là hai route cho một lệnh dưới cùng tiền tố, với hai DTO khác tên; test "mọi route thuộc một tiền tố" vẫn qua. Hoặc mỗi bên chờ bên kia và không ai dựng.
  - `changeCategory`, `setRepresentative`, `decideFlaggedImage` không có cụm trạng thái trong AD-4.2, nên theo chữ Admin gọi được cả trên Nhóm đã chuyển. `changeCategory` không nằm trong danh sách cấm của AD-4.3, nên Cán bộ phụ trách cũng gọi được; FR-58 xác nhận ý này. Hai vai trò cùng sửa một Nhóm đã chuyển, đúng điều mà dòng Prevents của AD-4 (113) nói là ngăn. Quy tắc chung của PRD (`prd.md:261`) chỉ cho Admin hai ngoại lệ sau khi chuyển: gom, tách, gộp và chuyển quyền.
  - `decideFlaggedImage` không bị cấm với Cán bộ phường theo AD-4.3, trong khi PRD ghi "Chỉ Admin quyết định ảnh đó có bị loại không" (`prd.md:206`).
  - `revealHidden` (AD-15.3, dòng 251) cần một route `POST` dưới `/admin`, nhưng FR-41 thuộc epic 11 và epic này không có module nào chứa controller.
- **Cách đóng:**
  - Thay phần văn xuôi của AD-4.2 và AD-4.3 bằng một bảng trong Structural Seed, mỗi lệnh một dòng: vai trò được gọi, trạng thái Nhóm cho từng vai trò, tiền tố của route, module chứa controller.
  - Sửa dòng 417 thành "một route cho mỗi cặp lệnh và tiền tố".
  - Gán route `revealHidden` cho `modules/intake`.

### 6. `ownerOfficer` không có bất biến

- **Mức:** trung bình. **Tin cậy:** trung bình (phần tách nhóm: cao hơn; phần đổi vai trò: thấp hơn).
- **Hai đơn vị:** người viết `splitReports` và `transferOwner` (epic 4) và người viết `core/scope` cùng `modules/insights` (epic 10).
- **Chữ:**
  - AD-15.2 (250): "Phản ánh bị từ chối khi còn `SUBMITTED` chưa có `ownerOfficer`, nên không nằm trong phạm vi của `WARD_OFFICER` nào".
  - AD-2.8 (97): phạm vi là "Nhóm mà mình là Cán bộ phụ trách".
  - AD-4.2 (116): `splitReports` và `transferOwner` không kèm điều kiện trạng thái.
  - AD-8.1 (161): danh sách ràng buộc DB không có dòng nào về `ownerOfficer`.
  - AD-4.4 (118): có nhắc "đổi vai trò" của tài khoản.
- **Không ghép được ở đâu:**
  - FR-14 cho Admin tách Phản ánh khỏi Nhóm đang mở, và Nhóm mới "ở Submitted" (`prd.md:511`). Người viết `splitReports` tạo Nhóm mới bằng cách chép dòng Nhóm nguồn, giữ `ownerOfficer`. Người viết `core/scope` cài `owner_officer_id = :me`. Nhóm `SUBMITTED` đó hiện trong danh sách, bản đồ và số liệu của Cán bộ phường, tức một mục của Hàng chờ, trong khi PRD ghi "Cán bộ phường không thấy Hàng chờ" (`prd.md:552`). Nếu Admin từ chối tiếp, Nhóm `REJECTED` vẫn mang chủ cũ, và chữ "nên" ở AD-15.2 sai.
  - `transferOwner` không kèm điều kiện trạng thái ở AD-4.2, và FR-18 chỉ ghi "một Nhóm đang mở" (`prd.md:554`), theo định nghĩa gồm cả Submitted. Gọi nó trên Nhóm `SUBMITTED` thì đặt chủ mà không tiếp nhận; hậu quả như trên.
  - AD-4.4 cho đổi vai trò. Một `WARD_OFFICER` đang phụ trách Nhóm mở bị đổi sang `WARD_LEADER` thì Nhóm còn chủ nhưng chủ chỉ đọc được, và theo AD-4.3 không Cán bộ phường nào khác thao tác được: Nhóm kẹt, điều AD-7 nói là ngăn. Phiên cũ vẫn gắn với loại client suy từ vai trò lúc đăng nhập (AD-5.3, dòng 127).
  - Sơ đồ thực thể (563 đến 598) không có quan hệ nào giữa `USER` và `REPORT_GROUP`, dù `ownerOfficer` là khóa của phạm vi `/officer`.
- **Cách đóng:**
  - AD-8 thêm một `CHECK`: Nhóm ở `RECEIVED`, `IN_PROGRESS`, `COMPLETED` phải có `ownerOfficer`; Nhóm ở `SUBMITTED`, `REJECTED`, `MERGED` phải không có.
  - `splitReports` tạo Nhóm mới không có chủ. `transferOwner` chỉ chạy trên Nhóm `RECEIVED` hoặc `IN_PROGRESS`.
  - Vai trò của một tài khoản không đổi được; cần vai trò khác thì tạo tài khoản mới. Nếu vẫn cho đổi: từ chối khi tài khoản còn phụ trách Nhóm mở hoặc còn là Người nhận của Nhiệm vụ mở, và xóa mọi phiên.
  - Thêm quan hệ `USER ||--o{ REPORT_GROUP : "phụ trách"` vào sơ đồ.

### 7. Geocode: ai gọi, lúc nào, trong hay ngoài giao dịch

- **Mức:** trung bình. **Tin cậy:** trung bình. Câu "lưu lúc gửi" có từ 11/11; đợt 13/11 thêm nhà cung cấp tính phí, nhánh EXIF và trường nguồn vị trí.
- **Hai đơn vị:** use case gửi phản ánh của `modules/submission` và người viết `submitReport` trong lifecycle; phía client là Mini App.
- **Chữ:**
  - AD-21.3 (325): geocode "chỉ do `integrations/map` của backend gọi ...; kết quả được lưu vào Phản ánh lúc gửi."
  - AD-21.4 (326): "Client không gọi thẳng API geocode nào."
  - Dòng 69: "`core` không import `modules` hay `integrations`".
  - AD-25.4 (365): lời gọi ra ngoài "không nằm trong giao dịch có khóa Nhóm."
  - AD-13.6 (226) viết chặt hơn cho tác vụ nền: lời gọi ra ngoài "nằm ngoài mọi giao dịch".
  - AD-24.2 (354): `POST /resident/location/resolve` là một trong bốn endpoint biết Zalo.
  - PRD FR-7 (`prd.md:387`): "Hệ thống hiển thị địa chỉ đọc được từ tọa độ (qua Map Service)".
  - Sơ đồ gửi phản ánh (551) không có bước geocode.
- **Không ghép được ở đâu:**
  - `report` chỉ lifecycle ghi, và lifecycle không được gọi `integrations/map`. Vậy module phải gọi và chuyền địa chỉ vào `submitReport`; không AD nào nói vậy, và đầu vào của lệnh không được mô tả.
  - Gửi phản ánh tạo Nhóm mới, không giữ khóa Nhóm nào. Gọi Google ngay trong giao dịch của use case là hợp lệ theo chữ AD-25.4; mỗi lượt gửi giữ một kết nối DB suốt thời hạn đọc của Geocoding API.
  - Nếu gọi trước giao dịch: mỗi lần gửi lại với cùng `Idempotency-Key` gọi Google một lần nữa trước khi phát hiện trùng (AD-19.2, dòng 301), và tọa độ rời hệ thống trước khi qua các kiểm tra của AD-1.2.
  - FR-7 cần địa chỉ hiện dưới ghim trước khi gửi, kể cả khi Người dân kéo ghim hoặc vị trí lấy từ EXIF. Hai nhánh đó không có token Zalo, nên `/resident/location/resolve` theo mô tả hiện tại không phục vụ được. Người làm Mini App sẽ thêm một route geocode, hoặc gửi kèm chuỗi địa chỉ trong lệnh gửi. Cách sau là chữ do client khai, được lưu làm địa chỉ của Phản ánh và hiện cho cán bộ, trái tinh thần AD-1.1.
  - Chủ của `/resident/location/resolve` chưa rõ: `modules/accounts` (đang gọi `integrations/zalo`) hay `modules/submission`.
- **Cách đóng (sửa AD-21.3, AD-25.4):**
  - `POST /resident/location/resolve` thuộc `modules/submission`. Nó nhận token vị trí của Zalo hoặc cặp `lat`, `lng`; trả tọa độ, `areaCode`, kết quả kiểm ranh giới và địa chỉ. Đây là chỗ duy nhất gọi geocode cho Người dân, có giới hạn tần suất.
  - Lệnh gửi chỉ mang `lat`, `lng` và nguồn. Use case geocode lại ở backend trước khi mở giao dịch, rồi chuyền địa chỉ vào `submitReport`. Backend không nhận chuỗi địa chỉ từ client.
  - AD-25.4 đổi thành "không nằm trong bất kỳ giao dịch nào", cho khớp AD-13.6.

### 8. AD-11.7 còn ghi `/officer`

- **Mức:** trung bình. **Tin cậy:** cao (chữ lệch kiểm được ngay).
- **Hai đơn vị:** DTO Hàng chờ của `modules/intake` (`/admin`) và DTO chi tiết Nhóm của `modules/casework` (`/officer`).
- **Chữ:**
  - AD-11.7 (203): "Schema đầu ra của `/officer` suy ra nó lúc đọc, từ Nhãn ảnh đã lưu và ngưỡng trong setting."
  - AD-4.2 (116): `changeCategory` thuộc danh sách lệnh của Admin.
  - PRD FR-13 (`prd.md:504`): Admin sửa Loại phản ánh "kể cả theo gợi ý từ Nhãn ảnh".
- **Không ghép được ở đâu:** theo đúng chữ, intake không dựng gợi ý, và Admin, người sửa loại ở Hàng chờ, không thấy gợi ý nào. Nếu intake tự dựng thì phép suy được cài hai lần ở hai module không import được nhau: ảnh nào được tính (ảnh ẩn, ảnh bị loại), ngưỡng nào, cách ánh xạ Nhãn ảnh sang Lĩnh vực theo cấu hình triển khai (AD-16.4, dòng 267). Cùng một Phản ánh, Admin thấy gợi ý còn Cán bộ phụ trách thì không, hoặc ngược lại.
- **Cách đóng (sửa AD-11.7):** phép suy là một hàm thuần trong `core`, nhận nhãn của các ảnh chưa ẩn, ngưỡng và bảng ánh xạ. Schema của `/admin` và của `/officer` cùng gọi hàm đó.

### 9. Tài khoản đóng vai của `demo` không có công tắc môi trường

- **Mức:** trung bình. **Tin cậy:** trung bình. `pilot` nằm ngoài phạm vi dựng của v1, nên mức là trung bình.
- **Hai đơn vị:** bộ nạp dữ liệu mặc định của `modules/accounts` (epic 1) và script triển khai trong `deploy/`.
- **Chữ:**
  - AD-16.6 (269): giá trị mặc định "đặt trong `config/seed`, được đóng gói cùng backend. Lúc khởi động, nơi ghi của từng bảng tự nạp phần của mình và chỉ chèn dòng còn thiếu"; "tài khoản đóng vai của `demo` nạp từ `config/seed`".
  - AD-26.2 (373): "Ở `pilot`, thành viên nhóm không giữ tài khoản `ADMIN`, `WARD_OFFICER` hay `WARD_LEADER`".
  - AD-16.4 (267): danh sách cấu hình triển khai không có giá trị nào cho biết môi trường.
- **Không ghép được ở đâu:**
  - Bộ nạp không có cách nào biết mình đang ở `demo`. Tuân AD-16.6 thì nó chèn tài khoản đóng vai ở mọi lần khởi động, kể cả `pilot`. AD-8.4 cấm xóa cứng `user`, nên các tài khoản đó chỉ khóa tay được.
  - Mật khẩu của tài khoản đóng vai nằm trong `config/seed`, tức trong repo, và AD-26.3 (374) không liệt kê chúng là secret.
  - Từ 13/11 tài khoản `ADMIN` đọc được dữ liệu toàn phường, nên hậu quả nặng hơn lúc viết AD-16.6.
- **Cách đóng:**
  - AD-16.4 thêm giá trị `environment` với ba giá trị `local`, `demo`, `pilot`.
  - AD-16.6: tài khoản đóng vai chỉ nạp khi môi trường khác `pilot`; mật khẩu của chúng đến từ biến môi trường.
  - AD-26.2: ở `pilot`, backend không khởi động nếu tồn tại tài khoản đóng vai chưa khóa.

### 10. Đầu vào phân luồng được dựng ở sáu lệnh; Nhóm có hai Lĩnh vực

- **Mức:** trung bình. **Tin cậy:** trung bình. Một phần đã nêu ở F9 của `review-reconcile-decisions.md` (gộp mô tả và giờ gửi ở mức Nhóm) và chữ hiện tại chưa đóng; phần hai Lĩnh vực là mới.
- **Hai đơn vị:** người viết hàm trong `core/routing` (epic 12) và người viết `changeCategory`, `mergeGroups`, `splitReports` (epic 4), `submitReport` (epic 2), `applyAnalysis` (epic 3).
- **Chữ:**
  - AD-18.1 (288): đầu vào là "Lĩnh vực, các Loại phản ánh, mô tả đã chuẩn hóa, giờ gửi, trạng thái Cờ", với Lĩnh vực ở số ít.
  - AD-18.3 (290): hàm được gọi "trong các lệnh làm đổi đầu vào: gửi phản ánh, áp kết quả AI, gộp, tách, sửa Loại phản ánh, đổi trạng thái Cờ."
  - AD-7.4 (150): `settleGroup` chỉ gom hai chuyển trạng thái suy ra, không gom việc tính lại phân luồng.
  - Dòng 632: mỗi chủ epic tự viết lệnh của mình.
- **Không ghép được ở đâu:**
  - FR-60 gợi ý sửa loại đúng khi nhãn "thuộc Lĩnh vực khác với Lĩnh vực Người dân chọn" (`prd.md:483`). Sau `changeCategory` trên một Phản ánh của Nhóm nhiều phần tử, hoặc sau khi Admin gộp tay hai Nhóm, Nhóm có Loại phản ánh thuộc hai Lĩnh vực. Mỗi Lĩnh vực có một Đơn vị chủ trì mặc định, và hàm chỉ nhận một Lĩnh vực.
  - Sáu lệnh do bốn người viết, mỗi người tự dựng đầu vào: Lĩnh vực của Phản ánh đại diện hay của Phản ánh sớm nhất; giờ gửi sớm nhất hay bất kỳ Phản ánh nào trong khung đêm; mô tả của một Phản ánh hay của cả Nhóm. Cùng một Nhóm, gợi ý đổi tùy lệnh nào chạy sau cùng, ví dụ khi kết quả AI về muộn. `routing_suggestion` và số đo SM-R6 mất nghĩa.
  - Nếu Lĩnh vực lấy theo Phản ánh đại diện thì `setRepresentative` cũng làm đổi đầu vào, nhưng không có trong danh sách của AD-18.3.
- **Cách đóng (siết AD-18.1, AD-18.3):**
  - Lifecycle có đúng một bước nội bộ dựng đầu vào và tính lại, ví dụ `recomputeRouting(group)`; sáu lệnh gọi bước đó và không tự dựng đầu vào.
  - Đầu vào là tập Phản ánh của Nhóm, mỗi Phản ánh mang Loại, Lĩnh vực, mô tả đã chuẩn hóa và giờ gửi.
  - Chốt quy tắc cho Nhóm nhiều Lĩnh vực: hoặc cấm bằng một bất biến (gộp và sửa loại bị từ chối khi tạo ra hai Lĩnh vực), hoặc nêu Lĩnh vực nào quyết định Đơn vị chủ trì và thêm `setRepresentative` vào danh sách nếu cần.

---

## Mức thấp

### 11. Danh sách "ẩn" hẹp hơn danh sách "xóa"

- **Mức:** thấp. **Tin cậy:** trung bình.
- **Hai đơn vị:** người viết `rejectReport` (epic 4) và `modules/casework`, chủ của `supplement_request`.
- **Chữ:**
  - AD-15.2 (250): nội dung có thể ẩn là "ảnh, mô tả, tọa độ chính xác, địa chỉ".
  - AD-15.5 (253): danh sách xóa còn có "câu trả lời Yêu cầu bổ sung; kết quả thô và dấu vân tay AI; lý do trong Gợi ý phân luồng".
  - AD-15.1 (249): lifecycle đặt `hiddenAt` trên Phản ánh và gọi `core/storage` cho ảnh, không nói ảnh nào.
- **Đường tới được:** Người gửi trả lời Yêu cầu bổ sung khi Nhóm ở `RECEIVED`; Admin tách Phản ánh ra (FR-14), rồi từ chối (FR-17). Trong 90 ngày, mô tả bị ẩn, nhưng câu trả lời bổ sung, ảnh trả lời (gắn vào `SUPPLEMENT_REQUEST`, không vào `REPORT`) và lý do phân luồng kiểu "từ khóa: karaoke" vẫn đọc được qua `/admin` và qua `/officer` của Lãnh đạo, không cần `revealHidden` và không để lại lịch sử.
- **Cách đóng:** AD-15.2 dùng cùng danh sách với AD-15.5. Mỗi module có hàm xóa theo Phản ánh thì cũng có view trả NULL khi Phản ánh đang ẩn. `rejectReport` ẩn mọi ảnh sinh ra từ Phản ánh đó, gồm cả ảnh trả lời bổ sung.

### 12. Client Dart: enum lạ

- **Mức:** thấp. **Tin cậy:** trung bình. Chưa chạy thử generator; đây là nhận xét về chỗ tài liệu chưa chốt.
- **Hai đơn vị:** người thêm giá trị enum ở backend và người giữ phần vỏ của app mobile.
- **Chữ:**
  - AD-1.6 (83): "Client coi giá trị enum lạ trong response là `UNKNOWN` và không dừng."
  - AD-1.4 (81): với TypeScript, "Enum được sinh thành kiểu hợp chuỗi"; với Dart chỉ có "sinh client Dart bằng OpenAPI Generator, generator dart-dio" và "không sửa tay".
- **Không ghép được ở đâu:** với TypeScript, kiểu hợp chuỗi để giá trị lạ đi qua. Với Dart, tài liệu không nêu tùy chọn nào của generator cho giá trị lạ, mà mã sinh lại không được sửa tay. Nếu mã sinh ném lỗi khi gặp giá trị lạ, cả response hỏng chứ không riêng một trường. Lớp bảo vệ còn lại là câu "tăng phiên bản tối thiểu" ở AD-1.6, phụ thuộc vào việc người sửa backend đoán đúng enum nào "app mobile nhận được"; mỗi enum là một schema dùng chung nên dễ đoán sai.
- **Cách đóng:** AD-1.4 nêu tùy chọn của generator Dart cho giá trị enum lạ, và sprint đầu có một test: response chứa giá trị enum lạ vẫn đọc được.

---

## Chỗ Structural Seed lệch AD

| Chỗ | Lệch với | Đã nêu ở |
| --- | --- | --- |
| Sơ đồ thực thể (563 đến 598) không có quan hệ `USER` với `REPORT_GROUP` cho `ownerOfficer` | AD-2.8, AD-4 | Lỗ 6 |
| Conventions "Route" (417): "một route cho một lệnh lifecycle" | AD-4.2: bốn lệnh được gọi từ hai hoặc ba tiền tố | Lỗ 5 |
| Bảng năng lực dòng 682: FR-41 chỉ ở `jobs`, `core/lifecycle` | AD-15.3 và AD-3.3 cần một route `POST` dưới `/admin` | Lỗ 5 |
| Bảng lệnh (626 đến 630) không có bước dùng chung nào ngoài mô tả `settleGroup` ở AD-7.4 | AD-4.2: "cùng tác dụng với `receiveGroup`" | Lỗ 2 |
| AD-11.7 (203) ghi schema `/officer` | AD-4.2: Admin gọi `changeCategory` | Lỗ 8 |
| AD-2.3 (92): guard ánh xạ tiền tố sang vai trò | AD-2.8: guard chặn theo từng route | Lỗ 4 |
| AD-3.3 (107): các lệnh POST "áp cho mọi vai trò trừ `WARD_LEADER`", trong đó có xuất CSV | PRD FR-38 (`prd.md:849`): chỉ Admin xuất CSV; AD-15.3: chỉ Admin mở lại dữ liệu ẩn | Chỉ ở bảng này |

## Những đòn tấn công mà spine đứng vững

- **Khóa và deadlock.** `lockGroups` theo id tăng dần (AD-7.3), bản ghi idempotency được chèn trước khi khóa (AD-19.2), tác vụ nền đi qua cùng lệnh (AD-13.3). Không tìm ra chu trình chờ nào giữa lệnh của người dùng, `applyAnalysis` và `transferOwner`.
- **Xác nhận Cờ đi qua hai trạng thái.** AD-10.1 khử trùng theo người nhận và loại, miễn là đó là một lệnh (xem lỗ 2 cho trường hợp lệnh gọi lệnh).
- **Lãnh đạo ghi qua `/officer`.** Guard chỉ cho GET và HEAD, và GET chạy trong giao dịch chỉ-đọc (AD-3.1, AD-3.2).
- **Admin không có thông báo.** AD-2.2, AD-3.4, AD-10.7 và FR-34 khớp nhau.
- **Phản ánh bị từ chối với Người gửi.** Ẩn theo trường và `revealHidden` không lưu trạng thái (AD-15.2, AD-15.3) khớp FR-17 và FR-41.
- **Kết quả AI về muộn trên Nhóm đã có chủ.** AD-12.5 chỉ cho tạo Đề xuất gom và Cờ `PENDING`, không đổi Mức cuối.
- **So ảnh cho mọi Lĩnh vực.** AD-11.2 còn một cờ phạm vi và AI Module không chứa mã Lĩnh vực; không tìm ra hai nơi cùng giữ phạm vi.
