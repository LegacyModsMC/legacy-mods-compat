package legacybridge.facade;

import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;
import legacybridge.v1122.net.minecraft.client.renderer.Tessellator;
import legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import legacybridge.v1122.org.lwjgl.opengl.GL11;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The GL switches raw GL11 calls share with GlStateManager, and what the captured quads keep of them. */
class GlStateTest {
    private static final int BLEND = 3042, TEXTURE = 3553, LIGHTING = 2896, DEPTH = 2929;
    private static final float[] XYZ = {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0}, UV = {0, 0, 1, 0, 1, 1, 0, 1};

    @BeforeEach void begin() { LegacyWorldRender.begin(); LegacyRender.texture = "test:a.png"; }
    @AfterEach void end() { LegacyWorldRender.end(); }

    private static LegacyWorldRender.Quad quad() {
        LegacyWorldRender.quad(XYZ, UV);
        var quads = LegacyWorldRender.end();
        return quads.get(quads.size() - 1);
    }

    /** Mods turn the light map off by switching to its unit first: the picture stays. */
    @Test void lightMapUnitLeavesThePictureAlone() {
        GlStateManager.func_179138_g(legacybridge.v1122.net.minecraft.client.renderer.OpenGlHelper.field_77476_b);
        GlStateManager.func_179090_x();
        GlStateManager.func_179138_g(legacybridge.v1122.net.minecraft.client.renderer.OpenGlHelper.field_77478_a);
        assertFalse(LegacyRender.textureOff);
        GlStateManager.func_179090_x();
        assertTrue(LegacyRender.textureOff);
    }

    @Test void rawBlendIsGlStateManagersAndDoesNotLeak() {
        GL11.glEnable(BLEND);
        GL11.glBlendFunc(770, 771);
        GL11.glColor4f(0.8F, 0.8F, 0.8F, 0.6F);
        var q = quad();
        assertTrue(q.blend() && !q.additive());
        assertEquals(153, q.argb() >>> 24);
        LegacyWorldRender.begin();
        assertFalse(GL11.glIsEnabled(BLEND));
        GlStateManager.func_179147_l();
        assertTrue(GL11.glIsEnabled(BLEND));
        GL11.glBlendFunc(1, 1);
        assertTrue(quad().additive());
        LegacyWorldRender.begin();
        q = quad();
        assertFalse(q.blend() || q.additive());
    }

    @Test void textureOffIsPlainColourPerCorner() {
        GL11.glDisable(TEXTURE);
        GL11.glDisable(LIGHTING);
        GL11.glDisable(DEPTH);
        var b = Tessellator.func_178181_a().func_178180_c();
        b.func_181668_a(7, DefaultVertexFormats.field_181706_f);
        for (int v = 0; v < 4; v++) b.func_181662_b(XYZ[v * 3], XYZ[v * 3 + 1], 0).func_181669_b(v < 2 ? 255 : 0, 0, 0, 255).func_181675_d();
        Tessellator.func_178181_a().func_78381_a();
        LegacyWorldRender.text("Rex", 0, 0, -1, false);
        GL11.glEnable(TEXTURE);
        GL11.glEnable(LIGHTING);
        GL11.glEnable(DEPTH);
        LegacyWorldRender.quad(XYZ, UV);
        var quads = LegacyWorldRender.end();
        var plain = quads.get(0);
        assertEquals(LegacyRender.WHITE, plain.texture());
        assertTrue(plain.unlit() && plain.through());
        assertEquals(0xFFFF0000, plain.argb(1));
        assertEquals(0xFF000000, plain.argb(2));
        assertTrue(LegacyWorldRender.texts().get(0).through());
        var textured = quads.get(1);
        assertEquals("test:a.png", textured.texture());
        assertNull(textured.argbs());
        assertFalse(textured.unlit() || textured.through());
    }

    @Test void pushedSwitchesComeBack() {
        GL11.glPushAttrib(8256);
        GL11.glDisable(TEXTURE);
        GL11.glEnable(BLEND);
        GL11.glPopAttrib();
        assertTrue(GL11.glIsEnabled(TEXTURE));
        assertFalse(GL11.glIsEnabled(BLEND));
    }

    @Test void coloursOverOneAreFull() {
        GL11.glColor4f(1.2F, 1.2F, 1.2F, 0.7F);
        assertEquals(0xB3FFFFFF, LegacyRender.color());
    }
}
