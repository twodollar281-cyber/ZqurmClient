# ZqurmClient

**ZqurmClient is intended to become an independent Minecraft Java client with its own launcher and client experience.** It is not intended to be merely a Fabric mod.

## Product vision

- A dedicated launcher that starts a locally installed/downloaded Minecraft Java version.
- A custom client home, profile management, settings and server list.
- A polished in-game client interface and configurable HUD.
- PvP and Survival quality-of-life features.
- Performance profiles and Android-oriented input/UI support.
- Modular architecture so game integration can evolve without coupling the launcher UI to Minecraft internals.

## Important current status

This repository currently contains an **early Fabric 1.20.1 integration prototype** (Java 17). It is useful for experimenting with in-game HUD and client-side features, but it is **not yet the independent launcher/client promised by the product vision**. The current CI artifact is a Fabric JAR, not an Android APK or a standalone launcher.

The next engineering stage is to separate the product into:
1. **Launcher** — standalone application UI, profiles, version selection and launch orchestration.
2. **Runtime integration** — starts a Minecraft installation using a compatible Java runtime and graphics/input backend.
3. **Client layer** — in-game UI, HUD and permitted client-side features.
4. **Shared core** — settings, profile model, theme, diagnostics and update metadata.

## Platform and account requirements

Android support is a first-class goal, but running Minecraft Java on Android requires a compatible runtime, graphics translation and input integration. A launcher must not redistribute Mojang/Microsoft game assets or bypass account authentication. Users must supply a legitimate game entitlement and authenticate through the supported account flow. The project will not implement anti-cheat bypass or stealth features.

## Android launcher prototype\n\nThe `launcher-android/` module now contains the first native Android launcher shell: an original ZQURM geometric mark, animated brand highlight, local profile selection/creation, a version selector and a Play button that clearly reports that runtime integration is not ready yet. The in-game ClickGUI also displays the ZQURM monogram with a subtle animated accent. Build it with `gradle :launcher-android:assembleDebug`. The resulting debug APK is expected under `launcher-android/build/outputs/apk/debug/` when CI succeeds.\n\n## Current prototype build

The current prototype targets Minecraft 1.20.1, Fabric Loader and Java 17. Its Gradle build produces a mod JAR. This is a temporary client-layer development target, not the final product packaging.

## Roadmap

See [docs/ROADMAP.md](docs/ROADMAP.md) and [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

## License

MIT. See [LICENSE](LICENSE).
