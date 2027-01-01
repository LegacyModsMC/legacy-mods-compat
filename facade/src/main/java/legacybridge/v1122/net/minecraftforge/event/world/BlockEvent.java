package legacybridge.v1122.net.minecraftforge.event.world;

import java.util.EnumSet;
import java.util.List;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.util.EnumHand;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraftforge.common.util.BlockSnapshot;
import legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Cancelable;

public class BlockEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private World world;
    private BlockPos pos;
    private IBlockState state;
    protected BlockEvent() {}
    public BlockEvent(World world, BlockPos pos, IBlockState state) { this.world = world; this.pos = pos; this.state = state; }

    public static class BreakEvent extends BlockEvent {
        private EntityPlayer player;
        private int exp;
        public BreakEvent(World p0, BlockPos p1, IBlockState p2, EntityPlayer p3) {
            super(p0, p1, p2);
            this.player = p3;
            // shortcut: 1.12.2 started exp at the block's getExpDrop when the player could harvest it; 0 until block XP is bridged
        }
        public EntityPlayer getPlayer() { return player; }
        public int getExpToDrop() { return exp; }
        public void setExpToDrop(int exp) { this.exp = exp; }
        protected BreakEvent() {}
    }
    public static class EntityPlaceEvent extends BlockEvent {
        protected EntityPlaceEvent() {}
        public EntityPlaceEvent(World world, BlockPos pos, IBlockState state) { super(world, pos, state); }
    }
    @Cancelable
    public static class PlaceEvent extends BlockEvent.EntityPlaceEvent {
        private BlockSnapshot snapshot;
        private IBlockState placedAgainst;
        private EntityPlayer player;
        private EnumHand hand;
        protected PlaceEvent() {}
        public PlaceEvent(BlockSnapshot snapshot, IBlockState placedAgainst, EntityPlayer player, EnumHand hand) {
            super(snapshot.getWorld(), snapshot.getPos(), snapshot.getCurrentBlock());
            this.snapshot = snapshot; this.placedAgainst = placedAgainst; this.player = player; this.hand = hand;
        }
        public EntityPlayer getPlayer() { return player; }
        public EnumHand getHand() { return hand; }
        public BlockSnapshot getBlockSnapshot() { return snapshot; }
        public IBlockState getPlacedBlock() { return snapshot.getCurrentBlock(); }
        public IBlockState getPlacedAgainst() { return placedAgainst; }
    }
    public World getWorld() {
        return world;
    }
    public BlockPos getPos() {
        return pos;
    }
    public IBlockState getState() {
        return state;
    }
    public static class HarvestDropsEvent extends BlockEvent {
        public List getDrops() { return drops; }
        public float getDropChance() { return dropChance; }
        public void setDropChance(float p0) { this.dropChance = p0; }
        public EntityPlayer getHarvester() { return harvester; }
        public boolean isSilkTouching() { return silkTouching; }
        private int fortune;
        private List drops;
        private float dropChance;
        private EntityPlayer harvester;
        private boolean silkTouching;
        protected HarvestDropsEvent() {}
        public HarvestDropsEvent(World world, BlockPos pos, IBlockState state, int fortune, float dropChance, List drops, EntityPlayer harvester, boolean silkTouching) {
            super(world, pos, state);
            this.fortune = fortune; this.dropChance = dropChance; this.drops = drops; this.harvester = harvester; this.silkTouching = silkTouching;
        }
        public int getFortuneLevel() { return fortune; }
    }
    @Cancelable
    public static class NeighborNotifyEvent extends BlockEvent {
        private EnumSet notifiedSides;
        private boolean forceRedstoneUpdate;
        protected NeighborNotifyEvent() {}
        public NeighborNotifyEvent(World world, BlockPos pos, IBlockState state, EnumSet notifiedSides, boolean forceRedstoneUpdate) {
            super(world, pos, state);
            this.notifiedSides = notifiedSides; this.forceRedstoneUpdate = forceRedstoneUpdate;
        }
        public EnumSet getNotifiedSides() { return notifiedSides; }
        public boolean getForceRedstoneUpdate() { return forceRedstoneUpdate; }
    }
    @Cancelable
    public static class MultiPlaceEvent extends BlockEvent.PlaceEvent {
        private List snapshots;
        protected MultiPlaceEvent() {}
        public MultiPlaceEvent(List snapshots, IBlockState placedAgainst, EntityPlayer player, EnumHand hand) { super((BlockSnapshot) snapshots.get(0), placedAgainst, player, hand); this.snapshots = snapshots; }
        public List getReplacedBlockSnapshots() { return snapshots; }
    }
}
