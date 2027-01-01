// Started as a GENERATED STUB (tools/stubgen); constructor hand-implemented. Other members are stubs.
package legacybridge.v1122.net.minecraft.block;

import java.util.Random;
import legacybridge.v1122.net.minecraft.block.properties.PropertyBool;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;

public abstract class BlockLeaves extends Block implements legacybridge.v1122.net.minecraftforge.common.IShearable {
    public static final PropertyBool field_176237_a = PropertyBool.func_177716_a("decayable");
    public static final PropertyBool field_176236_b = PropertyBool.func_177716_a("check_decay");
    /** 1.12.2: LEAVES material, ticks randomly, hardness 0.2, light opacity 1, plant sounds */
    public BlockLeaves() {
        super(legacybridge.v1122.net.minecraft.block.material.Material.field_151584_j);
        func_149675_a(true);
        func_149711_c(0.2F);
        func_149713_g(1);
        func_149672_a(SoundType.field_185850_c);
    }
    /** getItemDropped: a sapling, as 1.12.2 */
    public legacybridge.v1122.net.minecraft.item.Item func_180660_a(IBlockState state, Random rand, int fortune) {
        return legacybridge.v1122.net.minecraft.item.Item.func_150898_a(legacybridge.v1122.net.minecraft.init.Blocks.field_150345_g);
    }
    /** isOpaqueCube: no (fancy leaves), so the faces behind show */
    public boolean func_149662_c(IBlockState p0) { return false; }
    /** quantityDropped: a sapling 1 time in 20, as 1.12.2 */
    @Override public int func_149745_a(Random rand) { return rand.nextInt(20) == 0 ? 1 : 0; }
    { func_149675_a(true); } // setTickRandomly, as 1.12.2's BlockLeaves

    /**
     * updateTick: decayable leaves with no wood within 4 blocks drop their items and go. shortcut: checks on
     * every random tick (1.12.2 only checked after a log or leaf nearby was broken: CHECK_DECAY isn't set here).
     */
    @Override public void func_180650_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, IBlockState state, Random rand) {
        if (world.field_72995_K) return;
        try { if (!(Boolean) state.func_177229_b(field_176237_a)) return; } catch (RuntimeException e) { return; } // DECAYABLE
        for (int x = -4; x <= 4; x++) for (int y = -4; y <= 4; y++) for (int z = -4; z <= 4; z++) {
            var p = pos.func_177982_a(x, y, z);
            var s = world.func_180495_p(p);
            if (s.func_177230_c().canSustainLeaves(s, world, p)) return;
        }
        func_176226_b(world, pos, state, 0);
        world.func_175698_g(pos);
    }
    public boolean field_185686_c;
}
