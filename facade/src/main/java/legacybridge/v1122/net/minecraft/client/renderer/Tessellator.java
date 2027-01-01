package legacybridge.v1122.net.minecraft.client.renderer;

public class Tessellator {
    private static final Tessellator INSTANCE = new Tessellator();
    private final BufferBuilder buffer = new BufferBuilder(0);
    public static Tessellator func_178181_a() { return INSTANCE; }
    /** draw */
    public void func_78381_a() { buffer.func_178977_d(); if (legacybridge.facade.client.LegacyWorldRender.active()) legacybridge.facade.client.LegacyWorldRender.bufDraw(); else legacybridge.facade.client.LegacyRender.flush(); }
    public BufferBuilder func_178180_c() { return buffer; }
    protected Tessellator() {}
    public Tessellator(int p0) {}
}
