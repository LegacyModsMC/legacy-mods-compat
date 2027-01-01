package legacybridge.v1122.net.minecraftforge.common;

import java.util.List;
import java.util.Map;
import legacybridge.v1122.net.minecraft.world.biome.Biome;

public class BiomeManager {
    public static void addBiome(BiomeManager.BiomeType p0, BiomeManager.BiomeEntry p1) {
        TYPES.computeIfAbsent(p0, k -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(p1);
    }
    public static com.google.common.collect.ImmutableList getBiomes(BiomeManager.BiomeType p0) {
        var out = com.google.common.collect.ImmutableList.<BiomeEntry>builder();
        for (String v : VANILLA.get(p0)) {
            int at = v.indexOf('*');
            var b = (Biome) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BIOMES.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(v.substring(0, at)));
            if (b != null) out.add(new BiomeEntry(b, Integer.parseInt(v.substring(at + 1)))); // null only before the backend listed them (unit tests)
        }
        return out.addAll(legacyBridgeAdded(p0)).build();
    }
    /** 1.12.2's own lists, by today's biome ids, with their weights */
    public static final Map<BiomeType, List<String>> VANILLA = Map.of(
            BiomeType.DESERT, List.of("minecraft:desert*30", "minecraft:savanna*20", "minecraft:plains*10"),
            BiomeType.WARM, List.of("minecraft:forest*10", "minecraft:dark_forest*10", "minecraft:windswept_hills*10", "minecraft:plains*10", "minecraft:birch_forest*10", "minecraft:swamp*10"),
            BiomeType.COOL, List.of("minecraft:forest*10", "minecraft:windswept_hills*10", "minecraft:taiga*10", "minecraft:plains*10"),
            BiomeType.ICY, List.of("minecraft:snowy_plains*30", "minecraft:snowy_taiga*10"));
    /** Only what mods added. */
    public static List<BiomeEntry> legacyBridgeAdded(BiomeType t) { return TYPES.getOrDefault(t, List.of()); }
    private static final Map<BiomeType, List<BiomeEntry>> TYPES = new java.util.concurrent.ConcurrentHashMap<>();
    protected BiomeManager() {}

    public static class BiomeEntry extends legacybridge.v1122.net.minecraft.util.WeightedRandom.Item {
        public Biome biome;
        public BiomeEntry(Biome p0, int p1) {
            super(p1);
            biome = p0;
        }
        protected BiomeEntry() {}
    }

    public enum BiomeType {
        DESERT, WARM, COOL, ICY;
    }
}
