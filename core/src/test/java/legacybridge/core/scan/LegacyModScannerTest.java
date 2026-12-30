package legacybridge.core.scan;

import legacybridge.core.scan.LegacyModScanner.Dependency;
import legacybridge.core.scan.LegacyModScanner.ModDeclaration;
import legacybridge.core.scan.LegacyModScanner.ScanResult;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

class LegacyModScannerTest {

    @Test
    void parsesFmlDependencyStrings() {
        List<Dependency> d = Dependency.parse("required-after:forge@[14.23.0.2491,);required-after:ic2@[2.8,);after:jei");
        assertEquals(List.of(
                new Dependency("after", true, "forge", "[14.23.0.2491,)"),
                new Dependency("after", true, "ic2", "[2.8,)"),
                new Dependency("after", false, "jei", "")), d);
    }

    @Test
    void parsesBothMcmodInfoShapes() {
        var bare = LegacyModScanner.parseMcmodInfo(stream("[{\"modid\":\"a\"}]"));
        var v2 = LegacyModScanner.parseMcmodInfo(stream("{\"modListVersion\":2,\"modList\":[{\"modid\":\"b\"}]}"));
        var broken = LegacyModScanner.parseMcmodInfo(stream("[{\"modid\": \"c\", \"description\": \"line\nbreak\"}"));
        assertEquals("a", bare.getFirst().get("modid").getAsString());
        assertEquals("b", v2.getFirst().get("modid").getAsString());
        assertNotNull(broken); // tolerated, like FML 1.12
    }

    private static ByteArrayInputStream stream(String s) { return new ByteArrayInputStream(s.getBytes(StandardCharsets.UTF_8)); }

    // ---- against the real jars (skipped if absent)

    private static Optional<Path> jar(String containsLower) throws IOException {
        Path dir = Path.of(System.getProperty("legacybridge.modsDir", "."));
        try (var s = Files.list(dir)) {
            return s.filter(p -> p.getFileName().toString().toLowerCase().contains(containsLower) && p.toString().endsWith(".jar")).findFirst();
        }
    }

    @Test
    void scansIc2() throws IOException {
        Optional<Path> j = jar("industrialcraft");
        assumeTrue(j.isPresent(), "IC2 jar not present");
        ScanResult r = LegacyModScanner.scan(j.get());
        assertEquals(1, r.mods().size());
        ModDeclaration m = r.mods().getFirst();
        assertEquals("ic2/core/IC2", m.className());
        assertEquals("ic2", m.modId());
        assertEquals(Optional.of("de041f9f6187debbc77034a344134053277aa3b0"), m.string("certificateFingerprint"));
        assertTrue(r.signed(), "IC2 jar is signed");
        assertFalse(m.eventHandlerMethods().isEmpty(), "IC2 has @EventHandler lifecycle methods");
        assertTrue(r.infoFor("ic2").isPresent());
        assertEquals(1791, r.classCount());
        assertTrue(r.packages().contains("ic2.core"));
        assertTrue(r.packages().contains("ic2.api.energy"));
        System.out.println("IC2 @EventHandler methods: " + m.eventHandlerMethods());
        System.out.println("IC2 @Instance fields: " + m.instanceFields());
        System.out.println("IC2 @SidedProxy: " + r.proxies());
        System.out.println("IC2 @EventBusSubscriber: " + r.subscribers());
    }

    @Test
    void scansCompactSolarsAndGraviSuiteDependencies() throws IOException {
        Optional<Path> cs = jar("compactsolars");
        Optional<Path> gs = jar("gravitation");
        assumeTrue(cs.isPresent() && gs.isPresent(), "jars not present");
        ModDeclaration c = LegacyModScanner.scan(cs.get()).mods().getFirst();
        ModDeclaration g = LegacyModScanner.scan(gs.get()).mods().getFirst();
        assertEquals("compactsolars", c.modId());
        assertEquals("gravisuite", g.modId());
        assertTrue(c.dependencies().stream().anyMatch(d -> d.required() && d.modId().equals("ic2")));
        assertTrue(g.dependencies().stream().anyMatch(d -> d.required() && d.modId().equals("ic2")));
        assertFalse(LegacyModScanner.scan(cs.get()).signed());
        System.out.println("CompactSolars handlers: " + c.eventHandlerMethods() + " proxies: " + LegacyModScanner.scan(cs.get()).proxies());
        System.out.println("GraviSuite handlers: " + g.eventHandlerMethods() + " proxies: " + LegacyModScanner.scan(gs.get()).proxies());
    }

    /** A loading plugin's container class names its mod id in code; the plugin is in the manifest. */
    @Test
    void findsTheModAPluginMakes() throws IOException {
        var w = new org.objectweb.asm.ClassWriter(0);
        w.visit(50, 1, "a/Core", null, "net/minecraftforge/fml/common/DummyModContainer", null);
        var f = w.visitField(1, "x", "I", null, null);
        var mark = f.visitAnnotation("La/Mark;", true);
        mark.visit("value", org.objectweb.asm.Type.getObjectType("a/B")); mark.visitEnd();
        var m = w.visitMethod(1, "n", "()V", null, null);
        m.visitCode(); m.visitLdcInsn("acore"); m.visitInsn(org.objectweb.asm.Opcodes.POP); m.visitInsn(org.objectweb.asm.Opcodes.RETURN); m.visitMaxs(1, 1); m.visitEnd();
        w.visitEnd();
        Path jar = Files.createTempFile("plugin", ".jar");
        try {
            var man = new java.util.jar.Manifest(stream("Manifest-Version: 1.0\nFMLCorePlugin: a.Plugin\n"));
            try (var out = new java.util.jar.JarOutputStream(Files.newOutputStream(jar), man)) {
                out.putNextEntry(new java.util.zip.ZipEntry("a/Core.class")); out.write(w.toByteArray());
            }
            ScanResult r = LegacyModScanner.scan(jar);
            assertEquals(Optional.of("a.Plugin"), r.loadingPlugin());
            assertTrue(r.madeByPlugin("acore"));
            assertFalse(r.madeByPlugin("other"));
            assertEquals(List.of(new LegacyModScanner.AnnotatedMember("a/Core", "x", java.util.Map.of("value", org.objectweb.asm.Type.getObjectType("a/B")))), r.annotationTable().get("La/Mark;"));
        } finally { Files.delete(jar); }
    }

    /** A mod written as a Scala object is two classes, X and X$, both with its @Mod: one mod, X$. */
    @Test
    void aScalaObjectIsOneMod() throws IOException {
        Path jar = Files.createTempFile("scala", ".jar");
        try {
            try (var out = new java.util.jar.JarOutputStream(Files.newOutputStream(jar))) {
                for (String name : List.of("a/M", "a/M$")) {
                    var w = new org.objectweb.asm.ClassWriter(0);
                    w.visit(50, 1, name, null, "java/lang/Object", null);
                    var a = w.visitAnnotation("Lnet/minecraftforge/fml/common/Mod;", true); a.visit("modid", "m"); a.visitEnd();
                    w.visitEnd();
                    out.putNextEntry(new java.util.zip.ZipEntry(name + ".class")); out.write(w.toByteArray());
                }
            }
            assertEquals(List.of("a/M$"), LegacyModScanner.scan(jar).mods().stream().map(LegacyModScanner.ModDeclaration::className).toList());
        } finally { Files.delete(jar); }
    }

    /** A library jar packed inside a mod's jar and named in its manifest is read with it, unless another mod brought it already. */
    @Test
    void readsTheJarsInside() throws IOException {
        var w = new org.objectweb.asm.ClassWriter(0);
        w.visit(50, 1, "lib/L", null, "java/lang/Object", null); w.visitEnd();
        var lib = new java.io.ByteArrayOutputStream();
        try (var out = new java.util.jar.JarOutputStream(lib)) { out.putNextEntry(new java.util.zip.ZipEntry("lib/L.class")); out.write(w.toByteArray()); }
        Path jar = Files.createTempFile("outer", ".jar");
        try {
            try (var out = new java.util.jar.JarOutputStream(Files.newOutputStream(jar), new java.util.jar.Manifest(stream("Manifest-Version: 1.0\nContainedDeps: lib.jar\n")))) {
                out.putNextEntry(new java.util.zip.ZipEntry("lib.jar")); out.write(lib.toByteArray());
            }
            assertEquals(List.of("lib.jar"), LegacyModScanner.scan(jar).contained());
            assertTrue(LegacyModScanner.scan(jar).packages().contains("lib"));
            assertFalse(LegacyModScanner.scan(jar, d -> false).packages().contains("lib"));
        } finally { Files.delete(jar); }
    }
}
