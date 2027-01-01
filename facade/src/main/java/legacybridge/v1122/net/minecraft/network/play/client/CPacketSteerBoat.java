package legacybridge.v1122.net.minecraft.network.play.client;

public class CPacketSteerBoat implements legacybridge.v1122.net.minecraft.network.Packet {
    private boolean field_187015_a, field_187016_b; // left, right paddle
    public CPacketSteerBoat(boolean left, boolean right) { field_187015_a = left; field_187016_b = right; }
    public CPacketSteerBoat() {}
}
