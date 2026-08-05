![](https://i.imgur.com/psmBBkG.png "Steves Carts")

[![](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen.svg)](https://www.minecraft.net/) [![](https://img.shields.io/badge/NeoForge-21.1-orange.svg)](https://neoforged.net/) [![](https://img.shields.io/badge/Discord-TeamReborn-738bd7.svg)](https://discord.gg/teamreborn) [![Crowdin](https://d322cqt584bo4o.cloudfront.net/steves-carts/localized.svg)](https://crowdin.com/project/steves-carts)


Steve's Carts Reborn — NeoForge
===

Steve's Carts Reborn lets you customize and design modular minecarts for automation — assemble a cart in the Cart
Assembler from a hull, engines, storage, and a wide range of tool and attachment modules (farmers, drills,
woodcutters, tank/liquid modules, bridge builders, torch/rail placers, and more).

This is a **NeoForge port for Minecraft 1.21.1**, based on the Fabric edition. It is self-contained — the
Fabric-only libraries the original relied on (LibGUI/Cotton, RebornCore, LibBlockAttributes) have been rewritten
against vanilla/NeoForge (vanilla `AbstractContainerMenu`/`Screen` GUIs and the NeoForge fluid capability), so
**no extra library mods are required**.

# Credits & Thanks

- **VSWE** — the original Steve's Carts mod. All credit for the original concept and design goes to him.
- **Team Reborn** (modmuss50, Gory_Moon, and contributors) — Steve's Carts Reborn, the modern rebuild this port is
  derived from.
- The **Fabric** edition of Steve's Carts Reborn, whose 1.19.2 source this NeoForge port was based on.
- The upstream libraries that shaped the original — **LibGUI** (CottonMC), **RebornCore** (Team Reborn), and
  **LibBlockAttributes** (AlexIIL) — even though this port reimplements their functionality directly.

# Requirements

- Minecraft **1.21.1**
- **NeoForge 21.1.x**

# Building

Requires a JDK **21**. The mod builds with Gradle (ModDevGradle):

```
./gradlew build       # produces build/libs/StevesCarts-<version>.jar
./gradlew runData     # regenerates data/assets (recipes, models, loot, blockstates)
./gradlew runClient   # launch a dev client
```

# License

Steve's Carts Reborn is licensed under the MIT license. Full license is in **LICENSE**.

# Translation

Steve's Carts Reborn is available in a range of different languages. If you want to help translate the mod, please
see our Crowdin project at [https://crowdin.com/project/steves-carts](https://crowdin.com/project/steves-carts).
The translations are automatically included in the jar files at build time.
