// A small Java implementation of the GLU tessellator surface used by legacy renderers.
package legacybridge.v1122.org.lwjgl.util.glu;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Tessellates simple, planar contours into GL_TRIANGLES callbacks. This covers the polygon path used by
 * Thaumcraft's bundled GLE mesh builder. The full GLU winding-rule / hole-intersection algorithm is not
 * emulated: contours are triangulated independently, so holes and self-intersecting contours are unsupported.
 */
public class GLUtessellatorImpl implements GLUtessellator {
    public static final int GLU_TESS_BEGIN = GLU.GLU_TESS_BEGIN;
    public static final int GLU_TESS_VERTEX = GLU.GLU_TESS_VERTEX;
    public static final int GLU_TESS_END = GLU.GLU_TESS_END;
    public static final int GLU_TESS_ERROR = GLU.GLU_TESS_ERROR;
    public static final int GLU_TESS_EDGE_FLAG = GLU.GLU_TESS_EDGE_FLAG;
    public static final int GLU_TESS_COMBINE = GLU.GLU_TESS_COMBINE;
    public static final int GLU_TESS_BEGIN_DATA = GLU.GLU_TESS_BEGIN_DATA;
    public static final int GLU_TESS_VERTEX_DATA = GLU.GLU_TESS_VERTEX_DATA;
    public static final int GLU_TESS_END_DATA = GLU.GLU_TESS_END_DATA;
    public static final int GLU_TESS_ERROR_DATA = GLU.GLU_TESS_ERROR_DATA;
    public static final int GLU_TESS_EDGE_FLAG_DATA = GLU.GLU_TESS_EDGE_FLAG_DATA;
    public static final int GLU_TESS_COMBINE_DATA = GLU.GLU_TESS_COMBINE_DATA;
    public static final int GL_TRIANGLES = GLU.GL_TRIANGLES;

    private static final int GLU_TESS_MISSING_BEGIN_POLYGON = 100151;
    private static final int GLU_TESS_MISSING_BEGIN_CONTOUR = 100152;
    private static final int GLU_TESS_MISSING_END_POLYGON = 100153;
    private static final int GLU_TESS_MISSING_END_CONTOUR = 100154;
    private static final int GLU_TESS_COORD_TOO_LARGE = 100155;
    private static final int GLU_TESS_NEED_COMBINE_CALLBACK = 100156;

    private record Vertex(double x, double y, double z, Object data) {}
    private final Map<Integer, GLUtessellatorCallback> callbacks = new HashMap<>();
    private final List<List<Vertex>> contours = new ArrayList<>();
    private List<Vertex> contour;
    private Object polygonData;
    private boolean inPolygon;
    private boolean boundaryOnly;
    private boolean deleted;

    public void gluTessCallback(int which, GLUtessellatorCallback callback) {
        if (deleted) return;
        if (callback == null) callbacks.remove(which);
        else callbacks.put(which, callback);
    }

    public void gluTessProperty(int which, double value) {
        if (!deleted && which == GLU.GLU_TESS_BOUNDARY_ONLY) boundaryOnly = value != 0;
        // Winding rules and tolerance are accepted for linkage, but this focused implementation only
        // supports simple, non-self-intersecting contours and therefore does not need them.
    }

    public void gluTessBeginPolygon(Object data) {
        if (deleted) return;
        if (inPolygon) { error(GLU_TESS_MISSING_END_POLYGON); return; }
        contours.clear();
        polygonData = data;
        inPolygon = true;
        contour = null;
    }

    public void gluTessBeginContour() {
        if (deleted) return;
        if (!inPolygon) { error(GLU_TESS_MISSING_BEGIN_POLYGON); return; }
        if (contour != null) { error(GLU_TESS_MISSING_END_CONTOUR); return; }
        contour = new ArrayList<>();
        contours.add(contour);
    }

    public void gluTessVertex(double[] coords, int offset, Object data) {
        if (deleted) return;
        if (!inPolygon) { error(GLU_TESS_MISSING_BEGIN_POLYGON); return; }
        if (contour == null) { error(GLU_TESS_MISSING_BEGIN_CONTOUR); return; }
        if (coords == null || offset < 0 || offset > coords.length - 3) {
            error(GLU_TESS_COORD_TOO_LARGE);
            return;
        }
        double x = coords[offset], y = coords[offset + 1], z = coords[offset + 2];
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || Math.abs(x) > 1e150 || Math.abs(y) > 1e150 || Math.abs(z) > 1e150) {
            error(GLU_TESS_COORD_TOO_LARGE);
            return;
        }
        contour.add(new Vertex(x, y, z, data));
    }

    public void gluTessEndContour() {
        if (deleted) return;
        if (contour == null) { error(GLU_TESS_MISSING_BEGIN_CONTOUR); return; }
        contour = null;
    }

    public void gluTessEndPolygon() {
        if (deleted) return;
        if (!inPolygon) { error(GLU_TESS_MISSING_BEGIN_POLYGON); return; }
        if (contour != null) {
            error(GLU_TESS_MISSING_END_CONTOUR);
            contour = null;
        }
        try {
            for (List<Vertex> vertices : contours) tessellate(vertices);
        } finally {
            contours.clear();
            polygonData = null;
            inPolygon = false;
            contour = null;
        }
    }

    public void gluDeleteTess() {
        callbacks.clear();
        contours.clear();
        contour = null;
        polygonData = null;
        inPolygon = false;
        deleted = true;
    }

    private void tessellate(List<Vertex> source) {
        List<Vertex> vertices = new ArrayList<>(source);
        removeConsecutiveDuplicates(vertices);
        removeDuplicateClosingVertex(vertices);
        if (vertices.size() < 3) return;
        if (boundaryOnly) {
            begin(GLU.GL_LINE_LOOP);
            for (Vertex vertex : vertices) vertex(vertex.data);
            end();
            return;
        }

        int dropAxis = projectionAxis(vertices);
        double[] px = new double[vertices.size()], py = new double[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            Vertex v = vertices.get(i);
            if (dropAxis == 0) { px[i] = v.y; py[i] = v.z; }
            else if (dropAxis == 1) { px[i] = v.x; py[i] = v.z; }
            else { px[i] = v.x; py[i] = v.y; }
        }

        double area = signedArea(px, py);
        if (Math.abs(area) < 1e-12) return;
        double winding = Math.signum(area);
        List<Integer> remaining = new ArrayList<>();
        for (int i = 0; i < vertices.size(); i++) remaining.add(i);
        List<int[]> triangles = new ArrayList<>();
        int attempts = 0;
        while (remaining.size() > 3 && attempts < vertices.size() * vertices.size()) {
            boolean clipped = false;
            for (int i = 0; i < remaining.size(); i++) {
                int prev = remaining.get((i + remaining.size() - 1) % remaining.size());
                int curr = remaining.get(i);
                int next = remaining.get((i + 1) % remaining.size());
                if (cross(px[prev], py[prev], px[curr], py[curr], px[next], py[next]) * winding <= 1e-12) continue;
                boolean contains = false;
                for (int candidate : remaining) {
                    if (candidate == prev || candidate == curr || candidate == next) continue;
                    if (inTriangle(px[candidate], py[candidate], px[prev], py[prev], px[curr], py[curr], px[next], py[next], winding)) {
                        contains = true;
                        break;
                    }
                }
                if (contains) continue;
                triangles.add(new int[] {prev, curr, next});
                remaining.remove(i);
                clipped = true;
                break;
            }
            if (!clipped) {
                // A collinear point can prevent ear clipping; discard one such point, but do not invent geometry.
                boolean removed = false;
                for (int i = 0; i < remaining.size(); i++) {
                    int prev = remaining.get((i + remaining.size() - 1) % remaining.size());
                    int curr = remaining.get(i);
                    int next = remaining.get((i + 1) % remaining.size());
                    if (Math.abs(cross(px[prev], py[prev], px[curr], py[curr], px[next], py[next])) <= 1e-12) {
                        remaining.remove(i);
                        removed = true;
                        break;
                    }
                }
                if (!removed) { error(GLU_TESS_NEED_COMBINE_CALLBACK); return; }
            }
            attempts++;
        }
        if (remaining.size() == 3) triangles.add(new int[] {remaining.get(0), remaining.get(1), remaining.get(2)});
        if (triangles.isEmpty()) return;
        begin(GL_TRIANGLES);
        for (int[] triangle : triangles) for (int index : triangle) vertex(vertices.get(index).data);
        end();
    }

    // GLU's missing-combine error is the correct diagnostic for contours whose intersections need a new vertex.
    private static void removeConsecutiveDuplicates(List<Vertex> vertices) {
        for (int i = vertices.size() - 1; i > 0; i--) {
            Vertex a = vertices.get(i - 1), b = vertices.get(i);
            if (a.x == b.x && a.y == b.y && a.z == b.z) vertices.remove(i);
        }
    }

    private void removeDuplicateClosingVertex(List<Vertex> vertices) {
        if (vertices.size() < 2) return;
        Vertex a = vertices.get(0), b = vertices.get(vertices.size() - 1);
        if (a.x == b.x && a.y == b.y && a.z == b.z) vertices.remove(vertices.size() - 1);
    }

    private static int projectionAxis(List<Vertex> vertices) {
        double nx = 0, ny = 0, nz = 0;
        for (int i = 0; i < vertices.size(); i++) {
            Vertex a = vertices.get(i), b = vertices.get((i + 1) % vertices.size());
            nx += (a.y - b.y) * (a.z + b.z);
            ny += (a.z - b.z) * (a.x + b.x);
            nz += (a.x - b.x) * (a.y + b.y);
        }
        double ax = Math.abs(nx), ay = Math.abs(ny), az = Math.abs(nz);
        return ax > ay && ax > az ? 0 : ay > az ? 1 : 2;
    }

    private static double signedArea(double[] x, double[] y) {
        double area = 0;
        for (int i = 0; i < x.length; i++) {
            int j = (i + 1) % x.length;
            area += x[i] * y[j] - x[j] * y[i];
        }
        return area * 0.5;
    }

    private static double cross(double ax, double ay, double bx, double by, double cx, double cy) {
        return (bx - ax) * (cy - ay) - (by - ay) * (cx - ax);
    }

    private static boolean inTriangle(double x, double y, double ax, double ay, double bx, double by, double cx, double cy, double winding) {
        double e = 1e-12;
        return cross(ax, ay, bx, by, x, y) * winding >= -e
                && cross(bx, by, cx, cy, x, y) * winding >= -e
                && cross(cx, cy, ax, ay, x, y) * winding >= -e;
    }

    private void begin(int primitive) {
        GLUtessellatorCallback cb = callbacks.get(GLU_TESS_BEGIN_DATA);
        if (cb != null) cb.beginData(primitive, polygonData);
        else if ((cb = callbacks.get(GLU_TESS_BEGIN)) != null) cb.begin(primitive);
    }

    private void vertex(Object data) {
        GLUtessellatorCallback cb = callbacks.get(GLU_TESS_VERTEX_DATA);
        if (cb != null) cb.vertexData(data, polygonData);
        else if ((cb = callbacks.get(GLU_TESS_VERTEX)) != null) cb.vertex(data);
    }

    private void end() {
        GLUtessellatorCallback cb = callbacks.get(GLU_TESS_END_DATA);
        if (cb != null) cb.endData(polygonData);
        else if ((cb = callbacks.get(GLU_TESS_END)) != null) cb.end();
    }

    private void error(int code) {
        GLUtessellatorCallback cb = callbacks.get(GLU_TESS_ERROR_DATA);
        if (cb != null) cb.errorData(code, polygonData);
        else if ((cb = callbacks.get(GLU_TESS_ERROR)) != null) cb.error(code);
    }
}
