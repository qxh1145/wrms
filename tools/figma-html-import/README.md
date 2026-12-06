# Nhập mock HTML vào Figma (không qua MCP)

Dựng lại các màn trong `mockups/*.html` thành layer Figma (khung, hình chữ nhật, chữ, icon SVG) bằng plugin chạy local. Không tính vào giới hạn lượt MCP.

## Tạo JSON (đã chạy sẵn, chạy lại khi mock đổi)

```powershell
python tools/figma-html-import/extract.py
```

Ra `out/web.json` (68 màn), `out/mobile.json` (31 màn), `out/mini-app.json` (27 màn). Cần Python và Playwright (đã có Chromium).

## Cài plugin (một lần, trong Figma desktop)

1. Mở file Figma, trang muốn chứa màn hình.
2. Menu Plugins → Development → Import plugin from manifest…
3. Chọn `tools/figma-html-import/plugin/manifest.json`.

## Dùng

1. Plugins → Development → "WRMS - Nhập màn hình từ mock HTML".
2. Chọn một file JSON, bấm "Dựng lên trang này".
3. Mỗi file mock thành một Section, mỗi màn là một Frame đặt tên theo chú thích trong mock.

Thử nhỏ trước: ô lọc nhập `can-xu-ly` với `mobile.json`.

## Gợi ý chia trang

- Gói Starter chỉ cho 3 trang mỗi file. Nên tạo file mới, ví dụ "WRMS - Web và Mobile", trang "Web" nhập `web.json`, trang "Mobile" nhập `mobile.json`.
- Mini App đã có trong file Figma cũ (F01 – F31); `mini-app.json` chỉ chứa 27 trạng thái phụ S01 – S27.

## Giới hạn đã biết

- Layer là khung và chữ tĩnh, không có Auto Layout, không nối với component `web/*`, `mobile/*` hay biến màu của Figma.
- Chữ đặt từng dòng, không tự xuống dòng. Font: Inter cho Web và Mini App (mock ghi -apple-system), Roboto cho Mobile. Sửa `FONT_MAP` ở đầu `plugin/code.js` nếu muốn đổi. Độ rộng chữ lệch vài phần trăm so với trình duyệt.
- Không dựng: xoay (`transform`), gradient hướng tâm, bóng `inset`, `::before` / `::after` đã được đổi thành phần tử thật nên vẫn có mặt.
- Mock đổi thì chạy lại `extract.py`, rồi nhập lại; plugin không cập nhật layer cũ.
