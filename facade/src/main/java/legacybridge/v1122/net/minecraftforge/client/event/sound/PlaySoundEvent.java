package legacybridge.v1122.net.minecraftforge.client.event.sound;

import legacybridge.v1122.net.minecraft.client.audio.ISound;

/** Forge 1.12.2: a sound is about to play; a handler may replace it (setResultSound) or cancel it (null). Posted by the backend for each modern sound. */
public class PlaySoundEvent extends SoundEvent {
    private final String name;
    private final ISound sound;
    private ISound result;
    public PlaySoundEvent(legacybridge.v1122.net.minecraft.client.audio.SoundManager manager, ISound sound) {
        super(manager);
        this.sound = sound;
        this.result = sound;
        var location = sound instanceof legacybridge.v1122.net.minecraft.client.audio.PositionedSound p ? p.func_147650_b() : null;
        this.name = location == null ? "" : location.func_110623_a();
    }
    public String getName() { return name; }
    public ISound getSound() { return sound; }
    public ISound getResultSound() { return result; }
    public void setResultSound(ISound result) { this.result = result; }
}
