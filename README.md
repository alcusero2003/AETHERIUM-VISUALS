# AETHERIUM-VISUALS

Client-side visual engine for AETHERIUM on Minecraft Java 1.21.4 / Fabric / Java 21.

## Responsibilities
- 3D models, textures and visual presentation.
- Celestial and Draconic world effects.
- Animated rainbow-tinted Celestial water (V key).
- Animated ember-tinted Draconic lava (B key).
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

## Visual toggles
- Press **V** to toggle the rainbow tint on vanilla water.
- Press **B** to toggle the ember tint on vanilla lava.

Both effects reuse vanilla fluid textures and do not require shaders. They currently apply globally while enabled; automatic world-specific activation will be connected to the Paper world plugin in a later integration step.
