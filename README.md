# Zqurm Client

An independent Minecraft Java client project, designed with Android/PojavLauncher compatibility in mind.

## Project direction
- Minecraft Java Edition
- Universal play: PvP utilities and Survival quality-of-life features
- Modular client architecture
- Customisable HUD and interface
- Performance-conscious design
- First integration target: Fabric on Minecraft 1.20.1

## Android compatibility
Minecraft Java on Android requires a compatible Java runtime, graphics translation and input layer. This repository starts with the **Minecraft client mod layer**; a standalone Android launcher/runtime is a separate integration project. The first CI artifact is therefore a Fabric mod JAR, not an APK. It can be tested in a compatible Minecraft 1.20.1 Fabric instance, including through a compatible Android Java launcher such as PojavLauncher.

## Build
Requires JDK 17 and Gradle 8.7.
```bash
gradle build
```
The distributable mod JAR is written to `build/libs/`.

## Initial module plan
- `core`: client initialisation and shared services
- `hud`: configurable on-screen information
- `pvp`: permitted PvP quality-of-life features
- `survival`: survival utilities
- `config`: persistent client settings

Experimental gameplay-altering modules are opt-in and must respect the rules of the server being joined. No anti-cheat bypass or stealth features are part of this project.

## License
MIT. See [LICENSE](LICENSE).
