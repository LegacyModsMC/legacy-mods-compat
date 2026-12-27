package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.NonNullList;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NonNullListFromTest {
    @Test
    void fromKeepsElementsAndRefusesNull() {
        NonNullList<String> l = NonNullList.func_193580_a("empty", new String[]{"a", "b"});
        assertEquals(java.util.List.of("a", "b"), l);
        l.clear();
        assertEquals(java.util.List.of("empty", "empty"), l);
        assertThrows(NullPointerException.class, () -> NonNullList.func_193580_a("x", new String[]{null}));
    }
}
