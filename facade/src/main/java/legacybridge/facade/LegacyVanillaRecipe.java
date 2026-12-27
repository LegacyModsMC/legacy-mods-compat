package legacybridge.facade;

import legacybridge.v1122.net.minecraft.inventory.InventoryCrafting;
import legacybridge.v1122.net.minecraft.item.ItemStack;

/**
 * Vanilla's crafting recipes as a 1.12.2 IRecipe: 1.12.2's recipe registry held vanilla's recipes beside the mods', and mod
 * code that crafts itself (IC2's industrial workbench, batch crafter) found sticks and torches there. The bridge's registry
 * holds only the mods' recipes, so CraftingManager asks the modern game's recipes after them, through this.
 * shortcut: server side only (today's clients don't have the recipes); a mod computing a result client-side sees none.
 */
public final class LegacyVanillaRecipe implements legacybridge.v1122.net.minecraft.item.crafting.IRecipe {
    public static final LegacyVanillaRecipe INSTANCE = new LegacyVanillaRecipe();
    private LegacyVanillaRecipe() {}

    private static ItemStack[] grid(InventoryCrafting inv) {
        var g = new ItemStack[inv.func_70302_i_()];
        for (int i = 0; i < g.length; i++) g[i] = inv.func_70301_a(i);
        return g;
    }

    /** {result, remaining items...}, or null if no vanilla recipe matches. */
    private static ItemStack[] craft(InventoryCrafting inv) {
        try { return legacybridge.facade.backend.Backend.Holder.get().vanillaCraft(grid(inv), inv.func_174922_i(), inv.func_174923_h()); }
        catch (IllegalStateException e) { return null; }
    }

    @Override public boolean func_77569_a(InventoryCrafting inv, legacybridge.v1122.net.minecraft.world.World world) { return craft(inv) != null; }
    @Override public ItemStack func_77572_b(InventoryCrafting inv) { var r = craft(inv); return r == null ? ItemStack.field_190927_a : r[0].func_77946_l(); }
    @Override public boolean func_194133_a(int width, int height) { return true; }
    @Override public legacybridge.v1122.net.minecraft.util.NonNullList func_179532_b(InventoryCrafting inv) {
        var r = craft(inv);
        var out = legacybridge.v1122.net.minecraft.util.NonNullList.func_191197_a(inv.func_70302_i_(), ItemStack.field_190927_a);
        if (r != null) for (int i = 1; i < r.length && i - 1 < out.size(); i++) out.set(i - 1, r[i]);
        return out;
    }
    @Override public boolean func_192399_d() { return true; } // not a fixed recipe: kept out of recipe books
}
