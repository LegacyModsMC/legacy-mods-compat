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
- `core/`: relocates mod classes and patches Java 25 removals.
- `facade/`: the rebuilt 1.12.2 Minecraft/Forge API.
- `backend/`: the NeoForge mod that bridges blocks, items, windows, rendering, networking.
- `backend-loader/`: finds and constructs the legacy mods.
- `docs/release/KNOWN_ISSUES.md`: open gaps. In the code, a `shortcut:` comment marks a known limit; "(K24)" or "(D20)" in a comment is a number from our private notes.
