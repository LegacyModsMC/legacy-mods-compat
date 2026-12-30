package legacybridge.v1122.net.minecraft.client.gui;

/** 1.12.2's drawing of a held map: its 128 by 128 colours, a quad for each run of one colour. shortcut: no markers */
public class MapItemRenderer {
    /** renderMap */
    public void func_148250_a(legacybridge.v1122.net.minecraft.world.storage.MapData data, boolean noMarkers) {
        if (data == null) return;
        var backend = legacybridge.facade.backend.Backend.Holder.get();
        var tess = legacybridge.v1122.net.minecraft.client.renderer.Tessellator.func_178181_a();
        var buf = tess.func_178180_c();
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179090_x(); // no texture
        buf.func_181668_a(7, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_181706_f);
        for (int y = 0; y < 128; y++) for (int x = 0, end = 1; x < 128; x = end, end = x + 1) {
            byte colour = data.field_76198_e[x + y * 128];
            while (end < 128 && data.field_76198_e[end + y * 128] == colour) end++;
            int argb = backend.mapColor(colour);
            if (argb >>> 24 == 0) continue;
            int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
            buf.func_181662_b(x, y + 1, -0.01).func_181669_b(r, g, b, 255).func_181675_d();
            buf.func_181662_b(end, y + 1, -0.01).func_181669_b(r, g, b, 255).func_181675_d();
            buf.func_181662_b(end, y, -0.01).func_181669_b(r, g, b, 255).func_181675_d();
            buf.func_181662_b(x, y, -0.01).func_181669_b(r, g, b, 255).func_181675_d();
        }
        tess.func_78381_a();
        legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179098_w();
    }
}
