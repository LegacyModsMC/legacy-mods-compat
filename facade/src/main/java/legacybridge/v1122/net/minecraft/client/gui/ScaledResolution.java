// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.gui;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class ScaledResolution {
    private int w = 320, h = 240, scale = 1;
    public ScaledResolution(legacybridge.v1122.net.minecraft.client.Minecraft mc) { var d = legacybridge.facade.client.LegacyRender.draw(); if (d != null) { w = d.guiWidth(); h = d.guiHeight(); scale = d.guiScale(); } }
    public int func_78326_a() { return w; }
    public int func_78328_b() { return h; }
    public int func_78325_e() { return scale; }
    protected ScaledResolution() {}
    // ---- added by tools/stubgen --merge
    public double func_78327_c() { return w; }
    public double func_78324_d() { return h; }
}
