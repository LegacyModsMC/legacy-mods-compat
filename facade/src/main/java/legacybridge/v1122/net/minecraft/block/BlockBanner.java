// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockBanner extends legacybridge.v1122.net.minecraft.block.BlockContainer {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176449_a = legacybridge.v1122.net.minecraft.block.BlockHorizontal.field_185512_D; // vanilla 1.12.2
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyInteger field_176448_b = legacybridge.v1122.net.minecraft.block.properties.PropertyInteger.func_177719_a("rotation", 0, 15); // vanilla 1.12.2
    protected BlockBanner() {}

    public static class BlockBannerHanging extends legacybridge.v1122.net.minecraft.block.BlockBanner {
        public BlockBannerHanging() {}
    }

    public static class BlockBannerStanding extends legacybridge.v1122.net.minecraft.block.BlockBanner {
        public BlockBannerStanding() {}
    }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
