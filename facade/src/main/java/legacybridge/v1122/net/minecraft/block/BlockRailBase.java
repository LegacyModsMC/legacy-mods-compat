// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
// shortcut: not abstract (1.12.2 is) so VanillaContent can build vanilla slabs/rails from it; give it real subclasses if a mod needs isDouble()/rail shapes.
public class BlockRailBase extends legacybridge.v1122.net.minecraft.block.Block {
    public void onMinecartPass(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.item.EntityMinecart p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2) {
        legacybridge.facade.Stub.hit("BlockRailBase.onMinecartPass(Lnet/minecraft/world/World;Lnet/minecraft/entity/item/EntityMinecart;Lnet/minecraft/util/math/BlockPos;)V");
    }
    protected BlockRailBase() { super(legacybridge.v1122.net.minecraft.block.material.Material.field_151594_q); func_149711_c(0.7F); }
    // ---- added by tools/stubgen --merge
    public static boolean func_176562_d(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return func_176563_d(p0.func_180495_p(p1)); // isRailBlock
    }
    public static boolean func_176563_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        return p0.func_177230_c() instanceof BlockRailBase; // isRailBlock
    }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
