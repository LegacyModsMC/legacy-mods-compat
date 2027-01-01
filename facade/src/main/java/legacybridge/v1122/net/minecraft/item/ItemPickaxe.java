package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.block.material.Material;

public class ItemPickaxe extends ItemTool {
    protected ItemPickaxe(Item.ToolMaterial material) { super(1.0F, -2.8F, material, java.util.Set.of()); }
    protected ItemPickaxe() { this(Item.ToolMaterial.WOOD); }
    /** canHarvestBlock: rock and metal need a pickaxe of the block's level */
    public boolean func_150897_b(legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var m = state.func_185904_a();
        int need = state.func_177230_c().getHarvestLevel(state);
        if (m == Material.field_151576_e || m == Material.field_151573_f || m == Material.field_151574_g) return field_77862_b.func_77996_d() >= Math.max(0, need);
        return need >= 0 && "pickaxe".equals(state.func_177230_c().getHarvestTool(state)) && field_77862_b.func_77996_d() >= need;
    }
    public float func_150893_a(ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var m = state.func_185904_a();
        return m == Material.field_151573_f || m == Material.field_151574_g || m == Material.field_151576_e ? field_77864_a : super.func_150893_a(stack, state);
    }
    // EFFECTIVE_ON, as 1.12.2 (list extracted from the client jar)
    public static java.util.Set field_150915_c = ItemTool.legacyBridgeBlocks("activator_rail", "coal_ore", "cobblestone", "detector_rail", "diamond_block", "diamond_ore", "double_stone_slab", "golden_rail", "gold_block", "gold_ore", "ice", "iron_block", "iron_ore", "lapis_block", "lapis_ore", "lit_redstone_ore", "mossy_cobblestone", "netherrack", "packed_ice", "rail", "redstone_ore", "sandstone", "red_sandstone", "stone", "stone_slab", "stone_button", "stone_pressure_plate");
}
