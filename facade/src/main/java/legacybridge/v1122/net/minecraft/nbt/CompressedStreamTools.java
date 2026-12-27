// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.nbt;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class CompressedStreamTools {
    /** read: standard binary NBT (D20, through the backend); without a tracker, 1.12.2's packet limit */
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_152456_a(java.io.DataInput in, legacybridge.v1122.net.minecraft.nbt.NBTSizeTracker tracker) throws java.io.IOException { return (NBTTagCompound) legacybridge.facade.backend.Backend.Holder.get().readNbt(in, tracker == null ? 2097152L : tracker.legacyBridgeMax); }
    /** write: standard binary NBT (D20, through the backend) */
    public static void func_74800_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt, java.io.DataOutput out) throws java.io.IOException { legacybridge.facade.backend.Backend.Holder.get().writeNbt(nbt, out); }
    protected CompressedStreamTools() {}
    // ---- added by tools/stubgen --merge
    /** readCompressed: gzipped binary NBT */
    public static NBTTagCompound func_74796_a(java.io.InputStream in) throws java.io.IOException {
        try (var d = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(in)))) { return func_152456_a(d, NBTSizeTracker.field_152451_a); }
    }
    /** writeCompressed: gzipped binary NBT */
    public static void func_74799_a(NBTTagCompound nbt, java.io.OutputStream out) throws java.io.IOException {
        try (var d = new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.util.zip.GZIPOutputStream(out)))) { func_74800_a(nbt, d); }
    }
    /** read */
    public static NBTTagCompound func_74794_a(java.io.DataInputStream in) throws java.io.IOException { return func_152456_a(in, NBTSizeTracker.field_152451_a); }
}
