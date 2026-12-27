# Legacy Mods Compat

**Play 1.12.2 Forge mods on Minecraft 26.3.**

Put your original 1.12.2 mod jars in the `mods` folder, next to our two jars, and play them on NeoForge. The jars are not changed: the mods run their own 1.12.2 code on top of a rebuilt 1.12.2 Minecraft/Forge API.

> [!WARNING]
> **This is a beta. Back up your world first.** Automated tests run every mod below on a real server and client, but few people have played it yet. Not tested: two or more players at once, sound by ear, and most graphics cards.

- **Download:** [Releases](https://github.com/LegacyModsMC/legacy-mods-compat/releases)
- **Play:** [install guide](docs/release/INSTALL.md), [exact mod versions](docs/release/MODS.md), [known issues](docs/release/KNOWN_ISSUES.md)
- **Something wrong?** [Open an issue](https://github.com/LegacyModsMC/legacy-mods-compat/issues). Please don't ask the mods' own authors.
- **Help:** [CONTRIBUTING.md](CONTRIBUTING.md)

**You need:** Minecraft 26.3, NeoForge 26.3.0.101, Java 25, and the mod jars themselves. Worlds made in 1.12.2 can't be opened.

**On Minecraft 1.21.1?** Try [Legacy Connector](https://github.com/KyleBeep/Legacy-Connector), a separate project by KyleBeep that runs old Forge mods, 1.12.2 included, on NeoForge 1.21.1.

This repository contains **only our own code**, under [GPL-3.0](LICENSE). You supply the mod jars; they are adapted in memory and never included here ([LICENSING.md](LICENSING.md)). The mods belong to their authors, who have nothing to do with this project ([CREDITS.md](CREDITS.md)). Not an official Minecraft product; not approved by or associated with Mojang or Microsoft.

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
| [Thaumcraft 6](https://www.curseforge.com/minecraft/mc-mods/thaumcraft) + [Baubles](https://www.curseforge.com/minecraft/mc-mods/baubles) | 6.1.BETA26 / 1.5.2 |
| [UniDict](https://modrinth.com/mod/unidict) + [WanionLib](https://modrinth.com/mod/wanionlib) | 3.0.10 / 2.91 |
| [Portal Gun](https://www.curseforge.com/minecraft/mc-mods/portal-gun) + [iChunUtil](https://www.curseforge.com/minecraft/mc-mods/ichunutil) | 7.1.0 / 7.2.2 |
| [The Aether](https://modrinth.com/mod/aether) | 1.5.4.1 |
| [Mo' Creatures](https://www.curseforge.com/minecraft/mc-mods/mo-creatures) + [CustomMobSpawner](https://www.curseforge.com/minecraft/mc-mods/custom-mob-spawner) | 12.0.5 / 3.11.5 |

The names link to each mod's own page. For the exact files to download, use the [mod list](docs/release/MODS.md).

Other 1.12.2 mods may load but are untested, and most need some work from us first. Ask for one with the [mod request form](https://github.com/LegacyModsMC/legacy-mods-compat/issues/new?template=mod-request.yml).

## How it works
Inside the code the project is called the bridge, and its mod ID is `legacybridge`.

1. **core**: `LegacyRelocator` rewrites the mods' references to Minecraft/Forge into `legacybridge.v1122...`; `Java25Fixes` patches APIs Java 25 removed.
2. **facade**: the 1.12.2 Minecraft/Forge API rebuilt as Java source (generated stubs, grown into real code as mods need it).
3. **backend**: the NeoForge mod that bridges legacy blocks, items, tile entities, windows, recipes, world generation, entities and JEI into the modern game.
4. **backend-loader**: finds the legacy jars and constructs their mods.

## Layout
- `core/`, `facade/`, `backend/`, `backend-loader/`: the bridge (see above)
- `tools/analyser/`: static analyser of the mods' API use; `tools/stubgen/`: writes facade stubs from it (`--merge` extends existing files); `tools/forgepatch/`, `tools/vanilladump/`: reference data
- `tools/scripts/`: `smoke.sh`, `multiplayer.sh`, `showcase.sh`; `jar_guard.py` (pre-commit: no mod jars), `tsv_guard.py`
- `reports/phase0/`: generated analysis of the first mods' API use (SRG names only), the input of `stubgen`
- `docs/release/`: the player docs; `docs/research/`: how NeoForge's loader finds mods
- `.cache/`, `out/` (git-ignored): 1.12.2 reference jars and mappings; full analyser detail

## Building and testing
Needs JDK 25 (Gradle downloads the game). Put the mod jars in the project folder under their original names.
```
./gradlew test                  # unit tests, incl. linkage of every mod class against the facade
tools/scripts/smoke.sh          # headless server with all mods; every mod step and report section must be "ok"
tools/scripts/multiplayer.sh    # needs a display (Xvfb): real client joins a dedicated server
./gradlew :backend:jar :backend-loader:jar   # the two jars for your mods folder (docs/release/INSTALL.md)
```
Without the mod jars, `./gradlew build` still passes (jar tests skip). Details and how to send a change: [CONTRIBUTING.md](CONTRIBUTING.md).

## Re-running the analysis (for a new mod)
```
java tools/analyser/src/legacybridge/analyser/Analyser.java --mods . --cache .cache \
     --rules tools/analyser/rules.tsv --out out/analysis --report reports/<name>
./gradlew :tools:stubgen:run --args="--cache .cache --surface reports/<name>/api-surface.tsv --out facade/src/main/java --merge facade/build/classes/java/main"
```
`.cache/` needs `mc-1.12.2-client.jar` and `mc-1.12.2-server.jar` (Mojang's version manifest), `forge-universal.jar` (Forge 1.12.2-14.23.5.2860), `config/joined.tsrg` (`mcp_config-1.12.2.zip`), `mcp/{methods,fields}.csv` (`mcp_stable-39-1.12.zip`), `lwjgl-2.9.4.jar` and `soundsystem-20120107.jar` (libraries.minecraft.net), then `./gradlew :tools:forgepatch:run`.
After a merge, check that no generated stub hides real code in a supertype before running the smoke test.
