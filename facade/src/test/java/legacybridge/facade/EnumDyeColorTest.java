package legacybridge.facade;

import legacybridge.v1122.net.minecraft.item.EnumDyeColor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnumDyeColorTest {
    @Test
    void dyeDamageAndNames() {
        assertEquals(EnumDyeColor.BLACK, EnumDyeColor.func_176766_a(0)); // ink sac
        assertEquals(EnumDyeColor.WHITE, EnumDyeColor.func_176766_a(15)); // bone meal
        assertEquals(EnumDyeColor.LIGHT_BLUE, EnumDyeColor.func_176766_a(12));
        assertEquals("lightBlue", EnumDyeColor.LIGHT_BLUE.func_176762_d());
        assertEquals("silver", EnumDyeColor.SILVER.func_176762_d());
    }
}
