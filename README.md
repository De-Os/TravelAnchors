
# Travel Anchors (modern)

[![CurseForge](https://cf.way2muchnoise.eu/full_1208628_downloads.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/travel-anchors-modern)
[![CurseForge](https://cf.way2muchnoise.eu/versions/MC%20version_1208628_all.svg?badge_style=for_the_badge)](https://www.curseforge.com/minecraft/mc-mods/travel-anchors-modern)

Port of [Travel Anchors](https://www.curseforge.com/minecraft/mc-mods/travel-anchors) to newer minecraft version.

## NeoForge 26.1.2

This port requires Minecraft 26.1.2, NeoForge 26.1.2.130 or later for that Minecraft version, Java 25, and [LibX 26.1.2-7.0.6](https://modrinth.com/mod/libx). Ender IO is not required. Build the mod with `./gradlew build`; the JAR is under `build/libs/`.

Back up existing worlds before upgrading. The port imports a legacy dimension’s `travelanchors.dat` without overwriting it. Legacy names and positions are preserved. Old numeric camouflage IDs are not reliable across versions, so imported anchors use the default preview until their chunks load and the block entities restore their named camouflage states. The updated index is stored separately in `data/travelanchors/anchors.dat` within each dimension.

## Features

### Travel Anchor Block
Craft -> place -> give it a name -> lock -> use!

Actions:
* Right-click with block: set block's texture for anchor
* Right-click: opens GUI with name change
* Shift+Right-click with empty hand: unlocks
* When standing on anchor, explore nearby anchors and teleport on them by just right-click. Jump and shift also supported for elevator purposes

### Travel Staff
Craft -> enchant? -> use!

Actions:
* Explore travel anchors when held and use right-click to teleport
* Use with shift to teleport on short distances

### Teleportation Range enchantment

New enchantment, only for Travel Staff. Increases range for travel anchors visibility

## Known issues
* ~~Ability to set non-full blocks as texture for anchor~~ *fixed in 1.1.0*
* ~~Lightning and translucent blocks as mimic~~ *fixed in 1.1.1*
* ??? Feel free to report!

## Credits

* Thanks to all contributors of [Travel Anchors](https://github.com/castcrafter/travel_anchors) for creating standalone mod with features from [EnderIO](https://github.com/Team-EnderIO/EnderIO)
* Thanks to [McJty](https://github.com/mcjtymods) for his [tutorial about NeoForge](https://www.mcjty.eu/docs/1.20.4_neo/ep1) 