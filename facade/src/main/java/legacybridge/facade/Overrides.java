package legacybridge.facade;

import java.util.HashSet;
import java.util.Set;

/** Which methods a mod's class has of its own, by name. */
public final class Overrides {
    private Overrides() {}

    private static final ClassValue<Set<String>> NAMES = new ClassValue<>() {
        @Override protected Set<String> computeValue(Class<?> c) {
            var names = new HashSet<String>();
            try { for (var m : c.getDeclaredMethods()) names.add(m.getName()); }
            catch (LinkageError e) {
                // one of its methods names a class of a mod that isn't here (Hatchery's blocks: The One Probe), and Java then lists none: read the class file
                try (var in = c.getResourceAsStream(c.getName().substring(c.getName().lastIndexOf('.') + 1) + ".class")) {
                    if (in == null) throw e;
                    new org.objectweb.asm.ClassReader(in).accept(new org.objectweb.asm.ClassVisitor(org.objectweb.asm.Opcodes.ASM9) {
                        @Override public org.objectweb.asm.MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) { names.add(name); return null; }
                    }, org.objectweb.asm.ClassReader.SKIP_CODE);
                } catch (java.io.IOException io) { throw e; }
            }
            return names;
        }
    };

    /** Whether c, or a parent below "base", declares one of these methods. base null: only the mod's own classes, up to the first of the bridge's. */
    public static boolean has(Class<?> c, Class<?> base, String... methods) {
        for (; c != null && c != base && (base != null || !c.getName().startsWith("legacybridge.")); c = c.getSuperclass())
            for (String m : methods) if (NAMES.get(c).contains(m)) return true;
        return false;
    }
}
