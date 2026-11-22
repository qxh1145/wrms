---
title: 'Review theo rubric: ARCHITECTURE-SPINE (WRMS), bản sửa tới 16/11/2026'
target: '../ARCHITECTURE-SPINE.md'
date: '2026-11-22'
lens: 'Đi từng mục của checklist spine tốt; ưu tiên ba lô sửa 13/11 (đơn đăng ký), 13/11 (phân quyền), 16/11 chưa được kiểm lại độc lập'
---

# Review theo rubric: ARCHITECTURE-SPINE (WRMS)

**Kết luận.** Chưa nên để `status: final`. Phần nền (lifecycle một nơi ghi, một use case một giao dịch, outbox, ràng buộc DB, tác vụ quét) vững và kiểm được. Hai lô sửa phân quyền 13/11 và 16/11 để lại hai lỗi mức cao (F1, F2), và spine chưa cập nhật theo kết quả spike ngày 22/11 cùng mô hình nhánh thật của repo.

**Số finding:** critical 0, high 2, medium 13, low 8 (tổng 23).

## Phạm vi và cách làm

- Đã đọc: toàn bộ `ARCHITECTURE-SPINE.md` (778 dòng); `reviews/review-rubric.md` (bản 11/11, viết cho bản NestJS); README gốc và README của từng thư mục; `spikes/zalo-login/KET-QUA.md`, `package.json` của spike và phần đầu `ZaloLoginSpike.java`; `chot-2026-10-29.md` mục 4 đến 10; PRD §4, §4.1, FR-1 đến FR-8, FR-13 đến FR-18, FR-32 đến FR-41, FR-51 đến FR-56, FR-60 đến FR-62, NFR-1 đến NFR-11, §8.1, §8.2; `epics.md` Story 0.5, 0.16, 0.17; `implementation-artifacts/deferred-work.md`.
- Đã chạy một script đối chiếu bảng "Capability → Architecture Map" với dòng Binds của 27 AD.
- Không làm: kiểm phiên bản trên web (reviewer khác làm); không đọc addendum của PRD và toàn bộ `.memlog.md`.
- Số dòng trong ngoặc là số dòng của `ARCHITECTURE-SPINE.md`, trừ khi ghi tên file khác.

**Thang mức độ.** Critical: làm đúng spine vẫn sinh lỗi bảo mật, an toàn hoặc mất dữ liệu, hoặc chặn việc bắt đầu code. High: mâu thuẫn với PRD hoặc AD khác ở vùng lõi (phân quyền, vòng đời), hai người làm đúng spine vẫn ra hai kết quả. Medium: điểm lệch thật chưa có quy tắc, khoảng trống vận hành, hoặc câu đã cũ gây hiểu sai. Low: câu chữ, dọn dẹp, việc nhỏ.

## Bảng chấm checklist

| # | Mục | Kết quả | Bằng chứng |
| --- | --- | --- | --- |
| 1 | Chốt đủ điểm lệch thật cho tầng epic và story | Đạt một phần | Thiếu: ma trận vai trò × lệnh (F2), định nghĩa duy nhất cho giá trị suy ra (F5), mã lỗi khi sai người thao tác (F6), chỗ gọi geocode (F13), quy ước tên cho test kiến trúc (F15), lọc và sắp xếp danh sách (L2) |
| 2 | Rule của từng AD kiểm được và chặn đúng điều ghi ở Prevents | Đạt một phần | Mạnh: AD-7, AD-8, AD-9, AD-12, AD-13, AD-19, AD-25, AD-27. Yếu: AD-2 quy tắc 5 chỉ có test theo id (F4); AD-2 quy tắc 8 ngược PRD (F1); AD-4 quy tắc 3 không chặn được điều nó nêu (F2); AD-1 quy tắc 6 không làm được như viết (L1) |
| 3 | Không mục Deferred nào để hai đơn vị lệch nhau | Đạt một phần | 12 trên 14 dòng ổn. Dòng "tham số lọc và sắp xếp" (712) để từng story tự chọn (L2). Dòng `pilot` (700) nói AD-26 đã chốt cách tách, nhưng cách chặn tài khoản đóng vai chưa có (F10) |
| 4 | Công nghệ nêu tên có bằng chứng kiểm và ngày kiểm | Đạt | Dòng 448 ghi nguồn và hai ngày kiểm (11/11, 13/11); R1 tự liệt kê bốn điểm chưa xác nhận. Thiếu nhỏ ở L7 |
| 5 | Xác nhận codebase đang có, không nói ngược | Đạt một phần | Cây thư mục và README khớp Structural Seed. Không khớp: kết quả spike 22/11 chưa được đưa vào (F8); mô hình nhánh trong README khác "một nhánh chính" (F9) |
| 6 | Phủ hết năng lực của spec | Đạt | Script: 58 FR (FR-1 đến FR-63 trừ FR-46 đến FR-49, FR-54) và 11 NFR đều có dòng; 21 trên 22 dòng khớp Binds. Ba chỗ lệch nội dung khi lấy mẫu FR đã ghi ở F1, F3, F5 |
| 7 | Mỗi chiều thuộc tầng này đã chốt, hoãn, hoặc thành câu hỏi mở | Đạt một phần | Đã chốt: môi trường, secret, sao lưu và khôi phục, vận hành tối thiểu (AD-15, AD-26). Câu hỏi mở: máy chủ, tài khoản, chi phí (M3 đến M6). Im lặng: bản phát hành và quay lui (F14), nền tảng CI và nhánh (F9), trọng số và đường ra mạng của AI Module (F12), khóa ký APK (F11), giữ log và dung lượng đĩa (L4) |
| Thêm | Kích cỡ đúng với việc của nó | Đạt một phần | 778 dòng, khoảng 16.800 từ, 27 AD với 161 quy tắc, bảng Stack 50 dòng. Nhiều chỗ đã xuống mức story (L5) |
| Thêm | Mâu thuẫn nội bộ và câu đã cũ | Không đạt | Năm chỗ: F1, F3, F5, F8, L1 |

## Finding mức high

### F1. High. AD-2 quy tắc 8 chặn Cán bộ phường khỏi danh sách Nhóm nguy hại, ngược PRD FR-13

- **Vị trí:** AD-2 quy tắc 8 (dòng 97); liên quan AD-4 quy tắc 1 (dòng 115), AD-10 quy tắc 8 (dòng 190). Lô sửa 16/11.
- **Sai ở đâu:** quy tắc trả 403 cho `WARD_OFFICER` ở `GET /officer/hazard-groups`, và spine không có route nào khác cho danh sách này. PRD FR-13 cho Cán bộ phường xem danh sách Nhóm nguy hại trong phạm vi mình phụ trách. Cảnh báo đỏ (AD-10 quy tắc 8) chỉ gồm Cờ `PENDING`, nên Cờ `CONFIRMED` (thứ Cán bộ phụ trách phải gỡ hoặc ghi Kết thúc xử lý) không còn màn hình danh sách nào.
- **Bằng chứng:** spine: "Guard toàn cục chỉ cho `WARD_LEADER` gọi hai route này; `WARD_OFFICER` nhận 403." PRD dòng 501: "Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách."
- **Đề xuất sửa:** chỉ `GET /officer/queue` là riêng cho `WARD_LEADER`. `GET /officer/hazard-groups` mở cho cả hai vai trò và lọc bằng phạm vi của `core/scope` như mọi GET khác dưới `/officer` (Cán bộ phường: Nhóm mình phụ trách; Lãnh đạo: mọi Nhóm). Cách này bỏ luôn một ngoại lệ của guard.
- **Độ tin cậy:** cao.

### F2. High. AD-4 không cho một bảng đầy đủ "vai trò nào gọi lệnh nào, khi Nhóm ở trạng thái nào"

- **Vị trí:** AD-4 quy tắc 2 và 3 (dòng 116, 117); AD-7 quy tắc 3 (dòng 149); bảng lệnh ở Structural Seed (dòng 626 đến 630). Lô sửa phân quyền 13/11.
- **Sai ở đâu:** quyền của `ADMIN` viết bằng danh sách cho phép, quyền của `WARD_OFFICER` viết bằng danh sách cấm, và hai danh sách không phủ hết 34 lệnh.
  1. Danh sách cấm của `WARD_OFFICER` thiếu `decideFlaggedImage` và `setRepresentative`. Đọc đúng chữ thì Cán bộ phụ trách loại được ảnh trên Nhóm của mình, trong khi PRD chỉ cho Admin.
  2. Quy tắc 2 không giới hạn trạng thái Nhóm cho `changeCategory`, `setRepresentative`, `decideFlaggedImage` của `ADMIN`. PRD NFR-4 chỉ cho Admin ghi "các thao tác duyệt ở §5.4 và các thao tác trên Nhóm ở Submitted", và FR-13 nói Admin sửa Loại phản ánh "trong Hàng chờ". Như đang viết, Admin và Cán bộ phụ trách cùng gọi được `changeCategory` trên một Nhóm đã chuyển, đúng điều mà dòng Prevents của AD-4 nói là chặn ("Admin và Cán bộ phường cùng sửa một Nhóm").
  3. AD-7 quy tắc 3 dựa vào cột "Ai" ở PRD §4.1, nhưng cột đó chỉ có cho các chuyển trạng thái. Khoảng một phần ba số lệnh không phải chuyển trạng thái (`setFinalPriority`, `changeDeadline`, `setRepresentative`, `recordExternalNotified`, ...) không có nguồn nào ghi ai được gọi.
- **Bằng chứng:** spine dòng 117: "không gọi được các lệnh gom, tách, gộp, tiếp nhận, từ chối, chuyển quyền phụ trách, mở lại dữ liệu ẩn". PRD dòng 206: "Chỉ Admin quyết định ảnh đó có bị loại không."
- **Đề xuất sửa:** thêm hai cột "Vai trò gọi được" và "Trạng thái Nhóm" vào bảng lệnh ở dòng 626 đến 630, coi đó là nguồn duy nhất. AD-4 quy tắc 2 và 3 rút lại thành một câu trỏ tới bảng. Một test tham số hóa (vai trò × lệnh) đọc từ chính bảng chuyển trong `core/lifecycle` thay cho các "test từ chối" rời rạc.
- **Độ tin cậy:** cao với `decideFlaggedImage`; trung bình với `setRepresentative` và giới hạn trạng thái (PRD không nói thẳng).

## Finding mức medium

### F3. Medium. Spine không nói ai được xuất CSV; câu ở AD-3 đọc được thành "mọi vai trò trừ Lãnh đạo"

- **Vị trí:** AD-3 quy tắc 3 (dòng 107); AD-4 quy tắc 1 (dòng 115); AD-15 quy tắc 3 (dòng 251).
- **Sai ở đâu:** AD-3 gộp bốn lệnh POST (Mốc đã đọc, lượt xem, mở lại dữ liệu ẩn, xuất CSV) dưới một câu chung về vai trò. Mở lại dữ liệu ẩn thì AD-15 đã nói chỉ `ADMIN`. Xuất CSV thì không AD nào nói; nó không phải lệnh lifecycle nên F2 cũng không phủ. `modules/insights` phục vụ cả `/admin` và `/officer`, nên người làm epic 10 có thể đặt route xuất ở cả hai.
- **Bằng chứng:** spine: "áp cho mọi vai trò trừ `WARD_LEADER`". PRD dòng 849: "Chỉ Admin xuất được."
- **Đề xuất sửa:** thêm "xuất CSV" vào nhóm route "xem toàn phường" của `/admin` ở AD-4 quy tắc 1. Sửa câu ở AD-3 thành: "`WARD_LEADER` không gọi được lệnh nào trong các lệnh này; ai gọi được từng lệnh theo AD-4, AD-15, AD-20".
- **Độ tin cậy:** cao.

### F4. Medium. Phạm vi dòng chỉ được test theo id; danh sách, số liệu và bản đồ không có gì kiểm

- **Vị trí:** AD-2 quy tắc 5 (dòng 94); AD-15 quy tắc 2 (dòng 250); AD-27 quy tắc 12 (dòng 394).
- **Sai ở đâu:** câu "không có hàm đọc nào chạy không phạm vi" là cam kết, không phải cơ chế. Test duy nhất gọi GET với một id ngoài phạm vi. Từ 13/11 phạm vi của `WARD_OFFICER` hẹp lại còn Nhóm mình phụ trách, áp cho cả "điểm trên bản đồ và số liệu" (dòng 97). Một truy vấn tổng hợp của dashboard quên ghép điều kiện sẽ lộ số liệu toàn phường mà không test nào báo. Test kiến trúc (quy tắc 12) không kiểm AD-27 quy tắc 2. Tương tự với "không truy vấn nào đọc thẳng các cột đó" ở AD-15.
- **Bằng chứng:** "Mỗi tiền tố có một test gọi từng GET với một id ngoài phạm vi và với một Phản ánh đang ẩn."
- **Đề xuất sửa:** mở rộng đúng test đó, không thêm tầng mới: dữ liệu mẫu có hai Cán bộ phường, mỗi GET danh sách, tổng hợp, bản đồ và lệnh xuất của người A không chứa id hay số đếm nào của người B; mỗi GET danh sách có một Phản ánh đang ẩn và kiểm các trường ẩn là `null`. Test liệt kê route ở quy tắc 3 báo lỗi khi một GET mới chưa có ca này.
- **Độ tin cậy:** trung bình đến cao.

### F5. Medium. Giá trị suy ra lúc đọc không có nơi định nghĩa duy nhất; AD-11 quy tắc 7 đã cũ sau lô phân quyền

- **Vị trí:** AD-11 quy tắc 7 (dòng 203); AD-12 quy tắc 2 (dòng 211); AD-13 quy tắc 5 (dòng 225); AD-20 quy tắc 3 và 5 (dòng 314, 316); Conventions dòng "Giá trị của AI và của người" (dòng 422).
- **Sai ở đâu:** spine chọn không lưu giá trị suy ra được (đúng), nhưng không nói mỗi giá trị được tính ở đâu. "Quá hạn", "sắp quá hạn", "quá hạn đọc", "đang phân tích", "Yêu cầu bổ sung đang mở", "Mốc đã xử lý" đều được đọc bởi nhiều tiền tố và nhiều module (`tasks`, `casework`, `intake`, `insights`, `jobs`). Mỗi nơi tự viết vị từ SQL thì sẽ lệch ở các ca biên (On Hold, Submitted). Ví dụ đã lệch ngay trong spine: gợi ý sửa Loại phản ánh chỉ được giao cho schema của `/officer`, trong khi từ 13/11 Admin là người duyệt Hàng chờ dưới `/admin` và PRD cho cả Admin thấy gợi ý này.
- **Bằng chứng:** spine dòng 203: "Schema đầu ra của `/officer` suy ra nó lúc đọc". PRD dòng 483: "gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh".
- **Đề xuất sửa:** thêm một câu vào dòng 422: "Mỗi giá trị suy ra có đúng một định nghĩa, là một view hoặc một hàm thuần trong gói của nơi ghi bảng (hoặc trong `core`); schema của các tiền tố và tác vụ nền gọi định nghĩa đó, không viết lại." Sửa AD-11 quy tắc 7 thành "schema đầu ra của `/admin` và `/officer`".
- **Độ tin cậy:** cao với chỗ cũ ở AD-11; trung bình với quy tắc chung.

### F6. Medium. Lệnh bị từ chối vì sai người thao tác trả mã nào thì chưa chốt

- **Vị trí:** AD-4 quy tắc 3 (dòng 117); AD-7 quy tắc 3 và 7 (dòng 149, 153); Conventions dòng "Lỗi" (dòng 418).
- **Sai ở đâu:** bảng lỗi chỉ có hai ca: sai vai trò và ngoài phạm vi. Ca thứ ba xuất hiện nhiều từ 13/11: đúng vai trò nhưng không phải người được phép (Cán bộ phường gọi lệnh trên Nhóm của người khác; thành viên Nhóm xử lý không phải Người nhận). Bảy chủ epic viết "test từ chối" sẽ chọn 403 hoặc 404 khác nhau. 403 trên Nhóm ngoài phạm vi còn cho biết Nhóm đó tồn tại, trong khi đường đọc trả 404. Tương tự, `GROUP_MERGED` (409) lộ ra cho người không còn thấy Nhóm đích.
- **Bằng chứng:** "403 sai vai trò, 404 không có hoặc ngoài phạm vi, 409 sai trạng thái, trùng hoặc lệnh đã cũ".
- **Đề xuất sửa:** thêm một câu vào AD-7 quy tắc 3: đối tượng ngoài phạm vi đọc của người gọi thì lệnh trả 404; trong phạm vi nhưng không được phép thao tác thì 403 với một mã cố định; 409 chỉ trả cho người đã qua hai bước này.
- **Độ tin cậy:** cao (đã tìm cả file, không có quy tắc nào).

### F7. Medium. Lãnh đạo và Admin xem cùng nội dung qua hai bộ route và hai bộ DTO; guard không còn thuần theo tiền tố

- **Vị trí:** AD-2 quy tắc 3, 4, 8 (dòng 92, 93, 97); AD-4 quy tắc 1 (dòng 115). Lô sửa 16/11, đang mang thẻ `[ASSUMPTION]`.
- **Sai ở đâu:** các màn hình xem toàn phường (Nhóm, Nhiệm vụ, bản đồ, số liệu, Hàng chờ, Nhóm nguy hại) tồn tại hai lần: dưới `/admin` cho Admin và dưới `/officer` cho Lãnh đạo. Quy tắc 4 cấm DTO dùng chung giữa các tiền tố, nên yêu cầu của PRD FR-61 chỉ giữ được bằng tay. Guard "ánh xạ tiền tố sang vai trò" nay có ngoại lệ theo từng route, nhưng test ở quy tắc 3 chỉ kiểm route thuộc một tiền tố, không kiểm vai trò nào gọi được route nào.
- **Bằng chứng:** spine: "Hai route trả DTO của tiền tố `/officer` (quy tắc 4)". PRD dòng 790: "Lãnh đạo thấy cùng nội dung như Admin ở các màn hình xem".
- **Đề xuất sửa:** nhóm chọn một trong hai rồi bỏ thẻ `[ASSUMPTION]`. (A, ít code hơn) cho `WARD_LEADER` gọi GET và HEAD ở nhóm route "duyệt" và "xem toàn phường" của `/admin`, bỏ hai route riêng; đây là phương án khác đã ghi ở chot quyết định 35. (B) giữ như hiện tại, thêm một test vai trò × route sinh từ danh sách route, và một test so trường giữa hai DTO.
- **Độ tin cậy:** trung bình (nhận định thiết kế).

### F8. Medium. Spine còn viết "spike chưa làm" trong khi spike đã chạy ngày 22/11; năm quy tắc còn treo giả định đã có câu trả lời

- **Vị trí:** AD-6 quy tắc 5 (dòng 140); AD-14 quy tắc 9 (dòng 242); AD-22 quy tắc 2 (dòng 334); AD-24 quy tắc 2 (dòng 354); mục "Rủi ro và điểm cần kiểm" (dòng 749 đến 763).
- **Sai ở đâu:** `spikes/zalo-login/KET-QUA.md` ghi S0, S1, S3, S4, S5, S10 "Đạt", S2 "Đạt (tài khoản Developer)", S6 đến S8 "Chưa chạy". Spine chưa nhận kết quả nào. Những điều cần đưa vào:
  1. AD-6: bỏ quy tắc 5; ghi cách gửi `appsecret_proof` đã chọn (header, HMAC-SHA256), vì Graph hiện không bắt buộc nên không test nào tự phát hiện khi thiếu.
  2. AD-22 quy tắc 2: origin thật là `https://h5.zdn.vn`; bỏ thẻ giả định.
  3. AD-14 quy tắc 9: EXIF còn tọa độ chỉ với ảnh chọn từ album có vị trí; ảnh chụp ngay trong `chooseImage` không có. Bỏ thẻ giả định.
  4. AD-24 quy tắc 2: cách tải lên bằng `fetch` và `FormData` đã chạy, nên `/uploads` không cần biết tới Zalo; còn ba endpoint.
  5. Rủi ro mới chưa có trong spine: Zalo chỉ xét quyền `getPhoneNumber`, `getLocation` khi Mini App đã xác thực chủ sở hữu, và Mini App hiện chưa xác thực. Người dân thật (không phải Developer) vì vậy chưa có đường nào được kiểm.
  6. S7 mới chạy với pnpm 10.32.1, không phải pnpm 12 mà Stack ghim.
- **Bằng chứng:** spine dòng 749: "Spike Zalo một ngày ở chot mục 4 chưa làm." `KET-QUA.md` dòng 28: "S0 | `getAccessToken` trên bản Development, backend gọi `/v2.0/me` nhận được `id` | Đạt".
- **Đề xuất sửa:** thay cột "Nếu không đạt" của các dòng đã có kết quả bằng một cột "Kết quả" trỏ tới `KET-QUA.md`, sửa năm chỗ trên, thêm rủi ro ở điểm 5. Không chép lại bằng chứng vào spine.
- **Độ tin cậy:** cao.

### F9. Medium. Quy ước Git và CI không khớp mô hình nhánh trong README; nền tảng CI chưa có tên

- **Vị trí:** Conventions dòng "Git và CI" (dòng 428); AD-26 quy tắc 5 (dòng 376); dòng "Schema và migration" (dòng 421); `README.md` gốc, mục "Branch".
- **Sai ở đâu:**
  1. README có hai nhánh dài hạn: làm việc và gộp pull request trên `develop`; `main` chỉ nhận code bằng lệnh `git checkout develop -- apps services ...`, không qua pull request. Spine nói "một nhánh chính" và triển khai "từ nhánh chính" mà không nói đó là nhánh nào. Nếu là `main`, code tới đó không qua cổng CI nào; README còn ghi lệnh đồng bộ "không xóa file đã bị xóa", nên `main` có thể giữ file migration hoặc mã sinh đã bị bỏ.
  2. Không có tên nền tảng CI (repo chưa có thư mục cấu hình CI nào). Test tích hợp cần Docker trên máy chạy CI (Testcontainers).
  3. `services/ai` chỉ có cổng "test fixture của hợp đồng AI". Không có test hay lint riêng, nên quy tắc cô lập `ultralytics` ở AD-23 quy tắc 2 không có gì kiểm.
- **Bằng chứng:** spine: "Một nhánh chính và pull request." README: "Làm việc hằng ngày trên `develop` hoặc branch tách từ `develop`."
- **Đề xuất sửa:** ba câu ở dòng 428: nhánh tích hợp là `develop`, CI chạy trên pull request vào `develop` và trên mỗi lần đẩy lên `main`; `demo` triển khai từ `main`; tên nền tảng CI. Thêm cho `services/ai`: test, lint, và một kiểm tra import `ultralytics` chỉ nằm trong `pipelines`.
- **Độ tin cậy:** cao.

### F10. Medium. Không có gì chặn tài khoản đóng vai của `demo` được nạp vào `pilot`

- **Vị trí:** AD-16 quy tắc 4 và 6 (dòng 267, 269); AD-26 quy tắc 1 và 2 (dòng 372, 373); Deferred dòng `pilot` (dòng 700).
- **Sai ở đâu:** `config/seed` "được đóng gói cùng backend" và được nạp "lúc khởi động". Câu về tài khoản đóng vai nằm ngay trong quy tắc đó và không nêu điều kiện. Danh sách cấu hình triển khai không có giá trị nào cho biết đang chạy ở môi trường nào. Cùng một bản build chạy ở `pilot` sẽ tạo tài khoản `ADMIN` đóng vai có mật khẩu nằm trong repo, ngược AD-26 quy tắc 2 và chính dòng Prevents của AD-26. `epics.md` Story 0.17 đã phải tự hiểu thành "một lệnh nạp", tức câu trong spine đọc được hai cách.
- **Bằng chứng:** "tài khoản đóng vai của `demo` nạp từ `config/seed`."
- **Đề xuất sửa:** một câu ở AD-16 quy tắc 6: dữ liệu mẫu và tài khoản đóng vai không bao giờ nạp lúc khởi động; chúng nạp bằng một lệnh trong `deploy/`, và lệnh từ chối chạy khi tên môi trường trong cấu hình triển khai không phải `local` hoặc `demo`. Thêm "tên môi trường" vào danh sách ở quy tắc 4.
- **Độ tin cậy:** cao.

### F11. Medium. Khóa ký APK và file cấu hình Firebase không có trong danh sách secret, dù khóa Google Maps phụ thuộc chữ ký APK

- **Vị trí:** AD-21 quy tắc 2 (dòng 324); AD-26 quy tắc 3 (dòng 374); A7 (dòng 406). Lô sửa 13/11 (Flutter, Google Maps).
- **Sai ở đâu:** danh sách secret có năm thứ, không có keystore ký APK và `google-services.json`. A7 cho build "trên máy hoặc trong CI". Năm người build trên năm máy sẽ ra năm chữ ký: khóa Maps giới hạn theo chữ ký sẽ từ chối, và APK mới không cài đè được lên bản cũ, phải gỡ app, mất token và hàng đợi gửi lại Minh chứng (A5).
- **Bằng chứng:** "Khóa của app mobile giới hạn theo tên gói và chữ ký APK, đặt vào bản build."
- **Đề xuất sửa:** thêm vào AD-26 quy tắc 3: một keystore release duy nhất và `google-services.json` là secret; APK phát cho người dùng chỉ build từ CI hoặc từ một máy có keystore đó.
- **Độ tin cậy:** cao về việc thiếu; trung bình về hệ quả (hành vi chuẩn của Android, chưa chạy thử ở đây).

### F12. Medium. AI Module lấy trọng số ở đâu và có được ra Internet không thì chưa chốt

- **Vị trí:** AD-11 quy tắc 1 (dòng 197); AD-22 quy tắc 1 và 3 (dòng 333, 335); AD-23 (dòng 343 đến 346). Lô sửa 13/11 (CLIP, YOLOv8n).
- **Sai ở đâu:** spine chỉ chốt chiều vào ("chỉ nghe trên mạng nội bộ") và chiều ra của backend. Từ khi nêu tên `transformers` và `ultralytics`, có ba điều chưa ai quyết: trọng số gốc và trọng số đã tinh chỉnh nằm trong image, trong volume, hay tải lúc chạy; phiên bản trọng số ghim bằng gì để trường "phiên bản model" trong response có nghĩa; container `ai` có đường ra Internet không. Theo hiểu biết của reviewer, cả hai thư viện mặc định tải trọng số từ Internet ở lần dùng đầu, và `ultralytics` mặc định gửi thống kê sử dụng ẩn danh; điều này chưa được kiểm trong lần review này. Nếu để mặc định, AI Module ở buổi bảo vệ phụ thuộc máy chủ bên ngoài.
- **Bằng chứng:** "AI Module chỉ có `POST /v1/analyze` và `GET /health`, chỉ nghe trên mạng nội bộ."
- **Đề xuất sửa:** một câu ở AD-11 quy tắc 1: trọng số nằm trong image hoặc volume, ghim bằng mã băm ghi trong `MODELS.md`; lúc chạy container `ai` không có đường ra Internet; thư viện chạy ở chế độ offline và tắt gửi thống kê.
- **Độ tin cậy:** trung bình.

### F13. Medium. Lời gọi Geocoding nằm ở đâu so với lệnh gửi, có thử lại không, và địa chỉ có hiện trước khi gửi không

- **Vị trí:** AD-21 quy tắc 3 (dòng 325); AD-25 quy tắc 4 (dòng 365); AD-13 quy tắc 1 (dòng 221); AD-24 quy tắc 2 (dòng 354). Lô sửa 13/11 (Google Maps).
- **Sai ở đâu:** "lưu vào Phản ánh lúc gửi" đọc được hai cách. Gọi đồng bộ trong request gửi: phải nằm trước khi mở giao dịch (AD-25), ăn vào 5 giây của NFR-1, và mỗi lần gửi lại đều gọi lại. Hoặc để tác vụ quét làm như AI: nhưng danh sách tác vụ không có việc này, và không lệnh lifecycle nào ghi địa chỉ sau khi gửi. Địa chỉ trống có được thử lại không cũng chưa nói. PRD FR-7 còn đòi hiển thị địa chỉ cho Người dân, trong khi không endpoint nào trả địa chỉ trước khi gửi; nếu gọi theo mỗi lần kéo ghim thì chi phí ở R11 tăng.
- **Bằng chứng:** "kết quả được lưu vào Phản ánh lúc gửi. Dịch vụ lỗi thì địa chỉ để trống và việc gửi vẫn thành công."
- **Đề xuất sửa:** chốt phương án ít việc nhất: gọi một lần trong use case gửi, trước khi mở giao dịch, thời hạn ngắn; lỗi thì để trống và không thử lại ở v1. Nếu cần hiện địa chỉ trước khi gửi thì nêu tên đúng một endpoint có giới hạn tần suất ở AD-21.
- **Độ tin cậy:** trung bình.

### F14. Medium. Bản phát hành và quay lui chưa được chốt, hoãn, hay hỏi

- **Vị trí:** AD-26 quy tắc 5 (dòng 376); AD-16 quy tắc 5 (dòng 268); dòng "Schema và migration" (dòng 421).
- **Sai ở đâu:** spine nói có một script, không nói image được build ở đâu (trên máy chủ hay qua registry), bản đang chạy mang nhãn gì, và khi bản mới hỏng thì làm gì. Hai quy tắc khác làm việc quay lui khó hơn mà không ai ghi lại: migration chỉ đi tới, và khóa setting lạ trong DB làm bản cũ không khởi động được.
- **Bằng chứng:** "khóa trong DB mà không có trong enum làm ứng dụng không khởi động được."
- **Đề xuất sửa:** hai câu ở AD-26 quy tắc 5. Chọn nơi build và gắn nhãn image theo commit, trả nhãn đó ở `/health`. Nói thẳng chính sách: v1 không quay lui, chỉ sửa tiến; trước buổi bảo vệ đóng băng một bản đã chạy thử trên `demo`.
- **Độ tin cậy:** trung bình đến cao (đã tìm cả file, không có chữ nào về quay lui hay registry).

### F15. Medium. Test kiến trúc cần quy ước tên mà spine chỉ cho bằng ví dụ

- **Vị trí:** AD-27 quy tắc 4 và 12 (dòng 386, 394); AD-2 quy tắc 4 (dòng 93); Conventions dòng "Tên trong code" (dòng 412).
- **Sai ở đâu:** test "`@Transactional` chỉ đặt trên lớp use case" cần cách nhận ra lớp use case; test "controller chỉ trả DTO của tiền tố mình" cần cách biết DTO thuộc tiền tố nào. Spine chỉ có hai ví dụ tên. `epics.md` Story 0.5 đã ghi cả hai điều này ở mục "Cần chốt", tức tầng dưới đang tự quyết thay spine.
- **Bằng chứng:** "`@Transactional` thường chỉ đặt trên lớp use case."
- **Đề xuất sửa:** một câu ở dòng 412: lớp use case có tên kết thúc bằng `UseCase`; tên controller và DTO của tiền tố nghiệp vụ chứa đúng một trong `Resident`, `Assignee`, `Officer`, `Admin`; DTO của tiền tố dùng chung không chứa tên nào.
- **Độ tin cậy:** cao.

## Finding mức low

### L1. Low. AD-1 quy tắc 6: "pull request tăng phiên bản tối thiểu" không làm được như viết

- **Vị trí:** AD-1 quy tắc 6 (dòng 83); AD-16 quy tắc 3 và 6 (dòng 266, 269); Conventions dòng "Route" (dòng 417).
- **Sai ở đâu:** phiên bản app tối thiểu là một dòng `setting` do Admin sửa, và seed "chỉ chèn dòng còn thiếu", nên pull request không đổi được giá trị trên DB đã chạy. Câu này cũng thừa so với câu ngay trước nó (client coi enum lạ là `UNKNOWN`), và mỗi lần tăng buộc mọi cán bộ cài tay APK mới. Ba client cùng gửi `X-App-Version` nhưng chỉ có một khóa setting. Không test nào kiểm client Dart sinh ra thật sự chịu được enum lạ.
- **Bằng chứng:** "Pull request nào thêm giá trị enum mà app mobile nhận được thì tăng phiên bản tối thiểu."
- **Đề xuất sửa:** xóa câu đó. Thêm vào danh sách bảy việc ở R1: client TypeScript và client Dart đọc được một response có giá trị enum lạ. Ghi rõ phiên bản tối thiểu chỉ áp cho `mobile`.
- **Độ tin cậy:** cao về mâu thuẫn; trung bình về hành vi mặc định của generator Dart.

### L2. Low. Tham số lọc và sắp xếp của danh sách để cho từng story

- **Vị trí:** Deferred (dòng 712); Conventions dòng "Route" (dòng 417).
- **Sai ở đâu:** phân trang đã chốt, lọc và sắp xếp thì chưa. Khoảng mười hai danh sách do năm người viết sẽ có vài kiểu tham số, và phần vỏ của ba client phải xử lý từng kiểu.
- **Bằng chứng:** "Tên cột, tham số lọc và sắp xếp của từng danh sách, từng schema".
- **Đề xuất sửa:** một câu ở dòng 417: `sort=<trường>,<asc|desc>`; lọc nhiều giá trị bằng cách lặp tham số; khoảng thời gian dùng `from` và `to` theo ISO-8601. Tên trường vẫn để story quyết.
- **Độ tin cậy:** trung bình.

### L3. Low. Thông báo trỏ tới đối tượng đã ra khỏi phạm vi của người nhận

- **Vị trí:** AD-10 quy tắc 2 (dòng 184); AD-2 quy tắc 8 (dòng 97).
- **Sai ở đâu:** dòng thông báo chỉ có id và mã, câu chữ dựng lúc đọc. PRD FR-18 gửi thông báo cho Cán bộ phụ trách cũ khi Admin chuyển Nhóm, tức ngay lúc Nhóm rời phạm vi của người đó. Endpoint danh sách sẽ đọc một Nhóm mà phạm vi không cho thấy.
- **Bằng chứng:** "Câu chữ và URL ảnh được dựng lúc đọc, bởi endpoint của từng tiền tố."
- **Đề xuất sửa:** thêm một câu: khi đối tượng không còn trong phạm vi, dòng thông báo hiện câu chung theo loại, không kèm nội dung và không có liên kết.
- **Độ tin cậy:** trung bình.

### L4. Low. Giữ log, dung lượng đĩa và nơi đặt sao lưu

- **Vị trí:** Conventions dòng "Log" (dòng 426); AD-26 quy tắc 4 (dòng 375); AD-15 quy tắc 7 (dòng 255); M3 (dòng 722).
- **Sai ở đâu:** log ra stdout không có giới hạn sẽ lớn dần trên cùng đĩa với kho ảnh và PostgreSQL. `/health` không báo dung lượng đĩa còn trống, dù AD-14 nêu "làm đầy đĩa máy chủ" là điều phải chặn. M3 hỏi ai giữ khóa sao lưu nhưng không hỏi sao lưu đặt ở đâu (`epics.md` Story 0.16 đã nêu thiếu sót này).
- **Bằng chứng:** "JSON ra stdout, có id request".
- **Đề xuất sửa:** đặt giới hạn xoay vòng log trong file Compose; thêm dung lượng đĩa trống vào `GET /health`; thêm "nơi đặt bản sao lưu" vào M3.
- **Độ tin cậy:** cao về việc thiếu.

### L5. Low. Tài liệu phình và phần đầu đã cũ

- **Vị trí:** frontmatter (dòng 9, 11 đến 14); đoạn mở đầu (dòng 25 đến 31); Stack (dòng 446 đến 499); "Điểm còn mở" (dòng 716).
- **Sai ở đâu:**
  1. `status: final` trong khi tài liệu tự ghi ba lô sửa "chưa qua vòng kiểm lại độc lập", còn 16 thẻ `[ASSUMPTION]`, và M1 đến M6 mang tiêu đề "Cần nhóm chốt trước sprint đầu" vẫn mở khi Epic 0 đã chạy (ba story spike xong ngày 22/11).
  2. "12 nhóm nghiệp vụ (12 epic)": `epics.md` có 13 epic, thêm Epic 0 (nền tảng) giữ `core/`, phần vỏ client, CI và triển khai. Bảng Capability không có dòng nào cho Epic 0.
  3. `binds` ở frontmatter dừng ở chot mục 7 (quyết định 17 đến 24); thân tài liệu đã dựa vào mục 8, 9, 10 (quyết định 25 đến 40).
  4. Kích cỡ: 778 dòng, 161 quy tắc. Một phần đã là chi tiết của story: tên hai route và mã 403 ở AD-2 quy tắc 8; tên hàm `FirebaseMessaging.instance.getToken()` ở AD-10 quy tắc 6; tên cột `readClockStartedAt` ở AD-13 quy tắc 4; số bản vá của 50 dòng Stack. Ba đoạn "Sửa ngày ..." và các cụm "chốt 13/11/2026" rải trong quy tắc là lịch sử thay đổi, không phải ràng buộc.
- **Bằng chứng:** "Các chỗ sửa này chưa qua vòng kiểm lại độc lập." (dòng 31) đặt cạnh `status: final` (dòng 9).
- **Đề xuất sửa:** chuyển ba đoạn lịch sử sang `.memlog.md`; Stack chỉ giữ dòng lớn, bản vá để file khóa phiên bản giữ; đổi "12 epic" thành "Epic 0 đến 12" và thêm một dòng cho Epic 0; cập nhật `binds`; để `status: draft` tới khi F1, F2 và các giả định ở F7, F8 được đóng.
- **Độ tin cậy:** cao về số liệu; trung bình về nhận định kích cỡ.

### L6. Low. Năm chỗ câu chữ lệch nhau

- **Vị trí và nội dung:**
  1. Dòng 417 "một route cho một lệnh lifecycle": `confirmHazard`, `raiseHazard`, `removeHazard`, `closeOutOfJurisdiction` được gọi từ cả `/admin` và `/officer` (AD-4 quy tắc 2). Nên viết "mỗi route gọi đúng một lệnh lifecycle".
  2. Dòng 226 và dòng 704: `pg_try_advisory_xact_lock` nằm trong giao dịch ngắn nhận việc, nên khóa nhả trước lời gọi ra ngoài. Với tác vụ đẩy (ghi `pushedAt` sau khi gửi, dòng 186) hai bản backend vẫn gửi trùng. Ở v1 chỉ có một bản nên không sao, nhưng dòng Deferred "advisory lock đã để sẵn chỗ" nói quá.
  3. Dòng 331 "ngoài ba luồng đã biết": bản sao lưu mã hóa đặt ngoài máy chủ (dòng 255) là luồng thứ tư.
  4. Dòng 674: AD-23 nằm ở dòng 3 của bảng Capability nhưng Binds của AD-23 không có FR nào của dòng đó; đây là chỗ duy nhất trong 22 dòng lệch với câu ở dòng 668.
  5. Dòng 759: phương án dự phòng Leaflet chưa có nguồn tile (đã được ghi ở `deferred-work.md`).
- **Bằng chứng:** "một route cho một lệnh lifecycle" (dòng 417).
- **Đề xuất sửa:** sửa chữ ở từng chỗ như trên; không cần quy tắc mới.
- **Độ tin cậy:** cao.

### L7. Low. Chỗ thiếu bằng chứng ở Stack

- **Vị trí:** AD-1 quy tắc 4 (dòng 81); Stack (dòng 469); Conventions dòng "Git và CI" (dòng 428).
- **Sai ở đâu:** OpenAPI Generator (generator `dart-dio`) là cơ chế hợp đồng của app mobile nhưng không có dòng nào trong Stack, không phiên bản, không ngày kiểm. pnpm ghim bản 12 trong khi lần chạy S7 dùng 10.32.1. CI kiểm client Dart khớp `openapi.json` nhưng không nói mã sinh của `packages/api-client` có được commit và kiểm như vậy không. `services/ai` không có công cụ test và lint nào được nêu.
- **Bằng chứng:** "`[ASSUMPTION: sinh client Dart bằng OpenAPI Generator, generator dart-dio]`".
- **Đề xuất sửa:** thêm một dòng Stack cho generator Dart; chạy lại S7 với pnpm 12 hoặc hạ dòng ghim; viết một câu cho `api-client` giống câu của client Dart.
- **Độ tin cậy:** cao.

### L8. Low. Không có đường khôi phục khi tài khoản Admin cuối cùng mất mật khẩu

- **Vị trí:** AD-5 quy tắc 5 (dòng 129); AD-16 quy tắc 6 (dòng 269); AD-26 quy tắc 2 (dòng 373).
- **Sai ở đâu:** cán bộ không tự khôi phục mật khẩu, Admin đặt lại cho nhau, và ở `pilot` nhóm không giữ tài khoản nào. Nếu phường chỉ có một Admin và người đó quên mật khẩu thì không quy tắc nào cho đường vào lại. Spine không nói việc tạo Admin đầu tiên từ cấu hình triển khai có chạy lại được không.
- **Bằng chứng:** "Cán bộ không tự đăng ký và không tự khôi phục mật khẩu."
- **Đề xuất sửa:** một câu ở AD-16 quy tắc 6: bước tạo Admin từ cấu hình triển khai chạy lại khi không còn tài khoản `ADMIN` nào đang mở, và ghi một sự kiện `ACCOUNT`.
- **Độ tin cậy:** trung bình.

## Đã kiểm và thấy ổn

- Sáu finding mức high của `review-rubric.md` (bản 11/11) đã đóng trong bản hiện tại: sơ đồ phụ thuộc, giao dịch (AD-25), kiểm người thao tác trong lifecycle (AD-7 quy tắc 3), test kiến trúc, migration, bảng "Ai ghi bảng nào". Ba ý còn sót của bản cũ nay nằm ở L2, F9, F14, F4.
- Các chỗ sửa 16/11 sau khớp PRD: AD-4 quy tắc 2 về `ownerOfficer` khi Admin xác nhận Cờ (FR-52); AD-10 quy tắc 7 về Admin không có thông báo (FR-34); AD-15 quy tắc 2 về phạm vi của Phản ánh bị từ chối (FR-37); M7 về thông báo cho Người dân (PRD §4, FR-32).
- AD-6 quy tắc 4 (đăng ký) khớp FR-1. AD-14 quy tắc 9 (EXIF đọc ở client, trước khi nén) khớp kết quả S10. AD-24 quy tắc 1 khớp cấu trúc `src/zalo/` của spike.
- Cây thư mục ở Structural Seed khớp repo và README của chín thư mục.
- Bảng Capability phủ đủ FR và NFR; cột cuối khớp Binds ở 21 trên 22 dòng.
