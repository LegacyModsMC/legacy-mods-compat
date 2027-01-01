// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.conditions;

public interface LootCondition {
    /** testCondition, without a LootContext: the roll's random, whether a player killed it, and the looting level */
    default boolean legacyBridgeTest(java.util.Random rand, boolean byPlayer, int looting) { return func_186618_a(rand, null); } // a mod's own condition
    default boolean func_186618_a(java.util.Random p0, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p1) {
        legacybridge.facade.Stub.hit("LootCondition.func_186618_a(Ljava/util/Random;Lnet/minecraft/world/storage/loot/LootContext;)Z");
        return false;
    }
    public static abstract class Serializer<T> {
        public final String legacyBridgeName;
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, Class p1) { legacyBridgeName = p0.toString(); }
        public LootCondition func_186603_b(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1) {
            legacybridge.facade.Stub.hit("LootCondition$Serializer.func_186603_b(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/world/storage/loot/conditions/LootCondition;");
            return null;
        }
        protected Serializer() { legacyBridgeName = null; }
    }
}
