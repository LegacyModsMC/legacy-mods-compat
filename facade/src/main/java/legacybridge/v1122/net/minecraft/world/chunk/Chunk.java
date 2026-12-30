// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.chunk;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class Chunk implements legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    public int field_76635_g;
    public int field_76647_h;
    private legacybridge.v1122.net.minecraft.world.World legacyBridgeWorld;
    public Chunk(legacybridge.v1122.net.minecraft.world.World world, int x, int z) { legacyBridgeWorld = world; field_76635_g = x; field_76647_h = z; }
    public boolean func_76600_a(int p0, int p1) {
        legacybridge.facade.Stub.hit("Chunk.func_76600_a(II)Z");
        return false;
    }
    /** getHeightValue: column x,z inside the chunk */
    public int func_76611_b(int p0, int p1) {
        return legacyBridgeWorld instanceof legacybridge.facade.world.BridgedWorld w && w.access() != null ? w.access().height((field_76635_g << 4) + (p0 & 15), (field_76647_h << 4) + (p1 & 15)) : 0;
    }
    protected void func_76590_a() {
        legacybridge.facade.Stub.hit("Chunk.func_76590_a()V");
    }
    /** generateSkylightMap: nothing to do for a primer chunk, the backend lights the real chunk */
    public void func_76603_b() {}
    public int func_177437_b(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        legacybridge.facade.Stub.hit("Chunk.func_177437_b(Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    /** getBlockState */
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177435_g(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        return legacyBridgeWorld.func_180495_p(p0);
    }
    public legacybridge.v1122.net.minecraft.block.state.IBlockState func_177436_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.block.state.IBlockState p1) {
        legacybridge.facade.Stub.hit("Chunk.func_177436_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    public int func_177413_a(legacybridge.v1122.net.minecraft.world.EnumSkyBlock p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1) {
        return legacyBridgeWorld.func_175642_b(p0, p1); // getLightFor
    }
    public void func_177431_a(legacybridge.v1122.net.minecraft.world.EnumSkyBlock p0, legacybridge.v1122.net.minecraft.util.math.BlockPos p1, int p2) {
        legacybridge.facade.Stub.hit("Chunk.func_177431_a(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;I)V");
    }
    public int func_177443_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, int p1) {
        legacybridge.facade.Stub.hit("Chunk.func_177443_a(Lnet/minecraft/util/math/BlockPos;I)I");
        return 0;
    }
    public void func_76612_a(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("Chunk.func_76612_a(Lnet/minecraft/entity/Entity;)V");
    }
    public void func_76622_b(legacybridge.v1122.net.minecraft.entity.Entity p0) {
        legacybridge.facade.Stub.hit("Chunk.func_76622_b(Lnet/minecraft/entity/Entity;)V");
    }
    public void func_76608_a(legacybridge.v1122.net.minecraft.entity.Entity p0, int p1) {
        legacybridge.facade.Stub.hit("Chunk.func_76608_a(Lnet/minecraft/entity/Entity;I)V");
    }
    public boolean func_177444_d(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) {
        legacybridge.facade.Stub.hit("Chunk.func_177444_d(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    /** getTileEntity */
    public legacybridge.v1122.net.minecraft.tileentity.TileEntity func_177424_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.world.chunk.Chunk.EnumCreateEntityType p1) {
        return legacyBridgeWorld.func_175625_s(p0);
    }
    /** addTileEntity */
    public void func_150813_a(legacybridge.v1122.net.minecraft.tileentity.TileEntity te) { func_177426_a(te.func_174877_v(), te); }
    /** addTileEntity: the world keeps them. It also ticks and tells it at once, which 1.12.2 left to the world's own addTileEntity; a second one there does nothing. */
    public void func_177426_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.tileentity.TileEntity te) { legacyBridgeWorld.func_175690_a(pos, te); }
    /** removeTileEntity */
    public void func_177425_e(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { legacyBridgeWorld.func_175713_t(pos); }
    public void func_76631_c() {
        legacybridge.facade.Stub.hit("Chunk.func_76631_c()V");
    }
    public void func_76623_d() {
        legacybridge.facade.Stub.hit("Chunk.func_76623_d()V");
    }
    /** markDirty: the modern chunk is saved when its blocks change */
    public void func_76630_e() {}
    public void func_177414_a(legacybridge.v1122.net.minecraft.entity.Entity p0, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB p1, java.util.List p2, com.google.common.base.Predicate p3) {
        legacybridge.facade.Stub.hit("Chunk.func_177414_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lcom/google/common/base/Predicate;)V");
    }
    public void func_177430_a(java.lang.Class p0, legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB p1, java.util.List p2, com.google.common.base.Predicate p3) {
        legacybridge.facade.Stub.hit("Chunk.func_177430_a(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;Ljava/util/List;Lcom/google/common/base/Predicate;)V");
    }
    public boolean func_76601_a(boolean p0) {
        return false; // needsSaving: the modern chunk saves itself
    }
    /** getRandomWithSeed: slime chunks and the like, the same as 1.12.2 */
    public java.util.Random func_76617_a(long p0) { return new java.util.Random(legacyBridgeWorld.func_72905_C() + (long) (field_76635_g * field_76635_g * 4987142) + (long) (field_76635_g * 5947611) + (long) (field_76647_h * field_76647_h) * 4392871L + (long) (field_76647_h * 389711) ^ p0); }
    public boolean func_76621_g() { return false; }
    public void func_186030_a(legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider p0, legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator p1) {
        legacybridge.facade.Stub.hit("Chunk.func_186030_a(Lnet/minecraft/world/chunk/IChunkProvider;Lnet/minecraft/world/gen/IChunkGenerator;)V");
    }
    public boolean func_76606_c(int p0, int p1) {
        legacybridge.facade.Stub.hit("Chunk.func_76606_c(II)Z");
        return false;
    }
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_177411_a(legacybridge.v1122.net.minecraft.util.math.BlockPos p0, legacybridge.v1122.net.minecraft.world.biome.BiomeProvider p1) {
        return legacyBridgeWorld.func_180494_b(p0); // getBiome: the world knows each column's biome (the provider is only 1.12.2's fallback)
    }
    /** getBiomeArray: 256 biome ids (z*16+x) the generator fills in */
    public byte[] func_76605_m() { return legacyBridgeBiomes; }
    private final byte[] legacyBridgeBiomes = new byte[256];
    private ChunkPrimer legacyBridgePrimer;
    public ChunkPrimer legacyBridgePrimer() { return legacyBridgePrimer; }
    /** getWorld */
    public legacybridge.v1122.net.minecraft.world.World func_177412_p() { return legacyBridgeWorld; }
    /** getTileEntityMap: this chunk's tile entities (a copy) */
    public java.util.Map func_177434_r() {
        java.util.Map<legacybridge.v1122.net.minecraft.util.math.BlockPos, legacybridge.v1122.net.minecraft.tileentity.TileEntity> out = new java.util.HashMap<>();
        if (legacyBridgeWorld.field_147482_g != null)
            for (Object o : new java.util.ArrayList(legacyBridgeWorld.field_147482_g)) {
                var te = (legacybridge.v1122.net.minecraft.tileentity.TileEntity) o;
                var pos = te.func_174877_v();
                if (pos != null && pos.func_177958_n() >> 4 == field_76635_g && pos.func_177952_p() >> 4 == field_76647_h) out.put(pos, te);
            }
        return out;
    }
    public boolean func_177419_t() {
        return true; // isTerrainPopulated: legacy code only sees finished chunks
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
        return legacyBridgeWorld.func_180495_p(new legacybridge.v1122.net.minecraft.util.math.BlockPos(p0, p1, p2));
    }
    /** isLoaded */
    public boolean func_177410_o() {
        return legacyBridgeWorld.func_175667_e(new legacybridge.v1122.net.minecraft.util.math.BlockPos(field_76635_g << 4, 64, field_76647_h << 4));
    }
    // ---- added by tools/stubgen --merge
    /** getPos */
    public legacybridge.v1122.net.minecraft.util.math.ChunkPos func_76632_l() { return new legacybridge.v1122.net.minecraft.util.math.ChunkPos(field_76635_g, field_76647_h); }
    public void func_76616_a(byte[] p0) {
        legacybridge.facade.Stub.hit("Chunk.func_76616_a([B)V");
    }
    // ---- added by tools/stubgen --merge
    /** getEntityLists: the entities in this chunk now, by 16-block section (a copy) */
    public legacybridge.v1122.net.minecraft.util.ClassInheritanceMultiMap[] func_177429_s() {
        var out = new legacybridge.v1122.net.minecraft.util.ClassInheritanceMultiMap[16];
        for (int i = 0; i < 16; i++) out[i] = new legacybridge.v1122.net.minecraft.util.ClassInheritanceMultiMap();
        double x = field_76635_g * 16, z = field_76647_h * 16;
        for (Object o : legacyBridgeWorld.func_72872_a(legacybridge.v1122.net.minecraft.entity.Entity.class, new legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB(x, 0, z, x + 16, 256, z + 16))) {
            var e = (legacybridge.v1122.net.minecraft.entity.Entity) o;
            if (((int) Math.floor(e.field_70165_t) >> 4) == field_76635_g && ((int) Math.floor(e.field_70161_v) >> 4) == field_76647_h)
                out[Math.clamp((int) Math.floor(e.field_70163_u) >> 4, 0, 15)].add(e);
        }
        return out;
    }
    /** getHeight */
    public int func_177433_f(legacybridge.v1122.net.minecraft.util.math.BlockPos p0) { return func_76611_b(p0.func_177958_n() & 15, p0.func_177952_p() & 15); }
    // ---- added by tools/stubgen --merge
    public Chunk(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer, int x, int z) {
        this(world, x, z);
        legacyBridgePrimer = primer;
    }
    // ---- added by tools/stubgen --merge
    private legacybridge.v1122.net.minecraft.world.chunk.storage.ExtendedBlockStorage[] legacyBridgeSections;
    public boolean field_189550_d; // unloadQueued
    /** getBlockStorageArray */
    public legacybridge.v1122.net.minecraft.world.chunk.storage.ExtendedBlockStorage[] func_76587_i() {
        if (legacyBridgeSections == null) {
            legacyBridgeSections = new legacybridge.v1122.net.minecraft.world.chunk.storage.ExtendedBlockStorage[16];
            for (int i = 0; i < 16; i++) legacyBridgeSections[i] = new legacybridge.v1122.net.minecraft.world.chunk.storage.ExtendedBlockStorage(this, i * 16);
        }
        return legacyBridgeSections;
    }
    // ---- added by tools/stubgen --merge
    public void func_177446_d(boolean p0) {
        legacybridge.facade.Stub.hit("Chunk.func_177446_d(Z)V");
    }
}
