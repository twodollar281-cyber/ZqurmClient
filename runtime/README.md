# ZqurmClient Android runtime

The Android game runtime is pinned as the `runtime/amethyst` Git submodule.

- Upstream: https://github.com/AngelAuraMC/Amethyst-Android
- Pinned revision: `b0c24f8b7646aeda6dba23bdbb1c71d778ef904f`
- Upstream branch at pin time: `v3_openjdk`
- License: GNU LGPL-3.0 (preserve upstream notices and source availability)

## Why this runtime

The previous lightweight installer could download a Minecraft client JAR, generic
libraries and assets, but it did not provide the Android Java runtime, native
libraries, LWJGL/GLFW bridge, renderer integration, touch/gamepad input or game
service lifecycle. A Play-button callback cannot replace those systems.

Amethyst supplies this complete Android-specific runtime stack. It is included as
source in the ZqurmClient repository; the build does not hand off to a separately
installed launcher app.

## Build

Initialize the pinned source and all nested source dependencies:

```sh
git submodule update --init --recursive
bash scripts/prepare-zqurm-amethyst.sh
bash runtime/amethyst/scripts/languagelist_updater.sh
./runtime/amethyst/gradlew -p runtime/amethyst :app_pojavlauncher:assembleDebug
```

The GitHub Actions workflow builds this runtime baseline independently from the
existing launcher prototype.

## Integration status

This first migration step pins and builds the real Android runtime inside the
ZqurmClient source tree and applies ZqurmClient app branding. The upstream
launcher screens and account/version model are still present at this stage.
The next integration step is to replace those screens with ZqurmClient's own
launcher UI and map its selected profile/version to Amethyst's launch model.
Do not describe the old lightweight installer or the current UI prototype as
a playable Minecraft runtime until an end-to-end device launch has been tested.

The Minecraft game files are not redistributed. Users must use legitimate game
files/accounts where required by the selected server or Minecraft edition.
