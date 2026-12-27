// GENERATED STUB by tools/stubgen from the 1.12.2 API surface used by the target mods.
// Edit freely: stubgen never overwrites an existing file. Unimplemented members call Stub.hit(...).
package legacybridge.v1122.net.minecraft.world.storage.loot.properties;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface EntityProperty {
    default boolean func_186657_a(java.util.Random p0, legacybridge.v1122.net.minecraft.entity.Entity p1) {
        legacybridge.facade.Stub.hit("EntityProperty.func_186657_a(Ljava/util/Random;Lnet/minecraft/entity/Entity;)Z");
        return false;
    }

    public static abstract class Serializer<T> {
        String legacyBridgeName; // the key in a loot table's "properties"
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, java.lang.Class p1) {
            legacyBridgeName = p0.func_110623_a();
        }
        public com.google.gson.JsonElement func_186650_a(legacybridge.v1122.net.minecraft.world.storage.loot.properties.EntityProperty p0, com.google.gson.JsonSerializationContext p1) {
            legacybridge.facade.Stub.hit("EntityProperty$Serializer.func_186650_a(Lnet/minecraft/world/storage/loot/properties/EntityProperty;Lcom/google/gson/JsonSerializationContext;)Lcom/google/gson/JsonElement;");
            return null;
        }
        public legacybridge.v1122.net.minecraft.world.storage.loot.properties.EntityProperty func_186652_a(com.google.gson.JsonElement p0, com.google.gson.JsonDeserializationContext p1) {
            legacybridge.facade.Stub.hit("EntityProperty$Serializer.func_186652_a(Lcom/google/gson/JsonElement;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/world/storage/loot/properties/EntityProperty;");
            return null;
        }
        protected Serializer() {}
    }
}
