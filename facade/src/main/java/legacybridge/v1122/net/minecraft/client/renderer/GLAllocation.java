// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.client.renderer;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class GLAllocation {
    /** createDirectIntBuffer */
    public static java.nio.IntBuffer func_74527_f(int n) { return java.nio.ByteBuffer.allocateDirect(n * 4).order(java.nio.ByteOrder.nativeOrder()).asIntBuffer(); }
    protected GLAllocation() {}
    // ---- added by tools/stubgen --merge
    public static int func_74526_a(int p0) {
        legacybridge.facade.Stub.hit("GLAllocation.func_74526_a(I)I");
        return 0;
    }
    public static void func_74523_b(int p0) {
        legacybridge.facade.Stub.hit("GLAllocation.func_74523_b(I)V");
    }
    // ---- added by tools/stubgen --merge
    /** createDirectFloatBuffer */
    public static java.nio.FloatBuffer func_74529_h(int n) { return java.nio.ByteBuffer.allocateDirect(n * 4).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer(); }
}
