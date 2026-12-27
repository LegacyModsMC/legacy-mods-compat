package legacybridge.backend;

import legacybridge.facade.backend.Backend;

/**
 * Installs the Tier 3 backend. Called reflectively by the loader (plugin layer) before it
 * constructs ANY legacy mod, because FML constructs mods in parallel and legacy static
 * initialisers may query the backend immediately.
 */
public final class Bootstrap {
    private static boolean done;
    private Bootstrap() {}

    public static synchronized void ensureInitialized() {
        if (done) return;
        Backend.Holder.install(new NeoForgeBackend());
        done = true;
        LegacyBridgeMod.LOG.info("Legacy Mods Compat backend installed (Tier 3: NeoForge 26.3)");
    }
}
