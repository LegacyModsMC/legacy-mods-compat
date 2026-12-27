package legacybridge.v1122.mezz.jei.api.recipe.transfer;

public interface IRecipeTransferHandlerHelper {
    IRecipeTransferError createInternalError();
    IRecipeTransferError createUserErrorWithTooltip(String tooltipMessage);
    IRecipeTransferError createUserErrorForSlots(String tooltipMessage, java.util.Collection<Integer> missingItemSlots);
}
