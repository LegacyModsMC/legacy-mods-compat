// Started as a GENERATED STUB (tools/stubgen); hand-implemented to 1.12.2 semantics (D21: loot tables).
package legacybridge.v1122.net.minecraft.world.storage.loot.functions;

import java.util.Random;
import legacybridge.v1122.net.minecraft.item.ItemStack;
import legacybridge.v1122.net.minecraft.world.storage.loot.conditions.LootCondition;

public abstract class LootFunction {
    protected final LootCondition[] conditions;
    protected LootFunction() { this(null); }
    protected LootFunction(LootCondition[] conditions) { this.conditions = conditions == null ? new LootCondition[0] : conditions; }
    /** apply, when its conditions hold */
    public final ItemStack legacyBridgeApply(ItemStack stack, Random rand, boolean byPlayer, int looting) {
        for (var c : conditions) if (!c.legacyBridgeTest(rand, byPlayer, looting)) return stack;
        return run(stack, rand, looting);
    }
    /** The bridge's own functions override this; a mod's override apply (func_186553_a). */
    protected ItemStack run(ItemStack stack, Random rand, int looting) { return func_186553_a(stack, rand, null); }
    public ItemStack func_186553_a(ItemStack p0, Random p1, legacybridge.v1122.net.minecraft.world.storage.loot.LootContext p2) {
        legacybridge.facade.Stub.hit("LootFunction.func_186553_a(Lnet/minecraft/item/ItemStack;Ljava/util/Random;Lnet/minecraft/world/storage/loot/LootContext;)Lnet/minecraft/item/ItemStack;");
        return p0;
    }
    public static abstract class Serializer<T> {
        public final String legacyBridgeName;
        protected Serializer(legacybridge.v1122.net.minecraft.util.ResourceLocation p0, Class p1) { legacyBridgeName = p0.toString(); }
        public LootFunction func_186530_b(com.google.gson.JsonObject p0, com.google.gson.JsonDeserializationContext p1, LootCondition[] p2) {
            legacybridge.facade.Stub.hit("LootFunction$Serializer.func_186530_b(Lcom/google/gson/JsonObject;Lcom/google/gson/JsonDeserializationContext;[Lnet/minecraft/world/storage/loot/conditions/LootCondition;)Lnet/minecraft/world/storage/loot/functions/LootFunction;");
            return null;
        }
        protected Serializer() { legacyBridgeName = null; }
    }
}
