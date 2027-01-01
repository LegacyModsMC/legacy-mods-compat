package legacybridge.v1122.net.minecraft.client.resources;

public class ResourcePackRepository {
    public legacybridge.v1122.net.minecraft.client.resources.data.MetadataSerializer field_110621_c;
    /** The one repository mods see: no extra resource packs (BuildCraft's guide book walks this list). */
    public static final ResourcePackRepository LEGACY_BRIDGE = new ResourcePackRepository() {};
    /** getRepositoryEntries: empty, the bridge's assets come through the modern pack stack */
    public java.util.List func_110613_c() { return java.util.Collections.emptyList(); }
    protected ResourcePackRepository() {}

    public static class Entry {
        protected Entry() {}
    }
    /** getDirResourcepacks: the game's resourcepacks folder, next to config (The Aether writes its optional classic pack there). */
    public java.io.File func_110612_e() {
        java.io.File dir = legacybridge.facade.backend.Backend.Holder.get().configDir().toAbsolutePath().getParent().resolve("resourcepacks").toFile();
        dir.mkdirs();
        return dir;
    }
}
