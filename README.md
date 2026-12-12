# AETHERIUM-VISUALS

Client-side visual engine for AETHERIUM on Minecraft Java 1.21.4 / Fabric / Java 21.

## Responsibilities
- 3D models, textures and visual presentation.
- Celestial and Draconic world effects.
- Rainbow-tinted Celestial water and enhanced Draconic lava.
- Particles, auras, visual HUD and menu integration.

**Server authority:** Paper plugins own gameplay, damage, healing, permissions, world generation and economy. This mod changes client presentation only.

## Requirements
- Minecraft 1.21.4
- Fabric Loader
- Java 21
- Fabric API

No mandatory shaders or GeckoLib dependency.

## Build
```bash
./gradlew build
```

The distributable mod is created in `build/libs/`.
