package legacybridge.facade;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefineClassTest {
    /** A mod that reflects on ClassLoader.defineClass gets one it may call on Launch.classLoader, and the class loads. */
    @Test void modMadeClassLoads() throws Exception {
        var define = Compat.getDeclaredMethod(ClassLoader.class, "defineClass", byte[].class, int.class, int.class);
        define.setAccessible(true);
        byte[] bytes;
        try (var in = DefineClassTest.class.getResourceAsStream("DefineClassTest$Made.class")) { bytes = in.readAllBytes(); }
        var made = (Class<?>) define.invoke(legacybridge.v1122.net.minecraft.launchwrapper.Launch.classLoader, bytes, 0, bytes.length);
        assertEquals("legacybridge.facade.DefineClassTest$Made", made.getName());
    }

    /** A class whose parent is missing is "not found", as under 1.12.2's loader. */
    @Test void unloadableClassIsNotFound() {
        var broken = new ClassLoader(DefineClassTest.class.getClassLoader()) {
            @Override protected Class<?> findClass(String name) { throw new NoClassDefFoundError("its/Parent"); }
        };
        assertThrows(ClassNotFoundException.class, () -> Compat.forName("no.such.Child", true, broken));
    }

    /** ASM 5 took a bare class name for a descriptor. */
    @Test void bareNameIsAClassToAsm() {
        assertEquals("a/B", Compat.asmType("a/B").getInternalName());
        assertEquals(1, Compat.asmType("a/B").getSize());
        assertEquals("[I", Compat.asmType("[I").getDescriptor());
    }

    static class Made {}
}
