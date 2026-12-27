// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class BlockLog extends legacybridge.v1122.net.minecraft.block.BlockRotatedPillar {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176299_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("axis", BlockLog.EnumAxis.class); // vanilla 1.12.2
    public enum EnumAxis implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        X, Y, Z, NONE;
        /** fromFacingAxis */
        public static EnumAxis func_176870_a(legacybridge.v1122.net.minecraft.util.EnumFacing.Axis p0) {
            switch (p0) { case X: return X; case Y: return Y; case Z: return Z; default: return NONE; }
        }
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        public String toString() { return func_176610_l(); }
    }
    protected BlockLog() {}
}
