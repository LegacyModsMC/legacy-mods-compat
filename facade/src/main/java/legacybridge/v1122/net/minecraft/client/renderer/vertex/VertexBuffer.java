package legacybridge.v1122.net.minecraft.client.renderer.vertex;

/**
 * 1.12.2's vertex buffer object, emulated for world drawing (D20 TESRs): bufferData keeps the vertices a BufferBuilder
 * built (BuildCraft compiles its lasers once), drawArrays draws them again each frame in the current transform.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class VertexBuffer {
    private Object[] kept;

    public VertexBuffer(VertexFormat format) {}
    protected VertexBuffer() {}
    /** bindBuffer */
    public void func_177359_a() {}
    /** bufferData */
    public void func_181722_a(java.nio.ByteBuffer data) { kept = legacybridge.facade.client.LegacyWorldRender.takeSnapshot(data); }
    /** drawArrays */
    public void func_177358_a(int mode) { legacybridge.facade.client.LegacyWorldRender.drawSnapshot(kept); }
    /** unbindBuffer */
    public void func_177361_b() {}
    /** deleteGlBuffers */
    public void func_177362_c() { kept = null; }
}
