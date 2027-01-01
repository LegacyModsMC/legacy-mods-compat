package legacybridge.v1122.net.minecraft.network.play.server;

public class SPacketSetPassengers implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketSetPassengers(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacyBridgeEntity = p0;
    }
    public legacybridge.v1122.net.minecraft.entity.Entity legacyBridgeEntity;
    public SPacketSetPassengers() {}
}
