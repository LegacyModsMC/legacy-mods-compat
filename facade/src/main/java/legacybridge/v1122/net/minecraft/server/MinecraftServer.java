package legacybridge.v1122.net.minecraft.server;

import java.io.File;
import legacybridge.facade.backend.Backend;

public abstract class MinecraftServer implements legacybridge.v1122.net.minecraft.command.ICommandSender, Runnable, legacybridge.v1122.net.minecraft.util.IThreadListener, legacybridge.v1122.net.minecraft.profiler.ISnooperInfo {
    public void run() {
        legacybridge.facade.Stub.hit("MinecraftServer.run()V");
    }
    /** getPlayerList */
    public legacybridge.v1122.net.minecraft.server.management.PlayerList func_184103_al() { return legacybridge.v1122.net.minecraft.server.management.PlayerList.LEGACY_BRIDGE; }
    /** addScheduledTask: now when already on the server thread (as 1.12.2), else queued for it; a failure is logged, as 1.12.2 did. */
    public com.google.common.util.concurrent.ListenableFuture func_152344_a(Runnable task) {
        var future = com.google.common.util.concurrent.ListenableFutureTask.create(() -> {
            try { task.run(); }
            catch (RuntimeException | Error e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").fatal("Error executing legacy scheduled task", e); throw e; }
        }, null);
        Backend.Holder.get().runOn(false, future);
        return future;
    }
    /** isCallingFromMinecraftThread */
    public boolean func_152345_ab() {
        return Backend.Holder.get().isServerThread();
    }
    /** isServerRunning: a server object only exists while it runs */
    public boolean func_71278_l() { return true; }
    protected MinecraftServer() {}
    /** getDataDirectory: the game folder (the one holding config/) */
    public File func_71238_n() {
        return Backend.Holder.get().configDir().toAbsolutePath().getParent().toFile();
    }
    /** getEntityFromUuid: a bridged entity or a player, in any level (BuildCraft's owner lookups) */
    public legacybridge.v1122.net.minecraft.entity.Entity func_175576_a(java.util.UUID p0) {
        return Backend.Holder.get().entityByUuid(p0);
    }
    /** getAdvancementManager */
    public legacybridge.v1122.net.minecraft.advancements.AdvancementManager func_191949_aK() { return legacybridge.v1122.net.minecraft.advancements.AdvancementManager.LEGACY_BRIDGE; }
    /** getOnlinePlayerNames */
    public String[] func_71213_z() { return ((java.util.List<Object>) func_184103_al().func_181057_v()).stream().map(p -> ((legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP) p).func_70005_c_()).toArray(String[]::new); }
    /** getServerOwner: the single-player host's name (ProjectE skips syncing to it, as it shares the server's JVM); null on a dedicated server */
    public String func_71214_G() {
        String[] u = Backend.Holder.get().sessionUser();
        return u == null ? null : u[0];
    }
    /** isDedicatedServer */
    public boolean func_71262_S() { return !Backend.Holder.get().isPhysicalClient(); }
    /** isBlockProtected (spawn protection). shortcut: nothing is protected; ask the modern spawn protection when a mod's tools must respect it */
    public boolean func_175579_a(legacybridge.v1122.net.minecraft.world.World world, legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player) { return false; }
    /** getOpPermissionLevel: 1.12.2's default */
    public int func_110455_j() { return 4; }
    /** getWorld(dimension): loads it if needed; DimensionManager.getWorld doesn't */
    public legacybridge.v1122.net.minecraft.world.WorldServer func_71218_a(int p0) {
        Backend.Holder.get().loadDimension(p0);
        return legacybridge.v1122.net.minecraftforge.common.DimensionManager.getWorld(p0);
    }
    /** isPVPEnabled */
    public boolean func_71219_W() { return Backend.Holder.get().pvp(); }
    public static File field_152367_a = new File("usercache.json");
    /** isSinglePlayer */
    public boolean func_71264_H() { return !func_71262_S(); }
    public String func_71270_I() {
        var root = legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory(); // getFolderName
        return root == null ? "world" : root.getName();
    }
    public legacybridge.v1122.net.minecraft.server.management.PlayerProfileCache func_152358_ax() {
        return legacybridge.v1122.net.minecraft.server.management.PlayerProfileCache.LEGACY_BRIDGE;
    }
    public legacybridge.v1122.net.minecraft.world.WorldServer[] field_71305_c;
    /** getDataFixer. shortcut: takes fixes and runs none (no 1.12.2 worlds are upgraded) */
    public legacybridge.v1122.net.minecraft.util.datafix.DataFixer getDataFixer() { return new legacybridge.v1122.net.minecraft.util.datafix.DataFixer(1343); }
    /** getFile: in the game folder */
    public File func_71209_f(String p0) { return new File(p0); }
    /** getActiveAnvilConverter */
    public legacybridge.v1122.net.minecraft.world.storage.ISaveFormat func_71254_M() { return new legacybridge.v1122.net.minecraft.world.storage.ISaveFormat() {}; }
    /** getAllowNether. shortcut: always yes; 26.3 turns the Nether portal off by game rule, which mods asking this don't see. */
    public boolean func_71255_r() { return true; }
    /** getTickCounter */
    public int func_71259_af() { return Backend.Holder.get().serverTicks(); }
}
