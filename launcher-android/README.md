# ZqurmClient Android Launcher

This module is the native Android launcher shell for ZqurmClient.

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

**A downloaded client JAR is not a complete Minecraft installation.** Android-specific native library selection/extraction, a compatible Java runtime, Android graphics/input backend and launch orchestration are not yet integrated. The install flow warns that the asset download may use substantial data and storage. The Play button therefore remains intentionally disabled from pretending the game is ready.

## Account roadmap
The first release uses local/offline identity only. A local profile is not Microsoft authentication and is not proof of Minecraft ownership. Ely.by can be added later as a separate provider. Local profiles must not impersonate authenticated users or access servers that require verified accounts.

## Build
Build the Android launcher UI with:

```bash
gradle :launcher-android:assembleDebug
```

When GitHub Actions succeeds, the debug APK is uploaded as the `zqurmclient-android-launcher-debug` artifact. The Fabric integration prototype is built separately.
