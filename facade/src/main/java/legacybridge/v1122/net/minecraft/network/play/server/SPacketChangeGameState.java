// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketChangeGameState implements legacybridge.v1122.net.minecraft.network.Packet {
    public int legacyBridgeState;
    public float legacyBridgeValue;
    public SPacketChangeGameState(int p0, float p1) {
        legacyBridgeState = p0; legacyBridgeValue = p1;
    }
    public SPacketChangeGameState() {}
}
