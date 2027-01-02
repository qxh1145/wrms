# WRMS AI models

## CLIP

- Model: `openai/clip-vit-base-patch32`
- Library: `transformers`, Apache-2.0
- Weight/model license: verify and update before any real model is enabled.
- Dataset: evaluate on WRMS-approved local datasets only; dataset license must be recorded before use.

## YOLOv8n

- Model: Ultralytics `YOLOv8n`
- Package/license: AGPL-3.0; `ultralytics==8.4.234` trong extra `yolo` của `pyproject.toml` (`uv sync --extra yolo`)
- Import boundary: only `pipelines/`
- Weight license: trọng số gốc `yolov8n.pt` của Ultralytics theo AGPL-3.0 (cùng ngoại lệ M5); trọng số tinh chỉnh kế thừa AGPL-3.0 và giấy phép ghi công của dataset (CC BY 4.0; bộ `wrms-bo-sung` có thêm CC BY 2.0 và MIT).
- Dataset: see "Dataset ứng viên" below; only datasets marked **dùng** may be used for training (Story 3.5). Lần huấn luyện: xem "Huấn luyện YOLOv8n (Story 3.5)".
- Phụ thuộc gián tiếp của `ultralytics` có giấy phép ngoài Apache-2.0/MIT/BSD: matplotlib (PSF-based), pillow (MIT-CMU), ultralytics-thop và ultralytics-platform (AGPL-3.0). Người dùng duyệt ngày 12/12/2026 khi thêm extra `yolo` (Story 3.5). `uv.lock` lấy torch/torchvision bản CPU từ index PyTorch (`download.pytorch.org/whl/cpu`) nên không kéo thư viện NVIDIA CUDA (giấy phép riêng của NVIDIA); Colab dùng torch CUDA có sẵn của Colab. Docker image của AI Module cài extra `yolo`.

### Quyết định M5 (AGPL-3.0)

- Ngày chốt: 27/11/2026 (người dùng chốt; không cần văn bản xác nhận riêng).
- Phạm vi: toàn bộ mã trên nhánh `main`, công bố theo AGPL-3.0 (AD-23 quy tắc 2).
- Điều kiện trước khi huấn luyện YOLOv8n: mục này có trong `MODELS.md` và gốc repo có `LICENSE` AGPL-3.0 (Story 0.5).

## Story 0.15 mock

The mock pipeline has no model, dataset or external inference dependency.

## Dataset ứng viên (Story 3.2)

> Trạng thái: **bản nháp, chờ nhóm duyệt.** Giấy phép ghi theo trang nguồn ngày 12/12/2026. Trước khi tải và huấn luyện, người tải mở lại trang nguồn và xác nhận giấy phép một lần nữa.
>
> Đã tải ngày 12/12/2026: các bộ ghi **dùng** và 3 bộ bổ sung (syringe_seg_v1, Battery Detection, medicine-vial-detection) nằm trong thư mục `WRMS-datasets/raw/<ID>/` trên Google Drive của nhóm, mỗi bộ một file `<ID>.zip` kèm `SOURCE.md`. Số ảnh, số annotation, tên lớp thật và SHA-256 ghi trong `MANIFEST.csv`; ghi chú kiểm dữ liệu ghi trong `REPORT-cap-nhat.md` cùng thư mục. Dữ liệu không nằm trong repo. Các cột "Định dạng / cỡ" và "Lý do" dưới đây đã sửa theo bản tải về.
>
> Bổ sung ngày 28/12/2026: bộ `wrms-bo-sung` do nhóm gộp từ nhiều nguồn công khai. Tính đến ngày này, zip chưa có trên Google Drive và chưa có dòng trong `MANIFEST.csv`; phải thêm cả hai trước khi chuẩn bị dữ liệu.

Quy tắc chọn: chỉ ghi **dùng** khi giấy phép cho phép sửa và phân phối lại, kể cả mục đích thương mại (CC0, CC BY 4.0, MIT, Apache-2.0, BSD). Bộ chỉ cho nghiên cứu, giáo dục hoặc phi thương mại bị **loại**, theo tinh thần AD-23 quy tắc 3, trừ khi nhóm và GVHD quyết định bằng văn bản. Dữ liệu CC BY 4.0 phải ghi công tác giả trong báo cáo và trong README của bộ dữ liệu đã gộp.

| Dataset | Nguồn tải | Định dạng / cỡ | Giấy phép | Quyết định | Lý do |
| --- | --- | --- | --- | --- | --- |
| TACO (Trash Annotations in Context) | <https://github.com/pedropro/TACO>, <http://tacodataset.org/>; bản xuất YOLO trên Roboflow: <https://universe.roboflow.com/mohamed-traore-2ekkp/taco-trash-annotations-in-context> | Detection + segmentation, COCO; bản gốc 1.500 ảnh, 4.784 annotation, 60 lớp. Bản Roboflow v16: 3.596 ảnh (có tăng cường), chỉ 1 lớp `trash` | Annotation CC BY 4.0; ảnh dùng các giấy phép tự do (mỗi ảnh một giấy phép, ghi trong file annotation). Bản tải về: 466/1.500 ảnh ghi "ODBL (c) OpenLitterMap & Contributors", 319 ảnh ghi "CC", 715 ảnh để trống (mặc định CC BY 4.0) | **Dùng** (R6); **466 ảnh ODbL chờ nhóm quyết định** | Rác ngoài thực tế, giấy phép mở. Ghi chú: nghiên cứu nền nhận định ảnh không giống đường phố Việt Nam; kết quả trên bộ đánh giá Hòa Xuân sẽ cho thấy độ lệch. ODbL không nằm trong danh sách giấy phép ở quy tắc chọn: nhóm chọn bỏ 466 ảnh này hoặc ghi quyết định dùng. Bản Roboflow chỉ có 1 lớp nên dùng bản gốc 60 lớp cho việc tách lớp `battery`. |
| TrashNet | <https://github.com/garythung/trashnet> | Phân loại, 2.527 ảnh, 6 lớp, nền trắng, một vật/ảnh | Chưa xác nhận | **Loại** | Không có bounding box, ảnh nền trắng không giống ảnh hiện trường; không dùng được cho YOLOv8n detection. |
| UrbanDumpSight | Không tìm được trang tải hoặc bài công bố công khai (tìm ngày 12/12/2026) | — | Không xác minh được | **Loại** (R6) | Không có link tải và giấy phép xác minh được. Mở lại nếu nhóm tìm được nguồn gốc từ nghiên cứu nền. |
| CODD (Construction and Demolition Waste Object Detection Dataset) | <https://data.mendeley.com/datasets/wds85kt64j/3> (DOI 10.17632/wds85kt64j.3) | Detection + polygon, PASCAL VOC; bản V3 tải về có 3.127 ảnh, 16.519 vật (trang nguồn ghi 3.129 và 16.545); 10 lớp, tên trong file nhãn: `brick`, `concrete`, `tile`, `general_w`, `plastic`, `foam`, `gypsum_board`, `pipes`, `wood`, `stone` | CC BY 4.0 | **Dùng** | Nguồn duy nhất tìm được cho rác xây dựng với giấy phép mở. Ảnh chụp ở cơ sở tái chế (Síp), không phải lề đường: cần báo riêng độ chính xác lớp này trên bộ đánh giá. |
| Medical Waste (kiettuan, Roboflow) | <https://universe.roboflow.com/kiettuan/medical-waste-esp95-j2feq> | Detection, 122 ảnh; lớp gauze, swab, syringe | CC BY 4.0 | **Dùng** | Khớp trực tiếp bông băng, bơm tiêm. Bộ nhỏ, cần gộp với Medical Waste 4.0. |
| Medical Waste 4.0 (Annotated) | <https://www.kaggle.com/datasets/dsaivarun/medical-waste-dataset-annotated> | Detection, COCO và VOC; 1.415 ảnh có nhãn, 1 annotation/ảnh; 13 lớp: glove single/pair surgery, glove single/pair latex, glove single/pair nitrile, gauze, medical glasses, medical cap, shoe cover single/pair, urine bag, test tube | CC BY 4.0 | **Dùng** | Bổ sung lớp `gauze`. **Không có lớp kim tiêm, bơm tiêm hay chai lọ thuốc** (gần nhất là `test tube`). Các lớp còn lại (găng tay, kính, mũ, bọc giày, túi nước tiểu, ống nghiệm) chưa có lớp WRMS tương ứng. |
| SWiM3 | <https://github.com/Burhan-Ahmed/SWiM3-Dataset> | Detection, 6.429 ảnh điện thoại | Chỉ cho nghiên cứu và giáo dục | **Loại** | Giấy phép không nằm trong danh sách cho phép. |
| Bulky (school, Roboflow) | <https://universe.roboflow.com/school-xysvc/bulky> | Detection, 799 ảnh, 923 annotation; lớp trong bản export: `chair`, `i` (trang hiển thị `table`), `sofa` | CC BY 4.0 | **Dùng** (dữ liệu phụ) | Nguồn duy nhất tìm được cho rác cồng kềnh. 20 ảnh ngẫu nhiên: 10 ảnh catalog hoặc ảnh dựng, 10 ảnh trong nhà, 0 ảnh ngoài đường, nên chỉ dùng như dữ liệu phụ. Chưa có nệm, tủ, đồ điện lớn. |
| battery (car, Roboflow) | <https://universe.roboflow.com/car-dpfvx/battery-wfmqr> | Detection; bản export v1 có 2.349 ảnh (trang ghi 792, bản export có ảnh tăng cường), 1 lớp `batterys` | CC BY 4.0 | **Dùng** cho `battery` | 20 ảnh ngẫu nhiên đều là pin nhỏ (AA, AAA, 18650), không có ắc quy xe, nên gán vào `battery`, không gán vào `car_battery`. Nhiều ảnh xoay có viền đen: khi chia train/val cần giữ ảnh tăng cường cùng tập với ảnh gốc. |
| light tube (thinkkeng, Roboflow) | <https://universe.roboflow.com/thinkkeng/light-tube> | Detection; bản export v1 có 226 ảnh (trang ghi 98), 1 lớp `fluorescent-light` | CC BY 4.0 | **Dùng** | Khớp trực tiếp bóng đèn huỳnh quang. Bộ rất nhỏ, cần gộp với E-Waste. |
| E-Waste (Student, Roboflow) | <https://universe.roboflow.com/student-esos5/e-waste-u7rro> | Detection; bản v6 có 1.663 ảnh, 3.412 annotation; lớp `Battery`, `Cable`, `Light-bulb` | CC BY 4.0 | **Dùng** | Bổ sung pin và bóng đèn. Lớp `Light-bulb` gồm cả bóng thường: chỉ lấy ảnh bóng huỳnh quang/compact vào `fluorescent_lamp`, phần còn lại bỏ. Lớp `Cable` bỏ. |
| syringe_seg_v1 (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/syringe-swf5p/syringe_seg_v1> | Instance segmentation (polygon), bản v15: 966 ảnh, 1.313 annotation; lớp `syringe` (1.283), `doctor-uniform` (28), `MR` (1), `dentist-items` (1) | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | Bổ sung `syringe`. Ảnh web đủ kiểu: 20 ảnh ngẫu nhiên có 2 ảnh bơm tiêm bị bỏ ngoài trời, còn lại là ảnh sản phẩm hoặc ảnh tiêm. Bỏ 3 lớp lạc. |
| Battery Detection (Project TICS, Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/project-tics-ylrlr/battery-detection-sszwf> | Instance segmentation (polygon), bản v7: 8.591 ảnh, 9.505 annotation; lớp `Automotive Battery` (2.136), `Bike Battery` (1.497), `Dry Cell` (2.699), `Laptop Battery` (2.355), `Smartphone Battery` (818) | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | Nguồn duy nhất tìm được cho `car_battery`. 20 ảnh ngẫu nhiên: 4 ắc quy ô tô, 5 ắc quy xe máy, 7 pin laptop, 2 pin nhỏ, 1 pin điện thoại, 1 pin LiFePO4; phần lớn ảnh sản phẩm, không có cảnh rác ngoài đường. Có ảnh tăng cường (ô đen che ảnh). |
| medicine-vial-detection (ClasificadorMedicoSCARA, Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/clasificadormedicoscara/medicine-vial-detection-3hvdh> | Detection (box), bản v1: 1.475 ảnh, 1.717 annotation; 2 lớp tên `0` (1.184) và `1` (533) | CC BY 4.0 | **Dùng** (bổ sung, dữ liệu phụ, chờ nhóm duyệt) | Nguồn duy nhất tìm được cho `medicine_bottle`. 20/20 ảnh ngẫu nhiên là lọ thuốc tiêm nhỏ trên nền vải xám hoặc nền tối, rất đồng dạng. Trang nguồn không giải thích lớp `0` và `1`; gộp cả hai vào `medicine_bottle`. |
| garbage-dumping (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/myspace-vwrde/garbage-dumping-detection> | Detection, bản v5; lớp `garbage`, `0` | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | Rác ngoài đường cho `general_waste`. Lớp `0` không có tên: 12 khung xem tay đều là đống/túi rác nên gộp vào `general_waste`. |
| street-photos (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/street-photos/street-photos> | Detection, bản v5; 514 ảnh, 28 lớp, chỉ có tập train | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | Ảnh đường phố có túi rác, bao, chai, ly. Chỉ giữ lớp là rác; bỏ Trash Can, Bucket, Pot, Basket, Crate, Container, Rock, Leaves, Fallen tree, Canal, Open canal, Vendor, Chair. |
| garbage-zgdc2 (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/garbage-detection-zgdc2/garbage-detection-pbcjq> | Detection, bản v8; 1 lớp `garbage` | CC BY 4.0 (theo trang nguồn) | **Dùng** (bổ sung, chờ nhóm duyệt) | 238/1.904 ảnh gốc có tên file của trang stock (depositphotos, shutterstock...), bộ garbage-dumping có 23/2.329. Người dùng xác nhận ngày 26/12/2026 là đã mua các ảnh này và cho dùng; cần lưu hóa đơn và kiểm giấy phép stock có cho huấn luyện AI trước khi công bố trọng số. |
| sampah-jalan (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/satrio-workspace/deteksi-sampah-jalan> | Detection, bản v2; 1 lớp `tumpukan_sampah` (đống rác) | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | Đống rác ven đường, bộ nhỏ. |
| illegal-dumping-au (Roboflow, bổ sung 12/12/2026) | <https://universe.roboflow.com/development-outcomex/illegal-dumping> | Detection, bản v1; lớp `rubbish`, `dump`, `trolley`, `furniture`, `pallet`, `mattress`, `tyre` | CC BY 4.0 | **Dùng** (bổ sung, chờ nhóm duyệt) | `rubbish`, `dump` vào `general_waste`; `furniture`, `mattress` vào `bulky_waste`. Bỏ `pallet`, `trolley`, `tyre` (chờ nhóm quyết định). |
| WRMS bổ sung (`wrms-bo-sung`, bổ sung 28/12/2026) | Gộp từ 41 bộ Roboflow, bộ [WaRP](https://www.kaggle.com/datasets/parohod/warp-waste-recycling-plant-dataset) trên Kaggle và ảnh đường phố sạch (phần lớn từ Open Images); link, chủ sở hữu và giấy phép từng ảnh ghi trong `NGUON.csv` trong zip | Detection (box), YOLO, bản v1: 7.526 ảnh, 39.871 annotation, trong đó 1.565 ảnh đường phố sạch không có khung (dùng làm ảnh nền, `keep_unlabelled: true`; đã xem từng ảnh, có thể còn vài ảnh có rác nhỏ). Số ảnh theo lớp: `chemical_container` 2.212, `needle` 1.338, `gauze` 1.291, `syringe` 1.152, `fluorescent_lamp` 557, `general_waste` 261, `medicine_bottle` 236 | Theo từng ảnh: CC BY 4.0 (4.426), CC BY 2.0 (1.562), MIT (1.113), CC0 (322), Public Domain (103) | **Dùng** (bổ sung, chờ nhóm duyệt) | Nguồn duy nhất cho `chemical_container` và `needle`. Hạn chế: 27.788/30.875 khung `chemical_container` là kệ bán dầu nhớt từ một bộ; ảnh val/test của lớp này phần lớn là thùng phuy từ một bộ; ít ảnh vật bị vứt ngoài đường. Khung `general_waste` lấy từ nhãn gốc của WaRP, chưa soi từng khung. CC BY 2.0 và Public Domain không ghi tên trong danh sách giấy phép ở quy tắc chọn: nhóm cần xác nhận. |
| Illegal Dumping (đô thị Bangladesh) | <https://data.mendeley.com/datasets/rkh7nz2rcp> | Phân loại, 804 ảnh (có rác / sạch / sạch dễ nhầm) | Chưa xác nhận | **Chưa quyết định** | Có thể hữu ích để đo Nhãn ảnh "rác" (Story 3.14) chứ không cho YOLOv8n; ghi giấy phép trước khi dùng. |

## Bảng lớp → nguồn dữ liệu (Story 3.2)

Tên lớp YOLO dự kiến dùng `snake_case` khớp `wasteTypes` trong `contracts/ai-fixtures/`. Lớp của dataset nguồn được gộp về lớp WRMS khi chuẩn bị dữ liệu; cấu hình gộp nằm trong repo cùng script huấn luyện (Story 3.5).

| Lớp WRMS | Nhóm | Lấy từ dataset | Lớp nguồn được gộp |
| --- | --- | --- | --- |
| Rác thường (`general_waste`) | Thường | TACO (bản gốc); garbage-dumping; street-photos; garbage-zgdc2; sampah-jalan; illegal-dumping-au; WRMS bổ sung | Toàn bộ lớp TACO trừ các lớp được tách riêng bên dưới; `garbage`, `0`; các lớp là rác (xem `config.yaml`); `garbage`; `tumpukan_sampah`; `dump`, `rubbish`; `general_waste` |
| Rác xây dựng (`construction_waste`) | Xây dựng | CODD | `brick`, `concrete`, `tile`, `stone`, `gypsum_board`, `foam`, `wood`, `pipes` (nhóm chốt gộp ngày 12/12/2026); bỏ `plastic`, `general_w` |
| Rác cồng kềnh (`bulky_waste`) | Cồng kềnh | Bulky (school); illegal-dumping-au | `chair`, `i` (table), `sofa`; `furniture`, `mattress` |
| Pin (`battery`) | Nguy hại | TACO (bản gốc); E-Waste (Student); battery (car); Battery Detection | `Battery`; `Battery`; `batterys`; `Dry Cell`, `Laptop Battery`, `Smartphone Battery` |
| Ắc quy (`car_battery`) | Nguy hại | Battery Detection | `Automotive Battery`, `Bike Battery` (ắc quy xe máy cũng là ắc quy chì; nhóm xác nhận khi chốt cấu hình gộp) |
| Bóng đèn huỳnh quang (`fluorescent_lamp`) | Nguy hại | light tube (thinkkeng); E-Waste (Student); WRMS bổ sung | `fluorescent-light`; `Light-bulb` (chỉ bóng huỳnh quang/compact); `fluorescent_lamp` |
| Can hoặc chai hóa chất (`chemical_container`) | Nguy hại | WRMS bổ sung | `chemical_container`. Còn ít ảnh vứt ngoài đường; phương án bù: nhóm tự chụp ảnh huấn luyện dàn dựng (can, chai rỗng dán nhãn), tách hẳn khỏi bộ đánh giá |
| Kim tiêm (`needle`) | Y tế | WRMS bổ sung | `needle` (khung chỉ khoanh kim). Kim gắn trên bơm tiêm được nhận diện qua `syringe` |
| Bơm tiêm (`syringe`) | Y tế | Medical Waste (kiettuan); syringe_seg_v1; WRMS bổ sung | `syringe`; `syringe`; `syringe` (khung khoanh cả bơm tiêm, có kim hay không) |
| Bông băng y tế (`gauze`) | Y tế | Medical Waste (kiettuan); Medical Waste 4.0; WRMS bổ sung | `gauze`, `swab`; `gauze`; `gauze` |
| Chai lọ thuốc (`medicine_bottle`) | Y tế | medicine-vial-detection; WRMS bổ sung | `0`, `1` (chỉ có lọ thuốc tiêm trên nền vải; Medical Waste 4.0 không có lớp này); `medicine_bottle` |

Các bộ Roboflow có số ảnh nhỏ; ghi số mẫu thật của từng lớp sau khi gộp vào cấu hình huấn luyện. Từ ngày 28/12/2026 cả 11 lớp đều có dữ liệu trong cấu hình. Lớp nào chưa có dữ liệu thì không được huấn luyện; báo cáo Story 3.10 ghi rõ model không nhận diện lớp đó. Nhóm có thể bổ sung nguồn (ví dụ bộ trên Roboflow Universe có giấy phép CC BY 4.0) bằng cách thêm một dòng vào bảng dataset ứng viên trước khi dùng.

Lớp nguồn không có trong bảng trên (ví dụ `Cable`, các lớp găng tay, kính, mũ, bọc giày, túi nước tiểu, ống nghiệm của Medical Waste 4.0, và 3 lớp lạc của syringe_seg_v1) bị bỏ khi gộp, trừ khi nhóm thêm lớp WRMS mới.

## Huấn luyện YOLOv8n (Story 3.5)

- Cấu hình: `pipelines/train/config.yaml` (dataset kèm version và SHA-256, danh sách lớp theo thứ tự cố định, bảng gộp lớp, bảng lớp → nhóm, seed, siêu tham số). Chạy: `pipelines/train/train_colab.ipynb` hoặc lệnh trong `README.md`.
- Lớp của model (thứ tự = chỉ số lớp): `general_waste`, `construction_waste`, `bulky_waste`, `battery`, `car_battery`, `fluorescent_lamp`, `syringe`, `gauze`, `medicine_bottle`, `chemical_container`, `needle`. Hai lớp cuối thêm ngày 28/12/2026, chỉ số 9 lớp cũ giữ nguyên.
- Dataset dùng (17 bộ ghi **Dùng** ở trên; SHA-256 zip của 16 bộ đầu trong `config.yaml` khớp `MANIFEST.csv` ngày 12/12/2026, bộ `wrms-bo-sung` chưa có trong `MANIFEST.csv`): taco (GitHub master, commit 70479ad9adc3, chỉ bản gốc), codd (V3), medwaste-kiettuan (v1), medwaste-4 (Kaggle v1, chỉ bản COCO), bulky (v1), battery-car (v1), light-tube (v1), ewaste (v6), syringe-seg (v15), battery-automotive (v7), medicine-vial (v1), garbage-dumping (v5), street-photos (v5), garbage-zgdc2 (v8), sampah-jalan (v2), illegal-dumping-au (v1), wrms-bo-sung (v1, 28/12/2026).
- Mặc định khi chuẩn bị dữ liệu: loại 466 ảnh TACO giấy phép ODbL (`include_taco_odbl: false`); bỏ toàn bộ nhãn E-Waste `Light-bulb` cho tới khi có danh sách ảnh bóng huỳnh quang/compact đã xem tay (`only` trong `config.yaml`); `Bike Battery` gộp vào `car_battery`; lớp `0`, `1` của medicine-vial gộp vào `medicine_bottle`. Các điểm này, cùng việc gộp lớp `0` của garbage-dumping và các lớp bị bỏ của street-photos, illegal-dumping-au, chờ nhóm xác nhận.
- Chia tập: theo ảnh gốc (ảnh tăng cường Roboflow `<gốc>.rf.<hash>` cùng một tập); bộ có split sẵn giữ split đó, ảnh gốc nằm ở nhiều split thì dồn về train. Tập test chỉ tách từ dataset công khai; không dùng bộ đánh giá Hòa Xuân.
- Làm sạch sau audit ngày 26/12/2026: bỏ mọi ảnh không có nhãn (1.511 ảnh, xem tay thấy phần lớn vẫn có pin hoặc rác), trừ bộ đặt `keep_unlabelled: true`, hiện chỉ có `wrms-bo-sung`; bỏ ảnh codd, illegal-dumping-au chỉ còn một phần nhãn (`drop_partial`); codd chia theo khối 50 ảnh liền nhau (`frame_block`) vì là ảnh chụp liên tiếp; bỏ khỏi val/test ảnh gần trùng với train, kể cả trùng giữa hai bộ (`drop_leaked`). Số đo của các lần chạy trước ngày này rất có thể cao hơn thực tế: kiểm cách chia cũ trên 16 bộ thì khoảng 20% ảnh val/test gần trùng với train.
- Huấn luyện tại máy cá nhân dùng PyTorch bản CUDA trong môi trường riêng (kéo theo thư viện NVIDIA CUDA); không đóng gói, không phân phối. AI Module và Docker image vẫn dùng bản CPU.

| Ngày huấn luyện | Trọng số (SHA-256) | modelVersion | Báo cáo |
| --- | --- | --- | --- |
| 26/12/2026 | `de4d04027a1fb273a46a5bcdae85b6b8e41f906a74c5edfd68db706ef4c2018a` | `yolov8n-de4d04027a1f` | `eval/reports/train-2026-12-26.md` (9 lớp cũ, chưa có `chemical_container`, `needle`) |

Sau mỗi lần huấn luyện, chép SHA-256, `modelVersion` và ngày từ báo cáo `eval/reports/train-<ngày>.md` vào bảng trên. AI Module nạp trọng số từ đường dẫn trong biến môi trường `CFRMS_AI_YOLO_WEIGHTS`; `GET /health` trả `modelVersion` (`yolov8n-<12 ký tự đầu SHA-256>`).
