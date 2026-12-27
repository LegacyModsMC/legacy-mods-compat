// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockChest extends legacybridge.v1122.net.minecraft.block.BlockContainer {
    /** isOpaqueCube, isFullCube: not, as 1.12.2 (a mod's chest is lit by the air around it, not drawn black) */
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return false; }
    public Type field_149956_a = Type.BASIC;
    protected BlockChest() {}

    public enum Type {
        BASIC, TRAP;
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176459_a = legacybridge.v1122.net.minecraft.block.BlockHorizontal.field_185512_D; // vanilla 1.12.2
    // ---- added by tools/stubgen --merge
    protected BlockChest(legacybridge.v1122.net.minecraft.block.BlockChest.Type p0) {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151575_d);
        field_149956_a = p0; // chestType
    }
}
