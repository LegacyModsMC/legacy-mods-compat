// 1.12.2 PlayerInteractEvent, posted by the bridge (LegacyInteract).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerInteractEvent extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
    private legacybridge.v1122.net.minecraft.util.EnumHand hand;
    private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    private legacybridge.v1122.net.minecraft.util.EnumFacing face;
    protected PlayerInteractEvent() {}
    protected PlayerInteractEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face) {
        super(player);
        this.hand = hand; this.pos = pos; this.face = face;
    }
    public legacybridge.v1122.net.minecraft.util.EnumHand getHand() { return hand; }
    public legacybridge.v1122.net.minecraft.item.ItemStack getItemStack() { return getEntityPlayer().func_184586_b(hand); }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() { return pos; }
    public legacybridge.v1122.net.minecraft.util.EnumFacing getFace() { return face; }
    public legacybridge.v1122.net.minecraft.world.World getWorld() { return getEntityPlayer().field_70170_p; }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class EntityInteract extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        private legacybridge.v1122.net.minecraft.entity.Entity target;
        public EntityInteract(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.entity.Entity target) {
            super(player, hand, new legacybridge.v1122.net.minecraft.util.math.BlockPos(target), null);
            this.target = target;
        }
        public legacybridge.v1122.net.minecraft.entity.Entity getTarget() { return target; }
        protected EntityInteract() {}
    }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class RightClickBlock extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        private legacybridge.v1122.net.minecraft.util.math.Vec3d hitVec;
        public RightClickBlock(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face, legacybridge.v1122.net.minecraft.util.math.Vec3d hitVec) {
            super(player, hand, pos, face);
            this.hitVec = hitVec;
        }
        protected RightClickBlock() {}
        private legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result useBlock = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT, useItem = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT;
        /** whether the block, and the held item, get the click: DEFAULT as the game would */
        public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result getUseBlock() { return useBlock; }
        public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result getUseItem() { return useItem; }
        public void setUseBlock(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result p0) { useBlock = p0; }
        public void setUseItem(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result p0) { useItem = p0; }
        @Override public void setCanceled(boolean p0) {
            super.setCanceled(p0);
            if (p0) useBlock = useItem = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY;
        }
        public legacybridge.v1122.net.minecraft.util.math.Vec3d getHitVec() { return hitVec; }
    }

    public static class LeftClickBlock extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        public LeftClickBlock(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing face) { super(player, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, pos, face); }
        protected LeftClickBlock() {}
        private legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result useBlock = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT, useItem = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DEFAULT;
        /** whether the block, and the held item, get the click: DEFAULT as the game would */
        public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result getUseBlock() { return useBlock; }
        public legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result getUseItem() { return useItem; }
        public void setUseBlock(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result p0) { useBlock = p0; }
        public void setUseItem(legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result p0) { useItem = p0; }
        @Override public void setCanceled(boolean p0) {
            super.setCanceled(p0);
            if (p0) useBlock = useItem = legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event.Result.DENY;
        }
    }

    public static class LeftClickEmpty extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        public LeftClickEmpty(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND, new legacybridge.v1122.net.minecraft.util.math.BlockPos(player), null); }
        protected LeftClickEmpty() {}
    }

    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class EntityInteractSpecific extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        private legacybridge.v1122.net.minecraft.entity.Entity target;
        public EntityInteractSpecific(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.entity.Entity target) {
            super(player, hand, new legacybridge.v1122.net.minecraft.util.math.BlockPos(target), null);
            this.target = target;
        }
        public legacybridge.v1122.net.minecraft.entity.Entity getTarget() { return target; }
        protected EntityInteractSpecific() {}
    }
    // ---- added by tools/stubgen --merge
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class RightClickItem extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerInteractEvent {
        public RightClickItem(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) { super(player, hand, new legacybridge.v1122.net.minecraft.util.math.BlockPos(player), null); }
        protected RightClickItem() {}
    }
    // ---- added by tools/stubgen --merge
    public void setCancellationResult(legacybridge.v1122.net.minecraft.util.EnumActionResult p0) {
        legacybridge.facade.Stub.hit("PlayerInteractEvent.setCancellationResult(Lnet/minecraft/util/EnumActionResult;)V");
    }
}
