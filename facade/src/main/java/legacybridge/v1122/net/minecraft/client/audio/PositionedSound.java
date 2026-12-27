package legacybridge.v1122.net.minecraft.client.audio;

/** 1.12.2's sound with a place, volume and pitch. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class PositionedSound implements legacybridge.v1122.net.minecraft.client.audio.ISound {
    /** positionedSoundLocation */
    protected legacybridge.v1122.net.minecraft.util.ResourceLocation field_147664_a;
    /** category */
    protected legacybridge.v1122.net.minecraft.util.SoundCategory field_184368_b;
    /** volume, pitch, x, y, z */
    protected float field_147662_b = 1F, field_147663_c = 1F, field_147660_d, field_147661_e, field_147658_f;
    /** repeat */
    protected boolean field_147659_g;
    /** repeatDelay */
    protected int field_147665_h;
    /** attenuationType */
    protected ISound.AttenuationType field_147666_i = ISound.AttenuationType.LINEAR;
    protected PositionedSound() {}
    protected PositionedSound(legacybridge.v1122.net.minecraft.util.SoundEvent sound, legacybridge.v1122.net.minecraft.util.SoundCategory category) {
        this(sound.func_187503_a() != null ? sound.func_187503_a() : sound.getRegistryName(), category);
    }
    protected PositionedSound(legacybridge.v1122.net.minecraft.util.ResourceLocation location, legacybridge.v1122.net.minecraft.util.SoundCategory category) {
        field_147664_a = location;
        field_184368_b = category;
    }
    /** getSoundLocation */
    @Override public legacybridge.v1122.net.minecraft.util.ResourceLocation func_147650_b() { return field_147664_a; }
    @Override public legacybridge.v1122.net.minecraft.util.SoundCategory func_184365_d() { return field_184368_b; }
    @Override public float func_147653_e() { return field_147662_b; }
    @Override public float func_147655_f() { return field_147663_c; }
    @Override public float func_147649_g() { return field_147660_d; }
    @Override public float func_147654_h() { return field_147661_e; }
    @Override public float func_147651_i() { return field_147658_f; }
    @Override public boolean func_147657_c() { return field_147659_g; }
    @Override public int func_147652_d() { return field_147665_h; }
    @Override public ISound.AttenuationType func_147656_j() { return field_147666_i; }
}
