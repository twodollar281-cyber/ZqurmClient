# Android Minecraft runtime integration

## Goal

The ZqurmClient Play action must start Minecraft Java Edition inside the ZqurmClient app. It must not silently hand off to another installed launcher.

## Runtime research

The Android Java Edition runtime is not provided by a client JAR. A working implementation needs an Android-capable JVM, architecture-specific native libraries, an OpenGL/window bridge, audio, input handling, game process lifecycle and Minecraft argument/classpath assembly.

The former PojavLauncher Android project states that it has been discontinued and identifies Amethyst-Android as its successor:
- https://github.com/PojavLauncherTeam/PojavLauncher
- https://github.com/AngelAuraMC/Amethyst-Android

Amethyst is based on PojavLauncher and includes Android JRE, LWJGL/GLFW, rendering and touch-input integration. Its source is licensed LGPL-3.0. Its current Android implementation is a full application with its own Application class, activities, services, resources and native components; it is not a small Maven runtime dependency and cannot safely be treated as a drop-in Java library.

## Integration approach

1. Bring the Amethyst runtime source and required submodules into a dedicated, version-pinned vendor/runtime area, preserving upstream license and notices.
2. Separate the engine/runtime layer from Amethyst's launcher presentation and account/profile UI.
3. Adapt ZqurmClient's installed version directory and profile model to the engine's version metadata, classpath, asset and game-directory expectations.
4. Add a ZqurmClient-owned launch coordinator that checks files, runtime architecture, selected renderer, authentication state and device storage before launch.
5. Start the embedded game activity/service from ZqurmClient's Play action and return logs/crash details to ZqurmClient.
6. Validate the complete build and actual gameplay on a physical Android device before marking Play as working.

## Current status

This is an integration plan, not a claim that the runtime is already embedded. The current ZqurmClient installer downloads version metadata, client JAR, generic library artifacts and asset objects. It does not yet contain the Amethyst runtime, native libraries or launch coordinator. The Play button must not claim to launch Minecraft until those components are present and tested.

## Licensing and authentication

Any incorporated Amethyst/PojavLauncher code must retain LGPL-3.0 notices and comply with source, modification and relinking obligations. Minecraft game assets must be obtained by the user from Mojang's official endpoints. Local launcher profiles must not impersonate authenticated Minecraft accounts or bypass online-mode authentication.
