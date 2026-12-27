// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemSword extends legacybridge.v1122.net.minecraft.item.Item {
    private final float field_150934_a;            // attackDamage
    private final legacybridge.v1122.net.minecraft.item.Item.ToolMaterial field_150933_b; // material
    public ItemSword(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material) {
        field_150933_b = material; field_77777_bU = 1; func_77656_e(material.func_77997_a()); field_150934_a = 3.0F + material.func_78000_c();
    }
    protected ItemSword() { this(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial.WOOD); }
    /** getItemAttributeModifiers, as 1.12.2: its damage and speed in the main hand */
    public com.google.common.collect.Multimap func_111205_h(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        com.google.common.collect.Multimap m = super.func_111205_h(slot);
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND) {
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111264_e.func_111108_a(), new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_111210_e, "Weapon modifier", field_150934_a, 0));
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_188790_f.func_111108_a(), new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_185050_h, "Weapon modifier", -2.4000000953674316D, 0));
        }
        return m;
    }
    @Override public int func_77619_b() { return field_150933_b.func_77995_e(); }
    /** getAttackDamage */
    public float func_150931_i() { return field_150933_b.func_78000_c(); }
    /** getDestroySpeed: cobweb fast, plants a little */
    public float func_150893_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        if (state.func_185904_a() == legacybridge.v1122.net.minecraft.block.material.Material.field_151569_G) return 15.0F;
        var m = state.func_185904_a();
        return m == legacybridge.v1122.net.minecraft.block.material.Material.field_151585_k || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151582_l || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151584_j ? 1.5F : 1.0F;
    }
    /** canHarvestBlock: cobweb */
    public boolean func_150897_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) { return state.func_185904_a() == legacybridge.v1122.net.minecraft.block.material.Material.field_151569_G; }
    /** hitEntity: wears by 1 */
    public boolean func_77644_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, legacybridge.v1122.net.minecraft.entity.EntityLivingBase attacker) { stack.func_77972_a(1, attacker); return true; }
    /** onBlockDestroyed: wears by 2 */
    public boolean func_179218_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.entity.EntityLivingBase digger) {
        if (state.func_185887_b(world, pos) != 0.0F) stack.func_77972_a(2, digger);
        return true;
    }
    public boolean func_82789_a(legacybridge.v1122.net.minecraft.item.ItemStack toRepair, legacybridge.v1122.net.minecraft.item.ItemStack repair) {
        var mat = field_150933_b.getRepairItemStack();
        return !mat.func_190926_b() && legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.itemMatches(mat, repair, false);
    }
    // ---- added by tools/stubgen --merge
    public java.lang.String func_150932_j() {
        return field_150933_b.toString(); // getToolMaterialName
    }
}
