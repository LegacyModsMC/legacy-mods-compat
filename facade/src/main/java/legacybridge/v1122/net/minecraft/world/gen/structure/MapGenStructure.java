package legacybridge.v1122.net.minecraft.world.gen.structure;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class MapGenStructure extends legacybridge.v1122.net.minecraft.world.gen.MapGenBase {
    // shortcut: structure starts are not saved, a restart may regenerate a start; save them when a mod needs it.
    protected final java.util.Map<Long, legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart> field_75053_d = new java.util.LinkedHashMap<>();
    public MapGenStructure() {}
    /** getStructureName */
    public java.lang.String func_143025_a() { return getClass().getSimpleName(); }
    /** recursiveGenerate: decide (once per chunk) whether a structure starts here */
    protected void func_180701_a(legacybridge.v1122.net.minecraft.world.World world, int cx, int cz, int ox, int oz, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer) {
        field_75039_c = world;
        long key = legacybridge.v1122.net.minecraft.util.math.ChunkPos.func_77272_a(cx, cz);
        if (field_75053_d.containsKey(key)) return;
        field_75038_b.nextInt();
        if (func_75047_a(cx, cz)) {
            legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart s = func_75049_b(cx, cz);
            if (s != null) field_75053_d.put(key, s);
        }
    }
    /** generateStructure: builds the parts of every start that touch this chunk; true if any did */
    public boolean func_175794_a(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) {
        field_75039_c = world;
        // starts are created by func_186125_a during chunk generation (as 1.12.2), so only the existing ones are built here
        int x0 = pos.field_77276_a << 4, z0 = pos.field_77275_b << 4;
        legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box = new legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox(x0, 0, z0, x0 + 15, 255, z0 + 15);
        boolean any = false;
        for (legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart s : new java.util.ArrayList<>(field_75053_d.values()))
            if (s.func_75069_d() && s.func_175788_a(pos) && s.func_75071_a().func_78885_a(x0, z0, x0 + 15, z0 + 15)) {
                s.func_75068_a(world, rand, box);
                s.func_175787_b(pos);
                any = true;
            }
        return any;
    }
    /** isInsideStructure */
    public boolean func_175795_b(legacybridge.v1122.net.minecraft.util.math.BlockPos p) {
        for (legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart s : field_75053_d.values())
            if (s.func_75069_d() && s.func_75071_a().func_175898_b(p))
                for (Object o : s.field_75075_a) if (((legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent) o).field_74887_e.func_175898_b(p)) return true;
        return false;
    }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_180706_b(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos from, boolean findUnexplored) { return null; }
    /** canSpawnStructureAtCoords */
    protected boolean func_75047_a(int cx, int cz) { return false; }
    /** getStructureStart */
    protected legacybridge.v1122.net.minecraft.world.gen.structure.StructureStart func_75049_b(int cx, int cz) { return null; }
    // ---- added by tools/stubgen --merge
    public boolean func_175796_a(legacybridge.v1122.net.minecraft.world.World p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        legacybridge.facade.Stub.hit("MapGenStructure.func_175796_a(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
}
