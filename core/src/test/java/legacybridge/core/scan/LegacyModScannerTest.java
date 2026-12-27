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
}
