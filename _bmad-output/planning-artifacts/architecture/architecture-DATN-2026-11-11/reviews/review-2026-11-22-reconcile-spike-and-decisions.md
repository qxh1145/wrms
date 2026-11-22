# Review 22/11/2026: đối chiếu ARCHITECTURE-SPINE với kết quả spike Epic 0 và quyết định 25–40

- **Đối tượng:** `ARCHITECTURE-SPINE.md` (`status: final`, `updated: 2026-11-16`). Số dòng trong review này là số dòng của file đó tại commit `bda07fe`.
- **Đối chiếu với:** `spikes/zalo-login/` (`KET-QUA.md`, `README.md`, `backend/ZaloLoginSpike.java`, `mini-app/src`), ba spec 0.1–0.3, `epic-0-context.md`, `deferred-work.md`, `sprint-status.yaml`, `chot-2026-10-29.md` mục 4, 6, 8, 9 (và mục 10 khi spine dẫn tới), PRD và addendum ở các FR/NFR mà AD-2, 4, 6, 10, 11, 14, 15, 21, 22, 23, 26 ghi trong dòng Binds.
- **Cách làm:** chỉ đọc. Mỗi phát hiện đã đọc dòng dẫn ở cả spine lẫn đầu vào. Chỗ nào là suy luận của người review thì ghi rõ "suy luận" và hạ độ tin cậy.
- **Giới hạn:** đây là review đối chiếu, không phải review đối kháng. Không chạy spike, không đọc nội dung các file `.env`. Không kiểm lại các AD ngoài danh sách trên, trừ khi một FR được bind dẫn sang (AD-1, AD-3, AD-5, AD-19, AD-24).

## 1. Kết luận

`status: final` không còn đúng. Phần backend của spine đứng vững sau spike: đăng nhập Zalo (S0), tải ảnh (S1), origin CORS (S5) đều đạt trên máy thật, và không quy tắc backend nào bị spike bác bỏ. Nhưng spine còn nói spike chưa làm, ba điểm S6, S7, S8 chưa chạy trên điện thoại, quyền `getPhoneNumber`/`getLocation` cho Người dân thật chưa xin được, và ba đợt sửa 13/11, 13/11 (phân quyền), 16/11 chưa có vòng kiểm độc lập nào (mọi file trong `reviews/` có ngày commit 11–12/11/2026).

Không có phát hiện mức critical. 4 high, 10 medium, 11 low.

## 2. Bảng S0–S10

Trạng thái ghi đúng theo `KET-QUA.md`; cột "Chính xác hơn" là cách đọc của người review khi bằng chứng hẹp hơn chữ "Đạt".

| Điểm | Spine nói (dòng) | Spike cho thấy (`KET-QUA.md`, ngày) | Trạng thái | Chính xác hơn | Hệ quả cho spine |
| --- | --- | --- | --- | --- | --- |
| S0 | L753: "Không có phương án dự phòng còn thỏa FR-1... Phải kiểm điểm này trước mọi việc khác". L140 (AD-6 quy tắc 5): "chưa được chạy thử trên bản Development" | L28, 22/11/2026: lần 1 "`Login failed: Zalo app has not been activated`"; lần 2 "Graph trả `{"error":0,"message":"Success","id":"…2591","is_sensitive":false}`" | Đạt | Đạt, một máy (iPhone 13, iOS 18.7), bản deploy `zdev-fa897b20` | AD-6 quy tắc 5 và câu mở L749 **lỗi thời**. AD-6 quy tắc 1, 2 **được xác nhận**. Thêm điều kiện "Zalo App đã kích hoạt". F-05 |
| S1 | L754: tải bằng `fetch` và `FormData` kèm `Authorization`; dự phòng `openMediaPicker` + vé trong URL | L65, 22/11/2026: "`filePaths` dạng `blob:https://h5.zdn.vn/<uuid>`... `fetch(path)` status 200... backend nhận `authorization.present: true`... và phần `file`". Cách 2 cũng chạy, "Zalo POST không có `Authorization`... `application/octet-stream`... ảnh bị nén dù `compressLevel: 0`" | Đạt | Đạt; máy chạy story 0.2 không được ghi (L49 để trống) | AD-14 quy tắc 1 **được xác nhận** cho Mini App. `/uploads` không cần vé tải lên; AD-24 quy tắc 2 có thể bỏ `/uploads` khỏi danh sách "biết tới Zalo". F-07 |
| S2 (chạy thử) | L755: "`getPhoneNumber` và `getLocation` trên bản Development chưa được duyệt quyền"; dự phòng: số tự nhập, ghim bản đồ | L66, 22/11/2026: "`/v2.0/me/info` HTTP 200, `{"data":{"number":"…870"},"error":0...}`"; vị trí trả `provider`, `latitude`, `longitude` dạng chuỗi | Đạt (tài khoản Developer) | Đạt có điều kiện: chỉ là hành vi với tài khoản Developer (L61: "SDK không chặn Developer/Admin") | AD-6 quy tắc 3 **được xác nhận**. Với `demo` không cần phương án dự phòng. F-03, F-14 |
| S2 (xét duyệt) | Spine không có dòng riêng | L67: "chưa gửi được vì quyền chỉ xét cùng một phiên bản gửi xét duyệt, và Mini App "Chưa được xác thực" chủ sở hữu nên không submit phiên bản được" | Chưa chạy | Bị chặn bởi xác thực chủ sở hữu; chưa có story trong `sprint-status.yaml` | Dòng S2, AD-6 quy tắc 4, dòng `pilot` (L537) và Deferred (L700) **cần sửa**. F-03 |
| S3 | L756: "Dùng tunnel HTTPS, hoặc dùng máy chủ `demo`... Không đổi code"; L535: "Mini App cần HTTPS (điểm kiểm S3)" | L29, 22/11/2026: "IP LAN: chưa thử"; ngrok "thành công"; L20: quét QR của `zmp start -D` "kẹt ở màn khởi động" | Đạt | Đạt có điều kiện: chỉ ngrok; `zmp start -D` không chạy trên iPhone 13 | Dòng `local` và R2 **cần sửa**. F-12 |
| S4 | L757: "công thức, đặt ở header hay tham số, có bắt buộc không" | L30, 22/11/2026: "cả ba HTTP 200 và cùng `id`... Graph **không bắt buộc** `appsecret_proof`... **chưa kiểm được** công thức proof có đúng không" | Đạt | Một trong ba câu hỏi có câu trả lời (không bắt buộc). Công thức: chưa kiểm được. Header hay tham số: cả hai đều nhận nên chưa phân biệt. Biến thể `bad-proof` thêm vào code sau lần chạy, chưa chạy | AD-6 **thiếu quy tắc** về proof. Dòng S4 **cần sửa**. F-02 |
| S5 | L758: "`https://h5.zdn.vn` là kết quả tra cứu cũ"; L334: "`[ASSUMPTION: origin thật chờ điểm kiểm S5]`" | L31, 22/11/2026: "`origin` backend nhận: `https://h5.zdn.vn`"; "`zbrowser://h5.zdn.vn` (chưa quan sát trên máy thật)"; dòng `Trang:` để trống | Đạt | Đạt, chỉ iOS, bản Development. Nửa sau câu hỏi của spine ("có phải khai tên miền API ở trang quản lý không") không được ghi | Thẻ ASSUMPTION ở AD-22 quy tắc 2 **gỡ được** (kèm ghi chú iOS). Thiếu danh sách header CORS. F-06 |
| S6 | L759: Maps JavaScript API trong webview; khóa theo referrer; gói dưới 10 MB, file dưới 3 MB; dự phòng Leaflet 1.9.4 | L100: "Chưa chạy"; chỉ có kích thước đo trên máy dev "tổng 346.790 byte (0,35 MB)" | Chưa chạy | Chưa chạy; phần kích thước là số của bộ spike, không có zmp-ui, TanStack Query, `api-client` | AD-21 quy tắc 1, 2 (phần Mini App) **còn dựa vào giả định**. Dự phòng Leaflet chưa dùng được như đang ghi. F-04, F-13 |
| S7 | L760: "`zmp-cli` chạy trong workspace pnpm... React 18 cùng repo với React 19" | L101: "Chưa chạy"; máy dev "pnpm 10.32.1, **chưa kiểm với pnpm 12**"; "`zmp deploy -p`... thành công, bản `zdev-ccf1c455`"; "Điện thoại: `<điền>`" | Chưa chạy | Chưa chạy; đã có bằng chứng một phần (cài, build, `zmp start`, deploy từ trong workspace). Chưa thử phụ thuộc `workspace:*` | AD-1 quy tắc 4 (Mini App dùng `packages/api-client`), dòng Stack pnpm (L469) **còn dựa vào giả định**. F-04, F-15 |
| S8 | L761: "Nháp chỉ giữ chữ, vị trí và `uploadId`" nếu không đạt | L102: "Chưa chạy"; trình giả lập "`nativeStorage` báo `-1404 This API is not supported in this version of Zalo`" | Chưa chạy | Chưa chạy | AD-19 quy tắc 4, 6 và AD-5 quy tắc 5 (token trong `nativeStorage`) **còn dựa vào giả định**. F-04, F-12 |
| S9 | L762: "Không kiểm được bằng spike. Nếu đổi, Người dân mất liên kết với phản ánh cũ" | L103: "Không kiểm được bằng spike" | Không kiểm được | Như spine | **Khớp**, không đổi. F-25 |
| S10 | L763: nếu không đạt "Nhánh EXIF của FR-7 không có dữ liệu"; L242: "`[ASSUMPTION: đọc EXIF ở client; chờ điểm kiểm S10]`" | L68, 22/11/2026: album có vị trí "`EXIF GPS: có: 16.05, 108.25`"; "Camera chụp ngay trong `chooseImage`: `EXIF GPS: không`"; PNG "`EXIF GPS: không`" | Đạt (chỉ ảnh album có vị trí) | Đạt có điều kiện, đúng như KET-QUA ghi | AD-14 quy tắc 9 **được xác nhận có điều kiện**; sửa thẻ ASSUMPTION. F-08 |

## 3. Phát hiện

### High

**F-01 — `status: final` không còn đúng** · high · tin cậy: cao

- Spine: frontmatter L8 `status: final`, L14 `binds` chỉ ghi "mục 4, mục 6 (A1 đến A7), mục 7 (quyết định 17 đến 24)". L27: "Các chỗ sửa này chưa qua vòng kiểm lại độc lập như bản 11/11." L29: "Cũng chưa qua vòng kiểm lại độc lập." L31: "Các chỗ sửa này chưa qua vòng kiểm lại độc lập." L749: "Spike Zalo một ngày ở chot mục 4 chưa làm."
- Đầu vào: `git log` cho thư mục `reviews/`: cả chín file có ngày commit 11/11 hoặc 12/11/2026, trước ba đợt sửa. `KET-QUA.md` L100–102: S6, S7, S8 "Chưa chạy". `spec-0-3` L5: `status: 'in-review'`. `sprint-status.yaml` L41: story 0-3 `review`. `chot` L195: "chưa qua nhóm hay GVHD... Các chỗ sửa chưa qua vòng kiểm lại độc lập."
- Hệ quả: `epic-0-context.md` và các story đọc spine như chất nền đã chốt, trong khi phần Mini App còn ba giả định chưa kiểm và phần sửa 13/11–16/11 chưa ai kiểm.
- Đề xuất: đổi `status` sang một giá trị nói đúng thực tế (ví dụ `final` cho bản 11/11 cộng `amendments: in-review`, hoặc lùi về `review`) cho tới khi: (1) sửa mục "Rủi ro và điểm cần kiểm" theo bảng ở mục 2; (2) S6, S7, S8 có kết quả; (3) xử lý các phát hiện F-02, F-03, F-09, F-10. Thêm chot mục 8, 9, 10 vào `binds`. Review này là vòng đối chiếu đầu tiên cho 11 AD đã sửa; nó không thay cho review đối kháng.

**F-02 — AD-6 không có quy tắc về `appsecret_proof`; kết quả S4 chưa đóng được câu hỏi** · high · tin cậy: cao (phần sự kiện), trung bình (phần hệ quả bảo mật)

- Spine: AD-6 quy tắc 1, L136: "gọi `integrations/zalo` để lấy `id` từ Zalo Graph `/v2.0/me`" — không nhắc proof. L134 Prevents: "giả mạo ID Zalo". L757: "công thức, đặt ở header hay tham số, có bắt buộc không".
- Đầu vào: `KET-QUA.md` L30: "Graph **không bắt buộc** `appsecret_proof` (trái tài liệu "bắt buộc từ 01/01/2024"). Vì Graph nhận cả khi thiếu proof nên **chưa kiểm được** công thức proof có đúng không". `ZaloLoginSpike.java` L132 có biến thể `bad-proof`, thêm ở commit `2442edf` (19:40 ngày 22/11), sau khi kết quả S4 được ghi ở commit `a343f8f` (17:42); `KET-QUA.md` L30 vẫn chỉ kể ba biến thể. `README.md` L105: "So `body` của bốn biến thể". `chot` L105: "kèm `appsecret_proof`". PRD L315: "`getAccessToken` kèm `appsecret_proof`".
- Hệ quả: người viết `integrations/zalo` đọc AD-6 sẽ không biết có phải gửi proof không. Công thức (HMAC-SHA256 hex, khóa App Secret, dữ liệu access token; `ZaloLoginSpike.java` L235–239) chưa được Graph kiểm lần nào; nếu Zalo bật kiểm sau này mà công thức sai thì đăng nhập Người dân hỏng, và FR-1 không có phương án dự phòng.
- Đề xuất: (1) thêm vào AD-6 quy tắc 1: gọi `GET /v2.0/me?fields=id` với header `access_token` và header `appsecret_proof`; không dựa vào việc Graph đang bỏ qua proof. (2) Sửa dòng S4: "22/11/2026: không bắt buộc với Zalo App đang dùng; công thức chưa kiểm được; chạy lại một lần với `bad-proof`". Lần chạy lại chỉ cần backend spike bản mới và nút Đăng nhập của bản đã deploy, không tốn lượt deploy nếu URL ngrok không đổi. (3) Suy luận, chưa có bằng chứng: spike không thử access token cấp cho một Zalo App khác; nếu Graph không ràng buộc token với app thì mục Prevents của AD-6 yếu đi. Nên thử khi có điều kiện.

**F-03 — S2: đường số điện thoại và vị trí cho Người dân thật chưa kiểm được và đang bị chặn; AD-6 quy tắc 4 không nói backend nhận số tự nhập khi nào** · high · tin cậy: cao

- Spine: L139: "Số điện thoại tự nhập (phương án dự phòng của FR-1) lưu kèm `phoneVerified = false`." L755 cột cuối: "Số điện thoại tự nhập, chưa xác minh (FR-1). Vị trí lấy bằng ghim trên bản đồ (FR-7). Sửa trong `src/zalo`". L537 dòng `pilot`, L700 Deferred không nhắc quyền API.
- Đầu vào: `KET-QUA.md` L66 "Đạt (tài khoản Developer)", L67 "Chưa chạy". `README.md` L177: "Người dùng có vai trò Administrator/Developer hoặc người dùng thử nghiệm được dùng toàn bộ API mà không cần chờ xét duyệt"; L178: "chỉ được yêu cầu xét duyệt quyền sử dụng API khi có ít nhất 1 phiên bản đang chờ hoặc đã được xét duyệt"; L185: "Chưa được xác thực. Hiện tại bạn không thể submit phiên bản Mini App." `deferred-work.md` L16–17. PRD L318: "Nếu spike cho thấy `getPhoneNumber` không chạy trên bản Development chưa xét duyệt... Mini App cho Người dân tự nhập số điện thoại, không xác minh."; L317: "số do Zalo cung cấp".
- Hệ quả:
  1. Với `demo` (tài khoản Developer/Admin): cả hai API chạy, không cần phương án dự phòng.
  2. Với Người dân thật: chưa biết. Chuỗi điều kiện là xác thực chủ sở hữu (OA đã xác thực hoặc KYB), rồi một phiên bản Testing gửi xét duyệt, rồi mới xin được quyền. Chuỗi này trùng điều kiện của `pilot`.
  3. Điều kiện kích hoạt phương án dự phòng trong FR-1 ("spike cho thấy không chạy") không xảy ra theo đúng chữ, trong khi điều kiện thật (tài khoản thường, app chưa được duyệt quyền) thì spike không dựng được.
  4. AD-6 quy tắc 4 chỉ nói số tự nhập được lưu thế nào, không nói `POST /resident/phone` nhận nó khi nào. Nếu luôn nhận, client nào cũng đăng ký được với một số bất kỳ.
  5. Dòng S2 ghi phạm vi sửa là `src/zalo`; thực tế số tự nhập còn chạm `POST /resident/phone` ở backend.
- Đề xuất: tách dòng S2 thành "S2a chạy thử: Đạt với tài khoản Developer, 22/11/2026" và "S2b xét duyệt: chưa chạy, chờ xác thực chủ sở hữu". Trong AD-6 quy tắc 4, ghi rõ đường số tự nhập do một giá trị cấu hình triển khai bật (mặc định tắt), và nêu môi trường nào bật. Thêm vào dòng Deferred về `pilot`: quyền `getPhoneNumber`, `getLocation` chỉ được xét cùng một phiên bản gửi xét duyệt. Nhóm cần quyết: giữ hay bỏ phương án số tự nhập ở v1 (đưa về chủ PRD vì chạm FR-1). Thêm story xin quyền vào `sprint-status.yaml` (hiện chỉ có trong `deferred-work.md`).

**F-04 — S6, S7, S8 chưa chạy trên điện thoại; các quy tắc dựa vào chúng vẫn là giả định** · high (với Mini App), low (với backend) · tin cậy: cao

- Spine: L323 "web và Mini App dùng Maps JavaScript API, nạp qua `@googlemaps/js-api-loader`"; L324 "Khóa của web và Mini App... giới hạn theo HTTP referrer"; L81 "Web và Mini App dùng gói này"; L303 "Bản nháp chỉ tồn tại trên máy"; L305 "gửi phản ánh trên Mini App"; L129 "Mini App lưu bằng `nativeStorage`"; L355 "Các điểm S6, S7, S8 chạm tới bố cục của Mini App".
- Đầu vào: `KET-QUA.md` L100–102 (cả ba "Chưa chạy", các ô `<điền>` còn trống), L78 ngày chạy story 0.3 để `<dd/mm/yyyy>`. `deferred-work.md` L18–20: "S7 chưa thử Mini App phụ thuộc một gói `workspace:*` anh em". `epic-0-context.md` L72: story 0.13 "cần kết quả 0.1–0.3".
- Hệ quả: story 0.13 (vỏ Mini App) chưa có đủ đầu vào. Ngay cả khi S7 đạt theo tiêu chí hiện tại, điều AD-1 quy tắc 4 thật sự cần (Mini App import `packages/api-client` qua liên kết workspace rồi `zmp deploy` đóng gói được) vẫn chưa được thử. Backend không bị chặn: chuỗi 0.4 đến 0.11 không phụ thuộc ba điểm này.
- Đề xuất: giữ ba dòng S6, S7, S8 trong spine ở trạng thái mở và ghi ngày, bản deploy đã có (`zdev-ccf1c455`, `KET-QUA.md` L85). Việc còn lại là thao tác trên điện thoại cộng một khóa Maps. Mở rộng tiêu chí S7: thêm một gói `workspace:*` vào Mini App, và chạy lại với pnpm 12 (F-15).

### Medium

**F-05 — Câu mở mục rủi ro và AD-6 quy tắc 5 lỗi thời; spike cho thêm dữ kiện mà `integrations/zalo` cần** · medium · tin cậy: cao

- Spine: L749 "Spike Zalo một ngày ở chot mục 4 chưa làm. Tài liệu này không giả định kết quả."; L140 "Luồng ở quy tắc 1 chưa được chạy thử trên bản Development (điểm kiểm S0)."
- Đầu vào: `KET-QUA.md` L28 (S0 Đạt, 22/11/2026); L35 "Graph trả HTTP 200 cả khi từ chối; phân biệt bằng `body` có `id` hay `error`... `{"error":452,"message":"Session key invalid..."}`"; `README.md` L93 "`getAccessToken` báo `Login failed: Zalo app has not been activated` cho tới khi kích hoạt Zalo App"; `ZaloLoginSpike.java` L33, L128.
- Đề xuất: thay L749 bằng tóm tắt có ngày và trỏ tới `spikes/zalo-login/KET-QUA.md`. Viết lại AD-6 quy tắc 5: "Luồng ở quy tắc 1 đã chạy trên bản Development ngày 22/11/2026 (S0). `integrations/zalo` phân biệt thành công và lỗi theo thân trả về, không theo mã HTTP. Zalo App gắn với Mini App phải được kích hoạt ở mỗi môi trường." Giữ câu "Không có phương án dự phòng nào còn thỏa FR-1".

**F-06 — S5: giả định origin ở AD-22 đã có câu trả lời (chỉ iOS); spine chưa có danh sách header CORS** · medium · tin cậy: cao

- Spine: L334 "CORS chỉ cho origin của Mini App và không bật credentials... `[ASSUMPTION: origin thật chờ điểm kiểm S5]`"; L417 "Mọi request, trừ `/files` và `/health`, mang `X-Client` và `X-App-Version`"; L300 "Bốn lệnh mang header `Idempotency-Key`"; L267 "danh sách CORS" thuộc cấu hình triển khai.
- Đầu vào: `KET-QUA.md` L31; `ZaloLoginSpike.java` L74: preflight chỉ cho "`Content-Type, Authorization, ngrok-skip-browser-warning`"; `mini-app/src/main.jsx` L12, L60, L82: spike chỉ gửi ba header đó. `spec-0-2` L112 (V1): thiếu `Authorization` trong preflight thì "mọi kiểm tra vẫn qua, chỉ điện thoại thất bại". `epic-0-context.md` L73: story 0.16 "cần kết quả CORS của 0.1".
- Hệ quả: `Authorization` và `Content-Type` qua preflight từ webview Zalo đã được chứng minh. `X-Client`, `X-App-Version`, `Idempotency-Key` cũng kích hoạt preflight nhưng chưa có trong danh sách nào; lỗi kiểu này chỉ lộ trên điện thoại và tốn lượt deploy để tìm.
- Đề xuất: sửa AD-22 quy tắc 2: origin `https://h5.zdn.vn` (quan sát 22/11/2026, iOS, bản Development); liệt kê header được phép: `Authorization`, `Content-Type`, `X-Client`, `X-App-Version`, `Idempotency-Key`; không credentials. Ghi rõ còn chưa quan sát: Android, `zbrowser://h5.zdn.vn`, và việc có phải khai tên miền API ở trang quản lý cho bản phát hành không (suy luận: bản Development không cần, vì lời gọi tới tên miền ngrok chạy và `README.md` không có bước khai).

**F-07 — S1 đạt: sửa dòng S1, AD-24; spike cho thấy ảnh gốc vượt 2 MB và có PNG** · medium · tin cậy: cao

- Spine: L234 "mỗi request một ảnh trong một phần `file`... Backend kiểm loại bằng nội dung file"; L240 "Client nén ảnh về tối đa 2 MB trước khi tải"; L354 "Chỉ bốn endpoint biết tới Zalo: ... `POST /uploads`"; L754 "Khi đó `/uploads` nhận thêm một vé tải lên dùng một lần trong URL".
- Đầu vào: `KET-QUA.md` L65: "Album: blob `image/png` 7.193.954 byte"; "ảnh có vị trí: blob `image/jpeg` 2.867.091 byte"; cách 2 "`contentType` `application/octet-stream`". `spec-0-2` L39: "Không nén ảnh trước khi đọc EXIF" (spike không thử nén). Stack L477–483 không có dòng nào về nén ảnh trong Mini App; app mobile có `flutter_image_compress` (L485).
- Hệ quả: AD-14 quy tắc 1 đúng cho Mini App, kể cả "kiểm loại bằng nội dung file" (cần cho cách 2, và vì `Content-Type` không đáng tin). Ảnh từ `chooseImage` có thể là PNG và gấp khoảng 3,6 lần giới hạn 2 MB, nên bước nén ở Mini App là bắt buộc và chưa được thử.
- Đề xuất: sửa dòng S1 thành "Đạt 22/11/2026, cách 1; cách 2 dùng được làm dự phòng". Trong AD-24 quy tắc 2 ghi `/uploads` không cần biết Zalo khi dùng cách 1. Thêm vào Stack hoặc AD-14 quy tắc 7 cách Mini App nén ảnh (canvas hay thư viện), và ghi `/uploads` phải nhận cả JPEG lẫn PNG.

**F-08 — S10 đạt có điều kiện: sửa thẻ ASSUMPTION ở AD-14 quy tắc 9** · medium · tin cậy: cao

- Spine: L242 "`[ASSUMPTION: đọc EXIF ở client; chờ điểm kiểm S10]`"; L763.
- Đầu vào: `KET-QUA.md` L68 cột phương án: "FR-7 dùng GPS trong EXIF khi Người dân chọn ảnh có vị trí từ album; ảnh chụp mới trong Mini App không có GPS, nên vị trí lấy bằng `getLocation`. Đọc EXIF trên đúng blob trước khi nén." PRD L383 (thứ tự GPS, EXIF, ghim), L385. PRD §14 câu 36 (L1266) vẫn nằm trong bảng câu hỏi mở.
- Hệ quả: quy tắc 9 giữ nguyên được. Nhánh EXIF chỉ có dữ liệu khi Người dân chọn ảnh có vị trí từ album. Với ảnh chụp mới, nếu `getLocation` không dùng được (F-03) thì chỉ còn ghim bản đồ, tức phụ thuộc S6 (chưa chạy).
- Đề xuất: đổi thẻ thành "đã kiểm 22/11/2026 (S10): chỉ ảnh album có vị trí; ảnh chụp trong `chooseImage` không có GPS". Báo chủ PRD đóng câu 36.

**F-09 — Xuất CSV: AD-3 quy tắc 3 đọc theo chữ thì trái FR-38; AD-4 bind FR-38 nhưng không có quy tắc nào giữ "chỉ Admin"** · medium · tin cậy: cao

- Spine: L107 "áp cho mọi vai trò trừ `WARD_LEADER`: ... xuất CSV, có ghi lịch sử (FR-38)"; AD-4 L112 Binds có FR-38; L115–117 không nhắc xuất CSV.
- Đầu vào: PRD L849 "Chỉ Admin xuất được. `[ASSUMPTION: chỉ Admin xuất CSV]`"; `chot` L188 "Chỉ Admin gom, tách, gộp nhóm, chuyển lại quyền phụ trách, mở lại dữ liệu đang ẩn và xuất CSV."
- Hệ quả: người làm `modules/insights` có thể mở route xuất dưới `/officer`. Với `revealHidden` thì AD-15 quy tắc 3 và AD-4 quy tắc 3 đã chặn; với CSV thì chưa có quy tắc nào chặn.
- Đề xuất: thêm vào AD-4 quy tắc 1 hoặc 2: "xuất CSV chỉ có dưới `/admin`". Sửa AD-3 quy tắc 3 để câu "mọi vai trò trừ `WARD_LEADER`" không áp cho hai mục cuối (mở lại dữ liệu ẩn, xuất CSV).

**F-10 — Danh sách Nhóm nguy hại của Cán bộ phường (FR-13) không có quy tắc nào mang** · medium · tin cậy: cao

- Spine: L97 "`GET /officer/queue` và `GET /officer/hazard-groups`. Guard toàn cục chỉ cho `WARD_LEADER` gọi hai route này; `WARD_OFFICER` nhận 403." L190 chỉ nói danh sách Cờ đang `PENDING` cho Cảnh báo đỏ.
- Đầu vào: PRD L501 "mọi Nhóm có Cờ nguy hại ở Chờ xác nhận hoặc Đã xác nhận... Cán bộ phường có danh sách này trong phạm vi các Nhóm mình phụ trách." `sprint-status.yaml` L210 (story 12-13) có danh sách này.
- Hệ quả: route mang đúng tên danh sách lại cấm `WARD_OFFICER`; danh sách Cảnh báo đỏ không thay được vì thiếu Cờ Đã xác nhận.
- Đề xuất: trong AD-2 quy tắc 8, hoặc cho `WARD_OFFICER` gọi `GET /officer/hazard-groups` với phạm vi `ownerOfficer`, hoặc ghi rõ danh sách của Cán bộ phường là bộ lọc trên danh sách Nhóm của họ. Thêm FR-13 vào Binds của AD-2.

**F-11 — Mọi điểm "Đạt" chỉ dựa trên một máy iPhone; thông tin lần chạy còn trống** · medium · tin cậy: cao

- Spine: mục "Rủi ro và điểm cần kiểm" không có cột thiết bị; `demo` (L536) và mục tiêu Người dân dùng Zalo trên mọi máy.
- Đầu vào: `KET-QUA.md` L18 "`iPhone 13 , ios 18.7`"; L12, L19 "`<họ tên>`", "`<x.y.z>`" (phiên bản Zalo không được ghi ở lần chạy nào); L49 "`<máy, hệ điều hành>`"; L31 "chưa quan sát trên máy thật".
- Hệ quả: S0, S1, S2, S5, S10 chưa có quan sát nào trên Android. Origin CORS, dạng đường dẫn của `chooseImage` và EXIF là ba chỗ dễ khác theo nền tảng (suy luận; chưa có bằng chứng theo hướng nào).
- Đề xuất: khi sửa bảng S trong spine, ghi kèm "iOS, 22/11/2026" ở từng dòng đạt, và thêm một dòng việc: chạy lại nút Ping, Đăng nhập, Ảnh: fetch trên một máy Android bằng bản đã deploy. Điền các ô trống trong `KET-QUA.md`.

**F-12 — Ràng buộc phát triển spine chưa lường: `zmp start -D` không chạy trên iPhone, URL API đóng cứng lúc build, `nativeStorage` không chạy trong trình giả lập** · medium · tin cậy: cao

- Spine: L535 "Mini App cần HTTPS (điểm kiểm S3)"; L756 "Không đổi code"; L768 (R2) "Không deploy Mini App tự động theo từng commit"; L129.
- Đầu vào: `README.md` L92 "quét QR của `zmp start -D` thì kẹt ở màn khởi động"; L94 "Bản deploy đóng cứng `VITE_API_BASE` lúc build: đổi URL ngrok thì phải build và deploy lại"; L277 "`nativeStorage` báo `{"code":-1404...}` (khác ghi chú "fallback về Local Storage" của zmp-sdk)"; `KET-QUA.md` L20, L51, L85 (đã dùng 3/300 lượt trong một ngày cho ba story); L29 "gửi header `ngrok-skip-browser-warning`".
- Hệ quả: mỗi lần thử trên iPhone tốn một lượt deploy; đổi địa chỉ backend cũng tốn một lượt. Phần vỏ Mini App (lưu token, nháp) không chạy được trong `zmp start` nếu gọi thẳng `nativeStorage`.
- Đề xuất: sửa dòng `local` (L535): tunnel HTTPS có tên miền cố định, hoặc dùng máy chủ `demo` làm backend chung. Bổ sung R2: thử trên iPhone phải deploy, URL API đóng cứng lúc build. Thêm một câu vào AD-5 quy tắc 5 hoặc dòng "Vỏ của từng client": lớp lưu trữ trong `src/zalo` có bản thay thế cho trình giả lập. CORS của `local` cho thêm header `ngrok-skip-browser-warning` nếu dùng ngrok.

**F-13 — Phương án dự phòng S6 (Leaflet với tile raster) chưa dùng được như đang ghi** · medium · tin cậy: cao (phần thiếu nguồn tile), trung bình (phần điều khoản OSM, lấy từ `deferred-work.md`, chưa tra lại)

- Spine: L759 "Mini App dùng Leaflet 1.9.4 với tile raster... chỉ sửa trong `apps/mini-app`".
- Đầu vào: `deferred-work.md` L21–23: "chưa nêu nguồn tile, điều khoản và chi phí... Máy chủ tile công khai của OSM không cho lưu lượng app chính thức, nên phương án chưa dùng được như đang ghi."
- Đề xuất: ghi nguồn tile, điều khoản và chi phí vào cột cuối của dòng S6, hoặc ghi rõ đây là việc phải chốt nếu S6 không đạt.

**F-14 — Đổi token qua `/v2.0/me/info` cần cả access token lẫn `code`; token dùng một lần** · medium · tin cậy: cao

- Spine: L138 "Token số điện thoại và token vị trí chỉ được đổi ở backend qua `/v2.0/me/info`. App secret chỉ có ở backend."; L300 danh sách bốn lệnh idempotent không có `POST /resident/phone`.
- Đầu vào: `ZaloLoginSpike.java` L141–142: `.header("access_token", accessToken).header("code", code).header("secret_key", secret)`; `main.jsx` L79–83 (Mini App gọi `getAccessToken` lần nữa rồi gửi cả hai); `README.md` L211 "dùng một lần, hạn 2 phút"; `KET-QUA.md` L66 "`number`, `latitude`, `longitude` là chuỗi".
- Hệ quả: request của `POST /resident/phone` và `POST /resident/location/resolve` phải mang cả `code` lẫn một access token Zalo mới (phiên của backend không giữ token Zalo, AD-5). Gửi lại cùng `code` sau khi mạng rớt sẽ bị Graph từ chối.
- Đề xuất: thêm vào AD-6 quy tắc 3: hai endpoint nhận `accessToken` và `code`; backend gửi `secret_key`; số và tọa độ về dạng chuỗi. `POST /resident/phone` trả trạng thái hiện tại nếu tài khoản đã đăng ký, không gọi lại Graph.

### Low

**F-15 — Stack ghim pnpm 12; spike chạy pnpm 10.32.1** · low · tin cậy: cao

- Spine: L469 "pnpm | 12 (12.18.0)"; L452 Java 25.
- Đầu vào: `KET-QUA.md` L83 "`10.32.1` / `26.13.0` / `4.0.7` (máy deploy; kiến trúc ghim pnpm 12)"; L95; L101 "**chưa kiểm với pnpm 12**"; `pnpm-lock.yaml` L1 `lockfileVersion: '9.0'`; `spec-0-1` L58 "JDK 21 (kiến trúc ghim 25...)".
- Khớp với Stack: Node 26.13.0, zmp-cli 4.0.7, zmp-sdk 2.53.4, React 18.2.0, Vite 5.4.21, zmp-vite-plugin 1.1.6, `@googlemaps/js-api-loader` 2.1.3, exifr 7.1.3 (`mini-app/package.json`). zmp-ui 1.11 chưa có mặt trong spike.
- Đề xuất: chạy lại `pnpm install` và `pnpm -r build` với pnpm 12 trước khi đóng S7, hoặc hạ dòng Stack về phiên bản đã thử. Máy dev cần Java 25 trước story 0.4.

**F-16 — `[ASSUMPTION]` ở AD-1 quy tắc 4 (dart-dio): chưa có gì xác nhận hay bác bỏ** · low · tin cậy: cao

- Spine: L81 "`[ASSUMPTION: sinh client Dart bằng OpenAPI Generator, generator dart-dio]`"; Stack có orval (L471) nhưng không có dòng nào cho OpenAPI Generator.
- Đầu vào: `chot` L164 chỉ nói "client Dart sinh từ `contracts/openapi.json`". `epic-0-context.md` L57 chép lại "client Dart (`dart-dio`)" trong mục Technical Decisions, không còn thẻ giả định. Không spike nào chạm tới.
- Đề xuất: giữ thẻ; thêm dòng Stack cho công cụ sinh client Dart kèm phiên bản; kiểm ở story 0.6 hoặc 0.14.

**F-17 — `[ASSUMPTION]` ở AD-2 quy tắc 7 và 8: vẫn mở** · low · tin cậy: cao

- Quy tắc 7 (L96, nội dung Nhóm chỉ có khi Nhiệm vụ còn mở): PRD FR-42 (L653–661) và NFR-4 (L1047) không có câu nào giới hạn theo trạng thái Nhiệm vụ; không đầu vào nào sau 16/11 nhắc tới. Vẫn là giả định của kiến trúc, hẹp hơn FR-42.
- Quy tắc 8 (L97, hai route đọc riêng dưới `/officer`): `chot` L199 vẫn ghi "**Giả định, chờ nhóm xác nhận**... Phương án khác là cho `WARD_LEADER` GET dưới `/admin`".
- Đề xuất: đưa cả hai vào danh sách "Cần nhóm chốt trước sprint đầu" (hiện không có mục M nào cho chúng), vì story 0.7 dựng guard theo tiền tố.

**F-18 — AD-10 quy tắc 5 chỉ nêu ưu tiên cao cho On Hold; FR-33 nêu hai sự kiện** · low · tin cậy: cao

- Spine: L187 "Loại "Nhiệm vụ chuyển On Hold" dùng tiêu đề an toàn cố định và mức ưu tiên cao của FCM (FR-33)."
- Đầu vào: PRD L746 "Có thông báo ưu tiên cao khi Nhiệm vụ chuyển On Hold... và khi Nhiệm vụ trở lại trạng thái trước sau khi Cờ bị gỡ (FR-53)."
- Đề xuất: thêm loại thứ hai vào quy tắc 5, hoặc ghi rõ chỉ On Hold dùng ưu tiên cao và báo chủ PRD.

**F-19 — Danh sách secret ở AD-26 quy tắc 3 thiếu khóa Geocoding của backend và token deploy Mini App** · low · tin cậy: cao

- Spine: L374 "Secret (app secret của Zalo, khóa dịch vụ FCM, khóa HMAC của `/files`, mật khẩu DB, khóa mã hóa sao lưu)"; L324 "Khóa của backend chỉ bật Geocoding API... không rời backend".
- Đầu vào: `README.md` L42 "`zmp login`... ghi ZMP_TOKEN vào .env"; `mini-app/env.example` L2. Ba file `.env` của spike được `.gitignore` bỏ qua, không file nào bị theo dõi.
- Đề xuất: thêm khóa Geocoding của backend vào danh sách; ghi `ZMP_TOKEN` là thông tin deploy nằm trên máy người deploy, ngoài repo.

**F-20 — AD-4 quy tắc 4 (sự kiện `ACCOUNT`, buộc đổi mật khẩu lần đầu) không có nguồn trong PRD** · low · tin cậy: trung bình

- Spine: L118 "mọi `ADMIN`, `WARD_OFFICER` và `WARD_LEADER` đọc được danh sách sự kiện đó; mật khẩu do Admin đặt phải được đổi ở lần đăng nhập đầu."
- Đầu vào: PRD FR-3 (L331–339) và FR-2 (L322–329) không có hệ quả nào như vậy; tìm trong PRD không thấy "lần đăng nhập đầu". PRD §8.1 (L1064) chỉ nói ai giữ tài khoản Admin.
- Hệ quả: đây là biện pháp do kiến trúc thêm để đỡ M12, hợp lý, nhưng không story nào suy ra từ FR sẽ mang nó. Spine cũng chưa nói `WARD_OFFICER` và `WARD_LEADER` đọc danh sách này qua route nào dưới `/officer`.
- Đề xuất: gắn thẻ `[ASSUMPTION]` hoặc đề nghị chủ PRD thêm vào FR-3; ghi route đọc.

**F-21 — AD-21 quy tắc 3 chỉ đổi địa chỉ lúc gửi; FR-7 viết "hiển thị địa chỉ đọc được từ tọa độ"** · low · tin cậy: thấp (FR-7 không nói hiển thị lúc nào)

- Spine: L325 "kết quả được lưu vào Phản ánh lúc gửi"; L326 "Client không gọi thẳng API geocode nào."
- Đầu vào: PRD L387 "Hệ thống hiển thị địa chỉ đọc được từ tọa độ (qua Map Service); nếu Map Service lỗi, vẫn gửi được với tọa độ."
- Đề xuất: nếu UX muốn hiện địa chỉ dưới ghim trước khi gửi thì cần một endpoint đổi địa chỉ của backend (kèm giới hạn tần suất vì có phí, R11). Ghi rõ trong AD-21 là có hay không.

**F-22 — Dòng Binds chưa theo kịp các đợt sửa** · low · tin cậy: cao

- Frontmatter L14 không có chot mục 8, 9, 10. AD-6 L133 "FR-1; chot mục 4; quyết định 17" thiếu quyết định 29 (`chot` L168). AD-11 L194 "chot quyết định 22" thiếu quyết định 30 (`chot` L169). AD-2 L87 không có FR-13 dù quy tắc 8 dẫn FR-13.
- Đề xuất: sửa bốn chỗ.

**F-23 — M6 và dòng Deferred về `pilot` lỗi thời một phần** · low · tin cậy: cao

- Spine: L725 "Tài khoản Firebase, Google Cloud (Google Maps Platform) và Zalo App đứng tên ai | Chưa có."
- Đầu vào: `KET-QUA.md` L13–15 đã ghi người đứng tên Zalo App và Mini App, cùng hai ID; `README.md` L185: loại hình sở hữu đã khai là "Doanh nghiệp/Hộ kinh doanh", trạng thái "Chưa được xác thực".
- Đề xuất: sửa M6: phần Zalo App đã có (cho `demo`), còn Firebase và Google Cloud. Ghi việc xác thực chủ sở hữu là điều kiện của `pilot`.

**F-24 — AD-4 quy tắc 2 không giới hạn `changeCategory`, `setRepresentative` của Admin ở `SUBMITTED`** · low · tin cậy: thấp (PRD tự không rõ)

- Spine: L116 liệt kê hai lệnh này cùng nhóm không giới hạn trạng thái.
- Đầu vào: PRD L504 "Admin sửa được Loại phản ánh của một Phản ánh trong Hàng chờ"; L1047 "ngoài quản trị, Admin chỉ ghi được các thao tác duyệt ở §5.4 và các thao tác trên Nhóm ở Submitted". PRD L923 lại viết "Admin hay Cán bộ phụ trách sửa Loại phản ánh" mà không nói trạng thái.
- Đề xuất: hỏi chủ PRD; nếu chỉ trong Hàng chờ thì chuyển hai lệnh sang nhóm "khi Nhóm ở `SUBMITTED`".

**F-25 — S9: khớp, không đổi** · low · tin cậy: cao (phần khớp), trung bình (phần ghi chú)

- Spine L762 và `KET-QUA.md` L103 nói cùng một điều.
- Ghi chú, suy luận: `chot` L61 dẫn tài liệu Zalo rằng ID là "duy nhất cho mỗi người dùng trên mỗi ID Zalo App" (viết cho `getUserID`). Nếu `id` của Graph cũng theo Zalo App thì đổi Zalo App (ví dụ khi phường đứng tên ở `pilot`) sẽ đổi mọi `id`. Spine đã tách `pilot` thành DB riêng nên không ảnh hưởng `demo`; nên ghi một câu ở S9 hoặc M6.

## 4. Điều spike cho thấy mà spine chưa lường

Mỗi dòng là một dữ kiện đã đọc trong bộ spike; cột cuối trỏ tới phát hiện xử lý nó.

| # | Dữ kiện | Nguồn | Chạm tới | Phát hiện |
| --- | --- | --- | --- | --- |
| 1 | Zalo App gắn với Mini App phải được kích hoạt thì `getAccessToken` mới chạy | `KET-QUA.md` L28; `README.md` L93 | AD-6, cấu hình từng môi trường | F-05 |
| 2 | Graph trả HTTP 200 cả khi lỗi; thân có trường ngoài tài liệu (`is_sensitive`) | `KET-QUA.md` L28, L35 | `integrations/zalo`, AD-27 quy tắc 8 | F-05 |
| 3 | Graph không bắt buộc `appsecret_proof` với Zalo App đang dùng | `KET-QUA.md` L30 | AD-6 | F-02 |
| 4 | Đổi token cần `access_token`, `code`, `secret_key`; token dùng một lần, hạn 2 phút; số và tọa độ là chuỗi | `ZaloLoginSpike.java` L141–142; `README.md` L211; `KET-QUA.md` L66 | AD-6 quy tắc 3, hai endpoint ở AD-24 quy tắc 2 | F-14 |
| 5 | Quyền API chỉ được xét cùng một phiên bản gửi xét duyệt; gửi phiên bản cần xác thực chủ sở hữu. Tài khoản Admin, Developer và người dùng thử dùng được mọi API không cần duyệt | `README.md` L177–185 | AD-6 quy tắc 4, dòng `pilot`, Deferred | F-03 |
| 6 | `chooseImage` trả blob URL cùng origin `https://h5.zdn.vn`; ảnh album có thể là PNG 7,19 MB; ảnh chụp trong `chooseImage` không có GPS | `KET-QUA.md` L65, L68 | AD-14 quy tắc 1, 7, 9 | F-07, F-08 |
| 7 | `openMediaPicker`: Zalo gửi `application/octet-stream`, không có `Authorization`, vẫn nén ảnh khi `compressLevel: 0`, trả nguyên thân JSON của server dưới dạng chuỗi | `KET-QUA.md` L65 | Phương án dự phòng của S1 | F-07 |
| 8 | `zmp start -D` không chạy trên iPhone 13 (iOS 18.7); bản deploy đóng cứng URL API; ba story dùng 3/300 lượt trong một ngày | `README.md` L92, L94; `KET-QUA.md` L85 | Dòng `local`, R2 | F-12 |
| 9 | `nativeStorage` trả `-1404` trong trình giả lập của `zmp start`, trái ghi chú của zmp-sdk | `README.md` L277 | AD-5 quy tắc 5, AD-19 | F-12 |
| 10 | `zmp-cli` 4.x chỉ nhận dự án khi có `zmp-cli.json`; dòng S7 của spine (L760) mới nhắc `app-config.json` | `README.md` L91 | Structural Seed, S7 | Ghi thêm vào dòng S7 |
| 11 | `@googlemaps/js-api-loader` 2.1.3 chỉ nhận khóa ở lần `setOptions` đầu; đổi khóa phải mở lại Mini App | `spec-0-3` L95; `main.jsx` L96, L113–118 | AD-21 quy tắc 2 (khóa tới client qua `/config`): phải có khóa trước lần nạp bản đồ đầu | Ghi thêm vào AD-21 |
| 12 | Preflight CORS phải cho `Authorization`; thiếu thì chỉ điện thoại thất bại | `spec-0-2` L112; `ZaloLoginSpike.java` L74 | AD-22 quy tắc 2 | F-06 |
| 13 | ngrok bản miễn phí cần header `ngrok-skip-browser-warning`; trang inspector của ngrok lưu nguyên request (ảnh còn GPS, token) | `KET-QUA.md` L29; `README.md` L165 | Dòng `local`; AD-22 quy tắc 4 áp cả cho công cụ dev | F-12 |
| 14 | Toàn bộ kết quả đạt đến từ một máy iPhone; chưa có quan sát trên Android | `KET-QUA.md` L18, L49 | Mọi dòng S đã đạt | F-11 |

## 5. Các thẻ `[ASSUMPTION]`

| Thẻ | Dòng | Từ 16/11 tới nay | Kết luận |
| --- | --- | --- | --- |
| AD-1 quy tắc 4: client Dart bằng OpenAPI Generator, `dart-dio` | L81 | Không có bằng chứng mới. `epic-0-context.md` L57 chép lại như quyết định | Vẫn là giả định (F-16) |
| AD-2 quy tắc 7: nội dung Nhóm chỉ có khi Nhiệm vụ còn mở | L96 | Không có gì | Vẫn là giả định, không có nguồn PRD (F-17) |
| AD-2 quy tắc 8: Lãnh đạo đọc qua hai route riêng dưới `/officer` | L97 | `chot` L199 vẫn "chờ nhóm xác nhận" | Vẫn là giả định (F-17); thêm lỗ hổng F-10 |
| AD-6 quy tắc 4: "đăng ký" là bước cung cấp số điện thoại | L139 | `chot` L168: "cần báo GVHD"; PRD §14.1 câu 40 (L1288): "Báo GVHD cách hiểu "đăng ký"". Không thấy câu trả lời. S2 cho thấy bước này làm được về kỹ thuật với tài khoản Developer | Cách hiểu chưa được GVHD xác nhận; tính khả thi mới kiểm một nửa (F-03) |
| AD-14 quy tắc 9: đọc EXIF ở client | L242 | S10 đạt, chỉ ảnh album có vị trí | Xác nhận có điều kiện (F-08) |
| AD-22 quy tắc 2: origin thật | L334 | S5 đạt: `https://h5.zdn.vn`, iOS | Xác nhận, chỉ iOS (F-06) |

## 6. Từng AD đã sửa so với chot mục 8–9 và FR được bind

| AD | Khớp nguồn | Lệch, thiếu hoặc không có nguồn |
| --- | --- | --- |
| AD-2 | Quy tắc 8, 9 khớp quyết định 31, 32 (`chot` L179–180), FR-18 (PRD L552), FR-36 (L819), FR-37 (L828), FR-61 (L790), FR-62 (L806). Quy tắc 2 khớp FR-34 (L756) | F-10 (FR-13 L501). F-17 (hai giả định). F-22 (Binds thiếu FR-13) |
| AD-4 | Quy tắc 1–3 khớp quyết định 31 và bốn điều PRD suy ra (`chot` L186–189), FR-14 (L514), FR-16 (L531, L535), FR-17, FR-18 (L554), FR-41 (L891), FR-51 (L960), FR-52 (L968, L972), FR-56 (L945), NFR-4 (L1047) | F-09 (FR-38 L849). F-20 (quy tắc 4 không có nguồn PRD). F-24 |
| AD-6 | Quy tắc 1–3 khớp FR-1 (L315) và `chot` mục 4 (L105); quy tắc 4 khớp quyết định 29 và FR-1 (L313, L316) | F-02 (thiếu quy tắc proof). F-03 (đường số tự nhập). F-05 (quy tắc 5 lỗi thời). F-14. F-22 |
| AD-10 | Quy tắc 5, 7, 8 khớp FR-32 (L736), FR-34 (L754–757), FR-51 (L961), FR-63 (L880), quyết định 37, 38 | F-18 (FR-33 L746) |
| AD-11 | Quy tắc 2 khớp quyết định 30, FR-10 (L440), FR-9 (L427), FR-60 (L482), addendum L49–50 | F-22 (Binds thiếu quyết định 30). Không thấy lệch nội dung |
| AD-14 | Quy tắc 9 khớp quyết định 28 và FR-7 (L383–385); quy tắc 1, 4 khớp FR-29 (L700), NFR-7 (L1050), NFR-10 | F-07, F-08 |
| AD-15 | Quy tắc 2 khớp FR-37 (L828), FR-41 (L890, L892), quyết định 40; quy tắc 3 khớp FR-41 (L891), FR-61 (L792) | Không thấy lệch |
| AD-21 | Khớp quyết định 26, NFR-8 (L1051), FR-8 (L398) | Quy tắc 1, 2 phần Mini App chờ S6 (F-04). F-21. F-13 |
| AD-22 | Quy tắc 3 khớp NFR-8 và PRD §8.1 (L1068); quy tắc 2 khớp `chot` L103 | F-06 |
| AD-23 | Khớp quyết định 27, PRD §6 (L1012–1015), addendum L46–51. Hạn "trước khi huấn luyện" khớp PRD §14 câu 34 | Không thấy lệch. M5 vẫn mở, chưa có xác nhận của GVHD trong đầu vào |
| AD-26 | Quy tắc 2 khớp PRD §8.1 (L1064); ba môi trường khớp quyết định 9, 11 | F-19 |

## 7. Tác động tới backend

- **Đã mở khóa:** story 0.10 (`/uploads` theo AD-14 quy tắc 1, không cần vé) và phần Zalo của Epic 1 story 1-8 (`POST /auth/zalo`). Danh sách origin CORS cho story 0.16 đã có.
- **Không bị S6, S7, S8 chặn:** chuỗi 0.4 đến 0.11 và 0.15.
- **Cần chốt trước khi viết code:** F-02 (gửi proof), F-03 (khi nào nhận số tự nhập; chặn đặc tả story 1-9), F-06 (header CORS), F-09 (xuất CSV chỉ dưới `/admin`), F-10 (danh sách Nhóm nguy hại của Cán bộ phường), F-14 (thân request của hai endpoint đổi token), F-17 (guard của hai route `/officer` cho Lãnh đạo).
- **Dữ kiện mới cho `integrations/zalo`:** Graph trả HTTP 200 cả khi lỗi; thân có trường lạ (`is_sensitive`), hợp với bản JsonMapper nới lỏng ở AD-27 quy tắc 8; số và tọa độ là chuỗi; token đổi dùng một lần, hạn 2 phút; mã lỗi đã ghi ở `README.md` L210.

## 8. `status: final` còn đúng không

Không. Lý do, xếp theo mức ảnh hưởng: ba đợt sửa sau bản 11/11 chưa qua kiểm độc lập (spine tự ghi, và ngày của các file review xác nhận); mục rủi ro và AD-6 quy tắc 5 nói ngược thực tế; ba điểm kiểm của Mini App chưa chạy; một nhánh của FR-1 (số tự nhập) chưa có quy tắc phía backend; còn bốn thẻ giả định chưa ai xác nhận. Phần lõi backend (AD-7 đến AD-9, AD-12, AD-13, AD-16 đến AD-20, AD-25, AD-27) không bị đầu vào nào trong review này chạm tới.

## 9. Ghi chú chưa kiểm chứng (không tính là phát hiện)

- FR-36 viết "bản đồ mật độ phản ánh"; spine không nói vẽ mật độ bằng thành phần nào của Maps JavaScript API. Theo trí nhớ của người review, Google đã công bố ngừng lớp Heatmap của API này; chưa tra lại. Nên tra trước khi làm story bản đồ điểm nóng.
- Hành vi trên Android của `chooseImage`, EXIF và origin: chưa có quan sát nào (F-11).
- Graph có từ chối access token của một Zalo App khác không: spike chưa thử (F-02).

## 10. Đếm

| Mức | Số | Mã |
| --- | --- | --- |
| critical | 0 | — |
| high | 4 | F-01, F-02, F-03, F-04 |
| medium | 10 | F-05 đến F-14 |
| low | 11 | F-15 đến F-25 |
