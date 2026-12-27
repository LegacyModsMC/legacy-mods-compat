// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockPlanks extends legacybridge.v1122.net.minecraft.block.Block {
    protected BlockPlanks() {}

    public enum EnumType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        /** getMetadata */
        public int func_176839_a() { return ordinal(); }
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }
}
