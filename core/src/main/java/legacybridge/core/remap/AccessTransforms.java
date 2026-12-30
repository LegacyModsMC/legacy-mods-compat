package legacybridge.core.remap;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Forge 1.12.2's access transformer files (manifest "FMLAT"): members of Minecraft a mod wants opened, "public-f net.minecraft.x.Y func_1_a(I)V".
 * Here they open the facade's classes. Everything named becomes public (Forge's "protected" too: more open harms nothing); "-f" also takes the final off.
 */
public final class AccessTransforms {
    /** Relocated internal class name -> the members to open ("" the class itself, "*" all fields, "*()" all methods), true with "-f". */
    private final Map<String, Map<String, Boolean>> byClass = new HashMap<>();

    public synchronized void add(String file) {
        for (String line : file.split("\\R")) {
            String[] p = line.replaceFirst("#.*", "").trim().split("\\s+");
            if (p.length < 2) continue;
            String member = p.length < 3 ? "" : p[2];
            int desc = member.indexOf('(');
            if (desc > 0 && !member.equals("*()")) member = member.substring(0, desc) + LegacyRelocator.relocateClassNameString(member.substring(desc));
            byClass.computeIfAbsent(LegacyRelocator.relocate(p[1].replace('.', '/')), k -> new HashMap<>()).merge(member, p[0].endsWith("-f"), Boolean::logicalOr);
        }
    }

    public synchronized boolean handles(String internalName) { return byClass.containsKey(internalName); }
    public synchronized Set<String> classes() { return new HashSet<>(byClass.keySet()); }

    public synchronized void apply(ClassNode node) {
        Map<String, Boolean> open = byClass.get(node.name);
        if (open == null) return;
        if (open.containsKey("")) node.access = opened(node.access, open.get(""));
        for (var f : node.fields) for (String key : new String[] {f.name, "*"}) if (open.containsKey(key)) f.access = opened(f.access, open.get(key));
        for (var m : node.methods) if (!m.name.startsWith("<cl")) for (String key : new String[] {m.name + m.desc, "*()"}) if (open.containsKey(key)) m.access = opened(m.access, open.get(key));
    }

    private static int opened(int access, boolean notFinal) {
        access = access & ~(Opcodes.ACC_PRIVATE | Opcodes.ACC_PROTECTED) | Opcodes.ACC_PUBLIC;
        return notFinal ? access & ~Opcodes.ACC_FINAL : access;
    }
}
