// Implemented as 1.12.2's ContainerHopper: one row over the player's inventory.
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ContainerHopper extends legacybridge.v1122.net.minecraft.inventory.Container {
    private final IInventory field_94538_a; // hopperInventory

    public ContainerHopper(legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer playerInv, IInventory hopper, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        field_94538_a = hopper;
        hopper.func_174889_b(player);
        for (int i = 0; i < hopper.func_70302_i_(); i++) func_75146_a(new Slot(hopper, i, 44 + i * 18, 20));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) func_75146_a(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 51 + r * 18));
        for (int c = 0; c < 9; c++) func_75146_a(new Slot(playerInv, c, 8 + c * 18, 109));
    }
    /** canInteractWith */
    @Override public boolean func_75145_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return field_94538_a.func_70300_a(p); }
    /** transferStackInSlot */
    @Override public legacybridge.v1122.net.minecraft.item.ItemStack func_82846_b(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p, int index) {
        var none = legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        var slot = func_75139_a(index);
        if (!slot.func_75216_d()) return none;
        var stack = slot.func_75211_c();
        var was = stack.func_77946_l();
        int size = field_94538_a.func_70302_i_();
        if (!(index < size ? func_75135_a(stack, size, field_75151_b.size(), true) : func_75135_a(stack, 0, size, false))) return none;
        if (stack.func_190926_b()) slot.func_75215_d(none); else slot.func_75218_e();
        return was;
    }
    /** onContainerClosed */
    @Override public void func_75134_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { super.func_75134_a(p); field_94538_a.func_174886_c(p); }
}
