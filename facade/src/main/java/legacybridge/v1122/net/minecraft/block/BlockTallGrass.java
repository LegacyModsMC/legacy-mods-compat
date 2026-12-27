// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockTallGrass extends legacybridge.v1122.net.minecraft.block.BlockBush implements legacybridge.v1122.net.minecraft.block.IGrowable, legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176497_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("type", BlockTallGrass.EnumType.class);
    protected BlockTallGrass() {}

    public enum EnumType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DEAD_BUSH, GRASS, FERN;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return switch (this) { case GRASS -> "tall_grass"; default -> name().toLowerCase(java.util.Locale.ROOT); }; }

        public String toString() { return func_176610_l(); }
    }
}
