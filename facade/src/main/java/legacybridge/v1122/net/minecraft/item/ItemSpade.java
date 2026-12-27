// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemSpade extends legacybridge.v1122.net.minecraft.item.ItemTool {
    public ItemSpade(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material) { super(1.5F, -3.0F, material, java.util.Set.of()); }
    protected ItemSpade() { this(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial.WOOD); }
    /** onItemUse, as 1.12.2: grass becomes a path */
    @Override public legacybridge.v1122.net.minecraft.util.EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.EnumFacing face, float x, float y, float z) {
        var stack = player.func_184586_b(hand);
        if (!player.func_175151_a(pos.func_177972_a(face), face, stack)) return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL;
        if (face == legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN || !world.func_175623_d(pos.func_177984_a())) return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS;
        var state = world.func_180495_p(pos);
        var block = state.func_177230_c();
        var to = block == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c ? legacybridge.v1122.net.minecraft.init.Blocks.field_185774_da.func_176223_P() : null;
        if (to == null) return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS;
        world.func_184133_a(player, pos, legacybridge.v1122.net.minecraft.init.SoundEvents.field_187771_eN, legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS, 1F, 1F);
        if (!world.field_72995_K) {
            world.func_180501_a(pos, to, 11);
            stack.func_77972_a(1, player);
        }
        return legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS;
    }
    /** canHarvestBlock: snow */
    public boolean func_150897_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { var m = state.func_185904_a(); return m == legacybridge.v1122.net.minecraft.block.material.Material.field_151597_y || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151596_z; }
    // ---- added by tools/stubgen --merge
    // EFFECTIVE_ON, as 1.12.2 (list extracted from the client jar)
    public static java.util.Set field_150916_c = legacybridge.v1122.net.minecraft.item.ItemTool.legacyBridgeBlocks("clay", "dirt", "farmland", "grass", "gravel", "mycelium", "sand", "snow", "snow_layer", "soul_sand", "grass_path", "concrete_powder");
}
