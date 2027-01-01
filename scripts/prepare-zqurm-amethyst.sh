#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="runtime/amethyst/app_pojavlauncher"
APP_BUILD="$APP/build.gradle"
MANIFEST="$APP/src/main/AndroidManifest.xml"
STORAGE_ACTIVITY="$APP/src/main/java/net/kdt/pojavlaunch/TestStorageActivity.java"
MINECRAFT_DOWNLOADER="$APP/src/main/java/net/kdt/pojavlaunch/tasks/MinecraftDownloader.java"
HOME_ACTIVITY="$APP/src/main/java/dev/zqurm/client/launcher/ZqurmHomeActivity.java"

if [[ ! -f "$APP_BUILD" || ! -f "$MANIFEST" || ! -f "$STORAGE_ACTIVITY" || ! -f "$MINECRAFT_DOWNLOADER" ]]; then
  echo "Pinned Amethyst source is missing. Run git submodule update --init --recursive." >&2
  exit 1
fi

python3 - "$APP_BUILD" <<'PY'
from pathlib import Path
import sys
path = Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
replacements = {
    'applicationId "org.angelauramc.amethyst"': 'applicationId "dev.zqurm.client.launcher"',
    'resValue "string", "app_name", "Amethyst (Debug)"': 'resValue "string", "app_name", "ZqurmClient (Debug)"',
    'resValue "string", "app_short_name", "Amethyst (Debug)"': 'resValue "string", "app_short_name", "ZqurmClient"',
    'resValue "string", "app_name", "Amethyst"': 'resValue "string", "app_name", "ZqurmClient"',
    'resValue "string", "app_short_name", "Amethyst"': 'resValue "string", "app_short_name", "ZqurmClient"',
    "'org.angelauramc.amethyst.debug'": "'dev.zqurm.client.launcher.debug'",
    "'org.angelauramc.amethyst.scoped.gamefolder.debug'": "'dev.zqurm.client.launcher.scoped.gamefolder.debug'",
    "'org.angelauramc.amethyst.scoped.controlfolder.debug'": "'dev.zqurm.client.launcher.scoped.controlfolder.debug'",
    "'org.angelauramc.amethyst.scoped.gamefolder'": "'dev.zqurm.client.launcher.scoped.gamefolder'",
    "'org.angelauramc.amethyst'": "'dev.zqurm.client.launcher'",
}
for old, new in replacements.items():
    if old not in text:
        raise SystemExit(f"Expected upstream integration entry was not found: {old}")
    text = text.replace(old, new, 1)
text = text.replace('compileSdk = 37', '''compileSdk {\n        version = release(36) {\n            minorApiLevel = 1\n        }\n    }''', 1)
path.write_text(text, encoding="utf-8")
PY

mkdir -p "$(dirname "$HOME_ACTIVITY")"
cp "$ROOT/runtime/zqurm/ZqurmHomeActivity.java" "$HOME_ACTIVITY"

python3 - "$MANIFEST" "$STORAGE_ACTIVITY" "$MINECRAFT_DOWNLOADER" <<'PY'
from pathlib import Path
import re, sys
manifest_path, storage_path, downloader_path = map(Path, sys.argv[1:])
manifest = manifest_path.read_text(encoding="utf-8")
storage = storage_path.read_text(encoding="utf-8")

# Keep Amethyst's storage-permission and asset-unpacking bootstrap, but route it
# into the ZqurmClient home activity after initialization.
storage_new, count = re.subn(
    r'new Intent\(this, LauncherActivity\.class\)',
    'new Intent(this, dev.zqurm.client.launcher.ZqurmHomeActivity.class)',
    storage, count=1)
if count != 1:
    raise SystemExit("Could not locate the upstream storage bootstrap hand-off")
storage_path.write_text(storage_new, encoding="utf-8")

# Official Mojang release metadata, client JARs and assets are public downloads.
# Local identities remain offline-only, but do not block these downloads.
downloader = downloader_path.read_text(encoding="utf-8")
old_gate = "if(isLocalProfile || !isOnline) {"
if old_gate not in downloader:
    raise SystemExit("Could not find local-profile download gate in MinecraftDownloader")
downloader = downloader.replace(old_gate, "if(!isOnline) {", 1)
downloader_path.write_text(downloader, encoding="utf-8")

activity = '''
        <activity
            android:name="dev.zqurm.client.launcher.ZqurmHomeActivity"
            android:exported="false"
            android:label="@string/app_short_name"
            android:launchMode="singleTop"
            android:windowSoftInputMode="adjustResize" />
'''
if 'android:name="dev.zqurm.client.launcher.ZqurmHomeActivity"' not in manifest:
    marker = '        <activity\n            android:name=".LauncherActivity"'
    if marker not in manifest:
        raise SystemExit("Could not locate LauncherActivity manifest declaration")
    manifest = manifest.replace(marker, activity + marker, 1)
manifest_path.write_text(manifest, encoding="utf-8")
print("Integrated ZqurmClient home UI with Amethyst's in-process game runtime.")
PY
