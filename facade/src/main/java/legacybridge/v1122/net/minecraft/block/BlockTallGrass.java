package legacybridge.v1122.net.minecraft.block;

public class BlockTallGrass extends BlockBush implements IGrowable, legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176497_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("type", BlockTallGrass.EnumType.class);
    protected BlockTallGrass() {}

    public enum EnumType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        DEAD_BUSH, GRASS, FERN;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return switch (this) { case GRASS -> "tall_grass"; default -> name().toLowerCase(java.util.Locale.ROOT); }; }

        public String toString() { return func_176610_l(); }
    }
}
