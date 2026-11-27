# Sprint Change Proposal — 27/11/2026

- **Dự án:** WRMS (DATN); tên trong các báo cáo đồ án là CFRMS
- **Người yêu cầu:** quan
- **Chế độ làm việc:** Batch; mọi đề xuất ở mục 4 được duyệt một lần
- **Phạm vi thay đổi:** Minor (thêm và sửa tiêu chí của story đã có; không thêm, bớt hay đổi thứ tự epic và story)
- **Trạng thái:** đã duyệt cả bản và đã áp dụng ngày 27/11/2026 trên nhánh `develop` (chưa commit); Jira chưa cập nhật

## 1. Tóm tắt vấn đề

Ngày 27/11/2026 người dùng chốt bốn điểm mở của kiến trúc, và spine (`ARCHITECTURE-SPINE.md`) đã sửa theo, qua một lượt kiểm độc lập (`architecture/architecture-DATN-2026-11-11/reviews/review-2026-11-27-update.md`):

- **M3:** `demo` chạy trên một VPS tại Việt Nam. Còn mở: nhà cung cấp, cấu hình, tên miền, hai người giữ khóa sao lưu.
- **M4:** tài khoản thanh toán Google Cloud đứng tên Quân; Quân trả phần vượt hạn mức. Điều khoản lưu địa chỉ còn mở.
- **M5 (AD-23 quy tắc 2):** mã trên nhánh `main` công bố theo AGPL-3.0, không mua giấy phép Enterprise. Từ bản triển khai đầu tiên có `ultralytics`, `main` phải công khai; mọi bản triển khai, APK và Mini App dựng từ commit đã có trên `main` công khai; `GET /config` trả địa chỉ mã nguồn và commit; ba client hiện liên kết tới mã nguồn (AGPL-3.0 mục 13). Chờ GVHD và cả năm thành viên xác nhận bằng văn bản trước khi huấn luyện.
- **M6 (AD-26 quy tắc 6):** Zalo App, Google Cloud, Firebase của `demo` đứng tên Quân; bốn người còn lại có quyền quản trị; chỉ Quân giữ quyền thanh toán và đặt ngân sách, cảnh báo chi phí. `pilot` dùng tài khoản và secret riêng.
- **Deferred mới:** danh sách giấy phép được phép và bước quét giấy phép trong CI, xét lại trước Epic 3.

`epics.md` viết trước các quyết định này nên: (1) chưa story nào mang `LICENSE`, `sourceUrl`/`commit` trong `/config`, liên kết mã nguồn ở ba client, hay ràng buộc commit công khai khi triển khai; (2) Story 3.2 và vài chỗ khác còn ghi M3 đến M6 là "chưa chốt".

**Bằng chứng:** diff của `ARCHITECTURE-SPINE.md` và `.memlog.md` ngày 27/11/2026 (chưa commit); `epics.md` dòng 313–315, 446, 517, Story 0.16 tiêu chí đầu, Story 3.2 tiêu chí "Given M5 chưa chốt".

## 2. Phân tích tác động

### Epic và story

| Epic | Story | Tác động |
| --- | --- | --- |
| Epic 0 | 0.5 | Thêm kiểm file `LICENSE` |
| Epic 0 | 0.9 | Phép chiếu `/config` thêm `sourceUrl`, `commit` |
| Epic 0 | 0.12, 0.13, 0.14 | Vỏ của ba client hiện liên kết mã nguồn |
| Epic 0 | 0.16 | Máy chủ là VPS tại Việt Nam; triển khai chỉ từ commit trên `main`; ghi tài khoản nền tảng và ngân sách |
| Epic 3 | 3.2 | M5 đã có quyết định của nhóm; còn chờ văn bản của GVHD và cả năm thành viên; thêm danh sách giấy phép và bước quét trong CI |
| Epic 3 | 3.5 | Không đổi: điều kiện "M5 đã chốt và ghi trong `MODELS.md`" vẫn đúng |
| (chung) | Requirements Inventory, ghi chú Epic 3, bảng đợt | Cập nhật trạng thái M3 đến M6 |

Không epic nào bị bỏ, không cần epic mới, thứ tự đợt giữ nguyên. Story 0.1, 0.2, 0.3, 0.11 ghi "Cần M6": nay M6 đã chốt cho `demo`, các dòng đó vẫn đúng, không sửa.

### Tài liệu khác

- **PRD:** §6 (gạch về YOLOv8n) và §14 câu 34 còn ghi là phải chọn; đề xuất chuyển câu 34 sang §14.1.
- **Kiến trúc:** đã sửa trước đề xuất này; không sửa thêm.
- **UX:** ba spine chưa có mục "Giới thiệu" chứa liên kết mã nguồn. Các file UX đang có thay đổi chưa commit của người dùng, nên đề xuất này không sửa UX; ghi thành việc theo sau (mục 5).
- **File chốt:** `chot-2026-10-29.md` chưa có các quyết định ngày 27/11/2026.
- **Bản dịch:** `translations/epics.en.md` cần sửa theo các đề xuất story.

### Kỹ thuật

- Backend: thêm hai trường vào phép chiếu `/config`; `commit` ghi lúc build.
- Ba client: một mục "Giới thiệu" đọc `/config`. Mini App mở liên kết ngoài qua `zmp-sdk`, nên lời gọi nằm trong `apps/mini-app/src/zalo` (AD-24).
- `deploy/`: script triển khai kiểm commit có trên `origin/main`; khi `services/ai` có `ultralytics`, kiểm repo đã công khai.
- CI: kiểm `LICENSE`; sau đó bước quét giấy phép phụ thuộc (Story 3.2).

### Kết quả checklist

| Mục | Kết quả |
| --- | --- |
| 1.1 đến 1.3 Nguyên nhân và bằng chứng | Xong; trigger là thay đổi spine, không phải một story |
| 2.1 đến 2.5 Tác động lên epic | Xong; không đổi cấu trúc epic |
| 3.1 PRD | Cần sửa một chỗ (đề xuất 8) |
| 3.2 Kiến trúc | Đã sửa trước; không áp dụng thêm |
| 3.3 UX | Cần theo sau (mục 5); không sửa trong đề xuất này |
| 3.4 Tài liệu khác | File chốt, bản dịch, Jira |
| 4.1 Sửa trực tiếp | Khả thi; công ít, rủi ro thấp |
| 4.2 Rollback | Không cần; chưa có code của các story bị chạm (0.5 trở đi đều backlog) |
| 4.3 Xét lại MVP | Không cần |
| 4.4 Hướng chọn | Sửa trực tiếp |

## 3. Hướng xử lý đề xuất

**Sửa trực tiếp** tiêu chí của bảy story (0.5, 0.9, 0.12, 0.13, 0.14, 0.16, 3.2), bốn chỗ ghi trạng thái M3 đến M6 trong `epics.md`, một chỗ trong PRD, thêm mục 12 vào file chốt và sửa bản dịch.

- **Công:** khoảng nửa ngày sửa tài liệu. Phần code thêm vào Epic 0 nhỏ: hai trường cấu hình, một mục "Giới thiệu" mỗi client, hai bước kiểm trong CI và script triển khai.
- **Rủi ro:** thấp. Rủi ro còn lại nằm ngoài epics: GVHD không đồng ý AGPL (chưa có phương án, M5).
- **Lịch:** không đổi lịch sprint đề xuất.

## 4. Đề xuất sửa chi tiết

### Story

**Đề xuất 1 — Story 0.5: Test kiến trúc và CI của backend**

Thêm trước tiêu chí "Given một pull request vào nhánh chính":

```
NEW:
**Given** gốc repo
**When** CI chạy
**Then** CI thất bại nếu thiếu file `LICENSE` chứa văn bản AGPL-3.0 (AD-23 quy tắc 2)
```

Dòng "Yêu cầu" thêm `AD-23 (quy tắc 2)`.

Lý do: spine đòi `LICENSE` có trước khi huấn luyện; đặt ở CI của sprint đầu thì không ai quên, và chi phí gần như bằng không.

**Đề xuất 2 — Story 0.9: Cấu hình, dữ liệu mặc định, lịch làm việc và file ranh giới**

Thêm sau tiêu chí "Given một client đã đăng nhập / When gọi `GET /api/v1/config`":

```
NEW:
**Given** backend được build từ một commit, và cấu hình triển khai có địa chỉ mã nguồn
**When** client của bất kỳ vai trò nào gọi `GET /api/v1/config`
**Then** phép chiếu có `sourceUrl` (lấy từ cấu hình triển khai) và `commit` (ghi lúc build)
**And** ở mọi môi trường trừ `local`, thiếu địa chỉ mã nguồn trong cấu hình thì backend không khởi động
```

Dòng "Yêu cầu" thêm `AD-23 (quy tắc 2)`.

Lý do: AGPL-3.0 mục 13 đòi người dùng qua mạng có đường tới mã nguồn của bản đang chạy; spine giao việc này cho `/config`.

**Đề xuất 3 — Story 0.12, 0.13, 0.14: vỏ của ba client**

Thêm vào mỗi story:

```
NEW:
**Given** phép chiếu `/config` có `sourceUrl` và `commit`
**When** người dùng mở mục "Giới thiệu" của vỏ
**Then** thấy liên kết "Mã nguồn (AGPL-3.0)" mở `sourceUrl`, kèm mã commit đang chạy
**And** liên kết và commit đọc từ `/config`, không viết cứng trong client
```

Riêng Story 0.13 thêm: `**And** lời gọi mở liên kết ngoài nằm trong apps/mini-app/src/zalo` (AD-24). Dòng "Yêu cầu" của ba story thêm `AD-23 (quy tắc 2)` và `Story 0.9 (sourceUrl, commit)` vào phần "Cần".

Lý do: spine đòi cả ba client hiện liên kết. Đặt trong vỏ để không story tính năng nào phải lo. Vị trí và câu chữ của mục "Giới thiệu" trên màn hình do UX chốt (mục 5).

**Đề xuất 4 — Story 0.16: Môi trường demo, triển khai và sao lưu**

```
OLD:
**Given** một máy chủ và một tên miền đã chốt theo M3

NEW:
**Given** một VPS tại Việt Nam và một tên miền đã chốt theo M3
```

Thêm sau tiêu chí đầu:

```
NEW:
**Given** script triển khai trong `deploy/`
**When** chạy với một commit
**Then** script dừng với mã lỗi nếu commit chưa có trên `origin/main`, và ghi commit vào cấu hình chạy để `/config` trả về
**And** khi `services/ai` phụ thuộc `ultralytics`, script dừng với mã lỗi nếu repo chưa công khai (AD-23 quy tắc 2)
**And** APK và bản Mini App dùng cho `demo` dựng từ cùng commit đang chạy trên máy chủ

**Given** thư mục `deploy/`
**When** kiểm repo
**Then** có một file ghi ba tài khoản nền tảng của `demo` (Zalo App, dự án Google Cloud, dự án Firebase), vai trò của người giữ (chủ, quản trị, thanh toán) theo AD-26 quy tắc 6, không ghi email hay số điện thoại
**And** file ghi ngày đặt ngân sách và cảnh báo chi phí trên Google Cloud (R11)
```

```
OLD:
**Cần chốt:** M3 nêu máy chủ và người giữ khóa sao lưu, nhưng chưa tài liệu nào nêu bản sao lưu đặt ở đâu ngoài máy chủ.

NEW:
**Cần chốt:** M3 đã chốt VPS tại Việt Nam (27/11/2026); còn mở nhà cung cấp, cấu hình, tên miền và hai người giữ khóa sao lưu. Chưa tài liệu nào nêu bản sao lưu đặt ở đâu ngoài máy chủ.
```

Phần còn lại của "Cần chốt" giữ nguyên. Dòng "Yêu cầu" thêm `AD-23 (quy tắc 2)`.

Lý do: spine (AD-23 quy tắc 2, AD-26 quy tắc 6, Structural Seed dòng `demo`). File tài khoản không ghi thông tin liên lạc vì `main` sẽ công khai.

**Đề xuất 5 — Story 3.2: Chốt giấy phép, dataset và bộ ảnh đánh giá**

```
OLD:
**Given** M5 chưa chốt
**When** nhóm định huấn luyện YOLOv8n
**Then** việc huấn luyện chưa được bắt đầu: `MODELS.md` phải có trước một mục ghi quyết định của nhóm và GVHD (công bố mã nguồn theo AGPL-3.0, mua giấy phép Enterprise của Ultralytics, hoặc đổi model), kèm ngày và nơi lưu văn bản
**And** mục đó nêu phạm vi mã chịu AGPL-3.0 theo cách hiểu đã chốt

NEW:
**Given** nhóm đã chốt M5 ngày 27/11/2026: mã trên nhánh `main` công bố theo AGPL-3.0
**When** nhóm định huấn luyện YOLOv8n
**Then** việc huấn luyện chưa được bắt đầu cho tới khi `MODELS.md` có một mục ghi xác nhận bằng văn bản của GVHD và của cả năm thành viên, kèm ngày và nơi lưu văn bản
**And** mục đó ghi phạm vi: toàn bộ mã trên nhánh `main`
**And** gốc repo đã có file `LICENSE` AGPL-3.0 (Story 0.5)
```

Thêm:

```
NEW:
**Given** một file danh sách giấy phép được phép trong repo
**When** CI quét phụ thuộc của `apps/api`, `apps/web`, `apps/mini-app`, `apps/mobile` và `services/ai`
**Then** CI báo lỗi khi gặp giấy phép không có trong danh sách, hoặc không tương thích với AGPL-3.0
**And** `services/ai` dùng danh sách chặt hơn theo AD-23 quy tắc 3
**And** giấy phép của `zmp-sdk`, `zmp-ui` và JTS được xác nhận lại từ file `LICENSE` của chính gói
```

Dòng "Yêu cầu" thêm `AD-23 (quy tắc 2, 3)` và mục Deferred "Danh sách giấy phép được phép".

Lý do: spine đổi M5 từ "chưa chốt" sang "nhóm đã chốt, chờ văn bản". Mục Deferred về quét giấy phép có hạn xét lại "trước Epic 3"; Story 3.2 là story giấy phép của Epic 3.

**Đề xuất 6 — Các chỗ ghi trạng thái M3 đến M6 trong `epics.md`**

```
OLD (Requirements Inventory, "Việc nhóm phải chốt trước sprint đầu"):
- M3: máy chủ đặt ở đâu, tên miền, ai có quyền vào, ai giữ khóa sao lưu.
- M4, M6: tài khoản Google Cloud, Firebase, Zalo App đứng tên ai.
- M5: mã nguồn công bố theo AGPL-3.0 hay mua giấy phép Ultralytics.

NEW:
- M3: đã chốt 27/11/2026, `demo` chạy trên VPS tại Việt Nam. Còn mở: nhà cung cấp, cấu hình, tên miền, ai có quyền vào, ai giữ khóa sao lưu.
- M4, M6: đã chốt 27/11/2026 cho `demo`: Zalo App, Google Cloud, Firebase đứng tên Quân, bốn người còn lại có quyền quản trị, Quân giữ quyền thanh toán. Còn mở: điều khoản lưu địa chỉ của Google (M4).
- M5: nhóm đã chốt 27/11/2026, mã trên `main` công bố theo AGPL-3.0; chờ GVHD và cả năm thành viên xác nhận bằng văn bản trước khi huấn luyện.
```

```
OLD (Requirements Inventory, gạch "Model AI"):
YOLOv8n theo AGPL-3.0, nên M5 (công bố mã hay mua giấy phép) phải chốt trước khi huấn luyện.

NEW:
YOLOv8n theo AGPL-3.0; nhóm chốt công bố mã trên `main` theo AGPL-3.0 (M5), chờ văn bản của GVHD và cả năm thành viên trước khi huấn luyện.
```

```
OLD (Epic 3, Ghi chú):
Phải chốt M5 (giấy phép AGPL) trước khi huấn luyện.

NEW:
Phải có văn bản xác nhận M5 (công bố theo AGPL-3.0) của GVHD và cả năm thành viên trước khi huấn luyện.
```

```
OLD (bảng "Thứ tự làm và phụ thuộc", đợt 1):
| 1 | Epic 0 | Chốt M1 đến M6 trước; S0 trước mọi việc |

NEW:
| 1 | Epic 0 | Chốt M1, M2 và phần còn mở của M3 trước; S0 trước mọi việc |
```

Lý do: các dòng này còn ghi M3 đến M6 là chưa chốt.

### PRD

**Đề xuất 7 — §6 (Model) và §14 câu 34**

```
OLD (§6, gạch cuối của "Model"):
YOLOv8n của Ultralytics theo giấy phép AGPL-3.0. Nhóm phải chọn giữa công bố mã nguồn theo AGPL và mua giấy phép Enterprise trước khi bàn giao cho phường (§14, câu 34).

NEW:
YOLOv8n của Ultralytics theo giấy phép AGPL-3.0. Nhóm chốt ngày 27/11/2026: công bố mã trên nhánh `main` theo AGPL-3.0, không mua giấy phép Enterprise; chờ GVHD xác nhận (§14.1, câu 34).
```

Câu 34 chuyển từ bảng §14 sang §14.1 với kết quả trên, giữ số câu. Dòng AGPL ở §13 giữ nguyên.

Lý do: PRD còn ghi đây là câu mở.

### Tài liệu khác

**Đề xuất 8 — ghi nhận và đồng bộ**

- `chot-2026-10-29.md` thêm mục 12 "Chốt ngày 27/11/2026": quyết định 46 (M3), 47 (M4), 48 (M5), 49 (M6), 50 (tên CFRMS trong báo cáo; repo giữ WRMS). Ghi rõ do người dùng chốt, M5 chờ GVHD.
- `translations/epics.en.md` sửa theo đề xuất 1 đến 6.
- Jira: thêm tiêu chí vào các task tương ứng Story 0.5, 0.9, 0.12, 0.13, 0.14, 0.16, 3.2 (người dùng tự cập nhật, hoặc nhờ làm ở phiên có kết nối Jira).

## 5. Bàn giao

**Phân loại:** Minor. Không tổ chức lại backlog, không lập lại kế hoạch.

**Người nhận:**

- Developer agent hoặc người viết tài liệu: áp dụng đề xuất 1 đến 8 vào `epics.md`, `prd.md`, `chot-2026-10-29.md`, `translations/epics.en.md`.
- UX (`bmad-ux`), theo sau: thêm mục "Giới thiệu" có liên kết mã nguồn vào spine của Mini App, Web và Flutter Mobile, sau khi các thay đổi UX đang dở được commit.
- Nhóm: lấy văn bản xác nhận AGPL của GVHD và cả năm thành viên trước Story 3.5; chốt phần còn mở của M3.

**Tiêu chí xong:**

- `epics.md` không còn chỗ nào ghi M3 đến M6 là chưa chốt, trừ phần còn mở đã nêu.
- Bảy story có tiêu chí mới, mỗi tiêu chí trỏ về AD-23 hoặc AD-26.
- `epics.en.md` khớp `epics.md` ở các chỗ sửa.
- PRD §14 không còn câu 34 ở bảng câu mở.
