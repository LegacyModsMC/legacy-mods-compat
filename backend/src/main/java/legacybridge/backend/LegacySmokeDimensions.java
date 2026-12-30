package legacybridge.backend;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mod dimensions (D22), on The Aether (legacy id 4): its level exists, runs the mod's own world provider and biome provider,
 * and the mod's own chunk generator fills new chunks with its blocks; populate (dungeons, trees, ores) then runs per chunk (D18).
 * The area is forced loaded for the run. Skipped (ok) without The Aether.
 */
final class LegacySmokeDimensions {
    private LegacySmokeDimensions() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final int AETHER = 4, R = 4; // chunks -R..R-1 around 0,0: islands are sparse, so a 8x8 area
    private static ServerLevel level;
    private static Map<String, Integer> before;
    private static int ox; // the area's first chunk x: a new, never generated area each run (the smoke world is kept)

    static void start(MinecraftServer server) {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: The Aether not loaded"); return; }
        try {
            level = LegacyDimensions.level(AETHER);
            if (level == null) { fail("no level for legacy dimension " + AETHER + " (levels: " + server.levelKeys() + ")"); return; }
            RESULT.put("level", level.dimension().identifier().toString());
            var w = LegacyWorlds.get(level);
            RESULT.put("legacyId", w.field_73011_w.getDimension());
            var counter = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("smoke-dimension-run.txt");
            int run = 0;
            try { run = Integer.parseInt(java.nio.file.Files.readString(counter).trim()) + 1; } catch (java.io.IOException | NumberFormatException ignored) {}
            try { java.nio.file.Files.createDirectories(counter.getParent()); java.nio.file.Files.writeString(counter, Integer.toString(run)); } catch (java.io.IOException e) { LegacyBridgeMod.LOG.warn("smoke dimensions: couldn't save the run counter", e); }
            // some areas are nothing but sky (no island: nothing to check, and no mob has ground to spawn on): go on to the next until there is grass
            for (int next = 0; next < 6; next++) {
                ox = 64 + (run * 6 + next) * 2 * R;
                for (int x = ox; x < ox + 2 * R; x++) for (int z = -R; z < R; z++) { level.setChunkForced(x, z, true); level.getChunk(x, z); }
                before = count();
                if (before.getOrDefault("aether_legacy:aether_grass", 0) >= 500 || next == 5) break;
                for (int x = ox; x < ox + 2 * R; x++) for (int z = -R; z < R; z++) level.setChunkForced(x, z, false);
            }
            RESULT.put("area", "chunks x " + ox + ".." + (ox + 2 * R - 1) + ", z " + -R + ".." + (R - 1));
            RESULT.put("provider", w.field_73011_w.getClass().getName());
            RESULT.put("biomeProvider", String.valueOf(w.func_72959_q() == null ? null : w.func_72959_q().getClass().getName()));
            RESULT.put("blocksAtStart", top(before));
            RESULT.put("biome", level.getBiome(new BlockPos((ox << 4) + 8, 100, 8)).unwrapKey().map(k -> k.identifier().toString()).orElse("?"));
            teleport(server);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("smoke dimensions failed", e);
            fail(e.toString());
        }
    }

    static void finish() {
        if (level == null || RESULT.containsKey("status")) return;
        try {
            var after = count();
            RESULT.put("blocksAtEnd", top(after));
            int aether = after.entrySet().stream().filter(e -> e.getKey().startsWith("aether_legacy:")).mapToInt(Map.Entry::getValue).sum();
            RESULT.put("aetherBlocks", aether);
            spawn();
            String unlike = reads(level.getServer().overworld());
            if (unlike != null) { fail(unlike); return; }
            String why = !"com.gildedgames.the_aether.world.AetherWorldProvider".equals(RESULT.get("provider")) ? "not the mod's world provider"
                    : !Integer.valueOf(AETHER).equals(RESULT.get("legacyId")) ? "legacy id wrong"
                    : !level.getChunkSource().getGeneratorState().possibleStructureSets().isEmpty() ? "the game's own structures would be placed in a mod dimension"
                    : aether < 1000 ? "too few Aether blocks generated (" + aether + ")"
                    : !String.valueOf(RESULT.get("biome")).startsWith("aether_legacy:") ? "biome not the Aether's"
                    : !"ok".equals(SPAWN.get("status")) ? "natural spawn: " + SPAWN.get("status")
                    : TELEPORT.get("status") != null && !"ok".equals(TELEPORT.get("status")) ? "teleport: " + TELEPORT.get("status")
                    : null;
            if (why == null) why = cockatrice();
            if (why == null) why = savedSky();
            RESULT.put("status", why == null ? "ok" : why);
            for (int x = ox; x < ox + 2 * R; x++) for (int z = -R; z < R; z++) level.setChunkForced(x, z, false);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("smoke dimensions failed", e);
            fail(e.toString());
        }
    }

    /** 1.12.2's world save: what the mod's provider keeps of its sky (the Aether's eternal day and its hour) reaches the disk. */
    private static String savedSky() {
        try {
            var provider = LegacyWorlds.get(level).field_73011_w;
            var manager = provider.getClass().getMethod("getEternalDayManager").invoke(provider);
            var time = manager.getClass().getMethod("setTime", long.class);
            long was = (Long) manager.getClass().getMethod("getTime").invoke(manager), now = was == 12345L ? 12346L : 12345L;
            time.invoke(manager, now);
            LegacyDimensions.save(level);
            time.invoke(manager, was);
            var file = level.getServer().getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT).resolve("data").resolve("legacybridge").resolve("dimension_" + AETHER + ".dat");
            try (var in = java.nio.file.Files.newInputStream(file)) {
                long saved = legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74796_a(in).func_74775_l("EternalDay").func_74763_f("Time");
                RESULT.put("savedSkyTime", saved);
                return saved == now ? null : "the saved sky time is " + saved + ", not " + now;
            }
        } catch (ReflectiveOperationException | java.io.IOException e) { return "sky data not saved: " + e; }
    }

    /**
     * The bridge's block reads (a cached chunk) answer exactly what the game answers: build limits, empty sections, chunks not loaded yet,
     * both dimensions in turn, right after a block change, and air (without loading) for an unbuilt chunk while a mod generates. Also their speed.
     */
    private static String reads(ServerLevel over) {
        var bridged = new NeoForgeWorldAccess[] {new NeoForgeWorldAccess(level), new NeoForgeWorldAccess(over)};
        var levels = new ServerLevel[] {level, over};
        int n = 0;
        var random = new java.util.Random(1);
        for (int i = 0; i < 4000; i++) {
            int d = i / 3 % 2; // three reads in one level, then the other: hits and misses
            int x = (ox << 4) + (i / 40 % 6) * 16 + random.nextInt(16), z = random.nextInt(32) - 16;
            for (int y : new int[] {-70, -65, -64, -63, -1, 0, 1, 63, 64, 100, 200, 254, 255, 256, 318, 319, 320, 330, random.nextInt(256)}) {
                var fast = bridged[d].state(x, y, z);
                var plain = levels[d].getBlockState(new BlockPos(x, y, z));
                if (plain.isAir() && bridged[d].blockState(x, y, z) != legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P()) return "air at " + x + "," + y + "," + z + " is not legacy air";
                if (fast != plain) return "read at " + x + "," + y + "," + z + " in " + levels[d].dimension().identifier() + " gave " + fast + ", the game has " + plain;
                n++;
            }
        }
        var at = new BlockPos((ox << 4) + 2, 250, 2);
        var keep = over.getBlockState(at);
        over.setBlock(at, net.minecraft.world.level.block.Blocks.STONE_STAIRS.defaultBlockState(), 2);
        try { bridged[1].blockState(at.getX(), 250, at.getZ()); }
        catch (RuntimeException e) { return "legacy code can't read vanilla stairs: " + e.getMessage(); }
        finally { over.setBlock(at, keep, 2); }
        for (int d = 0; d < 2; d++) {
            var far = new BlockPos((ox << 4) - 4000, 70, 4000); // never loaded: the fast read loads it, as the plain one would
            if (levels[d].getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) != null) return "the far chunk was loaded already";
            var generating = legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry.GENERATING;
            if (d == 0) {
                generating.set(true);
                try {
                    if (!bridged[d].state(far.getX(), 70, far.getZ()).isAir() || levels[d].getChunkSource().getChunkNow(far.getX() >> 4, far.getZ() >> 4) != null) return "an unbuilt chunk was read or loaded while generating";
                } finally { generating.set(false); }
            }
            for (int y = 0; y < 256; y += 3) {
                var fast = bridged[d].state(far.getX(), y, far.getZ());
                if (fast != levels[d].getBlockState(far.atY(y))) return "read in a freshly loaded chunk differs at y " + y;
                n++;
            }
            // a change shows in the very next read, also in a section that held only air
            var up = far.atY(250);
            var was = levels[d].getBlockState(up);
            bridged[d].state(up.getX(), 250, up.getZ());
            for (var s : new BlockState[] {net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState(), was}) {
                levels[d].setBlock(up, s, 2);
                if (bridged[d].state(up.getX(), 250, up.getZ()) != s) return "a block change did not show: wanted " + s;
                n++;
            }
        }
        RESULT.put("fastReadsSame", n);
        RESULT.put("nsPerRead", speed(over, bridged[1]));
        return null;
    }

    /** ns a read, plain game call against the bridge's: down whole columns (a scan), and one block here, one there (machines in different chunks). */
    private static String speed(ServerLevel over, NeoForgeWorldAccess bridged) {
        int x0 = (ox << 4), reads = 4_000_000;
        var out = new StringBuilder();
        for (String kind : new String[] {"columns", "scattered"}) {
            boolean columns = kind.equals("columns");
            long[] best = {Long.MAX_VALUE, Long.MAX_VALUE};
            long sum = 0;
            for (int round = 0; round < 10; round++) {
                int which = round % 2;
                long t0 = System.nanoTime();
                for (int i = 0; i < reads; i++) {
                    int x = columns ? x0 + (i >> 8 & 31) : x0 + (i & 1) * 64, y = columns ? 255 - (i & 255) : 64, z = columns ? i >> 13 & 15 : i & 15;
                    var s = which == 0 ? over.getBlockState(new BlockPos(x, y, z)) : bridged.state(x, y, z);
                    if (s.isAir()) sum++;
                }
                best[which] = Math.min(best[which], System.nanoTime() - t0);
            }
            out.append(kind).append(": game ").append(best[0] / (double) reads).append(", bridge ").append(best[1] / (double) reads).append(" (air ").append(sum).append(") ");
        }
        return out.toString().trim();
    }

    static final Map<String, Object> SPAWN = new LinkedHashMap<>();

    /** Natural spawning there (LegacySpawner, the Aether biome's own lists): its animals stand on the islands, as 1.12.2. */
    private static void spawn() {
        RESULT.put("spawn", SPAWN);
        var origin = new BlockPos(((ox + R) << 4), 100, 0);
        var box = new net.minecraft.world.phys.AABB(origin).inflate(R * 16, 256, R * 16); // this run's area only
        // only what this spawns: mobs already there have walked, floated and fallen since (aerbunnies hop off islands, as 1.12.2)
        var old = level.getEntities((net.minecraft.world.entity.Entity) null, box).stream().map(net.minecraft.world.entity.Entity::getUUID).collect(java.util.stream.Collectors.toSet());
        int made = 0, tries = 0; // each run has fresh land, some of it nearly all void: more tries there, until something spawns
        for (; tries < 300 || made == 0 && tries < 6000; tries++) made += LegacySpawner.attempt(level, origin, java.util.List.of(), 2, R * 16 - 2);
        Map<String, Integer> kinds = new TreeMap<>();
        for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> !old.contains(e.getUUID()) && BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace().equals("aether_legacy")))
            kinds.merge(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath() + " on " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(e.blockPosition().below()).getBlock()).getPath() + " y" + (e.blockPosition().getY() / 16 * 16), 1, Integer::sum);
        SPAWN.put("spawned", made);
        SPAWN.put("tries", tries);
        Map<String, Integer> land = new TreeMap<>(); // what a try lands on, and its light: animals want grass and 9
        for (int x = origin.getX() - R * 16 + 2; x < origin.getX() + R * 16 - 2; x++) for (int z = origin.getZ() - R * 16 + 2; z < origin.getZ() + R * 16 - 2; z++) {
            var top = new BlockPos(x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
            var ground = level.getBlockState(top.below());
            if (!ground.isAir()) land.merge(BuiltInRegistries.BLOCK.getKey(ground.getBlock()).getPath() + (level.getMaxLocalRawBrightness(top) >= 9 ? " light" : " dark"), 1, Integer::sum);
        }
        SPAWN.put("land", land.toString());
        SPAWN.put("skyDarken", level.getSkyDarken());
        SPAWN.put("mobs", kinds.toString());
        SPAWN.put("status", made == 0 ? "no Aether mob spawned in " + tries + " attempts" : kinds.keySet().stream().anyMatch(k -> k.contains(" on void_air") || k.contains(" on air")) ? "a mob spawned over the void" : "ok");
    }

    private static void fail(String why) { RESULT.put("status", why); }

    /** The cockatrice's shot reads the difficulty (null once crashed it): a needle must fly. */
    private static String cockatrice() {
        try {
            var w = LegacyWorlds.get(level);
            var type = Class.forName("com.gildedgames.the_aether.entities.hostile.EntityCockatrice", true, w.field_73011_w.getClass().getClassLoader());
            var at = new BlockPos(((ox + R) << 4) + 8, 220, 8);
            var mobs = new java.util.ArrayList<legacybridge.v1122.net.minecraft.entity.EntityLiving>();
            for (int i = 0; i < 2; i++) {
                var mob = (legacybridge.v1122.net.minecraft.entity.EntityLiving) type.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(w);
                mob.func_70012_b(at.getX() + 0.5 + i * 4, at.getY(), at.getZ() + 0.5, 0F, 0F);
                if (!w.func_72838_d(mob)) return "a cockatrice did not spawn";
                mobs.add(mob);
            }
            var box = new net.minecraft.world.phys.AABB(at).inflate(12);
            int before = level.getEntities((net.minecraft.world.entity.Entity) null, box).size();
            mobs.get(0).func_70624_b(mobs.get(1));
            type.getMethod("shootTarget").invoke(mobs.get(0));
            int needles = level.getEntities((net.minecraft.world.entity.Entity) null, box).size() - before;
            for (var e : level.getEntities((net.minecraft.world.entity.Entity) null, box)) e.discard();
            RESULT.put("cockatriceShot", needles + " needle(s) joined the world, difficulty " + w.func_175659_aa());
            return needles == 1 ? null : "the cockatrice shot no needle";
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            var cause = e instanceof java.lang.reflect.InvocationTargetException ? e.getCause() : e;
            LegacyBridgeMod.LOG.error("smoke dimensions: cockatrice attack failed", cause);
            return "cockatrice attack: " + cause;
        }
    }

    static final Map<String, Object> TELEPORT = new LinkedHashMap<>();

    /**
     * D22 teleporting, through the Aether's own code: a chicken goes into the Aether with the mod's TeleporterAether (it builds a portal there),
     * then the bridge's entityInside runs the Aether portal block it stands in, which sends it home with a new portal on the overworld side.
     */
    private static void teleport(MinecraftServer server) {
        RESULT.put("teleport", TELEPORT);
        teleportSteps(server);
        LegacyBridgeMod.LOG.info("smoke dimensions teleport: {}", TELEPORT);
    }

    private static void teleportSteps(MinecraftServer server) {
        var over = server.overworld();
        try {
            var lover = LegacyWorlds.get(over);
            var cl = LegacyWorlds.get(level).field_73011_w.getClass().getClassLoader(); // the Aether's own
            int x = (ox << 4) + 8, z = 8, y = over.getMaxY() - 40;
            over.setChunkForced(x >> 4, z >> 4, true);
            // an Aether animal (its entities register in init: the late entity-type pass), a Chickens chicken without one
            Class<?> chicken = null;
            int aether = 0, typed = 0;
            for (var r : legacybridge.v1122.net.minecraftforge.fml.common.registry.EntityRegistry.legacyBridgeRegistered()) {
                if (r.id().func_110624_b().equals("aether_legacy")) { aether++; if (LegacyBridgeEntity.typeOf(r.type()) != null) typed++; }
                if (r.type().getName().equals("com.gildedgames.the_aether.entities.passive.EntitySheepuff")) chicken = r.type();
                if (chicken == null && r.type().getName().equals("com.setycz.chickens.entity.EntityChickensChicken")) chicken = r.type();
            }
            TELEPORT.put("aetherEntityTypes", typed + "/" + aether);
            if (aether > 0 && typed < aether) { TELEPORT.put("status", "Aether entities without a modern type: " + (aether - typed)); return; }
            if (chicken == null) { TELEPORT.put("status", "ok"); TELEPORT.put("note", "skipped: no test animal"); return; }
            TELEPORT.put("animal", chicken.getSimpleName());
            var sheep = (legacybridge.v1122.net.minecraft.entity.Entity) chicken.getConstructor(legacybridge.v1122.net.minecraft.world.World.class).newInstance(lover);
            sheep.func_70012_b(x + 0.5, y, z + 0.5, 0F, 0F);
            lover.func_72838_d(sheep);
            var m = LegacyTeleport.modern(sheep);
            if (m == null) { TELEPORT.put("status", "the animal didn't spawn"); return; }
            var id = m.getUUID();
            var tp = Class.forName("com.gildedgames.the_aether.world.TeleporterAether", true, cl).getConstructor(boolean.class, legacybridge.v1122.net.minecraft.world.WorldServer.class);
            long t0 = System.nanoTime();
            var in = sheep.changeDimension(AETHER, (legacybridge.v1122.net.minecraftforge.common.util.ITeleporter) tp.newInstance(true, LegacyWorlds.get(level)));
            var mIn = in == null ? null : LegacyTeleport.modern(in);
            TELEPORT.put("in", mIn == null ? "nothing came out" : mIn.level().dimension().identifier() + " at " + mIn.blockPosition().toShortString() + " (legacy dim " + in.field_71093_bK + ", " + (System.nanoTime() - t0) / 1_000_000 + " ms)");
            if (mIn == null || mIn.level() != level) { TELEPORT.put("status", "the chicken didn't arrive in the Aether"); return; }
            BlockPos portal = portalNear(level, mIn.blockPosition());
            TELEPORT.put("aetherPortal", portal == null ? "none" : portal.toShortString());
            if (portal == null) { TELEPORT.put("status", "no Aether portal built on the Aether side"); return; }
            // back: the bridge's entityInside runs BlockAetherPortal.onEntityCollidedWithBlock, which sends it to the overworld
            var state = level.getBlockState(portal);
            long t1 = System.nanoTime();
            ((LegacyBridgeBlock) state.getBlock()).entityInside(state, level, portal, mIn, null, true);
            TELEPORT.put("backMs", (System.nanoTime() - t1) / 1_000_000);
            var back = over.getEntity(id);
            TELEPORT.put("back", back == null ? "not in the overworld" : back.blockPosition().toShortString() + " (legacy dim " + LegacyBridgeEntity.legacyOf(back).field_71093_bK + ")");
            if (back == null) { TELEPORT.put("status", "the portal block didn't send it back"); return; }
            BlockPos home = portalNear(over, back.blockPosition());
            TELEPORT.put("overworldPortal", home == null ? "none" : home.toShortString());
            TELEPORT.put("status", home == null ? "no portal built on the overworld side" : "ok");
            back.discard();
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("smoke dimensions teleport failed", e);
            TELEPORT.put("status", e.toString());
        }
    }

    /** An Aether portal block within 3 blocks of pos, or null. */
    private static BlockPos portalNear(ServerLevel l, BlockPos pos) {
        for (var p : BlockPos.betweenClosed(pos.offset(-3, -3, -3), pos.offset(3, 3, 3)))
            if (BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).toString().equals("aether_legacy:aether_portal")) return p.immutable();
        return null;
    }

        /** Block id -> count in the area (air left out). */
    private static Map<String, Integer> count() {
        Map<String, Integer> n = new TreeMap<>();
        var p = new BlockPos.MutableBlockPos();
        for (int cx = ox; cx < ox + 2 * R; cx++) for (int cz = -R; cz < R; cz++) {
            var chunk = level.getChunk(cx, cz);
            for (int y = 0; y < 256; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) {
                var s = chunk.getBlockState(p.set((cx << 4) + x, y, (cz << 4) + z));
                if (!s.isAir()) n.merge(BuiltInRegistries.BLOCK.getKey(s.getBlock()).toString(), 1, Integer::sum);
            }
        }
        return n;
    }

    private static String top(Map<String, Integer> n) {
        return n.entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().reversed()).limit(8).map(e -> e.getKey() + "=" + e.getValue()).reduce((a, b) -> a + ", " + b).orElse("none");
    }
}
