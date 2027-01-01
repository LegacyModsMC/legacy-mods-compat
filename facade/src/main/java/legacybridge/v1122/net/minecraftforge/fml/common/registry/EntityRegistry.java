// Started as a GENERATED STUB (tools/stubgen); now records what mods register (D20 note "mod entities").
package legacybridge.v1122.net.minecraftforge.fml.common.registry;

import java.util.List;
import legacybridge.v1122.net.minecraft.entity.EntityList;
import legacybridge.v1122.net.minecraft.util.ResourceLocation;
import legacybridge.v1122.net.minecraft.world.biome.Biome;

/** Forge 1.12.2's mod entity registry: each registration becomes one modern entity type (Tier 3, when entity types register). */
public class EntityRegistry {
    /** One registered mod entity: its id, class, tracking range (blocks), update frequency (ticks), whether velocity is sent, and its spawn egg's two colours (null: no egg). */
    public record Registration(ResourceLocation id, Class<?> type, String name, int trackingRange, int updateFrequency, boolean sendsVelocity, int[] egg) {}
    private static final List<Registration> REGISTERED = new java.util.ArrayList<>();

    public static void registerModEntity(ResourceLocation id, Class type, String name, int networkId, Object mod, int trackingRange, int updateFrequency, boolean sendsVelocity) {
        register(id, type, name, trackingRange, updateFrequency, sendsVelocity, null);
    }
    private static synchronized void register(ResourceLocation id, Class type, String name, int trackingRange, int updateFrequency, boolean sendsVelocity, int[] egg) {
        REGISTERED.add(new Registration(id, type, name, trackingRange, updateFrequency, sendsVelocity, egg));
        if (egg != null) EntityList.field_75627_a.put(id, new EntityList.EntityEggInfo(id, egg[0], egg[1]));
        legacybridge.v1122.net.minecraft.world.storage.loot.LootTableManager.legacyBridgeAddLoader(type.getClassLoader()); // the mod's loot tables sit in its jar
    }
    /** registerModEntity with spawn egg colours (ItemMonsterPlacer) */
    public static void registerModEntity(ResourceLocation id, Class type, String name, int networkId, Object mod, int trackingRange, int updateFrequency, boolean sendsVelocity, int eggPrimary, int eggSecondary) {
        register(id, type, name, trackingRange, updateFrequency, sendsVelocity, new int[] {eggPrimary, eggSecondary});
    }
    public static synchronized List<Registration> legacyBridgeRegistered() { return List.copyOf(REGISTERED); }
    protected EntityRegistry() {}
    /** One addSpawn call: the mod's wish for this entity class to appear naturally. */
    public record Spawn(Class type, int weight, int min, int max, legacybridge.v1122.net.minecraft.entity.EnumCreatureType kind, List<Biome> biomes) {}
    private static final List<Spawn> SPAWNS = new java.util.concurrent.CopyOnWriteArrayList<>();
    /** addSpawn: the backend's LegacySpawner spawns from legacyBridgeSpawns() near players */
    public static void addSpawn(Class type, int weight, int min, int max, legacybridge.v1122.net.minecraft.entity.EnumCreatureType kind, Biome... biomes) {
        SPAWNS.add(new Spawn(type, weight, min, max, kind, biomes == null ? List.of() : List.of(biomes)));
        // and on the biomes' own lists, as Forge: spawner mods (CustomMobSpawner) read those
        if (biomes != null) for (var biome : biomes) {
            List list = biome.func_76747_a(kind);
            list.removeIf(e -> ((Biome.SpawnListEntry) e).field_76300_b == type);
            list.add(new Biome.SpawnListEntry(type, weight, min, max));
        }
    }
    public static List<Spawn> legacyBridgeSpawns() { return List.copyOf(SPAWNS); }
    public static EntityEntry getEntry(Class p0) {
        if (VANILLA.containsKey(p0)) return VANILLA.get(p0);
        var own = (EntityEntry) legacyBridgeEntries().getValuesCollection().stream().filter(e -> ((EntityEntry) e).getEntityClass() == p0).findFirst().orElse(null);
        if (own != null) return own;
        var id = EntityList.func_191306_a(p0); // a vanilla entity
        if (id == null) return null;
        var e = new EntityEntry(p0, EntityList.legacyBridgeOldName(id));
        e.setRegistryName(id);
        VANILLA.put(p0, e);
        return e;
    }
    private static final java.util.Map<Class, EntityEntry> VANILLA = new java.util.concurrent.ConcurrentHashMap<>();
    /**
     * The entities registry as mods read it: every registered mod entity. shortcut: vanilla's are left out, so a mod that spawns from this list
     * (CustomMobSpawner takes over all spawning) leaves today's mobs to the modern game, which has many it doesn't know.
     */
    public static synchronized legacybridge.v1122.net.minecraftforge.registries.ForgeRegistry legacyBridgeEntries() {
        for (Registration r : REGISTERED) {
            if (ENTRIES.containsKey(r.id())) continue;
            var e = new EntityEntry(r.type(), r.name());
            e.setRegistryName(r.id());
            if (r.egg() != null) e.setEgg(new EntityList.EntityEggInfo(r.id(), r.egg()[0], r.egg()[1]));
            ENTRIES.register(e);
        }
        return ENTRIES;
    }
    private static final legacybridge.facade.registry.LegacyRegistry<EntityEntry> ENTRIES = new legacybridge.facade.registry.LegacyRegistry<>("minecraft:entities", EntityEntry.class);
}
