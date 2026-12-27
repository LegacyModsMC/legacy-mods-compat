package legacybridge.v1122.mezz.jei.transfer;

import legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError;
import legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferInfo;
import legacybridge.v1122.mezz.jei.startup.StackHelper;
import legacybridge.v1122.net.minecraft.inventory.Container;
import legacybridge.v1122.net.minecraft.inventory.Slot;
import legacybridge.v1122.net.minecraft.item.ItemStack;

import java.util.*;

/** JEI 4.x's generic transfer handler, driven by a mod's IRecipeTransferInfo (its crafting and inventory slots). */
public class BasicRecipeTransferHandler<C extends Container> implements legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler<C> {
    protected final StackHelper stackHelper;
    protected final IRecipeTransferHandlerHelper handlerHelper;
    protected final IRecipeTransferInfo<C> transferHelper;

    public BasicRecipeTransferHandler(StackHelper stackHelper, IRecipeTransferHandlerHelper handlerHelper, IRecipeTransferInfo<C> transferHelper) {
        this.stackHelper = stackHelper;
        this.handlerHelper = handlerHelper;
        this.transferHelper = transferHelper;
    }

    @Override public Class<C> getContainerClass() { return transferHelper.getContainerClass(); }

    @Override
    public IRecipeTransferError transferRecipe(C container, legacybridge.v1122.mezz.jei.api.gui.IRecipeLayout recipeLayout, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, boolean maxTransfer, boolean doTransfer) {
        if (!transferHelper.canHandle(container)) return handlerHelper.createInternalError();
        Map<Integer, Slot> inventorySlots = new LinkedHashMap<>(), craftingSlots = new LinkedHashMap<>();
        for (Slot s : transferHelper.getInventorySlots(container)) inventorySlots.put(s.field_75222_d, s);
        for (Slot s : transferHelper.getRecipeSlots(container)) craftingSlots.put(s.field_75222_d, s);
        var ingredients = recipeLayout.getItemStacks().getGuiIngredients();
        int inputCount = 0;
        for (var g : ingredients.values()) if (g.isInput() && !g.getAllIngredients().isEmpty()) inputCount++;
        if (inputCount > craftingSlots.size()) return handlerHelper.createInternalError();
        Map<Integer, ItemStack> available = new LinkedHashMap<>();
        int filledCraftSlots = 0, emptySlots = 0;
        for (Slot s : craftingSlots.values()) if (!s.func_75211_c().func_190926_b()) { filledCraftSlots++; available.put(s.field_75222_d, s.func_75211_c().func_77946_l()); }
        for (Slot s : inventorySlots.values()) { if (s.func_75211_c().func_190926_b()) emptySlots++; else available.put(s.field_75222_d, s.func_75211_c().func_77946_l()); }
        if (filledCraftSlots - inputCount > emptySlots) return handlerHelper.createUserErrorWithTooltip("jei.tooltip.error.recipe.transfer.inventory.full");
        var matching = stackHelper.getMatchingItems(available, ingredients);
        if (!matching.missingItems.isEmpty()) return handlerHelper.createUserErrorForSlots("jei.tooltip.error.recipe.transfer.missing", matching.missingItems);
        List<Integer> craftingSlotIndexes = new ArrayList<>(craftingSlots.keySet()), inventorySlotIndexes = new ArrayList<>(inventorySlots.keySet());
        Collections.sort(craftingSlotIndexes);
        Collections.sort(inventorySlotIndexes);
        for (var e : matching.matchingItems.entrySet()) if (e.getKey() >= craftingSlotIndexes.size()) return handlerHelper.createInternalError();
        if (doTransfer) legacybridge.v1122.mezz.jei.JustEnoughItems.getProxy().sendPacketToServer(
                new legacybridge.v1122.mezz.jei.network.packets.PacketRecipeTransfer(matching.matchingItems, craftingSlotIndexes, inventorySlotIndexes, maxTransfer, transferHelper.requireCompleteSets()));
        return null;
    }
}
