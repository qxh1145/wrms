---
title: 'Story 1.9: Người dân đăng ký tài khoản bằng số điện thoại'
type: 'feature'
created: '2026-12-19'
status: 'in-review'
baseline_commit: '293255bb0af11555e4f3933d173c9e7c843d05f7'
route: 'dispatch'
review_loop_iteration: 0
context:
  - '{project-root}/_bmad-output/implementation-artifacts/epic-1-context.md'
  - '{project-root}/_bmad-output/implementation-artifacts/spec-0-2-kiem-chung-anh-sdt-vi-tri-exif.md'
  - '{project-root}/_bmad-output/implementation-artifacts/spec-0-13-vo-zalo-mini-app-s7.md'
---

<frozen-after-approval reason="human-owned intent — do not modify unless human renegotiates">

## Intent

**Problem:** Người dân đã vào Mini App ngầm bằng Zalo (Story 1.8) nhưng tài khoản ở trạng thái chưa đăng ký (`registeredAt` rỗng); chưa có cách cung cấp số điện thoại, nên Cán bộ phường không liên hệ được và Story 2.4 sẽ không cho gửi phản ánh.

**Approach:** Thêm `POST /api/v1/resident/phone` ở `modules/accounts` cho **đăng ký lần đầu** theo phương án đã chốt `ZALO`: Mini App gọi `getPhoneNumber`, backend kiểm access token cùng `zaloId` với phiên, đổi token qua Zalo Graph `/v2.0/me/info`, lưu `phoneVerified = true` và ghi `registeredAt` đúng một lần. Mini App thêm nút "Gửi phản ánh" trên vỏ hiện tại; chưa đăng ký thì mở bước 2a; đăng ký xong hoặc đã đăng ký bấm "Gửi phản ánh" thì đi qua một điểm điều hướng tách riêng, tạm thời về tab Trang chủ hiện tại. Không tạo màn giữ chỗ. Phạm vi implementation đợt này là `ZALO`. `SELF_ENTRY` **deferred**: giữ nguyên trên PRD, Architecture và Acceptance Criteria; không implement, không đánh dấu PASS, không xóa.

**Trạng thái phụ thuộc (31/12/2026):**
- Nhánh `feat/1-9-resident-phone-registration` tại `293255b` đã merge `origin/develop` (`93a5a9a`, gồm PR #33 Story 1.8). Working tree chưa có implementation 1.9.
- Story 1.8 **đã merge vào `develop`**. `sprint-status.yaml` vẫn ghi `1-8: review`; điều đó không chặn code 1.9 vì cột, `GET /me.registeredAt`, Graph client và Mini App login đã có trên nhánh này.
- Không còn đánh dấu **[BLOCKED-1.8]**. Cột `phone` / `phone_verified` / `registered_at` do migration `V202612292310`.
- Story 0.13 vỏ Mini App: `done` trên `sprint-status.yaml`, nhưng `apps/mini-app/src/main.jsx` vẫn là vỏ thăm dò (tab Trang chủ / Giới thiệu, nháp S8), chưa có nút "Gửi phản ánh", router, hay màn Epic 2.
- Epic 2 (`2-1`, `2-2`, `2-4`): `backlog`. Không có màn gửi để tái sử dụng; Story 1.9 không làm nghiệp vụ gửi.

**Quyết định còn hiệu lực:**
- Q1, Q2, Q4–Q6, Q8, Q9 theo phương án A đã chốt 19/12/2026.
- Q3: chuẩn hóa `ZALO` về `0XXXXXXXXX`. Quy tắc khoảng trắng/`+84` của `SELF_ENTRY` thuộc nhóm deferred.
- Q5: đăng ký hoàn tất ở 2a khi lưu số thành công. `registeredAt` tách khỏi đồng ý Story 2.1.
- Q6: bắt buộc kiểm access token Zalo cùng `zaloId` với tài khoản phiên.
- Q7: điểm vào tối thiểu trên vỏ hiện tại; không tạo màn giữ chỗ Epic 2 và không làm nghiệp vụ gửi.
- Q9: dùng lại `LoginRateLimiter`.
- Chỉ đăng ký lần đầu; không ghi đè `phone` / `phoneVerified` / `registeredAt` (Story 1.10).
- Q10 (31/12/2026): sau đăng ký thành công, và khi tài khoản đã đăng ký bấm "Gửi phản ánh", tạm thời điều hướng về Trang chủ hiện tại. Điểm điều hướng tách riêng để Epic 2 gắn màn gửi sau. Không tạo màn giữ chỗ.
- Q11 (31/12/2026): hoãn `SELF_ENTRY`. Giữ phương án này trên PRD, Architecture và Acceptance Criteria. Đợt này chỉ implement `ZALO`. Task và AC `SELF_ENTRY` đánh dấu **deferred**; không PASS, không xóa.
- Q12 (31/12/2026): nhận diện lỗi SDK theo hướng bảo thủ. Lỗi chưa xác định dùng thông báo lỗi chung và cho phép thử lại. Mã lỗi được xác minh lại khi test trên thiết bị Zalo thật.
- Review 24/12 và 31/12: `ZALO` đã chốt.

## Phân loại yêu cầu

**1. Bắt buộc từ Story 1.9 (AC trên `epics.md`; phần `SELF_ENTRY` giữ nguyên văn bản, trạng thái deferred):**
- R1 — Chưa đăng ký bấm "Gửi phản ánh" lần đầu → mở bước đăng ký; lời xác nhận dùng tài khoản Zalo và mục đích (Cán bộ phường liên hệ khi cần); chỉ số điện thoại, không mật khẩu, không mã SMS. Hành vi màn gửi thuộc Epic 2.
- R2 — `ZALO` (mặc định): `getPhoneNumber` → token tới `POST /api/v1/resident/phone` → Graph `/v2.0/me/info` → `phoneVerified = true`, ghi `registeredAt`; gửi thẳng số thay token → 400.
- R3 — `ZALO`, từ chối chia sẻ: vẫn chưa đăng ký, ở lại bước đăng ký, giải thích cần số để gửi phản ánh, cho thử lại.
- R4 — `SELF_ENTRY`: **deferred** (Q11). AC vẫn còn trên `epics.md`. Không nghiệm thu, không đánh dấu PASS trong đợt này.
- R5 — Token hết hạn hoặc Graph lỗi: backend trả lỗi, vẫn chưa đăng ký, Mini App cho thử lại.
- R6 — Đăng ký xong: `GET /me` đã đăng ký, vai trò `RESIDENT`; Mini App thoát bước đăng ký; lần sau bấm "Gửi phản ánh" không hiện bước đăng ký. Đích sau khi thoát 2a và đích khi đã đăng ký là Trang chủ hiện tại (Q10), đi qua điểm điều hướng tách riêng.
- R7 — Không phải `RESIDENT` → 403; số điện thoại không xuất hiện trong log.
- R8 — Ghi ba cột Story 1.8; cấu hình triển khai chọn phương án (AD-6 quy tắc 4); `demo` dùng `ZALO`. Phần bật `SELF_ENTRY` của R8: **deferred**. Đợt này backend chỉ chạy khi nguồn là `ZALO` (hoặc không đặt).

**2. Bắt buộc từ Architecture (`ARCHITECTURE-SPINE.md`, bản sau sửa 24/12 và 29/12):**
- AD-1 quy tắc 1, 3, 4, 6.
- AD-2 quy tắc 3 (guard `/resident` đã có), quy tắc 4 (DTO riêng tiền tố `/resident`).
- AD-5 quy tắc 1.
- AD-6 quy tắc 2, 3, 4 (`ZALO` hoặc `SELF_ENTRY`, mặc định `ZALO`; dạng kia 400). Văn bản kiến trúc giữ `SELF_ENTRY`; đợt này chỉ hiện thực nhánh `ZALO`.
- AD-16 quy tắc 4 (nguồn số là cấu hình triển khai; AD-16 đã thêm `mapStyleUrl` và khóa VietMap ngày 29/12) và quy tắc 7 (`/config`).
- AD-22 quy tắc 1 (giới hạn theo tài khoản) và quy tắc 4 (log). AD-22 ngày 29/12 đổi Geocoding Google thành VietMap; Zalo Graph vẫn là một trong ba đích gọi ra.
- AD-24 quy tắc 1, 2.
- AD-25 quy tắc 1. AD-27 quy tắc 6, 8, 10, 11.
- Không áp dụng: AD-19, AD-8 quy tắc 1, AD-21/VietMap (không thuộc 1.9).

**3. Quyết định kỹ thuật đã chốt, dùng cho `ZALO`:**
- D1 — Một DTO `ResidentPhoneRequest {accessToken?, phoneToken?, phone?}`. `phone` giữ trên DTO để nhánh `ZALO` trả 400 khi gửi thẳng số (R2).
- D2 — `ZALO_PHONE_TOKEN_INVALID` (400); lỗi tạm thời `ZALO_UNAVAILABLE` (503). Không 401.
- D3-ZALO — Số Graph khớp `^(\+?84|0)\d{9}$` sau khi bỏ khoảng trắng; lưu `0` + 9 chữ số. Chuẩn hóa nằm ở `modules/accounts`, không ở `integrations/zalo`.
- D4 — `residentPhoneSource` trên cấu hình triển khai; `/config` chỉ trả cho `RESIDENT`.
- D5 — Đổi token ngay ở 2a.
- D6 — `fetchUserId(accessToken)` so `zalo_id` phiên trước `/v2.0/me/info`.
- D7 — Điểm điều hướng tách riêng (Q10). Tạm thời: thoát 2a → tab Trang chủ hiện tại; đã đăng ký bấm "Gửi phản ánh" → cùng điểm điều hướng, về Trang chủ. Epic 2 sau này chỉ đổi điểm này sang màn gửi. Không tạo màn giữ chỗ.
- D8 — Câu chữ `[ASSUMPTION]` chờ duyệt; câu chỉ dùng cho `SELF_ENTRY` thuộc nhóm deferred. Lỗi SDK chưa xác định dùng thông báo chung (Q12), không dùng `err.phone-denied`.
- D9 — `LoginRateLimiter.consumeOrThrow("resident-phone:" + userId)`, setting `login_rate_limit_per_minute`.
- D10 — `UPDATE … WHERE registered_at IS NULL`; đã đăng ký thì trả đăng ký hiện tại.
- D11 — POST thành công mà `GET /me` lỗi: chỉ thử lại `GET /me`. Nút chính khóa khi đang gửi.
- D12 — Phân loại lỗi `getPhoneNumber` (Q12): chỉ từ chối quyền mới là `denied`. Mạng, SDK chưa sẵn, không lấy được token, và mã chưa xác định là nhánh khác; nhánh chưa xác định dùng thông báo chung + Thử lại.

**4. Tùy chọn, để sau:**
- O1 — CHECK `registered_at` kéo theo `phone`.
- O2 — Đổi tên `LoginRateLimiter` / setting riêng.
- O3 — Cờ đã đăng ký offline (Story 2.8).
- O4 — Ghi mã Graph thật vào `KET-QUA.md` sau khi kiểm thiết bị.
- O5 — Đưa rate limit lên trước bước đọc JSON (hiện malformed body 400 trước 429). Không cần cho AC.

## Boundaries & Constraints

**Always:**
- Đã/chưa đăng ký chỉ theo `registeredAt`. `phoneVerified` không dùng để quyết định đã đăng ký.
- Mỗi môi trường đúng một nguồn. Đợt này nguồn chạy được là `ZALO`; `demo` dùng `ZALO`.
- Thứ tự xử lý `POST /resident/phone` (sau 401/403 của filter/guard):
  1. Đọc body JSON. Trường lạ / JSON hỏng → 400 `MALFORMED_REQUEST` (xảy ra trước controller).
  2. Rate limit theo `userId` → 429. Request đã xác thực nhưng sai dạng vẫn tính hạn mức; Graph chưa bị gọi.
  3. Kiểm dạng theo nguồn đang bật → 400 kèm `fields` (kể cả tài khoản đã đăng ký). Nhánh `ZALO`: cấm `phone`; bắt buộc `accessToken` và `phoneToken`.
  4. Đọc tài khoản. Đã đăng ký → 200 đăng ký hiện tại; không gọi Graph; không chuẩn hóa số mới.
  5. `ZALO`: D6 → `/v2.0/me/info` → chuẩn hóa ở `PhoneNumbers.normalizeFromZalo` → ghi có điều kiện.
- Tài khoản đã đăng ký không bị ghi đè.
- Graph ngoài giao dịch DB; phần ghi một giao dịch.
- Số, `phoneToken`, `accessToken`, thân Graph không vào log, message, `toString()`, console.
- Graph client chỉ đọc `error` và `data.number`; trả số thô; không log giá trị.
- `getPhoneNumber`: `denied` chỉ khi mã thuộc danh sách từ chối bảo thủ (`-201`, `-202`, `-2002`) hoặc mã/message đã ghi nhận trên thiết bị thật. Lỗi khác không dùng copy `err.phone-denied`. Lỗi chưa xác định dùng thông báo chung và Thử lại.
- Điểm vào "Gửi phản ánh" và điểm thoát 2a gọi cùng một hàm điều hướng đích (D7).

**Never:**
- Không làm lại login/phiên/401 của Story 1.8.
- Không mật khẩu, OTP, SMS, họ tên.
- Không đổi số (1.10); không thêm `phone` vào `MeResponse`.
- Không làm 2b/`consent` (2.1), B1–B4 hay lệnh gửi (Epic 2 / 2.4).
- Không tạo màn giữ chỗ giả Epic 2.
- Không implement `SELF_ENTRY` trong đợt này; không xóa AC, PRD hay Architecture của `SELF_ENTRY`; không đánh dấu AC/task `SELF_ENTRY` là PASS.
- Không migration mới; không sửa spike 0.2.
- Không code, commit, push, deploy khi chưa được yêu cầu.

## I/O & Edge-Case Matrix

Phạm vi implementation đợt này: nguồn `ZALO`. Hàng `SELF_ENTRY` giữ để đối chiếu AC; trạng thái **deferred**, không chạy test nghiệm thu.

Request: `ResidentPhoneRequest { accessToken?, phoneToken?, phone? }`. Response 200: `ResidentPhoneResponse { phone, phoneVerified, registeredAt }`.

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| ZALO, lần đầu | Chưa đăng ký; `{accessToken, phoneToken}`; `/v2.0/me` cùng `zalo_id`; `/v2.0/me/info` `number` dạng `84…` hoặc `0…` | 200, `phone` dạng `0XXXXXXXXX`, `phoneVerified: true`; DB ghi ba cột | N/A |
| ZALO, gửi số | `{phone}` có hoặc không kèm token | 400 `VALIDATION_FAILED`, `fields[phone]`; Graph 0 lần | — |
| ZALO, thiếu token | thiếu/rỗng `accessToken` hoặc `phoneToken` | 400 `fields` theo trường; Graph 0 lần | — |
| ZALO, token tài khoản khác | `/v2.0/me` trả `id` khác phiên | 400 `ZALO_PHONE_TOKEN_INVALID`; `/v2.0/me/info` 0 lần | Ở lại 2a, Thử lại / Chia sẻ lại với token mới |
| ZALO, token sai/hết hạn | Graph token 452/-216/-124 hoặc 114–119 | 400 `ZALO_PHONE_TOKEN_INVALID` | `err.phone-expired` nếu hết hạn/token số; 401 phiên thì adapter 1.8 xử lý riêng |
| ZALO, Graph lỗi | timeout, 5xx, 408, 429, -1403, -1401, -203, mã lạ, thân hỏng, thiếu/sai dạng `number` | 503 `ZALO_UNAVAILABLE`; chưa đăng ký | `err.zalo` + Thử lại |
| Mini App, từ chối quyền | `getPhoneNumber` fail với mã bảo thủ (-201, -202, -2002) **hoặc** mã/message quan sát được trên thiết bị và được ghi vào Implementation Notes | Không gọi API; `registeredAt` vẫn rỗng; ở lại 2a; `err.phone-denied`; Thử lại | Không map mã khác sang `denied` |
| Mini App, SDK chưa sẵn / không chạy trong Zalo | `getPhoneNumber` chưa bind, hoặc SDK reject vì không phải Mini App (`mp web` / ngoài Zalo) | Không gọi API; ở lại 2a; thông báo lỗi chung; Thử lại | `PHONE_SDK_UNAVAILABLE`; không dùng `err.phone-denied` |
| Mini App, không lấy được token | Promise resolve nhưng `token` thiếu/rỗng (kể cả `mp web` trả `{number:""}`) | Không gọi API; ở lại 2a; thông báo lỗi chung; Thử lại | `PHONE_TOKEN_EMPTY` |
| Mini App, lỗi SDK chưa xác định | fail không thuộc danh sách từ chối; mã lạ; object lỗi không đọc được | Không gọi API; ở lại 2a; thông báo lỗi chung; Thử lại | `PHONE_SDK_ERROR` |
| Mini App, mất mạng phía SDK | nhận diện được mất mạng / timeout mạng khi gọi SDK | Không gọi API; ở lại 2a; thông báo lỗi mạng hoặc lỗi chung nếu không chắc; Thử lại | `NETWORK_ERROR` khi nhận diện được; còn lại `PHONE_SDK_ERROR` |
| Mini App, mất mạng khi POST | `fetch` ném lỗi mạng | Ở lại 2a; Thử lại với token **mới** | `NETWORK_ERROR` |
| Đã đăng ký, payload đúng dạng ZALO | `registered_at` có | 200 đăng ký hiện tại; DB không đổi; Graph 0 lần | — |
| Đã đăng ký, payload sai dạng | như các dòng 400 | Cùng 400 | — |
| Hai request đồng thời lần đầu | hai token, cùng tài khoản | Một `UPDATE` ghi; request kia 200 với đăng ký đã ghi | Không 500 |
| Vượt giới hạn | > `login_rate_limit_per_minute` / phút / tài khoản | 429; Graph 0 lần | `message` + Thử lại |
| Sai vai trò | cán bộ | 403; Graph 0 lần | — |
| Chưa đăng nhập / phiên hết | 401 | Adapter 1.8 mint lại, gửi lại một lần cùng body; D6 chặn nếu phiên mới là tài khoản khác | — |
| Trường lạ | `{phoneToken, zaloId}` | 400 `MALFORMED_REQUEST` | — |
| Đăng ký xong / đã đăng ký bấm Gửi phản ánh | `registeredAt` có sau GET `/me` | Thoát 2a nếu đang ở 2a; gọi điểm điều hướng D7; tạm thời về tab Trang chủ. Không mở màn gửi, không mở màn giữ chỗ | — |
| SELF_ENTRY (deferred) | cấu hình hoặc UI tự nhập | Không implement đợt này. AC giữ nguyên trên `epics.md`. Không đánh dấu PASS | Nếu process nhận `SELF_ENTRY` lúc khởi động: không lên, thông báo phương án đang hoãn |

</frozen-after-approval>

## Open Questions

Không còn câu hỏi mở cho phạm vi `ZALO`. Q10, Q11, Q12 đã chốt ngày 31/12/2026.

## Code Map

**Đã có trên nhánh hiện tại sau merge `develop` (`293255b`), dùng lại:**
- `apps/api/.../core/auth/SecurityConfiguration.java` — `/api/v1/resident/**` → `RESIDENT`.
- `apps/api/.../core/auth/AuthenticatedActor.java` — `userId`, `role`.
- `apps/api/.../core/auth/LoginRateLimiter.java` — `consumeOrThrow(String)`; `AuthController` đã dùng khóa `zalo:<ip>`.
- `apps/api/.../core/settings/DeploymentConfigProperties.java` — record `sourceUrl`, `commit`, `signingSecret`. Khởi tạo trực tiếp: `SignedFileUrlServiceTest`. Thêm field nguồn số (D4). Không tạo `ResidentAccountProperties`.
- `apps/api/.../core/settings/{ConfigController,ConfigProjectionResponse}.java` — `/config` theo vai trò; chưa có `residentPhoneSource`.
- `apps/api/.../core/error/{ApiErrorCode,ApiErrorMessages,BusinessException}.java` — đã có `ZALO_UNAVAILABLE`; chưa có `ZALO_PHONE_TOKEN_INVALID`. `PILOT_DOMAIN_PROTECTED` đã có từ story danh mục, không đụng.
- `apps/api/.../core/http/OutboundRestClientFactory.java` — timeout 5 s / 10 s.
- `apps/api/src/main/resources/application.yaml` — `cfrms.zalo.graph-base-url`, `cfrms.zalo.app-secret`. Chưa có `resident-phone-source`.
- `deploy/.env.example`, `deploy/secrets.example`, `deploy/compose.local.yaml`, `deploy/compose.local.fresh-verify.yaml`, `deploy/compose.demo.yaml` — đã có biến Zalo; thêm `CFRMS_RESIDENT_PHONE_SOURCE`.
- `contracts/openapi.json` — có `/api/v1/auth/zalo`, `/api/v1/config`; **không** có `/api/v1/resident/phone`.
- `packages/api-client` — `getMe`, `getConfig`; chưa có hàm đăng ký số.
- `apps/mini-app/src/about/AboutPanel.jsx` — mẫu `getConfig()`.
- `apps/mini-app/scripts/check-zmp-sdk-imports.mjs` — import `zmp-sdk` chỉ trong `src/zalo/`.
- `apps/mini-app/src/main.jsx` — `ShellHome` đang giữ tab Trang chủ / Giới thiệu bằng state `tab`; đây là vỏ sẽ gắn nút "Gửi phản ánh" và 2a.

**Story 1.8 đã có trên nhánh này (đối chiếu 31/12):**
- `db/migration/V202612292310__add_user_resident_registration_columns.sql` — `phone`, `phone_verified`, `registered_at`. Không CHECK O1, không unique `phone`.
- `modules/accounts/UserEntity.java` — getter phone/`phoneVerified`/`registeredAt`/`zaloId`; chưa có hàm ghi đăng ký.
- `modules/accounts/UserRepository.java` — `findByZaloId`, `findByIdForUpdate`.
- `modules/accounts/{ZaloLoginUseCase,ZaloLoginCommitUseCase,AuthController}.java` — mẫu Graph ngoài giao dịch; rate limit `zalo:`.
- `modules/accounts/{MeResponse,MeQueryUseCase}.java` — `registeredAt` trên `GET /me`. Đủ R6.
- `integrations/zalo/{ZaloGraphClient,ZaloGraphRestClient,ZaloIdentityResult,ZaloProperties,ZaloClientConfiguration}.java` — chỉ `fetchUserId`; **chưa** có `/v2.0/me/info`.
- Mini App `src/zalo/{auth.js,bind-sdk.js}` — `requestZaloAccessToken`; bind `getAccessToken`, `chooseImage`, `nativeStorage`, `openOutApp`. Chưa `getPhoneNumber`.
- `src/http/adapter.js` — 401 → mint lại → gửi lại một lần cùng `init`.
- `src/session/bootstrap.js`, `src/main.jsx` — `sessionState.me.registeredAt`; chưa nút Gửi phản ánh, chưa router.
- `src/session/zalo-login.test.mjs`, `ZaloLoginIT.java` — mẫu `fetch` giả và stub `HttpServer` `/v2.0/me`. IT 1.9 thêm context `/v2.0/me/info`.

**Chưa có, Story 1.9 tạo (nhánh `ZALO`):** Graph `fetchPhoneNumber`; route/use case/commit; `PhoneNumbers.normalizeFromZalo`; Mini App 2a + `src/zalo/phone.js`; điểm điều hướng D7; sinh lại hợp đồng.

**Đối chiếu Graph với Spike 0.2:**

| Điểm | Spike 0.2 | 1.9 dùng | Đã kiểm trên thiết bị thật? |
| --- | --- | --- | --- |
| `GET /v2.0/me/info`, header `access_token`, `code`, `secret_key` | Có | Như spike | Có (S2, Developer, iPhone) |
| Thân thành công `data.number` chuỗi chữ số | Có, đã che 3 số cuối | Chỉ đọc `error`, `data.number` | Dạng thân có; **tiền tố `84` chưa thấy trực tiếp** |
| Token hết hạn 2 phút, dùng lại token | Không thử | 114–119 → `ZALO_PHONE_TOKEN_INVALID` | **Chưa kiểm** |
| Graph -201/-202/-2002/-1403/-1401/-203 | Chỉ từ tài liệu đổi token | 503 hoặc 400 theo I/O Matrix | **Chưa kiểm** |
| SDK `getPhoneNumber` khi từ chối hộp quyền | Spike in `code`/`message` nguyên văn; S2 chỉ chạy ca đồng ý | D12, Q12 bảo thủ | **Chưa kiểm** — buổi thiết bị ghi mã thật rồi mới siết danh sách |
| Người dân thật | Không chạy được (M14) | — | **Chưa kiểm** |
| `/v2.0/me` + `appsecret_proof` (D6) | S0, S4 đạt | `fetchUserId` | Có |

**zmp-sdk 2.53.4 `getPhoneNumber` (đọc source SDK, chưa phải kết quả thiết bị):**
- Trong Mini App: gọi native `MP_GET_NUMBER`; success chỉ resolve khi có `token`; thiếu token → `clientNotSupport`.
- Ngoài Mini App (`mp web`): resolve `{number: ""}` — không có token.
- API không tồn tại: reject.
- `fail`: reject object lỗi native (`code`, `message`, `api`).
- iOS: delay 400 ms trước khi gọi native.
- Typings: `token` dùng một lần, hạn 2 phút; `number` deprecated.

## Tasks & Acceptance

**Execution — nhánh `ZALO` (phạm vi implement đợt này; không còn BLOCKED-1.8):**

*Cấu hình*
- [x] `ResidentPhoneSource.java` — enum nhận `ZALO` và `SELF_ENTRY` để khớp AD-6 / R8. Giá trị `SELF_ENTRY` lúc khởi động: không lên process, thông báo phương án đang hoãn (Q11). Không xóa tên `SELF_ENTRY` khỏi enum.
- [x] `DeploymentConfigProperties.java` — thêm nguồn số; `null`/blank → `ZALO`; sửa `SignedFileUrlServiceTest`.
- [x] `application.yaml` — `cfrms.deployment.resident-phone-source: ${CFRMS_RESIDENT_PHONE_SOURCE:ZALO}`.
- [x] `deploy/.env.example`, `deploy/secrets.example`, `deploy/compose.local.yaml`, `deploy/compose.local.fresh-verify.yaml`, `deploy/compose.demo.yaml` — biến nguồn số, mặc định `ZALO`. Không đặt `demo` sang `SELF_ENTRY`.
- [x] `ConfigController` / `ConfigProjectionResponse` — `residentPhoneSource` chỉ cho `RESIDENT`. Process chỉ lên khi nguồn là `ZALO`, nên `/config` đợt này trả `ZALO`.

Hành vi `CFRMS_RESIDENT_PHONE_SOURCE` đợt này:

| Giá trị | Kết quả |
| --- | --- |
| Không đặt / rỗng / khoảng trắng | `ZALO` |
| `ZALO` (không phân biệt hoa thường) | `ZALO` |
| `SELF_ENTRY` | Không khởi động; thông báo `SELF_ENTRY` đang hoãn, chưa implement |
| Giá trị khác | Không khởi động; lỗi nêu khóa cấu hình |

*Chuẩn hóa số ZALO*
- [x] `PhoneNumbers.normalizeFromZalo` trong `modules/accounts` — D3-ZALO. `integrations/zalo` không chuẩn hóa và không import `modules`.
- [x] `PhoneNumbersTest` cho ca Graph `84…`, `+84…`, `0…`, dạng lạ.

*Graph `/v2.0/me/info`*
- [x] `ZaloGraphClient.fetchPhoneNumber` + `ZaloPhoneResult` (`Verified` giữ số thô, `toString` không in số).
- [x] `ZaloGraphRestClient` — header spike; map mã theo I/O Matrix; log chỉ mã/trạng thái.

*Use case và route*
- [x] `ResidentPhoneRequest` / `ResidentPhoneResponse` — `toString` không in giá trị nhạy cảm.
- [x] `ResidentPhoneUseCase` — đúng thứ tự Always; D6; `normalizeFromZalo`. Chỉ nhánh `ZALO`.
- [x] `ResidentPhoneCommitUseCase` — SQL Design Notes.
- [x] `ResidentPhoneController` — rate limit sau khi đã có actor, trước use case; `@ApiResponses` 200/400/401/403/429/503.
- [x] `ZALO_PHONE_TOKEN_INVALID`.

*Hợp đồng*
- [x] Sinh lại `contracts/openapi.json`, `packages/api-client`, client Dart.

*Mini App*
- [x] `src/zalo/phone.js` — `requestPhoneToken()` phân loại D12/Q12; không log token. Chỉ mã từ chối bảo thủ mới trả `denied`. Mã chưa xác định trả `sdk-error`.
- [x] `src/zalo/bind-sdk.js` — bind `getPhoneNumber`.
- [x] `src/registration/registration-flow.js` — `denied | sdk-unavailable | token-empty | sdk-error | network | expired | unavailable | rate-limited | registered-unsynced | done`.
- [x] `src/registration/RegistrationStep.jsx` — 2a `ZALO`: câu Zalo + mục đích; nút chia sẻ; `err.phone-denied` chỉ khi `denied`; lỗi SDK chưa xác định / SDK chưa sẵn / token rỗng dùng thông báo chung; khóa nút khi đang gửi; luôn có Thử lại.
- [x] `src/registration/submit-destination.js` (D7) — một hàm đích sau đăng ký và khi đã đăng ký bấm "Gửi phản ánh". Đợt này hàm đó đưa về tab Trang chủ hiện tại. Comment rõ Epic 2 sẽ đổi thân hàm sang màn gửi. Không tạo `SubmitPlaceholder.jsx`.
- [x] `src/main.jsx` — nút "Gửi phản ánh" trên tab Trang chủ hiện có; `registeredAt == null` → 2a; đăng ký xong và đã đăng ký bấm nút → gọi D7. Không thêm router mới nếu state view trong `ShellHome` đủ. Không sửa nháp S8 / tab Giới thiệu ngoài việc gắn cổng đăng ký.
- [x] Test unit + README.

*Tài liệu khi implement*
- [x] EXPERIENCE.md OQ8 / D5; Copy Deck câu ZALO, gồm thông báo lỗi chung cho mã SDK chưa xác định. Không sửa nhánh `SELF_ENTRY` của UX (deferred).
- [x] `deferred-work.md` O1–O5; ghi `SELF_ENTRY` là deferred của Story 1.9 (Q11); `maskInfo` xử lý cho code thật.

**Execution — nhóm `SELF_ENTRY` (deferred, Q11). Giữ AC/PRD/Architecture. Không implement, không PASS, không xóa:**
- [deferred] `PhoneNumbers.normalizeSelfEntry` + khoảng trắng; Mini App `phone-format.js` cùng bảng ca.
- [deferred] Nhánh use case nhận `phone`, `phoneVerified = false`; gửi token → 400.
- [deferred] UI 2a ô số + Tiếp tục; lỗi theo trường.
- [deferred] `ResidentPhoneSelfEntryIT` và kiểm local/thiết bị `SELF_ENTRY`.
- [deferred] Câu chữ ô số / `err.phone-format` / `err.phone-required`.
- [deferred] Cho process khởi động khi `CFRMS_RESIDENT_PHONE_SOURCE=SELF_ENTRY` và phục vụ đúng dạng request đó.

**Test plan:**

| Yêu cầu | Test | Loại | Trạng thái |
| --- | --- | --- | --- |
| R1 | Unit: chưa đăng ký → 2a. Kiểm tay: câu Zalo + mục đích, không mật khẩu/SMS | unit + kiểm tay | unit PASS; kiểm trình duyệt 2a xong; thiết bị Zalo chờ |
| R2 | `ResidentPhoneZaloIT`: 200, DB, stub `/v2.0/me` rồi `/v2.0/me/info`; gửi `phone` → 400, Graph 0 | IT | PASS (IT + local `{phone}` → 400) |
| R3 | SDK fail mã bảo thủ → `denied`, không gọi API, hiện `err.phone-denied`, Thử lại gọi SDK lại | unit Mini App | unit PASS; mã SDK thiết bị chờ |
| D12 / Q12 | Tách test: chưa bind SDK → `sdk-unavailable`; resolve không `token` / `{number:""}` → `token-empty`; fail mã lạ → `sdk-error` + thông báo chung + Thử lại; **không** hiện `err.phone-denied` | unit Mini App | unit PASS; trình duyệt ngoài Zalo hiện lỗi chung + Thử lại |
| R4 | `ResidentPhoneSelfEntryIT`, UI tự nhập, 400 theo trường | IT + unit | **deferred** — không chạy, không PASS |
| R5 | IT bảng mã Graph; Mini App `expired`/`unavailable`; Thử lại lấy token mới | IT + unit | PASS automated; Graph/thiết bị thật chờ |
| R6 | `GET /me` sau POST; thoát 2a qua D7 về Trang chủ; lần bấm "Gửi phản ánh" sau không vào 2a và cũng qua D7 về Trang chủ | IT + unit | PASS automated; thiết bị chờ |
| R6 GET /me lỗi | `registered-unsynced`; Thử lại chỉ `getMe` | unit | PASS |
| D7 | Một hàm đích được gọi từ cả thoát 2a và nút đã đăng ký; không có `SubmitPlaceholder` | unit | PASS |
| R7 | 403 bốn vai trò; 401 không Bearer; output/log/`toString`/console không chứa số/token thử | IT + unit | PASS |
| D6 | Token tài khoản khác → 400, `/v2.0/me/info` 0 | IT | PASS |
| 401 retry | POST hai lần, Bearer mới, cùng body | unit Mini App | PASS |
| D9 | Hạn mức 2, request 3 → 429, Graph 0; ca `ZALO` | IT | PASS |
| D10 | POST lại sau khi đã đăng ký → 200 dữ liệu cũ, Graph 0 | IT | PASS |
| D10 đồng thời | Hai luồng, cả hai 200, một `registered_at` | IT | PASS |
| D11 | Hai lần gọi `submitZaloPhone` → một `getPhoneNumber`, một POST | unit | PASS |
| Cấu hình | blank → `ZALO`; `SELF_ENTRY` không lên process; giá trị lạ không lên; `/config` chỉ `RESIDENT` và trả `ZALO` | unit + IT | PASS; bật `SELF_ENTRY` **deferred** |
| Hợp đồng | `OpenApiContractIT`, route prefix, architecture, `check:clients`, `check:zmp-imports` | sẵn có | PASS |

**Acceptance Criteria hệ thống:**
- `getPhoneNumber` chỉ import trong `src/zalo/bind-sdk.js`.
- Không đặt biến nguồn số → `GET /config` của `RESIDENT` trả `ZALO`.
- Sau test 1.9, không thấy số/token thử trong output.
- AC `SELF_ENTRY` trên `epics.md` giữ nguyên; kết quả đợt này: **deferred**, không PASS.

**Mapping AC `epics.md` → phạm vi đợt này:**

| AC (Given / When) | Kết quả đợt này |
| --- | --- |
| Chưa đăng ký, bấm Gửi phản ánh lần đầu | Implement R1 trên vỏ hiện tại |
| `ZALO`, đồng ý cho số | Implement R2 |
| `ZALO`, từ chối cho số | Implement R3 + D12/Q12 |
| `SELF_ENTRY`, tự nhập số | **deferred** (R4) |
| Token hết hạn hoặc Graph lỗi | Implement R5 |
| Đăng ký vừa hoàn tất; lần sau bấm Gửi phản ánh | Implement R6; đích tạm thời Trang chủ qua D7 (Q10). "Tiếp tục gửi" đầy đủ thuộc Epic 2 |
| Không phải `RESIDENT` | Implement R7 |

## Implementation Notes

Ngày 31/12/2026. Phạm vi implement: `ZALO`. `SELF_ENTRY` giữ deferred, không PASS. Spec chuyển `in-review`; Story 1.9 chưa `done` vì còn AC deferred và nghiệm thu thiết bị Zalo.

**Đã làm**
- Backend: `POST /api/v1/resident/phone`, Graph `/v2.0/me` rồi `/v2.0/me/info`, D6, chuẩn hóa `0XXXXXXXXX`, ghi một lần khi `registered_at IS NULL`, rate limit `resident-phone:{userId}`, `ZALO_PHONE_TOKEN_INVALID` (400) / `ZALO_UNAVAILABLE` (503).
- Cấu hình: `CFRMS_RESIDENT_PHONE_SOURCE` mặc định `ZALO`; `SELF_ENTRY` làm process không khởi động; `GET /config.residentPhoneSource` chỉ cho `RESIDENT`.
- Mini App: nút Gửi phản ánh, bước 2a ZALO, phân loại SDK bảo thủ, D7 về Trang chủ. `getPhoneNumber` chỉ import trong `src/zalo/bind-sdk.js`.
- Hợp đồng: OpenAPI + client TS/Dart đã sinh lại; `pnpm check:clients` khớp.
- Mini App đọc `import.meta.env` (không còn `(import.meta).env`) để Vite nạp `VITE_*` khi chạy local.

**Kết quả automated / local (không ghi số điện thoại, token, hay thân Graph)**
- `apps/api`: `.\mvnw.cmd -B verify` với JDK 25 — BUILD SUCCESS. Surefire unit của lần verify: 191/191. Failsafe 260/260. `ResidentPhoneZaloIT` 9/9. `ConfigEndpointAndSourceUrlIT` 6/6. `OpenApiContractIT` 1/1. `PhoneNumbersTest` 2/2. `ResidentPhoneSourceTest` 2/2. `ZaloGraphRestClientTest` 5/5. `ArchitectureTest` 16/16.
- `pnpm check:clients` — OK (chạy lại sau verify, khớp Orval và Dart).
- `pnpm check:mini-app` — lint, typecheck, zmp-imports (35 file), 48/48 unit, build:check, size 0.38 MB. Chạy lại sau khi sửa `import.meta.env` và `vite-env.d.ts`.
- Local API tạm cổng 18080 (không rebuild Compose 8080): gửi `{phone}` → 400 `VALIDATION_FAILED`; token giả → 503 `ZALO_UNAVAILABLE` vì máy local chưa có App Secret; `GET /me` vẫn chưa đăng ký; không Bearer → 401; `/config` RESIDENT trả `ZALO`. Log local không chứa giá trị thăm dò.
- Log/output IT không chứa số/token thử của `ResidentPhoneZaloIT`.
- Trình duyệt Vite + phiên thử: chưa đăng ký thấy nút Gửi phản ánh; mở 2a với câu Zalo, không mật khẩu/SMS; ngoài Zalo bấm chia sẻ → thông báo chung + Thử lại, không dùng `err.phone-denied`; tab Giới thiệu vẫn tải được.
- Lần chạy API local đã áp dụng migration còn thiếu trên DB Compose local (`202612292310`). Image API Compose cổng 8080 vẫn là bản cũ, chưa có route 1.9.

**SDK / Graph**
- Chưa có mã `code`/`message` nguyên văn từ thiết bị Zalo thật. Danh sách từ chối vẫn là `-201`, `-202`, `-2002`.
- Chưa ghi mã Graph thật từ `/v2.0/me/info` trên môi trường có App Secret.

**Kết quả AC đợt này**

| AC | Kết quả |
| --- | --- |
| Chưa đăng ký, bấm Gửi phản ánh lần đầu | Implement + unit + kiểm trình duyệt 2a. Nghiệm thu Zalo thật: chờ |
| `ZALO`, đồng ý cho số | IT PASS. Thiết bị thật / Graph thật: chờ |
| `ZALO`, từ chối cho số | Unit D12/Q12 PASS. Mã SDK thật: chờ thiết bị |
| `SELF_ENTRY`, tự nhập số | **deferred** — không implement, không PASS |
| Token hết hạn hoặc Graph lỗi | IT + unit PASS. Thiết bị: chờ |
| Đăng ký vừa hoàn tất; lần sau bấm Gửi phản ánh | IT + unit D7 PASS. Đích tạm Trang chủ. Thiết bị: chờ |
| Không phải `RESIDENT` | IT 403/401 PASS |

**Chưa nghiệm thu / rủi ro**
- Quyền `getPhoneNumber` cho Người dân thật (M14); `demo` dùng tài khoản Developer.
- Câu chữ `[ASSUMPTION]` chờ duyệt.
- Image Compose local cổng 8080 chưa chứa code 1.9; cần rebuild khi người vận hành muốn kiểm Mini App với stack Compose. Agent không deploy.
- Không commit, không push.

## Spec Change Log

- 19/12/2026 — Review lần 1: chốt Q1–Q9; chỉ đăng ký lần đầu; bỏ CHECK; dùng `DeploymentConfigProperties`.
- 31/12/2026 — Đối chiếu nhánh sau merge `develop`. Baseline `293255b`. Gỡ BLOCKED-1.8. Migration thực tế `V202612292310`. Tách `SELF_ENTRY` thành nhóm điều kiện (Q11). Bỏ màn giữ chỗ; đích sau 2a là Q10. Phân loại lỗi `getPhoneNumber` (D12, Q12). Chuẩn hóa số chuyển hẳn sang `modules/accounts`. Ghi thứ tự JSON → rate limit → dạng request → Graph. Cập nhật AD-16/AD-22 sau 29/12 (không đổi phạm vi 1.9). KEEP: D1–D6, D8–D11, D10 không ghi đè, bảng đối chiếu spike.
- 31/12/2026 — Chốt Q10/Q11/Q12. D7: điểm điều hướng tách riêng, tạm thời về Trang chủ; không màn giữ chỗ. `SELF_ENTRY` deferred: giữ PRD/Architecture/AC; task và AC đánh dấu deferred, không PASS, không xóa; process không khởi động nếu cấu hình `SELF_ENTRY`. Q12: nhận diện bảo thủ; lỗi chưa xác định dùng thông báo chung + Thử lại; xác minh mã trên thiết bị thật.
- 31/12/2026 — Implement phạm vi `ZALO`. Ghi Implementation Notes, kết quả test và AC. Spec `in-review`. Không đánh dấu Story `done`. `SELF_ENTRY` vẫn deferred.

## Review Triage Log

## Design Notes

**Kiểm dạng ở use case:** nhánh `ZALO` cấm `phone` và ném `BusinessException(VALIDATION_FAILED, …, fields)`. Nhánh nhận `phone` thuộc `SELF_ENTRY` deferred; đợt này không thêm nhánh đó.

**Ghi một lần:**

```sql
UPDATE "user"
   SET phone = :phone, phone_verified = :verified, registered_at = :now
 WHERE id = :id AND role = 'RESIDENT' AND registered_at IS NULL
RETURNING phone, phone_verified, registered_at;
-- 0 dòng: đọc lại; registered_at có → 200 đăng ký hiện tại
```

**Rate limit so với validation:** `@RequestBody` chạy trước method controller, nên JSON hỏng không bị 429. Mọi request vào được controller đều bị rate limit trước khi gọi Graph. Đủ cho AD-22 với route này.

**Điểm điều hướng D7:** `main.jsx` không tự `setTab("home")` rải rác sau 2a hoặc trên nút đã đăng ký. Cả hai lối gọi `submit-destination.js`. Epic 2 chỉ sửa file đó.

**Lỗi SDK chưa xác định (Q12):** copy chung kiểu "Không lấy được số điện thoại lúc này." `[ASSUMPTION]` chờ duyệt, kèm Thử lại. Không dùng `err.phone-denied` trừ khi `denied`.

**Rủi ro:**
- Quyền `getPhoneNumber` cho Người dân thật chưa duyệt (M14); `demo` dùng tài khoản Developer.
- Mã Graph và mã SDK từ chối đánh dấu chưa kiểm; danh sách bảo thủ có thể bỏ sót mã từ chối thật, khi đó Mini App hiện lỗi chung và vẫn cho thử lại.
- `sprint-status.yaml` 1.8 vẫn `review` dù code đã merge — không chặn 1.9.
- `SELF_ENTRY` còn trên tài liệu quy hoạch; môi trường không được đặt nguồn đó cho đến khi nhóm deferred được mở lại.

## Verification

**Commands:**
- `cd apps/api; .\mvnw.cmd -B verify` — gồm `ResidentPhoneZaloIT`, `PhoneNumbersTest`, `ZaloGraphRestClientTest`, hợp đồng, route, architecture.
- `pnpm check:clients`
- `pnpm check:mini-app` — gồm unit `registration-flow` và `submit-destination`.
- Local `ZALO`: gửi `{phone}` → 400; token giả → 400 hoặc 503; `GET /me` vẫn chưa đăng ký; log không có số thử.
- `SELF_ENTRY` local/IT: **không chạy** đợt này (deferred).

**Manual checks (thiết bị Zalo, người vận hành deploy; agent không deploy):**
- Developer, `ZALO`, tài khoản mới: Gửi phản ánh → 2a.
- Từ chối hộp quyền → ở lại 2a; ghi **nguyên văn** `code`/`message` SDK vào Implementation Notes; chỉ khi khớp danh sách bảo thủ hoặc mã đã ghi nhận mới hiện `err.phone-denied`. Mã khác → thông báo chung + Thử lại.
- Tắt mạng hoặc gọi ngoài Zalo (nếu tái hiện được) → không hiện `err.phone-denied`.
- Cho phép → thoát 2a qua D7 về Trang chủ; DB `phone_verified = true`; log không có số; ghi 3 số cuối để xác nhận tiền tố Graph.
- Bấm liên tục → một hộp quyền, một POST.
- Mở lại app, đã đăng ký: Gửi phản ánh không mở 2a; về/ở Trang chủ qua D7.
- Token hết hạn / Graph lỗi → thử lại được.
- iOS và Android nếu có.

## Điều kiện implementation (31/12/2026, sau khi chốt Q10–Q12)

**Phạm vi `ZALO` đủ điều kiện bắt đầu implementation** trên nhánh `feat/1-9-resident-phone-registration` tại baseline `293255b`, sau khi người dùng xác nhận bắt đầu code.

- Dependency code Story 1.8 đã có trên nhánh.
- Q10, Q11, Q12 đã chốt; không còn câu hỏi mở chặn phạm vi `ZALO`.
- `SELF_ENTRY` deferred: không nằm trong đợt implement này; không chặn `ZALO`.
- Việc còn lại ngoài code: duyệt câu chữ `[ASSUMPTION]`; quyền `getPhoneNumber` cho Người dân thật (M14); xác minh mã SDK/Graph trên thiết bị khi có bản deploy. Các mục này không chặn bắt đầu code `ZALO` với tài khoản Developer.
- Spec giữ `draft` cho đến khi người dùng xác nhận bắt đầu implementation. Implementation `ZALO` đã chạy ngày 31/12/2026; chờ review. Chưa commit, chưa push, chưa deploy.
