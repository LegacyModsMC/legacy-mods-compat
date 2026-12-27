package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Vec3dTest {
    @Test void dotProductAndFacingVectors() {
        Vec3d west = new Vec3d(EnumFacing.WEST.func_176730_m());
        assertEquals(-1, west.field_72450_a);
        assertEquals(1, west.func_72430_b(new Vec3d(-1, 0, 0)));
        assertEquals(0, west.func_72430_b(new Vec3d(0, 1, 0)));
        assertEquals(5, new Vec3d(3, 4, 0).func_72433_c(), 1e-9);
        assertEquals(new Vec3d(0.6, 0.8, 0), new Vec3d(3, 4, 0).func_72432_b());
    }
}
