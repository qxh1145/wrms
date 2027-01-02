import json
import re
import zipfile
from pathlib import Path
from types import SimpleNamespace

import pytest
import yaml

from pipelines import detect
from pipelines.train import prepare_data as pd

AI_ROOT = Path(__file__).resolve().parents[1]
GROUPS = {"general", "construction", "bulky", "hazardous", "medical"}


def test_class_list_and_groups_cover_story_table():
    cfg = pd.load_config()
    assert list(cfg["classes"]) == [
        "general_waste", "construction_waste", "bulky_waste",
        "battery", "car_battery", "fluorescent_lamp",
        "syringe", "gauze", "medicine_bottle",
        "chemical_container", "needle",
    ]
    assert set(cfg["classes"].values()) == GROUPS
    targets = {t["to"] if isinstance(t, dict) else t for ds in cfg["datasets"].values() for t in ds["classes"].values()}
    assert targets == set(cfg["classes"])


def test_unknown_target_class_is_rejected(tmp_path):
    cfg = yaml.safe_load(pd.CONFIG.read_text(encoding="utf-8"))
    cfg["datasets"]["codd"]["classes"]["brick"] = "bricks"
    path = tmp_path / "config.yaml"
    path.write_text(yaml.safe_dump(cfg), encoding="utf-8")
    with pytest.raises(ValueError, match="bricks"):
        pd.load_config(path)


def test_map_labels_merges_drops_and_clips():
    index = {"general_waste": 0, "battery": 3, "fluorescent_lamp": 5}
    class_map = {"Battery": "battery", "*": "general_waste"}
    kept, dropped = pd.map_labels(
        [("Battery", (0.1, 0.2, 0.3, 0.4)), ("Drink can", (-0.2, 0.0, 0.2, 0.5)), ("Battery", (0.5, 0.5, 0.5, 0.9))],
        class_map, index, "a",
    )
    assert [k[0] for k in kept] == [3, 0]
    assert kept[0][1:] == pytest.approx((0.2, 0.3, 0.2, 0.2))
    assert kept[1][1:] == pytest.approx((0.1, 0.25, 0.2, 0.5))
    assert dropped == {"Battery (box rỗng)": 1}

    ewaste = {"Battery": "battery", "Light-bulb": {"to": "fluorescent_lamp", "only": ["cfl_jpg"]}}
    box = (0.1, 0.1, 0.2, 0.2)
    assert pd.map_labels([("Light-bulb", box), ("Cable", box)], ewaste, index, "bulb_jpg")[0] == []
    assert pd.map_labels([("Light-bulb", box)], ewaste, index, "cfl_jpg")[0][0][0] == 5


def test_polygon_line_becomes_bounding_box():
    assert pd.yolo_box([0.5, 0.5, 0.2, 0.4]) == pytest.approx((0.4, 0.3, 0.6, 0.7))
    assert pd.yolo_box([0.1, 0.1, 0.5, 0.1, 0.5, 0.6, 0.2, 0.4]) == (0.1, 0.1, 0.5, 0.6)


def test_roboflow_augmented_copies_share_original():
    assert pd.original_name("IMG_1_jpg.rf.abc.jpg") == pd.original_name("IMG_1_jpg.rf.def.jpg") == "IMG_1_jpg"
    assert pd.original_name("batch_1/000006.jpg") == "000006"


def test_split_keeps_every_original_in_one_split():
    records = [
        {"dataset": "battery-car", "original": f"p{i}_jpg", "split": None}
        for i in range(200) for _ in range(3)
    ]
    assert pd.assign_splits(records, {"train": 0.8, "val": 0.1, "test": 0.1}, 1) == ({}, set())
    by_original = {}
    for r in records:
        by_original.setdefault(r["original"], set()).add(r["split"])
    assert all(len(s) == 1 for s in by_original.values())
    counts = [sum(s == {name} for s in by_original.values()) for name in pd.SPLITS]
    assert counts == [160, 20, 20]


def test_given_split_leak_moves_whole_original_to_train():
    records = [
        {"dataset": "d", "original": "p1_jpg", "split": "train"},
        {"dataset": "d", "original": "p1_jpg", "split": "val"},
        {"dataset": "d", "original": "p2_jpg", "split": "test"},
        {"dataset": "d", "original": "p3_jpg", "split": "val"},
    ]
    assert pd.assign_splits(records, {"train": 0.8, "val": 0.1, "test": 0.1}, 1) == ({"d": 1}, set())
    assert [r["split"] for r in records] == ["train", "train", "test", "val"]


def test_given_split_without_val_or_test_is_resplit_by_original():
    records = [{"dataset": "syringe-seg", "original": f"s{i}_jpg", "split": "train"} for i in range(50) for _ in range(2)]
    records += [
        {"dataset": "kiettuan", "original": "k1_jpg", "split": "train"},
        {"dataset": "kiettuan", "original": "k1_jpg", "split": "valid"},
    ]
    moved, resplit = pd.assign_splits(records, {"train": 0.8, "val": 0.1, "test": 0.1}, 1)
    assert moved == {} and resplit == {"syringe-seg", "kiettuan"}
    by_original = {}
    for r in records:
        by_original.setdefault((r["dataset"], r["original"]), set()).add(r["split"])
    assert all(len(s) == 1 for s in by_original.values())
    assert {next(iter(s)) for k, s in by_original.items() if k[0] == "syringe-seg"} == {"train", "val", "test"}


def make_zip(path, files):
    path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(path, "w") as zf:
        for name, content in files.items():
            zf.writestr(name, content)


def voc(filename, objects):
    objs = "".join(
        f"<object><name>{n}</name><bndbox><xmin>{b[0]}</xmin><ymin>{b[1]}</ymin>"
        f"<xmax>{b[2]}</xmax><ymax>{b[3]}</ymax></bndbox></object>"
        for n, b in objects
    )
    return f"<annotation><filename>{filename}</filename><size><width>100</width><height>50</height></size>{objs}</annotation>"


@pytest.fixture
def fake_data(tmp_path):
    """WRMS-datasets giả: TACO (COCO, có ảnh ODbL), CODD (VOC), battery-automotive (YOLO polygon, có ảnh tăng cường)."""
    root = tmp_path / "WRMS-datasets"
    taco_images = [{"id": i, "file_name": f"batch_1/{i:06d}.jpg", "width": 200, "height": 100, "license": None}
                   for i in range(10)]
    taco_images[1]["license"] = "ODBL (c) OpenLitterMap & Contributors"
    taco = {
        "categories": [{"id": 1, "name": "Battery"}, {"id": 2, "name": "Drink can"}],
        "images": taco_images,
        "annotations": [{"image_id": 0, "category_id": 1, "bbox": [20, 10, 40, 20]}]
        + [{"image_id": i, "category_id": 2, "bbox": [0, 0, 100, 50]} for i in range(1, 9)],
    }
    make_zip(root / "raw/taco/taco.zip", {
        "original/annotations.json": json.dumps(taco),
        **{f"original/{img['file_name']}": b"jpg" for img in taco_images},
    })
    make_zip(root / "raw/codd/codd.zip", {
        "CODD/Annotations/x1.xml": voc("x1.jpg", [("brick", (10, 5, 30, 25)), ("plastic", (0, 0, 5, 5))]),
        "CODD/Annotations/x2.xml": voc("x2.jpg", [("plastic", (0, 0, 5, 5))]),
        "CODD/Annotations/x3.xml": "<annotation><filename>x3.jpg</filename><size><width>100</width>"
                                   "<height>50</height></size><object><name>brick</name><polygon/></object></annotation>",
        "CODD/JPEGImages/x1.jpg": b"jpg",
        "CODD/JPEGImages/x2.jpg": b"jpg",
        "CODD/JPEGImages/x3.jpg": b"jpg",
    })
    polygon = "0 0.1 0.1 0.5 0.1 0.5 0.6\n"
    make_zip(root / "raw/battery-automotive/battery-automotive.zip", {
        "data.yaml": yaml.safe_dump({"names": ["Automotive Battery", "Bike Battery", "Dry Cell",
                                               "Laptop Battery", "Smartphone Battery"]}),
        "train/images/p1_jpg.rf.aaa.jpg": b"jpg", "train/labels/p1_jpg.rf.aaa.txt": polygon,
        "train/images/p1_jpg.rf.bbb.jpg": b"jpg", "train/labels/p1_jpg.rf.bbb.txt": polygon,
        "valid/images/p1_jpg.rf.ccc.jpg": b"jpg", "valid/labels/p1_jpg.rf.ccc.txt": polygon,
        "valid/images/p2_jpg.rf.ddd.jpg": b"jpg", "valid/labels/p2_jpg.rf.ddd.txt": "2 0.5 0.5 0.2 0.2\n",
        "test/images/p3_jpg.rf.eee.jpg": b"jpg", "test/labels/p3_jpg.rf.eee.txt": polygon,
    })

    cfg = pd.load_config()
    cfg["datasets"] = {k: cfg["datasets"][k] for k in ("taco", "codd", "battery-automotive")}
    cfg["min_labels_per_class"] = 0
    cfg["max_image_size"] = 0  # ảnh giả không phải JPEG thật
    cfg["drop_leaked"] = False
    del cfg["datasets"]["codd"]["drop_partial"]
    rows = ["id,ten,sha256"]
    for ds_id, ds in cfg["datasets"].items():
        ds["sha256"] = pd.sha256(root / f"raw/{ds_id}/{ds_id}.zip")
        rows.append(f"{ds_id},{ds_id},{ds['sha256']}")
    (root / "MANIFEST.csv").write_text("\n".join(rows) + "\n", encoding="utf-8")
    return root, tmp_path / "work", cfg


def test_prepare_builds_yolo_dataset(fake_data):
    root, work, cfg = fake_data
    stats = pd.prepare(root, work, cfg)
    out = work / "yolo"

    data = yaml.safe_load((out / "data.yaml").read_text(encoding="utf-8"))
    assert data["names"] == dict(enumerate(cfg["classes"]))

    taco = stats["per_dataset"]["taco"]
    assert taco["odbl_excluded"] == 1 and taco["unlabelled"] == 1
    assert not list(out.glob("images/*/taco__original_batch_1_000001.jpg"))
    codd = stats["per_dataset"]["codd"]
    assert codd["dropped_images"] == 2 and codd["dropped_labels"] == {"plastic": 2, "brick (không có box)": 1}
    assert not list(out.glob("labels/*/codd__CODD_JPEGImages_x3.txt"))
    assert stats["per_dataset"]["battery-automotive"]["moved_groups"] == 1

    labels = {p.stem: (p.parent.name, p.read_text()) for p in out.glob("labels/*/*.txt")}
    assert "taco__original_batch_1_000009" not in labels  # ảnh không nhãn bị bỏ, không thành ảnh nền
    assert labels["taco__original_batch_1_000000"][1] == "3 0.200000 0.200000 0.200000 0.200000\n"
    assert labels["codd__CODD_JPEGImages_x1"][1] == "1 0.200000 0.300000 0.200000 0.400000\n"
    assert labels["battery-automotive__test_images_p3_jpg.rf.eee"] == ("test", "4 0.300000 0.350000 0.400000 0.500000\n")
    assert labels["battery-automotive__valid_images_p1_jpg.rf.ccc"][0] == "train"

    splits_by_original = {}
    for stem, (split, _) in labels.items():
        if m := re.search(r"images_(.+)\.rf\.", stem):
            splits_by_original.setdefault(m[1], set()).add(split)
    assert splits_by_original == {"p1_jpg": {"train"}, "p2_jpg": {"val"}, "p3_jpg": {"test"}}
    assert all(p.is_file() and not p.is_symlink() for p in out.glob("images/*/*"))
    assert "| `car_battery` | hazardous |" in (out / "stats.md").read_text(encoding="utf-8")


def test_drop_partial_removes_images_with_dropped_labels(fake_data):
    root, work, cfg = fake_data
    cfg["datasets"]["codd"]["drop_partial"] = True
    with pytest.raises(SystemExit, match="dataset codd"):  # x1 là ảnh CODD duy nhất còn nhãn, và có nhãn plastic bị loại
        pd.prepare(root, work, cfg)
    assert json.loads((work / "yolo/stats.json").read_text(encoding="utf-8"))["per_dataset"]["codd"]["partial"] == 1


def test_keep_unlabelled_keeps_background_only_for_that_dataset(fake_data):
    root, work, cfg = fake_data
    cfg["datasets"]["taco"]["keep_unlabelled"] = True
    stats = pd.prepare(root, work, cfg)
    taco = stats["per_dataset"]["taco"]
    assert taco["background"] == 1 and taco["unlabelled"] == 0
    assert stats["per_dataset"]["battery-automotive"]["background"] == 0
    [label] = (work / "yolo").glob("labels/*/taco__original_batch_1_000009.txt")
    assert label.read_text() == ""
    assert len(list((work / "yolo").glob("images/*/taco__original_batch_1_000009.jpg"))) == 1


def test_frame_block_groups_consecutive_frames():
    assert pd.frame_block("CODD/training/foam-2736", 50) == pd.frame_block("CODD/testing/foam-2749", 50)
    assert pd.frame_block("training/foam-2749", 50) != pd.frame_block("training/foam-2750", 50)
    assert pd.frame_block("training/foam-10", 50) != pd.frame_block("training/w-10", 50)
    assert pd.frame_block("training/abc", 50) == "abc"


def test_drop_leaked_finds_reencoded_and_flipped_copies(tmp_path):
    pytest.importorskip("cv2")
    np = pytest.importorskip("numpy")
    Image = pytest.importorskip("PIL.Image")

    def picture(seed):
        small = np.random.default_rng(seed).integers(0, 255, (6, 6, 3), dtype=np.uint8)
        return Image.fromarray(small).resize((320, 320), Image.Resampling.BICUBIC)

    a, b, c = picture(1), picture(2), picture(3)
    files = {
        "a_train": a, "a_val": a.resize((200, 200)), "a_test": a.transpose(Image.Transpose.FLIP_LEFT_RIGHT),
        "b_val": b, "b_test": b.resize((250, 250)), "c_test": c,
    }
    records = []
    for name, im in files.items():
        im.save(tmp_path / f"{name}.jpg", quality=80)
        records.append({"dataset": name[0], "image": tmp_path / f"{name}.jpg", "split": name.split("_")[1]})
    (tmp_path / "broken.jpg").write_bytes(b"jpg")
    records.append({"dataset": "broken", "image": tmp_path / "broken.jpg", "split": "val"})
    kept, leaked = pd.drop_leaked(records)
    assert [r["image"].stem for r in kept] == ["a_train", "b_test", "c_test", "broken"]
    assert leaked == {"a": 2, "b": 1}


def test_write_image_shrinks_large_images_and_applies_exif(tmp_path):
    Image = pytest.importorskip("PIL.Image")
    big, small = tmp_path / "big.jpg", tmp_path / "small.jpg"
    exif = Image.Exif()
    exif[0x0112] = 6  # xoay 90°: ảnh lưu 1200x600, hiển thị 600x1200
    Image.new("RGB", (1200, 600)).save(big, exif=exif)
    Image.new("RGB", (300, 200)).save(small)
    pd.write_image(big, tmp_path / "out_big.jpg", 640)
    pd.write_image(small, tmp_path / "out_small.jpg", 640)
    with Image.open(tmp_path / "out_big.jpg") as im:
        assert im.size == (320, 640) and not im.getexif().get(0x0112)
    assert (tmp_path / "out_small.jpg").read_bytes() == small.read_bytes()


def test_prepare_stops_when_dataset_images_are_missing(fake_data):
    root, work, cfg = fake_data
    cfg["datasets"]["codd"]["format"] = "coco"
    cfg["datasets"]["codd"]["annotations"] = []
    with pytest.raises(SystemExit, match="dataset codd"):
        pd.prepare(root, work, cfg)


def test_find_image_does_not_guess_between_same_named_files(tmp_path):
    for batch, content in (("batch_1", b"one"), ("batch_2", b"two")):
        (tmp_path / "data" / batch).mkdir(parents=True)
        (tmp_path / "data" / batch / "000001.jpg").write_bytes(content)
    (tmp_path / "copy").mkdir()
    (tmp_path / "copy" / "000002.jpg").write_bytes(b"same")
    (tmp_path / "data" / "batch_1" / "000002.jpg").write_bytes(b"same")
    ann = tmp_path / "ann"
    ann.mkdir()
    assert pd.find_image(tmp_path, ann, "batch_2/000001.jpg") == tmp_path / "data/batch_2/000001.jpg"
    assert pd.find_image(tmp_path, ann, "000001.jpg") is None
    assert pd.find_image(tmp_path, ann, "000002.jpg") is not None


def test_find_file_handles_extra_top_folder(tmp_path):
    (tmp_path / "TACO-master/data").mkdir(parents=True)
    (tmp_path / "TACO-master/data/annotations.json").write_text("{}")
    assert pd.find_file(tmp_path, "original/annotations.json") == tmp_path / "TACO-master/data/annotations.json"
    (tmp_path / "other").mkdir()
    (tmp_path / "other/annotations.json").write_text("{}")
    with pytest.raises(SystemExit, match="TACO-master/data/annotations.json"):
        pd.find_file(tmp_path, "original/annotations.json")


def test_prepare_stops_on_sha256_mismatch(fake_data):
    root, work, cfg = fake_data
    make_zip(root / "raw/codd/codd.zip", {"other.txt": "x"})
    with pytest.raises(SystemExit, match="codd: SHA-256"):
        pd.prepare(root, work, cfg)
    assert not (work / "raw").exists()


def test_prepare_stops_when_class_has_too_few_labels(fake_data):
    root, work, cfg = fake_data
    cfg["min_labels_per_class"] = 50
    with pytest.raises(SystemExit, match="dưới 50 nhãn"):
        pd.prepare(root, work, cfg)
    assert (work / "yolo/stats.md").is_file() and not (work / "yolo/data.yaml").exists()


class FakeModel:
    def predict(self, image, conf, verbose):
        self.conf = conf
        boxes = SimpleNamespace(cls=SimpleNamespace(tolist=lambda: [3, 0, 3, 8]),
                                conf=SimpleNamespace(tolist=lambda: [0.61, 0.9, 0.7234, 0.2]))
        return [SimpleNamespace(names=dict(enumerate(pd.load_config()["classes"])), boxes=boxes)]


def test_detect_uses_threshold_parameter():
    model = FakeModel()
    assert detect.detect("image.jpg", 0.5, model=model) == [
        {"wasteType": "general_waste", "confidence": 0.9, "group": "general"},
        {"wasteType": "battery", "confidence": 0.723, "group": "hazardous"},
    ]
    assert model.conf == 0.5
    assert [d["wasteType"] for d in detect.detect("image.jpg", 0.1, model=model)][-1] == "medicine_bottle"
    with pytest.raises(ValueError):
        detect.detect("image.jpg", 1.5, model=model)


def test_ultralytics_is_imported_only_in_pipelines():
    files = [p for d in AI_ROOT.iterdir() if d.name not in {".venv", "pipelines"} for p in d.rglob("*.py")]
    offenders = [p for p in files if re.search(r"^\s*(import|from)\s+ultralytics", p.read_text(encoding="utf-8"), re.M)]
    assert offenders == []
