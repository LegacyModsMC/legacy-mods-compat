// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.block;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BlockDoublePlant extends legacybridge.v1122.net.minecraft.block.BlockBush implements legacybridge.v1122.net.minecraft.block.IGrowable, legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176493_a = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("variant", BlockDoublePlant.EnumPlantType.class);
    public static final legacybridge.v1122.net.minecraft.block.properties.PropertyEnum field_176492_b = legacybridge.v1122.net.minecraft.block.properties.PropertyEnum.func_177709_a("half", BlockDoublePlant.EnumBlockHalf.class);
    protected BlockDoublePlant() {}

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
    // ---- added by tools/stubgen --merge
    public void func_176491_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, legacybridge.v1122.net.minecraft.block.BlockDoublePlant.EnumPlantType p2, int p3) {
        legacybridge.facade.Stub.hit("BlockDoublePlant.func_176491_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockDoublePlant$EnumPlantType;I)V");
    }
}
