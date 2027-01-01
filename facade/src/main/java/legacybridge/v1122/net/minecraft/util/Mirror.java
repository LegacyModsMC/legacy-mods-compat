package legacybridge.v1122.net.minecraft.util;

public enum Mirror {
    NONE, LEFT_RIGHT, FRONT_BACK;
    /** mirror */
    public EnumFacing func_185803_b(EnumFacing p0) { return func_185800_a(p0) == Rotation.NONE ? p0 : p0.func_176734_d(); }
    /** toRotation: half a turn for a face the mirror flips */
    public Rotation func_185800_a(EnumFacing p0) { return this == LEFT_RIGHT && p0.func_176740_k() == EnumFacing.Axis.Z || this == FRONT_BACK && p0.func_176740_k() == EnumFacing.Axis.X ? Rotation.CLOCKWISE_180 : Rotation.NONE; }
}
