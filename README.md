# ZqurmClient

**ZqurmClient is intended to become an independent Minecraft Java client with its own launcher and client experience.** It is not intended to be merely a Fabric mod.

## Product vision

- A dedicated Android launcher with its own branded client experience.
- Local profiles first; Ely.by authentication is planned as a later provider.
- Searchable Minecraft Java release catalogue sourced from Mojang's official version manifest.
- Per-profile version preferences, custom launcher home and in-game client interface.
- PvP and Survival quality-of-life features, performance profiles and Android-oriented input/UI support.

## Current status

The repository contains an Android launcher UI prototype and an early Fabric 1.20.1 in-game integration prototype. The Android app supports local profile creation, selection and removal, profile-specific version choices, and a searchable list of official Minecraft release versions. The version installer now downloads the selected release's metadata JSON, client JAR, applicable generic library artifacts, asset index and asset objects. It verifies Mojang-provided SHA-1 values and file sizes, reuses already verified files and warns before potentially large data/storage use. It does not yet install every runtime dependency or launch Minecraft.

The Fabric code remains an integration prototype, not the independent client itself. The remaining installation stages include Android-specific native library selection/extraction, a compatible Java runtime, Android graphics/input integration and launch orchestration. Legitimate account authentication for servers that require it remains a separate future provider; local profiles are not authenticated identities.

## Architecture

1. **Launcher** — standalone app UI, local profiles, version catalogue and launch orchestration.
2. **Runtime integration** — compatible Java runtime and graphics/input backend.
3. **Client layer** — in-game UI, HUD and permitted client-side features.
4. **Shared core** — settings, profile model, theme and diagnostics.

## Platform and account requirements

Android is a first-class target. The launcher must not redistribute Mojang/Microsoft game assets or bypass account authentication. Local profiles are launcher identities only and do not prove Minecraft ownership. Ely.by support may be added later as a separate authentication provider. The project will not implement anti-cheat bypass or stealth features.

## Build

Build the Android launcher UI with:

```bash
gradle :launcher-android:assembleDebug
```

When GitHub Actions succeeds, the debug APK is uploaded as the `zqurmclient-android-launcher-debug` artifact. The Fabric integration prototype is built separately.

## Roadmap

See [docs/ROADMAP.md](docs/ROADMAP.md) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## License

MIT. See [LICENSE](LICENSE).
