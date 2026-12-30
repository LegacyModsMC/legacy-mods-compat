package legacybridge.v1122.net.minecraft.tileentity;

/** 1.12.2's block on the move. shortcut: today's moving block isn't shown as one, so mods never meet it. */
public class TileEntityPiston extends TileEntity {
    private legacybridge.v1122.net.minecraft.block.state.IBlockState moved = legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
    /** getPistonState */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_174927_b() { return moved; }
    /** isExtending */
    public boolean func_145868_b() { return false; }
    /** getFacing */
    public legacybridge.v1122.net.minecraft.util.EnumFacing func_174930_e() { return legacybridge.v1122.net.minecraft.util.EnumFacing.DOWN; }
}
