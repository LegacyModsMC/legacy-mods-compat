package legacybridge.facade;

import legacybridge.v1122.org.lwjgl.util.glu.GLU;
import legacybridge.v1122.org.lwjgl.util.glu.GLUtessellator;
import legacybridge.v1122.org.lwjgl.util.glu.GLUtessellatorImpl;
import legacybridge.v1122.org.lwjgl.util.glu.GLUtessellatorCallback;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GLUTessellatorTest {
    private record Point(double x, double y) {}

    private static class Capture implements GLUtessellatorCallback {
        final List<Point> vertices = new ArrayList<>();
        final List<Integer> errors = new ArrayList<>();
        Object polygonData;
        int beginCount;
        int endCount;
        int primitive;

        @Override public void begin(int type) { primitive = type; beginCount++; }
        @Override public void beginData(int type, Object data) { polygonData = data; begin(type); }
        @Override public void edgeFlag(boolean boundaryEdge) {}
        @Override public void edgeFlagData(boolean boundaryEdge, Object data) {}
        @Override public void vertex(Object vertexData) { vertices.add((Point) vertexData); }
        @Override public void vertexData(Object vertexData, Object data) { polygonData = data; vertex(vertexData); }
        @Override public void end() { endCount++; }
        @Override public void endData(Object data) { polygonData = data; end(); }
        @Override public void combine(double[] coords, Object[] data, float[] weight, Object[] outData) {}
        @Override public void combineData(double[] coords, Object[] data, float[] weight, Object[] outData, Object polygonData) {}
        @Override public void error(int errnum) { errors.add(errnum); }
        @Override public void errorData(int errnum, Object polygonData) { error(errnum); }
    }

    @Test
    void concaveContourIsTriangulatedWithoutChangingItsArea() {
        GLUtessellator tess = new GLUtessellatorImpl();
        Capture capture = new Capture();
        tess.gluTessCallback(GLU.GLU_TESS_BEGIN, capture);
        tess.gluTessCallback(GLU.GLU_TESS_VERTEX, capture);
        tess.gluTessCallback(GLU.GLU_TESS_END, capture);
        Point[] polygon = {new Point(0, 0), new Point(2, 0), new Point(2, 2), new Point(1, 1), new Point(0, 2)};
        tess.gluTessBeginPolygon(null);
        tess.gluTessBeginContour();
        for (Point point : polygon) tess.gluTessVertex(new double[] {point.x, point.y, 0}, 0, point);
        tess.gluTessEndContour();
        tess.gluTessEndPolygon();

        assertEquals(4, capture.primitive);
        assertEquals(1, capture.beginCount);
        assertEquals(1, capture.endCount);
        assertEquals(9, capture.vertices.size());
        assertTrue(capture.errors.isEmpty());
        double trianglesArea = 0;
        for (int i = 0; i < capture.vertices.size(); i += 3) {
            Point a = capture.vertices.get(i), b = capture.vertices.get(i + 1), c = capture.vertices.get(i + 2);
            trianglesArea += Math.abs((b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x)) / 2;
        }
        assertEquals(3.0, trianglesArea, 1e-9);
    }

    @Test
    void dataCallbacksReceivePolygonDataAndOriginalVertexPayloads() {
        GLUtessellator tess = new GLUtessellatorImpl();
        Capture capture = new Capture();
        tess.gluTessCallback(GLU.GLU_TESS_BEGIN_DATA, capture);
        tess.gluTessCallback(GLU.GLU_TESS_VERTEX_DATA, capture);
        tess.gluTessCallback(GLU.GLU_TESS_END_DATA, capture);
        Object polygonData = new Object();
        Point[] triangle = {new Point(0, 0), new Point(1, 0), new Point(0, 1)};
        tess.gluTessBeginPolygon(polygonData);
        tess.gluTessBeginContour();
        for (Point point : triangle) tess.gluTessVertex(new double[] {point.x, point.y, 0}, 0, point);
        tess.gluTessEndContour();
        tess.gluTessEndPolygon();

        assertSame(polygonData, capture.polygonData);
        assertEquals(List.of(triangle), capture.vertices);
        assertEquals(1, capture.beginCount);
        assertEquals(1, capture.endCount);
    }

    @Test
    void boundaryOnlyEmitsTheContourAsALineLoop() {
        GLUtessellator tess = new GLUtessellatorImpl();
        Capture capture = new Capture();
        tess.gluTessCallback(GLU.GLU_TESS_BEGIN, capture);
        tess.gluTessCallback(GLU.GLU_TESS_VERTEX, capture);
        tess.gluTessCallback(GLU.GLU_TESS_END, capture);
        Point[] triangle = {new Point(0, 0), new Point(1, 0), new Point(0, 1)};
        tess.gluTessProperty(legacybridge.v1122.org.lwjgl.util.glu.GLU.GLU_TESS_BOUNDARY_ONLY, 1);
        tess.gluTessBeginPolygon(null);
        tess.gluTessBeginContour();
        for (Point point : triangle) tess.gluTessVertex(new double[] {point.x, point.y, 0}, 0, point);
        tess.gluTessEndContour();
        tess.gluTessEndPolygon();

        assertEquals(legacybridge.v1122.org.lwjgl.util.glu.GLU.GL_LINE_LOOP, capture.primitive);
        assertEquals(List.of(triangle), capture.vertices);
    }

    @Test
    void reportsCallsOutsidePolygonInsteadOfSilentlyDrawing() {
        GLUtessellator tess = new GLUtessellatorImpl();
        Capture capture = new Capture();
        tess.gluTessCallback(GLU.GLU_TESS_ERROR, capture);
        tess.gluTessBeginContour();
        tess.gluTessVertex(new double[] {0, 0, 0}, 0, null);
        assertEquals(List.of(100151, 100151), capture.errors);
    }

    /** glMultMatrix reads column by column: a move sits in elements 12 to 14. */
    @Test
    void multMatrixMoves() {
        legacybridge.facade.client.LegacyWorldRender.begin();
        legacybridge.v1122.org.lwjgl.opengl.GL11.glMultMatrix(java.nio.DoubleBuffer.wrap(new double[] {0, 1, 0, 0, -1, 0, 0, 0, 0, 0, 1, 0, 5, 6, 7, 1})); // a quarter turn, then moved
        legacybridge.facade.client.LegacyWorldRender.bufBegin(4);
        for (double[] v : new double[][] {{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}) { legacybridge.facade.client.LegacyWorldRender.bufPos(v[0], v[1], v[2]); legacybridge.facade.client.LegacyWorldRender.bufEnd(); }
        legacybridge.facade.client.LegacyWorldRender.bufDraw();
        var q = legacybridge.facade.client.LegacyWorldRender.end();
        org.junit.jupiter.api.Assertions.assertArrayEquals(new float[] {5, 7, 7, 4, 6, 7, 5, 6, 8}, java.util.Arrays.copyOf(q.get(0).xyz(), 9), 1e-5F);
    }
}
