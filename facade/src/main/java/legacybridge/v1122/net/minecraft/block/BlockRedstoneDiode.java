// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockRedstoneDiode extends legacybridge.v1122.net.minecraft.block.BlockHorizontal {
    protected BlockRedstoneDiode() {}
    /** isDiode: a repeater or comparator */
    public static boolean func_185546_B(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        var name = p0.func_177230_c().getRegistryName();
        return name != null && name.func_110624_b().equals("minecraft") && (name.func_110623_a().endsWith("_repeater") || name.func_110623_a().endsWith("_comparator"));
    }
    // ---- added by tools/stubgen --merge
    public boolean func_149667_c(legacybridge.v1122.net.minecraft.block.Block p0) {
        legacybridge.facade.Stub.hit("BlockRedstoneDiode.func_149667_c(Lnet/minecraft/block/Block;)Z");
        return false;
    }
    /** isFullCube */
    public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
    /** isOpaqueCube */
    public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) { return false; }
}
