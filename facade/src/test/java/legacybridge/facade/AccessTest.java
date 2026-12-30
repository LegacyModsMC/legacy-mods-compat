package legacybridge.facade;

import legacybridge.core.remap.LegacyRelocator;
import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.ClassNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/** No facade method or field is less visible than Forge 1.12.2's: a mod calling it would crash with IllegalAccessError (Hatchery's egg, writeEntityToNBT). */
class AccessTest {
    private static int rank(int access) {
        return (access & Opcodes.ACC_PUBLIC) != 0 ? 3 : (access & Opcodes.ACC_PROTECTED) != 0 ? 2 : (access & Opcodes.ACC_PRIVATE) != 0 ? 0 : 1;
    }

    @Test void nothingIsHiddenThat1122Showed() throws IOException {
        Path patched = Path.of(System.getProperty("legacybridge.cacheDir", ".cache")).resolve("mc-1.12.2-forge-patched.jar");
        assumeTrue(Files.exists(patched), "no " + patched + "; skipping");
        List<String> hidden = new ArrayList<>();
        var forge = new legacybridge.core.remap.AccessTransforms(); // Forge opened more of Minecraft with its own list
        try (ZipFile z = new ZipFile(patched.resolveSibling("forge-universal.jar").toFile())) {
            var at = z.getEntry("forge_at.cfg") != null ? z.getEntry("forge_at.cfg") : z.getEntry("META-INF/forge_at.cfg");
            forge.add(new String(z.getInputStream(at).readAllBytes(), java.nio.charset.StandardCharsets.UTF_8));
        }
        int seen = 0;
        try (ZipFile z = new ZipFile(patched.toFile())) {
            for (var e : Collections.list(z.entries())) {
                if (!e.getName().endsWith(".class")) continue;
                String name = LegacyRelocator.relocate(e.getName().substring(0, e.getName().length() - 6));
                var ours = getClass().getClassLoader().getResourceAsStream(name + ".class");
                if (ours == null) continue;
                ClassNode facade = new ClassNode(), real = new ClassNode();
                try (ours) { new ClassReader(ours).accept(facade, ClassReader.SKIP_CODE); }
                new ClassReader(LegacyRelocator.transform(z.getInputStream(e).readAllBytes())).accept(real, ClassReader.SKIP_CODE);
                forge.apply(real);
                var want = new HashMap<String, Integer>();
                real.methods.forEach(m -> want.put(m.name + m.desc, rank(m.access)));
                real.fields.forEach(f -> want.put(f.name + " " + f.desc, rank(f.access)));
                facade.methods.forEach(m -> { if (rank(m.access) < want.getOrDefault(m.name + m.desc, 0)) hidden.add(name.substring(name.lastIndexOf('/') + 1) + "." + m.name + m.desc); });
                facade.fields.forEach(f -> { if (rank(f.access) < want.getOrDefault(f.name + " " + f.desc, 0)) hidden.add(name.substring(name.lastIndexOf('/') + 1) + "." + f.name + " " + f.desc); });
                seen++;
            }
        }
        System.out.println("access: " + seen + " classes compared");
        assertEquals(List.of(), hidden);
    }
}
