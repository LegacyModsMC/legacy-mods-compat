package legacybridge.v1122.net.minecraft.block;

public class BlockPlanks extends Block {
    public BlockPlanks() {}

    public enum EnumType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        OAK, SPRUCE, BIRCH, JUNGLE, ACACIA, DARK_OAK;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        /** getMetadata */
        public int func_176839_a() { return ordinal(); }
        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }
}
