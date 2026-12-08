#!/usr/bin/env bash
set -euo pipefail

BOUNDARY_FILE="${1:-config/boundary.geojson}"
SOURCE_NOTES_FILE="${2:-config/boundary-source.md}"
SEED_FILE="${3:-config/seed/settings-default.json}"
API_RESOURCE_BOUNDARY="apps/api/src/main/resources/config/boundary.geojson"
API_RESOURCE_SEED="apps/api/src/main/resources/config/seed/settings-default.json"
CATALOG_SEED_FILE="${4:-config/seed/catalog-default.json}"
API_RESOURCE_CATALOG_SEED="apps/api/src/main/resources/config/seed/catalog-default.json"

for required in "$BOUNDARY_FILE" "$SOURCE_NOTES_FILE" "$SEED_FILE" "$API_RESOURCE_BOUNDARY" "$API_RESOURCE_SEED" "$CATALOG_SEED_FILE" "$API_RESOURCE_CATALOG_SEED"; do
  if [[ ! -f "$required" ]]; then
    echo "ERROR: Missing required config artifact '$required'." >&2
    exit 1
  fi
done

if [[ "$BOUNDARY_FILE" == "config/boundary.geojson" ]] && ! cmp -s "$BOUNDARY_FILE" "$API_RESOURCE_BOUNDARY"; then
  echo "ERROR: '$API_RESOURCE_BOUNDARY' differs from '$BOUNDARY_FILE'." >&2
  exit 1
fi

if ! cmp -s "$SEED_FILE" "$API_RESOURCE_SEED"; then
  echo "ERROR: '$API_RESOURCE_SEED' differs from '$SEED_FILE'." >&2
  exit 1
fi

if ! cmp -s "$CATALOG_SEED_FILE" "$API_RESOURCE_CATALOG_SEED"; then
  echo "ERROR: '$API_RESOURCE_CATALOG_SEED' differs from '$CATALOG_SEED_FILE'." >&2
  exit 1
fi

if command -v python3 >/dev/null 2>&1; then
  PYTHON_BIN="python3"
elif command -v python >/dev/null 2>&1; then
  PYTHON_BIN="python"
else
  echo "ERROR: python3/python is required to validate GeoJSON boundary structure." >&2
  exit 1
fi

"$PYTHON_BIN" - "$BOUNDARY_FILE" "$SEED_FILE" "$CATALOG_SEED_FILE" <<'PY'
import json
import sys
from pathlib import Path

boundary_path = Path(sys.argv[1])
seed_path = Path(sys.argv[2])
catalog_seed_path = Path(sys.argv[3])

doc = json.loads(boundary_path.read_text(encoding="utf-8"))
if doc.get("type") != "FeatureCollection":
    raise SystemExit("ERROR: boundary.geojson type must be FeatureCollection")

features = doc.get("features")
if not isinstance(features, list) or len(features) != 3:
    raise SystemExit(f"ERROR: boundary.geojson must contain exactly 3 features, got {len(features) if isinstance(features, list) else type(features)}")

seen_codes = set()
expected_codes = {"HOA_CHAU", "HOA_PHUOC", "HOA_XUAN"}
area_polys = []

def check_ring(ring, label):
    if not isinstance(ring, list) or len(ring) < 4:
        raise SystemExit(f"ERROR: {label} ring must contain at least 4 coordinates")
    if ring[0] != ring[-1]:
        raise SystemExit(f"ERROR: {label} ring must be closed")
    for pt in ring:
        if not (isinstance(pt, list) and len(pt) >= 2):
            raise SystemExit(f"ERROR: {label} has malformed coordinate {pt}")
        lng, lat = pt[0], pt[1]
        if not (108.10 <= lng <= 108.30 and 15.90 <= lat <= 16.06):
            raise SystemExit(f"ERROR: {label} coordinate out of Hoa Xuan bounds: ({lat}, {lng})")

def ring_area(ring):
    return abs(sum(ring[i][0] * ring[i + 1][1] - ring[i + 1][0] * ring[i][1] for i in range(len(ring) - 1))) / 2.0

def orient(a, b, c):
    return (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0])

def segments_properly_cross(p1, p2, q1, q2):
    o1 = orient(p1, p2, q1)
    o2 = orient(p1, p2, q2)
    o3 = orient(q1, q2, p1)
    o4 = orient(q1, q2, p2)
    return (o1 > 0 and o2 < 0 or o1 < 0 and o2 > 0) and (o3 > 0 and o4 < 0 or o3 < 0 and o4 > 0)

def point_on_segment(p, a, b, eps=1e-12):
    if abs(orient(a, b, p)) > eps:
        return False
    return (min(a[0], b[0]) - eps <= p[0] <= max(a[0], b[0]) + eps
            and min(a[1], b[1]) - eps <= p[1] <= max(a[1], b[1]) + eps)

def point_strictly_in_ring(p, ring):
    for i in range(len(ring) - 1):
        if point_on_segment(p, ring[i], ring[i + 1]):
            return False
    inside = False
    x, y = p[0], p[1]
    for i in range(len(ring) - 1):
        x1, y1 = ring[i][0], ring[i][1]
        x2, y2 = ring[i + 1][0], ring[i + 1][1]
        if ((y1 > y) != (y2 > y)) and (x < (x2 - x1) * (y - y1) / (y2 - y1) + x1):
            inside = not inside
    return inside

def point_strictly_in_poly(p, rings):
    if not point_strictly_in_ring(p, rings[0]):
        return False
    for hole in rings[1:]:
        if point_strictly_in_ring(p, hole):
            return False
    return True

def polys_overlap(code_a, polys_a, code_b, polys_b):
    for pa in polys_a:
        for pb in polys_b:
            for ra in pa:
                for i in range(len(ra) - 1):
                    p1, p2 = ra[i], ra[i + 1]
                    for rb in pb:
                        for j in range(len(rb) - 1):
                            if segments_properly_cross(p1, p2, rb[j], rb[j + 1]):
                                raise SystemExit(f"ERROR: polygons '{code_a}' and '{code_b}' overlap (crossing edges).")
                    if point_strictly_in_poly(p1, pb) or point_strictly_in_poly([(p1[0] + p2[0]) / 2.0, (p1[1] + p2[1]) / 2.0], pb):
                        raise SystemExit(f"ERROR: polygons '{code_a}' and '{code_b}' overlap (interior point inside other polygon).")
            for rb in pb:
                for i in range(len(rb) - 1):
                    q1, q2 = rb[i], rb[i + 1]
                    if point_strictly_in_poly(q1, pa) or point_strictly_in_poly([(q1[0] + q2[0]) / 2.0, (q1[1] + q2[1]) / 2.0], pa):
                        raise SystemExit(f"ERROR: polygons '{code_a}' and '{code_b}' overlap (interior point inside other polygon).")

for idx, feat in enumerate(features):
    if feat.get("type") != "Feature":
        raise SystemExit(f"ERROR: feature[{idx}] type must be Feature")
    props = feat.get("properties") or {}
    code = props.get("areaCode")
    if code not in expected_codes or code in seen_codes:
        raise SystemExit(f"ERROR: invalid or duplicate areaCode '{code}'")
    seen_codes.add(code)
    geom = feat.get("geometry") or {}
    gtype = geom.get("type")
    coords = geom.get("coordinates")
    if gtype == "Polygon":
        if not isinstance(coords, list) or not coords:
            raise SystemExit(f"ERROR: {code} Polygon has empty coordinates")
        for r_idx, ring in enumerate(coords):
            check_ring(ring, f"{code}.ring[{r_idx}]")
        if ring_area(coords[0]) <= 0:
            raise SystemExit(f"ERROR: {code} Polygon has zero area")
        area_polys.append((code, [coords]))
    elif gtype == "MultiPolygon":
        if not isinstance(coords, list) or not coords:
            raise SystemExit(f"ERROR: {code} MultiPolygon has empty coordinates")
        for p_idx, poly in enumerate(coords):
            for r_idx, ring in enumerate(poly):
                check_ring(ring, f"{code}.poly[{p_idx}].ring[{r_idx}]")
            if ring_area(poly[0]) <= 0:
                raise SystemExit(f"ERROR: {code}.poly[{p_idx}] has zero area")
        area_polys.append((code, coords))
    else:
        raise SystemExit(f"ERROR: {code} geometry type must be Polygon or MultiPolygon, got {gtype}")

if seen_codes != expected_codes:
    raise SystemExit(f"ERROR: missing areaCodes: {sorted(expected_codes - seen_codes)}")

for i in range(len(area_polys)):
    for j in range(i + 1, len(area_polys)):
        polys_overlap(area_polys[i][0], area_polys[i][1], area_polys[j][0], area_polys[j][1])

seed = json.loads(seed_path.read_text(encoding="utf-8"))
if not isinstance(seed, list) or not seed:
    raise SystemExit("ERROR: seed file must be a non-empty JSON array")
keys = [item.get("key") for item in seed]
if len(keys) != len(set(keys)):
    raise SystemExit("ERROR: duplicate keys in seed file")

print(f"OK: Verified boundary GeoJSON ({len(features)} areas: {sorted(seen_codes)}) and seed defaults ({len(seed)} keys).")

catalog = json.loads(catalog_seed_path.read_text(encoding="utf-8"))
domains = catalog.get("domains") or []
categories = catalog.get("categories") or []
units = catalog.get("units") or []
if len(domains) != 5 or len(categories) != 16 or len(units) != 5:
    raise SystemExit(f"ERROR: catalog-default.json must have 5 domains, 16 categories, 5 units; got {len(domains)}, {len(categories)}, {len(units)}")
domain_codes = [d.get("code") for d in domains]
category_codes = [c.get("code") for c in categories]
unit_codes = [u.get("code") for u in units]
if any(not isinstance(c, str) or not c.strip() for c in domain_codes + category_codes + unit_codes):
    raise SystemExit("ERROR: catalog-default.json contains blank code")
if len(domain_codes) != len(set(domain_codes)) or len(category_codes) != len(set(category_codes)) or len(unit_codes) != len(set(unit_codes)):
    raise SystemExit("ERROR: catalog-default.json contains duplicate codes")
if any(c.get("domainCode") not in set(domain_codes) for c in categories):
    raise SystemExit("ERROR: catalog-default.json contains category with unknown domainCode")
unit_modes = {u["code"]: u["mode"] for u in units}
if unit_modes != {"KTHTDT": "IN_SYSTEM", "VHXH": "IN_SYSTEM", "TTCU": "IN_SYSTEM", "TYT": "IN_SYSTEM", "CA": "EXTERNAL"}:
    raise SystemExit(f"ERROR: unexpected units/modes in catalog-default.json: {unit_modes}")
print("OK: Verified catalog seed defaults (5 domains, 16 categories, 5 units).")
PY
