# WRMS AI models

## CLIP

- Model: `openai/clip-vit-base-patch32`
- Library: `transformers`, Apache-2.0
- Weight/model license: verify and update before any real model is enabled.
- Dataset: evaluate on WRMS-approved local datasets only; dataset license must be recorded before use.

## YOLOv8n

- Model: Ultralytics `YOLOv8n`
- Package/license: AGPL-3.0
- Import boundary: only `pipelines/`
- Weight license: verify and update before any real model is enabled.
- Dataset: see "Dataset ứng viên" below; only datasets marked **dùng** may be used for training (Story 3.5).

### Quyết định M5 (AGPL-3.0)

- Ngày chốt: 27/11/2026 (người dùng chốt; không cần văn bản xác nhận riêng).
- Phạm vi: toàn bộ mã trên nhánh `main`, công bố theo AGPL-3.0 (AD-23 quy tắc 2).
- Điều kiện trước khi huấn luyện YOLOv8n: mục này có trong `MODELS.md` và gốc repo có `LICENSE` AGPL-3.0 (Story 0.5).

## Story 0.15 mock

The mock pipeline has no model, dataset or external inference dependency.

## Dataset ứng viên (Story 3.2)

> Trạng thái: **bản nháp, chờ nhóm duyệt.** Giấy phép ghi theo trang nguồn ngày 12/12/2026. Trước khi tải và huấn luyện, người tải mở lại trang nguồn và xác nhận giấy phép một lần nữa.

Quy tắc chọn: chỉ ghi **dùng** khi giấy phép cho phép sửa và phân phối lại, kể cả mục đích thương mại (CC0, CC BY 4.0, MIT, Apache-2.0, BSD). Bộ chỉ cho nghiên cứu, giáo dục hoặc phi thương mại bị **loại**, theo tinh thần AD-23 quy tắc 3, trừ khi nhóm và GVHD quyết định bằng văn bản. Dữ liệu CC BY 4.0 phải ghi công tác giả trong báo cáo và trong README của bộ dữ liệu đã gộp.

| Dataset | Nguồn tải | Định dạng / cỡ | Giấy phép | Quyết định | Lý do |
| --- | --- | --- | --- | --- | --- |
| TACO (Trash Annotations in Context) | <https://github.com/pedropro/TACO>, <http://tacodataset.org/>; bản xuất YOLO trên Roboflow: <https://universe.roboflow.com/mohamed-traore-2ekkp/taco-trash-annotations-in-context> | Detection + segmentation, COCO; bản Roboflow 1.499 ảnh | Annotation CC BY 4.0; ảnh dùng các giấy phép tự do (mỗi ảnh một giấy phép, ghi trong file annotation) | **Dùng** (R6) | Rác ngoài thực tế, giấy phép mở. Ghi chú: nghiên cứu nền nhận định ảnh không giống đường phố Việt Nam; kết quả trên bộ đánh giá Hòa Xuân sẽ cho thấy độ lệch. |
| TrashNet | <https://github.com/garythung/trashnet> | Phân loại, 2.527 ảnh, 6 lớp, nền trắng, một vật/ảnh | Chưa xác nhận | **Loại** | Không có bounding box, ảnh nền trắng không giống ảnh hiện trường; không dùng được cho YOLOv8n detection. |
| UrbanDumpSight | Không tìm được trang tải hoặc bài công bố công khai (tìm ngày 12/12/2026) | — | Không xác minh được | **Loại** (R6) | Không có link tải và giấy phép xác minh được. Mở lại nếu nhóm tìm được nguồn gốc từ nghiên cứu nền. |
| CODD (Construction and Demolition Waste Object Detection Dataset) | <https://data.mendeley.com/datasets/wds85kt64j/3> (DOI 10.17632/wds85kt64j.3) | Detection + polygon, PASCAL VOC; 3.129 ảnh, 16.545 vật, 10 lớp (gạch, bê tông, gạch men, gỗ, ống, nhựa, rác chung, xốp cách nhiệt, đá, tấm thạch cao) | CC BY 4.0 | **Dùng** | Nguồn duy nhất tìm được cho rác xây dựng với giấy phép mở. Ảnh chụp ở cơ sở tái chế (Síp), không phải lề đường: cần báo riêng độ chính xác lớp này trên bộ đánh giá. |
| Medical Waste (kiettuan, Roboflow) | <https://universe.roboflow.com/kiettuan/medical-waste-esp95-j2feq> | Detection, 122 ảnh; lớp gauze, swab, syringe | CC BY 4.0 | **Dùng** | Khớp trực tiếp bông băng, bơm tiêm. Bộ nhỏ, cần gộp với Medical Waste 4.0. |
| Medical Waste 4.0 (Annotated) | <https://www.kaggle.com/datasets/dsaivarun/medical-waste-dataset-annotated> | Detection, COCO và VOC; 13 lớp | CC BY 4.0 | **Dùng** (chờ kiểm danh sách lớp) | Bổ sung lớp y tế. Cần mở danh sách 13 lớp để xác định lớp nào map được vào bảng lớp bên dưới (đặc biệt chai lọ thuốc, kim tiêm). |
| SWiM3 | <https://github.com/Burhan-Ahmed/SWiM3-Dataset> | Detection, 6.429 ảnh điện thoại | Chỉ cho nghiên cứu và giáo dục | **Loại** | Giấy phép không nằm trong danh sách cho phép. |
| Bulky (school, Roboflow) | <https://universe.roboflow.com/school-xysvc/bulky> | Detection, 799 ảnh; chair, table, sofa | CC BY 4.0 | **Dùng** (chờ xem ảnh mẫu) | Nguồn duy nhất tìm được cho rác cồng kềnh. Cần xem ảnh mẫu: nếu phần lớn là ảnh trong nhà thì chỉ dùng như dữ liệu phụ. Chưa có nệm, tủ, đồ điện lớn. |
| battery (car, Roboflow) | <https://universe.roboflow.com/car-dpfvx/battery-wfmqr> | Detection, 792 ảnh | CC BY 4.0 | **Dùng** (chờ xem ảnh mẫu) | Ứng viên cho ắc quy. Trang không mô tả loại pin; cần xem ảnh mẫu để xác nhận là ắc quy xe trước khi gán vào `car_battery`, nếu là pin nhỏ thì gán vào `battery`. |
| light tube (thinkkeng, Roboflow) | <https://universe.roboflow.com/thinkkeng/light-tube> | Detection, 98 ảnh bóng đèn tuýp huỳnh quang | CC BY 4.0 | **Dùng** | Khớp trực tiếp bóng đèn huỳnh quang. Bộ rất nhỏ, cần gộp với E-Waste. |
| E-Waste (Student, Roboflow) | <https://universe.roboflow.com/student-esos5/e-waste-u7rro> | Detection, khoảng 1.000 ảnh; battery, bulb, cable | CC BY 4.0 | **Dùng** | Bổ sung pin và bóng đèn. Lớp `bulb` gồm cả bóng thường: chỉ lấy ảnh bóng huỳnh quang/compact vào `fluorescent_lamp`, phần còn lại bỏ. Lớp `cable` bỏ. |
| Illegal Dumping (đô thị Bangladesh) | <https://data.mendeley.com/datasets/rkh7nz2rcp> | Phân loại, 804 ảnh (có rác / sạch / sạch dễ nhầm) | Chưa xác nhận | **Chưa quyết định** | Có thể hữu ích để đo Nhãn ảnh "rác" (Story 3.14) chứ không cho YOLOv8n; ghi giấy phép trước khi dùng. |

## Bảng lớp → nguồn dữ liệu (Story 3.2)

Tên lớp YOLO dự kiến dùng `snake_case` khớp `wasteTypes` trong `contracts/ai-fixtures/`. Lớp của dataset nguồn được gộp về lớp WRMS khi chuẩn bị dữ liệu; cấu hình gộp nằm trong repo cùng script huấn luyện (Story 3.5).

| Lớp WRMS | Nhóm | Lấy từ dataset | Lớp nguồn được gộp |
| --- | --- | --- | --- |
| Rác thường (`general_waste`) | Thường | TACO | Toàn bộ lớp TACO trừ các lớp được tách riêng bên dưới |
| Rác xây dựng (`construction_waste`) | Xây dựng | CODD | bricks, concrete, tiles, stones, plaster boards, foaming insulation, wood, pipes (nhóm chốt gộp ngày 12/12/2026); bỏ plastics, general waste |
| Rác cồng kềnh (`bulky_waste`) | Cồng kềnh | Bulky (school) | chair, table, sofa |
| Pin (`battery`) | Nguy hại | TACO; E-Waste (Student) | Battery; battery |
| Ắc quy (`car_battery`) | Nguy hại | battery (car), nếu ảnh mẫu là ắc quy xe | battery |
| Bóng đèn huỳnh quang (`fluorescent_lamp`) | Nguy hại | light tube (thinkkeng); E-Waste (Student) | Fluorescent light; bulb (chỉ bóng huỳnh quang/compact) |
| Can hoặc chai hóa chất (`chemical_container`) | Nguy hại | — | **Chưa có dữ liệu** (đã tìm 12/12/2026, không có bộ phù hợp). Phương án: nhóm tự chụp ảnh huấn luyện dàn dựng (can, chai rỗng dán nhãn), tách hẳn khỏi bộ đánh giá |
| Kim tiêm (`needle`) | Y tế | Medical Waste 4.0 (chờ kiểm lớp) | — |
| Bơm tiêm (`syringe`) | Y tế | Medical Waste (kiettuan); Medical Waste 4.0 | syringe |
| Bông băng y tế (`gauze`) | Y tế | Medical Waste (kiettuan); Medical Waste 4.0 | gauze, swab |
| Chai lọ thuốc (`medicine_bottle`) | Y tế | Medical Waste 4.0 (chờ kiểm lớp) | — |

Các bộ Roboflow có số ảnh nhỏ; ghi số mẫu thật của từng lớp sau khi gộp vào cấu hình huấn luyện. Lớp "chưa có dữ liệu" không được huấn luyện; báo cáo Story 3.10 ghi rõ model không nhận diện các lớp này. Nhóm có thể bổ sung nguồn (ví dụ bộ trên Roboflow Universe có giấy phép CC BY 4.0) bằng cách thêm một dòng vào bảng dataset ứng viên trước khi dùng.
