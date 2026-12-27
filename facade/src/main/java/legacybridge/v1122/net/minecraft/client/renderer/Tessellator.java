// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Tessellator {
    private static final Tessellator INSTANCE = new Tessellator();
    private final legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder buffer = new legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder(0);
    public static legacybridge.v1122.net.minecraft.client.renderer.Tessellator func_178181_a() { return INSTANCE; }
    /** draw */
    public void func_78381_a() { buffer.func_178977_d(); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufDraw(); else legacybridge.facade.client.LegacyRender.flush(); }
    public legacybridge.v1122.net.minecraft.client.renderer.BufferBuilder func_178180_c() { return buffer; }
    protected Tessellator() {}
    // ---- added by tools/stubgen --merge
    public Tessellator(int p0) {}
}
