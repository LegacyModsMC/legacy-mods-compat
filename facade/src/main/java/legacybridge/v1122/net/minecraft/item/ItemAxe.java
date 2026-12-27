// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemAxe extends legacybridge.v1122.net.minecraft.item.ItemTool {
    protected ItemAxe(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material, float damage, float speed) { super(damage, speed, material, java.util.Set.of()); }
    protected ItemAxe(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial material) { this(material, 7.0F, -3.0F); }
    protected ItemAxe() { this(legacybridge.v1122.net.minecraft.item.Item.ToolMaterial.WOOD); }
    public float func_150893_a(legacybridge.v1122.net.minecraft.item.ItemStack stack, legacybridge.v1122.net.minecraft.block.state.IBlockState state) {
        var m = state.func_185904_a();
        return m == legacybridge.v1122.net.minecraft.block.material.Material.field_151575_d || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151585_k || m == legacybridge.v1122.net.minecraft.block.material.Material.field_151582_l ? field_77864_a : super.func_150893_a(stack, state);
    }
    // ---- added by tools/stubgen --merge
    // EFFECTIVE_ON, as 1.12.2 (list extracted from the client jar)
    public static java.util.Set field_150917_c = legacybridge.v1122.net.minecraft.item.ItemTool.legacyBridgeBlocks("planks", "bookshelf", "log", "log2", "chest", "pumpkin", "lit_pumpkin", "melon_block", "ladder", "wooden_button", "wooden_pressure_plate");
}
