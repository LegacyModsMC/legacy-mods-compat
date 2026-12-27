package legacybridge.facade;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import legacybridge.v1122.net.minecraftforge.fml.common.network.ByteBufUtils;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ByteBufUtilsTest {
    @Test
    void varIntsRoundTripInForgeSizes() {
        ByteBuf buf = Unpooled.buffer();
        int[] values = {0, 1, 127, 128, 16383, 16384, 1665, Integer.MAX_VALUE, -1};
        for (int v : values) ByteBufUtils.writeVarInt(buf, v, 5);
        for (int v : values) assertEquals(v, ByteBufUtils.readVarInt(buf, 5));
        assertEquals(0, buf.readableBytes());
        assertEquals(2, ByteBufUtils.varIntByteCount(128));
        assertThrows(IllegalArgumentException.class, () -> ByteBufUtils.writeVarInt(Unpooled.buffer(), 128, 1));
    }

    @Test
    void stringsRoundTrip() {
        ByteBuf buf = Unpooled.buffer();
        ByteBufUtils.writeUTF8String(buf, "pe.key.armor_toggle é");
        ByteBufUtils.writeUTF8String(buf, "");
        assertEquals("pe.key.armor_toggle é", ByteBufUtils.readUTF8String(buf));
        assertEquals("", ByteBufUtils.readUTF8String(buf));
        assertEquals(0, buf.readableBytes());
    }
}
