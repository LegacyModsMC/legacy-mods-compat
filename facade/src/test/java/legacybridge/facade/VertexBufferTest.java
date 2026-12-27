package legacybridge.facade;

import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.renderer.Tessellator;
import legacybridge.v1122.net.minecraft.client.renderer.vertex.VertexBuffer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class VertexBufferTest {
    @Test
    void builtOnceDrawnEachTime() {
        LegacyWorldRender.begin();
        var b = Tessellator.func_178181_a().func_178180_c();
        // as BuildCraft's LaserCompiledList.Builder: begin quads, four vertices, finish, reset, upload
        b.func_181668_a(7, null);
        for (int i = 0; i < 4; i++) { b.func_181662_b(i & 1, i >> 1, 0).func_187315_a(0, 0); b.func_181675_d(); }
        b.func_178977_d();
        b.func_178965_a();
        var vbo = new VertexBuffer(null);
        vbo.func_181722_a(b.func_178966_f());
        assertTrue(LegacyWorldRender.end().isEmpty(), "uploading draws nothing");
        for (int frame = 0; frame < 2; frame++) {
            LegacyWorldRender.begin();
            LegacyWorldRender.translate(10, 0, 0);
            vbo.func_177358_a(7);
            var quads = LegacyWorldRender.end();
            assertEquals(1, quads.size());
            assertEquals(10, quads.get(0).xyz()[0], 1e-6, "drawn in the current transform");
        }
    }
}
