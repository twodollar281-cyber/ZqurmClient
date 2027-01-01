# ZqurmClient Android Launcher

This module is the first native Android launcher shell for ZqurmClient.

## Implemented in this stage
- Original ZQURM geometric brand mark drawn in-app with an animated highlight.
- Dark blue client home screen.
- **Local accounts:** create and select usernames stored on the device with Android SharedPreferences; usernames are limited to 3–16 letters, numbers or underscores.
- Basic local-account removal (the currently selected account is protected).
- Minecraft version selector with persisted selection.
- Play button with an honest runtime-not-connected message.

## Account roadmap
The first release will use local/offline identity only. This is a local launcher profile, not Microsoft authentication and not proof of ownership of Minecraft. Ely.by account sign-in can be added as a separate authentication provider later. Do not use local profiles to impersonate authenticated users or access servers that require verified accounts.

## Not implemented yet
The Play action does not start Minecraft yet. Game installation/version manifests, Java runtime management, Android graphics/input integration and process launching remain later engineering stages. This module is currently a launcher UI prototype, not a playable Minecraft launcher.
