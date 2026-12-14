# AETHERIUM-VISUALS 0.19.0

Client-side visual engine for AETHERIUM on Minecraft Java 1.21.4, Fabric and Java 21.

## Included in 0.19.0

### AETHERIUM menu and interface
- Custom AETHERIUM hub and illustrated section screens.
- A redesigned player inventory with navigation sections, item search and filters.
- Character screen with profile, searchable race and class cards, and paged selection.
- Skill screen with nine skill slots and skill selection.
- Illustration gallery with selectable menu styles.
- HUD panel with visibility, field, size, opacity and notification settings; panel position can be moved.
- Toast notifications for level changes, character changes and low-durability equipment.
- Item tooltips that compare the item with the currently equipped item.

### Art and visual effects
- 16 full-size character/world illustrations and 16 thumbnails for the gallery and menu.
- Animated rainbow tint for vanilla water in the Celestial world.
- Animated ember tint for vanilla lava in the Draconic world.
- Sparse ambient particles in AETHERIUM Celestial and Draconic worlds.
- Cosmetic particles around nearby note blocks used as decorative carriers.
- Client networking for the `aetherium:world_theme` channel.

The fluid effects reuse vanilla sprites and do not require shaders or GeckoLib. All mod visuals are client-side. The Paper server remains authoritative for gameplay, damage, healing, permissions, world generation and economy.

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
The GitHub Actions workflow uses Gradle 8.12.1 with Java 21:

```bash
gradle build --no-daemon
```

The distributable JAR is generated in `build/libs/`. The repository build workflow installs Gradle 8.12.1; a checked-in Gradle Wrapper is not included in this release source tree.

## World theme integration
The AETHERIUM-WORLDS Paper plugin sends the active theme over `aetherium:world_theme`. Theme byte `1` enables Celestial visuals and theme byte `2` enables Draconic visuals; other values restore vanilla presentation. The client resets the theme when disconnecting.
