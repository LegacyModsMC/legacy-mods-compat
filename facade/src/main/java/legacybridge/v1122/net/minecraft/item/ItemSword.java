package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public class ItemSword extends Item {
    private final float field_150934_a;            // attackDamage
    private final Item.ToolMaterial field_150933_b; // material
    public ItemSword(Item.ToolMaterial material) {
        field_150933_b = material; field_77777_bU = 1; func_77656_e(material.func_77997_a()); field_150934_a = 3.0F + material.func_78000_c();
    }
    protected ItemSword() { this(Item.ToolMaterial.WOOD); }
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
    public float func_150893_a(ItemStack stack, IBlockState state) {
        if (state.func_185904_a() == Material.field_151569_G) return 15.0F;
        var m = state.func_185904_a();
        return m == Material.field_151585_k || m == Material.field_151582_l || m == Material.field_151584_j ? 1.5F : 1.0F;
    }
    /** canHarvestBlock: cobweb */
    public boolean func_150897_b(IBlockState state) { return state.func_185904_a() == Material.field_151569_G; }
    /** hitEntity: wears by 1 */
    public boolean func_77644_a(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) { stack.func_77972_a(1, attacker); return true; }
    /** onBlockDestroyed: wears by 2 */
    public boolean func_179218_a(ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, EntityLivingBase digger) {
        if (state.func_185887_b(world, pos) != 0.0F) stack.func_77972_a(2, digger);
        return true;
    }
    public boolean func_82789_a(ItemStack toRepair, ItemStack repair) {
        var mat = field_150933_b.getRepairItemStack();
        return !mat.func_190926_b() && legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.itemMatches(mat, repair, false);
    }
    public String func_150932_j() {
        return field_150933_b.toString(); // getToolMaterialName
    }
}
