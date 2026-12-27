// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockStone extends legacybridge.v1122.net.minecraft.block.Block {
    public static legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176247_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("variant", BlockStone.EnumType.class); // vanilla 1.12.2
    protected BlockStone() {}

    public enum EnumType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        STONE("stone"), GRANITE("granite"), GRANITE_SMOOTH("smooth_granite"), DIORITE("diorite"), DIORITE_SMOOTH("smooth_diorite"), ANDESITE("andesite"), ANDESITE_SMOOTH("smooth_andesite");
        private final String name;
        EnumType(String name) { this.name = name; }
        /** getName (1.12.2's serialized names) */
        public String func_176610_l() { return name; }
        public String toString() { return name; }
    }
}
