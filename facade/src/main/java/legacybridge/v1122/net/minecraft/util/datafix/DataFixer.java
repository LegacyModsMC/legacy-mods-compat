// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util.datafix;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class DataFixer implements legacybridge.v1122.net.minecraft.util.datafix.IDataFixer {
    public DataFixer(int version) {}
    protected DataFixer() {}
    /** process: bring saved data up to date. shortcut: handed back as is (the bridge only reads 1.12.2-shaped data it wrote itself) */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_188257_a(legacybridge.v1122.net.minecraft.util.datafix.IFixType type, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { return data; }
    // ---- added by tools/stubgen --merge
    /** registerWalker: shortcut, walkers are accepted and not run (no NBT versioning) */
    public void func_188258_a(legacybridge.v1122.net.minecraft.util.datafix.FixTypes p0, legacybridge.v1122.net.minecraft.util.datafix.IDataWalker p1) {}
}
