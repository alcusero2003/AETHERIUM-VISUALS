# AETHERIUM-VISUALS 0.23.0

Client-side visual engine for AETHERIUM on Minecraft Java 1.21.4, Fabric and Java 21.

## Release 0.23.0

This release is based on the complete 0.23.0 source archive in this branch. The build workflow overlays that archive onto the checked-in project, applies the release version, compiles the Fabric client mod, and verifies the resulting JAR metadata.

### Included client systems
- AETHERIUM hub and illustrated interface screens.
- Custom inventory, character/race/class, skills and gallery screens.
- HUD, notifications and equipment comparison tooltips.
- Celestial water and Draconic lava visual effects.
- Ambient world particles and decorative block particles.
- Client networking for the `aetherium:world_theme` channel.

The fluid effects reuse vanilla sprites and do not require shaders or GeckoLib. Visual effects are client-side; the Paper server remains authoritative for gameplay, damage, healing, permissions, world generation and economy.

## Requirements
- Minecraft Java 1.21.4
- Fabric Loader 0.16.10 or newer
- Fabric API 0.119.2+1.21.4
- Java 21

## Controls
- **V**: enable/disable Celestial water tint.
- **B**: enable/disable Draconic lava tint.
- **E**: opens the AETHERIUM hub/inventory when the client can use the custom inventory.

## Build
GitHub Actions builds with Java 21 and Gradle 8.12.1. The distributable JAR is generated in `build/libs/aetherium-visuals-0.23.0.jar`. The workflow also uploads a complete source ZIP.

## World theme integration
The AETHERIUM-WORLDS Paper plugin sends the active theme over `aetherium:world_theme`. Theme byte `1` enables Celestial visuals and theme byte `2` enables Draconic visuals; other values restore vanilla presentation. The client resets the theme when disconnecting.
