// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockContainer extends legacybridge.v1122.net.minecraft.block.Block implements legacybridge.v1122.net.minecraft.block.ITileEntityProvider {
    protected BlockContainer(legacybridge.v1122.net.minecraft.block.material.Material p0) {
        super(p0);
        field_149758_A = true; // isBlockContainer
    }
    /** getRenderType: vanilla's containers draw with their tile entity renderer */
    public legacybridge.v1122.net.minecraft.util.EnumBlockRenderType func_149645_b(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return legacybridge.v1122.net.minecraft.util.EnumBlockRenderType.INVISIBLE; }
    public void func_180663_b(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2) {
        // breakBlock: the modern block entity goes with its block
    }
    protected BlockContainer() {}
    /** eventReceived: its tile entity's receiveClientEvent */
    @Override public boolean func_189539_a(legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, int id, int param) {
        var tile = world.func_175625_s(pos);
        return tile != null && tile.func_145842_c(id, param);
    }
    protected BlockContainer(legacybridge.v1122.net.minecraft.block.material.Material material, legacybridge.v1122.net.minecraft.block.material.MapColor mapColor) {
        super(material, mapColor);
        this.field_149758_A = true; // isBlockContainer, as the (Material) constructor sets it in 1.12.2
    }
}
