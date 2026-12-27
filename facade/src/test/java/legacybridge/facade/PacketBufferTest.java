package legacybridge.facade;

import io.netty.buffer.Unpooled;
import legacybridge.v1122.net.minecraft.network.PacketBuffer;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PacketBufferTest {
    @Test void helpersRoundTrip() {
        PacketBuffer b = new PacketBuffer(Unpooled.buffer());
        b.func_150787_b(300).func_150787_b(-1);                // VarInt, incl. negative (5 bytes)
        b.func_180714_a("Grüße");                              // UTF-8 string
        b.func_179255_a(new BlockPos(-30000000 + 1, 255, 29999999)); // BlockPos as long
        b.func_179252_a(new java.util.UUID(1, -2));
        b.func_179250_a(new byte[]{1, 2, 3});
        b.writeInt(42);                                         // a plain ByteBuf call passes through
        assertEquals(300, b.func_150792_a());
        assertEquals(-1, b.func_150792_a());
        assertEquals("Grüße", b.func_150789_c(32767));
        BlockPos p = b.func_179259_c();
        assertEquals(-29999999, p.func_177958_n());
        assertEquals(255, p.func_177956_o());
        assertEquals(29999999, p.func_177952_p());
        assertEquals(new java.util.UUID(1, -2), b.func_179253_g());
        assertArrayEquals(new byte[]{1, 2, 3}, b.func_179251_a());
        assertEquals(42, b.readInt());
        assertEquals(0, b.readableBytes());
    }
}
