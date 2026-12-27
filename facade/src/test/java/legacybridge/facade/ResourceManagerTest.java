package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.resources.IResourcePack;
import legacybridge.v1122.net.minecraft.client.resources.SimpleReloadableResourceManager;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ResourceManagerTest {

    /** A pack of one domain holding the given path -> text files. */
    record Pack(String name, Map<String, String> files) implements IResourcePack {
        public InputStream func_110590_a(ResourceLocation rl) { return new ByteArrayInputStream(files.get(rl.func_110623_a()).getBytes()); }
        public boolean func_110589_b(ResourceLocation rl) { return files.containsKey(rl.func_110623_a()); }
        public Set func_110587_b() { return Set.of("x"); }
        public String func_130077_b() { return name; }
    }

    static String read(InputStream in) throws Exception { try (in) { return new String(in.readAllBytes()); } }

    @Test void lastPackWinsAndAllAreListed() throws Exception {
        var rm = new SimpleReloadableResourceManager();
        rm.func_110545_a(new Pack("game", Map.of("a.txt", "game", "b.txt", "only game")));
        rm.func_110545_a(new Pack("mod", Map.of("a.txt", "mod")));
        assertEquals("mod", read(rm.func_110536_a(new ResourceLocation("x", "a.txt")).func_110527_b()));
        assertEquals("only game", read(rm.func_110536_a(new ResourceLocation("x", "b.txt")).func_110527_b()));
        assertEquals(2, rm.func_135056_b(new ResourceLocation("x", "a.txt")).size());
        assertThrows(FileNotFoundException.class, () -> rm.func_110536_a(new ResourceLocation("x", "missing.txt")));
        assertThrows(FileNotFoundException.class, () -> rm.func_110536_a(new ResourceLocation("other", "a.txt")));
    }

    @Test void localeLoadsLangFilesAndFormats() {
        var rm = new SimpleReloadableResourceManager();
        rm.func_110545_a(new Pack("game", Map.of("lang/en_us.lang", "# comment\na.b=Hello %s\nbad=%d\n")));
        var locale = new legacybridge.v1122.net.minecraft.client.resources.Locale();
        locale.func_135022_a(rm, java.util.List.of("en_us"));
        assertEquals("Hello world", locale.func_135023_a("a.b", new Object[]{"world"}));
        assertEquals("missing.key", locale.func_135023_a("missing.key", new Object[0]));
        assertEquals("Format error: %d", locale.func_135023_a("bad", new Object[]{"x"}));
        assertTrue(locale.func_188568_a("a.b"));
    }

    @Test void reloadListenerRunsOnRegistration() {
        var rm = new SimpleReloadableResourceManager();
        int[] runs = {0};
        rm.func_110542_a(new legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener() {
            @Override public void func_110549_a(legacybridge.v1122.net.minecraft.client.resources.IResourceManager m) { assertSame(rm, m); runs[0]++; }
        });
        assertEquals(1, runs[0]);
    }
}
