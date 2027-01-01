# Zqurm Client roadmap

## Phase 1 — Core foundation
- [x] Fabric 1.20.1 project scaffold
- [x] Java 17 build configuration
- [x] Client entrypoint
- [x] GitHub Actions build
- [ ] Verify first CI build and fix any build errors

## Phase 2 — Client experience
- [ ] Custom ClickGUI
- [ ] Keybind manager
- [ ] Persistent configuration
- [ ] Theme and HUD layout settings

## Phase 3 — PvP and Survival utilities
- [ ] Keystrokes and CPS display
- [ ] FPS and ping display
- [ ] Coordinates and biome display
- [ ] Durability and armour status
- [ ] Toggleable, server-rule-aware modules

## Phase 4 — Compatibility and performance
- [ ] Test on desktop Java
- [ ] Test on Android through a compatible Java launcher
- [ ] Profile memory and rendering performance
- [ ] Evaluate supported Minecraft versions

## Android packaging note
The Fabric mod JAR is the first deliverable. Producing a standalone APK that launches Minecraft Java requires a separately engineered Android runtime/launcher integration and must not be represented as complete by the mod JAR alone.
