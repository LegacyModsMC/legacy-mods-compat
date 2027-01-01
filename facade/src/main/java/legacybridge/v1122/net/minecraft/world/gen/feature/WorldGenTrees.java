package legacybridge.v1122.net.minecraft.world.gen.feature;

public class WorldGenTrees extends WorldGenAbstractTree {
    // shortcut: only the base of the shrub; no mod here grows this tree itself, it does nothing
    public WorldGenTrees(boolean notify) { super(notify); }
    protected WorldGenTrees() {}
}
