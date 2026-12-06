# Nguồn dữ liệu và kiểm chứng ranh giới hành chính (`config/boundary.geojson`)

## Phạm vi địa bàn
- **Đơn vị hành chính hiện hành:** Phường Hòa Xuân, Thành phố Đà Nẵng (sáp nhập từ Phường Hòa Xuân cũ, Xã Hòa Châu cũ và Xã Hòa Phước cũ).
- **3 khu vực (`areaCode`):**
  1. `HOA_CHAU` — Khu vực Hòa Châu cũ (13 Tổ dân phố)
  2. `HOA_PHUOC` — Khu vực Hòa Phước cũ (9 Tổ dân phố)
  3. `HOA_XUAN` — Khu vực Hòa Xuân cũ (30 Tổ dân phố)

## Nguồn dữ liệu mở và giấy phép
- **Nguồn hình học:** OpenStreetMap (`© OpenStreetMap contributors`), tải trực tiếp các relation ranh giới Tổ dân phố (`relation/21198675` đến `relation/21198726`, tổng cộng 52 Tổ dân phố).
- **Giấy phép dữ liệu nguồn:** Open Database License (ODbL 1.0). Không sử dụng dữ liệu GADM do có điều khoản phi thương mại không tương thích với AGPL-3.0.
- **Đối chiếu ranh giới lịch sử:**
  - `HOA_XUAN` (30 Tổ dân phố): toàn bộ 30 Tổ dân phố có tâm hình học nằm bên trong ranh giới lịch sử Quận Cẩm Lệ (`relation/19403875`, OSM ODbL 1.0), gồm Trung Lương 1–11, Thanh Lương 1–3, Lỗ Giáng 1–6, Cẩm Nam 3–4, Cẩm Chánh, Diên Hồng, Cổ Mân 1–2, Tùng Lâm, Liêm Lạc, Nhơn Hòa 1–2.
  - `HOA_CHAU` (13 Tổ dân phố): các Tổ dân phố thuộc 8 thôn truyền thống của xã Hòa Châu cũ gồm Tây An, Đông Hòa, Bàu Cầu 1–2, Cẩm Nam 1–2, Phong Nam 1–2, Quan Châu 1–2, Giáng Đông, Dương Sơn 1–2.
  - `HOA_PHUOC` (9 Tổ dân phố): các Tổ dân phố thuộc xã Hòa Phước cũ gồm Miếu Bông 1–2, Cồn Mong, Quá Giáng 1–2, Giáng Nam 1–2, Tân Trà, Nhơn Thọ.

## Phương pháp xử lý hình học (JTS 1.20.0)
1. Chuẩn hóa hệ quy chiếu WGS84 (`EPSG:4326`) và giảm sai số tọa độ xuống `1e-6` độ (`~0.11 m`) bằng `GeometryPrecisionReducer`.
2. Gộp các đa giác thành phần của từng khu vực bằng `UnaryUnionOp`, tạo đúng 3 `Polygon` đơn hợp lệ (`isValid = true`, 0 lỗ hổng).
3. Kiểm tra đôi một với vị từ DE-9IM `relate(a, b, "T********") == false` (diện tích giao nhau 2D = `0.000000000000`), chỉ tiếp giáp dọc cạnh chung (`MultiLineString`).

## Điểm kiểm chứng trực quan và tọa độ
| Khu vực | Số đỉnh | Tâm nội bộ mẫu `(lat, lng)` | Địa danh kiểm chứng |
|---|---:|---|---|
| `HOA_CHAU` | 255 | `15.984742, 108.195222` | Làng cổ Phong Nam (`15.9845, 108.1920`) |
| `HOA_PHUOC` | 305 | `15.968587, 108.210366` | Quốc lộ 1A — Quá Giáng (`15.9691, 108.2102`) |
| `HOA_XUAN` | 107 | `15.999936, 108.218051` | Khu đô thị Hòa Xuân / Sân vận động (`15.9994, 108.2215`) |

- **Điểm biên chung kiểm thử tie-break theo thứ tự chữ cái (`HOA_CHAU` < `HOA_PHUOC` < `HOA_XUAN`):**
  - Ranh `HOA_CHAU` – `HOA_PHUOC`: `(15.979872, 108.204097)` → chọn `HOA_CHAU`
  - Ranh `HOA_CHAU` – `HOA_XUAN`: `(16.001973, 108.207067)` → chọn `HOA_CHAU`
  - Ranh `HOA_PHUOC` – `HOA_XUAN`: `(15.980982, 108.209853)` → chọn `HOA_PHUOC`
- **Tổng diện tích xấp xỉ:** `~27.97 km²` (khớp với diện tích hành chính `27.96 km²` của Phường Hòa Xuân mới).
