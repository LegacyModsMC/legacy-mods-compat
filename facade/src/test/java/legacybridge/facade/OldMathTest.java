package legacybridge.facade;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.FloatBuffer;
import legacybridge.v1122.org.lwjgl.util.glu.GLU;
import legacybridge.v1122.org.lwjgl.util.vector.Matrix4f;
import legacybridge.v1122.org.lwjgl.util.vector.Vector3f;
import legacybridge.v1122.org.lwjgl.util.vector.Vector4f;
import org.junit.jupiter.api.Test;

/** LWJGL 2's matrix keeps its own conventions: columns first in a buffer, each step applied before the ones already there. */
class OldMathTest {
    private static float[] array(Matrix4f m) { var b = FloatBuffer.allocate(16); m.store(b); return b.array(); }

    @Test void matrixAsLwjgl2() {
        var m = new Matrix4f().translate(new Vector3f(1, 2, 3)).rotate((float) Math.PI / 2, new Vector3f(0, 0, 1));
        var a = array(m);
        assertEquals(1, a[12], 1e-6); assertEquals(3, a[14], 1e-6); // the move is the last column
        var p = Matrix4f.transform(m, new Vector4f(1, 0, 0, 1), null);
        assertEquals(1, p.x, 1e-6); assertEquals(3, p.y, 1e-6); // turned first, then moved
        var one = Matrix4f.mul(m, Matrix4f.invert(m, null), null);
        assertArrayEquals(array(new Matrix4f()), array(one), 1e-6F);
        assertNull(new Matrix4f().setZero().invert());
        assertArrayEquals(a, array(new Matrix4f(m)));
    }

    @Test void projectsToTheMiddle() {
        var id = FloatBuffer.wrap(array(new Matrix4f()));
        var out = FloatBuffer.allocate(3);
        assertTrue(GLU.gluProject(0, 0, 0, id, id, java.nio.IntBuffer.wrap(new int[] {10, 20, 200, 100}), out));
        assertArrayEquals(new float[] {110, 70, 0.5F}, out.array());
    }
}
