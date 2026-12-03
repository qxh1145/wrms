# Kiểm bản sửa ngày 27/11/2026 của ARCHITECTURE-SPINE.md

Phạm vi: chỉ phần đổi theo `git diff` (AD-23 quy tắc 2, AD-26 quy tắc 6, dòng `demo` ở Structural Seed, dòng `pilot` ở Deferred, M3 đến M6, R10, R11, đoạn "Sửa ngày 27/11/2026") và các chỗ nó chạm tới (AD-23 quy tắc 3, AD-26 quy tắc 2, 3 và 5, R3, Stack, frontmatter). Chạy `lint_spine.py`: 0 phát hiện. Spine không bị sửa.

**Kết luận: REVISE (nhẹ).** Bản sửa ghi đúng quyết định và không tự mâu thuẫn ở mức chữ, nhưng quy tắc AGPL mới thiếu cơ chế thi hành (§13, nguồn công bố, kiểm giấy phép phụ thuộc) và quy tắc M6 chưa tách `demo` khỏi `pilot` ở mức tài khoản. Không có lỗi chặn thi công; mọi phát hiện sửa được trong vài dòng.

## Dự đoán trước khi đọc kỹ, và kết quả

| Dự đoán | Kết quả |
| --- | --- |
| Quy tắc 2 mới và quy tắc 3 cũ chồng nhau, "tương thích AGPL" mơ hồ | Đúng (F2) |
| AGPL §13 chưa có quy tắc nào cho demo | Đúng (F1) |
| M6 chỉ nói `demo`, để hở `pilot` dùng chung tài khoản | Đúng (F3) |
| Stack có phụ thuộc không tương thích AGPL | Không thấy xung đột cứng; nhưng bảng Stack chỉ ghi giấy phép của 2 dòng nên spine không tự kiểm được (F2) |
| Tham chiếu chéo cũ bị lệch | Đúng, nhẹ (R3 trỏ về M3; F6) |

## Phát hiện

### F1 (MAJOR) AGPL §13 và nghĩa vụ công bố nguồn không có quy tắc thi hành

Chứng cứ: AD-23 quy tắc 2 chỉ nói `Gốc repo có file LICENSE AGPL-3.0 trước khi huấn luyện; mọi bản triển khai chạy từ một commit đã công bố`. Không nơi nào trong spine nói: công bố ở đâu, công khai hay chỉ cho người dùng; người dùng của `demo` (Developer/Admin của Mini App, người cầm APK) tìm link nguồn bằng cách nào; commit nào đang chạy.

Dựng hai đơn vị tuân thủ đúng chữ nhưng không tương thích:
- Đơn vị A (script `deploy/`, AD-26 quy tắc 5: "chạy từ nhánh chính") từ chối triển khai commit chưa được đẩy lên repo công khai.
- Đơn vị B giữ repo riêng tư vì quy tắc 2 nói rõ "còn chờ GVHD xác nhận bằng văn bản". Cả hai đều đúng chữ; demo không bao giờ chạy được, hoặc chạy từ commit chưa công bố. Vòng lặp này thật vì spine không nêu "công bố" có phải công khai không, và không nêu hạn.

Thêm: AD-26 quy tắc 5 chỉ nói triển khai server; APK cài tay là chuyển giao bản nhị phân (AGPL §6), không nằm trong chữ "bản triển khai". Mini App, web và app mobile không có chỗ hiển thị link nguồn; `/config` (AD-2 quy tắc 2) là nơi tự nhiên để trả URL nguồn và commit nhưng không được nhắc. Khi bàn giao `pilot`, phường là bên vận hành và kế thừa nghĩa vụ §13; AD-23 "Prevents: không bàn giao được cho phường" chưa nói điều này.

Sửa: thêm vào AD-23 (quy tắc 2 hoặc quy tắc 5 mới): (a) repo công khai trước buổi demo đầu tiên, có hạn cụ thể, và nếu GVHD không xác nhận thì phương án lùi là thay YOLOv8n (đã cô lập ở `services/ai/pipelines`); (b) `GET /config` trả `sourceUrl` và `commit`, ba client hiển thị link ở trang giới thiệu; (c) APK và bản deploy Mini App dựng từ commit đã đẩy, ghi commit vào bản dựng; (d) phần bàn giao `pilot` kèm nghĩa vụ §13 cho phường.

### F2 (MAJOR) Quy tắc 2 ("phụ thuộc mới phải tương thích AGPL-3.0") và quy tắc 3 chồng nhau, không có cách kiểm

Chứng cứ: quy tắc 2 `Phụ thuộc mới phải có giấy phép tương thích với AGPL-3.0`; quy tắc 3 `Mã và trọng số model khác trong services/ai phải theo giấy phép Apache-2.0, MIT hoặc BSD. Mọi giấy phép khác (AGPL, GPL ...) chỉ được thêm sau khi nhóm và GVHD quyết định bằng văn bản`.

Hai cách đọc: (i) quy tắc 3 vẫn siết `services/ai`, quy tắc 2 chỉ nới phần còn lại; (ii) quy tắc 2 thay quy tắc 3 vì cả repo đã AGPL. Dựng sự không tương thích: dev backend thêm một thư viện GPL-3.0 hoặc LGPL (hợp lệ theo (ii), không ai duyệt); dev AI thêm đúng loại đó vào `services/ai` và bị quy tắc 3 chặn (theo (i)). Cũng không có danh sách cho phép: "tương thích" gồm cả EPL-2.0 (chỉ khi có điều khoản giấy phép thứ cấp) và loại GPL-2.0-only (không tương thích), giấy phép phi thương mại (không tương thích). Quy tắc cũng không nói dataset, trọng số, font, icon, ảnh mẫu của `demo`: AGPL phủ mã của nhóm, không làm ảnh CC BY-NC hay ảnh Flickr của TACO (R6 đã nêu giấy phép từng ảnh chưa rõ) thành phát hành lại được. "Cả repo" công bố thì ảnh mẫu và `config/seed` đi theo.

Kiểm Stack (từ tra cứu và trí nhớ, chưa đọc từng file LICENSE): không thấy xung đột cứng. Apache-2.0 tương thích một chiều với AGPL-3.0 (Spring, Flyway cộng đồng, Firebase Admin, Bucket4j, transformers, Caddy, Compose); MIT/BSD/ISC ổn (Thumbnailator, BouncyCastle, Ant Design, exifr, Flutter, FastAPI, PyTorch). Cần xác nhận: `zmp-sdk` (tra cứu cho thấy MIT) và `zmp-ui` (chỉ một nguồn thứ cấp ghi ISC); JTS 1.20 (phải chọn nhánh EDL/BSD, không chọn EPL-2.0); JUnit 6 (EPL-2.0, chỉ ở test, không phân phối); Hibernate và Logback (LGPL nếu có, dùng được). Bảng Stack chỉ ghi giấy phép của `transformers` và `ultralytics`; phần còn lại là chưa kiểm.

Sửa: gộp thành một câu duy nhất: "Mọi phụ thuộc, model, dataset, tài sản mẫu phải thuộc danh sách cho phép (Apache-2.0, MIT, BSD, ISC, LGPL-2.1+, EDL; loại GPL-2.0-only, phi thương mại, SSPL, BUSL); ngoài danh sách cần quyết định bằng văn bản; `services/ai` giữ thêm yêu cầu MODELS.md". Thêm bước quét giấy phép vào CI cùng chỗ với kiểm `openapi.json`.

### F3 (MAJOR) AD-26 quy tắc 6 không tách tài khoản `demo` khỏi `pilot`, trong khi quy tắc 2 cấm thành viên chạm dữ liệu `pilot`

Chứng cứ: quy tắc 6 `Zalo App, dự án Google Cloud ... và dự án Firebase đứng tên Quân; bốn thành viên còn lại có quyền quản trị trên cả ba. Secret của demo lấy từ ba tài khoản này. Chủ tài khoản của pilot chốt khi phường duyệt`. Quy tắc 2 cấm thành viên giữ tài khoản ADMIN, WARD_OFFICER, WARD_LEADER ở `pilot` vì Admin đọc dữ liệu toàn phường.

Hai đơn vị tuân thủ đúng chữ nhưng vỡ: đơn vị cấu hình Firebase dùng chung dự án Firebase (khóa dịch vụ FCM) và Zalo App cho cả `demo` và `pilot`, vì không quy tắc nào bắt tách; đơn vị kia giả định `pilot` sẽ có tài khoản riêng ("chốt khi phường duyệt"). Nếu dùng chung, năm sinh viên là admin của nền tảng đẩy thông báo và app secret của `pilot`, phá ý đồ quy tắc 2 và R3. Mini App cũng vướng: phát hành qua OA của phường cần quyền sở hữu phía phường, khó là Mini App id hiện có nếu Quân giữ tên.

"Quyền quản trị" mơ hồ: Owner hay Editor của dự án Google Cloud, Billing Administrator có tách không. Cách đọc rộng (Owner) cho bốn người đổi hạn mức, đổi hạn chế khóa, bật API tốn tiền, trong khi chi phí vượt do Quân gánh (M4). R11 chỉ nói "đặt hạn mức và cảnh báo chi phí" mà không có người đặt và không có trần ngân sách.

Sửa: thêm vào quy tắc 6: "Dự án Firebase, khóa Google Maps, Zalo App và secret của `pilot` là tài khoản riêng, không dùng chung với `demo`". Ghi vai trò cụ thể (ví dụ Owner trên Firebase và Zalo, Editor trên Google Cloud, chỉ Quân giữ Billing Administrator) và một người đặt ngân sách cùng cảnh báo ở R11.

### F4 (MINOR) Hạn và điều kiện của xác nhận GVHD chưa thống nhất

AD-23 quy tắc 2: "LICENSE trước khi huấn luyện", rồi "chờ GVHD xác nhận" không hạn. R10 và M5: "chờ GVHD xác nhận (trước khi huấn luyện)". Cần một mốc duy nhất và phương án khi GVHD không xác nhận (xem F1). Bản quyền thuộc năm thành viên (và có thể thuộc trường theo quy chế sở hữu trí tuệ); xác nhận của GVHD không thay đồng ý của từng chủ bản quyền. Nên ghi "cả năm thành viên đồng ý bằng văn bản" vào điều kiện của quy tắc 2.

### F5 (MINOR) "Cả repo" chưa nói có gồm nhánh `develop`, tài liệu BMad và `handoff/` không

Quy tắc 2 liệt kê `backend, web, Mini App, app mobile, AI Module`; M5 ghi "cả repo". Repo hiện có 861 file theo dõi, gồm `_bmad-output/` (PRD, tên phường, quyết định) và `handoff/` (id Zalo App và Mini App, site Jira, tên chủ tài khoản). Không có secret, nhưng công bố `develop` là lộ các thông tin này; theo quy trình hiện tại (main chỉ có mã, develop có cả tài liệu), "cả repo = main" và "cả repo = develop" cho kết quả khác. Sửa: ghi "nhánh `main`"; quyết định riêng cho tài liệu.

### F6 (MINOR) Tham chiếu chéo và cách gọi còn lệch sau khi đóng M3 một phần

- R3: `ghi rõ khi trả lời M3` vẫn trỏ về M3, nhưng M3 giờ chỉ còn mở cho `pilot` và người vào máy chủ; sửa thành "khi chốt máy chủ `pilot` (Deferred)".
- Quy tắc 6 ghi "Quân" một mình; chọn một cách gọi nhất quán cho tài liệu công bố (họ tên hoặc "chủ tài khoản `demo`").
- Dòng `demo` ghi `có tên miền và HTTPS (M3)` trong khi M3 vẫn liệt kê tên miền là còn mở; AD-26 chưa có người chịu trách nhiệm xin tên miền và chứng chỉ.
- Frontmatter: `binds` không cần đổi; đoạn "Sửa ngày 27/11/2026" liệt kê đúng các chỗ sửa (đã đối chiếu diff, không thiếu).
- Tên CFRMS: spine, repo, gói vẫn là WRMS (đã ghi ở đoạn sửa và `.memlog.md`). Nên ghi ánh xạ CFRMS-WRMS vào LICENSE/README của repo công bố.

## Currency: các khẳng định mới và độ tin cậy

| Khẳng định | Tình trạng |
| --- | --- |
| `ultralytics` theo AGPL-3.0, có giấy phép Enterprise trả phí | Đúng theo trang giấy phép của Ultralytics (tra cứu 27/11/2026). Ultralytics coi mọi model huấn luyện bằng YOLO mặc định thuộc AGPL-3.0; việc trọng số có thừa kế giấy phép của mã huấn luyện hay không còn chưa ngã ngũ về pháp lý, nên coi trọng số là bị ràng buộc là cách an toàn, khớp quyết định "cả repo". Chưa kiểm: giá và điều khoản Enterprise hiện hành (nhóm không mua nên không cần) |
| Phiên bản `ultralytics 8.4 (8.4.212)` | Không kiểm lại; ghi nhận từ lượt 13/11 |
| Apache-2.0 tương thích AGPL-3.0 | Đúng (một chiều, vào GPLv3/AGPLv3; không vào GPLv2-only). "Tương thích" ở quy tắc 2 cần danh sách cụ thể (F2) |
| Lý do chọn "cả repo": tránh lập luận ranh giới tác phẩm phái sinh | Hợp lý và bảo thủ. AGPL không buộc mọi thành phần chạy riêng qua HTTP thành một tác phẩm; đây là lựa chọn của nhóm, không phải hệ quả bắt buộc, nên spine không nên viết như bắt buộc pháp lý |
| §13 chỉ áp cho bản đã sửa đổi mà người dùng tương tác qua mạng | Đúng; spine chưa dùng. Nhóm sửa đổi mã nên coi như áp (F1) |
| `zmp-sdk` MIT, `zmp-ui` ISC | Chưa xác nhận: chỉ nguồn thứ cấp (npm, jsDelivr, npm.io); chưa đọc LICENSE của gói. Điều khoản dịch vụ của Zalo không phải giấy phép mã nhưng có thể hạn chế phát hành lại tài sản của nền tảng |
| Điều khoản Google Maps cho lưu địa chỉ đổi từ tọa độ | Vẫn mở (spine đã ghi); không tra trong lượt này |
| Hạn mức miễn phí Google Maps | Spine ghi "chưa kiểm"; cần kiểm trước khi chốt trần ngân sách (cách tính hạn mức của Google đã đổi theo SKU, chưa xác minh trong lượt này) |
| CLIP `openai/clip-vit-base-patch32` MIT | Không mới; trọng số trên Hugging Face cần đọc thẻ model, spine đã ghi "kiểm lại khi ghi MODELS.md" |

## Điểm tốt, nói gọn

Bản sửa giữ ranh giới `ultralytics` ở `services/ai/pipelines`, nên phương án lùi (thay model) vẫn rẻ; M3, M4 ghi "một phần" đúng với những gì người dùng chốt; đổi tên CFRMS không đụng code hay route.

## Ngoài phạm vi, chưa quyết

- iOS: AGPL và điều khoản App Store là chủ đề tranh cãi; iOS đang ở Deferred, nên ghi một dòng khi xét lại.
- Bus factor của chủ ba tài khoản (khôi phục tài khoản Google/Zalo): bốn admin giảm nhưng không loại hết.

## Tóm tắt xếp hạng

| # | Mức | Vị trí | Sửa một dòng |
| --- | --- | --- | --- |
| F1 | MAJOR | AD-23 quy tắc 2, AD-26 quy tắc 5 | Thêm hạn công bố, `/config` trả `sourceUrl` + commit, ba client hiển thị link, APK dựng từ commit công bố, phương án lùi nếu GVHD từ chối |
| F2 | MAJOR | AD-23 quy tắc 2 và 3, Stack | Một danh sách giấy phép cho phép áp cho phụ thuộc, model, dataset, ảnh mẫu; quét giấy phép trong CI |
| F3 | MAJOR | AD-26 quy tắc 6 | Bắt buộc tài khoản và secret `pilot` tách khỏi `demo`; ghi vai trò cụ thể, chỉ Quân giữ Billing, có người đặt ngân sách ở R11 |
| F4 | MINOR | AD-23 quy tắc 2, R10, M5 | Một mốc duy nhất, thêm "cả năm thành viên đồng ý" |
| F5 | MINOR | AD-23 quy tắc 2, M5 | Chỉ rõ "cả repo" là nhánh `main`; loại `handoff/` |
| F6 | MINOR | R3, quy tắc 6 | Sửa tham chiếu M3 ở R3; gọi tên chủ tài khoản nhất quán |