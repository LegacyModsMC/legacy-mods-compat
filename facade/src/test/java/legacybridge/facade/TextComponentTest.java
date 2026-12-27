package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.text.Style;
import legacybridge.v1122.net.minecraft.util.text.TextComponentString;
import legacybridge.v1122.net.minecraft.util.text.TextFormatting;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextComponentTest {
    @Test
    void textKeepsItsStringAndColourCode() {
        assertEquals("§c", TextFormatting.RED.toString());
        assertEquals("§r", TextFormatting.RESET.toString());
        assertTrue(TextFormatting.WHITE.func_96302_c());
        assertEquals("plain", TextFormatting.func_110646_a("\u00a7cpl\u00a7lain"));
        assertEquals(TextFormatting.DARK_RED, TextFormatting.func_96300_b("Dark_Red"));
        assertEquals(TextFormatting.GOLD, TextFormatting.func_175744_a(6));
        var text = new TextComponentString("hello");
        assertEquals("hello", text.func_150260_c());
        text.func_150255_a(new Style().func_150238_a(TextFormatting.GOLD));
        assertEquals("§6hello", text.func_150254_d());
    }

    @Test
    void translationTakesAComponentArrayAsItsArguments() { // GraviSuite's messages pass an ITextComponent[]
        var args = new legacybridge.v1122.net.minecraft.util.text.ITextComponent[] {new TextComponentString("on")};
        var t = new legacybridge.v1122.net.minecraft.util.text.TextComponentTranslation("no.such.key %s", args);
        assertTrue(t.func_150260_c().contains("no.such.key"));
    }
}
