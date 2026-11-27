# Prompt: review đợt Update Web 27/11 của WRMS (3 lens)

> Copy toàn bộ phần dưới đường kẻ cho agent mới. Agent đó không cần biết gì trước.

---

## Nhiệm vụ

Review **chỉ đọc** đợt cập nhật UX phần Web ngày 27/11/2026 của dự án WRMS, theo 3 lens chạy song song (mỗi lens một subagent). Sau đó gộp kết quả thành một báo cáo. **Không sửa** spine, mock hay memlog. Việc sửa để sau, khi chủ dự án đã đọc báo cáo.

WRMS là hệ thống tiếp nhận phản ánh môi trường của phường Hòa Xuân. Bề mặt Web dành cho Admin, Cán bộ phường và Lãnh đạo (chỉ xem), dựng trên Ant Design 6, mật độ "B · Thoáng". UX có hai file "spine", và **spine thắng hình** khi mâu thuẫn:

- `DESIGN.md`: hình (token YAML ở frontmatter, component `web-*` ở § Components, các tiểu mục `### Web — …`).
- `EXPERIENCE.md`: hành vi (mọi section có tiểu mục `### Web`).

## Thư mục và file

`WS = D:\02_Study\FPT_University\DATN\_bmad-output\planning-artifacts\ux-designs\ux-DATN-2026-11-22\`

| Đối tượng review | Đường dẫn |
| --- | --- |
| Spine | `WS/EXPERIENCE.md` (chỉ phần `### Web` và bảng § Tham chiếu hình), `WS/DESIGN.md` (frontmatter khóa `web-*`, `### Web — …`) |
| 14 mock Web | `WS/mockups/web-*.html` trừ `web-density-options.html` |
| Nhật ký quyết định | `WS/.memlog.md`: đọc **10 dòng cuối** (các mục 27/11). Đây là phạm vi đợt Update |
| Bản trước khi sửa (để so) | `WS/.working/before-update-2026-11-27/` (mock) |
| Rubric gốc của skill | `D:\02_Study\FPT_University\DATN\.claude\skills\bmad-ux\references\validate.md` |
| Template báo cáo | `D:\02_Study\FPT_University\DATN\.claude\skills\bmad-ux\assets\validation-report-template.html` |
| Review cũ (không ghi đè, chỉ để biết finding đã có) | `WS/review-web-rubric.md`, `WS/review-web-accessibility.md`, `WS/validation-report-web.md` |

**Phạm vi đợt Update 27/11** (theo memlog):

1. Thêm 11 mock mới: `web-dang-nhap-ho-so`, `web-tat-ca-nhom`, `web-can-xu-ly`, `web-nhom-cua-toi`, `web-nhiem-vu`, `web-nhom-nguy-hai`, `web-thong-bao`, `web-tong-quan`, `web-ban-do`, `web-quan-tri`, `web-hop-thoai`. Cộng 3 mock cũ (`web-hang-cho`, `web-chi-tiet-nhom`, `web-nghiem-thu`) là đủ 21 màn Web-1 → Web-21.
2. Quyết định mới:
   - Hộp hết phiên `web.modal.session` có nút "Đăng nhập" và liên kết "Đăng xuất", không có Hủy. Đây là ngoại lệ duy nhất của quy tắc "mọi hộp có Hủy".
   - Tên dòng `web-list-row` màu ink.
   - Web-19: nút "Sửa…" mở `web.modal.setting`.
   - Web-20 "Mở lại dữ liệu đang ẩn" chỉ để xem.
   - DOM theo thứ tự `header` → `nav` → `main`.
3. Spine:
   - 12 dòng mới ở § Tham chiếu hình (W-Đăng nhập … W-Hộp thoại, Figma Web dở dang) và đoạn **Web.** viết lại.
   - Copy Deck có thêm `web.modal.setting`, `web.err.setting-range` và bảng "Chuỗi lấy từ mock 27/11" (18 id, chờ duyệt).
   - DESIGN.md có token `web-list-row.titleColor`.

## Ba lens (chạy song song, mỗi lens một subagent, mỗi lens một file)

### Lens 1: Rubric walker → `WS/review-web-update-rubric.md`

Dùng nguyên rubric 8 hạng mục trong `validate.md` (Pass 1: Flow, Token, Component, State, Visual reference; Pass 2: Bloat, Inheritance, Shape). **Giới hạn ở phần Web**, ưu tiên những gì đợt Update chạm tới. Chú trọng:

- Hạng mục 5: mỗi file trong `mockups/web-*.html` có dòng ở § Tham chiếu hình, và mô tả khớp đúng các khung có trong file. Không có file mồ côi, không có link hỏng.
- Mọi id `web.*` được dùng trong spine đều có định nghĩa ở Copy Deck, và mỗi id chỉ định nghĩa một lần.
- Quy tắc mới không mâu thuẫn chỗ khác. Ví dụ: ngoại lệ hộp hết phiên phải khớp giữa Component Patterns `web-modal`, Copy Deck và mock.
- Theo format đầu ra trong `validate.md`, mỗi finding có mức `critical|high|medium|low`, vị trí, và *Fix*.

### Lens 2: Đối chiếu mock ↔ spine → `WS/review-web-update-mock-match.md`

Với **từng màn Web-1 → Web-21**: mở mock tương ứng, so với dòng của màn trong bảng màn (§ Information Architecture, `### Web`), State Patterns, Copy Deck và bảng trạng thái (`DESIGN.md` § Components, `### Web — Trạng thái`). Liệt kê:

- Trường ở cột "Nội dung chính" mà mock thiếu, hoặc mock có mà spine không nêu.
- Chữ trên mock lệch chuỗi Copy Deck (so nguyên văn), nhãn trạng thái sai, enum tiếng Anh.
- Quy tắc nút: một nút chính mỗi khung, nút chính cuối hàng, nút phá hủy chữ đỏ, nút khóa có dòng lý do, nhãn "…" khi chỉ mở hộp.
- Dữ liệu mẫu không khớp trạng thái (Hạn chót, quá hạn, mốc), hoặc không thống nhất giữa các file (họ tên, số Nhóm, huy hiệu Hàng chờ, ngày giờ).
- Mã màu ngoài token (danh sách hex token nằm ở frontmatter `DESIGN.md`, khóa `colors`).

Đầu ra là một bảng mỗi màn một dòng: Màn · File/khung · Kết luận (khớp / lệch nhỏ / lệch lớn). Tiếp theo là danh sách finding có mức, vị trí (file + khung, hoặc § spine) và *Fix*. Cách kiểm tự động gợi ý: Playwright với Chrome tại `C:\Program Files\Google\Chrome\Application\chrome.exe`, viewport 1420 × 900, chụp mỗi `.frame` (Nghiệm thu dùng `.vp`), và đếm `.btn.pri` mỗi khung. Ảnh để trong scratchpad của agent, không để trong `WS`.

### Lens 3: Accessibility → `WS/review-web-update-accessibility.md`

Kiểm 14 mock và phần spine vừa sửa theo § Accessibility Floor, `### Web` của `EXPERIENCE.md` và WCAG 2.2 AA:

- Landmark: `region` (dải đỏ) → `header` → `nav aria-label="Menu chính"` → `main`, liên kết bỏ qua.
- Mục menu đang mở có `aria-current="page"`.
- Bảng: `th scope`, `aria-sort`, phân trang trong `nav`.
- Chip lọc: `role="checkbox"` với `aria-checked`.
- Hộp thoại: `role="dialog"`, `aria-modal`, có tên. Riêng hộp hết phiên không có Hủy hay Esc: vẫn phải có lối thoát và không bẫy tiêu điểm sai.
- Ô lỗi: `aria-invalid` + `aria-describedby`.
- Nhãn đọc khớp các id `web.sr.*`. Màu không phải tín hiệu duy nhất.
- Tương phản của chữ meta trên nền base, card và selected (tính bằng hex token).
- Vùng chạm 44px, hoặc 36px kèm khoảng cách theo WCAG 2.5.8.

Chỉ báo những gì kiểm được trên mock tĩnh. Hành vi động (tiêu điểm, live region) thì kiểm câu chữ trong spine. Bỏ qua finding đã có trong `review-web-accessibility.md`, trừ khi đợt Update làm nó tệ hơn.

Mỗi lens trả về agent chính **chỉ một tóm tắt ngắn**: kết luận chung, số finding theo mức, đường dẫn file.

## Gộp báo cáo (agent chính, sau khi cả 3 lens xong)

1. Đọc 3 file `review-web-update-*.md`.
2. Điền template HTML → `WS/validation-report-web-update.html`. Không chấm điểm tổng; mỗi hạng mục rubric một mục, mỗi lens phụ một mục.
3. Viết bản Markdown → `WS/validation-report-web-update.md`, gom theo mức (Critical / High / Medium / Low), theo khuôn "Markdown twin shape" trong `validate.md`.
4. Gộp finding trùng giữa các lens, ghi rõ lens nguồn.

## Không làm

- Không sửa `EXPERIENCE.md`, `DESIGN.md`, `.memlog.md`, mock, hay review cũ. Không commit, không đổi nhánh git.
- Không dùng Figma MCP (tài khoản hết lượt gọi).
- Không báo finding về Mini App hay Mobile, trừ khi đợt Update Web làm hỏng chúng (ví dụ id hoặc link dùng chung).
- Mức độ tính theo tác động lên người dựng FE và người dùng, không theo độ khó sửa.

## Báo cáo khi xong

- Đường dẫn 5 file đã tạo (3 review + 2 báo cáo gộp).
- Số finding theo mức, gộp và theo từng lens.
- 5 finding nặng nhất, mỗi finding một dòng kèm vị trí.
- Đề xuất: những finding nào sửa được ngay bằng `bmad-ux` ở chế độ Update (không cần chủ dự án quyết), những finding nào cần chủ dự án chốt.
