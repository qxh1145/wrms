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
pnpm check:mini-app          # lint + typecheck + zmp-imports + unit + build + size
pnpm --filter @cfrms/mini-app preview

# Backend local (Compose) phải UP — phiên thử, /config, upload thật
pnpm --filter @cfrms/mini-app test:local-http
```

- Scripts local only: `build` = `vite build`; không có hook upload/deploy.
- `test:unit` — hàng đợi retry + bản nháp S8 (chữ/vị trí/`uploadId`, không filePath/base64).
- `test:local-http` — RESIDENT session, Giới thiệu `/config`, `uploadImage` trên `localhost:8080`.
- S8: nháp khôi phục chữ và vị trí; ảnh chỉ giữ `uploadId` hoặc yêu cầu chọn lại.
- Mở liên kết mã nguồn dùng `openOutApp` trong `src/zalo`; SDK thật chờ kiểm trên Zalo.
- `start` cần `zmp-cli` 4 trên PATH. `VITE_API_BASE` mặc định `http://localhost:8080`.
- CI: `.github/workflows/mini-app-ci.yml` (không deploy).

## Deploy Development

Nằm ngoài phạm vi S7 local. Người vận hành chạy thủ công sau khi quyết định deploy; agent không chạy `zmp deploy` / `zmp start -D`.
