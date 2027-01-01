package legacybridge.v1122.net.minecraft.client.audio;

public abstract class MovingSound extends PositionedSound implements ITickableSound {
    /** donePlaying */
    public boolean field_147668_j;
    protected MovingSound(legacybridge.v1122.net.minecraft.util.SoundEvent p0, legacybridge.v1122.net.minecraft.util.SoundCategory p1) {
        super(p0, p1);
    }
    /** isDonePlaying */
    @Override public boolean func_147667_k() { return field_147668_j; }
    protected MovingSound() {}
}
