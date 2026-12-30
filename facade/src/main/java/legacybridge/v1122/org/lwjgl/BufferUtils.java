package legacybridge.v1122.org.lwjgl;

/** LWJGL 2's BufferUtils: direct buffers in the machine's byte order. */
public final class BufferUtils {
    public static java.nio.ByteBuffer createByteBuffer(int size) { return java.nio.ByteBuffer.allocateDirect(size).order(java.nio.ByteOrder.nativeOrder()); }
    public static java.nio.IntBuffer createIntBuffer(int size) { return createByteBuffer(size << 2).asIntBuffer(); }
    public static java.nio.FloatBuffer createFloatBuffer(int size) { return createByteBuffer(size << 2).asFloatBuffer(); }
    private BufferUtils() {}
}
