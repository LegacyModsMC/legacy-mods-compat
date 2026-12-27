// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraftforge.common;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BiomeManager {
    public static void addBiome(legacybridge.v1122.net.minecraftforge.common.BiomeManager.BiomeType p0, legacybridge.v1122.net.minecraftforge.common.BiomeManager.BiomeEntry p1) {
        TYPES.computeIfAbsent(p0, k -> new java.util.concurrent.CopyOnWriteArrayList<>()).add(p1);
    }
    public static com.google.common.collect.ImmutableList getBiomes(legacybridge.v1122.net.minecraftforge.common.BiomeManager.BiomeType p0) {
        var out = com.google.common.collect.ImmutableList.<BiomeEntry>builder();
        for (String v : VANILLA.get(p0)) {
            int at = v.indexOf('*');
            var b = (legacybridge.v1122.net.minecraft.world.biome.Biome) legacybridge.v1122.net.minecraftforge.fml.common.registry.ForgeRegistries.BIOMES.getValue(new legacybridge.v1122.net.minecraft.util.ResourceLocation(v.substring(0, at)));
            if (b != null) out.add(new BiomeEntry(b, Integer.parseInt(v.substring(at + 1)))); // null only before the backend listed them (unit tests)
        }
        return out.addAll(legacyBridgeAdded(p0)).build();
    }
    /** 1.12.2's own lists, by today's biome ids, with their weights */
    public static final java.util.Map<BiomeType, java.util.List<String>> VANILLA = java.util.Map.of(
            BiomeType.DESERT, java.util.List.of("minecraft:desert*30", "minecraft:savanna*20", "minecraft:plains*10"),
            BiomeType.WARM, java.util.List.of("minecraft:forest*10", "minecraft:dark_forest*10", "minecraft:windswept_hills*10", "minecraft:plains*10", "minecraft:birch_forest*10", "minecraft:swamp*10"),
            BiomeType.COOL, java.util.List.of("minecraft:forest*10", "minecraft:windswept_hills*10", "minecraft:taiga*10", "minecraft:plains*10"),
            BiomeType.ICY, java.util.List.of("minecraft:snowy_plains*30", "minecraft:snowy_taiga*10"));
    /** Only what mods added. */
    public static java.util.List<BiomeEntry> legacyBridgeAdded(BiomeType t) { return TYPES.getOrDefault(t, java.util.List.of()); }
    private static final java.util.Map<BiomeType, java.util.List<BiomeEntry>> TYPES = new java.util.concurrent.ConcurrentHashMap<>();
    protected BiomeManager() {}

    public static class BiomeEntry extends legacybridge.v1122.net.minecraft.util.WeightedRandom.Item {
        public legacybridge.v1122.net.minecraft.world.biome.Biome biome;
        public BiomeEntry(legacybridge.v1122.net.minecraft.world.biome.Biome p0, int p1) {
            super(p1);
            biome = p0;
        }
        protected BiomeEntry() {}
    }

    public enum BiomeType {
        DESERT, WARM, COOL, ICY;
    }
}
