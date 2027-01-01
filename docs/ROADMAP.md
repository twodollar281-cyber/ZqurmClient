# ZqurmClient roadmap

## Phase 0 — Product architecture
- [x] Define ZqurmClient as an independent launcher-led client.
- [x] Separate launcher, runtime adapter, in-game layer and shared core in architecture docs.
- [x] Mark existing Fabric build as a temporary integration prototype.
- [ ] Create launcher and shared-core modules.

## Phase 1 — Launcher foundation
- [ ] Build branded launcher shell and navigation.
- [ ] Add local profiles and persistent settings.
- [ ] Add version/installation selector.
- [ ] Add launch diagnostics and logs.
- [ ] Implement secure, supported Microsoft/Minecraft sign-in.

## Phase 2 — Runtime integration
- [ ] Desktop Java runtime detection and launch adapter.
- [ ] Game installation/version management within licensing constraints.
- [ ] Process lifecycle, logs and crash reporting.
- [ ] Android runtime, graphics translation and input adapter.

## Phase 3 — In-game client
- [ ] Unified theme and in-game client menu.
- [ ] Configurable HUD and keybind system.
- [ ] PvP quality-of-life features.
- [ ] Survival quality-of-life features.
- [ ] Profile sync between launcher and game layer.

## Phase 4 — Quality and release
- [ ] Automated tests and CI for each module.
- [ ] End-to-end launch tests on supported platforms.
- [ ] Performance profiling and memory tuning.
- [ ] Signed release packages and update channel.

## Current reality

The current codebase is still a Fabric 1.20.1 prototype. The independent launcher and runtime have not yet been implemented. Each phase must be built and tested before claiming it is complete.
