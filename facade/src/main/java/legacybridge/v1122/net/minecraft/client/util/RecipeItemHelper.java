// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RecipeItemHelper {
    /** pack: item id in the high 16 bits, metadata (only for items with subtypes) in the low 16 */
    public static int func_194113_b(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        var item = stack.func_77973_b();
        int meta = item.func_77614_k() ? stack.func_77960_j() : 0;
        return legacybridge.v1122.net.minecraft.item.Item.func_150891_b(item) << 16 | meta & 65535;
    }
    protected RecipeItemHelper() {}
    // ---- added by tools/stubgen --merge
    public void func_194112_a(legacybridge.v1122.net.minecraft.item.ItemStack p0) {
        legacybridge.facade.Stub.hit("RecipeItemHelper.func_194112_a(Lnet/minecraft/item/ItemStack;)V");
    }
}
