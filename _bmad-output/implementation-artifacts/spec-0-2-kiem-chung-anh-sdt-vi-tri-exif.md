---
title: 'Story 0.2: Kiểm chứng ảnh, số điện thoại, vị trí và EXIF trong Mini App'
type: 'chore'
created: '2026-11-22'
status: 'done'
baseline_commit: 'fa740c7b57a5554b9c12034b63ce01e15d606380'
route: 'dispatch'
review_loop_iteration: 0
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-0-context.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Chưa biết trên bản Development: ảnh từ `chooseImage` có tải lên backend được bằng `fetch` + `FormData` kèm `Authorization` không (S1); `getPhoneNumber`, `getLocation` trả gì khi Mini App chưa được duyệt quyền (S2); ảnh chọn bằng `chooseImage` còn tọa độ EXIF không (S10). Epic 1 và Epic 2 cần câu trả lời để chọn phương án.

**Approach:** Mở rộng bộ spike của Story 0.1 (`spikes/zalo-login/`, cùng Mini App ID và cách deploy), thêm route vào backend một file và nút vào màn hình Mini App. Người trong nhóm chạy trên điện thoại thật, rồi ghi S1, S2, S10 kèm bằng chứng và phương án chọn vào `KET-QUA.md` của Story 0.1.

**Quyết định (22/11/2026, người dùng):**
- S2: `zmp-sdk` ghi Developer/Admin không bị chặn bởi kiểm quyền, và bản Development chỉ mở được bằng tài khoản có vai trò, nên spike không tự thấy hành vi "chưa duyệt" với Người dân thật. Chọn **xin quyền trong story**: nhóm gửi yêu cầu cấp quyền `getPhoneNumber`, `getLocation` ở trang quản lý Mini App; S2 ghi cả kết quả chạy với Developer lẫn kết quả xét duyệt (ngày gửi, ngày trả lời, duyệt/từ chối, lý do). Story chỉ đóng khi S2 có kết quả xét duyệt.
- **Đàm phán lại (22/11/2026, người dùng): tách việc xét duyệt quyền ra story riêng.** Trang quản lý cho thấy quyền chỉ được xét cùng một phiên bản gửi xét duyệt, và chỉ gửi được phiên bản khi Mini App đã xác thực chủ sở hữu (Doanh nghiệp/Hộ kinh doanh, qua OA hoặc KYB); nhóm chưa có. Story 0.2 đóng khi S1, S2 (kết quả chạy với Developer), S10 có kết quả; dòng S2 xét duyệt ghi lý do bị chặn và trỏ sang story mới. Quyết định này thay câu "Story chỉ đóng khi S2 có kết quả xét duyệt" ở trên.
- Giữ spec dài hơn 1.600 token, không tách: S1, S2, S10 dùng chung một bộ spike và một lượt deploy.

## Boundaries & Constraints

**Always:**
- Mọi lời gọi `zmp-sdk` nằm trong `src/zalo/` (AD-24).
- Backend không log và không trả nguyên văn số điện thoại, tọa độ, token, `Authorization`: số điện thoại chỉ trả 3 số cuối, tọa độ làm tròn 2 chữ số thập phân, `Authorization` chỉ trả có/không và độ dài.
- `ZALO_APP_SECRET` chỉ đọc từ biến môi trường; gửi trong header `secret_key` tới Graph, không ghi ra đâu khác.
- Lời gọi Graph có timeout kết nối 5 s, đọc 10 s (giữ `HTTP` hiện có).
- `KET-QUA.md`: mỗi điểm S1, S2, S10 có trạng thái `Đạt` / `Không đạt` / `Chưa chạy`, bằng chứng, phương án chọn. Phiên này để `Chưa chạy`.

**Never:**
- Không tạo `apps/mini-app`, `apps/api`; không thêm thư viện cho backend spike.
- Không làm S6 đến S9 (Story 0.3).
- Không sửa kết quả S0, S3, S4, S5 đã ghi.
- Không nén ảnh trước khi đọc EXIF (S10 đo ảnh gốc từ `chooseImage`).

## I/O & Edge-Case Matrix

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| Tải ảnh bằng fetch | `POST /spike/upload` multipart, trường `file`, header `Authorization: Bearer spike` | 200 JSON: `authorization` (có/không, độ dài), `contentType` của request, `bytes`, phần `file` có `filename`, `contentType`, `bytes`, `magic` (`jpeg`/`png`/`heic`/`unknown`), `exifMarker` (có đoạn `Exif\0\0` hay không) | Thân không phải multipart: vẫn 200, `parts` rỗng |
| Tải ảnh qua Zalo | `POST /spike/upload-zalo?ticket=…` multipart do Zalo gửi | 200 JSON dạng Zalo `{"error":0,"message":"Success","data":{"urls":[…]}}`, `data` kèm cùng thông tin như dòng trên và `ticket` nhận được | Không có phần `file`: `{"error":-1,"message":"Fail"}` |
| Đổi token | `POST /spike/zalo/info` `{"accessToken":"…","code":"…"}` | 200 JSON: HTTP status và thân Graph `/v2.0/me/info` đã che (số 3 chữ số cuối, tọa độ làm tròn); giữ nguyên `error`, `message` | Thiếu `accessToken` hoặc `code`: 400 `MISSING_TOKEN`, không gọi Graph |
| SDK lỗi | `getPhoneNumber`/`getLocation` ném lỗi | Màn hình in nguyên văn `code` và `message` | N/A |

</frozen-after-approval>

## Code Map

- `spikes/zalo-login/backend/ZaloLoginSpike.java` -- server `com.sun.net.httpserver`; tái dùng `handle`, `send`, `json`, `HTTP`, `secret`, mẫu regex `TOKEN`. CORS hiện cho `Content-Type, ngrok-skip-browser-warning`: phải thêm `Authorization`. `--selftest` hiện chỉ kiểm HMAC.
- `spikes/zalo-login/mini-app/src/main.jsx` -- hàm `call`, `run`; thêm nút vào đây. `src/zalo/auth.js` -- mẫu bọc SDK.
- `spikes/zalo-login/mini-app/package.json` -- thêm `exifr` 7.1.3 (ghim chính xác), cập nhật `pnpm-lock.yaml`.
- `spikes/zalo-login/README.md`, `KET-QUA.md` -- runbook và kết quả của 0.1; thêm mục, không viết lại phần cũ.
- `zmp-sdk` 2.53.4 (`node_modules/zmp-sdk/apis/index.d.ts`): `chooseImage({sourceType, count})` → `{filePaths, tempFiles:[{path,size}]}`, tài liệu không nói dạng đường dẫn hay đọc bằng `fetch` được không. `openMediaPicker({type:"photo", serverUploadUrl, compressLevel})`: Zalo POST multipart trường `file`, `data` trả về là chuỗi thân response của server; `compressLevel` 0–3. `getPhoneNumber()`/`getLocation()` → `{token}`, dùng 1 lần, hạn 2 phút.
- Đổi token (docs.zaloplatforms.com): `GET https://graph.zalo.me/v2.0/me/info`, header `access_token`, `code`, `secret_key`. Trả `{"data":{"number":"849…"},"error":0}` hoặc `{"data":{"provider","latitude","longitude","timestamp"},…}` (chuỗi). Mã lỗi: -1403 cần xin quyền, -201/-202 từ chối, -2002 từ chối không hỏi lại, -1401 chưa xác thực, 114–119 code/secret sai, -203 quá tần suất.
- Bản deploy đóng cứng `VITE_API_BASE`; iPhone 13 không chạy `zmp start -D` (xem README mục 5), nên cần một lượt deploy Development (quota 300/tháng).

## Tasks & Acceptance

**Execution:**
- [x] `spikes/zalo-login/backend/ZaloLoginSpike.java` -- thêm ba route theo bảng I/O; hàm `parseMultipart(contentType, body)` chỉ dùng JDK, trả từng phần với header và kích thước; hàm `magic(bytes)`, `hasExifMarker(bytes)`; hàm che `maskInfo(body)`; CORS thêm `Authorization`; mở rộng `--selftest` kiểm `parseMultipart` trên một thân dựng sẵn và `maskInfo` trên hai mẫu Graph -- đủ cho S1, S2 mà không cần điện thoại để kiểm logic.
- [x] `spikes/zalo-login/mini-app/src/zalo/media.js` -- bọc `chooseImage`, `openMediaPicker`; `src/zalo/permission.js` -- bọc `getPhoneNumber`, `getLocation` -- giữ AD-24.
- [x] `spikes/zalo-login/mini-app/src/main.jsx` -- thêm nút: "Ảnh: fetch" (chooseImage → `fetch(path).blob()` → đọc EXIF bằng `exifr.gps` → FormData + `Authorization` → `/spike/upload`), "Ảnh: Zalo upload" (`openMediaPicker` với `serverUploadUrl=API/spike/upload-zalo?ticket=<ngẫu nhiên>`, `compressLevel: 0`), "Số điện thoại", "Vị trí" (lấy token, gọi `getAccessToken`, POST `/spike/zalo/info`). In mọi bước ra màn hình: `filePaths`, `size`, lỗi từng bước, EXIF có/không (tọa độ làm tròn 2 số).
- [x] `spikes/zalo-login/mini-app/package.json`, `pnpm-lock.yaml` -- thêm `exifr` 7.1.3.
- [x] `spikes/zalo-login/README.md` -- thêm mục chạy Story 0.2: route mới, chuẩn bị một ảnh gốc có GPS (kiểm trước trong app Ảnh), thử cả `album` và `camera`, bảng bằng chứng cho S1, S2, S10, cách đọc mã lỗi, cảnh báo một lượt deploy; bước xin quyền `getPhoneNumber`, `getLocation` ở trang quản lý Mini App (mục đích ghi theo FR-1, FR-7; chụp lại màn hình đã gửi; ghi chỗ chưa rõ trên giao diện để người gửi tự điền, không đoán).
- [x] `spikes/zalo-login/KET-QUA.md` -- thêm bảng S1, S2, S10 (`Chưa chạy`); thêm quy tắc: S1 không đạt thì ghi phương án `openMediaPicker`/`serverUploadUrl` và dạng JSON đã thử; S10 mất EXIF thì ghi "nhánh EXIF của FR-7 không có dữ liệu"; S2 có thêm dòng xét duyệt quyền (ngày gửi, ngày trả lời, kết quả, lý do) và ghi rõ kết quả chạy là của tài khoản Developer.

**Acceptance Criteria:**
- Given Mini App bản Development trên điện thoại, when bấm "Ảnh: fetch" với một ảnh có GPS, then màn hình cho biết đọc được file không, EXIF có tọa độ không, backend có nhận `Authorization` và phần `file` không: đủ kết luận S1 cách 1 và S10.
- Given "Ảnh: fetch" không đạt, when bấm "Ảnh: Zalo upload", then màn hình in thân JSON server trả qua Zalo và backend log `ticket`, `Authorization` có/không: đủ ghi phương án dự phòng S1.
- Given tài khoản Developer, when bấm "Số điện thoại" và "Vị trí", then màn hình in token có/rỗng, mã lỗi SDK nếu có, và kết quả `/v2.0/me/info` đã che: đủ kết luận S2.
- Given spike đã chạy trên điện thoại, when nhóm đọc `KET-QUA.md`, then S1, S2, S10 có trạng thái, bằng chứng và phương án chọn; dòng S2 xét duyệt ghi lý do bị chặn (chưa xác thực chủ sở hữu) và trỏ sang story xét duyệt quyền riêng.

## Implementation Notes

## Spec Change Log

- 22/11/2026 — Kích hoạt: người dùng đàm phán lại sau khi trang quản lý Mini App cho thấy gửi xét duyệt quyền cần một phiên bản đã gửi xét duyệt, và gửi phiên bản cần xác thực chủ sở hữu (chưa có). Sửa: thêm quyết định tách trong Intent, sửa AC4. Tránh: story 0.2 treo vô hạn chờ xác thực KYB. KEEP: code spike, bảng S1/S2/S10, quy tắc ghi kết quả chạy của Developer.

## Review Triage Log

Vòng review 1 (Blind = B, Edge = E, Verification gap = V).

| # | Phát hiện | Verdict | Bằng chứng | Hướng |
| --- | --- | --- | --- | --- |
| B1/E8 | `exifMarker` chỉ thấy khối `Exif\0\0`, không nói GPS còn hay mất | low | Cách 1 tải đúng blob mà `exifr.gps` đã đọc, nên S10 vẫn kết luận được; cách 2 không có lần đọc GPS phía client, và README 7.6 diễn đạt như thể `exifMarker` nói được GPS mất ở đâu | patch (sửa câu chữ README/KET-QUA) |
| V-khác | PNG giữ EXIF trong chunk `eXIf`, `exifMarker` luôn false | low | `hasExifMarker` chỉ tìm `Exif\0\0`; sửa bằng một câu trong tài liệu | patch (cùng đoạn với B1) |
| B2/E4/E5 | `/spike/upload-zalo` trả Fail khi trường không tên `file` hoặc `name=` không có ngoặc kép; thân Fail không kèm thông tin | low | Trình tải lên native đặt ngoặc kép theo RFC 7578; log backend vẫn in `part=tên:…`; thân Fail đúng như bảng I/O | loại (khó gặp, phải thêm nhánh) |
| B3 | "Vé dùng một lần" được mô tả nhưng không làm | false | KET-QUA mô tả phương án `/uploads` để ghi lại, không nói spike kiểm vé; màn hình in cả `serverUploadUrl` lẫn `ticket` trả về để người chạy so | loại |
| B4/E1/E2/E3/E16 | `maskInfo` chỉ che đúng các khóa và dạng như mong đợi; khác dạng (số có dấu cách, khóa khác, số mũ) thì lọt | maybe-false | Tài liệu Graph (Code Map) cho `number` là chuỗi chữ số, tọa độ là chuỗi thập phân; muốn biết chắc phải xem thân Graph thật lần chạy đầu | defer (nếu đúng: medium, chưa kiểm) |
| B5 | Trang inspector của ngrok (`127.0.0.1:4040`) lưu nguyên request: ảnh còn GPS, token, code | low | Agent ngrok mặc định bật inspect cho tunnel http; README 7.4 không nhắc | patch (README: `--inspect=false`) |
| B6/E11/E13 | Không chặn trường hợp `filePaths` rỗng hoặc `openMediaPicker` trả `undefined` | low | Màn hình vẫn in `filePaths: []` rồi báo lỗi; typings ghi `{data}`; muốn chặn phải thêm nhánh | loại |
| B7 | Selftest thiếu ca: `+84`, số âm, HEIC, khóa lạ | low | Đều là ca giả định; thêm test làm spike phình ra | loại |
| B8 | Spec và sprint-status không nằm trong diff | false | Spec được giữ riêng làm claims file theo quy trình; khi commit sẽ thêm cả hai | loại |
| B9 | `Part.headers` lưu mà không đọc ở đâu | low | Không chỗ nào đọc `headers()`; xóa là sửa trực tiếp | patch |
| B10 | Tải lên không giới hạn kích thước qua URL ngrok công khai | low | Spike chỉ chạy một buổi; thêm giới hạn là thêm guard | loại |
| B11/E9 | Thiếu header `Host` thì ra `https://null/...` | false | HTTP/1.1 bắt buộc có `Host`, ngrok và Zalo đều gửi | loại |
| B12a | KET-QUA ghi "ở 7.3" mà không nói đó là README | low | Tham chiếu mơ hồ; sửa trực tiếp | patch |
| B12b | README 7.7 không ghi nguồn mã lỗi Graph | low | Nguồn có trong Code Map (docs.zaloplatforms.com); thêm một dòng | patch |
| B12c | Thiếu riêng `code` vẫn trả `MISSING_TOKEN` | false | Bảng I/O quy định "Thiếu `accessToken` hoặc `code`: 400 `MISSING_TOKEN`"; màn hình đã in `token: rỗng` trước đó | loại |
| E6 | Regex boundary phân biệt hoa thường và ăn cả dấu cách trước `;` | low | `Boundary=` hoặc `boundary=x ;` thì `parts` rỗng; sửa regex trực tiếp | patch |
| E7 | WebP/GIF/AVIF ra `magic` `unknown`, làm sai quy tắc "Đạt" | low | Máy chạy thử là iPhone, `chooseImage` cho JPEG/HEIC; phải thêm nhánh | loại |
| E10 | Token có ký tự không hợp lệ cho header thì bị đóng kết nối, không có response | low | Token Zalo là chuỗi an toàn cho header; phải thêm try/catch | loại |
| E12 | `fetch(path)` trả mã khác 2xx vẫn đọc EXIF và tải lên thân trang lỗi | low | Đọc được `fetch(path)` hay không chính là câu hỏi S1, nên trường hợp này dễ gặp; dòng `EXIF GPS: không` sai sẽ làm ghi nhầm S10; chỉ cần một dòng `throw` | patch |
| E14 | Kết quả `getPhoneNumber` khác dạng thì chỉ in "rỗng" | low | Typings cho `{token}`; in thêm thì dễ lộ token | loại |
| E15 | Bấm hai nút cùng lúc thì kết quả lẫn vào nhau | low | Người chạy bấm từng nút một; phải thêm state | loại |
| E17 | `openMediaPicker` không trả `data` thì màn hình không in gì cho AC2 | low | `JSON.parse(undefined)` ném lỗi, nhánh catch trả `undefined`, `run` bỏ qua dòng `Kết quả`; in `data` thô luôn là sửa trực tiếp | patch |
| V1 | Không có bước nào kiểm preflight CORS có cho `Authorization` | medium | Đã kiểm trước (verification-gap): bỏ dòng 74 thì mọi kiểm tra vẫn qua, chỉ điện thoại thất bại, dẫn tới ghi sai S1 và tốn thêm lượt deploy | patch (README 7.1) |
| V2 | Dạng phản hồi `upload-zalo` chỉ kiểm bằng tay | low | Đã kiểm trước; muốn tự động phải tách handler ra | defer |

## Design Notes

S1 đo hai đường cùng lúc vì kiến trúc đã có phương án dự phòng: nếu `fetch(filePath)` không đọc được đường dẫn tạm thì mới cần `openMediaPicker`, và lúc đó `/uploads` nhận vé dùng một lần trong query (`?ticket=`) vì Zalo tự POST, không mang header của Mini App. Backend kiểm `Exif\0\0` trên byte nhận được để biết EXIF mất ở bước chọn ảnh hay bước tải lên.

## Verification

**Commands:**
- `java spikes/zalo-login/backend/ZaloLoginSpike.java --selftest` -- expected: `selftest ok`, mã thoát 0.
- `cd spikes/zalo-login/mini-app && pnpm install --frozen-lockfile && pnpm build` -- expected: build thành công.
- Chạy backend với secret giả: `curl -F file=@<ảnh.jpg> -H 'Authorization: Bearer x' localhost:8080/spike/upload` -- expected: `magic` `jpeg`, `authorization` có; `curl -F file=@<ảnh.jpg> 'localhost:8080/spike/upload-zalo?ticket=t1'` -- expected: `error` 0, có `ticket`; `curl -X POST localhost:8080/spike/zalo/info -d '{}'` -- expected: 400 `MISSING_TOKEN`.

**Manual checks (if no CLI):**
- Trên điện thoại thật: bốn nút trả kết quả; điền `KET-QUA.md`.
