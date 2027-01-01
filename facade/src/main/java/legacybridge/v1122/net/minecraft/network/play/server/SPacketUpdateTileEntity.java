package legacybridge.v1122.net.minecraft.network.play.server;

import legacybridge.v1122.net.minecraft.nbt.NBTTagCompound;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public class SPacketUpdateTileEntity implements legacybridge.v1122.net.minecraft.network.Packet {
    public SPacketUpdateTileEntity() {}
    private BlockPos pos;
    private int type;
    private NBTTagCompound nbt;
    /** Data only: the backend hands it to the client tile's onDataPacket (LegacyBridgeBlockEntity.clientUpdate). */
    public SPacketUpdateTileEntity(BlockPos p0, int p1, NBTTagCompound p2) {
        pos = p0; type = p1; nbt = p2;
    }
    /** getNbtCompound */
    public NBTTagCompound func_148857_g() { return nbt; }
    /** getPos */
    public BlockPos func_179823_a() { return pos; }
    /** getTileEntityType */
    public int func_148853_f() { return type; }
}
