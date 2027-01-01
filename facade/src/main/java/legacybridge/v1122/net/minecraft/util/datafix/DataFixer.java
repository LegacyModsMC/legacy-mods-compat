package legacybridge.v1122.net.minecraft.util.datafix;

public class DataFixer implements IDataFixer {
    public DataFixer(int version) {}
    protected DataFixer() {}
    /** process: bring saved data up to date. shortcut: handed back as is (the bridge only reads 1.12.2-shaped data it wrote itself) */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_188257_a(IFixType type, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { return data; }
    /** registerWalker: shortcut, walkers are accepted and not run (no NBT versioning) */
    public void func_188258_a(FixTypes p0, IDataWalker p1) {}
}
