// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.org.lwjgl.opengl;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GL14 {
    public static void glWindowPos2i(int p0, int p1) {
        legacybridge.facade.Stub.hit("GL14.glWindowPos2i(II)V");
    }
    protected GL14() {}
    // ---- added by tools/stubgen --merge
    public static void glBlendColor(float p0, float p1, float p2, float p3) {
        legacybridge.facade.client.LegacyRender.whiteBlendColor = p0 >= 1 && p1 >= 1 && p2 >= 1;
    }
}
