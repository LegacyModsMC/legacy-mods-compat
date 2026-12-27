package legacybridge.facade;

import legacybridge.v1122.net.minecraft.nbt.*;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NBTTest {
    @Test
    void compoundTypedAccess() {
        NBTTagCompound c = new NBTTagCompound();
        c.func_74768_a("energy", 300);
        c.func_74778_a("name", "a\"b");
        c.func_74757_a("on", true);
        assertEquals(300, c.func_74762_e("energy"));
        assertEquals(44, c.func_74771_c("energy"));           // 300 & 255, narrowed as 1.12.2
        assertEquals(300.0, c.func_74769_h("energy"));
        assertTrue(c.func_150297_b("energy", 99));            // 99 = any number
        assertFalse(c.func_150297_b("energy", 8));
        assertEquals("", c.func_74779_i("energy"));          // wrong type -> default
        assertEquals(0, c.func_74762_e("missing"));
        assertTrue(c.func_74767_n("on"));
        assertTrue(c.func_74775_l("missing").func_82582_d());
        assertEquals("\"a\\\"b\"", c.func_74781_a("name").toString());
    }

    @Test
    void listsAndCopies() {
        NBTTagList list = new NBTTagList();
        list.func_74742_a(new NBTTagInt(1));
        list.func_74742_a(new NBTTagString("x"));              // mismatching type: refused
        assertEquals(1, list.func_74745_c());
        assertEquals(0, list.func_179238_g(5).func_74732_a()); // out of range: TagEnd

        NBTTagCompound c = new NBTTagCompound();
        c.func_74782_a("list", list);
        assertEquals(1, c.func_150295_c("list", 3).func_74745_c());
        assertTrue(c.func_150295_c("list", 10).func_82582_d()); // other element type -> new empty list

        NBTTagCompound copy = c.func_74737_b();
        assertEquals(c, copy);
        copy.func_150295_c("list", 3).func_74742_a(new NBTTagInt(2));
        assertEquals(1, c.func_150295_c("list", 3).func_74745_c()); // deep copy
        assertNotEquals(c, copy);
    }

    @org.junit.jupiter.api.Test
    void posTagRoundTrips() {
        var pos = new legacybridge.v1122.net.minecraft.util.math.BlockPos(-3, 70, 12);
        var tag = legacybridge.v1122.net.minecraft.nbt.NBTUtil.func_186859_a(pos);
        org.junit.jupiter.api.Assertions.assertEquals(70, tag.func_74762_e("Y"));
        org.junit.jupiter.api.Assertions.assertEquals(pos, legacybridge.v1122.net.minecraft.nbt.NBTUtil.func_186861_c(tag));
    }
}
