package legacybridge.facade;

import legacybridge.v1122.net.minecraft.item.Item;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.nbt.NBTTagList;
import legacybridge.v1122.net.minecraft.nbt.NBTTagString;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SmallVanillaLogicTest {
    @Test
    void contractPullsInTheSideItPointsTo() {
        AxisAlignedBB b = new AxisAlignedBB(0, 0, 0, 2, 2, 2).func_191195_a(-1, 0, 0.5);
        assertEquals(1, b.field_72340_a); assertEquals(2, b.field_72336_d);
        assertEquals(0, b.field_72339_c); assertEquals(1.5, b.field_72334_f);
    }

    @Test
    void displayNameRoundTrip() {
        ItemStack s = new ItemStack(new Item());
        assertFalse(s.func_82837_s());
        s.func_151001_c("Bob");
        assertTrue(s.func_82837_s());
        assertEquals("Bob", s.func_77978_p().func_74775_l("display").func_74779_i("Name"));
        s.func_135074_t();
        assertFalse(s.func_82837_s());
        assertNull(s.func_77978_p(), "empty tag dropped");
    }

    @Test
    void listSetReplacesInRangeOnly() {
        NBTTagList l = new NBTTagList();
        l.func_74742_a(new NBTTagString("a"));
        l.func_150304_a(0, new NBTTagString("b"));
        l.func_150304_a(5, new NBTTagString("c"));
        assertEquals(1, l.func_74745_c());
        assertEquals("b", l.func_150307_f(0));
    }
}
