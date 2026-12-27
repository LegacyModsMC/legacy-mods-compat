// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.server;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class MinecraftServer implements legacybridge.v1122.net.minecraft.command.ICommandSender, java.lang.Runnable, legacybridge.v1122.net.minecraft.util.IThreadListener, legacybridge.v1122.net.minecraft.profiler.ISnooperInfo {
    public void run() {
        legacybridge.facade.Stub.hit("MinecraftServer.run()V");
    }
    public java.lang.String getServerModName() {
        legacybridge.facade.Stub.hit("MinecraftServer.getServerModName()Ljava/lang/String;");
        return null;
    }
    /** getPlayerList */
    public legacybridge.v1122.net.minecraft.server.management.PlayerList func_184103_al() { return legacybridge.v1122.net.minecraft.server.management.PlayerList.LEGACY_BRIDGE; }
    /** addScheduledTask: now when already on the server thread (as 1.12.2), else queued for it; a failure is logged, as 1.12.2 did. */
    public com.google.common.util.concurrent.ListenableFuture func_152344_a(java.lang.Runnable task) {
        var future = com.google.common.util.concurrent.ListenableFutureTask.create(() -> {
            try { task.run(); }
            catch (RuntimeException | Error e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").fatal("Error executing legacy scheduled task", e); throw e; }
        }, null);
        legacybridge.facade.backend.Backend.Holder.get().runOn(false, future);
        return future;
    }
    /** isCallingFromMinecraftThread */
    public boolean func_152345_ab() {
        return legacybridge.facade.backend.Backend.Holder.get().isServerThread();
    }
    /** isServerRunning: a server object only exists while it runs */
    public boolean func_71278_l() { return true; }
    protected MinecraftServer() {}
    // ---- added by tools/stubgen --merge
    /** getDataDirectory: the game folder (the one holding config/) */
    public java.io.File func_71238_n() {
        return legacybridge.facade.backend.Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
    }
    /** getEntityFromUuid: a bridged entity or a player, in any level (BuildCraft's owner lookups) */
    public legacybridge.v1122.net.minecraft.entity.Entity func_175576_a(java.util.UUID p0) {
        return legacybridge.facade.backend.Backend.Holder.get().entityByUuid(p0);
    }
    /** getAdvancementManager */
    public legacybridge.v1122.net.minecraft.advancements.AdvancementManager func_191949_aK() { return legacybridge.v1122.net.minecraft.advancements.AdvancementManager.LEGACY_BRIDGE; }
    /** getOnlinePlayerNames */
    public java.lang.String[] func_71213_z() { return ((java.util.List<Object>) func_184103_al().func_181057_v()).stream().map(p -> ((legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP) p).func_70005_c_()).toArray(String[]::new); }
    /** getServerOwner: the single-player host's name (ProjectE skips syncing to it, as it shares the server's JVM); null on a dedicated server */
    public java.lang.String func_71214_G() {
        String[] u = legacybridge.facade.backend.Backend.Holder.get().sessionUser();
        return u == null ? null : u[0];
    }
    /** isDedicatedServer */
    public boolean func_71262_S() { return !legacybridge.facade.backend.Backend.Holder.get().isPhysicalClient(); }
    /** isBlockProtected (spawn protection). shortcut: nothing is protected; ask the modern spawn protection when a mod's tools must respect it */
    public boolean func_175579_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return false; }
    /** getOpPermissionLevel: 1.12.2's default */
    public int func_110455_j() { return 4; }
    /** getWorld(dimension) */
    public legacybridge.v1122.net.minecraft.world.WorldServer func_71218_a(int p0) { return legacybridge.v1122.net.minecraftforge.common.DimensionManager.getWorld(p0); }
    /** isPVPEnabled */
    public boolean func_71219_W() { return legacybridge.facade.backend.Backend.Holder.get().pvp(); }
    // ---- added by tools/stubgen --merge
    public static java.io.File field_152367_a = new java.io.File("usercache.json");
    /** isSinglePlayer */
    public boolean func_71264_H() { return !func_71262_S(); }
    public java.lang.String func_71270_I() {
        legacybridge.facade.Stub.hit("MinecraftServer.func_71270_I()Ljava/lang/String;");
        return null;
    }
    public legacybridge.v1122.net.minecraft.server.management.PlayerProfileCache func_152358_ax() {
        legacybridge.facade.Stub.hit("MinecraftServer.func_152358_ax()Lnet/minecraft/server/management/PlayerProfileCache;");
        return null;
    }
    // ---- added by tools/stubgen --merge
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.WorldServer[] field_71305_c;
    /** getDataFixer. shortcut: takes fixes and runs none (no 1.12.2 worlds are upgraded) */
    public legacybridge.v1122.net.minecraft.util.datafix.DataFixer getDataFixer() { return new legacybridge.v1122.net.minecraft.util.datafix.DataFixer(1343); }
}
