package legacybridge.v1122.net.minecraft.world.chunk;

import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.ClassInheritanceMultiMap;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;
import legacybridge.v1122.net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class Chunk implements legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    public int field_76635_g;
    public int field_76647_h;
    private World legacyBridgeWorld;
    public Chunk(World world, int x, int z) { legacyBridgeWorld = world; field_76635_g = x; field_76647_h = z; }
    /** getHeightValue: column x,z inside the chunk */
    public int func_76611_b(int p0, int p1) {
        return legacyBridgeWorld instanceof legacybridge.facade.world.BridgedWorld w && w.access() != null ? w.access().height((field_76635_g << 4) + (p0 & 15), (field_76647_h << 4) + (p1 & 15)) : 0;
    }
    /** generateSkylightMap: nothing to do for a primer chunk, the backend lights the real chunk */
    public void func_76603_b() {}
    /** getBlockState */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177435_g(BlockPos p0) {
        return legacyBridgeWorld.func_180495_p(p0);
    }
    public int func_177413_a(legacybridge.v1122.net.minecraft.world.EnumSkyBlock p0, BlockPos p1) {
        return legacyBridgeWorld.func_175642_b(p0, p1); // getLightFor
    }
    /** getTileEntity */
    public TileEntity func_177424_a(BlockPos p0, Chunk.EnumCreateEntityType p1) {
        return legacyBridgeWorld.func_175625_s(p0);
    }
    /** addTileEntity */
    public void func_150813_a(TileEntity te) { func_177426_a(te.func_174877_v(), te); }
    /** addTileEntity: the world keeps them. It also ticks and tells it at once, which 1.12.2 left to the world's own addTileEntity; a second one there does nothing. */
    public void func_177426_a(BlockPos pos, TileEntity te) { legacyBridgeWorld.func_175690_a(pos, te); }
    /** removeTileEntity */
    public void func_177425_e(BlockPos pos) { legacyBridgeWorld.func_175713_t(pos); }
    /** markDirty: the modern chunk is saved when its blocks change */
    public void func_76630_e() {}
    public boolean func_76601_a(boolean p0) {
        return false; // needsSaving: the modern chunk saves itself
    }
    /** getRandomWithSeed: slime chunks and the like, the same as 1.12.2 */
    public java.util.Random func_76617_a(long p0) { return new java.util.Random(legacyBridgeWorld.func_72905_C() + (long) (field_76635_g * field_76635_g * 4987142) + (long) (field_76635_g * 5947611) + (long) (field_76647_h * field_76647_h) * 4392871L + (long) (field_76647_h * 389711) ^ p0); }
    public boolean func_76621_g() { return false; }
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_177411_a(BlockPos p0, legacybridge.v1122.net.minecraft.world.biome.BiomeProvider p1) {
        return legacyBridgeWorld.func_180494_b(p0); // getBiome: the world knows each column's biome (the provider is only 1.12.2's fallback)
    }
    /** getBiomeArray: 256 biome ids (z*16+x) the generator fills in */
    public byte[] func_76605_m() { return legacyBridgeBiomes; }
    private final byte[] legacyBridgeBiomes = new byte[256];
    private ChunkPrimer legacyBridgePrimer;
    public ChunkPrimer legacyBridgePrimer() { return legacyBridgePrimer; }
    /** getWorld */
    public World func_177412_p() { return legacyBridgeWorld; }
    /** getTileEntityMap: this chunk's tile entities (a copy) */
    public java.util.Map func_177434_r() {
        java.util.Map<BlockPos, TileEntity> out = new java.util.HashMap<>();
        if (legacyBridgeWorld.field_147482_g != null)
            for (Object o : new java.util.ArrayList(legacyBridgeWorld.field_147482_g)) {
                var te = (TileEntity) o;
                var pos = te.func_174877_v();
                if (pos != null && pos.func_177958_n() >> 4 == field_76635_g && pos.func_177952_p() >> 4 == field_76647_h) out.put(pos, te);
            }
        return out;
    }
    public boolean func_177419_t() {
        return !(legacyBridgeWorld instanceof legacybridge.facade.world.BridgedWorld w) || w.access() == null || w.access().populated(field_76635_g, field_76647_h); // isTerrainPopulated
    }
    /** setModified: the modern chunk is saved when its blocks change */
    public void func_177427_f(boolean p0) {}
    protected Chunk() {}

    public enum EnumCreateEntityType {
        IMMEDIATE, QUEUED, CHECK;
    }
    /** getTopFilledSegment: the bottom of the highest 16-block section with a block in it */
    public int func_76625_h() {
        int top = 0;
        for (int x = 0; x < 16; x++) for (int z = 0; z < 16; z++) top = Math.max(top, func_76611_b(x, z) - 1);
        return top & ~15;
    }
    /** getBlockState (world coordinates, as 1.12.2) */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_186032_a(int p0, int p1, int p2) {
        return legacyBridgeWorld.func_180495_p(new BlockPos(p0, p1, p2));
    }
    /** isLoaded */
    public boolean func_177410_o() {
        return legacyBridgeWorld.func_175667_e(new BlockPos(field_76635_g << 4, 64, field_76647_h << 4));
    }
    /** getPos */
    public legacybridge.v1122.net.minecraft.util.math.ChunkPos func_76632_l() { return new legacybridge.v1122.net.minecraft.util.math.ChunkPos(field_76635_g, field_76647_h); }
    /** getEntityLists: the entities in this chunk now, by 16-block section (a copy) */
    public ClassInheritanceMultiMap[] func_177429_s() {
        var out = new ClassInheritanceMultiMap[16];
        for (int i = 0; i < 16; i++) out[i] = new ClassInheritanceMultiMap();
        double x = field_76635_g * 16, z = field_76647_h * 16;
        for (Object o : legacyBridgeWorld.func_72872_a(legacybridge.v1122.net.minecraft.entity.Entity.class, new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x, 0, z, x + 16, 256, z + 16))) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
            if (((int) Math.floor(e.field_70165_t) >> 4) == field_76635_g && ((int) Math.floor(e.field_70161_v) >> 4) == field_76647_h)
                out[Math.clamp((int) Math.floor(e.field_70163_u) >> 4, 0, 15)].add(e);
        }
        return out;
    }
    /** getHeight */
    public int func_177433_f(BlockPos p0) { return func_76611_b(p0.func_177958_n() & 15, p0.func_177952_p() & 15); }
    public Chunk(World world, ChunkPrimer primer, int x, int z) {
        this(world, x, z);
        legacyBridgePrimer = primer;
    }
    private ExtendedBlockStorage[] legacyBridgeSections;
    public boolean field_189550_d; // unloadQueued
    /** getBlockStorageArray */
    public ExtendedBlockStorage[] func_76587_i() {
        if (legacyBridgeSections == null) {
            legacyBridgeSections = new ExtendedBlockStorage[16];
            for (int i = 0; i < 16; i++) legacyBridgeSections[i] = new ExtendedBlockStorage(this, i * 16);
        }
        return legacyBridgeSections;
    }
}
