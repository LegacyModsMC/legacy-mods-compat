# Contributing

Thanks for helping. Legacy Mods Compat runs unmodified Forge 1.12.2 mod jars on NeoForge for Minecraft 26.3; see the [README](README.md) for how it works.

## Ground rules
- **Never commit mod jars**, extracted classes, textures or other copies of a mod's content. Only our own code goes in this repo ([LICENSING.md](LICENSING.md)). `.gitignore` blocks `*.jar`; `tools/scripts/jar_guard.py` checks it.
- Our code is GPL-3.0 ([LICENSE](LICENSE)). By sending a change you agree to license it the same way.
- Prefer **one shared fix in the bridge** over a special case for one mod: if a 1.12 API behaves wrongly for one mod, it is wrong for all of them.

## Build and test (no mod jars needed)
Needs JDK 25; Gradle downloads Minecraft and NeoForge.
```
./gradlew build          # compiles everything and runs the unit tests
```
Tests that need a mod jar **skip** when it is missing, so a clean clone builds and passes. This is what CI runs on every push and pull request.

## Testing with real mods
Put the 1.12.2 mod jars you own in the project root under their original file names (the supported list and versions are in [docs/release/MODS.md](docs/release/MODS.md)). Then:
```
./gradlew test                  # now also links every mod class against the bridge
tools/scripts/smoke.sh          # headless server with all mods; every mod step and report section must be "ok" (~5 min)
tools/scripts/multiplayer.sh    # a real client joins a dedicated server; needs a display (e.g. Xvfb) (~15 min)
```
Run only one Gradle/smoke/multiplayer job at a time: they share the run directories and need several GB of RAM.

## Sending a change
1. Fork, branch from `main`, keep the change focused.
2. Add or extend a check that proves it: a unit test, a smoke assertion, or a multiplayer check.
3. `./gradlew build` passes; with jars, say which smoke/multiplayer runs you did in the pull request.
4. Bug reports and mod requests: use the issue templates.

## Where things are
- `core/`: rewrites the mods' references to Minecraft and Forge, and patches what Java 25 removed
- `facade/`: the rebuilt 1.12.2 Minecraft/Forge API
- `backend/`: the NeoForge mod that connects blocks, items, windows, recipes, mobs and JEI to the modern game
- `backend-loader/`: finds the 1.12.2 jars and starts their mods
- `tools/analyser/`: static analyser of the mods' API use; `tools/stubgen/`: writes facade stubs from it (`--merge` extends existing files); `tools/forgepatch/`, `tools/vanilladump/`: reference data
- `tools/scripts/`: `smoke.sh`, `multiplayer.sh`, `showcase.sh`; `jar_guard.py` (pre-commit: no mod jars), `tsv_guard.py`
- `facade/placeholders.txt`: 1.12.2 methods that only report the call and return nothing; the build adds them to the compiled facade. To implement one, write it in the source and delete its line
- `reports/phase0/`: generated analysis of the first mods' API use (SRG names only), the input of `stubgen`
- `docs/release/`: the player docs; `docs/research/`: how NeoForge's loader finds mods
- `.cache/`, `out/` (git-ignored): 1.12.2 reference jars and mappings; full analyser detail

In the code the project is called the bridge (mod ID `legacybridge`), and a `shortcut:` comment marks a known limit.

A fix should help every mod. `ModNamesTest` fails the build when shipped code names a single mod outside its list of allowed places; if it really has to, add the place there with the reason.

## Re-running the analysis (for a new mod)
```
java tools/analyser/src/legacybridge/analyser/Analyser.java --mods . --cache .cache \
     --rules tools/analyser/rules.tsv --out out/analysis --report reports/<name>
./gradlew :tools:stubgen:run --args="--cache .cache --surface reports/<name>/api-surface.tsv --out facade/src/main/java --merge facade/build/classes/java/main"
```
`.cache/` needs `mc-1.12.2-client.jar` and `mc-1.12.2-server.jar` (Mojang's version manifest), `forge-universal.jar` (Forge 1.12.2-14.23.5.2860), `config/joined.tsrg` (`mcp_config-1.12.2.zip`), `mcp/{methods,fields}.csv` (`mcp_stable-39-1.12.zip`), `lwjgl-2.9.4.jar` and `soundsystem-20120107.jar` (libraries.minecraft.net), then `./gradlew :tools:forgepatch:run`.
After a merge, check that no generated stub hides real code in a supertype before running the smoke test.
