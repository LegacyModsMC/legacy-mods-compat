package legacybridge.v1122.mezz.jei.api.ingredients;

import legacybridge.v1122.mezz.jei.api.recipe.IIngredientType;

public final class VanillaTypes {
    private VanillaTypes() {}
    public static final IIngredientType<legacybridge.v1122.net.minecraft.item.ItemStack> ITEM = () -> legacybridge.v1122.net.minecraft.item.ItemStack.class;
    public static final IIngredientType<legacybridge.v1122.net.minecraftforge.fluids.FluidStack> FLUID = () -> legacybridge.v1122.net.minecraftforge.fluids.FluidStack.class;
}
