package legacybridge.backend;

import legacybridge.facade.jei.LegacyJei;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandlerHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;

/**
 * A 1.12.2 JEI plugin's recipe transfer handlers (the "+" button) for a bridged window: the open legacy window's container
 * picks the handler (by its container class, as JEI 4 did); the recipe becomes a JEI 4 layout (a legacy category's own, or the
 * crafting grid: output 0, inputs 1-9); the handler's transfer goes to the server as JEI 4's packet. Only JEI loads this class.
 */
final class LegacyJeiTransfer<R> implements mezz.jei.api.recipe.transfer.IRecipeTransferHandler<LegacyMenu, R> {
    private final IRecipeType<R> type;
    private final List<legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler<?>> handlers;
    private final IRecipeTransferHandlerHelper helper;

    LegacyJeiTransfer(IRecipeType<R> type, List<legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler<?>> handlers, IRecipeTransferHandlerHelper helper) {
        this.type = type; this.handlers = handlers; this.helper = helper;
    }

    @Override public Class<? extends LegacyMenu> getContainerClass() { return LegacyMenu.class; }
    @Override public Optional<net.minecraft.world.inventory.MenuType<LegacyMenu>> getMenuType() { return Optional.of(LegacyMenu.TYPE); }
    @Override public IRecipeType<R> getRecipeType() { return type; }

    @Override
    @SuppressWarnings({"unchecked", "rawtypes"})
    public IRecipeTransferError transferRecipe(LegacyMenu menu, R recipe, IRecipeSlotsView slots, Player player, boolean maxTransfer, boolean doTransfer) {
        var layout = recipe instanceof LegacyJei.Recipe r ? LegacyJei.layout(r) : crafting(slots);
        var type = run(handlers, layout, player, maxTransfer, doTransfer);
        if (type == null) return null;
        return type == legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError.Type.INTERNAL ? helper.createInternalError()
                : helper.createUserErrorWithTooltip(Component.translatable("jei.tooltip.error.recipe.transfer.missing"));
    }

    /** The open legacy window's handler run on a JEI 4 layout: null if it can (or did) transfer, else its error type. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError.Type run(List<legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler<?>> handlers,
                                                                                          LegacyJei.Layout layout, Player player, boolean maxTransfer, boolean doTransfer) {
        var screen = LegacyScreen.open(player); // under JEI's recipe screen, whose "+" this is
        if (screen == null || screen.legacyContainer == null) return legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError.Type.INTERNAL;
        var container = screen.legacyContainer;
        legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferHandler handler = null;
        for (var h : handlers) if (container != null && h.getContainerClass() != null && h.getContainerClass().isInstance(container)) { handler = h; break; }
        if (handler == null) return legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError.Type.INTERNAL;
        try {
            var lp = legacyPlayer(container);
            if (lp != null) LegacyMenus.syncInventory(player, lp); // the slots JEI 4 counted are the legacy player's
            var error = (legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError) handler.transferRecipe(container, layout,
                    lp != null ? lp : legacybridge.v1122.net.minecraft.client.Minecraft.func_71410_x().field_71439_g, maxTransfer, doTransfer);
            return error == null ? null : error.getType();
        } catch (RuntimeException | LinkageError e) {
            LegacyBridgeMod.LOG.error("legacy JEI recipe transfer with {} failed", handler, e);
            return legacybridge.v1122.mezz.jei.api.recipe.transfer.IRecipeTransferError.Type.INTERNAL;
        }
    }

    /** The legacy player whose inventory the container's player slots hold. */
    private static legacybridge.v1122.net.minecraft.entity.player.EntityPlayer legacyPlayer(legacybridge.v1122.net.minecraft.inventory.Container c) {
        for (Object o : c.field_75151_b)
            if (((legacybridge.v1122.net.minecraft.inventory.Slot) o).field_75224_c instanceof legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer inv) return inv.field_70458_d;
        return null;
    }

    private static LegacyJei.Layout crafting(IRecipeSlotsView slots) {
        var outputs = slots.getSlotViews(RecipeIngredientRole.OUTPUT);
        var inputs = new java.util.ArrayList<List<ItemStack>>();
        for (var v : slots.getSlotViews(RecipeIngredientRole.INPUT)) inputs.add(v.getItemStacks().toList());
        return craftingLayout(inputs, outputs.isEmpty() ? List.of() : outputs.get(0).getItemStacks().toList());
    }

    /** JEI 4's crafting layout: the output in slot 0, the 3x3 inputs in 1-9. */
    static LegacyJei.Layout craftingLayout(List<List<ItemStack>> inputs, List<ItemStack> output) {
        var layout = new LegacyJei.Layout();
        var group = layout.getItemStacks();
        group.init(0, false, 94, 18);
        group.set(0, legacy(output));
        for (int i = 0; i < inputs.size() && i < 9; i++) {
            group.init(i + 1, true, (i % 3) * 18, (i / 3) * 18);
            group.set(i + 1, legacy(inputs.get(i)));
        }
        return layout;
    }

    private static java.util.List<legacybridge.v1122.net.minecraft.item.ItemStack> legacy(java.util.List<ItemStack> stacks) {
        var out = new java.util.ArrayList<legacybridge.v1122.net.minecraft.item.ItemStack>();
        for (var s : stacks) { var l = LegacyStacks.toLegacy(s); if (l != null && !l.func_190926_b()) out.add(l); }
        return out;
    }
}
