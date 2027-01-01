package legacybridge.v1122.net.minecraft.network.play.server;

public class SPacketEntityStatus implements legacybridge.v1122.net.minecraft.network.Packet {
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    public byte legacyBridgeState;
    public SPacketEntityStatus(legacybridge.v1122.net.minecraft.entity.Entity p0, byte p1) {
        legacyBridgeEntity = p0; legacyBridgeState = p1;
    }
    public SPacketEntityStatus() {}
}
