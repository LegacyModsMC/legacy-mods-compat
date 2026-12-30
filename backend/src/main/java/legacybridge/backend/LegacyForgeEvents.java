package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;
import legacybridge.v1122.net.minecraft.entity.item.EntityItem;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot;
import legacybridge.v1122.net.minecraftforge.event.entity.living.EnderTeleportEvent;
import legacybridge.v1122.net.minecraftforge.event.world.BlockEvent;
import legacybridge.v1122.net.minecraftforge.event.world.ChunkWatchEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.item.ItemExpireEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.level.NoteBlockEvent;

import static legacybridge.v1122.net.minecraftforge.common.ForgeHooks.legacyBridgePost;

/**
 * World and item events told to legacy mods as Forge 1.12.2's: a note block played (Thaumcraft's arcane ear), a dropped item running out of
 * time (bath salts) or thrown, an ender teleport (Tinkers' enderference stops it), food eaten, a chunk sent to a player (BuildCraft's
 * pipe wires, Thaumcraft's seals) and a block placed.
 */
final class LegacyForgeEvents {
    private LegacyForgeEvents() {}

    static void register(IEventBus bus) {
        bus.addListener(NoteBlockEvent.Play.class, e -> {
            if (!(e.getLevel() instanceof Level level)) return;
            var kinds = legacybridge.v1122.net.minecraftforge.event.world.NoteBlockEvent.Instrument.values(); // the same first ten, in the same order; newer ones are a piano to mods
            int kind = e.getInstrument().ordinal();
            if (legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.world.NoteBlockEvent.Play(LegacyWorlds.get(level), pos(e.getPos()), NeoForgeWorldAccess.legacyState(e.getState()), e.getVanillaNoteId(), kinds[kind < kinds.length ? kind : 0]))) e.setCanceled(true);
        });
        bus.addListener(ItemExpireEvent.class, LegacyForgeEvents::expire);
        bus.addListener(net.neoforged.neoforge.event.CommandEvent.class, LegacyCommands::event);
        bus.addListener(net.neoforged.neoforge.event.ServerChatEvent.class, LegacyForgeEvents::chat);
        bus.addListener(ItemTossEvent.class, e -> {
            if (!(e.getPlayer() instanceof ServerPlayer sp)) return;
            var view = LegacyItemEntityView.of(LegacyWorlds.get(sp.level()), e.getEntity());
            if (view != null && legacyBridgePost(new legacybridge.v1122.net.minecraftforge.event.entity.item.ItemTossEvent(view, LegacyMenus.player(sp)))) e.setCanceled(true);
        });
        bus.addListener(EntityTeleportEvent.EnderEntity.class, e -> teleport(e, 0));
        bus.addListener(EntityTeleportEvent.EnderPearl.class, e -> e.setAttackDamage(teleport(e, e.getAttackDamage())));
        bus.addListener(LivingEntityUseItemEvent.Finish.class, e -> {
            if (e.getEntity().level().isClientSide()) return;
            var item = LegacyStacks.toLegacy(e.getItem());
            var result = item == null ? null : LegacyStacks.toLegacy(e.getResultStack());
            if (result == null || !(LegacyDamage.legacy(e.getEntity()) instanceof EntityLivingBase who)) return;
            var event = new legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Finish(who, item, e.getDuration(), result);
            var was = result.func_77946_l();
            legacyBridgePost(event);
            if (!legacybridge.v1122.net.minecraft.item.ItemStack.func_77989_b(event.getResultStack(), was)) e.setResultStack(LegacyStacks.toModern(event.getResultStack()));
        });
        // 1.12.2 posted Watch once the chunk itself was on its way: that is Sent today
        bus.addListener(net.neoforged.neoforge.event.level.ChunkWatchEvent.Sent.class, e -> {
            if (player(e.getPlayer()) instanceof EntityPlayerMP p) legacyBridgePost(new ChunkWatchEvent.Watch(LegacyWorlds.get(e.getLevel()).func_72964_e(e.getPos().x(), e.getPos().z()), p));
        });
        bus.addListener(net.neoforged.neoforge.event.level.ChunkWatchEvent.UnWatch.class, e -> {
            if (player(e.getPlayer()) instanceof EntityPlayerMP p) legacyBridgePost(new ChunkWatchEvent.UnWatch(LegacyWorlds.get(e.getLevel()).func_72964_e(e.getPos().x(), e.getPos().z()), p));
        });
        bus.addListener(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent.class, LegacyForgeEvents::place);
        bus.addListener(net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent.class, LegacyForgeEvents::place);
    }

    private static EntityPlayer player(ServerPlayer sp) { return LegacyMenus.player(sp); }

    /** A chat line: mods may swallow it (an answer to their own question) or replace it. */
    private static void chat(net.neoforged.neoforge.event.ServerChatEvent e) {
        if (!(player(e.getPlayer()) instanceof EntityPlayerMP p)) return;
        var line = new legacybridge.v1122.net.minecraft.util.text.TextComponentString(e.getMessage().getString());
        var event = new legacybridge.v1122.net.minecraftforge.event.ServerChatEvent(p, e.getRawText(), line);
        if (legacyBridgePost(event)) e.setCanceled(true);
        else if (event.getComponent() != line && event.getComponent() != null) e.setMessage(net.minecraft.network.chat.Component.literal(event.getComponent().func_150254_d()));
    }

    private static float teleport(EntityTeleportEvent e, float damage) {
        if (!(LegacyDamage.legacy(e.getEntity()) instanceof EntityLivingBase who)) return damage;
        var event = new EnderTeleportEvent(who, e.getTargetX(), e.getTargetY(), e.getTargetZ(), damage);
        if (legacyBridgePost(event)) ((net.neoforged.bus.api.ICancellableEvent) e).setCanceled(true);
        e.setTargetX(event.getTargetX()); e.setTargetY(event.getTargetY()); e.setTargetZ(event.getTargetZ());
        return event.getAttackDamage();
    }

    /** Placed by a player; a mod may refuse it (Thaumcraft: no building beside an eldritch guardian's boss). */
    private static void place(net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        var world = LegacyWorlds.get(sp.level());
        var lp = LegacyMenus.player(sp);
        var against = NeoForgeWorldAccess.legacyState(e.getPlacedAgainst());
        var hand = sp.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND; // shortcut: today's event doesn't say which hand, no target mod asks
        var event = e instanceof net.neoforged.neoforge.event.level.BlockEvent.EntityMultiPlaceEvent m
                ? new BlockEvent.MultiPlaceEvent(m.getReplacedBlockSnapshots().stream().map(s -> snapshot(world, s)).toList(), against, lp, hand)
                : new BlockEvent.PlaceEvent(snapshot(world, e.getBlockSnapshot()), against, lp, hand);
        if (legacyBridgePost(event)) e.setCanceled(true);
    }

    private static BlockSnapshot snapshot(legacybridge.v1122.net.minecraft.world.World world, net.neoforged.neoforge.common.util.BlockSnapshot s) {
        return new BlockSnapshot(world, pos(s.getPos()), NeoForgeWorldAccess.legacyState(s.getState()));
    }

    /** A dropped item's time is up: a handler may turn it into something (bath salts in water) or keep it longer. */
    private static void expire(ItemExpireEvent e) {
        ItemEntity modern = e.getEntity();
        var world = LegacyWorlds.get(modern.level());
        var view = LegacyItemEntityView.of(world, modern);
        if (view == null) return;
        var stack = view.func_92059_d();
        var own = modern.getItem().getItem() instanceof LegacyBridgeItem ? customEntity(stack, world, view) : null;
        var event = new legacybridge.v1122.net.minecraftforge.event.entity.item.ItemExpireEvent(own == null ? view : own, stack.func_77973_b().getEntityLifespan(stack, world));
        if (!legacyBridgePost(event)) return;
        if (modern.getAge() + event.getExtraLife() >= 32000) modern.setUnlimitedLifetime(); // the age is a short: a kept item would run out of numbers and vanish
        else e.addExtraLife(event.getExtraLife());
    }

    /** The entity a mod makes for its dropped item (hasCustomEntity: Tinkers' tools don't burn or vanish), only to ask it things; null if it has none. */
    static EntityItem customEntity(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, EntityItem at) {
        if (!stack.func_77973_b().hasCustomEntity(stack)) return null;
        return stack.func_77973_b().createEntity(world, at == null ? new EntityItem(world, 0, 0, 0, stack) : at, stack) instanceof EntityItem i ? i : null;
    }

    /** Whether this damage hurts the dropped legacy item. */
    static boolean hurtsDropped(ItemStack stack, net.minecraft.world.damagesource.DamageSource source) {
        if (source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return true;
        var l = LegacyStacks.toLegacy(stack);
        var own = l == null ? null : customEntity(l, null, null);
        if (own == null) return true;
        if (own.func_70045_F() && source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)) return false;
        return !legacybridge.facade.Overrides.has(own.getClass(), EntityItem.class, "func_70097_a") || own.func_70097_a(LegacyDamage.source(source), 0F);
    }

    private static BlockPos pos(net.minecraft.core.BlockPos p) { return new BlockPos(p.getX(), p.getY(), p.getZ()); }
}
