# Legacy Mods Compat

**Play 1.12.2 Forge mods on Minecraft 26.3.**

Put your original 1.12.2 mod jars in the `mods` folder, next to our two jars, and play them on NeoForge.

> [!WARNING]
> **This is a beta. Back up your world first.** Every mod below passes our automated tests, but few people have played it yet.

- **Download:** [Releases](https://github.com/LegacyModsMC/legacy-mods-compat/releases)
- **Play:** [install guide](docs/release/INSTALL.md), [exact mod versions](docs/release/MODS.md), [known issues](docs/release/KNOWN_ISSUES.md)
- **Something wrong?** [Open an issue](https://github.com/LegacyModsMC/legacy-mods-compat/issues). Please don't ask the mods' own authors.

**You need:** Minecraft 26.3, NeoForge 26.3.0.101, Java 25, and the mod jars themselves. Worlds made in 1.12.2 can't be opened.

**On Minecraft 1.21.1?** Try [Legacy Connector](https://github.com/KyleBeep/Legacy-Connector), a separate project by KyleBeep that runs old Forge mods, 1.12.2 included, on NeoForge 1.21.1.

This repository contains **only our own code**, under [GPL-3.0](LICENSE). The mod jars are never included ([LICENSING.md](LICENSING.md)). The mods belong to their authors, who have nothing to do with this project ([CREDITS.md](CREDITS.md)). Not an official Minecraft product; not approved by or associated with Mojang or Microsoft.

## Supported mods
"Supported" means about 90% or more of the mod works as in 1.12.2, by our own tests.

| Mod | Version |
|---|---|
| [IndustrialCraft 2 Experimental](https://www.curseforge.com/minecraft/mc-mods/industrial-craft) | 2.8.222 |
| [Gravitation Suite](https://www.curseforge.com/minecraft/mc-mods/gravitation-suite) | 3.1.1 |
| [IC2 Classic](https://modrinth.com/mod/ic2classic) + [Gravitation Suite Classic](https://www.curseforge.com/minecraft/mc-mods/gravisuit-classic) (own install) | 1.5.15 / 1.0.8.5 |
| [CompactSolars](https://www.curseforge.com/minecraft/mc-mods/compact-solars) | 5.0.18 |
| [Energy Converters](https://www.curseforge.com/minecraft/mc-mods/energy-converters) | 1.3.7.30 |
| [Iridium Source](https://www.curseforge.com/minecraft/mc-mods/iridium-source) | 2.0.1 |
| [BuildCraft](https://modrinth.com/mod/buildcraft) (9 modules) | 8.0.0 |
| [ProjectE](https://www.curseforge.com/minecraft/mc-mods/projecte) + [ProjectEX](https://www.curseforge.com/minecraft/mc-mods/projectex) | PE1.4.1 / 1.2.0.40 |
| [EnderStorage](https://modrinth.com/mod/ender-storage) + [CodeChickenLib](https://modrinth.com/mod/codechicken-lib) | 2.4.6.137 / 3.2.3.358 |
| [Tinkers' Construct](https://modrinth.com/mod/tinkers-construct) + [Mantle](https://modrinth.com/mod/mantle) | 2.13.0.183 / 1.3.3.55 |
| [Chickens](https://www.curseforge.com/minecraft/mc-mods/chickens) + [Roost](https://www.curseforge.com/minecraft/mc-mods/roost) | 6.0.4 / 2.0.10 |
| [Hatchery](https://www.curseforge.com/minecraft/mc-mods/hatchery) | 2.2.2 |
| [Thaumcraft 6](https://www.curseforge.com/minecraft/mc-mods/thaumcraft) + [Baubles](https://www.curseforge.com/minecraft/mc-mods/baubles) | 6.1.BETA26 / 1.5.2 |
| [UniDict](https://modrinth.com/mod/unidict) + [WanionLib](https://modrinth.com/mod/wanionlib) | 3.0.10 / 2.91 |
| [Portal Gun](https://www.curseforge.com/minecraft/mc-mods/portal-gun) + [iChunUtil](https://www.curseforge.com/minecraft/mc-mods/ichunutil) | 7.1.0 / 7.2.2 |
| [The Aether](https://modrinth.com/mod/aether) | 1.5.4.1 |
| [Mo' Creatures](https://www.curseforge.com/minecraft/mc-mods/mo-creatures) + [CustomMobSpawner](https://www.curseforge.com/minecraft/mc-mods/custom-mob-spawner) | 12.0.5 / 3.11.5 |
| [Logistics Pipes](https://www.curseforge.com/minecraft/mc-mods/logistics-pipes) | 0.10.4.49 |
| [Wireless Redstone](https://www.curseforge.com/minecraft/mc-mods/wireless-redstone-cbe) + [Forge Multipart](https://modrinth.com/mod/cb-multipart) | 2.3.2.33 / 2.6.2.83 |
| [Translocators](https://modrinth.com/mod/translocators) | 2.5.2.81 |
| [ChickenChunks](https://modrinth.com/mod/chicken-chunks) | 2.4.2.74 |
| [OpenBlocks](https://www.curseforge.com/minecraft/mc-mods/openblocks) + [OpenModsLib](https://www.curseforge.com/minecraft/mc-mods/openmodslib) | 1.8.1 / 0.12.2 |

Download the exact files from the [mod list](docs/release/MODS.md).

Other mods are untested. Want one? Use the [mod request form](https://github.com/LegacyModsMC/legacy-mods-compat/issues/new?template=mod-request.yml).

## How it works
The mods' code is adapted in memory as it loads, so that it talks to our rebuilt 1.12.2 Minecraft and Forge API. That API passes everything on to NeoForge and the modern game. To build it, test it or help, see [CONTRIBUTING.md](CONTRIBUTING.md).
