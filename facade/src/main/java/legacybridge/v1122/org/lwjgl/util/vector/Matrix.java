// Hand-written: LWJGL 2.9.4 lwjgl_util matrix shapes legacy code links against (relocated; not in the reference jars).
package legacybridge.v1122.org.lwjgl.util.vector;

public abstract class Matrix {
    protected Matrix() {}
    public abstract Matrix setIdentity();
    public abstract Matrix setZero();
    public abstract Matrix invert();
    public abstract Matrix transpose();
    public abstract Matrix load(java.nio.FloatBuffer from);
    public abstract Matrix store(java.nio.FloatBuffer to);
    public abstract float determinant();
}
