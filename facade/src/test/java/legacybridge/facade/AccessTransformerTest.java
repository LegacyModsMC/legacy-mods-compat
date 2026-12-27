package legacybridge.facade;

import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Member;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Forge 1.12.2 applied each mod's access transformer (META-INF/*_at.cfg) to Minecraft, widening members the mods then use
 * directly. The facade is source, so it must already declare those members at least as accessible: a narrower one is an
 * IllegalAccessError at run time (Mantle's Block.field_149772_a). Members the facade lacks are LinkageTest's business.
 */
class AccessTransformerTest {
    @Test
    void facadeIsAtLeastAsOpenAsEveryModAccessTransformer() throws IOException {
        Path dir = Path.of(System.getProperty("legacybridge.modsDir", "."));
        List<Path> jars;
        try (var s = Files.list(dir)) { jars = s.filter(p -> p.toString().endsWith(".jar")).sorted().toList(); }
        assumeTrue(!jars.isEmpty(), "no mod jars present; skipping");
        List<String> narrow = new ArrayList<>();
        int checked = 0;
        for (Path j : jars) {
            try (ZipFile z = new ZipFile(j.toFile())) {
                for (var e : Collections.list(z.entries())) {
                    if (!e.getName().matches("META-INF/[^/]*_at\\.cfg") || e.getName().contains("deobf")) continue;
                    try (var r = new BufferedReader(new InputStreamReader(z.getInputStream(e), StandardCharsets.UTF_8))) {
                        for (String line; (line = r.readLine()) != null; ) {
                            line = line.replaceAll("#.*", "").trim();
                            if (line.isEmpty()) continue;
                            String[] p = line.split("\\s+");
                            if (p.length < 2) continue;
                            int wanted = level(p[0].replace("-f", ""));
                            Class<?> c;
                            try { c = Class.forName("legacybridge.v1122." + p[1], false, getClass().getClassLoader()); }
                            catch (ClassNotFoundException missing) { continue; }
                            for (Member m : members(c, p.length > 2 ? p[2] : null)) {
                                checked++;
                                if (level(m.getModifiers()) < wanted)
                                    narrow.add(j.getFileName() + ": " + p[1] + "." + m.getName() + " is " + Modifier.toString(m.getModifiers()) + ", AT wants " + p[0]);
                            }
                        }
                    }
                }
            }
        }
        System.out.println("access transformers: " + checked + " members checked");
        assertEquals(List.of(), narrow, narrow.size() + " facade members narrower than a mod's access transformer");
    }

    /** The member(s) an AT line names: "*" = all fields and methods, "name(desc)" = methods of that name, "name" = that field. */
    static List<Member> members(Class<?> c, String spec) {
        if (spec == null) return List.of();
        if (spec.equals("*") || spec.equals("*()"))
            return Stream.concat(Arrays.stream(c.getDeclaredFields()), Arrays.stream(c.getDeclaredMethods()))
                    .filter(m -> !m.isSynthetic()).map(m -> (Member) m).toList();
        int paren = spec.indexOf('(');
        if (paren < 0) {
            try { return List.of(c.getDeclaredField(spec)); } catch (NoSuchFieldException e) { return List.of(); }
        }
        String name = spec.substring(0, paren);
        return Arrays.stream(c.getDeclaredMethods()).filter(m -> m.getName().equals(name)).map(m -> (Member) m).toList();
    }

    static int level(String keyword) {
        return switch (keyword) { case "public" -> 3; case "protected" -> 2; case "default" -> 1; default -> 0; };
    }

    static int level(int mods) {
        return Modifier.isPublic(mods) ? 3 : Modifier.isProtected(mods) ? 2 : Modifier.isPrivate(mods) ? 0 : 1;
    }
}
