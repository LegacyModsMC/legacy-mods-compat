// Implemented as 1.12.2's ContainerChest (vanilla's chest window: rows of 9 over the player's inventory).
package legacybridge.v1122.net.minecraft.inventory;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ContainerChest extends legacybridge.v1122.net.minecraft.inventory.Container {
    private final legacybridge.v1122.net.minecraft.inventory.IInventory field_75155_e; // lowerChestInventory
    private final int field_75154_f;                                                     // numRows

    public ContainerChest(legacybridge.v1122.net.minecraft.inventory.IInventory playerInv, legacybridge.v1122.net.minecraft.inventory.IInventory chestInv, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) {
        field_75155_e = chestInv;
        field_75154_f = chestInv.func_70302_i_() / 9;
        chestInv.func_174889_b(player);
        int off = (field_75154_f - 4) * 18;
        for (int r = 0; r < field_75154_f; r++) for (int c = 0; c < 9; c++) func_75146_a(new Slot(chestInv, c + r * 9, 8 + c * 18, 18 + r * 18));
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) func_75146_a(new Slot(playerInv, c + r * 9 + 9, 8 + c * 18, 103 + r * 18 + off));
        for (int c = 0; c < 9; c++) func_75146_a(new Slot(playerInv, c, 8 + c * 18, 161 + off));
    }
    /** canInteractWith */
    @Override public boolean func_75145_c(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { return field_75155_e.func_70300_a(p); }
    /** onContainerClosed */
    @Override public void func_75134_a(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer p) { super.func_75134_a(p); field_75155_e.func_174886_c(p); }
    /** getLowerChestInventory */
    public legacybridge.v1122.net.minecraft.inventory.IInventory func_85151_d() { return field_75155_e; }
}
