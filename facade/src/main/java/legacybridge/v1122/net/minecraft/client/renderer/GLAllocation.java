package legacybridge.v1122.net.minecraft.client.renderer;

public class GLAllocation {
    /** createDirectIntBuffer */
    public static java.nio.IntBuffer func_74527_f(int n) { return java.nio.ByteBuffer.allocateDirect(n * 4).order(java.nio.ByteOrder.nativeOrder()).asIntBuffer(); }
    protected GLAllocation() {}
    /** generateDisplayLists */
    public static int func_74526_a(int p0) { return legacybridge.facade.client.LegacyWorldRender.genLists(p0); }
    public static void func_74523_b(int p0) {
        legacybridge.facade.client.LegacyWorldRender.deleteLists(p0, 1); // deleteDisplayLists
    }
    /** createDirectFloatBuffer */
    public static java.nio.FloatBuffer func_74529_h(int n) { return java.nio.ByteBuffer.allocateDirect(n * 4).order(java.nio.ByteOrder.nativeOrder()).asFloatBuffer(); }
}
