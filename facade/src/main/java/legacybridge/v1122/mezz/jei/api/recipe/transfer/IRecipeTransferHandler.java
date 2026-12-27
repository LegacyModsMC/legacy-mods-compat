package legacybridge.v1122.mezz.jei.api.recipe.transfer;

public interface IRecipeTransferHandler<C extends legacybridge.v1122.net.minecraft.inventory.Container> {
    Class<C> getContainerClass();
    IRecipeTransferError transferRecipe(C container, legacybridge.v1122.mezz.jei.api.gui.IRecipeLayout recipeLayout, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, boolean maxTransfer, boolean doTransfer);
}
