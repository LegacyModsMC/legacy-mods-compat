// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.items;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VanillaInventoryCodeHooks {
    /** the item handler of the tile entity at that point, with the tile entity; null if there is none */
    public static org.apache.commons.lang3.tuple.Pair getItemHandler(legacybridge.v1122.net.minecraft.world.World p0, double p1, double p2, double p3, legacybridge.v1122.net.minecraft.util.EnumFacing p4) {
        var te = p0.func_175625_s(new legacybridge.v1122.net.minecraft.util.math.BlockPos((int) Math.floor(p1), (int) Math.floor(p2), (int) Math.floor(p3)));
        var cap = legacybridge.v1122.net.minecraftforge.items.CapabilityItemHandler.ITEM_HANDLER_CAPABILITY;
        return te != null && te.hasCapability(cap, p4) ? org.apache.commons.lang3.tuple.ImmutablePair.of(te.getCapability(cap, p4), te) : null;
    }
    protected VanillaInventoryCodeHooks() {}
}
