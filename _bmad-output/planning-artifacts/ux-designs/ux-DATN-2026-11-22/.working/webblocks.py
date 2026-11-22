"""Tách EXPERIENCE.md thành khối Web và khối Mini App (dùng chung cho check-polish-web-experience.py).

Khối Web: dòng `| W-…` và đoạn từ `**Web.**` tới hết § Tham chiếu hình; gạch đầu dòng `- **…Web…:**`
ở § Tóm tắt nhanh; mọi tiểu mục `### Web…` tới heading ## hoặc ### kế tiếp.
"""
import re
import sys


def split(text):
    """Trả về list (kind, label, text) theo thứ tự; kind là 'web' hoặc 'mini'."""
    out, h2, in_web, web_label, ref_web = [], "", False, "", False

    def push(kind, label, line):
        if out and out[-1][0] == kind and out[-1][1] == label:
            out[-1][2].append(line)
        else:
            out.append([kind, label, [line]])

    for line in text.splitlines(keepends=True):
        m2 = re.match(r"^## (.+)", line)
        m3 = re.match(r"^### (.+)", line)
        if m2:
            h2, in_web, ref_web = m2.group(1).strip(), False, False
        elif m3:
            in_web = m3.group(1).startswith("Web")
            web_label = f"{h2} / {m3.group(1).strip()}"
        if in_web:
            push("web", web_label, line)
        elif h2 == "Tham chiếu hình" and (ref_web or line.startswith("**Web.**")):
            ref_web = True
            push("web", "Tham chiếu hình / Web", line)
        elif h2 == "Tham chiếu hình" and line.startswith("| W-"):
            push("web", "Tham chiếu hình / hàng W-", line)
        elif h2 == "Tóm tắt nhanh" and re.match(r"^- \*\*[^*]*Web[^*]*:\*\*", line):
            push("web", "Tóm tắt nhanh / Web", line)
        else:
            push("mini", h2, line)
    return [(k, l, "".join(t)) for k, l, t in out]


def web_text(text):
    return "".join(t for k, _, t in split(text) if k == "web")


def mini_text(text):
    """Văn bản Mini App, mỗi khối Web thay bằng một dấu chỗ theo nhãn (để so byte)."""
    return "".join(t if k == "mini" else f"<<WEB {l}>>\n" for k, l, t in split(text))


def words(t):
    return len(t.split())


if __name__ == "__main__":
    src = open(sys.argv[1], encoding="utf-8").read()
    blocks = split(src)
    if len(sys.argv) > 2:  # dump khối Web ra file
        with open(sys.argv[2], "w", encoding="utf-8") as f:
            for k, l, t in blocks:
                if k == "web":
                    f.write(f"<!-- KHỐI WEB: {l} -->\n{t}\n")
    for k, l, t in blocks:
        if k == "web":
            print(f"{words(t):6d}  {l}")
    print(f"Web {words(web_text(src))} / toàn file {words(src)}")
