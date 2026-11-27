# Brief: dựng mock HTML cho 10 màn Mobile còn thiếu của WRMS

## Nhiệm vụ

Dựng **mock HTML tĩnh** cho các màn Mobile (app Flutter của Cán bộ phòng ban) còn chỉ có đặc tả chữ. FE sẽ dựng theo. Mock phải bám đúng hai spine và cùng khuôn với 4 mock Mobile đã có. Không dùng Figma, không sửa spine, không sửa mock khác, không commit.

Thư mục làm việc `WS` = `D:\02_Study\FPT_University\DATN\_bmad-output\planning-artifacts\ux-designs\ux-DATN-2026-11-22\`

## Nguồn (đọc theo thứ tự)

| File | Đọc gì |
| --- | --- |
| `WS/mockups/mobile-can-xu-ly.html` | **Khuôn bắt buộc.** Đọc hết: khối `<style>` (chú thích đầu file, `:root` token, khung Android 360 × 800dp `.ph`, `.sb` thanh trạng thái, `.gb` thanh cử chỉ, `.tb` top-bar, tab bar), bộ icon SVG `<symbol>`, cách đặt `.cols`/`.col`/`.cap` |
| `WS/mockups/mobile-chi-tiet.html`, `mobile-minh-chung-cho-gui.html` | Tham khảo thêm: action bar, sheet, nút nguy hại, snackbar |
| `WS/EXPERIENCE.md` | Chỉ các tiểu mục `### Mobile` (tìm theo heading): Foundation (~dòng 180), **Information Architecture** (~320: bảng Mobile-1 … Mobile-14 nói nội dung từng màn), Voice and Tone (~461), **Component Patterns** (~783), **State Patterns** (~1201), Interaction Primitives (~1400), Accessibility Floor (~1558), Key Flows `### Mobile — …` (~1864), **Copy Deck** `### Mobile` (~2494, id `mobile.*`; Mobile dùng lại một số id `web.*`, xem đoạn đầu Copy Deck Mobile) |
| `WS/DESIGN.md` | Frontmatter khóa `mobile-*` và các khóa chung (`colors`, `typography`, `spacing`, `rounded`); § Components, các tiểu mục `### Mobile — …` |

Spine thắng mock. Gặp chỗ spine không nói, tự chọn hợp lý và ghi `[ASSUMPTION]` trong chú thích đầu `<style>`; **không tự đặt hành vi hay câu chữ mới khác spine**.

## Quy tắc dựng (bắt buộc)

1. Khuôn y như `mobile-can-xu-ly.html`: `<!doctype html>`, `lang="vi"`, một `<style>`, chú thích đầu file liệt kê mục spine đã dùng và các `[ASSUMPTION]`. Khung Android 360 × 800dp, light mode, nhiều khung A, B, C… đặt cạnh nhau, mỗi khung có `.cap` (tên trạng thái + một câu giải thích, nêu id chuỗi và nguồn).
2. **Màu chỉ dùng token** đã có trong `:root` của khuôn (giá trị hex lấy từ DESIGN.md). Không thêm hex mới; SVG cũng dùng hex token.
3. **Chữ trên màn lấy nguyên văn Copy Deck** (`mobile.*`, `web.*` dùng lại). Chuỗi spine chưa có thì viết ngắn theo Voice and Tone Mobile và liệt kê trong chú thích đầu file mục "Chuỗi chưa có id".
4. Tiếng Việt hoàn toàn, không emoji, không "!", không xưng hô "bạn/anh/chị" trên giao diện (theo Voice and Tone).
5. Trợ năng như khuôn: `button` thật cho nút, nhãn đọc theo `mobile.sr.*`, vùng chạm ≥ 48dp, tiêu đề màn là `h1`/`h2` như khuôn, ảnh trang trí `aria-hidden`. Id trong file không trùng; mọi `aria-labelledby`/`aria-describedby`/`href="#…"` trỏ tới id có thật.
6. Dữ liệu mẫu thống nhất với mock cũ: người dùng là **Nguyễn Văn Tuấn**, tên đăng nhập `tuan.nv`, Cán bộ phòng ban, **Phòng Kinh tế, Hạ tầng và Đô thị**, Trưởng nhóm; ngày mẫu 24/11/2026 (giờ khoảng 07:00–10:30). Đồng nghiệp: Phạm Thị Thu (cùng phòng), Lê Văn Hùng (Trung tâm Cung ứng dịch vụ sự nghiệp công). Cán bộ phường Trần Văn Minh; Admin Trần Thị Hà. Nhiệm vụ mẫu: "Đổ rác, xà bần trái phép · Bãi đất trống cạnh kênh, tổ 5, Khu vực Hòa Phước", Hạn chót 26/11/2026 · 08:52; thêm vài Nhiệm vụ khác lấy từ `mobile-can-xu-ly.html`. Lĩnh vực viết "Rác và vệ sinh môi trường".
7. Ảnh, bản đồ là hình giữ chỗ vẽ bằng token (như khuôn).
8. Không thêm thư viện, font, script ngoài.

## Kiểm trước khi trả

Chạy một script Python (dùng `PYTHONIOENCODING=utf-8`; **đừng pipe grep qua lệnh khác**, môi trường này có thể treo) để kiểm file mình tạo: thẻ cân bằng (html.parser), id không trùng, mọi tham chiếu id có thật, mọi hex nằm trong `:root`. Mở file trong trình duyệt nếu có công cụ.

## Trả về (ngắn, tiếng Việt)

Tên file, danh sách khung, các `[ASSUMPTION]`, chuỗi chưa có id, và chỗ spine mâu thuẫn hoặc thiếu (nếu có). Không dán HTML.
