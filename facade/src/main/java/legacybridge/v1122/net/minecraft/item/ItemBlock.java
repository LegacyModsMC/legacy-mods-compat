// Started as a GENERATED STUB (tools/stubgen); partly hand-implemented.
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemBlock extends legacybridge.v1122.net.minecraft.item.Item {
    public legacybridge.v1122.net.minecraft.block.Block field_150939_a;
    /** Item form of a block; the bridge uses field_150939_a to pair it with that block's modern item. */
    public ItemBlock(legacybridge.v1122.net.minecraft.block.Block p0) {
        this.field_150939_a = p0;
    }
    /**
     * onItemUse, as 1.12.2: place the block at the clicked position (or the next one out if that isn't replaceable).
     * shortcut: no place sound (vanilla-path sound, K19); add with World.playSound.
     */
    public legacybridge.v1122.net.minecraft.util.EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.func_180495_p(pos).func_177230_c().func_176200_f(world, pos)) pos = pos.func_177972_a(facing);
        var stack = player.func_184586_b(hand);
        if (stack.func_190926_b() || !player.func_175151_a(pos, facing, stack) || !world.func_190527_a(field_150939_a, pos, false, facing, null))
            return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL;
        var state = field_150939_a.getStateForPlacement(world, pos, facing, hitX, hitY, hitZ, func_77647_b(stack.func_77960_j()), player, hand);
        if (placeBlockAt(stack, player, world, pos, facing, hitX, hitY, hitZ, state)) stack.func_190918_g(1);
        return legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS;
    }
    /** getUnlocalizedName(stack): the block's, as 1.12.2 */
    public java.lang.String func_77667_c(legacybridge.v1122.net.minecraft.item.ItemStack p0) { return field_150939_a.func_149739_a(); }
    /** getUnlocalizedName(): the block's, as 1.12.2 */
    public java.lang.String func_77658_a() { return field_150939_a.func_149739_a(); }
    /** getSubItems: the block's own list, for its tab */
    /** getCreativeTab: the block's (1.12.2) */
    @Override public legacybridge.v1122.net.minecraft.creativetab.CreativeTabs func_77640_w() { return field_150939_a.func_149708_J(); }
    public void func_150895_a(legacybridge.v1122.net.minecraft.creativetab.CreativeTabs tab, legacybridge.v1122.net.minecraft.util.NonNullList items) { if (func_194125_a(tab)) field_150939_a.func_149666_a(tab, items); }
    public void func_77624_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, legacybridge.v1122.net.minecraft.world.World p1, java.util.List p2, legacybridge.v1122.net.minecraft.client.util.ITooltipFlag p3) {
        if (field_150939_a != null) field_150939_a.func_190948_a(p0, p1, p2, p3);
    }
    /** getBlock */
    public legacybridge.v1122.net.minecraft.block.Block func_179223_d() { return field_150939_a; }
    /** placeBlockAt, as Forge 1.12.2. shortcut: the stack's BlockEntityTag isn't applied; add when a mod's item carries tile entity data. */
    public boolean placeBlockAt(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumFacing side, float hx, float hy, float hz, legacybridge.v1122.net.minecraft.block.state.IBlockState newState) {
        if (!world.func_180501_a(pos, newState, 11)) return false;
        legacybridge.v1122.net.minecraft.block.state.IBlockState state = world.func_180495_p(pos);
        if (state.func_177230_c() == field_150939_a) field_150939_a.func_180633_a(world, pos, state, player, stack);
        return true;
    }
    protected ItemBlock() {}
    // ---- added by tools/stubgen --merge
    public boolean func_179222_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.util.EnumFacing p2, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p3, legacybridge.v1122.net.minecraft.item.ItemStack p4) {
        legacybridge.facade.Stub.hit("ItemBlock.func_179222_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/item/ItemStack;)Z");
        return false;
    }
    // ---- added by tools/stubgen --merge
    public static boolean func_179224_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p1, legacybridge.v1122.net.minecraft.util.math.BlockPos p2, legacybridge.v1122.net.minecraft.item.ItemStack p3) {
        legacybridge.facade.Stub.hit("ItemBlock.func_179224_a(Lnet/minecraft/world/World;Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/item/ItemStack;)Z");
        return false;
    }
}
