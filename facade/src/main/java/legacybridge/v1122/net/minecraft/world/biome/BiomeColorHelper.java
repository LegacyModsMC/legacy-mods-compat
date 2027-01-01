package legacybridge.v1122.net.minecraft.world.biome;

public class BiomeColorHelper {
    public static int func_180286_a(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return p0 instanceof legacybridge.facade.world.BiomeTints t ? t.grass(p1) : legacybridge.v1122.net.minecraft.world.ColorizerGrass.func_77480_a(0.7, 0.8); // getGrassColorAtPos
    }
    public static int func_180287_b(legacybridge.v1122.net.minecraft.world.IBlockAccess p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return p0 instanceof legacybridge.facade.world.BiomeTints t ? t.foliage(p1) : legacybridge.v1122.net.minecraft.world.ColorizerFoliage.func_77468_c(); // getFoliageColorAtPos
    }
    protected BiomeColorHelper() {}
}
