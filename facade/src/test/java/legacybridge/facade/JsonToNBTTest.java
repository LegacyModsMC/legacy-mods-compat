package legacybridge.facade;

import legacybridge.v1122.net.minecraft.nbt.JsonToNBT;
import legacybridge.v1122.net.minecraft.nbt.NBTException;
import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JsonToNBTTest {
    @Test
    void parsesEnergyConvertersCableTag() throws NBTException {
        NBTTagCompound t = JsonToNBT.func_180713_a("{ type: 4b, insulation: 1b }");
        assertEquals(4, t.func_74771_c("type"));
        assertEquals(1, t.func_74771_c("insulation"));
    }

    @Test
    void parsesNestedValues() throws NBTException {
        NBTTagCompound t = JsonToNBT.func_180713_a("{n:5, s:\"a b\", f:1.5f, l:[1,2,3], c:{x:true}, a:[I;1,2], e:{}}");
        assertEquals(5, t.func_74762_e("n"));
        assertEquals("a b", t.func_74779_i("s"));
        assertEquals(3, t.func_150295_c("l", 3).func_74745_c());
        assertEquals(1, t.func_74775_l("c").func_74771_c("x"));
        assertEquals(2, t.func_74759_k("a").length);
    }

    @Test
    void badTextThrows() {
        assertThrows(NBTException.class, () -> JsonToNBT.func_180713_a("{a:1"));
        assertThrows(NBTException.class, () -> JsonToNBT.func_180713_a("[1]"));
    }
}
