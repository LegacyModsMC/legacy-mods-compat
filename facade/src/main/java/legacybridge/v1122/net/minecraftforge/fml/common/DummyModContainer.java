// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.fml.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DummyModContainer implements legacybridge.v1122.net.minecraftforge.fml.common.ModContainer {
    private final ModMetadata metadata;
    public DummyModContainer() { this(new ModMetadata()); }
    // ---- added by tools/stubgen --merge
    public DummyModContainer(legacybridge.v1122.net.minecraftforge.fml.common.ModMetadata p0) {
        metadata = p0;
    }
    @Override public String getModId() { return metadata.modId; }
    @Override public String getName() { return metadata.name; }
    public String getVersion() { return metadata.version; }
    @Override public String getDisplayVersion() { return metadata.version; }
    @Override public ModMetadata getMetadata() { return metadata; }
    @Override public Object getMod() { return null; }
    @Override public java.io.File getSource() { return null; }
    /** Subscribe to the container's own bus; false = this container takes no events. */
    public boolean registerBus(com.google.common.eventbus.EventBus bus, LoadController controller) { return false; }
}
