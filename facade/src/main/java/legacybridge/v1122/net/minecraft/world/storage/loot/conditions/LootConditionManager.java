package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

public class LootConditionManager {
    private static final java.util.Map<String, LootCondition.Serializer> SERIALIZERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** registerFunction / registerCondition: a mod's own kind, read by name from its loot tables */
    public static void func_186639_a(LootCondition.Serializer p0) { SERIALIZERS.put(p0.legacyBridgeName, p0); }
    /** The mod's serializer of this name, or null. */
    public static LootCondition.Serializer legacyBridgeSerializer(String name) { return SERIALIZERS.get(name); }
    public LootConditionManager() {}
}
