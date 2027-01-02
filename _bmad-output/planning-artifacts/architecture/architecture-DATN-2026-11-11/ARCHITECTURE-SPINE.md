---
name: 'WRMS'
type: architecture-spine
purpose: build-substrate
altitude: feature
paradigm: 'Monolith mô-đun với lõi vòng đời dùng chung (aggregate là Nhóm phản ánh) và outbox giao dịch; AI Module là dịch vụ suy luận không trạng thái'
scope: 'Toàn hệ thống WRMS v1: Zalo Mini App, app mobile cho cán bộ, web, backend, AI Module, triển khai demo'
status: final
created: '2026-11-11'
updated: '2026-12-29'
binds:
  - 'PRD FR-1 đến FR-64 (trừ FR-46 đến FR-49, FR-54 đã bỏ)'
  - 'PRD NFR-1 đến NFR-11'
  - 'chot-2026-10-29.md mục 4, mục 6 (A1 đến A7), mục 7 (quyết định 17 đến 24), mục 8 (quyết định 25 đến 30), mục 9 (quyết định 31 đến 33), mục 10 (quyết định 35, 37 đến 40), mục 14 (quyết định 56 đến 60), mục 16 (quyết định 63), mục 17 (quyết định 64 đến 66)'
sources:
  - '../../prds/prd-DATN-2026-10-23/prd.md'
  - '../../prds/prd-DATN-2026-10-23/addendum.md'
  - '../../chot-2026-10-29.md'
  - '../../de-xuat-phan-luong-2026-10-29.md'
companions: []
---

# Architecture Spine — WRMS

Tài liệu này chốt những điều mà 12 nhóm nghiệp vụ (12 epic) phải làm giống nhau. Thuật ngữ theo PRD §4. Phần **Invariants & Rules** và **Consistency Conventions** là ràng buộc. Phần **Stack** và **Structural Seed** là điểm xuất phát; khi đã có code thì code là nguồn đúng. `[ADOPTED]` là điều đã chốt ở PRD hoặc file chốt. `[ASSUMPTION]` là điều tài liệu này tự suy ra, chờ nhóm xác nhận. Lý do của từng quyết định nằm trong `.memlog.md` cùng thư mục.

**Sửa ngày 13/11/2026** theo `chot-2026-10-29.md` mục 8 (sáu điểm theo đơn đăng ký): app mobile viết bằng Flutter (AD-1, A1, Stack); bản đồ dùng Google Maps Platform (AD-21, AD-22); model là CLIP và YOLOv8n (AD-23); vị trí có nhánh EXIF (AD-14 quy tắc 9); Người dân đăng ký tài khoản (AD-6); so ảnh khi gom cho mọi Lĩnh vực (AD-11). Đã qua lượt kiểm độc lập ngày 22/11/2026 (xem ghi chú 22/11).

**Sửa ngày 13/11/2026 (phân quyền)** theo `chot-2026-10-29.md` mục 9: Admin duyệt Hàng chờ, tiếp nhận và chuyển Nhóm, xem toàn phường, kiêm quản trị (AD-4 viết lại); Cán bộ phường chỉ thấy và xử lý Nhóm mình phụ trách (AD-2 quy tắc 8, 9); mở lại dữ liệu ẩn chuyển sang Admin (AD-15); thành viên nhóm không giữ tài khoản Admin ở `pilot` (AD-26). Đã qua lượt kiểm độc lập ngày 22/11/2026 (xem ghi chú 22/11).

**Sửa ngày 16/11/2026** để khớp PRD sau review: AD-2 (Lãnh đạo đọc Hàng chờ và danh sách Nhóm nguy hại qua `/officer`; `/admin` không có danh sách thông báo), AD-4 (`confirmHazard` và `raiseHazard` gắn tay trên Nhóm `SUBMITTED` đòi `ownerOfficer`), AD-10 (quy tắc 7: Admin không có thông báo), AD-15 (quy tắc 2: phạm vi của Phản ánh bị từ chối) và điểm mở M7. Đã qua lượt kiểm độc lập ngày 22/11/2026 (xem ghi chú 22/11).

**Sửa ngày 22/11/2026** sau lượt kiểm độc lập cùng ngày (`reviews/validation-report-2026-11-22.md`), là vòng kiểm đầu tiên cho ba lô sửa 13/11 và 16/11. Đã sửa: AD-2 quy tắc 8 (Cán bộ phường đọc danh sách Nhóm nguy hại của mình, sửa quyết định 35 ở chot mục 10); AD-4 quy tắc 2, 3, 5 và bảng "Lệnh theo vai trò"; AD-7 quy tắc 4 và 9 (các bước nội bộ, trong đó có `receiveStep`); AD-11 quy tắc 7; AD-25 quy tắc 3 (`assertGroupState` kiểm người thao tác); kết quả spike Zalo ngày 22/11 ở AD-6, AD-14, AD-22, AD-24 và mục "Rủi ro và điểm cần kiểm"; điểm mở M13 đến M16; dòng Route ở Conventions, câu về khung ở Structural Seed, `binds` ở frontmatter, Binds của AD-4 và AD-25, bảng Capability. Phần sửa này đã qua một lượt kiểm lại độc lập (`reviews/review-2026-11-22-recheck-update.md`) và đã sửa theo lượt đó. `status` lùi về `draft`, rồi trở lại `final` cùng ngày sau khi M13, M14, M15 được chốt theo `sprint-change-proposal-2026-11-22.md`; các chỗ sửa kèm theo: AD-4 (ô `decideFlaggedImage`), AD-6 quy tắc 4, AD-7 quy tắc 9, AD-10 quy tắc 6 và 7, AD-16 quy tắc 4, Deferred. M16 còn ba giả định chờ nhóm xác nhận. Các phát hiện mức trung bình và thấp của lượt kiểm đầu chưa được xử lý, trừ mục về AD-11 quy tắc 7.

**Sửa ngày 27/11/2026** theo quyết định của người dùng: M3 (máy chủ `demo` là VPS tại Việt Nam), M4 (người trả phí Google Maps), M5 (công bố cả repo theo AGPL-3.0), M6 (chủ tài khoản của `demo`). Chỗ sửa: AD-23 quy tắc 2, AD-26 quy tắc 6 (mới), dòng `demo` ở Structural Seed, dòng `pilot` và dòng giấy phép ở Deferred, các dòng M3 đến M6, R10, R11. Phần sửa đã qua một lượt kiểm độc lập (`reviews/review-2026-11-27-update.md`) và đã sửa theo các phát hiện về AGPL mục 13, nhánh công bố, tài khoản riêng của `pilot` và quyền thanh toán. Tên hệ thống trong các báo cáo đồ án là CFRMS; tài liệu này, repo và tên gói vẫn dùng WRMS.

**Sửa ngày 24/12/2026** theo `../../sprint-change-proposal-2026-12-24.md` (chot mục 14, quyết định 56 đến 60): bỏ Nhóm xử lý, thêm Người đi cùng (AD-2, AD-7, AD-10); thêm Mốc đã báo Công ty môi trường (AD-16, AD-20, AD-25). Chỗ sửa kèm theo: câu dưới bảng của AD-4; Binds của AD-16, AD-20, AD-25; `binds` ở frontmatter; bảng thuật ngữ; dòng `url_launcher` ở Stack; sơ đồ thực thể; bảng "Ai ghi bảng nào"; bảng lệnh của `core/lifecycle`; bảng Capability. Phần sửa này qua lint và một lượt tự kiểm, chưa qua lượt kiểm độc lập. Bản trước khi sửa: commit `806db77`.

**Sửa ngày 29/12/2026** theo `../../sprint-change-proposal-2026-12-29.md` (chot mục 16, quyết định 63): không lấy được Google Maps API, nên bản đồ dùng MapLibre với dữ liệu tự host, và VietMap đổi tọa độ thành địa chỉ. Chỗ sửa: AD-21 viết lại; AD-16 quy tắc 4; AD-22 quy tắc 1 đến 3; AD-26 quy tắc 6; Stack; sơ đồ triển khai; M4, M6; S6; R2, R11. Phần sửa này qua một lượt tự kiểm, chưa qua lượt kiểm độc lập.

**Sửa ngày 29/12/2026 (vị trí nhập tay)** theo chot mục 17 (quyết định 64 đến 66, nhóm chốt ngày 24/12/2026 trên Jira): Người dân nhập được vị trí bằng chữ khi không có GPS và EXIF; backend đổi chữ đó ra tọa độ qua VietMap. Chỗ sửa: AD-9 quy tắc 4; AD-14 quy tắc 2 và 9; AD-15 quy tắc 2 và 5; AD-19 quy tắc 4 và 7; AD-21 quy tắc 4 đến 7; AD-22 quy tắc 3 và 4; AD-25 quy tắc 1; Stack; sơ đồ triển khai; M4; R11.

## Design Paradigm

**Monolith mô-đun** cho backend, cộng **một dịch vụ suy luận AI không trạng thái**. Trong backend có ba ý chính:

- **Lõi vòng đời dùng chung.** Nhóm phản ánh là aggregate. Mọi thay đổi trên Phản ánh, Nhóm, Nhiệm vụ và Cờ nguy hại đi qua một module.
- **API chia theo đối tượng dùng.** Mỗi vai trò có một tiền tố route và một bộ schema đầu ra riêng.
- **Outbox giao dịch.** Lịch sử và thông báo được ghi trong cùng giao dịch với thay đổi; việc gửi ra ngoài do tác vụ quét làm sau.

| Tầng | Thư mục | Chứa |
| --- | --- | --- |
| Hợp đồng | `contracts/`, `packages/api-client`, `apps/mobile/lib/api/generated` | `openapi.json` do backend sinh ra; fixture của hợp đồng AI; kiểu TypeScript và hàm gọi API sinh từ `openapi.json` cho web và Mini App; client Dart của app mobile sinh từ cùng file |
| Lõi | gói `core` trong `apps/api` | `db` (bộ lọc giao dịch chỉ-đọc, cấu hình kết nối và JSON), `lifecycle`, `routing`, `history`, `notification`, `auth`, `scope`, `settings`, `storage`, `idempotency`, `calendar`, `error` |
| Tính năng | gói `modules` trong `apps/api` | Controller, DTO và use case của từng nhóm nghiệp vụ, cùng các bảng riêng của nó |
| Tác vụ nền | gói `jobs` trong `apps/api` | System Timer, gửi AI, đẩy thông báo, dọn, xóa |
| Tích hợp | gói `integrations` trong `apps/api` | `zalo`, `ai`, `push`, `map` |
| Suy luận | `services/ai` | API, pipeline, đánh giá offline |
| Client | `apps/web`, `apps/mini-app`, `apps/mobile` | Giao diện; không có quy tắc nghiệp vụ |

Chiều phụ thuộc dưới đây là quy tắc. Mũi tên nghĩa là "được phép import hoặc gọi". Không có mũi tên thì không được.

```mermaid
flowchart LR
  WEB[apps/web] --> AC[packages/api-client]
  MINI[apps/mini-app] --> AC
  MOB[apps/mobile] -.->|sinh client Dart từ| OAS
  AC -.->|sinh từ| OAS[contracts/openapi.json]
  MOD[api: modules] --> CORE[api: core]
  MOD --> INT[api: integrations]
  INT --> CORE
  JOBS[api: jobs] --> MOD
  JOBS --> CORE
  JOBS --> INT
  INT -->|HTTP nội bộ| AI[services/ai]
  AI -->|tải ảnh qua URL có chữ ký| FILES[api: /files]
```

Bốn điều suy ra từ sơ đồ. Module tính năng không import module tính năng khác; thứ gì hai module cùng cần thì nằm trong `core`. `core` không import `modules` hay `integrations`. `services/ai` không biết tới DB. Web và Mini App không import gì từ backend ngoài `api-client`; app mobile viết bằng Dart nên không dùng gói này mà sinh client riêng từ cùng `openapi.json`. Nét đứt là quan hệ sinh mã, không phải import: một test của backend ghi ra `contracts/openapi.json`, và `api-client` sinh từ file đó (AD-1). Test của backend và của `services/ai` được đọc `contracts/ai-fixtures`. Một test kiến trúc trong `apps/api` kiểm chiều phụ thuộc giữa các gói theo sơ đồ này.

## Invariants & Rules

### AD-1 — Backend giữ mọi quy tắc; một hợp đồng sinh từ backend `[ADOPTED: ba client, một backend]`

- **Binds:** mọi client; chot quyết định 8, 16 và mục 6; NFR-4, NFR-7; FR-1, FR-6, FR-7, FR-8
- **Prevents:** ba client tự cài quy tắc nghiệp vụ hoặc tự khai kiểu dữ liệu, rồi lệch nhau và lệch backend; hợp đồng với AI Module lệch mà không test nào báo.
- **Rule:**
  1. Quy tắc nghiệp vụ, chuyển trạng thái và kiểm quyền chỉ có ở `apps/api`. Client chỉ kiểm nhập liệu để báo lỗi sớm; backend luôn kiểm lại.
  2. Lệnh gửi phản ánh bị backend từ chối khi thiếu một trong các điều sau: đã đồng ý phiên bản nội dung hiện hành (FR-8); tài khoản đã đăng ký, tức đã có số điện thoại (FR-1); có Loại phản ánh đang hiển thị; có từ một ảnh tới số ảnh tối đa (FR-6); vị trí trong ranh giới (FR-7).
  3. DTO, enum và mã lỗi của API khai một lần, trong `apps/api`. Một test của backend sinh `contracts/openapi.json` từ code; file này được commit, và CI báo lỗi nếu nó khác bản vừa sinh. Sau khi rebase thì sinh lại, không gộp tay. springdoc được cấu hình một lần trong `core`: mỗi enum là một schema riêng; trường không đánh dấu nullable là bắt buộc; giá trị vắng luôn được ghi là `null`; khóa được sắp xếp; `ApiError` được khai một lần làm response lỗi của mọi operation.
  4. `packages/api-client` là kiểu TypeScript và hàm gọi API sinh từ `contracts/openapi.json`. Web và Mini App dùng gói này, không tự khai kiểu request, response hay enum, và không sửa tay mã sinh ra. Hàm sinh ra gọi qua một adapter HTTP mà phần vỏ của từng client đăng ký lúc khởi động. Enum được sinh thành kiểu hợp chuỗi. App mobile viết bằng Flutter (A1) nên không dùng gói này: client Dart của nó sinh từ cùng `contracts/openapi.json` vào `apps/mobile/lib/api/generated`, cũng không sửa tay, và CI báo lỗi khi mã sinh lệch file hợp đồng. `[ASSUMPTION: sinh client Dart bằng OpenAPI Generator, generator dart-dio]`
  5. Hợp đồng giữa backend và AI Module gồm lớp Java trong `integrations/ai` và model pydantic trong `services/ai`, tên trường dạng camelCase. Cả hai ở chế độ chặt: trường lạ hoặc trường bắt buộc bị thiếu là lỗi; trường nullable vẫn phải có mặt và dùng `null` khi không có giá trị. Hai bên cùng chạy test trên một bộ fixture JSON trong `contracts/ai-fixtures`. Nhãn và loại rác là chuỗi; giá trị mà backend chưa biết được lưu nguyên và bỏ qua khi suy hệ quả.
  6. Client coi giá trị enum lạ trong response là `UNKNOWN` và không dừng. Backend trả 426 với mã `APP_VERSION_TOO_OLD` cho app dưới phiên bản tối thiểu trong setting. Pull request nào thêm giá trị enum mà app mobile nhận được thì tăng phiên bản tối thiểu.

### AD-2 — API chia theo đối tượng dùng

- **Binds:** NFR-4; FR-18, FR-22, FR-30, FR-31, FR-32, FR-36, FR-37, FR-42, FR-44, FR-55, FR-61, FR-62
- **Prevents:** một endpoint trả nhiều hình dạng theo vai trò; trường lọt sang vai trò không được xem (thông tin Nhiệm vụ tới Người dân, ảnh của Người gửi khác trong cùng Nhóm, Nhiệm vụ của đơn vị khác tới Cán bộ phòng ban).
- **Rule:**
  1. Mọi route nằm dưới `/api/v1`. Route nghiệp vụ nằm dưới đúng một tiền tố: `/resident` (Người dân), `/assignee` (Cán bộ phòng ban), `/officer` (Cán bộ phường và Lãnh đạo), `/admin` (Admin: quản trị, duyệt Hàng chờ và xem toàn phường).
  2. Các tiền tố dùng chung là `/auth`, `/me`, `/config`, `/uploads`, `/files`, `/health`. Trừ `/files` trả chính file ảnh, chúng không trả dữ liệu phản ánh và không trả URL ảnh. Danh sách thông báo vì thế nằm dưới từng tiền tố đối tượng, trừ `/admin`: Admin không có danh sách thông báo (AD-10 quy tắc 7).
  3. Một guard toàn cục ánh xạ tiền tố sang vai trò và mặc định từ chối. Ba chỗ nằm ngoài guard vai trò: các route đăng nhập dưới `/auth`, `/files` (chỉ kiểm chữ ký, AD-14) và `/health`. Route không thuộc tiền tố nào bị từ chối; một test liệt kê mọi route và xác nhận từng route thuộc đúng một tiền tố.
  4. Mỗi tiền tố có bộ DTO đầu ra riêng. Controller chỉ trả DTO của tiền tố mình và không bao giờ trả entity. Không có DTO "đầy đủ" dùng chung giữa các tiền tố. Một test kiến trúc kiểm điều này.
  5. Mỗi tiền tố có một phạm vi dòng do `core/scope` cấp, dưới dạng điều kiện SQL có tham số. Truy vấn đọc nào của tiền tố cũng ghép điều kiện này; không có hàm đọc nào chạy không phạm vi. Dòng ngoài phạm vi trả 404. Mỗi tiền tố có một test gọi từng GET với một id ngoài phạm vi và với một Phản ánh đang ẩn.
  6. Phạm vi của resident: Phản ánh của chính mình; cộng ảnh kết quả của Nhóm khi Nhóm đã `COMPLETED` (ảnh Minh chứng đã duyệt của Đơn vị chủ trì, ảnh Kết thúc xử lý nguy hại). Không bao giờ gồm nội dung Phản ánh của người khác.
  7. Phạm vi của assignee: Nhiệm vụ mình là Người nhận, kèm tên và vai trò (chủ trì hay phối hợp) của các Đơn vị khác trong cùng Nhóm, không kèm nội dung Nhiệm vụ của họ (FR-42). Được ghi là Người đi cùng (FR-24) không đưa Nhiệm vụ đó vào phạm vi. Với Nhiệm vụ đó, họ chỉ nhận thông báo `TASK_ON_HOLD_COMPANION` (AD-10). Nội dung của Nhóm (ảnh, mô tả, vị trí) chỉ có khi Nhiệm vụ đó còn mở; khi đã đóng chỉ còn dòng tóm tắt và Minh chứng của chính mình. `[ASSUMPTION]`
  8. Phạm vi của officer theo vai trò: `WARD_OFFICER` chỉ thấy Nhóm mà mình là Cán bộ phụ trách (`ownerOfficer`), cùng Nhiệm vụ, điểm trên bản đồ và số liệu của các Nhóm đó (FR-18, FR-22, FR-36, FR-37); `WARD_LEADER` thấy mọi Nhóm và mọi Nhiệm vụ (FR-61). Hàng chờ và danh sách Nhóm nguy hại (FR-13) nằm dưới `/admin` (AD-4 quy tắc 1), mà `/admin` đóng với `WARD_LEADER`; vì vậy hai màn hình này có bản đọc riêng dưới `/officer`: `GET /officer/queue` và `GET /officer/hazard-groups`. Guard toàn cục chỉ cho `WARD_LEADER` gọi `GET /officer/queue`; `WARD_OFFICER` nhận 403, vì Cán bộ phường không thấy Hàng chờ (FR-18). `GET /officer/hazard-groups` mở cho cả hai vai trò và ghép phạm vi dòng của người gọi như mọi truy vấn đọc khác (quy tắc 5): `WARD_LEADER` thấy mọi Nhóm nguy hại, `WARD_OFFICER` chỉ thấy Nhóm nguy hại mình phụ trách (FR-13). Mỗi điều có một test: `WARD_OFFICER` gọi `/officer/queue` nhận 403; `WARD_OFFICER` gọi `/officer/hazard-groups` không thấy Nhóm của người khác. Hai route trả DTO của tiền tố `/officer` (quy tắc 4), và truy vấn đọc lấy từ `modules/intake`, cùng module đang phục vụ Hàng chờ của `/admin`. Test liệt kê route ở quy tắc 3 bao cả hai route. `[ASSUMPTION: Lãnh đạo đọc Hàng chờ và danh sách Nhóm nguy hại qua route chỉ-đọc riêng dưới /officer]`
  9. Phạm vi của admin: mọi Nhóm, mọi Nhiệm vụ, bản đồ và số liệu toàn phường, cộng danh mục, tài khoản và cấu hình (AD-4).

### AD-3 — Lãnh đạo chỉ đọc bằng cấu trúc

- **Binds:** FR-61, NFR-4, FR-38, FR-41
- **Prevents:** sót kiểm quyền ghi ở một endpoint; thao tác xem của Lãnh đạo làm phát sinh mốc, số đo hoặc lịch sử.
- **Rule:**
  1. Guard toàn cục chỉ cho vai trò `WARD_LEADER` gọi GET và HEAD dưới `/officer`. Ngoài ra vai trò này chỉ dùng `/auth`, `/me`, `/config`.
  2. Mọi request GET và HEAD, trừ `/files` và `/health`, chạy trong giao dịch chỉ-đọc ở mức DB, do một bộ lọc của `core/db` mở (AD-27), nên lệnh ghi trong GET bị PostgreSQL từ chối; một test xác nhận điều này. GET không đổi dữ liệu nghiệp vụ, không ghi lịch sử, không ghi số đo. Việc ghi thời điểm hoạt động gần nhất của phiên do bộ lọc phiên làm trước đó, trong giao dịch riêng.
  3. Việc xem nào cần ghi lại là một lệnh POST riêng, áp cho mọi vai trò trừ `WARD_LEADER`: ghi Mốc đã đọc (AD-20); ghi một lượt xem được đo vào `view_log`, gồm mở và đóng chi tiết Phản ánh của Admin khi duyệt Hàng chờ và lần đầu Người gửi mở phản ánh sau khi có kết quả (FR-38), mỗi lượt mang id do client sinh nên gửi lại không ghi trùng; mở lại dữ liệu đang ẩn, có ghi lịch sử (FR-41, AD-15); xuất CSV, có ghi lịch sử (FR-38).
  4. Hệ quả: Lãnh đạo không mở lại được dữ liệu ẩn, không xuất CSV, không sinh số đo. Web không hiện dải Cảnh báo đỏ và danh sách thông báo cho Lãnh đạo.

### AD-4 — Admin duyệt và quản trị; quyền ghi nghiệp vụ của Admin dừng ở lúc chuyển `[ADOPTED: theo đơn đăng ký, chốt 13/11/2026]`

- **Binds:** NFR-4; PRD §8.1; FR-3, FR-4, FR-5, FR-13 đến FR-19, FR-22 đến FR-30, FR-36, FR-37, FR-38, FR-41, FR-43, FR-51, FR-52, FR-55 đến FR-59
- **Prevents:** Admin và Cán bộ phường cùng sửa một Nhóm; Admin lấn sang giao việc và nghiệm thu; Cán bộ phường thao tác trên Nhóm không phải của mình; tài khoản Admin, nay đọc được dữ liệu cá nhân toàn phường và cấp được tài khoản, bị dùng mà không ai biết.
- **Rule:**
  1. Vai trò `ADMIN` chỉ dùng `/admin`, `/auth`, `/me`, `/config`. Dưới `/admin` có ba nhóm route: quản trị (tài khoản, danh mục, Đơn vị, bộ quy tắc, setting), duyệt (Hàng chờ và các lệnh ở quy tắc 2), và xem toàn phường (Nhóm, Nhiệm vụ, bản đồ, số liệu). `/admin` đóng với `WARD_LEADER`; Lãnh đạo đọc Hàng chờ và danh sách Nhóm nguy hại qua `GET /officer/queue` và `GET /officer/hazard-groups` (AD-2 quy tắc 8).
  2. Lệnh lifecycle mà `ADMIN` và `WARD_OFFICER` gọi được là đúng các ô của bảng "Lệnh theo vai trò" ngay dưới các quy tắc này. Ô ghi "không", và mọi lệnh không có trong bảng, bị lifecycle từ chối với hai vai trò đó. Khi `ADMIN` gọi `confirmHazard`, hoặc `raiseHazard` gắn tay (xác nhận ngay trong cùng lệnh, FR-51), trên Nhóm `SUBMITTED` thì `ownerOfficer` là bắt buộc: lệnh chạy bước `receiveStep` (AD-7 quy tắc 9) rồi mới xác nhận Cờ (FR-52). Thiếu `ownerOfficer` thì lệnh trả 400. Đầu vào có `ownerOfficer` khi Nhóm không ở `SUBMITTED` trả 409 với mã `INVALID_STATE`. Mỗi điều có một test từ chối.
  3. `WARD_OFFICER` chỉ gọi được lệnh trên Nhóm mà mình là `ownerOfficer`. Lifecycle kiểm vai trò theo bảng và kiểm `ownerOfficer` sau khi khóa Nhóm (AD-7 quy tắc 3). Vai trò không có ô nào cho lệnh đó trả 403. Đúng vai trò nhưng Nhóm ngoài phạm vi của người gọi trả 404, cùng mã với đường đọc (AD-2 quy tắc 5). Đúng vai trò, trong phạm vi, nhưng Nhóm không ở trạng thái ghi trong ô trả 409 với mã `INVALID_STATE` (AD-7 quy tắc 5). Mỗi ô "không" của bảng có một test từ chối, và có một test `WARD_OFFICER` gọi lệnh trên Nhóm của người khác.
  4. Mọi lần tạo, mở khóa, đổi vai trò, đặt lại mật khẩu của tài khoản `ADMIN`, `WARD_OFFICER`, `WARD_LEADER` ghi một sự kiện phạm vi `ACCOUNT`; mọi `ADMIN`, `WARD_OFFICER` và `WARD_LEADER` đọc được danh sách sự kiện đó; mật khẩu do Admin đặt phải được đổi ở lần đăng nhập đầu. Việc này không ngăn được Admin tự tạo một tài khoản `WARD_OFFICER` rồi dùng nó để giao việc và nghiệm thu (FR-3 cho phép tạo); nó chỉ làm việc đó lộ ra (M12).
  5. Năm lệnh mà cả hai vai trò gọi được (`changeCategory`, `raiseHazard` gắn tay, `confirmHazard`, `removeHazard`, `closeOutOfJurisdiction`) mỗi lệnh có hai route, một dưới `/admin` và một dưới `/officer`, cùng gọi một lệnh lifecycle và mỗi route trả DTO của tiền tố mình (AD-2 quy tắc 4). Hai route của một lệnh nằm trong cùng một module: `changeCategory` ở `modules/intake`, bốn lệnh còn lại ở `modules/hazard`. `[ASSUMPTION: module đặt route của lệnh dùng chung; M16]`

**Lệnh theo vai trò** (phần của quy tắc 2 và 3; cột trạng thái là trạng thái Nhóm, điều kiện còn lại theo FR ở cột cuối)

| Lệnh | `ADMIN`, khi Nhóm ở | `WARD_OFFICER` là `ownerOfficer`, khi Nhóm ở | Nguồn |
| --- | --- | --- | --- |
| `decideMergeProposal`, `mergeGroups`, `splitReports` | Trạng thái mà FR-14 cho phép, kể cả Nhóm đã chuyển | không | FR-14 |
| `receiveGroup` (bắt buộc kèm `ownerOfficer`) | `SUBMITTED` | không | FR-16 |
| `rejectReport` | `SUBMITTED` | không | FR-17 |
| `transferOwner` | `RECEIVED`, `IN_PROGRESS` | không | FR-18; kiểm `ownerOfficer` mới như `receiveStep` (AD-7 quy tắc 9) |
| `decideFlaggedImage` | `SUBMITTED`, `RECEIVED`, `IN_PROGRESS` | không | FR-15, PRD §4.1 (ngoại lệ thứ ba; chốt 22/11/2026) |
| `setRepresentative` | `SUBMITTED` | không `[ASSUMPTION: PRD chỉ nêu Admin đổi Phản ánh đại diện; M16]` | FR-13 |
| `revealHidden` | Mọi trạng thái; chỉ dữ liệu đang ẩn và chưa xóa | không | FR-41, AD-15 |
| `changeCategory` | `SUBMITTED` | `RECEIVED`, `IN_PROGRESS` | FR-13, FR-58, PRD §4.1 |
| `raiseHazard` gắn tay, `confirmHazard` | `SUBMITTED` | `RECEIVED`, `IN_PROGRESS` | FR-51, FR-52 |
| `removeHazard` | `SUBMITTED`, Cờ `PENDING` | `RECEIVED`, `IN_PROGRESS`; Cờ `PENDING` hoặc `CONFIRMED` | FR-52 |
| `closeOutOfJurisdiction` | `SUBMITTED` | `RECEIVED`, `IN_PROGRESS` | FR-56 |
| `setFinalPriority` | không | `RECEIVED`, `IN_PROGRESS` | FR-19 |
| `closeHazard` | không | `IN_PROGRESS`; Cờ `CONFIRMED` | FR-55, PRD §4.1 |
| Lệnh Nhiệm vụ, trừ lệnh của Cán bộ phòng ban và của tác vụ nền nêu dưới bảng | không | Theo cột "Ai" ở PRD §4.1 | FR-22 đến FR-30, FR-43, FR-59 |

Lệnh của tác nhân khác, không vai trò nào ở bảng trên gọi được: `submitReport` của `RESIDENT`; `markTaskRead`, `acceptTask`, `declineTask`, `submitEvidence` và `raiseHazard` báo từ hiện trường của `TASK_ASSIGNEE`, theo cột "Ai" ở PRD §4.1; `applyAnalysis`, `purgeReport`, `markReminderSent` chỉ do tác vụ nền gọi. `assertGroupState` và `assertTaskState` theo AD-25 quy tắc 3.

### AD-5 — Phiên phía server; một cơ chế cho ba client

- **Binds:** FR-1, FR-2, FR-3, NFR-5; chot mục 4; A6
- **Prevents:** ba cơ chế đăng nhập; phiên cũ còn sống sau khi Admin khóa tài khoản; đăng nhập sai nền tảng vẫn chạy.
- **Rule:**
  1. Phiên là một dòng trong bảng `session`. Token là chuỗi ngẫu nhiên; DB chỉ lưu giá trị băm. Mỗi request nạp phiên và tài khoản; tài khoản bị khóa hoặc phiên bị xóa thì trả 401 ngay. Không dùng `HttpSession` của servlet và không dùng JWT tự chứa.
  2. Mini App và mobile gửi `Authorization: Bearer`. Web dùng cookie `HttpOnly`, `Secure`, `SameSite=Strict`, cùng origin với API; request không phải GET từ web phải mang header `X-Client`. Hai điều kiện này thay cho bộ lọc CSRF mặc định của Spring Security, vốn được tắt.
  3. Mỗi phiên gắn với một loại client theo ánh xạ cố định, suy từ vai trò của tài khoản: `RESIDENT` với `mini_app`; `TASK_ASSIGNEE` với `mobile`; `WARD_OFFICER`, `WARD_LEADER`, `ADMIN` với `web`. Đăng nhập sai client trả mã `WRONG_PLATFORM` kèm tên nền tảng đúng. Header `X-Client` chỉ dùng để chống CSRF và để chọn thông báo lỗi; quyền không dựa vào nó.
  4. Băm mật khẩu, khóa đăng nhập sau nhiều lần sai và thời hạn phiên web theo các giá trị ở NFR-5; bộ đếm lần sai nằm trong DB và tăng bằng một lệnh UPDATE nguyên tử. Thời hạn phiên mobile và Mini App là setting.
  5. Cán bộ không tự đăng ký và không tự khôi phục mật khẩu. Mobile lưu token trong secure storage. Mini App lưu bằng `nativeStorage`; mất token thì đăng nhập lại ngầm theo AD-6.

### AD-6 — Danh tính Zalo do backend xác thực

- **Binds:** FR-1; chot mục 4; quyết định 17
- **Prevents:** giả mạo ID Zalo; hai tài khoản cho một người.
- **Rule:**
  1. Mini App lấy access token bằng `getAccessToken` và gửi tới `POST /auth/zalo`. Use case này nằm ở `modules/accounts`: gọi `integrations/zalo` để lấy `id` từ Zalo Graph `/v2.0/me`, rồi gọi `core/auth` để tạo phiên. Lời gọi `/v2.0/me` luôn kèm `appsecret_proof` ở header (chot mục 4), dù Graph hiện không bắt buộc với Zalo App đang dùng. Công thức dùng ở spike là HMAC-SHA256 dạng hex của access token, khóa là app secret; Graph chưa kiểm công thức này lần nào (điểm kiểm S4). Lời gọi `/v2.0/me/info` ở quy tắc 3 dùng `access_token`, `code` và `secret_key`, như đã chạy ở điểm kiểm S2.
  2. `id` đó là khóa của tài khoản Người dân và có ràng buộc duy nhất. Backend không nhận `id` do client tự gửi, kể cả giá trị từ `getUserID`.
  3. Token số điện thoại và token vị trí chỉ được đổi ở backend qua `/v2.0/me/info`. App secret chỉ có ở backend.
  4. Dòng tài khoản được tạo ở lần đổi thành công đầu tiên, vai trò cố định là `RESIDENT`, ở trạng thái chưa đăng ký. Tài khoản thành đã đăng ký khi Người dân hoàn tất bước đăng ký ở FR-1, tức cung cấp số điện thoại qua `POST /resident/phone`; thời điểm lưu ở `registeredAt`. Tài khoản chưa đăng ký không gửi được phản ánh (AD-1 quy tắc 2). Số điện thoại tự nhập (phương án dự phòng của FR-1) lưu kèm `phoneVerified = false`. Nguồn số điện thoại là một giá trị cấu hình triển khai, `ZALO` hoặc `SELF_ENTRY`, mặc định `ZALO` (AD-16 quy tắc 4): `POST /resident/phone` chỉ nhận dạng của phương án đang bật và trả 400 cho dạng kia. `demo` dùng `ZALO` (điểm kiểm S2). `[ASSUMPTION: "đăng ký" trong đơn đăng ký là bước này; chốt 13/11/2026]`
  5. Luồng ở quy tắc 1 đã chạy được trên bản Development ngày 22/11/2026 (điểm kiểm S0, một máy iPhone). Zalo App gắn với Mini App phải được kích hoạt thì `getAccessToken` mới chạy; đây là điều kiện của từng môi trường. Nếu luồng này hỏng thì không có phương án dự phòng nào còn thỏa FR-1.

### AD-7 — Nhóm phản ánh là aggregate; `core/lifecycle` là nơi duy nhất ghi các bảng của nó

- **Binds:** PRD §4.1; FR-10, FR-14 đến FR-19, FR-22 đến FR-30, FR-43, FR-50 đến FR-53, FR-55, FR-56, FR-59; addendum (giao diện giữa các nhóm nghiệp vụ)
- **Prevents:** mỗi chủ epic tự cập nhật một cột trên cùng một dòng; sót hệ quả dây chuyền (Cờ làm Nhiệm vụ sang On Hold rồi Cancelled; gộp nhóm làm lan Cờ); Nhóm kẹt ở In Progress; hai cán bộ thao tác đè lên nhau; lệnh chạy trên Nhóm đã bị gộp đi.
- **Rule:**
  1. `core/lifecycle` là nơi duy nhất ghi mọi cột của `report`, `report_group`, `task`, `merge_proposal`, `hazard_flag`, `hazard_source`. Module tính năng và tác vụ nền chỉ đổi các bảng này qua lệnh có tên (danh sách ở Structural Seed).
  2. Ba máy trạng thái ở PRD §4.1 được cài một lần, dưới dạng bảng chuyển trong một file. Thêm một chuyển trạng thái là sửa file đó qua pull request do người sở hữu `core/lifecycle` duyệt.
  3. Mỗi lệnh có dạng `(actor, input)` và chạy trong giao dịch của use case gọi nó (AD-25). Việc đầu tiên của lệnh là gọi `lockGroups`: lấy khóa ghi bi quan trên dòng Nhóm, hai Nhóm thì theo id tăng dần, và nạp lại trạng thái sau khi có khóa. Trong lifecycle không có cách nào khác để lấy một Nhóm. Lệnh nhận id Nhiệm vụ hoặc id Phản ánh thì tra id Nhóm bằng một truy vấn chỉ trả id, khóa, rồi kiểm lại rằng đối tượng vẫn thuộc Nhóm đó. Sau đó lệnh kiểm trạng thái và kiểm người thao tác theo cột "Ai" ở §4.1 (ví dụ chỉ Người nhận chấp nhận được Nhiệm vụ, chỉ Cán bộ phụ trách giao được Nhiệm vụ của Nhóm, chỉ Admin tiếp nhận; AD-4). Guard theo tiền tố chỉ kiểm vai trò. Lệnh cũng kiểm các điều kiện tiên quyết ghi ở phần Consequences của những FR nó hiện thực (ví dụ có Mức cuối trước khi giao, khóa giao việc khi Nhóm nguy hại, Hạn chót không ở quá khứ); mỗi điều kiện có một test từ chối.
  4. Mỗi lệnh kết thúc bằng một bước chung `settleGroup`. Bước này là nơi duy nhất xét hai chuyển trạng thái suy ra của Nhóm (Received sang In Progress, In Progress sang Completed), ghi Mốc đã trả lời công dân và chèn thông báo kết quả, và chèn thông báo "trạng thái phản ánh đổi" khi trạng thái Nhóm cuối lệnh khác đầu lệnh `[ASSUMPTION: settleGroup chèn thông báo đổi trạng thái; M16]`. Không lệnh nào tự cài hai chuyển trạng thái đó.
  5. Chuyển không hợp lệ trả 409 với mã `INVALID_STATE`.
  6. Phản ánh không có cột trạng thái: trạng thái của Phản ánh là trạng thái Nhóm của nó. Phản ánh bị từ chối được tách thành nhóm một phần tử ở `REJECTED`.
  7. Nhóm rỗng sau khi gộp chuyển sang trạng thái kết thúc `MERGED`, giữ `mergedIntoId`, không bị xóa, không hiện trong danh sách hay thống kê. Lệnh do người dùng gọi trên nó trả 409 với mã `GROUP_MERGED`; lệnh do tác vụ nền gọi trả kết quả "bỏ qua". `MERGED` là trạng thái kỹ thuật, không có Phản ánh nào mang nó.
  8. Gộp, tách và từ chối hủy các Đề xuất gom còn chờ đã mất hiệu lực vì thao tác đó.
  9. Lệnh lifecycle không gọi lệnh lifecycle khác. Phần mà lệnh của hai epic cùng cần là bước nội bộ có tên, do người sở hữu `core/lifecycle` viết và không lộ ra ngoài gói. Đã có: `lockGroups`, `settleGroup`, `receiveStep`. Người sở hữu đặt tên và viết thêm khi dựng khung: bước gắn Cờ `PENDING` (tạo Cờ hoặc đưa Cờ về `PENDING`, ghi nguồn, chuyển Nhiệm vụ đang mở sang `ON_HOLD`; `applyAnalysis`, `mergeGroups` và `raiseHazard` cùng gọi; FR-51, FR-53), bước xác nhận Cờ (`confirmHazard` và `raiseHazard` gắn tay cùng gọi; FR-52), bước thu hồi Nhiệm vụ (`cancelTask` và `confirmHazard` cùng gọi; FR-43, FR-52), và bước ghi `task.readAt` khi còn trống (AD-20 quy tắc 1). Chủ epic cần một phần dùng chung chưa có tên thì đề nghị người sở hữu thêm bước; không gọi lệnh khác và không chép lại. `receiveStep(group, ownerOfficer, actor)` là nơi duy nhất đưa một Nhóm từ `SUBMITTED` sang `RECEIVED`. Bước này kiểm `ownerOfficer` là tài khoản `WARD_OFFICER` không bị khóa (FR-16) và Nhóm có ít nhất một Phản ánh còn ảnh chưa bị loại (FR-15); đặt `RECEIVED` và `ownerOfficer`; ghi phiên bản bộ quy tắc (AD-18 quy tắc 4); ghi sự kiện tiếp nhận; chèn thông báo có Nhóm mới cho Cán bộ phụ trách (FR-34). `receiveGroup`, `confirmHazard` và `raiseHazard` gắn tay trên Nhóm `SUBMITTED` cùng gọi bước này. Gộp một Nhóm `SUBMITTED` vào Nhóm `RECEIVED` hoặc `IN_PROGRESS` (PRD §4.1, FR-14) không qua `receiveStep`: Nhóm nguồn sang `MERGED` (quy tắc 7), Phản ánh nhận trạng thái của Nhóm đích, và `mergeGroups` không đổi `ownerOfficer` hay phiên bản bộ quy tắc của Nhóm đích. `receiveStep` và ba lệnh gọi nó không chèn thông báo "trạng thái phản ánh đổi" cho Người gửi: `settleGroup` chèn dòng này ở cuối lệnh, một dòng cho mỗi Người gửi, mang trạng thái cuối của Nhóm (quy tắc 4, AD-10 quy tắc 1).

### AD-8 — Bất biến đặt bằng ràng buộc DB; không xóa cứng dữ liệu gốc

- **Binds:** PRD §4 (Nhiệm vụ, Đơn vị chủ trì, Cờ nguy hại); FR-1, FR-3, FR-4, FR-5, FR-23, FR-45, FR-59
- **Prevents:** hai request đồng thời cùng qua được kiểm tra trong code và tạo bản ghi trùng; mỗi epic chọn một kiểu khóa ngoại và một kiểu xóa.
- **Rule:**
  1. Các bất biến sau là chỉ mục duy nhất trong schema, không chỉ là kiểm tra trong code: một Nhiệm vụ đang mở cho mỗi cặp Nhóm và Đơn vị; một Nhiệm vụ chủ trì đang mở cho mỗi Nhóm; một Cờ cho mỗi Nhóm; một tài khoản Người dân cho mỗi `id` Zalo; một đánh giá cho mỗi Phản ánh. Vi phạm trả 409 với mã `ALREADY_EXISTS`.
  2. "Đang mở" là một cột do lifecycle duy trì theo định nghĩa ở PRD §4, gồm cả Declined chưa xét.
  3. Nhiệm vụ chủ trì chỉ thuộc Đơn vị ở chế độ `IN_SYSTEM` (FR-59).
  4. Không xóa cứng dòng của `user`, `unit`, `domain`, `category`. Chúng chỉ bị khóa hoặc ẩn bằng một cột thời điểm. Mọi khóa ngoại dùng `RESTRICT`.

### AD-9 — Lịch sử chỉ-thêm, ghi cùng giao dịch

- **Binds:** FR-31, FR-35, FR-37, FR-38, FR-41, FR-57, FR-62
- **Prevents:** mỗi module ghi log một kiểu hoặc quên ghi; dòng thời gian của một Phản ánh đứt khi gộp hoặc tách nhóm; số liệu dashboard không tính lại được; dữ liệu cá nhân còn sót trong lịch sử sau khi xóa.
- **Rule:**
  1. Có một bảng `history_event`. Chỉ `core/history` chèn, trong giao dịch của thay đổi. Một trigger DB chặn UPDATE và DELETE. Entity của `history_event` và `view_log` là bất biến, và không quan hệ nào trỏ tới chúng.
  2. Mỗi sự kiện có loại, phạm vi (`CASE`, `CONFIG`, `ACCOUNT`), tác nhân (một tài khoản, `SYSTEM` hoặc `AI`), thời điểm và payload. Payload của từng loại là một kiểu Java riêng trong `core/history`; nơi gọi không tự dựng JSON.
  3. Mọi sự kiện phạm vi `CASE` liệt kê id Nhóm và id của mọi Phản ánh bị ảnh hưởng. Dòng thời gian của một Phản ánh và số liệu của một Nhóm là truy vấn trên cùng các sự kiện đó.
  4. Payload chỉ chứa id, mã và giá trị trạng thái. Không chứa mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay, số điện thoại, tên Người gửi hay khóa file.
  5. Gợi ý của AI và quyết định của người là hai sự kiện và hai cột riêng; không bên nào ghi đè bên nào.
  6. Số liệu ở FR-37 và FR-38 là truy vấn trên bảng hiện tại và lịch sử. Không lưu bộ đếm riêng.

### AD-10 — Thông báo: dòng trong DB là nguồn chính, đẩy là phụ

- **Binds:** FR-3, FR-18, FR-32, FR-33, FR-34, FR-44, FR-51, FR-63; NFR-6, NFR-8; A3; chot quyết định 9
- **Prevents:** đẩy trước khi giao dịch commit, hoặc mất khi tiến trình chết; module gọi thẳng SDK đẩy; một thao tác sinh nhiều thông báo; nội dung thông báo giữ dữ liệu cá nhân ngoài tầm xóa hoặc đi qua máy chủ bên ngoài.
- **Rule:**
  1. Thông báo là một dòng trong bảng `notification`. Chỉ `core/notification` chèn, trong giao dịch của lệnh sinh ra nó. Mỗi lần chạy lệnh sinh nhiều nhất một dòng cho mỗi cặp người nhận và loại thông báo. Loại "trạng thái phản ánh đổi" mang trạng thái cuối của lệnh, nên Nhóm đi qua hai trạng thái trong một lệnh chỉ sinh một dòng loại này.
  2. Dòng chỉ chứa loại (một enum), id đối tượng và tham số có kiểu gồm id và mã. Dòng không chứa câu chữ, tên, địa chỉ hay khóa file. Câu chữ và URL ảnh được dựng lúc đọc, bởi endpoint của từng tiền tố.
  3. Danh sách thông báo và số chưa đọc ở cả ba client đọc bảng này.
  4. Đẩy là việc giao lại dòng đó do tác vụ quét làm (AD-13), theo kiểu ít nhất một lần: gửi xong mới ghi `pushedAt`. Client bỏ trùng theo id thông báo. Đẩy lỗi không ảnh hưởng dòng.
  5. Ở v1 chỉ đẩy tới app mobile của Cán bộ phòng ban, qua FCM. Payload chỉ gồm id thông báo, loại, id đối tượng và một tiêu đề cố định theo loại. Loại "Nhiệm vụ chuyển On Hold" (`TASK_ON_HOLD`) dùng tiêu đề an toàn cố định và mức ưu tiên cao của FCM (FR-33). Loại `TASK_ON_HOLD_COMPANION` báo cho Người đi cùng (FR-24), dùng cùng tiêu đề an toàn và cùng mức ưu tiên cao. Dòng này được chèn trong cùng lệnh chuyển Nhiệm vụ sang `ON_HOLD`, cạnh dòng `TASK_ON_HOLD` của Người nhận. Người đi cùng là các dòng `evidence_companion` của lần nộp Minh chứng gần nhất; lifecycle đọc chúng bằng SQL (AD-27 quy tắc 2). Bấm vào dòng này thì client mở nội dung thông báo, không mở Nhiệm vụ.
  6. `device_token` lưu token FCM gốc của máy, lấy bằng `FirebaseMessaging.instance.getToken()` của gói `firebase_messaging`. Mỗi token là duy nhất, gắn lại khi đăng nhập, bị xóa khi đăng xuất, khi tài khoản bị khóa, hoặc khi FCM báo token hết hiệu lực. FCM HTTP v1 và `firebase-admin` từ 9.10.0 đã đánh dấu đích gửi `token` là lỗi thời và khuyên dùng Firebase Installation ID (`fid`); chưa có ngày gỡ (kiểm 22/11/2026). v1 giữ token có chủ ý; việc chuyển sang FID nằm ở Deferred.
  7. Người dân chỉ có thông báo trong Mini App. Cán bộ phường có thông báo trên web. Admin không có dòng nào trong `notification` và không có danh sách thông báo: Admin chỉ thấy số Nhóm trong Hàng chờ và Cảnh báo đỏ (FR-34). Phần "Cần xử lý" của Cán bộ phường (FR-34) là truy vấn trên Nhiệm vụ của các Nhóm mà người gọi đang là `ownerOfficer` (Declined chưa xét, quá hạn, phối hợp ngoài hệ thống quá hạn chưa có kết quả). Nó không đọc theo người nhận của dòng thông báo và không theo cờ đã đọc, nên theo Nhóm khi chuyển quyền. Danh sách thông báo và số chưa đọc lọc theo người nhận, dùng chung một truy vấn; dòng trỏ tới Nhóm đã ngoài phạm vi của người đọc chỉ hiện câu chung theo loại, không có chi tiết, URL ảnh hay liên kết. Ngoại lệ có tên: dòng `TASK_ON_HOLD_COMPANION` trỏ tới Nhiệm vụ ngoài phạm vi của Người đi cùng (AD-2 quy tắc 7), nhưng hiện thêm tên Người nhận, và số điện thoại Công ty môi trường khi cấu hình có số (AD-16 quy tắc 3). Dòng này không có ảnh, vị trí hay liên kết. `transferOwner` chèn `GROUP_ASSIGNED` cho chủ mới và `GROUP_REASSIGNED_AWAY` cho chủ cũ (FR-18).
  8. Cảnh báo đỏ không phải dòng thông báo: web hỏi định kỳ danh sách Cờ đang `PENDING`. Danh sách theo phạm vi của người hỏi: Admin thấy mọi Cờ, Cán bộ phường thấy Cờ của Nhóm mình phụ trách (FR-51).

### AD-11 — AI Module không trạng thái; backend giữ mọi trạng thái `[ADOPTED: dịch vụ riêng, không gọi AI API ngoài]`

- **Binds:** FR-9, FR-10, FR-11, FR-50, FR-60; NFR-8; PRD §5.3, §6; addendum (Hướng kỹ thuật cho AI Module); chot quyết định 22
- **Prevents:** hai nơi cùng giữ trạng thái gom nhóm; AI Module ghi vào DB nghiệp vụ; bản sao ảnh hoặc vector nằm ngoài tầm xóa của FR-41; phạm vi AI theo Lĩnh vực bị viết cứng ở hai nơi; logic gom nhóm khi chạy thật khác logic được đánh giá.
- **Rule:**
  1. AI Module chỉ có `POST /v1/analyze` và `GET /health`, chỉ nghe trên mạng nội bộ. Nó không có DB, không giữ ảnh hay vector giữa hai request, không đọc DB của backend, và không gọi backend ngoài việc tải ảnh qua URL có chữ ký (AD-14) nằm trong request.
  2. Request mang: dữ kiện của Phản ánh; URL ảnh; tập so sánh do backend chọn; các ngưỡng lấy từ setting; và một cờ phạm vi do backend tính từ cấu hình: có nhận diện loại rác không, gồm cả nhãn nguy hại và y tế (Lĩnh vực thí điểm). Sàng lọc, Nhãn ảnh và so ảnh khi gom chạy cho mọi Phản ánh; so ảnh cho mọi Lĩnh vực là chốt ngày 13/11/2026, theo đơn đăng ký. AI Module không chứa mã Lĩnh vực nào.
  3. Tập so sánh gồm các Nhóm đang mở trong một bán kính thô, kèm Loại phản ánh, vị trí, thời điểm và dấu vân tay ảnh; cộng mã băm gọn của mọi ảnh chưa ẩn để kiểm "lặp lại".
  4. Response mang kết quả thô. Theo từng ảnh: cờ sàng lọc với đúng một lý do, các nhãn kèm độ tin cậy, dấu vân tay kèm phiên bản. Theo Phản ánh: Mức gợi ý kèm loại rác phát hiện được, và nhiều nhất một Nhóm đích kèm điểm. Kèm theo là phiên bản model và thời gian xử lý.
  5. Toàn bộ logic sàng lọc, gom nhóm, nhãn và Mức gợi ý nằm trong `services/ai/pipelines`, dùng chung cho API và cho đánh giá offline.
  6. Dấu vân tay khác phiên bản bị coi như không có. Hệ quả: sau khi đổi model, ảnh cũ không còn được so "lặp lại" và so khi gom cho tới khi được tính lại (Deferred).
  7. Gợi ý sửa Loại phản ánh theo Nhãn ảnh (FR-60) không được lưu. Schema đầu ra của `/admin` (Nhóm ở `SUBMITTED`) và của `/officer` (Nhóm đã chuyển) cùng suy ra nó lúc đọc, bằng một hàm thuần duy nhất đặt trong `core`, từ Nhãn ảnh đã lưu và ngưỡng trong setting. Nó không là đầu vào của phân luồng.

### AD-12 — AI chạy ngoài request; kết quả đến muộn không đè quyết định của người

- **Binds:** FR-6, FR-12, FR-13; NFR-1, NFR-2, NFR-9; PRD §8.2
- **Prevents:** việc gửi phản ánh treo theo AI; mất việc phân tích khi backend khởi động lại; kết quả AI đến sau rơi vào một Nhóm đã bị gộp, từ chối hoặc xóa, hoặc ghi đè Mức cuối và quyết định gom.
- **Rule:**
  1. Lệnh gửi phản ánh không gọi AI Module và không ghi dòng `ai_analysis` nào. Tác vụ quét tìm Phản ánh chưa có lần phân tích thành công, tạo một lần thử, gọi AI Module, lưu kết quả hoặc lỗi kèm thời điểm bắt đầu và kết thúc.
  2. Nhãn "đang phân tích" và "chưa phân tích" được suy ra từ các lần thử và thời hạn trong setting. Không lưu cờ riêng.
  3. Lần thử lỗi hoặc quá hạn được thử lại có giãn cách chừng nào Nhóm của Phản ánh còn ở `SUBMITTED` (FR-12).
  4. Khi có kết quả, tác vụ gọi một use case của `modules/analysis`. Trong giao dịch của use case đó, lệnh lifecycle `applyAnalysis` chạy trước, rồi `modules/analysis` lưu kết quả và đánh dấu lần thử đã áp. Lệnh khóa Nhóm hiện tại và Nhóm đích. `modules/analysis` chỉ đưa vào lệnh lần thử mới nhất, chưa áp, của mỗi Phản ánh.
  5. `applyAnalysis` chỉ tạo Đề xuất gom khi Phản ánh còn một mình trong một Nhóm `SUBMITTED` và Nhóm đích còn mở. Nó chỉ tạo Cờ `PENDING` trên Nhóm đang mở. Nó không đổi Mức cuối, không mở lại Đề xuất gom đã quyết, và chỉ đổi Cờ theo quy tắc "nguồn mới" ở FR-51.

### AD-13 — Tác vụ nền: quét trạng thái DB, một cơ chế

- **Binds:** FR-39, FR-40, FR-41, FR-63, FR-12, FR-59, FR-34; NFR-6
- **Prevents:** ba chủ epic chọn ba cơ chế chạy nền; timer trong bộ nhớ mất khi khởi động lại; nhắc trùng; tác vụ nền và lệnh của người dùng cùng sửa một Nhiệm vụ.
- **Rule:**
  1. Mọi việc nền là tác vụ quét định kỳ trong gói `jobs` của `apps/api`, chạy trong tiến trình backend: nhắc Nhiệm vụ chưa đọc, nhắc sắp quá hạn, báo quá hạn, báo Nhiệm vụ phối hợp ngoài hệ thống quá hạn, gửi AI, đẩy thông báo, dọn ảnh tải lên chưa gắn, xóa dữ liệu hết hạn.
  2. Mỗi tác vụ suy việc cần làm từ dữ liệu trong DB. Không dùng timer hay hàng đợi trong bộ nhớ, không thêm broker.
  3. Tác vụ không ghi thẳng bảng của ai. Việc trên một Nhiệm vụ hoặc Nhóm là một lệnh lifecycle: lệnh khóa Nhóm rồi kiểm lại điều kiện bên trong khóa. Việc trên bảng khác đi qua hàm của chủ bảng. Mỗi mục là một use case với giao dịch riêng. Khi kiểm lại không đạt, lệnh trả "bỏ qua" thay vì báo lỗi, để một mục đã cũ không làm hỏng cả lượt.
  4. Dấu đã nhắc do lifecycle giữ trên Nhiệm vụ: giá trị Hạn chót đã nhắc sắp quá hạn và đã báo quá hạn (một lần cho mỗi Hạn chót); thời điểm đã nhắc chưa đọc (một lần cho mỗi Nhiệm vụ); và `readClockStartedAt`, đặt khi giao và đặt lại khi Nhiệm vụ trở về `ASSIGNED` sau On Hold.
  5. Quá hạn và sắp quá hạn là vị từ tính từ Hạn chót, trạng thái và thời điểm hiện tại. Nhãn "quá hạn đọc" là vị từ: đã nhắc chưa đọc, chưa có Mốc đã đọc, và còn ở `ASSIGNED`. Không có cột cờ nào cho ba nhãn này.
  6. Tác vụ chạy theo ba bước: một giao dịch ngắn nhận việc, có `pg_try_advisory_xact_lock` với id khai trong một enum ở `jobs/`; lời gọi ra ngoài (AI, FCM) nếu có, nằm ngoài mọi giao dịch (AD-25); một giao dịch ghi kết quả. Mỗi tác vụ chạy trên luồng riêng và xử lý nhiều nhất một số mục mỗi lần chạy (setting), để một tác vụ chậm không chặn tác vụ khác. Tác vụ ghi lần chạy gần nhất vào `job_run`.
  7. Quy tắc theo giờ (khung giờ đêm, ngày làm việc) tính theo múi giờ `Asia/Ho_Chi_Minh`.

### AD-14 — Ảnh: một đường tải lên, một đường tải xuống có chữ ký

- **Binds:** NFR-5, NFR-7, NFR-10; FR-6, FR-7, FR-15, FR-20, FR-21, FR-29, FR-30, FR-51, FR-52, FR-55; A4
- **Prevents:** đường dẫn ảnh công khai; mỗi client một kiểu tải lên; ảnh nằm trong JSON hoặc trong DB; bản sao ảnh ngoài tầm xóa; một tài khoản Zalo làm đầy đĩa máy chủ.
- **Rule:**
  1. Tải lên qua `POST /uploads`, mỗi request một ảnh trong một phần `file` kèm các trường chữ phẳng, cần phiên. Backend kiểm loại bằng nội dung file, kiểm dung lượng và số điểm ảnh, mã hóa lại sao cho giữ đúng chiều ảnh và bỏ metadata, lưu vào kho riêng tư dưới khóa ngẫu nhiên, rồi trả `uploadId`.
  2. Lệnh nghiệp vụ tham chiếu `uploadId` của chính người gọi, chưa gắn vào đâu. Ảnh chưa gắn bị dọn sau một thời hạn trong setting, không ngắn hơn thời gian client giữ bản nháp (tối đa 24 giờ, AD-19 quy tắc 4); dùng `uploadId` đã bị dọn trả mã `UPLOAD_EXPIRED`.
  3. `/auth` và `/uploads` có giới hạn tần suất. Mỗi tài khoản có hạn mức số ảnh và dung lượng tải lên mỗi ngày, đặt trong setting.
  4. Ảnh "chụp trực tiếp" mang thời điểm chụp, tọa độ và nguồn (`CAMERA` từ app mobile, `WEB_CAPTURE` từ web) do client khai lúc tải lên. Backend luôn ghi thêm thời điểm nhận. Minh chứng và báo chất thải nguy hại từ mobile chỉ nhận nguồn `CAMERA`.
  5. Tải xuống chỉ qua `GET /files/:id` kèm hạn và chữ ký HMAC trên id ảnh, hạn và cờ mở lại. Route này không kiểm phiên: nó kiểm chữ ký, hạn, và việc ảnh chưa bị xóa. Ảnh đang ẩn hoặc bị loại chỉ tải được bằng URL có cờ mở lại, do lệnh mở lại dữ liệu ẩn cấp với hạn rất ngắn (AD-15).
  6. URL do schema đầu ra cấp sau khi qua phạm vi dòng của người xem (AD-2), sống ngắn theo setting. Ai có URL còn hạn thì tải được. URL trong response và trong request gửi AI Module là đường dẫn tương đối; mỗi bên tự ghép địa chỉ gốc của mình.
  7. Reverse proxy không phục vụ thư mục kho. Client nén ảnh về tối đa 2 MB trước khi tải; backend vẫn áp giới hạn riêng. Trần multipart của máy chủ là một giá trị triển khai, đặt cao hơn giới hạn nghiệp vụ trong setting.
  8. Ở v1 kho ảnh là một thư mục trên đĩa của máy chủ, đứng sau một bộ hàm duy nhất trong `core/storage`.
  9. Vị trí từ EXIF (FR-7): Mini App đọc tọa độ trong EXIF của ảnh ngay trên máy, trước khi nén, trong `apps/mini-app/src/zalo` (AD-24). Tọa độ đó chỉ là một nguồn cho vị trí của Phản ánh: lệnh gửi phản ánh mang vị trí kèm nguồn (`GPS`, `EXIF`, `PIN` hoặc `TEXT`; `TEXT` là vị trí nhập bằng chữ, AD-21 quy tắc 5), và backend kiểm ranh giới như mọi vị trí khác (AD-17). Backend không đọc EXIF và vẫn bỏ metadata khi mã hóa lại (quy tắc 1). Điểm kiểm S10 đạt ngày 22/11/2026 với ảnh chọn từ album có vị trí; ảnh chụp ngay trong `chooseImage` và ảnh PNG không có tọa độ EXIF, nên nhánh này chỉ có dữ liệu với ảnh album.

### AD-15 — Ẩn theo trường, xóa theo chủ dữ liệu, sao lưu có hạn

- **Binds:** FR-41, FR-15, FR-17, FR-8, FR-31, FR-36, FR-37; NFR-11; PRD §8.1
- **Prevents:** dữ liệu đã ẩn vẫn hiện ở một đường đọc; Phản ánh bị từ chối biến mất khỏi danh sách của Người gửi và khỏi thống kê; tác vụ xóa bỏ sót một bản sao; khôi phục sao lưu làm sống lại dữ liệu đã xóa.
- **Rule:**
  1. Ẩn là đặt `hiddenAt` và `purgeAfter` trên Phản ánh bị từ chối và ảnh bị loại; số ngày giữ là setting, mặc định 90. Lifecycle đặt trên Phản ánh, và gọi hàm của `core/storage` để đặt trên ảnh.
  2. Ẩn theo trường, không theo dòng. Dòng vẫn nằm trong phạm vi của những ai đã có nó theo AD-2: chủ Phản ánh (Người gửi), `ADMIN` và `WARD_LEADER`. Phản ánh bị từ chối khi còn `SUBMITTED` chưa có `ownerOfficer`, nên không nằm trong phạm vi của `WARD_OFFICER` nào và không nằm trong số liệu của họ (FR-37). Nội dung có thể ẩn (ảnh, mô tả, tọa độ chính xác, địa chỉ, vị trí nhập tay) chỉ được đọc qua view của chủ bảng; view trả NULL khi đang ẩn. Ngoài chủ bảng, không truy vấn nào đọc thẳng các cột đó. Loại phản ánh, Khu vực, lý do từ chối và các thời điểm vẫn hiển thị.
  3. Mở lại dữ liệu ẩn (FR-41) là lệnh `revealHidden` của lifecycle, chỉ cho `ADMIN`, có ghi một sự kiện lịch sử. Lệnh không lưu trạng thái: các trường ẩn và URL ảnh có cờ mở lại chỉ có trong response của chính lệnh POST đó, không có trong GET nào sau đó.
  4. Ảnh đang ẩn không vào tập so sánh gửi AI.
  5. Xóa theo chủ dữ liệu. Module nào giữ chữ tự do, vị trí hoặc file sinh ra từ một Phản ánh thì có một hàm xóa cho Phản ánh đó. Tác vụ xóa gọi mọi hàm ấy khi tới `purgeAfter`. Danh sách hiện có: mô tả, tọa độ chính xác, địa chỉ và vị trí nhập tay; file ảnh; câu trả lời Yêu cầu bổ sung; kết quả thô và dấu vân tay AI; lý do trong Gợi ý phân luồng. Tác vụ ghi một sự kiện lịch sử chỉ có id và chạy lại nhiều lần vẫn cho cùng kết quả.
  6. Bản ghi idempotency và dòng thông báo chỉ chứa id, mã và trạng thái, nên không cần xóa.
  7. Sao lưu gồm một bản dump PostgreSQL và một bản chụp kho ảnh mỗi ngày, có mã hóa, đặt ở một nơi ngoài máy chủ, giữ đúng 14 ngày rồi hủy. Dữ liệu đã xóa vì thế rời khỏi mọi bản sao lưu chậm nhất 14 ngày sau khi xóa.
  8. Khi khôi phục: nạp DB và kho ảnh, chạy tác vụ xóa, rồi mới mở API. Nhóm chạy thử khôi phục một lần trước thí điểm (NFR-11).
  9. Không có bản sao nào khác của dữ liệu thật: không chép sang máy dev, không xuất ảnh. Tệp xuất (FR-38) không chứa nội dung đang ẩn hoặc đã xóa; số đếm và các trường còn giữ thì có. `[ASSUMPTION: ảnh của phản ánh thật không dùng để huấn luyện hay đánh giá cho tới khi phường trả lời PRD §14 câu 10]`

### AD-16 — Cấu hình: mỗi giá trị đúng một nơi

- **Binds:** PRD §2.1; FR-4, FR-5, FR-7, FR-8, FR-13, FR-23, FR-39, FR-41, FR-57, FR-60, FR-63, FR-64; NFR-2; chot quyết định 12, 14, 15, 24, 59
- **Prevents:** giá trị đang chờ phường trả lời bị viết cứng trong code hoặc ở ba client; cùng một giá trị có hai nguồn; hai người đặt hai tên cho cùng một khóa setting.
- **Rule:**
  1. Có ba nơi, và mỗi giá trị thuộc đúng một nơi.
  2. Bảng danh mục, Admin sửa được: Lĩnh vực, Loại phản ánh, Đơn vị xử lý và chế độ, bộ quy tắc phân luồng (AD-18).
  3. Bảng `setting`, Admin sửa được: Hạn chót mặc định, lịch ngày làm việc, mốc nhắc sắp quá hạn, Hạn đọc, khung giờ đêm, bán kính lân cận, số ngày giữ dữ liệu ẩn, số tháng giữ phản ánh khác, các ngưỡng AI, thời hạn và giãn cách thử lại của phân tích AI, số ảnh tối đa, hạn mức tải lên, thời hạn giữ ảnh chưa gắn, hạn của URL ảnh, nội dung đồng ý và phiên bản, thời hạn phiên, phiên bản app tối thiểu, chu kỳ của từng tác vụ quét, số điện thoại Công ty môi trường (khóa `ENV_COMPANY_PHONE`, được để trống; FR-64). Phép chiếu `/config` cho `TASK_ASSIGNEE` có khóa này (quy tắc 7).
  4. Cấu hình triển khai, không sửa qua giao diện: mã Lĩnh vực thí điểm, mã hai Lĩnh vực ứng với hai Nhãn ảnh (FR-60), secret, file ranh giới, địa chỉ style bản đồ (`mapStyleUrl`), khóa VietMap của backend, danh sách CORS, trần multipart, tài khoản Admin đầu tiên, nguồn số điện thoại của Người dân (AD-6 quy tắc 4).
  5. Khóa setting và kiểu giá trị của từng khóa khai trong một enum Java ở `core/settings`. Module này kiểm khi đọc và khi ghi; khóa trong DB mà không có trong enum làm ứng dụng không khởi động được.
  6. Giá trị mặc định lấy từ PRD §2.1 và `de-xuat-phan-luong-2026-10-29.md` §2 và §3, đặt trong `config/seed`, được đóng gói cùng backend. Lúc khởi động, nơi ghi của từng bảng tự nạp phần của mình và chỉ chèn dòng còn thiếu, nên không ghi đè giá trị đã sửa. Không nạp dữ liệu mặc định bằng Flyway. Mỗi lần nạp là một use case và ghi một sự kiện `CONFIG` với tác nhân `SYSTEM`. `modules/accounts` tạo tài khoản Admin đầu tiên từ cấu hình triển khai, buộc đổi mật khẩu ở lần đăng nhập đầu; tài khoản đóng vai của `demo` nạp từ `config/seed`.
  7. Code backend đọc qua `core/settings`. Client lấy qua `/config`, là một phép chiếu theo vai trò với DTO riêng. Không nơi nào chứa hằng số của các giá trị này.
  8. Mỗi lần sửa danh mục hoặc setting ghi một sự kiện lịch sử phạm vi `CONFIG`. Hai người sửa cùng lúc thì lần ghi sau thắng.

### AD-17 — Ranh giới và Khu vực: một file, backend phán quyết

- **Binds:** FR-7, FR-36, FR-37, FR-41; PRD §4 (Khu vực); chot quyết định 20
- **Prevents:** ba client dùng ba bản ranh giới; client cho gửi nhưng backend từ chối, hoặc ngược lại.
- **Rule:**
  1. `config/boundary.geojson` là một FeatureCollection có đúng ba feature, mang mã `HOA_XUAN`, `HOA_CHAU`, `HOA_PHUOC`, không chồng lên nhau. Ranh giới phường là hợp của ba. CI kiểm file này.
  2. Khi gửi, backend gán `areaCode` từ tọa độ và từ chối vị trí ngoài ranh giới; đây là kết luận duy nhất có hiệu lực. Điểm nằm trên cạnh chung nhận mã đứng trước theo thứ tự chữ cái.
  3. Client lấy chính file này qua `/config` để kiểm trước và để vẽ; client không đóng gói bản riêng.
  4. Tọa độ theo WGS84, lưu ở hai cột số `lat` và `lng`. Phép chứa và khoảng cách tính trong code backend.

### AD-18 — Phân luồng là hàm thuần trong `core/routing` `[ADOPTED]`

- **Binds:** FR-57, FR-58, FR-59; SM-R6; addendum (Phân luồng)
- **Prevents:** phân luồng trôi vào AI Module hoặc vào client; gợi ý ngừng chạy khi AI lỗi; gợi ý không được tính lại vì không module nào được phép gọi; việc sửa bảng quy tắc làm đổi Nhóm đã tiếp nhận.
- **Rule:**
  1. `core/routing` có một hàm thuần. Đầu vào là dữ kiện của Nhóm (Lĩnh vực, các Loại phản ánh, mô tả đã chuẩn hóa, giờ gửi, trạng thái Cờ) và một bộ quy tắc. Đầu ra là Đơn vị chủ trì, các Đơn vị phối hợp và lý do. Nhãn ảnh không phải đầu vào. Hàm được kiểm bằng bảng test.
  2. Bộ quy tắc là một tài liệu có phiên bản: Đơn vị chủ trì mặc định của từng Lĩnh vực và danh sách quy tắc phối hợp, được kiểm cấu trúc khi lưu. Mỗi lần Admin sửa tạo một phiên bản mới; phiên bản cũ không đổi. Danh mục từ chối việc đặt một Đơn vị `EXTERNAL` làm chủ trì mặc định, và từ chối đổi một Đơn vị đang là chủ trì mặc định sang `EXTERNAL`.
  3. Chỉ lifecycle gọi hàm này, trong các lệnh làm đổi đầu vào: gửi phản ánh, áp kết quả AI, gộp, tách, sửa Loại phản ánh, đổi trạng thái Cờ.
  4. Nhóm ghi lại phiên bản bộ quy tắc tại lúc tiếp nhận. Mọi lần tính lại sau đó dùng phiên bản ấy (FR-57).
  5. Gợi ý lưu trong `routing_suggestion`. Danh sách đơn vị cuối cùng không lưu riêng: đó là tập Đơn vị của các Nhiệm vụ đã tạo cho Nhóm (SM-R6). Chế độ của Đơn vị được chép vào Nhiệm vụ lúc tạo; Nhiệm vụ `EXTERNAL` đi đường rút gọn của FR-59 trong lifecycle.
  6. "Giờ gửi" ở mọi nơi (phân luồng, thứ tự Hàng chờ, thống kê) là thời điểm backend nhận lệnh gửi. Thời điểm do client khai lưu riêng và chỉ để tham khảo.

### AD-19 — Lệnh gửi lại được phải idempotent; bản nháp chỉ ở trên máy

- **Binds:** NFR-10; FR-6, FR-21, FR-29, FR-42, FR-51; A5
- **Prevents:** phản ánh hoặc Minh chứng bị tạo hai lần khi mạng chập chờn; bản nháp bị từ chối một lần rồi không bao giờ gửi lại được; mỗi client tự định nghĩa "nháp" trên server.
- **Rule:**
  1. Bốn lệnh mang header `Idempotency-Key` do client sinh: gửi phản ánh, nộp Minh chứng, báo chất thải nguy hại, trả lời Yêu cầu bổ sung.
  2. Khóa là duy nhất theo bộ ba tài khoản, lệnh, khóa. Bản ghi lưu mã băm của request và id của đối tượng đã tạo. Lệnh đầu tiên trong giao dịch của use case là chèn bản ghi này bằng `INSERT … ON CONFLICT DO NOTHING`. Use case thất bại thì bản ghi mất theo, nên chỉ lệnh thành công mới để lại khóa. Không làm idempotency bằng interceptor nằm ngoài giao dịch.
  3. Khi chèn không được vì khóa đã có, backend đọc lại đối tượng đã tạo qua DTO thường lệ và trả về như một kết quả thường, không ném lỗi. Cùng khóa nhưng khác mã băm trả 409 với mã `IDEMPOTENCY_KEY_REUSED`. Vì việc chèn khóa là lệnh đầu tiên, nó chạy trước việc kiểm trạng thái.
  4. Bản nháp chỉ tồn tại trên máy; backend không có khái niệm nháp. Mini App giữ bản nháp phản ánh tối đa 24 giờ. Khi gửi lại, client tải ảnh trước rồi mới gửi lệnh.
  5. Backend là nơi kết luận một lệnh đã cũ: nộp Minh chứng cho Nhiệm vụ ở `ON_HOLD` hoặc `CANCELLED` trả 409 kèm mã. App giữ nháp và báo lý do; lần gửi sau dùng lại được cùng khóa vì lỗi không được ghi.
  6. Chỉ hai luồng có hàng đợi gửi lại: gửi phản ánh trên Mini App và nộp Minh chứng trên mobile.
  7. Lệnh gửi phản ánh có vị trí nhập tay đọc khóa thêm một lần trước khi mở giao dịch, chỉ đọc, để khỏi gọi VietMap lại (AD-21 quy tắc 5). Khóa đã có và cùng mã băm thì trả đối tượng đã tạo; khác mã băm thì trả 409 như quy tắc 3. Gọi VietMap thất bại thì đọc lại khóa một lần trước khi trả lỗi, vì một lệnh cùng khóa chạy song song có thể đã thành công. Các lần đọc này chỉ để tiết kiệm; kết luận cuối vẫn là lệnh chèn ở quy tắc 2.

### AD-20 — Mốc theo dõi: lưu một chỗ, phần còn lại suy ra

- **Binds:** FR-62, FR-63, FR-64, FR-42, FR-22, FR-37, FR-21
- **Prevents:** danh sách của Cán bộ phường, màn hình của Lãnh đạo và thống kê tính mốc theo ba cách; một trạng thái lưu riêng không ai đóng được.
- **Rule:**
  1. Mốc đã đọc là `task.readAt`, ghi một lần, chỉ bởi lifecycle: lệnh `markTaskRead` khi Người nhận mở chi tiết trên mobile (`POST /assignee/tasks/:id/read`), hoặc các lệnh chấp nhận, từ chối, báo chất thải nguy hại khi người thao tác là Người nhận và mốc còn trống.
  2. Thông báo đẩy tới máy và việc đánh dấu đã đọc ở danh sách thông báo không ghi mốc.
  3. Mốc đã xử lý không được lưu: đó là thời điểm của lần nộp Minh chứng gần nhất, chỉ hiển thị khi Nhiệm vụ ở `SUBMITTED` hoặc `APPROVED`.
  4. Mốc đã trả lời công dân là `group.citizenAnsweredAt`, do `settleGroup` ghi trong chính giao dịch chèn thông báo kết quả cho mọi Người gửi khi Nhóm sang `COMPLETED` hoặc `CLOSED`. `[ASSUMPTION: "đã gửi" nghĩa là dòng thông báo đã được lưu, vì v1 không đẩy tới Người dân]`
  5. Yêu cầu bổ sung không có cột trạng thái. Nó "đang mở" khi chưa có câu trả lời và Nhóm của Phản ánh đang ở `RECEIVED` hoặc `IN_PROGRESS`.
  6. Mốc đã báo Công ty môi trường không có cột trên `task`. Mốc là dòng mới nhất của `env_company_notice` của Nhiệm vụ. Không sửa, không xóa. Không vào dashboard và số liệu (FR-37, FR-38). Lệnh ghi mốc gọi `assertTaskState` trước khi ghi (AD-25 quy tắc 3).

### AD-21 — Bản đồ: MapLibre với dữ liệu tự host; đổi địa chỉ và vị trí nhập tay qua VietMap ở backend `[ADOPTED: chốt 29/12/2026, thay quyết định 26]`

- **Binds:** FR-7, FR-36, FR-42; NFR-8
- **Prevents:** ba client dùng ba nguồn bản đồ; khóa bản đồ lộ ở client; client gửi dữ liệu ra dịch vụ ngoài mà backend không biết.
- **Rule:**
  1. Cả ba client vẽ bản đồ bằng MapLibre: web và Mini App dùng `maplibre-gl` cùng `pmtiles`; app mobile dùng gói `maplibre_gl`.
  2. Dữ liệu bản đồ là một file PMTiles cắt theo khung của phường từ bản dựng Protomaps (dữ liệu OpenStreetMap, ODbL). File PMTiles, style, font và sprite đều do reverse proxy của dự án phục vụ ở `/map/`. Trên `demo` và `pilot`, client không tải tài nguyên bản đồ nào từ bên thứ ba. Môi trường `local` được trỏ tới một style công khai.
  3. Client nhận địa chỉ style qua trường `mapStyleUrl` của `/config`, chung cho cả ba client. Không có khóa bản đồ nào ở client hay trong APK. Bản đồ bị giới hạn trong khung của phường. Dòng ghi công OpenStreetMap và Protomaps luôn hiện.
  4. Chỉ `integrations/map` của backend gọi VietMap, và luôn gọi trước khi mở giao dịch. Tọa độ đổi thành địa chỉ qua VietMap Reverse v4; kết quả được lưu vào Phản ánh lúc gửi. Dịch vụ lỗi, quá thời hạn hoặc hết hạn mức thì địa chỉ để trống và việc gửi vẫn thành công. Khóa VietMap chỉ nằm ở backend. `[ASSUMPTION: VietMap cho phép lưu địa chỉ này và hiện nó cạnh bản đồ không phải của VietMap; chờ M4]`
  5. Vị trí nhập tay (nguồn `TEXT`, chốt 24/12/2026) đổi thành tọa độ ngay trong lệnh gửi: Geocode v4 trả `ref_id`, rồi Place v4 trả tọa độ và địa chỉ (trường `display`), nên nguồn này không gọi Reverse. Đổi được thì backend kiểm ranh giới và gán `areaCode` như mọi vị trí (AD-17). Không đổi được, dịch vụ lỗi, quá thời hạn hoặc hết hạn mức thì trả 400 với mã `LOCATION_UNRESOLVED` và không tạo gì; khác với quy tắc 4, vì ở đây thiếu tọa độ chứ không chỉ thiếu địa chỉ. Trước khi gọi VietMap, backend đọc `Idempotency-Key` theo AD-19 quy tắc 7, rồi kiểm mọi điều kiện không cần tọa độ (đăng ký, đồng ý, các trường, độ dài chữ đã nhập), để lệnh sẽ bị từ chối không gửi chữ của Người dân ra ngoài và không tốn hạn mức. Mã băm của request tính trên chữ đã nhập, không tính trên tọa độ đổi được. `[ASSUMPTION: lấy kết quả đầu tiên của Geocode; tìm kiếm giới hạn quanh phường bằng tham số của VietMap]`
  6. VietMap nhận khóa, tọa độ và vị trí nhập tay trong query của URL. Backend không ghi URL đó vào log và không để nó lọt vào thông báo lỗi (AD-22 quy tắc 4).
  7. Client không gọi thẳng API đổi địa chỉ hay đổi vị trí nào. Chỉ có tọa độ và vị trí nhập tay rời hệ thống, và chỉ qua backend.

### AD-22 — Biên mạng và luồng ra ngoài

- **Binds:** NFR-5, NFR-8; chot mục 4; PRD §8.1
- **Prevents:** dịch vụ nội bộ lộ ra Internet; cookie của cán bộ bị dùng từ origin của Mini App; dữ liệu phản ánh rời máy chủ ngoài ba luồng đã biết.
- **Rule:**
  1. Chỉ reverse proxy mở cổng ra ngoài, và chỉ HTTPS: `/` là web, `/api` là backend, `/map` là file bản đồ tĩnh (chỉ đọc, công khai). AI Module, PostgreSQL và kho ảnh chỉ nghe trên mạng nội bộ của Compose. Backend chỉ tin header chuyển tiếp đến từ reverse proxy trong mạng đó. Cookie phiên luôn có `Secure`. Giới hạn tần suất tính theo tài khoản; request chưa đăng nhập thì tính theo IP được chuyển tiếp.
  2. CORS chỉ cho origin của Mini App và không bật credentials. Quyền chỉ đến từ Bearer token, vì nhiều Mini App của Zalo có thể dùng chung một origin. Origin quan sát được ngày 22/11/2026 là `https://h5.zdn.vn` (điểm kiểm S5, mới chỉ trên iOS). CORS cho đúng các header mà client gửi: `Authorization`, `Content-Type`, `X-Client`, `X-App-Version`, `Idempotency-Key`. Danh sách header nằm trong cấu hình triển khai cùng danh sách origin (AD-16 quy tắc 4); `local` qua ngrok thêm `ngrok-skip-browser-warning` (điểm kiểm S3). `/map` cho phép origin của Mini App đọc, nhận header `Range`, không bật credentials.
  3. Backend chỉ gọi ra ba nơi: Zalo Graph (token), FCM (payload theo AD-10), VietMap (tọa độ, hoặc vị trí Người dân nhập tay). Ba client tải bản đồ từ máy chủ của dự án (AD-21).
  4. Log không ghi mô tả, số điện thoại, tọa độ, vị trí nhập tay, token, hay query của `/files`.

### AD-23 — Giấy phép của model và thư viện AI

- **Binds:** NFR-8; PRD §1 (mục tiêu phường dùng thật), §6; addendum (kiểm giấy phép dataset)
- **Prevents:** chọn model theo thói quen rồi không bàn giao được cho phường.
- **Rule:**
  1. Model đã chốt theo đơn đăng ký (13/11/2026): CLIP `openai/clip-vit-base-patch32` cho Sàng lọc và Nhãn ảnh, chạy qua thư viện `transformers` (thư viện theo Apache-2.0, mã CLIP của OpenAI theo MIT; giấy phép của trọng số kiểm lại khi ghi `MODELS.md`); YOLOv8n của Ultralytics cho nhận diện loại rác (AGPL-3.0).
  2. YOLOv8n là ngoại lệ có tên của quy tắc 3. Nhóm chốt ngày 27/11/2026 (M5): cả mã nguồn trên nhánh `main` (backend, web, Mini App, app mobile, AI Module; nhánh `main` chỉ có code) công bố theo AGPL-3.0, không mua giấy phép Enterprise của Ultralytics. Gốc repo có file `LICENSE` AGPL-3.0 trước khi huấn luyện. Từ bản triển khai đầu tiên có `ultralytics`, nhánh `main` phải công khai; mọi bản triển khai, APK và bản Mini App dựng từ một commit đã có trên `main` công khai; `GET /config` trả địa chỉ mã nguồn và commit đang chạy, và ba client hiện một liên kết tới mã nguồn (AGPL-3.0 mục 13). Mọi phụ thuộc của repo phải có giấy phép tương thích với AGPL-3.0; quy tắc 3 chặt hơn cho riêng `services/ai`. Không cần văn bản xác nhận riêng của GVHD và các thành viên (người dùng chốt 27/11/2026). Gói `ultralytics` và trọng số YOLO chỉ được import trong `services/ai/pipelines`.
  3. Mã và trọng số model khác trong `services/ai` phải theo giấy phép Apache-2.0, MIT hoặc BSD. Mọi giấy phép khác (AGPL, GPL, giấy phép riêng, chỉ cho nghiên cứu, phi thương mại) chỉ được thêm sau khi nhóm và GVHD quyết định bằng văn bản.
  4. Mỗi model và dataset ghi giấy phép trong `services/ai/MODELS.md`.

### AD-24 — Phần phụ thuộc spike Zalo được cô lập

- **Binds:** chot mục 4; FR-1, FR-6, FR-7; quyết định 17
- **Prevents:** kết quả spike buộc sửa rải rác khắp Mini App và backend.
- **Rule:**
  1. Mọi lời gọi `zmp-sdk` nằm trong `apps/mini-app/src/zalo`. Mọi lời gọi Zalo Graph nằm trong gói `integrations/zalo` của `apps/api`.
  2. Chỉ bốn endpoint biết tới Zalo: `POST /auth/zalo`, `POST /resident/phone`, `POST /resident/location/resolve`, `POST /uploads`.
  3. Phương án dự phòng của các điểm kiểm S1, S2, S4 chỉ sửa bên trong các chỗ ở quy tắc 1 và 2. Điểm S5 chỉ sửa danh sách CORS trong cấu hình triển khai. Các điểm S6, S7, S8 chạm tới bố cục của Mini App; phạm vi sửa ghi ở từng dòng trong mục "Rủi ro và điểm cần kiểm". Kết quả ngày 22/11/2026: S1 đạt, nên `POST /uploads` nhận ảnh từ Mini App như từ mọi client và chưa cần vé tải lên; S6, S7, S8 chưa chạy trên điện thoại.

### AD-25 — Một use case, một giao dịch

- **Binds:** mọi lệnh ghi; FR-20, FR-21, FR-29, FR-30, FR-35, FR-45, FR-64; AD-7, AD-9, AD-10
- **Prevents:** phần ghi của module và phần ghi của lõi commit ở hai giao dịch (Nhiệm vụ sang Submitted mà không có ảnh Minh chứng, hoặc ngược lại); mỗi epic chọn một kiểu mở giao dịch.
- **Rule:**
  1. Use case (trong module hoặc trong tác vụ nền) mở đúng một giao dịch. Không hàm nào bên dưới tự mở giao dịch mới. Ngoại lệ có tên: hai bộ lọc ở AD-27 quy tắc 5 mở giao dịch bằng `TransactionTemplate`; lệnh gửi phản ánh có vị trí nhập tay đọc khóa, đăng ký và đồng ý trước khi mở giao dịch, chỉ đọc (AD-19 quy tắc 7, AD-21 quy tắc 5), và kiểm lại trong giao dịch.
  2. Mọi hàm ghi của `core` đòi phải đang có giao dịch (kiểu lan truyền `MANDATORY`) và báo lỗi nếu không có.
  3. Trong giao dịch, lệnh lifecycle chạy trước (khóa và kiểm), phần ghi vào bảng riêng của module chạy sau. Use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhóm (ghi Xác minh hiện trường, gửi và trả lời Yêu cầu bổ sung, đánh giá) gọi `assertGroupState` của lifecycle trước. `assertGroupState` là một lệnh theo đúng dạng ở AD-7 quy tắc 3 và nhận `(actor, id Nhóm hoặc id Phản ánh, các trạng thái cho phép)`. Sau khi khóa, nó kiểm trạng thái và kiểm người thao tác: `WARD_OFFICER` phải là `ownerOfficer` của Nhóm; `RESIDENT` phải là Người gửi của Phản ánh đó; vai trò khác bị từ chối. Use case chỉ ghi bảng của module nhưng phụ thuộc trạng thái Nhiệm vụ (ghi Mốc đã báo Công ty môi trường, FR-64) gọi `assertTaskState` trước. `assertTaskState` cùng dạng đó và nhận `(actor, id Nhiệm vụ, các trạng thái cho phép)`; trạng thái ở đây là trạng thái Nhiệm vụ. Sau khi khóa, nó kiểm trạng thái và kiểm người thao tác: `TASK_ASSIGNEE` phải là Người nhận của Nhiệm vụ; vai trò khác bị từ chối. Mã lỗi của cả hai lệnh theo AD-4 quy tắc 3. Mỗi use case gọi một trong hai lệnh có một test từ chối với người không phải chủ.
  4. Lời gọi ra dịch vụ ngoài (Zalo, AI, FCM, bản đồ) không nằm trong giao dịch có khóa Nhóm.

### AD-26 — Môi trường, secret và vận hành tối thiểu

- **Binds:** PRD §2.1, §8.1; NFR-9, NFR-11; chot mục 4, quyết định 9, 11
- **Prevents:** dữ liệu thật nằm chung với tài khoản đóng vai của sinh viên; secret nằm trong repo; tác vụ nền hoặc sao lưu ngừng mà không ai biết.
- **Rule:**
  1. Ba môi trường: `local`, `demo`, `pilot` (bảng ở Structural Seed). `local` và `demo` chỉ có dữ liệu mẫu. Dữ liệu thật chỉ có ở `pilot`, là một bản triển khai riêng với DB và kho ảnh riêng.
  2. Ở `pilot`, thành viên nhóm không giữ tài khoản `ADMIN`, `WARD_OFFICER` hay `WARD_LEADER` (PRD §8.1), vì từ 13/11/2026 Admin đọc được dữ liệu toàn phường (AD-4). Tài khoản Admin đầu tiên của `pilot` (AD-16 quy tắc 6) được bàn giao cho cán bộ phường ngay sau khi dựng.
  3. Secret (app secret của Zalo, khóa dịch vụ FCM, khóa HMAC của `/files`, mật khẩu DB, khóa mã hóa sao lưu) chỉ đến từ biến môi trường hoặc file nằm ngoài repo. Repo chỉ có danh sách tên trong `deploy/`. Khóa mã hóa sao lưu do hai người có tên giữ.
  4. `/health` là một controller thường trong `core`; nếu dùng Actuator thì chỉ mở trên cổng nội bộ mà reverse proxy không chuyển tới; endpoint tài liệu của springdoc tắt ngoài `local`. `GET /health` trả trạng thái DB, trạng thái AI Module và lần chạy gần nhất của từng tác vụ nền. Trạng thái tổng thể và HTTP status dựa trên DB; trạng thái AI chỉ là chẩn đoán và được cập nhật bằng probe nền mỗi 10 giây, không gọi AI đồng bộ theo request `/health` (FR-12). Script sao lưu kết thúc với mã lỗi khi hỏng. Một người có tên xem hai thứ này mỗi ngày trong thời gian thí điểm.
  5. Triển khai là một script trong `deploy/`, chạy từ nhánh chính. Migration được chạy thử trên một DB mẫu trước khi chạy ở `pilot`.
  6. Tài khoản nền tảng của `demo` (chốt 27/11/2026, M6): Zalo App, dự án Google Cloud (nay chỉ phục vụ Firebase) và dự án Firebase đứng tên Quân; bốn thành viên còn lại có quyền quản trị trên cả ba. Chỉ Quân giữ quyền thanh toán của Google Cloud. Từ 29/12/2026 có thêm tài khoản VietMap; người đứng tên còn mở (M4). Secret của `demo` lấy từ các tài khoản này. `pilot` dùng Zalo App, dự án Google Cloud, dự án Firebase, tài khoản VietMap, khóa và secret riêng, không dùng chung với `demo`; thành viên nhóm không có quyền quản trị trên tài khoản của `pilot` (quy tắc 2, R3). Chủ tài khoản của `pilot` chốt khi phường duyệt (Deferred).

### AD-27 — Quy tắc Spring và JPA dùng chung

- **Binds:** mọi gói trong `apps/api`; NFR-4, NFR-5; AD-2, AD-3, AD-7, AD-9, AD-13, AD-25
- **Prevents:** mỗi người tự quyết nơi mở giao dịch, lỗi nào thì rollback, và cách đọc bảng của người khác; JPA âm thầm tạo ra nơi ghi thứ hai cho một bảng; năm kiểu thân lỗi; giờ lệch bảy tiếng giữa máy dev và máy chủ.
- **Rule:**
  1. Mỗi bảng có đúng một `@Entity`, nằm trong gói của nơi ghi bảng đó. Tham chiếu tới bảng của nơi khác là cột id, không phải quan hệ JPA.
  2. Gói nào không phải nơi ghi, kể cả `core`, đọc bảng bằng SQL trả về record. Truy vấn đọc của một tiền tố ghép điều kiện phạm vi của `core/scope` (AD-2) và đọc nội dung có thể ẩn qua view của chủ bảng (AD-15).
  3. Không dùng `@SoftDelete`, `@SQLRestriction`, `@Where`, `@Filter`, `@Version`, `cascade = REMOVE`, `orphanRemoval`. Cột ẩn và cột khóa được lọc tường minh trong truy vấn cần lọc.
  4. `@Transactional` thường chỉ đặt trên lớp use case. Hàm ghi của `core` chỉ dùng kiểu `MANDATORY`. Không đặt `@Transactional` trên controller hay trên hàm `@Scheduled`. Không dùng `REQUIRES_NEW`, `noRollbackFor`, sự kiện ứng dụng của Spring, hay `@Async`.
  5. Một bộ lọc của `core/db`, đứng sau bộ lọc phiên, bọc mọi request GET và HEAD, trừ `/files` và `/health`, trong giao dịch chỉ-đọc (AD-3). Hai bộ lọc này chỉ được đăng ký trong chuỗi bảo mật. Bộ lọc phiên ghi thời điểm hoạt động gần nhất trong một giao dịch ngắn của riêng nó, trước đó.
  6. Lỗi nghiệp vụ là exception không kiểm, chung một lớp gốc, và luôn hủy cả use case. Kết quả mà nơi gọi được phép bỏ qua thì trả về bằng giá trị (ví dụ `applyAnalysis` trả "đã áp" hoặc "bỏ qua"). Trường hợp trùng đoán trước được dùng `INSERT … ON CONFLICT DO NOTHING`.
  7. Việc ghi phải còn lại sau khi request thất bại (đếm đăng nhập sai, ghi lần phân tích lỗi, xóa token FCM hỏng) là một use case riêng, commit xong rồi mới trả lỗi.
  8. Một `JsonMapper` trong `core` (camelCase, thời gian ISO-8601 theo UTC, enum theo tên, từ chối trường lạ) dùng cho API, cho client gọi AI Module, cho test fixture và cho cột jsonb. Client gọi Zalo, FCM và bản đồ dùng một bản nới lỏng, bỏ qua trường lạ.
  9. Thời điểm là `Instant` trong entity, DTO và hợp đồng AI; ngày lịch là `LocalDate`. Không dùng `LocalDateTime`, `Date`, `OffsetDateTime` ở các chỗ đó. JVM và kết nối DB chạy theo UTC. `Asia/Ho_Chi_Minh` chỉ xuất hiện trong `core/calendar` và trong lịch chạy của tác vụ.
  10. Chỉ `core/error` viết thân lỗi, cho mọi trường hợp: lỗi nghiệp vụ, lỗi kiểm dữ liệu, lỗi từ bộ lọc bảo mật. `ProblemDetail` và trang `/error` mặc định tắt.
  11. Mọi client gọi ra ngoài có thời hạn kết nối và thời hạn đọc.
  12. Test kiến trúc kiểm các quy tắc 1, 3, 4, 9 và chiều phụ thuộc giữa các gói.

### Bảy việc A1 đến A7 cho app mobile (chot mục 6)

| # | Chốt | Ở đâu |
| --- | --- | --- |
| A1 | Flutter, Dart `[ADOPTED: theo đơn đăng ký, chốt 13/11/2026; thay React Native qua Expo]` | Stack, AD-1 |
| A2 | Android trước `[ADOPTED: quyết định 18]`. Code nghiệp vụ không dùng API chỉ có ở Android, để iOS còn làm được sau | Stack, Deferred |
| A3 | Backend gửi thẳng FCM HTTP v1 tới token FCM gốc của máy. Thông báo trong app là nguồn chính | AD-10 |
| A4 | Chụp bằng camera trong app, không chọn từ thư viện ảnh; lấy GPS lúc chụp; nén về tối đa 2 MB trước khi tải | AD-14 |
| A5 | Hàng đợi gửi lại trên máy, chỉ cho nộp Minh chứng | AD-19 |
| A6 | Tài khoản do Admin tạo; token phiên trong secure storage; đăng nhập sai nền tảng báo lỗi | AD-5 |
| A7 | APK cài tay, build bằng `flutter build apk` trên máy hoặc trong CI; không lên store. Backend từ chối app dưới phiên bản tối thiểu | Stack, AD-1, AD-16 |

## Consistency Conventions

| Concern | Convention |
| --- | --- |
| Tên trong code | Tiếng Anh, theo bảng thuật ngữ bên dưới. Bảng và cột DB dạng `snake_case`, tên bảng số ít; trường JSON dạng `camelCase`. Backend theo quy ước Java: gói chữ thường, lớp `PascalCase`. Web và Mini App đặt tên file dạng `kebab-case`; app mobile theo quy ước Dart, tên file dạng `snake_case`. Controller và DTO đặt tên theo đối tượng dùng, ví dụ `IntakeAdminController`, `OfficerGroupDetailDto`. Tên DTO là duy nhất trong toàn backend, vì tên này thành tên schema trong `openapi.json` |
| Enum | Giá trị `UPPER_SNAKE` tiếng Anh, khai một lần ở backend, tới web và Mini App qua `api-client`, tới app mobile qua client Dart sinh ra (AD-1). Nhóm: `SUBMITTED`, `RECEIVED`, `IN_PROGRESS`, `COMPLETED`, `REJECTED`, `CLOSED`, cộng `MERGED` (AD-7). Nhiệm vụ: `ASSIGNED`, `ACCEPTED`, `DECLINED`, `SUBMITTED`, `APPROVED`, `RETURNED`, `CANCELLED`, `ON_HOLD`. Cờ: `PENDING`, `CONFIRMED`, `REMOVED`, `RESOLVED`. Chế độ Đơn vị: `IN_SYSTEM`, `EXTERNAL`. Vai trò: `RESIDENT`, `WARD_OFFICER`, `TASK_ASSIGNEE`, `WARD_LEADER`, `ADMIN` |
| Id | UUID, do backend sinh lúc tạo. Id của lượt xem và khóa idempotency do client sinh. Không dùng số tăng dần trong URL |
| Thời gian | Lưu `timestamptz`; API trả ISO-8601 theo UTC; client hiển thị theo giờ Việt Nam. Kiểu Java và múi giờ theo AD-27 quy tắc 9. Cộng ngày làm việc chỉ qua `core/calendar` |
| Tọa độ | WGS84, hai số `lat` và `lng` |
| Route | Tài nguyên là danh từ số nhiều. Lệnh đổi trạng thái là `POST` tới `/tiền-tố/tài-nguyên/:id/động-từ`, một route cho một lệnh lifecycle ở mỗi tiền tố được gọi lệnh đó (lệnh dùng chung giữa `/admin` và `/officer`: AD-4 quy tắc 5). Danh sách nhận `page` (bắt đầu từ 1) và `pageSize`, trả `items` và `total` trong một kiểu `PageResult` chung; không trả kiểu `Page` của Spring. Mọi request, trừ `/files` và `/health`, mang `X-Client` và `X-App-Version` |
| Lỗi | Thân lỗi luôn là một kiểu `ApiError`: `code` (một enum), `message` tiếng Việt do server viết, và `fields` khi sai nhập liệu; client hiển thị `message`. 400 nhập liệu sai, 401 chưa đăng nhập, 403 sai vai trò, 404 không có hoặc ngoài phạm vi, 409 sai trạng thái, trùng hoặc lệnh đã cũ, 413 file quá lớn, 426 app quá cũ, 429 quá nhiều lần |
| Kiểm dữ liệu | Đầu vào kiểm ở mép API bằng Bean Validation trên DTO; JSON có trường lạ bị từ chối (AD-27 quy tắc 8). DTO là record khai ở tầng trên cùng của file, không khai lồng trong lớp khác, và không đổi tên trường bằng annotation. Đầu ra chỉ là DTO của tiền tố, nên trường không khai báo không thể lọt ra |
| Ghi dữ liệu | Một use case một giao dịch (AD-25). Mỗi bảng có đúng một nơi ghi (bảng ở Structural Seed), cũng là nơi duy nhất có entity của bảng đó; nơi khác đọc bằng SQL (AD-27). `open-in-view` tắt. Kết nối DB có thời hạn chờ khóa, để lệnh không chờ vô hạn |
| Schema và migration | Flyway là nơi duy nhất đổi schema: file SQL có phiên bản trong `apps/api/src/main/resources/db/migration`, tên dạng `V<yyyyMMddHHmm>__mo_ta.sql` để năm người không trùng số (CI kiểm dạng tên), commit cùng pull request, không sửa sau khi đã vào nhánh chính. Bật `out-of-order` của Flyway, để file có dấu thời gian cũ hơn vẫn chạy khi nhánh của nó được gộp sau. Hibernate chỉ kiểm khớp schema, không tự tạo hay sửa bảng. Trigger và chỉ mục duy nhất một phần viết thẳng bằng SQL. Cột enum là `text` kèm `CHECK`, sửa trong cùng pull request với enum Java. Trước khi triển khai, migration được chạy thử trên một bản sao schema của môi trường đích |
| Giá trị của AI và của người | Lưu ở cột riêng (ví dụ `suggestedPriority` và `finalPriority`). Giá trị suy ra được thì không lưu lần hai |
| Văn bản | Giao diện và thông báo bằng tiếng Việt, dùng đúng thuật ngữ PRD §4. Câu chữ của lỗi và thông báo do server dựng |
| Vỏ của từng client | Mỗi app (`web`, `mini-app`, `mobile`) có một người giữ phần vỏ: lớp gọi HTTP (header, khóa idempotency, xử lý 401 và 426), đăng nhập, danh sách thông báo, hàng đợi gửi lại. Người làm tính năng chỉ thêm màn hình và gọi qua lớp đó. Hàm gọi API sinh ra (orval cho web và Mini App, client Dart cho app mobile) cũng đi qua lớp HTTP này (AD-1). Riêng lời gọi `/uploads` do phần vỏ tự viết, không dùng hàm sinh |
| Trạng thái phía client | Dữ liệu từ server giữ bằng TanStack Query trên web và Mini App, bằng Riverpod trên app mobile `[ASSUMPTION: Riverpod]`; không chép vào store toàn cục. Ba client không dùng chung component giao diện |
| Log | JSON ra stdout, có id request; không ghi dữ liệu cá nhân (AD-22) |
| Test | Máy trạng thái, phân luồng và lịch ngày làm việc là hàm thuần, kiểm bằng bảng test. Mỗi dòng trong ba bảng chuyển ở PRD §4.1 có một test tích hợp. Test tích hợp chạy trên PostgreSQL thật qua Testcontainers, vì khóa dòng và chỉ mục duy nhất một phần không có ở DB nhúng |
| Git và CI | Một nhánh chính và pull request. CI bắt buộc: build và test backend; lint, kiểm kiểu và test của web và Mini App; `flutter analyze` và `flutter test` của app mobile, kèm kiểm client Dart khớp `contracts/openapi.json`; test kiến trúc (AD-27 quy tắc 12; controller chỉ trả DTO; tên DTO duy nhất và không khai lồng; mọi route thuộc một tiền tố); `contracts/openapi.json` khớp với code; test fixture của hợp đồng AI ở cả hai phía; kiểm file ranh giới. File khóa phiên bản của client được commit |

**Thuật ngữ sang tên trong code**

| PRD §4 | Tên trong code |
| --- | --- |
| Phản ánh; Nhóm phản ánh; Đề xuất gom | `Report`; `ReportGroup`; `MergeProposal` |
| Nhiệm vụ; Người nhận; Người đi cùng; Minh chứng | `Task`; `recipient`; `EvidenceCompanion`; `Evidence` |
| Công ty môi trường; Mốc đã báo Công ty môi trường | `envCompany`; `EnvCompanyNotice` |
| Cờ nguy hại; nguồn của Cờ; Kết thúc xử lý nguy hại | `HazardFlag`; `HazardSource`; các trường `closure` của `HazardFlag` |
| Đơn vị xử lý; Đơn vị chủ trì | `Unit`; `isLead` |
| Lĩnh vực; Loại phản ánh; Khu vực | `Domain`; `Category`; `Area` |
| Mức gợi ý; Mức cuối | `suggestedPriority`; `finalPriority` |
| Hạn chót; Hạn đọc | `deadline`; `readDeadline` |
| Cán bộ phụ trách | `ownerOfficer` |
| Gợi ý phân luồng; bộ quy tắc phân luồng | `RoutingSuggestion`; `RoutingRuleSet` |
| Yêu cầu bổ sung | `SupplementRequest` |
| Xác minh hiện trường; Kiểm tra hiện trường | `FieldCheck`; các trường `review` của `Evidence` |

## Stack

Kiểm trên Maven Central, npm, PyPI và tài liệu chính thức ngày 11/11/2026. Các dòng Flutter, `exifr`, `transformers` và `ultralytics` kiểm trên pub.dev, npm, PyPI và kho bản phát hành của Flutter ngày 13/11/2026. Dòng `url_launcher` kiểm trên pub.dev ngày 24/12/2026. Các dòng `maplibre-gl`, `pmtiles`, `@protomaps/basemaps`, `maplibre_gl` và VietMap kiểm trên npm, pub.dev và tài liệu chính thức ngày 29/12/2026. Ghim đúng dòng lớn; số trong ngoặc là bản mới nhất lúc kiểm. Thư viện Java nào Spring Boot đã quản lý phiên bản thì dùng đúng bản đó. Công cụ test và lint của client theo mặc định của khung dựng sẵn.

| Name | Version | Dùng cho |
| --- | --- | --- |
| Java | 25 LTS (25.0.5) | `apps/api`; phải đặt tường minh, vì khung dựng sẵn của Spring mặc định Java 17 |
| Spring Boot | 4.1 (4.1.2) | `apps/api`; kéo theo Spring Framework 7.0, Spring Security 7.1, Jackson 3.1 |
| Spring Data JPA và Hibernate ORM | Theo Boot 4.1 (Hibernate 7.4) | Ghi dữ liệu trong gói của nơi ghi bảng. Việc đọc ở gói khác dùng `JdbcClient` có sẵn của Spring |
| Flyway | 12 (12.4.0, bản Boot 4.1 quản lý) | Migration; cần starter Flyway của Boot và `flyway-database-postgresql`. Bản cộng đồng ghi PostgreSQL 18 là "tương thích, kiểm thử hạn chế" |
| PostgreSQL | 18 (18.6) | Cơ sở dữ liệu |
| Trình điều khiển JDBC của PostgreSQL | 42.7 (42.7.14) | Kết nối DB |
| Maven | 3.10 (3.10.0) | Build backend; Maven 4 chưa phát hành chính thức |
| springdoc-openapi | 3.2 (3.2.0) | Sinh `contracts/openapi.json`; dòng 3 dành cho Boot 4. Bản 3.2.0 còn đọc DTO bằng Jackson 2 trong khi Boot ghi JSON bằng Jackson 3 (rủi ro R1) |
| BouncyCastle `bcprov-jdk18on` | 1.86 | `Argon2PasswordEncoder` của Spring Security cần thư viện này |
| Thumbnailator | 0.4 (0.4.21) | Mã hóa lại ảnh, giữ chiều ảnh, bỏ metadata |
| Firebase Admin Java SDK | 9.11 (9.11.0) | Gửi FCM HTTP v1 |
| JTS `jts-core` | 1.20 (1.20.0) | Gán Khu vực, kiểm ranh giới |
| Bucket4j `bucket4j_jdk17-core` | 8.22 (8.22.0) | Giới hạn tần suất |
| JUnit | 6 (6.0.3, theo Boot 4.1) | Test backend |
| Testcontainers | 2.0 (2.0.5); gói `testcontainers-postgresql` | Test tích hợp trên PostgreSQL thật |
| ArchUnit | 1.5 (1.5.1) | Test kiến trúc |
| Node.js | 26 LTS (26.13.0) | Công cụ build của web và Mini App |
| pnpm | 12 (12.18.0) | Workspace của web, Mini App và `packages/api-client` |
| TypeScript | 6.0 (6.0.3) | Web và Mini App |
| orval | 8 (8.47.0) | Sinh `packages/api-client` từ `contracts/openapi.json` |
| React (web) | 19.3 (19.3.1) | `apps/web` |
| Vite (web) | 8 (8.3.8) | `apps/web` |
| React Router | 8 (8.5.1) | `apps/web` |
| TanStack Query | 5 (5.107.1) | Web và Mini App |
| Ant Design | 6 (6.7.0) | `apps/web` |
| maplibre-gl; pmtiles | 6 (6.23.1); 4 (4.5.0), đều BSD-3-Clause | Bản đồ trên web và Mini App (AD-21). `maplibre-gl` 6 chỉ phát hành dạng ES module; chưa thử với Vite 5.4 của Mini App (S6) |
| @protomaps/basemaps | 5 (5.7.2), BSD-3-Clause | Sinh style lúc chuẩn bị file bản đồ; không đóng vào client |
| exifr | 7 (7.1.3) | Đọc tọa độ EXIF trong Mini App (AD-14 quy tắc 9) |
| zmp-cli | 4 (4.0.7) | Tạo và deploy Mini App |
| zmp-sdk | 2.53 (2.53.4) | API của Zalo trong Mini App |
| zmp-ui | 1.11 (1.11.15-2) | Thành phần giao diện Mini App |
| React (Mini App) | 18.2 | `apps/mini-app`; zmp-ui chưa xác nhận chạy với React 19 |
| Vite (Mini App) | 5.4 | `apps/mini-app`; zmp-vite-plugin 1.1.6 chỉ hỗ trợ Vite 4 và 5 |
| Flutter | 3.50 (3.50.0; Dart 3.14.0) | `apps/mobile`, Android trước |
| firebase_messaging; flutter_secure_storage; camera; geolocator; flutter_image_compress; path_provider | 17 (17.0.1); 11 (11.2.0); 0.12 (0.12.2); 14 (14.1.2); 2.5 (2.5.1); 2.1 (2.1.6) | Đẩy, lưu token, chụp ảnh, GPS, nén ảnh, bản nháp |
| url_launcher | 6.3 (6.3.3), BSD-3-Clause; cần Dart từ 3.11 | Mở màn hình quay số qua `tel:` (FR-64); không cần quyền `CALL_PHONE`. Trên Android 11 trở lên, `canLaunchUrl` trả `false` nếu `AndroidManifest.xml` không khai `<queries>` cho `tel`. Câu hỏi "Đã báo được chưa?" dùng `AppLifecycleState.resumed` có sẵn của Flutter, không thêm gói |
| maplibre_gl | 0.28 (0.28.2); cần Flutter từ 3.44 | Bản đồ trên mobile |
| dio; flutter_riverpod | 5 (5.11.1); 3 (3.5.0) | Lớp HTTP và trạng thái của app mobile `[ASSUMPTION]` |
| Python | 3.14 | `services/ai` |
| FastAPI | 0.162 (0.162.4) | API của AI Module |
| Pydantic | 2 (2.14) | Model request và response của AI Module |
| Uvicorn | 0.54 (0.54.0) | Chạy AI Module |
| PyTorch | 2.15 (2.15.0), bản CPU | Suy luận; có thể đổi sang ONNX Runtime 1.31 |
| transformers | 5 (5.23.0), Apache-2.0 | Chạy CLIP `openai/clip-vit-base-patch32` cho Sàng lọc và Nhãn ảnh |
| ultralytics | 8.4 (8.4.212), AGPL-3.0 | YOLOv8n cho nhận diện loại rác (AD-23) |
| Caddy | 2.11 (2.11.9) | Reverse proxy, HTTPS tự động |
| Docker Compose | 5 (5.7.0) | Triển khai |
| Zalo Graph API | v2.0 | Xác thực danh tính, đổi token |
| VietMap Reverse, Geocode, Place API | v4 | Đổi tọa độ thành địa chỉ, đổi vị trí nhập tay thành tọa độ; gọi từ backend |
| FCM | HTTP v1 | Đẩy tới Android |

## Structural Seed

**Thành phần và triển khai**

```mermaid
flowchart TB
  ZMA[Zalo Mini App: Người dân]
  APK[App mobile Android: Cán bộ phòng ban]
  BR[Trình duyệt: Cán bộ phường, Lãnh đạo, Admin]
  subgraph SRV[Một máy chủ, Docker Compose]
    CADDY[Caddy, cổng 443]
    API[api: Spring Boot, gồm cả jobs]
    AIS[ai: FastAPI]
    PG[(PostgreSQL)]
    VOL[(Kho ảnh trên đĩa)]
    TILES[(File bản đồ của phường: PMTiles, style)]
  end
  BK[(Sao lưu mã hóa ngoài máy chủ, giữ 14 ngày)]
  ZMA -->|/api, Bearer| CADDY
  APK -->|/api, Bearer| CADDY
  BR -->|/ và /api, cookie| CADDY
  CADDY --> API
  CADDY -->|/map| TILES
  API --> PG
  API --> VOL
  API -->|HTTP nội bộ| AIS
  AIS -->|tải ảnh qua URL có chữ ký| API
  API -->|token| ZG[Zalo Graph]
  API -->|payload tối thiểu| FCM[FCM]
  API -->|tọa độ, vị trí nhập tay| MAP[VietMap: Reverse, Geocode, Place]
  PG --> BK
  VOL --> BK
```

| Môi trường | Gồm | Dữ liệu |
| --- | --- | --- |
| `local` | Compose chạy `api`, `ai`, PostgreSQL; web và mobile trỏ về máy dev; Mini App cần HTTPS (điểm kiểm S3) | Dữ liệu mẫu |
| `demo` | Một VPS tại Việt Nam, có tên miền và HTTPS (M3); Mini App bản Development hoặc Testing, chỉ mở được bằng tài khoản Zalo là Developer hoặc Admin của Mini App (chot mục 4); APK cài tay | Dữ liệu mẫu và tài khoản đóng vai. Đây là môi trường cho buổi bảo vệ |
| `pilot` | Một bản triển khai riêng, DB và kho ảnh riêng. Người dân thật chỉ vào được khi Mini App đã phát hành qua OA đã xác thực của phường (quyết định 11) | Dữ liệu thật. Chỉ dựng khi phường duyệt; nằm ngoài phạm vi xây dựng của v1 |

**Gửi phản ánh và phân tích**

```mermaid
sequenceDiagram
  participant M as Mini App
  participant A as Backend
  participant D as PostgreSQL
  participant J as jobs
  participant I as AI Module
  M->>A: POST /uploads (từng ảnh)
  A-->>M: uploadId
  M->>A: POST /resident/reports kèm Idempotency-Key
  A->>D: một giao dịch, lệnh submitReport: Phản ánh, Nhóm SUBMITTED, Gợi ý phân luồng, lịch sử
  A-->>M: 201, không chờ AI
  J->>D: tìm Phản ánh chưa có lần phân tích thành công
  J->>I: POST /v1/analyze (URL ảnh, tập so sánh, ngưỡng, cờ phạm vi)
  I->>A: GET /files/:id có chữ ký
  I-->>J: kết quả thô
  J->>D: một giao dịch: lệnh applyAnalysis (Đề xuất gom, Cờ PENDING, tính lại gợi ý), rồi lưu kết quả
```

**Thực thể lõi** (chỉ tên và quan hệ)

```mermaid
erDiagram
  USER ||--o{ SESSION : "đăng nhập"
  USER ||--o| CREDENTIAL : "mật khẩu"
  USER ||--o{ TASK : "là người nhận"
  USER ||--o{ EVIDENCE_COMPANION : "đi cùng"
  USER ||--o{ DEVICE_TOKEN : "thiết bị"
  USER ||--o{ CONSENT : "đồng ý"
  USER ||--o{ NOTIFICATION : "nhận"
  UNIT ||--o{ USER : "cán bộ phòng ban"
  DOMAIN ||--o{ CATEGORY : "gồm"
  USER ||--o{ REPORT : "gửi"
  CATEGORY ||--o{ REPORT : "loại"
  REPORT_GROUP ||--o{ REPORT : "gồm"
  REPORT ||--o{ IMAGE : "ảnh"
  REPORT ||--o{ AI_ANALYSIS : "các lần phân tích"
  IMAGE ||--o| IMAGE_AI_RESULT : "kết quả theo ảnh"
  REPORT ||--o{ MERGE_PROPOSAL : "được đề xuất gom"
  REPORT_GROUP ||--o{ MERGE_PROPOSAL : "là đích"
  REPORT_GROUP ||--o| HAZARD_FLAG : "cờ"
  HAZARD_FLAG ||--o{ HAZARD_SOURCE : "nguồn"
  HAZARD_FLAG ||--o{ IMAGE : "ảnh nguồn, ảnh kết thúc"
  REPORT_GROUP ||--o{ ROUTING_SUGGESTION : "gợi ý"
  ROUTING_RULE_SET ||--o{ ROUTING_SUGGESTION : "phiên bản dùng"
  REPORT_GROUP ||--o{ TASK : "nhiệm vụ"
  UNIT ||--o{ TASK : "nhận"
  TASK ||--o{ EVIDENCE : "các lần nộp"
  EVIDENCE ||--o{ IMAGE : "ảnh sau, ảnh kiểm tra"
  EVIDENCE ||--o{ EVIDENCE_COMPANION : "người đi cùng"
  TASK ||--o{ ENV_COMPANY_NOTICE : "đã báo Công ty môi trường"
  REPORT_GROUP ||--o{ FIELD_CHECK : "xác minh hiện trường"
  FIELD_CHECK ||--o{ IMAGE : "ảnh"
  REPORT ||--o{ SUPPLEMENT_REQUEST : "yêu cầu bổ sung"
  SUPPLEMENT_REQUEST ||--o{ IMAGE : "ảnh trả lời"
  REPORT ||--o| RATING : "đánh giá"
  REPORT_GROUP ||--o{ HISTORY_EVENT : "lịch sử"
  REPORT ||--o{ HISTORY_EVENT : "bị ảnh hưởng"
```

Ngoài sơ đồ còn có `SETTING`, `VIEW_LOG`, `IDEMPOTENCY_KEY` và `JOB_RUN`. Khu vực không có bảng: mã và tên nằm trong file ranh giới (AD-17).

**Ai ghi bảng nào**

| Bảng | Nơi ghi duy nhất |
| --- | --- |
| `report`, `report_group`, `task`, `merge_proposal`, `hazard_flag`, `hazard_source` | `core/lifecycle` |
| `routing_suggestion` | `core/routing` |
| `history_event` | `core/history` |
| `notification`, `device_token` | `core/notification` |
| `session`, `credential` (mật khẩu, bộ đếm đăng nhập sai, cờ phải đổi mật khẩu) | `core/auth` |
| `image`, kể cả các trường ẩn và xóa | `core/storage` |
| `setting` | `core/settings` |
| `idempotency_key` | `core/idempotency` |
| `job_run` | `jobs` |
| `user` | `modules/accounts` |
| `domain`, `category`, `unit`, `routing_rule_set` | `modules/catalog` |
| `consent` | `modules/submission` |
| `ai_analysis`, `image_ai_result` | `modules/analysis` |
| `field_check`, `supplement_request` | `modules/casework` |
| `evidence`, `evidence_companion` | `modules/acceptance` |
| `rating`, `env_company_notice` | `modules/tracking` |
| `view_log` | `modules/insights` |

**Lệnh của `core/lifecycle`** (tên là giao diện giữa các nhóm nghiệp vụ; dạng chung ở AD-7)

| Nhóm lệnh | Lệnh |
| --- | --- |
| Phản ánh và Nhóm | `submitReport`, `applyAnalysis`, `decideMergeProposal`, `mergeGroups`, `splitReports`, `changeCategory`, `decideFlaggedImage`, `setRepresentative`, `receiveGroup`, `rejectReport`, `setFinalPriority`, `transferOwner`, `closeOutOfJurisdiction`, `revealHidden`, `purgeReport`, `assertGroupState` |
| Nhiệm vụ | `assignTask`, `setLeadTask`, `markTaskRead`, `acceptTask`, `declineTask`, `reviewDecline`, `submitEvidence`, `approveTask`, `returnTask`, `cancelTask`, `changeDeadline`, `recordExternalNotified`, `recordExternalResult`, `markReminderSent`, `assertTaskState` |
| Cờ nguy hại | `raiseHazard`, `confirmHazard`, `removeHazard`, `closeHazard` |

Người sở hữu `core/lifecycle` dựng khung (bảng chuyển và các bước nội bộ ở AD-7 quy tắc 9). Chủ từng epic viết lệnh của epic mình trong `core/lifecycle` và gửi pull request cho người sở hữu duyệt.

**Cây thư mục**

```text
(gốc repo, cạnh _bmad-output/)
  apps/
    api/               # Spring Boot; nằm ngoài workspace pnpm
      src/main/java/(gói gốc)/
        core/          # db, lifecycle, routing, history, notification, auth,
                       # scope, settings, storage, idempotency, calendar, error
        modules/       # accounts, catalog, submission, analysis, intake, casework,
                       # assignment, tasks, acceptance, tracking, insights, hazard
        jobs/          # các tác vụ quét
        integrations/  # zalo, ai, push, map
      src/main/resources/db/migration/   # Flyway
    web/               # Cán bộ phường, Lãnh đạo, Admin
    mini-app/          # Người dân; src/zalo/ chứa mọi lời gọi zmp-sdk
    mobile/            # Cán bộ phòng ban; Flutter, nằm ngoài workspace pnpm;
                       # lib/api/generated sinh từ contracts/openapi.json
  services/
    ai/                # app/ (API), pipelines/, eval/, MODELS.md
  packages/
    api-client/        # kiểu và hàm gọi API sinh từ contracts/openapi.json; không sửa tay;
                       # cho web và Mini App
  contracts/
    openapi.json       # do backend sinh ra, được commit
    ai-fixtures/       # fixture JSON của hợp đồng backend và AI Module
  config/
    boundary.geojson   # ba Khu vực
    seed/              # danh mục, Đơn vị, bộ quy tắc, setting mặc định
  deploy/              # compose, Caddyfile, script triển khai, sao lưu, khôi phục
```

## Capability → Architecture Map

Cột cuối liệt kê mọi AD có nhắc tới FR của dòng đó trong phần Binds.

| Nhóm nghiệp vụ hoặc yêu cầu | Nằm ở | Chịu ràng buộc của |
| --- | --- | --- |
| 1. Tài khoản, danh mục, Đơn vị (FR-1 đến FR-5) | `core/auth`, `modules/accounts`, `modules/catalog`, `integrations/zalo` | AD-1, AD-4, AD-5, AD-6, AD-8, AD-10, AD-16, AD-24 |
| 2. Gửi phản ánh (FR-6 đến FR-8) | `modules/submission`, `core/lifecycle`, `core/storage`, `apps/mini-app` | AD-1, AD-12, AD-14, AD-15, AD-16, AD-17, AD-19, AD-21, AD-24 |
| 3. Phân tích tự động (FR-9 đến FR-12, FR-50, FR-60) | `modules/analysis`, `jobs`, `services/ai` | AD-7, AD-11, AD-12, AD-13, AD-16, AD-23 |
| 4. Duyệt và tiếp nhận (FR-13 đến FR-18) | `modules/intake`, `core/lifecycle` | AD-2, AD-4, AD-7, AD-10, AD-12, AD-14, AD-15, AD-16 |
| 5. Xử lý của Cán bộ phường (FR-19 đến FR-22) | `modules/casework`, `core/lifecycle` | AD-2, AD-4, AD-7, AD-14, AD-19, AD-20, AD-25 |
| 6. Phân công (FR-23, FR-25, FR-43) | `modules/assignment`, `core/lifecycle` | AD-4, AD-7, AD-8, AD-16 |
| 7. Nhận hoặc từ chối Nhiệm vụ (FR-26 đến FR-28, FR-42) | `modules/tasks`, `core/lifecycle`, `apps/mobile` | AD-2, AD-4, AD-7, AD-19, AD-20, AD-21 |
| 8. Nghiệm thu (FR-24, FR-29, FR-30) | `modules/acceptance`, `core/lifecycle` | AD-2, AD-4, AD-7, AD-14, AD-19, AD-25 |
| 9. Theo dõi và thông báo (FR-31 đến FR-35, FR-44, FR-45, FR-61, FR-62, FR-64) | `modules/tracking`, `core/notification`, `core/history`, `core/scope`, `apps/mobile` | AD-2, AD-3, AD-8, AD-9, AD-10, AD-13, AD-15, AD-16, AD-20, AD-25 |
| 10. Bản đồ, dashboard, số liệu (FR-36 đến FR-38) | `modules/insights` | AD-2, AD-3, AD-4, AD-9, AD-15, AD-17, AD-20, AD-21 |
| 11. Tác vụ theo thời gian (FR-39 đến FR-41, FR-63) | `jobs`, `core/lifecycle` | AD-3, AD-4, AD-9, AD-10, AD-13, AD-15, AD-16, AD-17, AD-20 |
| 12. Phân luồng, ngoài thẩm quyền, chất thải nguy hại (FR-51 đến FR-53, FR-55 đến FR-59) | `core/routing`, `modules/hazard`, `modules/catalog`, `core/lifecycle` | AD-2, AD-4, AD-7, AD-8, AD-9, AD-10, AD-13, AD-14, AD-16, AD-18, AD-19 |
| NFR-1 Phản hồi khi gửi | `modules/submission` | AD-12 |
| NFR-2, NFR-9 Thời gian phân tích, ghi log | `modules/analysis`, `jobs` | AD-12, AD-16, AD-26 |
| NFR-3 Quy mô | Một máy chủ, một tiến trình backend | Structural Seed; Deferred |
| NFR-4 Phân quyền | Guard toàn cục, `core/scope`, DTO theo tiền tố | AD-1, AD-2, AD-3, AD-4, AD-27 |
| NFR-5 Bảo mật | `core/auth`, `core/storage`, Caddy | AD-5, AD-14, AD-22, AD-27 |
| NFR-6 Thông báo dự phòng | `core/notification` | AD-10, AD-13 |
| NFR-7 Ngôn ngữ và nền tảng | Ba client; web hiện trường chụp qua `capture` | Stack; A1 đến A7; AD-1, AD-14 |
| NFR-8 AI chạy nội bộ | `services/ai`, biên mạng | AD-10, AD-11, AD-21, AD-22, AD-23 |
| NFR-10 Mạng yếu | Client, `/uploads` | AD-14, AD-19 |
| NFR-11 Sao lưu | `deploy/` | AD-15, AD-26 |

## Deferred

| Việc để sau | Vì sao chờ được | Khi nào xét lại |
| --- | --- | --- |
| Đẩy thông báo tới Người dân qua Zalo OA hoặc ZNS; ánh xạ id của Mini App sang id theo OA | Demo không dùng OA (quyết định 9, 11). Bảng `user` để sẵn cột `zaloOaUserId` trống; nguồn dự kiến là `idByOA` của `getUserInfo` | Khi phường có OA đã xác thực |
| Môi trường `pilot` và việc phát hành Mini App; máy chủ, chi phí và chủ tài khoản của `pilot` | Cần phường duyệt và OA đã xác thực; AD-26 đã chốt cách tách; M3 và M6 mới chốt cho `demo` | Khi phường duyệt |
| iOS | Quyết định 18 | Khi Android xong và còn thời gian |
| PostGIS và chỉ mục không gian | Quy mô ở NFR-3 tính được trong code | Khi số Phản ánh vượt vài chục nghìn |
| Chỉ mục vector cho so ảnh; tính lại dấu vân tay khi đổi model | Tập gửi kèm chịu được khoảng 50 nghìn ảnh; AD-11 đã nêu hệ quả khi đổi model | Khi gần mức đó, hoặc khi đổi model trong thí điểm |
| Kho ảnh kiểu S3; chạy nhiều bản backend | Một máy chủ là đủ; `core/storage` và advisory lock đã để sẵn chỗ | Khi rời một máy chủ |
| SSE hoặc WebSocket cho Cảnh báo đỏ | Web hỏi định kỳ là đủ với 20 cán bộ | Khi cần trễ dưới vài giây |
| Kênh Cảnh báo đỏ ngoài web | PRD §14 câu 26, chờ phường | Sau buổi làm việc với phường |
| Chuyển đích gửi FCM từ token sang Firebase Installation ID | Token vẫn được hỗ trợ và chưa có ngày gỡ; v1 kết thúc ngày 30/04/2027; AD-10 quy tắc 6 đã ghi lựa chọn | Khi Firebase công bố ngày gỡ, hoặc khi nâng dòng lớn của `firebase-admin` hay `firebase_messaging` |
| Ảnh thu nhỏ | Ảnh đã nén về 2 MB | Khi Hàng chờ tải chậm |
| Xóa hoặc ẩn danh Phản ánh không bị từ chối khi hết thời hạn lưu; Người dân rút đồng ý hoặc xóa tài khoản | PRD §14 câu 10, 11 chưa có quy tắc. Số tháng giữ đã là setting; AD-8 đã chốt không xóa cứng | Trước khi dựng `pilot` |
| Làm mờ mặt người và biển số | Quyết định 21 | Sau v1 |
| Giám sát và cảnh báo tự động; xoay vòng secret; kế hoạch sau 04/2027 | AD-26 đã có mức tối thiểu; phần còn lại theo PRD §14 câu 12 | Khi phường duyệt |
| Ngưỡng, dataset, cấu tạo của dấu vân tay ảnh | Thuộc phần nghiên cứu ở PRD §6; model đã chốt ở AD-23, hợp đồng ở AD-11 | Trước khi huấn luyện |
| Danh sách giấy phép được phép và bước quét giấy phép phụ thuộc trong CI; xác nhận lại giấy phép của `zmp-sdk`, `zmp-ui`, JTS | AD-23 quy tắc 2, 3 đã chốt điều kiện tương thích AGPL-3.0; Stack hiện chưa thấy xung đột | Trước Epic 3, hoặc khi thêm phụ thuộc có giấy phép lạ |
| Tên cột, tham số lọc và sắp xếp của từng danh sách, từng schema | Code và `contracts/openapi.json` là nguồn đúng; dạng route và lỗi đã chốt ở Conventions | Trong từng story |

## Điểm còn mở

**Cần nhóm chốt trước sprint đầu**

| # | Câu hỏi | Mặc định đang dùng |
| --- | --- | --- |
| M1 | Đã chốt ngày 11/11/2026: backend dùng Java Spring Boot. Còn hai lựa chọn bên trong: công cụ build, và tầng truy cập dữ liệu | `[ASSUMPTION]` Maven và Spring Data JPA. Đổi sang Gradle chỉ đổi Stack. Đổi JPA sang jOOQ thì phải viết lại AD-27 quy tắc 1 đến 3 và bỏ R8 |
| M2 | Ai sở hữu `core/` (trước hết là `core/lifecycle`), ai giữ khung của `jobs/`, và ai giữ phần vỏ của từng client. Cả 12 nhóm nghiệp vụ phụ thuộc `core/`, nên nó phải có khung trước các sprint tính năng | `[ASSUMPTION]` Trưởng nhóm sinh viên sở hữu `core/lifecycle`, vì đang giữ các nhóm nghiệp vụ 4, 5, 8. Phần còn lại chưa phân |
| M3 | Máy chủ đặt ở đâu, cấu hình nào, tên miền nào; có đặt tại Việt Nam không; ai có quyền vào máy chủ; ai xem `health` và sao lưu mỗi ngày; hai người nào giữ khóa sao lưu | Đã chốt một phần ngày 27/11/2026: `demo` chạy trên một VPS tại Việt Nam, suy luận bằng CPU. Còn mở: nhà cung cấp, cấu hình, tên miền, người xem `health` và sao lưu, hai người giữ khóa sao lưu. Máy chủ của `pilot` theo PRD §14 câu 12 |
| M4 | Bản đồ dùng MapLibre với dữ liệu tự host; đổi địa chỉ và vị trí nhập tay dùng VietMap (chốt 29/12/2026, thay quyết định ngày 13/11 và 27/11). Còn mở: (a) VietMap có cho lưu địa chỉ, và tọa độ đổi từ vị trí nhập tay, vào Phản ánh và hiện nó cạnh bản đồ khác không, các trang công khai đã đọc không nói; (b) 60.000 transaction miễn phí là một lần hay mỗi tháng, có hết hạn không; (c) ai đứng tên tài khoản VietMap | Chưa chốt ba điểm (a), (b), (c). Cần trước Story 2.4, là story đầu tiên gọi VietMap. Nếu VietMap không cho lưu địa chỉ, AD-21 quy tắc 4 đổi thành chỉ lưu tọa độ và hiện Khu vực lấy từ file ranh giới. Nếu không cho lưu cả tọa độ đổi được, nguồn `TEXT` không dùng được và phải chốt lại quyết định 64 |
| M5 | Mã nguồn WRMS công bố hay giữ kín. Từ 13/11/2026 đơn đăng ký chốt YOLOv8n (AGPL-3.0), nên câu này thành: công bố theo AGPL-3.0, hay mua giấy phép Enterprise của Ultralytics | Nhóm chốt ngày 27/11/2026: mã trên nhánh `main` công bố theo AGPL-3.0, không mua giấy phép Enterprise (AD-23 quy tắc 2). Không cần văn bản xác nhận riêng (người dùng chốt 27/11/2026); `MODELS.md` ghi quyết định trước khi huấn luyện (Story 3.2) |
| M6 | Tài khoản Firebase, Google Cloud và Zalo App đứng tên ai (tài khoản VietMap: xem M4) | Đã chốt cho `demo` ngày 27/11/2026: cả ba đứng tên Quân, bốn thành viên còn lại có quyền quản trị, cả nhóm cùng chịu trách nhiệm (AD-26 quy tắc 6). Chủ tài khoản của `pilot` chốt khi phường duyệt; liên quan câu 12 trong file chốt |
| M7 | Người dân không có thông báo đẩy ở v1, chỉ có danh sách trong Mini App. PRD §4 và FR-32 đã sửa cho khớp ngày 16/11/2026: Notification Service chỉ đẩy tới điện thoại Cán bộ phòng ban, Người gửi nhận thông báo trong danh sách của Mini App (quyết định 9). Đẩy tới Người dân qua Zalo OA là hướng mở rộng sau | Theo quyết định 9. SM-4 có thể thấp vì lý do này |
| M8 | Token phiên là chuỗi mờ có phiên ở server, không phải JWT tự chứa như chữ ở chot mục 4 | Theo AD-5, vì FR-2 đòi khóa tài khoản có hiệu lực ngay |
| M9 | Nội dung đồng ý ở FR-8 có nêu rằng bản sao lưu còn giữ dữ liệu tối đa 14 ngày sau mốc 90 ngày không | Chưa nêu. Đây là việc sửa PRD, ngoài phạm vi tài liệu này |
| M10 | AI Module chạy trên CPU có đạt NFR-2 (95% trong 2 phút) không | Chưa đo. Người sở hữu nhóm nghiệp vụ 3 đo với model dự kiến |
| M11 | NFR-5 viết "đường dẫn có kiểm tra quyền". AD-14 kiểm quyền lúc cấp URL, rồi URL có chữ ký và hạn ngắn tự nó là quyền | `[ASSUMPTION]` Cách hiểu này được chấp nhận, vì thẻ ảnh trong Mini App không gửi được header. Hạn mặc định của URL là setting |
| M12 | Admin đọc được dữ liệu toàn phường và cấp được tài khoản (AD-4). Về kỹ thuật không gì ngăn Admin tự tạo tài khoản Cán bộ phường rồi dùng nó để giao việc và nghiệm thu; AD-4 quy tắc 4 chỉ làm việc đó lộ ra. Phường có muốn tách người quản trị kỹ thuật khỏi người duyệt không: PRD §14, câu 46 | Chấp nhận, kèm quy tắc 2 của AD-26 |
| M13 | Đã chốt ngày 22/11/2026: thông báo của Cán bộ phường khi Admin chuyển quyền phụ trách (`transferOwner`) | Phần "Cần xử lý" là truy vấn theo `ownerOfficer` hiện tại; danh sách thông báo lọc theo người nhận; `transferOwner` báo cả chủ cũ và chủ mới (AD-10 quy tắc 7; chot quyết định 43) |
| M14 | Đã chốt ngày 22/11/2026: `POST /resident/phone` nhận số điện thoại tự nhập khi nào | Theo cấu hình triển khai: `ZALO` (mặc định) hoặc `SELF_ENTRY`, mỗi môi trường một phương án; `demo` dùng `ZALO` (AD-6 quy tắc 4; chot quyết định 44). Quyền `getPhoneNumber` và `getLocation` cho Người dân thật vẫn chờ Zalo xét duyệt |
| M15 | Đã chốt ngày 22/11/2026: đích gửi FCM | Giữ token ở v1; việc chuyển sang Firebase Installation ID nằm ở Deferred (AD-10 quy tắc 6; chot quyết định 45). Nguồn tra ngày 22/11/2026: tài liệu FCM HTTP v1 và ghi chú phát hành `firebase-admin` 9.10.0 ghi `token` lỗi thời; changelog `firebase_messaging` 17.0.0 chỉ ghi thêm API FID |
| M16 | Ba giả định ngày 22/11/2026 còn chờ nhóm xác nhận. Ở AD-4: route của lệnh dùng chung đặt ở `modules/intake` (`changeCategory`) và `modules/hazard` (bốn lệnh còn lại); Cán bộ phường không đổi Phản ánh đại diện, và Admin chỉ đổi khi Nhóm ở `SUBMITTED`. Ở AD-7 quy tắc 4: `settleGroup` chèn thông báo "trạng thái phản ánh đổi" | `[ASSUMPTION]` như ghi ở AD-4 quy tắc 5, bảng "Lệnh theo vai trò" và AD-7 quy tắc 4 |

**Chờ phường; giá trị mặc định đã nằm trong cấu hình (AD-16)**

| PRD §14 | Nội dung | Nếu câu trả lời khác thì đổi ở đâu |
| --- | --- | --- |
| Câu 24 | Trung tâm Cung ứng có ra hiện trường không; Trạm Y tế và Công an có dùng hệ thống không; khung giờ đêm | Bộ quy tắc, chế độ của Đơn vị, setting |
| Câu 29, 33 | Hạn chót mặc định; Hạn đọc và cách tính giờ; có cần hạn trả lời công dân không | Setting; thêm một tác vụ quét nếu cần hạn mới |
| Câu 26 | Cảnh báo đỏ có cần kênh ngoài web không | Thêm một kênh giao trong `jobs` (Deferred) |
| Câu 16 | Cách đóng một Nhóm đã Received mà không cần xử lý | Thêm một dòng vào bảng chuyển của `core/lifecycle` |
| Câu 4, 46, 47 | Một người giữ hai vai trò; Admin có tách khỏi quản trị kỹ thuật không; Admin chọn Cán bộ phường theo tiêu chí nào. Câu 5 đã chốt ngày 13/11/2026: Admin chia | Mô hình một vai trò mỗi tài khoản ở AD-5; AD-4; `ownerOfficer` và quy tắc 8 của AD-2 |
| Câu 32 | "Người phụ trách" là ai; có cần câu trả lời bằng chữ cho công dân không | AD-20. Hiện Mốc đã trả lời công dân do hệ thống tự ghi, theo giả định của PRD ở FR-62 |
| Câu 10, 11 | Thời hạn lưu; ảnh thật có dùng cho huấn luyện không; rút đồng ý | Setting; giả định ở AD-15; Deferred |

**Chờ GVHD:** hướng mặc định ở PRD §2.1 (câu 15); căn cứ của mốc 90 ngày (câu 22); phạm vi AI theo Lĩnh vực (câu 30). Không câu nào đổi cấu trúc ở tài liệu này.

## Rủi ro và điểm cần kiểm

Spike Zalo (Epic 0): story 0.1 và 0.2 chạy ngày 22/11/2026 trên một máy iPhone 13 (iOS 18.7), bản Development; story 0.3 mới chạy trên máy dev và deploy được bản Development, chưa chạy trên điện thoại. Chưa có quan sát trên Android. Kết quả đầy đủ ở `spikes/zalo-login/KET-QUA.md`. S6, S7, S8 chưa chạy trên điện thoại và tài liệu này không giả định kết quả của chúng. Phạm vi sửa của từng phương án dự phòng ghi ở cột cuối.

| # | Điểm cần kiểm | Kết quả ngày 22/11/2026 | Việc còn lại, hoặc nếu không đạt |
| --- | --- | --- | --- |
| S0 | Đăng nhập: `getAccessToken` trên bản Development, rồi backend gọi `/v2.0/me` và nhận `id` | Đạt. Lần đầu SDK báo "Zalo app has not been activated"; sau khi kích hoạt Zalo App, Graph trả `id` | Không còn việc. Điều kiện kích hoạt ghi ở AD-6 quy tắc 5 |
| S1 | Tải ảnh từ `chooseImage` lên `/uploads` bằng `fetch` và `FormData`, kèm header `Authorization` | Đạt. `chooseImage` trả blob URL cùng origin; backend nhận header và phần `file`. Ảnh album có thể là PNG và nặng hơn 7 MB | Phương án `openMediaPicker` với `serverUploadUrl` cũng chạy, nhưng Zalo không gửi `Authorization`, gửi `application/octet-stream` và vẫn nén ảnh. Chỉ dùng nếu đường chính hỏng trên Android; khi đó `/uploads` nhận thêm một vé tải lên dùng một lần trong URL. Sửa trong `src/zalo` và `/uploads` |
| S2 | `getPhoneNumber` và `getLocation` trên bản Development | Đạt với tài khoản Developer: backend đổi token qua `/v2.0/me/info` (cần `access_token`, `code`, `secret_key`) và nhận số điện thoại, tọa độ dạng chuỗi. Xét duyệt quyền cho Người dân thật chưa chạy: Zalo chỉ xét quyền cùng một phiên bản gửi xét duyệt, và Mini App chưa xác thực chủ sở hữu nên chưa gửi được | `demo` không cần phương án dự phòng. Với Người dân thật: phương án do cấu hình triển khai chọn (AD-6 quy tắc 4), chờ Zalo xét duyệt quyền. Phương án dự phòng là số điện thoại tự nhập, chưa xác minh (FR-1), và vị trí lấy bằng ghim trên bản đồ (FR-7); sửa trong `src/zalo` và `POST /resident/phone` |
| S3 | Điện thoại gọi được backend trên máy dev | Đạt qua tunnel HTTPS (ngrok). IP LAN chưa thử | Không đổi code |
| S4 | `appsecret_proof` khi gọi `/v2.0/me`: công thức, đặt ở header hay tham số, có bắt buộc không | Graph nhận cả ba biến thể (proof ở header, proof ở tham số, không có proof) và trả cùng `id`: proof không bắt buộc với Zalo App đang dùng. Công thức chưa được Graph kiểm lần nào | Backend vẫn gửi proof (AD-6 quy tắc 1). Chạy lại một lần với proof sai để biết Graph có kiểm không. Sửa trong `integrations/zalo` |
| S5 | Origin thật mà webview gửi; có phải khai tên miền API ở trang quản lý không | Origin là `https://h5.zdn.vn` (iOS). Câu hỏi về khai tên miền API chưa được ghi nhận | Danh sách CORS trong cấu hình triển khai (AD-22 quy tắc 2). Kiểm lại trên Android |
| S6 | `maplibre-gl` đọc file PMTiles từ máy chủ `demo` và vẽ được trong webview của Mini App: có WebGL, Web Worker chạy được, request `Range` từ origin `https://h5.zdn.vn` được nhận; gói app dưới 10 MB và mỗi file dưới 3 MB | Chưa chạy trên điện thoại. Bản kiểm cũ với Google Maps không chạy nữa (29/12/2026) | Mini App dùng Leaflet 1.9.4 cùng `protomaps-leaflet` 5.1.0, đọc chính file PMTiles đó và không cần WebGL. Đây là ngoại lệ của AD-21 quy tắc 1; chỉ sửa trong `apps/mini-app`. Phương án này cũng chưa thử |
| S7 | `zmp-cli` chạy trong workspace pnpm; `app-config.json` phải ở gốc dự án Mini App; React 18 cùng repo với React 19 | Chưa chạy trên điện thoại. Trên máy dev: cài, build và `zmp start` chạy được trong workspace với pnpm 10.32.1; chưa thử pnpm 12, và chưa thử Mini App phụ thuộc một gói `workspace:*` | Đưa `apps/mini-app` ra ngoài workspace. Mini App tự sinh kiểu từ `contracts/openapi.json` của cùng commit, không dùng gói `api-client` chung. Tiêu chí đạt gồm cả hai điều chưa thử đó |
| S8 | Bản nháp phản ánh sống qua lần khởi động lại app | Chưa chạy trên điện thoại. Trình giả lập của `zmp start` không hỗ trợ `nativeStorage` (lỗi -1404), nên chỉ kiểm được trên máy thật | Nháp chỉ giữ chữ, vị trí và `uploadId`; ảnh chưa tải lên thì Người dân chọn lại |
| S9 | `id` Zalo của một người có đổi theo thời gian không | Không kiểm được bằng spike | Không kiểm được bằng spike. Nếu đổi, Người dân mất liên kết với phản ánh cũ |
| S10 | Ảnh Người dân chọn bằng `chooseImage` còn tọa độ EXIF khi Mini App đọc file | Đạt với ảnh chọn từ album có vị trí. Ảnh chụp ngay trong `chooseImage` và ảnh PNG không có tọa độ EXIF | Nhánh EXIF của FR-7 chỉ có dữ liệu với ảnh album; trường hợp còn lại Mini App dùng GPS và ghim. Không đổi backend |

| # | Rủi ro khác | Cách xử lý |
| --- | --- | --- |
| R1 | Spring Boot 4 khác Boot 3 ở nhiều chỗ mà hướng dẫn cũ chưa theo kịp: Jackson 3 đổi tên gói, starter tách theo mô-đun, annotation test đổi. Bốn điểm chưa xác nhận được trên tài liệu: springdoc 3.2.0 đọc DTO bằng Jackson 2 nên tên trường trong `openapi.json` có thể lệch JSON thật; Flyway bản cộng đồng với PostgreSQL 18; Firebase Admin SDK trên Java 25; Thumbnailator có bỏ hết metadata khi mã hóa lại không. Boot 4.2 đang ở bản RC | Điều kiện xong của sprint đầu là khung `apps/api` chạy được bảy việc: một test có khóa dòng; một chỉ mục duy nhất một phần tạo bằng Flyway; một GET cố ghi DB và bị từ chối; test kiến trúc; sinh `openapi.json` rồi sinh `api-client`, kèm một test so tên trường của JSON thật với `openapi.json`; mã hóa lại một ảnh bị xoay và kiểm metadata đã mất; gửi thử một thông báo FCM. Ở lại Boot 4.1 trong suốt v1 |
| R2 | Bản Development của Mini App giới hạn 300 lượt deploy mỗi tháng, bản Testing 60 lượt. `maplibre_gl` 0.28 và `camera` 0.12 đòi Flutter từ 3.44, nên app mobile phải theo bản Flutter mới | Không deploy Mini App tự động theo từng commit. Ghim bản Flutter trong repo và build APK bằng đúng bản đó |
| R3 | Kiểm quyền ở NFR-4 chỉ có ở tầng ứng dụng. Người có quyền vào máy chủ đọc được DB và kho ảnh | Giới hạn người có quyền vào máy chủ `pilot`; ghi rõ khi trả lời M3 |
| R4 | Thời điểm và vị trí của ảnh "chụp trực tiếp" do client khai | PRD NFR-7 đã chấp nhận mức chống ảnh cũ thấp trên web. Backend ghi thêm thời điểm nhận |
| R5 | `core/lifecycle` là điểm nghẽn: bảy trong mười hai epic viết lệnh vào đó | Dựng khung và danh sách lệnh trong sprint đầu; chủ epic tự viết lệnh của mình (Structural Seed) |
| R6 | UrbanDumpSight mới chỉ thấy bài báo, chưa thấy link tải hay giấy phép. Giấy phép từng ảnh của TACO chưa rõ | Người sở hữu nhóm nghiệp vụ 3 kiểm trước khi huấn luyện; ghi vào `MODELS.md` |
| R7 | Theo FR-12, phân tích chỉ được thử lại khi Nhóm còn Submitted. Nhóm được tiếp nhận trong lúc AI Module lỗi sẽ không có phát hiện chất thải nguy hại tự động | Nhãn "chưa phân tích" nhắc Admin tự xem ảnh và gắn Cờ tay khi duyệt (FR-12, FR-51). Nêu lại với chủ PRD vì PRD §8.2 coi bỏ sót là phía kém an toàn |
| R8 | JPA tự ghi mọi entity bị sửa trong giao dịch. Một module cầm được entity của lifecycle thì sửa được bảng đó mà không cần gọi repository | Entity không rời gói của nơi ghi (Conventions, dòng "Ghi dữ liệu"); test kiến trúc kiểm điều này |
| R9 | Backend Java, web và Mini App TypeScript, app mobile Dart, AI Python: bốn ngôn ngữ cho năm người. Người làm fullstack một epic có phần mobile phải viết ba ngôn ngữ, và app mobile không dùng chung mã với web | Kiểu của web và Mini App, và client Dart của app mobile, đều sinh từ `openapi.json` (AD-1); CI báo khi file này lệch code |
| R10 | YOLOv8n theo AGPL-3.0 (AD-23). Giữ kín mã mà không mua giấy phép là vi phạm giấy phép; mục tiêu "phường dùng thật" ở PRD §1 làm việc này thành vấn đề thật, không chỉ là chuyện của đồ án | M5 đã chốt ngày 27/11/2026: công bố cả repo theo AGPL-3.0 (AD-23 quy tắc 2); không cần văn bản xác nhận riêng (người dùng chốt 27/11/2026). Cô lập `ultralytics` trong `services/ai/pipelines` để đổi model chỉ sửa một chỗ |
| R11 | VietMap giới hạn số lượt gọi mỗi ngày cho từng API (tài khoản thử: 500 lượt, theo trang giới hạn sử dụng; trang chủ ghi 1.500) và tính 50đ mỗi transaction khi hết phần miễn phí; hết hạn mức thì API trả 423 | Mỗi Phản ánh gọi một lần, hoặc hai lần khi vị trí nhập tay. Với tọa độ, lỗi hay hết hạn mức thì để trống địa chỉ (AD-21 quy tắc 4). Với vị trí nhập tay thì lệnh gửi bị từ chối và Người dân được gợi ý thả ghim (AD-21 quy tắc 5). Backend ghi log cảnh báo khi gặp 401 hoặc 423, không kèm URL. Người giữ tài khoản theo dõi hạn mức trên Console của VietMap |
