package legacybridge.v1122.org.lwjgl.opengl;

import legacybridge.facade.client.LegacyRender;
import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.v1122.net.minecraft.client.renderer.GlStateManager;

public class GL11 {
    public static void glClear(int p0) { LegacyWorldRender.clear(p0); }
    public static void glBegin(int p0) { LegacyRender.immediateBegin(p0); }
    public static void glEnd() { LegacyRender.immediateEnd(); }
    public static void glColor4f(float p0, float p1, float p2, float p3) { GlStateManager.func_179131_c(p0, p1, p2, p3); }
    // GL_SCISSOR_TEST (0x0C11) clips legacy GUI drawing (IC2's ScrollableList); LegacyRender keeps the ones that change a quad's look (blend, texture, lighting, depth test).
    private static boolean scissorOn;
    private static int[] scissorRect;
    private static void applyScissor() {
        var d = LegacyRender.draw();
        if (d == null) return;
        d.noScissor();
        if (scissorOn && scissorRect != null) d.scissor(scissorRect[0], scissorRect[1], scissorRect[2], scissorRect[3]);
    }
    public static void glEnable(int cap) { if (cap == 0x0C11 && !scissorOn) { scissorOn = true; applyScissor(); } else LegacyRender.capability(cap, true); }
    public static void glDisable(int cap) { if (cap == 0x0C11 && scissorOn) { scissorOn = false; applyScissor(); } else LegacyRender.capability(cap, false); }
    public static boolean glIsEnabled(int cap) {
        return cap == 0x0C11 ? scissorOn : LegacyRender.capability(cap);
    }
    public static void glLoadIdentity() { LegacyWorldRender.loadIdentity(); }
    public static void glLineWidth(float p0) { LegacyWorldRender.lineWidth = p0; }
    public static void glMatrixMode(int p0) { LegacyWorldRender.matrixMode(p0); }
    public static void glOrtho(double p0, double p1, double p2, double p3, double p4, double p5) { LegacyWorldRender.ortho(p0, p1, p2, p3, p4, p5); }
    public static void glScissor(int x, int y, int width, int height) { scissorRect = new int[] {x, y, width, height}; if (scissorOn) applyScissor(); }
    public static void glRotatef(float p0, float p1, float p2, float p3) { GlStateManager.func_179114_b(p0, p1, p2, p3); }
    public static void glPushMatrix() { GlStateManager.func_179094_E(); }
    public static void glPopMatrix() { GlStateManager.func_179121_F(); }
    public static void glPushAttrib(int p0) { LegacyRender.pushAttrib(); }
    public static void glPopAttrib() { LegacyRender.popAttrib(); }
    public static void glVertex3d(double p0, double p1, double p2) { LegacyRender.immediateVertex(p0, p1, p2); }
    public static void glTranslatef(float p0, float p1, float p2) { GlStateManager.func_179109_b(p0, p1, p2); }
    /**
     * glTexImage2D with pixels: level 0 of the bound texture becomes a modern texture (LegacyRender.upload). Packed ARGB
     * (GL_BGRA + UNSIGNED_INT_8_8_8_8_REV, 1.12.2's TextureUtil layout) is taken as is; GL_RGBA bytes are reordered.
     * shortcut: other formats and mipmap levels are ignored; add them when a mod uploads one.
     */
    public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, java.nio.IntBuffer pixels) {
        if (level != 0 || pixels == null) return;
        LegacyRender.upload(width, height, argb(width, height, format, type, pixels));
    }
    public static void glTexSubImage2D(int target, int level, int x, int y, int width, int height, int format, int type, java.nio.IntBuffer pixels) {
        if (level == 0 && pixels != null) LegacyRender.updateRegion(x, y, width, height, argb(width, height, format, type, pixels));
    }
    private static int[] argb(int width, int height, int format, int type, java.nio.IntBuffer pixels) {
        int[] px = new int[Math.min(pixels.remaining(), width * height)];
        pixels.duplicate().get(px);
        if (format == 0x1908 && type == 0x1401) // GL_RGBA, GL_UNSIGNED_BYTE: bytes R G B A, read little-endian as ABGR
            for (int i = 0; i < px.length; i++) { int c = px[i]; px[i] = (c & 0xFF00FF00) | (c & 0xFF) << 16 | (c >> 16 & 0xFF); }
        return px;
    }
    /** shortcut: ignored; textures keep today's nearest filtering and clamping. Pass through if a mod's texture needs linear filtering or wrapping. */
    public static void glTexParameterf(int target, int name, float value) {}
    /** shortcut: ignored, as glTexParameterf */
    public static void glTexParameteri(int target, int name, int value) {}
    protected GL11() {}
    public static void glCallList(int p0) { LegacyWorldRender.callList(p0); }
    public static void glDeleteLists(int p0, int p1) { LegacyWorldRender.deleteLists(p0, p1); }
    public static void glColor3f(float p0, float p1, float p2) { GlStateManager.func_179131_c(p0, p1, p2, 1F); }
    public static int glGenLists(int p0) { return LegacyWorldRender.genLists(p0); }
    public static void glNewList(int p0, int p1) { LegacyWorldRender.newList(p0, p1); }
    public static void glEndList() { LegacyWorldRender.endList(); }
    public static void glScaled(double p0, double p1, double p2) { GlStateManager.func_179139_a(p0, p1, p2); }
    public static void glVertex2d(double p0, double p1) { LegacyRender.immediateVertex(p0, p1, 0); }
    public static void glTranslated(double p0, double p1, double p2) { GlStateManager.func_179137_b(p0, p1, p2); }
    public static void glScalef(float p0, float p1, float p2) { GlStateManager.func_179152_a(p0, p1, p2); }
    public static void glRotated(double p0, double p1, double p2, double p3) { GlStateManager.func_179114_b((float) p0, (float) p1, (float) p2, (float) p3); }
    public static void glBindTexture(int p0, int p1) {
        if (p0 == 0x0DE1) LegacyRender.bindGl(p1); // GL_TEXTURE_2D
    }
    public static void glViewport(int p0, int p1, int p2, int p3) { LegacyWorldRender.viewport(p0, p1, p2, p3); }
    public static void glBlendFunc(int p0, int p1) {
        LegacyRender.additive = p1 == 1;
    }
    /** Legacy Mods Compat: the density a RenderFogEvent handler set (GL_FOG_DENSITY), 0 for none. */
    public static float legacyBridgeFogDensity;
    public static void glFogf(int p0, float p1) {
        if (p0 == 2914) legacyBridgeFogDensity = p1;
    }
    public static void glFogi(int p0, int p1) {
    }
    public static void glMultMatrix(java.nio.DoubleBuffer p0) { LegacyWorldRender.multiply(p0); }
    public static void glTexCoord2d(double p0, double p1) { LegacyRender.immediateTex(p0, p1); }
    public static int glGenTextures() {
        return LegacyRender.genTexture();
    }
    public static void glTexCoord2f(float p0, float p1) {
        LegacyRender.immediateTex(p0, p1);
    }
    /** no error */
    public static int glGetError() { return 0; }
    /** glIsEnabled by another name */
    public static boolean glGetBoolean(int p0) { return LegacyRender.capability(p0); }
    public static void glMultMatrix(java.nio.FloatBuffer p0) { var d = java.nio.DoubleBuffer.allocate(16); for (int i = 0; i < 16; i++) d.put(i, p0.get(p0.position() + i)); LegacyWorldRender.multiply(d); }
    public static void glVertex3f(float p0, float p1, float p2) { LegacyRender.immediateVertex(p0, p1, p2); }
    public static void glColor4b(byte r, byte g, byte b, byte a) { glColor4f(Math.max(0, r) / 127F, Math.max(0, g) / 127F, Math.max(0, b) / 127F, Math.max(0, a) / 127F); }
    public static void glColor4d(double r, double g, double b, double a) { glColor4f((float) r, (float) g, (float) b, (float) a); }
    public static void glLoadMatrix(java.nio.FloatBuffer p0) { LegacyWorldRender.load(p0); }
}
