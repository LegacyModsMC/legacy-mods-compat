// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class OpenGlHelper {
    public static int field_77476_b = 33985; // lightmapTexUnit: GL_TEXTURE1
    /** setLightmapTextureCoords: the light later world quads use */
    public static void func_77475_a(int target, float u, float v) { legacybridge.facade.client.LegacyWorldRender.lightmap(u, v); }
    public static boolean func_148822_b() {
        legacybridge.facade.Stub.hit("OpenGlHelper.func_148822_b()Z");
        return false;
    }
    public OpenGlHelper() {}
    // ---- added by tools/stubgen --merge
    public static int field_77478_a = 33984; // GL_TEXTURE0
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
    // ---- added by tools/stubgen --merge
    public static boolean field_148823_f;
    public static int field_176095_s = 34160; // GL_COMBINE
    public static int field_176099_x = 34161; // GL_COMBINE_RGB
    public static int field_176098_y = 34176; // GL_SOURCE0_RGB
    public static int field_176097_z = 34177; // GL_SOURCE1_RGB
    public static int field_176081_B = 34192; // GL_OPERAND0_RGB
    public static int field_176082_C = 34193; // GL_OPERAND1_RGB
    public static int field_176077_E = 34162; // GL_COMBINE_ALPHA
    public static int field_176078_F = 34184; // GL_SOURCE0_ALPHA
    public static int field_176085_I = 34200; // GL_OPERAND0_ALPHA
    public static void func_153171_g(int p0, int p1) {
        legacybridge.facade.Stub.hit("OpenGlHelper.func_153171_g(II)V");
    }
}
