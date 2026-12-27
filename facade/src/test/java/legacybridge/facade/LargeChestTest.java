package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.inventory.InventoryBasic;
import legacybridge.v1122.net.minecraft.inventory.InventoryLargeChest;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.world.ILockableContainer;
import legacybridge.v1122.net.minecraft.world.LockCode;
import org.junit.jupiter.api.Test;

class LargeChestTest {
    static class Half extends InventoryBasic implements ILockableContainer {
        LockCode lock = LockCode.field_180162_a;
        Half(String name, boolean custom) { super(name, custom, 27); }
        @Override public boolean func_174893_q_() { return !lock.func_180160_a(); }
        @Override public void func_174892_a(LockCode code) { lock = code; }
        @Override public LockCode func_174891_i() { return lock; }
    }

    @Test void twoHalvesAreOneChest() {
        var upper = new Half("a", false);
        var lower = new Half("Mine", true);
        lower.lock = new LockCode("key");
        var both = new InventoryLargeChest("container.chestDouble", upper, lower);
        assertEquals(54, both.func_70302_i_());
        both.func_70299_a(30, new ItemStack(Blocks.field_150348_b, 5, 0));
        assertEquals(5, lower.func_70301_a(3).func_190916_E());
        assertEquals(2, both.func_70298_a(30, 2).func_190916_E());
        assertFalse(both.func_191420_l());
        assertEquals("Mine", both.func_70005_c_());
        assertEquals("key", upper.lock.func_180159_b()); // a lock on one half locks both
        assertTrue(both.func_90010_a(upper));
        both.func_174888_l();
        assertTrue(lower.func_191420_l());
    }

    @Test void oneHalfAloneCountsTwice() { assertEquals(54, new InventoryLargeChest("x", null, new Half("a", false)).func_70302_i_()); }
}
