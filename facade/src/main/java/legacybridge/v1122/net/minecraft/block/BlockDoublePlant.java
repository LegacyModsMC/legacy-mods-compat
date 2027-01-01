package legacybridge.v1122.net.minecraft.block;

import legacybridge.v1122.net.minecraft.block.properties.PropertyEnum;

public class BlockDoublePlant extends BlockBush implements IGrowable, legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final PropertyEnum field_176493_a = PropertyEnum.func_177709_a("variant", BlockDoublePlant.EnumPlantType.class);
    public static final PropertyEnum field_176492_b = PropertyEnum.func_177709_a("half", BlockDoublePlant.EnumBlockHalf.class);
    public BlockDoublePlant() {}

    public enum EnumBlockHalf implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        UPPER, LOWER;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        public String func_176610_l() { return name().toLowerCase(java.util.Locale.ROOT); }

        public String toString() { return func_176610_l(); }
    }

    public enum EnumPlantType implements legacybridge.v1122.net.minecraft.util.IStringSerializable {
        SUNFLOWER, SYRINGA, GRASS, FERN, ROSE, PAEONIA;

        /** getName: the 1.12.2 serialized name (checked against the 1.12.2 reference jar) */

        /** getMeta */
        public int func_176936_a() { return ordinal(); }
        public String func_176610_l() { return switch (this) { case GRASS -> "double_grass"; case FERN -> "double_fern"; case ROSE -> "double_rose"; default -> name().toLowerCase(java.util.Locale.ROOT); }; }

        public String toString() { return func_176610_l(); }
    }
}
