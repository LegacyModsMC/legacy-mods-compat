# Changelog

## v0.2.1-beta (2026-12-27)
- **Tinkers' Construct:** corner stairs and joined glass were pink and black. They now draw as in 1.12.2.
- **IndustrialCraft 2:** the charge bar follows the mod's own rule, so a fully charged tool shows none.
- **Future mods:** changing `final` fields, charge bars and wrapped recipes no longer need a fix per mod.

## v0.2.0-beta (2026-12-27)
The first public version, under its new name: Legacy Mods Compat (was Legacy Bridge). The internal mod ID stays `legacybridge`, so worlds and settings carry over. Start with [INSTALL](docs/release/INSTALL.md); what to expect is in [KNOWN_ISSUES](docs/release/KNOWN_ISSUES.md).

- **New mods:** Portal Gun, the Aether and Mo' Creatures. All mods in [MODS](docs/release/MODS.md) now count as supported.
- **Settings files:** mods that keep their settings the `@Config` way (ProjectE, ProjectEX, Thaumcraft, Tinkers' Construct, the Aether, Roost, Energy Converters, Gravitation Suite Classic) now write and read their file in `config/`.
- **Saving:** a nuclear reactor with chambers keeps all its parts after a restart.
- **Long sessions:** the server no longer stalls when a mod remembers a far-away chunk, and the game no longer keeps every world you have left in memory.
- **Thaumcraft:** lightning bolts show, chests in mounds have loot, the Boots of the Traveller research can be finished and the undying charm works. Mods can fill and empty cauldrons.
- **Mobs:** old mods' mobs find their way round walls, through the air and under water; they can be ridden, led, tamed and spawned from eggs. `/tp` now moves them for good.
- **Gravitation Suite:** the 3x3 drill outlines and cracks all nine blocks and throws bits of each; the chainsaw shears sheep (IC2's too).
- **Chickens:** a book used on a chicken makes a smart chicken.
- **The Aether:** the accessories button on the creative inventory also works on a slow computer.
- **Item names** have their original colours in every mod.
- **Many shared fixes** in windows, recipes, sounds, looks, fluids and world generation, found by play tests and by checking each mod against its 1.12.2 behaviour.

## v0.1.1 (2026-12-11)
- A dedicated server now closes by itself about 5 s after `stop` (K32): no more Kill in Crafty. Only the dedicated server; leaving a single-player world does not close the game.

## v0.1.0 (2026-12-10, friends release)
First release for players: our two jars only (`legacybridge-0.1.0.jar`, `legacybridge-loader.jar`); you supply the mod jars. Start with [INSTALL](docs/release/INSTALL.md), then [MODS](docs/release/MODS.md) (exact versions, Supported or Experimental) and [KNOWN_ISSUES](docs/release/KNOWN_ISSUES.md).

- Supported: IC2 Experimental, Gravitation Suite, Gravitation Suite Classic + IC2 Classic (separate install), CompactSolars, Energy Converters, Iridium Source, UniDict + WanionLib, BuildCraft.
- Experimental: ProjectE + ProjectEX, Chickens + Roost, Thaumcraft 6 + Baubles, EnderStorage + CodeChickenLib, Tinkers' Construct + Mantle.
- Since 0.0.1: BuildCraft and ProjectE work in multiplayer; 1.12 player and world events fire; mod packets carry their data (`ByteBufUtils`); IC2 drill sounds play; bundled Trove and vecmath licences ship in the jar (CREDITS.md).

- IC2 Classic + Gravisuit Classic reach ~95% (Classic smoke, section `ic2classic`): copper and tin cables carry EU (tin melts above 6 EU as in IC2), LV transformers, MFE and MFSU store and pass it, 512 EU into an LV macerator destroys it; electric furnace, extractor, compressor and recycler run recipes; solar panel and geothermal generator produce EU; ores (copper, tin, uranium, silver) and rubber trees generate in fresh chunks; Gravitool modes (wrench, hoe, treetap, screwdriver), advanced lappack charging tools, advanced jetpack lift, a small reactor heats and feeds an MFE.
- General: `World.canBlockSeeSky` (BlockPos) works; taiga counts as FOREST and CONIFEROUS in the biome dictionary (rubber trees); a block placed by a plain `setBlock` (a command, another mod) now gets its legacy tile entity; held items have thickness (item edge quads); `-PshowcaseHold=<item ids>` photographs held items.
- Compact Solar Arrays works with the IC2 Classic set: a low-voltage array charges an adjacent BatBox in daylight (8 EU/t), nothing at night or under cover (Classic smoke, section `ic2classic`).

## v0.0.1 (2026-11-24, private)
First tagged build. Runs unmodified Forge 1.12.2 mod jars on NeoForge for Minecraft 26.3 (Java 25). You supply the mod jars yourself.

Supported 1.12.2 mods (percent = how much of the mod works, per its completion doc in `docs/`):

| Mod | Version | Status |
|---|---|---|
| IndustrialCraft 2 (Experimental) | 2.8.222-ex112 | ~99% |
| Gravitation Suite | 3.1.1 | ~95% |
| BuildCraft (all 9 modules) | 8.0.0 | ~95% |
| ProjectE + ProjectEX | PE1.4.1 + 1.2.0.40 | ~95% |
| Energy Converters | 1.3.7.30 | ~95% |
| Compact Solar Arrays | 5.0.18.341 | ~90% |
| Tinkers' Construct + Mantle | 2.13.0.183 + 1.3.3.55 | loads; core features tested, not complete |

Separate mod set (cannot share a game with IC2 Experimental, see D21): IndustrialCraft 2 Classic 1.5.15 + Gravitation Suite Classic 1.0.8.5, ~80%.

Tested by: unit tests, a headless server smoke test of every mod, and a real client joining a dedicated server (multiplayer) for both mod sets.

Next, in order: Thaumcraft 6 + Baubles, Tinkers' (full), EnderStorage, Chickens + Roost, Portal Gun, Mo' Creatures.
