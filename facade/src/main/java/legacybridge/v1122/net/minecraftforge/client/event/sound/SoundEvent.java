package legacybridge.v1122.net.minecraftforge.client.event.sound;

import legacybridge.v1122.net.minecraft.client.audio.SoundManager;

public class SoundEvent extends legacybridge.v1122.net.minecraftforge.fml.common.eventhandler.Event {
    private final SoundManager manager;
    public SoundEvent(SoundManager manager) { this.manager = manager; }
    protected SoundEvent() { this(null); }
    public SoundManager getManager() { return manager; }
}
