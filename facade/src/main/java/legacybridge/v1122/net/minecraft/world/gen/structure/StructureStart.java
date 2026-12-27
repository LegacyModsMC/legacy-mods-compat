package legacybridge.v1122.net.minecraft.world.gen.structure;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class StructureStart {
    public java.util.List field_75075_a = new java.util.LinkedList();
    protected legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox field_75074_b;
    private int chunkX, chunkZ;
    public StructureStart() {}
    public StructureStart(int cx, int cz) { chunkX = cx; chunkZ = cz; }
    /** generateStructure: each component touching the box builds its part; one that reports failure is dropped */
    public void func_75068_a(legacybridge.v1122.net.minecraft.world.World world, java.util.Random rand, legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox box) {
        java.util.Iterator it = field_75075_a.iterator();
        while (it.hasNext()) {
            legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent c = (legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent) it.next();
            if (c.field_74887_e.func_78884_a(box) && !c.func_74875_a(world, rand, box)) it.remove();
        }
    }
    /** updateBoundingBox: the box around all components */
    protected void func_75072_c() {
        field_75074_b = null;
        for (Object o : field_75075_a) {
            legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox b = ((legacybridge.v1122.net.minecraft.world.gen.structure.StructureComponent) o).field_74887_e;
            if (field_75074_b == null) field_75074_b = new legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox(b.field_78897_a, b.field_78895_b, b.field_78896_c, b.field_78893_d, b.field_78894_e, b.field_78892_f);
            else field_75074_b.func_78888_b(b);
        }
    }
    /** getBoundingBox */
    public legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox func_75071_a() { return field_75074_b; }
    /** getComponents */
    public java.util.List func_186161_c() { return field_75075_a; }
    /** isSizeableStructure */
    public boolean func_75069_d() { return true; }
    // shortcut: NBT save/load of starts is not implemented (see MapGenStructure); subclasses' overrides are called by nobody yet.
    public void func_143022_a(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    public void func_143017_b(legacybridge.v1122.net.minecraft.nbt.NBTTagCompound tag) {}
    /** isValidForPostProcess */
    public boolean func_175788_a(legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) { return true; }
    /** notifyPostProcessAt */
    public void func_175787_b(legacybridge.v1122.net.minecraft.util.math.ChunkPos pos) {}
    public int func_143019_e() { return chunkX; }
    public int func_143018_f() { return chunkZ; }
}
