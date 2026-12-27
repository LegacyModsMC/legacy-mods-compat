package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Smoke test of legacy world generation (D18): generates 2x2 never-seen chunks far away (a new spot each run,
 * the smoke world is kept) and, after ticks, counts IC2 blocks there; also grows one IC2 rubber tree on grass.
 */
final class LegacySmokeWorldGen {
    private LegacySmokeWorldGen() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static int cx, cz;

    static void start(ServerLevel level) {
        LegacySmokeWorldGen.level = level;
        cx = 2000 + (int) (System.currentTimeMillis() / 1000 % 100000) * 4;
        cz = -3000;
        try {
            for (int dx = 0; dx <= 2; dx++) for (int dz = 0; dz <= 2; dz++) { // 3x3, so chunk (cx, cz)'s east/south neighbours are there
                level.setChunkForced(cx + dx, cz + dz, true);
                level.getChunk(cx + dx, cz + dz);
            }
            RESULT.put("chunk", cx + "," + cz);
            tree();
        } catch (Throwable t) {
            RESULT.put("error", String.valueOf(t));
            LegacyBridgeMod.LOG.error("SMOKE worldgen: setup failed", t);
        }
    }

    /** IC2's rubber tree generator on a grass patch in the machines' chunk. */
    private static void tree() throws ReflectiveOperationException {
        BlockPos base = new BlockPos(12, level.getMaxY() - 40, 12);
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            level.setBlock(base.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            for (int y = 0; y < 12; y++) level.setBlock(base.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        ClassLoader ic2 = ((LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"))).legacy().getClass().getClassLoader();
        Class<?> gen = Class.forName("ic2.core.block.WorldGenRubTree", true, ic2);
        Object g = gen.getConstructor(boolean.class).newInstance(false);
        // grow() at the patch (generate() itself looks 8 blocks further and scans down from the world top)
        boolean grown = (Boolean) gen.getMethod("grow", legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class, java.util.Random.class)
                .invoke(g, LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(base.getX(), base.getY(), base.getZ()), new java.util.Random(42));
        Map<String, Integer> counts = count(base.offset(-3, 0, -3), base.offset(3, 12, 3));
        RESULT.put("rubberTree", grown + " " + counts);
        treetap(base.offset(-3, 0, -3), base.offset(3, 12, 3));
    }

    /** A fake player right-clicks every side of each resin-spotted rubber wood with an IC2 treetap: sticky resin should drop. */
    private static void treetap(BlockPos from, BlockPos to) {
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var tap = new net.minecraft.world.item.ItemStack(BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "treetap")));
        int clicks = 0, used = 0;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            var st = level.getBlockState(p);
            if (!(st.getBlock() instanceof LegacyBridgeBlock b) || !BuiltInRegistries.BLOCK.getKey(b).getPath().equals("rubber_wood") || st.getValue(b.meta()) == 0) continue;
            for (var face : net.minecraft.core.Direction.Plane.HORIZONTAL) {
                fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, tap.copy());
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(p).relative(face, 0.5), face, p.immutable(), false);
                var r = tap.copy().useOn(new net.minecraft.world.item.context.UseOnContext(fake, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
                clicks++;
                if (r.consumesAction()) used++;
            }
        }
        var aabb = new net.minecraft.world.phys.AABB(from).minmax(new net.minecraft.world.phys.AABB(to)).inflate(2);
        var drops = level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, aabb).stream()
                .map(e -> e.getItem().getCount() + "x" + BuiltInRegistries.ITEM.getKey(e.getItem().getItem()) + "@" + LegacyContent.metaOf(e.getItem())).toList();
        RESULT.put("treetap", clicks + " clicks, " + used + " used, drops " + drops);
        survival(from, to);
    }

    /** The rest of the rubber cycle and mining, as a Survival player meets them. */
    private static void survival(BlockPos from, BlockPos to) {
        var rand = net.minecraft.util.RandomSource.create(7);
        // the tapped spot is dry now; random ticks bring the resin back
        BlockPos spot = null;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            var st = level.getBlockState(p);
            if (st.getBlock() instanceof LegacyBridgeBlock b && BuiltInRegistries.BLOCK.getKey(b).getPath().equals("rubber_wood") && st.getValue(b.meta()) != 0) { spot = p.immutable(); break; }
        }
        String before = spot == null ? "none" : level.getBlockState(spot).toString();
        int ticks = 0;
        if (spot != null) {
            String start = level.getBlockState(spot).toString();
            while (ticks < 3000 && level.getBlockState(spot).toString().equals(start)) { level.getBlockState(spot).randomTick(level, spot, rand); ticks++; }
        }
        RESULT.put("resinRegrows", before + " -> " + (spot == null ? "-" : level.getBlockState(spot)) + " after " + ticks + " random ticks");
        // a sapling on grass grows into a rubber tree
        BlockPos sp = new BlockPos(cx * 16 + 8, level.getMaxY() - 40, cz * 16 + 8); // the fresh chunk: last run's tree is still at any fixed spot
        for (int x = -3; x <= 3; x++) for (int z = -3; z <= 3; z++) {
            level.setBlock(sp.offset(x, -1, z), Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            for (int y = 0; y < 12; y++) level.setBlock(sp.offset(x, y, z), Blocks.AIR.defaultBlockState(), 3);
        }
        level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack(), "time set noon"); // saplings need light 9+; the smoke server may be at night
        level.updateSkyBrightness();
        level.setBlock(sp, BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "sapling")).defaultBlockState(), 3);
        int grow = 0;
        while (grow < 3000 && BuiltInRegistries.BLOCK.getKey(level.getBlockState(sp).getBlock()).getPath().equals("sapling")) { level.getBlockState(sp).randomTick(level, sp, rand); grow++; }
        RESULT.put("saplingGrows", level.getBlockState(sp).getBlock() + " after " + grow + " random ticks");
        // leaves sometimes drop saplings
        int saplings = 0;
        BlockPos leaf = null;
        for (BlockPos p : BlockPos.betweenClosed(from, to)) if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals("leaves")) { leaf = p.immutable(); break; }
        if (leaf != null) for (int i = 0; i < 400; i++)
            for (var d : net.minecraft.world.level.block.Block.getDrops(level.getBlockState(leaf), level, leaf, null))
                if (BuiltInRegistries.ITEM.getKey(d.getItem()).getPath().equals("sapling")) saplings += d.getCount();
        RESULT.put("leavesDropSaplings", saplings + " saplings from 400 leaf drops");
        // mining speed tags
        var tags = new StringBuilder();
        for (String id : new String[]{"ic2:resource", "ic2:rubber_wood", "ic2:te", "ic2:leaves"}) {
            var st = BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.parse(id)).defaultBlockState();
            tags.append(id).append(st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) ? " pickaxe" : "").append(st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_AXE) ? " axe" : "").append("; ");
        }
        RESULT.put("miningTags", tags.toString());
        // mining copper ore with a stone pickaxe takes a second or so, not an instant
        var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.STONE_PICKAXE));
        fake.setOnGround(true); // mining in mid-air is 5x slower
        var res = (LegacyBridgeBlock) BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "resource"));
        BlockPos orePos = sp.above(20);
        level.setBlock(orePos, res.defaultBlockState().setValue(res.meta(), 1), 3); // copper ore
        float progress = level.getBlockState(orePos).getDestroyProgress(fake, level, orePos);
        RESULT.put("miningInputs", "speed " + fake.getDestroySpeed(level.getBlockState(orePos)) + " hardness " + res.legacy().func_176195_g(res.legacyState(level.getBlockState(orePos)), null, null)
                + " pickaxeTag " + level.getBlockState(orePos).is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) + " held " + fake.getMainHandItem());
        RESULT.put("copperOreMining", String.format("%.3f per tick = %.1f s with a stone pickaxe", progress, progress > 0 ? 1 / progress / 20 : -1));
        // fell the grown tree: its leaves decay
        int wood = 0;
        for (BlockPos p : BlockPos.betweenClosed(sp.offset(-3, 0, -3), sp.offset(3, 12, 3)))
            if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals("rubber_wood")) { level.setBlock(p, Blocks.AIR.defaultBlockState(), 3); wood++; }
        int leaves = 0, decayed = 0;
        for (BlockPos p : BlockPos.betweenClosed(sp.offset(-3, 0, -3), sp.offset(3, 12, 3))) {
            if (!BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals("leaves")) continue;
            leaves++;
            BlockPos q = p.immutable();
            level.getBlockState(q).randomTick(level, q, rand);
            if (level.getBlockState(q).isAir()) decayed++;
        }
        RESULT.put("leavesDecay", decayed + " of " + leaves + " leaves decayed after removing " + wood + " wood");
        var resin = LegacyContent.variants(((LegacyBridgeItem) BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "misc_resource"))).legacy(), "ic2", "misc_resource");
        RESULT.put("resinModel", String.valueOf(resin.stream().filter(v -> v.meta() == 4).findFirst().map(LegacyContent.Variant::model).orElse(null)));
    }

    /** A mod's saved data (1.12.2 WorldSavedData) for the savedData check. */
    public static final class SmokeData extends legacybridge.v1122.net.minecraft.world.storage.WorldSavedData {
        int n;
        public SmokeData(String name) { super(name); }
        @Override public void func_76184_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { n = nbt.func_74762_e("n"); }
        @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_189551_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) { nbt.func_74768_a("n", n); return nbt; }
    }

    /** Saved data goes to the world folder when the world saves, and a fresh store reads it back. */
    private static String savedData() {
        try {
            var w = LegacyWorlds.get(level);
            var d = new SmokeData("legacybridge_smoke");
            d.n = 42;
            d.func_76185_a();
            w.getPerWorldStorage().func_75745_a(d.field_76190_i, d);
            level.save(null, true, false); // fires LevelEvent.Save, which writes legacy saved data
            var dir = w.access().legacyDataDir().resolve("dimension");
            var back = (SmokeData) new legacybridge.v1122.net.minecraft.world.storage.MapStorage(dir).func_75742_a(SmokeData.class, d.field_76190_i);
            return back == null ? "not reloaded from " + dir : "reloaded " + back.n + " from " + dir;
        } catch (Throwable t) {
            LegacyBridgeMod.LOG.error("SMOKE worldgen: saved data failed", t);
            return "failed: " + t;
        }
    }

    static void finish() {
        if (RESULT.containsKey("error")) { RESULT.put("status", "setup failed"); return; }
        RESULT.put("savedData", savedData());
        var counts = count(new BlockPos(cx * 16, level.getMinY(), cz * 16), new BlockPos(cx * 16 + 31, 100, cz * 16 + 31));
        RESULT.put("ic2BlocksInNewChunks", counts.toString());
        for (int dx = 0; dx <= 2; dx++) for (int dz = 0; dz <= 2; dz++) level.setChunkForced(cx + dx, cz + dz, false);
        // copper, lead, tin and uranium ore (ic2:resource 1..4) must all generate, not just any one
        boolean ores = java.util.stream.IntStream.rangeClosed(1, 4).allMatch(m -> counts.containsKey("ic2:resource@" + m));
        boolean tree = RESULT.getOrDefault("rubberTree", "").contains("ic2:rubber_wood");
        boolean resin = RESULT.getOrDefault("treetap", "").contains("ic2:misc_resource");
        boolean survival = !RESULT.getOrDefault("resinRegrows", "").endsWith(" 3000 random ticks") && !RESULT.getOrDefault("saplingGrows", "").contains("sapling")
                && !RESULT.getOrDefault("leavesDropSaplings", "0 ").startsWith("0 ") && RESULT.getOrDefault("miningTags", "").contains("ic2:resource pickaxe")
                && !RESULT.getOrDefault("leavesDecay", "0 ").startsWith("0 ") && !RESULT.getOrDefault("resinModel", "null").equals("null")
                && RESULT.getOrDefault("copperOreMining", "").matches("0\\.0[0-9]+ per tick.*")
                && RESULT.getOrDefault("savedData", "").startsWith("reloaded 42");
        RESULT.put("status", ores && tree && resin && survival ? "ok" : (survival ? "" : "survival cycle incomplete; ") + (ores ? "" : "no IC2 ores generated; ") + (tree ? "" : "no rubber tree grown; ") + (resin ? "" : "treetap gave no resin"));
    }

    private static Map<String, Integer> count(BlockPos from, BlockPos to) {
        Map<String, Integer> out = new TreeMap<>();
        for (BlockPos p : BlockPos.betweenClosed(from, to)) {
            var s = level.getBlockState(p);
            if (!(s.getBlock() instanceof LegacyBridgeBlock b)) continue;
            out.merge(BuiltInRegistries.BLOCK.getKey(b) + "@" + s.getValue(b.meta()), 1, Integer::sum);
            out.merge("y" + (p.getY() >> 4 << 4), 1, Integer::sum); // where they are, by 16-block band
        }
        return out;
    }
}
