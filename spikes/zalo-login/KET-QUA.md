# Kết quả spike Story 0.1: đăng nhập Zalo

Cách chạy: [`README.md`](README.md).

**Quy tắc:** nếu S0 `Không đạt` thì dừng mọi story phụ thuộc đăng nhập Zalo (Story 0.2, 0.3, 0.13 và FR-1 của Epic 1), hỏi Zalo, và đưa FR-1 về cho nhóm xét. Không có phương án dự phòng nào còn thỏa FR-1 (AD-6 quy tắc 5).

## Thông tin lần chạy

| Mục | Giá trị |
| --- | --- |
| Ngày chạy | `22/11/2026` |
| Người chạy | `<họ tên>` |
| Người đứng tên Zalo App / Mini App (M6) | `Trần Anh Quân` |
| Mini App ID | `2834270151776967659` |
| Zalo App ID | `3500279034128203381` |
| `zmp-sdk` | `2.53.4` (theo `spikes/zalo-login/pnpm-lock.yaml`) |
| `zmp-cli` | `4.0.7` |
| Điện thoại | `iPhone 13 , ios 18.7` |
| Phiên bản Zalo | `<x.y.z>` |
| Cách mở Mini App | Deploy Development `zdev-fa897b20` (22/11/2026, quota 1/300). Lý do: quét QR của `zmp start -D` (zmp-cli 4.0.7) trên iPhone 13 / iOS 18.7 thì kẹt ở màn khởi động; log dev server cho thấy Zalo không gọi tới tunnel `*.mini.123c.vn` lần nào |

## Kết quả

Trạng thái: `Đạt` / `Không đạt` / `Chưa chạy`.

| Điểm | Câu hỏi | Trạng thái | Bằng chứng | Phương án chọn |
| --- | --- | --- | --- | --- |
| S0 | `getAccessToken` trên bản Development, backend gọi `/v2.0/me` nhận được `id` | Đạt | Lần 1 (22/11/2026, `zdev-fa897b20`): `Lỗi: Login failed: Zalo app has not been activated`; lỗi ở bước SDK, backend không nhận POST. <br> Lần 2 (22/11/2026, sau khi kích hoạt Zalo App `3500279034128203381`): log backend `OPTIONS` rồi `POST /spike/zalo/me origin=https://h5.zdn.vn`; Graph trả `{"error":0,"message":"Success","id":"…2591","is_sensitive":false}` | Mini App gọi `getAccessToken`, gửi token lên backend; backend gọi `GET https://graph.zalo.me/v2.0/me?fields=id` lấy `id`, không tin `id` từ client |
| S3 | Điện thoại gọi backend trên máy dev: IP LAN, ngrok | Đạt | IP LAN: chưa thử <br> ngrok: Ping từ iPhone qua `https://<tên>.ngrok-free.dev` thành công; log backend `OPTIONS /spike/ping origin=https://h5.zdn.vn` rồi `GET /spike/ping origin=https://h5.zdn.vn` (22/11/2026) | ngrok (HTTPS), gửi header `ngrok-skip-browser-warning` |
| S4 | `appsecret_proof`: biến thể nào nhận `id` (`header-proof`, `no-proof`, `query-proof`) | Đạt | Cùng lần bấm ở S0 lần 2, cả ba HTTP 200 và cùng `id` `…2591`: <br> header-proof: `error 0, Success` <br> no-proof: `error 0, Success` <br> query-proof: `error 0, Success` <br> Kết luận: với Zalo App này, Graph **không bắt buộc** `appsecret_proof` (trái tài liệu "bắt buộc từ 01/01/2024"). Vì Graph nhận cả khi thiếu proof nên **chưa kiểm được** công thức proof có đúng không | Vẫn gửi proof ở header `appsecret_proof` (HMAC-SHA256 hex, khóa App Secret, dữ liệu access token) như tài liệu; không dựa vào việc Graph đang bỏ qua proof |
| S5 | Origin thật webview gửi tới backend | Đạt | `origin` backend nhận: `https://h5.zdn.vn` (bản deploy Development `zdev-fa897b20`, iPhone 13 / iOS 18.7, 22/11/2026) <br> `Trang:` trên màn hình: | Danh sách CORS cho `deploy/`: `https://h5.zdn.vn`. Dev server của zmp-cli còn cho phép `zbrowser://h5.zdn.vn` (chưa quan sát trên máy thật) |

## Ghi chú

- Graph trả HTTP 200 cả khi từ chối; phân biệt bằng `body` có `id` hay `error`. Thử với token giả từ máy dev (22/11/2026): cả ba biến thể trả `{"error":452,"message":"Session key invalid..."}`, tức backend gọi tới Graph được.
- Che token và secret trong mọi bằng chứng; `id` Zalo chỉ giữ 4 ký tự cuối.

## Kết quả Story 0.2: ảnh, số điện thoại, vị trí, EXIF

Cách chạy: [`README.md`](README.md) mục 7.

### Thông tin lần chạy

| Mục | Giá trị |
| --- | --- |
| Ngày chạy | 22/11/2026 |
| Người chạy | `<họ tên>` |
| Tài khoản chạy thử | Developer (`<4 ký tự cuối id Zalo>`) |
| Điện thoại | `<máy, hệ điều hành>` |
| Phiên bản Zalo | `<x.y.z>` |
| Bản deploy | `zdev-6abc4259` (22/11/2026, quota `2/300`) |
| Ảnh thử | Camera: chụp ngay trong `chooseImage`. Album lần 1: ảnh PNG trong thư viện (không có EXIF). Album lần 2: ảnh có vị trí trong thư viện |

### Kết quả

Trạng thái: `Đạt` / `Không đạt` / `Chưa chạy`.

**Quy tắc:**
- S1 `Không đạt` với `fetch` + `FormData`: ghi phương án `openMediaPicker` với `serverUploadUrl` (vé dùng một lần trong `?ticket=`, vì Zalo tự POST, không mang header của Mini App) và dạng JSON server đã thử (`{"error":0,"message":"Success","data":{"urls":[...]}}`), kèm việc Mini App có nhận lại nguyên thân đó trong `data` không.
- S10 ảnh mất GPS (`EXIF GPS: không` với ảnh đã kiểm có GPS ở [`README.md`](README.md) mục 7.3): ghi "nhánh EXIF của FR-7 không có dữ liệu". GPS chỉ kết luận từ dòng `EXIF GPS` trên màn hình (cách 1 tải đúng blob đó lên, so `bytes` của phần `file` bằng `size`). `exifMarker` của backend chỉ cho biết khối `Exif\0\0` (JPEG/HEIC) còn hay không, không nói gì về GPS, và luôn `false` với PNG; ở cách 2 không có cách kết luận GPS.
- S2: kết quả chạy là của tài khoản **Developer**, không phải Người dân thật (SDK không chặn Developer/Admin). Xét duyệt quyền tách sang story riêng (xem dòng S2 xét duyệt); S2 của story này đóng với kết quả chạy của Developer.

| Điểm | Câu hỏi | Trạng thái | Bằng chứng | Phương án chọn |
| --- | --- | --- | --- | --- |
| S1 | Ảnh từ `chooseImage` tải lên backend bằng `fetch` + `FormData` kèm `Authorization`; nếu không thì `openMediaPicker` + `serverUploadUrl` | Đạt | `chooseImage` trả `filePaths` dạng `blob:https://h5.zdn.vn/<uuid>` (khác blob URL của `tempFiles[0].path`, cùng `size`); `fetch(path)` status 200; preflight CORS từ `https://h5.zdn.vn` qua; backend nhận `authorization.present: true` (12 ký tự) và phần `file`. <br> Camera: blob `image/jpeg` 1.834.471 byte = `bytes` backend, `magic` `jpeg`. <br> Album: blob `image/png` 7.193.954 byte = `bytes` backend, `magic` `png`; ảnh có vị trí: blob `image/jpeg` 2.867.091 byte = `bytes` backend, `magic` `jpeg`. <br> Cách 2 (chạy thêm để đối chiếu): `openMediaPicker` + `serverUploadUrl?ticket=30nadf6q`; Zalo POST không có `Authorization`, phần `file` `filename` `1795347559917.jpg`, `contentType` `application/octet-stream`, 204.039 byte, `magic` `jpeg`, `exifMarker` true; Mini App nhận lại nguyên thân JSON trong `data` (chuỗi) và parse được. | Cách 1: `chooseImage` → `fetch(path).blob()` → `FormData` + `Authorization` tới `/uploads`. Cách 2 dùng được làm dự phòng; lưu ý Zalo gửi `application/octet-stream` nên backend phải nhận diện ảnh theo byte đầu, không theo `Content-Type`, và ảnh bị nén dù `compressLevel: 0`. |
| S2 | `getPhoneNumber`, `getLocation` trên bản Development (tài khoản Developer) | Đạt (tài khoản Developer) | Số điện thoại: token có (566 ký tự); `/v2.0/me/info` HTTP 200, `{"data":{"number":"…870"},"error":0,"message":"Success"}`. <br> Vị trí: token có (756 ký tự); HTTP 200, `{"data":{"provider":"gps","latitude":"16.05","longitude":"108.23","timestamp":"1795347614736"},"error":0,"message":"Success"}` (đã che). Thân Graph đúng dạng tài liệu: `number`, `latitude`, `longitude` là chuỗi. | Token từ SDK, backend đổi qua `GET https://graph.zalo.me/v2.0/me/info` với `access_token`, `code`, `secret_key`. Hành vi với Người dân thật chờ story xét duyệt quyền. |
| S2 xét duyệt | Zalo duyệt quyền `getPhoneNumber`, `getLocation` cho Mini App `2834270151776967659` | Chưa chạy | Tách khỏi story 0.2 (22/11/2026): chưa gửi được vì quyền chỉ xét cùng một phiên bản gửi xét duyệt, và Mini App "Chưa được xác thực" chủ sở hữu nên không submit phiên bản được. Chi tiết: [`README.md`](README.md) mục 7.5. | Xét duyệt quyền làm ở story riêng, sau khi xác thực chủ sở hữu |
| S10 | Ảnh chọn bằng `chooseImage` còn tọa độ EXIF | Đạt (chỉ ảnh album có vị trí) | Album, ảnh có vị trí: blob `image/jpeg` 2.867.091 byte, `EXIF GPS: có: 16.05, 108.25`, `exifMarker` true; backend nhận đúng số byte đó, nên GPS còn sau khi tải lên bằng cách 1. <br> Album, ảnh PNG: `EXIF GPS: không`, `exifMarker` false (ảnh PNG vốn không có EXIF). <br> Camera chụp ngay trong `chooseImage`: `EXIF GPS: không`, `exifMarker` true (còn khối EXIF, không có GPS). | FR-7 dùng GPS trong EXIF khi Người dân chọn ảnh có vị trí từ album; ảnh chụp mới trong Mini App không có GPS, nên vị trí lấy bằng `getLocation`. Đọc EXIF trên đúng blob trước khi nén. |

## Kết quả Story 0.3: bản đồ, workspace, bản nháp

Cách chạy: [`README.md`](README.md) mục 8.

### Thông tin lần chạy

| Mục | Giá trị |
| --- | --- |
| Ngày chạy | `<dd/mm/yyyy>` |
| Người chạy | `<họ tên>` |
| Tài khoản chạy thử | Developer (`<4 ký tự cuối id Zalo>`) |
| Điện thoại | `<máy, hệ điều hành>` |
| Phiên bản Zalo | `<x.y.z>` |
| pnpm / Node / zmp-cli | `10.32.1` / `26.13.0` / `4.0.7` (máy deploy; kiến trúc ghim pnpm 12) |
| `@googlemaps/js-api-loader` / React gói thử | `2.1.3` / `19.3.1` |
| Bản deploy | `zdev-ccf1c455` (22/11/2026, quota Development `3/300`). Chạy S8: `zdev-d3798228` (08/12/2026, quota Development `1/300` tháng 12), deploy lại vì không mở được bản cũ: trang Quản lý phiên bản không liệt kê bản Development |
| Khóa Maps đã thử | Giới hạn referrer: `<referrer đã đặt>`; không giới hạn: `<có / không thử>` |

### Kết quả

Trạng thái: `Đạt` / `Không đạt` / `Chưa chạy`.

**Quy tắc:**
- S6 `Không đạt` (bản đồ không hiện trong webview, hoặc khóa giới hạn referrer không nhận origin của Mini App mà không có cách giới hạn khác chấp nhận được, hoặc gói vượt 10 MB / file vượt 3 MB): ghi phương án Leaflet 1.9.4 với lớp raster, chỉ trong `apps/mini-app`; phương án này lệch đơn đăng ký (Google Maps) nên **báo GVHD** và ghi ngày báo, câu trả lời.
- S7 `Không đạt` (`zmp-cli` không chạy, không build hoặc không deploy được từ trong workspace, hoặc gói React 19 kéo React của Mini App lệch khỏi 18.2.0): ghi phương án đưa `apps/mini-app` ra ngoài workspace pnpm và tự sinh kiểu từ `contracts/openapi.json`.
- S7 chỉ đúng với phiên bản pnpm ghi ở "Thông tin lần chạy". Nếu lần chạy đó không dùng pnpm 12 (bản kiến trúc ghim), ghi rõ trong dòng S7 là chưa kiểm với pnpm 12.
- S8: phần nào `mất` sau khi tắt hẳn thì nháp chỉ giữ những phần còn. Ảnh base64 không còn (hoặc làm mất nháp chữ khi đầy 5 MB) thì nháp chỉ giữ chữ, vị trí, `uploadId` (ảnh tải lên trước, nháp giữ id).

| Điểm | Câu hỏi | Trạng thái | Bằng chứng | Phương án chọn |
| --- | --- | --- | --- | --- |
| S6 | Maps JavaScript API qua `@googlemaps/js-api-loader` chạy trong webview Zalo; khóa giới hạn referrer nhận origin Mini App; gói < 10 MB, file < 3 MB | Chưa chạy; từ 29/12/2026 không chạy với Google Maps nữa, kiểm lại bằng MapLibre ở Story 2.3 | Kích thước đo trên máy dev lúc viết spike (22/11/2026, chưa phải bản deploy): `www/` 3 file, tổng 346.790 byte (0,35 MB), file lớn nhất `assets/index.*.module.js` 346.157 byte. Phần bản đồ: `<dòng Trang:, kết quả nút Bản đồ với từng khóa>` | `<điền>` |
| S7 | `zmp-cli` chạy, build, deploy được khi Mini App nằm trong workspace pnpm cạnh gói React 19 | Đạt (pnpm 10.32.1; chưa kiểm với pnpm 12) | Máy dev lúc viết spike (22/11/2026, chưa deploy; pnpm 10.32.1, **chưa kiểm với pnpm 12**): `pnpm install --frozen-lockfile` và `pnpm -r build` qua cả hai gói; `node react19-probe/check.mjs` in `19.3.1`; `zmp start` từ `mini-app/` mở được, màn hình in `React: 18.2.0`. Deploy: `zmp deploy -p -m "spike 0.3"` từ `mini-app/` trong workspace thành công, bản `zdev-ccf1c455` (22/11/2026), gói `www/` 347.350 byte. Deploy lại từ `mini-app/` trong workspace ngày 08/12/2026: bản `zdev-d3798228` (zmp-cli 4.0.7, vite build `index.*.module.js` 346,46 kB). Điện thoại (08/12/2026): màn hình in `React: 18.2.0`, `Trang: https://h5.zdn.vn/zapps/2834270151776967659/` | Giữ `apps/mini-app` trong workspace pnpm; ghi rõ chưa kiểm với pnpm 12 |
| S8 | Nháp (chữ, vị trí, `filePath`, ảnh base64) lưu bằng `nativeStorage` còn gì sau khi đóng Mini App / tắt hẳn Zalo | Đạt (lượt đóng Mini App, lượt tắt hẳn Zalo); lượt ảnh lớn chưa chạy | Trình giả lập `zmp start` trên máy dev: `nativeStorage` báo `-1404 This API is not supported in this version of Zalo`, nên chỉ kiểm được trên điện thoại. <br> **Nháp: lưu** (`zdev-d3798228`, 08/12/2026 20:25): nháp 160 ký tự; `fetch(filePath)` 200, `blob size` 2.501.072; `Ảnh base64: đã lưu: 3334787 ký tự`; `Nháp chữ còn sau khi ghi ảnh: true`; `getStorageInfo` `currentSize` 3257,27 / `limitSize` 5120. <br> **Tắt hẳn Zalo rồi Nháp: đọc** (20:27): `Chữ: còn` (chuỗi rỗng, ô chữ để trống lúc lưu); `Vị trí: còn {"lat":15.98,"lng":108.215}`; `filePath: còn: blob:https://h5.zdn.vn/…` nhưng `fetch(filePath)` lỗi `{"message":"Load failed"}`; `Ảnh base64: còn: 3334787 ký tự`; `currentSize` 3257,27. Màn lưu của chính lượt này không chụp (blob URL khác màn 20:25, cùng độ dài base64). <br> Lượt đọc trước đó (20:23, sau tắt hẳn Zalo): `Ảnh base64: mất`, `currentSize` 0,63; không có màn lưu tương ứng nên không rõ ảnh đã lưu được chưa. <br> **Lượt đóng Mini App** (nút ⏻, 08/12/2026 20:30, màn lưu và màn đọc cùng `blob:…/dc700a40…`): Nháp: lưu với chữ `S8`: nháp 162 ký tự; `fetch(filePath)` 200, `blob size` 2.501.072; `Ảnh base64: đã lưu: 3334787 ký tự`; `Nháp chữ còn sau khi ghi ảnh: true`; `currentSize` 3257,27. Mở lại, Nháp: đọc: `Chữ: còn: S8`; `Vị trí: còn`; `filePath: còn` nhưng `fetch(filePath)` lỗi `{"message":"Load failed"}`; `Ảnh base64: còn: 3334787 ký tự`; `currentSize` 3257,27. Blob URL mất ngay cả khi chỉ đóng Mini App. <br> Lượt ảnh ≥ 4 MB: chưa chạy | `filePath` (blob URL) không dùng được sau khi đóng Mini App hoặc tắt Zalo: nháp không giữ `filePath`. Ảnh base64 ~3,3 triệu ký tự còn sau khi tắt hẳn Zalo nhưng chiếm ~3,2/5 MB, nên một ảnh lớn sẽ vượt giới hạn. Phương án: nháp giữ chữ, vị trí, `uploadId` (ảnh tải lên trước, nháp giữ id); không lưu ảnh base64 trong `nativeStorage` |
| S9 | Zalo `id` của Người dân có đổi không (đổi số điện thoại, cài lại Zalo...) | Không kiểm được bằng spike | Không dựng được tình huống `id` đổi trong phạm vi spike | Hệ quả nếu `id` đổi: Người dân mất liên kết với phản ánh cũ. Ghi nhận là rủi ro đã biết |

## S6 Story 2.3 — MapLibre trên điện thoại thật

Trạng thái: **Chưa chạy**. Không ghi Đạt khi chưa mở Mini App Development trên điện thoại thật.

Câu hỏi theo description 29/12/2026: bản đồ MapLibre có hiện không; WebGL/worker/Range `/map/`; dung lượng gói app dưới 10 MB; file lớn nhất dưới 3 MB. Origin Zalo đã ghi ở S7: `https://h5.zdn.vn`.

Nếu S6 không đạt: Leaflet 1.9.4 cùng `protomaps-leaflet`, đọc cùng file PMTiles. Chưa kết luận thì không thêm Leaflet.
