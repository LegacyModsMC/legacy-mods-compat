// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.items;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ItemHandlerHelper {
    /** giveItemToPlayer, as Forge 1.12.2 minus the pickup sound: into the inventory, the rest dropped at the player's feet */
    public static void giveItemToPlayer(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack.func_190926_b()) return;
        legacybridge.v1122.net.minecraft.item.ItemStack rest = stack.func_77946_l();
        player.field_71071_by.func_70441_a(rest);
        if (!rest.func_190926_b()) player.func_71019_a(rest, false);
    }
    protected ItemHandlerHelper() {}
    // ---- added by tools/stubgen --merge
    /** insertItem: into the first slot that takes (part of) the stack; what is left over comes back */
    public static legacybridge.v1122.net.minecraft.item.ItemStack insertItem(legacybridge.v1122.net.minecraftforge.items.IItemHandler dest, legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean simulate) {
        if (dest == null || stack.func_190926_b()) return stack;
        for (int i = 0; i < dest.getSlots(); i++) {
            stack = dest.insertItem(i, stack, simulate);
            if (stack.func_190926_b()) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        }
        return stack;
    }
    /** canItemStacksStack, as Forge 1.12.2: same item and damage, and equal NBT. shortcut: capabilities aren't compared (areCapsCompatible). */
    public static boolean canItemStacksStack(legacybridge.v1122.net.minecraft.item.ItemStack a, legacybridge.v1122.net.minecraft.item.ItemStack b) {
        if (a.func_190926_b() || !a.func_77969_a(b) || a.func_77942_o() != b.func_77942_o()) return false;
        return !a.func_77942_o() || a.func_77978_p().equals(b.func_77978_p());
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.item.ItemStack copyStackWithSize(legacybridge.v1122.net.minecraft.item.ItemStack stack, int size) {
        if (size == 0) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        legacybridge.v1122.net.minecraft.item.ItemStack copy = stack.func_77946_l();
        copy.func_190920_e(size);
        return copy;
    }
    /** insertItemStacked: onto matching stacks first, then into empty slots */
    public static legacybridge.v1122.net.minecraft.item.ItemStack insertItemStacked(legacybridge.v1122.net.minecraftforge.items.IItemHandler inv, legacybridge.v1122.net.minecraft.item.ItemStack stack, boolean simulate) {
        if (inv == null || stack.func_190926_b()) return stack;
        int slots = inv.getSlots();
        for (int i = 0; i < slots && !stack.func_190926_b(); i++)
            if (canItemStacksStack(inv.getStackInSlot(i), stack)) stack = inv.insertItem(i, stack, simulate);
        for (int i = 0; i < slots && !stack.func_190926_b(); i++)
            if (inv.getStackInSlot(i).func_190926_b()) stack = inv.insertItem(i, stack, simulate);
        return stack;
    }
    public static int calcRedstoneFromInventory(legacybridge.v1122.net.minecraftforge.items.IItemHandler inv) {
        if (inv == null) return 0;
        int slots = inv.getSlots(), used = 0;
        float fill = 0F;
        for (int i = 0; i < slots; i++) {
            legacybridge.v1122.net.minecraft.item.ItemStack s = inv.getStackInSlot(i);
            if (!s.func_190926_b()) { fill += (float) s.func_190916_E() / Math.min(inv.getSlotLimit(i), s.func_77976_d()); used++; }
        }
        return slots == 0 ? 0 : (int) Math.floor(fill / slots * 14F) + (used > 0 ? 1 : 0);
    }
}
