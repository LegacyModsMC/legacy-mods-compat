// Hand-written to LWJGL 2's org.lwjgl.util.glu.GLU, only what Thaumcraft's bundled GLE uses.
package legacybridge.v1122.org.lwjgl.util.glu;

public class GLU {
    public static final int GLU_TESS_BEGIN = 100100;
    public static final int GLU_TESS_VERTEX = 100101;
    public static final int GLU_TESS_END = 100102;
    public static final int GLU_TESS_ERROR = 100103;
    public static final int GLU_TESS_EDGE_FLAG = 100104;
    public static final int GLU_TESS_COMBINE = 100105;
    public static final int GLU_TESS_BEGIN_DATA = 100106;
    public static final int GLU_TESS_VERTEX_DATA = 100107;
    public static final int GLU_TESS_END_DATA = 100108;
    public static final int GLU_TESS_ERROR_DATA = 100109;
    public static final int GLU_TESS_EDGE_FLAG_DATA = 100110;
    public static final int GLU_TESS_COMBINE_DATA = 100111;
    public static final int GLU_TESS_WINDING_RULE = 100140;
    public static final int GLU_TESS_BOUNDARY_ONLY = 100141;
    public static final int GLU_TESS_TOLERANCE = 100142;
    public static final int GLU_TESS_WINDING_ODD = 100130;
    public static final int GLU_TESS_WINDING_NONZERO = 100131;
    public static final int GLU_TESS_WINDING_POSITIVE = 100132;
    public static final int GLU_TESS_WINDING_NEGATIVE = 100133;
    public static final int GLU_TESS_WINDING_ABS_GEQ_TWO = 100134;
    public static final int GL_TRIANGLES = 4;
    public static final int GL_LINE_LOOP = 2;

    public GLU() {}
    public static GLUtessellator gluNewTess() { return new GLUtessellatorImpl(); }
    public static String gluErrorString(int code) { return "GLU error " + code; }
    // shortcut: no matrix maths (BuildCraft's zone planner / snapshot GUIs only), until the rendering foundation phase.
    public static void gluPerspective(float fovy, float aspect, float zNear, float zFar) {}
    /** read by hand: JOML crashes Java itself on a buffer that isn't native memory */
    private static org.joml.Matrix4f matrix(java.nio.FloatBuffer from) { float[] a = new float[16]; from.get(from.position(), a); return new org.joml.Matrix4f().set(a); }
    /** where a point lands on the screen; false if it is in the eye itself */
    public static boolean gluProject(float x, float y, float z, java.nio.FloatBuffer model, java.nio.FloatBuffer proj, java.nio.IntBuffer view, java.nio.FloatBuffer out) {
        var p = matrix(proj).mul(matrix(model)).transform(new org.joml.Vector4f(x, y, z, 1));
        if (p.w == 0) return false;
        int o = out.position(), v = view.position();
        out.put(o, view.get(v) + view.get(v + 2) * (p.x / p.w + 1) / 2).put(o + 1, view.get(v + 1) + view.get(v + 3) * (p.y / p.w + 1) / 2).put(o + 2, (p.z / p.w + 1) / 2);
        return true;
    }
    public static boolean gluUnProject(float winX, float winY, float winZ, java.nio.FloatBuffer model, java.nio.FloatBuffer proj, java.nio.IntBuffer view, java.nio.FloatBuffer out) { return false; }
}
