// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.event.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private legacybridge.v1122.net.minecraft.world.World world;
    private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    private legacybridge.v1122.net.minecraft.block.state.IBlockState state;
    protected BlockEvent() {}
    public BlockEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { this.world = world; this.pos = pos; this.state = state; }

    public static class BreakEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent {
        private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
        private int exp;
        public BreakEvent(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3) {
            super(p0, p1, p2);
            this.player = p3;
            // shortcut: 1.12.2 started exp at the block's getExpDrop when the player could harvest it; 0 until block XP is bridged
        }
        public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getPlayer() { return player; }
        public int getExpToDrop() { return exp; }
        public void setExpToDrop(int exp) { this.exp = exp; }
        protected BreakEvent() {}
    }
    // ---- added by tools/stubgen --merge
    public static class EntityPlaceEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent {
        protected EntityPlaceEvent() {}
        public EntityPlaceEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state) { super(world, pos, state); }
    }
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class PlaceEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.EntityPlaceEvent {
        private legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot snapshot;
        private legacybridge.v1122.net.minecraft.block.state.IBlockState placedAgainst;
        private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player;
        private legacybridge.v1122.net.minecraft.util.EnumHand hand;
        protected PlaceEvent() {}
        public PlaceEvent(legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot snapshot, legacybridge.v1122.net.minecraft.block.state.IBlockState placedAgainst, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) {
            super(snapshot.getWorld(), snapshot.getPos(), snapshot.getCurrentBlock());
            this.snapshot = snapshot; this.placedAgainst = placedAgainst; this.player = player; this.hand = hand;
        }
        public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getPlayer() { return player; }
        public legacybridge.v1122.net.minecraft.util.EnumHand getHand() { return hand; }
        public legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot getBlockSnapshot() { return snapshot; }
        public legacybridge.v1122.net.minecraft.block.state.IBlockState getPlacedBlock() { return snapshot.getCurrentBlock(); }
        public legacybridge.v1122.net.minecraft.block.state.IBlockState getPlacedAgainst() { return placedAgainst; }
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.World getWorld() {
        return world;
    }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getPos() {
        return pos;
    }
    public legacybridge.v1122.net.minecraft.block.state.IBlockState getState() {
        return state;
    }
    public static class HarvestDropsEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent {
        public java.util.List getDrops() { return drops; }
        public float getDropChance() { return dropChance; }
        public void setDropChance(float p0) { this.dropChance = p0; }
        public legacybridge.v1122.net.minecraft.entity.player.EntityPlayer getHarvester() { return harvester; }
        public boolean isSilkTouching() { return silkTouching; }
        private int fortune;
        private java.util.List drops;
        private float dropChance;
        private legacybridge.v1122.net.minecraft.entity.player.EntityPlayer harvester;
        private boolean silkTouching;
        protected HarvestDropsEvent() {}
        public HarvestDropsEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, int fortune, float dropChance, java.util.List drops, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer harvester, boolean silkTouching) {
            super(world, pos, state);
            this.fortune = fortune; this.dropChance = dropChance; this.drops = drops; this.harvester = harvester; this.silkTouching = silkTouching;
        }
        public int getFortuneLevel() { return fortune; }
    }
    // ---- added by tools/stubgen --merge
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class NeighborNotifyEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent {
        private java.util.EnumSet notifiedSides;
        private boolean forceRedstoneUpdate;
        protected NeighborNotifyEvent() {}
        public NeighborNotifyEvent(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, java.util.EnumSet notifiedSides, boolean forceRedstoneUpdate) {
            super(world, pos, state);
            this.notifiedSides = notifiedSides; this.forceRedstoneUpdate = forceRedstoneUpdate;
        }
        public java.util.EnumSet getNotifiedSides() { return notifiedSides; }
        public boolean getForceRedstoneUpdate() { return forceRedstoneUpdate; }
    }
    // ---- added by tools/stubgen --merge
    @legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable
    public static class MultiPlaceEvent extends legacybridge.v1122.net.minecraftforge.event.world.BlockEvent.PlaceEvent {
        private java.util.List snapshots;
        protected MultiPlaceEvent() {}
        public MultiPlaceEvent(java.util.List snapshots, legacybridge.v1122.net.minecraft.block.state.IBlockState placedAgainst, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.EnumHand hand) { super((legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot) snapshots.get(0), placedAgainst, player, hand); this.snapshots = snapshots; }
        public java.util.List getReplacedBlockSnapshots() { return snapshots; }
    }
}
