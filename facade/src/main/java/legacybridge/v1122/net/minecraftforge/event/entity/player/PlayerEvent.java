package legacybridge.v1122.net.minecraftforge.event.entity.player;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public class PlayerEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    public EntityPlayer getEntityPlayer() { return (EntityPlayer) getEntity(); }
    protected PlayerEvent() {}
    /** How fast the player digs this block, both sides. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class BreakSpeed extends PlayerEvent {
        private IBlockState state;
        private float originalSpeed, newSpeed;
        private BlockPos pos;
        public BreakSpeed(EntityPlayer player, IBlockState state, float original, BlockPos pos) { super(player); this.state = state; this.originalSpeed = this.newSpeed = original; this.pos = pos; }
        protected BreakSpeed() {}
        public IBlockState getState() { return state; }
        public float getOriginalSpeed() { return originalSpeed; }
        public float getNewSpeed() { return newSpeed; }
        public void setNewSpeed(float p0) { newSpeed = p0; }
        public BlockPos getPos() { return pos; }
    }
    /** After a death or the way back from the End: the new player, and the old one with what mods had attached and what it carried. */
    public static class Clone extends PlayerEvent {
        private EntityPlayer original;
        private boolean wasDeath;
        public Clone(EntityPlayer player, EntityPlayer original, boolean wasDeath) { super(player); this.original = original; this.wasDeath = wasDeath; }
        public EntityPlayer getOriginal() { return original; }
        public boolean isWasDeath() { return wasDeath; }
        protected Clone() {}
    }
    public PlayerEvent(EntityPlayer player) { super(player); }
    /** A player starts to see an entity (Baubles sends what that player wears). */
    public static class StartTracking extends PlayerEvent {
        private Entity target;
        public StartTracking(EntityPlayer player, Entity target) { super(player); this.target = target; }
        protected StartTracking() {}
        public Entity getTarget() { return target; }
    }
    public static class Visibility extends PlayerEvent {
        private double modifier = 1.0;
        public void modifyVisibility(double mod) { modifier *= mod; }
        public double getVisibilityModifier() { return modifier; }
        protected Visibility() {}
        public Visibility(EntityPlayer player) { super(player); }
    }
}
