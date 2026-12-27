package legacybridge.backend;

import legacybridge.v1122.net.minecraftforge.fluids.FluidRegistry;
import legacybridge.v1122.net.minecraftforge.fluids.FluidStack;
import legacybridge.v1122.net.minecraftforge.fluids.capability.CapabilityFluidHandler;
import legacybridge.v1122.net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Smoke: fluids through IC2's own code (D20 fluid bridge). A geothermal generator fed lava through its 1.12.2 fluid
 * capability, an empty cell filled from a water source by right-click, and a powered pump on water.
 */
final class LegacySmokeFluids {
    private LegacySmokeFluids() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    private static ServerLevel level;
    private static Object geo, pump;
    private static BlockPos base;

    static void start(ServerLevel l) {
        level = l;
        base = new BlockPos(160, l.getMaxY() - 30, 160);
        l.setChunkForced(base.getX() >> 4, base.getZ() >> 4, true);
        try {
            for (int dx = -1; dx <= 6; dx++) for (int dz = -1; dz <= 2; dz++) {
                l.setBlock(base.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                for (int dy = 0; dy < 4; dy++) l.setBlock(base.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
            }
            var te = (LegacyBridgeBlockItem) net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"));
            var legacyItem = (legacybridge.v1122.net.minecraft.item.ItemBlock) te.legacy();
            // geothermal generator: lava in through its fluid capability (what pipes and other mods use)
            geo = LegacySmokeMachines.place(l, base, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.geo_generator"));
            var handler = handler(geo);
            RESULT.put("geoLavaFilled", handler == null ? "no fluid capability" : String.valueOf(handler.fill(new FluidStack(FluidRegistry.LAVA, 2000), true)));
            // the modern side (other mods' pipes and tanks): IC2's tank through the modern fluid capability, rolled back then committed
            var modernHandler = l.getCapability(net.neoforged.neoforge.capabilities.Capabilities.Fluid.BLOCK, base, net.minecraft.core.Direction.UP);
            if (modernHandler == null) RESULT.put("modernCapability", "none");
            else {
                var lavaRes = net.neoforged.neoforge.transfer.fluid.FluidResource.of(net.minecraft.world.level.material.Fluids.LAVA);
                int rolledBack, committed;
                try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) { rolledBack = modernHandler.insert(lavaRes, 1000, tx); }
                String afterRollback = describe(handler(geo));
                try (var tx = net.neoforged.neoforge.transfer.transaction.Transaction.openRoot()) { committed = modernHandler.insert(lavaRes, 1000, tx); tx.commit(); }
                RESULT.put("modernCapability", "insert " + rolledBack + " rolled back -> " + afterRollback + "; insert " + committed + " committed -> " + describe(handler(geo))
                        + "; slot 0 " + modernHandler.getResource(0) + " " + modernHandler.getAmountAsLong(0));
            }
            var ids = new StringBuilder();
            for (var b : LegacyFluids.all()) ids.append(b.id()).append(' ');
            RESULT.put("modernFluids", LegacyFluids.all().size() + ": " + ids.toString().trim());
            // an empty cell right-clicked on a water source
            BlockPos water = base.offset(3, 0, 0);
            l.setBlock(water, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(l);
            fake.snapTo(water.getX() + 0.5, water.getY() + 1.2, water.getZ() + 0.5, 0F, 90F);
            for (String id : new String[] {"cell", "fluid_cell"}) { // as a player clicks: the ray passes the water and hits the block under it
                l.setBlock(water, net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
                var cell = LegacyContent.stack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", id)), 0);
                fake.getInventory().clearContent();
                fake.setItemInHand(InteractionHand.MAIN_HAND, cell);
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(water.below()).add(0, 0.5, 0), net.minecraft.core.Direction.UP, water.below(), false);
                var used = fake.gameMode.useItemOn(fake, l, cell, InteractionHand.MAIN_HAND, hit);
                var items = new StringBuilder();
                for (var s : fake.getInventory().getNonEquipmentItems()) if (!s.isEmpty()) items.append(s).append(s.getComponentsPatch()).append(' ');
                RESULT.put(id + "OnWater", used + " -> " + items + "; water now " + l.getBlockState(water).getBlock());
            }
            // vanilla buckets on an IC2 tank: a water bucket empties into it, an empty bucket takes the water back
            BlockPos tankPos = base.offset(0, 0, 2);
            var tank = LegacySmokeMachines.place(l, tankPos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.tank"));
            for (var bucket : new net.minecraft.world.item.Item[] {net.minecraft.world.item.Items.WATER_BUCKET, net.minecraft.world.item.Items.BUCKET}) {
                fake.getInventory().clearContent();
                fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
                fake.setItemInHand(InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(bucket));
                var hit = new net.minecraft.world.phys.BlockHitResult(net.minecraft.world.phys.Vec3.atCenterOf(tankPos), net.minecraft.core.Direction.NORTH, tankPos, false);
                var r = fake.gameMode.useItemOn(fake, l, fake.getMainHandItem(), InteractionHand.MAIN_HAND, hit);
                RESULT.put("tankWith_" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(bucket).getPath(), r.getClass().getSimpleName() + " -> hand " + fake.getMainHandItem() + ", tank " + (handler(tank) == null ? "no capability" : describe(handler(tank))));
            }
            // a pump with water below, given energy directly
            BlockPos pumpPos = base.offset(5, 0, 0);
            l.setBlock(pumpPos.below(), net.minecraft.world.level.block.Blocks.WATER.defaultBlockState(), 3);
            pump = LegacySmokeMachines.place(l, pumpPos, te, legacyItem, LegacySmokeMachines.variant(legacyItem, "ic2.te.pump"));
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE fluids: setup failed", t);
        }
        try { placeFluidBlocks(l); } catch (Throwable t) { RESULT.put("fluidBlockError", t.toString()); }
    }

    private static final Map<String, BlockPos> FLUID_AT = new LinkedHashMap<>();

    /** Placed legacy fluid blocks (BuildCraft oil, Tinkers slime): each source alone on a stone floor; finish() checks name, fluid state, collision, occlusion and flow. */
    private static void placeFluidBlocks(ServerLevel l) {
        int n = 0;
        for (String ns : new String[] {"buildcraftenergy", "tconstruct"})
            for (var b : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
                if (!(b instanceof LegacyBridgeBlock lb) || !(lb.legacy() instanceof legacybridge.v1122.net.minecraftforge.fluids.IFluidBlock) || !net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).getNamespace().equals(ns)) continue;
                BlockPos at = base.offset(8, 0, 4 + 5 * n++);
                for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) {
                    l.setBlock(at.offset(dx, -1, dz), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 3);
                    for (int dy = 0; dy < 3; dy++) l.setBlock(at.offset(dx, dy, dz), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                }
                l.setBlock(at, b.defaultBlockState(), 3);
                FLUID_AT.put(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).toString(), at);
                break;
            }
    }

    /** Why a placed legacy fluid block misbehaves, or null. */
    private static String fluidBlockFailure() {
        if (FLUID_AT.size() < 2) return "legacy fluid blocks placed: " + FLUID_AT.keySet();
        for (var e : FLUID_AT.entrySet()) {
            var pos = e.getValue();
            var state = level.getBlockState(pos);
            if (!state.getFluidState().isSource()) return e.getKey() + " has no source fluid state: " + state.getFluidState();
            if (!state.getBlock().getName().getString().matches("[A-Za-z].*") || state.getBlock().getName().getString().startsWith("block.")) return e.getKey() + " name is raw: " + state.getBlock().getName().getString();
            if (!state.getCollisionShape(level, pos).isEmpty()) return e.getKey() + " is solid";
            if (state.canOcclude()) return e.getKey() + " hides its neighbours' faces";
            int flowed = 0;
            for (var d : net.minecraft.core.Direction.Plane.HORIZONTAL) if (level.getBlockState(pos.relative(d)).getBlock() == state.getBlock()) flowed++;
            if (flowed == 0) return e.getKey() + " did not flow";
        }
        return null;
    }

    private static IFluidHandler handler(Object te) {
        var t = (legacybridge.v1122.net.minecraft.tileentity.TileEntity) te;
        return t != null && t.hasCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, legacybridge.v1122.net.minecraft.util.EnumFacing.UP)
                ? (IFluidHandler) t.getCapability(CapabilityFluidHandler.FLUID_HANDLER_CAPABILITY, legacybridge.v1122.net.minecraft.util.EnumFacing.UP) : null;
    }

    /** Every server tick until finish: keep the pump powered. */
    static void tick() {
        if (pump == null) return;
        try {
            Object energy = LegacySmokeMachines.slot(pump, "energy");
            energy.getClass().getMethod("addEnergy", double.class).invoke(energy, 20.0);
        } catch (ReflectiveOperationException | RuntimeException e) {
            RESULT.putIfAbsent("pumpEnergy", e.toString());
        }
    }

    static void finish() {
        try {
            var h = handler(geo);
            RESULT.put("geoTank", h == null ? "none" : describe(h));
            Object energy = geo == null ? null : LegacySmokeMachines.slot(geo, "energy");
            RESULT.put("geoEnergy", energy == null ? "none" : String.valueOf(energy.getClass().getMethod("getEnergy").invoke(energy)));
            var ph = handler(pump);
            RESULT.put("pumpTank", ph == null ? "no fluid capability" : describe(ph));
            RESULT.put("pumpWaterBelow", String.valueOf(level.getBlockState(base.offset(5, -1, 0)).getBlock()));
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
        }
        String fail = !"2000".equals(RESULT.get("geoLavaFilled")) ? "the geothermal generator took no lava through its fluid capability"
                : String.valueOf(RESULT.get("geoEnergy")).startsWith("0") || String.valueOf(RESULT.get("geoTank")).startsWith("lava 2000") ? "the geothermal generator burned no lava: " + RESULT.get("geoTank") + ", energy " + RESULT.get("geoEnergy")
                : !String.valueOf(RESULT.get("cellOnWater")).contains("strings=[1]") ? "an empty cell didn't become a water cell"
                : !String.valueOf(RESULT.get("fluid_cellOnWater")).contains("FluidName:\"water\"") ? "a fluid cell didn't fill with water"
                : !String.valueOf(RESULT.get("pumpTank")).startsWith("water") ? "the pump pumped no water: " + RESULT.get("pumpTank")
                : !String.valueOf(RESULT.get("modernCapability")).matches("insert 1000 rolled back -> lava 2000/8000; insert 1000 committed -> lava 3000/8000.*") ? "the modern fluid capability: " + RESULT.get("modernCapability")
                : !String.valueOf(RESULT.get("tankWith_water_bucket")).contains("hand 1 minecraft:bucket, tank water 1000") ? "a water bucket didn't empty into an IC2 tank: " + RESULT.get("tankWith_water_bucket")
                : !String.valueOf(RESULT.get("tankWith_bucket")).contains("hand 1 minecraft:water_bucket, tank empty") ? "an empty bucket didn't take water from an IC2 tank: " + RESULT.get("tankWith_bucket")
                : !String.valueOf(RESULT.get("modernFluids")).contains("ic2:coolant") ? "IC2's fluids aren't modern fluids: " + RESULT.get("modernFluids")
                : fluidBlockFailure();
        RESULT.putIfAbsent("status", fail == null ? "ok" : fail);
    }

    private static String describe(IFluidHandler h) {
        var sb = new StringBuilder();
        for (var p : h.getTankProperties()) sb.append(p.getContents() == null ? "empty" : p.getContents().getFluid().getName() + " " + p.getContents().amount).append("/").append(p.getCapacity()).append(' ');
        return sb.toString().trim();
    }
}
