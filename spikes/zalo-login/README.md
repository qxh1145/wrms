# Spike Story 0.1: đăng nhập Zalo trên bản Development

Bộ spike vứt đi được, chỉ sống trên `develop` (không nằm trong lệnh đồng bộ sang `main`). Trả lời bốn điểm kiểm của kiến trúc:

| Điểm | Câu hỏi |
| --- | --- |
| S0 | `getAccessToken` trên bản Development, rồi backend gọi Graph `/v2.0/me` có nhận được `id` không |
| S3 | Điện thoại gọi backend trên máy dev bằng cách nào (IP LAN hay tunnel HTTPS) |
| S4 | `appsecret_proof`: đúng công thức chưa, đặt ở header hay query, có bắt buộc không |
| S5 | Origin thật mà webview gửi tới backend |

Kết quả ghi vào [`KET-QUA.md`](KET-QUA.md).

```
spikes/zalo-login/
  backend/ZaloLoginSpike.java   server một file, chỉ dùng JDK
  mini-app/                     Mini App một màn hình: nút Ping, nút Đăng nhập
  KET-QUA.md                    kết quả từng điểm
```

## 1. Tài khoản Zalo (M6)

Người đứng tên Zalo App / Mini App: `<điền họ tên, số Zalo>`

Mini App đã tạo: ID `2834270151776967659`.

1. **Zalo App và App Secret.** Đăng nhập [developers.zalo.me](https://developers.zalo.me) bằng tài khoản đứng tên, mở ứng dụng gắn với Mini App trên (xem ở trang quản lý Mini App), vào phần cài đặt và chép **Khóa bí mật của ứng dụng** (App Secret). Không dán secret vào repo, chat nhóm hay ảnh chụp.
2. **Mini App.** Nếu cần tạo lại: [mini.zalo.me/developers](https://mini.zalo.me/developers) → tạo Mini App → lấy Mini App ID.
3. **Tài khoản Developer.** Ở [trang vai trò](https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/roles), thêm tài khoản Zalo của người sẽ chạy thử với vai trò Developer (hoặc Admin). Bản Development chỉ mở được bằng tài khoản có vai trò.

## 2. Cài đặt máy dev

Cần JDK 21 trở lên, Node, pnpm, ngrok (đã đăng nhập `ngrok config add-authtoken ...`).

```bash
npm install -g zmp-cli        # hoặc: pnpm add -g zmp-cli
zmp --version                 # ghi phiên bản vào KET-QUA.md

cd spikes/zalo-login/mini-app
cp env.example .env           # .env bị .gitignore bỏ qua
pnpm install
zmp login                     # quét QR bằng Zalo của tài khoản Developer; ghi ZMP_TOKEN vào .env
```

## 3. Chạy backend

```bash
java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest   # in "selftest ok"

export ZALO_APP_SECRET='<App Secret>'   # gõ ở terminal, không ghi vào file
PORT=8080 java spikes/zalo-login/backend/ZaloLoginSpike.java
```

**Cổng bận:** trên macOS, spike nghe `0.0.0.0:8080` vẫn khởi động được khi app khác đã giữ `127.0.0.1:8080` (ví dụ Easydict), nhưng `curl localhost:8080` lại đi vào app kia. Kiểm trước bằng `lsof -nP -iTCP:8080 -sTCP:LISTEN`; nếu bận thì đặt `PORT=8081` và dùng `ngrok http 8081`.

Backend in mỗi request một dòng `METHOD path origin=...`. Không in token, proof hay thân trả về của Graph.

| Route | Kết quả |
| --- | --- |
| `GET /spike/ping` | `origin`, `host`, `forwardedProto` mà backend nhận |
| `POST /spike/zalo/me` `{"accessToken":"..."}` | `origin` và `results` gồm `header-proof`, `no-proof`, `query-proof`, `bad-proof` (proof cố ý sai); mỗi cái có `status` và `body` (thân Graph) hoặc `error` (lỗi mạng, timeout) |
| `OPTIONS *` | 204, phản chiếu `Origin` |

Kiểm nhanh không cần điện thoại:

```bash
curl -i -X OPTIONS -H 'Origin: https://h5.zdn.vn' localhost:8080/spike/zalo/me   # 204
curl -X POST localhost:8080/spike/zalo/me -d '{}'                                # 400 MISSING_TOKEN
```

## 4. Điện thoại gọi backend (S3)

Thử lần lượt, ghi cả hai vào `KET-QUA.md`:

1. **IP LAN.** Máy dev và điện thoại cùng Wi-Fi. Lấy IP (`ipconfig getifaddr en0` trên macOS), đặt `VITE_API_BASE=http://<IP>:8080` trong `mini-app/.env`. Trang Mini App chạy HTTPS nên lời gọi `http://` nhiều khả năng bị chặn (mixed content); đó cũng là một kết quả cần ghi.
2. **ngrok.** Chạy `ngrok http 8080`, đặt `VITE_API_BASE=https://<tên>.ngrok-free.app`. Mini App gửi header `ngrok-skip-browser-warning` để bỏ trang cảnh báo của ngrok bản miễn phí. Nếu Ping trả về HTML thay vì JSON, ghi lại và chụp màn hình.

Đổi `VITE_API_BASE` thì dừng rồi chạy lại `zmp start -D`.

## 5. Mở Mini App trên điện thoại

```bash
cd spikes/zalo-login/mini-app
zmp start -D        # in mã QR; quét bằng Zalo của tài khoản Developer
```

**Hạn chế deploy** (`zmp deploy`): hạn mức 300 lượt/tháng dùng chung cả dự án. Thử `zmp start -D` trước; nếu không chạy được thì deploy bản Development và ghi lý do vào `KET-QUA.md`. Trên iPhone 13 / iOS 18.7 `zmp start -D` không chạy được (xem dưới), nên Story 0.2 và 0.3 chạy bằng `zmp deploy -p`, mỗi story một lượt (mục 7.4 và 8.3).

Kinh nghiệm lần chạy 22/11/2026:

- `zmp-cli` 4.x chỉ nhận dự án khi có `zmp-cli.json` (đã có trong `mini-app/`); thiếu thì báo `This is not ZMP project`.
- Trên iPhone 13 / iOS 18.7, quét QR của `zmp start -D` thì kẹt ở màn khởi động; log dev server (`[dev] ...`) cho thấy Zalo không gọi tới tunnel. Đã chuyển sang `zmp deploy -p -m "<mô tả>"` (bản Development) và chạy được.
- `getAccessToken` báo `Login failed: Zalo app has not been activated` cho tới khi kích hoạt Zalo App ở developers.zalo.me.
- Bản deploy đóng cứng `VITE_API_BASE` lúc build: đổi URL ngrok thì phải build và deploy lại.

Màn hình có dòng `Trang:` (origin của trang Mini App), nút **Ping** và nút **Đăng nhập**; JSON trả về in ngay bên dưới.

## 6. Bằng chứng cần thu

Ảnh chụp và log dán vào `KET-QUA.md` (hoặc lưu cạnh file, đặt tên `S0-*.png`...). Che token, secret; với `id` Zalo chỉ để lại 4 ký tự cuối.

| Điểm | Làm gì | Chụp / chép gì |
| --- | --- | --- |
| S0 | Bấm **Đăng nhập** | Màn hình JSON; dòng log backend tương ứng. **Đạt** khi ít nhất một biến thể có `body` chứa `"id"`. Nếu trả 400 `MISSING_TOKEN` thì `getAccessToken` đã trả chuỗi rỗng hoặc `undefined`: ghi S0 không đạt ở bước SDK. Nếu màn hình hiện `Lỗi: ...` thì SDK hoặc mạng đã ném lỗi; chép nguyên văn |
| S4 | Cùng lần bấm ở S0 | So `body` của bốn biến thể. `bad-proof` gửi proof cố ý sai: bị từ chối trong khi `header-proof` nhận `id` thì công thức proof đúng; vẫn nhận `id` thì Graph bỏ qua proof và công thức chưa được kiểm. Graph trả HTTP 200 cả khi lỗi, nên xem `body` có `id` hay `error`. Mới thấy `452` (token giả); mã lỗi khác chép nguyên văn vào `KET-QUA.md`. Kết luận: proof đặt ở đâu thì nhận, không proof có bị từ chối không |
| S3 | Bấm **Ping** với từng cách ở mục 4 | Màn hình kết quả (JSON, lỗi `Failed to fetch`, hay HTML); cách nào chạy được |
| S5 | Bấm **Ping** | Giá trị `origin` trong JSON, dòng `Trang:` trên màn hình, dòng log `origin=...` của backend |

Lưu ý S5: khi chạy `zmp start -D`, trang có thể được nạp từ tunnel của `zmp-cli` nên origin có thể khác origin của bản đã deploy (`https://h5.zdn.vn` theo tra cứu cũ). Ghi đúng origin quan sát được và nói rõ là bản `-D`.

## 7. Story 0.2: ảnh, số điện thoại, vị trí, EXIF (S1, S2, S10)

Dùng chung bộ spike trên (cùng Mini App ID, cùng backend, cùng cách deploy). Kết quả ghi vào bảng Story 0.2 trong [`KET-QUA.md`](KET-QUA.md).

| Điểm | Câu hỏi |
| --- | --- |
| S1 | Ảnh từ `chooseImage` có tải lên backend được bằng `fetch` + `FormData` kèm `Authorization` không; nếu không, `openMediaPicker` với `serverUploadUrl` có thay được không |
| S2 | `getPhoneNumber`, `getLocation` trả gì trên bản Development, và Zalo có duyệt quyền hai API này cho Mini App không |
| S10 | Ảnh chọn bằng `chooseImage` còn tọa độ trong EXIF không |

### 7.1. Route mới của backend

Backend in mỗi request một dòng `METHOD path origin=...`, cộng một dòng `authorization=có(độ dài)|không bytes=... part=tên:kích thước:magic:exif=...` cho route tải ảnh, và `ticket=...` cho `/spike/upload-zalo`. Không in nội dung `Authorization`, token, số điện thoại, tọa độ.

| Route | Kết quả |
| --- | --- |
| `POST /spike/upload` (multipart, trường `file`) | `authorization` (`present`, `length`), `contentType` và `bytes` của request, `parts`: mỗi phần có `name`, `filename`, `contentType`, `bytes`, `magic` (`jpeg`/`png`/`heic`/`unknown`), `exifMarker` (byte nhận được có đoạn `Exif\0\0` không). Thân không phải multipart: `parts` rỗng |
| `POST /spike/upload-zalo?ticket=...` | Có phần `file`: `{"error":0,"message":"Success","data":{"urls":[...], ...như trên..., "ticket":"..."}}` (dạng server mẫu của `openMediaPicker`; `urls` là chỗ giữ, ảnh không được lưu). Không có: `{"error":-1,"message":"Fail"}` |
| `POST /spike/zalo/info` `{"accessToken":"...","code":"..."}` | `status` HTTP và `body` của Graph `GET /v2.0/me/info` đã che: số điện thoại chỉ còn 3 số cuối, tọa độ làm tròn 2 chữ số; `error`, `message` giữ nguyên. Thiếu một trong hai: 400 `MISSING_TOKEN`, không gọi Graph |

CORS preflight nay cho phép thêm header `Authorization`.

Kiểm nhanh không cần điện thoại (backend chạy với secret giả, ví dụ `ZALO_APP_SECRET=x`):

```bash
java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest                        # selftest ok (HMAC, parseMultipart, maskInfo)
curl -F file=@anh.jpg -H 'Authorization: Bearer x' localhost:8080/spike/upload       # magic "jpeg", authorization.present true
curl -F file=@anh.jpg 'localhost:8080/spike/upload-zalo?ticket=t1'                   # error 0, có ticket
curl -X POST localhost:8080/spike/zalo/info -d '{}'                                  # 400 MISSING_TOKEN
curl -si -X OPTIONS -H 'Origin: https://h5.zdn.vn' -H 'Access-Control-Request-Method: POST' -H 'Access-Control-Request-Headers: authorization' localhost:8080/spike/upload | grep -i 'allow-headers.*authorization'   # in ra một dòng
```

### 7.2. Nút trên Mini App

| Nút | Làm gì | Màn hình in |
| --- | --- | --- |
| **Ảnh: fetch** | `chooseImage` (cho chọn album hoặc camera) → `fetch(filePath).blob()` → đọc GPS trong EXIF bằng `exifr` trên đúng byte đó (không nén) → `FormData` trường `file` kèm `Authorization: Bearer spike` → `POST /spike/upload` | `filePaths`, `tempFiles` (`path`, `size`), status của `fetch(path)`, `size`/`type` của blob, `EXIF GPS: có: lat, lon` (2 chữ số) hoặc `không`, JSON backend trả |
| **Ảnh: Zalo upload** | `openMediaPicker({type:"photo", serverUploadUrl: <API>/spike/upload-zalo?ticket=<ngẫu nhiên>, compressLevel: 0})`; Zalo tự POST ảnh lên backend | `serverUploadUrl`, rồi thân JSON server trả qua Zalo (`data`) |
| **Số điện thoại** | `getPhoneNumber` → `getAccessToken` → `POST /spike/zalo/info` | token `có (n ký tự)` hoặc `rỗng`, kết quả `/v2.0/me/info` đã che |
| **Vị trí** | `getLocation` → `getAccessToken` → `POST /spike/zalo/info` | như trên |

Bước nào lỗi thì màn hình in `Lỗi ở bước <tên>: {"code":...,"message":"..."}` nguyên văn và dừng nút đó. Riêng lỗi đọc EXIF không dừng: ảnh vẫn được tải lên để backend kiểm `exifMarker`.

### 7.3. Chuẩn bị ảnh gốc có GPS

1. Trên chính điện thoại chạy thử, bật vị trí cho Camera (iPhone: Cài đặt → Quyền riêng tư & Bảo mật → Dịch vụ định vị → Camera → Khi dùng ứng dụng), chụp một ảnh ngoài trời.
2. Kiểm trước trong app Ảnh: mở ảnh, vuốt lên (hoặc nút ⓘ) phải thấy bản đồ vị trí. Không thấy thì ảnh không có GPS; chụp lại trước khi chạy spike, nếu không S10 không kết luận được.
3. Không lấy ảnh đã gửi qua Zalo, Messenger hay ảnh chụp màn hình: các đường này thường đã bỏ EXIF.
4. Ghi trong `KET-QUA.md` ảnh là HEIC hay JPEG trong app Ảnh, và `magic` backend nhận (iOS có thể đổi HEIC sang JPEG khi đưa ảnh cho webview).

### 7.4. Một lượt deploy

Bản deploy đóng cứng `VITE_API_BASE`, và iPhone 13 không chạy `zmp start -D` (mục 5), nên cả ba điểm dùng chung **một** lượt deploy Development (hạn mức 300 lượt/tháng, dùng chung cả dự án):

1. Chạy backend và `ngrok http 8080 --inspect=false` trước (inspector `127.0.0.1:4040` lưu nguyên request: ảnh còn GPS, access token, `code` của `getPhoneNumber`/`getLocation`; không dùng trang inspector làm bằng chứng); đặt `VITE_API_BASE` trong `mini-app/.env` bằng đúng URL ngrok sẽ giữ suốt buổi chạy (tên miền tĩnh `*.ngrok-free.dev` thì không đổi giữa các lần chạy ngrok).
2. `pnpm install --frozen-lockfile && pnpm build` để chắc build qua, rồi `zmp deploy -p -m "spike 0.2"`.
3. Ghi mã bản deploy (`zdev-...`) và số lượt quota đã dùng vào `KET-QUA.md`.
4. Nếu giữa chừng URL ngrok đổi thì phải build và deploy lại (thêm một lượt); tránh bằng cách không tắt ngrok.

Lưu ý ngrok bản miễn phí: lời POST của Zalo ở nút **Ảnh: Zalo upload** không mang header `ngrok-skip-browser-warning`. Nếu `data` trả về là HTML (trang cảnh báo của ngrok) thay vì JSON, ghi lại nguyên văn và xem log backend có dòng `POST /spike/upload-zalo` không.

### 7.5. Xin quyền `getPhoneNumber`, `getLocation` (S2)

`zmp-sdk` ghi các API cần quyền không chặn Developer/Admin, còn bản Development chỉ mở được bằng tài khoản có vai trò; nên kết quả chạy thử chỉ là của tài khoản Developer. Xét duyệt quyền đã tách khỏi story 0.2 (22/11/2026) vì bị chặn bởi bước xác thực chủ sở hữu bên dưới; các bước 1–5 dùng cho story xét duyệt quyền sau này.

Trang quản lý (xem ngày 22/11/2026): **Quản lý → Quản lý quyền**, tức [`/miniapp/2834270151776967659/management/permission`](https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/permission). Trang này ghi hai lưu ý:
- Người dùng có vai trò Administrator/Developer hoặc người dùng thử nghiệm được dùng toàn bộ API mà không cần chờ xét duyệt.
- Ứng dụng chỉ được yêu cầu xét duyệt quyền sử dụng API khi có ít nhất 1 phiên bản đang chờ hoặc đã được xét duyệt.

Ngày 22/11/2026 bảng quyền đang trống ("không còn quyền truy cập nào cần cấp thêm"), và **Quản lý → Danh sách phiên bản** chưa có phiên bản nào được upload. Nên chưa gửi yêu cầu được: phải có một phiên bản được gửi đi xét duyệt trước.

Gửi phiên bản đi xét duyệt lại cần **xác thực chủ sở hữu** trước:
- [Hướng dẫn xin cấp quyền](https://docs.zaloplatforms.com/docs/MA/intro/request-permission): "Bộ phận kiểm duyệt sẽ xét duyệt yêu cầu cấp quyền khi xét duyệt phiên bản mới". Các bước: vào mục quyền của Mini App, chọn quyền, mô tả lý do kèm hình ảnh, nhập mô tả hiển thị cho người dùng (tùy chọn), rồi gửi xét duyệt. Vị trí và Số điện thoại đều "Cần cho phép từ" Zalo & User.
- [Phát hành Mini App](https://docs.zaloplatforms.com/docs/MA/intro/public-mini-program): Mini App phải hoàn tất xác thực trước khi gửi yêu cầu xét duyệt. Chỉ phiên bản ở trạng thái Testing mới gửi xét duyệt được (Testing → Chờ xét duyệt → Đã duyệt → Publish); `zmp deploy -t` tạo bản Testing (hạn mức 60/tháng).
- [Quản lý → Quản lý xác thực](https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/verify), ngày 22/11/2026: "Chưa được xác thực. Hiện tại bạn không thể submit phiên bản Mini App." Loại hình sở hữu đã khai là Doanh nghiệp/Hộ kinh doanh, danh mục Tiện ích đời sống / Tiện ích, công cụ. Bước "Xác thực chủ sở hữu" chưa hoàn thành; xác thực bằng OA đã xác thực chính chủ (khoảng 3 ngày làm việc) hoặc bằng tài liệu KYB (3–5 ngày làm việc; ảnh chụp hoặc scan bản gốc, công văn có chữ ký và dấu đỏ hoặc chữ ký số của lãnh đạo đơn vị).

1. Đăng nhập [trang quản lý](https://miniapp.zaloplatforms.com/miniapp/2834270151776967659/management/permission) bằng tài khoản Admin. Khi đã có phiên bản đang chờ hoặc đã được xét duyệt, `getPhoneNumber`, `getLocation` mới hiện trong bảng ở trang này.
2. Gửi yêu cầu cho từng API:
   - `getPhoneNumber`. Mục đích (theo FR-1): ở bước đăng ký tài khoản, trước khi gửi phản ánh đầu tiên, Mini App xin số điện thoại để Cán bộ phường liên hệ Người dân khi cần.
   - `getLocation`. Mục đích (theo FR-7): xác định vị trí của phản ánh bằng GPS của điện thoại, hiện thành ghim để Người dân xác nhận hoặc kéo lại trước khi gửi.
3. Những trường trên giao diện chưa rõ (ảnh chụp luồng xin quyền, video, mô tả màn hình...): người gửi tự điền theo giao diện thật, ghi lại ở đây: `<điền>`. Không đoán.
4. Chụp màn hình yêu cầu đã gửi (lưu cạnh file, đặt tên `S2-xin-quyen-*.png`).
5. Ghi vào `KET-QUA.md`: ngày gửi; khi Zalo trả lời thì ngày trả lời, duyệt/từ chối, lý do nguyên văn.

### 7.6. Bằng chứng cần thu

Che token, `Authorization`; số điện thoại chỉ giữ 3 số cuối, tọa độ 2 chữ số (backend đã che sẵn; màn hình EXIF cũng đã làm tròn).

| Điểm | Làm gì | Chụp / chép gì |
| --- | --- | --- |
| S1 cách 1 | Bấm **Ảnh: fetch**, chọn ảnh ở 7.3 từ album; bấm lại, chọn chụp bằng camera | Màn hình (dạng `filePaths`, `size`, status `fetch(path)`, JSON backend); dòng log backend. **Đạt** khi `fetch(path)` đọc được blob và backend trả `authorization.present: true` cùng một phần `file` có `bytes` bằng `size` của blob, `magic` khác `unknown` |
| S1 cách 2 | Chỉ khi cách 1 không đạt: bấm **Ảnh: Zalo upload** | Thân JSON server trả qua Zalo trên màn hình; log backend có `ticket=...`, `authorization=...`; dạng JSON đã thử (`error`/`message`/`data.urls`) |
| S10 | Cùng lần bấm ở S1 cách 1 với ảnh có GPS | GPS chỉ kết luận được từ dòng `EXIF GPS` trên màn hình: cách 1 tải lên đúng blob đã đọc EXIF (so `bytes` của phần `file` bằng `size` của blob). `exifMarker` của backend chỉ cho biết byte nhận được còn khối `Exif\0\0` (JPEG/HEIC) hay không, không nói gì về GPS; với PNG (EXIF nằm trong chunk `eXIf`) nó luôn là `false`. Ở cách 2 không có cách kết luận GPS, chỉ ghi `exifMarker` của lần đó với `compressLevel: 0` |
| S2 chạy thử | Bấm **Số điện thoại**, **Vị trí** bằng tài khoản Developer | Token có/rỗng, `Lỗi ở bước ...` nếu có, `status` và `body` của `/v2.0/me/info` |
| S2 xét duyệt | Không làm trong story 0.2 (mục 7.5) | — |

### 7.7. Đọc mã lỗi

- Lỗi SDK: màn hình in `code`, `message` nguyên văn; chép nguyên văn vào `KET-QUA.md`.
- Graph `/v2.0/me/info` trả HTTP 200 cả khi lỗi, xem `body.error`: `0` thành công; `-1403` Mini App chưa được cấp quyền API; `-201`, `-202` người dùng từ chối; `-2002` người dùng từ chối và không hỏi lại; `-1401` chưa xác thực; `114` đến `119` `code` hoặc secret sai; `-203` gọi quá tần suất. Mã khác chép nguyên văn. Nguồn: docs.zaloplatforms.com (tài liệu đổi token của `getPhoneNumber`/`getLocation` lấy dữ liệu qua `/v2.0/me/info`).
- Token của `getPhoneNumber`/`getLocation` dùng một lần, hạn 2 phút: bấm lại nút để lấy token mới, đừng gửi lại token cũ.

## 8. Story 0.3: bản đồ, workspace, bản nháp (S6, S7, S8)

Dùng chung bộ spike trên (cùng Mini App ID, cùng backend, một lượt deploy Development). Kết quả ghi vào bảng Story 0.3 trong [`KET-QUA.md`](KET-QUA.md).

| Điểm | Câu hỏi |
| --- | --- |
| S6 | Maps JavaScript API nạp qua `@googlemaps/js-api-loader` có chạy trong webview Zalo không; khóa giới hạn HTTP referrer có nhận origin của Mini App không; gói app < 10 MB, mỗi file < 3 MB |
| S7 | `zmp-cli` có chạy, build, deploy được khi Mini App (React 18) nằm trong workspace pnpm cạnh một gói React 19 không |
| S8 | Bản nháp (chữ, vị trí, ảnh) lưu bằng `nativeStorage` còn gì sau khi tắt hẳn Mini App |

S9 (Zalo `id` có đổi không) không kiểm được bằng spike; xem `KET-QUA.md`.

```
spikes/zalo-login/
  pnpm-workspace.yaml   workspace thử: mini-app, react19-probe (không phải workspace gốc của repo)
  pnpm-lock.yaml        lockfile chung của workspace (mini-app/ không còn lockfile riêng)
  react19-probe/        gói thử React 19.3.1; check.mjs in React.version
  mini-app/size.mjs     đo www/: tổng và file lớn nhất
```

### 8.1. Tạo khóa Maps

1. Google Cloud có bật thanh toán. Tạo project (hoặc dùng project của nhóm), **chỉ bật Maps JavaScript API**.
2. **APIs & Services → Credentials → Create credentials → API key.** Ở phần giới hạn: *API restrictions* chỉ Maps JavaScript API; *Application restrictions* chọn *Websites* và thêm referrer theo đúng dòng `Trang:` trên màn hình Mini App (ví dụ `https://h5.zdn.vn/*` nếu `Trang:` bắt đầu bằng `https://h5.zdn.vn/`).
3. Tạo thêm một khóa **không giới hạn referrer** (vẫn chỉ Maps JavaScript API) để tách "Maps chạy trong webview" khỏi "referrer được nhận". Backend trả khóa qua URL ngrok công khai, không kiểm phiên, CORS phản chiếu mọi Origin, nên ai biết URL đều lấy được khóa: đặt hạn mức thấp cho khóa này (*Quotas*: Maps JavaScript API, ví dụ 100 lượt nạp/ngày) và đặt cảnh báo ngân sách (*Billing → Budgets & alerts*). Ngay sau lần so sánh, bỏ biến (`unset GOOGLE_MAPS_KEY`) hoặc chạy lại backend với khóa giới hạn referrer, rồi xóa khóa này.
4. Khóa không ghi vào repo, không vào `.env` của Mini App. Backend đọc biến `GOOGLE_MAPS_KEY` mỗi lần gọi `GET /spike/maps-key` và không log khóa:

```bash
export ZALO_APP_SECRET='<App Secret>'
export GOOGLE_MAPS_KEY='<khóa giới hạn referrer>'   # gõ ở terminal, không ghi vào file
PORT=8080 java spikes/zalo-login/backend/ZaloLoginSpike.java
```

Thử khóa giới hạn referrer trước. Không được thì dừng backend, đặt `GOOGLE_MAPS_KEY` bằng khóa không giới hạn, chạy lại backend, rồi **đóng hẳn và mở lại** Mini App (loader chỉ nhận khóa ở lần nạp đầu). Đổi khóa không tốn lượt deploy.

| Route | Kết quả |
| --- | --- |
| `GET /spike/maps-key` | 200 `{"key":"…"}` từ `GOOGLE_MAPS_KEY`; biến chưa đặt: 404 `{"error":"NO_MAPS_KEY"}` |

Kiểm nhanh: backend chạy với `ZALO_APP_SECRET=x`, `curl localhost:8080/spike/maps-key` trả 404 `NO_MAPS_KEY`; thêm `GOOGLE_MAPS_KEY=k` trả `{"key":"k"}`.

### 8.2. Chạy workspace (S7)

Từ `spikes/zalo-login/` (gốc workspace):

```bash
pnpm install --frozen-lockfile
pnpm -r build                          # build cả mini-app (vite → www/) và react19-probe (chạy check.mjs)
node react19-probe/check.mjs           # in 19.3.1; thoát lỗi nếu không phải 19.x
pnpm --filter zalo-login-spike size    # S6: tổng www/ và file lớn nhất; thoát lỗi nếu ≥ 10 MB hoặc có file ≥ 3 MB
```

`pnpm -r build` in thêm dòng `No projects matched the filters ...` vì gốc workspace không có `package.json`; không ảnh hưởng. pnpm 10 báo `Ignored build scripts: esbuild`: giống trước khi có workspace, build vẫn chạy.

Ngưỡng của `size.mjs` tính MB thập phân (10^6 byte), chặt hơn MiB.

Rồi từ `mini-app/` trong workspace:

```bash
cd mini-app
zmp start                              # mở trên trình duyệt máy dev; màn hình phải có "React: 18.2.0"
zmp deploy -p -m "spike 0.3"           # người chạy, không phải agent; một lượt Development
```

Kinh nghiệm chạy thử trên máy dev (22/11/2026, zmp-cli 4.0.7): `zmp start` trong workspace mở được, màn hình in `React: 18.2.0`. Trong trình giả lập của `zmp start`, `nativeStorage` báo `{"code":-1404,"message":"This API is not supported in this version of Zalo"}` (khác ghi chú "fallback về Local Storage" của zmp-sdk), nên ba nút nháp chỉ kiểm được trên điện thoại.

### 8.3. Một lượt deploy

Như mục 7.4: chạy backend (có `GOOGLE_MAPS_KEY`) và ngrok trước, đặt `VITE_API_BASE` trong `mini-app/.env`, rồi `pnpm install --frozen-lockfile && pnpm -r build && pnpm --filter zalo-login-spike size` ở gốc workspace, rồi `zmp deploy -p -m "spike 0.3"` từ `mini-app/`. Ghi mã bản deploy và số lượt quota vào `KET-QUA.md`. Deploy được từ trong workspace là bằng chứng S7 phía `zmp-cli`.

### 8.4. Nút trên Mini App

Đầu màn hình có thêm `React:` (phiên bản React Mini App thật sự chạy) và `Trang:` nay là `origin` + `pathname` (không in `search`, `hash`).

| Nút | Làm gì | Màn hình in |
| --- | --- | --- |
| **Bản đồ** | `GET /spike/maps-key` → `setOptions({ key, v: "weekly" })` → `importLibrary("maps")` → `new Map` ở khung phường Hòa Xuân | `Khóa Maps: có (n ký tự)` (không in khóa) hoặc kết quả 404; `importLibrary(maps): xong`; `tilesloaded` khi bản đồ đã vẽ. Lỗi: `Lỗi ở bước importLibrary(maps)` nguyên văn; `gm_authFailure` kèm gợi ý; các dòng `console.error` có chữ `Google Maps` (ví dụ `RefererNotAllowedMapError` và `Your site URL to be authorized: ...`) |
| **Nháp: lưu** | Xóa ảnh nháp cũ → `chooseImage` → lưu khóa `spike-draft` (`text` trong ô, vị trí mẫu, `filePath`, `savedAt`) → đọc ảnh thành base64 và lưu khóa `spike-draft-photo` | Độ dài nháp, `filePath`, status `fetch(filePath)`, `blob size`, độ dài base64; `Nháp chữ còn sau khi ghi ảnh` (đầy 5 MB thì Zalo xóa dữ liệu cũ nhất); `getStorageInfo()`. Bỏ chọn ảnh hoặc lưu ảnh lỗi: in lỗi, nháp chữ vẫn lưu |
| **Nháp: đọc** | Đọc lại từng phần | `Chữ`, `Vị trí`, `filePath`: `còn: ...` hoặc `mất`; status và `blob size` của `fetch(filePath)`; `Ảnh base64: còn: n ký tự` hoặc `mất`; `getStorageInfo`. Phần nào lỗi in lỗi phần đó, các phần khác vẫn chạy |
| **Nháp: xóa** | Xóa hai khóa nháp | `getStorageInfo()` |

### 8.5. Tắt hẳn rồi đọc nháp (S8)

Chạy hai lượt, mỗi lượt bắt đầu bằng **Nháp: lưu** (gõ chữ, chọn một ảnh album khoảng 1–3 MB):

1. **Đóng Mini App:** nút đóng (⏻) ở góc trên, mở lại Mini App từ Zalo, bấm **Nháp: đọc**.
2. **Tắt hẳn Zalo:** đóng Mini App, vuốt tắt Zalo khỏi trình chuyển app (iPhone: vuốt lên từ đáy, giữ, vuốt Zalo lên), mở lại Zalo, mở Mini App, bấm **Nháp: đọc**.

Thêm một lượt **ảnh lớn**: chọn ảnh album khoảng 4 MB trở lên (base64 ≈ 1,33 lần, vượt giới hạn 5 MB), bấm **Nháp: lưu**. Ghi `setItem ảnh base64` có báo lỗi không (chép nguyên văn) và `Nháp chữ còn sau khi ghi ảnh` có thành `false` không (Zalo xóa dữ liệu cũ nhất khi đầy); rồi bấm **Nháp: đọc**.

Chép màn hình của cả **Nháp: lưu** và **Nháp: đọc** từng lượt. Kết thúc bằng **Nháp: xóa**.

### 8.6. Bằng chứng cần thu

| Điểm | Làm gì | Chụp / chép gì |
| --- | --- | --- |
| S6 bản đồ | Bấm **Bản đồ** với khóa giới hạn referrer; nếu lỗi, lặp lại với khóa không giới hạn (mục 8.1) | Dòng `Trang:`; các dòng sau khi bấm; ảnh chụp bản đồ. **Đạt** khi có `tilesloaded` và thấy bản đồ với khóa giới hạn referrer. Khóa không giới hạn chạy mà khóa giới hạn không: Maps chạy, referrer không được nhận; chép nguyên văn `console.error` |
| S6 kích thước | `pnpm --filter zalo-login-spike size` trước khi deploy | Hai dòng in ra (tổng, file lớn nhất) |
| S7 | Mục 8.2, 8.3 | Kết quả `pnpm install --frozen-lockfile`, `pnpm -r build`, `node react19-probe/check.mjs` (`19.3.1`); `zmp start` mở được; mã bản deploy; dòng `React: 18.2.0` trên điện thoại |
| S8 | Mục 8.5 | Màn hình **Nháp: lưu**, **Nháp: đọc** của hai lượt tắt hẳn và lượt ảnh lớn; `getStorageInfo` |

Ghi phiên bản thật của pnpm, Node, zmp-cli vào `KET-QUA.md`.

### 8.7. Dọn sau spike

- Xóa khóa Maps không giới hạn ở Google Cloud; khóa giới hạn referrer giữ hay xóa tùy nhóm.
- Xóa `react19-probe/`, `pnpm-workspace.yaml`, `pnpm-lock.yaml` và `.gitignore` ở `spikes/zalo-login/` (Story 0.12/0.13 dựng workspace gốc từ đầu); khi đó chạy lại `pnpm install` trong `mini-app/` để có lại lockfile riêng nếu còn dùng spike.
