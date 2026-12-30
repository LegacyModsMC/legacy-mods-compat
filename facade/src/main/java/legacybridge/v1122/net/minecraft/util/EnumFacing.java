// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (pure data).
package legacybridge.v1122.net.minecraft.util;

import legacybridge.v1122.net.minecraft.util.math.Vec3i;

/** The six 1.12.2 block faces. Index, opposite and horizontal index match 1.12.2 (saved data depends on them). */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum EnumFacing implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
    DOWN(0, 1, -1, "down", AxisDirection.NEGATIVE, Axis.Y, new Vec3i(0, -1, 0)),
    UP(1, 0, -1, "up", AxisDirection.POSITIVE, Axis.Y, new Vec3i(0, 1, 0)),
    NORTH(2, 3, 2, "north", AxisDirection.NEGATIVE, Axis.Z, new Vec3i(0, 0, -1)),
    SOUTH(3, 2, 0, "south", AxisDirection.POSITIVE, Axis.Z, new Vec3i(0, 0, 1)),
    WEST(4, 5, 1, "west", AxisDirection.NEGATIVE, Axis.X, new Vec3i(-1, 0, 0)),
    EAST(5, 4, 3, "east", AxisDirection.POSITIVE, Axis.X, new Vec3i(1, 0, 0));

    /** VALUES, by index. */
    public static final EnumFacing[] field_82609_l = new EnumFacing[6];
    /** HORIZONTALS, by horizontal index: SOUTH, WEST, NORTH, EAST. */
    public static final EnumFacing[] field_176754_o = new EnumFacing[4];

    static {
        for (EnumFacing f : values()) {
            field_82609_l[f.index] = f;
            if (f.axis.func_176722_c()) field_176754_o[f.horizontalIndex] = f;
        }
    }

    private final int index, opposite, horizontalIndex;
    private final String name;
    private final AxisDirection axisDirection;
    private final Axis axis;
    private final Vec3i directionVec;

    EnumFacing(int index, int opposite, int horizontalIndex, String name, AxisDirection dir, Axis axis, Vec3i vec) {
        this.index = index; this.opposite = opposite; this.horizontalIndex = horizontalIndex;
        this.name = name; this.axisDirection = dir; this.axis = axis; this.directionVec = vec;
    }

    /** getIndex */
    public int func_176745_a() { return index; }
    /** getHorizontalIndex */
    public int func_176736_b() { return horizontalIndex; }
    /** getAxisDirection */
    public AxisDirection func_176743_c() { return axisDirection; }
    /** getOpposite */
    public EnumFacing func_176734_d() { return func_82600_a(opposite); }

    /** rotateAround(axis): faces parallel to the axis are unchanged. */
    public EnumFacing func_176732_a(Axis p0) {
        return switch (p0) {
            case X -> this != WEST && this != EAST ? rotateX() : this;
            case Y -> this != UP && this != DOWN ? func_176746_e() : this;
            case Z -> this != NORTH && this != SOUTH ? rotateZ() : this;
        };
    }

    /** rotateY (clockwise seen from above) */
    public EnumFacing func_176746_e() {
        return switch (this) {
            case NORTH -> EAST; case EAST -> SOUTH; case SOUTH -> WEST; case WEST -> NORTH;
            default -> throw new IllegalStateException("Unable to get Y-rotated facing of " + this);
        };
    }

    /** rotateYCCW */
    public EnumFacing func_176735_f() {
        return switch (this) {
            case NORTH -> WEST; case EAST -> NORTH; case SOUTH -> EAST; case WEST -> SOUTH;
            default -> throw new IllegalStateException("Unable to get CCW facing of " + this);
        };
    }

    private EnumFacing rotateX() {
        return switch (this) {
            case NORTH -> DOWN; case DOWN -> SOUTH; case SOUTH -> UP; case UP -> NORTH;
            default -> throw new IllegalStateException("Unable to get X-rotated facing of " + this);
        };
    }

    private EnumFacing rotateZ() {
        return switch (this) {
            case EAST -> DOWN; case DOWN -> WEST; case WEST -> UP; case UP -> EAST;
            default -> throw new IllegalStateException("Unable to get Z-rotated facing of " + this);
        };
    }

    /** getXOffset / getYOffset / getZOffset */
    public int func_82601_c() { return axis == Axis.X ? axisDirection.func_179524_a() : 0; }
    public int func_96559_d() { return axis == Axis.Y ? axisDirection.func_179524_a() : 0; }
    public int func_82599_e() { return axis == Axis.Z ? axisDirection.func_179524_a() : 0; }

    /** getAxis */
    public Axis func_176740_k() { return axis; }

    /** byIndex: wraps out-of-range indices like 1.12.2 (abs of the remainder). */
    public static EnumFacing func_82600_a(int p0) { return field_82609_l[Math.abs(p0 % field_82609_l.length)]; }

    /** byHorizontalIndex */
    public static EnumFacing func_176731_b(int p0) { return field_176754_o[Math.abs(p0 % field_176754_o.length)]; }

    /** fromAngle(yaw degrees) */
    public static EnumFacing func_176733_a(double p0) { return func_176731_b((int) Math.floor(p0 / 90.0D + 0.5D) & 3); }

    /** getFacingFromVector: the face whose direction best matches the vector (NORTH if none is positive). */
    public static EnumFacing func_176737_a(float p0, float p1, float p2) {
        EnumFacing best = NORTH;
        float bestDot = Float.MIN_VALUE;
        for (EnumFacing f : field_82609_l) {
            float dot = p0 * f.directionVec.getX() + p1 * f.directionVec.getY() + p2 * f.directionVec.getZ();
            if (dot > bestDot) { bestDot = dot; best = f; }
        }
        return best;
    }

    /** getName */
    public java.lang.String func_176610_l() { return name; }
    /** getName2 */
    public java.lang.String func_176742_j() { return name; }

    @Override public String toString() { return name; }

    /** getDirectionVec */
    public Vec3i func_176730_m() { return directionVec; }

    public enum Axis implements com.google.common.base.Predicate<legacybridge.v1122.net.minecraft.util.EnumFacing>, legacybridge.v1122.net.minecraft.util.IStringSerializable {
        X("x", Plane.HORIZONTAL), Y("y", Plane.VERTICAL), Z("z", Plane.HORIZONTAL);

        private final String name;
        private final Plane plane;

        Axis(String name, Plane plane) { this.name = name; this.plane = plane; }

        /** isVertical */
        public boolean func_176720_b() { return plane == Plane.VERTICAL; }
        /** isHorizontal */
        public boolean func_176722_c() { return plane == Plane.HORIZONTAL; }
        /** getName */
        public java.lang.String func_176719_a() { return name; }
        public java.lang.String func_176610_l() { return name; }
        /** getPlane */
        public Plane func_176716_d() { return plane; }
        public java.lang.String toString() { return name; }
        public boolean apply(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { return p0 != null && p0.func_176740_k() == this; }
    }

    public enum AxisDirection {
        POSITIVE(1, "Towards positive"), NEGATIVE(-1, "Towards negative");

        private final int offset;
        private final String description;

        AxisDirection(int offset, String description) { this.offset = offset; this.description = description; }

        /** getOffset */
        public int func_179524_a() { return offset; }
        public String toString() { return description; }
    }

    public enum Plane implements com.google.common.base.Predicate<legacybridge.v1122.net.minecraft.util.EnumFacing>, java.lang.Iterable<legacybridge.v1122.net.minecraft.util.EnumFacing> {
        HORIZONTAL, VERTICAL;

        /** facings(): a fresh array each call, in 1.12.2's order. */
        public legacybridge.v1122.net.minecraft.util.EnumFacing[] func_179516_a() {
            return this == HORIZONTAL ? new EnumFacing[]{NORTH, EAST, SOUTH, WEST} : new EnumFacing[]{UP, DOWN};
        }
        public boolean apply(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { return p0 != null && p0.func_176740_k().func_176716_d() == this; }
        public java.util.Iterator iterator() { return com.google.common.collect.Iterators.forArray(func_179516_a()); }
    }
    // ---- added by tools/stubgen --merge
    /** byName: "north" etc., null if none */
    public static legacybridge.v1122.net.minecraft.util.EnumFacing func_176739_a(java.lang.String name) {
        if (name != null) for (var f : values()) if (f.name().equalsIgnoreCase(name)) return f;
        return null;
    }
    /** getFacingFromAxisDirection */
    public static EnumFacing func_181076_a(AxisDirection direction, Axis axis) {
        for (EnumFacing f : values()) if (f.axis == axis && f.axisDirection == direction) return f;
        throw new IllegalArgumentException("No such direction: " + direction + " " + axis);
    }
    // ---- added by tools/stubgen --merge
    /** getHorizontalAngle */
    public float func_185119_l() { return (float) ((horizontalIndex & 3) * 90); }
    /** random */
    public static legacybridge.v1122.net.minecraft.util.EnumFacing func_176741_a(java.util.Random p0) { return values()[p0.nextInt(values().length)]; }
    /** getDirectionFromEntityLiving: up or down when the placer stands close above or below, else towards the placer */
    public static legacybridge.v1122.net.minecraft.util.EnumFacing func_190914_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.entity.EntityLivingBase p1) {
        if (Math.abs(p1.field_70165_t - (p0.func_177958_n() + 0.5D)) < 2.0D && Math.abs(p1.field_70161_v - (p0.func_177952_p() + 0.5D)) < 2.0D) {
            double eye = p1.field_70163_u + p1.func_70047_e();
            if (eye - p0.func_177956_o() > 2.0D) return UP;
            if (p0.func_177956_o() - eye > 0.0D) return DOWN;
        }
        return p1.func_174811_aO().func_176734_d();
    }
}
