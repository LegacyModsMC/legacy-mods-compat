package legacybridge.v1122.net.minecraftforge.items;

public class VanillaInventoryCodeHooks {
    /** the item handler of the tile entity at that point, with the tile entity; null if there is none */
    public static org.apache.commons.lang3.tuple.Pair getItemHandler(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4) {
        var te = p0.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos((int) Math.floor(p1), (int) Math.floor(p2), (int) Math.floor(p3)));
        var cap = CapabilityItemHandler.ITEM_HANDLER_CAPABILITY;
        return te != null && te.hasCapability(cap, p4) ? org.apache.commons.lang3.tuple.ImmutablePair.of(te.getCapability(cap, p4), te) : null;
    }
    protected VanillaInventoryCodeHooks() {}
}
