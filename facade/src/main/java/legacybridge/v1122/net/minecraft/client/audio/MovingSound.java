// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.audio;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class MovingSound extends legacybridge.v1122.net.minecraft.client.audio.PositionedSound implements legacybridge.v1122.net.minecraft.client.audio.ITickableSound {
    /** donePlaying */
    public boolean field_147668_j;
    protected MovingSound(legacybridge.v1122.net.minecraft.util.SoundEvent p0, legacybridge.v1122.net.minecraft.util.SoundCategory p1) {
        super(p0, p1);
    }
    /** isDonePlaying */
    @Override public boolean func_147667_k() { return field_147668_j; }
    protected MovingSound() {}
}
