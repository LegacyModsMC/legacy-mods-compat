package legacybridge.v1122.org.lwjgl.util.vector;

import java.nio.FloatBuffer;

/** LWJGL 2's matrix over JOML's maths, whose fields have the same names: mCR is column C, row R. */
public class Matrix4f extends Matrix {
    public float m00 = 1, m01, m02, m03, m10, m11 = 1, m12, m13, m20, m21, m22 = 1, m23, m30, m31, m32, m33 = 1;
    public Matrix4f() {}
    public Matrix4f(Matrix4f from) { load(from); }

    private org.joml.Matrix4f joml() { return new org.joml.Matrix4f(m00, m01, m02, m03, m10, m11, m12, m13, m20, m21, m22, m23, m30, m31, m32, m33); }
    private Matrix4f set(org.joml.Matrix4f m) { return set(m.get(new float[16])); }
    private Matrix4f set(float[] a) {
        m00 = a[0]; m01 = a[1]; m02 = a[2]; m03 = a[3]; m10 = a[4]; m11 = a[5]; m12 = a[6]; m13 = a[7];
        m20 = a[8]; m21 = a[9]; m22 = a[10]; m23 = a[11]; m30 = a[12]; m31 = a[13]; m32 = a[14]; m33 = a[15];
        return this;
    }
    private static Matrix4f into(Matrix4f dest) { return dest == null ? new Matrix4f() : dest; }

    public Matrix4f load(Matrix4f from) { return set(from.joml()); }
    @Override public Matrix load(FloatBuffer from) { float[] a = new float[16]; from.get(a); return set(a); }
    @Override public Matrix store(FloatBuffer to) { to.put(joml().get(new float[16])); return this; }
    public Matrix loadTranspose(FloatBuffer from) { load(from); return transpose(); }
    public Matrix storeTranspose(FloatBuffer to) { to.put(joml().transpose().get(new float[16])); return this; }
    @Override public Matrix setIdentity() { return set(new org.joml.Matrix4f()); }
    @Override public Matrix setZero() { return set(new float[16]); }
    @Override public Matrix transpose() { return set(joml().transpose()); }
    @Override public float determinant() { return joml().determinant(); }
    /** null (and no change) if it has no inverse */
    @Override public Matrix invert() { return invert(this, this); }
    public static Matrix4f invert(Matrix4f src, Matrix4f dest) { return src.determinant() == 0 ? null : into(dest).set(src.joml().invert()); }
    public static Matrix4f transpose(Matrix4f src, Matrix4f dest) { return into(dest).set(src.joml().transpose()); }
    public static Matrix4f mul(Matrix4f left, Matrix4f right, Matrix4f dest) { return into(dest).set(left.joml().mul(right.joml())); }
    public Matrix4f translate(Vector3f by) { return set(joml().translate(by.x, by.y, by.z)); }
    public Matrix4f scale(Vector3f by) { return set(joml().scale(by.x, by.y, by.z)); }
    /** in radians, about an axis of length one */
    public Matrix4f rotate(float angle, Vector3f axis) { return set(joml().rotate(angle, axis.x, axis.y, axis.z)); }
    public static Vector4f transform(Matrix4f left, Vector4f right, Vector4f dest) {
        var v = left.joml().transform(new org.joml.Vector4f(right.x, right.y, right.z, right.w));
        if (dest == null) return new Vector4f(v.x, v.y, v.z, v.w);
        dest.x = v.x; dest.y = v.y; dest.z = v.z; dest.w = v.w;
        return dest;
    }
}
