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
    // ---- added by tools/stubgen --merge
    /** StructureComponent(type): only 1.12.2's structure saving read the type */
    protected StructureComponent(int p0) {}
    public static legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent func_74883_a(java.util.List p0, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p1) {
        legacybridge.facade.Stub.hit("StructureComponent.func_74883_a(Ljava/util/List;Lnet/minecraft/world/gen/structure/StructureBoundingBox;)Lnet/minecraft/world/gen/structure/StructureComponent;");
        return null;
    }
    protected void func_175804_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p1, int p2, int p3, int p4, int p5, int p6, int p7, legacybridge.v1122.net.minecraft.block.state.IBlockState p8, legacybridge.v1122.net.minecraft.block.state.IBlockState p9, boolean p10) {
        legacybridge.facade.Stub.hit("StructureComponent.func_175804_a(Lnet/minecraft/world/World;Lnet/minecraft/world/gen/structure/StructureBoundingBox;IIIIIILnet/minecraft/block/state/IBlockState;Lnet/minecraft/block/state/IBlockState;Z)V");
    }
    protected void func_74871_b(legacybridge.v1122.net.minecraft.world.World p0, int p1, int p2, int p3, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p4) {
        legacybridge.facade.Stub.hit("StructureComponent.func_74871_b(Lnet/minecraft/world/World;IIILnet/minecraft/world/gen/structure/StructureBoundingBox;)V");
    }
    /** replaceAirAndLiquidDownwards: foundations down to the first solid block */
    protected void func_175808_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.block.state.IBlockState state, int x, int y, int z, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box) {
        int wx = func_74865_a(x, z), wy = func_74862_a(y), wz = func_74873_b(x, z);
        if (!box.func_175898_b(new legacybridge.v1122.net.minecraft.util.math.BlockPos(wx, wy, wz))) return;
        for (; wy > 1; wy--) {
            var p = new legacybridge.v1122.net.minecraft.util.math.BlockPos(wx, wy, wz);
            var there = world.func_180495_p(p);
            if (there.func_177230_c() != legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a && !there.func_185904_a().func_76224_d()) return;
            world.func_180501_a(p, state, 2);
        }
    }
    /** generateChest: inside the box being generated, a chest with that loot. shortcut: not turned to face away from a wall */
    protected boolean func_186167_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p1, java.util.Random p2, int p3, int p4, int p5, legacybridge.v1122.net.minecraft.util.ResourceLocation p6) {
        legacybridge.v1122.net.minecraft.util.math.BlockPos p = new legacybridge.v1122.net.minecraft.util.math.BlockPos(func_74865_a(p3, p5), func_74862_a(p4), func_74873_b(p3, p5));
        legacybridge.v1122.net.minecraft.block.Block chest = legacybridge.v1122.net.minecraft.init.Blocks.field_150486_ae;
        if (!p1.func_175898_b(p) || p0.func_180495_p(p).func_177230_c() == chest) return false;
        p0.func_180501_a(p, chest.func_176223_P(), 2);
        if (p0.func_175625_s(p) instanceof legacybridge.v1122.net.minecraft.tileentity.TileEntityChest te) te.func_189404_a(p6, p2.nextLong());
        return true;
    }
    protected void func_189915_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p1, java.util.Random p2, int p3, int p4, int p5, legacybridge.v1122.net.minecraft.util.EnumFacing p6, legacybridge.v1122.net.minecraft.block.BlockDoor p7) {
        legacybridge.facade.Stub.hit("StructureComponent.func_189915_a(Lnet/minecraft/world/World;Lnet/minecraft/world/gen/structure/StructureBoundingBox;Ljava/util/Random;IIILnet/minecraft/util/EnumFacing;Lnet/minecraft/block/BlockDoor;)V");
    }
    public legacybridge.v1122.net.minecraft.util.EnumFacing func_186165_e() { return field_74885_f; }
}
