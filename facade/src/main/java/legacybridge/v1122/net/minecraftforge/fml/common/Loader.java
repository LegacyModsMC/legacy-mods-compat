// Started as a GENERATED STUB (tools/stubgen); hand-implemented.
package legacybridge.v1122.net.minecraftforge.fml.common;

import legacybridge.facade.lifecycle.LegacyModContainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** 1.12.2's FML Loader, reduced to what the target mods use. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Loader {
    private static final Loader INSTANCE = new Loader();
    /** Ids that existed in every 1.12.2 game; legacy code asks for them. */
    private static final Set<String> ALWAYS_PRESENT = Set.of("minecraft", "mcp", "FML", "forge");

    private final Map<String, LegacyModContainer> mods = java.util.Collections.synchronizedMap(new java.util.LinkedHashMap<>());
    /** FML constructs mods in parallel, so the "active" mod is per thread. */
    private final ThreadLocal<ModContainer> active = new ThreadLocal<>();
    private volatile LoaderState state = LoaderState.CONSTRUCTING;

    public static Loader instance() { return INSTANCE; }

    /**
     * True only for the legacy mods we loaded (plus the always-present ids). Any other id (JEI,
     * BuildCraft...) is reported absent, which keeps optional integrations dormant (KNOWN_ISSUES K6).
     */
    public static boolean isModLoaded(java.lang.String p0) {
        return ALWAYS_PRESENT.contains(p0) || INSTANCE.mods.containsKey(p0) || BRIDGED_APIS.contains(p0) && modernLoaded(p0);
    }
    /** Modern mods whose 1.12.2 API the bridge provides to legacy mods (JEI 4 over today's JEI): loaded when the modern mod is. */
    private static final Set<String> BRIDGED_APIS = Set.of("jei");
    private static boolean modernLoaded(String id) {
        try { return legacybridge.facade.backend.Backend.Holder.get().modernModLoaded(id); } catch (IllegalStateException e) { return false; } // no backend (tests)
    }

    public java.util.List getActiveModList() {
        synchronized (mods) { return new ArrayList<>(mods.values()); }
    }

    // shortcut: only legacy mods are listed (not minecraft/forge/FML/mcp containers); add those if a mod looks them up here.
    /** getIndexedModList: mod id -> container */
    public java.util.Map<String, ModContainer> getIndexedModList() { synchronized (mods) { return java.util.Map.copyOf(mods); } }
    public com.google.common.collect.BiMap getModObjectList() {
        var out = com.google.common.collect.HashBiMap.<ModContainer, Object>create();
        for (Object o : getActiveModList()) if (((ModContainer) o).getMod() != null) out.put((ModContainer) o, ((ModContainer) o).getMod());
        return out;
    }
    public ModContainer activeModContainer() { return active.get(); }

    public void setActiveModContainer(ModContainer p0) {
        if (p0 == null) active.remove(); else active.set(p0);
    }

    public boolean hasReachedState(LoaderState p0) { return state.ordinal() >= p0.ordinal() && state != LoaderState.ERRORED; }

    public LoaderState getLoaderState() { return state; }

    // ---- Legacy Mods Compat internals (not 1.12.2 API)

    public void registerLegacyMod(LegacyModContainer c) {
        if (mods.putIfAbsent(c.getModId(), c) != null) throw new IllegalStateException("duplicate legacy mod id " + c.getModId());
    }

    public LegacyModContainer legacyContainer(String modId) {
        LegacyModContainer c = mods.get(modId);
        if (c == null) throw new IllegalArgumentException("unknown legacy mod " + modId);
        return c;
    }

    public void advanceState(LoaderState s) { state = s; }

    /** Tests only. */
    public void resetForTests() { mods.clear(); active.remove(); state = LoaderState.CONSTRUCTING; }

    protected Loader() {}
    // ---- added by tools/stubgen --merge
    /** getModList: the legacy mods' containers, in load order. shortcut: modern mods aren't listed; add ModContainers for them when a mod looks one up this way. */
    public java.util.List getModList() { synchronized (mods) { return com.google.common.collect.ImmutableList.copyOf(mods.values()); } }
    /** getConfigDir: the game's config folder */
    public java.io.File getConfigDir() { return legacybridge.facade.backend.Backend.Holder.get().configDir().toFile(); }
    /** isInState */
    public boolean isInState(legacybridge.v1122.net.minecraftforge.fml.common.LoaderState s) { return state == s; }
    // ---- added by tools/stubgen --merge
    private final ModClassLoader modClassLoader = new ModClassLoader();
    /** getModClassLoader: a loader over the extra jars a mod adds (addFile); the legacy mods themselves load through the bridge's own loader */
    public legacybridge.v1122.net.minecraftforge.fml.common.ModClassLoader getModClassLoader() { return modClassLoader; }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraftforge.fml.common.MinecraftDummyContainer getMinecraftModContainer() {
        legacybridge.facade.Stub.hit("Loader.getMinecraftModContainer()Lnet/minecraftforge/fml/common/MinecraftDummyContainer;");
        return null;
    }
}
