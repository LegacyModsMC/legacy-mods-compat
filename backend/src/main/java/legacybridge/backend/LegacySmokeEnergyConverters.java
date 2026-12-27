package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Energy Converters 1.3.7.30 (docs/ENERGYCONVERTERS-COMPLETION.md), through its own code, with its default ratios
 * (1 EU = 4 bridge units, 1 FE = 1, 1 MJ = 15). Each row of blocks is checked by conservation: what went in equals what
 * came out plus what waits in bridges and buffers, in bridge units.
 * - euToFe: BatBox -> EU consumer -> bridge -> FE producer -> a modern FE machine (a lectern given the modern energy
 *   capability, smoke only): legacy FE reaches modern blocks.
 * - feToEu: the smoke pushes FE into the FE consumer through the modern energy capability, as a modern cable would
 *   (a rolled-back transaction must change nothing) -> bridge -> EU producer -> BatBox; a modern cable pulls FE out of
 *   an FE producer.
 * - mj: BatBox -> EU consumer -> bridge -> MJ producer -> MJ consumer -> bridge -> EU producer -> BatBox.
 * - tiers: EU consumers and producers LV..IV take/offer at most 32/128/512/2048/8192 EU/t with sink/source tier 1..5.
 * - recipes: every EC block (all tiers) crafts. Skipped (ok) without Energy Converters or IC2.
 */
final class LegacySmokeEnergyConverters {
    private LegacySmokeEnergyConverters() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static final BlockPos BASE = new BlockPos(832, 0, 832);
    private static final double EU = 4, MJ = 15; // EnergyConvertersConfig defaults
    private static final int PUSH_FE = 400;
    private static final Map<BlockPos, SimpleEnergyHandler> MODERN = new java.util.concurrent.ConcurrentHashMap<>();

    private static ServerLevel level;
    private static Object boxA, bridgeA, boxB, bridgeB, producerB, boxC1, bridgeC1, bridgeC2, producerC, boxC2;
    private static BlockPos sinkA, consumerB;
    private static final Object[] consumers = new Object[5], producers = new Object[5];
    private static long pushedB;
    private static String failed;

    /** A lectern is a modern FE machine in the smoke world (the backend's dev run has no modern energy mod). */
    static void register(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent e) {
        e.registerBlock(Capabilities.Energy.BLOCK, (l, pos, state, be, side) -> MODERN.computeIfAbsent(pos.immutable(), p -> new SimpleEnergyHandler(1_000_000)), Blocks.LECTERN);
    }

    private static Identifier id(String ns, String path) { return Identifier.fromNamespaceAndPath(ns, path); }

    private static BlockPos at(int dx, int dz) { return BASE.offset(dx, level.getMaxY() - 30, dz); }

    private static Object place(BlockPos pos, String ns, String item, int meta) {
        var b = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id(ns, item));
        return LegacySmokeMachines.place(level, pos, b, (legacybridge.v1122.net.minecraft.item.ItemBlock) b.legacy(), meta);
    }

    private static Object ec(BlockPos pos, String item, int meta) { return place(pos, "energyconverters", item, meta); }

    /** A BatBox facing east (it gives EU on its front only, takes it on the other faces), holding eu. */
    private static Object batbox(BlockPos pos, double eu) throws ReflectiveOperationException {
        var te = (LegacyBridgeBlockItem) BuiltInRegistries.ITEM.getValue(id("ic2", "te"));
        Object box = place(pos, "ic2", "te", LegacySmokeMachines.variant(te.legacy(), "ic2.te.batbox"));
        var m = LegacyMenus.method(box, "setFacing", legacybridge.v1122.net.minecraft.util.EnumFacing.class);
        m.setAccessible(true);
        m.invoke(box, legacybridge.v1122.net.minecraft.util.EnumFacing.EAST);
        if (eu > 0) { Object energy = LegacySmokeMachines.slot(box, "energy"); energy.getClass().getMethod("addEnergy", double.class).invoke(energy, eu); }
        return box;
    }

    private static double num(Object te, String method) throws ReflectiveOperationException { return ((Number) LegacyMenus.method(te, method).invoke(te)).doubleValue(); }
    private static double stored(Object box) throws ReflectiveOperationException { return num(box, "getStored"); }
    private static double bridge(Object b) throws ReflectiveOperationException { return num(b, "getStoredEnergy"); }
    private static double buffer(Object producer) throws ReflectiveOperationException { return ((Number) LegacySmokeMachines.slot(producer, "internalBuffer")).doubleValue(); }

    static void run(ServerLevel l) {
        if (BuiltInRegistries.ITEM.getOptional(id("energyconverters", "energy_bridge")).isEmpty() || BuiltInRegistries.ITEM.getOptional(id("ic2", "te")).isEmpty()) {
            RESULT.put("status", "ok"); RESULT.put("note", "skipped: Energy Converters or IC2 not loaded"); return;
        }
        level = l;
        try {
            for (int cx = (BASE.getX() - 2) >> 4; cx <= (BASE.getX() + 12) >> 4; cx++) level.setChunkForced(cx, BASE.getZ() >> 4, true);
            for (var p : BlockPos.betweenClosed(at(-1, -1), at(10, 12))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            failed = recipes();
            // row A, z 0: EU -> FE -> a modern machine
            boxA = batbox(at(0, 0), 40000);
            ec(at(1, 0), "energy_consumer_eu", 0);
            bridgeA = ec(at(2, 0), "energy_bridge", 0);
            ec(at(3, 0), "energy_producer_fe", 0);
            sinkA = at(4, 0);
            MODERN.remove(sinkA);
            level.setBlock(sinkA, Blocks.LECTERN.defaultBlockState(), 3);
            // row B, z 3: modern FE -> EU
            consumerB = at(0, 3);
            ec(consumerB, "energy_consumer_fe", 0);
            bridgeB = ec(at(1, 3), "energy_bridge", 0);
            producerB = ec(at(2, 3), "energy_producer_eu", 0);
            boxB = batbox(at(3, 3), 0);
            String tx = transactions();
            if (failed == null) failed = tx;
            // row C, z 6: EU -> MJ -> EU
            boxC1 = batbox(at(0, 6), 40000);
            ec(at(1, 6), "energy_consumer_eu", 0);
            bridgeC1 = ec(at(2, 6), "energy_bridge", 0);
            ec(at(3, 6), "energy_producer_mj", 0);
            ec(at(4, 6), "energy_consumer_mj", 0);
            bridgeC2 = ec(at(5, 6), "energy_bridge", 0);
            producerC = ec(at(6, 6), "energy_producer_eu", 0);
            boxC2 = batbox(at(7, 6), 0);
            // row D, z 9 and 11: every tier alone
            for (int t = 0; t < 5; t++) { consumers[t] = ec(at(t * 2, 9), "energy_consumer_eu", t); producers[t] = ec(at(t * 2, 11), "energy_producer_eu", t); }
        } catch (Throwable t) {
            error(t);
        }
    }

    /** A modern cable's view: a rolled-back insert changes nothing, a committed one fills the bridge; a cable pulls FE from an FE producer. */
    private static String transactions() throws ReflectiveOperationException {
        var in = level.getCapability(Capabilities.Energy.BLOCK, consumerB, Direction.WEST);
        if (in == null) { RESULT.put("modernCapability", "the FE consumer has no modern energy capability"); return "modernCapability"; }
        int simulated;
        try (var t = Transaction.openRoot()) { simulated = in.insert(1000, t); }
        double afterRollback = bridge(bridgeB);
        int committed;
        try (var t = Transaction.openRoot()) { committed = in.insert(1000, t); t.commit(); }
        pushedB += committed;
        double afterCommit = bridge(bridgeB);
        RESULT.put("modernCapability", "FE consumer: rolled-back insert " + simulated + " -> bridge " + afterRollback + "; committed " + committed + " -> bridge " + afterCommit + " (capacity " + in.getCapacityAsLong() + ")");
        if (simulated != 1000 || afterRollback != 0 || committed != 1000 || afterCommit != 1000) return "modernCapability";
        // a cable pulls from an FE producer next to a bridge holding 1000
        BlockPos b = at(8, 0), p = at(9, 0);
        Object bridge = ec(b, "energy_bridge", 0);
        LegacyMenus.method(bridge, "addEnergy", double.class, boolean.class).invoke(bridge, 1000.0, false);
        ec(p, "energy_producer_fe", 0);
        var out = level.getCapability(Capabilities.Energy.BLOCK, p, Direction.EAST);
        int pulled;
        if (out == null) pulled = -1;
        else try (var t = Transaction.openRoot()) { pulled = out.extract(300, t); t.commit(); }
        RESULT.put("cablePulls", "FE producer gave a modern cable " + pulled + " FE; bridge left " + bridge(bridge));
        return pulled == 300 && bridge(bridge) == 700 ? null : "cablePulls";
    }

    private static void error(Throwable t) {
        Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
        RESULT.put("error", c.toString());
        LegacyBridgeMod.LOG.error("SMOKE energyconverters: check failed", c);
        failed = "error";
        level = null;
    }

    /** Every server tick: a modern cable offers PUSH_FE to row B's FE consumer. */
    static void tick() {
        if (level == null || consumerB == null) return;
        var in = level.getCapability(Capabilities.Energy.BLOCK, consumerB, Direction.WEST);
        if (in == null) return;
        try (var t = Transaction.openRoot()) { pushedB += in.insert(PUSH_FE, t); t.commit(); }
        catch (RuntimeException e) { error(e); }
    }

    /** Each EC block (every EU tier) crafts from its own recipe in the modern grid. */
    private static String recipes() {
        Map<String, String> out = new LinkedHashMap<>();
        boolean ok = true;
        java.util.List<String> want = new java.util.ArrayList<>(java.util.List.of("energyconverters:energy_bridge@0", "energyconverters:energy_consumer_fe@0",
                "energyconverters:energy_producer_fe@0", "energyconverters:energy_consumer_mj@0", "energyconverters:energy_producer_mj@0"));
        for (int t = 0; t < 5; t++) { want.add("energyconverters:energy_consumer_eu@" + t); want.add("energyconverters:energy_producer_eu@" + t); }
        for (String w : want) {
            String got = "no recipe";
            for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValues()) {
                if (!(o instanceof legacybridge.v1122.net.minecraft.item.crafting.IRecipe r)) continue;
                var res = r.func_77571_b();
                if (res == null || res.func_190926_b() || !LegacySmokeRecipes.stackName(LegacyStacks.toModern(res)).startsWith(w + "x")) continue;
                try { got = LegacySmokeRecipes.craft(level, LegacySmokeRecipes.grid(r), null); }
                catch (RuntimeException | ReflectiveOperationException e) { got = "error " + e; }
                if (got.startsWith(w + "x")) break;
            }
            boolean crafted = got.startsWith(w + "x");
            ok &= crafted;
            out.put(w, crafted ? "ok" : got);
        }
        RESULT.put("recipes", out.toString());
        return ok ? null : "recipes";
    }

    private static boolean near(double a, double b) { return Math.abs(a - b) <= Math.max(2, Math.abs(b) * 0.001); }

    static void finish() {
        if (level == null) { RESULT.putIfAbsent("status", failed == null ? "ok" : failed + " failed"); return; }
        try {
            // A: 4 x EU out of the BatBox = bridge + FE in the modern machine
            double euA = 40000 - stored(boxA), feA = MODERN.containsKey(sinkA) ? MODERN.get(sinkA).getAmountAsLong() : -1, brA = bridge(bridgeA);
            RESULT.put("euToFe", euA + " EU left the BatBox -> " + feA + " FE in the modern machine + " + brA + " in the bridge (want " + EU * euA + ")");
            boolean a = euA > 0 && feA > 0 && near(EU * euA, feA + brA);
            // B: FE pushed = bridge + 4 x (EU in the BatBox + producer buffer)
            double euB = stored(boxB), bufB = buffer(producerB), brB = bridge(bridgeB);
            RESULT.put("feToEu", pushedB + " FE pushed -> " + euB + " EU in the BatBox + " + bufB + " EU buffered + " + brB + " in the bridge (want " + pushedB + ")");
            boolean b = euB > 0 && near(pushedB, brB + EU * (euB + bufB));
            // C: 4 x EU out = both bridges + 4 x (EU in + buffer); MJ crossed in between (whole micro-MJ: allow rounding)
            double euC = 40000 - stored(boxC1), inC = stored(boxC2), bufC = buffer(producerC), br1 = bridge(bridgeC1), br2 = bridge(bridgeC2);
            RESULT.put("mj", euC + " EU out -> MJ -> " + inC + " EU in + " + bufC + " buffered; bridges " + br1 + " / " + br2 + " (want " + EU * euC + " units in all)");
            boolean c = euC > 0 && inC > 0 && Math.abs(EU * euC - (br1 + br2 + EU * (inC + bufC))) <= Math.max(MJ, EU * euC * 0.01);
            // D: tiers
            StringBuilder ts = new StringBuilder();
            boolean d = true;
            for (int t = 0; t < 5; t++) {
                double max = 32 * Math.pow(4, t);
                double cMax = ((Number) LegacySmokeMachines.slot(consumers[t], "tierEnergyMax")).doubleValue(), pMax = ((Number) LegacySmokeMachines.slot(producers[t], "maxEnergyUnits")).doubleValue();
                int sink = (int) num(consumers[t], "getSinkTier"), source = (int) num(producers[t], "getSourceTier");
                ts.append("tier ").append(t + 1).append(": consumer ").append(cMax).append(" (sink ").append(sink).append("), producer ").append(pMax).append(" (source ").append(source).append("); ");
                d &= cMax == max && pMax == max && sink == t + 1 && source == t + 1;
            }
            RESULT.put("tiers", ts.toString().trim());
            if (failed == null && !a) failed = "euToFe";
            if (failed == null && !b) failed = "feToEu";
            if (failed == null && !c) failed = "mj";
            if (failed == null && !d) failed = "tiers";
        } catch (Throwable t) {
            Throwable c = t instanceof java.lang.reflect.InvocationTargetException ite && ite.getCause() != null ? ite.getCause() : t;
            RESULT.put("error", c.toString());
            if (failed == null) failed = "error";
        }
        RESULT.put("status", failed == null ? "ok" : failed + " failed");
    }
}
