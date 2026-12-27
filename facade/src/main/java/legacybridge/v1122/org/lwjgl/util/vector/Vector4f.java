// Hand-written: LWJGL 2.9.4 lwjgl_util Vector4f (Thaumcraft's bundled CodeChicken Vector3 builds one).
package legacybridge.v1122.org.lwjgl.util.vector;

public class Vector4f extends Vector {
    public float x, y, z, w;
    public Vector4f() {}
    public Vector4f(float x, float y, float z, float w) { this.x = x; this.y = y; this.z = z; this.w = w; }
    public float lengthSquared() { return x * x + y * y + z * z + w * w; }
    public Vector scale(float s) { x *= s; y *= s; z *= s; w *= s; return this; }
}
