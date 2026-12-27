package legacybridge.backend;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;

/** Legacy tile-entity blocks in the modern world (D16): placing them the legacy way. */
final class LegacyMachines {
    private LegacyMachines() {}

    /**
     * Run the legacy item's own placeBlockAt on the bridged world at a position the modern block is
     * already in, so the mod creates and installs its tile entity exactly as in 1.12.2.
     */
    static boolean placeLegacy(ServerLevel level, BlockPos pos, Direction face, legacybridge.v1122.net.minecraft.item.ItemBlock item, legacybridge.v1122.net.minecraft.item.ItemStack stack,
            net.minecraft.world.entity.player.@org.jetbrains.annotations.Nullable Player placer) {
        var world = LegacyWorlds.get(level);
        var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
        var side = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[face.ordinal()]; // same D,U,N,S,W,E order
        int meta = stack.func_77960_j();
        try {
            var block = item.func_179223_d();
            legacybridge.v1122.net.minecraft.block.state.IBlockState state;
            // 1.12.2 ItemBlock.onItemUse: the block's own getStateForPlacement (placer-facing blocks: BuildCraft's quarry, engines), else getStateFromMeta
            try {
                state = placer == null ? block.func_176203_a(item.func_77647_b(meta))
                        : block.getStateForPlacement(world, lpos, side, 0.5F, 0.5F, 0.5F, item.func_77647_b(meta), LegacyMenus.player(placer), legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
            } catch (RuntimeException e) { LegacyBridgeMod.LOG.warn("getStateForPlacement of {} failed, using its metadata state", block.getRegistryName(), e); state = null; }
            if (state == null) state = block.func_176223_P();
            boolean ok = item.placeBlockAt(stack, placer == null ? null : LegacyMenus.player(placer), world, lpos, side, 0.5F, 0.5F, 0.5F, state);
            if (!ok) LegacyBridgeMod.LOG.warn("legacy placement of {} (variant {}) at {} refused", item.getRegistryName(), meta, pos);
            return ok;
        } catch (RuntimeException e) {
            LegacyBridgeMod.LOG.error("legacy placement of {} (variant {}) at {} failed", item.getRegistryName(), meta, pos, e);
            return false;
        }
    }

    /**
     * Use a legacy item on a block (1.12.2 onItemUse, e.g. IC2 placing a cable), as the player holding it.
     * The legacy player holds a converted copy; afterwards what's left of it goes back into the modern
     * hand (unchanged in creative, as modern items behave).
     */
    static net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx, legacybridge.v1122.net.minecraft.item.Item item) {
        return use(ctx, item, false);
    }

    /** Forge's onItemUseFirst, before the clicked block reacts (IC2's wrench). Client side: pass, the server decides. */
    static net.minecraft.world.InteractionResult useFirst(net.minecraft.world.item.context.UseOnContext ctx, legacybridge.v1122.net.minecraft.item.Item item) {
        if (!(ctx.getLevel() instanceof ServerLevel)) {
            // 1.12.2 ran onItemUseFirst on the client too: IC2's wrench plays its sound there
            if (ctx.getPlayer() != null && ctx.getLevel().isClientSide() && !(item instanceof legacybridge.v1122.net.minecraft.item.ItemBlock)) ClientUse.run(ctx, item, true);
            return net.minecraft.world.InteractionResult.PASS;
        }
        return use(ctx, item, true);
    }

    private static net.minecraft.world.InteractionResult use(net.minecraft.world.item.context.UseOnContext ctx, legacybridge.v1122.net.minecraft.item.Item item, boolean first) {
        if (!(ctx.getLevel() instanceof ServerLevel level) || ctx.getPlayer() == null) {
            if (!first && ctx.getPlayer() != null && ctx.getLevel().isClientSide() && !(item instanceof legacybridge.v1122.net.minecraft.item.ItemBlock))
                ClientUse.run(ctx, item, false);
            return net.minecraft.world.InteractionResult.SUCCESS; // the server decides
        }
        var player = ctx.getPlayer();
        var lp = LegacyMenus.player(player);
        var hand = ctx.getHand() == net.minecraft.world.InteractionHand.OFF_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND;
        if (LegacyStacks.toLegacy(ctx.getItemInHand()) == null) return net.minecraft.world.InteractionResult.PASS;
        var before = LegacyMenus.syncInventory(player, lp); // the legacy code may change any slot (a filled cell replaces the empty one)
        BlockPos pos = ctx.getClickedPos();
        var hit = ctx.getClickLocation();
        legacybridge.v1122.net.minecraft.util.EnumActionResult r;
        try {
            var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
            var side = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[ctx.getClickedFace().ordinal()];
            float hx = (float) (hit.x - pos.getX()), hy = (float) (hit.y - pos.getY()), hz = (float) (hit.z - pos.getZ());
            r = first ? item.onItemUseFirst(lp, LegacyWorlds.get(level), lpos, side, hx, hy, hz, hand)
                      : item.func_180614_a(lp, LegacyWorlds.get(level), lpos, hand, side, hx, hy, hz);
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy use of {} on {} failed", item.getRegistryName(), pos, e);
            LegacyMenus.close(lp, before);
            return net.minecraft.world.InteractionResult.FAIL;
        }
        // creative: the held stack stays as it was (modern items behave so: a placed cable isn't used up)
        int keep = !player.getAbilities().instabuild ? -1 : ctx.getHand() == net.minecraft.world.InteractionHand.OFF_HAND ? player.getInventory().getNonEquipmentItems().size() : player.getInventory().getSelectedSlot();
        LegacyMenus.applyInventory(player, lp, before, keep);
        return r == legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS ? net.minecraft.world.InteractionResult.SUCCESS_SERVER
                : r == legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL ? net.minecraft.world.InteractionResult.FAIL : net.minecraft.world.InteractionResult.PASS;
    }

    /** Drawn every frame for every item on screen: the reflective lookup is done once per class. */
    private static final java.util.Map<Class<?>, java.util.Optional<java.lang.reflect.Method>> MAX_CHARGE = new java.util.concurrent.ConcurrentHashMap<>();

    /** An IC2 electric item's charge as a fraction 0..1, or -1 if it isn't one. */
    static double chargeFraction(legacybridge.v1122.net.minecraft.item.Item item, legacybridge.v1122.net.minecraft.item.ItemStack l) {
        try {
            var maxCharge = MAX_CHARGE.computeIfAbsent(item.getClass(), c -> java.util.Optional.ofNullable(LegacyMenus.method(item, "getMaxCharge", legacybridge.v1122.net.minecraft.item.ItemStack.class))).orElse(null);
            if (maxCharge == null) return -1;
            double max = ((Number) maxCharge.invoke(item, l)).doubleValue();
            if (max <= 0) return -1;
            double charge = l.func_77978_p() == null ? 0 : l.func_77978_p().func_74769_h("charge");
            return Math.max(0, Math.min(1, charge / max));
        } catch (ReflectiveOperationException | RuntimeException e) {
            return -1;
        }
    }

    private record Bar(net.minecraft.world.item.ItemStack was, double[] bar, long at) {}
    /** The stacks on screen, weakly. */
    private static final java.util.Map<net.minecraft.world.item.ItemStack, Bar> BARS = new com.google.common.collect.MapMaker().weakKeys().makeMap();

    /** The bar of a stack: asked three times a frame for every slot in sight, worked out again when the stack changes and every quarter second (a mod's bar may show more than its stack). */
    static double[] bar(net.minecraft.world.item.ItemStack stack, legacybridge.v1122.net.minecraft.item.Item item) {
        long now = System.nanoTime();
        var known = BARS.get(stack);
        if (known == null || now - known.at > 250_000_000L || !net.minecraft.world.item.ItemStack.matches(known.was, stack))
            BARS.put(stack, known = new Bar(stack.copy(), workOutBar(stack, item), now));
        return known.bar;
    }

    /** The legacy item's bar as {used fraction, RGB}, or null if it shows none (Forge's showDurabilityBar). */
    private static double[] workOutBar(net.minecraft.world.item.ItemStack stack, legacybridge.v1122.net.minecraft.item.Item item) {
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return null;
        try {
            // IC2 electric items (IElectricItem): the bar is the charge, read straight from the item
            // shortcut: IC2's method and NBT key by name; other mods' energy items use the damage bar until bridged the same way
            double charge = chargeFraction(item, l);
            if (charge >= 0) return new double[]{1 - charge, java.awt.Color.HSBtoRGB((float) charge / 3.0F, 1.0F, 1.0F) & 0xFFFFFF};
            if (!item.showDurabilityBar(l)) return null;
            double used = Math.max(0, Math.min(1, item.getDurabilityForDisplay(l)));
            return new double[]{used, item.getRGBDurabilityForDisplay(l)};
        } catch (RuntimeException e) {
            return null;
        }
    }

    /**
     * 1.12.2 ran onItemUse on the client too, and mods play their use sounds there (IC2's treetap). The result is
     * ignored: the server decides. Block items are left out so the client never places a block the server refuses.
     */
    static final class ClientUse {
        private static final java.util.Set<Object> FAILED = java.util.concurrent.ConcurrentHashMap.newKeySet();
        /** 1.12.2 also ran onItemRightClick on the client (GraviSuite's tool-change sound); the result is ignored, the server decides. */
        static void rightClick(net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, legacybridge.v1122.net.minecraft.item.Item item) {
            if (player != net.minecraft.client.Minecraft.getInstance().player) return;
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (lp == null || lp.field_70170_p == null) return;
            try {
                item.func_77659_a(lp.field_70170_p, lp, hand == net.minecraft.world.InteractionHand.OFF_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND);
            } catch (RuntimeException | LinkageError e) {
                if (FAILED.add(item)) LegacyBridgeMod.LOG.warn("client-side legacy right-click of {} failed (logged once)", item.getRegistryName(), e);
            }
        }

        static void run(net.minecraft.world.item.context.UseOnContext ctx, legacybridge.v1122.net.minecraft.item.Item item, boolean first) {
            if (ctx.getPlayer() != net.minecraft.client.Minecraft.getInstance().player) return;
            var lp = legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g;
            if (lp == null || lp.field_70170_p == null) return; // no legacy client world yet
            BlockPos pos = ctx.getClickedPos();
            var hit = ctx.getClickLocation();
            var hand = ctx.getHand() == net.minecraft.world.InteractionHand.OFF_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND;
            try {
                var lpos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
                var side = legacybridge.v1122.net.minecraft.util.EnumFacing.values()[ctx.getClickedFace().ordinal()];
                float hx = (float) (hit.x - pos.getX()), hy = (float) (hit.y - pos.getY()), hz = (float) (hit.z - pos.getZ());
                if (first) item.onItemUseFirst(lp, lp.field_70170_p, lpos, side, hx, hy, hz, hand);
                else item.func_180614_a(lp, lp.field_70170_p, lpos, hand, side, hx, hy, hz);
            } catch (RuntimeException | LinkageError e) {
                LegacyBridgeMod.LOG.debug("client-side legacy use of {} failed", item.getRegistryName(), e);
            }
        }
    }
}
