// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public interface LootCondition {
    /** testCondition, without a LootContext: the roll's random, whether a player killed it, and the looting level */
    default boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return func_186618_a(rand, null); } // a mod's own condition
    // ---- added by tools/stubgen --merge
    default boolean func_186618_a(java.util.Random p0, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p1) {
        legacybridge.facade.Stub.hit("LootCondition.func_186618_a(Ljava/util/Random;Lnet/minecraft/world/storage/loot/LootContext;)Z");
        return false;
    }
    public static abstract class Serializer<T> {
        public final String legacyBridgeName;
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, java.lang.Class p1) { legacyBridgeName = p0.toString(); }
        public void func_186605_a(com.google.gson.JsonObject p0, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition p1, com.google.gson.JsonSerializationContext p2) {
            legacybridge.facade.Stub.hit("LootCondition$Serializer.func_186605_a(Lcom/google/gson/JsonObject;Lnet/minecraft/world/storage/loot/conditions/LootCondition;Lcom/google/gson/JsonSerializationContext;)V");
        }
        public legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition func_186603_b(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1) {
            legacybridge.facade.Stub.hit("LootCondition$Serializer.func_186603_b(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/world/storage/loot/conditions/LootCondition;");
            return null;
        }
        protected Serializer() { legacyBridgeName = null; }
    }
}
