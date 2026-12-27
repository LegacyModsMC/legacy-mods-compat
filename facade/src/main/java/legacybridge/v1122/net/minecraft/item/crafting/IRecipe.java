// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item.crafting;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface IRecipe extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry {
    default boolean func_77569_a(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting p0, legacybridge.v1122.net.minecraft.world.World p1) {
        legacybridge.facade.Stub.hit("IRecipe.func_77569_a(Lnet/minecraft/inventory/InventoryCrafting;Lnet/minecraft/world/World;)Z");
        return false;
    }
    default legacybridge.v1122.net.minecraft.item.ItemStack func_77572_b(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting p0) {
        legacybridge.facade.Stub.hit("IRecipe.func_77572_b(Lnet/minecraft/inventory/InventoryCrafting;)Lnet/minecraft/item/ItemStack;");
        return null;
    }
    default boolean func_194133_a(int p0, int p1) {
        legacybridge.facade.Stub.hit("IRecipe.func_194133_a(II)Z");
        return false;
    }
    /** getRecipeOutput: none by default (1.12.2's special recipes, like armour dyeing, answered empty) */
    default legacybridge.v1122.net.minecraft.item.ItemStack func_77571_b() { return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    /** getRemainingItems: Forge's default */
    default legacybridge.v1122.net.minecraft.util.NonNullList func_179532_b(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting inv) { return legacybridge.v1122.net.minecraftforge.common.ForgeHooks.defaultRecipeGetRemainingItems(inv); }
    /** getIngredients: empty unless the recipe says otherwise, as 1.12.2 */
    default legacybridge.v1122.net.minecraft.util.NonNullList func_192400_c() { return legacybridge.v1122.net.minecraft.util.NonNullList.func_191196_a(); }
    /** getGroup: none by default, as 1.12.2 */
    default String func_193358_e() { return ""; }
    /** isDynamic */
    default boolean func_192399_d() { return false; }
}
