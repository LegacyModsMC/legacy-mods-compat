package legacybridge.v1122.net.minecraft.client.audio;

import legacybridge.v1122.net.minecraft.util.SoundCategory;
import legacybridge.v1122.net.minecraft.util.SoundEvent;

public class PositionedSoundRecord extends PositionedSound {
    public PositionedSoundRecord(SoundEvent sound, SoundCategory category, float volume, float pitch, float x, float y, float z) {
        this(sound, category, volume, pitch, false, 0, ISound.AttenuationType.LINEAR, x, y, z);
    }
    public PositionedSoundRecord(SoundEvent sound, SoundCategory category, float volume, float pitch, boolean repeat, int repeatDelay, ISound.AttenuationType attenuation, float x, float y, float z) {
        super(sound, category);
        field_147659_g = repeat;
        field_147665_h = repeatDelay;
        field_147666_i = attenuation;
        field_147662_b = volume;
        field_147663_c = pitch;
        field_147660_d = x;
        field_147661_e = y;
        field_147658_f = z;
    }
    /** getMasterRecord: a UI sound at full volume */
    public static PositionedSoundRecord func_184371_a(SoundEvent sound, float pitch) {
        return new PositionedSoundRecord(sound, SoundCategory.MASTER, 0.25F, pitch, false, 0, ISound.AttenuationType.NONE, 0, 0, 0);
    }
    protected PositionedSoundRecord() {}
    /** getMusicRecord */
    public static PositionedSoundRecord func_184370_a(SoundEvent sound) {
        return new PositionedSoundRecord(sound, SoundCategory.MUSIC, 1F, 1F, false, 0, ISound.AttenuationType.NONE, 0, 0, 0);
    }
    public PositionedSoundRecord(legacybridge.v1122.net.minecraft.util.ResourceLocation sound, SoundCategory category, float volume, float pitch, boolean repeat, int repeatDelay, ISound.AttenuationType attenuation, float x, float y, float z) {
        super(sound, category);
        field_147659_g = repeat;
        field_147665_h = repeatDelay;
        field_147666_i = attenuation;
        field_147662_b = volume;
        field_147663_c = pitch;
        field_147660_d = x;
        field_147661_e = y;
        field_147658_f = z;
    }
}
