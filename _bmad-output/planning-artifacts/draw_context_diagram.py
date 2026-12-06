# System context diagram (level 0 DFD) for Report 3 §1 Product Overview.
# Style follows the Visual Paradigm "What is System Context Diagram?" examples: the whole system is one
# circle (single process) in the centre, external entities are rectangles around it, and each
# direction of data flow is a separate curved arrow labelled with the data it carries.
# Run: python draw_context_diagram.py  -> report3-sec1-context-diagram.png
import math
from PIL import Image, ImageDraw, ImageFont

W, H = 2800, 2000
C, R = (1400, 1000), 250           # system circle
BW, BH = 320, 110                 # entity box size
SYS_FILL, SYS_LINE = (255, 214, 120), (196, 140, 40)
ROLE_FILL, ROLE_LINE = (244, 194, 194), (176, 80, 80)
EXT_FILL, EXT_LINE = (204, 232, 214), (70, 130, 90)
LINE, TEXT = (70, 70, 70), (30, 30, 30)


def font(size, bold=False):
    names = ["arialbd.ttf", "C:/Windows/Fonts/arialbd.ttf"] if bold else ["arial.ttf", "C:/Windows/Fonts/arial.ttf"]
    for p in names + ["/System/Library/Fonts/Supplemental/Arial.ttf", "DejaVuSans.ttf"]:
        try:
            return ImageFont.truetype(p, size)
        except OSError:
            continue
    return ImageFont.load_default()


F_SYS, F_BOX, F_LBL, F_LEG = font(40, True), font(26, True), font(20), font(20)

# name -> (centre, kind)
RX, RY = 1000, 760


def ring(deg):
    r = math.radians(deg)
    return (round(C[0] + RX * math.cos(r)), round(C[1] + RY * math.sin(r)))


# name -> (centre, kind); eight entities evenly around the system, 45 degrees apart
ENTITIES = {
    "Citizen": (ring(-112.5), "role"),
    "Zalo Platform": (ring(-67.5), "ext"),
    "Google Maps\nPlatform": (ring(-22.5), "ext"),
    "Firebase Cloud\nMessaging": (ring(22.5), "ext"),
    "Unit Officer": (ring(67.5), "role"),
    "Ward Leader": (ring(112.5), "role"),
    "Ward Officer": (ring(157.5), "role"),
    "Admin": (ring(-157.5), "role"),
    "Coordinating Unit": ((260, 1830), "role"),
}

# (from, to, label); "CFRMS" is the system circle
FLOWS = [
    ("Citizen", "CFRMS", "report: photos,\nlocation, description;\ninfo reply; rating"),
    ("CFRMS", "Citizen", "report status,\nnotifications,\nafter-photos"),
    ("Admin", "CFRMS", "queue decision,\naccounts, catalog,\nrouting rules"),
    ("CFRMS", "Admin", "review queue,\nred alert,\nward-wide statistics"),
    ("Ward Officer", "CFRMS", "task assignment,\nacceptance decision,\noff-system result"),
    ("CFRMS", "Ward Officer", "assigned report group,\nevidence,\noverdue alert"),
    ("Ward Leader", "CFRMS", "view request"),
    ("CFRMS", "Ward Leader", "report groups,\ntask progress"),
    ("Unit Officer", "CFRMS", "task response,\nevidence photos,\nhazard report"),
    ("CFRMS", "Unit Officer", "task,\nreturn reason"),
    ("CFRMS", "Zalo Platform", "access token"),
    ("Zalo Platform", "CFRMS", "Zalo user ID,\nphone number,\nlocation"),
    ("CFRMS", "Google Maps\nPlatform", "coordinates"),
    ("Google Maps\nPlatform", "CFRMS", "street address,\nmap tiles"),
    ("CFRMS", "Firebase Cloud\nMessaging", "push notification"),
    ("Firebase Cloud\nMessaging", "CFRMS", "delivery result"),
    ("Ward Officer", "Coordinating Unit", "coordination\nrequest"),
    ("Coordinating Unit", "Ward Officer", "handling\nresult"),
]

img = Image.new("RGB", (W, H), "white")
d = ImageDraw.Draw(img)


def box_of(name):
    (x, y), _ = ENTITIES[name]
    return (x - BW / 2, y - BH / 2, x + BW / 2, y + BH / 2)


def edge_point(name, toward):
    """Point where the ray from the shape's centre toward `toward` leaves the shape."""
    if name == "CFRMS":
        a = math.atan2(toward[1] - C[1], toward[0] - C[0])
        return (C[0] + R * math.cos(a), C[1] + R * math.sin(a))
    (x, y), _ = ENTITIES[name]
    dx, dy = toward[0] - x, toward[1] - y
    t = min((BW / 2) / abs(dx) if dx else 1e9, (BH / 2) / abs(dy) if dy else 1e9)
    return (x + dx * t, y + dy * t)


def inside(name, p):
    if name == "CFRMS":
        return math.hypot(p[0] - C[0], p[1] - C[1]) <= R
    x0, y0, x1, y1 = box_of(name)
    return x0 <= p[0] <= x1 and y0 <= p[1] <= y1


def centre(name):
    return C if name == "CFRMS" else ENTITIES[name][0]


def bezier(p0, p1, p2, n=60):
    return [((1 - t) ** 2 * p0[0] + 2 * (1 - t) * t * p1[0] + t * t * p2[0],
             (1 - t) ** 2 * p0[1] + 2 * (1 - t) * t * p1[1] + t * t * p2[1]) for t in (i / n for i in range(n + 1))]


def draw_flow(src, dst, text):
    a, b = centre(src), centre(dst)
    ux, uy = b[0] - a[0], b[1] - a[1]
    L = math.hypot(ux, uy)
    nx, ny = -uy / L, ux / L                      # left-hand normal of src->dst
    # each direction bends to its own side, so the two arrows of a pair do not overlap
    off = 30
    sa, sb = (a[0] + nx * off, a[1] + ny * off), (b[0] + nx * off, b[1] + ny * off)

    def lerp(t):
        return (sa[0] + (sb[0] - sa[0]) * t, sa[1] + (sb[1] - sa[1]) * t)

    t0 = next(i / 1000 for i in range(1001) if not inside(src, lerp(i / 1000)))
    t1 = next(i / 1000 for i in range(1000, -1, -1) if not inside(dst, lerp(i / 1000)))
    p0, p2 = lerp(t0), lerp(t1 - 0.004)
    mid = ((p0[0] + p2[0]) / 2, (p0[1] + p2[1]) / 2)
    bulge = min(90, math.hypot(p2[0] - p0[0], p2[1] - p0[1]) * 0.12)
    ctrl = (mid[0] + nx * bulge, mid[1] + ny * bulge)
    pts = bezier(p0, ctrl, p2)
    d.line(pts, fill=LINE, width=3, joint="curve")
    # arrow head at p2
    (x1, y1), (x0, y0) = pts[-1], pts[-6]
    ang = math.atan2(y1 - y0, x1 - x0)
    head = [(x1, y1),
            (x1 - 20 * math.cos(ang - 0.38), y1 - 20 * math.sin(ang - 0.38)),
            (x1 - 20 * math.cos(ang + 0.38), y1 - 20 * math.sin(ang + 0.38))]
    d.polygon(head, fill=LINE)
    # label beside the curve's midpoint, on the bulge side
    # labels sit nearer the entity end, where neighbouring arrows are further apart
    cm = pts[int(len(pts) * (0.62 if src == "CFRMS" else 0.38))]
    bb = d.multiline_textbbox((0, 0), text, font=F_LBL, spacing=4, align="center")
    tw, th = bb[2] - bb[0], bb[3] - bb[1]
    ext = abs(nx) * tw / 2 + abs(ny) * th / 2 + 14
    lx, ly = cm[0] + nx * ext, cm[1] + ny * ext
    d.rectangle((lx - tw / 2 - 4, ly - th / 2 - 4, lx + tw / 2 + 4, ly + th / 2 + 4), fill="white")
    d.multiline_text((lx - tw / 2, ly - th / 2 - bb[1]), text, font=F_LBL, fill=TEXT, spacing=4, align="center")


for f in FLOWS:
    draw_flow(*f)

# shapes on top of the arrows
d.ellipse((C[0] - R, C[1] - R, C[0] + R, C[1] + R), fill=SYS_FILL, outline=SYS_LINE, width=4)
for txt, f, dy in [("CFRMS", F_SYS, -50), ("Citizen Field Report", F_LEG, 10), ("Management System", F_LEG, 40)]:
    d.text((C[0] - d.textlength(txt, font=f) / 2, C[1] + dy), txt, font=f, fill=TEXT)
for name, (_, kind) in ENTITIES.items():
    fill, line = (ROLE_FILL, ROLE_LINE) if kind == "role" else (EXT_FILL, EXT_LINE)
    bx = box_of(name)
    d.rectangle(bx, fill=fill, outline=line, width=3)
    bb = d.multiline_textbbox((0, 0), name, font=F_BOX, spacing=6, align="center")
    tw, th = bb[2] - bb[0], bb[3] - bb[1]
    d.multiline_text(((bx[0] + bx[2] - tw) / 2, (bx[1] + bx[3] - th) / 2 - bb[1]), name, font=F_BOX,
                     fill=TEXT, spacing=6, align="center")

img.save("report3-sec1-context-diagram.png")
print("saved report3-sec1-context-diagram.png", img.size)
