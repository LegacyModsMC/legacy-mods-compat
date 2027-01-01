package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.util.EnumActionResult;

public class ItemSpade extends ItemTool {
    public ItemSpade(Item.ToolMaterial material) { super(1.5F, -3.0F, material, java.util.Set.of()); }
    protected ItemSpade() { this(Item.ToolMaterial.WOOD); }
    /** onItemUse, as 1.12.2: grass becomes a path */
    @Override public EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.EnumFacing face, float x, float y, float z) {
        var stack = player.func_184586_b(hand);
        if (!player.func_175151_a(pos.func_177972_a(face), face, stack)) return EnumActionResult.FAIL;
        if (face == legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN || !world.func_175623_d(pos.func_177984_a())) return EnumActionResult.PASS;
        var state = world.func_180495_p(pos);
        var block = state.func_177230_c();
        var to = block == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c ? legacybridge.v1122.net.minecraft.init.Blocks.field_185774_da.func_176223_P() : null;
        if (to == null) return EnumActionResult.PASS;
        world.func_184133_a(player, pos, legacybridge.v1122.net.minecraft.init.SoundEvents.field_187771_eN, legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS, 1F, 1F);
        if (!world.field_72995_K) {
            world.func_180501_a(pos, to, 11);
            stack.func_77972_a(1, player);
        }
        return EnumActionResult.SUCCESS;
    }
    /** canHarvestBlock: snow */
    public boolean func_150897_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { var m = state.func_185904_a(); return m == legacybridge.v1122.net.minecraft.block.material.Material.field_151597_y || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151596_z; }
    // EFFECTIVE_ON, as 1.12.2 (list extracted from the client jar)
    public static java.util.Set field_150916_c = ItemTool.legacyBridgeBlocks("clay", "dirt", "farmland", "grass", "gravel", "mycelium", "sand", "snow", "snow_layer", "soul_sand", "grass_path", "concrete_powder");
}
