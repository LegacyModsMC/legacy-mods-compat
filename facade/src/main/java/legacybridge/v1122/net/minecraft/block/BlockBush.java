// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockBush extends legacybridge.v1122.net.minecraft.block.Block implements legacybridge.v1122.net.minecraftforge.common.IPlantable {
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
    public void func_180650_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state, java.util.Random rand) {}
    /** canBlockStay: the block below must sustain this plant, as 1.12.2 */
    public boolean func_180671_f(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        legacybridge.v1122.net.minecraft.util.math.BlockPos down = pos.func_177977_b();
        legacybridge.v1122.net.minecraft.block.state.IBlockState soil = world.func_180495_p(down);
        if (state.func_177230_c() == this && this instanceof legacybridge.v1122.net.minecraftforge.common.IPlantable p)
            return soil.func_177230_c().canSustainPlant(soil, world, down, legacybridge.v1122.net.minecraft.util.EnumFacing.UP, p);
        legacybridge.v1122.net.minecraft.block.Block b = soil.func_177230_c();
        return b == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150458_ak;
    }
    public legacybridge.v1122.net.minecraftforge.common.EnumPlantType getPlantType(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        var id = getRegistryName();
        if (id == null || !id.func_110624_b().equals("minecraft")) return legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Plains;
        return switch (id.func_110623_a()) { // Forge's list
            case "wheat", "carrots", "potatoes", "beetroots", "melon_stem", "pumpkin_stem" -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Crop;
            case "deadbush" -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Desert;
            case "waterlily" -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Water;
            case "brown_mushroom", "red_mushroom" -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Cave;
            case "nether_wart" -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Nether;
            default -> legacybridge.v1122.net.minecraftforge.common.EnumPlantType.Plains;
        };
    }
    /** Forge: the plant standing there, else its default state */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState getPlant(legacybridge.v1122.net.minecraft.world.IBlockAccess world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        var s = world.func_180495_p(pos);
        return s.func_177230_c() == this ? s : func_176223_P();
    }
    /** canSustainBush */
    protected boolean func_185514_i(legacybridge.v1122.net.minecraft.block.state.IBlockState p0) {
        legacybridge.v1122.net.minecraft.block.Block b = p0.func_177230_c();
        return b == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d || b == legacybridge.v1122.net.minecraft.init.Blocks.field_150458_ak;
    }
    /** isOpaqueCube / isFullCube: a plant is neither, as 1.12.2 */
    @Override public boolean func_149662_c(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return false; }
    @Override public boolean func_149686_d(legacybridge.v1122.net.minecraft.block.state.IBlockState s) { return false; }
    // ---- added by tools/stubgen --merge
    protected void func_176475_e(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.state.IBlockState p2) {
        legacybridge.facade.Stub.hit("BlockBush.func_176475_e(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)V");
    }
}
