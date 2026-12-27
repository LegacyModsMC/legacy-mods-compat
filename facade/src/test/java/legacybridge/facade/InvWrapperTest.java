package legacybridge.facade;

import legacybridge.v1122.net.minecraft.inventory.IInventory;
import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraftforge.items.wrapper.InvWrapper;
import legacybridge.v1122.net.minecraftforge.items.wrapper.SidedInvWrapper;
import legacybridge.v1122.net.minecraft.inventory.ISidedInventory;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InvWrapperTest {
    /** Two slots, stack limit 64; slot 1 refuses everything (an output slot). */
    static final class Inv implements IInventory {
        final ItemStack[] slots = {ItemStack.field_190927_a, ItemStack.field_190927_a};
        int dirty;
        @Override public int func_70302_i_() { return 2; }
        @Override public ItemStack func_70301_a(int i) { return slots[i]; }
        @Override public void func_70299_a(int i, ItemStack s) { slots[i] = s; }
        @Override public ItemStack func_70298_a(int i, int n) { return slots[i].func_77979_a(n); }
        @Override public int func_70297_j_() { return 64; }
        @Override public void func_70296_d() { dirty++; }
        @Override public boolean func_94041_b(int i, ItemStack s) { return i == 0; }
    }

    @Test
    void insertsMergesAndExtractsAsForge() {
        Item coal = new Item(), other = new Item();
        Inv inv = new Inv();
        InvWrapper w = new InvWrapper(inv);
        assertEquals(2, w.getSlots());
        assertEquals(10, w.insertItem(1, new ItemStack(coal, 10), false).func_190916_E(), "invalid slot refuses");
        assertTrue(w.insertItem(0, new ItemStack(coal, 10), true).func_190926_b());
        assertTrue(inv.slots[0].func_190926_b(), "simulate changes nothing");
        assertTrue(w.insertItem(0, new ItemStack(coal, 10), false).func_190926_b());
        assertEquals(6, w.insertItem(0, new ItemStack(coal, 60), false).func_190916_E(), "fills to 64, returns the rest");
        assertEquals(64, inv.slots[0].func_190916_E());
        assertEquals(5, w.insertItem(0, new ItemStack(other, 5), false).func_190916_E(), "different item doesn't stack");
        assertEquals(3, w.extractItem(0, 3, true).func_190916_E());
        assertEquals(64, inv.slots[0].func_190916_E(), "simulated extract leaves it");
        assertEquals(3, w.extractItem(0, 3, false).func_190916_E());
        assertEquals(61, inv.slots[0].func_190916_E());
        assertTrue(inv.dirty > 0, "markDirty on changes");
    }

    /** UP sees only slot 0 (input), DOWN only slot 1 (output, extract only). */
    static final class Sided implements ISidedInventory {
        final Inv inv = new Inv();
        @Override public int func_70302_i_() { return 2; }
        @Override public ItemStack func_70301_a(int i) { return inv.slots[i]; }
        @Override public void func_70299_a(int i, ItemStack s) { inv.slots[i] = s; }
        @Override public ItemStack func_70298_a(int i, int n) { return inv.slots[i].func_77979_a(n); }
        @Override public int func_70297_j_() { return 64; }
        @Override public void func_70296_d() {}
        @Override public boolean func_94041_b(int i, ItemStack s) { return true; }
        @Override public int[] func_180463_a(EnumFacing f) { return f == EnumFacing.UP ? new int[] {0} : new int[] {1}; }
        @Override public boolean func_180462_a(int i, ItemStack s, EnumFacing f) { return i == 0; }
        @Override public boolean func_180461_b(int i, ItemStack s, EnumFacing f) { return i == 1; }
    }

    @Test
    void sidedMapsSlotsPerFace() {
        Item coal = new Item(), dust = new Item();
        Sided inv = new Sided();
        SidedInvWrapper up = new SidedInvWrapper(inv, EnumFacing.UP), down = new SidedInvWrapper(inv, EnumFacing.DOWN);
        assertEquals(1, up.getSlots());
        assertTrue(up.insertItem(0, new ItemStack(coal, 4), false).func_190926_b());
        assertEquals(4, inv.inv.slots[0].func_190916_E());
        assertEquals(4, down.insertItem(0, new ItemStack(coal, 4), false).func_190916_E(), "output face refuses inserts");
        inv.inv.slots[1] = new ItemStack(dust, 3);
        assertTrue(up.extractItem(0, 4, false).func_190926_b(), "input face refuses extraction");
        assertEquals(3, down.extractItem(0, 3, false).func_190916_E());
        assertTrue(inv.inv.slots[1].func_190926_b());
    }
}
