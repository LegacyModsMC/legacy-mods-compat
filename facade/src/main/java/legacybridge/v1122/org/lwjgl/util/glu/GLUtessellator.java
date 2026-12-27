// Hand-written to LWJGL 2's org.lwjgl.util.glu.GLUtessellator: an interface there, and mods call it as one.
package legacybridge.v1122.org.lwjgl.util.glu;

public interface GLUtessellator {
    void gluDeleteTess();
    void gluTessProperty(int which, double value);
    void gluTessCallback(int which, GLUtessellatorCallback callback);
    void gluTessVertex(double[] coords, int offset, Object data);
    void gluTessBeginPolygon(Object data);
    void gluTessBeginContour();
    void gluTessEndContour();
    void gluTessEndPolygon();
}
