// Started as a GENERATED STUB (tools/stubgen); 1.12.2's face UVs (0-16) and their rotation.
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockFaceUV {
    public float[] field_178351_a; // uvs: u1 v1 u2 v2
    public int field_178350_b;     // rotation in degrees
    public BlockFaceUV(float[] p0, int p1) { field_178351_a = p0; field_178350_b = p1; }
    protected BlockFaceUV() {}
    /** getVertexU */
    public float func_178348_a(int i) { int j = rotated(i); return field_178351_a[j != 0 && j != 1 ? 2 : 0]; }
    /** getVertexV */
    public float func_178346_b(int i) { int j = rotated(i); return field_178351_a[j != 0 && j != 3 ? 3 : 1]; }
    private int rotated(int i) { return (i + field_178350_b / 90) % 4; }
}
