#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."

TAILWIND_BIN="${TAILWIND_BIN:-.tools/tailwindcss}"

if [ ! -x "$TAILWIND_BIN" ]; then
    echo "Tailwind CLI not found at $TAILWIND_BIN." >&2
    echo "Download the standalone CLI for your platform into .tools/tailwindcss." >&2
    exit 1
fi

"$TAILWIND_BIN" -c tailwind.config.js -i src/tailwind/input.css -o src/main/resources/static/css/app.css --minify
