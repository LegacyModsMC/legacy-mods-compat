package legacybridge.v1122.net.minecraft.item;

import legacybridge.v1122.net.minecraft.block.material.Material;

public class ItemAxe extends ItemTool {
    protected ItemAxe(Item.ToolMaterial material, float damage, float speed) { super(damage, speed, material, java.util.Set.of()); }
    protected ItemAxe(Item.ToolMaterial material) { this(material, 7.0F, -3.0F); }
    protected ItemAxe() { this(Item.ToolMaterial.WOOD); }
    public float func_150893_a(ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var m = state.func_185904_a();
        return m == Material.field_151575_d || m == Material.field_151585_k || m == Material.field_151582_l ? field_77864_a : super.func_150893_a(stack, state);
    }
    // EFFECTIVE_ON, as 1.12.2 (list extracted from the client jar)
    public static java.util.Set field_150917_c = ItemTool.legacyBridgeBlocks("planks", "bookshelf", "log", "log2", "chest", "pumpkin", "lit_pumpkin", "melon_block", "ladder", "wooden_button", "wooden_pressure_plate");
}
