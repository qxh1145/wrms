# Cổng sẵn sàng WRMS, 20/11/2026

Kết luận: **CONCERNS**. Không có điểm nào khiến kế hoạch không làm được; mọi điểm là đổi thứ tự hoặc sửa một dòng. File `_bmad-output/implementation-artifacts/sprint-status.yaml` đã sinh (13 epic, 146 story, tất cả `backlog`; 13 retrospective `optional`) và qua `sprint_plan.py validate` (`valid: true`, không có `problems`).

Viết tắt: E = `_bmad-output/planning-artifacts/epics.md`, A = `.../architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md`, P = `.../prd-DATN-2026-10-23/prd.md`.

## Cách kiểm

- Cơ học (script trên toàn bộ E): 58 FR còn hiệu lực, 11 NFR, AD-1 đến AD-27, S0 đến S10 đều được ít nhất một story dẫn ở dòng "Yêu cầu"; không story nào dẫn FR đã bỏ; 146 story đều có Acceptance Criteria (912 khối Given, ít nhất 3 mỗi story). FR-26, 27, 39, 45 chỉ có một story.
- Rà độc lập bằng hai agent chỉ đọc: Epic 0 so với kiến trúc; Epic 1 và 2 so với PRD. Tôi kiểm lại bằng cách đọc dòng nguồn cho ba điểm: nội dung đồng ý (P:398 và P:1068, E:1835), `@Transactional` (E:703, E:821, A:386), ảnh đã gắn (E:904, E:911).
- Epic 3 đến 12: chỉ kiểm cơ học và đọc 72 dòng "Cần chốt"; chưa rà ngữ nghĩa lại từng story (dựa vào hai vòng rà trước của `bmad-create-epics-and-stories`).

## Phải chốt trước khi bắt đầu Epic 0

1. M6: tài khoản Zalo App, Firebase, Google Cloud đứng tên ai. Story 0.1, 0.2, 0.3, 0.13 cần Zalo App; 0.11 và 0.14 cần Firebase. Chỉ 0.11 ghi điều này.
2. M4: tài khoản thanh toán Google Maps. Story 0.3 (S6) cần khóa Maps.
3. M1: Maven hay Gradle, JPA hay jOOQ. Story 0.4, 0.5, 0.7, 0.8, 0.10, 0.11 giả định JPA.
4. M2: ai sở hữu `core/lifecycle`, `jobs/`, vỏ từng client (Story 0.8 và cả Epic 0 chưa có người sở hữu).
5. M3: máy chủ, tên miền, ai giữ khóa sao lưu (Story 0.16). Thêm: nơi để bản sao lưu ngoài máy chủ và công cụ mã hóa chưa ghi ở đâu (E:1136).
6. M5: công bố mã theo AGPL-3.0 hay mua giấy phép Ultralytics. Không chặn Epic 0; chặn huấn luyện ở Epic 3.

## Sửa trong Epic 0 trước khi giao story

- Thứ tự: 0.9 trước 0.7 (kiểm 426 cần setting phiên bản tối thiểu, E:785, E:848). Việc gửi thử FCM của 0.11 và client Dart của 0.6 cần `apps/mobile` của 0.14 (E:946, E:742, E:1045).
- Story 0.5 mâu thuẫn Story 0.8: 0.5 cấm mọi `@Transactional` ngoài lớp use case (E:703), 0.8 đòi hàm ghi của `core` dùng `MANDATORY` (E:821); kiến trúc chỉ giới hạn `@Transactional` thường (A:386). "Lớp use case" chưa có quy tắc đặt tên hay gói, ArchUnit không có gì để bắt.
- Story 0.5 thiếu một phần quy tắc kiến trúc trong test: tên DTO, `@SQLRestriction`/`@Where`/`@Filter`, `cascade=REMOVE`, `orphanRemoval`, `noRollbackFor`, sự kiện Spring, `Date`/`OffsetDateTime` (A:385-391, A:428).
- Story 0.10 tự mâu thuẫn: tiêu chí cần "ảnh đã gắn" (E:911) nhưng story ghi chưa có cột gắn (E:904).
- Story 0.7: mẫu test phạm vi dòng chưa có bảng có phạm vi để chạy (E:789-792, E:804). Tên bảng `user` là từ khóa của PostgreSQL; chưa chốt đổi tên hay đặt trong ngoặc kép (nhận định của agent, tài liệu không nêu).
- Story 0.8: "`settleGroup` là nơi duy nhất quyết định" (E:816) chưa kiểm được khi chưa có bảng `task`; điều kiện Completed còn mở (Story 8.6).
- Story 0.13, 0.14: "phiên thử" (E:1019, E:1058) chưa nói tạo bằng cách nào trước Epic 1. Rủi ro: cửa đăng nhập dành cho dev lọt lên `demo`.
- `core/routing` được liệt kê là khung cần có trước (E:265) nhưng chỉ xuất hiện ở Story 12.1.
- Story 0.4: bộ lọc chỉ-đọc bọc mọi GET (E:662); kiến trúc loại `/files` và `/health` (A:106, A:387).
- Chưa ghi ở đâu: gói gốc Java, `applicationId` Android, công cụ sinh client Dart và phiên bản.

## Epic 1 và 2 (đợt 2)

- Story 2.1 / FR-8: nội dung đồng ý thiếu "đơn vị thu gom chất thải nguy hại". P:1068 (§8.1) có, P:398 (FR-8) không; PRD tự lệch, story theo bản ngắn mà không ghi "Cần chốt".
- Story 2.3, 2.7 / FR-7: không có tiêu chí cho trường hợp bản đồ không tải được trong Mini App (P:182, P:387; E:1927-1930).
- Story 1.1: Loại phản ánh không có mã ổn định; nạp và thêm theo tên. Quy tắc phân luồng mặc định của Epic 12 trỏ tới Loại cụ thể.
- Story 1.9, 2.2, 2.7 so với 2.1: số điện thoại, ảnh và vị trí lên máy chủ trước bước đồng ý; từ chối đồng ý thì dữ liệu nằm lại tới khi dọn. PRD chỉ ghi "trước lần gửi đầu tiên" (P:394, P:1060).
- Ghi chú: Story 2.4 có một tiêu chí kiểm bảng `ai_analysis`, bảng này do Epic 3 tạo (E:1969, E:2206). Story 1.12 cho Admin thêm đơn vị bất kỳ, FR-5 ghi "chỉ có đơn vị đặt tại phường" (P:358).

## Thứ tự đợt (toàn bộ E, kiểm cơ học rồi đọc dòng "Cần:")

Tài liệu ghi chỉ Story 6.4 và 6.5 đi ngược đợt. Còn bốn chỗ nữa:

- Story 12.4 (đợt 4) cần Story 7.5 (đợt 5).
- Story 12.8 (đợt 4) cần Story 7.5 và 8.6 (đợt 5).
- Story 11.3 (đợt 5) cần Story 9.7, đẩy FCM (đợt 6).
- Story 9.4 (đợt 3) cần Epic 8 cho tiêu chí ảnh sau xử lý (đợt 5).
- FR-32 không nằm ở đợt nào trong bảng đợt; Story 9.1 ghi "làm đầu đợt 3".

## Điểm chung

- Chưa có tài liệu UX trong khi phần lớn story có màn hình ở ba client. Hành vi có trong FR và tiêu chí; bố cục, điều hướng, token giao diện chưa ghi ở đâu. Nên chạy `bmad-ux` trước Story 0.12 đến 0.14 (vỏ ba client).
- Sửa PRD và kiến trúc ngày 13/11 và 16/11 chưa qua review độc lập: mọi file review trong `reviews/` và thư mục PRD đều ngày 11/11.
- Spike S0 đến S10 chưa làm. S0 không có phương án dự phòng cho FR-1; Story 0.1 làm đầu tiên.
- 72 dòng "Cần chốt": Epic 0 không có dòng nào; Epic 1 có 13, Epic 2 có 7, Epic 3 có 12, Epic 4 có 6, Epic 5 có 1, Epic 6 có 3, Epic 7 có 1, Epic 8 có 2, Epic 9 có 6, Epic 10 có 5, Epic 11 có 1, Epic 12 có 15. Mỗi dòng đã ghi cách story đang hiểu, nên làm được; nhóm chốt theo đợt.
- Các dòng "Cần chốt" là mâu thuẫn thật giữa tài liệu, nên chốt trước đợt của nó: 8.6 và 12.4, 12.19 (điều kiện Completed, PRD viết khác nhau ở bốn chỗ); 12.13 và 9.12 (`GET /officer/hazard-groups` cho Cán bộ phường: FR-13 cho, AD-2 quy tắc 8 trả 403; hai story đang lệch nhau); 12.6 (FR-58 so với AD-18); 3.12 (FR-9 so với AD-11, AD-15); 7.2 (AD-2 so với FR-42); 12.14 (quy tắc mặc định gợi ý Trạm Y tế đúng lúc khóa giao việc); 4.1 (FR-13 so với FR-19); 4.5 và 9.1 (tách Phản ánh về Submitted, §4.1 không có chuyển này); 12.20 (tách Phản ánh khỏi Nhóm có Cờ có thể bỏ sót cảnh báo).

## Về file trạng thái

- Lệnh sinh chỉ nhận `epics.md`; không đưa `translations/epics.en.md`.
- Hai cảnh báo của script vô hại: tiêu đề `# WRMS - Epic Breakdown` (E:12) và `## Epic List` (E:413) không phải epic.
- Khóa story giữ dấu tiếng Việt (ví dụ `0-1-kiểm-chứng-đăng-nhập-zalo-trên-bản-development`); đây là cách script tạo khóa, validate chấp nhận.
- Thứ tự trong file theo số epic, không theo đợt. Story đầu tiên phải làm là 0.1.

## Cập nhật 20/11/2026: đã sửa Epic 0 trong epics.md (người dùng duyệt)

Chỉ sửa trong phần Epic 0 (dòng 554 đến khoảng 1200). Không đổi số story, nên `sprint-status.yaml` vẫn khớp (`in_sync: true`, `valid: true`). Số dòng "Cần chốt" tăng từ 72 lên 79 (thêm ở Story 0.4, 0.5, 0.6, 0.7, 0.13, 0.14, 0.16). Bản trước khi sửa: `scratchpad/epics.before-epic0-fix.md` của phiên này (ngoài repo, có thể bị dọn). `translations/epics.en.md` CHƯA sửa theo, nên bản dịch đang lệch Epic 0.

- Thứ tự: tiêu chí 426 chuyển từ Story 0.7 sang 0.9; Story 0.6 chỉ sinh client Dart, biên dịch thuộc 0.14; thử FCM ở 0.11 dùng app thử nếu 0.14 chưa có. Làm theo số story là đúng thứ tự phụ thuộc.
- Story 0.5: tiêu chí `@Transactional` viết lại theo AD-27 quy tắc 4 (kiểu `MANDATORY` qua được); thêm các quy tắc còn thiếu của AD-27 quy tắc 3, 4, 9 và quy tắc DTO.
- Story 0.10: bỏ "ảnh đã gắn"; kiểm hàm của `core/storage` bằng dòng tạo trong test.
- Story 0.7: thêm route phiên thử `POST /auth/dev-session` chỉ có ở `local` (đang là "Cần chốt"); mẫu test phạm vi chạy trên bảng thử.
- Story 0.8: `settleGroup` là khung; quy tắc ở Story 7.5 và 8.6.
- Ghi M4, M6 vào Story 0.1, 0.2, 0.3, 0.13, 0.14; ghi rõ M1 ở 0.4.
- Chưa sửa (ngoài Epic 0): bốn story đi ngược đợt (12.4, 12.8, 11.3, 9.4), bốn điểm của Epic 1 và 2, dòng 265 của Requirements Inventory vẫn liệt kê `core/routing` là khung cần có trước. (Đã sửa ở lượt dưới.)

## Cập nhật 20/11/2026, lượt 2: đã sửa thứ tự đợt và Epic 1, 2 trong epics.md (người dùng duyệt)

Không đổi số hay tên story; `sprint-status.yaml` vẫn `in_sync: true`, `valid: true`. Số dòng "Cần chốt" vẫn 79; các mục mới nằm trong dòng đã có của Story 1.1, 1.12, 2.1, 2.3, 2.7. Bản trước lượt này: `scratchpad/epics.before-wave-fix.md` của phiên này (ngoài repo). `translations/epics.en.md` vẫn CHƯA sửa theo.

Thứ tự đợt (mục "Thứ tự làm và phụ thuộc"):

- Đợt 3: phần Người dân của Epic 9 ghi rõ là Story 9.1 đến 9.3, thêm FR-32.
- Đợt 4: phần phân luồng của Epic 12 là Story 12.1 đến 12.7; FR-56 rời đợt 4.
- Đợt 5: thêm Story 12.8 (FR-56) và Story 9.4, cả hai làm sau Story 8.6.
- Thêm bảng thứ hai cho bốn story cần story ở đợt sau: 9.4 (đợt 5), 12.4 (đợt 4; tiêu chí Received sang In Progress kiểm sau 7.5; Completed kiểm ở 8.6), 12.8 (đợt 5), 11.3 (đợt 5; tiêu chí đẩy FCM kiểm sau 9.7). Dòng "Yêu cầu" của bốn story và lời dẫn Epic 9, Epic 12 ghi cùng nội dung.
- Bỏ câu "chỉ hai story của Epic 6 đi ngược đợt" vì không đúng (Story 1.5 cũng có một tiêu chí kiểm ở đợt 3).
- Dòng 265: `core/routing` ở Epic 0 chỉ là gói trống.

Epic 1 và 2:

- Story 1.1: `category` có mã cố định; nạp lại nhận ra dòng theo mã. Story 1.11: Loại do Admin thêm nhận mã backend tự sinh (thêm một tiêu chí). "Cần chốt" của 1.1: Story 12.1 nêu Loại bằng tên, chưa ghi quy tắc trỏ tới Loại bằng gì. Story 12.1 CHƯA sửa.
- Story 1.12: màn hình nhắc chỉ thêm đơn vị đặt tại phường; backend không chặn ("Cần chốt" 4).
- Story 2.1: nội dung đồng ý nêu cả đơn vị thu gom chất thải nguy hại, theo PRD §8.1 ("Cần chốt" 4). "Cần chốt" 5: số điện thoại, ảnh, token vị trí và bản đồ Google đi trước bước đồng ý; story giữ thứ tự, nhóm chốt.
- Story 2.3, 2.7: thêm tiêu chí khi bản đồ không tải được. Chưa có tọa độ thì không gửi được; đã có tọa độ GPS hoặc EXIF trong ranh giới thì cho gửi (đây là cách story hiểu, ghi ở "Cần chốt").
- Story 2.4: bỏ tiêu chí kiểm bảng `ai_analysis` (bảng do Story 3.1 tạo).

Rà độc lập (agent chỉ đọc) trên 23 đoạn sửa: các dẫn chiếu đều đúng; 3 thiếu sót và 3 điểm nhỏ, đã sửa 6 trên 6 (8 chỗ thay). 8 chỗ thay sau cùng chưa qua lượt rà thứ hai. Agent không lần từng tiêu chí của Story 9.1 đến 9.3, 11.1 đến 11.8, 12.5 đến 12.7 để tìm phụ thuộc ngầm; chỉ dựa vào dòng "Yêu cầu".

Còn nguyên: PRD tự lệch ở FR-8 so với §8.1 (PRD chưa sửa); các mâu thuẫn đã khai ở "Cần chốt" của Epic 3 đến 12; chưa có tài liệu UX.

## Cập nhật 20/11/2026, lượt 3: đã sửa translations/epics.en.md cho khớp epics.md (người dùng duyệt)

- Dịch 63 đoạn lệch (Epic 0 và lượt 2) sang bản tiếng Anh. Hai file giờ khớp từng dòng: dòng N của bản Anh ứng với dòng N+2 của bản Việt, từ dòng 13 của bản Việt trở đi; kiểm cơ học 0 chỗ lệch cấu trúc.
- Sửa thêm hai chỗ bản dịch lệch từ trước: một dòng trống thừa ở Story 12.7, và một mệnh đề không có trong bản Việt ở "To decide" (1) của Story 2.1 ("but no FR describes a screen for editing settings").
- Rà độc lập (agent chỉ đọc) trên 61 dải dòng đã sửa: 1 điểm nhỏ về số nhiều, đã sửa. Phần bản dịch ngoài 63 đoạn này KHÔNG được rà lại; có thể còn chỗ lệch từ trước.
- Bản dịch vẫn không dùng làm đầu vào cho sprint planning. Bản trước lượt này: `scratchpad/epics.en.before-sync.md` của phiên này (ngoài repo).

## Cập nhật 21/11/2026: commit, push và sprint 1 trên Jira

- Commit `9c04711` trên `develop` (epics.md, translations/epics.en.md, sprint-status.yaml), đã push lên origin cùng `a7c5693`. 21 file sửa dở khác của người dùng không nằm trong commit.
- Người dùng chốt sprint 1 = Story 0.1 đến 0.15, dài 2 tuần. Story 0.16, 0.17 và Epic 1 để sprint sau.
- Jira: site `duynhatvo05.atlassian.net`, project `SCRUM` (team-managed, board id 1). Project không có loại Story; story tạo bằng loại Task.
- Đã tạo Epic `SCRUM-11` ("Epic 0: Nền tảng và khung hệ thống") và 15 Task `SCRUM-12` đến `SCRUM-26` (Story 0.1 đến 0.15 theo đúng thứ tự), mô tả gồm đủ tiêu chí chấp nhận, dòng "Yêu cầu" và "Cần chốt". Chưa gán người.
- 15 Task nằm trong sprint có sẵn "SCRUM Sprint 1" (id 1), đã đặt 23/11 đến 06/12/2026 và mục tiêu sprint. Sprint CHƯA bắt đầu; "SCRUM Sprint 0" (id 2) vẫn đang chạy với 5 task cũ, không đụng tới.
- Chưa làm trên Jira: liên kết phụ thuộc giữa các Task (thứ tự phụ thuộc chỉ ghi trong mô tả), story point, sub-task.
