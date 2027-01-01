package legacybridge.v1122.net.minecraft.world.biome;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import legacybridge.v1122.net.minecraft.block.BlockFlower;
import legacybridge.v1122.net.minecraft.init.Blocks;
import legacybridge.v1122.net.minecraft.util.math.BlockPos;
import legacybridge.v1122.net.minecraft.world.World;

public abstract class Biome extends legacybridge.v1122.net.minecraftforge.registries.IForgeRegistryEntry.Impl {
    /** getIdForBiome */
    public static int func_185362_a(Biome b) { return BridgedBiome.numberOf(b); }
    public float func_180626_a(BlockPos p0) {
        float t = props == null ? 0.5F : props.temperature; // shortcut: no 1.12.2 temperature noise
        return p0.func_177956_o() > 64 ? t - (p0.func_177956_o() - 64) * 0.05F / 30F : t;
    }
    public float func_76727_i() {
        return props == null ? 0F : props.rainfall;
    }
    protected Biome() { legacyBridgeGround(); }
    /** getDefaultTemperature */
    public float func_185353_n() { return props == null ? 0.8F : props.temperature; }
    /** getBiome(int) */
    public static Biome func_185357_a(int n) { return BridgedBiome.byNumber(n); }
    /** Biome settings, kept as data (1.12.2 defaults) */
    public static class BiomeProperties {
        public final String biomeName;
        public float temperature = 0.5F, rainfall = 0.5F, baseHeight = 0.1F, heightVariation = 0.2F;
        public boolean enableSnow, enableRain = true;
        public BiomeProperties(String name) { biomeName = name; }
        /** setTemperature */
        public BiomeProperties func_185410_a(float v) { temperature = v; return this; }
        public String baseBiomeRegName;
        /** setBaseBiome (marks a mutated variant) */
        public BiomeProperties func_185399_a(String name) { baseBiomeRegName = name; return this; }
        /** setRainfall */
        public BiomeProperties func_185395_b(float v) { rainfall = v; return this; }
        /** setBaseHeight */
        public BiomeProperties func_185398_c(float v) { baseHeight = v; return this; }
        /** setHeightVariation */
        public BiomeProperties func_185400_d(float v) { heightVariation = v; return this; }
        /** setRainDisabled */
        public BiomeProperties func_185396_a() { enableRain = false; return this; }
        /** setSnowEnabled */
        public BiomeProperties func_185411_b() { enableSnow = true; return this; }
        public int waterColor = 0xFFFFFF; // white: the water texture's own colour
        /** setWaterColor */
        public BiomeProperties func_185402_a(int v) { waterColor = v; return this; }
        protected BiomeProperties() { this(null); }
    }
    public static class SpawnListEntry extends legacybridge.v1122.net.minecraft.util.WeightedRandom.Item {
        public Class field_76300_b; // entityClass
        public int field_76301_c, field_76299_d; // minGroupCount, maxGroupCount
        public SpawnListEntry(Class entity, int weight, int min, int max) { super(weight); field_76300_b = entity; field_76301_c = min; field_76299_d = max; }
        protected SpawnListEntry() {}
    }
    /** getBiome(int), the older name for getBiomeForId */
    public static Biome func_150568_d(int n) { return func_185357_a(n); }
    public String func_185359_l() {
        return field_76791_y; // getBiomeName
    }
    public static legacybridge.v1122.net.minecraft.world.gen.NoiseGeneratorPerlin field_180281_af = new legacybridge.v1122.net.minecraft.world.gen.NoiseGeneratorPerlin(new Random(2345L), 1); // GRASS_COLOR_NOISE
    /** REGISTRY: every bridged biome from when it is first known, and the mods' own (BridgedBiome.legacyBridgeRegister) */
    public static legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced field_185377_q = new legacybridge.v1122.net.minecraft.util.registry.RegistryNamespaced();
    public legacybridge.v1122.net.minecraft.block.state.IBlockState field_76752_A;
    public legacybridge.v1122.net.minecraft.block.state.IBlockState field_76753_B;
    public BiomeDecorator field_76760_I = new BiomeDecorator(true);
    public List field_76761_J = new ArrayList();
    public List field_76762_K = new ArrayList();
    public List field_76755_L = new ArrayList();
    public List field_82914_M = new ArrayList();
    public Biome(Biome.BiomeProperties p0) {
        props = p0;
        field_76791_y = p0.biomeName;
        legacyBridgeGround();
        legacyBridgeDefaultMobs();
    }
    /** 1.12.2's default mobs; a mod's constructor adds to these lists or clears them */
    protected final void legacyBridgeDefaultMobs() {
        field_76762_K.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntitySheep.class, 12, 4, 4));
        field_76762_K.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntityPig.class, 10, 4, 4));
        field_76762_K.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntityChicken.class, 10, 4, 4));
        field_76762_K.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntityCow.class, 8, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntitySpider.class, 100, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityZombie.class, 95, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityZombieVillager.class, 5, 1, 1));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntitySkeleton.class, 100, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityCreeper.class, 100, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntitySlime.class, 100, 4, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityEnderman.class, 10, 1, 4));
        field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityWitch.class, 5, 1, 1));
        field_76755_L.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntitySquid.class, 10, 4, 4));
        field_82914_M.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.passive.EntityBat.class, 10, 8, 8));
    }
    /** The settings the mod built this biome with; null for a BridgedBiome. */
    public BiomeProperties legacyBridgeProperties() { return props; }
    /** shortcut: grass over dirt for every biome (a BridgedBiome's real surface blocks are the modern biome's, which the bridge does not read) */
    private void legacyBridgeGround() {
        try { field_76752_A = Blocks.field_150349_c.func_176223_P(); field_76753_B = Blocks.field_150346_d.func_176223_P(); } catch (RuntimeException e) {}
    }
    private BiomeProperties props;
    public legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenAbstractTree func_150567_a(Random p0) {
        return null; // getRandomTreeFeature. shortcut: no tree unless the mod names its own (1.12.2: vanilla oaks); port WorldGenTrees when a mod's biome relies on it
    }
    public legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenerator func_76730_b(Random p0) {
        return new legacybridge.v1122.net.minecraft.world.gen.feature.WorldGenTallGrass(legacybridge.v1122.net.minecraft.block.BlockTallGrass.EnumType.GRASS); // getRandomWorldGenForGrass
    }
    public BlockFlower.EnumFlowerType func_180623_a(Random p0, BlockPos p1) {
        return p0.nextInt(3) > 0 ? BlockFlower.EnumFlowerType.DANDELION : BlockFlower.EnumFlowerType.POPPY; // pickRandomFlower
    }
    public List func_76747_a(legacybridge.v1122.net.minecraft.entity.EnumCreatureType p0) {
        return switch (p0) { case MONSTER -> field_76761_J; case CREATURE -> field_76762_K; case WATER_CREATURE -> field_76755_L; default -> field_82914_M; };
    }
    public void func_180624_a(World p0, Random p1, BlockPos p2) {
        field_76760_I.legacyBridgeDecorate(p0, p1, this, p2); // decorate
    }
    public int getWaterColorMultiplier() {
        return props == null ? 0xFFFFFF : props.waterColor;
    }
    public boolean func_150559_j() {
        return props != null && props.enableSnow; // getEnableSnow
    }
    /** getBiome(id, fallback) */
    public static Biome func_180276_a(int n, Biome fallback) {
        var b = func_185357_a(n);
        return b == null ? fallback : b;
    }
    public String field_76791_y; // biomeName
    /** genTerrainBlocks */
    public void func_180622_a(World world, Random rand, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer, int x, int z, double noise) {
        func_180628_b(world, rand, primer, x, z, noise);
    }
    /** generateBiomeTerrain: the biome's top and filler over stone, water below sea level, bedrock at the bottom. shortcut: no sandstone under sand, no ice. */
    public final void func_180628_b(World world, Random rand, legacybridge.v1122.net.minecraft.world.chunk.ChunkPrimer primer, int x, int z, double noise) {
        var air = Blocks.field_150350_a.func_176223_P();
        var stone = Blocks.field_150348_b.func_176223_P();
        var top = field_76752_A;
        var filler = field_76753_B;
        int sea = 63, left = -1, depth = (int) (noise / 3D + 3D + rand.nextDouble() * 0.25D);
        for (int y = 255; y >= 0; y--) {
            if (y <= rand.nextInt(5)) { primer.func_177855_a(z & 15, y, x & 15, Blocks.field_150357_h.func_176223_P()); continue; }
            var here = primer.func_177856_a(z & 15, y, x & 15);
            if (here.func_177230_c() == Blocks.field_150350_a) { left = -1; continue; }
            if (here.func_177230_c() != stone.func_177230_c()) continue;
            if (left == -1) {
                if (depth <= 0) { top = air; filler = stone; }
                else if (y >= sea - 4 && y <= sea + 1) { top = field_76752_A; filler = field_76753_B; }
                if (y < sea && (top == null || top == air)) top = Blocks.field_150355_j.func_176223_P();
                left = depth;
                if (y >= sea - 1) primer.func_177855_a(z & 15, y, x & 15, top);
                else if (y < sea - 7 - depth) { top = air; filler = stone; primer.func_177855_a(z & 15, y, x & 15, Blocks.field_150351_n.func_176223_P()); }
                else primer.func_177855_a(z & 15, y, x & 15, filler);
            } else if (left > 0) { left--; primer.func_177855_a(z & 15, y, x & 15, filler); }
        }
    }
    /** getBaseHeight */
    public float func_185355_j() { return legacyBridgeProperties() == null ? 0.1F : legacyBridgeProperties().baseHeight; }
    /** getHeightVariation */
    public float func_185360_m() { return legacyBridgeProperties() == null ? 0.2F : legacyBridgeProperties().heightVariation; }
    public enum TempCategory {
        OCEAN, COLD, MEDIUM, WARM;
    }
}
