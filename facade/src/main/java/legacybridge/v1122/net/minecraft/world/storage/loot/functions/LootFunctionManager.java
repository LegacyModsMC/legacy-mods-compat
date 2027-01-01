package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

public class LootFunctionManager {
    private static final java.util.Map<String, LootFunction.Serializer> SERIALIZERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** registerFunction / registerCondition: a mod's own kind, read by name from its loot tables */
    public static void func_186582_a(LootFunction.Serializer p0) { SERIALIZERS.put(p0.legacyBridgeName, p0); }
    /** The mod's serializer of this name, or null. */
    public static LootFunction.Serializer legacyBridgeSerializer(String name) { return SERIALIZERS.get(name); }
    protected LootFunctionManager() {}
}
