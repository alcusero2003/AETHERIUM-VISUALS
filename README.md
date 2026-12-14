# AETHERIUM-VISUALS 0.19.0

Client-side visual effects for AETHERIUM on Minecraft Java 1.21.4, Fabric and Java 21.

## Included in 0.19.0
- Animated rainbow tint for vanilla water in the Celestial world.
- Animated ember tint for vanilla lava in the Draconic world.
- Toggle Celestial water with **V** and Draconic lava with **B**.
- Sparse ambient particles in AETHERIUM Celestial and Draconic worlds.
- Cosmetic particles around nearby note blocks configured as decorative carriers.
- Client networking for the `aetherium:world_theme` world-theme payload.
- English and Argentine Spanish language files.

The effects reuse vanilla fluid sprites and do not require shaders or GeckoLib. Visuals are client-side only. The Paper server remains authoritative for gameplay, damage, healing, permissions, world generation and economy.

## Requirements
- Minecraft Java 1.21.4
- Fabric Loader 0.16.10 or newer
- Fabric API 0.119.2+1.21.4
- Java 21

## Build
The GitHub Actions workflow installs Gradle 8.12.1 and runs:

```bash
gradle build --no-daemon
```

The distributable mod JAR is generated in `build/libs/`. The repository currently builds through the GitHub Actions-installed Gradle distribution; a checked-in Gradle Wrapper is not included yet.

## World theme integration
The AETHERIUM-WORLDS Paper plugin sends the active theme over the `aetherium:world_theme` channel. Theme byte `1` enables Celestial visuals and theme byte `2` enables Draconic visuals; other values restore vanilla presentation. The client resets the theme when disconnecting.

## Controls
- **V**: enable/disable Celestial water tint.
- **B**: enable/disable Draconic lava tint.
