package legacybridge.backend;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.util.DamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import java.nio.file.Files;
import java.util.Random;
import java.util.TreeSet;
import legacybridge.v1122.net.minecraft.tileentity.TileEntityChest;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.world.gen.structure.MapGenStructure;
import legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox;
import legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.item.ItemEntity;

/**
 * The Aether's dungeons and bosses, through its own code: the silver and gold dungeons come whole out of new land (its structure generator,
 * across many chunks), bronze dungeons too (its own piecewise generator) and at a chosen place; dungeon chests hold loot; mimics, traps,
 * the treasure chest and its keys work; the Slider, the Valkyrie Queen and the Sun Spirit can be fought to the end, which opens their
 * dungeon, drops the key and (Sun Spirit) ends the eternal day; every mob's loot table gives items. Skipped (ok) without The Aether.
 */
final class LegacySmokeAetherDungeons {
    private LegacySmokeAetherDungeons() {}

    static final Map<String, Object> RESULT = new LinkedHashMap<>();
    private static final int AETHER = 4;
    private static ServerLevel level;
    private static ClassLoader aether;
    private static final List<String> failures = new ArrayList<>();
    private static final List<int[]> forced = new ArrayList<>(); // {x0, z0, x1, z1} chunks
    private static Object silver, gold; // structure starts
    private static int[] bronzeArea;
    private static BlockPos chosen;
    private static int row; // this run's chunk z: new land each run (the smoke world is kept)
    private static final int FROM = 3000; // chunk x

    /** A player that can be hurt and holds things (a FakePlayer). */
    private static final class Hero extends net.neoforged.neoforge.common.util.FakePlayer {
        Hero(ServerLevel l, long id) {
            super(l, new com.mojang.authlib.GameProfile(new UUID(0x1e9ac4b4L, id), "[LegacyBridgeA" + id + "]"));
            setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        }
        @Override public boolean isInvulnerableTo(ServerLevel l, net.minecraft.world.damagesource.DamageSource s) { return false; }
    }

    static void start(MinecraftServer server) {
        if (!legacybridge.v1122.net.minecraftforge.fml.common.Loader.isModLoaded("aether_legacy")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: The Aether not loaded"); return; }
        try {
            level = LegacyDimensions.level(AETHER);
            var w = LegacyWorlds.get(level);
            aether = w.field_73011_w.getClass().getClassLoader();
            server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
        } catch (Throwable e) { fail("start", e); }
    }

    private static void generate() throws Exception {
        var w = LegacyWorlds.get(level);
        var counter = net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("smoke-aether-dungeons-run.txt");
        int run = 0;
        try { run = Integer.parseInt(Files.readString(counter).trim()) + 1; } catch (java.io.IOException | NumberFormatException ignored) {}
        Files.createDirectories(counter.getParent());
        Files.writeString(counter, Integer.toString(run));
        row = run * 600; // on both structures' grids (every 6th and 10th chunk)
        Object gen = w.legacyBridgeChunkGenerator();
        silver = structure(gen, "silverDungeonStructure");
        gold = structure(gen, "goldenDungeonStructure");
        int cz = row + 300;
        force(new int[] {FROM - 3, cz - 3, FROM + 4, cz + 4});
        chosen = new BlockPos((FROM << 4) + 8, 100, (cz << 4) + 8);
        // a bronze dungeon needs a solid 16x18x16 of island, so it is rare: new squares of land, side by side, until one has a dungeon.
        // The mod places it bit by bit as later chunks populate, so the square before is kept and looked at again
        for (int k = 0; k < 80; k++) { // 1 in 150-1000 chunks: 20 squares found none one run in three
            int x = FROM + k * 14;
            force(new int[] {x, row + 200, x + 13, row + 213});
            if (k > 1) for (int cx = x - 28; cx < x - 14; cx++) for (int z = row + 200; z <= row + 213; z++) level.setChunkForced(cx, z, false);
            bronzeArea = new int[] {Math.max(FROM, x - 14), row + 200, x + 13, row + 213};
            for (int i = 0; i < 100; i++) LegacyWorldGen.tick(level); // the mod populates a few chunks a tick: all of them now
            if (bronzeChests(inner(bronzeArea)).stream().anyMatch(c -> !mobs(new AABB(c).inflate(10), "slider").isEmpty())) break;
        }
        for (int i = 0; i < 1000; i++) LegacyWorldGen.tick(level);
    }

    /** Has the mod's own structure generator decide on starts along this run's row until it has one, and forces every chunk that one spans. */
    private static Object structure(Object gen, String field) throws Exception {
        Field f = gen.getClass().getDeclaredField(field);
        f.setAccessible(true);
        var map = (MapGenStructure) f.get(gen);
        Field starts = MapGenStructure.class.getDeclaredField("field_75053_d");
        starts.setAccessible(true);
        // golden dungeons are rare: about one in 75 places on its 10-chunk grid
        for (int cx = FROM + 100; cx < FROM + 40000; cx += 17) {
            map.func_186125_a(LegacyWorlds.get(level), cx, row, null); // looks 8 chunks around, without making terrain
            for (Object o : ((Map<?, ?>) starts.get(map)).values()) {
                var s = (StructureStart) o;
                if (Math.abs(s.func_143019_e() - cx) > 8 || Math.abs(s.func_143018_f() - row) > 8) continue;
                var b = s.func_75071_a();
                // land of an earlier run: its bosses may be beaten (the multiplayer world is kept, and its rows come round every 50 hours)
                if (level.getChunkSource().chunkMap.read(new net.minecraft.world.level.ChunkPos((b.field_78897_a + b.field_78893_d) >> 5, (b.field_78896_c + b.field_78892_f) >> 5)).join().isPresent()) continue;
                force(new int[] {(b.field_78897_a >> 4) - 1, (b.field_78896_c >> 4) - 1, (b.field_78893_d >> 4) + 2, (b.field_78892_f >> 4) + 2});
                return s;
            }
        }
        throw new IllegalStateException("no " + field + " start in row " + row);
    }

    /** For the multiplayer test: a temple the mod's own generator lays out on a row of chunks, generated and populated; release() lets it go. */
    static Object place(ServerLevel l, String field, int atRow) throws Exception {
        level = l;
        row = atRow;
        Object start = structure(LegacyWorlds.get(l).legacyBridgeChunkGenerator(), field);
        for (int i = 0; i < 1000; i++) LegacyWorldGen.tick(l);
        return start;
    }

    static void release(ServerLevel l) {
        for (int[] a : forced) for (int x = a[0]; x <= a[2]; x++) for (int z = a[1]; z <= a[3]; z++) l.setChunkForced(x, z, false);
        forced.clear();
    }

    private static void force(int[] a) {
        forced.add(a);
        for (int x = a[0]; x <= a[2]; x++) for (int z = a[1]; z <= a[3]; z++) { level.setChunkForced(x, z, true); level.getChunk(x, z); }
    }

    static void finish() {
        if (level == null || RESULT.containsKey("status")) return;
        try { generate(); }
        catch (Throwable e) { fail("start", e); return; }
        step("restart", LegacySmokeAetherDungeons::restart);
        step("silver", LegacySmokeAetherDungeons::silverWhole);
        step("gold", LegacySmokeAetherDungeons::goldWhole);
        step("bronzeNatural", LegacySmokeAetherDungeons::bronzeNatural);
        step("bronzeChosen", LegacySmokeAetherDungeons::bronzeChosen);
        step("chestSave", LegacySmokeAetherDungeons::chestSave);
        step("keySafe", LegacySmokeAetherDungeons::keySafe);
        step("traps", LegacySmokeAetherDungeons::traps);
        step("mimic", LegacySmokeAetherDungeons::mimic);
        step("lootTables", LegacySmokeAetherDungeons::lootTables);
        step("slider", LegacySmokeAetherDungeons::slider);
        step("queen", LegacySmokeAetherDungeons::queen);
        step("sunSpirit", LegacySmokeAetherDungeons::sunSpirit);
        RESULT.put("status", failures.isEmpty() ? "ok" : String.join("; ", failures));
        for (int[] a : forced) for (int x = a[0]; x <= a[2]; x++) for (int z = a[1]; z <= a[3]; z++) level.setChunkForced(x, z, false);
        if (lateTerrain != null) for (int x = lateTerrain[0]; x <= lateTerrain[2]; x++) for (int z = lateTerrain[1]; z <= lateTerrain[3]; z++) level.getChunk(x, z);
    }

    private interface Step { String run() throws Throwable; }

    /** A step returns "ok ..." or what is wrong. */
    private static void step(String name, Step s) {
        try {
            String r = s.run();
            RESULT.put(name, r);
            if (!r.startsWith("ok")) failures.add(name + ": " + r);
        } catch (Throwable e) { fail(name, e); }
        LegacyBridgeMod.LOG.info("smoke aether dungeons {}: {}", name, RESULT.get(name));
    }

    private static void fail(String name, Throwable e) {
        var cause = e instanceof java.lang.reflect.InvocationTargetException && e.getCause() != null ? e.getCause() : e;
        LegacyBridgeMod.LOG.error("smoke aether dungeons {} failed", name, cause);
        RESULT.put(name, cause.toString());
        failures.add(name + ": " + cause);
        if (name.equals("start")) RESULT.put("status", cause.toString());
    }

    // ---- generation

    private static String id(BlockPos p) { return BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath(); }

    private static StructureBoundingBox part(Object start, String name) {
        for (Object c : ((StructureStart) start).field_75075_a)
            if (c.getClass().getSimpleName().equals(name)) return ((legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent) c).field_74887_e;
        throw new IllegalStateException("no " + name);
    }

    /** Missing blocks of a plane or box that must be solid, as "n of total missing, first at". */
    private static int[] holes(Iterable<BlockPos> must, StringBuilder where) {
        int missing = 0, total = 0;
        for (BlockPos p : must) {
            total++;
            if (level.getBlockState(p).isAir() && missing++ < 4) where.append(' ').append(p.toShortString());
        }
        return new int[] {missing, total};
    }

    private static List<BlockPos> box(int x0, int y0, int z0, int x1, int y1, int z1) {
        var out = new ArrayList<BlockPos>();
        for (BlockPos p : BlockPos.betweenClosed(x0, y0, z0, x1, y1, z1)) out.add(p.immutable());
        return out;
    }

    private static List<net.minecraft.world.entity.Entity> mobs(AABB box, String path) {
        return level.getEntities((net.minecraft.world.entity.Entity) null, box, e -> BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath().equals(path));
    }

    /** Dungeon chests in a box: {chests, chests holding something, mimic chests, traps, locked stone}. */
    private static int[] contents(AABB b) {
        int[] n = new int[5];
        for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(b.minX, b.minY, b.minZ), BlockPos.containing(b.maxX, b.maxY, b.maxZ))) {
            String block = id(p);
            if (block.equals("chest") && level.getBlockEntity(p) instanceof ChestBlockEntity c) { n[0]++; if (!c.isEmpty()) n[1]++; }
            else if (block.equals("chest_mimic")) n[2]++;
            else if (block.equals("dungeon_trap")) n[3]++;
            else if (block.equals("locked_dungeon_block")) n[4]++;
        }
        return n;
    }

    /** The silver temple: its 55x30 base and the four locked walls, over several chunks. */
    private static String silverWhole() { return silverWhole(part(silver, "ComponentSilverDungeon")); }

    private static String silverWhole(StructureBoundingBox b) {
        int x0 = b.field_78897_a + 31, y0 = b.field_78895_b + 24, zMax = b.field_78892_f - 30;
        var must = new ArrayList<BlockPos>();
        for (int x = 0; x < 55; x++) for (int z = 0; z < 30; z++) if (!(x <= 3 && (z == 14 || z == 15))) must.add(new BlockPos(x0 + x, y0 - 2, zMax - z));
        for (int y = 0; y <= 13; y++) {
            for (int x = 4; x <= 50; x++) { must.add(new BlockPos(x0 + x, y0 + y, zMax - 4)); must.add(new BlockPos(x0 + x, y0 + y, zMax - 25)); }
            for (int z = 4; z <= 25; z++) { if (!(y <= 1 && (z == 14 || z == 15))) must.add(new BlockPos(x0 + 4, y0 + y, zMax - z)); must.add(new BlockPos(x0 + 50, y0 + y, zMax - z)); }
        }
        var where = new StringBuilder();
        int[] h = holes(must, where);
        var whole = new AABB(x0, y0 - 2, zMax - 29, x0 + 54, y0 + 15, zMax);
        int[] c = contents(whole);
        int queens = mobs(whole, "valkyrie_queen").size();
        String r = h[1] - h[0] + "/" + h[1] + " blocks, chunks x " + (x0 >> 4) + ".." + ((x0 + 54) >> 4) + ", chests " + c[1] + "/" + c[0] + " filled, mimics " + c[2] + ", traps " + c[3] + ", locked " + c[4] + ", queen " + queens;
        return h[0] == 0 && c[0] > 0 && c[1] == c[0] && c[2] > 0 && c[3] > 0 && queens == 1 ? "ok " + r : r + where;
    }

    /** The gold dungeon: the Sun Spirit's locked room (floor, ceiling) inside its island. */
    private static String goldWhole() {
        var b = part(gold, "ComponentGoldenDungeon");
        int x = b.field_78897_a + 60, y = b.field_78895_b, z = b.field_78892_f - 60;
        var must = box(x - 11, y + 4, z - 11, x + 11, y + 4, z + 11);
        must.addAll(box(x - 11, y - 4, z - 11, x + 11, y - 4, z + 11));
        var where = new StringBuilder();
        int[] h = holes(must, where);
        int spirits = mobs(new AABB(x - 14, y - 6, z - 14, x + 14, y + 6, z + 14), "sun_spirit").size();
        var island = contents(new AABB(x - 12, y - 4, z - 12, x + 12, y + 4, z + 12));
        int grass = 0;
        for (BlockPos p : BlockPos.betweenClosed(x - 20, y + 5, z - 20, x + 20, y + 26, z + 20)) if (id(p).equals("aether_grass")) grass++;
        String r = h[1] - h[0] + "/" + h[1] + " room blocks, locked " + island[4] + ", island grass " + grass + ", sun spirit " + spirits;
        return h[0] == 0 && spirits == 1 && grass > 300 && island[4] > 1000 ? "ok " + r : r + where;
    }

    private static java.nio.file.Path restartFile() { return net.neoforged.fml.loading.FMLPaths.GAMEDIR.get().resolve("legacybridge").resolve("smoke-aether-restart.txt"); }

    /**
     * What the last run left half done (the server has stopped since): a silver temple with only its western half populated, its eastern
     * chunks made but not populated, and blocks the bronze generator planned for land that didn't exist. Then leaves the same for next time.
     */
    private static String restart() throws Exception {
        String checked = "nothing left by an earlier run (run again to prove it)";
        boolean ok = true;
        if (Files.exists(restartFile())) {
            int[] v = java.util.Arrays.stream(Files.readString(restartFile()).trim().split(" ")).mapToInt(Integer::parseInt).toArray();
            var b = new StructureBoundingBox(v[0], v[1], v[2], v[3], v[4], v[5]);
            var far = new BlockPos(v[6], v[7], v[8]);
            int[] temple = {(v[0] >> 4) - 1, (v[2] >> 4) - 1, (v[3] >> 4) + 2, (v[5] >> 4) + 2};
            int waiting = 0;
            for (int x = temple[0]; x <= temple[2]; x++) for (int z = temple[1]; z <= temple[3]; z++) if (level.getChunk(x, z).getData(LegacyWorldGen.PENDING)) waiting++;
            force(temple);
            force(new int[] {(far.getX() >> 4) - 2, (far.getZ() >> 4) - 2, (far.getX() >> 4) + 2, (far.getZ() >> 4) + 2});
            for (int i = 0; i < 100; i++) LegacyWorldGen.tick(level);
            String silverAfter = silverWhole(b);
            boolean chest = level.getBlockEntity(far) instanceof ChestBlockEntity c && !c.isEmpty();
            ok = silverAfter.startsWith("ok") && chest && waiting > 0;
            checked = "silver temple after the restart (" + waiting + " chunks were waiting): " + silverAfter + "; bronze chest planned before the restart "
                    + (chest ? "placed with loot" : "is " + id(far));
            Files.delete(restartFile());
        }
        // leave a temple half built, on rows of its own
        Object gen = LegacyWorlds.get(level).legacyBridgeChunkGenerator();
        Field f = gen.getClass().getDeclaredField("silverDungeonStructure");
        f.setAccessible(true);
        var map = (MapGenStructure) f.get(gen);
        Field starts = MapGenStructure.class.getDeclaredField("field_75053_d");
        starts.setAccessible(true);
        StructureStart half = null;
        for (int cx = FROM + 40100; half == null && cx < FROM + 41000; cx += 17) {
            map.func_186125_a(LegacyWorlds.get(level), cx, row + 450, null);
            for (Object o : ((Map<?, ?>) starts.get(map)).values()) {
                var s = (StructureStart) o;
                if (Math.abs(s.func_143019_e() - cx) <= 8 && Math.abs(s.func_143018_f() - (row + 450)) <= 8) half = s;
            }
        }
        if (half == null) return "no silver temple to leave half built";
        var b = part(half, "ComponentSilverDungeon");
        var all = half.func_75071_a();
        int x0 = all.field_78897_a >> 4, x1 = all.field_78893_d >> 4, z0 = all.field_78896_c >> 4, z1 = all.field_78892_f >> 4, mid = (x0 + x1) / 2;
        force(new int[] {x0 - 1, z0 - 1, mid, z1 + 1});
        for (int i = 0; i < 100; i++) LegacyWorldGen.tick(level);
        // the bronze generator's own way of planning blocks: a chest far out, where no chunk exists yet
        var far = new BlockPos((FROM - 300) << 4, 60, (row + 450) << 4);
        Field bf = gen.getClass().getDeclaredField("dungeon_bronze");
        bf.setAccessible(true);
        Object bronze = bf.get(gen);
                var where = new legacybridge.v1122.net.minecraft.util.math.BlockPos(far.getX(), far.getY(), far.getZ());
        bronze.getClass().getMethod("storeReplacementBlock", legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class, legacybridge.v1122.net.minecraft.block.state.IBlockState.class)
                .invoke(bronze, LegacyWorlds.get(level), where, legacybridge.v1122.net.minecraft.init.Blocks.field_150486_ae.func_176223_P() /* the mod's "dungeon_chest" is the plain chest */);
        bronze.getClass().getMethod("storeVariables").invoke(bronze);
        LegacyPendingBlocks.restore(level);
        String left = b.field_78897_a + " " + b.field_78895_b + " " + b.field_78896_c + " " + b.field_78893_d + " " + b.field_78894_e + " " + b.field_78892_f
                + " " + far.getX() + " " + far.getY() + " " + far.getZ();
        // once the worlds are saved: a run cut off before that left nothing to check (28 Dec: "bronze chest is air" the run after)
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.server.ServerStoppedEvent.class, e -> {
            try { Files.writeString(restartFile(), left); } catch (java.io.IOException ex) { throw new java.io.UncheckedIOException(ex); }
        });
        // the eastern half: made now, at the very end of the run (the server stops before they are populated)
        lateTerrain = new int[] {mid + 1, z0 - 1, x1 + 1, z1 + 1};
        return (ok ? "ok " : "") + checked;
    }

    private static int[] lateTerrain;

    private static List<BlockPos> treasureChests(int[] a) {
        var out = new ArrayList<BlockPos>();
        for (int cx = a[0]; cx <= a[2]; cx++) for (int cz = a[1]; cz <= a[3]; cz++) {
            var chunk = level.getChunk(cx, cz);
            var p = new BlockPos.MutableBlockPos();
            for (int y = 1; y < 200; y++) for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++)
                if (BuiltInRegistries.BLOCK.getKey(chunk.getBlockState(p.set((cx << 4) + x, y, (cz << 4) + z)).getBlock()).getPath().equals("treasure_chest")) out.add(p.immutable());
        }
        return out;
    }

    /** The treasure chests of bronze dungeons: the mod puts those below y 72, a silver temple's higher up. */
    private static List<BlockPos> bronzeChests(int[] a) { return treasureChests(a).stream().filter(p -> p.getY() < 72).toList(); }

    /** A bronze dungeon's first room around its treasure chest: floor and ceiling whole, walls but for a doorway. */
    private static String room(BlockPos chest) {
        BlockPos o = chest.offset(-7, 1, -7);
        var where = new StringBuilder();
        var slab = box(o.getX(), o.getY(), o.getZ(), o.getX() + 15, o.getY(), o.getZ() + 15);
        slab.removeIf(p -> (p.getX() - o.getX() == 7 || p.getX() - o.getX() == 8) && (p.getZ() - o.getZ() == 7 || p.getZ() - o.getZ() == 8)); // the pit the trapdoors cover
        int[] floor = holes(slab, where);
        int[] roof = holes(box(o.getX(), o.getY() + 11, o.getZ(), o.getX() + 15, o.getY() + 11, o.getZ() + 15), where);
        var walls = box(o.getX(), o.getY(), o.getZ(), o.getX() + 15, o.getY() + 11, o.getZ());
        walls.addAll(box(o.getX(), o.getY(), o.getZ() + 15, o.getX() + 15, o.getY() + 11, o.getZ() + 15));
        walls.addAll(box(o.getX(), o.getY(), o.getZ(), o.getX(), o.getY() + 11, o.getZ() + 15));
        walls.addAll(box(o.getX() + 15, o.getY(), o.getZ(), o.getX() + 15, o.getY() + 11, o.getZ() + 15));
        int[] wall = holes(walls, where);
        String r = "room at " + o.toShortString() + " floor -" + floor[0] + " roof -" + roof[0] + " walls -" + wall[0] + "/" + wall[1];
        return floor[0] == 0 && roof[0] == 0 && wall[0] * 20 < wall[1] ? "ok " + r : r + where;
    }

    private static BlockPos naturalChest;

    private static int[] inner(int[] a) { return new int[] {a[0] + 1, a[1] + 1, a[2] - 1, a[3] - 1}; }

    private static String bronzeNatural() {
        var inner = inner(bronzeArea);
        List<BlockPos> chests = bronzeChests(inner);
        int whole = 0;
        String bad = null;
        for (BlockPos c : chests) {
            String r = room(c);
            if (r.startsWith("ok")) { whole++; if (naturalChest == null && !mobs(new AABB(c).inflate(10), "slider").isEmpty()) naturalChest = c; } else bad = r;
        }
        String r = chests.size() + " bronze dungeons in " + (inner[2] - inner[0] + 1) * (inner[3] - inner[1] + 1) + " new chunks, " + whole + " whole" + (bad == null ? "" : "; " + bad);
        return !chests.isEmpty() && whole == chests.size() && naturalChest != null ? "ok " + r : r + (naturalChest == null ? "; none with its Slider" : "");
    }

    /** The mod's own bronze generator, called at a chosen place (a solid block of holystone). */
    private static String bronzeChosen() throws Exception {
        int tries = buildBronze(level, chosen);
        var chest = chosen.offset(7, -1, 7);
        if (!id(chest).equals("treasure_chest")) return "no dungeon after " + tries + " calls";
        String r = room(chest);
        int sliders = mobs(new AABB(chest).inflate(12), "slider").size();
        for (var e : mobs(new AABB(chest).inflate(12), "slider")) e.discard();
        return r.startsWith("ok") && sliders >= 1 ? "ok after " + tries + " calls, " + r.substring(3) : r + " sliders " + sliders;
    }

    /** A bronze dungeon whose first room spans at..at+15, in an Aether level; returns the generator calls it took. */
    static int buildBronze(ServerLevel l, BlockPos at) throws Exception {
        var w = LegacyWorlds.get(l);
        var holystone = BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:holystone")).defaultBlockState();
        for (BlockPos p : BlockPos.betweenClosed(at.offset(-24, -8, -24), at.offset(40, 20, 40))) l.setBlock(p, holystone, 2);
        Object gen = w.legacyBridgeChunkGenerator();
        Field f = gen.getClass().getDeclaredField("dungeon_bronze");
        f.setAccessible(true);
        var bronze = (legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator) f.get(gen);
        var from = new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX(), at.getY(), at.getZ());
        var flush = gen.getClass().getDeclaredMethod("generateBronzeDungeon", legacybridge.v1122.net.minecraft.util.math.BlockPos.class);
        flush.setAccessible(true);
        var rand = new Random(1);
        int tries = 0;
        boolean generating = GameRegistry.GENERATING.get();
        GameRegistry.GENERATING.set(true);
        try {
            while (tries < 200 && !BuiltInRegistries.BLOCK.getKey(l.getBlockState(at.offset(7, -1, 7)).getBlock()).getPath().equals("treasure_chest")) {
                tries++;
                bronze.func_180709_b(w, rand, from);
                // the mod places what it planned on its next populate: asked here over empty sky, where it can start no other dungeon
                flush.invoke(gen, new legacybridge.v1122.net.minecraft.util.math.BlockPos(at.getX() + 2000, 0, at.getZ()));
            }
        } finally { GameRegistry.GENERATING.set(generating); }
        return tries;
    }

    static int lockedStone(ServerLevel l, BlockPos room) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(room.offset(-2, -2, -2), room.offset(17, 13, 17)))
            if (BuiltInRegistries.BLOCK.getKey(l.getBlockState(p).getBlock()).getPath().equals("locked_dungeon_block")) n++;
        return n;
    }

    // ---- the treasure chest, traps, mimics, loot

    private static Object field(Object o, String name) throws Exception {
        for (Class<?> c = o.getClass(); c != null; c = c.getSuperclass())
            try { var f = c.getDeclaredField(name); f.setAccessible(true); return f.get(o); } catch (NoSuchFieldException ignored) {}
        throw new NoSuchFieldException(name);
    }

    private static legacybridge.v1122.net.minecraft.tileentity.TileEntity tile(BlockPos p) {
        return LegacyWorlds.get(level).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ()));
    }

    private static void use(Hero hero, BlockPos p, net.minecraft.world.item.ItemStack held) {
        hero.setItemInHand(InteractionHand.MAIN_HAND, held);
        hero.snapTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 0F, 0F);
        hero.gameMode.useItemOn(hero, level, hero.getItemInHand(InteractionHand.MAIN_HAND), InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(p), Direction.UP, p, false));
    }

    private static net.minecraft.world.item.ItemStack key(int meta) {
        var item = legacybridge.v1122.net.minecraft.item.Item.func_111206_d("aether_legacy:dungeon_key");
        return LegacyStacks.toModern(new ItemStack(item, 1, meta));
    }

    /** The Aether makes every dropped dungeon key indestructible, at each world tick. */
    private static String keySafe() {
        var item = new ItemEntity(level, chosen.getX(), chosen.getY() + 40, chosen.getZ(), key(0));
        level.addFreshEntity(item);
        boolean before = item.isPermanentlyInvulnerable();
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(new legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.WorldTickEvent(
                legacybridge.v1122.net.minecraftforge.fml.relauncher.Side.SERVER, legacybridge.v1122.net.minecraftforge.fml.common.gameevent.TickEvent.Phase.END, LegacyWorlds.get(level)));
        LegacyItemEntityView.commitAll();
        boolean after = item.isPermanentlyInvulnerable();
        item.discard();
        return (!before && after ? "ok " : "") + "invulnerable " + before + " -> " + after;
    }

    private static List<String> items(legacybridge.v1122.net.minecraft.inventory.IInventory inv) {
        var out = new ArrayList<String>();
        for (int i = 0; i < inv.func_70302_i_(); i++) {
            var s = inv.func_70301_a(i);
            if (!s.func_190926_b()) out.add(s.func_190916_E() + " " + s.func_77973_b().getRegistryName().func_110623_a());
        }
        return out;
    }

    /** A treasure chest of each dungeon kind: shut without its key, unlocked by it, holds that dungeon's reward, and keeps that through a save. */
    private static String chestSave() throws Exception {
        var out = new ArrayList<String>();
        var chestBlock = BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:treasure_chest")).defaultBlockState();
        for (int kind = 0; kind < 3; kind++) {
            BlockPos p = chosen.offset(-16 + kind * 3, 30, -16);
            level.setBlock(p, Blocks.AIR.defaultBlockState(), 2);
            var at = new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ());
            LegacyWorlds.get(level).func_180501_a(at, ((LegacyBridgeBlock) chestBlock.getBlock()).legacy().func_176223_P(), 3);
            var hero = new Hero(level, 1);
            var te = (TileEntityChest) tile(p);
            if (te == null) return "no tile entity";
            use(hero, p, new net.minecraft.world.item.ItemStack(Items.STICK));
            if (!(boolean) field(te, "locked")) return "a stick opened it";
            use(hero, p, key(kind));
            if ((boolean) field(te, "locked")) return "its key " + kind + " did not unlock it";
            if (!hero.getMainHandItem().isEmpty()) return "the key was not used up";
            // saved while unopened: the reward table travels, not rolled items
            var tag = te.func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound());
            var again = (TileEntityChest) te.getClass().getConstructor().newInstance();
            again.func_145839_a(tag);
            if ((boolean) field(again, "locked") || (int) field(again, "kind") != kind) return "locked/kind lost in saving";
            if (again.field_184284_m == null) return "the unopened reward was lost in saving: " + tag;
            List<String> loot = items(te);
            if (loot.size() < 4) return "reward " + kind + " holds only " + loot;
            var filled = (TileEntityChest) te.getClass().getConstructor().newInstance();
            filled.func_145839_a(te.func_189515_b(new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound()));
            if (!items(filled).equals(loot)) return "the reward changed through a save: " + loot + " / " + items(filled);
            out.add(kind + ": " + loot);
        }
        return "ok " + out;
    }

    private static int count(AABB b, String path) { return mobs(b, path).size(); }

    /** Stepping on each trap turns it to plain stone and lets out its guard. */
    private static String traps() {
        var trap = BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:dungeon_trap"));
        String[] guard = {"sentry", null, "valkyrie", null, "fire_minion", null};
        var out = new ArrayList<String>();
        for (int meta = 0; meta < 6; meta += 2) {
            BlockPos p = chosen.offset(-16 + meta * 2, 30, -10);
            level.setBlock(p, trap.defaultBlockState().setValue(((LegacyBridgeBlock) trap).meta(), meta), 2);
            var around = new AABB(p).inflate(3);
            int before = count(around, guard[meta]);
            var hero = new Hero(level, 2);
            hero.snapTo(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 0F, 0F);
            level.getBlockState(p).getBlock().stepOn(level, p, level.getBlockState(p), hero);
            int now = count(around, guard[meta]) - before;
            String became = id(p);
            for (var e : mobs(around, guard[meta])) e.discard();
            if (!became.equals("dungeon_block") || now != 1) return "trap " + meta + " became " + became + ", " + now + " " + guard[meta];
            out.add(guard[meta]);
        }
        return "ok " + out;
    }

    private static String mimic() {
        BlockPos p = chosen.offset(-4, 30, -10);
        level.setBlock(p.below(), Blocks.STONE.defaultBlockState(), 2);
        level.setBlock(p, BuiltInRegistries.BLOCK.getValue(Identifier.parse("aether_legacy:chest_mimic")).defaultBlockState(), 3);
        var hero = new Hero(level, 3);
        var around = new AABB(p).inflate(3);
        use(hero, p, net.minecraft.world.item.ItemStack.EMPTY);
        var found = mobs(around, "mimic");
        if (!level.getBlockState(p).isAir() || found.size() != 1) return "opened: block " + id(p) + ", " + found.size() + " mimics";
        var mimic = (legacybridge.v1122.net.minecraft.entity.EntityLiving) ((LegacyBridgeEntity) found.get(0)).legacy();
        var target = LegacyMenus.player(hero);
        float before = hero.getHealth();
        boolean hit = mimic.func_70652_k(target);
        float after = hero.getHealth();
        int drops = level.getEntities((net.minecraft.world.entity.Entity) null, around, e -> e instanceof ItemEntity).size();
        mimic.func_70097_a(DamageSource.field_76377_j, 1000F);
        var dropped = level.getEntitiesOfClass(ItemEntity.class, around);
        String loot = dropped.stream().map(i -> i.getItem().getCount() + " " + BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath()).toList().toString();
        dropped.forEach(net.minecraft.world.entity.Entity::discard);
        found.get(0).discard();
        return hit && after < before && dropped.size() > drops && loot.contains("chest") ? "ok bit for " + (before - after) + ", dropped " + loot : "attack " + hit + " health " + before + " -> " + after + ", drops " + loot;
    }

    /** Every hostile mob's and boss's loot table gives something when rolled (their keys and medals among them). */
    private static String lootTables() {
        var w = LegacyWorlds.get(level);
        var out = new ArrayList<String>();
        for (String t : new String[] {"entities/aechor_plant", "entities/chest_mimic", "entities/cockatrice", "entities/swet/blue", "entities/swet/gold", "entities/valkyrie", "entities/zephyr",
                "entities/bosses/slider", "entities/bosses/valkyrie_queen", "chests/bronze_dungeon_chest", "chests/silver_dungeon_chest", "chests/bronze_dungeon_reward", "chests/silver_dungeon_reward", "chests/gold_dungeon_reward"}) {
            var table = w.func_184146_ak().func_186521_a(new ResourceLocation("aether_legacy", t));
            var kinds = new TreeSet<String>();
            var rand = new Random(7);
            for (int i = 0; i < 200; i++) for (var s : table.legacyBridgeGenerate(rand, true, 0)) kinds.add(s.func_77973_b().getRegistryName().func_110623_a());
            if (kinds.isEmpty()) return t + " gives nothing";
            out.add(t.substring(t.lastIndexOf('/') + 1) + " " + kinds.size());
        }
        // furnace_smelt (on a burning mob only), and the mod's own set_moa_type and conditions
        var phyg = w.func_184146_ak().func_186521_a(new ResourceLocation("aether_legacy", "entities/phyg"));
        var fire = legacybridge.v1122.net.minecraft.world.storage.loot.LootTable.ON_FIRE;
        var raw = new TreeSet<String>();
        var cooked = new TreeSet<String>();
        var rand = new Random(3);
        for (int i = 0; i < 100; i++) for (var st : phyg.legacyBridgeGenerate(rand, true, 0)) raw.add(st.func_77973_b().getRegistryName().func_110623_a());
        fire.set(true);
        try { for (int i = 0; i < 100; i++) for (var st : phyg.legacyBridgeGenerate(rand, true, 0)) cooked.add(st.func_77973_b().getRegistryName().func_110623_a()); }
        finally { fire.remove(); }
        var silver = w.func_184146_ak().func_186521_a(new ResourceLocation("aether_legacy", "chests/silver_dungeon_chest"));
        var eggs = new TreeSet<String>();
        for (int i = 0; i < 3000; i++) for (var st : silver.legacyBridgeGenerate(rand, true, 0))
            if (st.func_77973_b().getRegistryName().func_110623_a().equals("moa_egg")) eggs.add(st.func_77942_o() && st.func_77978_p().func_74764_b("typeId") ? "typeId " + st.func_77978_p().func_74762_e("typeId") : "no type");
        String r = "phyg " + raw + " burning " + cooked + ", silver chest moa eggs " + eggs;
        boolean good = raw.contains("porkchop") && !raw.contains("cooked_porkchop") && cooked.contains("cooked_porkchop") && !cooked.contains("porkchop") && !eggs.isEmpty() && !eggs.contains("no type");
        return (good ? "ok kinds: " + out + "; " : "") + r;
    }

    // ---- bosses

    private static EntityLivingBase legacyOf(net.minecraft.world.entity.Entity e) { return (EntityLivingBase) ((LegacyBridgeEntity) e).legacy(); }

    private static String drops(AABB around) {
        var dropped = level.getEntitiesOfClass(ItemEntity.class, around);
        var out = new TreeMap<String, Integer>();
        for (var i : dropped) {
            var s = LegacyStacks.toLegacy(i.getItem());
            out.merge(BuiltInRegistries.ITEM.getKey(i.getItem().getItem()).getPath() + (s == null ? "" : ":" + s.func_77952_i()), i.getItem().getCount(), Integer::sum);
        }
        dropped.forEach(net.minecraft.world.entity.Entity::discard);
        return out.toString();
    }

    private static DamageSource by(EntityPlayer p) { return DamageSource.func_76365_a(p); }

    /** The Slider of a naturally generated dungeon: wakes to a pickaxe, shuts the door, takes hits, dies, opens the dungeon and drops the bronze key. */
    private static String slider() throws Exception {
        if (naturalChest == null) return "no natural bronze dungeon to fight in";
        var around = new AABB(naturalChest).inflate(14);
        var found = mobs(around, "slider");
        var slider = legacyOf(found.get(0));
        var hero = new Hero(level, 4);
        hero.snapTo(found.get(0).getX() + 3, found.get(0).getY(), found.get(0).getZ(), 0F, 0F);
        var lp = LegacyMenus.player(hero);
        hero.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(Items.STICK));
        var sync = LegacyMenus.syncInventory(hero, lp);
        float full = slider.func_110143_aJ();
        boolean stick = slider.func_70097_a(by(lp), 7F);
        LegacyMenus.close(lp, sync);
        if (stick || (boolean) slider.getClass().getMethod("isAwake").invoke(slider)) return "a stick woke it";
        hero.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(Items.IRON_PICKAXE));
        int locked = contents(around)[4];
        BlockPos door = null;
        int hits = 0;
        boolean awake = false;
        while (slider.func_110143_aJ() > 0 && hits < 300) {
            sync = LegacyMenus.syncInventory(hero, lp);
            found.get(0).hurtServer(level, level.damageSources().playerAttack(hero), 7F);
            LegacyMenus.close(lp, sync);
            hits++;
            if (hits == 1) awake = (boolean) slider.getClass().getMethod("isAwake").invoke(slider);
            slider.field_70172_ad = 0; // half a second between hits, as a player waits
        }
        int lockedNow = contents(around)[4];
        int trapdoors = 0;
        for (BlockPos p : BlockPos.betweenClosed(naturalChest.offset(-1, 2, -1), naturalChest.offset(2, 2, 2))) if (id(p).endsWith("trapdoor")) trapdoors++;
        String got = drops(around);
        Object focus = LegacyWorlds.get(level) == null ? null : slider.getClass().getMethod("getBossTitle").invoke(slider);
        String r = "woke " + awake + ", health " + full + " -> " + slider.func_110143_aJ() + " in " + hits + " pickaxe hits, locked stone " + locked + " -> " + lockedNow + ", trapdoors " + trapdoors + ", dead " + slider.field_70128_L + ", dropped " + got + ", " + focus;
        return awake && slider.field_70128_L && lockedNow < locked / 2 && trapdoors == 4 && got.contains("dungeon_key:0") ? "ok " + r : r;
    }

    private static String queen() throws Exception {
        var b = part(silver, "ComponentSilverDungeon");
        var area = new AABB(b.field_78897_a + 31, b.field_78895_b + 20, b.field_78892_f - 60, b.field_78897_a + 87, b.field_78895_b + 40, b.field_78892_f - 29);
        var found = mobs(area, "valkyrie_queen");
        if (found.isEmpty()) return "no queen";
        var queen = legacyOf(found.get(0));
        var hero = new Hero(level, 5);
        hero.snapTo(found.get(0).getX() + 2, found.get(0).getY(), found.get(0).getZ(), 0F, 0F);
        var lp = LegacyMenus.player(hero);
        var around = found.get(0).getBoundingBox().inflate(6);
        if (queen.func_70097_a(by(lp), 10F)) return "she took a hit before the medals were handed over";
        queen.getClass().getMethod("setBossReady", boolean.class).invoke(queen, true); // the dialogue's packet (the multiplayer test clicks it)
        int locked = contents(area)[4];
        float full = queen.func_110143_aJ();
        int hits = 0;
        while (queen.func_110143_aJ() > 0 && hits < 300) { queen.field_70172_ad = 0; queen.func_70097_a(by(lp), 20F); hits++; }
        queen.func_70071_h_(); // her update: unlocks the door and the treasure
        int lockedNow = contents(area)[4];
        String got = drops(around);
        String r = "health " + full + " -> " + queen.func_110143_aJ() + " in " + hits + " hits, locked stone " + locked + " -> " + lockedNow + ", dropped " + got + ", " + queen.getClass().getMethod("getBossTitle").invoke(queen);
        found.get(0).discard();
        return queen.func_110143_aJ() <= 0 && lockedNow < locked && got.contains("dungeon_key:1") ? "ok " + r : r;
    }

    private static String sunSpirit() throws Exception {
        var b = part(gold, "ComponentGoldenDungeon");
        int x = b.field_78897_a + 60, y = b.field_78895_b, z = b.field_78892_f - 60;
        var area = new AABB(x - 16, y - 6, z - 16, x + 16, y + 6, z + 16);
        var found = mobs(area, "sun_spirit");
        if (found.isEmpty()) return "no sun spirit";
        var spirit = legacyOf(found.get(0));
        var w = LegacyWorlds.get(level);
        var hero = new Hero(level, 6);
        hero.snapTo(found.get(0).getX() + 2, found.get(0).getY(), found.get(0).getZ(), 0F, 0F);
        var lp = LegacyMenus.player(hero);
        Object provider = w.field_73011_w;
        Object days = provider.getClass().getMethod("getEternalDayManager").invoke(provider);
        var eternal = days.getClass().getMethod("isEternalDay");
        if (!(boolean) eternal.invoke(days)) return "the eternal day was already over";
        LegacySmokeAetherItems.noon(provider, days);
        LegacyDimensions.tick(level);
        long noon = level.getDefaultClockTime();
        if (spirit.func_70097_a(by(lp), 50F)) return "a sword hurt it";
        // the fight starts by talking to it (a right-click), line by line until it locks the door and turns on the player
        var living = (legacybridge.v1122.net.minecraft.entity.EntityLiving) spirit;
        int clicks = 0;
        while (living.func_70638_az() == null && clicks++ < 20) {
            spirit.getClass().getField("chatCount").setInt(spirit, 0); // the pause between lines
            living.func_184230_a(lp, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
        }
        if (living.func_70638_az() != lp) return "talking to it started no fight (" + clicks + " right-clicks)";
        var icey = Class.forName("com.gildedgames.the_aether.entities.projectile.crystals.EntityIceyBall", true, aether).getConstructor(legacybridge.v1122.net.minecraft.world.World.class);
        float full = spirit.func_110143_aJ();
        int locked = contents(area)[4];
        int hits = 0;
        var around = found.get(0).getBoundingBox().inflate(8);
        while (spirit.func_110143_aJ() > 0 && hits < 100) {
            var ball = (Entity) icey.newInstance(w);
            spirit.field_70172_ad = 0;
            spirit.func_70097_a(DamageSource.func_76356_a(ball, lp), 12F);
            hits++;
        }
        for (int i = 0; i < 40 && !spirit.field_70128_L; i++) spirit.func_70071_h_(); // its death: the eternal day ends, the treasure opens
        int lockedNow = contents(area)[4];
        String got = drops(around);
        boolean still = (boolean) eternal.invoke(days);
        LegacyDimensions.save(level);
        var saved = w.func_72912_H().getDimensionData(AETHER).func_74775_l("EternalDay");
        // the day now moves: the sky catches up with the overworld's time
        long first = level.getDefaultClockTime();
        for (int i = 0; i < 30; i++) LegacyDimensions.tick(level);
        long later = level.getDefaultClockTime();
        days.getClass().getMethod("setEternalDay", boolean.class).invoke(days, true); // leave the smoke world as it was
        LegacyDimensions.save(level);
        for (var e : mobs(area, "fire_minion")) e.discard();
        String r = "health " + full + " -> " + spirit.func_110143_aJ() + " by " + hits + " ice balls, locked stone " + locked + " -> " + lockedNow + ", dropped " + got + ", eternal day " + still
                + " saved " + saved.func_74767_n("EternalDay") + ", sky clock noon " + noon + " then " + first + " -> " + later;
        return spirit.func_110143_aJ() <= 0 && got.contains("dungeon_key:2") && got.contains("sun_altar") && lockedNow < locked && !still && !saved.func_74767_n("EternalDay") && saved.func_74764_b("EternalDay")
                && noon % 24000 == 6000 && later != first ? "ok " + r : r;
    }
}
