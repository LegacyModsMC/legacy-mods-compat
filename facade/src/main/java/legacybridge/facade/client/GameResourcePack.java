package legacybridge.facade.client;

import legacybridge.v1122.net.minecraft.client.resources.IResourcePack;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;

/**
 * The bottom pack of every domain in the legacy resource manager (D20): the modern game's client resources,
 * which already include each legacy jar's assets. Its domains are minecraft plus every assets/<domain>/
 * folder in the legacy jars, as Forge 1.12.2 found them.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public final class GameResourcePack implements IResourcePack {
    private java.util.Set<String> domains; // null until asked: the legacy mods are known by then

    public GameResourcePack(java.util.Set<String> domains) { this.domains = domains; }
    public GameResourcePack() {}

    /** minecraft and the asset domains of the loaded legacy jars. */
    public static java.util.Set<String> legacyDomains() {
        java.util.Set<String> out = new java.util.TreeSet<>(java.util.List.of("minecraft"));
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getActiveModList()) {
            if (!(o instanceof legacybridge.facade.lifecycle.LegacyModContainer c) || c.getSource() == null || !c.getSource().isFile()) continue;
            try (var z = new java.util.zip.ZipFile(c.getSource())) {
                z.stream().map(e -> e.getName().split("/")).filter(p -> p.length > 2 && p[0].equals("assets")).forEach(p -> out.add(p[1]));
            } catch (java.io.IOException e) {
                System.err.println("[LegacyBridge] can't list assets of " + c.getSource() + ": " + e);
            }
        }
        return out;
    }

    private static java.io.InputStream open(ResourceLocation rl) {
        java.io.InputStream in = legacybridge.facade.backend.Backend.Holder.get().clientResource(rl.func_110624_b(), rl.func_110623_a());
        return in != null ? in : fromLegacyJars(rl);
    }

    /** No game resources (a server, a headless test): the asset of the legacy mod jar that carries it, so client code that reads its own files still runs. */
    private static java.io.InputStream fromLegacyJars(ResourceLocation rl) {
        String entry = "assets/" + rl.func_110624_b() + "/" + rl.func_110623_a();
        for (Object o : legacybridge.v1122.net.minecraftforge.fml.common.Loader.instance().getActiveModList()) {
            if (!(o instanceof legacybridge.facade.lifecycle.LegacyModContainer c) || c.getSource() == null || !c.getSource().isFile()) continue;
            try (var z = new java.util.zip.ZipFile(c.getSource())) {
                var e = entryIgnoreCase(z, entry);
                if (e != null) return new java.io.ByteArrayInputStream(z.getInputStream(e).readAllBytes());
            } catch (java.io.IOException ignored) { /* next jar */ }
        }
        return null;
    }

    /** ResourceLocation lowercases paths, but mods ship lang/en_US.lang (BuildCraft, CompactSolars, GraviSuite) and the modern pack ignores such names: match case-insensitively. */
    static java.util.zip.ZipEntry entryIgnoreCase(java.util.zip.ZipFile z, String name) {
        var e = z.getEntry(name);
        if (e != null) return e;
        return z.stream().filter(x -> x.getName().equalsIgnoreCase(name)).findFirst().orElse(null);
    }

    @Override public java.io.InputStream func_110590_a(ResourceLocation rl) throws java.io.IOException {
        java.io.InputStream in = open(rl);
        if (in == null) throw new java.io.FileNotFoundException(rl.toString());
        return in;
    }

    @Override public boolean func_110589_b(ResourceLocation rl) {
        try (java.io.InputStream in = open(rl)) { return in != null; } catch (java.io.IOException e) { return false; }
    }

    @Override public synchronized java.util.Set func_110587_b() { if (domains == null) domains = legacyDomains(); return domains; }
    @Override public String func_130077_b() { return "Legacy Mods Compat: game resources"; }
}
