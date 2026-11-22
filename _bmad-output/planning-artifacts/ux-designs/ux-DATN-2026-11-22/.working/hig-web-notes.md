# Apple HIG — điểm áp được cho Web WRMS (đọc 23/11/2026)

Nguồn: các trang HIG đọc qua endpoint `.json` (`https://developer.apple.com/tutorials/data/design/human-interface-guidelines/<slug>.json`), vì trang HTML render bằng JS. Mục đánh `[tóm tắt]` lấy từ bản tóm tắt của công cụ đọc, cần đối chiếu trang gốc trước khi trích dẫn. HIG viết cho macOS/iOS, đơn vị pt; Web WRMS đã chọn phương án B "Thoáng" (16px, cao 44px, bo 12px) nên **không** lấy cỡ chữ 13 pt của macOS, chỉ lấy nguyên tắc.

## Bố cục — [layout](https://developer.apple.com/design/human-interface-guidelines/layout)
- Mục quan trọng đặt trên cùng, phía đầu dòng (trái). Phân cấp bằng căn lề, thụt lề; nhóm bằng khoảng trắng, khung hoặc đường kẻ.
- macOS: tránh đặt điều khiển hay thông tin quan trọng ở đáy cửa sổ.
- Không có số lề hay cỡ cửa sổ cho desktop.

## Sidebar — [sidebars](https://developer.apple.com/design/human-interface-guidelines/sidebars)
- Tối đa hai cấp. Dữ liệu sâu hơn dùng split view có danh sách giữa sidebar và chi tiết.
- Nhãn nhóm ngắn; danh sách dài dùng gập mở.
- Cho ẩn/hiện sidebar; không ẩn mặc định. Có thể tự thu gọn khi cửa sổ hẹp.

## Split view — [split-views](https://developer.apple.com/design/human-interface-guidelines/split-views)
- Chọn ở khung chính thì hiện ở khung phụ; mục đang chọn giữ highlight liên tục ở mọi khung dẫn tới chi tiết.
- Đặt cỡ tối thiểu, tối đa cho mỗi khung; vạch chia mảnh 1 pt.
- Cho ẩn một khung và có hơn một cách mở lại (nút + phím tắt).

## Chữ — [typography](https://developer.apple.com/design/human-interface-guidelines/typography)
- Mặc định macOS 13 pt, tối thiểu 10 pt. `[tóm tắt]` Thang macOS: Large Title 26/32, Title 1 22/26, Title 2 17/22, Title 3 15/20, Headline 13 đậm, Body 13/16, Callout 12, Subheadline 11, Footnote/Caption 10.
- Tránh nét Ultralight, Thin, Light. Phân cấp bằng cỡ, độ đậm, màu; ít kiểu chữ.
- Hỗ trợ phóng to tới ít nhất 200% (web: zoom trình duyệt).

## Nút — [buttons](https://developer.apple.com/design/human-interface-guidelines/buttons)
- Vùng bấm tối thiểu 44 × 44 pt (quy tắc chung); điều khiển macOS mặc định 28 pt, tối thiểu 20 pt.
- Tối đa một hai nút nổi bật mỗi màn. Phương án thay thế cùng cỡ, phân biệt bằng kiểu.
- Nút chính đặt cuối hàng (phía phải), nhận phím Enter. **Không bao giờ** cho nút phá hủy làm nút chính. Hủy đặt đầu hàng.
- Nút phá hủy dùng đỏ hệ thống.
- Thêm dấu ba chấm vào nhãn nút khi nút mở cửa sổ hay màn khác.

## Danh sách và bảng — [lists-and-tables](https://developer.apple.com/design/human-interface-guidelines/lists-and-tables)
- Bấm tiêu đề cột để sắp; bấm lại đảo chiều. Cho đổi độ rộng cột.
- Bảng rộng nhiều cột: nền dòng xen kẽ.
- Tiêu đề cột là danh từ ngắn, không dấu câu cuối. Cắt chữ ở giữa giữ được hai đầu.
- Danh sách điều hướng giữ highlight dòng đang chọn.

## Thanh công cụ — [toolbars](https://developer.apple.com/design/human-interface-guidelines/toolbars)
- Tiêu đề cửa sổ dưới 15 ký tự, không dùng tên app làm tiêu đề.
- Tối đa ba nhóm mục; một hành động chính nổi bật ở cuối (phải).
- Mọi mục trên thanh công cụ cũng phải có ở chỗ khác (thanh có thể ẩn).

## Cảnh báo — [alerts](https://developer.apple.com/design/human-interface-guidelines/alerts)
- Dùng hộp cảnh báo tiết kiệm. Chỉ để báo tin thì dùng chỉ báo tại chỗ.
- Không hỏi lại cho thao tác thường gặp hoàn tác được; có hỏi cho thao tác phá hủy hiếm, không hoàn tác được. Không hiện cảnh báo lúc khởi động.
- Tiêu đề không chung chung ("Lỗi"), tối đa hai dòng; tối đa ba nút; nhãn nút một hai chữ, bắt đầu bằng động từ; tránh "OK", "Có/Không"; Hủy không phải nút mặc định. Esc đóng hộp.

## Biểu đồ — [charts](https://developer.apple.com/design/human-interface-guidelines/charts)
- Ý chính nằm ở tiêu đề hoặc phụ đề biểu đồ.
- Cột để so hạng mục; đường cho xu hướng; điểm cho giá trị riêng lẻ. Cột có gốc 0.
- Vạch lưới nhạt, thưa; nhãn trục ngắn.
- Mỗi phần tử quan trọng có nhãn đọc nêu giá trị, không nêu màu; ngày viết đầy đủ, có đơn vị. Hỗ trợ bàn phím. Không bắt tương tác mới thấy thông tin quan trọng.

## Màu — [color](https://developer.apple.com/design/human-interface-guidelines/color)
- Không dùng màu làm cách duy nhất để phân biệt, báo trạng thái hay báo khả năng tương tác. Một màu một nghĩa.
- Tô màu tiết chế, cho trạng thái hoặc hành động chính.

## Trợ năng — [accessibility](https://developer.apple.com/design/human-interface-guidelines/accessibility)
- Tương phản theo WCAG AA: chữ ≤ 17 pt 4.5:1; chữ ≥ 18 pt hoặc chữ đậm 3:1.
- Có dấu hiệu hình dạng hoặc icon ngoài màu.
- Truy cập đủ bằng bàn phím; không đè phím tắt của hệ thống.
- Tránh thành phần tự biến mất; ưu tiên đóng bằng thao tác rõ ràng.
- Tôn trọng giảm chuyển động.

## Thiết kế cho macOS — [designing-for-macos](https://developer.apple.com/design/human-interface-guidelines/designing-for-macos)
- Màn lớn cho phép ít cấp lồng nhau và ít hộp thoại hơn, mật độ thông tin thoải mái.
- Mọi lệnh có phím tắt (web: phím tắt cho lệnh hay dùng).
