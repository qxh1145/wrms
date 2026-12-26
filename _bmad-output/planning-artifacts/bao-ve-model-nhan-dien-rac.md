# Tài liệu bảo vệ: model nhận diện rác (YOLOv8n)

Soạn ngày 26/12/2026, dùng để ôn trước khi ra hội đồng. Các con số lấy từ log huấn luyện, cấu hình, mã nguồn và PRD; nguồn ghi ở mục 11.

> **Trạng thái:** đã huấn luyện xong lúc 18:01 ngày 26/12/2026, đủ 60 vòng, mất 5,9 giờ. Phiên bản model: `yolov8n-de4d04027a1f`. Kết quả ở mục 7.2, **đọc kèm mục 7.3** trước khi trích số.

Cách dùng: đọc mục 1 để nói trôi chảy, mục 2 đến 7 để hiểu, mục 8 để chủ động nói hạn chế, mục 9 để luyện trả lời.

## 1. Nói trong một phút

> Khi người dân gửi ảnh rác, hệ thống cần biết trong ảnh có loại rác gì để gợi ý mức ưu tiên và cảnh báo nếu có rác nguy hại hoặc rác y tế. Nhóm dùng YOLOv8n, một model phát hiện vật thể nhỏ, đã học sẵn trên bộ ảnh COCO. Nhóm huấn luyện tiếp trên hơn 31 nghìn ảnh gộp từ 16 bộ dữ liệu công khai, chia thành 9 loại rác theo nhu cầu của phường. Trước khi huấn luyện, nhóm kiểm dữ liệu và bỏ khỏi phần chấm điểm 1.244 ảnh gần trùng, vì chúng làm điểm cao ảo. Model chỉ gợi ý, người của phường luôn là người quyết định. Với rác nguy hại, nhóm ưu tiên không bỏ sót hơn là không báo nhầm, vì cho người đi dọn nhầm chất nguy hại là lỗi khó khắc phục hơn. Trên tập test từ dữ liệu công khai, mAP50 đạt 0,891. Nhóm chưa đo trên ảnh thật của phường, nên chưa coi đây là độ chính xác khi vận hành.

## 2. Model làm gì trong hệ thống

1. Người dân gửi phản ánh kèm ảnh. Phản ánh vào Hàng chờ ngay, không đợi AI (FR-12).
2. AI Module chạy nền, nhận ảnh và trả về: có loại rác nào, độ tin cậy cao nhất của từng loại, và nhóm của loại đó.
3. Quy tắc do nhóm viết đổi danh sách loại rác thành Mức gợi ý Thấp, Trung bình hoặc Cao (FR-11).
4. Ảnh có rác nguy hại hoặc y tế làm hệ thống tạo Cờ nguy hại "Chờ xác nhận" và tạm khóa giao việc (FR-50, FR-53).
5. Admin hoặc cán bộ phường xác nhận hoặc gỡ cờ. AI không tự quyết định (PRD §8.2).

| Model này làm | Model này không làm |
| --- | --- |
| Tìm 9 loại rác trong ảnh | Lọc ảnh không hợp lệ (việc của CLIP) |
| Cho biết độ tin cậy từng loại | Gom phản ánh cùng một chỗ |
| Đưa đầu vào cho quy tắc ưu tiên | Quyết định mức ưu tiên cuối, từ chối phản ánh |

**Mức độ tích hợp ngày 26/12/2026 (phải nói đúng):** mã nạp model và hàm nhận diện đã có, `GET /health` trả phiên bản model. Nhưng `POST /v1/analyze` vẫn trả kết quả giả lập (`mock_analysis`). Mức gợi ý (Story 3.6), nhãn nguy hại (3.7), đánh giá trên ảnh Hòa Xuân (3.10) và chọn ngưỡng (3.11) chưa làm.

## 3. Vì sao chọn YOLOv8n

**Vì sao phát hiện vật thể, không phân loại ảnh?** Một ảnh phản ánh thường có nhiều loại rác cùng lúc. Phân loại ảnh thông thường chỉ cho một nhãn cho cả ảnh. Phát hiện vật thể tìm được nhiều loại và chỉ ra chỗ có vật, nên cán bộ thấy được lý do của gợi ý.

**Vì sao bản `n` (nano)?**

| Bản | mAP50-95 trên COCO | Tham số | Phép tính (tỷ FLOPs) |
| --- | ---: | ---: | ---: |
| **YOLOv8n** | 37,3 | 3,2 triệu | 8,7 |
| YOLOv8s | 44,9 | 11,2 triệu | 28,6 |
| YOLOv8m | 50,2 | 25,9 triệu | 78,9 |

- Nhóm đã chốt bản demo chạy trên một VPS tại Việt Nam và suy luận bằng CPU (điểm mở M3 của kiến trúc), nên cần model nhẹ. Đổi lại, bản `n` kém chính xác hơn bản lớn.
- Ảnh không được gửi ra dịch vụ AI bên ngoài (NFR-8), nên model phải chạy được trên server của dự án.
- YOLOv8n đã ghi trong đơn đăng ký đề tài (chốt ngày 13/11/2026).
- Phần gọi YOLO nằm gọn trong `services/ai/pipelines`, nên đổi sang model khác chỉ phải sửa một chỗ.

**Điểm yếu cần nhận thẳng:** nhóm chưa huấn luyện model khác trên cùng dữ liệu để so sánh. Lý do chọn dựa trên số công bố và điều kiện chạy, chưa dựa trên thực nghiệm của nhóm.

## 4. Model hoạt động thế nào

Ảnh được đưa về 640×640, đi qua mạng **một lần**, và ra thẳng các khung kèm loại rác. Tên YOLO (You Only Look Once) xuất phát từ đó.

| Phần | Lớp trong mạng | Việc làm |
| --- | --- | --- |
| Backbone (thân) | 0–9: Conv, C2f, SPPF | Rút đặc trưng: từ cạnh, màu, đến hình dạng vật |
| Neck (cổ) | 10–21: phóng to, ghép, thu nhỏ | Trộn đặc trưng nhiều cỡ, để thấy cả vật nhỏ lẫn vật lớn |
| Head (đầu) | 22: Detect | Dự đoán khung và loại rác |

- **Ba lưới dự đoán:** 80×80, 40×40, 20×20 ô, tổng cộng 8.400 vị trí. Lưới dày lo vật nhỏ, lưới thưa lo vật lớn.
- **Mỗi vị trí cho 73 số:** 64 số cho khung (4 cạnh × 16) và 9 số cho 9 loại rác.
- **Anchor-free:** model đoán thẳng khoảng cách từ ô tới bốn cạnh, không cần bộ khung mẫu định sẵn như các bản YOLO cũ.
- **Đầu tách nhánh:** một nhánh lo khung, một nhánh lo loại rác, vì hai việc cần đặc trưng khác nhau.
- **NMS:** nhiều ô cùng chỉ một vật thì chỉ giữ khung có độ tin cậy cao nhất.
- **Bước cuối do nhóm viết:** với mỗi loại rác, chỉ lấy độ tin cậy cao nhất trong ảnh. Nghiệp vụ cần "ảnh có pin không", không cần "có mấy viên pin".

**Kích thước thật của model nhóm train:** 3.139.947 tham số, 8,76 GFLOPs. Log in ra 3.012.603 vì in *trước* khi nạp trọng số gốc. Khi nạp, thư viện giữ nhánh phân loại rộng 80 kênh của bản gốc để không mất những gì đã học, nên số thật lớn hơn. Con số 3.139.947 được đếm trực tiếp trên file trọng số. Khi chấm điểm, log ghi 3.134.651 tham số và 8,6 GFLOPs, vì thư viện gộp bớt lớp cho chạy nhanh hơn.

## 5. Huấn luyện

### 5.1 Đây là học có giám sát, không phải học tăng cường

- **Học có giám sát:** mỗi ảnh có sẵn đáp án (khung và loại rác), model học để dự đoán giống đáp án. Nhóm làm cách này.
- **Học tăng cường:** model tự thử hành động và nhận điểm thưởng. Dự án **không** dùng.
- Tên đúng: **học chuyển giao (transfer learning), tinh chỉnh (fine-tuning) YOLOv8n**.

"Train lại từ đầu" ở dự án này nghĩa là bắt đầu lại từ `yolov8n.pt` gốc, **không** phải khởi tạo ngẫu nhiên. Model gốc đã học 80 loại vật trên COCO, nên đã biết cạnh, hình khối, chất liệu. Log ghi nạp được 349/355 phần trọng số. Sáu phần còn lại là lớp cuối của nhánh phân loại (trọng số và độ lệch ở ba lưới), phải học mới vì đổi từ 80 loại sang 9 loại.

### 5.2 Cấu hình

| Thông số | Giá trị | Ý nghĩa, lý do |
| --- | --- | --- |
| Cỡ ảnh | 640 | Bằng cỡ model gốc đã học. Lớn hơn thì thấy vật nhỏ tốt hơn nhưng chậm và tốn bộ nhớ |
| Số vòng (epoch) | tối đa 60, đã chạy đủ 60 | Một vòng là xem hết tập train một lần |
| Dừng sớm | 20 vòng | 20 vòng liền không khá hơn trên val thì dừng, để tránh học vẹt |
| Batch | 16 | Vừa bộ nhớ GPU 4 GB. Cộng dồn 4 batch rồi mới cập nhật, nên tương đương 64 |
| Bộ tối ưu | MuSGD, tốc độ học 0,01 | Thư viện tự chọn vì có hơn 10.000 bước cập nhật (khoảng 26.000) |
| Tốc độ học | Tăng dần 3 vòng đầu, rồi giảm thẳng về 1% | Đầu tránh sốc trọng số cũ, cuối tinh chỉnh nhẹ |
| Seed | 3505 | Để chạy lại gần giống. Không giống tuyệt đối vì tắt chế độ tất định cho nhanh |
| AMP | Bật | Tính bằng số 16 bit ở chỗ an toàn, nhanh hơn và ít tốn bộ nhớ |

**MuSGD** là SGD có quán tính kết hợp Muon. Muon chỉnh ma trận cập nhật cho các hướng học cân bằng hơn, không để vài hướng lấn át. Riêng nhánh phân loại học nhanh gấp 3 (0,03) vì có phần phải học mới.

**Tăng cường dữ liệu** (tạo biến thể mỗi lần đưa ảnh vào, chỉ áp cho tập train):

- Ghép 4 ảnh thành 1 (mosaic), tắt ở 10 vòng cuối để model quen ảnh thật.
- Đổi màu, độ sáng; dịch tối đa 10%; phóng to, thu nhỏ tối đa 50%; lật ngang với xác suất 50%.
- Không lật dọc, không xoay.

### 5.3 Hàm mất mát

Tổng có trọng số của ba phần:

| Phần | Hệ số | Phạt điều gì |
| --- | ---: | --- |
| Khung (CIoU) | 7,5 | Khung lệch: phần chồng lấn, khoảng cách tâm, tỷ lệ cạnh |
| Loại rác (BCE) | 0,5 | Đoán sai loại. Tính riêng từng loại, nên các loại không loại trừ nhau |
| DFL | 1,5 | Vị trí từng cạnh. Model đoán phân bố trên 16 mức thay vì một số |

**Ô nào chịu trách nhiệm cho vật nào?** Bộ gán Task-Aligned chấm mỗi ô theo điểm phân loại^0,5 × IoU^6, rồi lấy tối đa 10 ô tốt nhất cho mỗi vật. Cách này chọn ô vừa đoán đúng loại vừa đặt khung chuẩn.

## 6. Dữ liệu

### 6.1 Quy mô sau khi làm sạch

31.548 ảnh: train 28.194 (89,4%), val 2.010 (6,4%), test 1.344 (4,3%).

| Loại rác | Nhóm | Nhãn train | Nhãn val | Nhãn test | Nguồn ảnh train |
| --- | --- | ---: | ---: | ---: | --- |
| Rác thường | Thường | 30.179 | 1.475 | 952 | 6 bộ |
| Rác xây dựng | Xây dựng | 10.777 | 733 | 755 | **1 bộ** (CODD) |
| Rác cồng kềnh | Cồng kềnh | 1.249 | 195 | 63 | 2 bộ |
| Pin | Nguy hại | 8.896 | 856 | 476 | 4 bộ |
| Ắc quy | Nguy hại | 3.013 | 138 | 157 | **1 bộ** |
| Bóng đèn huỳnh quang | Nguy hại | **195** | 11 | **6** | **1 bộ** |
| Bơm tiêm | Y tế | 1.064 | 116 | 127 | 2 bộ (97% từ một bộ) |
| Bông băng | Y tế | **147** | 19 | 34 | 2 bộ |
| Chai lọ thuốc | Y tế | 1.187 | 136 | 74 | **1 bộ** |

Chưa có lớp cho **chai, can hóa chất** và **kim tiêm rời**, dù FR-50 có liệt kê.

### 6.2 Vai trò ba tập

- **Train:** model học từ đây.
- **Val:** chấm sau mỗi vòng để chọn bản tốt nhất và quyết định dừng sớm.
- **Test:** chỉ chấm một lần ở cuối. Không dùng để chọn gì cả, nên công bằng hơn val.

Ảnh tăng cường của cùng một ảnh gốc luôn nằm cùng một tập.

### 6.3 Nhóm đã làm sạch gì

| Vấn đề tìm thấy | Cách xử lý | Số ảnh |
| --- | --- | ---: |
| Ảnh val/test gần giống ảnh train hoặc giống nhau | Bỏ khỏi val/test | 1.244 (27% của val và test trước khi lọc) |
| Ảnh không có nhãn nhưng thật ra có pin, có rác (xem tay 11/12 ảnh) | Bỏ | 1.511 |
| Ảnh TACO theo giấy phép ODbL | Bỏ, chờ nhóm quyết định | 466 |
| Ảnh chỉ còn một phần nhãn sau khi gộp lớp | Bỏ ở hai bộ codd, illegal-dumping-au | 247 |
| Ảnh chụp liên tiếp ở bộ CODD | Chia theo khối 50 ảnh liền nhau | — |

**Cách tìm ảnh gần trùng:** mỗi ảnh được rút thành một "vân tay" 64 bit (pHash) và một ảnh thu nhỏ 16×16. Hai ảnh bị coi là gần trùng khi vân tay lệch không quá 4 bit **và** độ tương quan ảnh thu nhỏ từ 0,9 trở lên. Có xét cả ảnh lật ngang. Kiểm tay 10 cặp ngẫu nhiên thì cả 10 đúng.

**Vì sao việc này quan trọng?** Ảnh thi trùng ảnh học thì điểm cao là do nhớ, không phải do hiểu. Đây là rò rỉ dữ liệu (data leakage). Bản train cũ (11 bộ dữ liệu) có mAP50 val 0,889, nhưng dùng cách chia cũ, chưa lọc ảnh gần trùng. Khi kiểm cách chia cũ trên 16 bộ, khoảng 20% ảnh val/test gần trùng ảnh train. Vì vậy 0,889 rất có thể cao hơn thực tế và không so được với lần này.

### 6.4 Nhãn sai còn lại

Sau khi train xong, 8.536 ảnh gốc của 7 bộ rác thường và rác cồng kềnh được quét lại. Model chỉ ra ảnh đáng ngờ, rồi trợ lý AI xem từng ảnh và phân nhóm. Kết quả: **30 ảnh đang ghi nhãn "rác thường" cần xem lại.**

> **Việc của nhóm trước khi trích số này:** tự mở 30 ảnh và xác nhận. Tới lúc soạn tài liệu, chưa có thành viên nào kiểm danh sách.

| Nhóm | Số ảnh | Ví dụ | Hướng xử lý |
| --- | ---: | --- | --- |
| A. Rác y tế, đã có lớp | 12 | Bơm tiêm, gạc dính máu, lọ thuốc | Vẽ lại nhãn |
| B. Rác y tế, chưa có lớp phù hợp | 9 | Ống máu, túi máu, vỉ thuốc | Bỏ ảnh hoặc thêm lớp |
| C. Nguy hại, chưa có lớp phù hợp | 5 | Thùng hóa chất, thùng sơn, bình gas | Để dành cho lớp hóa chất, hoặc bỏ ảnh |
| D. Không chắc | 4 | Bao bì giống đồ y tế | Nhóm xem và quyết định |

- **Chưa sửa nhãn nào.** Lần train 26/12 đã học và chấm với các nhãn sai này.
- Tập train chỉ có 17 bản ảnh thuộc nhóm A và B, nên nhãn sai nhiều khả năng không phải lý do chính khiến model yếu với đống rác y tế. Lý do hợp lý hơn là thiếu ảnh đống rác y tế có nhãn đúng: chỉ 16/1.978 ảnh train y tế có từ 5 vật y tế trở lên. Nhóm chưa làm thí nghiệm để khẳng định điều này.
- Trong nhóm A có một ảnh xuất hiện ở cả hai bộ, nên thực tế là 11 cảnh khác nhau.
- **Giới hạn của lần quét:** hai bộ `garbage-zgdc2` và `garbage-dumping` được xem gần hết, nhưng ở cỡ ảnh nhỏ. Năm bộ còn lại chỉ được xem những ảnh bị nghi ngờ. Vật bé lẫn trong đống rác vẫn có thể bị sót.

## 7. Đánh giá

### 7.1 Hiểu các thước đo

Ví dụ: có 100 viên pin. Model báo 110 lần, đúng 90 lần.

- **Recall = 90/100 = 90%:** tìm được bao nhiêu phần vật thật. Recall thấp là **bỏ sót**.
- **Precision = 90/110 = 82%:** báo thì đúng bao nhiêu phần. Precision thấp là **báo nhầm**.
- **IoU:** phần chồng nhau chia cho phần gộp lại của khung đoán và khung thật. Từ 0 đến 1.
- **AP:** diện tích dưới đường precision–recall khi quét qua mọi ngưỡng tin cậy, tính cho một loại rác.
- **mAP50:** trung bình AP của 9 loại, khung chồng từ 50% trở lên là đúng.
- **mAP50-95:** trung bình AP ở 10 mức IoU từ 50% đến 95%. Khó hơn vì đòi khung khít.

**mAP50 = 0,8 không có nghĩa là "đúng 80% số ảnh".** Đây là điểm tổng hợp trên nhiều ngưỡng.

#### Ngưỡng tin cậy

**Ngưỡng tin cậy là mức điểm tối thiểu để một kết quả được chấp nhận.** Mỗi khi thấy một vật, model tự chấm từ 0 đến 1 xem nó chắc đến đâu. Với ngưỡng 0,25, "Bơm tiêm 0,48" được giữ, còn "Bơm tiêm 0,21" bị bỏ qua.

| | Bỏ sót | Báo nhầm | Recall | Precision |
| --- | --- | --- | --- | --- |
| Ngưỡng **thấp** | Ít hơn | Nhiều hơn | Tăng | Thường giảm |
| Ngưỡng **cao** | Nhiều hơn | Ít hơn | Giảm | Thường tăng |

- **Không có ngưỡng đúng cho mọi việc.** Chọn ngưỡng là chọn chấp nhận lỗi nào nhiều hơn.
- **Rác nguy hại và y tế cần ngưỡng thấp** (FR-50). Báo nhầm thì cán bộ mất công gỡ cờ. Bỏ sót thì người đi dọn có thể gặp nguy hiểm.
- **Nhưng không hạ quá thấp.** Cờ sai nhiều thì cán bộ quen bỏ qua cảnh báo, nên phải theo dõi tỷ lệ cờ bị gỡ (SM-C5).
- **Ngưỡng không nằm cứng trong model.** Theo kiến trúc, ngưỡng lưu trong bảng `setting`, Admin sửa được, và backend gửi kèm mỗi lần gọi AI. Ngưỡng loại rác (`wasteType`) và ngưỡng nguy hại (`hazard`) tách riêng. Đổi ngưỡng không phải huấn luyện lại.
- **Điểm tin cậy không phải xác suất đúng.** Model có thể chắc mà vẫn sai: ảnh đống bơm tiêm bị báo là pin với điểm 0,64 (mục 7.3).

Số đo ở từng ngưỡng nằm trong bảng "Theo ảnh" ở mục 7.2.

### 7.2 Kết quả trên tập test

**Theo từng vật** (1.344 ảnh test; precision và recall lấy ở ngưỡng có F1 cao nhất):

| Loại rác | Nhóm | Precision | Recall | mAP50 | mAP50-95 |
| --- | --- | ---: | ---: | ---: | ---: |
| Rác thường | Thường | 0,795 | **0,466** | **0,570** | 0,355 |
| Rác xây dựng | Xây dựng | 0,995 | 0,995 | 0,989 | 0,957 |
| Rác cồng kềnh | Cồng kềnh | 0,847 | 0,706 | 0,801 | 0,677 |
| Pin | Nguy hại | 0,953 | 0,943 | 0,976 | 0,900 |
| Ắc quy | Nguy hại | 0,902 | 0,898 | 0,932 | 0,839 |
| Bóng đèn huỳnh quang | Nguy hại | 0,940 | 1,000 | 1,000 | 0,842 |
| Bơm tiêm | Y tế | 0,902 | 0,795 | 0,898 | 0,641 |
| Bông băng | Y tế | 0,906 | 0,912 | 0,898 | 0,593 |
| Chai lọ thuốc | Y tế | 0,984 | 0,845 | 0,955 | 0,931 |
| **Trung bình 9 loại** | | **0,914** | **0,840** | **0,891** | **0,748** |

Trên val: mAP50 0,888 và mAP50-95 0,735. Val và test gần nhau, nên không thấy dấu hiệu chọn model quá khớp với val.

**Theo ảnh** (câu hỏi "ảnh này có rác nguy hại hoặc y tế không?", đúng cách hệ thống dùng model):

| Ngưỡng tin cậy | Bỏ sót (731 ảnh có) | Báo nhầm (613 ảnh không có) |
| ---: | ---: | ---: |
| 0,10 | 4 (0,5%) | 9 (1,5%) |
| 0,25 | 9 (1,2%) | 5 (0,8%) |
| 0,50 | 25 (3,4%) | 2 (0,3%) |
| 0,75 | **119 (16,3%)** | 1 (0,2%) |

Ngưỡng `hazard` 0,750 trong file mẫu của hợp đồng API sẽ bỏ sót khoảng 1/6 số ảnh nguy hại. Khi chọn ngưỡng thật (Story 3.11), nên bắt đầu thử từ vùng 0,10 đến 0,25.

**Không nói "model chỉ bỏ sót 1% rác nguy hại".** Con số này lạc quan hơn thực tế, lý do ở mục 7.3.

### 7.3 Đọc kết quả thế nào cho đúng

- **Bảng theo ảnh dễ hơn thực tế.** Trong val và test, ảnh nguy hại, y tế và ảnh rác khác đến từ các bộ dữ liệu **hoàn toàn tách nhau**: xét theo nhãn, không bộ nào có cả hai. Model có thể phân biệt nhờ kiểu ảnh (chụp gần trong nhà so với ngoài đường), không hẳn nhờ nhận ra vật.
- **Vật nhỏ bị bỏ sót nhiều.** Khi vật nguy hại lớn nhất chiếm dưới 2% ảnh, model bỏ sót 9/15 ảnh ở ngưỡng 0,25 (gộp val và test). Mẫu ít, nhưng đây là kiểu ảnh người dân hay chụp. Trong khi đó 491/731 ảnh nguy hại, y tế của test có vật chiếm từ 40% ảnh trở lên.
- **Model chưa nhận ra đống rác y tế.** Trong 8 ảnh nhóm A (mục 6.4) nằm ở val và test, model không báo loại rác y tế nào ở ngưỡng 0,25 (**0/8**). Điểm bơm tiêm cao nhất chỉ 0,21. Mẫu ít, nhưng cả 8 ảnh đều sai.
- **Một ví dụ thật nên kể:** một trong 8 ảnh đó là đống bơm tiêm vứt ngoài trời, bộ gốc chỉ ghi nhãn "rác". Model báo pin 0,64 và bơm tiêm 0,21. Cờ vẫn bật, nhưng sai nhóm. Ví dụ này cho thấy cả hai việc: nhãn công khai có chỗ sai, và model còn yếu với rác y tế ngoài trời.
- **Nhãn sai làm bảng theo ảnh đẹp hơn một chút.** Nếu tính 3 ảnh nhóm A của tập test là rác y tế, số bỏ sót ở ngưỡng 0,25 là 11/734 (1,5%) thay vì 9/731, còn báo nhầm là 4/610 thay vì 5/613. Bảng ở mục 7.2 vẫn giữ số đo theo nhãn gốc.
- **Rác thường có recall theo vật thấp (0,466)** vì đống rác khó đếm và mỗi bộ vẽ khung một kiểu. Tính theo ảnh thì khá hơn: bỏ sót 20/462 ảnh (4,3%) ở ngưỡng 0,25.
- **Rác xây dựng 0,989** đến từ một bộ duy nhất, ảnh chụp liên tiếp ở một cơ sở tái chế. Đừng dùng điểm này để nói model giỏi với xà bần ven đường.
- Tập test chỉ có **6 bóng đèn huỳnh quang**. Đúng cả 6 thì recall ghi 100%, nhưng khoảng tin cậy 95% vẫn là 61% đến 100%. Con số này không kết luận được gì.
- Bông băng có 34 nhãn test. Đúng 31/34 là 91%, khoảng tin cậy 95% là 77% đến 97%.
- mAP lấy trung bình 9 loại ngang nhau, nên loại ít ảnh vẫn kéo điểm chung lên xuống mạnh. Luôn trình bày kèm bảng từng loại.
- Test lấy từ dữ liệu công khai, không phải ảnh Hòa Xuân. Điểm này là "model học tốt đến đâu", chưa phải "chạy ở phường tốt đến đâu".

## 8. Hạn chế nên chủ động nói trước

1. **Chưa kiểm trên ảnh Hòa Xuân.** Ảnh thực tế có thể khác nhiều về ánh sáng, góc chụp, kiểu rác.
2. **Bốn loại chỉ đến từ một bộ dữ liệu.** Model có thể nhận ra "kiểu ảnh" của bộ đó thay vì nhận ra vật.
3. **Nhiều ảnh nguy hại là ảnh chụp gần.** Khung ắc quy chiếm trung vị 43% ảnh, bông băng 67%. Người dân thường chụp xa hơn, vật sẽ nhỏ hơn nhiều.
4. **Mất cân bằng lớp.** Rác thường nhiều gấp 205 lần bông băng, và lần train này chưa bù trọng số theo lớp.
5. **Thiếu hai loại nguy hiểm:** chai hóa chất và kim tiêm rời.
6. **Không có ảnh sạch trong tập train.** Vì vậy chưa đo được model báo nhầm bao nhiêu trên ảnh đường phố không có rác.
7. **Mới train một lần, một seed.** Chưa biết kết quả dao động bao nhiêu giữa các lần.
8. **Chưa so sánh với model khác** trên cùng dữ liệu.
9. **Chưa nhận ra đống rác y tế.** Model sai cả 8/8 ảnh kiểu này trong val và test (mục 7.3).
10. **Còn nhãn sai trong dữ liệu.** 30 ảnh "rác thường" cần xem lại, chưa sửa (mục 6.4).

## 9. Câu hỏi hội đồng có thể hỏi

### Về đóng góp và lựa chọn

**1. Dùng YOLO có sẵn thì nhóm đóng góp gì?**
Nhóm không tạo kiến trúc mới. Phần của nhóm là xác định 9 loại rác theo nghiệp vụ của phường, gộp 16 bộ dữ liệu có cách đặt nhãn khác nhau, phát hiện và loại ảnh trùng giữa train và test, dựng quy trình chạy lại được, và gắn kết quả vào quy trình có người xác nhận.

**2. Vì sao không dùng bản YOLO mới hơn?**
Đề tài đã đăng ký YOLOv8n và bản này đủ nhẹ để chạy trên server không GPU. Phần model được tách riêng nên thay được. Nhóm chưa so sánh thực nghiệm nên không khẳng định YOLOv8n là tốt nhất.

**3. Vì sao không gọi ChatGPT hay Gemini cho nhanh?**
Ảnh phản ánh có thể chứa nhà cửa, biển số, khuôn mặt, và dự án cam kết không gửi ảnh ra dịch vụ AI ngoài (NFR-8). Ngoài ra dịch vụ ngoài tốn phí theo lượt và có thể đổi hành vi mà nhóm không kiểm soát được.

**4. Sao không dùng Faster R-CNN hay Transformer?**
Faster R-CNN xử lý hai bước, thường nặng hơn. Model Transformer thường cần nhiều tài nguyên hơn bản nano. Hệ thống cần chạy trên CPU nên nhóm ưu tiên model nhẹ. Nhóm chưa tự đo các model đó.

**5. YOLOv8 có bài báo không?**
Không có bài báo chính thức. Ultralytics công bố bằng mã nguồn và tài liệu, phát hành ngày 10/01/2023. Khi trích dẫn thì dẫn phần mềm Ultralytics.

### Về huấn luyện

**6. Đây có phải học tăng cường không?**
Không. Đây là học có giám sát, cụ thể là tinh chỉnh model đã học sẵn. Xem mục 5.1.

**7. Có đóng băng lớp nào không?**
Không đóng băng backbone; toàn bộ mạng cùng học. Chỉ lớp DFL cố định, vì nó là phép tính trung bình có trọng số định sẵn.

**8. Làm sao biết model không học vẹt (overfitting)?**
Theo dõi loss của train và val: train tiếp tục giảm mà val tăng là dấu hiệu học vẹt. Lần này loss phân loại trên val giảm từ 0,836 (vòng 30) xuống 0,784 (vòng 60), không tăng lại. Loss khung gần như đứng yên từ vòng 40 (0,871 và 0,869). Vòng tốt nhất trùng vòng cuối (60). mAP50 trên test (0,891) gần bằng val (0,888). Điều này chưa loại trừ việc model quen "kiểu ảnh" của các bộ dữ liệu, xem mục 7.3.

**9. Bản tốt nhất được chọn theo tiêu chí nào?**
Theo mAP50-95 trên val, là mặc định của thư viện. Nhóm biết tiêu chí này không trùng hẳn với nghiệp vụ, vì nó thưởng khung khít trong khi hệ thống chỉ cần biết ảnh có loại rác nào. Vì vậy nhóm đo thêm tỷ lệ bỏ sót theo ảnh cho nhóm nguy hại và y tế.

**10. Laptop yếu có làm model kém đi không?**
Chủ yếu làm chậm. RTX 3050 4 GB giới hạn batch ở 16, nhưng gradient được cộng dồn 4 batch trước mỗi lần cập nhật nên tương đương 64.

**11. Lệch 205 lần giữa các lớp thì xử lý sao?**
Lần này chưa bù trọng số. Nhóm báo điểm từng loại thay vì chỉ điểm chung để không che loại yếu. Bước tiếp theo là bổ sung dữ liệu cho loại thiếu, vì tăng trọng số cho 147 nhãn không tạo thêm sự đa dạng.

### Về dữ liệu

**12. Vì sao chia 89/6/4 mà không phải 80/10/10?**
Nhiều bộ đã có sẵn cách chia và nhóm giữ nguyên. Sau đó 1.244 ảnh gần trùng bị bỏ khỏi val và test, nên hai tập này nhỏ lại. Nhóm chọn tập chấm nhỏ mà sạch hơn là to mà trùng.

**13. Làm sao chắc là hết ảnh trùng?**
Không chắc tuyệt đối. Cách này bắt được ảnh đăng lại, đổi cỡ, nén lại, lật ngang. Ảnh chụp cùng vật từ góc khác có thể lọt. Vì vậy ảnh tự chụp ở Hòa Xuân mới là phép kiểm đáng tin hơn.

**14. Ảnh không nhãn thường giúp giảm báo nhầm, sao lại bỏ?**
Đúng, nếu ảnh thật sự không có vật. Nhưng nhóm xem tay 12 ảnh thì 11 ảnh có pin hoặc rác mà không được đánh nhãn. Giữ lại là dạy model rằng pin là nền. Hướng đúng là thêm ảnh sạch đã kiểm tay.

**15. Vì sao không dùng ảnh thật của người dân để train?**
Vì quyền riêng tư. Kiến trúc đang đặt giả định: không dùng ảnh phản ánh thật để huấn luyện hay đánh giá cho tới khi phường trả lời về việc này (AD-15).

**16. Ảnh nước ngoài có dùng được cho Việt Nam không?**
Học được đặc điểm chung của vật như pin, bơm tiêm. Nhưng bối cảnh đường phố khác nên điểm có thể giảm. Đó là lý do câu hỏi nghiên cứu RQ-1 đo trên ảnh Hòa Xuân.

**17. Dữ liệu có hợp pháp không?**
Mỗi bộ được ghi nguồn, phiên bản, mã SHA-256 và giấy phép trong `MODELS.md`; phần lớn theo CC BY 4.0, phải ghi công tác giả. Hai bộ có lẫn ảnh stock, và nhóm cho biết đã mua các ảnh đó. **Chuẩn bị sẵn hóa đơn và điều khoản, vì mua ảnh stock chưa chắc bao gồm quyền dùng để huấn luyện AI.**

### Về kết quả và ứng dụng

**18. Độ chính xác bao nhiêu phần trăm?**
Đừng trả lời một con số. Câu mẫu: *"Trên 1.344 ảnh test từ dữ liệu công khai, mAP50 là 0,891. Nhóm nguy hại có recall trung bình 0,947, nhóm y tế 0,851, còn rác thường chỉ 0,466. Đây chưa phải kết quả trên ảnh Hòa Xuân, và nhóm dự đoán điểm thực tế sẽ thấp hơn."*

**19. Độ tin cậy 0,9 nghĩa là đúng 90%?**
Không. Đó là điểm model tự chấm, chưa hiệu chỉnh thành xác suất. Hệ thống chỉ dùng nó để xếp hạng và so với ngưỡng. Ví dụ model sai dù điểm khá cao: một đống bơm tiêm bị báo là pin với điểm 0,64.

**20. Vì sao ưu tiên recall cho rác nguy hại?**
Bỏ sót thì cán bộ có thể đi dọn mà không biết có chất nguy hại. Báo nhầm thì mất công người gỡ cờ. Nhưng báo nhầm quá nhiều làm cán bộ quen bỏ qua cảnh báo, nên phải theo dõi cả tỷ lệ cờ bị gỡ (SM-C5).

**21. AI sai thì ai chịu trách nhiệm?**
AI chỉ gợi ý, người của phường quyết định. Mức cuối do cán bộ đặt, và chạy lại AI không ghi đè mức đó.

**22. AI hỏng thì hệ thống có dừng không?**
Không. Phản ánh vẫn vào Hàng chờ với nhãn "chưa phân tích", cán bộ tự xem ảnh (FR-12).

**23. Chạy mất bao lâu?**
Yêu cầu là 95% phản ánh có kết quả trong 2 phút (NFR-2, còn là giả định). Đo thử riêng bước YOLO trên CPU laptop (i5-12450H, 40 ảnh): trung vị 61 đến 93 mili giây một ảnh. Chưa đo trên VPS và chưa đo cả chuỗi xử lý, việc đó thuộc Story 3.8.

**24. Nếu ảnh có loại rác model chưa học thì sao?**
Model có thể bỏ qua hoặc nhận nhầm sang loại gần giống. Chai hóa chất và kim tiêm rời hiện thuộc trường hợp này, nên cán bộ vẫn phải xem ảnh và gắn cờ tay được.

**25. Sau này cải thiện thế nào?**
Sửa các nhãn sai đã tìm thấy, bổ sung dữ liệu cho loại thiếu (trước hết là đống rác y tế), thêm ảnh sạch, đánh giá trên ảnh Hòa Xuân, chọn ngưỡng theo số đo, rồi thử model khác trên cùng tập test.

**26. Ngưỡng tin cậy đặt bao nhiêu, vì sao?**
Nhóm chưa chốt, việc này thuộc Story 3.11. Trên tập test, hạ ngưỡng từ 0,75 xuống 0,25 làm số ảnh nguy hại, y tế bị bỏ sót giảm từ 119 xuống 9 trên 731 ảnh, còn báo nhầm chỉ tăng từ 1 lên 5 trên 613 ảnh. Vì vậy nhóm định bắt đầu thử từ vùng 0,10 đến 0,25. Ngưỡng cuối phải chọn trên ảnh Hòa Xuân và ảnh sạch không có rác, rồi báo kết quả trên một tập ảnh khác, để không tự chấm điểm cho mình.

**27. Nhãn của các bộ dữ liệu công khai có đúng hết không?**
Không. Lần quét lại 8.536 ảnh tìm thấy 30 ảnh "rác thường" cần xem lại, trong đó 12 ảnh thấy rõ bơm tiêm, gạc hoặc lọ thuốc. Các nhãn này chưa được sửa trong lần train 26/12. Tính lại với 3 ảnh thuộc tập test thì số ảnh bỏ sót tăng từ 9/731 lên 11/734. Lần quét không xem kỹ mọi ảnh, nên nhóm không khẳng định đã hết nhãn sai.

**28. Người dân chụp một đống rác y tế thì model có nhận ra không?**
Hiện tại chưa. Trong 8 ảnh kiểu này ở val và test, model không báo rác y tế ở ảnh nào (ngưỡng 0,25). Trong 1.978 ảnh train có nhãn y tế, 96% chỉ có 1 hoặc 2 vật được gán nhãn, và chỉ 16 ảnh có từ 5 vật trở lên. Model gần như chưa được học cảnh cả đống. Vì vậy cán bộ vẫn phải xem ảnh và gắn cờ tay được. Bước tiếp theo là thêm ảnh đống rác y tế có nhãn đúng rồi train lại.

## 10. Những câu không nên nói

| Đừng nói | Vì sao | Nên nói |
| --- | --- | --- |
| "Nhóm dùng học tăng cường" | Sai khái niệm | "Tinh chỉnh model có sẵn, học có giám sát" |
| "Train từ số 0" | Có dùng trọng số COCO | "Huấn luyện lại từ trọng số gốc `yolov8n.pt`" |
| "Model đúng 89%" | 0,891 là mAP50, không phải "tỷ lệ đúng". Bản cũ cũng ra 0,889 nhưng đo trên val chưa lọc ảnh trùng, nên không so hai số này | "mAP50 trên test là 0,891", kèm bảng từng loại |
| "Chỉ bỏ sót 1% rác nguy hại" | Đo trên ảnh dễ, vật to, khác bộ dữ liệu (mục 7.3) | "Trên ảnh công khai thì thấp, với vật nhỏ thì còn bỏ sót nhiều" |
| "Model nhận được mọi loại rác nguy hại" | Thiếu chai hóa chất và kim tiêm rời | "Pin, ắc quy, bóng đèn huỳnh quang" |
| "YOLOv8n là model tốt nhất" | Chưa so sánh | "Phù hợp với điều kiện chạy CPU và nội bộ" |
| "AI tự động xử lý phản ánh" | Người quyết định | "AI gợi ý, cán bộ xác nhận" |

Không biết thì nói: *"Phần này nhóm chưa đo. Nhóm dự định kiểm bằng cách…"*. Câu này tốt hơn nhiều so với đoán một con số.

### Việc nên xong trước ngày bảo vệ

1. Đánh giá trên ảnh Hòa Xuân. Đây là phần hội đồng dễ hỏi sâu nhất.
2. Chụp thêm ảnh có vật nguy hại **nhỏ, ngoài trời, lẫn trong rác thường**, vì đây là chỗ model yếu nhất.
3. Nối model vào `POST /v1/analyze`, thay phần giả lập.
4. Huấn luyện ít nhất một model khác (ví dụ YOLOv8s) trên cùng dữ liệu để có bảng so sánh.
5. Đo thời gian cả chuỗi xử lý trên VPS thật (mới có số của riêng YOLO trên laptop).
6. Kiểm giấy phép ảnh stock, và ghi công tác giả các bộ CC BY 4.0.
7. Báo GVHD về chai hóa chất và kim tiêm: bổ sung dữ liệu hoặc sửa FR-50.
8. Tự xem lại 30 ảnh ở mục 6.4, sửa nhãn trước lần train sau, và thêm ảnh đống rác y tế có nhãn đúng.
9. Khi demo, dùng ảnh tự chụp chưa từng có trong dữ liệu, gồm cả một ảnh model làm sai để nói về hạn chế.

## 11. Nguồn để kiểm lại

| Nội dung | Nguồn |
| --- | --- |
| Vai trò AI, FR-11, FR-12, FR-50, §6, §8.2, NFR-2, NFR-8, SM-C5 | `prds/prd-DATN-2026-10-23/prd.md` |
| Lý do chọn model, giấy phép AGPL-3.0 (AD-23), ảnh thật (AD-15) | `architecture/architecture-DATN-2026-11-11/ARCHITECTURE-SPINE.md` |
| Danh sách dataset, giấy phép, bảng gộp lớp | `services/ai/MODELS.md`, `services/ai/pipelines/train/config.yaml` |
| Cách làm sạch và chia dữ liệu | `services/ai/pipelines/train/prepare_data.py`, `stats.md` của lần chuẩn bị dữ liệu 26/12/2026 |
| Cấu hình lần train | `args.yaml` và `train.log` của lần chạy `wrms-yolov8n-2026-12-26-16ds-clean` |
| Kết quả theo từng loại (7.2) | `services/ai/eval/reports/train-2026-12-26.md` |
| Kết quả theo ảnh, theo cỡ vật, thời gian CPU | Script `image_rates.py`, `small_objects.py`, `cpu_time.py` ở `D:\Software\wrms-train\scripts` (chưa đưa vào repo) |
| Nhãn sai còn lại (6.4), 8 ảnh rác y tế (7.3) | `.omc/artifacts/nhan-an-can-xem.csv` và `.jpg`; script `scan_hidden.py`, `hidden_report.py` ở `D:\Software\wrms-train\scripts` (chưa đưa vào repo) |
| Loss, bộ gán, bộ tối ưu, cách nạp trọng số | Mã nguồn `ultralytics` 8.4.234 |
| Điểm COCO, tham số, ngày phát hành | <https://docs.ultralytics.com/models/yolov8/> |

Các thay đổi về làm sạch dữ liệu ngày 26/12/2026 nằm ở [PR qxh1145/wrms#53](https://github.com/qxh1145/wrms/pull/53), chưa gộp vào `develop` lúc cập nhật tài liệu.
