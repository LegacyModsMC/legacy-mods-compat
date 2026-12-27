package legacybridge.v1122.org.lwjgl.util.glu;

/** LWJGL 2's GLU Project (iChunUtil's world portal renderer calls gluPerspective). shortcut: same no-op as GLU.gluPerspective until a mod needs a real projection matrix. */
public class Project {
    public Project() {}
    public static void gluPerspective(float fovy, float aspect, float zNear, float zFar) { GLU.gluPerspective(fovy, aspect, zNear, zFar); }
}
