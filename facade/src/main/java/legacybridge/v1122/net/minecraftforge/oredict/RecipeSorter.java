// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.oredict;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class RecipeSorter implements java.util.Comparator<legacybridge.v1122.net.minecraft.item.crafting.IRecipe> {
    public int compare(legacybridge.v1122.net.minecraft.item.crafting.IRecipe p0, legacybridge.v1122.net.minecraft.item.crafting.IRecipe p1) {
        legacybridge.facade.Stub.hit("RecipeSorter.compare(Lnet/minecraft/item/crafting/IRecipe;Lnet/minecraft/item/crafting/IRecipe;)I");
        return 0;
    }
    /** register: recipe ordering for the 1.12.2 crafting list; the modern recipe book orders itself */
    public static void register(java.lang.String p0, java.lang.Class p1, legacybridge.v1122.net.minecraftforge.oredict.RecipeSorter.Category p2, java.lang.String p3) {}
    protected RecipeSorter() {}

    public enum Category {
        UNKNOWN, SHAPELESS, SHAPED;
    }
}
