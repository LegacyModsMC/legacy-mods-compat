package legacybridge.v1122.net.minecraft.block;

public class BlockChest extends BlockContainer {
    /** isOpaqueCube, isFullCube: not, as 1.12.2 (a mod's chest is lit by the air around it, not drawn black) */
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    public Type field_149956_a = Type.BASIC;
    protected BlockChest() {}

    public enum Type {
        BASIC, TRAP;
    }
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176459_a = BlockHorizontal.field_185512_D; // vanilla 1.12.2
    protected BlockChest(BlockChest.Type p0) {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151575_d);
        field_149956_a = p0; // chestType
    }
}
