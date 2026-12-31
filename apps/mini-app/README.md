# apps/mini-app

Zalo Mini App cho Người dân.

## Stack (ghim)

- React / react-dom `18.2.0`
- Vite `5.4.21`, `@vitejs/plugin-react` `4.7.0`
- `zmp-vite-plugin` `1.1.6`, `zmp-sdk` `2.53.4`, `zmp-ui` `1.11.15-2`
- `@cfrms/api-client` qua `workspace:*` (workspace gốc)

## Lệnh local

```bash
# từ gốc repo
pnpm install
pnpm check:mini-app          # lint + typecheck + zmp-imports + unit + build:check + size
pnpm --filter @cfrms/mini-app preview

# Backend local (Compose) phải UP — phiên thử, /config, upload thật
pnpm --filter @cfrms/mini-app test:local-http
```

- Scripts local only: `build` = `vite build`; không có hook upload/deploy.
- `test:unit` — hàng đợi retry, bản nháp S8 (chữ/vị trí/`uploadId`, không filePath/base64), lớp HTTP, đăng nhập ngầm Zalo Story 1.8 và đăng ký số điện thoại ZALO Story 1.9 (fetch giả lập).
- `test:local-http` — RESIDENT session, Giới thiệu `/config`, `uploadImage` (kể cả gửi lại cùng `Idempotency-Key`) trên `localhost:8080`.
- S8: nháp khôi phục chữ và vị trí; ảnh chỉ giữ `uploadId` hoặc yêu cầu chọn lại.
- Mở liên kết mã nguồn dùng `openOutApp` trong `src/zalo`; SDK thật chờ kiểm trên Zalo.
- Story 1.9: nút "Gửi phản ánh" trên Trang chủ; chưa đăng ký mở bước 2a ZALO (`getPhoneNumber` chỉ bind trong `src/zalo`). Đăng ký xong và lần sau đã đăng ký đi `resolveSubmitDestination()` — hiện về Trang chủ, Epic 2 sẽ đổi hàm đó. `SELF_ENTRY` chưa làm.
- `start` cần `zmp-cli` 4 trên PATH.
- CI: `.github/workflows/mini-app-ci.yml` (không deploy).

## Biến môi trường

| Biến | Ý nghĩa |
|---|---|
| `VITE_API_BASE` | Địa chỉ backend. Dev (`zmp start`/`vite`) mặc định `http://localhost:8080`; `vite build` production lỗi nếu thiếu. |
| `VITE_DEV_SESSION` | `1` mới bật phiên thử RESIDENT (`/auth/dev-session`, chỉ có trên profile `local`). Mặc định tắt: Mini App gọi `getAccessToken()` → `POST /api/v1/auth/zalo`, lưu token vào `nativeStorage`, tự đăng nhập lại ngầm khi gặp `401`, và hiện nút "Thử lại" khi gặp `ZALO_UNAVAILABLE`. |

`build:check` (`vite build --mode check`) chỉ để CI và `check:mini-app` đo kích thước, không dùng để deploy. `X-App-Version` lấy từ `package.json#version`.

## Hàng đợi gửi lại

- 2xx: xóa lệnh. 5xx, 429, 408, lỗi mạng (kể cả `TypeError: Load failed` của iOS): giữ, gửi lại cùng `Idempotency-Key`.
- 426: giữ ở `awaiting_update`, giao diện hiện màn "Cần cập nhật Mini App".
- 4xx khác (400, 409 như `INVALID_STATE`, `GROUP_MERGED`): `failed`, giữ `lastError`, chỉ gửi lại khi người dùng chủ động.
- Mỗi ảnh có `uploadKey` (UUID) lưu từ lúc xếp hàng; `POST /uploads` gửi lại cùng khóa nhận lại đúng `uploadId` cũ.

## Deploy Development

Nằm ngoài phạm vi S7 local. Người vận hành chạy thủ công sau khi quyết định deploy; agent không chạy `zmp deploy` / `zmp start -D`.
