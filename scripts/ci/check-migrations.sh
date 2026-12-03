#!/usr/bin/env bash
set -euo pipefail

MIGRATION_DIR="${1:-apps/api/src/main/resources/db/migration}"

if [[ ! -d "$MIGRATION_DIR" ]]; then
  echo "ERROR: Migration directory '$MIGRATION_DIR' does not exist." >&2
  exit 1
fi

PATTERN='^V([0-9]{4})([0-9]{2})([0-9]{2})([0-9]{2})([0-9]{2})__([a-z0-9]+(_[a-z0-9]+)*)\.sql$'

days_in_month() {
  local year=$((10#$1))
  local month=$((10#$2))
  case "$month" in
    1|3|5|7|8|10|12) echo 31 ;;
    4|6|9|11) echo 30 ;;
    2)
      if (( (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0) )); then
        echo 29
      else
        echo 28
      fi
      ;;
    *) echo 0 ;;
  esac
}

errors=0
count=0
seen_versions=""

shopt -s nullglob dotglob
for entry in "$MIGRATION_DIR"/*; do
  name="$(basename "$entry")"

  if [[ -d "$entry" ]]; then
    echo "ERROR: Unexpected subdirectory '$name' in '$MIGRATION_DIR'." >&2
    errors=$((errors + 1))
    continue
  fi

  if [[ ! -f "$entry" ]]; then
    echo "ERROR: Non-regular file '$name' in '$MIGRATION_DIR'." >&2
    errors=$((errors + 1))
    continue
  fi

  if [[ ! "$name" =~ $PATTERN ]]; then
    echo "ERROR: Invalid migration filename '$name'. Expected V<yyyyMMddHHmm>__<snake_case>.sql" >&2
    errors=$((errors + 1))
    continue
  fi

  year_str="${BASH_REMATCH[1]}"
  month_str="${BASH_REMATCH[2]}"
  day_str="${BASH_REMATCH[3]}"
  hour_str="${BASH_REMATCH[4]}"
  minute_str="${BASH_REMATCH[5]}"

  year=$((10#$year_str))
  month=$((10#$month_str))
  day=$((10#$day_str))
  hour=$((10#$hour_str))
  minute=$((10#$minute_str))

  if (( year < 2020 || year > 2099 )); then
    echo "ERROR: Invalid year '$year_str' in migration '$name' (expected 2020..2099)." >&2
    errors=$((errors + 1))
    continue
  fi

  if (( month < 1 || month > 12 )); then
    echo "ERROR: Invalid month '$month_str' in migration '$name' (expected 01..12)." >&2
    errors=$((errors + 1))
    continue
  fi

  max_day="$(days_in_month "$year_str" "$month_str")"
  if (( day < 1 || day > max_day )); then
    echo "ERROR: Invalid day '$day_str' for ${year_str}-${month_str} in migration '$name'." >&2
    errors=$((errors + 1))
    continue
  fi

  if (( hour < 0 || hour > 23 )); then
    echo "ERROR: Invalid hour '$hour_str' in migration '$name' (expected 00..23)." >&2
    errors=$((errors + 1))
    continue
  fi

  if (( minute < 0 || minute > 59 )); then
    echo "ERROR: Invalid minute '$minute_str' in migration '$name' (expected 00..59)." >&2
    errors=$((errors + 1))
    continue
  fi

  version="${year_str}${month_str}${day_str}${hour_str}${minute_str}"
  if [[ "$seen_versions" == *"|${version}|"* ]]; then
    echo "ERROR: Duplicate migration timestamp 'V${version}' in '$name'." >&2
    errors=$((errors + 1))
    continue
  fi
  seen_versions="${seen_versions}|${version}|"
  count=$((count + 1))
done
shopt -u nullglob dotglob

if (( errors > 0 )); then
  echo "FAILED: Found $errors invalid migration entry/entries in '$MIGRATION_DIR'." >&2
  exit 1
fi

if (( count == 0 )); then
  echo "ERROR: No migration files found in '$MIGRATION_DIR'." >&2
  exit 1
fi

echo "OK: Verified $count migration file(s) in '$MIGRATION_DIR'."
