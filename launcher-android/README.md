# ZqurmClient Android Launcher

This module is the original native Android launcher UI prototype. The actual Android game-runtime build now lives in `runtime/amethyst` and is built as a separate CI artifact until the two presentation layers are unified.

## Implemented
- Branded dark-blue launcher home and animated ZQURM mark.
- Local profiles: create, select and remove profiles, with profile initials/avatar colour.
- Each local profile stores its own selected Minecraft version.
- Searchable release selector populated from Mojang's official version manifest.
- Version installer downloads the selected version's official metadata JSON, client JAR, applicable non-native library artifacts, asset index and asset objects.
- Metadata, client JAR, libraries and asset objects are checked against Mojang-provided SHA-1 values where supplied; known file sizes are checked.
- Downloads use temporary files and only move into the installed version folder after verification.
- Files are stored in the app-private directory under `files/minecraft/versions/<version>/`.

## Version support status
The selector reads Mojang's public version manifest and includes entries whose type is `release`. The installer resolves the selected release's official metadata and client download URLs from that manifest. The installer now downloads the version JSON, client JAR, applicable generic library artifacts and the complete asset index/object set. Downloads are verified and can be safely retried; already verified files are reused.

**A downloaded client JAR is not a complete Minecraft installation.** The missing Android runtime foundation is now pinned in `runtime/amethyst` and has its own build pipeline. This prototype's installer and Play button are not yet connected to that runtime. The actual runtime APK is built from the pinned source, but its upstream launcher screens still need to be replaced by ZqurmClient's own UI before this prototype can become the single final launcher.

## Account roadmap
The first release uses local/offline identity only. A local profile is not Microsoft authentication and is not proof of Minecraft ownership. Ely.by can be added later as a separate provider. Local profiles must not impersonate authenticated users or access servers that require verified accounts.

## Build
Build the Android launcher UI with:

```bash
gradle :launcher-android:assembleDebug
```

When GitHub Actions succeeds, the debug APK is uploaded as the `zqurmclient-launcher-ui-prototype-debug` artifact. The Android game-runtime baseline is built separately as `zqurmclient-android-runtime-debug`. It is not yet the final unified UI.
