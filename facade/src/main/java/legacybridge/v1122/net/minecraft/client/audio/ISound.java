// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.audio;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface ISound {
    /** getVolume */
    default float func_147653_e() { return 1F; }
    /** getPitch */
    default float func_147655_f() { return 1F; }
    default legacybridge.v1122.net.minecraft.util.SoundCategory func_184365_d() {
        legacybridge.facade.Stub.hit("ISound.func_184365_d()Lnet/minecraft/util/SoundCategory;");
        return null;
    }
    default float func_147649_g() {
        legacybridge.facade.Stub.hit("ISound.func_147649_g()F");
        return 0F;
    }
    default float func_147654_h() {
        legacybridge.facade.Stub.hit("ISound.func_147654_h()F");
        return 0F;
    }
    default float func_147651_i() {
        legacybridge.facade.Stub.hit("ISound.func_147651_i()F");
        return 0F;
    }
    /** getSoundLocation */
    default legacybridge.v1122.net.minecraft.util.ResourceLocation func_147650_b() { return null; }
    /** canRepeat */
    default boolean func_147657_c() { return false; }
    /** getRepeatDelay, ticks */
    default int func_147652_d() { return 0; }
    /** getAttenuationType */
    default AttenuationType func_147656_j() { return AttenuationType.LINEAR; }

    enum AttenuationType {
        NONE(0), LINEAR(2);
        private final int type;
        AttenuationType(int type) { this.type = type; }
        /** getTypeInt */
        public int func_148586_a() { return type; }
    }
    // ---- added by tools/stubgen --merge
    default legacybridge.v1122.net.minecraft.client.audio.SoundEventAccessor func_184366_a(legacybridge.v1122.net.minecraft.client.audio.SoundHandler p0) {
        legacybridge.facade.Stub.hit("ISound.func_184366_a(Lnet/minecraft/client/audio/SoundHandler;)Lnet/minecraft/client/audio/SoundEventAccessor;");
        return null;
    }
}
