// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockDirt extends legacybridge.v1122.net.minecraft.block.Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176386_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("variant", BlockDirt.DirtType.class);
    protected BlockDirt() {}

    public enum DirtType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DIRT, COARSE_DIRT, PODZOL;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }
}
