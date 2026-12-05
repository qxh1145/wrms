#!/usr/bin/env bash
set -euo pipefail

BOUNDARY_FILE="${1:-config/boundary.geojson}"
SOURCE_NOTES_FILE="${2:-config/boundary-source.md}"
SEED_FILE="${3:-config/seed/settings-default.json}"
API_RESOURCE_BOUNDARY="apps/api/src/main/resources/config/boundary.geojson"
API_RESOURCE_SEED="apps/api/src/main/resources/config/seed/settings-default.json"

for required in "$BOUNDARY_FILE" "$SOURCE_NOTES_FILE" "$SEED_FILE" "$API_RESOURCE_BOUNDARY" "$API_RESOURCE_SEED"; do
  if [[ ! -f "$required" ]]; then
    echo "ERROR: Missing required config artifact '$required'." >&2
    exit 1
  fi
done

if ! cmp -s "$BOUNDARY_FILE" "$API_RESOURCE_BOUNDARY"; then
  echo "ERROR: '$API_RESOURCE_BOUNDARY' differs from '$BOUNDARY_FILE'." >&2
  exit 1
fi

if ! cmp -s "$SEED_FILE" "$API_RESOURCE_SEED"; then
  echo "ERROR: '$API_RESOURCE_SEED' differs from '$SEED_FILE'." >&2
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

"$PYTHON_BIN" - "$BOUNDARY_FILE" "$SEED_FILE" <<'PY'
import json
import sys
from pathlib import Path

boundary_path = Path(sys.argv[1])
seed_path = Path(sys.argv[2])

doc = json.loads(boundary_path.read_text(encoding="utf-8"))
if doc.get("type") != "FeatureCollection":
    raise SystemExit("ERROR: boundary.geojson type must be FeatureCollection")

features = doc.get("features")
if not isinstance(features, list) or len(features) != 3:
    raise SystemExit(f"ERROR: boundary.geojson must contain exactly 3 features, got {len(features) if isinstance(features, list) else type(features)}")

seen_codes = set()
expected_codes = {"HOA_CHAU", "HOA_PHUOC", "HOA_XUAN"}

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
        for r_idx, ring in enumerate(coords):
            check_ring(ring, f"{code}.ring[{r_idx}]")
    elif gtype == "MultiPolygon":
        for p_idx, poly in enumerate(coords):
            for r_idx, ring in enumerate(poly):
                check_ring(ring, f"{code}.poly[{p_idx}].ring[{r_idx}]")
    else:
        raise SystemExit(f"ERROR: {code} geometry type must be Polygon or MultiPolygon, got {gtype}")

if seen_codes != expected_codes:
    raise SystemExit(f"ERROR: missing areaCodes: {sorted(expected_codes - seen_codes)}")

seed = json.loads(seed_path.read_text(encoding="utf-8"))
if not isinstance(seed, list) or not seed:
    raise SystemExit("ERROR: seed file must be a non-empty JSON array")
keys = [item.get("key") for item in seed]
if len(keys) != len(set(keys)):
    raise SystemExit("ERROR: duplicate keys in seed file")

print(f"OK: Verified boundary GeoJSON ({len(features)} areas: {sorted(seen_codes)}) and seed defaults ({len(seed)} keys).")
PY
