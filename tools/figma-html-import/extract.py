"""Trích các màn hình trong mockups/*.html thành JSON để plugin Figma dựng lại.

Chạy:  python extract.py            (tất cả)
       python extract.py web-hang-cho.html mobile-can-xu-ly.html
Ra:    out/web.json, out/mobile.json, out/mini-app.json
"""
import json
import sys
from pathlib import Path

from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
MOCKS = HERE.parent.parent / "_bmad-output/planning-artifacts/ux-designs/ux-DATN-2026-11-22/mockups"
OUT = HERE / "out"
JS = (HERE / "extract.js").read_text(encoding="utf-8")

# Bỏ hai file thăm dò (không phải màn hình của sản phẩm)
SKIP = {"web-density-options.html", "directions-mini-app.html"}
# Hai mock Web cũ vẽ trong khung trình duyệt giả; lấy phần viewport .vp
CUSTOM_SELECTOR = {"web-chi-tiet-nhom.html": ".shell", "web-nghiem-thu.html": ".vp"}


def surface(name: str) -> str:
    if name.startswith("web-"):
        return "web"
    if name.startswith("mobile-"):
        return "mobile"
    return "mini-app"


def main():
    names = sys.argv[1:] or sorted(p.name for p in MOCKS.glob("*.html") if p.name not in SKIP)
    OUT.mkdir(exist_ok=True)
    groups = {"web": [], "mobile": [], "mini-app": []}
    with sync_playwright() as pw:
        browser = pw.chromium.launch()
        for name in names:
            selector = CUSTOM_SELECTOR.get(name) or (".frame" if name.startswith("web-") else ".ph")
            page = browser.new_page(viewport={"width": 1500, "height": 1000})
            page.goto((MOCKS / name).as_uri())
            page.evaluate("document.fonts.ready")
            res = page.evaluate(JS, {"selector": selector})
            page.close()
            for s in res["screens"]:
                s["root"]["x"] = 0
                s["root"]["y"] = 0
                s["file"] = name
            groups[surface(name)].extend(res["screens"])
            c = res["count"]
            print(f"{name}: {len(res['screens'])} màn, {c['f']} khung, {c['r']} viền, {c['t']} dòng chữ, {c['svg']} icon")
        browser.close()
    for key, screens in groups.items():
        if not screens:
            continue
        path = OUT / f"{key}.json"
        path.write_text(json.dumps({"surface": key, "screens": screens}, ensure_ascii=False, separators=(",", ":")), encoding="utf-8")
        print(f"-> {path.name}: {len(screens)} màn, {path.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()
