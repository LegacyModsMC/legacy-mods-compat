// 1.12.2 PlayerInteractEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event;

public class PlayerInteractEvent extends PlayerEvent {
    private EnumHand hand;
    private BlockPos pos;
    private EnumFacing face;
    protected PlayerInteractEvent() {}
    protected PlayerInteractEvent(EntityPlayer player, EnumHand hand, BlockPos pos, EnumFacing face) {
        super(player);
        this.hand = hand; this.pos = pos; this.face = face;
    }
    public EnumHand getHand() { return hand; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getItemStack() { return getEntityPlayer().func_184586_b(hand); }
    public BlockPos getPos() { return pos; }
    public EnumFacing getFace() { return face; }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return getEntityPlayer().field_70170_p; }

    @Cancelable
    public static class EntityInteract extends PlayerInteractEvent {
        private Entity target;
        public EntityInteract(EntityPlayer player, EnumHand hand, Entity target) {
            super(player, hand, new BlockPos(target), null);
            this.target = target;
        }
        public Entity getTarget() { return target; }
        protected EntityInteract() {}
    }

    @Cancelable
    public static class RightClickBlock extends PlayerInteractEvent {
        private Vec3d hitVec;
        public RightClickBlock(EntityPlayer player, EnumHand hand, BlockPos pos, EnumFacing face, Vec3d hitVec) {
            super(player, hand, pos, face);
            this.hitVec = hitVec;
        }
        protected RightClickBlock() {}
        private Event.Result useBlock = Event.Result.DEFAULT, useItem = Event.Result.DEFAULT;
        /** whether the block, and the held item, get the click: DEFAULT as the game would */
        public Event.Result getUseBlock() { return useBlock; }
        public Event.Result getUseItem() { return useItem; }
        public void setUseBlock(Event.Result p0) { useBlock = p0; }
        public void setUseItem(Event.Result p0) { useItem = p0; }
        @Override public void setCanceled(boolean p0) {
            super.setCanceled(p0);
            if (p0) useBlock = useItem = Event.Result.DENY;
        }
        public Vec3d getHitVec() { return hitVec; }
    }

    public static class LeftClickBlock extends PlayerInteractEvent {
        public LeftClickBlock(EntityPlayer player, BlockPos pos, EnumFacing face) { super(player, EnumHand.MAIN_HAND, pos, face); }
        protected LeftClickBlock() {}
        private Event.Result useBlock = Event.Result.DEFAULT, useItem = Event.Result.DEFAULT;
        /** whether the block, and the held item, get the click: DEFAULT as the game would */
        public Event.Result getUseBlock() { return useBlock; }
        public Event.Result getUseItem() { return useItem; }
        public void setUseBlock(Event.Result p0) { useBlock = p0; }
        public void setUseItem(Event.Result p0) { useItem = p0; }
        @Override public void setCanceled(boolean p0) {
            super.setCanceled(p0);
            if (p0) useBlock = useItem = Event.Result.DENY;
        }
    }

    public static class LeftClickEmpty extends PlayerInteractEvent {
        public LeftClickEmpty(EntityPlayer player) { super(player, EnumHand.MAIN_HAND, new BlockPos(player), null); }
        protected LeftClickEmpty() {}
    }

    @Cancelable
    public static class EntityInteractSpecific extends PlayerInteractEvent {
        private Entity target;
        public EntityInteractSpecific(EntityPlayer player, EnumHand hand, Entity target) {
            super(player, hand, new BlockPos(target), null);
            this.target = target;
        }
        public Entity getTarget() { return target; }
        protected EntityInteractSpecific() {}
    }
    @Cancelable
    public static class RightClickItem extends PlayerInteractEvent {
        public RightClickItem(EntityPlayer player, EnumHand hand) { super(player, hand, new BlockPos(player), null); }
        protected RightClickItem() {}
    }
}
