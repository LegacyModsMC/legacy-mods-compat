package legacybridge.v1122.net.minecraft.nbt;

import java.io.IOException;

public class CompressedStreamTools {
    /** read: standard binary NBT (D20, through the backend); without a tracker, 1.12.2's packet limit */
    public static NBTTagCompound func_152456_a(java.io.DataInput in, NBTSizeTracker tracker) throws IOException { return (NBTTagCompound) legacybridge.facade.backend.Backend.Holder.get().readNbt(in, tracker == null ? 2097152L : tracker.legacyBridgeMax); }
    /** write: standard binary NBT (D20, through the backend) */
    public static void func_74800_a(NBTTagCompound nbt, java.io.DataOutput out) throws IOException { legacybridge.facade.backend.Backend.Holder.get().writeNbt(nbt, out); }
    public CompressedStreamTools() {}
    /** readCompressed: gzipped binary NBT */
    public static NBTTagCompound func_74796_a(java.io.InputStream in) throws IOException {
        try (var d = new java.io.DataInputStream(new java.io.BufferedInputStream(new java.util.zip.GZIPInputStream(in)))) { return func_152456_a(d, NBTSizeTracker.field_152451_a); }
    }
    /** writeCompressed: gzipped binary NBT */
    public static void func_74799_a(NBTTagCompound nbt, java.io.OutputStream out) throws IOException {
        try (var d = new java.io.DataOutputStream(new java.io.BufferedOutputStream(new java.util.zip.GZIPOutputStream(out)))) { func_74800_a(nbt, d); }
    }
    /** read */
    public static NBTTagCompound func_74794_a(java.io.DataInputStream in) throws IOException { return func_152456_a(in, NBTSizeTracker.field_152451_a); }
}
