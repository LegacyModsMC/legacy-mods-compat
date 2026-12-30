package legacybridge.backend;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraftforge.common.ForgeHooks;
import legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory;
import legacybridge.v1122.net.minecraftforge.event.entity.EntityStruckByLightningEvent;
import legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TriState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;

/**
 * The player's clicks told to legacy mods as Forge 1.12.2's events: a block or an item right-clicked (server), a block left-clicked (both sides),
 * a swing at nothing (client), an entity right-clicked, and a vanilla bucket used (FillBucketEvent, which today's game no longer has).
 */
final class LegacyInteract {
    private LegacyInteract() {}

    static void register(IEventBus bus) {
        bus.addListener(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock.class, e -> {
            if (!(e.getEntity() instanceof ServerPlayer sp)) return;
            var pos = pos(e.getPos());
            var hit = e.getHitVec().getLocation();
            if (withPlayer(sp, lp -> {
                var old = new PlayerInteractEvent.RightClickBlock(lp, hand(e.getHand()), pos, face(e.getFace()), new Vec3d(hit.x, hit.y, hit.z));
                if (ForgeHooks.legacyBridgePost(old)) return true;
                if (old.getUseBlock() != Event.Result.DEFAULT) e.setUseBlock(old.getUseBlock() == Event.Result.ALLOW ? TriState.TRUE : TriState.FALSE);
                if (old.getUseItem() != Event.Result.DEFAULT) e.setUseItem(old.getUseItem() == Event.Result.ALLOW ? TriState.TRUE : TriState.FALSE);
                return false;
            })) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.FAIL);
            }
        });
        bus.addListener(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract.class, e -> {
            if (!(e.getEntity() instanceof ServerPlayer sp)) return;
            var target = LegacyDamage.legacy(e.getTarget());
            // 1.12.2's client sent two packets for one click: the place on the mob, then the mob
            if (target != null && withPlayer(sp, lp -> ForgeHooks.legacyBridgePost(new PlayerInteractEvent.EntityInteractSpecific(lp, hand(e.getHand()), target))
                    || ForgeHooks.legacyBridgePost(new PlayerInteractEvent.EntityInteract(lp, hand(e.getHand()), target)))) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.FAIL);
            }
        });
        bus.addListener(LeftClickBlock.class, e -> {
            if (e.getAction() != LeftClickBlock.Action.START || !(LegacyBridgeEntity.legacyOf(e.getEntity()) instanceof EntityPlayer lp)) return;
            ForgeHooks.legacyBridgePost(new PlayerInteractEvent.LeftClickBlock(lp, pos(e.getPos()), face(e.getFace())));
        });
        bus.addListener(LeftClickEmpty.class, e -> {
            if (LegacyBridgeEntity.legacyOf(e.getEntity()) instanceof EntityPlayer lp) ForgeHooks.legacyBridgePost(new PlayerInteractEvent.LeftClickEmpty(lp));
        });
        bus.addListener(RightClickItem.class, e -> {
            if (e.getEntity() instanceof ServerPlayer sp && withPlayer(sp, lp -> ForgeHooks.legacyBridgePost(new PlayerInteractEvent.RightClickItem(lp, hand(e.getHand()))))) {
                e.setCanceled(true);
                e.setCancellationResult(InteractionResult.FAIL);
            }
        });
        bus.addListener(RightClickItem.class, LegacyInteract::bucket);
        bus.addListener(net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent.class, e -> {
            var target = e.getEntity().level().isClientSide() ? null : LegacyDamage.legacy(e.getEntity());
            if (target != null && ForgeHooks.legacyBridgePost(new EntityStruckByLightningEvent(target))) e.setCanceled(true);
        });
    }

    /** A vanilla bucket, before the game uses it: a mod may take the click over (the Aether's portal water, aerogel from lava). */
    private static void bucket(RightClickItem e) {
        var item = e.getItemStack().getItem();
        if (!(e.getEntity() instanceof ServerPlayer sp) || item != Items.BUCKET && item != Items.WATER_BUCKET && item != Items.LAVA_BUCKET) return;
        var hand = hand(e.getHand());
        var lp = LegacyMenus.player(sp);
        var before = LegacyMenus.syncInventory(sp, lp);
        try {
            var held = lp.func_184586_b(hand);
            var world = LegacyWorlds.get(sp.level());
            var from = lp.func_174824_e(1F);
            var look = lp.func_70040_Z();
            var target = world.func_147447_a(from, from.func_72441_c(look.field_72450_a * 5, look.field_72448_b * 5, look.field_72449_c * 5), item == Items.BUCKET, false, false);
            var result = ForgeEventFactory.onBucketUse(lp, world, held, target);
            if (result == null) return;
            lp.func_184611_a(hand, (legacybridge.v1122.net.minecraft.item.ItemStack) result.func_188398_b());
            LegacyMenus.applyInventory(sp, lp, before, -1);
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS_SERVER);
        } finally { LegacyMenus.close(lp, before); }
    }

    /** Runs code with the legacy player holding today's inventory; what it changes goes back. */
    private static boolean withPlayer(ServerPlayer sp, java.util.function.Predicate<EntityPlayer> code) {
        var lp = LegacyMenus.player(sp);
        var before = LegacyMenus.syncInventory(sp, lp);
        try {
            boolean r = code.test(lp);
            LegacyMenus.applyInventory(sp, lp, before, -1);
            return r;
        } finally { LegacyMenus.close(lp, before); }
    }

    private static BlockPos pos(net.minecraft.core.BlockPos p) { return new BlockPos(p.getX(), p.getY(), p.getZ()); }
    private static EnumHand hand(InteractionHand h) { return h == InteractionHand.OFF_HAND ? EnumHand.OFF_HAND : EnumHand.MAIN_HAND; }
    private static EnumFacing face(net.minecraft.core.Direction d) { return d == null ? null : EnumFacing.values()[d.ordinal()]; }
}
