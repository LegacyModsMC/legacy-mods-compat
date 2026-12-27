// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemTool extends legacybridge.v1122.net.minecraft.item.Item {
    // 1.12.2's ItemTool (and Forge's tool classes): digging speed on its blocks, wear, harvest level per tool class
    private java.util.Set field_150914_c;        // effectiveBlocks
    public float field_77864_a = 4.0F;          // efficiency
    protected float field_77865_bY;             // attackDamage
    public float field_185065_c;                // attackSpeed
    protected legacybridge.v1122.net.minecraft.item.Item.ToolMaterial field_77862_b; // toolMaterial
    private String legacyBridgeToolClass;
    protected ItemTool(float attackDamage, float attackSpeed, legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material, java.util.Set effectiveBlocks) {
        field_77862_b = material;
        field_150914_c = effectiveBlocks == null ? java.util.Set.of() : effectiveBlocks;
        field_77777_bU = 1;
        func_77656_e(material.func_77997_a());
        field_77864_a = material.func_77998_b();
        field_77865_bY = attackDamage + material.func_78000_c();
        field_185065_c = attackSpeed;
        // Forge: pickaxe/axe/shovel get their tool class at the material's level
        legacyBridgeToolClass = this instanceof legacybridge.v1122.net.minecraft.item.ItemPickaxe ? "pickaxe" : this instanceof legacybridge.v1122.net.minecraft.item.ItemAxe ? "axe" : this instanceof legacybridge.v1122.net.minecraft.item.ItemSpade ? "shovel" : null;
        if (legacyBridgeToolClass != null) setHarvestLevel(legacyBridgeToolClass, material.func_77996_d());
    }
    protected ItemTool(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material, java.util.Set effectiveBlocks) { this(0.0F, 0.0F, material, effectiveBlocks); }
    protected ItemTool() { this(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial.WOOD, null); }

    /** getDestroySpeed: fast on blocks this tool class is for (or listed), else normal */
    public float func_150893_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        for (Object c : getToolClasses(stack)) if (c.equals(state.func_177230_c().getHarvestTool(state))) return field_77864_a;
        return field_150914_c.contains(state.func_177230_c()) ? field_77864_a : 1.0F;
    }
    /** hitEntity: wears by 2 */
    public boolean func_77644_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.entity.EntityLivingBase target, legacybridge.v1122.net.minecraft.entity.EntityLivingBase attacker) { stack.func_77972_a(2, attacker); return true; }
    /** onBlockDestroyed: wears by 1 on blocks that aren't instant */
    public boolean func_179218_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.entity.EntityLivingBase digger) {
        if (!world.field_72995_K && state.func_185887_b(world, pos) != 0.0F) stack.func_77972_a(1, digger);
        return true;
    }
    /** isFull3D */
    public boolean func_77662_d() { return true; }
    /** getItemEnchantability */
    public int func_77619_b() { return field_77862_b.func_77995_e(); }
    /** getIsRepairable. by its material */
    public boolean func_82789_a(legacybridge.v1122.net.minecraft.item.ItemStack toRepair, legacybridge.v1122.net.minecraft.item.ItemStack repair) {
        var mat = field_77862_b.getRepairItemStack();
        return !mat.func_190926_b() && legacybridge.v1122.net.minecraftforge.oredict.OreDictionary.itemMatches(mat, repair, false);
    }
    /** getToolMaterialName */
    public String func_77861_e() { return field_77862_b.toString(); }
    /** getItemAttributeModifiers. shortcut: none; give attack damage/speed as modern attributes when tools are used as weapons */
    /** getItemAttributeModifiers, as 1.12.2: the tool's damage and speed in the main hand */
    public com.google.common.collect.Multimap func_111205_h(legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot slot) {
        com.google.common.collect.Multimap m = super.func_111205_h(slot);
        if (slot == legacybridge.v1122.net.minecraft.inventory.EntityEquipmentSlot.MAINHAND) {
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_111264_e.func_111108_a(),
                    new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_111210_e, "Tool modifier", field_77865_bY, 0));
            m.put(legacybridge.v1122.net.minecraft.entity.SharedMonsterAttributes.field_188790_f.func_111108_a(),
                    new legacybridge.v1122.net.minecraft.entity.ai.attributes.AttributeModifier(field_185050_h, "Tool modifier", field_185065_c, 0));
        }
        return m;
    }
    /** Legacy Mods Compat internal: vanilla blocks by registry name, for the tools' EFFECTIVE_ON sets (built after the vanilla bootstrap). */
    public static java.util.Set legacyBridgeBlocks(String... names) {
        legacybridge.facade.vanilla.VanillaContent.bootstrap();
        java.util.Set set = new java.util.HashSet();
        for (String n : names) {
            Object b = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", n));
            if (b != null) set.add(b);
        }
        return set;
    }
}
