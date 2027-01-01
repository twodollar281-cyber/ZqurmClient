# ZqurmClient architecture

## Product boundary

ZqurmClient is an independent launcher-led Minecraft Java client. The launcher is the product entry point. A Fabric mod is only one possible game-side integration component; it is not the launcher and must not be represented as the complete client.

## Components

### 1. Launcher application
Responsibilities:
- Welcome/home screen and client branding.
- User profile and account-session management using supported Microsoft/Minecraft authentication.
- Game version and installation selection.
- Java runtime and platform compatibility checks.
- Memory, resolution and launch preferences.
- Server bookmarks and launch diagnostics.
- Download/installation orchestration for files the user is entitled to access.

### 2. Runtime and platform adapter
Responsibilities:
- Locate or provision a compatible Java runtime.
- Prepare classpath, game arguments and native libraries for the selected platform.
- Start and monitor the game process.
- Provide platform-specific graphics and input integration.

Android is a priority target. Android support requires a dedicated runtime/graphics/input adapter; a normal desktop Java process launcher alone is insufficient.

### 3. In-game client layer
Responsibilities:
- Client home/overlay and ClickGUI.
- HUD modules, visual settings and keybinds.
- PvP and Survival quality-of-life modules.
- Optional integration with a compatible Minecraft loader/version.

The existing Fabric 1.20.1 code belongs here as an experimental adapter only.

### 4. Shared core
Responsibilities:
- Typed configuration and migration.
- Profiles and feature metadata.
- Theme/design tokens.
- Logging, crash reports and diagnostics.
- Version/update metadata.

## Non-negotiable constraints

- Do not bundle or redistribute proprietary Minecraft game assets.
- Do not bypass Microsoft/Minecraft authentication or entitlement checks.
- Do not add anti-cheat evasion, stealth or server-protection bypass functionality.
- Respect server rules; client-side features should be transparent and configurable.

## Development sequence

1. Establish launcher and shared-core project boundaries.
2. Implement launcher shell and local profile/settings model.
3. Add legitimate account authentication and game installation/version management.
4. Add desktop runtime adapter and validate launching a user-owned game installation.
5. Add Android runtime/graphics/input adapter and device compatibility checks.
6. Integrate in-game client UI/HUD with the launcher profile system.
7. Add packaging, update channel and end-to-end tests.

## Current status

The repository is currently an early Fabric mod prototype. The launcher, runtime adapter, authentication flow and standalone packaging are not implemented yet. Do not describe the project as a completed independent client until those components exist and have been tested.
