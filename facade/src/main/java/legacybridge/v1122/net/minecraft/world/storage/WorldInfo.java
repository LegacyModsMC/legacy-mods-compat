// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class WorldInfo {
    /** setRaining */
    public void func_76084_b(boolean p0) { if (legacyBridgeAccess != null) legacyBridgeAccess.setWeather("raining", p0 ? 1 : 0); }
    protected WorldInfo() {}
    private legacybridge.v1122.net.minecraft.world.WorldType legacyBridgeType = legacybridge.v1122.net.minecraft.world.WorldType.field_77137_b;
    private long legacyBridgeSeed;
    /** The bridged world's info. shortcut: only the terrain type (default) and seed are real; the rest are the stubs below (time, weather, spawn, game rules). */
    public static WorldInfo legacyBridge(long seed) { var i = new WorldInfo(); i.legacyBridgeSeed = seed; return i; }
    /** getSeed */
    public long func_76063_b() { return legacyBridgeSeed; }
    // ---- added by tools/stubgen --merge
    public WorldInfo(legacybridge.v1122.net.minecraft.world.WorldSettings p0, java.lang.String p1) {
        legacybridge.facade.Stub.hit("WorldInfo.<init>(Lnet/minecraft/world/WorldSettings;Ljava/lang/String;)V");
    }
    /** getGameType. shortcut: always survival (BuildCraft then keeps its survival costs); ask the modern default game mode when a mod needs creative worlds */
    public legacybridge.v1122.net.minecraft.world.GameType func_76077_q() { return legacybridge.v1122.net.minecraft.world.GameType.SURVIVAL; }
    // ---- added by tools/stubgen --merge
    public boolean func_76093_s() {
        legacybridge.facade.Stub.hit("WorldInfo.func_76093_s()Z");
        return false;
    }
    /** setThundering */
    public void func_76069_a(boolean p0) { if (legacyBridgeAccess != null) legacyBridgeAccess.setWeather("thundering", p0 ? 1 : 0); }
    /** setThunderTime */
    public void func_76090_f(int p0) { if (legacyBridgeAccess != null) legacyBridgeAccess.setWeather("thunderTime", p0); }
    /** setRainTime */
    public void func_76080_g(int p0) { if (legacyBridgeAccess != null) legacyBridgeAccess.setWeather("rainTime", p0); }
    /** isThundering */
    public boolean func_76061_m() { return legacyBridgeAccess != null && legacyBridgeAccess.thundering(); }
    /** isRaining */
    public boolean func_76059_o() { return legacyBridgeAccess != null && legacyBridgeAccess.raining(); }
    public legacybridge.v1122.net.minecraft.world.WorldType func_76067_t() {
        return legacyBridgeType; // getTerrainType
    }
    /** getWorldTime */
    public long func_76073_f() { return legacyBridgeAccess == null ? 0L : legacyBridgeAccess.dayTime(); }
    /** getWorldName: the save folder's name */
    public java.lang.String func_76065_j() {
        var root = legacybridge.v1122.net.minecraftforge.common.DimensionManager.getCurrentSaveRootDirectory();
        return root == null ? "world" : root.getName();
    }
    /** setWorldTime */
    public void func_76068_b(long p0) { if (legacyBridgeAccess != null) legacyBridgeAccess.setDayTime(p0); }
    /** Forge's per-dimension data (1.12.2 keeps it in level.dat): one gzipped NBT file per dimension in the world's data/legacybridge folder, read on first ask. */
    private java.nio.file.Path legacyBridgeDataDir;
    private final java.util.Map<Integer, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound> legacyBridgeDimensionData = new java.util.HashMap<>();
    public static WorldInfo legacyBridge(long seed, java.nio.file.Path dataDir) { var i = legacyBridge(seed); i.legacyBridgeDataDir = dataDir; return i; }
    private java.nio.file.Path legacyBridgeDimensionFile(int id) { return legacyBridgeDataDir == null ? null : legacyBridgeDataDir.resolve("dimension_" + id + ".dat"); }
    public synchronized legacybridge.v1122.net.minecraft.nbt.NBTTagCompound getDimensionData(int id) {
        return legacyBridgeDimensionData.computeIfAbsent(id, k -> {
            var f = legacyBridgeDimensionFile(k);
            if (f != null && java.nio.file.Files.isRegularFile(f)) {
                try (var in = java.nio.file.Files.newInputStream(f)) { return legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74796_a(in); }
                catch (java.io.IOException | RuntimeException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("couldn't read dimension data {}", f, e); }
            }
            return new legacybridge.v1122.net.minecraft.nbt.NBTTagCompound();
        });
    }
    /** setDimensionData: kept and written at once (1.12.2 wrote it with level.dat on save, where mods call this). */
    public synchronized void setDimensionData(int id, legacybridge.v1122.net.minecraft.nbt.NBTTagCompound data) {
        legacyBridgeDimensionData.put(id, data);
        var f = legacyBridgeDimensionFile(id);
        if (f == null || data == null) return;
        try {
            java.nio.file.Files.createDirectories(f.getParent());
            var tmp = f.resolveSibling(f.getFileName() + ".tmp");
            try (var out = java.nio.file.Files.newOutputStream(tmp)) { legacybridge.v1122.net.minecraft.nbt.CompressedStreamTools.func_74799_a(data, out); }
            java.nio.file.Files.move(tmp, f, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
        } catch (java.io.IOException e) { org.apache.logging.log4j.LogManager.getLogger("LegacyBridge").warn("couldn't write dimension data {}", f, e); }
    }
    /** The live world behind this info: time and weather (BridgedWorld sets it) */
    public legacybridge.facade.backend.Backend.WorldAccess legacyBridgeAccess;
    // ---- added by tools/stubgen --merge
    public long func_82573_f() {
        return legacyBridgeAccess == null ? 0L : legacyBridgeAccess.gameTime(); // getWorldTotalTime
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.EnumDifficulty func_176130_y() {
        legacybridge.facade.Stub.hit("WorldInfo.func_176130_y()Lnet/minecraft/world/EnumDifficulty;");
        return null;
    }
    public void func_176144_a(legacybridge.v1122.net.minecraft.world.EnumDifficulty p0) {
        legacybridge.facade.Stub.hit("WorldInfo.func_176144_a(Lnet/minecraft/world/EnumDifficulty;)V");
    }
    public void setAdditionalProperties(java.util.Map p0) {
        legacybridge.facade.Stub.hit("WorldInfo.setAdditionalProperties(Ljava/util/Map;)V");
    }
    public legacybridge.v1122.net.minecraft.nbt.NBTBase getAdditionalProperty(java.lang.String p0) {
        legacybridge.facade.Stub.hit("WorldInfo.getAdditionalProperty(Ljava/lang/String;)Lnet/minecraft/nbt/NBTBase;");
        return null;
    }
    private int legacyBridgeSpawn(int axis) { return legacyBridgeAccess == null ? 0 : legacyBridgeAccess.worldSpawn()[axis]; }
    /** getSpawnX/Y/Z */
    public int func_76079_c() { return legacyBridgeSpawn(0); }
    public int func_76075_d() { return legacyBridgeSpawn(1); }
    public int func_76074_e() { return legacyBridgeSpawn(2); }
    // shortcut: rain and thunder counters read 0, and the spawn, total time and command setting can't be changed from here.
    public int func_76071_n() { return 0; }
    public int func_76083_p() { return 0; }
    public void func_82572_b(long time) {}
    public void func_176143_a(legacybridge.v1122.net.minecraft.util.math.BlockPos spawn) {}
    public boolean func_76089_r() { return false; }
    /** setTerrainType */
    public void func_76085_a(legacybridge.v1122.net.minecraft.world.WorldType type) { legacyBridgeType = type; }
    public legacybridge.v1122.net.minecraft.world.GameRules func_82574_x() { return new legacybridge.v1122.net.minecraft.world.GameRules(legacyBridgeAccess); }
}
