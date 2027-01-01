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

# Publish real downloader counters to the ZqurmClient launcher screen.
listener_block = """
    public interface ProgressListener {
        void onProgress(String stage, long downloadedBytes, long totalBytes,
                        double speedMbPerSecond, long filesDone, long filesTotal, int percent);
        void onFinished();
    }
    private static volatile ProgressListener sZqurmProgressListener;
    private volatile String mZqurmStage = "Preparing Minecraft downloads";

    public static void setProgressListener(ProgressListener listener) {
        sZqurmProgressListener = listener;
    }

    private void notifyZqurmProgress(double speed, int percent) {
        ProgressListener listener = sZqurmProgressListener;
        if (listener == null) return;
        long done = mProcessedFileCounter == null ? 0 : mProcessedFileCounter.get();
        long totalFiles = mTotalFileCount;
        long downloaded = mInternetUsageCounter == null ? 0 : mInternetUsageCounter.get();
        listener.onProgress(mZqurmStage, downloaded, mTotalSize, speed,
                done, totalFiles, Math.max(0, Math.min(100, percent)));
    }
"""
marker = "    private static final double ONE_MEGABYTE = (1024d * 1024d);"
if marker not in downloader:
    raise SystemExit("MinecraftDownloader progress insertion point missing")
downloader = downloader.replace(marker, marker + listener_block, 1)

old_size = """        ProgressLayout.setProgress(ProgressLayout.DOWNLOAD_MINECRAFT, progress,
                R.string.newdl_downloading_game_files_size, dlSizeMegabytes, dlTotalMegabytes, speed);
"""
new_size = old_size + """        mZqurmStage = "Downloading Minecraft libraries, assets and game files";
        notifyZqurmProgress(speed, progress);
"""
if old_size not in downloader:
    raise SystemExit("Size progress reporting method changed upstream")
downloader = downloader.replace(old_size, new_size, 1)

old_files = """        ProgressLayout.setProgress(ProgressLayout.DOWNLOAD_MINECRAFT, progress,
                R.string.newdl_downloading_game_files, dlFileCounter,
                mTotalFileCount, speed);
"""
new_files = old_files + """        mZqurmStage = "Downloading Minecraft files";
        notifyZqurmProgress(speed, progress);
"""
if old_files not in downloader:
    raise SystemExit("File progress reporting method changed upstream")
downloader = downloader.replace(old_files, new_files, 1)

downloader = downloader.replace(
    "ProgressLayout.setProgress(ProgressLayout.DOWNLOAD_MINECRAFT, 0, R.string.newdl_extracting_native_libraries, 0, totalCount);",
    "ProgressLayout.setProgress(ProgressLayout.DOWNLOAD_MINECRAFT, 0, R.string.newdl_extracting_native_libraries, 0, totalCount);",
    1)

downloader = downloader.replace(
    "ProgressLayout.clearProgress(ProgressLayout.DOWNLOAD_MINECRAFT);",
    "ProgressLayout.clearProgress(ProgressLayout.DOWNLOAD_MINECRAFT);\n            ProgressListener zqurmListener = sZqurmProgressListener;\n            if (zqurmListener != null) zqurmListener.onFinished();",
    1)

downloader_path.write_text(downloader, encoding="utf-8")

activity = '''
        <activity
            android:name="dev.zqurm.client.launcher.ZqurmHomeActivity"
            android:exported="false"
            android:label="@string/app_short_name"
            android:launchMode="singleTop"
            android:screenOrientation="landscape"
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


# Make the in-game settings pull-tab always available, and ensure a virtual
# mouse toggle exists in the touch controls. Amethyst supplies the cursor,
# touchpad gestures, pointer capture and hardware mouse input path.
python3 - "$APP/src/main/java/net/kdt/pojavlaunch/MainActivity.java" \
          "$APP/src/main/java/net/kdt/pojavlaunch/customcontrols/handleview/DrawerPullButton.java" <<'PY'
from pathlib import Path
import sys
main_path, pull_path = map(Path, sys.argv[1:])
main = main_path.read_text(encoding="utf-8")
old_visibility = "mDrawerPullButton.setVisibility(mControlLayout.hasMenuButton() ? View.GONE : View.VISIBLE);"
if old_visibility not in main:
    raise SystemExit("Could not locate in-game settings button visibility rule")
main = main.replace(old_visibility, "mDrawerPullButton.setVisibility(View.VISIBLE);", 1)
anchor = """        mDrawerPullButton.setVisibility(View.VISIBLE);
        mControlLayout.toggleControlVisible();
"""
inject = """        // Ensure a virtual-mouse toggle is present in the selected touch layout.
        boolean hasVirtualMouse = false;
        if (mControlLayout.getLayout() != null &&
                mControlLayout.getLayout().mControlDataList != null) {
            for (ControlData control : mControlLayout.getLayout().mControlDataList) {
                if (control.keycodes != null) {
                    for (int keycode : control.keycodes) {
                        if (keycode == ControlData.SPECIALBTN_VIRTUALMOUSE) hasVirtualMouse = true;
                    }
                }
            }
        }
        if (!hasVirtualMouse) {
            mControlLayout.addControlButton(new ControlData(ControlData.getSpecialButtons()[4]));
        }
        mDrawerPullButton.setVisibility(View.VISIBLE);
        mControlLayout.toggleControlVisible();
"""
if anchor not in main:
    raise SystemExit("Could not locate control layout initialization anchor")
main = main.replace(anchor, inject, 1)
main_path.write_text(main, encoding="utf-8")

pull = pull_path.read_text(encoding="utf-8")
if "setAlpha(0.33f);" not in pull:
    raise SystemExit("Could not locate settings tab opacity")
pull = pull.replace("setAlpha(0.33f);", "setAlpha(0.72f);", 1)
pull = pull.replace("private void init(){", 'private void init(){\n        setContentDescription("Game settings and touch controls");', 1)
pull_path.write_text(pull, encoding="utf-8")
PY
