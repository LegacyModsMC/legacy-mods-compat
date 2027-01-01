package legacybridge.v1122.net.minecraft.util.datafix;

public interface IDataFixer {
    /** process: nothing to fix, no 1.12.2 data is older than 1.12.2 */
    default legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_188251_a(IFixType p0, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound p1, int p2) { return p1; }
}
