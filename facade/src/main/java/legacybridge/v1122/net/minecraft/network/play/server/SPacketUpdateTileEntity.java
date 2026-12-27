// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network.play.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class SPacketUpdateTileEntity implements legacybridge.v1122.net.minecraft.network.Packet {
    protected SPacketUpdateTileEntity() {}
    // ---- added by tools/stubgen --merge
    private legacybridge.v1122.net.minecraft.util.math.BlockPos pos;
    private int type;
    private legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt;
    /** Data only: the backend hands it to the client tile's onDataPacket (LegacyBridgeBlockEntity.clientUpdate). */
    public SPacketUpdateTileEntity(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, int p1, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p2) {
        pos = p0; type = p1; nbt = p2;
    }
    /** getNbtCompound */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_148857_g() { return nbt; }
    /** getPos */
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_179823_a() { return pos; }
    /** getTileEntityType */
    public int func_148853_f() { return type; }
}
