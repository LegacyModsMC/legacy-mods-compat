// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
/** 1.12.2's server world: here the bridged world of a modern server level (D16, D20), so instanceof WorldServer checks hold (IC2's networking). */
public class WorldServer extends legacybridge.facade.world.BridgedWorld implements legacybridge.v1122.net.minecraft.util.IThreadListener {
    public void func_72835_b() {
        legacybridge.facade.Stub.hit("WorldServer.func_72835_b()V");
    }
    protected boolean func_175680_a(int p0, int p1, boolean p2) {
        legacybridge.facade.Stub.hit("WorldServer.func_175680_a(IIZ)Z");
        return false;
    }
    protected legacybridge.v1122.net.minecraft.world.chunk.IChunkProvider func_72970_h() {
        legacybridge.facade.Stub.hit("WorldServer.func_72970_h()Lnet/minecraft/world/chunk/IChunkProvider;");
        return null;
    }
    private final legacybridge.v1122.net.minecraft.world.gen.ChunkProviderServer chunkProviderServer = new legacybridge.v1122.net.minecraft.world.gen.ChunkProviderServer(this);
    /** getChunkProvider: its chunks are the bridged world's (this override hid BridgedWorld's: BuildCraft's pipes and tanks found no neighbours) */
    @Override public legacybridge.v1122.net.minecraft.world.gen.ChunkProviderServer func_72863_F() { return chunkProviderServer; }
    public void func_180505_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes p0, boolean p1, double p2, double p3, double p4, int p5, double p6, double p7, double p8, double p9, int[] p10) {
        legacyBridgeParticles(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10); // spawnParticle: the server tells the clients (longDistance or not)
    }
    public java.io.File getChunkSaveLocation() {
        legacybridge.facade.Stub.hit("WorldServer.getChunkSaveLocation()Ljava/io/File;");
        return null;
    }
    public WorldServer(legacybridge.facade.backend.Backend.WorldAccess access) { super(access); }
    /** 1.12.2's constructor, for mods' own WorldServer subclasses (IC2's UU drop scan): no modern level behind it. */
    public WorldServer(legacybridge.v1122.net.minecraft.server.MinecraftServer p0, legacybridge.v1122.net.minecraft.world.storage.ISaveHandler p1, legacybridge.v1122.net.minecraft.world.storage.WorldInfo p2, int p3, legacybridge.v1122.net.minecraft.profiler.Profiler p4) {
        super(null);
        legacybridge.facade.Stub.hit("WorldServer.<init>(Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/world/storage/ISaveHandler;Lnet/minecraft/world/storage/WorldInfo;ILnet/minecraft/profiler/Profiler;)V");
    }

    private final legacybridge.v1122.net.minecraft.server.management.PlayerChunkMap field_73063_M = new legacybridge.v1122.net.minecraft.server.management.PlayerChunkMap(this); // playerChunkMap
    /** getPlayerChunkMap */
    public legacybridge.v1122.net.minecraft.server.management.PlayerChunkMap func_184164_w() { return field_73063_M; }
    // ---- added by tools/stubgen --merge
    /** addScheduledTask: now when already on that thread (as 1.12.2), else queued for it (D20). */
    public com.google.common.util.concurrent.ListenableFuture func_152344_a(java.lang.Runnable task) {
        // 1.12.2 logged a failing task (Util.runTask); a bare FutureTask would swallow it
        var future = com.google.common.util.concurrent.ListenableFutureTask.create(() -> {
            try { task.run(); }
            catch (RuntimeException | Error e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").fatal("Error executing legacy scheduled task", e); throw e; }
        }, null);
        legacybridge.facade.backend.Backend.Holder.get().runOn(false, future);
        return future;
    }
    public legacybridge.v1122.net.minecraft.advancements.AdvancementManager func_191952_z() {
        legacybridge.facade.Stub.hit("WorldServer.func_191952_z()Lnet/minecraft/advancements/AdvancementManager;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.EntityTracker func_73039_n() {
        return legacybridge.v1122.net.minecraft.entity.EntityTracker.INSTANCE;
    }
    public void func_175739_a(legacybridge.v1122.net.minecraft.util.EnumParticleTypes p0, double p1, double p2, double p3, int p4, double p5, double p6, double p7, double p8, int[] p9) {
        func_180505_a(p0, false, p1, p2, p3, p4, p5, p6, p7, p8, p9);
    }
    // ---- added by tools/stubgen --merge
    public java.util.List func_175712_a(legacybridge.v1122.net.minecraft.world.gen.structure.StructureBoundingBox p0, boolean p1) {
        legacybridge.facade.Stub.hit("WorldServer.func_175712_a(Lnet/minecraft/world/gen/structure/StructureBoundingBox;Z)Ljava/util/List;");
        return null;
    }
    public void func_72866_a(legacybridge.v1122.net.minecraft.entity.Entity p0, boolean p1) {
        legacybridge.facade.Stub.hit("WorldServer.func_72866_a(Lnet/minecraft/entity/Entity;Z)V");
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.entity.Entity func_175733_a(java.util.UUID p0) {
        legacybridge.facade.Stub.hit("WorldServer.func_175733_a(Ljava/util/UUID;)Lnet/minecraft/entity/Entity;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
    public boolean func_73056_e() {
        // areAllPlayersAsleep
        for (Object o : field_73010_i == null ? java.util.List.of() : field_73010_i)
            if (!((legacybridge.v1122.net.minecraft.entity.player.EntityPlayer) o).func_71026_bH()) return false;
        return field_73010_i != null && !field_73010_i.isEmpty();
    }
    // ---- added by tools/stubgen --merge
    public void func_82742_i() {
        // resetUpdateEntityTick: the modern world decides when it sleeps
    }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_180504_m() {
        return field_73011_w.func_177496_h(); // getSpawnCoordinate
    }
}
