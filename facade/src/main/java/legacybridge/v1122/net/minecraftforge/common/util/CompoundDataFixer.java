// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CompoundDataFixer extends legacybridge.v1122.net.minecraft.util.datafix.DataFixer {
    /** shortcut: the bridge never versions NBT, so mods' fixers are accepted and not run; add a version number + run them if an old save ever needs it */
    public legacybridge.v1122.net.minecraftforge.common.util.ModFixs init(java.lang.String modId, int version) { return new legacybridge.v1122.net.minecraftforge.common.util.ModFixs(); }
    public CompoundDataFixer() { super(); }
    @Override public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_188257_a(legacybridge.v1122.net.minecraft.util.datafix.IFixType type, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) { return data; }
}
