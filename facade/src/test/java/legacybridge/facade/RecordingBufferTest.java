package legacybridge.facade;

import legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder;
import legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import legacybridge.v1122.net.minecraftforge.client.model.pipeline.LightUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

class RecordingBufferTest {
    /** A mod's own buffer (one that bakes quads from what it was given) gets its vertices back, and Forge's unpack reads them. */
    @Test void subclassKeepsItsVertices() {
        var b = new BufferBuilder(16) {};
        var format = DefaultVertexFormats.field_176599_b;
        b.func_181668_a(7, format);
        b.func_181662_b(1, 2, 3).func_181669_b(255, 0, 0, 255).func_187315_a(0.5, 0.25).func_181663_c(0, 1, 0).func_181675_d();
        b.func_178977_d();
        assertEquals(1, b.func_178989_h());
        var data = b.func_181672_a().func_179013_a();
        var out = new float[4];
        LightUtil.unpack(data, out, format, 0, 0);
        assertArrayEquals(new float[] {1, 2, 3, 0}, out);
        LightUtil.unpack(data, out, format, 0, 2);
        assertArrayEquals(new float[] {0.5F, 0.25F, 0, 0}, out);
        LightUtil.unpack(data, out, format, 0, 3);
        assertArrayEquals(new float[] {0, 1, 0, 0}, out);
    }
}
