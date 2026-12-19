---
title: 'Story 1.9: Người dân đăng ký tài khoản bằng số điện thoại'
type: 'feature'
created: '2026-12-19'
status: 'draft'
baseline_commit: 'af45424f07483dfca82a41324855bec2b17f1964'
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

**Approach:** Thêm `POST /api/v1/resident/phone` ở `modules/accounts` cho **đăng ký lần đầu**: nguồn `ZALO` (mặc định) đổi token `getPhoneNumber` qua Zalo Graph `/v2.0/me/info` và lưu `phoneVerified = true`; nguồn `SELF_ENTRY` nhận số tự nhập, lưu `phoneVerified = false`; cả hai ghi `registeredAt` đúng một lần. Mini App thêm nút "Gửi phản ánh" mở bước đăng ký 2a khi `GET /me` trả `registeredAt` rỗng, đọc nguồn số qua `GET /config`, đăng ký xong thì sang màn giữ chỗ của Epic 2.

**Trạng thái phụ thuộc (19/12/2026):** Story 1.8 (`origin/feat/1-8-zalo-resident-login`, commit `2386cc7`, PR #33) đang review, chưa vào `develop`. Nhánh `feat/1-9-resident-phone-registration` trùng `develop` (`af45424`). Task **[BLOCKED-1.8]** chỉ làm sau khi 1.8 merge và đã chạy mục "Đối chiếu lại sau khi 1.8 merge".

**Quyết định (19/12/2026, người dùng):**
- Q1–Q9 theo phương án A của bản draft, kèm các điều chỉnh dưới đây.
- Q3: chuẩn hóa về `0XXXXXXXXX`. `SELF_ENTRY` chấp nhận khoảng trắng giữa các chữ số. Backend và Mini App dùng cùng một quy tắc và cùng một bảng ca test.
- Q5: đăng ký hoàn tất ở 2a, `registeredAt` ghi khi lưu số thành công. Trạng thái đăng ký (`registeredAt`) tách khỏi trạng thái đồng ý xử lý dữ liệu (bảng `consent`, Story 2.1). Ghi quyết định và nội dung xin số điện thoại vào EXPERIENCE.md.
- Q6: bắt buộc kiểm access token Zalo thuộc cùng `zaloId` với tài khoản của phiên; có test từ chối token của tài khoản khác.
- Q7: chỉ làm điểm vào đăng ký và màn giữ chỗ tối thiểu; không làm nghiệp vụ Epic 2.
- Q9: dùng lại `LoginRateLimiter` có sẵn, có test vượt giới hạn.
- Story 1.9 chỉ đăng ký lần đầu. `POST /resident/phone` không ghi đè `phone`, `phoneVerified`, `registeredAt` của tài khoản đã đăng ký; request hợp lệ của tài khoản đã đăng ký trả đăng ký hiện tại, không đổi dữ liệu. Đổi số thuộc Story 1.10.
- Phạm vi chuẩn là Description, AC và ràng buộc chính thức của Story 1.9; đề xuất khác chỉ áp dụng khi cần cho AC, kiến trúc, bảo mật hoặc toàn vẹn dữ liệu.

## Phân loại yêu cầu

**1. Bắt buộc từ Story 1.9 (AC và ràng buộc):**
- R1 — Chưa đăng ký bấm "Gửi phản ánh" lần đầu → mở bước đăng ký; có lời xác nhận dùng tài khoản Zalo và lời giải thích mục đích (Cán bộ phường liên hệ khi cần); chỉ có số điện thoại, không mật khẩu, không mã SMS.
- R2 — `ZALO`: `getPhoneNumber` → token tới `POST /api/v1/resident/phone` → đổi qua Graph `/v2.0/me/info` → lưu `phoneVerified = true`, ghi `registeredAt`; gửi thẳng số thay token → 400.
- R3 — `ZALO`, từ chối chia sẻ: vẫn chưa đăng ký, ở lại bước đăng ký, giải thích cần số để gửi phản ánh, cho thử lại.
- R4 — `SELF_ENTRY`: lưu `phoneVerified = false`, ghi `registeredAt`, không xác minh; số sai dạng → 400 kèm lỗi theo trường; không nhập số thì không đăng ký được; gửi token thay số → 400.
- R5 — Token hết hạn hoặc Graph lỗi: backend trả lỗi, vẫn chưa đăng ký, Mini App cho thử lại.
- R6 — Đăng ký xong: `GET /me` trả đã đăng ký, vai trò vẫn `RESIDENT`; Mini App thoát bước đăng ký; lần sau bấm "Gửi phản ánh" không hiện bước đăng ký.
- R7 — Tài khoản không phải `RESIDENT` gọi route → 403; số điện thoại không xuất hiện trong log.
- R8 — Ghi đúng ba cột do Story 1.8 tạo; nguồn số do cấu hình triển khai quyết định; `demo` dùng `ZALO`; quy tắc dạng số theo mục "Cần chốt" (đã chốt ở Q3).

**2. Bắt buộc từ Architecture (đã đối chiếu `ARCHITECTURE-SPINE.md`):**
- AD-1 quy tắc 1: client kiểm sớm, backend luôn kiểm lại. Quy tắc 3, 4: DTO, enum, mã lỗi khai ở backend; `openapi.json` và hai client sinh lại, không sửa tay. Quy tắc 6: client coi enum lạ là `UNKNOWN`.
- AD-2 quy tắc 3: guard toàn cục theo tiền tố (đã có, cho 403). Quy tắc 4: route dưới `/resident` trả DTO riêng của tiền tố, không trả `MeResponse` hay entity.
- AD-5 quy tắc 1: phiên phía server; tài khoản khóa hoặc phiên hết → 401 (đã có ở bộ lọc phiên).
- AD-6 quy tắc 2, 3: không tin danh tính client gửi; token số điện thoại chỉ đổi ở backend qua `/v2.0/me/info`; app secret chỉ ở backend. Quy tắc 4: chưa/đã đăng ký theo `registeredAt`; tự nhập lưu `phoneVerified = false`; nguồn `ZALO`/`SELF_ENTRY`, mặc định `ZALO`; chỉ nhận dạng của phương án đang bật, dạng kia 400.
- AD-16 quy tắc 4: nguồn số là cấu hình triển khai, không sửa qua UI. Quy tắc 7: client lấy cấu hình qua `/config`, phép chiếu theo vai trò.
- AD-22 quy tắc 1: giới hạn tần suất tính theo tài khoản. Quy tắc 4: log không ghi số điện thoại, token.
- AD-24 quy tắc 1, 2: Graph chỉ trong `integrations/zalo`; `zmp-sdk` chỉ trong `apps/mini-app/src/zalo`; `POST /resident/phone` là một trong bốn endpoint được biết tới Zalo.
- AD-25 quy tắc 1: một use case một giao dịch.
- AD-27 quy tắc 6: lỗi nghiệp vụ là exception không kiểm. Quy tắc 8: client gọi Zalo dùng mapper nới lỏng; API dùng mapper chặt (trường lạ → 400). Quy tắc 10: chỉ `core/error` viết thân lỗi. Quy tắc 11: client gọi ra ngoài có thời hạn kết nối và đọc.
- Không áp dụng: AD-19 (chỉ bốn lệnh mang `Idempotency-Key`, lệnh này không thuộc), AD-8 quy tắc 1 (chỉ liệt kê chỉ mục duy nhất, không có bất biến nào về `phone`).

**3. Quyết định kỹ thuật phục vụ implementation (đã chốt):**
- D1 (Q1) — Một DTO `ResidentPhoneRequest {accessToken?, phoneToken?, phone?}`; response `ResidentPhoneResponse {phone, phoneVerified, registeredAt}`, 200. Graph `/v2.0/me/info` cần cả access token người dùng nên body `ZALO` có `accessToken`.
- D2 (Q2) — Mã mới `ZALO_PHONE_TOKEN_INVALID` (400) cho token sai/hết hạn và token của tài khoản khác; lỗi tạm thời dùng lại `ZALO_UNAVAILABLE` (503) của 1.8. Không dùng 401 vì adapter Mini App coi 401 là hết phiên.
- D3 (Q3) — Bỏ mọi khoảng trắng, rồi phải khớp `^0\d{9}$` hoặc `^\+84\d{9}$`; lưu `0` + 9 chữ số. Số từ Graph phải khớp `^(\+?84|0)\d{9}$`, chuyển về cùng dạng. Không chấp nhận dấu chấm, gạch nối.
- D4 (Q4) — Thêm trường `residentPhoneSource` vào `DeploymentConfigProperties` (`cfrms.deployment.resident-phone-source`, biến `CFRMS_RESIDENT_PHONE_SOURCE`); `GET /config` trả `residentPhoneSource` chỉ cho `RESIDENT`.
- D5 (Q5) — Đổi token ngay ở 2a; Story 2.1 sau này chèn 2b giữa 2a và B1 bằng `GET /resident/consent`, không đụng `registeredAt`.
- D6 (Q6) — Trước khi đổi số, gọi `fetchUserId(accessToken)` của 1.8, so với `zalo_id` của tài khoản phiên; khác → 400 `ZALO_PHONE_TOKEN_INVALID`, không gọi `/v2.0/me/info`.
- D7 (Q7) — Nút hero "Gửi phản ánh" ở Trang chủ của vỏ hiện tại và màn giữ chỗ một dòng + Về Trang chủ.
- D8 (Q8) — Câu chữ mới ghi `[ASSUMPTION]` chờ duyệt (xem Tasks, mục Tài liệu).
- D9 (Q9) — `LoginRateLimiter.consumeOrThrow("resident-phone:" + userId)`, dùng setting có sẵn `login_rate_limit_per_minute` (mặc định 20/phút), không thêm khóa setting; vượt → 429 `TOO_MANY_REQUESTS`; kiểm trước mọi lời gọi Graph.
- D10 — Chỉ đăng ký lần đầu: `UPDATE … WHERE registered_at IS NULL`; tài khoản đã đăng ký (kể cả do request đồng thời vừa ghi) nhận đăng ký hiện tại, 200, không đổi dữ liệu.
- D11 — Mini App: POST thành công mà `GET /me` lỗi thì chỉ thử lại `GET /me`, không xin lại token số; nút chính khóa trong lúc gửi.

**4. Cải tiến tùy chọn, để sau (ghi vào `deferred-work.md` khi implement):**
- O1 — `CHECK (registered_at IS NULL OR phone IS NOT NULL)` trên `user`. Không cần cho 1.9: lệnh `UPDATE` duy nhất ghi cả hai cột cùng lúc, và AD-8 không đòi bất biến này. Dữ liệu hiện có tương thích (mọi dòng có `registered_at` rỗng sau migration của 1.8), nên thêm sau được nếu Story 1.10 hoặc review yêu cầu.
- O2 — Đổi tên `LoginRateLimiter` thành bộ giới hạn chung, hoặc setting riêng cho `/resident/phone`.
- O3 — Lưu cờ đã đăng ký trong `nativeStorage` để mở luồng gửi khi ngoại tuyến (thuộc Story 2.8).
- O4 — Ghi mã lỗi Graph thật của `/v2.0/me/info` (token hết hạn, quyền chưa duyệt) vào `spikes/zalo-login/KET-QUA.md` sau khi kiểm trên thiết bị.

## Boundaries & Constraints

**Always:**
- Trạng thái đăng ký chỉ suy từ `registeredAt` (`null` = chưa đăng ký). `phoneVerified` chỉ ghi nguồn số, không dùng để quyết định đã đăng ký. Trạng thái đồng ý (Story 2.1) không ảnh hưởng `registeredAt`.
- Mỗi môi trường đúng một nguồn số; `demo` dùng `ZALO`.
- Kiểm dạng request theo nguồn đang bật trước mọi việc khác (kể cả với tài khoản đã đăng ký); dạng của nguồn kia → 400.
- Tài khoản đã đăng ký không bị ghi đè; lệnh ghi có điều kiện `registered_at IS NULL`; không ghi được vì đã đăng ký thì trả đăng ký hiện tại, không phải lỗi.
- Với tài khoản đã đăng ký, không gọi Graph (không tiêu token, không tốn hạn mức).
- Lời gọi Graph chạy ngoài giao dịch DB, theo mẫu `ZaloLoginUseCase` → `ZaloLoginCommitUseCase` của 1.8; phần ghi là một giao dịch.
- Số điện thoại, `phoneToken`, `accessToken` và thân response Graph không xuất hiện trong log, message lỗi, message exception, `toString()` của request/response/kết quả Graph, và console của Mini App. Lỗi parse thân Graph chỉ log tên lớp exception.
- Backend chỉ đọc `error` và `data.number` từ thân `/v2.0/me/info`; `number` khác dạng thì coi là lỗi Graph, không lưu, không log giá trị.
- Mini App và backend dùng cùng quy tắc dạng số (D3) và cùng bảng ca test.

**Never:**
- Không làm lại `POST /auth/zalo`, tạo tài khoản, phiên, lưu token phiên, xử lý 401 của Story 1.8; chỉ gọi lại.
- Không mật khẩu, OTP, SMS, không trường nào ngoài số điện thoại.
- Không đổi số cho tài khoản đã đăng ký (Story 1.10); không thêm `phone` vào `MeResponse` (Story 1.10).
- Không làm bước đồng ý 2b, `/resident/consent` (Story 2.1), màn B1–B4 (Epic 2), chặn gửi phản ánh khi chưa đăng ký (Story 2.4).
- Không thêm migration, chỉ mục duy nhất hay CHECK trên `phone` ở story này (O1).
- Không lưu access token hay token số điện thoại ở backend; Mini App không tái dùng token số khi thử lại sau lỗi từ backend.
- Không sửa code trong `C:\FPT_University\DATN\wrms-story-1-8`; không merge nhánh 1.8 vào nhánh 1.9.
- Không code, commit, push, `zmp deploy`, `zmp start -D` khi chưa được yêu cầu.

## I/O & Edge-Case Matrix

Request: `ResidentPhoneRequest { accessToken?: string, phoneToken?: string, phone?: string }`. Response 200: `ResidentPhoneResponse { phone, phoneVerified, registeredAt }`. Thứ tự xử lý: giới hạn tần suất → kiểm dạng theo nguồn → đọc tài khoản (đã đăng ký thì trả luôn) → (`ZALO`) kiểm `zaloId` → đổi số → chuẩn hóa → ghi có điều kiện.

| Scenario | Input / State | Expected Output / Behavior | Error Handling |
|----------|--------------|---------------------------|----------------|
| ZALO, lần đầu | Chưa đăng ký; `{accessToken, phoneToken}`; `/v2.0/me` trả `id` = `zalo_id` của phiên; `/v2.0/me/info` trả `{"data":{"number":"84912345678"},"error":0}` | 200 `{phone:"0912345678", phoneVerified:true, registeredAt}`; DB ghi ba cột; `GET /me` có `registeredAt`, `role = RESIDENT` | N/A |
| ZALO, gửi số | `{phone}`, có hoặc không kèm token | 400 `VALIDATION_FAILED`, `fields[phone]`; DB không đổi; Graph 0 lần | — |
| ZALO, thiếu token | thiếu/rỗng `accessToken` hoặc `phoneToken` | 400 `VALIDATION_FAILED`, `fields` theo trường; Graph 0 lần | — |
| ZALO, token của tài khoản khác | `/v2.0/me` trả `id` khác `zalo_id` của phiên | 400 `ZALO_PHONE_TOKEN_INVALID`; DB của cả hai tài khoản không đổi; `/v2.0/me/info` 0 lần | Mini App về 2a, Chia sẻ lại |
| ZALO, token sai/hết hạn | `/v2.0/me` trả mã token sai (452, -216, -124), hoặc `/v2.0/me/info` trả mã token (114–119, -201, -202, -2002) | 400 `ZALO_PHONE_TOKEN_INVALID`; DB không đổi | Mini App `err.phone-expired`, Chia sẻ lại gọi `getPhoneNumber` mới |
| ZALO, Graph lỗi | timeout, 5xx, 408, 429, mã -1403, -1401, -203, mã không biết, thân không đọc được, thiếu `number`, `number` khác dạng (vd. `"+84 912…"`) | 503 `ZALO_UNAVAILABLE`; DB không đổi; log chỉ mã/trạng thái HTTP | Mini App `err.zalo` + Thử lại (token mới) |
| SELF_ENTRY, hợp lệ | `"0912345678"`, `"+84912345678"`, `" 0912 345 678 "` | 200 `{phone:"0912345678", phoneVerified:false, registeredAt}`; Graph 0 lần | N/A |
| SELF_ENTRY, sai dạng | `"912345678"`, `"09123456789"`, `"+8491234567"`, `"84912345678"`, `"0912.345.678"`, `"abc"` | 400 `VALIDATION_FAILED`, `fields[phone]` = `err.phone-format`; DB không đổi | Lỗi dưới ô |
| SELF_ENTRY, trống | thiếu `phone`, `""`, chỉ khoảng trắng | 400 `VALIDATION_FAILED`, `fields[phone]` = `err.phone-required` | Mini App không gửi khi ô trống |
| SELF_ENTRY, gửi token | có `accessToken` hoặc `phoneToken` | 400 `VALIDATION_FAILED`, `fields[phoneToken]` hoặc `fields[accessToken]` | — |
| Đã đăng ký, request hợp lệ | `registered_at` đã có; payload đúng dạng nguồn đang bật (số khác hoặc token mới) | 200 với đăng ký **hiện tại**; DB không đổi; Graph 0 lần | — |
| Đã đăng ký, request sai dạng | như các dòng 400 ở trên | Cùng 400 như tài khoản chưa đăng ký | — |
| Hai request đồng thời lần đầu | cùng tài khoản, hai số khác nhau (`SELF_ENTRY`) hoặc hai token (`ZALO`) | Đúng một `UPDATE` ghi; request kia đọc lại và nhận 200 với đăng ký đã ghi; `registered_at` một giá trị | Không trả 500 |
| Vượt giới hạn | > `login_rate_limit_per_minute` request/phút của cùng tài khoản | 429 `TOO_MANY_REQUESTS`; Graph 0 lần cho request bị chặn | Mini App hiện `message` + Thử lại |
| Sai vai trò | phiên `WARD_OFFICER`, `WARD_LEADER`, `ADMIN`, `TASK_ASSIGNEE` | 403 `FORBIDDEN`; DB không đổi; Graph 0 lần | — |
| Chưa đăng nhập / phiên hết / tài khoản khóa | không Bearer, token hết hạn, `locked_at` có | 401 `UNAUTHENTICATED` | Adapter 1.8 đăng nhập lại ngầm, gửi lại đúng một lần cùng body; D6 chặn nếu phiên mới thuộc tài khoản khác |
| Trường lạ | `{phone, zaloId}` | 400 `MALFORMED_REQUEST` | — |

</frozen-after-approval>

## Code Map

**Đã có trên `develop` (dùng lại):**
- `apps/api/.../core/auth/SecurityConfiguration.java` -- `/api/v1/resident/**` → `hasRole(RESIDENT)`; không sửa.
- `apps/api/.../core/auth/LoginRateLimiter.java` -- bucket4j theo khóa chuỗi, giới hạn từ `SettingKey.LOGIN_RATE_LIMIT_PER_MINUTE`, có `clear()` cho test; 1.8 đã dùng với khóa `zalo:<ip>`.
- `apps/api/.../core/settings/DeploymentConfigProperties.java` -- record `cfrms.deployment.*` (cấu hình triển khai); thêm một trường. Nơi khởi tạo trực tiếp: `SignedFileUrlServiceTest`.
- `apps/api/.../core/settings/{ConfigController,ConfigProjectionResponse}.java` -- phép chiếu `/config` theo vai trò, `@JsonInclude(NON_NULL)`.
- `apps/api/.../core/error/{ApiErrorCode,ApiErrorMessages,GlobalExceptionHandler,BusinessException,ApiErrorField}.java` -- `BusinessException(code, message, fields)` như `ChangePasswordUseCase`; lỗi đọc JSON → `MALFORMED_REQUEST`, không log.
- `apps/api/.../core/http/OutboundRestClientFactory.java` -- `lenientExternalBuilder()`, timeout 5 s / 10 s (`cfrms.http.*`).
- `apps/api/src/main/resources/application.yaml` -- không có cấu hình `logging.*`, không có bộ lọc ghi log request/response trong code (đã tìm, không có).
- `apps/api/src/test/.../core/auth/{RoutePrefixAuditIT,SecurityRoutePrefixTest}.java`, `architecture/ArchitectureTest.java`, `core/openapi/OpenApiContractIT.java` -- tự bao route mới.
- `packages/api-client` (orval; hàm sinh trả `{status, data}`, không ném khi 4xx/5xx), `scripts/contracts/generate-dart-client.mjs`.
- `apps/mini-app/src/about/AboutPanel.jsx` -- mẫu gọi `getConfig()`.

**Do Story 1.8 cung cấp, chưa merge (đọc tại `wrms-story-1-8`, `2386cc7`) — đủ cho 1.9, không cần migration mới:**
- `db/migration/V202612111635__add_user_resident_registration_columns.sql` -- `phone text NULL CHECK (phone IS NULL OR btrim(phone) <> '')`, `phone_verified boolean NOT NULL DEFAULT false`, `registered_at timestamptz NULL`.
- `modules/accounts/UserEntity.java` -- getter `getPhone/isPhoneVerified/getRegisteredAt`, chưa có hàm ghi; `UserRepository.findByZaloId`.
- `modules/accounts/{ZaloLoginUseCase,ZaloLoginCommitUseCase}.java` -- mẫu Graph ngoài giao dịch → commit `@Transactional` bằng `JdbcClient`.
- `modules/accounts/{MeResponse,MeQueryUseCase}.java` -- `registeredAt` trong `GET /me`: đủ cho R6, không sửa.
- `integrations/zalo/{ZaloGraphClient,ZaloGraphRestClient,ZaloIdentityResult,ZaloProperties,ZaloClientConfiguration}.java` -- `fetchUserId` (`/v2.0/me?fields=id`, header `access_token` + `appsecret_proof`); bảng mã lỗi token 452/-216/-124 và mã tạm thời; log chỉ mã/tên lớp; `appSecret` bắt buộc ngoài `local`.
- `core/error/ApiErrorCode.ZALO_UNAVAILABLE` (503).
- `apps/mini-app/src/zalo/{auth.js,bind-sdk.js}` -- `requestZaloAccessToken()`; điểm import `zmp-sdk` duy nhất.
- `apps/mini-app/src/http/adapter.js` -- `authenticatedShellFetch`: 401 → xóa token nếu còn là token vừa bị từ chối → mint phiên mới qua `getAccessToken` → gửi lại đúng một lần cùng `init`.
- `apps/mini-app/src/session/{bootstrap.js,store.js}`, `src/main.jsx` -- `sessionState.me.registeredAt`; vỏ thăm dò tab Trang chủ/Giới thiệu, chưa có nút Gửi phản ánh, chưa có router.
- `apps/mini-app/src/session/zalo-login.test.mjs`, `apps/api/src/test/.../accounts/ZaloLoginIT.java` -- mẫu test `fetch` giả và stub Graph bằng `HttpServer` + `@DynamicPropertySource`.

**Đối chiếu Graph với Spike 0.2 (`spec-0-2`, `spikes/zalo-login/KET-QUA.md` S2, `ZaloLoginSpike.callInfo`):**

| Điểm | Spike 0.2 | 1.9 dùng | Đã kiểm trên thiết bị thật? |
| --- | --- | --- | --- |
| Phương thức, URL | `GET https://graph.zalo.me/v2.0/me/info` | Như spike, base URL từ `cfrms.zalo.graph-base-url` của 1.8 | Có (S2, tài khoản Developer, iPhone) |
| Header | `access_token`, `code`, `secret_key` | Như spike; `code` = `phoneToken` | Có (S2) |
| Thân thành công | `{"data":{"number":"…870"},"error":0,"message":"Success"}`, `number` là chuỗi chữ số (đã che) | Chỉ đọc `error`, `data.number` | Có dạng thân; **tiền tố `84` chưa thấy trực tiếp** (spike che, chỉ giữ 3 số cuối) — vì vậy 1.9 nhận `^(\+?84|0)\d{9}$` |
| Timeout | 5 s kết nối, 10 s đọc | `OutboundRestClientFactory` (cùng giá trị) | Không áp dụng |
| Token hết hạn (2 phút), dùng lại token | Không thử | Ánh xạ nhóm 114–119 → `ZALO_PHONE_TOKEN_INVALID` | **Chưa kiểm** (mã lấy từ tài liệu Zalo) |
| -201, -202, -2002 (từ chối), -1403 (chưa xin quyền), -1401, -203 | Chỉ liệt kê từ tài liệu | Theo I/O Matrix | **Chưa kiểm** |
| Người dân thật (không có vai trò trên Mini App) | Không chạy được (quyền chưa duyệt, M14) | — | **Chưa kiểm**; `pilot` cần `SELF_ENTRY` tới khi được duyệt |
| `/v2.0/me` + `appsecret_proof` (dùng cho D6) | S0, S4 đạt | `fetchUserId` của 1.8 | Có (S0, S4) |

## Tasks & Acceptance

**Execution:**

*Backend — cấu hình nguồn số (không phụ thuộc 1.8)*
- [ ] `apps/api/.../core/settings/ResidentPhoneSource.java` (mới) -- enum `ZALO`, `SELF_ENTRY`, `@Schema(enumAsRef = true)` -- `core` cần thấy kiểu này cho `/config`; R8, AD-6 quy tắc 4.
- [ ] `apps/api/.../core/settings/DeploymentConfigProperties.java` -- thêm `ResidentPhoneSource residentPhoneSource`; `null` → `ZALO`; sửa nơi khởi tạo trong `SignedFileUrlServiceTest` -- AD-16 quy tắc 4.
- [ ] `apps/api/src/main/resources/application.yaml` -- `cfrms.deployment.resident-phone-source: ${CFRMS_RESIDENT_PHONE_SOURCE:ZALO}`.
- [ ] `deploy/.env.example`, `deploy/compose.local.yaml`, `deploy/compose.local.fresh-verify.yaml` -- `CFRMS_RESIDENT_PHONE_SOURCE: ${CFRMS_RESIDENT_PHONE_SOURCE:-ZALO}`, chú thích "`ZALO` | `SELF_ENTRY`; `demo` dùng `ZALO`".
- [ ] `apps/api/.../core/settings/{ConfigController,ConfigProjectionResponse}.java` -- trường `residentPhoneSource` (nullable), chỉ khác `null` khi vai trò `RESIDENT` -- AD-16 quy tắc 7.

Hành vi biến môi trường (Spring nới lỏng khi đổi chuỗi sang enum):

| Giá trị `CFRMS_RESIDENT_PHONE_SOURCE` | Kết quả |
| --- | --- |
| Không đặt | `ZALO` (giá trị mặc định của placeholder) |
| Chuỗi rỗng hoặc chỉ khoảng trắng | `ZALO` (Spring đổi chuỗi rỗng thành `null`, record đặt `ZALO`; Compose cũng thay rỗng bằng `ZALO`) |
| `ZALO`, `SELF_ENTRY` (không phân biệt hoa thường, ví dụ `self_entry`) | Giá trị tương ứng |
| Giá trị khác (`SMS`, `OTP`, `ZALO1`) | Backend không khởi động; lỗi bind nêu khóa `cfrms.deployment.resident-phone-source` |

*Backend — quy tắc dạng số (không phụ thuộc 1.8)*
- [ ] `apps/api/.../modules/accounts/PhoneNumbers.java` (mới, package-private, hàm tĩnh) -- `normalizeSelfEntry(String)` và `normalizeFromZalo(String)` trả `Optional<String>` theo D3; không log, không đưa giá trị vào exception.
- [ ] `apps/api/src/test/resources/phone-format-cases.json` (mới) -- bảng ca đúng/sai/chuẩn hóa dùng chung; `PhoneNumbersTest` đọc file này. Mini App có bản sao ở `src/registration/phone-format-cases.json`; test hai bên khẳng định cùng kết quả. Khi sửa một bản phải sửa bản kia (ghi trong README hai app).

*Backend — Zalo Graph `/v2.0/me/info` [BLOCKED-1.8]*
- [ ] `apps/api/.../integrations/zalo/ZaloGraphClient.java` -- thêm `ZaloPhoneResult fetchPhoneNumber(String accessToken, String phoneToken)`.
- [ ] `apps/api/.../integrations/zalo/ZaloPhoneResult.java` (mới) -- sealed `Verified(String number)`, `InvalidToken()`, `Unavailable()`; `Verified.toString()` không in số.
- [ ] `apps/api/.../integrations/zalo/ZaloGraphRestClient.java` -- gọi theo bảng đối chiếu Spike 0.2; record payload chỉ `error` + `data.number`; ánh xạ mã theo I/O Matrix; log chỉ mã/trạng thái; kiểm `number` theo D3 trước khi trả `Verified`.

*Backend — use case và route [BLOCKED-1.8]*
- [ ] `apps/api/.../modules/accounts/ResidentPhoneRequest.java` (mới) -- record ba trường nullable; `toString()` chỉ in trường nào có mặt, không in giá trị.
- [ ] `apps/api/.../modules/accounts/ResidentPhoneResponse.java` (mới) -- `phone`, `phoneVerified`, `registeredAt` (`Instant`); `toString()` không in `phone`.
- [ ] `apps/api/.../modules/accounts/ResidentPhoneUseCase.java` (mới, không giao dịch) -- theo thứ tự ở I/O Matrix: kiểm dạng theo nguồn (lỗi → `BusinessException(VALIDATION_FAILED, …, fields)`); đọc tài khoản phiên, đã đăng ký → trả hiện tại; `ZALO`: `fetchUserId` → so `zalo_id` → `fetchPhoneNumber` → `normalizeFromZalo`; `SELF_ENTRY`: `normalizeSelfEntry`; gọi commit.
- [ ] `apps/api/.../modules/accounts/ResidentPhoneCommitUseCase.java` (mới, `@Transactional`) -- `UPDATE` có điều kiện ở Design Notes; 0 dòng → đọc lại trong cùng giao dịch và trả đăng ký hiện tại; chỉ khi đọc lại vẫn thấy `registered_at` rỗng mới là lỗi nội bộ.
- [ ] `apps/api/.../modules/accounts/ResidentPhoneController.java` (mới) -- `POST /api/v1/resident/phone`, `operationId = registerResidentPhone`, `@ApiResponses` 200/400/401/403/429/503; gọi `LoginRateLimiter` đầu hàm (D9).
- [ ] `apps/api/.../core/error/{ApiErrorCode,ApiErrorMessages}.java` -- `ZALO_PHONE_TOKEN_INVALID` (400), câu "Phiên chia sẻ số điện thoại đã hết hạn. Chia sẻ lại để tiếp tục." (trùng `err.phone-expired`). App mobile không gọi route này nên không tăng phiên bản tối thiểu (AD-1 quy tắc 6).

*Hợp đồng [BLOCKED-1.8 vì `openapi.json` của 1.8 chưa vào develop]*
- [ ] `contracts/openapi.json` -- sinh lại bằng `OpenApiContractIT`.
- [ ] `packages/api-client/src/generated/**`, `apps/mobile/lib/api/generated/**` -- `pnpm generate:clients`.

*Mini App [BLOCKED-1.8]*
- [ ] `apps/mini-app/src/zalo/phone.js` (mới) -- `bindGetPhoneNumber(fn)`, `requestPhoneToken()` trả `token` hoặc ném `PHONE_DENIED` (mọi lỗi SDK của `getPhoneNumber`) / `PHONE_TOKEN_EMPTY`; không log.
- [ ] `apps/mini-app/src/zalo/bind-sdk.js` -- thêm `getPhoneNumber` vào import `zmp-sdk` duy nhất.
- [ ] `apps/mini-app/src/registration/phone-format.js` (mới) -- cùng quy tắc D3, dùng `phone-format-cases.json`.
- [ ] `apps/mini-app/src/registration/registration-flow.js` (mới, logic thuần) -- `submitZaloPhone()`: `requestPhoneToken()` → `requestZaloAccessToken()` → `registerResidentPhone`; `submitSelfEntryPhone(phone)`: kiểm sớm bằng `phone-format.js` rồi gọi API; `syncAfterRegistration()`: `getMe()`. Một cờ đang gửi: gọi lần hai khi lần một chưa xong trả lại cùng promise. Ánh xạ kết quả: `denied | expired | unavailable | field-error | rate-limited | network | registered-unsynced | done`. Thử lại sau lỗi luôn lấy token mới; thử lại ở `registered-unsynced` chỉ gọi `getMe()`.
- [ ] `apps/mini-app/src/registration/RegistrationStep.jsx` (mới) -- màn 2a: `reg.2a.title`, `reg.2a.zalo-account`, `reg.2a.body`; `ZALO`: nút Chia sẻ số điện thoại qua Zalo → Thử lại / Chia sẻ lại theo bảng Phân vai nút; `SELF_ENTRY`: ô số (bàn phím số, lỗi dưới ô khi rời ô hoặc khi chạm nút), nút Tiếp tục; nút chính khóa và đổi nhãn `btn.sending` khi đang gửi; `inline-message` `role="alert"`; Quay lại về Trang chủ, không gửi gì.
- [ ] `apps/mini-app/src/registration/SubmitPlaceholder.jsx` (mới) -- một dòng "Màn gửi phản ánh sẽ có ở Epic 2." và nút Về Trang chủ; không thêm gì khác (D7).
- [ ] `apps/mini-app/src/main.jsx` -- nút "Gửi phản ánh" ở tab Trang chủ: `me` chưa tải → phụ đề `home.hero-connecting`, mở màn đích khi bootstrap xong; bootstrap lỗi → `message` + Thử lại; `me.registeredAt == null` → 2a; ngược lại → màn giữ chỗ. Mở 2a thì gọi `getConfig()` lấy `residentPhoneSource` (lỗi → `err.zalo` + Thử lại; giá trị lạ → coi như lỗi cấu hình, không đoán). Xong → cập nhật `sessionState.me` từ `getMe()` → màn giữ chỗ.
- [ ] `apps/mini-app/src/registration/{registration-flow,phone-format}.test.mjs` (mới), `apps/mini-app/package.json` (`test:unit`).
- [ ] `apps/mini-app/README.md` -- mục đăng ký: `residentPhoneSource`, cách thử `SELF_ENTRY` local, hai bản `phone-format-cases.json`.

*Tài liệu (làm cùng lượt implement)*
- [ ] `_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/EXPERIENCE.md` -- OQ8: ghi quyết định D5 (đổi token ở 2a, đăng ký hoàn tất ở 2a; 2b chỉ là đồng ý của Story 2.1); sửa câu "Tôi đồng ý … hoàn tất đăng ký" ở `consent-block` thành "hoàn tất bước đồng ý"; Copy Deck thêm `reg.2a.zalo-account` "Bạn đăng ký WRMS bằng tài khoản Zalo đang dùng, không cần mật khẩu.", nhãn ô "Số điện thoại", gợi ý "Ví dụ: 0912345678", `err.phone-format` "Số điện thoại không đúng dạng. Nhập 10 chữ số bắt đầu bằng 0, hoặc +84 kèm 9 chữ số.", `err.phone-required` "Nhập số điện thoại.", `reg.2a.sync-failed` "Đã lưu số điện thoại nhưng chưa cập nhật được trạng thái. Thử lại." — đều `[ASSUMPTION]` chờ duyệt.
- [ ] `_bmad-output/implementation-artifacts/deferred-work.md` -- thêm O1–O4; ghi mục `maskInfo` đã xử lý cho code thật (danh sách cho phép `error` + `data.number`, không log thân Graph); spike giữ nguyên.

**Test plan:**

| Yêu cầu | Test | Loại |
| --- | --- | --- |
| R1 | `registration-flow.test.mjs`: `registeredAt = null` → đích 2a; `registeredAt` có → màn giữ chỗ. Kiểm tay 2a: có câu Zalo + câu mục đích, chỉ nút Zalo hoặc một ô số | unit Mini App + kiểm tay |
| R2 thành công | `ResidentPhoneZaloIT` (stub Graph): 200, DB ba cột, `phone = 0912345678`; stub nhận đủ `access_token`, `code`, `secret_key`; `/v2.0/me` gọi trước `/v2.0/me/info` | Testcontainers IT |
| R2 gửi số → 400 | `ResidentPhoneZaloIT`: `{phone}`, `{phone, accessToken, phoneToken}` → 400 `fields[phone]`, Graph 0 lần | IT |
| R3 | `registration-flow.test.mjs`: SDK ném lỗi → `denied`, không gọi API; Thử lại gọi SDK lần nữa | unit Mini App |
| R4 | `ResidentPhoneSelfEntryIT` (`cfrms.deployment.resident-phone-source=SELF_ENTRY`): ca hợp lệ, sai dạng, trống, gửi token; Graph 0 lần; `PhoneNumbersTest` + `phone-format.test.mjs` chạy cùng `phone-format-cases.json` | IT + unit hai phía |
| R5 | `ResidentPhoneZaloIT` bảng mã: token sai/hết hạn → 400 `ZALO_PHONE_TOKEN_INVALID`; timeout (`cfrms.http.read-timeout=400ms`), 500, 429, -1403, -203, mã lạ, thân hỏng, thiếu `number`, `number` khác dạng → 503; mỗi ca `registered_at IS NULL`. `ZaloGraphRestClientTest` thêm cùng bảng ở mức client. Mini App: `expired`/`unavailable`, Thử lại lấy token mới | IT + unit |
| R6 | IT: sau POST, `GET /me` → `registeredAt` khác null, `role = RESIDENT`. Mini App: `done` → gọi `getMe` → lần bấm kế tiếp vào màn giữ chỗ | IT + unit |
| R6 — GET /me lỗi sau POST | Mini App: POST 200, `getMe` lỗi → `registered-unsynced`; Thử lại gọi `getMe` lần nữa, **không** gọi `getPhoneNumber`/POST | unit Mini App |
| R7 — 403 | `ResidentPhoneAccessIT`: bốn vai trò cán bộ → 403, DB không đổi, Graph 0 lần; không Bearer → 401 | IT |
| R7 — không lộ số/token | (a) Unit: `toString()` của `ResidentPhoneRequest`, `ResidentPhoneResponse`, `ZaloPhoneResult.Verified` không chứa số/token thử. (b) IT với `OutputCaptureExtension`, bật `logging.level.org.springframework.web=DEBUG` và `logging.level.com.cfrms=DEBUG`, chạy các ca R2–R7: output không chứa số thử (cả dạng `0…`, `84…`, `+84…`), `phoneToken`, `accessToken` thử; thân lỗi 4xx/5xx không chứa chúng. (c) Mini App: spy `console.*` trong các test flow, không có số/token | unit + IT + unit Mini App |
| D6 — token tài khoản khác | `ResidentPhoneZaloIT`: phiên của A, `/v2.0/me` trả `id` của B → 400 `ZALO_PHONE_TOKEN_INVALID`; dòng A và B không đổi; `/v2.0/me/info` 0 lần | IT |
| 401 → đăng nhập lại → gửi lại | Mini App: chuỗi `fetch` giả [POST 401, `/auth/zalo` 200 (token mới), POST 200] → POST gửi đúng hai lần, lần hai mang Bearer mới, cùng body; không có lần ba. Backend phía sau được D6 bảo vệ (dòng trên) | unit Mini App |
| D9 — vượt giới hạn | `ResidentPhoneSelfEntryIT`: đặt `login_rate_limit_per_minute = 2`, request thứ 3 → 429, request bị chặn không đổi DB; `ZALO`: request bị chặn không gọi Graph | IT |
| D10 — đã đăng ký | IT: đăng ký xong, POST lại với số khác (`SELF_ENTRY`) hoặc token mới (`ZALO`) → 200 với đăng ký cũ, DB không đổi, Graph 0 lần; POST sai dạng → 400 | IT |
| D10 — đồng thời | IT: hai luồng POST cùng tài khoản qua `CountDownLatch` (mẫu `ZaloLoginIT`) → cả hai 200, cùng `phone` và `registeredAt` trong response, DB đúng một giá trị, không 500 | IT |
| D11 — bấm liên tục | Mini App: gọi `submitZaloPhone()` hai lần liền → `getPhoneNumber` 1 lần, POST 1 lần; nút khóa khi đang gửi (kiểm tay) | unit + kiểm tay |
| Cấu hình | Unit: không đặt / rỗng / `self_entry` / `SMS` theo bảng hành vi biến môi trường (lỗi bind khi khởi động); IT `/config`: `RESIDENT` thấy `residentPhoneSource`, vai trò khác không có trường | unit + IT |
| Hợp đồng, kiến trúc | `OpenApiContractIT`, `RoutePrefixAuditIT`, `ArchitectureTest`, `pnpm check:clients`, `check:zmp-imports` | sẵn có |

**Acceptance Criteria (hệ thống, ngoài I/O Matrix):**
- Given bản build Mini App, when chạy `check:zmp-imports`, then `getPhoneNumber` chỉ được import trong `src/zalo/bind-sdk.js`.
- Given backend không đặt `CFRMS_RESIDENT_PHONE_SOURCE`, when `RESIDENT` gọi `GET /config`, then `residentPhoneSource = "ZALO"`.
- Given toàn bộ test 1.9 đã chạy, when tìm số và token thử trong output backend và console test Mini App, then không thấy.

## Đối chiếu lại sau khi 1.8 merge (bắt buộc trước task BLOCKED-1.8)

- `git diff 2386cc7 origin/develop -- apps/api apps/mini-app contracts`; đọc lại **toàn bộ** Code Map mục "Do Story 1.8 cung cấp" và bảng đối chiếu Spike 0.2.
- Tên, kiểu, ràng buộc của `phone`, `phone_verified`, `registered_at`; 1.8 có thêm CHECK/unique nào không (nếu có CHECK tương đương O1 thì gỡ O1).
- `UserEntity` có thêm hàm ghi không (nếu có, cân nhắc dùng, vẫn giữ điều kiện `registered_at IS NULL`).
- `ZaloGraphClient`, `ZaloIdentityResult`, bảng mã lỗi; `ZALO_UNAVAILABLE` còn 503; `LoginRateLimiter` còn chữ ký `consumeOrThrow(String)`.
- `MeResponse.registeredAt` còn nullable-bắt buộc.
- Mini App: `bind-sdk.js`, `requestZaloAccessToken`, cơ chế 401 của `authenticatedShellFetch`, `sessionState` trong `main.jsx`/`bootstrap.js`; phần vỏ 0.13 đã thêm Trang chủ/nút hero chưa.
- Rebase nhánh 1.9 lên `develop` mới; chạy lại `OpenApiContractIT`, `pnpm generate:clients` (không gộp tay `openapi.json`).
- Ghi khác biệt vào Implementation Notes và sửa Code Map trước khi code.

## Implementation Notes

## Spec Change Log

- 19/12/2026 — Review lần 1 của người dùng. Sửa: chốt Q1–Q9 (Intent, Phân loại yêu cầu); đổi D10 từ "ghi đè số, giữ `registeredAt`" sang "chỉ đăng ký lần đầu, không ghi đè"; bỏ migration CHECK (chuyển O1); bỏ lớp property riêng, dùng `DeploymentConfigProperties`; thêm ca GET /me lỗi sau POST, chặn bấm liên tục, an toàn khi 401 rồi gửi lại, kiểm `toString`/log DEBUG/console, hành vi biến môi trường, bảng đối chiếu Spike 0.2; sửa tham chiếu AD (bỏ AD-25 quy tắc 4 — quy tắc này nói về giao dịch có khóa Nhóm; việc gọi Graph ngoài giao dịch là theo mẫu của 1.8). Tránh: 1.9 lấn sang đổi số của Story 1.10. KEEP: I/O Matrix theo nguồn số, bảng mã lỗi Graph, ánh xạ test theo AC.

## Review Triage Log

## Design Notes

**Kiểm dạng ở use case, không ở Bean Validation:** cùng trường `phone` hợp lệ ở `SELF_ENTRY` nhưng bị cấm ở `ZALO`, nên use case dựng `List<ApiErrorField>` và ném `BusinessException(VALIDATION_FAILED, …, fields)` như `ChangePasswordUseCase`.

**Ghi một lần, không ghi đè:**

```sql
UPDATE "user"
   SET phone = :phone, phone_verified = :verified, registered_at = :now
 WHERE id = :id AND role = 'RESIDENT' AND registered_at IS NULL
RETURNING phone, phone_verified, registered_at;
-- 0 dòng: SELECT phone, phone_verified, registered_at FROM "user" WHERE id = :id
--   registered_at có → trả như kết quả thường (request đồng thời hoặc đã đăng ký)
--   registered_at rỗng → lỗi nội bộ (không xảy ra khi phiên còn hiệu lực)
```

Với hai request đồng thời, PostgreSQL khóa dòng ở `UPDATE` thứ nhất; `UPDATE` thứ hai chờ, rồi đánh giá lại điều kiện `registered_at IS NULL` trên dòng mới và không ghi. Không cần `SELECT … FOR UPDATE` riêng.

**Story 1.10 sau này:** đổi số sẽ là một nhánh khác của route này hoặc một lệnh riêng; khi đó Story 1.10 sửa D10, không phải 1.9.

**Rủi ro còn lại:**
- Quyền `getPhoneNumber` cho Người dân thật chưa được Zalo duyệt (M14): `ZALO` chỉ chạy với tài khoản có vai trò trên Mini App; `pilot` cần `SELF_ENTRY` tới khi được duyệt.
- Các mã lỗi Graph đánh dấu "Chưa kiểm" ở bảng đối chiếu Spike 0.2 có thể khác thực tế; ca không biết rơi vào `ZALO_UNAVAILABLE` (Thử lại), không làm hỏng dữ liệu.
- Bấm Gửi phản ánh khi mất mạng mà `me` chưa tải: 1.9 chỉ báo lỗi + Thử lại (O3).

## Verification

**Commands:**
- `cd apps/api; .\mvnw.cmd -B verify` -- expected: mọi test qua, gồm `ResidentPhone*IT`, `PhoneNumbersTest`, `ZaloGraphRestClientTest`, `OpenApiContractIT`, `RoutePrefixAuditIT`, `ArchitectureTest`; `contracts/openapi.json` không đổi ở lần chạy thứ hai.
- `pnpm check:clients` -- expected: client TS và Dart khớp `contracts/openapi.json`.
- `pnpm check:mini-app` -- expected: lint, typecheck, `check:zmp-imports`, unit (gồm `registration-flow`, `phone-format`), `build:check`, size đều qua.
- Local `SELF_ENTRY`: đặt `CFRMS_RESIDENT_PHONE_SOURCE=SELF_ENTRY` trong `deploy/.env`, `docker compose --env-file deploy/.env -f deploy/compose.local.yaml up -d --build`; lấy phiên `RESIDENT` qua `/auth/dev-session`; `curl.exe -X POST http://localhost:8080/api/v1/resident/phone -H "Authorization: Bearer <t>" -H "X-Client: mini_app" -H "Content-Type: application/json" -d "{\"phone\":\"0912 345 678\"}"` -- expected: 200 `phone=0912345678`, `phoneVerified=false`; gửi lại với `0987654321` -- expected: 200 vẫn `0912345678`; `GET /api/v1/me` có `registeredAt`; `docker compose … logs api` không có `0912345678`, `912345678`, `0987654321`.
- Local `ZALO` (mặc định), tài khoản mới: `-d "{\"phone\":\"0912345678\"}"` -- expected: 400 `fields[phone]`; `-d "{\"accessToken\":\"x\",\"phoneToken\":\"y\"}"` -- expected: 400 `ZALO_PHONE_TOKEN_INVALID` hoặc 503 `ZALO_UNAVAILABLE`; `GET /me` vẫn `registeredAt = null`.
- Đặt `CFRMS_RESIDENT_PHONE_SOURCE=SMS` rồi khởi động -- expected: api không lên, log nêu khóa `cfrms.deployment.resident-phone-source`.

**Manual checks (thiết bị Zalo thật; người vận hành tự deploy bản Development, agent không deploy):**
- Tài khoản Developer/Tester, `ZALO`, tài khoản WRMS mới: Trang chủ → Gửi phản ánh → 2a có câu xác nhận tài khoản Zalo và câu mục đích, chỉ nút Chia sẻ số điện thoại qua Zalo.
- Chạm nút → Từ chối → ở lại 2a, `err.phone-denied`, Thử lại; `GET /me` vẫn `registeredAt = null`.
- Thử lại → Cho phép → màn giữ chỗ; DB `phone_verified = true`, `registered_at` có, số khớp số Zalo dạng `0…`; log backend không có số. Ghi lại dạng `number` thật (có `84` hay không) vào Implementation Notes — chỉ ghi 3 số cuối.
- Chạm nút chính nhiều lần liên tục → chỉ một hộp quyền, một request.
- Đóng, mở lại Mini App → Gửi phản ánh → vào thẳng màn giữ chỗ.
- Token hết hạn: chờ > 2 phút giữa lúc có token và lúc gửi (bản debug trên máy thử) → `err.phone-expired` + Chia sẻ lại; ghi mã lỗi Graph quan sát được (O4).
- Mất mạng khi chạm Chia sẻ → lỗi + Thử lại, không treo.
- Backend `SELF_ENTRY`: 2a là ô số + Tiếp tục; `912345678` → lỗi dưới ô; `0912 345 678` → màn giữ chỗ; DB `phone_verified = false`.
- iOS và Android nếu có (S5 mới kiểm iOS).
