package legacybridge.v1122.net.minecraft.block;

public class BlockDirt extends Block {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176386_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("variant", BlockDirt.DirtType.class);
    protected BlockDirt() {}

    public enum DirtType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DIRT, COARSE_DIRT, PODZOL;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }
}
