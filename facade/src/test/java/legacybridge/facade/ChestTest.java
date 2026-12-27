package legacybridge.facade;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.inventory.ContainerChest;
import legacybridge.v1122.net.minecraft.inventory.InventoryBasic;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.tileentity.TileEntityChest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChestTest {
    /** Thaumcraft's hungry chest extends TileEntityChest and only overrides closeInventory: the base must hold items. */
    static class Chest extends TileEntityChest { Chest() { super(); } }

    @Test
    void chestHoldsItemsAndSavesThem() {
        var chest = new Chest();
        assertEquals(27, chest.func_70302_i_());
        chest.func_70299_a(3, new ItemStack(Blocks.field_150348_b, 5, 1));
        assertEquals(5, chest.func_70301_a(3).func_190916_E());
        assertEquals(3, chest.func_70298_a(3, 3).func_190916_E()); // 2 left
        var tag = chest.func_189515_b(new NBTTagCompound());
        var again = new Chest();
        again.func_145839_a(tag);
        assertEquals(2, again.func_70301_a(3).func_190916_E());
        assertFalse(again.func_191420_l());
    }

    @Test
    void chestWindowHas27PlusPlayerSlots() {
        var player = new InventoryBasic("player", false, 36);
        var chest = new InventoryBasic("chest", false, 27);
        var c = new ContainerChest(player, chest, null);
        assertEquals(63, c.field_75151_b.size());
    }
}
