// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemHoe extends legacybridge.v1122.net.minecraft.item.Item {
    protected legacybridge.v1122.net.minecraft.item.Item.ToolMaterial field_77843_a; // toolMaterial
    public ItemHoe(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material) { field_77843_a = material; field_77777_bU = 1; func_77656_e(material.func_77997_a()); }
    /** getItemAttributeModifiers, as 1.12.2: its damage and speed in the main hand */
    public com.google.common.collect.Multimap func_111205_h(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        com.google.common.collect.Multimap m = super.func_111205_h(slot);
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND) {
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111264_e.func_111108_a(), new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_111210_e, "Weapon modifier", 0.0D, 0));
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_188790_f.func_111108_a(), new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_185050_h, "Weapon modifier", (double) (field_77843_a.func_78000_c() + 1.0F - 4.0F), 0));
        }
        return m;
    }
    /** onItemUse, as 1.12.2: grass, path and dirt become farmland, coarse dirt becomes dirt. */
    @Override public legacybridge.v1122.net.minecraft.util.EnumActionResult func_180614_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.util.EnumHand hand, legacybridge.v1122.net.minecraft.util.EnumFacing face, float x, float y, float z) {
        var stack = player.func_184586_b(hand);
        if (!player.func_175151_a(pos.func_177972_a(face), face, stack)) return legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL;
        int hook = legacybridge.v1122.net.minecraftforge.event.ForgeEventFactory.onHoeUse(stack, player, world, pos);
        if (hook != 0) return hook > 0 ? legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS : legacybridge.v1122.net.minecraft.util.EnumActionResult.FAIL;
        if (face == legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN || !world.func_175623_d(pos.func_177984_a())) return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS;
        var state = world.func_180495_p(pos);
        var block = state.func_177230_c();
        legacybridge.v1122.net.minecraft.block.state.IBlockState to = null;
        if (block == legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c || block == legacybridge.v1122.net.minecraft.init.Blocks.field_185774_da) to = legacybridge.v1122.net.minecraft.init.Blocks.field_150458_ak.func_176223_P();
        else if (block == legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d) {
            var kind = state.func_177229_b(legacybridge.v1122.net.minecraft.block.BlockDirt.field_176386_a);
            if (kind == legacybridge.v1122.net.minecraft.block.BlockDirt.DirtType.DIRT) to = legacybridge.v1122.net.minecraft.init.Blocks.field_150458_ak.func_176223_P();
            else if (kind == legacybridge.v1122.net.minecraft.block.BlockDirt.DirtType.COARSE_DIRT) to = legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d.func_176223_P();
        }
        if (to == null) return legacybridge.v1122.net.minecraft.util.EnumActionResult.PASS;
        world.func_184133_a(player, pos, legacybridge.v1122.net.minecraft.init.SoundEvents.field_187693_cj, legacybridge.v1122.net.minecraft.util.SoundCategory.BLOCKS, 1F, 1F);
        if (!world.field_72995_K) {
            world.func_180501_a(pos, to, 11);
            stack.func_77972_a(1, player);
        }
        return legacybridge.v1122.net.minecraft.util.EnumActionResult.SUCCESS;
    }
    protected ItemHoe() { this(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial.WOOD); }
}
