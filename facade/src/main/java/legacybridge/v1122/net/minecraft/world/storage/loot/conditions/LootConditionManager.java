// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootConditionManager {
    private static final java.util.Map<String, LootCondition.Serializer> SERIALIZERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** registerFunction / registerCondition: a mod's own kind, read by name from its loot tables */
    public static void func_186639_a(legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition.Serializer p0) { SERIALIZERS.put(p0.legacyBridgeName, p0); }
    /** The mod's serializer of this name, or null. */
    public static LootCondition.Serializer legacyBridgeSerializer(String name) { return SERIALIZERS.get(name); }
    protected LootConditionManager() {}
}
