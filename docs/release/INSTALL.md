# Installing Legacy Mods Compat v0.2.1-beta

Legacy Mods Compat runs unmodified Forge 1.12.2 mod jars on NeoForge for Minecraft 26.3. You need two Legacy Mods Compat jars plus the 1.12.2 mod jars you want (list: MODS.md).

**This is a beta.** Automated tests play every mod below on a real client and server, but few people have played it yet. **Back up your world first**, or start a new one. What we know is missing: [KNOWN_ISSUES.md](KNOWN_ISSUES.md). A world made in Minecraft 1.12.2 can't be moved over: start a new one.

**Jars to use:** download `legacy-mods-compat-0.2.1-beta.jar` and `legacy-mods-compat-loader.jar` from the v0.2.1-beta release on the [Releases page](https://github.com/LegacyModsMC/legacy-mods-compat/releases).

## Rules (read first)

1. Always delete any older `legacy-mods-compat-*.jar` (or `legacybridge-*.jar`, its old name) from `mods/` before adding the new one. Keep only `legacy-mods-compat-0.2.1-beta.jar` and `legacy-mods-compat-loader.jar`.
2. **Exact mod versions only.** Use the jar names in MODS.md. A different version may crash or misbehave.
3. **Do not mix IC2 Experimental with IC2 Classic** (or Gravitation Suite with Gravitation Suite Classic) in one install. See MODS.md, "Two separate installs".
4. Server and players must have the **same** jars in `mods/`.

## Server

1. The host must run **Java 25** (check with `java -version`). The generated `run.sh` calls plain `java`, so Java 25 must be the one on the PATH.
2. Download the NeoForge **26.3.0.101** [installer](https://maven.neoforged.net/releases/net/neoforged/neoforge/26.3.0.101/neoforge-26.3.0.101-installer.jar). In an empty folder, run `java -jar neoforge-26.3.0.101-installer.jar --installServer`. It ends with "The server installed successfully".
3. Start the server once: `bash run.sh nogui` (Windows: `run.bat nogui`). The first start stops at once with "You need to agree to the EULA". That is expected: it creates `eula.txt` and the `mods/` folder.
   A server panel such as Crafty can import that folder with `run.sh` as the start script (we did not test one).
4. Open `eula.txt`, read the Minecraft EULA at the link inside, and change `eula=false` to `eula=true`.
5. Put `legacy-mods-compat-0.2.1-beta.jar`, `legacy-mods-compat-loader.jar` and your chosen mod jars (MODS.md) into `mods/`.
6. Start the server. The first start takes a while (about half a minute on our test machine; a small host will be slower). It is ready when the log shows `Done (` and your mods are listed as "(1.12.2 via Legacy Mods Compat)".
7. Let players in: a new 26.3 server has its whitelist on, and refuses everyone with "You are not white-listed on this server!". Type `whitelist add <player name>` in the console for each player, yourself included.
8. To stop it, type `stop` in the console (or use Stop in your server panel). Wait for the log line `Saving chunks for level 'ServerLevel[world]'/minecraft:the_end` that follows `Saving worlds`: the world is saved then. The mods shut down right after, and about 5 seconds later the server closes itself (log line `Server stopped; exiting past leftover mod threads`).

Log noise you can ignore: `Potentially Dangerous alternative prefix` warnings, `Unknown item 'buildcraftenergy:mj_dynamo'`, UniDict `NoSuchFieldException: careers`, `Couldn't parse data file 'neoforge:global_loot_modifiers'`, a `kqueue ... Only supported on OSX/BSD` stack trace at start, and a `legacybridge:relocate transformed ... suspiciously high` line at stop.

## Player (Prism Launcher)

1. Prism: *Add Instance*, Minecraft **26.3**, mod loader **NeoForge 26.3.0.101**. (No Prism? Run the NeoForge installer for 26.3.0.101 and use the normal launcher.)
2. Instance *Settings*, *Java*: use **Java 25** (Prism can download it).
3. Instance, *Mods*, *View Folder*. Copy in the same jars as the server: our two jars plus the mod jars, under their original names.
4. Launch. The very first start shows Minecraft's own welcome screen: click *Continue*. Make a Creative world and look for the creative tabs named **Legacy: <mod>**.

Optional: add JEI for 26.3 to see the mods' recipe pages.

## Taking it out again

Remove the two Legacy Mods Compat jars and the 1.12.2 jars. Blocks, items and mobs from those mods disappear from the world, so go back to your backup instead of playing on.

## Problems?

Crash on start: check for an old `legacy-mods-compat-*.jar` or `legacybridge-*.jar`, a wrong mod version, or Java older than 25. See [KNOWN_ISSUES.md](KNOWN_ISSUES.md). Still stuck, or found a bug? [Open an issue](https://github.com/LegacyModsMC/legacy-mods-compat/issues) and attach `logs/latest.log` (and the newest file in `crash-reports/`, if any). Please don't ask the mods' own authors for help: they didn't make this.
