package legacybridge.v1122.mezz.jei.api.recipe.transfer;

public interface IRecipeTransferError {
    enum Type { INTERNAL, USER, COSMETIC }
    Type getType();
}
