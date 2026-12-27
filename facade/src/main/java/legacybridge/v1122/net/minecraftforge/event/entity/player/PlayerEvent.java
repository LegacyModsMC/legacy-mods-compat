// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.entity.player;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlayerEvent extends legacybridge.v1122.net.minecraftforge.event.entity.living.LivingEvent {
    public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getEntityPlayer() { return (legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) getEntity(); }
    protected PlayerEvent() {}
    // ---- added by tools/stubgen --merge
    /** How fast the player digs this block, both sides. */
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class BreakSpeed extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
        private legacybridge.v1122.net.minecraft.block.state.IBlockState state;
        private float originalSpeed, newSpeed;
        private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
        public BreakSpeed(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.block.state.IBlockState state, float original, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { super(player); this.state = state; this.originalSpeed = this.newSpeed = original; this.pos = pos; }
        protected BreakSpeed() {}
        public legacybridge.v1122.net.minecraft.block.state.IBlockState getState() { return state; }
        public float getOriginalSpeed() { return originalSpeed; }
        public float getNewSpeed() { return newSpeed; }
        public void setNewSpeed(float p0) { newSpeed = p0; }
        public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() { return pos; }
    }
    /** After a death or the way back from the End: the new player, and the old one with what mods had attached and what it carried. */
    public static class Clone extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
        private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer original;
        private boolean wasDeath;
        public Clone(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer original, boolean wasDeath) { super(player); this.original = original; this.wasDeath = wasDeath; }
        public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getOriginal() { return original; }
        public boolean isWasDeath() { return wasDeath; }
        protected Clone() {}
    }
    // ---- added by tools/stubgen --merge
    public PlayerEvent(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }
    // ---- added by tools/stubgen --merge
    /** A player starts to see an entity (Baubles sends what that player wears). */
    public static class StartTracking extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
        private legacybridge.v1122.net.minecraft.entity.Entity target;
        public StartTracking(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.entity.Entity target) { super(player); this.target = target; }
        protected StartTracking() {}
        public legacybridge.v1122.net.minecraft.entity.Entity getTarget() { return target; }
    }
    // ---- added by tools/stubgen --merge
    public static class Visibility extends legacybridge.v1122.net.minecraftforge.event.entity.player.PlayerEvent {
        private double modifier = 1.0;
        public void modifyVisibility(double mod) { modifier *= mod; }
        public double getVisibilityModifier() { return modifier; }
        protected Visibility() {}
        public Visibility(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { super(player); }
    }
}
