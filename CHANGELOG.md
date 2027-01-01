# Changelog

## v0.2.3-beta (2027-01-01)
- **Starting the game** takes less than half as long with the whole set of mods.
- **Mobs of old mods** move their legs as they walk and glide between steps. They no longer flash in the wrong colour when they appear (placed chickens).
- **Windows:** BuildCraft pipes, Logistics Pipes, Ender Storage chests and a few other blocks had no look at all. The cause was a file path that only differs on Windows.
- **Thaumcraft** no longer puts amber and crystals on the surface, on leaf litter and other plants 1.12.2 never had. Land that is already there keeps them.
- **Failed mods:** a mod that could not start is named in the game, and `/legacymods` writes a report to send with an issue.
- **IndustrialCraft 2:** charge pads charge what is in your bag, not only what you wear or hold.
- **Screen:** blocks drawn by a mod's own code (crystals, pipes, cables) show cracks while you mine them, the Wireless Triangulator has its icon, and creative tabs scroll more smoothly.
- **Drops and sounds:** mobs of old mods drop their simple drops (most Mo' Creatures animals dropped nothing of their own), make their idle sounds and have footsteps.
- **Blocks:** redstone dust turns towards pipes, chests and chunk loaders as in 1.12.2, Tinkers' congealed slime bounces and takes the fall, pistons and beacons treat mod blocks as the mod says, and no mobs spawn on Tinkers' glass or IC2 foam.
- **Experience:** OpenBlocks' vacuum hopper and XP drain and Thaumcraft's brain in a jar take the game's own experience orbs.
- **Things in the world:** old mods now find minecarts, boats, paintings and item frames, and can move, hit or remove them.
- **Items:** a charging tool no longer bobs in the hand, and electric tools and Tinkers' tools refuse enchanted books in the anvil.
- **Joining a world:** the plain bar that climbed the screen after joining the first world (Mantle, with Tinkers' Construct) is gone.
- **The Aether:** dungeon keys can't be destroyed when dropped.

## v0.2.2-beta (2026-12-30)
- **Mobs that stood still on screen now move,** most of the Aether's among them. The server moved them, players did not see it.
- **New mods:** Logistics Pipes, Wireless Redstone CBE with Forge Multipart, OpenBlocks, Translocators, ChickenChunks and Hatchery.
- **Hatchery:** as in 1.12.2, a pair of chickens then lays an egg to hatch instead of having a chick; its settings file can turn that off.
- **Worlds** keep their own item and block numbers, as with Forge. They used to differ on every launch, and mods save things by number.
- **Machines** keep their data when a save fails, answer their neighbours at once after loading, and drop their contents if broken right after a load.
- **Single player:** no freeze with multipart ticks, and baby animals no longer slow the world. The game closes fully.
- **Mod dimensions** no longer leak memory, and get no strange strongholds. One made while playing unloads when nobody is in it.
- **Looks:** item pictures, biome names, damage bars, item fluids, held maps, smooth animations, and the right aim while sneaking.
- **Loot** that mods add to vanilla chests is there. Old items keep their own stack limits.
- **Old beta worlds** may keep chunks loaded for nothing: `/forceload remove all` in each dimension clears them.
- **IndustrialCraft 2:** cables are drawn by the mod's own code.
- **File names** now say which Minecraft version they are for: `legacy-mods-compat-26.3-0.2.2-beta.jar` and `legacy-mods-compat-loader-26.3-0.2.2-beta.jar`. Delete both older files when you update.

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
