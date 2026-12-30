// Hand-written: LWJGL 2.9.4 lwjgl_util vector shapes legacy code links against (relocated; not in the reference jars).
package legacybridge.v1122.org.lwjgl.util.vector;

public class Vector3f extends Vector implements ReadableVector3f {
    public float x, y, z;
    public Vector3f() {}
    public Vector3f translate(float p0, float p1, float p2) { x += p0; y += p1; z += p2; return this; }
    public Vector3f(ReadableVector3f src) { this(src.getX(), src.getY(), src.getZ()); }
    public Vector3f(float x, float y, float z) { this.x = x; this.y = y; this.z = z; }
    public float lengthSquared() { return x * x + y * y + z * z; }
    public Vector scale(float s) { x *= s; y *= s; z *= s; return this; }
    public Vector3f set(float x, float y, float z) { this.x = x; this.y = y; this.z = z; return this; }
    public Vector normalise() { float l = length(); if (l == 0F) throw new IllegalStateException("Zero length vector"); return scale(1F / l); }
    public static float dot(Vector3f a, Vector3f b) { return a.x * b.x + a.y * b.y + a.z * b.z; }
    public static Vector3f cross(Vector3f a, Vector3f b, Vector3f to) { return (to == null ? new Vector3f() : to).set(a.y * b.z - a.z * b.y, a.z * b.x - a.x * b.z, a.x * b.y - a.y * b.x); }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getZ() { return z; }
}
