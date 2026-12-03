#!/usr/bin/env bash
set -euo pipefail

LICENSE_FILE="${1:-LICENSE}"

if [[ ! -f "$LICENSE_FILE" ]]; then
  echo "ERROR: Missing required AGPL-3.0 license file at '$LICENSE_FILE' (AD-23 rule 2)." >&2
  exit 1
fi

byte_size="$(wc -c < "$LICENSE_FILE" | tr -d '[:space:]')"
if [[ "$byte_size" -lt 30000 ]]; then
  echo "ERROR: '$LICENSE_FILE' is too small (${byte_size} bytes); expected full official AGPL-3.0 text (>= 30000 bytes)." >&2
  exit 1
fi

required_markers=(
  "GNU AFFERO GENERAL PUBLIC LICENSE"
  "Version 3, 19 November 2007"
  "Copyright (C) 2007 Free Software Foundation, Inc."
  "13. Remote Network Interaction; Use with the GNU General Public License."
  "END OF TERMS AND CONDITIONS"
)

for marker in "${required_markers[@]}"; do
  if ! grep -Fq -- "$marker" "$LICENSE_FILE"; then
    echo "ERROR: '$LICENSE_FILE' is missing required AGPL-3.0 text marker: '$marker'." >&2
    exit 1
  fi
done

echo "OK: Verified full AGPL-3.0 license at '$LICENSE_FILE' (${byte_size} bytes)."
