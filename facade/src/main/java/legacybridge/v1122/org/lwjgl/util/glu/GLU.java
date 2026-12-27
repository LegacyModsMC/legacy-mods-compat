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
    public static boolean gluUnProject(float winX, float winY, float winZ, java.nio.FloatBuffer model, java.nio.FloatBuffer proj, java.nio.IntBuffer view, java.nio.FloatBuffer out) { return false; }
}
