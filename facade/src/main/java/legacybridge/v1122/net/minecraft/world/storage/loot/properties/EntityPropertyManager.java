// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot.properties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public class EntityPropertyManager {
    private static final java.util.Map<String, EntityProperty.Serializer> SERIALIZERS = new java.util.concurrent.ConcurrentHashMap<>();
    /** registerProperty */
    public static void func_186644_a(legacybridge.v1122.net.minecraft.world.storage.loot.properties.EntityProperty.Serializer p0) { SERIALIZERS.put(p0.legacyBridgeName, p0); }
    /** The mod's serializer of this name, or null. */
    public static EntityProperty.Serializer legacyBridgeSerializer(String name) { return SERIALIZERS.get(name); }
    protected EntityPropertyManager() {}
}
