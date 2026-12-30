package legacybridge.core.remap;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.ClassNode;

import org.objectweb.asm.tree.AnnotationNode;

import java.util.List;
import java.util.function.Predicate;

/**
 * Tier 1: rewrites a legacy (1.12.2) class so that every reference to the legacy Minecraft/Forge
 * API (and to libraries that no longer exist or now mean something different) points at our own
 * relocated facade namespace instead.
 *
 * <p>Why relocation: legacy and modern Minecraft share package names (net.minecraft.world,
 * net.minecraft.nbt, ...) and even identical class names (net.minecraft.client.Minecraft), and the
 * module system forbids split packages. So legacy code must never name a {@code net.minecraft}
 * class directly. See DECISIONS.md (P1).
 *
 * <p>Member names are deliberately <em>not</em> changed: facade classes declare methods with the
 * SRG names found in the jars (e.g. {@code func_149663_c}), so we ship no mapping data
 * (DECISIONS.md D3).
 *
 * <p>Pure function of the input bytes; thread-safe.
 */
public final class LegacyRelocator {

    /** Root package (internal form) under which all relocated legacy API lives. */
    public static final String FACADE_ROOT = "legacybridge/v1122/";

    /**
     * Internal-name prefixes that are relocated. Order doesn't matter (prefixes are disjoint).
     * - net/minecraft/, net/minecraftforge/: the legacy game and Forge API (Tier 2 facades)
     * - org/lwjgl/input/, org/lwjgl/opengl/, org/lwjgl/util/: LWJGL2 APIs; modern MC ships LWJGL3
     *   in the same packages, so un-relocated GL11 calls would hit real GL behind the renderer's back
     * - org/lwjgl/Sys, org/lwjgl/LWJGLException: LWJGL2-only classes
     * - paulscode/: the old SoundSystem library
     * - mezz/jei/: JEI 4.x (1.12.2 era); modern JEI uses the same packages, so the legacy API (and the
     *   few internals mods reached past it: IC2's StackHelper, BasicRecipeTransferHandler, the
     *   recipe transfer packet) are rebuilt in the facade and bridged onto modern JEI.
     * Not relocated: gnu/trove/ (Trove4j). Modern MC no longer ships it, so we bundle the real
     * library unchanged (LGPL); there is nothing in the modern game for it to collide with.
     */
    static final List<String> RELOCATED_PREFIXES = List.of(
            "net/minecraft/",
            "net/minecraftforge/",
            "org/lwjgl/input/",
            "org/lwjgl/opengl/",
            "org/lwjgl/util/",
            "org/lwjgl/Sys",
            "org/lwjgl/LWJGLException",
            "org/apache/http/NameValuePair",
            "org/apache/http/client/utils/URLEncodedUtils",
            "paulscode/",
            "jline/internal/Log", // the console library's own logger, gone from today's (OpenModsLib writes to it)
            "mezz/jei/");

    private static final Remapper REMAPPER = new Remapper() {
        @Override
        public String map(String internalName) {
            return relocate(internalName);
        }

        /**
         * String constants that name a legacy class (e.g. {@code Class.forName("net.minecraft.block.Block")}
         * or a slash-form name) are relocated too. Other strings are left alone.
         */
        @Override
        public Object mapValue(Object value) {
            if (value instanceof String s) return relocateClassNameString(s);
            return super.mapValue(value);
        }
    };

    private LegacyRelocator() {}

    /** Relocate an internal class name (slash form). Returns the input unchanged if not legacy API. */
    public static String relocate(String internalName) {
        if (internalName == null || internalName.startsWith(FACADE_ROOT)) return internalName;
        for (String p : RELOCATED_PREFIXES) {
            if (internalName.startsWith(p)) return FACADE_ROOT + internalName;
        }
        return internalName;
    }

    /** True if the internal name is part of the relocated legacy API. */
    public static boolean isLegacyApi(String internalName) {
        return !relocate(internalName).equals(internalName);
    }

    /**
     * Relocate a string constant if, and only if, it is exactly a class name in dotted or
     * slash form under a relocated prefix. Anything with spaces, colons etc. (e.g. registry IDs
     * like "minecraft:stone", log messages) is untouched.
     */
    static String relocateClassNameString(String s) {
        if (s.isEmpty() || s.length() > 512) return s;
        // descriptor strings handed to reflection helpers, e.g. CodeChickenLib's ObfMapping
        if (s.startsWith("(") || (s.startsWith("L") && s.endsWith(";"))) {
            try { return s.startsWith("(") ? REMAPPER.mapMethodDesc(s) : REMAPPER.mapDesc(s); } catch (RuntimeException notADescriptor) { return s; }
        }
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!(Character.isJavaIdentifierPart(c) || c == '.' || c == '/')) return s;
        }
        boolean dotted = s.indexOf('.') >= 0 && s.indexOf('/') < 0;
        String internal = dotted ? s.replace('.', '/') : s;
        String mapped = relocate(internal);
        if (mapped.equals(internal)) return s;
        return dotted ? mapped.replace('/', '.') : mapped;
    }

    /**
     * Relocate a tree-API class in place (for loaders such as FML's ClassProcessor that hand us a
     * mutable ClassNode). Equivalent to {@link #transform(byte[])}.
     */
    public static void transformInPlace(ClassNode node) {
        stripOptional(node);
        if (node.visibleAnnotations != null) node.visibleAnnotations.forEach(ScalaNames::relocate);
        ClassNode out = new ClassNode();
        node.accept(new ClassRemapper(out, REMAPPER));
        Java25Fixes.apply(out);
        eventConstructor(out);
        copy(out, node);
    }

    /** Replace everything in {@code node} with what {@code out} holds. */
    public static void copy(ClassNode out, ClassNode node) {
        for (java.lang.reflect.Field f : ClassNode.class.getFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())) continue;
            try { f.set(node, f.get(out)); } catch (IllegalAccessException e) { throw new IllegalStateException(e); }
        }
    }

    /** Rewrite one class file. Frames are kept as-is (relocation never changes stack shapes). */
    public static byte[] transform(byte[] classBytes) {
        ClassNode node = new ClassNode();
        new ClassReader(classBytes).accept(node, 0);
        transformInPlace(node);
        // Fresh writer (not seeded with the reader's constant pool) so no stale legacy names remain.
        ClassWriter writer = new ClassWriter(0);
        node.accept(writer);
        return writer.toByteArray();
    }

    /** Is a mod with this id present? Set by the loader; null = unknown, so FML's @Optional stripping is skipped. */
    public static volatile Predicate<String> modPresent;

    /** Mod class -> the class it extends, filled by the jar scan (classes that extend nothing are left out). */
    public static final java.util.Map<String, String> PARENTS = new java.util.concurrent.ConcurrentHashMap<>();

    /** Forge 1.12.2 gave every event class a public no-argument constructor as it loaded; OpenModsLib makes its network events with it. */
    static void eventConstructor(ClassNode node) {
        String top = node.superName;
        for (int i = 0; i < 20 && top != null && PARENTS.containsKey(top); i++) top = PARENTS.get(top);
        top = relocate(top);
        // Forge's event classes: all in an event package or named so
        if (top == null || !top.startsWith(FACADE_ROOT + "net/minecraftforge/") || !(top.contains("/event/") || top.contains("Event"))) return;
        if ((node.access & Opcodes.ACC_INTERFACE) != 0 || node.name.contains("$") && node.innerClasses.stream().anyMatch(c -> c.name.equals(node.name) && c.outerName == null)) return; // an anonymous class
        for (var m : node.methods) if (m.name.equals("<init>") && m.desc.equals("()V")) return;
        var made = new org.objectweb.asm.tree.MethodNode(Opcodes.ACC_PUBLIC, "<init>", "()V", null, null);
        made.visitVarInsn(Opcodes.ALOAD, 0);
        made.visitMethodInsn(Opcodes.INVOKESPECIAL, node.superName, "<init>", "()V", false);
        made.visitInsn(Opcodes.RETURN);
        made.visitMaxs(1, 1);
        node.methods.add(made);
    }

    private static final String OPT_IFACE = "Lnet/minecraftforge/fml/common/Optional$Interface;";
    private static final String OPT_LIST = "Lnet/minecraftforge/fml/common/Optional$InterfaceList;";
    private static final String OPT_METHOD = "Lnet/minecraftforge/fml/common/Optional$Method;";

    private static String annValue(AnnotationNode a, String key) {
        if (a.values != null) for (int i = 0; i + 1 < a.values.size(); i += 2) if (key.equals(a.values.get(i))) return String.valueOf(a.values.get(i + 1));
        return null;
    }

    /**
     * What FML's OptionalTransformer did: an interface named by {@code @Optional.Interface} and a method marked
     * {@code @Optional.Method} are removed when the mod they name isn't loaded (ProjectE's IBauble items).
     */
    static void stripOptional(ClassNode node) {
        Predicate<String> present = modPresent;
        if (present == null) return;
        if (node.visibleAnnotations != null) {
            for (AnnotationNode a : node.visibleAnnotations) {
                if (OPT_IFACE.equals(a.desc)) stripInterface(node, a, present);
                else if (OPT_LIST.equals(a.desc) && a.values != null)
                    for (int i = 0; i + 1 < a.values.size(); i += 2)
                        if (a.values.get(i + 1) instanceof List<?> l) for (Object o : l) if (o instanceof AnnotationNode n) stripInterface(node, n, present);
            }
        }
        if (node.methods != null) node.methods.removeIf(m -> {
            if (m.visibleAnnotations == null) return false;
            for (AnnotationNode a : m.visibleAnnotations)
                if (OPT_METHOD.equals(a.desc)) { String id = annValue(a, "modid"); return id != null && !present.test(id); }
            return false;
        });
    }

    private static void stripInterface(ClassNode node, AnnotationNode a, Predicate<String> present) {
        String iface = annValue(a, "iface"), id = annValue(a, "modid");
        if (iface != null && id != null && !present.test(id)) node.interfaces.remove(iface.replace('.', '/'));
    }
}
