package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke test for IC2's nuclear reactor, run by IC2's own code (D20 note "nuclear reactor"). A reactor with uranium rods,
 * a heat vent and a heat exchanger, a redstone block on top and an MFE beside it: EU reaches the MFE, the hull and the
 * components heat up, the rods deplete. A second reactor far away, preheated near its limit with no cooling, must go
 * over and explode by IC2's rules. Only in smoke mode.
 */
final class LegacySmokeReactor {
    private LegacySmokeReactor() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static Object reactor, mfe, hot;
    private static BlockPos hotPos;
    private static int hotStartHeat, hotMaxHeat, hotPeak;
    private static float maxOutput;

    static void start(ServerLevel l) {
        level = l;
        try {
            int y = l.getMaxY() - 40;
            BlockPos pos = new BlockPos(168, y, 168);
            hotPos = new BlockPos(-4088, y, 4104); // far from everything else: it explodes
            l.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
            l.setChunkForced(hotPos.getX() >> 4, hotPos.getZ() >> 4, true);
            for (BlockPos p : BlockPos.betweenClosed(pos.offset(-1, -1, -1), pos.offset(2, 2, 1))) l.setBlock(p, Blocks.AIR.defaultBlockState(), 3); // the smoke world is kept between runs
            for (BlockPos p : BlockPos.betweenClosed(hotPos.offset(-2, -1, -2), hotPos.offset(2, 1, 2))) l.setBlock(p, p.getY() < hotPos.getY() ? Blocks.DIRT.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3); // a dirt floor for the blast
            var te = (LegacyBridgeBlockItem) net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"));
            var ib = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
            int reactorMeta = LegacySmokeMachines.variant(ib, "ic2.te.nuclear_reactor");
            reactor = LegacySmokeMachines.place(l, pos, te, ib, reactorMeta);
            mfe = LegacySmokeMachines.place(l, pos.east(), te, ib, LegacySmokeMachines.variant(ib, "ic2.te.mfe"));
            RESULT.put("reactor", String.valueOf(reactor));
            RESULT.put("mfe", String.valueOf(mfe) + ", facing " + call(mfe, "getFacing"));
            // IReactor coordinates: column x (3 without chambers), row y (6). A rod feeding a vent, a rod alone (its heat goes
            // to the hull), and a heat exchanger that pulls hull heat into itself.
            put(reactor, 0, 0, "uranium_fuel_rod");
            put(reactor, 1, 0, "heat_vent");
            put(reactor, 0, 3, "uranium_fuel_rod");
            put(reactor, 2, 5, "heat_exchanger");
            l.setBlock(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            RESULT.put("reactorSize", String.valueOf(call(reactor, "getReactorSize")));
            // the hot reactor: one rod, no cooling, already near its limit (IC2 only runs a reactor with a redstone signal)
            hot = LegacySmokeMachines.place(l, hotPos, te, ib, reactorMeta);
            put(hot, 1, 2, "uranium_fuel_rod");
            l.setBlock(hotPos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
            hotMaxHeat = (Integer) call(hot, "getMaxHeat");
            hotStartHeat = hotMaxHeat - 30;
            LegacyMenus.method(hot, "setHeat", int.class).invoke(hot, hotStartHeat);
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE reactor: setup failed", t);
        }
    }

    /** Every server tick: the highest output and the hot reactor's highest heat while it stands. */
    static void tick() {
        try {
            if (reactor != null) maxOutput = Math.max(maxOutput, (Float) call(reactor, "getReactorEnergyOutput"));
            if (hot != null && level.getBlockEntity(hotPos) instanceof LegacyBridgeBlockEntity) hotPeak = Math.max(hotPeak, (Integer) call(hot, "getHeat"));
        } catch (ReflectiveOperationException ignored) { }
    }

    static void finish() {
        if (RESULT.containsKey("error")) { RESULT.put("status", "setup failed: " + RESULT.get("error")); return; }
        try {
            int hull = (Integer) call(reactor, "getHeat");
            RESULT.put("hullHeat", hull + " of " + call(reactor, "getMaxHeat"));
            RESULT.put("maxOutputPerReactorTick", String.valueOf(maxOutput));
            RESULT.put("euPerTick", String.valueOf(call(reactor, "getReactorEUEnergyOutput")));
            double stored = (Double) LegacyMenus.method(LegacySmokeMachines.slot(mfe, "energy"), "getEnergy").invoke(LegacySmokeMachines.slot(mfe, "energy"));
            RESULT.put("mfeEnergy", String.valueOf(stored));
            int rodDamage = damage(0, 0), lonerDamage = damage(0, 3), vent = damage(1, 0), exchanger = damage(2, 5);
            RESULT.put("components", "rod(0,0) " + rodDamage + ", rod(0,3) " + lonerDamage + ", vent heat " + vent + ", exchanger heat " + exchanger);
            boolean hotGone = !(level.getBlockEntity(hotPos) instanceof LegacyBridgeBlockEntity);
            int floorGone = 0;
            for (BlockPos p : BlockPos.betweenClosed(hotPos.offset(-2, -1, -2), hotPos.offset(2, -1, 2))) if (!level.getBlockState(p).is(Blocks.DIRT)) floorGone++;
            RESULT.put("hotReactor", "start heat " + hotStartHeat + " of " + hotMaxHeat + ", peak " + hotPeak + ", block now " + level.getBlockState(hotPos).getBlock() + ", floor dirt blown away " + floorGone + " of 25"
                    + (hotGone ? "" : ", heat " + call(hot, "getHeat")));
            String fail = maxOutput <= 0 ? "the reactor produced no output"
                    : stored <= 0 ? "no EU reached the MFE"
                    : hull <= 0 ? "the hull didn't heat up"
                    : rodDamage <= 0 || lonerDamage <= 0 ? "the fuel rods didn't deplete"
                    : exchanger <= 0 ? "the heat exchanger took no heat"
                    : !hotGone ? "the reactor over its heat limit didn't melt down"
                    : floorGone == 0 ? "the melted reactor's explosion broke nothing" : null;
            RESULT.put("status", fail == null ? "ok" : fail);
        } catch (Throwable t) {
            RESULT.put("status", "error: " + t);
        }
    }

    static void put(Object r, int x, int y, String item) throws ReflectiveOperationException {
        var i = (legacybridge.v1122.net.minecraft.item.Item) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.ITEMS
                .getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("ic2", item));
        LegacyMenus.method(r, "setItemAt", int.class, int.class, legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(r, x, y, new legacybridge.v1122.net.minecraft.item.ItemStack(i));
    }

    /** A component's used-up amount: IC2's gradual damage (rods: seconds burnt, heat parts: heat held). */
    private static int damage(int x, int y) throws ReflectiveOperationException {
        var s = (legacybridge.v1122.net.minecraft.item.ItemStack) LegacyMenus.method(reactor, "getItemAt", int.class, int.class).invoke(reactor, x, y);
        if (s == null || s.func_190926_b()) return -1;
        return (Integer) LegacyMenus.method(s.func_77973_b(), "getCustomDamage", legacybridge.v1122.net.minecraft.item.ItemStack.class).invoke(s.func_77973_b(), s);
    }

    private static Object call(Object o, String name) throws ReflectiveOperationException { return LegacyMenus.method(o, name).invoke(o); }
}
