package legacybridge.v1122.net.minecraft.network.play.server;

public class SPacketBlockChange implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketBlockChange(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        // only ever handed to NetHandlerPlayServer.sendPacket, which leaves block changes to the modern server
    }
    public SPacketBlockChange() {}
}
