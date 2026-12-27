// The player's own inventory window as 1.12.2 laid it out; mods extend it (The Aether's accessories window).
package legacybridge.v1122.net.minecraft.inventory;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.entity.player.InventoryPlayer;
import legacybridge.v1122.net.minecraft.item.ItemStack;

/** Slots: 0 crafting result, 1-4 grid, 5-8 armour (head first), 9-35 inventory, 36-44 hotbar, 45 off hand.
 * shortcut: the 2x2 grid crafts mod recipes only (CraftingManager knows no vanilla ones) */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ContainerPlayer extends Container {
    public InventoryCrafting field_75181_e; // craftMatrix
    public InventoryCraftResult field_75179_f; // craftResult
    public boolean field_75180_g; // isLocalWorld
    private EntityPlayer legacyBridgeOwner;

    protected ContainerPlayer() {}

    public ContainerPlayer(InventoryPlayer inventory, boolean localWorld, EntityPlayer player) {
        field_75181_e = new InventoryCrafting(this, 2, 2);
        field_75179_f = new InventoryCraftResult();
        field_75180_g = localWorld;
        legacyBridgeOwner = player;
        func_75146_a(new SlotCrafting(player, field_75181_e, field_75179_f, 0, 154, 28));
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) func_75146_a(new Slot(field_75181_e, j + i * 2, 98 + j * 18, 18 + i * 18));
        for (int k = 0; k < 4; k++) {
            var worn = EntityEquipmentSlot.valueOf(new String[] {"HEAD", "CHEST", "LEGS", "FEET"}[k]);
            func_75146_a(new Slot(inventory, 39 - k, 8, 8 + k * 18) {
                @Override public int func_75219_a() { return 1; }
                @Override public boolean func_75214_a(ItemStack stack) { return !stack.func_190926_b() && stack.func_77973_b().isValidArmor(stack, worn, player); }
            });
        }
        for (int l = 0; l < 3; l++) for (int j = 0; j < 9; j++) func_75146_a(new Slot(inventory, j + (l + 1) * 9, 8 + j * 18, 84 + l * 18));
        for (int i = 0; i < 9; i++) func_75146_a(new Slot(inventory, i, 8 + i * 18, 142));
        func_75146_a(new Slot(inventory, 40, 77, 62));
    }

    @Override public void func_75130_a(IInventory inv) {
        if (legacyBridgeOwner != null) func_192389_a(legacyBridgeOwner.field_70170_p, legacyBridgeOwner, field_75181_e, field_75179_f);
    }

    /** What lies in the grid goes back to the player. */
    @Override public void func_75134_a(EntityPlayer player) {
        super.func_75134_a(player);
        if (field_75181_e == null) return;
        if (!player.field_70170_p.field_72995_K) func_193327_a(player, player.field_70170_p, field_75181_e);
        field_75179_f.func_70299_a(0, ItemStack.field_190927_a);
    }

    @Override public boolean func_75145_c(EntityPlayer player) { return true; }

    @Override public ItemStack func_82846_b(EntityPlayer player, int index) {
        Slot slot = (Slot) field_75151_b.get(index);
        if (slot == null || !slot.func_75216_d()) return ItemStack.field_190927_a;
        ItemStack stack = slot.func_75211_c(), copy = stack.func_77946_l();
        String equip = legacybridge.v1122.net.minecraft.entity.EntityLiving.func_184640_d(copy).name();
        int armour = "HEAD".equals(equip) ? 5 : "CHEST".equals(equip) ? 6 : "LEGS".equals(equip) ? 7 : "FEET".equals(equip) ? 8 : -1;
        boolean moved;
        if (index == 0) moved = func_75135_a(stack, 9, 45, true);
        else if (index < 9) moved = func_75135_a(stack, 9, 45, false);
        else if (armour >= 0 && !func_75139_a(armour).func_75216_d()) moved = func_75135_a(stack, armour, armour + 1, false);
        else if ("OFFHAND".equals(equip) && !func_75139_a(45).func_75216_d()) moved = func_75135_a(stack, 45, 46, false);
        else if (index < 36) moved = func_75135_a(stack, 36, 45, false);
        else if (index < 45) moved = func_75135_a(stack, 9, 36, false);
        else moved = func_75135_a(stack, 9, 45, false);
        if (!moved) return ItemStack.field_190927_a;
        if (index == 0) slot.func_75220_a(stack, copy);
        if (stack.func_190926_b()) slot.func_75215_d(ItemStack.field_190927_a);
        else slot.func_75218_e();
        if (stack.func_190916_E() == copy.func_190916_E()) return ItemStack.field_190927_a;
        slot.func_190901_a(player, stack);
        return copy;
    }
}
