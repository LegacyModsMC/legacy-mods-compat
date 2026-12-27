package legacybridge.v1122.net.minecraftforge.client.event.sound;

/** Forge 1.12.2: a sound is about to play; a handler may replace it (setResultSound) or cancel it (null). Posted by the backend for each modern sound. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PlaySoundEvent extends legacybridge.v1122.net.minecraftforge.client.event.sound.SoundEvent {
    private final String name;
    private final legacybridge.v1122.net.minecraft.client.audio.ISound sound;
    private legacybridge.v1122.net.minecraft.client.audio.ISound result;
    public PlaySoundEvent(legacybridge.v1122.net.minecraft.client.audio.SoundManager manager, legacybridge.v1122.net.minecraft.client.audio.ISound sound) {
        super(manager);
        this.sound = sound;
        this.result = sound;
        var location = sound instanceof legacybridge.v1122.net.minecraft.client.audio.PositionedSound p ? p.func_147650_b() : null;
        this.name = location == null ? "" : location.func_110623_a();
    }
    public java.lang.String getName() { return name; }
    public legacybridge.v1122.net.minecraft.client.audio.ISound getSound() { return sound; }
    public legacybridge.v1122.net.minecraft.client.audio.ISound getResultSound() { return result; }
    public void setResultSound(legacybridge.v1122.net.minecraft.client.audio.ISound result) { this.result = result; }
}
