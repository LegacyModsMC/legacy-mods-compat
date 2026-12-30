package legacybridge.facade;

import legacybridge.facade.client.LegacyWorldRender;
import legacybridge.facade.client.LegacyWorldRender.Quad;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** A window's own 3D view: where eye-space corners land through a perspective projection. */
class ViewProjectionTest {
    private static Quad quad(boolean through, float z) {
        return new Quad("t", new float[] {0, 0, z, 1, 0, z, 1, 2, z, 0, 2, z}, new float[8], 0, 0, 1, -1, null, -1, false, false, false, through, false);
    }

    private static Quad added(float[] xyz) {
        return new Quad("t", xyz, new float[8], 0, 0, 1, -1, null, -1, true, true, false, false, false);
    }

    @Test
    void perspectiveDividesByDistanceAndKeepsDepthOrder() {
        float f = 2, near = 1, far = 100; // focal length 2: half as wide as far at distance 2
        float[] p = {f, 0, 0, 0, 0, f, 0, 0, 0, 0, (far + near) / (near - far), 2 * far * near / (near - far), 0, 0, -1, 0};
        var r = LegacyWorldRender.project(p, List.of(quad(false, -4), quad(false, -8), quad(true, -8), quad(false, 4)));
        assertEquals(3, r.size()); // behind the eye: dropped
        float[] a = r.get(0).xyz(), b = r.get(1).xyz();
        assertArrayEquals(new float[] {0, 0, 0.5F, 0, 0.5F, 1}, new float[] {a[0], a[1], a[3], a[4], a[6], a[7]}, 1e-5F);
        assertEquals(0.25F, b[3], 1e-5F); // twice as far, half as big
        assertEquals(true, a[2] < b[2]); // nearer is smaller
        assertEquals(-1.01F, r.get(2).xyz()[2]); // drawn without depth test: in front
        var glow = new float[] {0, 0, -4, 1, 0, -4, 1, 2, -4, 0, 2, -4}; // see-through added light: its far side is not drawn
        var away = new float[] {0, 0, -4, 0, 2, -4, 1, 2, -4, 1, 0, -4};
        assertEquals(1, LegacyWorldRender.project(p, List.of(added(glow), added(away))).size());
    }
}
