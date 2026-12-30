// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.biome;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BiomeProvider {
    /** getBiome(pos, default): the world's biome there (BridgedWorld's provider overrides func_180631_a) */
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_180300_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos, legacybridge.v1122.net.minecraft.world.biome.Biome def) { legacybridge.v1122.net.minecraft.world.biome.Biome b = func_180631_a(pos); return b != null ? b : def; }
    protected BiomeProvider() {}
    // ---- base behaviour: one default biome everywhere; subclasses (GenLayer based or BridgedWorld's) override
    public BiomeProvider(legacybridge.v1122.net.minecraft.world.storage.WorldInfo info) {}
    private legacybridge.v1122.net.minecraft.world.biome.Biome legacyBridgeDefault() {
        try { legacybridge.v1122.net.minecraft.world.biome.Biome b = legacybridge.v1122.net.minecraft.world.biome.Biome.func_150568_d(1); return b; } catch (RuntimeException e) { return null; }
    }
    public java.util.List func_76932_a() {
        java.util.List l = new java.util.ArrayList(); legacybridge.v1122.net.minecraft.world.biome.Biome b = legacyBridgeDefault(); if (b != null) l.add(b); return l;
    }
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_180631_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        legacybridge.v1122.net.minecraft.world.biome.Biome[] r = func_76933_b(null, pos.func_177958_n(), pos.func_177952_p(), 1, 1);
        return r[0];
    }
    /** getBiomesForGeneration */
    public legacybridge.v1122.net.minecraft.world.biome.Biome[] func_76937_a(legacybridge.v1122.net.minecraft.world.biome.Biome[] out, int x, int z, int w, int h) {
        if (out == null || out.length < w * h) out = new legacybridge.v1122.net.minecraft.world.biome.Biome[w * h];
        java.util.Arrays.fill(out, 0, w * h, legacyBridgeDefault());
        return out;
    }
    /** getBiomes */
    public legacybridge.v1122.net.minecraft.world.biome.Biome[] func_76933_b(legacybridge.v1122.net.minecraft.world.biome.Biome[] out, int x, int z, int w, int h) { return func_76931_a(out, x, z, w, h, true); }
    public legacybridge.v1122.net.minecraft.world.biome.Biome[] func_76931_a(legacybridge.v1122.net.minecraft.world.biome.Biome[] out, int x, int z, int w, int h, boolean cache) { return func_76937_a(out, x, z, w, h); }
    public boolean func_76940_a(int x, int z, int r, java.util.List allowed) { return true; }
    public legacybridge.v1122.net.minecraft.util.math.BlockPos func_180630_a(int x, int z, int r, java.util.List allowed, java.util.Random rand) { return new legacybridge.v1122.net.minecraft.util.math.BlockPos(x, 0, z); }
    public void func_76938_b() {}
    public legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] getModdedBiomeGenerators(legacybridge.v1122.net.minecraft.world.WorldType p0, long p1, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] p2) {
        return p2;
    }
    public boolean func_190944_c() {
        return false;
    }
    public legacybridge.v1122.net.minecraft.world.biome.Biome func_190943_d() {
        return null;
    }
    // ---- added by tools/stubgen --merge
    public float func_76939_a(float p0, int p1) {
        legacybridge.facade.Stub.hit("BiomeProvider.func_76939_a(FI)F");
        return 0F;
    }
}
