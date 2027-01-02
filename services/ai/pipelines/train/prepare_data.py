"""Story 3.5: kiểm SHA-256, giải nén, đổi định dạng, gộp lớp, chia tập và sinh data.yaml cho Ultralytics.

Chạy từ services/ai:
    python -m pipelines.train.prepare_data --data-root <WRMS-datasets> --work-dir <thư mục cục bộ>

Kết quả: <work-dir>/yolo/{images,labels}/{train,val,test}, data.yaml, stats.json, stats.md. yolo/ không trỏ về raw/
(ảnh là bản chép hoặc bản thu nhỏ) nên có thể đóng gói lưu lại cho phiên Colab sau.
"""
import argparse
import concurrent.futures
import csv
import functools
import hashlib
import json
import random
import re
import shutil
import xml.etree.ElementTree as ET
import zipfile
from collections import Counter, defaultdict
from itertools import repeat
from pathlib import Path

import yaml

CONFIG = Path(__file__).resolve().parent / "config.yaml"
SPLITS = ("train", "val", "test")
SPLIT_ALIASES = {"train": "train", "valid": "val", "val": "val", "test": "test"}
IMAGE_EXTS = {".jpg", ".jpeg", ".png", ".bmp", ".webp"}


def load_config(path=CONFIG):
    cfg = yaml.safe_load(Path(path).read_text(encoding="utf-8"))
    for ds_id, ds in cfg["datasets"].items():
        for src, target in ds["classes"].items():
            name = target["to"] if isinstance(target, dict) else target
            if name not in cfg["classes"]:
                raise ValueError(f"{ds_id}: lớp nguồn {src!r} gộp vào lớp không có trong classes: {name!r}")
    return cfg


def sha256(path):
    with open(path, "rb") as f:
        return hashlib.file_digest(f, "sha256").hexdigest()


def extract_all(cfg, data_root, raw_dir):
    """Kiểm SHA-256 của mọi zip với MANIFEST.csv và config.yaml rồi mới giải nén."""
    with open(data_root / "MANIFEST.csv", newline="", encoding="utf-8-sig") as f:
        manifest = {row["id"]: row["sha256"] for row in csv.DictReader(f)}
    errors = []
    for ds_id, ds in cfg["datasets"].items():
        zip_path = data_root / "raw" / ds_id / f"{ds_id}.zip"
        expected = manifest.get(ds_id)
        if expected != ds["sha256"]:
            errors.append(f"{ds_id}: sha256 trong config.yaml khác MANIFEST.csv ({expected})")
        elif not zip_path.is_file():
            errors.append(f"{ds_id}: thiếu {zip_path}")
        elif (actual := sha256(zip_path)) != expected:
            errors.append(f"{ds_id}: SHA-256 của zip là {actual}, MANIFEST.csv ghi {expected}")
    if errors:
        raise SystemExit("Dừng: dữ liệu không khớp MANIFEST.csv\n" + "\n".join(errors))

    for ds_id, ds in cfg["datasets"].items():
        dest = raw_dir / ds_id
        marker = dest / ".sha256"
        if marker.is_file() and marker.read_text() == ds["sha256"]:
            continue
        shutil.rmtree(dest, ignore_errors=True)
        with zipfile.ZipFile(data_root / "raw" / ds_id / f"{ds_id}.zip") as zf:
            zf.extractall(dest)
        marker.write_text(ds["sha256"])
    image_index.cache_clear()


@functools.cache
def image_index(root):
    index = defaultdict(list)
    for p in sorted(root.rglob("*")):
        if p.suffix.lower() in IMAGE_EXTS:
            index[p.name].append(p)
            index[p.stem].append(p)
    return index


def find_image(root, start, name):
    """Tìm ảnh theo đường dẫn tương đối từ thư mục nhãn đi lên tới gốc bộ, rồi theo tên file.

    Nhiều file cùng tên: ưu tiên file có đuôi đường dẫn khớp `name`; còn nhiều file khác nội dung thì trả None.
    """
    for d in (start, *start.parents):
        if (d / name).is_file():
            return d / name
        if d == root:
            break
    index = image_index(root)
    candidates = index.get(Path(name).name) or index.get(Path(name).stem, [])
    candidates = [c for c in candidates if c.as_posix().endswith("/" + name)] or candidates
    if len(candidates) == 1 or len({sha256(c) for c in candidates}) == 1:
        return candidates[0] if candidates else None
    return None


def find_file(root, rel):
    """File nhãn theo đường dẫn trong config; zip có thể bọc thêm thư mục nên tìm theo tên nếu không khớp."""
    if (root / rel).is_file():
        return root / rel
    hits = sorted(p for p in root.rglob(Path(rel).name) if p.is_file())
    hits = [p for p in hits if p.as_posix().endswith("/" + rel)] or hits
    if len(hits) != 1:
        found = [h.relative_to(root).as_posix() for h in hits]
        raise SystemExit(f"{root.name}: không xác định được file {rel!r}, tìm thấy: {found}")
    return hits[0]


def read_coco(root, ds, stats, cfg):
    for rel in ds["annotations"]:
        ann_path = find_file(root, rel)
        data = json.loads(ann_path.read_text(encoding="utf-8"))
        split = SPLIT_ALIASES.get(ann_path.stem)
        cats = {c["id"]: c["name"] for c in data["categories"]}
        licenses = {lic["id"]: lic.get("name", "") for lic in data.get("licenses") or []}
        by_image = defaultdict(list)
        for a in data["annotations"]:
            by_image[a["image_id"]].append(a)
        for img in data["images"]:
            lic = img.get("license")
            if "ODBL" in str(licenses.get(lic, lic) or "").upper() and not cfg["include_taco_odbl"]:
                stats["odbl_excluded"] += 1
                continue
            w, h = img["width"], img["height"]
            labels = [
                (cats[a["category_id"]], (x / w, y / h, (x + bw) / w, (y + bh) / h))
                for a in by_image[img["id"]]
                for x, y, bw, bh in [a["bbox"]]
            ]
            yield find_image(root, ann_path.parent, img["file_name"]), split, img["file_name"], labels


def read_voc(root, ds, stats, cfg):
    for xml_path in sorted(root.rglob("*.xml")):
        ann = ET.parse(xml_path).getroot()
        size = ann.find("size")
        if ann.tag != "annotation" or size is None:
            continue
        image = find_image(root, xml_path.parent, ann.findtext("filename") or xml_path.stem)
        w, h = float(size.findtext("width") or 0), float(size.findtext("height") or 0)
        if (not w or not h) and image is not None:
            from PIL import Image  # có sẵn qua ultralytics

            with Image.open(image) as im:
                w, h = im.size
        labels = []
        for obj in ann.iter("object"):
            bb = obj.find("bndbox")
            if bb is None or not w or not h:
                labels.append((obj.findtext("name").strip(), None))
                continue
            x0, y0, x1, y1 = (float(bb.findtext(k)) for k in ("xmin", "ymin", "xmax", "ymax"))
            labels.append((obj.findtext("name").strip(), (x0 / w, y0 / h, x1 / w, y1 / h)))
        yield image, None, xml_path.relative_to(root).with_suffix("").as_posix(), labels


def read_yolo(root, ds, stats, cfg):
    found = sorted(root.rglob("data.yaml"), key=lambda p: len(p.parts))
    if not found:
        raise SystemExit(f"{root}: không thấy data.yaml của bản export YOLOv8")
    names = yaml.safe_load(found[0].read_text(encoding="utf-8"))["names"]
    names = [str(n) for n in (names.values() if isinstance(names, dict) else names)]
    for split_dir in sorted(found[0].parent.iterdir()):
        split = SPLIT_ALIASES.get(split_dir.name)
        if split is None or not (split_dir / "images").is_dir():
            continue
        for img in sorted((split_dir / "images").iterdir()):
            if img.suffix.lower() not in IMAGE_EXTS:
                continue
            label_file = split_dir / "labels" / f"{img.stem}.txt"
            lines = label_file.read_text(encoding="utf-8").splitlines() if label_file.is_file() else []
            labels = [
                (names[int(parts[0])], yolo_box([float(v) for v in parts[1:]]))
                for parts in map(str.split, lines)
                if parts
            ]
            yield img, split, original_name(img.name), labels


READERS = {"coco": read_coco, "voc": read_voc, "yolo": read_yolo}


def yolo_box(values):
    """Dòng nhãn YOLO: 4 số là box (cx cy w h); nhiều hơn là polygon, lấy box bao nhỏ nhất."""
    if len(values) == 4:
        cx, cy, w, h = values
        return cx - w / 2, cy - h / 2, cx + w / 2, cy + h / 2
    xs, ys = values[0::2], values[1::2]
    return min(xs), min(ys), max(xs), max(ys)


def original_name(file_name):
    """Roboflow đặt tên `<gốc>_jpg.rf.<hash>.jpg`; mọi bản tăng cường của một ảnh gốc chung phần trước `.rf.`."""
    return file_name.split(".rf.")[0] if ".rf." in file_name else Path(file_name).stem


def frame_block(original, size):
    """Ảnh chụp liên tiếp (tên kết thúc bằng số thứ tự): gộp mỗi `size` số liền nhau thành một ảnh gốc để chia tập."""
    name = original.rsplit("/", 1)[-1]
    m = re.fullmatch(r"(.*?)(\d+)", name)
    return f"{m[1]}#{int(m[2]) // size}" if m else name


def image_signature(path):
    """(pHash, pHash của ảnh lật ngang, ảnh xám 16x16) để tìm ảnh gần trùng; None nếu không đọc được ảnh."""
    import cv2  # có sẵn qua ultralytics
    import numpy as np
    from PIL import Image

    def phash(gray):
        d = cv2.dct(gray.astype(np.float32))[:8, :8].flatten()
        bits = d > np.median(d[1:])
        bits[0] = False
        return int("".join("01"[int(b)] for b in bits), 2)

    try:
        with Image.open(path) as im:
            im.draft("L", (96, 96))
            gray = np.asarray(im.convert("L"))
    except OSError:
        return None
    small = cv2.resize(gray, (32, 32), interpolation=cv2.INTER_AREA)
    return phash(small), phash(small[:, ::-1].copy()), cv2.resize(gray, (16, 16), interpolation=cv2.INTER_AREA)


def near_duplicates(queries, refs, max_distance=4, min_corr=0.9):
    """Chỉ số các chữ ký trong `queries` có ảnh gần trùng (kể cả lật ngang) trong `refs`."""
    import numpy as np

    def unit(thumbs):
        x = thumbs.reshape(len(thumbs), -1).astype(np.float32)
        x -= x.mean(1, keepdims=True)
        return x / np.maximum(np.linalg.norm(x, axis=1, keepdims=True), 1e-6)

    if not queries or not refs:
        return set()
    ref_hash = np.array([r[0] for r in refs], dtype=np.uint64)
    ref_thumb = unit(np.stack([r[2] for r in refs]))
    found = set()
    for hash_i, flip in ((0, False), (1, True)):
        q_hash = np.array([q[hash_i] for q in queries], dtype=np.uint64)
        thumbs = np.stack([q[2] for q in queries])
        q_thumb = unit(thumbs[:, :, ::-1] if flip else thumbs)
        for start in range(0, len(queries), 500):
            dist = np.bitwise_count(q_hash[start:start + 500, None] ^ ref_hash[None, :])
            qi, ri = np.nonzero(dist <= max_distance)
            corr = (q_thumb[start + qi] * ref_thumb[ri]).sum(1)
            found.update((start + qi[corr >= min_corr]).tolist())
    return found


def drop_leaked(records):
    """Bỏ khỏi val/test ảnh gần trùng với train, rồi bỏ khỏi val ảnh gần trùng với test, xét trên mọi dataset.

    Chia theo tên ảnh gốc không bắt được ảnh đăng lại dưới tên khác, ở dataset khác, hay khung chụp liên tiếp.
    Trả (records còn lại, số ảnh bỏ theo dataset).
    """
    with concurrent.futures.ProcessPoolExecutor(max_workers=4) as pool:
        signatures = list(pool.map(image_signature, [r["image"] for r in records], chunksize=64))
    by_split = defaultdict(list)
    for i, r in enumerate(records):
        if signatures[i] is not None:
            by_split[r["split"]].append(i)
    leaked = set()
    for query, ref in (("val", "train"), ("test", "train"), ("val", "test")):
        q = [i for i in by_split[query] if i not in leaked]
        refs = [signatures[i] for i in by_split[ref] if i not in leaked]
        leaked |= {q[k] for k in near_duplicates([signatures[i] for i in q], refs)}
    return [r for i, r in enumerate(records) if i not in leaked], Counter(records[i]["dataset"] for i in leaked)


def map_labels(labels, class_map, class_index, original):
    """Gộp nhãn nguồn về lớp WRMS; box (x0, y0, x1, y1) chuẩn hóa → (lớp, cx, cy, w, h)."""
    kept, dropped = [], Counter()
    for src, box in labels:
        target = class_map.get(src, class_map.get("*"))
        if isinstance(target, dict):
            target = target["to"] if original in target["only"] else None
        if box is None:
            dropped[f"{src} (không có box)"] += 1
            continue
        x0, y0, x1, y1 = (min(max(v, 0.0), 1.0) for v in box)
        if target is None or x1 <= x0 or y1 <= y0:
            dropped[src if target is None else f"{src} (box rỗng)"] += 1
            continue
        kept.append((class_index[target], (x0 + x1) / 2, (y0 + y1) / 2, x1 - x0, y1 - y0))
    return kept, dropped


def write_image(src, dst, max_size):
    """Ảnh có cạnh dài hơn max_size thì lưu bản thu nhỏ để mỗi epoch không phải giải mã ảnh lớn; còn lại chép nguyên.

    Xoay theo EXIF trước khi thu nhỏ, như cv2.imread của Ultralytics làm với ảnh gốc. Ảnh PIL không đọc được thì
    chép nguyên để Ultralytics báo ảnh hỏng như trước.
    """
    if max_size:
        from PIL import Image, ImageOps  # có sẵn qua ultralytics

        try:
            with Image.open(src) as im:
                if max(im.size) > max_size:
                    im.draft("RGB", (max_size, max_size))  # JPEG: giải mã sẵn ở tỉ lệ nhỏ, nhanh hơn nhiều
                    im = ImageOps.exif_transpose(im)
                    im.thumbnail((max_size, max_size))
                    if dst.suffix.lower() in (".jpg", ".jpeg") and im.mode not in ("RGB", "L"):
                        im = im.convert("RGB")
                    im.save(dst, quality=95)
                    return
        except OSError:
            pass
    shutil.copyfile(src, dst)


def assign_splits(records, ratios, seed):
    """Chia theo ảnh gốc: mọi ảnh cùng (dataset, ảnh gốc) vào cùng một tập.

    Bộ có split sẵn giữ split đó; ảnh gốc nằm ở nhiều split thì dồn cả nhóm về train. Bộ có split sẵn nhưng
    thiếu val hoặc test (export chỉ có train, hoặc mọi ảnh val/test trùng gốc với train) thì chia lại như bộ chưa chia.
    Trả (số nhóm ảnh gốc bị dồn theo dataset, tập dataset bị chia lại).
    """
    given = defaultdict(set)
    for r in records:
        given[r["dataset"], r["original"]].add(r["split"])
    chosen, moved, unsplit = {}, Counter(), defaultdict(list)
    for key, splits in given.items():
        if None in splits:
            unsplit[key[0]].append(key)
        elif len(splits) == 1:
            chosen[key] = next(iter(splits))
        else:
            chosen[key] = "train"
            moved[key[0]] += 1
    kept = defaultdict(set)
    for key, split in chosen.items():
        kept[key[0]].add(split)
    resplit = {ds_id for ds_id, splits in kept.items() if not {"val", "test"} <= splits}
    for key in [k for k in chosen if k[0] in resplit]:
        del chosen[key]
        unsplit[key[0]].append(key)
    for ds_id in resplit:
        moved.pop(ds_id, None)
    for ds_id, keys in unsplit.items():
        keys.sort()
        random.Random(f"{seed}:{ds_id}").shuffle(keys)
        n_train = round(len(keys) * ratios["train"])
        n_val = round(len(keys) * ratios["val"])
        for i, key in enumerate(keys):
            chosen[key] = "train" if i < n_train else "val" if i < n_train + n_val else "test"
    for r in records:
        r["split"] = chosen[r["dataset"], r["original"]]
    return moved, resplit


def prepare(data_root, work_dir, cfg):
    data_root, work_dir = Path(data_root), Path(work_dir)
    raw_dir, out = work_dir / "raw", work_dir / "yolo"
    extract_all(cfg, data_root, raw_dir)

    classes = list(cfg["classes"])
    class_index = {name: i for i, name in enumerate(classes)}
    records, per_dataset = [], {}
    for ds_id, ds in cfg["datasets"].items():
        st = per_dataset[ds_id] = {
            "odbl_excluded": 0, "dropped_images": 0, "unlabelled": 0, "background": 0, "partial": 0, "leaked": 0,
            "dropped_labels": Counter(), "problems": Counter(),
        }
        root = raw_dir / ds_id
        seen = set()
        for image, split, original, labels in READERS[ds["format"]](root, ds, st, cfg):
            st["read"] = st.get("read", 0) + 1
            if image is None:
                st["problems"]["không tìm thấy file ảnh (hoặc trùng tên)"] += 1
                continue
            if image.resolve() in seen:
                st["problems"]["một file ảnh có nhiều bản nhãn"] += 1
                continue
            seen.add(image.resolve())
            boxes, dropped = map_labels(labels, ds["classes"], class_index, original)
            st["dropped_labels"].update(dropped)
            if labels and not boxes:
                st["dropped_images"] += 1
                continue
            if not labels and not ds.get("keep_unlabelled"):
                # Ảnh không nhãn của các bộ khác phần lớn vẫn có pin/rác (xem tay 26/12/2026): giữ làm ảnh nền là dạy sai.
                st["unlabelled"] += 1
                continue
            if dropped and ds.get("drop_partial"):
                st["partial"] += 1
                continue
            if "frame_block" in ds:
                original = frame_block(original, ds["frame_block"])
            records.append({"dataset": ds_id, "image": image, "split": split, "original": original, "boxes": boxes})
    moved, resplit = assign_splits(records, cfg["split"], cfg["seed"])
    if cfg["drop_leaked"]:
        records, leaked = drop_leaked(records)
        for ds_id, n in leaked.items():
            per_dataset[ds_id]["leaked"] = n

    shutil.rmtree(out, ignore_errors=True)
    per_class = {c: {s: {"images": 0, "labels": 0} for s in SPLITS} for c in classes}
    copies = []
    for r in records:
        rel = r["image"].relative_to(raw_dir / r["dataset"]).with_suffix("").as_posix()
        stem = r["dataset"] + "__" + re.sub(r"[^A-Za-z0-9._-]+", "_", rel)
        image_dst = out / "images" / r["split"] / (stem + r["image"].suffix)
        label_dst = out / "labels" / r["split"] / (stem + ".txt")
        if label_dst.exists():
            raise SystemExit(f"Dừng: hai ảnh trùng tên sau khi đổi tên: {label_dst.name}")
        image_dst.parent.mkdir(parents=True, exist_ok=True)
        label_dst.parent.mkdir(parents=True, exist_ok=True)
        copies.append((r["image"], image_dst))
        label_dst.write_text("".join(f"{c} {x:.6f} {y:.6f} {w:.6f} {h:.6f}\n" for c, x, y, w, h in r["boxes"]))
        for c, n in Counter(classes[b[0]] for b in r["boxes"]).items():
            per_class[c][r["split"]]["images"] += 1
            per_class[c][r["split"]]["labels"] += n
        per_dataset[r["dataset"]].setdefault("images", Counter())[r["split"]] += 1
        per_dataset[r["dataset"]]["background"] += not r["boxes"]
    with concurrent.futures.ProcessPoolExecutor() as pool:
        srcs, dsts = [c[0] for c in copies], [c[1] for c in copies]
        list(pool.map(write_image, srcs, dsts, repeat(cfg["max_image_size"]), chunksize=64))

    for ds_id, st in per_dataset.items():
        st["moved_groups"] = moved[ds_id]
        st["resplit"] = ds_id in resplit
    stats = {"classes": cfg["classes"], "per_class": per_class, "per_dataset": per_dataset}
    out.mkdir(parents=True, exist_ok=True)
    (out / "stats.json").write_text(json.dumps(stats, ensure_ascii=False, indent=2), encoding="utf-8")
    (out / "stats.md").write_text(stats_markdown(stats), encoding="utf-8")

    problems = [
        f"lớp dưới {cfg['min_labels_per_class']} nhãn sau khi gộp: {c} (hỏi nhóm trước khi bỏ lớp)"
        for c in classes if sum(per_class[c][s]["labels"] for s in SPLITS) < cfg["min_labels_per_class"]
    ] + [
        f"lớp {c} không có nhãn trong {s}"
        for c in classes for s in ("val", "test")
        if cfg["min_labels_per_class"] and per_class[c][s]["labels"] == 0
    ] + [
        f"dataset {ds_id}: {st['problems']['không tìm thấy file ảnh (hoặc trùng tên)']}/{st.get('read', 0)} ảnh "
        "không tìm thấy hoặc không xác định được file"
        for ds_id, st in per_dataset.items()
        if not st.get("images") or st["problems"]["không tìm thấy file ảnh (hoặc trùng tên)"] > 0.01 * st.get("read", 0)
    ]
    if problems:
        raise SystemExit(f"Dừng (xem {out / 'stats.md'}):\n" + "\n".join(problems))
    data = {"path": str(out.resolve()), "train": "images/train", "val": "images/val", "test": "images/test",
            "names": dict(enumerate(classes))}
    (out / "data.yaml").write_text(yaml.safe_dump(data, sort_keys=False, allow_unicode=True), encoding="utf-8")
    return stats


def stats_markdown(stats):
    def join(counter):
        return "; ".join(f"{k}: {v}" for k, v in sorted(counter.items())) or "—"

    lines = [
        "### Số ảnh và số nhãn theo lớp WRMS (sau khi gộp)",
        "",
        "| Lớp | Nhóm | Ảnh train | Nhãn train | Ảnh val | Nhãn val | Ảnh test | Nhãn test | Tổng nhãn |",
        "| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |",
    ]
    for c, group in stats["classes"].items():
        row = stats["per_class"][c]
        cells = [str(row[s][k]) for s in SPLITS for k in ("images", "labels")]
        lines.append(f"| `{c}` | {group} | {' | '.join(cells)} | {sum(row[s]['labels'] for s in SPLITS)} |")
    lines += [
        "",
        "### Theo dataset",
        "",
        "| Dataset | Ảnh train | Ảnh val | Ảnh test | Trong đó ảnh nền | Ảnh không nhãn (bỏ) | Ảnh bỏ (hết nhãn) | Ảnh bỏ (chỉ còn một phần nhãn) | Ảnh val/test gần trùng (bỏ) | Ảnh ODbL loại | Ảnh gốc ở nhiều split (dồn về train) | Split sẵn thiếu val/test, chia lại | Nhãn bỏ theo lớp nguồn | Lỗi đọc |",
        "| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | --- | --- | --- |",
    ]
    for ds_id, st in stats["per_dataset"].items():
        images = st.get("images", {})
        lines.append(
            f"| {ds_id} | {' | '.join(str(images.get(s, 0)) for s in SPLITS)} | {st['background']} | {st['unlabelled']} | "
            f"{st['dropped_images']} | {st['partial']} | {st['leaked']} | {st['odbl_excluded']} | {st['moved_groups']} | {'có' if st['resplit'] else '—'} | "
            f"{join(st['dropped_labels'])} | {join(st['problems'])} |"
        )
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--data-root", required=True, type=Path,
                        help="thư mục WRMS-datasets (có MANIFEST.csv và raw/<ID>/<ID>.zip)")
    parser.add_argument("--work-dir", required=True, type=Path,
                        help="thư mục giải nén và dữ liệu YOLO, nên ở đĩa cục bộ")
    parser.add_argument("--config", type=Path, default=CONFIG)
    args = parser.parse_args()
    print(stats_markdown(prepare(args.data_root, args.work_dir, load_config(args.config))))


if __name__ == "__main__":
    main()
