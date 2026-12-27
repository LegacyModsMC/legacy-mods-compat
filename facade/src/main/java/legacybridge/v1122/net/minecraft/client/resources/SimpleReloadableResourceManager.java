package legacybridge.v1122.net.minecraft.client.resources;

/**
 * 1.12.2's client resource manager (D20): a FallbackResourceManager per domain, each a stack of resource
 * packs, the last added winning. Every domain starts with the modern game's resources (which include the
 * legacy jars' assets), so mods that add packs (IC2's texture profiles) or reach in by reflection see the
 * shape they expect. Fields keep 1.12.2's types and order: mods find them by type.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SimpleReloadableResourceManager implements IReloadableResourceManager {
    private final java.util.Map<String, FallbackResourceManager> field_110548_a = new java.util.HashMap<>(); // domainResourceManagers
    private final java.util.List<IResourceManagerReloadListener> field_110546_b = new java.util.ArrayList<>(); // reloadListeners
    private final java.util.Set<String> field_135057_d = new java.util.LinkedHashSet<>(); // setResourceDomains

    public SimpleReloadableResourceManager() {}

    /** reloadResourcePack: the pack serves its domains, on top of what is there. */
    public void func_110545_a(IResourcePack pack) {
        for (Object d : pack.func_110587_b()) {
            String domain = (String) d;
            field_135057_d.add(domain);
            field_110548_a.computeIfAbsent(domain, k -> new FallbackResourceManager(null)).func_110538_a(pack);
        }
    }

    public java.util.Set<String> func_135055_a() { return field_135057_d; }

    @Override public IResource func_110536_a(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) throws java.io.IOException {
        FallbackResourceManager m = field_110548_a.get(rl.func_110624_b());
        if (m == null) throw new java.io.FileNotFoundException(rl.toString());
        return m.func_110536_a(rl);
    }

    @Override public java.util.List func_135056_b(legacybridge.v1122.net.minecraft.util.ResourceLocation rl) throws java.io.IOException {
        FallbackResourceManager m = field_110548_a.get(rl.func_110624_b());
        if (m == null) throw new java.io.FileNotFoundException(rl.toString());
        return m.func_135056_b(rl);
    }

    /** After the game's resources (re)loaded: every listener again, in registration order, as 1.12.2's reloadResources did (D20). */
    public void legacyBridgeReloaded() {
        for (IResourceManagerReloadListener l : new java.util.ArrayList<>(field_110546_b)) {
            try { l.func_110549_a(this); }
            catch (RuntimeException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").error("resource reload listener {} failed", l, e); }
        }
    }

    /** registerReloadListener: 1.12.2 runs it once straight away, and again after every resource load (legacyBridgeReloaded). */
    @Override public void func_110542_a(IResourceManagerReloadListener listener) {
        field_110546_b.add(listener);
        listener.func_110549_a(this);
    }
}
