// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketAnimation implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketAnimation(legacybridge.v1122.net.minecraft.entity.Entity p0, int p1) {
        legacyBridgeEntity = p0;
        legacyBridgeType = p1;
    }
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    /** 0 swings the main hand, 1 hurt, 2 wakes up, 3 swings the off hand, 4 critical hit, 5 magic critical hit */
    public int legacyBridgeType;
    protected SPacketAnimation() {}
}
