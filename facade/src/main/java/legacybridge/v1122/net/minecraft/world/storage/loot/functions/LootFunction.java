// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

@SuppressWarnings({"all", "unchecked", "rawtypes"})
public abstract class LootFunction {
    protected final legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions;
    protected LootFunction() { this(null); }
    protected LootFunction(legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] conditions) { this.conditions = conditions == null ? new legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[0] : conditions; }
    /** apply, when its conditions hold */
    public final legacybridge.v1122.net.minecraft.item.ItemStack legacyBridgeApply(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.Random rand, boolean byPlayer, int looting) {
        for (var c : conditions) if (!c.legacyBridgeTest(rand, byPlayer, looting)) return stack;
        return run(stack, rand, looting);
    }
    /** The bridge's own functions override this; a mod's override apply (func_186553_a). */
    protected legacybridge.v1122.net.minecraft.item.ItemStack run(legacybridge.v1122.net.minecraft.item.ItemStack stack, java.util.Random rand, int looting) { return func_186553_a(stack, rand, null); }
    // ---- added by tools/stubgen --merge
    public legacybridge.v1122.net.minecraft.item.ItemStack func_186553_a(legacybridge.v1122.net.minecraft.item.ItemStack p0, java.util.Random p1, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p2) {
        legacybridge.facade.Stub.hit("LootFunction.func_186553_a(Lnet/minecraft/item/ItemStack;Ljava/util/Random;Lnet/minecraft/world/storage/loot/LootContext;)Lnet/minecraft/item/ItemStack;");
        return p0;
    }
    public static abstract class Serializer<T> {
        public final String legacyBridgeName;
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, java.lang.Class p1) { legacyBridgeName = p0.toString(); }
        public void func_186532_a(com.google.gson.JsonObject p0, legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction p1, com.google.gson.JsonSerializationContext p2) {
            legacybridge.facade.Stub.hit("LootFunction$Serializer.func_186532_a(Lcom/google/gson/JsonObject;Lnet/minecraft/world/storage/loot/functions/LootFunction;Lcom/google/gson/JsonSerializationContext;)V");
        }
        public legacybridge.v1122.net.minecraft.world.storage.loot.functions.LootFunction func_186530_b(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1, legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition[] p2) {
            legacybridge.facade.Stub.hit("LootFunction$Serializer.func_186530_b(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;[Lnet/minecraft/world/storage/loot/conditions/LootCondition;)Lnet/minecraft/world/storage/loot/functions/LootFunction;");
            return null;
        }
        protected Serializer() { legacyBridgeName = null; }
    }
}
