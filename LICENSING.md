# Licensing

Our best reading of public sources (last checked 26 December 2026), not legal advice.

**Legacy Mods Compat is [GPL-3.0](LICENSE).** It is free and always will be. It is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.

## What we ship
Two jars with our own code, plus three libraries under their own licences ([CREDITS.md](CREDITS.md) has their texts and sources; the texts are inside the jars too).

We do **not** ship, host or link directly to the files of any 1.12.2 mod, nor any code, textures, sounds or texts from one. Players download the original jars from the authors' own pages.

## What happens to a mod jar
Legacy Mods Compat reads the player's own copy and adapts it **in memory** while the game loads. The jar isn't changed and no adapted copy is written to disk. [Sinytra Connector](https://github.com/Sinytra/Connector) works in the same way for Fabric mods.

Each mod keeps its own licence. Some are all rights reserved: Legacy Mods Compat gives you no rights to them, so follow their authors' terms, above all if you put them in a modpack. The table is in [CREDITS.md](CREDITS.md). An author who'd rather not be supported can open an issue and we'll take their mod out.

## Minecraft, Forge and MCP
- **Minecraft:** no Mojang code or art is included. A few tables (`.tsv`) list facts about version 1.12.2 that old mods depend on, such as block and item names, their numbers, and hardness values.
- **Forge 1.12.2** (LGPL 2.1): old mods look for Forge's and Minecraft's classes by name, so our replacements have the same names and methods. The code in them is ours.
- **MCP:** its readable names are not included. Methods carry the neutral `func_…` names that every 1.12.2 mod jar contains.
- **NeoForge** (LGPL 2.1): a normal mod built on its public API.
