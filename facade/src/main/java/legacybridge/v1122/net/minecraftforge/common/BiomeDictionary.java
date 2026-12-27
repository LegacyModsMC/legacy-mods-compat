// Started as a GENERATED STUB by tools/stubgen; implemented over the modern game's biome tags (D18).
package legacybridge.v1122.net.minecraftforge.common;

/**
 * 1.12.2 Forge's biome types. A biome's types come from Tier 3 (the modern biome's c:is_* / minecraft:is_*
 * tags, see legacybridge.v1122.net.minecraft.world.biome.BridgedBiome) plus any a mod adds with addTypes.
 */
@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class BiomeDictionary {
    private static final java.util.Map<legacybridge.v1122.net.minecraft.world.biome.Biome, java.util.Set<Type>> ADDED = new java.util.concurrent.ConcurrentHashMap<>();

    protected BiomeDictionary() {}

    public static java.util.Set getTypes(legacybridge.v1122.net.minecraft.world.biome.Biome biome) {
        java.util.Set<Type> out = new java.util.HashSet<>(ADDED.getOrDefault(biome, java.util.Set.of()));
        if (biome instanceof legacybridge.v1122.net.minecraft.world.biome.BridgedBiome b) for (String n : b.types()) { Type t = Type.byName.get(n); if (t != null) out.add(t); }
        return out;
    }

    public static boolean hasType(legacybridge.v1122.net.minecraft.world.biome.Biome biome, Type type) { return getTypes(biome).contains(type); }

    /** A null biome (a mod's own that was never made) is skipped. */
    public static void addTypes(legacybridge.v1122.net.minecraft.world.biome.Biome biome, Type[] types) {
        if (biome == null) return;
        ADDED.computeIfAbsent(biome, k -> java.util.concurrent.ConcurrentHashMap.newKeySet()).addAll(java.util.Arrays.asList(types));
    }

    public static class Type {
        private static final java.util.Map<String, Type> byName = new java.util.concurrent.ConcurrentHashMap<>();
        private final String name;
        private Type(String name) { this.name = name; byName.put(name, this); }
        protected Type() { this.name = "?"; }
        public String getName() { return name; }
        @Override public String toString() { return name; }
        /** The names Tier 3 looks for as modern biome tags (c:is_hot, minecraft:is_ocean, ...). */
        public static java.util.Set<String> names() { return java.util.Collections.unmodifiableSet(byName.keySet()); }

        public static Type HOT = new Type("HOT"), COLD = new Type("COLD"), WET = new Type("WET"), DRY = new Type("DRY"), SAVANNA = new Type("SAVANNA"),
                JUNGLE = new Type("JUNGLE"), DEAD = new Type("DEAD"), NETHER = new Type("NETHER"), END = new Type("END"), MUSHROOM = new Type("MUSHROOM"),
                OCEAN = new Type("OCEAN"), RIVER = new Type("RIVER"), WATER = new Type("WATER"), FOREST = new Type("FOREST"), PLAINS = new Type("PLAINS"),
                MOUNTAIN = new Type("MOUNTAIN"), HILLS = new Type("HILLS"), SWAMP = new Type("SWAMP"), SANDY = new Type("SANDY"), WASTELAND = new Type("WASTELAND"), CONIFEROUS = new Type("CONIFEROUS"),
                MAGICAL = new Type("MAGICAL"), SPOOKY = new Type("SPOOKY"), LUSH = new Type("LUSH"), MESA = new Type("MESA"), DENSE = new Type("DENSE"), SNOWY = new Type("SNOWY"),
                BEACH = new Type("BEACH"), SPARSE = new Type("SPARSE"), RARE = new Type("RARE"), VOID = new Type("VOID");
    }
    // ---- added by tools/stubgen --merge
    public static java.util.Set getBiomes(legacybridge.v1122.net.minecraftforge.common.BiomeDictionary.Type p0) {
        // shortcut: vanilla biomes only once something has asked for them as a BridgedBiome
        java.util.Set<legacybridge.v1122.net.minecraft.world.biome.Biome> out = new java.util.LinkedHashSet<>();
        ADDED.forEach((b, ts) -> { if (ts.contains(p0)) out.add(b); });
        for (int i = 0; legacybridge.v1122.net.minecraft.world.biome.BridgedBiome.byNumber(i) != null; i++) { var b = legacybridge.v1122.net.minecraft.world.biome.BridgedBiome.byNumber(i); if (hasType(b, p0)) out.add(b); }
        return out;
    }
}
