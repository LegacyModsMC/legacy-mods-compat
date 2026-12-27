package legacybridge.facade;

import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.inventory.ClickType;
import legacybridge.v1122.net.minecraft.inventory.Container;
import legacybridge.v1122.net.minecraft.inventory.InventoryBasic;
import legacybridge.v1122.net.minecraft.inventory.Slot;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** 1.12.2's Container.slotClick: whatever is clicked, no item appears or disappears. */
class SlotClickTest {
    static { legacybridge.v1122.net.minecraft.init.Blocks.field_150348_b.func_149739_a(); } // vanilla content first, as in the game
    static final Item A = new Item(), B = new Item();
    final EntityPlayer player = new legacybridge.facade.world.BridgedPlayer(null, "clicker", new java.util.UUID(1, 2));
    final InventoryBasic box = new InventoryBasic("box", false, 4);
    final Container window = new Container() {
        { for (int i = 0; i < 4; i++) { boolean output = i == 3; func_75146_a(new Slot(box, i, 0, 0) { @Override public boolean func_75214_a(ItemStack s) { return !output; } }); }
          for (int i = 0; i < 9; i++) func_75146_a(new Slot(player.field_71071_by, i, 0, 0)); }
    };

    void click(int slot, int button, ClickType type) { window.func_184996_a(slot, button, type, player); }
    ItemStack held() { return player.field_71071_by.func_70445_o(); }
    int in(int slot) { return window.func_75139_a(slot).func_75211_c().func_190916_E(); }
    int total(Item item) {
        int n = held().func_190926_b() || held().func_77973_b() != item ? 0 : held().func_190916_E();
        for (Object o : window.field_75151_b) { var s = ((Slot) o).func_75211_c(); if (!s.func_190926_b() && s.func_77973_b() == item) n += s.func_190916_E(); }
        return n;
    }

    @Test
    void pickUpPlaceAndSwap() {
        box.func_70299_a(0, new ItemStack(A, 9));
        click(0, 1, ClickType.PICKUP);
        assertEquals(5, held().func_190916_E()); assertEquals(4, in(0));
        click(1, 1, ClickType.PICKUP);
        assertEquals(1, in(1));
        click(0, 0, ClickType.PICKUP);
        assertEquals(8, in(0)); assertTrue(held().func_190926_b());
        box.func_70299_a(2, new ItemStack(B, 3));
        click(0, 0, ClickType.PICKUP); click(2, 0, ClickType.PICKUP);
        assertSame(B, held().func_77973_b()); assertEquals(8, in(2)); assertEquals(0, in(0));
        assertEquals(9, total(A)); assertEquals(3, total(B));
    }

    @Test
    void outputSlotOnlyGives() {
        box.func_70299_a(3, new ItemStack(A, 2));
        player.field_71071_by.func_70437_b(new ItemStack(A, 5));
        click(3, 0, ClickType.PICKUP);
        assertEquals(7, held().func_190916_E()); assertEquals(0, in(3));
        click(3, 0, ClickType.PICKUP);
        assertEquals(7, held().func_190916_E()); assertEquals(0, in(3));
        player.field_71071_by.func_70299_a(2, new ItemStack(B, 1));
        click(3, 2, ClickType.SWAP); // the hotbar can't put anything in it either (a stack in hand doesn't stop number keys)
        assertEquals(0, in(3)); assertEquals(1, total(B)); assertEquals(7, total(A));
    }

    @Test
    void dragSwapAndDoubleClick() {
        player.field_71071_by.func_70437_b(new ItemStack(A, 10));
        click(-999, 0, ClickType.QUICK_CRAFT);
        for (int i = 0; i < 4; i++) click(i, 1, ClickType.QUICK_CRAFT); // the output slot takes no part
        click(-999, 2, ClickType.QUICK_CRAFT);
        assertEquals(3, in(0)); assertEquals(3, in(2)); assertEquals(0, in(3)); assertEquals(1, held().func_190916_E());
        click(3, 0, ClickType.PICKUP_ALL);
        assertEquals(10, held().func_190916_E()); assertEquals(10, total(A));
        click(4, 0, ClickType.PICKUP);
        click(1, 0, ClickType.SWAP);
        assertEquals(10, in(1)); assertEquals(0, in(4));
        click(1, 0, ClickType.SWAP);
        assertEquals(0, in(1)); assertEquals(10, in(4));
    }
}
