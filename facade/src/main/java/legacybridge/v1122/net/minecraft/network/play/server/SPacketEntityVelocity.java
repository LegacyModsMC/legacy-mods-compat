// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketEntityVelocity implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketEntityVelocity(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacyBridgeEntity = p0;
    }
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    protected SPacketEntityVelocity() {}
}
