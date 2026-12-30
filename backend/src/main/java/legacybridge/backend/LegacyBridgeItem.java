package legacybridge.backend;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Modern item standing in for one legacy 1.12.2 item that is not a block's item (DECISIONS D12). */
public class LegacyBridgeItem extends Item {
    private final legacybridge.v1122.net.minecraft.item.Item legacy;
    private final String namespace, path;

    public LegacyBridgeItem(Properties properties, legacybridge.v1122.net.minecraft.item.Item legacy, String namespace, String path) {
        super(properties);
        this.legacy = legacy;
        this.namespace = namespace;
        this.path = path;
    }

    public legacybridge.v1122.net.minecraft.item.Item legacy() { return legacy; }

    /** How many of it go in one slot: the legacy item's own limit (tools and batteries: 1). */
    @Override
    public int getMaxStackSize(net.minecraft.world.item.ItemStack stack) { return LegacyStacks.limit(stack, legacy); }

    /** Right-click on a block runs the legacy item's onItemUse (IC2 cables place this way). */
    @Override
    public net.minecraft.world.InteractionResult useOn(net.minecraft.world.item.context.UseOnContext ctx) {
        return LegacyMachines.useOn(ctx, legacy);
    }

    /** Forge's onItemUseFirst (IC2's wrench turns or picks up machines before they'd open their window). */
    @Override
    public net.minecraft.world.InteractionResult onItemUseFirst(ItemStack stack, net.minecraft.world.item.context.UseOnContext ctx) {
        return LegacyMachines.useFirst(ctx, legacy);
    }

    // ---- behaviour: the legacy item's own code, where its mod overrides the 1.12.2 default (else the modern default)

    /** Answers of {@link #overrides}; a hook that failed is set to false, so it is not called again. */
    private final java.util.Map<String, Boolean> overrides = new java.util.concurrent.ConcurrentHashMap<>();
    /** Legacy item code that failed, by item id and what was asked: the first error each (the smoke test reports them). */
    static final java.util.Map<String, String> FAILURES = new java.util.concurrent.ConcurrentHashMap<>();
    private void failed(String what, Throwable e) { FAILURES.putIfAbsent(legacy.getRegistryName() + " " + what, String.valueOf(e)); }

    /** Whether the item's class, or a 1.12.2 class between it and Item, declares that method. */
    boolean overrides(String method) {
        // the mod's classes and the 1.12.2 subclasses they build on (ItemTool, ItemSword...), not Item's own defaults
        return overrides.computeIfAbsent(method, m -> legacybridge.facade.Overrides.has(legacy.getClass(), legacybridge.v1122.net.minecraft.item.Item.class, m));
    }

    /** The legacy stack's changes back into the modern stack it was made from. */
    static void writeBack(ItemStack stack, legacybridge.v1122.net.minecraft.item.ItemStack before, legacybridge.v1122.net.minecraft.item.ItemStack after) {
        if (legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(before, after)) return;
        ItemStack m = LegacyStacks.toModern(after);
        if (m.isEmpty() || m.getItem() != stack.getItem()) { stack.setCount(0); return; } // used up (shortcut: an item that turns into another one in place is lost; see use() for the held case)
        var now = m.getComponentsPatch();
        for (var c : java.util.List.copyOf(stack.getComponentsPatch().keySet())) if (!now.isPatched(c)) reset(stack, c); // what the mod took off, too: a net let its animal out
        stack.applyComponents(now);
        stack.setCount(m.getCount());
    }

    private static <T> void reset(ItemStack stack, net.minecraft.core.component.DataComponentType<T> type) {
        T own = stack.getPrototype().get(type);
        if (own == null) stack.remove(type); else stack.set(type, own);
    }

    /** Right-click in the air: the legacy onItemRightClick (server side; the client runs it too, for the mod's sounds, and the server decides). */
    @Override
    public net.minecraft.world.InteractionResult use(net.minecraft.world.level.Level level, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand) {
        if (!overrides("func_77659_a")) return super.use(level, player, hand);
        if (!(level instanceof net.minecraft.server.level.ServerLevel sl)) {
            // the client starts the use animation for items used over time (food, bows); the server decides the rest.
            // shortcut: a refused use (not hungry) still animates on the client until released; ask the legacy item on the client too if that shows
            if (getUseDuration(player.getItemInHand(hand), player) > 0) { player.startUsingItem(hand); return net.minecraft.world.InteractionResult.CONSUME; }
            LegacyMachines.ClientUse.rightClick(player, hand, legacy);
            return net.minecraft.world.InteractionResult.PASS;
        }
        var lp = LegacyMenus.player(player);
        var lhand = hand == net.minecraft.world.InteractionHand.OFF_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND;
        if (LegacyStacks.toLegacy(player.getItemInHand(hand)) == null) return net.minecraft.world.InteractionResult.PASS;
        var before = LegacyMenus.syncInventory(player, lp); // any slot may change (an item turned into another, one added)
        try {
            lp.legacyBridgeGui = null;
            Object windowBefore = lp.field_71070_bA;
            var held = lp.func_184586_b(lhand);
            int count = held.func_190916_E(), meta = held.func_77960_j();
            var r = legacy.func_77659_a(LegacyWorlds.get(sl), lp, lhand);
            var type = r == null ? null : r.func_188397_a();
            if (r != null) lp.legacyBridgeUsed(lhand, held, count, meta, (legacybridge.v1122.net.minecraft.item.ItemStack) r.func_188398_b(), type == legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL);
            LegacyMenus.applyInventory(player, lp, before, -1);
            // a window the item asked for (openGui: ProjectE's transmutation tablet, alchemical bags)
            if ((lp.legacyBridgeGui != null || LegacyMenus.newWindow(lp, windowBefore)) && player instanceof net.minecraft.server.level.ServerPlayer sp && LegacyMenus.openRequested(sp, lp, player.blockPosition(), null, false, windowBefore))
                return net.minecraft.world.InteractionResult.SUCCESS_SERVER;
            if (player.isUsingItem()) return net.minecraft.world.InteractionResult.CONSUME; // it called setActiveHand
            return type == legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS ? net.minecraft.world.InteractionResult.SUCCESS_SERVER
                    : type == legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL ? net.minecraft.world.InteractionResult.FAIL : net.minecraft.world.InteractionResult.PASS;
        } catch (RuntimeException | LinkageError e) {
            failed("right-click", e);
            LegacyBridgeMod.LOG.error("legacy right-click of {} failed", legacy.getRegistryName(), e);
            return net.minecraft.world.InteractionResult.FAIL;
        } finally { LegacyMenus.close(lp, before); }
    }

    /**
     * Right-click on a mob: the legacy itemInteractionForEntity (Roost's chicken catcher). The modern game asks the entity's
     * own interact first, then this, the same order as 1.12.2 (processInteract, then the item).
     */
    @Override
    public net.minecraft.world.InteractionResult interactLivingEntity(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.InteractionHand hand) {
        return interactMob(player, target, hand);
    }

    /** Left-click on an entity: Tinkers' weapons do the whole hit in their own code (their damage, traits and wear). Server; the client only swings. */
    @Override
    public boolean onLeftClickEntity(ItemStack stack, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity target) {
        if (!overrides("onLeftClickEntity") || player.level().isClientSide()) return false;
        var lt = LegacyDamage.legacy(target);
        return lt != null && withHeld(stack, player, "left-click", (l, lp) -> legacy.onLeftClickEntity(l, lp, lt));
    }

    /** After a hit landed: the legacy hitEntity (IC2's nano saber pays energy, tools wear). */
    @Override
    public void hurtEnemy(ItemStack stack, net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity attacker) { hit(stack, target, attacker); }

    void hit(ItemStack stack, net.minecraft.world.entity.Entity target, net.minecraft.world.entity.LivingEntity attacker) {
        if (!overrides("func_77644_a") || target.level().isClientSide() || !(LegacyDamage.legacy(target) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase lt)) return;
        if (attacker instanceof net.minecraft.world.entity.player.Player p) {
            withHeld(stack, p, "hit", (l, lp) -> legacy.func_77644_a(l, lt, lp));
            LegacyMobView.commit(target);
        }
        // shortcut: only a player's weapon; a mob fighting with a mod's sword doesn't run its code
    }

    /** Runs legacy code on the stack in a player's hand, with the player's real inventory around it; what it changes goes back. */
    private boolean withHeld(ItemStack stack, net.minecraft.world.entity.player.Player player, String what, java.util.function.BiPredicate<legacybridge.v1122.net.minecraft.item.ItemStack, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer> code) {
        var lp = LegacyMenus.player(player);
        var before = LegacyMenus.syncInventory(player, lp);
        var held = lp.func_184614_ca();
        if (held.func_190926_b()) { LegacyMenus.close(lp, before); return false; }
        var was = held.func_77946_l();
        int slot = player.getInventory().getSelectedSlot();
        boolean inHand = player.getInventory().getItem(slot) == stack;
        try {
            boolean r = code.test(held, lp);
            var now = lp.func_184614_ca();
            LegacyMenus.applyInventory(player, lp, before, now == held || now.func_190926_b() ? slot : -1); // -1: another item is in the hand now
            if (inHand && now == held && !player.getAbilities().instabuild && !player.isDeadOrDying() && player.getInventory().getItem(slot) != stack) // an event inside put a changed copy there
                player.getInventory().setItem(slot, LegacyStacks.toModern(held));
            if (!player.getAbilities().instabuild) writeBack(stack, was, held); // in place: the game goes on with this stack
            return r;
        } catch (RuntimeException | LinkageError e) {
            failed(what, e);
            LegacyBridgeMod.LOG.error("legacy {} of {} failed", what, legacy.getRegistryName(), e);
            return false;
        } finally { LegacyMenus.close(lp, before); }
    }

    /** Also called by LegacyBridgeEntity.interact: bridged mobs are plain modern entities, so the game never asks the item itself. */
    net.minecraft.world.InteractionResult interactMob(net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.Entity target, net.minecraft.world.InteractionHand hand) {
        if (!overrides("func_111207_a") || !(player.level() instanceof net.minecraft.server.level.ServerLevel sl)) return net.minecraft.world.InteractionResult.PASS;
        if (!(LegacyDamage.legacy(target) instanceof legacybridge.v1122.net.minecraft.entity.EntityLivingBase lt)) return net.minecraft.world.InteractionResult.PASS;
        var lp = LegacyMenus.player(player);
        var lhand = hand == net.minecraft.world.InteractionHand.OFF_HAND ? legacybridge.v1122.net.minecraft.util.EnumHand.OFF_HAND : legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND;
        if (LegacyStacks.toLegacy(player.getItemInHand(hand)) == null) return net.minecraft.world.InteractionResult.PASS;
        var before = LegacyMenus.syncInventory(player, lp);
        try {
            LegacyWorlds.get(sl);
            lp.legacyBridgeClicked = target;
            var held = lp.func_184586_b(lhand);
            boolean r = legacy.func_111207_a(player.getAbilities().instabuild ? held.func_77946_l() : held, lp, lt, lhand); // creative: on a copy, as 1.12.2
            LegacyMenus.applyInventory(player, lp, before, -1);
            return r ? net.minecraft.world.InteractionResult.SUCCESS_SERVER : net.minecraft.world.InteractionResult.PASS;
        } catch (RuntimeException | LinkageError e) {
            failed("mob right-click", e);
            LegacyBridgeMod.LOG.error("legacy itemInteractionForEntity of {} failed", legacy.getRegistryName(), e);
            return net.minecraft.world.InteractionResult.FAIL;
        } finally { lp.legacyBridgeClicked = null; LegacyMenus.close(lp, before); }
    }

    // ---- used over time (1.12.2 setActiveHand ... onItemUseFinish / onPlayerStoppedUsing): food, drinks, bows

    @Override public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
        if (!overrides("func_77626_a")) return super.getUseDuration(stack, entity);
        try { var l = LegacyStacks.toLegacy(stack); return l == null ? 0 : legacy.func_77626_a(l); }
        catch (RuntimeException | LinkageError e) { failed("use duration", e); return 0; }
    }

    @Override public net.minecraft.world.item.ItemUseAnimation getUseAnimation(ItemStack stack) {
        if (!overrides("func_77661_b")) return super.getUseAnimation(stack);
        try {
            var l = LegacyStacks.toLegacy(stack);
            var a = l == null ? null : legacy.func_77661_b(l);
            return a == null ? net.minecraft.world.item.ItemUseAnimation.NONE : net.minecraft.world.item.ItemUseAnimation.valueOf(a.name());
        } catch (RuntimeException | LinkageError e) { return net.minecraft.world.item.ItemUseAnimation.NONE; }
    }

    @Override public ItemStack finishUsingItem(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity entity) {
        if (!overrides("func_77654_b") || !(level instanceof net.minecraft.server.level.ServerLevel sl) || !(entity instanceof net.minecraft.world.entity.player.Player player)) return stack;
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return stack;
        var lp = LegacyMenus.player(player);
        try {
            var out = legacy.func_77654_b(l, LegacyWorlds.get(sl), lp);
            return out == null || out.func_190926_b() ? ItemStack.EMPTY : LegacyStacks.toModern(out);
        } catch (RuntimeException | LinkageError e) {
            failed("use finish", e);
            LegacyBridgeMod.LOG.error("legacy onItemUseFinish of {} failed", legacy.getRegistryName(), e);
            return stack;
        } finally {
            lp.func_184602_cy();
        }
    }

    /** Forge's onUsingTick, both sides as 1.12.2 (OpenBlocks' crane pays out its rope while the control is held). */
    @Override public void onUseTick(net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity entity, ItemStack stack, int remaining) {
        if (!overrides("onUsingTick") || !(entity instanceof net.minecraft.world.entity.player.Player player)) return;
        var lp = level.isClientSide() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g : LegacyMenus.player(player);
        var l = LegacyStacks.toLegacy(stack);
        if (lp == null || l == null) return;
        try { legacy.onUsingTick(l, lp, remaining); }
        catch (RuntimeException | LinkageError e) { failed("using tick", e); }
    }

    /** Forge's onEntitySwing (the crane's control switches its magnet on a left click); true stops the swing. */
    @Override public boolean onEntitySwing(ItemStack stack, net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.InteractionHand hand) {
        if (!overrides("onEntitySwing") || !(entity instanceof net.minecraft.world.entity.player.Player player) || player.level().isClientSide()) return false;
        return withHeld(stack, player, "swing", (l, lp) -> legacy.onEntitySwing(lp, l));
    }

    /** Forge's doesSneakBypassUse: a sneaking player holding it still reaches the block's own right-click (OpenBlocks' wrench). */
    @Override public boolean doesSneakBypassUse(ItemStack stack, net.minecraft.world.level.LevelReader level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player) {
        if (!overrides("doesSneakBypassUse") || !(level instanceof net.minecraft.world.level.Level l)) return false;
        try {
            var held = LegacyStacks.toLegacy(stack);
            var lp = l.isClientSide() ? legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g : LegacyMenus.player(player);
            return held != null && lp != null && legacy.doesSneakBypassUse(held, LegacyWorlds.get(l), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), lp);
        } catch (RuntimeException | LinkageError e) { failed("sneak bypass", e); return false; }
    }

    @Override public boolean releaseUsing(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.entity.LivingEntity entity, int timeLeft) {
        if (!overrides("func_77615_a") || !(level instanceof net.minecraft.server.level.ServerLevel sl) || !(entity instanceof net.minecraft.world.entity.player.Player player)) return false;
        // the whole inventory, as 1.12.2: a bow takes its arrow from any slot
        try { withHeld(stack, player, "use release", (l, lp) -> { legacy.func_77615_a(l, LegacyWorlds.get(sl), lp, timeLeft); return true; }); }
        finally { LegacyMenus.player(player).func_184602_cy(); }
        return true;
    }

    /** Every tick in a player's inventory: the legacy onUpdate (IC2's electric items charge and discharge there). */
    @Override
    public void inventoryTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.Entity entity, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!(entity instanceof net.minecraft.world.entity.player.Player player)) return; // shortcut: only players (other legacy entities aren't bridged)
        if (slot != null && slot.isArmor()) { armorTick(stack, level, player, slot); return; }
        if (!overrides("func_77663_a")) return;
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return;
        var before = l.func_77946_l();
        try {
            // shortcut: the slot number is always 0 (the modern game no longer says which); "selected" is right
            legacy.func_77663_a(l, LegacyWorlds.get(level), LegacyMenus.player(player), 0, slot == net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            writeBack(stack, before, l);
        } catch (RuntimeException | LinkageError e) {
            failed("tick", e);
            if (overrides.put("func_77663_a", false) != Boolean.FALSE) LegacyBridgeMod.LOG.error("legacy inventory tick of {} failed; it no longer ticks", legacy.getRegistryName(), e);
        }
    }

    /** In the local player's inventory, on the client. The stack isn't written back: the server's copy wins. */
    void clientTick(ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp, int slot, boolean selected) {
        if (!overrides("func_77663_a")) return;
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return;
        try {
            legacy.func_77663_a(l, world, lp, slot, selected);
        } catch (RuntimeException | LinkageError e) {
            failed("client tick", e);
        }
    }

    /** Worn, on the client (1.12.2 ticked armour on both sides; players move themselves, so a jetpack's push happens here). The stack isn't written back: the server's copy wins. */
    void clientArmorTick(ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer lp) {
        if (!overrides("onArmorTick")) return;
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return;
        try {
            legacy.onArmorTick(world, lp, l);
        } catch (RuntimeException | LinkageError e) {
            failed("client armour tick", e);
        }
    }

    /** Worn: the legacy onArmorTick, with the stack in the legacy player's armour inventory as 1.12.2 had it (IC2's jetpack, suits). */
    private void armorTick(ItemStack stack, net.minecraft.server.level.ServerLevel level, net.minecraft.world.entity.player.Player player, net.minecraft.world.entity.EquipmentSlot slot) {
        if (!overrides("onArmorTick")) return;
        var l = LegacyStacks.toLegacy(stack);
        if (l == null) return;
        var lp = LegacyMenus.player(player);
        int index = slot.getIndex(); // feet 0 .. head 3, as 1.12.2's armorInventory
        var armor = lp.field_71071_by.field_70460_b;
        armor.set(index, l);
        var before = new legacybridge.v1122.net.minecraft.item.ItemStack[4];
        for (int i = 0; i < 4; i++) before[i] = ((legacybridge.v1122.net.minecraft.item.ItemStack) armor.get(i)).func_77946_l();
        var motion = player.getDeltaMovement();
        float fall = (float) player.fallDistance;
        LegacyPlayerTick.in(player, lp, motion, fall); // the player's fall distance and motion as legacy code reads them (ProjectE's gem boots zero the fall distance here)
        var carried = LegacyMenus.lend(player, lp);
        try {
            legacy.onArmorTick(LegacyWorlds.get(level), lp, l);
            carried.run();
            LegacyPlayerTick.out(player, lp, motion, fall, false);
            // every worn piece goes back, not only this one: a piece may charge the others (CompactSolars' solar hat)
            for (int i = 0; i < 4; i++) {
                var now = (legacybridge.v1122.net.minecraft.item.ItemStack) armor.get(i);
                // another item in the slot (the sleeping bag hands the chestplate back): the slot takes it, a write into the old stack would lose it
                if (now.func_77973_b() != before[i].func_77973_b()) player.setItemSlot(LegacyPlayerTick.WORN[i], now.func_190926_b() ? ItemStack.EMPTY : LegacyStacks.toModern(now));
                else LegacyPlayerTick.back(i == index ? stack : player.getItemBySlot(LegacyPlayerTick.WORN[i]), before[i], now);
            }
        } catch (RuntimeException | LinkageError e) {
            failed("armour tick", e);
            if (overrides.put("onArmorTick", false) != Boolean.FALSE) LegacyBridgeMod.LOG.error("legacy armour tick of {} failed; it no longer ticks", legacy.getRegistryName(), e);
        }
    }

    /** Digging speed from the legacy item (IC2's drill and chainsaw: by their charge). */
    @Override
    public float getDestroySpeed(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        if (!overrides("func_150893_a")) return super.getDestroySpeed(stack, state);
        try {
            var l = LegacyStacks.toLegacy(stack);
            var ls = NeoForgeWorldAccess.legacyState(state);
            return l == null || ls == null ? super.getDestroySpeed(stack, state) : legacy.func_150893_a(l, ls);
        } catch (RuntimeException | LinkageError e) {
            failed("dig speed", e);
            LegacyBridgeMod.LOG.debug("legacy dig speed of {} failed", legacy.getRegistryName(), e);
            return super.getDestroySpeed(stack, state);
        }
    }

    /** Whether digging with it makes the block drop: the legacy canHarvestBlock, or the modern rule. */
    @Override
    public boolean isCorrectToolForDrops(ItemStack stack, net.minecraft.world.level.block.state.BlockState state) {
        if (super.isCorrectToolForDrops(stack, state)) return true;
        if (!overrides("canHarvestBlock") && !overrides("func_150897_b")) return false;
        try {
            var l = LegacyStacks.toLegacy(stack);
            var ls = NeoForgeWorldAccess.legacyState(state);
            return l != null && ls != null && legacy.canHarvestBlock(ls, l);
        } catch (RuntimeException | LinkageError e) {
            failed("harvest", e);
            LegacyBridgeMod.LOG.debug("legacy canHarvestBlock of {} failed", legacy.getRegistryName(), e);
            return false;
        }
    }

    /** After a block was dug with it: the legacy onBlockDestroyed (tools wear or use charge there). */
    @Override
    public boolean mineBlock(ItemStack stack, net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.LivingEntity miner) {
        if (!overrides("func_179218_a") || !(level instanceof net.minecraft.server.level.ServerLevel sl) || !(miner instanceof net.minecraft.world.entity.player.Player player)) return super.mineBlock(stack, level, state, pos, miner);
        var ls = NeoForgeWorldAccess.legacyState(state);
        if (LegacyStacks.toLegacy(stack) == null || ls == null) return super.mineBlock(stack, level, state, pos, miner);
        var lp = LegacyMenus.player(player);
        // the whole inventory: an electric tool may draw on a worn batpack/lappack (IC2's chargeFromArmor)
        var before = LegacyMenus.syncInventory(player, lp);
        var l = stack == player.getMainHandItem() ? lp.field_71071_by.func_70448_g() : LegacyStacks.toLegacy(stack);
        try {
            boolean r = legacy.func_179218_a(l, LegacyWorlds.get(sl), ls, new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), lp);
            if (!player.getAbilities().instabuild) LegacyMenus.applyInventory(player, lp, before, -1);
            return r;
        } catch (RuntimeException | LinkageError e) {
            failed("dug", e);
            LegacyBridgeMod.LOG.error("legacy onBlockDestroyed of {} failed", legacy.getRegistryName(), e);
            return false;
        } finally { LegacyMenus.close(lp, before); }
    }

    private static boolean breaking; // legacy code breaking more blocks itself (a 3x3 drill) must not start this again

    /**
     * Forge 1.12.2 asked the held item's onBlockStartBreak before a player broke a block; true meant the item handled it
     * (GraviSuite's 3x3 drill and vajra, IC2's and GraviSuite's chainsaws shearing). NeoForge 26.3 dropped that hook; its
     * BreakBlockEvent is fired at the same point.
     */
    /** Asks the break event without starting the held tool's own onBlockStartBreak: legacy code asks about one more block (a hammer's neighbours). */
    static boolean breakAsked(java.util.function.BooleanSupplier ask) {
        boolean was = breaking;
        breaking = true;
        try { return ask.getAsBoolean(); } finally { breaking = was; }
    }

    static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) {
        if (breaking || !(e.getLevel() instanceof net.minecraft.server.level.ServerLevel sl)) return;
        var player = e.getPlayer();
        if (player == null || !(player.getMainHandItem().getItem() instanceof LegacyBridgeItem item) || !item.overrides("onBlockStartBreak")) return;
        var lp = LegacyMenus.player(player);
        var before = LegacyMenus.syncInventory(player, lp);
        breaking = true;
        try {
            LegacyWorlds.get(sl); // the legacy world exists before legacy code asks the player for it
            var pos = e.getPos();
            boolean handled = item.legacy.onBlockStartBreak(lp.field_71071_by.func_70448_g(), new legacybridge.v1122.net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ()), lp);
            LegacyMenus.applyInventory(player, lp, before, player.getAbilities().instabuild ? player.getInventory().getSelectedSlot() : -1);
            if (handled) e.setCanceled(true);
        } catch (RuntimeException | LinkageError ex) {
            item.failed("block start break", ex);
            LegacyBridgeMod.LOG.error("legacy onBlockStartBreak of {} failed", item.legacy.getRegistryName(), ex);
        } finally {
            breaking = false;
            LegacyMenus.close(lp, before);
        }
    }

    @Override public boolean canEquip(ItemStack stack, net.minecraft.world.entity.EquipmentSlot slot, net.minecraft.world.entity.LivingEntity entity) {
        var own = LegacyItemHooks.validArmor(legacy, stack, slot, entity);
        return own != null ? own : super.canEquip(stack, slot, entity);
    }

    @Override public boolean onEntityItemUpdate(ItemStack stack, net.minecraft.world.entity.item.ItemEntity entity) { return LegacyItemHooks.droppedTick(legacy, entity); }

    // ---- durability / charge bar from the legacy item (IC2's electric tools show charge this way)

    @Override public boolean isBarVisible(ItemStack stack) { return LegacyMachines.bar(stack, legacy) != null; }
    @Override public int getBarWidth(ItemStack stack) { double[] b = LegacyMachines.bar(stack, legacy); return b == null ? 0 : (int) Math.round(13.0D * (1.0D - b[0])); }
    @Override public int getBarColor(ItemStack stack) { double[] b = LegacyMachines.bar(stack, legacy); return b == null ? 0 : (int) b[1]; }

    /**
     * 1.12.2 asked the item for a stack's name (getItemStackDisplayName); an item whose own code does, for a stack with NBT
     * (Forge's universal bucket: "Oil Residue Bucket"), is asked; the rest keep their language-file name.
     */
    private String ownName(ItemStack stack) {
        if (!stack.has(net.minecraft.core.component.DataComponents.CUSTOM_DATA) || !namesItself()) return null;
        try {
            var l = LegacyStacks.toLegacy(stack);
            if (l.func_77978_p() == null) return null;
            String n = legacy.func_77653_i(l);
            return n == null || n.isBlank() || n.startsWith("item.") ? null : n;
        } catch (RuntimeException | LinkageError e) { return null; }
    }

    private boolean namesItself() {
        return overrides("func_77653_i");
    }

    /** getEntityLifespan: how long it lies on the ground (Thaumcraft's bath salts dissolve after 10 s). */
    @Override public int getEntityLifespan(ItemStack stack, net.minecraft.world.level.Level level) {
        if (!overrides("getEntityLifespan")) return super.getEntityLifespan(stack, level);
        var l = LegacyStacks.toLegacy(stack);
        return l == null ? super.getEntityLifespan(stack, level) : legacy.getEntityLifespan(l, LegacyWorlds.get(level));
    }

    /** Dropped Tinkers tools survive fire, lava and explosions. */
    @Override public boolean canBeHurtBy(ItemStack stack, net.minecraft.world.damagesource.DamageSource source) {
        return super.canBeHurtBy(stack, source) && (!overrides("hasCustomEntity") || LegacyForgeEvents.hurtsDropped(stack, source));
    }

    /** The legacy item's addInformation lines (IC2's charge and tier, GraviSuite's mode, Tinkers' tool stats). */
    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<Component> out, net.minecraft.world.item.TooltipFlag flag) {
        super.appendHoverText(stack, context, display, out, flag);
        LegacyTooltips.append(legacy, stack, out, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        String own = ownName(stack);
        if (own != null) return Component.literal(own);
        String key = LegacyContent.keyOf(stack);
        if (key != null) return Component.literal(LegacyNames.readable(LegacyContent.nameOfKey(key, path))); // an NBT variant (tin cable)
        return LegacyContent.coloured(LegacyNames.readable(LegacyContent.name(legacy, namespace, path, LegacyContent.metaOf(stack))), legacy, stack);
    }
}
