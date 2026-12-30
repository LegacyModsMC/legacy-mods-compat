package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.List;

/**
 * Dev aid (-Dlegacybridge.showcase=true): when a server starts, build a ring of every bridged block
 * variant around spawn, so a screenshot shows what bridged content looks like. Off by default.
 */
final class LegacyShowcase {
    private LegacyShowcase() {}

    static void onServerStarted(MinecraftServer server) {
        if (!Boolean.getBoolean("legacybridge.showcase")) return;
        ServerLevel level = server.overworld();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set noon"); // screenshots in daylight
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "weather clear");
        BlockPos spawn = level.getRespawnData().pos();
        // the world is kept between runs: clear what earlier runs built (their fluids flooded the camera) and lay a floor (a quarry took the ground)
        for (BlockPos p : BlockPos.betweenClosed(spawn.offset(-14, 0, -14), spawn.offset(14, 0, 14))) {
            for (int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, p.getX(), p.getZ()); y >= spawn.getY(); y--) level.setBlock(p.atY(y), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            level.setBlock(p.below(), net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState(), 2);
        }
        List<net.minecraft.world.level.block.state.BlockState> states = new ArrayList<>();
        if (!Boolean.getBoolean("legacybridge.showcaseWindow")) for (LegacyRegistration.Bridged b : LegacyRegistration.bridgedItems()) { // the IC2 scene stands alone
            if (!(b.modern() instanceof BlockItem bi)) continue;
            for (LegacyContent.Variant v : LegacyContent.variants(b.legacy(), b.id().getNamespace(), b.id().getPath()))
                if (bi.getBlock() instanceof LegacyBridgeBlock lb && v.meta() <= lb.maxMeta())
                    states.add(lb.defaultBlockState().setValue(lb.meta(), v.meta()));
        }
        // A square ring, radius 4, walls up to six blocks high (every variant fits), starting on the ground at spawn.
        List<BlockPos> ring = new ArrayList<>();
        for (int d = -4; d <= 4; d++) { ring.add(spawn.offset(d, 0, -4)); ring.add(spawn.offset(d, 0, 4)); }
        for (int d = -3; d <= 3; d++) { ring.add(spawn.offset(-4, 0, d)); ring.add(spawn.offset(4, 0, d)); }
        int i = 0;
        for (int layer = 0; layer < 6 && i < states.size(); layer++)
            for (BlockPos p : ring) {
                if (i >= states.size()) break;
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
                level.setBlock(new BlockPos(p.getX(), Math.max(y, spawn.getY()) + layer, p.getZ()), states.get(i++), 3);
            }
        center = spawn;
        if (Boolean.getBoolean("legacybridge.showcaseTree")) tree(level);
        LegacyBridgeMod.LOG.info("showcase: placed {} of {} bridged block variants around {}", i, states.size(), spawn);
    }

    private static BlockPos center;
    static BlockPos center() { return center; }

    /** The joining player goes into Creative, in the middle of the ring, facing its north wall. */
    static void onPlayerJoin(net.minecraft.world.entity.player.Player player) {
        if (!Boolean.getBoolean("legacybridge.showcase") || center == null || !(player instanceof net.minecraft.server.level.ServerPlayer sp)) return;
        sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        sp.connection.teleport(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, 180F, 15F);
        // with -Dlegacybridge.showcaseWindow: a running generator and macerator beside the player, whose window the client opens (D17)
        if (Boolean.getBoolean("legacybridge.showcaseTree")) sp.connection.teleport(center.getX() + 0.5, center.getY() + 40, center.getZ() + 2.5, 180F, 10F);
        if (Boolean.getBoolean("legacybridge.showcaseWindow") && net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"))) { // the basic IC2 setup in front of the player; the client opens two of its windows
            BlockPos o = center.offset(-3, 0, -3);
            LegacySmokeNetwork.start(sp.level(), o);
            LegacySmokeNetwork.cableKinds(o); // a row of cable kinds in front of the machines
            LegacySmokeNetwork.renderers(o.south(2)); // blocks drawn by their 1.12.2 renderers (D20 TESRs)
            LegacySmokeNetwork.modelRow(center.offset(-3, 0, 12)); // crops, walls, item pipes (IC2's own model code), south of the ring
            LegacySmokeMachines.generatorPos = o.east(2);   // the BatBox
            LegacySmokeMachines.maceratorPos = o.east(4).south(); // the electric furnace
            armorStands(sp.level(), center.offset(2, 0, -2)); // 1.12.2 armour drawn on the body (D20 armour looks)
        }
    }

    /** Armour stands wearing IC2's nano and quantum suits, facing the player. */
    private static void armorStands(ServerLevel level, BlockPos at) {
        String[] suits = {"nano", "quantum"};
        for (int i = 0; i < suits.length; i++) {
            var stand = new net.minecraft.world.entity.decoration.ArmorStand(level, at.getX() + 0.5 + i, at.getY(), at.getZ() + 0.5);
            stand.setYRot(0); stand.setYBodyRot(0); stand.setYHeadRot(0);
            String[] parts = {"helmet", "chestplate", "leggings", "boots"};
            var slots = new net.minecraft.world.entity.EquipmentSlot[] {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS, net.minecraft.world.entity.EquipmentSlot.FEET};
            for (int k = 0; k < 4; k++) {
                var item = net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", suits[i] + "_" + parts[k]));
                stand.setItemSlot(slots[k], new net.minecraft.world.item.ItemStack(item));
            }
            level.addFreshEntity(stand);
        }
    }

    /** Showcase -PshowcaseWindow=true: the player throws IC2 dynamite (a little left, upwards) and fires a charged mining laser (a little right), through the items' own code. */
    static void throwThings(net.minecraft.server.level.ServerPlayer sp) {
        float yaw = sp.getYRot(), pitch = sp.getXRot();
        try {
            for (String item : new String[] {"dynamite", "mining_laser"}) {
                var l = LegacyStacks.toLegacy(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", item))));
                if (item.equals("mining_laser")) { var nbt = new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound(); nbt.func_74780_a("charge", 300000); l.func_77982_d(nbt); }
                sp.setYRot(item.equals("dynamite") ? yaw + 4 : yaw - 4);
                sp.setXRot(item.equals("dynamite") ? -10F : 5F);
                sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, LegacyStacks.toModern(l));
                LegacyBridgeMod.LOG.info("showcase: {} used: {}", item, sp.getMainHandItem().use(sp.level(), sp, net.minecraft.world.InteractionHand.MAIN_HAND));
            }
        } finally {
            sp.setYRot(yaw);
            sp.setXRot(pitch);
            sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        }
    }

    /** Showcase -PshowcaseTree=true: a rubber tree and a sapling on a grass platform in the sky (built at start, so it is lit by the time anyone looks). */
    private static void tree(ServerLevel level) {
        BlockPos base = center.above(40);
        for (int x = -6; x <= 6; x++) for (int z = -10; z <= 4; z++) {
            level.setBlock(base.offset(x, -1, z), net.minecraft.world.level.block.Blocks.GRASS_BLOCK.defaultBlockState(), 3);
            for (int y = 0; y < 12; y++) level.setBlock(base.offset(x, y, z), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
        }
        try {
            ClassLoader ic2 = ((LegacyBridgeBlockItem) net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "te"))).legacy().getClass().getClassLoader();
            Class<?> gen = Class.forName("ic2.core.block.WorldGenRubTree", true, ic2);
            Object g = gen.getConstructor(boolean.class).newInstance(false);
            BlockPos t = base.offset(0, 0, -5);
            gen.getMethod("grow", legacybridge.v1122.net.minecraft.world.World.class, legacybridge.v1122.net.minecraft.util.math.BlockPos.class, java.util.Random.class)
                    .invoke(g, LegacyWorlds.get(level), new legacybridge.v1122.net.minecraft.util.math.BlockPos(t.getX(), t.getY(), t.getZ()), new java.util.Random(3));
        } catch (ReflectiveOperationException ex) { LegacyBridgeMod.LOG.error("showcase: tree", ex); }
        level.setBlock(base.offset(2, 0, -1), net.minecraft.core.registries.BuiltInRegistries.BLOCK.getValue(net.minecraft.resources.Identifier.fromNamespaceAndPath("ic2", "sapling")).defaultBlockState(), 3);
    }
}
