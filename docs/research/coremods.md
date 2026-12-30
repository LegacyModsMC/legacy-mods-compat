# Mods that patch code as it loads: OpenBlocks (OpenModsLib 0.12.2) and Logistics Pipes 0.10.4.49
28 Dec 2026, read from the jars' bytecode, then built (branch `feat/coremods`).

## What they change
| | OpenBlocks / OpenModsLib | Logistics Pipes |
|---|---|---|
| **Own classes (needed)** | `@IncludeInterface`/`@IncludeOverride`: 12 tile entities get an interface's methods written in, forwarding to a field (block breaker, placer, vacuum hopper, XP bottler, auto anvil, auto enchanting table, sprinkler, paint mixer, big button, projector, item dropper, donation station) | `@ModDependentInterface/Method/Field`: like Forge's `@Optional`, removed when the named mod is absent (OpenComputers, ComputerCraft, CoFH, NEI). 8 classes, among them the one behind every pipe (`LogisticsTileGenericPipe`): it names absent interfaces, so it cannot load unless they are stripped |
| **Minecraft's classes (optional)** | player drawing (hang glider pose), a hook between sky and terrain (sky block), null fixes for horse and llama (trophies). Each has a config switch | `TileEntity` tells pipes when a neighbour appears or goes; `ItemStack`, `FluidStack`, `Fluid` carry a cache. Router, path finder and item ids test `instanceof` first and carry on without; effect of missing neighbour notices not tested |
| **Other mods** | none | MCMultiPart, ComputerCraft, Thermal Dynamics: absent, never applied |
| **At start** | `openmods` requires a mod `openmodscore`, made by the plugin's container class; plugin reads `Launch.blackboard` | main class throws unless its loading plugin was constructed; reads `LaunchClassLoader.transformers` by reflection and calls `registerTransformer` |

Elevators need no patch: they listen to `InputUpdateEvent`, which the bridge posts (add `MovementInput.sneak`).

## How the bridge does it (`facade/.../lifecycle/LegacyCoremods.java`)
- Each jar's `FMLCorePlugin` is started in the game's own loader. A separate early loader was not needed.
- Its transformers run **after** relocation, on **mod classes only**. They do not run on the facade: its method bodies differ, so their injection points would not match.
- What their Minecraft patches did must come from the bridge as events, when a mod is seen to miss one (neighbour notices for pipes, sky block, glider pose).
- `FMLAT` access transformers open the facade's members (`core/.../remap/AccessTransforms.java`).
- A failing transformer is logged and skipped.
