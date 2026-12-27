// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure math).
package legacybridge.v1122.net.minecraft.util.math;

import legacybridge.v1122.net.minecraft.util.EnumFacing;

import java.util.ArrayList;
import java.util.List;

/** 1.12.2 block position. Immutable; MutableBlockPos overrides the getters and always returns new immutable results. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockPos extends legacybridge.v1122.net.minecraft.util.math.Vec3i {
    /** 1.12.2 BlockPos.ORIGIN. */
    public static final BlockPos field_177992_a = new BlockPos(0, 0, 0);

    public BlockPos(int p0, int p1, int p2) { super(p0, p1, p2); }
    public BlockPos(double p0, double p1, double p2) { super(p0, p1, p2); }
    /** Entity position (posX, posY, posZ). */
    public BlockPos(legacybridge.v1122.net.minecraft.entity.Entity p0) { this(p0.field_70165_t, p0.field_70163_u, p0.field_70161_v); }
    public BlockPos(legacybridge.v1122.net.minecraft.util.math.Vec3d p0) { this(p0.field_72450_a, p0.field_72448_b, p0.field_72449_c); }
    public BlockPos(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) { this(p0.getX(), p0.getY(), p0.getZ()); }
    protected BlockPos() { this(0, 0, 0); }

    /** add(int, int, int): returns this when the offset is zero, as 1.12.2 did. */
    public BlockPos func_177982_a(int p0, int p1, int p2) {
        return p0 == 0 && p1 == 0 && p2 == 0 ? this : new BlockPos(getX() + p0, getY() + p1, getZ() + p2);
    }

    /** subtract */
    public BlockPos func_177973_b(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) { return func_177982_a(-p0.getX(), -p0.getY(), -p0.getZ()); }

    public BlockPos func_177984_a() { return func_177981_b(1); }                        // up()
    public BlockPos func_177981_b(int p0) { return func_177967_a(EnumFacing.UP, p0); }    // up(n)
    public BlockPos func_177977_b() { return func_177979_c(1); }                        // down()
    public BlockPos func_177979_c(int p0) { return func_177967_a(EnumFacing.DOWN, p0); }  // down(n)
    public BlockPos func_177978_c() { return func_177967_a(EnumFacing.NORTH, 1); }       // north()
    public BlockPos func_177968_d() { return func_177967_a(EnumFacing.SOUTH, 1); }       // south()
    public BlockPos func_177976_e() { return func_177967_a(EnumFacing.WEST, 1); }        // west()
    public BlockPos func_177974_f() { return func_177967_a(EnumFacing.EAST, 1); }        // east()

    /** offset(EnumFacing) */
    public BlockPos func_177972_a(EnumFacing p0) { return func_177967_a(p0, 1); }

    /** offset(EnumFacing, n): this when n == 0, as 1.12.2 did. */
    public BlockPos func_177967_a(EnumFacing p0, int p1) {
        return p1 == 0 ? this : new BlockPos(getX() + p0.func_82601_c() * p1, getY() + p0.func_96559_d() * p1, getZ() + p0.func_82599_e() * p1);
    }

    /** crossProduct (BlockPos-returning override; javac emits the Vec3i bridge, KNOWN_ISSUES K9). */
    public BlockPos func_177955_d(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) {
        return new BlockPos(getY() * p0.getZ() - getZ() * p0.getY(), getZ() * p0.getX() - getX() * p0.getZ(),
                getX() * p0.getY() - getY() * p0.getX());
    }

    /** toImmutable */
    public BlockPos func_185334_h() { return this; }

    public static class MutableBlockPos extends legacybridge.v1122.net.minecraft.util.math.BlockPos {
        protected int x, y, z;

        public MutableBlockPos() { this(0, 0, 0); }
        public MutableBlockPos(int p0, int p1, int p2) { super(0, 0, 0); x = p0; y = p1; z = p2; }
        public MutableBlockPos(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) { this(p0.getX(), p0.getY(), p0.getZ()); }
        public MutableBlockPos(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) { this(p0.getX(), p0.getY(), p0.getZ()); }

        /** move(EnumFacing) */
        public MutableBlockPos func_189536_c(EnumFacing p0) { x += p0.func_82601_c(); y += p0.func_96559_d(); z += p0.func_82599_e(); return this; }
        /** setY */
        public void func_185336_p(int p0) { y = p0; }

        public int func_177958_n() { return x; }
        public int func_177956_o() { return y; }
        public int func_177952_p() { return z; }

        /** A mutable position must never hand itself out as a result. */
        @Override public BlockPos func_177982_a(int p0, int p1, int p2) { return new BlockPos(x + p0, y + p1, z + p2); }
        @Override public BlockPos func_177967_a(EnumFacing p0, int p1) {
            return new BlockPos(x + p0.func_82601_c() * p1, y + p0.func_96559_d() * p1, z + p0.func_82599_e() * p1);
        }
        @Override public BlockPos func_185334_h() { return new BlockPos(this); }

        /** setPos */
        /** setPos(double, double, double) */
        public MutableBlockPos func_189532_c(double x, double y, double z) { return func_181079_c(MathHelper.func_76128_c(x), MathHelper.func_76128_c(y), MathHelper.func_76128_c(z)); }
        public legacybridge.v1122.net.minecraft.util.math.BlockPos.MutableBlockPos func_181079_c(int p0, int p1, int p2) {
            x = p0; y = p1; z = p2;
            return this;
        }
    }

    /** Pooled mutable position: retain() takes one from a small shared pool, release() gives it back. */
    public static class PooledMutableBlockPos extends legacybridge.v1122.net.minecraft.util.math.BlockPos.MutableBlockPos {
        private static final List<PooledMutableBlockPos> POOL = new ArrayList<>();
        private boolean released;

        protected PooledMutableBlockPos(int x, int y, int z) { super(x, y, z); }
        protected PooledMutableBlockPos() { this(0, 0, 0); }

        /** retain() */
        public static legacybridge.v1122.net.minecraft.util.math.BlockPos.PooledMutableBlockPos func_185346_s() {
            synchronized (POOL) {
                if (!POOL.isEmpty()) {
                    PooledMutableBlockPos p = POOL.remove(POOL.size() - 1);
                    if (p != null && p.released) { p.released = false; p.func_181079_c(0, 0, 0); return p; }
                }
            }
            return new PooledMutableBlockPos();
        }

        /** release(): 1.12.2 kept at most 100 pooled instances. */
        public void func_185344_t() {
            synchronized (POOL) {
                if (POOL.size() < 100) POOL.add(this);
                released = true;
            }
        }

        public legacybridge.v1122.net.minecraft.util.math.BlockPos.PooledMutableBlockPos func_181079_c(int p0, int p1, int p2) {
            super.func_181079_c(p0, p1, p2);
            return this;
        }
    }
    // ---- added by tools/stubgen --merge
    /** add(Vec3i) (BuildCraft's Box.size: max - min + 1) */
    public BlockPos func_177971_a(legacybridge.v1122.net.minecraft.util.math.Vec3i p0) { return func_177982_a(p0.getX(), p0.getY(), p0.getZ()); }
    /** rotate(Rotation) about the origin, as 1.12.2 */
    public BlockPos func_190942_a(legacybridge.v1122.net.minecraft.util.Rotation r) {
        int x = func_177958_n(), y = func_177956_o(), z = func_177952_p();
        return switch (r) {
            case CLOCKWISE_90 -> new BlockPos(-z, y, x);
            case CLOCKWISE_180 -> new BlockPos(-x, y, -z);
            case COUNTERCLOCKWISE_90 -> new BlockPos(z, y, -x);
            default -> this;
        };
    }
    /** toLong (1.12.2 packing: 26 bits x, 12 bits y, 26 bits z) */
    public long func_177986_g() { return ((long) func_177958_n() & 0x3FFFFFFL) << 38 | ((long) func_177956_o() & 0xFFFL) << 26 | (long) func_177952_p() & 0x3FFFFFFL; }
    /** fromLong */
    public static BlockPos func_177969_a(long v) { return new BlockPos((int) (v << 0 >> 38), (int) (v << 26 >> 52), (int) (v << 38 >> 38)); }
    /** getAllInBox: every position in the box between two corners, x fastest, then y, then z (1.12.2's order). */
    public static java.lang.Iterable<BlockPos> func_177980_a(BlockPos p0, BlockPos p1) {
        int x0 = Math.min(p0.func_177958_n(), p1.func_177958_n()), y0 = Math.min(p0.func_177956_o(), p1.func_177956_o()), z0 = Math.min(p0.func_177952_p(), p1.func_177952_p());
        int x1 = Math.max(p0.func_177958_n(), p1.func_177958_n()), y1 = Math.max(p0.func_177956_o(), p1.func_177956_o()), z1 = Math.max(p0.func_177952_p(), p1.func_177952_p());
        return () -> new java.util.Iterator<BlockPos>() {
            int x = x0, y = y0, z = z0; boolean done = x0 > x1 || y0 > y1 || z0 > z1;
            public boolean hasNext() { return !done; }
            public BlockPos next() {
                if (done) throw new java.util.NoSuchElementException();
                BlockPos r = new BlockPos(x, y, z);
                if (x < x1) x++; else if (y < y1) { x = x0; y++; } else if (z < z1) { x = x0; y = y0; z++; } else done = true;
                return r;
            }
        };
    }
    // shortcut: getAllInBoxMutable returns immutable positions (a caller that reuses the mutable one still works), upgrade if a mod keeps the identity.
    public static java.lang.Iterable<BlockPos> func_177975_b(BlockPos p0, BlockPos p1) { return func_177980_a(p0, p1); }
    // ---- added by tools/stubgen --merge
    /** add(double, double, double): floored, as 1.12.2 */
    public BlockPos func_177963_a(double p0, double p1, double p2) {
        return p0 == 0 && p1 == 0 && p2 == 0 ? this : new BlockPos(func_177958_n() + p0, func_177956_o() + p1, func_177952_p() + p2);
    }
    // ---- added by tools/stubgen --merge
    public BlockPos func_177964_d(int p0) { return func_177967_a(EnumFacing.NORTH, p0); } // north(n)
    public BlockPos func_177970_e(int p0) { return func_177967_a(EnumFacing.SOUTH, p0); } // south(n)
    public BlockPos func_177985_f(int p0) { return func_177967_a(EnumFacing.WEST, p0); } // west(n)
    public BlockPos func_177965_g(int p0) { return func_177967_a(EnumFacing.EAST, p0); } // east(n)
    /** getAllInBox(x1, y1, z1, x2, y2, z2), corners in any order */
    public static java.lang.Iterable func_191532_a(int p0, int p1, int p2, int p3, int p4, int p5) {
        var all = new java.util.ArrayList<BlockPos>();
        for (int z = Math.min(p2, p5); z <= Math.max(p2, p5); z++)
            for (int y = Math.min(p1, p4); y <= Math.max(p1, p4); y++)
                for (int x = Math.min(p0, p3); x <= Math.max(p0, p3); x++) all.add(new BlockPos(x, y, z));
        return all;
    }
}
