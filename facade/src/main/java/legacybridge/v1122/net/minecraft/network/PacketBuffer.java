// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.network;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class PacketBuffer extends io.netty.buffer.ByteBuf {
    private final io.netty.buffer.ByteBuf field_150794_a; // buf: every ByteBuf call goes to it, as in 1.12.2 (D20)
    public PacketBuffer(io.netty.buffer.ByteBuf p0) { field_150794_a = p0; }
    public int capacity() { return field_150794_a.capacity(); }
    public io.netty.buffer.ByteBuf capacity(int p0) { return field_150794_a.capacity(p0); }
    public int maxCapacity() { return field_150794_a.maxCapacity(); }
    public io.netty.buffer.ByteBufAllocator alloc() { return field_150794_a.alloc(); }
    public java.nio.ByteOrder order() { return field_150794_a.order(); }
    public io.netty.buffer.ByteBuf order(java.nio.ByteOrder p0) { return field_150794_a.order(p0); }
    public io.netty.buffer.ByteBuf unwrap() { return field_150794_a.unwrap(); }
    public boolean isDirect() { return field_150794_a.isDirect(); }
    public boolean isReadOnly() { return field_150794_a.isReadOnly(); }
    public io.netty.buffer.ByteBuf asReadOnly() { return field_150794_a.asReadOnly(); }
    public int readerIndex() { return field_150794_a.readerIndex(); }
    public io.netty.buffer.ByteBuf readerIndex(int p0) { return field_150794_a.readerIndex(p0); }
    public int writerIndex() { return field_150794_a.writerIndex(); }
    public io.netty.buffer.ByteBuf writerIndex(int p0) { return field_150794_a.writerIndex(p0); }
    public io.netty.buffer.ByteBuf setIndex(int p0, int p1) { return field_150794_a.setIndex(p0, p1); }
    public int readableBytes() { return field_150794_a.readableBytes(); }
    public int writableBytes() { return field_150794_a.writableBytes(); }
    public int maxWritableBytes() { return field_150794_a.maxWritableBytes(); }
    public boolean isReadable() { return field_150794_a.isReadable(); }
    public boolean isReadable(int p0) { return field_150794_a.isReadable(p0); }
    public boolean isWritable() { return field_150794_a.isWritable(); }
    public boolean isWritable(int p0) { return field_150794_a.isWritable(p0); }
    public io.netty.buffer.ByteBuf clear() { return field_150794_a.clear(); }
    public io.netty.buffer.ByteBuf markReaderIndex() { return field_150794_a.markReaderIndex(); }
    public io.netty.buffer.ByteBuf resetReaderIndex() { return field_150794_a.resetReaderIndex(); }
    public io.netty.buffer.ByteBuf markWriterIndex() { return field_150794_a.markWriterIndex(); }
    public io.netty.buffer.ByteBuf resetWriterIndex() { return field_150794_a.resetWriterIndex(); }
    public io.netty.buffer.ByteBuf discardReadBytes() { return field_150794_a.discardReadBytes(); }
    public io.netty.buffer.ByteBuf discardSomeReadBytes() { return field_150794_a.discardSomeReadBytes(); }
    public io.netty.buffer.ByteBuf ensureWritable(int p0) { return field_150794_a.ensureWritable(p0); }
    public int ensureWritable(int p0, boolean p1) { return field_150794_a.ensureWritable(p0, p1); }
    public boolean getBoolean(int p0) { return field_150794_a.getBoolean(p0); }
    public byte getByte(int p0) { return field_150794_a.getByte(p0); }
    public short getUnsignedByte(int p0) { return field_150794_a.getUnsignedByte(p0); }
    public short getShort(int p0) { return field_150794_a.getShort(p0); }
    public short getShortLE(int p0) { return field_150794_a.getShortLE(p0); }
    public int getUnsignedShort(int p0) { return field_150794_a.getUnsignedShort(p0); }
    public int getUnsignedShortLE(int p0) { return field_150794_a.getUnsignedShortLE(p0); }
    public int getMedium(int p0) { return field_150794_a.getMedium(p0); }
    public int getMediumLE(int p0) { return field_150794_a.getMediumLE(p0); }
    public int getUnsignedMedium(int p0) { return field_150794_a.getUnsignedMedium(p0); }
    public int getUnsignedMediumLE(int p0) { return field_150794_a.getUnsignedMediumLE(p0); }
    public int getInt(int p0) { return field_150794_a.getInt(p0); }
    public int getIntLE(int p0) { return field_150794_a.getIntLE(p0); }
    public long getUnsignedInt(int p0) { return field_150794_a.getUnsignedInt(p0); }
    public long getUnsignedIntLE(int p0) { return field_150794_a.getUnsignedIntLE(p0); }
    public long getLong(int p0) { return field_150794_a.getLong(p0); }
    public long getLongLE(int p0) { return field_150794_a.getLongLE(p0); }
    public char getChar(int p0) { return field_150794_a.getChar(p0); }
    public float getFloat(int p0) { return field_150794_a.getFloat(p0); }
    public double getDouble(int p0) { return field_150794_a.getDouble(p0); }
    public io.netty.buffer.ByteBuf getBytes(int p0, io.netty.buffer.ByteBuf p1) { return field_150794_a.getBytes(p0, p1); }
    public io.netty.buffer.ByteBuf getBytes(int p0, io.netty.buffer.ByteBuf p1, int p2) { return field_150794_a.getBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf getBytes(int p0, io.netty.buffer.ByteBuf p1, int p2, int p3) { return field_150794_a.getBytes(p0, p1, p2, p3); }
    public io.netty.buffer.ByteBuf getBytes(int p0, byte[] p1) { return field_150794_a.getBytes(p0, p1); }
    public io.netty.buffer.ByteBuf getBytes(int p0, byte[] p1, int p2, int p3) { return field_150794_a.getBytes(p0, p1, p2, p3); }
    public io.netty.buffer.ByteBuf getBytes(int p0, java.nio.ByteBuffer p1) { return field_150794_a.getBytes(p0, p1); }
    public io.netty.buffer.ByteBuf getBytes(int p0, java.io.OutputStream p1, int p2) throws java.io.IOException { return field_150794_a.getBytes(p0, p1, p2); }
    public int getBytes(int p0, java.nio.channels.GatheringByteChannel p1, int p2) throws java.io.IOException { return field_150794_a.getBytes(p0, p1, p2); }
    public int getBytes(int p0, java.nio.channels.FileChannel p1, long p2, int p3) throws java.io.IOException { return field_150794_a.getBytes(p0, p1, p2, p3); }
    public java.lang.CharSequence getCharSequence(int p0, int p1, java.nio.charset.Charset p2) { return field_150794_a.getCharSequence(p0, p1, p2); }
    public io.netty.buffer.ByteBuf setBoolean(int p0, boolean p1) { return field_150794_a.setBoolean(p0, p1); }
    public io.netty.buffer.ByteBuf setByte(int p0, int p1) { return field_150794_a.setByte(p0, p1); }
    public io.netty.buffer.ByteBuf setShort(int p0, int p1) { return field_150794_a.setShort(p0, p1); }
    public io.netty.buffer.ByteBuf setShortLE(int p0, int p1) { return field_150794_a.setShortLE(p0, p1); }
    public io.netty.buffer.ByteBuf setMedium(int p0, int p1) { return field_150794_a.setMedium(p0, p1); }
    public io.netty.buffer.ByteBuf setMediumLE(int p0, int p1) { return field_150794_a.setMediumLE(p0, p1); }
    public io.netty.buffer.ByteBuf setInt(int p0, int p1) { return field_150794_a.setInt(p0, p1); }
    public io.netty.buffer.ByteBuf setIntLE(int p0, int p1) { return field_150794_a.setIntLE(p0, p1); }
    public io.netty.buffer.ByteBuf setLong(int p0, long p1) { return field_150794_a.setLong(p0, p1); }
    public io.netty.buffer.ByteBuf setLongLE(int p0, long p1) { return field_150794_a.setLongLE(p0, p1); }
    public io.netty.buffer.ByteBuf setChar(int p0, int p1) { return field_150794_a.setChar(p0, p1); }
    public io.netty.buffer.ByteBuf setFloat(int p0, float p1) { return field_150794_a.setFloat(p0, p1); }
    public io.netty.buffer.ByteBuf setDouble(int p0, double p1) { return field_150794_a.setDouble(p0, p1); }
    public io.netty.buffer.ByteBuf setBytes(int p0, io.netty.buffer.ByteBuf p1) { return field_150794_a.setBytes(p0, p1); }
    public io.netty.buffer.ByteBuf setBytes(int p0, io.netty.buffer.ByteBuf p1, int p2) { return field_150794_a.setBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf setBytes(int p0, io.netty.buffer.ByteBuf p1, int p2, int p3) { return field_150794_a.setBytes(p0, p1, p2, p3); }
    public io.netty.buffer.ByteBuf setBytes(int p0, byte[] p1) { return field_150794_a.setBytes(p0, p1); }
    public io.netty.buffer.ByteBuf setBytes(int p0, byte[] p1, int p2, int p3) { return field_150794_a.setBytes(p0, p1, p2, p3); }
    public io.netty.buffer.ByteBuf setBytes(int p0, java.nio.ByteBuffer p1) { return field_150794_a.setBytes(p0, p1); }
    public int setBytes(int p0, java.io.InputStream p1, int p2) throws java.io.IOException { return field_150794_a.setBytes(p0, p1, p2); }
    public int setBytes(int p0, java.nio.channels.ScatteringByteChannel p1, int p2) throws java.io.IOException { return field_150794_a.setBytes(p0, p1, p2); }
    public int setBytes(int p0, java.nio.channels.FileChannel p1, long p2, int p3) throws java.io.IOException { return field_150794_a.setBytes(p0, p1, p2, p3); }
    public io.netty.buffer.ByteBuf setZero(int p0, int p1) { return field_150794_a.setZero(p0, p1); }
    public int setCharSequence(int p0, java.lang.CharSequence p1, java.nio.charset.Charset p2) { return field_150794_a.setCharSequence(p0, p1, p2); }
    public boolean readBoolean() { return field_150794_a.readBoolean(); }
    public byte readByte() { return field_150794_a.readByte(); }
    public short readUnsignedByte() { return field_150794_a.readUnsignedByte(); }
    public short readShort() { return field_150794_a.readShort(); }
    public short readShortLE() { return field_150794_a.readShortLE(); }
    public int readUnsignedShort() { return field_150794_a.readUnsignedShort(); }
    public int readUnsignedShortLE() { return field_150794_a.readUnsignedShortLE(); }
    public int readMedium() { return field_150794_a.readMedium(); }
    public int readMediumLE() { return field_150794_a.readMediumLE(); }
    public int readUnsignedMedium() { return field_150794_a.readUnsignedMedium(); }
    public int readUnsignedMediumLE() { return field_150794_a.readUnsignedMediumLE(); }
    public int readInt() { return field_150794_a.readInt(); }
    public int readIntLE() { return field_150794_a.readIntLE(); }
    public long readUnsignedInt() { return field_150794_a.readUnsignedInt(); }
    public long readUnsignedIntLE() { return field_150794_a.readUnsignedIntLE(); }
    public long readLong() { return field_150794_a.readLong(); }
    public long readLongLE() { return field_150794_a.readLongLE(); }
    public char readChar() { return field_150794_a.readChar(); }
    public float readFloat() { return field_150794_a.readFloat(); }
    public double readDouble() { return field_150794_a.readDouble(); }
    public io.netty.buffer.ByteBuf readBytes(int p0) { return field_150794_a.readBytes(p0); }
    public io.netty.buffer.ByteBuf readSlice(int p0) { return field_150794_a.readSlice(p0); }
    public io.netty.buffer.ByteBuf readRetainedSlice(int p0) { return field_150794_a.readRetainedSlice(p0); }
    public io.netty.buffer.ByteBuf readBytes(io.netty.buffer.ByteBuf p0) { return field_150794_a.readBytes(p0); }
    public io.netty.buffer.ByteBuf readBytes(io.netty.buffer.ByteBuf p0, int p1) { return field_150794_a.readBytes(p0, p1); }
    public io.netty.buffer.ByteBuf readBytes(io.netty.buffer.ByteBuf p0, int p1, int p2) { return field_150794_a.readBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf readBytes(byte[] p0) { return field_150794_a.readBytes(p0); }
    public io.netty.buffer.ByteBuf readBytes(byte[] p0, int p1, int p2) { return field_150794_a.readBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf readBytes(java.nio.ByteBuffer p0) { return field_150794_a.readBytes(p0); }
    public io.netty.buffer.ByteBuf readBytes(java.io.OutputStream p0, int p1) throws java.io.IOException { return field_150794_a.readBytes(p0, p1); }
    public int readBytes(java.nio.channels.GatheringByteChannel p0, int p1) throws java.io.IOException { return field_150794_a.readBytes(p0, p1); }
    public java.lang.CharSequence readCharSequence(int p0, java.nio.charset.Charset p1) { return field_150794_a.readCharSequence(p0, p1); }
    public int readBytes(java.nio.channels.FileChannel p0, long p1, int p2) throws java.io.IOException { return field_150794_a.readBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf skipBytes(int p0) { return field_150794_a.skipBytes(p0); }
    public io.netty.buffer.ByteBuf writeBoolean(boolean p0) { return field_150794_a.writeBoolean(p0); }
    public io.netty.buffer.ByteBuf writeByte(int p0) { return field_150794_a.writeByte(p0); }
    public io.netty.buffer.ByteBuf writeShort(int p0) { return field_150794_a.writeShort(p0); }
    public io.netty.buffer.ByteBuf writeShortLE(int p0) { return field_150794_a.writeShortLE(p0); }
    public io.netty.buffer.ByteBuf writeMedium(int p0) { return field_150794_a.writeMedium(p0); }
    public io.netty.buffer.ByteBuf writeMediumLE(int p0) { return field_150794_a.writeMediumLE(p0); }
    public io.netty.buffer.ByteBuf writeInt(int p0) { return field_150794_a.writeInt(p0); }
    public io.netty.buffer.ByteBuf writeIntLE(int p0) { return field_150794_a.writeIntLE(p0); }
    public io.netty.buffer.ByteBuf writeLong(long p0) { return field_150794_a.writeLong(p0); }
    public io.netty.buffer.ByteBuf writeLongLE(long p0) { return field_150794_a.writeLongLE(p0); }
    public io.netty.buffer.ByteBuf writeChar(int p0) { return field_150794_a.writeChar(p0); }
    public io.netty.buffer.ByteBuf writeFloat(float p0) { return field_150794_a.writeFloat(p0); }
    public io.netty.buffer.ByteBuf writeDouble(double p0) { return field_150794_a.writeDouble(p0); }
    public io.netty.buffer.ByteBuf writeBytes(io.netty.buffer.ByteBuf p0) { return field_150794_a.writeBytes(p0); }
    public io.netty.buffer.ByteBuf writeBytes(io.netty.buffer.ByteBuf p0, int p1) { return field_150794_a.writeBytes(p0, p1); }
    public io.netty.buffer.ByteBuf writeBytes(io.netty.buffer.ByteBuf p0, int p1, int p2) { return field_150794_a.writeBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf writeBytes(byte[] p0) { return field_150794_a.writeBytes(p0); }
    public io.netty.buffer.ByteBuf writeBytes(byte[] p0, int p1, int p2) { return field_150794_a.writeBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf writeBytes(java.nio.ByteBuffer p0) { return field_150794_a.writeBytes(p0); }
    public int writeBytes(java.io.InputStream p0, int p1) throws java.io.IOException { return field_150794_a.writeBytes(p0, p1); }
    public int writeBytes(java.nio.channels.ScatteringByteChannel p0, int p1) throws java.io.IOException { return field_150794_a.writeBytes(p0, p1); }
    public int writeBytes(java.nio.channels.FileChannel p0, long p1, int p2) throws java.io.IOException { return field_150794_a.writeBytes(p0, p1, p2); }
    public io.netty.buffer.ByteBuf writeZero(int p0) { return field_150794_a.writeZero(p0); }
    public int writeCharSequence(java.lang.CharSequence p0, java.nio.charset.Charset p1) { return field_150794_a.writeCharSequence(p0, p1); }
    public int indexOf(int p0, int p1, byte p2) { return field_150794_a.indexOf(p0, p1, p2); }
    public int bytesBefore(byte p0) { return field_150794_a.bytesBefore(p0); }
    public int bytesBefore(int p0, byte p1) { return field_150794_a.bytesBefore(p0, p1); }
    public int bytesBefore(int p0, int p1, byte p2) { return field_150794_a.bytesBefore(p0, p1, p2); }
    public int forEachByte(io.netty.util.ByteProcessor p0) { return field_150794_a.forEachByte(p0); }
    public int forEachByte(int p0, int p1, io.netty.util.ByteProcessor p2) { return field_150794_a.forEachByte(p0, p1, p2); }
    public int forEachByteDesc(io.netty.util.ByteProcessor p0) { return field_150794_a.forEachByteDesc(p0); }
    public int forEachByteDesc(int p0, int p1, io.netty.util.ByteProcessor p2) { return field_150794_a.forEachByteDesc(p0, p1, p2); }
    public io.netty.buffer.ByteBuf copy() { return field_150794_a.copy(); }
    public io.netty.buffer.ByteBuf copy(int p0, int p1) { return field_150794_a.copy(p0, p1); }
    public io.netty.buffer.ByteBuf slice() { return field_150794_a.slice(); }
    public io.netty.buffer.ByteBuf retainedSlice() { return field_150794_a.retainedSlice(); }
    public io.netty.buffer.ByteBuf slice(int p0, int p1) { return field_150794_a.slice(p0, p1); }
    public io.netty.buffer.ByteBuf retainedSlice(int p0, int p1) { return field_150794_a.retainedSlice(p0, p1); }
    public io.netty.buffer.ByteBuf duplicate() { return field_150794_a.duplicate(); }
    public io.netty.buffer.ByteBuf retainedDuplicate() { return field_150794_a.retainedDuplicate(); }
    public int nioBufferCount() { return field_150794_a.nioBufferCount(); }
    public java.nio.ByteBuffer nioBuffer() { return field_150794_a.nioBuffer(); }
    public java.nio.ByteBuffer nioBuffer(int p0, int p1) { return field_150794_a.nioBuffer(p0, p1); }
    public java.nio.ByteBuffer internalNioBuffer(int p0, int p1) { return field_150794_a.internalNioBuffer(p0, p1); }
    public java.nio.ByteBuffer[] nioBuffers() { return field_150794_a.nioBuffers(); }
    public java.nio.ByteBuffer[] nioBuffers(int p0, int p1) { return field_150794_a.nioBuffers(p0, p1); }
    public boolean hasArray() { return field_150794_a.hasArray(); }
    public byte[] array() { return field_150794_a.array(); }
    public int arrayOffset() { return field_150794_a.arrayOffset(); }
    public boolean hasMemoryAddress() { return field_150794_a.hasMemoryAddress(); }
    public long memoryAddress() { return field_150794_a.memoryAddress(); }
    public java.lang.String toString(java.nio.charset.Charset p0) { return field_150794_a.toString(p0); }
    public java.lang.String toString(int p0, int p1, java.nio.charset.Charset p2) { return field_150794_a.toString(p0, p1, p2); }
    public int hashCode() { return field_150794_a.hashCode(); }
    public boolean equals(java.lang.Object p0) { return field_150794_a.equals(p0); }
    public int compareTo(io.netty.buffer.ByteBuf p0) { return field_150794_a.compareTo(p0); }
    public java.lang.String toString() { return field_150794_a.toString(); }
    public io.netty.buffer.ByteBuf retain(int p0) { return field_150794_a.retain(p0); }
    public io.netty.buffer.ByteBuf retain() { return field_150794_a.retain(); }
    public io.netty.buffer.ByteBuf touch() { return field_150794_a.touch(); }
    public io.netty.buffer.ByteBuf touch(java.lang.Object p0) { return field_150794_a.touch(p0); }
    public int refCnt() { return field_150794_a.refCnt(); }
    public boolean release() { return field_150794_a.release(); }
    public boolean release(int p0) { return field_150794_a.release(p0); }
    protected PacketBuffer() { this(null); }
    // ---- added by tools/stubgen --merge

    // ---- 1.12.2's helpers (D20)
    /** readVarInt */
    public int func_150792_a() {
        int value = 0, shift = 0;
        byte b;
        do {
            b = readByte();
            value |= (b & 0x7F) << shift;
            shift += 7;
            if (shift > 35) throw new RuntimeException("VarInt too big");
        } while ((b & 0x80) != 0);
        return value;
    }
    /** writeVarInt */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_150787_b(int v) {
        while ((v & ~0x7F) != 0) { writeByte(v & 0x7F | 0x80); v >>>= 7; }
        writeByte(v);
        return this;
    }
    /** writeByteArray */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_179250_a(byte[] b) { func_150787_b(b.length); writeBytes(b); return this; }
    /** readByteArray */
    public byte[] func_179251_a() {
        int n = func_150792_a();
        if (n > readableBytes()) throw new IllegalStateException("ByteArray with size " + n + " is bigger than allowed " + readableBytes());
        byte[] b = new byte[n];
        readBytes(b);
        return b;
    }
    /** readBlockPos */
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_179259_c() { return legacybridge.v1122.net.minecraft.util.math.BlockPos.func_177969_a(readLong()); }
    /** writeBlockPos */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_179255_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { writeLong(pos.func_177986_g()); return this; }
    /** readEnumValue */
    public java.lang.Enum func_179257_a(java.lang.Class c) { return ((java.lang.Enum[]) c.getEnumConstants())[func_150792_a()]; }
    /** writeEnumValue */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_179249_a(java.lang.Enum e) { return func_150787_b(e.ordinal()); }
    /** writeUniqueId */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_179252_a(java.util.UUID id) { writeLong(id.getMostSignificantBits()); writeLong(id.getLeastSignificantBits()); return this; }
    /** readUniqueId */
    public java.util.UUID func_179253_g() { return new java.util.UUID(readLong(), readLong()); }
    /** writeCompoundTag: a 0 byte for none, else binary NBT */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_150786_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound nbt) {
        if (nbt == null) { writeByte(0); return this; }
        try { legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74800_a(nbt, new io.netty.buffer.ByteBufOutputStream(this)); }
        catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
        return this;
    }
    /** readCompoundTag */
    public legacybridge.v1122.net.minecraft.nbt.NBTTagCompound func_150793_b() {
        int start = readerIndex();
        if (readByte() == 0) return null;
        readerIndex(start);
        try { return legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_152456_a(new io.netty.buffer.ByteBufInputStream(this), null); }
        catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    /** writeItemStack: item id, count, metadata, its NBT */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_150788_a(legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        if (stack.func_190926_b()) { writeShort(-1); return this; }
        writeShort(legacybridge.v1122.net.minecraft.item.Item.func_150891_b(stack.func_77973_b()));
        writeByte(stack.func_190916_E());
        writeShort(stack.func_77960_j());
        return func_150786_a(stack.func_77978_p());
    }
    /** readItemStack */
    public legacybridge.v1122.net.minecraft.item.ItemStack func_150791_c() {
        int id = readShort();
        if (id < 0) return legacybridge.v1122.net.minecraft.item.ItemStack.field_190927_a;
        int count = readByte(), meta = readShort();
        var stack = new legacybridge.v1122.net.minecraft.item.ItemStack(legacybridge.v1122.net.minecraft.item.Item.func_150899_d(id), count, meta);
        stack.func_77982_d(func_150793_b());
        return stack;
    }
    /** readString */
    public java.lang.String func_150789_c(int max) {
        int n = func_150792_a();
        if (n > max * 4 || n < 0) throw new IllegalStateException("String too long: " + n);
        String out = toString(readerIndex(), n, java.nio.charset.StandardCharsets.UTF_8);
        readerIndex(readerIndex() + n);
        if (out.length() > max) throw new IllegalStateException("String too long: " + out.length());
        return out;
    }
    /** writeString */
    public legacybridge.v1122.net.minecraft.network.PacketBuffer func_180714_a(java.lang.String s) {
        byte[] b = s.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        func_150787_b(b.length);
        writeBytes(b);
        return this;
    }
}
