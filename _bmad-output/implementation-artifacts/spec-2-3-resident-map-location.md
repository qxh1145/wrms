# Implementation Plan — Story 2.3: Ghim vị trí trên bản đồ trong ranh giới phường

- Sprint: 3 — cam kết; mốc merge cũ 29/12/2026 đã trễ vì đổi bản đồ; mốc mới do nhóm đặt trong daily.
- Branch hiện tại: `feat/2-3-resident-map-location` (tách từ `develop` tại `d58d81e`; **chưa rebase** lên `origin/develop` `93a5a9a`).
- Ngày lập lại: 31/12/2026. Cập nhật quyết định nhóm: 31/12/2026.
- Trạng thái: **Plan migration MapLibre đã duyệt phạm vi và đã chốt các điểm dưới đây. Chưa implement. Chưa sửa source. Chưa rebase/merge/checkout. Chưa commit/push.**
- Nguồn nghiệp vụ/kỹ thuật chính thức: **description Story 2.3 cập nhật 29/12/2026**, gồm đủ AC TEXT (24/12) và MapLibre (quyết định 63, PR #58). Khi xung đột với `epics.md` hoặc plan Google Maps cũ, dùng description này.

## 0. Kết luận rà soát và quyết định đã chốt

Story 2.3 **đã có implementation Google Maps** trên nhánh hiện tại, chưa merge. Phần TEXT / PIN / GPS / EXIF / ranh giới / validation / bảo toàn form / UI **đã đúng AC** và **giữ nguyên**. Migration chỉ đổi provider, `/config`, `/map/`, PMTiles, attribution và S6.

`origin/develop` sau PR #58 mới đổi tài liệu và secrets mẫu. Code `/map/`, `mapStyleUrl`, script cắt PMTiles **chưa có**.

S6 **chưa chạy**. Không giả lập kết quả. Không triển khai Leaflet khi S6 chưa có kết luận.

### Quyết định nhóm 31/12/2026

| Chủ đề | Quyết định |
| --- | --- |
| Nguồn AC | Description 29/12/2026 có đủ TEXT + MapLibre là nguồn chính |
| `epics.md` | Ghi nhận sai lệch và báo nhóm; không lấy `epics.md` đè description |
| Local map | Phục vụ `/map/` local tương tự demo để test đầy đủ trên trình duyệt |
| PMTiles | Script tạo file + volume mount. **Không commit** file PMTiles lớn khi nhóm chưa cho phép |
| Range / CORS / URL | Kiểm Range bằng **GET thật**; CORS theo **origin Zalo thật**; mọi URL tile, font, sprite trỏ máy chủ dự án |
| Thiếu `mapStyleUrl` hoặc map lỗi | Giữ báo lỗi, Thử lại, và nhập TEXT theo AC |
| UI / nghiệp vụ | Giữ UI và logic đã đúng; chỉ sửa phần cần cho migration |
| S6 | Kiểm bằng bản MapLibre **tối thiểu** trước khi hoàn thiện canvas ghim. Không giả lập S6. Không làm Leaflet nếu S6 chưa kết luận |

### Lệch `epics.md` — báo nhóm

| Nguồn | Tình trạng |
| --- | --- |
| Description 29/12/2026 (nguồn chính) | Đủ AC TEXT + MapLibre + `mapStyleUrl` + S6 + `/map/` |
| `epics.md` working tree | Vẫn Google Maps, chưa TEXT |
| `epics.md` `origin/develop` sau PR #58 | Đã MapLibre/`mapStyleUrl`/S6, nhưng **chưa ghép đủ AC TEXT**: “chưa đặt ghim” vẫn đòi ghim; map lỗi vẫn “không cho sang bước gửi”; “Cần chốt” vẫn câu cũ không TEXT |
| Story 2.4 trên `epics.md` develop | Chưa có `source=TEXT` |

Story 2.3 **không sửa** `epics.md` trong lượt implement trừ khi nhóm yêu cầu. Reviewer phải đọc description 29/12/2026, không chỉ `epics.md`.

## 1. Mục tiêu và phạm vi sau migration

Người dân xác định vị trí trên Mini App trước khi gửi: bản đồ MapLibre giới hạn khung phường Hòa Xuân; đặt/kéo ghim; kiểm ranh giới; nhập TEXT nếu chưa có GPS/EXIF; giữ form khi map lỗi. Mini App không cần khóa bản đồ. Local và demo đều tải bản đồ từ `/map/` của dự án.

### Trong phạm vi

- Script cắt PMTiles theo khung `config/boundary.geojson`; volume mount; phục vụ PMTiles, style, font, sprite tại `/map/` trên **local và demo**.
- GET + `Range` trả `206`; CORS origin Zalo thật `https://h5.zdn.vn`; style/tile/font/sprite không trỏ tên miền ngoài.
- Thêm `mapStyleUrl` vào `/config` của mọi vai trò.
- S6 bằng bản MapLibre tối thiểu trên điện thoại thật; chỉ hoàn thiện canvas ghim MapLibre sau khi S6 có kết luận đạt. Leaflet 1.9.4 + `protomaps-leaflet` **chỉ khi S6 không đạt**.
- Attribution OpenStreetMap và Protomaps.
- Gỡ dependency/loader/cấu hình khóa Maps dành riêng cho Mini App.
- Cập nhật OpenAPI, generated clients, test theo convention repo.
- Thiếu `mapStyleUrl` hoặc map tải thất bại: báo lỗi, Thử lại, TEXT theo AC.

### Ngoài phạm vi

- Story 2.2, 2.4, 2.5, 2.6 (VietMap Reverse), 2.7, 2.8.
- Story 7.3 / 10.8.
- Xóa khóa VietMap, consent VietMap, cấu hình backend 2.6.
- Autocomplete, geocoding, reverse geocoding phía Mini App.
- Commit file PMTiles lớn khi nhóm chưa cho phép.
- Đánh dấu S6 hoặc nghiệm thu điện thoại là PASS khi chưa chạy.
- Triển khai Leaflet khi S6 chưa có kết luận.
- Sửa `danh-muc.html`, `apps/mobile/windows/`.
- Rebase/merge/checkout trong bước cập nhật plan này.

## 2. Hiện trạng source và dependency

### 2.1 Nhánh và develop

| Hạng mục | Bằng chứng | Hệ quả |
| --- | --- | --- |
| Working tree | Implementation 2.3 Google Maps chưa commit; `location/` untracked; contract có `miniAppMapsApiKey` | Migration trên code hiện tại, không viết lại nghiệp vụ |
| Nhánh 2.3 vs `origin/develop` | 0 commit riêng / 9 commit sau | Khi **bắt đầu implement**, cần đưa 1.8 + PR #58 vào nhánh. Bước plan này không rebase |
| PR #58 | Merge `1767669`: docs + `CFRMS_MAP_STYLE_URL` / `CFRMS_VIETMAP_API_KEY` | Chưa có `/map/` hay `mapStyleUrl` trên develop |
| Story 0.9 | done; `/config` trả `boundary` 3 features | Giữ nguồn GeoJSON runtime |
| Story 0.16 | done; Caddy demo chỉ web + `/api` | Bổ sung `/map/` demo; local cũng phải có `/map/` |
| Story 1.8 | đã merge develop | Nhánh 2.3 còn adapter `dev-session`; xử lý khi đưa develop vào nhánh lúc implement |
| Story 2.2 | backlog | Bước vị trí vẫn module độc lập + tab Vị trí |
| Story 2.4 | backlog; `epics.md` 2.4 develop chưa TEXT | Giữ hook; E2E 2.4 blocked |
| S6 | `KET-QUA.md`: chưa chạy MapLibre | Bản MapLibre tối thiểu trên điện thoại trước canvas ghim hoàn chỉnh |
| Compose local hiện tại | Chỉ postgres + api + ai; **không có Caddy** | Phải thêm phục vụ `/map/` local |

### 2.2 Giữ nguyên — đã implement đúng

- UI cream/terracotta, bước 3/4, zoom, pin-center, thẻ lỗi map + Thử lại.
- Ô TEXT, placeholder, dòng hướng dẫn.
- `boundary.js`: parse GeoJSON `/config`, bbox, covers 3 khu, biên, `[lng,lat]`.
- `location-state.js`: TEXT / PIN / GPS / EXIF, không ghim mặc định, PIN thắng TEXT, khóa TEXT khi từng có GPS/EXIF, `evaluateContinue`, `applySubmitLocationError`, `patchWizard`.
- Không bundle `boundary.geojson`; không geocode client.
- Map lỗi: báo lỗi, retry, giữ form; chưa tọa độ thì TEXT vẫn đi tiếp; TEXT trống thì chặn.
- Hook 2.4 (`rejectLocationFromSubmit`) và 2.7 (`applyAutoLocation` / `initialAutoLocation`).

### 2.3 Cần sửa hoặc loại vì xung đột MapLibre

- Google Maps JS + `@googlemaps/js-api-loader`.
- `GoogleMapCanvas.jsx`, `load-google-maps.js` + test.
- `miniAppMapsApiKey` chỉ RESIDENT.
- `MapsClientProperties`, `CFRMS_GOOGLE_MAPS_MINI_APP_API_KEY`.
- Map chỉ hiện khi có Google key.
- `no-geocode.test.mjs` đang bắt buộc Google loader.
- Chưa có attribution OSM/Protomaps.
- Map lỗi hiện gắn với thiếu Google key; AC mới: thiếu `mapStyleUrl`, mất mạng, `/map/` lỗi, hoặc không WebGL.

### 2.4 Phải bổ sung

- Script cắt PMTiles trong `deploy/`.
- Volume mount thư mục map; không commit PMTiles lớn.
- `/map/` trên local và demo.
- `mapStyleUrl` trên `/config`.
- Bản MapLibre tối thiểu để chạy S6.

## 3. Đối chiếu implementation hiện tại với từng AC mới

**Giữ** = đã đạt. **Sửa** = giữ logic, đổi provider/config. **Thiếu** = chưa có. **Blocked** = story khác hoặc thao tác tay chưa làm.

| ID | AC mới | Hiện trạng | Kết luận |
| --- | --- | --- | --- |
| AC-MAP1 | Script cắt PMTiles theo `config/boundary.geojson`; `/map/` phục vụ PMTiles, style, font, sprite; Range → 206; origin Mini App đọc được; style không trỏ tên miền khác | Chưa có script, volume, `/map/` local/demo | **Thiếu**. Local phải có `/map/` giống demo để test trình duyệt |
| AC-S6 | Development trên điện thoại thật; ghi `KET-QUA.md`; không đạt thì Leaflet + `protomaps-leaflet` | S6 chưa chạy | **Blocked**. Bản MapLibre tối thiểu trước; không giả lập; không làm Leaflet khi chưa kết luận |
| AC-MAP2 | `mapStyleUrl` + boundary từ `/config`; MapLibre giới hạn khung phường; attribution OSM + Protomaps; không bundle boundary riêng | Google key + Google Maps; boundary `/config` đã đúng | **Sửa** provider/config/attribution; **Giữ** boundary |
| AC-EMPTY | Chưa GPS/EXIF, chưa ghim, chưa TEXT: có ô nhập; bắt buộc ghim hoặc TEXT; không vị trí mặc định | Đúng | **Giữ** |
| AC-TEXT | TEXT rồi đi tiếp, source TEXT; không geocode; không kiểm ranh giới client | Đúng | **Giữ** |
| AC-TEXT-REJECT | Backend từ chối TEXT: message backend, về bước vị trí, giữ form | Có hook; chưa API 2.4 | **Giữ** hook; **Blocked** E2E 2.4 |
| AC-GPS-EXIF | Có GPS/EXIF: khóa TEXT; vẫn kéo ghim | Đúng trên state; kéo marker đang ở Google canvas | **Giữ** logic; canvas đổi sau S6 |
| AC-PIN | Chạm/kéo ghim: lat/lng WGS84, source PIN | Đúng trên Google Maps | **Giữ** logic; hoàn thiện canvas MapLibre sau S6 đạt |
| AC-OUT | Ghim ngoài hợp 3 khu: chặn; kéo vào trong thì đi tiếp | Đúng | **Giữ** |
| AC-MAPFAIL | Map không tải: báo lỗi, retry, giữ form; chưa tọa độ thì TEXT đi tiếp | Cơ chế đã có; đang coi thiếu Google key là lỗi | **Sửa** điều kiện sang thiếu `mapStyleUrl` / `/map/` / WebGL; **Giữ** retry + TEXT |
| AC-NOGEO | Không geocode client; chỉ tải bản đồ từ máy chủ dự án | Không geocode; đang gọi Google | **Giữ** cấm geocode; **Sửa** nguồn bản đồ sang `/map/` |
| CFG | `mapStyleUrl` mọi vai trò; bỏ khóa Maps Mini App | `miniAppMapsApiKey` RESIDENT | **Sửa** |
| UI | Giữ bố cục hiện tại trừ thay đổi cần cho provider | UI 2.3 + placeholder TEXT | **Giữ**; thêm attribution tối thiểu |

## 4. Giữ / sửa / loại / bổ sung

### Giữ nguyên

- `boundary.js` + test, `location-state.js` + test
- Hầu hết `LocationStep.jsx`, `copy.js`, `ReportWizard.jsx` (form, TEXT, lỗi, retry, hook 2.4/2.7)
- `config/boundary.geojson`, `BoundaryService`
- Cơ chế map lỗi + Thử lại + TEXT

### Sửa

- `/config`: `mapStyleUrl` mọi role; bỏ `miniAppMapsApiKey`
- Mini App đọc `mapStyleUrl`; thiếu URL = map unavailable, vẫn TEXT
- Test no-geocode / no-Google / no external map host
- Compose + Caddy local và demo: `/map/`, Range, CORS
- `CFRMS_MAP_STYLE_URL` local và demo trỏ `/map/style.json` của chính môi trường đó
- `KET-QUA.md` chỉ sau S6 thật

### Loại — chỉ phần Mini App Google

- `GoogleMapCanvas.jsx`, `load-google-maps.js` + test
- `@googlemaps/js-api-loader`
- `miniAppMapsApiKey`, `MapsClientProperties*`
- `CFRMS_GOOGLE_MAPS_MINI_APP_API_KEY` trên compose/env nhánh 2.3

Thời điểm loại canvas Google: sau khi S6 MapLibre tối thiểu **đạt** và canvas ghim MapLibre đã thay được hành vi pin hiện tại. Không xóa trước khi có đường lui nếu S6 chưa chạy.

### Không đụng

- VietMap / Story 2.6
- Secret, consent, geocoding backend của story khác
- UI/logic TEXT, PIN, GPS, EXIF, ranh giới đã đúng

### Bổ sung

- `deploy/` script tạo PMTiles từ bbox `config/boundary.geojson`
- Thư mục asset map local/demo: PMTiles + style + font + sprite; **PMTiles gitignore, không commit**
- Volume mount vào process phục vụ `/map/`
- `MapLibre` loader + bản đồ tối thiểu cho S6
- Canvas ghim MapLibre sau S6 đạt
- CORS local cho origin trình duyệt test và origin Zalo khi đi qua local `/map/`
- Leaflet **không thêm** vào repo khi S6 chưa kết luận

## 5. Phương án kỹ thuật

### 5.1 `/map/` local giống demo

Local không dùng style công khai bên thứ ba. Mục tiêu: trình duyệt `http://127.0.0.1:5173` và sau này Mini App Zalo đều đọc bản đồ từ `/map/` của máy chủ dự án.

Local hiện không có Caddy. Khi implement, thêm phục vụ `/map/` local tương đương demo:

- Cùng cây file: `style.json`, PMTiles, fonts, sprites.
- Cùng quy tắc Range `206`.
- CORS: local cho origin Vite (`http://127.0.0.1:5173`, `http://localhost:5173`) **và** origin Zalo thật `https://h5.zdn.vn` nếu Mini App Development gọi local/demo `/map/`.
- `CFRMS_MAP_STYLE_URL` local ví dụ `http://127.0.0.1:<cổng-map>/map/style.json` hoặc cùng host API/Caddy local nếu nhóm đặt một cổng. URL phải tuyệt đối để Mini App/`/config` dùng được.
- Demo: `https://$CFRMS_DOMAIN/map/style.json`.

Cách gắn process local (`Caddy` vào `compose.local.yaml` hoặc static server riêng) chọn lúc implement theo convention deploy hiện có, miễn hành vi `/map/` giống demo.

### 5.2 PMTiles: script + volume, không commit file lớn

1. Script trong `deploy/` đọc `config/boundary.geojson`, tính bbox WGS84, cắt PMTiles từ bản dựng Protomaps.
2. Sinh/copy style, font, sprite; mọi URL trong style là path `/map/...` hoặc cùng host dự án.
3. Output PMTiles vào thư mục local/demo được mount volume. Thêm `.gitignore` cho `*.pmtiles` (và file extract lớn nếu có).
4. **Không commit** PMTiles lớn khi nhóm chưa cho phép. Style/font/sprite nhỏ có thể commit nếu cần để `/map/` dựng lại được; nếu font/sprite cũng lớn thì mount cùng volume và ghi trong README cách tải.
5. Không sửa `config/boundary.geojson`.

### 5.3 Kiểm Range, CORS, URL tài nguyên

Không dùng `HEAD`/`curl -I` làm bằng chứng Range. Phải **GET thật** có header `Range`.

Bắt buộc ghi lại:

- `GET /map/<file>.pmtiles` với `Range: bytes=0-1` → status **206**, có `Content-Range`, body đúng độ dài range.
- GET không Range vẫn phục vụ được file/style/font/sprite.
- Request từ origin Zalo thật `https://h5.zdn.vn`: `Access-Control-Allow-Origin` khớp origin đó; `Range` được phép; expose `Accept-Ranges`, `Content-Range`, `Content-Length`; không credentials.
- Local browser test: origin Vite cũng đọc được `/map/` local.
- Mở `style.json` và xác minh **toàn bộ** URL tiles, glyphs/font, sprite trỏ máy chủ dự án (`/map/` hoặc cùng host). Cấm CDN Protomaps/OSM/Google/font ngoài.
- Nếu Caddy `encode zstd gzip` làm mất 206 thì tắt encode cho `/map/` rồi GET lại.

AC-MAP1 chỉ đạt khi các GET trên đã chạy và có log. Chưa chạy thì không ghi PASS.

### 5.4 `/config` và map lỗi

- `mapStyleUrl` cho mọi role đã xác thực.
- Bỏ `miniAppMapsApiKey`.
- Thiếu `mapStyleUrl`, `/config` lỗi, `/map/` lỗi, mất mạng, hoặc không WebGL: hiện lỗi bản đồ, nút Thử lại, giữ form.
- Chưa có tọa độ: TEXT vẫn đi tiếp được; TEXT trống thì chặn.
- Không tạo ghim giả. Không fallback sang Google hay style bên thứ ba.

### 5.5 S6 trước canvas ghim hoàn chỉnh

Thứ tự bắt buộc:

1. Có `/map/` local (và demo nếu đã deploy) + `mapStyleUrl`.
2. Đưa **bản MapLibre tối thiểu** vào Mini App Development: tải style, hiện bản đồ khung phường, đo size gói. Chưa cần hoàn thiện đặt/kéo ghim.
3. Mở trên **điện thoại thật**, origin Zalo. Ghi `KET-QUA.md`: bản đồ hiện hay không, WebGL/worker/Range, tổng dung lượng, file lớn nhất.
4. Không lấy kết quả Vite/PC thay điện thoại. Không ghi Đạt khi chưa chạy.
5. **S6 đạt:** hoàn thiện canvas ghim MapLibre, giữ logic pin/TEXT/ranh giới hiện tại, thêm attribution, gỡ Google canvas.
6. **S6 không đạt:** mới làm Leaflet 1.9.4 + `protomaps-leaflet`, cùng PMTiles.
7. **S6 chưa kết luận:** không làm Leaflet, không ghi provider cuối, không đóng DoD map.

Canvas Google hiện tại giữ đến bước 5 hoặc 6 để không mất hành vi ghim đã đúng trong lúc chờ S6.

### 5.6 Provider sau S6 đạt

- `maplibre-gl` 6.x + `pmtiles` 4.x; worker Vite `setWorkerUrl`.
- Style từ `mapStyleUrl`.
- Polygon 3 khu từ boundary `/config`; bounds theo bbox; không marker mặc định.
- Click/kéo ghim, zoom, pin-center như UI hiện tại.
- Attribution OSM + Protomaps luôn hiện.
- Đo `pnpm --filter @cfrms/mini-app size`: tổng < 10 MB, mỗi file < 3 MB.

## 6. Danh sách file

### Sửa

| File | Lý do |
| --- | --- |
| `ConfigController.java`, `ConfigProjectionResponse.java`, `SettingsConfiguration.java` | `mapStyleUrl` mọi role |
| `application.yaml`, `application-test.yaml` | Env/fixture style URL |
| `ConfigEndpointAndSourceUrlIT.java` | Mọi role có `mapStyleUrl`; hết `miniAppMapsApiKey` |
| `contracts/openapi.json` + generated TS/Dart | Convention repo |
| `apps/mini-app/package.json`, `pnpm-lock.yaml`, `vite.config.mjs` | MapLibre + pmtiles + worker; bỏ Google loader sau S6 |
| `LocationStep.jsx`, `ReportWizard.jsx`, `location.css`, `copy.js` | `mapStyleUrl`, attribution; giữ layout/TEXT/lỗi |
| `no-geocode.test.mjs` | Cấm Google/geocode/host bản đồ ngoài |
| `deploy/Caddyfile` | `/map/` demo |
| `deploy/compose.demo.yaml` | Volume mount map; bỏ Mini App Google key |
| `deploy/compose.local.yaml` (+ fresh-verify nếu dùng) | `/map/` local + `CFRMS_MAP_STYLE_URL` |
| `deploy/.env.example`, `deploy/README.md` | Cách tạo PMTiles, mount, kiểm GET Range |
| `.gitignore` | Không commit `*.pmtiles` |
| `spikes/zalo-login/KET-QUA.md` | Chỉ sau S6 thật |

### Thêm

| File / thư mục | Lý do |
| --- | --- |
| Properties `mapStyleUrl` + unit test | Đọc `CFRMS_MAP_STYLE_URL`; thiếu URL không làm sập Mini App |
| Script cắt PMTiles trong `deploy/` | AC-MAP1 |
| Thư mục mount map (PMTiles không commit) | Volume local/demo |
| style/font/sprite `/map/` | URL nội bộ |
| MapLibre tối thiểu + loader | S6 trước canvas ghim |
| `MapLibreCanvas.jsx` sau S6 đạt | Thay Google canvas, giữ pin |
| Script/log GET Range + CORS | Bằng chứng AC-MAP1 |
| Process `/map/` local | Test trình duyệt giống demo |
| Leaflet **chỉ khi S6 không đạt** | Fallback |

### Loại sau S6 đạt và canvas MapLibre sẵn sàng

`GoogleMapCanvas.jsx`, `load-google-maps.js` + test, `MapsClientProperties*`, `@googlemaps/js-api-loader`.

### Giữ, không viết lại

`boundary.js`, `location-state.js`, phần lớn UI/TEXT/validation, `config/boundary.geojson`.

## 7. Thứ tự thực hiện, dependency, blocker

Chỉ làm sau khi được phép implement. Bước cập nhật plan này không rebase, không sửa source.

1. Đưa `develop` vào nhánh 2.3 khi bắt đầu code (1.8, PR #58). Giữ module `location/`. Không stage `danh-muc.html` / `apps/mobile/windows/`.
2. Script PMTiles + style/font/sprite nội bộ; gitignore PMTiles; volume mount.
3. `/map/` **local giống demo**; GET Range 206; CORS origin Vite và origin Zalo; xác minh URL tile/font/sprite.
4. `/config.mapStyleUrl`; bỏ `miniAppMapsApiKey`; OpenAPI/clients/IT.
5. Bản **MapLibre tối thiểu**; S6 trên điện thoại thật; ghi `KET-QUA.md` đúng sự thật.
6. Nếu S6 đạt: hoàn thiện canvas ghim MapLibre, attribution, giữ nguyên logic nghiệp vụ; gỡ Google.
7. Nếu S6 không đạt: Leaflet + `protomaps-leaflet`. Nếu S6 chưa kết luận: dừng, không làm Leaflet.
8. Thiếu `mapStyleUrl` / map lỗi: giữ báo lỗi, retry, TEXT.
9. Test tự động + test tay local `/map/`. Demo `/map/` khi có môi trường.
10. E2E 2.4 / 2.7 / 2.2: ghi blocked, không giả PASS.

### Dependency

- 0.9, 0.16: đủ trên develop.
- PR #58, 1.8: có trên develop, chưa có trên nhánh 2.3.
- `/map/` local: bắt buộc để test trình duyệt trước S6.
- Điện thoại + Zalo Developer + deploy Development: S6.
- 2.2 / 2.4 / 2.7: không chặn map provider; chặn nghiệm thu luồng gửi đầy đủ.

### Blocker

- S6 chưa chạy → chưa hoàn thiện canvas ghim cuối, chưa làm Leaflet, chưa đóng DoD map.
- `/map/` local/demo chưa có → chưa test AC-MAP1 và S6 với PMTiles dự án.
- 2.4 chưa có → AC backend từ chối TEXT chưa E2E.
- `epics.md` lệch TEXT → reviewer phải dùng description 29/12; cần nhóm đồng bộ tài liệu.

## 8. Migration, test tự động, test tay

### 8.1 Migration hành vi

1. `/config` đổi `miniAppMapsApiKey` → `mapStyleUrl`.
2. Hết phụ thuộc Google key. Map hiện khi có `mapStyleUrl` + `/map/` + provider load được.
3. Thiếu style hoặc map lỗi: cùng UX lỗi/retry/TEXT như hiện tại.
4. Không migrate DB.

### 8.2 Test tự động

- Config IT: mọi role có `mapStyleUrl`; không còn `miniAppMapsApiKey`; không lộ secret.
- OpenAPI + `pnpm check:clients`.
- Giữ unit boundary/location-state.
- Cập nhật no-geocode; thêm test loader MapLibre.
- `pnpm check:mini-app` gồm size.
- Không ghi PASS nếu chưa chạy.

### 8.3 Test tay bắt buộc

Local trình duyệt, qua `/map/` local:

- GET Range PMTiles → 206.
- Style/font/sprite/tile cùng host dự án.
- Bản đồ khung phường, attribution, không ghim mặc định.
- Sau S6 đạt: chạm/kéo ghim, TEXT, ranh giới, map lỗi + retry + TEXT.

Origin Zalo:

- CORS `/map/` với `https://h5.zdn.vn`.
- S6 trên điện thoại thật; ghi `KET-QUA.md`.

2.4/2.7: fixture/hook only.

## 9. Rủi ro và việc còn mở

### Rủi ro

- MapLibre/WebGL/worker không chạy trong webview Zalo.
- Bundle/worker vượt 3 MB/file.
- Encode Caddy làm mất 206.
- CORS thiếu expose header.
- Style Protomaps mặc định trỏ CDN.
- Quên gitignore/mount PMTiles.
- Nhánh 2.3 lệch develop.
- `epics.md` lệch TEXT.
- Local `/map/` CORS khác origin Vite vs origin Zalo.

### Đã chốt — không hỏi lại

- Description 29/12 là nguồn chính; báo nhóm lệch `epics.md`.
- Local dùng `/map/` giống demo.
- Script + volume; không commit PMTiles lớn.
- Range kiểm bằng GET thật; CORS origin Zalo thật; URL tài nguyên nội bộ.
- Thiếu `mapStyleUrl`/map lỗi: lỗi + retry + TEXT.
- Giữ UI/logic đúng.
- S6 bằng MapLibre tối thiểu trước canvas ghim; không giả lập; không Leaflet khi chưa kết luận.

### Còn mở, không chặn việc viết plan

1. Khi implement: thời điểm đưa `develop` vào nhánh 2.3.
2. Process `/map/` local: Caddy trong `compose.local.yaml` hay static server riêng, miễn hành vi giống demo.
3. Font/sprite: commit file nhỏ hay mount cùng volume với PMTiles.
4. S6: nhóm tự mở điện thoại hay cần checklist vận hành.
5. Đã báo GVHD lệch đơn đăng ký chưa — plan không tự ghi đã báo.
6. Attribution: control MapLibre hay một dòng copy dưới bản đồ, miễn luôn hiện OSM + Protomaps và không phá layout.
7. Owner 2.4 xác nhận contract TEXT khi hai story gặp nhau.

## 10. Definition of Done (sau khi được phép implement)

- [ ] Description 29/12 được dùng làm nguồn AC; lệch `epics.md` đã báo nhóm.
- [ ] `/map/` local và demo phục vụ PMTiles, style, font, sprite bằng script + volume; PMTiles lớn không bị commit.
- [ ] GET Range → 206; CORS origin Zalo thật; mọi URL tile/font/sprite về máy chủ dự án.
- [ ] `/config` mọi role có `mapStyleUrl`; không còn `miniAppMapsApiKey`.
- [ ] Thiếu `mapStyleUrl` hoặc map lỗi: báo lỗi, retry, TEXT theo AC.
- [ ] S6 MapLibre tối thiểu đã chạy trên điện thoại và ghi `KET-QUA.md`. Chưa chạy thì DoD map chưa đạt. Không giả lập.
- [ ] Leaflet chỉ có trong code nếu S6 không đạt.
- [ ] Sau S6 đạt: canvas ghim MapLibre + attribution; UI/logic TEXT/PIN/ranh giới giữ nguyên.
- [ ] Không geocode client; không bundle boundary riêng.
- [ ] OpenAPI/clients không drift; test có log thật.
- [ ] E2E 2.4/2.7 ghi blocked nếu chưa sẵn.
- [ ] Không commit `.env`, PMTiles lớn, `danh-muc.html`, `apps/mobile/windows/`.

## 11. Tài liệu tham chiếu

- Description Story 2.3 cập nhật 29/12/2026 (TEXT + MapLibre) — nguồn chính.
- Quyết định nhóm 31/12/2026 trong mục 0 file này.
- `origin/develop:_bmad-output/planning-artifacts/sprint-change-proposal-2026-12-29.md`
- `origin/develop:_bmad-output/planning-artifacts/epics.md` Story 2.3 — đối chiếu, không đè description.
- `spikes/zalo-login/KET-QUA.md`
- `config/boundary.geojson`, `config/boundary-source.md`
- `deploy/Caddyfile`, `deploy/compose.local.yaml`, `deploy/compose.demo.yaml`
- Source hiện tại: `apps/mini-app/src/location/*`, `ConfigController`, `ConfigProjectionResponse`
