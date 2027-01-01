package legacybridge.v1122.net.minecraft.network.play.server;

public class SPacketEntityVelocity implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketEntityVelocity(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacyBridgeEntity = p0;
    }
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    public SPacketEntityVelocity() {}
}
