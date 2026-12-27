// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics.
package legacybridge.v1122.net.minecraftforge.fml.common.event;

import legacybridge.facade.lifecycle.LegacyModContainer;

/** 1.12.2 preInit event, created per mod (FML gave each mod its own source file, config file and logger). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FMLPreInitializationEvent extends legacybridge.v1122.net.minecraftforge.fml.common.event.FMLStateEvent {
    private final LegacyModContainer mod;
    private final java.io.File configDir;

    public FMLPreInitializationEvent(LegacyModContainer mod, java.io.File configDir) {
        this.mod = mod;
        this.configDir = configDir;
    }

    /** The user's original mod jar. */
    public java.io.File getSourceFile() { return mod.getSource(); }

    public legacybridge.v1122.net.minecraftforge.fml.common.ModMetadata getModMetadata() { return mod.getMetadata(); }

    /** config/&lt;modid&gt;.cfg, as in 1.12.2. */
    public java.io.File getSuggestedConfigurationFile() { return new java.io.File(configDir, mod.getModId() + ".cfg"); }

    public java.io.File getModConfigurationDirectory() { return configDir; }

    /** Forge: the mod jar's version.properties, null without one. shortcut: always null; read the jar's file when a mod ships one. */
    public java.util.Properties getVersionProperties() { return null; }

    /** 1.12.2 named each mod's logger after its mod id. */
    public org.apache.logging.log4j.Logger getModLog() { return org.apache.logging.log4j.LogManager.getLogger(mod.getModId()); }
    public legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable getAsmData() { return new legacybridge.v1122.net.minecraftforge.fml.common.discovery.ASMDataTable(); }
}
