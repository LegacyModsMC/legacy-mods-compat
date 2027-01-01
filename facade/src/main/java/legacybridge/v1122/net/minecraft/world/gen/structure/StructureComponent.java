package legacybridge.v1122.net.minecraft.world.gen.structure;

import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public abstract class StructureComponent {
    public StructureBoundingBox field_74887_e;
    protected EnumFacing field_74885_f;
    public StructureComponent() {}
    protected void func_143012_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    protected void func_143011_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag, legacybridge.v1122.net.minecraft.world.gen.structure.template.TemplateManager tm) {}
    /** addComponentParts */
    public boolean func_74875_a(World world, java.util.Random rand, StructureBoundingBox box) { return false; }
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
    protected void func_175811_a(World world, IBlockState state, int x, int y, int z, StructureBoundingBox box) {
        BlockPos p = new BlockPos(func_74865_a(x, z), func_74862_a(y), func_74873_b(x, z));
        if (box.func_175898_b(p)) world.func_180501_a(p, state, 2);
    }
    /** getBlockStateFromPos: air outside the box */
    protected IBlockState func_175807_a(World world, int x, int y, int z, StructureBoundingBox box) {
        BlockPos p = new BlockPos(func_74865_a(x, z), func_74862_a(y), func_74873_b(x, z));
        return box.func_175898_b(p) ? world.func_180495_p(p) : Blocks.field_150350_a.func_176223_P();
    }
    /** offset */
    public void func_181138_a(int x, int y, int z) { if (field_74887_e != null) field_74887_e.func_78886_a(x, y, z); }
    /** setCoordBaseMode */
    public void func_186164_a(EnumFacing f) { field_74885_f = f; }
    /** StructureComponent(type): only 1.12.2's structure saving read the type */
    protected StructureComponent(int p0) {}
    /** replaceAirAndLiquidDownwards: foundations down to the first solid block */
    protected void func_175808_b(World world, IBlockState state, int x, int y, int z, StructureBoundingBox box) {
        int wx = func_74865_a(x, z), wy = func_74862_a(y), wz = func_74873_b(x, z);
        if (!box.func_175898_b(new BlockPos(wx, wy, wz))) return;
        for (; wy > 1; wy--) {
            var p = new BlockPos(wx, wy, wz);
            var there = world.func_180495_p(p);
            if (there.func_177230_c() != Blocks.field_150350_a && !there.func_185904_a().func_76224_d()) return;
            world.func_180501_a(p, state, 2);
        }
    }
    /** generateChest: inside the box being generated, a chest with that loot. shortcut: not turned to face away from a wall */
    protected boolean func_186167_a(World p0, StructureBoundingBox p1, java.util.Random p2, int p3, int p4, int p5, legacybridge.v1122.net.minecraft.util.ResourceLocation p6) {
        BlockPos p = new BlockPos(func_74865_a(p3, p5), func_74862_a(p4), func_74873_b(p3, p5));
        legacybridge.v1122.net.minecraft.block.Block chest = Blocks.field_150486_ae;
        if (!p1.func_175898_b(p) || p0.func_180495_p(p).func_177230_c() == chest) return false;
        p0.func_180501_a(p, chest.func_176223_P(), 2);
        if (p0.func_175625_s(p) instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntityChest te) te.func_189404_a(p6, p2.nextLong());
        return true;
    }
    public EnumFacing func_186165_e() { return field_74885_f; }
}
