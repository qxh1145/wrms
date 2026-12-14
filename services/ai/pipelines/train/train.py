"""Story 3.5: tinh chỉnh YOLOv8n theo config.yaml, đo trên tập test tách từ dataset công khai,
ghi báo cáo vào services/ai/eval/reports/train-<ngày>.md.

Chạy từ services/ai, sau prepare_data:
    python -m pipelines.train.train --data <work-dir>/yolo/data.yaml
Thử nhanh trên CPU:
    python -m pipelines.train.train --data <work-dir>/yolo/data.yaml --epochs 1 --fraction 0.01 --device cpu
"""
import argparse
import platform
import subprocess
from datetime import date
from pathlib import Path

import torch
import ultralytics
from ultralytics import YOLO

from pipelines.detect import weights_version
from pipelines.train.prepare_data import CONFIG, load_config, sha256

AI_ROOT = Path(__file__).resolve().parents[2]


def fmt(values):
    return " | ".join(f"{v:.3f}" for v in values)


def git_commit():
    try:
        return subprocess.run(["git", "rev-parse", "--short", "HEAD"], cwd=AI_ROOT,
                              capture_output=True, text=True, check=True).stdout.strip()
    except (OSError, subprocess.CalledProcessError):
        return "không rõ"


def write_report(path, cfg, hp, args, run_dir, best, metrics):
    groups = cfg["classes"]
    names = metrics.names
    per_class = {names[c]: metrics.box.class_result(i) for i, c in enumerate(metrics.box.ap_class_index)}
    smoke = args.fraction < 1
    if args.device in ("cpu", "mps") or not torch.cuda.is_available():
        device = args.device or "cpu"
    else:
        device = f"cuda ({torch.cuda.get_device_name(0)})"
    # results.csv lặp dòng epoch sau khi chạy tiếp (--resume): lấy epoch lớn nhất
    rows = (run_dir / "results.csv").read_text(encoding="utf-8").splitlines()[1:]
    epochs_run = max(int(float(r.split(",")[0])) for r in rows)
    stats_md = args.data.parent / "stats.md"

    lines = [f"# Huấn luyện YOLOv8n ({date.today().isoformat()})", ""]
    if smoke:
        lines += [f"> **Chạy thử** (`fraction={args.fraction}`): không phải số đo chính thức.", ""]
    lines += [
        f"- Commit: `{git_commit()}`; cấu hình: `{'pipelines/train/config.yaml' if args.config == CONFIG else args.config}`",
        f"- Môi trường: Python {platform.python_version()}, ultralytics {ultralytics.__version__}, "
        f"torch {torch.__version__}, thiết bị {device}",
        f"- Siêu tham số: model `{hp['model']}`, imgsz {hp['imgsz']}, epochs {hp['epochs']} "
        f"(chạy {epochs_run}), batch {hp['batch']}, patience {hp['patience']}, seed {cfg['seed']}, "
        f"fraction {args.fraction}",
        f"- Trọng số: `{best.name}`, SHA-256 `{sha256(best)}`, modelVersion `{weights_version(best)}`",
        f"- TACO ODbL: `include_taco_odbl: {str(cfg['include_taco_odbl']).lower()}`",
        "",
        "## Dataset",
        "",
        "| Dataset | Version | SHA-256 zip |",
        "| --- | --- | --- |",
        *(f"| {k} | {v['version']} | `{v['sha256']}` |" for k, v in cfg["datasets"].items()),
        "",
        "## Số mẫu",
        "",
        stats_md.read_text(encoding="utf-8") if stats_md.is_file() else "_Không thấy stats.md cạnh data.yaml._",
        "## Số đo trên tập test (tách từ dataset công khai)",
        "",
        "| Lớp | Nhóm | Precision | Recall | mAP50 | mAP50-95 |",
        "| --- | --- | ---: | ---: | ---: | ---: |",
    ]
    for c, group in groups.items():
        lines.append(f"| `{c}` | {group} | {fmt(per_class[c]) if c in per_class else '— | — | — | —'} |")
    lines += [
        f"| Tất cả | | {fmt(metrics.box.mean_results())} |",
        "",
        "## Theo nhóm",
        "",
        "Trung bình không trọng số của các lớp trong nhóm có mặt trong tập test.",
        "",
        "| Nhóm | Lớp | Precision | Recall | mAP50 | mAP50-95 |",
        "| --- | --- | ---: | ---: | ---: | ---: |",
    ]
    for group in dict.fromkeys(groups.values()):
        rows = [per_class[c] for c, g in groups.items() if g == group and c in per_class]
        means = fmt(sum(col) / len(rows) for col in zip(*rows)) if rows else "— | — | — | —"
        lines.append(f"| {group} | {', '.join(c for c, g in groups.items() if g == group)} | {means} |")
    lines += [
        "",
        "## Hạn chế",
        "",
        "- Tập test tách từ dataset công khai, không phải ảnh Hòa Xuân; đánh giá trên ảnh Hòa Xuân thuộc Story 3.10.",
        "- Model không có lớp `chemical_container`, `needle` (chưa có dữ liệu).",
        "- Lớp xếp vào nhóm theo bảng `classes` trong `config.yaml`; số theo nhóm ở trên không gộp box giữa các lớp.",
        "",
        "## Chờ nhóm xác nhận",
        "",
        "- TACO ODbL: số ảnh bị loại ở cột \"Ảnh ODbL loại\" bên trên; bật lại bằng `include_taco_odbl: true`.",
        "- medicine-vial: lớp nguồn `0` và `1` (chưa rõ nghĩa) đều gộp vào `medicine_bottle`.",
        "- battery-automotive: `Bike Battery` (ắc quy xe máy) gộp vào `car_battery`.",
    ]
    street_notes = {
        "garbage-dumping": "garbage-dumping: lớp nguồn `0` (xem tay giống đống/túi rác) gộp vào `general_waste`.",
        "street-photos": "street-photos: chỉ giữ các lớp là rác; bỏ đồ chứa còn dùng (Trash Can, Bucket, Pot...), "
                         "đá, lá, kênh, người bán hàng.",
        "garbage-zgdc2": "garbage-zgdc2: có ảnh stock/báo (alamy, depositphotos), bản quyền ảnh gốc chưa rõ dù trang ghi "
                         "CC BY 4.0.",
        "illegal-dumping-au": "illegal-dumping-au: `furniture`, `mattress` gộp vào `bulky_waste`; bỏ `pallet`, `trolley`, "
                              "`tyre`.",
    }
    lines += [f"- {note}" for ds_id, note in street_notes.items() if ds_id in cfg["datasets"]]
    if isinstance(bulb := cfg["datasets"].get("ewaste", {}).get("classes", {}).get("Light-bulb"), dict):
        lines.append(f"- E-Waste `Light-bulb`: chỉ giữ {len(bulb['only'])} ảnh gốc đã xem tay là bóng huỳnh quang/compact; "
                     "phần còn lại bỏ.")
    lines.append("")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text("\n".join(lines), encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--data", required=True, type=Path, help="data.yaml do prepare_data sinh")
    parser.add_argument("--config", type=Path, default=CONFIG)
    parser.add_argument("--epochs", type=int)
    parser.add_argument("--batch", type=int)
    parser.add_argument("--fraction", type=float, default=1.0, help="phần tập train dùng; <1 chỉ để chạy thử")
    parser.add_argument("--device", help="vd 0, cpu; mặc định để Ultralytics tự chọn")
    parser.add_argument("--project", type=Path, default=AI_ROOT / "runs")
    parser.add_argument("--name", default=f"wrms-yolov8n-{date.today().isoformat()}", help="tên lần chạy trong --project")
    parser.add_argument("--resume", action="store_true",
                        help="có <project>/<name>/weights/last.pt thì chạy tiếp từ đó (phiên Colab bị ngắt)")
    parser.add_argument("--report-dir", type=Path, default=AI_ROOT / "eval" / "reports")
    args = parser.parse_args()

    cfg = load_config(args.config)
    hp = cfg["train"] | {k: v for k in ("epochs", "batch") if (v := getattr(args, k)) is not None}
    run_dir = args.project.resolve() / args.name
    last = run_dir / "weights" / "last.pt"
    if args.resume and last.is_file():
        # Ultralytics đặt epoch = -1 khi đã train xong; khi đó chỉ đo lại trên tập test.
        if torch.load(last, map_location="cpu", weights_only=False).get("epoch", -1) != -1:
            YOLO(last).train(resume=True)
    else:
        # deterministic=False: chế độ tất định tắt cuDNN benchmark, train chậm hơn; seed vẫn cố định.
        YOLO(hp["model"]).train(
            data=str(args.data), imgsz=hp["imgsz"], epochs=hp["epochs"], batch=hp["batch"], patience=hp["patience"],
            seed=cfg["seed"], deterministic=False, fraction=args.fraction, device=args.device,
            project=str(args.project.resolve()), name=args.name, exist_ok=True,
        )
    best = run_dir / "weights" / "best.pt"
    metrics = YOLO(best).val(
        data=str(args.data), split="test", imgsz=hp["imgsz"], batch=hp["batch"], device=args.device,
        project=str(args.project.resolve()), name=f"{args.name}-test", exist_ok=True,
    )
    suffix = "-smoke" if args.fraction < 1 else ""
    report = args.report_dir / f"train-{date.today().isoformat()}{suffix}.md"
    write_report(report, cfg, hp, args, run_dir, best, metrics)
    print(f"Báo cáo: {report}\nTrọng số: {best}\nmodelVersion: {weights_version(best)}")


if __name__ == "__main__":
    main()
