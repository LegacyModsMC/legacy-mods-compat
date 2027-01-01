package legacybridge.v1122.net.minecraft.item;

import java.util.Set;
import legacybridge.v1122.net.minecraft.entity.EntityLivingBase;

public class ItemTool extends Item {
    // 1.12.2's ItemTool (and Forge's tool classes): digging speed on its blocks, wear, harvest level per tool class
    private Set field_150914_c;        // effectiveBlocks
    public float field_77864_a = 4.0F;          // efficiency
    protected float field_77865_bY;             // attackDamage
    public float field_185065_c;                // attackSpeed
    protected Item.ToolMaterial field_77862_b; // toolMaterial
    private String legacyBridgeToolClass;
    protected ItemTool(float attackDamage, float attackSpeed, Item.ToolMaterial material, Set effectiveBlocks) {
        field_77862_b = material;
        field_150914_c = effectiveBlocks == null ? Set.of() : effectiveBlocks;
        field_77777_bU = 1;
        func_77656_e(material.func_77997_a());
        field_77864_a = material.func_77998_b();
        field_77865_bY = attackDamage + material.func_78000_c();
        field_185065_c = attackSpeed;
        // Forge: pickaxe/axe/shovel get their tool class at the material's level
        legacyBridgeToolClass = this instanceof ItemPickaxe ? "pickaxe" : this instanceof ItemAxe ? "axe" : this instanceof ItemSpade ? "shovel" : null;
        if (legacyBridgeToolClass != null) setHarvestLevel(legacyBridgeToolClass, material.func_77996_d());
    }
    protected ItemTool(Item.ToolMaterial material, Set effectiveBlocks) { this(0.0F, 0.0F, material, effectiveBlocks); }
    protected ItemTool() { this(Item.ToolMaterial.WOOD, null); }

    /** getDestroySpeed: fast on blocks this tool class is for (or listed), else normal */
    public float func_150893_a(ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        for (Object c : getToolClasses(stack)) if (c.equals(state.func_177230_c().getHarvestTool(state))) return field_77864_a;
        return field_150914_c.contains(state.func_177230_c()) ? field_77864_a : 1.0F;
    }
    /** hitEntity: wears by 2 */
    public boolean func_77644_a(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) { stack.func_77972_a(2, attacker); return true; }
    /** onBlockDestroyed: wears by 1 on blocks that aren't instant */
    public boolean func_179218_a(ItemStack stack, legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, EntityLivingBase digger) {
        if (!world.field_72995_K && state.func_185887_b(world, pos) != 0.0F) stack.func_77972_a(1, digger);
        return true;
    }
    /** isFull3D */
    public boolean func_77662_d() { return true; }
    /** getItemEnchantability */
    public int func_77619_b() { return field_77862_b.func_77995_e(); }
    /** getIsRepairable. by its material */
    public boolean func_82789_a(ItemStack toRepair, ItemStack repair) {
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
    public static Set legacyBridgeBlocks(String... names) {
        legacybridge.facade.vanilla.VanillaContent.bootstrap();
        Set set = new java.util.HashSet();
        for (String n : names) {
            Object b = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BLOCKS.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation("minecraft", n));
            if (b != null) set.add(b);
        }
        return set;
    }
}
