package legacybridge.v1122.net.minecraftforge.fml.common.network;

import io.netty.buffer.ByteBuf;

public class ByteBufUtils {
    /** As Forge 1.12.2: a varint length (at most 2 bytes), then the UTF-8 bytes. */
    public static String readUTF8String(ByteBuf from) {
        int len = readVarInt(from, 2);
        String s = from.toString(from.readerIndex(), len, java.nio.charset.StandardCharsets.UTF_8);
        from.readerIndex(from.readerIndex() + len);
        return s;
    }
    public static void writeUTF8String(ByteBuf to, String string) {
        byte[] b = string.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        if (varIntByteCount(b.length) >= 3) throw new IllegalArgumentException("The string is too long for this encoding.");
        writeVarInt(to, b.length, 2);
        to.writeBytes(b);
    }
    /** As Forge 1.12.2: PacketBuffer's item stack format. */
    public static void writeItemStack(ByteBuf to, legacybridge.v1122.net.minecraft.item.ItemStack stack) {
        new legacybridge.v1122.net.minecraft.network.PacketBuffer(to).func_150788_a(stack);
    }
    public static legacybridge.v1122.net.minecraft.item.ItemStack readItemStack(ByteBuf from) {
        return new legacybridge.v1122.net.minecraft.network.PacketBuffer(from).func_150791_c();
    }
    /** 1.12.2: a zero byte for none, else the compound uncompressed, named "" (CompressedStreamTools.write) */
    public static void writeTag(ByteBuf buf, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {
        if (tag == null) { buf.writeByte(0); return; }
        try { legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74800_a(tag, new io.netty.buffer.ByteBufOutputStream(buf)); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    public static legacybridge.v1122.net.minecraft.nbt.NBTTagCompound readTag(ByteBuf buf) {
        int at = buf.readerIndex();
        if (buf.readByte() == 0) return null;
        buf.readerIndex(at);
        try { return legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_152456_a(new io.netty.buffer.ByteBufInputStream(buf), null); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
    }
    protected ByteBufUtils() {}
    /** As Forge 1.12.2: 7 bits a byte, low first; maxSize (1..5) bytes at most. ProjectE's EMC table is sent with these. */
    public static int readVarInt(ByteBuf from, int maxSize) {
        if (maxSize < 1 || maxSize > 5) throw new IllegalArgumentException("Varint length is between 1 and 5, not " + maxSize);
        int value = 0, n = 0;
        byte b;
        do {
            b = from.readByte();
            value |= (b & 127) << n++ * 7;
            if (n > maxSize) throw new RuntimeException("VarInt too big");
        } while ((b & 128) == 128);
        return value;
    }
    public static void writeVarInt(ByteBuf to, int toWrite, int maxSize) {
        if (varIntByteCount(toWrite) > maxSize) throw new IllegalArgumentException("Integer is too big for " + maxSize + " bytes");
        while ((toWrite & -128) != 0) { to.writeByte(toWrite & 127 | 128); toWrite >>>= 7; }
        to.writeByte(toWrite);
    }
    public static int varIntByteCount(int toCount) {
        for (int i = 1; i < 5; i++) if ((toCount & -1 << i * 7) == 0) return i;
        return 5;
    }
}
