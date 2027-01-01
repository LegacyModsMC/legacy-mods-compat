package legacybridge.backend;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.stream.StreamSupport;
import java.util.stream.Stream;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.world.DimensionType;
import legacybridge.v1122.net.minecraftforge.common.DimensionManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.BiomeResolver;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.jspecify.annotations.Nullable;
import java.nio.file.Files;
import java.util.HashSet;

/**
 * Mods' own dimensions (D22): each 1.12.2 dimension a mod registered becomes a data-pack dimension {@code legacybridge:<name>},
 * whose chunks the mod's own IChunkGenerator makes ({@link Generator}) and whose biomes its own BiomeProvider picks ({@link Biomes}).
 */
final class LegacyDimensions {
    private LegacyDimensions() {}

    /** The dimension's key: legacybridge:<the 1.12.2 name, made a valid path>. */
    static ResourceKey<Level> keyOf(DimensionType t) {
        return ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath("legacybridge", t.func_186065_b().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_")));
    }

    /** The dimensions the data pack declares (registered before the server started): the game makes their levels itself. */
    private static final Set<Integer> PACKED = ConcurrentHashMap.newKeySet();

    /** A dimension's level key: the packed ones by their type's name, one registered while playing by that and its number (many can share a type). */
    static ResourceKey<Level> keyOf(int id, DimensionType t) {
        return PACKED.contains(id) ? keyOf(t) : ResourceKey.create(Registries.DIMENSION, keyOf(t).identifier().withSuffix("/" + id));
    }

    /** The legacy id of a mod dimension's level; null for any other level. */
    static @Nullable Integer idOf(ResourceKey<Level> key) {
        if (!key.identifier().getNamespace().equals("legacybridge")) return null;
        for (var e : DimensionManager.legacyBridgeModDimensions().entrySet()) if (keyOf(e.getKey(), e.getValue()).equals(key)) return e.getKey();
        return null;
    }

    /** The 1.12.2 dimension number of any level; 0 for one 1.12.2 has no number for. */
    static int numberOf(ResourceKey<Level> key) {
        Integer own = idOf(key);
        return own != null ? own : key == Level.NETHER ? -1 : key == Level.END ? 1 : 0;
    }

    static @Nullable ServerLevel level(int id) {
        var server = ServerLifecycleHooks.getCurrentServer();
        var type = DimensionManager.legacyBridgeModDimensions().get(id);
        return server == null || type == null ? null : server.getLevel(keyOf(id, type));
    }

    /** The server's levels. One of a mod dimension that isn't loaded is made when asked for, whoever asks: a book, a player who logged out there, a command. */
    private static final class Levels extends LinkedHashMap<ResourceKey<Level>, ServerLevel> {
        private final MinecraftServer server;

        Levels(MinecraftServer server, Map<ResourceKey<Level>, ServerLevel> levels) { super(levels); this.server = server; }

        @Override public ServerLevel get(Object key) {
            var level = super.get(key);
            if (level != null || !(key instanceof ResourceKey<?> k) || !k.isFor(Registries.DIMENSION) || !server.isSameThread() || !server.isRunning()) return level;
            @SuppressWarnings("unchecked") Integer id = idOf((ResourceKey<Level>) k);
            return id == null ? null : create(server, id);
        }
    }

    /** The server has started: mod dimensions are loaded when asked for from now on. Each is loaded once now, as 1.12.2 did, for the chunks mods keep loaded in it. */
    static void started(MinecraftServer server) {
        FOLDERS.clear(); // another world's
        try {
            setLevels(server, new Levels(server, levels(server)));
        } catch (ReflectiveOperationException e) {
            LegacyBridgeMod.LOG.error("legacy dimensions: the server's levels can't be reached, none can be made while it runs", e);
            return;
        }
        for (int id : DimensionManager.legacyBridgeModDimensions().keySet()) {
            var level = level(id);
            if (level != null && empty(level)) unload(level);
        }
        listWorlds(server);
    }

    /** Levels that had a chunk loaded. */
    static final Set<ServerLevel> USED = java.util.Collections.newSetFromMap(new com.google.common.collect.MapMaker().weakKeys().makeMap());

    /** 1.12.2 unloaded a dimension once nothing was loaded in it any more (one never used stays: Mystcraft keeps an empty one to measure). Asked every 5 seconds. */
    static void unloadEmpty(MinecraftServer server) {
        for (var level : List.copyOf(USED)) {
            if (level.getServer() != server || idOf(level.dimension()) == null || level.getChunkSource().getLoadedChunksCount() > 0) continue;
            level.getChunkSource().tick(() -> true, false); // a busy server never finds the time to finish this level's last small jobs
            if (!empty(level)) continue;
            USED.remove(level);
            unload(level);
        }
    }

    /** A dimension made while playing with no player, no chunk and nothing asking for one. shortcut: the data pack's own (the Aether) stay loaded, the game makes those once */
    private static boolean empty(ServerLevel level) {
        Integer id = idOf(level.dimension());
        return id != null && !PACKED.contains(id) && !DimensionManager.getProviderType(id).shouldLoadSpawn() && level.players().isEmpty() && !level.getChunkSource().chunkMap.hasWork();
    }

    /** The 1.12.2 save folder of each dimension unloaded in this session: a mod deletes it to use the number again (Mystcraft's recycled Ages). */
    private static final Map<ResourceKey<Level>, Path> FOLDERS = new java.util.HashMap<>();

    private static void unload(ServerLevel level) {
        var server = level.getServer();
        var key = level.dimension();
        var world = LegacyWorlds.get(level);
        try {
            level.save(null, true, false);
            var name = world.field_73011_w.getSaveFolder();
            if (name != null) FOLDERS.put(key, Files.createDirectories(server.getWorldPath(LevelResource.ROOT).resolve(name)));
            level.close();
            try {
                NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level)); // as the stopping server: after closing
                legacybridge.v1122.net.minecraft.world.storage.MapStorage.close(world.getPerWorldStorage());
            } finally { // a closed level must not tick again
                var levels = new Levels(server, levels(server));
                levels.remove(key);
                setLevels(server, levels);
            }
            listWorlds(server);
            LegacyBridgeMod.LOG.info("legacy dimension {} unloaded: nobody there", key.identifier());
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy dimension {} could not be unloaded", key.identifier(), e);
        }
    }

    /** A mod deleted the dimension's 1.12.2 folder to start it afresh: what the game saved for it is put aside, or the new one would have the old land. */
    private static void startAfresh(MinecraftServer server, ResourceKey<Level> key) throws IOException, ReflectiveOperationException {
        var folder = FOLDERS.remove(key);
        if (folder == null || Files.exists(folder)) return;
        var old = ((LevelStorageSource.LevelStorageAccess) field("storageSource").get(server)).getDimensionPath(key);
        for (var saved : List.of(old, NeoForgeWorldAccess.legacyDataDir(server, key)))
            if (Files.exists(saved)) Files.move(saved, saved.resolveSibling(saved.getFileName() + ".old-" + System.currentTimeMillis()));
        LegacyBridgeMod.LOG.info("legacy dimension {}: its mod uses the number again, the old land is kept beside it as .old", key.identifier());
    }

    /** Levels being made: the mod's provider may ask for its own world while it is built. */
    private static final Set<Integer> MAKING = new HashSet<>();

    /**
     * The level of a dimension a mod registered while the server runs (1.12.2's ages): made as the server makes its own at startup,
     * from the dimension type the data pack already declares, so a client needs nothing new. The mod registers them again after a
     * restart, and their chunks are still in the world folder.
     */
    private static @Nullable ServerLevel create(MinecraftServer server, int id) {
        var type = DimensionManager.legacyBridgeModDimensions().get(id);
        if (type == null || PACKED.contains(id) || !MAKING.add(id)) return null;
        var key = keyOf(id, type);
        try {
            startAfresh(server, key);
            var registries = server.registryAccess();
            var types = registries.lookupOrThrow(Registries.DIMENSION_TYPE);
            // shortcut: a type a mod registers only while playing (Mystcraft's profiling one) is not in the data pack: the overworld's sky and height
            var dimensionType = types.get(ResourceKey.create(Registries.DIMENSION_TYPE, keyOf(type).identifier())).orElseGet(() -> types.getOrThrow(net.minecraft.world.level.dimension.BuiltinDimensionTypes.OVERWORLD));
            var biomes = HolderSet.direct(List.copyOf(registries.lookupOrThrow(Registries.BIOME).listElements().toList())); // the mod's provider may pick any
            var stem = new LevelStem(dimensionType, new Generator(new Biomes(id, biomes), id));
            var data = server.getWorldData();
            var level = new ServerLevel(server, (Executor) field("executor").get(server), (LevelStorageSource.LevelStorageAccess) field("storageSource").get(server),
                    new DerivedLevelData(data, data.overworldData()), key, stem, data.isDebugWorld(),
                    BiomeManager.obfuscateSeed(server.getWorldGenSettings().options().seed()), List.of(), false);
            // a new map, not a put: this can run inside the server's own loop over the levels (a player using a book)
            var levels = new Levels(server, levels(server));
            levels.put(key, level);
            setLevels(server, levels);
            level.getWorldBorder().setAbsoluteMaxSize(server.getAbsoluteMaxWorldSize());
            server.getPlayerList().addWorldborderListener(level);
            NeoForge.EVENT_BUS.post(new LevelEvent.Load(level));
            var tickets = level.getDataStorage().get(net.minecraft.world.level.TicketStorage.TYPE); // chunks kept loaded, as the server does for its own levels
            if (tickets != null) {
                tickets.activateAllDeactivatedTickets();
                net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.activateAllDeactivatedTickets(level, tickets);
            }
            listWorlds(server);
            LegacyBridgeMod.LOG.info("legacy dimension {} ({}) made while the server runs", id, key.identifier());
            return level;
        } catch (IOException | ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy dimension {} ({}): the level could not be made", id, key.identifier(), e);
            return null;
        } finally {
            MAKING.remove(id);
        }
    }

    @SuppressWarnings("unchecked") private static Map<ResourceKey<Level>, ServerLevel> levels(MinecraftServer server) throws ReflectiveOperationException {
        return (Map<ResourceKey<Level>, ServerLevel>) field("levels").get(server);
    }

    private static void setLevels(MinecraftServer server, Levels levels) throws ReflectiveOperationException { field("levels").set(server, levels); }

    private static java.lang.reflect.Field field(String name) throws NoSuchFieldException {
        var f = MinecraftServer.class.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    /** 1.12.2's MinecraftServer.worlds (the Aether's sun altar sets the time on each). */
    static void listWorlds(MinecraftServer server) {
        BridgedWorld.server().field_71305_c = StreamSupport.stream(server.getAllLevels().spliterator(), false)
                .map(l -> (legacybridge.v1122.net.minecraft.world.WorldServer) LegacyWorlds.get(l)).toArray(legacybridge.v1122.net.minecraft.world.WorldServer[]::new);
    }

    static void register(RegisterEvent event) {
        event.register(Registries.CHUNK_GENERATOR, Identifier.fromNamespaceAndPath("legacybridge", "legacy"), () -> Generator.CODEC);
        event.register(Registries.BIOME_SOURCE, Identifier.fromNamespaceAndPath("legacybridge", "legacy"), () -> Biomes.CODEC);
    }

    /** Writes a dimension type and a dimension per mod dimension; returns what was written, for the pack's version. */
    static String write(Path dir) throws IOException {
        StringBuilder all = new StringBuilder();
        PACKED.clear();
        Set<DimensionType> typed = new HashSet<>();
        for (var e : DimensionManager.legacyBridgeModDimensions().entrySet()) {
            var key = keyOf(e.getValue()).identifier();
            JsonArray modBiomes = new JsonArray();
            biomesFor(e.getValue()).forEach(modBiomes::add);
            if (modBiomes.isEmpty()) { LegacyBridgeMod.LOG.warn("legacy dimension {} ({}): no mod biome to give it, skipped", e.getKey(), key); continue; }
            JsonObject type = writeType(dir, key, e.getValue());
            typed.add(e.getValue());
            PACKED.add(e.getKey());

            JsonObject biomes = new JsonObject();
            biomes.addProperty("type", "legacybridge:legacy");
            biomes.addProperty("dimension", e.getKey());
            biomes.add("biomes", modBiomes);
            JsonObject gen = new JsonObject();
            gen.addProperty("type", "legacybridge:legacy");
            gen.addProperty("dimension", e.getKey());
            gen.add("biome_source", biomes);
            JsonObject stem = new JsonObject();
            stem.addProperty("type", key.toString());
            stem.add("generator", gen);
            LegacyClientAssets.write(dir.resolve("data/legacybridge/dimension/" + key.getPath() + ".json"), stem);
            all.append(key).append(type).append(stem);
            LegacyBridgeMod.LOG.info("legacy dimension {} ({}) written as {}", e.getKey(), e.getValue().func_186065_b(), key);
        }
        // a type a mod registered with no dimension yet: its dimensions come while playing, and the type has to be there already
        for (DimensionType t : DimensionType.values()) {
            if (t.legacyBridgeProviderClass() == null || typed.contains(t)) continue;
            var key = keyOf(t).identifier();
            all.append(key).append(writeType(dir, key, t));
        }
        return all.toString();
    }

    private static JsonObject writeType(Path dir, Identifier key, DimensionType mod) throws IOException {
        JsonObject type = new JsonObject();
        type.addProperty("has_skylight", true);
        type.addProperty("has_ceiling", false);
        type.addProperty("has_ender_dragon_fight", false);
        type.addProperty("coordinate_scale", 1.0);
        type.addProperty("min_y", 0);      // 1.12.2's world: y 0-255, so the mod's heights map 1:1
        type.addProperty("height", 256);
        type.addProperty("logical_height", 256);
        type.addProperty("infiniburn", "#minecraft:infiniburn_overworld");
        type.addProperty("ambient_light", 0.0F);
        sky(dir, key, mod, type);
        type.addProperty("monster_spawn_block_light_limit", 0);
        JsonObject light = new JsonObject();
        light.addProperty("type", "minecraft:uniform");
        light.addProperty("min_inclusive", 0);
        light.addProperty("max_inclusive", 7);
        type.add("monster_spawn_light_level", light);
        LegacyClientAssets.write(dir.resolve("data/legacybridge/dimension_type/" + key.getPath() + ".json"), type);
        return type;
    }

    /**
     * The mod provider's own sky (1.12.2 asked it each frame): fog colour and cloud height at noon, and its own world clock
     * ({@link #tick}) so its calculateCelestialAngle (the Aether's eternal day) moves the sun, not the overworld's time.
     */
    private static void sky(Path dir, Identifier key, DimensionType mod, JsonObject type) throws IOException {
        JsonObject attributes = new JsonObject();
        attributes.addProperty("minecraft:visual/cloud_color", "#ccffffff");
        attributes.addProperty("minecraft:visual/ambient_light_color", "#0a0a0a");
        attributes.addProperty("minecraft:visual/fog_color", "#c0d8ff");
        attributes.addProperty("minecraft:visual/sky_color", "#78a7ff"); // the plains sky (without it the sky is black); shortcut: not the mod biome's temperature
        attributes.addProperty("minecraft:visual/cloud_height", 192.33F);
        try {
            var make = mod.legacyBridgeProviderClass().getDeclaredConstructor();
            make.setAccessible(true);
            var provider = (legacybridge.v1122.net.minecraft.world.WorldProvider) make.newInstance();
            if (overrides(provider, "func_76562_b")) {
                var c = provider.func_76562_b(0F, 1F);
                if (c != null) attributes.addProperty("minecraft:visual/fog_color", "#%02x%02x%02x".formatted(channel(c.field_72450_a), channel(c.field_72448_b), channel(c.field_72449_c)));
            }
            if (!provider.func_76561_g() && !overrides(provider, "getSkyRenderer")) { // isSkyColored: no sky of its own, so no sun, moon or stars, just the fog all round
                type.addProperty("skybox", "none");
                attributes.add("minecraft:visual/sky_color", attributes.get("minecraft:visual/fog_color"));
            }
            if (overrides(provider, "func_76571_f")) attributes.addProperty("minecraft:visual/cloud_height", provider.func_76571_f());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError x) {
            LegacyBridgeMod.LOG.warn("legacy dimension {}: the provider's sky can't be read before a world exists, using the overworld's", key, x);
        }
        type.add("attributes", attributes);

        JsonArray timelines = new JsonArray();
        timelines.add("#minecraft:universal");
        for (String name : new String[] {"day", "moon"}) {
            JsonObject t;
            try (var in = Level.class.getResourceAsStream("/data/minecraft/timeline/" + name + ".json")) {
                if (in == null) throw new IOException("the game's " + name + " timeline is missing");
                t = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            }
            t.addProperty("clock", key.toString());
            t.remove("time_markers");
            if (type.has("skybox")) t.getAsJsonObject("tracks").keySet().removeAll(Set.of("minecraft:visual/fog_color", "minecraft:visual/sky_color", "minecraft:visual/sunrise_sunset_color")); // the same at any hour
            LegacyClientAssets.write(dir.resolve("data/legacybridge/timeline/" + key.getPath() + "_" + name + ".json"), t);
            timelines.add(key + "_" + name);
        }
        JsonObject tag = new JsonObject();
        tag.add("values", timelines);
        LegacyClientAssets.write(dir.resolve("data/legacybridge/tags/timeline/in_" + key.getPath() + ".json"), tag);
        LegacyClientAssets.write(dir.resolve("data/legacybridge/world_clock/" + key.getPath() + ".json"), new JsonObject());
        type.addProperty("default_clock", key.toString());
        type.addProperty("timelines", "#legacybridge:in_" + key.getPath());
    }

    private static int channel(double v) { return Math.clamp((int) (v * 255), 0, 255); }

    static boolean overrides(Object provider, String method) {
        return legacybridge.facade.Overrides.has(provider.getClass(), legacybridge.v1122.net.minecraft.world.WorldProvider.class, method);
    }

    /** 1.12.2's celestial angle for each tick of a day. */
    private static final float[] ANGLES = new float[24000];
    static {
        for (int i = 0; i < 24000; i++) {
            float f = i / 24000F - 0.25F;
            if (f < 0) f++;
            float eased = 1F - (float) ((Math.cos(f * Math.PI) + 1) / 2);
            ANGLES[i] = f + (eased - f) / 3F;
        }
    }

    /** The day time whose 1.12.2 celestial angle is nearest to {@code angle}. */
    static int timeOfAngle(float angle) {
        int best = 6000;
        float bestOff = 2F;
        for (int i = 0; i < 24000; i++) {
            float off = Math.abs(ANGLES[i] - angle);
            off = Math.min(off, 1F - off);
            if (off < bestOff) { bestOff = off; best = i; }
        }
        return best;
    }

    private static final Map<ServerLevel, long[]> CLOCKS = new java.util.WeakHashMap<>(); // {angle bits, wanted day time}

    /** Each tick of a mod dimension: the provider's own tick (1.12.2's onWorldUpdateEntities), then its clock shows its celestial angle. */
    static void tick(ServerLevel level) {
        if (idOf(level.dimension()) == null) return;
        var provider = LegacyWorlds.get(level).field_73011_w;
        if (!level.players().isEmpty()) LegacyChunkEffects.tick(level, provider);
        var clock = level.dimensionType().defaultClock().orElse(null);
        if (clock == null) return;
        try {
            provider.func_186059_r();
            // shortcut: dimensions made while playing share their type's one sky clock, set by whichever has players (two at once make it jump)
            Integer id = idOf(level.dimension());
            if (!PACKED.contains(id) && level.players().isEmpty()) return;
            long shared = level.getOverworldClockTime(); // 1.12.2's dimensions all read the overworld's time
            boolean own = overrides(provider, "func_76563_a");
            float angle = own ? provider.func_76563_a(shared, 0F) : 0F;
            var manager = level.getServer().clockManager();
            var now = manager.getInstance(clock);
            var last = CLOCKS.computeIfAbsent(level, l -> new long[] {-1, 0});
            boolean still = own && last[0] == Float.floatToIntBits(angle);
            if (own && !still) { last[0] = Float.floatToIntBits(angle); last[1] = timeOfAngle(angle); }
            long wanted = own ? last[1] : Math.floorMod(shared, 24000L);
            long off = Math.abs(Math.floorMod(now.totalTicks(), 24000L) - wanted);
            off = Math.min(off, 24000 - off);
            if (now.isPaused() != still) manager.setPaused(clock, still);
            if (still ? off != 0 : off > 20) manager.setTotalTicks(clock, shared - Math.floorMod(shared, 24000L) + wanted);
        } catch (RuntimeException | LinkageError x) {
            if (CLOCKS.putIfAbsent(level, new long[] {-1, 0}) == null) LegacyBridgeMod.LOG.error("legacy dimension {}: the mod's sky tick failed", level.dimension().identifier(), x);
        }
    }

    /** 1.12.2's onWorldSave: a mod's provider keeps its own data (the Aether's eternal day). */
    static void save(net.minecraft.world.level.LevelAccessor level) {
        if (!(level instanceof ServerLevel sl) || idOf(sl.dimension()) == null) return;
        try { LegacyWorlds.get(sl).field_73011_w.func_186057_q(); }
        catch (RuntimeException | LinkageError x) { LegacyBridgeMod.LOG.error("legacy dimension {}: the mod's provider could not save", sl.dimension().identifier(), x); }
    }

    /** The mod biomes a mod dimension can have: those from the same mod jar as its world provider (all mod biomes if none is). */
    static List<String> biomesFor(DimensionType t) {
        List<String> own = new java.util.ArrayList<>(), any = new java.util.ArrayList<>();
        var module = t.legacyBridgeProviderClass().getModule();
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BIOMES.getValuesCollection()) {
            if (!(o instanceof legacybridge.v1122.net.minecraft.world.biome.Biome b) || b instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome || b.legacyBridgeProperties() == null) continue;
            any.add(b.getRegistryName().toString());
            if (b.getClass().getModule() == module) own.add(b.getRegistryName().toString());
        }
        return own.isEmpty() ? any : own;
    }

    private static boolean ownBiomes(DimensionType t) {
        var module = t.legacyBridgeProviderClass().getModule();
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BIOMES.getValuesCollection())
            if (o instanceof legacybridge.v1122.net.minecraft.world.biome.Biome b && !(b instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome) && b.legacyBridgeProperties() != null && b.getClass().getModule() == module) return true;
        return false;
    }

    /** Mod biomes that belong to a mod dimension (they are not overworld biomes). */
    static Set<String> dimensionBiomes() {
        Set<String> out = new HashSet<>();
        for (var t : DimensionManager.legacyBridgeModDimensions().values()) {
            if (ownBiomes(t)) out.addAll(biomesFor(t)); // the all-mod-biomes fallback leaves them overworld biomes
        }
        return out;
    }

    /** The bridged world of a mod dimension, once its level exists; null before (or off a server). */
    static @Nullable BridgedWorld world(int id) {
        var level = level(id);
        return level == null ? null : LegacyWorlds.get(level);
    }

    /** The mod's biome provider picks each column's biome (one per 4x4 column, as the game asks); any biome not in the list reads as the first. */
    static final class Biomes extends BiomeSource {
        static final MapCodec<Biomes> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.fieldOf("dimension").forGetter(b -> b.dimension),
                RegistryCodecs.holderSet(Registries.BIOME, true).fieldOf("biomes").forGetter(b -> b.biomes)).apply(i, i.stable(Biomes::new)));

        private final int dimension;
        private final HolderSet<Biome> biomes;
        private final Map<String, Holder<Biome>> byId = new ConcurrentHashMap<>();
        // shortcut: emptied when full (64x64 chunks), not oldest first; use an LRU if exploring far shows up in a profile.
        private final Map<Long, Holder<Biome>> cache = new ConcurrentHashMap<>();
        private volatile boolean failedOnce;

        Biomes(int dimension, HolderSet<Biome> biomes) {
            this.dimension = dimension;
            this.biomes = biomes;
            for (var h : biomes) h.unwrapKey().ifPresent(k -> byId.put(k.identifier().toString(), h));
        }

        @Override protected MapCodec<? extends BiomeSource> codec() { return CODEC; }
        @Override protected Stream<Holder<Biome>> collectPossibleBiomes() { return biomes.stream(); }
        @Override public BiomeResolver createResolver(Climate.Sampler sampler) { return this::biome; }

        private Holder<Biome> biome(int qx, int qy, int qz) {
            long k = it.unimi.dsi.fastutil.HashCommon.mix(((long) qx << 32) ^ (qz & 0xFFFFFFFFL)); // mixed: Long's own hash puts whole diagonals in one bucket
            var hit = cache.get(k);
            if (hit != null) return hit;
            Holder<Biome> h = biomes.get(0);
            var w = world(dimension);
            if (w != null) {
                var provider = w.func_72959_q();
                legacybridge.v1122.net.minecraft.world.biome.Biome b = null;
                synchronized (provider) { // 1.12.2 biome providers (gen layers, caches) are single threaded
                    try { b = provider.func_180631_a(new legacybridge.v1122.net.minecraft.util.math.BlockPos((qx << 2) + 2, 64, (qz << 2) + 2)); }
                    catch (RuntimeException | LinkageError e) { if (!failedOnce) { failedOnce = true; LegacyBridgeMod.LOG.error("legacy dimension {}: biome provider failed (logged once; the first biome is used)", dimension, e); } }
                }
                if (b != null && b.getRegistryName() != null) h = byId.getOrDefault(b.getRegistryName().toString(), h);
                if (cache.size() >= 65_536) cache.clear();
                cache.put(k, h);
            }
            return h;
        }
    }

    /** Runs the mod's own IChunkGenerator.generateChunk for each new chunk and copies its blocks in; the mod's populate runs later (D18). */
    static final class Generator extends ChunkGenerator {
        static final MapCodec<Generator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource),
                Codec.INT.fieldOf("dimension").forGetter(g -> g.dimension)).apply(i, i.stable(Generator::new)));

        final int dimension;
        private final Map<Long, BlockState> states = new ConcurrentHashMap<>();

        Generator(BiomeSource biomes, int dimension) {
            super(biomes);
            this.dimension = dimension;
        }

        @Override protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }

        /** No structures of the game's own: 1.12.2 mod dimensions had only what the mod generates (and placing 128 strongholds asks the mod for 28,800 chunks of biomes). */
        @Override public net.minecraft.world.level.chunk.ChunkGeneratorStructureState createState(net.minecraft.core.HolderLookup<net.minecraft.world.level.levelgen.structure.StructureSet> sets, RandomState randomState, long seed) {
            return net.minecraft.world.level.chunk.ChunkGeneratorStructureState.createForFlat(randomState, seed, getOrigin(randomState), biomeSource, Stream.empty());
        }

        /** The task queue the server thread runs while it waits for a chunk (private in ServerChunkCache). */
        private static Executor chunkTasks(ServerLevel level) {
            try {
                var f = net.minecraft.server.level.ServerChunkCache.class.getDeclaredField("mainThreadProcessor");
                f.setAccessible(true);
                return (Executor) f.get(level.getChunkSource());
            } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
        }

        @Override
        public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess chunk, Blender blender, RandomState randomState, StructureManager structureManager,
                BiomeManager biomeManager, @Nullable WorldGenRegion carverBiomeRegion, Set<Holder<Biome>> possibleBiomes) {
            var w = world(dimension);
            var gen = w == null ? null : w.legacyBridgeChunkGenerator();
            if (gen == null) return CompletableFuture.completedFuture(chunk);
            var pos = chunk.getPos();
            legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer;
            try { // 1.12.2 generators share noise buffers and their Random
                primer = legacybridge.facade.world.GeneratorRuns.offThread(w.legacyBridgeGeneratorLock, chunkTasks(level(dimension)),
                        () -> gen.func_185932_a(pos.x(), pos.z()).legacyBridgePrimer());
            } catch (java.util.concurrent.CompletionException e) {
                LegacyBridgeMod.LOG.error("legacy dimension {}: the mod's chunk generator failed at chunk {},{}", dimension, pos.x(), pos.z(), e.getCause());
                return CompletableFuture.completedFuture(chunk);
            }
            if (primer == null) return CompletableFuture.completedFuture(chunk);
            var air = legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a;
            var oceanFloor = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.OCEAN_FLOOR_WG);
            var worldSurface = chunk.getOrCreateHeightmapUnprimed(Heightmap.Types.WORLD_SURFACE_WG);
            var p = new BlockPos.MutableBlockPos();
            int top = Math.min(256, chunk.getMaxY() + 1);
            for (int y = Math.max(0, chunk.getMinY()); y < top; y++)
                for (int x = 0; x < 16; x++)
                    for (int z = 0; z < 16; z++) {
                        var ls = primer.legacyBridgeState(x, y, z); // null: never set (air)
                        if (ls == null) continue;
                        var lb = ls.func_177230_c();
                        if (lb == air) continue;
                        int meta;
                        try { meta = lb.func_176201_c(ls); } catch (RuntimeException e) { meta = 0; }
                        BlockState s = modern(lb, meta);
                        if (s == null || s.isAir()) continue;
                        chunk.setBlockState(p.set(x, y, z), s);
                        oceanFloor.update(x, y, z, s);
                        worldSurface.update(x, y, z, s);
                    }
            Heightmap.primeHeightmaps(chunk, java.util.EnumSet.allOf(Heightmap.Types.class)); // the final ones too: spawning, rain and mob AI read them (they read y 0 over every island)
            return CompletableFuture.completedFuture(chunk);
        }

        private static final BlockState NONE = net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        private BlockState modern(legacybridge.v1122.net.minecraft.block.Block lb, int meta) {
            long k = ((long) System.identityHashCode(lb) << 4) | (meta & 15);
            var s = states.get(k);
            if (s == null) {
                s = NeoForgeWorldAccess.modernState(lb, meta);
                if (s == null) s = NONE;
                states.put(k, s);
            }
            return s;
        }

        // shortcut: no mod mobs at chunk generation (1.12.2's performWorldGenSpawning); LegacySpawner spawns them over time.
        @Override public void spawnOriginalMobs(WorldGenRegion region) {}
        @Override public int getGenDepth() { return 256; }
        @Override public int getSeaLevel() { return 0; }
        @Override public int getMinY() { return 0; }
        // shortcut: no height estimate before a chunk exists (structures, spawn search ask); the mod's generator gives no cheap one.
        @Override public int getBaseHeight(int x, int z, Heightmap.Types type, LevelHeightAccessor heightAccessor, RandomState randomState) { return 0; }
        @Override public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor heightAccessor, RandomState randomState) { return new NoiseColumn(0, new BlockState[0]); }
        @Override public void addDebugScreenInfo(List<String> result, RandomState randomState, BlockPos feetPos, SamplerContext samplerContext) { result.add("Legacy dimension " + dimension); }
    }
}
