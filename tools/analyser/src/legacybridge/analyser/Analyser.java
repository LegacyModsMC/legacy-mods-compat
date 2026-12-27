package legacybridge.analyser;

import java.io.*;
import java.lang.classfile.*;
import java.lang.classfile.attribute.*;
import java.lang.classfile.constantpool.*;
import java.lang.classfile.instruction.*;
import java.lang.reflect.AccessFlag;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.function.Consumer;
import java.util.jar.JarFile;
import java.util.jar.Manifest;
import java.util.regex.*;
import java.util.stream.*;
import java.util.zip.*;

/**
 * Phase 0 static analyser for Legacy Mods Compat.
 *
 * Walks the 1.12.2 mod jars and records every reference from mod bytecode to code
 * outside the target mods (Minecraft, Forge, libraries, JDK). Each reference is
 * attributed to the external class that really declares the member, by walking a
 * reference class graph built from the vanilla 1.12.2 client jar (remapped to
 * MCP class names and SRG member names via joined.tsrg) and the Forge universal jar.
 *
 * Usage:
 *   java tools/analyser/src/legacybridge/analyser/Analyser.java \
 *       --mods <dir with mod jars> --cache .cache --rules tools/analyser/rules.tsv \
 *       --out out/analysis --report reports/phase0
 *
 * Requires JDK 24+ (java.lang.classfile). Run with the source launcher; no build needed.
 *
 * Output split: --out (git-ignored) gets full detail incl. MCP names and per-call-site
 * locations; --report (committed) gets aggregates with SRG names only (see LICENSING.md).
 */
public final class Analyser {

    // ---------------------------------------------------------------- model

    /** A class in the reference world (vanilla/Forge) or in a mod jar. */
    record ClassInfo(String name, String superName, List<String> interfaces,
                     Set<String> fields, Set<String> methods /* name+desc */,
                     boolean isInterface, String origin) {}

    enum Kind { METHOD, FIELD, OVERRIDE, TYPE }

    /** Key of a distinct external API element. For TYPE, name/desc are empty. */
    record ApiKey(Kind kind, String owner, String name, String desc) implements Comparable<ApiKey> {
        String display() {
            return switch (kind) {
                case TYPE -> owner;
                case FIELD -> owner + "." + name;
                default -> owner + "." + name + desc;
            };
        }
        public int compareTo(ApiKey o) { return display().compareTo(o.display()) != 0 ? display().compareTo(o.display()) : kind.compareTo(o.kind); }
    }

    static final class Usage {
        final Map<String, Integer> sitesByJar = new TreeMap<>();
        int clientOnlySites;
        int total;
        boolean unresolved;           // member not found in reference world (Forge patch / unknown)
        final Set<String> viaOwners = new TreeSet<>(); // owner as written in bytecode, if different
        void add(String jar, boolean client) { sitesByJar.merge(jar, 1, Integer::sum); total++; if (client) clientOnlySites++; }
    }

    record Finding(String jar, String category, String location, String detail) {}

    record Rule(String pattern, String category, String area, String note) {}

    // ---------------------------------------------------------------- state

    final Map<String, ClassInfo> world = new HashMap<>();     // vanilla + forge
    final Map<String, ClassInfo> mods = new HashMap<>();      // all target jars
    final Map<String, String> classJar = new HashMap<>();     // mod class -> jar short name
    final Map<String, String> srgToMcp = new HashMap<>();
    final Map<String, String> notchToMcp = new HashMap<>(); // vanilla class names
    final Map<ApiKey, Usage> usage = new TreeMap<>();
    final List<Finding> findings = new ArrayList<>();
    final List<Rule> rules = new ArrayList<>();
    final Map<String, Map<String, Integer>> interModRefs = new TreeMap<>(); // jar -> otherJar -> sites
    final Map<String, List<String>> modAnnotations = new TreeMap<>();        // jar -> @Mod descriptions
    final Map<String, int[]> jarStats = new TreeMap<>();                     // jar -> {classes, methods, codeBytes}

    static final Pattern SRG = Pattern.compile("^(func|field)_\\d+_[a-zA-Z]+_?$");
    static final Pattern DESC_CLASS = Pattern.compile("L([^;<]+);");

    // ---------------------------------------------------------------- main

    public static void main(String[] args) throws Exception {
        Map<String, String> a = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) a.put(args[i], args[i + 1]);
        Path modsDir = Path.of(a.getOrDefault("--mods", "."));
        Path cache = Path.of(a.getOrDefault("--cache", ".cache"));
        Path rulesFile = Path.of(a.getOrDefault("--rules", "tools/analyser/rules.tsv"));
        Path out = Path.of(a.getOrDefault("--out", "out/analysis"));
        Path report = Path.of(a.getOrDefault("--report", "reports/phase0"));

        Analyser an = new Analyser();
        an.loadRules(rulesFile);
        an.loadMcpNames(cache.resolve("mcp"));
        Path patched = cache.resolve("mc-1.12.2-forge-patched.jar");
        if (Files.exists(patched)) {
            // Forge-patched vanilla (tools/forgepatch): includes every member Forge patched in, already in MCP/SRG names.
            an.loadTsrgClassNames(cache.resolve("config/joined.tsrg"));
            an.loadPlainJar(patched, an.world, "vanilla", null);
        } else {
            System.err.println("warning: " + patched + " missing (run ./gradlew :tools:forgepatch:run); Forge-patched members will be unresolved");
            an.loadVanilla(cache.resolve("mc-1.12.2-client.jar"), cache.resolve("config/joined.tsrg"));
        }
        an.loadPlainJar(cache.resolve("forge-universal.jar"), an.world, "forge", null);
        System.err.printf("reference world: %d classes%n", an.world.size());

        List<Path> jars;
        try (var s = Files.list(modsDir)) {
            jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList();
        }
        for (Path j : jars) an.loadPlainJar(j, an.mods, "mod", shortName(j));
        System.err.printf("mod classes: %d from %d jars%n", an.mods.size(), jars.size());
        for (Path j : jars) an.analyseJar(j, shortName(j));
        an.detectOverrides();

        Files.createDirectories(out);
        Files.createDirectories(report);
        an.writeOutputs(out, report, jars.stream().map(Analyser::shortName).toList());
    }

    static String shortName(Path jar) {
        String n = jar.getFileName().toString().toLowerCase(Locale.ROOT);
        if (n.contains("industrialcraft")) return "ic2";
        if (n.contains("compactsolars")) return "compactsolars";
        if (n.contains("gravitation") || n.contains("gravisuite")) return "gravisuite";
        return n.replace(".jar", "");
    }

    // ---------------------------------------------------------------- loading

    void loadRules(Path f) throws IOException {
        for (String line : Files.readAllLines(f)) {
            if (line.isBlank() || line.startsWith("#")) continue;
            String[] p = line.split("\t", -1);
            if (p.length < 3) throw new IllegalArgumentException("bad rule line: " + line);
            rules.add(new Rule(p[0].trim(), p[1].trim(), p[2].trim(), p.length > 3 ? p[3].trim() : ""));
        }
    }

    void loadMcpNames(Path dir) throws IOException {
        for (String f : List.of("methods.csv", "fields.csv")) {
            Path p = dir.resolve(f);
            if (!Files.exists(p)) { System.err.println("warning: no " + p + ", reports will lack MCP names"); continue; }
            try (var lines = Files.lines(p)) {
                lines.skip(1).forEach(l -> {
                    String[] c = l.split(",", 3);
                    if (c.length >= 2) srgToMcp.put(c[0], c[1]);
                });
            }
        }
    }

    /** Only the notch -> MCP class-name table (needed to read the Forge universal jar). */
    void loadTsrgClassNames(Path tsrg) throws IOException {
        for (String line : Files.readAllLines(tsrg)) {
            if (line.isBlank() || line.startsWith("\t")) continue;
            String[] p = line.split(" ");
            notchToMcp.put(p[0], p[1]);
        }
    }

    /** Load vanilla client jar, remapping notch -> MCP class names and SRG member names. */
    void loadVanilla(Path jar, Path tsrg) throws IOException {
        Map<String, String> cls = notchToMcp;
        Map<String, Map<String, String>> flds = new HashMap<>();   // notchClass -> notchField -> srg
        Map<String, Map<String, String>> mths = new HashMap<>();   // notchClass -> notchName+notchDesc -> srg
        String cur = null;
        for (String line : Files.readAllLines(tsrg)) {
            if (line.isBlank()) continue;
            if (!line.startsWith("\t")) {
                String[] p = line.split(" ");
                cur = p[0];
                cls.put(p[0], p[1]);
            } else {
                String[] p = line.trim().split(" ");
                if (p.length == 2) flds.computeIfAbsent(cur, k -> new HashMap<>()).put(p[0], p[1]);
                else mths.computeIfAbsent(cur, k -> new HashMap<>()).put(p[0] + p[1], p[2]);
            }
        }
        java.util.function.UnaryOperator<String> mapCls = n -> cls.getOrDefault(n, n);
        java.util.function.UnaryOperator<String> mapDesc = d -> {
            Matcher m = DESC_CLASS.matcher(d);
            StringBuilder sb = new StringBuilder();
            while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement("L" + mapCls.apply(m.group(1)) + ";"));
            m.appendTail(sb);
            return sb.toString();
        };
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (var e : Collections.list(z.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                ClassModel cm = ClassFile.of().parse(z.getInputStream(e).readAllBytes());
                String notch = cm.thisClass().asInternalName();
                String name = mapCls.apply(notch);
                Set<String> fs = new HashSet<>(), ms = new HashSet<>();
                for (FieldModel f : cm.fields()) {
                    String fn = f.fieldName().stringValue();
                    fs.add(flds.getOrDefault(notch, Map.of()).getOrDefault(fn, fn));
                }
                for (MethodModel m : cm.methods()) {
                    String mn = m.methodName().stringValue(), md = m.methodType().stringValue();
                    String srg = mths.getOrDefault(notch, Map.of()).getOrDefault(mn + md, mn);
                    ms.add(srg + mapDesc.apply(md));
                }
                world.put(name, new ClassInfo(name,
                        cm.superclass().map(c -> mapCls.apply(c.asInternalName())).orElse(null),
                        cm.interfaces().stream().map(c -> mapCls.apply(c.asInternalName())).toList(),
                        fs, ms, cm.flags().has(AccessFlag.INTERFACE), "vanilla"));
            }
        }
    }

    void loadPlainJar(Path jar, Map<String, ClassInfo> into, String origin, String jarShort) throws IOException {
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (var e : Collections.list(z.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                ClassModel cm = ClassFile.of().parse(z.getInputStream(e).readAllBytes());
                String name = cm.thisClass().asInternalName();
                Set<String> fs = cm.fields().stream().map(f -> f.fieldName().stringValue()).collect(Collectors.toSet());
                Set<String> ms = cm.methods().stream().map(m -> m.methodName().stringValue() + remapDesc(m.methodType().stringValue())).collect(Collectors.toSet());
                into.put(name, new ClassInfo(name, cm.superclass().map(c -> remapClass(c.asInternalName())).orElse(null),
                        cm.interfaces().stream().map(c -> remapClass(c.asInternalName())).toList(), fs, ms,
                        cm.flags().has(AccessFlag.INTERFACE), origin));
                if (jarShort != null) classJar.put(name, jarShort);
            }
        }
    }

    /** Identity for mod jars (already MCP class names); maps notch names found in the Forge jar. */
    String remapClass(String n) { return notchToMcp.getOrDefault(n, n); }

    String remapDesc(String d) {
        if (notchToMcp.isEmpty()) return d;
        Matcher m = DESC_CLASS.matcher(d);
        StringBuilder sb = new StringBuilder();
        while (m.find()) m.appendReplacement(sb, Matcher.quoteReplacement("L" + remapClass(m.group(1)) + ";"));
        m.appendTail(sb);
        return sb.toString();
    }

    // ---------------------------------------------------------------- resolution

    static boolean isJdk(String c) {
        return c.startsWith("java/") || c.startsWith("javax/") || c.startsWith("jdk/") || c.startsWith("sun/") || c.startsWith("com/sun/");
    }

    static String elementType(String internalOrArray) {
        String s = internalOrArray;
        while (s.startsWith("[")) s = s.substring(1);
        if (s.startsWith("L") && s.endsWith(";")) s = s.substring(1, s.length() - 1);
        return s.length() == 1 ? null : s; // primitive
    }

    record Resolved(String owner, boolean internal, boolean unresolved) {}

    final Map<String, Optional<ClassInfo>> jdk = new HashMap<>();

    /** Read a JDK class's members from the running JDK so we don't misattribute Forge-patched members to Object. */
    ClassInfo jdkClass(String name) {
        return jdk.computeIfAbsent(name, n -> {
            try (InputStream in = ClassLoader.getSystemResourceAsStream(n + ".class")) {
                if (in == null) return Optional.empty();
                ClassModel cm = ClassFile.of().parse(in.readAllBytes());
                return Optional.of(new ClassInfo(n, cm.superclass().map(ClassEntry::asInternalName).orElse(null),
                        cm.interfaces().stream().map(ClassEntry::asInternalName).toList(),
                        cm.fields().stream().map(f -> f.fieldName().stringValue()).collect(Collectors.toSet()),
                        cm.methods().stream().map(m -> m.methodName().stringValue() + m.methodType().stringValue()).collect(Collectors.toSet()),
                        cm.flags().has(AccessFlag.INTERFACE), "jdk"));
            } catch (IOException e) { return Optional.empty(); }
        }).orElse(null);
    }

    /**
     * Find the class that declares a member, walking supers (class first, then interfaces).
     * If the walk leaves the known world (library/JDK class), attribute to that class.
     * If never found, attribute to the first external class seen and flag unresolved.
     */
    Resolved resolve(String owner, String name, String desc, boolean field) {
        String member = field ? name : name + desc;
        Deque<String> q = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        q.add(owner);
        String firstExternal = null;
        while (!q.isEmpty()) {
            String c = q.poll();
            if (c == null || !seen.add(c)) continue;
            ClassInfo ci = mods.get(c);
            boolean internal = ci != null;
            if (ci == null) ci = world.get(c);
            if (ci == null && isJdk(c)) ci = jdkClass(c);
            if (ci == null) {
                // Library / unknown class: we can't see its members, so attribute here.
                // An unknown net.minecraft* class (e.g. launchwrapper) is flagged unresolved.
                return new Resolved(c, false, c.startsWith("net/minecraft"));
            }
            // Object is every interface's nominal super; never use it as the fallback owner.
            if (!internal && firstExternal == null && !c.equals("java/lang/Object")) firstExternal = c;
            if ((field ? ci.fields() : ci.methods()).contains(member)) return new Resolved(c, internal, false);
            if (ci.superName() != null) q.add(ci.superName());
            q.addAll(ci.interfaces());
        }
        // Not found anywhere and no external class on the path except Object: a call through a mod
        // interface to a Forge-patched member. Attribute to the owner as written, flagged unresolved.
        if (firstExternal == null) return new Resolved(owner, false, true);
        return new Resolved(firstExternal, false, true);
    }

    // ---------------------------------------------------------------- analysis

    /** Per-class analysis context. */
    final class Ctx {
        final String jar, cls;
        String method = "<class>";
        boolean client;
        Ctx(String jar, String cls) { this.jar = jar; this.cls = cls; }
        String loc() { return cls + "#" + method; }
    }

    void recordType(Ctx ctx, String typeName) {
        String t = elementType(typeName);
        if (t == null) return;
        if (mods.containsKey(t)) { noteInterMod(ctx, t); return; }
        usage.computeIfAbsent(new ApiKey(Kind.TYPE, t, "", ""), k -> new Usage()).add(ctx.jar, ctx.client);
    }

    void recordDescTypes(Ctx ctx, String desc) {
        Matcher m = DESC_CLASS.matcher(desc);
        while (m.find()) recordType(ctx, m.group(1));
    }

    void noteInterMod(Ctx ctx, String target) {
        String tj = classJar.get(target);
        if (tj != null && !tj.equals(ctx.jar))
            interModRefs.computeIfAbsent(ctx.jar, k -> new TreeMap<>()).merge(tj, 1, Integer::sum);
    }

    void recordMember(Ctx ctx, String owner, String name, String desc, boolean field) {
        String o = elementType(owner);
        if (o == null) o = "java/lang/Object"; // array methods (clone etc.)
        Resolved r = resolve(o, name, desc, field);
        if (r.internal()) { noteInterMod(ctx, r.owner()); return; }
        ApiKey k = new ApiKey(field ? Kind.FIELD : Kind.METHOD, r.owner(), name, field ? "" : desc);
        Usage u = usage.computeIfAbsent(k, x -> new Usage());
        u.add(ctx.jar, ctx.client);
        if (r.unresolved()) u.unresolved = true;
        if (!o.equals(r.owner())) u.viaOwners.add(o);
        // the owner class itself is a type dependency as well
        recordType(ctx, r.owner());
    }

    static final Set<String> REFLECT_OWNERS = Set.of(
            "java/lang/Class", "java/lang/reflect/Field", "java/lang/reflect/Method",
            "java/lang/reflect/Constructor", "java/lang/reflect/AccessibleObject",
            "java/lang/invoke/MethodHandles$Lookup", "java/lang/invoke/MethodHandles",
            "net/minecraftforge/fml/relauncher/ReflectionHelper",
            "net/minecraftforge/fml/common/ObfuscationReflectionHelper", "sun/misc/Unsafe");
    static final Set<String> REFLECT_NAMES_CLASS = Set.of("forName", "getDeclaredField", "getDeclaredMethod",
            "getField", "getMethod", "getDeclaredFields", "getDeclaredMethods", "getDeclaredConstructor",
            "getDeclaredConstructors", "getConstructor", "newInstance");

    void analyseJar(Path jarPath, String jar) throws IOException {
        int[] stats = jarStats.computeIfAbsent(jar, k -> new int[3]);
        try (JarFile z = new JarFile(jarPath.toFile(), false)) {
            Manifest mf = z.getManifest();
            if (mf != null) for (var k : List.of("FMLCorePlugin", "FMLCorePluginContainsFMLMod", "FMLAT", "TweakClass", "MixinConfigs"))
                if (mf.getMainAttributes().getValue(k) != null)
                    findings.add(new Finding(jar, "coremod", "MANIFEST.MF", k + ": " + mf.getMainAttributes().getValue(k)));
            for (var e : Collections.list(z.entries())) {
                String n = e.getName();
                if (n.endsWith("_at.cfg") || (n.startsWith("mixins.") && n.endsWith(".json")) || n.endsWith(".mixins.json"))
                    findings.add(new Finding(jar, "coremod", n, "access transformer / mixin config file"));
                if (!n.endsWith(".class")) continue;
                ClassModel cm = ClassFile.of().parse(z.getInputStream(e).readAllBytes());
                stats[0]++;
                analyseClass(cm, new Ctx(jar, cm.thisClass().asInternalName()), stats);
            }
        }
    }

    void analyseClass(ClassModel cm, Ctx ctx, int[] stats) {
        boolean classClient = sideOnlyClient(cm.findAttribute(Attributes.runtimeVisibleAnnotations()).map(RuntimeVisibleAnnotationsAttribute::annotations).orElse(List.of()));
        ctx.client = classClient;
        cm.superclass().ifPresent(s -> recordType(ctx, s.asInternalName()));
        cm.interfaces().forEach(i -> recordType(ctx, i.asInternalName()));
        for (ClassEntry i : cm.interfaces()) {
            String in = i.asInternalName();
            if (in.equals("net/minecraftforge/fml/relauncher/IFMLLoadingPlugin") || in.equals("net/minecraft/launchwrapper/IClassTransformer") || in.equals("net/minecraft/launchwrapper/ITweaker"))
                findings.add(new Finding(ctx.jar, "coremod", ctx.cls, "implements " + in));
        }
        annotations(ctx, cm.findAttribute(Attributes.runtimeVisibleAnnotations()).map(RuntimeVisibleAnnotationsAttribute::annotations).orElse(List.of()), true);
        annotations(ctx, cm.findAttribute(Attributes.runtimeInvisibleAnnotations()).map(RuntimeInvisibleAnnotationsAttribute::annotations).orElse(List.of()), true);

        for (FieldModel f : cm.fields()) {
            ctx.method = "<field " + f.fieldName().stringValue() + ">";
            ctx.client = classClient || sideOnlyClient(f.findAttribute(Attributes.runtimeVisibleAnnotations()).map(RuntimeVisibleAnnotationsAttribute::annotations).orElse(List.of()));
            recordDescTypes(ctx, f.fieldType().stringValue());
            annotations(ctx, f.findAttribute(Attributes.runtimeVisibleAnnotations()).map(RuntimeVisibleAnnotationsAttribute::annotations).orElse(List.of()), false);
        }
        for (MethodModel m : cm.methods()) {
            stats[1]++;
            ctx.method = m.methodName().stringValue() + m.methodType().stringValue();
            List<Annotation> va = m.findAttribute(Attributes.runtimeVisibleAnnotations()).map(RuntimeVisibleAnnotationsAttribute::annotations).orElse(List.of());
            ctx.client = classClient || sideOnlyClient(va);
            recordDescTypes(ctx, m.methodType().stringValue());
            annotations(ctx, va, false);
            m.findAttribute(Attributes.exceptions()).ifPresent(ex -> ex.exceptions().forEach(c -> recordType(ctx, c.asInternalName())));
            m.code().ifPresent(code -> analyseCode(ctx, code, stats));
        }
        ctx.method = "<class>";
        ctx.client = classClient;
    }

    static boolean sideOnlyClient(List<Annotation> anns) {
        for (Annotation a : anns) {
            String t = a.className().stringValue();
            if (t.equals("Lnet/minecraftforge/fml/relauncher/SideOnly;"))
                for (AnnotationElement el : a.elements())
                    if (el.value() instanceof AnnotationValue.OfEnum en && en.constantName().stringValue().equals("CLIENT")) return true;
        }
        return false;
    }

    void annotations(Ctx ctx, List<Annotation> anns, boolean classLevel) {
        for (Annotation a : anns) {
            String t = a.className().stringValue();
            recordType(ctx, t.substring(1, t.length() - 1));
            if (classLevel && t.equals("Lnet/minecraftforge/fml/common/Mod;")) {
                StringBuilder sb = new StringBuilder(ctx.cls + " @Mod(");
                for (AnnotationElement el : a.elements()) sb.append(el.name().stringValue()).append('=').append(annValue(el.value())).append(", ");
                modAnnotations.computeIfAbsent(ctx.jar, k -> new ArrayList<>()).add(sb.append(')').toString());
            }
            if (t.startsWith("Lorg/spongepowered/asm/mixin/"))
                findings.add(new Finding(ctx.jar, "mixin", ctx.loc(), t));
            for (AnnotationElement el : a.elements()) annotationValueTypes(ctx, el.value());
        }
    }

    void annotationValueTypes(Ctx ctx, AnnotationValue v) {
        switch (v) {
            case AnnotationValue.OfClass c -> recordDescTypes(ctx, c.className().stringValue());
            case AnnotationValue.OfEnum e -> recordDescTypes(ctx, e.className().stringValue());
            case AnnotationValue.OfArray arr -> arr.values().forEach(x -> annotationValueTypes(ctx, x));
            case AnnotationValue.OfAnnotation an -> recordDescTypes(ctx, an.annotation().className().stringValue());
            default -> {}
        }
    }

    static String annValue(AnnotationValue v) {
        return switch (v) {
            case AnnotationValue.OfString s -> '"' + s.stringValue() + '"';
            case AnnotationValue.OfEnum e -> e.constantName().stringValue();
            case AnnotationValue.OfArray arr -> arr.values().stream().map(Analyser::annValue).collect(Collectors.joining(",", "[", "]"));
            case AnnotationValue.OfClass c -> c.className().stringValue();
            case AnnotationValue.OfBoolean b -> String.valueOf(b.booleanValue());
            case AnnotationValue.OfInt i -> String.valueOf(i.intValue());
            default -> String.valueOf(v);
        };
    }

    void analyseCode(Ctx ctx, CodeModel code, int[] stats) {
        Deque<String> recentStrings = new ArrayDeque<>();
        Deque<String> recentClasses = new ArrayDeque<>();
        for (CodeElement el : code) {
            switch (el) {
                case InvokeInstruction ii -> {
                    stats[2]++;
                    String owner = ii.owner().asInternalName(), name = ii.name().stringValue(), desc = ii.type().stringValue();
                    recordMember(ctx, owner, name, desc, false);
                    recordDescTypes(ctx, desc);
                    checkReflection(ctx, owner, name, desc, recentStrings, recentClasses);
                }
                case FieldInstruction fi -> {
                    stats[2]++;
                    recordMember(ctx, fi.owner().asInternalName(), fi.name().stringValue(), fi.type().stringValue(), true);
                    recordDescTypes(ctx, fi.type().stringValue());
                }
                case NewObjectInstruction no -> recordType(ctx, no.className().asInternalName());
                case TypeCheckInstruction tc -> recordType(ctx, tc.type().asInternalName());
                case NewReferenceArrayInstruction na -> recordType(ctx, na.componentType().asInternalName());
                case NewMultiArrayInstruction nm -> recordType(ctx, nm.arrayType().asInternalName());
                case ConstantInstruction.LoadConstantInstruction lc -> {
                    switch (lc.constantEntry()) {
                        case StringEntry s -> {
                            String v = s.stringValue();
                            push(recentStrings, v);
                            if (SRG.matcher(v).matches())
                                findings.add(new Finding(ctx.jar, "srg-string", ctx.loc(), v + " (" + srgToMcp.getOrDefault(v, "?") + ")"));
                        }
                        case ClassEntry c -> { push(recentClasses, c.asInternalName()); recordType(ctx, c.asInternalName()); }
                        case MethodHandleEntry mh -> handle(ctx, mh);
                        default -> {}
                    }
                }
                case InvokeDynamicInstruction id -> {
                    recordDescTypes(ctx, id.typeSymbol().descriptorString());
                    BootstrapMethodEntry bsm = id.invokedynamic().bootstrap();
                    handle(ctx, bsm.bootstrapMethod());
                    for (LoadableConstantEntry arg : bsm.arguments()) {
                        if (arg instanceof MethodHandleEntry mh) handle(ctx, mh);
                        else if (arg instanceof MethodTypeEntry mt) recordDescTypes(ctx, mt.descriptor().stringValue());
                    }
                }
                case ExceptionCatch ec -> ec.catchType().ifPresent(c -> recordType(ctx, c.asInternalName()));
                default -> {}
            }
        }
    }

    void handle(Ctx ctx, MethodHandleEntry mh) {
        MemberRefEntry ref = mh.reference();
        boolean field = ref instanceof FieldRefEntry;
        recordMember(ctx, ref.owner().asInternalName(), ref.name().stringValue(), ref.type().stringValue(), field);
        recordDescTypes(ctx, ref.type().stringValue());
    }

    static void push(Deque<String> d, String v) { d.addLast(v); if (d.size() > 4) d.removeFirst(); }

    void checkReflection(Ctx ctx, String owner, String name, String desc, Deque<String> strs, Deque<String> classes) {
        boolean hit = switch (owner) {
            case "java/lang/Class" -> REFLECT_NAMES_CLASS.contains(name);
            case "java/lang/reflect/Field", "java/lang/reflect/Method", "java/lang/reflect/Constructor", "java/lang/reflect/AccessibleObject" ->
                    name.equals("setAccessible") || name.equals("invoke") || name.equals("newInstance") || name.startsWith("set") && owner.endsWith("Field");
            default -> REFLECT_OWNERS.contains(owner);
        };
        if (!hit) return;
        String target = "strings=" + strs + " classes=" + classes;
        boolean vanilla = strs.stream().anyMatch(s -> SRG.matcher(s).matches() || s.startsWith("net.minecraft"))
                || classes.stream().anyMatch(c -> c.startsWith("net/minecraft"));
        findings.add(new Finding(ctx.jar, vanilla ? "reflection-vanilla" : "reflection", ctx.loc(),
                owner.substring(owner.lastIndexOf('/') + 1) + "." + name + "  " + target));
    }

    /** Mod methods that override an external (vanilla/Forge/lib) method: callbacks the engine must make into mod code. */
    void detectOverrides() {
        for (ClassInfo ci : mods.values()) {
            if (!"mod".equals(ci.origin())) continue;
            String jar = classJar.get(ci.name());
            for (String m : ci.methods()) {
                if (m.startsWith("<")) continue;
                int p = m.indexOf('(');
                String name = m.substring(0, p), desc = m.substring(p);
                String declaring = findExternalDeclarer(ci, m);
                if (declaring == null || isJdk(declaring) && declaring.equals("java/lang/Object")) continue;
                ApiKey k = new ApiKey(Kind.OVERRIDE, declaring, name, desc);
                usage.computeIfAbsent(k, x -> new Usage()).add(jar, false);
            }
        }
    }

    String findExternalDeclarer(ClassInfo start, String member) {
        Deque<String> q = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        if (start.superName() != null) q.add(start.superName());
        q.addAll(start.interfaces());
        while (!q.isEmpty()) {
            String c = q.poll();
            if (!seen.add(c)) continue;
            ClassInfo ci = mods.get(c);
            if (ci == null) {
                ci = world.get(c);
                if (ci == null) {
                    // library/JDK supertype: we can't see its members, only count well-known JDK-ish interfaces conservatively
                    continue;
                }
                if (ci.methods().contains(member)) return c;
            }
            if (ci.superName() != null) q.add(ci.superName());
            q.addAll(ci.interfaces());
        }
        return null;
    }

    // ---------------------------------------------------------------- classification

    Rule classify(ApiKey k) {
        String owner = k.owner();
        String mcp = k.kind() == Kind.TYPE ? "" : srgToMcp.getOrDefault(k.name(), k.name());
        Rule best = null;
        int bestLen = -1;
        for (Rule r : rules) {
            String p = r.pattern();
            boolean match;
            int len;
            if (p.contains("#")) { // member rule: Owner#name, name may be srg or mcp
                String po = p.substring(0, p.indexOf('#')), pn = p.substring(p.indexOf('#') + 1);
                match = k.kind() != Kind.TYPE && (po.equals(owner) || po.equals("*")) && (pn.equals(k.name()) || pn.equals(mcp));
                len = 10_000 + p.length();
            } else if (p.endsWith("/")) {
                match = owner.startsWith(p); len = p.length();
            } else {
                match = owner.equals(p) || owner.startsWith(p + "$"); len = 5_000 + p.length();
            }
            if (match && len > bestLen) { best = r; bestLen = len; }
        }
        return best != null ? best : new Rule("<none>", "unclassified", "unclassified", "");
    }

    static String pkg(String owner) {
        int i = owner.lastIndexOf('/');
        return i < 0 ? "(default)" : owner.substring(0, i);
    }

    // ---------------------------------------------------------------- output

    void writeOutputs(Path out, Path report, List<String> jarNames) throws IOException {
        List<String> cats = List.of("trivial", "mappable", "hard", "none", "unclassified");

        // full surface (git-ignored: has MCP names + via owners)
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve("surface-full.tsv")))) {
            w.println("kind\towner\tname\tmcp_name\tdesc\tcategory\tarea\trule\ttotal_sites\tclient_only_sites\t" + String.join("\t", jarNames) + "\tunresolved\tvia_owners\tnote");
            for (var e : usage.entrySet()) {
                ApiKey k = e.getKey(); Usage u = e.getValue(); Rule r = classify(k);
                w.println(String.join("\t", k.kind().name(), k.owner(), k.name(), srgToMcp.getOrDefault(k.name(), ""), k.desc(),
                        r.category(), r.area(), r.pattern(), "" + u.total, "" + u.clientOnlySites,
                        jarNames.stream().map(j -> "" + u.sitesByJar.getOrDefault(j, 0)).collect(Collectors.joining("\t")),
                        u.unresolved ? "1" : "", String.join(",", u.viaOwners), r.note()));
            }
        }
        // committed surface: SRG names only
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(report.resolve("api-surface.tsv")))) {
            w.println("# Generated by tools/analyser. Distinct external API elements referenced by the target mods.");
            w.println("# SRG member names only (see LICENSING.md). Regenerate; do not hand-edit.");
            w.println("kind\towner\tname\tdesc\tcategory\tarea\ttotal_sites\tclient_only_sites\t" + String.join("\t", jarNames));
            for (var e : usage.entrySet()) {
                ApiKey k = e.getKey(); Usage u = e.getValue(); Rule r = classify(k);
                w.println(String.join("\t", k.kind().name(), k.owner(), k.name(), k.desc(), r.category(), r.area(), "" + u.total, "" + u.clientOnlySites,
                        jarNames.stream().map(j -> "" + u.sitesByJar.getOrDefault(j, 0)).collect(Collectors.joining("\t"))));
            }
        }
        // JDK APIs that no longer exist on the running JDK (mods were built for Java 8)
        for (var e : usage.entrySet()) {
            ApiKey k = e.getKey();
            if (!isJdk(k.owner())) continue;
            if (jdkClass(k.owner()) == null)
                findings.add(new Finding(String.join(",", e.getValue().sitesByJar.keySet()), "jdk-removed", k.display(), "class missing on JDK " + Runtime.version().feature()));
            else if (e.getValue().unresolved)
                findings.add(new Finding(String.join(",", e.getValue().sitesByJar.keySet()), "jdk-removed", k.display(), "member missing on JDK " + Runtime.version().feature()));
        }
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(out.resolve("findings.tsv")))) {
            w.println("jar\tcategory\tlocation\tdetail");
            for (Finding f : findings) w.println(String.join("\t", f.jar(), f.category(), f.location(), f.detail()));
        }

        // ---- markdown summary
        StringBuilder md = new StringBuilder();
        md.append("# Phase 0 analysis summary (generated)\n\n");
        md.append("Generated by `tools/analyser`. Do not hand-edit; re-run the analyser.\n\n");
        md.append("## Jars\n\n| jar | classes | methods | member-ref instructions |\n|---|---:|---:|---:|\n");
        jarStats.forEach((j, s) -> md.append("| ").append(j).append(" | ").append(s[0]).append(" | ").append(s[1]).append(" | ").append(s[2]).append(" |\n"));
        md.append("\nMod declarations:\n\n");
        modAnnotations.forEach((j, l) -> l.forEach(s -> md.append("- `").append(j).append("`: `").append(s.replace("`", "'")).append("`\n")));
        md.append("\nInter-mod references (call sites from one target jar into another):\n\n");
        interModRefs.forEach((j, m) -> m.forEach((t, c) -> md.append("- ").append(j).append(" → ").append(t).append(": ").append(c).append("\n")));

        // distinct elements by kind x category, per jar scope
        md.append("\n## Distinct external API elements by classification\n\n");
        md.append("Counts are *distinct* elements (a method referenced 100 times counts once). Sites = total reference sites.\n\n");
        for (String scope : Stream.concat(Stream.of("ALL"), jarNames.stream()).toList()) {
            md.append("### ").append(scope.equals("ALL") ? "All jars combined" : scope).append("\n\n");
            md.append("| kind | ").append(String.join(" | ", cats)).append(" | total |\n|---|").append("---:|".repeat(cats.size() + 1)).append("\n");
            for (Kind kind : Kind.values()) {
                Map<String, int[]> c = new HashMap<>();
                for (var e : usage.entrySet()) {
                    if (e.getKey().kind() != kind) continue;
                    int sites = scope.equals("ALL") ? e.getValue().total : e.getValue().sitesByJar.getOrDefault(scope, 0);
                    if (sites == 0) continue;
                    int[] v = c.computeIfAbsent(classify(e.getKey()).category(), x -> new int[2]);
                    v[0]++; v[1] += sites;
                }
                int tot = c.values().stream().mapToInt(v -> v[0]).sum();
                md.append("| ").append(kind).append(" | ");
                for (String cat : cats) { int[] v = c.getOrDefault(cat, new int[2]); md.append(v[0]).append(" (").append(v[1]).append(" sites) | "); }
                md.append(tot).append(" |\n");
            }
            md.append("\n");
        }

        // by area
        md.append("## Distinct members (METHOD+FIELD+OVERRIDE) by functional area, all jars\n\n");
        md.append("| area | trivial | mappable | hard | none | unclassified | total | sites | client-only sites |\n|---|---:|---:|---:|---:|---:|---:|---:|---:|\n");
        Map<String, Map<String, Integer>> byArea = new TreeMap<>();
        Map<String, int[]> areaSites = new TreeMap<>();
        for (var e : usage.entrySet()) {
            if (e.getKey().kind() == Kind.TYPE) continue;
            Rule r = classify(e.getKey());
            byArea.computeIfAbsent(r.area(), x -> new HashMap<>()).merge(r.category(), 1, Integer::sum);
            int[] s = areaSites.computeIfAbsent(r.area(), x -> new int[2]);
            s[0] += e.getValue().total; s[1] += e.getValue().clientOnlySites;
        }
        byArea.entrySet().stream().sorted((x, y) -> areaSites.get(y.getKey())[0] - areaSites.get(x.getKey())[0]).forEach(e -> {
            md.append("| ").append(e.getKey()).append(" | ");
            for (String cat : cats) md.append(e.getValue().getOrDefault(cat, 0)).append(" | ");
            md.append(e.getValue().values().stream().mapToInt(Integer::intValue).sum()).append(" | ")
              .append(areaSites.get(e.getKey())[0]).append(" | ").append(areaSites.get(e.getKey())[1]).append(" |\n");
        });

        // by package
        md.append("\n## References by package (all kinds, all jars)\n\n| package | distinct elements | sites |\n|---|---:|---:|\n");
        Map<String, int[]> byPkg = new TreeMap<>();
        for (var e : usage.entrySet()) {
            int[] v = byPkg.computeIfAbsent(pkg(e.getKey().owner()), x -> new int[2]);
            v[0]++; v[1] += e.getValue().total;
        }
        byPkg.entrySet().stream().sorted((x, y) -> y.getValue()[1] - x.getValue()[1])
                .forEach(e -> md.append("| `").append(e.getKey()).append("` | ").append(e.getValue()[0]).append(" | ").append(e.getValue()[1]).append(" |\n"));

        // findings summary
        md.append("\n## Coremods, Mixins, reflection\n\n");
        Map<String, Long> fc = findings.stream().collect(Collectors.groupingBy(f -> f.jar() + " / " + f.category(), TreeMap::new, Collectors.counting()));
        if (fc.isEmpty()) md.append("None found.\n");
        fc.forEach((k, v) -> md.append("- ").append(k).append(": ").append(v).append("\n"));
        long unresolved = usage.values().stream().filter(u -> u.unresolved).count();
        md.append("\nMembers not found in the reference class graph (Forge-patched-in vanilla members, or libraries): ").append(unresolved).append("\n");
        Files.writeString(report.resolve("SUMMARY.md"), md.toString(), StandardCharsets.UTF_8);
        System.err.println("wrote " + out + " and " + report);
    }
}
