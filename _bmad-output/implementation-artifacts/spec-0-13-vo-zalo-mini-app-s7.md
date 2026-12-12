---
title: 'Story 0.13 (S7 local): Vỏ tối thiểu Mini App + workspace:* api-client'
type: 'feature'
created: '2026-12-07'
status: 'done'
route: 'oneshot'
review_loop_iteration: 0
baseline_commit: '5c7b140f0d41b3ae9ee1903e249d2c5ebed6b575'
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-0-context.md'
  - '{project-root}/_bmad-output/implementation-artifacts/spec-0-3-kiem-chung-ban-do-workspace-ban-nhap.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Story 0.13 cần biết Mini App trong workspace pnpm gốc (pnpm 12) có build được khi phụ thuộc `@cfrms/api-client` qua `workspace:*` hay không; spike 0.3 (`in-review`) chỉ có bằng chứng máy dev với pnpm 10.32.1, không có `workspace:*`, S7 trên điện thoại vẫn `Chưa chạy`.

**Approach:** Dựng vỏ tối thiểu `apps/mini-app` (React 18.2, Vite 5.4, zmp-ui 1.11, zmp-vite-plugin), đưa vào workspace gốc, màn hình tạm in `React.version` và kết quả `getHealthUrl()` từ `@cfrms/api-client`; chỉ `pnpm install` + build local. Không deploy, không commit/push, không S8 và phần còn lại của 0.13.

**Quyết định (07/12/2026, người dùng):**
- Dirty tree: giữ `PR-BODY-0.6.md` deleted và 4 ZIP untracked; không stage/restore/xóa.
- Continuity: dùng `spec-0-3` (`in-review`); chỉ kết quả đã có bằng chứng (S7 điện thoại vẫn chưa kiểm; máy dev chưa thử `workspace:*` / pnpm 12).
- Chỉ local: không `zmp deploy`, `zmp login`, `zmp start -D`, tunnel, upload, CI kích hoạt từ xa.
- Trước build: xác nhận script/hook không upload/deploy; nếu có thì dừng.
- Build xong: ghi `S7 build local PASS` nếu thành công; deploy và điện thoại để `Chưa kiểm`.

</frozen-after-approval>

## Implementation Notes

- Continuity từ `spec-0-3` (`in-review`): S7 điện thoại `Chưa chạy`; máy spike dùng pnpm 10.32.1, chưa thử `workspace:*`. Lần này dùng pnpm 12.18.0 + `workspace:*` trên workspace gốc.
- Trước build: `apps/mini-app` scripts chỉ có `start`/`build`/`preview`; `build` = `vite build`. Không có hook upload/deploy trong package.json hay vite.config.
- `pnpm install` (gốc): 3 workspace projects; `@cfrms/api-client` resolve `link:../../packages/api-client`.
- `pnpm --filter @cfrms/mini-app build`: Vite 5.4.21 OK; `www/` ~247 KB; bundle có `React` `18.2.0` và `getHealthUrl` → `/api/v1/health`.
- **S7 build local PASS.** Deploy Development và kiểm trên điện thoại: **Chưa kiểm**.
- Không commit/push theo ràng buộc người dùng. Story 0.13 đầy đủ vẫn `in-progress` trong `sprint-status.yaml`.
- Giữ `zmp-sdk` trong dependencies dù probe chưa import (chuẩn bị AD-24 `src/zalo/`); không pin `zmp-cli` trong package (giống spike — CLI toàn cục).

## Review Triage Log

| # | Phát hiện | Kết luận | Bằng chứng | Hướng |
| --- | --- | --- | --- | --- |
| 1 | Implementation Notes trống / thiếu bằng chứng build | medium | Intent yêu cầu ghi PASS; đã điền notes | patch |
| 2 | Spec oneshot thiếu Verification section | false | Route oneshot chỉ giữ Intent + Implementation Notes | reject |
| 3 | Không pin `zmp-cli` trong package | low | Spike cũng dùng CLI toàn cục; S7 local chứng minh bằng `vite build` + workspace link | defer |
| 4 | Không có cách xem probe ngoài `zmp start` | low | Thêm `preview`: `vite preview` | patch |
| 5 | README có lệnh deploy | false | Người dùng cần lệnh thủ công sau này; đã tách khỏi S7 local | reject |
| 6 | README api-client nói S7 chưa xong | low | Cập nhật một câu: mini-app đã `workspace:*`; deploy/điện thoại vẫn chưa kiểm | patch |
| 7 | `zmp-sdk` chưa import | false | Cố ý giữ cho vỏ; `src/zalo/` đã có | reject |
| 8 | `zmp-cli.json` `{}` thiếu giải thích | low | Ghi trong README | patch |
| 9 | `.gitignore` mỏng | low | Thêm `.env*`, `.zmp/` | patch |
| 10 | `getElementById` không null-check | low | `index.html` luôn có `#app` | reject |
| 11 | Thiếu ghi chú transpile `.ts` workspace | low | Comment trong `vite.config.mjs` | patch |
