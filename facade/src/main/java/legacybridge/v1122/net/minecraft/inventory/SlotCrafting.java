// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SlotCrafting extends legacybridge.v1122.net.minecraft.inventory.Slot {
    // 1.12.2's crafting output slot: taking the result uses up the grid (and leaves the recipe's remainders)
    public final legacybridge.v1122.net.minecraft.inventory.InventoryCrafting field_75239_a; // craftMatrix
    public final legacybridge.v1122.net.minecraft.entity.player.EntityPlayer field_75238_b;   // player
    public int field_75237_g;                                   // amountCrafted
    public SlotCrafting(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.inventory.InventoryCrafting matrix, legacybridge.v1122.net.minecraft.inventory.IInventory result, int index, int x, int y) {
        super(result, index, x, y);
        field_75238_b = player; field_75239_a = matrix;
    }
    protected SlotCrafting() { field_75239_a = null; field_75238_b = null; }
    /** isItemValid: nothing goes in */
    @Override public boolean func_75214_a(legacybridge.v1122.net.minecraft.item.ItemStack s) { return false; }
    /** onCrafting(stack, amount) */
    public void func_75210_a(legacybridge.v1122.net.minecraft.item.ItemStack s, int amount) { field_75237_g += amount; func_75208_c(s); }
    /** onCrafting: the item's own hook */
    public void func_75208_c(legacybridge.v1122.net.minecraft.item.ItemStack s) {
        if (field_75237_g > 0 && field_75238_b != null) s.func_77980_a(field_75238_b.field_70170_p, field_75238_b, field_75237_g);
        field_75237_g = 0;
    }
    /** onTake: the grid gives one of each ingredient; container items stay behind */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_190901_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        func_75208_c(stack);
        legacybridge.v1122.net.minecraftforge.fml.common.FMLCommonHandler.instance().firePlayerCraftingEvent(player, stack, field_75239_a);
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.setCraftingPlayer(player);
        var remaining = legacybridge.v1122.net.minecraft.item.crafting.CraftingManager.func_180303_b(field_75239_a, player == null ? null : player.field_70170_p);
        for (int i = 0; i < remaining.size(); i++) {
            var have = field_75239_a.func_70301_a(i);
            var left = (legacybridge.v1122.net.minecraft.item.ItemStack) remaining.get(i);
            if (!have.func_190926_b()) { field_75239_a.func_70298_a(i, 1); have = field_75239_a.func_70301_a(i); }
            if (!left.func_190926_b()) {
                if (have.func_190926_b()) field_75239_a.func_70299_a(i, left);
                else if (player != null && !player.field_71071_by.func_70441_a(left)) player.func_71019_a(left, false);
            }
        }
        legacybridge.v1122.net.minecraftforge.common.ForgeHooks.setCraftingPlayer(null);
        return stack;
    }
}
