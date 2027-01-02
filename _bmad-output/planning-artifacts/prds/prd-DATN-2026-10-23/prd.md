---
title: "PRD: WRMS"
status: final
created: 2026-10-23
updated: 2026-12-29
---

# PRD: WRMS – Hệ thống tiếp nhận, phân công và xử lý phản ánh rác thải của người dân tại phường Hòa Xuân

## 0. Mục đích tài liệu

PRD này dành cho nhóm 5 sinh viên SEP490, giảng viên hướng dẫn (GVHD) và các bước tiếp theo trong chuỗi BMad: thiết kế UX (`bmad-ux`), kiến trúc (`bmad-architecture`), epic và story (`bmad-create-epics-and-stories`). PRD dựa trên product brief đã chốt ngày 23/10/2026 và không lặp lại phần lập luận của brief:

- Brief: `_bmad-output/planning-artifacts/briefs/brief-DATN-2026-10-23/brief.md`
- Addendum của brief (actor, trạng thái, 16 quyết định nghiệp vụ, kế hoạch dữ liệu): `.../brief-DATN-2026-10-23/addendum.md`
- Doc [WRMS – Tóm tắt nghiệp vụ](https://claude.ai/artifact/TCo4PkJ8LG8kGYh2rBBog2) (11 nhóm nghiệp vụ, bảng điểm đã chốt)
- Đơn đăng ký đề tài: `.../brief-DATN-2026-10-23/inputs/SP27_WRMS_Dang_ky_de_tai.txt`. Khi có mâu thuẫn, brief, addendum của brief và doc Tóm tắt nghiệp vụ được ưu tiên hơn đơn đăng ký. Ngoại lệ từ 13/11/2026: sáu điểm ở `chot-2026-10-29.md` mục 8 và phân quyền ở mục 9 theo đơn đăng ký bản 12/11/2026. Bản 12/11/2026 là Google Doc nhóm nộp trường; file `.txt` ở trên là bản cũ.

Cách đọc:

- Thuật ngữ ở §4 là bắt buộc. Mọi FR, UJ, SM dùng đúng các thuật ngữ đó.
- Tính năng ở §5 xếp theo 12 nhóm nghiệp vụ, mỗi nhóm là một epic trên Jira. FR đánh số toàn cục, từ FR-1 đến FR-64. Các FR thêm sau bản nháp đầu (FR-42 trở đi) mang số nối tiếp và nằm trong nhóm nghiệp vụ của chúng, để giữ ID ổn định. ID đã bỏ không dùng lại.
- **Sửa ngày 29/10/2026** theo `chot-2026-10-29.md` (quyết định 2, 3, 5, 12 đến 15) và `de-xuat-phan-luong-2026-10-29.md`:
  - WRMS chỉ tiếp nhận và điều phối trong phường. Bỏ FR-46 (Danh bạ cơ quan), FR-47 (phân loại chờ chuyển), FR-48 (Phiếu chuyển), FR-49 (Phản hồi của cơ quan), trạng thái Transferred và mẫu PC-01. Việc vượt thẩm quyền do phường tự chuyển lên cấp trên, ngoài hệ thống; trong WRMS chỉ còn đóng Nhóm với lý do "Ngoài thẩm quyền" (FR-56, trạng thái Closed).
  - Chất thải nguy hại: giữ Cờ, Cảnh báo đỏ, khóa giao việc (FR-50 đến FR-53). Bỏ Hồ sơ nguy hại 5 bước (FR-54), BB-01, BB-02. FR-55 rút gọn thành một bước kết thúc xử lý nguy hại.
  - Thêm phân luồng: Đơn vị xử lý (FR-5 sửa), bảng quy tắc phân luồng (FR-57), gợi ý phân luồng (FR-58). Một Nhóm có nhiều Nhiệm vụ song song, mỗi Đơn vị xử lý một Nhiệm vụ (§4). Công an phường ở chế độ phối hợp ngoài hệ thống (FR-59).
  - Hạn chót mặc định theo QĐ 132/2026/QĐ-CTUBND của Đà Nẵng (FR-23).
  - Bản trước khi sửa: `prd.bak-truoc-phan-luong.md`.
- **Sửa ngày 02/11/2026** theo `chot-2026-10-29.md` (quyết định 8 và 16) để khớp nền tảng:
  - Người dân dùng **Zalo Mini App** (không còn app mobile chung). Cán bộ phòng ban dùng **app mobile riêng**. Cán bộ phường, Lãnh đạo, Admin dùng web.
  - Bỏ lấy vị trí từ EXIF (FR-7): `chooseImage` của Zalo không trả EXIF.
  - Việc kiến trúc phải chốt cho app mobile: `chot-2026-10-29.md` mục 6 (A1 đến A7).
  - Lúc đó chưa sửa đăng ký và định danh Người dân qua tài khoản Zalo (FR-1, FR-2); đã sửa ngày 11/11/2026.
  - Bản trước khi sửa: `prd.bak-truoc-app-mobile.md`.
- **Sửa ngày 11/11/2026** để đưa nốt bốn quyết định ngày 29/10 trong `chot-2026-10-29.md` mà hai lần sửa trước chưa áp:
  - Quyết định 1: phạm vi thu hẹp về môi trường sống, 5 Lĩnh vực (§1, §4, FR-4, §9, §10.1). Bỏ vỉa hè, đường, đèn chiếu sáng. UJ-1, UJ-4, UJ-6 đổi ví dụ.
  - Quyết định 4: AI đọc nội dung ảnh chỉ cho hai Lĩnh vực Rác và vệ sinh môi trường, Thoát nước và vệ sinh khu dân cư. Ba Lĩnh vực còn lại dùng Loại phản ánh và từ khóa. Thêm bảng phạm vi AI theo Lĩnh vực ở §5.3 và FR-60 (Nhãn ảnh); sửa FR-10, FR-57, FR-58.
  - Quyết định 6: thêm vai trò Lãnh đạo, chỉ xem (§3.1, §4, FR-61, NFR-4, UJ-10).
  - Quyết định 7: theo dõi Người nhận qua ba mốc đã đọc, đã xử lý, đã trả lời công dân (FR-62), và nhắc khi Nhiệm vụ chưa được đọc (FR-63).
  - Bốn quyết định này ghi rất ngắn. Chỗ PRD phải tự diễn giải mang thẻ `[ASSUMPTION]` và có dòng ở §14 (câu 30 đến 33).
  - Bản trước khi sửa: commit `242eb33` trong git.
- **Chốt ngày 11/11/2026** (người dùng trả lời 12 câu nhóm tự quyết; bảng ở §14.1):
  - Người dân định danh bằng tài khoản Zalo, không mật khẩu, không SMS (FR-1, FR-2 viết lại). App mobile làm Android trước (NFR-7).
  - Khu vực là ba địa bàn cũ; ranh giới là một file GeoJSON nhóm tự dựng (§4, FR-7).
  - Cán bộ phường chụp ảnh hiện trường bằng web trên điện thoại (NFR-7). Ảnh bắt buộc với mọi Loại phản ánh (FR-6). Không làm mờ mặt, biển số trong v1 (§8.1).
  - AI ảnh cho thoát nước chỉ gồm Nhãn ảnh và so ảnh khi Gom nhóm (§5.3). Giữ trạng thái Cancelled, dùng SM-3 và SM-4, không mở lại phản ánh đã Completed. Theo hướng mặc định ở §2.1.
- **Sửa ngày 13/11/2026** theo `chot-2026-10-29.md` mục 8 (quyết định 25 đến 30): sáu điểm lệch với đơn đăng ký bản 12/11/2026 được sửa theo đơn.
  - Người dân đăng ký tài khoản trước khi gửi phản ánh; vẫn định danh bằng Zalo, không mật khẩu (FR-1).
  - Vị trí lấy từ GPS, EXIF của ảnh khi có, hoặc ghim trên bản đồ (FR-7). Thay dòng "Bỏ lấy vị trí từ EXIF" ngày 02/11.
  - So ảnh khi Gom nhóm chạy cho cả 5 Lĩnh vực (§4, §5.3, FR-10, RQ-3, SM-R2). Nhãn ảnh và Mức gợi ý giữ phạm vi cũ.
  - Model: CLIP cho Sàng lọc và Nhãn ảnh, YOLOv8n cho nhận diện loại rác (§6, §8.2). Map Service là Google Maps Platform (§4; đã thay ngày 29/12/2026).
  - App mobile viết bằng Flutter: chỉ đổi ở kiến trúc, vì PRD không nêu công nghệ của app mobile.
  - Việc còn mở: §14, câu 34 đến 36. Bản trước khi sửa: commit `a7c5693` trong git.
- **Sửa ngày 13/11/2026 (phân quyền)** theo `chot-2026-10-29.md` mục 9 (quyết định 31 đến 33): phân quyền theo đơn đăng ký.
  - Admin duyệt Hàng chờ, tiếp nhận và chuyển Nhóm cho Cán bộ phường, xem toàn phường, và vẫn quản trị hệ thống (§4, §5.4, FR-36 đến FR-38, FR-41, NFR-4, §8.1). Trước đó Admin chỉ quản trị và không đọc phản ánh.
  - Cán bộ phường chỉ thấy và xử lý các Nhóm Admin chuyển cho mình (FR-18, FR-19, NFR-4).
  - Cờ nguy hại và đóng "Ngoài thẩm quyền": Admin xử lý khi Nhóm ở Submitted, Cán bộ phụ trách xử lý sau khi Nhóm được chuyển (§4.1, FR-51, FR-52, FR-56).
  - Giữ vai trò Lãnh đạo chỉ xem và hai trạng thái Rejected, Closed.
  - UJ-2, UJ-6, UJ-8, UJ-9 đổi người thao tác. Việc còn mở: §14, câu 46, 47. Bản trước khi sửa: commit `a7c5693` trong git.
- **Sửa ngày 16/11/2026** sau review PRD với kiến trúc, theo `chot-2026-10-29.md` mục 10 (quyết định 37 và 36): sửa PRD cho khớp kiến trúc ở hai chỗ.
  - Người dân không có thông báo đẩy ở v1, chỉ có danh sách thông báo trong Mini App (§4 Notification Service, UJ-1, FR-32, SM-4).
  - Nội dung đồng ý nêu đúng việc tọa độ đi tới Map Service (FR-8, §8.1).
  - Bản trước khi sửa: cây làm việc ngày 13/11/2026 (chưa commit, nằm trên commit `a7c5693`). Chưa qua vòng kiểm lại độc lập. Không thêm hay đổi thẻ `[ASSUMPTION]` nào trong PRD nên §15 không đổi.
- **Sửa ngày 23/12/2026** theo `chot-2026-10-29.md` mục 13 (quyết định 51 đến 53), trả lời hai câu "Cần chốt" của Story 4.1:
  - Hàng chờ gồm Nhóm ở Submitted và Nhóm đã chuyển còn việc chỉ Admin làm (Ảnh bị gắn cờ chưa quyết định, Cán bộ phụ trách bị khóa); Nhóm đích của Đề xuất gom không có dòng riêng (§4).
  - Nhóm ở Submitted chưa có Mức cuối; Mức cuối chỉ hiện ở dòng của Nhóm đã chuyển (FR-13, FR-19). Số Nhóm Admin thấy trên web là số Nhóm ở Submitted (FR-34).
  - Quyết định 54 (màn đầu của Admin) và cách chia khu của Hàng chờ thuộc UX, không sửa PRD. Không thêm hay đổi thẻ `[ASSUMPTION]` nào nên §15 không đổi. Bản trước khi sửa: commit `95be4e6` trong git.
- **Sửa ngày 24/12/2026** theo `chot-2026-10-29.md` mục 14 (quyết định 56 đến 60) và `sprint-change-proposal-2026-12-24.md`:
  - Việc dọn rác do Công ty môi trường của thành phố làm. Đơn vị này ở ngoài phường, không có tài khoản, không nhận Nhiệm vụ. Cán bộ phòng ban gọi họ, rồi ra hiện trường chụp Minh chứng (§2, §4, §5.6, §9).
  - Bỏ Nhóm xử lý và Trưởng nhóm. FR-24 đổi thành "Ghi Người đi cùng": Người nhận ghi đồng nghiệp cùng Đơn vị lúc nộp Minh chứng; Người đi cùng chỉ nhận thông báo On Hold. FR-24 chuyển từ §5.6 sang §5.8, đặt sau FR-29, giữ số. Sửa theo: §4, FR-3, FR-23, FR-29, FR-33, FR-37, FR-39, FR-42, FR-43, FR-51, FR-62, NFR-4, §10.3.
  - Thêm FR-64: Mốc đã báo Công ty môi trường, kèm nút gọi dùng một số điện thoại chung trong cấu hình. Cảnh báo On Hold thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" (FR-33, FR-42).
  - UJ-2, UJ-3, UJ-9, UJ-10 sửa theo. §11 thêm thay đổi 7 so với đơn đăng ký. §14 sửa câu 2 và 14; §14.1 thêm câu 2 (một phần), 48, 49. §15 sửa mục FR-62, thay mục FR-24, thêm hai mục FR-64. Bản trước khi sửa: commit `806db77` trong git.
- **Sửa ngày 29/12/2026** theo `chot-2026-10-29.md` mục 16 (quyết định 63) và `sprint-change-proposal-2026-12-29.md`: không lấy được Google Maps API, nên Map Service đổi sang MapLibre với dữ liệu bản đồ tự host và VietMap để đổi tọa độ sang địa chỉ (§4). Sửa theo: FR-8, §8.1, §11 (thay đổi 8), §13, §14 câu 14 và 35, §14.1 câu 38 và 50.
- **Sửa ngày 29/12/2026 (chốt trên Jira ngày 24/12)** theo `chot-2026-10-29.md` mục 17 (quyết định 64 đến 66): Người dân nhập được vị trí bằng chữ khi không có GPS và EXIF (§4, FR-7, FR-8, NFR-8, §8.1, §14 câu 35, §14.1 câu 51); mô tả tối đa 300 từ và bản nháp giữ tối đa 24 giờ (FR-6, NFR-10, §14.1 câu 52); các trường của hồ sơ cá nhân (FR-2, §14.1 câu 53). Vị trí nhập tay được ẩn và xóa như tọa độ (FR-41, §8.1).
- `[ASSUMPTION: …]` đánh dấu chỗ PRD tự suy ra, chưa ai xác nhận. Tất cả có trong Chỉ mục giả định ở §15, chia theo người cần xác nhận. `[NOTE FOR PM: …]` đánh dấu điểm căng cần nhóm quyết định; mỗi điểm có một dòng ở §14. Thẻ giữ tiếng Anh để công cụ ở bước sau tìm được.
- `[CXM-1]` đến `[CXM-4]` đánh dấu yêu cầu phụ thuộc vào câu trả lời của UBND phường cho bốn câu ở mục "Cần xác minh với phường" của brief. Xem §2.

## 1. Tầm nhìn (v1)

WRMS là công cụ để UBND phường Hòa Xuân xử lý phản ánh hiện trường của người dân, từ lúc người dân gửi qua app đến lúc cán bộ phường nghiệm thu xong. Người dân chụp ảnh rác đổ trộm, cống nghẹt, nước thải, khói đốt rác hay nơi phát tiếng ồn, gửi kèm vị trí, và biết phản ánh của mình đang ở bước nào. Admin của phường duyệt phản ánh mới và chuyển cho cán bộ phường phù hợp. Cán bộ phường đặt mức ưu tiên, giao việc có hạn chót cho cán bộ phòng ban, rồi nghiệm thu bằng ảnh trước và sau. Lãnh đạo phường xem được mọi phản ánh và biết việc nào đang chậm.

Phạm vi v1 là phản ánh về môi trường sống, gồm 5 Lĩnh vực: Rác và vệ sinh môi trường; Ô nhiễm nguồn nước; Không khí và mùi hôi; Tiếng ồn; Thoát nước và vệ sinh khu dân cư. Vỉa hè, đường và đèn chiếu sáng nằm ngoài phạm vi (quyết định 1 ngày 29/10/2026, theo mentor).

Luận điểm của sản phẩm: với các phản ánh đi qua app WRMS, cán bộ phường bỏ được ba việc làm tay. Một là gom các phản ánh trùng một hiện trường. Hai là đôn đốc việc bằng miệng. Ba là khép kín vòng báo lại kết quả; hiện chưa rõ ai báo lại, báo cho ai, và người dân có biết không `[CXM-3]`. WRMS không phải thêm một kênh báo. Đà Nẵng đã có Góp ý Đà Nẵng, tổng đài 1022 và Zalo, và WRMS không thay hay nhận phản ánh từ các kênh đó. WRMS cũng không có lợi thế công nghệ độc quyền. Lợi thế dự kiến là thiết kế sát quy trình của một phường cụ thể, và điều này chỉ đúng sau khi nhóm làm việc với phường.

Luận điểm này hiện là giả thuyết. Nhóm chưa làm việc với UBND phường, và dự án mới là ý tưởng chờ phường duyệt. Phần AI chấm mức ưu tiên từ ảnh cho Lĩnh vực Rác và vệ sinh môi trường là phần nghiên cứu của đồ án, chưa phải nhu cầu phường đã xác nhận. Mục tiêu của nhóm không dừng ở bảo vệ đồ án: nhóm muốn UBND phường thật sự dùng WRMS sau khi bảo vệ, và điều đó kéo theo câu hỏi ai vận hành sau 04/2027 (§11).

Mục này chỉ mô tả sản phẩm v1. Tầm nhìn dài hạn chưa xác định; nhóm bổ sung sau buổi làm việc với phường.

## 2. Điều kiện để phạm vi đứng vững: bốn câu cần xác minh

Trước 01/01/2027 nhóm cần một buổi làm việc với UBND phường Hòa Xuân để trả lời bốn câu dưới đây (theo brief). Bảng ghi giả định PRD đang dùng, điều phải đổi nếu câu trả lời khác, và các yêu cầu mang nhãn tương ứng.

| Nhãn | Câu hỏi | Giả định PRD đang dùng | Nếu câu trả lời khác | Yêu cầu mang nhãn |
| --- | --- | --- | --- | --- |
| CXM-1 | Lượng phản ánh mỗi tháng, qua kênh nào, bao nhiêu phản ánh trùng | Đủ phản ánh trùng để gom nhóm và xếp ưu tiên có ích cho phường. Ước lượng thô từ số liệu 1022 cho thấy chỉ khoảng 9 phản ánh mỗi tháng cho mỗi đơn vị cấp xã | Nếu lượng thấp như ước lượng: gom nhóm và chấm ưu tiên chỉ còn giá trị nghiên cứu; bản đồ điểm nóng và dashboard ít dữ liệu; mục tiêu SM phải hạ; nên xem lại thứ tự cắt giảm ở §10.3 | §3.1, FR-10, FR-11, FR-13, FR-14, FR-36, FR-37, NFR-3, SM-1, SM-2, SM-R4 |
| CXM-2 | Ai xử lý ngoài hiện trường theo từng lĩnh vực | Các Đơn vị xử lý của phường (FR-5): Phòng Kinh tế, Hạ tầng và Đô thị chủ trì mọi phản ánh môi trường; Trung tâm Cung ứng dịch vụ sự nghiệp công cử người ra hiện trường; Trạm Y tế, Phòng Văn hóa - Xã hội phối hợp theo bảng quy tắc phân luồng (FR-57). Công an phường không thuộc UBND, chỉ phối hợp ngoài hệ thống (FR-59). Việc vượt thẩm quyền phường do phường tự chuyển lên cấp trên, ngoài hệ thống; WRMS chỉ đóng Nhóm "Ngoài thẩm quyền" (FR-56). Riêng việc dọn rác: Công ty môi trường của thành phố dọn; Cán bộ phòng ban gọi họ, rồi ra hiện trường chụp Minh chứng sau khi dọn xong (người dùng nêu ngày 23/12/2026, chờ phường xác nhận) | Nếu Trung tâm Cung ứng không ra hiện trường: bỏ các dòng "luôn luôn" trong bảng quy tắc. Nếu Trạm Y tế hoặc Công an không dùng hệ thống: đặt chế độ phối hợp ngoài hệ thống cho đơn vị đó. Nếu phường muốn giao việc và theo dõi đơn vị ngoài phường: vẫn ngoài phạm vi (§9) | §3.2, §5.6, §5.7, FR-3, FR-5, FR-23 đến FR-30, FR-33, FR-39, FR-40, FR-42, FR-43, FR-56 đến FR-59, FR-62, FR-63, FR-64, SM-3, UJ-3, UJ-4, UJ-7, UJ-8, UJ-10, §9 |
| CXM-3 | Hiện nay ai báo lại kết quả, cho ai, bằng cách nào, người dân có biết không | Vòng xử lý chưa khép kín; người dân không biết kết quả | Nếu phường đã có cách báo lại ổn: giá trị của nghiệm thu bằng ảnh và tra cứu tiến độ giảm; SM-4, SM-5 không còn là kết quả chính | §1, §3.1, §5.8, FR-29, FR-30, FR-31, FR-32, SM-4, SM-5, UJ-1, UJ-5 |
| CXM-4 | Ai trong UBND phường dùng WRMS hằng ngày, phòng ban nào, bao nhiêu người; ai làm đầu mối tiếp nhận và giữ vai trò Admin, người đó có kiêm quản trị hệ thống không | Có một cán bộ UBND phường làm đầu mối tiếp nhận, giữ vai trò Admin và kiêm quản trị hệ thống; có một hoặc vài Cán bộ phường nhận phản ánh từ Admin (chốt 13/11/2026, theo đơn đăng ký) | Nếu phường chỉ có một người vừa tiếp nhận vừa điều phối: người đó cần hai tài khoản hoặc một tài khoản nhiều vai trò (§4 đang giả định mỗi tài khoản một vai trò). Nếu phường muốn tách người quản trị kỹ thuật khỏi người duyệt phản ánh: cần thêm một vai trò (§14, câu 46). Sinh viên không được giữ Admin trên dữ liệu thật, vì Admin đọc được dữ liệu cá nhân của người dân (§8.1); rủi ro vận hành sau 04/2027 tăng | §3.1, FR-2, FR-3, FR-4, FR-18, FR-22, FR-34, FR-61, NFR-3, NFR-4, §8.1, UJ-2, UJ-6, UJ-10, §11 |

### 2.1 Nếu chưa có câu trả lời hoặc phường không duyệt

UX và kiến trúc khởi động từ 01/01/2027 dù đã có buổi làm việc với phường hay chưa. Hướng mặc định dưới đây do PRD đề xuất; nhóm chấp nhận ngày 11/11/2026 (§14.1, câu 15), còn chờ GVHD. `[ASSUMPTION: GVHD chấp nhận hướng mặc định này]`

- Nếu đến 01/01/2027 chưa có buổi làm việc: nhóm thiết kế theo cột "Giả định PRD đang dùng" ở bảng trên. Đơn vị xử lý, bảng quy tắc phân luồng, Hạn chót mặc định, Lĩnh vực, Loại phản ánh, Lĩnh vực thí điểm, mốc nhắc hạn, hạn đọc và số điện thoại Công ty môi trường nằm trong danh mục hoặc cấu hình, không viết cứng, để đổi được khi có câu trả lời.
- Sau một mốc nhất định thì không đổi phạm vi theo câu trả lời của phường nữa. `[NOTE FOR PM: nhóm và GVHD đặt mốc cuối được đổi phạm vi]`
- Nếu phường không duyệt thí điểm: nhóm vẫn xây phạm vi MVP ở §10.1, đánh giá phần nghiên cứu trên tập ảnh tự chụp (SM-R1 đến SM-R3), và demo trước hội đồng bằng dữ liệu mẫu và đóng vai. Các lựa chọn khác là thu hẹp về phần nghiên cứu, hoặc tìm phường khác.

### 2.2 Quyết định nghiệp vụ chờ phường xác nhận

Cả 16 quyết định nghiệp vụ trong addendum của brief do nhóm tự chốt, chưa có ý kiến của phường. Ba quyết định cần xác nhận nhất: quyết định 5, ai đặt Mức cuối (FR-19); quyết định 8, Hạn chót thay cho bảng SLA (FR-22, FR-23); quyết định 9, không có đơn vị phối hợp ngoài phường (FR-5). Các FR này ghi "chờ phường xác nhận".

Ngày 29/10/2026, theo mentor và người dùng (`chot-2026-10-29.md`, quyết định 2, 5, 12, 13): WRMS chỉ tiếp nhận và điều phối giữa các Đơn vị xử lý của phường, phân luồng bằng bảng quy tắc, một Nhóm có nhiều Nhiệm vụ song song. Quyết định 10 của brief ("không có Phòng ban xử lý mặc định") được thay. Việc vượt thẩm quyền phường do phường tự chuyển lên cấp trên, ngoài hệ thống; WRMS không lưu phiếu chuyển, không theo dõi kết quả ở cấp trên. Luồng chuyển cơ quan và Hồ sơ nguy hại thêm ngày 23/10 đã bỏ. `[NOTE FOR PM: báo GVHD cùng các thay đổi ở §11]`

Cũng theo `chot-2026-10-29.md`, đưa vào PRD ngày 11/11/2026: phạm vi thu hẹp về 5 Lĩnh vực môi trường sống (quyết định 1, mentor); AI đọc nội dung ảnh chỉ cho rác và thoát nước (quyết định 4, nhóm và mentor); vai trò Lãnh đạo chỉ xem (quyết định 6) và theo dõi người phụ trách qua ba mốc đã đọc, đã xử lý, đã trả lời công dân (quyết định 7). Quyết định 6 và 7 theo tin nhắn của phường qua anh Tài; cách PRD ánh xạ "người phụ trách" và ba mốc vào Nhiệm vụ và Nhóm phản ánh là diễn giải của nhóm, chờ phường xác nhận (§14, câu 32, 33).

## 3. Người dùng

### 3.1 Jobs To Be Done

- **Cán bộ phường (người dùng chính).** `[CXM-1]` `[CXM-3]` `[CXM-4]` Khi Admin chuyển cho tôi một nhóm phản ánh đã gom theo hiện trường, tôi muốn giao việc ngay mà không phải tự rà từng tin. Khi đã giao việc, tôi muốn biết việc nào sắp quá hạn mà không phải gọi điện hỏi. Khi việc xong, tôi muốn nghiệm thu bằng ảnh trước và sau, và để hệ thống báo kết quả cho người dân. Ba nhu cầu này là giả thuyết của brief, chưa được phường xác nhận. Mức gợi ý của AI là phần nghiên cứu; chưa biết cán bộ phường có cần không. Khi phản ánh vào, tôi muốn hệ thống gợi ý phòng nào chủ trì, đơn vị nào phối hợp, để tôi chỉ cần xác nhận. Khi phản ánh không thuộc thẩm quyền của phường, tôi muốn đóng nhanh và báo người dân; việc chuyển lên cấp trên tôi làm theo quy trình của phường. Khi hiện trường có chất thải nguy hại hoặc chất thải y tế, tôi muốn biết ngay, và hệ thống không cho tôi lỡ tay giao cán bộ đi dọn.
- **Cán bộ phòng ban.** Khi được giao việc, tôi muốn biết rõ việc gì, ở đâu, hạn chót khi nào, và nộp ảnh minh chứng ngay từ điện thoại ở hiện trường. Khi việc không đúng chuyên môn, tôi muốn từ chối kèm lý do thay vì bỏ ngỏ. Khi tới hiện trường mà thấy kim tiêm, hóa chất, pin hay ắc quy, tôi muốn báo ngay và dừng việc mà không bị tính trễ hạn.
- **Người dân.** Khi thấy một vấn đề ở nơi công cộng, tôi muốn báo trong vài phút bằng ảnh và vị trí, rồi biết phản ánh được xử lý tới đâu mà không phải hỏi lại. Nếu phản ánh ngoài thẩm quyền phường, tôi muốn được báo rõ để không chờ. Theo brief, vấn đề phía người dân có thể là không biết có kênh hoặc không tin phản ánh được xử lý, chưa chắc là thiếu kênh. Không ai trong nhóm từng gửi phản ánh hiện trường, và trước khi viết brief nhóm cho rằng chưa có kênh nào.
- **Admin (đầu mối tiếp nhận của UBND phường, kiêm quản trị hệ thống).** `[CXM-4]` Khi có phản ánh mới gửi qua app WRMS, tôi muốn thấy ngay các phản ánh đã gom theo hiện trường, loại phản ánh không hợp lệ, và chuyển phần còn lại cho đúng cán bộ phường. Tôi muốn nhìn được tình hình toàn phường trên bản đồ và dashboard. Tôi cũng tạo tài khoản cán bộ, quản lý danh mục và phòng ban. Chốt 13/11/2026 theo đơn đăng ký; trước đó Admin là người làm IT và không đụng vào nghiệp vụ xử lý phản ánh.
- **Lãnh đạo (Chủ tịch, Phó Chủ tịch UBND phường).** `[CXM-4]` Tôi muốn xem mọi phản ánh và biết việc nào đang chậm, ở đơn vị nào, người nhận việc đã đọc và xử lý chưa, mà không phải hỏi từng phòng. Tôi chỉ xem, không thao tác. Nhu cầu này theo tin nhắn của phường qua anh Tài (quyết định 6, 7 ngày 29/10); chưa có lãnh đạo nào kể lại cách họ theo dõi hiện nay.

### 3.2 Không phải người dùng (v1)

- Tình nguyện viên. Đã bỏ hẳn ngày 23/10; đơn đăng ký bản 12/11/2026 cũng đã bỏ (§11).
- Đơn vị cấp thành phố, cơ quan ngoài phường và Công an phường. `[CXM-2]` Họ không có tài khoản và không thao tác trên WRMS. Công an phường chỉ xuất hiện như Đơn vị xử lý ở chế độ phối hợp ngoài hệ thống (FR-59).
- Cán bộ tiếp nhận phản ánh của Góp ý Đà Nẵng, 1022, Zalo. WRMS không nhận phản ánh từ các kênh này.
- Người dân xem phản ánh của người khác. Không có hiển thị công khai (quyết định 10).

### 3.3 Hành trình chính

Các hành trình dưới đây dựng lại từ luồng 5 bước trong brief. Chưa có cán bộ phường thật kể lại một phiên làm việc, và nhân vật là hư cấu. `[ASSUMPTION: UJ-1 đến UJ-10 là hành trình giả định; cần kiểm lại sau buổi làm việc với phường]`

**UJ-1. Chị Lan báo một đống xà bần đổ trộm và biết nó đã được dọn.** `[CXM-3]`
Chị Lan bán hàng ở chợ. Chị đi ngang bãi đất trống gần nhà và thấy một đống xà bần lẫn nệm cũ mới đổ trộm. Chị đã có tài khoản Người dân. Chị mở app, chọn Lĩnh vực Rác và vệ sinh môi trường, loại "Đổ rác, xà bần trái phép", chụp hai ảnh, gõ một dòng mô tả. App lấy vị trí từ GPS và hiện ghim trên bản đồ để chị xác nhận. Chị đồng ý cho phường xử lý ảnh và vị trí, rồi gửi. App báo đã nhận ngay, không chờ AI. Hai ngày sau chị mở Mini App và thấy thông báo phản ánh chuyển In Progress, rồi Completed kèm ảnh hiện trường sau khi dọn. **Edge case:** chị gửi một ảnh chụp từ hôm qua khi GPS đang tắt; Mini App lấy vị trí từ EXIF của ảnh nếu ảnh còn EXIF, nếu không thì yêu cầu chị ghim vị trí trên bản đồ. Nếu vị trí nằm ngoài phường Hòa Xuân, app không cho gửi và giải thích lý do.
Realizes FR-1, FR-6, FR-7, FR-8, FR-31, FR-32, FR-44.

**UJ-2. Chị Hà duyệt hàng chờ buổi sáng và chuyển việc cho anh Minh.** `[CXM-4]`
Chị Hà là cán bộ UBND phường làm đầu mối tiếp nhận phản ánh, giữ tài khoản Admin. Đầu giờ sáng chị mở WRMS trên web. Hàng chờ có sáu nhóm phản ánh mới, sắp theo mức ưu tiên. Nhóm đầu có ba phản ánh về cùng đống xà bần, gồm phản ánh của chị Lan; AI gợi ý mức Cao vì phát hiện rác xây dựng và rác cồng kềnh (Mức gợi ý là phần nghiên cứu). Chị xem phản ánh đại diện và lướt hai phản ánh còn lại. Ở một nhóm khác, AI đề xuất gom hai phản ánh cống nghẹt cách nhau hai con hẻm; chị bác đề xuất gom. Một phản ánh loại "Rác tồn đọng" có ảnh chụp miệng cống ngập nước; hệ thống gợi ý đổi sang loại "Cống, mương tắc" theo Nhãn ảnh, và chị đồng ý. Một phản ánh có ảnh bị gắn cờ vì là ảnh chụp màn hình; chị từ chối kèm lý do. Với nhóm xà bần, chị tiếp nhận và chuyển cho anh Minh, cán bộ phường theo dõi mảng vệ sinh môi trường. Anh Minh nhận thông báo, mở nhóm, giữ mức Cao, rồi giao nhiệm vụ cho anh Tuấn, cán bộ phòng ban phụ trách địa bàn đó, hạn chót sau hai ngày. **Edge case:** AI Module lỗi lúc đêm; các phản ánh mới vẫn có trong hàng chờ với nhãn "chưa phân tích". Chị Hà vẫn duyệt và chuyển được, và anh Minh tự đặt mức ưu tiên.
Realizes FR-9, FR-10, FR-11, FR-12, FR-13, FR-14, FR-15, FR-16, FR-17, FR-18, FR-19, FR-23, FR-58, FR-60.

**UJ-3. Anh Tuấn báo Công ty môi trường dọn, chụp minh chứng và bị trả lại một lần.** `[CXM-2]`
Anh Tuấn là cán bộ một phòng ban của phường. Anh phụ trách cố định một địa bàn và làm việc ngoài hiện trường bằng điện thoại. Anh nhận thông báo có nhiệm vụ mới, mở app, xem ảnh, vị trí và hạn chót. Anh chấp nhận; phản ánh chuyển In Progress và chị Lan được báo. Anh bấm "Gọi Công ty môi trường" và báo họ đến dọn. Quay lại app, anh chọn "Đã báo"; mốc được ghi với kênh "gọi điện" và giờ hệ thống. Chiều hôm sau, 24 giờ trước hạn chót, app nhắc anh nhiệm vụ sắp quá hạn. Công ty môi trường dọn xong. Anh Tuấn cùng anh Nam, một đồng nghiệp cùng phòng, ra hiện trường. Anh Tuấn chụp ba ảnh sau xử lý, ghi anh Nam là Người đi cùng, rồi nộp minh chứng. Anh Minh xem và trả lại vì còn sót nệm cũ ở góc bãi. Anh Tuấn nhận thông báo kèm lý do. Anh gọi lại Công ty môi trường và ghi thêm một lần báo. Khi họ dọn nốt, anh ra chụp lại và nộp lại. Anh Nam không nhận thông báo nào, vì Nhiệm vụ không chuyển sang On Hold. **Edge case:** cấu hình chưa có số của Công ty môi trường, nên app không hiện nút gọi. Anh Tuấn gọi bằng danh bạ trong máy, rồi tự ghi mốc với kênh "gọi điện".
Realizes FR-24, FR-26, FR-29, FR-30, FR-33, FR-39, FR-42, FR-44, FR-64.

**UJ-4. Anh Tuấn từ chối một nhiệm vụ không đúng chuyên môn.** `[CXM-2]`
Anh Tuấn được giao thông một đoạn cống tắc. Đơn vị của anh không có xe hút bùn và thiết bị thông cống. Anh từ chối nhiệm vụ và ghi lý do. Anh Minh nhận thông báo, xét lý do, chấp nhận và giao lại cho cán bộ phòng ban khác. Anh Tuấn được báo kết quả xét. **Edge case:** nếu anh Minh không chấp nhận lý do, nhiệm vụ trở về anh Tuấn và anh phải tiếp tục.
Realizes FR-23, FR-25, FR-27, FR-28, FR-33, FR-34.

**UJ-5. Anh Minh nghiệm thu và cả ba người gửi đều được báo.** `[CXM-3]`
Anh Minh nhận thông báo có minh chứng nộp lại cho nhóm xà bần. Anh xem ảnh trước (từ các phản ánh) và ảnh sau (từ minh chứng) cạnh nhau, ghé hiện trường trên đường đi làm, rồi duyệt. Nhiệm vụ chuyển Approved, phản ánh chuyển Completed. Chị Lan và hai người gửi khác trong nhóm nhận thông báo kèm ảnh sau xử lý.
Realizes FR-30, FR-32, FR-34.

**UJ-6. Chị Hà thêm tài khoản cho cán bộ mới.** `[CXM-4]`
Chị Hà giữ tài khoản Admin nên cũng quản trị hệ thống. Một cán bộ phòng ban mới chuyển về; chị tạo tài khoản vai trò Cán bộ phòng ban, gán vào phòng ban, và giao thông tin đăng nhập ban đầu cho cán bộ đó. Cùng buổi, chị thêm một Loại phản ánh dưới Lĩnh vực Tiếng ồn theo đề nghị của anh Minh.
Realizes FR-2, FR-3, FR-4, FR-5.

**UJ-7. Anh Minh xử lý một nhiệm vụ quá hạn.** `[CXM-2]`
Anh Minh mở danh sách nhiệm vụ, lọc theo quá hạn. Một nhiệm vụ cống nghẹt giao cho chị Thu đã quá hạn một ngày mà vẫn ở Assigned: chị Thu chưa chấp nhận cũng chưa từ chối. Anh gọi không được, nên thu hồi nhiệm vụ kèm lý do và giao lại cho anh Tuấn với hạn chót mới. Chị Thu và anh Tuấn đều nhận thông báo. Người gửi không nhận thông báo vì trạng thái phản ánh không đổi.
Realizes FR-22, FR-23, FR-25, FR-40, FR-43.

**UJ-8. Chị Mai báo tiếng karaoke lúc nửa đêm, và anh Khoa báo cá chết hàng loạt trên sông.** `[CXM-2]`
Chị Mai ở gần một quán karaoke. 23 giờ 20 chị gửi phản ánh loại "Karaoke, loa kéo", mô tả "hát to quá nửa đêm". Sáng hôm sau chị Hà tiếp nhận Nhóm và chuyển cho anh Minh. Anh Minh mở Nhóm; hệ thống gợi ý Phòng Kinh tế, Hạ tầng và Đô thị chủ trì, Phòng Văn hóa - Xã hội phối hợp (lý do: loại "Karaoke, loa kéo"), và Công an phường phối hợp (lý do: gửi lúc 23:20, trong khung giờ đêm). Anh giữ nguyên gợi ý. Hệ thống tạo ba Nhiệm vụ: hai Nhiệm vụ giao cho cán bộ của hai phòng, mỗi Nhiệm vụ một Hạn chót mặc định 10 ngày làm việc; Nhiệm vụ của Công an ở chế độ phối hợp ngoài hệ thống. Anh gọi trực ban công an phường, rồi ghi "đã báo công an lúc 8:10". Ba ngày sau công an báo đã nhắc chủ quán; anh ghi kết quả và đóng Nhiệm vụ đó. Khi hai Nhiệm vụ còn lại được nghiệm thu, Nhóm sang Completed và chị Mai được báo. **Edge case:** anh Khoa gửi phản ánh loại "Nước sông, hồ đổi màu, cá chết": cá chết nổi dọc một đoạn sông dài. Khi duyệt Hàng chờ, chị Hà thấy việc này vượt thẩm quyền của phường. Chị đóng Nhóm với lý do "Ngoài thẩm quyền", ghi chú "đã báo tổng đài 1022 của thành phố". Anh Khoa nhận thông báo phản ánh ngoài thẩm quyền phường, kèm ghi chú đó. Phường tự theo dõi tiếp ngoài hệ thống.
Realizes FR-23, FR-31, FR-32, FR-56, FR-57, FR-58, FR-59.

**UJ-9. Cô Hoa báo bãi rác có kim tiêm và can hóa chất, và không cán bộ nào phải tự dọn.**
Cô Hoa dạy mầm non. Trên bãi đất trống cạnh trường có một đống rác mới đổ, trong đó cô thấy vài bơm kim tiêm và hai can nhựa dán nhãn hóa chất. Cô gửi phản ánh loại "Rác tồn đọng" và chụp từ xa theo lưu ý an toàn trên màn hình gửi. Vài phút sau, AI Module nhận diện chất thải y tế và chất thải nguy hại trong ảnh. Hệ thống gắn Cờ nguy hại chờ xác nhận và bật Cảnh báo đỏ trên web của Admin; Nhóm được ghim đầu Hàng chờ, và nút giao Nhiệm vụ bị khóa. Chị Hà xem ảnh, xác nhận Cờ và chọn anh Minh làm Cán bộ phụ trách; Nhóm được tiếp nhận. Cô Hoa nhận thông báo: hiện trường có dấu hiệu chất thải nguy hại, phường đang phối hợp đơn vị có chức năng, không tự tiếp xúc hay thu dọn. Anh Minh phối hợp với công an phường, tổ dân phố và đơn vị thu gom theo quy trình của phường, ngoài hệ thống. Khi đơn vị thu gom xong, anh ra hiện trường, chụp ảnh và ghi kết thúc xử lý nguy hại với kết luận "hiện trường sạch". Nhóm sang Completed; cô Hoa nhận ảnh sau xử lý. **Edge case 1:** AI không phát hiện, vì AI Module đang lỗi. Anh Tuấn được giao một đống xà bần. Anh ra xem hiện trường trước khi gọi Công ty môi trường, và thấy một túi kim tiêm. Anh bấm "Báo chất thải nguy hại" kèm ảnh. Nhiệm vụ chuyển On Hold, Hạn chót ngừng tính, Cảnh báo đỏ bật. Anh Minh xác nhận Cờ; Nhiệm vụ tự chuyển Cancelled với lý do "phát hiện chất thải nguy hại", và anh Tuấn được báo rời hiện trường. Sau khi phần nguy hại được thu gom, anh Minh ghi kết thúc xử lý nguy hại với kết luận "còn chất thải thông thường"; Cờ chuyển Đã xử lý, nút giao Nhiệm vụ mở lại, và anh giao cho anh Tuấn một Nhiệm vụ mới. Anh Tuấn báo Công ty môi trường đến dọn phần xà bần còn lại. **Edge case 2:** AI nhận nhầm chai nước rỗng là can hóa chất. Chị Hà xem lại ảnh và gỡ Cờ kèm lý do; Nhóm quay về luồng thường. **Edge case 3:** anh Tuấn đã báo Công ty môi trường đến dọn một bãi rác. Lúc đó anh đang ở trụ sở phường. Chị Hà gộp vào Nhóm một phản ánh mới. Phản ánh này có ảnh can hóa chất và đang có Cờ nguy hại chờ xác nhận. Nhiệm vụ của anh Tuấn chuyển sang On Hold. Anh nhận thông báo ưu tiên cao "Gọi ngay cho đơn vị đang dọn để dừng lại". Anh bấm nút gọi trên dải đỏ và báo họ dừng.
Realizes FR-6, FR-23, FR-31, FR-32, FR-33, FR-42, FR-43, FR-50, FR-51, FR-52, FR-53, FR-55, FR-64.

**UJ-10. Chị Phương xem việc chậm trước buổi giao ban.** `[CXM-4]` `[CXM-2]`
Chị Phương là Phó Chủ tịch UBND phường. Sáng thứ Hai, trước buổi giao ban, chị đăng nhập WRMS trên web bằng tài khoản Lãnh đạo và mở danh sách Nhiệm vụ. Mỗi dòng cho thấy Đơn vị xử lý, Người nhận, đã đọc lúc nào, đã xử lý chưa, và Hạn chót. Với việc dọn rác, dòng còn cho thấy đã báo Công ty môi trường lúc nào. Chị lọc theo "chưa đọc": một Nhiệm vụ cống tắc giao từ chiều thứ Sáu, Người nhận chưa mở dù hệ thống đã nhắc. Chị mở Nhóm phản ánh, xem ảnh và lịch sử, rồi nhắc Trưởng phòng trong buổi giao ban. Một Nhiệm vụ dọn rác khác đã được chấp nhận từ thứ Năm, nhưng mục đã báo vẫn hiện "—". Mốc này không bắt buộc, nên chị chỉ ghi lại để hỏi trong buổi giao ban. Chị không sửa được gì trên hệ thống: không có nút tiếp nhận, giao hay nghiệm thu. **Edge case:** chị mở một Nhóm đã Completed; chi tiết Nhóm ghi thời điểm hệ thống báo kết quả cho Người gửi.
Realizes FR-61, FR-62, FR-63, FR-64.

## 4. Thuật ngữ

Mọi phần còn lại của PRD dùng đúng các thuật ngữ này. Tên vai trò và trạng thái giữ tên tiếng Anh trong ngoặc để khớp addendum của brief và doc Tóm tắt nghiệp vụ.

**Vai trò và actor phụ**

- **Người dân (Resident)** — Cư dân đăng ký tài khoản bằng tài khoản Zalo của mình (FR-1), gửi phản ánh, theo dõi phản ánh của mình, bổ sung thông tin khi được yêu cầu. Dùng Zalo Mini App.
- **Cán bộ phường (Ward Officer)** — Cán bộ UBND phường nhận Nhóm phản ánh do Admin chuyển và xử lý tới khi xong: đặt Mức cuối, xác minh hiện trường, yêu cầu bổ sung, xác nhận gợi ý phân luồng, giao và thu hồi nhiệm vụ, xét lý do từ chối, kiểm tra hiện trường, nghiệm thu, đóng Nhóm ngoài thẩm quyền, xác nhận hoặc gỡ Cờ nguy hại, ghi kết thúc xử lý nguy hại. Chỉ thấy và chỉ thao tác trên các Nhóm mình là Cán bộ phụ trách, kể cả bản đồ điểm nóng, dashboard, thống kê; không thấy Hàng chờ. Trong PRD, mọi thao tác ghi cho "Cán bộ phường" đều hiểu là trên Nhóm mình phụ trách. Dùng web. Chốt 13/11/2026 theo đơn đăng ký; trước đó Cán bộ phường điều phối toàn bộ nghiệp vụ.
- **Cán bộ phụ trách** — Cán bộ phường mà Admin chuyển một Nhóm phản ánh tới (FR-16, FR-18). Nhận thông báo về các Nhiệm vụ của Nhóm đó và là đầu mối trả lời Người gửi.
- **Cán bộ phòng ban (Task Assignee)** — Cán bộ (công chức hoặc viên chức) của một Đơn vị xử lý trong phường, nhận nhiệm vụ và lo cho việc được xử lý ngoài hiện trường. Với việc dọn rác, Cán bộ phòng ban không tự dọn: gọi Công ty môi trường, rồi ra hiện trường chụp Minh chứng sau khi dọn xong. Mỗi cán bộ phụ trách cố định một địa bàn. Dùng app mobile riêng cho cán bộ (ngoài Zalo). Không có tình nguyện viên. Không thu gom, vận chuyển chất thải nguy hại; khi thấy dấu hiệu chất thải nguy hại tại hiện trường thì báo qua app (FR-51) và dừng việc.
- **Lãnh đạo (Ward Leader)** — Chủ tịch, Phó Chủ tịch UBND phường. Xem mọi Nhóm phản ánh, Nhiệm vụ, lịch sử, các mốc theo dõi Người nhận, bản đồ điểm nóng, dashboard, thống kê. Chỉ xem, không có thao tác nào làm đổi dữ liệu nghiệp vụ, danh mục hay cấu hình (FR-61). Dùng web. Thêm theo quyết định 6 ngày 29/10. Không liên quan tới "Leader" trong addendum, là trưởng nhóm sinh viên.
- **Admin** — Cán bộ UBND phường làm đầu mối tiếp nhận, kiêm quản trị hệ thống. Duyệt Hàng chờ: quyết định Ảnh bị gắn cờ, xác nhận hoặc bác Đề xuất gom, tách và gộp nhóm, sửa Loại phản ánh, từ chối, tiếp nhận và chuyển Nhóm cho Cán bộ phường phù hợp. Xem mọi Nhóm phản ánh, Nhiệm vụ, bản đồ điểm nóng, dashboard, thống kê của toàn phường. Quản trị tài khoản, danh mục, Đơn vị xử lý, bảng quy tắc phân luồng, mốc thời gian. Không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu. Dùng web. Chốt 13/11/2026 theo đơn đăng ký; trước đó Admin là người làm IT, chỉ quản trị hệ thống và không truy cập phản ánh.
- **Tài khoản** — Mỗi tài khoản có đúng một vai trò. `[ASSUMPTION: mỗi tài khoản một vai trò; xem lại nếu CXM-4 cho thấy một người giữ hai vai trò]`
- **AI Module** — Dịch vụ riêng, nằm ngoài ranh giới hệ thống, chạy khi có phản ánh mới: sàng lọc ảnh, gom nhóm, gợi ý mức ưu tiên, Nhãn ảnh để gợi ý sửa Loại phản ánh (FR-60). Thành phần nào chạy cho Lĩnh vực nào: bảng ở §5.3.
- **Notification Service** — Dịch vụ bên ngoài đẩy thông báo tới điện thoại của Cán bộ phòng ban. Ở v1 Người dân không được đẩy thông báo mà đọc thông báo trong Mini App (`chot-2026-10-29.md` quyết định 9); đẩy tới Người dân qua Zalo OA là hướng mở rộng sau.
- **Map Service** — Phần cung cấp bản đồ, ghim vị trí và chuyển tọa độ thành địa chỉ. Bản đồ dùng MapLibre với dữ liệu OpenStreetMap đặt trên máy chủ của hệ thống; việc chuyển tọa độ thành địa chỉ, và chuyển vị trí Người dân nhập bằng chữ thành tọa độ, dùng dịch vụ ngoài VietMap (chốt 29/12/2026, thay Google Maps Platform).
- **System Timer** — Tác vụ định kỳ trên server: nhắc Nhiệm vụ chưa đọc, nhắc sắp quá hạn, báo quá hạn, xóa dữ liệu hết hạn.

**Danh mục và tổ chức**

- **Lĩnh vực (Domain)** — Cấp 1 của danh mục. v1 có 5 Lĩnh vực môi trường sống (quyết định 1 ngày 29/10): Rác và vệ sinh môi trường; Ô nhiễm nguồn nước; Không khí và mùi hôi; Tiếng ồn; Thoát nước và vệ sinh khu dân cư. Tên đầy đủ, dùng trên đơn đăng ký và làm tên hiển thị mặc định (chốt 13/11/2026): Rác thải và vệ sinh môi trường; Ô nhiễm nguồn nước; Ô nhiễm không khí, khói bụi, mùi hôi; Ô nhiễm tiếng ồn; Thoát nước, tắc cống và vệ sinh khu dân cư. Phần còn lại của PRD dùng tên ngắn. Một Lĩnh vực có nhiều Loại phản ánh.
- **Loại phản ánh (Category)** — Cấp 2 của danh mục, thuộc đúng một Lĩnh vực. Danh sách mặc định ở FR-4.
- **Lĩnh vực thí điểm** — Lĩnh vực Rác và vệ sinh môi trường (PRD trước 11/11 gọi là Vệ sinh môi trường), là Lĩnh vực duy nhất có Mức gợi ý. Xác định bằng mã cố định trong cấu hình, không bật tắt qua giao diện.
- **Lĩnh vực có AI ảnh** — Hai Lĩnh vực mà AI Module nhận ra được hiện trường trong ảnh, tức có Nhãn ảnh riêng: Rác và vệ sinh môi trường, Thoát nước và vệ sinh khu dân cư (quyết định 4 ngày 29/10). Ba Lĩnh vực còn lại không có Nhãn ảnh riêng và không có Mức gợi ý; phân luồng của chúng chỉ dùng Loại phản ánh, từ khóa trong mô tả và giờ gửi. Sàng lọc và so ảnh khi Gom nhóm chạy cho cả 5 Lĩnh vực (sửa 13/11/2026, theo đơn đăng ký). Bảng ở §5.3.
- **Đơn vị xử lý** — Phòng chuyên môn, đơn vị sự nghiệp của UBND phường, hoặc Công an phường, nhận Nhiệm vụ (FR-5). Danh mục mặc định theo `de-xuat-phan-luong-2026-10-29.md`: Phòng Kinh tế, Hạ tầng và Đô thị; Phòng Văn hóa - Xã hội; Trung tâm Cung ứng dịch vụ sự nghiệp công; Trạm Y tế; Công an phường. Mỗi Đơn vị xử lý có chế độ "trong hệ thống" hoặc "phối hợp ngoài hệ thống". PRD trước 29/10 gọi là Phòng ban. `[ASSUMPTION: mỗi Cán bộ phòng ban thuộc đúng một Đơn vị xử lý]`
- **Công ty môi trường** — Công ty môi trường đô thị của thành phố, thu gom và dọn rác trên địa bàn phường. Đây là đơn vị ngoài phường: không có tài khoản, không nhận Nhiệm vụ trong WRMS (§3, §9). Cán bộ phòng ban gọi điện báo họ dọn.
- **Gợi ý phân luồng** — Kết quả của bảng quy tắc (FR-57): một Đơn vị chủ trì, không hoặc nhiều Đơn vị phối hợp, kèm lý do. Cán bộ phường xác nhận hoặc sửa (FR-58).
- **Đơn vị chủ trì** — Đơn vị xử lý mà Nhiệm vụ của nó quyết định nội dung trả lời Người gửi. Mỗi Nhóm có đúng một Đơn vị chủ trì khi đã giao việc.
- **Khu vực** — Đơn vị địa bàn dưới phường, gán cho Phản ánh lúc gửi, dùng cho thống kê và cho dữ liệu còn giữ của phản ánh bị từ chối. Có ba Khu vực, là ba địa bàn trước sáp nhập: Hòa Xuân, Hòa Châu, Hòa Phước (chốt 11/11/2026; §14.1, câu 6). Danh sách và ranh giới nằm trong cấu hình.

**Phản ánh**

- **Phản ánh** — Một lần Người dân gửi: một Loại phản ánh, mô tả, một hoặc nhiều ảnh, một vị trí. Thuộc đúng một Nhóm phản ánh.
- **Người gửi** — Người dân đã gửi một Phản ánh.
- **Nhóm phản ánh** — Tập một hoặc nhiều Phản ánh về cùng một hiện trường. Mọi Phản ánh thuộc đúng một Nhóm; phản ánh chưa gộp là nhóm một phần tử. Trạng thái phản ánh, Mức cuối và Nhiệm vụ gắn với Nhóm; mọi Phản ánh trong Nhóm cùng trạng thái.
- **Nhóm phản ánh đang mở** — Nhóm phản ánh ở Submitted, Received hoặc In Progress.
- **Đề xuất gom** — Liên kết chờ duyệt do AI Module tạo, nối một Phản ánh mới (vẫn ở nhóm một phần tử của nó) với một Nhóm phản ánh đang mở. Phản ánh chỉ vào Nhóm đó khi Admin xác nhận.
- **Hàng chờ** — Danh sách các Nhóm phản ánh ở Submitted, và các Nhóm ở Received hoặc In Progress còn việc chỉ Admin làm: có Ảnh bị gắn cờ chưa quyết định (FR-15), hoặc Cán bộ phụ trách bị khóa (FR-18). Phản ánh có Đề xuất gom chờ duyệt vẫn ở nhóm một phần tử ở Submitted nên đã nằm trong Hàng chờ; Nhóm đích không có dòng riêng (FR-13). Admin duyệt Hàng chờ; Cán bộ phường không thấy. Sửa 23/12/2026 (quyết định 51).
- **Phản ánh đại diện** — Phản ánh được hiển thị đầu tiên cho một Nhóm (brief gọi là "phản ánh rõ nhất").
- **Sàng lọc** — Bước AI Module đánh giá từng ảnh và gắn cờ ảnh có thể không hợp lệ.
- **Ảnh bị gắn cờ** — Ảnh mà Sàng lọc đánh dấu là có thể không hợp lệ, kèm lý do. Chỉ Admin quyết định ảnh đó có bị loại không.
- **Gom nhóm** — Bước AI Module tạo Đề xuất gom dựa trên vị trí, Loại phản ánh và ảnh. Ảnh được so ở cả 5 Lĩnh vực (FR-10; sửa 13/11/2026).
- **Nhãn ảnh** — Nhãn "rác" hoặc "thoát nước" AI Module gắn cho một ảnh khi nhận ra hiện trường thuộc một trong hai Lĩnh vực có AI ảnh (FR-60). Chỉ dùng để gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh (FR-58); không là điều kiện của bảng quy tắc phân luồng. Khác với nhãn "nguy hại", "y tế" ở FR-50.
- **Mức ưu tiên** — Một trong ba mức Thấp, Trung bình, Cao.
- **Mức gợi ý** — Mức ưu tiên do AI Module đề xuất, chỉ có ở Lĩnh vực thí điểm.
- **Mức cuối** — Mức ưu tiên do Cán bộ phường đặt, lưu riêng với Mức gợi ý, kèm người đặt và thời điểm.
- **Yêu cầu bổ sung** — Yêu cầu Cán bộ phường gửi cho Người gửi để bổ sung chữ hoặc ảnh vào chính Phản ánh của họ.
- **Xác minh hiện trường** — Việc Cán bộ phường kiểm tra hiện trường trước khi giao Nhiệm vụ, ghi kết quả vào Nhóm phản ánh (FR-20).
- **Kiểm tra hiện trường** — Việc Cán bộ phường kiểm tra hiện trường sau khi có Minh chứng, trước khi Nghiệm thu (FR-30).

**Nhiệm vụ**

- **Nhiệm vụ** — Phần việc Cán bộ phường giao cho một Đơn vị xử lý để xử lý một Nhóm phản ánh, có đúng một Người nhận (hoặc chế độ phối hợp ngoài hệ thống, FR-59) và một Hạn chót. Một Nhóm có nhiều Nhiệm vụ song song, nhưng mỗi Đơn vị xử lý có tối đa một Nhiệm vụ đang mở trong một Nhóm. `[ASSUMPTION: tối đa một Nhiệm vụ đang mở mỗi Đơn vị trong một Nhóm]` Nhóm Completed khi mọi Nhiệm vụ đã giao đều Approved hoặc đóng (Declined đã xét, Cancelled).
- **Nhiệm vụ đang mở** — Nhiệm vụ ở Assigned, Accepted, Submitted, Returned, On Hold, hoặc ở Declined mà Cán bộ phường chưa xét lý do.
- **Nhiệm vụ quá hạn** — Nhiệm vụ ở Assigned, Accepted hoặc Returned đã qua Hạn chót. Nhiệm vụ ở Submitted không bị tính quá hạn khi đang chờ Nghiệm thu. Nhiệm vụ ở On Hold không bị tính quá hạn.
- **Người nhận** — Người duy nhất thao tác trên Nhiệm vụ: Cán bộ phòng ban được giao (FR-23).
- **Người đi cùng** — Cán bộ phòng ban cùng Đơn vị, đã ra hiện trường cùng Người nhận. Người nhận ghi tên họ lúc nộp Minh chứng (FR-24). Người đi cùng không thao tác trên Nhiệm vụ, chỉ nhận thông báo khi Nhiệm vụ chuyển On Hold. Thay cho Nhóm xử lý và Trưởng nhóm (24/12/2026).
- **Hạn chót** — Thời điểm Cán bộ phường đặt khi giao Nhiệm vụ. Mặc định 10 ngày làm việc, 1 ngày làm việc nếu Mức cuối là Cao, theo QĐ 132/2026/QĐ-CTUBND của Đà Nẵng; cấu hình được, Cán bộ phường sửa được khi giao (quyết định 15 ngày 29/10). Thay cho bảng SLA (quyết định 8).
- **Minh chứng** — Ảnh sau xử lý (bắt buộc ít nhất một) và ghi chú do Người nhận nộp.
- **Nghiệm thu** — Quyết định cuối của Cán bộ phường về Minh chứng: duyệt hoặc trả lại làm lại kèm lý do.
- **Người phụ trách (cách gọi của phường)** — Trong yêu cầu của phường ngày 29/10, "người phụ trách" là người của phòng nhận việc. PRD hiểu đó là Người nhận của Nhiệm vụ, không phải Cán bộ phụ trách (Cán bộ phường phụ trách một Nhóm); đây là giả định ở FR-62, chờ phường xác nhận (§14, câu 32). PRD không dùng "người phụ trách" làm thuật ngữ riêng.
- **Mốc đã đọc** — Thời điểm Người nhận mở chi tiết Nhiệm vụ lần đầu trong app mobile (FR-62). Không dựa vào việc thông báo đẩy đã tới máy hay sự kiện xem tin của Zalo.
- **Mốc đã xử lý** — Thời điểm nộp Minh chứng gần nhất của một Nhiệm vụ đang ở Submitted hoặc Approved (FR-62).
- **Mốc đã báo Công ty môi trường** — Lần gần nhất Người nhận ghi là đã báo Công ty môi trường đến dọn, kèm kênh và ghi chú (FR-64). Không bắt buộc. Mốc này ghi việc của cán bộ, không phải tiến độ dọn.
- **Mốc đã trả lời công dân** — Thời điểm hệ thống gửi thông báo kết quả cho Người gửi khi Nhóm sang Completed hoặc Closed. Ghi trên Nhóm phản ánh, không trên Nhiệm vụ (FR-62).
- **Hạn đọc** — Khoảng thời gian kể từ lúc giao; quá khoảng này mà Nhiệm vụ chưa có Mốc đã đọc thì Người nhận được nhắc (FR-63). Đặt trong cấu hình. Khác với Hạn chót.

**Ngoài thẩm quyền và chất thải nguy hại (nhóm nghiệp vụ 12)**

- **Lý do đóng "Ngoài thẩm quyền"** — Cách Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách đóng một Nhóm không thuộc thẩm quyền phường (FR-56), kèm ghi chú tùy chọn. Phường tự chuyển lên cấp trên ngoài hệ thống.
- **Chất thải nguy hại** — Chất thải chứa yếu tố độc hại, phóng xạ, lây nhiễm, dễ cháy, dễ nổ, gây ăn mòn, gây ngộ độc hoặc có đặc tính nguy hại khác (khoản 20 Điều 3 Luật Bảo vệ môi trường 2020). Trong WRMS gồm cả chất thải y tế lây nhiễm (kim tiêm, bơm tiêm, bông băng dính máu), pin, ắc quy, bóng đèn huỳnh quang, hóa chất và bao bì hóa chất.
- **Cờ nguy hại** — Đánh dấu trên Nhóm phản ánh rằng hiện trường có thể có Chất thải nguy hại. Có bốn trạng thái: Chờ xác nhận, Đã xác nhận, Đã gỡ, Đã xử lý (§4.1). Nguồn: AI Module (FR-50), Người nhận báo từ hiện trường, Admin hoặc Cán bộ phụ trách gắn tay, hoặc gộp nhóm (FR-51).
- **Nhóm nguy hại** — Nhóm phản ánh có Cờ nguy hại ở Chờ xác nhận hoặc Đã xác nhận. Không giao được Nhiệm vụ nội bộ cho Nhóm nguy hại (FR-53).
- **Cảnh báo đỏ** — Cảnh báo mức cao nhất trên web của mọi tài khoản Admin không bị khóa và của Cán bộ phụ trách Nhóm đó, hiện theo trạng thái Cờ chứ không theo sự kiện: còn Nhóm có Cờ nguy hại Chờ xác nhận thì còn hiện, kể cả với người đăng nhập sau. Chỉ tắt khi Cờ được xác nhận hoặc gỡ, không tắt bằng "đã đọc" (FR-51).
- **Kết thúc xử lý nguy hại** — Bước Cán bộ phường ghi sau khi phần chất thải nguy hại đã được thu gom: ảnh hiện trường và kết luận "hiện trường sạch" hoặc "còn chất thải thông thường" (FR-55). Việc phối hợp thu gom do phường làm ngoài hệ thống.
- **Đơn vị có chức năng** — Cơ sở được cấp giấy phép môi trường có chức năng xử lý chất thải nguy hại; một trong hai đối tượng được vận chuyển chất thải nguy hại theo khoản 4 Điều 83 Luật Bảo vệ môi trường 2020. Không có trong WRMS; chỉ nhắc trong thông báo cho Người gửi.

### 4.1 Vòng đời

**Trạng thái phản ánh:** Submitted, Received, In Progress, Completed, Rejected, Closed. Trạng thái áp dụng cho cả Nhóm phản ánh, trừ Rejected áp dụng cho từng Phản ánh. Closed (Đóng, ngoài thẩm quyền phường) thay cho Transferred từ ngày 29/10/2026.

| Từ | Sang | Khi nào | Ai | FR |
| --- | --- | --- | --- | --- |
| – | Submitted | Người dân gửi phản ánh | Người dân | FR-6 |
| Submitted | Received | Admin tiếp nhận Nhóm phản ánh và chuyển cho một Cán bộ phường. Xác nhận Cờ nguy hại (FR-52) trên Nhóm ở Submitted cũng tiếp nhận Nhóm trước | Admin | FR-16, FR-18, FR-52 |
| Submitted | Received hoặc In Progress | Phản ánh được gộp vào một Nhóm đang ở trạng thái đó | Admin | FR-10, FR-14 |
| Submitted | Rejected | Admin từ chối một Phản ánh, kèm lý do. Trạng thái kết thúc | Admin | FR-17 |
| Received | In Progress | Một Nhiệm vụ bất kỳ của Nhóm sang Accepted: Người nhận chấp nhận, Cán bộ phường không chấp nhận lý do từ chối, hoặc Cán bộ phường ghi "đã báo" cho Nhiệm vụ phối hợp ngoài hệ thống | Người nhận, Cán bộ phường | FR-26, FR-28, FR-59 |
| Received | In Progress | Cán bộ phường xác nhận Cờ nguy hại (phường đang phối hợp xử lý) | Cán bộ phường | FR-52 |
| In Progress | Completed | Mọi Nhiệm vụ của Nhóm đã Approved hoặc đóng (Declined đã xét, Cancelled), có ít nhất một Nhiệm vụ Approved, và Nhóm không là Nhóm nguy hại | Cán bộ phường | FR-30, FR-59 |
| In Progress | Completed | Nhóm nguy hại: Cán bộ phường ghi Kết thúc xử lý nguy hại với kết luận "hiện trường sạch" và Nhóm không còn Nhiệm vụ đang mở | Cán bộ phường | FR-55 |
| Submitted, Received hoặc In Progress | Closed | Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách (Nhóm ở Received, In Progress) đóng Nhóm với lý do "Ngoài thẩm quyền". Nhóm không có Nhiệm vụ đang mở và không là Nhóm nguy hại. Trạng thái kết thúc | Admin, Cán bộ phường | FR-56 |

Closed là trạng thái kết thúc: phường tự chuyển lên cấp trên ngoài hệ thống và WRMS không theo dõi tiếp. Nếu phản ánh hóa ra thuộc thẩm quyền phường, Người dân gửi lại phản ánh mới. `[ASSUMPTION: Closed không mở lại được]`

Quy tắc chung về người thao tác (chốt 13/11/2026): Admin thao tác trên Nhóm ở Submitted; sau khi Nhóm được chuyển, Cán bộ phụ trách thao tác. Ba ngoại lệ luôn do Admin làm, kể cả với Nhóm đã chuyển: gom, tách, gộp nhóm (FR-14), chuyển lại quyền phụ trách (FR-18), và quyết định Ảnh bị gắn cờ (FR-15; chốt 22/11/2026). `[ASSUMPTION: Admin xử lý Cờ nguy hại và đóng ngoài thẩm quyền khi Nhóm ở Submitted; Cán bộ phụ trách xử lý sau khi chuyển]`

`[NOTE FOR PM: một Nhóm đã Received chỉ đóng được bằng giao Nhiệm vụ rồi Nghiệm thu, hoặc Closed khi ngoài thẩm quyền. Trường hợp Xác minh hiện trường cho thấy không còn gì để xử lý vẫn chưa có cách đóng; cán bộ phải giao một Nhiệm vụ hình thức. Cần hỏi phường trước khi thêm cách đóng khác.]`

**Trạng thái nhiệm vụ:** Assigned, Accepted, Declined, Submitted, Approved, Returned, Cancelled, On Hold. Để tránh nhầm với phản ánh, PRD luôn viết "phản ánh ở Submitted" hoặc "nhiệm vụ ở Submitted". Addendum của brief có sáu trạng thái; Cancelled (FR-43) và On Hold (Tạm dừng, FR-53) do PRD thêm. `[ASSUMPTION: thêm trạng thái Cancelled để thu hồi Nhiệm vụ]` `[ASSUMPTION: thêm trạng thái On Hold để dừng Nhiệm vụ khi nghi có chất thải nguy hại]`

Bảng dưới áp dụng cho Nhiệm vụ của Đơn vị xử lý ở chế độ trong hệ thống. Nhiệm vụ của Đơn vị ở chế độ phối hợp ngoài hệ thống đi đường rút gọn ở FR-59: Assigned, Accepted ("đã báo"), Approved ("đã ghi kết quả") hoặc Cancelled; Cán bộ phường thao tác thay.

| Từ | Sang | Khi nào | Ai | FR |
| --- | --- | --- | --- | --- |
| – | Assigned | Cán bộ phường giao Nhiệm vụ, thường từ Gợi ý phân luồng | Cán bộ phường | FR-23, FR-25, FR-58 |
| Assigned | Accepted | Người nhận chấp nhận | Người nhận | FR-26 |
| Assigned | Declined | Người nhận từ chối kèm lý do. Nhiệm vụ vẫn đang mở cho đến khi được xét | Người nhận | FR-27 |
| Declined | Accepted | Cán bộ phường không chấp nhận lý do; Người nhận phải tiếp tục | Cán bộ phường | FR-28 |
| Declined | (đóng, giữ Declined) | Cán bộ phường chấp nhận lý do. Cán bộ phường giao Nhiệm vụ mới cho người khác hoặc Đơn vị khác | Cán bộ phường | FR-28, FR-25 |
| Accepted hoặc Returned | Submitted | Người nhận nộp Minh chứng | Người nhận | FR-29 |
| Submitted | Approved | Cán bộ phường duyệt. Nhóm sang Completed nếu đủ điều kiện ở bảng trên | Cán bộ phường | FR-30 |
| Submitted | Returned | Cán bộ phường trả lại kèm lý do. Phản ánh vẫn ở In Progress | Cán bộ phường | FR-30 |
| Assigned, Accepted hoặc Returned | Cancelled | Cán bộ phường thu hồi kèm lý do. Trạng thái kết thúc | Cán bộ phường | FR-43 |
| Assigned, Accepted, Submitted hoặc Returned | On Hold | Nhóm của Nhiệm vụ nhận Cờ nguy hại Chờ xác nhận, từ bất kỳ nguồn nào, kể cả Cán bộ phường gắn tay hoặc gộp nhóm. Hạn chót không tự dời; chỉ không nhắc và không tính quá hạn | Hệ thống | FR-51, FR-53 |
| On Hold | Trạng thái trước khi tạm dừng | Cán bộ phường gỡ Cờ nguy hại. Nếu Hạn chót đã qua, Cán bộ phường phải đặt Hạn chót mới trong cùng thao tác | Cán bộ phường | FR-52, FR-53 |
| On Hold | Cancelled | Cán bộ phường xác nhận Cờ nguy hại; hệ thống thu hồi với lý do "Phát hiện chất thải nguy hại". Hoặc Cán bộ phường tự thu hồi | Cán bộ phường | FR-52, FR-43 |

Nhiệm vụ ở Declined chưa xét không chuyển sang On Hold; khi Nhóm là Nhóm nguy hại, Cán bộ phường chỉ chấp nhận được lý do từ chối (FR-28, FR-53). Nhiệm vụ phối hợp ngoài hệ thống (FR-59) không chuyển sang On Hold; Cán bộ phường tự quyết định báo lại cho đơn vị đó.

`[ASSUMPTION: "người được giao tiếp tục" (addendum của brief) được hiểu là Nhiệm vụ chuyển từ Declined sang Accepted, không quay về Assigned]`

**Trạng thái Cờ nguy hại:** Chờ xác nhận, Đã xác nhận, Đã gỡ, Đã xử lý. Cờ gắn với Nhóm phản ánh; một Nhóm có tối đa một Cờ. Cờ ở Đã gỡ hoặc Đã xử lý quay lại được Chờ xác nhận khi có nguồn mới.

| Từ | Sang | Khi nào | Ai | FR |
| --- | --- | --- | --- | --- |
| –, Đã gỡ hoặc Đã xử lý | Chờ xác nhận | AI Module phát hiện dấu hiệu, hoặc Người nhận báo từ hiện trường. Bật Cảnh báo đỏ | AI Module, Cán bộ phòng ban | FR-50, FR-51 |
| –, Đã gỡ hoặc Đã xử lý | Chờ xác nhận | Một Nhóm có Cờ Chờ xác nhận được gộp vào Nhóm này. Cờ Đã gỡ hoặc Đã xử lý của nhóm nguồn không chuyển | Admin | FR-10, FR-14, FR-50 |
| –, Đã gỡ hoặc Đã xử lý | Đã xác nhận | Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách gắn Cờ tay: hệ thống tạo Cờ Chờ xác nhận rồi xác nhận ngay trong cùng thao tác, nên Nhiệm vụ đang mở đi qua On Hold rồi sang Cancelled | Admin, Cán bộ phường | FR-51, FR-52 |
| Chờ xác nhận | Đã xác nhận | Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách xác nhận. Nhiệm vụ On Hold chuyển Cancelled; Nhóm ở Received sang In Progress | Admin, Cán bộ phường | FR-52 |
| Chờ xác nhận | Đã gỡ | Admin (Nhóm ở Submitted) hoặc Cán bộ phụ trách gỡ, kèm lý do và bằng chứng theo FR-52. Nhiệm vụ On Hold trở lại trạng thái trước | Admin, Cán bộ phường | FR-52 |
| Đã xác nhận | Đã gỡ | Cán bộ phường gỡ, kèm lý do và ảnh hiện trường. Nhóm quay về luồng thường | Cán bộ phường | FR-52 |
| Đã xác nhận | Đã xử lý | Cán bộ phường ghi Kết thúc xử lý nguy hại. Nhóm hết là Nhóm nguy hại | Cán bộ phường | FR-55 |

Khi Nhóm có Cờ Chờ xác nhận còn Đề xuất gom chờ duyệt, Admin phải xác nhận hoặc bác Đề xuất gom trước khi Cờ được xác nhận hay gỡ, để không tạo hai Nhóm cho một hiện trường (FR-52).

## 5. Tính năng

### 5.1 Tài khoản và danh mục (nhóm nghiệp vụ 1)

**Mô tả:** Người dân đăng ký tài khoản bằng tài khoản Zalo trên Zalo Mini App, không mật khẩu. Tài khoản cán bộ (Cán bộ phường, Cán bộ phòng ban, Lãnh đạo, Admin) do Admin tạo; cán bộ không tự đăng ký. Admin quản lý danh mục 2 cấp, Đơn vị xử lý và bảng quy tắc phân luồng. Cán bộ dùng chung đăng nhập, đổi mật khẩu, hồ sơ cá nhân. Realizes UJ-1, UJ-6.

#### FR-1: Người dân đăng ký tài khoản qua Zalo

Người dân có thể đăng ký tài khoản WRMS bằng tài khoản Zalo của mình trên Zalo Mini App, không cần mật khẩu riêng, và phải có tài khoản trước khi gửi phản ánh. Realizes UJ-1. Chốt ngày 11/11/2026 (§14.1, câu 8); sửa 13/11/2026 theo đơn đăng ký (§14.1, câu 40).

**Consequences (testable):**
- Người dân chưa đăng ký mở được Mini App nhưng không gửi được phản ánh. Khi họ bấm gửi phản ánh lần đầu, Mini App mở bước đăng ký: xác nhận dùng tài khoản Zalo và cung cấp số điện thoại. Người dân có tài khoản Người dân, gắn với ID Zalo của họ, khi bước này hoàn tất. `[ASSUMPTION: đăng ký là một bước xác nhận trong Mini App, mở khi Người dân gửi phản ánh lần đầu; không có biểu mẫu nào ngoài số điện thoại]`
- Mỗi ID Zalo gắn với đúng một tài khoản Người dân. Sau khi đăng ký, những lần sau Người dân vào thẳng, không có màn hình đăng nhập.
- Máy chủ phải xác thực danh tính Zalo, không tin ID do Mini App tự gửi lên. Cách làm (`getUserID`, hoặc `getAccessToken` kèm `appsecret_proof`) do kiến trúc chốt theo `chot-2026-10-29.md` mục 4.
- Ở bước đăng ký, Mini App xin số điện thoại qua `getPhoneNumber`, kèm lời giải thích mục đích: Cán bộ phường liên hệ khi cần. Người dân từ chối thì không đăng ký được và không gửi được phản ánh. `[ASSUMPTION: số điện thoại bắt buộc để gửi phản ánh, vì Cán bộ phường cần liên hệ Người gửi]`
- Không có mật khẩu, không gửi SMS, không có bước xác minh số điện thoại riêng: số do Zalo cung cấp.
- Nếu một môi trường không dùng được `getPhoneNumber` (ví dụ Zalo chưa duyệt quyền cho Người dân thật), môi trường đó bật phương án tự nhập: Mini App cho Người dân tự nhập số điện thoại, không xác minh. Spike ngày 22/11/2026 cho thấy `getPhoneNumber` chạy với tài khoản Developer, nên `demo` không bật phương án này (`chot-2026-10-29.md` mục 4 và quyết định 44).
- Tài khoản tạo theo cách này luôn có vai trò Người dân, không tự nâng lên vai trò khác.
- Cách ánh xạ ID của Mini App với user_id theo OA, cần khi mở rộng sang thông báo qua OA, giao cho kiến trúc.

#### FR-2: Đăng nhập, mật khẩu, hồ sơ cá nhân `[CXM-4]`

Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin có thể đăng nhập bằng tài khoản và mật khẩu, đăng xuất, đổi mật khẩu và sửa hồ sơ cá nhân của mình. Người dân vào bằng tài khoản Zalo (FR-1) và sửa được hồ sơ của mình. Realizes UJ-6.

**Consequences (testable):**
- Người dân dùng Zalo Mini App, không có mật khẩu và không có khôi phục mật khẩu (chốt 11/11/2026). Cán bộ phòng ban đăng nhập trên app mobile cho cán bộ; Cán bộ phường, Lãnh đạo và Admin đăng nhập trên web. Tài khoản cán bộ đăng nhập sai nền tảng nhận thông báo lỗi nêu đúng nền tảng cần dùng.
- Tài khoản bị Admin khóa không đăng nhập được, kể cả khi còn phiên cũ.
- Cán bộ quên mật khẩu thì Admin đặt lại (FR-3).
- Hồ sơ của cán bộ gồm họ tên, năm sinh, số điện thoại, mật khẩu, email, ảnh đại diện, chức vụ, phòng ban. Hồ sơ của Người dân gồm họ tên, năm sinh, số điện thoại, email, ảnh đại diện (chốt 24/12/2026; §14.1, câu 53).

#### FR-3: Admin quản lý tài khoản cán bộ `[CXM-4]` `[CXM-2]`

Admin có thể tạo, sửa, khóa, mở khóa và đặt lại mật khẩu cho tài khoản Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin. Realizes UJ-6.

**Consequences (testable):**
- Admin tạo được cả tài khoản Admin khác. `[ASSUMPTION: Admin tạo được tài khoản Admin; doc Tóm tắt nghiệp vụ chỉ nói tài khoản cán bộ do Admin tạo]`
- Khi tạo tài khoản Cán bộ phòng ban, Admin phải chọn Đơn vị xử lý ở chế độ trong hệ thống.
- Khi Admin khóa một Cán bộ phòng ban đang là Người nhận của Nhiệm vụ đang mở, Admin thấy số Nhiệm vụ đó và Cán bộ phụ trách nhận thông báo để thu hồi và giao lại (FR-43, FR-25). `[ASSUMPTION: báo Cán bộ phụ trách khi khóa cán bộ có Nhiệm vụ đang mở]`
- Admin không xóa hẳn tài khoản đã có lịch sử thao tác; chỉ khóa. `[ASSUMPTION: chỉ khóa, không xóa, để giữ lịch sử truy vết]`

#### FR-4: Admin quản lý danh mục 2 cấp `[CXM-4]`

Admin có thể thêm, sửa, ẩn Lĩnh vực và Loại phản ánh. Realizes UJ-6. Quyết định 7.

**Consequences (testable):**
- Mỗi Loại phản ánh thuộc đúng một Lĩnh vực.
- Dữ liệu mặc định khi cài đặt: 5 Lĩnh vực môi trường sống ở §4 và 16 Loại phản ánh ở §3 của `de-xuat-phan-luong-2026-10-29.md` (quyết định 1 và 14 ngày 29/10). Không cài sẵn Lĩnh vực nào về vỉa hè, đường, đèn chiếu sáng; phản ánh ngoài 5 Lĩnh vực nằm ngoài phạm vi v1 (§9).
- Loại phản ánh bị ẩn không xuất hiện khi Người dân gửi phản ánh mới; phản ánh cũ thuộc loại đó vẫn hiển thị đúng tên loại.
- Lĩnh vực thí điểm không ẩn được và không đổi được mã; Admin chỉ đổi được tên hiển thị. Không có thao tác bật tắt AI trên giao diện Admin (quyết định 6).

#### FR-5: Admin quản lý Đơn vị xử lý `[CXM-2]`

Admin có thể thêm, sửa, ẩn Đơn vị xử lý, đặt chế độ của từng đơn vị, và xem danh sách cán bộ thuộc mỗi đơn vị. Realizes UJ-6. Quyết định 9 và quyết định 13 ngày 29/10.

**Consequences (testable):**
- Mỗi Đơn vị xử lý có mã, tên, loại (phòng chuyên môn, đơn vị sự nghiệp, ngoài UBND) và chế độ: "trong hệ thống" (có Cán bộ phòng ban nhận Nhiệm vụ) hoặc "phối hợp ngoài hệ thống" (FR-59).
- Dữ liệu mặc định khi cài đặt: Phòng Kinh tế, Hạ tầng và Đô thị; Phòng Văn hóa - Xã hội; Trung tâm Cung ứng dịch vụ sự nghiệp công; Trạm Y tế (trong hệ thống); Công an phường (phối hợp ngoài hệ thống). `[ASSUMPTION: danh mục mặc định theo de-xuat-phan-luong-2026-10-29.md, chờ phường xác nhận]`
- Chỉ có đơn vị đặt tại phường; không có cơ quan cấp thành phố (§9).
- Đơn vị bị ẩn không xuất hiện trong Gợi ý phân luồng và khi giao Nhiệm vụ mới; Nhiệm vụ cũ vẫn hiện đúng tên đơn vị.
- Đơn vị ở chế độ trong hệ thống mà chưa có Cán bộ phòng ban nào thì hiện cảnh báo trên màn hình Admin.

### 5.2 Gửi phản ánh (nhóm nghiệp vụ 2)

**Mô tả:** Người dân chọn Loại phản ánh, viết mô tả, chụp hoặc chọn ảnh, xác nhận vị trí, đồng ý xử lý dữ liệu cá nhân và gửi. Hệ thống xác nhận đã nhận ngay, không chờ AI Module. Realizes UJ-1.

#### FR-6: Gửi phản ánh

Người dân có thể gửi một phản ánh gồm một Loại phản ánh, mô tả và một hoặc nhiều ảnh chụp trực tiếp hoặc chọn từ thư viện. Realizes UJ-1, UJ-9.

**Consequences (testable):**
- Không gửi được khi thiếu Loại phản ánh, thiếu ảnh hoặc thiếu vị trí. Ảnh bắt buộc với mọi Loại phản ánh, kể cả Tiếng ồn, Không khí và mùi hôi (chốt 11/11/2026; §14.1, câu 31). Ảnh chụp ban đêm dễ bị Sàng lọc gắn cờ "không đọc được"; Admin quyết định (FR-15).
- Số ảnh tối đa mỗi phản ánh là 5. `[ASSUMPTION: tối đa 5 ảnh mỗi phản ánh]`
- Sau khi gửi, phản ánh ở Submitted và xuất hiện trong danh sách phản ánh của Người gửi.
- Phản ánh được lưu và xác nhận cho Người gửi kể cả khi AI Module không phản hồi (FR-12, NFR-1).
- Mô tả không bắt buộc, dài tối đa 300 từ (chốt 24/12/2026; §14.1, câu 52).
- Gửi thất bại vì mất mạng thì phản ánh được giữ làm bản nháp trên điện thoại để gửi lại, tối đa 24 giờ (NFR-10). Bản nháp gồm Loại phản ánh, mô tả, ảnh và vị trí. Người dân không đồng ý xử lý dữ liệu (FR-8) thì phản ánh không được gửi và cũng được giữ làm bản nháp như vậy.
- Khi Người dân chọn Loại phản ánh thuộc Lĩnh vực thí điểm, màn hình gửi hiện lưu ý an toàn cố định: thấy kim tiêm, hóa chất, pin, ắc quy thì không chạm vào, chụp từ xa, không tự thu dọn (UJ-9). Lưu ý này không chặn việc gửi.

#### FR-7: Xác định vị trí

Người dân có thể xác định vị trí phản ánh bằng GPS của điện thoại (`getLocation` của Zalo Mini App), EXIF của ảnh khi ảnh có tọa độ, ghim trên bản đồ, hoặc nhập vị trí bằng chữ. Realizes UJ-1. Nhánh EXIF bỏ ngày 02/11/2026 và thêm lại ngày 13/11/2026 theo đơn đăng ký (§14.1, câu 39). Nhánh nhập bằng chữ thêm ngày 24/12/2026 (§14.1, câu 51).

**Consequences (testable):**
- Thứ tự mặc định: GPS; nếu Người dân từ chối quyền vị trí hoặc GPS không có, Mini App dùng tọa độ trong EXIF của ảnh đầu tiên có tọa độ; nếu không ảnh nào có, Mini App yêu cầu ghim trên bản đồ hoặc nhập vị trí vào ô nhập. `[ASSUMPTION: thứ tự GPS, EXIF, ghim bản đồ]`
- Đã có vị trí từ GPS hoặc EXIF thì ô nhập vị trí bị khóa; Người dân vẫn kéo được ghim.
- Vị trí nhập bằng chữ được đổi ra tọa độ (qua Map Service) khi hệ thống nhận lệnh gửi, rồi bị kiểm ranh giới như mọi vị trí khác. Không đổi được, hoặc ra ngoài phường, thì phản ánh không được tạo; Mini App yêu cầu nhập lại hoặc thả ghim, và giữ ảnh cùng nội dung đã nhập.
- Vị trí lấy từ EXIF hiện thành ghim để Người dân xác nhận hoặc kéo lại, và bị kiểm ranh giới như mọi vị trí khác. Hệ thống lưu nguồn của vị trí: GPS, EXIF, ghim hoặc nhập tay.
- Tài liệu Zalo không nói ảnh từ `chooseImage` còn EXIF hay không (`chot-2026-10-29.md` mục 2.2). Nếu spike cho thấy ảnh không còn EXIF, nhánh này không có dữ liệu và Mini App chỉ dùng GPS, ghim hoặc ô nhập vị trí (§14, câu 36). `[ASSUMPTION: Mini App đọc được EXIF của ảnh Người dân chọn]`
- Khi vị trí là tọa độ (GPS, EXIF, ghim), Người dân luôn thấy ghim trên bản đồ và có thể kéo ghim trước khi gửi.
- Hệ thống hiển thị địa chỉ đọc được từ tọa độ (qua Map Service); nếu Map Service lỗi, vẫn gửi được với tọa độ. Vị trí nhập bằng chữ thì cần Map Service để gửi.
- Hệ thống gán Khu vực cho Phản ánh từ tọa độ lúc gửi, theo ranh giới của ba Khu vực (§4).
- Vị trí nằm ngoài ranh giới phường Hòa Xuân thì không gửi được, kèm thông báo giải thích. `[ASSUMPTION: chặn vị trí ngoài ranh giới phường]`
- Ranh giới phường là hợp của ba Khu vực, lưu trong một file GeoJSON thuộc cấu hình. Nhóm dựng file từ dữ liệu mở và kiểm bằng mắt với bản đồ hành chính; thay bằng dữ liệu của phường khi có (chốt 11/11/2026; §14.1, câu 7).

#### FR-8: Đồng ý xử lý dữ liệu cá nhân khi gửi

Người dân phải đồng ý cho UBND phường xử lý ảnh, vị trí và thông tin liên hệ trước khi gửi phản ánh đầu tiên. Realizes UJ-1. Xem §8.1.

**Consequences (testable):**
- Nội dung đồng ý nêu mục đích xử lý, ai được xem (Admin và Cán bộ phường của UBND phường, Lãnh đạo UBND phường, Cán bộ phòng ban được giao việc), thời hạn ẩn rồi xóa dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại (90 ngày, FR-41), và thời hạn lưu phản ánh khác. `[ASSUMPTION: giữ phản ánh không bị từ chối 24 tháng, làm giá trị tạm để viết được nội dung đồng ý]` Giá trị thật chờ §14, câu 10 và 11.
- Nội dung đồng ý nêu rằng WRMS không gửi ảnh, mô tả hay thông tin liên hệ của Người gửi ra ngoài UBND phường. Ngoại lệ duy nhất: tọa độ của phản ánh, và vị trí Người gửi tự nhập, được gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ (NFR-8). Khi phường tự chuyển việc lên cấp trên hoặc báo Công an phường, cán bộ có thể chia sẻ ảnh, mô tả, vị trí theo quy trình của phường, không kèm họ tên và số điện thoại của Người gửi. `[ASSUMPTION: không chia sẻ thông tin liên hệ của Người gửi khi phường chuyển việc ra ngoài]`
- Hệ thống lưu thời điểm và phiên bản nội dung mà Người dân đã đồng ý.
- Khi nội dung đồng ý đổi phiên bản, Người dân phải đồng ý lại trước lần gửi tiếp theo. `[ASSUMPTION: đổi phiên bản thì phải đồng ý lại]`

### 5.3 Phân tích tự động (nhóm nghiệp vụ 3)

**Mô tả:** Khi có Phản ánh mới, AI Module sàng lọc từng ảnh, tạo Đề xuất gom cho mọi Lĩnh vực, kiểm hai Nhãn ảnh "rác" và "thoát nước" trên từng ảnh, và đề xuất Mức gợi ý cho Lĩnh vực thí điểm. Mọi kết quả chỉ là gợi ý; Admin và Cán bộ phường quyết định. AI Module là dịch vụ riêng (quyết định 14), dùng model pretrained do nhóm tinh chỉnh (CLIP và YOLOv8n, §6), chạy trên server của dự án, không gọi AI API bên ngoài. Phần nghiên cứu và cách đánh giá ở §6. Realizes UJ-2.

**Phạm vi AI theo Lĩnh vực (quyết định 4 ngày 29/10; sửa 13/11/2026).** AI Module chỉ nhận ra hiện trường của hai Lĩnh vực có AI ảnh. Ba Lĩnh vực còn lại khó thể hiện qua ảnh, nên phân luồng dùng Loại phản ánh, từ khóa trong mô tả và giờ gửi; ảnh của các Phản ánh này qua Sàng lọc, được so khi Gom nhóm, và được kiểm hai Nhãn ảnh để phát hiện chọn sai loại.

| Thành phần | Rác và vệ sinh môi trường | Thoát nước và vệ sinh khu dân cư | Ô nhiễm nguồn nước; Không khí và mùi hôi; Tiếng ồn |
| --- | --- | --- | --- |
| Sàng lọc ảnh (FR-9) | Có | Có | Có |
| Gom nhóm (FR-10) | Vị trí, Loại phản ánh, ảnh | Vị trí, Loại phản ánh, ảnh | Vị trí, Loại phản ánh, ảnh (sửa 13/11/2026) |
| Nhãn ảnh (FR-60) | Nhãn "rác" | Nhãn "thoát nước" | Không có nhãn riêng; ảnh vẫn được kiểm hai nhãn |
| Mức gợi ý (FR-11) | Có | Không | Không |
| Nhãn nguy hại, y tế (FR-50) | Có | Không | Không |
| Gợi ý phân luồng (FR-57, FR-58) | Bảng quy tắc, không dùng ảnh | Bảng quy tắc, không dùng ảnh | Bảng quy tắc, không dùng ảnh |

`[ASSUMPTION: quyết định 4 chỉ ghi "AI ảnh cho rác và thoát nước". PRD hiểu như bảng trên: Sàng lọc vẫn chạy cho mọi ảnh vì chỉ kiểm ảnh có hợp lệ không; chỉ có hai Nhãn ảnh; Mức gợi ý và nhãn nguy hại, y tế giữ ở Lĩnh vực thí điểm vì tiêu chí ưu tiên dựa trên loại rác. Nhóm chốt cách hiểu này ngày 11/11/2026 (§14.1, câu 30); chờ GVHD xác nhận]` Sửa 13/11/2026: so ảnh khi Gom nhóm chạy cho cả 5 Lĩnh vực, theo đơn đăng ký (§14.1, câu 41); trước đó PRD chỉ so ảnh ở hai Lĩnh vực có AI ảnh.

#### FR-9: Sàng lọc ảnh không hợp lệ

AI Module có thể gắn cờ từng ảnh có thể không hợp lệ, kèm một trong ba lý do theo đơn đăng ký: không phải cảnh thật, không đọc được, hoặc lặp lại. Realizes UJ-2.

**Consequences (testable):**
- Mỗi Ảnh bị gắn cờ có đúng một lý do trong ba lý do trên.
- "Lặp lại" nghĩa là ảnh trùng với một ảnh khác đã có trong WRMS, cùng hoặc khác Phản ánh. `[ASSUMPTION: định nghĩa "lặp lại"]`
- Sàng lọc không bao giờ tự từ chối Phản ánh; Phản ánh có Ảnh bị gắn cờ vẫn vào Hàng chờ ở Submitted.
- Sàng lọc chạy cho mọi Lĩnh vực.

**Notes:** Sàng lọc đứng thứ hai trong thứ tự cắt giảm (§10.3). Nguồn ảnh không hợp lệ để huấn luyện và đánh giá chưa có (§14, câu 9).

#### FR-10: Gom nhóm phản ánh cùng hiện trường `[CXM-1]`

AI Module có thể tạo Đề xuất gom nối một Phản ánh mới với một Nhóm phản ánh đang mở, dựa trên vị trí, Loại phản ánh và ảnh. Realizes UJ-2.

**Consequences (testable):**
- Chỉ đề xuất gom vào Nhóm ở Submitted, Received hoặc In Progress; không gom vào Nhóm đã Completed hoặc Closed.
- Trong khi Đề xuất gom chờ duyệt, Phản ánh mới vẫn ở nhóm một phần tử của nó, ở Submitted, và hiện trong Hàng chờ với nhãn "đề xuất gom". `[ASSUMPTION: Đề xuất gom là liên kết chờ duyệt, Phản ánh chưa vào Nhóm cho đến khi được xác nhận]`
- Khi Admin xác nhận, Phản ánh vào Nhóm, nhận trạng thái của Nhóm (§4.1), và Người gửi được báo trạng thái đó. Khi Admin bác, Phản ánh ở lại nhóm một phần tử.
- Ngưỡng khoảng cách, khoảng thời gian và độ giống ảnh là tham số chọn qua đánh giá ở §6, không cố định trong PRD.
- So ảnh chạy cho cả 5 Lĩnh vực (sửa 13/11/2026, theo đơn đăng ký; thay quy tắc "không so ảnh ở ba Lĩnh vực không có AI ảnh"). Vị trí, Loại phản ánh và khoảng thời gian vẫn là điều kiện lọc trước khi so ảnh. Ảnh của Ô nhiễm nguồn nước, Không khí và mùi hôi, Tiếng ồn ít khi cho thấy cùng một hiện trường, nên độ giống ảnh ở ba Lĩnh vực này được đo riêng trên tập đánh giá (§6, RQ-3).
- Đề xuất gom của AI và quyết định của Admin lưu riêng, đủ để đo SM-2.

#### FR-11: Gợi ý mức ưu tiên cho Lĩnh vực thí điểm `[CXM-1]`

AI Module có thể nhận diện loại rác trong ảnh của phản ánh thuộc Lĩnh vực thí điểm và suy ra Mức gợi ý Thấp, Trung bình hoặc Cao từ độ đa dạng của rác và việc có rác đặc biệt (nguy hại, y tế, xây dựng, cồng kềnh). Đây là thành phần nghiên cứu (§6). Realizes UJ-2.

**Consequences (testable):**
- Mức gợi ý chỉ có cho phản ánh thuộc Lĩnh vực thí điểm; phản ánh thuộc Lĩnh vực khác không có Mức gợi ý.
- Mỗi Mức gợi ý đi kèm danh sách loại rác phát hiện được, để Cán bộ phường thấy lý do.
- Mức gợi ý của Nhóm phản ánh là mức cao nhất trong các Phản ánh của Nhóm. `[ASSUMPTION: Mức gợi ý của Nhóm lấy mức cao nhất]`
- Chạy lại AI Module chỉ cập nhật Mức gợi ý, không ghi đè Mức cuối đã đặt (quyết định 5).

#### FR-12: Tiếp nhận không phụ thuộc AI

Hệ thống có thể nhận và đưa Phản ánh vào Hàng chờ khi AI Module lỗi, quá thời gian, hoặc bị tắt để bảo trì. Realizes UJ-2.

**Consequences (testable):**
- Phản ánh hiện trong Hàng chờ ngay khi gửi, với nhãn "đang phân tích" cho đến khi có kết quả AI hoặc hết thời hạn ở NFR-2. Hết thời hạn thì nhãn đổi thành "chưa phân tích".
- Phản ánh "chưa phân tích" được phân tích lại khi AI Module hoạt động trở lại, nếu Phản ánh vẫn ở Submitted. `[ASSUMPTION: tự phân tích lại khi AI Module hoạt động trở lại]`
- Mọi thao tác của Admin và Cán bộ phường (tiếp nhận, từ chối, đặt Mức cuối, giao Nhiệm vụ) làm được trên Phản ánh "đang phân tích" hoặc "chưa phân tích".
- Khi AI Module lỗi, không có Cờ nguy hại tự động; Admin hoặc Cán bộ phụ trách gắn Cờ tay khi thấy dấu hiệu trong ảnh (FR-51). Nhãn "chưa phân tích" nhắc Admin tự xem ảnh khi duyệt.

#### FR-50: Phát hiện dấu hiệu chất thải nguy hại hoặc chất thải y tế

AI Module có thể gắn nhãn "nguy hại" hoặc "y tế" cho ảnh của phản ánh thuộc Lĩnh vực thí điểm khi nhận diện được các loại rác tương ứng, như một phần của nhận diện loại rác ở FR-11. Khi có nhãn, hệ thống tạo Cờ nguy hại Chờ xác nhận cho Nhóm của Phản ánh (FR-51). Realizes UJ-9.

**Consequences (testable):**
- Nhãn "nguy hại" ứng với ít nhất: pin, ắc quy, bóng đèn huỳnh quang, can hoặc chai hóa chất. Nhãn "y tế" ứng với ít nhất: kim tiêm, bơm tiêm, bông băng y tế, chai lọ thuốc. Danh sách lớp chốt cùng tập dữ liệu ở §6. `[ASSUMPTION: danh sách lớp nguy hại và y tế]`
- Mỗi nhãn kèm ảnh có nhãn và độ tin cậy, hiển thị trong Cảnh báo đỏ.
- Ngưỡng của hai nhãn này chỉnh để ưu tiên không bỏ sót (recall) hơn độ chính xác, vì luôn có người xác nhận lại (FR-52). `[ASSUMPTION: ưu tiên recall cho nhãn nguy hại và y tế]`
- Phản ánh có nhãn "nguy hại" hoặc "y tế" có Mức gợi ý Cao. `[ASSUMPTION: có chất thải nguy hại thì Mức gợi ý Cao]`
- AI Module không bao giờ tự xác nhận Cờ, không chặn Người dân gửi, không từ chối phản ánh. Cờ Chờ xác nhận chỉ khóa tạm việc giao Nhiệm vụ cho đến khi Admin hoặc Cán bộ phụ trách quyết định (FR-53, §8.2).
- Phản ánh ngoài Lĩnh vực thí điểm không được AI gắn nhãn này; với các Lĩnh vực đó, Cờ chỉ đến từ Admin, Cán bộ phường hoặc Người nhận (FR-51).
- Khi một Nhóm có Cờ Chờ xác nhận được gộp vào Nhóm khác (FR-10, FR-14), Nhóm đích nhận Cờ Chờ xác nhận nếu Nhóm đích chưa có Cờ, hoặc Cờ của Nhóm đích ở Đã gỡ hay Đã xử lý; Nhiệm vụ đang mở của Nhóm đích sang On Hold. Cờ Đã gỡ hoặc Đã xử lý của nhóm nguồn không chuyển sang Nhóm đích.

#### FR-60: Nhãn ảnh cho hai Lĩnh vực có AI ảnh

AI Module có thể gắn Nhãn ảnh "rác" hoặc "thoát nước" cho ảnh của Phản ánh khi nhận ra hiện trường thuộc Lĩnh vực Rác và vệ sinh môi trường hoặc Thoát nước và vệ sinh khu dân cư. Realizes UJ-2. Quyết định 4 ngày 29/10.

**Consequences (testable):**
- Chỉ có hai Nhãn ảnh. Ảnh không khớp nhãn nào thì không có Nhãn ảnh; AI Module không có nhãn riêng cho ba Lĩnh vực còn lại. `[ASSUMPTION: Nhãn ảnh ở mức Lĩnh vực; có chi tiết tới Loại phản ánh hay không chốt cùng tập dữ liệu ở §6]`
- AI Module kiểm hai Nhãn ảnh trên ảnh của mọi Phản ánh, kể cả Phản ánh Người dân xếp vào Lĩnh vực khác, để phát hiện trường hợp chọn sai loại (FR-58). Nhận diện loại rác (FR-11, FR-50) vẫn chỉ chạy cho Phản ánh thuộc Lĩnh vực thí điểm. `[ASSUMPTION: Nhãn ảnh chạy cho ảnh của mọi Phản ánh]`
- Nhãn ảnh chỉ dùng để gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh (FR-58). Gợi ý hiện khi Nhãn ảnh thuộc Lĩnh vực khác với Lĩnh vực Người dân chọn và độ tin cậy vượt ngưỡng đặt trong cấu hình.
- Nhãn ảnh không tự đổi Loại phản ánh, không là điều kiện của bảng quy tắc (FR-57), không tự chọn Đơn vị xử lý, không tạo Mức gợi ý. Khi loại được sửa, Gợi ý phân luồng được tính lại (FR-58).
- Mỗi Nhãn ảnh kèm độ tin cậy. Nhãn của AI và Loại phản ánh cuối cùng lưu riêng.
- AI Module lỗi thì không có Nhãn ảnh; Gợi ý phân luồng vẫn chạy (FR-12, FR-58).

**Notes:** Nhãn ảnh đứng thứ tám trong thứ tự cắt giảm (§10.3). Dữ liệu huấn luyện và đánh giá cho nhãn "thoát nước" chưa có. Nhãn "thoát nước" có thể bật trên ảnh kênh mương ô nhiễm, nhãn "rác" trên ảnh đốt rác, và sinh gợi ý sửa loại sai; cần đo tỷ lệ này trước khi bật (§6; §14, câu 30).

### 5.4 Duyệt và tiếp nhận (nhóm nghiệp vụ 4)

**Mô tả:** Admin làm việc với Hàng chờ: xem Phản ánh đại diện, xác nhận hoặc bác Đề xuất gom, tách hoặc gộp nhóm, quyết định Ảnh bị gắn cờ, từ chối, hoặc tiếp nhận và chuyển Nhóm cho một Cán bộ phường. Cán bộ phường không thấy Hàng chờ. Chốt 13/11/2026 theo đơn đăng ký (§14.1, câu 43); trước đó Cán bộ phường làm các việc này. Realizes UJ-2.

#### FR-13: Hàng chờ theo Nhóm phản ánh `[CXM-1]`

Admin có thể xem Hàng chờ, mỗi Nhóm hiển thị Phản ánh đại diện, số Phản ánh trong Nhóm, Mức cuối hoặc Mức gợi ý (nếu có), số Ảnh bị gắn cờ, và các nhãn "đang phân tích", "chưa phân tích", "đề xuất gom". Realizes UJ-2.

**Consequences (testable):**
- Hàng chờ sắp mặc định theo Mức cuối, nếu chưa có thì theo Mức gợi ý, rồi theo thời gian gửi cũ nhất. Nhóm chưa có mức nào xếp như mức Trung bình. `[ASSUMPTION: thứ tự sắp Hàng chờ]`
- Nhóm ở Submitted chưa có Mức cuối (FR-19), nên với các Nhóm này thứ tự thực tế là Mức gợi ý rồi thời gian gửi. Dòng của Nhóm đã chuyển còn việc chỉ Admin làm (§4, Hàng chờ) hiện Mức cuối nếu có, nếu không thì Mức gợi ý, kèm nguồn của mức; Admin chỉ xem Mức cuối. Nhóm không có mức nào để trống ô mức. Chốt 23/12/2026 (quyết định 52).
- Nhóm trong Hàng chờ có Cờ nguy hại Chờ xác nhận luôn đứng đầu với nhãn đỏ, bất kể thứ tự sắp và bộ lọc đang chọn. Nhóm đã Received có Cờ Chờ xác nhận được báo qua Cảnh báo đỏ (FR-51).
- Lọc được theo Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý. Ngoài Hàng chờ, Admin có danh sách Nhóm nguy hại của toàn phường: mọi Nhóm có Cờ nguy hại ở Chờ xác nhận hoặc Đã xác nhận (FR-51), dù Nhóm ở trạng thái nào; Cờ Chờ xác nhận đứng trước, rồi theo thời điểm gắn Cờ cũ nhất. Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách. `[ASSUMPTION: nội dung và thứ tự danh sách Nhóm nguy hại]`
- Phản ánh đại diện mặc định là Phản ánh gửi sớm nhất trong số các Phản ánh không có Ảnh bị gắn cờ; nếu mọi Phản ánh đều có, thì là Phản ánh gửi sớm nhất. Admin đổi được Phản ánh đại diện. `[ASSUMPTION: quy tắc chọn Phản ánh đại diện]`
- Từ một Nhóm, Admin mở được mọi Phản ánh trong Nhóm và các Nhóm khác đang mở trong bán kính đặt trong cấu hình. `[ASSUMPTION: bán kính mặc định 100 m]`
- Admin sửa được Loại phản ánh của một Phản ánh trong Hàng chờ, kể cả theo gợi ý từ Nhãn ảnh (FR-58, FR-60).

#### FR-14: Xác nhận gom, tách và gộp nhóm thủ công `[CXM-1]`

Admin có thể xác nhận hoặc bác một Đề xuất gom, tách một hoặc nhiều Phản ánh khỏi Nhóm phản ánh, và gộp hai Nhóm phản ánh thành một. Realizes UJ-2.

**Consequences (testable):**
- Phản ánh bị tách ra thành Nhóm mới một phần tử, ở Submitted. Chỉ tách được khỏi Nhóm phản ánh đang mở; không tách khỏi Nhóm Completed hoặc Closed.
- Gộp hai Nhóm chỉ làm được khi cả hai cùng ở Submitted, hoặc khi một Nhóm ở Submitted được gộp vào Nhóm đã Received hoặc In Progress. Khi đó các Phản ánh được gộp nhận trạng thái của Nhóm đích. `[ASSUMPTION: điều kiện gộp hai Nhóm]`
- Mỗi lần xác nhận, bác, tách hoặc gộp ghi người thao tác và thời điểm (FR-35).
- Chỉ Admin gom, tách và gộp nhóm, kể cả với Nhóm đã chuyển cho Cán bộ phường. Cán bộ phường thấy Nhóm gom sai thì báo Admin. `[ASSUMPTION: chỉ Admin gom, tách, gộp nhóm]`

#### FR-15: Quyết định Ảnh bị gắn cờ

Admin có thể giữ hoặc loại từng Ảnh bị gắn cờ. Realizes UJ-2.

**Consequences (testable):**
- Ảnh bị loại không hiển thị cho Cán bộ phòng ban và không dùng làm ảnh trước khi Nghiệm thu.
- Ảnh bị loại được xóa theo FR-41.
- Khi Nhóm có Cờ nguy hại Chờ xác nhận, Admin không loại được ảnh mang nhãn "nguy hại" hoặc "y tế"; Cờ phải được xác nhận hoặc gỡ trước (FR-52).
- Nếu mọi ảnh của một Phản ánh bị loại: khi Nhóm chỉ gồm Phản ánh đó, Admin không tiếp nhận được Nhóm và phải từ chối Phản ánh (FR-17); khi Nhóm còn Phản ánh khác có ảnh hợp lệ, Admin từ chối Phản ánh đó, hoặc tiếp nhận Nhóm để Cán bộ phụ trách gửi Yêu cầu bổ sung (FR-21).
- Admin quyết định Ảnh bị gắn cờ cả khi Nhóm đã được chuyển cho Cán bộ phường (Received, In Progress); Cán bộ phụ trách không quyết định (§4.1; chốt 22/11/2026).

#### FR-16: Tiếp nhận và chuyển phản ánh

Admin có thể tiếp nhận một Nhóm phản ánh và chuyển cho một Cán bộ phường, chuyển mọi Phản ánh trong Nhóm từ Submitted sang Received. Realizes UJ-2.

**Consequences (testable):**
- Tiếp nhận và chuyển là một thao tác: Admin phải chọn một Cán bộ phường không bị khóa làm Cán bộ phụ trách (FR-18); thiếu thì không tiếp nhận được. `[ASSUMPTION: tiếp nhận và chuyển là một thao tác]`
- Danh sách chọn hiển thị số Nhóm đang mở mà mỗi Cán bộ phường đang phụ trách. Hệ thống không tự gợi ý người. `[ASSUMPTION: Admin chọn tay, có hiển thị số Nhóm đang mở]`
- Mọi Người gửi trong Nhóm nhận thông báo Received (FR-32). Cán bộ phụ trách nhận thông báo có Nhóm mới (FR-34).
- Admin thấy Gợi ý phân luồng (FR-58) khi tiếp nhận để tham khảo; việc xác nhận gợi ý và giao Nhiệm vụ do Cán bộ phụ trách làm.
- Sau khi chuyển, Admin vẫn xem được Nhóm nhưng không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu.

#### FR-17: Từ chối phản ánh

Admin có thể từ chối một Phản ánh ở Submitted, kèm lý do bắt buộc. Realizes UJ-2. Quyết định 2.

**Consequences (testable):**
- Phản ánh chuyển sang Rejected và không đổi trạng thái được nữa.
- Từ chối một Phản ánh trong Nhóm nhiều phần tử sẽ tách Phản ánh đó khỏi Nhóm; các Phản ánh còn lại giữ nguyên.
- Người gửi nhận thông báo kèm lý do (FR-32) và xem được lý do sau khi dữ liệu chi tiết đã bị xóa (FR-41).
- Khi Nhóm có Cờ nguy hại Chờ xác nhận, Admin không từ chối được Phản ánh nào của Nhóm; Cờ phải được xác nhận hoặc gỡ trước (FR-52).

#### FR-18: Cán bộ phụ trách Nhóm phản ánh `[CXM-4]`

Hệ thống có thể ghi một Cán bộ phụ trách cho mỗi Nhóm phản ánh đã Received: Cán bộ phường mà Admin chuyển Nhóm tới (FR-16). Realizes UJ-2.

**Consequences (testable):**
- Cán bộ phường chỉ thấy và chỉ thao tác được trên các Nhóm mình là Cán bộ phụ trách: chi tiết Nhóm, Nhiệm vụ, bản đồ điểm nóng, dashboard, thống kê. Cán bộ phường không thấy Hàng chờ và Nhóm của Cán bộ phường khác (chốt 13/11/2026; §14.1, câu 45).
- Cán bộ phụ trách là người nhận thông báo về Nhiệm vụ của Nhóm (FR-34).
- Admin chuyển lại được một Nhóm đang mở cho Cán bộ phường khác, có ghi lịch sử; Cán bộ phụ trách cũ và mới nhận thông báo. Cán bộ phường không tự chuyển. `[ASSUMPTION: chỉ Admin chuyển lại quyền phụ trách]`
- Khi Admin khóa một Cán bộ phường còn phụ trách Nhóm đang mở, Admin thấy số Nhóm đó để chuyển lại. `[ASSUMPTION: khóa Cán bộ phường còn Nhóm đang mở thì Admin chuyển lại]`

**Notes:** Câu "ai chia phản ánh cho từng Cán bộ phường" đã chốt ngày 13/11/2026: Admin chia (§14.1, câu 5). Admin chọn theo tiêu chí nào, và có cần hệ thống gợi ý không, còn chờ phường (§14, câu 47).

### 5.5 Xử lý của cán bộ phường (nhóm nghiệp vụ 5)

**Mô tả:** Cán bộ phường đặt Mức cuối, có thể xác minh hiện trường và yêu cầu Người gửi bổ sung thông tin, rồi theo dõi Nhiệm vụ. Realizes UJ-2, UJ-7.

#### FR-19: Đặt Mức cuối

Cán bộ phường có thể đặt hoặc đổi Mức cuối của một Nhóm phản ánh, ở mọi Lĩnh vực, từ khi Nhóm được chuyển cho mình (Received hoặc In Progress). Admin không đặt Mức cuối. Nhóm ở Submitted chưa có Mức cuối, nên Hàng chờ của Admin sắp các Nhóm này theo Mức gợi ý; Mức cuối chỉ hiện, để xem, ở dòng của Nhóm đã chuyển (FR-13; sửa 23/12/2026, quyết định 52). Realizes UJ-2. Quyết định 5, chờ phường xác nhận.

**Consequences (testable):**
- Mức gợi ý và Mức cuối lưu riêng; Mức cuối lưu kèm người đặt và thời điểm.
- Với Lĩnh vực thí điểm, giao diện hiển thị Mức gợi ý và loại rác phát hiện được cạnh ô chọn Mức cuối.
- Nhóm phải có Mức cuối trước khi giao Nhiệm vụ. `[ASSUMPTION: bắt buộc có Mức cuối trước khi giao]`
- Mỗi lần đổi Mức cuối ghi lịch sử (FR-35), để so Mức gợi ý với Mức cuối khi có thí điểm (SM-R1).

#### FR-20: Ghi nhận xác minh hiện trường

Cán bộ phường có thể ghi kết quả Xác minh hiện trường (ghi chú, ảnh) vào một Nhóm phản ánh ở Received.

**Consequences (testable):**
- Kết quả Xác minh hiện trường hiển thị cho Người nhận khi xem Nhiệm vụ (FR-42).
- Xác minh hiện trường không bắt buộc trước khi giao Nhiệm vụ. `[ASSUMPTION: Xác minh hiện trường không bắt buộc]`

#### FR-21: Yêu cầu bổ sung thông tin

Cán bộ phường có thể gửi Yêu cầu bổ sung cho Người gửi của một Phản ánh ở Received hoặc In Progress; Người gửi có thể trả lời bằng chữ và ảnh trong app. Quyết định 12.

**Consequences (testable):**
- Không gửi được Yêu cầu bổ sung cho Phản ánh ở Submitted, Completed, Rejected hoặc Closed. Yêu cầu bổ sung đang mở tự đóng khi Nhóm sang Closed.
- Thông tin bổ sung gắn vào đúng Phản ánh của Người gửi đó, kể cả khi Phản ánh đã thuộc một Nhóm nhiều phần tử.
- Người dân chỉ bổ sung được khi có Yêu cầu bổ sung đang mở; không có nút bổ sung tự do.
- Cán bộ phụ trách nhận thông báo khi Người gửi trả lời (FR-34).

#### FR-22: Theo dõi tiến độ Nhiệm vụ `[CXM-4]`

Cán bộ phường có thể xem trạng thái, Hạn chót và lịch sử của mọi Nhiệm vụ thuộc các Nhóm mình phụ trách, và đổi Hạn chót của Nhiệm vụ đang mở. Realizes UJ-7. Quyết định 8 và 13, chờ phường xác nhận.

**Consequences (testable):**
- Danh sách Nhiệm vụ lọc được theo trạng thái nhiệm vụ, Đơn vị xử lý, Người nhận, Nhiệm vụ quá hạn, Nhiệm vụ sắp quá hạn, Nhiệm vụ chưa đọc, Nhiệm vụ chưa xử lý (FR-62).
- Chi tiết Nhóm hiển thị mọi Nhiệm vụ song song của Nhóm, mỗi Nhiệm vụ một dòng: Đơn vị, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Hạn chót, Mốc đã đọc và Mốc đã xử lý kèm thời điểm. Chi tiết Nhóm hiển thị thêm Mốc đã trả lời công dân (FR-62).
- Đổi Hạn chót ghi lịch sử và báo cho Người nhận. `[ASSUMPTION: Cán bộ phường đổi được Hạn chót; brief và addendum không nói]`

### 5.6 Phân công nhiệm vụ (nhóm nghiệp vụ 6)

**Mô tả:** Hệ thống gợi ý Đơn vị chủ trì và Đơn vị phối hợp theo bảng quy tắc phân luồng (FR-57, FR-58). Cán bộ phường xác nhận, rồi giao một Nhiệm vụ cho mỗi Đơn vị, chọn một Cán bộ phòng ban, đặt Hạn chót, và thu hồi Nhiệm vụ khi cần. Các Nhiệm vụ của một Nhóm chạy song song. Không có bảng SLA; Hạn chót có giá trị mặc định. Với Lĩnh vực Rác và vệ sinh môi trường, Cán bộ phòng ban không tự dọn: gọi Công ty môi trường, rồi ra hiện trường chụp Minh chứng sau khi dọn xong (§14.1, câu 2). Với các Lĩnh vực khác, nhóm nghiệp vụ này vẫn giả định cán bộ của Đơn vị xử lý là người xử lý ngoài hiện trường. Realizes UJ-2, UJ-4, UJ-7. `[CXM-2]`

#### FR-23: Giao Nhiệm vụ cho một Cán bộ phòng ban `[CXM-2]`

Cán bộ phường có thể giao Nhiệm vụ cho một Nhóm phản ánh ở Received hoặc In Progress, chọn Đơn vị xử lý, một Cán bộ phòng ban của đơn vị đó làm Người nhận, và Hạn chót. Realizes UJ-4, UJ-7, UJ-8. Quyết định 8, 15.

**Consequences (testable):**
- Hạn chót điền sẵn: 10 ngày làm việc kể từ lúc giao, hoặc 1 ngày làm việc nếu Mức cuối là Cao. Cán bộ phường sửa được. Hai mốc này và lịch ngày làm việc nằm trong cấu hình. `[ASSUMPTION: mức Cao dùng mốc khẩn cấp 1 ngày của QĐ 132/2026/QĐ-CTUBND]`
- Không giao được khi thiếu Hạn chót, hoặc Hạn chót ở quá khứ.
- Không giao được khi Đơn vị đó đã có một Nhiệm vụ đang mở trong Nhóm. Các Đơn vị khác nhau giao được song song.
- Mỗi Nhóm có đúng một Đơn vị chủ trì trong số các Nhiệm vụ đang mở. Nhiệm vụ đầu tiên được giao là chủ trì nếu Cán bộ phường không chọn khác; đổi chủ trì được khi Nhiệm vụ chủ trì cũ đóng.
- Không giao được khi Nhóm là Nhóm nguy hại (FR-53) hoặc đã Closed; nút giao bị khóa và hiển thị lý do. Quy tắc này áp dụng cho cả FR-25.
- Nhiệm vụ ở Assigned; Người nhận nhận thông báo (FR-33).
- Danh sách chọn Người nhận chỉ gồm cán bộ của Đơn vị đã chọn và hiển thị số Nhiệm vụ đang mở của mỗi người. `[ASSUMPTION: hiển thị số Nhiệm vụ đang mở khi chọn Người nhận]`
- Đơn vị ở chế độ phối hợp ngoài hệ thống không có Người nhận; Nhiệm vụ đi theo FR-59.

#### FR-25: Giao lại Nhiệm vụ `[CXM-2]`

Cán bộ phường có thể giao một Nhiệm vụ mới cho cùng Đơn vị hoặc Đơn vị khác sau khi Nhiệm vụ trước đã đóng ở Declined (lý do được chấp nhận) hoặc Cancelled. Realizes UJ-4, UJ-7.

**Consequences (testable):**
- Nhiệm vụ mới có Người nhận và Hạn chót mới; Nhiệm vụ cũ giữ nguyên trong lịch sử.
- Phản ánh giữ trạng thái hiện tại (Received hoặc In Progress) khi giao lại.
- Không giao lại được khi Nhóm là Nhóm nguy hại (FR-23).

#### FR-43: Thu hồi Nhiệm vụ `[CXM-2]`

Cán bộ phường có thể thu hồi một Nhiệm vụ ở Assigned, Accepted, Returned hoặc On Hold, kèm lý do bắt buộc. Realizes UJ-7, UJ-9.

**Consequences (testable):**
- Nhiệm vụ chuyển sang Cancelled và không đổi trạng thái được nữa.
- Người nhận nhận thông báo kèm lý do (FR-33).
- Phản ánh giữ trạng thái hiện tại; Người gửi không nhận thông báo. Nếu sau khi thu hồi, mọi Nhiệm vụ còn lại đã Approved, Nhóm sang Completed (§4.1).
- Không thu hồi được Nhiệm vụ ở Submitted; Cán bộ phường phải Nghiệm thu trước (FR-30). Ngoại lệ: Nhiệm vụ ở Submitted bị chuyển On Hold khi Nhóm nhận Cờ nguy hại (FR-53), và từ On Hold thu hồi được.
- Khi Cán bộ phường xác nhận Cờ nguy hại (FR-52), hệ thống thu hồi Nhiệm vụ On Hold của Nhóm với lý do "Phát hiện chất thải nguy hại", ghi người thao tác là Cán bộ phường đã xác nhận.

### 5.7 Nhận hoặc từ chối nhiệm vụ (nhóm nghiệp vụ 7)

**Mô tả:** Cán bộ phòng ban xem nhiệm vụ của mình. Người nhận chấp nhận Nhiệm vụ hoặc từ chối kèm lý do. Cán bộ phường xét lý do. Realizes UJ-3, UJ-4. `[CXM-2]`

#### FR-42: Cán bộ phòng ban xem nhiệm vụ của mình `[CXM-2]`

Cán bộ phòng ban có thể xem danh sách và chi tiết các Nhiệm vụ mà mình là Người nhận. Realizes UJ-3.

**Consequences (testable):**
- Danh sách lọc được theo trạng thái nhiệm vụ và Nhiệm vụ quá hạn.
- Lần đầu Người nhận mở chi tiết một Nhiệm vụ, hệ thống ghi Mốc đã đọc (FR-62).
- Chi tiết Nhiệm vụ gồm: ảnh trước (trừ ảnh bị loại), vị trí trên bản đồ, mô tả, Loại phản ánh, Mức cuối, Hạn chót, vai trò chủ trì hoặc phối hợp, các Đơn vị khác đang xử lý cùng Nhóm, kết quả Xác minh hiện trường (nếu có), lý do các lần bị trả lại, Người đi cùng của lần nộp gần nhất (nếu có).
- Người nhận có nút "Báo chất thải nguy hại" trên Nhiệm vụ ở Assigned, Accepted hoặc Returned (FR-51).
- Nhiệm vụ ở On Hold hiển thị cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải". Nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, cảnh báo có thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" và nút "Gọi Công ty môi trường" khi cấu hình có số (FR-64). Gọi từ đây thì app không hỏi, không ghi mốc. Không có nút chấp nhận, từ chối hay nộp Minh chứng. Bản nháp Minh chứng chờ gửi lại (NFR-10) của Nhiệm vụ đã sang On Hold hoặc Cancelled không gửi được; app báo lý do và giữ bản nháp.

#### FR-26: Chấp nhận Nhiệm vụ `[CXM-2]`

Người nhận có thể chấp nhận một Nhiệm vụ ở Assigned. Realizes UJ-3.

**Consequences (testable):**
- Nhiệm vụ chuyển sang Accepted.
- Nếu Nhóm phản ánh đang ở Received, mọi Phản ánh trong Nhóm chuyển sang In Progress và mọi Người gửi nhận thông báo.

#### FR-27: Từ chối Nhiệm vụ kèm lý do `[CXM-2]`

Người nhận có thể từ chối một Nhiệm vụ ở Assigned, kèm lý do bắt buộc. Realizes UJ-4.

**Consequences (testable):**
- Nhiệm vụ chuyển sang Declined và vẫn là Nhiệm vụ đang mở cho đến khi được xét; không từ chối được khi thiếu lý do.
- Cán bộ phụ trách nhận thông báo cần xét lý do (FR-34).
- Không từ chối được Nhiệm vụ đã Accepted. `[ASSUMPTION: chỉ từ chối được ở Assigned]`

#### FR-28: Xét lý do từ chối `[CXM-2]`

Cán bộ phường có thể chấp nhận hoặc không chấp nhận lý do từ chối của một Nhiệm vụ ở Declined. Realizes UJ-4.

**Consequences (testable):**
- Chấp nhận: Nhiệm vụ đóng, giữ Declined; Cán bộ phường được đưa tới bước giao lại (FR-25).
- Không chấp nhận: Nhiệm vụ chuyển sang Accepted với cùng Người nhận và Hạn chót.
- Người nhận nhận thông báo kết quả xét trong cả hai trường hợp (FR-33).
- Khi Nhóm là Nhóm nguy hại, Cán bộ phường chỉ chấp nhận được lý do; "không chấp nhận" bị khóa cho đến khi Cờ sang Đã gỡ hoặc Đã xử lý (FR-53).

### 5.8 Nghiệm thu (nhóm nghiệp vụ 8)

**Mô tả:** Người nhận nộp Minh chứng có ảnh sau xử lý, và ghi Người đi cùng nếu có (FR-24). Cán bộ phường kiểm tra hiện trường, so ảnh trước và sau, rồi duyệt hoặc trả lại. Nghiệm thu là quyết định cuối; Admin không tham gia (quyết định 1). Realizes UJ-3, UJ-5. `[CXM-3]`

#### FR-29: Nộp Minh chứng `[CXM-2]` `[CXM-3]`

Người nhận có thể nộp Minh chứng cho một Nhiệm vụ ở Accepted hoặc Returned. Realizes UJ-3.

**Consequences (testable):**
- Không nộp được khi không có ít nhất một ảnh sau xử lý.
- Ảnh Minh chứng phải chụp trực tiếp trong app, kèm vị trí GPS và thời điểm chụp. `[ASSUMPTION: ảnh Minh chứng phải chụp trực tiếp, để chống nộp ảnh cũ]`
- Khi nộp, Người nhận ghi được Người đi cùng (FR-24).
- Nhiệm vụ chuyển sang Submitted; Cán bộ phụ trách nhận thông báo (FR-34).
- Nộp thất bại vì mất mạng thì Minh chứng được giữ làm bản nháp để nộp lại (NFR-10).

#### FR-24: Ghi Người đi cùng `[CXM-2]`

Người nhận có thể ghi Người đi cùng khi nộp Minh chứng. Realizes UJ-3. Quyết định 58, 24/12/2026.

**Consequences (testable):**
- Chỉ chọn được Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, đang không bị khóa, và không phải chính Người nhận. Có thể không chọn ai. `[ASSUMPTION: Người đi cùng chỉ chọn trong cùng Đơn vị]`
- Mỗi lần nộp, kể cả nộp lại sau khi bị trả lại, lưu danh sách Người đi cùng của lần đó. Lịch sử giữ các lần trước.
- Người đi cùng không thấy Nhiệm vụ trong app và không thao tác trên Nhiệm vụ. Họ chỉ nhận một loại thông báo: khi Nhiệm vụ chuyển On Hold (FR-33).
- Chi tiết Nhiệm vụ trên web và màn Nghiệm thu hiển thị Người đi cùng của lần nộp gần nhất.

#### FR-30: Kiểm tra hiện trường và Nghiệm thu `[CXM-2]` `[CXM-3]`

Cán bộ phường có thể xem ảnh trước (từ các Phản ánh trong Nhóm) và ảnh sau (từ Minh chứng) cạnh nhau, ghi kết quả Kiểm tra hiện trường, rồi duyệt hoặc trả lại Nhiệm vụ ở Submitted. Realizes UJ-3, UJ-5. Quyết định 1.

**Consequences (testable):**
- Duyệt: Nhiệm vụ chuyển sang Approved. Nếu mọi Nhiệm vụ khác của Nhóm đã Approved hoặc đóng và Nhóm không là Nhóm nguy hại, mọi Phản ánh trong Nhóm chuyển sang Completed và mọi Người gửi nhận thông báo kèm ít nhất một ảnh sau xử lý (lấy từ Minh chứng của Đơn vị chủ trì). Nếu còn Nhiệm vụ đang mở, Nhóm giữ In Progress.
- Trả lại: bắt buộc có lý do; Nhiệm vụ chuyển sang Returned; Phản ánh giữ In Progress; Người nhận nhận thông báo kèm lý do.
- Kết quả Kiểm tra hiện trường (ghi chú, ảnh) lưu cùng quyết định Nghiệm thu, nhưng không bắt buộc ghi trước khi duyệt. `[ASSUMPTION: không bắt buộc ghi kết quả Kiểm tra hiện trường]`

### 5.9 Theo dõi và thông báo (nhóm nghiệp vụ 9)

**Mô tả:** Người dân tự tra cứu tiến độ phản ánh của mình. Hệ thống thông báo cho từng vai trò theo sự kiện, và lưu mọi thông báo trong app. Mọi thay đổi trạng thái được ghi lịch sử. Lãnh đạo xem toàn bộ ở chế độ chỉ xem (FR-61). Hệ thống ghi Mốc đã đọc và Mốc đã xử lý cho từng Nhiệm vụ, Mốc đã trả lời công dân cho từng Nhóm, để Admin, Cán bộ phường và Lãnh đạo theo dõi Người nhận (FR-62). Với việc dọn rác, Người nhận ghi thêm Mốc đã báo Công ty môi trường (FR-64). Realizes UJ-1, UJ-3, UJ-5, UJ-10.

#### FR-31: Người dân tra cứu tiến độ `[CXM-3]`

Người dân có thể xem danh sách phản ánh mình đã gửi, trạng thái hiện tại, các mốc thời gian đổi trạng thái, lý do từ chối (nếu có) và ảnh sau xử lý khi Completed. Realizes UJ-1, UJ-8, UJ-9.

**Consequences (testable):**
- Người dân chỉ thấy phản ánh của chính mình; không thấy Phản ánh của Người gửi khác trong cùng Nhóm, kể cả ảnh. `[ASSUMPTION: Người dân không thấy Phản ánh của người khác trong cùng Nhóm]`
- Người dân không thấy tên Cán bộ phòng ban, Đơn vị xử lý hay nội dung Nhiệm vụ. `[ASSUMPTION: Người dân không thấy thông tin Nhiệm vụ]`
- Phản ánh Closed hiển thị: "Ngoài thẩm quyền của phường", ghi chú của Cán bộ phường nếu có, và tổng đài 1022 của thành phố.
- Phản ánh thuộc Nhóm có Cờ nguy hại Đã xác nhận hiển thị nhãn "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" và lời khuyên an toàn, kèm số 115 (cấp cứu) và 114 (cứu nạn, cứu hộ).

#### FR-32: Thông báo cho Người gửi `[CXM-3]`

Hệ thống có thể gửi thông báo cho Người gửi ở mỗi lần trạng thái phản ánh đổi, kể cả Người gửi của các Phản ánh đã gộp nhóm. Realizes UJ-1, UJ-5, UJ-8, UJ-9.

**Consequences (testable):**
- Có thông báo khi phản ánh sang Received, In Progress, Completed (kèm ảnh sau xử lý), Rejected (kèm lý do), Closed (kèm thông tin ở FR-31), và khi có Yêu cầu bổ sung.
- Nhiều Nhiệm vụ song song không sinh nhiều thông báo: Người gửi chỉ nhận thông báo khi trạng thái của Nhóm đổi.
- Có thông báo khi Cờ nguy hại của Nhóm chuyển Đã xác nhận (kèm lời khuyên an toàn ở FR-31). Người gửi có Phản ánh được gộp vào Nhóm đang có Cờ Đã xác nhận nhận lời khuyên này lúc gộp. Khi Cờ Đã xác nhận bị gỡ, Người gửi đã được cảnh báo nhận thông báo đính chính. Không báo cho Người gửi khi Cờ ở Chờ xác nhận, hoặc khi Cờ Chờ xác nhận bị gỡ.
- Mỗi Người gửi trong một Nhóm n phần tử nhận đúng một thông báo cho mỗi lần đổi trạng thái.
- Ở v1 thông báo cho Người gửi là một mục trong danh sách thông báo của Mini App (FR-44), không đẩy tới điện thoại; Người gửi thấy thông báo khi mở Mini App.

#### FR-33: Thông báo cho Cán bộ phòng ban `[CXM-2]`

Hệ thống có thể gửi thông báo cho Người nhận theo sự kiện của Nhiệm vụ, và cho Người đi cùng khi Nhiệm vụ chuyển On Hold. Realizes UJ-3, UJ-4, UJ-9. Quyết định 11.

**Consequences (testable):**
- Có thông báo cho bốn sự kiện của quyết định 11: có Nhiệm vụ mới; có kết quả xét lý do từ chối; bị trả lại (kèm lý do); sắp quá hạn (FR-39).
- Có thêm thông báo khi Hạn chót đổi (FR-22) và khi Nhiệm vụ bị thu hồi (FR-43). `[ASSUMPTION: thêm hai sự kiện ngoài quyết định 11]`
- Có thông báo nhắc khi Nhiệm vụ chưa được đọc quá Hạn đọc (FR-63); chỉ gửi cho Người nhận.
- Có thông báo ưu tiên cao khi Nhiệm vụ chuyển On Hold (nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường; nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, thêm "Gọi ngay cho đơn vị đang dọn để dừng lại" kèm số điện thoại trong cấu hình) và khi Nhiệm vụ trở lại trạng thái trước sau khi Cờ bị gỡ (FR-53).
- Thông báo mở thẳng tới Nhiệm vụ liên quan trong app. Riêng thông báo On Hold gửi Người đi cùng chứa đủ nội dung ngay trong thông báo, và không mở chi tiết Nhiệm vụ (FR-24).

#### FR-34: Thông báo cho Cán bộ phường `[CXM-4]`

Hệ thống có thể thông báo cho Cán bộ phụ trách khi Admin chuyển một Nhóm cho mình, khi Minh chứng được nộp, khi Nhiệm vụ bị từ chối, khi Nhiệm vụ quá hạn, và khi Người gửi trả lời Yêu cầu bổ sung. Realizes UJ-4, UJ-5. Quyết định 11, 13.

**Consequences (testable):**
- Thông báo cho Cán bộ phường hiển thị trong web, kèm số chưa đọc. `[ASSUMPTION: cán bộ phường chỉ nhận thông báo trong web, không email hay SMS trong v1]` Nếu Cán bộ phường ít mở web, có thể nâng lên email hoặc web push; hỏi ở buổi làm việc (CXM-4).
- Thông báo về Nhiệm vụ bị từ chối và Nhiệm vụ quá hạn hiển thị cho đến khi được xử lý. `[ASSUMPTION: thông báo cần xử lý không tự ẩn]`
- Admin không có thông báo theo sự kiện: Admin thấy số Nhóm ở Submitted trong Hàng chờ (quyết định 53 ngày 23/12/2026) và Cảnh báo đỏ trên web. `[ASSUMPTION: Admin không nhận thông báo riêng ngoài Hàng chờ và Cảnh báo đỏ]`
- Cảnh báo đỏ hiện cho mọi Admin đang hoạt động và cho Cán bộ phụ trách của Nhóm đó (FR-51). Cán bộ phụ trách nhận thêm thông báo khi Nhiệm vụ phối hợp ngoài hệ thống (FR-59) quá Hạn chót mà chưa ghi kết quả.

#### FR-44: Danh sách thông báo trong app

Người dân và Cán bộ phòng ban có thể xem lại mọi thông báo đã nhận trong app, đánh dấu đã đọc, và mở phản ánh hoặc nhiệm vụ liên quan. Realizes UJ-1, UJ-3.

**Consequences (testable):**
- Mọi thông báo ở FR-32 và FR-33 có trong danh sách, kể cả khi thông báo đẩy không đến được (NFR-6).
- Danh sách hiển thị số chưa đọc.

#### FR-45: Người dân đánh giá kết quả xử lý

Người gửi có thể đánh giá kết quả xử lý phản ánh của mình từ 1 đến 5 sao khi phản ánh ở Completed. Realizes UJ-1.

**Consequences (testable):**
- Chỉ đánh giá được khi phản ánh ở Completed. Mỗi Người gửi đánh giá một lần cho mỗi phản ánh của mình, kể cả Người gửi các Phản ánh đã gộp nhóm. `[ASSUMPTION: mỗi Người gửi đánh giá một lần, không sửa]`
- Điểm là số nguyên từ 1 đến 5. Người gửi có thể không đánh giá.
- Cán bộ phường xem được điểm ở chi tiết Nhóm phản ánh và điểm trung bình ở thống kê (FR-37). `[ASSUMPTION: điểm hiển thị cho Cán bộ phường ở chi tiết Nhóm và ở FR-37]`
- Điểm thấp không mở lại phản ánh; phản ánh vẫn ở Completed (§9).

#### FR-35: Lịch sử phản ánh và nhiệm vụ

Hệ thống có thể ghi mọi thay đổi trạng thái phản ánh, trạng thái nhiệm vụ, Mức cuối, Hạn chót, quyền phụ trách, Đề xuất gom, tách hoặc gộp nhóm, Gợi ý phân luồng và quyết định của Cán bộ phường, đóng Nhóm ngoài thẩm quyền, trạng thái Cờ nguy hại kèm nguồn, Kết thúc xử lý nguy hại, các mốc theo dõi ở FR-62, kèm người thao tác và thời điểm. Admin, Cán bộ phụ trách và Lãnh đạo xem được lịch sử đầy đủ của Nhóm phản ánh.

**Consequences (testable):**
- Lịch sử không sửa hay xóa được qua giao diện, kể cả bởi Admin.
- Đủ dữ liệu để tính thời gian từ gửi đến Completed và các số liệu ở FR-38.

#### FR-61: Lãnh đạo xem toàn bộ, chỉ xem `[CXM-4]`

Lãnh đạo có thể xem mọi Nhóm phản ánh ở mọi trạng thái, mọi Nhiệm vụ, lịch sử (FR-35), các mốc theo dõi Người nhận (FR-62), bản đồ điểm nóng, dashboard và thống kê (FR-36, FR-37). Realizes UJ-10. Quyết định 6 ngày 29/10.

**Consequences (testable):**
- Lãnh đạo thấy cùng nội dung như Admin ở các màn hình xem: Hàng chờ, chi tiết Nhóm và Phản ánh, danh sách Nhiệm vụ, danh sách Nhóm nguy hại (FR-13). Danh sách Nhiệm vụ của Lãnh đạo gồm mọi Nhiệm vụ của phường, không giới hạn theo Cán bộ phụ trách như ở FR-22. Không giới hạn theo Lĩnh vực hay Đơn vị xử lý. `[ASSUMPTION: mọi Lãnh đạo xem mọi Lĩnh vực, không chia theo mảng Phó Chủ tịch phụ trách]`
- Lãnh đạo không có thao tác nào làm đổi dữ liệu nghiệp vụ, danh mục hay cấu hình: không tiếp nhận, từ chối, gom, tách, đặt Mức cuối, giao, thu hồi, Nghiệm thu, đóng Nhóm, xác nhận hay gỡ Cờ nguy hại. Quy tắc này kiểm ở server (NFR-4), không chỉ ẩn nút. Lãnh đạo chỉ đổi được mật khẩu và hồ sơ của chính mình (FR-2).
- Lãnh đạo không mở lại được dữ liệu đang ẩn của phản ánh Rejected và ảnh bị loại (FR-41).
- Lãnh đạo không nhận thông báo và không thấy dải Cảnh báo đỏ trong v1; xem Nhóm nguy hại qua danh sách (FR-13). `[ASSUMPTION: Lãnh đạo không nhận thông báo trong v1]`
- Tài khoản Lãnh đạo do Admin tạo (FR-3) và đăng nhập trên web (FR-2).
- Nội dung đồng ý ở FR-8 nêu Lãnh đạo UBND phường trong danh sách người được xem phản ánh.

#### FR-62: Theo dõi Người nhận: đã đọc, đã xử lý, đã trả lời công dân `[CXM-2]`

Hệ thống có thể ghi Mốc đã đọc và Mốc đã xử lý cho mỗi Nhiệm vụ của Đơn vị xử lý ở chế độ trong hệ thống, ghi Mốc đã trả lời công dân cho mỗi Nhóm phản ánh, và Admin, Cán bộ phường, Lãnh đạo có thể xem các mốc đó theo từng Người nhận. Realizes UJ-10. Quyết định 7 ngày 29/10.

**Consequences (testable):**
- Mốc đã đọc: ghi lần đầu Người nhận mở chi tiết Nhiệm vụ trong app mobile (FR-42). Nếu Người nhận chấp nhận, từ chối hoặc báo chất thải nguy hại khi Nhiệm vụ chưa có mốc, mốc được ghi tại thời điểm đó. Thông báo đẩy tới máy, hoặc đánh dấu đã đọc ở danh sách thông báo (FR-44), không tính là đã đọc. `[ASSUMPTION: "người phụ trách" trong yêu cầu của phường là Người nhận của Nhiệm vụ]`
- Mốc đã xử lý: thời điểm nộp Minh chứng gần nhất (FR-29), chỉ hiển thị khi Nhiệm vụ đang ở Submitted hoặc Approved. Nhiệm vụ ở trạng thái khác, kể cả Returned, On Hold và Cancelled, hiển thị "chưa xử lý"; các lần nộp cũ vẫn có trong lịch sử. `[ASSUMPTION: "đã xử lý" là đã nộp Minh chứng, chưa cần Nghiệm thu]`
- Mốc đã trả lời công dân: ghi trên Nhóm khi Nhóm sang Completed hoặc Closed và thông báo kết quả đã gửi cho mọi Người gửi (FR-30, FR-55, FR-56, FR-32). Mốc hiển thị ở chi tiết Nhóm, và trên dòng Nhiệm vụ của Đơn vị chủ trì nếu Nhóm có Nhiệm vụ đó. WRMS chưa có nội dung trả lời bằng chữ do cán bộ soạn, và không có hạn trả lời công dân riêng: không ai được nhắc khi Nhiệm vụ ở Submitted chờ Nghiệm thu lâu. `[ASSUMPTION: "đã trả lời công dân" là thông báo kết quả Completed hoặc Closed đã gửi, không có hạn trả lời riêng; ai soạn câu trả lời, có cần nội dung chữ và hạn riêng không chờ phường, §14 câu 32, 33]`
- Chi tiết Nhóm và danh sách Nhiệm vụ (FR-22) hiển thị các mốc kèm thời điểm, kể cả Mốc đã báo Công ty môi trường (FR-64). Danh sách lọc được theo "chưa đọc", "chưa xử lý", Đơn vị xử lý và Người nhận.
- Cán bộ phường xem trong phạm vi của FR-22; Admin và Lãnh đạo xem mọi Nhiệm vụ (FR-61). Cán bộ phòng ban không xem được mốc của người khác.
- Nhiệm vụ phối hợp ngoài hệ thống (FR-59) không có Người nhận nên không có Mốc đã đọc và Mốc đã xử lý; thời điểm "đã báo" và "đã ghi kết quả" hiển thị ở cùng vị trí.
- Các mốc ghi vào lịch sử (FR-35) và không sửa được qua giao diện.

#### FR-64: Ghi Mốc đã báo Công ty môi trường `[CXM-2]`

Người nhận có thể gọi Công ty môi trường từ app và ghi Mốc đã báo Công ty môi trường. Admin, Cán bộ phường và Lãnh đạo xem mốc này để theo dõi tiến độ. Realizes UJ-3, UJ-10. Quyết định 59, 24/12/2026.

**Consequences (testable):**
- Chỉ áp dụng cho Nhiệm vụ có Người nhận, thuộc Nhóm của Lĩnh vực thí điểm. `[ASSUMPTION: chỉ việc dọn rác cần báo Công ty môi trường]`
- Khi Nhiệm vụ ở Accepted hoặc Returned, chi tiết Nhiệm vụ có nút "Gọi Công ty môi trường". Nút mở màn hình quay số của máy, điền sẵn số trong cấu hình. Cấu hình chưa có số thì không hiện nút. `[ASSUMPTION: chỉ ghi mốc ở Accepted hoặc Returned]`
- Bấm gọi chưa ghi mốc. Khi Người nhận quay lại app, app hỏi "Đã báo được chưa?":
  - Chọn "Đã báo": app mở form ghi mốc, kênh điền sẵn "gọi điện".
  - Chọn "Chưa": app không ghi gì.
- Người nhận cũng ghi được mốc mà không qua nút gọi, giống "đã báo" ở FR-59. Form có kênh (gọi điện, trực tiếp, văn bản) và ghi chú không bắt buộc. Thời điểm là giờ hệ thống lúc lưu.
- Báo lại thì ghi thêm một lần, ví dụ sau khi Nhiệm vụ bị trả lại. Mốc hiện lần gần nhất. Các lần trước có trong lịch sử (FR-35). Không sửa, không xóa mốc qua giao diện.
- Mốc không bắt buộc: chưa có mốc vẫn nộp Minh chứng được (FR-29). Hệ thống không nhắc. Mốc không vào dashboard, thống kê hay số liệu đo SM (FR-37, FR-38).
- Mốc hiện cạnh Mốc đã đọc và Mốc đã xử lý, cùng chỗ và cùng phạm vi xem như FR-62. Chưa có mốc thì hiện "—". Người nhận thấy lần báo gần nhất trên chi tiết Nhiệm vụ.

### 5.10 Bản đồ điểm nóng, dashboard và thống kê (nhóm nghiệp vụ 10)

**Mô tả:** Admin và Lãnh đạo xem toàn phường; Cán bộ phường xem trong phạm vi các Nhóm mình phụ trách (chốt 13/11/2026 theo đơn đăng ký, thay quyết định 3 "Admin không truy cập"). Bản đồ điểm nóng là thành phần đầu tiên bị cắt nếu trễ tiến độ (§10.3). Giá trị của nhóm nghiệp vụ này phụ thuộc lượng phản ánh thực tế.

#### FR-36: Bản đồ điểm nóng `[CXM-1]`

Admin, Cán bộ phường và Lãnh đạo có thể xem bản đồ mật độ phản ánh trong phường, lọc theo Lĩnh vực, Loại phản ánh, trạng thái phản ánh và khoảng thời gian.

**Consequences (testable):**
- Admin và Lãnh đạo thấy phản ánh của toàn phường. Cán bộ phường chỉ thấy phản ánh thuộc các Nhóm mình phụ trách (FR-18).
- Phản ánh Rejected đã bị xóa dữ liệu chi tiết hiển thị theo Khu vực, không theo tọa độ chính xác.
- Nhấn vào một điểm mở được Nhóm phản ánh tương ứng.

#### FR-37: Dashboard và thống kê `[CXM-1]`

Admin, Cán bộ phường và Lãnh đạo có thể xem số liệu theo Loại phản ánh, trạng thái phản ánh, Mức ưu tiên, Khu vực, thời gian xử lý, Nhiệm vụ quá hạn và phản ánh bị từ chối, trong một khoảng thời gian chọn được.

**Consequences (testable):**
- Admin và Lãnh đạo thấy số liệu toàn phường. Cán bộ phường chỉ thấy số liệu của các Nhóm mình phụ trách; phản ánh bị từ chối và Nhóm chưa được chuyển không nằm trong số liệu của Cán bộ phường (FR-18).
- Thời gian xử lý tính từ lúc Nhóm sang Received đến lúc sang Completed. `[ASSUMPTION: định nghĩa thời gian xử lý]`
- Mọi con số trên dashboard tính lại được từ lịch sử (FR-35).
- Số liệu phản ánh bị từ chối vẫn đúng sau khi dữ liệu chi tiết đã bị xóa (FR-41).
- Có điểm đánh giá trung bình của Người gửi (FR-45) theo Loại phản ánh và Khu vực.
- Có số Nhóm Closed theo Loại phản ánh. Nhóm Closed không tính vào thời gian xử lý.
- Có số Nhiệm vụ, thời gian xử lý và tỷ lệ đúng hạn theo Đơn vị xử lý.
- Có trung vị thời gian từ lúc giao đến Mốc đã đọc và đến Mốc đã xử lý, và số Nhiệm vụ đã bị nhắc quá hạn đọc, theo Đơn vị xử lý (FR-62, FR-63).
- Có số Cờ nguy hại theo nguồn (AI Module, Người nhận, Cán bộ phường, gộp nhóm) và kết quả (xác nhận, gỡ), thời gian từ Cờ đến xác nhận và đến Kết thúc xử lý nguy hại.

#### FR-38: Số liệu đo tiêu chí thành công

Hệ thống có thể ghi và xuất số liệu cần cho SM-1 đến SM-4, và xuất lịch sử (FR-35) để tính SM-R4.

**Consequences (testable):**
- Ghi thời điểm Admin mở và đóng chi tiết từng Phản ánh trong Nhóm trước khi tiếp nhận hoặc từ chối, để tính thời gian xem thực và số Phản ánh được mở mỗi Nhóm (SM-1).
- Ghi Đề xuất gom của AI và Nhóm cuối cùng sau khi Admin xác nhận, bác, tách, gộp (SM-2).
- Ghi thời điểm của lần nộp Minh chứng được duyệt, để so với Hạn chót (SM-3).
- Ghi lần đầu Người gửi mở phản ánh sau khi phản ánh sang Completed hoặc Closed (SM-4).
- Ghi Gợi ý phân luồng và danh sách Đơn vị cuối cùng Cán bộ phường giao, để tính SM-R6.
- Ghi nhãn "nguy hại", "y tế" của AI Module và quyết định xác nhận hoặc gỡ Cờ của Admin hoặc Cán bộ phường, để tính SM-C5 và đối chiếu SM-R5 khi có thí điểm.
- Số liệu xuất ra dạng bảng CSV để nhóm phân tích ngoài hệ thống. `[ASSUMPTION: xuất CSV]` Chỉ Admin xuất được. `[ASSUMPTION: chỉ Admin xuất CSV]`

### 5.11 Tác vụ tự động theo thời gian (nhóm nghiệp vụ 11)

**Mô tả:** System Timer chạy định kỳ để nhắc Nhiệm vụ chưa đọc, nhắc hạn, báo quá hạn và xóa dữ liệu hết hạn. Realizes UJ-3, UJ-7, UJ-10.

#### FR-39: Nhắc sắp quá hạn `[CXM-2]`

System Timer có thể nhắc Người nhận khi một Nhiệm vụ ở Assigned, Accepted hoặc Returned còn 24 giờ đến Hạn chót. Realizes UJ-3. Quyết định 11.

**Consequences (testable):**
- Mốc nhắc mặc định 24 giờ, đặt trong cấu hình. `[ASSUMPTION: mốc 24 giờ là đề xuất trong quyết định 11, chưa chốt]`
- Nhiệm vụ có Hạn chót cách lúc giao dưới 24 giờ được nhắc ngay khi giao. `[ASSUMPTION: Hạn chót gần thì nhắc ngay]`
- Mỗi Nhiệm vụ chỉ nhận một lần nhắc cho mỗi Hạn chót. Nhiệm vụ ở Submitted, Declined, Approved, Cancelled, On Hold không được nhắc.

#### FR-40: Báo quá hạn `[CXM-2]`

System Timer có thể đánh dấu Nhiệm vụ quá hạn và báo cho Cán bộ phụ trách. Realizes UJ-7. Quyết định 11.

**Consequences (testable):**
- Nhiệm vụ quá hạn hiển thị nhãn quá hạn trong danh sách của Cán bộ phường (FR-22) và của Cán bộ phòng ban (FR-42).
- Thông báo quá hạn gửi một lần cho mỗi Hạn chót.
- Nhiệm vụ ở Submitted đang chờ Nghiệm thu không bị đánh dấu quá hạn. Nếu bị Returned sau Hạn chót, Nhiệm vụ quá hạn ngay; Cán bộ phường nên đổi Hạn chót khi trả lại.
- Nhiệm vụ ở On Hold không bị đánh dấu quá hạn. Khi trở lại sau khi Cờ bị gỡ, Nhiệm vụ không thể có Hạn chót ở quá khứ (FR-52).

#### FR-63: Nhắc Nhiệm vụ chưa đọc `[CXM-2]`

System Timer có thể nhắc Người nhận khi một Nhiệm vụ ở Assigned chưa có Mốc đã đọc sau Hạn đọc kể từ lúc giao. Realizes UJ-10. Quyết định 7 ngày 29/10.

**Consequences (testable):**
- Hạn đọc mặc định 4 giờ, tính theo đồng hồ, không theo lịch ngày làm việc; đặt trong cấu hình. `[ASSUMPTION: Hạn đọc 4 giờ theo đồng hồ; chờ phường trả lời "quá thời gian chưa nhận tin là bao lâu", §14 câu 33]`
- Mỗi Nhiệm vụ chỉ nhận một lần nhắc chưa đọc. Nhắc gửi qua thông báo đẩy và có trong danh sách thông báo (FR-33, FR-44).
- Sau lần nhắc, Nhiệm vụ mang nhãn "quá hạn đọc" trong danh sách của Cán bộ phường và Lãnh đạo (FR-22, FR-62). Nhãn mất khi Nhiệm vụ có Mốc đã đọc hoặc rời Assigned. Cán bộ phụ trách không nhận thông báo riêng cho việc này. `[ASSUMPTION: quá hạn đọc chỉ hiện nhãn, không báo riêng Cán bộ phụ trách]`
- Chỉ Nhiệm vụ ở Assigned của Đơn vị ở chế độ trong hệ thống được nhắc. Nhiệm vụ phối hợp ngoài hệ thống (FR-59) không được nhắc. Nhiệm vụ trở lại Assigned từ On Hold (FR-52) thì Hạn đọc tính lại từ lúc trở lại; nếu Nhiệm vụ đã được nhắc trước khi tạm dừng thì không nhắc lần hai.
- Nhắc sắp quá hạn (FR-39) và báo quá hạn (FR-40) giữ nguyên. FR-63 chỉ thêm một lần nhắc sớm hơn cho Nhiệm vụ chưa ai mở.

#### FR-41: Ẩn và xóa dữ liệu hết hạn

Phản ánh Rejected và ảnh bị Admin loại (FR-15) bị ẩn ngay khỏi mọi màn hình. Sau 90 ngày, System Timer xóa ảnh, mô tả, tọa độ chính xác và vị trí nhập tay của chúng. Quyết định 15, đổi ngày 23/10/2026: mốc xóa hẳn sau 48 giờ đổi thành ẩn 90 ngày rồi xóa.

**Consequences (testable):**
- Trong 90 ngày kể từ lúc Admin từ chối phản ánh hoặc loại ảnh, ảnh, mô tả, tọa độ chính xác và vị trí nhập tay không hiển thị ở Hàng chờ, bản đồ, thống kê hay app của Người dân.
- Trong 90 ngày đó, Admin mở lại được dữ liệu đang ẩn khi cần trả lời khiếu nại, và mỗi lần mở được ghi lịch sử (FR-35). `[ASSUMPTION: chỉ Admin mở lại được dữ liệu đang ẩn, có ghi lịch sử]`
- Sau khi xóa, Phản ánh Rejected vẫn giữ Loại phản ánh, lý do từ chối, thời điểm và Khu vực; Người gửi vẫn xem được lý do.
- Ảnh bị gắn cờ mà Admin chưa quyết định thì không bị ẩn hay xóa. `[ASSUMPTION: ảnh gắn cờ chưa quyết định không bị ẩn hay xóa]`
- Dữ liệu đã xóa không khôi phục được và không xuất hiện trong bản sao lưu tạo sau thời điểm xóa. `[ASSUMPTION: cách xử lý bản sao lưu cũ chốt ở kiến trúc]`
- Phản ánh Rejected và ảnh bị loại không được dùng làm dữ liệu huấn luyện hay đánh giá, kể cả trong 90 ngày ẩn. Quy tắc này loại luôn một nguồn ảnh không hợp lệ có thể dùng cho Sàng lọc (§14, câu 9).

**Căn cứ:** mốc 90 ngày lấy theo thời hiệu khiếu nại 90 ngày của Luật Khiếu nại 2011, để phường còn dữ liệu nếu Người gửi khiếu nại việc bị từ chối. WRMS không xử lý khiếu nại (§8.3). Việc giữ và xóa dữ liệu tuân theo Luật Bảo vệ dữ liệu cá nhân 91/2025/QH15 và Nghị định 356/2025/NĐ-CP (§8.1). `[NOTE FOR PM: cần GVHD hoặc phường xác nhận việc từ chối một phản ánh hiện trường có thuộc diện khiếu nại theo Luật Khiếu nại 2011 không. Nếu không, mốc 90 ngày vẫn dùng được như một lựa chọn thiết kế, nhưng phải bỏ phần căn cứ này.]`

### 5.12 Phân luồng, ngoài thẩm quyền và chất thải nguy hại (nhóm nghiệp vụ 12)

**Mô tả:** Ba phần. (A) Phân luồng: bảng quy tắc gợi ý Đơn vị chủ trì và Đơn vị phối hợp cho mỗi Nhóm; Cán bộ phường xác nhận rồi giao Nhiệm vụ song song (`de-xuat-phan-luong-2026-10-29.md`). (B) Ngoài thẩm quyền: Admin hoặc Cán bộ phụ trách đóng Nhóm và báo Người dân; phường tự chuyển lên cấp trên ngoài hệ thống. (C) Chất thải nguy hại: Cờ, Cảnh báo đỏ, khóa giao việc nội bộ, rồi một bước Kết thúc xử lý nguy hại; việc phối hợp thu gom do phường làm ngoài hệ thống. WRMS không gửi dữ liệu ra ngoài, không tích hợp, không cấp tài khoản cho cơ quan ngoài phường (§9). Nguồn Cờ nguy hại từ AI ở FR-50 (nhóm nghiệp vụ 3). FR-46 đến FR-49 và FR-54 đã bỏ ngày 29/10/2026. Realizes UJ-2, UJ-8, UJ-9. `[CXM-2]`

**A. Phân luồng**

#### FR-57: Bảng quy tắc phân luồng `[CXM-2]`

Admin có thể quản lý bảng quy tắc phân luồng: Đơn vị chủ trì mặc định cho mỗi Lĩnh vực, và các quy tắc thêm Đơn vị phối hợp. Realizes UJ-6, UJ-8. Quyết định 12, 14 ngày 29/10.

**Consequences (testable):**
- Mỗi Lĩnh vực có đúng một Đơn vị chủ trì mặc định. Mặc định khi cài đặt: Phòng Kinh tế, Hạ tầng và Đô thị cho cả 5 Lĩnh vực môi trường.
- Mỗi quy tắc phối hợp gồm điều kiện và một Đơn vị phối hợp. Điều kiện ghép bằng "và" từ: Loại phản ánh; từ khóa trong mô tả (so sau khi bỏ dấu, viết thường); khung giờ gửi; Cờ nguy hại. Một quy tắc không có điều kiện nghĩa là "luôn luôn" cho Lĩnh vực đó.
- Nhãn ảnh không là điều kiện của quy tắc: nó chỉ gợi ý sửa Loại phản ánh, rồi bảng quy tắc chạy lại (FR-58, FR-60; `de-xuat-phan-luong-2026-10-29.md` §3). PRD trước 11/11 liệt kê nhãn ảnh trong các điều kiện; không quy tắc mặc định nào dùng nó.
- Dữ liệu mặc định là bảng ở §3 của `de-xuat-phan-luong-2026-10-29.md`. Khung giờ đêm mặc định 22:00 đến 06:00. `[ASSUMPTION: bảng quy tắc và khung giờ đêm mặc định, chờ phường xác nhận]`
- Sửa bảng chỉ áp cho Nhóm tiếp nhận sau lúc sửa; Gợi ý phân luồng đã tạo không đổi. Mỗi lần sửa ghi lịch sử.
- Không dùng model học máy cho phân luồng. Lý do: khoảng 100 phản ánh mỗi tháng, không có dữ liệu huấn luyện (quyết định 10 ngày 29/10).

#### FR-58: Gợi ý phân luồng và xác nhận `[CXM-2]`

Hệ thống có thể tạo Gợi ý phân luồng cho mỗi Nhóm phản ánh, và Cán bộ phường có thể xác nhận hoặc sửa gợi ý trước khi giao Nhiệm vụ. Realizes UJ-2, UJ-8. Quyết định 5 ngày 29/10.

**Consequences (testable):**
- Gợi ý có một Đơn vị chủ trì và không hoặc nhiều Đơn vị phối hợp, mỗi đơn vị kèm lý do đọc được, ví dụ "từ khóa: karaoke", "gửi lúc 23:10", "Cờ nguy hại".
- Gợi ý tạo lúc Phản ánh vào Hàng chờ, tính lại khi có kết quả AI Module, khi Nhóm gộp thêm Phản ánh, hoặc khi Admin hay Cán bộ phụ trách sửa Loại phản ánh. Gợi ý tính trên hợp các Phản ánh của Nhóm.
- Nhóm không khớp quy tắc phối hợp nào chỉ có Đơn vị chủ trì.
- Nhãn ảnh của AI Module (FR-60) dùng để gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh khi Người dân chọn sai loại; Nhãn ảnh không tự đổi Loại phản ánh. `[ASSUMPTION: nhãn ảnh chỉ gợi ý sửa loại]`
- Cán bộ phường bỏ hoặc thêm đơn vị, đổi Đơn vị chủ trì, rồi bấm giao; hệ thống mở bước giao Nhiệm vụ (FR-23, FR-59) cho từng đơn vị đã chọn.
- Gợi ý và danh sách đơn vị cuối cùng lưu riêng, để đo SM-R6 (FR-38).
- AI Module lỗi thì vẫn có Gợi ý từ Loại phản ánh, từ khóa và giờ gửi (FR-12).

#### FR-59: Nhiệm vụ phối hợp ngoài hệ thống `[CXM-2]`

Cán bộ phường có thể giao Nhiệm vụ cho Đơn vị xử lý ở chế độ phối hợp ngoài hệ thống (mặc định là Công an phường), và tự ghi việc đã báo và kết quả. Realizes UJ-8. Quyết định 13 ngày 29/10.

**Consequences (testable):**
- Nhiệm vụ không có Người nhận và không gửi thông báo cho ai ngoài Cán bộ phụ trách. Hạn chót điền sẵn như FR-23.
- Cán bộ phường ghi "đã báo" kèm thời điểm, kênh (gọi điện, trực tiếp, văn bản) và ghi chú; Nhiệm vụ sang Accepted, và Nhóm ở Received sang In Progress.
- Cán bộ phường ghi kết quả đơn vị báo lại kèm ghi chú, ảnh nếu có; Nhiệm vụ sang Approved. Hoặc thu hồi theo FR-43.
- Không có Minh chứng bắt buộc, không có Nghiệm thu, không có On Hold. Quá Hạn chót mà chưa có kết quả thì Cán bộ phụ trách được báo (FR-34).
- Nhiệm vụ phối hợp ngoài hệ thống không là Đơn vị chủ trì được. `[ASSUMPTION: đơn vị ngoài hệ thống không chủ trì]`

**B. Ngoài thẩm quyền**

#### FR-56: Đóng Nhóm ngoài thẩm quyền `[CXM-2]` `[CXM-3]`

Admin có thể đóng một Nhóm phản ánh ở Submitted, và Cán bộ phụ trách có thể đóng Nhóm ở Received hoặc In Progress, với lý do "Ngoài thẩm quyền", kèm ghi chú tùy chọn. Realizes UJ-8. Quyết định 2 ngày 29/10.

**Consequences (testable):**
- Nhóm sang Closed (§4.1); mọi Người gửi nhận thông báo kèm ghi chú (FR-31, FR-32).
- Không đóng được khi Nhóm có Nhiệm vụ đang mở; Cán bộ phường thu hồi (FR-43) hoặc xét xong lý do từ chối (FR-28) trước. Không đóng được Nhóm nguy hại.
- Ghi chú là chữ tự do, ví dụ "đã báo tổng đài 1022 của thành phố". WRMS không có danh bạ cơ quan, không lưu số văn bản, không theo dõi kết quả ở cấp trên.
- Closed là trạng thái kết thúc; không mở lại, không gom Phản ánh mới vào.

**C. Chất thải nguy hại**

#### FR-51: Cờ nguy hại và Cảnh báo đỏ

Hệ thống có thể gắn Cờ nguy hại cho một Nhóm phản ánh từ bốn nguồn, và bật Cảnh báo đỏ cho Admin và Cán bộ phụ trách khi Cờ ở Chờ xác nhận. Realizes UJ-9.

**Consequences (testable):**
- Bốn nguồn. (1) AI Module (FR-50). (2) Người nhận bấm "Báo chất thải nguy hại" (FR-42), kèm ít nhất một ảnh chụp trực tiếp trong app và ghi chú. (3) Admin gắn tay trên Nhóm ở Submitted, hoặc Cán bộ phụ trách gắn tay trên Nhóm ở Received hoặc In Progress, kèm lý do; hệ thống tạo Cờ Chờ xác nhận rồi xác nhận ngay trong cùng thao tác (FR-52), nên Nhiệm vụ đang mở đi qua On Hold rồi sang Cancelled. (4) Gộp một Nhóm có Cờ Chờ xác nhận vào Nhóm khác (FR-50).
- Cảnh báo đỏ là dải đỏ cố định trên mọi trang web của mọi tài khoản Admin không bị khóa và của Cán bộ phụ trách Nhóm đó, ghi nguồn, Loại phản ánh, địa chỉ, thời gian từ lúc gắn Cờ, nhãn và ảnh có nhãn (nếu nguồn là AI), Đề xuất gom chờ duyệt và Nhiệm vụ đang mở của Nhóm đích (nếu có), và nút mở Nhóm. Dải hiện theo trạng thái Cờ: người đăng nhập sau vẫn thấy. Cảnh báo không tắt bằng "đã đọc"; chỉ tắt khi Cờ được xác nhận hoặc gỡ.
- Nếu trình duyệt đã được cho phép, web phát thông báo trình duyệt và âm báo khi có Cảnh báo đỏ mới. Không có SMS, email hay Zalo trong v1. `[ASSUMPTION: Cảnh báo đỏ chỉ trên web trong v1]` `[NOTE FOR PM: Cán bộ phường chỉ nhận thông báo trên web (FR-34). Nếu không ai mở web, Cảnh báo đỏ có thể trễ cả buổi. Cần hỏi phường độ trễ này có chấp nhận được không, hoặc thêm SMS hay Zalo cho riêng Cảnh báo đỏ (§14, câu 26).]`
- Gắn Cờ Chờ xác nhận chuyển mọi Nhiệm vụ đang mở của Nhóm ở Assigned, Accepted, Submitted hoặc Returned sang On Hold (FR-53).
- Mỗi Nhóm có tối đa một Cờ. Nguồn mới đến khi Cờ đang Chờ xác nhận hoặc Đã xác nhận chỉ được ghi thêm vào Cờ hiện có. Nguồn mới đến khi Cờ ở Đã gỡ hoặc Đã xử lý đưa Cờ về Chờ xác nhận, như với Nhóm chưa có Cờ.

#### FR-52: Xác nhận hoặc gỡ Cờ nguy hại

Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách (với Nhóm đã chuyển) có thể xác nhận hoặc gỡ một Cờ nguy hại Chờ xác nhận; Cán bộ phụ trách có thể gỡ một Cờ Đã xác nhận. Realizes UJ-9.

**Consequences (testable):**
- Khi Nhóm còn Đề xuất gom chờ duyệt, nút xác nhận và nút gỡ bị khóa cho đến khi Admin xác nhận hoặc bác Đề xuất gom (FR-14).
- Admin xác nhận trên Nhóm ở Submitted thì phải chọn Cán bộ phụ trách trong cùng thao tác; Nhóm được tiếp nhận trước (FR-16).
- Xác nhận: Cờ sang Đã xác nhận; mọi Nhiệm vụ On Hold của Nhóm chuyển Cancelled (FR-43); Nhóm ở Received sang In Progress; mọi Người gửi được báo (FR-32). Nhiệm vụ phối hợp ngoài hệ thống (FR-59) giữ nguyên. Việc phối hợp thu gom do phường làm ngoài hệ thống.
- Gỡ Cờ Chờ xác nhận: bắt buộc lý do. Nếu trong nguồn có Cán bộ phòng ban (người đã thấy tận mắt), bắt buộc thêm ít nhất một ảnh mới chụp tại hiện trường, có thời điểm và vị trí. Nếu nguồn chỉ là AI Module hoặc gộp nhóm, Admin hoặc Cán bộ phụ trách gỡ được tại bàn, chọn ảnh có sẵn của Phản ánh làm bằng chứng. `[ASSUMPTION: gỡ Cờ chỉ từ AI không cần ra hiện trường]`
- Gỡ: Cờ sang Đã gỡ; Nhiệm vụ On Hold trở lại trạng thái trước khi tạm dừng; nếu Hạn chót đã qua, Cán bộ phường phải đặt Hạn chót mới trong cùng thao tác, không phụ thuộc FR-22; Người nhận được báo (FR-33).
- Gỡ Cờ Đã xác nhận: bắt buộc lý do và ảnh mới chụp tại hiện trường; Nhóm quay về luồng thường; Người gửi đã được cảnh báo nhận thông báo đính chính (FR-32).
- Mọi lần xác nhận và gỡ ghi lịch sử (FR-35); nhãn của AI và quyết định của người xác nhận hoặc gỡ lưu riêng (FR-38).

#### FR-53: Khóa giao việc nội bộ cho Nhóm nguy hại

Hệ thống có thể chặn việc giao Nhiệm vụ nội bộ cho Nhóm nguy hại và tạm dừng các Nhiệm vụ đang mở của Nhóm đó. Realizes UJ-9. Căn cứ: khoản 4 Điều 83 Luật Bảo vệ môi trường 2020 (§8.3).

**Consequences (testable):**
- Không giao, giao lại được Nhiệm vụ cho Nhóm có Cờ Chờ xác nhận hoặc Đã xác nhận (FR-23, FR-25). Khóa được kiểm ở server, không chỉ ẩn nút. Nút giao hiển thị lý do "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn".
- Nhiệm vụ On Hold: Người nhận không chấp nhận, từ chối hay nộp Minh chứng được; Cán bộ phường không duyệt hay trả lại được; Hạn chót ngừng tính, không nhắc, không quá hạn (FR-39, FR-40).
- Nhóm nguy hại có Nhiệm vụ ở Declined chưa xét: Cán bộ phường chỉ chấp nhận được lý do (FR-28).
- Khóa chỉ mở khi Cờ sang Đã gỡ hoặc Đã xử lý. Không vai trò nào, kể cả Admin và Cán bộ phường, vượt được khóa mà không đổi trạng thái Cờ.

#### FR-55: Kết thúc xử lý nguy hại

Cán bộ phường có thể ghi Kết thúc xử lý nguy hại cho Nhóm có Cờ Đã xác nhận, sau khi phần chất thải nguy hại đã được thu gom theo quy trình của phường, bằng ảnh hiện trường và một kết luận. Realizes UJ-9. Quyết định 3 ngày 29/10: bỏ Hồ sơ nguy hại 5 bước và biên bản BB-01, BB-02.

**Consequences (testable):**
- Bắt buộc ít nhất một ảnh hiện trường chụp trực tiếp, có thời điểm và vị trí, và một kết luận: "hiện trường sạch" hoặc "còn chất thải thông thường". Ghi chú tùy chọn (ví dụ đơn vị đã thu gom).
- Kết luận "hiện trường sạch": Cờ sang Đã xử lý; nếu Nhóm không còn Nhiệm vụ đang mở, Nhóm sang Completed và mọi Người gửi nhận thông báo kèm ảnh (FR-32).
- Kết luận "còn chất thải thông thường": Cờ sang Đã xử lý; Nhóm giữ In Progress; khóa giao việc mở (FR-53); Cán bộ phường giao Nhiệm vụ dọn phần còn lại theo luồng thường. Ảnh kết thúc được dùng làm ảnh trước khi Nghiệm thu Nhiệm vụ đó (FR-30).
- WRMS không ghi biên bản, chứng từ chất thải nguy hại hay tên đơn vị thu gom ở trường riêng.

## 6. Thành phần nghiên cứu

Phần này mô tả phần nghiên cứu của đồ án, không phải yêu cầu của phường. Chi tiết so sánh với đơn đăng ký có trong addendum của PRD.

**Câu hỏi nghiên cứu**

- RQ-1: Nhận diện được các loại rác thường và rác đặc biệt (nguy hại, y tế, xây dựng, cồng kềnh) trong ảnh hiện trường chụp tại Hòa Xuân với độ chính xác bao nhiêu, khi model chỉ huấn luyện trên dataset công khai? (FR-11, FR-50) Recall của hai lớp nguy hại và y tế được báo riêng (SM-R5), vì bỏ sót các lớp này có hệ quả an toàn.
- RQ-2: Tiêu chí ưu tiên dựa trên độ đa dạng của rác và việc có rác đặc biệt khớp với nhãn do người gán đến mức nào? (FR-11)
- RQ-3: Gom theo vị trí, Loại phản ánh và ảnh có tốt hơn gom chỉ theo vị trí không? (FR-10) Đánh giá trên cả 5 Lĩnh vực, báo riêng hai Lĩnh vực có AI ảnh và ba Lĩnh vực còn lại (sửa 13/11/2026).
- RQ-4: Sàng lọc phát hiện ảnh không hợp lệ với độ chính xác bao nhiêu? (FR-9)

**Model (chốt 13/11/2026, theo đơn đăng ký)**

- Sàng lọc và Nhãn ảnh: CLIP (`openai/clip-vit-base-patch32`). Nhãn ảnh có ba lớp: rác, thoát nước, khác.
- Nhận diện loại rác cho Mức gợi ý: YOLOv8n, cộng quy tắc ưu tiên do nhóm viết.
- Gom nhóm: lọc theo vị trí và Loại phản ánh, rồi so ảnh.
- YOLOv8n của Ultralytics theo giấy phép AGPL-3.0. Nhóm chốt ngày 27/11/2026: công bố mã trên nhánh `main` theo AGPL-3.0, không mua giấy phép Enterprise; không cần văn bản xác nhận riêng (§14.1, câu 34).

**Dữ liệu**

- Huấn luyện: dataset công khai (Kaggle, Hugging Face…). Nghiên cứu nền ghi nhận TACO và TrashNet không giống ảnh đường phố Việt Nam; UrbanDumpSight (ảnh bãi rác đường phố) là ứng viên cần kiểm tra giấy phép.
- Đánh giá: ảnh nhóm tự chụp ở nơi công cộng tại Hòa Xuân, mỗi điểm nhiều góc, không dùng khi huấn luyện.
- Nhãn loại rác và Mức ưu tiên: nhóm viết tiêu chí và tự gán, GVHD duyệt tiêu chí. Cán bộ phường xác nhận lại nếu phường duyệt đề tài.
- Nhãn hiện trường: các ảnh chụp cùng một điểm mang cùng một nhãn hiện trường, làm đáp án cho Gom nhóm.
- Nhãn hợp lệ: nhóm tự dựng thêm ảnh không hợp lệ (ảnh chụp màn hình, ảnh mờ, ảnh lặp) cho tập đánh giá Sàng lọc. `[ASSUMPTION: nhóm tự dựng ảnh không hợp lệ cho tập đánh giá]` Nguồn ảnh không hợp lệ cho huấn luyện vẫn mở (§14, câu 9).

**Quy tắc đánh giá**

- Tiêu chí ưu tiên và nhãn của tập đánh giá chốt trước khi chạy model trên tập đánh giá, để tránh chỉnh tiêu chí cho khớp kết quả model (SM-C4).
- Hạn chế: quy tắc suy ra Mức gợi ý và nhãn của tập đánh giá đều do nhóm viết. Vì vậy RQ-2 và SM-R1 chủ yếu đo độ chính xác nhận diện rác sau khi qua quy tắc, chưa đo được tiêu chí có giống cách phường xếp ưu tiên không. Để giảm vòng tự đo, một người ngoài nhóm (GVHD hoặc sinh viên khác) gán nhãn độc lập một phần tập đánh giá theo cùng tiêu chí, và nhóm báo mức đồng thuận giữa những người gán. `[ASSUMPTION: có người ngoài nhóm gán nhãn độc lập]`
- Thước đo: SM-R1 dùng weighted kappa và recall của mức Cao; SM-R2 dùng precision và recall theo cặp phản ánh; SM-R3 dùng precision và recall của cờ. `[ASSUMPTION: thước đo cụ thể cho SM-R1 đến SM-R3, chờ GVHD duyệt]`
- Báo cáo độ chính xác đo được, kể cả khi thấp. `[NOTE FOR PM: AI chỉ gợi ý nên hiện không có ngưỡng tối thiểu để đưa Mức gợi ý vào hệ thống. Nên đặt cùng GVHD một ngưỡng (ví dụ recall của mức Cao); dưới ngưỡng đó thì ẩn Mức gợi ý trong thí điểm để không làm sai lệch quyết định của cán bộ.]`
- Ngưỡng của model chỉnh theo góp ý của Cán bộ phường nếu có thí điểm.

**Sản phẩm đầu ra của nghiên cứu**

1. AI Module gồm Sàng lọc, Gom nhóm, nhận diện rác, Nhãn ảnh, kèm kết quả đánh giá.
2. Bộ ảnh đánh giá tự chụp tại Hòa Xuân, có nhãn hiện trường, hợp lệ, loại rác và Mức ưu tiên. Có công bố bộ ảnh hay không là câu hỏi mở (§14, câu 19) vì ảnh có thể chứa dữ liệu cá nhân.
3. Tiêu chí ưu tiên và ngưỡng Gom nhóm đã đánh giá.
4. Báo cáo đánh giá và báo cáo đồ án.

**Còn mở:** cỡ tập đánh giá; nguồn ảnh không hợp lệ cho huấn luyện (§14, câu 9); cách xử lý mặt người và biển số trong ảnh nhóm tự chụp (§8.1); dữ liệu huấn luyện, dữ liệu đánh giá và thước đo cho Nhãn ảnh "thoát nước" (FR-60), và việc Nhãn ảnh có thành câu hỏi nghiên cứu riêng hay không (§14, câu 30); ảnh đánh giá Gom nhóm cho ba Lĩnh vực không có AI ảnh (thêm 13/11/2026).

## 7. Yêu cầu phi chức năng xuyên suốt

- **NFR-1 Phản hồi khi gửi.** Sau khi tải ảnh xong, app xác nhận đã nhận phản ánh trong 5 giây ở 95% lần gửi, không chờ AI Module. `[ASSUMPTION: 5 giây ở 95% lần gửi]`
- **NFR-2 Thời gian phân tích.** AI Module trả kết quả cho 95% Phản ánh trong 2 phút khi đang hoạt động. Quá 10 phút thì Phản ánh mang nhãn "chưa phân tích" (FR-12). `[ASSUMPTION: 2 phút ở 95% phản ánh, hết hạn sau 10 phút]`
- **NFR-3 Quy mô.** Hệ thống thiết kế cho khoảng 100 phản ánh mỗi tháng (quyết định 10 ngày 29/10) và chạy ổn với đỉnh 50 phản ánh mỗi ngày, 20 tài khoản cán bộ dùng đồng thời. `[ASSUMPTION: 50 phản ánh mỗi ngày, 20 cán bộ đồng thời]` `[CXM-1]` `[CXM-4]`
- **NFR-4 Phân quyền.** `[CXM-4]` Mỗi API và màn hình kiểm tra vai trò. Admin đọc được mọi Nhóm phản ánh, Nhiệm vụ, bản đồ điểm nóng, dashboard, thống kê của toàn phường; ngoài quản trị, Admin chỉ ghi được các thao tác duyệt ở §5.4 và các thao tác trên Nhóm ở Submitted (FR-51, FR-52, FR-56), không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu. Cán bộ phường chỉ đọc và ghi được trên Nhóm mình là Cán bộ phụ trách, kể cả bản đồ điểm nóng, dashboard, thống kê, và không thấy Hàng chờ (chốt 13/11/2026; §14.1, câu 43, 45). Người dân chỉ đọc được phản ánh của mình. Cán bộ phòng ban chỉ đọc được Nhóm phản ánh của Nhiệm vụ mình là Người nhận, kèm danh sách Đơn vị khác đang xử lý cùng Nhóm, không đọc nội dung Nhiệm vụ của đơn vị khác. `[ASSUMPTION: Cán bộ phòng ban không xem Hàng chờ chung]` Lãnh đạo đọc được mọi thứ Admin đọc được ở các màn hình nghiệp vụ, trừ dữ liệu đang ẩn theo FR-41, và không ghi được dữ liệu nghiệp vụ, danh mục hay cấu hình; các API ghi đó từ chối tài khoản Lãnh đạo. Lãnh đạo chỉ đổi được mật khẩu và hồ sơ của chính mình (FR-2, FR-61).
- **NFR-5 Bảo mật.** Mọi kết nối dùng HTTPS. Mật khẩu lưu dạng băm. Ảnh chỉ tải được qua đường dẫn có kiểm tra quyền, không có đường dẫn công khai. Phiên web hết sau 8 giờ không hoạt động; tài khoản bị khóa đăng nhập 15 phút sau 5 lần nhập sai liên tiếp. `[ASSUMPTION: phiên web 8 giờ, khóa 15 phút sau 5 lần sai]`
- **NFR-6 Thông báo dự phòng.** Thông báo đẩy không đến được thì vẫn có trong danh sách thông báo trong app (FR-44) hoặc trên web (FR-34).
- **NFR-7 Ngôn ngữ và nền tảng.** Giao diện tiếng Việt. Ba giao diện: Zalo Mini App (Người dân), app mobile cho cán bộ (Cán bộ phòng ban), web (Cán bộ phường, Lãnh đạo, Admin). Mini App và app mobile theo cỡ chữ hệ thống của điện thoại. Web chạy trên Chrome và Edge bản mới, màn hình rộng từ 1366 px. `[ASSUMPTION: cỡ chữ hệ thống; Chrome và Edge; màn hình từ 1366 px]` App mobile cho cán bộ làm Android trước, cài bằng APK; iOS chỉ làm nếu còn thời gian (chốt 11/11/2026; §14.1, câu 8). Các màn hình Cán bộ phường chụp ảnh tại hiện trường (FR-20, FR-30, FR-52, FR-55) dùng được trên trình duyệt điện thoại, chụp qua `<input type="file" accept="image/*" capture>`; Cán bộ phường không đăng nhập app mobile (chốt 11/11/2026; §14.1, câu 28). Trên web, "chụp trực tiếp" nghĩa là ảnh lấy qua `capture`, thời điểm là lúc tải lên, vị trí lấy từ Geolocation của trình duyệt; mức chống ảnh cũ thấp hơn app mobile. `[ASSUMPTION: nghĩa của "chụp trực tiếp" trên web]`
- **NFR-8 AI chạy nội bộ.** Không gửi ảnh, vị trí hay mô tả ra AI API bên ngoài. Map Service chỉ nhận tọa độ và vị trí Người dân tự nhập; Notification Service chỉ nhận nội dung thông báo cần cho chức năng của nó.
- **NFR-9 Ghi log.** Lỗi và thời gian xử lý của AI Module được ghi lại, đủ để tính NFR-2 và hỗ trợ đánh giá ở §6.
- **NFR-10 Mạng yếu.** App nén mỗi ảnh về tối đa 2 MB trước khi tải. Gửi phản ánh hoặc nộp Minh chứng thất bại thì giữ bản nháp trên điện thoại và cho thử lại; bản nháp phản ánh giữ tối đa 24 giờ. `[ASSUMPTION: nén ảnh về tối đa 2 MB]`
- **NFR-11 Sao lưu.** Dữ liệu được sao lưu hằng ngày, giữ 14 ngày; nhóm chạy thử khôi phục một lần trước thí điểm. `[ASSUMPTION: sao lưu hằng ngày, giữ 14 ngày]`

## 8. Ràng buộc

### 8.1 Dữ liệu cá nhân

Ảnh và vị trí của người dân là dữ liệu cá nhân theo Luật Bảo vệ dữ liệu cá nhân 91/2025/QH15 và Nghị định 356/2025/NĐ-CP, hiệu lực từ 01/01/2026.

- Đồng ý khi gửi phản ánh (FR-8).
- Ẩn ảnh, mô tả, tọa độ chính xác, vị trí nhập tay của phản ánh bị từ chối và ảnh bị loại trong 90 ngày, rồi xóa (FR-41); không giữ làm dataset. Người dân được báo thời hạn này khi đồng ý (FR-8).
- Admin đọc được nội dung phản ánh của toàn phường (NFR-4; chốt 13/11/2026). `[CXM-4]` Vì vậy tài khoản Admin trên dữ liệu thật phải do cán bộ UBND phường giữ; nhóm không được cấp cho mình vai trò Admin, Cán bộ phường hoặc Lãnh đạo trên dữ liệu thật. Trước 13/11/2026 PRD giả định Admin là người làm IT và không đọc phản ánh; ràng buộc đó không còn.
- WRMS không làm mờ mặt người và biển số trong v1 (chốt 11/11/2026; §14.1, câu 13); đây là hướng mở rộng. Lý do: thêm một thành phần AI vào khối lượng vốn đã lớn. WRMS dựa vào nội dung đồng ý (FR-8) và giới hạn người xem (NFR-4). Chờ GVHD xác nhận.
- Chưa có quy tắc cho: thời hạn lưu phản ánh không bị từ chối (FR-8 đang dùng giá trị tạm 24 tháng); Người dân rút lại đồng ý hoặc xóa tài khoản thì phản ánh của họ xử lý thế nào; ảnh phản ánh được chấp nhận có được dùng để huấn luyện không. Xem §14, câu 10, 11.
- Ảnh nhóm tự chụp cho tập đánh giá cũng chịu luật này.
- WRMS không gửi ảnh, mô tả hay thông tin liên hệ của Người gửi ra ngoài UBND phường; ngoại lệ duy nhất là tọa độ của phản ánh và vị trí Người gửi tự nhập, gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ (NFR-8). Khi phường tự chuyển việc lên cấp trên, báo Công an phường hoặc đơn vị thu gom chất thải nguy hại, việc chia sẻ dữ liệu thuộc quy trình của phường; nội dung đồng ý ở FR-8 nêu việc này.

### 8.2 AI

- AI chỉ gợi ý; con người quyết định cuối ở mọi thành phần (FR-9, FR-10, FR-11, FR-60).
- Ngoại lệ có chủ đích: nhãn "nguy hại" hoặc "y tế" của AI (FR-50) tự khóa tạm việc giao Nhiệm vụ và tạm dừng Nhiệm vụ đang mở (FR-53) cho đến khi Admin hoặc Cán bộ phụ trách xác nhận hoặc gỡ Cờ. AI không quyết định thay người; khóa chỉ là mặc định an toàn khi chưa có người xem, vì cho cán bộ đi dọn nhầm chất thải nguy hại gây hại khó khắc phục hơn một Nhiệm vụ bị chậm.
- AI lỗi thì phản ánh vẫn được tiếp nhận (FR-12).
- Model pretrained do nhóm tinh chỉnh (CLIP, YOLOv8n; §6), chạy trên server của dự án, không dùng AI API bên ngoài (NFR-8).

### 8.3 Phạm vi pháp lý

WRMS không xử lý khiếu nại, tố cáo (có luật và quy trình riêng) và không nhận hồ sơ thủ tục hành chính. Phản ánh hiện trường chỉ khớp lỏng với Nghị định 20/2008/NĐ-CP về phản ánh, kiến nghị; nhóm không dựa vào nghị định này để định nghĩa quy trình.

**Phản ánh ngoài thẩm quyền (FR-56).** WRMS chỉ đóng Nhóm và báo Người gửi. Việc chuyển lên cơ quan có trách nhiệm do phường làm theo quy định hiện hành (ví dụ Điều 20 Thông tư 05/2021/TT-TTCP về chuyển đơn phản ánh, nếu áp dụng), ngoài hệ thống. Vì vậy PRD không cần căn cứ pháp lý cho việc chuyển. Thời hạn xử lý mặc định lấy theo QĐ 132/2026/QĐ-CTUBND của Chủ tịch UBND TP Đà Nẵng, quy chế xử lý phản ánh qua Tổng đài 1022 và Cổng góp ý (10 ngày làm việc, khẩn cấp 1 ngày làm việc, hiệu lực 01/10/2026; nguồn: Báo Đà Nẵng).

**Tên cơ quan sau sắp xếp bộ máy.** Từ năm 2025, Sở Giao thông vận tải và Sở Xây dựng thành phố Đà Nẵng hợp nhất thành Sở Xây dựng; Sở Tài nguyên và Môi trường và Sở Nông nghiệp và Phát triển nông thôn hợp nhất thành Sở Nông nghiệp và Môi trường. Từ 01/07/2025 chính quyền địa phương còn hai cấp, nên một số tuyến cống, mương thoát nước và công trình vệ sinh môi trường trước do quận quản lý có thể đã thuộc phường. Vì vậy PRD không viết cứng Lĩnh vực nào là ngoài thẩm quyền: Cán bộ phường quyết định từng Nhóm (FR-56). Danh sách tuyến, công trình do phường quản lý cần lấy từ phường (§14, câu 23).

**Phòng ban cấp phường (căn cứ cho FR-5, FR-57).** Theo Nghị định 150/2025/NĐ-CP, sửa bởi Nghị định 370/2025/NĐ-CP (hiệu lực 01/01/2026), phường có Văn phòng HĐND và UBND, Phòng Kinh tế, Hạ tầng và Đô thị, Phòng Văn hóa - Xã hội; UBND thành phố quyết định khung số lượng và tên phòng. Lĩnh vực môi trường, cấp thoát nước đô thị thuộc Phòng Kinh tế, Hạ tầng và Đô thị. Công an phường thuộc ngành dọc Bộ Công an (Nghị định 184/2025/NĐ-CP). Trạm Y tế phường Đà Nẵng thuộc UBND phường từ 01/7/2026 (QĐ 1149/QĐ-UBND). Chi tiết và nguồn ở `research/domain-phong-ban-ubnd-phuong-hoa-xuan-2026-10-29/research.md`.

**Chất thải nguy hại (FR-50 đến FR-55).**
- Khoản 20 Điều 3 Luật Bảo vệ môi trường 2020 (Luật số 72/2020/QH14) định nghĩa chất thải nguy hại; Danh mục chất thải nguy hại ban hành kèm Thông tư 02/2022/TT-BTNMT dùng để đối chiếu danh sách lớp ở FR-50.
- Điều 83 của Luật yêu cầu chất thải nguy hại được phân loại, thu gom riêng, không để lẫn với chất thải không nguy hại, và chuyển giao cho cơ sở có giấy phép môi trường phù hợp. Khoản 4 chỉ cho phép hai đối tượng vận chuyển chất thải nguy hại: chủ nguồn thải có phương tiện đạt yêu cầu, hoặc cơ sở được cấp giấy phép môi trường có chức năng xử lý chất thải nguy hại phù hợp. Dọn chất thải khỏi hiện trường kéo theo vận chuyển; Cán bộ phường và Cán bộ phòng ban không thuộc hai đối tượng này, và không có phương tiện, trang bị bảo hộ phù hợp. Vì vậy WRMS khóa việc giao họ đi dọn (FR-53); việc thu gom, vận chuyển do phường phối hợp với Đơn vị có chức năng, ngoài hệ thống. Đây là lập luận của nhóm từ Điều 83, không phải một điều khoản cấm riêng việc cán bộ phường thu gom; cần GVHD xem lại.
- Việc thu gom chất thải nguy hại không rõ chủ nguồn thải trên địa bàn phường do ai chi trả, và phường phối hợp với đơn vị nào, tùy quy định của thành phố. PRD chưa có căn cứ cho phần này (§14, câu 25).

`[NOTE FOR PM: các căn cứ trên do nhóm tra cứu ngày 23/10/2026 qua trang tra cứu pháp luật, chưa đối chiếu Công báo. Cần GVHD hoặc cán bộ pháp chế của phường xem lại trước khi đưa vào báo cáo đồ án.]`

## 9. Ngoài mục tiêu

- WRMS không nhận phản ánh ngoài 5 Lĩnh vực môi trường sống. Trật tự đô thị (vỉa hè), đường giao thông và chiếu sáng công cộng đã bỏ khỏi phạm vi (quyết định 1 ngày 29/10; nhắc lại ngày 13/11/2026).
- WRMS không thay Góp ý Đà Nẵng, 1022 hay Zalo, và không nhận phản ánh từ các kênh đó. Cán bộ phường vẫn theo dõi các kênh thành phố song song.
- WRMS không tích hợp, không gửi dữ liệu tới cơ quan ngoài phường, không cấp tài khoản cho họ, không giao Nhiệm vụ cho họ, không lưu phiếu chuyển và không theo dõi tiến độ xử lý của họ. Việc vượt thẩm quyền phường do phường tự chuyển lên cấp trên; WRMS chỉ đóng Nhóm "Ngoài thẩm quyền" (FR-56). `[CXM-2]`
- Công ty môi trường (§4) cũng ở ngoài phường: WRMS không cấp tài khoản và không giao Nhiệm vụ cho họ. Cán bộ phòng ban gọi điện báo họ dọn. Cuộc gọi đi qua điện thoại, không qua WRMS. Mốc đã báo (FR-64) chỉ ghi việc cán bộ đã báo. WRMS không theo dõi tiến độ dọn của Công ty môi trường. Một số điện thoại chung trong cấu hình không phải là danh bạ cơ quan.
- Không có danh bạ cơ quan, Hồ sơ nguy hại nhiều bước, biên bản xác minh hay bàn giao chất thải nguy hại (quyết định 2, 3 ngày 29/10).
- Không dùng học máy cho phân luồng; chỉ bảng quy tắc (FR-57).
- Không xử lý khiếu nại, tố cáo, hồ sơ thủ tục hành chính.
- Không lập biên bản vi phạm hành chính, không xác định chủ nguồn thải, không xử phạt. Không quản lý chứng từ chất thải nguy hại.
- Không có tình nguyện viên, không có tính năng cộng đồng (điểm, xếp hạng, phần thưởng).
- Không hiển thị công khai phản ánh, không có hỏi đáp chính sách (quyết định 10).
- Không có bảng SLA, workflow template, minh chứng theo Loại phản ánh (quyết định 8, 10). Đơn vị xử lý mặc định theo Lĩnh vực nay có (FR-57), thay phần này của quyết định 10.
- Không có bật tắt AI; AI không tự quyết định (quyết định 5, 6).
- Không gọi AI API bên ngoài.
- `[NON-GOAL for MVP]` Người dân sửa hoặc rút lại phản ánh đã gửi.
- `[NON-GOAL for MVP]` Người dân phản hồi khi phản ánh báo Completed mà hiện trường chưa sạch. Nhóm chốt ngày 11/11/2026 không làm trong v1 (§14.1, câu 20): thêm thì cần một chuyển trạng thái mới để mở lại phản ánh đã Completed. FR-45 cho Người gửi chấm điểm, nhưng không mở lại phản ánh. Hội đồng có thể hỏi, vì đây là một phần của chân "khép kín vòng" trong luận điểm.

## 10. Phạm vi MVP

### 10.1 Trong phạm vi (01/01/2027 – 30/04/2027)

- Phản ánh hiện trường thuộc 5 Lĩnh vực môi trường sống (§4), gửi qua app WRMS tại phường Hòa Xuân. Quyết định 1, `chot-2026-10-29.md`.
- Zalo Mini App cho Người dân (bản Development/Testing, chưa phát hành); app mobile riêng cho Cán bộ phòng ban (bản demo, không lên store); web cho Cán bộ phường, Lãnh đạo và Admin. Quyết định 8 và 16, `chot-2026-10-29.md`.
- Cả 12 nhóm nghiệp vụ ở §5 (FR-1 đến FR-64, trừ FR-46 đến FR-49 và FR-54 đã bỏ).
- Sàng lọc và Gom nhóm cho mọi Lĩnh vực; so ảnh khi Gom nhóm cho cả 5 Lĩnh vực (sửa 13/11/2026); Nhãn ảnh có hai giá trị, kiểm trên ảnh của mọi Phản ánh (FR-60); Mức gợi ý chỉ cho Lĩnh vực thí điểm (bảng ở §5.3).
- Đánh giá nghiên cứu và bốn sản phẩm đầu ra ở §6.

### 10.2 Ngoài phạm vi MVP

- Mọi mục ở §9.
- Làm mờ mặt và biển số: không làm trong v1 (§8.1).
- Mức gợi ý cho Lĩnh vực ngoài Lĩnh vực thí điểm: để sau khi có kết quả thí điểm.

### 10.3 Thứ tự cắt giảm khi trễ tiến độ

Các FR chia thành bốn tầng:

- **Lõi luận điểm (không cắt):** gửi phản ánh, tài khoản và danh mục (FR-1 đến FR-8); Hàng chờ và quyết định (FR-12, FR-13, FR-14, FR-16, FR-17, FR-19); giao, giao lại, thu hồi (FR-23, FR-25, FR-43); nhận và từ chối nhiệm vụ (FR-26, FR-27, FR-28, FR-42); Nghiệm thu (FR-29, FR-30); thông báo và lịch sử (FR-31 đến FR-35, FR-44); nhắc hạn, báo quá hạn, xóa dữ liệu (FR-39, FR-40, FR-41); số liệu đo SM (FR-38); Lãnh đạo xem, theo dõi Người nhận và nhắc chưa đọc (FR-61, FR-62, FR-63). `[ASSUMPTION: FR-61 đến FR-63 không cắt vì là yêu cầu của phường]`
- **Phân luồng, thẩm quyền và an toàn (không cắt):** Đơn vị xử lý, bảng quy tắc, Gợi ý phân luồng, Nhiệm vụ phối hợp ngoài hệ thống (FR-5, FR-57, FR-58, FR-59); đóng Nhóm ngoài thẩm quyền (FR-56); Cờ nguy hại, Cảnh báo đỏ, khóa giao việc, Kết thúc xử lý nguy hại (FR-51, FR-52, FR-53, FR-55). Lý do: phân luồng là yêu cầu của phường (quyết định 5 ngày 29/10); thiếu phần an toàn, WRMS có thể cho cán bộ đi dọn chất thải nguy hại. `[ASSUMPTION: tầng này không cắt]`
- **Nghiên cứu (không cắt, theo brief):** Gom nhóm (FR-10) và Mức gợi ý (FR-11). Nhãn nguy hại và y tế (FR-50) thêm sau brief, dùng chung model nhận diện rác của FR-11.
- **Phần thêm (cắt theo thứ tự):**
  1. Bản đồ điểm nóng (FR-36). Theo brief.
  2. AI Sàng lọc (FR-9). Theo brief. Cắt kéo theo: bỏ FR-15, phần Ảnh bị gắn cờ ở FR-13, phần xóa ảnh bị loại ở FR-41, RQ-4 và SM-R3; Admin tự xem mọi ảnh.
  3. Dashboard và thống kê (FR-37); giữ FR-38 để vẫn đo được SM. `[ASSUMPTION: giữ FR-37 khi cắt FR-36, và các bước từ 3 trở đi là đề xuất của PRD]`
  4. Người đi cùng (FR-24) và Mốc đã báo Công ty môi trường (FR-64): không ghi Người đi cùng, không có nút gọi và mốc. Cảnh báo On Hold vẫn giữ câu "Gọi ngay cho đơn vị đang dọn để dừng lại".
  5. Đánh giá sao của Người dân (FR-45).
  6. Ghi nhận Xác minh hiện trường (FR-20) và chuyển quyền phụ trách (FR-18).
  7. Yêu cầu bổ sung (FR-21) và đổi Hạn chót (phần đổi ở FR-22). Việc đặt Hạn chót mới khi gỡ Cờ thuộc FR-52, không bị cắt theo.
  8. Thông báo trình duyệt và âm báo của Cảnh báo đỏ (một phần FR-51); Nhãn ảnh và gợi ý sửa Loại phản ánh theo Nhãn ảnh (FR-60, một phần FR-58); bảng quy tắc phân luồng không bị ảnh hưởng.

`[NOTE FOR PM: hai bước đầu theo brief giữ phần nghiên cứu và cắt phần có ích trực tiếp cho phường. Nếu buổi làm việc với phường cho thấy lượng phản ánh thấp (CXM-1), nên xem lại thứ tự này. Các bước 3 đến 8 do PRD đề xuất; nhóm chốt. Nhóm nghiệp vụ 12 sau khi rút gọn ngày 29/10 nhẹ hơn bản 23/10; addendum vẫn đề xuất giao cho B.]`

## 11. Các bên và phê duyệt

| Bên | Phê duyệt gì | Khi nào |
| --- | --- | --- |
| UBND phường Hòa Xuân | Đồng ý thí điểm; trả lời bốn câu ở §2; xác nhận 16 quyết định nghiệp vụ | Trước 01/01/2027 |
| GVHD | Các thay đổi còn lại so với đơn đăng ký (dưới đây, cập nhật 29/12/2026); tiêu chí ưu tiên; thước đo nghiên cứu; hướng mặc định ở §2.1 | Trước khi chốt PRD cho kiến trúc |
| Hội đồng bảo vệ | Đánh giá đồ án | Sau 30/04/2027 |

Tám thay đổi so với đơn đăng ký cần báo GVHD:

1. Bỏ tình nguyện viên; Cán bộ phòng ban chỉ là cán bộ phòng ban của phường. (Không còn lệch: đơn bản 12/11/2026 đã bỏ tình nguyện viên.)
2. ~~Admin chỉ quản trị hệ thống. Cán bộ phường điều phối toàn bộ, nghiệm thu cuối, và xem bản đồ điểm nóng, dashboard, thống kê (đơn ghi các việc này cho Admin).~~ Bỏ ngày 13/11/2026: phân quyền theo đơn (quyết định 31). Nghiệm thu vẫn do Cán bộ phường làm, như đơn ghi.
3. Phản ánh có thêm trạng thái Rejected (5 trạng thái thay vì 4).
4. ~~Người kiểm chứng kết quả AI là Cán bộ phường (bảng khai báo AI trong đơn ghi Admin).~~ Bỏ ngày 13/11/2026: Admin kiểm chứng Sàng lọc và Gom nhóm, Cán bộ phường sửa mức ưu tiên, như bảng khai báo AI trong đơn.
5. Phản ánh bị từ chối bị ẩn 90 ngày rồi xóa dữ liệu chi tiết, thay cho "giữ dạng ẩn danh".
6. Kế hoạch dữ liệu, baseline và thử nghiệm mới (addendum của PRD).
7. Giao nhiệm vụ. Đơn ghi "Admin assigns tasks to individuals or to a team with a team leader" (dòng 82). PRD chỉ giao cho một người, là Người nhận. Người nhận ghi Người đi cùng khi nộp Minh chứng (FR-24, sửa 24/12/2026). Lý do: đội dọn là Công ty môi trường ở ngoài phường, và cán bộ chụp ảnh cố định theo địa bàn. Dòng 84 ("One team member uploads…") vẫn khớp.
8. Bản đồ. Đơn ghi Google Maps Platform. PRD dùng MapLibre với dữ liệu OpenStreetMap tự host và VietMap để đổi tọa độ sang địa chỉ (§4, sửa 29/12/2026). Lý do: nhóm không lấy được Google Maps API.

Trạng thái nhiệm vụ Cancelled (FR-43), nếu nhóm giữ, là một thay đổi nữa, nhưng so với addendum của brief chứ không so với đơn đăng ký.

Thay đổi so với brief và addendum của brief, không so với đơn đăng ký: nhóm nghiệp vụ 12 (§5.12) với phân luồng tới Đơn vị xử lý và nhiều Nhiệm vụ song song mỗi Nhóm (thay quyết định 10 của brief), trạng thái phản ánh Closed, trạng thái nhiệm vụ On Hold, luồng chất thải nguy hại rút gọn. Nên báo GVHD cùng tám thay đổi trên.

Hai thay đổi nữa so với đơn đăng ký, chốt ngày 29/10 và đưa vào PRD ngày 11/11/2026; nên báo GVHD cùng lúc:

- Phạm vi thu hẹp về 5 Lĩnh vực môi trường sống (quyết định 1 ngày 29/10, theo mentor). Đơn đăng ký nêu cả lấn chiếm vỉa hè, đường hỏng, đèn đường hỏng, và ghi Sàng lọc, Gom nhóm cho "mọi loại phản ánh".
- Thêm vai trò Lãnh đạo chỉ xem (FR-61) và ba mốc theo dõi Người nhận (FR-62, FR-63), theo yêu cầu của phường (quyết định 6, 7 ngày 29/10). Đơn đăng ký chỉ có Người dân, Admin, Cán bộ phường và người nhận nhiệm vụ.

Nhãn ảnh cho hai Lĩnh vực (FR-60, quyết định 4 ngày 29/10) là thành phần AI thêm so với bảng khai báo AI trong đơn đăng ký, vốn chỉ có sàng lọc, chấm ưu tiên và gom nhóm.

**Cập nhật 13/11/2026.** Đơn đăng ký bản 12/11/2026 đã thu về 5 Lĩnh vực môi trường sống và không còn tình nguyện viên, nên thay đổi 1 và việc thu hẹp phạm vi ở trên không còn lệch với đơn. Sáu điểm khác đã sửa theo đơn (`chot-2026-10-29.md` mục 8): Flutter, Google Maps Platform (đã thay ngày 29/12/2026, xem thay đổi 8), CLIP và YOLOv8n, vị trí từ EXIF, Người dân đăng ký tài khoản, so ảnh khi Gom nhóm cho mọi Lĩnh vực. Phân quyền cũng đã sửa theo đơn (mục 9, quyết định 31, 32): Admin duyệt và chuyển phản ánh cho Cán bộ phường, xem toàn phường; Cán bộ phường xử lý Nhóm được chuyển. Thay đổi 2 và 4 vì thế không còn. Còn khác đơn, cần báo GVHD: trạng thái Rejected và Closed (thay đổi 3; đơn sẽ ghi "bốn trạng thái chính, cộng Rejected"), vai trò Lãnh đạo chỉ xem cùng ba mốc theo dõi (quyết định 33), thay đổi 5, 6 và 8.

**Vận hành sau 04/2027.** `[CXM-4]` Chưa có kế hoạch: chưa rõ server đặt ở đâu, ai trả chi phí, ai bảo trì phần mềm và model. Hiện chỉ có một thành viên nhóm nhận lời hỗ trợ khi phường liên hệ. Theo brief, nơi đặt server và người chịu chi phí chốt khi phường duyệt. Kế hoạch vận hành là điều kiện để đạt mục tiêu "phường thật sự dùng" ở §1.

## 12. Tiêu chí thành công

Điều kiện đầu tiên: UBND phường Hòa Xuân đồng ý thí điểm. Nếu phường không đồng ý, chỉ đo được SM-R1 đến SM-R3. Mức mục tiêu của các chỉ số cần thí điểm đặt sau buổi làm việc với phường, khi có số liệu về quy trình hiện tại.

**Chính (cần thí điểm)**

- **SM-1: Công sức rà soát mỗi Nhóm phản ánh.** Trung vị thời gian xem thực và số Phản ánh Admin mở cho mỗi Nhóm trước khi tiếp nhận hoặc từ chối. Mục tiêu: chưa đặt. Validates FR-10, FR-13, FR-14. `[CXM-1]`
- **SM-2: Độ đúng của Gom nhóm trong thí điểm.** Precision và recall theo cặp phản ánh: cặp AI đề xuất gom chung so với cặp cùng Nhóm sau khi Admin xác nhận, bác, tách, gộp. Mục tiêu: chưa đặt. Validates FR-10, FR-14. `[CXM-1]`
- **SM-3: Tỷ lệ Nhiệm vụ đúng hạn.** Tỷ lệ Nhiệm vụ Approved mà lần nộp Minh chứng được duyệt nằm trước Hạn chót. Mục tiêu: chưa đặt. Validates FR-23, FR-39, FR-40. `[CXM-2]`
- **SM-4: Tỷ lệ Người gửi biết kết quả.** Tỷ lệ Phản ánh Completed hoặc Closed mà Người gửi mở xem trong app trong vòng 7 ngày; báo riêng hai nhóm. Mục tiêu: chưa đặt. Validates FR-31, FR-32. `[CXM-3]` `[ASSUMPTION: mốc 7 ngày]` Vì v1 không đẩy thông báo tới Người dân, tỷ lệ này phụ thuộc vào việc Người gửi tự mở app.
- **SM-5: Số lần Người dân phải hỏi lại tiến độ.** Đo bằng khảo sát ngắn Người gửi cuối thí điểm và hỏi Cán bộ phường số lần bị hỏi qua kênh khác, ngoài hệ thống. Mục tiêu: chưa đặt. Validates FR-31, FR-32. `[CXM-3]` `[ASSUMPTION: đo SM-5 bằng khảo sát]`
- **SM-R4: Thời gian xử lý.** Thời gian từ gửi đến Completed và thời gian xử lý (FR-37), so với quy trình hiện tại nếu phường có số liệu. Validates FR-35, FR-38. `[CXM-1]`

Ghi chú: brief đo kết quả "không đôn đốc bằng miệng" bằng tỷ lệ nhiệm vụ có hạn chót và tỷ lệ nhiệm vụ quá hạn được cảnh báo trước, và đo "khép kín nghiệm thu" bằng tỷ lệ phản ánh hoàn thành có ảnh trước và sau. Theo thiết kế, cả ba gần như luôn 100%: FR-23 bắt buộc Hạn chót, FR-39 nhắc mọi Nhiệm vụ, FR-29 bắt buộc ảnh sau. Chúng chỉ còn là phép kiểm hệ thống chạy đúng. PRD thay bằng SM-3 và SM-4 đo kết quả. Nhóm đồng ý ngày 11/11/2026 (§14.1, câu 20); đây là đổi so với brief.

**Nghiên cứu (đo trên tập đánh giá, không cần thí điểm)**

- **SM-R1: Độ khớp Mức gợi ý.** So với nhãn của nhóm (và của người gán nhãn độc lập); so với Mức cuối của Cán bộ phường nếu có thí điểm. Validates FR-11, FR-19.
- **SM-R2: Độ chính xác Gom nhóm.** So gom theo vị trí, Loại phản ánh và ảnh với baseline gom chỉ theo vị trí. Đo trên cả 5 Lĩnh vực, báo riêng hai Lĩnh vực có AI ảnh (sửa 13/11/2026). Validates FR-10.
- **SM-R3: Độ chính xác Sàng lọc.** Validates FR-9.
- **SM-R6: Độ đúng của Gợi ý phân luồng.** Tỷ lệ Nhóm mà Cán bộ phường giữ nguyên Đơn vị chủ trì, và precision, recall của Đơn vị phối hợp gợi ý so với danh sách cuối cùng. Baseline: chỉ gửi Đơn vị chủ trì mặc định. Nếu không hơn baseline rõ rệt, báo cáo nói thẳng phân luồng theo phòng ít giá trị ở cấp phường. Cần thí điểm. Validates FR-57, FR-58.
- **SM-R5: Độ nhạy phát hiện chất thải nguy hại và y tế.** Recall theo ảnh của hai nhãn "nguy hại" và "y tế" trên tập đánh giá; báo kèm precision. Tập đánh giá cần có ảnh nhóm tự dàn dựng với vật mẫu an toàn (vỏ pin, chai rỗng dán nhãn, bơm tiêm chưa dùng), không chụp chất thải nguy hại thật. Validates FR-50. `[ASSUMPTION: dựng ảnh bằng vật mẫu an toàn]`

Thước đo cụ thể cho SM-R1 đến SM-R3 ở §6.

**Chỉ số đối trọng (không tối ưu)**

- **SM-C1: Tỷ lệ phản ánh bị từ chối.** Có thể giảm SM-1 bằng cách từ chối nhanh. Theo dõi cùng SM-1.
- **SM-C2: Độ dài Hạn chót trung bình.** Có thể tăng SM-3 bằng cách đặt Hạn chót dài. Theo dõi cùng SM-3.
- **SM-C3: Tỷ lệ Nhiệm vụ bị trả lại.** Có thể tăng SM-3 và rút ngắn SM-R4 bằng cách duyệt dễ. Theo dõi cùng SM-3, SM-R4.
- **SM-C4: Tỷ lệ bỏ sót mức Cao.** Độ khớp chung có thể cao trong khi model bỏ sót phản ánh mức Cao. Báo cáo cùng SM-R1, và chốt nhãn trước khi chạy model (§6).
- **SM-C5: Tỷ lệ Cờ nguy hại từ AI bị gỡ.** Có thể tăng SM-R5 bằng cách hạ ngưỡng đến mức gắn cờ gần như mọi ảnh, làm Admin và Cán bộ phường quen bỏ qua Cảnh báo đỏ. Theo dõi cùng SM-R5 trên tập đánh giá, và trong thí điểm qua FR-38.

## 13. Rủi ro

Bảy rủi ro trong brief vẫn giữ nguyên. Bảng dưới tóm tắt hệ quả và ghi chỗ PRD xử lý từng rủi ro.

| Rủi ro (brief) | Hệ quả | Chỗ xử lý trong PRD |
| --- | --- | --- |
| Chưa làm việc với UBND phường; phường chưa duyệt | Vấn đề phía phường chỉ là giả thuyết; không có thí điểm thật | §2, §2.1, §11; mục tiêu SM chưa đặt |
| Chưa có kế hoạch vận hành sau 04/2027 | Không ai chịu trách nhiệm server, chi phí, bảo trì; hỗ trợ dựa vào một thành viên nhóm | §11; §14, câu 12 |
| Ít phản ánh đi qua WRMS | Gom nhóm, thống kê ít giá trị; cán bộ phải theo dõi hai nơi | CXM-1; NFR-3; ghi chú ở §10.3 |
| Dữ liệu công khai khác ảnh đường phố Việt Nam | Model kém trên ảnh thật | §6 (đánh giá trên ảnh tự chụp, báo độ chính xác thật) |
| Ảnh có mặt người, biển số xe | Vi phạm Luật Bảo vệ dữ liệu cá nhân 91/2025/QH15 | FR-8, FR-41, §8.1 |
| Lệch so với đơn đăng ký | Hội đồng hỏi vì sao làm khác đề tài đã đăng ký | §3.2, §11 (cập nhật 13/11/2026: phần còn lệch sau khi sửa theo đơn) |
| Khối lượng lớn: 3 giao diện (Mini App, app mobile, web), 3 thành phần AI và Nhãn ảnh, 5 người, 4 tháng; thêm nhóm nghiệp vụ 12 và FR-60 đến FR-63 | Trễ hạn hoặc làm nông | §10.3 (bốn tầng, tám bước cắt) |
| Quyết định 4, 6, 7 ngày 29/10 ghi rất ngắn; PRD tự diễn giải (thêm 11/11) | Làm ra thứ phường không cần: sai người được theo dõi, sai nghĩa "đã trả lời công dân", sai phạm vi AI ảnh | Thẻ `[ASSUMPTION]` ở §5.3, FR-60 đến FR-63; §14, câu 30 đến 33 |
| Bỏ sót chất thải nguy hại (thêm sau brief) | Cán bộ đi dọn chất thải nguy hại; vi phạm Điều 83 Luật Bảo vệ môi trường 2020 | FR-50 ưu tiên recall; Cờ từ Người nhận, Admin và Cán bộ phường (FR-51); khóa giao việc (FR-53); SM-R5, SM-C5 |
| Cảnh báo đỏ chỉ trên web (thêm sau brief) | Không ai thấy cảnh báo kịp thời ngoài giờ mở web | FR-51; §14, câu 26 |
| Căn cứ pháp lý chưa đối chiếu văn bản gốc (thêm sau brief) | Hội đồng chỉ ra căn cứ sai hoặc hết hiệu lực | §8.3; §14, câu 24 |
| YOLOv8n theo giấy phép AGPL-3.0 (thêm 13/11) | Không bàn giao được cho phường dưới dạng mã đóng nếu không công bố mã nguồn hoặc mua giấy phép | §6; §14, câu 34 |
| VietMap giới hạn số lượt gọi mỗi ngày (tài khoản thử: 500 lượt cho mỗi API) và tính phí khi hết phần miễn phí (thêm 29/12, thay rủi ro Google Maps Platform) | Phản ánh mới không có địa chỉ, nhưng vẫn gửi được; riêng vị trí nhập bằng chữ thì không gửi được, Người dân phải thả ghim | §4 (Map Service); §14, câu 35 |
| Ảnh từ Zalo Mini App có thể không còn EXIF (thêm 13/11) | Nhánh EXIF của FR-7 không có dữ liệu | FR-7 (GPS và ghim vẫn chạy); §14, câu 36 |
| Admin vừa duyệt phản ánh vừa quản trị, đọc được dữ liệu cá nhân toàn phường (thêm 13/11) | Một tài khoản bị lộ thì lộ cả dữ liệu và quyền cấp tài khoản; Admin vắng thì Hàng chờ dồn lại, không Cán bộ phường nào thấy | NFR-4, §8.1 (sinh viên không giữ Admin trên dữ liệu thật); FR-3 (tạo được nhiều Admin); §14, câu 46 |

## 14. Câu hỏi mở

Bảng dưới chỉ gồm câu còn mở. Câu đã chốt chuyển xuống §14.1; số câu giữ nguyên để tham chiếu cũ vẫn đúng.

| # | Câu hỏi | Ai chốt | Trước khi nào | Chặn |
| --- | --- | --- | --- | --- |
| 1 | CXM-1: lượng phản ánh mỗi tháng, kênh, tỷ lệ trùng | UBND phường | 01/01/2027 | FR-10, FR-11, FR-36, FR-37, NFR-3, mục tiêu SM |
| 2 | CXM-2: ai xử lý ngoài hiện trường cho từng Lĩnh vực. Việc dọn rác đã chốt một phần (§14.1, câu 2) | UBND phường | 01/01/2027 | §5.6 đến §5.8, danh mục Lĩnh vực |
| 3 | CXM-3: hiện nay ai báo lại kết quả, cho ai, bằng cách nào | UBND phường | 01/01/2027 | SM-4, SM-5 |
| 4 | CXM-4: ai dùng WRMS hằng ngày, phòng ban nào, bao nhiêu người; ai làm đầu mối tiếp nhận giữ vai trò Admin (xem thêm câu 46) | UBND phường | 01/01/2027 | FR-3, FR-18, mô hình tài khoản ở §4 |
| 9 | Ảnh không hợp lệ cho huấn luyện Sàng lọc lấy từ đâu, khi FR-41 không cho dùng ảnh bị loại và phản ánh bị từ chối | Nhóm, GVHD | Trước khi huấn luyện | FR-9, RQ-4, SM-R3 |
| 10 | Thời hạn lưu phản ánh không bị từ chối; ảnh phản ánh được chấp nhận có dùng cho huấn luyện hay đánh giá không | UBND phường | Trước khi viết nội dung đồng ý | FR-8 |
| 11 | Người dân rút lại đồng ý hoặc xóa tài khoản thì phản ánh đang xử lý và đã xong xử lý thế nào | UBND phường, nhóm | Trước thí điểm | FR-8, §8.1 |
| 12 | Sau 04/2027: server đặt ở đâu, ai trả chi phí, ai bảo trì phần mềm và model | UBND phường, nhóm | Khi phường duyệt | §11 |
| 14 | Báo GVHD các thay đổi còn lại so với đơn đăng ký bản 12/11/2026 (§11, cập nhật 29/12/2026): Rejected và Closed, Lãnh đạo chỉ xem và ba mốc theo dõi, FR-60, thay đổi 5, 6, 7 và 8; và xin xác nhận | GVHD | Trước khi chốt PRD cho kiến trúc | §11 |
| 15 | GVHD xác nhận hướng mặc định ở §2.1 (nhóm đã chấp nhận ngày 11/11/2026); mốc cuối được đổi phạm vi | GVHD, nhóm | 01/01/2027 | §2.1 |
| 16 | Cách đóng một Nhóm đã Received mà không cần xử lý | UBND phường | Trước kiến trúc | §4.1, FR-16 |
| 17 | Ngưỡng tối thiểu cho Mức gợi ý | Nhóm, GVHD | Trước thí điểm | FR-11, §6 |
| 18 | Thứ tự cắt giảm từ bước 3 trở đi | Nhóm | Trước sprint đầu | §10.3 |
| 19 | Có công bố bộ ảnh đánh giá không | Nhóm, GVHD | Trước báo cáo đồ án | §6, §8.1 |
| 20 | Phường xác nhận trạng thái nhiệm vụ Cancelled (nhóm đã chốt giữ ngày 11/11/2026) | UBND phường | Trước thí điểm | FR-43 |
| 22 | Việc từ chối phản ánh hiện trường có thuộc diện khiếu nại theo Luật Khiếu nại 2011 không (căn cứ cho mốc 90 ngày) | GVHD, UBND phường | Trước khi viết nội dung đồng ý | FR-41, FR-8, §8.1 |
| 23 | Danh sách tuyến cống, mương, công trình vệ sinh môi trường do phường quản lý sau khi bỏ cấp quận, để cán bộ biết khi nào đóng "Ngoài thẩm quyền" | UBND phường | Trước thí điểm | FR-56, §8.3 |
| 24 | Phân luồng: Trung tâm Cung ứng dịch vụ sự nghiệp công có cử người ra hiện trường không; Trạm Y tế và Công an phường có dùng hệ thống không; khung giờ đêm cho tiếng ồn; trong Phòng Kinh tế, Hạ tầng và Đô thị ai nhận việc (Trưởng phòng phân hay giao thẳng công chức) | UBND phường | Trước kiến trúc | FR-5, FR-57, FR-59 |
| 25 | Phường phối hợp với đơn vị nào để thu gom chất thải nguy hại; ai khoanh vùng hiện trường | UBND phường | Trước thí điểm | FR-55, UJ-9 |
| 26 | Cảnh báo đỏ có cần kênh ngoài web (SMS, Zalo, email) không; ai trả chi phí | UBND phường, nhóm | Trước kiến trúc | FR-51, FR-34 |
| 27 | Ai sở hữu nhóm nghiệp vụ 12 | Nhóm | Trước sprint đầu | §5.12, addendum |
| 29 | Hạn chót mặc định theo QĐ 132/2026 (10 ngày làm việc, 1 ngày cho mức Cao) có khớp cách phường đang làm không | UBND phường | Trước thí điểm | FR-23 |
| 30 | Nguồn dữ liệu và thước đo cho nhãn "thoát nước"; tỷ lệ gợi ý sửa loại sai chấp nhận được; GVHD xác nhận phạm vi AI theo Lĩnh vực ở §5.3 (nhóm đã chốt ngày 11/11/2026) | Nhóm, GVHD | Trước khi huấn luyện | §5.3, FR-60, §6 |
| 32 | "Người phụ trách" phường muốn theo dõi là ai trong phòng (Trưởng phòng, Phó Trưởng phòng hay công chức được giao); ai soạn câu trả lời cho công dân, và có cần nội dung chữ riêng ngoài thông báo kết quả không (`chot-2026-10-29.md`, câu 6, 8) | UBND phường | Trước UX | FR-62, FR-30, FR-32 |
| 33 | "Quá thời gian chưa nhận tin" là bao lâu, tính theo giờ đồng hồ hay giờ làm việc; hạn trả lời công dân là bao lâu, có cần nhắc khi Nghiệm thu chậm không; Lãnh đạo có cần xem theo mảng mình phụ trách, có cần nhận thông báo quá hạn hay Cảnh báo đỏ không (`chot-2026-10-29.md`, câu 3, 7) | UBND phường | Trước thí điểm | FR-61, FR-62, FR-63, FR-51 |
| 35 | Tài khoản VietMap đứng tên ai; điều khoản có cho lưu địa chỉ đổi từ tọa độ, và tọa độ đổi từ vị trí nhập tay, rồi hiện cạnh bản đồ khác không; phần miễn phí tính một lần hay mỗi tháng (sửa 29/12/2026) | Nhóm, UBND phường | Trước Story 2.4 | FR-7, FR-36, §4 (Map Service) |
| 36 | Spike: ảnh Người dân chọn trong Zalo Mini App có còn EXIF tọa độ không | Nhóm | Trước khi làm FR-7 | FR-7 |
| 46 | Admin vừa duyệt phản ánh vừa quản trị hệ thống: phường có một người làm cả hai không, hay cần tách người quản trị kỹ thuật; ai giữ tài khoản Admin trên dữ liệu thật | UBND phường | Trước thí điểm | §4, FR-3, NFR-4, §8.1 |
| 47 | Admin chọn Cán bộ phường theo tiêu chí nào (Lĩnh vực, địa bàn, khối lượng việc); có cần hệ thống gợi ý không | UBND phường, nhóm | Trước UX | FR-16, FR-18 |

### 14.1 Câu đã chốt

| # | Quyết định | Ai chốt | Ngày | Còn chờ |
| --- | --- | --- | --- | --- |
| 2 | Một phần, cho Lĩnh vực Rác và vệ sinh môi trường: đội dọn thuộc Công ty môi trường ngoài phường, không có tài khoản; Cán bộ phòng ban gọi họ rồi ra hiện trường chụp Minh chứng sau khi dọn; cán bộ chụp ảnh cố định theo địa bàn, nên giữ giao một người (FR-23) (§4, §5.6, §9) | Người dùng | 24/12/2026 | Phường xác nhận; các Lĩnh vực khác vẫn mở (câu 2 ở bảng trên) |
| 5 | Admin chia phản ánh: Admin tiếp nhận và chuyển mỗi Nhóm cho một Cán bộ phường (FR-16, FR-18) | Người dùng | 13/11/2026 | Tiêu chí chọn người (câu 47 ở bảng trên) |
| 6 | Khu vực là ba địa bàn trước sáp nhập: Hòa Xuân, Hòa Châu, Hòa Phước (§4) | Người dùng | 11/11/2026 | Không |
| 7 | Ranh giới phường là một file GeoJSON do nhóm dựng từ dữ liệu mở, kiểm với bản đồ hành chính; thay khi phường đưa dữ liệu (FR-7) | Người dùng | 11/11/2026 | Nhóm dựng file trước khi làm FR-7 |
| 8 | Người dân định danh bằng tài khoản Zalo, không mật khẩu, không SMS (FR-1, FR-2). App mobile làm Android trước, iOS nếu còn thời gian (NFR-7) | Người dùng | 11/11/2026 | Spike `getPhoneNumber` trên bản Development; báo GVHD |
| 13 | Không làm mờ mặt người và biển số trong v1 (§8.1) | Người dùng | 11/11/2026 | GVHD xác nhận |
| 15 | Theo hướng mặc định ở §2.1 khi phường chưa trả lời hoặc không duyệt | Người dùng | 11/11/2026 | GVHD xác nhận; mốc cuối đổi phạm vi (câu 15 ở bảng trên) |
| 20 | Giữ trạng thái nhiệm vụ Cancelled (FR-43). Dùng SM-3, SM-4 thay ba chỉ số của brief (§12). Không mở lại phản ánh đã Completed; giữ đánh giá sao FR-45 (§9) | Người dùng | 11/11/2026 | Phường xác nhận Cancelled (câu 20 ở bảng trên) |
| 21 | Không đưa việc giao và theo dõi đơn vị ngoài phường vào v1 (§9) | Mentor, người dùng | 29/10/2026 (quyết định 2) | Không |
| 28 | Cán bộ phường chụp ảnh tại hiện trường bằng web trên điện thoại; không đăng nhập app mobile (NFR-7) | Người dùng | 11/11/2026 | Không |
| 30 | AI ảnh cho thoát nước chỉ gồm Nhãn ảnh và so ảnh khi Gom nhóm; Mức gợi ý chỉ ở Lĩnh vực thí điểm; Sàng lọc chạy cho mọi ảnh (§5.3). Sửa 13/11/2026: so ảnh khi Gom nhóm chạy cho mọi Lĩnh vực (câu 41) | Người dùng | 11/11/2026 | GVHD xác nhận; dữ liệu nhãn "thoát nước" (câu 30 ở bảng trên) |
| 31 | Ảnh bắt buộc với mọi Loại phản ánh, kể cả Tiếng ồn, Không khí và mùi hôi (FR-6) | Người dùng | 11/11/2026 | Hỏi lại phường trong buổi làm việc |
| 34 | YOLOv8n theo AGPL-3.0: công bố mã trên nhánh `main` theo AGPL-3.0, không mua giấy phép Enterprise của Ultralytics (§6; kiến trúc AD-23 quy tắc 2) | Người dùng | 27/11/2026 | Không cần văn bản xác nhận của GVHD và các thành viên (người dùng chốt 27/11/2026) |
| 37 | App mobile cho Cán bộ phòng ban viết bằng Flutter, theo đơn đăng ký (kiến trúc A1) | Người dùng | 13/11/2026 | Không |
| 38 | Map Service là Google Maps Platform, theo đơn đăng ký (§4). Đã thay ngày 29/12/2026, xem câu 50 | Người dùng | 13/11/2026 | Không |
| 39 | Vị trí lấy từ GPS, EXIF của ảnh khi có, hoặc ghim (FR-7), theo đơn đăng ký | Người dùng | 13/11/2026 | Câu 36 ở bảng trên |
| 40 | Người dân đăng ký tài khoản trước khi gửi phản ánh, vẫn định danh bằng Zalo (FR-1), theo đơn đăng ký | Người dùng | 13/11/2026 | Báo GVHD cách hiểu "đăng ký" |
| 41 | So ảnh khi Gom nhóm chạy cho cả 5 Lĩnh vực (§5.3, FR-10), theo đơn đăng ký; thay một phần câu 30 | Người dùng | 13/11/2026 | Ảnh đánh giá cho ba Lĩnh vực không có AI ảnh (§6) |
| 42 | Model: CLIP `openai/clip-vit-base-patch32` cho Sàng lọc và Nhãn ảnh, YOLOv8n cho nhận diện loại rác (§6), theo đơn đăng ký | Người dùng | 13/11/2026 | Câu 34 ở bảng trên |
| 43 | Phân quyền theo đơn đăng ký: Admin duyệt Hàng chờ, tiếp nhận và chuyển, xem toàn phường, kiêm quản trị; Cán bộ phường xử lý Nhóm được chuyển (§4, §5.4, NFR-4) | Người dùng | 13/11/2026 | Câu 46 ở bảng trên; phường xác nhận |
| 44 | Giữ vai trò Lãnh đạo chỉ xem (FR-61) và hai trạng thái Rejected, Closed (§4.1), dù đơn đăng ký không nêu; đơn sửa thành "bốn trạng thái chính, cộng Rejected" | Người dùng | 13/11/2026 | Sửa đơn; báo GVHD |
| 45 | "Phạm vi phụ trách" của Cán bộ phường là các Nhóm Admin đã chuyển cho chính người đó (FR-18) | Người dùng | 13/11/2026 | Không |
| 48 | Bỏ Nhóm xử lý. Mỗi Nhiệm vụ có một Người nhận; Người nhận ghi Người đi cùng (cùng Đơn vị) lúc nộp Minh chứng; Người đi cùng chỉ nhận thông báo On Hold (FR-24) | Người dùng | 24/12/2026 | Báo GVHD: lệch dòng 82 của đơn đăng ký ("assigns tasks ... to a team") |
| 49 | Công ty môi trường có một số điện thoại chung, đặt trong cấu hình. Người nhận gọi từ app và ghi Mốc đã báo, không bắt buộc. Admin đọc mốc để theo dõi tiến độ; không nhắc, không số liệu (FR-64). Cảnh báo On Hold thêm câu gọi để dừng dọn (FR-33, FR-42) | Người dùng | 24/12/2026 | Phường cho số điện thoại; xác nhận chỉ việc dọn rác cần báo |
| 50 | Map Service: bản đồ bằng MapLibre với dữ liệu OpenStreetMap tự host, đổi tọa độ sang địa chỉ bằng VietMap gọi từ backend (§4; kiến trúc AD-21); thay câu 38 | Người dùng | 29/12/2026 | Câu 35 ở bảng trên; báo GVHD |
| 51 | Không có GPS và không ảnh nào có tọa độ EXIF thì Người dân ghim trên bản đồ hoặc nhập vị trí bằng chữ; backend đổi chữ ra tọa độ khi nhận lệnh gửi, không đổi được hoặc ra ngoài phường thì từ chối (FR-7); bổ sung câu 39 | Nhóm (Jira) | 24/12/2026 | Câu 35 ở bảng trên; có lưu chữ đã nhập không (Story 2.4) |
| 52 | Mô tả không bắt buộc, tối đa 300 từ (FR-6). Bản nháp phản ánh giữ tối đa 24 giờ, kể cả khi Người dân không đồng ý xử lý dữ liệu (FR-6, NFR-10) | Nhóm (Jira) | 24/12/2026 | Chức năng nào bị giới hạn khi không đồng ý (Story 2.1) |
| 53 | Các trường của hồ sơ cán bộ và hồ sơ Người dân (FR-2) | Nhóm (Jira) | 24/12/2026 | Trường nào tự sửa được (Story 1.7, 1.10) |

## 15. Chỉ mục giả định

Mọi thẻ `[ASSUMPTION]` trong PRD, chia theo người cần xác nhận. Nên đưa các mục cần phường xác nhận vào danh sách hỏi trong buổi làm việc.

**Cần UBND phường xác nhận**

- §3.3 — UJ-1 đến UJ-10 là hành trình giả định.
- FR-61 — mọi Lãnh đạo xem mọi Lĩnh vực, không chia theo mảng Phó Chủ tịch phụ trách.
- FR-61 — Lãnh đạo không nhận thông báo trong v1.
- FR-62 — "người phụ trách" là Người nhận của Nhiệm vụ.
- FR-62 — "đã xử lý" là đã nộp Minh chứng, chưa cần Nghiệm thu.
- FR-62 — "đã trả lời công dân" là thông báo kết quả Completed hoặc Closed đã gửi; không có hạn trả lời riêng.
- FR-63 — Hạn đọc 4 giờ theo đồng hồ.
- FR-63 — quá hạn đọc chỉ hiện nhãn, không báo riêng Cán bộ phụ trách.
- FR-64 — chỉ việc dọn rác cần báo Công ty môi trường.
- §4.1 — thêm trạng thái nhiệm vụ Cancelled.
- §4.1 — Closed không mở lại được.
- FR-8 — không chia sẻ thông tin liên hệ của Người gửi khi phường chuyển việc ra ngoài.
- FR-5 — danh mục Đơn vị xử lý mặc định.
- FR-57 — bảng quy tắc và khung giờ đêm mặc định.
- FR-23 — mức Cao dùng mốc khẩn cấp 1 ngày làm việc.
- FR-51 — Cảnh báo đỏ chỉ trên web trong v1.
- FR-52 — gỡ Cờ chỉ từ AI không cần ra hiện trường.
- §4.1 — "người được giao tiếp tục" nghĩa là Declined chuyển sang Accepted.
- FR-1 — số điện thoại bắt buộc để gửi phản ánh.
- FR-1 — đăng ký là một bước xác nhận trong Mini App, mở khi Người dân gửi phản ánh lần đầu (thêm 13/11/2026).
- FR-7 — chặn vị trí ngoài ranh giới phường.
- FR-8 — giữ phản ánh không bị từ chối 24 tháng (giá trị tạm).
- §4.1 — Admin xử lý Cờ nguy hại và đóng ngoài thẩm quyền khi Nhóm ở Submitted; Cán bộ phụ trách xử lý sau khi chuyển (thêm 13/11/2026).
- FR-14 — chỉ Admin gom, tách, gộp nhóm (thêm 13/11/2026).
- FR-16 — tiếp nhận và chuyển là một thao tác (thêm 13/11/2026).
- FR-16 — Admin chọn tay, có hiển thị số Nhóm đang mở (thêm 13/11/2026).
- FR-18 — khóa Cán bộ phường còn Nhóm đang mở thì Admin chuyển lại (thêm 13/11/2026).
- FR-34 — Admin không nhận thông báo riêng ngoài Hàng chờ và Cảnh báo đỏ (thêm 13/11/2026).
- FR-18 — chỉ Admin chuyển lại quyền phụ trách.
- FR-19 — bắt buộc có Mức cuối trước khi giao.
- FR-20 — Xác minh hiện trường không bắt buộc.
- FR-22 — Cán bộ phường đổi được Hạn chót.
- FR-29 — ảnh Minh chứng phải chụp trực tiếp.
- FR-30 — không bắt buộc ghi kết quả Kiểm tra hiện trường.
- FR-31 — Người dân không thấy thông tin Nhiệm vụ.
- FR-34 — cán bộ phường chỉ nhận thông báo trong web.
- FR-39 — mốc nhắc 24 giờ.
- FR-41 — chỉ Admin mở lại được dữ liệu đang ẩn, có ghi lịch sử.
- SM-5 — đo bằng khảo sát.

**Cần GVHD xác nhận**

- §2.1 — GVHD chấp nhận hướng mặc định (nhóm đã chấp nhận 11/11/2026).
- §6 — có người ngoài nhóm gán nhãn độc lập.
- §6 — thước đo cụ thể cho SM-R1 đến SM-R3.
- §6 — nhóm tự dựng ảnh không hợp lệ cho tập đánh giá.
- FR-50 — danh sách lớp nguy hại và y tế.
- FR-50 — ưu tiên recall cho nhãn nguy hại và y tế.
- SM-R5 — dựng ảnh đánh giá bằng vật mẫu an toàn.
- §10.3 — tầng phân luồng, thẩm quyền và an toàn không cắt.
- §5.3 — cách hiểu quyết định 4: phạm vi AI theo Lĩnh vực (nhóm đã chốt 11/11/2026).
- FR-60 — Nhãn ảnh ở mức Lĩnh vực.
- FR-60 — Nhãn ảnh chạy cho ảnh của mọi Phản ánh.

**Nhóm tự chốt**

- §4 — mỗi tài khoản một vai trò.
- §4 — mỗi Cán bộ phòng ban thuộc đúng một Đơn vị xử lý.
- §4 — tối đa một Nhiệm vụ đang mở mỗi Đơn vị trong một Nhóm.
- FR-58 — nhãn ảnh chỉ gợi ý sửa Loại phản ánh.
- FR-59 — đơn vị ngoài hệ thống không chủ trì.
- §4.1 — thêm trạng thái nhiệm vụ On Hold.
- FR-50 — có chất thải nguy hại thì Mức gợi ý Cao.
- FR-3 — Admin tạo được tài khoản Admin.
- FR-3 — báo Cán bộ phụ trách khi khóa cán bộ có Nhiệm vụ đang mở.
- FR-3 — chỉ khóa, không xóa tài khoản có lịch sử.
- FR-6 — tối đa 5 ảnh mỗi phản ánh.
- FR-7 — thứ tự GPS, EXIF, ghim bản đồ.
- FR-7 — Mini App đọc được EXIF của ảnh Người dân chọn (thêm 13/11/2026).
- FR-8 — đổi phiên bản nội dung đồng ý thì phải đồng ý lại.
- FR-9 — định nghĩa "lặp lại".
- FR-10 — Đề xuất gom là liên kết chờ duyệt.
- FR-11 — Mức gợi ý của Nhóm lấy mức cao nhất.
- FR-12 — tự phân tích lại khi AI Module hoạt động trở lại.
- FR-13 — thứ tự sắp Hàng chờ.
- FR-13 — quy tắc chọn Phản ánh đại diện.
- FR-13 — bán kính mặc định 100 m.
- FR-13 — nội dung và thứ tự danh sách Nhóm nguy hại.
- FR-14 — điều kiện gộp hai Nhóm.
- FR-23 — hiển thị số Nhiệm vụ đang mở khi chọn Người nhận.
- FR-24 — Người đi cùng chỉ chọn trong cùng Đơn vị với Nhiệm vụ.
- FR-27 — chỉ từ chối được ở Assigned.
- FR-31 — Người dân không thấy Phản ánh của người khác trong cùng Nhóm.
- FR-33 — thêm hai sự kiện ngoài quyết định 11.
- FR-34 — thông báo cần xử lý không tự ẩn.
- FR-37 — định nghĩa thời gian xử lý.
- FR-38 — xuất CSV.
- FR-38 — chỉ Admin xuất CSV (thêm 13/11/2026).
- FR-39 — Hạn chót gần thì nhắc ngay.
- FR-41 — ảnh gắn cờ chưa quyết định không bị ẩn hay xóa.
- FR-45 — mỗi Người gửi đánh giá một lần, không sửa.
- FR-45 — điểm hiển thị cho Cán bộ phường ở chi tiết Nhóm và ở FR-37.
- FR-64 — chỉ ghi mốc ở Accepted hoặc Returned.
- NFR-1 — 5 giây ở 95% lần gửi.
- NFR-2 — 2 phút ở 95% phản ánh, hết hạn sau 10 phút.
- NFR-3 — 50 phản ánh mỗi ngày, 20 cán bộ đồng thời.
- NFR-4 — Cán bộ phòng ban không xem Hàng chờ chung.
- NFR-5 — phiên web 8 giờ, khóa 15 phút sau 5 lần sai.
- NFR-7 — cỡ chữ hệ thống; Chrome và Edge; màn hình từ 1366 px.
- NFR-7 — nghĩa của "chụp trực tiếp" trên web.
- NFR-10 — nén ảnh về tối đa 2 MB.
- NFR-11 — sao lưu hằng ngày, giữ 14 ngày.
- §10.3 — giữ FR-37 khi cắt FR-36; các bước cắt từ 3 trở đi.
- §10.3 — FR-61 đến FR-63 không cắt vì là yêu cầu của phường.
- SM-4 — mốc 7 ngày.

**Giao cho kiến trúc**

- FR-41 — cách xử lý bản sao lưu cũ.
