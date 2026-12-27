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
    /** setWorld: keep the world, then init (1.12.2 order). */
    public final void func_76558_a(legacybridge.v1122.net.minecraft.world.World world) {
        field_76579_a = world;
        func_76572_b();
    }
    /** getBiomeProvider */
    public legacybridge.v1122.net.minecraft.world.biome.BiomeProvider func_177499_m() { return field_76578_c; }
    protected WorldProvider() {}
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
    public boolean func_76566_a(int p0, int p1) {
        legacybridge.facade.Stub.hit("WorldProvider.func_76566_a(II)Z");
        return false;
    }
    public float func_76563_a(long p0, float p1) {
        legacybridge.facade.Stub.hit("WorldProvider.func_76563_a(JF)F");
        return 0F;
    }
    public float[] func_76560_a(float p0, float p1) {
        legacybridge.facade.Stub.hit("WorldProvider.func_76560_a(FF)[F");
        return null;
    }
    public legacybridge.v1122.net.minecraft.util.math.Vec3d func_76562_b(float p0, float p1) {
        legacybridge.facade.Stub.hit("WorldProvider.func_76562_b(FF)Lnet/minecraft/util/math/Vec3d;");
        return null;
    }
    public boolean func_76567_e() {
        return true; // canRespawnHere: 1.12.2's default
    }
    public float func_76571_f() {
        legacybridge.facade.Stub.hit("WorldProvider.func_76571_f()F");
        return 0F;
    }
    public boolean func_76561_g() {
        return true; // isSkyColored
    }
    public double func_76565_k() {
        legacybridge.facade.Stub.hit("WorldProvider.func_76565_k()D");
        return 0D;
    }
    public boolean func_76568_b(int p0, int p1) {
        legacybridge.facade.Stub.hit("WorldProvider.func_76568_b(II)Z");
        return false;
    }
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
}
