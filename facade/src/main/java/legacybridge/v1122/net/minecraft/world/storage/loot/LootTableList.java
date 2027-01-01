package legacybridge.v1122.net.minecraft.world.storage.loot;

import legacybridge.v1122.net.minecraft.util.ResourceLocation;

public class LootTableList {
    private static final java.util.Set<ResourceLocation> LOOT_TABLES = java.util.Collections.synchronizedSet(new java.util.LinkedHashSet<>());
    /** getAll: every loot table registered so far (vanilla ones this class names, and the mods'). */
    public static java.util.Set<ResourceLocation> func_186374_a() { return java.util.Collections.unmodifiableSet(new java.util.LinkedHashSet<>(LOOT_TABLES)); }
    public static final ResourceLocation field_186419_a = func_186375_a(new ResourceLocation("minecraft", "empty")); // vanilla 1.12.2
    public static final ResourceLocation field_186427_i = func_186375_a(new ResourceLocation("minecraft", "chests/stronghold_crossing")); // vanilla 1.12.2
    public static final ResourceLocation field_186429_k = func_186375_a(new ResourceLocation("minecraft", "chests/desert_pyramid")); // vanilla 1.12.2
    public static final ResourceLocation field_186430_l = func_186375_a(new ResourceLocation("minecraft", "chests/jungle_temple")); // vanilla 1.12.2
    public static final ResourceLocation field_186386_ak = func_186375_a(new ResourceLocation("minecraft", "entities/wither_skeleton")); // vanilla 1.12.2
    public static ResourceLocation func_186375_a(ResourceLocation p0) {
        // register, as 1.12.2: remembers the name and hands it back; a name registered twice is an error there
        if (!LOOT_TABLES.add(p0)) throw new IllegalArgumentException(p0 + " is already a registered built-in loot table");
        return p0;
    }
    public static final ResourceLocation field_186435_q = func_186375_a(new ResourceLocation("minecraft", "entities/spider")); // vanilla 1.12.2
    protected LootTableList() {}
    public static ResourceLocation field_186422_d = func_186375_a(new ResourceLocation("chests/simple_dungeon"));
    public static ResourceLocation field_186426_h = func_186375_a(new ResourceLocation("chests/stronghold_library"));
}
