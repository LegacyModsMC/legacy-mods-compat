package legacybridge.v1122.net.minecraft.world.biome;

import java.util.List;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;

public class BiomeProvider {
    /** getBiome(pos, default): the world's biome there (BridgedWorld's provider overrides func_180631_a) */
    public Biome func_180300_a(BlockPos pos, Biome def) { Biome b = func_180631_a(pos); return b != null ? b : def; }
    protected BiomeProvider() {}
    // ---- base behaviour: one default biome everywhere; subclasses (GenLayer based or BridgedWorld's) override
    public BiomeProvider(legacybridge.v1122.net.minecraft.world.storage.WorldInfo info) {}
    private Biome legacyBridgeDefault() {
        try { Biome b = Biome.func_150568_d(1); return b; } catch (RuntimeException e) { return null; }
    }
    public List func_76932_a() {
        List l = new java.util.ArrayList(); Biome b = legacyBridgeDefault(); if (b != null) l.add(b); return l;
    }
    public Biome func_180631_a(BlockPos pos) {
        Biome[] r = func_76933_b(null, pos.func_177958_n(), pos.func_177952_p(), 1, 1);
        return r[0];
    }
    /** getBiomesForGeneration */
    public Biome[] func_76937_a(Biome[] out, int x, int z, int w, int h) {
        if (out == null || out.length < w * h) out = new Biome[w * h];
        java.util.Arrays.fill(out, 0, w * h, legacyBridgeDefault());
        return out;
    }
    /** getBiomes */
    public Biome[] func_76933_b(Biome[] out, int x, int z, int w, int h) { return func_76931_a(out, x, z, w, h, true); }
    public Biome[] func_76931_a(Biome[] out, int x, int z, int w, int h, boolean cache) { return func_76937_a(out, x, z, w, h); }
    public boolean func_76940_a(int x, int z, int r, List allowed) { return true; }
    public BlockPos func_180630_a(int x, int z, int r, List allowed, java.util.Random rand) { return new BlockPos(x, 0, z); }
    public void func_76938_b() {}
    public legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] getModdedBiomeGenerators(legacybridge.v1122.net.minecraft.world.WorldType p0, long p1, legacybridge.v1122.net.minecraft.world.gen.layer.GenLayer[] p2) {
        return p2;
    }
    public boolean func_190944_c() {
        return false;
    }
    public Biome func_190943_d() {
        return null;
    }
}
