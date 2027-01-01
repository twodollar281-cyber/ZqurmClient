# ZqurmClient roadmap

## Phase 0 — Product architecture
- [x] Define ZqurmClient as an independent launcher-led client.
- [x] Separate launcher, runtime adapter, in-game layer and shared core in architecture docs.
- [x] Mark existing Fabric build as a temporary integration prototype.

## Phase 1 — Launcher foundation
- [x] Branded Android launcher shell.
- [x] Local profiles and persistent per-profile version selection.
- [x] Searchable official release catalogue.
- [x] Download and SHA-1/size verification for release metadata, client JAR, generic library artifacts, asset index and asset objects.
- [ ] Add launch diagnostics and logs.
- [ ] Implement supported Microsoft/Minecraft sign-in.

## Phase 2 — Runtime integration
- [ ] Select and integrate a legally distributable Android-compatible Java runtime.
- [ ] Implement Android-compatible native library resolution and extraction.
- [ ] Integrate a supported Android graphics/window/input backend.
- [ ] Build a launch adapter that assembles the classpath, game arguments, asset paths and profile data.
- [ ] Add process lifecycle, logs and crash reporting.
- [ ] Validate on physical Android devices before enabling PLAY.

## Phase 3 — In-game client
- [ ] Extract reusable shared settings/profile model.
- [ ] Connect launcher settings to the in-game client layer.
- [ ] Unified theme and in-game client menu.
- [ ] Configurable HUD and keybind system.
- [ ] PvP and Survival quality-of-life features.

## Phase 4 — Quality and release
- [ ] Automated tests and CI for each module.
- [ ] End-to-end launch tests on supported devices.
- [ ] Performance profiling and memory tuning.
- [ ] Signed release packages and update channel.

## Current reality

The Android launcher and version-file installer are implemented as a foundation. The installer does not yet provide a complete playable Android runtime: native libraries, a compatible Java runtime, graphics/input integration, supported account authentication and launch orchestration remain incomplete. The Fabric 1.20.1 module is still an in-game integration prototype. PLAY must remain disabled as a game-launch action until the runtime path is implemented and tested.
