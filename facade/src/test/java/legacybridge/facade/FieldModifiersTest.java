package legacybridge.facade;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/** The way 1.12.2 mods write a final field: its FINAL flag taken off through Field's own "modifiers" (the class has lost the flag already, Java25Fixes). */
class FieldModifiersTest {
    static Object target = "old";

    @Test
    void unlockingAFieldWorks() throws Exception {
        Field f = Compat.getDeclaredField(FieldModifiersTest.class, "target");
        Field modifiers = Compat.getDeclaredField(Field.class, "modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        modifiers.set(f, f.getModifiers() & ~java.lang.reflect.Modifier.FINAL); // CodeChickenLib's way
        f.set(null, "new");
        assertEquals("new", target);
        assertThrows(NoSuchFieldException.class, () -> Compat.getDeclaredField(Field.class, "none"));
    }
}
