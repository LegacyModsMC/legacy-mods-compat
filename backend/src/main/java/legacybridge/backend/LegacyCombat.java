package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraftforge.event.entity.living.*;
import legacybridge.v1122.net.minecraftforge.event.entity.player.*;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import net.minecraft.core.component.DataComponents;

/**
 * The game's fights told to legacy mods as Forge 1.12.2's events: attack, hurt, death, drops, experience, digging speed, jumps, anvils.
 * Thaumcraft learns "burnt" and "shot" from being hurt and shields with runes, Tinkers' traits and beheading live here, Baubles drops
 * what was worn. Mod mobs post theirs themselves (EntityLivingBase). shortcut: a raised LootingLevelEvent reaches what mods drop
 * (their mobs, LivingDropsEvent), not today's loot tables, which have already rolled.
 */
final class LegacyCombat {
    private LegacyCombat() {}

    static void register(IEventBus bus) {
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent.class, LegacyCombat::hurt);
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingDeathEvent.class, e -> {
            if (LegacyDamage.legacy(e.getEntity()) instanceof EntityLivingBase l && server(e.getEntity()) && post(new LivingDeathEvent(l, LegacyDamage.source(e.getSource())), e.getEntity(), e.getSource().getEntity())) e.setCanceled(true);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingDropsEvent.class, LegacyCombat::drops);
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent.class, e -> {
            if (!server(e.getEntity()) || !(LegacyDamage.legacy(e.getEntity()) instanceof EntityLivingBase l)) return;
            var event = new LivingExperienceDropEvent(l, (EntityPlayer) LegacyDamage.legacy(e.getAttackingPlayer()), e.getDroppedExperience());
            if (post(event, e.getEntity(), e.getAttackingPlayer())) e.setCanceled(true);
            else if (event.getDroppedExperience() != e.getDroppedExperience()) e.setDroppedExperience(event.getDroppedExperience());
        });
        bus.addListener(net.neoforged.neoforge.event.entity.player.PlayerXpEvent.PickupXp.class, e -> {
            if (!server(e.getEntity())) return;
            var o = e.getOrb();
            var orb = new legacybridge.v1122.net.minecraft.entity.item.EntityXPOrb(LegacyWorlds.get(o.level()), o.getX(), o.getY(), o.getZ(), o.getValue());
            if (post(new PlayerPickupXpEvent(LegacyMenus.player(e.getEntity()), orb), e.getEntity(), null)) e.setCanceled(true);
            else if (orb.field_70530_e != o.getValue()) o.setValue(orb.field_70530_e);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.player.AttackEntityEvent.class, e -> {
            var target = server(e.getEntity()) ? LegacyDamage.legacy(e.getTarget()) : null;
            if (target != null && post(new AttackEntityEvent(LegacyMenus.player(e.getEntity()), target), e.getEntity(), null)) e.setCanceled(true);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking.class, e -> {
            if (LegacyBridgeEntity.legacyOf(e.getTarget()) instanceof legacybridge.v1122.net.minecraft.entity.Entity target)
                post(new PlayerEvent.StartTracking(LegacyMenus.player(e.getEntity()), target), null, null);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.player.PlayerEvent.BreakSpeed.class, e -> {
            if (!(LegacyBridgeEntity.legacyOf(e.getEntity()) instanceof EntityPlayer lp) || e.getPosition().isEmpty()) return; // both sides: the client digs with it too
            if (server(e.getEntity())) LegacyMenus.wearing(e.getEntity(), lp);
            var p = e.getPosition().get();
            var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(p.getX(), p.getY(), p.getZ());
            var event = new PlayerEvent.BreakSpeed(lp, LegacyWorlds.get(e.getEntity().level()).func_180495_p(pos), e.getNewSpeed(), pos);
            if (post(event, null, null)) e.setCanceled(true);
            else if (event.getNewSpeed() != event.getOriginalSpeed()) e.setNewSpeed(event.getNewSpeed());
        });
        bus.addListener(net.neoforged.neoforge.event.level.block.BreakBlockEvent.class, e -> {
            if (!(e.getPlayer() instanceof ServerPlayer sp)) return;
            var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(e.getPos().getX(), e.getPos().getY(), e.getPos().getZ());
            var world = LegacyWorlds.get(sp.level());
            if (post(new legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.BreakEvent(world, pos, world.func_180495_p(pos), LegacyMenus.player(sp)), sp, null)) e.setCanceled(true);
        });
        bus.addListener(net.neoforged.neoforge.event.entity.living.LivingEvent.LivingJumpEvent.class, e -> {
            if (!(e.getEntity() instanceof Player p) || !(LegacyBridgeEntity.legacyOf(p) instanceof EntityPlayer lp)) return;
            var m = p.getDeltaMovement();
            float fall = (float) p.fallDistance;
            LegacyPlayerTick.in(p, lp, m, fall);
            post(new LivingEvent.LivingJumpEvent(lp), null, null);
            LegacyPlayerTick.out(p, lp, m, fall, p.level().isClientSide()); // Thaumcraft's boots jump higher
        });
        bus.addListener(net.neoforged.neoforge.event.AnvilUpdateEvent.class, e -> {
            var left = LegacyStacks.toLegacy(e.getLeft());
            var right = LegacyStacks.toLegacy(e.getRight());
            if (left != null && right != null && post(new legacybridge.v1122.net.minecraftforge.event.AnvilUpdateEvent(left, right), null, null)) e.setCanceled(true);
            else if (left != null && right != null && !right.func_190926_b() && e.getOutput().isEmpty() && e.getLeft().getItem() instanceof LegacyBridgeItem) repair(e, left, right);
            if (left != null && right != null && e.getRight().is(net.minecraft.world.item.Items.ENCHANTED_BOOK) && !left.func_77973_b().isBookEnchantable(left, right)) e.setCanceled(true); // IC2's electric tools, Tinkers' tools
        });
        bus.addListener(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent.class, e -> LegacyMobView.left(e.getEntity()));
    }

    /** 1.12.2's anvil on a mod's worn tool or armour: a quarter per piece of its material, or two of the same made into one with 12% on top. */
    private static void repair(net.neoforged.neoforge.event.AnvilUpdateEvent e, ItemStack left, ItemStack right) {
        int max = left.func_77958_k(), worn = left.func_77952_i(), used = 0, work;
        if (!left.func_77984_f() || worn <= 0) return;
        if (left.func_77973_b().func_82789_a(left, right)) {
            for (int step; used < right.func_190916_E() && (step = Math.min(worn, max / 4)) > 0; used++) worn -= step;
            work = used;
        } else if (left.func_77973_b() == right.func_77973_b()) {
            worn = Math.max(0, max - (max - worn) - (max - right.func_77952_i()) - max * 12 / 100);
            work = 2;
        } else return;
        var made = left.func_77946_l();
        made.func_77964_b(worn);
        var out = LegacyStacks.toModern(made);
        if (e.getName() != null && !e.getName().isBlank() && !e.getName().equals(e.getLeft().getHoverName().getString())) { out.set(DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(e.getName())); work++; }
        var cost = DataComponents.REPAIR_COST;
        int before = e.getLeft().getOrDefault(cost, 0), other = e.getRight().getOrDefault(cost, 0);
        out.set(cost, Math.max(before, other) * 2 + 1);
        e.setOutput(out);
        e.setXpCost(before + other + work);
        e.setMaterialCost(used);
    }

    private static boolean server(Entity e) { return e.level() instanceof ServerLevel; }

    /** How much last hurt a creature, before mods changed it: while it still blinks, 1.12.2 let only a bigger hit through, and told mods only of that. */
    private static final java.util.Map<LivingEntity, Float> LAST = new java.util.WeakHashMap<>();

    private static void hurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) {
        var victim = e.getEntity();
        if (!server(victim) || !(LegacyDamage.legacy(victim) instanceof EntityLivingBase l)) return;
        var source = LegacyDamage.source(e.getSource());
        var by = e.getSource().getEntity();
        if (post(new LivingAttackEvent(l, source, e.getAmount()), victim, by)) { e.setCanceled(true); return; }
        boolean blinking = victim.damageCooldownTime > 10;
        if (blocked(victim, e.getSource(), e.getAmount())) { if (!blinking) LAST.put(victim, 0F); return; } // the shield takes it: nobody is hurt
        if (blinking && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_COOLDOWN) && e.getAmount() <= LAST.getOrDefault(victim, 0F)) {
            e.setCanceled(true); // the game compares with what mods left of the last hit, and would let the rest of this one through
            return;
        }
        LAST.put(victim, e.getAmount());
        var event = new LivingHurtEvent(l, source, e.getAmount());
        if (post(event, victim, by)) {
            e.setCanceled(true);
            lastHurt(victim, e.getAmount()); // it still counted as a hit
            if (!blinking) victim.damageCooldownTime = 20;
        } else if (event.getAmount() != e.getAmount()) e.setAmount(event.getAmount());
    }

    /** LivingEntity.lastHurt is protected: what the game takes off the next hit while the creature blinks. */
    private static void lastHurt(LivingEntity victim, float amount) {
        try {
            var f = LivingEntity.class.getDeclaredField("lastHurt");
            f.setAccessible(true);
            f.setFloat(victim, amount);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    /** Whether a raised shield will take all of it: LivingEntity.applyItemBlocking's rule, which the game applies after this event. */
    private static boolean blocked(LivingEntity victim, net.minecraft.world.damagesource.DamageSource source, float amount) {
        var shield = victim.getItemBlockingWith();
        var blocks = shield == null ? null : shield.get(DataComponents.BLOCKS_ATTACKS);
        if (blocks == null || amount <= 0F || source.getDirectEntity() instanceof net.minecraft.world.entity.projectile.arrow.AbstractArrow a && a.getPierceLevel() > 0
                || blocks.bypassedBy().map(t -> t.contains(source.typeHolder())).orElse(false)) return false;
        var from = source.getSourcePosition();
        double angle = Math.PI;
        if (from != null) {
            var to = from.subtract(victim.position());
            angle = Math.acos(new net.minecraft.world.phys.Vec3(to.x, 0, to.z).normalize().dot(net.minecraft.world.phys.Vec3.directionFromRotation(0F, victim.getYHeadRot())));
        }
        return blocks.resolveBlockedDamage(source, amount, angle) >= amount;
    }

    private static void drops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent e) {
        var victim = e.getEntity();
        if (!(victim.level() instanceof ServerLevel level) || !(LegacyDamage.legacy(victim) instanceof EntityLivingBase l)) return;
        var world = LegacyWorlds.get(level);
        var modern = new IdentityHashMap<Object, ItemEntity>();
        List<Object> list = new ArrayList<>();
        for (var item : e.getDrops()) { // an item 1.12.2 can't carry isn't shown, and drops as it is
            var view = LegacyItemEntityView.of(world, item);
            if (view != null) { modern.put(view, item); list.add(view); }
        }
        var killer = e.getSource().getEntity();
        var source = LegacyDamage.source(e.getSource());
        int looting = !(killer instanceof LivingEntity k) ? 0 : net.minecraft.world.item.enchantment.EnchantmentHelper.getEnchantmentLevel(
                level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.LOOTING), k);
        var lootingEvent = new LootingLevelEvent(l, source, looting);
        post(lootingEvent, victim, killer);
        var event = victim instanceof ServerPlayer ? new PlayerDropsEvent((EntityPlayer) l, source, list, e.isRecentlyHit()) : new LivingDropsEvent(l, source, list, lootingEvent.getLootingLevel(), e.isRecentlyHit());
        boolean cancelled = post(event, victim, killer);
        for (var view : modern.keySet()) ((LegacyItemEntityView) view).commit(); // a stack changed in place
        if (cancelled) { e.setCanceled(true); return; }
        for (Object o : list) if (!modern.containsKey(o) && o instanceof legacybridge.v1122.net.minecraft.entity.item.EntityItem added) { // a beheaded zombie's head
            var stack = LegacyStacks.toModern(added.func_92059_d());
            if (stack.isEmpty()) continue;
            var item = new ItemEntity(level, added.field_70165_t, added.field_70163_u, added.field_70161_v, stack, added.field_70159_w, added.field_70181_x, added.field_70179_y);
            item.setDefaultPickUpDelay();
            item.setPermanentlyInvulnerable(added.func_190530_aW());
            e.getDrops().add(item);
        }
        var left = java.util.Collections.newSetFromMap(new IdentityHashMap<Object, Boolean>());
        left.addAll(list);
        modern.forEach((view, item) -> { if (!left.contains(view) || item.isRemoved() || item.getItem().isEmpty()) e.getDrops().remove(item); });
    }

    /**
     * The new player after a death or the way back from the End: PlayerEvent.Clone, then what a mod left in the dead player's
     * inventory (Tinkers' soulbound, put back there from the drops) goes to the new one. The legacy player lives on across a
     * respawn, so "the original" is a second one made here from the old player's saved capabilities and inventory.
     */
    static void cloned(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone e) {
        if (!(e.getEntity() instanceof ServerPlayer now) || !(e.getOriginal() instanceof ServerPlayer was)) return;
        var lp = LegacyMenus.player(now);
        var original = new legacybridge.facade.world.BridgedPlayer(null, was.getGameProfile().name(), was.getUUID());
        original.func_145769_d(was.getId());
        LegacyPlayerCaps.load(was, original);
        original.field_70170_p = lp.field_70170_p;
        var old = was.getInventory();
        var main = original.field_71071_by.field_70462_a;
        for (int i = 0; i < main.size(); i++) if (LegacyStacks.toLegacy(old.getItem(i)) instanceof ItemStack s) main.set(i, s);
        var had = new java.util.BitSet(); // before: a mod that moves a stack empties that very object
        for (int i = 0; i < main.size(); i++) if (!((ItemStack) main.get(i)).func_190926_b()) had.set(i);
        post(new PlayerEvent.Clone(lp, original, e.isWasDeath()), now, null);
        if (!e.isWasDeath()) return; // the game carried the inventory over itself
        for (int i = had.nextSetBit(0); i >= 0; i = had.nextSetBit(i + 1)) // a mod moved it to the new player itself
            if (((ItemStack) main.get(i)).func_190926_b()) old.removeItemNoUpdate(i);
        if (was.isSpectator() || now.level().getGameRules().get(net.minecraft.world.level.gamerules.GameRules.KEEP_INVENTORY)) return;
        for (int i = 0; i < old.getContainerSize(); i++) {
            var stack = old.removeItemNoUpdate(i);
            if (!stack.isEmpty()) now.getInventory().placeItemBackInInventory(stack, net.minecraft.util.Prediction.SERVER_ONLY);
        }
    }

    /** Posts it; the players in it have their real inventory while handlers run, and what those change goes back. True if cancelled. */
    private static boolean post(Event event, Entity one, Entity two) {
        if (!(one instanceof ServerPlayer) && !(two instanceof ServerPlayer)) return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event);
        if (!(one instanceof ServerPlayer p)) return post(event, two, null);
        var lp = LegacyMenus.player(p);
        var before = LegacyMenus.syncInventory(p, lp);
        try { return two == one ? legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost(event) : post(event, two, null); }
        finally { LegacyMenus.applyInventory(p, lp, before, -1); }
    }
}
