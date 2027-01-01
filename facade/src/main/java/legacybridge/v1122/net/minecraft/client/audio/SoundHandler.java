package legacybridge.v1122.net.minecraft.client.audio;

import legacybridge.facade.backend.Backend;

public class SoundHandler implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener, legacybridge.v1122.net.minecraft.util.ITickable {
    public static final SoundHandler LEGACY_BRIDGE = new SoundHandler();
    public final SoundManager field_147694_f = SoundManager.LEGACY_BRIDGE; // sndManager
    /** playSound */
    public void func_147682_a(ISound s) {
        if (s != null && s.func_147650_b() != null) Backend.Holder.get().playSound(s);
    }
    /** stopSound */
    public void func_147683_b(ISound s) { Backend.Holder.get().stopSound(s); }
    /** isSoundPlaying */
    public boolean func_147692_c(ISound s) { return Backend.Holder.get().soundPlaying(s); }
    protected SoundHandler() {}
}
