package legacybridge.v1122.net.minecraftforge.oredict;

import legacybridge.v1122.net.minecraft.item.crafting.IRecipe;

public class RecipeSorter implements java.util.Comparator<IRecipe> {
    public int compare(IRecipe p0, IRecipe p1) {
        legacybridge.facade.Stub.hit("RecipeSorter.compare(Lnet/minecraft/item/crafting/IRecipe;Lnet/minecraft/item/crafting/IRecipe;)I");
        return 0;
    }
    /** register: recipe ordering for the 1.12.2 crafting list; the modern recipe book orders itself */
    public static void register(String p0, Class p1, RecipeSorter.Category p2, String p3) {}
    protected RecipeSorter() {}

    public enum Category {
        UNKNOWN, SHAPELESS, SHAPED;
    }
}
