package legacybridge.analyser;

import java.io.ByteArrayInputStream;
import java.lang.classfile.*;
import java.lang.classfile.constantpool.*;
import java.lang.classfile.instruction.*;
import java.lang.reflect.AccessFlag;
import java.nio.file.*;
import java.util.*;
import java.util.stream.*;
import java.util.zip.*;

/**
 * Hooks the mods have that Minecraft 1.12.2 or Forge calls and the bridge never does: overridden methods and event handlers.
 * Nothing crashes when one is missing, the feature is just silent. Run it when a mod is added:
 *
 *   java tools/analyser/src/legacybridge/analyser/Hooks.java --mods <dir with mod jars> --cache .cache \
 *       --bridge <facade.jar>,<legacy-mods-compat jar> --out out/hooks.tsv
 *
 * "named" = the bridge has the method's name as text (Overrides.has or reflection), so look before believing the row.
 * shortcut: call graph by class hierarchy, so a call on a supertype counts for every class below it; it can miss a silent
 * hook, and says nothing of WHEN the bridge calls one. Hooks only other mods call are left out.
 */
public final class Hooks {
    static final String PRE = "legacybridge/v1122/";

    record Sig(String name, String desc) {}
    /** A method body: calls that dispatch, calls that don't (super, static), events or other objects made, text constants. */
    record Body(String cls, Sig sig, Map<Sig, Set<String>> virtual, Map<Sig, Set<String>> direct, Set<String> made, Set<String> text, int size, List<String> notes) {}

    final Analyser an = new Analyser();
    final Map<String, List<String>> bridgeUp = new HashMap<>(), worldUp = new HashMap<>();
    final Map<String, Set<String>> bridgeAnc = new HashMap<>(), worldAnc = new HashMap<>();
    final List<Body> bridge = new ArrayList<>(), world = new ArrayList<>(), mods = new ArrayList<>();
    final Map<String, String> jarOf = new HashMap<>();

    public static void main(String[] args) throws Exception {
        Map<String, String> a = new HashMap<>();
        for (int i = 0; i + 1 < args.length; i += 2) a.put(args[i], args[i + 1]);
        new Hooks().run(Path.of(a.getOrDefault("--mods", ".")), Path.of(a.getOrDefault("--cache", ".cache")), a.get("--bridge"), Path.of(a.getOrDefault("--out", "out/hooks.tsv")));
    }

    void run(Path modsDir, Path cache, String bridgeJars, Path out) throws Exception {
        an.loadMcpNames(cache.resolve("mcp"));
        an.loadTsrgClassNames(cache.resolve("config/joined.tsrg"));
        for (String j : List.of("mc-1.12.2-forge-patched.jar", "forge-universal.jar")) read(cache.resolve(j), world, worldUp, "");
        for (String j : bridgeJars.split(",")) read(Path.of(j), bridge, bridgeUp, "legacybridge/");
        List<Path> jars;
        try (var s = Files.list(modsDir)) { jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList(); }
        Map<String, List<String>> modUp = new HashMap<>();
        for (Path j : jars) {
            var up = new HashMap<String, List<String>>();
            read(j, mods, up, "");
            up.keySet().removeIf(c -> c.startsWith("legacybridge/"));
            up.keySet().forEach(c -> jarOf.putIfAbsent(c, Analyser.shortName(j)));
            up.forEach(modUp::putIfAbsent);
        }
        mods.removeIf(b -> !jarOf.containsKey(b.cls) || worldUp.containsKey(b.cls));
        worldUp.forEach(bridgeUp::putIfAbsent); // a class the bridge lacks keeps its 1.12.2 parents
        modUp.forEach((c, up) -> { bridgeUp.putIfAbsent(c, up); worldUp.putIfAbsent(c, up); });
        if (bridge.isEmpty() || mods.isEmpty()) throw new IllegalStateException("no bridge or mod classes read");

        List<Body> live = live();
        Map<Sig, Set<String>> called = calls(live), wanted = new HashMap<>();
        Map<Sig, Map<String, Set<String>>> callers = new HashMap<>(); // sig -> owner called on -> 1.12.2 callers
        for (Body b : world) b.virtual.forEach((sig, owners) -> {
            if (sig.equals(b.sig)) return; // handing the same call on
            for (String o : owners) callers.computeIfAbsent(sig, k -> new HashMap<>()).computeIfAbsent(o, k -> new TreeSet<>()).add(simple(b.cls) + "." + mcp(b.sig.name));
        });
        Set<String> text = bridge.stream().flatMap(b -> b.text.stream()).collect(Collectors.toSet());
        Set<Sig> declared = new HashSet<>();
        Map<String, Set<Sig>> has = new HashMap<>();
        for (Body b : world) { declared.add(b.sig); has.computeIfAbsent(b.cls, k -> new HashSet<>()).add(b.sig); }

        record Row(String kind, String owner, String name, String desc, Map<String, Integer> jars, int[] size, Set<String> classes, Set<String> by, boolean named) {}
        Map<String, Row> rows = new TreeMap<>();
        for (Body b : mods) {
            if (b.sig.name.startsWith("<") || b.notes.contains("static") || !declared.contains(b.sig)) continue;
            Set<String> old = anc(worldUp, worldAnc, b.cls);
            Set<String> by = new TreeSet<>();
            callers.getOrDefault(b.sig, Map.of()).forEach((o, who) -> { if (old.contains(o)) by.addAll(who); });
            String owner = old.stream().filter(c -> has.getOrDefault(c, Set.of()).contains(b.sig)).reduce((x, y) -> y).orElse(null); // the furthest up
            if (by.isEmpty() || owner == null || hits(called.get(b.sig), anc(bridgeUp, bridgeAnc, b.cls))) continue;
            Row r = rows.computeIfAbsent(owner + b.sig, k -> new Row("hook", owner, b.sig.name, b.sig.desc, new TreeMap<>(), new int[1], new TreeSet<>(), new TreeSet<>(), text.contains(b.sig.name)));
            r.jars.merge(jarOf.get(b.cls), 1, Integer::sum); r.size[0] = Math.max(r.size[0], b.size); r.classes.add(simple(b.cls)); r.by.addAll(by);
        }
        // events: a handler whose event nobody makes
        Set<String> fired = new HashSet<>(), oldFired = new HashSet<>();
        for (Body b : live) for (String m : b.made) fired.addAll(anc(bridgeUp, bridgeAnc, m));
        for (Body b : mods) for (String m : b.made) fired.addAll(anc(bridgeUp, bridgeAnc, m));
        for (Body b : world) for (String m : b.made) oldFired.addAll(anc(worldUp, worldAnc, m));
        for (Body b : mods) {
            if (!b.notes.contains("event")) continue;
            String e = b.sig.desc.replaceAll("^\\(L([^;]+);\\)V$", "$1");
            if (fired.contains(e) || !oldFired.contains(e)) continue;
            Row r = rows.computeIfAbsent(e, k -> new Row("event", e, "", "", new TreeMap<>(), new int[1], new TreeSet<>(), new TreeSet<>(), false));
            r.jars.merge(jarOf.get(b.cls), 1, Integer::sum); r.size[0] = Math.max(r.size[0], b.size); r.classes.add(simple(b.cls) + "." + b.sig.name);
        }

        var lines = new ArrayList<>(List.of("kind\towner\tname\tmcp_name\tdesc\tnamed\tlargest_body\tmods\tmod_classes\tcalled_in_1.12.2_by"));
        rows.values().stream().sorted(Comparator.comparingInt((Row r) -> -r.size[0])).forEach(r -> lines.add(String.join("\t", r.kind, r.owner, r.name, mcp(r.name), r.desc,
                r.named ? "named" : "", "" + r.size[0], r.jars.toString(), some(r.classes, 8), some(r.by, 5))));
        if (out.getParent() != null) Files.createDirectories(out.getParent());
        Files.write(out, lines);
        System.out.printf("%d bridge methods (%d reached), %d mod methods in %d jars: %d hooks and %d events never called -> %s%n", bridge.size(), live.size(), mods.size(), jars.size(),
                rows.values().stream().filter(r -> r.kind.equals("hook")).count(), rows.values().stream().filter(r -> r.kind.equals("event")).count(), out);
    }

    /** The bridge's methods that something reaches: its own code, what the mods call, and on from there. */
    List<Body> live() {
        Map<Sig, List<Body>> bySig = new HashMap<>();
        for (Body b : bridge) bySig.computeIfAbsent(b.sig, k -> new ArrayList<>()).add(b);
        Set<String> old = new HashSet<>();
        for (Body b : world) old.add(b.cls + b.sig);
        Set<Body> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        Deque<Body> todo = new ArrayDeque<>();
        for (Body b : bridge) // a copy of a 1.12.2 method waits for a caller, everything else is the bridge's own
            if (!b.sig.name.startsWith("lambda$") && !old.contains(b.cls + b.sig) && seen.add(b)) todo.add(b);
        for (Body b : bridge) if (b.sig.name.startsWith("<") && seen.add(b)) todo.add(b);
        for (Body b : mods) { // not a mod's super call: that only runs when its own hook does
            b.virtual.forEach((s, o) -> reach(bySig, s, o, seen, todo));
            b.direct.forEach((s, o) -> { if (!s.equals(b.sig)) reach(bySig, s, o, seen, todo); });
        }
        while (!todo.isEmpty()) {
            Body b = todo.poll();
            b.virtual.forEach((s, o) -> reach(bySig, s, o, seen, todo));
            b.direct.forEach((s, o) -> reach(bySig, s, o, seen, todo));
        }
        return List.copyOf(seen);
    }

    void reach(Map<Sig, List<Body>> bySig, Sig s, Set<String> owners, Set<Body> seen, Deque<Body> todo) {
        for (Body t : bySig.getOrDefault(s, List.of())) {
            if (seen.contains(t)) continue;
            if (hits(owners, anc(bridgeUp, bridgeAnc, t.cls)) || owners.stream().anyMatch(o -> anc(bridgeUp, bridgeAnc, o).contains(t.cls))) { seen.add(t); todo.add(t); }
        }
    }

    static Map<Sig, Set<String>> calls(List<Body> bodies) {
        Map<Sig, Set<String>> m = new HashMap<>();
        for (Body b : bodies) b.virtual.forEach((s, o) -> m.computeIfAbsent(s, k -> new HashSet<>()).addAll(o));
        return m;
    }

    static boolean hits(Set<String> owners, Set<String> ancestors) { return owners != null && !Collections.disjoint(owners, ancestors); }

    /** The class itself and everything above it, nearest first. */
    static Set<String> anc(Map<String, List<String>> up, Map<String, Set<String>> cache, String c) {
        Set<String> known = cache.get(c);
        if (known != null) return known;
        Set<String> all = new LinkedHashSet<>(List.of(c));
        Deque<String> q = new ArrayDeque<>(all);
        while (!q.isEmpty()) for (String p : up.getOrDefault(q.poll(), List.of())) if (all.add(p)) q.add(p);
        cache.put(c, all);
        return all;
    }

    String mcp(String n) { return an.srgToMcp.getOrDefault(n, n); }
    static String simple(String c) { return c.substring(c.lastIndexOf('/') + 1); }
    static String some(Set<String> s, int n) { return s.stream().limit(n).collect(Collectors.joining(", ")) + (s.size() > n ? " +" + (s.size() - n) : ""); }
    /** The bridge's copy of a class under its 1.12.2 name (Forge's own jar uses obfuscated Minecraft names). */
    String name(String c) { c = c.replace(PRE, ""); return an.remapClass(c); }
    String desc(String d) { return an.remapDesc(d.replace(PRE, "")); }

    void read(Path jar, List<Body> into, Map<String, List<String>> up, String only) throws Exception {
        try (var in = new ZipInputStream(Files.newInputStream(jar))) { read(in, into, up, only); }
    }

    void read(ZipInputStream z, List<Body> into, Map<String, List<String>> up, String only) throws Exception {
        for (ZipEntry e; (e = z.getNextEntry()) != null; ) {
            if (e.getName().endsWith(".jar")) read(new ZipInputStream(new ByteArrayInputStream(z.readAllBytes())), into, up, only);
            if (!e.getName().endsWith(".class") || !e.getName().startsWith(only) || e.getName().startsWith("META-INF/")) continue;
            ClassModel cm = ClassFile.of().parse(z.readAllBytes());
            String cls = name(cm.thisClass().asInternalName());
            if (up.containsKey(cls)) continue; // the same class in a second jar
            var parents = new ArrayList<String>();
            cm.superclass().ifPresent(s -> parents.add(name(s.asInternalName())));
            cm.interfaces().forEach(i -> parents.add(name(i.asInternalName())));
            up.put(cls, parents);
            for (MethodModel m : cm.methods()) into.add(body(cls, m));
        }
    }

    Body body(String cls, MethodModel m) {
        var notes = new ArrayList<String>();
        if (m.flags().has(AccessFlag.STATIC)) notes.add("static");
        m.findAttribute(Attributes.runtimeVisibleAnnotations()).ifPresent(v -> v.annotations().forEach(x -> { if (x.className().stringValue().endsWith("/SubscribeEvent;")) notes.add("event"); }));
        Map<Sig, Set<String>> virtual = new HashMap<>(), direct = new HashMap<>();
        Set<String> made = new HashSet<>(), text = new HashSet<>();
        int[] size = new int[1];
        m.code().ifPresent(code -> { for (CodeElement el : code) {
            if (el instanceof Instruction) size[0]++;
            switch (el) {
                case InvokeInstruction i -> add(i.opcode() == Opcode.INVOKESPECIAL || i.opcode() == Opcode.INVOKESTATIC ? direct : virtual, i.owner().asInternalName(), i.name().stringValue(), i.type().stringValue());
                case InvokeDynamicInstruction i -> i.invokedynamic().bootstrap().arguments().forEach(x -> {
                    if (x instanceof MethodHandleEntry h && h.reference() instanceof MemberRefEntry r && !(r instanceof FieldRefEntry))
                        add(h.kind() == 5 || h.kind() == 9 ? virtual : direct, r.owner().asInternalName(), r.name().stringValue(), r.type().stringValue());
                    if (x instanceof MethodHandleEntry h && h.kind() == 8) made.add(name(h.reference().owner().asInternalName()));
                });
                case NewObjectInstruction i -> made.add(name(i.className().asInternalName()));
                case ConstantInstruction i when i.constantValue() instanceof String s -> text.add(s);
                default -> {}
            }
        } });
        return new Body(cls, new Sig(m.methodName().stringValue(), desc(m.methodType().stringValue())), virtual, direct, made, text, size[0], notes);
    }

    void add(Map<Sig, Set<String>> to, String owner, String n, String d) { to.computeIfAbsent(new Sig(n, desc(d)), k -> new HashSet<>(2)).add(name(owner)); }
}
