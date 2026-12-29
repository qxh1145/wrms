---
status: final
stepsCompleted: [1, 2, 3, 4]
inputDocuments:
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md
  - _bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/addendum.md
  - _bmad-output/planning-artifacts/architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md
  - _bmad-output/planning-artifacts/chot-2026-10-29.md
  - _bmad-output/planning-artifacts/de-xuat-phan-luong-2026-10-29.md
---

# WRMS - Epic Breakdown

## Overview

Tài liệu này tách yêu cầu của WRMS thành epic và story để nhóm triển khai. Nguồn là PRD (bản 16/11/2026), addendum của PRD, tài liệu kiến trúc (bản 16/11/2026), file chốt `chot-2026-10-29.md` và đề xuất phân luồng. Dự án chưa có tài liệu UX.

Thuật ngữ theo PRD §4. ID của FR và NFR giữ nguyên như PRD (FR-1 đến FR-64; FR-46, 47, 48, 49, 54 đã bỏ). ID của quyết định kiến trúc (AD-1 đến AD-27), điểm còn mở (M1 đến M12), điểm cần kiểm (S0 đến S10) và rủi ro (R1 đến R11) theo tài liệu kiến trúc.

## Requirements Inventory

### Functional Requirements

58 FR còn hiệu lực, xếp theo 12 nhóm nghiệp vụ của PRD §5. Dòng "Tầng cắt giảm" theo PRD §10.3: Lõi là "Lõi luận điểm (không cắt)"; PL-AT là "Phân luồng, thẩm quyền và an toàn (không cắt)"; NC là "Nghiên cứu (không cắt)"; Cắt-n là bước cắt thứ n của "Phần thêm".

#### 5.1 Tài khoản và danh mục (nhóm nghiệp vụ 1)

FR-1: Người dân đăng ký tài khoản qua Zalo. Người dân đăng ký tài khoản WRMS bằng tài khoản Zalo trên Zalo Mini App, không mật khẩu, không SMS, không bước xác minh số điện thoại riêng; phải có tài khoản trước khi gửi phản ánh. Người chưa đăng ký mở được Mini App nhưng không gửi được; bấm gửi phản ánh lần đầu thì Mini App mở bước đăng ký: xác nhận dùng tài khoản Zalo và cung cấp số điện thoại qua `getPhoneNumber` kèm lời giải thích mục đích (Cán bộ phường liên hệ khi cần); từ chối cho số thì không đăng ký được và không gửi được. Mỗi ID Zalo gắn đúng một tài khoản Người dân; sau khi đăng ký thì vào thẳng, không có màn hình đăng nhập; tài khoản luôn có vai trò Người dân, không tự nâng vai trò. Máy chủ phải xác thực danh tính Zalo, không tin ID do Mini App gửi lên (`getUserID` hoặc `getAccessToken` kèm `appsecret_proof`, kiến trúc chốt). Nếu spike cho thấy `getPhoneNumber` không chạy trên bản Development thì Mini App cho tự nhập số, không xác minh; ánh xạ ID Mini App với user_id theo OA giao cho kiến trúc.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: đăng ký là một bước xác nhận mở khi gửi lần đầu, không biểu mẫu ngoài số điện thoại (phường); số điện thoại bắt buộc (phường); spike `getPhoneNumber`; báo GVHD cách hiểu "đăng ký".

FR-2: Đăng nhập, mật khẩu, hồ sơ cá nhân. Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin đăng nhập bằng tài khoản và mật khẩu, đăng xuất, đổi mật khẩu, sửa hồ sơ cá nhân của mình; Người dân vào bằng tài khoản Zalo (FR-1), không có mật khẩu, không có khôi phục mật khẩu, và sửa được hồ sơ của mình. Cán bộ phòng ban đăng nhập trên app mobile; Cán bộ phường, Lãnh đạo, Admin đăng nhập trên web; đăng nhập sai nền tảng thì nhận thông báo lỗi nêu đúng nền tảng cần dùng. Tài khoản bị Admin khóa không đăng nhập được, kể cả khi còn phiên cũ. Cán bộ quên mật khẩu thì Admin đặt lại (FR-3).
  Nhãn: CXM-4; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-3: Admin quản lý tài khoản cán bộ. Admin (web) tạo, sửa, khóa, mở khóa và đặt lại mật khẩu cho tài khoản Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin, kể cả tạo Admin khác. Khi tạo Cán bộ phòng ban, Admin phải chọn Đơn vị xử lý ở chế độ trong hệ thống. Khi khóa một Cán bộ phòng ban đang là Người nhận của Nhiệm vụ đang mở, Admin thấy số Nhiệm vụ đó và Cán bộ phụ trách nhận thông báo để thu hồi và giao lại (FR-43, FR-25). Tài khoản đã có lịch sử thao tác không xóa hẳn được, chỉ khóa.
  Nhãn: CXM-4, CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: Admin tạo được Admin; báo Cán bộ phụ trách khi khóa cán bộ có Nhiệm vụ đang mở; chỉ khóa không xóa (cả ba nhóm tự chốt); câu mở 4, 46.

FR-4: Admin quản lý danh mục 2 cấp. Admin (web) thêm, sửa, ẩn Lĩnh vực và Loại phản ánh; mỗi Loại phản ánh thuộc đúng một Lĩnh vực. Dữ liệu mặc định khi cài đặt: 5 Lĩnh vực môi trường sống ở §4 và 16 Loại phản ánh ở §3 của `de-xuat-phan-luong-2026-10-29.md`; không cài sẵn Lĩnh vực vỉa hè, đường, đèn chiếu sáng. Loại phản ánh bị ẩn không hiện khi Người dân gửi phản ánh mới; phản ánh cũ vẫn hiển thị đúng tên loại. Lĩnh vực thí điểm không ẩn được, không đổi được mã, chỉ đổi được tên hiển thị; không có thao tác bật tắt AI trên giao diện Admin.
  Nhãn: CXM-4; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-5: Admin quản lý Đơn vị xử lý. Admin (web) thêm, sửa, ẩn Đơn vị xử lý, đặt chế độ của từng đơn vị, xem danh sách cán bộ thuộc mỗi đơn vị. Mỗi đơn vị có mã, tên, loại (phòng chuyên môn, đơn vị sự nghiệp, ngoài UBND) và chế độ "trong hệ thống" hoặc "phối hợp ngoài hệ thống" (FR-59). Mặc định khi cài đặt: Phòng Kinh tế, Hạ tầng và Đô thị; Phòng Văn hóa - Xã hội; Trung tâm Cung ứng dịch vụ sự nghiệp công; Trạm Y tế (trong hệ thống); Công an phường (phối hợp ngoài hệ thống); chỉ có đơn vị đặt tại phường. Đơn vị bị ẩn không xuất hiện trong Gợi ý phân luồng và khi giao Nhiệm vụ mới, Nhiệm vụ cũ vẫn hiện đúng tên; đơn vị trong hệ thống chưa có Cán bộ phòng ban nào thì hiện cảnh báo trên màn hình Admin.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi (FR-1 đến FR-8) và PL-AT (nêu ở cả hai tầng); Giả định/chờ xác nhận: danh mục Đơn vị xử lý mặc định chờ phường xác nhận; quyết định 9 của brief (không có đơn vị ngoài phường) chờ phường; câu mở 24.

#### 5.2 Gửi phản ánh (nhóm nghiệp vụ 2)

FR-6: Gửi phản ánh. Người dân (Mini App) gửi một phản ánh gồm một Loại phản ánh, mô tả, một hoặc nhiều ảnh chụp trực tiếp hoặc chọn từ thư viện, và vị trí. Không gửi được khi thiếu Loại phản ánh, thiếu ảnh hoặc thiếu vị trí; ảnh bắt buộc với mọi Loại phản ánh, kể cả Tiếng ồn, Không khí và mùi hôi; tối đa 5 ảnh mỗi phản ánh. Sau khi gửi, phản ánh ở Submitted và có trong danh sách phản ánh của Người gửi; phản ánh được lưu và xác nhận kể cả khi AI Module không phản hồi (FR-12, NFR-1). Mô tả không bắt buộc, tối đa 300 từ. Gửi thất bại vì mất mạng thì giữ làm bản nháp trên điện thoại để gửi lại, tối đa 24 giờ (NFR-10); không đồng ý xử lý dữ liệu (FR-8) thì phản ánh không được gửi và cũng được giữ như vậy. Khi chọn Loại phản ánh thuộc Lĩnh vực thí điểm, màn hình gửi hiện lưu ý an toàn cố định (thấy kim tiêm, hóa chất, pin, ắc quy thì không chạm vào, chụp từ xa, không tự thu dọn); lưu ý không chặn việc gửi.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: tối đa 5 ảnh (nhóm tự chốt); ảnh bắt buộc mọi loại đã chốt 11/11, hỏi lại phường.

FR-7: Xác định vị trí. Người dân (Mini App) xác định vị trí bằng GPS (`getLocation`), EXIF của ảnh khi có tọa độ, ghim trên bản đồ, hoặc nhập vị trí bằng chữ. Thứ tự mặc định: GPS; nếu từ chối quyền hoặc không có GPS thì dùng EXIF của ảnh đầu tiên có tọa độ; nếu không ảnh nào có thì yêu cầu ghim trên bản đồ hoặc nhập vị trí. Vị trí nhập bằng chữ được backend đổi ra tọa độ khi nhận lệnh gửi; không đổi được thì không gửi được. Khi vị trí là tọa độ, Người dân luôn thấy ghim và kéo được trước khi gửi; hệ thống lưu nguồn vị trí (GPS, EXIF, ghim hoặc nhập tay), hiển thị địa chỉ từ tọa độ qua Map Service (Map Service lỗi vẫn gửi được với tọa độ), và gán Khu vực (Hòa Xuân, Hòa Châu, Hòa Phước) từ tọa độ lúc gửi. Vị trí ngoài ranh giới phường Hòa Xuân thì không gửi được, kèm thông báo giải thích; ranh giới là hợp của ba Khu vực, lưu trong một file GeoJSON thuộc cấu hình do nhóm dựng từ dữ liệu mở. Nếu spike cho thấy ảnh từ `chooseImage` không còn EXIF thì nhánh EXIF không có dữ liệu, chỉ dùng GPS, ghim hoặc nhập vị trí.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: thứ tự GPS, EXIF, ghim (nhóm); Mini App đọc được EXIF (nhóm, spike câu 36); chặn vị trí ngoài ranh giới (phường); câu mở 35 (VietMap), 36.

FR-8: Đồng ý xử lý dữ liệu cá nhân khi gửi. Người dân (Mini App) phải đồng ý cho UBND phường xử lý ảnh, vị trí và thông tin liên hệ trước khi gửi phản ánh đầu tiên. Nội dung đồng ý nêu: mục đích; ai được xem (Admin và Cán bộ phường, Lãnh đạo UBND phường, Cán bộ phòng ban được giao việc); thời hạn ẩn rồi xóa dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại (90 ngày, FR-41); thời hạn lưu phản ánh khác (giá trị tạm 24 tháng); WRMS không gửi ảnh, mô tả, thông tin liên hệ ra ngoài UBND phường, ngoại lệ duy nhất là tọa độ và vị trí Người gửi tự nhập, gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ; khi phường chuyển việc lên cấp trên hoặc báo Công an phường, cán bộ có thể chia sẻ ảnh, mô tả, vị trí, không kèm họ tên và số điện thoại Người gửi. Hệ thống lưu thời điểm và phiên bản nội dung đã đồng ý. Khi nội dung đổi phiên bản, Người dân phải đồng ý lại trước lần gửi tiếp theo.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: 24 tháng là giá trị tạm (phường; câu mở 10, 11); không chia sẻ thông tin liên hệ khi chuyển việc ra ngoài (phường); đổi phiên bản thì đồng ý lại (nhóm); câu mở 22.

#### 5.3 Phân tích tự động (nhóm nghiệp vụ 3)

Phạm vi AI theo Lĩnh vực (bảng §5.3, dòng 408 đến 415): Sàng lọc và Gom nhóm (vị trí, Loại phản ánh, ảnh) chạy cho cả 5 Lĩnh vực; Nhãn ảnh "rác" cho Rác và vệ sinh môi trường, "thoát nước" cho Thoát nước và vệ sinh khu dân cư, ba Lĩnh vực còn lại không có nhãn riêng nhưng ảnh vẫn được kiểm hai nhãn; Mức gợi ý và nhãn nguy hại, y tế chỉ cho Rác và vệ sinh môi trường (Lĩnh vực thí điểm); Gợi ý phân luồng dùng bảng quy tắc, không dùng ảnh, ở mọi Lĩnh vực. AI Module là dịch vụ riêng, chạy trên server của dự án, không gọi AI API bên ngoài; mọi kết quả chỉ là gợi ý.

FR-9: Sàng lọc ảnh không hợp lệ. AI Module gắn cờ từng ảnh có thể không hợp lệ, mỗi Ảnh bị gắn cờ có đúng một trong ba lý do: không phải cảnh thật, không đọc được, hoặc lặp lại ("lặp lại" là trùng với một ảnh khác đã có trong WRMS, cùng hoặc khác Phản ánh). Sàng lọc chạy cho mọi Lĩnh vực. Sàng lọc không bao giờ tự từ chối Phản ánh; Phản ánh có Ảnh bị gắn cờ vẫn vào Hàng chờ ở Submitted.
  Nhãn: không; Tầng cắt giảm: Cắt-2 (kéo theo bỏ FR-15, phần Ảnh bị gắn cờ ở FR-13, phần xóa ảnh bị loại ở FR-41, RQ-4, SM-R3; Admin tự xem mọi ảnh); Giả định/chờ xác nhận: định nghĩa "lặp lại" (nhóm); nguồn ảnh không hợp lệ để huấn luyện chưa có (câu mở 9).

FR-10: Gom nhóm phản ánh cùng hiện trường. AI Module tạo Đề xuất gom nối một Phản ánh mới với một Nhóm phản ánh đang mở (Submitted, Received hoặc In Progress), dựa trên vị trí, Loại phản ánh và ảnh; không gom vào Nhóm đã Completed hoặc Closed. Trong khi Đề xuất gom chờ duyệt, Phản ánh mới vẫn ở nhóm một phần tử của nó, ở Submitted, hiện trong Hàng chờ với nhãn "đề xuất gom". Admin xác nhận thì Phản ánh vào Nhóm, nhận trạng thái của Nhóm, Người gửi được báo trạng thái đó; Admin bác thì Phản ánh ở lại nhóm một phần tử. So ảnh chạy cho cả 5 Lĩnh vực; vị trí, Loại phản ánh và khoảng thời gian là điều kiện lọc trước khi so ảnh; ngưỡng khoảng cách, khoảng thời gian và độ giống ảnh là tham số chọn qua đánh giá ở §6, không cố định trong PRD. Đề xuất gom của AI và quyết định của Admin lưu riêng, đủ để đo SM-2.
  Nhãn: CXM-1; Tầng cắt giảm: NC; Giả định/chờ xác nhận: Đề xuất gom là liên kết chờ duyệt (nhóm); câu mở 1.

FR-11: Gợi ý mức ưu tiên cho Lĩnh vực thí điểm. AI Module nhận diện loại rác trong ảnh của phản ánh thuộc Lĩnh vực thí điểm và suy ra Mức gợi ý Thấp, Trung bình hoặc Cao từ độ đa dạng của rác và việc có rác đặc biệt (nguy hại, y tế, xây dựng, cồng kềnh). Phản ánh thuộc Lĩnh vực khác không có Mức gợi ý. Mỗi Mức gợi ý kèm danh sách loại rác phát hiện được; Mức gợi ý của Nhóm là mức cao nhất trong các Phản ánh của Nhóm. Chạy lại AI Module chỉ cập nhật Mức gợi ý, không ghi đè Mức cuối đã đặt.
  Nhãn: CXM-1; Tầng cắt giảm: NC; Giả định/chờ xác nhận: Mức gợi ý của Nhóm lấy mức cao nhất (nhóm); câu mở 17 (ngưỡng tối thiểu), 34 (giấy phép YOLOv8n).

FR-12: Tiếp nhận không phụ thuộc AI. Hệ thống nhận và đưa Phản ánh vào Hàng chờ khi AI Module lỗi, quá thời gian hoặc bị tắt để bảo trì. Phản ánh hiện trong Hàng chờ ngay khi gửi với nhãn "đang phân tích" cho đến khi có kết quả AI hoặc hết thời hạn ở NFR-2 (10 phút); hết hạn thì nhãn đổi thành "chưa phân tích". Phản ánh "chưa phân tích" được phân tích lại khi AI Module hoạt động trở lại, nếu vẫn ở Submitted. Mọi thao tác của Admin và Cán bộ phường (tiếp nhận, từ chối, đặt Mức cuối, giao Nhiệm vụ) làm được trên Phản ánh "đang phân tích" hoặc "chưa phân tích". AI lỗi thì không có Cờ nguy hại tự động; Admin hoặc Cán bộ phụ trách gắn Cờ tay (FR-51).
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: tự phân tích lại khi AI Module hoạt động trở lại (nhóm).

FR-50: Phát hiện dấu hiệu chất thải nguy hại hoặc chất thải y tế. AI Module gắn nhãn "nguy hại" hoặc "y tế" cho ảnh của phản ánh thuộc Lĩnh vực thí điểm (là một phần của nhận diện loại rác ở FR-11); khi có nhãn, hệ thống tạo Cờ nguy hại Chờ xác nhận cho Nhóm của Phản ánh (FR-51). Nhãn "nguy hại" ứng với ít nhất pin, ắc quy, bóng đèn huỳnh quang, can hoặc chai hóa chất; nhãn "y tế" ứng với ít nhất kim tiêm, bơm tiêm, bông băng y tế, chai lọ thuốc. Mỗi nhãn kèm ảnh có nhãn và độ tin cậy, hiển thị trong Cảnh báo đỏ; ngưỡng chỉnh để ưu tiên recall; Phản ánh có nhãn này có Mức gợi ý Cao. AI Module không tự xác nhận Cờ, không chặn Người dân gửi, không từ chối phản ánh; phản ánh ngoài Lĩnh vực thí điểm không được AI gắn nhãn này. Khi một Nhóm có Cờ Chờ xác nhận được gộp vào Nhóm khác (FR-10, FR-14), Nhóm đích nhận Cờ Chờ xác nhận nếu chưa có Cờ hoặc Cờ của nó ở Đã gỡ hay Đã xử lý, và Nhiệm vụ đang mở của Nhóm đích sang On Hold; Cờ Đã gỡ hoặc Đã xử lý của nhóm nguồn không chuyển.
  Nhãn: không; Tầng cắt giảm: NC (thêm sau brief, dùng chung model của FR-11); Giả định/chờ xác nhận: danh sách lớp nguy hại và y tế, ưu tiên recall (GVHD); có chất thải nguy hại thì Mức gợi ý Cao (nhóm); câu mở 34.

FR-60: Nhãn ảnh cho hai Lĩnh vực có AI ảnh. AI Module gắn Nhãn ảnh "rác" hoặc "thoát nước" kèm độ tin cậy cho ảnh của mọi Phản ánh, kể cả Phản ánh Người dân xếp vào Lĩnh vực khác; ảnh không khớp nhãn nào thì không có Nhãn ảnh. Nhãn ảnh chỉ dùng để gợi ý Admin hoặc Cán bộ phụ trách sửa Loại phản ánh (FR-58); gợi ý hiện khi Nhãn ảnh thuộc Lĩnh vực khác với Lĩnh vực Người dân chọn và độ tin cậy vượt ngưỡng đặt trong cấu hình. Nhãn ảnh không tự đổi Loại phản ánh, không là điều kiện của bảng quy tắc (FR-57), không tự chọn Đơn vị xử lý, không tạo Mức gợi ý; khi loại được sửa thì Gợi ý phân luồng được tính lại. Nhãn của AI và Loại phản ánh cuối cùng lưu riêng. AI Module lỗi thì không có Nhãn ảnh; Gợi ý phân luồng vẫn chạy.
  Nhãn: không; Tầng cắt giảm: Cắt-8; Giả định/chờ xác nhận: Nhãn ảnh ở mức Lĩnh vực, Nhãn ảnh chạy cho ảnh của mọi Phản ánh (GVHD); dữ liệu và thước đo cho nhãn "thoát nước" chưa có, cần đo tỷ lệ gợi ý sửa loại sai trước khi bật (câu mở 30).

#### 5.4 Duyệt và tiếp nhận (nhóm nghiệp vụ 4)

Màn hình của Admin trên web; Cán bộ phường không thấy Hàng chờ.

FR-13: Hàng chờ theo Nhóm phản ánh. Admin (web) xem Hàng chờ; mỗi Nhóm hiển thị Phản ánh đại diện, số Phản ánh, Mức cuối hoặc Mức gợi ý (nếu có), số Ảnh bị gắn cờ, và các nhãn "đang phân tích", "chưa phân tích", "đề xuất gom". Sắp mặc định theo Mức cuối, nếu chưa có thì Mức gợi ý, rồi thời gian gửi cũ nhất; Nhóm chưa có mức nào xếp như Trung bình; Nhóm có Cờ nguy hại Chờ xác nhận luôn đứng đầu với nhãn đỏ bất kể thứ tự sắp và bộ lọc. Lọc được theo Lĩnh vực, Loại phản ánh, Mức ưu tiên, Đơn vị chủ trì gợi ý. Admin có danh sách Nhóm nguy hại toàn phường (mọi Nhóm có Cờ ở Chờ xác nhận hoặc Đã xác nhận, dù ở trạng thái nào; Chờ xác nhận đứng trước, rồi theo thời điểm gắn Cờ cũ nhất); Cán bộ phường có danh sách này trong phạm vi Nhóm mình phụ trách. Phản ánh đại diện mặc định là Phản ánh gửi sớm nhất không có Ảnh bị gắn cờ (nếu tất cả đều có thì là Phản ánh gửi sớm nhất), Admin đổi được; từ một Nhóm, Admin mở được mọi Phản ánh trong Nhóm và các Nhóm đang mở khác trong bán kính cấu hình (mặc định 100 m); Admin sửa được Loại phản ánh của một Phản ánh trong Hàng chờ, kể cả theo gợi ý từ Nhãn ảnh (FR-58, FR-60). Hàng chờ gồm Nhóm ở Submitted và Nhóm ở Received hoặc In Progress còn việc chỉ Admin làm (Ảnh bị gắn cờ chưa quyết định, Cán bộ phụ trách bị khóa); Nhóm ở Submitted chưa có Mức cuối, nên Mức cuối chỉ hiện, để xem, ở dòng của Nhóm đã chuyển, kèm nguồn của mức; Nhóm không có mức nào để trống ô mức (quyết định 51, 52 ngày 23/12/2026).
  Nhãn: CXM-1; Tầng cắt giảm: Lõi (phần Ảnh bị gắn cờ bị bỏ nếu cắt bước 2); Giả định/chờ xác nhận: thứ tự sắp Hàng chờ, quy tắc chọn Phản ánh đại diện, bán kính 100 m, nội dung và thứ tự danh sách Nhóm nguy hại (nhóm tự chốt).

FR-14: Xác nhận gom, tách và gộp nhóm thủ công. Admin (web) xác nhận hoặc bác Đề xuất gom, tách một hoặc nhiều Phản ánh khỏi Nhóm, và gộp hai Nhóm thành một; chỉ Admin làm được, kể cả với Nhóm đã chuyển cho Cán bộ phường (Cán bộ phường thấy gom sai thì báo Admin). Phản ánh bị tách thành Nhóm mới một phần tử ở Submitted; chỉ tách khỏi Nhóm phản ánh đang mở, không tách khỏi Nhóm Completed hoặc Closed. Gộp chỉ làm được khi cả hai Nhóm cùng ở Submitted, hoặc khi một Nhóm ở Submitted được gộp vào Nhóm đã Received hoặc In Progress; Phản ánh được gộp nhận trạng thái của Nhóm đích. Mỗi lần xác nhận, bác, tách, gộp ghi người thao tác và thời điểm (FR-35).
  Nhãn: CXM-1; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: điều kiện gộp hai Nhóm (nhóm); chỉ Admin gom, tách, gộp (phường).

FR-15: Quyết định Ảnh bị gắn cờ. Admin (web) giữ hoặc loại từng Ảnh bị gắn cờ. Ảnh bị loại không hiển thị cho Cán bộ phòng ban, không dùng làm ảnh trước khi Nghiệm thu, và bị xóa theo FR-41. Khi Nhóm có Cờ nguy hại Chờ xác nhận, Admin không loại được ảnh mang nhãn "nguy hại" hoặc "y tế" cho đến khi Cờ được xác nhận hoặc gỡ (FR-52). Nếu mọi ảnh của một Phản ánh bị loại: Nhóm chỉ gồm Phản ánh đó thì Admin không tiếp nhận được và phải từ chối (FR-17); Nhóm còn Phản ánh khác có ảnh hợp lệ thì Admin từ chối Phản ánh đó, hoặc tiếp nhận Nhóm để Cán bộ phụ trách gửi Yêu cầu bổ sung (FR-21).
  Nhãn: không; Tầng cắt giảm: PRD không xếp vào tầng nào; chỉ ghi bị bỏ kéo theo khi cắt bước 2 (FR-9); Giả định/chờ xác nhận: không.

FR-16: Tiếp nhận và chuyển phản ánh. Admin (web) tiếp nhận một Nhóm phản ánh và chuyển cho một Cán bộ phường trong một thao tác: phải chọn một Cán bộ phường không bị khóa làm Cán bộ phụ trách (FR-18), thiếu thì không tiếp nhận được; mọi Phản ánh trong Nhóm chuyển từ Submitted sang Received. Danh sách chọn hiển thị số Nhóm đang mở mà mỗi Cán bộ phường đang phụ trách; hệ thống không tự gợi ý người. Mọi Người gửi trong Nhóm nhận thông báo Received (FR-32); Cán bộ phụ trách nhận thông báo có Nhóm mới (FR-34). Admin thấy Gợi ý phân luồng (FR-58) để tham khảo khi tiếp nhận; sau khi chuyển, Admin vẫn xem được Nhóm nhưng không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: tiếp nhận và chuyển là một thao tác; Admin chọn tay, có hiển thị số Nhóm đang mở (phường); câu mở 16 (cách đóng Nhóm đã Received mà không cần xử lý), 47 (tiêu chí chọn Cán bộ phường, có cần gợi ý không).

FR-17: Từ chối phản ánh. Admin (web) từ chối một Phản ánh ở Submitted, kèm lý do bắt buộc; Phản ánh sang Rejected và không đổi trạng thái được nữa. Từ chối một Phản ánh trong Nhóm nhiều phần tử sẽ tách Phản ánh đó khỏi Nhóm; các Phản ánh còn lại giữ nguyên. Người gửi nhận thông báo kèm lý do (FR-32) và vẫn xem được lý do sau khi dữ liệu chi tiết đã bị xóa (FR-41). Khi Nhóm có Cờ nguy hại Chờ xác nhận, Admin không từ chối được Phản ánh nào của Nhóm cho đến khi Cờ được xác nhận hoặc gỡ (FR-52).
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-18: Cán bộ phụ trách Nhóm phản ánh. Hệ thống ghi một Cán bộ phụ trách cho mỗi Nhóm đã Received: Cán bộ phường mà Admin chuyển Nhóm tới (FR-16). Cán bộ phường chỉ thấy và chỉ thao tác trên Nhóm mình là Cán bộ phụ trách (chi tiết Nhóm, Nhiệm vụ, bản đồ điểm nóng, dashboard, thống kê); không thấy Hàng chờ và Nhóm của Cán bộ phường khác; Cán bộ phụ trách nhận thông báo về Nhiệm vụ của Nhóm (FR-34). Admin chuyển lại được một Nhóm đang mở cho Cán bộ phường khác, có ghi lịch sử, Cán bộ phụ trách cũ và mới nhận thông báo; Cán bộ phường không tự chuyển. Khi Admin khóa một Cán bộ phường còn phụ trách Nhóm đang mở, Admin thấy số Nhóm đó để chuyển lại.
  Nhãn: CXM-4; Tầng cắt giảm: Cắt-6 (PRD ghi "chuyển quyền phụ trách (FR-18)"); Giả định/chờ xác nhận: chỉ Admin chuyển lại quyền phụ trách; khóa Cán bộ phường còn Nhóm đang mở thì Admin chuyển lại (phường); câu mở 4, 47.

#### 5.5 Xử lý của cán bộ phường (nhóm nghiệp vụ 5)

Màn hình của Cán bộ phường trên web, chỉ trên các Nhóm mình phụ trách.

FR-19: Đặt Mức cuối. Cán bộ phường (web) đặt hoặc đổi Mức cuối (Thấp, Trung bình, Cao) của một Nhóm phản ánh ở mọi Lĩnh vực, từ khi Nhóm được chuyển cho mình (Received hoặc In Progress); Admin không đặt Mức cuối. Mức gợi ý và Mức cuối lưu riêng; Mức cuối lưu kèm người đặt và thời điểm; mỗi lần đổi ghi lịch sử (FR-35). Với Lĩnh vực thí điểm, giao diện hiển thị Mức gợi ý và loại rác phát hiện được cạnh ô chọn Mức cuối. Nhóm phải có Mức cuối trước khi giao Nhiệm vụ.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: bắt buộc có Mức cuối trước khi giao (phường); quyết định 5 (ai đặt Mức cuối) chờ phường xác nhận.

FR-20: Ghi nhận xác minh hiện trường. Cán bộ phường (web, dùng được trên trình duyệt điện thoại để chụp ảnh, NFR-7) ghi kết quả Xác minh hiện trường (ghi chú, ảnh) vào một Nhóm phản ánh ở Received. Kết quả hiển thị cho Người nhận khi xem Nhiệm vụ (FR-42). Xác minh hiện trường không bắt buộc trước khi giao Nhiệm vụ.
  Nhãn: không; Tầng cắt giảm: Cắt-6; Giả định/chờ xác nhận: Xác minh hiện trường không bắt buộc (phường).

FR-21: Yêu cầu bổ sung thông tin. Cán bộ phường (web) gửi Yêu cầu bổ sung cho Người gửi của một Phản ánh ở Received hoặc In Progress; Người gửi trả lời bằng chữ và ảnh trong Mini App. Không gửi được cho Phản ánh ở Submitted, Completed, Rejected hoặc Closed; Yêu cầu bổ sung đang mở tự đóng khi Nhóm sang Closed. Thông tin bổ sung gắn vào đúng Phản ánh của Người gửi đó, kể cả khi Phản ánh thuộc Nhóm nhiều phần tử; Người dân chỉ bổ sung được khi có Yêu cầu bổ sung đang mở, không có nút bổ sung tự do. Cán bộ phụ trách nhận thông báo khi Người gửi trả lời (FR-34).
  Nhãn: không; Tầng cắt giảm: Cắt-7; Giả định/chờ xác nhận: không.

FR-22: Theo dõi tiến độ Nhiệm vụ. Cán bộ phường (web) xem trạng thái, Hạn chót và lịch sử của mọi Nhiệm vụ thuộc các Nhóm mình phụ trách, và đổi Hạn chót của Nhiệm vụ đang mở. Danh sách Nhiệm vụ lọc được theo trạng thái nhiệm vụ, Đơn vị xử lý, Người nhận, Nhiệm vụ quá hạn, sắp quá hạn, chưa đọc, chưa xử lý (FR-62). Chi tiết Nhóm hiển thị mọi Nhiệm vụ song song, mỗi Nhiệm vụ một dòng: Đơn vị, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Hạn chót, Mốc đã đọc và Mốc đã xử lý kèm thời điểm; thêm Mốc đã trả lời công dân của Nhóm. Đổi Hạn chót ghi lịch sử và báo cho Người nhận.
  Nhãn: CXM-4; Tầng cắt giảm: phần đổi Hạn chót: Cắt-7 (việc đặt Hạn chót mới khi gỡ Cờ thuộc FR-52, không bị cắt theo); phần xem và lọc: PRD không nêu tầng; Giả định/chờ xác nhận: Cán bộ phường đổi được Hạn chót (phường); quyết định 8 và 13 chờ phường xác nhận.

#### 5.6 Phân công nhiệm vụ (nhóm nghiệp vụ 6)

FR-23: Giao Nhiệm vụ cho một Cán bộ phòng ban. Cán bộ phường (web) giao Nhiệm vụ cho một Nhóm phản ánh ở Received hoặc In Progress, chọn Đơn vị xử lý, một Cán bộ phòng ban của đơn vị đó làm Người nhận, và Hạn chót; Nhiệm vụ ở Assigned và Người nhận nhận thông báo (FR-33). Hạn chót điền sẵn 10 ngày làm việc kể từ lúc giao, hoặc 1 ngày làm việc nếu Mức cuối là Cao; sửa được; hai mốc và lịch ngày làm việc nằm trong cấu hình; không giao được khi thiếu Hạn chót hoặc Hạn chót ở quá khứ. Không giao được khi Đơn vị đó đã có một Nhiệm vụ đang mở trong Nhóm (Đơn vị khác nhau giao song song được), khi Nhóm là Nhóm nguy hại (FR-53) hoặc đã Closed: nút giao bị khóa và hiển thị lý do; quy tắc này áp dụng cho cả FR-25. Mỗi Nhóm có đúng một Đơn vị chủ trì trong các Nhiệm vụ đang mở: Nhiệm vụ đầu tiên là chủ trì nếu không chọn khác, đổi chủ trì được khi Nhiệm vụ chủ trì cũ đóng. Danh sách chọn Người nhận chỉ gồm cán bộ của Đơn vị đã chọn, hiển thị số Nhiệm vụ đang mở của mỗi người; Đơn vị ở chế độ phối hợp ngoài hệ thống không có Người nhận và đi theo FR-59.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: mức Cao dùng mốc khẩn cấp 1 ngày làm việc của QĐ 132/2026/QĐ-CTUBND (phường; câu mở 29); hiển thị số Nhiệm vụ đang mở (nhóm); quyết định 8 (Hạn chót thay bảng SLA) chờ phường.

FR-25: Giao lại Nhiệm vụ. Cán bộ phường (web) giao một Nhiệm vụ mới cho cùng Đơn vị hoặc Đơn vị khác sau khi Nhiệm vụ trước đã đóng ở Declined (lý do được chấp nhận) hoặc Cancelled. Nhiệm vụ mới có Người nhận và Hạn chót mới; Nhiệm vụ cũ giữ nguyên trong lịch sử. Phản ánh giữ trạng thái hiện tại (Received hoặc In Progress). Không giao lại được khi Nhóm là Nhóm nguy hại (FR-23).
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-43: Thu hồi Nhiệm vụ. Cán bộ phường (web) thu hồi một Nhiệm vụ ở Assigned, Accepted, Returned hoặc On Hold, kèm lý do bắt buộc; Nhiệm vụ sang Cancelled và không đổi trạng thái được nữa. Người nhận nhận thông báo kèm lý do (FR-33); Phản ánh giữ trạng thái hiện tại và Người gửi không nhận thông báo; nếu sau khi thu hồi mọi Nhiệm vụ còn lại đã Approved thì Nhóm sang Completed. Không thu hồi được Nhiệm vụ ở Submitted (phải Nghiệm thu trước, FR-30), trừ khi Nhiệm vụ Submitted đã bị chuyển On Hold do Cờ nguy hại (FR-53). Khi Cán bộ phường xác nhận Cờ nguy hại (FR-52), hệ thống thu hồi Nhiệm vụ On Hold của Nhóm với lý do "Phát hiện chất thải nguy hại", ghi người thao tác là Cán bộ phường đã xác nhận.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: thêm trạng thái Cancelled (phường xác nhận; câu mở 20).

#### 5.7 Nhận hoặc từ chối nhiệm vụ (nhóm nghiệp vụ 7)

FR-42: Cán bộ phòng ban xem nhiệm vụ của mình. Cán bộ phòng ban (app mobile) xem danh sách và chi tiết các Nhiệm vụ mà mình là Người nhận; danh sách lọc được theo trạng thái nhiệm vụ và Nhiệm vụ quá hạn. Lần đầu Người nhận mở chi tiết thì hệ thống ghi Mốc đã đọc (FR-62). Chi tiết gồm: ảnh trước (trừ ảnh bị loại), vị trí trên bản đồ, mô tả, Loại phản ánh, Mức cuối, Hạn chót, vai trò chủ trì hoặc phối hợp, các Đơn vị khác đang xử lý cùng Nhóm, kết quả Xác minh hiện trường (nếu có), lý do các lần bị trả lại, Người đi cùng của lần nộp gần nhất (nếu có). Người nhận có nút "Báo chất thải nguy hại" trên Nhiệm vụ ở Assigned, Accepted hoặc Returned (FR-51). Nhiệm vụ ở On Hold hiển thị cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải"; nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, cảnh báo có thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" và nút "Gọi Công ty môi trường" khi cấu hình có số (FR-64), gọi từ đây thì app không hỏi, không ghi mốc; không có nút chấp nhận, từ chối hay nộp Minh chứng; bản nháp Minh chứng chờ gửi lại của Nhiệm vụ đã sang On Hold hoặc Cancelled không gửi được, app báo lý do và giữ bản nháp.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-26: Chấp nhận Nhiệm vụ. Người nhận (app mobile) chấp nhận một Nhiệm vụ ở Assigned; Nhiệm vụ sang Accepted. Nếu Nhóm phản ánh đang ở Received, mọi Phản ánh trong Nhóm chuyển sang In Progress và mọi Người gửi nhận thông báo.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-27: Từ chối Nhiệm vụ kèm lý do. Người nhận (app mobile) từ chối một Nhiệm vụ ở Assigned, kèm lý do bắt buộc (thiếu lý do thì không từ chối được); Nhiệm vụ sang Declined và vẫn là Nhiệm vụ đang mở cho đến khi được xét. Cán bộ phụ trách nhận thông báo cần xét lý do (FR-34). Không từ chối được Nhiệm vụ đã Accepted.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: chỉ từ chối được ở Assigned (nhóm).

FR-28: Xét lý do từ chối. Cán bộ phường (web) chấp nhận hoặc không chấp nhận lý do từ chối của một Nhiệm vụ ở Declined. Chấp nhận: Nhiệm vụ đóng, giữ Declined, Cán bộ phường được đưa tới bước giao lại (FR-25). Không chấp nhận: Nhiệm vụ sang Accepted với cùng Người nhận và Hạn chót. Người nhận nhận thông báo kết quả xét trong cả hai trường hợp (FR-33). Khi Nhóm là Nhóm nguy hại, chỉ chấp nhận được lý do; "không chấp nhận" bị khóa cho đến khi Cờ sang Đã gỡ hoặc Đã xử lý (FR-53).
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: "người được giao tiếp tục" nghĩa là Declined sang Accepted, không về Assigned (phường).

#### 5.8 Nghiệm thu (nhóm nghiệp vụ 8)

FR-29: Nộp Minh chứng. Người nhận (app mobile) nộp Minh chứng cho một Nhiệm vụ ở Accepted hoặc Returned; không nộp được khi không có ít nhất một ảnh sau xử lý. Ảnh Minh chứng phải chụp trực tiếp trong app, kèm vị trí GPS và thời điểm chụp. Nhiệm vụ sang Submitted; Cán bộ phụ trách nhận thông báo (FR-34). Nộp thất bại vì mất mạng thì Minh chứng được giữ làm bản nháp để nộp lại (NFR-10).
  Nhãn: CXM-2, CXM-3; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: ảnh Minh chứng phải chụp trực tiếp (phường).

FR-24: Ghi Người đi cùng. Người nhận (app mobile) ghi được Người đi cùng khi nộp Minh chứng: chỉ chọn Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, đang không bị khóa, không phải chính Người nhận; có thể không chọn ai. Mỗi lần nộp, kể cả nộp lại sau khi bị trả lại, lưu danh sách Người đi cùng của lần đó; lịch sử giữ các lần trước. Người đi cùng không thấy Nhiệm vụ trong app và không thao tác trên Nhiệm vụ; họ chỉ nhận một loại thông báo, khi Nhiệm vụ chuyển On Hold (FR-33). Chi tiết Nhiệm vụ trên web và màn Nghiệm thu hiển thị Người đi cùng của lần nộp gần nhất. Thay Nhóm xử lý từ 24/12/2026 (quyết định 58); PRD đặt FR-24 ở §5.8.
  Nhãn: CXM-2; Tầng cắt giảm: Cắt-4 (khi cắt thì không ghi Người đi cùng); Giả định/chờ xác nhận: Người đi cùng chỉ chọn trong cùng Đơn vị (nhóm).

FR-30: Kiểm tra hiện trường và Nghiệm thu. Cán bộ phường (web, dùng được trên trình duyệt điện thoại) xem ảnh trước (từ các Phản ánh trong Nhóm) và ảnh sau (từ Minh chứng) cạnh nhau, ghi kết quả Kiểm tra hiện trường, rồi duyệt hoặc trả lại Nhiệm vụ ở Submitted; Admin không tham gia. Duyệt: Nhiệm vụ sang Approved; nếu mọi Nhiệm vụ khác của Nhóm đã Approved hoặc đóng và Nhóm không là Nhóm nguy hại thì mọi Phản ánh trong Nhóm sang Completed và mọi Người gửi nhận thông báo kèm ít nhất một ảnh sau xử lý (lấy từ Minh chứng của Đơn vị chủ trì); còn Nhiệm vụ đang mở thì Nhóm giữ In Progress. Trả lại: bắt buộc lý do; Nhiệm vụ sang Returned; Phản ánh giữ In Progress; Người nhận nhận thông báo kèm lý do. Kết quả Kiểm tra hiện trường (ghi chú, ảnh) lưu cùng quyết định Nghiệm thu, không bắt buộc ghi trước khi duyệt.
  Nhãn: CXM-2, CXM-3; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không bắt buộc ghi kết quả Kiểm tra hiện trường (phường); câu mở 32.

#### 5.9 Theo dõi và thông báo (nhóm nghiệp vụ 9)

FR-31: Người dân tra cứu tiến độ. Người dân (Mini App) xem danh sách phản ánh mình đã gửi, trạng thái hiện tại, các mốc thời gian đổi trạng thái, lý do từ chối (nếu có) và ảnh sau xử lý khi Completed. Người dân chỉ thấy phản ánh của chính mình, không thấy Phản ánh của Người gửi khác trong cùng Nhóm kể cả ảnh; không thấy tên Cán bộ phòng ban, Đơn vị xử lý hay nội dung Nhiệm vụ. Phản ánh Closed hiển thị "Ngoài thẩm quyền của phường", ghi chú của Cán bộ phường nếu có, và tổng đài 1022 của thành phố. Phản ánh thuộc Nhóm có Cờ nguy hại Đã xác nhận hiển thị nhãn "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng" và lời khuyên an toàn, kèm số 115 và 114.
  Nhãn: CXM-3; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: Người dân không thấy thông tin Nhiệm vụ (phường); không thấy Phản ánh của người khác trong cùng Nhóm (nhóm).

FR-32: Thông báo cho Người gửi. Hệ thống gửi thông báo cho Người gửi ở mỗi lần trạng thái phản ánh đổi, kể cả Người gửi của các Phản ánh đã gộp nhóm: Received, In Progress, Completed (kèm ảnh sau xử lý), Rejected (kèm lý do), Closed (kèm thông tin ở FR-31), và khi có Yêu cầu bổ sung. Nhiều Nhiệm vụ song song không sinh nhiều thông báo; mỗi Người gửi trong một Nhóm n phần tử nhận đúng một thông báo cho mỗi lần đổi trạng thái của Nhóm. Có thông báo khi Cờ nguy hại chuyển Đã xác nhận (kèm lời khuyên an toàn); Người gửi có Phản ánh được gộp vào Nhóm đang có Cờ Đã xác nhận nhận lời khuyên này lúc gộp; khi Cờ Đã xác nhận bị gỡ thì Người gửi đã được cảnh báo nhận thông báo đính chính; không báo khi Cờ ở Chờ xác nhận hoặc khi Cờ Chờ xác nhận bị gỡ. Ở v1 thông báo cho Người gửi là một mục trong danh sách thông báo của Mini App (FR-44), không đẩy tới điện thoại.
  Nhãn: CXM-3; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: câu mở 32 (có cần nội dung trả lời bằng chữ riêng không).

FR-33: Thông báo cho Cán bộ phòng ban. Hệ thống gửi thông báo cho Người nhận theo sự kiện của Nhiệm vụ, và cho Người đi cùng khi Nhiệm vụ chuyển On Hold: có Nhiệm vụ mới; có kết quả xét lý do từ chối; bị trả lại (kèm lý do); sắp quá hạn (FR-39); Hạn chót đổi (FR-22); Nhiệm vụ bị thu hồi (FR-43). Nhắc chưa đọc quá Hạn đọc (FR-63) chỉ gửi cho Người nhận. Có thông báo ưu tiên cao khi Nhiệm vụ chuyển On Hold (nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường; nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, thêm "Gọi ngay cho đơn vị đang dọn để dừng lại" kèm số điện thoại trong cấu hình) và khi Nhiệm vụ trở lại trạng thái trước sau khi Cờ bị gỡ (FR-53). Thông báo mở thẳng tới Nhiệm vụ liên quan trong app mobile. Riêng thông báo On Hold gửi Người đi cùng chứa đủ nội dung ngay trong thông báo, và không mở chi tiết Nhiệm vụ (FR-24).
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: thêm hai sự kiện (đổi Hạn chót, thu hồi) ngoài quyết định 11 (nhóm).

FR-34: Thông báo cho Cán bộ phường. Hệ thống thông báo cho Cán bộ phụ trách khi Admin chuyển một Nhóm cho mình, khi Minh chứng được nộp, khi Nhiệm vụ bị từ chối, khi Nhiệm vụ quá hạn, khi Người gửi trả lời Yêu cầu bổ sung, và khi Nhiệm vụ phối hợp ngoài hệ thống (FR-59) quá Hạn chót mà chưa ghi kết quả. Thông báo hiển thị trong web kèm số chưa đọc; không email, không SMS trong v1. Thông báo về Nhiệm vụ bị từ chối và Nhiệm vụ quá hạn hiển thị cho đến khi được xử lý. Admin không có thông báo theo sự kiện: Admin thấy số Nhóm ở Submitted trong Hàng chờ (quyết định 53 ngày 23/12/2026) và Cảnh báo đỏ; Cảnh báo đỏ hiện cho mọi Admin đang hoạt động và Cán bộ phụ trách của Nhóm đó (FR-51).
  Nhãn: CXM-4; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: cán bộ phường chỉ nhận thông báo trong web; Admin không nhận thông báo riêng (phường); thông báo cần xử lý không tự ẩn (nhóm); câu mở 26.

FR-44: Danh sách thông báo trong app. Người dân (Mini App) và Cán bộ phòng ban (app mobile) xem lại mọi thông báo đã nhận, đánh dấu đã đọc, và mở phản ánh hoặc nhiệm vụ liên quan. Mọi thông báo ở FR-32 và FR-33 có trong danh sách, kể cả khi thông báo đẩy không đến được (NFR-6). Danh sách hiển thị số chưa đọc.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-45: Người dân đánh giá kết quả xử lý. Người gửi (Mini App) đánh giá kết quả xử lý phản ánh của mình từ 1 đến 5 sao (số nguyên) khi phản ánh ở Completed; có thể không đánh giá. Mỗi Người gửi đánh giá một lần cho mỗi phản ánh của mình, không sửa, kể cả Người gửi các Phản ánh đã gộp nhóm. Cán bộ phường xem được điểm ở chi tiết Nhóm phản ánh và điểm trung bình ở thống kê (FR-37). Điểm thấp không mở lại phản ánh; phản ánh vẫn ở Completed.
  Nhãn: không; Tầng cắt giảm: Cắt-5; Giả định/chờ xác nhận: mỗi Người gửi đánh giá một lần, không sửa; điểm hiển thị cho Cán bộ phường ở chi tiết Nhóm và FR-37 (nhóm).

FR-35: Lịch sử phản ánh và nhiệm vụ. Hệ thống ghi, kèm người thao tác và thời điểm, mọi thay đổi: trạng thái phản ánh, trạng thái nhiệm vụ, Mức cuối, Hạn chót, quyền phụ trách, Đề xuất gom, tách hoặc gộp nhóm, Gợi ý phân luồng và quyết định của Cán bộ phường, đóng Nhóm ngoài thẩm quyền, trạng thái Cờ nguy hại kèm nguồn, Kết thúc xử lý nguy hại, các mốc theo dõi ở FR-62. Admin, Cán bộ phụ trách và Lãnh đạo xem được lịch sử đầy đủ của Nhóm phản ánh. Lịch sử không sửa hay xóa được qua giao diện, kể cả bởi Admin. Dữ liệu phải đủ để tính thời gian từ gửi đến Completed và các số liệu ở FR-38.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-61: Lãnh đạo xem toàn bộ, chỉ xem. Lãnh đạo (web) xem mọi Nhóm phản ánh ở mọi trạng thái, mọi Nhiệm vụ của phường, lịch sử (FR-35), các mốc theo dõi Người nhận (FR-62), bản đồ điểm nóng, dashboard, thống kê; thấy cùng nội dung như Admin ở các màn hình xem (Hàng chờ, chi tiết Nhóm và Phản ánh, danh sách Nhiệm vụ, danh sách Nhóm nguy hại), không giới hạn theo Lĩnh vực hay Đơn vị xử lý. Lãnh đạo không có thao tác nào làm đổi dữ liệu nghiệp vụ, danh mục hay cấu hình (không tiếp nhận, từ chối, gom, tách, đặt Mức cuối, giao, thu hồi, Nghiệm thu, đóng Nhóm, xác nhận hay gỡ Cờ); quy tắc kiểm ở server (NFR-4), không chỉ ẩn nút; chỉ đổi được mật khẩu và hồ sơ của chính mình. Lãnh đạo không mở lại được dữ liệu đang ẩn của phản ánh Rejected và ảnh bị loại (FR-41); không nhận thông báo và không thấy dải Cảnh báo đỏ trong v1. Tài khoản Lãnh đạo do Admin tạo (FR-3); nội dung đồng ý ở FR-8 nêu Lãnh đạo UBND phường trong danh sách người được xem.
  Nhãn: CXM-4; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: mọi Lãnh đạo xem mọi Lĩnh vực; Lãnh đạo không nhận thông báo trong v1 (phường; câu mở 33).

FR-62: Theo dõi Người nhận: đã đọc, đã xử lý, đã trả lời công dân. Hệ thống ghi Mốc đã đọc và Mốc đã xử lý cho mỗi Nhiệm vụ của Đơn vị xử lý ở chế độ trong hệ thống, ghi Mốc đã trả lời công dân cho mỗi Nhóm phản ánh; Admin và Lãnh đạo xem mọi Nhiệm vụ, Cán bộ phường xem trong phạm vi FR-22, Cán bộ phòng ban không xem được mốc của người khác. Mốc đã đọc: lần đầu Người nhận mở chi tiết Nhiệm vụ trong app mobile; nếu chấp nhận, từ chối hoặc báo chất thải nguy hại khi chưa có mốc thì ghi tại thời điểm đó; thông báo đẩy tới máy hoặc đánh dấu đã đọc ở danh sách thông báo không tính. Mốc đã xử lý: thời điểm nộp Minh chứng gần nhất, chỉ hiển thị khi Nhiệm vụ ở Submitted hoặc Approved; trạng thái khác (kể cả Returned, On Hold, Cancelled) hiển thị "chưa xử lý". Mốc đã trả lời công dân: ghi trên Nhóm khi Nhóm sang Completed hoặc Closed và thông báo kết quả đã gửi cho mọi Người gửi; hiển thị ở chi tiết Nhóm và trên dòng Nhiệm vụ của Đơn vị chủ trì; không có nội dung trả lời bằng chữ do cán bộ soạn, không có hạn trả lời công dân riêng. Danh sách Nhiệm vụ lọc được theo "chưa đọc", "chưa xử lý", Đơn vị xử lý, Người nhận; các mốc hiển thị kèm thời điểm, kể cả Mốc đã báo Công ty môi trường (FR-64); Nhiệm vụ phối hợp ngoài hệ thống hiển thị thời điểm "đã báo" và "đã ghi kết quả" ở cùng vị trí; các mốc ghi vào lịch sử và không sửa được qua giao diện.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: "người phụ trách" là Người nhận; "đã xử lý" là đã nộp Minh chứng; "đã trả lời công dân" là thông báo kết quả đã gửi, không có hạn riêng (cả ba chờ phường; câu mở 32, 33).

FR-64: Ghi Mốc đã báo Công ty môi trường. Người nhận (app mobile) gọi Công ty môi trường từ app và ghi Mốc đã báo Công ty môi trường; Admin, Cán bộ phường và Lãnh đạo (web) xem mốc để theo dõi tiến độ. Chỉ áp dụng cho Nhiệm vụ có Người nhận, thuộc Nhóm của Lĩnh vực thí điểm. Khi Nhiệm vụ ở Accepted hoặc Returned, chi tiết Nhiệm vụ có nút "Gọi Công ty môi trường" mở màn hình quay số của máy, điền sẵn số trong cấu hình; cấu hình chưa có số thì không hiện nút. Bấm gọi chưa ghi mốc; khi Người nhận quay lại app, app hỏi "Đã báo được chưa?": "Đã báo" mở form ghi mốc với kênh "gọi điện" điền sẵn, "Chưa" không ghi gì. Người nhận cũng ghi được mốc không qua nút gọi, giống "đã báo" ở FR-59: kênh (gọi điện, trực tiếp, văn bản), ghi chú không bắt buộc, thời điểm là giờ hệ thống lúc lưu. Báo lại thì ghi thêm một lần; mốc hiện lần gần nhất, các lần trước có trong lịch sử (FR-35); không sửa, không xóa qua giao diện. Mốc không bắt buộc: chưa có mốc vẫn nộp Minh chứng được (FR-29); hệ thống không nhắc; mốc không vào dashboard, thống kê hay số liệu đo SM (FR-37, FR-38). Mốc hiện cạnh Mốc đã đọc và Mốc đã xử lý, cùng chỗ và cùng phạm vi xem như FR-62; chưa có mốc thì hiện "—". Quyết định 59, 24/12/2026.
  Nhãn: CXM-2; Tầng cắt giảm: Cắt-4 (khi cắt thì không có nút gọi và mốc; cảnh báo On Hold vẫn giữ câu "Gọi ngay cho đơn vị đang dọn để dừng lại"); Giả định/chờ xác nhận: chỉ việc dọn rác cần báo Công ty môi trường (phường); chỉ ghi mốc ở Accepted hoặc Returned (nhóm).

#### 5.10 Bản đồ điểm nóng, dashboard và thống kê (nhóm nghiệp vụ 10)

Hai phạm vi dữ liệu: toàn phường cho Admin và Lãnh đạo; phần mình phụ trách cho Cán bộ phường.

FR-36: Bản đồ điểm nóng. Admin, Cán bộ phường và Lãnh đạo (web) xem bản đồ mật độ phản ánh trong phường, lọc theo Lĩnh vực, Loại phản ánh, trạng thái phản ánh và khoảng thời gian. Admin và Lãnh đạo thấy toàn phường; Cán bộ phường chỉ thấy phản ánh thuộc các Nhóm mình phụ trách (FR-18). Phản ánh Rejected đã bị xóa dữ liệu chi tiết hiển thị theo Khu vực, không theo tọa độ chính xác. Nhấn vào một điểm mở được Nhóm phản ánh tương ứng.
  Nhãn: CXM-1; Tầng cắt giảm: Cắt-1; Giả định/chờ xác nhận: câu mở 1, 35.

FR-37: Dashboard và thống kê. Admin, Cán bộ phường và Lãnh đạo (web) xem số liệu theo Loại phản ánh, trạng thái phản ánh, Mức ưu tiên, Khu vực, thời gian xử lý, Nhiệm vụ quá hạn và phản ánh bị từ chối, trong khoảng thời gian chọn được. Admin và Lãnh đạo thấy toàn phường; Cán bộ phường chỉ thấy số liệu của Nhóm mình phụ trách (không gồm phản ánh bị từ chối và Nhóm chưa được chuyển). Thời gian xử lý tính từ lúc Nhóm sang Received đến Completed; Nhóm Closed không tính vào thời gian xử lý; mọi con số tính lại được từ lịch sử (FR-35); số liệu phản ánh bị từ chối vẫn đúng sau khi dữ liệu chi tiết bị xóa (FR-41). Có thêm: điểm đánh giá trung bình của Người gửi theo Loại phản ánh và Khu vực; số Nhóm Closed theo Loại phản ánh; số Nhiệm vụ, thời gian xử lý, tỷ lệ đúng hạn theo Đơn vị xử lý; trung vị thời gian từ lúc giao đến Mốc đã đọc và đến Mốc đã xử lý, số Nhiệm vụ đã bị nhắc quá hạn đọc theo Đơn vị xử lý; số Cờ nguy hại theo nguồn và kết quả (xác nhận, gỡ), thời gian từ Cờ đến xác nhận và đến Kết thúc xử lý nguy hại.
  Nhãn: CXM-1; Tầng cắt giảm: Cắt-3 (giữ FR-38); Giả định/chờ xác nhận: định nghĩa thời gian xử lý (nhóm); câu mở 1.

FR-38: Số liệu đo tiêu chí thành công. Hệ thống ghi và xuất số liệu cho SM-1 đến SM-4 và xuất lịch sử (FR-35) để tính SM-R4. Phải ghi: thời điểm Admin mở và đóng chi tiết từng Phản ánh trong Nhóm trước khi tiếp nhận hoặc từ chối (SM-1); Đề xuất gom của AI và Nhóm cuối cùng sau khi Admin xác nhận, bác, tách, gộp (SM-2); thời điểm của lần nộp Minh chứng được duyệt (SM-3); lần đầu Người gửi mở phản ánh sau khi phản ánh sang Completed hoặc Closed (SM-4); Gợi ý phân luồng và danh sách Đơn vị cuối cùng Cán bộ phường giao (SM-R6); nhãn "nguy hại", "y tế" của AI và quyết định xác nhận hoặc gỡ Cờ (SM-C5, SM-R5). Số liệu xuất ra CSV; chỉ Admin xuất được.
  Nhãn: không; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: xuất CSV; chỉ Admin xuất CSV (nhóm).

#### 5.11 Tác vụ tự động theo thời gian (nhóm nghiệp vụ 11)

FR-39: Nhắc sắp quá hạn. System Timer nhắc Người nhận khi một Nhiệm vụ ở Assigned, Accepted hoặc Returned còn 24 giờ đến Hạn chót (mốc mặc định 24 giờ, đặt trong cấu hình). Nhiệm vụ có Hạn chót cách lúc giao dưới 24 giờ được nhắc ngay khi giao. Mỗi Nhiệm vụ chỉ nhận một lần nhắc cho mỗi Hạn chót. Nhiệm vụ ở Submitted, Declined, Approved, Cancelled, On Hold không được nhắc.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: mốc nhắc 24 giờ (phường); Hạn chót gần thì nhắc ngay (nhóm).

FR-40: Báo quá hạn. System Timer đánh dấu Nhiệm vụ quá hạn và báo cho Cán bộ phụ trách; thông báo quá hạn gửi một lần cho mỗi Hạn chót. Nhãn quá hạn hiển thị trong danh sách của Cán bộ phường (FR-22) và của Cán bộ phòng ban (FR-42). Nhiệm vụ ở Submitted đang chờ Nghiệm thu không bị đánh dấu quá hạn; nếu bị Returned sau Hạn chót thì quá hạn ngay. Nhiệm vụ ở On Hold không bị đánh dấu quá hạn; khi trở lại sau khi Cờ bị gỡ, Nhiệm vụ không thể có Hạn chót ở quá khứ (FR-52).
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: không.

FR-63: Nhắc Nhiệm vụ chưa đọc. System Timer nhắc Người nhận khi một Nhiệm vụ ở Assigned chưa có Mốc đã đọc sau Hạn đọc kể từ lúc giao; Hạn đọc mặc định 4 giờ, tính theo đồng hồ (không theo lịch ngày làm việc), đặt trong cấu hình. Mỗi Nhiệm vụ chỉ nhận một lần nhắc chưa đọc; nhắc gửi qua thông báo đẩy và có trong danh sách thông báo (FR-33, FR-44). Sau lần nhắc, Nhiệm vụ mang nhãn "quá hạn đọc" trong danh sách của Cán bộ phường và Lãnh đạo; nhãn mất khi có Mốc đã đọc hoặc Nhiệm vụ rời Assigned; Cán bộ phụ trách không nhận thông báo riêng. Chỉ Nhiệm vụ ở Assigned của Đơn vị trong hệ thống được nhắc; Nhiệm vụ phối hợp ngoài hệ thống không được nhắc; Nhiệm vụ trở lại Assigned từ On Hold thì Hạn đọc tính lại từ lúc trở lại, đã nhắc trước khi tạm dừng thì không nhắc lần hai.
  Nhãn: CXM-2; Tầng cắt giảm: Lõi; Giả định/chờ xác nhận: Hạn đọc 4 giờ theo đồng hồ; quá hạn đọc chỉ hiện nhãn (phường; câu mở 33).

FR-41: Ẩn và xóa dữ liệu hết hạn. Phản ánh Rejected và ảnh bị Admin loại (FR-15) bị ẩn ngay khỏi mọi màn hình (Hàng chờ, bản đồ, thống kê, app của Người dân); sau 90 ngày, System Timer xóa ảnh, mô tả, tọa độ chính xác và vị trí nhập tay của chúng. Trong 90 ngày đó Admin mở lại được dữ liệu đang ẩn khi cần trả lời khiếu nại, mỗi lần mở ghi lịch sử (FR-35). Sau khi xóa, Phản ánh Rejected vẫn giữ Loại phản ánh, lý do từ chối, thời điểm và Khu vực; Người gửi vẫn xem được lý do. Ảnh bị gắn cờ mà Admin chưa quyết định thì không bị ẩn hay xóa; dữ liệu đã xóa không khôi phục được và không xuất hiện trong bản sao lưu tạo sau thời điểm xóa. Phản ánh Rejected và ảnh bị loại không được dùng làm dữ liệu huấn luyện hay đánh giá, kể cả trong 90 ngày ẩn.
  Nhãn: không; Tầng cắt giảm: Lõi (phần xóa ảnh bị loại bị bỏ nếu cắt bước 2); Giả định/chờ xác nhận: chỉ Admin mở lại dữ liệu đang ẩn (phường); ảnh gắn cờ chưa quyết định không bị ẩn hay xóa (nhóm); cách xử lý bản sao lưu cũ (kiến trúc); căn cứ 90 ngày theo Luật Khiếu nại 2011 chờ GVHD hoặc phường (câu mở 22).

#### 5.12 Phân luồng, ngoài thẩm quyền và chất thải nguy hại (nhóm nghiệp vụ 12)

**A. Phân luồng**

FR-57: Bảng quy tắc phân luồng. Admin (web) quản lý bảng quy tắc phân luồng: Đơn vị chủ trì mặc định cho mỗi Lĩnh vực (đúng một; mặc định khi cài đặt là Phòng Kinh tế, Hạ tầng và Đô thị cho cả 5 Lĩnh vực) và các quy tắc thêm Đơn vị phối hợp. Mỗi quy tắc phối hợp gồm điều kiện và một Đơn vị phối hợp; điều kiện ghép bằng "và" từ Loại phản ánh, từ khóa trong mô tả (so sau khi bỏ dấu, viết thường), khung giờ gửi, Cờ nguy hại; quy tắc không có điều kiện nghĩa là "luôn luôn" cho Lĩnh vực đó; Nhãn ảnh không là điều kiện. Dữ liệu mặc định là bảng ở §3 của `de-xuat-phan-luong-2026-10-29.md`; khung giờ đêm mặc định 22:00 đến 06:00. Sửa bảng chỉ áp cho Nhóm tiếp nhận sau lúc sửa, Gợi ý phân luồng đã tạo không đổi; mỗi lần sửa ghi lịch sử. Không dùng model học máy cho phân luồng.
  Nhãn: CXM-2; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: bảng quy tắc và khung giờ đêm mặc định chờ phường xác nhận (câu mở 24).

FR-58: Gợi ý phân luồng và xác nhận. Hệ thống tạo Gợi ý phân luồng cho mỗi Nhóm phản ánh: một Đơn vị chủ trì và không hoặc nhiều Đơn vị phối hợp, mỗi đơn vị kèm lý do đọc được (ví dụ "từ khóa: karaoke", "gửi lúc 23:10", "Cờ nguy hại"); Nhóm không khớp quy tắc phối hợp nào chỉ có Đơn vị chủ trì. Gợi ý tạo lúc Phản ánh vào Hàng chờ, tính lại khi có kết quả AI Module, khi Nhóm gộp thêm Phản ánh, hoặc khi Admin hay Cán bộ phụ trách sửa Loại phản ánh; tính trên hợp các Phản ánh của Nhóm. Cán bộ phường (web) bỏ hoặc thêm đơn vị, đổi Đơn vị chủ trì, rồi bấm giao; hệ thống mở bước giao Nhiệm vụ (FR-23, FR-59) cho từng đơn vị đã chọn. Nhãn ảnh (FR-60) chỉ gợi ý sửa Loại phản ánh, không tự đổi. Gợi ý và danh sách đơn vị cuối cùng lưu riêng để đo SM-R6; AI Module lỗi thì vẫn có Gợi ý từ Loại phản ánh, từ khóa và giờ gửi.
  Nhãn: CXM-2; Tầng cắt giảm: PL-AT (phần gợi ý sửa Loại phản ánh theo Nhãn ảnh: Cắt-8; bảng quy tắc không bị ảnh hưởng); Giả định/chờ xác nhận: nhãn ảnh chỉ gợi ý sửa loại (nhóm).

FR-59: Nhiệm vụ phối hợp ngoài hệ thống. Cán bộ phường (web) giao Nhiệm vụ cho Đơn vị xử lý ở chế độ phối hợp ngoài hệ thống (mặc định Công an phường) và tự ghi việc đã báo và kết quả; Nhiệm vụ không có Người nhận, không gửi thông báo cho ai ngoài Cán bộ phụ trách, Hạn chót điền sẵn như FR-23. Ghi "đã báo" kèm thời điểm, kênh (gọi điện, trực tiếp, văn bản) và ghi chú: Nhiệm vụ sang Accepted, Nhóm ở Received sang In Progress. Ghi kết quả đơn vị báo lại kèm ghi chú, ảnh nếu có: Nhiệm vụ sang Approved; hoặc thu hồi theo FR-43. Không có Minh chứng bắt buộc, không Nghiệm thu, không On Hold; quá Hạn chót mà chưa có kết quả thì Cán bộ phụ trách được báo (FR-34). Nhiệm vụ phối hợp ngoài hệ thống không là Đơn vị chủ trì được.
  Nhãn: CXM-2; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: đơn vị ngoài hệ thống không chủ trì (nhóm); câu mở 24.

**B. Ngoài thẩm quyền**

FR-56: Đóng Nhóm ngoài thẩm quyền. Admin (web) đóng một Nhóm phản ánh ở Submitted, và Cán bộ phụ trách (web) đóng Nhóm ở Received hoặc In Progress, với lý do "Ngoài thẩm quyền", kèm ghi chú tùy chọn (chữ tự do). Nhóm sang Closed; mọi Người gửi nhận thông báo kèm ghi chú (FR-31, FR-32). Không đóng được khi Nhóm có Nhiệm vụ đang mở (phải thu hồi theo FR-43 hoặc xét xong lý do từ chối theo FR-28 trước) và không đóng được Nhóm nguy hại. Closed là trạng thái kết thúc: không mở lại, không gom Phản ánh mới vào; WRMS không có danh bạ cơ quan, không lưu số văn bản, không theo dõi kết quả ở cấp trên.
  Nhãn: CXM-2, CXM-3; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: Closed không mở lại được; Admin đóng khi Nhóm ở Submitted, Cán bộ phụ trách đóng sau khi chuyển (phường); câu mở 23.

**C. Chất thải nguy hại**

FR-51: Cờ nguy hại và Cảnh báo đỏ. Hệ thống gắn Cờ nguy hại cho một Nhóm phản ánh từ bốn nguồn: (1) AI Module (FR-50); (2) Người nhận bấm "Báo chất thải nguy hại" trên app mobile, kèm ít nhất một ảnh chụp trực tiếp trong app và ghi chú; (3) Admin gắn tay trên Nhóm ở Submitted hoặc Cán bộ phụ trách gắn tay trên Nhóm ở Received hoặc In Progress, kèm lý do (hệ thống tạo Cờ Chờ xác nhận rồi xác nhận ngay trong cùng thao tác, nên Nhiệm vụ đang mở đi qua On Hold rồi sang Cancelled); (4) gộp một Nhóm có Cờ Chờ xác nhận vào Nhóm khác. Gắn Cờ Chờ xác nhận chuyển mọi Nhiệm vụ đang mở của Nhóm ở Assigned, Accepted, Submitted hoặc Returned sang On Hold (FR-53). Cảnh báo đỏ là dải đỏ cố định trên mọi trang web của mọi tài khoản Admin không bị khóa và của Cán bộ phụ trách Nhóm đó, ghi nguồn, Loại phản ánh, địa chỉ, thời gian từ lúc gắn Cờ, nhãn và ảnh có nhãn (nếu nguồn là AI), Đề xuất gom chờ duyệt và Nhiệm vụ đang mở của Nhóm đích (nếu có), và nút mở Nhóm; dải hiện theo trạng thái Cờ (người đăng nhập sau vẫn thấy), không tắt bằng "đã đọc", chỉ tắt khi Cờ được xác nhận hoặc gỡ. Nếu trình duyệt đã cho phép, web phát thông báo trình duyệt và âm báo khi có Cảnh báo đỏ mới; không SMS, email hay Zalo trong v1. Mỗi Nhóm có tối đa một Cờ: nguồn mới đến khi Cờ đang Chờ xác nhận hoặc Đã xác nhận chỉ được ghi thêm vào Cờ hiện có; nguồn mới đến khi Cờ ở Đã gỡ hoặc Đã xử lý đưa Cờ về Chờ xác nhận.
  Nhãn: không; Tầng cắt giảm: PL-AT (phần thông báo trình duyệt và âm báo: Cắt-8); Giả định/chờ xác nhận: Cảnh báo đỏ chỉ trên web trong v1 (phường; câu mở 26, 33).

FR-52: Xác nhận hoặc gỡ Cờ nguy hại. Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách (với Nhóm đã chuyển) xác nhận hoặc gỡ một Cờ Chờ xác nhận trên web; Cán bộ phụ trách gỡ được Cờ Đã xác nhận. Khi Nhóm còn Đề xuất gom chờ duyệt, nút xác nhận và nút gỡ bị khóa cho đến khi Admin xác nhận hoặc bác Đề xuất gom (FR-14); Admin xác nhận trên Nhóm ở Submitted thì phải chọn Cán bộ phụ trách trong cùng thao tác, Nhóm được tiếp nhận trước (FR-16). Xác nhận: Cờ sang Đã xác nhận; mọi Nhiệm vụ On Hold của Nhóm chuyển Cancelled (FR-43); Nhóm ở Received sang In Progress; mọi Người gửi được báo (FR-32); Nhiệm vụ phối hợp ngoài hệ thống giữ nguyên. Gỡ Cờ Chờ xác nhận: bắt buộc lý do; nếu trong nguồn có Cán bộ phòng ban thì bắt buộc thêm ít nhất một ảnh mới chụp tại hiện trường, có thời điểm và vị trí; nếu nguồn chỉ là AI Module hoặc gộp nhóm thì gỡ được tại bàn, chọn ảnh có sẵn của Phản ánh làm bằng chứng; Cờ sang Đã gỡ, Nhiệm vụ On Hold trở lại trạng thái trước khi tạm dừng, nếu Hạn chót đã qua thì Cán bộ phường phải đặt Hạn chót mới trong cùng thao tác (không phụ thuộc FR-22), Người nhận được báo (FR-33). Gỡ Cờ Đã xác nhận: bắt buộc lý do và ảnh mới chụp tại hiện trường; Nhóm quay về luồng thường; Người gửi đã được cảnh báo nhận thông báo đính chính. Mọi lần xác nhận và gỡ ghi lịch sử; nhãn của AI và quyết định của người xác nhận hoặc gỡ lưu riêng (FR-38).
  Nhãn: không; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: gỡ Cờ chỉ từ AI không cần ra hiện trường; Admin xử lý Cờ khi Nhóm ở Submitted, Cán bộ phụ trách sau khi chuyển (phường).

FR-53: Khóa giao việc nội bộ cho Nhóm nguy hại. Hệ thống chặn giao và giao lại Nhiệm vụ cho Nhóm có Cờ Chờ xác nhận hoặc Đã xác nhận (FR-23, FR-25); khóa kiểm ở server, không chỉ ẩn nút; nút giao hiển thị lý do "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn". Nhiệm vụ On Hold: Người nhận không chấp nhận, từ chối hay nộp Minh chứng được; Cán bộ phường không duyệt hay trả lại được; Hạn chót ngừng tính, không nhắc, không quá hạn (FR-39, FR-40). Nhóm nguy hại có Nhiệm vụ ở Declined chưa xét: Cán bộ phường chỉ chấp nhận được lý do (FR-28). Khóa chỉ mở khi Cờ sang Đã gỡ hoặc Đã xử lý; không vai trò nào, kể cả Admin và Cán bộ phường, vượt được khóa mà không đổi trạng thái Cờ.
  Nhãn: không; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: thêm trạng thái On Hold (nhóm tự chốt).

FR-55: Kết thúc xử lý nguy hại. Cán bộ phường (web, dùng được trên trình duyệt điện thoại) ghi Kết thúc xử lý nguy hại cho Nhóm có Cờ Đã xác nhận, sau khi phần chất thải nguy hại đã được thu gom theo quy trình của phường (ngoài hệ thống). Bắt buộc ít nhất một ảnh hiện trường chụp trực tiếp, có thời điểm và vị trí, và một kết luận "hiện trường sạch" hoặc "còn chất thải thông thường"; ghi chú tùy chọn. "Hiện trường sạch": Cờ sang Đã xử lý; nếu Nhóm không còn Nhiệm vụ đang mở thì Nhóm sang Completed và mọi Người gửi nhận thông báo kèm ảnh (FR-32). "Còn chất thải thông thường": Cờ sang Đã xử lý; Nhóm giữ In Progress; khóa giao việc mở (FR-53); Cán bộ phường giao Nhiệm vụ dọn phần còn lại theo luồng thường, ảnh kết thúc được dùng làm ảnh trước khi Nghiệm thu Nhiệm vụ đó (FR-30). WRMS không ghi biên bản, chứng từ chất thải nguy hại hay tên đơn vị thu gom ở trường riêng.
  Nhãn: không; Tầng cắt giảm: PL-AT; Giả định/chờ xác nhận: câu mở 25 (phường phối hợp đơn vị nào, ai khoanh vùng hiện trường).

### NonFunctional Requirements

- NFR-1 Phản hồi khi gửi. Sau khi tải ảnh xong, app xác nhận đã nhận phản ánh trong 5 giây ở 95% lần gửi, không chờ AI Module. (Giả định nhóm tự chốt.)
- NFR-2 Thời gian phân tích. AI Module trả kết quả cho 95% Phản ánh trong 2 phút khi đang hoạt động; quá 10 phút thì Phản ánh mang nhãn "chưa phân tích" (FR-12). (Giả định nhóm tự chốt.)
- NFR-3 Quy mô. Thiết kế cho khoảng 100 phản ánh mỗi tháng; chạy ổn với đỉnh 50 phản ánh mỗi ngày và 20 tài khoản cán bộ dùng đồng thời. Nhãn CXM-1, CXM-4. (Giả định nhóm tự chốt.)
- NFR-4 Phân quyền. Mỗi API và màn hình kiểm tra vai trò. Admin đọc mọi Nhóm, Nhiệm vụ, bản đồ điểm nóng, dashboard, thống kê toàn phường; ngoài quản trị chỉ ghi được các thao tác duyệt ở §5.4 và các thao tác trên Nhóm ở Submitted (FR-51, FR-52, FR-56); không đặt Mức cuối, không giao Nhiệm vụ, không Nghiệm thu. Cán bộ phường chỉ đọc và ghi trên Nhóm mình là Cán bộ phụ trách (kể cả bản đồ, dashboard, thống kê), không thấy Hàng chờ. Người dân chỉ đọc phản ánh của mình. Cán bộ phòng ban chỉ đọc Nhóm phản ánh của Nhiệm vụ mình là Người nhận, kèm danh sách Đơn vị khác đang xử lý cùng Nhóm, không đọc nội dung Nhiệm vụ của đơn vị khác, không xem Hàng chờ chung. Lãnh đạo đọc mọi thứ Admin đọc được ở các màn hình nghiệp vụ, trừ dữ liệu đang ẩn theo FR-41; các API ghi dữ liệu nghiệp vụ, danh mục, cấu hình từ chối tài khoản Lãnh đạo; Lãnh đạo chỉ đổi mật khẩu và hồ sơ của mình. Nhãn CXM-4.
- NFR-5 Bảo mật. Mọi kết nối dùng HTTPS; mật khẩu lưu dạng băm; ảnh chỉ tải được qua đường dẫn có kiểm tra quyền, không có đường dẫn công khai. Phiên web hết sau 8 giờ không hoạt động; tài khoản bị khóa đăng nhập 15 phút sau 5 lần nhập sai liên tiếp.
- NFR-6 Thông báo dự phòng. Thông báo đẩy không đến được thì vẫn có trong danh sách thông báo trong app (FR-44) hoặc trên web (FR-34).
- NFR-7 Ngôn ngữ và nền tảng. Giao diện tiếng Việt; ba giao diện: Zalo Mini App (Người dân), app mobile cho cán bộ (Cán bộ phòng ban), web (Cán bộ phường, Lãnh đạo, Admin). Mini App và app mobile theo cỡ chữ hệ thống; web chạy trên Chrome và Edge bản mới, màn hình rộng từ 1366 px. App mobile làm Android trước, cài bằng APK; iOS chỉ làm nếu còn thời gian. Các màn hình Cán bộ phường chụp ảnh tại hiện trường (FR-20, FR-30, FR-52, FR-55) dùng được trên trình duyệt điện thoại qua `<input type="file" accept="image/*" capture>`; Cán bộ phường không đăng nhập app mobile; trên web "chụp trực tiếp" là ảnh lấy qua `capture`, thời điểm là lúc tải lên, vị trí từ Geolocation của trình duyệt.
- NFR-8 AI chạy nội bộ. Không gửi ảnh, vị trí hay mô tả ra AI API bên ngoài. Map Service chỉ nhận tọa độ và vị trí Người dân tự nhập; Notification Service chỉ nhận nội dung thông báo cần cho chức năng của nó.
- NFR-9 Ghi log. Lỗi và thời gian xử lý của AI Module được ghi lại, đủ để tính NFR-2 và hỗ trợ đánh giá ở §6.
- NFR-10 Mạng yếu. App nén mỗi ảnh về tối đa 2 MB trước khi tải. Gửi phản ánh hoặc nộp Minh chứng thất bại thì giữ bản nháp trên điện thoại và cho thử lại; bản nháp phản ánh giữ tối đa 24 giờ.
- NFR-11 Sao lưu. Dữ liệu sao lưu hằng ngày, giữ 14 ngày; nhóm chạy thử khôi phục một lần trước thí điểm.

### Additional Requirements

Các yêu cầu dưới đây lấy từ tài liệu kiến trúc và file chốt. Chúng không phải tính năng, nhưng quyết định thứ tự làm và tiêu chí chấp nhận của story.

**Khung khởi đầu**

- Kiến trúc không chỉ định starter template và không ghi lệnh khởi tạo. Nhóm tự dựng khung cho `apps/api`, `apps/web`, `apps/mini-app`, `apps/mobile`, `services/ai` theo cây thư mục ở phần Structural Seed và theo Stack đã ghim phiên bản (Java 25, Spring Boot 4.1, PostgreSQL 18, Flyway 12; React 19.3 và Vite 8 cho web; React 18.2 và Vite 5.4 cho Mini App; Flutter 3.50; Python 3.14 và FastAPI 0.162).
- Điều kiện xong của sprint đầu (R1): khung `apps/api` chạy được bảy việc. (1) Một test có khóa dòng. (2) Một chỉ mục duy nhất một phần tạo bằng Flyway. (3) Một GET cố ghi DB và bị từ chối. (4) Test kiến trúc bằng ArchUnit. (5) Sinh `contracts/openapi.json` rồi sinh `packages/api-client`, kèm một test so tên trường của JSON thật với `openapi.json`. (6) Mã hóa lại một ảnh bị xoay và kiểm metadata đã mất. (7) Gửi thử một thông báo FCM.
- Điểm kiểm S0 phải làm trước mọi việc khác: `getAccessToken` trên bản Development của Mini App, rồi backend gọi `/v2.0/me` và nhận `id`. Không có phương án dự phòng còn thỏa FR-1.

**Phần nền mà mọi epic phụ thuộc**

- `core/lifecycle` là nơi duy nhất ghi `report`, `report_group`, `task`, `merge_proposal`, `hazard_flag`, `hazard_source` (AD-7). Khung gồm bảng chuyển trạng thái trong một file, `lockGroups`, `settleGroup`, `assertGroupState`. Tám nhóm nghiệp vụ (2, 4, 5, 6, 7, 8, 11, 12) viết lệnh vào đây; khung và danh sách tên lệnh phải có trong sprint đầu (R5). Chủ từng epic viết lệnh của epic mình và gửi pull request cho người sở hữu `core/lifecycle` duyệt.
- Các gói `core` khác phải có khung trước khi viết tính năng: `core/db` (GET chạy trong giao dịch chỉ-đọc), `core/auth` (phiên phía server, token mờ, AD-5), guard toàn cục theo tiền tố (AD-2, AD-3, AD-4), `core/scope` (phạm vi dòng theo vai trò), `core/history` (lịch sử chỉ-thêm, AD-9), `core/notification` (AD-10), `core/storage` (ảnh và URL có chữ ký, AD-14), `core/settings` (AD-16), `core/idempotency` (AD-19), `core/calendar` (ngày làm việc), `core/error` (thân lỗi `ApiError`), `core/routing` (hàm phân luồng thuần, AD-18; ở Epic 0 chỉ là gói trống, hàm viết ở Story 12.1).
- Khung `jobs/` (AD-13): tác vụ quét trạng thái DB, dùng `pg_try_advisory_xact_lock`, ghi `job_run`. Tám tác vụ: nhắc Nhiệm vụ chưa đọc; nhắc sắp quá hạn; báo quá hạn; báo Nhiệm vụ phối hợp ngoài hệ thống quá hạn; gửi AI; đẩy thông báo; dọn ảnh tải lên chưa gắn; xóa dữ liệu hết hạn.
- Hợp đồng API (AD-1): DTO, enum, mã lỗi khai một lần ở backend; `contracts/openapi.json` sinh bằng test và được commit; `packages/api-client` sinh bằng orval cho web và Mini App; client Dart của app mobile sinh từ cùng file. Không client nào tự khai kiểu.
- Hợp đồng với AI Module (AD-1, AD-11): lớp Java ở `integrations/ai` và pydantic ở `services/ai`, cùng chạy test trên `contracts/ai-fixtures`.
- Vỏ của từng client (web, Mini App, mobile): lớp gọi HTTP (header `X-Client`, `X-App-Version`, khóa idempotency, xử lý 401 và 426), đăng nhập, danh sách thông báo, hàng đợi gửi lại (Mini App cho gửi phản ánh, mobile cho nộp Minh chứng), lời gọi `/uploads`. Người làm tính năng chỉ thêm màn hình. Mọi lời gọi `zmp-sdk` nằm trong `apps/mini-app/src/zalo` (AD-24).
- CI bắt buộc: build và test backend; lint, kiểm kiểu và test của web và Mini App; `flutter analyze` và `flutter test`; test kiến trúc; `openapi.json` khớp code; client Dart khớp `openapi.json`; test fixture AI ở cả hai phía; kiểm file ranh giới; kiểm tên file migration.

**Quy tắc mà mọi story phải theo**

- Backend giữ mọi quy tắc nghiệp vụ, chuyển trạng thái và kiểm quyền; client chỉ kiểm nhập liệu (AD-1).
- Mọi route nằm dưới `/api/v1` và thuộc đúng một tiền tố: `/resident`, `/assignee`, `/officer`, `/admin`. Mỗi tiền tố có bộ DTO đầu ra riêng; controller không trả entity (AD-2). Dòng ngoài phạm vi trả 404. Mỗi tiền tố có test gọi từng GET với id ngoài phạm vi và với một Phản ánh đang ẩn.
- Lãnh đạo (`WARD_LEADER`) chỉ gọi được GET và HEAD (AD-3). Admin chỉ dùng `/admin`; quyền ghi nghiệp vụ của Admin dừng ở lúc chuyển Nhóm (AD-4). Cán bộ phường chỉ gọi lệnh trên Nhóm mình là `ownerOfficer`.
- Một use case một giao dịch; `@Transactional` chỉ ở lớp use case; hàm ghi của `core` dùng `MANDATORY`; không gọi dịch vụ ngoài khi đang giữ khóa Nhóm (AD-25, AD-27). Module tính năng không import module tính năng khác.
- Mỗi bảng có đúng một nơi ghi và một `@Entity`; gói khác đọc bằng SQL qua `JdbcClient` (AD-27). Bất biến đặt bằng ràng buộc DB; không xóa cứng dữ liệu gốc (AD-8).
- Mọi lệnh ghi đổi trạng thái đều ghi `history_event` trong cùng giao dịch (AD-9). Thông báo là dòng trong DB; đẩy FCM là phụ (AD-10).
- Lệnh có thể bị gửi lại (gửi phản ánh, nộp Minh chứng, các lệnh trên mobile) phải idempotent theo khóa do client sinh (AD-19).
- AI chạy ngoài request; kết quả đến muộn không đè quyết định của người (AD-12). AI Module không trạng thái và không biết DB (AD-11).
- Ảnh đi một đường tải lên (`/uploads`) và một đường tải xuống có chữ ký (`/files`); backend mã hóa lại và bỏ metadata (AD-14). Ẩn theo trường, xóa theo chủ dữ liệu (AD-15).
- Giá trị chờ phường trả lời nằm trong bảng `setting` hoặc `config/seed`, không viết cứng (AD-16): Hạn chót mặc định, Hạn đọc, mốc nhắc, thời hạn lưu, bán kính, ngưỡng AI, số điện thoại Công ty môi trường.
- Migration đặt tên `V<yyyyMMddHHmm>__...`; cột enum là text kèm CHECK; thời gian là `Instant` theo UTC; danh sách trả `PageResult`.

**Hạ tầng và triển khai**

- Một máy chủ chạy Docker Compose: Caddy (HTTPS, cổng 443), `api` (gồm cả `jobs`), `ai`, PostgreSQL, kho ảnh trên đĩa. AI Module, PostgreSQL và kho ảnh chỉ nghe mạng nội bộ (AD-22).
- Ba môi trường (AD-26): `local`, `demo` (dữ liệu mẫu và tài khoản đóng vai, dùng cho buổi bảo vệ), `pilot` (dữ liệu thật; ngoài phạm vi xây dựng v1). Triển khai bằng một script trong `deploy/`.
- `GET /health` trả trạng thái DB, AI Module và lần chạy gần nhất của từng tác vụ. Log dạng JSON, có id request, không ghi dữ liệu cá nhân.
- Sao lưu hằng ngày, có mã hóa, đặt ngoài máy chủ, giữ 14 ngày; chạy thử khôi phục một lần (NFR-11, AD-15).
- Secret nằm ngoài repo; repo chỉ có danh sách tên trong `deploy/`.
- Mini App không deploy tự động theo commit (hạn mức 300 lượt mỗi tháng ở bản Development). APK build bằng đúng bản Flutter đã ghim, không lên store.

**Tích hợp ngoài và điểm cần kiểm**

- Zalo: đăng nhập (S0, S4), tải ảnh từ `chooseImage` (S1), `getPhoneNumber` và `getLocation` trên bản Development (S2), gọi backend từ điện thoại (S3), origin của webview cho CORS (S5), MapLibre trong webview và giới hạn 10 MB (S6), `zmp-cli` trong workspace pnpm (S7), bản nháp sống qua khởi động lại (S8), EXIF còn trong ảnh (S10). Mỗi điểm có phương án dự phòng ghi trong kiến trúc, trừ S0.
- Bản đồ (AD-21): `maplibre-gl` ở web và Mini App, `maplibre_gl` ở mobile, cùng đọc file bản đồ của phường ở `/map/` trên máy chủ của dự án; không có khóa ở client. VietMap Reverse v4 (tọa độ ra địa chỉ), Geocode v4 và Place v4 (vị trí nhập tay ra tọa độ) gọi từ `integrations/map` của backend, dùng một khóa. Cần tài khoản VietMap (M4).
- Firebase Cloud Messaging: chỉ đẩy tới app mobile của Cán bộ phòng ban. Cần tài khoản Firebase (M6).
- Model AI (AD-23): CLIP `openai/clip-vit-base-patch32` cho Sàng lọc và Nhãn ảnh; YOLOv8n cho nhận diện loại rác. YOLOv8n theo AGPL-3.0; nhóm chốt công bố mã trên `main` theo AGPL-3.0 (M5); không cần văn bản xác nhận riêng. `ultralytics` cô lập trong `services/ai/pipelines`.

**Dữ liệu khởi tạo**

- `config/seed`: 5 Lĩnh vực, 16 Loại phản ánh, 5 Đơn vị xử lý, bộ quy tắc phân luồng mặc định theo `de-xuat-phan-luong-2026-10-29.md`, các setting mặc định. Nơi ghi của từng bảng tự nạp phần mình lúc khởi động.
- `config/boundary.geojson`: ba Khu vực `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, nhóm tự dựng từ dữ liệu mở (AD-17).
- Admin đầu tiên do `modules/accounts` tạo từ cấu hình triển khai.
- Môi trường `demo` cần dữ liệu mẫu và bộ tài khoản đóng vai cho cả năm vai trò.

**Việc nhóm phải chốt trước sprint đầu**

- M1: Maven và Spring Data JPA (đang là giả định).
- M2: ai sở hữu `core/` (trước hết `core/lifecycle`), ai giữ khung `jobs/`, ai giữ vỏ của từng client.
- M3: đã chốt 27/11/2026, `demo` chạy trên VPS tại Việt Nam. Còn mở: nhà cung cấp, cấu hình, tên miền, ai có quyền vào, ai giữ khóa sao lưu.
- M4, M6: đã chốt 27/11/2026 cho `demo`: Zalo App, Google Cloud, Firebase đứng tên Quân, bốn người còn lại có quyền quản trị, Quân giữ quyền thanh toán. Sửa 29/12/2026: bản đồ không dùng Google Maps Platform nữa. Còn mở ở M4: điều khoản lưu địa chỉ, phần miễn phí và người đứng tên tài khoản VietMap.
- M5: nhóm đã chốt 27/11/2026, mã trên `main` công bố theo AGPL-3.0; không cần văn bản xác nhận riêng (người dùng chốt 27/11/2026).
- M10: AI Module chạy CPU có đạt NFR-2 không (người làm nhóm nghiệp vụ 3 đo).

**Chỗ PRD chưa rõ, cần chốt khi viết story**

- Điều kiện Nhóm sang Completed viết khác nhau ở bốn chỗ (PRD dòng 218, 255, 643, 709): có cần ít nhất một Nhiệm vụ Approved không.
- FR-14 cho tách Phản ánh khỏi Nhóm đã Received hoặc In Progress về Submitted, nhưng bảng trạng thái §4.1 không có chuyển này, và FR-32 không nêu Người gửi được báo gì.
- Bước cắt 6 ở §10.3 cắt FR-18, trong khi FR-16 và NFR-4 dựa vào Cán bộ phụ trách. Cần hiểu là chỉ cắt phần Admin chuyển lại quyền phụ trách.
- Không FR nào mô tả thao tác Cán bộ phụ trách sửa Loại phản ánh; FR-58 và FR-60 chỉ nhắc gián tiếp.
- Đã chốt 23/12/2026 (`chot-2026-10-29.md` quyết định 51, 52): FR-13 sắp Hàng chờ theo Mức cuối, trong khi FR-19 chỉ cho đặt Mức cuối sau khi Nhóm Received. Nhóm ở Submitted không có Mức cuối; Mức cuối chỉ hiện ở dòng của Nhóm đã chuyển còn việc chỉ Admin làm (Story 4.1, 4.10, 4.11).
- Kiến trúc chưa gán từng lệnh của `core/lifecycle` cho nhóm nghiệp vụ; phần gán trong tài liệu này là đề xuất. Phân công thành viên theo addendum của PRD; Epic 0 chưa có người sở hữu (M2).
- Các lần sửa ngày 13/11 và 16/11 ở PRD và kiến trúc chưa qua vòng kiểm lại độc lập.

### UX Design Requirements

Dự án chưa có tài liệu UX (`bmad-ux` chưa chạy), nên mục này chưa có yêu cầu nào. Ràng buộc giao diện hiện có nằm ở NFR-7 và ở mô tả màn hình trong từng FR. Khi có DESIGN.md và EXPERIENCE.md, các yêu cầu UX-DR sẽ được thêm vào đây và phân vào story.

### FR Coverage Map

Mỗi FR thuộc đúng một epic. Một số FR có phần việc nằm ở epic khác; phần đó ghi ở cột cuối và ở mục "Phụ thuộc chéo" dưới danh sách epic.

| FR | Epic | Nội dung | Phần việc nằm ở epic khác |
| --- | --- | --- | --- |
| FR-1 | Epic 1 | Người dân đăng ký tài khoản qua Zalo | Kết quả spike S0, S2 từ Epic 0 |
| FR-2 | Epic 1 | Đăng nhập, mật khẩu, hồ sơ cá nhân | Cơ chế phiên từ Epic 0 |
| FR-3 | Epic 1 | Admin quản lý tài khoản cán bộ | |
| FR-4 | Epic 1 | Admin quản lý danh mục 2 cấp | |
| FR-5 | Epic 1 | Admin quản lý Đơn vị xử lý | |
| FR-6 | Epic 2 | Gửi phản ánh | |
| FR-7 | Epic 2 | Xác định vị trí | Kết quả spike S6, S10 từ Epic 0 |
| FR-8 | Epic 2 | Đồng ý xử lý dữ liệu cá nhân | |
| FR-9 | Epic 3 | Sàng lọc ảnh không hợp lệ | |
| FR-10 | Epic 3 | Gom nhóm phản ánh cùng hiện trường | Admin xác nhận hoặc bác ở Epic 4 (FR-14) |
| FR-11 | Epic 3 | Gợi ý mức ưu tiên cho Lĩnh vực thí điểm | |
| FR-12 | Epic 3 | Tiếp nhận không phụ thuộc AI | |
| FR-50 | Epic 3 | Nhãn nguy hại và y tế | Tạo Cờ từ nhãn ở Epic 12 (FR-51) |
| FR-60 | Epic 3 | Nhãn ảnh cho hai Lĩnh vực có AI ảnh | Gợi ý sửa Loại phản ánh ở Epic 12 (FR-58) |
| FR-13 | Epic 4 | Hàng chờ theo Nhóm phản ánh | Ghim Nhóm có Cờ và danh sách Nhóm nguy hại ở Epic 12 |
| FR-14 | Epic 4 | Xác nhận gom, tách và gộp nhóm | |
| FR-15 | Epic 4 | Quyết định Ảnh bị gắn cờ | Chặn loại ảnh mang nhãn khi Cờ chờ xác nhận ở Epic 12 |
| FR-16 | Epic 4 | Tiếp nhận và chuyển phản ánh | Hiển thị Gợi ý phân luồng ở Epic 12 |
| FR-17 | Epic 4 | Từ chối phản ánh | Chặn từ chối khi Cờ chờ xác nhận ở Epic 12 |
| FR-18 | Epic 4 | Cán bộ phụ trách Nhóm phản ánh | |
| FR-19 | Epic 5 | Đặt Mức cuối | |
| FR-20 | Epic 5 | Ghi nhận Xác minh hiện trường | |
| FR-21 | Epic 5 | Yêu cầu bổ sung thông tin | |
| FR-22 | Epic 5 | Theo dõi tiến độ Nhiệm vụ | Cần Nhiệm vụ từ Epic 6; các mốc từ Epic 9 (FR-62) |
| FR-23 | Epic 6 | Giao Nhiệm vụ cho một Cán bộ phòng ban | Khóa giao việc khi có Cờ ở Epic 12 (FR-53) |
| FR-25 | Epic 6 | Giao lại Nhiệm vụ | |
| FR-43 | Epic 6 | Thu hồi Nhiệm vụ | Thu hồi tự động khi xác nhận Cờ ở Epic 12 |
| FR-26 | Epic 7 | Chấp nhận Nhiệm vụ | |
| FR-27 | Epic 7 | Từ chối Nhiệm vụ kèm lý do | |
| FR-28 | Epic 7 | Xét lý do từ chối | Khóa "không chấp nhận" khi có Cờ ở Epic 12 |
| FR-42 | Epic 7 | Cán bộ phòng ban xem nhiệm vụ của mình | Nút "Báo chất thải nguy hại" và màn hình On Hold ở Epic 12 |
| FR-29 | Epic 8 | Nộp Minh chứng | |
| FR-24 | Epic 8 | Ghi Người đi cùng khi nộp Minh chứng | Thông báo On Hold cho Người đi cùng ở Epic 12 (Story 12.9) |
| FR-30 | Epic 8 | Kiểm tra hiện trường và Nghiệm thu | |
| FR-31 | Epic 9 | Người dân tra cứu tiến độ | Hiển thị Closed và nhãn nguy hại ở Epic 12 |
| FR-32 | Epic 9 | Thông báo cho Người gửi | Mỗi lệnh đổi trạng thái tự ghi dòng thông báo ở epic của lệnh đó |
| FR-33 | Epic 9 | Thông báo cho Cán bộ phòng ban | Như FR-32; đẩy FCM dùng khung từ Epic 0 |
| FR-34 | Epic 9 | Thông báo cho Cán bộ phường | Như FR-32; Cảnh báo đỏ ở Epic 12 |
| FR-44 | Epic 9 | Danh sách thông báo trong app | |
| FR-45 | Epic 9 | Người dân đánh giá kết quả xử lý | |
| FR-35 | Epic 9 | Lịch sử phản ánh và nhiệm vụ | Mỗi lệnh tự ghi sự kiện lịch sử ở epic của lệnh đó |
| FR-61 | Epic 9 | Lãnh đạo xem toàn bộ, chỉ xem | Guard chỉ-đọc từ Epic 0; màn hình bản đồ và số liệu ở Epic 10 |
| FR-62 | Epic 9 | Theo dõi Người nhận qua ba mốc | Ghi Mốc đã đọc ở Epic 7; Mốc đã xử lý ở Epic 8 |
| FR-64 | Epic 9 | Ghi Mốc đã báo Công ty môi trường | Nút gọi trên dải đỏ On Hold ở Epic 12 |
| FR-36 | Epic 10 | Bản đồ điểm nóng | |
| FR-37 | Epic 10 | Dashboard và thống kê | |
| FR-38 | Epic 10 | Số liệu đo tiêu chí thành công | Ghi lượt xem khi duyệt ở Epic 4; khi Người gửi mở phản ánh ở Epic 9 |
| FR-39 | Epic 11 | Nhắc sắp quá hạn | |
| FR-40 | Epic 11 | Báo quá hạn | |
| FR-63 | Epic 11 | Nhắc Nhiệm vụ chưa đọc | |
| FR-41 | Epic 11 | Ẩn và xóa dữ liệu hết hạn | |
| FR-57 | Epic 12 | Bảng quy tắc phân luồng | |
| FR-58 | Epic 12 | Gợi ý phân luồng và xác nhận | |
| FR-59 | Epic 12 | Nhiệm vụ phối hợp ngoài hệ thống | |
| FR-56 | Epic 12 | Đóng Nhóm ngoài thẩm quyền | |
| FR-51 | Epic 12 | Cờ nguy hại và Cảnh báo đỏ | |
| FR-52 | Epic 12 | Xác nhận hoặc gỡ Cờ nguy hại | |
| FR-53 | Epic 12 | Khóa giao việc cho Nhóm nguy hại | |
| FR-55 | Epic 12 | Kết thúc xử lý nguy hại | |

**NFR và epic chịu trách nhiệm chính**

| NFR | Epic | Ghi chú |
| --- | --- | --- |
| NFR-1 Phản hồi khi gửi | Epic 2 | Gửi không chờ AI (AD-12) |
| NFR-2 Thời gian phân tích | Epic 3 | Đo M10 trên CPU |
| NFR-3 Quy mô | Epic 0 | Một máy chủ, một tiến trình backend |
| NFR-4 Phân quyền | Epic 0 | Guard và `core/scope` ở Epic 0; mỗi epic có test phạm vi cho route của mình |
| NFR-5 Bảo mật | Epic 0, Epic 1 | HTTPS, phiên và URL ảnh có chữ ký ở Epic 0; mật khẩu và khóa đăng nhập ở Epic 1 |
| NFR-6 Thông báo dự phòng | Epic 9 | |
| NFR-7 Ngôn ngữ và nền tảng | Epic 0 | Vỏ của ba client; mỗi epic làm màn hình của mình |
| NFR-8 AI chạy nội bộ | Epic 0, Epic 3 | Biên mạng ở Epic 0; AI Module ở Epic 3 |
| NFR-9 Ghi log | Epic 3 | |
| NFR-10 Mạng yếu | Epic 2, Epic 8 | Hàng đợi gửi lại của vỏ client từ Epic 0 |
| NFR-11 Sao lưu | Epic 0 | |

## Epic List

13 epic. Epic 0 là nền tảng. Epic 1 đến Epic 12 trùng số với 12 nhóm nghiệp vụ của PRD §5, để khớp epic trên Jira, khớp module trong kiến trúc và khớp phân công ở addendum của PRD. Số epic không phải thứ tự làm; thứ tự làm ghi ở cuối mục này.

### Epic 0: Nền tảng và khung hệ thống

Nhóm có một khung chạy được từ đầu đến cuối trên môi trường `demo`: ba client mở được, gọi được backend qua hợp đồng sinh tự động, và các điểm rủi ro của Zalo đã có câu trả lời. Sau epic này, năm người viết tính năng của 12 epic còn lại song song trên cùng một khung mà không chờ nhau.
**FRs covered:** không có FR riêng. Phủ các yêu cầu từ kiến trúc: spike S0 đến S10, bảy việc của R1, khung `core/` và `jobs/`, hợp đồng API và hợp đồng AI, vỏ của ba client, CI, môi trường `local` và `demo`, sao lưu.
**NFRs:** NFR-3, NFR-4, NFR-5, NFR-7, NFR-8, NFR-11.
**Người sở hữu:** chưa phân (M2). Mặc định của kiến trúc: Leader giữ `core/lifecycle`.
**Ghi chú:** đây là epic kỹ thuật, không có giá trị người dùng trực tiếp; nhóm chấp nhận vì kiến trúc (R5, M2) đòi khung `core/` có trước các sprint tính năng. S0 là story đầu tiên, vì không có phương án dự phòng cho FR-1.

### Epic 1: Tài khoản, danh mục và Đơn vị xử lý

Người dân đăng ký bằng tài khoản Zalo. Cán bộ đăng nhập đúng nền tảng của mình. Admin tạo và khóa tài khoản cán bộ, quản lý Lĩnh vực, Loại phản ánh và Đơn vị xử lý. Sau epic này hệ thống có đủ người dùng và danh mục để nhận phản ánh.
**FRs covered:** FR-1, FR-2, FR-3, FR-4, FR-5.
**Người sở hữu:** B.
**Ghi chú:** nạp dữ liệu mặc định (5 Lĩnh vực, 16 Loại phản ánh, 5 Đơn vị xử lý) và tạo Admin đầu tiên từ cấu hình triển khai. Thông báo cho Cán bộ phụ trách khi khóa cán bộ còn Nhiệm vụ đang mở (FR-3) cần Epic 6.

### Epic 2: Gửi phản ánh

Người dân gửi phản ánh trong vài phút từ Zalo Mini App: chọn Loại phản ánh, chụp hoặc chọn ảnh, xác nhận vị trí, đồng ý xử lý dữ liệu. Phản ánh được nhận ngay, không chờ AI, và không mất khi mạng yếu.
**FRs covered:** FR-6, FR-7, FR-8.
**NFRs:** NFR-1, NFR-10.
**Người sở hữu:** A.
**Ghi chú:** lệnh `submitReport`; đường tải ảnh `/uploads`; kiểm ranh giới bằng `config/boundary.geojson`; bản nháp và gửi lại idempotent.

### Epic 3: Phân tích tự động

AI Module phân tích mỗi phản ánh mới sau khi gửi: gắn cờ ảnh có thể không hợp lệ, đề xuất gom phản ánh cùng hiện trường, gợi ý mức ưu tiên và nhãn nguy hại cho Lĩnh vực thí điểm, gắn Nhãn ảnh. Khi AI lỗi, phản ánh vẫn vào Hàng chờ với nhãn "chưa phân tích".
**FRs covered:** FR-9, FR-10, FR-11, FR-12, FR-50, FR-60.
**NFRs:** NFR-2, NFR-8, NFR-9.
**Người sở hữu:** D.
**Ghi chú:** lệnh `applyAnalysis`; tác vụ gửi AI; `services/ai` với CLIP và YOLOv8n. M5 đã chốt (công bố theo AGPL-3.0); `MODELS.md` ghi quyết định này trước khi huấn luyện (Story 3.2). Epic này cũng mang phần đánh giá nghiên cứu ở PRD §6 (RQ, SM-R1 đến SM-R5).

### Epic 4: Duyệt và tiếp nhận

Admin duyệt Hàng chờ trên web: xem Nhóm phản ánh đã gom, xác nhận hoặc bác Đề xuất gom, tách và gộp nhóm, quyết định Ảnh bị gắn cờ, sửa Loại phản ánh, từ chối kèm lý do, rồi tiếp nhận và chuyển Nhóm cho một Cán bộ phường.
**FRs covered:** FR-13, FR-14, FR-15, FR-16, FR-17, FR-18.
**Người sở hữu:** Leader.
**Ghi chú:** các lệnh `decideMergeProposal`, `mergeGroups`, `splitReports`, `changeCategory`, `decideFlaggedImage`, `setRepresentative`, `receiveGroup`, `rejectReport`, `transferOwner`. Hàng chờ chạy được khi chưa có Epic 3: Nhóm một phần tử, không có Đề xuất gom.

### Epic 5: Xử lý của Cán bộ phường

Cán bộ phường mở các Nhóm được chuyển cho mình, đặt Mức cuối, ghi Xác minh hiện trường, gửi Yêu cầu bổ sung cho Người gửi, và theo dõi tiến độ mọi Nhiệm vụ của các Nhóm mình phụ trách.
**FRs covered:** FR-19, FR-20, FR-21, FR-22.
**Người sở hữu:** Leader.
**Ghi chú:** lệnh `setFinalPriority`, `changeDeadline`. Story của FR-22 làm sau story giao Nhiệm vụ đầu tiên của Epic 6. Chụp ảnh hiện trường bằng web trên điện thoại.

### Epic 6: Phân công nhiệm vụ

Cán bộ phường giao Nhiệm vụ có Hạn chót cho một Cán bộ phòng ban, giao lại khi Nhiệm vụ trước đã đóng, và thu hồi kèm lý do.
**FRs covered:** FR-23, FR-25, FR-43.
**Người sở hữu:** C.
**Ghi chú:** lệnh `assignTask`, `setLeadTask`, `cancelTask`. Hạn chót mặc định tính bằng `core/calendar`. Chạy được khi chưa có Epic 12: Cán bộ phường tự chọn Đơn vị.

### Epic 7: Nhận hoặc từ chối nhiệm vụ

Cán bộ phòng ban xem Nhiệm vụ của mình trên app mobile, chấp nhận, hoặc từ chối kèm lý do. Cán bộ phường xét lý do từ chối.
**FRs covered:** FR-26, FR-27, FR-28, FR-42.
**Người sở hữu:** C.
**Ghi chú:** lệnh `markTaskRead`, `acceptTask`, `declineTask`, `reviewDecline`. Đây là epic đầu tiên có màn hình nghiệp vụ trên app Flutter.

### Epic 8: Nghiệm thu

Cán bộ phòng ban nộp Minh chứng bằng ảnh chụp trực tiếp tại hiện trường, và ghi Người đi cùng nếu có. Cán bộ phường so ảnh trước và ảnh sau, ghi Kiểm tra hiện trường, rồi duyệt hoặc trả lại. Khi mọi Nhiệm vụ xong, Nhóm sang Completed.
**FRs covered:** FR-24, FR-29, FR-30.
**NFRs:** NFR-10.
**Người sở hữu:** Leader.
**Ghi chú:** lệnh `submitEvidence`, `approveTask`, `returnTask`; `settleGroup` quyết định Completed. Phải chốt điều kiện Completed (PRD viết khác nhau ở bốn chỗ) trước khi viết story.

### Epic 9: Theo dõi và thông báo

Người dân xem tiến độ phản ánh của mình, đọc thông báo trong Mini App và đánh giá kết quả. Cán bộ phòng ban và Cán bộ phường nhận thông báo theo sự kiện. Lãnh đạo xem mọi Nhóm và Nhiệm vụ của phường, chỉ xem, và biết Người nhận đã đọc, đã xử lý, đã trả lời công dân hay chưa, và đã báo Công ty môi trường lúc nào. Mọi thay đổi đều có lịch sử.
**FRs covered:** FR-31, FR-32, FR-33, FR-34, FR-35, FR-44, FR-45, FR-61, FR-62, FR-64.
**NFRs:** NFR-6.
**Người sở hữu:** A.
**Ghi chú:** epic này sở hữu danh mục loại thông báo, câu chữ, màn hình danh sách thông báo ở ba client, tác vụ đẩy FCM, màn hình lịch sử và màn hình của Lãnh đạo. Việc ghi dòng thông báo và sự kiện lịch sử nằm trong story của từng lệnh ở epic khác, qua `core/notification` và `core/history`.

### Epic 10: Bản đồ điểm nóng, dashboard và thống kê

Admin và Lãnh đạo xem tình hình toàn phường trên bản đồ và dashboard; Cán bộ phường xem phần mình phụ trách. Admin xuất số liệu đo tiêu chí thành công ra CSV.
**FRs covered:** FR-36, FR-37, FR-38.
**Người sở hữu:** D.
**Ghi chú:** làm sau cùng vì đọc dữ liệu của mọi epic. FR-36 là bước cắt đầu tiên, FR-37 là bước cắt thứ ba; FR-38 không cắt.

### Epic 11: Tác vụ tự động theo thời gian

Hệ thống tự nhắc Nhiệm vụ chưa đọc và sắp quá hạn, báo quá hạn cho Cán bộ phụ trách, ẩn rồi xóa dữ liệu của phản ánh bị từ chối và ảnh bị loại sau 90 ngày. Admin mở lại được dữ liệu đang ẩn khi cần.
**FRs covered:** FR-39, FR-40, FR-41, FR-63.
**Người sở hữu:** C.
**Ghi chú:** lệnh `markReminderSent`, `revealHidden`, `purgeReport`; dùng khung `jobs/` từ Epic 0.

### Epic 12: Phân luồng, ngoài thẩm quyền và chất thải nguy hại

Hệ thống gợi ý Đơn vị chủ trì và Đơn vị phối hợp theo bảng quy tắc; Cán bộ phường xác nhận rồi giao. Việc của Công an phường được ghi là phối hợp ngoài hệ thống. Nhóm ngoài thẩm quyền được đóng và Người gửi được báo. Khi có dấu hiệu chất thải nguy hại, hệ thống bật Cảnh báo đỏ, dừng Nhiệm vụ đang mở và khóa giao việc cho tới khi Cờ được gỡ hoặc xử lý xong.
**FRs covered:** FR-51, FR-52, FR-53, FR-55, FR-56, FR-57, FR-58, FR-59.
**Người sở hữu:** B (đề xuất ở addendum, nhóm chốt).
**Ghi chú:** lệnh `closeOutOfJurisdiction`, `recordExternalNotified`, `recordExternalResult`, `raiseHazard`, `confirmHazard`, `removeHazard`, `closeHazard`; hàm phân luồng trong `core/routing`. Epic này thêm hành vi vào màn hình của Epic 3, 4, 6, 7, 9; các phần đó là story của Epic 12, không sửa story của epic kia.

### Thứ tự làm và phụ thuộc

| Đợt | Epic | Điều kiện |
| --- | --- | --- |
| 1 | Epic 0 | Chốt M1, M2 và phần còn mở của M3 trước; S0 trước mọi việc |
| 2 | Epic 1, Epic 2 | Epic 2 cần danh mục mặc định của Epic 1 |
| 3 | Epic 3, Epic 4; phần Người dân của Epic 9 (Story 9.1 đến 9.3: FR-31, FR-32, FR-44) | Cần phản ánh từ Epic 2 |
| 4 | Epic 5, Epic 6; phần phân luồng của Epic 12 (Story 12.1 đến 12.7: FR-57, FR-58, FR-59) | Cần Nhóm đã Received từ Epic 4 |
| 5 | Epic 7, Epic 8; Story 12.8 (FR-56) và phần nguy hại của Epic 12 (FR-51, FR-52, FR-53, FR-55); Epic 11; Story 9.4 | Cần Nhiệm vụ từ Epic 6. Story 12.8 và Story 9.4 làm sau Story 8.6 |
| 6 | Phần còn lại của Epic 9 (FR-33, FR-34, FR-35, FR-45, FR-61, FR-62, FR-64); Epic 10 | Cần dữ liệu của mọi epic trước |

**Phụ thuộc chéo đã biết.** Vì số epic theo nhóm nghiệp vụ, không theo thứ tự làm, có bốn chỗ một epic cần epic mang số lớn hơn:

- FR-22 (Epic 5) cần Nhiệm vụ của Epic 6.
- FR-3 (Epic 1): thông báo khi khóa cán bộ còn Nhiệm vụ đang mở cần Epic 6.
- FR-50 (Epic 3) chỉ tạo nhãn; việc tạo Cờ nguy hại từ nhãn là story của Epic 12.
- FR-62 và FR-35 (Epic 9) hiển thị dữ liệu do lệnh của Epic 4 đến Epic 8 và Epic 12 ghi.

Mỗi story liên quan ghi rõ điều kiện này ở dòng "Yêu cầu", sau chữ "Cần:".

Sau khi viết và rà story, có 20 story cần một epic mang số lớn hơn. Cột "Ghi chú" ghi story làm ở đợt nào, hoặc phần nào kiểm sau:

| Epic | Story | Cần | Ghi chú |
| --- | --- | --- | --- |
| Epic 0 | 0.17 | Epic 1 và các epic nghiệp vụ | Dữ liệu mẫu cho buổi bảo vệ. Làm ở đợt cuối |
| Epic 1 | 1.5 | Epic 4 | Chỉ một tiêu chí: hộp xác nhận khóa hiện số Nhóm Cán bộ phường còn phụ trách (Story 4.11). Kiểm được ở đợt 3 |
| Epic 1 | 1.14 | Epic 4, Epic 6 | Thông báo khi khóa cán bộ còn Nhiệm vụ đang mở. Làm ở đợt 4 |
| Epic 5 | 5.3, 5.5 | Epic 6 | Cùng đợt 4; làm sau Story 6.1 |
| Epic 6 | 6.4, 6.5 | Epic 7 | Chỉ nhánh "Nhiệm vụ trước đã Declined": kiểm được sau Story 7.7. Nhánh Cancelled làm được ngay |
| Epic 9 | 9.5, 9.10, 9.11, 9.12 | Epic 12 | Đợt 6, sau Epic 12 |
| Epic 9 | 9.8, 9.13 | Epic 11, Epic 12 | Đợt 6; Story 9.13 kiểm đủ danh mục thông báo, làm cuối |
| Epic 10 | 10.2, 10.3, 10.4, 10.5, 10.7 | Epic 12 | Đợt 6, sau Epic 12 |
| Epic 10 | 10.6, 10.9 | Epic 11 | Đợt 6, sau Epic 11 |

Ngoài 20 story trên, có bốn story cần một story mang số nhỏ hơn nhưng làm ở đợt sau. Bảng đợt ở trên đã xếp theo bảng này:

| Story | Cần | Cách làm |
| --- | --- | --- |
| 9.4 | Epic 8 (đợt 5) | Làm ở đợt 5, sau Story 8.6. Phần lý do từ chối chỉ cần Epic 4, làm sớm hơn được |
| 12.4 | Story 7.5 (đợt 5) | Làm ở đợt 4. Riêng tiêu chí Nhóm ở Received sang In Progress khi ghi "đã báo" kiểm được sau Story 7.5. Việc Nhóm sang Completed sau khi ghi kết quả kiểm ở Story 8.6 |
| 12.8 | Story 7.5, Story 8.6 (đợt 5) | Làm ở đợt 5, sau Story 8.6, vì cần cột `citizenAnsweredAt` |
| 11.3 | Story 9.7 (đợt 6) | Làm ở đợt 5. Riêng tiêu chí đẩy FCM và danh sách thông báo trên app mobile kiểm được sau Story 9.7 |

**Thông báo và lịch sử.** Enum loại thông báo nằm trong `core/notification` (Story 0.11). Story của lệnh nào chèn thông báo thì tự thêm giá trị enum của loại đó và tự ghi sự kiện lịch sử; không story nào phải chờ Epic 9 để chèn thông báo. Epic 9 giữ câu chữ, màn hình danh sách và story kiểm đủ danh mục (Story 9.13).

**Gán lệnh của `core/lifecycle` cho epic.** Kiến trúc liệt kê tên lệnh nhưng không gán cho nhóm nghiệp vụ. Phần gán ở dòng "Ghi chú" của từng epic là đề xuất của tài liệu này, chờ người sở hữu `core/lifecycle` xác nhận.

<!-- STORIES -->

## Epic 0: Nền tảng và khung hệ thống

Nhóm có một khung chạy được từ đầu đến cuối trên môi trường `demo`: ba client mở được, gọi được backend qua hợp đồng sinh tự động, và các điểm rủi ro của Zalo đã có câu trả lời. Sau epic này, năm người viết tính năng của 12 epic còn lại song song trên cùng một khung mà không chờ nhau.

Epic này không phủ FR nào. Nó phủ các yêu cầu từ kiến trúc: S0 đến S10, bảy việc của R1, khung `core/` và `jobs/`, hợp đồng API và hợp đồng AI, vỏ của ba client, CI, môi trường `local` và `demo`, sao lưu. Bảng chỉ được tạo khi story cần; các epic sau thêm cột và bảng của mình. Trong Epic 0, làm theo số story là đúng thứ tự phụ thuộc; riêng Story 0.17 làm ở đợt cuối. `core/routing` chỉ là gói trống ở epic này: hàm phân luồng thuộc Story 12.1, bảng `routing_suggestion` thuộc Story 12.3, và `submitReport` chưa gọi phân luồng cho tới khi Epic 12 nối vào.

### Story 0.1: Kiểm chứng đăng nhập Zalo trên bản Development

Là thành viên nhóm phát triển,
tôi muốn biết luồng đăng nhập Zalo chạy được trên bản Development của Mini App,
để nhóm chắc FR-1 làm được trước khi viết bất kỳ tính năng nào.

**Acceptance Criteria:**

**Given** một Mini App bản Development và một backend thử chạy sau HTTPS
**When** Mini App gọi `getAccessToken` rồi gửi token tới backend, và backend gọi Zalo Graph `/v2.0/me`
**Then** backend nhận được `id` của người dùng Zalo
**And** kết quả ghi rõ `appsecret_proof` có bắt buộc không, công thức tính, đặt ở header hay tham số (S4)

**Given** điện thoại thật mở Mini App bản Development
**When** Mini App gọi backend
**Then** kết quả ghi cách điện thoại gọi được backend khi phát triển: thẳng tới máy dev, qua tunnel HTTPS, hay qua máy chủ `demo` (S3)
**And** kết quả ghi origin thật mà webview gửi và có phải khai tên miền API ở trang quản lý Zalo không (S5)

**Given** spike đã chạy xong
**When** nhóm đọc kết quả
**Then** có một file ghi kết quả trong repo, nêu từng điểm S0, S3, S4, S5 là đạt hay không đạt, kèm bằng chứng
**And** nếu S0 không đạt thì dừng các story phụ thuộc đăng nhập Zalo và đưa FR-1 về cho nhóm xét, vì không có phương án dự phòng

**Yêu cầu:** S0, S3, S4, S5; AD-6, AD-24; M6 (cần một Zalo App và một Mini App bản Development; phải chốt tài khoản Zalo đứng tên ai trước khi bắt đầu). **Làm trước mọi story khác.**

### Story 0.2: Kiểm chứng ảnh, số điện thoại, vị trí và EXIF trong Mini App

Là thành viên nhóm phát triển,
tôi muốn biết các API của Zalo cho ảnh, số điện thoại và vị trí chạy thế nào trên bản Development,
để Epic 1 và Epic 2 chọn đúng phương án ngay từ đầu.

**Acceptance Criteria:**

**Given** một ảnh chọn bằng `chooseImage` trong Mini App
**When** Mini App tải ảnh lên backend bằng `fetch` và `FormData`, kèm header `Authorization`
**Then** kết quả ghi cách này đạt hay không
**And** nếu không đạt, kết quả ghi phương án `openMediaPicker` với `serverUploadUrl` đã thử và dạng JSON mà Zalo đòi server trả (S1)

**Given** Mini App bản Development chưa được duyệt quyền
**When** Mini App gọi `getPhoneNumber` và `getLocation`
**Then** kết quả ghi từng API trả gì, gồm mã lỗi nếu có
**And** kết quả chốt: số điện thoại lấy qua API hay tự nhập, vị trí lấy qua API hay chỉ ghim (S2)

**Given** một ảnh có tọa độ EXIF được chọn bằng `chooseImage`
**When** Mini App đọc file bằng `exifr` trước khi nén
**Then** kết quả ghi tọa độ EXIF còn hay mất (S10)
**And** nếu mất, kết quả ghi rõ nhánh EXIF của FR-7 không có dữ liệu

**Given** spike đã chạy xong
**When** nhóm đọc kết quả
**Then** file kết quả của Story 0.1 có thêm mục S1, S2, S10, mỗi mục kèm phương án được chọn

**Yêu cầu:** S1, S2, S10; AD-14, AD-24; M6. Cần: Story 0.1 (Mini App bản Development, backend thử và file kết quả).

### Story 0.3: Kiểm chứng bản đồ, workspace và bản nháp trong Mini App

Là thành viên nhóm phát triển,
tôi muốn biết Google Maps, công cụ build và bộ nhớ của Mini App có giới hạn gì,
để vỏ Mini App được dựng đúng một lần.

**Acceptance Criteria:**

**Given** một Mini App bản Development có nạp Maps JavaScript API qua `@googlemaps/js-api-loader`
**When** mở màn hình bản đồ trên điện thoại thật
**Then** kết quả ghi bản đồ hiện được hay không, và khóa giới hạn theo HTTP referrer có dùng được với origin của Mini App không
**And** kết quả ghi dung lượng gói app (phải dưới 10 MB) và file lớn nhất (phải dưới 3 MB) (S6)
**And** nếu không đạt, kết quả ghi phương án Leaflet 1.9.4 và việc phải báo GVHD vì lệch đơn đăng ký

**Given** `apps/mini-app` nằm trong workspace pnpm cùng một gói thử dùng React 19 do nhóm dựng tạm cho spike này (chưa có `apps/web`)
**When** chạy `zmp-cli` để chạy thử và deploy
**Then** kết quả ghi `zmp-cli` chạy được trong workspace hay phải đưa Mini App ra ngoài, và React 18 có sống chung repo với React 19 không (S7)
**And** gói thử được xóa sau spike, hoặc thay bằng `apps/web` thật ở Story 0.12

**Given** một bản nháp gồm chữ, vị trí và ảnh lưu bằng `nativeStorage`
**When** tắt hẳn rồi mở lại Mini App
**Then** kết quả ghi phần nào của bản nháp còn, phần nào mất (S8)

**Given** spike đã chạy xong
**When** nhóm đọc kết quả
**Then** file kết quả có thêm mục S6, S7, S8, và ghi S9 (`id` Zalo có đổi theo thời gian không) là không kiểm được bằng spike

**Yêu cầu:** S6, S7, S8, S9; AD-21, AD-24; M4, M6 (S6 cần một khóa Maps JavaScript API, tức cần tài khoản Google Cloud đã có tài khoản thanh toán). Cần: Story 0.1.
**Ghi chú 29/12/2026:** S6 với Google Maps chưa chạy và không chạy nữa. S6 kiểm lại bằng MapLibre ở Story 2.3.

### Story 0.4: Khung backend chạy được với PostgreSQL

Là người làm tính năng backend,
tôi muốn một dự án `apps/api` chạy được với DB thật, có dạng lỗi và cách đọc ghi thống nhất,
để tôi thêm module của mình mà không tự quyết các quy ước chung.

**Acceptance Criteria:**

**Given** repo vừa clone và Docker đang chạy
**When** chạy lệnh khởi động môi trường `local`
**Then** `api` và PostgreSQL 18 chạy bằng Docker Compose, và Flyway chạy xong migration đầu tiên
**And** dự án dùng Java 25, Spring Boot 4.1, Maven, với cây gói `core/`, `modules/`, `jobs/`, `integrations/` theo Structural Seed
**And** `open-in-view` tắt, Hibernate chỉ kiểm khớp schema, Flyway bật `out-of-order`, và kết nối DB có thời hạn chờ khóa (Conventions "Ghi dữ liệu", "Schema và migration")

**Given** backend đang chạy
**When** gọi `GET /api/v1/health`
**Then** nhận trạng thái của DB
**And** endpoint là controller thường trong `core`, nằm ngoài guard vai trò

**Given** một handler GET cố ghi vào DB
**When** request chạy
**Then** PostgreSQL từ chối lệnh ghi, vì bộ lọc của `core/db` bọc mọi GET và HEAD, trừ `/files` và `/health`, trong giao dịch chỉ-đọc
**And** có một test tích hợp chứng minh điều này (R1, việc 3)

**Given** một lỗi nghiệp vụ, một lỗi kiểm dữ liệu vào và một lỗi không lường trước
**When** backend trả lỗi
**Then** cả ba có thân lỗi dạng `ApiError` do `core/error` viết, có mã lỗi và danh sách `fields` khi cần
**And** `ProblemDetail` và trang `/error` mặc định của Spring đã tắt

**Given** một request có trường lạ trong JSON
**When** backend đọc request
**Then** request bị từ chối, vì `JsonMapper` chung dùng camelCase, thời gian ISO-8601 theo UTC, enum theo tên và từ chối trường lạ

**Given** client gọi Zalo, FCM hoặc dịch vụ bản đồ
**When** response có trường mà backend không khai
**Then** client đọc bằng một bản `JsonMapper` nới lỏng riêng, bỏ qua trường lạ, và không lỗi
**And** có một test đọc một response mẫu của Zalo có trường thừa; bản nới lỏng chỉ dùng cho các response của dịch vụ ngoài, không dùng cho request của client WRMS
**And** mọi client gọi ra ngoài có thời hạn kết nối và thời hạn đọc (AD-27 quy tắc 11)

**Given** test tích hợp của backend
**When** chạy `mvn verify`
**Then** test chạy trên PostgreSQL thật qua Testcontainers
**And** JVM và kết nối DB đặt múi giờ UTC

**Yêu cầu:** R1 (việc 3); AD-3, AD-25, AD-27; M1 (story viết theo mặc định của kiến trúc là Maven và Spring Data JPA; Story 0.5, 0.7, 0.8, 0.10, 0.11 cũng theo mặc định này, nên M1 phải chốt trước story này).
**Cần chốt:** Kiến trúc để trống gói gốc Java (Structural Seed ghi "(gói gốc)"). Nhóm chốt tên gói cùng lúc với M1, trước khi tạo dự án, vì đổi sau phải sửa mọi file; story không tự đặt tên.

### Story 0.5: Test kiến trúc và CI của backend

Là người sở hữu khung backend,
tôi muốn CI tự bắt các vi phạm quy tắc kiến trúc,
để năm người viết song song mà không ai lặng lẽ phá ranh giới giữa các gói.

**Acceptance Criteria:**

**Given** bộ test ArchUnit trong `apps/api`
**When** một module tính năng import một module tính năng khác, hoặc `core` import `modules` hay `integrations`
**Then** test kiến trúc thất bại (R1, việc 4)

**Given** bộ test ArchUnit
**When** một `@Entity` hoặc repository bị dùng ngoài gói của nơi ghi bảng, hoặc một controller trả về entity hay trả DTO của tiền tố khác
**Then** test kiến trúc thất bại (AD-27 quy tắc 1; AD-2 quy tắc 4)

**Given** bộ test ArchUnit
**When** hai DTO trùng tên, hoặc một DTO khai lồng trong lớp khác
**Then** test kiến trúc thất bại (Conventions "Git và CI")

**Given** bộ test ArchUnit
**When** `@Transactional` không phải kiểu `MANDATORY` đặt ngoài lớp use case, hoặc `@Transactional` đặt trên controller hay trên hàm `@Scheduled`
**Then** test kiến trúc thất bại (AD-27 quy tắc 4)
**And** `@Transactional` kiểu `MANDATORY` trên hàm ghi của `core` qua được test, để khớp Story 0.8

**Given** bộ test ArchUnit
**When** mã dùng `REQUIRES_NEW`, `noRollbackFor`, sự kiện ứng dụng của Spring, `@Async`, `@SoftDelete`, `@SQLRestriction`, `@Where`, `@Filter`, `@Version`, `cascade = REMOVE` hoặc `orphanRemoval`; hoặc dùng `LocalDateTime`, `Date`, `OffsetDateTime` trong entity, DTO hay hợp đồng AI
**Then** test kiến trúc thất bại (AD-27 quy tắc 3, 4, 9)

**Given** một file migration đặt tên sai dạng `V<yyyyMMddHHmm>__<mô_tả>.sql`
**When** CI chạy
**Then** bước kiểm tên migration thất bại

**Given** gốc repo
**When** CI chạy
**Then** CI thất bại nếu thiếu file `LICENSE` chứa văn bản AGPL-3.0 (AD-23 quy tắc 2)

**Given** một pull request vào nhánh chính
**When** CI chạy
**Then** CI build backend, chạy test đơn vị, test tích hợp và test kiến trúc
**And** pull request không gộp được khi có bước thất bại

**Yêu cầu:** R1 (việc 4); AD-2 (quy tắc 4), AD-23 (quy tắc 2), AD-27 (quy tắc 1, 3, 4, 9, 12); Conventions "Git và CI". Cần: Story 0.4.
**Cần chốt:** (1) Kiến trúc không nêu cách nhận ra "lớp use case" (AD-27 quy tắc 4 chỉ dùng tên gọi này). Story đang hiểu: lớp có tên kết thúc bằng `UseCase`; nhóm chốt trước khi viết test này, vì mọi epic đặt tên lớp theo quy tắc đó. (2) Kiến trúc không nêu cách test biết một DTO thuộc tiền tố nào. Story đang hiểu: theo tên, tức tên controller và tên DTO chứa tên đối tượng dùng (`Resident`, `Assignee`, `Officer`, `Admin`) như ví dụ ở Conventions "Tên trong code"; DTO của các tiền tố dùng chung không mang tên nào trong bốn tên đó.

### Story 0.6: Hợp đồng API sinh từ backend cho ba client

Là người làm tính năng ở client,
tôi muốn kiểu dữ liệu và hàm gọi API được sinh từ backend,
để client không tự khai kiểu và không lệch với backend.

**Acceptance Criteria:**

**Given** backend có ít nhất một endpoint mẫu với DTO, enum và mã lỗi
**When** chạy test sinh hợp đồng
**Then** file `contracts/openapi.json` được sinh ra và được commit
**And** trong file: enum là schema riêng, trường non-nullable là bắt buộc, giá trị vắng ghi là `null`, khóa được sắp xếp, mọi operation có response lỗi `ApiError`

**Given** `contracts/openapi.json` trong repo khác với bản vừa sinh từ code
**When** CI chạy
**Then** CI thất bại

**Given** JSON thật mà endpoint mẫu trả về
**When** chạy test so tên trường
**Then** mọi tên trường trong JSON thật khớp `contracts/openapi.json` (R1, việc 5)
**And** nếu springdoc đọc DTO bằng Jackson 2 gây lệch tên, cách xử lý được ghi lại

**Given** `contracts/openapi.json`
**When** chạy lệnh sinh client
**Then** `packages/api-client` được sinh bằng orval, gồm kiểu và hàm gọi qua adapter HTTP do vỏ client đăng ký, enum là kiểu hợp chuỗi
**And** client Dart được sinh vào `apps/mobile/lib/api/generated` bằng OpenAPI Generator; story này chỉ sinh mã và kiểm mã sinh khớp hợp đồng, việc biên dịch client Dart trong app thuộc Story 0.14

**Given** mã sinh của `packages/api-client` hoặc của client Dart bị sửa tay, hoặc lệch với `contracts/openapi.json`
**When** CI chạy
**Then** CI thất bại

**Yêu cầu:** R1 (việc 5); AD-1; R9. Cần: Story 0.4, Story 0.5 (CI). Story này tạo gốc workspace pnpm cho `packages/api-client` nếu Story 0.3 chưa để lại; vị trí của Mini App trong workspace theo kết quả S7.
**Cần chốt:** Công cụ sinh client Dart là giả định của kiến trúc (AD-1 quy tắc 4: OpenAPI Generator, generator `dart-dio`) và chưa có trong bảng Stack. Story làm theo giả định này; phiên bản của công cụ được ghim trong repo.

### Story 0.7: Phiên phía server, guard theo tiền tố và phạm vi dòng

Là người làm tính năng backend,
tôi muốn cơ chế phiên, kiểm vai trò và phạm vi dòng có sẵn trong `core`,
để mọi route tôi thêm tự được kiểm quyền theo một cách.

**Acceptance Criteria:**

**Given** bảng `user` tối thiểu (id, vai trò, thời điểm khóa, `zaloId`) và bảng `session`
**When** `core/auth` tạo một phiên cho một tài khoản
**Then** token là chuỗi ngẫu nhiên, DB chỉ lưu giá trị băm của token
**And** `user.zaloId` có chỉ mục duy nhất một phần (chỉ áp cho dòng có `zaloId`), tạo bằng Flyway (R1, việc 2)

**Given** một phiên hợp lệ
**When** tài khoản bị khóa hoặc phiên bị xóa
**Then** request kế tiếp dùng token đó nhận 401 ngay

**Given** một request từ web và một request từ Mini App hoặc mobile
**When** backend xác thực
**Then** web dùng cookie `HttpOnly`, `Secure`, `SameSite=Strict`; Mini App và mobile dùng `Authorization: Bearer`
**And** request không phải GET từ web thiếu header `X-Client` bị từ chối
**And** bộ lọc phiên được đăng ký trong chuỗi bảo mật, đứng trước bộ lọc chỉ-đọc của Story 0.4 (AD-27 quy tắc 5)

**Given** một tài khoản đăng nhập từ sai loại client so với vai trò của nó
**When** backend kiểm ánh xạ vai trò với client (`RESIDENT` với `mini_app`, `TASK_ASSIGNEE` với `mobile`, ba vai trò còn lại với `web`)
**Then** backend trả mã `WRONG_PLATFORM` kèm tên nền tảng đúng

**Given** guard toàn cục và một route mới chưa khai tiền tố
**When** chạy test liệt kê mọi route
**Then** test thất bại nếu có route không thuộc đúng một tiền tố trong `/resident`, `/assignee`, `/officer`, `/admin`, `/auth`, `/me`, `/config`, `/uploads`, `/files`, `/health`
**And** guard mặc định từ chối mọi route chưa được ánh xạ sang vai trò

**Given** một tài khoản `WARD_LEADER`
**When** gọi một route không phải GET hay HEAD dưới `/officer`, hoặc gọi bất kỳ route nào dưới `/admin`
**Then** backend trả 403

**Given** `core/scope`
**When** một truy vấn đọc của module ghép điều kiện phạm vi theo tiền tố và vai trò
**Then** dòng ngoài phạm vi không xuất hiện, và GET theo id ngoài phạm vi trả 404
**And** có mẫu test phạm vi để mỗi epic chép cho các GET của mình
**And** ở story này mẫu test chạy trên một bảng thử chỉ tạo trong test, vì chưa bảng nghiệp vụ nào có cột phạm vi

**Given** backend chạy ở môi trường `local`
**When** gọi `POST /api/v1/auth/dev-session` kèm một vai trò
**Then** backend tạo một tài khoản thử cho vai trò đó nếu chưa có và trả một phiên, để Story 0.12 đến 0.14 kiểm vỏ trước khi Epic 1 có đăng nhập thật
**And** phiên trả theo đúng loại client của vai trò: cookie cho ba vai trò dùng web, token `Bearer` cho `RESIDENT` và `TASK_ASSIGNEE` (AD-5 quy tắc 3)
**And** route này chỉ được đăng ký ở môi trường `local`; có một test khởi động ứng dụng với cấu hình không phải `local` và xác nhận route không tồn tại

**Yêu cầu:** R1 (việc 2); AD-2, AD-3, AD-4, AD-5; NFR-4, NFR-5. Bảng `user` do `modules/accounts` sở hữu; Epic 1 thêm các cột còn lại. Cần: Story 0.4. Tiêu chí trả 426 cho app dưới phiên bản tối thiểu nằm ở Story 0.9, vì giá trị này là một setting.
**Cần chốt:** (1) `user` là từ khóa dành riêng của PostgreSQL, trong khi kiến trúc đặt tên bảng là `user` (Structural Seed). Story đang hiểu: giữ tên `user` và luôn đặt trong ngoặc kép ở migration, entity và SQL đọc; phương án khác là đổi tên bảng và sửa kiến trúc. Nhóm chốt trước migration đầu tiên của bảng này. (2) Story 0.13 và 0.14 kiểm vỏ bằng "phiên thử", nhưng tài liệu không nêu phiên thử tạo bằng cách nào khi chưa có đăng nhập thật. Story đang hiểu: route `POST /auth/dev-session` chỉ có ở `local`, như tiêu chí trên; tài khoản thử được chèn thẳng, không ghi sự kiện `ACCOUNT` (AD-4 quy tắc 4 áp cho tài khoản thật, và `core/history` có từ Story 0.8); route không xuất hiện trong `contracts/openapi.json`, nên test sinh hợp đồng của Story 0.6 chạy với cấu hình không có route này. Nhóm xác nhận, vì một route đăng nhập không cần mật khẩu lọt lên `demo` là lỗ hổng.

### Story 0.8: Khung `core/lifecycle`, lịch sử và idempotency

Là chủ một epic nghiệp vụ,
tôi muốn khung lệnh lifecycle có sẵn khóa Nhóm, bảng chuyển trạng thái, ghi lịch sử và chống gửi trùng,
để tôi chỉ viết lệnh của epic mình theo một khuôn.

**Acceptance Criteria:**

**Given** bảng `report_group` tối thiểu (id, trạng thái) và một lệnh mẫu của `core/lifecycle`
**When** hai giao dịch cùng chạy lệnh trên một Nhóm
**Then** giao dịch thứ hai chờ khóa dòng của `lockGroups` rồi đọc lại trạng thái mới
**And** có một test tích hợp chứng minh điều này (R1, việc 1)
**And** khi lệnh nhận hai Nhóm, `lockGroups` khóa theo id tăng dần

**Given** ba máy trạng thái của PRD §4.1 (phản ánh, nhiệm vụ, Cờ nguy hại) khai trong một file bảng chuyển
**When** một lệnh yêu cầu một chuyển không có trong bảng
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một lệnh lifecycle chạy xong phần của mình
**When** lệnh kết thúc
**Then** lệnh gọi `settleGroup`, nơi duy nhất xét Received sang In Progress và In Progress sang Completed
**And** `assertGroupState(actor, id Nhóm hoặc id Phản ánh, các trạng thái cho phép)` có sẵn cho use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhóm. Ở story này nó chỉ kiểm trạng thái; phần kiểm `ownerOfficer` thêm ở Story 4.3, phần kiểm Người gửi thêm ở Story 5.7 (AD-25 quy tắc 3)
**And** ở story này `settleGroup` chỉ là khung: test xác nhận lệnh mẫu gọi nó; quy tắc Received sang In Progress viết ở Story 7.5 và điều kiện Completed viết ở Story 8.6, khi đã có bảng `task`

**Given** một hàm ghi của `core` được gọi khi không có giao dịch
**When** hàm chạy
**Then** hàm báo lỗi, vì mọi hàm ghi của `core` dùng lan truyền `MANDATORY`

**Given** bảng `history_event` và `core/history`
**When** một lệnh ghi sự kiện trong giao dịch của nó
**Then** sự kiện có loại, phạm vi (`CASE`, `CONFIG`, `ACCOUNT`), tác nhân (tài khoản, `SYSTEM` hoặc `AI`), thời điểm và payload là kiểu Java riêng
**And** trigger của DB từ chối mọi UPDATE và DELETE trên `history_event`

**Given** bảng `idempotency_key` và một lệnh mang header `Idempotency-Key`
**When** lệnh được gửi lần hai với cùng tài khoản, cùng lệnh, cùng khóa và cùng nội dung
**Then** backend trả lại kết quả của lần đầu và không tạo đối tượng mới
**And** cùng khóa nhưng khác nội dung trả 409 với mã `IDEMPOTENCY_KEY_REUSED`
**And** dòng khóa được chèn bằng `INSERT … ON CONFLICT DO NOTHING`, là lệnh đầu tiên của giao dịch

**Given** tài liệu khung trong repo
**When** chủ epic đọc
**Then** có danh sách tên lệnh của `core/lifecycle` kèm epic sở hữu từng lệnh, danh sách bước nội bộ dùng chung, quy tắc lệnh lifecycle không gọi lệnh lifecycle khác (AD-7 quy tắc 9), và quy trình gửi pull request cho người sở hữu khung duyệt

**Yêu cầu:** R1 (việc 1); R5; AD-7, AD-9, AD-19, AD-25; M2. Cần: Story 0.4, Story 0.7.

### Story 0.9: Cấu hình, dữ liệu mặc định, lịch làm việc và file ranh giới

Là người làm tính năng,
tôi muốn mọi giá trị cấu hình nằm đúng một nơi và đọc được qua một cổng,
để không ai viết cứng giá trị đang chờ phường trả lời.

**Acceptance Criteria:**

**Given** bảng `setting` và enum khóa setting trong `core/settings`
**When** DB có một khóa không có trong enum
**Then** ứng dụng không khởi động và báo tên khóa lạ

**Given** file mặc định trong `config/seed`
**When** backend khởi động trên DB trống, rồi khởi động lại
**Then** lần đầu các dòng mặc định được chèn và có một sự kiện `CONFIG` với tác nhân `SYSTEM`
**And** lần sau chỉ chèn dòng còn thiếu, không ghi đè giá trị Admin đã sửa
**And** dữ liệu mặc định không nạp bằng Flyway

**Given** một client đã đăng nhập
**When** gọi `GET /api/v1/config`
**Then** nhận phép chiếu cấu hình theo vai trò của mình, gồm file ranh giới
**And** response không chứa secret nào

**Given** backend được build từ một commit, và cấu hình triển khai có địa chỉ mã nguồn
**When** client của bất kỳ vai trò nào gọi `GET /api/v1/config`
**Then** phép chiếu có `sourceUrl` (lấy từ cấu hình triển khai) và `commit` (ghi lúc build)
**And** ở mọi môi trường trừ `local`, thiếu địa chỉ mã nguồn trong cấu hình thì backend không khởi động

**Given** setting phiên bản tối thiểu của app mobile
**When** một app mobile gửi `X-App-Version` thấp hơn giá trị đó và gọi bất kỳ route nào, trừ `/files` và `/health` (hai route này không mang `X-App-Version`)
**Then** backend trả 426 với mã `APP_VERSION_TOO_OLD` (AD-1 quy tắc 6)

**Given** `core/calendar` và lịch ngày làm việc trong cấu hình
**When** cộng 10 ngày làm việc vào một thời điểm
**Then** kết quả bỏ qua ngày nghỉ và tính theo múi giờ `Asia/Ho_Chi_Minh`
**And** có bảng test cho các trường hợp qua cuối tuần và qua ngày nghỉ

**Given** `config/boundary.geojson`
**When** CI chạy bước kiểm file ranh giới
**Then** CI thất bại nếu file không phải FeatureCollection có đúng ba feature mã `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, hoặc nếu các vùng chồng nhau

**Given** một tọa độ và file ranh giới
**When** backend gán Khu vực
**Then** tọa độ trong ranh giới nhận đúng một mã Khu vực, tọa độ trên cạnh chung nhận mã đứng trước theo thứ tự chữ cái, tọa độ ngoài ranh giới bị báo là ngoài phường

**Given** nhóm đã dựng `config/boundary.geojson` thật từ dữ liệu mở cho ba Khu vực
**When** kiểm file trong repo
**Then** file có mặt, kèm một ghi chú nguồn dữ liệu cạnh nó, và đã được so bằng mắt với bản đồ hành chính
**And** file qua được bước kiểm của CI ở tiêu chí trên, và một điểm thử trong mỗi Khu vực và một điểm thử ngoài phường cho đúng kết quả gán Khu vực

**Yêu cầu:** AD-1 (quy tắc 6), AD-16, AD-17, AD-23 (quy tắc 2); quyết định 20. File ranh giới do nhóm dựng từ dữ liệu mở. Cần: Story 0.5 (CI), Story 0.7 (phiên và guard), Story 0.8 (`core/history` cho sự kiện `CONFIG`).

### Story 0.10: Tải ảnh lên và tải ảnh xuống có chữ ký

Là người làm tính năng có ảnh,
tôi muốn một đường tải lên và một đường tải xuống dùng chung,
để mọi ảnh trong hệ thống được kiểm, bỏ metadata và bảo vệ theo một cách.

**Acceptance Criteria:**

**Given** một phiên hợp lệ và một file ảnh
**When** gọi `POST /api/v1/uploads` với ảnh trong phần `file`
**Then** backend kiểm loại file bằng nội dung, kiểm dung lượng và số điểm ảnh theo setting, mã hóa lại ảnh, lưu vào kho riêng tư dưới khóa ngẫu nhiên, và trả `uploadId`
**And** file không phải ảnh hoặc vượt giới hạn bị từ chối với mã lỗi rõ, gồm 413 khi quá dung lượng

**Given** một ảnh JPEG bị xoay theo EXIF và có tọa độ GPS trong metadata
**When** backend mã hóa lại
**Then** ảnh lưu ra đúng chiều và không còn metadata nào (R1, việc 6)

**Given** một upload thành công
**When** kiểm DB
**Then** bảng `image` (`core/storage`) có một dòng gồm khóa file, người tải, nguồn, thời điểm chụp, `lat`, `lng`, thời điểm nhận (`receivedAt`, do backend ghi), `hiddenAt` và `purgeAfter` (hai cột này để trống, Epic 11 dùng), và `cleanedAt` (để trống; tác vụ dọn của Story 0.11 ghi)
**And** `POST /uploads` nhận thêm `source` (`CAMERA`, `WEB_CAPTURE` hoặc `LIBRARY`, bắt buộc), `capturedAt`, `lat`, `lng` (tùy chọn); `source` thiếu hoặc ngoài danh sách bị 400 kèm lỗi theo trường
**And** liên kết ảnh với đối tượng (Phản ánh, Nhiệm vụ) do story của lệnh gắn ảnh thêm; story này chưa có cột gắn

**Given** một `uploadId` có `cleanedAt` khác rỗng (đặt trong test)
**When** một lệnh gọi hàm kiểm `uploadId` của `core/storage` với `uploadId` này
**Then** lệnh nhận mã `UPLOAD_EXPIRED`
**And** hàm này từ chối `uploadId` không do chính người gọi tải lên; ở story này kiểm bằng cách gọi thẳng hàm, vì chưa lệnh nghiệp vụ nào gắn ảnh

**Given** một dòng `image` tạo trong test và hàm cấp URL của `core/storage`
**When** một schema đầu ra gọi hàm này cho ảnh đó
**Then** URL là đường dẫn tương đối `/files/:id` kèm hạn và chữ ký HMAC, sống ngắn theo setting
**And** `GET /files/:id` với chữ ký sai hoặc quá hạn bị từ chối
**And** ảnh đang ẩn hoặc bị loại chỉ tải được bằng URL có cờ mở lại
**And** việc chỉ cấp URL cho ảnh đã gắn vào đối tượng mà người xem thấy được theo phạm vi dòng (AD-14 quy tắc 6) thuộc story của từng schema đầu ra, vì story này chưa có cột gắn

**Given** một tài khoản gọi `/uploads` vượt giới hạn tần suất hoặc vượt hạn mức ảnh mỗi ngày
**When** gọi tiếp
**Then** backend từ chối với mã lỗi giới hạn tần suất

**Yêu cầu:** R1 (việc 6); AD-14, AD-15; NFR-5. Bảng mới: `image` (`core/storage`). Tác vụ dọn ảnh chưa gắn là tiêu chí của Story 0.11. Cần: Story 0.7 (phiên), Story 0.9 (setting giới hạn ảnh, hạn mức và hạn của URL).

### Story 0.11: Khung thông báo, tác vụ nền và đẩy FCM

Là người làm tính năng,
tôi muốn một cách chèn thông báo và một khung tác vụ quét dùng chung,
để lệnh của tôi báo đúng người và việc theo thời gian chạy một cơ chế.

**Acceptance Criteria:**

**Given** bảng `notification` và `core/notification`
**When** một lệnh chèn thông báo trong giao dịch của nó
**Then** dòng chỉ chứa loại (enum), id đối tượng, tham số có kiểu và người nhận; không chứa câu chữ
**And** một lần chạy lệnh sinh nhiều nhất một dòng cho mỗi cặp người nhận và loại
**And** enum loại thông báo nằm trong `core/notification`; story của lệnh nào chèn thông báo thì tự thêm giá trị enum của loại đó, câu chữ thuộc Epic 9

**Given** khung `jobs/` và một tác vụ mẫu
**When** hai bản của tác vụ cùng chạy
**Then** chỉ một bản nhận được việc, nhờ `pg_try_advisory_xact_lock`
**And** mỗi lần chạy ghi một dòng `job_run`, và xử lý tối đa số mục trong setting

**Given** một tác vụ cần gọi dịch vụ ngoài
**When** tác vụ chạy
**Then** lời gọi ra ngoài nằm ngoài giao dịch: nhận việc trong một giao dịch, gọi ra ngoài, rồi ghi kết quả trong giao dịch khác

**Given** bảng `device_token`, khóa dịch vụ FCM trong secret, và một thiết bị Android thử có token FCM; token lấy bằng vỏ của Story 0.14 nếu đã có, nếu chưa thì bằng một app thử tối thiểu gắn với cùng dự án Firebase, và dòng `device_token` chèn tay cho lần thử
**When** tác vụ đẩy thông báo chạy với một dòng thông báo chưa đẩy
**Then** thiết bị nhận được thông báo qua FCM HTTP v1 (R1, việc 7)
**And** tác vụ chỉ đẩy tới các `device_token` của đúng người nhận của dòng thông báo
**And** `pushedAt` chỉ được ghi sau khi gửi xong
**And** token mà FCM báo hết hiệu lực bị xóa

**Given** khung `jobs/` và tác vụ dọn ảnh chưa gắn, làm tác vụ mẫu đầu tiên
**When** một `uploadId` chưa gắn vào đối tượng nào quá thời hạn dọn trong setting
**Then** tác vụ xóa file và ghi `cleanedAt` trên dòng `image`; ở story này mọi dòng `image` đều chưa gắn vào đối tượng nào
**And** lệnh dùng `uploadId` này về sau nhận mã `UPLOAD_EXPIRED` (Story 0.10)

**Given** backend đang chạy
**When** gọi `GET /api/v1/health`
**Then** response có thêm lần chạy gần nhất của từng tác vụ

**Yêu cầu:** R1 (việc 7); AD-10, AD-13; NFR-6; M6 (cần tài khoản Firebase). Cần: Story 0.9 (setting), Story 0.10 (bảng `image`). Payload đẩy hoàn chỉnh và mở tới Nhiệm vụ thuộc Story 9.7.

### Story 0.12: Vỏ web cho Cán bộ phường, Lãnh đạo và Admin

Là người làm màn hình web,
tôi muốn một vỏ web có sẵn lớp gọi API, định tuyến theo vai trò và xử lý lỗi chung,
để tôi chỉ thêm màn hình của epic mình.

**Acceptance Criteria:**

**Given** `apps/web` dựng bằng React 19.3, Vite 8, React Router 8, Ant Design 6, TanStack Query 5
**When** mở web ở môi trường `local`
**Then** web gọi được backend qua `packages/api-client`, với adapter HTTP gắn header `X-Client: web`
**And** không file nào trong `apps/web` tự khai kiểu của API

**Given** một request nhận 401
**When** vỏ xử lý
**Then** người dùng được đưa về màn hình đăng nhập
**And** lỗi `ApiError` hiển thị theo một cách chung, gồm lỗi theo trường

**Given** khung định tuyến
**When** người làm tính năng thêm một màn hình cho một vai trò
**Then** có chỗ khai màn hình theo vai trò `ADMIN`, `WARD_OFFICER`, `WARD_LEADER`, và có bố cục chung với menu, vùng thông báo và vùng dành cho dải Cảnh báo đỏ
**And** giao diện tiếng Việt, dùng được từ chiều rộng 1366 px trên Chrome và Edge

**Given** một pull request sửa `apps/web`
**When** CI chạy
**Then** CI chạy lint, kiểm kiểu và test của web
**And** file khóa phiên bản của workspace pnpm được commit (Conventions "Git và CI")

**Given** vỏ web có hàm `uploadImage(file, source)` tự viết, không dùng hàm sinh
**When** gọi hàm với một file
**Then** hàm gửi `POST /uploads` dạng multipart, một file mỗi request, kèm header của vỏ, và trả `uploadId`
**And** web truyền `source` là `WEB_CAPTURE` hoặc `LIBRARY`

**Given** phép chiếu `/config` có `sourceUrl` và `commit`
**When** người dùng mở mục "Giới thiệu" của vỏ
**Then** thấy liên kết "Mã nguồn (AGPL-3.0)" mở `sourceUrl`, kèm mã commit đang chạy
**And** liên kết và commit đọc từ `/config`, không viết cứng trong client

**Yêu cầu:** AD-1, AD-5, AD-23 (quy tắc 2); NFR-7. Màn hình đăng nhập thật thuộc Epic 1. Cần: Story 0.6 (`packages/api-client`), Story 0.7 (phiên thử để kiểm vỏ), Story 0.9 (`sourceUrl`, `commit`).

### Story 0.13: Vỏ Zalo Mini App cho Người dân

Là người làm màn hình Mini App,
tôi muốn một vỏ Mini App đã cô lập phần Zalo và có sẵn lớp gọi API,
để kết quả spike chỉ ảnh hưởng một thư mục.

**Acceptance Criteria:**

**Given** `apps/mini-app` dựng bằng `zmp-cli` 4, React 18.2, Vite 5.4, zmp-ui 1.11
**When** chạy Mini App bản Development trên điện thoại
**Then** Mini App gọi được backend với `Authorization: Bearer` và header `X-Client: mini_app`
**And** kiểu của API lấy từ `packages/api-client`, hoặc sinh từ `contracts/openapi.json` của cùng commit nếu Story 0.3 kết luận phải tách Mini App khỏi workspace

**Given** mã nguồn của Mini App
**When** tìm lời gọi `zmp-sdk`
**Then** mọi lời gọi nằm trong `apps/mini-app/src/zalo`
**And** có một bước kiểm trong CI báo lỗi khi `zmp-sdk` được import ngoài thư mục đó

**Given** token phiên lưu bằng `nativeStorage`
**When** token mất hoặc backend trả 401
**Then** vỏ gọi lại luồng đăng nhập ngầm thay vì hiện màn hình đăng nhập
**And** phần đăng nhập thật (`POST /auth/zalo`) nối vào ở Story 1.8; vỏ kiểm bằng phiên thử của Story 0.7

**Given** vỏ có hàm `uploadImage(file, source)` tự viết, không dùng hàm sinh
**When** gọi hàm với một ảnh theo phương án S1
**Then** hàm gửi `POST /uploads` dạng multipart, một file mỗi request, kèm header của vỏ, và trả `uploadId`

**Given** khung hàng đợi gửi lại của vỏ
**When** một lệnh mang `Idempotency-Key` thất bại vì mất mạng
**Then** lệnh được giữ lại trên máy và gửi lại được với cùng khóa, ảnh được tải trước rồi mới gửi lệnh
**And** phần nào của bản nháp sống qua khởi động lại theo đúng kết quả S8

**Given** bản build của Mini App
**When** CI chạy
**Then** CI chạy lint, kiểm kiểu, test, và báo lỗi khi gói vượt 10 MB hoặc một file vượt 3 MB
**And** CI không tự deploy Mini App

**Given** phép chiếu `/config` có `sourceUrl` và `commit`
**When** người dùng mở mục "Giới thiệu" của vỏ
**Then** thấy liên kết "Mã nguồn (AGPL-3.0)" mở `sourceUrl`, kèm mã commit đang chạy
**And** liên kết và commit đọc từ `/config`, không viết cứng trong client
**And** lời gọi mở liên kết ngoài nằm trong `apps/mini-app/src/zalo` (AD-24)

**Yêu cầu:** AD-1, AD-5, AD-19, AD-23 (quy tắc 2), AD-24; NFR-7, NFR-10; R2; M6 (Zalo App). Cần: kết quả của Story 0.1 đến 0.3; Story 0.6; Story 0.7 (phiên thử); Story 0.9 (`sourceUrl`, `commit`).
**Cần chốt:** Phiên thử chỉ có ở `local` (Story 0.7). Nếu Story 0.1 kết luận điện thoại chỉ gọi được backend qua máy chủ `demo` (S3), các tiêu chí cần phiên của story này kiểm trên máy dev, và phần trên điện thoại chờ đăng nhập thật ở Story 1.8. Nhóm xác nhận cách kiểm này sau khi có kết quả S3.

### Story 0.14: Vỏ app mobile Flutter cho Cán bộ phòng ban

Là người làm màn hình app mobile,
tôi muốn một vỏ Flutter có sẵn lớp gọi API, lưu token an toàn và nhận thông báo đẩy,
để tôi chỉ thêm màn hình Nhiệm vụ.

**Acceptance Criteria:**

**Given** `apps/mobile` dựng bằng Flutter 3.50, bản Flutter được ghim trong repo
**When** chạy app trên máy Android
**Then** app gọi được backend qua client Dart sinh ở `lib/api/generated`, với `Authorization: Bearer`, `X-Client: mobile` và `X-App-Version`
**And** token phiên lưu bằng `flutter_secure_storage`

**Given** backend trả 426 với mã `APP_VERSION_TOO_OLD`
**When** vỏ xử lý
**Then** app hiện màn hình yêu cầu cập nhật và không cho thao tác tiếp
**And** giá trị enum lạ từ backend được coi là `UNKNOWN`, không làm app lỗi

**Given** app đã có phiên
**When** app lấy token FCM bằng `FirebaseMessaging.instance.getToken()`
**Then** vỏ giữ token và gọi một chỗ đăng ký token; route và lệnh ghi `device_token` thuộc Story 1.6, vỏ kiểm bằng chỗ gọi giả
**And** phần đăng nhập thật nối vào ở Story 1.6; vỏ kiểm bằng phiên thử của Story 0.7
**And** khi nhận một thông báo đẩy, vỏ bỏ thông báo trùng theo id và có chỗ để mở tới đối tượng liên quan

**Given** khung hàng đợi gửi lại của vỏ
**When** một lệnh mang `Idempotency-Key` thất bại vì mất mạng
**Then** lệnh được giữ lại trên máy và gửi lại được với cùng khóa

**Given** vỏ có hàm `uploadImage` tự viết bằng Dart, không dùng hàm sinh
**When** gọi hàm với một ảnh
**Then** hàm gửi `POST /uploads` dạng multipart, một file mỗi request, kèm header của vỏ, và trả `uploadId`

**Given** một pull request sửa `apps/mobile`
**When** CI chạy
**Then** CI chạy `flutter analyze`, `flutter test`, và kiểm client Dart khớp `contracts/openapi.json`
**And** `flutter build apk` tạo được APK cài tay
**And** `pubspec.lock` được commit (Conventions "Git và CI")

**Given** phép chiếu `/config` có `sourceUrl` và `commit`
**When** người dùng mở mục "Giới thiệu" của vỏ
**Then** thấy liên kết "Mã nguồn (AGPL-3.0)" mở `sourceUrl`, kèm mã commit đang chạy
**And** liên kết và commit đọc từ `/config`, không viết cứng trong client

**Yêu cầu:** AD-1, AD-5, AD-10, AD-19, AD-23 (quy tắc 2); NFR-7; A1 đến A7; R2; M6 (cần dự án Firebase và file cấu hình Android của nó để lấy token FCM). Android trước; không dùng API chỉ có ở Android trong mã nghiệp vụ. Cần: Story 0.6 (client Dart), Story 0.7 (phiên thử), Story 0.9 (tiêu chí 426; `sourceUrl`, `commit`).
**Cần chốt:** `applicationId` của app Android chưa ghi ở tài liệu nào. Nhóm chốt cùng lúc đăng ký app trên Firebase (M6), vì hai giá trị phải trùng nhau; story không tự đặt.

### Story 0.15: Khung AI Module và hợp đồng giữa backend với AI

Là người làm phần phân tích tự động,
tôi muốn AI Module và backend nói chung một hợp đồng được kiểm ở cả hai phía,
để Epic 3 thay phần giả bằng model thật mà không đổi giao tiếp.

**Acceptance Criteria:**

**Given** `services/ai` dựng bằng Python 3.14, FastAPI và Pydantic 2, với thư mục `app/`, `pipelines/`, `eval/` và file `MODELS.md`
**When** gọi `POST /v1/analyze` với một request hợp lệ
**Then** AI Module trả một response giả đúng schema: theo ảnh có cờ sàng lọc, nhãn kèm độ tin cậy, dấu vân tay kèm phiên bản; theo Phản ánh có Mức gợi ý kèm loại rác và nhiều nhất một Nhóm đích; kèm phiên bản model và thời gian xử lý
**And** `GET /health` của AI Module trả trạng thái

**Given** bộ fixture JSON trong `contracts/ai-fixtures`, có đủ mọi trường tùy chọn
**When** chạy test của backend (`integrations/ai`) và test của `services/ai`
**Then** cả hai phía đọc và ghi được cùng các fixture, ở chế độ chặt: trường lạ là lỗi
**And** CI chạy test fixture ở cả hai phía

**Given** môi trường `local` chạy bằng Docker Compose
**When** kiểm mạng
**Then** AI Module chỉ nghe mạng nội bộ của Compose, không có cổng mở ra ngoài
**And** `GET /api/v1/health` của backend có thêm trạng thái AI Module

**Given** mã của `services/ai`
**When** tìm import của `ultralytics`
**Then** chỉ có trong `services/ai/pipelines`
**And** `MODELS.md` có mục giấy phép cho từng model và dataset dự kiến

**Yêu cầu:** AD-1, AD-11, AD-22, AD-23; NFR-8. Model thật thuộc Epic 3. Tên trường của request và response do story này đặt trong fixture; Epic 3 sửa được bằng cách sửa fixture và lớp ở cả hai phía trong cùng pull request. Cần: Story 0.4.

### Story 0.16: Môi trường demo, triển khai và sao lưu

Là thành viên nhóm phát triển,
tôi muốn một môi trường `demo` có HTTPS, triển khai bằng một lệnh và có sao lưu,
để nhóm thử trên điện thoại thật và dùng nó cho buổi bảo vệ.

**Acceptance Criteria:**

**Given** một VPS tại Việt Nam và một tên miền đã chốt theo M3
**When** chạy script triển khai trong `deploy/` từ nhánh chính
**Then** Caddy phục vụ web ở `/` và backend ở `/api` qua HTTPS, cùng `api`, `ai`, PostgreSQL và kho ảnh chạy bằng Docker Compose
**And** chỉ cổng 443 mở ra ngoài; AI Module, PostgreSQL và kho ảnh chỉ nghe mạng nội bộ

**Given** script triển khai trong `deploy/`
**When** chạy với một commit
**Then** script dừng với mã lỗi nếu commit chưa có trên `origin/main`, và ghi commit vào cấu hình chạy để `/config` trả về
**And** khi `services/ai` phụ thuộc `ultralytics`, script dừng với mã lỗi nếu repo chưa công khai (AD-23 quy tắc 2)
**And** APK và bản Mini App dùng cho `demo` dựng từ cùng commit đang chạy trên máy chủ

**Given** thư mục `deploy/`
**When** kiểm repo
**Then** có một file ghi ba tài khoản nền tảng của `demo` (Zalo App, dự án Google Cloud, dự án Firebase), vai trò của người giữ (chủ, quản trị, thanh toán) theo AD-26 quy tắc 6, không ghi email hay số điện thoại
**And** nếu dự án Google Cloud có bật thanh toán, file ghi ngày đặt ngân sách và cảnh báo chi phí (sửa 29/12/2026: Google Cloud nay chỉ phục vụ Firebase)

**Given** backend chạy sau Caddy
**When** gọi trực tiếp backend với header `X-Forwarded-For` giả, và kiểm Caddyfile
**Then** backend chỉ tin header chuyển tiếp từ địa chỉ của Caddy, header giả bị bỏ qua
**And** Caddyfile không có đường dẫn nào tới thư mục kho ảnh; ảnh chỉ ra qua `/files`

**Given** cấu hình triển khai
**When** kiểm repo
**Then** repo không chứa secret nào; `deploy/` có danh sách tên secret cần có
**And** CORS chỉ cho origin của Mini App theo kết quả S5, không bật credentials

**Given** backend đang chạy ở `demo`
**When** đọc log
**Then** log là JSON ra stdout, có id request, không có mô tả, số điện thoại, tọa độ, token hay query của `/files`
**And** endpoint tài liệu của springdoc tắt ngoài `local`

**Given** script sao lưu trong `deploy/`
**When** script chạy hằng ngày
**Then** có một bản dump PostgreSQL và một bản chụp kho ảnh, được mã hóa, đặt ngoài máy chủ, giữ đúng 14 ngày
**And** script kết thúc với mã lỗi khi sao lưu hỏng

**Given** một bản sao lưu
**When** nhóm chạy thử khôi phục theo script
**Then** DB và kho ảnh được nạp lại, và kết quả lần chạy thử được ghi lại trong repo

**Given** Mini App bản Development và APK của app mobile
**When** trỏ về môi trường `demo`
**Then** cả hai gọi được backend từ điện thoại thật

**Yêu cầu:** AD-15, AD-22, AD-23 (quy tắc 2), AD-26 (quy tắc 6); NFR-3, NFR-5, NFR-11; M3. Môi trường `pilot` nằm ngoài phạm vi v1. Cần: Story 0.1 (kết quả S5 cho CORS), Story 0.4, Story 0.12 đến 0.15 (các thành phần được triển khai).
**Cần chốt:** M3 đã chốt VPS tại Việt Nam (27/11/2026); còn mở nhà cung cấp, cấu hình, tên miền và hai người giữ khóa sao lưu. Chưa tài liệu nào nêu bản sao lưu đặt ở đâu ngoài máy chủ. Story đang hiểu: nơi đặt là một tham số của script sao lưu, nhóm chốt giá trị cùng M3; công cụ mã hóa do người làm story chọn và ghi trong `deploy/`.

### Story 0.17: Dữ liệu mẫu và tài khoản đóng vai cho buổi bảo vệ

Là thành viên nhóm phát triển,
tôi muốn nạp một bộ dữ liệu mẫu và tài khoản đóng vai vào môi trường `demo` bằng một lệnh,
để nhóm diễn lại được các hành trình UJ-1 đến UJ-10 trước hội đồng.

**Acceptance Criteria:**

**Given** môi trường `demo` vừa triển khai
**When** chạy lệnh nạp dữ liệu mẫu
**Then** có tài khoản đóng vai cho Admin, Cán bộ phường, Lãnh đạo và Cán bộ phòng ban của từng Đơn vị xử lý ở chế độ trong hệ thống
**And** có các Nhóm phản ánh mẫu ở mỗi trạng thái, gồm một Nhóm nhiều Phản ánh, một Nhóm có Cờ nguy hại và một Nhóm có Nhiệm vụ quá hạn

**Given** dữ liệu mẫu
**When** kiểm nguồn dữ liệu
**Then** không có dữ liệu thật của người dân; ảnh mẫu do nhóm tự chụp hoặc có giấy phép dùng được
**And** dữ liệu được tạo qua use case của hệ thống, không chèn thẳng vào bảng của `core/lifecycle`

**Given** môi trường `demo` đã có dữ liệu
**When** chạy lại lệnh nạp
**Then** lệnh không tạo dữ liệu trùng

**Yêu cầu:** AD-26; PRD §2.1. Cần: Epic 1 đến 12; tài khoản Người dân demo phải là Developer hoặc Admin của Mini App, ghi trong tài liệu việc cần làm trên trang Zalo. **Làm ở đợt cuối**, sau khi các epic nghiệp vụ có use case tương ứng; đây là story duy nhất của Epic 0 không nằm trong sprint đầu.

## Epic 1: Tài khoản, danh mục và Đơn vị xử lý

Người dân đăng ký bằng tài khoản Zalo. Cán bộ đăng nhập đúng nền tảng của mình. Admin tạo và khóa tài khoản cán bộ, quản lý Lĩnh vực, Loại phản ánh và Đơn vị xử lý. Sau epic này hệ thống có đủ người dùng và danh mục để nhận phản ánh.

Epic này phủ FR-1 đến FR-5 và phần mật khẩu, khóa đăng nhập, thời hạn phiên của NFR-5. Nơi ghi: `user` thuộc `modules/accounts`; `domain`, `category`, `unit` thuộc `modules/catalog`; `credential`, `session` thuộc `core/auth`. Thay đổi trong `core/auth` gửi pull request cho người sở hữu `core`. Bộ quy tắc phân luồng mặc định thuộc Epic 12. Việc Admin thấy số Nhóm đang mở khi khóa một Cán bộ phường: truy vấn thuộc Epic 4 (FR-18), Story 1.5 chỉ hiển thị. Màn hình Admin sửa setting (Story 1.13) không có FR riêng.

### Story 1.1: Nạp danh mục và Đơn vị xử lý mặc định

Là cán bộ UBND phường nhận bàn giao hệ thống,
tôi muốn hệ thống vừa cài đã có Lĩnh vực, Loại phản ánh và Đơn vị xử lý mặc định,
để Người dân chọn được Loại khi gửi và Admin quản trị tiếp từ dữ liệu có sẵn.

**Acceptance Criteria:**

**Given** DB trống và `config/seed` có 5 Lĩnh vực, 16 Loại phản ánh
**When** backend khởi động
**Then** bảng `domain` có đúng 5 Lĩnh vực môi trường sống, mỗi Lĩnh vực có một mã cố định và tên hiển thị là tên đầy đủ ở PRD §4
**And** bảng `category` có đúng 16 Loại phản ánh theo §3 của `de-xuat-phan-luong-2026-10-29.md`, mỗi Loại có một mã cố định và thuộc đúng một Lĩnh vực
**And** không có Lĩnh vực nào về vỉa hè, đường, đèn chiếu sáng

**Given** DB trống và `config/seed` có 5 Đơn vị xử lý
**When** backend khởi động
**Then** bảng `unit` có 5 đơn vị với mã `KTHTDT`, `VHXH`, `TTCU`, `TYT`, `CA`, mỗi đơn vị có mã, tên, loại và chế độ
**And** `KTHTDT`, `VHXH`, `TTCU`, `TYT` ở chế độ `IN_SYSTEM`; `CA` (Công an phường) ở chế độ `EXTERNAL`
**And** không có cơ quan cấp thành phố nào trong dữ liệu mặc định

**Given** DB đã có dữ liệu mặc định, trong đó một dòng `domain`, `category` hoặc `unit` đã bị sửa tên hoặc đã có `hiddenAt`
**When** backend khởi động lại
**Then** `modules/catalog` chỉ chèn dòng còn thiếu, không ghi đè dòng đã sửa và không xóa `hiddenAt` của dòng đã ẩn
**And** dòng đã có được nhận ra theo mã, không theo tên: dòng đã bị sửa tên không bị chèn lại
**And** lần nạp có chèn dòng ghi một sự kiện `CONFIG` với tác nhân `SYSTEM`
**And** dữ liệu mặc định không nạp bằng Flyway

**Given** cấu hình triển khai có mã Lĩnh vực thí điểm
**When** backend khởi động
**Then** mã đó trỏ tới Lĩnh vực Rác và vệ sinh môi trường
**And** nếu mã không khớp Lĩnh vực nào trong DB thì ứng dụng không khởi động và báo tên cấu hình sai

**Given** một phiên của tài khoản `RESIDENT`
**When** gọi `GET /api/v1/resident/categories`
**Then** nhận 5 Lĩnh vực kèm các Loại phản ánh của từng Lĩnh vực, và dấu cho biết Lĩnh vực nào là Lĩnh vực thí điểm
**And** tài khoản vai trò khác gọi route này nhận 403; request không có phiên nhận 401

**Yêu cầu:** FR-4, FR-5 (dữ liệu mặc định); NFR-5; AD-4, AD-8, AD-16, AD-27. Bảng mới: `domain`, `category`, `unit` (`modules/catalog`), mỗi bảng có cột mã duy nhất và cột `hiddenAt` (để trống khi nạp; Story 1.11 và 1.12 dùng). `GET /resident/categories` là route Epic 2 dùng cho màn hình gửi; chỉ trả dòng chưa ẩn.
**Cần chốt:** (1) Tài liệu chưa đặt mã cho 5 Lĩnh vực và 16 Loại phản ánh; story tự đặt mã trong `config/seed`. Loại phản ánh cần mã vì Admin đổi được tên Loại (Story 1.11), còn bộ quy tắc phân luồng mặc định (Story 12.1) nêu Loại cụ thể bằng tên; Story 12.1 chưa ghi quy tắc trỏ tới Loại bằng gì, nhóm chốt trỏ bằng mã này. Story đang hiểu: Loại do Admin thêm ở Story 1.11 nhận mã do backend tự sinh, Admin không nhập. (2) PRD FR-5 không ghi loại của từng đơn vị mặc định; story đặt hai Phòng là phòng chuyên môn, Trung tâm Cung ứng dịch vụ sự nghiệp công và Trạm Y tế là đơn vị sự nghiệp, Công an phường là ngoài UBND.

### Story 1.2: Tạo Admin đầu tiên khi cài hệ thống

Là cán bộ UBND phường nhận bàn giao hệ thống,
tôi muốn hệ thống vừa cài đã có một tài khoản Admin,
để tôi đăng nhập và quản trị ngay mà không ai phải chèn dữ liệu bằng tay.

**Acceptance Criteria:**

**Given** DB chưa có tài khoản `ADMIN` nào và cấu hình triển khai có tên đăng nhập và mật khẩu ban đầu của Admin đầu tiên
**When** backend khởi động
**Then** `modules/accounts` tạo một tài khoản vai trò `ADMIN`, mật khẩu lưu dạng băm Argon2 trong `credential`, cờ phải đổi mật khẩu được bật
**And** có một sự kiện `ACCOUNT` với tác nhân `SYSTEM`
**And** mật khẩu ban đầu không xuất hiện trong log, trong sự kiện lịch sử và trong repo

**Given** DB đã có ít nhất một tài khoản `ADMIN`
**When** backend khởi động lại
**Then** không có tài khoản nào được tạo thêm và không mật khẩu nào bị đặt lại

**Given** DB chưa có tài khoản `ADMIN` nào và cấu hình triển khai thiếu thông tin Admin đầu tiên
**When** backend khởi động
**Then** ứng dụng không khởi động và báo tên cấu hình còn thiếu

**Yêu cầu:** FR-3 (Admin đầu tiên); NFR-5; AD-4, AD-8, AD-27. Bảng mới: `credential` (`core/auth`); thêm cột tên đăng nhập và họ tên vào `user` (`modules/accounts`). Việc đăng nhập bằng tài khoản này thuộc Story 1.3.

### Story 1.3: Đăng nhập và đăng xuất trên web

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn đăng nhập web bằng tài khoản và mật khẩu, và đăng xuất khi xong việc,
để chỉ tôi dùng được quyền của tài khoản mình.

**Acceptance Criteria:**

**Given** một tài khoản `ADMIN`, `WARD_OFFICER` hoặc `WARD_LEADER` không bị khóa
**When** người dùng nhập đúng tên đăng nhập và mật khẩu ở màn hình đăng nhập của web (`POST /api/v1/auth/login`)
**Then** backend tạo phiên và đặt cookie `HttpOnly`, `Secure`, `SameSite=Strict`
**And** web mở trang đầu theo vai trò của tài khoản
**And** `GET /api/v1/me` trả id, họ tên, vai trò và cờ phải đổi mật khẩu của chính tài khoản đang đăng nhập

**Given** một tên đăng nhập không tồn tại, hoặc mật khẩu sai
**When** gửi đăng nhập
**Then** backend trả 401 với cùng một thông báo cho cả hai trường hợp và không tạo phiên
**And** với tài khoản có thật, bộ đếm lần sai tăng bằng một lệnh UPDATE nguyên tử, và giá trị này còn lại sau khi request thất bại

**Given** một tài khoản đã nhập sai mật khẩu 5 lần liên tiếp
**When** đăng nhập lại trong 15 phút kế tiếp, kể cả với mật khẩu đúng
**Then** backend từ chối với 429 và mã `LOGIN_LOCKED`
**And** sau 15 phút, đăng nhập với mật khẩu đúng thành công
**And** mỗi lần đăng nhập thành công đưa bộ đếm lần sai về 0

**Given** một tài khoản đang bị Admin khóa
**When** đăng nhập với mật khẩu đúng
**Then** backend từ chối với mã `ACCOUNT_LOCKED` và không tạo phiên

**Given** một tài khoản `TASK_ASSIGNEE`
**When** đăng nhập trên web với mật khẩu đúng
**Then** backend trả mã `WRONG_PLATFORM` và không tạo phiên
**And** web hiện thông báo nêu tài khoản này phải dùng app mobile

**Given** một tài khoản có cờ phải đổi mật khẩu vừa đăng nhập
**When** tài khoản gọi bất kỳ route nào ngoài `GET /me`, `POST /me/password` và `POST /auth/logout`
**Then** backend trả 403 với mã `PASSWORD_CHANGE_REQUIRED`
**And** web chỉ hiện màn hình đổi mật khẩu

**Given** tài khoản có cờ phải đổi mật khẩu đang ở màn hình đổi mật khẩu
**When** cán bộ nhập đúng mật khẩu hiện tại và một mật khẩu mới hợp lệ (`POST /api/v1/me/password`)
**Then** mật khẩu mới được lưu dạng băm, cờ được tắt và tài khoản dùng được các màn hình của vai trò mình
**And** phiên hiện tại còn dùng được, mọi phiên khác của tài khoản bị xóa

**Given** màn hình đổi mật khẩu
**When** mật khẩu hiện tại sai, hoặc mật khẩu mới không đạt quy tắc
**Then** backend trả 400 kèm lỗi theo trường và mật khẩu, cờ phải đổi mật khẩu không đổi

**Given** một phiên web không có request nào trong 8 giờ
**When** web gửi request kế tiếp
**Then** backend trả 401 và web về màn hình đăng nhập

**Given** một phiên hợp lệ gọi một GET
**When** bộ lọc phiên cập nhật thời điểm hoạt động gần nhất
**Then** lần cập nhật chạy ngoài giao dịch chỉ-đọc của GET, và GET vẫn trả 200
**And** có một test tích hợp chứng minh điều này

**Given** một phiên web hợp lệ
**When** người dùng bấm đăng xuất (`POST /api/v1/auth/logout`)
**Then** dòng `session` bị xóa và cookie bị xóa
**And** request kế tiếp dùng cookie cũ nhận 401

**Given** một địa chỉ gọi `/auth/login` vượt giới hạn tần suất (khóa và ngưỡng đặt trong setting)
**When** gọi tiếp
**Then** backend trả 429
**And** địa chỉ lấy từ header chuyển tiếp của reverse proxy (AD-22), không từ header do client tự đặt

**Yêu cầu:** FR-2; NFR-5; AD-4 (đổi mật khẩu ở lần đăng nhập đầu), AD-5, AD-14 (giới hạn tần suất của `/auth`), AD-27. Client: web. Cần: Story 1.2. Story này là chủ của `POST /me/password` và màn hình đổi mật khẩu; Story 1.7 dùng lại cho việc tự đổi về sau. Thêm cột thời điểm hoạt động gần nhất vào `session`; `credential` giữ bộ đếm lần sai và thời điểm hết khóa đăng nhập. Mã lỗi mới: `LOGIN_LOCKED`, `ACCOUNT_LOCKED`, `PASSWORD_CHANGE_REQUIRED`.
**Cần chốt:** (1) PRD không nêu quy tắc độ mạnh của mật khẩu. Story đang hiểu: mật khẩu mới tối thiểu 8 ký tự và khác mật khẩu hiện tại. (2) Tài liệu không nêu ngưỡng giới hạn tần suất của `/auth/login`; nhóm chốt giá trị mặc định trong setting.

### Story 1.4: Admin tạo và sửa tài khoản cán bộ

Là Admin,
tôi muốn tạo và sửa tài khoản cho Cán bộ phường, Cán bộ phòng ban, Lãnh đạo và Admin khác trên web,
để mỗi cán bộ có đúng một tài khoản với đúng vai trò và Đơn vị xử lý.

**Acceptance Criteria:**

**Given** Admin đã đăng nhập web
**When** Admin tạo tài khoản (`POST /api/v1/admin/users`) với tên đăng nhập, họ tên, vai trò `WARD_OFFICER`, `WARD_LEADER` hoặc `ADMIN`, và mật khẩu ban đầu
**Then** tài khoản được tạo với đúng một vai trò, mật khẩu lưu dạng băm, cờ phải đổi mật khẩu được bật
**And** có một sự kiện `ACCOUNT` ghi người tạo, tài khoản được tạo, vai trò và thời điểm; sự kiện không chứa mật khẩu
**And** Admin tạo được tài khoản `ADMIN` khác

**Given** Admin tạo tài khoản vai trò `TASK_ASSIGNEE`
**When** Admin chọn một Đơn vị xử lý ở chế độ `IN_SYSTEM` và chưa bị ẩn
**Then** tài khoản được tạo và thuộc đúng một Đơn vị xử lý đó
**And** danh sách chọn Đơn vị trên form chỉ gồm đơn vị `IN_SYSTEM` chưa bị ẩn

**Given** Admin tạo tài khoản vai trò `TASK_ASSIGNEE`
**When** request thiếu Đơn vị xử lý, hoặc chọn đơn vị ở chế độ `EXTERNAL`, hoặc chọn đơn vị đã ẩn
**Then** backend trả 400 kèm lỗi ở trường Đơn vị xử lý
**And** request tạo vai trò khác mà kèm Đơn vị xử lý cũng bị trả 400

**Given** đã có một tài khoản với tên đăng nhập X
**When** Admin tạo tài khoản khác với tên đăng nhập X
**Then** backend trả 409 với mã `ALREADY_EXISTS`

**Given** một request tạo tài khoản
**When** thiếu tên đăng nhập, họ tên, vai trò hoặc mật khẩu ban đầu, hoặc vai trò là `RESIDENT`
**Then** backend trả 400 kèm lỗi theo trường

**Given** Admin mở màn hình tài khoản
**When** web gọi `GET /api/v1/admin/users`
**Then** nhận `PageResult` các tài khoản cán bộ, lọc được theo vai trò, Đơn vị xử lý và trạng thái khóa
**And** danh sách không có tài khoản Người dân và không trường nào chứa mật khẩu hay giá trị băm

**Given** một id không tồn tại, hoặc id của một tài khoản Người dân
**When** Admin gọi `GET /api/v1/admin/users/:id` hoặc `PATCH /api/v1/admin/users/:id`
**Then** backend trả 404
**And** tài khoản `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE` hoặc `RESIDENT` gọi bất kỳ route nào dưới `/admin/users` nhận 403

**Given** một tài khoản cán bộ đã có
**When** Admin sửa họ tên, hoặc đổi Đơn vị xử lý của một Cán bộ phòng ban sang đơn vị `IN_SYSTEM` chưa bị ẩn
**Then** thay đổi được lưu
**And** request đổi vai trò hoặc đổi tên đăng nhập bị từ chối với 400

**Yêu cầu:** FR-3; NFR-4; AD-4, AD-8, AD-9. Client: web. Thêm cột Đơn vị xử lý vào `user` (`modules/accounts`).
**Cần chốt:** (1) PRD ghi Admin "sửa" tài khoản nhưng không nêu sửa được gì; AD-4 có nhắc sự kiện "đổi vai trò". Story đang hiểu: chỉ sửa họ tên và Đơn vị xử lý, không đổi vai trò, không đổi tên đăng nhập. (2) PRD không nêu việc đổi Đơn vị xử lý của Cán bộ phòng ban đang có Nhiệm vụ đang mở; story chưa chặn.

### Story 1.5: Admin khóa, mở khóa và đặt lại mật khẩu tài khoản cán bộ

Là Admin,
tôi muốn khóa, mở khóa và đặt lại mật khẩu cho tài khoản cán bộ trên web,
để người không còn làm việc không vào được hệ thống và người quên mật khẩu vào lại được.

**Acceptance Criteria:**

**Given** một tài khoản cán bộ không bị khóa và đang có phiên
**When** Admin khóa tài khoản (`POST /api/v1/admin/users/:id/lock`)
**Then** tài khoản có thời điểm khóa, mọi dòng `session` và `device_token` của tài khoản bị xóa
**And** request kế tiếp dùng phiên cũ nhận 401, và đăng nhập lại bị từ chối với mã `ACCOUNT_LOCKED`
**And** có một sự kiện `ACCOUNT` ghi Admin thao tác, tài khoản bị khóa và thời điểm

**Given** một tài khoản đang bị khóa
**When** Admin mở khóa (`POST /api/v1/admin/users/:id/unlock`)
**Then** thời điểm khóa được bỏ và tài khoản đăng nhập lại được bằng mật khẩu cũ
**And** có một sự kiện `ACCOUNT`

**Given** một cán bộ quên mật khẩu
**When** Admin đặt lại mật khẩu (`POST /api/v1/admin/users/:id/reset-password`) với một mật khẩu mới
**Then** mật khẩu mới được lưu dạng băm, cờ phải đổi mật khẩu được bật, bộ đếm lần sai và khóa đăng nhập 15 phút được xóa
**And** mọi phiên đang có của tài khoản bị xóa
**And** có một sự kiện `ACCOUNT`; mật khẩu không xuất hiện trong sự kiện và trong log

**Given** một tài khoản đã bị khóa, hoặc một tài khoản không bị khóa
**When** Admin khóa tài khoản đã khóa, hoặc mở khóa tài khoản không bị khóa
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Cán bộ phường còn phụ trách Nhóm phản ánh đang mở
**When** Admin bấm khóa tài khoản đó trên web
**Then** hộp xác nhận khóa hiển thị số Nhóm đó để Admin chuyển lại, lấy từ `GET /admin/owner-officers?userId=` (Story 4.11)
**And** trước khi có Story 4.11, hộp xác nhận không hiện số này và việc khóa vẫn chạy

**Given** Admin đang đăng nhập
**When** Admin khóa chính tài khoản của mình
**Then** backend trả 409 với mã `CANNOT_LOCK_SELF`

**Given** một id không tồn tại, hoặc id của một tài khoản Người dân
**When** Admin gọi khóa, mở khóa hoặc đặt lại mật khẩu
**Then** backend trả 404
**And** tài khoản không phải `ADMIN` gọi ba lệnh này nhận 403

**Given** một tài khoản cán bộ bất kỳ
**When** tìm cách xóa tài khoản
**Then** không có route và không có nút xóa tài khoản; tài khoản chỉ khóa được
**And** mọi khóa ngoại trỏ tới `user` dùng `RESTRICT`

**Given** đã có các sự kiện `ACCOUNT` (tạo, khóa, mở khóa, đặt lại mật khẩu)
**When** `ADMIN` gọi `GET /api/v1/admin/account-events`, hoặc `WARD_OFFICER`, `WARD_LEADER` gọi `GET /api/v1/officer/account-events`
**Then** nhận `PageResult` các sự kiện, mới nhất trước, mỗi dòng có loại, người thao tác, tài khoản bị tác động và thời điểm
**And** `TASK_ASSIGNEE` và `RESIDENT` gọi hai route này nhận 403

**Yêu cầu:** FR-3; FR-2 (tài khoản bị khóa không đăng nhập được, kể cả khi còn phiên cũ); NFR-4, NFR-5; AD-4, AD-5, AD-8, AD-9, AD-10 (xóa `device_token` khi khóa). Client: web. Mã lỗi mới: `CANNOT_LOCK_SELF`. Tên hai route đọc sự kiện `ACCOUNT` do story đặt; AD-4 chỉ nêu ba vai trò đọc được. Phần Admin thấy số Nhiệm vụ đang mở và Cán bộ phụ trách được báo nằm ở Story 1.14. Truy vấn số Nhóm đang phụ trách của Cán bộ phường thuộc Story 4.11 (FR-18); story này chỉ hiển thị số đó. Cần: Story 4.11, riêng tiêu chí hiển thị số Nhóm trong hộp xác nhận.
**Cần chốt:** PRD không nêu Admin có tự khóa mình được không, và không nêu phải luôn còn ít nhất một Admin không bị khóa. Story đang hiểu: Admin không khóa được chính mình, nên luôn còn ít nhất một Admin dùng được.

### Story 1.6: Đăng nhập và đăng xuất trên app mobile

Là Cán bộ phòng ban,
tôi muốn đăng nhập app mobile bằng tài khoản Admin đã tạo cho tôi,
để tôi nhận và xử lý Nhiệm vụ trên điện thoại.

**Acceptance Criteria:**

**Given** một tài khoản `TASK_ASSIGNEE` không bị khóa
**When** người dùng nhập đúng tên đăng nhập và mật khẩu ở màn hình đăng nhập của app mobile
**Then** backend tạo phiên và trả token; app lưu token bằng `flutter_secure_storage` và mở màn hình chính
**And** app gửi token FCM của máy tới `POST /api/v1/assignee/device-token` và token được ghi vào `device_token` cho tài khoản này

**Given** một token FCM đã có trong `device_token` thuộc tài khoản khác
**When** tài khoản `TASK_ASSIGNEE` này gửi cùng token tới `POST /assignee/device-token`
**Then** dòng `device_token` được gắn lại cho tài khoản này, không có hai dòng cùng token
**And** tài khoản vai trò khác gọi route này nhận 403

**Given** tài khoản `TASK_ASSIGNEE` có cờ phải đổi mật khẩu
**When** đăng nhập thành công trên app mobile
**Then** app chỉ hiện màn hình đổi mật khẩu cho tới khi `POST /me/password` (Story 1.3) thành công

**Given** một tài khoản `WARD_OFFICER`, `WARD_LEADER` hoặc `ADMIN`
**When** đăng nhập trên app mobile với mật khẩu đúng
**Then** backend trả mã `WRONG_PLATFORM` và không tạo phiên
**And** app hiện thông báo nêu tài khoản này phải dùng web

**Given** mật khẩu sai, tài khoản đang bị khóa đăng nhập 15 phút, hoặc tài khoản bị Admin khóa
**When** đăng nhập trên app mobile
**Then** app hiện `message` của `ApiError` và ở lại màn hình đăng nhập

**Given** một phiên mobile hợp lệ
**When** người dùng bấm đăng xuất
**Then** dòng `session` và dòng `device_token` của máy này bị xóa ở backend, token trên máy bị xóa
**And** app về màn hình đăng nhập

**Given** app đang mở với một phiên
**When** Admin khóa tài khoản, hoặc phiên quá thời hạn phiên mobile đặt trong setting
**Then** request kế tiếp nhận 401 và app về màn hình đăng nhập

**Given** app bị tắt khi còn phiên hợp lệ
**When** mở lại app
**Then** app vào thẳng màn hình chính, không hỏi mật khẩu

**Yêu cầu:** FR-2; NFR-5, NFR-7; AD-5, AD-10; A6. Client: app mobile. Cần: Story 1.4 (có tài khoản Cán bộ phòng ban), Story 1.3 (`POST /me/password`), Story 0.14 (chỗ gọi đăng ký token của vỏ). Story này là chủ của route và lệnh đăng ký `device_token` (AD-10: duy nhất, gắn lại khi đăng nhập); đăng nhập thật của vỏ nối vào đây.
**Cần chốt:** Tài liệu không nêu giá trị mặc định của thời hạn phiên mobile (NFR-5 chỉ nêu phiên web 8 giờ). Story để giá trị này trong setting, mặc định do nhóm chốt.

### Story 1.7: Cán bộ đổi mật khẩu và sửa hồ sơ cá nhân

Là Cán bộ phường, Cán bộ phòng ban, Lãnh đạo hoặc Admin,
tôi muốn tự đổi mật khẩu và sửa hồ sơ cá nhân của mình,
để thông tin của tôi đúng và mật khẩu chỉ mình tôi biết.

**Acceptance Criteria:**

**Given** một cán bộ đã đăng nhập trên web, hoặc Cán bộ phòng ban đã đăng nhập trên app mobile
**When** mở màn hình hồ sơ
**Then** thấy họ tên, tên đăng nhập, vai trò và Đơn vị xử lý (nếu là Cán bộ phòng ban), lấy từ `GET /api/v1/me`
**And** `/me` chỉ trả tài khoản của phiên đang gọi, không nhận tham số id

**Given** màn hình hồ sơ
**When** cán bộ sửa họ tên và lưu (`PATCH /api/v1/me`)
**Then** họ tên mới được lưu và hiện ở lần đọc kế tiếp
**And** `PATCH /me` chỉ nhận `fullName`; trường nào khác bị từ chối với 400

**Given** một cán bộ không bị buộc đổi mật khẩu, mở màn hình đổi mật khẩu từ hồ sơ
**When** cán bộ đổi mật khẩu bằng `POST /api/v1/me/password` của Story 1.3
**Then** màn hình báo đổi thành công, cán bộ vẫn ở lại phiên hiện tại
**And** màn hình có mặt trên web và trên app mobile

**Given** một tài khoản `WARD_LEADER`
**When** gọi `PATCH /me` hoặc `POST /me/password`
**Then** lệnh chạy được
**And** mọi route ghi khác vẫn trả 403 cho tài khoản này

**Yêu cầu:** FR-2; NFR-4, NFR-5; AD-3 (Lãnh đạo dùng được `/me`), AD-5. Client: web và app mobile. Cần: Story 1.3 (`POST /me/password`, `GET /me`), Story 1.6 (màn hình trên app mobile). Story này là chủ của `PATCH /me`; Story 1.10 chỉ thêm màn hình Mini App.
**Đã chốt (cập nhật 24/12/2026):** hồ sơ cá nhân của cán bộ gồm họ tên, năm sinh (YoB), số điện thoại, mật khẩu, email, ảnh đại diện (avatar), chức vụ, phòng ban.
**Còn cần chốt:** trường nào cán bộ tự sửa được, trường nào do Admin quản lý. Spec của story trên nhánh `feat/1-7-staff-profile-password` (PR 55, chưa gộp) ghi đã chốt ngày 25/12/2026: cán bộ tự sửa họ tên, năm sinh, số điện thoại, email, ảnh đại diện và đổi mật khẩu; Admin quản lý chức vụ và phòng ban. AC phía trên chưa sửa theo danh sách này (`PATCH /me` hiện chỉ nhận `fullName`).

### Story 1.8: Người dân vào Mini App bằng tài khoản Zalo

Là Người dân,
tôi muốn mở Mini App là vào thẳng bằng tài khoản Zalo của mình,
để tôi không phải nhớ mật khẩu hay qua màn hình đăng nhập.

**Acceptance Criteria:**

**Given** một người dùng Zalo mở Mini App lần đầu
**When** Mini App gọi `getAccessToken` rồi gửi token tới `POST /api/v1/auth/zalo`
**Then** `modules/accounts` gọi `integrations/zalo` lấy `id` từ Zalo Graph `/v2.0/me` (kèm `appsecret_proof` theo kết quả S4)
**And** một dòng `user` được tạo với `zaloId` là `id` đó, vai trò `RESIDENT`, có `registeredAt` rỗng, tức là chưa đăng ký
**And** `core/auth` tạo phiên; Mini App lưu token bằng `nativeStorage` và mở màn hình chính, không có màn hình đăng nhập

**Given** một Người dân đã có tài khoản
**When** mở lại Mini App, hoặc token trên máy mất, hoặc backend trả 401
**Then** Mini App lặp lại luồng trên một cách ngầm và vào cùng tài khoản cũ
**And** không có tài khoản thứ hai nào được tạo cho cùng `id` Zalo

**Given** hai request `POST /auth/zalo` đầu tiên của cùng một `id` Zalo đến cùng lúc
**When** cả hai chạy
**Then** DB có đúng một tài khoản cho `id` đó, nhờ chỉ mục duy nhất trên `zaloId`
**And** cả hai request nhận phiên của cùng tài khoản, không request nào nhận lỗi

**Given** một request `POST /auth/zalo`
**When** thân request có trường `id` hoặc `zaloId` do client tự gửi
**Then** backend từ chối request; `id` chỉ lấy từ Zalo Graph

**Given** access token sai hoặc hết hạn
**When** gọi `POST /auth/zalo`
**Then** backend trả 401, không tạo tài khoản và không tạo phiên

**Given** Zalo Graph không phản hồi trong thời hạn gọi
**When** gọi `POST /auth/zalo`
**Then** backend trả lỗi với mã `ZALO_UNAVAILABLE`, và Mini App hiện nút thử lại

**Given** một tài khoản `RESIDENT`
**When** gọi `POST /auth/login` với tên đăng nhập hay mật khẩu bất kỳ, hoặc dùng token của mình gọi route dưới `/officer`, `/admin`, `/assignee`
**Then** không đăng nhập được bằng mật khẩu, vì tài khoản Người dân không có `credential`
**And** các route của vai trò khác trả 403; không có API nào đổi vai trò của tài khoản Người dân

**Given** một Người dân chưa đăng ký
**When** mở Mini App
**Then** vẫn xem được các màn hình của Mini App
**And** `GET /api/v1/me` trả trạng thái chưa đăng ký (`registeredAt` rỗng)

**Yêu cầu:** FR-1, FR-2 (Người dân vào bằng tài khoản Zalo, không mật khẩu, không khôi phục mật khẩu); AD-5, AD-6, AD-8, AD-24; S0, S4, S9. Client: Mini App; mọi lời gọi `zmp-sdk` nằm trong `apps/mini-app/src/zalo`. Mã lỗi mới: `ZALO_UNAVAILABLE`. Thêm cột số điện thoại, `phoneVerified`, `registeredAt` (nullable) vào `user` (`modules/accounts`); Story 1.9 ghi các cột này. Cột `zaloOaUserId` (ánh xạ theo OA) là việc để sau của kiến trúc, story không thêm. Cần: Story 1.3 (`GET /me`), Story 0.13 (vỏ Mini App, nối đăng nhập ngầm vào đây), kết quả Story 0.1 (S0 đạt; nếu không đạt thì dừng story này).
**Cần chốt:** Tài liệu không nêu giá trị mặc định của thời hạn phiên Mini App. Story để giá trị này trong setting; hết phiên thì Mini App đăng nhập lại ngầm.

### Story 1.9: Người dân đăng ký tài khoản bằng số điện thoại

Là Người dân,
tôi muốn đăng ký tài khoản WRMS bằng một bước xác nhận và số điện thoại của mình,
để tôi gửi được phản ánh và Cán bộ phường liên hệ được tôi khi cần.

**Acceptance Criteria:**

**Given** một Người dân chưa đăng ký
**When** bấm "Gửi phản ánh" trong Mini App lần đầu
**Then** Mini App mở bước đăng ký; hành vi của màn hình gửi thuộc Epic 2
**And** bước đăng ký hiện lời xác nhận dùng tài khoản Zalo và lời giải thích mục đích xin số điện thoại: Cán bộ phường liên hệ khi cần
**And** bước đăng ký không có trường nào khác ngoài số điện thoại, không mật khẩu, không mã SMS

**Given** cấu hình triển khai đặt nguồn số điện thoại là `ZALO` (mặc định)
**When** Người dân đồng ý cho số điện thoại
**Then** Mini App gọi `getPhoneNumber` và gửi token tới `POST /api/v1/resident/phone`
**And** backend đổi token lấy số qua Zalo Graph `/v2.0/me/info`, lưu số với `phoneVerified = true` và ghi `registeredAt`
**And** ở phương án này, request gửi thẳng một số điện thoại thay cho token bị trả 400

**Given** cấu hình triển khai đặt nguồn số điện thoại là `ZALO` (mặc định)
**When** Người dân từ chối cho số điện thoại
**Then** tài khoản vẫn ở trạng thái chưa đăng ký và Người dân ở lại bước đăng ký
**And** Mini App giải thích cần số điện thoại để gửi phản ánh, và cho thử lại

**Given** cấu hình triển khai đặt nguồn số điện thoại là `SELF_ENTRY`
**When** Người dân tự nhập số điện thoại và xác nhận
**Then** `POST /api/v1/resident/phone` lưu số với `phoneVerified = false` và ghi `registeredAt`, không có bước xác minh nào
**And** số không đúng dạng số điện thoại Việt Nam bị trả 400 kèm lỗi theo trường; không nhập số thì không đăng ký được
**And** ở phương án này, request gửi token thay cho số bị trả 400

**Given** token số điện thoại đã hết hạn, hoặc Zalo Graph trả lỗi
**When** gọi `POST /resident/phone`
**Then** backend trả lỗi, tài khoản vẫn chưa đăng ký, và Mini App cho thử lại

**Given** đăng ký vừa hoàn tất
**When** backend trả kết quả
**Then** `GET /me` trả trạng thái đã đăng ký, vai trò vẫn là `RESIDENT`
**And** Mini App thoát bước đăng ký để Người dân tiếp tục gửi; những lần sau bấm "Gửi phản ánh" không hiện bước đăng ký nữa

**Given** một tài khoản không phải `RESIDENT`
**When** gọi `POST /resident/phone`
**Then** backend trả 403
**And** số điện thoại không xuất hiện trong log

**Yêu cầu:** FR-1; AD-1, AD-6, AD-22, AD-24; S2. Client: Mini App. Ghi các cột số điện thoại, `phoneVerified`, `registeredAt` do Story 1.8 tạo. Việc backend từ chối lệnh gửi phản ánh của tài khoản chưa đăng ký thuộc Story 2.4. Cần: Story 1.8; cấu hình triển khai quyết định phương án nào được bật (AD-6 quy tắc 4); S2 ngày 22/11/2026 đạt với tài khoản Developer, nên `demo` dùng `ZALO`.
**Đã chốt (cập nhật 24/12/2026):** khi Người dân đăng ký, Zalo Mini App tự lấy số điện thoại từ tài khoản Zalo của Người dân (phương án `ZALO`).
**Còn cần chốt:** có giữ phương án `SELF_ENTRY` không. Nếu giữ: PRD dòng 318 chỉ nói Người dân tự nhập số điện thoại, không xác minh; quy tắc dạng số Việt Nam là do story hiểu: 10 chữ số bắt đầu bằng 0, hoặc `+84` kèm 9 chữ số.

### Story 1.10: Người dân xem và sửa hồ sơ của mình

Là Người dân,
tôi muốn xem và sửa hồ sơ của mình trong Mini App,
để Cán bộ phường liên hệ đúng người, đúng số.

**Acceptance Criteria:**

**Given** một Người dân đã đăng ký
**When** mở màn hình hồ sơ trong Mini App
**Then** thấy họ tên (trống nếu chưa nhập) và số điện thoại của mình, lấy từ `GET /api/v1/me`
**And** không có mục mật khẩu và không có mục khôi phục mật khẩu

**Given** màn hình hồ sơ
**When** Người dân nhập hoặc sửa họ tên và lưu (`PATCH /api/v1/me`)
**Then** họ tên mới được lưu và hiện ở lần đọc kế tiếp
**And** route là `PATCH /me` của Story 1.7, chỉ nhận `fullName`; trường nào khác bị từ chối với 400

**Given** màn hình hồ sơ
**When** Người dân đổi số điện thoại
**Then** Mini App dùng lại đúng luồng của Story 1.9 (`POST /resident/phone`), theo phương án đang bật trong cấu hình triển khai
**And** số mới thay số cũ, `registeredAt` giữ nguyên giá trị lần đăng ký đầu

**Given** một Người dân chưa đăng ký
**When** mở màn hình hồ sơ
**Then** thấy trạng thái chưa đăng ký và nút mở bước đăng ký của Story 1.9

**Given** `/me`
**When** một Người dân gọi `GET /me` hoặc `PATCH /me`
**Then** chỉ đọc và sửa được tài khoản của phiên đang gọi; route không nhận tham số id

**Yêu cầu:** FR-2 (Người dân sửa được hồ sơ của mình); AD-5, AD-6. Client: Mini App. Cần: Story 1.9, Story 1.7 (`PATCH /me`).
**Đã chốt (cập nhật 24/12/2026):** hồ sơ của Người dân gồm họ tên, năm sinh (YoB), số điện thoại, email, ảnh đại diện (avatar). Không có mật khẩu, vì Người dân vào Mini App bằng tài khoản Zalo (Story 1.8, 1.9). AC phía trên chưa sửa theo danh sách này (`PATCH /me` hiện chỉ nhận `fullName`).
**Còn cần chốt:** PRD không nêu Người dân đổi số điện thoại sau khi đăng ký thế nào. Story đang hiểu: đổi số đi qua cùng luồng đăng ký.

### Story 1.11: Admin quản lý Lĩnh vực và Loại phản ánh

Là Admin,
tôi muốn thêm, sửa và ẩn Lĩnh vực và Loại phản ánh trên web,
để danh mục Người dân chọn khi gửi luôn khớp cách phường phân loại.

**Acceptance Criteria:**

**Given** Admin mở màn hình danh mục trên web
**When** web gọi `GET /api/v1/admin/domains`
**Then** thấy mọi Lĩnh vực kèm các Loại phản ánh của nó, gồm cả dòng đang ẩn, có dấu cho dòng ẩn và cho Lĩnh vực thí điểm
**And** màn hình không có thao tác bật tắt AI nào

**Given** màn hình danh mục
**When** Admin thêm một Lĩnh vực với mã và tên hiển thị, hoặc thêm một Loại phản ánh với tên dưới một Lĩnh vực
**Then** dòng mới được lưu; mỗi Loại phản ánh thuộc đúng một Lĩnh vực
**And** mã Lĩnh vực trùng mã đã có bị trả 409 với mã `ALREADY_EXISTS`
**And** Loại phản ánh mới nhận một mã duy nhất do backend tự sinh; request thêm và sửa Loại phản ánh không có trường mã
**And** thiếu mã Lĩnh vực, thiếu tên, hoặc Loại phản ánh không có Lĩnh vực bị trả 400 kèm lỗi theo trường

**Given** một Lĩnh vực hoặc Loại phản ánh đã có
**When** Admin sửa tên hiển thị
**Then** tên mới được lưu
**And** request đổi mã của một Lĩnh vực, hoặc chuyển một Loại phản ánh sang Lĩnh vực khác, bị từ chối với 400

**Given** một Loại phản ánh đang hiển thị
**When** Admin ẩn Loại đó (`POST /api/v1/admin/categories/:id/hide`)
**Then** `GET /resident/categories` không còn trả Loại đó
**And** dòng `category` vẫn còn và vẫn đọc được tên theo id, để phản ánh cũ thuộc loại đó hiển thị đúng tên loại

**Given** một Lĩnh vực không phải Lĩnh vực thí điểm
**When** Admin ẩn Lĩnh vực đó
**Then** `GET /resident/categories` không còn trả Lĩnh vực đó và các Loại phản ánh của nó

**Given** một Lĩnh vực đã ẩn, trong đó có một Loại phản ánh từng bị ẩn riêng
**When** Admin bỏ ẩn Lĩnh vực
**Then** Loại đã ẩn riêng vẫn ẩn; mọi dòng `domain` và `category` của Lĩnh vực vẫn đọc được theo id khi đang ẩn

**Given** Lĩnh vực thí điểm
**When** Admin ẩn Lĩnh vực này
**Then** backend trả 409 với mã `PILOT_DOMAIN_PROTECTED`, và web không hiện nút ẩn cho Lĩnh vực này
**And** Admin vẫn đổi được tên hiển thị của nó

**Given** một Lĩnh vực hoặc Loại phản ánh đang ẩn
**When** Admin bỏ ẩn
**Then** dòng đó hiện lại ở `GET /resident/categories`
**And** ẩn một dòng đã ẩn, hoặc bỏ ẩn một dòng không ẩn, bị trả 409 với mã `INVALID_STATE`

**Given** một thao tác thêm, sửa, ẩn hoặc bỏ ẩn danh mục thành công
**When** lệnh kết thúc
**Then** có một sự kiện `CONFIG` ghi Admin thao tác, dòng bị tác động và thời điểm
**And** không có route xóa Lĩnh vực hay Loại phản ánh; ẩn là đặt một cột thời điểm

**Given** một id không tồn tại
**When** Admin gọi sửa hoặc ẩn
**Then** backend trả 404
**And** tài khoản không phải `ADMIN`, kể cả `WARD_LEADER`, gọi các route danh mục dưới `/admin` nhận 403

**Yêu cầu:** FR-4; NFR-4; AD-4, AD-8, AD-16. Client: web. Dùng cột `hiddenAt` của `domain` và `category` do Story 1.1 tạo. Mã lỗi mới: `PILOT_DOMAIN_PROTECTED`. Loại phản ánh do Admin thêm nhận mã do backend tự sinh, không sửa được (xem "Cần chốt" của Story 1.1). Việc backend từ chối lệnh gửi phản ánh với Loại đang ẩn thuộc Story 2.4.
**Cần chốt:** (1) PRD chỉ nêu "ẩn", không nêu bỏ ẩn; story cho bỏ ẩn để sửa được khi ẩn nhầm. (2) PRD chỉ cấm đổi mã của Lĩnh vực thí điểm; mã của Lĩnh vực có Nhãn ảnh cũng nằm trong cấu hình triển khai (AD-16), nên story không cho đổi mã của bất kỳ Lĩnh vực nào sau khi tạo. (3) PRD không nêu có chuyển được Loại phản ánh sang Lĩnh vực khác không; story không cho chuyển.

### Story 1.12: Admin quản lý Đơn vị xử lý

Là Admin,
tôi muốn thêm, sửa, ẩn Đơn vị xử lý, đặt chế độ của từng đơn vị và xem cán bộ thuộc mỗi đơn vị,
để Nhiệm vụ được giao tới đúng đơn vị đang nhận việc.

**Acceptance Criteria:**

**Given** Admin mở màn hình Đơn vị xử lý trên web
**When** web gọi `GET /api/v1/admin/units`
**Then** thấy mọi đơn vị, gồm cả đơn vị đang ẩn, mỗi dòng có mã, tên, loại (phòng chuyên môn, đơn vị sự nghiệp, ngoài UBND), chế độ (`IN_SYSTEM` hoặc `EXTERNAL`) và số Cán bộ phòng ban
**And** đơn vị `IN_SYSTEM` chưa có tài khoản Cán bộ phòng ban nào không bị khóa thì hiện cảnh báo trên dòng đó

**Given** màn hình Đơn vị xử lý
**When** Admin thêm một đơn vị với mã, tên, loại và chế độ
**Then** đơn vị được lưu
**And** mã trùng mã đã có bị trả 409 với mã `ALREADY_EXISTS`
**And** thiếu mã, tên, loại hoặc chế độ, hoặc giá trị ngoài danh sách cho phép, bị trả 400 kèm lỗi theo trường
**And** màn hình thêm đơn vị ghi lưu ý: chỉ thêm đơn vị đặt tại phường, không thêm cơ quan cấp thành phố

**Given** một đơn vị đã có
**When** Admin sửa tên, loại hoặc chế độ
**Then** thay đổi được lưu
**And** request đổi mã bị từ chối với 400

**Given** một đơn vị `IN_SYSTEM` còn tài khoản Cán bộ phòng ban không bị khóa
**When** Admin đổi chế độ sang `EXTERNAL`
**Then** backend trả 409 với mã `UNIT_HAS_ASSIGNEES`

**Given** một đơn vị đã có
**When** Admin mở chi tiết đơn vị (`GET /api/v1/admin/units/:id`)
**Then** thấy danh sách cán bộ thuộc đơn vị, mỗi người có họ tên, tên đăng nhập và trạng thái khóa
**And** id không tồn tại trả 404

**Given** một đơn vị đang hiển thị
**When** Admin ẩn đơn vị (`POST /api/v1/admin/units/:id/hide`)
**Then** đơn vị không còn trong danh sách chọn Đơn vị khi tạo tài khoản Cán bộ phòng ban (Story 1.4)
**And** dòng `unit` vẫn còn và vẫn đọc được tên theo id, để Nhiệm vụ cũ hiện đúng tên đơn vị
**And** Admin bỏ ẩn được; ẩn đơn vị đã ẩn hoặc bỏ ẩn đơn vị không ẩn bị trả 409 với mã `INVALID_STATE`

**Given** một thao tác thêm, sửa, ẩn hoặc bỏ ẩn đơn vị thành công
**When** lệnh kết thúc
**Then** có một sự kiện `CONFIG` ghi Admin thao tác, đơn vị bị tác động và thời điểm
**And** không có route xóa đơn vị

**Given** một tài khoản không phải `ADMIN`, kể cả `WARD_LEADER`
**When** gọi các route đơn vị dưới `/admin`
**Then** backend trả 403

**Yêu cầu:** FR-5; NFR-4; AD-4, AD-8, AD-16. Client: web. Dùng cột `hiddenAt` của `unit` do Story 1.1 tạo. Mã lỗi mới: `UNIT_HAS_ASSIGNEES`. Việc lọc đơn vị ẩn khỏi Gợi ý phân luồng thuộc Epic 12, khỏi bước giao Nhiệm vụ thuộc Epic 6. Việc chặn đổi Đơn vị đang là chủ trì mặc định sang `EXTERNAL` (AD-18) thuộc Epic 12.
**Cần chốt:** (1) PRD chỉ nêu "ẩn", không nêu bỏ ẩn; story cho bỏ ẩn. (2) PRD ghi cảnh báo khi đơn vị "chưa có Cán bộ phòng ban nào"; story tính theo tài khoản không bị khóa, vì tài khoản bị khóa không nhận được Nhiệm vụ. (3) PRD không nêu việc đổi chế độ sang "phối hợp ngoài hệ thống" khi đơn vị còn Cán bộ phòng ban; story chặn. (4) FR-5 ghi chỉ có đơn vị đặt tại phường, không có cơ quan cấp thành phố; hệ thống không có dữ liệu để kiểm điều này. Story đang hiểu: đây là quy định cho Admin, màn hình chỉ nhắc, backend không chặn.

### Story 1.13: Admin xem và sửa setting

Là Admin,
tôi muốn xem và sửa các giá trị cấu hình của hệ thống trên web,
để chỉnh mốc thời gian, hạn mức và nội dung đồng ý mà không phải sửa mã.

**Acceptance Criteria:**

**Given** Admin đã đăng nhập web
**When** web gọi `GET /api/v1/admin/settings`
**Then** nhận danh sách mọi khóa trong enum của `core/settings`, mỗi dòng có khóa, kiểu, giá trị hiện tại và thời điểm sửa gần nhất
**And** response không chứa secret nào; `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE`, `RESIDENT` gọi route này nhận 403

**Given** một khóa setting và một giá trị đúng kiểu của khóa đó
**When** Admin sửa (`PATCH /api/v1/admin/settings/:key`)
**Then** giá trị mới được lưu và có hiệu lực ở lần đọc kế tiếp
**And** có một sự kiện `CONFIG` ghi Admin thao tác, khóa, giá trị cũ, giá trị mới và thời điểm

**Given** một giá trị sai kiểu hoặc ngoài khoảng của khóa (theo enum của `core/settings`)
**When** Admin sửa
**Then** backend trả 400 kèm lỗi ở trường giá trị và không lưu gì
**And** khóa không có trong enum bị trả 404

**Given** hai Admin sửa cùng một khóa
**When** hai lệnh chạy lần lượt
**Then** lần ghi sau thắng, không có lỗi xung đột

**Given** khóa là nội dung đồng ý xử lý dữ liệu (Story 2.1)
**When** Admin sửa nội dung và lưu
**Then** phiên bản nội dung đồng ý tăng thêm 1 trong cùng giao dịch
**And** sửa khóa khác không đổi phiên bản đồng ý

**Given** Admin mở màn hình setting trên web
**When** nhập một giá trị không hợp lệ rồi lưu
**Then** màn hình hiện lỗi theo trường từ `ApiError` và giữ giá trị đang nhập

**Yêu cầu:** AD-16; PRD §4 (vai trò Admin quản trị mốc thời gian); không có FR riêng. Client: web (`/admin`). Cần: Story 1.3. Các story cần sửa setting ghi `Cần:` tới story này.
**Cần chốt:** PRD thiếu FR cho màn hình sửa setting; story theo AD-16 và vai trò Admin ở PRD §4.

### Story 1.14: Báo Cán bộ phụ trách khi khóa Cán bộ phòng ban còn Nhiệm vụ đang mở

Là Admin,
tôi muốn thấy số Nhiệm vụ đang mở của Cán bộ phòng ban tôi sắp khóa, và hệ thống báo cho Cán bộ phụ trách,
để Nhiệm vụ của người bị khóa được thu hồi và giao lại, không bị bỏ quên.

**Acceptance Criteria:**

**Given** một Cán bộ phòng ban đang là Người nhận của n Nhiệm vụ đang mở
**When** Admin mở chi tiết tài khoản đó, hoặc bấm khóa trên web
**Then** web hiện số n trước khi Admin xác nhận khóa
**And** số n đếm Nhiệm vụ ở Assigned, Accepted, Submitted, Returned, On Hold, hoặc Declined chưa xét

**Given** Cán bộ phòng ban đó có Nhiệm vụ đang mở thuộc các Nhóm của hai Cán bộ phụ trách khác nhau
**When** Admin xác nhận khóa (`POST /admin/users/:id/lock`)
**Then** trong cùng giao dịch khóa, `core/notification` chèn cho mỗi Cán bộ phụ trách đúng một dòng thông báo, dù người đó phụ trách nhiều Nhiệm vụ bị ảnh hưởng
**And** dòng thông báo chỉ chứa loại, id tài khoản bị khóa và số Nhiệm vụ bị ảnh hưởng; không chứa câu chữ
**And** response của lệnh khóa trả số n

**Given** lệnh khóa vừa chạy xong
**When** đọc các Nhiệm vụ đang mở của người bị khóa
**Then** trạng thái và Người nhận của chúng không đổi; việc thu hồi và giao lại do Cán bộ phụ trách làm (FR-43, FR-25)

**Given** một Cán bộ phòng ban không có Nhiệm vụ đang mở nào, hoặc một tài khoản vai trò khác
**When** Admin khóa tài khoản
**Then** không có dòng thông báo nào được chèn và số n là 0

**Given** `modules/accounts` cần đếm Nhiệm vụ
**When** use case khóa chạy
**Then** nó đọc `task` và `report_group` bằng SQL, không ghi vào bảng nào của `core/lifecycle`

**Yêu cầu:** FR-3 (khóa Cán bộ phòng ban còn Nhiệm vụ đang mở); AD-10, AD-27. Client: web. Mở rộng lệnh khóa của Story 1.5. Loại thông báo thêm vào enum của `core/notification`; câu chữ và màn hình danh sách thông báo thuộc Epic 9. Cần: Epic 6 (bảng `task` và Người nhận), Epic 4 (cột `ownerOfficer` của `report_group`). Làm sau Epic 6, không nằm trong đợt 2.
**Cần chốt:** FR-34 không liệt kê thông báo này trong các sự kiện báo cho Cán bộ phụ trách, dù FR-3 yêu cầu. Story thêm giá trị enum của loại thông báo mới này; Epic 9 viết câu chữ.

## Epic 2: Gửi phản ánh

Người dân gửi phản ánh trong vài phút từ Zalo Mini App: chọn Loại phản ánh, chụp hoặc chọn ảnh, xác nhận vị trí, đồng ý xử lý dữ liệu. Phản ánh được nhận ngay, không chờ AI, và không mất khi mạng yếu.

Epic này phủ FR-6, FR-7, FR-8, NFR-1 và phần gửi phản ánh của NFR-10. Nơi ghi: `report`, `report_group` thuộc `core/lifecycle` (lệnh `submitReport`, do chủ epic viết và gửi pull request cho người sở hữu `core/lifecycle`); `consent` thuộc `modules/submission`. Lệnh gửi không gọi AI Module và không ghi `ai_analysis` (AD-12). Việc tạo Gợi ý phân luồng lúc gửi thuộc Epic 12. Danh sách phản ánh của Người gửi và chi tiết tiến độ thuộc Epic 9 (FR-31).

### Story 2.1: Đồng ý xử lý dữ liệu cá nhân trước khi gửi

Là Người dân,
tôi muốn đọc và đồng ý cho UBND phường xử lý ảnh, vị trí và thông tin liên hệ của tôi trước khi gửi phản ánh đầu tiên,
để tôi biết dữ liệu của mình được dùng làm gì, ai xem và giữ bao lâu.

**Acceptance Criteria:**

**Given** setting có nội dung đồng ý và phiên bản hiện hành (mặc định nạp từ `config/seed`)
**When** Mini App gọi `GET /api/v1/resident/consent`
**Then** nhận phiên bản hiện hành, nội dung, và việc người gọi đã đồng ý phiên bản đó hay chưa
**And** response chỉ nói về người gọi; tài khoản không phải `RESIDENT` nhận 403

**Given** nội dung đồng ý mặc định
**When** đọc nội dung
**Then** nội dung nêu mục đích xử lý ảnh, vị trí và thông tin liên hệ
**And** nêu ai được xem: Admin và Cán bộ phường của UBND phường, Lãnh đạo UBND phường, Cán bộ phòng ban được giao việc
**And** nêu thời hạn ẩn rồi xóa dữ liệu chi tiết của phản ánh bị từ chối và ảnh bị loại (mặc định 90 ngày, đặt trong setting) và thời hạn lưu phản ánh khác (mặc định 24 tháng, đặt trong setting)
**And** nêu WRMS không gửi ảnh, mô tả hay thông tin liên hệ của Người gửi ra ngoài UBND phường, ngoại lệ duy nhất là tọa độ và vị trí Người gửi tự nhập, gửi tới dịch vụ VietMap để đổi thành địa chỉ hoặc tọa độ
**And** nêu khi phường chuyển việc lên cấp trên, báo Công an phường hoặc đơn vị thu gom chất thải nguy hại, cán bộ có thể chia sẻ ảnh, mô tả, vị trí, không kèm họ tên và số điện thoại của Người gửi

**Given** một Người dân chưa đồng ý phiên bản hiện hành
**When** mở bước đồng ý trong luồng gửi của Mini App và bấm đồng ý (`POST /api/v1/resident/consent` kèm phiên bản đang hiển thị)
**Then** `modules/submission` lưu một dòng `consent` gồm tài khoản, phiên bản và thời điểm do backend ghi
**And** `GET /resident/consent` sau đó trả đã đồng ý

**Given** một Người dân chưa đồng ý phiên bản hiện hành bấm gửi phản ánh
**When** Mini App kiểm đồng ý trước khi gửi lệnh
**Then** Mini App mở bước đồng ý; đồng ý xong mới gửi lệnh
**And** khi gửi lại từ hàng đợi mà backend trả `CONSENT_REQUIRED`, Mini App giữ bản nháp, mở bước đồng ý, và đồng ý xong thì gửi lại với cùng `Idempotency-Key`

**Given** bước đồng ý đang hiển thị
**When** Người dân không đồng ý
**Then** Mini App không gửi lệnh gửi phản ánh và quay lại màn hình trước, giữ nguyên nội dung đã nhập (Story 2.8 giữ nội dung này làm bản nháp trên điện thoại, tối đa 24 giờ)

**Given** một Người dân đã đồng ý phiên bản 1, và phiên bản trong setting đổi sang 2
**When** Người dân gửi phản ánh lần kế tiếp
**Then** `GET /resident/consent` trả chưa đồng ý và Mini App hiện lại bước đồng ý với nội dung phiên bản 2
**And** sau khi đồng ý, bảng `consent` có thêm dòng phiên bản 2; dòng phiên bản 1 giữ nguyên

**Given** Mini App đang hiển thị một phiên bản cũ
**When** gửi `POST /resident/consent` với phiên bản khác phiên bản hiện hành
**Then** backend trả 409 với mã `CONSENT_VERSION_OUTDATED` và không lưu gì
**And** Mini App tải lại nội dung hiện hành

**Given** một Người dân đã đồng ý phiên bản hiện hành
**When** gửi lại `POST /resident/consent` cùng phiên bản, hoặc gửi các phản ánh sau
**Then** không có dòng `consent` thứ hai cho cùng tài khoản và phiên bản, thời điểm đồng ý ban đầu giữ nguyên
**And** Mini App không hiện lại bước đồng ý

**Yêu cầu:** FR-8; PRD §8.1; AD-1, AD-15, AD-16. Client: Mini App. Bảng mới: `consent` (`modules/submission`), duy nhất theo tài khoản và phiên bản. Thêm khóa setting: nội dung đồng ý, phiên bản, số tháng giữ phản ánh khác (mặc định 24); số ngày giữ dữ liệu ẩn (mặc định 90) dùng chung với Epic 11. Mã lỗi mới: `CONSENT_VERSION_OUTDATED`. Việc backend từ chối lệnh gửi khi chưa đồng ý nằm ở Story 2.4; nút gửi và lệnh gửi do Story 2.4 dựng, story này cấp bước đồng ý và hàm kiểm để Story 2.4 và 2.8 gọi. Cần: Story 1.8; Story sửa setting của Epic 1 (đổi nội dung và phiên bản đồng ý).
**Đã chốt (cập nhật 24/12/2026):** (1) Người dân không đồng ý cấp quyền cho hệ thống thì bị giới hạn một số chức năng. (2) Khi Người dân không đồng ý, bản nháp phản ánh được lưu trong 24 giờ.
**Còn cần chốt:** (1) AD-16 xếp nội dung đồng ý vào setting Admin sửa được; Admin sửa ở Story sửa setting của Epic 1, phiên bản tăng khi nội dung đổi. Story này chỉ đọc setting. (2) M9: nội dung đồng ý có nêu bản sao lưu giữ thêm 14 ngày không; story chưa nêu. (3) 24 tháng là giá trị tạm của PRD (câu mở 10, 11). (4) PRD §8.1 kể cả đơn vị thu gom chất thải nguy hại trong các nơi phường có thể chia sẻ dữ liệu; phần Consequences của FR-8 chỉ kể cấp trên và Công an phường. Story đang hiểu: nội dung đồng ý theo §8.1, nêu cả ba nơi. (5) FR-8 chỉ ghi phải đồng ý "trước khi gửi phản ánh đầu tiên". Theo thứ tự story hiện tại, số điện thoại (Story 1.9), ảnh tải lên (Story 2.2) và token vị trí (Story 2.7) tới backend trước bước đồng ý, và bước vị trí (Story 2.3) mở trước bước đồng ý (từ 29/12/2026 bản đồ tải từ máy chủ của dự án, không gửi gì cho bên thứ ba). Story đang hiểu: giữ thứ tự này. Khi Người dân không đồng ý, ảnh đã tải bị xóa sau thời hạn dọn của tác vụ dọn ảnh chưa gắn (Story 0.11), backend không lưu tọa độ ở bước đổi token (Story 2.7), còn số điện thoại vẫn nằm trong tài khoản. Nhóm chốt có đưa bước đồng ý lên trước bước đăng ký và bước thêm ảnh hay không. (6) Những chức năng nào bị giới hạn khi Người dân không đồng ý.

### Story 2.2: Chọn Loại phản ánh, nhập mô tả và thêm ảnh

Là Người dân,
tôi muốn chọn Loại phản ánh, viết mô tả và thêm ảnh chụp hoặc ảnh từ thư viện trên màn hình gửi,
để phản ánh của tôi đủ thông tin cho phường xử lý.

**Acceptance Criteria:**

**Given** một Người dân đã đăng ký (Story 1.9) mở màn hình gửi
**When** Mini App gọi `GET /resident/categories`
**Then** màn hình hiện các Loại phản ánh đang hiển thị, xếp theo Lĩnh vực, và Người dân chọn được đúng một Loại
**And** Loại phản ánh hoặc Lĩnh vực đang ẩn không có trong danh sách

**Given** màn hình gửi
**When** Người dân chọn một Loại phản ánh thuộc Lĩnh vực thí điểm
**Then** màn hình hiện lưu ý an toàn cố định: thấy kim tiêm, hóa chất, pin, ắc quy thì không chạm vào, chụp từ xa, không tự thu dọn
**And** lưu ý không chặn việc đi tiếp; chọn Loại thuộc Lĩnh vực khác thì không hiện lưu ý

**Given** màn hình gửi
**When** Người dân chụp ảnh trực tiếp hoặc chọn ảnh từ thư viện (theo phương án S1 đã chốt)
**Then** Mini App nén mỗi ảnh về tối đa 2 MB rồi tải lên `POST /api/v1/uploads`, nhận `uploadId` cho từng ảnh
**And** màn hình hiện ảnh đã thêm theo thứ tự thêm, và Người dân bỏ được từng ảnh

**Given** số ảnh tối đa mỗi phản ánh lấy từ `/config` (mặc định 5, đặt trong setting)
**When** Người dân đã thêm đủ số ảnh tối đa
**Then** Mini App không cho thêm ảnh nữa và báo giới hạn

**Given** màn hình gửi với bất kỳ Loại phản ánh nào, kể cả các Loại của Tiếng ồn và Không khí và mùi hôi
**When** Người dân chưa chọn Loại phản ánh, hoặc chưa có ảnh nào tải lên xong
**Then** Mini App không cho sang bước vị trí và chỉ rõ phần còn thiếu
**And** mô tả là ô nhập chữ, để trống vẫn đi tiếp được

**Given** một ảnh đang tải lên
**When** mất mạng, hoặc backend từ chối ảnh (không phải ảnh, quá dung lượng, vượt hạn mức tải lên)
**Then** ảnh đó hiện trạng thái lỗi kèm `message` của server nếu có, và thử lại hoặc bỏ được
**And** các ảnh đã tải xong và nội dung đã nhập không mất

**Given** điện thoại đặt cỡ chữ hệ thống lớn
**When** mở màn hình gửi
**Then** chữ theo cỡ chữ hệ thống, giao diện tiếng Việt, không phần nào bị che mất nút đi tiếp

**Yêu cầu:** FR-6; NFR-7, NFR-10 (nén ảnh về tối đa 2 MB); AD-14, AD-16, AD-24. Client: Mini App. Thêm khóa setting số ảnh tối đa (mặc định 5) và đưa vào phép chiếu `/config` của Người dân. Bước đăng ký mở khi bấm gửi lần đầu thuộc Story 1.9. Cần: Story 1.1 (`GET /resident/categories`), Story 1.9; kết quả Story 0.2 (S1).
**Đã chốt (cập nhật 24/12/2026):** bắt buộc có ảnh tải lên, vị trí và Loại phản ánh; mô tả không bắt buộc, dài tối đa 300 từ.
**Còn cần chốt:** FR-1 ghi bước đăng ký mở "khi bấm gửi phản ánh lần đầu"; story hiểu là lúc vào màn hình gửi, không phải lúc bấm nút gửi cuối, để Người dân không mất nội dung đã nhập.

### Story 2.3: Ghim vị trí trên bản đồ trong ranh giới phường

Là Người dân,
tôi muốn thấy và kéo ghim vị trí trên bản đồ trước khi gửi,
để phản ánh chỉ đúng nơi có vấn đề và nằm trong phường Hòa Xuân.

**Acceptance Criteria:**

**Given** `deploy/` có cách cắt file PMTiles theo khung của `config/boundary.geojson`
**When** triển khai `demo`
**Then** `/map/` phục vụ file PMTiles, style, font và sprite; request có header `Range` nhận 206
**And** origin của Mini App đọc được `/map/`, và style không trỏ tới tên miền nào khác

**Given** Mini App bản Development mở trên điện thoại thật
**When** mở màn hình bản đồ
**Then** kết quả S6 ghi vào `spikes/zalo-login/KET-QUA.md`: bản đồ có hiện không, dung lượng gói app (dưới 10 MB) và file lớn nhất (dưới 3 MB)
**And** nếu không đạt thì bản đồ dùng Leaflet 1.9.4 cùng `protomaps-leaflet`, đọc cùng file PMTiles; các tiêu chí còn lại không đổi

**Given** Mini App đã lấy `mapStyleUrl` và file ranh giới từ `GET /api/v1/config`
**When** Người dân mở bước vị trí
**Then** thấy bản đồ MapLibre giới hạn trong khung của phường, có dòng ghi công OpenStreetMap và Protomaps
**And** Mini App dùng chính file ranh giới từ `/config`, không đóng gói bản riêng

**Given** bước vị trí chưa có vị trí từ nguồn nào (không có GPS, không ảnh nào có tọa độ EXIF)
**When** Người dân chưa đặt ghim và chưa nhập vị trí
**Then** bước vị trí có thêm ô nhập vị trí; Mini App yêu cầu ghim trên bản đồ hoặc nhập vị trí, và không cho sang bước gửi
**And** không có vị trí mặc định nào được tự điền

**Given** ô nhập vị trí đang mở và Người dân chưa đặt ghim
**When** Người dân nhập vị trí rồi bấm đi tiếp
**Then** Mini App cho sang bước gửi và gửi vị trí đã nhập cùng lệnh gửi, nguồn vị trí là `TEXT`
**And** Mini App không đổi vị trí đã nhập ra tọa độ và không kiểm ranh giới cho vị trí này; backend đổi ra tọa độ khi nhận lệnh gửi (Story 2.4)
**And** nếu backend từ chối vị trí đã nhập (không đổi ra được tọa độ, hoặc tọa độ nằm ngoài phường), Mini App hiện thông báo của backend và đưa Người dân về bước vị trí để nhập lại hoặc thả ghim; ảnh và nội dung đã nhập không mất

**Given** đã có vị trí từ GPS (token vị trí) hoặc từ tọa độ EXIF của ảnh (Story 2.7)
**When** Người dân ở bước vị trí
**Then** ô nhập vị trí bị khóa (disable); Người dân vẫn kéo được ghim

**Given** bản đồ đang mở
**When** Người dân chạm để đặt ghim hoặc kéo ghim sang chỗ khác
**Then** ghim luôn hiển thị, tọa độ `lat`, `lng` (WGS84) cập nhật theo ghim, và nguồn vị trí là `PIN`

**Given** ghim nằm ngoài hợp của ba Khu vực Hòa Xuân, Hòa Châu, Hòa Phước
**When** Người dân bấm đi tiếp
**Then** Mini App không cho sang bước gửi và hiện thông báo giải thích vị trí nằm ngoài phường Hòa Xuân
**And** kéo ghim vào trong ranh giới thì đi tiếp được

**Given** bản đồ không tải được (mất mạng, `/map/` lỗi, hoặc webview không có WebGL)
**When** Người dân mở bước vị trí
**Then** Mini App báo bản đồ không tải được và cho thử lại; ảnh và nội dung đã nhập không mất
**And** khi chưa có tọa độ từ nguồn nào, Người dân vẫn đi tiếp được bằng cách nhập vị trí vào ô nhập; chưa nhập thì Mini App không cho sang bước gửi

**Given** mã nguồn của Mini App
**When** tìm lời gọi tới API đổi tọa độ thành địa chỉ, hoặc đổi vị trí đã nhập thành tọa độ
**Then** không có lời gọi nào; Mini App chỉ tải bản đồ từ máy chủ của dự án

**Yêu cầu:** FR-7 (ghim, nhập vị trí, ranh giới); NFR-8; AD-17, AD-21, AD-24. Client: Mini App. Thêm `mapStyleUrl` vào phép chiếu `/config` của mọi vai trò. Backend kiểm ranh giới lần cuối ở Story 2.4. Cần: Story 0.9 (file ranh giới thật và `/config`), Story 0.16 (môi trường `demo`). S6 kiểm trong chính story này, trước khi viết màn hình ghim.
**Đã chốt (cập nhật 24/12/2026):** (1) Một số ảnh chụp lên không kèm vị trí: khi không có GPS và không ảnh nào có tọa độ EXIF, bước vị trí có thêm ô nhập vị trí (Location); tọa độ lấy sau khi Người dân gửi. Đã có vị trí từ GPS (token vị trí) hoặc EXIF thì ô nhập bị khóa (disable). (2) Vẫn gửi được, với điều kiện Người dân bắt buộc nhập vị trí vào ô nhập hoặc kéo thả ghim trên bản đồ. Hai điểm này thay cách hiểu cũ của story (bước ghim chỉ có bản đồ và ghim; không có bản đồ và chưa có tọa độ thì không gửi được). (3) Vị trí nhập tay có nguồn vị trí `TEXT`; backend đổi ra tọa độ ngay khi nhận lệnh gửi (Story 2.4). Không đổi ra được tọa độ, hoặc ra tọa độ ngoài phường, thì backend từ chối và Mini App yêu cầu Người dân nhập lại hoặc thả ghim. AC phía trên đã sửa theo cả ba điểm.

### Story 2.4: Gửi phản ánh

Là Người dân,
tôi muốn bấm gửi phản ánh đã nhập đủ,
để phản ánh được tạo ngay và tới phường mà không chờ AI.

**Acceptance Criteria:**

**Given** một Người dân đã đăng ký, đã đồng ý phiên bản nội dung hiện hành, có một Loại phản ánh đang hiển thị, từ 1 tới số ảnh tối đa (mặc định 5, đặt trong setting) `uploadId` của chính mình chưa gắn, và một vị trí trong ranh giới (tọa độ, hoặc vị trí nhập tay mà backend đổi ra được tọa độ)
**When** Mini App gửi `POST /api/v1/resident/reports` kèm header `Idempotency-Key`
**Then** backend trả 201 kèm id Phản ánh, trạng thái Submitted, thời điểm gửi, Khu vực và địa chỉ (để trống cho tới Story 2.6)

**Given** lệnh gửi hợp lệ
**When** `submitReport` chạy trong một giao dịch
**Then** có một dòng `report` gồm Người gửi, Loại phản ánh, mô tả, `lat`, `lng`, nguồn vị trí (`GPS`, `EXIF`, `PIN` hoặc `TEXT`), `areaCode` gán từ tọa độ theo `config/boundary.geojson`, và thời điểm backend nhận lệnh (cột địa chỉ do Story 2.6 thêm)
**And** Phản ánh thuộc một Nhóm phản ánh mới một phần tử ở `SUBMITTED`; bảng `report` không có cột trạng thái
**And** các ảnh được gắn vào Phản ánh theo đúng thứ tự gửi lên, qua liên kết ảnh với Phản ánh kèm thứ tự mà story này thêm vào bảng `image`

**Given** lệnh gửi vừa thành công
**When** kiểm DB
**Then** có một sự kiện `CASE` của `core/history` cho việc gửi, tác nhân là Người gửi, liệt kê id Nhóm và id Phản ánh; payload không chứa mô tả, tọa độ, địa chỉ, vị trí nhập tay hay số điện thoại
**And** không có dòng `notification` nào được chèn và backend không gọi AI Module trong request này; bảng `ai_analysis` chưa có ở story này, do Story 3.1 tạo

**Given** một lệnh gửi
**When** thiếu Loại phản ánh, không có ảnh nào, số ảnh vượt số ảnh tối đa trong setting, thiếu vị trí, mô tả vượt số từ tối đa trong setting (mặc định 300), chữ vị trí nhập tay vượt số ký tự tối đa trong setting (mặc định 200), hoặc Loại phản ánh đang ẩn, thuộc Lĩnh vực đang ẩn hay không tồn tại
**Then** backend trả 400 kèm lỗi theo trường và không tạo gì
**And** có một test cho nhánh Loại thuộc Lĩnh vực đang ẩn

**Given** một lệnh gửi có vị trí ngoài ranh giới phường Hòa Xuân
**When** backend kiểm ranh giới
**Then** backend trả 400 với mã `OUT_OF_BOUNDARY` và `message` giải thích vị trí nằm ngoài phường
**And** Mini App hiện `message` đó

**Given** một lệnh gửi có vị trí Người dân nhập tay thay cho tọa độ (Story 2.3)
**When** backend nhận lệnh gửi
**Then** backend đổi vị trí đó ra tọa độ ngay trong request, rồi kiểm ranh giới và gán `areaCode` như với tọa độ gửi lên
**And** dòng `report` lưu tọa độ đổi được, nguồn vị trí `TEXT`, và chữ vị trí Người dân đã nhập
**And** việc đổi chạy trước khi mở giao dịch, qua `integrations/map`: VietMap Geocode v4 lấy `ref_id` của kết quả đầu tiên, rồi Place v4 lấy tọa độ (AD-21)
**And** backend chỉ gọi VietMap sau khi đã đọc `Idempotency-Key` và đã kiểm đăng ký, đồng ý và các trường của lệnh; lệnh bị từ chối ở các bước đó không gọi VietMap (AD-19, AD-21)
**And** log và thông báo lỗi không chứa khóa VietMap, chữ vị trí đã nhập hay URL đã gọi

**Given** một lệnh gửi có vị trí nhập tay
**When** backend không đổi được vị trí đó ra tọa độ, hoặc tọa độ đổi được nằm ngoài ranh giới phường Hòa Xuân
**Then** backend trả 400 với mã `LOCATION_UNRESOLVED` (không đổi được) hoặc `OUT_OF_BOUNDARY` (ngoài phường), kèm `message` giải thích, và không tạo gì
**And** VietMap lỗi, hết hạn mức (423) hoặc quá thời hạn gọi cũng trả `LOCATION_UNRESOLVED`, với `message` gợi ý thả ghim
**And** Mini App hiện `message` đó và đưa Người dân về bước vị trí để nhập lại hoặc thả ghim; ảnh và nội dung đã nhập không mất

**Given** một tài khoản chưa đăng ký, hoặc chưa đồng ý phiên bản nội dung hiện hành
**When** gửi `POST /resident/reports`
**Then** backend trả 409 với mã `NOT_REGISTERED` hoặc `CONSENT_REQUIRED`
**And** Mini App xử lý `CONSENT_REQUIRED` như Story 2.1 (giữ bản nháp, mở bước đồng ý, gửi lại với cùng `Idempotency-Key`), và `NOT_REGISTERED` bằng bước đăng ký của Story 1.9

**Given** một tài khoản không phải `RESIDENT`, hoặc một request không có phiên
**When** gọi `POST /resident/reports`
**Then** backend trả 403, hoặc 401

**Yêu cầu:** FR-6, FR-7 (Khu vực, ranh giới, nguồn vị trí), FR-8 (chặn gửi khi chưa đồng ý); NFR-4; AD-1 (năm điều kiện từ chối lệnh gửi, gồm tài khoản chưa đăng ký), AD-7, AD-9, AD-12, AD-17, AD-19, AD-21 (chỉ backend đổi vị trí ra tọa độ), AD-25. Client: Mini App. Bảng mới: `report` (`core/lifecycle`); thêm cột vào `report_group` khi cần; thêm liên kết ảnh với Phản ánh kèm thứ tự vào bảng `image` (Story 0.10). Mã lỗi mới: `OUT_OF_BOUNDARY`, `LOCATION_UNRESOLVED`, `NOT_REGISTERED`, `CONSENT_REQUIRED`. Story này dựng `integrations/map` và setting thời hạn gọi VietMap (mặc định 2 giây mỗi lần gọi); Story 2.6 dùng lại. Việc gọi `core/routing` trong `submitReport` do Epic 12 thêm. Việc Phản ánh xuất hiện trong danh sách của Người gửi thuộc Epic 9 (FR-31). Cần: Story 1.9, Story 1.1, Story 2.1; khóa VietMap (`CFRMS_VIETMAP_API_KEY`).
**Đã chốt (cập nhật 24/12/2026):** (1) Lệnh gửi nhận thêm vị trí Người dân nhập tay (Story 2.3), nguồn vị trí `TEXT`; backend đổi ra tọa độ ngay khi nhận lệnh gửi. (2) Không đổi ra được tọa độ, hoặc ra tọa độ ngoài phường, thì backend trả 400 và Mini App yêu cầu Người dân nhập lại hoặc thả ghim. AC phía trên đã sửa theo. (3) Mô tả dài tối đa 300 từ (Story 2.2).
**Thêm khi chép vào tài liệu (29/12/2026), chưa phải chốt của nhóm, cần nhóm xác nhận:** gọi Geocode v4 rồi Place v4 trước khi mở giao dịch; thứ tự kiểm trước khi gọi VietMap; không ghi khóa, chữ đã nhập hay URL vào log; VietMap lỗi, hết hạn mức hoặc quá thời hạn trả `LOCATION_UNRESOLVED`; trần 200 ký tự cho chữ vị trí nhập tay.
**Còn cần chốt:** (1) Có lưu chữ vị trí Người dân đã nhập vào `report` không. Story đang hiểu: có lưu, để Cán bộ xem; chữ này không vào payload sự kiện `CASE`, và được ẩn, xóa như địa chỉ (AD-15). (2) Cách đếm từ của mô tả. Story đang hiểu: đếm theo khoảng trắng, kèm một trần ký tự để chặn chuỗi dài không có khoảng trắng. (3) Vị trí nhập tay mơ hồ (tên quán, hẻm, thiếu số nhà) có thể không đổi được, hoặc đổi ra sai chỗ mà vẫn trong phường; tài liệu VietMap không có điểm tin cậy của kết quả. Story đang hiểu: nhận kết quả đầu tiên; Cán bộ thấy nguồn `TEXT` và chữ đã nhập để đối chiếu. (4) Hạn mức VietMap mỗi ngày dùng chung cho cả hệ thống, nên một tài khoản gửi liên tục có thể làm hết hạn mức. Story đang hiểu: chưa giới hạn số lần đổi vị trí của mỗi tài khoản.

### Story 2.5: Gửi lại phản ánh không tạo trùng và kiểm ảnh tải lên

Là Người dân,
tôi muốn gửi lại phản ánh khi mạng chập chờn mà không bị tạo trùng,
để một lần gửi chỉ ra một Phản ánh.

**Acceptance Criteria:**

**Given** một lệnh gửi đã thành công với khóa K
**When** Mini App gửi lại cùng tài khoản, cùng khóa K và cùng nội dung
**Then** backend trả lại Phản ánh đã tạo và không tạo Phản ánh hay Nhóm mới
**And** cùng khóa K nhưng khác nội dung trả 409 với mã `IDEMPOTENCY_KEY_REUSED`
**And** lệnh bị từ chối không để lại khóa, nên gửi lại với cùng khóa sau khi sửa lỗi vẫn chạy

**Given** một lệnh gửi có vị trí nhập tay đã thành công với khóa K, và VietMap đang lỗi
**When** Mini App gửi lại cùng khóa K và cùng nội dung
**Then** backend trả lại Phản ánh đã tạo và không gọi VietMap
**And** mã băm của request tính trên chữ vị trí đã nhập, không tính trên tọa độ đổi được

**Given** một lệnh gửi có `uploadId` do người khác tải lên, hoặc đã gắn vào đối tượng khác, hoặc đã bị dọn
**When** backend kiểm ảnh
**Then** hai trường hợp đầu trả 400 kèm lỗi theo trường; trường hợp đã bị dọn trả mã `UPLOAD_EXPIRED`
**And** không có Phản ánh hay Nhóm nào được tạo
**And** ảnh đã gắn vào Phản ánh không bị tác vụ dọn của Story 0.11 xóa

**Given** hai lệnh gửi cùng khóa K đến cùng lúc
**When** cả hai chạy
**Then** chỉ một Phản ánh được tạo và cả hai nhận cùng kết quả, kể cả khi một trong hai lệnh gọi VietMap thất bại (backend đọc lại khóa trước khi trả lỗi, AD-19 quy tắc 7)

**Yêu cầu:** FR-6; NFR-10; AD-14, AD-19, AD-21 (quy tắc 5). Client: Mini App. Cần: Story 2.4.

### Story 2.6: Địa chỉ từ tọa độ, màn hình xác nhận và thời gian nhận

Là Người dân,
tôi muốn thấy màn hình xác nhận có địa chỉ và thời điểm gửi ngay sau khi bấm gửi,
để tôi biết phản ánh đã tới phường mà không phải chờ.

**Acceptance Criteria:**

**Given** tọa độ hợp lệ từ `GPS`, `EXIF` hoặc `PIN`
**When** backend xử lý lệnh gửi
**Then** `integrations/map` gọi VietMap Reverse v4 (`display_type=1`, địa chỉ hai cấp) trước khi mở giao dịch, và lưu trường `display` của kết quả đầu tiên vào Phản ánh
**And** nếu VietMap lỗi, trả mảng rỗng, hết hạn mức (423) hoặc quá thời hạn gọi (đặt trong setting, mặc định 2 giây) thì địa chỉ để trống và lệnh gửi vẫn thành công
**And** log và thông báo lỗi không chứa khóa VietMap, tọa độ hay URL đã gọi

**Given** vị trí nhập tay (`TEXT`) đã đổi ra tọa độ ở Story 2.4
**When** backend xử lý lệnh gửi
**Then** địa chỉ lấy từ trường `display` của Place v4, và backend không gọi Reverse; một lệnh gửi gọi VietMap nhiều nhất hai lần

**Given** backend trả 201 cho lệnh gửi
**When** Mini App nhận kết quả
**Then** Mini App hiện màn hình xác nhận đã nhận phản ánh, có trạng thái Submitted, thời điểm gửi và địa chỉ nếu có

**Given** môi trường `demo` và AI Module đang tắt
**When** đo thời gian từ lúc Mini App gửi lệnh (ảnh đã tải xong) tới lúc nhận 201, ít nhất 20 lần
**Then** 95% lần gửi nhận xác nhận trong 5 giây, và kết quả đo được ghi lại trong repo
**And** VietMap treo không làm vượt ngưỡng này, kể cả với vị trí nhập tay (hai lần gọi)

**Yêu cầu:** FR-7 (địa chỉ); NFR-1; AD-21. Client: Mini App. Thêm cột địa chỉ (cho phép rỗng) vào `report` (`core/lifecycle`); VietMap gọi qua `integrations/map`. Cần: Story 2.4, Story 0.16 (môi trường `demo`).
**Cần chốt:** (1) FR-7 không nói địa chỉ hiển thị cho ai, lúc nào; story hiện địa chỉ ở màn hình xác nhận sau khi gửi (xem Story 2.3). (2) Thời hạn gọi VietMap mặc định 2 giây và số lần đo tối thiểu 20 là do story đặt; nhóm chốt. (3) VietMap có cho lưu địa chỉ vào Phản ánh và hiện nó cạnh bản đồ khác không (M4); không cho thì không lưu địa chỉ, chỉ hiện Khu vực.

### Story 2.7: Lấy vị trí từ GPS và EXIF của ảnh

Là Người dân,
tôi muốn Mini App tự lấy vị trí từ GPS, hoặc từ ảnh tôi chụp khi GPS không có,
để tôi không phải tự tìm chỗ trên bản đồ.

**Acceptance Criteria:**

**Given** kết quả S2 ghi `getLocation` chạy được và Người dân cho quyền vị trí
**When** Người dân mở bước vị trí
**Then** Mini App gọi `getLocation` rồi gửi token tới `POST /api/v1/resident/location/resolve`
**And** backend đổi token qua Zalo Graph `/v2.0/me/info` và trả `lat`, `lng`
**And** ghim hiện tại tọa độ đó để Người dân xác nhận, nguồn vị trí là `GPS`

**Given** Người dân từ chối quyền vị trí, GPS không có, hoặc việc đổi token thất bại
**When** trong các ảnh đã thêm có ảnh mang tọa độ EXIF
**Then** Mini App dùng tọa độ của ảnh đầu tiên có tọa độ, theo thứ tự ảnh đã thêm, và hiện thành ghim để Người dân xác nhận hoặc kéo lại
**And** nguồn vị trí là `EXIF`

**Given** không có GPS và không ảnh nào có tọa độ EXIF
**When** Người dân mở bước vị trí
**Then** Mini App yêu cầu ghim trên bản đồ hoặc nhập vị trí, như Story 2.3

**Given** một ảnh vừa được chọn
**When** Mini App xử lý ảnh
**Then** tọa độ EXIF được đọc trên máy bằng `exifr` trước khi nén, trong `apps/mini-app/src/zalo`
**And** backend không đọc EXIF; ảnh lưu ở backend không còn metadata

**Given** ghim đang ở vị trí lấy từ GPS hoặc EXIF
**When** Người dân kéo ghim sang chỗ khác
**Then** nguồn vị trí gửi lên là `PIN`

**Given** vị trí lấy từ GPS hoặc EXIF nằm ngoài ranh giới phường
**When** Người dân bấm đi tiếp
**Then** Mini App chặn và giải thích như Story 2.3; vị trí từ mọi nguồn đều bị kiểm ranh giới như nhau

**Given** bản đồ không tải được (Story 2.3) và đã có tọa độ từ GPS hoặc EXIF nằm trong ranh giới phường
**When** Người dân bấm đi tiếp
**Then** Mini App cho sang bước gửi với tọa độ đó, nguồn vị trí là `GPS` hoặc `EXIF`
**And** bước vị trí ghi rõ bản đồ không hiển thị được và vị trí lấy từ GPS hoặc từ ảnh

**Given** Story 0.2 kết luận `getLocation` không chạy trên bản Development (S2), hoặc ảnh từ `chooseImage` không còn EXIF (S10)
**When** Người dân mở bước vị trí
**Then** nhánh không chạy được bị tắt: thiếu GPS thì đi thẳng tới EXIF, rồi ghim hoặc nhập vị trí; thiếu EXIF thì còn GPS, ghim hoặc nhập vị trí

**Given** `POST /resident/location/resolve`
**When** token sai hoặc hết hạn, hoặc người gọi không phải `RESIDENT`
**Then** backend trả lỗi có mã cho token, hoặc 403 cho sai vai trò
**And** backend không lưu tọa độ ở bước này và không ghi tọa độ vào log

**Yêu cầu:** FR-7 (thứ tự GPS, EXIF, ghim; nguồn vị trí); AD-6, AD-14, AD-22, AD-24; S2, S10. Client: Mini App. Cần: Story 2.3; kết quả Story 0.2 (S2, S10).
**Đã chốt (cập nhật 24/12/2026):** làm theo thứ tự GPS → EXIF → ghim của FR-7, đúng như AC phía trên. Bỏ phương án ưu tiên vị trí của ảnh (ảnh chụp ở điểm A, Người dân đang ở điểm B thì kéo bản đồ sang A). Không có GPS và không ảnh nào có tọa độ EXIF thì Người dân ghim trên bản đồ hoặc nhập vị trí (Story 2.3).
**Còn cần chốt:** (1) PRD không nói nguồn vị trí là gì khi Người dân kéo ghim khỏi vị trí GPS hoặc EXIF; story ghi nguồn là `PIN`. (2) Khi bản đồ không tải được mà đã có tọa độ GPS hoặc EXIF, PRD không nói cho gửi hay chặn (xem "Đã chốt" của Story 2.3). Story đang hiểu: cho gửi, theo câu "nếu Map Service lỗi, vẫn gửi được với tọa độ" của FR-7; khi đó Người dân không xác nhận được ghim trên bản đồ.

### Story 2.8: Giữ bản nháp và gửi lại khi mất mạng

Là Người dân,
tôi muốn phản ánh gửi chưa được vì mất mạng được giữ lại trên điện thoại để gửi lại,
để tôi không phải nhập lại từ đầu.

**Acceptance Criteria:**

**Given** Người dân bấm gửi ở Story 2.4 và lệnh mang `Idempotency-Key` (Story 2.5)
**When** lệnh thất bại vì mất mạng hoặc không nhận được phản hồi
**Then** phản ánh được giữ làm bản nháp trên điện thoại qua hàng đợi gửi lại của vỏ Mini App, kèm đúng `Idempotency-Key` đã dùng
**And** Mini App báo chưa gửi được và có nút thử lại

**Given** một bản nháp chờ gửi lại
**When** Người dân bấm thử lại khi đã có mạng
**Then** Mini App tải các ảnh chưa tải xong trước, rồi gửi lệnh với cùng `Idempotency-Key`
**And** nếu lần gửi trước thật ra đã tới backend thì backend trả lại Phản ánh đã tạo; không có Phản ánh trùng
**And** gửi thành công thì bản nháp bị xóa và Mini App hiện màn hình xác nhận của Story 2.6

**Given** một bản nháp và Mini App bị tắt hẳn
**When** mở lại Mini App
**Then** bản nháp còn đúng những phần mà Story 0.3 (S8) kết luận là sống qua khởi động lại
**And** nếu ảnh chưa tải lên không còn, Mini App yêu cầu Người dân chọn lại ảnh, giữ Loại phản ánh, mô tả và vị trí

**Given** một bản nháp có `uploadId` đã bị tác vụ dọn xóa
**When** gửi lại và backend trả mã `UPLOAD_EXPIRED`
**Then** Mini App giữ bản nháp, yêu cầu chọn lại ảnh, rồi gửi lại được

**Given** một bản nháp
**When** gửi lại và backend từ chối vì lý do nghiệp vụ (vị trí ngoài ranh giới, vị trí nhập tay không đổi ra được tọa độ, Loại phản ánh đã ẩn)
**Then** Mini App không tự gửi lại, giữ bản nháp, hiện `message` của server để Người dân sửa
**And** sau khi sửa, Người dân gửi lại được từ chính bản nháp đó

**Given** một bản nháp
**When** gửi lại và backend trả `CONSENT_REQUIRED` hoặc `NOT_REGISTERED`
**Then** Mini App giữ bản nháp và mở bước đồng ý (Story 2.1) hoặc bước đăng ký (Story 1.9)
**And** xong bước đó, Mini App gửi lại từ chính bản nháp với cùng `Idempotency-Key`

**Given** token phiên hết hạn trong lúc gửi lại
**When** backend trả 401
**Then** vỏ đăng nhập lại ngầm rồi gửi lại lệnh, bản nháp không mất

**Given** Người dân bấm gửi nhưng không đồng ý ở bước đồng ý (Story 2.1)
**When** Mini App quay lại màn hình trước
**Then** phản ánh được giữ làm bản nháp trên điện thoại, tối đa 24 giờ, và Mini App không tự gửi
**And** Người dân mở bản nháp, đồng ý, rồi gửi được từ chính bản nháp đó

**Given** một bản nháp đã giữ quá 24 giờ
**When** Người dân mở Mini App
**Then** bản nháp bị xóa khỏi điện thoại

**Given** một bản nháp
**When** Người dân chọn xóa bản nháp
**Then** bản nháp bị xóa khỏi điện thoại
**And** backend không có endpoint nào cho bản nháp; bản nháp chỉ tồn tại trên máy

**Yêu cầu:** FR-6 (giữ bản nháp khi gửi thất bại vì mất mạng); NFR-10; AD-14, AD-19; S8. Client: Mini App; dùng khung hàng đợi gửi lại của Story 0.13. Cần: Story 2.4, Story 2.5, Story 2.6; kết quả Story 0.3 (S8).
**Đã chốt (cập nhật 24/12/2026):** bản nháp giữ tối đa 24 giờ, gồm toàn bộ dữ liệu của phản ánh (Loại phản ánh, mô tả, ảnh, vị trí).
**Còn cần chốt:** giá trị mặc định của thời hạn giữ ảnh chưa gắn. AD-14 đòi thời hạn này không ngắn hơn thời gian client giữ bản nháp, tức từ 24 giờ trở lên. `settings-default.json` đang đặt 72 giờ (`unattached_upload_ttl_hours`), đã thỏa; nhóm xác nhận giá trị này.

## Epic 3: Phân tích tự động

AI Module phân tích mỗi phản ánh mới sau khi gửi: gắn cờ ảnh có thể không hợp lệ, đề xuất gom phản ánh cùng hiện trường, gợi ý mức ưu tiên và nhãn nguy hại cho Lĩnh vực thí điểm, gắn Nhãn ảnh. Khi AI lỗi, phản ánh vẫn vào Hàng chờ với nhãn "chưa phân tích".

Epic này phủ FR-9, FR-10, FR-11, FR-12, FR-50, FR-60 và NFR-2, NFR-8, NFR-9. Nó thay response giả của Story 0.15 bằng model thật, và mang phần đánh giá nghiên cứu ở PRD §6 (RQ-1 đến RQ-4; SM-R1, SM-R2, SM-R3, SM-R5). Epic không thêm route HTTP nào vào backend: mọi việc chạy trong tác vụ gửi AI. Màn hình dùng kết quả thuộc epic khác: Hàng chờ, quyết định Đề xuất gom và Ảnh bị gắn cờ ở Epic 4; Mức gợi ý cạnh ô chọn Mức cuối ở Epic 5; Cờ nguy hại từ nhãn và gợi ý sửa Loại phản ánh ở Epic 12. Story 3.12, 3.13 (Cắt-2) và 3.14 (Cắt-8) đứng cuối để bỏ được khi trễ; không story nào khác dựa vào chúng.

### Story 3.1: Gửi Phản ánh sang AI Module và suy ra nhãn trạng thái phân tích

Là Admin,
tôi muốn mọi Phản ánh mới vào Hàng chờ ngay, được gửi sang AI Module ở nền và được thử lại khi AI Module lỗi,
để việc duyệt không phụ thuộc AI và tôi biết Phản ánh nào chưa được phân tích.

**Acceptance Criteria:**

**Given** một Phản ánh vừa gửi, Nhóm của nó ở Submitted, và AI Module (response giả của Story 0.15) đang chạy
**When** tác vụ gửi AI trong `jobs/` chạy
**Then** tác vụ tạo một dòng `ai_analysis` cho lần thử, có thời điểm bắt đầu, rồi gọi `POST /v1/analyze` ngoài giao dịch
**And** khi có response, trong một giao dịch: lệnh `applyAnalysis` chạy trước, rồi `modules/analysis` lưu kết quả thô, thời điểm kết thúc, phiên bản model, thời gian xử lý do AI Module báo, và đánh dấu lần thử đã áp
**And** Nhóm vẫn ở Submitted; lệnh gửi phản ánh của Epic 2 không gọi AI Module và không ghi dòng `ai_analysis` nào

**Given** một Phản ánh cần phân tích
**When** tác vụ dựng request
**Then** request đúng schema của hợp đồng ở Story 0.15: dữ kiện của Phản ánh, URL ảnh dạng `/files/:id` có chữ ký, các ngưỡng đọc qua `core/settings`, cờ phạm vi, tập so sánh
**And** cờ phạm vi do backend tính: bật khi Loại phản ánh của Phản ánh thuộc Lĩnh vực thí điểm (mã nằm trong cấu hình triển khai)
**And** ở story này tập so sánh rỗng; Story 3.3 điền

**Given** AI Module bị tắt, trả lỗi, trả response sai schema (kể cả có trường lạ), hoặc không trả lời trong thời hạn chờ của lời gọi
**When** tác vụ gọi AI Module
**Then** lần thử được ghi là lỗi, kèm mã lỗi và thời điểm kết thúc, bằng một use case riêng đã commit
**And** `applyAnalysis` không chạy cho lần thử đó
**And** Phản ánh vẫn ở Submitted trong Nhóm của nó, và tác vụ xử lý tiếp Phản ánh kế

**Given** một Phản ánh chưa có lần phân tích thành công
**When** module khác đọc trạng thái phân tích qua view SQL do `modules/analysis` công bố
**Then** view trả "đang phân tích" khi chưa quá thời hạn kể từ lúc gửi (mặc định 10 phút theo NFR-2, đặt trong setting), và "chưa phân tích" khi đã quá
**And** Phản ánh đã có lần phân tích thành công không mang nhãn nào trong hai nhãn này
**And** DB không có cột cờ nào lưu nhãn: nhãn chỉ suy ra từ các dòng `ai_analysis` và setting

**Given** một Phản ánh có lần thử gần nhất bị lỗi hoặc quá thời hạn chờ, và Nhóm của nó còn ở Submitted
**When** đã qua khoảng giãn cách thử lại (đặt trong setting) và tác vụ chạy
**Then** tác vụ tạo một lần thử mới
**And** khi AI Module hoạt động trở lại, Phản ánh "chưa phân tích" có kết quả và mất nhãn

**Given** một Phản ánh có lần thử lỗi và Nhóm của nó đã rời Submitted
**When** tác vụ chạy
**Then** tác vụ không tạo lần thử mới cho Phản ánh đó
**And** Phản ánh đang ẩn (Rejected) không được tạo lần thử nào

**Given** kết quả về sau khi Phản ánh đã bị từ chối, hoặc sau khi đã có một lần thử mới hơn của cùng Phản ánh
**When** use case áp kết quả chạy
**Then** `applyAnalysis` trả "bỏ qua" thay vì báo lỗi, và không đổi dòng nào của `core/lifecycle`
**And** kết quả của lần thử vẫn được lưu; chỉ lần thử mới nhất, chưa áp, của mỗi Phản ánh được đưa vào `applyAnalysis`

**Given** một Phản ánh "đang phân tích" hoặc "chưa phân tích"
**When** Admin hoặc Cán bộ phường chạy một lệnh của `core/lifecycle` trên Nhóm (tiếp nhận, từ chối, đặt Mức cuối, giao Nhiệm vụ)
**Then** lệnh không bị từ chối vì trạng thái phân tích: không lệnh nào của `core/lifecycle` đọc `ai_analysis`
**And** có một test tích hợp áp kết quả phân tích sau khi Nhóm đã sang Received mà không lỗi và không đổi trạng thái Nhóm

**Given** hai bản của tác vụ gửi AI cùng chạy
**When** cả hai tìm Phản ánh cần phân tích
**Then** chỉ một bản nhận được việc; mỗi lần chạy ghi một dòng `job_run` và xử lý tối đa số mục trong setting
**And** `GET /api/v1/health` có lần chạy gần nhất của tác vụ gửi AI
**And** story không thêm route nào vào backend

**Yêu cầu:** FR-12; NFR-2, NFR-9; AD-11, AD-12, AD-13, AD-25, AD-27. Bảng `ai_analysis` do `modules/analysis` tạo và ghi. Lệnh `applyAnalysis` của `core/lifecycle` do epic này viết; ở story này lệnh chỉ khóa Nhóm, kiểm Phản ánh và trả "đã áp" hoặc "bỏ qua". Hàng chờ (Epic 4, FR-13) hiển thị hai nhãn bằng cách đọc view của story này. Cần: Story 0.8, 0.9, 0.10, 0.11, 0.15; Epic 2.
**Cần chốt:** (1) PRD và kiến trúc không nêu giá trị mặc định của khoảng giãn cách thử lại và thời hạn chờ một lời gọi AI. Story đặt giá trị tạm trong `config/seed`; nhóm chốt sau khi đo ở Story 3.8. (2) NFR-2 không nêu mốc bắt đầu của 10 phút. Story hiểu là tính từ lúc Phản ánh được gửi. (3) FR-12 chỉ nói phân tích lại khi Phản ánh còn ở Submitted; không nói về Phản ánh chưa có lần thử nào mà Nhóm đã được tiếp nhận. Story theo AD-12: vẫn tạo lần thử đầu, không thử lại.

### Story 3.2: Chốt giấy phép, dataset và bộ ảnh đánh giá

Là người làm phần phân tích tự động,
tôi muốn giấy phép của từng model và dataset được chốt, và có một bộ ảnh đánh giá đã gán nhãn,
để việc huấn luyện và đánh giá ở các story sau không vi phạm giấy phép và không chỉnh tiêu chí theo kết quả model.

**Acceptance Criteria:**

**Given** file `services/ai/MODELS.md` có từ Story 0.15
**When** story xong
**Then** file có một mục cho từng model và thư viện (trọng số CLIP `openai/clip-vit-base-patch32`, `transformers`, YOLOv8n, `ultralytics`, PyTorch) và từng dataset ứng viên (TACO, TrashNet, UrbanDumpSight, và bộ khác nếu nhóm thêm): nguồn tải, giấy phép, điều kiện dùng, quyết định dùng hay không kèm lý do
**And** UrbanDumpSight và TACO có kết luận rõ cho R6: có link tải và giấy phép dùng được, hoặc bị loại
**And** mã và trọng số của model nào ngoài CLIP và YOLOv8n chỉ được ghi "dùng" khi theo Apache-2.0, MIT hoặc BSD, hoặc khi có quyết định bằng văn bản của nhóm và GVHD

**Given** nhóm đã chốt M5 ngày 27/11/2026: mã trên nhánh `main` công bố theo AGPL-3.0
**When** nhóm định huấn luyện YOLOv8n
**Then** việc huấn luyện chưa được bắt đầu cho tới khi `MODELS.md` có một mục ghi quyết định M5, kèm ngày chốt (27/11/2026); không cần văn bản xác nhận riêng (người dùng chốt 27/11/2026)
**And** mục đó ghi phạm vi: toàn bộ mã trên nhánh `main`
**And** gốc repo đã có file `LICENSE` AGPL-3.0 (Story 0.5)

**Given** một file danh sách giấy phép được phép trong repo
**When** CI quét phụ thuộc của `apps/api`, `apps/web`, `apps/mini-app`, `apps/mobile` và `services/ai`
**Then** CI báo lỗi khi gặp giấy phép không có trong danh sách, hoặc không tương thích với AGPL-3.0
**And** `services/ai` dùng danh sách chặt hơn theo AD-23 quy tắc 3
**And** giấy phép của `zmp-sdk`, `zmp-ui` và JTS được xác nhận lại từ file `LICENSE` của chính gói

**Given** danh sách lớp cần nhận diện: rác thường, rác xây dựng, rác cồng kềnh, và ít nhất pin, ắc quy, bóng đèn huỳnh quang, can hoặc chai hóa chất, kim tiêm, bơm tiêm, bông băng y tế, chai lọ thuốc
**When** đối chiếu với các dataset được ghi "dùng"
**Then** `MODELS.md` có bảng ghi từng lớp lấy từ dataset nào
**And** lớp không có nguồn dữ liệu được ghi "chưa có dữ liệu"

**Given** bộ ảnh đánh giá do nhóm tự chụp ở nơi công cộng tại Hòa Xuân, mỗi điểm nhiều góc
**When** chạy script kiểm manifest trong `services/ai/eval`
**Then** mỗi ảnh trong manifest có: mã băm của file, nhãn hiện trường (các ảnh cùng một điểm mang cùng nhãn), Lĩnh vực và Loại phản ánh, tọa độ, thời điểm chụp, loại rác, Mức ưu tiên
**And** ảnh có vật nguy hại hoặc y tế là ảnh dàn dựng bằng vật mẫu an toàn (vỏ pin, chai rỗng dán nhãn, bơm tiêm chưa dùng), có nhãn "nguy hại" hoặc "y tế" theo ảnh
**And** script báo lỗi khi một ảnh thiếu nhãn, trùng mã băm, hoặc file không khớp mã băm

**Given** manifest của bộ ảnh đánh giá và danh sách ảnh huấn luyện
**When** chạy script kiểm
**Then** không ảnh nào của bộ đánh giá có trong dữ liệu huấn luyện
**And** cả hai bộ không chứa ảnh của Phản ánh thật, kể cả Phản ánh Rejected và ảnh bị loại (FR-41)
**And** file ảnh của bộ đánh giá không nằm trong repo; repo chỉ có manifest và ghi nơi lưu

**Given** file tiêu chí ưu tiên do nhóm viết (suy Mức ưu tiên từ độ đa dạng của rác và việc có rác đặc biệt: nguy hại, y tế, xây dựng, cồng kềnh)
**When** xem lịch sử git
**Then** file tiêu chí và nhãn Mức ưu tiên của bộ đánh giá được commit trước mọi báo cáo chạy model trên bộ đánh giá (SM-C4)
**And** file tiêu chí ghi ngày GVHD duyệt
**And** file tiêu chí xếp rác "nguy hại" và "y tế" ở mức Cao (PRD §8.2)
**And** một phần bộ đánh giá có thêm nhãn do một người ngoài nhóm gán độc lập theo cùng tiêu chí, ghi ở cột riêng của manifest

**Yêu cầu:** PRD §6 (Dữ liệu, Quy tắc đánh giá), §8.1; FR-41; AD-23 (quy tắc 2, 3); R6, R10, M5; SM-C4; mục Deferred "Danh sách giấy phép được phép" của kiến trúc. Ảnh không hợp lệ cho Sàng lọc thuộc Story 3.13; ảnh cho nhãn "thoát nước" thuộc Story 3.14. Cần: Story 0.15.
**Cần chốt:** (1) Cỡ bộ ảnh đánh giá còn mở ở PRD §6; story không đặt số, báo cáo ghi số ảnh thật theo từng Lĩnh vực. (2) Cách xử lý mặt người và biển số trong ảnh tự chụp còn mở (§8.1); story hiểu là không đưa vào bộ đánh giá ảnh thấy rõ mặt người hoặc biển số. (3) Có công bố bộ ảnh không (câu 19); story hiểu là chưa công bố. (4) Ảnh đánh giá Gom nhóm cho ba Lĩnh vực không có AI ảnh còn mở; story không bắt buộc có.

### Story 3.3: So ảnh của Phản ánh mới với các Nhóm đang mở

Là Admin,
tôi muốn AI Module so Phản ánh mới với các Nhóm phản ánh đang mở gần đó theo vị trí, Loại phản ánh và ảnh,
để hệ thống tìm được Nhóm cùng hiện trường mà tôi không phải tự dò.

**Acceptance Criteria:**

**Given** một Phản ánh mới và các Nhóm: Nhóm đang mở (Submitted, Received hoặc In Progress) trong bán kính thô, Nhóm đang mở ngoài bán kính thô, Nhóm Completed hoặc Closed trong bán kính, và chính Nhóm của Phản ánh
**When** tác vụ gửi AI dựng request
**Then** tập so sánh chỉ gồm các Nhóm đang mở trong bán kính thô, không gồm Nhóm của chính Phản ánh; mỗi Nhóm kèm Loại phản ánh, vị trí, thời điểm và dấu vân tay ảnh của các Phản ánh trong Nhóm
**And** bán kính thô và ba ngưỡng (khoảng cách, khoảng thời gian, độ giống ảnh) đọc qua `core/settings` và đi trong request
**And** ảnh đang ẩn hoặc bị loại không vào tập so sánh (AD-15); dấu vân tay khác phiên bản hiện hành không được gửi

**Given** một request có URL ảnh có chữ ký
**When** AI Module phân tích
**Then** AI Module tải ảnh qua URL trong request, tính dấu vân tay của từng ảnh bằng CLIP `openai/clip-vit-base-patch32` qua `transformers`, và trả dấu vân tay kèm phiên bản
**And** `modules/analysis` lưu dấu vân tay và phiên bản vào `image_ai_result`
**And** AI Module không tải được ảnh thì trả lỗi; lần thử được ghi lỗi và thử lại theo Story 3.1

**Given** các Nhóm trong tập so sánh
**When** hàm gom trong `services/ai/pipelines` chạy
**Then** Nhóm nào không qua ngưỡng khoảng cách, điều kiện Loại phản ánh hoặc ngưỡng khoảng thời gian thì không được so ảnh
**And** trong các Nhóm còn lại, Nhóm đích là Nhóm có điểm giống ảnh cao nhất và đạt ngưỡng độ giống ảnh
**And** response có nhiều nhất một Nhóm đích kèm điểm; không Nhóm nào đạt thì không có Nhóm đích

**Given** các Phản ánh thuộc cả 5 Lĩnh vực
**When** AI Module phân tích
**Then** so ảnh chạy cho mọi Phản ánh, không phụ thuộc cờ phạm vi
**And** mã nguồn `services/ai` không chứa mã Lĩnh vực nào

**Given** AI Module vừa xử lý xong một request
**When** kiểm đĩa và bộ nhớ của AI Module
**Then** không còn ảnh hay vector nào của request đó
**And** khởi động lại AI Module rồi gửi lại cùng request cho cùng kết quả

**Given** container AI Module không có đường ra Internet
**When** gọi `POST /v1/analyze`
**Then** AI Module vẫn phân tích được, vì trọng số nạp từ file cục bộ (NFR-8)
**And** toàn bộ logic nằm trong `services/ai/pipelines`; lớp API chỉ gọi vào đó

**Given** `MODELS.md`
**When** story xong
**Then** file ghi cấu tạo của dấu vân tay ảnh và phiên bản của nó
**And** nếu hợp đồng AI đổi, fixture trong `contracts/ai-fixtures` và lớp ở cả hai phía được sửa trong cùng pull request

**Given** một Phản ánh có kết quả thô và dấu vân tay đã lưu
**When** gọi hàm xóa của `modules/analysis` cho Phản ánh đó
**Then** kết quả thô và dấu vân tay bị xóa; gọi lại nhiều lần cho cùng kết quả
**And** tác vụ gọi hàm này khi tới hạn xóa thuộc Epic 11

**Yêu cầu:** FR-10; NFR-8; AD-1, AD-11, AD-14, AD-15, AD-23. Bảng `image_ai_result` do `modules/analysis` tạo và ghi, mỗi ảnh nhiều nhất một dòng. Các ngưỡng ở story này là giá trị tạm; Story 3.11 thay bằng giá trị chọn qua đánh giá. Cần: Story 3.1, 3.2.
**Cần chốt:** (1) PRD ghi lọc theo "Loại phản ánh" nhưng không nói là trùng Loại phản ánh hay cùng Lĩnh vực, và một Nhóm có thể có nhiều Loại. Story hiểu là Phản ánh mới trùng Loại phản ánh với ít nhất một Phản ánh của Nhóm; cách so là tham số của hàm gom để Story 3.9 đo cả hai. (2) PRD không nêu khoảng thời gian tính giữa Phản ánh mới và mốc nào của Nhóm. Story hiểu là Phản ánh gửi gần nhất của Nhóm.

### Story 3.4: Tạo Đề xuất gom từ kết quả phân tích

Là Admin,
tôi muốn hệ thống tạo Đề xuất gom nối Phản ánh mới với Nhóm phản ánh đang mở mà AI Module tìm được,
để tôi chỉ phải xác nhận hoặc bác thay vì tự tìm Phản ánh trùng.

**Acceptance Criteria:**

**Given** một Phản ánh còn một mình trong Nhóm ở Submitted, và kết quả phân tích có Nhóm đích đang ở Submitted, Received hoặc In Progress
**When** `applyAnalysis` chạy
**Then** lệnh khóa Nhóm hiện tại và Nhóm đích theo id tăng dần, rồi tạo một dòng `merge_proposal` ở trạng thái chờ duyệt, ghi Phản ánh, Nhóm đích, điểm và phiên bản model
**And** Phản ánh vẫn ở nhóm một phần tử của nó, ở Submitted; trạng thái của hai Nhóm không đổi
**And** lệnh ghi một sự kiện lịch sử phạm vi `CASE`, tác nhân `AI`, liệt kê id hai Nhóm và id Phản ánh; payload chỉ có id
**And** không dòng thông báo nào được chèn

**Given** kết quả phân tích có Nhóm đích không còn là Nhóm phản ánh đang mở (đã Completed hoặc Closed) lúc lệnh nạp lại trạng thái trong khóa
**When** `applyAnalysis` chạy
**Then** không Đề xuất gom nào được tạo
**And** lệnh trả "bỏ qua" cho phần gom, không báo lỗi; phần còn lại của kết quả vẫn được lưu

**Given** Phản ánh không còn một mình trong Nhóm, hoặc Nhóm của nó đã rời Submitted
**When** `applyAnalysis` chạy
**Then** không Đề xuất gom nào được tạo

**Given** Phản ánh đã có một Đề xuất gom chờ duyệt, hoặc đã có một Đề xuất gom được Admin quyết định
**When** một kết quả phân tích mới của Phản ánh đó được áp
**Then** không Đề xuất gom mới nào được tạo, và Đề xuất gom đã quyết không được mở lại
**And** DB có chỉ mục duy nhất một phần: mỗi Phản ánh có nhiều nhất một Đề xuất gom chờ duyệt

**Given** kết quả phân tích không có Nhóm đích
**When** `applyAnalysis` chạy
**Then** không Đề xuất gom nào được tạo và Phản ánh ở lại nhóm một phần tử

**Given** một Đề xuất gom đã tạo
**When** Admin quyết định nó ở Epic 4
**Then** dòng đề xuất của AI vẫn còn nguyên: cột do AI ghi (Phản ánh, Nhóm đích, điểm, thời điểm tạo) tách khỏi cột quyết định của Admin, đủ để tính SM-2
**And** dòng `merge_proposal` không bao giờ bị xóa

**Given** use case áp kết quả chạy hai lần cho cùng một lần thử
**When** lần hai chạy
**Then** lần thử đã được đánh dấu đã áp nên `applyAnalysis` trả "bỏ qua" và không tạo dòng trùng

**Yêu cầu:** FR-10; AD-7, AD-9, AD-12, AD-25; SM-2. Story này tạo bảng `merge_proposal`, do `core/lifecycle` ghi qua `applyAnalysis`. Nhãn "đề xuất gom" trong Hàng chờ thuộc Epic 4 (FR-13); xác nhận hoặc bác bằng `decideMergeProposal` thuộc Epic 4 (FR-14), Epic 4 thêm cột quyết định. Chuyển Cờ nguy hại khi gộp thuộc Epic 12. Cần: Story 3.1, 3.3.
**Cần chốt:** PRD không nêu việc gì xảy ra khi Admin đã bác một Đề xuất gom rồi AI Module chạy lại và tìm ra Nhóm đích khác. Story hiểu là không tạo Đề xuất gom mới cho Phản ánh đã có đề xuất được quyết; Admin gộp tay nếu cần (FR-14).

### Story 3.5: Huấn luyện model nhận diện loại rác

Là người làm phần phân tích tự động,
tôi muốn một model YOLOv8n đã tinh chỉnh trên dataset công khai để nhận diện loại rác,
để Mức gợi ý và nhãn nguy hại, y tế có đầu vào thật.

**Acceptance Criteria:**

**Given** M5 đã chốt và ghi trong `MODELS.md` (Story 3.2)
**When** chạy script huấn luyện trong `services/ai/pipelines`
**Then** script tinh chỉnh YOLOv8n trên các dataset được ghi "dùng" trong `MODELS.md`, và chỉ các dataset đó
**And** cấu hình huấn luyện (dataset và phiên bản, danh sách lớp, seed, siêu tham số) nằm trong repo; chạy lại được bằng một lệnh

**Given** danh sách lớp của model
**When** đối chiếu với bảng lớp ở `MODELS.md`
**Then** model có lớp cho rác thường, rác xây dựng, rác cồng kềnh, và các lớp nguy hại, y tế có dữ liệu
**And** mỗi lớp được gán vào đúng một nhóm: thường, xây dựng, cồng kềnh, nguy hại, y tế; bảng gán nằm trong `pipelines`

**Given** tập kiểm tách từ dataset công khai
**When** huấn luyện xong
**Then** script ghi precision, recall và mAP theo từng lớp vào một file báo cáo trong `services/ai/eval`
**And** báo cáo ghi số đo thật, kể cả khi thấp; story không đặt mức tối thiểu

**Given** file trọng số sau huấn luyện
**When** AI Module khởi động
**Then** AI Module nạp trọng số từ file cục bộ, và `GET /health` trả phiên bản model
**And** `MODELS.md` ghi mã băm của file trọng số, dataset đã dùng và ngày huấn luyện
**And** `ultralytics` chỉ được import trong `services/ai/pipelines`

**Given** một ảnh có rác
**When** gọi hàm nhận diện trong `pipelines` với một ngưỡng độ tin cậy
**Then** hàm trả danh sách loại rác (chuỗi), mỗi loại kèm độ tin cậy và nhóm của nó
**And** ngưỡng là tham số của hàm, không viết cứng

**Yêu cầu:** FR-11, FR-50; RQ-1; AD-11, AD-23; NFR-8; R10. Đánh giá trên ảnh Hòa Xuân thuộc Story 3.10. Cần: Story 3.2.

### Story 3.6: Gợi ý mức ưu tiên cho Phản ánh thuộc Lĩnh vực thí điểm

Là Cán bộ phường,
tôi muốn mỗi Phản ánh thuộc Lĩnh vực thí điểm có Mức gợi ý kèm danh sách loại rác phát hiện được,
để tôi thấy lý do của gợi ý khi đặt Mức cuối.

**Acceptance Criteria:**

**Given** một request có cờ phạm vi bật (Phản ánh thuộc Lĩnh vực thí điểm)
**When** AI Module phân tích
**Then** response có Mức gợi ý Thấp, Trung bình hoặc Cao, kèm danh sách loại rác phát hiện được trong các ảnh
**And** Mức gợi ý được tính bằng một hàm thuần trong `pipelines`, theo file tiêu chí ưu tiên của Story 3.2 (độ đa dạng của rác và việc có rác đặc biệt: nguy hại, y tế, xây dựng, cồng kềnh)
**And** hàm có bảng test phủ từng dòng của file tiêu chí

**Given** một request có cờ phạm vi tắt (Phản ánh thuộc Lĩnh vực khác)
**When** AI Module phân tích
**Then** AI Module không chạy nhận diện loại rác; response không có Mức gợi ý và không có loại rác
**And** nếu response vẫn mang Mức gợi ý, backend không lưu nó: Phản ánh ngoài Lĩnh vực thí điểm không có Mức gợi ý

**Given** một kết quả phân tích thành công được áp
**When** `modules/analysis` lưu kết quả
**Then** Mức gợi ý và danh sách loại rác được ghi vào dòng `ai_analysis` của lần thử
**And** Mức gợi ý hiện hành của Phản ánh là của lần phân tích thành công mới nhất đã áp, đọc qua view SQL do `modules/analysis` công bố
**And** loại rác là chuỗi; giá trị backend chưa biết được lưu nguyên và bỏ qua khi hiển thị

**Given** một Nhóm có nhiều Phản ánh với Mức gợi ý khác nhau
**When** đọc Mức gợi ý của Nhóm qua view
**Then** kết quả là mức cao nhất trong các Phản ánh của Nhóm, và không được lưu riêng
**And** Nhóm không có Phản ánh nào có Mức gợi ý thì không có Mức gợi ý

**Given** một Nhóm đã có Mức cuối
**When** một kết quả phân tích mới của một Phản ánh trong Nhóm được áp
**Then** chỉ Mức gợi ý được cập nhật; Mức cuối, người đặt và thời điểm đặt không đổi
**And** `applyAnalysis` và `modules/analysis` không ghi cột nào của Mức cuối

**Given** AI Module lỗi
**When** Phản ánh vào Hàng chờ
**Then** Phản ánh không có Mức gợi ý và mang nhãn của Story 3.1

**Yêu cầu:** FR-11; AD-1, AD-11, AD-12; PRD §8.2. Story thêm cột Mức gợi ý và loại rác vào `ai_analysis` (`modules/analysis`). Hiển thị Mức gợi ý trong Hàng chờ thuộc Epic 4 (FR-13); hiển thị cạnh ô chọn Mức cuối thuộc Epic 5 (FR-19). Cần: Story 3.1, 3.2, 3.5.
**Cần chốt:** (1) PRD không nêu Mức gợi ý khi không phát hiện loại rác nào trong ảnh của Phản ánh thuộc Lĩnh vực thí điểm. Story hiểu là không có Mức gợi ý, danh sách loại rác rỗng. (2) PRD không nêu việc gì xảy ra khi Admin sửa Loại phản ánh làm Phản ánh vào hoặc ra khỏi Lĩnh vực thí điểm sau khi đã phân tích. Story hiểu là không phân tích lại; view chỉ trả Mức gợi ý khi Loại phản ánh hiện tại thuộc Lĩnh vực thí điểm.

### Story 3.7: Gắn nhãn "nguy hại" và "y tế" cho ảnh

Là Admin,
tôi muốn AI Module gắn nhãn "nguy hại" hoặc "y tế" cho ảnh của Phản ánh thuộc Lĩnh vực thí điểm khi nhận ra loại rác tương ứng,
để dấu hiệu chất thải nguy hại được lưu lại cho bước tạo Cờ nguy hại.

**Acceptance Criteria:**

**Given** một request có cờ phạm vi bật và một ảnh có pin, ắc quy, bóng đèn huỳnh quang, can hoặc chai hóa chất
**When** AI Module phân tích
**Then** ảnh đó có nhãn "nguy hại" kèm độ tin cậy
**And** ảnh có kim tiêm, bơm tiêm, bông băng y tế hoặc chai lọ thuốc có nhãn "y tế" kèm độ tin cậy
**And** bảng gán từ lớp của model sang hai nhãn nằm trong `pipelines`, có test

**Given** ngưỡng của hai nhãn này
**When** tác vụ dựng request
**Then** ngưỡng là khóa riêng trong `core/settings`, tách khỏi ngưỡng nhận diện loại rác chung, để chỉnh theo hướng ưu tiên recall

**Given** một Phản ánh có ít nhất một ảnh mang nhãn "nguy hại" hoặc "y tế"
**When** hàm Mức gợi ý của Story 3.6 chạy
**Then** Mức gợi ý của Phản ánh là Cao, do hàm của Story 3.6 trả theo file tiêu chí; story này chỉ kiểm hồi quy, không định nghĩa lại quy tắc

**Given** một request có cờ phạm vi tắt
**When** AI Module phân tích
**Then** không ảnh nào có nhãn "nguy hại" hoặc "y tế"
**And** nếu response vẫn mang hai nhãn này, backend không lưu chúng

**Given** một kết quả phân tích có ảnh mang nhãn
**When** kết quả được áp
**Then** `modules/analysis` lưu nhãn và độ tin cậy theo từng ảnh vào `image_ai_result`; nhãn là chuỗi, giá trị backend chưa biết được lưu nguyên và bỏ qua
**And** đầu vào của `applyAnalysis` mang danh sách ảnh có nhãn kèm độ tin cậy, và lệnh có một bước có tên dành cho nhãn nguy hại, y tế
**And** ở story này bước đó không làm gì: không tạo Cờ nguy hại, không chuyển Nhiệm vụ sang On Hold, không bật Cảnh báo đỏ

**Given** một Phản ánh có ảnh mang nhãn
**When** kết quả được áp
**Then** Phản ánh vẫn ở Submitted trong Nhóm của nó; AI Module không từ chối Phản ánh và không chặn Người dân gửi
**And** nhãn của AI được giữ nguyên sau mọi quyết định về Cờ ở Epic 12, đủ để tính SM-R5 và SM-C5 (FR-38)

**Given** AI Module lỗi
**When** Phản ánh vào Hàng chờ
**Then** không ảnh nào có nhãn, và Phản ánh mang nhãn "chưa phân tích" của Story 3.1

**Yêu cầu:** FR-50; AD-1, AD-11, AD-12; PRD §8.2; R7. Story thêm cột nhãn nguy hại, y tế vào `image_ai_result`. Tạo Cờ nguy hại Chờ xác nhận từ nhãn (FR-51), chuyển Cờ khi gộp Nhóm, và tính lại Gợi ý phân luồng sau khi có kết quả AI (FR-58) là story của Epic 12, viết vào bước có tên của `applyAnalysis`. Cần: Story 3.1, 3.5, 3.6.
**Cần chốt:** FR-50 ghi danh sách lớp "chốt cùng tập dữ liệu ở §6". Nếu dataset công khai dùng được không có đủ tám loại vật tối thiểu, PRD không nêu cách xử lý. Story hiểu là chỉ gắn nhãn cho lớp có dữ liệu, lớp thiếu được ghi trong `MODELS.md` và báo GVHD.

### Story 3.8: Đo thời gian phân tích trên CPU và ghi log của AI Module

Là người làm phần phân tích tự động,
tôi muốn biết AI Module chạy trên CPU có đạt NFR-2 không, và có log đủ để tính lại,
để nhóm chốt M10 bằng số đo.

**Acceptance Criteria:**

**Given** AI Module chạy bằng PyTorch bản CPU với các model của Story 3.3, 3.5 và 3.7
**When** AI Module xử lý một request
**Then** nó ghi một dòng log JSON ra stdout: id request, số ảnh, thời gian từng bước (tải ảnh, tính dấu vân tay, nhận diện loại rác), tổng thời gian, phiên bản model
**And** request lỗi có một dòng log kèm loại lỗi
**And** log không có mô tả, tọa độ hay URL ảnh có chữ ký

**Given** các dòng `ai_analysis`
**When** chạy truy vấn có sẵn trong repo
**Then** tính được, cho một khoảng thời gian: số lần thử, tỷ lệ lỗi theo mã lỗi, phân vị 50 và 95 của thời gian từ lúc Phản ánh được gửi đến lúc kết quả được áp, và của thời gian xử lý do AI Module báo (NFR-9)

**Given** script đo trong `services/ai/eval` và ảnh của bộ đánh giá
**When** chạy script trên máy chủ `demo` hoặc máy cùng cấu hình, chỉ dùng CPU
**Then** script gửi các request của Phản ánh có 1 ảnh và có 5 ảnh (số ảnh tối đa theo FR-6), và ghi báo cáo: cấu hình máy, số request, phân vị 50 và 95 của thời gian xử lý
**And** báo cáo kết luận đạt hay không đạt NFR-2: 95% Phản ánh có kết quả trong 2 phút

**Given** môi trường `demo` chạy đủ backend và AI Module
**When** gửi Phản ánh qua backend và để tác vụ gửi AI xử lý
**Then** báo cáo ghi phân vị 95 của thời gian từ lúc gửi đến lúc kết quả được áp, gồm cả thời gian chờ tác vụ quét
**And** báo cáo ghi chu kỳ quét và số mục mỗi lần chạy đang đặt trong setting

**Given** kết quả đo không đạt NFR-2
**When** nhóm đọc báo cáo
**Then** báo cáo nêu bước chậm nhất theo log
**And** M10 được đưa về nhóm xét; story không tự đổi NFR-2

**Yêu cầu:** NFR-2, NFR-9; M10; AD-12, AD-13, AD-22, AD-26. Khi Story 3.12 hoặc 3.14 thêm bước vào AI Module, chạy lại script và cập nhật báo cáo. Cần: Story 3.1, 3.3, 3.5, 3.7; Story 0.16.
**Cần chốt:** (1) NFR-2 không nêu 2 phút tính từ lúc Phản ánh được gửi hay từ lúc AI Module nhận request. Story đo cả hai và kết luận theo mốc lúc gửi. (2) Cấu hình máy chủ chưa chốt (M3); báo cáo ghi cấu hình máy đã đo.

### Story 3.9: Đánh giá Gom nhóm so với baseline chỉ theo vị trí

Là người làm phần phân tích tự động,
tôi muốn số đo của Gom nhóm trên bộ ảnh đánh giá, đặt cạnh baseline chỉ theo vị trí,
để trả lời RQ-3 và có căn cứ chọn ngưỡng.

**Acceptance Criteria:**

**Given** bộ ảnh đánh giá có nhãn hiện trường, và manifest xếp ảnh thành các Phản ánh giả lập có vị trí, Loại phản ánh và thời điểm
**When** chạy script đánh giá Gom nhóm trong `services/ai/eval`
**Then** script đưa từng Phản ánh, theo thứ tự thời gian, qua đúng hàm gom của `pipelines` mà API dùng
**And** script ghi precision và recall theo cặp phản ánh, so với nhãn hiện trường (SM-R2)
**And** script không cài lại logic gom

**Given** cùng dữ liệu
**When** chạy baseline gom chỉ theo vị trí
**Then** báo cáo đặt số đo của baseline cạnh số đo của cách gom theo vị trí, Loại phản ánh và ảnh, trên cùng ngưỡng khoảng cách

**Given** các Phản ánh giả lập thuộc 5 Lĩnh vực
**When** script ghi báo cáo
**Then** báo cáo có số đo chung, số đo riêng của hai Lĩnh vực có AI ảnh, và số đo riêng của ba Lĩnh vực còn lại
**And** phần nào không có ảnh đánh giá thì ghi "chưa có dữ liệu", không ước lượng

**Given** một lưới giá trị của ngưỡng khoảng cách, khoảng thời gian và độ giống ảnh
**When** chạy script với lưới đó
**Then** báo cáo có bảng precision và recall theo từng tổ hợp ngưỡng
**And** bảng có cả hai cách hiểu điều kiện Loại phản ánh nêu ở Story 3.3

**Given** báo cáo đánh giá
**When** commit vào `services/ai/eval`
**Then** báo cáo ghi phiên bản model, phiên bản dấu vân tay, mã băm của manifest và lệnh chạy lại
**And** báo cáo ghi số đo thật, kể cả khi không hơn baseline; story không đặt mức mục tiêu

**Yêu cầu:** FR-10; RQ-3, SM-R2; PRD §6, §12; AD-11. SM-2 đo trong thí điểm thuộc FR-38 (Epic 10). Cần: Story 3.2, 3.3.
**Cần chốt:** Thước đo cụ thể của SM-R1 đến SM-R3 (PRD §6) là giả định chờ GVHD duyệt. Story 3.9, 3.10 và 3.13 đo theo các thước đo đó; nếu GVHD đổi thì sửa script.

### Story 3.10: Đánh giá nhận diện loại rác, Mức gợi ý và nhãn nguy hại

Là người làm phần phân tích tự động,
tôi muốn số đo của nhận diện loại rác, Mức gợi ý và hai nhãn nguy hại, y tế trên bộ ảnh đánh giá,
để trả lời RQ-1, RQ-2 và báo cáo SM-R1, SM-R5 cùng chỉ số đối trọng.

**Acceptance Criteria:**

**Given** model của Story 3.5 và bộ ảnh đánh giá chụp tại Hòa Xuân
**When** chạy script đánh giá trong `services/ai/eval`
**Then** báo cáo có precision và recall theo từng loại rác và theo từng nhóm (thường, xây dựng, cồng kềnh, nguy hại, y tế) (RQ-1)
**And** recall của hai nhóm nguy hại và y tế được báo riêng

**Given** Mức gợi ý tính bằng hàm của Story 3.6 cho từng Phản ánh giả lập
**When** so với nhãn Mức ưu tiên do nhóm gán
**Then** báo cáo có weighted kappa và recall của mức Cao (SM-R1, RQ-2)
**And** báo cáo có tỷ lệ bỏ sót mức Cao (SM-C4)
**And** trên phần có nhãn của người gán độc lập, báo cáo có cùng các số đo so với nhãn đó, và mức đồng thuận giữa những người gán

**Given** ảnh có nhãn "nguy hại" hoặc "y tế" dựng bằng vật mẫu an toàn, và ảnh không có vật mẫu
**When** chạy script với nhãn của Story 3.7
**Then** báo cáo có recall theo ảnh của từng nhãn, kèm precision (SM-R5)
**And** báo cáo có bảng recall, precision và tỷ lệ ảnh không có vật mẫu mà vẫn bị gắn nhãn, theo từng giá trị ngưỡng (SM-C5 trên tập đánh giá)

**Given** file tiêu chí ưu tiên và manifest đã commit ở Story 3.2
**When** script ghi báo cáo
**Then** báo cáo ghi mã commit của file tiêu chí và của manifest đã dùng
**And** hai commit đó có trước commit của báo cáo đầu tiên

**Given** báo cáo đánh giá
**When** commit vào `services/ai/eval`
**Then** báo cáo ghi hạn chế theo PRD §6: quy tắc và nhãn đều do nhóm viết, nên SM-R1 chủ yếu đo độ chính xác nhận diện sau khi qua quy tắc
**And** báo cáo ghi số đo thật, kể cả khi thấp; story không đặt mức mục tiêu

**Yêu cầu:** FR-11, FR-50; RQ-1, RQ-2; SM-R1, SM-R5, SM-C4, SM-C5; PRD §6, §12. So Mức gợi ý với Mức cuối và theo dõi SM-C5 trong thí điểm thuộc FR-38 (Epic 10). Cần: Story 3.2, 3.5, 3.6, 3.7.
**Cần chốt:** PRD chưa có ngưỡng tối thiểu để đưa Mức gợi ý vào hệ thống (câu 17; ghi chú ở §6 đề xuất ẩn Mức gợi ý nếu dưới ngưỡng). Story chỉ báo số đo; không thêm cơ chế ẩn Mức gợi ý cho tới khi nhóm và GVHD chốt.

### Story 3.11: Chọn ngưỡng và đưa ngưỡng vào setting

Là Admin,
tôi muốn các ngưỡng của AI nằm trong setting với giá trị đã chọn qua đánh giá,
để chỉnh được theo góp ý của Cán bộ phường mà không triển khai lại.

**Acceptance Criteria:**

**Given** báo cáo của Story 3.9 và 3.10
**When** nhóm chọn ngưỡng
**Then** có một file quyết định trong `services/ai/eval` ghi, cho từng ngưỡng: giá trị chọn, dòng số đo tương ứng trong báo cáo, và lý do
**And** các ngưỡng gồm: khoảng cách, khoảng thời gian và độ giống ảnh của Gom nhóm; độ tin cậy của nhận diện loại rác; ngưỡng riêng của nhãn "nguy hại" và "y tế"

**Given** ngưỡng của nhãn "nguy hại" và "y tế"
**When** nhóm chọn giá trị
**Then** giá trị được chọn theo hướng ưu tiên recall
**And** file quyết định ghi recall, precision và tỷ lệ ảnh bị gắn nhãn nhầm tại giá trị đã chọn (SM-R5, SM-C5)

**Given** enum khóa setting trong `core/settings`
**When** backend khởi động trên DB trống
**Then** mỗi ngưỡng là một khóa có kiểu, có giá trị mặc định trong `config/seed` bằng giá trị trong file quyết định
**And** trên môi trường đã có giá trị tạm, giá trị mới được ghi bằng use case sửa setting của Epic 1, có sự kiện `CONFIG`

**Given** một ngưỡng vừa được sửa trong setting
**When** tác vụ gửi AI dựng request kế tiếp
**Then** request mang giá trị mới, không cần triển khai lại
**And** kết quả đã lưu của các Phản ánh phân tích trước đó không đổi

**Given** mã nguồn của `services/ai` và `apps/api`
**When** tìm giá trị ngưỡng
**Then** không ngưỡng nào viết cứng: `pipelines` nhận ngưỡng qua tham số, API nhận từ request, backend đọc qua `core/settings`
**And** chạy lại script đánh giá với các ngưỡng đã chọn cho đúng số đo ghi trong file quyết định

**Yêu cầu:** FR-10, FR-11, FR-50; PRD §6 (sản phẩm đầu ra thứ ba); AD-11, AD-16. Ngưỡng của Sàng lọc thuộc Story 3.13; ngưỡng của Nhãn ảnh thuộc Story 3.14. Màn hình và use case sửa setting thuộc Epic 1, không thuộc story này. Cần: Story 3.9, 3.10; Story 0.9; Story sửa setting của Epic 1.
**Cần chốt:** FR-10 ghi độ giống ảnh ở ba Lĩnh vực không có AI ảnh được đo riêng, nhưng không nêu có dùng ngưỡng riêng cho ba Lĩnh vực đó không. Story hiểu là một bộ ngưỡng chung cho mọi Lĩnh vực; nếu báo cáo Story 3.9 cho thấy cần tách thì nhóm chốt lại.

### Story 3.12: Sàng lọc ảnh không hợp lệ

Là Admin,
tôi muốn AI Module gắn cờ từng ảnh có thể không hợp lệ kèm một lý do,
để tôi biết ảnh nào cần xem kỹ khi duyệt.

**Acceptance Criteria:**

**Given** một request của Phản ánh thuộc bất kỳ Lĩnh vực nào
**When** AI Module phân tích
**Then** Sàng lọc chạy trên từng ảnh, không phụ thuộc cờ phạm vi
**And** mỗi Ảnh bị gắn cờ có đúng một lý do trong ba lý do: không phải cảnh thật, không đọc được, lặp lại
**And** ảnh khớp nhiều lý do nhận một lý do theo thứ tự cố định khai trong `pipelines`, có test

**Given** tác vụ gửi AI dựng request
**When** chọn dữ liệu để kiểm "lặp lại"
**Then** request mang mã băm gọn của mọi ảnh chưa ẩn trong WRMS, trừ ảnh của chính Phản ánh đang phân tích
**And** ảnh đang ẩn hoặc bị loại không có trong tập này (AD-15)

**Given** một ảnh trùng với một ảnh trong tập mã băm gọn, hoặc trùng với một ảnh khác trong cùng request
**When** AI Module phân tích
**Then** ảnh đó bị gắn cờ với lý do lặp lại
**And** chỉ ảnh của Phản ánh đang phân tích nhận cờ; ảnh đã có từ trước không bị gắn cờ ngược lại
**And** phân tích lại cùng một Phản ánh không làm ảnh của nó bị gắn cờ lặp lại với chính nó

**Given** một kết quả phân tích có Ảnh bị gắn cờ
**When** kết quả được áp
**Then** `modules/analysis` lưu cờ, lý do và mã băm gọn của từng ảnh vào `image_ai_result`
**And** Phản ánh vẫn ở Submitted trong Nhóm của nó; không Phản ánh nào bị từ chối
**And** ảnh không bị ẩn, không bị loại, và vẫn hiển thị cho tới khi Admin quyết định ở Epic 4

**Given** ngưỡng của Sàng lọc
**When** tác vụ dựng request
**Then** ngưỡng đọc qua `core/settings` và đi trong request; giá trị ở story này là tạm, Story 3.13 thay

**Given** mã băm gọn được thêm vào dấu vân tay ảnh
**When** story xong
**Then** mã băm gọn là phần riêng có phiên bản riêng; thêm nó không làm mất hiệu lực phần dấu vân tay dùng cho Gom nhóm
**And** `MODELS.md` ghi cách Sàng lọc dùng CLIP `openai/clip-vit-base-patch32` (có tinh chỉnh hay không, trên dữ liệu nào) và cấu tạo của mã băm gọn
**And** hàm xóa của Story 3.3 xóa cả mã băm gọn

**Given** AI Module lỗi
**When** Phản ánh vào Hàng chờ
**Then** không ảnh nào bị gắn cờ, và Phản ánh mang nhãn của Story 3.1

**Yêu cầu:** FR-9; AD-1, AD-11, AD-15, AD-23; PRD §8.2. Tầng cắt giảm: Cắt-2 (bỏ story này thì bỏ luôn Story 3.13, FR-15 và phần Ảnh bị gắn cờ ở FR-13 của Epic 4). Story thêm cột cờ sàng lọc, lý do và mã băm gọn vào `image_ai_result`. Số Ảnh bị gắn cờ trong Hàng chờ và quyết định giữ hoặc loại (`decideFlaggedImage`) thuộc Epic 4. Sau story này chạy lại script đo của Story 3.8. Cần: Story 3.1, 3.3.
**Cần chốt:** (1) FR-9 định nghĩa "lặp lại" là trùng với ảnh "đã có trong WRMS"; AD-11 và AD-15 chỉ so với ảnh chưa ẩn, nên ảnh của Phản ánh Rejected và ảnh bị loại không được so. Story viết theo kiến trúc theo lời giao việc; cần nhóm xác nhận. (2) Nguồn ảnh không hợp lệ để huấn luyện chưa có (câu 9) và FR-41 cấm dùng ảnh bị loại. Story hiểu là nếu không có nguồn thì dùng CLIP không tinh chỉnh và ghi rõ trong `MODELS.md`. (3) Ảnh đã lưu trước story này chưa có mã băm gọn nên không được so "lặp lại" cho tới khi tính lại; việc tính lại thuộc phần Deferred của kiến trúc.

### Story 3.13: Đánh giá Sàng lọc và chọn ngưỡng của cờ

Là người làm phần phân tích tự động,
tôi muốn số đo của Sàng lọc trên ảnh không hợp lệ do nhóm tự dựng,
để trả lời RQ-4 và chọn ngưỡng của cờ bằng số đo.

**Acceptance Criteria:**

**Given** bộ ảnh đánh giá của Story 3.2
**When** nhóm thêm ảnh không hợp lệ tự dựng (ảnh chụp màn hình, ảnh mờ, ảnh lặp)
**Then** manifest ghi cho từng ảnh nhãn hợp lệ hay không hợp lệ, và lý do đúng nếu không hợp lệ
**And** không ảnh nào lấy từ Phản ánh Rejected hoặc ảnh bị loại (FR-41)
**And** script kiểm manifest của Story 3.2 vẫn chạy qua

**Given** bộ ảnh có nhãn hợp lệ
**When** chạy script đánh giá Sàng lọc trong `services/ai/eval`
**Then** script gọi đúng hàm sàng lọc của `pipelines` mà API dùng
**And** báo cáo có precision và recall của cờ (SM-R3), và số đo riêng theo từng lý do

**Given** một lưới giá trị ngưỡng
**When** chạy script với lưới đó
**Then** báo cáo có bảng precision và recall theo từng giá trị
**And** file quyết định của Story 3.11 có thêm ngưỡng của Sàng lọc: giá trị chọn, dòng số đo tương ứng, lý do
**And** giá trị đó là mặc định của khóa tương ứng trong `config/seed`

**Given** báo cáo đánh giá
**When** commit vào `services/ai/eval`
**Then** báo cáo ghi phiên bản model, mã băm của manifest và lệnh chạy lại
**And** báo cáo ghi số đo thật, kể cả khi thấp; story không đặt mức mục tiêu

**Yêu cầu:** FR-9; RQ-4, SM-R3; PRD §6, §12; AD-16. Tầng cắt giảm: Cắt-2 (bị bỏ cùng Story 3.12). Cần: Story 3.2, 3.11, 3.12.

### Story 3.14: Gắn Nhãn ảnh "rác" và "thoát nước"

Là Admin,
tôi muốn mỗi ảnh có Nhãn ảnh "rác" hoặc "thoát nước" kèm độ tin cậy khi AI Module nhận ra hiện trường,
để hệ thống có căn cứ gợi ý sửa Loại phản ánh khi Người dân chọn sai loại.

**Acceptance Criteria:**

**Given** một request của Phản ánh thuộc bất kỳ Lĩnh vực nào
**When** AI Module phân tích
**Then** mỗi ảnh được phân vào một trong ba lớp rác, thoát nước, khác bằng CLIP `openai/clip-vit-base-patch32`
**And** ảnh thuộc lớp rác hoặc thoát nước có Nhãn ảnh tương ứng kèm độ tin cậy; ảnh thuộc lớp khác không có Nhãn ảnh
**And** Nhãn ảnh chạy cho mọi Phản ánh, không phụ thuộc cờ phạm vi; mã nguồn `services/ai` không chứa mã Lĩnh vực nào

**Given** một kết quả phân tích có Nhãn ảnh
**When** kết quả được áp
**Then** `modules/analysis` lưu Nhãn ảnh và độ tin cậy theo từng ảnh vào `image_ai_result`, tách khỏi nhãn "nguy hại", "y tế" và tách khỏi Loại phản ánh của Phản ánh
**And** Loại phản ánh, Mức gợi ý, Gợi ý phân luồng và Đơn vị xử lý không đổi vì Nhãn ảnh: Nhãn ảnh không là đầu vào của `core/routing` và của hàm Mức gợi ý

**Given** ngưỡng hiện gợi ý sửa Loại phản ánh
**When** story xong
**Then** ngưỡng là một khóa trong `core/settings`; ánh xạ từ hai Nhãn ảnh sang mã Lĩnh vực nằm trong cấu hình triển khai của backend
**And** story không lưu gợi ý sửa loại nào: Epic 12 suy ra gợi ý lúc đọc, từ Nhãn ảnh đã lưu và ngưỡng

**Given** bộ ảnh đánh giá có nhãn Lĩnh vực đúng của từng ảnh, gồm ảnh kênh mương ô nhiễm và ảnh đốt rác nếu có
**When** chạy script đánh giá Nhãn ảnh trong `services/ai/eval`
**Then** báo cáo có precision và recall của từng Nhãn ảnh
**And** báo cáo có tỷ lệ ảnh mà Nhãn ảnh thuộc Lĩnh vực khác với Lĩnh vực đúng của ảnh, tức tỷ lệ gợi ý sửa loại sai, theo từng giá trị ngưỡng
**And** giá trị mặc định của ngưỡng trong `config/seed` lấy từ báo cáo này và được ghi vào file quyết định của Story 3.11

**Given** nhãn "thoát nước" chưa có dataset
**When** nhóm tìm dữ liệu
**Then** `MODELS.md` ghi nguồn và giấy phép của dữ liệu dùng cho ba lớp
**And** nếu không tìm được dữ liệu dùng được, story dừng và FR-60 bị cắt theo bước 8 của PRD §10.3

**Given** AI Module lỗi
**When** Phản ánh vào Hàng chờ
**Then** ảnh không có Nhãn ảnh; các phần khác của hệ thống không phụ thuộc Nhãn ảnh

**Yêu cầu:** FR-60; AD-11, AD-16, AD-23; PRD §6. Tầng cắt giảm: Cắt-8. Story thêm cột Nhãn ảnh và độ tin cậy vào `image_ai_result`. Gợi ý sửa Loại phản ánh theo Nhãn ảnh và việc sửa loại thuộc Epic 12 (FR-58) và Epic 4. Sau story này chạy lại script đo của Story 3.8. Cần: Story 3.1, 3.2, 3.3, 3.11.
**Cần chốt:** (1) Dữ liệu và thước đo cho nhãn "thoát nước", và tỷ lệ gợi ý sửa loại sai chấp nhận được, còn mở (câu 30). Story chỉ báo số đo, không đặt mức. (2) FR-60 ghi cần đo tỷ lệ gợi ý sai "trước khi bật" nhưng PRD không nêu cơ chế bật. Story hiểu là nhóm và GVHD đọc báo cáo rồi mới để Epic 12 hiện gợi ý; không thêm công tắc riêng. (3) Nhãn ảnh ở mức Lĩnh vực hay chi tiết tới Loại phản ánh là giả định chờ chốt cùng tập dữ liệu; story làm ở mức Lĩnh vực.

## Epic 4: Duyệt và tiếp nhận

Admin duyệt Hàng chờ trên web: xem Nhóm phản ánh đã gom, xác nhận hoặc bác Đề xuất gom, tách và gộp nhóm, quyết định Ảnh bị gắn cờ, sửa Loại phản ánh, từ chối kèm lý do, rồi tiếp nhận và chuyển Nhóm cho một Cán bộ phường.

### Story 4.1: Xem Hàng chờ theo Nhóm phản ánh

Là Admin,
tôi muốn xem Hàng chờ gồm các Nhóm phản ánh đang chờ duyệt,
để biết Nhóm nào cần xem trước.

**Acceptance Criteria:**

**Given** các Nhóm ở Submitted do Người dân gửi, khi chưa có kết quả nào của Epic 3
**When** Admin mở màn hình Hàng chờ trên web và web gọi `GET /api/v1/admin/queue`
**Then** response là `PageResult` gồm mọi Nhóm ở Submitted, do truy vấn của `modules/intake` trả qua DTO riêng của `/admin`
**And** mỗi dòng có Phản ánh đại diện (ảnh đầu tiên, Loại phản ánh, địa chỉ, thời điểm gửi), số Phản ánh trong Nhóm, và số Ảnh bị gắn cờ (bằng 0)
**And** dòng chưa hiển thị Mức gợi ý và nhãn phân tích nào (Story 4.8 thêm); Nhóm ở Submitted không có Mức cuối nên dòng không có Mức cuối (Mức cuối chỉ hiện ở dòng của Nhóm đã chuyển, từ Story 4.10)
**And** Phản ánh đại diện mặc định là Phản ánh gửi sớm nhất của Nhóm (Story 4.10 sửa quy tắc này khi có Ảnh bị gắn cờ)

**Given** Hàng chờ có nhiều Nhóm
**When** Admin xem thứ tự mặc định
**Then** Nhóm có Phản ánh gửi cũ nhất đứng trước
**And** Story 4.8 thêm Mức gợi ý vào thứ tự sắp; Mức cuối không dùng để sắp Hàng chờ ở story này

**Given** Hàng chờ có Nhóm thuộc nhiều Lĩnh vực và Loại phản ánh
**When** Admin lọc theo một Lĩnh vực hoặc một Loại phản ánh
**Then** chỉ còn các Nhóm có Phản ánh thuộc Lĩnh vực hoặc Loại đó
**And** danh sách nhận `page` (từ 1) và `pageSize`, trả `items` và `total`

**Given** các Nhóm ở Received, In Progress, Completed, Closed, `REJECTED` hoặc `MERGED`
**When** Admin mở Hàng chờ
**Then** không Nhóm nào trong số đó xuất hiện (Story 4.10 và 4.11 thêm Nhóm ở Received, In Progress còn việc chỉ Admin làm)
**And** không ảnh, mô tả hay địa chỉ nào của Phản ánh đang ẩn có trong response

**Given** một tài khoản `WARD_OFFICER`, `WARD_LEADER`, `TASK_ASSIGNEE` hoặc `RESIDENT`
**When** gọi `GET /api/v1/admin/queue`
**Then** backend trả 403

**Given** Admin đang ở bất kỳ trang nào của web
**When** nhìn menu
**Then** mục Hàng chờ hiển thị số Nhóm ở Submitted, lấy từ `total` của truy vấn Hàng chờ (từ Story 4.10 vẫn là mọi Nhóm ở Submitted: khu Chờ tiếp nhận cộng Nhóm ở Submitted đang ghim; quyết định 55)

**Given** một tài khoản `ADMIN` đăng nhập web khi chưa có màn hình Tổng quan (Story 10.4)
**When** web mở trang đầu theo vai trò (Story 1.3)
**Then** trang đầu của Admin là Hàng chờ, thay cho trang chủ tạm

**Yêu cầu:** FR-13 (danh sách, thứ tự sắp theo thời gian gửi, lọc theo Lĩnh vực và Loại phản ánh); NFR-4; AD-2, AD-4, AD-12; `chot-2026-10-29.md` quyết định 51 đến 55. Cần: Epic 2. Mức gợi ý, thứ tự sắp theo mức, lọc theo Mức ưu tiên và nhãn "đang phân tích", "chưa phân tích" (do Story 3.1 cấp) ở Story 4.8; Mức cuối trên dòng của Nhóm đã chuyển ở Story 4.10; nhãn "đề xuất gom" ở Story 4.9; số Ảnh bị gắn cờ ở Story 4.10. Không làm ở đây: chia khu theo trạng thái và dòng của Nhóm đã chuyển (Story 4.10, 4.11); lọc theo Đơn vị chủ trì gợi ý, ghim Nhóm có Cờ nguy hại, danh sách Nhóm nguy hại (Epic 12); `GET /officer/queue` cho Lãnh đạo (Epic 9, dùng lại truy vấn này); đổi trang đầu của Admin sang Tổng quan (Story 10.4).
**Đã chốt 23/12/2026** (`chot-2026-10-29.md` quyết định 51, 52): Nhóm ở Submitted không bao giờ có Mức cuối, nên thứ tự thực tế của các Nhóm này là Mức gợi ý (Story 4.8) rồi thời điểm gửi. Mức cuối chỉ hiện, để xem, ở dòng của Nhóm đã chuyển còn việc chỉ Admin làm (Story 4.10, 4.11). Nhóm đích đã Received hoặc In Progress của một Đề xuất gom không có dòng riêng; Phản ánh có Đề xuất gom vẫn ở nhóm một phần tử ở Submitted, và Admin mở Nhóm đích từ dòng đó (Story 4.9).

### Story 4.2: Xem chi tiết Nhóm, từng Phản ánh và ghi lượt xem

Là Admin,
tôi muốn mở một Nhóm để xem từng Phản ánh và các Nhóm ở gần,
để đủ thông tin trước khi tiếp nhận, từ chối, gộp hoặc tách.

**Acceptance Criteria:**

**Given** một Nhóm bất kỳ của phường, ở trạng thái nào cũng được
**When** Admin mở Nhóm từ Hàng chờ và web gọi `GET /api/v1/admin/groups/:id`
**Then** response có trạng thái của Nhóm và mọi Phản ánh trong Nhóm, Phản ánh đại diện đứng đầu
**And** mỗi Phản ánh có Loại phản ánh, mô tả, các ảnh, vị trí kèm nguồn vị trí, địa chỉ, Khu vực và thời điểm gửi
**And** URL ảnh là đường dẫn `/files/:id` có chữ ký, do schema đầu ra của `/admin` cấp

**Given** setting bán kính lân cận (mặc định 100 m, đặt trong setting)
**When** Admin mở chi tiết một Nhóm
**Then** response liệt kê các Nhóm phản ánh đang mở khác (Submitted, Received, In Progress) có ít nhất một Phản ánh cách một Phản ánh của Nhóm này không quá bán kính đó, kèm khoảng cách
**And** khoảng cách tính ở backend; Admin mở được từng Nhóm trong danh sách

**Given** Admin đang duyệt một Nhóm ở Submitted
**When** Admin mở chi tiết một Phản ánh, rồi đóng nó (chuyển sang Phản ánh khác, quay về Hàng chờ, hoặc bấm tiếp nhận hay từ chối)
**Then** web gửi `POST /api/v1/admin/reports/:id/views` hai lần, một lần cho sự kiện mở và một lần cho sự kiện đóng, cùng một `viewId` do client sinh
**And** bảng `view_log` (nơi ghi là `modules/insights`) có một dòng cho mỗi sự kiện, gồm id Phản ánh, tài khoản Admin và thời điểm do server ghi
**And** các dòng `view_log` không sửa, không xóa được

**Given** một sự kiện mở hoặc đóng đã được ghi
**When** web gửi lại cùng `viewId` với cùng sự kiện
**Then** backend trả thành công và không tạo dòng mới

**Given** Admin đóng tab hoặc rời trang khi đang mở chi tiết một Phản ánh
**When** trình duyệt rời trang
**Then** web gửi sự kiện đóng bằng `fetch` có `keepalive`
**And** nếu sự kiện đóng không tới được thì lượt xem chỉ có thời điểm mở, không bị coi là lỗi

**Given** Admin gọi `GET /api/v1/admin/groups/:id`
**When** request chạy
**Then** không dòng nào được ghi vào `view_log` hay `history_event`, vì GET chạy trong giao dịch chỉ-đọc

**Given** một id Nhóm hoặc id Phản ánh không tồn tại
**When** Admin gọi `GET /api/v1/admin/groups/:id` hoặc `POST /api/v1/admin/reports/:id/views`
**Then** backend trả 404
**And** tài khoản `WARD_OFFICER` hoặc `WARD_LEADER` gọi hai route này nhận 403

**Yêu cầu:** FR-13 (mở mọi Phản ánh trong Nhóm, Nhóm đang mở trong bán kính), FR-16 (Admin vẫn xem được Nhóm sau khi chuyển); phần ghi lượt xem phục vụ SM-1 của FR-38; NFR-4; AD-2, AD-3 (quy tắc 3), AD-9, AD-14, AD-16. Tạo bảng `view_log`. Cần: Story 4.1. Việc xuất số liệu từ `view_log` thuộc Epic 10.

### Story 4.3: Tiếp nhận và chuyển Nhóm cho một Cán bộ phường

Là Admin,
tôi muốn tiếp nhận một Nhóm và chuyển cho một Cán bộ phường trong một thao tác,
để Nhóm có ngay một Cán bộ phụ trách xử lý tới khi xong.

**Acceptance Criteria:**

**Given** một Nhóm ở Submitted, kể cả khi đang mang nhãn "đang phân tích" hoặc "chưa phân tích", và một Cán bộ phường không bị khóa
**When** Admin bấm tiếp nhận, chọn Cán bộ phường đó, và web gọi `POST /api/v1/admin/groups/:id/receive` với `ownerOfficerId`
**Then** lệnh `receiveGroup` chuyển Nhóm, tức mọi Phản ánh trong Nhóm, từ Submitted sang Received
**And** Nhóm lưu `ownerOfficer` và thời điểm tiếp nhận (hai cột mới trên `report_group`, nơi ghi là `core/lifecycle`)
**And** Nhóm rời Hàng chờ

**Given** lệnh `receiveGroup` chạy thành công trên một Nhóm có n Phản ánh
**When** giao dịch kết thúc
**Then** có một sự kiện lịch sử phạm vi `CASE`, tác nhân là Admin, liệt kê id Nhóm, id mọi Phản ánh và id Cán bộ phụ trách
**And** mỗi Người gửi trong Nhóm có đúng một dòng thông báo "phản ánh đã Received", kể cả Người gửi có nhiều Phản ánh trong Nhóm
**And** Cán bộ phụ trách có một dòng thông báo "có Nhóm mới"
**And** phần tiếp nhận (kiểm Cán bộ phụ trách, đặt Received và `ownerOfficer`, ghi sự kiện tiếp nhận, chèn thông báo có Nhóm mới) viết thành bước nội bộ `receiveStep` của `core/lifecycle`; `receiveGroup` gọi bước này. Story 12.15 và 12.16 gọi lại đúng bước đó, không gọi `receiveGroup` (AD-7 quy tắc 9)
**And** story này thêm phần kiểm `ownerOfficer` vào `assertGroupState`, kèm một test từ chối với Cán bộ phường không phụ trách Nhóm (AD-25 quy tắc 3)

**Given** Admin mở hộp chọn Cán bộ phụ trách
**When** web gọi `GET /api/v1/admin/owner-officers`
**Then** danh sách gồm mọi Cán bộ phường không bị khóa, mỗi người kèm số Nhóm đang mở (Received, In Progress) mình đang phụ trách
**And** web không chọn sẵn và không gợi ý người nào

**Given** một Nhóm ở Submitted
**When** Admin gọi lệnh tiếp nhận mà thiếu `ownerOfficerId`, hoặc `ownerOfficerId` là tài khoản bị khóa hay không phải Cán bộ phường
**Then** backend trả 400 kèm lỗi theo trường và Nhóm vẫn ở Submitted

**Given** một Nhóm không ở Submitted, hoặc hai Admin cùng tiếp nhận một Nhóm
**When** lệnh tiếp nhận chạy
**Then** lệnh trên Nhóm không ở Submitted, và lệnh đến sau trong hai lệnh cùng lúc, nhận 409 với mã `INVALID_STATE`
**And** Nhóm ở `MERGED` trả 409 với mã `GROUP_MERGED`

**Given** một tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi `POST /api/v1/admin/groups/:id/receive`
**Then** backend trả 403

**Given** một Nhóm đã được chuyển cho Cán bộ phường A
**When** truy vấn đọc ghép phạm vi của `core/scope` cho vai trò `WARD_OFFICER`
**Then** Nhóm chỉ nằm trong phạm vi của A; Cán bộ phường khác không thấy
**And** có test phạm vi trên điều kiện này

**Given** một Nhóm đã Received
**When** Admin mở `GET /api/v1/admin/groups` (danh sách Nhóm toàn phường, lọc theo trạng thái và Cán bộ phụ trách) rồi mở chi tiết Nhóm
**Then** Admin vẫn xem được Nhóm và thấy tên Cán bộ phụ trách
**And** màn hình của Admin không có nút đặt Mức cuối, giao Nhiệm vụ hay Nghiệm thu

**Yêu cầu:** FR-16, FR-18 (ghi Cán bộ phụ trách và phạm vi dòng của Cán bộ phường), FR-12; NFR-4; AD-2, AD-4, AD-7, AD-9, AD-10. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 4.2; Story 1.4 (tạo Cán bộ phường), Story 1.5 (khóa). Hiển thị Gợi ý phân luồng khi tiếp nhận thuộc Epic 12. Điều kiện về ảnh bị loại ở Story 4.10; điều kiện về Đề xuất gom chờ duyệt ở Story 4.9. Câu chữ thông báo và danh sách thông báo thuộc Epic 9.

### Story 4.4: Gộp hai Nhóm phản ánh

Là Admin,
tôi muốn gộp hai Nhóm về cùng một hiện trường thành một,
để một hiện trường chỉ được xử lý một lần.

**Acceptance Criteria:**

**Given** hai Nhóm cùng ở Submitted
**When** Admin mở Nhóm nguồn, chọn Nhóm đích trong danh sách Nhóm đang mở lân cận hoặc danh sách Nhóm toàn phường, xác nhận, và web gọi `POST /api/v1/admin/groups/:id/merge` với `targetGroupId`
**Then** lệnh `mergeGroups` khóa hai Nhóm theo id tăng dần, rồi chuyển mọi Phản ánh của Nhóm nguồn sang Nhóm đích
**And** Nhóm nguồn sang `MERGED` và giữ `mergedIntoId` trỏ tới Nhóm đích; dòng không bị xóa
**And** không Người gửi nào nhận thông báo, vì trạng thái không đổi

**Given** Nhóm nguồn ở Submitted và Nhóm đích ở Received hoặc In Progress
**When** Admin gộp nguồn vào đích
**Then** các Phản ánh được gộp nhận trạng thái của Nhóm đích; Cán bộ phụ trách, Mức cuối và Nhiệm vụ của Nhóm đích giữ nguyên
**And** mỗi Người gửi của Phản ánh được gộp có đúng một dòng thông báo về trạng thái mới đó
**And** Người gửi đã ở sẵn trong Nhóm đích không nhận thông báo

**Given** một lần gộp thành công
**When** giao dịch kết thúc
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Admin thao tác, thời điểm, id hai Nhóm và id mọi Phản ánh được gộp
**And** nếu Admin chưa chọn Phản ánh đại diện cho Nhóm đích (Story 4.7) thì Phản ánh đại diện được chọn lại theo quy tắc mặc định (FR-13) trên tập Phản ánh sau gộp; nếu đã chọn thì giữ nguyên (kiểm ở Story 4.7)

**Given** một cặp Nhóm không thỏa điều kiện gộp: Nhóm nguồn không ở Submitted (kể cả khi hai Nhóm cùng ở Received hoặc In Progress), hoặc Nhóm đích ở Completed, Closed hay `REJECTED`
**When** Admin gọi lệnh gộp
**Then** backend trả 409 với mã `INVALID_STATE` và không Nhóm nào đổi
**And** `targetGroupId` trùng Nhóm nguồn hoặc không tồn tại trả 400

**Given** một Nhóm đã ở `MERGED`
**When** Admin gọi bất kỳ lệnh nào của Epic này trên Nhóm đó
**Then** backend trả 409 với mã `GROUP_MERGED`
**And** Nhóm đó không có trong Hàng chờ và trong `GET /api/v1/admin/groups`

**Given** một tài khoản `WARD_OFFICER`, kể cả là Cán bộ phụ trách của Nhóm đích
**When** gọi `POST /api/v1/admin/groups/:id/merge`
**Then** backend trả 403; dưới `/officer` không có route gộp nào

**Yêu cầu:** FR-14 (gộp thủ công); NFR-4; AD-4, AD-7, AD-9, AD-10. Story này tạo giá trị trạng thái Nhóm `MERGED` và thêm cột `mergedIntoId` trên `report_group`. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 4.3. Lan Cờ nguy hại và tính lại Gợi ý phân luồng khi gộp thuộc Epic 12; hủy Đề xuất gom mất hiệu lực ở Story 4.9.

### Story 4.5: Tách Phản ánh khỏi Nhóm

Là Admin,
tôi muốn tách một hoặc nhiều Phản ánh khỏi một Nhóm gom sai,
để mỗi hiện trường nằm đúng một Nhóm.

**Acceptance Criteria:**

**Given** một Nhóm ở Submitted có từ hai Phản ánh trở lên
**When** Admin chọn một hoặc nhiều Phản ánh, và web gọi `POST /api/v1/admin/groups/:id/split` với `reportIds`
**Then** lệnh `splitReports` đưa mỗi Phản ánh được chọn thành một Nhóm mới một phần tử ở Submitted
**And** Nhóm gốc giữ trạng thái và các Phản ánh còn lại
**And** các Nhóm mới có trong Hàng chờ

**Given** một Nhóm ở Received hoặc In Progress có từ hai Phản ánh trở lên
**When** Admin tách một Phản ánh
**Then** Phản ánh đó thành Nhóm mới một phần tử ở Submitted, không có Cán bộ phụ trách, không có Mức cuối, không có Nhiệm vụ
**And** Nhóm gốc giữ trạng thái, Cán bộ phụ trách, Mức cuối và mọi Nhiệm vụ
**And** Phản ánh bị tách rời phạm vi của Cán bộ phụ trách cũ
**And** chuyển trạng thái này được thêm vào file bảng chuyển của `core/lifecycle` qua pull request cho người sở hữu duyệt

**Given** một lần tách thành công
**When** giao dịch kết thúc
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Admin thao tác, thời điểm, id Nhóm gốc, id các Nhóm mới và id các Phản ánh bị tách
**And** nếu Phản ánh đại diện bị tách thì Nhóm gốc chọn lại theo quy tắc mặc định

**Given** một Nhóm ở Completed, Closed hoặc `REJECTED`
**When** Admin gọi lệnh tách
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhóm đang mở
**When** Admin gọi lệnh tách với `reportIds` rỗng, có Phản ánh không thuộc Nhóm, hoặc gồm mọi Phản ánh của Nhóm
**Then** backend trả 400 và Nhóm không đổi

**Given** một tài khoản `WARD_OFFICER`, kể cả là Cán bộ phụ trách của Nhóm
**When** gọi `POST /api/v1/admin/groups/:id/split`
**Then** backend trả 403

**Yêu cầu:** FR-14 (tách); NFR-4; AD-4, AD-7, AD-9. Cần: Story 4.4. Tính lại Gợi ý phân luồng khi tách thuộc Epic 12.
**Cần chốt:** FR-14 cho tách Phản ánh khỏi Nhóm đã Received hoặc In Progress về Submitted, nhưng bảng trạng thái §4.1 không có chuyển này và FR-32 không nêu Người gửi được báo gì. Story đang hiểu: làm theo FR-14, Phản ánh bị tách về Submitted và vào lại Hàng chờ, không chèn thông báo nào cho Người gửi, chỉ ghi lịch sử. Cần chốt có báo Người gửi không và báo câu gì.

### Story 4.6: Từ chối Phản ánh kèm lý do

Là Admin,
tôi muốn từ chối một Phản ánh không hợp lệ và ghi lý do,
để Phản ánh đó không đi tiếp và Người gửi biết vì sao.

**Acceptance Criteria:**

**Given** một Nhóm một phần tử ở Submitted, kể cả khi đang mang nhãn "đang phân tích" hoặc "chưa phân tích"
**When** Admin nhập lý do và web gọi `POST /api/v1/admin/reports/:id/reject` với `reason`
**Then** lệnh `rejectReport` chuyển Nhóm đó sang `REJECTED`
**And** Phản ánh lưu lý do, Admin từ chối và thời điểm từ chối
**And** Phản ánh rời Hàng chờ

**Given** một Nhóm ở Submitted có từ hai Phản ánh trở lên
**When** Admin từ chối một Phản ánh của Nhóm
**Then** Phản ánh đó được tách thành nhóm một phần tử ở `REJECTED`
**And** các Phản ánh còn lại giữ nguyên trong Nhóm cũ, ở Submitted

**Given** một lần từ chối thành công
**When** giao dịch kết thúc
**Then** Phản ánh có `hiddenAt` là lúc từ chối và `purgeAfter` là lúc từ chối cộng số ngày giữ dữ liệu ẩn (mặc định 90, đặt trong setting)
**And** có một sự kiện lịch sử phạm vi `CASE` với payload chỉ gồm id và giá trị trạng thái, không chứa chữ của lý do
**And** chỉ Người gửi của Phản ánh đó có một dòng thông báo "phản ánh bị Rejected"; lý do được dựng lúc đọc

**Given** một Phản ánh đã bị từ chối và đang ẩn
**When** Admin gọi `GET /api/v1/admin/groups/:id` của nhóm `REJECTED` đó
**Then** response có Loại phản ánh, Khu vực, lý do từ chối và các thời điểm
**And** ảnh, mô tả, tọa độ chính xác, địa chỉ và vị trí nhập tay là `null`
**And** URL ảnh đã cấp trước lúc từ chối không tải được ảnh nữa
**And** Phản ánh không nằm trong phạm vi của `WARD_OFFICER` nào

**Given** Admin gọi lệnh từ chối
**When** thiếu `reason` hoặc `reason` chỉ có khoảng trắng
**Then** backend trả 400 kèm lỗi theo trường

**Given** một Phản ánh thuộc Nhóm ở Received, In Progress, Completed, Closed hoặc `REJECTED`
**When** Admin gọi lệnh từ chối
**Then** backend trả 409 với mã `INVALID_STATE`
**And** mọi lệnh khác của Epic này trên một nhóm `REJECTED` cũng trả 409 với mã `INVALID_STATE`

**Given** một tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi `POST /api/v1/admin/reports/:id/reject`
**Then** backend trả 403

**Yêu cầu:** FR-17, FR-12; NFR-4; AD-4, AD-7, AD-9, AD-10, AD-15. Thêm cột lý do, người và thời điểm từ chối, `hiddenAt`, `purgeAfter` trên `report`. Cần: Story 4.4. Chặn từ chối khi Nhóm có Cờ nguy hại Chờ xác nhận thuộc Epic 12. Mở lại dữ liệu ẩn và xóa sau 90 ngày thuộc Epic 11. Người gửi xem lý do trong Mini App thuộc Epic 9. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9.

### Story 4.7: Sửa Loại phản ánh và đổi Phản ánh đại diện

Là Admin,
tôi muốn sửa Loại phản ánh bị chọn sai và chọn Phản ánh rõ nhất làm đại diện,
để Nhóm được hiển thị và phân luồng đúng.

**Acceptance Criteria:**

**Given** một Phản ánh thuộc Nhóm ở Submitted và một Loại phản ánh đang hiển thị, thuộc Lĩnh vực bất kỳ
**When** Admin chọn Loại đó và web gọi `POST /api/v1/admin/reports/:id/change-category` với `categoryId`
**Then** lệnh `changeCategory` đổi Loại phản ánh của Phản ánh; Lĩnh vực đi theo Loại mới
**And** có một sự kiện lịch sử phạm vi `CASE` ghi Admin thao tác, thời điểm, mã Loại cũ và mã Loại mới
**And** Người gửi không nhận thông báo
**And** bộ lọc Lĩnh vực và Loại phản ánh của Hàng chờ dùng Loại mới

**Given** Admin gọi lệnh sửa Loại
**When** `categoryId` không tồn tại hoặc là Loại đã bị ẩn
**Then** backend trả 400 kèm lỗi theo trường

**Given** một Phản ánh thuộc Nhóm không ở Submitted
**When** Admin gọi lệnh sửa Loại
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhóm ở Submitted có từ hai Phản ánh trở lên
**When** Admin chọn một Phản ánh làm đại diện và web gọi `POST /api/v1/admin/groups/:id/set-representative` với `reportId`
**Then** lệnh `setRepresentative` lưu lựa chọn trên Nhóm (cột mới trên `report_group`)
**And** Phản ánh đó hiển thị đầu tiên ở Hàng chờ và ở chi tiết Nhóm
**And** lựa chọn này giữ nguyên khi Nhóm là Nhóm đích của lệnh `mergeGroups` (Story 4.4) hoặc `decideMergeProposal` (Story 4.9); khi chưa có lựa chọn của Admin thì áp quy tắc mặc định hiện hành (Story 4.1; Story 4.10 sửa quy tắc này khi có Ảnh bị gắn cờ)
**And** có một sự kiện lịch sử ghi Admin thao tác và id Phản ánh đại diện mới

**Given** Phản ánh đại diện do Admin chọn bị tách khỏi Nhóm hoặc bị từ chối
**When** lệnh tách hoặc từ chối chạy xong
**Then** Nhóm quay về quy tắc mặc định: Phản ánh gửi sớm nhất

**Given** Admin gọi lệnh đổi Phản ánh đại diện
**When** `reportId` không thuộc Nhóm, hoặc Nhóm không ở Submitted
**Then** backend trả 400 khi `reportId` không thuộc Nhóm, và 409 với mã `INVALID_STATE` khi Nhóm không ở Submitted

**Given** một tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi một trong hai route trên
**Then** backend trả 403

**Yêu cầu:** FR-13 (Admin sửa Loại phản ánh trong Hàng chờ; Admin đổi Phản ánh đại diện); NFR-4; AD-4, AD-7, AD-9. Cần: Story 4.6. Gợi ý sửa Loại theo Nhãn ảnh và việc tính lại Gợi ý phân luồng sau khi sửa Loại thuộc Epic 12.
**Đã chốt 22/11/2026** (AD-4, bảng "Lệnh theo vai trò"): Admin sửa khi Nhóm ở Submitted; Cán bộ phụ trách sửa khi Nhóm ở Received hoặc In Progress, qua route `/officer` của Story 12.7, cùng lệnh `changeCategory`.

### Story 4.8: Hàng chờ hiển thị nhãn phân tích và Mức gợi ý

Là Admin,
tôi muốn thấy Phản ánh nào đang được phân tích và Mức gợi ý của từng Nhóm ngay trên Hàng chờ,
để duyệt Nhóm quan trọng trước mà không phải chờ AI.

**Acceptance Criteria:**

**Given** một Phản ánh vừa gửi, chưa có kết quả phân tích và chưa quá thời hạn phân tích (mặc định 10 phút kể từ lúc gửi, đặt trong setting; nhãn và cách suy ra thuộc Story 3.1)
**When** Admin mở Hàng chờ
**Then** Nhóm của Phản ánh mang nhãn "đang phân tích"
**And** khi quá thời hạn mà vẫn chưa có kết quả, nhãn đổi thành "chưa phân tích"
**And** khi đã có kết quả, Nhóm không còn nhãn nào trong hai nhãn này

**Given** một Nhóm có nhiều Phản ánh, trong đó có Phản ánh chưa có kết quả
**When** Admin mở Hàng chờ
**Then** Nhóm mang nhãn nếu có ít nhất một Phản ánh chưa có kết quả; nếu có cả hai nhãn thì hiện nhãn "chưa phân tích"

**Given** một Nhóm mang nhãn "chưa phân tích"
**When** Admin mở Hàng chờ hoặc chi tiết Nhóm
**Then** nhãn kèm dòng nhắc "Chưa có kết quả AI, hãy tự xem ảnh (kể cả dấu hiệu chất thải nguy hại)" (FR-12)
**And** nhãn "đang phân tích" không có dòng nhắc này

**Given** view SQL do Story 3.1 công bố cho hai nhãn
**When** truy vấn Hàng chờ chạy
**Then** `modules/intake` đọc view đó bằng SQL, không import `modules/analysis`, và không tự tính lại điều kiện thời hạn
**And** không có cột cờ nào được lưu

**Given** các Nhóm thuộc Lĩnh vực thí điểm đã có Mức gợi ý, và các Nhóm chưa có mức nào
**When** Admin xem Hàng chờ theo thứ tự mặc định
**Then** Nhóm có Mức gợi ý Cao đứng trước, rồi Trung bình, rồi Thấp; Nhóm chưa có mức nào xếp như Trung bình; cùng mức thì thời điểm gửi cũ nhất đứng trước
**And** mỗi dòng hiển thị Mức gợi ý của Nhóm, là mức cao nhất trong các Phản ánh của Nhóm
**And** Nhóm chưa có mức nào để trống ô mức, không ghi "Trung bình" (quyết định 52 ngày 23/12/2026)

**Given** Hàng chờ có Nhóm ở nhiều mức
**When** Admin lọc theo một Mức ưu tiên
**Then** chỉ còn các Nhóm có mức đó, tính theo cùng quy tắc với thứ tự sắp

**Given** một Phản ánh thuộc Lĩnh vực thí điểm đã có Mức gợi ý
**When** Admin mở chi tiết Phản ánh (`GET /api/v1/admin/groups/:id`)
**Then** thấy Mức gợi ý kèm danh sách loại rác phát hiện được
**And** Phản ánh thuộc Lĩnh vực khác không có Mức gợi ý

**Given** một Nhóm mang nhãn "đang phân tích" hoặc "chưa phân tích"
**When** Admin tiếp nhận, từ chối, gộp, tách hoặc sửa Loại phản ánh
**Then** các lệnh chạy như với Nhóm đã phân tích xong

**Yêu cầu:** FR-13 (nhãn "đang phân tích", "chưa phân tích", Mức gợi ý, lọc theo Mức ưu tiên), FR-12 (nhãn nhắc Admin tự xem ảnh); NFR-2; AD-11, AD-12, AD-16, AD-27. Story này thêm Mức gợi ý vào hiển thị và thứ tự sắp của Hàng chờ (Story 4.1 chỉ sắp theo thời gian gửi). Cần: Story 4.7; Story 3.1, 3.6.
**Cần chốt:** Nhãn ở mức Nhóm nhiều Phản ánh không có trong PRD. Story hiểu là Nhóm mang nhãn nếu có ít nhất một Phản ánh chưa có kết quả, ưu tiên "chưa phân tích".

### Story 4.9: Xác nhận hoặc bác Đề xuất gom

Là Admin,
tôi muốn xác nhận hoặc bác từng Đề xuất gom của AI,
để chỉ những Phản ánh thật sự cùng hiện trường mới vào chung một Nhóm.

**Acceptance Criteria:**

**Given** một Phản ánh ở nhóm một phần tử, ở Submitted, có Đề xuất gom chờ duyệt do Epic 3 tạo
**When** Admin mở Hàng chờ rồi mở Nhóm đó
**Then** dòng của Nhóm mang nhãn "đề xuất gom"
**And** chi tiết hiển thị Phản ánh mới cạnh Nhóm đích: ảnh, Loại phản ánh, khoảng cách, trạng thái của Nhóm đích và điểm do AI trả

**Given** một Đề xuất gom chờ duyệt có Nhóm đích còn mở
**When** Admin xác nhận và web gọi `POST /api/v1/admin/merge-proposals/:id/decide` với quyết định xác nhận
**Then** lệnh `decideMergeProposal` đưa Phản ánh vào Nhóm đích; Phản ánh nhận trạng thái của Nhóm đích; nhóm một phần tử cũ sang `MERGED` với `mergedIntoId`
**And** Phản ánh đại diện của Nhóm đích do Admin chọn (Story 4.7) được giữ nguyên; nếu chưa chọn thì chọn lại theo quy tắc mặc định
**And** nếu Nhóm đích ở Received hoặc In Progress thì Người gửi của Phản ánh có đúng một dòng thông báo về trạng thái đó; nếu Nhóm đích ở Submitted thì không có thông báo

**Given** một Đề xuất gom chờ duyệt
**When** Admin bác
**Then** Phản ánh ở lại nhóm một phần tử của nó, ở Submitted, và mất nhãn "đề xuất gom"
**And** Đề xuất gom đã bác không quay lại chờ duyệt

**Given** Admin vừa xác nhận hoặc bác một Đề xuất gom
**When** giao dịch kết thúc
**Then** quyết định, Admin quyết định và thời điểm được lưu ở cột riêng trên `merge_proposal`, không ghi đè đề xuất của AI
**And** có một sự kiện lịch sử phạm vi `CASE` cho quyết định của Admin, tách khỏi sự kiện đề xuất của AI

**Given** một Đề xuất gom đã được quyết, hoặc Nhóm đích đã sang Completed hay Closed
**When** Admin gọi lệnh xác nhận
**Then** backend trả 409 với mã `INVALID_STATE`
**And** với Nhóm đích không còn mở, Admin vẫn bác được Đề xuất gom

**Given** các Đề xuất gom đang chờ duyệt
**When** một lệnh gộp, tách hoặc từ chối làm Phản ánh nguồn không còn một mình trong một Nhóm ở Submitted, hoặc làm Nhóm đích sang `MERGED`
**Then** các Đề xuất gom đó bị hủy trong cùng giao dịch, và nhãn "đề xuất gom" mất
**And** lệnh quyết định trên một Đề xuất gom đã hủy trả 409 với mã `INVALID_STATE`

**Given** một Nhóm ở Submitted có Phản ánh đang chờ duyệt Đề xuất gom
**When** Admin gọi lệnh tiếp nhận Nhóm đó
**Then** backend trả 409 với mã `INVALID_STATE`, kèm thông điệp yêu cầu xác nhận hoặc bác Đề xuất gom trước

**Given** một tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi `POST /api/v1/admin/merge-proposals/:id/decide`
**Then** backend trả 403

**Yêu cầu:** FR-14 (xác nhận, bác Đề xuất gom), FR-13 (nhãn "đề xuất gom"); phần lưu riêng phục vụ SM-2 của FR-38; NFR-4; AD-4, AD-7 (quy tắc 8), AD-9, AD-10, AD-12. Thêm cột quyết định trên `merge_proposal`. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 4.8; Epic 3. Lan Cờ nguy hại khi gom thuộc Epic 12.
**Cần chốt:** PRD không nêu Admin có tiếp nhận được một Nhóm khi Phản ánh của nó còn Đề xuất gom chờ duyệt không; FR-52 chỉ đặt điều kiện này cho xác nhận và gỡ Cờ nguy hại. Story đang hiểu: chặn tiếp nhận cho tới khi Admin xác nhận hoặc bác, để không tạo hai Nhóm cho một hiện trường.

### Story 4.10: Quyết định Ảnh bị gắn cờ

Là Admin,
tôi muốn giữ hoặc loại từng Ảnh bị gắn cờ,
để ảnh không hợp lệ không tới tay cán bộ xử lý.

**Acceptance Criteria:**

**Given** một Nhóm ở Submitted có ảnh được Sàng lọc của Epic 3 gắn cờ
**When** Admin mở Hàng chờ rồi mở Nhóm đó
**Then** dòng của Nhóm hiển thị số Ảnh bị gắn cờ
**And** ở chi tiết, mỗi Ảnh bị gắn cờ hiển thị đúng một lý do: không phải cảnh thật, không đọc được, hoặc lặp lại

**Given** một Ảnh bị gắn cờ chưa có quyết định
**When** Admin bấm giữ và web gọi `POST /api/v1/admin/images/:id/decide-flag` với quyết định giữ
**Then** lệnh `decideFlaggedImage` lưu quyết định, Admin quyết định và thời điểm, tách khỏi cờ của AI
**And** ảnh tiếp tục hiển thị như ảnh thường
**And** có một sự kiện lịch sử phạm vi `CASE` cho quyết định

**Given** một Ảnh bị gắn cờ chưa có quyết định
**When** Admin bấm loại
**Then** lệnh gọi hàm của `core/storage` để đặt `hiddenAt` và `purgeAfter` trên ảnh, với `purgeAfter` là lúc loại cộng số ngày giữ dữ liệu ẩn (mặc định 90, đặt trong setting)
**And** từ lúc đó không schema đầu ra của tiền tố nào cấp URL cho ảnh này, và URL đã cấp trước đó không tải được ảnh nữa
**And** ảnh không được dùng làm ảnh trước khi Nghiệm thu và không hiển thị cho Cán bộ phòng ban

**Given** một ảnh không bị gắn cờ, một ảnh đã bị loại, hoặc một ảnh thuộc Nhóm ở Completed, Closed hay `REJECTED`
**When** Admin gọi lệnh quyết định
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Ảnh bị gắn cờ chưa có quyết định, thuộc Nhóm ở Received hoặc In Progress
**When** Admin mở chi tiết Nhóm từ Hàng chờ hoặc danh sách toàn phường và quyết định
**Then** lệnh chạy như với Nhóm ở Submitted; Cán bộ phụ trách không có route này (PRD §4.1, FR-15; chốt 22/11/2026)

**Given** một Nhóm ở Received hoặc In Progress còn Ảnh bị gắn cờ chưa quyết định
**When** Admin mở Hàng chờ và web gọi `GET /api/v1/admin/queue`
**Then** Nhóm đó có trong Hàng chờ, ở khu theo trạng thái của Nhóm (quyết định 51 ngày 23/12/2026)
**And** khi mọi Ảnh bị gắn cờ của Nhóm đã có quyết định, Nhóm rời Hàng chờ, trừ khi Cán bộ phụ trách bị khóa (Story 4.11)
**And** Nhóm ở Received hoặc In Progress không còn việc nào chỉ Admin làm thì không có trong Hàng chờ

**Given** Hàng chờ có Nhóm ở Submitted, Received và In Progress
**When** Admin xem Hàng chờ
**Then** danh sách chia ba khu theo trạng thái: Chờ tiếp nhận, Đã tiếp nhận, Đang xử lý; tiêu đề mỗi khu có số Nhóm của khu, lấy từ backend chứ không đếm trên trang đang tải (quyết định 53 ngày 23/12/2026)
**And** khu Đã tiếp nhận và khu Đang xử lý thu gọn được; khu Chờ tiếp nhận không thu gọn
**And** trong mỗi khu, thứ tự sắp và bộ lọc giữ như Story 4.1 và 4.8
**And** mục Hàng chờ ở menu đếm mọi Nhóm ở Submitted, kể cả Nhóm ở Submitted đang ghim vì có Cờ Chờ xác nhận (Story 12.13); không đếm khu Đã tiếp nhận, Đang xử lý (quyết định 55 ngày 24/12/2026)

**Given** dòng của một Nhóm ở Received hoặc In Progress trong Hàng chờ
**When** Admin xem ô mức
**Then** ô hiện Mức cuối nếu Nhóm đã có, nếu không thì Mức gợi ý, kèm nguồn của mức (Mức cuối hay Mức gợi ý); Admin chỉ xem, không đặt Mức cuối (quyết định 52 ngày 23/12/2026)
**And** thứ tự sắp dùng mức đang hiện; Nhóm không có mức nào để trống ô mức và xếp như Trung bình

**Given** một Nhóm một phần tử mà mọi ảnh của Phản ánh đã bị loại
**When** Admin gọi lệnh tiếp nhận
**Then** backend trả 409 với mã `INVALID_STATE`, kèm thông điệp phải từ chối Phản ánh
**And** Admin từ chối được Phản ánh đó theo Story 4.6

**Given** một Nhóm có một Phản ánh bị loại hết ảnh và còn Phản ánh khác có ảnh hợp lệ
**When** Admin gọi lệnh tiếp nhận Nhóm, hoặc từ chối riêng Phản ánh bị loại hết ảnh
**Then** cả hai lệnh đều chạy được

**Given** một Nhóm có nhiều Phản ánh, trong đó có Phản ánh mang Ảnh bị gắn cờ
**When** hệ thống chọn Phản ánh đại diện mặc định
**Then** đó là Phản ánh gửi sớm nhất trong số các Phản ánh không có Ảnh bị gắn cờ; nếu mọi Phản ánh đều có thì là Phản ánh gửi sớm nhất

**Given** một tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi `POST /api/v1/admin/images/:id/decide-flag`
**Then** backend trả 403

**Yêu cầu:** FR-15, FR-13 (số Ảnh bị gắn cờ, quy tắc chọn Phản ánh đại diện theo Ảnh bị gắn cờ, Nhóm đã chuyển còn việc chỉ Admin làm trong Hàng chờ, Mức cuối trên dòng của Nhóm đó); NFR-4; AD-4, AD-7, AD-9, AD-14, AD-15; `chot-2026-10-29.md` quyết định 51 đến 53 và 55. PRD không xếp tầng cho FR-15; story này bị bỏ theo khi cắt bước 2 (FR-9), nên đứng riêng. Nếu cắt story này, phần chia khu theo trạng thái chuyển sang Story 4.11. Ghim Nhóm có Cờ nguy hại trên mọi khu thuộc Story 12.13. Cần: Story 4.9; Epic 3. Story thêm cột quyết định Admin (giữ hoặc loại, Admin quyết định, thời điểm quyết định) trên bảng `image` do Story 0.10 tạo; cột do `core/storage` ghi, qua hàm giống cách đặt `hiddenAt`. Chặn loại ảnh mang nhãn "nguy hại" hoặc "y tế" khi Cờ Chờ xác nhận thuộc Epic 12. Xóa ảnh bị loại sau 90 ngày và mở lại ảnh đang ẩn thuộc Epic 11.

### Story 4.11: Chuyển lại quyền phụ trách cho Cán bộ phường khác

Là Admin,
tôi muốn chuyển một Nhóm đang mở sang Cán bộ phường khác,
để Nhóm không bị bỏ dở khi Cán bộ phụ trách vắng hoặc bị khóa.

**Acceptance Criteria:**

**Given** một Nhóm ở Received hoặc In Progress do Cán bộ phường A phụ trách, và Cán bộ phường B không bị khóa
**When** Admin chọn B và web gọi `POST /api/v1/admin/groups/:id/transfer-owner` với `ownerOfficerId`
**Then** lệnh `transferOwner` đặt B làm Cán bộ phụ trách; trạng thái Nhóm, Mức cuối và Nhiệm vụ giữ nguyên
**And** có một sự kiện lịch sử phạm vi `CASE` ghi Admin thao tác, thời điểm, Cán bộ phụ trách cũ và mới
**And** A và B mỗi người có một dòng thông báo về việc chuyển

**Given** một Nhóm vừa được chuyển từ A sang B
**When** truy vấn đọc ghép phạm vi của `core/scope`
**Then** Nhóm, Nhiệm vụ của Nhóm và thông báo về Nhiệm vụ từ lúc đó thuộc phạm vi của B
**And** A gọi GET theo id của Nhóm dưới `/officer` nhận 404

**Given** Admin gọi lệnh chuyển
**When** `ownerOfficerId` thiếu, trùng Cán bộ phụ trách hiện tại, là tài khoản bị khóa, hoặc không phải Cán bộ phường
**Then** backend trả 400 kèm lỗi theo trường

**Given** một Nhóm ở Submitted, Completed, Closed hoặc `REJECTED`
**When** Admin gọi lệnh chuyển
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Cán bộ phường bị khóa còn phụ trách Nhóm đang mở
**When** Admin mở danh sách Nhóm toàn phường
**Then** web hiển thị tên cán bộ đó kèm số Nhóm đang mở còn phụ trách, và lọc được danh sách theo cán bộ đó để chuyển lại từng Nhóm
**And** `GET /api/v1/admin/owner-officers` có tham số để trả thêm các Cán bộ phường bị khóa còn phụ trách Nhóm đang mở, kèm số Nhóm

**Given** một Nhóm ở Received hoặc In Progress có Cán bộ phụ trách bị khóa
**When** Admin mở Hàng chờ
**Then** Nhóm đó có trong Hàng chờ, ở khu theo trạng thái của Nhóm, và dòng ghi tên Cán bộ phụ trách bị khóa (quyết định 51 ngày 23/12/2026)
**And** Admin mở được Nhóm từ dòng đó để chuyển lại
**And** khi Nhóm đã chuyển cho một Cán bộ phường không bị khóa, Nhóm rời Hàng chờ, trừ khi còn Ảnh bị gắn cờ chưa quyết định (Story 4.10)
**And** ô mức của dòng theo quy tắc của Story 4.10 (quyết định 52)

**Given** Admin sắp khóa một tài khoản `WARD_OFFICER` ở màn hình khóa tài khoản (Epic 1, Story 1.5)
**When** màn hình gọi `GET /api/v1/admin/owner-officers` kèm tham số `userId` của tài khoản đó
**Then** response trả đúng cán bộ đó, kể cả khi chưa bị khóa, kèm số Nhóm đang mở (Received, In Progress) cán bộ đang phụ trách
**And** số này bằng số Nhóm trong danh sách Nhóm toàn phường lọc theo cán bộ đó, để Admin chuyển lại từng Nhóm (Epic 4 chỉ làm truy vấn đếm; hiển thị số trên hộp xác nhận khóa là phần của màn hình Epic 1)

**Given** một tài khoản `WARD_OFFICER`, kể cả là Cán bộ phụ trách của Nhóm
**When** tìm cách chuyển Nhóm
**Then** dưới `/officer` không có route chuyển quyền phụ trách, và gọi route dưới `/admin` nhận 403

**Yêu cầu:** FR-18 (Admin chuyển lại quyền phụ trách; số Nhóm của Cán bộ phường bị khóa), FR-13 (Nhóm có Cán bộ phụ trách bị khóa trong Hàng chờ); NFR-4; AD-4, AD-7, AD-9, AD-10; `chot-2026-10-29.md` quyết định 51 đến 53. Tầng cắt giảm: Cắt-6. Nếu Story 4.10 bị cắt cùng bước 2, story này làm phần chia khu theo trạng thái, huy hiệu menu và ô mức của Story 4.10. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 4.3; Story 1.4 (tạo Cán bộ phường), Story 1.5 (khóa). Màn hình khóa tài khoản thuộc Epic 1 và dùng truy vấn đếm ở trên.
**Cần chốt:** Bước cắt 6 ở §10.3 ghi cắt "chuyển quyền phụ trách (FR-18)", trong khi FR-16 và NFR-4 dựa vào Cán bộ phụ trách. Story đang hiểu: chỉ story này bị cắt; phần ghi Cán bộ phụ trách khi tiếp nhận và phạm vi dòng của Cán bộ phường (Story 4.3) là lõi, không cắt. Nếu cắt story này, Nhóm của Cán bộ phường bị khóa không có cách chuyển trong hệ thống.

## Epic 5: Xử lý của Cán bộ phường

Cán bộ phường mở các Nhóm được chuyển cho mình, đặt Mức cuối, ghi Xác minh hiện trường, gửi Yêu cầu bổ sung cho Người gửi, và theo dõi tiến độ mọi Nhiệm vụ của các Nhóm mình phụ trách.

### Story 5.1: Xem danh sách và chi tiết Nhóm mình phụ trách

Là Cán bộ phường,
tôi muốn xem các Nhóm phản ánh Admin đã chuyển cho mình và mở từng Nhóm,
để biết mình đang phụ trách việc gì và nắm đủ thông tin để xử lý.

**Acceptance Criteria:**

**Given** Cán bộ phường A là Cán bộ phụ trách của một số Nhóm
**When** A mở màn hình Nhóm của tôi trên web và web gọi `GET /api/v1/officer/groups`
**Then** response là `PageResult` chỉ gồm các Nhóm có `ownerOfficer` là A, do truy vấn của `modules/casework` trả qua DTO riêng của `/officer`
**And** mỗi dòng có Phản ánh đại diện, số Phản ánh, Loại phản ánh, Khu vực, trạng thái, thời điểm tiếp nhận (Mức cuối do Story 5.2 thêm)
**And** danh sách lọc được theo trạng thái (mặc định là Nhóm đang mở: Received, In Progress), Lĩnh vực và Loại phản ánh; sắp theo thời điểm tiếp nhận cũ nhất trước

**Given** một Nhóm do A phụ trách
**When** A mở Nhóm và web gọi `GET /api/v1/officer/groups/:id`
**Then** response có trạng thái, thời điểm tiếp nhận và mọi Phản ánh trong Nhóm
**And** mỗi Phản ánh có Loại phản ánh, mô tả, ảnh qua URL `/files/:id` có chữ ký, vị trí, địa chỉ, Khu vực, thời điểm gửi, họ tên và số điện thoại của Người gửi

**Given** một Nhóm do Cán bộ phường B phụ trách, và một Nhóm còn ở Submitted
**When** A gọi `GET /api/v1/officer/groups/:id` với id của từng Nhóm đó
**Then** backend trả 404 cho cả hai
**And** không Nhóm nào trong hai Nhóm đó có trong `GET /api/v1/officer/groups` của A

**Given** một Nhóm do A phụ trách có một ảnh đã bị Admin loại, và một nhóm `REJECTED` của một Phản ánh bị từ chối
**When** A mở chi tiết Nhóm mình phụ trách, và gọi `GET /api/v1/officer/groups/:id` với id của nhóm `REJECTED`
**Then** ảnh bị loại không có trong response và không có URL
**And** lời gọi tới nhóm `REJECTED` trả 404

**Given** một tài khoản `WARD_LEADER`
**When** gọi hai GET trên
**Then** nhận mọi Nhóm của phường theo phạm vi của `core/scope`
**And** với một nhóm `REJECTED` đang ẩn, response có Loại phản ánh, Khu vực, lý do từ chối và các thời điểm; ảnh, mô tả, tọa độ chính xác, địa chỉ và vị trí nhập tay là `null`

**Given** một tài khoản `ADMIN`, `TASK_ASSIGNEE` hoặc `RESIDENT`
**When** gọi `GET /api/v1/officer/groups`
**Then** backend trả 403
**And** menu web của Cán bộ phường không có mục Hàng chờ

**Yêu cầu:** nền màn hình cho FR-19 đến FR-22; NFR-4, NFR-7; AD-2, AD-14, AD-15. Cần: Story 4.3. Màn hình của Lãnh đạo thuộc Epic 9; ở đây chỉ bảo đảm route trả đúng phạm vi cho `WARD_LEADER`. Hiển thị Gợi ý phân luồng, Cờ nguy hại và nút đóng Nhóm trên màn hình này thuộc Epic 12.

### Story 5.2: Đặt Mức cuối cho Nhóm phản ánh

Là Cán bộ phường,
tôi muốn đặt hoặc đổi Mức cuối của Nhóm mình phụ trách,
để mức ưu tiên do người quyết định, không do AI.

**Acceptance Criteria:**

**Given** một Nhóm do mình phụ trách, ở Received hoặc In Progress, thuộc Lĩnh vực bất kỳ, kể cả khi Phản ánh còn nhãn "đang phân tích" hoặc "chưa phân tích"
**When** Cán bộ phường chọn Thấp, Trung bình hoặc Cao và web gọi `POST /api/v1/officer/groups/:id/set-final-priority` với mức đã chọn
**Then** lệnh `setFinalPriority` lưu Mức cuối kèm người đặt và thời điểm (ba cột mới trên `report_group`, nơi ghi là `core/lifecycle`)
**And** Mức gợi ý không đổi, vì lưu ở cột riêng
**And** Story này thêm Mức cuối vào dòng của danh sách và vào chi tiết Nhóm của Story 5.1 (`GET /api/v1/officer/groups` và `GET /api/v1/officer/groups/:id`), trống khi chưa đặt

**Given** một Nhóm đã có Mức cuối
**When** Cán bộ phường đổi sang mức khác
**Then** Mức cuối, người đặt và thời điểm được cập nhật
**And** mỗi lần đặt hoặc đổi có một sự kiện lịch sử phạm vi `CASE` ghi người thao tác, thời điểm, mức cũ, mức mới và Mức gợi ý lúc đó

**Given** một Nhóm thuộc Lĩnh vực thí điểm đã có kết quả của Epic 3
**When** Cán bộ phường mở ô chọn Mức cuối
**Then** Mức gợi ý và danh sách loại rác phát hiện được hiển thị cạnh ô chọn
**And** với Nhóm thuộc Lĩnh vực khác, hoặc khi chưa có kết quả AI, phần này để trống và ô chọn vẫn dùng được

**Given** Cán bộ phường gọi lệnh đặt Mức cuối
**When** thiếu mức hoặc mức không thuộc Thấp, Trung bình, Cao
**Then** backend trả 400 kèm lỗi theo trường

**Given** một Nhóm do mình phụ trách ở Completed hoặc Closed
**When** Cán bộ phường gọi lệnh đặt Mức cuối
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhóm do Cán bộ phường khác phụ trách, hoặc một Nhóm ở Submitted
**When** Cán bộ phường gọi lệnh đặt Mức cuối
**Then** backend trả 404

**Given** một tài khoản `ADMIN` hoặc `WARD_LEADER`
**When** gọi `POST /api/v1/officer/groups/:id/set-final-priority`
**Then** backend trả 403

**Yêu cầu:** FR-19, FR-12; NFR-4; AD-3, AD-4, AD-7, AD-9. Cần: Story 5.1. Việc chặn giao Nhiệm vụ khi Nhóm chưa có Mức cuối do lệnh `assignTask` của Epic 6 kiểm. Story này tạo `report_group.finalPriority` và hai cột người đặt, thời điểm đặt. Phần hiển thị Mức gợi ý và loại rác chỉ có dữ liệu khi đã có Epic 3.

### Story 5.3: Theo dõi Nhiệm vụ của các Nhóm mình phụ trách

Là Cán bộ phường,
tôi muốn xem và lọc mọi Nhiệm vụ thuộc các Nhóm mình phụ trách,
để biết việc nào đang chậm và cần can thiệp.

**Acceptance Criteria:**

**Given** các Nhóm do Cán bộ phường A phụ trách đã có Nhiệm vụ do Epic 6 tạo
**When** A mở màn hình Nhiệm vụ trên web và web gọi `GET /api/v1/officer/tasks`
**Then** response là `PageResult` gồm mọi Nhiệm vụ thuộc các Nhóm có `ownerOfficer` là A, kể cả Nhiệm vụ đã đóng
**And** mỗi dòng có Nhóm (Phản ánh đại diện, Loại phản ánh), Đơn vị xử lý, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái nhiệm vụ, Hạn chót và nhãn quá hạn
**And** danh sách sắp theo Hạn chót gần nhất trước

**Given** danh sách Nhiệm vụ của A
**When** A lọc theo trạng thái nhiệm vụ, Đơn vị xử lý hoặc Người nhận
**Then** chỉ còn các Nhiệm vụ khớp bộ lọc

**Given** các Nhiệm vụ ở nhiều trạng thái, có Nhiệm vụ đã qua Hạn chót
**When** A lọc theo "quá hạn"
**Then** chỉ còn Nhiệm vụ ở Assigned, Accepted hoặc Returned đã qua Hạn chót
**And** Nhiệm vụ ở Submitted hoặc On Hold đã qua Hạn chót không có trong kết quả và không mang nhãn quá hạn

**Given** mốc nhắc sắp quá hạn (mặc định 24 giờ, đặt trong setting)
**When** A lọc theo "sắp quá hạn"
**Then** chỉ còn Nhiệm vụ ở Assigned, Accepted hoặc Returned chưa qua Hạn chót và còn không quá mốc đó đến Hạn chót
**And** "quá hạn" và "sắp quá hạn" được tính lúc đọc từ Hạn chót và trạng thái; không có cột cờ nào được lưu

**Given** một Nhóm do A phụ trách có nhiều Nhiệm vụ song song
**When** A mở chi tiết Nhóm (`GET /api/v1/officer/groups/:id`)
**Then** mỗi Nhiệm vụ của Nhóm là một dòng: Đơn vị, vai trò chủ trì hoặc phối hợp, Người nhận, trạng thái, Hạn chót
**And** từ mỗi dòng A mở được `GET /api/v1/officer/tasks/:id`

**Given** một Nhiệm vụ thuộc Nhóm do Cán bộ phường B phụ trách
**When** A gọi `GET /api/v1/officer/tasks/:id` với id đó
**Then** backend trả 404, và Nhiệm vụ đó không có trong danh sách của A
**And** ảnh đại diện trên dòng Nhiệm vụ không bao giờ là ảnh đã bị loại

**Given** một tài khoản `WARD_LEADER`
**When** gọi `GET /api/v1/officer/tasks`
**Then** nhận mọi Nhiệm vụ của phường theo phạm vi của `core/scope`
**And** tài khoản `ADMIN` gọi route này nhận 403

**Yêu cầu:** FR-22 (xem trạng thái và Hạn chót; lọc theo trạng thái nhiệm vụ, Đơn vị xử lý, Người nhận, quá hạn, sắp quá hạn; dòng Nhiệm vụ ở chi tiết Nhóm); NFR-4; AD-2, AD-13 (quá hạn là vị từ), AD-16. PRD không xếp tầng cho phần xem và lọc của FR-22. Cần: Story 5.1; Epic 6. Cột mốc và hai bộ lọc "chưa đọc", "chưa xử lý" ở Story 9.10 của Epic 9 (FR-62). Xem lịch sử của Nhiệm vụ dùng màn hình lịch sử của Epic 9. Thông báo quá hạn và nhãn "quá hạn đọc" thuộc Epic 11.

### Story 5.4: Ghi Xác minh hiện trường

Là Cán bộ phường,
tôi muốn ghi ghi chú và ảnh khi ra xem hiện trường trước lúc giao việc,
để Người nhận biết tình trạng thật của hiện trường.

**Acceptance Criteria:**

**Given** một Nhóm do mình phụ trách ở Received, và Cán bộ phường mở web trên trình duyệt điện thoại
**When** Cán bộ phường nhập ghi chú, chụp ảnh qua `<input type="file" accept="image/*" capture>`, web tải từng ảnh lên `POST /api/v1/uploads` rồi gọi `POST /api/v1/officer/groups/:id/field-checks` với ghi chú và các `uploadId`
**Then** use case của `modules/casework` gọi `assertGroupState` trước, rồi chèn một dòng vào `field_check` (bảng mới, nơi ghi là `modules/casework`) và gắn các ảnh, trong cùng một giao dịch
**And** mỗi ảnh mang nguồn `WEB_CAPTURE`, thời điểm là lúc tải lên, và vị trí từ Geolocation của trình duyệt nếu Cán bộ phường cho phép
**And** có một sự kiện lịch sử phạm vi `CASE` ghi người thao tác và thời điểm, payload chỉ gồm id

**Given** một Nhóm đã có Xác minh hiện trường
**When** Cán bộ phụ trách mở chi tiết Nhóm
**Then** mọi lần Xác minh hiện trường hiển thị theo thời gian, gồm ghi chú, ảnh, người ghi và thời điểm
**And** mỗi lần ghi tạo một bản ghi mới, không ghi đè lần trước

**Given** màn hình ghi Xác minh hiện trường
**When** mở trên trình duyệt điện thoại (Chrome trên Android) ở chiều rộng nhỏ
**Then** nhập ghi chú, chụp ảnh và gửi được mà không cần cuộn ngang
**And** Cán bộ phường từ chối quyền vị trí thì vẫn gửi được, ảnh không có vị trí

**Given** Cán bộ phường gọi lệnh ghi Xác minh hiện trường
**When** không có ghi chú và không có ảnh nào, hoặc một `uploadId` không do chính mình tải lên
**Then** backend trả 400
**And** `uploadId` đã bị dọn trả mã `UPLOAD_EXPIRED`

**Given** một Nhóm do mình phụ trách ở In Progress, Completed hoặc Closed
**When** Cán bộ phường gọi lệnh ghi Xác minh hiện trường
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhóm do Cán bộ phường khác phụ trách
**When** Cán bộ phường gọi lệnh ghi Xác minh hiện trường
**Then** backend trả 404
**And** tài khoản `ADMIN` hoặc `WARD_LEADER` gọi route này nhận 403

**Given** một Nhóm chưa có Xác minh hiện trường
**When** Cán bộ phường giao Nhiệm vụ theo Epic 6
**Then** việc giao không bị chặn vì thiếu Xác minh hiện trường

**Yêu cầu:** FR-20; NFR-4, NFR-7; AD-2, AD-9, AD-14, AD-25. Tầng cắt giảm: Cắt-6. Cần: Story 5.1. Việc hiển thị kết quả Xác minh hiện trường cho Người nhận trên app mobile (FR-42) thuộc Epic 7, đọc bảng `field_check` bằng SQL.

### Story 5.5: Đổi Hạn chót của Nhiệm vụ đang mở

Là Cán bộ phường,
tôi muốn đổi Hạn chót của một Nhiệm vụ đang mở,
để Hạn chót khớp với tình hình xử lý thật.

**Acceptance Criteria:**

**Given** một Nhiệm vụ đang mở thuộc Nhóm mình phụ trách
**When** Cán bộ phường chọn Hạn chót mới ở tương lai và web gọi `POST /api/v1/officer/tasks/:id/change-deadline` với Hạn chót mới
**Then** lệnh `changeDeadline` lưu Hạn chót mới; trạng thái Nhiệm vụ không đổi
**And** có một sự kiện lịch sử phạm vi `CASE` ghi người thao tác, thời điểm, Hạn chót cũ và Hạn chót mới
**And** Người nhận có đúng một dòng thông báo "Hạn chót đổi"

**Given** một Nhiệm vụ vừa được đổi Hạn chót
**When** Cán bộ phường xem danh sách Nhiệm vụ của Story 5.3
**Then** Hạn chót mới hiển thị, và nhãn quá hạn, bộ lọc "quá hạn", "sắp quá hạn" tính theo Hạn chót mới

**Given** Cán bộ phường gọi lệnh đổi Hạn chót
**When** thiếu Hạn chót hoặc Hạn chót ở quá khứ
**Then** backend trả 400 kèm lỗi theo trường và Hạn chót cũ giữ nguyên

**Given** một Nhiệm vụ đã đóng: Approved, Cancelled, hoặc Declined đã xét
**When** Cán bộ phường gọi lệnh đổi Hạn chót
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhiệm vụ phối hợp ngoài hệ thống ở Accepted (FR-59, không có Người nhận)
**When** Cán bộ phụ trách đổi Hạn chót
**Then** Hạn chót mới được lưu và ghi lịch sử như trên
**And** không dòng thông báo nào được chèn cho ai (Nhiệm vụ loại này do Epic 12 tạo)

**Given** một Nhiệm vụ thuộc Nhóm do Cán bộ phường khác phụ trách
**When** Cán bộ phường gọi lệnh đổi Hạn chót
**Then** backend trả 404
**And** tài khoản `ADMIN` hoặc `WARD_LEADER` gọi route này nhận 403

**Yêu cầu:** FR-22 (phần đổi Hạn chót); NFR-4; AD-4, AD-7, AD-9, AD-10. Tầng cắt giảm: Cắt-7. Loại thông báo thêm vào enum của `core/notification`. Cần: Story 5.3; Epic 6. Việc đặt Hạn chót mới khi gỡ Cờ nguy hại thuộc FR-52 (Epic 12), không dùng story này và không bị cắt theo. Việc nhắc lại theo Hạn chót mới thuộc Epic 11. Câu chữ thông báo thuộc Epic 9.

### Story 5.6: Gửi Yêu cầu bổ sung cho Người gửi

Là Cán bộ phường,
tôi muốn hỏi thêm Người gửi của một Phản ánh,
để có đủ thông tin trước khi giao việc hoặc trong lúc xử lý.

**Acceptance Criteria:**

**Given** một Phản ánh thuộc Nhóm mình phụ trách, Nhóm ở Received hoặc In Progress
**When** Cán bộ phường nhập nội dung cần hỏi và web gọi `POST /api/v1/officer/reports/:id/supplement-requests`
**Then** use case của `modules/casework` gọi `assertGroupState` trước, rồi chèn một dòng vào `supplement_request` (bảng mới, nơi ghi là `modules/casework`) gắn với đúng Phản ánh đó
**And** chỉ Người gửi của Phản ánh đó có một dòng thông báo "có Yêu cầu bổ sung"; Người gửi khác trong cùng Nhóm không nhận
**And** có một sự kiện lịch sử phạm vi `CASE` ghi người thao tác và thời điểm, payload chỉ gồm id

**Given** một Phản ánh đã có Yêu cầu bổ sung
**When** Cán bộ phụ trách mở chi tiết Nhóm
**Then** dưới Phản ánh đó hiển thị từng Yêu cầu bổ sung: nội dung, thời điểm gửi, và tình trạng "đang mở", "đã trả lời" hoặc "đã đóng"
**And** tình trạng được suy ra lúc đọc: "đang mở" khi chưa có câu trả lời và Nhóm ở Received hoặc In Progress; bảng `supplement_request` không có cột trạng thái

**Given** một Yêu cầu bổ sung đang mở
**When** Nhóm sang Closed
**Then** Yêu cầu đó hết mở mà không cần lệnh nào chạy thêm, và hiển thị "đã đóng"

**Given** Cán bộ phường gọi lệnh gửi Yêu cầu bổ sung
**When** thiếu nội dung hoặc nội dung chỉ có khoảng trắng
**Then** backend trả 400 kèm lỗi theo trường

**Given** một Phản ánh thuộc Nhóm mình phụ trách, Nhóm ở Completed hoặc Closed
**When** Cán bộ phường gọi lệnh gửi Yêu cầu bổ sung
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Phản ánh ở Submitted hoặc Rejected, hoặc thuộc Nhóm do Cán bộ phường khác phụ trách
**When** Cán bộ phường gọi lệnh gửi Yêu cầu bổ sung
**Then** backend trả 404, vì Phản ánh nằm ngoài phạm vi
**And** tài khoản `ADMIN` hoặc `WARD_LEADER` gọi route này nhận 403

**Yêu cầu:** FR-21 (phần Cán bộ phường gửi yêu cầu); NFR-4; AD-2, AD-9, AD-10, AD-20, AD-25. Tầng cắt giảm: Cắt-7. Cần: Story 5.1. Câu chữ thông báo và danh sách thông báo trong Mini App thuộc Epic 9. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9.
**Cần chốt:** FR-21 chỉ nêu Yêu cầu bổ sung đang mở tự đóng khi Nhóm sang Closed, không nói gì khi Nhóm sang Completed. Kiến trúc (AD-20) không cho cột trạng thái và coi "đang mở" là chưa có câu trả lời và Nhóm ở Received hoặc In Progress. Story đang hiểu theo AD-20: Yêu cầu chưa trả lời cũng hết mở khi Nhóm sang Completed, và Người gửi không trả lời được nữa (Story 5.7).

### Story 5.7: Người gửi trả lời Yêu cầu bổ sung trong Mini App

Là Người gửi,
tôi muốn trả lời Yêu cầu bổ sung bằng chữ và ảnh ngay trong Mini App,
để phản ánh của tôi có đủ thông tin và được xử lý tiếp.

**Acceptance Criteria:**

**Given** Người gửi có ít nhất một Yêu cầu bổ sung đang mở trên Phản ánh của mình
**When** mở Mini App và Mini App gọi `GET /api/v1/resident/supplement-requests`
**Then** nhận các Yêu cầu bổ sung đang mở của chính mình, mỗi dòng có nội dung yêu cầu, thời điểm và Phản ánh liên quan
**And** khi không có Yêu cầu bổ sung đang mở, Mini App không có nút hay màn hình nào để bổ sung thông tin vào Phản ánh

**Given** một Yêu cầu bổ sung đang mở
**When** Người gửi nhập chữ, chọn ảnh, hoặc cả hai, rồi gửi: Mini App nén mỗi ảnh về tối đa 2 MB, tải ảnh lên `POST /api/v1/uploads` trước, rồi gọi `POST /api/v1/resident/supplement-requests/:id/reply` kèm header `Idempotency-Key`
**Then** câu trả lời và ảnh được gắn vào đúng Yêu cầu bổ sung đó, tức đúng Phản ánh của Người gửi, kể cả khi Phản ánh thuộc Nhóm nhiều phần tử
**And** Yêu cầu bổ sung hết mở và hiển thị "đã trả lời"
**And** Cán bộ phụ trách của Nhóm có một dòng thông báo "Người gửi đã trả lời Yêu cầu bổ sung", và thấy câu trả lời cùng ảnh dưới Phản ánh đó ở chi tiết Nhóm
**And** có một sự kiện lịch sử phạm vi `CASE` ghi Người gửi và thời điểm, payload chỉ gồm id

**Given** lệnh trả lời đã thành công
**When** Mini App gửi lại với cùng `Idempotency-Key` và cùng nội dung
**Then** backend trả lại kết quả của lần đầu, không tạo câu trả lời thứ hai và không chèn thêm thông báo
**And** cùng khóa nhưng khác nội dung trả 409 với mã `IDEMPOTENCY_KEY_REUSED`
**And** dòng khóa được chèn là lệnh đầu tiên của giao dịch, trước `assertGroupState`

**Given** lệnh trả lời thất bại vì mất mạng
**When** Người gửi bấm thử lại
**Then** Mini App giữ nguyên chữ đã nhập và gửi lại với cùng `Idempotency-Key`; ảnh được tải lại trước khi gửi lệnh
**And** luồng này không dùng hàng đợi gửi lại của vỏ Mini App

**Given** Người gửi gọi lệnh trả lời
**When** không có chữ và không có ảnh nào
**Then** backend trả 400

**Given** một Yêu cầu bổ sung không còn mở: đã có câu trả lời, hoặc Nhóm đã sang Completed hay Closed
**When** Người gửi gọi lệnh trả lời với một khóa mới
**Then** backend trả 409 với mã `INVALID_STATE`, và Mini App báo yêu cầu đã đóng
**And** Yêu cầu đó không còn trong `GET /api/v1/resident/supplement-requests`

**Given** một Yêu cầu bổ sung gửi cho Người gửi khác, kể cả trong cùng Nhóm
**When** Người gửi gọi `POST /api/v1/resident/supplement-requests/:id/reply` với id đó
**Then** backend trả 404
**And** Yêu cầu đó không có trong danh sách của Người gửi này
**And** Yêu cầu bổ sung của một Phản ánh đang ẩn không có trong danh sách của ai

**Given** một Phản ánh đã có câu trả lời Yêu cầu bổ sung
**When** tác vụ xóa của Epic 11 cần xóa dữ liệu của Phản ánh đó
**Then** `modules/casework` có một hàm xóa chữ và ảnh trả lời của Phản ánh đó, chạy lại nhiều lần cho cùng kết quả

**Yêu cầu:** FR-21 (phần Người gửi trả lời); NFR-4, NFR-10; AD-2, AD-9, AD-10, AD-14, AD-15 (quy tắc 5), AD-19, AD-20, AD-25. Tầng cắt giảm: Cắt-7. Thêm cột chữ trả lời và thời điểm trả lời trên `supplement_request` (Story 5.6); nơi ghi là `modules/casework`; ảnh trả lời gắn qua `core/storage`. Loại thông báo thêm vào enum của `core/notification`. Cần: Story 5.6. Điểm vào màn hình này từ thông báo và từ chi tiết phản ánh trong Mini App do Epic 9 nối. Quy tắc "hết mở khi Nhóm sang Completed" theo điểm cần chốt ở Story 5.6.

## Epic 6: Phân công nhiệm vụ

Cán bộ phường giao Nhiệm vụ có Hạn chót cho một Cán bộ phòng ban, giao lại khi Nhiệm vụ trước đã đóng, và thu hồi kèm lý do.

### Story 6.1: Giao Nhiệm vụ cho một Cán bộ phòng ban

Là Cán bộ phường,
tôi muốn giao một Nhiệm vụ có Hạn chót cho một Cán bộ phòng ban của một Đơn vị xử lý,
để Nhóm phản ánh mình phụ trách có người xử lý ngoài hiện trường.

**Acceptance Criteria:**

**Given** một Nhóm phản ánh ở Received hoặc In Progress mà tôi là Cán bộ phụ trách, đã có Mức cuối
**When** trên web tôi mở chi tiết Nhóm, bấm giao Nhiệm vụ, chọn một Đơn vị xử lý, một Người nhận, một Hạn chót ở tương lai, rồi gửi `POST /api/v1/officer/groups/:id/tasks`
**Then** lệnh `assignTask` của `core/lifecycle` tạo một Nhiệm vụ ở Assigned với đúng Đơn vị, Người nhận và Hạn chót đã chọn
**And** Nhiệm vụ lưu chế độ của Đơn vị (`IN_SYSTEM`) chép từ danh mục lúc tạo, và `readClockStartedAt` bằng thời điểm giao (AD-13)
**And** Nhóm giữ trạng thái hiện tại (Received hoặc In Progress), không Người gửi nào nhận thông báo
**And** bảng `task` được tạo bằng Flyway trong story này, nơi ghi duy nhất là `core/lifecycle`, có cột "đang mở" do lifecycle duy trì và cột `readClockStartedAt` (story này đặt khi giao; Story 11.3 chỉ đọc); use case nằm ở `modules/assignment`

**Given** lệnh `assignTask` vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi việc giao Nhiệm vụ, kèm id Nhóm, id mọi Phản ánh của Nhóm, id Nhiệm vụ, id Đơn vị, id Người nhận, Hạn chót, tác nhân là Cán bộ phường và thời điểm
**And** có đúng một dòng thông báo loại "có Nhiệm vụ mới" cho Người nhận, trỏ tới Nhiệm vụ (FR-33)

**Given** form giao Nhiệm vụ trên web
**When** web gọi `GET /api/v1/officer/groups/:id/assignment-options` và `GET /api/v1/officer/units/:unitId/assignees`
**Then** danh sách Đơn vị chỉ gồm Đơn vị xử lý ở chế độ trong hệ thống và không bị ẩn
**And** danh sách Người nhận chỉ gồm tài khoản Cán bộ phòng ban thuộc Đơn vị đã chọn và không bị khóa
**And** Đơn vị ở chế độ phối hợp ngoài hệ thống không có trong danh sách của story này

**Given** Đơn vị X đã có một Nhiệm vụ đang mở trong Nhóm (Assigned, Accepted, Submitted, Returned, On Hold, hoặc Declined chưa xét)
**When** tôi giao thêm một Nhiệm vụ cho Đơn vị X trong cùng Nhóm
**Then** backend trả 409 với mã `ALREADY_EXISTS`, nhờ chỉ mục duy nhất một phần trên cặp Nhóm và Đơn vị của các Nhiệm vụ đang mở (AD-8)
**And** giao cho Đơn vị Y chưa có Nhiệm vụ đang mở trong Nhóm thì thành công, hai Nhiệm vụ chạy song song
**And** trên form, Đơn vị đã có Nhiệm vụ đang mở không chọn được và hiện lý do

**Given** một Nhóm tôi phụ trách đang ở Completed hoặc Closed
**When** tôi gọi lệnh giao Nhiệm vụ
**Then** backend trả 409 với mã `INVALID_STATE`
**And** trên web nút giao bị khóa và hiện lý do theo trạng thái Nhóm, lấy từ `assignment-options`

**Given** một Nhóm ở Received mà tôi phụ trách, chưa có Mức cuối
**When** tôi gọi lệnh giao Nhiệm vụ
**Then** backend trả 409 với mã `FINAL_PRIORITY_REQUIRED`, khai trong enum mã lỗi của backend
**And** trên web nút giao bị khóa và hiện lý do "Nhóm chưa có Mức cuối"

**Given** một request giao Nhiệm vụ thiếu Đơn vị, thiếu Người nhận, thiếu Hạn chót, hoặc có Hạn chót ở quá khứ
**When** backend kiểm request
**Then** backend trả 400 kèm `fields` nêu từng trường sai và không tạo Nhiệm vụ
**And** Người nhận không thuộc Đơn vị đã chọn, không có vai trò Cán bộ phòng ban, hoặc đang bị khóa cũng bị trả 400 kèm `fields`
**And** Đơn vị đang bị ẩn bị trả 400 kèm `fields`

**Given** một Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi `GET assignment-options` hoặc lệnh giao với id Nhóm đó
**Then** backend trả 404
**And** tài khoản Admin gọi các route này nhận 403; tài khoản Lãnh đạo gọi `POST` nhận 403
**And** `GET /officer/units/:unitId/assignees` với Đơn vị bị ẩn hoặc ở chế độ phối hợp ngoài hệ thống trả 404

**Yêu cầu:** FR-23; FR-33 (thông báo Nhiệm vụ mới), FR-35 (lịch sử); AD-2, AD-4, AD-7, AD-8, AD-9, AD-10, AD-13, AD-18, AD-25; NFR-4. Tầng: Lõi. Cần: Epic 4 (Nhóm đã Received, có Cán bộ phụ trách); Story của FR-19 ở Epic 5 (Mức cuối và màn hình chi tiết Nhóm); Epic 1 (Đơn vị xử lý, tài khoản Cán bộ phòng ban). Loại thông báo "có Nhiệm vụ mới" (`TASK_ASSIGNED`) thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Không gồm: khóa giao việc khi Nhóm có Cờ nguy hại, bước giao từ Gợi ý phân luồng, giao cho Đơn vị phối hợp ngoài hệ thống (đều thuộc Epic 12).
**Cần chốt:** FR-23 không nêu tài khoản Cán bộ phòng ban đang bị khóa có được chọn làm Người nhận không. Story loại tài khoản bị khóa khỏi danh sách và từ chối ở lệnh, suy từ FR-3 (khóa cán bộ thì phải thu hồi và giao lại) và FR-16.

### Story 6.2: Điền sẵn Hạn chót và xem số Nhiệm vụ đang mở của Người nhận

Là Cán bộ phường,
tôi muốn Hạn chót được điền sẵn theo Mức cuối và thấy mỗi Cán bộ phòng ban đang giữ bao nhiêu Nhiệm vụ,
để tôi giao nhanh, đúng hạn quy định và không dồn việc cho một người.

**Acceptance Criteria:**

**Given** một Nhóm tôi phụ trách có Mức cuối Thấp hoặc Trung bình
**When** web mở form giao và gọi `GET /api/v1/officer/groups/:id/assignment-options`
**Then** response có Hạn chót gợi ý bằng thời điểm hiện tại cộng 10 ngày làm việc, tính bằng `core/calendar` theo lịch ngày làm việc trong cấu hình
**And** ô Hạn chót trên form được điền sẵn giá trị đó

**Given** một Nhóm tôi phụ trách có Mức cuối Cao
**When** web mở form giao
**Then** Hạn chót gợi ý bằng thời điểm hiện tại cộng 1 ngày làm việc

**Given** hai setting "số ngày làm việc của Hạn chót mặc định" (mặc định 10, đặt trong setting) và "số ngày làm việc của Hạn chót khi Mức cuối là Cao" (mặc định 1, đặt trong setting), khai trong enum của `core/settings` và nạp từ `config/seed`
**When** giá trị của một setting đổi
**Then** các lần gợi ý sau đó dùng giá trị mới
**And** Hạn chót của Nhiệm vụ đã giao không đổi
**And** không có hằng số 10 hay 1 trong mã của web hay backend ngoài file mặc định

**Given** form giao đã điền sẵn Hạn chót
**When** tôi sửa Hạn chót sang một thời điểm khác ở tương lai rồi giao
**Then** Nhiệm vụ nhận Hạn chót tôi đã sửa
**And** Hạn chót để trống hoặc ở quá khứ vẫn bị từ chối như Story 6.1

**Given** Đơn vị đã chọn có ba Cán bộ phòng ban, trong đó một người đang là Người nhận của hai Nhiệm vụ đang mở
**When** web gọi `GET /api/v1/officer/units/:unitId/assignees`
**Then** mỗi người trong danh sách có số Nhiệm vụ đang mở mà mình là Người nhận, tính trên toàn phường; người chưa có việc hiện 0
**And** response chỉ chứa con số, không chứa nội dung Nhiệm vụ của Nhóm tôi không phụ trách

**Yêu cầu:** FR-23; AD-2, AD-16; quyết định 15. Tầng: Lõi. Cần: Story 6.1; `core/calendar` và `core/settings` từ Epic 0 (Story 0.9); Story sửa setting của Epic 1 (cho tiêu chí giá trị setting đổi).

### Story 6.3: Thu hồi Nhiệm vụ

Là Cán bộ phường,
tôi muốn thu hồi một Nhiệm vụ kèm lý do,
để tôi lấy lại việc khi Người nhận không xử lý được và giao cho người khác.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Assigned, Accepted hoặc Returned thuộc Nhóm tôi phụ trách
**When** trên web tôi bấm thu hồi, nhập lý do, rồi gửi `POST /api/v1/officer/tasks/:id/cancel`
**Then** lệnh `cancelTask` chuyển Nhiệm vụ sang Cancelled, lưu lý do, và Nhiệm vụ hết là Nhiệm vụ đang mở
**And** Nhóm giữ trạng thái hiện tại và không Người gửi nào nhận thông báo
**And** lệnh kết thúc bằng `settleGroup`

**Given** lệnh `cancelTask` vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Nhiệm vụ chuyển sang Cancelled, kèm trạng thái trước, tác nhân là Cán bộ phường và thời điểm; payload không chứa câu chữ của lý do
**And** có đúng một dòng thông báo loại "Nhiệm vụ bị thu hồi" cho Người nhận, trỏ tới Nhiệm vụ; lý do được đọc từ Nhiệm vụ lúc hiển thị (FR-33, AD-10)

**Given** một request thu hồi không có lý do hoặc lý do chỉ gồm khoảng trắng
**When** backend kiểm request
**Then** backend trả 400 kèm `fields`, Nhiệm vụ giữ nguyên trạng thái

**Given** một Nhiệm vụ ở Submitted
**When** tôi gọi lệnh thu hồi
**Then** backend trả 409 với mã `INVALID_STATE`
**And** trên web nút thu hồi bị khóa với lý do "Phải Nghiệm thu trước"

**Given** một Nhiệm vụ ở Declined, Approved hoặc Cancelled
**When** tôi gọi lệnh thu hồi
**Then** backend trả 409 với mã `INVALID_STATE` và không ghi lịch sử, không chèn thông báo

**Given** một Nhiệm vụ đã Cancelled
**When** bất kỳ lệnh nào yêu cầu đổi trạng thái của nó
**Then** backend trả 409 với mã `INVALID_STATE`, vì Cancelled là trạng thái kết thúc

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi lệnh thu hồi với id đó
**Then** backend trả 404
**And** tài khoản Admin và tài khoản Lãnh đạo gọi lệnh này nhận 403

**Yêu cầu:** FR-43; FR-33, FR-35; AD-2, AD-7, AD-9, AD-10. Tầng: Lõi. Thêm vào `task` cột lý do thu hồi và thời điểm thu hồi. Loại thông báo "Nhiệm vụ bị thu hồi" (`TASK_CANCELLED`) thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. `cancelTask` viết cho Assigned, Accepted, Returned; trạng thái On Hold do Epic 12 thêm vào bảng chuyển. Cần: Story 6.1; nút thu hồi nằm trên dòng Nhiệm vụ ở chi tiết Nhóm (màn hình của FR-22, Epic 5). Không gồm: thu hồi Nhiệm vụ ở On Hold và thu hồi tự động khi xác nhận Cờ nguy hại (Epic 12). Trường hợp thu hồi làm Nhóm sang Completed viết ở Story 8.6.

### Story 6.4: Chọn và đổi Đơn vị chủ trì

Là Cán bộ phường,
tôi muốn mỗi Nhóm có đúng một Đơn vị chủ trì trong các Nhiệm vụ đang mở và đổi được khi Nhiệm vụ chủ trì cũ đóng,
để luôn rõ Nhiệm vụ nào quyết định nội dung trả lời Người gửi.

**Acceptance Criteria:**

**Given** một Nhóm tôi phụ trách chưa có Nhiệm vụ nào
**When** tôi giao Nhiệm vụ đầu tiên và không chọn gì về chủ trì
**Then** Nhiệm vụ đó là Nhiệm vụ chủ trì (`isLead` là true)
**And** sự kiện lịch sử của lần giao ghi vai trò chủ trì
**And** bảng `task` có thêm cột `isLead` và một chỉ mục duy nhất một phần: mỗi Nhóm nhiều nhất một Nhiệm vụ chủ trì đang mở (AD-8)

**Given** Nhóm đã có một Nhiệm vụ chủ trì đang mở
**When** tôi giao Nhiệm vụ cho một Đơn vị khác
**Then** Nhiệm vụ mới mặc định là phối hợp
**And** nếu request đặt Nhiệm vụ mới là chủ trì thì backend trả 409 với mã `ALREADY_EXISTS`
**And** trên form, ô "Đơn vị chủ trì" bị khóa và nêu tên Đơn vị đang chủ trì

**Given** Nhóm có một Nhiệm vụ chủ trì đã Approved và không có Nhiệm vụ chủ trì đang mở
**When** tôi gửi request giao Nhiệm vụ mới có đặt chủ trì
**Then** backend trả 409 với mã `ALREADY_EXISTS`, vì chỉ mục duy nhất chỉ chặn chủ trì đang mở nên lệnh `assignTask` kiểm riêng điều kiện này
**And** Nhiệm vụ mới không có request đặt chủ trì thì được tạo là phối hợp
**And** trên form, ô "Đơn vị chủ trì" bị khóa và nêu tên Đơn vị đã Approved

**Given** Nhóm chưa có Nhiệm vụ chủ trì đang mở và chưa có Nhiệm vụ chủ trì nào đã Approved
**When** tôi mở form giao
**Then** ô "Đơn vị chủ trì" được chọn sẵn và tôi bỏ chọn được
**And** nếu tôi bỏ chọn, Nhiệm vụ được tạo là phối hợp và chi tiết Nhóm nêu rõ Nhóm chưa có Đơn vị chủ trì

**Given** Nhiệm vụ chủ trì của Nhóm đã đóng ở Cancelled hoặc Declined (lý do được chấp nhận), và Nhóm còn một Nhiệm vụ đang mở của Đơn vị khác
**When** tôi gửi `POST /api/v1/officer/tasks/:id/set-lead` cho Nhiệm vụ đang mở đó
**Then** lệnh `setLeadTask` đặt Nhiệm vụ đó làm chủ trì
**And** có một sự kiện lịch sử phạm vi `CASE` ghi việc đổi Đơn vị chủ trì, kèm id Nhiệm vụ chủ trì cũ và mới
**And** lệnh không chèn thông báo nào, vì FR-33 không có sự kiện đổi chủ trì

**Given** Nhiệm vụ chủ trì của Nhóm đang mở, hoặc đã Approved
**When** tôi gọi `setLeadTask` cho một Nhiệm vụ khác của Nhóm
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhiệm vụ không còn mở, hoặc một Nhiệm vụ có chế độ Đơn vị không phải `IN_SYSTEM`
**When** tôi gọi `setLeadTask` cho Nhiệm vụ đó
**Then** backend trả 409 với mã `INVALID_STATE`, vì Nhiệm vụ chủ trì chỉ thuộc Đơn vị trong hệ thống (AD-8)

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi `setLeadTask` với id đó
**Then** backend trả 404
**And** tài khoản Admin và tài khoản Lãnh đạo gọi lệnh này nhận 403

**Yêu cầu:** FR-23; FR-35; AD-7, AD-8, AD-9. Tầng: Lõi. Cần: Story 6.1, Story 6.3 (để có Nhiệm vụ chủ trì đã đóng); nhánh Declined kiểm được sau Story 7.7.
**Cần chốt:** (1) FR-23 chỉ nói đổi chủ trì "khi Nhiệm vụ chủ trì cũ đóng". Story hiểu "đóng" là Cancelled hoặc Declined đã xét (theo PRD dòng 218 và 255), nên Nhiệm vụ chủ trì đã Approved vẫn là chủ trì và không đổi được. (2) Khi giao từng Nhiệm vụ một, việc "chọn khác" cho Nhiệm vụ đầu tiên làm Nhóm tạm chưa có Đơn vị chủ trì, trong khi §4 ghi mỗi Nhóm có đúng một Đơn vị chủ trì khi đã giao việc. Story cho bỏ chọn và chỉ hiện thông tin, không chặn.

### Story 6.5: Giao lại Nhiệm vụ

Là Cán bộ phường,
tôi muốn giao một Nhiệm vụ mới sau khi Nhiệm vụ trước đã đóng ở Declined hoặc Cancelled,
để việc không bị bỏ dở khi người cũ không làm được.

**Acceptance Criteria:**

**Given** Nhiệm vụ của Đơn vị X trong Nhóm tôi phụ trách đã Cancelled, và Nhóm đang ở Received hoặc In Progress
**When** trên web tôi bấm "Giao lại" ở dòng Nhiệm vụ đó, chọn Người nhận và Hạn chót, rồi giao cho cùng Đơn vị X
**Then** `assignTask` tạo một Nhiệm vụ mới ở Assigned với Người nhận mới, Hạn chót mới và `readClockStartedAt` mới
**And** Nhiệm vụ cũ giữ nguyên trạng thái Cancelled, lý do và lịch sử của nó
**And** form giao lại mở sẵn Đơn vị của Nhiệm vụ cũ, Hạn chót được gợi ý lại như Story 6.2, không chép Hạn chót cũ

**Given** Nhiệm vụ của Đơn vị X đã đóng ở Declined (lý do được chấp nhận)
**When** tôi giao một Nhiệm vụ mới cho Đơn vị X hoặc cho Đơn vị Y
**Then** Nhiệm vụ mới được tạo ở Assigned
**And** Nhiệm vụ Declined cũ không đổi

**Given** Nhóm đang ở In Progress khi tôi giao lại
**When** lệnh chạy xong
**Then** Nhóm vẫn ở In Progress; nếu Nhóm đang ở Received thì vẫn ở Received
**And** không Người gửi nào nhận thông báo
**And** Người nhận mới nhận một dòng thông báo loại "có Nhiệm vụ mới", và có một sự kiện lịch sử ghi lần giao, như Story 6.1

**Given** Nhiệm vụ chủ trì của Nhóm đã đóng và Nhóm không còn Nhiệm vụ chủ trì đang mở hay đã Approved
**When** tôi giao lại
**Then** ô "Đơn vị chủ trì" được chọn sẵn cho Nhiệm vụ mới, theo quy tắc của Story 6.4

**Given** Nhiệm vụ của Đơn vị X ở Declined nhưng chưa được xét lý do
**When** tôi giao một Nhiệm vụ mới cho Đơn vị X
**Then** backend trả 409 với mã `ALREADY_EXISTS`, vì Declined chưa xét vẫn là Nhiệm vụ đang mở
**And** dòng Nhiệm vụ đó không có nút "Giao lại"

**Given** Nhóm đã sang Completed hoặc Closed
**When** tôi giao lại
**Then** backend trả 409 với mã `INVALID_STATE`

**Yêu cầu:** FR-25; FR-33, FR-35; AD-7, AD-8. Tầng: Lõi. Cần: Story 6.1, 6.2, 6.3, 6.4; nhánh Declined kiểm được sau Story 7.7; nút "Giao lại" nằm trên dòng Nhiệm vụ ở chi tiết Nhóm (màn hình của FR-22, Epic 5). Không gồm: khóa giao lại khi Nhóm là Nhóm nguy hại (Epic 12).

## Epic 7: Nhận hoặc từ chối nhiệm vụ

Cán bộ phòng ban xem Nhiệm vụ của mình trên app mobile, chấp nhận, hoặc từ chối kèm lý do. Cán bộ phường xét lý do từ chối.

### Story 7.1: Xem danh sách Nhiệm vụ của mình trên app mobile

Là Cán bộ phòng ban,
tôi muốn xem danh sách các Nhiệm vụ mình là Người nhận ngay khi mở app,
để tôi biết việc nào đang chờ và việc nào đã quá hạn.

**Acceptance Criteria:**

**Given** tôi đã đăng nhập app mobile và là Người nhận của một số Nhiệm vụ
**When** app mở màn hình danh sách và gọi `GET /api/v1/assignee/tasks`
**Then** tôi thấy mọi Nhiệm vụ mình là Người nhận, ở mọi trạng thái nhiệm vụ, trả theo `PageResult` với `page` và `pageSize`
**And** mỗi dòng có Loại phản ánh và Khu vực của Phản ánh đại diện, Mức cuối, Hạn chót, trạng thái nhiệm vụ và tên Đơn vị xử lý
**And** danh sách sắp mặc định theo Hạn chót gần nhất trước
**And** route do `modules/tasks` phục vụ, dùng DTO riêng của tiền tố `/assignee`, đọc bảng `task` bằng SQL

**Given** danh sách Nhiệm vụ
**When** tôi lọc theo một trạng thái nhiệm vụ
**Then** danh sách chỉ còn Nhiệm vụ ở trạng thái đó

**Given** tôi có một Nhiệm vụ ở Accepted đã qua Hạn chót, một Nhiệm vụ ở Submitted đã qua Hạn chót và một Nhiệm vụ ở Assigned chưa tới Hạn chót
**When** tôi lọc "Nhiệm vụ quá hạn"
**Then** danh sách chỉ có Nhiệm vụ ở Accepted
**And** vị từ quá hạn là: Nhiệm vụ ở Assigned, Accepted hoặc Returned và Hạn chót nhỏ hơn thời điểm hiện tại, suy ra lúc đọc, không dùng cột cờ (AD-13); vị từ này khai một chỗ trong `core/lifecycle` và Story 11.2 dùng lại

**Given** một Nhiệm vụ mà Người nhận là Cán bộ phòng ban khác
**When** tôi gọi `GET /api/v1/assignee/tasks`
**Then** Nhiệm vụ đó không có trong danh sách, kể cả khi cùng Đơn vị xử lý với tôi
**And** tài khoản không phải Cán bộ phòng ban gọi route này nhận 403

**Given** tôi chưa có Nhiệm vụ nào, hoặc app mất mạng khi tải danh sách
**When** màn hình danh sách hiện ra
**Then** app hiện trạng thái trống hoặc thông báo lỗi kèm nút thử lại, không hiện màn hình trắng
**And** kéo xuống để tải lại danh sách được

**Yêu cầu:** FR-42; AD-1, AD-2, AD-13; NFR-4, NFR-7. Tầng: Lõi. Cần: Story 6.1 (bảng `task`); Epic 1 (đăng nhập app mobile); vỏ app mobile từ Story 0.14. Không gồm: nhãn quá hạn và nhãn do tác vụ theo thời gian (Epic 11).

### Story 7.2: Xem chi tiết Nhiệm vụ

Là Người nhận,
tôi muốn mở chi tiết một Nhiệm vụ để xem ảnh, vị trí và yêu cầu của việc,
để tôi quyết định nhận việc và biết phải tới đâu.

**Acceptance Criteria:**

**Given** một Nhiệm vụ đang mở mà tôi là Người nhận
**When** tôi bấm vào Nhiệm vụ trong danh sách và app gọi `GET /api/v1/assignee/tasks/:id`
**Then** chi tiết hiện: ảnh trước của các Phản ánh trong Nhóm, mô tả và Loại phản ánh của từng Phản ánh (Phản ánh đại diện đứng đầu), Mức cuối, Hạn chót, trạng thái nhiệm vụ, tên Đơn vị xử lý của tôi và vai trò chủ trì hoặc phối hợp của Nhiệm vụ
**And** chi tiết hiện tên các Đơn vị khác đang có Nhiệm vụ đang mở trong cùng Nhóm, không kèm nội dung Nhiệm vụ của họ
**And** response không chứa họ tên, số điện thoại của Người gửi, và không chứa Mốc đã đọc hay Mốc đã xử lý của Nhiệm vụ khác
**And** màn hình mở được trực tiếp bằng id Nhiệm vụ, để thông báo dẫn tới (phần thông báo thuộc Epic 9)

**Given** Nhóm của Nhiệm vụ có một ảnh đã bị Admin loại
**When** tôi mở chi tiết Nhiệm vụ
**Then** ảnh bị loại không có trong response và không có URL nào được cấp cho ảnh đó
**And** mọi ảnh khác có URL dạng `/files/:id` có chữ ký, sống ngắn

**Given** Nhóm của Nhiệm vụ có kết quả Xác minh hiện trường do Cán bộ phường ghi
**When** tôi mở chi tiết Nhiệm vụ
**Then** chi tiết hiện ghi chú và ảnh của Xác minh hiện trường
**And** Nhóm chưa có Xác minh hiện trường thì mục này không hiện

**Given** một Nhiệm vụ của tôi đã đóng (Approved, Cancelled, hoặc Declined có lý do được chấp nhận)
**When** tôi mở chi tiết
**Then** response chỉ còn thông tin của Nhiệm vụ (trạng thái, Hạn chót, Đơn vị, Loại phản ánh, Khu vực, lý do thu hồi hoặc lý do từ chối nếu có); không có ảnh, mô tả, tọa độ, địa chỉ của Nhóm (AD-2)
**And** app hiện rõ Nhiệm vụ đã đóng và không có nút thao tác

**Given** id của một Nhiệm vụ mà tôi không phải Người nhận, hoặc id không tồn tại
**When** tôi gọi `GET /api/v1/assignee/tasks/:id`
**Then** backend trả 404

**Yêu cầu:** FR-42; AD-2, AD-14, AD-20; NFR-4. Tầng: Lõi. Cần: Story 7.1; Story 6.4 (vai trò chủ trì hoặc phối hợp); Story của FR-20 ở Epic 5 cho tiêu chí Xác minh hiện trường (FR-20 thuộc Cắt-6; khi cắt thì bỏ tiêu chí đó). Hai mục còn lại của chi tiết theo FR-42 viết ở story có dữ liệu: lý do các lần bị trả lại (Story 8.5); Người đi cùng của lần nộp gần nhất (Story 8.8). Bản đồ viết ở Story 7.3, Mốc đã đọc ở Story 7.4. Không gồm: nút "Báo chất thải nguy hại" và màn hình On Hold (Epic 12).
**Cần chốt:** (1) AD-2 ghi "nội dung Nhóm chỉ có khi Nhiệm vụ còn mở" là giả định của kiến trúc; FR-42 và NFR-4 không nêu giới hạn này. Story theo AD-2: Nhiệm vụ đã đóng (kể cả Approved) không còn trả ảnh, mô tả, vị trí. (2) FR-42 liệt kê "vị trí, mô tả, Loại phản ánh" ở số ít trong khi Nhóm có thể có nhiều Phản ánh. Story hiển thị theo từng Phản ánh của Nhóm, Phản ánh đại diện đứng đầu.

### Story 7.3: Xem vị trí Nhiệm vụ trên bản đồ

Là Người nhận,
tôi muốn thấy vị trí của Nhóm phản ánh trên bản đồ trong chi tiết Nhiệm vụ,
để tôi biết phải tới đâu.

**Acceptance Criteria:**

**Given** chi tiết Nhiệm vụ đang mở (Story 7.2)
**When** màn hình hiện phần vị trí
**Then** app hiện bản đồ bằng `maplibre_gl`, với `mapStyleUrl` từ `/config`, và ghim tại vị trí của các Phản ánh trong Nhóm, kèm địa chỉ nếu có
**And** bản đồ bị giới hạn trong khung của phường; APK không chứa khóa bản đồ nào (AD-21)
**And** khi bản đồ không tải được, tọa độ và địa chỉ vẫn hiện dạng chữ

**Given** Nhóm của Nhiệm vụ có nhiều Phản ánh, trong đó một Phản ánh chưa có địa chỉ
**When** màn hình hiện phần vị trí
**Then** mỗi Phản ánh có một ghim, Phản ánh chưa có địa chỉ chỉ hiện tọa độ

**Given** một Nhiệm vụ đã đóng (Approved, Cancelled, hoặc Declined có lý do được chấp nhận)
**When** tôi mở chi tiết
**Then** màn hình không có bản đồ, không có tọa độ và địa chỉ (AD-2)

**Yêu cầu:** FR-42; AD-2, AD-21; NFR-4. Tầng: Lõi. Cần: Story 7.2.

### Story 7.4: Ghi Mốc đã đọc khi mở chi tiết Nhiệm vụ

Là Người nhận,
tôi muốn việc mở chi tiết Nhiệm vụ được ghi lại thành Mốc đã đọc,
để hệ thống biết tôi đã xem việc được giao.

**Acceptance Criteria:**

**Given** một Nhiệm vụ mà tôi là Người nhận và `task.readAt` còn trống
**When** app mở chi tiết và gọi `POST /api/v1/assignee/tasks/:id/read`
**Then** lệnh `markTaskRead` ghi `task.readAt` bằng thời điểm backend nhận lệnh
**And** có một sự kiện lịch sử phạm vi `CASE` ghi Mốc đã đọc, tác nhân là Người nhận
**And** cột `readAt` được thêm vào bảng `task` trong story này; việc xem không ghi gì qua `GET` (AD-3)

**Given** `task.readAt` đã có giá trị
**When** app gọi lại `POST /api/v1/assignee/tasks/:id/read`
**Then** backend trả thành công, `readAt` không đổi và không có sự kiện lịch sử mới

**Given** một thông báo đẩy của Nhiệm vụ đã tới máy, hoặc tôi đã đánh dấu đã đọc thông báo đó trong danh sách thông báo
**When** tôi chưa mở chi tiết Nhiệm vụ
**Then** `task.readAt` vẫn trống

**Given** id của một Nhiệm vụ mà tôi không phải Người nhận, hoặc id không tồn tại
**When** tôi gọi `POST /api/v1/assignee/tasks/:id/read`
**Then** backend trả 404

**Yêu cầu:** FR-62 (ghi Mốc đã đọc); FR-35; AD-3, AD-7, AD-9, AD-20. Tầng: Lõi. Cần: Story 7.2.

### Story 7.5: Chấp nhận Nhiệm vụ

Là Người nhận,
tôi muốn chấp nhận một Nhiệm vụ được giao,
để Cán bộ phường và Người gửi biết việc đã có người xử lý.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Assigned mà tôi là Người nhận, thuộc Nhóm đang ở Received
**When** trên app mobile tôi bấm chấp nhận và app gọi `POST /api/v1/assignee/tasks/:id/accept`
**Then** lệnh `acceptTask` chuyển Nhiệm vụ sang Accepted
**And** `settleGroup` chuyển Nhóm từ Received sang In Progress, nên mọi Phản ánh trong Nhóm ở In Progress
**And** mỗi Người gửi của Nhóm nhận đúng một dòng thông báo loại "phản ánh sang In Progress", trỏ tới Phản ánh của mình (FR-32)

**Given** lệnh `acceptTask` vừa chạy xong trên Nhóm ở Received
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử ghi Nhiệm vụ từ Assigned sang Accepted, tác nhân là Người nhận
**And** có một sự kiện lịch sử ghi Nhóm từ Received sang In Progress, kèm id mọi Phản ánh của Nhóm

**Given** Nhóm đã ở In Progress vì một Nhiệm vụ song song khác đã được chấp nhận
**When** tôi chấp nhận Nhiệm vụ của mình
**Then** Nhiệm vụ sang Accepted, Nhóm giữ In Progress
**And** không Người gửi nào nhận thêm thông báo

**Given** `task.readAt` còn trống vì tôi chấp nhận mà app chưa ghi được Mốc đã đọc
**When** lệnh `acceptTask` chạy
**Then** lệnh ghi `task.readAt` tại thời điểm đó và ghi sự kiện lịch sử của mốc (AD-20)
**And** nếu `readAt` đã có thì giữ nguyên

**Given** một Nhiệm vụ của tôi ở Accepted, Declined, Submitted, Returned, Approved hoặc Cancelled
**When** tôi gọi lệnh chấp nhận
**Then** backend trả 409 với mã `INVALID_STATE`
**And** app tải lại chi tiết Nhiệm vụ và hiện trạng thái hiện tại; nút chấp nhận chỉ hiện khi Nhiệm vụ ở Assigned

**Given** id của một Nhiệm vụ mà tôi không phải Người nhận
**When** tôi gọi lệnh chấp nhận
**Then** backend trả 404
**And** tài khoản Cán bộ phường, Lãnh đạo hoặc Admin gọi route này nhận 403

**Yêu cầu:** FR-26; FR-32, FR-35, FR-62; AD-7, AD-9, AD-10, AD-20; PRD §4.1 (Assigned sang Accepted; Received sang In Progress). Tầng: Lõi. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 7.4. Story này viết quy tắc Received sang In Progress trong `settleGroup`.

### Story 7.6: Từ chối Nhiệm vụ kèm lý do

Là Người nhận,
tôi muốn từ chối một Nhiệm vụ không làm được và ghi lý do,
để Cán bộ phường xét và giao cho người phù hợp hơn.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Assigned mà tôi là Người nhận
**When** trên app mobile tôi bấm từ chối, nhập lý do, và app gọi `POST /api/v1/assignee/tasks/:id/decline`
**Then** lệnh `declineTask` chuyển Nhiệm vụ sang Declined và lưu lý do cùng thời điểm từ chối
**And** Nhiệm vụ vẫn là Nhiệm vụ đang mở cho đến khi được xét, nên Đơn vị đó chưa nhận được Nhiệm vụ mới trong Nhóm
**And** Nhóm giữ trạng thái hiện tại, không Người gửi nào nhận thông báo

**Given** lệnh `declineTask` vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử ghi Nhiệm vụ từ Assigned sang Declined, tác nhân là Người nhận; payload không chứa câu chữ của lý do
**And** Cán bộ phụ trách của Nhóm nhận đúng một dòng thông báo loại "Nhiệm vụ bị từ chối, cần xét lý do", trỏ tới Nhiệm vụ (FR-34)
**And** thông báo trỏ tới Nhiệm vụ để web hiển thị theo trạng thái Nhiệm vụ cho đến khi lý do được xét (phần hiển thị thuộc Epic 9)

**Given** một request từ chối không có lý do hoặc lý do chỉ gồm khoảng trắng
**When** backend kiểm request
**Then** backend trả 400 kèm `fields`, Nhiệm vụ giữ Assigned
**And** trên app nút gửi bị khóa khi ô lý do trống

**Given** `task.readAt` còn trống
**When** lệnh `declineTask` chạy
**Then** lệnh ghi `task.readAt` tại thời điểm đó và ghi sự kiện lịch sử của mốc (AD-20)

**Given** một Nhiệm vụ của tôi đã Accepted
**When** tôi gọi lệnh từ chối
**Then** backend trả 409 với mã `INVALID_STATE`
**And** app không hiện nút từ chối cho Nhiệm vụ không ở Assigned; các trạng thái Declined, Submitted, Returned, Approved, Cancelled cũng nhận 409 khi gọi lệnh

**Given** id của một Nhiệm vụ mà tôi không phải Người nhận
**When** tôi gọi lệnh từ chối
**Then** backend trả 404

**Yêu cầu:** FR-27; FR-34, FR-35, FR-62; AD-7, AD-9, AD-10, AD-20. Thêm vào `task` cột lý do và thời điểm từ chối. Tầng: Lõi. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 7.4.

### Story 7.7: Xét lý do từ chối

Là Cán bộ phường,
tôi muốn xem lý do từ chối của một Nhiệm vụ rồi chấp nhận hoặc không chấp nhận,
để tôi giao lại cho người khác hoặc yêu cầu Người nhận tiếp tục.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Declined chưa xét, thuộc Nhóm tôi phụ trách
**When** trên web tôi mở màn hình xét lý do và web gọi `GET /api/v1/officer/tasks/:id/decline`
**Then** tôi thấy Đơn vị, Người nhận, Hạn chót, lý do từ chối và thời điểm từ chối
**And** màn hình có hai nút: chấp nhận lý do và không chấp nhận lý do

**Given** một Nhiệm vụ ở Declined chưa xét, thuộc Nhóm tôi phụ trách
**When** tôi chấp nhận lý do qua `POST /api/v1/officer/tasks/:id/review-decline`
**Then** lệnh `reviewDecline` đóng Nhiệm vụ: Nhiệm vụ giữ trạng thái Declined và hết là Nhiệm vụ đang mở
**And** Nhóm giữ trạng thái hiện tại
**And** web đưa tôi tới bước giao lại của Story 6.5, mở sẵn Đơn vị của Nhiệm vụ vừa đóng

**Given** một Nhiệm vụ ở Declined chưa xét, thuộc Nhóm đang ở Received
**When** tôi không chấp nhận lý do
**Then** Nhiệm vụ chuyển sang Accepted với cùng Người nhận và cùng Hạn chót, không quay về Assigned
**And** `settleGroup` chuyển Nhóm từ Received sang In Progress, và mỗi Người gửi của Nhóm nhận đúng một dòng thông báo loại "phản ánh sang In Progress" (FR-32)
**And** nếu Nhóm đã ở In Progress thì Nhóm giữ nguyên và không Người gửi nào nhận thông báo

**Given** lệnh `reviewDecline` vừa chạy xong, với một trong hai kết quả
**When** kiểm DB trong cùng giao dịch
**Then** Người nhận có đúng một dòng thông báo loại "kết quả xét lý do từ chối", mang kết quả chấp nhận hoặc không chấp nhận, trỏ tới Nhiệm vụ (FR-33)
**And** có một sự kiện lịch sử ghi quyết định xét, trạng thái trước và sau của Nhiệm vụ, tác nhân là Cán bộ phường
**And** khi Nhóm đổi trạng thái thì có thêm một sự kiện lịch sử ghi Received sang In Progress

**Given** một Nhiệm vụ không ở Declined, hoặc ở Declined nhưng đã được xét
**When** tôi gọi `reviewDecline`
**Then** backend trả 409 với mã `INVALID_STATE`
**And** request thiếu trường quyết định bị trả 400 kèm `fields`

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi `GET /officer/tasks/:id/decline` hoặc `POST /officer/tasks/:id/review-decline`
**Then** backend trả 404
**And** tài khoản Admin gọi các route này nhận 403; tài khoản Lãnh đạo gọi `POST` nhận 403

**Yêu cầu:** FR-28; FR-32, FR-33, FR-35; AD-2, AD-4, AD-7, AD-9, AD-10; PRD §4.1 (Declined sang Accepted; Declined đóng). Thêm vào `task` cột kết quả xét và thời điểm xét; cột "đang mở" do lifecycle cập nhật theo đó. Tầng: Lõi. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 7.6; Story 6.5 (bước giao lại). Không gồm: khóa "không chấp nhận" khi Nhóm là Nhóm nguy hại (Epic 12). Trường hợp chấp nhận lý do làm Nhóm sang Completed viết ở Story 8.6.

## Epic 8: Nghiệm thu

Cán bộ phòng ban nộp Minh chứng bằng ảnh chụp trực tiếp tại hiện trường, và ghi Người đi cùng nếu có. Cán bộ phường so ảnh trước và ảnh sau, ghi Kiểm tra hiện trường, rồi duyệt hoặc trả lại. Khi mọi Nhiệm vụ xong, Nhóm sang Completed.

### Story 8.1: Nộp Minh chứng bằng ảnh chụp trực tiếp

Là Người nhận,
tôi muốn chụp ảnh sau xử lý ngay trong app và nộp làm Minh chứng,
để Cán bộ phường có căn cứ Nghiệm thu việc tôi đã làm.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Accepted hoặc Returned mà tôi là Người nhận
**When** trên app mobile tôi bấm nộp Minh chứng
**Then** app mở camera trong app để chụp; không có lựa chọn lấy ảnh từ thư viện
**And** mỗi ảnh được gắn tọa độ GPS và thời điểm lúc chụp, nén về tối đa 2 MB, rồi tải lên `POST /api/v1/uploads` kèm nguồn `CAMERA`, thời điểm chụp và tọa độ
**And** khi máy không cấp quyền vị trí hoặc chưa có tọa độ GPS, app không cho chụp ảnh Minh chứng và nêu lý do

**Given** tôi đã chụp ít nhất một ảnh sau xử lý, có thể kèm ghi chú
**When** app gọi `POST /api/v1/assignee/tasks/:id/evidence` với header `Idempotency-Key`, danh sách `uploadId` và ghi chú
**Then** trong một giao dịch, lệnh `submitEvidence` của `core/lifecycle` chạy trước và chuyển Nhiệm vụ sang Submitted, rồi `modules/acceptance` ghi một dòng `evidence` và gắn các ảnh vào Minh chứng (AD-25)
**And** Nhóm giữ In Progress, không Người gửi nào nhận thông báo
**And** bảng `evidence` được tạo bằng Flyway trong story này, nơi ghi duy nhất là `modules/acceptance`; mỗi dòng có Nhiệm vụ, người nộp, thời điểm nộp và ghi chú

**Given** lệnh nộp Minh chứng vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Nhiệm vụ sang Submitted kèm id Minh chứng, tác nhân là Người nhận
**And** Cán bộ phụ trách của Nhóm nhận đúng một dòng thông báo loại "Minh chứng được nộp", trỏ tới Nhiệm vụ (FR-34)
**And** thời điểm nộp của dòng `evidence` mới nhất là nguồn của Mốc đã xử lý; không có cột riêng lưu mốc này (AD-20)

**Given** một request nộp Minh chứng không có ảnh nào
**When** backend kiểm request
**Then** backend trả 400 kèm `fields`, Nhiệm vụ giữ nguyên trạng thái
**And** trên app nút nộp bị khóa khi chưa có ảnh

**Given** một request nộp Minh chứng có một ảnh mang nguồn khác `CAMERA`, thiếu tọa độ, hoặc thiếu thời điểm chụp
**When** backend kiểm request
**Then** backend trả 400 kèm `fields` và không ghi gì
**And** `uploadId` không do chính tôi tải lên, hoặc đã gắn vào đối tượng khác, bị từ chối; `uploadId` đã bị dọn trả mã `UPLOAD_EXPIRED`

**Given** lệnh nộp đã thành công nhưng app không nhận được response
**When** app gửi lại cùng request với cùng `Idempotency-Key`
**Then** backend trả lại kết quả của lần đầu, không tạo dòng `evidence` thứ hai, không chèn thêm thông báo hay lịch sử
**And** cùng khóa nhưng nội dung khác trả 409 với mã `IDEMPOTENCY_KEY_REUSED`

**Given** một Nhiệm vụ của tôi ở Assigned, Declined, Submitted, Approved hoặc Cancelled
**When** tôi gọi lệnh nộp Minh chứng
**Then** backend trả 409 với mã `INVALID_STATE`
**And** app chỉ hiện nút nộp Minh chứng khi Nhiệm vụ ở Accepted hoặc Returned

**Given** id của một Nhiệm vụ mà tôi không phải Người nhận
**When** tôi gọi lệnh nộp Minh chứng
**Then** backend trả 404

**Yêu cầu:** FR-29; FR-34, FR-35, FR-62 (Mốc đã xử lý); AD-7, AD-9, AD-10, AD-14, AD-19, AD-20, AD-25; NFR-10 (nén 2 MB); A4. Tầng: Lõi. Cần: Story 7.5 (Nhiệm vụ ở Accepted) và màn hình chi tiết của Story 7.2; `Idempotency-Key` từ Story 0.8; vỏ app mobile và camera từ Story 0.14; `/uploads`, `/files` và bảng `image` (đã có cột nguồn, thời điểm chụp, tọa độ) từ Story 0.10; nhánh Returned kiểm được sau story trả lại Nhiệm vụ của epic này. Loại thông báo "Minh chứng được nộp" (`EVIDENCE_SUBMITTED`) thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Không gồm: chặn nộp khi Nhiệm vụ ở On Hold (Epic 12); chọn Người đi cùng (Story 8.8).

### Story 8.2: Giữ bản nháp Minh chứng và nộp lại khi mất mạng

Là Người nhận,
tôi muốn Minh chứng được giữ trên điện thoại khi nộp thất bại vì mất mạng,
để tôi không phải chụp lại khi hiện trường đã dọn xong.

**Acceptance Criteria:**

**Given** tôi đã chụp ảnh Minh chứng và bấm nộp khi điện thoại mất mạng
**When** việc tải ảnh hoặc lệnh nộp thất bại
**Then** app giữ Minh chứng làm bản nháp trên máy, gồm ảnh, tọa độ và thời điểm chụp của từng ảnh, ghi chú và `Idempotency-Key` đã sinh
**And** Nhiệm vụ hiện nhãn "Minh chứng chờ gửi" trên app và có nút thử lại
**And** bản nháp dùng hàng đợi gửi lại của vỏ app mobile (Story 0.14); backend không có khái niệm nháp

**Given** một bản nháp Minh chứng đang chờ gửi
**When** có mạng trở lại và tôi bấm thử lại
**Then** app tải các ảnh chưa tải lên trước, rồi mới gửi lệnh nộp với cùng `Idempotency-Key`
**And** khi lệnh thành công, bản nháp bị xóa khỏi máy và Nhiệm vụ hiện Submitted

**Given** lệnh nộp lần trước thật ra đã tới backend và đã thành công
**When** app gửi lại bản nháp
**Then** Nhiệm vụ có đúng một lần nộp Minh chứng, nhờ `Idempotency-Key`
**And** app coi đây là thành công và xóa bản nháp

**Given** một bản nháp Minh chứng đang chờ gửi
**When** tôi tắt hẳn app rồi mở lại
**Then** bản nháp vẫn còn, kèm ảnh, và gửi lại được

**Given** một bản nháp chờ gửi của Nhiệm vụ mà Cán bộ phường đã thu hồi (Cancelled)
**When** app gửi lại bản nháp
**Then** backend trả 409 với mã `INVALID_STATE` và không lưu khóa idempotency, nên lần gửi sau dùng lại được cùng khóa (AD-19)
**And** app báo lý do Nhiệm vụ đã bị thu hồi và giữ nguyên bản nháp, không tự xóa

**Given** tôi có bản nháp chờ gửi của hai Nhiệm vụ khác nhau
**When** tôi mở danh sách Nhiệm vụ
**Then** mỗi Nhiệm vụ có bản nháp riêng, gửi lại độc lập với nhau

**Yêu cầu:** FR-29; FR-42 (bản nháp của Nhiệm vụ đã Cancelled); NFR-10; AD-19; A5. Tầng: Lõi. Cần: Story 8.1; Story 6.3 (thu hồi); hàng đợi gửi lại từ Story 0.14. Không gồm: bản nháp của Nhiệm vụ đã sang On Hold (Epic 12).

### Story 8.3: Xem ảnh trước và ảnh sau cạnh nhau

Là Cán bộ phường,
tôi muốn xem ảnh trước của các Phản ánh và ảnh sau của Minh chứng cạnh nhau,
để tôi đánh giá việc đã xong chưa trước khi Nghiệm thu.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Submitted thuộc Nhóm tôi phụ trách
**When** trên web tôi mở màn hình Nghiệm thu và web gọi `GET /api/v1/officer/tasks/:id/acceptance`
**Then** màn hình hiện ảnh trước lấy từ mọi Phản ánh đang thuộc Nhóm và ảnh sau lấy từ lần nộp Minh chứng gần nhất, đặt cạnh nhau
**And** mỗi ảnh sau kèm thời điểm chụp và tọa độ GPS; Minh chứng kèm ghi chú, Người nhận và thời điểm nộp
**And** route do `modules/acceptance` phục vụ, dùng DTO riêng của tiền tố `/officer`

**Given** Nhóm có một ảnh đã bị Admin loại
**When** tôi mở màn hình Nghiệm thu
**Then** ảnh bị loại không có trong phần ảnh trước và không có URL nào được cấp cho ảnh đó
**And** mọi ảnh hiển thị dùng URL `/files/:id` có chữ ký, sống ngắn

**Given** Nhiệm vụ đã bị trả lại một lần rồi được nộp lại
**When** tôi mở màn hình Nghiệm thu
**Then** ảnh sau là của lần nộp gần nhất
**And** các lần nộp trước vẫn xem được trên cùng màn hình, kèm quyết định và lý do trả lại của từng lần (có dữ liệu sau Story 8.5)

**Given** tôi mở màn hình Nghiệm thu trên trình duyệt điện thoại
**When** màn hình hẹp hơn bố cục hai cột
**Then** ảnh trước và ảnh sau xếp thành hai khối liền nhau theo chiều dọc, vẫn xem và phóng to được từng ảnh
**And** màn hình không cần cuộn ngang

**Given** một Nhiệm vụ chưa có lần nộp Minh chứng nào
**When** tôi mở màn hình Nghiệm thu
**Then** phần ảnh sau trống và ghi "Chưa có Minh chứng"

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách, hoặc id không tồn tại
**When** tôi gọi `GET /api/v1/officer/tasks/:id/acceptance`
**Then** backend trả 404
**And** tài khoản Admin gọi route này nhận 403; tài khoản Lãnh đạo gọi được và xem được Nhiệm vụ của mọi Nhóm, trừ ảnh bị loại

**Yêu cầu:** FR-30; FR-15 (ảnh bị loại không dùng làm ảnh trước); AD-2, AD-3, AD-14, AD-15; NFR-4, NFR-7. Tầng: Lõi. Cần: Story 8.1. Không gồm: ảnh Kết thúc xử lý nguy hại dùng làm ảnh trước (Epic 12, FR-55).

### Story 8.4: Duyệt Nhiệm vụ

Là Cán bộ phường,
tôi muốn duyệt một Nhiệm vụ đã nộp Minh chứng,
để ghi nhận Đơn vị đó đã xong phần việc của mình.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Submitted thuộc Nhóm tôi phụ trách, và Nhóm còn một Nhiệm vụ đang mở của Đơn vị khác
**When** trên màn hình Nghiệm thu tôi bấm duyệt và web gọi `POST /api/v1/officer/tasks/:id/approve`
**Then** trong một giao dịch, lệnh `approveTask` chạy trước và chuyển Nhiệm vụ sang Approved, rồi `modules/acceptance` ghi quyết định duyệt, người duyệt và thời điểm vào dòng `evidence` của lần nộp gần nhất (AD-25)
**And** Nhiệm vụ hết là Nhiệm vụ đang mở
**And** Nhóm giữ In Progress và không Người gửi nào nhận thông báo, vì còn Nhiệm vụ đang mở

**Given** lệnh `approveTask` vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Nhiệm vụ từ Submitted sang Approved kèm id Minh chứng được duyệt, tác nhân là Cán bộ phường
**And** lệnh không chèn thông báo cho Người nhận, vì FR-33 không có sự kiện "được duyệt"
**And** lệnh kết thúc bằng `settleGroup`

**Given** một Minh chứng đã được duyệt
**When** truy vấn bảng `evidence`
**Then** tìm được thời điểm nộp của lần nộp được duyệt cho từng Nhiệm vụ, đủ để tính SM-3 (FR-38)

**Given** một Nhiệm vụ ở Assigned, Accepted, Declined, Returned, Approved hoặc Cancelled
**When** tôi gọi lệnh duyệt
**Then** backend trả 409 với mã `INVALID_STATE` và không ghi gì
**And** nút duyệt chỉ hiện khi Nhiệm vụ ở Submitted

**Given** hai tab cùng mở màn hình Nghiệm thu của một Nhiệm vụ
**When** tôi duyệt ở tab thứ nhất rồi bấm duyệt ở tab thứ hai
**Then** lệnh thứ hai nhận 409 với mã `INVALID_STATE`, không có sự kiện lịch sử trùng

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi lệnh duyệt với id đó
**Then** backend trả 404
**And** tài khoản Admin và tài khoản Lãnh đạo gọi lệnh này nhận 403

**Yêu cầu:** FR-30; FR-35, FR-38 (SM-3); AD-2, AD-4, AD-7, AD-9, AD-25; PRD §4.1 (Submitted sang Approved). Tầng: Lõi. Thêm vào `evidence` cột quyết định Nghiệm thu (duyệt hoặc trả lại), lý do, người quyết định, thời điểm quyết định. Cần: Story 8.3. Việc Nhóm sang Completed viết ở Story 8.6; Kiểm tra hiện trường viết ở Story 8.7. Không gồm: chặn duyệt khi Nhiệm vụ ở On Hold (Epic 12).

### Story 8.5: Trả lại Nhiệm vụ kèm lý do

Là Cán bộ phường,
tôi muốn trả lại một Nhiệm vụ chưa đạt kèm lý do,
để Người nhận biết phải làm thêm gì rồi nộp lại.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Submitted thuộc Nhóm tôi phụ trách
**When** trên màn hình Nghiệm thu tôi bấm trả lại, nhập lý do, và web gọi `POST /api/v1/officer/tasks/:id/return`
**Then** trong một giao dịch, lệnh `returnTask` chạy trước và chuyển Nhiệm vụ sang Returned, rồi `modules/acceptance` ghi quyết định trả lại, lý do, người quyết định và thời điểm vào dòng `evidence` của lần nộp đó (AD-25)
**And** Nhiệm vụ vẫn là Nhiệm vụ đang mở; Nhóm giữ In Progress
**And** không Người gửi nào nhận thông báo

**Given** lệnh `returnTask` vừa chạy xong
**When** kiểm DB trong cùng giao dịch
**Then** có một sự kiện lịch sử phạm vi `CASE` ghi Nhiệm vụ từ Submitted sang Returned, tác nhân là Cán bộ phường; payload không chứa câu chữ của lý do
**And** Người nhận có đúng một dòng thông báo loại "Nhiệm vụ bị trả lại", trỏ tới Nhiệm vụ; lý do được đọc lúc hiển thị (FR-33)

**Given** một request trả lại không có lý do hoặc lý do chỉ gồm khoảng trắng
**When** backend kiểm request
**Then** backend trả 400 kèm `fields`, Nhiệm vụ giữ Submitted

**Given** một Nhiệm vụ đã bị trả lại
**When** Người nhận mở chi tiết Nhiệm vụ trên app mobile (Story 7.2)
**Then** chi tiết hiện lý do của mọi lần bị trả lại, lần mới nhất đứng đầu, kèm thời điểm
**And** nút nộp Minh chứng hiện lại; lần nộp mới tạo một dòng `evidence` mới và dòng cũ giữ nguyên

**Given** một Nhiệm vụ ở Returned
**When** đọc dữ liệu của Nhiệm vụ
**Then** dòng `evidence` của lần bị trả lại vẫn còn, kèm thời điểm nộp
**And** Mốc đã xử lý của Nhiệm vụ là trống ("chưa xử lý") cho tới lần nộp sau, vì mốc chỉ tính khi Nhiệm vụ ở Submitted hoặc Approved (AD-20)

**Given** một Nhiệm vụ không ở Submitted
**When** tôi gọi lệnh trả lại
**Then** backend trả 409 với mã `INVALID_STATE`

**Given** một Nhiệm vụ thuộc Nhóm mà Cán bộ phường khác phụ trách
**When** tôi gọi lệnh trả lại với id đó
**Then** backend trả 404
**And** tài khoản Admin và tài khoản Lãnh đạo gọi lệnh này nhận 403

**Yêu cầu:** FR-30; FR-33, FR-35, FR-42 (lý do các lần bị trả lại trên app mobile, đặt ở đây vì dữ liệu chỉ có từ story này), FR-62; AD-2, AD-7, AD-9, AD-10, AD-20, AD-25; PRD §4.1 (Submitted sang Returned). Tầng: Lõi. Dùng lại cột quyết định và lý do trên `evidence` do Story 8.4 thêm. Loại thông báo "Nhiệm vụ bị trả lại" (`TASK_RETURNED`) thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 8.4; Story 7.2 (màn hình chi tiết trên app mobile).

### Story 8.6: Hoàn thành Nhóm phản ánh khi mọi Nhiệm vụ xong

Là Người gửi,
tôi muốn được báo kèm ảnh sau xử lý khi phản ánh của tôi đã được xử lý xong,
để tôi biết hiện trường đã được dọn mà không phải hỏi phường.

**Acceptance Criteria:**

**Given** một Nhóm ở In Progress có ba Phản ánh của ba Người gửi, có đúng một Nhiệm vụ đang mở ở Submitted, và Nhóm không có Cờ nguy hại đang hiệu lực
**When** Cán bộ phường duyệt Nhiệm vụ đó theo Story 8.4
**Then** `settleGroup` chuyển Nhóm sang Completed trong cùng giao dịch, nên cả ba Phản ánh ở Completed
**And** có một sự kiện lịch sử ghi Nhóm từ In Progress sang Completed, kèm id mọi Phản ánh, tác nhân là Cán bộ phường đã duyệt

**Given** quy tắc Completed trong `settleGroup`
**When** `settleGroup` chạy ở cuối một lệnh lifecycle bất kỳ
**Then** Nhóm đang ở In Progress sang Completed khi và chỉ khi: (a) không còn Nhiệm vụ đang mở, (b) không có Cờ nguy hại ở Chờ xác nhận hoặc Đã xác nhận, và (c) có ít nhất một Nhiệm vụ Approved
**And** quy tắc này chỉ nằm trong `settleGroup`; không lệnh nào tự đặt Completed
**And** điều kiện (b) và hai ngoại lệ của Epic 12 (Story 12.19: kết luận "hiện trường sạch"; kết luận "còn chất thải thông thường") là điểm nối; story này không viết hành vi Cờ, và khi chưa có Epic 12 thì (b) luôn đạt

**Given** Nhóm vừa sang Completed
**When** kiểm DB trong cùng giao dịch
**Then** mỗi Người gửi của Nhóm có đúng một dòng thông báo loại "phản ánh sang Completed", trỏ tới Phản ánh của mình, kèm tham số là id của ít nhất một ảnh sau xử lý (FR-32)
**And** ảnh sau xử lý lấy từ Minh chứng được duyệt của Nhiệm vụ chủ trì
**And** `group.citizenAnsweredAt` được ghi bằng thời điểm đó, kèm một sự kiện lịch sử của Mốc đã trả lời công dân (AD-20); cột được thêm vào `report_group` trong story này

**Given** một Nhóm ở In Progress có hai Nhiệm vụ song song, một ở Submitted và một ở Accepted
**When** Cán bộ phường duyệt Nhiệm vụ ở Submitted
**Then** Nhóm giữ In Progress
**And** không Người gửi nào nhận thông báo và `citizenAnsweredAt` vẫn trống

**Given** một Nhóm ở In Progress có một Nhiệm vụ Approved và một Nhiệm vụ ở Accepted
**When** Cán bộ phường thu hồi Nhiệm vụ ở Accepted theo Story 6.3
**Then** Nhóm sang Completed, với thông báo, mốc và lịch sử như trên
**And** nếu Nhóm không có Nhiệm vụ Approved nào thì sau khi thu hồi Nhóm giữ trạng thái hiện tại

**Given** một Nhóm ở In Progress có một Nhiệm vụ Approved và một Nhiệm vụ ở Declined chưa xét
**When** Cán bộ phường chấp nhận lý do từ chối theo Story 7.7
**Then** Nhóm sang Completed, với thông báo, mốc và lịch sử như trên

**Given** một Nhóm đã Completed
**When** `settleGroup` chạy lại, hoặc Cán bộ phường gọi lệnh giao Nhiệm vụ cho Nhóm
**Then** không có thông báo hay sự kiện lịch sử mới, và `citizenAnsweredAt` không đổi
**And** lệnh giao Nhiệm vụ nhận 409 với mã `INVALID_STATE`; không có lệnh nào mở lại Nhóm đã Completed

**Given** một Người gửi có hai Phản ánh trong cùng một Nhóm
**When** Nhóm sang Completed
**Then** Người gửi đó nhận đúng một dòng thông báo (AD-10)

**Yêu cầu:** FR-30, FR-43 (thu hồi làm Nhóm Completed); FR-32, FR-35, FR-62 (Mốc đã trả lời công dân); AD-7, AD-9, AD-10, AD-20; PRD §4.1 (In Progress sang Completed). Tầng: Lõi. Loại thông báo "phản ánh sang Completed" thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 8.4; Story 6.3, Story 6.4 (Nhiệm vụ chủ trì); Story 7.7. Không gồm: Nhóm nguy hại sang Completed qua Kết thúc xử lý nguy hại (Epic 12, FR-55); màn hình của Người gửi xem ảnh sau xử lý (Epic 9, FR-31).
**Cần chốt:** (1) Điều kiện Completed viết khác nhau ở bốn chỗ của PRD: dòng 218 (mọi Nhiệm vụ Approved hoặc đóng), dòng 255 (thêm "có ít nhất một Nhiệm vụ Approved" và "không là Nhóm nguy hại"), dòng 643 (sau thu hồi, mọi Nhiệm vụ còn lại đã Approved), dòng 709 (mọi Nhiệm vụ khác đã Approved hoặc đóng). Story theo cách hiểu chặt nhất, là dòng 255 của §4.1: Nhóm chỉ có Nhiệm vụ Cancelled hoặc Declined đã xét thì không sang Completed. (2) Theo §4.1, chấp nhận lý do từ chối hoặc thu hồi Nhiệm vụ đang mở cuối cùng khi đã có Nhiệm vụ Approved làm Nhóm sang Completed ngay, nên bước giao lại (FR-25, FR-28) không còn làm được. Story để `settleGroup` chạy sau mọi lệnh và chấp nhận hệ quả này. (3) FR-30 lấy ảnh sau xử lý từ Minh chứng của Đơn vị chủ trì, nhưng không nêu trường hợp Nhiệm vụ chủ trì không Approved (bị thu hồi, bị từ chối, hoặc Nhóm chưa có chủ trì). Story lấy ảnh từ Minh chứng được duyệt gần nhất của Nhóm trong trường hợp đó.

### Story 8.7: Ghi Kiểm tra hiện trường cùng quyết định Nghiệm thu

Là Cán bộ phường,
tôi muốn ghi ghi chú và ảnh Kiểm tra hiện trường ngay khi duyệt hoặc trả lại, kể cả khi đang đứng tại hiện trường với điện thoại,
để quyết định Nghiệm thu có căn cứ từ thực địa.

**Acceptance Criteria:**

**Given** màn hình Nghiệm thu của một Nhiệm vụ ở Submitted thuộc Nhóm tôi phụ trách
**When** tôi nhập ghi chú Kiểm tra hiện trường, thêm ảnh, rồi bấm duyệt
**Then** request `POST /api/v1/officer/tasks/:id/approve` mang ghi chú và danh sách `uploadId` của ảnh Kiểm tra hiện trường
**And** trong cùng giao dịch với lệnh `approveTask`, `modules/acceptance` lưu ghi chú và gắn ảnh Kiểm tra hiện trường vào quyết định Nghiệm thu của lần nộp đó
**And** không có route riêng để ghi Kiểm tra hiện trường tách khỏi quyết định

**Given** màn hình Nghiệm thu của một Nhiệm vụ ở Submitted
**When** tôi nhập kết quả Kiểm tra hiện trường rồi bấm trả lại kèm lý do
**Then** kết quả Kiểm tra hiện trường được lưu cùng quyết định trả lại, theo cùng cách với `POST /api/v1/officer/tasks/:id/return`

**Given** tôi không nhập ghi chú và không thêm ảnh Kiểm tra hiện trường
**When** tôi duyệt hoặc trả lại
**Then** lệnh vẫn thành công, vì Kiểm tra hiện trường không bắt buộc
**And** quyết định được lưu với phần Kiểm tra hiện trường trống

**Given** tôi mở màn hình Nghiệm thu trên trình duyệt điện thoại
**When** tôi bấm thêm ảnh Kiểm tra hiện trường
**Then** trình duyệt mở camera qua `<input type="file" accept="image/*" capture>`
**And** ảnh được nén về tối đa 2 MB rồi tải lên `POST /api/v1/uploads` với nguồn `WEB_CAPTURE`; thời điểm của ảnh là lúc tải lên; vị trí lấy từ Geolocation của trình duyệt khi người dùng cho phép (NFR-7)
**And** các nút duyệt, trả lại và ô lý do dùng được trên màn hình điện thoại mà không cần cuộn ngang

**Given** request duyệt hoặc trả lại bị từ chối vì sai trạng thái (409, mã `INVALID_STATE`) hoặc thiếu lý do trả lại (400)
**When** giao dịch bị hủy
**Then** không có ghi chú hay ảnh Kiểm tra hiện trường nào được lưu
**And** `uploadId` không do chính tôi tải lên bị từ chối; `uploadId` đã bị dọn trả mã `UPLOAD_EXPIRED`

**Given** một quyết định Nghiệm thu đã lưu kèm Kiểm tra hiện trường
**When** tôi mở lại màn hình Nghiệm thu qua `GET /api/v1/officer/tasks/:id/acceptance`
**Then** tôi thấy ghi chú và ảnh Kiểm tra hiện trường của từng lần quyết định, chỉ xem, không sửa được
**And** Cán bộ phường khác gọi GET này nhận 404; response của tiền tố `/assignee` không chứa kết quả Kiểm tra hiện trường

**Yêu cầu:** FR-30; AD-2, AD-14, AD-25; NFR-7 (dùng được trên trình duyệt điện thoại, `capture`), NFR-10 (nén 2 MB); quyết định 19. Tầng: Lõi. Thêm vào `evidence` cột ghi chú Kiểm tra hiện trường, và bảng nối `evidence_check_image` (dòng `evidence`, ảnh, thứ tự) để gắn ảnh Kiểm tra hiện trường; ảnh dùng bảng `image` từ Story 0.10. Cần: Story 8.4, Story 8.5.
**Cần chốt:** (1) FR-30 không nêu ảnh Kiểm tra hiện trường có bắt buộc kèm vị trí không (khác FR-52 và FR-55 ghi rõ "có thời điểm và vị trí"). Story lưu vị trí khi trình duyệt cho, không chặn khi thiếu. (2) FR-42 không liệt kê kết quả Kiểm tra hiện trường trong chi tiết Nhiệm vụ của Cán bộ phòng ban, chỉ có lý do trả lại. Story không trả kết quả Kiểm tra hiện trường cho app mobile.

### Story 8.8: Ghi Người đi cùng khi nộp Minh chứng

Là Người nhận,
tôi muốn ghi đồng nghiệp đã ra hiện trường cùng tôi khi nộp Minh chứng,
để Cán bộ phường biết ai đã có mặt, và người đó được báo nếu Nhiệm vụ chuyển On Hold.

**Acceptance Criteria:**

**Given** form nộp Minh chứng của Story 8.1
**When** tôi mở mục "Người đi cùng"
**Then** danh sách chỉ gồm Cán bộ phòng ban cùng Đơn vị với Nhiệm vụ, không bị khóa, trừ chính tôi
**And** mục này không bắt buộc; chọn được nhiều người

**Given** tôi chọn n người (n ≥ 0) rồi nộp
**When** app gọi `POST /api/v1/assignee/tasks/:id/evidence` kèm `companionIds`
**Then** trong cùng giao dịch của Story 8.1, `modules/acceptance` ghi mỗi người một dòng `evidence_companion` gắn với dòng `evidence` mới
**And** bảng `evidence_companion` được tạo bằng Flyway trong story này; nơi ghi duy nhất là `modules/acceptance`; khóa duy nhất trên cặp (Minh chứng, người)
**And** sự kiện lịch sử của lần nộp ghi id các Người đi cùng; Người đi cùng không nhận thông báo nào

**Given** `companionIds` có người khác Đơn vị, không phải Cán bộ phòng ban, đang bị khóa, bị trùng, hoặc là chính tôi
**When** backend kiểm
**Then** trả 400 kèm `fields` và không ghi gì

**Given** Nhiệm vụ bị trả lại, rồi được nộp lại với danh sách khác
**Then** lần nộp mới có danh sách riêng; danh sách của lần trước vẫn giữ trong lịch sử

**Given** Nhiệm vụ đã có Minh chứng
**When** Cán bộ phường mở chi tiết Nhiệm vụ trên web (Story 5.3) hoặc màn Nghiệm thu (Story 8.3), hoặc Người nhận mở chi tiết trên app (Story 7.2)
**Then** thấy Người đi cùng của lần nộp gần nhất; không có ai thì không hiện mục này

**Given** tôi chỉ là Người đi cùng của một Nhiệm vụ
**When** gọi `GET /api/v1/assignee/tasks` hoặc `GET /api/v1/assignee/tasks/:id`
**Then** Nhiệm vụ không có trong danh sách; gọi chi tiết thì nhận 404

**Given** app gửi lại cùng `Idempotency-Key`
**Then** không có dòng `evidence_companion` thứ hai

**Yêu cầu:** FR-24; FR-29, FR-35, FR-42; NFR-4; AD-19, AD-25. Tầng: Cắt-4 (khi cắt thì form nộp không có mục Người đi cùng). Cần: Story 8.1, 8.3, 5.3, 7.2. Không gồm: thông báo On Hold cho Người đi cùng (Story 12.9).

## Epic 9: Theo dõi và thông báo

Người dân xem tiến độ phản ánh của mình, đọc thông báo trong Mini App và đánh giá kết quả. Cán bộ phòng ban và Cán bộ phường nhận thông báo theo sự kiện. Lãnh đạo xem mọi Nhóm và Nhiệm vụ của phường, chỉ xem, và biết Người nhận đã đọc, đã xử lý, đã trả lời công dân hay chưa, và đã báo Công ty môi trường lúc nào. Mọi thay đổi đều có lịch sử.

Epic này làm theo hai nửa. Story 9.1 đến 9.3 là phần Người dân, chỉ cần Epic 0 và Epic 2, làm ở đợt 3. Story 9.4 trở đi cần các epic nghiệp vụ, ghi ở dòng "Yêu cầu" của từng story; Story 9.4 làm ở đợt 5. Việc chèn dòng thông báo và ghi sự kiện lịch sử nằm trong story của từng lệnh ở epic khác. Epic này giữ danh mục loại thông báo, câu chữ, các màn hình, tác vụ đẩy, màn hình lịch sử và màn hình của Lãnh đạo.

### Story 9.1: Cơ chế câu chữ thông báo theo từng tiền tố

Là chủ một epic nghiệp vụ,
tôi muốn một cơ chế dựng câu chữ tiếng Việt lúc đọc, dùng chung cho mọi loại thông báo,
để lệnh của tôi chỉ chèn loại và id, còn người nhận đọc được câu rõ ràng ở đúng client.

**Acceptance Criteria:**

**Given** enum loại thông báo trong `core/notification` (có từ Story 0.11)
**When** chủ epic thêm một giá trị enum cho lệnh của mình
**Then** giá trị đó đi kèm một kiểu tham số Java riêng; mục câu chữ của loại đó do Story 9.3, 9.6 hoặc 9.8 thêm, không phải story của lệnh
**And** không có loại nào dành cho `ADMIN` hay `WARD_LEADER`

**Given** một loại thông báo
**When** một lệnh chèn dòng qua `core/notification`
**Then** tham số của loại đó là một kiểu Java riêng, chỉ gồm id, mã, giá trị trạng thái và số đếm
**And** lý do từ chối, lý do trả lại, lý do thu hồi, ghi chú, tên người, địa chỉ và khóa file không nằm trong dòng

**Given** bộ dựng câu chữ của ba tiền tố `/resident`, `/assignee`, `/officer`
**When** một client đọc một dòng thông báo
**Then** tiêu đề và nội dung tiếng Việt được dựng lúc đọc, từ loại, tham số và dữ liệu hiện tại của đối tượng do module sở hữu cung cấp, qua phạm vi dòng của tiền tố đó
**And** bộ dựng chạy được với dữ liệu mẫu trong test, không cần endpoint danh sách hay dữ liệu Nhiệm vụ

**Given** một dòng thông báo trỏ tới đối tượng đang ẩn hoặc đã ra ngoài phạm vi của người đọc
**When** bộ dựng câu chữ chạy
**Then** nội dung là câu chung của loại đó, không có trường đang ẩn và không có URL ảnh
**And** bộ dựng không báo lỗi

**Given** bảng test của cơ chế
**When** một loại đã có mục câu chữ nhưng mục đó thiếu tiêu đề hoặc nội dung, hoặc một loại gửi cho Cán bộ phòng ban đã có mục nhưng thiếu tiêu đề đẩy cố định
**Then** test thất bại
**And** pull request thêm giá trị enum mà app mobile nhận được thì tăng phiên bản app tối thiểu trong cùng pull request

**Yêu cầu:** FR-32, FR-33, FR-34 (phần cơ chế dựng câu chữ); NFR-8; AD-1, AD-2, AD-10. Cần: Story 0.11. Làm đầu đợt 3. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9: câu chữ của `/resident` ở Story 9.3, của `/assignee` ở Story 9.6, của `/officer` ở Story 9.8, kiểm đủ danh mục ở Story 9.13. Loại chưa có mục câu chữ không làm test của story này thất bại; việc kiểm mọi loại đều có mục chỉ nằm ở Story 9.13. Màn hình chi tiết phản ánh hiển thị nội dung Closed và nhãn nguy hại thuộc Epic 12.
**Cần chốt:** FR-14 cho tách Phản ánh khỏi Nhóm đã Received hoặc In Progress về Submitted, nhưng FR-32 không nêu Người gửi được báo gì. Story đang hiểu: danh mục không có loại cho việc này, và `REPORT_STATUS_CHANGED` không nhận `SUBMITTED`.

### Story 9.2: Xem danh sách và chi tiết phản ánh của mình

Là Người dân,
tôi muốn xem danh sách phản ánh mình đã gửi và tiến độ của từng phản ánh trong Mini App,
để tôi biết phường đã làm tới đâu mà không phải hỏi lại.

**Acceptance Criteria:**

**Given** một Người dân đã gửi ba Phản ánh
**When** mở màn hình "Phản ánh của tôi" trên Mini App (`GET /resident/reports`)
**Then** danh sách có đúng ba Phản ánh đó, mới nhất đứng trước, mỗi dòng có Loại phản ánh, trạng thái hiện tại và thời điểm gửi
**And** danh sách trả `PageResult`
**And** Phản ánh vừa gửi hiện ở Submitted

**Given** một Phản ánh của chính mình
**When** mở chi tiết (`GET /resident/reports/:id`)
**Then** thấy trạng thái hiện tại (là trạng thái của Nhóm chứa Phản ánh), các mốc thời gian đổi trạng thái theo thứ tự, mô tả, ảnh mình đã gửi và vị trí
**And** các mốc thời gian đọc từ `history_event` của Phản ánh đó và không kèm tên người thao tác

**Given** Phản ánh của tôi đã được gộp vào một Nhóm có Phản ánh của Người gửi khác
**When** xem danh sách và chi tiết
**Then** tôi chỉ thấy Phản ánh của mình, với trạng thái của Nhóm
**And** response không có ảnh, mô tả hay danh tính của Người gửi khác

**Given** Nhóm của Phản ánh đã có Nhiệm vụ
**When** xem chi tiết
**Then** DTO của `/resident` không có trường nào về tên Cán bộ phòng ban, Đơn vị xử lý hay nội dung Nhiệm vụ
**And** có một test kiểm schema đầu ra của `/resident` cho điều này

**Given** id của một Phản ánh do người khác gửi, hoặc id không tồn tại
**When** gọi `GET /resident/reports/:id`
**Then** backend trả 404

**Given** Loại phản ánh của một Phản ánh cũ đã bị Admin ẩn
**When** xem danh sách và chi tiết
**Then** Phản ánh vẫn hiển thị đúng tên loại

**Given** Người dân chưa gửi Phản ánh nào
**When** mở màn hình "Phản ánh của tôi"
**Then** Mini App hiện trạng thái trống kèm lối tới màn hình gửi phản ánh

**Yêu cầu:** FR-31; NFR-4, NFR-7; AD-2 (quy tắc 5, 6), AD-9. Cần: Epic 2. Lý do từ chối, ảnh sau xử lý và tiêu chí "Phản ánh đang ẩn" nằm ở Story 9.4, vì cần lệnh `rejectReport` của Epic 4. Hiển thị Closed và nhãn nguy hại thuộc Epic 12.

### Story 9.3: Xem danh sách thông báo trong Mini App

Là Người dân,
tôi muốn xem lại mọi thông báo đã nhận trong Mini App, thấy số chưa đọc và mở được phản ánh liên quan,
để tôi không bỏ lỡ thay đổi nào của phản ánh mình gửi.

**Acceptance Criteria:**

**Given** một Người dân có các dòng thông báo trong bảng `notification`
**When** mở màn hình "Thông báo" trên Mini App (`GET /resident/notifications`)
**Then** danh sách hiện mọi thông báo của mình, mới nhất đứng trước, mỗi mục có tiêu đề, nội dung dựng theo Story 9.1, thời điểm và dấu đã đọc hay chưa
**And** danh sách trả `PageResult`

**Given** Người dân có thông báo chưa đọc
**When** Mini App mở hoặc trở lại màn hình chính
**Then** Mini App gọi `GET /resident/notifications/unread-count` và hiện số chưa đọc ở biểu tượng thông báo

**Given** một thông báo chưa đọc
**When** bấm vào mục đó
**Then** Mini App gọi `POST /resident/notifications/:id/read`, `readAt` được ghi một lần, số chưa đọc giảm một
**And** Mini App mở chi tiết Phản ánh liên quan (Story 9.2)
**And** gọi lại lệnh đánh dấu trên thông báo đã đọc không đổi `readAt` và không báo lỗi

**Given** id của một thông báo gửi cho người khác
**When** gọi `POST /resident/notifications/:id/read`
**Then** backend trả 404
**And** `GET /resident/notifications` không bao giờ trả thông báo của người khác

**Given** các loại thông báo gửi cho Người gửi: `REPORT_STATUS_CHANGED` (tham số `status` nhận `RECEIVED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`, `CLOSED`), `SUPPLEMENT_REQUESTED`, `HAZARD_ADVISORY`, `HAZARD_ADVISORY_RETRACTED`
**When** `GET /resident/notifications` dựng câu chữ
**Then** `REJECTED` kèm lý do từ chối đọc từ Phản ánh; `COMPLETED` kèm ít nhất một URL ảnh sau xử lý có chữ ký; `CLOSED` ghi "Ngoài thẩm quyền của phường", ghi chú của cán bộ nếu có, và tổng đài 1022 của thành phố
**And** `HAZARD_ADVISORY` ghi "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng", lời khuyên không tự tiếp xúc hay thu dọn, kèm số 115 và 114
**And** câu chữ của `/resident` không có tên Cán bộ phòng ban, tên Đơn vị xử lý hay nội dung Nhiệm vụ
**And** mục thuộc loại mà epic sở hữu lệnh chưa xong thì kiểm khi epic đó xong

**Yêu cầu:** FR-44, FR-32 (kênh của Người gửi ở v1; câu chữ của `/resident`); NFR-6; AD-2, AD-10. Cần: Story 9.1, Story 9.2. Thêm cột `readAt` vào `notification` nếu Story 0.11 chưa có; hàm đánh dấu đã đọc nằm trong `core/notification`. Người gửi không nhận đẩy FCM ở v1; bộ lọc người nhận của tác vụ đẩy thuộc Story 0.11 và Story 9.7.

### Story 9.4: Xem lý do từ chối và ảnh sau xử lý

Là Người dân,
tôi muốn thấy lý do khi phản ánh bị từ chối và ảnh hiện trường sau khi phản ánh được xử lý xong,
để tôi biết kết quả cuối cùng của phản ánh mình gửi.

**Acceptance Criteria:**

**Given** một Phản ánh của tôi đã bị Admin từ chối
**When** xem danh sách và chi tiết trên Mini App
**Then** Phản ánh ở Rejected, kèm lý do từ chối và thời điểm từ chối
**And** Loại phản ánh và Khu vực vẫn hiện

**Given** một Phản ánh đang ẩn (Rejected, có `hiddenAt`)
**When** gọi `GET /resident/reports` và `GET /resident/reports/:id`
**Then** mô tả, tọa độ chính xác, địa chỉ và vị trí nhập tay là null, và response không có URL ảnh nào của Phản ánh đó
**And** các trường này chỉ được đọc qua view của chủ bảng

**Given** một Phản ánh chưa bị từ chối có một ảnh đã bị Admin loại
**When** xem chi tiết
**Then** ảnh bị loại không có trong response

**Given** dữ liệu chi tiết của một Phản ánh Rejected đã bị xóa
**When** Người gửi xem chi tiết
**Then** lý do từ chối, Loại phản ánh, Khu vực và các thời điểm vẫn hiện

**Given** Nhóm của Phản ánh đã Completed
**When** xem chi tiết
**Then** thấy ít nhất một ảnh sau xử lý, lấy từ Minh chứng đã duyệt của Đơn vị chủ trì, qua URL có chữ ký
**And** không thấy tên Đơn vị xử lý, tên Người nhận hay ghi chú của Minh chứng

**Given** Nhóm ở In Progress có Minh chứng đã nộp nhưng chưa được duyệt
**When** xem chi tiết
**Then** không có ảnh sau xử lý

**Given** một Nhóm ba Phản ánh của ba Người gửi đã Completed
**When** từng Người gửi xem Phản ánh của mình
**Then** cả ba đều thấy ảnh sau xử lý
**And** không ai thấy ảnh hay mô tả của hai Phản ánh còn lại

**Given** thông báo `REPORT_STATUS_CHANGED` với `COMPLETED` hoặc `REJECTED` trong danh sách thông báo (Story 9.3)
**When** Người gửi mở danh sách
**Then** mục Completed kèm ảnh sau xử lý, mục Rejected kèm lý do từ chối

**Yêu cầu:** FR-31, FR-32; AD-2 (quy tắc 5, 6), AD-14, AD-15. Cần: Story 9.2, Story 9.3, Epic 4 (`rejectReport`, `decideFlaggedImage`), Epic 8 (Minh chứng đã duyệt). Làm ở đợt 5, sau Story 8.6; phần lý do từ chối chỉ cần Epic 4, làm sớm hơn được. Tiêu chí "đã bị xóa" kiểm đủ khi có Epic 11. Ảnh Kết thúc xử lý nguy hại thuộc Epic 12.
**Cần chốt:** FR-30 ghi ảnh sau xử lý lấy từ Minh chứng của Đơn vị chủ trì. PRD không nêu lấy ảnh nào khi Nhóm Completed mà Đơn vị chủ trì không có Minh chứng đã duyệt (ví dụ Nhiệm vụ chủ trì bị thu hồi, Nhiệm vụ phối hợp được duyệt). Story đang hiểu: khi đó không hiện ảnh.

### Story 9.5: Ghi lần đầu Người gửi mở phản ánh đã có kết quả

Là thành viên nhóm đo tiêu chí thành công,
tôi muốn hệ thống ghi lần đầu Người gửi mở phản ánh sau khi phản ánh có kết quả,
để tính được tỷ lệ Người gửi biết kết quả (SM-4).

**Acceptance Criteria:**

**Given** một Phản ánh của tôi ở Completed và chưa có lượt xem nào được ghi
**When** Mini App mở chi tiết và gọi `POST /resident/reports/:id/views` kèm `viewId` do client sinh
**Then** bảng `view_log` có một dòng: loại lượt xem của Người gửi, id Phản ánh, `viewId` và thời điểm
**And** nếu lời gọi này lỗi, màn hình chi tiết vẫn hiện bình thường

**Given** lượt xem trên đã được ghi
**When** Mini App gửi lại cùng `viewId`, hoặc mở lại Phản ánh với `viewId` mới
**Then** `view_log` vẫn chỉ có một dòng loại này cho Phản ánh đó
**And** backend trả thành công

**Given** một Phản ánh ở Submitted, Received, In Progress hoặc Rejected
**When** gọi `POST /resident/reports/:id/views`
**Then** backend trả 409 với mã `INVALID_STATE` và không ghi dòng nào
**And** Mini App không gọi route này ở các trạng thái đó

**Given** một Phản ánh ở Closed
**When** Người gửi mở chi tiết lần đầu
**Then** lượt xem được ghi như với Completed

**Given** id của một Phản ánh do người khác gửi
**When** gọi `POST /resident/reports/:id/views`
**Then** backend trả 404

**Given** `GET /resident/reports/:id`
**When** Người gửi mở chi tiết
**Then** GET không ghi `view_log`; việc ghi chỉ xảy ra ở POST

**Yêu cầu:** phần "lần đầu Người gửi mở phản ánh" của FR-38 (SM-4), giao cho Epic 9 theo FR Coverage Map; FR-31; AD-3 (quy tắc 2, 3), AD-9, AD-25 (dùng `assertGroupState`). Cần: Story 9.2, Epic 8 (Completed); Epic 12 cho trường hợp Closed. Bảng `view_log` do `modules/insights` ghi, nên route này nằm trong `modules/insights`. Mở rộng `view_log` của Story 4.2: thêm cột loại lượt xem (Admin hoặc Người gửi), cho phép cột tài khoản Admin trống.

### Story 9.6: Xem danh sách thông báo trên app mobile

Là Cán bộ phòng ban,
tôi muốn xem lại mọi thông báo về Nhiệm vụ trong app mobile, thấy số chưa đọc và mở được Nhiệm vụ liên quan,
để tôi không sót việc khi thông báo đẩy không tới.

**Acceptance Criteria:**

**Given** một Cán bộ phòng ban là Người nhận của hai Nhiệm vụ
**When** mở màn hình "Thông báo" trên app mobile (`GET /assignee/notifications`)
**Then** danh sách hiện thông báo của cả hai Nhiệm vụ, mới nhất đứng trước, mỗi mục có tiêu đề, nội dung dựng theo Story 9.1, thời điểm và dấu đã đọc hay chưa
**And** danh sách trả `PageResult`

**Given** các thông báo `TASK_RETURNED`, `TASK_CANCELLED` và `TASK_DECLINE_REVIEWED`
**When** xem danh sách
**Then** mục bị trả lại và mục bị thu hồi kèm lý do đọc từ Nhiệm vụ; mục kết quả xét nêu lý do từ chối được chấp nhận hay không
**And** `TASK_ON_HOLD` ghi dừng xử lý, không tiếp xúc chất thải, rời hiện trường; nếu Nhiệm vụ thuộc Lĩnh vực thí điểm, thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại" (câu này thuộc Lõi, không cần số điện thoại; Story 9.15 thêm số)
**And** các loại còn lại cho Cán bộ phòng ban (`TASK_ASSIGNED`, `TASK_DUE_SOON`, `TASK_DEADLINE_CHANGED`, `TASK_UNREAD_REMINDER`, `TASK_RESUMED`) có tiêu đề và nội dung ở tiền tố `/assignee`

**Given** có thông báo chưa đọc
**When** app mở hoặc trở lại tiền cảnh
**Then** app gọi `GET /assignee/notifications/unread-count` và hiện số chưa đọc

**Given** một thông báo chưa đọc về một Nhiệm vụ chưa có Mốc đã đọc
**When** đánh dấu đã đọc bằng `POST /assignee/notifications/:id/read`
**Then** `readAt` của thông báo được ghi
**And** Mốc đã đọc của Nhiệm vụ vẫn trống

**Given** một mục trong danh sách
**When** bấm vào mục đó
**Then** app mở thẳng màn hình chi tiết Nhiệm vụ liên quan và đánh dấu thông báo đã đọc

**Given** id của một thông báo gửi cho người khác
**When** gọi `POST /assignee/notifications/:id/read`
**Then** backend trả 404

**Given** backend trả một loại thông báo mà bản app đang cài chưa biết
**When** app hiển thị danh sách
**Then** mục đó hiện với câu chữ do server dựng, loại được coi là `UNKNOWN`, app không lỗi

**Yêu cầu:** FR-44, FR-33 (câu chữ của `/assignee`); NFR-6; AD-1, AD-2, AD-10, AD-20. Cần: Story 9.1, Epic 6 (Nhiệm vụ), Epic 7 (màn hình chi tiết Nhiệm vụ).

### Story 9.7: Nhận thông báo đẩy và mở thẳng tới Nhiệm vụ

Là Cán bộ phòng ban,
tôi muốn nhận thông báo đẩy trên điện thoại và bấm vào là tới đúng Nhiệm vụ,
để tôi biết việc mới và việc gấp ngay khi đang ở hiện trường.

**Acceptance Criteria:**

**Given** một dòng thông báo mới có người nhận là `TASK_ASSIGNEE` và người đó có `device_token`
**When** tác vụ đẩy thông báo chạy
**Then** thiết bị nhận một thông báo FCM có payload chỉ gồm id thông báo, loại, id Nhiệm vụ và tiêu đề cố định theo loại
**And** payload không có mô tả, địa chỉ, lý do hay tên người

**Given** một dòng thông báo có người nhận là `RESIDENT` hoặc `WARD_OFFICER`
**When** tác vụ đẩy chạy
**Then** tác vụ không gọi FCM cho dòng đó

**Given** một dòng thông báo loại `TASK_ON_HOLD`
**When** tác vụ đẩy gửi
**Then** thông báo dùng mức ưu tiên cao của FCM và tiêu đề an toàn cố định "Dừng xử lý, không tiếp xúc chất thải, rời hiện trường"
**And** các loại khác dùng mức ưu tiên thường

**Given** một thông báo đẩy đã tới máy
**When** Cán bộ phòng ban bấm vào thông báo lúc app đang mở, đang chạy nền, hoặc đã tắt
**Then** app mở thẳng màn hình chi tiết Nhiệm vụ liên quan
**And** nếu chưa có phiên thì app đưa tới đăng nhập rồi mở Nhiệm vụ đó

**Given** FCM lỗi hoặc không tới được máy
**When** tác vụ đẩy chạy
**Then** `pushedAt` vẫn trống và dòng được thử lại ở lượt sau
**And** thông báo vẫn có trong danh sách của Story 9.6
**And** nếu một thông báo tới máy hai lần, app bỏ bản trùng theo id thông báo

**Given** người nhận không có `device_token` nào
**When** tác vụ đẩy chạy
**Then** tác vụ không gọi FCM, và thông báo vẫn có trong danh sách trong app

**Given** một thông báo đẩy đã tới máy nhưng Người nhận chưa mở chi tiết Nhiệm vụ
**When** xem Mốc đã đọc của Nhiệm vụ
**Then** Mốc đã đọc vẫn trống

**Yêu cầu:** FR-33 (mở thẳng tới Nhiệm vụ, ưu tiên cao khi On Hold); NFR-6, NFR-8; AD-10 (quy tắc 4, 5), AD-13, AD-20. Cần: Story 9.6, Story 0.11, Story 0.14. Cơ chế ghi `pushedAt` thuộc Story 0.11; story này hoàn thiện payload, mở tới Nhiệm vụ và quy tắc chỉ đẩy cho `TASK_ASSIGNEE`. Loại `TASK_ON_HOLD` do lệnh của Epic 12 chèn; ở đây chỉ làm cấu hình đẩy cho loại đó.

### Story 9.8: Xem thông báo trên web và mục cần xử lý

Là Cán bộ phường,
tôi muốn thấy thông báo về các Nhóm mình phụ trách trên web, kèm số chưa đọc và một mục riêng cho việc đang chờ tôi xử lý,
để tôi biết việc nào cần làm ngay mà không phải dò từng Nhóm.

**Acceptance Criteria:**

**Given** một Cán bộ phường có thông báo
**When** mở vùng thông báo trên web (`GET /officer/notifications`)
**Then** danh sách hiện thông báo của mình, mới nhất đứng trước, với câu chữ dựng theo Story 9.1, trả `PageResult`
**And** biểu tượng thông báo hiện số chưa đọc từ `GET /officer/notifications/unread-count`, làm mới khi mở trang và theo chu kỳ (mặc định 60 giây, đặt trong setting)
**And** hệ thống không gửi email hay SMS

**Given** một thông báo chưa đọc
**When** bấm vào mục đó
**Then** web gọi `POST /officer/notifications/:id/read` và mở Nhóm phản ánh hoặc Nhiệm vụ liên quan

**Given** một thông báo `TASK_DECLINED` mà Nhiệm vụ còn ở Declined chưa xét
**When** Cán bộ phụ trách mở vùng thông báo, kể cả sau khi đã đánh dấu đã đọc
**Then** mục đó vẫn nằm trong phần "Cần xử lý"
**And** sau khi lý do từ chối được xét (chấp nhận hoặc không chấp nhận), mục đó rời phần "Cần xử lý"

**Given** một thông báo `TASK_OVERDUE` mà Nhiệm vụ còn là Nhiệm vụ quá hạn
**When** Cán bộ phụ trách mở vùng thông báo, kể cả sau khi đã đánh dấu đã đọc
**Then** mục đó vẫn nằm trong phần "Cần xử lý"
**And** mục đó rời phần "Cần xử lý" khi Nhiệm vụ không còn quá hạn: Hạn chót được đổi về tương lai, Minh chứng được nộp, Nhiệm vụ bị thu hồi hoặc sang On Hold

**Given** id của một thông báo gửi cho người khác
**When** gọi `POST /officer/notifications/:id/read`
**Then** backend trả 404

**Given** một thông báo `EXTERNAL_TASK_OVERDUE` mà Nhiệm vụ phối hợp ngoài hệ thống còn chưa có kết quả
**When** Cán bộ phụ trách mở vùng thông báo, kể cả sau khi đã đánh dấu đã đọc
**Then** mục đó vẫn nằm trong phần "Cần xử lý"
**And** mục đó rời phần "Cần xử lý" khi Cán bộ phường ghi kết quả hoặc Nhiệm vụ bị thu hồi

**Given** một Nhóm đã được Admin chuyển lại cho Cán bộ phường khác
**When** Cán bộ phụ trách cũ mở vùng thông báo
**Then** thông báo cũ về Nhóm đó chỉ hiện câu chung, không kèm chi tiết của Nhóm
**And** không mục nào của Nhóm đó còn trong phần "Cần xử lý" của người cũ
**And** Cán bộ phụ trách mới thấy trong phần "Cần xử lý" mọi việc đang chờ của Nhóm đó, dù thông báo gốc đã gửi cho người cũ
**And** phần "Cần xử lý" là truy vấn theo `ownerOfficer` hiện tại (AD-10 quy tắc 7)

**Given** một tài khoản `WARD_LEADER`
**When** gọi `GET /officer/notifications` hoặc `GET /officer/notifications/unread-count`
**Then** backend trả 403
**And** web không hiện biểu tượng thông báo cho Lãnh đạo

**Given** một tài khoản `ADMIN`
**When** mở web
**Then** web không hiện biểu tượng thông báo
**And** test liệt kê route xác nhận không có route thông báo nào dưới `/admin`

**Yêu cầu:** FR-34 (câu chữ của `/officer`); NFR-6; AD-2 (quy tắc 2), AD-3 (quy tắc 4), AD-10 (quy tắc 7). Cần: Story 9.1, Epic 4 (chuyển Nhóm), Epic 6, Epic 7 (từ chối Nhiệm vụ); Epic 11 cho `TASK_OVERDUE`; Epic 12 cho `EXTERNAL_TASK_OVERDUE`; Story sửa setting của Epic 1 (chu kỳ làm mới). Số Nhóm ở Submitted trong Hàng chờ ở menu Admin thuộc Story 4.1 (quyết định 53). Cảnh báo đỏ thuộc Epic 12.
**Cần chốt:** FR-34 ghi thông báo Nhiệm vụ bị từ chối và Nhiệm vụ quá hạn "hiển thị cho đến khi được xử lý" nhưng không định nghĩa "được xử lý". Story đang hiểu theo AD-10: mục còn hiện chừng nào Nhiệm vụ còn ở Declined chưa xét, hoặc còn là Nhiệm vụ quá hạn.

### Story 9.9: Xem lịch sử của Nhóm phản ánh

Là Admin, Cán bộ phụ trách hoặc Lãnh đạo,
tôi muốn xem lịch sử đầy đủ của một Nhóm phản ánh, kèm người thao tác và thời điểm,
để tôi lần lại được ai đã làm gì và khi nào.

**Acceptance Criteria:**

**Given** một Nhóm phản ánh đã qua nhiều thay đổi
**When** Cán bộ phụ trách mở mục "Lịch sử" ở chi tiết Nhóm trên web (`GET /officer/groups/:id/history`)
**Then** danh sách hiện từng sự kiện theo thứ tự thời gian: loại thay đổi bằng tiếng Việt, người thao tác (tên và vai trò, "Hệ thống" hoặc "AI"), thời điểm, giá trị trước và sau khi có
**And** danh sách trả `PageResult`

**Given** một Admin hoặc một Lãnh đạo
**When** Admin gọi `GET /admin/groups/:id/history`, Lãnh đạo gọi `GET /officer/groups/:id/history`, với một Nhóm bất kỳ của phường
**Then** cả hai thấy cùng danh sách sự kiện như Cán bộ phụ trách của Nhóm đó

**Given** các loại thay đổi nêu ở FR-35
**When** chạy bảng test của màn hình lịch sử
**Then** mỗi loại sau có nhãn tiếng Việt: trạng thái phản ánh, trạng thái nhiệm vụ, Mức cuối, Hạn chót, quyền phụ trách, Đề xuất gom và quyết định của Admin, tách nhóm, gộp nhóm, Gợi ý phân luồng và quyết định của Cán bộ phường, đóng Nhóm ngoài thẩm quyền, trạng thái Cờ nguy hại kèm nguồn, Kết thúc xử lý nguy hại, Mốc đã đọc, nộp Minh chứng, Mốc đã trả lời công dân, mở lại dữ liệu đang ẩn
**And** test thất bại khi có loại sự kiện phạm vi `CASE` chưa có nhãn

**Given** một Nhóm hình thành từ việc gộp hai Nhóm
**When** xem lịch sử của Nhóm đích
**Then** lịch sử gồm cả sự kiện trước lúc gộp của các Phản ánh đã gộp vào

**Given** một `WARD_OFFICER` không phải Cán bộ phụ trách của Nhóm
**When** gọi `GET /officer/groups/:id/history`
**Then** backend trả 404
**And** không có route lịch sử nào dưới `/resident` và `/assignee`

**Given** một Nhóm có Phản ánh đang ẩn
**When** xem lịch sử
**Then** response không có mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay, số điện thoại hay tên Người gửi

**Given** màn hình lịch sử và API
**When** tìm cách sửa hoặc xóa một sự kiện
**Then** giao diện không có nút sửa hay xóa, kể cả với Admin
**And** test liệt kê route xác nhận không có route PUT, PATCH hay DELETE nào cho lịch sử

**Given** một Nhóm đã Completed
**When** chỉ dùng các sự kiện lịch sử của Nhóm
**Then** tính được thời gian từ lúc gửi đến Completed và từ lúc Received đến Completed
**And** có một test kiểm điều này

**Yêu cầu:** FR-35; NFR-4; AD-2, AD-9. Cần: Epic 4 (chi tiết Nhóm của Admin), Epic 5 (chi tiết Nhóm của Cán bộ phường). Sự kiện do lệnh của các epic khác ghi; nhãn của loại nào kiểm được khi epic ghi loại đó đã xong.

### Story 9.10: Xem ba mốc theo dõi Người nhận và lọc theo mốc

Là Cán bộ phường, Admin hoặc Lãnh đạo,
tôi muốn thấy mỗi Nhiệm vụ đã được đọc và đã xử lý lúc nào, và Nhóm đã trả lời công dân lúc nào,
để tôi biết việc đang chậm ở Người nhận nào.

**Acceptance Criteria:**

**Given** một Nhiệm vụ của Đơn vị xử lý ở chế độ trong hệ thống
**When** xem danh sách Nhiệm vụ và chi tiết Nhóm trên web
**Then** dòng Nhiệm vụ hiện Mốc đã đọc kèm thời điểm, lấy từ `task.readAt`
**And** Nhiệm vụ chưa có mốc hiện "chưa đọc"

**Given** một Nhiệm vụ đã nộp Minh chứng
**When** Nhiệm vụ ở Submitted hoặc Approved
**Then** dòng Nhiệm vụ hiện Mốc đã xử lý là thời điểm của lần nộp Minh chứng gần nhất
**And** khi Nhiệm vụ ở trạng thái khác, kể cả Returned, On Hold và Cancelled, dòng hiện "chưa xử lý"
**And** mốc này được tính lúc đọc, không lưu thành cột

**Given** một Nhiệm vụ nộp Minh chứng, bị trả lại, rồi nộp lại
**When** xem dòng Nhiệm vụ sau mỗi bước
**Then** lần lượt thấy thời điểm nộp lần đầu, "chưa xử lý", rồi thời điểm nộp lần hai

**Given** một Nhóm đã Completed hoặc Closed
**When** xem chi tiết Nhóm
**Then** Mốc đã trả lời công dân hiện kèm thời điểm, lấy từ `group.citizenAnsweredAt`, ở chi tiết Nhóm và trên dòng Nhiệm vụ của Đơn vị chủ trì nếu Nhóm có Nhiệm vụ đó
**And** Nhóm chưa Completed hay Closed không có mốc này

**Given** danh sách Nhiệm vụ trên web
**When** lọc theo "chưa đọc", "chưa xử lý", Đơn vị xử lý, Người nhận, riêng lẻ hoặc kết hợp
**Then** danh sách chỉ còn Nhiệm vụ khớp mọi điều kiện đã chọn

**Given** một `ADMIN`
**When** gọi `GET /admin/tasks`
**Then** danh sách chỉ-xem có mọi Nhiệm vụ của phường, cùng cột mốc và bộ lọc như `GET /officer/tasks`
**And** `WARD_OFFICER` hoặc `WARD_LEADER` gọi `GET /admin/tasks` nhận 403

**Given** DTO của `/assignee`
**When** một Cán bộ phòng ban xem Nhiệm vụ của mình và danh sách Đơn vị khác cùng Nhóm
**Then** response không có Mốc đã đọc hay Mốc đã xử lý của Nhiệm vụ thuộc người khác

**Given** một Nhiệm vụ phối hợp ngoài hệ thống
**When** xem dòng Nhiệm vụ
**Then** dòng không có Mốc đã đọc và Mốc đã xử lý; thời điểm "đã báo" và "đã ghi kết quả" hiện ở cùng vị trí

**Given** màn hình và API của các mốc
**When** tìm cách sửa một mốc
**Then** không có nút và không có route nào sửa được mốc

**Yêu cầu:** FR-62; FR-22 (cột mốc và hai bộ lọc "chưa đọc", "chưa xử lý" trong danh sách Nhiệm vụ của Cán bộ phường); NFR-4; AD-2 (quy tắc 8, 9), AD-20. Cần: Epic 5 (danh sách Nhiệm vụ và chi tiết Nhóm của FR-22; story này thêm cột mốc và hai bộ lọc vào đó), Epic 6, Epic 7 (`markTaskRead` ghi Mốc đã đọc), Epic 8 (Minh chứng; `settleGroup` ghi Mốc đã trả lời công dân); Epic 12 cho Nhiệm vụ phối hợp ngoài hệ thống. Nhãn "quá hạn đọc" thuộc Epic 11. Phạm vi của Cán bộ phường trên `GET /officer/tasks` ở Story 5.3; phạm vi của Lãnh đạo ở Story 9.11.
**Cần chốt:** PRD không nêu bộ lọc "chưa đọc" và "chưa xử lý" có gồm Nhiệm vụ đã đóng và Nhiệm vụ phối hợp ngoài hệ thống hay không. Story đang hiểu: lọc đúng theo định nghĩa mốc, nên gồm cả Nhiệm vụ đã đóng; không gồm Nhiệm vụ phối hợp ngoài hệ thống vì chúng không có hai mốc này.

### Story 9.11: Lãnh đạo xem Hàng chờ, Nhóm phản ánh và Nhiệm vụ toàn phường

Là Lãnh đạo,
tôi muốn xem mọi Nhóm phản ánh và mọi Nhiệm vụ của phường trên web ở chế độ chỉ xem,
để tôi nắm việc đang chậm trước buổi giao ban mà không thể vô tình sửa dữ liệu.

**Acceptance Criteria:**

**Given** một tài khoản `WARD_LEADER` đã đăng nhập web
**When** mở web
**Then** menu có Hàng chờ, Nhóm phản ánh và Nhiệm vụ
**And** menu không có quản trị tài khoản, danh mục, Đơn vị xử lý, bảng quy tắc hay cấu hình

**Given** Hàng chờ đang có Nhóm
**When** Lãnh đạo mở Hàng chờ (`GET /officer/queue`)
**Then** thấy cùng nội dung, cùng thứ tự sắp và cùng bộ lọc như Hàng chờ của Admin (FR-13)
**And** route trả DTO của tiền tố `/officer`, truy vấn đọc lấy từ `modules/intake`

**Given** route `GET /officer/queue`
**When** một `WARD_OFFICER` hoặc một `ADMIN` gọi
**Then** backend trả 403

**Given** các Nhóm ở mọi trạng thái, thuộc nhiều Cán bộ phụ trách, nhiều Lĩnh vực và nhiều Đơn vị xử lý
**When** Lãnh đạo gọi các route danh sách Nhóm, chi tiết Nhóm, chi tiết Phản ánh, danh sách Nhiệm vụ (Story 5.1, 5.3) và lịch sử (Story 9.9)
**Then** story này thêm phạm vi `WARD_LEADER` vào cùng các route đó, và một test xác nhận Lãnh đạo thấy tất cả, không giới hạn theo Cán bộ phụ trách, Lĩnh vực hay Đơn vị xử lý
**And** thấy các mốc theo dõi của Story 9.10

**Given** một test liệt kê mọi route không phải GET hay HEAD dưới `/officer` và mọi route dưới `/admin`
**When** gọi từng route bằng tài khoản `WARD_LEADER`
**Then** mọi route trả 403, gồm tiếp nhận, từ chối, gom, tách, đặt Mức cuối, giao, thu hồi, Nghiệm thu, đóng Nhóm, xác nhận hay gỡ Cờ nguy hại, sửa danh mục và cấu hình
**And** Lãnh đạo vẫn đổi được mật khẩu và hồ sơ của chính mình qua `/auth` và `/me`

**Given** Lãnh đạo mở Hàng chờ, chi tiết Nhóm, chi tiết Phản ánh và chi tiết Nhiệm vụ
**When** xem giao diện
**Then** không màn hình nào có nút thao tác làm đổi dữ liệu

**Given** bố cục web của Lãnh đạo
**When** mở bất kỳ trang nào
**Then** không có biểu tượng và danh sách thông báo
**And** không có vùng dải Cảnh báo đỏ, và web không gọi endpoint của dải đó

**Given** một Phản ánh Rejected đang ẩn và một ảnh bị loại
**When** Lãnh đạo mở chi tiết
**Then** mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay là null và không có URL ảnh đang ẩn; Loại phản ánh, Khu vực, lý do từ chối và các thời điểm vẫn hiện
**And** giao diện không có nút mở lại dữ liệu đang ẩn, và lệnh mở lại dữ liệu ẩn trả 403 cho Lãnh đạo

**Given** chức năng xuất CSV
**When** Lãnh đạo mở web hoặc gọi lệnh xuất
**Then** giao diện không có mục xuất CSV, và lệnh xuất trả 403

**Given** một phiên xem của Lãnh đạo qua mọi màn hình trên
**When** kiểm DB sau phiên đó
**Then** không có dòng mới trong `history_event` và `view_log`, và không Nhiệm vụ nào đổi Mốc đã đọc
**And** các route POST ghi lượt xem trả 403 cho `WARD_LEADER`

**Yêu cầu:** FR-61; NFR-4; AD-2 (quy tắc 8), AD-3, AD-4 (quy tắc 1), AD-15 (quy tắc 2). Cần: Epic 1 (tài khoản Lãnh đạo), Epic 4 (Hàng chờ và `modules/intake`), Epic 5, Epic 6, Story 9.8, Story 9.9, Story 9.10; Epic 12 (ghim Nhóm có Cờ đầu Hàng chờ: Story 12.13; lọc Hàng chờ theo Đơn vị chủ trì gợi ý: Story 12.3) cho phần "cùng bộ lọc" của Hàng chờ. Guard chỉ-đọc đã có từ Story 0.7. Tiêu chí mở lại dữ liệu ẩn và xuất CSV kiểm đủ khi có Epic 11 và Epic 10. Bản đồ điểm nóng, dashboard và thống kê cho Lãnh đạo thuộc Epic 10.
**Cần chốt:** route `GET /officer/queue` chỉ cho `WARD_LEADER` là giả định của kiến trúc (file chốt, quyết định 35), chưa qua nhóm. Phương án khác là cho `WARD_LEADER` gọi GET dưới `/admin`. Story đang làm theo kiến trúc.

### Story 9.12: Lãnh đạo xem danh sách Nhóm nguy hại

Là Lãnh đạo,
tôi muốn xem danh sách Nhóm nguy hại của toàn phường ở chế độ chỉ xem,
để tôi biết hiện trường nào đang có dấu hiệu chất thải nguy hại.

**Acceptance Criteria:**

**Given** phường có Nhóm mang Cờ nguy hại ở Chờ xác nhận và Đã xác nhận
**When** Lãnh đạo mở màn hình danh sách Nhóm nguy hại trên web
**Then** web gọi `GET /officer/hazard-groups` của Story 12.13 và hiện đúng danh sách toàn phường mà route đó trả
**And** màn hình có mục trong menu Lãnh đạo

**Given** Lãnh đạo mở một Nhóm từ danh sách
**When** xem chi tiết Nhóm
**Then** không có nút xác nhận, gỡ Cờ hay ghi Kết thúc xử lý nguy hại
**And** các lệnh đó trả 403 cho `WARD_LEADER`

**Given** phường đang có một Cờ nguy hại Chờ xác nhận
**When** Lãnh đạo mở bất kỳ trang nào trên web
**Then** web không hiện dải Cảnh báo đỏ, không phát thông báo trình duyệt và không phát âm báo

**Yêu cầu:** FR-61 (phần danh sách Nhóm nguy hại và Cảnh báo đỏ); AD-2 (quy tắc 8), AD-3 (quy tắc 4). Cần: Story 9.11, Story 12.13 (truy vấn và route danh sách Nhóm nguy hại, phạm vi theo vai trò), Epic 12 (dải Cảnh báo đỏ).

### Story 9.13: Kiểm đủ danh mục thông báo theo từng sự kiện

Là người giữ danh mục thông báo,
tôi muốn một bộ test xác nhận mỗi sự kiện ở FR-32, FR-33 và FR-34 chèn đúng loại cho đúng người,
để không sự kiện nào bị sót hay báo nhầm người khi các epic ghép lại.

**Acceptance Criteria:**

**Given** một Nhóm ba Phản ánh của ba Người gửi
**When** Nhóm lần lượt sang Received (`receiveGroup`), In Progress (`acceptTask`) và Completed (`approveTask`)
**Then** sau mỗi lần đổi, mỗi Người gửi có đúng một dòng `REPORT_STATUS_CHANGED` với trạng thái tương ứng
**And** khi Nhiệm vụ thứ hai của Nhóm được chấp nhận, bị trả lại hoặc bị thu hồi mà trạng thái Nhóm không đổi, không Người gửi nào có dòng mới

**Given** các lệnh còn lại làm đổi trạng thái phản ánh
**When** chạy `rejectReport`, xác nhận Đề xuất gom hoặc gộp một Nhóm Submitted vào Nhóm đã Received hay In Progress, `closeOutOfJurisdiction`, `reviewDecline` không chấp nhận (Nhóm sang In Progress), `recordExternalNotified` (Nhóm sang In Progress), `confirmHazard` trên Nhóm đang Received (sang In Progress), `closeHazard` với kết luận "hiện trường sạch" (Nhóm sang Completed)
**Then** Người gửi của Phản ánh bị từ chối có một dòng với `REJECTED`, các Người gửi khác trong Nhóm không có
**And** Người gửi của Phản ánh được gộp có một dòng mang trạng thái của Nhóm đích
**And** mọi Người gửi của Nhóm bị đóng có một dòng với `CLOSED`
**And** với `reviewDecline`, `recordExternalNotified`, `confirmHazard` trên Nhóm Received, mỗi Người gửi có một dòng với `IN_PROGRESS`; với `closeHazard`, một dòng với `COMPLETED`

**Given** Admin xác nhận Cờ nguy hại trên Nhóm ở Submitted (Nhóm đi Submitted, Received, In Progress trong một lệnh)
**When** lệnh chạy xong
**Then** mỗi Người gửi có một dòng `REPORT_STATUS_CHANGED` mang trạng thái cuối `IN_PROGRESS` và một dòng `HAZARD_ADVISORY`, không có dòng `RECEIVED`
**And** mỗi Người gửi không có hai dòng cùng loại từ lệnh này (AD-10)

**Given** toàn bộ các lệnh đổi trạng thái phản ánh ở trên đã chạy
**When** kiểm các giá trị `status` của `REPORT_STATUS_CHANGED`
**Then** mỗi giá trị `RECEIVED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`, `CLOSED` được ít nhất một lệnh chèn

**Given** Yêu cầu bổ sung và Cờ nguy hại
**When** Cán bộ phường gửi Yêu cầu bổ sung; Cờ chuyển Đã xác nhận; một Phản ánh được gộp vào Nhóm đang có Cờ Đã xác nhận; Cờ Đã xác nhận bị gỡ
**Then** lần lượt: chỉ Người gửi của Phản ánh đó có `SUPPLEMENT_REQUESTED`; mọi Người gửi có `HAZARD_ADVISORY`; Người gửi của Phản ánh được gộp có `HAZARD_ADVISORY`; những Người gửi đã được cảnh báo có `HAZARD_ADVISORY_RETRACTED`
**And** không Người gửi nào có dòng mới khi Cờ ở Chờ xác nhận hoặc khi Cờ Chờ xác nhận bị gỡ

**Given** một Nhiệm vụ có Người nhận, và lần nộp Minh chứng gần nhất ghi hai Người đi cùng (Story 8.8)
**When** chạy `assignTask`, `reviewDecline` (cả hai kết quả), `returnTask`, `changeDeadline`, `cancelTask`, nhắc sắp quá hạn, chuyển On Hold, trở lại sau khi Cờ bị gỡ
**Then** Người nhận có đúng một dòng loại tương ứng cho mỗi lệnh: `TASK_ASSIGNED`, `TASK_DECLINE_REVIEWED`, `TASK_RETURNED`, `TASK_DEADLINE_CHANGED`, `TASK_CANCELLED`, `TASK_DUE_SOON`, `TASK_ON_HOLD`, `TASK_RESUMED`
**And** mỗi Người đi cùng chỉ có `TASK_ON_HOLD_COMPANION`, một dòng khi Nhiệm vụ chuyển On Hold; không có dòng loại nào khác
**And** nhắc chưa đọc chỉ chèn `TASK_UNREAD_REMINDER` cho Người nhận
**And** Nhiệm vụ bị thu hồi tự động khi xác nhận Cờ cũng chèn `TASK_CANCELLED`

**Given** một Nhóm có Cán bộ phụ trách
**When** chạy `receiveGroup`, `transferOwner`, `submitEvidence`, `declineTask`, báo quá hạn, Người gửi trả lời Yêu cầu bổ sung, báo Nhiệm vụ phối hợp ngoài hệ thống quá hạn, Admin khóa một Cán bộ phòng ban còn Nhiệm vụ đang mở
**Then** Cán bộ phụ trách có đúng một dòng loại tương ứng: `GROUP_ASSIGNED`, `EVIDENCE_SUBMITTED`, `TASK_DECLINED`, `TASK_OVERDUE`, `SUPPLEMENT_ANSWERED`, `EXTERNAL_TASK_OVERDUE`, `ASSIGNEE_LOCKED`
**And** với `transferOwner`, Cán bộ phụ trách mới có `GROUP_ASSIGNED` và Cán bộ phụ trách cũ có `GROUP_REASSIGNED_AWAY`

**Given** toàn bộ các lệnh trên đã chạy
**When** kiểm bảng `notification`
**Then** không có dòng nào có người nhận là `ADMIN` hay `WARD_LEADER`
**And** mọi dòng đều dựng được câu chữ qua endpoint của tiền tố người nhận
**And** test thất bại nếu có giá trị enum không được lệnh nào trong bộ test chèn

**Yêu cầu:** FR-32, FR-33, FR-34; NFR-6; AD-10. Cần: Story 9.1, Story 9.3, Story 9.6, Story 9.8, Epic 1 (FR-3), Epic 4, Epic 5, Epic 6, Epic 7, Epic 8, Epic 11, Epic 12. Làm ở đợt 6. Story này không viết lại việc chèn thông báo; test nào thất bại thì sửa ở story của lệnh tương ứng. Bổ sung câu chữ cho loại nào còn thiếu ở ba màn hình danh sách.
**Cần chốt:** FR-52 có thể hiểu là Người gửi nhận ba thông báo (Received, In Progress, Cờ Đã xác nhận) khi Admin xác nhận Cờ trên Nhóm Submitted. Story đang hiểu: hai thông báo (trạng thái cuối In Progress và Cờ Đã xác nhận), theo AD-10.

### Story 9.14: Đánh giá kết quả xử lý

Là Người gửi,
tôi muốn chấm kết quả xử lý phản ánh của mình từ 1 đến 5 sao trong Mini App,
để phường biết tôi hài lòng tới đâu.

**Acceptance Criteria:**

**Given** một Phản ánh của tôi ở Completed và chưa có đánh giá
**When** chọn số sao và gửi (`POST /resident/reports/:id/rating` với `stars`)
**Then** bảng `rating` có một dòng gồm id Phản ánh, số sao và thời điểm
**And** chi tiết Phản ánh hiện số sao tôi đã chấm, không còn nút đánh giá

**Given** giá trị `stars` không phải số nguyên từ 1 đến 5
**When** gửi đánh giá
**Then** backend trả 400 kèm `fields`

**Given** Phản ánh đã có đánh giá
**When** gửi đánh giá lần hai
**Then** backend trả 409 với mã `ALREADY_EXISTS`, nhờ chỉ mục duy nhất một đánh giá cho mỗi Phản ánh
**And** không có route nào sửa hay xóa đánh giá

**Given** một Phản ánh ở Submitted, Received, In Progress, Rejected hoặc Closed
**When** gửi đánh giá
**Then** backend trả 409 với mã `INVALID_STATE`
**And** Mini App không hiện phần đánh giá ở các trạng thái đó

**Given** id của một Phản ánh do người khác gửi
**When** gọi `POST /resident/reports/:id/rating`
**Then** backend trả 404

**Given** một Nhóm ba Phản ánh của ba Người gửi đã Completed
**When** cả ba Người gửi đánh giá, hoặc có người không đánh giá
**Then** mỗi Người gửi đánh giá được đúng một lần cho Phản ánh của mình
**And** người không đánh giá không bị chặn và không bị nhắc

**Given** một Người gửi chấm 1 sao
**When** đánh giá được lưu
**Then** Phản ánh vẫn ở Completed, không có Nhiệm vụ mới và không có thông báo nào được chèn

**Given** một Nhóm có đánh giá
**When** Cán bộ phụ trách mở chi tiết Nhóm trên web
**Then** thấy số sao của từng Phản ánh đã được đánh giá
**And** Cán bộ phường không phụ trách Nhóm đó nhận 404

**Yêu cầu:** FR-45; AD-2, AD-8, AD-25 (dùng `assertGroupState`). Tầng cắt giảm: Cắt-5. Cần: Story 9.2, Epic 8 (Completed), Epic 5 (chi tiết Nhóm của Cán bộ phường). Tạo bảng `rating` (id Phản ánh duy nhất, số sao, thời điểm); bảng do `modules/tracking` ghi. Điểm trung bình ở thống kê thuộc Epic 10 (FR-37).

### Story 9.15: Gọi Công ty môi trường và ghi Mốc đã báo trên app mobile

Là Người nhận của một Nhiệm vụ dọn rác,
tôi muốn gọi Công ty môi trường ngay từ app và ghi lại lúc đã báo,
để Admin theo dõi được tiến độ mà tôi không phải tự ghi giờ.

**Acceptance Criteria:**

**Given** enum của `core/settings`
**Then** có khóa `ENV_COMPANY_PHONE` kiểu số điện thoại, mặc định trống; Admin sửa ở màn hình của Story 1.13
**And** phép chiếu `/config` cho `TASK_ASSIGNEE` có số này, hoặc `null` khi trống

**Given** Nhiệm vụ của tôi ở Accepted hoặc Returned, thuộc Nhóm có Lĩnh vực thí điểm, và cấu hình đã có số
**When** tôi mở chi tiết trên app
**Then** có nút "Gọi Công ty môi trường"; bấm nút thì app mở màn hình quay số qua `tel:`
**And** app không xin quyền gọi điện và không gọi backend

**Given** tôi vừa bấm gọi
**When** app trở lại tiền cảnh
**Then** app hỏi "Đã báo được chưa?"
**And** chọn "Đã báo": app mở form ghi mốc, kênh "gọi điện" điền sẵn
**And** chọn "Chưa": app đóng hộp thoại, không ghi gì

**Given** Nhiệm vụ như trên, kể cả khi cấu hình chưa có số
**When** tôi bấm "Ghi đã báo", chọn kênh (gọi điện, trực tiếp, văn bản), có thể thêm ghi chú, rồi lưu
**Then** app gọi `POST /api/v1/assignee/tasks/:id/env-company-notices`
**And** `modules/tracking` ghi một dòng `env_company_notice`: thời điểm lấy theo giờ server, kênh, ghi chú, người ghi
**And** có một sự kiện lịch sử; không ai nhận thông báo

**Given** Nhiệm vụ đã có một lần ghi
**When** tôi ghi thêm
**Then** có thêm một dòng mới; chi tiết trên app hiện lần gần nhất; không có route nào sửa hay xóa

**Given** Nhiệm vụ không ở Accepted hoặc Returned
**When** gọi lệnh
**Then** backend trả 409 `INVALID_STATE`; app không hiện hai nút
**And** Nhiệm vụ thuộc Lĩnh vực khác thì backend trả 409 `NOT_APPLICABLE`
**And** người gọi không phải Người nhận (kể cả Người đi cùng) thì nhận 404
**And** kênh sai hoặc ghi chú quá dài thì nhận 400 kèm `fields`

**Given** cấu hình có số và Nhiệm vụ thuộc Lĩnh vực thí điểm
**When** hệ thống dựng nội dung `TASK_ON_HOLD` (Story 9.6)
**Then** câu "Gọi ngay cho đơn vị đang dọn để dừng lại" có kèm số đó

**Yêu cầu:** FR-64; FR-33, FR-35, FR-62; NFR-4; AD-2, AD-16, AD-20, AD-25 (dùng `assertTaskState`). Tầng: Cắt-4. Cần: Story 1.13, 7.2, 7.5, 8.5. Không gồm: hiển thị trên web (Story 9.16); nút gọi trên dải đỏ On Hold (Story 12.10).

### Story 9.16: Xem Mốc đã báo Công ty môi trường trên web

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn thấy Người nhận đã báo Công ty môi trường lúc nào,
để theo dõi tiến độ dọn rác mà không phải gọi hỏi.

**Acceptance Criteria:**

**Given** một Nhiệm vụ có Người nhận, thuộc Nhóm có Lĩnh vực thí điểm
**When** xem danh sách Nhiệm vụ và chi tiết Nhóm trên web (Story 9.10)
**Then** cạnh Mốc đã đọc và Mốc đã xử lý có mục "Đã báo Công ty môi trường", ghi thời điểm, kênh và ghi chú của lần gần nhất
**And** chưa có lần nào thì mục hiện "—"

**Given** một Nhiệm vụ thuộc Lĩnh vực khác, hoặc là Nhiệm vụ phối hợp ngoài hệ thống
**Then** không có mục này

**Given** các route `/officer/tasks`, `/admin/tasks` và route của Lãnh đạo
**Then** mục này dùng cùng phạm vi xem như Story 9.10 và 9.11
**And** không có bộ lọc theo mục này, không có nút sửa; mọi lần ghi đều có trong lịch sử (Story 9.9)

**Yêu cầu:** FR-64, FR-62; NFR-4; AD-2, AD-20. Tầng: Cắt-4. Cần: Story 9.10, 9.11, 9.15.

## Epic 10: Bản đồ điểm nóng, dashboard và thống kê

Admin và Lãnh đạo xem tình hình toàn phường trên bản đồ và dashboard; Cán bộ phường xem phần mình phụ trách. Admin xuất số liệu đo tiêu chí thành công ra CSV.

Epic này có ba nhóm story tách rời. Story 10.1 đến 10.3 là FR-38 (lõi, không cắt). Story 10.4 đến 10.7 là FR-37 (bước cắt 3). Story 10.8 và 10.9 là FR-36 (bước cắt 1). Story của FR-38 không phụ thuộc story của FR-36 hay FR-37. Mọi số liệu là truy vấn của `modules/insights` trên bảng hiện tại và `history_event`; không lưu bộ đếm.

### Story 10.1: Xuất số liệu SM-1 và SM-2 ra CSV

Là Admin,
tôi muốn xuất số liệu về công sức rà soát Hàng chờ và về Gom nhóm ra tệp CSV,
để nhóm dự án tính SM-1 và SM-2 ngoài hệ thống.

**Acceptance Criteria:**

**Given** một Admin ở màn hình "Xuất số liệu" trên web
**When** chọn một bộ số liệu và bấm xuất (`POST /admin/exports` với tên bộ số liệu)
**Then** trình duyệt tải về một tệp CSV mã hóa UTF-8, có dòng tiêu đề cột
**And** hệ thống ghi một sự kiện lịch sử gồm Admin thao tác, tên bộ số liệu và thời điểm
**And** tên bộ số liệu lạ trả 400

**Given** lệnh xuất
**When** một `WARD_OFFICER` hoặc một `WARD_LEADER` gọi `POST /admin/exports`
**Then** backend trả 403
**And** test liệt kê route xác nhận không có route xuất nào dưới `/officer`, và không có route GET nào trả tệp xuất

**Given** một Nhóm ba Phản ánh mà Admin đã mở chi tiết hai Phản ánh rồi tiếp nhận Nhóm
**When** xuất bộ số liệu SM-1
**Then** tệp có hai dòng cho Nhóm đó, mỗi dòng một lượt mở: id Nhóm, id Phản ánh, id Admin, thời điểm mở, thời điểm đóng, quyết định (tiếp nhận hoặc từ chối) và thời điểm quyết định
**And** lượt mở chưa có lượt đóng để trống cột thời điểm đóng
**And** chỉ gồm lượt mở trước khi Nhóm được tiếp nhận hoặc Phản ánh bị từ chối

**Given** các Đề xuất gom của AI và quyết định của Admin
**When** xuất bộ số liệu SM-2
**Then** tệp Đề xuất gom có mỗi dòng một đề xuất: id đề xuất, id Phản ánh, id Nhóm đích, thời điểm AI tạo, kết quả (xác nhận, bác, hủy vì mất hiệu lực, chưa quyết định) và thời điểm quyết định
**And** tệp Nhóm cuối cùng có mỗi dòng một Phản ánh kèm id Nhóm hiện tại của nó, sau mọi lần xác nhận, bác, tách và gộp

**Given** một Phản ánh mà AI đề xuất gom vào Nhóm A, Admin bác, rồi Admin gộp tay vào Nhóm B
**When** xuất bộ số liệu SM-2
**Then** tệp Đề xuất gom ghi đề xuất vào Nhóm A với kết quả "bác"
**And** tệp Nhóm cuối cùng ghi Phản ánh đó thuộc Nhóm B

**Given** dữ liệu có Phản ánh Rejected đang ẩn và Phản ánh đã bị xóa dữ liệu chi tiết
**When** xuất bất kỳ bộ số liệu nào
**Then** tệp không có mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay, khóa file, URL ảnh, họ tên hay số điện thoại
**And** các Phản ánh đó vẫn có dòng với id, Loại phản ánh, Khu vực và các thời điểm

**Yêu cầu:** FR-38 (SM-1, SM-2); NFR-4; AD-3 (quy tắc 3, 4), AD-4, AD-9, AD-15 (quy tắc 9). Cần: Epic 3 (Đề xuất gom), Epic 4 (`view_log` của Admin; quyết định gom, tách, gộp). Không phụ thuộc story của FR-36 và FR-37.
**Cần chốt:** kiến trúc ghi xuất CSV "có ghi lịch sử" nhưng không nêu sự kiện xuất thuộc phạm vi nào trong ba phạm vi của `history_event` (`CASE`, `CONFIG`, `ACCOUNT`). Story đang dùng `CONFIG`.

### Story 10.2: Xuất số liệu SM-3, SM-4 và lịch sử ra CSV

Là Admin,
tôi muốn xuất số liệu về Nhiệm vụ đúng hạn, về việc Người gửi mở xem kết quả, và toàn bộ lịch sử,
để nhóm dự án tính SM-3, SM-4 và SM-R4.

**Acceptance Criteria:**

**Given** một Nhiệm vụ nộp Minh chứng hai lần, lần đầu bị trả lại, lần hai được duyệt
**When** xuất bộ số liệu SM-3
**Then** tệp có một dòng cho Nhiệm vụ đó: id Nhiệm vụ, id Nhóm, mã Đơn vị xử lý, thời điểm giao, Hạn chót, thời điểm của lần nộp Minh chứng được duyệt (lần hai) và thời điểm duyệt
**And** tệp chỉ gồm Nhiệm vụ đã Approved của Đơn vị xử lý ở chế độ trong hệ thống

**Given** các Phản ánh ở Completed và ở Closed, có cái Người gửi đã mở xem, có cái chưa
**When** xuất bộ số liệu SM-4
**Then** tệp có mỗi dòng một Phản ánh: id Phản ánh, id Nhóm, trạng thái (Completed hoặc Closed), thời điểm sang trạng thái đó và thời điểm Người gửi mở lần đầu
**And** Phản ánh chưa được mở để trống cột thời điểm mở
**And** từ tệp tính được tỷ lệ mở trong vòng 7 ngày, tách riêng Completed và Closed

**Given** các sự kiện phạm vi `CASE` trong `history_event`
**When** xuất bộ số liệu lịch sử
**Then** tệp có mỗi dòng một sự kiện: id sự kiện, loại, thời điểm, loại tác nhân (vai trò, `SYSTEM` hoặc `AI`), id tác nhân, id Nhóm, các id Phản ánh và payload
**And** payload chỉ có id, mã và giá trị trạng thái

**Given** một Nhóm đã Completed
**When** chỉ dùng tệp lịch sử
**Then** tính được thời gian từ lúc gửi đến Completed và từ lúc Received đến Completed của Nhóm đó
**And** có một test so kết quả tính từ tệp với dữ liệu mẫu

**Given** ba bộ số liệu của story này
**When** `WARD_OFFICER` hoặc `WARD_LEADER` gọi lệnh xuất, hoặc Admin xuất thành công
**Then** quyền và việc ghi sự kiện lịch sử giống Story 10.1
**And** không tệp nào có nội dung đang ẩn hoặc đã xóa

**Yêu cầu:** FR-38 (SM-3, SM-4, SM-R4), FR-35; AD-9, AD-15 (quy tắc 9). Cần: Story 10.1, Epic 6, Epic 8 (Minh chứng và Nghiệm thu), Story 9.5 (lượt mở của Người gửi); Epic 12 cho Phản ánh Closed. Nhiệm vụ phối hợp ngoài hệ thống không có Minh chứng nên không nằm trong tệp SM-3.

### Story 10.3: Xuất số liệu SM-R6, SM-R5 và SM-C5 ra CSV

Là Admin,
tôi muốn xuất số liệu về Gợi ý phân luồng và về Cờ nguy hại,
để nhóm dự án tính SM-R6 và SM-C5, và đối chiếu SM-R5 khi có thí điểm.

**Acceptance Criteria:**

**Given** một Nhóm có Gợi ý phân luồng gồm Đơn vị chủ trì A, Đơn vị phối hợp B và C; Cán bộ phường bỏ C, thêm D rồi giao
**When** xuất bộ số liệu SM-R6
**Then** tệp Gợi ý có ba dòng cho Nhóm đó: A (chủ trì), B và C (phối hợp), kèm phiên bản bộ quy tắc
**And** tệp Đơn vị cuối cùng có ba dòng: A, B và D, mỗi dòng ghi vai trò chủ trì hay phối hợp, lấy từ các Nhiệm vụ đã tạo
**And** không tệp nào có cột lý do của gợi ý

**Given** một Nhóm chưa được giao Nhiệm vụ nào
**When** xuất bộ số liệu SM-R6
**Then** Nhóm đó có dòng ở tệp Gợi ý và không có dòng ở tệp Đơn vị cuối cùng

**Given** ảnh được AI gắn nhãn "nguy hại" hoặc "y tế"
**When** xuất bộ số liệu SM-R5 và SM-C5
**Then** tệp Nhãn AI có mỗi dòng một nhãn: id Phản ánh, id ảnh, nhãn, độ tin cậy, thời điểm và phiên bản model

**Given** một Cờ nguy hại từ AI bị gỡ, và một Cờ do Cán bộ phòng ban báo được xác nhận
**When** xuất bộ số liệu SM-R5 và SM-C5
**Then** tệp Cờ có mỗi dòng một lần Cờ vào Chờ xác nhận: id Nhóm, nguồn, thời điểm gắn, quyết định (xác nhận, gỡ, chưa quyết định), vai trò của người quyết định (Admin hoặc Cán bộ phường) và thời điểm quyết định
**And** từ tệp tính được tỷ lệ Cờ nguồn AI bị gỡ

**Given** các bộ số liệu của story này
**When** `WARD_OFFICER` hoặc `WARD_LEADER` gọi lệnh xuất, hoặc Admin xuất thành công
**Then** quyền và việc ghi sự kiện lịch sử giống Story 10.1
**And** kết quả AI đã bị xóa theo FR-41 không có trong tệp

**Yêu cầu:** FR-38 (SM-R6, SM-R5, SM-C5); AD-9, AD-15 (quy tắc 9), AD-18. Cần: Story 10.1, Epic 3 (nhãn của AI), Epic 6 (Nhiệm vụ), Epic 12 (Gợi ý phân luồng, Cờ nguy hại).

### Story 10.4: Xem số liệu theo phản ánh trên dashboard

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn xem số phản ánh theo loại, trạng thái, mức ưu tiên, Khu vực và thời gian xử lý trong một khoảng thời gian,
để tôi nắm tình hình phản ánh trong phạm vi của mình.

**Acceptance Criteria:**

**Given** một Admin mở màn hình Dashboard trên web và chọn một khoảng thời gian
**When** web gọi `GET /admin/insights/reports` với khoảng đó
**Then** màn hình hiện số Phản ánh theo Loại phản ánh, theo trạng thái phản ánh, theo Mức ưu tiên và theo Khu vực
**And** hiện số phản ánh bị từ chối, số Nhóm Closed theo Loại phản ánh, và thời gian xử lý
**And** khoảng thời gian có ngày đầu sau ngày cuối trả 400

**Given** các Nhóm đã Completed, một Nhóm Closed và một Nhóm còn In Progress
**When** tính thời gian xử lý
**Then** thời gian xử lý của một Nhóm tính từ lúc Nhóm sang Received đến lúc sang Completed
**And** Nhóm Closed và Nhóm chưa Completed không tính vào thời gian xử lý

**Given** một `WARD_OFFICER` phụ trách hai Nhóm, trong khi phường có nhiều Nhóm khác, có Phản ánh bị từ chối và có Nhóm chưa được chuyển
**When** gọi `GET /officer/insights/reports`
**Then** số liệu chỉ tính trên hai Nhóm đó
**And** phản ánh bị từ chối và Nhóm chưa được chuyển không nằm trong số liệu

**Given** một `WARD_LEADER`
**When** gọi `GET /officer/insights/reports` với cùng khoảng thời gian
**Then** nhận số liệu toàn phường, bằng số liệu Admin thấy

**Given** một bộ dữ liệu mẫu
**When** tính lại số Phản ánh theo trạng thái và thời gian xử lý chỉ từ `history_event`
**Then** kết quả bằng con số trên dashboard
**And** không có bảng hay cột bộ đếm nào được lưu cho dashboard

**Given** một Phản ánh Rejected trước và sau khi dữ liệu chi tiết bị xóa
**When** Admin xem số phản ánh bị từ chối theo Loại phản ánh và theo Khu vực
**Then** con số không đổi
**And** response không có mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay hay URL ảnh

**Given** một Nhóm ở trạng thái `MERGED`
**When** tính số liệu
**Then** Nhóm đó không được đếm

**Given** các Phản ánh Completed đã có đánh giá của Người gửi
**When** xem dashboard
**Then** có điểm đánh giá trung bình theo Loại phản ánh và theo Khu vực, kèm số lượt đánh giá

**Given** một tài khoản `ADMIN` đăng nhập web sau khi story này xong
**When** web mở trang đầu theo vai trò (Story 1.3)
**Then** trang đầu của Admin là Tổng quan, thay cho Hàng chờ mà Story 4.1 đặt (quyết định 54 ngày 23/12/2026)
**And** mục Hàng chờ vẫn ở menu, kèm số Nhóm ở Submitted (quyết định 55)

**Yêu cầu:** FR-37 (nhóm số liệu theo phản ánh); NFR-4; AD-2 (quy tắc 8, 9), AD-3, AD-9, AD-15, AD-17; `chot-2026-10-29.md` quyết định 54. Tầng cắt giảm: Cắt-3; nếu cắt bước 3, trang đầu của Admin vẫn là Hàng chờ. Cần: Epic 4, Epic 5 (Mức cuối), Epic 8 (Completed); Epic 12 cho Nhóm Closed; Story 9.14 cho điểm đánh giá (bỏ tiêu chí đó nếu cắt bước 5).
**Cần chốt:** PRD chưa nêu bốn điểm. (1) "Mức ưu tiên" trong thống kê là Mức cuối hay Mức gợi ý; story dùng Mức cuối, Nhóm chưa có Mức cuối vào nhóm "chưa đặt". (2) Khoảng thời gian lọc theo mốc nào; story lọc theo thời điểm gửi của Phản ánh. (3) Thời gian xử lý hiện trung bình hay trung vị; story hiện trung vị. (4) Nhóm có nhiều Loại phản ánh thì đếm Nhóm Closed theo loại nào; story dùng loại của Phản ánh đại diện.

### Story 10.5: Xem số liệu theo Nhiệm vụ và Đơn vị xử lý

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn xem số Nhiệm vụ quá hạn và kết quả của từng Đơn vị xử lý,
để tôi biết Đơn vị nào đang chậm.

**Acceptance Criteria:**

**Given** các Nhiệm vụ ở Assigned, Accepted, Returned đã qua Hạn chót, và các Nhiệm vụ ở Submitted, On Hold đã qua Hạn chót
**When** xem dashboard
**Then** số Nhiệm vụ quá hạn chỉ đếm nhóm thứ nhất
**And** con số tính bằng vị từ trên Hạn chót, trạng thái và thời điểm hiện tại, không dùng cột cờ

**Given** các Nhiệm vụ của nhiều Đơn vị xử lý trong khoảng thời gian đã chọn
**When** web gọi `GET /admin/insights/tasks` hoặc `GET /officer/insights/tasks`
**Then** mỗi Đơn vị xử lý có một dòng: số Nhiệm vụ, thời gian xử lý và tỷ lệ đúng hạn
**And** tỷ lệ đúng hạn là số Nhiệm vụ Approved có lần nộp Minh chứng được duyệt nằm trước Hạn chót, chia cho số Nhiệm vụ Approved

**Given** một `WARD_OFFICER`, một `WARD_LEADER` và một `ADMIN`
**When** xem số liệu theo Nhiệm vụ
**Then** Cán bộ phường chỉ thấy số liệu từ Nhiệm vụ của các Nhóm mình phụ trách
**And** Lãnh đạo và Admin thấy số liệu toàn phường

**Given** một Đơn vị xử lý đã bị Admin ẩn nhưng có Nhiệm vụ cũ
**When** xem bảng theo Đơn vị
**Then** Đơn vị đó vẫn hiện đúng tên

**Given** một bộ dữ liệu mẫu
**When** tính lại số Nhiệm vụ và tỷ lệ đúng hạn theo Đơn vị chỉ từ `history_event`
**Then** kết quả bằng con số trên dashboard

**Yêu cầu:** FR-37 (nhóm số liệu theo Nhiệm vụ và Đơn vị xử lý); NFR-4; AD-2, AD-9, AD-13 (quy tắc 5). Tầng cắt giảm: Cắt-3. Cần: Story 10.4 (màn hình Dashboard và bộ chọn khoảng thời gian), Epic 6, Epic 7, Epic 8; Epic 12 cho Nhiệm vụ phối hợp ngoài hệ thống.
**Cần chốt:** PRD chỉ định nghĩa thời gian xử lý ở mức Nhóm, không nêu "thời gian xử lý theo Đơn vị xử lý" tính thế nào, và không nêu cách tính cho Nhiệm vụ phối hợp ngoài hệ thống. Story đang hiểu: trung vị thời gian từ lúc giao Nhiệm vụ đến lần nộp Minh chứng được duyệt; Nhiệm vụ phối hợp ngoài hệ thống được đếm ở số Nhiệm vụ, không tính vào thời gian xử lý và tỷ lệ đúng hạn.

### Story 10.6: Xem số liệu theo mốc đọc và xử lý

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn biết mỗi Đơn vị xử lý thường mất bao lâu để đọc và xử lý Nhiệm vụ,
để tôi thấy Đơn vị nào phản hồi chậm ngay từ bước đầu.

**Acceptance Criteria:**

**Given** một Đơn vị xử lý có ba Nhiệm vụ được đọc sau 1 giờ, 3 giờ và 8 giờ kể từ lúc giao
**When** xem bảng theo Đơn vị trên dashboard
**Then** trung vị thời gian từ lúc giao đến Mốc đã đọc của Đơn vị đó là 3 giờ
**And** Nhiệm vụ chưa có Mốc đã đọc không tính vào trung vị

**Given** các Nhiệm vụ của một Đơn vị ở Submitted, Approved, Returned và Cancelled
**When** tính trung vị thời gian từ lúc giao đến Mốc đã xử lý
**Then** chỉ tính Nhiệm vụ đang ở Submitted hoặc Approved, với mốc là lần nộp Minh chứng gần nhất

**Given** một Đơn vị có hai Nhiệm vụ đã bị nhắc quá hạn đọc
**When** xem bảng theo Đơn vị
**Then** cột số Nhiệm vụ đã bị nhắc quá hạn đọc của Đơn vị đó là 2
**And** con số đếm theo dấu đã nhắc chưa đọc trên Nhiệm vụ, kể cả khi Nhiệm vụ sau đó đã được đọc

**Given** một Đơn vị xử lý ở chế độ phối hợp ngoài hệ thống
**When** xem bảng
**Then** Đơn vị đó không có ba số liệu này

**Given** một `WARD_OFFICER`
**When** xem bảng
**Then** số liệu chỉ tính trên Nhiệm vụ của các Nhóm mình phụ trách; Lãnh đạo và Admin thấy toàn phường

**Yêu cầu:** FR-37 (nhóm số liệu theo mốc đọc và xử lý), FR-62, FR-63; AD-13 (quy tắc 4), AD-20. Tầng cắt giảm: Cắt-3. Cần: Story 10.5, Epic 7 (Mốc đã đọc), Epic 8 (Minh chứng), Epic 11 (dấu đã nhắc chưa đọc).

### Story 10.7: Xem số liệu theo Cờ nguy hại

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn xem số Cờ nguy hại theo nguồn và kết quả, cùng thời gian xử lý Cờ,
để tôi biết cảnh báo đến từ đâu và được xử lý nhanh hay chậm.

**Acceptance Criteria:**

**Given** các Cờ nguy hại trong khoảng thời gian đã chọn
**When** xem dashboard
**Then** có số Cờ theo từng nguồn: AI Module; Cán bộ phòng ban (Người nhận); Cán bộ phường; gộp nhóm
**And** có số Cờ theo kết quả: xác nhận, gỡ

**Given** một Cờ được gắn, gỡ, rồi gắn lại do có nguồn mới
**When** đếm số Cờ
**Then** mỗi lần Cờ vào Chờ xác nhận được đếm một lần, lấy từ sự kiện lịch sử của Cờ

**Given** các Cờ đã được xác nhận và các Nhóm đã ghi Kết thúc xử lý nguy hại
**When** xem dashboard
**Then** có thời gian từ lúc gắn Cờ đến lúc xác nhận, và từ lúc gắn Cờ đến Kết thúc xử lý nguy hại
**And** Cờ chưa xác nhận và Nhóm chưa ghi Kết thúc xử lý nguy hại không tính vào hai số này

**Given** một `WARD_OFFICER`
**When** xem số liệu Cờ nguy hại
**Then** chỉ tính Cờ của các Nhóm mình phụ trách; Lãnh đạo và Admin thấy toàn phường

**Yêu cầu:** FR-37 (nhóm số liệu theo Cờ nguy hại); AD-2, AD-9. Tầng cắt giảm: Cắt-3. Cần: Story 10.4, Epic 12 (Cờ nguy hại, Kết thúc xử lý nguy hại).
**Cần chốt:** FR-37 liệt kê bốn nguồn, không có Admin, trong khi FR-51 cho Admin gắn Cờ tay trên Nhóm ở Submitted. Story đang hiểu: Cờ Admin gắn tay đếm chung với nguồn "Cán bộ phường". PRD cũng không nêu Cờ có nhiều nguồn thì đếm thế nào; story đếm Cờ đó ở mỗi nguồn. Hai thời gian hiện trung vị.

### Story 10.8: Xem bản đồ điểm nóng

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn xem mật độ phản ánh trên bản đồ của phường và mở được Nhóm phản ánh từ một điểm,
để tôi thấy khu nào đang có nhiều phản ánh.

**Acceptance Criteria:**

**Given** một Admin mở màn hình "Bản đồ điểm nóng" trên web
**When** bản đồ tải xong
**Then** web dùng `maplibre-gl`, với `mapStyleUrl` từ `/config`
**And** khung nhìn bị giới hạn trong khung của phường, lấy từ file ranh giới của `/config`
**And** bản đồ hiện mật độ phản ánh của toàn phường (`GET /admin/insights/map`), mỗi điểm là một Phản ánh

**Given** một `WARD_OFFICER` phụ trách hai Nhóm
**When** mở bản đồ (`GET /officer/insights/map`)
**Then** bản đồ chỉ có phản ánh thuộc hai Nhóm đó
**And** response không có điểm nào của Nhóm khác

**Given** một `WARD_LEADER`
**When** mở bản đồ qua `GET /officer/insights/map`
**Then** thấy phản ánh của toàn phường như Admin

**Given** một Nhóm có ba Phản ánh tại ba tọa độ khác nhau
**When** xem bản đồ
**Then** Nhóm đó cho ba điểm, mỗi điểm một Phản ánh
**And** nhấn vào điểm nào cũng mở chi tiết cùng Nhóm phản ánh chứa Phản ánh đó

**Given** response của hai route bản đồ
**When** kiểm schema
**Then** mỗi điểm chỉ có id Phản ánh, id Nhóm, tọa độ của Phản ánh, Loại phản ánh, trạng thái và thời điểm gửi; không có mô tả, ảnh hay thông tin Người gửi
**And** Nhóm ở trạng thái `MERGED` không sinh điểm nào; Phản ánh của Nhóm đã gộp hiện theo Nhóm đích

**Given** bản đồ không tải được
**When** mở màn hình bản đồ
**Then** web hiện thông báo lỗi, các màn hình khác vẫn dùng được
**And** web không gọi thẳng API geocode nào

**Yêu cầu:** FR-36; NFR-4, NFR-8; AD-2 (quy tắc 8, 9), AD-17, AD-21. Tầng cắt giảm: Cắt-1. Cần: Epic 2, Epic 4, Epic 5. Không story nào của FR-37 và FR-38 phụ thuộc story này. Mật độ vẽ bằng lớp `heatmap` hoặc cụm điểm của MapLibre.
**Cần chốt:** FR-36 nói "mật độ phản ánh" mà không nêu đơn vị điểm. Story đang hiểu: một điểm là một Phản ánh (tọa độ riêng của nó), bấm vào mở Nhóm chứa nó.

### Story 10.9: Lọc bản đồ điểm nóng và xem phản ánh bị từ chối theo Khu vực

Là Admin, Cán bộ phường hoặc Lãnh đạo,
tôi muốn lọc bản đồ theo Lĩnh vực, Loại phản ánh, trạng thái và khoảng thời gian,
để tôi xem đúng nhóm phản ánh mình quan tâm.

**Acceptance Criteria:**

**Given** bản đồ điểm nóng đang mở
**When** chọn Lĩnh vực, Loại phản ánh, trạng thái phản ánh và khoảng thời gian, riêng lẻ hoặc kết hợp
**Then** bản đồ chỉ còn phản ánh khớp mọi điều kiện đã chọn
**And** bỏ hết bộ lọc thì bản đồ trở về toàn bộ dữ liệu trong phạm vi của người xem

**Given** một Phản ánh Rejected đang ẩn, và một Phản ánh Rejected đã bị xóa dữ liệu chi tiết
**When** Admin hoặc Lãnh đạo xem bản đồ có trạng thái Rejected
**Then** cả hai Phản ánh không có tọa độ trong response
**And** chúng được đếm vào số phản ánh bị từ chối của Khu vực tương ứng, hiện trên vùng Khu vực vẽ từ file ranh giới

**Given** một `WARD_OFFICER`
**When** lọc theo trạng thái Rejected
**Then** bản đồ không có phản ánh bị từ chối nào

**Given** bộ lọc có ngày đầu sau ngày cuối
**When** gọi route bản đồ
**Then** backend trả 400

**Yêu cầu:** FR-36, FR-41 (không hiện tọa độ chính xác của dữ liệu đang ẩn); AD-15 (quy tắc 2), AD-17. Tầng cắt giảm: Cắt-1. Cần: Story 10.8, Epic 4 (`rejectReport`); tiêu chí "đã bị xóa" kiểm đủ khi có Epic 11.

## Epic 11: Tác vụ tự động theo thời gian

Hệ thống tự nhắc Nhiệm vụ chưa đọc và sắp quá hạn, báo quá hạn cho Cán bộ phụ trách, ẩn rồi xóa dữ liệu của phản ánh bị từ chối và ảnh bị loại sau 90 ngày. Admin mở lại được dữ liệu đang ẩn khi cần.

Mọi tác vụ trong epic này dùng khung `jobs/` của Story 0.11: quét trạng thái DB, mỗi mục một use case với giao dịch riêng, gọi lệnh của `core/lifecycle`, kiểm lại điều kiện trong khóa Nhóm, không đạt thì trả "bỏ qua". Quá hạn, sắp quá hạn và "quá hạn đọc" là vị từ, không có cột cờ. Việc ẩn ngay khi từ chối hoặc loại ảnh đã do lệnh của Epic 4 làm. Hành vi On Hold và tác vụ báo Nhiệm vụ phối hợp ngoài hệ thống quá hạn thuộc Epic 12.

### Story 11.1: Nhắc Nhiệm vụ sắp quá hạn

Là Người nhận,
tôi muốn được nhắc khi Nhiệm vụ còn 24 giờ đến Hạn chót,
để tôi kịp xử lý trước khi quá hạn.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Accepted của Đơn vị trong hệ thống, còn 23 giờ đến Hạn chót và chưa được nhắc cho Hạn chót này
**When** tác vụ "nhắc sắp quá hạn" chạy
**Then** tác vụ gọi lệnh `markReminderSent` (loại sắp quá hạn) trong một giao dịch riêng cho Nhiệm vụ đó
**And** lệnh ghi giá trị Hạn chót đã nhắc lên Nhiệm vụ, chèn một dòng `TASK_DUE_SOON` chỉ cho Người nhận, và ghi một sự kiện lịch sử với tác nhân `SYSTEM`
**And** thông báo được tác vụ đẩy gửi qua FCM và có trong danh sách thông báo của app mobile

**Given** Nhiệm vụ đã được nhắc cho Hạn chót hiện tại
**When** tác vụ chạy lại
**Then** không có thông báo mới
**And** khi Cán bộ phường đổi Hạn chót và Hạn chót mới còn dưới 24 giờ, Nhiệm vụ được nhắc đúng một lần nữa cho Hạn chót mới

**Given** các Nhiệm vụ còn dưới 24 giờ đến Hạn chót ở từng trạng thái
**When** tác vụ chạy
**Then** Nhiệm vụ ở Assigned, Accepted, Returned được nhắc
**And** Nhiệm vụ ở Submitted, Declined, Approved, Cancelled, On Hold không được nhắc
**And** Nhiệm vụ phối hợp ngoài hệ thống không được nhắc

**Given** một Nhiệm vụ ở Assigned, Accepted hoặc Returned đã qua Hạn chót, chưa được nhắc sắp quá hạn cho Hạn chót này
**When** tác vụ chạy
**Then** Nhiệm vụ không được nhắc sắp quá hạn; việc báo quá hạn thuộc Story 11.2 (`TASK_OVERDUE`)

**Given** một Nhiệm vụ vừa được giao với Hạn chót cách lúc giao dưới 24 giờ
**When** tác vụ chạy lượt kế tiếp sau khi giao
**Then** Nhiệm vụ được nhắc ngay ở lượt đó

**Given** tác vụ đã chọn một Nhiệm vụ để nhắc
**When** trước khi lệnh lấy được khóa Nhóm, Nhiệm vụ được nộp Minh chứng, bị thu hồi, sang On Hold, hoặc bị đổi Hạn chót ra xa hơn 24 giờ
**Then** lệnh kiểm lại trong khóa và trả "bỏ qua"
**And** không có thông báo, không có lỗi, và các Nhiệm vụ khác trong lượt vẫn được xử lý

**Given** setting mốc nhắc sắp quá hạn (mặc định 24 giờ)
**When** Admin đổi giá trị
**Then** lượt chạy kế tiếp dùng giá trị mới

**Given** hai bản của tác vụ cùng chạy, và số Nhiệm vụ cần nhắc vượt số mục tối đa mỗi lượt
**When** tác vụ chạy
**Then** chỉ một bản nhận việc, lượt đó xử lý tối đa số mục trong setting, phần còn lại để lượt sau
**And** mỗi lượt ghi một dòng `job_run`

**Yêu cầu:** FR-39, FR-33; AD-7, AD-10, AD-13, AD-16, AD-25. Cần: Story 0.11, Epic 6, Epic 7, Epic 8 (Story 8.1, Story 8.5: nhánh Submitted và Returned kiểm được sau hai story này), Story sửa setting của Epic 1 (cho tiêu chí Admin đổi mốc nhắc). Loại thông báo `TASK_DUE_SOON` thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Thêm vào `task` (nơi ghi: `core/lifecycle`) cột giá trị Hạn chót đã nhắc sắp quá hạn; thêm setting mốc nhắc, chu kỳ và số mục tối đa của tác vụ. Điểm nối với Epic 12: Nhiệm vụ On Hold không được nhắc; khi trở lại, quy tắc trên áp cho Hạn chót hiện tại của nó.
**Cần chốt:** FR-39 ghi Nhiệm vụ có Hạn chót gần "được nhắc ngay khi giao". Story đang hiểu: nhắc ở lượt quét kế tiếp sau khi giao (chu kỳ là setting), không chèn thông báo trong lệnh giao. PRD cũng không nêu 24 giờ tính theo đồng hồ hay giờ làm việc; story tính theo đồng hồ, như Hạn đọc ở FR-63.

### Story 11.2: Báo Nhiệm vụ quá hạn cho Cán bộ phụ trách

Là Cán bộ phụ trách,
tôi muốn được báo khi một Nhiệm vụ của Nhóm mình phụ trách quá hạn, và thấy nhãn quá hạn trong danh sách,
để tôi đôn đốc, đổi Hạn chót hoặc thu hồi kịp lúc.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Accepted của Đơn vị trong hệ thống đã qua Hạn chót và chưa được báo cho Hạn chót này
**When** tác vụ "báo quá hạn" chạy
**Then** tác vụ gọi `markReminderSent` (loại quá hạn) trong một giao dịch riêng
**And** lệnh ghi giá trị Hạn chót đã báo quá hạn lên Nhiệm vụ, chèn một dòng `TASK_OVERDUE` cho Cán bộ phụ trách hiện tại của Nhóm, và ghi một sự kiện lịch sử với tác nhân `SYSTEM`

**Given** Nhiệm vụ đã được báo quá hạn cho Hạn chót hiện tại
**When** tác vụ chạy lại
**Then** không có thông báo mới
**And** khi Hạn chót được đổi sang một thời điểm mới rồi lại bị vượt qua, Cán bộ phụ trách nhận đúng một thông báo cho Hạn chót mới

**Given** một Nhiệm vụ ở Submitted đã qua Hạn chót
**When** tác vụ chạy
**Then** Nhiệm vụ không mang nhãn quá hạn và không có thông báo
**And** khi Cán bộ phường trả lại Nhiệm vụ sau Hạn chót, Nhiệm vụ mang nhãn quá hạn ngay; lượt chạy kế tiếp báo nếu Hạn chót này chưa từng được báo

**Given** các Nhiệm vụ đã qua Hạn chót ở On Hold, Declined, Approved, Cancelled
**When** tác vụ chạy
**Then** không Nhiệm vụ nào bị coi là quá hạn hay được báo

**Given** vị từ "quá hạn" (Nhiệm vụ ở Assigned, Accepted hoặc Returned đã qua Hạn chót)
**When** danh sách Nhiệm vụ của Cán bộ phường trên web và của Cán bộ phòng ban trên app mobile được đọc
**Then** cả hai hiện nhãn quá hạn từ cùng một vị từ khai một chỗ trong `core/lifecycle`
**And** nhãn xuất hiện ngay khi qua Hạn chót, không chờ tác vụ chạy
**And** `task` không có cột cờ quá hạn nào

**Given** tác vụ đã chọn một Nhiệm vụ để báo
**When** trước khi lệnh lấy được khóa Nhóm, Nhiệm vụ được nộp Minh chứng, bị thu hồi, sang On Hold hoặc được đổi Hạn chót về tương lai
**Then** lệnh trả "bỏ qua" và không chèn thông báo

**Yêu cầu:** FR-40, FR-34; AD-10, AD-13 (quy tắc 3, 4, 5). Cần: Story 11.1 (lệnh `markReminderSent` và tác vụ mẫu), Epic 5 (danh sách Nhiệm vụ của FR-22), Epic 6, Epic 7 (danh sách của FR-42; vị từ quá hạn của Story 7.1), Epic 8 (Story 8.1, Story 8.5: nhánh Submitted và Returned kiểm được sau hai story này). Loại thông báo `TASK_OVERDUE` thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Thêm vào `task` cột giá trị Hạn chót đã báo quá hạn. Phần "Cần xử lý" trên web thuộc Story 9.8. Báo quá hạn cho Nhiệm vụ phối hợp ngoài hệ thống thuộc Epic 12.

### Story 11.3: Nhắc Nhiệm vụ chưa đọc

Là Người nhận,
tôi muốn được nhắc khi một Nhiệm vụ đã giao quá Hạn đọc mà tôi chưa mở,
để tôi không bỏ sót việc mới.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Assigned của Đơn vị trong hệ thống, chưa có Mốc đã đọc, đã quá Hạn đọc kể từ `readClockStartedAt` và chưa từng được nhắc chưa đọc
**When** tác vụ "nhắc Nhiệm vụ chưa đọc" chạy
**Then** tác vụ gọi `markReminderSent` (loại chưa đọc) trong một giao dịch riêng
**And** lệnh ghi thời điểm đã nhắc chưa đọc lên Nhiệm vụ, chèn một dòng `TASK_UNREAD_REMINDER` chỉ cho Người nhận, và ghi một sự kiện lịch sử với tác nhân `SYSTEM`
**And** Cán bộ phụ trách không nhận thông báo nào
**And** thông báo được đẩy qua FCM và có trong danh sách thông báo của app mobile

**Given** Hạn đọc mặc định 4 giờ, đặt trong setting
**When** một Nhiệm vụ được giao lúc 17:00 thứ Sáu và chưa được mở
**Then** Nhiệm vụ được nhắc ở lượt chạy đầu tiên sau 21:00 thứ Sáu, vì Hạn đọc tính theo đồng hồ, không theo lịch ngày làm việc

**Given** một Nhiệm vụ đã được nhắc chưa đọc
**When** tác vụ chạy lại, kể cả sau khi Nhiệm vụ trở lại Assigned từ On Hold
**Then** Nhiệm vụ không được nhắc lần hai

**Given** một Nhiệm vụ đã được nhắc chưa đọc, chưa có Mốc đã đọc và còn ở Assigned
**When** Cán bộ phường hoặc Lãnh đạo xem danh sách Nhiệm vụ trên web
**Then** Nhiệm vụ mang nhãn "quá hạn đọc"
**And** nhãn mất khi Người nhận mở chi tiết Nhiệm vụ (có Mốc đã đọc) hoặc khi Nhiệm vụ rời Assigned
**And** nhãn là vị từ tính lúc đọc, `task` không có cột cờ cho nhãn này

**Given** các Nhiệm vụ đã quá Hạn đọc
**When** tác vụ chạy
**Then** Nhiệm vụ đã có Mốc đã đọc, Nhiệm vụ không ở Assigned (kể cả On Hold) và Nhiệm vụ phối hợp ngoài hệ thống không được nhắc

**Given** cột `readClockStartedAt` trên Nhiệm vụ (Story 6.1 tạo và đặt khi giao)
**When** tác vụ tính Hạn đọc
**Then** Hạn đọc luôn tính từ giá trị hiện tại của cột này; story này chỉ đọc cột
**And** việc đặt lại cột khi Nhiệm vụ trở về Assigned từ On Hold thuộc Epic 12

**Given** tác vụ đã chọn một Nhiệm vụ để nhắc
**When** trước khi lệnh lấy được khóa Nhóm, Người nhận mở chi tiết, chấp nhận hoặc từ chối Nhiệm vụ
**Then** lệnh trả "bỏ qua" và không chèn thông báo

**Yêu cầu:** FR-63, FR-33, FR-62; AD-13 (quy tắc 4, 5), AD-16, AD-20. Cần: Story 11.1, Story 9.7 (đẩy FCM), Epic 5 (danh sách Nhiệm vụ của FR-22), Story 6.1 (cột `readClockStartedAt`), Epic 7 (`markTaskRead`). Làm ở đợt 5; riêng tiêu chí đẩy FCM và danh sách thông báo trên app mobile kiểm được sau Story 9.7 (đợt 6). Loại thông báo `TASK_UNREAD_REMINDER` thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Thêm vào `task` cột thời điểm đã nhắc chưa đọc; thêm setting Hạn đọc. Nhắc sắp quá hạn và báo quá hạn giữ nguyên.

### Story 11.4: Xóa mô tả, tọa độ và ảnh của phản ánh bị từ chối khi hết hạn

Là Người gửi có phản ánh bị từ chối,
tôi muốn ảnh, mô tả và vị trí chính xác của phản ánh đó bị xóa hẳn sau thời hạn đã cam kết,
để dữ liệu của tôi không bị giữ lâu hơn nội dung tôi đã đồng ý.

**Acceptance Criteria:**

**Given** một Phản ánh Rejected đang ẩn có `purgeAfter` đã qua
**When** tác vụ "xóa dữ liệu hết hạn" chạy
**Then** tác vụ chạy một use case riêng cho Phản ánh đó: lệnh `purgeReport` khóa Nhóm, kiểm lại điều kiện, rồi xóa mô tả, tọa độ chính xác, địa chỉ và chữ vị trí nhập tay (Story 2.4)
**And** use case gọi hàm xóa file ảnh của `core/storage`
**And** hệ thống ghi một sự kiện lịch sử chỉ có id, với tác nhân `SYSTEM`

**Given** Phản ánh đã bị xóa dữ liệu chi tiết
**When** kiểm DB và kho ảnh
**Then** Phản ánh vẫn giữ Loại phản ánh, lý do từ chối, các thời điểm và Khu vực
**And** các cột đã xóa là null trong DB và file ảnh không còn trong kho, nên bản sao lưu tạo sau đó không chứa chúng

**Given** một Phản ánh Rejected có `purgeAfter` chưa tới
**When** tác vụ chạy
**Then** dữ liệu không bị đụng tới
**And** `purgeAfter` là giá trị lệnh `rejectReport` đã đặt lúc từ chối (số ngày giữ mặc định 90, đặt trong setting)

**Given** một Phản ánh đã bị xóa, hoặc một lượt xóa bị lỗi giữa chừng khi xóa file
**When** tác vụ chạy lại
**Then** kết quả cuối giống nhau: dữ liệu đã xóa hết, không có lỗi, không có sự kiện lịch sử thứ hai cho việc đã xong
**And** phần còn dở của lượt lỗi được làm nốt

**Given** tác vụ đã chọn một Phản ánh để xóa
**When** lệnh kiểm lại trong khóa và Phản ánh không còn thỏa điều kiện
**Then** lệnh trả "bỏ qua" và các Phản ánh khác trong lượt vẫn được xử lý

**Yêu cầu:** FR-41 (phần xóa Phản ánh Rejected); NFR-11; AD-7, AD-13, AD-15 (quy tắc 4, 5, 8), AD-25. Cần: Story 0.11, Story 0.16, Epic 4 (`rejectReport` đặt `hiddenAt` và `purgeAfter`). Việc Người gửi vẫn xem được lý do từ chối nằm ở Story 9.4. Dữ liệu của `modules/casework`, `modules/analysis`, `core/routing` xóa ở Story 11.5.

### Story 11.5: Xóa dữ liệu của các chủ dữ liệu khác khi Phản ánh hết hạn

Là Người gửi có phản ánh bị từ chối,
tôi muốn mọi dữ liệu phát sinh từ phản ánh đó ở các module khác cũng bị xóa cùng lúc,
để không còn chữ tự do, vị trí hay file của phản ánh trong bất kỳ bảng nào.

**Acceptance Criteria:**

**Given** `purgeReport` của Story 11.4 chạy cho một Phản ánh
**When** use case gọi hàm xóa của từng chủ dữ liệu
**Then** câu trả lời Yêu cầu bổ sung (`modules/casework`), kết quả thô và dấu vân tay AI (`modules/analysis`), lý do trong Gợi ý phân luồng (`core/routing`) của Phản ánh đó bị xóa trong cùng use case
**And** mỗi hàm xóa nằm ở module chủ dữ liệu và `purgeReport` không ghi trực tiếp vào bảng của module khác

**Given** Phản ánh đã bị xóa dữ liệu chi tiết
**When** kiểm DB và kho ảnh
**Then** không bảng nào trong năm chỗ (Phản ánh, kho ảnh, `modules/casework`, `modules/analysis`, `core/routing`) còn chữ tự do, vị trí hay file của Phản ánh đó
**And** test "không còn dữ liệu" nằm ở từng epic chủ dữ liệu và chạy trong cùng bộ test của `purgeReport`

**Given** một lượt xóa lỗi sau khi đã xóa dữ liệu của một vài chủ dữ liệu
**When** tác vụ chạy lại
**Then** các chủ dữ liệu còn lại được xóa nốt, không có lỗi và không có sự kiện lịch sử thứ hai

**Yêu cầu:** FR-41 (phần xóa Phản ánh Rejected); NFR-11; AD-13, AD-15 (quy tắc 4, 5, 8). Cần: Story 11.4. Hàm xóa của `modules/casework`, `modules/analysis` và `core/routing` viết ở story này nếu bảng đã có; bảng nào chưa có thì chủ epic đó (Epic 5, Epic 3, Epic 12) thêm hàm xóa khi tạo bảng, và test "không còn dữ liệu" của story này chạy lại.

### Story 11.6: Lệnh xóa một lượt cho script khôi phục và loại dữ liệu ẩn khỏi tập so sánh AI

Là thành viên nhóm vận hành,
tôi muốn có lệnh chạy tác vụ xóa một lượt sau khi khôi phục bản sao lưu, và dữ liệu đang ẩn không bị gửi cho AI Module,
để dữ liệu đã xóa không sống lại và dữ liệu đang ẩn không rời hệ thống.

**Acceptance Criteria:**

**Given** script khôi phục trong `deploy/`
**When** nhóm khôi phục từ một bản sao lưu cũ
**Then** có một lệnh chạy tác vụ xóa một lượt để script gọi sau khi nạp DB và kho ảnh, trước khi mở API
**And** lệnh dùng cùng tác vụ và `purgeReport` của Story 11.4, không có đường xóa thứ hai

**Given** một Phản ánh Rejected đang ẩn, chưa tới hạn xóa
**When** backend chọn tập so sánh gửi AI Module
**Then** ảnh của Phản ánh đó không nằm trong tập so sánh

**Given** mã nguồn backend
**When** chạy test kiến trúc quét danh sách route
**Then** không có route nào trả nội dung ảnh ngoài `/files/:id`

**Yêu cầu:** FR-41; NFR-11; AD-14, AD-15 (quy tắc 4, 5, 8). Cần: Story 11.4, Story 0.16. Tiêu chí tập so sánh AI kiểm khi có Epic 3.

### Story 11.7: Xóa ảnh bị loại khi hết hạn

Là Người gửi,
tôi muốn ảnh bị Admin loại khỏi phản ánh của tôi cũng bị xóa hẳn sau thời hạn,
để ảnh không hợp lệ không nằm lại trong hệ thống.

**Acceptance Criteria:**

**Given** một ảnh bị Admin loại, thuộc một Phản ánh chưa bị từ chối, có `purgeAfter` đã qua
**When** tác vụ "xóa dữ liệu hết hạn" chạy
**Then** hàm xóa của `core/storage` xóa file ảnh khỏi kho và đánh dấu ảnh đã xóa
**And** kết quả AI và dấu vân tay của ảnh đó bị xóa qua hàm của `modules/analysis`
**And** hệ thống ghi một sự kiện lịch sử chỉ có id, với tác nhân `SYSTEM`

**Given** một Ảnh bị gắn cờ mà Admin chưa quyết định, và một ảnh Admin đã quyết định giữ
**When** tác vụ chạy, ở bất kỳ thời điểm nào
**Then** cả hai ảnh không bị ẩn và không bị xóa

**Given** Phản ánh có một ảnh bị loại đã tới hạn xóa và các ảnh hợp lệ khác
**When** tác vụ chạy
**Then** chỉ ảnh bị loại bị xóa; mô tả, vị trí và các ảnh khác của Phản ánh giữ nguyên

**Given** một ảnh bị loại đã bị xóa
**When** tác vụ chạy lại
**Then** không có lỗi và không có sự kiện lịch sử thứ hai

**Given** một ảnh bị loại đang ẩn, chưa tới hạn xóa
**When** backend chọn tập so sánh gửi AI Module
**Then** ảnh đó không nằm trong tập so sánh

**Yêu cầu:** FR-41 (phần xóa ảnh bị loại); AD-13, AD-14, AD-15. Phần này bị bỏ nếu cắt bước 2 (FR-9, FR-15). Cần: Story 11.4, Epic 4 (`decideFlaggedImage` đặt `hiddenAt` và `purgeAfter` trên ảnh), Epic 3.

### Story 11.8: Mở lại dữ liệu đang ẩn

Là Admin,
tôi muốn mở lại dữ liệu đang ẩn của một phản ánh bị từ chối hoặc một ảnh bị loại trong thời hạn giữ,
để tôi trả lời được khi Người gửi khiếu nại.

**Acceptance Criteria:**

**Given** một Phản ánh Rejected đang ẩn, chưa bị xóa
**When** Admin bấm "Mở lại dữ liệu đang ẩn" ở chi tiết Phản ánh trên web (`POST /admin/reports/:id/reveal`)
**Then** lệnh `revealHidden` trả mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay và URL ảnh có cờ mở lại, ký HMAC, sống ngắn theo setting
**And** hệ thống ghi một sự kiện lịch sử gồm Admin thao tác, id Phản ánh và thời điểm

**Given** Admin vừa mở lại dữ liệu
**When** gọi lại `GET` chi tiết Phản ánh, hoặc tải lại trang
**Then** các trường ẩn vẫn là null và không có URL ảnh
**And** lệnh không lưu trạng thái "đã mở" nào; URL có cờ mở lại chỉ có trong response của chính POST đó

**Given** Admin mở lại cùng một Phản ánh hai lần
**When** kiểm lịch sử
**Then** có hai sự kiện, mỗi lần mở một sự kiện

**Given** một Phản ánh chưa bị từ chối có ảnh bị loại đang ẩn
**When** Admin gọi lệnh mở lại cho Phản ánh đó
**Then** response có URL có cờ mở lại của các ảnh bị loại đó

**Given** một URL ảnh đang ẩn không có cờ mở lại, hoặc một URL có cờ mở lại đã quá hạn
**When** gọi `GET /files/:id`
**Then** backend từ chối

**Given** một `WARD_OFFICER` hoặc một `WARD_LEADER`
**When** gọi `POST /admin/reports/:id/reveal`
**Then** backend trả 403
**And** web của hai vai trò này không có nút mở lại

**Given** một Phản ánh đã bị xóa dữ liệu chi tiết, hoặc một Phản ánh không có gì đang ẩn
**When** Admin gọi lệnh mở lại
**Then** backend trả 409 với mã `INVALID_STATE`
**And** id không tồn tại trả 404

**Yêu cầu:** FR-41 (mở lại dữ liệu đang ẩn), FR-35; NFR-4; AD-3 (quy tắc 3, 4), AD-4 (quy tắc 2), AD-14, AD-15 (quy tắc 3). Cần: Story 0.10, Epic 4 (`rejectReport`, `decideFlaggedImage`, chi tiết Phản ánh của Admin). Sự kiện mở lại hiện ở màn hình lịch sử của Story 9.9.

## Epic 12: Phân luồng, ngoài thẩm quyền và chất thải nguy hại

Hệ thống gợi ý Đơn vị chủ trì và Đơn vị phối hợp theo bảng quy tắc; Cán bộ phường xác nhận rồi giao. Việc của Công an phường được ghi là phối hợp ngoài hệ thống. Nhóm ngoài thẩm quyền được đóng và Người gửi được báo. Khi có dấu hiệu chất thải nguy hại, hệ thống bật Cảnh báo đỏ, dừng Nhiệm vụ đang mở và khóa giao việc cho tới khi Cờ được gỡ hoặc xử lý xong.

Epic này phủ FR-57, FR-58, FR-59, FR-56, FR-51, FR-52, FR-53, FR-55 và làm theo hai đợt. Story 12.1 đến 12.8 (phân luồng và ngoài thẩm quyền) cần Epic 4, Epic 5, Epic 6; Story 12.4 và 12.8 cần thêm Story 7.5, Story 12.8 cần thêm Story 8.6, nên Story 12.8 làm ở đợt 5 và một tiêu chí của Story 12.4 kiểm ở đợt 5; riêng tiêu chí về `applyAnalysis` của Story 12.3 kiểm được khi có Epic 3. Story 12.9 đến 12.21 (chất thải nguy hại) cần thêm Epic 7, Epic 8, và Epic 3 cho nguồn AI. Story 12.22 và 12.23 thuộc bước cắt 8, đứng riêng để bỏ được. Mọi phần khác thuộc tầng "Phân luồng, thẩm quyền và an toàn", không cắt. Lệnh `core/lifecycle` của epic: `closeOutOfJurisdiction`, `recordExternalNotified`, `recordExternalResult`, `raiseHazard`, `confirmHazard`, `removeHazard`, `closeHazard`. Epic này khai ba mã lỗi mới ở backend: `HAZARD_LOCKED`, `OPEN_TASKS_EXIST`, `MERGE_PROPOSAL_PENDING`. Loại thông báo mà các lệnh chèn được gọi bằng mô tả; story của lệnh chèn thông báo tự thêm giá trị enum của loại đó vào `core/notification` (có từ Story 0.11); câu chữ thuộc Epic 9.

### Story 12.1: Bộ quy tắc phân luồng mặc định và hàm phân luồng

Là Cán bộ phường,
tôi muốn hệ thống có sẵn bộ quy tắc mặc định và một hàm tính Đơn vị chủ trì, Đơn vị phối hợp kèm lý do,
để mọi Nhóm phản ánh đều có gợi ý đơn vị xử lý mà không cần model học máy.

**Acceptance Criteria:**

**Given** DB chưa có bộ quy tắc nào, và `config/seed` có bộ quy tắc mặc định
**When** backend khởi động sau khi danh mục và Đơn vị xử lý mặc định đã được nạp
**Then** `modules/catalog` chèn phiên bản 1 vào bảng `routing_rule_set`: một tài liệu gồm Đơn vị chủ trì mặc định của từng Lĩnh vực và danh sách quy tắc phối hợp
**And** Đơn vị chủ trì mặc định của cả 5 Lĩnh vực là Phòng Kinh tế, Hạ tầng và Đô thị (`KTHTDT`)
**And** có một sự kiện `CONFIG` với tác nhân `SYSTEM`
**And** khởi động lại không tạo phiên bản mới và không ghi đè phiên bản Admin đã sửa; dữ liệu này không nạp bằng Flyway

**Given** bộ quy tắc mặc định vừa nạp
**When** đọc danh sách quy tắc phối hợp
**Then** có đúng 14 quy tắc theo §3 của `de-xuat-phan-luong-2026-10-29.md`, mỗi quy tắc một Đơn vị phối hợp, điều kiện trong một quy tắc ghép bằng "và"
**And** Rác và vệ sinh môi trường: không điều kiện sang `TTCU`; Cờ nguy hại sang `TYT`; từ khóa (kim tiêm, bông băng, thuốc, y tế) sang `TYT`; từ khóa (xe tải đổ, đổ trộm, ban đêm, biển số) sang `CA`
**And** Ô nhiễm nguồn nước: Loại "Nước sinh hoạt có mùi, màu lạ" sang `TYT` và sang `VHXH`; từ khóa (giếng, nước máy, tiêu chảy, đau bụng) sang `TYT` và sang `VHXH`
**And** Không khí và mùi hôi: Loại "Đốt rác, đốt rơm" sang `CA`; từ khóa (khó thở, ho, ngất) sang `TYT`
**And** Tiếng ồn: gửi trong khung giờ đêm sang `CA`; Loại "Karaoke, loa kéo" sang `VHXH`
**And** Thoát nước và vệ sinh khu dân cư: không điều kiện sang `TTCU`; Loại "Ngập đọng sau mưa" và từ khóa (muỗi, sốt xuất huyết) sang `TYT`

**Given** hàm phân luồng trong `core/routing`
**When** gọi hàm với dữ kiện của Nhóm (với từng Phản ánh: Lĩnh vực, Loại phản ánh, mô tả, giờ gửi), trạng thái Cờ, khung giờ đêm, danh sách Đơn vị không bị ẩn và một bộ quy tắc
**Then** hàm trả một Đơn vị chủ trì, không hoặc nhiều Đơn vị phối hợp, mỗi đơn vị kèm lý do có cấu trúc (loại điều kiện và giá trị khớp)
**And** hàm là hàm thuần: không đọc DB, không đọc đồng hồ, không gọi AI Module
**And** Nhãn ảnh không phải đầu vào của hàm

**Given** bảng test của hàm với bộ quy tắc mặc định
**When** chạy test
**Then** Phản ánh loại "Karaoke, loa kéo" gửi lúc 23:20 cho kết quả: `KTHTDT` chủ trì; `VHXH` phối hợp với lý do loại "Karaoke, loa kéo"; `CA` phối hợp với lý do "gửi lúc 23:20"
**And** Phản ánh không khớp quy tắc phối hợp nào chỉ có Đơn vị chủ trì
**And** quy tắc không có điều kiện luôn khớp với mọi Phản ánh của Lĩnh vực đó
**And** mô tả "Thấy mấy cái KIM TIÊM" khớp từ khóa "kim tiêm": từ khóa và mô tả đều được bỏ dấu và viết thường trước khi so
**And** quy tắc có hai điều kiện chỉ khớp khi cả hai cùng đúng
**And** Nhóm hai Phản ánh mà chỉ một Phản ánh khớp một quy tắc vẫn có Đơn vị phối hợp của quy tắc đó, vì hàm tính trên hợp các Phản ánh của Nhóm
**And** điều kiện "Cờ nguy hại" đúng khi Cờ ở Chờ xác nhận hoặc Đã xác nhận, sai khi không có Cờ hoặc Cờ ở Đã gỡ, Đã xử lý
**And** một Đơn vị xuất hiện nhiều nhất một lần, và Đơn vị chủ trì không nằm trong danh sách phối hợp
**And** Đơn vị đang ẩn không có trong kết quả (FR-5)

**Given** khung giờ đêm mặc định 22:00 đến 06:00, đặt trong setting, tính theo `Asia/Ho_Chi_Minh`
**When** chạy bảng test về giờ gửi
**Then** giờ gửi 21:59 ngoài khung, 22:00 trong khung, 05:59 trong khung, 06:00 ngoài khung
**And** thời điểm 16:20 UTC được coi là 23:20 và nằm trong khung
**And** "giờ gửi" là thời điểm backend nhận lệnh gửi, không phải thời điểm client khai

**Yêu cầu:** FR-57, FR-58; AD-16, AD-18, AD-27; quyết định 12 ngày 29/10. Bảng `routing_rule_set` do `modules/catalog` ghi và được tạo bằng Flyway trong story này (cột: số phiên bản, tài liệu quy tắc, người tạo, thời điểm tạo). Cần: Epic 1 (Lĩnh vực, Loại phản ánh, Đơn vị xử lý mặc định).
**Cần chốt:** (1) So từ khóa theo từ nguyên hay theo chuỗi con? Story so theo từ nguyên, vì sau khi bỏ dấu "ho" là chuỗi con của "khong". (2) Dòng "Ngập kèm từ khóa" của bảng đề xuất được hiểu là Loại "Ngập đọng sau mưa" và từ khóa. (3) Nhóm có Phản ánh thuộc nhiều Lĩnh vực: story lấy Đơn vị chủ trì theo Lĩnh vực của Phản ánh đại diện, còn quy tắc phối hợp xét từng Phản ánh theo Lĩnh vực của nó; PRD không nêu. (4) PRD không nêu trạng thái Cờ nào làm điều kiện "Cờ nguy hại" đúng, và không nêu hai đầu mút 22:00, 06:00 thuộc khung hay không; story hiểu như tiêu chí trên.

### Story 12.2: Admin sửa bộ quy tắc phân luồng

Là Admin,
tôi muốn xem và sửa Đơn vị chủ trì mặc định của từng Lĩnh vực và các quy tắc thêm Đơn vị phối hợp,
để gợi ý khớp với cách phường phân việc mà không phải sửa code.

**Acceptance Criteria:**

**Given** Admin đã đăng nhập web
**When** mở màn hình bộ quy tắc phân luồng (`GET /api/v1/admin/routing-rule-sets/current`)
**Then** màn hình hiện số phiên bản hiện hành, Đơn vị chủ trì mặc định của từng Lĩnh vực, và từng quy tắc phối hợp với điều kiện (Loại phản ánh, từ khóa, khung giờ đêm, Cờ nguy hại) và Đơn vị phối hợp
**And** màn hình hiện khung giờ đêm đang đặt trong setting

**Given** Admin sửa một quy tắc và bấm lưu
**When** web gửi toàn bộ tài liệu (`POST /api/v1/admin/routing-rule-sets`)
**Then** backend tạo một phiên bản mới có số lớn hơn; phiên bản cũ không đổi
**And** có một sự kiện `CONFIG` ghi Admin thao tác, thời điểm và số phiên bản
**And** không dòng `routing_suggestion` nào đã tạo bị đổi

**Given** tài liệu gửi lên sai cấu trúc
**When** backend kiểm cấu trúc khi lưu
**Then** backend trả 400 kèm `fields` và không tạo phiên bản, trong các trường hợp: một Lĩnh vực không có hoặc có hơn một Đơn vị chủ trì mặc định; quy tắc thiếu Đơn vị phối hợp; Đơn vị không tồn tại hoặc đang ẩn; Loại phản ánh không thuộc Lĩnh vực của quy tắc; từ khóa rỗng; loại điều kiện không nằm trong bốn loại cho phép
**And** quy tắc không có điều kiện nào được chấp nhận và được hiểu là "luôn luôn"

**Given** một Đơn vị ở chế độ `EXTERNAL`
**When** Admin đặt Đơn vị đó làm Đơn vị chủ trì mặc định của một Lĩnh vực
**Then** backend trả 400 và không tạo phiên bản

**Given** một Đơn vị đang là Đơn vị chủ trì mặc định trong phiên bản hiện hành
**When** Admin đổi chế độ của Đơn vị đó sang `EXTERNAL` ở màn hình Đơn vị xử lý
**Then** `modules/catalog` từ chối với 409 và chế độ không đổi

**Given** Admin sửa khung giờ đêm trên cùng màn hình
**When** lưu
**Then** hai mốc giờ được ghi vào `setting` qua `core/settings` và có một sự kiện `CONFIG`
**And** giá trị không đúng dạng giờ và phút bị từ chối với 400

**Given** tài khoản `WARD_OFFICER` hoặc `WARD_LEADER`
**When** gọi hai route trên
**Then** backend trả 403

**Yêu cầu:** FR-57, FR-35; AD-4, AD-16, AD-18. Cần: Story 12.1.
**Cần chốt:** Khung giờ đêm là setting (AD-16), không nằm trong phiên bản bộ quy tắc. Đổi khung giờ vì thế ảnh hưởng cả lần tính lại của Nhóm đã tiếp nhận, trong khi FR-57 ghi việc sửa bảng chỉ áp cho Nhóm tiếp nhận sau lúc sửa. Nhóm có chấp nhận không, hay đưa khung giờ vào tài liệu có phiên bản?

### Story 12.3: Gợi ý phân luồng cho mỗi Nhóm và hiển thị cho Admin khi tiếp nhận

Là Admin,
tôi muốn thấy Gợi ý phân luồng của mỗi Nhóm trong Hàng chờ và lúc tiếp nhận,
để chọn Cán bộ phường phù hợp với đơn vị sẽ xử lý.

**Acceptance Criteria:**

**Given** Người dân gửi một Phản ánh và AI Module đang tắt
**When** lệnh `submitReport` chạy xong
**Then** trong cùng giao dịch có một dòng `routing_suggestion` cho Nhóm: Đơn vị chủ trì, các Đơn vị phối hợp, lý do của từng đơn vị, số phiên bản bộ quy tắc đã dùng, thời điểm tính
**And** `core/routing` là nơi ghi bảng này; lifecycle đọc `routing_rule_set` bằng SQL
**And** có một sự kiện lịch sử phạm vi `CASE`, tác nhân `SYSTEM`, payload chỉ gồm id Đơn vị và chỉ số quy tắc, không chứa chữ của mô tả

**Given** một Phản ánh vừa có kết quả phân tích của AI Module
**When** `applyAnalysis` chạy (kể cả kết quả không có nhãn nào)
**Then** lệnh gọi phân luồng và luôn chèn một dòng Gợi ý mới cho Nhóm hiện tại của Phản ánh, tính trên hợp các Phản ánh hiện có của Nhóm (FR-58)
**And** dòng Gợi ý cũ còn nguyên; Nhóm đã tiếp nhận dùng phiên bản bộ quy tắc đã ghi, Nhóm ở Submitted dùng phiên bản hiện hành

**Given** một Nhóm đã có Gợi ý
**When** Admin gộp thêm Phản ánh (`mergeGroups` hoặc xác nhận Đề xuất gom), tách Phản ánh (`splitReports`), hoặc sửa Loại phản ánh (`changeCategory`)
**Then** lệnh đó gọi phân luồng và chèn một dòng Gợi ý mới cho từng Nhóm bị ảnh hưởng, tính trên hợp các Phản ánh hiện có của Nhóm
**And** dòng Gợi ý cũ còn nguyên; dòng mới nhất là Gợi ý hiện hành
**And** chỉ `core/lifecycle` gọi hàm phân luồng; có một test kiến trúc cho điều này

**Given** một Nhóm ở Submitted có Gợi ý tính bằng phiên bản 1, rồi Admin lưu phiên bản 2
**When** Admin tiếp nhận Nhóm (`receiveGroup`)
**Then** Nhóm ghi số phiên bản hiện hành (2) lúc tiếp nhận, và Gợi ý được tính lại bằng phiên bản đó
**And** mọi lần tính lại về sau của Nhóm dùng phiên bản đã ghi, kể cả khi Admin lưu phiên bản 3

**Given** một Nhóm đã tiếp nhận khi phiên bản hiện hành là 1
**When** Admin lưu phiên bản 2
**Then** Gợi ý của Nhóm không đổi

**Given** Admin mở Hàng chờ trên web
**When** xem một Nhóm và mở bước tiếp nhận
**Then** mỗi dòng Hàng chờ hiện Đơn vị chủ trì gợi ý, và Hàng chờ lọc được theo Đơn vị chủ trì gợi ý (FR-13)
**And** chi tiết Nhóm và bước tiếp nhận hiện Gợi ý: Đơn vị chủ trì, Đơn vị phối hợp, lý do đọc được do server dựng, ví dụ "từ khóa: karaoke", "gửi lúc 23:10", "loại: Karaoke, loa kéo", "Cờ nguy hại"; giờ hiển thị theo giờ Việt Nam
**And** Admin chỉ xem Gợi ý: không có nút giao Nhiệm vụ

**Given** DTO chi tiết Nhóm của `/admin` và của `/officer` có thêm trường Gợi ý phân luồng
**When** gọi GET chi tiết Nhóm với id ngoài phạm vi của người gọi
**Then** backend trả 404
**And** với Nhóm của một Phản ánh đang ẩn, lý do của Gợi ý trả về rỗng

**Given** một Phản ánh tới hạn xóa dữ liệu
**When** tác vụ xóa gọi hàm xóa của `core/routing` cho Phản ánh đó
**Then** lý do trong các dòng Gợi ý sinh từ Phản ánh đó bị xóa; Đơn vị và số phiên bản còn lại (AD-15)

**Yêu cầu:** FR-58, FR-57, FR-16, FR-13 (cột và bộ lọc Đơn vị chủ trì gợi ý), FR-35, FR-12; AD-9, AD-15, AD-18. Story này tạo bằng Flyway bảng `routing_suggestion` (Nhóm, Đơn vị chủ trì, Đơn vị phối hợp kèm lý do, số phiên bản bộ quy tắc, thời điểm tính) và thêm vào `report_group` cột số phiên bản bộ quy tắc đã ghi lúc tiếp nhận. Cần: Story 12.1; Epic 2 (`submitReport`); Epic 3 (`applyAnalysis`: chỉ tiêu chí tính lại sau kết quả AI cần Epic 3, các tiêu chí khác làm được trước); Epic 4 (Hàng chờ, `receiveGroup`, `mergeGroups`, `decideMergeProposal`, `splitReports`, `changeCategory`).
**Cần chốt:** FR-57 ghi việc sửa bảng áp cho Nhóm tiếp nhận sau lúc sửa. AD-18 ghi Nhóm ghi phiên bản lúc tiếp nhận, nhưng danh sách lệnh gọi phân luồng của AD-18 không có lệnh tiếp nhận. Story cho lệnh tiếp nhận tính lại Gợi ý bằng phiên bản vừa ghi; cần người sở hữu `core/lifecycle` xác nhận.

### Story 12.4: Giao và ghi nhận Nhiệm vụ phối hợp ngoài hệ thống

Là Cán bộ phường,
tôi muốn giao Nhiệm vụ cho Đơn vị ở chế độ phối hợp ngoài hệ thống rồi tự ghi việc đã báo và kết quả,
để việc của Công an phường vẫn có trong hồ sơ của Nhóm dù họ không dùng hệ thống.

**Acceptance Criteria:**

**Given** một Nhóm ở Received hoặc In Progress tôi phụ trách, đã có Mức cuối, và Đơn vị `EXTERNAL` (mặc định Công an phường) chưa có Nhiệm vụ đang mở trong Nhóm
**When** tôi giao Nhiệm vụ cho Đơn vị đó trên web (`assignTask`)
**Then** Nhiệm vụ ở Assigned, không có Người nhận, không là Đơn vị chủ trì
**And** chế độ `EXTERNAL` của Đơn vị được chép vào Nhiệm vụ lúc tạo
**And** Hạn chót điền sẵn như FR-23: 10 ngày làm việc kể từ lúc giao, hoặc 1 ngày làm việc nếu Mức cuối là Cao; hai mốc đặt trong setting; tính bằng `core/calendar`; sửa được
**And** không có dòng thông báo nào được chèn; lệnh ghi một sự kiện lịch sử

**Given** lệnh giao cho Đơn vị `EXTERNAL`
**When** request có Người nhận, hoặc đặt Nhiệm vụ làm chủ trì
**Then** backend trả 400 và không tạo Nhiệm vụ
**And** thiếu Hạn chót hoặc Hạn chót ở quá khứ trả 400
**And** Đơn vị đã có một Nhiệm vụ đang mở trong Nhóm trả 409 với mã `ALREADY_EXISTS`

**Given** Nhiệm vụ phối hợp ngoài hệ thống ở Assigned
**When** tôi ghi "đã báo" (`recordExternalNotified`, `POST /api/v1/officer/tasks/:id/external-notified`) kèm thời điểm báo, kênh (gọi điện, trực tiếp, văn bản) và ghi chú
**Then** Nhiệm vụ sang Accepted và lưu ba giá trị trên
**And** `settleGroup` chuyển Nhóm ở Received sang In Progress, và mỗi Người gửi nhận đúng một thông báo In Progress
**And** thiếu thời điểm, kênh hoặc ghi chú, hoặc thời điểm báo ở tương lai, trả 400

**Given** Nhiệm vụ phối hợp ngoài hệ thống ở Accepted
**When** tôi ghi kết quả đơn vị báo lại (`recordExternalResult`, `POST /api/v1/officer/tasks/:id/external-result`) kèm ghi chú, và ảnh nếu có (tải qua `/uploads`)
**Then** Nhiệm vụ sang Approved, lưu thời điểm ghi kết quả, và lệnh gọi `settleGroup`
**And** thiếu ghi chú trả 400; gọi khi Nhiệm vụ còn ở Assigned trả 409 với mã `INVALID_STATE`

**Given** Nhiệm vụ phối hợp ngoài hệ thống ở Assigned hoặc Accepted
**When** tôi thu hồi kèm lý do (`cancelTask` của Epic 6)
**Then** Nhiệm vụ sang Cancelled và không ai nhận thông báo

**Given** một Nhiệm vụ phối hợp ngoài hệ thống
**When** có lời gọi `acceptTask`, `declineTask`, `submitEvidence`, `approveTask`, `returnTask` hoặc `markTaskRead` trên nó
**Then** backend trả 409 với mã `INVALID_STATE`
**And** `recordExternalNotified` và `recordExternalResult` trên Nhiệm vụ của Đơn vị `IN_SYSTEM` cũng trả 409 với mã `INVALID_STATE`
**And** không Cán bộ phòng ban nào thấy Nhiệm vụ này qua `/assignee` (GET theo id trả 404)

**Given** chi tiết Nhóm trên web của Cán bộ phường
**When** Nhóm có Nhiệm vụ phối hợp ngoài hệ thống
**Then** dòng Nhiệm vụ hiện Đơn vị, vai trò phối hợp, trạng thái, Hạn chót, thời điểm "đã báo" và "đã ghi kết quả" ở vị trí của Mốc đã đọc và Mốc đã xử lý (FR-62), cùng nút ghi "đã báo", ghi kết quả, thu hồi theo trạng thái

**Given** hai route ghi ở trên
**When** Cán bộ phường không phụ trách Nhóm gọi
**Then** backend trả 404
**And** `ADMIN` và `WARD_LEADER` gọi nhận 403

**Yêu cầu:** FR-59, FR-23, FR-43, FR-62, FR-35; AD-7, AD-8, AD-18. Story này thêm vào `task` (Flyway) các cột của Nhiệm vụ ngoài hệ thống: thời điểm báo, kênh, ghi chú "đã báo", thời điểm ghi kết quả, ghi chú kết quả, ảnh kết quả (liên kết tới `image`). Cần: Epic 5 (chi tiết Nhóm của Cán bộ phường); Epic 6 (`assignTask`, `cancelTask`); Story 7.5 (quy tắc Received sang In Progress của `settleGroup`). Làm ở đợt 4; riêng tiêu chí Nhóm sang In Progress khi ghi "đã báo" kiểm được sau Story 7.5 (đợt 5). Tiêu chí ghi kết quả chỉ kiểm lệnh gọi `settleGroup`; Nhóm có sang Completed hay không do quy tắc của Story 8.6 quyết định và kiểm ở story đó.
**Cần chốt:** Nhóm chỉ có Nhiệm vụ phối hợp ngoài hệ thống đã Approved (không có Đơn vị chủ trì, không có Minh chứng) có sang Completed không, và thông báo Completed kèm ảnh nào? §4.1 dẫn FR-59 ở dòng Completed, còn FR-30 lấy ảnh từ Minh chứng của Đơn vị chủ trì. Story chỉ gọi `settleGroup`; quy tắc do Epic 8 chốt cùng điều kiện Completed. (2) Ghi chú của "đã báo" và của kết quả có bắt buộc không? FR-59 ghi "kèm ... ghi chú" mà không nói bắt buộc, trong khi FR-56 gọi rõ "ghi chú tùy chọn"; story bắt buộc ghi chú ở cả hai lệnh.

### Story 12.5: Báo Cán bộ phụ trách khi Nhiệm vụ phối hợp ngoài hệ thống quá Hạn chót

Là Cán bộ phụ trách,
tôi muốn được báo khi một Nhiệm vụ phối hợp ngoài hệ thống đã quá Hạn chót mà chưa có kết quả,
để tôi gọi lại đơn vị đó.

**Acceptance Criteria:**

**Given** một Nhiệm vụ phối hợp ngoài hệ thống ở Assigned hoặc Accepted đã qua Hạn chót và chưa được báo cho Hạn chót này
**When** tác vụ quét của `jobs/` chạy
**Then** Cán bộ phụ trách của Nhóm nhận đúng một dòng thông báo loại "Nhiệm vụ phối hợp ngoài hệ thống quá Hạn chót chưa ghi kết quả", chèn qua `core/notification`
**And** lifecycle ghi giá trị Hạn chót đã báo trên Nhiệm vụ, trong cùng giao dịch

**Given** Nhiệm vụ đã được báo cho Hạn chót hiện tại
**When** tác vụ chạy lại
**Then** không có thông báo thứ hai
**And** khi Hạn chót được đổi sang giá trị mới và lại bị quá, Nhiệm vụ được báo thêm một lần cho Hạn chót mới

**Given** tác vụ đã chọn một Nhiệm vụ để báo
**When** kiểm lại trong khóa Nhóm thấy Nhiệm vụ đã Approved hoặc Cancelled
**Then** use case trả "bỏ qua", không chèn thông báo, không báo lỗi

**Given** hai bản của tác vụ cùng chạy
**When** cả hai nhận việc
**Then** chỉ một bản chạy nhờ `pg_try_advisory_xact_lock`; lần chạy ghi một dòng `job_run`; mỗi lần xử lý tối đa số mục đặt trong setting; mỗi Nhiệm vụ một use case với giao dịch riêng

**Given** Nhiệm vụ của Đơn vị `IN_SYSTEM` quá hạn
**When** tác vụ này chạy
**Then** tác vụ bỏ qua Nhiệm vụ đó (việc báo quá hạn của nó thuộc FR-40)

**Yêu cầu:** FR-59, FR-34; AD-10, AD-13. Cần: Story 12.4; Story 0.11 (khung `jobs/`, `job_run`). Đây là tác vụ riêng của Epic 12, dùng khung `jobs/` của Story 0.11; giá trị Hạn chót đã báo lưu theo cùng cách như Story 11.2 (dấu "đã báo quá hạn theo Hạn chót" do lifecycle giữ, AD-13) nhưng ở một cột riêng do story này thêm vào `task`, không dùng cột hay lệnh của Epic 11. Story này không sửa tác vụ của Epic 11. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9.

### Story 12.6: Cán bộ phường xác nhận Gợi ý phân luồng rồi giao Nhiệm vụ cho từng Đơn vị

Là Cán bộ phường,
tôi muốn xem Gợi ý phân luồng của Nhóm, bỏ hoặc thêm đơn vị, đổi Đơn vị chủ trì rồi giao,
để giao việc song song cho đúng các đơn vị mà không phải tự nhớ quy tắc.

**Acceptance Criteria:**

**Given** một Nhóm ở Received hoặc In Progress tôi phụ trách và đã có Gợi ý
**When** tôi mở chi tiết Nhóm trên web
**Then** tôi thấy Đơn vị chủ trì và các Đơn vị phối hợp của Gợi ý hiện hành, mỗi đơn vị kèm lý do, và được chọn sẵn
**And** Đơn vị `EXTERNAL` mang nhãn "phối hợp ngoài hệ thống"
**And** Đơn vị đã có Nhiệm vụ đang mở trong Nhóm hiện là "đã giao" và không chọn lại được

**Given** danh sách đơn vị đang hiển thị
**When** tôi bỏ một đơn vị, thêm một đơn vị không bị ẩn từ danh mục, hoặc đổi Đơn vị chủ trì
**Then** thay đổi chỉ nằm ở màn hình; không dòng `routing_suggestion` nào bị sửa
**And** luôn có đúng một Đơn vị chủ trì được chọn, và Đơn vị `EXTERNAL` không chọn làm chủ trì được

**Given** tôi đã chọn xong các đơn vị
**When** tôi bấm giao
**Then** web mở bước giao Nhiệm vụ lần lượt cho từng đơn vị đã chọn, điền sẵn Đơn vị và vai trò chủ trì hoặc phối hợp: bước của FR-23 cho Đơn vị `IN_SYSTEM`, bước của Story 12.4 cho Đơn vị `EXTERNAL`
**And** mỗi Nhiệm vụ được tạo bằng một lời gọi `assignTask` riêng; bỏ qua hoặc lỗi ở một đơn vị không hủy Nhiệm vụ đã tạo cho đơn vị khác

**Given** các Nhiệm vụ đã được tạo cho Nhóm
**When** đọc dữ liệu để đo SM-R6
**Then** Gợi ý nằm trong `routing_suggestion`, còn danh sách đơn vị cuối cùng là tập Đơn vị của các Nhiệm vụ đã tạo cho Nhóm; hai phần lưu ở hai bảng và không ghi đè nhau
**And** quyết định của Cán bộ phường có trong lịch sử qua sự kiện của từng lệnh `assignTask`

**Given** Nhóm đã có Nhiệm vụ, rồi Gợi ý được tính lại (ví dụ Admin gộp thêm Phản ánh)
**When** tôi mở lại chi tiết Nhóm
**Then** tôi thấy Gợi ý mới
**And** hệ thống không tự tạo, sửa hay thu hồi Nhiệm vụ nào

**Given** tài khoản `WARD_LEADER` mở chi tiết Nhóm
**When** xem phần Gợi ý
**Then** thấy cùng nội dung, không có nút bỏ, thêm, đổi chủ trì hay giao
**And** Cán bộ phường không phụ trách Nhóm gọi GET chi tiết Nhóm nhận 404

**Yêu cầu:** FR-58, FR-23, FR-59, FR-35, FR-38 (SM-R6); AD-18. Cần: Story 12.3, Story 12.4; Epic 5 (chi tiết Nhóm); Epic 6 (bước giao Nhiệm vụ, `assignTask`).
**Cần chốt:** FR-58 ghi "Gợi ý và danh sách đơn vị cuối cùng lưu riêng"; AD-18 ghi danh sách cuối không lưu riêng mà là tập Đơn vị của các Nhiệm vụ đã tạo. Story theo cách hiểu: lưu riêng nghĩa là không ghi đè nhau, và không thêm bảng cho lần bấm giao. Nếu phải lưu danh sách tại lúc bấm giao (kể cả đơn vị bị bỏ) thì cần thêm một lệnh ghi.

### Story 12.7: Cán bộ phụ trách sửa Loại phản ánh

Là Cán bộ phụ trách,
tôi muốn sửa Loại phản ánh của một Phản ánh trong Nhóm mình phụ trách khi Người dân chọn sai,
để Gợi ý phân luồng được tính lại theo loại đúng.

**Acceptance Criteria:**

**Given** một Phản ánh thuộc Nhóm ở Received hoặc In Progress tôi phụ trách
**When** tôi chọn một Loại phản ánh khác trên web (`POST /api/v1/officer/reports/:id/change-category`, lệnh `changeCategory` của Epic 4)
**Then** Loại phản ánh mới được lưu; lịch sử ghi loại cũ, loại mới, người sửa và thời điểm
**And** trong cùng giao dịch, Gợi ý phân luồng của Nhóm được tính lại bằng phiên bản bộ quy tắc Nhóm đã ghi lúc tiếp nhận

**Given** Nhóm đã có Nhiệm vụ
**When** tôi sửa Loại phản ánh
**Then** không Nhiệm vụ nào bị đổi, và Người gửi không nhận thông báo vì trạng thái phản ánh không đổi

**Given** request sửa loại
**When** Loại phản ánh không tồn tại hoặc đang ẩn
**Then** backend trả 400
**And** Nhóm ở Completed hoặc Closed trả 409 với mã `INVALID_STATE`

**Given** Cán bộ phường không phụ trách Nhóm của Phản ánh
**When** gọi route trên
**Then** backend trả 404
**And** `WARD_LEADER` gọi nhận 403

**Yêu cầu:** FR-58, FR-60, FR-35; AD-4, AD-7, AD-18. Cần: Story 12.3; Epic 4 (`changeCategory`); Epic 5.
**Đã chốt 22/11/2026** (AD-4, bảng "Lệnh theo vai trò"): Cán bộ phụ trách sửa khi Nhóm ở Received hoặc In Progress; Admin không sửa sau khi đã chuyển Nhóm. Route này đặt ở `modules/intake`, cùng module với route của Admin (AD-4 quy tắc 5; giả định M16).

### Story 12.8: Đóng Nhóm ngoài thẩm quyền và báo Người gửi

Là Admin hoặc Cán bộ phụ trách,
tôi muốn đóng một Nhóm không thuộc thẩm quyền phường kèm ghi chú,
để Người gửi biết phản ánh không do phường xử lý và nên liên hệ đâu.

**Acceptance Criteria:**

**Given** một Nhóm ở Submitted trong Hàng chờ
**When** Admin đóng Nhóm với lý do "Ngoài thẩm quyền" và một ghi chú tùy chọn (`closeOutOfJurisdiction`, `POST /api/v1/admin/groups/:id/close-out-of-jurisdiction`)
**Then** Nhóm sang Closed, mọi Phản ánh của Nhóm mang trạng thái Closed, và Nhóm rời Hàng chờ
**And** mỗi Người gửi trong Nhóm nhận đúng một thông báo Closed kèm ghi chú
**And** `settleGroup` ghi Mốc đã trả lời công dân
**And** lịch sử ghi người đóng, thời điểm và lý do "Ngoài thẩm quyền"
**And** các Đề xuất gom còn chờ có Nhóm này là nguồn hoặc đích bị hủy

**Given** một Nhóm ở Received hoặc In Progress tôi phụ trách, không có Nhiệm vụ đang mở
**When** tôi đóng Nhóm trên web (`POST /api/v1/officer/groups/:id/close-out-of-jurisdiction`)
**Then** kết quả giống tiêu chí trên
**And** Yêu cầu bổ sung của các Phản ánh trong Nhóm hết mở theo vị từ của Epic 5 khi Nhóm sang Closed: Người gửi không còn trả lời được (dùng lại test của Epic 5, không thêm logic mới)

**Given** Nhóm còn Nhiệm vụ đang mở, kể cả Nhiệm vụ ở Declined chưa xét hoặc Nhiệm vụ phối hợp ngoài hệ thống ở Assigned, Accepted
**When** Cán bộ phụ trách gọi lệnh đóng
**Then** backend trả 409 với mã `OPEN_TASKS_EXIST` và Nhóm không đổi
**And** trên web nút đóng bị khóa, kèm lý do: phải thu hồi Nhiệm vụ hoặc xét xong lý do từ chối trước

**Given** lệnh đóng
**When** Admin gọi trên Nhóm đã Received hoặc In Progress
**Then** backend trả 409 với mã `INVALID_STATE` (AD-4 quy tắc 3)
**And** Cán bộ phường gọi trên Nhóm còn ở Submitted hoặc Nhóm không do mình phụ trách nhận 404
**And** `WARD_LEADER` gọi nhận 403
**And** gọi trên Nhóm đã Completed hoặc Closed trả 409 với mã `INVALID_STATE`

**Given** một Nhóm đã Closed
**When** có lệnh gộp Phản ánh vào Nhóm, giao Nhiệm vụ, hoặc bất kỳ lệnh đổi trạng thái nào trên Nhóm
**Then** backend trả 409 với mã `INVALID_STATE`: Closed là trạng thái kết thúc, không mở lại
**And** `applyAnalysis` không tạo Đề xuất gom vào Nhóm Closed

**Given** ghi chú khi đóng
**When** xem dữ liệu được lưu
**Then** ghi chú là chữ tự do, không bắt buộc; không có trường nào cho danh bạ cơ quan, số văn bản hay kết quả ở cấp trên

**Given** Người gửi mở phản ánh đã Closed của mình trong Mini App
**When** xem chi tiết
**Then** thấy dòng "Ngoài thẩm quyền của phường", ghi chú nếu có, và tổng đài 1022 của thành phố
**And** Người dân khác gọi GET phản ánh đó nhận 404

**Yêu cầu:** FR-56, FR-31, FR-32, FR-35, FR-62; AD-4, AD-7, AD-20. Việc từ chối đóng Nhóm nguy hại nằm ở Story 12.14. Cần: Epic 4 (Hàng chờ), Epic 5, Epic 6 (Nhiệm vụ đang mở), Story 7.5, Story 8.6 (`settleGroup` và cột `citizenAnsweredAt`), Story 9.2 (màn hình tra cứu FR-31 trong Mini App). Làm ở đợt 5, sau Story 8.6. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9.

### Story 12.9: Cán bộ phòng ban báo chất thải nguy hại từ hiện trường

Là Cán bộ phòng ban đang ở hiện trường,
tôi muốn báo ngay khi thấy dấu hiệu chất thải nguy hại, kèm ảnh,
để việc xử lý dừng lại và không ai phải tự dọn.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở Assigned, Accepted hoặc Returned mà tôi là Người nhận, và Nhóm chưa có Cờ
**When** tôi bấm "Báo chất thải nguy hại" trên app mobile, chụp ít nhất một ảnh trong app, nhập ghi chú và gửi (`raiseHazard`, `POST /api/v1/assignee/tasks/:id/report-hazard`, có `Idempotency-Key`)
**Then** Nhóm có một dòng `hazard_flag` ở `PENDING` và một dòng `hazard_source` ghi nguồn Cán bộ phòng ban, người báo, Nhiệm vụ, ghi chú, ảnh và thời điểm; hai bảng do `core/lifecycle` ghi
**And** mọi Nhiệm vụ của Đơn vị `IN_SYSTEM` trong Nhóm đang ở Assigned, Accepted, Submitted hoặc Returned sang On Hold, và trạng thái trước khi tạm dừng được lưu trên Nhiệm vụ
**And** Hạn chót của các Nhiệm vụ đó không đổi
**And** Nhiệm vụ ở Declined chưa xét và Nhiệm vụ phối hợp ngoài hệ thống giữ nguyên trạng thái

**Given** lệnh trên chạy xong
**When** xem thông báo và lịch sử
**Then** Người nhận của từng Nhiệm vụ vừa sang On Hold nhận một dòng thông báo loại "Nhiệm vụ chuyển On Hold" (`TASK_ON_HOLD`), đẩy qua FCM với mức ưu tiên cao và tiêu đề an toàn cố định; nội dung: dừng xử lý, không tiếp xúc chất thải, rời hiện trường
**And** mỗi Người đi cùng của lần nộp gần nhất (Story 8.8) của Nhiệm vụ đó nhận một dòng `TASK_ON_HOLD_COMPANION`, cùng mức ưu tiên cao, tiêu đề và nội dung
**And** bấm vào thông báo `TASK_ON_HOLD_COMPANION` (thông báo đẩy hay mục trong danh sách) thì app mở nội dung thông báo, không mở Nhiệm vụ
**And** Người gửi không nhận thông báo nào
**And** lịch sử ghi Cờ sang Chờ xác nhận kèm nguồn, và từng Nhiệm vụ sang On Hold, với tác nhân là người báo
**And** Gợi ý phân luồng của Nhóm được tính lại

**Given** người báo là Người nhận và Nhiệm vụ chưa có Mốc đã đọc
**When** lệnh chạy
**Then** Mốc đã đọc được ghi tại thời điểm đó

**Given** request báo chất thải nguy hại
**When** không có ảnh, không có ghi chú, hoặc có ảnh không mang nguồn `CAMERA`
**Then** backend trả 400 và không tạo Cờ
**And** `uploadId` đã bị dọn trả mã `UPLOAD_EXPIRED`

**Given** lệnh đã chạy thành công một lần
**When** app gửi lại với cùng `Idempotency-Key` và cùng nội dung
**Then** backend trả kết quả của lần đầu và không thêm `hazard_source`
**And** cùng khóa nhưng khác nội dung trả 409 với mã `IDEMPOTENCY_KEY_REUSED`

**Given** Nhóm có Cờ ở Đã gỡ hoặc Đã xử lý
**When** một Cán bộ phòng ban báo chất thải nguy hại
**Then** chính dòng `hazard_flag` đó trở về `PENDING` và có thêm một `hazard_source`; chỉ mục duy nhất bảo đảm mỗi Nhóm một Cờ
**And** khi `raiseHazard` chạy trên Nhóm có Cờ đang `PENDING` hoặc `CONFIRMED`, lệnh chỉ thêm `hazard_source`, không đổi trạng thái Cờ và không đổi Nhiệm vụ nào

**Given** route báo chất thải nguy hại
**When** Nhiệm vụ ở Submitted, Declined, Approved, Cancelled hoặc On Hold
**Then** backend trả 409 với mã `INVALID_STATE`
**And** người gọi không phải Người nhận của Nhiệm vụ, kể cả Người đi cùng, nhận 404

**Given** chi tiết Nhiệm vụ trên app mobile
**When** Nhiệm vụ ở Assigned, Accepted hoặc Returned
**Then** nút "Báo chất thải nguy hại" chỉ hiện cho Người nhận
**And** khi gửi thất bại vì mất mạng, app báo lỗi và cho gửi lại với cùng khóa

**Yêu cầu:** FR-51 (nguồn 2), FR-53, FR-33, FR-24 (thông báo cho Người đi cùng), FR-42, FR-62, FR-35; AD-7, AD-8, AD-10, AD-14, AD-19, AD-20. Story này tạo bằng Flyway bảng `hazard_flag` (Nhóm, trạng thái, thời điểm; chỉ mục duy nhất một Cờ mỗi Nhóm) và `hazard_source` (nguồn, người báo, Nhiệm vụ, ghi chú, ảnh, thời điểm), thêm vào `task` cột trạng thái trước khi tạm dừng, và thêm trạng thái On Hold vào bảng chuyển của `task` (Epic 6 chưa có). Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.3; Story 0.11 (khung thông báo, FCM); Story 0.14 (app mobile nhận push); Epic 6; Epic 7 (màn hình chi tiết Nhiệm vụ trên app mobile); Story 8.8 cho nhánh Người đi cùng (bỏ theo khi cắt bước 4).

### Story 12.10: Nhiệm vụ On Hold bị khóa thao tác và hiện cảnh báo dừng xử lý

Là Cán bộ phòng ban,
tôi muốn thấy rõ Nhiệm vụ của mình đang tạm dừng và không thao tác tiếp được,
để tôi rời hiện trường và không chạm vào chất thải.

**Acceptance Criteria:**

**Given** một Nhiệm vụ ở On Hold
**When** Người nhận gọi `acceptTask`, `declineTask` hoặc `submitEvidence`
**Then** backend trả 409 với mã `INVALID_STATE` và Nhiệm vụ không đổi
**And** lỗi của `submitEvidence` không được ghi vào `idempotency_key`, nên lần gửi sau dùng lại được cùng khóa (AD-19)

**Given** một Nhiệm vụ ở On Hold
**When** Cán bộ phường gọi `approveTask` hoặc `returnTask`
**Then** backend trả 409 với mã `INVALID_STATE`
**And** trên web, dòng Nhiệm vụ hiện trạng thái On Hold kèm lý do "Tạm dừng do Cờ nguy hại", không có nút duyệt hay trả lại

**Given** một Nhiệm vụ ở On Hold, kể cả Nhiệm vụ đã ở Submitted trước khi tạm dừng
**When** Cán bộ phường thu hồi kèm lý do (`cancelTask`)
**Then** Nhiệm vụ sang Cancelled (FR-43)
**And** story này thêm On Hold vào tập trạng thái nguồn của `cancelTask` (Story 6.3 chỉ có Assigned, Accepted, Returned); Nhiệm vụ Submitted không On Hold vẫn trả 409 "Phải Nghiệm thu trước"
**And** Người nhận nhận thông báo thu hồi kèm lý do
**And** lệnh gọi `settleGroup` khi đó là Nhiệm vụ mở cuối cùng
**And** chuyển On Hold sang Cancelled này cũng là chuyển mà Story 12.15 dùng khi xác nhận Cờ (thu hồi tự động)

**Given** Người nhận mở một Nhiệm vụ ở On Hold trên app mobile
**When** xem chi tiết
**Then** màn hình hiện cảnh báo đỏ "Dừng xử lý, không tiếp xúc chất thải"
**And** không có nút chấp nhận, từ chối, nộp Minh chứng hay "Báo chất thải nguy hại"
**And** bấm vào thông báo "Nhiệm vụ chuyển On Hold" mở thẳng tới Nhiệm vụ này

**Given** Nhiệm vụ ở On Hold thuộc Lĩnh vực thí điểm
**When** Người nhận xem chi tiết trên app mobile
**Then** cảnh báo đỏ có thêm câu "Gọi ngay cho đơn vị đang dọn để dừng lại"
**And** khi đã có Story 9.15 và cấu hình có số, dải đỏ có thêm nút "Gọi Công ty môi trường"; gọi từ đây thì app không hỏi "Đã báo được chưa?" và không ghi mốc

**Given** hàng đợi gửi lại của app mobile còn bản nháp Minh chứng của một Nhiệm vụ đã sang On Hold hoặc Cancelled
**When** hàng đợi gửi bản nháp và nhận 409
**Then** app báo lý do, giữ bản nháp và không tự gửi lại

**Given** một Nhiệm vụ ở On Hold đã qua Hạn chót
**When** xem danh sách Nhiệm vụ của Cán bộ phường trên web và của Cán bộ phòng ban trên app mobile
**Then** Nhiệm vụ không mang nhãn quá hạn (FR-53: Hạn chót ngừng tính, không nhắc, không quá hạn)

**Yêu cầu:** FR-53, FR-42, FR-43, FR-33, FR-64 (nút gọi trên dải đỏ); AD-19. Trạng thái On Hold do Epic 12 thêm vào bảng chuyển của `cancelTask`. Cần: Story 12.9; Story 6.3 (`cancelTask`); Epic 7 (`acceptTask`, `declineTask`); Epic 8 (`submitEvidence`, `approveTask`, `returnTask`); Story 9.15 cho nút gọi (Cắt-4; khi cắt thì dải đỏ chỉ giữ câu "Gọi ngay…").

### Story 12.11: Cảnh báo đỏ trên web cho Admin và Cán bộ phụ trách

Là Admin hoặc Cán bộ phụ trách,
tôi muốn thấy một dải đỏ trên mọi trang web khi có Cờ nguy hại Chờ xác nhận,
để tôi xử lý Cờ trước mọi việc khác.

**Acceptance Criteria:**

**Given** một Nhóm có Cờ ở Chờ xác nhận
**When** một Admin không bị khóa mở bất kỳ trang nào của web
**Then** vùng Cảnh báo đỏ của vỏ web hiện một dải đỏ cố định, mỗi Cờ một mục: nguồn, Loại phản ánh, địa chỉ, thời gian từ lúc gắn Cờ, và nút mở Nhóm
**And** dữ liệu lấy từ `GET /api/v1/admin/hazard-alerts`, trả mọi Cờ `PENDING` của toàn phường

**Given** Cán bộ phường đang mở web
**When** web gọi `GET /api/v1/officer/hazard-alerts`
**Then** chỉ có Cờ `PENDING` của các Nhóm mà người gọi là `ownerOfficer`
**And** Cờ trên Nhóm còn ở Submitted, chưa có Cán bộ phụ trách, chỉ Admin thấy
**And** sau khi Admin chuyển lại quyền phụ trách, dải hiện cho Cán bộ phụ trách mới và mất ở Cán bộ phụ trách cũ

**Given** Cảnh báo đỏ không phải dòng thông báo
**When** web hỏi định kỳ danh sách trên, theo chu kỳ lấy từ `/config`
**Then** người đăng nhập sau thời điểm gắn Cờ vẫn thấy dải
**And** không có dòng `notification` nào được chèn cho Cảnh báo đỏ
**And** dải không có nút đóng hay "đã đọc"; mục của một Cờ chỉ mất khi Cờ rời `PENDING`, ở lần hỏi kế tiếp

**Given** một Nhóm đã bị gộp đi (trạng thái `MERGED`)
**When** web hỏi danh sách
**Then** Cờ của Nhóm đó không có trong danh sách

**Given** tài khoản `WARD_LEADER`
**When** gọi `GET /api/v1/officer/hazard-alerts`
**Then** backend trả 403, và web không hiện dải cho Lãnh đạo
**And** `RESIDENT` và `TASK_ASSIGNEE` không gọi được hai route này

**Given** hai route là GET
**When** chạy test GET cố ghi DB
**Then** không có lệnh ghi nào; ảnh trong dải (nếu có) là URL có chữ ký cấp sau khi qua phạm vi dòng

**Yêu cầu:** FR-51, FR-34, FR-61; AD-2, AD-3, AD-10. Cần: Story 12.9.
**Cần chốt:** Chu kỳ hỏi mặc định của web. PRD và kiến trúc không nêu giá trị; story để là một setting, client lấy qua `/config`.

### Story 12.12: Cờ nguy hại từ nhãn của AI Module

Là Admin,
tôi muốn hệ thống tự gắn Cờ Chờ xác nhận khi AI Module thấy dấu hiệu chất thải nguy hại hoặc chất thải y tế trong ảnh,
để tôi được cảnh báo trước khi ai đó được giao đi dọn.

**Acceptance Criteria:**

**Given** kết quả phân tích của một Phản ánh thuộc Lĩnh vực thí điểm có ảnh mang nhãn "nguy hại" hoặc "y tế", và Nhóm hiện tại của Phản ánh đang mở, chưa có Cờ
**When** `applyAnalysis` chạy
**Then** trong cùng giao dịch, Nhóm có Cờ `PENDING` và một `hazard_source` ghi nguồn AI, Phản ánh, các ảnh có nhãn, nhãn và độ tin cậy
**And** lịch sử ghi sự kiện với tác nhân `AI`
**And** Gợi ý phân luồng của Nhóm được tính lại

**Given** kết quả AI đến sau khi Nhóm đã Received hoặc In Progress và Nhóm có Nhiệm vụ đang mở
**When** `applyAnalysis` tạo Cờ
**Then** các Nhiệm vụ sang On Hold; Người nhận và Người đi cùng được báo như Story 12.9

**Given** Nhóm hiện tại của Phản ánh ở Completed, Closed hoặc Rejected
**When** `applyAnalysis` chạy với nhãn "nguy hại" hoặc "y tế"
**Then** không có Cờ nào được tạo hay đổi (AD-12)

**Given** Nhóm có Cờ ở `PENDING` hoặc `CONFIRMED`
**When** `applyAnalysis` của một Phản ánh khác trong Nhóm mang nhãn
**Then** lệnh chỉ thêm `hazard_source`
**And** nếu Cờ ở Đã gỡ hoặc Đã xử lý thì Cờ trở về `PENDING`
**And** một lần phân tích chỉ tạo nguồn một lần

**Given** AI Module lỗi, hoặc kết quả không có nhãn "nguy hại", "y tế"
**When** Phản ánh vào Hàng chờ
**Then** không có Cờ tự động
**And** không bước nào của AI tự xác nhận Cờ, tự gỡ Cờ, hay từ chối Phản ánh

**Given** một Cờ `PENDING` có nguồn AI
**When** Admin hoặc Cán bộ phụ trách xem Cảnh báo đỏ
**Then** mục của Cờ hiện thêm nhãn, ảnh có nhãn và độ tin cậy
**And** nếu Nhóm là nguồn của một Đề xuất gom chờ duyệt, mục hiện Đề xuất gom đó và các Nhiệm vụ đang mở của Nhóm đích

**Given** dữ liệu để đo SM-C5 và SM-R5
**When** đọc DB
**Then** nhãn của AI (ở `image_ai_result` và `hazard_source`) và quyết định xác nhận hay gỡ của người (ở `hazard_flag`) nằm ở cột riêng, không ghi đè nhau

**Yêu cầu:** FR-51 (nguồn 1), FR-50, FR-12, FR-35, FR-38; AD-9, AD-12. Cần: Story 12.9, Story 12.11; Epic 3 (`applyAnalysis`, `image_ai_result`).

### Story 12.13: Ghim Nhóm có Cờ đầu Hàng chờ và danh sách Nhóm nguy hại

Là Admin hoặc Cán bộ phường,
tôi muốn Nhóm có Cờ Chờ xác nhận luôn đứng đầu Hàng chờ và có một danh sách riêng các Nhóm nguy hại,
để không Nhóm nguy hại nào bị lẫn trong danh sách thường.

**Acceptance Criteria:**

**Given** Hàng chờ có Nhóm mang Cờ `PENDING`
**When** Admin mở Hàng chờ với bất kỳ thứ tự sắp và bộ lọc nào
**Then** các Nhóm đó đứng đầu danh sách với nhãn đỏ, kể cả khi bộ lọc không khớp chúng
**And** giữa các Nhóm được ghim, Nhóm có thời điểm gắn Cờ cũ nhất đứng trước
**And** khi Cờ sang Đã xác nhận hoặc Đã gỡ, Nhóm không còn được ghim
**And** khi Hàng chờ đã chia khu theo trạng thái (Story 4.10), các Nhóm được ghim nằm trên mọi khu, không thuộc khu nào, và vẫn hiện khi các khu đang thu gọn (quyết định 53 ngày 23/12/2026)

**Given** Admin mở danh sách Nhóm nguy hại (`GET /api/v1/admin/hazard-groups`)
**When** backend trả danh sách
**Then** có mọi Nhóm có Cờ ở Chờ xác nhận hoặc Đã xác nhận, dù Nhóm ở trạng thái nào
**And** Cờ Chờ xác nhận đứng trước, rồi theo thời điểm gắn Cờ cũ nhất
**And** mỗi dòng có trạng thái Cờ, nguồn, trạng thái Nhóm, Loại phản ánh, địa chỉ, Cán bộ phụ trách, thời điểm gắn Cờ; danh sách trả dạng `PageResult`
**And** Nhóm có Cờ ở Đã gỡ hoặc Đã xử lý, và Nhóm `MERGED`, không có trong danh sách

**Given** Cán bộ phường mở danh sách Nhóm nguy hại (`GET /api/v1/officer/hazard-groups`)
**When** backend trả danh sách
**Then** chỉ có Nhóm mà người gọi là Cán bộ phụ trách, cùng thứ tự và cùng cột như trên (FR-13)

**Given** Cán bộ phường A
**When** mở chi tiết một Nhóm nguy hại do Cán bộ phường B phụ trách bằng id
**Then** backend trả 404
**And** danh sách không trả nội dung của Phản ánh đang ẩn

**Given** tài khoản `WARD_LEADER`
**When** gọi `GET /api/v1/officer/hazard-groups`
**Then** nhận danh sách toàn phường, cùng thứ tự và cùng cột như trên
**And** story này làm truy vấn và hai route cho cả Admin, Cán bộ phường và Lãnh đạo; màn hình của Lãnh đạo (chỉ xem, Story 9.12) dùng lại route này

**Yêu cầu:** FR-13, FR-51, FR-61; AD-2; `chot-2026-10-29.md` quyết định 53. Truy vấn đặt ở `modules/intake` theo AD-2 quy tắc 8. Cần: Story 12.9; Epic 4 (Hàng chờ; chia khu ở Story 4.10 hoặc 4.11).
**Đã chốt 22/11/2026:** AD-2 quy tắc 8 đã sửa theo FR-13: `GET /officer/hazard-groups` mở cho `WARD_OFFICER` (chỉ Nhóm mình phụ trách) và `WARD_LEADER` (toàn phường), khớp các tiêu chí ở trên; `GET /officer/queue` vẫn chỉ cho `WARD_LEADER` (file chốt, quyết định 35). Story 9.12 không có tiêu chí 403 nào cho Cán bộ phường ở route này, nên không phải sửa.

### Story 12.14: Khóa thao tác khi Nhóm có Cờ nguy hại

Là Cán bộ phường,
tôi muốn hệ thống chặn mọi thao tác đưa cán bộ đi dọn hoặc làm mất dấu vết khi Nhóm có Cờ nguy hại,
để không ai vượt được khóa mà không xác nhận hay gỡ Cờ.

**Acceptance Criteria:**

**Given** một Nhóm có Cờ ở Chờ xác nhận hoặc Đã xác nhận
**When** Cán bộ phụ trách giao hoặc giao lại Nhiệm vụ cho một Đơn vị `IN_SYSTEM` (`assignTask`, cho cả FR-23, FR-25)
**Then** backend trả 409 với mã `HAZARD_LOCKED` và không tạo Nhiệm vụ
**And** trên web nút giao bị khóa và hiện lý do "Có dấu hiệu chất thải nguy hại: phường phối hợp Đơn vị có chức năng, cán bộ không tự dọn"

**Given** Nhóm nguy hại có một Nhiệm vụ ở Declined chưa xét
**When** Cán bộ phụ trách chọn "không chấp nhận" lý do từ chối (`reviewDecline`)
**Then** backend trả 409 với mã `HAZARD_LOCKED` và Nhiệm vụ giữ Declined
**And** "chấp nhận" lý do vẫn làm được: Nhiệm vụ đóng, giữ Declined
**And** trên web nút "không chấp nhận" bị khóa kèm lý do

**Given** một Nhóm ở Submitted có Cờ Chờ xác nhận
**When** Admin từ chối một Phản ánh của Nhóm (`rejectReport`)
**Then** backend trả 409 với mã `HAZARD_LOCKED` và Phản ánh không đổi
**And** trên web nút từ chối bị khóa kèm lý do: phải xác nhận hoặc gỡ Cờ trước

**Given** một Nhóm có Cờ Chờ xác nhận và một Ảnh bị gắn cờ mang nhãn "nguy hại" hoặc "y tế"
**When** Admin chọn loại ảnh đó (`decideFlaggedImage`)
**Then** backend trả 409 với mã `HAZARD_LOCKED`
**And** chọn giữ ảnh đó vẫn làm được; ảnh không mang hai nhãn trên vẫn loại được

**Given** một Nhóm nguy hại không có Nhiệm vụ đang mở
**When** Admin hoặc Cán bộ phụ trách gọi `closeOutOfJurisdiction`
**Then** backend trả 409 với mã `HAZARD_LOCKED` và Nhóm không sang Closed

**Given** một Nhóm nguy hại mà mọi Nhiệm vụ đã Approved hoặc đóng (ví dụ vừa ghi kết quả cho Nhiệm vụ phối hợp ngoài hệ thống)
**When** `settleGroup` chạy
**Then** Nhóm không sang Completed

**Given** Cờ của Nhóm vừa sang Đã gỡ hoặc Đã xử lý
**When** gọi lại các lệnh trên
**Then** các lệnh chạy theo quy tắc thường
**And** khi Cờ còn ở Chờ xác nhận hoặc Đã xác nhận, không tham số nào và không vai trò nào bỏ qua được kiểm tra; `ADMIN` gọi giao Nhiệm vụ vẫn nhận 403

**Yêu cầu:** FR-53, FR-23, FR-25, FR-28, FR-17, FR-15, FR-56, FR-30; AD-7 (quy tắc 3: mỗi điều kiện một test từ chối). Tiêu chí về Ảnh bị gắn cờ bỏ theo nếu nhóm cắt bước 2. Cần: Story 12.8, Story 12.9; Epic 4 (`rejectReport`, `decideFlaggedImage`); Epic 6 (`assignTask`); Epic 7 (`reviewDecline`); Epic 3 cho nhãn của ảnh.
**Cần chốt:** (1) Khóa giao việc có áp cho Đơn vị `EXTERNAL` không? FR-53 gọi là "khóa giao việc nội bộ" và chỉ dẫn FR-23, FR-25; story không khóa việc giao Nhiệm vụ phối hợp ngoài hệ thống. (2) Quy tắc mặc định "Cờ nguy hại sang Trạm Y tế" gợi ý một Đơn vị `IN_SYSTEM` đúng lúc khóa giao việc đang đóng. Story vẫn hiện gợi ý nhưng không giao được; cần phường hoặc nhóm chốt chế độ của Trạm Y tế hoặc bỏ quy tắc này.

### Story 12.15: Xác nhận Cờ nguy hại

Là Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách (với Nhóm đã chuyển),
tôi muốn xác nhận một Cờ đang Chờ xác nhận,
để Nhiệm vụ đang tạm dừng được thu hồi và Người gửi được cảnh báo.

**Acceptance Criteria:**

**Given** một Nhóm ở Received hoặc In Progress tôi phụ trách, có Cờ `PENDING`, có Nhiệm vụ On Hold, và không có Đề xuất gom chờ duyệt
**When** tôi bấm xác nhận Cờ trên web (`confirmHazard`, `POST /api/v1/officer/groups/:id/confirm-hazard`)
**Then** Cờ sang `CONFIRMED`, lưu người xác nhận và thời điểm
**And** mọi Nhiệm vụ On Hold của Nhóm sang Cancelled với lý do "Phát hiện chất thải nguy hại", người thao tác ghi là tôi
**And** việc chuyển On Hold sang Cancelled dùng bước nội bộ thu hồi Nhiệm vụ của `core/lifecycle`, là bước mà `cancelTask` (Story 6.3, mở rộng ở Story 12.10) cũng gọi; `confirmHazard` không gọi lệnh `cancelTask` (AD-7 quy tắc 9)
**And** Nhiệm vụ ở Declined chưa xét và Nhiệm vụ phối hợp ngoài hệ thống giữ nguyên
**And** `settleGroup` chuyển Nhóm ở Received sang In Progress

**Given** lệnh xác nhận chạy xong
**When** xem thông báo và lịch sử
**Then** mỗi Người gửi trong Nhóm nhận đúng một thông báo loại "Cờ nguy hại Đã xác nhận", kèm lời khuyên an toàn
**And** nếu Nhóm vừa từ Received sang In Progress, mỗi Người gửi nhận thêm đúng một thông báo đổi trạng thái In Progress (loại khác loại Cờ, nên là dòng thứ hai, không phải thứ ba)
**And** Người nhận của từng Nhiệm vụ bị thu hồi nhận một thông báo thu hồi kèm lý do
**And** lịch sử ghi Cờ sang Đã xác nhận kèm người xác nhận, và từng Nhiệm vụ sang Cancelled; các dòng `hazard_source` không bị sửa
**And** mục của Cờ mất khỏi Cảnh báo đỏ ở lần hỏi kế tiếp, và Gợi ý phân luồng được tính lại

**Given** một Nhóm ở Submitted có Cờ `PENDING` và không có Đề xuất gom chờ duyệt
**When** Admin xác nhận Cờ và chọn một Cán bộ phường không bị khóa làm Cán bộ phụ trách (`POST /api/v1/admin/groups/:id/confirm-hazard`, trường `ownerOfficer`)
**Then** trong cùng giao dịch, Nhóm được tiếp nhận trước bằng bước `receiveStep` của Story 4.3 (AD-7 quy tắc 9), với mọi điều kiện và hệ quả của bước đó: Submitted sang Received, ghi Cán bộ phụ trách và phiên bản bộ quy tắc, Cán bộ phụ trách nhận thông báo có Nhóm mới
**And** rồi Cờ sang `CONFIRMED` và Nhóm sang In Progress
**And** theo AD-10 một lần chạy lệnh sinh nhiều nhất một dòng cho mỗi cặp người nhận và loại: mỗi Người gửi nhận một thông báo đổi trạng thái mang trạng thái cuối (In Progress) và một thông báo "Cờ nguy hại Đã xác nhận", không có thông báo Received riêng
**And** Nhóm rời Hàng chờ và có trong danh sách Nhóm nguy hại của Cán bộ phụ trách

**Given** Admin xác nhận Cờ trên Nhóm ở Submitted
**When** request thiếu `ownerOfficer`, hoặc `ownerOfficer` không phải Cán bộ phường, hoặc đang bị khóa
**Then** backend trả 400; Nhóm, Cờ và Hàng chờ không đổi (test từ chối của AD-4 quy tắc 2)

**Given** Nhóm có Cờ `PENDING` và là nguồn hoặc đích của một Đề xuất gom chờ duyệt
**When** Admin hoặc Cán bộ phụ trách gọi xác nhận
**Then** backend trả 409 với mã `MERGE_PROPOSAL_PENDING`
**And** trên web nút xác nhận bị khóa, kèm lý do: Admin phải xác nhận hoặc bác Đề xuất gom trước
**And** sau khi Admin quyết định Đề xuất gom, nút mở lại

**Given** lệnh xác nhận
**When** Nhóm không có Cờ, hoặc Cờ không ở `PENDING`
**Then** backend trả 409 với mã `INVALID_STATE`
**And** Admin gọi trên Nhóm đã Received hoặc In Progress nhận 409 với mã `INVALID_STATE` (AD-4 quy tắc 3)
**And** Cán bộ phường gọi trên Nhóm không do mình phụ trách, hoặc Nhóm còn ở Submitted, nhận 404
**And** `WARD_LEADER` gọi nhận 403

**Yêu cầu:** FR-52, FR-51, FR-43, FR-32, FR-33, FR-35, FR-38, FR-16; AD-4 (quy tắc 2), AD-7, AD-10. Use case đặt ở `modules/hazard`. Story này thêm cột người xác nhận và thời điểm xác nhận vào `hazard_flag`. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.9; Story 12.10 (`cancelTask` từ On Hold); Epic 4 (`receiveGroup`, Đề xuất gom); Epic 6 (`cancelTask`).
**Cần chốt:** (1) Admin xác nhận trên Nhóm ở Submitted: theo chữ của FR-52 và bảng Cờ ở §4.1, Nhóm đi Submitted, Received rồi In Progress trong một thao tác; chữ của FR-52 có thể hiểu là Người gửi nhận ba thông báo (Received, In Progress, Cờ Đã xác nhận), còn UJ-9 chỉ ghi "Nhóm được tiếp nhận". Story theo AD-10 (một dòng cho mỗi cặp người nhận và loại mỗi lần chạy lệnh): hai thông báo, trạng thái cuối In Progress và Cờ Đã xác nhận. (2) Khóa do Đề xuất gom chờ duyệt áp khi Nhóm là nguồn, hay cả khi là đích? Story khóa cả hai theo chữ của FR-52.

### Story 12.16: Gắn Cờ nguy hại bằng tay

Là Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách (với Nhóm đã chuyển),
tôi muốn tự gắn Cờ nguy hại cho một Nhóm kèm lý do,
để xử lý được trường hợp AI không phát hiện hoặc AI Module đang lỗi.

**Acceptance Criteria:**

**Given** một Nhóm ở Received hoặc In Progress tôi phụ trách, không có Cờ hoặc Cờ ở Đã gỡ, Đã xử lý, và có Nhiệm vụ ở Accepted và ở Submitted
**When** tôi gắn Cờ trên web kèm lý do (`raiseHazard` nguồn gắn tay, `POST /api/v1/officer/groups/:id/raise-hazard`)
**Then** lệnh tạo Cờ `PENDING` kèm một `hazard_source` gắn tay rồi xác nhận ngay trong cùng lệnh; Cờ kết thúc ở `CONFIRMED`
**And** các Nhiệm vụ đi qua On Hold rồi sang Cancelled với lý do "Phát hiện chất thải nguy hại"; lịch sử ghi cả hai bước của Cờ và của từng Nhiệm vụ
**And** mọi hệ quả khác giống Story 12.15: Nhóm ở Received sang In Progress, Người gửi được báo, Người nhận nhận thông báo thu hồi
**And** Người nhận và Người đi cùng được báo "Nhiệm vụ chuyển On Hold" như Story 12.9, với mức ưu tiên cao
**And** Cảnh báo đỏ không bật, vì Cờ không dừng ở Chờ xác nhận
**And** Gợi ý phân luồng của Nhóm được tính lại

**Given** một Nhóm ở Submitted
**When** Admin gắn Cờ kèm lý do và chọn Cán bộ phụ trách (`POST /api/v1/admin/groups/:id/raise-hazard`, trường `ownerOfficer`)
**Then** Nhóm được tiếp nhận trước bằng `receiveStep` như Story 12.15, rồi Cờ sang `CONFIRMED`
**And** Người gửi nhận thông báo như Story 12.15: một thông báo đổi trạng thái mang trạng thái cuối và một thông báo Cờ Đã xác nhận
**And** Gợi ý phân luồng của Nhóm được tính lại
**And** thiếu `ownerOfficer` trả 400 và không gì đổi

**Given** request gắn Cờ tay
**When** thiếu lý do
**Then** backend trả 400

**Given** Nhóm có Cờ đang ở `PENDING` hoặc `CONFIRMED`
**When** lệnh gắn Cờ tay chạy
**Then** lệnh chỉ thêm một `hazard_source` gắn tay; trạng thái Cờ không đổi và Cờ `PENDING` không tự được xác nhận (FR-51)
**And** trên web nút "Gắn Cờ nguy hại" chỉ hiện khi Nhóm không là Nhóm nguy hại

**Given** Nhóm là nguồn hoặc đích của một Đề xuất gom chờ duyệt
**When** gọi gắn Cờ tay
**Then** backend trả 409 với mã `MERGE_PROPOSAL_PENDING`

**Given** lệnh gắn Cờ tay
**When** Admin gọi trên Nhóm đã Received hoặc In Progress
**Then** backend trả 409 với mã `INVALID_STATE` (AD-4 quy tắc 3)
**And** Cán bộ phường gọi trên Nhóm không do mình phụ trách, hoặc Nhóm còn ở Submitted, nhận 404
**And** gọi trên Nhóm đã Completed, Closed hoặc Rejected trả 409 với mã `INVALID_STATE`
**And** `WARD_LEADER` gọi nhận 403

**Given** Phản ánh của Nhóm đang mang nhãn "đang phân tích" hoặc "chưa phân tích"
**When** Admin hoặc Cán bộ phụ trách gắn Cờ tay
**Then** thao tác chạy bình thường (FR-12)

**Yêu cầu:** FR-51 (nguồn 3), FR-52, FR-12, FR-43, FR-35; AD-4 (quy tắc 2), AD-7. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.15.
**Cần chốt:** FR-52 chỉ ghi nút xác nhận và nút gỡ bị khóa khi còn Đề xuất gom chờ duyệt. Gắn Cờ tay gồm cả bước xác nhận (và tiếp nhận, nếu Nhóm ở Submitted), nên story khóa luôn thao tác này. Cần nhóm xác nhận.

### Story 12.17: Gỡ Cờ đang Chờ xác nhận

Là Admin (với Nhóm ở Submitted) hoặc Cán bộ phụ trách (với Nhóm đã chuyển),
tôi muốn gỡ một Cờ Chờ xác nhận khi kiểm tra thấy không có chất thải nguy hại,
để Nhóm và các Nhiệm vụ quay về luồng thường.

**Acceptance Criteria:**

**Given** Cờ `PENDING` mà mọi nguồn ghi từ lần gần nhất Cờ vào `PENDING` đều là AI Module hoặc gộp nhóm, và Nhóm không có Đề xuất gom chờ duyệt
**When** Admin (Nhóm ở Submitted, `POST /api/v1/admin/groups/:id/remove-hazard`) hoặc Cán bộ phụ trách (`POST /api/v1/officer/groups/:id/remove-hazard`) gỡ Cờ tại bàn, kèm lý do và ít nhất một ảnh có sẵn của Phản ánh trong Nhóm làm bằng chứng (`removeHazard`)
**Then** Cờ sang `REMOVED`, lưu người gỡ, thời điểm, lý do và ảnh bằng chứng
**And** mục của Cờ mất khỏi Cảnh báo đỏ, Nhóm hết được ghim ở Hàng chờ, và các khóa của Story 12.14 mở
**And** Người gửi không nhận thông báo nào
**And** lịch sử ghi sự kiện gỡ; các dòng `hazard_source` không bị sửa; Gợi ý phân luồng được tính lại

**Given** Cờ `PENDING` có ít nhất một nguồn không phải AI Module hay gộp nhóm (ví dụ Cán bộ phòng ban báo từ hiện trường)
**When** Cán bộ phụ trách gỡ Cờ
**Then** bắt buộc thêm ít nhất một ảnh mới chụp tại hiện trường, tải qua web với nguồn `WEB_CAPTURE`, có thời điểm và vị trí
**And** thiếu ảnh mới, hoặc ảnh không có vị trí, trả 400 và Cờ không đổi
**And** màn hình gỡ Cờ dùng được trên trình duyệt điện thoại (NFR-7)

**Given** Nhóm có Nhiệm vụ On Hold
**When** Cờ được gỡ
**Then** mỗi Nhiệm vụ trở lại đúng trạng thái trước khi tạm dừng (Assigned, Accepted, Submitted hoặc Returned)
**And** Người nhận nhận một thông báo ưu tiên cao rằng Nhiệm vụ đã trở lại
**And** Nhiệm vụ trở về Assigned được đặt lại `readClockStartedAt`
**And** lịch sử ghi từng Nhiệm vụ trở lại

**Given** một Nhiệm vụ On Hold đã qua Hạn chót
**When** Cán bộ phụ trách gỡ Cờ
**Then** bắt buộc đặt Hạn chót mới cho Nhiệm vụ đó trong cùng request; thiếu, hoặc Hạn chót mới ở quá khứ, trả 400 và không gì đổi
**And** Hạn chót mới được ghi lịch sử và có trong thông báo cho Người nhận
**And** việc này nằm trong `removeHazard`, không phụ thuộc chức năng đổi Hạn chót của FR-22
**And** Nhiệm vụ chưa qua Hạn chót giữ Hạn chót cũ

**Given** request gỡ Cờ
**When** thiếu lý do, hoặc ảnh bằng chứng có sẵn không thuộc Nhóm hay đã bị loại
**Then** backend trả 400

**Given** Nhóm là nguồn hoặc đích của một Đề xuất gom chờ duyệt
**When** gọi gỡ Cờ
**Then** backend trả 409 với mã `MERGE_PROPOSAL_PENDING`, và trên web nút gỡ bị khóa kèm lý do

**Given** lệnh gỡ Cờ
**When** Nhóm không có Cờ, hoặc Cờ ở Đã gỡ, Đã xử lý
**Then** backend trả 409 với mã `INVALID_STATE`
**And** Admin gọi trên Nhóm đã chuyển nhận 409 với mã `INVALID_STATE` (AD-4 quy tắc 3)
**And** Cán bộ phường gọi trên Nhóm không do mình phụ trách, hoặc Nhóm còn ở Submitted, nhận 404
**And** `WARD_LEADER` gọi nhận 403

**Yêu cầu:** FR-52, FR-53, FR-33, FR-40, FR-63, FR-35, FR-38; AD-7, AD-13, AD-14; NFR-7. Story này thêm vào `hazard_flag` các cột của việc gỡ (người gỡ, thời điểm, lý do, ảnh bằng chứng). Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.9; Story 12.14 (các khóa được mở).
**Cần chốt:** (1) Gỡ tại bàn có bắt buộc chọn ảnh có sẵn không? FR-52 ghi "chọn ảnh có sẵn của Phản ánh làm bằng chứng", UJ-9 chỉ ghi lý do; story bắt buộc ít nhất một ảnh. (2) Cờ `PENDING` có thêm nguồn gắn tay: FR-52 không nêu; story đòi ảnh mới như khi có nguồn Cán bộ phòng ban.

### Story 12.18: Gỡ Cờ Đã xác nhận

Là Cán bộ phụ trách,
tôi muốn gỡ một Cờ Đã xác nhận khi ra hiện trường thấy không có chất thải nguy hại,
để Nhóm quay về luồng thường và Người gửi được đính chính.

**Acceptance Criteria:**

**Given** một Nhóm tôi phụ trách có Cờ `CONFIRMED`
**When** tôi gỡ Cờ trên web kèm lý do và ít nhất một ảnh mới chụp tại hiện trường, nguồn `WEB_CAPTURE`, có thời điểm và vị trí (`removeHazard`)
**Then** Cờ sang `REMOVED`, lưu người gỡ, thời điểm, lý do và ảnh
**And** các Nhiệm vụ đã Cancelled khi xác nhận vẫn ở Cancelled
**And** khóa giao việc mở: tôi giao được Nhiệm vụ mới cho Nhóm
**And** lệnh gọi `settleGroup`, và Nhóm sang Completed khi đủ điều kiện chung của Story 8.6: không còn Nhiệm vụ đang mở, không còn Cờ ở Chờ xác nhận hay Đã xác nhận, và có ít nhất một Nhiệm vụ Approved (Nhiệm vụ đã Cancelled khi xác nhận không tính, nên Nhóm chỉ có Nhiệm vụ Cancelled giữ In Progress)
**And** lịch sử ghi sự kiện gỡ; Gợi ý phân luồng được tính lại

**Given** Cờ `CONFIRMED` vừa được gỡ
**When** xem thông báo
**Then** mỗi Người gửi trong Nhóm, là những người đã nhận cảnh báo lúc xác nhận hoặc lúc gộp, nhận đúng một thông báo đính chính

**Given** request gỡ Cờ `CONFIRMED`
**When** thiếu lý do, thiếu ảnh mới, hoặc chỉ gửi ảnh có sẵn của Phản ánh
**Then** backend trả 400 và Cờ không đổi

**Given** Cờ `CONFIRMED`
**When** `ADMIN` gọi gỡ
**Then** backend trả 403
**And** Cán bộ phường không phụ trách Nhóm nhận 404
**And** `WARD_LEADER` nhận 403

**Given** Cờ đã ở Đã gỡ
**When** có nguồn mới (AI Module, Cán bộ phòng ban, gộp nhóm hoặc gắn tay)
**Then** Cờ trở về Chờ xác nhận như với Nhóm chưa có Cờ (FR-51)

**Yêu cầu:** FR-52, FR-53, FR-32, FR-35; AD-7, AD-14; NFR-7. Màn hình dùng được trên trình duyệt điện thoại. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.15, Story 12.17; Story 8.6 (`settleGroup`).

### Story 12.19: Ghi Kết thúc xử lý nguy hại

Là Cán bộ phụ trách,
tôi muốn ghi Kết thúc xử lý nguy hại bằng ảnh hiện trường và một kết luận, sau khi phần chất thải nguy hại đã được thu gom ngoài hệ thống,
để Nhóm được hoàn thành hoặc quay lại luồng giao việc thường.

**Acceptance Criteria:**

**Given** một Nhóm tôi phụ trách có Cờ `CONFIRMED` và không còn Nhiệm vụ đang mở
**When** tôi ghi Kết thúc xử lý nguy hại trên web (`closeHazard`, `POST /api/v1/officer/groups/:id/close-hazard`) với ít nhất một ảnh hiện trường chụp trực tiếp (nguồn `WEB_CAPTURE`, có thời điểm và vị trí) và kết luận "hiện trường sạch"
**Then** Cờ sang `RESOLVED`; ảnh, kết luận, ghi chú (nếu có), người ghi và thời điểm lưu ở các trường `closure` của `hazard_flag`
**And** `settleGroup` chuyển Nhóm sang Completed, ghi Mốc đã trả lời công dân, kể cả khi Nhóm chưa có Nhiệm vụ nào Approved (FR-55; test cho nhánh này)
**And** Gợi ý phân luồng của Nhóm được tính lại
**And** mỗi Người gửi nhận đúng một thông báo Completed kèm ảnh kết thúc
**And** lịch sử ghi Kết thúc xử lý nguy hại kèm kết luận

**Given** Nhóm có Cờ `CONFIRMED` và còn Nhiệm vụ đang mở (Declined chưa xét hoặc Nhiệm vụ phối hợp ngoài hệ thống)
**When** tôi ghi kết luận "hiện trường sạch"
**Then** Cờ sang `RESOLVED` và Nhóm giữ In Progress
**And** Người gửi chưa nhận thông báo Completed
**And** khi Nhiệm vụ mở cuối cùng đóng, `settleGroup` chuyển Nhóm sang Completed mà không đòi Nhiệm vụ Approved

**Given** một Nhóm tôi phụ trách có Cờ `CONFIRMED`
**When** tôi ghi kết luận "còn chất thải thông thường"
**Then** Cờ sang `RESOLVED` và Nhóm giữ In Progress
**And** khóa giao việc mở: tôi giao được Nhiệm vụ dọn phần còn lại theo luồng thường
**And** Người gửi không nhận thông báo Completed
**And** `settleGroup` không đặt Completed ở chính lệnh này, dù Nhóm đã có Nhiệm vụ Approved từ trước; Nhóm chỉ sang Completed khi một Nhiệm vụ giao sau lần kết thúc này được Approved và không còn Nhiệm vụ mở (test cho nhánh này)

**Given** một Nhiệm vụ được giao sau khi ghi kết luận "còn chất thải thông thường", và Người nhận đã nộp Minh chứng
**When** Cán bộ phường mở màn hình Nghiệm thu của Nhiệm vụ đó
**Then** ảnh kết thúc xử lý nguy hại có trong phần ảnh trước, cạnh ảnh sau của Minh chứng (FR-30)

**Given** request ghi Kết thúc xử lý nguy hại
**When** thiếu ảnh, ảnh không phải chụp trực tiếp hoặc không có vị trí, hoặc kết luận không thuộc hai giá trị cho phép
**Then** backend trả 400 và Cờ không đổi
**And** ghi chú là tùy chọn; không có trường riêng cho biên bản, chứng từ hay tên đơn vị thu gom

**Given** lệnh `closeHazard`
**When** Cờ không ở `CONFIRMED`
**Then** backend trả 409 với mã `INVALID_STATE`
**And** `ADMIN` và `WARD_LEADER` gọi nhận 403
**And** Cán bộ phường không phụ trách Nhóm nhận 404

**Given** Cán bộ phường mở màn hình này trên trình duyệt điện thoại
**When** bấm chụp ảnh
**Then** trình duyệt mở camera qua `<input type="file" accept="image/*" capture>`, và vị trí lấy từ Geolocation của trình duyệt (NFR-7)

**Yêu cầu:** FR-55, FR-53, FR-30, FR-32, FR-35, FR-62; AD-2, AD-7, AD-14; NFR-7. Story này thêm vào `hazard_flag` các cột `closure` (ảnh, kết luận, ghi chú, người ghi, thời điểm) và mở rộng `settleGroup` của Story 8.6 theo FR-55 (nhánh Nhóm nguy hại, hai điểm nối mà Story 8.6 để lại), không đổi điều kiện chung của Story 8.6. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.15; Epic 8 (màn hình Nghiệm thu, `settleGroup`, Story 8.6).
**Cần chốt:** Kết luận "hiện trường sạch" khi Nhóm còn Nhiệm vụ đang mở: FR-55 chỉ nêu trường hợp không còn Nhiệm vụ đang mở. Story để Cờ sang Đã xử lý và Nhóm giữ In Progress, rồi sang Completed khi Nhiệm vụ mở cuối cùng đóng. Cần chốt cùng điều kiện Completed của Story 8.6, nơi đã khai quy tắc chung (không Nhiệm vụ mở, không Cờ nguy hại mở, có ít nhất một Nhiệm vụ Approved) và coi hai ngoại lệ của story này là điểm nối.

### Story 12.20: Gộp Nhóm có Cờ nguy hại

Là Admin,
tôi muốn Cờ nguy hại đi theo Phản ánh khi tôi gộp nhóm,
để việc gộp không làm mất cảnh báo và không để ai tiếp tục dọn ở Nhóm đích.

**Acceptance Criteria:**

**Given** Nhóm nguồn ở Submitted có Cờ `PENDING`, và Nhóm đích ở Received hoặc In Progress chưa có Cờ hoặc có Cờ ở Đã gỡ, Đã xử lý
**When** Admin gộp Nhóm nguồn vào Nhóm đích (`mergeGroups`, hoặc xác nhận Đề xuất gom bằng `decideMergeProposal`)
**Then** trong cùng giao dịch, Nhóm đích có Cờ `PENDING` với một `hazard_source` ghi nguồn gộp nhóm và id Nhóm nguồn
**And** mọi Nhiệm vụ của Đơn vị `IN_SYSTEM` trong Nhóm đích đang ở Assigned, Accepted, Submitted hoặc Returned sang On Hold; Người nhận và Người đi cùng được báo như Story 12.9
**And** Cảnh báo đỏ hiện Cờ của Nhóm đích và không còn hiện Cờ của Nhóm nguồn
**And** lịch sử ghi Cờ của Nhóm đích kèm nguồn gộp nhóm; Gợi ý phân luồng của Nhóm đích được tính lại

**Given** cả hai Nhóm ở Submitted, Nhóm nguồn có Cờ `PENDING`
**When** Admin gộp
**Then** Nhóm đích có Cờ `PENDING` và được ghim đầu Hàng chờ

**Given** Nhóm đích đã có Cờ ở `PENDING` hoặc `CONFIRMED`
**When** Admin gộp vào đó một Nhóm nguồn có Cờ `PENDING`
**Then** Cờ của Nhóm đích chỉ có thêm một `hazard_source`; trạng thái Cờ không đổi

**Given** Nhóm nguồn có Cờ ở Đã gỡ
**When** Admin gộp vào Nhóm đích
**Then** Cờ của Nhóm nguồn không được chuyển; Cờ và Nhiệm vụ của Nhóm đích không đổi

**Given** Nhóm đích có Cờ `CONFIRMED`
**When** một Phản ánh được gộp vào Nhóm đích, dù Nhóm nguồn có Cờ hay không
**Then** Người gửi của Phản ánh đó nhận đúng một thông báo kèm lời khuyên an toàn, cùng thông báo trạng thái của Nhóm đích

**Given** Nhóm đích có Cờ `PENDING`
**When** một Phản ánh không có Cờ được gộp vào
**Then** Người gửi của Phản ánh đó không nhận thông báo nào về Cờ

**Yêu cầu:** FR-51 (nguồn 4), FR-50, FR-14, FR-32, FR-53, FR-35; AD-7, AD-12. Loại thông báo thêm vào enum của `core/notification`; câu chữ thuộc Epic 9. Cần: Story 12.9, Story 12.11, Story 12.13, Story 12.15; Epic 4 (`mergeGroups`, `decideMergeProposal`).
**Cần chốt:** PRD không nêu Cờ ra sao khi Admin tách một Phản ánh khỏi Nhóm có Cờ (`splitReports`), kể cả khi chính ảnh của Phản ánh đó mang nhãn "nguy hại". Story không đổi `splitReports`: Nhóm mới không có Cờ, Cờ ở lại Nhóm cũ. Đây là chỗ có thể bỏ sót cảnh báo; cần chốt.

### Story 12.21: Người gửi thấy nhãn chất thải nguy hại và lời khuyên an toàn

Là Người gửi,
tôi muốn thấy phản ánh của mình có chất thải nguy hại và phải làm gì để an toàn,
để tôi không tự tiếp xúc hay thu dọn.

**Acceptance Criteria:**

**Given** phản ánh của tôi thuộc Nhóm có Cờ ở Đã xác nhận
**When** tôi mở danh sách hoặc chi tiết phản ánh trong Mini App
**Then** phản ánh mang nhãn "Có chất thải nguy hại, phường đang phối hợp đơn vị có chức năng"
**And** chi tiết hiện lời khuyên an toàn (không tự tiếp xúc, không tự thu dọn) kèm số 115 và 114

**Given** Cờ của Nhóm ở Chờ xác nhận
**When** tôi mở phản ánh
**Then** không có nhãn và không có lời khuyên nào về chất thải nguy hại

**Given** Cờ Đã xác nhận vừa được gỡ hoặc vừa sang Đã xử lý
**When** tôi mở lại phản ánh
**Then** nhãn và lời khuyên không còn hiện

**Given** DTO của `/resident` cho phản ánh
**When** đọc response
**Then** chỉ có một trường cho biết Nhóm có Cờ Đã xác nhận hay không
**And** không có nguồn của Cờ, ảnh của người khác, tên Cán bộ phòng ban, Đơn vị xử lý hay nội dung Nhiệm vụ

**Given** Người dân khác
**When** gọi GET phản ánh của tôi
**Then** backend trả 404

**Yêu cầu:** FR-31, FR-32; AD-2. Thông báo cho Người gửi do các lệnh ở Story 12.15, 12.16, 12.18, 12.20 chèn; câu chữ thông báo do Epic 9 giữ. Cần: Story 12.15, Story 12.18, Story 12.19; Epic 9 (màn hình tra cứu FR-31 trong Mini App).

### Story 12.22: Thông báo trình duyệt và âm báo khi có Cảnh báo đỏ mới

Là Admin hoặc Cán bộ phụ trách,
tôi muốn trình duyệt phát thông báo và âm báo khi có Cảnh báo đỏ mới,
để tôi biết ngay cả khi đang mở tab khác.

**Acceptance Criteria:**

**Given** tôi đã đăng nhập web bằng tài khoản Admin hoặc Cán bộ phường
**When** tôi bấm nút bật thông báo trình duyệt
**Then** web xin quyền thông báo của trình duyệt; web không tự xin quyền khi chưa có thao tác của người dùng

**Given** trình duyệt đã cho phép thông báo
**When** lần hỏi định kỳ của Cảnh báo đỏ trả về một Cờ `PENDING` mà phiên này chưa thấy
**Then** web phát một thông báo trình duyệt và một âm báo cho Cờ đó
**And** bấm vào thông báo mở Nhóm tương ứng

**Given** một Cờ `PENDING` đã được báo trong phiên này
**When** các lần hỏi sau vẫn trả về Cờ đó
**Then** web không phát lại thông báo hay âm báo

**Given** trình duyệt chưa cho phép hoặc đã từ chối thông báo
**When** có Cảnh báo đỏ mới
**Then** dải đỏ vẫn hiện như Story 12.11; không có lỗi nào hiện ra
**And** hệ thống không gửi SMS, email hay Zalo

**Given** tài khoản `WARD_LEADER`
**When** dùng web
**Then** không có nút bật, không có thông báo trình duyệt và không có âm báo

**Yêu cầu:** FR-51. Tầng cắt giảm: Cắt-8. Cần: Story 12.11.

### Story 12.23: Gợi ý sửa Loại phản ánh theo Nhãn ảnh

Là Admin hoặc Cán bộ phụ trách,
tôi muốn được gợi ý sửa Loại phản ánh khi Nhãn ảnh của AI cho thấy Người dân chọn sai Lĩnh vực,
để Phản ánh đi đúng bảng quy tắc phân luồng.

**Acceptance Criteria:**

**Given** một Phản ánh có ảnh mang Nhãn ảnh "rác" hoặc "thoát nước", Lĩnh vực ứng với nhãn khác Lĩnh vực Người dân đã chọn, và độ tin cậy vượt ngưỡng đặt trong setting
**When** Admin mở Phản ánh trong Hàng chờ, hoặc Cán bộ phụ trách mở Phản ánh trong chi tiết Nhóm
**Then** web hiện gợi ý sửa Loại phản ánh: nhãn, độ tin cậy và Lĩnh vực ứng với nhãn
**And** gợi ý được schema đầu ra của `/admin` và `/officer` suy ra lúc đọc từ Nhãn ảnh đã lưu và ngưỡng; không bảng nào lưu gợi ý (AD-11)
**And** ánh xạ nhãn sang Lĩnh vực lấy từ cấu hình triển khai

**Given** gợi ý đang hiện
**When** người dùng đồng ý và chọn một Loại phản ánh thuộc Lĩnh vực được gợi ý
**Then** web gọi lệnh sửa loại sẵn có (`changeCategory`: route của Epic 4 cho Admin, route của Story 12.7 cho Cán bộ phụ trách), và Gợi ý phân luồng được tính lại
**And** sau khi Lĩnh vực của Phản ánh trùng Lĩnh vực của nhãn, gợi ý không còn hiện

**Given** gợi ý đang hiện
**When** người dùng bỏ qua
**Then** Loại phản ánh không đổi: Nhãn ảnh không tự đổi Loại phản ánh, không tự chọn Đơn vị xử lý, không là đầu vào của phân luồng

**Given** Nhãn ảnh cùng Lĩnh vực với Loại Người dân chọn, độ tin cậy không vượt ngưỡng, ảnh không có Nhãn ảnh, hoặc AI Module lỗi
**When** mở Phản ánh
**Then** không có gợi ý; Gợi ý phân luồng vẫn có

**Given** dữ liệu sau khi sửa loại
**When** đọc DB
**Then** Nhãn ảnh của AI và Loại phản ánh cuối cùng nằm ở hai nơi riêng, không ghi đè nhau

**Given** GET chi tiết Phản ánh hoặc Nhóm có trường gợi ý này
**When** người gọi ngoài phạm vi, hoặc Phản ánh đang ẩn
**Then** backend trả 404 với id ngoài phạm vi, và không trả gợi ý cho Phản ánh đang ẩn

**Yêu cầu:** FR-58, FR-60, FR-13; AD-11, AD-16. Tầng cắt giảm: Cắt-8. Cần: Story 12.7; Epic 3 (Nhãn ảnh trong `image_ai_result`); Epic 4 (`changeCategory`, màn hình Phản ánh trong Hàng chờ).
**Cần chốt:** (1) AD-11 chỉ ghi schema của `/officer` suy ra gợi ý, trong khi FR-13, FR-58 và UJ-2 cho Admin thấy gợi ý trong Hàng chờ; story làm cho cả `/admin`. (2) UJ-2 ghi hệ thống gợi ý đổi sang một Loại cụ thể ("Cống, mương tắc"), còn FR-60 ghi Nhãn ảnh ở mức Lĩnh vực; story gợi ý Lĩnh vực và để người dùng chọn Loại. (3) Câu mở 30: cần đo tỷ lệ gợi ý sai trước khi bật.
