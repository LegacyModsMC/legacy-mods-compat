// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.audio;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SoundManager {
    // mods that play sounds themselves find these two by their type (reflection), as IC2 does
    public final legacybridge.v1122.paulscode.sound.SoundSystem field_148620_e = new legacybridge.v1122.paulscode.sound.SoundSystem(); // sndSystem
    private boolean field_148617_f = true; // loaded
    public static final SoundManager LEGACY_BRIDGE = new SoundManager();
    protected SoundManager() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.audio.SoundHandler field_148622_c;
}
