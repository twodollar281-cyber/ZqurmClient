#!/usr/bin/env bash
set -euo pipefail

APP_BUILD="runtime/amethyst/app_pojavlauncher/build.gradle"
if [[ ! -f "$APP_BUILD" ]]; then
  echo "Pinned Amethyst source is missing. Run git submodule update --init --recursive." >&2
  exit 1
fi

python3 - "$APP_BUILD" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
replacements = {
    'resValue "string", "app_name", "Amethyst (Debug)"':
        'resValue "string", "app_name", "ZqurmClient (Debug)"',
    'resValue "string", "app_short_name", "Amethyst (Debug)"':
        'resValue "string", "app_short_name", "ZqurmClient"',
    'resValue "string", "app_name", "Amethyst"':
        'resValue "string", "app_name", "ZqurmClient"',
    'resValue "string", "app_short_name", "Amethyst"':
        'resValue "string", "app_short_name", "ZqurmClient"',
}
for old, new in replacements.items():
    if old not in text:
        raise SystemExit(f"Expected upstream branding entry was not found: {old}")
    text = text.replace(old, new, 1)
path.write_text(text, encoding="utf-8")
print("Prepared pinned Amethyst runtime with ZqurmClient app branding.")
PY
