// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockCauldron extends legacybridge.v1122.net.minecraft.block.Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyInteger field_176591_a;
    public void func_176590_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2, int p3) {
        p0.func_180501_a(p1, p2.func_177226_a(field_176591_a, Math.max(0, Math.min(3, p3))), 2); // setWaterLevel
    }
    public BlockCauldron() {}
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
