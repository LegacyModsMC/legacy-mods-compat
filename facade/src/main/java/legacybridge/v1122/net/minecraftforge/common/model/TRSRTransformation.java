// Started as a GENERATED STUB (tools/stubgen); hand-implemented to Forge 1.12.2's TRSRTransformation (matrix core:
// translation * left rotation * scale * right rotation), enough for mods' display transforms (Mantle's ModelHelper).
package legacybridge.v1122.net.minecraftforge.common.model;

import javax.vecmath.Matrix4f;
import javax.vecmath.Quat4f;
import javax.vecmath.Vector3f;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class TRSRTransformation implements IModelState, ITransformation {
    private static final TRSRTransformation IDENTITY = new TRSRTransformation();
    private final Matrix4f matrix;

    /** identity */
    public static TRSRTransformation identity() { return IDENTITY; }

    protected TRSRTransformation() { matrix = new Matrix4f(); matrix.setIdentity(); }
    public TRSRTransformation(Matrix4f m) { matrix = m == null ? identityMatrix() : new Matrix4f(m); }

    /** translation, leftRot, scale, rightRot; a null part is the identity, as Forge 1.12.2 */
    public TRSRTransformation(Vector3f translation, Quat4f leftRot, Vector3f scale, Quat4f rightRot) {
        Matrix4f m = identityMatrix(), part = new Matrix4f();
        if (translation != null) m.setTranslation(translation);
        if (leftRot != null) { part.set(leftRot); m.mul(part); }
        if (scale != null) { part.setIdentity(); part.m00 = scale.x; part.m11 = scale.y; part.m22 = scale.z; m.mul(part); }
        if (rightRot != null) { part.set(rightRot); m.mul(part); }
        matrix = m;
    }

    /** From a vanilla item transform (degrees, block units), as Forge 1.12.2 */
    public TRSRTransformation(legacybridge.v1122.net.minecraft.client.renderer.block.model.ItemTransformVec3f t) {
        this(vec(t.field_178365_c), quatFromXYZDegrees(vec(t.field_178364_b)), vec(t.field_178363_d), null);
    }

    public static Quat4f quatFromXYZDegrees(Vector3f xyz) {
        return quatFromXYZ((float) Math.toRadians(xyz.x), (float) Math.toRadians(xyz.y), (float) Math.toRadians(xyz.z));
    }

    /** Rotation about X, then Y, then Z (radians), as Forge 1.12.2 */
    public static Quat4f quatFromXYZ(float x, float y, float z) {
        Quat4f ret = new Quat4f(0, 0, 0, 1), t = new Quat4f();
        t.set((float) Math.sin(x / 2), 0, 0, (float) Math.cos(x / 2)); ret.mul(t);
        t.set(0, (float) Math.sin(y / 2), 0, (float) Math.cos(y / 2)); ret.mul(t);
        t.set(0, 0, (float) Math.sin(z / 2), (float) Math.cos(z / 2)); ret.mul(t);
        return ret;
    }

    /** the whole model moves so; a single part has nothing of its own */
    @Override public java.util.Optional apply(java.util.Optional part) { return part.isPresent() ? java.util.Optional.empty() : java.util.Optional.of(this); }
    /** A handlePerspective matrix, column by column (the backend has no javax.vecmath). */
    public static float[] legacyBridgeColumns(Object matrix) {
        return matrix instanceof Matrix4f m ? new float[] {m.m00, m.m10, m.m20, m.m30, m.m01, m.m11, m.m21, m.m31, m.m02, m.m12, m.m22, m.m32, m.m03, m.m13, m.m23, m.m33} : null;
    }
    public Matrix4f getMatrix() { return new Matrix4f(matrix); }
    public boolean isIdentity() { return equals(IDENTITY); }

    /** The same transform about the block's corner instead of its centre, as Forge 1.12.2 */
    public static TRSRTransformation blockCenterToCorner(TRSRTransformation transform) {
        if (transform == null || transform.isIdentity()) return transform;
        Matrix4f ret = transform.getMatrix(), tmp = identityMatrix();
        tmp.m03 = tmp.m13 = tmp.m23 = .5f;
        ret.mul(tmp, ret);
        tmp.m03 = tmp.m13 = tmp.m23 = -.5f;
        ret.mul(tmp);
        return new TRSRTransformation(ret);
    }

    @Override public boolean equals(Object o) { return o instanceof TRSRTransformation t && matrix.equals(t.matrix); }
    @Override public int hashCode() { return matrix.hashCode(); }

    private static Matrix4f identityMatrix() { Matrix4f m = new Matrix4f(); m.setIdentity(); return m; }
    private static Vector3f vec(legacybridge.v1122.org.lwjgl.util.vector.Vector3f v) { return v == null ? null : new Vector3f(v.x, v.y, v.z); }
    // ---- added by tools/stubgen --merge
    /** Whether every entry is a whole number (a pure quarter-turn rotation) */
    public static boolean isInteger(javax.vecmath.Matrix4f p0) {
        for (int r = 0; r < 4; r++) for (int c = 0; c < 4; c++) { float v = p0.getElement(r, c); if (Math.abs(v - Math.round(v)) > 1e-5F) return false; }
        return true;
    }
    // ---- added by tools/stubgen --merge
    /** shortcut: identity, not the quarter-turn of the ModelRotation, until a mod's drawing depends on it (ModelRotation has no matrix in the facade) */
    public TRSRTransformation(legacybridge.v1122.net.minecraft.client.renderer.block.model.ModelRotation p0) { matrix = identityMatrix(); }
    public TRSRTransformation compose(TRSRTransformation o) {
        Matrix4f m = getMatrix(); m.mul(o.matrix); return new TRSRTransformation(m);
    }
    /** The inverse shift of blockCenterToCorner, as Forge 1.12.2 */
    public static TRSRTransformation blockCornerToCenter(TRSRTransformation transform) {
        if (transform == null || transform.isIdentity()) return transform;
        Matrix4f ret = transform.getMatrix(), tmp = identityMatrix();
        tmp.m03 = tmp.m13 = tmp.m23 = -.5f;
        ret.mul(tmp, ret);
        tmp.m03 = tmp.m13 = tmp.m23 = .5f;
        ret.mul(tmp);
        return new TRSRTransformation(ret);
    }
    // ---- added by tools/stubgen --merge
    public static javax.vecmath.Matrix4f toVecmath(legacybridge.v1122.org.lwjgl.util.vector.Matrix4f p0) { var r = new javax.vecmath.Matrix4f(); r.setColumn(0, p0.m00, p0.m01, p0.m02, p0.m03); r.setColumn(1, p0.m10, p0.m11, p0.m12, p0.m13); r.setColumn(2, p0.m20, p0.m21, p0.m22, p0.m23); r.setColumn(3, p0.m30, p0.m31, p0.m32, p0.m33); return r; }
    public static legacybridge.v1122.org.lwjgl.util.vector.Matrix4f toLwjgl(javax.vecmath.Matrix4f p0) { var r = new legacybridge.v1122.org.lwjgl.util.vector.Matrix4f(); r.m00 = p0.m00; r.m01 = p0.m10; r.m02 = p0.m20; r.m03 = p0.m30; r.m10 = p0.m01; r.m11 = p0.m11; r.m12 = p0.m21; r.m13 = p0.m31; r.m20 = p0.m02; r.m21 = p0.m12; r.m22 = p0.m22; r.m23 = p0.m32; r.m30 = p0.m03; r.m31 = p0.m13; r.m32 = p0.m23; r.m33 = p0.m33; return r; }
}
