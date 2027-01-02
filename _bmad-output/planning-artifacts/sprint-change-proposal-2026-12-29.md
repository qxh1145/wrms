# Sprint Change Proposal — 29/12/2026

- **Dự án:** WRMS (DATN)
- **Người yêu cầu:** quan
- **Chế độ làm việc:** Batch; mọi đề xuất ở mục 4 được duyệt một lần
- **Phạm vi thay đổi:** Moderate (đổi nhà cung cấp bản đồ trong AD-21; sửa tiêu chí của năm story chưa làm; sửa PRD, UX và nội dung đồng ý; không thêm, bớt hay đổi thứ tự epic và story)
- **Trạng thái:** đã duyệt và áp dụng ngày 29/12/2026 (PR 58, đã gộp vào `develop`); Jira đã cập nhật ngày 29/12/2026 (Story 0.3, 0.16, 2.1, 2.3, 2.6). Vị trí nhập tay chốt ngày 24/12 được thêm sau, xem `chot-2026-10-29.md` mục 17
- **Đã chốt ngày 29/12/2026 (người dùng):** hiển thị bản đồ bằng MapLibre với dữ liệu OpenStreetMap tự host; đổi tọa độ thành địa chỉ bằng VietMap, gọi từ backend. Chưa qua cả nhóm hay GVHD.

## 1. Tóm tắt vấn đề

AD-21 chọn Google Maps Platform cho cả ba client và cho việc đổi tọa độ thành địa chỉ (quyết định 26, chốt 13/11/2026). Ngày 29/12/2026 người dùng báo không lấy được Google Maps API. Không có khóa thì điểm kiểm S6 không chạy được, và Story 2.3 (mốc merge 29/12) cùng Story 2.6 (mốc 02/01) bị chặn.

**Loại vấn đề:** giới hạn kỹ thuật và tài khoản, phát hiện trước khi viết code bản đồ.

**Bằng chứng:**

- `spikes/zalo-login/KET-QUA.md` dòng S6: "Chưa chạy".
- `apps/web`, `apps/mini-app`, `apps/mobile` chưa có thư viện bản đồ nào. `integrations/map` của backend chỉ có `package-info.java`. `ConfigProjectionResponse` chưa có trường khóa bản đồ.
- Phương án dự phòng cũ (Leaflet với tile raster) chưa có nguồn tile (`deferred-work.md`; UX câu mở 15).

## 2. Phân tích tác động

### Epic và story

| Epic | Story | Trạng thái | Tác động |
| --- | --- | --- | --- |
| Epic 0 | 0.3 | done | Không sửa tiêu chí. Thêm ghi chú: S6 kiểm lại bằng MapLibre trong Story 2.3 |
| Epic 2 | 2.1 | backlog; code đang ở PR 57 | Câu trong nội dung đồng ý đổi tên nơi nhận tọa độ. `ResidentConsentIT` của PR 57 đang đòi chữ "Google Maps Platform", phải đổi thành "VietMap" khi hai nhánh gặp nhau |
| Epic 2 | 2.3 | backlog | Đổi thư viện bản đồ; bỏ khóa bản đồ; thêm phần kiểm S6 và phần phục vụ file bản đồ |
| Epic 2 | 2.6 | backlog | Đổi Geocoding API sang VietMap Reverse v4 |
| Epic 7 | 7.3 | backlog | Đổi `google_maps_flutter` sang `maplibre_gl`; bỏ khóa trong APK |
| Epic 10 | 10.8 | backlog | Đổi Maps JavaScript API sang MapLibre |

Không story nào phải làm lại, vì chưa story bản đồ nào có code.

### Tài liệu và code khác

- **Kiến trúc:** AD-16 quy tắc 4, AD-21, AD-22, AD-26 quy tắc 6, Stack, sơ đồ triển khai, M4, M6, S6, R2, R11.
- **PRD:** §0 (dòng 51), §4 Map Service, FR-8, §8.1, §13, §14 câu 35, §14.1 câu 38.
- **UX:** `DESIGN.md` (`map-pin`, `web-map`, câu mở 3); `EXPERIENCE.md` (thư viện mobile, ràng buộc B3, `web-map`, chi tiết Nhiệm vụ, bảng quyền mobile, câu mở 15).
- **Code và cấu hình:** hai bản `settings-default.json`, một migration mới, `package-info.java`, `LIFECYCLE.md`, `deploy/secrets.example`, `deploy/README.md`, `deploy/demo-accounts.md`.
- **Báo cáo và bản dịch:** `epics.en.md`, `report2-sec1.3-sec3.md`, `report3-sec1-sec3.1.3.md`, `draw_context_diagram.py` và hình sinh ra.
- **Không sửa:** `reviews/`, `.working/`, `.memlog.md`, `handoff/`, spec và kế hoạch của sprint đã xong. Đây là tài liệu lịch sử.

### Tác động tới rủi ro

| Trước | Sau |
| --- | --- |
| Bốn khóa Google; hai khóa đọc được ở client, một khóa nằm trong APK | Một khóa VietMap, chỉ ở backend |
| Google thấy vùng bản đồ mà client đang xem | Không bên thứ ba nào thấy; client tải bản đồ từ máy chủ của dự án |
| Cần tài khoản thanh toán Google Cloud cho Maps | VietMap: tài khoản mới có 60.000 transaction, không cần thẻ tín dụng |
| Google vận hành bản đồ | Nhóm tự cập nhật file bản đồ của phường |

### Kết quả checklist

| Mục | Kết quả |
| --- | --- |
| 1.1 đến 1.3 Nguyên nhân và bằng chứng | Xong; trigger là Story 2.3 và điểm kiểm S6 |
| 2.1 đến 2.5 Tác động lên epic | Xong; không đổi cấu trúc epic |
| 3.1 PRD | Cần sửa (4.2) |
| 3.2 Kiến trúc | Cần sửa (4.1) |
| 3.3 UX | Cần sửa chữ (4.4); hình và luồng không đổi |
| 3.4 Tài liệu khác | Nội dung đồng ý, `deploy/`, báo cáo, bản dịch, Jira |
| 4.1 Sửa trực tiếp | Khả thi; chưa có code phải bỏ |
| 4.2 Rollback | Không cần |
| 4.3 Xét lại MVP | Không cần; FR-7 và FR-36 giữ nguyên |
| 4.4 Hướng chọn | Sửa trực tiếp |
| 6.3 Duyệt | Chờ người dùng |
| 6.4 `sprint-status.yaml` | Không đổi; không thêm, bớt story |

## 3. Hướng xử lý đề xuất

**Sửa trực tiếp** AD-21 và các chỗ phụ thuộc, rồi làm Story 2.3 theo thứ tự: kiểm S6 trên điện thoại trước, viết màn hình ghim sau.

- **Rủi ro chính:** MapLibre cần WebGL, và chưa ai thử trong webview Zalo. Phương án dự phòng dùng cùng file bản đồ nên không cần thêm nguồn tile (4.1, S6).
- **Lịch:** Story 2.3 có mốc merge 29/12 và chưa bắt đầu, nên trễ mốc. Story 2.4 dùng được vị trí `lat`, `lng` mà chưa cần màn hình bản đồ, nên phần backend của 2.4 vẫn làm song song. Mốc mới của 2.3 do nhóm đặt trong daily.
- **Story 2.6:** làm được ngay khi có khóa VietMap. Địa chỉ được phép để trống nên VietMap không chặn việc gửi.

## 4. Đề xuất chi tiết

### 4.1 Kiến trúc (`ARCHITECTURE-SPINE.md`)

**AD-21, thay toàn bộ tiêu đề và bốn quy tắc.**

TRƯỚC: "Bản đồ: Google Maps Platform; geocode qua backend `[ADOPTED: theo đơn đăng ký, chốt 13/11/2026]`"

SAU:

> ### AD-21 — Bản đồ: MapLibre với dữ liệu tự host; đổi địa chỉ qua VietMap ở backend `[ADOPTED: chốt 29/12/2026, thay quyết định 26]`
>
> - **Binds:** FR-7, FR-36, FR-42; NFR-8
> - **Prevents:** ba client dùng ba nguồn bản đồ; khóa bản đồ lộ ở client; client gửi dữ liệu ra dịch vụ ngoài mà backend không biết.
> - **Rule:**
>   1. Cả ba client vẽ bản đồ bằng MapLibre: web và Mini App dùng `maplibre-gl` cùng `pmtiles`; app mobile dùng gói `maplibre_gl`.
>   2. Dữ liệu bản đồ là một file PMTiles cắt theo khung của phường từ bản dựng Protomaps (dữ liệu OpenStreetMap, ODbL). File PMTiles, style, font và sprite đều do reverse proxy của dự án phục vụ ở `/map/`. Client không tải tài nguyên bản đồ nào từ bên thứ ba trên `demo` và `pilot`. Môi trường `local` được trỏ tới một style công khai.
>   3. Client nhận địa chỉ style qua trường `mapStyleUrl` của `/config`, chung cho cả ba client. Không có khóa bản đồ nào ở client hay trong APK. Bản đồ bị giới hạn trong khung của phường. Dòng ghi công OpenStreetMap và Protomaps luôn hiện.
>   4. Việc đổi tọa độ thành địa chỉ chỉ do `integrations/map` của backend gọi, qua VietMap Reverse v4; kết quả được lưu vào Phản ánh lúc gửi. Dịch vụ lỗi, quá thời hạn hoặc hết hạn mức thì địa chỉ để trống và việc gửi vẫn thành công. Khóa VietMap chỉ nằm ở backend. `[ASSUMPTION: VietMap cho phép lưu địa chỉ này và hiện nó cạnh bản đồ không phải của VietMap; chờ M4]`
>   5. VietMap nhận khóa và tọa độ trong query của URL. Backend không ghi URL đó vào log và không để nó lọt vào thông báo lỗi (AD-22 quy tắc 4).
>   6. Client không gọi thẳng API đổi địa chỉ nào. Chỉ có tọa độ rời hệ thống, và chỉ qua backend.

**Các chỗ khác trong spine:**

| Chỗ | Trước | Sau |
| --- | --- | --- |
| AD-16 quy tắc 4 | "khóa Google Maps của từng client và của backend" | "địa chỉ style bản đồ (`mapStyleUrl`), khóa VietMap của backend" |
| AD-22 quy tắc 1 | "`/` là web, `/api` là backend" | "`/` là web, `/api` là backend, `/map` là file bản đồ tĩnh (chỉ đọc, công khai)" |
| AD-22 quy tắc 2 | CORS chỉ nói về API | Thêm: "`/map` cho phép origin của Mini App đọc, nhận header `Range`, không bật credentials" |
| AD-22 quy tắc 3 | "Geocoding API của Google Maps Platform (tọa độ). Ba client tự tải bản đồ từ Google (AD-21)." | "VietMap Reverse (tọa độ). Ba client tải bản đồ từ máy chủ của dự án (AD-21)." |
| AD-26 quy tắc 6 | "dự án Google Cloud (Google Maps Platform)"; ngân sách Google Cloud | Bỏ phần Google Maps Platform; dự án Google Cloud chỉ còn phục vụ Firebase. Thêm tài khoản VietMap, người đứng tên theo M6 |
| Stack: `@googlemaps/js-api-loader` 2.1.3 | Bản đồ trên web và Mini App | `maplibre-gl` 6 (6.23.1), `pmtiles` 4 (4.5.0), đều BSD-3-Clause |
| Stack: `google_maps_flutter` 2.19 | Bản đồ trên mobile | `maplibre_gl` 0.28 (0.28.2); cần Flutter từ 3.44 |
| Stack: Geocoding API | Dịch vụ web | VietMap Reverse API v4 |
| Stack (thêm) | — | `@protomaps/basemaps` 5 (5.7.2), BSD-3-Clause: sinh style lúc chuẩn bị file bản đồ, không đóng vào client |
| Sơ đồ triển khai | `MAP[Google Maps Platform: Geocoding]` | `MAP[VietMap: Reverse]`; thêm file bản đồ cạnh `CADDY` |
| R2 | "`google_maps_flutter` 2.19 đòi Flutter từ 3.47" | "`maplibre_gl` 0.28 và `camera` 0.12 đòi Flutter từ 3.44" |

**M4, thay toàn bộ:**

> Bản đồ dùng MapLibre với dữ liệu tự host; đổi địa chỉ dùng VietMap (chốt 29/12/2026, thay quyết định ngày 13/11 và 27/11). Còn mở: (a) VietMap có cho lưu địa chỉ vào Phản ánh và hiện nó cạnh bản đồ khác không, các trang công khai đã đọc không nói; (b) 60.000 transaction miễn phí là một lần hay mỗi tháng, có hết hạn không; (c) ai đứng tên tài khoản VietMap. Nếu VietMap không cho lưu, AD-21 quy tắc 4 đổi thành chỉ lưu tọa độ và hiện Khu vực lấy từ file ranh giới.

**S6, thay toàn bộ:**

> `maplibre-gl` đọc file PMTiles từ máy chủ `demo` và vẽ được trong webview của Mini App: có WebGL, Web Worker chạy được, request `Range` từ origin `https://h5.zdn.vn` được nhận; gói app dưới 10 MB và mỗi file dưới 3 MB. | Chưa chạy trên điện thoại | Mini App dùng Leaflet 1.9.4 cùng `protomaps-leaflet` 5.1.0, đọc chính file PMTiles đó và không cần WebGL. Chỉ sửa trong `apps/mini-app`. Phương án này cũng chưa thử.

**R11, thay toàn bộ:**

> VietMap giới hạn đổi địa chỉ 1.500 transaction mỗi ngày và tính 50đ mỗi transaction khi hết phần miễn phí; hết hạn mức thì API trả 423. | Mỗi Phản ánh gọi một lần. Lỗi hay hết hạn mức thì để trống địa chỉ. Backend ghi log cảnh báo khi gặp 401 hoặc 423, không kèm URL. Người giữ tài khoản theo dõi hạn mức trên Console của VietMap.

### 4.2 PRD (`prd.md`)

| Chỗ | Sau khi sửa |
| --- | --- |
| Dòng 51 | "Map Service là MapLibre tự host và VietMap (§4)." |
| §4 Map Service | "Phần cung cấp bản đồ, ghim vị trí và chuyển tọa độ thành địa chỉ. Bản đồ dùng MapLibre với dữ liệu OpenStreetMap đặt trên máy chủ của hệ thống; việc chuyển tọa độ thành địa chỉ dùng dịch vụ ngoài VietMap (chốt 29/12/2026, thay Google Maps Platform)." |
| FR-8 (dòng 408), §8.1 (dòng 1096) | "tọa độ của phản ánh gửi tới VietMap để đổi sang địa chỉ (NFR-8)"; bỏ ý "để hiện bản đồ", vì bản đồ không còn gửi gì ra ngoài |
| §13 (dòng 1259) | "VietMap giới hạn 1.500 lượt đổi địa chỉ mỗi ngày và tính phí khi hết phần miễn phí. \| Phản ánh mới không có địa chỉ, vẫn gửi được \| §4; §14, câu 35" |
| §14 câu 35 | "Tài khoản VietMap đứng tên ai; điều khoản có cho lưu địa chỉ đổi từ tọa độ không; phần miễn phí tính một lần hay mỗi tháng" |
| §14.1 câu 38 | Giữ dòng cũ, thêm "đã thay ngày 29/12/2026"; thêm một dòng mới cho quyết định này |
| Dòng 1204 (chỗ khác đơn đăng ký) | Thêm bản đồ vào danh sách "Còn khác đơn, cần báo GVHD" |

### 4.3 Story (`epics.md`, rồi `translations/epics.en.md`)

**Story 0.3, thêm ghi chú sau dòng "Yêu cầu":**

> **Ghi chú 29/12/2026:** S6 với Google Maps chưa chạy và không chạy nữa. S6 kiểm lại bằng MapLibre ở tiêu chí đầu của Story 2.3.

**Story 2.1, tiêu chí "nội dung đồng ý mặc định":**

- TRƯỚC: "ngoại lệ duy nhất là tọa độ gửi tới Map Service (Google Maps Platform)"
- SAU: "ngoại lệ duy nhất là tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ"

Sửa cùng cách ở FR-8 trong Requirements Inventory (dòng 51).

**Story 2.3:**

Thêm hai tiêu chí ở đầu:

> **Given** `deploy/` có cách cắt file PMTiles theo khung của `config/boundary.geojson`
> **When** triển khai `demo`
> **Then** `/map/` phục vụ file PMTiles, style, font và sprite; request có header `Range` nhận 206
> **And** origin của Mini App đọc được `/map/`, và style không trỏ tới tên miền nào khác
>
> **Given** Mini App bản Development mở trên điện thoại thật
> **When** mở màn hình bản đồ
> **Then** kết quả S6 ghi vào `spikes/zalo-login/KET-QUA.md`: bản đồ có hiện không, dung lượng gói app (dưới 10 MB) và file lớn nhất (dưới 3 MB)
> **And** nếu không đạt thì bản đồ dùng Leaflet 1.9.4 cùng `protomaps-leaflet`, đọc cùng file PMTiles; các tiêu chí còn lại không đổi

Sửa các tiêu chí cũ:

| Trước | Sau |
| --- | --- |
| "Mini App đã lấy khóa bản đồ và file ranh giới từ `GET /api/v1/config`" | "Mini App đã lấy `mapStyleUrl` và file ranh giới từ `GET /api/v1/config`" |
| "thấy bản đồ Google Maps nạp qua `@googlemaps/js-api-loader`, giới hạn trong khung của phường" | "thấy bản đồ MapLibre giới hạn trong khung của phường, có dòng ghi công OpenStreetMap và Protomaps" |
| "nếu Story 0.3 kết luận S6 không đạt thì bản đồ dùng Leaflet 1.9.4…" | Bỏ; đã nằm ở tiêu chí S6 phía trên |
| "bản đồ không tải được (mất mạng, khóa bản đồ sai, hoặc Google trả lỗi)" | "bản đồ không tải được (mất mạng, `/map/` lỗi, hoặc webview không có WebGL)" |
| "Mini App chỉ tải bản đồ từ Google" | "Mini App chỉ tải bản đồ từ máy chủ của dự án" |
| Yêu cầu: "Thêm khóa Maps của Mini App vào phép chiếu `/config` của Người dân" | "Thêm `mapStyleUrl` vào phép chiếu `/config` của mọi vai trò"; "Cần" bỏ kết quả Story 0.3 (S6) |

**Story 2.6:**

| Trước | Sau |
| --- | --- |
| "`integrations/map` gọi Geocoding API trước khi mở giao dịch, và địa chỉ nhận được lưu vào Phản ánh" | "`integrations/map` gọi VietMap Reverse v4 (`display_type=1`, địa chỉ hai cấp) trước khi mở giao dịch, và lưu trường `display` của kết quả đầu tiên vào Phản ánh" |
| "nếu Geocoding lỗi hoặc quá thời hạn gọi (…mặc định 2 giây) thì địa chỉ để trống…" | "nếu VietMap lỗi, trả mảng rỗng, hết hạn mức (423) hoặc quá thời hạn gọi (…mặc định 2 giây) thì địa chỉ để trống…" |
| — | Thêm: "**And** log và thông báo lỗi không chứa khóa VietMap, tọa độ hay URL đã gọi" |
| "Một lần Geocoding treo" | "Một lần gọi VietMap treo" |

Thêm vào "Cần chốt": điều khoản lưu địa chỉ của VietMap (M4).

**Story 7.3:**

- "bằng `google_maps_flutter`" thành "bằng `maplibre_gl`, với `mapStyleUrl` từ `/config`".
- Bỏ "khóa bản đồ của app mobile đặt vào bản build, giới hạn theo tên gói và chữ ký APK".

**Story 10.8:**

- "web dùng Maps JavaScript API nạp qua `@googlemaps/js-api-loader`, với khóa lấy từ `/config` (…)" thành "web dùng `maplibre-gl`, với `mapStyleUrl` từ `/config`".
- "Maps JavaScript API không tải được" thành "Bản đồ không tải được".
- Yêu cầu: bỏ câu thêm khóa Maps và câu kiểm lớp Heatmap của Google. Thay bằng: "Mật độ vẽ bằng lớp `heatmap` hoặc cụm điểm của MapLibre."

**Requirements Inventory:** sửa dòng 49 (câu mở 35), 300 (S6), 301 (gạch Google Maps Platform) và 317 (M4, M6) theo 4.1.

### 4.4 UX

| File | Chỗ | Sau khi sửa |
| --- | --- | --- |
| `DESIGN.md` | `map-pin` | "Nền bản đồ do MapLibre vẽ (hoặc Leaflet nếu S6 không đạt), cùng một file dữ liệu." |
| `DESIGN.md` | `web-map` | "MapLibre (AD-21)" |
| `DESIGN.md` | Câu mở 3 | Đo tương phản trên style thật của dự án, thay cho Google Maps và Leaflet |
| `EXPERIENCE.md` | Dòng 222, 883 | `google_maps_flutter` thành `maplibre_gl`; bỏ khóa Maps theo tên gói |
| `EXPERIENCE.md` | Dòng 589, 668 | Thay Google Maps bằng MapLibre; bỏ khóa riêng của web |
| `EXPERIENCE.md` | Dòng 2129 | Bỏ dòng "Khóa Maps giới hạn theo tên gói và chữ ký APK" |
| `EXPERIENCE.md` | Câu mở 15 | Đóng: phương án dự phòng dùng chính file PMTiles của dự án |

Câu MB18 (có nút mở Google Maps ngoài app không) giữ nguyên: đó là mở app khác, không cần khóa.

### 4.5 Nội dung đồng ý và cấu hình

- **Hai bản `settings-default.json`** (`config/seed` và `apps/api/src/main/resources/config/seed`; CI kiểm hai bản giống nhau): "tọa độ gửi tới Map Service (Google Maps Platform)" thành "tọa độ gửi tới dịch vụ VietMap để đổi sang địa chỉ".
- **Migration Flyway mới:** thay đúng cụm chữ đó trong `consent_text` của DB đã có, kể cả khi Admin đã sửa phần khác, và tăng `consent_version` một đơn vị khi có thay đổi. Không sửa `V202612201055`, vì migration đã chạy. Người dân đã đồng ý bản cũ sẽ phải đồng ý lại trước lần gửi tiếp theo (FR-8).
- **`deploy/secrets.example`:** bỏ ba biến `CFRMS_GOOGLE_MAPS_*`; thêm `CFRMS_VIETMAP_API_KEY` và `CFRMS_MAP_STYLE_URL`.
- **`deploy/README.md`, `deploy/demo-accounts.md`, `LIFECYCLE.md`, `package-info.java`:** đổi tên dịch vụ. `demo-accounts.md` giữ dòng Google Cloud cho Firebase và thêm dòng VietMap.

Trường `mapStyleUrl`, khối `/map` trong `Caddyfile`, script cắt bản đồ và client VietMap là code của Story 2.3 và 2.6, không nằm trong lượt sửa tài liệu này.

### 4.6 Kế hoạch sprint, báo cáo, file chốt

- `sprint-3-plan.md`: sửa đoạn "S6 chưa chạy" theo S6 mới; ghi lý do trễ mốc của 2.3.
- `deferred-work.md`: đóng mục nguồn tile của Leaflet.
- `chot-2026-10-29.md`: thêm mục 16 với quyết định 63, thay quyết định 26.
- `report2-sec1.3-sec3.md` (rủi ro 5 và 10), `report3-sec1-sec3.1.3.md`, `draw_context_diagram.py`: thay thực thể ngoài "Google Maps Platform" bằng "VietMap" (gửi tọa độ, nhận địa chỉ; không còn "map tiles"). Dựng lại hình. Bản trên Google Doc do nhóm dán tay.

### 4.7 Sửa thêm khi áp dụng

Ba chỗ không có trong bản được duyệt, sửa để tài liệu không ngược nhau:

- Story 0.16 và `deploy/demo-accounts.md`: ngày đặt ngân sách Google Cloud chỉ bắt buộc khi dự án có bật thanh toán, vì Google Cloud nay chỉ phục vụ Firebase.
- `mockups/web-ban-do.html` và `wireframes/flow-gui-phan-anh-2026-11-22.excalidraw`: đổi tên dịch vụ bản đồ trong chữ minh họa.
- `spikes/zalo-login/KET-QUA.md`: ghi S6 không chạy với Google Maps nữa.

## 5. Bàn giao

| Ai | Việc |
| --- | --- |
| Developer (agent) | Sau khi duyệt: áp dụng mục 4 trên nhánh `docs/correct-course-2026-12-29` tách từ `develop` |
| Quân | Tạo tài khoản VietMap và lấy services key; hỏi VietMap ba điểm mở của M4; báo GVHD việc lệch đơn đăng ký và ghi ngày báo |
| Người làm Story 2.3 | Chạy S6 trên điện thoại trước khi viết màn hình ghim |
| Người làm Story 2.6 | Thử VietMap với vài điểm ở cả ba khu vực Hòa Xuân, Hòa Châu, Hòa Phước trước khi nối vào lệnh gửi |

**Đạt khi:**

- Không tài liệu hiện hành nào còn ghi Google Maps là nhà cung cấp bản đồ của dự án (trừ dòng lịch sử có ghi ngày).
- Nội dung đồng ý nêu đúng nơi nhận tọa độ, và `consent_version` tăng trên DB đã có dữ liệu.
- S6 có kết quả trên điện thoại.

## 6. Nguồn đã kiểm ngày 29/12/2026

- VietMap: [trang chủ và bảng giá](https://maps.vietmap.vn), [Reverse v4](https://maps.vietmap.vn/docs/map-api/reverse-version/reverse-v4), [cách tính transaction](https://maps.vietmap.vn/docs/map-api/console/request-to-transaction/), [đăng ký khóa](https://maps.vietmap.vn/docs/map-api/console/register-api-key/), [chính sách bảo mật](https://maps.vietmap.vn/web/privacy-policy) (không nói về lưu kết quả).
- Protomaps: [cắt file PMTiles](https://docs.protomaps.com/pmtiles/cli), [bản dựng và giấy phép](https://docs.protomaps.com/basemaps/downloads), [font và sprite](https://docs.protomaps.com/basemaps/maplibre). Bản dựng không nên trỏ thẳng từ app, nên phải tự host.
- MapLibre: [bản JS](https://maplibre.org/maplibre-gl-js/docs/), [PMTiles trên Flutter](https://maplibre.org/flutter-maplibre-gl/advanced/pmtiles/) (Android đọc `pmtiles://` sẵn).
- Phiên bản gói: npm và pub.dev.

**Chưa kiểm:** MapLibre trong webview Zalo; dung lượng file bản đồ của phường; chất lượng địa chỉ VietMap tại Hòa Xuân; `maplibre-gl` 6 (chỉ phát hành dạng ES module) với Vite 5.4 của Mini App.
