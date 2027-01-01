# Android Minecraft runtime integration

## Goal

The ZqurmClient Play action must start Minecraft Java Edition inside the ZqurmClient app. It must not hand off to a separately installed launcher.

## Root cause

A Minecraft client JAR plus its generic libraries and assets is not an Android game runtime. A playable Android build also needs a compatible JVM, architecture-specific native libraries, LWJGL/GLFW, graphics and audio bridges, input handling, and a managed game process/activity lifecycle.

The Amethyst Android project documents this complete mobile runtime stack, including OpenJDK ports, OpenGL, OpenAL, Minecraft-version support and touch/gamepad input. Its build requires recursive source checkout and a dedicated Android build toolchain. See the upstream build instructions and feature status:
- https://github.com/AngelAuraMC/Amethyst-Android/tree/v3_openjdk

## Architecture change implemented

The Android runtime is now pinned as the `runtime/amethyst` Git submodule at:

`b0c24f8b7646aeda6dba23bdbb1c71d778ef904f`

The source and nested source dependencies are checked out recursively by GitHub Actions. The runtime build uses its own Gradle 9.6.1 / JDK 21 toolchain and Android SDK 37 / NDK 27.3. The build preparation script changes the app package ID and app label to ZqurmClient while preserving the upstream Java namespace and license notices.

This is a same-APK source integration path: it does not require the user to install Amethyst separately. The old `launcher-android` module remains a UI prototype while the runtime baseline is built from the pinned Android runtime source.

## Remaining integration work

1. Replace Amethyst's launcher presentation with ZqurmClient's own profile/version interface.
2. Bridge ZqurmClient's selected local profile and installed version into Amethyst's account/profile model without misrepresenting local identity as authenticated.
3. Route the ZqurmClient Play action through the runtime launch pipeline, including download/verification, Java runtime selection, native setup, renderer selection and game service startup.
4. Surface game logs and crash reports inside ZqurmClient.
5. Validate an end-to-end launch and actual gameplay on a physical Android device, including POCO M6 Pro-class hardware.

The runtime source is now in the repository and has a dedicated CI build path, but this does **not** yet mean the custom ZqurmClient UI's Play button launches the game. The Amethyst launcher screens and account/version model remain upstream at this stage. Do not mark gameplay as working until the integrated UI-to-game launch is implemented and device-tested.

## Licensing, game files and authentication

Amethyst is licensed under GNU LGPL-3.0. Preserve copyright notices, source availability and applicable relinking/modification obligations. Minecraft game files are not redistributed; users obtain required game files from Mojang's official endpoints. Local launcher profiles are not Microsoft authentication and must not bypass online-mode or server authentication.
