// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class LootFunctionManager {
    private static final java.util.Map<String, LootFunction.Serializer> SERIALIZERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** registerFunction / registerCondition: a mod's own kind, read by name from its loot tables */
    public static void func_186582_a(legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction.Serializer p0) { SERIALIZERS.put(p0.legacyBridgeName, p0); }
    /** The mod's serializer of this name, or null. */
    public static LootFunction.Serializer legacyBridgeSerializer(String name) { return SERIALIZERS.get(name); }
    protected LootFunctionManager() {}
}
