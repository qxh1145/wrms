# services/ai

AI Module: dịch vụ suy luận không trạng thái (sàng lọc, gom nhóm, nhận diện rác, nhãn ảnh). Model: CLIP cho sàng lọc và nhãn ảnh, YOLOv8n cho nhận diện rác (giấy phép AGPL-3.0, xem kiến trúc AD-23).

Story 0.15 hiện cung cấp khung FastAPI/Pydantic, pipeline giả và fixture test; model thật thuộc Epic 3.

```text
app/        # endpoint FastAPI
pipelines/  # pipeline suy luận; nơi duy nhất được phép import ultralytics
  train/    # chuẩn bị dữ liệu và huấn luyện YOLOv8n (Story 3.5)
eval/       # đánh giá offline
tests/      # test fixture và HTTP
MODELS.md   # license model và dataset
```

Chạy test:

```bash
uv sync --locked --all-groups
uv run --locked pytest tests -q
```

## Huấn luyện YOLOv8n (Story 3.5)

Dữ liệu nằm trên Google Drive (`WRMS-datasets`, xem `MODELS.md`), không commit vào repo. Huấn luyện chạy trên Colab GPU bằng `pipelines/train/train_colab.ipynb`, hoặc trên máy có GPU NVIDIA (cần cài PyTorch bản CUDA, vì `uv.lock` khóa bản CPU). Trên Windows nên thêm `--workers 2`. Chạy tay:

```bash
uv sync --locked --all-groups --extra yolo
uv run --extra yolo python -m pipelines.train.prepare_data --data-root <WRMS-datasets> --work-dir <thư mục cục bộ>
uv run --extra yolo python -m pipelines.train.train --data <thư mục cục bộ>/yolo/data.yaml
# thử nhanh trên CPU
uv run --extra yolo python -m pipelines.train.train --data <thư mục cục bộ>/yolo/data.yaml --epochs 1 --fraction 0.01 --device cpu
```

Train bị ngắt giữa chừng: chạy lại cùng lệnh với `--name <tên lần chạy> --resume`; có `<project>/<name>/weights/last.pt` thì Ultralytics chạy tiếp từ epoch đang dở, đã train xong thì chỉ đo lại trên tập test. Lệnh chạy tiếp phải giữ nguyên `--epochs`, `--batch`, `--fraction`; khác với lần chạy cũ thì script dừng. Lần chạy thử phải dùng `--name` khác lần chạy thật.

`prepare_data` dừng nếu SHA-256 zip khác `MANIFEST.csv` hoặc có lớp dưới `min_labels_per_class` nhãn. `train` ghi báo cáo vào `eval/reports/train-<ngày>.md` (chạy thử với `--fraction` < 1 ghi `-smoke.md`, không commit).

Chạy AI Module với model thật: `CFRMS_AI_YOLO_WEIGHTS=<đường dẫn best.pt> uv run --extra yolo uvicorn app.main:app`. Không đặt biến này thì AI Module chạy không có model và `GET /health` trả `"modelVersion": null`. Docker image cài sẵn extra `yolo` (torch bản CPU); mount file trọng số vào container và đặt `CFRMS_AI_YOLO_WEIGHTS` tới đường dẫn đó.
