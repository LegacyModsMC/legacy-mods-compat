package legacybridge.v1122.net.minecraft.world.gen.structure;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class StructureComponent {
    public legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox field_74887_e;
    protected legacybridge.v1122.net.minecraft.util.EnumFacing field_74885_f;
    public StructureComponent() {}
    protected void func_143012_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    protected void func_143011_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag, legacybridge.v1122.net.minecraft.world.gen.structure.template.TemplateManager tm) {}
    /** addComponentParts */
    public boolean func_74875_a(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box) { return false; }
    /** getXWithOffset: component-local x,z to world x, rotated by the facing */
    protected int func_74865_a(int x, int z) {
        if (field_74885_f == null) return x;
        switch (field_74885_f) {
            case SOUTH: case NORTH: return field_74887_e.field_78897_a + x;
            case WEST: return field_74887_e.field_78893_d - z;
            case EAST: return field_74887_e.field_78897_a + z;
            default: return x;
        }
    }
    /** getYWithOffset */
    protected int func_74862_a(int y) { return field_74885_f == null ? y : y + field_74887_e.field_78895_b; }
    /** getZWithOffset */
    protected int func_74873_b(int x, int z) {
        if (field_74885_f == null) return z;
        switch (field_74885_f) {
            case NORTH: return field_74887_e.field_78892_f - z;
            case SOUTH: return field_74887_e.field_78896_c + z;
            case WEST: case EAST: return field_74887_e.field_78896_c + x;
            default: return z;
        }
    }
    /** setBlockState: only inside the box being generated */
    protected void func_175811_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, int x, int y, int z, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box) {
        legacybridge.v1122.net.minecraft.util.math.BlockPos p = new legacybridge.v1122.net.minecraft.util.math.BlockPos(func_74865_a(x, z), func_74862_a(y), func_74873_b(x, z));
        if (box.func_175898_b(p)) world.func_180501_a(p, state, 2);
    }
    /** getBlockStateFromPos: air outside the box */
    protected legacybridge.v1122.net.minecraft.block.state.IBlockState func_175807_a(legacybridge.v1122.net.minecraft.world.World world, int x, int y, int z, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box) {
        legacybridge.v1122.net.minecraft.util.math.BlockPos p = new legacybridge.v1122.net.minecraft.util.math.BlockPos(func_74865_a(x, z), func_74862_a(y), func_74873_b(x, z));
        return box.func_175898_b(p) ? world.func_180495_p(p) : legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P();
    }
    /** offset */
    public void func_181138_a(int x, int y, int z) { if (field_74887_e != null) field_74887_e.func_78886_a(x, y, z); }
    /** setCoordBaseMode */
    public void func_186164_a(legacybridge.v1122.net.minecraft.util.EnumFacing f) { field_74885_f = f; }
}
