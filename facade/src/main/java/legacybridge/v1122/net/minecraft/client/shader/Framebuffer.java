package legacybridge.v1122.net.minecraft.client.shader;

public class Framebuffer {
    public int field_147622_a;
    public int field_147620_b;
    public int field_147617_g;
    protected Framebuffer() {}
    /** The bridge's stand-in for the main framebuffer. */
    public static final Framebuffer LEGACY_BRIDGE_MAIN = new Framebuffer();
    /** shortcut: no stencil buffer for legacy drawing; mods fall back as on 1.12.2 hardware without one. Bridge it if a mod's look depends on stencil. */
    public boolean enableStencil() { return false; }
    public boolean isStencilEnabled() { return false; }
    public int field_147616_f;
    public Framebuffer(int p0, int p1, boolean p2) {
        legacybridge.facade.Stub.hit("Framebuffer.<init>(IIZ)V");
    }
    public int field_147621_c;
    public int field_147618_d;
    /** unbindFramebufferTexture */
    public void func_147606_d() {}
}
