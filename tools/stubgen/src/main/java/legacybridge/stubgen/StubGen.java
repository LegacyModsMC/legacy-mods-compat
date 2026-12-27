package legacybridge.stubgen;

import legacybridge.core.remap.LegacyRelocator;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.SimpleRemapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InnerClassNode;
import org.objectweb.asm.tree.MethodNode;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipFile;

/**
 * Generates Tier 2 facade stub <em>source</em> for every legacy class/member the target mods use.
 *
 * <p>Inputs: {@code reports/phase0/api-surface.tsv} (what's needed), plus the 1.12.2 vanilla jar,
 * joined.tsrg and the Forge universal jar from {@code .cache/} (exact signatures, flags, hierarchy,
 * enum constant order). Output: one Java file per top-level legacy class under
 * {@code facade/src/main/java/legacybridge/v1122/...}.
 *
 * <p><b>Never overwrites</b> an existing file: generated files are the starting point for real,
 * hand-written implementations. For existing files it only reports members that are missing.
 *
 * <p>Fidelity rules (what old bytecode needs in order to link):
 * <ul>
 *   <li>Same class kind (class/interface/enum/abstract), same superclass and interfaces (relocated).</li>
 *   <li>Every referenced method/field/constructor, with the exact erased descriptor and static-ness.</li>
 *   <li>Enum constants in vanilla declaration order (compiled switch statements depend on ordinals).</li>
 *   <li>Nested classes generated as static nested classes; a non-static inner class's constructors
 *       get the outer instance as an explicit first parameter, which yields the identical descriptor.</li>
 * </ul>
 * Deliberate differences: no {@code final} on fields/methods (stubs must be assignable/overridable),
 * generics erased, a protected no-arg constructor added to every class so subclass stubs can chain.
 */
public final class StubGen {

    static final String LEGACY_ROOT_PKG = "legacybridge.v1122.";
    static final String STUB = "legacybridge.facade.Stub";

    final Map<String, ClassNode> world = new HashMap<>();
    final Map<String, Set<String>> neededMembers = new TreeMap<>(); // class -> name+desc (methods) or name (fields, prefixed "F:")
    final Set<String> neededClasses = new TreeSet<>();
    final List<String> report = new ArrayList<>();
    Path mergeAgainst; // null: never touch existing files

    public static void main(String[] args) throws IOException {
        Map<String, String> a = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) a.put(args[i], args[i + 1]);
        Path cache = Path.of(a.getOrDefault("--cache", ".cache"));
        Path surface = Path.of(a.getOrDefault("--surface", "reports/phase0/api-surface.tsv"));
        Path outDir = Path.of(a.getOrDefault("--out", "facade/src/main/java"));
        StubGen g = new StubGen();
        // --merge <compiled facade classes dir>: also add missing members/nested classes to EXISTING files (D14)
        if (a.containsKey("--merge")) g.mergeAgainst = Path.of(a.get("--merge"));
        Path patched = cache.resolve("mc-1.12.2-forge-patched.jar");
        if (!Files.exists(patched)) throw new IllegalStateException(patched + " missing: run ./gradlew :tools:forgepatch:run first");
        g.loadTsrgClassNames(cache.resolve("config/joined.tsrg"));
        g.readJar(patched, new SimpleRemapper(Map.of()));   // already MCP class + SRG member names
        g.loadForge(cache.resolve("forge-universal.jar"));
        // LWJGL2 + paulscode: legacy client libraries the mods call directly (relocated like MC itself)
        for (String lib : List.of("lwjgl-2.9.4.jar", "soundsystem-20120107.jar"))
            if (Files.exists(cache.resolve(lib))) g.readJar(cache.resolve(lib), new SimpleRemapper(Map.of()));
        g.loadSurface(surface);
        g.closeOverHierarchy();
        g.generate(outDir);
        g.report.forEach(System.out::println);
    }

    // ------------------------------------------------------------------ loading

    final Map<String, String> classMap = new HashMap<>();

    void loadTsrgClassNames(Path tsrg) throws IOException {
        for (String line : Files.readAllLines(tsrg)) {
            if (line.isBlank() || line.startsWith("\t")) continue;
            String[] p = line.split(" ");
            classMap.put(p[0], p[1]);
        }
    }

    void loadVanilla(Path jar, Path tsrg) throws IOException {
        Map<String, String> mapping = new HashMap<>();
        String cur = null;
        for (String line : Files.readAllLines(tsrg)) {
            if (line.isBlank()) continue;
            if (!line.startsWith("\t")) {
                String[] p = line.split(" ");
                cur = p[0];
                mapping.put(p[0], p[1]);
                classMap.put(p[0], p[1]);
            } else {
                String[] p = line.trim().split(" ");
                if (p.length == 2) mapping.put(cur + "." + p[0], p[1]);
                else mapping.put(cur + "." + p[0] + p[1], p[2]);
            }
        }
        SimpleRemapper remapper = new SimpleRemapper(mapping);
        readJar(jar, remapper);
    }

    void loadForge(Path jar) throws IOException {
        // The Forge 1.12.2 universal jar names vanilla classes by their obfuscated names.
        readJar(jar, new SimpleRemapper(classMap));
    }

    void readJar(Path jar, SimpleRemapper remapper) throws IOException {
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (var e : Collections.list(z.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                try (InputStream in = z.getInputStream(e)) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(in.readAllBytes()).accept(new ClassRemapper(cn, remapper), ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES);
                    if (LegacyRelocator.isLegacyApi(cn.name)) world.putIfAbsent(cn.name, cn);
                }
            }
        }
    }

    void loadSurface(Path tsv) throws IOException {
        for (String line : Files.readAllLines(tsv, StandardCharsets.UTF_8)) {
            if (line.startsWith("#") || line.startsWith("kind\t") || line.isBlank()) continue;
            String[] p = line.split("\t", -1);
            String kind = p[0], owner = p[1], name = p[2], desc = p[3];
            if (!LegacyRelocator.isLegacyApi(owner)) continue; // facade surface only
            neededClasses.add(owner);
            switch (kind) {
                case "METHOD", "OVERRIDE" -> {
                    neededMembers.computeIfAbsent(owner, k -> new TreeSet<>()).add(name + desc);
                    for (Type t : Type.getArgumentTypes(desc)) addTypeDep(t);
                    addTypeDep(Type.getReturnType(desc));
                }
                case "FIELD" -> neededMembers.computeIfAbsent(owner, k -> new TreeSet<>()).add("F:" + name);
                default -> {}
            }
        }
    }

    private void addTypeDep(Type t) {
        while (t.getSort() == Type.ARRAY) t = t.getElementType();
        if (t.getSort() == Type.OBJECT && LegacyRelocator.isLegacyApi(t.getInternalName())) neededClasses.add(t.getInternalName());
    }

    /**
     * Covariant overrides: if a needed method in C has a same-name/same-params sibling with a
     * different return type (a bridge, e.g. BlockPos.crossProduct returning Vec3i vs BlockPos),
     * Java source can't declare both. Instead make the supertype that declares the bridge's exact
     * signature declare it; javac then regenerates the bridge in C automatically.
     */
    void pushCovariantBridgesUp() {
        for (String c : List.copyOf(neededMembers.keySet())) {
            ClassNode cn = world.get(c);
            if (cn == null) continue;
            for (String m : List.copyOf(neededMembers.get(c))) {
                if (m.startsWith("F:")) continue;
                String name = m.substring(0, m.indexOf('(')), desc = m.substring(m.indexOf('('));
                String params = desc.substring(0, desc.indexOf(')') + 1);
                boolean covariantSibling = cn.methods.stream().anyMatch(o -> o.name.equals(name) && !o.desc.equals(desc) && o.desc.startsWith(params));
                if (!covariantSibling) continue;
                for (String sup = cn.superName; sup != null && world.containsKey(sup); sup = world.get(sup).superName) {
                    ClassNode sn = world.get(sup);
                    if (sn.methods.stream().anyMatch(o -> o.name.equals(name) && o.desc.equals(desc))) {
                        neededMembers.computeIfAbsent(sup, k -> new TreeSet<>()).add(m);
                        neededClasses.add(sup);
                        break;
                    }
                }
            }
        }
    }

    /** Add supertypes, outer classes, and types used by needed fields, until stable. */
    void closeOverHierarchy() {
        pushCovariantBridgesUp();
        Deque<String> q = new ArrayDeque<>(neededClasses);
        while (!q.isEmpty()) {
            String c = q.poll();
            ClassNode cn = world.get(c);
            List<String> deps = new ArrayList<>();
            if (cn == null) continue;
            if (cn.superName != null) deps.add(cn.superName);
            deps.addAll(cn.interfaces);
            int dollar = c.lastIndexOf('$');
            if (dollar > 0) deps.add(c.substring(0, dollar));
            for (String m : neededMembers.getOrDefault(c, Set.of())) {
                if (m.startsWith("F:")) {
                    FieldNode f = field(cn, m.substring(2));
                    if (f != null) deps.add(elementInternal(Type.getType(f.desc)));
                }
            }
            // A class with a JDK/library supertype (Comparable, Iterable, ByteBuf, Predicate...) must
            // implement that supertype's abstract methods or javac rejects the stub. In vanilla those
            // implementations are exactly the instance methods with non-SRG names (vanilla's own
            // methods are func_*), including javac's synthetic bridges. Emit them all.
            if (hasExternalSupertype(c)) {
                for (MethodNode m : cn.methods) {
                    if ((m.access & Opcodes.ACC_STATIC) != 0 || m.name.startsWith("<") || m.name.startsWith("func_")) continue;
                    if (neededMembers.computeIfAbsent(c, k -> new TreeSet<>()).add(m.name + m.desc)) {
                        for (Type t : Type.getArgumentTypes(m.desc)) deps.add(elementInternal(t));
                        deps.add(elementInternal(Type.getReturnType(m.desc)));
                    }
                }
            }
            // annotation element types (e.g. Mod.customProperties() -> Mod$CustomProperty[]) must exist too
            if ((cn.access & Opcodes.ACC_ANNOTATION) != 0)
                for (MethodNode m : cn.methods) deps.add(elementInternal(Type.getReturnType(m.desc)));
            for (String d : deps) {
                if (d != null && LegacyRelocator.isLegacyApi(d) && neededClasses.add(d)) q.add(d);
            }
        }
    }

    /** True if any supertype (transitively, via vanilla/Forge classes) is outside net/minecraft*, other than Object/Enum. */
    boolean hasExternalSupertype(String c) {
        Deque<String> q = new ArrayDeque<>(List.of(c));
        Set<String> seen = new HashSet<>();
        while (!q.isEmpty()) {
            String x = q.poll();
            if (!seen.add(x)) continue;
            ClassNode cn = world.get(x);
            if (cn == null) continue;
            List<String> sups = new ArrayList<>(cn.interfaces);
            if (cn.superName != null) sups.add(cn.superName);
            for (String s : sups) {
                if (LegacyRelocator.isLegacyApi(s)) q.add(s);
                else if (!s.equals("java/lang/Object") && !s.equals("java/lang/Enum") && !s.equals("java/lang/annotation/Annotation")) return true;
            }
        }
        return false;
    }

    static String elementInternal(Type t) {
        while (t.getSort() == Type.ARRAY) t = t.getElementType();
        return t.getSort() == Type.OBJECT ? t.getInternalName() : null;
    }

    static FieldNode field(ClassNode cn, String name) {
        for (FieldNode f : cn.fields) if (f.name.equals(name)) return f;
        return null;
    }

    // ------------------------------------------------------------------ generation

    void generate(Path outDir) throws IOException {
        // group nested classes under their top-level class
        Map<String, List<String>> byTop = new TreeMap<>();
        for (String c : neededClasses) {
            String top = c.contains("$") ? c.substring(0, c.indexOf('$')) : c;
            byTop.computeIfAbsent(top, k -> new ArrayList<>()).add(c);
            // ensure intermediate outers exist (A$B$C needs A$B)
            String cur = c;
            while (cur.contains("$")) {
                cur = cur.substring(0, cur.lastIndexOf('$'));
                if (!byTop.get(top).contains(cur)) byTop.get(top).add(cur);
            }
        }
        int written = 0, skipped = 0, missingInWorld = 0, merged = 0;
        for (var e : byTop.entrySet()) {
            String top = e.getKey();
            Path file = outDir.resolve((LEGACY_ROOT_PKG.replace('.', '/') + top) + ".java");
            if (Files.exists(file)) {
                skipped++;
                if (mergeAgainst != null) merged += merge(file, top, e.getValue());
                else reportMissing(file, e.getValue());
                continue;
            }
            if (!world.containsKey(top)) {
                missingInWorld++;
                report.add("NOT IN REFERENCE JARS (skipped): " + top);
                continue;
            }
            StringBuilder sb = new StringBuilder();
            String pkg = top.contains("/") ? top.substring(0, top.lastIndexOf('/')).replace('/', '.') : "";
            sb.append("// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.\n")
              .append("// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).\n")
              .append("package ").append(LEGACY_ROOT_PKG).append(pkg).append(";\n\n")
              .append("@SuppressWarnings({\"all\", \"unchecked\", \"rawtypes\"})\n");
            emitClass(sb, top, e.getValue(), 0);
            Files.createDirectories(file.getParent());
            Files.writeString(file, sb.toString());
            written++;
        }
        report.add(0, String.format("stubgen: %d legacy classes needed; wrote %d files, kept %d existing (%d extended by --merge), %d not in reference jars",
                neededClasses.size(), written, skipped, merged, missingInWorld));
    }

    /**
     * --merge: append stubs for members (and direct nested classes) the mods need but the compiled
     * facade class lacks, just before the file's final closing brace. Hand-written code is never
     * changed; members of existing nested classes are only reported. Returns 1 if the file changed.
     */
    private int merge(Path file, String top, List<String> family) throws IOException {
        ClassNode compiled = compiled(top), cn = world.get(top);
        if (compiled == null || cn == null || (cn.access & Opcodes.ACC_ANNOTATION) != 0) { reportMissing(file, family); return 0; }
        // Members the facade class has or inherits from facade supertypes (linkage resolves inherited ones too).
        Set<String> have = new HashSet<>();
        Deque<ClassNode> todo = new ArrayDeque<>(List.of(compiled));
        Set<String> seen = new HashSet<>();
        while (!todo.isEmpty()) {
            ClassNode c = todo.poll();
            if (!seen.add(c.name)) continue;
            for (FieldNode f : c.fields) have.add("F:" + f.name);
            for (MethodNode m : c.methods) have.add(m.name + m.desc);
            List<String> sups = new ArrayList<>(c.interfaces);
            if (c.superName != null) sups.add(c.superName);
            for (String sup : sups) {
                if (!sup.startsWith(LegacyRelocator.FACADE_ROOT)) continue;
                ClassNode sc = compiled(sup.substring(LegacyRelocator.FACADE_ROOT.length()));
                if (sc != null) todo.add(sc);
            }
        }
        boolean isInterface = (cn.access & Opcodes.ACC_INTERFACE) != 0;
        boolean isEnum = (cn.access & Opcodes.ACC_ENUM) != 0 && "java/lang/Enum".equals(cn.superName);
        StringBuilder add = new StringBuilder();
        emitMembers(add, "    ", top, cn, isInterface, isEnum, supertypes(cn),
                k -> have.contains(k.startsWith("F:") ? k : k.substring(0, k.indexOf('(')) + relocateDesc(k.substring(k.indexOf('(')))));
        for (String c : family) {
            if (c.equals(top)) continue;
            boolean direct = c.lastIndexOf('$') == top.length();
            if (compiled(c) == null) { if (direct) emitClass(add, c, family, 1); }
            else if (!neededMembers.getOrDefault(c, Set.of()).isEmpty()) reportMissing(file, List.of(c));
        }
        if (add.isEmpty()) return 0;
        String src = Files.readString(file);
        int close = src.lastIndexOf('}');
        Files.writeString(file, src.substring(0, close) + "    // ---- added by tools/stubgen --merge\n" + add + src.substring(close));
        report.add("MERGED into " + top);
        return 1;
    }

    /** The compiled facade class for a legacy class name, or null. */
    private ClassNode compiled(String legacy) throws IOException {
        Path f = mergeAgainst.resolve(LEGACY_ROOT_PKG.replace('.', '/') + legacy + ".class");
        if (!Files.exists(f)) return null;
        ClassNode n = new ClassNode();
        new ClassReader(Files.readAllBytes(f)).accept(n, ClassReader.SKIP_CODE);
        return n;
    }

    /** A legacy method descriptor with its types relocated into the facade namespace. */
    static String relocateDesc(String desc) {
        Type mt = Type.getMethodType(desc);
        StringBuilder sb = new StringBuilder("(");
        for (Type t : mt.getArgumentTypes()) sb.append(relocateType(t));
        return sb.append(')').append(relocateType(mt.getReturnType())).toString();
    }

    private static String relocateType(Type t) {
        if (t.getSort() == Type.ARRAY) return "[".repeat(t.getDimensions()) + relocateType(t.getElementType());
        return t.getSort() == Type.OBJECT ? "L" + LegacyRelocator.relocate(t.getInternalName()) + ";" : t.getDescriptor();
    }

    private void reportMissing(Path file, List<String> classes) throws IOException {
        String src = Files.readString(file);
        for (String c : classes)
            for (String m : neededMembers.getOrDefault(c, Set.of())) {
                String name = m.startsWith("F:") ? m.substring(2) : m.substring(0, m.indexOf('('));
                if (name.equals("values") || name.equals("valueOf")) continue; // javac generates these for enums
                if (!src.contains(name)) report.add("MISSING in hand-written " + c + ": " + m);
            }
    }

    private void emitClass(StringBuilder sb, String cls, List<String> family, int depth) {
        ClassNode cn = world.get(cls);
        String ind = "    ".repeat(depth);
        String simple = simpleName(cls);
        if (cn == null) { // an outer we needed only as a container
            sb.append(ind).append("public ").append(depth > 0 ? "static " : "").append("class ").append(simple).append(" {\n");
            emitNested(sb, cls, family, depth);
            sb.append(ind).append("}\n");
            return;
        }
        boolean isInterface = (cn.access & Opcodes.ACC_INTERFACE) != 0;
        boolean isEnum = (cn.access & Opcodes.ACC_ENUM) != 0 && "java/lang/Enum".equals(cn.superName);
        boolean isAbstract = (cn.access & Opcodes.ACC_ABSTRACT) != 0 && !isInterface && !isEnum;
        boolean isAnnotation = (cn.access & Opcodes.ACC_ANNOTATION) != 0;

        if (isAnnotation) emitAnnotationMeta(sb, ind, cn);
        sb.append(ind).append("public ");
        if (depth > 0 && !isInterface && !isEnum) sb.append("static ");
        if (isAbstract) sb.append("abstract ");
        sb.append(isAnnotation ? "@interface " : isInterface ? "interface " : isEnum ? "enum " : "class ").append(simple);
        Supertypes sups = supertypes(cn);
        if (!isInterface && !isEnum && sups.superType() != null && !cn.superName.equals("java/lang/Object"))
            sb.append(" extends ").append(sups.superType());
        List<String> itfs = new ArrayList<>();
        for (int i = 0; i < cn.interfaces.size(); i++)
            if (!isAnnotation || !cn.interfaces.get(i).equals("java/lang/annotation/Annotation")) itfs.add(sups.interfaces().get(i));
        if (!itfs.isEmpty())
            sb.append(isInterface ? " extends " : " implements ").append(String.join(", ", itfs));
        sb.append(" {\n");
        String in = ind + "    ";

        if (isEnum) {
            List<String> consts = new ArrayList<>();
            for (FieldNode f : cn.fields) if ((f.access & Opcodes.ACC_ENUM) != 0) consts.add(f.name);
            sb.append(in).append(String.join(", ", consts)).append(";\n");
        }
        if (isAnnotation) {
            // Annotation elements are read reflectively (e.g. @SubscribeEvent(priority=...)); emit them all with defaults.
            for (MethodNode m : cn.methods) {
                sb.append(in).append(javaType(Type.getReturnType(m.desc))).append(' ').append(m.name).append("()");
                if (m.annotationDefault != null) sb.append(" default ").append(annotationValue(Type.getReturnType(m.desc), m.annotationDefault));
                sb.append(";\n");
            }
            emitNested(sb, cls, family, depth + 1);
            sb.append(ind).append("}\n");
            return;
        }
        boolean hasNoArgCtor = emitMembers(sb, in, cls, cn, isInterface, isEnum, sups, m -> false);
        // a protected no-arg constructor so generated subclasses can always chain to super()
        if (!isInterface && !isEnum && !hasNoArgCtor)
            sb.append(in).append("protected ").append(simple).append("() {}\n");
        emitNested(sb, cls, family, depth + 1);
        sb.append(ind).append("}\n");
    }

    /**
     * Fields, constructors and methods of {@code cls} the mods need, except those {@code present}
     * says the facade already has ("F:name" for fields, name+desc for methods). True if a no-arg
     * constructor was emitted.
     */
    private boolean emitMembers(StringBuilder sb, String in, String cls, ClassNode cn, boolean isInterface, boolean isEnum,
                                Supertypes sups, java.util.function.Predicate<String> present) {
        String simple = simpleName(cls);
        Set<String> needed = neededMembers.getOrDefault(cls, Set.of());
        // fields
        for (FieldNode f : cn.fields) {
            if ((f.access & Opcodes.ACC_ENUM) != 0 || !needed.contains("F:" + f.name) || present.test("F:" + f.name)) continue;
            boolean st = (f.access & Opcodes.ACC_STATIC) != 0;
            sb.append(in).append("public ").append(st ? "static " : "");
            if (isInterface) { // interface fields are implicitly static final; give them a value
                sb.append(javaType(Type.getType(f.desc))).append(' ').append(f.name).append(" = ").append(defaultValue(Type.getType(f.desc), f.value)).append(";\n");
            } else {
                sb.append(javaType(Type.getType(f.desc))).append(' ').append(f.name).append(";\n");
            }
        }
        // constructors + methods
        Set<String> emittedSigs = new HashSet<>();
        boolean hasNoArgCtor = false;
        for (MethodNode m : cn.methods) {
            if (!needed.contains(m.name + m.desc) || present.test(m.name + m.desc)) continue;
            // Bridges are regenerated by javac whenever external supertypes carry their real generic
            // arguments; copying them would clash. Keep them only when we had to emit a generic
            // external supertype raw (then javac needs the erased signature spelled out).
            if (!sups.rawExternal() && ((m.access & Opcodes.ACC_BRIDGE) != 0 || looksLikeBridge(cn, m))) continue;
            if (m.name.equals("<clinit>")) continue;
            if (isEnum && m.name.equals("<init>")) continue;
            String paramSig = m.name + m.desc.substring(0, m.desc.indexOf(')') + 1);
            if (!emittedSigs.add(paramSig)) { report.add("SKIPPED return-type overload " + cls + "." + m.name + m.desc); continue; }
            if (isEnum && (m.name.equals("values") || m.name.equals("valueOf"))) continue; // javac generates these
            if (m.name.equals("<init>")) {
                boolean innerNonStatic = isInnerNonStatic(cls);
                if (m.desc.equals("()V") && !innerNonStatic) hasNoArgCtor = true;
                sb.append(in).append(visibility(m.access)).append(simple).append('(').append(params(m.desc)).append(") {\n")
                  .append(in).append("    ").append(STUB).append(".hit(\"").append(id(cls, m)).append("\");\n")
                  .append(in).append("}\n");
                continue;
            }
            emitMethod(sb, in, cls, cn, m, isInterface);
        }
        return hasNoArgCtor;
    }

    /**
     * The obfuscated vanilla jar lost ACC_BRIDGE flags, so detect erased bridges structurally:
     * a sibling method with the same name and arity exists, and this one takes java.lang.Object
     * where the sibling takes something more specific.
     */
    static boolean looksLikeBridge(ClassNode cn, MethodNode m) {
        if (m.name.startsWith("func_") || !m.desc.contains("Ljava/lang/Object;")) return false;
        Type[] a = Type.getArgumentTypes(m.desc);
        for (MethodNode o : cn.methods) {
            if (o == m || !o.name.equals(m.name)) continue;
            Type[] b = Type.getArgumentTypes(o.desc);
            if (b.length != a.length || o.desc.equals(m.desc)) continue;
            boolean generalises = true, strictly = false;
            for (int i = 0; i < a.length; i++) {
                if (a[i].equals(b[i])) continue;
                if (!a[i].getDescriptor().equals("Ljava/lang/Object;")) { generalises = false; break; }
                strictly = true;
            }
            if (generalises && strictly) return true;
        }
        return false;
    }

    /** Source-form supertypes. External (non-MC) generic supertypes keep type arguments when those are concrete. */
    record Supertypes(String superType, List<String> interfaces, boolean rawExternal) {}

    Supertypes supertypes(ClassNode cn) {
        List<String> itfs = new ArrayList<>(cn.interfaces.stream().map(StubGen::javaType).toList());
        String sup = cn.superName == null ? null : javaType(cn.superName);
        boolean raw = false;
        if (cn.signature != null) {
            List<String> parsed = SignatureToSource.supertypes(cn.signature); // [super, itf...]
            if (parsed.size() == itfs.size() + 1) {
                List<String> all = new ArrayList<>(); all.add(cn.superName); all.addAll(cn.interfaces);
                for (int i = 0; i < all.size(); i++) {
                    String internal = all.get(i), src = parsed.get(i);
                    boolean generic = src.contains("<");
                    if (LegacyRelocator.isLegacyApi(internal) || !generic) continue; // MC types are emitted raw (no type params)
                    if (src.contains("?TV")) { raw = true; continue; }          // type variable: can't express; stay raw
                    if (i == 0) sup = src; else itfs.set(i - 1, src);
                }
            }
        }
        return new Supertypes(sup, itfs, raw);
    }

    /** Copy @Retention / @Target from the 1.12.2 annotation type (reflection needs RUNTIME retention). */
    private void emitAnnotationMeta(StringBuilder sb, String ind, ClassNode cn) {
        if (cn.visibleAnnotations == null) return;
        for (var an : cn.visibleAnnotations) {
            if (an.values == null) continue;
            if (an.desc.equals("Ljava/lang/annotation/Retention;")) {
                String[] e = (String[]) an.values.get(1);
                sb.append(ind).append("@java.lang.annotation.Retention(java.lang.annotation.RetentionPolicy.").append(e[1]).append(")\n");
            } else if (an.desc.equals("Ljava/lang/annotation/Target;")) {
                List<?> vals = (List<?>) an.values.get(1);
                List<String> names = new ArrayList<>();
                for (Object v : vals) names.add("java.lang.annotation.ElementType." + ((String[]) v)[1]);
                sb.append(ind).append("@java.lang.annotation.Target({").append(String.join(", ", names)).append("})\n");
            }
        }
    }

    /** Java source for an annotation default value as ASM represents it. */
    static String annotationValue(Type type, Object v) {
        if (v instanceof List<?> list) {
            Type el = type.getSort() == Type.ARRAY ? type.getElementType() : type;
            List<String> parts = new ArrayList<>();
            for (Object o : list) parts.add(annotationValue(el, o));
            return "{" + String.join(", ", parts) + "}";
        }
        if (v instanceof String[] e) return javaType(Type.getType(e[0])) + "." + e[1];
        if (v instanceof Type t) return javaType(t) + ".class";
        if (v instanceof String str) return defaultValue(Type.getType(String.class), str);
        if (v instanceof Character c) return "'" + (c == '\'' ? "\\'" : c) + "'";
        if (v instanceof org.objectweb.asm.tree.AnnotationNode) throw new IllegalStateException("nested annotation defaults not supported");
        Type prim = type.getSort() == Type.ARRAY ? type.getElementType() : type;
        if (v instanceof Boolean b) return b.toString();
        return defaultValue(prim, v instanceof Number n && prim.getSort() == Type.BOOLEAN ? (Object) n.intValue() : v);
    }

    private void emitNested(StringBuilder sb, String cls, List<String> family, int depth) {
        for (String f : family) {
            if (f.equals(cls)) continue;
            int d = f.lastIndexOf('$');
            if (d > 0 && f.substring(0, d).equals(cls)) {
                sb.append('\n');
                emitClass(sb, f, family, depth);
            }
        }
    }

    private void emitMethod(StringBuilder sb, String in, String cls, ClassNode cn, MethodNode m, boolean isInterface) {
        boolean st = (m.access & Opcodes.ACC_STATIC) != 0;
        Type ret = Type.getReturnType(m.desc);
        sb.append(in);
        if (isInterface) sb.append(st ? "static " : "default ");
        else sb.append(visibility(m.access)).append(st ? "static " : "");
        sb.append(javaType(ret)).append(' ').append(m.name).append('(').append(params(m.desc)).append(") {\n");
        sb.append(in).append("    ").append(STUB).append(".hit(\"").append(id(cls, m)).append("\");\n");
        if (ret.getSort() != Type.VOID) {
            String r;
            // builder-style guess: an instance method returning its own class most likely returns `this`
            if (!st && ret.getSort() == Type.OBJECT && ret.getInternalName().equals(cls)) r = "this";
            else r = defaultValue(ret, null);
            sb.append(in).append("    return ").append(r).append(";\n");
        }
        sb.append(in).append("}\n");
    }

    private boolean isInnerNonStatic(String cls) {
        ClassNode cn = world.get(cls);
        if (cn == null) return false;
        for (InnerClassNode ic : cn.innerClasses)
            if (ic.name.equals(cls)) return (ic.access & Opcodes.ACC_STATIC) == 0 && ic.outerName != null;
        return false;
    }

    static String id(String cls, MethodNode m) { return cls.substring(cls.lastIndexOf('/') + 1) + "." + m.name + m.desc; }

    static String visibility(int access) {
        return (access & Opcodes.ACC_PROTECTED) != 0 ? "protected " : "public ";
    }

    static String params(String desc) {
        Type[] args = Type.getArgumentTypes(desc);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < args.length; i++) {
            if (i > 0) sb.append(", ");
            sb.append(javaType(args[i])).append(" p").append(i);
        }
        return sb.toString();
    }

    static String simpleName(String internal) {
        String s = internal.substring(internal.lastIndexOf('/') + 1);
        return s.contains("$") ? s.substring(s.lastIndexOf('$') + 1) : s;
    }

    static String javaType(String internal) {
        String dotted = internal.replace('/', '.').replace('$', '.');
        return LegacyRelocator.isLegacyApi(internal) ? LEGACY_ROOT_PKG + dotted : dotted;
    }

    static String javaType(Type t) {
        return switch (t.getSort()) {
            case Type.ARRAY -> javaType(t.getElementType()) + "[]".repeat(t.getDimensions());
            case Type.OBJECT -> javaType(t.getInternalName());
            default -> t.getClassName(); // primitives & void
        };
    }

    static String defaultValue(Type t, Object constant) {
        if (constant != null) {
            if (constant instanceof String s) return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
            if (constant instanceof Long) return constant + "L";
            if (constant instanceof Float f) return f.isNaN() ? "Float.NaN" : f.isInfinite() ? (f > 0 ? "Float.POSITIVE_INFINITY" : "Float.NEGATIVE_INFINITY") : constant + "F";
            if (constant instanceof Double d) return d.isNaN() ? "Double.NaN" : d.isInfinite() ? (d > 0 ? "Double.POSITIVE_INFINITY" : "Double.NEGATIVE_INFINITY") : constant + "D";
            if (t.getSort() == Type.BOOLEAN) return ((Integer) constant) != 0 ? "true" : "false";
            if (t.getSort() == Type.CHAR) return "(char) " + constant;
            if (t.getSort() == Type.BYTE) return "(byte) " + constant;
            if (t.getSort() == Type.SHORT) return "(short) " + constant;
            return String.valueOf(constant);
        }
        return switch (t.getSort()) {
            case Type.BOOLEAN -> "false";
            case Type.CHAR -> "(char) 0";
            case Type.BYTE -> "(byte) 0";
            case Type.SHORT -> "(short) 0";
            case Type.INT -> "0";
            case Type.LONG -> "0L";
            case Type.FLOAT -> "0F";
            case Type.DOUBLE -> "0D";
            default -> "null";
        };
    }
}
