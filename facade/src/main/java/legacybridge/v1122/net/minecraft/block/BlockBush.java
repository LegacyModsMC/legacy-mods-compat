// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraftforge.common.EnumPlantType;

public class BlockBush extends Block implements legacybridge.v1122.net.minecraftforge.common.IPlantable {
    /** 1.12.2: PLANTS material, ticks randomly (creative tab DECORATIONS not modelled yet) */
    public BlockBush(legacybridge.v1122.net.minecraft.block.material.Material material) {
        super(material);
        func_149675_a(true);
    }
    protected BlockBush() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151585_k);
        func_149675_a(true);
    }
    /** updateTick. shortcut: no checkAndDropBlock (a bush on a broken support stays); add with neighbour updates */
    public void func_180650_b(legacybridge.v1122.net.minecraft.world.World world, BlockPos pos, IBlockState state, java.util.Random rand) {}
    /** canBlockStay: the block below must sustain this plant, as 1.12.2 */
    public boolean func_180671_f(legacybridge.v1122.net.minecraft.world.World world, BlockPos pos, IBlockState state) {
        BlockPos down = pos.func_177977_b();
        IBlockState soil = world.func_180495_p(down);
        if (state.func_177230_c() == this && this instanceof legacybridge.v1122.net.minecraftforge.common.IPlantable p)
            return soil.func_177230_c().canSustainPlant(soil, world, down, legacybridge.v1122.net.minecraft.util.EnumFacing.UP, p);
        Block b = soil.func_177230_c();
        return b == Blocks.field_150349_c || b == Blocks.field_150346_d || b == Blocks.field_150458_ak;
    }
    public EnumPlantType getPlantType(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, BlockPos p1) {
        var id = getRegistryName();
        if (id == null || !id.func_110624_b().equals("minecraft")) return EnumPlantType.Plains;
        return switch (id.func_110623_a()) { // Forge's list
            case "wheat", "carrots", "potatoes", "beetroots", "melon_stem", "pumpkin_stem" -> EnumPlantType.Crop;
            case "deadbush" -> EnumPlantType.Desert;
            case "waterlily" -> EnumPlantType.Water;
            case "brown_mushroom", "red_mushroom" -> EnumPlantType.Cave;
            case "nether_wart" -> EnumPlantType.Nether;
            default -> EnumPlantType.Plains;
        };
    }
    /** Forge: the plant standing there, else its default state */
    public IBlockState getPlant(legacybridge.v1122.net.minecraft.world.IBlockAccess world, BlockPos pos) {
        var s = world.func_180495_p(pos);
        return s.func_177230_c() == this ? s : func_176223_P();
    }
    /** canSustainBush */
    protected boolean func_185514_i(IBlockState p0) {
        Block b = p0.func_177230_c();
        return b == Blocks.field_150349_c || b == Blocks.field_150346_d || b == Blocks.field_150458_ak;
    }
    /** isOpaqueCube / isFullCube: a plant is neither, as 1.12.2 */
    @Override public boolean func_149662_c(IBlockState s) { return false; }
    @Override public boolean func_149686_d(IBlockState s) { return false; }
}
