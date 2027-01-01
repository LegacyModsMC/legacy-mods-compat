package legacybridge.v1122.net.minecraft.network.play.server;

public class SPacketChangeGameState implements legacybridge.v1122.net.minecraft.network.Packet {
    public int legacyBridgeState;
    public float legacyBridgeValue;
    public SPacketChangeGameState(int p0, float p1) {
        legacyBridgeState = p0; legacyBridgeValue = p1;
    }
    public SPacketChangeGameState() {}
}
