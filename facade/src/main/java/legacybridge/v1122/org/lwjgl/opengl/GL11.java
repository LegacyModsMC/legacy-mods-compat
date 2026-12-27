// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.org.lwjgl.opengl;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GL11 {
    public static void glClear(int p0) {
        legacybridge.facade.Stub.hit("GL11.glClear(I)V");
    }
    public static void glBegin(int p0) { legacybridge.facade.client.LegacyRender.immediateBegin(p0); }
    public static void glEnd() { legacybridge.facade.client.LegacyRender.immediateEnd(); }
    public static void glColor4f(float p0, float p1, float p2, float p3) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179131_c(p0, p1, p2, p3); }
    // GL_SCISSOR_TEST (0x0C11) clips legacy GUI drawing (IC2's ScrollableList); LegacyRender keeps the ones that change a quad's look (blend, texture, lighting, depth test).
    private static boolean scissorOn;
    private static int[] scissorRect;
    private static void applyScissor() {
        var d = legacybridge.facade.client.LegacyRender.draw();
        if (d == null) return;
        d.noScissor();
        if (scissorOn && scissorRect != null) d.scissor(scissorRect[0], scissorRect[1], scissorRect[2], scissorRect[3]);
    }
    public static void glEnable(int cap) { if (cap == 0x0C11 && !scissorOn) { scissorOn = true; applyScissor(); } else legacybridge.facade.client.LegacyRender.capability(cap, true); }
    public static void glDisable(int cap) { if (cap == 0x0C11 && scissorOn) { scissorOn = false; applyScissor(); } else legacybridge.facade.client.LegacyRender.capability(cap, false); }
    public static boolean glIsEnabled(int cap) {
        return cap == 0x0C11 ? scissorOn : legacybridge.facade.client.LegacyRender.capability(cap);
    }
    public static void glLoadIdentity() { legacybridge.facade.client.LegacyWorldRender.loadIdentity(); }
    public static void glLineWidth(float p0) {
        legacybridge.facade.Stub.hit("GL11.glLineWidth(F)V");
    }
    public static void glMatrixMode(int p0) { legacybridge.facade.client.LegacyWorldRender.matrixMode(p0); }
    public static void glOrtho(double p0, double p1, double p2, double p3, double p4, double p5) {
        legacybridge.facade.Stub.hit("GL11.glOrtho(DDDDDD)V");
    }
    public static void glNormal3f(float p0, float p1, float p2) {
        legacybridge.facade.Stub.hit("GL11.glNormal3f(FFF)V");
    }
    public static void glScissor(int x, int y, int width, int height) { scissorRect = new int[] {x, y, width, height}; if (scissorOn) applyScissor(); }
    public static void glRotatef(float p0, float p1, float p2, float p3) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179114_b(p0, p1, p2, p3); }
    public static void glPushMatrix() { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179094_E(); }
    public static void glPopMatrix() { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179121_F(); }
    public static void glPushAttrib(int p0) { legacybridge.facade.client.LegacyRender.pushAttrib(); }
    public static void glPopAttrib() { legacybridge.facade.client.LegacyRender.popAttrib(); }
    public static void glVertex3d(double p0, double p1, double p2) { legacybridge.facade.client.LegacyRender.immediateVertex(p0, p1, p2); }
    public static void glTranslatef(float p0, float p1, float p2) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179109_b(p0, p1, p2); }
    /**
     * glTexImage2D with pixels: level 0 of the bound texture becomes a modern texture (LegacyRender.upload). Packed ARGB
     * (GL_BGRA + UNSIGNED_INT_8_8_8_8_REV, 1.12.2's TextureUtil layout) is taken as is; GL_RGBA bytes are reordered.
     * shortcut: other formats and mipmap levels are ignored; add them when a mod uploads one.
     */
    public static void glTexImage2D(int target, int level, int internalFormat, int width, int height, int border, int format, int type, java.nio.IntBuffer pixels) {
        if (level != 0 || pixels == null) return;
        int[] px = new int[Math.min(pixels.remaining(), width * height)];
        pixels.duplicate().get(px);
        if (format == 0x1908 && type == 0x1401) // GL_RGBA, GL_UNSIGNED_BYTE: bytes R G B A, read little-endian as ABGR
            for (int i = 0; i < px.length; i++) { int c = px[i]; px[i] = (c & 0xFF00FF00) | (c & 0xFF) << 16 | (c >> 16 & 0xFF); }
        legacybridge.facade.client.LegacyRender.upload(width, height, px);
    }
    /** shortcut: ignored; textures keep today's nearest filtering and clamping. Pass through if a mod's texture needs linear filtering or wrapping. */
    public static void glTexParameterf(int target, int name, float value) {}
    /** shortcut: ignored, as glTexParameterf */
    public static void glTexParameteri(int target, int name, int value) {}
    protected GL11() {}
    // ---- added by tools/stubgen --merge
    public static void glCallList(int p0) {
        legacybridge.facade.Stub.hit("GL11.glCallList(I)V");
    }
    public static void glDeleteLists(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glDeleteLists(II)V");
    }
    public static void glColorMask(boolean p0, boolean p1, boolean p2, boolean p3) {
        legacybridge.facade.Stub.hit("GL11.glColorMask(ZZZZ)V");
    }
    public static void glColor3f(float p0, float p1, float p2) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179131_c(p0, p1, p2, 1F); }
    public static void glClearStencil(int p0) {
        legacybridge.facade.Stub.hit("GL11.glClearStencil(I)V");
    }
    public static void glDrawPixels(int p0, int p1, int p2, int p3, java.nio.ByteBuffer p4) {
        legacybridge.facade.Stub.hit("GL11.glDrawPixels(IIIILjava/nio/ByteBuffer;)V");
    }
    public static void glDepthMask(boolean p0) {
        legacybridge.facade.Stub.hit("GL11.glDepthMask(Z)V");
    }
    public static int glGenLists(int p0) {
        legacybridge.facade.Stub.hit("GL11.glGenLists(I)I");
        return 0;
    }
    public static int glGetTexLevelParameteri(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GL11.glGetTexLevelParameteri(III)I");
        return 0;
    }
    public static void glGetTexImage(int p0, int p1, int p2, int p3, java.nio.IntBuffer p4) {
        legacybridge.facade.Stub.hit("GL11.glGetTexImage(IIIILjava/nio/IntBuffer;)V");
    }
    public static void glPixelStorei(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glPixelStorei(II)V");
    }
    public static void glNewList(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glNewList(II)V");
    }
    public static void glEndList() {
        legacybridge.facade.Stub.hit("GL11.glEndList()V");
    }
    public static void glScaled(double p0, double p1, double p2) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179139_a(p0, p1, p2); }
    public static void glReadPixels(int p0, int p1, int p2, int p3, int p4, int p5, java.nio.ByteBuffer p6) {
        legacybridge.facade.Stub.hit("GL11.glReadPixels(IIIIIILjava/nio/ByteBuffer;)V");
    }
    public static void glRasterPos2i(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glRasterPos2i(II)V");
    }
    public static void glStencilFunc(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GL11.glStencilFunc(III)V");
    }
    public static void glVertex2d(double p0, double p1) { legacybridge.facade.client.LegacyRender.immediateVertex(p0, p1, 0); }
    public static void glTranslated(double p0, double p1, double p2) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179137_b(p0, p1, p2); }
    public static void glTexCoord4d(double p0, double p1, double p2, double p3) {
        legacybridge.facade.Stub.hit("GL11.glTexCoord4d(DDDD)V");
    }
    public static void glStencilOp(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GL11.glStencilOp(III)V");
    }
    public static void glStencilMask(int p0) {
        legacybridge.facade.Stub.hit("GL11.glStencilMask(I)V");
    }
    public static void glScalef(float p0, float p1, float p2) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179152_a(p0, p1, p2); }
    public static void glRotated(double p0, double p1, double p2, double p3) { legacybridge.v1122.net.minecraft.client.renderer.GlStateManager.func_179114_b((float) p0, (float) p1, (float) p2, (float) p3); }
    // ---- added by tools/stubgen --merge
    public static void glBindTexture(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glBindTexture(II)V");
    }
    public static void glShadeModel(int p0) {
        legacybridge.facade.Stub.hit("GL11.glShadeModel(I)V");
    }
    // ---- added by tools/stubgen --merge
    public static void glAlphaFunc(int p0, float p1) {
        legacybridge.facade.Stub.hit("GL11.glAlphaFunc(IF)V");
    }
    public static void glDepthFunc(int p0) {
        legacybridge.facade.Stub.hit("GL11.glDepthFunc(I)V");
    }
    public static void glFinish() {
        legacybridge.facade.Stub.hit("GL11.glFinish()V");
    }
    public static void glViewport(int p0, int p1, int p2, int p3) {
        legacybridge.facade.Stub.hit("GL11.glViewport(IIII)V");
    }
    // ---- added by tools/stubgen --merge
    public static void glBlendFunc(int p0, int p1) {
        legacybridge.facade.client.LegacyRender.additive = p1 == 1;
    }
    public static void glColor3d(double p0, double p1, double p2) {
        legacybridge.facade.Stub.hit("GL11.glColor3d(DDD)V");
    }
    public static void glColor3ub(byte p0, byte p1, byte p2) {
        legacybridge.facade.Stub.hit("GL11.glColor3ub(BBB)V");
    }
    public static void glColor4ub(byte p0, byte p1, byte p2, byte p3) {
        legacybridge.facade.Stub.hit("GL11.glColor4ub(BBBB)V");
    }
    /** Legacy Mods Compat: the density a RenderFogEvent handler set (GL_FOG_DENSITY), 0 for none. */
    public static float legacyBridgeFogDensity;
    public static void glFogf(int p0, float p1) {
        if (p0 == 2914) legacyBridgeFogDensity = p1;
    }
    public static void glFogi(int p0, int p1) {
    }
    public static void glNormal3d(double p0, double p1, double p2) {
        legacybridge.facade.Stub.hit("GL11.glNormal3d(DDD)V");
    }
    public static void glMultMatrix(java.nio.DoubleBuffer p0) { legacybridge.facade.client.LegacyWorldRender.multiply(p0); }
    public static void glTexGen(int p0, int p1, java.nio.FloatBuffer p2) {
        legacybridge.facade.Stub.hit("GL11.glTexGen(IILjava/nio/FloatBuffer;)V");
    }
    public static void glTexGeni(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GL11.glTexGeni(III)V");
    }
    public static void glTexCoord2d(double p0, double p1) { legacybridge.facade.client.LegacyRender.immediateTex(p0, p1); }
    // ---- added by tools/stubgen --merge
    public static int glGetInteger(int p0) {
        legacybridge.facade.Stub.hit("GL11.glGetInteger(I)I");
        return 0;
    }
    // ---- added by tools/stubgen --merge
    public static void glDeleteTextures(int p0) {
        legacybridge.facade.Stub.hit("GL11.glDeleteTextures(I)V");
    }
    public static void glEnableClientState(int p0) {
        legacybridge.facade.Stub.hit("GL11.glEnableClientState(I)V");
    }
    public static void glDisableClientState(int p0) {
        legacybridge.facade.Stub.hit("GL11.glDisableClientState(I)V");
    }
    public static void glDrawArrays(int p0, int p1, int p2) {
        legacybridge.facade.Stub.hit("GL11.glDrawArrays(III)V");
    }
    public static void glGetInteger(int p0, java.nio.IntBuffer p1) {
        legacybridge.facade.Stub.hit("GL11.glGetInteger(ILjava/nio/IntBuffer;)V");
    }
    public static int glGenTextures() {
        legacybridge.facade.Stub.hit("GL11.glGenTextures()I");
        return 0;
    }
    public static void glHint(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glHint(II)V");
    }
    public static void glGetTexLevelParameter(int p0, int p1, int p2, java.nio.IntBuffer p3) {
        legacybridge.facade.Stub.hit("GL11.glGetTexLevelParameter(IIILjava/nio/IntBuffer;)V");
    }
    public static void glVertexPointer(int p0, int p1, java.nio.FloatBuffer p2) {
        legacybridge.facade.Stub.hit("GL11.glVertexPointer(IILjava/nio/FloatBuffer;)V");
    }
    public static void glVertex2f(float p0, float p1) {
        legacybridge.facade.Stub.hit("GL11.glVertex2f(FF)V");
    }
    public static void glVertex2i(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL11.glVertex2i(II)V");
    }
    public static void glTexImage2D(int p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, java.nio.ByteBuffer p8) {
        legacybridge.facade.Stub.hit("GL11.glTexImage2D(IIIIIIIILjava/nio/ByteBuffer;)V");
    }
    public static void glTexSubImage2D(int p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, java.nio.ByteBuffer p8) {
        legacybridge.facade.Stub.hit("GL11.glTexSubImage2D(IIIIIIIILjava/nio/ByteBuffer;)V");
    }
    public static void glTexCoordPointer(int p0, int p1, java.nio.FloatBuffer p2) {
        legacybridge.facade.Stub.hit("GL11.glTexCoordPointer(IILjava/nio/FloatBuffer;)V");
    }
    public static void glTexCoord2f(float p0, float p1) {
        legacybridge.facade.Stub.hit("GL11.glTexCoord2f(FF)V");
    }
}
