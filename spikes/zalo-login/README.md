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
| `POST /spike/zalo/me` `{"accessToken":"..."}` | `origin` và `results` gồm `header-proof`, `no-proof`, `query-proof`; mỗi cái có `status` và `body` (thân Graph) hoặc `error` (lỗi mạng, timeout) |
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

**Không deploy** (`zmp deploy`) trong spike: hạn mức 300 lượt/tháng dùng chung cả dự án. Chỉ deploy bản Development khi `zmp start -D` không chạy được, và ghi lý do vào `KET-QUA.md`.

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
| S4 | Cùng lần bấm ở S0 | So `body` của ba biến thể. Graph trả HTTP 200 cả khi lỗi, nên xem `body` có `id` hay `error`. Mới thấy `452` (token giả); mã lỗi khác chép nguyên văn vào `KET-QUA.md`. Kết luận: proof đặt ở đâu thì nhận, không proof có bị từ chối không |
| S3 | Bấm **Ping** với từng cách ở mục 4 | Màn hình kết quả (JSON, lỗi `Failed to fetch`, hay HTML); cách nào chạy được |
| S5 | Bấm **Ping** | Giá trị `origin` trong JSON, dòng `Trang:` trên màn hình, dòng log `origin=...` của backend |

Lưu ý S5: khi chạy `zmp start -D`, trang có thể được nạp từ tunnel của `zmp-cli` nên origin có thể khác origin của bản đã deploy (`https://h5.zdn.vn` theo tra cứu cũ). Ghi đúng origin quan sát được và nói rõ là bản `-D`.
