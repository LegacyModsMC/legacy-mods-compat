# Known issues

What you may notice, mod by mod. Every mod in [MODS.md](MODS.md) works for normal play; these are the gaps we know of.

## Not tested yet
- Two or more players at the same time (our multiplayer test joins with one).
- Play by real people for hours on end (we ran a server and a player by script for 100 minutes), sound by ear, and many kinds of graphics card.
- Server and players with different mod jars: this may stop players from joining. Keep them the same.

## All mods
- **Looks:** drawing goes through the modern engine, so some items and blocks look a little different from 1.12.2.
- **Look-at mods (Jade):** old mods' mobs show no health bar.
- **Old worlds:** a 1.12.2 world can't be opened.
- Mod items only know the 1.12.2 game: they may ignore blocks and items added since.

## By mod
- **IC2:** steam reactors are untested. JEI has no fluid lookups.
- **Gravitation Suite:** as in the original, hover is the jetpack's hover mode, not creative flight.
- **Gravitation Suite Classic and IC2 Classic:** their sounds are not checked.
- **CompactSolars:** batteries left in a solar array are gone after a restart. That is the original mod's fault (1.12.2 did it too): take them out first.
- **BuildCraft:** the builder, architect table and blueprints are not finished; a creative engine breaks with pink bits.
- **ProjectE:** items newer than 1.12.2 have no EMC, unless a recipe gives them one. A Dark Matter or Red Matter furnace may look wrong while it is lit.
- **UniDict:** villager trades and ProjectE's philosopher's stone smelting are not unified.
- **Chickens and Roost:** their settings files and death drops are not checked.
- **Hatchery:** the crystals in the rooster window sit slightly off their slots. The mod draws them there itself.
- **Thaumcraft:** the Eerie and Eldritch biomes don't appear by themselves (the same in 1.12.2). The thaumometer's sparkles are not checked.
- **Tinkers' Construct:** the look of broken tools is not compared with 1.12.2.
- **Portal Gun:** portals you can't see are still drawn, so many of them slow the game down.
- **The Aether:** the first trip through the portal can pause the game for a few seconds. Bronze dungeons are rare: explore widely. The golden parachute now and then takes no wear.
- **Mo' Creatures:** needs CustomMobSpawner, which spawns all the old mods' mobs itself, next to the game's own: expect more mobs. Its settings are in `config/CustomSpawner/`. The Creaturepedia opens nothing and only operators can put a lead on a tame pet; both are the original mod's faults. Its settings window is not checked.
- **Logistics Pipes:** its HUD glasses show nothing. In the "Sneaky Configuration" window, the game's own chests are plain wooden boxes. As in the original, a delivery can drop on the floor beside a power junction: put the junction on a pipe nothing is delivered to.
- **Wireless Redstone:** the wireless map shows land only, without markers.
- **OpenBlocks:** the stencil works but its icon is blank.
- **BuildCraft with Logistics Pipes:** facades made from a few blocks have no picture.
- **Beta worlds:** areas an earlier beta kept loaded stay loaded. `/forceload remove all` clears them (yours too).
