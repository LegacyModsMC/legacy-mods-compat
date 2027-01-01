# Installing Legacy Mods Compat

> [!WARNING]
> **This is a beta. Back up your world first.** Worlds made in 1.12.2 can't be opened.

## You need
- Minecraft 26.3 and **Java 25**
- **NeoForge 26.3.0.101** ([installer](https://maven.neoforged.net/releases/net/neoforged/neoforge/26.3.0.101/neoforge-26.3.0.101-installer.jar)); NeoForge's own guides explain [the game](https://docs.neoforged.net/user/docs/client/), [servers](https://docs.neoforged.net/user/docs/server/) and [other launchers](https://docs.neoforged.net/user/docs/launchers/)
- **Both** jars from our [latest release](https://github.com/LegacyModsMC/legacy-mods-compat/releases): `legacy-mods-compat-…` and `legacy-mods-compat-loader…`
- The 1.12.2 mods you want, in the [exact versions we list](MODS.md)

## Install
1. Put all the jars in the `mods` folder.
2. On a server, do the same there. The server and its players need the **same** jars.
3. Start the game. Each mod's items are in a creative tab named **Legacy: <mod>**.

To see the old mods' recipes, add [JEI](https://modrinth.com/mod/jei) for 26.3.

## Update
First delete any older `legacy-mods-compat-*.jar` and `legacybridge-*.jar`, then add the new pair.

## Remove
Delete our two jars and the 1.12.2 mods, then go back to your backup: everything from those mods disappears from the world.

## Problems?
Most crashes at start come from an old jar left in `mods`, a mod version we don't list, or [IC2 Classic together with IC2 Experimental](MODS.md#two-separate-installs). Some warnings in the log are normal. A mod that could not load is named on a warning screen before the title, or in chat.

Still stuck? Check the [known issues](KNOWN_ISSUES.md), then [open an issue](https://github.com/LegacyModsMC/legacy-mods-compat/issues) with a report: type `/legacymods report` in chat and attach `legacy-mods-report.zip` from the game folder. If the game does not start, attach `logs/latest.log`. Please don't ask the mods' own authors.
