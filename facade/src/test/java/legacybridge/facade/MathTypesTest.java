package legacybridge.facade;

import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.Vec3i;
import org.junit.jupiter.api.Test;

import java.util.List;

import static legacybridge.v1122.net.minecraft.util.EnumFacing.*;
import static org.junit.jupiter.api.Assertions.*;

/** Values checked against 1.12.2's EnumFacing / Vec3i / BlockPos source behaviour. */
class MathTypesTest {
    @Test
    void facingTablesMatch1122() {
        assertArrayEquals(new EnumFacing[]{DOWN, UP, NORTH, SOUTH, WEST, EAST}, EnumFacing.field_82609_l);
        assertArrayEquals(new EnumFacing[]{SOUTH, WEST, NORTH, EAST}, EnumFacing.field_176754_o);
        for (EnumFacing f : values()) {
            assertSame(f, f.func_176734_d().func_176734_d());
            assertSame(f, EnumFacing.func_82600_a(f.func_176745_a()));
            Vec3i v = f.func_176730_m();
            assertEquals(List.of(v.getX(), v.getY(), v.getZ()), List.of(f.func_82601_c(), f.func_96559_d(), f.func_82599_e()));
        }
        assertSame(UP, DOWN.func_176734_d());
        assertSame(WEST, EAST.func_176734_d());
        assertSame(UP, EnumFacing.func_82600_a(-7), "1.12.2 wraps with abs(i % 6)");
        assertEquals("north", NORTH.func_176610_l());
        assertEquals("north", NORTH.toString());
    }

    @Test
    void blockPosAddAndRotate() { // BuildCraft's Box.size() = max - min + (1,1,1); the filler divided by a zero size
        var min = new BlockPos(963, 279, 1006);
        assertEquals(new BlockPos(3, 1, 3), new BlockPos(965, 279, 1008).func_177973_b(min).func_177971_a(new Vec3i(1, 1, 1)));
        assertEquals(new BlockPos(1, 1, 1), new BlockPos(0, 1, 2).func_177963_a(1.5, 0, -0.5)); // floored like 1.12.2
        assertEquals(new BlockPos(-3, 2, 1), new BlockPos(1, 2, 3).func_190942_a(legacybridge.v1122.net.minecraft.util.Rotation.CLOCKWISE_90));
        assertEquals(new BlockPos(3, 2, -1), new BlockPos(1, 2, 3).func_190942_a(legacybridge.v1122.net.minecraft.util.Rotation.COUNTERCLOCKWISE_90));
    }

    @Test
    void rotations() {
        assertSame(EAST, NORTH.func_176746_e());
        assertSame(WEST, NORTH.func_176735_f());
        assertSame(NORTH, NORTH.func_176746_e().func_176735_f());
        assertSame(UP, UP.func_176732_a(Axis.Y), "parallel to the axis: unchanged");
        assertSame(DOWN, NORTH.func_176732_a(Axis.X));
        assertSame(DOWN, EAST.func_176732_a(Axis.Z));
        assertThrows(IllegalStateException.class, UP::func_176746_e);
    }

    @Test
    void anglesAndVectors() {
        assertSame(SOUTH, EnumFacing.func_176733_a(0));
        assertSame(WEST, EnumFacing.func_176733_a(90));
        assertSame(NORTH, EnumFacing.func_176733_a(180));
        assertSame(EAST, EnumFacing.func_176733_a(-90));
        assertSame(UP, EnumFacing.func_176737_a(0.1f, 0.9f, 0f));
        assertSame(NORTH, EnumFacing.func_176737_a(0f, 0f, 0f), "no positive match -> NORTH");
    }

    @Test
    void axesAndPlanes() {
        assertTrue(Axis.Y.func_176720_b());
        assertFalse(Axis.X.func_176720_b());
        assertTrue(Axis.Z.apply(SOUTH));
        assertFalse(Axis.Z.apply(null));
        assertArrayEquals(new EnumFacing[]{NORTH, EAST, SOUTH, WEST}, Plane.HORIZONTAL.func_179516_a());
        assertTrue(Plane.VERTICAL.apply(DOWN));
        int n = 0;
        for (Object o : Plane.HORIZONTAL) n++;
        assertEquals(4, n);
        assertEquals(1, AxisDirection.POSITIVE.func_179524_a());
    }

    @Test
    void blockPosArithmetic() {
        BlockPos p = new BlockPos(1, 2, 3);
        assertEquals(new BlockPos(1, 3, 3), p.func_177984_a());
        assertEquals(new BlockPos(1, 2, 0), p.func_177967_a(NORTH, 3));
        assertSame(p, p.func_177982_a(0, 0, 0), "zero offset returns this");
        assertSame(p, p.func_177967_a(EAST, 0));
        assertEquals(new BlockPos(0, 0, 0), p.func_177973_b(p));
        assertEquals(new BlockPos(-1, 2, 3), new BlockPos(-0.5, 2.9, 3.0), "doubles are floored");
        assertEquals(new Vec3i(1, 2, 3), p, "equal across Vec3i/BlockPos like 1.12.2");
        assertEquals(new Vec3i(1, 2, 3).hashCode(), p.hashCode());
        assertEquals("BlockPos{x=1, y=2, z=3}", p.toString());
        assertTrue(new BlockPos(0, 1, 0).compareTo(new BlockPos(5, 0, 5)) > 0, "y compared first");
        assertEquals(new BlockPos(0, 0, 1), new BlockPos(1, 0, 0).func_177955_d(new BlockPos(0, 1, 0)));
        assertEquals(0.75, new BlockPos(0, 0, 0).func_177957_d(0, 0, 0), 1e-9, "distance to block centre");
        assertEquals(3.0, new BlockPos(0, 0, 0).func_177951_i(new Vec3i(1, 1, 1)), 1e-9);
    }

    @Test
    void mutableAndPooled() {
        BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos(1, 1, 1);
        BlockPos up = m.func_177984_a();
        m.func_181079_c(5, 5, 5);
        assertEquals(new BlockPos(1, 2, 1), up, "results of a mutable pos are independent copies");
        assertNotSame(m, m.func_177982_a(0, 0, 0));
        BlockPos frozen = m.func_185334_h();
        m.func_181079_c(0, 0, 0);
        assertEquals(new BlockPos(5, 5, 5), frozen);

        BlockPos.PooledMutableBlockPos a = BlockPos.PooledMutableBlockPos.func_185346_s();
        a.func_181079_c(9, 9, 9).func_185344_t();
        BlockPos.PooledMutableBlockPos b = BlockPos.PooledMutableBlockPos.func_185346_s();
        assertSame(a, b, "released instance is reused");
        assertEquals(new BlockPos(0, 0, 0), b, "reused instance is reset");
    }

    @org.junit.jupiter.api.Test
    void log2RoundsUpLikeBuildCraftsBitFields() {
        // BuildCraft's PacketBufferBC writes an enum in log2DeBruijn(values) bits: 6 facings need 3, 5 power stages 3, 2 values 1
        org.junit.jupiter.api.Assertions.assertEquals(3, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151241_e(6));
        org.junit.jupiter.api.Assertions.assertEquals(3, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151241_e(5));
        org.junit.jupiter.api.Assertions.assertEquals(3, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151241_e(8));
        org.junit.jupiter.api.Assertions.assertEquals(1, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151241_e(2));
        org.junit.jupiter.api.Assertions.assertEquals(16, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151236_b(9));
        org.junit.jupiter.api.Assertions.assertEquals(16, legacybridge.v1122.net.minecraft.util.math.MathHelper.func_151236_b(16));
    }
}
