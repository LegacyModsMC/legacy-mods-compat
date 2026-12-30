// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketSoundEffect implements legacybridge.v1122.net.minecraft.network.Packet {
    public legacybridge.v1122.net.minecraft.util.SoundEvent legacyBridgeSound;
    public legacybridge.v1122.net.minecraft.util.SoundCategory legacyBridgeCategory;
    public double[] legacyBridgeAt;
    public float legacyBridgeVolume, legacyBridgePitch;
    public SPacketSoundEffect(legacybridge.v1122.net.minecraft.util.SoundEvent p0, legacybridge.v1122.net.minecraft.util.SoundCategory p1, double p2, double p3, double p4, float p5, float p6) {
        legacyBridgeSound = p0; legacyBridgeCategory = p1; legacyBridgeAt = new double[] {p2, p3, p4}; legacyBridgeVolume = p5; legacyBridgePitch = p6;
    }
    public SPacketSoundEffect() {}
}
