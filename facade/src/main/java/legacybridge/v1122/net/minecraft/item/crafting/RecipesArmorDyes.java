package legacybridge.v1122.net.minecraft.item.crafting;

/**
 * 1.12.2's armour dyeing recipe, as a base for mods' own (IC2's ArmorDyeingRecipe overrides matching and the result).
 * shortcut: the vanilla leather-armour matching itself isn't here (today's game dyes leather armour); port it if a mod uses this class unchanged.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RecipesArmorDyes extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl implements legacybridge.v1122.net.minecraft.item.crafting.IRecipe {
    public RecipesArmorDyes() {}
    public boolean func_77569_a(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) { return false; }
    public legacybridge.v1122.net.minecraft.item.ItemStack func_77572_b(legacybridge.v1122.net.minecraft.inventory.InventoryCrafting inv) { return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a; }
    /** canFit: armour and a dye */
    public boolean func_194133_a(int width, int height) { return width * height >= 2; }
    /** isDynamic: not shown in the recipe book */
    public boolean func_192399_d() { return true; }
}
