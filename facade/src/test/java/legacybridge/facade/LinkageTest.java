package legacybridge.facade;

import legacybridge.core.remap.LegacyRelocator;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * The key Tier 2 evidence: relocates every class of the real target jars (read in place) and
 * resolves every field/method reference and every legacy-API override against the compiled
 * facade + JDK + libraries, using JVM resolution rules. A pass means the JVM would not throw
 * NoClassDefFoundError / NoSuchMethodError / NoSuchFieldError / IncompatibleClassChangeError
 * for anything the mods reference. (It says nothing about whether stubs *behave* correctly.)
 */
class LinkageTest {

    final Map<String, ClassNode> mods = new HashMap<>();
    final Map<String, Optional<ClassNode>> external = new HashMap<>();
    /** Forge-patched 1.12.2 classes, relocated: the ground truth for which legacy methods mods override. */
    final Map<String, ClassNode> legacyWorld = new HashMap<>();
    final Map<String, List<String>> problems = new TreeMap<>(); // kind -> messages
    int checkedRefs, checkedOverrides;

    @Test
    void allModReferencesLinkAgainstFacade() throws IOException {
        link(Path.of(System.getProperty("legacybridge.modsDir", ".")));
    }

    /** IC2 Classic + Gravisuit Classic (D21): a separate set (same ic2 classes as IC2 Experimental), so it is linked on its own with its own ceiling. */
    @Test
    void classicSetLinksAgainstFacade() throws IOException {
        link(Path.of(System.getProperty("legacybridge.modsDir", ".")).resolve("legacy-classic"));
    }

    private void add(byte[] modClass) {
        ClassNode cn = new ClassNode();
        new ClassReader(LegacyRelocator.transform(modClass)).accept(cn, ClassReader.SKIP_FRAMES);
        mods.put(cn.name, cn);
    }

    private void link(Path dir) throws IOException {
        boolean classic = dir.getFileName().toString().equals("legacy-classic");
        assumeTrue(Files.isDirectory(dir), "no " + dir + "; skipping");
        List<Path> jars;
        try (var s = Files.list(dir)) { jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList(); }
        assumeTrue(!jars.isEmpty(), "no mod jars present; skipping");

        // as at run time: @Optional interfaces/methods of mods that aren't there are stripped (ProjectE's IBauble items)
        Set<String> present = Set.of("forge", "minecraft", "ic2", "ic2-classic-spmod", "projecte", "projectex", "mantle", "tconstruct", "compactsolars", "gravisuite", "energyconverters",
                "buildcraftcore", "buildcraftlib", "buildcrafttransport", "buildcraftbuilders", "buildcraftsilicon", "buildcraftfactory", "buildcraftenergy", "buildcraftrobotics", "buildcraftcompat");
        Set<String> thaum = Set.of("thaumcraft", "baubles"); // only in the main set
        LegacyRelocator.modPresent = id -> present.contains(id) || (!classic && thaum.contains(id));
        for (Path j : jars) {
            try (ZipFile z = new ZipFile(j.toFile())) {
                for (var e : Collections.list(z.entries())) {
                    if (e.getName().endsWith(".jar")) { // a library inside the mod (CodeChickenLib's codechicken/asm)
                        var in = new java.util.zip.ZipInputStream(z.getInputStream(e));
                        for (var n = in.getNextEntry(); n != null; n = in.getNextEntry()) if (n.getName().endsWith(".class")) add(in.readAllBytes());
                    } else if (e.getName().endsWith(".class")) add(z.getInputStream(e).readAllBytes());
                }
            }
        }
        Path patched = Path.of(System.getProperty("legacybridge.cacheDir", ".cache")).resolve("mc-1.12.2-forge-patched.jar");
        if (Files.exists(patched)) {
            try (ZipFile z = new ZipFile(patched.toFile())) {
                for (var e : Collections.list(z.entries())) {
                    if (!e.getName().endsWith(".class")) continue;
                    ClassNode cn = new ClassNode();
                    new ClassReader(LegacyRelocator.transform(z.getInputStream(e).readAllBytes())).accept(cn, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES);
                    legacyWorld.put(cn.name, cn);
                }
            }
        } else {
            System.out.println("WARNING: " + patched + " absent; override check limited to func_* names");
        }
        for (ClassNode cn : mods.values()) checkClass(cn);

        System.out.printf("linkage: %d mod classes, %d references and %d overrides checked%n", mods.size(), checkedRefs, checkedOverrides);
        problems.forEach((k, v) -> {
            System.out.printf("  %s: %d%n", k, v.size());
            v.stream().distinct().limit(Integer.getInteger("legacybridge.linkageLines", 15)).forEach(m -> System.out.println("      " + m));
        });
        // Known, documented gaps are listed in KNOWN_ISSUES.md; everything else must link.
        List<String> unexpected = new ArrayList<>();
        problems.forEach((k, v) -> v.stream().filter(m -> !knownGap(m) && !(classic && classicKnownGap(m))).forEach(m -> unexpected.add(k + ": " + m)));
        if (classic) {
            // IC2 Classic's optional integrations (GregTech, Forestry, ...) are not targets; only the Classic ceiling counts.
            System.out.printf("linkage: IC2 Classic set gaps %d (ceiling %d)%n", unexpected.stream().distinct().count(), CLASSIC_GAP_CEILING);
            assertTrue(unexpected.stream().distinct().count() <= CLASSIC_GAP_CEILING, "IC2 Classic set linkage gaps grew; lower CLASSIC_GAP_CEILING only as gaps close");
            return;
        }
        // BuildCraft (added 2026-11-04, DECISIONS D14) isn't covered yet: its gaps may only shrink (ratchet).
        List<String> buildcraft = unexpected.stream().distinct().filter(m -> m.contains("buildcraft/")).toList();
        // Tinkers' Construct + Mantle (added 2026-11-14): same ratchet.
        List<String> tinkers = unexpected.stream().distinct().filter(m -> m.contains("slimeknights/")).toList();
        // Thaumcraft 6 (its bundled GLE/CodeChicken/scala-using client code and own SRG-named helpers) and Baubles (added 2026-11-24): own ratchets.
        List<String> thaumcraft = unexpected.stream().distinct().filter(m -> m.contains("thaumcraft/") || m.contains("sasmaster/")).toList();
        List<String> baubles = unexpected.stream().distinct().filter(m -> m.contains("baubles/") && !thaumcraft.contains(m)).toList();
        // iChunUtil (added 2026-11-26): authlib's session service (renamed in modern authlib; only iChun's other mods call setGameProfileLookupService) and the optional Morph mod's API. CodeChickenLib has no ceiling: it must link fully.
        List<String> ichunutil = unexpected.stream().distinct().filter(m -> m.contains("me/ichun/")).toList();
        // Chickens + Roost (added 2026-12-04): their optional JEI (old API), Waila and The One Probe plugins, which only load when those mods are present, and one jopt-simple helper in ChickensMod.
        List<String> chickens = unexpected.stream().distinct().filter(m -> m.contains("setycz/chickens") || m.contains("timwoodcreates/roost")).toList();
        // UniDict + WanionLib (added 2026-12-05): ~25 integrations for mods we do not run (Railcraft, Mekanism...) are never loaded (Loader.isModLoaded is false), plus WanionLib's GUI/client code.
        List<String> unidict = unexpected.stream().distinct().filter(m -> m.contains("wanion/")).toList();
        // The Aether (added 2026-12-19): only its optional CraftTweaker/Reskillable/Colytra integrations.
        List<String> aether = unexpected.stream().distinct().filter(m -> m.contains("gildedgames/the_aether")).toList();
        List<String> rest = unexpected.stream().distinct().filter(m -> !aether.contains(m) && !m.contains("buildcraft/") && !m.contains("slimeknights/") && !thaumcraft.contains(m) && !baubles.contains(m) && !ichunutil.contains(m) && !unidict.contains(m) && !chickens.contains(m)).toList();
        System.out.printf("linkage: UniDict/WanionLib gaps %d (ceiling %d)%n", unidict.size(), UNIDICT_GAP_CEILING);
        assertTrue(unidict.size() <= UNIDICT_GAP_CEILING, "UniDict/WanionLib linkage gaps grew to " + unidict.size() + "; lower UNIDICT_GAP_CEILING only as gaps close");
        System.out.printf("linkage: Chickens/Roost gaps %d (ceiling %d)%n", chickens.size(), CHICKENS_GAP_CEILING);
        assertTrue(chickens.size() <= CHICKENS_GAP_CEILING, "Chickens/Roost linkage gaps grew to " + chickens.size() + "; lower CHICKENS_GAP_CEILING only as gaps close");
        System.out.printf("linkage: BuildCraft gaps %d (ceiling %d)%n", buildcraft.size(), BUILDCRAFT_GAP_CEILING);
        assertTrue(buildcraft.size() <= BUILDCRAFT_GAP_CEILING, "BuildCraft linkage gaps grew to " + buildcraft.size() + "; lower BUILDCRAFT_GAP_CEILING only as gaps close");
        System.out.printf("linkage: Tinkers/Mantle gaps %d (ceiling %d)%n", tinkers.size(), TINKERS_GAP_CEILING);
        assertTrue(tinkers.size() <= TINKERS_GAP_CEILING, "Tinkers/Mantle linkage gaps grew to " + tinkers.size() + "; lower TINKERS_GAP_CEILING only as gaps close");
        System.out.printf("linkage: Thaumcraft gaps %d (ceiling %d)%n", thaumcraft.size(), THAUMCRAFT_GAP_CEILING);
        assertTrue(thaumcraft.size() <= THAUMCRAFT_GAP_CEILING, "Thaumcraft linkage gaps grew to " + thaumcraft + "; lower THAUMCRAFT_GAP_CEILING only as gaps close");
        System.out.printf("linkage: Baubles gaps %d (ceiling %d)%n", baubles.size(), BAUBLES_GAP_CEILING);
        assertTrue(baubles.size() <= BAUBLES_GAP_CEILING, "Baubles linkage gaps grew to " + baubles.size() + "; lower BAUBLES_GAP_CEILING only as gaps close");
        System.out.printf("linkage: Aether gaps %d (ceiling %d)%n", aether.size(), AETHER_GAP_CEILING);
        assertTrue(aether.size() <= AETHER_GAP_CEILING, "Aether linkage gaps grew to " + aether.size() + "; lower AETHER_GAP_CEILING only as gaps close");
        System.out.printf("linkage: iChunUtil gaps %d (ceiling %d)%n", ichunutil.size(), ICHUNUTIL_GAP_CEILING);
        assertTrue(ichunutil.size() <= ICHUNUTIL_GAP_CEILING, "iChunUtil linkage gaps grew to " + ichunutil.size() + "; lower ICHUNUTIL_GAP_CEILING only as gaps close");
        assertEquals(List.of(), rest.stream().limit(Integer.getInteger("legacybridge.linkageLines", 30)).toList(), rest.size() + " unexpected linkage problems");
    }

    /** UniDict + WanionLib: integrations for mods we do not run and WanionLib's client GUI classes. Never raise. */
    static final int UNIDICT_GAP_CEILING = 153;
    /** Lower this as IC2 Classic + Gravisuit Classic gaps are closed; never raise it. */
    static final int CLASSIC_GAP_CEILING = 0;
    /** Lower this as BuildCraft gaps are closed; never raise it. */
    static final int BUILDCRAFT_GAP_CEILING = 38;
    /** Lower this as Thaumcraft gaps are closed (client mob renderers, bundled GLE/scala, own SRG-named tree helpers); never raise it. */
    static final int THAUMCRAFT_GAP_CEILING = 0;
    /** Baubles: KeyHandler calls a PacketOpenBaublesInventory(EntityPlayer) constructor the jar itself lacks (client key press only). Never raise. */
    static final int BAUBLES_GAP_CEILING = 1;
    /** Chickens + Roost: optional JEI/Waila/TOP plugin classes and one jopt-simple helper. Never raise. */
    static final int CHICKENS_GAP_CEILING = 20;
    /** iChunUtil: authlib MinecraftSessionService / YggdrasilAuthenticationService (gone from modern authlib; used by setGameProfileLookupService, which nothing in iChunUtil calls) and the optional Morph API. Never raise. */
    static final int ICHUNUTIL_GAP_CEILING = 7;
    /** The Aether: its optional CraftTweaker, Reskillable and Colytra integrations (load only with those mods). Never raise. */
    static final int AETHER_GAP_CEILING = 11;
    /** Lower this as Tinkers' Construct / Mantle gaps are closed; never raise it. */
    static final int TINKERS_GAP_CEILING = 0;

    /** Gaps we know about and have deliberately not covered yet (each must be in KNOWN_ISSUES.md). */
    static boolean knownGap(String msg) {
        // Optional third-party energy APIs (Tesla, RedstoneFlux): Energy Converters loads those classes only when the respective mods exist, as in 1.12.2.
        if (msg.contains("net/darkhax/tesla/") || msg.contains("cofh/redstoneflux/")) return true;
        // K6: JEI 4 internals past its API (mezz/jei/startup, transfer, ...; the API itself is relocated and must link).
        // Allowed ONLY from IC2's JEI plugin package, which is loaded solely by the JEI bridge.
        if (msg.startsWith("mezz/jei/") && msg.contains("(from ic2/jeiIntegration/") ) return true;
        if (msg.startsWith("mezz/jei/") && msg.contains("(supertype of ic2/jeiIntegration/")) return true;
        // EnderStorage's JEI plugin package, loaded only by JEI.
        if (msg.contains("mezz/jei/") && (msg.contains("(from codechicken/enderstorage/plugin/jei/") || msg.contains("(supertype of codechicken/enderstorage/plugin/jei/"))) return true;
        // GraviSuite's @JEIPlugin class, likewise only loaded by JEI.
        if (msg.startsWith("mezz/jei/") && msg.contains(" com/chocohead/gravisuite/JEICompat)")) return true;
        // K39: look-at info mods (Waila, The One Probe) aren't there; a mod's classes for them load only when they are.
        if (msg.startsWith("mcp/mobius/waila/api/") || msg.startsWith("mcjty/theoneprobe/api/")) return true;
        // Hatchery's Chickens helper is @Optional for that mod's id in its old versions ("com.setycz.chickens.ChickensMod"), so 1.12.2 strips it too.
        if (msg.contains("com/gendeathrow/hatchery/modaddons/ChickensHelper")) return true;
        // K20: Tinkers'/Mantle's optional integrations, each loaded only when that mod is present (Waila, The One Probe, Quark)
        // or by the JEI bridge (their @JEIPlugin classes; JEI 4 API gaps there are JEI-plugin work), and configurate's Guice mapper.
        if (msg.contains("(from slimeknights/tconstruct/plugin/") || msg.contains("(supertype of slimeknights/tconstruct/plugin/")) return true;
        if (msg.contains("mezz/jei/") && msg.contains("slimeknights/mantle/util/JeiPlugin")) return true;
        if (msg.startsWith("vazkii/quark/api/") && msg.contains("slimeknights/")) return true;
        if (msg.startsWith("com/google/inject/") && msg.contains("slimeknights/mantle/configurate/")) return true;
        // ProjectE's CraftTweaker integration (loaded only when CraftTweaker is there) and its shaded math3 classes the jar itself leaves out (never loaded)
        if (msg.contains("(from moze_intel/projecte/integration/crafttweaker/") || msg.contains("(supertype of moze_intel/projecte/integration/crafttweaker/") || msg.contains("(from moze_intel/projecte/emc/mappers/CraftTweakerRecipeMapper")) return true;
        if (msg.contains("(from moze_intel/projecte/shaded/")) return true;
        // CustomMobSpawner's shaded log4j 1 can log by mail or JMS, which needs libraries 1.12.2 didn't have either
        if ((msg.contains("javax/mail/") || msg.contains("javax/jms/")) && msg.contains("org/apachev1/log4j/")) return true;
        // CraftTweaker isn't there; a mod's classes for it load only when it is
        if (msg.startsWith("crafttweaker/")) return true;
        // CodeChickenLib's ASM library is also a launch tweaker for 1.7: nothing loads that class
        if (msg.contains("(supertype of codechicken/asm/internal/Tweaker)")) return true;
        // OpenBlocks' OpenPeripheral/ComputerCraft adapters and its NEI plugin, each loaded only when those mods are there
        if (msg.contains("(from openblocks/integration/") || msg.contains("(supertype of openblocks/integration/") || msg.startsWith("codechicken/nei/")) return true;
        // Logistics Pipes: its helpers for mods that aren't there (each loaded only with its mod), its class patcher (Minecraft's half isn't run), debug windows, and Kotlin's probes for newer Java
        for (String m : new String[] {"mcmultipart/", "li/cil/oc/", "com/jaquadro/minecraft/storagedrawers/", "pl/asie/charset/", "appeng/api/", "cofh/", "logisticspipes/kotlin/jdk7/", "logisticspipes/kotlin/internal/jdk", "logisticspipes/kotlin/internal/jre"}) if (msg.startsWith(m)) return true;
        for (String m : new String[] {"logisticspipes/proxy/td/", "logisticspipes/proxy/te/", "logisticspipes/proxy/ic/", "logisticspipes/proxy/ic2/", "logisticspipes/proxy/cc/", "logisticspipes/proxy/endercore/", "logisticspipes/asm/", "network/rs485/debug/", "network/rs485/logisticspipes/proxy/mcmp/subproxy/"}) if (msg.contains("(from " + m) || msg.contains("(supertype of " + m)) return true;
        // K6: optional BuildCraft fluid integration (guarded by isModLoaded checks in IC2).
        if (msg.startsWith("buildcraft/")) return true;
        return false;
    }

    /** IC2 Classic's optional integrations (each loaded only when that mod or JEI is present, as in 1.12.2) and jopt-simple (on the game's classpath, not the test's). */
    static boolean classicKnownGap(String msg) {
        for (String m : new String[] {"mcjty/theoneprobe/", "flyingperson/BetterPipes/", "forestry/", "trinsdar/ic2c_extras/", "joptsimple/", "ic2/topIntigration/", "ic2/fsIntigration/", "ic2/bcIntigration/",
                "ic2/bobIntigration/", "ic2/jeiIntigration/", "trinsdar/gravisuit/compat/", "trinsdar/gravisuit/util/JeiPlugin", "mezz/jei/plugins/", "AddonModifier", "loadBaubles"})
            if (msg.contains(m)) return true;
        return false;
    }

    /** Does any legacy (patched 1.12.2) ancestor of this mod class declare name+desc? */
    boolean legacyDeclares(ClassNode start, String name, String desc) {
        Deque<String> q = new ArrayDeque<>(start.interfaces);
        if (start.superName != null) q.add(start.superName);
        Set<String> seen = new HashSet<>();
        while (!q.isEmpty()) {
            String c = q.poll();
            if (!seen.add(c)) continue;
            ClassNode cn = mods.containsKey(c) ? mods.get(c) : legacyWorld.get(c);
            if (cn == null) continue;
            if (legacyWorld.containsKey(c))
                for (MethodNode mm : cn.methods)
                    if (mm.name.equals(name) && (desc == null || mm.desc.equals(desc)) && (mm.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0) return true;
            q.addAll(cn.interfaces);
            if (cn.superName != null) q.add(cn.superName);
        }
        return false;
    }

    void problem(String kind, String msg) { problems.computeIfAbsent(kind, k -> new ArrayList<>()).add(msg); }

    // ------------------------------------------------------------------ class lookup

    ClassNode lookup(String name) {
        if (name.startsWith("[")) name = "java/lang/Object"; // array receiver: Object's methods (clone etc.)
        ClassNode m = mods.get(name);
        if (m != null) return m;
        return external.computeIfAbsent(name, n -> {
            try (InputStream in = ClassLoader.getSystemResourceAsStream(n + ".class")) {
                InputStream src = in != null ? in : LinkageTest.class.getClassLoader().getResourceAsStream(n + ".class");
                if (src == null) return Optional.empty();
                try (src) {
                    ClassNode cn = new ClassNode();
                    new ClassReader(src.readAllBytes()).accept(cn, ClassReader.SKIP_CODE | ClassReader.SKIP_FRAMES);
                    return Optional.of(cn);
                }
            } catch (IOException ex) { return Optional.empty(); }
        }).orElse(null);
    }

    // ------------------------------------------------------------------ resolution (JVMS 5.4.3)

    /** Field: own, then superinterfaces (recursively), then superclass. */
    FieldNode resolveField(String owner, String name, String desc, Set<String> seen) {
        ClassNode c = lookup(owner);
        if (c == null || !seen.add(owner)) return null;
        for (FieldNode f : c.fields) if (f.name.equals(name) && f.desc.equals(desc)) return f;
        for (String i : c.interfaces) { FieldNode f = resolveField(i, name, desc, seen); if (f != null) return f; }
        return c.superName == null ? null : resolveField(c.superName, name, desc, seen);
    }

    /** Method: class chain first, then all superinterfaces. */
    MethodNode resolveMethod(String owner, String name, String desc) {
        if (name.equals("<init>") || name.equals("<clinit>")) { // constructors are not inherited: only the named class counts
            ClassNode cn = lookup(owner);
            if (cn != null) for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
            return null;
        }
        for (String c = owner; c != null; ) {
            ClassNode cn = lookup(c);
            if (cn == null) return null;
            for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
            c = cn.superName;
        }
        Deque<String> q = new ArrayDeque<>(List.of(owner));
        Set<String> seen = new HashSet<>();
        while (!q.isEmpty()) {
            ClassNode cn = lookup(q.poll());
            if (cn == null || !seen.add(cn.name)) continue;
            if ((cn.access & Opcodes.ACC_INTERFACE) != 0)
                for (MethodNode m : cn.methods) if (m.name.equals(name) && m.desc.equals(desc)) return m;
            q.addAll(cn.interfaces);
            if (cn.superName != null) q.add(cn.superName);
        }
        return null;
    }

    // ------------------------------------------------------------------ checks

    void checkClass(ClassNode cn) {
        List<String> supers = new ArrayList<>(cn.interfaces);
        if (cn.superName != null) supers.add(cn.superName);
        for (String s : supers) if (lookup(s) == null) problem("missing class", s + "  (supertype of " + cn.name + ")");

        // an event listener class is read by reflection when it registers: one unknown type in any method's signature fails the whole class (Portal Gun's client, 17 Dec)
        if (cn.methods.stream().anyMatch(m -> m.visibleAnnotations != null && m.visibleAnnotations.stream().anyMatch(an -> an.desc.endsWith("/SubscribeEvent;"))))
            for (MethodNode m : cn.methods) {
                for (var t : org.objectweb.asm.Type.getArgumentTypes(m.desc)) checkClassRef(cn, t.getDescriptor());
                checkClassRef(cn, org.objectweb.asm.Type.getReturnType(m.desc).getDescriptor());
            }

        for (MethodNode m : cn.methods) {
            checkOverride(cn, m);
            if (m.instructions == null) continue;
            for (AbstractInsnNode insn : m.instructions) {
                switch (insn) {
                    case MethodInsnNode mi -> checkMethodRef(cn, mi.owner, mi.name, mi.desc, mi.getOpcode() == Opcodes.INVOKESTATIC);
                    case FieldInsnNode fi -> checkFieldRef(cn, fi.owner, fi.name, fi.desc,
                            fi.getOpcode() == Opcodes.GETSTATIC || fi.getOpcode() == Opcodes.PUTSTATIC);
                    case TypeInsnNode ti -> checkClassRef(cn, ti.desc);
                    case LdcInsnNode ldc when ldc.cst instanceof org.objectweb.asm.Type t && t.getSort() == org.objectweb.asm.Type.OBJECT -> checkClassRef(cn, t.getInternalName());
                    case InvokeDynamicInsnNode id -> {
                        for (Object arg : id.bsmArgs)
                            if (arg instanceof Handle h) {
                                boolean field = h.getTag() <= Opcodes.H_PUTSTATIC;
                                boolean st = h.getTag() == Opcodes.H_INVOKESTATIC || h.getTag() == Opcodes.H_GETSTATIC || h.getTag() == Opcodes.H_PUTSTATIC;
                                if (field) checkFieldRef(cn, h.getOwner(), h.getName(), h.getDesc(), st);
                                else checkMethodRef(cn, h.getOwner(), h.getName(), h.getDesc(), st);
                            }
                    }
                    default -> {}
                }
            }
        }
    }

    void checkClassRef(ClassNode from, String type) {
        String t = type;
        while (t.startsWith("[")) t = t.substring(1);
        if (t.startsWith("L")) t = t.substring(1, t.length() - 1);
        if (t.length() == 1) return;
        if (lookup(t) == null) problem("missing class", t + "  (from " + from.name + ")");
    }

    void checkMethodRef(ClassNode from, String owner, String name, String desc, boolean isStatic) {
        checkedRefs++;
        if (lookup(owner) == null) { problem("missing class", owner + "  (from " + from.name + ")"); return; }
        MethodNode m = resolveMethod(owner, name, desc);
        if (m == null) {
            // invokevirtual on mod abstract classes may target interface methods that the class declares abstractly via the facade
            problem("missing method", owner + "." + name + desc + "  (from " + from.name + ")");
            return;
        }
        boolean st = (m.access & Opcodes.ACC_STATIC) != 0;
        if (st != isStatic) problem("static mismatch", owner + "." + name + desc + "  (from " + from.name + ")");
    }

    void checkFieldRef(ClassNode from, String owner, String name, String desc, boolean isStatic) {
        checkedRefs++;
        if (lookup(owner) == null) { problem("missing class", owner + "  (from " + from.name + ")"); return; }
        FieldNode f = resolveField(owner, name, desc, new HashSet<>());
        if (f == null) { problem("missing field", owner + "." + name + ":" + desc + "  (from " + from.name + ")"); return; }
        if (((f.access & Opcodes.ACC_STATIC) != 0) != isStatic) problem("static mismatch", owner + "." + name + "  (from " + from.name + ")");
    }

    /**
     * A mod method that overrides a legacy API method (vanilla func_* or a Forge hook such as
     * hasTileEntity) is a callback the engine side must be able to reach. If no facade ancestor
     * declares exactly that name+descriptor, the override would silently never be called.
     */
    void checkOverride(ClassNode cn, MethodNode m) {
        if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0 || m.name.startsWith("<")) return;
        // a func_ method is an override only if a 1.12.2 ancestor has that name; otherwise it is the mod's own SRG-named helper (Thaumcraft's bat renderers)
        boolean overridesLegacy = (m.name.startsWith("func_") && legacyDeclares(cn, m.name, null)) || legacyDeclares(cn, m.name, m.desc);
        if (!overridesLegacy) return;
        checkedOverrides++;
        List<String> ancestors = new ArrayList<>(cn.interfaces);
        if (cn.superName != null) ancestors.add(cn.superName);
        for (String a : ancestors) if (resolveMethod(a, m.name, m.desc) != null) return;
        problem("override target missing", cn.name + "." + m.name + m.desc);
    }
}
