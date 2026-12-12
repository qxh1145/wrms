import functools
import hashlib
import os
from pathlib import Path

WEIGHTS_ENV = "CFRMS_AI_YOLO_WEIGHTS"
CONFIG = Path(__file__).resolve().parent / "train" / "config.yaml"

_model = None
_version = None


def weights_version(path):
    with open(path, "rb") as f:
        return "yolov8n-" + hashlib.file_digest(f, "sha256").hexdigest()[:12]


def load(path=None):
    """Nạp trọng số YOLOv8n từ file cục bộ; không đặt biến môi trường thì AI Module chạy không có model."""
    global _model, _version
    path = path or os.environ.get(WEIGHTS_ENV)
    if not path:
        return
    from ultralytics import YOLO

    model = YOLO(path)
    unknown = set(model.names.values()) - set(groups())
    if unknown:
        raise ValueError(f"Trọng số {path} có lớp không nằm trong config.yaml: {sorted(unknown)}")
    _model, _version = model, weights_version(path)


def model_version():
    return _version


@functools.cache
def groups():
    import yaml

    return yaml.safe_load(CONFIG.read_text(encoding="utf-8"))["classes"]


def detect(image, conf_threshold: float, model=None):
    """Trả mỗi loại rác phát hiện được một lần, kèm độ tin cậy cao nhất và nhóm, xếp theo độ tin cậy giảm dần."""
    if not 0 <= conf_threshold <= 1:
        raise ValueError("conf_threshold phải trong [0, 1]")
    model = model if model is not None else _model
    if model is None:
        raise RuntimeError(f"Chưa nạp trọng số YOLOv8n; đặt {WEIGHTS_ENV}")
    result = model.predict(image, conf=conf_threshold, verbose=False)[0]
    best = {}
    for cls, conf in zip(result.boxes.cls.tolist(), result.boxes.conf.tolist()):
        if conf >= conf_threshold:
            name = result.names[int(cls)]
            best[name] = max(conf, best.get(name, 0.0))
    return [
        {"wasteType": name, "confidence": round(conf, 3), "group": groups()[name]}
        for name, conf in sorted(best.items(), key=lambda kv: -kv[1])
    ]
