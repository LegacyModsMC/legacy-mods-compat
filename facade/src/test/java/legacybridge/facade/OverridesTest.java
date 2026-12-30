package legacybridge.facade;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.*;

public class OverridesTest {
    public static class Base { public void a() {} public void b() {} }

    /** A class with its own a(), and a method that names a class of a mod that isn't installed. */
    @Test void aMissingModsClassDoesNotHideTheOthers() throws Exception {
        var w = new ClassWriter(0);
        w.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT, "test/Nest", null, Base.class.getName().replace('.', '/'), null);
        w.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT, "a", "()V", null, null).visitEnd();
        w.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_ABSTRACT, "probe", "(Lnot/here/Probe;)V", null, null).visitEnd();
        w.visitEnd();
        byte[] bytes = w.toByteArray();
        var nest = new ClassLoader(getClass().getClassLoader()) {
            @Override protected Class<?> findClass(String n) throws ClassNotFoundException {
                if (!n.equals("test.Nest")) throw new ClassNotFoundException(n);
                return defineClass(n, bytes, 0, bytes.length);
            }
            @Override public InputStream getResourceAsStream(String n) { return n.equals("test/Nest.class") ? new ByteArrayInputStream(bytes) : super.getResourceAsStream(n); }
        }.loadClass("test.Nest");
        assertThrows(NoClassDefFoundError.class, nest::getDeclaredMethods);
        assertTrue(Overrides.has(nest, Base.class, "a"));
        assertFalse(Overrides.has(nest, Base.class, "b"), "only the base has it");
        assertTrue(Overrides.has(nest, Object.class, "b"));
        assertFalse(Overrides.has(nest, null, "b"), "stops at the bridge's own classes");
    }
}
