package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Contents of legacy containers drop exactly once when a player breaks them (breakBlock now runs for tile entity blocks too, so a
 * block whose getDrops already lists its contents must not drop them again): IC2 macerator, ProjectE alchemical chest, BuildCraft
 * chute, Thaumcraft ancient pedestal. Each holds 8 coal (a pedestal 1); the coal on the ground afterwards must be the same. Skipped per block when its mod is absent.
 */
final class LegacySmokeDrops {
    private LegacySmokeDrops() {}

    static final Map<String, String> RESULT = new LinkedHashMap<>();
    static final BlockPos BASE = new BlockPos(1024, 0, 1024);
    private static final int N = 8;

    /** The chunk must be entity-ticking before drops can be counted: force it now, check in finish() after the smoke ticks. */
    static void run(ServerLevel level) { level.setChunkForced(BASE.getX() >> 4, BASE.getZ() >> 4, true); }

    static void finish(ServerLevel level) {
        try {
            var fake = net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
            fake.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            fake.getInventory().clearContent();
            fake.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_PICKAXE)); // iron-material machines drop only with the right tool, as for a player
            BlockPos origin = BASE.offset(0, level.getMaxY() - 6, 0);
            for (var p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(20, 4, 6))) level.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
            for (var p : BlockPos.betweenClosed(origin.offset(-2, -1, -2), origin.offset(20, -1, 6))) level.setBlock(p, Blocks.STONE.defaultBlockState(), 3);
            fake.snapTo(origin.getX() + 0.5, origin.getY(), origin.getZ() + 3.5, 0F, 0F);
            int i = 0;
            check(level, fake, origin.offset(i++ * 5, 0, 0), "ic2macerator", "ic2", "te", true);
            check(level, fake, origin.offset(i++ * 5, 0, 0), "alchemicalChest", "projecte", "alchemical_chest", false);
            check(level, fake, origin.offset(i++ * 5, 0, 0), "bcChute", "buildcraftfactory", "chute", false);
            check(level, fake, origin.offset(i++ * 5, 0, 0), "thaumcraftPedestal", "thaumcraft", "pedestal_ancient", false);
        } catch (Throwable t) {
            RESULT.put("error", t.toString());
            LegacyBridgeMod.LOG.error("SMOKE drops failed", t);
        }
        RESULT.put("status", RESULT.containsKey("error") || RESULT.values().stream().anyMatch(v -> v.startsWith("FAIL")) ? "failed" : "ok");
    }

    private static void check(ServerLevel level, net.minecraft.server.level.ServerPlayer fake, BlockPos pos, String name, String ns, String path, boolean ic2) {
        try {
            var item = BuiltInRegistries.ITEM.getOptional(Identifier.fromNamespaceAndPath(ns, path)).orElse(null);
            if (!(item instanceof LegacyBridgeBlockItem bi)) { RESULT.put(name, "skipped (no " + ns + ":" + path + ")"); return; }
            var legacyItem = (legacybridge.v1122.net.minecraft.item.ItemBlock) bi.legacy();
            int meta = ic2 ? LegacySmokeMachines.variant(legacyItem, "ic2.te.macerator") : 0;
            Object te = LegacySmokeMachines.place(level, pos, bi, legacyItem, meta, fake);
            if (te == null) { RESULT.put(name, "FAIL no tile entity"); return; }
            int n = path.startsWith("pedestal") ? 1 : N; // a pedestal holds one item
            var coal = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.init.Items.field_151044_h, n);
            setSlot(te, coal);
            var coalItem = LegacyStacks.toModern(coal).getItem();
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(6))) e.discard();
            boolean broke = fake.gameMode.destroyBlock(pos);
            int got = 0;
            var other = new java.util.ArrayList<String>();
            for (var e : level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(2))) {
                if (e.getItem().is(coalItem)) got += e.getItem().getCount(); else other.add(e.getItem().toString());
                e.discard();
            }
            RESULT.put(name, (got == n ? "" : "FAIL ") + "destroyBlock " + broke + ", coal dropped " + got + " (want " + n + "), other drops " + other + ", block now " + level.getBlockState(pos).getBlock() + ", tool ok " + fake.hasCorrectToolForDrops(bi.getBlock().defaultBlockState()) + ", items far " + level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new net.minecraft.world.phys.AABB(pos).inflate(40)).size());
        } catch (Throwable t) {
            RESULT.put(name, "FAIL " + t);
        }
    }

    /** Slot 0 of the tile: IInventory, else the first field that has setStackInSlot (item handlers). */
    private static void setSlot(Object te, legacybridge.v1122.net.minecraft.item.ItemStack stack) throws Exception {
        for (var m : te.getClass().getMethods()) if (m.getName().equals("func_70299_a") && m.getParameterCount() == 2) { m.invoke(te, 0, stack); return; }
        for (Class<?> c = te.getClass(); c != null; c = c.getSuperclass())
            for (var f : c.getDeclaredFields()) {
                f.setAccessible(true);
                Object o = f.get(te);
                if (o == null) continue;
                for (var m : o.getClass().getMethods()) if (m.getName().equals("setStackInSlot") && m.getParameterCount() == 2) { m.invoke(o, 0, stack); return; }
            }
        throw new IllegalStateException("no inventory on " + te.getClass());
    }
}
