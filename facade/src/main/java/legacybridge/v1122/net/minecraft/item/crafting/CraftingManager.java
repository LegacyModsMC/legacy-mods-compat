// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.item.crafting;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CraftingManager {
    /**
     * REGISTRY: a view of ForgeRegistries.RECIPES (as 1.12.2 Forge); iterating it also yields vanilla's recipes, as 1.12.2's did
     * (ProjectE's EMC mapper walks it). shortcut: only iteration includes them, not lookups by name; all of them become ShapelessRecipes
     * (the mapper only needs the ingredient list); upgrade when a mod looks a vanilla recipe up by key or needs the shape.
     */
    public static final legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_193380_a =
            new legacybridge.facade.registry.NamespacedView(legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES, null) {
                @Override public java.util.Iterator iterator() {
                    var all = new java.util.ArrayList<Object>();
                    super.iterator().forEachRemaining(all::add);
                    try { all.addAll(legacybridge.facade.backend.Backend.Holder.get().vanillaRecipes()); } catch (IllegalStateException noBackend) {}
                    return all.iterator();
                }
            };
    protected CraftingManager() {}
    /** findMatchingRecipe: the first legacy recipe the grid matches. shortcut: legacy recipes only (vanilla's own are modern, outside this registry) */
    public static legacybridge.v1122.net.minecraft.item.crafting.IRecipe func_192413_b(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting grid, legacybridge.v1122.net.minecraft.world.World world) {
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValuesCollection()) {
            var r = (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) o;
            try { if (r.func_77569_a(grid, world)) return r; } catch (RuntimeException e) {}
        }
        // 1.12.2's registry also held vanilla's recipes: today's game has them (server side)
        return legacybridge.facade.LegacyVanillaRecipe.INSTANCE.func_77569_a(grid, world) ? legacybridge.facade.LegacyVanillaRecipe.INSTANCE : null;
    }
    /** findMatchingResult */
    public static legacybridge.v1122.net.minecraft.item.ItemStack func_82787_a(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting grid, legacybridge.v1122.net.minecraft.world.World world) {
        var r = func_192413_b(grid, world);
        return r == null ? legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a : r.func_77572_b(grid);
    }
    /** getRemainingItems: the recipe's, or each slot's container item */
    public static legacybridge.v1122.net.minecraft.util.NonNullList func_180303_b(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting grid, legacybridge.v1122.net.minecraft.world.World world) {
        var r = func_192413_b(grid, world);
        if (r != null) return r.func_179532_b(grid);
        var out = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(grid.func_70302_i_(), legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a);
        for (int i = 0; i < out.size(); i++) out.set(i, legacybridge.v1122.net.minecraftforge.common.ForgeHooks.getContainerItem(grid.func_70301_a(i)));
        return out;
    }
    // ---- added by tools/stubgen --merge
    /** getRecipe(name) */
    public static legacybridge.v1122.net.minecraft.item.crafting.IRecipe func_193373_a(legacybridge.v1122.net.minecraft.util.ResourceLocation name) {
        return (legacybridge.v1122.net.minecraft.item.crafting.IRecipe) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.RECIPES.getValue(name);
    }
}
