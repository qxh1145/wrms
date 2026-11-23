#!/usr/bin/env bash
# Nạp bộ nhớ WRMS vào Claude Code trên máy hiện tại.
# Dùng: bash handoff/install-memory.sh [đường-dẫn-repo]   (mặc định: thư mục cha của handoff/)
set -euo pipefail

HERE="$(cd "$(dirname "$0")" && pwd)"
REPO="$(cd "${1:-$HERE/..}" && pwd)"
CFG="${CLAUDE_CONFIG_DIR:-$HOME/.claude}"
# Claude Code đặt tên thư mục project bằng đường dẫn tuyệt đối, mọi ký tự không phải chữ/số thành '-'
SLUG="$(printf '%s' "$REPO" | sed 's/[^a-zA-Z0-9]/-/g')"
DEST="$CFG/projects/$SLUG/memory"

mkdir -p "$DEST"
for f in "$HERE"/memory/*.md; do
  name="$(basename "$f")"
  if [ -e "$DEST/$name" ] && ! cmp -s "$f" "$DEST/$name"; then
    cp "$DEST/$name" "$DEST/$name.bak.$(date +%s)"
    echo "backup: $DEST/$name.bak.*"
  fi
  cp "$f" "$DEST/$name"
  echo "ok: $name"
done
echo "Đã nạp vào: $DEST"
