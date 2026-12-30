package legacybridge.v1122.net.minecraft.world.biome;

/**
 * The legacy face of one modern biome (D18): its id and its BiomeDictionary type names. One per biome id.
 * It lives among 1.12.2's own classes because mods tell vanilla biomes from modded ones by the class name containing "net.minecraft".
 */
public final class BridgedBiome extends legacybridge.v1122.net.minecraft.world.biome.Biome {
    private static final java.util.Map<String, BridgedBiome> BY_ID = new java.util.concurrent.ConcurrentHashMap<>();
    private static final java.util.List<legacybridge.v1122.net.minecraft.world.biome.Biome> BY_NUMBER = new java.util.concurrent.CopyOnWriteArrayList<>();

    private final String id;
    private volatile java.util.Set<String> types;
    /** true while types/climate are the early guess from tag files (no world yet); the first real lookup replaces them */
    private volatile boolean approximate;
    private final int number;
    private volatile float temperature, rainfall;

    private BridgedBiome(String id, java.util.Set<String> types, float[] climate, int number) {
        this.id = id;
        this.types = java.util.Set.copyOf(types);
        this.temperature = climate[0];
        this.rainfall = climate[1];
        this.number = number;
        field_76791_y = nameOf(id);
        // never spawned from here (the modern game does that): mods only look whether a biome has monsters (Thaumcraft's angry zombies)
        if (types.contains("NETHER")) field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityPigZombie.class, 100, 4, 4));
        else if (types.contains("END")) field_76761_J.add(new SpawnListEntry(legacybridge.v1122.net.minecraft.entity.monster.EntityEnderman.class, 10, 4, 4));
        else if (!types.contains("MUSHROOM") && !types.contains("VOID")) legacyBridgeDefaultMobs();
    }

    public static synchronized BridgedBiome of(String id, java.util.function.Supplier<java.util.Set<String>> types, java.util.function.Supplier<float[]> climate) {
        BridgedBiome b = BY_ID.get(id);
        if (b != null && b.approximate) { b.types = java.util.Set.copyOf(types.get()); float[] c = climate.get(); b.temperature = c[0]; b.rainfall = c[1]; b.approximate = false; }
        if (b == null) {
            b = new BridgedBiome(id, types.get(), climate.get(), BY_NUMBER.size());
            BY_ID.put(id, b);
            BY_NUMBER.add(b);
            legacyBridgeRegister(b);
        }
        return b;
    }

    /** 1.12.2's Biome.registerBiome: into Biome.REGISTRY under its registry name and number (a mod's own: when it registers, see ForgeRegistries.BIOMES). */
    public static synchronized void legacyBridgeRegister(legacybridge.v1122.net.minecraft.world.biome.Biome b) { field_185377_q.func_177775_a(numberOf(b), b.getRegistryName(), b); }

    /** 1.12.2's names of the biomes that go by another one now; mods' config files name biomes so. The others' names are their ids in words. */
    private static final java.util.Map<String, String> OLD_NAMES = java.util.Map.ofEntries(
            java.util.Map.entry("windswept_hills", "Extreme Hills"), java.util.Map.entry("windswept_forest", "Extreme Hills+"), java.util.Map.entry("windswept_gravelly_hills", "Extreme Hills M"),
            java.util.Map.entry("windswept_savanna", "Savanna M"), java.util.Map.entry("swamp", "Swampland"), java.util.Map.entry("nether_wastes", "Hell"),
            java.util.Map.entry("snowy_plains", "Ice Plains"), java.util.Map.entry("ice_spikes", "Ice Plains Spikes"), java.util.Map.entry("snowy_taiga", "Cold Taiga"),
            java.util.Map.entry("snowy_beach", "Cold Beach"), java.util.Map.entry("stony_shore", "Stone Beach"), java.util.Map.entry("dark_forest", "Roofed Forest"),
            java.util.Map.entry("frozen_ocean", "FrozenOcean"), java.util.Map.entry("frozen_river", "FrozenRiver"), java.util.Map.entry("mushroom_fields", "MushroomIsland"),
            java.util.Map.entry("sparse_jungle", "JungleEdge"), java.util.Map.entry("badlands", "Mesa"), java.util.Map.entry("wooded_badlands", "Mesa Plateau F"),
            java.util.Map.entry("eroded_badlands", "Mesa (Bryce)"), java.util.Map.entry("old_growth_birch_forest", "Birch Forest M"),
            java.util.Map.entry("old_growth_pine_taiga", "Mega Taiga"), java.util.Map.entry("old_growth_spruce_taiga", "Mega Spruce Taiga"));
    private static String nameOf(String id) {
        String old = id.startsWith("minecraft:") ? OLD_NAMES.get(id.substring(10)) : null;
        if (old != null) return old;
        var words = new StringBuilder();
        for (String w : id.substring(id.indexOf(':') + 1).split("[_/]")) if (!w.isEmpty()) words.append(words.isEmpty() ? "" : " ").append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        return words.toString();
    }

    /** A vanilla biome known before any world exists (mods list biomes in init: Chickens' spawn list): guessed types and climate, corrected by the first real lookup. */
    public static synchronized BridgedBiome early(String id, java.util.Set<String> types, float[] climate) {
        BridgedBiome b = BY_ID.get(id);
        if (b == null) { b = of(id, () -> types, () -> climate); b.approximate = true; }
        return b;
    }

    /** The biome a mod registered itself under that id (Thaumcraft's Magical Forest), or null for a vanilla or modern one. */
    public static legacybridge.v1122.net.minecraft.world.biome.Biome modBiome(String id) {
        var b = legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BIOMES.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(id));
        return b instanceof legacybridge.v1122.net.minecraft.world.biome.Biome m && !(m instanceof BridgedBiome) ? m : null;
    }

    public static legacybridge.v1122.net.minecraft.world.biome.Biome byNumber(int n) { return n >= 0 && n < BY_NUMBER.size() ? BY_NUMBER.get(n) : null; }
    /** getIdForBiome: a mod's own biome is numbered the first time something asks, in the same list. */
    public static synchronized int numberOf(legacybridge.v1122.net.minecraft.world.biome.Biome b) {
        if (b == null) return -1;
        if (b instanceof BridgedBiome bb) return bb.number;
        int n = BY_NUMBER.indexOf(b);
        if (n < 0) { n = BY_NUMBER.size(); BY_NUMBER.add(b); }
        return n;
    }
    public String id() { return id; }
    public java.util.Set<String> types() { return types; }
    /** 1.12.2's numeric biome id. shortcut: numbered in order of first use, not saved; fine while nothing stores them. */
    public int number() { return number; }
    /** getDefaultTemperature */
    @Override public float func_185353_n() { return temperature; }
    /** getRainfall */
    @Override public float func_76727_i() { return rainfall; }
    /** getTemperature: colder above y 64, as 1.12.2. shortcut: without 1.12.2's temperature noise; add it if a mod's behaviour depends on the patchiness. */
    @Override public float func_180626_a(legacybridge.v1122.net.minecraft.util.math.BlockPos pos) {
        return pos.func_177956_o() > 64 ? temperature - (pos.func_177956_o() - 64) * 0.05F / 30F : temperature;
    }
    /** getRegistryName: the modern biome's id (BuildCraft's oil generator tells biomes apart by it) */
    @Override public legacybridge.v1122.net.minecraft.util.ResourceLocation getRegistryName() { return new legacybridge.v1122.net.minecraft.util.ResourceLocation(id); }
    /** isSnowyBiome (getEnableSnow) */
    @Override public boolean func_150559_j() { return temperature < 0.15F; }
    @Override public String toString() { return "BridgedBiome[" + id + "]"; }

    /** 1.12.2's height (base, variation) of the vanilla biome this stands for: mod world generators shape their land with it. */
    private float[] legacyBridgeHeights() {
        String n = String.valueOf(getRegistryName());
        return n.contains("deep") && n.contains("ocean") ? new float[] {-1.8F, 0.1F} : n.contains("ocean") ? new float[] {-1F, 0.1F} : n.contains("river") ? new float[] {-0.5F, 0F}
                : n.contains("swamp") ? new float[] {-0.2F, 0.1F} : n.contains("beach") || n.contains("shore") ? new float[] {0F, 0.025F}
                : n.contains("windswept") || n.contains("peaks") || n.contains("slopes") ? new float[] {1F, 0.5F} : n.contains("plains") || n.contains("desert") || n.contains("savanna") ? new float[] {0.125F, 0.05F}
                : n.contains("taiga") ? new float[] {0.2F, 0.2F} : new float[] {0.1F, 0.2F};
    }
    @Override public float func_185355_j() { return legacyBridgeHeights()[0]; }
    @Override public float func_185360_m() { return legacyBridgeHeights()[1]; }
}
