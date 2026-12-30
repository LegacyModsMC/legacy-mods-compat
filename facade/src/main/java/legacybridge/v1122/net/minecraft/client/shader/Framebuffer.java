// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.shader;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Framebuffer {
    public int field_147622_a;
    public int field_147620_b;
    public int field_147617_g;
    protected Framebuffer() {}
    /** The bridge's stand-in for the main framebuffer. */
    public static final Framebuffer LEGACY_BRIDGE_MAIN = new Framebuffer();
    // ---- added by tools/stubgen --merge
    /** shortcut: no stencil buffer for legacy drawing; mods fall back as on 1.12.2 hardware without one. Bridge it if a mod's look depends on stencil. */
    public boolean enableStencil() { return false; }
    public boolean isStencilEnabled() { return false; }
    // ---- added by tools/stubgen --merge
    public void func_147610_a(boolean p0) {
        legacybridge.facade.Stub.hit("Framebuffer.func_147610_a(Z)V");
    }
    // ---- added by tools/stubgen --merge
    public int field_147616_f;
    public Framebuffer(int p0, int p1, boolean p2) {
        legacybridge.facade.Stub.hit("Framebuffer.<init>(IIZ)V");
    }
    public void func_147613_a(int p0, int p1) {
        legacybridge.facade.Stub.hit("Framebuffer.func_147613_a(II)V");
    }
    public void func_147608_a() {
        legacybridge.facade.Stub.hit("Framebuffer.func_147608_a()V");
    }
    public void func_147614_f() {
        legacybridge.facade.Stub.hit("Framebuffer.func_147614_f()V");
    }
    // ---- added by tools/stubgen --merge
    public void func_147607_a(int p0) {
        legacybridge.facade.Stub.hit("Framebuffer.func_147607_a(I)V");
    }
    public void func_147609_e() {
        legacybridge.facade.Stub.hit("Framebuffer.func_147609_e()V");
    }
    public void func_147615_c(int p0, int p1) {
        legacybridge.facade.Stub.hit("Framebuffer.func_147615_c(II)V");
    }
    // ---- added by tools/stubgen --merge
    public int field_147621_c;
    public int field_147618_d;
    public void func_147612_c() {
        legacybridge.facade.Stub.hit("Framebuffer.func_147612_c()V");
    }
    /** unbindFramebufferTexture */
    public void func_147606_d() {}
}
