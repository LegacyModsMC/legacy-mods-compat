// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.client.event.sound;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SoundEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final legacybridge.v1122.net.minecraft.client.audio.SoundManager manager;
    public SoundEvent(legacybridge.v1122.net.minecraft.client.audio.SoundManager manager) { this.manager = manager; }
    protected SoundEvent() { this(null); }
    public legacybridge.v1122.net.minecraft.client.audio.SoundManager getManager() { return manager; }
}
