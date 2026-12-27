package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.gui.GuiTextField;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GuiTextFieldTest {
    @Test
    void keepsTextAndTypesWhenFocused() { // ProjectEX's tablet crashed its window: getText returned null from the old stub
        var f = new GuiTextField(0, null, 5, 5, 60, 12);
        assertEquals("", f.func_146179_b());
        f.func_146201_a('a', 30);
        assertEquals("", f.func_146179_b(), "unfocused ignores keys");
        f.func_146195_b(true);
        f.func_146203_f(3);
        for (char c : "abcd".toCharArray()) f.func_146201_a(c, 0);
        assertEquals("abc", f.func_146179_b());
        f.func_146201_a('\0', 14);
        assertEquals("ab", f.func_146179_b());
        f.func_146180_a("xyz!");
        assertEquals("xyz", f.func_146179_b());
        assertTrue(f.func_146192_a(10, 8, 0));
        assertFalse(f.func_146192_a(100, 8, 0));
        assertFalse(f.func_146206_l());
    }
}
