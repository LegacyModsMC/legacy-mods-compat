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
                             Map<String, List<String>> classAnnotations, List<CapabilityInjectMember> capabilityInjects) {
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

    public static ScanResult scan(Path jar) throws IOException {
        List<ModDeclaration> mods = new ArrayList<>();
        List<SidedProxyField> proxies = new ArrayList<>();
        List<EventBusSubscriber> subs = new ArrayList<>();
        List<JsonObject> info = new ArrayList<>();
        boolean signed = false;
        int classes = 0;
        java.util.Set<String> packages = new java.util.TreeSet<>();
        Map<String, List<String>> annotated = new java.util.TreeMap<>();
        List<CapabilityInjectMember> caps = new ArrayList<>();
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (ZipEntry e : Collections.list(z.entries())) {
                String n = e.getName();
                if (n.startsWith("META-INF/") && (n.endsWith(".SF") || n.endsWith(".DSA") || n.endsWith(".RSA") || n.endsWith(".EC")))
                    signed = true;
                if (n.equals("mcmod.info")) info.addAll(parseMcmodInfo(z.getInputStream(e)));
                if (!n.endsWith(".class")) continue;
                classes++;
                int slash = n.lastIndexOf('/');
                packages.add(slash < 0 ? "" : n.substring(0, slash).replace('/', '.'));
                try (InputStream in = z.getInputStream(e)) {
                    scanClass(in.readAllBytes(), mods, proxies, subs, annotated, caps);
                }
            }
        }
        return new ScanResult(jar, List.copyOf(mods), List.copyOf(proxies), List.copyOf(subs), List.copyOf(info), signed, classes, java.util.Set.copyOf(packages), annotated, List.copyOf(caps));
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
                                  Map<String, List<String>> annotated, List<CapabilityInjectMember> caps) {
        ClassReader cr = new ClassReader(bytes);
        String cls = cr.getClassName();
        Map<String, Object> modValues = new LinkedHashMap<>();
        Map<String, Object> subValues = new LinkedHashMap<>();
        boolean[] isMod = {false}, isSub = {false};
        List<String> handlers = new ArrayList<>(), instances = new ArrayList<>();

        cr.accept(new ClassVisitor(Opcodes.ASM9) {
            @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                annotated.computeIfAbsent(desc, k -> new ArrayList<>()).add(cls);
                if (MOD.equals(desc)) { isMod[0] = true; return collector(modValues); }
                if (EVENT_BUS_SUBSCRIBER.equals(desc)) { isSub[0] = true; return collector(subValues); }
                return null;
            }
            @Override public FieldVisitor visitField(int access, String name, String fdesc, String sig, Object value) {
                return new FieldVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (INSTANCE.equals(desc)) instances.add(name);
                        if (CAPABILITY_INJECT.equals(desc)) caps.add(new CapabilityInjectMember(cls, name, false));
                        if (SIDED_PROXY.equals(desc)) {
                            Map<String, Object> v = new HashMap<>();
                            return new AnnotationVisitor(Opcodes.ASM9, collector(v)) {
                                @Override public void visitEnd() {
                                    proxies.add(new SidedProxyField(cls, name, fdesc, (String) v.get("clientSide"),
                                            (String) v.get("serverSide"), (String) v.get("modId")));
                                }
                            };
                        }
                        return null;
                    }
                };
            }
            @Override public MethodVisitor visitMethod(int access, String name, String mdesc, String sig, String[] ex) {
                return new MethodVisitor(Opcodes.ASM9) {
                    @Override public AnnotationVisitor visitAnnotation(String desc, boolean visible) {
                        if (EVENT_HANDLER.equals(desc)) handlers.add(name + mdesc);
                        if (CAPABILITY_INJECT.equals(desc)) caps.add(new CapabilityInjectMember(cls, name, true));
                        return null;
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

    /** Collects annotation values: primitives/strings as-is, enums as constant name, classes as internal name, arrays as lists. */
    private static AnnotationVisitor collector(Map<String, Object> into) {
        return new AnnotationVisitor(Opcodes.ASM9) {
            @Override public void visit(String name, Object value) {
                into.put(name, value instanceof Type t ? t.getInternalName() : value);
            }
            @Override public void visitEnum(String name, String desc, String value) { into.put(name, value); }
            @Override public AnnotationVisitor visitArray(String name) {
                List<Object> list = new ArrayList<>();
                into.put(name, list);
                return new AnnotationVisitor(Opcodes.ASM9) {
                    @Override public void visit(String n, Object value) { list.add(value instanceof Type t ? t.getInternalName() : value); }
                    @Override public void visitEnum(String n, String desc, String value) { list.add(value); }
                };
            }
        };
    }
}
