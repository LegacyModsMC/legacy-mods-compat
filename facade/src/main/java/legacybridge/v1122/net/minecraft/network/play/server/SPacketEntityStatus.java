// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketEntityStatus implements legacybridge.v1122.net.minecraft.network.Packet {
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    public byte legacyBridgeState;
    public SPacketEntityStatus(legacybridge.v1122.net.minecraft.entity.Entity p0, byte p1) {
        legacyBridgeEntity = p0; legacyBridgeState = p1;
    }
    public SPacketEntityStatus() {}
}
