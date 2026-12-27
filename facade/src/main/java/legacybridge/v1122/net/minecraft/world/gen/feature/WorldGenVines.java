package legacybridge.v1122.net.minecraft.world.gen.feature;

/** Vines from the given height up, on whatever they can hang from, wandering a little sideways. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenVines extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator {
    public WorldGenVines() { super(false); }
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random r, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        for (; pos.func_177956_o() < 128; pos = pos.func_177984_a()) {
            if (!world.func_175623_d(pos)) { pos = pos.func_177982_a(r.nextInt(4) - r.nextInt(4), 0, r.nextInt(4) - r.nextInt(4)); continue; }
            for (var side : legacybridge.v1122.net.minecraft.util.EnumFacing.field_176754_o) // HORIZONTALS
                if (legacybridge.v1122.net.minecraft.init.Blocks.field_150395_bd.func_176198_a(world, pos, side)) { // vine: canPlaceBlockOnSide
                    func_175903_a(world, pos, legacybridge.v1122.net.minecraft.init.Blocks.field_150395_bd.getStateForPlacement(world, pos, side, 0.5F, 0.5F, 0.5F, 0, null, legacybridge.v1122.net.minecraft.util.EnumHand.MAIN_HAND));
                    break;
                }
        }
        return true;
    }
}
