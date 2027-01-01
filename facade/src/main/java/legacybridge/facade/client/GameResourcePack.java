package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.resources.IResourcePack;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * The bottom pack of every domain in the legacy resource manager (D20): the modern game's client resources,
 * which already include each legacy jar's assets. Its domains are minecraft plus every assets/<domain>/
 * folder in the legacy jars, as Forge 1.12.2 found them.
 */
public final class GameResourcePack implements IResourcePack {
    private Set<String> domains; // null until asked: the legacy mods are known by then

    public GameResourcePack(Set<String> domains) { this.domains = domains; }
    public GameResourcePack() {}

    /** minecraft and the asset domains of the loaded legacy jars. */
    public static Set<String> legacyDomains() {
        Set<String> out = new java.util.TreeSet<>(java.util.List.of("minecraft"));
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getActiveModList()) {
            if (!(o instanceof legacybridge.facade.lifecycle.LegacyModContainer c) || c.getSource() == null || !c.getSource().isFile()) continue;
            try (var z = new ZipFile(c.getSource())) {
                z.stream().map(e -> e.getName().split("/")).filter(p -> p.length > 2 && p[0].equals("assets")).forEach(p -> out.add(p[1]));
            } catch (IOException e) {
                System.err.println("[LegacyBridge] can't list assets of " + c.getSource() + ": " + e);
            }
        }
        return out;
    }

    private static InputStream open(ResourceLocation rl) {
        InputStream in = legacybridge.facade.backend.Backend.Holder.get().clientResource(rl.func_110624_b(), rl.func_110623_a());
        return in != null ? in : fromLegacyJars(rl.func_110624_b(), rl.func_110623_a());
    }

    record Asset(ZipFile jar, ZipEntry entry) {}
    private static Map<String, Asset> assets; // every legacy jar's assets: mods ask for thousands of files that don't exist, and searching the jars took 18 ms each time
    private static int assetMods; // how many mods it was made from: some ask before all are known

    /** assets/<namespace>/<path> from the legacy mods' jars, the namespace's own mod first; exact case, then any: mods ship lang/en_US.lang (BuildCraft, CompactSolars, GraviSuite). */
    public static synchronized InputStream fromLegacyJars(String namespace, String path) {
        var mods = legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getActiveModList();
        if (assets == null || assetMods != mods.size()) {
            assets = new HashMap<>();
            assetMods = mods.size();
            for (Object o : mods) {
                if (!(o instanceof legacybridge.facade.lifecycle.LegacyModContainer c) || c.getSource() == null || !c.getSource().isFile()) continue;
                try { index(JARS.computeIfAbsent(c.getSource(), GameResourcePack::jar), c.getModId(), assets); }
                catch (java.io.UncheckedIOException e) { System.err.println("[LegacyBridge] can't list assets of " + c.getSource() + ": " + e); }
            }
        }
        return read(assets, "assets/" + namespace + "/" + path);
    }

    private static final Map<File, ZipFile> JARS = new HashMap<>(); // kept open

    private static ZipFile jar(File f) {
        try { return new ZipFile(f); } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
    }

    static void index(ZipFile jar, String modId, Map<String, Asset> out) {
        String own = "assets/" + modId + "/";
        var names = jar.stream().filter(e -> e.getName().startsWith("assets/")).toList();
        for (ZipEntry e : names) if (e.getName().startsWith(own)) out.put(e.getName(), new Asset(jar, e)); else out.putIfAbsent(e.getName(), new Asset(jar, e));
        for (ZipEntry e : names) out.putIfAbsent(e.getName().toLowerCase(Locale.ROOT), new Asset(jar, e));
    }

    static InputStream read(Map<String, Asset> from, String name) {
        Asset a = from.getOrDefault(name, from.get(name.toLowerCase(Locale.ROOT)));
        if (a == null) return null;
        try { return new java.io.ByteArrayInputStream(a.jar.getInputStream(a.entry).readAllBytes()); } catch (IOException e) { return null; }
    }

    @Override public InputStream func_110590_a(ResourceLocation rl) throws IOException {
        InputStream in = open(rl);
        if (in == null) throw new java.io.FileNotFoundException(rl.toString());
        return in;
    }

    @Override public boolean func_110589_b(ResourceLocation rl) {
        try (InputStream in = open(rl)) { return in != null; } catch (IOException e) { return false; }
    }

    @Override public synchronized Set func_110587_b() { if (domains == null) domains = legacyDomains(); return domains; }
    @Override public String func_130077_b() { return "Legacy Mods Compat: game resources"; }
}
