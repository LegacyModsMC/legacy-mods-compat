// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockTrapDoor extends legacybridge.v1122.net.minecraft.block.Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyDirection field_176284_a = legacybridge.v1122.net.minecraft.block.BlockHorizontal.field_185512_D; // vanilla 1.12.2
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176285_M = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("half", BlockTrapDoor.DoorHalf.class); // vanilla 1.12.2
    protected BlockTrapDoor() {}

    public enum DoorHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        TOP, BOTTOM;
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }
        @Override public String toString() { return func_176610_l(); }
    }
}
