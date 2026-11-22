# Việc hoãn lại

- source_spec: `_bmad-output/implementation-artifacts/spec-0-1-kiem-chung-dang-nhap-zalo.md`
  summary: Thêm kiểm tra trong `--selftest` rằng ba request S4 đặt proof đúng chỗ theo nhãn (`header-proof` có header, `query-proof` có tham số query, `no-proof` không có).
  evidence: Selftest chỉ kiểm HMAC; nếu proof gắn nhầm builder thì mọi lệnh Verification vẫn qua nhưng S4 ghi sai. Cần tách việc dựng request ra khỏi `callGraph`.
- source_spec: `_bmad-output/implementation-artifacts/spec-0-1-kiem-chung-dang-nhap-zalo.md`
  summary: Thêm kiểm tra rằng một biến thể Graph lỗi mạng hay timeout không làm hỏng kết quả của hai biến thể còn lại.
  evidence: Chạy tay với proxy hỏng chỉ cho thấy cả ba cùng lỗi mà response vẫn 200; chưa có ca chỉ một biến thể lỗi.
