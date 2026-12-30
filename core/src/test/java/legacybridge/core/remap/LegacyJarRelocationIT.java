package legacybridge.core.remap;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.util.CheckClassAdapter;

import java.io.IOException;
import org.objectweb.asm.tree.ClassNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Relocates every class of each real target jar and checks the result.
 * The jars are read from the directory in system property {@code legacybridge.modsDir}
 * (Gradle sets it to the project root) and are never copied anywhere. Skipped if absent.
 */
class LegacyJarRelocationIT {

    @TestFactory
    Stream<DynamicTest> relocateAllClassesOfEachJar() throws IOException {
        Path dir = Path.of(System.getProperty("legacybridge.modsDir", "."));
        List<Path> jars;
        try (var s = Files.list(dir)) {
            jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList();
        }
        assumeTrue(!jars.isEmpty(), "no mod jars in " + dir.toAbsolutePath() + "; skipping");
        return jars.stream().map(jar -> DynamicTest.dynamicTest(jar.getFileName().toString(), () -> checkJar(jar)));
    }

    private static void checkJar(Path jar) throws IOException {
        int classes = 0;
        List<String> failures = new ArrayList<>();
        try (ZipFile z = new ZipFile(jar.toFile())) {
            for (var e : Collections.list(z.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                classes++;
                byte[] in = z.getInputStream(e).readAllBytes();
                try {
                    byte[] out = LegacyRelocator.transform(in);
                    List<String> left = LegacyRelocatorTest.leftoverLegacyReferences(out);
                    if (!left.isEmpty()) failures.add(e.getName() + " leftover: " + left);
                    // Structural + data-flow check of the rewritten bytecode. checkDataFlow uses ASM's
                    // BasicVerifier, which needs no class loading (facade classes don't exist yet).
                    // Throws on malformed output.
                    var node = new ClassNode();
                    new ClassReader(out).accept(node, 0);
                    node.innerClasses.removeIf(i -> "".equals(i.innerName)); // Scala writes these; the JVM takes them, ASM's checker does not
                    node.accept(new CheckClassAdapter(new ClassNode(), true));
                } catch (RuntimeException ex) {
                    failures.add(e.getName() + " threw " + ex);
                }
            }
        }
        System.out.printf("%s: %d classes relocated, %d failures%n", jar.getFileName(), classes, failures.size());
        assertTrue(classes > 0);
        assertEquals(List.of(), failures.stream().limit(20).toList(), failures.size() + " failures");
    }
}
