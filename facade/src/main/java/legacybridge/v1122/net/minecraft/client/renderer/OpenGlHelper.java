// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class OpenGlHelper {
    public static int field_77476_b = 1; // lightmapTexUnit
    /** setLightmapTextureCoords: the light later world quads use */
    public static void func_77475_a(int target, float u, float v) { legacybridge.facade.client.LegacyWorldRender.lightmap(u, v); }
    public static boolean func_148822_b() {
        legacybridge.facade.Stub.hit("OpenGlHelper.func_148822_b()Z");
        return false;
    }
    protected OpenGlHelper() {}
    // ---- added by tools/stubgen --merge
    public static int field_77478_a;
    /** useVbo: true, as 1.12.2 on any GPU since 2010; VertexBuffer is emulated (raw GL display lists can't be) */
    public static boolean func_176075_f() { return true; }
    public static void func_77472_b(int p0) {
        legacybridge.facade.Stub.hit("OpenGlHelper.func_77472_b(I)V");
    }
    // ---- added by tools/stubgen --merge
    public static void func_148821_a(int p0, int p1, int p2, int p3) {
        legacybridge.facade.client.LegacyRender.additive = p1 == 1; // glBlendFunc
    }
    // ---- added by tools/stubgen --merge
    public static boolean field_148824_g;
    public static float lastBrightnessX;
    public static float lastBrightnessY;
    // ---- added by tools/stubgen --merge
    public static boolean func_153193_b() {
        legacybridge.facade.Stub.hit("OpenGlHelper.func_153193_b()Z");
        return false;
    }
}
