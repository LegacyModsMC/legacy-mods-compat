// Started as a GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
package legacybridge.v1122.net.minecraft.item.crafting;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries;

public class CraftingManager {
    /**
     * REGISTRY: a view of ForgeRegistries.RECIPES (as 1.12.2 Forge); iterating it also yields vanilla's recipes, as 1.12.2's did
     * (ProjectE's EMC mapper walks it). shortcut: only iteration includes them, not lookups by name; all of them become ShapelessRecipes
     * (the mapper only needs the ingredient list); upgrade when a mod looks a vanilla recipe up by key or needs the shape.
     */
    public static final legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_193380_a =
            new legacybridge.facade.registry.NamespacedView(ForgeRegistries.RECIPES, null) {
                @Override public java.util.Iterator iterator() {
                    var all = new java.util.ArrayList<Object>();
                    super.iterator().forEachRemaining(all::add);
                    try { all.addAll(legacybridge.facade.backend.Backend.Holder.get().vanillaRecipes()); } catch (IllegalStateException noBackend) {}
                    return all.iterator();
                }
            };
    public CraftingManager() {}
    /** findMatchingRecipe: the first legacy recipe the grid matches. shortcut: legacy recipes only (vanilla's own are modern, outside this registry) */
    public static IRecipe func_192413_b(InventoryCrafting grid, World world) {
        for (Object o : ForgeRegistries.RECIPES.getValuesCollection()) {
            var r = (IRecipe) o;
            try { if (r.func_77569_a(grid, world)) return r; } catch (RuntimeException e) {}
        }
        // 1.12.2's registry also held vanilla's recipes: today's game has them (server side)
        return legacybridge.facade.LegacyVanillaRecipe.INSTANCE.func_77569_a(grid, world) ? legacybridge.facade.LegacyVanillaRecipe.INSTANCE : null;
    }
    /** findMatchingResult */
    public static ItemStack func_82787_a(InventoryCrafting grid, World world) {
        var r = func_192413_b(grid, world);
        return r == null ? ItemStack.field_190927_a : r.func_77572_b(grid);
    }
    /** getRemainingItems: the recipe's, or each slot's container item */
    public static legacybridge.v1122.net.minecraft.util.NonNullList func_180303_b(InventoryCrafting grid, World world) {
        var r = func_192413_b(grid, world);
        if (r != null) return r.func_179532_b(grid);
        var out = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(grid.func_70302_i_(), ItemStack.field_190927_a);
        for (int i = 0; i < out.size(); i++) out.set(i, legacybridge.v1122.net.minecraftforge.common.ForgeHooks.getContainerItem(grid.func_70301_a(i)));
        return out;
    }
    /** getRecipe(name) */
    public static IRecipe func_193373_a(legacybridge.v1122.net.minecraft.util.ResourceLocation name) {
        return (IRecipe) ForgeRegistries.RECIPES.getValue(name);
    }
}
