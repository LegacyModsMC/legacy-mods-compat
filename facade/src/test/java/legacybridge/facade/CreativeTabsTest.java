package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import legacybridge.v1122.net.minecraft.creativetab.CreativeTabs;
import org.junit.jupiter.api.Test;

class CreativeTabsTest {
    @Test void vanillaTabsAreThereAndAModsComesAfter() {
        for (int i = 0; i < 12; i++) assertEquals(i, CreativeTabs.field_78032_a[i].func_78021_a());
        assertEquals("misc", CreativeTabs.field_78026_f.func_78013_b());
        assertSame(CreativeTabs.field_78026_f, CreativeTabs.field_78035_l);
        int next = CreativeTabs.getNextID();
        var mine = new CreativeTabs("mine") {};
        assertEquals(next, mine.func_78021_a());
        assertTrue(next >= 12);
        assertSame(mine, CreativeTabs.field_78032_a[next]);
        assertEquals("itemGroup.mine", mine.func_78024_c());
    }
}
