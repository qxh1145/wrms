FROM python:3.14-slim

COPY --from=ghcr.io/astral-sh/uv:0.13.12 /uv /uvx /bin/

# opencv-python (phụ thuộc của ultralytics) cần libGL và glib
RUN apt-get update \
  && apt-get install -y --no-install-recommends libgl1 libglib2.0-0 \
  && rm -rf /var/lib/apt/lists/*

WORKDIR /app

COPY pyproject.toml uv.lock ./
RUN uv sync --locked --no-dev --no-install-project --extra yolo

COPY app ./app
COPY pipelines ./pipelines

# Thư mục cấu hình của Ultralytics; trọng số mount vào và trỏ bằng CFRMS_AI_YOLO_WEIGHTS
ENV YOLO_CONFIG_DIR=/tmp/ultralytics

RUN groupadd --system cfrms-ai \
  && useradd --system --gid cfrms-ai --home-dir /app --shell /usr/sbin/nologin cfrms-ai \
  && mkdir -p /tmp/ultralytics \
  && chown -R cfrms-ai:cfrms-ai /app /tmp/ultralytics

USER cfrms-ai

EXPOSE 8000

CMD ["/app/.venv/bin/uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8000"]
