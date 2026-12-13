# AETHERIUM-VISUALS

**Versión actual:** 0.7.0

Client-side visual engine for AETHERIUM on Minecraft Java 1.21.4 / Fabric / Java 21.

## Responsibilities
- 3D models, textures and visual presentation.
- Celestial and Draconic world effects.
- Animated rainbow-tinted Celestial water (V key).
- Animated ember-tinted Draconic lava (B key).
- Particles, auras, visual HUD and menu integration.
- Inventario AETHERIUM con ranuras reorganizadas, vista 3D del jugador, fabricación, equipo, acceso a Mochila y cierre sincronizado con E.
- Catálogos visuales de Comercio, Razas, Clases, Misiones, Facciones, Rangos, Bestiario y Monturas.
- 20 temas guardados localmente; cada pantalla utiliza el tema activo y admite fondos PNG opcionales en `assets/aetherium_visuals/textures/gui/themes/`.
- Paneles informativos para Forja, Mundo, Clanes y Ajustes; las secciones sin conexión al servidor se identifican como pendientes.
- Pantallas Personaje, Razas y Clases conectadas por plugin messages al Paper AETHERIUM-CHARACTERS: perfil real, nivel de clase, bonificaciones y selección validada por permisos.
- Catálogos de razas y clases paginados para no cargar cientos de botones a la vez.
- Ajuste de compatibilidad con el método `Screen.clearAndInit()` de Minecraft.
- Lightweight decorative-block ambience: runic glints, jade motes, sky-lantern sparks, obsidian ash and draconic embers. Effects are sampled locally and only run in AETHERIUM worlds.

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

Both effects reuse vanilla fluid textures and do not require shaders. The AETHERIUM-WORLDS Paper plugin sends the active world theme through the `aetherium:world_theme` plugin-message channel: rainbow water activates only in `aetherium_celestial`, and ember lava only in `aetherium_draconic`. Outside those worlds, both renderers return the vanilla tint. The V and B keys remain available to disable or re-enable their respective effects.
