package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test for BuildCraft's quarry powered by IC2 EU through Energy Converters, all by the mods' own code (D20 note
 * "quarry"): an IC2 generator feeds an EC EU consumer, which fills an EC energy bridge, which an EC MJ producer pushes
 * into the quarry. The quarry sits on a mass of stone and must build its frame and mine some of it. Skipped (status ok,
 * "skipped") when BuildCraft or Energy Converters isn't loaded. Only in smoke mode.
 */
final class LegacySmokeBuildCraft {
    private LegacySmokeBuildCraft() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static Object quarry, bridge, consumer;
    static BlockPos quarryPos;
    private static BlockPos minPos, maxPos;
    private static int stoneStart, deepslatePlaced;
    private static long bestBattery;
    private static double bestBridge;

    private static boolean present(String ns, String path) { return BuiltInRegistries.ITEM.containsKey(Identifier.fromNamespaceAndPath(ns, path)); }

    private static Object place(BlockPos pos, String ns, String path, int meta) {
        var item = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ns, path));
        return LegacySmokeMachines.place(level, pos, item, (legacybridge.v1122.net.minecraft.item.ItemBlock) item.legacy(), meta);
    }

    static void start(ServerLevel l) {
        start(l, new BlockPos(600, l.getMaxY() - 80, 600), false); // above any terrain
        if (!RESULT.containsKey("status")) LegacySmokeBuildCraftParts.start(l);
    }

    private static int airAbove = 14;
    private static int breakEffectsStart;

    /**
     * The setup with its first generator at gen. The stone mass spans gen-20..gen+40 in x, gen±20 in z and the 12 blocks
     * below; compact (the multiplayer test): only the dig area, 3 blocks deep (about 2,000 blocks changed instead of 67,000,
     * which a client takes seconds to take in).
     */
    static void start(ServerLevel l, BlockPos gen, boolean compact) {
        level = l;
        if (!present("buildcraftbuilders", "quarry") || !present("energyconverters", "energy_bridge")) { RESULT.put("status", "ok"); RESULT.put("note", "skipped: BuildCraft or Energy Converters not loaded"); return; }
        try {
            int y = gen.getY();
            quarryPos = gen.east(4);
            minPos = compact ? gen.offset(-1, -3, -6) : gen.offset(-20, -12, -20);
            maxPos = compact ? gen.offset(16, -1, 6) : gen.offset(40, -1, 20);
            airAbove = compact ? 7 : 14;
            for (int cx = minPos.getX() >> 4; cx <= maxPos.getX() >> 4; cx++) for (int cz = minPos.getZ() >> 4; cz <= maxPos.getZ() >> 4; cz++) l.setChunkForced(cx, cz, true);
            // the smoke world is kept between runs: a fresh stone mass with clear air above it, nothing else
            for (BlockPos p : BlockPos.betweenClosed(minPos, maxPos.offset(0, airAbove, 0)))
                l.setBlock(p, p.getY() < y ? Blocks.STONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
            for (var e : l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(minPos.getX() - 2, minPos.getY() - 2, minPos.getZ() - 2, maxPos.getX() + 3, maxPos.getY() + 17, maxPos.getZ() + 3))) e.discard(); // drops left by earlier runs
            stoneStart = stone();
            breakEffectsStart = NeoForgeWorldAccess.BREAK_EFFECTS.get();
            var ic2te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("ic2", "te"));
            // four generators around the consumer (its other faces) so the quarry gets through its frame within the smoke's time
            var ib = (legacybridge.v1122.net.minecraft.item.ItemBlock) ic2te.legacy();
            int genMeta = LegacySmokeMachines.variant(ib, "ic2.te.generator");
            for (BlockPos gp : new BlockPos[] {gen, gen.east().north(), gen.east().south(), gen.east().above()}) {
                var generator = LegacySmokeMachines.place(l, gp, ic2te, ib, genMeta);
                LegacySmokeMachines.slot(generator, "fuelSlot").getClass().getMethod("put", legacybridge.v1122.net.minecraft.item.ItemStack.class)
                        .invoke(LegacySmokeMachines.slot(generator, "fuelSlot"), new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, 64));
            }
            consumer = place(gen.east(), "energyconverters", "energy_consumer_eu", 0);
            bridge = place(gen.east(2), "energyconverters", "energy_bridge", 0);
            var producer = place(gen.east(3), "energyconverters", "energy_producer_mj", 0);
            // BuildCraft's quarry reads the placer's facing (onPlacedBy): a player stands west of it looking east: the quarry faces back at them and digs on its far side, east, away from the machines
            var player = net.neoforged.neoforge.common.util.FakePlayerFactory.get(l, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("1e9ac4b0-0b0a-4b0a-9b0a-0b0a0b0a0b0b"), "[LegacyBridgeQuarry]"));
            player.snapTo(quarryPos.getX() - 3.5, quarryPos.getY(), quarryPos.getZ() + 0.5, -90F, 0F);
            var qitem = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("buildcraftbuilders", "quarry"));
            var qlegacy = (legacybridge.v1122.net.minecraft.item.ItemBlock) qitem.legacy();
            l.setBlock(quarryPos, ((LegacyBridgeBlock) qitem.getBlock()).defaultBlockState(), 3);
            LegacyMachines.placeLegacy(l, quarryPos, net.minecraft.core.Direction.UP, qlegacy, new legacybridge.v1122.net.minecraft.item.ItemStack(qlegacy, 1, 0), player);
            l.setBlock(quarryPos.above(), Blocks.CHEST.defaultBlockState(), 3); // a vanilla chest on top: the quarry puts what it mines there (modern inventory, LegacyModernInventory)
            quarry = LegacyWorlds.get(l).func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos(quarryPos.getX(), quarryPos.getY(), quarryPos.getZ()));
            var fb = LegacySmokeMachines.slot(quarry, "frameBox");
            if (!compact) deepslate((legacybridge.v1122.net.minecraft.util.math.BlockPos) LegacyMenus.method(fb, "min").invoke(fb), (legacybridge.v1122.net.minecraft.util.math.BlockPos) LegacyMenus.method(fb, "max").invoke(fb), y - 1);
            RESULT.put("quarryState", String.valueOf(l.getBlockState(quarryPos)) + " legacy " + LegacyWorlds.get(l).func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(quarryPos.getX(), quarryPos.getY(), quarryPos.getZ())));
            RESULT.put("frameBox", LegacyMenus.method(fb, "min").invoke(fb) + " .. " + LegacyMenus.method(fb, "max").invoke(fb));
            RESULT.put("tiles", consumer + ", " + bridge + ", " + producer + ", " + quarry);
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE buildcraft: setup failed", t);
        }
    }

    /** Items and blocks 1.12.2 never had, where the quarry digs: cobbled deepslate lying there, and every other block of the top layer deepslate (its drop, a null stack, once stopped the quarry for good). */
    private static void deepslate(legacybridge.v1122.net.minecraft.util.math.BlockPos min, legacybridge.v1122.net.minecraft.util.math.BlockPos max, int y) {
        for (int x = min.func_177958_n() + 1; x < max.func_177958_n(); x++)
            for (int z = min.func_177952_p() + 1; z < max.func_177952_p(); z++) {
                if ((x + z & 1) == 0) { level.setBlock(new BlockPos(x, y, z), Blocks.DEEPSLATE.defaultBlockState(), 2); deepslatePlaced++; continue; }
                var item = new net.minecraft.world.entity.item.ItemEntity(level, x + 0.5, y + 1, z + 0.5, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLED_DEEPSLATE), 0, 0, 0);
                item.setUnlimitedLifetime();
                level.addFreshEntity(item);
            }
        stoneStart = stone();
    }

    private static int stone() {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(minPos, maxPos)) if (level.getBlockState(p).is(Blocks.STONE)) n++;
        return n;
    }

    /** Every server tick: the energy on its way (bridge) and the quarry's battery, at their highest. */
    static void tick() {
        LegacySmokeBuildCraftParts.tick();
        if (quarry == null) return;
        try {
            bestBridge = Math.max(bestBridge, (Double) LegacyMenus.method(bridge, "getStoredEnergy").invoke(bridge));
            var battery = LegacySmokeMachines.slot(quarry, "battery");
            bestBattery = Math.max(bestBattery, ((Number) LegacyMenus.method(battery, "getStored").invoke(battery)).longValue());
        } catch (ReflectiveOperationException ignored) { }
    }

    static void finish() {
        if (RESULT.containsKey("status")) return;
        if (RESULT.containsKey("error") || quarry == null) { RESULT.put("status", "setup failed: " + RESULT.get("error")); return; }
        LegacySmokeBuildCraftParts.finish();
        try {
            int mined = stoneStart - stone();
            int frames = 0;
            for (BlockPos p : BlockPos.betweenClosed(minPos, maxPos.offset(0, airAbove, 0)))
                if (BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().equals("frame")) frames++;
            RESULT.put("stoneMined", mined + " of " + stoneStart);
            int inChest = 0, cobble = 0;
            if (level.getBlockEntity(quarryPos.above()) instanceof net.minecraft.world.Container c)
                for (int i = 0; i < c.getContainerSize(); i++) {
                    inChest += c.getItem(i).getCount();
                    if (c.getItem(i).is(net.minecraft.world.item.Items.COBBLESTONE)) cobble += c.getItem(i).getCount();
                }
            int deepslate = 0;
            for (BlockPos p : BlockPos.betweenClosed(minPos, maxPos)) if (level.getBlockState(p).is(Blocks.DEEPSLATE)) deepslate++;
            int deepslateMined = deepslatePlaced - deepslate;
            RESULT.put("deepslate", deepslateMined + " of " + deepslatePlaced + " deepslate blocks mined among dropped cobbled deepslate; cobblestone in the chest " + cobble);
            RESULT.put("itemsInChest", String.valueOf(inChest));
            RESULT.put("frameBlocks", String.valueOf(frames));
            RESULT.put("bridgeEnergyPeak", String.valueOf(bestBridge));
            RESULT.put("quarryBatteryPeak", String.valueOf(bestBattery));
            RESULT.put("framePosesToBuild", String.valueOf(((java.util.List<?>) LegacySmokeMachines.slot(quarry, "framePoses")).size()));
            RESULT.put("task", String.valueOf(LegacySmokeMachines.slot(quarry, "currentTask")));
            int heard = NeoForgeWorldAccess.BREAK_EFFECTS.get() - breakEffectsStart; // break sound + particles (playEvent 2001), as 1.12.2's destroyBlock
            RESULT.put("breakEffects", String.valueOf(heard));
            RESULT.put("status", bestBridge <= 0 ? "no EU reached the energy bridge"
                    : bestBattery <= 0 ? "no MJ reached the quarry"
                    : frames <= 0 ? "the quarry built no frame"
                    : mined <= 0 ? "the quarry mined nothing"
                    : inChest <= 0 ? "nothing the quarry mined reached the chest on it"
                    : deepslatePlaced > 0 && (deepslateMined <= 0 || cobble <= 0) ? "deepslate in the quarry's area: " + RESULT.get("deepslate")
                    : heard <= 0 ? "the quarry mined silently (no break sound or particles)"
                    : !LegacySmokeBuildCraftParts.FAILED.isEmpty() ? "failed: " + LegacySmokeBuildCraftParts.FAILED : "ok");
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
        }
    }
}
