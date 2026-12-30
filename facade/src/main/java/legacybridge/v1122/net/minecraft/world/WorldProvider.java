// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class WorldProvider {
    public legacybridge.v1122.net.minecraft.world.gen.IChunkGenerator func_186060_c() {
        legacybridge.facade.Stub.hit("WorldProvider.func_186060_c()Lnet/minecraft/world/gen/IChunkGenerator;");
        return null;
    }
    public int func_76557_i() {
        return 64; // getAverageGroundLevel, 1.12.2's default
    }
    /** doesWaterVaporize: only the Nether. */
    public boolean func_177500_n() { return getDimension() == -1; }
    public boolean func_177495_o() {
        return false; // isNether
    }
    private int legacyBridgeDimension;
    public int getDimension() { return legacyBridgeDimension; }
    /** Forge's setDimension: DimensionManager sets it on a new provider. */
    public void setDimension(int id) { legacyBridgeDimension = id; }
    /** getDimensionType: from the dimension id (a mod's provider overrides it). */
    public legacybridge.v1122.net.minecraft.world.DimensionType func_186058_p() {
        int d = getDimension();
        return d == -1 ? legacybridge.v1122.net.minecraft.world.DimensionType.NETHER : d == 1 ? legacybridge.v1122.net.minecraft.world.DimensionType.THE_END : legacybridge.v1122.net.minecraft.world.DimensionType.OVERWORLD;
    }
    /** The bridge's own providers only need to know their world (1.12.2: every provider has one). */
    public WorldProvider legacyBridgeAttach(legacybridge.v1122.net.minecraft.world.World world) { field_76579_a = world; return this; }
    /** setWorld: keep the world, then init (1.12.2 order). */
    public final void func_76558_a(legacybridge.v1122.net.minecraft.world.World world) {
        field_76579_a = world;
        func_76572_b();
        func_76556_a();
    }
    /** getBiomeProvider */
    public legacybridge.v1122.net.minecraft.world.biome.BiomeProvider func_177499_m() { return field_76578_c; }
    public WorldProvider() {}
    /** isSurfaceWorld */
    public boolean func_76569_d() { return true; }
    /** hasSkyLight */
    public boolean func_191066_m() { return true; }
    // ---- added by tools/stubgen --merge
    public int getHeight() {
        return 256;
    }
    public int getActualHeight() {
        return func_177495_o() ? 128 : 256;
    }
    public double getHorizon() {
        return 63D;
    }
    /** getMoonPhase: 0 = full */
    public int func_76559_b(long p0) { return (int) (p0 / 24000L % 8L + 8L) % 8; }
    public long getWorldTime() {
        return field_76579_a == null ? 0L : field_76579_a.func_72820_D();
    }
    // ---- added by tools/stubgen --merge
    public java.lang.String getSaveFolder() {
        return getDimension() == 0 ? null : "DIM" + getDimension();
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.world.World field_76579_a;
    public legacybridge.v1122.net.minecraft.world.biome.BiomeProvider field_76578_c;
    public boolean field_191067_f;
    /** init: a mod's provider makes its biome provider here; the default leaves the bridged world\'s. */
    protected void func_76572_b() {
    }
    public boolean func_76566_a(int x, int z) { return true; } // canCoordinateBeSpawn; shortcut: not the top block test
    /** calculateCelestialAngle: 1.12.2's eased day. */
    public float func_76563_a(long time, float partial) {
        float f = ((int) (time % 24000L) + partial) / 24000F - 0.25F;
        if (f < 0) f++;
        float eased = 1F - (float) ((Math.cos(f * Math.PI) + 1) / 2);
        return f + (eased - f) / 3F;
    }
    public float[] func_76560_a(float angle, float partial) { return null; } // no sunrise colours
    /** getFogColor: the overworld's, dimmed by night. */
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_76562_b(float angle, float partial) {
        float day = Math.max(0F, Math.min(1F, (float) Math.cos(angle * Math.PI * 2) * 2F + 0.5F));
        return new legacybridge.v1122.net.minecraft.util.math.Vec3d(0.7529412F * (day * 0.94F + 0.06F), 0.84705883F * (day * 0.94F + 0.06F), 1F * (day * 0.91F + 0.09F));
    }
    public boolean func_76567_e() {
        return true; // canRespawnHere: 1.12.2's default
    }
    public float func_76571_f() { return 128F; } // getCloudHeight
    public boolean func_76561_g() {
        return true; // isSkyColored
    }
    public double func_76565_k() { return 0.03125D; }
    public boolean func_76568_b(int x, int z) { return false; } // doesXZShowFog
    public int getRespawnDimension(legacybridge.v1122.net.minecraft.entity.player.EntityPlayerMP p0) {
        return 0;
    }
    public boolean canDoLightning(legacybridge.v1122.net.minecraft.world.chunk.Chunk p0) {
        return true;
    }
    public boolean canDoRainSnowIce(legacybridge.v1122.net.minecraft.world.chunk.Chunk p0) {
        return true;
    }
    public void func_186057_q() {
    }
    public void func_186059_r() {
    }
    public enum WorldSleepResult { ALLOW, DENY, BED_EXPLODES }
    /** Forge 1.12: beds work where you can respawn, explode elsewhere. */
    public WorldSleepResult canSleepAt(legacybridge.v1122.net.minecraft.entity.player.EntityPlayer player, legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return func_76567_e() ? WorldSleepResult.ALLOW : WorldSleepResult.BED_EXPLODES;
    }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_177496_h() {
        return null; // getSpawnCoordinate: only the End has one
    }
    public double getMovementFactor() {
        return func_177495_o() ? 8D : 1D;
    }
    private legacybridge.v1122.net.minecraftforge.client.IRenderHandler legacyBridgeSky;
    public legacybridge.v1122.net.minecraftforge.client.IRenderHandler getSkyRenderer() { return legacyBridgeSky; }
    public void setSkyRenderer(legacybridge.v1122.net.minecraftforge.client.IRenderHandler p0) {
        legacyBridgeSky = p0;
    }
    // ---- added by tools/stubgen --merge
    public float[] field_76573_f = new float[16]; // there from the start: a mod's init may hand it on
    /** generateLightBrightnessTable */
    protected void func_76556_a() {
        field_76573_f = new float[16];
        for (int i = 0; i < 16; i++) { float f = 1F - i / 15F; field_76573_f[i] = (1F - f) / (f * 3F + 1F); }
    }
    public float[] func_177497_p() { return field_76573_f; }
    public boolean shouldClientCheckLighting() { return getDimension() != 0; }
    private legacybridge.v1122.net.minecraftforge.client.IRenderHandler legacyBridgeCloud; // none: the game's own
    public legacybridge.v1122.net.minecraftforge.client.IRenderHandler getCloudRenderer() { return legacyBridgeCloud; }
    public void setCloudRenderer(legacybridge.v1122.net.minecraftforge.client.IRenderHandler p0) { legacyBridgeCloud = p0; }
    private legacybridge.v1122.net.minecraftforge.client.IRenderHandler legacyBridgeWeather; // none: the game's own
    public legacybridge.v1122.net.minecraftforge.client.IRenderHandler getWeatherRenderer() { return legacyBridgeWeather; }
    public void setWeatherRenderer(legacybridge.v1122.net.minecraftforge.client.IRenderHandler p0) { legacyBridgeWeather = p0; }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getRandomizedSpawnPoint() { return getSpawnPoint(); }
    public legacybridge.v1122.net.minecraft.world.biome.Biome getBiomeForCoords(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) { return field_76579_a.func_180494_b(pos); }
    public legacybridge.v1122.net.minecraft.util.math.Vec3d getSkyColor(legacybridge.v1122.net.minecraft.entity.Entity camera, float partial) { return new legacybridge.v1122.net.minecraft.util.math.Vec3d(0.47D, 0.65D, 1D); }
    public legacybridge.v1122.net.minecraft.util.math.Vec3d getCloudColor(float partial) { return new legacybridge.v1122.net.minecraft.util.math.Vec3d(1D, 1D, 1D); }
    // shortcut: weather is the game's; a mod provider's own rain rules are not asked for.
    public void calculateInitialWeather() {}
    public void updateWeather() {}
    public boolean canBlockFreeze(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean atEdge) { return false; }
    public boolean canSnowAt(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, boolean light) { return false; }
    public void setWorldTime(long time) { if (field_76579_a != null) field_76579_a.func_72877_b(time); }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos getSpawnPoint() {
        return field_76579_a instanceof legacybridge.facade.world.BridgedWorld w ? w.legacyBridgeSpawn() : field_76579_a.func_175694_M();
    }
    public void resetRainAndThunder() {}
    public boolean func_186056_c(int x, int z) { return true; } // canDropChunk
}
