# NeoForge 26.3 / FancyModLoader 12.0.12: loader extension points

Researched 2026-11-03 against source:
- FML `loader-12.0.12-sources.jar` (maven.neoforged.net)
- NeoForge `26.3.x` branch (HEAD 2026-11-01)
- vanilla 26.3 server jar (`javap`)
- Sinytra Connector `26.2.x` (3.1.0-beta.4, commit b986a61; MIT)

Re-verify when bumping versions. NeoForge 26.3 is beta.

## Versions
- NeoForge **26.3.0.101** (latest at time of writing). FML **12.0.12**. ModDevGradle **2.0.148**. Java **25**.
- The MDK template is https://github.com/NeoForgeMDKs/MDK-26.3-ModDevGradle. Its wrapper uses Gradle 9.2.1; NeoForge itself builds with 9.8.1.
- **ModLauncher is gone** (no `cpw.mods` in FML 12). Startup lives in `net.neoforged.fml.startup.*`.

## Discovering mod files (`net.neoforged.neoforgespi.locating`)
- **The three plug-in interfaces:**
  - `IModFileCandidateLocator` finds candidate files.
  - `IModFileReader.read(JarContents, ModFileDiscoveryAttributes)` returns an `IModFile` or `null`.
  - `IDependencyLocator.scanMods(...)` runs after the first pass.
  - All are ordered by `getPriority()`, highest first.
- **How a plug-in jar is found:** any jar one level deep in `mods/` (or unclaimed on the classpath) with `META-INF/services/<one of those interfaces>` becomes an **early-service jar**. It's loaded in a `URLClassLoader("FML Early Services")`, *not* as a mod. Its jar-in-jar entries are still discovered, which is how the game-layer part ships.
- **Claiming 1.12.2 jars:** readers run before FML's "this is an old Forge mod" warning (`IncompatibleModReason.OLDFORGE`, triggered by `mcmod.info`). A reader with priority > 0 can therefore claim 1.12.2 jars.
- **Generated metadata:** use `IModFile.create(JarContents, ModFileInfoParser, Type, attrs)`. You can build `IModFileInfo` from a TOML string generated in memory (`new ModFileInfo(modFile, new NightConfigWrapper(config), ...)`).
- **`JarContents` can't be implemented by us.** It's `@NonExtendable`, with factories `ofPath`/`ofPaths`/`ofFilteredPaths`/`empty`. So transformed bytes can't be served from memory through it. Either write a transformed jar to disk (Connector's way), **or** keep the original jar and rewrite at class-load time with a `ClassProcessor` (our way: DECISIONS D6).

## Class transformation (`neoforgespi.transformation.ClassProcessor`)
- **The processor interface:**
  - `name()`
  - ordering: `runsBefore` / `runsAfter` / `orderingHint`
  - `handlesClass(SelectionContext(Type, boolean empty))`
  - `processClass(TransformationContext)`, which works on a mutable ASM `ClassNode` and returns `ComputeFlags`
- **Registration:** via ServiceLoader (`ClassProcessor` or `ClassProcessorProvider`). It can live in an early-service jar.
- **No per-mod-file filter.** Select classes by name or package, using a set of packages recorded at discovery.
- **Brand-new classes can be generated.** Return bytes when `empty` is true; packages that exist nowhere must be declared in `generatesPackages()` (they go into the virtual module `net.neoforged.fml.generated`).
- **Only game-layer classes are processed.** Classes on the system classpath are not.

## Class loading
- **One `TransformingClassLoader` for the game layer.** All game content (mods, game libraries, Minecraft) is a set of JPMS modules in one layer, sharing that loader.
- **Jars without `module-info` become automatic modules**, named from `Automatic-Module-Name` or the file name. Split packages between game-layer jars are fatal; Connector has a `SplitPackageMerger`.
- **Facade and legacy classes must be game-layer** (`MOD`/`GAMELIBRARY`) to see Minecraft.
- **`ClassLoadingGuardian`** logs an error if a game-content package is loaded by any other loader. So we can't use a private class loader for those packages.

## Registration timing
- **Order:** mod construction (`FMLConstructModEvent`) → `RegisterEvent` per registry (`GameData.postRegisterEvents`, then freeze) → common/client setup.
- **Vanilla 26.3 needs the ID before construction:**
  - `BlockBehaviour(Properties)` throws "Block id not set".
  - `Item(Properties)` throws "Item id not set".
  - `Properties.setId(ResourceKey)` must come first (NeoForge's `DeferredRegister` does this).
  - This supports composition (DECISIONS P2): legacy objects stay facades, and modern bridge objects are built with IDs set inside `RegisterEvent`.

## Sinytra Connector's approach (described, not copied)
- **Packaging:** an outer early-service jar holds the services and nests the game-layer mod jar (jarJar).
- **Services it registers:**
  - `ConnectorModFileReader` (priority 500) stubs Fabric jars.
  - `ConnectorLocator` (an `IDependencyLocator`) transforms whole jars ahead of time with AutoRenamingTool, writes them to `.cache/connector`, merges split packages, and adds them with synthesized metadata. It then removes the stubs by reflecting on a private pipeline field, which is fragile.
  - `ModuleLayerMigrator` moves libraries into the game layer.
  - `ClassProcessor`s handle runtime patches and generated classes.
  - An `IModLanguageLoader` provides the mod entry point.
