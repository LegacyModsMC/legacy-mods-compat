package legacybridge.core.scan;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.objectweb.asm.AnnotationVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Tier 1: discovers what a legacy (Forge 1.12.2) mod jar declares, without loading any of its classes.
 * Reads {@code mcmod.info} and scans class annotations (on the ORIGINAL, un-relocated bytes, so the
 * annotation names are the legacy {@code net/minecraftforge/...} ones).
 */
public final class LegacyModScanner {

    static final String MOD = "Lnet/minecraftforge/fml/common/Mod;";
    static final String EVENT_HANDLER = "Lnet/minecraftforge/fml/common/Mod$EventHandler;";
    static final String INSTANCE = "Lnet/minecraftforge/fml/common/Mod$Instance;";
    static final String EVENT_BUS_SUBSCRIBER = "Lnet/minecraftforge/fml/common/Mod$EventBusSubscriber;";
    static final String SIDED_PROXY = "Lnet/minecraftforge/fml/common/SidedProxy;";
    static final String CAPABILITY_INJECT = "Lnet/minecraftforge/common/capabilities/CapabilityInject;";

    /** {@code @CapabilityInject} on a static field or method (FML's ASMDataTable, member level). */
    public record CapabilityInjectMember(String ownerClass, String memberName, boolean method) {}

    /** An annotation as FML's ASMDataTable listed it: on a class (member null), a field or a method, with its raw values (classes as ASM Types; enums as the constant's name). */
    public record AnnotatedMember(String ownerClass, String member, Map<String, Object> values) {}

    /** One {@code @Mod}-annotated class. Annotation values are kept raw (as FML 1.12 saw them). */
    public record ModDeclaration(String className, Map<String, Object> values,
                                 List<String> eventHandlerMethods, List<String> instanceFields) {
        public String modId() { return (String) values.get("modid"); }
        public Optional<String> string(String key) { return Optional.ofNullable((String) values.get(key)); }
        public List<Dependency> dependencies() { return Dependency.parse(string("dependencies").orElse("")); }
    }

    /** {@code @SidedProxy(clientSide=..., serverSide=..., modId=...)} on a static field. */
    public record SidedProxyField(String ownerClass, String fieldName, String fieldDesc, String clientSide, String serverSide, String modId) {}

    /** {@code @Mod.EventBusSubscriber} class. */
    public record EventBusSubscriber(String className, String modId, List<String> sides) {}

    /** Result of scanning one jar. {@code classAnnotations}: annotation descriptor -> classes carrying it (FML's ASMDataTable, class level). */
    public record ScanResult(Path jar, List<ModDeclaration> mods, List<SidedProxyField> proxies,
                             List<EventBusSubscriber> subscribers, List<JsonObject> mcmodInfo,
                             boolean signed, int classCount, java.util.Set<String> packages,
                             Map<String, List<String>> classAnnotations, List<CapabilityInjectMember> capabilityInjects,
                             Map<String, List<AnnotatedMember>> annotationTable, Optional<String> loadingPlugin, java.util.Set<String> containerStrings,
                             /* the jar's access transformer files */ List<String> accessTransformers,
                             /* the jars inside it that were read with it */ List<String> contained) {
        /** Is this mod made by the jar's loading plugin (its container class names the id in code), not by an {@code @Mod} class? */
        public boolean madeByPlugin(String modId) { return loadingPlugin.isPresent() && containerStrings.contains(modId); }

        public Optional<JsonObject> infoFor(String modId) {
            return mcmodInfo.stream().filter(o -> o.has("modid") && modId.equals(o.get("modid").getAsString())).findFirst();
        }
    }

    /** One entry of FML 1.12's dependency string, e.g. {@code required-after:ic2@[2.8,)}. */
    public record Dependency(String ordering, boolean required, String modId, String versionRange) {
        public static List<Dependency> parse(String s) {
            List<Dependency> out = new ArrayList<>();
            for (String part : s.split(";")) {
                part = part.trim();
                if (part.isEmpty()) continue;
                int colon = part.indexOf(':');
                if (colon < 0) continue;
                String kind = part.substring(0, colon);
                String target = part.substring(colon + 1);
                int at = target.indexOf('@');
                String id = at < 0 ? target : target.substring(0, at);
                String range = at < 0 ? "" : target.substring(at + 1);
                boolean required = kind.startsWith("required-");
                String ordering = kind.replace("required-", "");
                out.add(new Dependency(ordering, required, id, range));
            }
            return out;
        }
    }

    private LegacyModScanner() {}

    public static ScanResult scan(Path jar) throws IOException { return scan(jar, n -> true); }

    /** The jar and the jars inside it that its manifest names (ContainedDeps: Forge Multipart brings ChickenASM), as far as {@code contained} takes them. */
    public static ScanResult scan(Path jar, java.util.function.Predicate<String> contained) throws IOException {
        List<ModDeclaration> mods = new ArrayList<>();
        List<SidedProxyField> proxies = new ArrayList<>();
        List<EventBusSubscriber> subs = new ArrayList<>();
        List<JsonObject> info = new ArrayList<>();
        boolean signed = false;
        int classes = 0;
        java.util.Set<String> packages = new java.util.TreeSet<>();
        Map<String, List<String>> annotated = new java.util.TreeMap<>();
        List<CapabilityInjectMember> caps = new ArrayList<>();
        Map<String, List<AnnotatedMember>> members = new java.util.TreeMap<>();
        java.util.Set<String> containerStrings = new java.util.TreeSet<>();
        String plugin = null;
        List<String> accessFiles = new ArrayList<>(), inside = new ArrayList<>();
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (ZipEntry e : Collections.list(z.entries())) {
                String n = e.getName();
                if (n.startsWith("META-INF/") && (n.endsWith(".SF") || n.endsWith(".DSA") || n.endsWith(".RSA") || n.endsWith(".EC")))
                    signed = true;
                if (n.equals("mcmod.info")) info.addAll(parseMcmodInfo(z.getInputStream(e)));
                if (n.equals("META-INF/MANIFEST.MF")) try (InputStream in = z.getInputStream(e)) {
                    var manifest = new java.util.jar.Manifest(in).getMainAttributes();
                    plugin = manifest.getValue("FMLCorePlugin");
                    if (manifest.getValue("ContainedDeps") != null) for (String d : manifest.getValue("ContainedDeps").trim().split("\\s+")) {
                        ZipEntry dep = z.getEntry(d);
                        if (dep == null || !contained.test(d)) continue;
                        inside.add(d);
                        try (var zip = new java.util.zip.ZipInputStream(z.getInputStream(dep))) {
                            for (ZipEntry c; (c = zip.getNextEntry()) != null; ) {
                                if (!c.getName().endsWith(".class")) continue;
                                classes++;
                                packages.add(packageOf(c.getName()));
                                scanClass(zip.readAllBytes(), mods, proxies, subs, annotated, caps, members, containerStrings);
                            }
                        }
                    }
                    if (manifest.getValue("FMLAT") != null) for (String f : manifest.getValue("FMLAT").trim().split("\\s+")) {
                        ZipEntry at = z.getEntry("META-INF/" + f);
                        if (at != null) try (InputStream a = z.getInputStream(at)) { accessFiles.add(new String(a.readAllBytes(), StandardCharsets.UTF_8)); }
                    }
                }
                if (!n.endsWith(".class")) continue;
                classes++;
                packages.add(packageOf(n));
                try (InputStream in = z.getInputStream(e)) {
                    scanClass(in.readAllBytes(), mods, proxies, subs, annotated, caps, members, containerStrings);
                }
            }
        }
        // A mod that is a Scala object is two classes with the same @Mod: X (static forwarders) and X$ (the mod itself).
        var names = mods.stream().map(ModDeclaration::className).collect(java.util.stream.Collectors.toSet());
        mods.removeIf(m -> names.contains(m.className() + "$"));
        return new ScanResult(jar, List.copyOf(mods), List.copyOf(proxies), List.copyOf(subs), List.copyOf(info), signed, classes, java.util.Set.copyOf(packages), annotated, List.copyOf(caps), members, Optional.ofNullable(plugin), containerStrings, List.copyOf(accessFiles), List.copyOf(inside));
    }

    private static String packageOf(String file) {
        int slash = file.lastIndexOf('/');
        return slash < 0 ? "" : file.substring(0, slash).replace('/', '.');
    }

    /** mcmod.info is either a bare JSON array, or {"modListVersion":2,"modList":[...]}. */
    static List<JsonObject> parseMcmodInfo(InputStream in) {
        List<JsonObject> out = new ArrayList<>();
        try {
            JsonElement root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            JsonArray arr = root.isJsonArray() ? root.getAsJsonArray()
                    : root.isJsonObject() && root.getAsJsonObject().has("modList") ? root.getAsJsonObject().getAsJsonArray("modList")
                    : new JsonArray();
            for (JsonElement el : arr) if (el.isJsonObject()) out.add(el.getAsJsonObject());
        } catch (RuntimeException ex) {
            // FML 1.12 tolerated broken mcmod.info (it was optional metadata); so do we.
        }
        return out;
    }

    private static void scanClass(byte[] bytes, List<ModDeclaration> mods, List<SidedProxyField> proxies, List<EventBusSubscriber> subs,
                                  Map<String, List<String>> annotated, List<CapabilityInjectMember> caps,
                                  Map<String, List<AnnotatedMember>> members, java.util.Set<String> containerStrings) {
        ClassReader cr = new ClassReader(bytes);
        String cls = cr.getClassName();
        if (cr.getSuperName() != null && !cr.getSuperName().equals("java/lang/Object")) legacybridge.core.remap.LegacyRelocator.PARENTS.put(cls, cr.getSuperName());
        if ("net/minecraftforge/fml/common/DummyModContainer".equals(cr.getSuperName())) strings(cr, containerStrings);
        Map<String, Object> modValues = new LinkedHashMap<>();
        Map<String, Object> subValues = new LinkedHashMap<>();
        boolean[] isMod = {false}, isSub = {false};
        List<String> handlers = new ArrayList<>(), instances = new ArrayList<>();

        cr.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                annotated.computeIfAbsent(desc, k -> new ArrayList<>()).add(cls);
                if (MOD.equals(desc)) { isMod[0] = true; use(desc, null, modValues); return collector(modValues, false); }
                if (EVENT_BUS_SUBSCRIBER.equals(desc)) { isSub[0] = true; use(desc, null, subValues); return collector(subValues, false); }
                return use(desc, null, new HashMap<>());
            }
            private AnnotationVisitor use(String desc, String member, Map<String, Object> values) {
                members.computeIfAbsent(desc, k -> new ArrayList<>()).add(new AnnotatedMember(cls, member, values));
                return collector(values, true);
            }
            @Override public FieldVisitor visitField(int access, String name, String fdesc, String sig, Object value) {
                return new FieldVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (INSTANCE.equals(desc)) instances.add(name);
                        if (CAPABILITY_INJECT.equals(desc)) caps.add(new CapabilityInjectMember(cls, name, false));
                        if (SIDED_PROXY.equals(desc)) {
                            Map<String, Object> v = new HashMap<>();
                            use(desc, name, v);
                            return new AnnotationVisitor(Opcodes.ASM9, collector(v, false)) {
                                @Override public void visitEnd() {
                                    proxies.add(new SidedProxyField(cls, name, fdesc, (String) v.get("clientSide"),
                                            (String) v.get("serverSide"), (String) v.get("modId")));
                                }
                            };
                        }
                        return use(desc, name, new HashMap<>());
                    }
                };
            }
            @Override public MethodVisitor visitMethod(int access, String name, String mdesc, String sig, String[] ex) {
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (EVENT_HANDLER.equals(desc)) handlers.add(name + mdesc);
                        if (CAPABILITY_INJECT.equals(desc)) caps.add(new CapabilityInjectMember(cls, name, true));
                        return use(desc, name + mdesc, new HashMap<>()); // FML: a method by name and descriptor
                    }
                };
            }
        }, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES | ClassReader.SKIP_DEBUG);

        if (isMod[0]) mods.add(new ModDeclaration(cls, Collections.unmodifiableMap(modValues), List.copyOf(handlers), List.copyOf(instances)));
        if (isSub[0]) {
            @SuppressWarnings("unchecked")
            List<Object> sides = (List<Object>) subValues.getOrDefault("value", List.of());
            subs.add(new EventBusSubscriber(cls, (String) subValues.get("modid"), sides.stream().map(String::valueOf).toList()));
        }
    }

    /** Every string constant of a class. */
    private static void strings(ClassReader cr, java.util.Set<String> into) {
        char[] buf = new char[cr.getMaxStringLength()];
        for (int i = 1; i < cr.getItemCount(); i++) {
            int at = cr.getItem(i);
            if (at > 0 && cr.readByte(at - 1) == 8) into.add(cr.readUTF8(at, buf)); // 8 = CONSTANT_String
        }
    }

    /** Collects annotation values: primitives/strings as-is, enums as constant name, classes as internal name (or as they are: types), arrays as lists. */
    private static AnnotationVisitor collector(Map<String, Object> into, boolean types) {
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override public void visit(String name, Object value) {
                into.put(name, !types && value instanceof Type t ? t.getInternalName() : value);
            }
            @Override public void visitEnum(String name, String desc, String value) { into.put(name, value); }
            @Override public AnnotationVisitor visitArray(String name) {
                List<Object> list = new ArrayList<>();
                into.put(name, list);
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override public void visit(String n, Object value) { list.add(!types && value instanceof Type t ? t.getInternalName() : value); }
                    @Override public void visitEnum(String n, String desc, String value) { list.add(value); }
                };
            }
        };
    }
}
