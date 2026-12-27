package legacybridge.facade;

import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.org.lwjgl.opengl.GL11;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TextureMatrixTest {
    private static final float[] XYZ = {0, 0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 0}, UV = {0, 0.25F, 1, 0.25F, 1, 1, 0, 1};

    /** Thaumcraft's golem press flips its texture, not its model (it was drawn upside down, through the floor). */
    @Test
    void textureFlipLeavesTheModelAlone() {
        LegacyWorldRender.begin();
        GL11.glTranslatef(0, 5, 0);
        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        GL11.glScalef(1, -1, 1);
        GL11.glMatrixMode(5888);
        LegacyWorldRender.quad(XYZ, UV);
        GL11.glMatrixMode(5890);
        GL11.glLoadIdentity();
        GL11.glMatrixMode(5888);
        LegacyWorldRender.quad(XYZ, UV);
        var quads = LegacyWorldRender.end();
        assertEquals(6, quads.get(0).xyz()[7], 1e-6, "top stays at the top");
        assertArrayEquals(new float[] {0, 0.75F, 1, 0.75F, 1, 0, 0, 0}, quads.get(0).uv(), 1e-6F, "v flipped, back inside the texture");
        assertArrayEquals(UV, quads.get(1).uv(), "glLoadIdentity ends the flip");
    }

    @Test
    void eachModeHasItsOwnStack() {
        LegacyWorldRender.begin();
        GL11.glPushMatrix();
        GL11.glTranslatef(3, 0, 0);
        GL11.glMatrixMode(5890);
        GL11.glPushMatrix();
        GL11.glScalef(0.5F, 0.5F, 1);
        GL11.glPopMatrix();
        GL11.glMatrixMode(5888);
        LegacyWorldRender.quad(XYZ, UV);
        GL11.glPopMatrix();
        LegacyWorldRender.quad(XYZ, UV);
        GL11.glMatrixMode(5890); // left on by a renderer: the next one starts clean
        var quads = LegacyWorldRender.end();
        assertEquals(3, quads.get(0).xyz()[0], 1e-6, "the texture pop leaves the model's matrix");
        assertArrayEquals(UV, quads.get(0).uv(), "texture matrix popped");
        assertEquals(0, quads.get(1).xyz()[0], 1e-6);
        LegacyWorldRender.begin();
        GL11.glTranslatef(2, 0, 0);
        LegacyWorldRender.quad(XYZ, UV);
        assertEquals(2, LegacyWorldRender.end().get(0).xyz()[0], 1e-6);
    }
}
