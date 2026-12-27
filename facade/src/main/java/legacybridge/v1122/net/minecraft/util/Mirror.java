// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.util;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public enum Mirror {
    NONE, LEFT_RIGHT, FRONT_BACK;
    /** mirror */
    public legacybridge.v1122.net.minecraft.util.EnumFacing func_185803_b(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { return func_185800_a(p0) == Rotation.NONE ? p0 : p0.func_176734_d(); }
    /** toRotation: half a turn for a face the mirror flips */
    public legacybridge.v1122.net.minecraft.util.Rotation func_185800_a(legacybridge.v1122.net.minecraft.util.EnumFacing p0) { return this == LEFT_RIGHT && p0.func_176740_k() == EnumFacing.Axis.Z || this == FRONT_BACK && p0.func_176740_k() == EnumFacing.Axis.X ? Rotation.CLOCKWISE_180 : Rotation.NONE; }
}
