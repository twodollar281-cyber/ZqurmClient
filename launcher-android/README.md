# ZqurmClient Android Launcher

This module is the native Android launcher shell for ZqurmClient.

## Implemented
- Branded dark-blue launcher home and animated ZQURM mark.
- Local profiles: create, select and remove profiles, with profile initials/avatar colour.
- Each local profile stores its own selected Minecraft version.
- Searchable release selector populated from Mojang's official version manifest when online.
- Offline fallback list for common historic releases.
- The launcher does not claim a version is playable until the runtime and required version files are installed.

## Version support
The selector reads Mojang's public version manifest and includes every entry whose type is `release`, rather than maintaining a short hard-coded list. The search field keeps the long catalogue manageable. Snapshots and experimental versions are intentionally excluded from this release-only selector for now.

## Account roadmap
The first release uses local/offline identity only. A local profile is not Microsoft authentication and is not proof of Minecraft ownership. Ely.by can be added later as a separate provider. Local profiles must not impersonate authenticated users or access servers that require verified accounts.

## Not implemented yet
The Play action does not start Minecraft yet. Version metadata selection is implemented, but downloading game libraries/assets, compatible Java runtime management, graphics/input integration and process launching remain later engineering stages. This is still a launcher prototype, not a playable Minecraft launcher.
