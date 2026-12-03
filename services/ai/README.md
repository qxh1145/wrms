# services/ai

AI Module: dịch vụ suy luận không trạng thái (sàng lọc, gom nhóm, nhận diện rác, nhãn ảnh). Model: CLIP cho sàng lọc và nhãn ảnh, YOLOv8n cho nhận diện rác (giấy phép AGPL-3.0, xem kiến trúc AD-23).

Story 0.15 hiện cung cấp khung FastAPI/Pydantic, pipeline giả và fixture test; model thật thuộc Epic 3.

```text
app/        # endpoint FastAPI
pipelines/  # pipeline suy luận; nơi duy nhất được phép import ultralytics
eval/       # đánh giá offline
tests/      # test fixture và HTTP
MODELS.md   # license model và dataset
```

Chạy test:

```bash
uv run --project services/ai --with pytest --with fastapi --with pydantic --with httpx pytest services/ai/tests -q
```
