// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.audio;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SoundHandler implements legacybridge.v1122.net.minecraft.client.resources.IResourceManagerReloadListener, legacybridge.v1122.net.minecraft.util.ITickable {
    public static final SoundHandler LEGACY_BRIDGE = new SoundHandler();
    public final legacybridge.v1122.net.minecraft.client.audio.SoundManager field_147694_f = legacybridge.v1122.net.minecraft.client.audio.SoundManager.LEGACY_BRIDGE; // sndManager
    /** playSound */
    public void func_147682_a(legacybridge.v1122.net.minecraft.client.audio.ISound s) {
        if (s != null && s.func_147650_b() != null) legacybridge.facade.backend.Backend.Holder.get().playSound(s);
    }
    /** stopSound */
    public void func_147683_b(legacybridge.v1122.net.minecraft.client.audio.ISound s) { legacybridge.facade.backend.Backend.Holder.get().stopSound(s); }
    /** isSoundPlaying */
    public boolean func_147692_c(legacybridge.v1122.net.minecraft.client.audio.ISound s) { return legacybridge.facade.backend.Backend.Holder.get().soundPlaying(s); }
    protected SoundHandler() {}
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.client.audio.SoundEventAccessor func_184398_a(legacybridge.v1122.net.minecraft.util.ResourceLocation p0) {
        legacybridge.facade.Stub.hit("SoundHandler.func_184398_a(Lnet/minecraft/util/ResourceLocation;)Lnet/minecraft/client/audio/SoundEventAccessor;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public void func_147690_c() {
        legacybridge.facade.Stub.hit("SoundHandler.func_147690_c()V");
    }
}
