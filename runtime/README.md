# ZqurmClient Android runtime

The Android game runtime is pinned as the `runtime/amethyst` Git submodule.

- Upstream: https://github.com/AngelAuraMC/Amethyst-Android
- Pinned revision: `b0c24f8b7646aeda6dba23bdbb1c71d778ef904f`
- Upstream branch at pin time: `v3_openjdk`
- License: GNU LGPL-3.0 (preserve upstream notices and source availability)

## Unified launcher integration

The preparation script now applies ZqurmClient's own Android launcher activity
inside the Amethyst application module:

- The original storage bootstrap remains the app's launcher entry point.
- After storage setup and bundled runtime extraction, it opens
  `dev.zqurm.client.launcher.ZqurmHomeActivity`.
- The Zqurm home screen subclasses the upstream runtime's LauncherActivity,
  retaining its game download, Java runtime setup, native extraction,
  rendering activity, game service and launch lifecycle.
- The Zqurm PLAY button calls the upstream in-process launch pipeline. It does
  not start an external launcher app.
- A local/offline player profile is created in the runtime's native account
  store and mapped to a real Minecraft launcher profile.
- Vanilla release metadata, client JARs, libraries and assets are public Mojang
  downloads. The build patch permits those downloads for local profiles while
  preserving offline identity semantics. Local profiles do not authenticate
  online-mode multiplayer servers.

The previous lightweight `launcher-android` module remains a prototype and is
not the APK to install for this integrated runtime.

## Build

Initialize the pinned source and nested dependencies:

```sh
git submodule update --init --recursive
bash scripts/prepare-zqurm-amethyst.sh
bash runtime/amethyst/scripts/languagelist_updater.sh
gradle -p runtime/amethyst :app_pojavlauncher:assembleDebug --no-daemon
```

GitHub Actions publishes the integrated artifact as
`zqurmclient-standalone-android-debug`.

## Validation status

A successful APK build proves compilation and packaging only. It does not prove
that the game boots on every device. Final acceptance requires installing the
artifact on a physical Android device, selecting a release, downloading its
official files, launching into a world, and testing touch controls, rendering,
audio, pause/resume and crash recovery. Do not claim device-tested gameplay
until that has been done.

## Licensing and game files

Amethyst is licensed under GNU LGPL-3.0. Preserve copyright notices, source
availability and applicable relinking/modification obligations. Minecraft game
files are not redistributed; they are downloaded from Mojang's official
endpoints. Local launcher profiles are not Microsoft authentication and must
not bypass online-mode or server authentication.
