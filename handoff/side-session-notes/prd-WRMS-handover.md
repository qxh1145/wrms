# Bàn giao: PRD WRMS (bmad-prd, intent create) — 23/10/2026

**Kết quả:** `_bmad-output/planning-artifacts/prds/prd-DATN-2026-10-23/prd.md` (status: final), kèm `addendum.md` và `.memlog.md` cùng thư mục.

## Cách chạy
- Chạy kiểu headless/fast path vì được giao từ session khác: không hỏi người dùng; mọi suy luận gắn `[ASSUMPTION]`, mọi điểm căng gắn `[NOTE FOR PM]`.
- Finalize đủ các bước: audit memlog, đối chiếu nguồn bằng 2 subagent, rubric review, triage, polish bằng bmad-review (structure, prose).
- Nguồn dùng: brief, addendum và memlog của brief; đơn đăng ký; research digest; doc Tóm tắt nghiệp vụ (artifact TCo4PkJ8LG8kGYh2rBBog2, đọc qua docs tool, rev 56).

## PRD có gì
- 44 FR theo 11 nhóm nghiệp vụ. FR-42 đến FR-44 thêm sau review, số nối tiếp.
- 7 UJ (hành trình giả định), 11 NFR, SM chính, SM nghiên cứu, SM đối trọng.
- 21 câu hỏi mở, mỗi câu có người chốt và hạn. 61 giả định, chia theo phường, GVHD, nhóm, kiến trúc.
- Nhãn `[CXM-1]` đến `[CXM-4]` trên mọi yêu cầu phụ thuộc bốn câu "Cần xác minh". §2 có bảng ánh xạ, đã kiểm chéo khớp với nhãn inline.
- §2.1 là hướng mặc định nếu phường chưa trả lời hoặc không duyệt trước 01/01/2027.

## Điểm PRD đổi hoặc thêm so với brief, nhóm cần đồng ý
1. Thêm trạng thái nhiệm vụ **Cancelled** (thu hồi, FR-43). Lý do: không có trạng thái này thì không giao lại được khi người nhận im lặng hoặc tài khoản bị khóa.
2. Thay chỉ số của brief cho kết quả 2 và 3. Các chỉ số cũ gần như luôn 100% theo thiết kế. SM-3 mới đo tỷ lệ nhiệm vụ đúng hạn; SM-4 mới đo tỷ lệ người gửi mở xem kết quả.
3. Thứ tự cắt giảm có thêm bước 3 đến 6, do PRD đề xuất. Bước 1 và 2 giữ theo brief.
4. Danh sách thay đổi cần báo GVHD tăng từ 2 lên 6 mục (§11).

## Việc tiếp theo hợp lý
`bmad-ux`, `bmad-architecture`, rồi `bmad-create-epics-and-stories`. Trước khi bắt đầu nên xử lý câu hỏi mở 14 (báo GVHD) và 15 (hướng mặc định).
