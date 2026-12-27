// Hand-written: LWJGL 2.9.4 lwjgl_util vector shapes legacy code links against (relocated; not in the reference jars).
package legacybridge.v1122.org.lwjgl.util.vector;

public abstract class Vector {
    protected Vector() {}
    public abstract float lengthSquared();
    public final float length() { return (float) Math.sqrt(lengthSquared()); }
    public abstract Vector scale(float scale);
}
