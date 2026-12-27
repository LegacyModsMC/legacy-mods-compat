package legacybridge.facade;

import legacybridge.core.remap.LegacyRelocator;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.signature.SignatureReader;
import org.objectweb.asm.signature.SignatureVisitor;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Mods were compiled against Forge's generic types (AttachCapabilitiesEvent&lt;ItemStack&gt;, RegistryEvent.Register&lt;Block&gt;...).
 * Their Signature attributes name those type arguments, and reflection (the event bus reading a listener's parameter type)
 * fails with MalformedParameterizedTypeException when the facade class declares a different number of type parameters.
 */
class GenericArityTest {
    @Test
    void facadeClassesTakeAsManyTypeArgumentsAsTheModsGiveThem() throws IOException {
        Path dir = Path.of(System.getProperty("legacybridge.modsDir", "."));
        List<Path> jars;
        try (var s = Files.list(dir)) { jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList(); }
        assumeTrue(!jars.isEmpty(), "no mod jars present; skipping");
        Map<String, TreeSet<String>> wrong = new TreeMap<>(); // facade class -> "used with n, declares m (from ...)"
        for (Path j : jars) {
            try (ZipFile z = new ZipFile(j.toFile())) {
                for (var e : Collections.list(z.entries())) {
                    if (!e.getName().endsWith(".class")) continue;
                    ClassNode cn = new ClassNode();
                    new ClassReader(LegacyRelocator.transform(z.getInputStream(e).readAllBytes())).accept(cn, ClassReader.SKIP_CODE);
                    List<String> sigs = new ArrayList<>();
                    if (cn.signature != null) sigs.add(cn.signature);
                    for (MethodNode m : cn.methods) if (m.signature != null) sigs.add(m.signature);
                    for (FieldNode f : cn.fields) if (f.signature != null) sigs.add(f.signature);
                    for (String sig : sigs) check(sig, cn.name, wrong);
                }
            }
        }
        List<String> out = new ArrayList<>();
        wrong.forEach((k, v) -> out.add(k + ": " + v.first() + (v.size() > 1 ? " (+" + (v.size() - 1) + " more)" : "")));
        assertEquals(List.of(), out, out.size() + " facade classes with the wrong number of type parameters");
    }

    void check(String signature, String from, Map<String, TreeSet<String>> wrong) {
        // Track each class type and how many type arguments the signature gives it (inner classes included).
        Deque<String[]> stack = new ArrayDeque<>(); // {internalName, count}
        new SignatureReader(signature).accept(new SignatureVisitor(Opcodes.ASM9) {
            @Override public void visitClassType(String name) { stack.push(new String[] {name, "0"}); }
            @Override public void visitInnerClassType(String name) {
                String[] outer = stack.pop();
                done(outer);
                stack.push(new String[] {outer[0] + "$" + name, "0"});
            }
            @Override public void visitTypeArgument() { bump(); }
            @Override public SignatureVisitor visitTypeArgument(char wildcard) { bump(); return this; }
            @Override public void visitEnd() { done(stack.pop()); }
            void bump() { String[] top = stack.peek(); top[1] = String.valueOf(Integer.parseInt(top[1]) + 1); }
            void done(String[] t) {
                int given = Integer.parseInt(t[1]);
                if (given == 0 || !t[0].startsWith("legacybridge/v1122/")) return; // raw use is always fine
                Class<?> c;
                try { c = Class.forName(t[0].replace('/', '.'), false, getClass().getClassLoader()); }
                catch (ClassNotFoundException | LinkageError missing) { return; } // LinkageTest reports missing classes
                int declared = c.getTypeParameters().length;
                if (declared != given)
                    wrong.computeIfAbsent(t[0].substring("legacybridge/v1122/".length()), k -> new TreeSet<>())
                            .add("used with " + given + ", declares " + declared + " (from " + from + ")");
            }
        });
    }
}
