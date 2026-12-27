// Started as a GENERATED STUB (tools/stubgen); 1.12.2's FaceBakery: one model face as a baked quad (ITEM format, 7 ints per vertex).
package legacybridge.v1122.net.minecraft.client.renderer.block.model;

import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.org.lwjgl.util.vector.Vector3f;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class FaceBakery {
    public FaceBakery() {}

    // 1.12.2 EnumFaceDirection: per face, per vertex, which of {minX, minY, minZ, maxX, maxY, maxZ} it sits on
    private static final int W = 0, D = 1, N = 2, E = 3, U = 4, S = 5;
    private static final int[][][] CORNERS = { // indexed by EnumFacing order D U N S W E
        {{W, D, S}, {W, D, N}, {E, D, N}, {E, D, S}},
        {{W, U, N}, {W, U, S}, {E, U, S}, {E, U, N}},
        {{E, U, N}, {E, D, N}, {W, D, N}, {W, U, N}},
        {{W, U, S}, {W, D, S}, {E, D, S}, {E, U, S}},
        {{W, U, N}, {W, D, N}, {W, D, S}, {W, U, S}},
        {{E, U, S}, {E, D, S}, {E, D, N}, {E, U, N}},
    };

    /** makeBakedQuad. shortcut: element rotation (partRotation) and uvLock are ignored and the shade colour is left white (today's game shades by face); add them when a mod's model needs them. */
    public legacybridge.v1122.net.minecraft.client.renderer.block.model.BakedQuad func_178414_a(Vector3f from, Vector3f to, BlockPartFace face, legacybridge.v1122.net.minecraft.client.renderer.texture.TextureAtlasSprite sprite, EnumFacing facing, ModelRotation rotation, BlockPartRotation partRotation, boolean uvLocked, boolean shade) {
        if (rotation == null) rotation = ModelRotation.X0_Y0;
        float[] pos = {from.x / 16F, from.y / 16F, from.z / 16F, to.x / 16F, to.y / 16F, to.z / 16F};
        int[] data = new int[28];
        var matrix = rotation == ModelRotation.X0_Y0 ? null : rotation.getMatrix();
        for (int v = 0; v < 4; v++) {
            int[] c = CORNERS[facing.ordinal()][v];
            float x = pos[c[0]], y = pos[c[1]], z = pos[c[2]];
            int at = v;
            if (matrix != null) {
                var p = new javax.vecmath.Vector3f(x - 0.5F, y - 0.5F, z - 0.5F);
                matrix.transform(p);
                x = p.x + 0.5F; y = p.y + 0.5F; z = p.z + 0.5F;
                at = rotation.func_177520_a(facing, v);
            }
            int i = at * 7;
            data[i] = Float.floatToRawIntBits(x); data[i + 1] = Float.floatToRawIntBits(y); data[i + 2] = Float.floatToRawIntBits(z);
            data[i + 3] = -1;
            data[i + 4] = Float.floatToRawIntBits(sprite.func_94214_a(face.field_178243_e.func_178348_a(v)));
            data[i + 5] = Float.floatToRawIntBits(sprite.func_94207_b(face.field_178243_e.func_178346_b(v)));
        }
        EnumFacing quadFacing = facingOf(data);
        if (partRotation == null) applyFacing(data, quadFacing);
        return new BakedQuad(data, face.field_178245_c, quadFacing, sprite, shade, legacybridge.v1122.net.minecraft.client.renderer.vertex.DefaultVertexFormats.field_176599_b);
    }

    private static float f(int[] d, int i) { return Float.intBitsToFloat(d[i]); }

    /** getFacingFromVertexData: the face the quad's normal points to most */
    static EnumFacing facingOf(int[] d) {
        float ax = f(d, 0) - f(d, 7), ay = f(d, 1) - f(d, 8), az = f(d, 2) - f(d, 9);   // v0 - v1
        float bx = f(d, 14) - f(d, 7), by = f(d, 15) - f(d, 8), bz = f(d, 16) - f(d, 9); // v2 - v1
        float nx = by * az - bz * ay, ny = bz * ax - bx * az, nz = bx * ay - by * ax;     // (v2-v1) x (v0-v1)
        float best = 0; EnumFacing out = null;
        for (EnumFacing e : EnumFacing.values()) {
            float dot = nx * e.func_82601_c() + ny * e.func_96559_d() + nz * e.func_82599_e();
            if (dot >= 0 && dot > best) { best = dot; out = e; }
        }
        return out == null ? EnumFacing.UP : out;
    }

    /** applyFacing: vertices in the face's own corner order, each keeping its UV */
    static void applyFacing(int[] d, EnumFacing facing) {
        int[] copy = d.clone();
        float[] box = {Float.MAX_VALUE, Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE, -Float.MAX_VALUE};
        for (int v = 0; v < 4; v++) for (int a = 0; a < 3; a++) {
            float p = f(d, v * 7 + a);
            box[a] = Math.min(box[a], p); box[a + 3] = Math.max(box[a + 3], p);
        }
        for (int v = 0; v < 4; v++) {
            int[] c = CORNERS[facing.ordinal()][v];
            float x = box[c[0]], y = box[c[1]], z = box[c[2]];
            int i = v * 7;
            d[i] = Float.floatToRawIntBits(x); d[i + 1] = Float.floatToRawIntBits(y); d[i + 2] = Float.floatToRawIntBits(z);
            for (int k = 0; k < 4; k++) {
                int j = k * 7;
                if (f(copy, j) == x && f(copy, j + 1) == y && f(copy, j + 2) == z) { d[i + 4] = copy[j + 4]; d[i + 5] = copy[j + 5]; }
            }
        }
    }
    // ---- added by tools/stubgen --merge
    public static legacybridge.v1122.net.minecraft.util.EnumFacing func_178410_a(int[] p0) {
        legacybridge.facade.Stub.hit("FaceBakery.func_178410_a([I)Lnet/minecraft/util/EnumFacing;");
        return null;
    }
}
