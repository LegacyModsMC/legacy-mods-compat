package legacybridge.v1122.net.minecraft.world;

import com.google.common.base.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import legacybridge.facade.Stub;
import legacybridge.facade.world.BridgedWorld;
import legacybridge.v1122.net.minecraft.block.Block;
import legacybridge.v1122.net.minecraft.block.material.Material;
import legacybridge.v1122.net.minecraft.block.state.IBlockState;
import legacybridge.v1122.net.minecraft.entity.Entity;
import legacybridge.v1122.net.minecraft.entity.player.EntityPlayer;
import legacybridge.v1122.net.minecraft.profiler.Profiler;
import legacybridge.v1122.net.minecraft.tileentity.TileEntity;
import legacybridge.v1122.net.minecraft.util.EnumFacing;
import legacybridge.v1122.net.minecraft.util.SoundCategory;
import legacybridge.v1122.net.minecraft.util.SoundEvent;
import legacybridge.v1122.net.minecraft.util.math.AxisAlignedBB;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.util.math.RayTraceResult;
import legacybridge.v1122.net.minecraft.util.math.Vec3d;
import legacybridge.v1122.net.minecraft.world.chunk.Chunk;
import legacybridge.v1122.net.minecraft.world.storage.ISaveHandler;
import legacybridge.v1122.net.minecraft.world.storage.MapStorage;
import legacybridge.v1122.net.minecraft.world.storage.WorldInfo;
import legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager;

public abstract class World implements IBlockAccess, legacybridge.v1122.net.minecraftforge.common.capabilities.ICapabilityProvider {
    public List field_72996_f;
    public List field_147482_g;
    public List field_175730_i;
    public List field_73010_i;
    public Random field_73012_v;
    public WorldProvider field_73011_w;
    public LootTableManager field_184151_B;
    /** profiler: off, as in normal play (BuildCraft's pump reads it) */
    public Profiler field_72984_F = new Profiler();
    public boolean field_72995_K;
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_180494_b(BlockPos p0) {
        Stub.hit("World.func_180494_b(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/biome/Biome;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.world.biome.BiomeProvider func_72959_q() {
        Stub.hit("World.func_72959_q()Lnet/minecraft/world/biome/BiomeProvider;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.server.MinecraftServer func_73046_m() {
        Stub.hit("World.func_73046_m()Lnet/minecraft/server/MinecraftServer;");
        return null;
    }
    public boolean func_175623_d(BlockPos p0) {
        Stub.hit("World.func_175623_d(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    public boolean func_175667_e(BlockPos p0) {
        Stub.hit("World.func_175667_e(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    public boolean func_175668_a(BlockPos p0, boolean p1) {
        Stub.hit("World.func_175668_a(Lnet/minecraft/util/math/BlockPos;Z)Z");
        return false;
    }
    /** isAreaLoaded(center, radius), as 1.12.2 */
    public boolean func_175697_a(BlockPos p0, int p1) {
        return func_175707_a(new BlockPos(p0.func_177958_n() - p1, p0.func_177956_o() - p1, p0.func_177952_p() - p1),
                new BlockPos(p0.func_177958_n() + p1, p0.func_177956_o() + p1, p0.func_177952_p() + p1));
    }
    public Chunk func_175726_f(BlockPos p0) {
        Stub.hit("World.func_175726_f(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/world/chunk/Chunk;");
        return null;
    }
    public Chunk func_72964_e(int p0, int p1) {
        Stub.hit("World.func_72964_e(II)Lnet/minecraft/world/chunk/Chunk;");
        return null;
    }
    public boolean func_180501_a(BlockPos p0, IBlockState p1, int p2) {
        Stub.hit("World.func_180501_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z");
        return false;
    }
    public void markAndNotifyBlock(BlockPos p0, Chunk p1, IBlockState p2, IBlockState p3, int p4) {
        Stub.hit("World.markAndNotifyBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/world/chunk/Chunk;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/block/state/IBlockState;I)V");
    }
    /** setBlockToAir */
    public boolean func_175698_g(BlockPos pos) { return func_175656_a(pos, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P()); }
    /** destroyBlock: break sound and particles (playEvent 2001), the block's drops (if asked), then air, as 1.12.2. */
    public boolean func_175655_b(BlockPos pos, boolean dropBlock) {
        IBlockState state = func_180495_p(pos);
        if (state.func_185904_a() == Material.field_151579_a) return false;
        func_175718_b(2001, pos, 0); // no state id needed: BridgedWorld reads the block still there
        if (dropBlock) state.func_177230_c().func_176226_b(this, pos, state, 0);
        return func_180501_a(pos, legacybridge.v1122.net.minecraft.init.Blocks.field_150350_a.func_176223_P(), 3);
    }
    public boolean func_175656_a(BlockPos p0, IBlockState p1) {
        Stub.hit("World.func_175656_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;)Z");
        return false;
    }
    public void func_184138_a(BlockPos p0, IBlockState p1, IBlockState p2, int p3) {
        Stub.hit("World.func_184138_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/state/IBlockState;Lnet/minecraft/block/state/IBlockState;I)V");
    }
    /** notifyNeighborsRespectDebug */
    public void func_175722_b(BlockPos pos, Block block, boolean observers) { func_175685_c(pos, block, observers); }
    public void func_175704_b(BlockPos p0, BlockPos p1) {
        Stub.hit("World.func_175704_b(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/BlockPos;)V");
    }
    /** updateObservingBlocksAt: today's game tells observers itself when a block changes */
    public void func_190522_c(BlockPos pos, Block block) {}
    public void func_175685_c(BlockPos p0, Block p1, boolean p2) {
        Stub.hit("World.func_175685_c(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Z)V");
    }
    /** canSeeSky */
    public boolean func_175678_i(BlockPos pos) { return this instanceof BridgedWorld w && w.access().canSeeSky(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()); }
    /** getLight */
    public int func_175699_k(BlockPos pos) { return func_175671_l(pos); }
    /** getLightFromNeighbors */
    public int func_175671_l(BlockPos pos) { return this instanceof BridgedWorld w ? w.access().light(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p()) : 15; }
    /** getLight(pos, checkNeighbors). shortcut: neighbours aren't checked for slabs and stairs; today's light engine already lights them. */
    public int func_175721_c(BlockPos pos, boolean checkNeighbors) { return func_175699_k(pos); }
    public int func_175642_b(EnumSkyBlock p0, BlockPos p1) {
        Stub.hit("World.func_175642_b(Lnet/minecraft/world/EnumSkyBlock;Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    /** getCombinedLight: sky light << 20 | block light << 4, at least the given block light */
    public int func_175626_b(BlockPos pos, int minBlockLight) {
        int sky = func_175642_b(EnumSkyBlock.SKY, pos), block = Math.max(minBlockLight, func_175642_b(EnumSkyBlock.BLOCK, pos));
        return sky << 20 | block << 4;
    }
    public IBlockState func_180495_p(BlockPos p0) {
        Stub.hit("World.func_180495_p(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/state/IBlockState;");
        return null;
    }
    public boolean func_72935_r() {
        Stub.hit("World.func_72935_r()Z");
        return false;
    }
    public RayTraceResult func_72901_a(Vec3d p0, Vec3d p1, boolean p2) {
        Stub.hit("World.func_72901_a(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Z)Lnet/minecraft/util/math/RayTraceResult;");
        return null;
    }
    public RayTraceResult func_147447_a(Vec3d p0, Vec3d p1, boolean p2, boolean p3, boolean p4) {
        Stub.hit("World.func_147447_a(Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;ZZZ)Lnet/minecraft/util/math/RayTraceResult;");
        return null;
    }
    public void func_184133_a(EntityPlayer p0, BlockPos p1, SoundEvent p2, SoundCategory p3, float p4, float p5) {
        Stub.hit("World.func_184133_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FF)V");
    }
    public void func_184148_a(EntityPlayer p0, double p1, double p2, double p3, SoundEvent p4, SoundCategory p5, float p6, float p7) {
        Stub.hit("World.func_184148_a(Lnet/minecraft/entity/player/EntityPlayer;DDDLnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FF)V");
    }
    public void func_184134_a(double p0, double p1, double p2, SoundEvent p3, SoundCategory p4, float p5, float p6, boolean p7) {
        Stub.hit("World.func_184134_a(DDDLnet/minecraft/util/SoundEvent;Lnet/minecraft/util/SoundCategory;FFZ)V");
    }
    /** Legacy Mods Compat: a door a hand can open, 1 open, 0 closed, -1 none (today's doors have no 1.12.2 block). */
    public int legacyBridgeDoor(int x, int y, int z) { return -1; }
    public void legacyBridgeSetDoor(int x, int y, int z, boolean open) {}
    /** spawnParticle: drawn on the client world; on the server it did nothing in 1.12.2 either (no client listener there). */
    public void func_175688_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes type, double x, double y, double z, double dx, double dy, double dz, int[] args) {
        if (field_72995_K && type != null) legacybridge.facade.backend.Backend.Holder.get().particle(type.name(), x, y, z, dx, dy, dz, args);
    }
    /** checkLight: a block that works out its own light says it changed */
    public boolean func_175664_x(BlockPos p0) { return func_180500_c(EnumSkyBlock.BLOCK, p0); }
    public boolean func_72838_d(Entity p0) {
        Stub.hit("World.func_72838_d(Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    public List func_184144_a(Entity p0, AxisAlignedBB p1) {
        Stub.hit("World.func_184144_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;");
        return null;
    }
    /** getCelestialAngleRadians: getCelestialAngle (0..1 over the day, 0 = noon) times 2 pi, as 1.12.2 */
    public float func_72929_e(float p0) { return func_72826_c(p0) * ((float) Math.PI * 2F); }
    /** getCelestialAngle */
    public float func_72826_c(float p0) {
        Stub.hit("World.func_72826_c(F)F");
        return 0F;
    }
    public void func_175684_a(BlockPos p0, Block p1, int p2) {
        Stub.hit("World.func_175684_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;I)V");
    }
    public TileEntity func_175625_s(BlockPos p0) {
        Stub.hit("World.func_175625_s(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/tileentity/TileEntity;");
        return null;
    }
    public void func_175690_a(BlockPos p0, TileEntity p1) {
        Stub.hit("World.func_175690_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/tileentity/TileEntity;)V");
    }
    /** isBlockNormalCube: the default where the chunk isn't loaded */
    public boolean func_175677_d(BlockPos pos, boolean def) {
        if (!func_175667_e(pos)) return def;
        var s = func_180495_p(pos);
        return s.func_177230_c().isNormalCube(s, this, pos);
    }
    /** checkLightFor: today's light engine updates light itself */
    public boolean func_180500_c(EnumSkyBlock kind, BlockPos pos) { return true; }
    public List func_72839_b(Entity p0, AxisAlignedBB p1) {
        Stub.hit("World.func_72839_b(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;");
        return null;
    }
    public List func_175674_a(Entity p0, AxisAlignedBB p1, Predicate p2) {
        Stub.hit("World.func_175674_a(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/AxisAlignedBB;Lcom/google/common/base/Predicate;)Ljava/util/List;");
        return null;
    }
    public List func_72872_a(Class p0, AxisAlignedBB p1) {
        Stub.hit("World.func_72872_a(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;)Ljava/util/List;");
        return null;
    }
    public Entity func_73045_a(int p0) {
        Stub.hit("World.func_73045_a(I)Lnet/minecraft/entity/Entity;");
        return null;
    }
    /** mayPlace. shortcut: only asks whether the block there is replaceable (no entity collision or canPlaceBlockOnSide check) */
    public boolean func_190527_a(Block block, BlockPos pos, boolean skipCollision, EnumFacing side, Entity placer) {
        return func_180495_p(pos).func_177230_c().func_176200_f(this, pos);
    }
    public int func_181545_F() {
        return 63; // getSeaLevel. shortcut: 1.12.2's default for every mod dimension
    }
    public boolean func_175640_z(BlockPos p0) {
        Stub.hit("World.func_175640_z(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    public int func_175687_A(BlockPos p0) {
        Stub.hit("World.func_175687_A(Lnet/minecraft/util/math/BlockPos;)I");
        return 0;
    }
    /** getClosestPlayer to a point: within p3 (any distance when negative), never a spectator; p4: creative players don't count either */
    public EntityPlayer func_184137_a(double p0, double p1, double p2, double p3, boolean p4) {
        EntityPlayer best = null;
        double bestSq = p3 < 0 ? Double.MAX_VALUE : p3 * p3;
        if (field_73010_i != null) for (Object o : field_73010_i) {
            if (!(o instanceof EntityPlayer p) || p.func_175149_v() || p4 && p.func_184812_l_()) continue;
            double d = p.func_70092_e(p0, p1, p2);
            if (d < bestSq) { bestSq = d; best = p; }
        }
        return best;
    }
    public long func_72905_C() {
        Stub.hit("World.func_72905_C()J");
        return 0L;
    }
    public long func_82737_E() {
        Stub.hit("World.func_82737_E()J");
        return 0L;
    }
    public long func_72820_D() {
        Stub.hit("World.func_72820_D()J");
        return 0L;
    }
    /** Forge: may the player change this block. shortcut: always (1.12.2's server also refused inside spawn protection); ask the modern mayInteract when a server uses spawn protection. */
    public boolean canMineBlockBody(EntityPlayer p0, BlockPos p1) { return true; }
    public legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider func_72863_F() {
        Stub.hit("World.func_72863_F()Lnet/minecraft/world/chunk/IChunkProvider;");
        return null;
    }
    public WorldInfo func_72912_H() {
        Stub.hit("World.func_72912_H()Lnet/minecraft/world/storage/WorldInfo;");
        return null;
    }
    private final java.util.Map<String, String> legacyBridgeRules = new java.util.concurrent.ConcurrentHashMap<>();
    public GameRules func_82736_K() {
        return new GameRules(this instanceof BridgedWorld w ? w.access() : null).legacyBridgeAdded(legacyBridgeRules);
    }
    public float func_72819_i(float p0) {
        Stub.hit("World.func_72819_i(F)F");
        return 0F;
    }
    public float func_72867_j(float p0) {
        Stub.hit("World.func_72867_j(F)F");
        return 0F;
    }
    public boolean func_72911_I() {
        Stub.hit("World.func_72911_I()Z");
        return false;
    }
    public boolean func_72896_J() {
        Stub.hit("World.func_72896_J()Z");
        return false;
    }
    public void func_175718_b(int p0, BlockPos p1, int p2) {
        Stub.hit("World.func_175718_b(ILnet/minecraft/util/math/BlockPos;I)V");
    }
    public int func_72800_K() {
        Stub.hit("World.func_72800_K()I");
        return 0;
    }
    public void func_175666_e(BlockPos p0, Block p1) {
        Stub.hit("World.func_175666_e(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)V");
    }
    public legacybridge.v1122.net.minecraft.world.border.WorldBorder func_175723_af() {
        Stub.hit("World.func_175723_af()Lnet/minecraft/world/border/WorldBorder;");
        return null;
    }
    /** sendPacketToServer (WorldClient's). shortcut: dropped; the one known caller is CPacketSteerBoat (paddle state, so other players don't see a rider's paddles move); send it when a mod's own packet goes this way */
    public void func_184135_a(legacybridge.v1122.net.minecraft.network.Packet p0) {}
    /** Tier 3: rider starts riding vehicle the modern way when both stand for modern entities; null when they don't (plain legacy riding). */
    public Boolean legacyBridgeStartRiding(Entity rider, Entity vehicle, boolean force) { return null; }
    /** Tier 3: rider gets off the modern way; false when it doesn't stand for a modern entity. */
    public boolean legacyBridgeDismount(Entity rider) { return false; }
    /** Squared distance from the entity to the nearest player of this world (spectators aside), or -1: what despawning asks. */
    public double legacyBridgeNearestPlayerSq(Entity e) {
        var p = func_72890_a(e, -1);
        return p == null ? -1 : p.func_70092_e(e.field_70165_t, e.field_70163_u, e.field_70161_v);
    }
    private static final LootTableManager LOOT_TABLES = new LootTableManager();
    /** getLootTableManager */
    public LootTableManager func_184146_ak() { return LOOT_TABLES; }
    public static LootTableManager legacyBridgeLootTables() { return LOOT_TABLES; }
    protected World() {}
    /** removeEntity (BridgedWorld: the real one) */
    public void func_72900_e(Entity e) { e.func_70106_y(); }
    /** createExplosion */
    public Explosion func_72876_a(Entity e, double x, double y, double z, float size, boolean terrain) { return func_72885_a(e, x, y, z, size, false, terrain); }
    /** newExplosion (BridgedWorld: the modern game's) */
    public Explosion func_72885_a(Entity e, double x, double y, double z, float size, boolean fire, boolean terrain) {
        return new Explosion(this, e, x, y, z, size, fire, terrain);
    }
    public legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider field_73020_y;
    public WorldInfo field_72986_A;
    protected World(ISaveHandler p0, WorldInfo p1, WorldProvider p2, Profiler p3, boolean p4) {
        Stub.hit("World.<init>(Lnet/minecraft/world/storage/ISaveHandler;Lnet/minecraft/world/storage/WorldInfo;Lnet/minecraft/world/WorldProvider;Lnet/minecraft/profiler/Profiler;Z)V");
    }
    public legacybridge.v1122.net.minecraft.world.biome.Biome getBiomeForCoordsBody(BlockPos p0) {
        return func_180494_b(p0);
    }
    public boolean func_189509_E(BlockPos p0) {
        Stub.hit("World.func_189509_E(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    public void func_190524_a(BlockPos p0, Block p1, BlockPos p2) {
        Stub.hit("World.func_190524_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos;)V");
    }
    public BlockPos func_175645_m(BlockPos p0) {
        Stub.hit("World.func_175645_m(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;");
        return null;
    }
    // shortcut: listeners are kept but never called; bridge block/sound/particle events to them if a mod relies on it
    protected final List<Object> field_73021_x = new ArrayList<>(); // eventListeners
    /** addEventListener */
    public void func_72954_a(IWorldEventListener l) { field_73021_x.add(l); }
    /** removeEventListener */
    public void func_72848_b(IWorldEventListener l) { field_73021_x.remove(l); }
    /** getEntities: this world's legacy entities and players of that class */
    public List func_175644_a(Class p0, Predicate p1) {
        java.util.Set out = new java.util.LinkedHashSet();
        for (var list : new List[] {field_72996_f, field_73010_i})
            if (list != null) for (Object e : new ArrayList(list)) if (p0.isInstance(e) && (p1 == null || p1.apply(e))) out.add(e);
        return new ArrayList(out);
    }
    public List func_175661_b(Class p0, Predicate p1) {
        // shortcut: players only (the 1.12.2 method is getPlayers(Class, Predicate)), from field_73010_i when the world fills it; upgrade with a real player list
        List out = new ArrayList();
        if (field_73010_i != null) for (Object e : field_73010_i) if (p0.isInstance(e) && (p1 == null || p1.apply(e))) out.add(e);
        return out;
    }
    public List func_175647_a(Class p0, AxisAlignedBB p1, Predicate p2) {
        Stub.hit("World.func_175647_a(Ljava/lang/Class;Lnet/minecraft/util/math/AxisAlignedBB;Lcom/google/common/base/Predicate;)Ljava/util/List;");
        return null;
    }
    public void func_175646_b(BlockPos p0, TileEntity p1) {
        Stub.hit("World.func_175646_b(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/tileentity/TileEntity;)V");
    }
    /** getWorldType. shortcut: always DEFAULT (BuildCraft skips oil in FLAT worlds); report FLAT/debug when a mod's behaviour in a superflat world matters. */
    public WorldType func_175624_G() {
        return WorldType.field_77137_b;
    }
    public int func_175651_c(BlockPos p0, EnumFacing p1) {
        Stub.hit("World.func_175651_c(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/EnumFacing;)I");
        return 0;
    }
    /** getPlayerEntityByUUID */
    public EntityPlayer func_152378_a(java.util.UUID p0) {
        if (field_73010_i != null) for (Object o : field_73010_i) if (o instanceof EntityPlayer p && p.func_110124_au().equals(p0)) return p;
        return null;
    }
    public BlockPos func_175694_M() {
        return BlockPos.field_177992_a; // getSpawnPoint: BridgedWorld knows the real one
    }
    public void func_175715_c(int p0, BlockPos p1, int p2) {
        Stub.hit("World.func_175715_c(ILnet/minecraft/util/math/BlockPos;I)V");
    }
    /** Forge's isSideSolid: the block there is solid on that side */
    public boolean isSideSolid(BlockPos pos, EnumFacing side) {
        return isSideSolid(pos, side, false);
    }
    public boolean isSideSolid(BlockPos pos, EnumFacing side, boolean def) {
        var state = func_180495_p(pos);
        return state.func_177230_c().isSideSolid(state, this, pos, side);
    }
    /** getPerWorldStorage: this dimension's saved data */
    public MapStorage getPerWorldStorage() {
        var dir = this instanceof BridgedWorld b ? b.access().legacyDataDir() : null;
        return MapStorage.forDir(dir == null ? null : dir.resolve("dimension"));
    }
    /** getMapStorage: saved data shared by all dimensions */
    public MapStorage func_175693_T() {
        var dir = this instanceof BridgedWorld b ? b.access().legacySharedDir() : null;
        if (dir != null) return MapStorage.forDir(dir.resolve("global"));
        // a client world keeps its data in memory, one store for as long as it lives (1.12.2 SaveDataMemoryStorage)
        if (legacyBridgeMemory == null) legacyBridgeMemory = MapStorage.forDir(null);
        return legacyBridgeMemory;
    }
    private MapStorage legacyBridgeMemory;
    public boolean restoringBlockSnapshots;
    /** isAreaLoaded(from, to), as 1.12.2: every chunk the box touches is loaded (asked through isBlockLoaded). */
    public boolean func_175707_a(BlockPos p0, BlockPos p1) {
        for (int cx = Math.min(p0.func_177958_n(), p1.func_177958_n()) >> 4; cx <= Math.max(p0.func_177958_n(), p1.func_177958_n()) >> 4; cx++)
            for (int cz = Math.min(p0.func_177952_p(), p1.func_177952_p()) >> 4; cz <= Math.max(p0.func_177952_p(), p1.func_177952_p()) >> 4; cz++)
                if (!func_175667_e(new BlockPos(cx << 4, p0.func_177956_o(), cz << 4))) return false;
        return true;
    }
    /** collidesWithAnyBlock */
    public boolean func_184143_b(AxisAlignedBB p0) { return !func_184144_a(null, p0).isEmpty(); }
    /** scheduleBlockUpdate. shortcut: the priority is ignored */
    public void func_180497_b(BlockPos p0, Block p1, int p2, int p3) { func_175684_a(p0, p1, p2); }
    /** checkNoEntityCollision */
    public boolean func_72855_b(AxisAlignedBB p0) { return func_72917_a(p0, null); }
    public void func_175713_t(BlockPos p0) {
        Stub.hit("World.func_175713_t(Lnet/minecraft/util/math/BlockPos;)V");
    }
    /** rayTraceBlocks(from, to) */
    public RayTraceResult func_72933_a(Vec3d p0, Vec3d p1) { return func_147447_a(p0, p1, false, false, false); }
    /** addWeatherEffect (lightning): BridgedWorld strikes it */
    public boolean func_72942_c(Entity p0) { return func_72838_d(p0); }
    public void func_72877_b(long p0) {
        Stub.hit("World.func_72877_b(J)V");
    }
    public void func_175641_c(BlockPos p0, Block p1, int p2, int p3) {
        Stub.hit("World.func_175641_c(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;II)V");
    }
    /** getSaveHandler: only its folders */
    public ISaveHandler func_72860_G() {
        return new ISaveHandler() {
            @Override public java.io.File func_75765_b() { return legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory(); }
            /** where the shared saved data is, so a mod that lists its own files there finds them */
            @Override public java.io.File func_75758_b(String name) { return func_175693_T().legacyBridgeFile(name); }
        };
    }
    /** getDifficultyForLocation (BridgedWorld: the real one) */
    public DifficultyInstance func_175649_E(BlockPos pos) { return new DifficultyInstance(); }
    /** notifyNeighborsOfStateExcept */
    public void func_175695_a(BlockPos p0, Block p1, EnumFacing p2) { for (var f : EnumFacing.values()) if (f != p2) func_190524_a(p0.func_177972_a(f), p1, p0); }
    public boolean func_175691_a(BlockPos p0, Block p1) {
        Stub.hit("World.func_175691_a(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/Block;)Z");
        return false;
    }
    /** canSeeSky (BlockPos); same lookup as {@link #func_175678_i}. */
    public boolean func_175710_j(BlockPos p0) { return func_175678_i(p0); }
    /** removeEntityDangerously */
    public void func_72973_f(Entity p0) { func_72900_e(p0); }
    /** updateBlockTick. shortcut: the priority is ignored */
    public void func_175654_a(BlockPos p0, Block p1, int p2, int p3) { func_175684_a(p0, p1, p2); }
    /** isMaterialInBB */
    public boolean func_72875_a(AxisAlignedBB box, Material material) { return legacyBridgeAny(box, m -> m == material); }
    private boolean legacyBridgeAny(AxisAlignedBB b, java.util.function.Predicate<Material> test) {
        for (int x = (int) Math.floor(b.field_72340_a); x < Math.ceil(b.field_72336_d); x++)
            for (int y = (int) Math.floor(b.field_72338_b); y < Math.ceil(b.field_72337_e); y++)
                for (int z = (int) Math.floor(b.field_72339_c); z < Math.ceil(b.field_72334_f); z++)
                    if (test.test(func_180495_p(new BlockPos(x, y, z)).func_185904_a())) return true;
        return false;
    }
    /** getBlockDensity: how much of the box the point sees (explosions) */
    public float func_72842_a(Vec3d p0, AxisAlignedBB p1) {
        double w = p1.field_72336_d - p1.field_72340_a, h = p1.field_72337_e - p1.field_72338_b, l = p1.field_72334_f - p1.field_72339_c;
        double sx = 1.0D / (w * 2.0D + 1.0D), sy = 1.0D / (h * 2.0D + 1.0D), sz = 1.0D / (l * 2.0D + 1.0D);
        if (sx < 0 || sy < 0 || sz < 0) return 0F;
        double ox = (1.0D - Math.floor(1.0D / sx) * sx) / 2.0D, oz = (1.0D - Math.floor(1.0D / sz) * sz) / 2.0D;
        int seen = 0, all = 0;
        for (float x = 0F; x <= 1F; x = (float) (x + sx)) for (float y = 0F; y <= 1F; y = (float) (y + sy)) for (float z = 0F; z <= 1F; z = (float) (z + sz)) {
            var from = new Vec3d(p1.field_72340_a + w * x + ox, p1.field_72338_b + h * y, p1.field_72339_c + l * z + oz);
            if (func_72933_a(from, p0) == null) seen++;
            all++;
        }
        return (float) seen / all;
    }
    public boolean func_175660_a(EntityPlayer p0, BlockPos p1) {
        Stub.hit("World.func_175660_a(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    /** setData: 1.12.2 keeps these in the shared map storage */
    public void func_72823_a(String p0, legacybridge.v1122.net.minecraft.world.storage.WorldSavedData p1) {
        func_175693_T().func_75745_a(p0, p1);
    }
    /** loadData: 1.12.2 keeps these in the shared map storage */
    public legacybridge.v1122.net.minecraft.world.storage.WorldSavedData func_72943_a(Class p0, String p1) {
        return func_175693_T().func_75742_a(p0, p1);
    }
    public int func_72940_L() {
        Stub.hit("World.func_72940_L()I");
        return 0;
    }
    /** getDifficulty (BridgedWorld: the real one) */
    public EnumDifficulty func_175659_aa() { return EnumDifficulty.NORMAL; }
    /** getMoonPhase */
    public int func_72853_d() { return field_73011_w == null ? 0 : field_73011_w.func_76559_b(func_72820_D()); }
    public BlockPos func_175725_q(BlockPos p0) {
        Stub.hit("World.func_175725_q(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/util/math/BlockPos;");
        return null;
    }
    public boolean func_72917_a(AxisAlignedBB p0, Entity p1) {
        Stub.hit("World.func_72917_a(Lnet/minecraft/util/math/AxisAlignedBB;Lnet/minecraft/entity/Entity;)Z");
        return false;
    }
    /** containsAnyLiquid */
    public boolean func_72953_d(AxisAlignedBB box) { return legacyBridgeAny(box, Material::func_76224_d); }
    /** isBlockFullCube: its collision box is at least a block wide */
    public boolean func_175665_u(BlockPos p0) {
        if (func_189509_E(p0)) return false;
        var state = func_180495_p(p0);
        var box = state.func_177230_c().func_180646_a(state, this, p0);
        return box != null && box.func_72320_b() >= 1.0D;
    }
    /** getClosestPlayerToEntity: within dist (any distance when negative), from the world's player list */
    public EntityPlayer func_72890_a(Entity e, double dist) {
        EntityPlayer best = null;
        double bestSq = dist < 0 ? Double.MAX_VALUE : dist * dist;
        if (field_73010_i != null) for (Object o : field_73010_i) {
            if (!(o instanceof EntityPlayer p) || p == e) continue;
            double d = p.func_70068_e(e);
            if (d < bestSq) { bestSq = d; best = p; }
        }
        return best;
    }
    /** isAnyPlayerWithinRangeAt (any distance when negative; spectators don't count) */
    public boolean func_175636_b(double p0, double p1, double p2, double p3) {
        if (field_73010_i != null) for (Object o : field_73010_i)
            if (o instanceof EntityPlayer p && !p.func_175149_v() && (p3 < 0 || p.func_70092_e(p0, p1, p2) < p3 * p3)) return true;
        return false;
    }
    /** getPlayerEntityByName */
    public EntityPlayer func_72924_a(String p0) {
        if (field_73010_i != null) for (Object o : field_73010_i) if (o instanceof EntityPlayer p && p.func_70005_c_().equals(p0)) return p;
        return null;
    }
    /** setEntityState: a server world sends it (BridgedWorld); nothing on a client, as 1.12.2 */
    public void func_72960_a(Entity p0, byte p1) {}
    /** playEvent(player, ...). shortcut: the player isn't left out */
    public void func_180498_a(EntityPlayer p0, int p1, BlockPos p2, int p3) { func_175718_b(p1, p2, p3); }
    /** getCurrentDate: the wall clock (1.12.2 refreshed it once a second) */
    public java.util.Calendar func_83015_S() { return java.util.Calendar.getInstance(); }
    /** getSkylightSubtracted: 0 by day to 11 at night, more in rain and thunder (1.12.2's calculateSkylightSubtracted) */
    public int func_175657_ab() {
        float dark = 1F - (float) (Math.cos(func_72826_c(1F) * Math.PI * 2D) * 2D + 0.5D);
        float light = 1F - Math.min(1F, Math.max(0F, dark));
        light = (float) (light * (1D - func_72867_j(1F) * 5F / 16D));
        light = (float) (light * (1D - func_72819_i(1F) * 5F / 16D));
        return (int) ((1F - light) * 11F);
    }
    /** weatherEffects: a bolt put here straight away (Mystcraft's) strikes as addWeatherEffect's do. shortcut: always empty to a reader, the modern world keeps them */
    public List field_73007_j = new ArrayList() {
        @Override public boolean add(Object e) { return func_72942_c((Entity) e); }
    };
    public static double MAX_ENTITY_RADIUS;
    /** getLightBrightness: 1.12.2's light table (0..1) */
    public float func_175724_o(BlockPos p0) {
        float dark = 1F - func_175699_k(p0) / 15F;
        return (1F - dark) / (dark * 3F + 1F);
    }
    /** checkBlockCollision: any block but air in the box */
    public boolean func_72829_c(AxisAlignedBB p0) { return legacyBridgeAny(p0, m -> m != Material.field_151579_a); }
    /** immediateBlockTick */
    public void func_189507_a(BlockPos p0, IBlockState p1, Random p2) { p1.func_177230_c().func_180650_b(this, p0, p1, p2); }
    /** getNearestAttackablePlayer: alive, not creative or spectating, within p1 sideways (a sneaking player: 0.8 of that) and p2 up or down. shortcut: invisibility doesn't shorten it */
    public EntityPlayer func_184142_a(Entity p0, double p1, double p2) {
        EntityPlayer best = null;
        double bestSq = Double.MAX_VALUE;
        if (field_73010_i != null) for (Object o : field_73010_i) {
            if (!(o instanceof EntityPlayer p) || p.field_71075_bZ.field_75102_a || !p.func_70089_S() || p.func_175149_v()) continue;
            double d = p.func_70092_e(p0.field_70165_t, p.field_70163_u, p0.field_70161_v), reach = p.func_70093_af() ? p1 * 0.8 : p1;
            if ((p2 < 0 || Math.abs(p.field_70163_u - p0.field_70163_u) < p2) && (p1 < 0 || d < reach * reach) && d < bestSq) { bestSq = d; best = p; }
        }
        return best;
    }
    public BlockPos func_175672_r(BlockPos p0) {
        // getTopSolidOrLiquidBlock: above the top block that stops movement, leaves aside
        var p = func_175725_q(p0);
        for (; p.func_177956_o() > 0; p = p.func_177977_b()) {
            var state = func_180495_p(p.func_177977_b());
            if (state.func_185904_a().func_76230_c() && !state.func_177230_c().isLeaves(state, this, p.func_177977_b())) break;
        }
        return p;
    }
    /** handleMaterialAcceleration: is the entity in it. shortcut: the current does not push it */
    public boolean func_72918_a(AxisAlignedBB p0, Material p1, Entity p2) {
        return legacyBridgeAny(p0, m -> m == p1);
    }
    /** isRainingAt: it rains, the spot is open to the sky and its biome gets rain (not snow) */
    public boolean func_175727_C(BlockPos pos) {
        return this instanceof BridgedWorld w && w.access() != null && w.access().rainingAt(pos.func_177958_n(), pos.func_177956_o(), pos.func_177952_p());
    }
    public legacybridge.v1122.net.minecraft.village.VillageCollection field_72982_D = new legacybridge.v1122.net.minecraft.village.VillageCollection();
    /** getUniqueDataId: the next free number for that kind of saved data */
    public int func_72841_b(String p0) { return func_175693_T().func_75743_a(p0); }
    /** markBlockRangeForRenderUpdate. shortcut: nothing; the bridge redraws a block when its tile data arrives */
    public void func_147458_c(int x1, int y1, int z1, int x2, int y2, int z2) {}
    /** addTileEntity: into the lists of loaded and ticking ones */
    public boolean func_175700_a(TileEntity te) {
        boolean isNew = !field_147482_g.contains(te) && field_147482_g.add(te);
        if (te instanceof legacybridge.v1122.net.minecraft.util.ITickable && !field_175730_i.contains(te)) field_175730_i.add(te);
        return isNew;
    }
    public float field_73003_n;
    public float field_73004_o;
    public float field_73018_p;
    public float field_73017_q;
    public int func_189649_b(int p0, int p1) {
        Stub.hit("World.func_189649_b(II)I");
        return 0;
    }
    public Vec3d func_72833_a(Entity p0, float p1) {
        Stub.hit("World.func_72833_a(Lnet/minecraft/entity/Entity;F)Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
    public Vec3d func_72824_f(float p0) {
        Stub.hit("World.func_72824_f(F)Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
    public float func_72880_h(float p0) {
        Stub.hit("World.func_72880_h(F)F");
        return 0F;
    }
    public boolean func_175675_v(BlockPos p0) {
        Stub.hit("World.func_175675_v(Lnet/minecraft/util/math/BlockPos;)Z");
        return false;
    }
    public boolean func_175708_f(BlockPos p0, boolean p1) {
        Stub.hit("World.func_175708_f(Lnet/minecraft/util/math/BlockPos;Z)Z");
        return false;
    }
    /** setRandomSeed: the world's Random, seeded for a structure at (x, z) as 1.12.2's formula. */
    public Random func_72843_D(int x, int z, int salt) {
        field_73012_v.setSeed(x * 341873128712L + z * 132897987541L + func_72905_C() + salt);
        return field_73012_v;
    }
    public double func_72919_O() {
        Stub.hit("World.func_72919_O()D");
        return 0D;
    }
}
