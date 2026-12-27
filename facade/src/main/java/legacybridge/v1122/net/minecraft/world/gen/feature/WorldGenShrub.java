package legacybridge.v1122.net.minecraft.world.gen.feature;

/** The jungle floor's bush: one log on earth inside a small dome of leaves. */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldGenShrub extends legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenTrees {
    private final legacybridge.v1122.net.minecraft.block.state.IBlockState wood, leaves;
    public WorldGenShrub(legacybridge.v1122.net.minecraft.block.state.IBlockState wood, legacybridge.v1122.net.minecraft.block.state.IBlockState leaves) { super(false); this.wood = wood; this.leaves = leaves; }
    @Override public boolean func_180709_b(legacybridge.v1122.net.minecraft.world.World world, java.util.Random r, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        while (pos.func_177956_o() > 0 && (world.func_175623_d(pos) || world.func_180495_p(pos).func_177230_c().isLeaves(world.func_180495_p(pos), world, pos))) pos = pos.func_177977_b();
        var ground = world.func_180495_p(pos).func_177230_c();
        if (ground != legacybridge.v1122.net.minecraft.init.Blocks.field_150349_c && ground != legacybridge.v1122.net.minecraft.init.Blocks.field_150346_d) return true;
        pos = pos.func_177984_a();
        func_175903_a(world, pos, wood);
        for (int up = 0; up <= 2; up++) for (int reach = 2 - up, x = -reach; x <= reach; x++) for (int z = -reach; z <= reach; z++) {
            if (reach > 0 && Math.abs(x) == reach && Math.abs(z) == reach && r.nextInt(2) == 0) continue; // ragged corners
            var at = pos.func_177982_a(x, up, z);
            if (!world.func_180495_p(at).func_185913_b()) func_175903_a(world, at, leaves);
        }
        return true;
    }
}
