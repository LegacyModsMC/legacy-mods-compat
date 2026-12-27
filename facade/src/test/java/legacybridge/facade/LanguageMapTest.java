package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.text.translation.I18n;
import legacybridge.v1122.net.minecraft.util.text.translation.LanguageMap;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class LanguageMapTest {
    /** Exactly what IC2's Localization.getLanguageMapMap does (first LanguageMap-returning method, then the Map field). */
    @Test
    void ic2ReflectiveAccessFindsTheMap() throws Exception {
        Map<String, String> map = null;
        for (Method m : LanguageMap.class.getDeclaredMethods()) {
            if (m.getReturnType() != LanguageMap.class) continue;
            m.setAccessible(true);
            Field f = null;
            for (Field c : LanguageMap.class.getDeclaredFields()) if (c.getType() == Map.class) { f = c; break; }
            f.setAccessible(true);
            map = (Map<String, String>) f.get(m.invoke(null));
            break;
        }
        assertNotNull(map);
        map.put("ic2.test", "Hello %s");
        assertEquals("Hello world", I18n.func_74837_a("ic2.test", new Object[]{"world"}));
        assertTrue(I18n.func_94522_b("ic2.test"));
        assertEquals("missing.key", I18n.func_74838_a("missing.key"));
        assertEquals("Format error: Hello %s", I18n.func_74837_a("ic2.test", new Object[0]));
    }

    /** EnderStorage's window title is vanilla 1.12's tile.enderChest.name; the modern game calls it block.minecraft.ender_chest. */
    @Test
    void modernKeyFor112VanillaNames() {
        assertEquals("block.minecraft.ender_chest", LanguageMap.modernKey("tile.enderChest.name"));
        assertEquals("item.minecraft.diamond", LanguageMap.modernKey("item.diamond.name"));
        assertNull(LanguageMap.modernKey("container.inventory"));
        assertNull(LanguageMap.modernKey("tile.ender_chest.extra"));
    }
}
